"""Probe: Welche Abrufe zeigen fremde Zuordnungen? Geschuetzte Mitglieder und zusammengesetzte Client-Rolle (B1). Aufruf durch run.sh; gibt keine Tokens aus."""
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


def show(label, path, pick=lambda r: names(r)):
    status, result = go("GET", path)
    print(f"{label}: HTTP {status} {pick(result) if status == 200 else '-'}")


def aggregate(result):
    return {"realm": names(result.get("realmMappings")),
            "clients": {c: names(v.get("mappings")) for c, v in result.get("clientMappings", {}).items()}}


api("POST", f"/{REALM}/users", {"username": "person", "enabled": True})
person = uid("person")
api("POST", f"/{REALM}/users/{person}/role-mappings/realm", [unlisted])
api("POST", f"/{REALM}/users/{person}/role-mappings/clients/{other}", [foreign])
u = f"/users/{person}/role-mappings"
print("V0 tatsaechlich zugewiesen: realm 'unlisted', Client 'other' Rolle 'foreign' (Client nicht in der Liste)")
show("V1 Gesamtansicht", u, aggregate)
show("V2 realm unmittelbar", u + "/realm")
show("V3 realm effektiv", u + "/realm/composite")
show("V4 Client 'other' unmittelbar (Kennung bekannt)", u + f"/clients/{other}")
show("V5 Client 'other' effektiv (Kennung bekannt)", u + f"/clients/{other}/composite")
show("V6 Benutzer lesen, Rollenfelder", f"/users/{person}",
     lambda r: {k: r[k] for k in ("realmRoles", "clientRoles") if k in r})
print("V7 fremde realm-Rolle entziehen:", go("DELETE", u + "/realm", [unlisted])[0],
      "| fremde Client-Rolle entziehen:", go("DELETE", u + f"/clients/{other}", [foreign])[0])

# zusammengesetzte Client-Rolle mit Verwaltungsrecht, in der Positivliste
api("POST", f"/{REALM}/clients/{app}/roles", {"name": "super"})
superrole = api("GET", f"/{REALM}/clients/{app}/roles/super")[1]
api("POST", f"/{REALM}/roles-by-id/{superrole['id']}/composites", [crole(management, "manage-users")])
base = f"/admin/realms/{REALM}/clients/{permissions}/authz/resource-server"
_, found = call("GET", f"{base}/permission?name=B1-roles", token=admin())
call("DELETE", f"{base}/permission/scope/{found[0]['id']}", token=admin())
_, mine = call("GET", f"{base}/policy?name=connector-b1&exact=true", token=admin())
own_policy = [p for p in mine if p["name"] == "connector-b1"][0]["id"]
print("Z0 Berechtigung Roles samt 'super':",
      permission("B1-roles-super", "Roles", ["map-role"], [listed["id"], writer["id"], superrole["id"]], own_policy))
show("Z1 zuweisbar fuer person, app", u + f"/clients/{app}/available")
status, got = go("GET", f"/clients/{app}/roles/super")
print(f"Z2 Rolle lesen: HTTP {status}, composite={(got or {}).get('composite')}")
status, parts = go("GET", f"/roles-by-id/{superrole['id']}/composites")
print(f"Z3 Bestandteile lesen: HTTP {status} {names(parts) if status == 200 else '-'}")
print("Z4 'super' zuweisen:", go("POST", u + f"/clients/{app}", [superrole])[0])
show("Z5 wirksame Verwaltungsrollen von person danach", u + f"/clients/{management}/composite")

# geschuetztes Mitglied bei vorhandenen Berechtigungen
own = uid("service-account-connector-b1")
_, deny = call("POST", f"{base}/policy/user", token=admin(),
               body={"name": "deny-connector", "users": [own], "logic": "NEGATIVE"})
api("POST", f"/{REALM}/users", {"username": "chef", "enabled": True})
chef = uid("chef")
api("PUT", f"/{REALM}/users/{chef}/groups/{groups['listed-group']}")
api("POST", f"/{REALM}/users/{chef}/role-mappings/realm", [listed])
api("POST", f"/{REALM}/groups", {"name": "protected"})
protected = first(f"/{REALM}/groups?search=protected")["id"]
api("PUT", f"/{REALM}/users/{chef}/groups/{protected}")
c = f"/users/{chef}"
print("P0 vor dem Schutz: rolle entziehen / zuweisen", go("DELETE", c + "/role-mappings/realm", [listed])[0],
      go("POST", c + "/role-mappings/realm", [listed])[0])
print("P1 Schutz:", permission("protect-group", "Groups", ["manage-members", "manage-membership-of-members"],
                              [protected], deny["id"]))
print("P2 geschuetzt: rolle entziehen", go("DELETE", c + "/role-mappings/realm", [listed])[0],
      "| rolle zuweisen", go("POST", c + "/role-mappings/realm", [listed])[0],
      "| client-rolle zuweisen", go("POST", c + f"/role-mappings/clients/{app}", [writer])[0],
      "| aus gelisteter Gruppe", go("DELETE", c + f"/groups/{groups['listed-group']}")[0],
      "| gelisteter Gruppe beitreten", go("PUT", c + f"/groups/{groups['listed-group']}")[0])
print(f"P3 tatsaechlich (Administrator): realm={names(api('GET', f'/{REALM}/users/{chef}/role-mappings/realm')[1])} "
      f"Gruppen={names(api('GET', f'/{REALM}/users/{chef}/groups')[1])}")
