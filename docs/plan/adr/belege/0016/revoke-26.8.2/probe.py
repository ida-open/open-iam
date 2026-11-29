"""Probe: Nachtraeglich entzogene Berechtigungen, Gruppen und Rollen mit Verwaltungsrechten, Standard-Rolle (B1). Aufruf durch run.sh; gibt keine Tokens aus."""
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
realm = api("GET", f"/{REALM}")[1]
api("PUT", f"/{REALM}", {**realm, "adminPermissionsEnabled": True})


def first(path):
    return api("GET", path)[1][0]


def crole(client_uuid, name):
    return api("GET", f"/{REALM}/clients/{client_uuid}/roles/{name}")[1]


def realm_role(name):
    api("POST", f"/{REALM}/roles", {"name": name})
    return api("GET", f"/{REALM}/roles/{name}")[1]


app, app_secret = client("app", False)
other, other_secret = client("other", True)
management = first(f"/{REALM}/clients?clientId=realm-management")["id"]
permissions = first(f"/{REALM}/clients?clientId=admin-permissions")["id"]
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "writer"})
api("POST", f"/{REALM}/clients/{other}/roles", {"name": "foreign"})
writer, foreign = crole(app, "writer"), crole(other, "foreign")
listed, unlisted = realm_role("listed"), realm_role("unlisted")
groups = {}
for name in ("listed-group", "unlisted-group"):
    api("POST", f"/{REALM}/groups", {"name": name})
    groups[name] = first(f"/{REALM}/groups?search={name}")["id"]
scope = [s for s in api("GET", f"/{REALM}/client-scopes")[1] if s["name"] == "kc-admin-api"][0]["id"]
providers = sorted(p["id"] for group in call("GET", "/admin/serverinfo", token=admin())[1]
                   .get("clientInstallations", {}).values() for p in group)


def permission(name, resource_type, scopes, resources, policy):
    status, _ = call("POST", f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server/permission/scope",
                     token=admin(), body={"name": name, "resourceType": resource_type, "resources": resources,
                                          "scopes": scopes, "policies": [policy]})
    return status


def connector(label, roles, fine_grained):
    name = "connector-" + label.lower()
    uuid, secret = client(name, True)
    api("PUT", f"/{REALM}/clients/{uuid}/default-client-scopes/{scope}")
    account = api("GET", f"/{REALM}/clients/{uuid}/service-account-user")[1]["id"]
    api("POST", f"/{REALM}/users/{account}/role-mappings/clients/{management}",
        [crole(management, r) for r in roles])
    status, policy = call("POST", f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server/policy/user",
                          token=admin(), body={"name": name, "users": [account], "logic": "POSITIVE"})
    results = [permission(f"{label}-{n}", t, s, r, policy["id"]) for n, t, s, r in fine_grained]
    print(f"{label} Aufbau: Rollen {roles}, Berechtigungen {[(t, s, len(r)) for _, t, s, r in fine_grained]} -> {results}")

    def token():
        return call("POST", f"/realms/{REALM}/protocol/openid-connect/token",
                    form={"grant_type": "client_credentials", "client_id": name, "client_secret": secret})[1]["access_token"]

    return token



fine = [
    ("view", "Clients", ["view"], [app, management]),
    ("users", "Users", ["view", "manage", "map-roles", "manage-group-membership"], []),
    ("roles", "Roles", ["map-role"], [listed["id"], writer["id"]]),
    ("groups", "Groups", ["view", "manage-membership"], [groups["listed-group"]]),
]
token = connector("B1", ["query-users", "query-clients", "query-groups", "view-users"], fine)


def go(method, path, body=None):
    return call(method, f"/admin/realms/{REALM}{path}", token=token(), body=body)



def names(result):
    return sorted(r.get("name") for r in result or [])


def uid(username):
    return api("GET", f"/{REALM}/users?username={username}&exact=true")[1][0]["id"]


base = f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server"
own_policy = [p for p in call("GET", f"{base}/policy?name=connector-b1&exact=true", token=admin())[1]
              if p["name"] == "connector-b1"][0]["id"]


def drop(name):
    _, found = call("GET", f"{base}/permission?name={name}", token=admin())
    return call("DELETE", f"{base}/permission/scope/{found[0]['id']}", token=admin())[0]


api("POST", f"/{REALM}/users", {"username": "person", "enabled": True})
person = uid("person")
u = f"/users/{person}"

