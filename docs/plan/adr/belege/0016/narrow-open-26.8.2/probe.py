"""Probe: Einrichtung B1, die noch offenen Annahmen, allein mit den Rechten des Connectors. Aufruf durch run.sh; gibt keine Tokens aus."""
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


# eigenes Konto und Clients allein mit den Rechten des Connectors finden
status, own = go("GET", "/users?username=service-account-connector-b1&exact=true")
print(f"E1 eigenes Konto suchen: HTTP {status}, gefunden={len(own or []) == 1}")
if own:
    status, result = go("GET", f"/users/{own[0]['id']}/role-mappings/clients/{management}/composite")
    print(f"E1 eigene Verwaltungsrollen ueber die selbst gefundene Kennung: HTTP {status} {names(result)}")
for client_id in ("app", "realm-management", "other"):
    status, found = go("GET", f"/clients?clientId={client_id}")
    print(f"E2 Client '{client_id}' nach clientId: HTTP {status}, gefunden={status == 200 and len(found) == 1}")
api("POST", f"/{REALM}/users", {"username": "person", "enabled": True})
person = first(f"/{REALM}/users?username=person&exact=true")["id"]
status, available = go("GET", f"/users/{person}/role-mappings/clients/{app}/available")
print(f"E3 Kennung einer Client-Rolle ueber die zuweisbaren: HTTP {status} {names(available) if status == 200 else '-'}")

# Aufgaben am Service-Account eines NICHT genannten Clients
status, found = go("GET", "/users?username=service-account-other&exact=true")
print(f"E4 Service-Account eines anderen Clients suchen: HTTP {status}, gefunden={len(found or []) == 1}")
sa = found[0]["id"] if found else api("GET", f"/{REALM}/clients/{other}/service-account-user")[1]["id"]
print(f"E4 Rolle der Liste zuweisen / entziehen: {go('POST', f'/users/{sa}/role-mappings/realm', [listed])[0]} / "
      f"{go('DELETE', f'/users/{sa}/role-mappings/realm', [listed])[0]}")
print(f"E4 Client-Rolle der Liste zuweisen: {go('POST', f'/users/{sa}/role-mappings/clients/{app}', [writer])[0]}")
print(f"E4 Gruppe der Liste beitreten: {go('PUT', f'/users/{sa}/groups/' + groups['listed-group'])[0]}")
print(f"E4 deaktivieren / aktivieren: {go('PUT', f'/users/{sa}', {'enabled': False})[0]} / "
      f"{go('PUT', f'/users/{sa}', {'enabled': True})[0]}")

# Bestand ueber mehrere Seiten
for i in range(3):
    api("POST", f"/{REALM}/users", {"username": f"page{i}", "enabled": True})
pages = [go("GET", f"/users?first={i * 2}&max=2")[1] for i in range(3)]
print(f"E5 Seiten zu je 2: {[len(p) for p in pages]}, verschiedene Konten={len({u['id'] for p in pages for u in p})}")

# Zuordnungen AUSSERHALB der Liste lesen und entziehen
api("POST", f"/{REALM}/users/{person}/role-mappings/realm", [unlisted])
api("POST", f"/{REALM}/users/{person}/role-mappings/clients/{other}", [foreign])
api("PUT", f"/{REALM}/users/{person}/groups/{groups['unlisted-group']}")
_, mappings = go("GET", f"/users/{person}/role-mappings")
print(f"E6 fremde Zuordnungen sichtbar: Realm-Rolle={'unlisted' in names(mappings.get('realmMappings'))}, "
      f"Client-Rolle={'foreign' in names(mappings.get('clientMappings', {}).get('other', {}).get('mappings'))}, "
      f"Gruppe={'unlisted-group' in names(go('GET', f'/users/{person}/groups')[1])}")
print(f"E6 fremde Realm-Rolle entziehen: {go('DELETE', f'/users/{person}/role-mappings/realm', [unlisted])[0]}")

# an sich selbst zuordnen
me = own[0]["id"] if own else None
if me:
    print(f"E7 sich selbst eine Rolle der Liste zuweisen: {go('POST', f'/users/{me}/role-mappings/realm', [listed])[0]}")
    print(f"E7 sich selbst eine Verwaltungsrolle zuweisen: "
          f"{go('POST', f'/users/{me}/role-mappings/clients/{management}', [crole(management, 'manage-users')])[0]}")

# Credentials anderer, auch von Verwaltern
api("POST", f"/{REALM}/users", {"username": "chef", "enabled": True})
chef = first(f"/{REALM}/users?username=chef&exact=true")["id"]
api("POST", f"/{REALM}/users/{chef}/role-mappings/clients/{management}", [crole(management, "realm-admin")])
for label, target in (("gewoehnlicher Benutzer", person), ("Verwalter mit realm-admin", chef)):
    secret_value = os.urandom(12).hex()
    status, _ = go("PUT", f"/users/{target}/reset-password", {"type": "password", "value": secret_value,
                                                             "temporary": False})
    print(f"E8 Kennwort setzen, {label}: HTTP {status}")
    print(f"E8 E-Mail aendern, {label}: HTTP {go('PUT', f'/users/{target}', {'email': 'x' + target[:6] + '@example.invalid'})[0]}")
    print(f"E8 Impersonation, {label}: HTTP {go('POST', f'/users/{target}/impersonation')[0]}")
print(f"E8 Verwalter deaktivieren: HTTP {go('PUT', f'/users/{chef}', {'enabled': False})[0]}")
print(f"E8 Verwalter loeschen: HTTP {go('DELETE', f'/users/{chef}')[0]}")

# Geheimnis eines genannten Clients
status, app_secret_body = api("GET", f"/{REALM}/clients/{app}/client-secret")
status, text = raw(f"/clients/{app}/installation/providers/keycloak-oidc-keycloak-json", token())
print(f"E9 Geheimnis eines genannten Clients: HTTP {status}, enthaelt Geheimnis={app_secret_body['value'] in text}")
