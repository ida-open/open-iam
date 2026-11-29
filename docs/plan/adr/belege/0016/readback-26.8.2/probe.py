"""Probe: Liest der Connector seine Zuordnungen wieder? Dazu Selbsttest bei Ueberschuss und geschuetzte Mitglieder (B1). Aufruf durch run.sh; gibt keine Tokens aus."""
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


def seen(label, user):
    s1, mappings = go("GET", f"/users/{user}/role-mappings")
    mappings = mappings or {}
    s2, realm_direct = go("GET", f"/users/{user}/role-mappings/realm")
    s3, realm_effective = go("GET", f"/users/{user}/role-mappings/realm/composite")
    s4, client_direct = go("GET", f"/users/{user}/role-mappings/clients/{app}")
    s5, user_groups = go("GET", f"/users/{user}/groups")
    print(f"{label}: gesamt HTTP {s1}: realm={names(mappings.get('realmMappings'))} "
          f"app={names(mappings.get('clientMappings', {}).get('app', {}).get('mappings'))}; "
          f"realm direkt HTTP {s2} {names(realm_direct)}; realm effektiv HTTP {s3} {names(realm_effective)}; "
          f"app direkt HTTP {s4} {names(client_direct) if s4 == 200 else '-'}; Gruppen HTTP {s5} {names(user_groups)}")


def offered(label, user):
    s1, realm_available = go("GET", f"/users/{user}/role-mappings/realm/available")
    s2, client_available = go("GET", f"/users/{user}/role-mappings/clients/{app}/available")
    print(f"{label}: zuweisbar realm HTTP {s1} {names(realm_available) if s1 == 200 else '-'}, "
          f"app HTTP {s2} {names(client_available) if s2 == 200 else '-'}")


api("POST", f"/{REALM}/users", {"username": "person", "enabled": True})
person = uid("person")
default_role = f"default-roles-{REALM}"
seen("R1 vor dem Zuordnen", person)
offered("R1 vor dem Zuordnen", person)
print("R2 zuweisen: realm", go("POST", f"/users/{person}/role-mappings/realm", [listed])[0],
      "app", go("POST", f"/users/{person}/role-mappings/clients/{app}", [writer])[0],
      "gruppe", go("PUT", f"/users/{person}/groups/{groups['listed-group']}")[0])
seen("R2 nach dem Zuordnen", person)
offered("R2 nach dem Zuordnen", person)
for kind, role, member_path in (("realm", listed, f"/roles/{listed['name']}/users"),
                                ("app", writer, f"/clients/{app}/roles/{writer['name']}/users")):
    status, members = go("GET", member_path)
    print(f"R2 Mitglieder der {kind}-Rolle: HTTP {status}, person dabei={status == 200 and any(m['id'] == person for m in members)}")
status, members = go("GET", f"/groups/{groups['listed-group']}/members")
print(f"R2 Mitglieder der Gruppe: HTTP {status}, person dabei={status == 200 and any(m['id'] == person for m in members)}")
print("R3 entziehen: realm", go("DELETE", f"/users/{person}/role-mappings/realm", [listed])[0],
      "app", go("DELETE", f"/users/{person}/role-mappings/clients/{app}", [writer])[0],
      "gruppe", go("DELETE", f"/users/{person}/groups/{groups['listed-group']}")[0])
seen("R3 nach dem Entziehen", person)

# Berechtigung einer Rolle fehlt nachtraeglich: bleibt die Zuordnung sichtbar?
go("POST", f"/users/{person}/role-mappings/realm", [listed])
go("POST", f"/users/{person}/role-mappings/clients/{app}", [writer])
base = f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server"
_, found = call("GET", f"{base}/permission?name=B1-roles", token=admin())
status, _ = call("DELETE", f"{base}/permission/scope/{found[0]['id']}", token=admin())
print(f"R4 Berechtigung 'Roles' entfernt: HTTP {status}")
seen("R4 danach", person)
offered("R4 danach", person)
print("R4 entziehen: realm", go("DELETE", f"/users/{person}/role-mappings/realm", [listed])[0],
      "app", go("DELETE", f"/users/{person}/role-mappings/clients/{app}", [writer])[0])
