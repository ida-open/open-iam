"""Probe: Connector allein mit manage-users, Client-Kennungen vom Betreiber vorgegeben. Aufruf durch run.sh; gibt keine Tokens aus."""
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



def raw(path, token):
    request = urllib.request.Request(f"{BASE}/admin/realms/{REALM}{path}", headers={"Authorization": "Bearer " + token})
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.status, response.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as error:
        return error.code, error.read().decode("utf-8", "replace")


call("POST", "/admin/realms", token=admin(), body={"realm": REALM, "enabled": True})
_, profile = api("GET", f"/{REALM}/users/profile")
api("PUT", f"/{REALM}/users/profile", {**profile, "unmanagedAttributePolicy": "ENABLED"})


def first(path):
    return api("GET", path)[1][0]


def crole(client_uuid, name):
    return api("GET", f"/{REALM}/clients/{client_uuid}/roles/{name}")[1]


robot, robot_secret = client("robot", True)
app, _ = client("app", False)
management = first(f"/{REALM}/clients?clientId=realm-management")["id"]
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "writer"})
writer = crole(app, "writer")
api("POST", f"/{REALM}/roles", {"name": "reader"})
reader = api("GET", f"/{REALM}/roles/reader")[1]
for name in ("ops", "admins"):
    api("POST", f"/{REALM}/groups", {"name": name})
ops = first(f"/{REALM}/groups?search=ops")["id"]
admins = first(f"/{REALM}/groups?search=admins")["id"]
api("POST", f"/{REALM}/groups/{admins}/role-mappings/clients/{management}", [crole(management, "view-realm")])
user = api("GET", f"/{REALM}/clients/{robot}/service-account-user")[1]["id"]
scope = [s for s in api("GET", f"/{REALM}/client-scopes")[1] if s["name"] == "kc-admin-api"][0]["id"]


def connector(name, scope_kind):
    uuid, secret = client(name, True)
    api("PUT", f"/{REALM}/clients/{uuid}/{scope_kind}-client-scopes/{scope}")
    account = api("GET", f"/{REALM}/clients/{uuid}/service-account-user")[1]["id"]
    api("POST", f"/{REALM}/users/{account}/role-mappings/clients/{management}",
        [crole(management, "manage-users")])

    def token(scope_parameter=None):
        form = {"grant_type": "client_credentials", "client_id": name, "client_secret": secret}
        if scope_parameter:
            form["scope"] = scope_parameter
        return call("POST", f"/realms/{REALM}/protocol/openid-connect/token", form=form)[1]["access_token"]

    return token


own = connector("connector", "default")


def as_connector(method, path, body=None):
    return call(method, f"/admin/realms/{REALM}{path}", token=own(), body=body)


def realm_roles():
    return [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/realm")[1]]



# Der Betreiber nennt die internen Kennungen: app (Ziel der Client-Rollen) und realm-management (Pruefung).
status, found = as_connector("GET", "/clients?clientId=app")
print(f"N1 Client selbst finden: HTTP {status}")
status, available = as_connector("GET", f"/users/{user}/role-mappings/clients/{app}/available")
print(f"N2 zuweisbare Client-Rollen bei bekannter Client-Kennung: HTTP {status}, enthaelt writer="
      f"{status == 200 and 'writer' in [r['name'] for r in available]}")
status, one = as_connector("GET", f"/clients/{app}/roles/writer")
print(f"N2 Client-Rolle nach Namen lesen: HTTP {status}")
status, _ = as_connector("POST", f"/users/{user}/role-mappings/clients/{app}", [{"id": writer["id"], "name": "writer"}])
print(f"N3 Client-Rolle mit bekannter Rollen-Kennung zuweisen: HTTP {status}")
status, mapped = as_connector("GET", f"/users/{user}/role-mappings/clients/{app}")
print(f"N4 zugeordnete Client-Rollen lesen: HTTP {status}, enthaelt writer="
      f"{status == 200 and 'writer' in [r['name'] for r in mapped]}")
status, everything = as_connector("GET", f"/users/{user}/role-mappings")
shown = (everything or {}).get("clientMappings", {}).get("app", {})
print(f"N4 Gesamtuebersicht nennt Client-Kennung und Rolle: HTTP {status}, "
      f"{shown.get('id') == app and 'writer' in [r['name'] for r in shown.get('mappings', [])]}")
status, _ = as_connector("DELETE", f"/users/{user}/role-mappings/clients/{app}", [{"id": writer["id"], "name": "writer"}])
left = [r["name"] for r in api("GET", f"/{REALM}/users/{user}/role-mappings/clients/{app}")[1]]
print(f"N5 Client-Rolle entziehen: HTTP {status}, danach noch zugeordnet={'writer' in left}")
status, available = as_connector("GET", f"/users/{user}/role-mappings/realm/available")
print(f"N6 zuweisbare Realm-Rollen: HTTP {status}, enthaelt reader={status == 200 and 'reader' in [r['name'] for r in available]}")
api("PUT", f"/{REALM}/users/{user}/groups/{admins}")
status, effective = as_connector("GET", f"/users/{user}/role-mappings/clients/{management}/composite")
print(f"N7 Verwaltungsrechte ueber Gruppe erkennen: HTTP {status}, {sorted(r['name'] for r in effective or [])}")
for path in (f"/clients/{robot}", f"/clients/{robot}/client-secret",
             f"/clients/{robot}/installation/providers/keycloak-oidc-keycloak-json",
             f"/clients/{robot}/installation/providers/keycloak-oidc-jboss-subsystem"):
    status, text = raw(path, own())
    print(f"N8 GET {path.replace(robot, '<robot>')}: HTTP {status}, enthaelt Geheimnis={robot_secret in text}")
