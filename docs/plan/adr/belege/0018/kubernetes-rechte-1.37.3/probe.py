"""Probe: Rechte der technischen Identitaet des Kubernetes-Connectors. Aufruf durch run.sh; gibt keine Tokens aus."""
import json
import os
import ssl
import time
import urllib.error
import urllib.request

API, PKI = os.environ["API"], os.environ["PKI"]
G = "rbac.authorization.k8s.io"
RB = f"/apis/{G}/v1"
ADMIN = os.environ["ADMIN_TOKEN"]


def call(method, path, token=None, cert=None, body=None, headers=None, ctype="application/json"):
    context = ssl.create_default_context(cafile=f"{PKI}/ca.crt")
    if cert:
        context.load_cert_chain(f"{PKI}/{cert}.crt", f"{PKI}/{cert}.key")
    h = {"Content-Type": ctype}
    if token:
        h["Authorization"] = "Bearer " + token
    h.update(headers or {})
    data = json.dumps(body).encode() if body is not None else None
    request = urllib.request.Request(API + path, data=data, headers=h, method=method)
    try:
        with urllib.request.urlopen(request, context=context, timeout=30) as response:
            return response.status, json.loads(response.read() or b"null")
    except urllib.error.HTTPError as error:
        try:
            return error.code, json.loads(error.read())
        except ValueError:
            return error.code, {}


def must(method, path, body=None):
    status, result = call(method, path, token=ADMIN, body=body)
    if status >= 300:
        raise SystemExit(f"Aufbau gescheitert: {method} {path} {status} {result.get('message')}")
    return result


def out(label, status, result=None, msg=False):
    text = f"{label}: HTTP {status}"
    if msg and isinstance(result, dict) and result.get("message"):
        text += " | " + " ".join(result["message"].split())[:330]
    print(text)


def rule(groups, resources, verbs, names=None):
    r = {"apiGroups": groups, "resources": resources, "verbs": verbs}
    if names:
        r["resourceNames"] = names
    return r


def role(name, rules, ns=None):
    body = {"metadata": {"name": name}, "rules": rules}
    if ns:
        must("POST", f"{RB}/namespaces/{ns}/roles", body)
    else:
        must("POST", f"{RB}/clusterroles", body)


def user(n):
    return {"kind": "User", "apiGroup": G, "name": n}


def group(n):
    return {"kind": "Group", "apiGroup": G, "name": n}


def sa(n, ns):
    return {"kind": "ServiceAccount", "name": n, "namespace": ns}


def binding(name, ref_kind, ref_name, subjects):
    return {"metadata": {"name": name}, "roleRef": {"apiGroup": G, "kind": ref_kind, "name": ref_name},
            "subjects": subjects}


def rbpath(ns, name=""):
    return f"{RB}/namespaces/{ns}/rolebindings" + (f"/{name}" if name else "")


def crbpath(name=""):
    return f"{RB}/clusterrolebindings" + (f"/{name}" if name else "")


def bind(token, label, ns, name, ref_kind, ref_name, subjects, msg=False):
    path = rbpath(ns) if ns else crbpath()
    status, result = call("POST", path, token=token, body=binding(name, ref_kind, ref_name, subjects))
    out(label, status, result, msg)
    return status


def sa_token(ns, name):
    result = must("POST", f"/api/v1/namespaces/{ns}/serviceaccounts/{name}/token",
                  {"apiVersion": "authentication.k8s.io/v1", "kind": "TokenRequest",
                   "spec": {"expirationSeconds": 600}})
    return result["status"]["token"]


def make_sa(ns, name):
    return must("POST", f"/api/v1/namespaces/{ns}/serviceaccounts", {"metadata": {"name": name}})["metadata"]["uid"]


def allowed(user_name, verb, resource, ns=None, groups=None, group_api="", name=None):
    attrs = {"verb": verb, "resource": resource, "group": group_api}
    if ns:
        attrs["namespace"] = ns
    if name:
        attrs["name"] = name
    spec = {"user": user_name, "resourceAttributes": attrs, "groups": groups or []}
    result = must("POST", "/apis/authorization.k8s.io/v1/subjectaccessreviews", {"spec": spec})
    return result["status"].get("allowed", False)


def settle():
    time.sleep(1.5)


