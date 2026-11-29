"""Probe: Welche Ergaenzung der Einrichtung B erkennt Verwaltungsrechte, ohne mehr zu erlauben. Aufruf durch run.sh; gibt keine Tokens aus."""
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



api("POST", f"/{REALM}/groups", {"name": "admins"})
admins = first(f"/{REALM}/groups?search=admins")["id"]
api("POST", f"/{REALM}/groups/{admins}/role-mappings/clients/{management}", [crole(management, "view-realm")])
api("POST", f"/{REALM}/groups", {"name": "parent"})
parent = first(f"/{REALM}/groups?search=parent")["id"]
api("POST", f"/{REALM}/groups/{parent}/children", {"name": "child"})
child = api("GET", f"/{REALM}/groups/{parent}/children")[1][0]["id"]
api("POST", f"/{REALM}/groups/{parent}/role-mappings/clients/{management}", [crole(management, "view-events")])
super_role = realm_role("super")
api("POST", f"/{REALM}/roles/super/composites", [crole(management, "manage-realm")])
api("POST", f"/{REALM}/users", {"username": "target", "enabled": True})
target = first(f"/{REALM}/users?username=target&exact=true")["id"]
base = [("view", "Clients", ["view"], [app, management]),
        ("users", "Users", ["view", "manage", "map-roles", "manage-group-membership"], []),
        ("roles", "Roles", ["map-role"], [listed["id"], writer["id"]]),
        ("groups", "Groups", ["view", "manage-membership"], [groups["listed-group"]])]
query = ["query-users", "query-clients", "query-groups"]
variants = (("B1", query + ["view-users"], base),
            ("B2", query + ["view-users", "view-realm"], base),
            ("B3", query + ["view-realm"], base))
for label, roles, fine in variants:
    token = connector(label, roles, fine)

    def go(method, path, body=None):
        return call(method, f"/admin/realms/{REALM}{path}", token=token(), body=body)

    def detect(case):
        status, result = go("GET", f"/users/{target}/role-mappings/clients/{management}/composite")
        print(f"{label} {case}: {status} {sorted(r['name'] for r in result or []) if status == 200 else '-'}")

    detect("ohne Verwaltungsrolle")
    api("POST", f"/{REALM}/users/{target}/role-mappings/clients/{management}", [crole(management, "view-users")])
    detect("unmittelbar view-users")
    api("DELETE", f"/{REALM}/users/{target}/role-mappings/clients/{management}", [crole(management, "view-users")])
    api("PUT", f"/{REALM}/users/{target}/groups/{admins}")
    detect("view-realm ueber Gruppe")
    api("DELETE", f"/{REALM}/users/{target}/groups/{admins}")
    api("PUT", f"/{REALM}/users/{target}/groups/{child}")
    detect("view-events an der Elterngruppe")
    api("DELETE", f"/{REALM}/users/{target}/groups/{child}")
    api("POST", f"/{REALM}/users/{target}/role-mappings/realm", [super_role])
    detect("manage-realm ueber zusammengesetzte Realm-Rolle")
    api("DELETE", f"/{REALM}/users/{target}/role-mappings/realm", [super_role])
    blocked = [go("POST", f"/users/{target}/role-mappings/realm", [unlisted])[0],
               go("POST", f"/users/{target}/role-mappings/clients/{other}", [foreign])[0],
               go("POST", f"/users/{target}/role-mappings/clients/{management}", [crole(management, "view-users")])[0],
               go("PUT", f"/users/{target}/groups/{groups['unlisted-group']}")[0],
               go("POST", "/clients", {"clientId": "x-" + label})[0],
               go("POST", "/roles", {"name": "x-" + label})[0]]
    leaks = [p for p in providers if other_secret in raw(f"/clients/{other}/installation/providers/{p}", token())[1]]
    if other_secret in raw(f"/clients/{other}/client-secret", token())[1]:
        leaks.append("client-secret")
    print(f"{label} Grenzen (Realm-Rolle, Client-Rolle, Verwaltungsrolle, Gruppe ausserhalb; Client, Rolle anlegen): {blocked}; "
          f"Geheimnis fremder Client ueber: {leaks}")
