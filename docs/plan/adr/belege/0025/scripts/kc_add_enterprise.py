"""Map one user-profile attribute to the enterprise extension of a Keycloak probe realm."""
import os
import json
import sys
import urllib.parse
import urllib.request

BASE, REALM = sys.argv[1], sys.argv[2]
data = urllib.parse.urlencode({"grant_type": "password", "client_id": "admin-cli",
                               "username": os.environ["KC_ADMIN"], "password": os.environ["KC_ADMIN_PASSWORD"]}).encode()
tok = json.load(urllib.request.urlopen(f"{BASE}/realms/master/protocol/openid-connect/token", data))["access_token"]
h = {"Authorization": "Bearer " + tok, "Content-Type": "application/json"}
url = f"{BASE}/admin/realms/{REALM}/users/profile"
up = json.load(urllib.request.urlopen(urllib.request.Request(url, headers=h)))
up["attributes"].append({"name": "department", "displayName": "department",
                         "permissions": {"view": ["admin"], "edit": ["admin"]},
                         "annotations": {"kc.scim.schema.attribute":
                                         "urn:ietf:params:scim:schemas:extension:enterprise:2.0:User:department"},
                         "multivalued": False})
r = urllib.request.urlopen(urllib.request.Request(url, data=json.dumps(up).encode(), headers=h, method="PUT"))
print(r.status)
