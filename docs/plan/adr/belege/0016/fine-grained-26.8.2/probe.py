"""Probe: Connector mit manage-users und feingranularer Sicht allein auf genannte Clients. Aufruf durch run.sh; gibt keine Tokens aus."""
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




def raw_secret(client_uuid, secret):
    status, text = raw(f"/clients/{client_uuid}/installation/providers/keycloak-oidc-keycloak-json", own())
    return f"HTTP {status}, enthaelt Geheimnis={secret in text}"


_, app_secret_body = api("GET", f"/{REALM}/clients/{app}/client-secret")
app_secret = app_secret_body["value"]
realm = api("GET", f"/{REALM}")[1]
api("PUT", f"/{REALM}", {**realm, "adminPermissionsEnabled": True})
permissions = first(f"/{REALM}/clients?clientId=admin-permissions")["id"]
connector_account = api("GET", f"/{REALM}/users?username=service-account-connector&exact=true")[1][0]["id"]
status, policy = call("POST", f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server/policy/user",
                      token=admin(), body={"name": "connector", "users": [connector_account], "logic": "POSITIVE"})
print(f"F0 Richtlinie fuer die technische Identitaet: HTTP {status}")
status, result = call("POST", f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server/permission/scope",
                      token=admin(), body={"name": "view-listed", "resourceType": "Clients",
                                           "resources": [app, management], "scopes": ["view"],
                                           "policies": [policy["id"]]})
print(f"F0 Sicht allein auf 'app' und 'realm-management': HTTP {status}")

status, found = as_connector("GET", "/clients?clientId=app")
print(f"F1 genannten Client finden: HTTP {status}, gefunden={status == 200 and any(c['id'] == app for c in found)}")
status, found = as_connector("GET", "/clients?clientId=robot")
print(f"F1 anderen Client finden: HTTP {status}, gefunden={status == 200 and any(c['id'] == robot for c in found)}")
status, listed = as_connector("GET", "/clients")
print(f"F1 Liste der Clients: HTTP {status}, sichtbar={sorted(c['clientId'] for c in listed or []) if status == 200 else '-'}")
print("F2 Geheimnis eines NICHT genannten Clients:", raw_secret(robot, robot_secret))
print("F2 Geheimnis eines genannten Clients:", raw_secret(app, app_secret))


def effective(label):
    status, found = as_connector("GET", f"/users/{user}/role-mappings/clients/{management}/composite")
    print(f"F3 {label}: HTTP {status}, {sorted(r['name'] for r in found or []) if status == 200 else '-'}")


effective("ohne Verwaltungsrolle")
api("PUT", f"/{REALM}/users/{user}/groups/{admins}")
effective("view-realm ueber Gruppe")
api("DELETE", f"/{REALM}/users/{user}/groups/{admins}")
api("POST", f"/{REALM}/roles", {"name": "super"})
api("POST", f"/{REALM}/roles/super/composites", [crole(management, "manage-realm")])
super_role = api("GET", f"/{REALM}/roles/super")[1]
api("POST", f"/{REALM}/users/{user}/role-mappings/realm", [super_role])
effective("manage-realm ueber zusammengesetzte Realm-Rolle")
api("DELETE", f"/{REALM}/users/{user}/role-mappings/realm", [super_role])
api("POST", f"/{REALM}/groups", {"name": "parent"})
parent = first(f"/{REALM}/groups?search=parent")["id"]
api("POST", f"/{REALM}/groups/{parent}/children", {"name": "child"})
child = api("GET", f"/{REALM}/groups/{parent}/children")[1][0]["id"]
api("POST", f"/{REALM}/groups/{parent}/role-mappings/clients/{management}", [crole(management, "view-events")])
api("PUT", f"/{REALM}/users/{user}/groups/{child}")
effective("view-events an der Elterngruppe")
api("DELETE", f"/{REALM}/users/{user}/groups/{child}")

status, _ = as_connector("POST", f"/users/{user}/role-mappings/clients/{app}", [{"id": writer["id"], "name": "writer"}])
print(f"F4 Client-Rolle des genannten Clients zuweisen: HTTP {status}")
status, _ = as_connector("DELETE", f"/users/{user}/role-mappings/clients/{app}", [{"id": writer["id"], "name": "writer"}])
print(f"F4 und entziehen: HTTP {status}")
