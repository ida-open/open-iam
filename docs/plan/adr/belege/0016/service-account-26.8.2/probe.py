"""Probe: Verhalten des Service-Accounts eines Keycloak-Clients. Aufruf durch run.sh; gibt keine Tokens aus."""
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
robot, secret = client("robot", True)
_, inspector_secret = client("inspector", False)
api("POST", f"/{REALM}/roles", {"name": "reader"})
_, reader = api("GET", f"/{REALM}/roles/reader")
api("POST", f"/{REALM}/clients/{robot}/protocol-mappers/models",
    {"name": "aud-inspector", "protocol": "openid-connect", "protocolMapper": "oidc-audience-mapper",
     "config": {"included.client.audience": "inspector", "access.token.claim": "true"}})

status, body = service_token(secret)
print("T1 Token des Clients:", describe(status, body))
print("T1 Gegenprobe, frisches Token:", introspect(body["access_token"], inspector_secret),
      "aud:", claims(body["access_token"]).get("aud"))

_, account = api("GET", f"/{REALM}/clients/{robot}/service-account-user")
user = account["id"]
print(f"T2 Service-Account: username={account['username']}, enabled={account['enabled']}")
_, found = api("GET", f"/{REALM}/users?username=service-account-robot&exact=true")
print(f"T2 Suche ueber /users?username=...&exact=true findet ihn: {any(u['id'] == user for u in found)}")
_, listed = api("GET", f"/{REALM}/users?max=100")
print(f"T2 Ungefilterte Liste /users enthaelt ihn: {any(u['id'] == user for u in listed)}")

api("POST", f"/{REALM}/users/{user}/role-mappings/realm", [reader])
status, body = service_token(secret)
print("T3 nach Zuweisen der Rolle:", describe(status, body))
old = body["access_token"]

print("T3 Gegenprobe, dieses Token:", introspect(old, inspector_secret))
api("DELETE", f"/{REALM}/users/{user}/role-mappings/realm", [reader])
status, body = service_token(secret)
print("T4 nach Entziehen der Rolle, neues Token:", describe(status, body))
print(f"T4 altes Token: {introspect(old, inspector_secret)}, Rolle reader steht weiter darin: {has_reader(old)}")

api("POST", f"/{REALM}/users/{user}/role-mappings/realm", [reader])
status, body = service_token(secret)
old = body["access_token"]
print("T5 Gegenprobe vor dem Deaktivieren:", introspect(old, inspector_secret))
api("PUT", f"/{REALM}/users/{user}", {**account, "enabled": False})
_, now = api("GET", f"/{REALM}/users/{user}")
print(f"T5 Service-Account deaktiviert: enabled={now['enabled']}")
print("T5 neuer Tokenabruf:", describe(*service_token(secret)))
print("T5 zuvor ausgestelltes Token:", introspect(old, inspector_secret))
_, now = api("GET", f"/{REALM}/users/{user}")
print(f"T5 nach dem Tokenabruf weiterhin deaktiviert: {not now['enabled']}")
_, again = api("GET", f"/{REALM}/clients/{robot}/service-account-user")
print(f"T5 Abruf ueber den Client liefert denselben Benutzer, enabled={again['enabled']}")

api("PUT", f"/{REALM}/users/{user}", {**account, "enabled": True})
status, body = service_token(secret)
print("T6 wieder aktiviert:", describe(status, body))
old = body["access_token"]

_, config = api("GET", f"/{REALM}/clients/{robot}")
print("T7 Gegenprobe vor dem Deaktivieren:", introspect(old, inspector_secret))
api("PUT", f"/{REALM}/clients/{robot}", {**config, "enabled": False})
print("T7 Client deaktiviert, neuer Tokenabruf:", describe(*service_token(secret)))
print("T7 zuvor ausgestelltes Token:", introspect(old, inspector_secret))
api("PUT", f"/{REALM}/clients/{robot}", {**config, "enabled": True})
print("T7 Client wieder aktiviert:", describe(*service_token(secret)))

status, result = api("DELETE", f"/{REALM}/users/{user}", expect=(200, 204, 400, 403, 409))
print(f"T8 Service-Account loeschen: HTTP {status}")
print("T8 neuer Tokenabruf danach:", describe(*service_token(secret)))
status, after = api("GET", f"/{REALM}/clients/{robot}/service-account-user", expect=(200, 400, 404))
if status == 200:
    print(f"T8 danach: neuer Benutzer={after['id'] != user}, enabled={after['enabled']}")
else:
    print(f"T8 danach: Abruf ueber den Client HTTP {status}")
