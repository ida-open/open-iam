"""Probe: Service-Account mit Client-Rollen und Gruppen und die dafuer noetigen Rechte. Aufruf durch run.sh; gibt keine Tokens aus."""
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



status, _ = call("POST", "/admin/realms", token=admin(), body={"realm": REALM, "enabled": True})
print(f"Aufbau: Realm angelegt, HTTP {status}")


def first(path):
    return api("GET", path)[1][0]


def role(client_uuid, name):
    return api("GET", f"/{REALM}/clients/{client_uuid}/roles/{name}")[1]


robot, secret = client("Robot.App", True)
app, _ = client("app", False)
connector, connector_secret = client("connector", True)
api("POST", f"/{REALM}/roles", {"name": "reader"})
reader = api("GET", f"/{REALM}/roles/reader")[1]
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "writer"})
writer = role(app, "writer")
management = first(f"/{REALM}/clients?clientId=realm-management")["id"]
for name in ("ops", "admins"):
    api("POST", f"/{REALM}/groups", {"name": name})
ops = first(f"/{REALM}/groups?search=ops")["id"]
admins = first(f"/{REALM}/groups?search=admins")["id"]
api("POST", f"/{REALM}/groups/{ops}/role-mappings/realm", [reader])
api("POST", f"/{REALM}/groups/{admins}/role-mappings/clients/{management}", [role(management, "view-realm")])

account = api("GET", f"/{REALM}/clients/{robot}/service-account-user")[1]
user = account["id"]
print(f"P1 clientId 'Robot.App' -> username '{account['username']}'")
found = api("GET", f"/{REALM}/users?username=service-account-Robot.App&exact=true")[1]
print(f"P1 exakte Suche mit der Schreibweise des clientId findet ihn: {any(u['id'] == user for u in found)}")


def token_claims():
    status, body = call("POST", f"/realms/{REALM}/protocol/openid-connect/token",
                        form={"grant_type": "client_credentials", "client_id": "Robot.App", "client_secret": secret})
    return claims(body["access_token"]) if status == 200 else None


api("POST", f"/{REALM}/users/{user}/role-mappings/clients/{app}", [writer])
print("P2 Client-Rolle am Service-Account steht im Token:",
      "writer" in token_claims().get("resource_access", {}).get("app", {}).get("roles", []))
api("DELETE", f"/{REALM}/users/{user}/role-mappings/clients/{app}", [writer])
api("PUT", f"/{REALM}/users/{user}/groups/{ops}")
print("P3 Rolle aus einer Gruppe steht im Token:", "reader" in token_claims().get("realm_access", {}).get("roles", []))
api("DELETE", f"/{REALM}/users/{user}/groups/{ops}")
print("P3 nach Verlassen der Gruppe nicht mehr:",
      "reader" not in token_claims().get("realm_access", {}).get("roles", []))

