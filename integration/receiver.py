"""Record only firing/resolved titles from Grafana's real Slack notifier."""
import json
from http.server import BaseHTTPRequestHandler, HTTPServer

events = []

class Receiver(BaseHTTPRequestHandler):
    def do_POST(self):
        payload = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        events.extend(a.get("title", "") for a in payload.get("attachments", []))
        self.send_response(200)
        self.end_headers()
        self.wfile.write(b"ok")

    def do_GET(self):
        self.send_response(200)
        self.end_headers()
        self.wfile.write(json.dumps(events).encode())

HTTPServer(("", 8080), Receiver).serve_forever()