print(f"R4 tatsaechlich (Administrator): realm={names(api('GET', f'/{REALM}/users/{person}/role-mappings/realm')[1])} "
      f"app={names(api('GET', f'/{REALM}/users/{person}/role-mappings/clients/{app}')[1])}")

# ueberzaehlige Rollen in der Abfrage der eigenen Rollen
own = uid("service-account-connector-b1")


def own_roles(label):
    status, result = go("GET", f"/users/{own}/role-mappings/clients/{management}/composite")
    print(f"{label}: HTTP {status} {names(result) if status == 200 else '-'}")


own_roles("S1 eigene Verwaltungsrollen, Einrichtung B1")
extra = crole(management, "view-events")
api("POST", f"/{REALM}/users/{own}/role-mappings/clients/{management}", [extra])
own_roles("S2 zusaetzlich view-events unmittelbar")
api("DELETE", f"/{REALM}/users/{own}/role-mappings/clients/{management}", [extra])
api("POST", f"/{REALM}/groups", {"name": "extra-group"})
extra_group = first(f"/{REALM}/groups?search=extra-group")["id"]
api("POST", f"/{REALM}/groups/{extra_group}/role-mappings/clients/{management}", [crole(management, "manage-users")])
api("PUT", f"/{REALM}/users/{own}/groups/{extra_group}")
own_roles("S3 zusaetzlich manage-users ueber eine Gruppe")
api("DELETE", f"/{REALM}/users/{own}/groups/{extra_group}")

# geschuetztes Mitglied
account = own
_, deny = call("POST", f"{base}/policy/user", token=admin(),
               body={"name": "deny-connector", "users": [account], "logic": "NEGATIVE"})
api("POST", f"/{REALM}/users", {"username": "chef", "enabled": True})
chef = uid("chef")
api("PUT", f"/{REALM}/users/{chef}/groups/{groups['listed-group']}")
api("POST", f"/{REALM}/users/{chef}/role-mappings/realm", [listed])
api("POST", f"/{REALM}/groups", {"name": "protected"})
protected = first(f"/{REALM}/groups?search=protected")["id"]
api("PUT", f"/{REALM}/users/{chef}/groups/{protected}")
print("P1 Schutz der Gruppe:",
      permission("protect-group", "Groups", ["manage-members", "manage-membership-of-members"], [protected], deny["id"]))
status, got = go("GET", f"/users/{chef}")
s2, found = go("GET", "/users?username=chef&exact=true")
print(f"P2 Mitglied lesen: HTTP {status}, enabled={(got or {}).get('enabled')}; suchen: HTTP {s2}, gefunden={bool(found)}")
seen("P2 Mitglied, Zuordnungen", chef)
print("P3 deaktivieren", go("PUT", f"/users/{chef}", {"enabled": False})[0],
      "| aktivieren", go("PUT", f"/users/{chef}", {"enabled": True})[0],
      "| rolle entziehen", go("DELETE", f"/users/{chef}/role-mappings/realm", [listed])[0],
      "| aus gelisteter Gruppe nehmen", go("DELETE", f"/users/{chef}/groups/{groups['listed-group']}")[0])
print("P4 sitzungen beenden", go("POST", f"/users/{chef}/logout")[0],
      "| actions-email", go("PUT", f"/users/{chef}/execute-actions-email", ["UPDATE_PASSWORD"])[0],
      "| credentials loeschen", go("DELETE", f"/users/{chef}/credentials/00000000-0000-0000-0000-000000000000")[0],
      "| loeschen", go("DELETE", f"/users/{chef}")[0])
status, left = api("GET", f"/{REALM}/users/{chef}", expect=(200, 404))
print(f"P5 Mitglied danach vorhanden={status == 200}")