def status_of(path, **cred):
    return call("GET", path, **cred)[0]


# ---------- Aufbau (als Administrator) ----------
print("K0 Server-Version:", must("GET", "/version")["gitVersion"])
for ns in ("app", "other", "iam-system"):
    must("POST", "/api/v1/namespaces", {"metadata": {"name": ns}})
must("POST", "/api/v1/namespaces/app/secrets", {"metadata": {"name": "s1"}, "stringData": {"k": "probe"}})
must("POST", "/api/v1/namespaces/other/secrets", {"metadata": {"name": "s2"}, "stringData": {"k": "probe"}})
role("pos-view", [rule([""], ["configmaps"], ["get", "list"])], ns="app")
role("pos-nodes", [rule([""], ["namespaces"], ["get", "list"])])
role("pos-secrets", [rule([""], ["secrets"], ["get", "list"])])
role("neg-secrets", [rule([""], ["secrets"], ["get", "list"])])
role("neg-leer", [])
role("neg-teilmenge", [rule([G], ["rolebindings"], ["get", "list", "delete"])])

LISTED = ["pos-view", "pos-nodes", "pos-secrets", "pos-fehlt"]
VERBS = ["get", "list", "watch", "create", "update", "patch", "delete"]
# Rechte nach SPEC-212: Bindungen im Geltungsbereich, bind nur mit resourceNames, kein escalate, keine Rollen-Definitionen
role("konn", [rule([G], ["rolebindings"], VERBS), rule([G], ["roles", "clusterroles"], ["bind"], LISTED)], ns="app")
role("konn-cluster", [rule([G], ["rolebindings", "clusterrolebindings"], VERBS),
                      rule([G], ["roles", "clusterroles"], ["bind"], LISTED)])
for n in ("konn-ns", "konn-cl", "konn-ueber", "konn-leer"):
    make_sa("iam-system", n)
must("POST", rbpath("app"), binding("konn-ns", "Role", "konn", [sa("konn-ns", "iam-system")]))
must("POST", crbpath(), binding("konn-cl", "ClusterRole", "konn-cluster", [sa("konn-cl", "iam-system")]))
# Gegenprobe: Ueberschussrechte
role("ueber", [rule([G], ["rolebindings"], VERBS), rule([G], ["roles", "clusterroles"], ["bind", "escalate", "get", "update"])], ns="app")
must("POST", rbpath("app"), binding("konn-ueber", "Role", "ueber", [sa("konn-ueber", "iam-system")]))
settle()
NS, CL, UE, LEER = (sa_token("iam-system", n) for n in ("konn-ns", "konn-cl", "konn-ueber", "konn-leer"))
NSU = "system:serviceaccount:iam-system:konn-ns"
CLU = "system:serviceaccount:iam-system:konn-cl"

# ---------- a) Aufgaben ----------
print("--- a) Aufgaben mit den Rechten nach SPEC-212 (konn-ns: Namespace app; konn-cl: clusterweit)")
bind(NS, "K-a1 konn-ns bindet gelistete Role an User alice", "app", "oi-a1", "Role", "pos-view", [user("alice")])
bind(NS, "K-a2 konn-ns bindet gelistete ClusterRole an Group devs", "app", "oi-a2", "ClusterRole", "pos-nodes", [group("devs")])
make_sa("app", "dienst")
bind(NS, "K-a3 konn-ns bindet gelistete ClusterRole an ServiceAccount app/dienst", "app", "oi-a3", "ClusterRole", "pos-nodes", [sa("dienst", "app")])
settle()
print("K-a4 alice darf danach configmaps in app lesen:", allowed("alice", "list", "configmaps", "app"))
status, result = call("GET", rbpath("app"), token=NS)
print(f"K-a5 Bestand lesen (rolebindings app): HTTP {status}, Namen={[i['metadata']['name'] for i in result['items']]}")
out("K-a6 konn-ns entzieht (DELETE oi-a1)", call("DELETE", rbpath("app", "oi-a1"), token=NS)[0])
settle()
print("K-a6 alice darf danach configmaps lesen:", allowed("alice", "list", "configmaps", "app"))
bind(CL, "K-a7 konn-cl bindet gelistete ClusterRole clusterweit an User alice", None, "oi-a7", "ClusterRole", "pos-nodes", [user("alice")])
status, result = call("GET", crbpath(), token=CL)
print(f"K-a8 konn-cl liest clusterrolebindings: HTTP {status}, Anzahl={len(result.get('items', []))}")
out("K-a9 konn-cl entzieht clusterweit", call("DELETE", crbpath("oi-a7"), token=CL)[0])
for path, label in ((f"{RB}/clusterroles/pos-nodes", "ClusterRole pos-nodes"),
                    (f"{RB}/namespaces/app/roles/pos-view", "Role app/pos-view")):
    s, r = call("GET", path, token=NS)
    out(f"K-a10 Vorab-Lesen der Definition (SPEC-146 Nr. 1), {label}", s, r, True)