api("POST", f"/{REALM}/users/{user}/role-mappings/realm", [reader])
before = api("GET", f"/{REALM}/users/{user}")[1]
api("PUT", f"/{REALM}/users/{user}", {"enabled": False})
after = api("GET", f"/{REALM}/users/{user}")[1]
ignore = {"enabled", "access"}
changed = sorted(k for k in set(before) | set(after) if k not in ignore and before.get(k) != after.get(k))
mapped = [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/realm")[1]]
print(f"P4 PUT nur mit enabled=false: enabled={after['enabled']}, weitere geaenderte Felder={changed}, "
      f"Rolle reader bleibt={'reader' in mapped}")
config = api("GET", f"/{REALM}/clients/{robot}")[1]
api("PUT", f"/{REALM}/clients/{robot}", {**config, "description": "geaendert"})
print("P5 nach Aendern des Clients bleibt der Service-Account deaktiviert:",
      not api("GET", f"/{REALM}/users/{user}")[1]["enabled"])
api("PUT", f"/{REALM}/users/{user}", {"enabled": True})
api("DELETE", f"/{REALM}/users/{user}/role-mappings/realm", [reader])

api("PUT", f"/{REALM}/users/{user}/groups/{admins}")
effective = [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/clients/{management}/composite")[1]]
direct = [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/clients/{management}")[1]]
print(f"P6 Admin-Rolle aus einer Gruppe: direkt={direct}, effektiv (composite)={effective}")
api("DELETE", f"/{REALM}/users/{user}/groups/{admins}")

connector_user = api("GET", f"/{REALM}/clients/{connector}/service-account-user")[1]["id"]


def connector_token():
    status, body = call("POST", f"/realms/{REALM}/protocol/openid-connect/token",
                        form={"grant_type": "client_credentials", "client_id": "connector",
                              "client_secret": connector_secret})
    return body["access_token"]


def attempt(method, path, body=None):
    status, result = call(method, f"/admin/realms{path}", token=connector_token(), body=body)
    return status, result


def check(label, status, result, want_id=None):
    if status < 300 and want_id is not None:
        return f"{label}={'ja' if any(x['id'] == want_id for x in result or []) else 'leer'}"
    return f"{label}={status}"


status, rejected = call("GET", f"/admin/realms/{REALM}/users?max=1", token=connector_token())
print(f"P7 Connector ohne Client-Scope kc-admin-api: HTTP {status}")
scope = [s for s in api("GET", f"/{REALM}/client-scopes")[1] if s["name"] == "kc-admin-api"]
print(f"P7 Client-Scope kc-admin-api im Realm vorhanden: {bool(scope)}")
api("PUT", f"/{REALM}/clients/{connector}/default-client-scopes/{scope[0]['id']}")
status, _ = call("GET", f"/admin/realms/{REALM}/users?max=1", token=connector_token())
print(f"P7 mit Client-Scope, noch ohne Rolle: HTTP {status}")

granted = []
for step in (["manage-users"], ["view-clients"], ["query-groups"]):
    api("POST", f"/{REALM}/users/{connector_user}/role-mappings/clients/{management}",
        [role(management, name) for name in step])
    granted += step
    results = [
        check("suche", *attempt("GET", f"/{REALM}/users?username=service-account-robot.app&exact=true"), user),
        check("client-finden", *attempt("GET", f"/{REALM}/clients?clientId=app"), app),
        check("gruppe-finden", *attempt("GET", f"/{REALM}/groups?search=ops"), ops),
        check("realmrolle-lesen", *attempt("GET", f"/{REALM}/roles/reader")),
        check("realmrolle-zuweisen", *attempt("POST", f"/{REALM}/users/{user}/role-mappings/realm", [reader])),
        check("clientrolle-zuweisen",
              *attempt("POST", f"/{REALM}/users/{user}/role-mappings/clients/{app}", [writer])),
        check("gruppe-beitreten", *attempt("PUT", f"/{REALM}/users/{user}/groups/{ops}")),
        check("deaktivieren", *attempt("PUT", f"/{REALM}/users/{user}", {"enabled": False})),
        check("aktivieren", *attempt("PUT", f"/{REALM}/users/{user}", {"enabled": True})),
        check("admin-rollen-lesen",
              *attempt("GET", f"/{REALM}/users/{user}/role-mappings/clients/{management}/composite")),
    ]
    print(f"P7 Connector mit {granted}: " + ", ".join(results))

api("DELETE", f"/{REALM}/users/{user}/role-mappings/realm", [reader])
status, available = attempt("GET", f"/{REALM}/users/{user}/role-mappings/realm/available")
names = [r["name"] for r in available or []]
print(f"P9 zuweisbare Realm-Rollen lesen: HTTP {status}, enthaelt reader={'reader' in names}")
api("DELETE", f"/{REALM}/users/{user}/role-mappings/clients/{app}", [writer])
status, available = attempt("GET", f"/{REALM}/users/{user}/role-mappings/clients/{app}/available")
print(f"P9 zuweisbare Client-Rollen lesen: HTTP {status}, enthaelt writer="
      f"{'writer' in [r['name'] for r in available or []]}")
status, mapped = attempt("GET", f"/{REALM}/users/{user}/role-mappings")
print(f"P9 alle Zuordnungen des Service-Accounts lesen: HTTP {status}")
status, _ = attempt("GET", f"/{REALM}/users/{user}/groups")
print(f"P9 Gruppen des Service-Accounts lesen: HTTP {status}")

status, _ = attempt("PUT", f"/{REALM}/users/{user}/groups/{admins}")
effective = [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/clients/{management}/composite")[1]]
print(f"P8 Connector nimmt den Account in eine Gruppe mit Admin-Rolle auf: HTTP {status}, effektiv={effective}")
status, _ = attempt("POST", f"/{REALM}/users/{user}/role-mappings/clients/{management}",
                    [role(management, "manage-realm")])
print(f"P8 Connector weist manage-realm direkt zu, ohne sie selbst zu tragen: HTTP {status}")
