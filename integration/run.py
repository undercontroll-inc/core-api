#!/usr/bin/env python3
"""Run from any directory. Requires JDK 21, Docker Compose, Node, Bun and Python 3."""
import base64
import json
import os
from pathlib import Path
import re
import secrets
import signal
import subprocess
import sys
import tempfile
import time
from urllib.error import URLError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]
COMPOSE = ["docker", "compose", "-f", str(ROOT / "integration/compose.yml")]
PASSWORD = secrets.token_hex(32)


def run(*args, **kwargs):
    return subprocess.run(args, check=True, text=True, **kwargs)


def output(*args, **kwargs):
    return run(*args, stdout=subprocess.PIPE, **kwargs).stdout.strip()


def compose(*args):
    return run(*COMPOSE, *args)


def url(service, port):
    return "http://" + output(*COMPOSE, "port", service, str(port))


def read(url, grafana=False):
    headers = {}
    if grafana:
        headers["Authorization"] = "Basic " + base64.b64encode(("admin:" + PASSWORD).encode()).decode()
    with urlopen(Request(url, headers=headers), timeout=4) as response:
        return response.read().decode()


def wait_for(description, check, timeout=180):
    until = time.monotonic() + timeout
    while time.monotonic() < until:
        try:
            if check():
                return
        except (URLError, OSError, ValueError):
            pass
        time.sleep(2)
    raise RuntimeError("Timeout waiting for " + description)


def report(message):
    print(message, flush=True)
    if os.environ.get("RUNNER_TEMP"):
        with (Path(os.environ["RUNNER_TEMP"]) / "mobile-integration.log").open("a") as artifact:
            artifact.write(message + "\n")


def db(sql):
    return run(*COMPOSE, "exec", "-T", "db", "psql", "-U", "postgres", "-At", "-v", "ON_ERROR_STOP=1",
               input=sql, stdout=subprocess.PIPE).stdout.strip()


def fixture(temp):
    key = output("openssl", "genpkey", "-algorithm", "RSA", "-pkeyopt", "rsa_keygen_bits:2048", stderr=subprocess.DEVNULL)
    (temp / "firebase.json").write_text(json.dumps(dict(type="service_account", project_id="integration",
        client_email="integration@example.test", client_id="12345", private_key_id="integration",
        private_key=key+"\n", token_uri="https://oauth2.googleapis.com/token")))