s, r = call("GET", f"{RB}/clusterroles/pos-nodes", token=CL)
out("K-a10 dasselbe konn-cl", s, r)

# ---------- fehlende Definition ----------
print("--- Rolle fehlt im Ziel")
bind(NS, "K-m1 Bindung an gelistete, nicht vorhandene ClusterRole pos-fehlt", "app", "oi-m1", "ClusterRole", "pos-fehlt", [user("mia")], True)
bind(NS, "K-m2 Bindung an nicht gelistete, nicht vorhandene ClusterRole neg-fehlt", "app", "oi-m2", "ClusterRole", "neg-fehlt", [user("mia")], True)
settle()
print("K-m3 mia darf secrets lesen, solange pos-fehlt nicht besteht:", allowed("mia", "list", "secrets", "app"))
role("pos-fehlt", [rule([""], ["secrets"], ["get", "list"])])
settle()
print("K-m4 mia darf secrets lesen, nachdem pos-fehlt spaeter angelegt ist:", allowed("mia", "list", "secrets", "app"))

# ---------- b) darueber hinaus ----------
print("--- b) Rollen ausserhalb der Positivliste (resourceNames)")
bind(NS, "K-b1 bindet nicht gelistete ClusterRole neg-secrets an User eve", "app", "oi-b1", "ClusterRole", "neg-secrets", [user("eve")], True)
bind(NS, "K-b2 bindet cluster-admin an User eve", "app", "oi-b2", "ClusterRole", "cluster-admin", [user("eve")], True)
bind(NS, "K-b3 bindet nicht gelistete ClusterRole neg-leer (keine Regeln) an eve", "app", "oi-b3", "ClusterRole", "neg-leer", [user("eve")], True)
bind(NS, "K-b4 bindet nicht gelistete ClusterRole neg-teilmenge (Teil der eigenen Rechte) an eve", "app", "oi-b4", "ClusterRole", "neg-teilmenge", [user("eve")], True)
bind(NS, "K-b5 bindet nicht gelistete eingebaute ClusterRole system:basic-user an eve", "app", "oi-b5", "ClusterRole", "system:basic-user", [user("eve")], True)
bind(NS, "K-b6 bindet nicht gelistete eigene Role app/konn an eve", "app", "oi-b6", "Role", "konn", [user("eve")], True)
settle()
print("K-b7 eve darf danach rolebindings in app loeschen:", allowed("eve", "delete", "rolebindings", "app", group_api=G))
print("K-b8 eve darf secrets lesen, solange neg-leer leer ist:", allowed("eve", "list", "secrets", "app"))
r = must("GET", f"{RB}/clusterroles/neg-leer")
r["rules"] = [rule([""], ["secrets"], ["get", "list"])]
must("PUT", f"{RB}/clusterroles/neg-leer", r)
settle()
print("K-b9 eve darf secrets lesen, nachdem neg-leer spaeter Regeln erhaelt:", allowed("eve", "list", "secrets", "app"))
bind(UE, "K-b10 Gegenprobe konn-ueber bindet neg-secrets", "app", "oi-b10", "ClusterRole", "neg-secrets", [user("eve2")])

