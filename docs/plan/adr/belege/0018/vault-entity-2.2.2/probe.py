"""Probe: Wer handelt unter einer Vault-Entity? Aufruf durch run.sh; gibt keine Tokens aus."""
import json
import os
import urllib.error
import urllib.request

API, ROOT, PASSWORD = os.environ["API"], os.environ["VAULT_ROOT"], os.environ["USER_PASSWORD"]


def call(method, path, token=ROOT, body=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["X-Vault-Token"] = token
    data = json.dumps(body).encode() if body is not None else None
    request = urllib.request.Request(API + "/v1/" + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.status, json.loads(response.read() or b"null")
    except urllib.error.HTTPError as error:
        return error.code, json.loads(error.read() or b"null")


for mount, kind in (("userpass", "userpass"), ("userpass2", "userpass"), ("approle", "approle")):
    call("POST", f"sys/auth/{mount}", body={"type": kind})
_, auths = call("GET", "sys/auth")
accessor = {m: auths["data"][m + "/"]["accessor"] for m in ("userpass", "userpass2", "approle")}


def login_user(mount, user):
    return call("POST", f"auth/{mount}/login/{user}", token=None, body={"password": PASSWORD})[1]["auth"]


call("POST", "auth/userpass/users/team", body={"password": PASSWORD})
first, second = login_user("userpass", "team"), login_user("userpass", "team")
print("V1 zwei Anmeldungen mit demselben Benutzerkonto: dieselbe Entity:", first["entity_id"] == second["entity_id"])

call("POST", "auth/approle/role/robot", body={})
role_id = call("GET", "auth/approle/role/robot/role-id")[1]["data"]["role_id"]
secrets = [call("POST", "auth/approle/role/robot/secret-id")[1]["data"]["secret_id"] for _ in range(2)]
logins = [call("POST", "auth/approle/login", token=None, body={"role_id": role_id, "secret_id": s})[1]["auth"]
          for s in secrets]
print("V2 zwei verschiedene secret_id derselben AppRole: dieselbe Entity:",
      logins[0]["entity_id"] == logins[1]["entity_id"])

entity = first["entity_id"]
call("POST", "sys/policies/acl/extra", body={"policy": 'path "secret/data/x" { capabilities = ["read"] }'})
call("POST", "auth/userpass2/users/someone-else", body={"password": PASSWORD})
status, result = call("POST", "identity/entity-alias",
                      body={"name": "someone-else", "canonical_id": entity,
                            "mount_accessor": accessor["userpass2"]})
print("V3 Alias eines anderen Namens aus zweitem Mount an dieselbe Entity: HTTP", status)
call("POST", f"identity/entity/id/{entity}", body={"policies": ["extra"]})
for label, auth in (("team ueber userpass", login_user("userpass", "team")),
                    ("someone-else ueber userpass2", login_user("userpass2", "someone-else"))):
    print(f"V4 Policy an der Entity wirkt fuer {label}: {'extra' in (auth.get('identity_policies') or [])}, "
          f"gleiche Entity: {auth['entity_id'] == entity}")
status, result = call("POST", "identity/entity-alias",
                      body={"name": "third", "canonical_id": entity, "mount_accessor": accessor["userpass"]})
_, data = call("GET", f"identity/entity/id/{entity}")
on_mount = [a["name"] for a in data["data"]["aliases"] if a["mount_accessor"] == accessor["userpass"]]
print(f"V5 zweiter Alias aus demselben Mount: HTTP {status}, Aliasse dieses Mounts danach: {on_mount}")
