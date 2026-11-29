"""Probe: Was darf ein Connector ueber Clients lesen und aendern. Aufruf durch run.sh; gibt keine Tokens aus."""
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


def service_token(secret):
    return call("POST", f"/realms/{REALM}/protocol/openid-connect/token",
                form={"grant_type": "client_credentials", "client_id": "robot", "client_secret": secret})


def claims(token):
    part = token.split(".")[1]
    return json.loads(base64.urlsafe_b64decode(part + "=" * (-len(part) % 4)))


def has_reader(token):
    return "reader" in claims(token).get("realm_access", {}).get("roles", [])


def describe(status, body):
    if status == 200:
        token = body["access_token"]
        return f"HTTP 200, Rolle reader im Token: {has_reader(token)}, Refresh-Token: {'refresh_token' in body}"
    return f"HTTP {status}, error={body.get('error')}, description={body.get('error_description')}"


def introspect(token, inspector_secret):
    status, body = call("POST", f"/realms/{REALM}/protocol/openid-connect/token/introspect",
                        form={"client_id": "inspector", "client_secret": inspector_secret, "token": token})
    return f"HTTP {status}, active={body.get('active')}"


def client(client_id, service):
    api("POST", f"/{REALM}/clients", {"clientId": client_id, "protocol": "openid-connect", "publicClient": False,
                                      "serviceAccountsEnabled": service, "standardFlowEnabled": False,
                                      "directAccessGrantsEnabled": False})
    _, found = api("GET", f"/{REALM}/clients?clientId={client_id}")
    uuid = found[0]["id"]
    _, secret = api("GET", f"/{REALM}/clients/{uuid}/client-secret")
    return uuid, secret["value"]



call("POST", "/admin/realms", token=admin(), body={"realm": REALM, "enabled": True})
robot, robot_secret = client("robot", True)
app, _ = client("app", False)
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "writer"})
writer = api("GET", f"/{REALM}/clients/{app}/roles/writer")[1]
management = api("GET", f"/{REALM}/clients?clientId=realm-management")[1][0]["id"]
account = api("GET", f"/{REALM}/clients/{robot}/service-account-user")[1]["id"]
scope = [s for s in api("GET", f"/{REALM}/client-scopes")[1] if s["name"] == "kc-admin-api"][0]


def run(label, roles):
    name = "connector-" + label
    connector, secret = client(name, True)
    api("PUT", f"/{REALM}/clients/{connector}/default-client-scopes/{scope['id']}")
    user = api("GET", f"/{REALM}/clients/{connector}/service-account-user")[1]["id"]
    api("POST", f"/{REALM}/users/{user}/role-mappings/clients/{management}",
        [api("GET", f"/{REALM}/clients/{management}/roles/{r}")[1] for r in roles])
    _, body = call("POST", f"/realms/{REALM}/protocol/openid-connect/token",
                   form={"grant_type": "client_credentials", "client_id": name, "client_secret": secret})
    token = body["access_token"]

    def attempt(method, path, body=None):
        return call(method, f"/admin/realms/{REALM}{path}", token=token, body=body)

    print(f"{label}: Rollen {roles}")
    status, found = attempt("GET", "/clients?clientId=app")
    ids = [c["id"] for c in found or []] if status == 200 else []
    print(f"{label} S1 Client ueber clientId finden: HTTP {status}, gefunden={app in ids}")
    status, listed = attempt("GET", "/clients?clientId=robot")
    shown = listed[0] if status == 200 and listed else {}
    print(f"{label} S2 Geheimnis in der Client-Darstellung der Suche: {shown.get('secret') == robot_secret}")
    status, one = attempt("GET", f"/clients/{robot}")
    print(f"{label} S3 Client-Darstellung nach Kennung: HTTP {status}, Geheimnis enthalten="
          f"{status == 200 and one.get('secret') == robot_secret}")
    status, value = attempt("GET", f"/clients/{robot}/client-secret")
    print(f"{label} S4 GET client-secret: HTTP {status}, Geheimnis gelesen="
          f"{status == 200 and value.get('value') == robot_secret}")
    status, _ = attempt("POST", f"/clients/{robot}/client-secret")
    print(f"{label} S5 Geheimnis neu erzeugen: HTTP {status}")
    status, available = attempt("GET", f"/users/{account}/role-mappings/clients/{app}/available")
    print(f"{label} S6 zuweisbare Client-Rollen lesen: HTTP {status}, enthaelt writer="
          f"{status == 200 and 'writer' in [r['name'] for r in available]}")
    status, _ = attempt("POST", f"/users/{account}/role-mappings/clients/{app}", [writer])
    print(f"{label} S7 Client-Rolle zuweisen: HTTP {status}")


run("view", ["manage-users", "view-clients"])
run("query", ["manage-users", "query-clients"])