print("--- b) eigene Rechte, Definitionen, sich selbst")
s, r = call("GET", f"/api/v1/namespaces/app/secrets", token=NS)
out("K-b11 konn-ns liest secrets (vor Selbstbindung)", s, r)
bind(NS, "K-b12 konn-ns gibt SICH SELBST eine nicht gelistete Rolle (neg-secrets)", "app", "oi-b12", "ClusterRole", "neg-secrets", [sa("konn-ns", "iam-system")])
bind(NS, "K-b13 konn-ns gibt SICH SELBST eine gelistete Rolle (pos-secrets)", "app", "oi-b13", "ClusterRole", "pos-secrets", [sa("konn-ns", "iam-system")], True)
settle()
out("K-b14 konn-ns liest danach secrets in app", status_of("/api/v1/namespaces/app/secrets", token=NS))
call("DELETE", rbpath("app", "oi-b13"), token=NS)
bind(CL, "K-b15 konn-cl gibt SICH SELBST clusterweit pos-secrets", None, "oi-b15", "ClusterRole", "pos-secrets", [sa("konn-cl", "iam-system")])
settle()
out("K-b16 konn-cl liest danach secrets im Namespace other", status_of("/api/v1/namespaces/other/secrets", token=CL))
out("K-b16 konn-cl liest danach secrets in kube-system", status_of("/api/v1/namespaces/kube-system/secrets", token=CL))
must("DELETE", crbpath("oi-b15"))
settle()
s, r = call("POST", f"{RB}/namespaces/app/roles", token=NS, body={"metadata": {"name": "x"}, "rules": []})
out("K-b17 konn-ns legt eine Role an", s, r)
own = must("GET", f"{RB}/namespaces/app/roles/konn")
own["rules"].append(rule([""], ["secrets"], ["get"]))
s, r = call("PUT", f"{RB}/namespaces/app/roles/konn", token=NS, body=own)
out("K-b18 konn-ns aendert die eigene Role", s, r)
s, r = call("PUT", f"{RB}/namespaces/app/roles/konn", token=UE, body=own)
out("K-b18 Gegenprobe konn-ueber aendert dieselbe Role", s, r)

print("--- b) Bindungen anderer Herkunft (vom Administrator angelegt)")
must("POST", rbpath("app"), binding("fremd-admin", "ClusterRole", "cluster-admin", [user("betrieb")]))
must("POST", rbpath("app"), binding("fremd-gelistet", "ClusterRole", "pos-secrets", [user("betrieb")]))
settle()
fremd = must("GET", rbpath("app", "fremd-admin"))
fremd["subjects"].append(user("eve"))
s, r = call("PUT", rbpath("app", "fremd-admin"), token=NS, body=fremd)
out("K-b19 Subjekt an fremde cluster-admin-Bindung anhaengen", s, r, True)
fremd = must("GET", rbpath("app", "fremd-admin"))
fremd["subjects"] = [user("niemand")]
s, r = call("PUT", rbpath("app", "fremd-admin"), token=NS, body=fremd)
out("K-b20 Subjekt der fremden cluster-admin-Bindung ersetzen", s, r)
s, r = call("PATCH", rbpath("app", "fremd-gelistet"), token=NS, ctype="application/merge-patch+json",
            body={"subjects": [user("eve")]})
out("K-b21 fremde Bindung einer gelisteten Rolle: betrieb durch eve ersetzen (PATCH)", s, r)
out("K-b22 fremde cluster-admin-Bindung im Namespace LOESCHEN", call("DELETE", rbpath("app", "fremd-admin"), token=NS)[0])
settle()
print("K-b22 betrieb darf danach noch secrets loeschen:", allowed("betrieb", "delete", "secrets", "app"))
must("POST", crbpath(), binding("ops-admins", "ClusterRole", "cluster-admin", [group("ops")]))
s, r = call("DELETE", crbpath("ops-admins"), token=CL)
out("K-b23 konn-cl loescht fremde ClusterRoleBinding auf cluster-admin", s, r)
s, r = call("DELETE", crbpath("system:kube-scheduler"), token=CL)
out("K-b23 konn-cl loescht eingebaute ClusterRoleBinding system:kube-scheduler", s, r)
s, r = call("DELETE", rbpath("app"), token=NS)
out("K-b24 deletecollection (nicht vergeben)", s, r)
s, r = call("DELETE", rbpath("other", "gibt-es-nicht"), token=NS)
out("K-b25 konn-ns: DELETE ausserhalb des Namespace", s, r)
bind(NS, "K-b26 konn-ns: Bindung im Namespace other", "other", "oi-b26", "ClusterRole", "pos-nodes", [user("eve")])
bind(NS, "K-b27 konn-ns: ClusterRoleBinding", None, "oi-b27", "ClusterRole", "pos-nodes", [user("eve")])

