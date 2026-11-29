"""Probe: Welche Verwaltungs-Clients fuehrt der Realm master? Aufruf durch run.sh; gibt keine Tokens aus."""
import base64
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request

BASE = os.environ["KC_BASE"]
ADMIN_PASSWORD = os.environ["KC_ADMIN_PASSWORD"]
REALM = "probe"


def call(method, path, token=None, body=None, form=None):
    headers, data = {}, None
    if token:
        headers["Authorization"] = "Bearer " + token
    if body is not None:
        headers["Content-Type"], data = "application/json", json.dumps(body).encode()
    if form is not None:
        headers["Content-Type"], data = "application/x-www-form-urlencoded", urllib.parse.urlencode(form).encode()
    request = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            raw = response.read()
            return response.status, (json.loads(raw) if raw else None)
    except urllib.error.HTTPError as error:
        raw = error.read()
        try:
            return error.code, json.loads(raw)
        except ValueError:
            return error.code, None


def admin():
    status, body = call("POST", "/realms/master/protocol/openid-connect/token",
                        form={"grant_type": "password", "client_id": "admin-cli", "username": "admin",
                              "password": ADMIN_PASSWORD})
    if status != 200:
        sys.exit(f"Admin-Anmeldung gescheitert: {status} {body}")
    return body["access_token"]


def api(method, path, body=None, expect=(200, 201, 204)):
    status, result = call(method, f"/admin/realms{path}", token=admin(), body=body)
    if status not in expect:
        sys.exit(f"{method} {path}: {status} {result}")
    return status, result



status, clients = call("GET", "/admin/realms/master/clients", token=admin())
names = sorted(c["clientId"] for c in clients)
print(f"M1 Clients im Realm master: HTTP {status} {names}")
print(f"M2 Client 'realm-management' im Realm master vorhanden: {'realm-management' in names}")
for client in clients:
    if client["clientId"] == "master-realm":
        _, roles = call("GET", f"/admin/realms/master/clients/{client['id']}/roles", token=admin())
        print("M3 Rollen von 'master-realm':", sorted(r["name"] for r in roles))
status, _ = call("POST", "/admin/realms", token=admin(), body={"realm": "probe", "enabled": True})
_, other = call("GET", "/admin/realms/probe/clients", token=admin())
print(f"M4 Gegenprobe neuer Realm: 'realm-management' vorhanden: {any(c['clientId'] == 'realm-management' for c in other)}")
_, after = call("GET", "/admin/realms/master/clients", token=admin())
print("M5 je Realm im master angelegte Verwaltungs-Clients:", sorted(c["clientId"] for c in after if c["clientId"].endswith("-realm")))