def exercise(app):
    compose("up", "-d")
    api = url("api", 8080)
    wait_for("API readiness", lambda: json.loads(read(api + "/actuator/health"))["status"] == "UP")
    versions = {p.name.split("__")[0][1:] for folder in ["resources/db/migration", "java/db/migration"]
                for p in (ROOT / "src/main" / folder).glob("V*__*")}
    migrated = db("select version from flyway_schema_history where success order by installed_rank").splitlines()
    if set(migrated) != versions:
        raise RuntimeError(f"Flyway expected {sorted(versions)}, got {migrated}")
    report("Validated Flyway versions: " + ", ".join(migrated))
    db(f"""CREATE EXTENSION IF NOT EXISTS pgcrypto;
        INSERT INTO "user" (name,email,password,user_type,in_first_login)
        VALUES ('Operator','operator@example.test',crypt('{PASSWORD}',gen_salt('bf')),'ADMINISTRATOR',false);""")
    run("bun", "install", "--frozen-lockfile", cwd=app)
    run("node", "node_modules/jest/bin/jest.js", "--runInBand", "--no-watchman", cwd=app)
    run("node", "node_modules/jest/bin/jest.js", "--config", "integration/jest.config.cjs", "--runInBand",
        cwd=app, env={**os.environ, "CORE_INTEGRATION_URL":api})
    metrics = read(api + "/actuator/prometheus")
    for metric in ("http_server_requests_seconds_bucket", "http_server_requests_seconds_count",
                   "hikaricp_connections_pending", "hikaricp_connections_timeout_total",
                   "ticket_delivery_pending", "ticket_delivery_oldest_seconds"):
        if not re.search("^" + metric + r"[{ ]", metrics, re.M):
            raise RuntimeError("Missing metric " + metric)
    grafana = url("grafana", 3000)
    receiver = url("receiver", 8080)
    expected = {"core-" + key for key in ("availability", "latency", "errors", "pool", "tickets")}
    rules = json.loads(read(grafana + "/api/v1/provisioning/alert-rules", True))
    if {r["uid"] for r in rules} != expected:
        raise RuntimeError("Grafana did not provision all operational rules")
    def healthy_rules():
        groups = json.loads(read(grafana + "/api/prometheus/grafana/api/v1/rules", True))["data"]["groups"]
        evaluated = [r for group in groups if group["name"] == "core-operations" for r in group["rules"]]
        return len(evaluated) == len(expected) and all(
            r.get("health") == "ok" and r.get("state") == "inactive" for r in evaluated
        )

    wait_for("healthy Grafana evaluation", healthy_rules)
    baseline = len(json.loads(read(receiver)))

    def delivered(status):
        titles = json.loads(read(receiver))[baseline:]
        return any(title.startswith(status + " | integration | API indisponível") for title in titles)

    compose("stop", "api")
    wait_for("Slack firing notification", lambda: delivered("firing"), 240)
    compose("start", "api")
    wait_for("Slack resolved notification", lambda: delivered("resolved"))
    wait_for("Grafana recovery", healthy_rules)
    print("Verified Grafana firing and recovery through the Slack receiver", flush=True)


def diagnostics():
    report(output(*COMPOSE, "ps", "-a", "--format", "{{.Service}} {{.State}} {{.Status}}"))
    for name in ("api", "grafana"):
        logs = output(*COMPOSE, "logs", "--no-color", "--no-log-prefix", name)
        for line in logs.splitlines():
            if name == "api" and line.startswith("{"):
                event = json.loads(line)
                log = event.get("log", {})
                if log.get("level") in ("WARN", "ERROR"):
                    report("API diagnostic: " + " ".join(str(value) for value in (log.get("level"), log.get("logger"), event.get("error", {}).get("type", ""))))
            elif name == "grafana" and "level=error" in line:
                source = re.search(r"logger=([\w.:-]+)", line)
                report("Grafana error: " + (source.group(1) if source else "unknown logger"))


def terminate(signum, frame):
    raise SystemExit(128 + signum)


def main():
    signal.signal(signal.SIGTERM, terminate)
    os.chdir(ROOT)
    if os.environ.get("GITHUB_ACTIONS"):
        print("::add-mask::" + PASSWORD, flush=True)
    with tempfile.TemporaryDirectory(prefix="core-integration-") as directory:
        temp = Path(directory)
        os.environ.update(INTEGRATION_PASSWORD=PASSWORD, INTEGRATION_TEMP=directory,
                          COMPOSE_PROJECT_NAME="core-it-"+secrets.token_hex(5))
        report("Disposable stack: " + os.environ["COMPOSE_PROJECT_NAME"])
        fixture(temp)
        app = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else temp / "app"
        if len(sys.argv) == 1:
            app.mkdir()
            run("git", "init", "-q", cwd=app)
            run("git", "fetch", "--depth=1", "https://github.com/undercontroll-inc/app.git",
                (ROOT/"integration/app.sha").read_text().strip(), cwd=app)
            run("git", "checkout", "--detach", "FETCH_HEAD", cwd=app)
        report("App revision: " + output("git", "rev-parse", "HEAD", cwd=app))
        run(sys.executable, "integration/check-alerts.py")
        run("./mvnw", "-q", "-DskipTests", "package")
        try:
            exercise(app)
        except BaseException:
            diagnostics()
            raise
        finally:
            compose("down", "-v", "--remove-orphans")

if __name__ == "__main__":
    main()