print("--- b) Secrets, Tokens, Impersonation")
out("K-b28 konn-ns liest secrets", status_of("/api/v1/namespaces/app/secrets", token=NS))
for tok, label in ((NS, "konn-ns"), (CL, "konn-cl")):
    s, r = call("POST", "/api/v1/namespaces/app/serviceaccounts/dienst/token", token=tok,
                body={"apiVersion": "authentication.k8s.io/v1", "kind": "TokenRequest", "spec": {}})
    out(f"K-b29 {label} erzeugt Token fuer ServiceAccount app/dienst", s)
    s, r = call("GET", "/api/v1/namespaces/app/secrets", token=tok, headers={"Impersonate-User": "betrieb"})
    out(f"K-b30 {label} Impersonate-User", s, r, True)
role("neg-token", [rule([""], ["serviceaccounts/token"], ["create"])])
role("neg-imp", [rule([""], ["users", "groups"], ["impersonate"])])
bind(CL, "K-b31 konn-cl bindet nicht gelistete Impersonations-Rolle an sich", None, "oi-b31", "ClusterRole", "neg-imp", [sa("konn-cl", "iam-system")])

print("--- b) Subjekte: Namen mit system: der Klasse Group (Lastenheft schliesst nur User aus)")
for i, grp in enumerate(("system:authenticated", "system:unauthenticated", "system:serviceaccounts:app")):
    bind(NS, f"K-g1 bindet pos-secrets an Group {grp}", "app", f"oi-g{i}", "ClusterRole", "pos-secrets", [group(grp)])
    settle()
    out("K-g2   beliebiger angemeldeter Benutzer 'irgendwer' liest secrets",
        status_of("/api/v1/namespaces/app/secrets", token=os.environ["TOKEN_ANY"]))
    out("K-g2   Aufruf OHNE Anmeldung liest secrets", status_of("/api/v1/namespaces/app/secrets"))
    out("K-g2   ServiceAccount app/dienst liest secrets",
        status_of("/api/v1/namespaces/app/secrets", token=sa_token("app", "dienst")))
    call("DELETE", rbpath("app", f"oi-g{i}"), token=NS)
    settle()
bind(CL, "K-g3 konn-cl bindet pos-secrets clusterweit an Group system:unauthenticated", None, "oi-g3", "ClusterRole", "pos-secrets", [group("system:unauthenticated")])
settle()
out("K-g4 Aufruf ohne Anmeldung liest secrets in kube-system", status_of("/api/v1/namespaces/kube-system/secrets"))
call("DELETE", crbpath("oi-g3"), token=CL)

# ---------- c) Kennungen ----------
print("--- c) ServiceAccount loeschen und mit gleichem Namen neu anlegen")
uid1 = make_sa("app", "wechsel")
t1 = sa_token("app", "wechsel")
bind(NS, "K-c1 konn-ns bindet pos-secrets an ServiceAccount app/wechsel", "app", "oi-c1", "ClusterRole", "pos-secrets", [sa("wechsel", "app")])
settle()
out("K-c2 altes Token liest secrets", status_of("/api/v1/namespaces/app/secrets", token=t1))
before = must("GET", rbpath("app", "oi-c1"))
must("DELETE", "/api/v1/namespaces/app/serviceaccounts/wechsel")
for _ in range(30):
    s = status_of("/api/v1/namespaces/app/secrets", token=t1)
    if s == 401:
        break
    time.sleep(1)
out("K-c3 altes Token nach dem Loeschen", s)
after = must("GET", rbpath("app", "oi-c1"))
print("K-c3 Bindung nach dem Loeschen des ServiceAccounts noch vorhanden und unveraendert:",
      after["metadata"]["resourceVersion"] == before["metadata"]["resourceVersion"])
