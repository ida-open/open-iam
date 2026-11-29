"""Probe: Entzug und Pruefen mit den Rechten des Connectors, Wege zum Client-Geheimnis, PUT, Client-Scope, zusammengesetzte Rollen. Aufruf durch run.sh; gibt keine Tokens aus."""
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
        [crole(management, "manage-users"), crole(management, "view-clients")])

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


# G1 Entzug mit den Rechten des Connectors
for path, entry in ((f"/users/{user}/role-mappings/realm", [reader]),
                    (f"/users/{user}/role-mappings/clients/{app}", [writer])):
    as_connector("POST", path, entry)
    status, _ = as_connector("DELETE", path, entry)
    left = [r["name"] for r in api("GET", f"/{REALM}{path}")[1]]
    print(f"G1 Rolle {entry[0]['name']} entziehen: HTTP {status}, danach noch zugeordnet={entry[0]['name'] in left}")
as_connector("PUT", f"/users/{user}/groups/{ops}")
status, _ = as_connector("DELETE", f"/users/{user}/groups/{ops}")
left = [g["name"] for g in api("GET", f"/{REALM}/users/{user}/groups")[1]]
print(f"G1 Gruppe verlassen: HTTP {status}, danach noch Mitglied={'ops' in left}")


# G2 Verwaltungsrechte eines Kontos erkennen, das welche traegt
def effective(label):
    status, found = as_connector("GET", f"/users/{user}/role-mappings/clients/{management}/composite")
    print(f"G2 {label}: HTTP {status}, effektive Verwaltungsrollen={sorted(r['name'] for r in found or [])}")


effective("ohne Verwaltungsrolle")
api("POST", f"/{REALM}/users/{user}/role-mappings/clients/{management}", [crole(management, "view-users")])
effective("view-users direkt")
api("DELETE", f"/{REALM}/users/{user}/role-mappings/clients/{management}", [crole(management, "view-users")])
api("PUT", f"/{REALM}/users/{user}/groups/{admins}")
effective("view-realm ueber Gruppe")
status, _ = as_connector("DELETE", f"/users/{user}/groups/{admins}")
print(f"G2 Connector nimmt den Account aus der Gruppe mit Verwaltungsrolle: HTTP {status}")
api("DELETE", f"/{REALM}/users/{user}/groups/{admins}") if status >= 300 else None
api("POST", f"/{REALM}/roles", {"name": "super"})
api("POST", f"/{REALM}/roles/super/composites", [crole(management, "manage-realm")])
super_role = api("GET", f"/{REALM}/roles/super")[1]
api("POST", f"/{REALM}/users/{user}/role-mappings/realm", [super_role])
effective("manage-realm ueber zusammengesetzte Realm-Rolle")
api("DELETE", f"/{REALM}/users/{user}/role-mappings/realm", [super_role])

# G3 zusammengesetzte Rolle mit Verwaltungsrecht durch den Connector
status, _ = as_connector("POST", f"/users/{user}/role-mappings/realm", [super_role])
print(f"G3 Connector weist zusammengesetzte Rolle mit manage-realm zu: HTTP {status}, zugeordnet={'super' in realm_roles()}")
api("POST", f"/{REALM}/groups", {"name": "indirect"})
indirect = first(f"/{REALM}/groups?search=indirect")["id"]
api("POST", f"/{REALM}/groups/{indirect}/role-mappings/realm", [super_role])
status, _ = as_connector("PUT", f"/users/{user}/groups/{indirect}")
print(f"G3 Connector nimmt in eine Gruppe mit dieser Rolle auf: HTTP {status}")
api("DELETE", f"/{REALM}/users/{user}/groups/{indirect}") if status < 300 else None

# G4 Wege zum Client-Geheimnis
paths = ["/clients?clientId=robot", "/clients", f"/clients/{robot}", f"/clients/{robot}/client-secret",
         f"/clients/{robot}/client-secret/rotated", f"/clients/{robot}/installation/providers"]
_, info = call("GET", "/admin/serverinfo", token=admin())
providers = sorted(p["id"] for group in info.get("clientInstallations", {}).values() for p in group)
paths += [f"/clients/{robot}/installation/providers/{p}" for p in providers]
for path in paths:
    status, text = raw(path, own())
    print(f"G4 GET {path.replace(robot, '<robot>')}: HTTP {status}, enthaelt Geheimnis={robot_secret in text}")

# G5 PUT allein mit enabled an einem Account mit Namen, E-Mail und Attributen
current = api("GET", f"/{REALM}/users/{user}")[1]
api("PUT", f"/{REALM}/users/{user}", {**current, "firstName": "A", "lastName": "B", "email": "a@example.invalid",
                                      "emailVerified": True, "attributes": {"costCenter": ["42"]},
                                      "requiredActions": ["UPDATE_PASSWORD"]})
before = api("GET", f"/{REALM}/users/{user}")[1]
status, _ = as_connector("PUT", f"/users/{user}", {"enabled": False})
after = api("GET", f"/{REALM}/users/{user}")[1]
print(f"G5 vorher gesetzt: {sorted(k for k in ('firstName', 'lastName', 'email', 'attributes', 'requiredActions') if before.get(k))}")
changed = sorted(k for k in set(before) | set(after) if k not in {"enabled", "access"} and before.get(k) != after.get(k))
print(f"G5 PUT nur mit enabled=false durch den Connector: HTTP {status}, enabled={after['enabled']}, geaendert={changed}")

# G6 Client-Scope nur optional
optional = connector("connector-optional", "optional")
status, _ = call("GET", f"/admin/realms/{REALM}/users?max=1", token=optional())
print(f"G6 kc-admin-api nur optional, Token ohne scope-Parameter: HTTP {status}")
status, _ = call("GET", f"/admin/realms/{REALM}/users?max=1", token=optional("kc-admin-api"))
print(f"G6 kc-admin-api nur optional, Token mit scope=kc-admin-api: HTTP {status}")
