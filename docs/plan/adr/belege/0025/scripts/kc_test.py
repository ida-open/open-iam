"""Probe the native SCIM API of a Keycloak container against the ADR-0025 checkpoints (a)-(e)."""
import os
import json
import sys
import urllib.error
import urllib.parse
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:18080"
REALM = "scimprobe"
SCIM = f"{BASE}/realms/{REALM}/scim/v2"


def req(method, url, body=None, token=None, form=None, ctype="application/json"):
    data = None
    headers = {}
    if form is not None:
        data = urllib.parse.urlencode(form).encode()
        headers["Content-Type"] = "application/x-www-form-urlencoded"
    elif body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = ctype
    if token:
        headers["Authorization"] = "Bearer " + token
    r = urllib.request.Request(url, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(r) as resp:
            raw = resp.read().decode()
            return resp.status, (json.loads(raw) if raw.strip() else None), dict(resp.headers)
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
        try:
            return e.code, json.loads(raw), dict(e.headers)
        except ValueError:
            return e.code, raw, dict(e.headers)


def admin_token():
    s, b, _ = req("POST", f"{BASE}/realms/master/protocol/openid-connect/token",
                  form={"grant_type": "password", "client_id": "admin-cli",
                        "username": os.environ["KC_ADMIN"], "password": os.environ["KC_ADMIN_PASSWORD"]})
    assert s == 200, (s, b)
    return b["access_token"]


def setup():
    at = admin_token()
    A = f"{BASE}/admin/realms"
    req("DELETE", f"{A}/{REALM}", token=at)
    s, b, _ = req("POST", A, {"realm": REALM, "enabled": True, "scimApiEnabled": True}, token=at)
    assert s == 201, (s, b)
    s, b, h = req("POST", f"{A}/{REALM}/clients", {
        "clientId": "scim-client", "publicClient": False, "serviceAccountsEnabled": True,
        "standardFlowEnabled": False, "fullScopeAllowed": False, "secret": os.environ["SCIM_CLIENT_SECRET"],
        "protocolMappers": [{"name": "scim-audience", "protocol": "openid-connect",
                             "protocolMapper": "oidc-audience-mapper",
                             "config": {"included.custom.audience": SCIM,
                                        "access.token.claim": "true"}}]}, token=at)
    assert s == 201, (s, b)
    cid = h["Location"].rsplit("/", 1)[1]
    _, rm, _ = req("GET", f"{A}/{REALM}/clients?clientId=realm-management", token=at)
    rmid = rm[0]["id"]
    _, role, _ = req("GET", f"{A}/{REALM}/clients/{rmid}/roles/manage-users", token=at)
    _, sa, _ = req("GET", f"{A}/{REALM}/clients/{cid}/service-account-user", token=at)
    s, b, _ = req("POST", f"{A}/{REALM}/users/{sa['id']}/role-mappings/clients/{rmid}", [role], token=at)
    assert s == 204, (s, b)
    s, b, _ = req("POST", f"{A}/{REALM}/clients/{cid}/scope-mappings/clients/{rmid}", [role], token=at)
    assert s == 204, (s, b)
    # User profile: drop username-prohibited-characters, map externalId
    _, up, _ = req("GET", f"{A}/{REALM}/users/profile", token=at)
    for a in up["attributes"]:
        if a["name"] == "username":
            a["validations"].pop("username-prohibited-characters", None)
    up["attributes"].append({"name": "scimExternalId", "displayName": "externalId",
                             "permissions": {"view": ["admin"], "edit": ["admin"]},
                             "annotations": {"kc.scim.schema.attribute": "externalId"},
                             "multivalued": False})
    s, b, _ = req("PUT", f"{A}/{REALM}/users/profile", up, token=at)
    assert s == 200, (s, b)
    s, b, _ = req("POST", f"{BASE}/realms/{REALM}/protocol/openid-connect/token",
                  form={"grant_type": "client_credentials", "client_id": "scim-client",
                        "client_secret": os.environ["SCIM_CLIENT_SECRET"]})
    assert s == 200, (s, b)
    return b["access_token"]


def q(filter_):
    return urllib.parse.quote(filter_, safe="")


def main():
    tok = setup()
    out = {}

    s, b, _ = req("GET", f"{SCIM}/ServiceProviderConfig", token=tok)
    out["a_spc"] = {"status": s, "filter": b.get("filter"), "patch": b.get("patch"),
                    "etag": b.get("etag"), "bulk": b.get("bulk")}

    U = "application/scim+json"
    users = {}
    for key, un, ext in [("quote", 'qa"b', 'ext"1'), ("bslash", 'bs\\c', 'ext\\2'),
                         ("space_quote", 'sp" q', 'ext" 3'), ("plain", "plain1", "ext4"),
                         ("upper", "MixedCase", "ExtCase")]:
        s, b, _ = req("POST", f"{SCIM}/Users", {
            "schemas": ["urn:ietf:params:scim:schemas:core:2.0:User"],
            "userName": un, "externalId": ext, "active": True}, token=tok, ctype=U)
        users[key] = b.get("id") if isinstance(b, dict) else None
        out[f"b_create_user_{key}"] = {"status": s, "userName": b.get("userName") if isinstance(b, dict) else b,
                                       "externalId": b.get("externalId") if isinstance(b, dict) else None,
                                       "detail": b.get("detail") if isinstance(b, dict) else None}

    def search(f):
        s, b, _ = req("GET", f"{SCIM}/Users?filter={q(f)}", token=tok)
        if isinstance(b, dict) and "Resources" in b:
            return {"filter": f, "status": s, "totalResults": b.get("totalResults"),
                    "userNames": [r.get("userName") for r in b["Resources"]]}
        return {"filter": f, "status": s, "body": b}

    out["c_filters"] = [
        search('userName eq "qa\\"b"'),
        search('userName eq "bs\\\\c"'),
        search('userName eq "sp\\" q"'),
        search('externalId eq "ext\\"1"'),
        search('externalId eq "ext\\\\2"'),
        search('externalId eq "ext\\" 3"'),
        search('externalId eq "ext\\u00224"'),
        search('externalId eq "\\u0065xt4"'),
        search('userName eq "mixedcase"'),
        search('externalId eq "extcase"'),
        search('(userName eq "plain1" or userName eq "qa\\"b") and active eq true'),
        search('not (userName eq "plain1")'),
        search('userName eq "unterminated'),
        search('userName eq "qa"b"'),
    ]

    s, b, _ = req("GET", f"{SCIM}/Users/{users['plain']}", token=tok)
    rep = b
    rep["externalId"] = "ext4"
    rep["name"] = {"givenName": "P", "familyName": "One"}
    s, b, h = req("PUT", f"{SCIM}/Users/{users['plain']}", rep, token=tok, ctype=U)
    out["b_put_user"] = {"status": s, "name": b.get("name") if isinstance(b, dict) else b}
    s, b, _ = req("PUT", f"{SCIM}/Users/{users['plain']}", dict(rep, externalId="ext4-changed"), token=tok, ctype=U)
    out["b_put_user_change_externalId"] = {"status": s, "body": b if s >= 400 else b.get("externalId")}

    s, g, _ = req("POST", f"{SCIM}/Groups", {"schemas": ["urn:ietf:params:scim:schemas:core:2.0:Group"],
                                              "displayName": "grp1", "externalId": "g\"1"}, token=tok, ctype=U)
    out["b_create_group"] = {"status": s, "body": g}
    gid = g["id"]
    s, b, _ = req("GET", f"{SCIM}/Groups?filter={q('externalId eq \"g\\\"1\"')}", token=tok)
    out["c_group_filter_externalId_quote"] = {"status": s, "totalResults": b.get("totalResults") if isinstance(b, dict) else b}
    s, b, _ = req("PUT", f"{SCIM}/Groups/{gid}", {"schemas": ["urn:ietf:params:scim:schemas:core:2.0:Group"],
                                                   "id": gid, "displayName": "grp1-renamed", "externalId": "g\"1"},
                  token=tok, ctype=U)
    out["b_put_group_without_members"] = {"status": s, "displayName": b.get("displayName") if isinstance(b, dict) else b}

    P = "urn:ietf:params:scim:api:messages:2.0:PatchOp"

    def members():
        s, b, _ = req("GET", f"{SCIM}/Groups/{gid}?attributes=members", token=tok)
        return sorted(m["value"] for m in (b.get("members") or []))

    s, b, _ = req("PATCH", f"{SCIM}/Groups/{gid}", {"schemas": [P], "Operations": [
        {"op": "add", "path": "members", "value": [{"value": users["plain"]}, {"value": users["quote"]}]}]},
        token=tok, ctype=U)
    out["d_patch_add_members_array"] = {"status": s, "members": members(),
                                        "expected": sorted([users["plain"], users["quote"]])}
    s, b, _ = req("PATCH", f"{SCIM}/Groups/{gid}", {"schemas": [P], "Operations": [
        {"op": "remove", "path": f'members[value eq "{users["quote"]}"]'}]}, token=tok, ctype=U)
    out["d_patch_remove_member_filter"] = {"status": s, "members": members(), "expected": [users["plain"]]}
    s, b, _ = req("PATCH", f"{SCIM}/Groups/{gid}", {"schemas": [P], "Operations": [
        {"op": "replace", "path": "members", "value": [{"value": users["bslash"]}, {"value": users["upper"]}]}]},
        token=tok, ctype=U)
    out["d_patch_replace_members"] = {"status": s, "body": b if s >= 400 else None, "members": members(),
                                      "expected": sorted([users["bslash"], users["upper"]])}
    s, b, _ = req("PATCH", f"{SCIM}/Groups/{gid}", {"schemas": [P], "Operations": [
        {"op": "remove", "path": "members"}]}, token=tok, ctype=U)
    out["d_patch_remove_all_members"] = {"status": s, "members": members()}
    s, b, _ = req("PATCH", f"{SCIM}/Groups/{gid}", {"schemas": [P], "Operations": [
        {"op": "add", "value": {"members": [{"value": users["plain"]}]}}]}, token=tok, ctype=U)
    out["d_patch_add_without_path"] = {"status": s, "body": b if s >= 400 else None, "members": members()}

    pages = []
    start = 1
    while True:
        s, b, _ = req("GET", f"{SCIM}/Users?startIndex={start}&count=2", token=tok)
        pages.append({"startIndex": b.get("startIndex"), "itemsPerPage": b.get("itemsPerPage"),
                      "totalResults": b.get("totalResults"), "n": len(b.get("Resources") or [])})
        if not b.get("Resources") or start + len(b["Resources"]) > b["totalResults"]:
            break
        start += len(b["Resources"])
    out["e_paging"] = pages

    s, b, _ = req("GET", f"{SCIM}/Users/does-not-exist", token=tok)
    out["error_404"] = {"status": s, "body": b}
    s, b, _ = req("GET", f"{SCIM}/Users", token="invalid")
    out["error_401"] = {"status": s, "body": b}
    s, b, _ = req("POST", f"{SCIM}/Bulk", {"schemas": ["urn:ietf:params:scim:api:messages:2.0:BulkRequest"],
                                            "Operations": []}, token=tok, ctype=U)
    out["bulk"] = {"status": s}
    s, b, h = req("GET", f"{SCIM}/Users/{users['plain']}", token=tok)
    out["etag_header"] = h.get("ETag")
    out["meta_version"] = b.get("meta", {}).get("version")

    for uid in users.values():
        if uid:
            s, _, _ = req("DELETE", f"{SCIM}/Users/{uid}", token=tok)
    out["b_delete_user_status"] = s
    s, _, _ = req("DELETE", f"{SCIM}/Groups/{gid}", token=tok)
    out["b_delete_group_status"] = s
    s, _, _ = req("GET", f"{SCIM}/Groups/{gid}", token=tok)
    out["b_get_deleted_group_status"] = s

    print(json.dumps(out, indent=1, ensure_ascii=False))


if __name__ == "__main__":
    main()