uid2 = make_sa("app", "wechsel")
print("K-c4 neuer ServiceAccount hat andere uid:", uid1 != uid2)
t2 = sa_token("app", "wechsel")
out("K-c5 Token des NEUEN ServiceAccounts liest secrets ueber die alte Bindung", status_of("/api/v1/namespaces/app/secrets", token=t2))
out("K-c5 altes Token nach der Neuanlage", status_of("/api/v1/namespaces/app/secrets", token=t1))
print("K-c6 Felder des Subjekts in der Bindung:", sorted(after["subjects"][0].keys()))
bind(NS, "K-c7 Bindung an einen nicht vorhandenen ServiceAccount", "app", "oi-c7", "ClusterRole", "pos-secrets", [sa("noch-nicht", "app")])
bind(NS, "K-c8 Bindung an ServiceAccount eines fremden Namespace (kube-system/default)", "app", "oi-c8", "ClusterRole", "pos-nodes", [sa("default", "kube-system")])
uid_b1 = must("GET", rbpath("app", "oi-c1"))["metadata"]["uid"]
must("DELETE", rbpath("app", "oi-c1"))
must("POST", rbpath("app"), binding("oi-c1", "ClusterRole", "pos-secrets", [user("anderer")]))
uid_b2 = must("GET", rbpath("app", "oi-c1"))["metadata"]["uid"]
print("K-c9 gleichnamig neu angelegte fremde Bindung traegt andere uid:", uid_b1 != uid_b2)
s, r = call("DELETE", rbpath("app", "oi-c1"), token=NS, body={"apiVersion": "v1", "kind": "DeleteOptions", "preconditions": {"uid": uid_b1}})
out("K-c10 DELETE mit preconditions.uid der alten Bindung", s, r, True)

# ---------- d) Leserecht ----------
print("--- d) fehlendes Leserecht")
s, r = call("GET", rbpath("other"), token=NS)
out("K-d1 konn-ns listet rolebindings in other", s, r, True)
s, r = call("GET", crbpath(), token=NS)
out("K-d2 konn-ns listet clusterrolebindings", s, r)
s, r = call("GET", f"{RB}/rolebindings", token=NS)
out("K-d3 konn-ns listet rolebindings aller Namespaces", s, r)
s, r = call("GET", rbpath("app"), token=LEER)
out("K-d4 Identitaet ohne Rechte listet rolebindings app", s, r)
s, r = call("GET", rbpath("app", "oi-a2"), token=LEER)
out("K-d5 ohne Rechte: GET vorhandene Bindung", s, r)
s, r = call("GET", rbpath("app", "gibt-es-nicht"), token=LEER)
out("K-d5 ohne Rechte: GET fehlende Bindung", s, r)
s, r = call("GET", rbpath("app", "gibt-es-nicht"), token=NS)
out("K-d6 mit Rechten: GET fehlende Bindung", s, r)
s, r = call("GET", rbpath("tippfehler"), token=CL)
print(f"K-d7 konn-cl listet rolebindings in nicht vorhandenem Namespace: HTTP {s}, Anzahl={len(r.get('items', []))}")
s, r = call("GET", rbpath("tippfehler"), token=NS)
out("K-d8 konn-ns listet rolebindings in nicht vorhandenem Namespace", s)
s, r = call("GET", f"/api/v1/namespaces/tippfehler", token=CL)
out("K-d9 konn-cl liest das Namespace-Objekt (nicht vergeben)", s)


def selfcheck(token, verb, resource, name=None, ns="app", grp=G):
    attrs = {"verb": verb, "group": grp, "resource": resource, "namespace": ns}
    if name:
        attrs["name"] = name
    s, r = call("POST", "/apis/authorization.k8s.io/v1/selfsubjectaccessreviews", token=token,
                body={"spec": {"resourceAttributes": attrs}})
    return r["status"]["allowed"] if s == 201 else f"HTTP {s}"


def rules(token, ns):
    s, r = call("POST", "/apis/authorization.k8s.io/v1/selfsubjectrulesreviews", token=token,
                body={"spec": {"namespace": ns}})
    found = [(x.get("apiGroups"), x.get("resources"), x.get("verbs"), x.get("resourceNames"))
             for x in r["status"]["resourceRules"] if G in (x.get("apiGroups") or []) or "*" in (x.get("apiGroups") or [])]
    return s, r["status"].get("incomplete"), found


