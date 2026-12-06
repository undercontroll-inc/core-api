"""Evaluate the provisioned PromQL against controlled samples using the stack's promtool."""
import json
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
RULES = json.loads((ROOT / "observability/grafana/alerting/rules.yaml").read_text())["groups"][0]["rules"]
EXPRESSIONS = {r["uid"]: r["data"][0]["model"]["expr"] for r in RULES}


def series(name, values, **labels):
    selector = ",".join(f'{key}="{value}"' for key, value in {"job": "core-api", **labels}.items())
    return {"series": f"{name}{{{selector}}}", "values": values}


def scenario(inputs, firing):
    return {"interval": "1m", "input_series": inputs, "promql_expr_test": [
        {"expr": expr, "eval_time": "10m", "exp_samples": [{"labels": "{}", "value": int(uid in firing)}]}
        for uid, expr in EXPRESSIONS.items()
    ]}


def requests(status, values, uri="/v1/api/orders"):
    return series("http_server_requests_seconds_count", values, status=status, uri=uri)


available = series("up", "1x10")
tests = [
    scenario([], {"core-availability"}),
    scenario([available], set()),
    scenario([available, requests("500", "0+1x10")], set()),
    scenario([available, requests("200", "0+100x10"), requests("500", "0+10x10")], {"core-errors"}),
    scenario([available, requests("200", "0+100x10"),
              series("http_server_requests_seconds_bucket", "0+20x10", le="2", uri="/v1/api/orders"),
              series("http_server_requests_seconds_bucket", "0+100x10", le="5", uri="/v1/api/orders"),
              series("http_server_requests_seconds_bucket", "0+100x10", le="+Inf", uri="/v1/api/orders")], {"core-latency"}),
    scenario([available, series("hikaricp_connections_pending", "2x10", pool="main"),
              series("hikaricp_connections_timeout_total", "0+1x10", pool="main"),
              series("ticket_delivery_pending", "1x10"), series("ticket_delivery_oldest_seconds", "601x10")],
             {"core-pool", "core-tickets"}),
    scenario([available, series("hikaricp_connections_pending", "2x10", pool="main"),
              series("ticket_delivery_pending", "0x10"), series("ticket_delivery_oldest_seconds", "601x10")], set()),
]
with tempfile.TemporaryDirectory() as temp:
    path = Path(temp) / "queries.yml"
    path.write_text(json.dumps({"evaluation_interval": "1m", "tests": tests}))
    subprocess.run(["docker", "run", "--rm", "--entrypoint", "/bin/promtool",
                    "-v", f"{path}:/tests.yml:ro", "prom/prometheus:v3.5.0", "test", "rules", "/tests.yml"], check=True)