# Gruppen und Rollen mit Verwaltungsrechten, obwohl in der Positivliste
api("POST", f"/{REALM}/groups", {"name": "admin-group"})
admin_group = first(f"/{REALM}/groups?search=admin-group")["id"]
api("POST", f"/{REALM}/groups/{admin_group}/role-mappings/clients/{management}", [crole(management, "manage-users")])
api("POST", f"/{REALM}/roles", {"name": "boss"})
boss = api("GET", f"/{REALM}/roles/boss")[1]
api("POST", f"/{REALM}/roles-by-id/{boss['id']}/composites", [crole(management, "manage-users")])
drop("B1-roles")
drop("B1-groups")
print("A0 Berechtigungen samt Rolle 'boss' und Gruppe 'admin-group':",
      permission("roles2", "Roles", ["map-role"], [listed["id"], writer["id"], boss["id"]], own_policy),
      permission("groups2", "Groups", ["view", "manage-membership"], [groups["listed-group"], admin_group], own_policy))
print("A1 Realm-Rolle mit manage-users zuweisen:", go("POST", u + "/role-mappings/realm", [boss])[0])
print("A2 Gruppe mit manage-users beitreten:", go("PUT", u + f"/groups/{admin_group}")[0])
status, got = go("GET", u + f"/role-mappings/clients/{management}/composite")
print(f"A3 wirksame Verwaltungsrollen von person danach: HTTP {status} {names(got)}")
status, got = go("GET", f"/groups/{admin_group}/role-mappings")
print(f"A4 Rollen der Gruppe lesen: HTTP {status}")
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "super"})
superrole = api("GET", f"/{REALM}/clients/{app}/roles/super")[1]
api("POST", f"/{REALM}/roles-by-id/{superrole['id']}/composites", [crole(management, "manage-users")])
api("POST", f"/{REALM}/users", {"username": "carrier", "enabled": True})
carrier = uid("carrier")
api("POST", f"/{REALM}/users/{carrier}/role-mappings/clients/{app}", [superrole])
status, got = go("GET", f"/users/{carrier}/role-mappings/clients/{management}/composite")
print(f"A5 Verwaltungsrecht aus zusammengesetzter Client-Rolle erkennen: HTTP {status} {names(got)}")

# Gruppen-Berechtigung nachtraeglich entfernt
go("PUT", u + f"/groups/{groups['listed-group']}")
print("G0 Mitglied der gelisteten Gruppe, Berechtigung 'Groups' entfernt:", drop("groups2"))
status, got = go("GET", u + "/groups")
print(f"G1 Gruppen lesen: HTTP {status} {names(got)}")
print("G2 Gruppe verlassen:", go("DELETE", u + f"/groups/{groups['listed-group']}")[0])
print(f"G3 tatsaechlich (Administrator): {names(api('GET', f'/{REALM}/users/{person}/groups')[1])}")

# Sicht auf einen Client nachtraeglich entfernt
go("POST", u + f"/role-mappings/clients/{app}", [writer])
status, got = go("GET", "/clients?clientId=app")
print(f"C0 vorher: Client 'app' gefunden={status == 200 and len(got) == 1}")
print("C1 Sicht auf 'app' entfernt:", drop("B1-view"),
      permission("view2", "Clients", ["view"], [management], own_policy))
status, got = go("GET", "/clients?clientId=app")
print(f"C2 Client 'app' suchen: HTTP {status}, gefunden={status == 200 and len(got) == 1}")
status, got = go("GET", u + f"/role-mappings/clients/{app}")
print(f"C3 Zuordnungen des Clients lesen (Kennung bekannt): HTTP {status} {names(got) if status == 200 else '-'}")
print("C4 Client-Rolle entziehen:", go("DELETE", u + f"/role-mappings/clients/{app}", [writer])[0])
print(f"C5 tatsaechlich (Administrator): {names(api('GET', f'/{REALM}/users/{person}/role-mappings/clients/{app}')[1])}")

# Name der Standard-Rolle bei Grossbuchstaben
status, _ = call("POST", "/admin/realms", token=admin(), body={"realm": "MixedCase", "enabled": True})
_, mixed = api("GET", "/MixedCase")
print(f"D1 Realm 'MixedCase' angelegt HTTP {status}; Standard-Rolle={mixed.get('defaultRole', {}).get('name')}")