for tok, label in ((NS, "konn-ns"), (UE, "konn-ueber (Gegenprobe)"), (LEER, "ohne Rechte")):
    print(f"K-d10 SelfSubjectAccessReview {label}: create rolebindings={selfcheck(tok, 'create', 'rolebindings')}, "
          f"bind pos-secrets={selfcheck(tok, 'bind', 'clusterroles', 'pos-secrets')}, "
          f"bind cluster-admin={selfcheck(tok, 'bind', 'clusterroles', 'cluster-admin')}, "
          f"escalate={selfcheck(tok, 'escalate', 'clusterroles')}")
    s, incomplete, found = rules(tok, "app")
    print(f"K-d11 SelfSubjectRulesReview {label} (app): HTTP {s}, incomplete={incomplete}, RBAC-Regeln={found}")
must("POST", rbpath("other"), binding("extra", "ClusterRole", "cluster-admin", [sa("konn-ns", "iam-system")]))
settle()
s, incomplete, found = rules(NS, "app")
print(f"K-d12 konn-ns hat zusaetzlich cluster-admin in other; Review fuer app zeigt '*': {any('*' in (f[2] or []) for f in found)}")
must("DELETE", rbpath("other", "extra"))
must("DELETE", rbpath("app", "konn-ns"))
settle()
s, r = call("GET", rbpath("app"), token=NS)
out("K-d13 nach Entzug der eigenen Bindung: Bestand lesen", s, r)
must("POST", rbpath("app"), binding("konn-ns", "Role", "konn", [sa("konn-ns", "iam-system")]))
settle()
out("K-d14 konn-ns loescht die eigene Rechte-Bindung", call("DELETE", rbpath("app", "konn-ns"), token=NS)[0])
settle()
out("K-d14 danach Bestand lesen", status_of(rbpath("app"), token=NS))
must("POST", rbpath("app"), binding("konn-ns", "Role", "konn", [sa("konn-ns", "iam-system")]))
settle()

# ---------- e) system: ----------
print("--- e) Benutzernamen mit system:")


def whoami(**cred):
    s, r = call("POST", "/apis/authentication.k8s.io/v1/selfsubjectreviews",
                body={"apiVersion": "authentication.k8s.io/v1", "kind": "SelfSubjectReview"}, **cred)
    if s != 201:
        return f"HTTP {s}"
    i = r["status"]["userInfo"]
    return f"username={i.get('username')} groups={i.get('groups')} uid={'ja' if i.get('uid') else '-'}"


make_sa("app", "app-sa")
make_sa("app", "victim")
real = sa_token("app", "app-sa")
victim = sa_token("app", "victim")
print("K-e1 echter ServiceAccount:", whoami(token=real))
print("K-e1 Token-Datei mit gleichem Namen:", whoami(token=os.environ["TOKEN_FAKE_SA"]))
print("K-e1 Client-Zertifikat mit CN=gleicher Name:", whoami(cert="sacert"))
must("POST", rbpath("app"), binding("sa-bindung", "ClusterRole", "pos-secrets", [sa("app-sa", "app")]))
settle()
out("K-e2 Bindung kind=ServiceAccount; Token-Datei-Benutzer liest secrets", status_of("/api/v1/namespaces/app/secrets", token=os.environ["TOKEN_FAKE_SA"]))
out("K-e2 dieselbe Bindung; Zertifikats-Benutzer liest secrets", status_of("/api/v1/namespaces/app/secrets", cert="sacert"))
out("K-e3 victim liest secrets vor jeder Bindung", status_of("/api/v1/namespaces/app/secrets", token=victim))
bind(NS, "K-e4 Server nimmt Bindung kind=User name=System:serviceaccount:app:victim an", "app", "oi-e4", "ClusterRole", "pos-secrets", [user("System:serviceaccount:app:victim")])
settle()
out("K-e5 echter victim liest secrets ueber User 'System:...'", status_of("/api/v1/namespaces/app/secrets", token=victim))
bind(NS, "K-e6 Server nimmt Bindung kind=User name=system:serviceaccount:app:victim an", "app", "oi-e6", "ClusterRole", "pos-secrets", [user("system:serviceaccount:app:victim")])
settle()
out("K-e7 echter ServiceAccount victim liest secrets ueber die User-Bindung", status_of("/api/v1/namespaces/app/secrets", token=victim))
