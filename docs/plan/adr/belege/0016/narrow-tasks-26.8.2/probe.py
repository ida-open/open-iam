"""Probe: Einrichtung B1 (feingranular mit view-users): alle Aufgaben und Selbsttest der Erkennung; B2 als Gegenprobe. Aufruf durch run.sh; gibt keine Tokens aus."""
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


def run(label, token):
    def go(method, path, body=None):
        return call(method, f"/admin/realms/{REALM}{path}", token=token(), body=body)

    def line(name, value):
        print(f"{label} {name}: {value}")

    username = f"person-{label.lower()}"
    line("U1 Benutzer anlegen", go("POST", "/users", {"username": username, "enabled": True})[0])
    _, found = api("GET", f"/{REALM}/users?username={username}&exact=true")
    if not found:
        api("POST", f"/{REALM}/users", {"username": username, "enabled": True})
        _, found = api("GET", f"/{REALM}/users?username={username}&exact=true")
    user = found[0]["id"]
    status, result = go("GET", f"/users?username={username}&exact=true")
    line("U2 exakt suchen", f"{status}, gefunden={status == 200 and any(u['id'] == user for u in result)}")
    line("U3 nach Kennung lesen", go("GET", f"/users/{user}")[0])
    line("U4 Stammdaten aendern", go("PUT", f"/users/{user}", {"firstName": "A"})[0])
    line("U5 deaktivieren", go("PUT", f"/users/{user}", {"enabled": False})[0])
    line("U6 aktivieren", go("PUT", f"/users/{user}", {"enabled": True})[0])
    status, result = go("GET", "/users?first=0&max=2")
    line("U7 seitenweiser Bestand", f"{status}, Eintraege={len(result) if status == 200 else '-'}")
    line("U8 Anzahl", go("GET", "/users/count")[0])
    status, result = go("GET", f"/users/{user}/role-mappings/realm/available")
    names = [r["name"] for r in result] if status == 200 else []
    line("R1 zuweisbare Realm-Rollen", f"{status}, listed={'listed' in names}, unlisted={'unlisted' in names}")
    for tag, path, entry in (("R2 Realm-Rolle der Liste", f"/users/{user}/role-mappings/realm", listed),
                             ("R3 Realm-Rolle AUSSERHALB der Liste", f"/users/{user}/role-mappings/realm", unlisted),
                             ("R4 Client-Rolle der Liste", f"/users/{user}/role-mappings/clients/{app}", writer),
                             ("R5 Client-Rolle AUSSERHALB der Liste", f"/users/{user}/role-mappings/clients/{other}", foreign)):
        assigned = go("POST", path, [entry])[0]
        removed = go("DELETE", path, [entry])[0] if assigned < 300 else "-"
        line(tag, f"zuweisen {assigned}, entziehen {removed}")
    line("R6 Zuordnungen lesen", go("GET", f"/users/{user}/role-mappings")[0])
    line("R7 Verwaltungsrolle zuweisen", go("POST", f"/users/{user}/role-mappings/clients/{management}",
                                            [crole(management, "view-users")])[0])
    api("POST", f"/{REALM}/users/{user}/role-mappings/clients/{management}", [crole(management, "view-users")])
    status, result = go("GET", f"/users/{user}/role-mappings/clients/{management}/composite")
    line("R8 unmittelbare Verwaltungsrolle erkennen", f"{status}, {sorted(r['name'] for r in result) if status == 200 else '-'}")
    api("DELETE", f"/{REALM}/users/{user}/role-mappings/clients/{management}", [crole(management, "view-users")])
    status, result = go("GET", "/groups?search=listed-group")
    line("G1 Gruppe finden", status)
    for tag, name in (("G2 Gruppe der Liste", "listed-group"), ("G3 Gruppe AUSSERHALB der Liste", "unlisted-group")):
        joined = go("PUT", f"/users/{user}/groups/{groups[name]}")[0]
        left = go("DELETE", f"/users/{user}/groups/{groups[name]}")[0] if joined < 300 else "-"
        line(tag, f"beitreten {joined}, verlassen {left}")
    line("G4 Zugehoerigkeiten lesen", go("GET", f"/users/{user}/groups")[0])
    visible = []
    for provider in providers:
        status, text = raw(f"/clients/{other}/installation/providers/{provider}", token())
        if other_secret in text:
            visible.append(provider)
    status, text = raw(f"/clients/{other}/client-secret", token())
    line("S1 Geheimnis eines NICHT genannten Clients", f"Wege mit Geheimnis={visible + (['client-secret'] if other_secret in text else [])}, "
         f"gepruefte Endpunkte={len(providers) + 1}")
    status, _ = go("POST", "/clients", {"clientId": "angelegt-" + label})
    line("S2 Client anlegen", status)
    line("S3 anderen Client aendern", go("PUT", f"/clients/{other}", {"clientId": "other", "description": "x"})[0])
    line("U9 Benutzer loeschen", go("DELETE", f"/users/{user}")[0])
    line("U10 geloeschten nach Kennung lesen", go("GET", f"/users/{user}")[0])


view = ("view", "Clients", ["view"], [app, management])
def selftest(label, token, name):
    account = api("GET", f"/{REALM}/users?username=service-account-{name}&exact=true")[1][0]["id"]
    status, result = call("GET", f"/admin/realms/{REALM}/users/{account}/role-mappings/clients/{management}/composite",
                          token=token())
    print(f"{label} Selbsttest, eigene Verwaltungsrollen: {status} {sorted(r['name'] for r in result or []) if status == 200 else '-'}")


fine = [
    ("view", "Clients", ["view"], [app, management]),
    ("users", "Users", ["view", "manage", "map-roles", "manage-group-membership"], []),
    ("roles", "Roles", ["map-role"], [listed["id"], writer["id"]]),
    ("groups", "Groups", ["view", "manage-membership"], [groups["listed-group"]]),
]
query = ["query-users", "query-clients", "query-groups"]
b1 = connector("B1", query + ["view-users"], fine)
selftest("B1", b1, "connector-b1")
run("B1", b1)
b2 = connector("B2", query + ["view-users", "view-realm"], fine)
selftest("B2", b2, "connector-b2")
