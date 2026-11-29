"""Probe: Was ist ein User in Kubernetes? Aufruf durch run.sh; gibt keine Tokens aus."""
import json
import os
import ssl
import urllib.error
import urllib.request

API, PKI = os.environ["API"], os.environ["PKI"]
RBAC = "/apis/rbac.authorization.k8s.io/v1"


def call(method, path, token=None, cert=None, body=None):
    context = ssl.create_default_context(cafile=f"{PKI}/ca.crt")
    if cert:
        context.load_cert_chain(f"{PKI}/{cert}.crt", f"{PKI}/{cert}.key")
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    data = json.dumps(body).encode() if body is not None else None
    request = urllib.request.Request(API + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, context=context, timeout=30) as response:
            return response.status, json.loads(response.read() or b"null")
    except urllib.error.HTTPError as error:
        try:
            return error.code, json.loads(error.read())
        except ValueError:
            return error.code, None


admin = os.environ["ADMIN_TOKEN"]
credentials = {
    "Zertifikat 1 (CN=alice)": {"cert": "alice1"},
    "Zertifikat 2 (CN=alice, anderer Schluessel)": {"cert": "alice2"},
    "Token A (Benutzer alice, uid-a)": {"token": os.environ["TOKEN_A"]},
    "Token B (Benutzer alice, uid-b)": {"token": os.environ["TOKEN_B"]},
}

_, version = call("GET", "/version", token=admin)
print("K0 Server-Version:", version["gitVersion"])
_, core = call("GET", "/api/v1", token=admin)
names = [r["name"] for r in core["resources"]]
print(f"K1 Ressourcen in /api/v1: 'users' enthalten={'users' in names}, 'serviceaccounts' enthalten="
      f"{'serviceaccounts' in names}")
status, _ = call("GET", "/api/v1/users", token=admin)
print("K1 GET /api/v1/users:", status)

for label, credential in credentials.items():
    status, _ = call("GET", "/api/v1/namespaces", **credential)
    print(f"K2 vor der Bindung, {label}: Namespaces lesen HTTP {status}")

call("POST", f"{RBAC}/clusterroles", token=admin,
     body={"metadata": {"name": "ns-read"}, "rules": [{"apiGroups": [""], "resources": ["namespaces"],
                                                     "verbs": ["get", "list"]}]})


def bind(name, user):
    status, _ = call("POST", f"{RBAC}/clusterrolebindings", token=admin,
                     body={"metadata": {"name": name},
                           "roleRef": {"apiGroup": "rbac.authorization.k8s.io", "kind": "ClusterRole",
                                       "name": "ns-read"},
                           "subjects": [{"kind": "User", "apiGroup": "rbac.authorization.k8s.io", "name": user}]})
    return status


print("K3 Bindung an User 'alice' (kein Objekt angelegt):", bind("b-alice", "alice"))
print("K3 Bindung an einen nie benutzten Namen:", bind("b-niemand", "niemand-je-gesehen"))

for label, credential in credentials.items():
    status, _ = call("GET", "/api/v1/namespaces", **credential)
    _, review = call("POST", "/apis/authentication.k8s.io/v1/selfsubjectreviews", body={
        "apiVersion": "authentication.k8s.io/v1", "kind": "SelfSubjectReview"}, **credential)
    info = review["status"]["userInfo"]
    print(f"K4 nach der Bindung, {label}: HTTP {status}, username={info.get('username')}, uid={info.get('uid', '-')}")
