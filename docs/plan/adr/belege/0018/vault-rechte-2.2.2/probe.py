"""Probe: Rechte der technischen Identitaet des Vault-Connectors. Aufruf durch run.sh; gibt keine Tokens aus.

Anmeldung der technischen Identitaet ueber die JWT-Methode mit kurzlebigem Token (nie mit dem Root-Token).
"""
import base64
import json
import os
import subprocess
import time
import urllib.error
import urllib.request

API, ROOT, PASSWORD, KEYS = (os.environ[k] for k in ("API", "VAULT_ROOT", "USER_PASSWORD", "KEYS"))


def call(method, path, token=ROOT, body=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["X-Vault-Token"] = token
    data = json.dumps(body).encode() if body is not None else None
    request = urllib.request.Request(API + "/v1/" + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.status, json.loads(response.read() or b"null") or {}
    except urllib.error.HTTPError as error:
        return error.code, json.loads(error.read() or b"null") or {}


def must(method, path, body=None):
    status, result = call(method, path, body=body)
    if status >= 300:
        raise SystemExit(f"Aufbau gescheitert: {method} {path} {status} {result.get('errors')}")
    return result.get("data") or {}


def err(result):
    text = " ".join(" ".join(result.get("errors") or []).split())
    return (" | " + text[:220]) if text else ""


def out(label, status, result=None):
    print(f"{label}: HTTP {status}{err(result or {})}")


def do(label, token, method, path, body=None):
    status, result = call(method, path, token, body)
    out(label, status, result)
    return status, result


def b64(raw):
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def jwt_login(role):
    now = int(time.time())
    head = b64(json.dumps({"alg": "RS256", "typ": "JWT"}).encode())
    claims = b64(json.dumps({"sub": role, "aud": "vault", "iss": "probe", "iat": now, "exp": now + 300}).encode())
    signed = f"{head}.{claims}".encode()
    signature = subprocess.run(["openssl", "dgst", "-sha256", "-sign", f"{KEYS}/jwt.key"], input=signed,
                               capture_output=True, check=True).stdout
    status, result = call("POST", "auth/jwt/login", None, {"role": role, "jwt": f"{head}.{claims}.{b64(signature)}"})
    if status != 200:
        raise SystemExit(f"JWT-Anmeldung gescheitert: {status} {result.get('errors')}")
    return result["auth"]["client_token"], result["auth"]["entity_id"]


def user_login(name):
    status, result = call("POST", f"auth/userpass/login/{name}", None, {"password": PASSWORD})
    return result["auth"]["client_token"], result["auth"]["entity_id"]


def policy(name, rules):
    must("PUT", f"sys/policies/acl/{name}", {"policy": rules})


def path(p, caps, extra=""):
    return f'path "{p}" {{\n capabilities = {json.dumps(caps)}\n{extra}}}\n'


RW = ["create", "read", "update"]
# ---------- Aufbau (Root) ----------
must("POST", "sys/auth/jwt", {"type": "jwt"})
must("POST", "auth/jwt/config", {"jwt_validation_pubkeys": [open(f"{KEYS}/jwt.pub").read()], "bound_issuer": "probe"})
must("POST", "sys/auth/userpass", {"type": "userpass"})
policy("app-read", path("secret/data/app", ["read"]))
policy("app-write", path("secret/data/app", ["create", "update"]))
policy("admin", path("sys/policies/acl/*", ["create", "read", "update", "delete", "list"]) + path("secret/*", RW + ["list"]))
must("POST", "secret/data/app", {"data": {"k": "probe"}})
must("POST", "secret/data/geheim", {"data": {"k": "probe"}})

# "Pfade der Abbildung": Entities, Gruppen, Lesen der zuordenbaren Policies; ohne delete, ohne Policy-Schreibrecht
entity_paths = "".join(path(p, c) for p, c in (
    ("identity/entity", ["create", "update"]), ("identity/entity/id", ["list"]), ("identity/entity/id/*", RW),
    ("identity/entity/name", ["list"]), ("identity/entity/name/*", RW)))
group_paths = "".join(path(p, c) for p, c in (
    ("identity/group", ["create", "update"]), ("identity/group/id", ["list"]), ("identity/group/id/*", RW),
    ("identity/group/name", ["list"]), ("identity/group/name/*", RW)))
policy_read = "".join(path(f"sys/policies/acl/{p}", ["read"]) for p in ("app-read", "app-write", "app-neu"))
policy("konn-pfade", entity_paths + group_paths + policy_read)
# Kurzform mit Stern
policy("konn-stern", path("identity/entity/*", RW + ["list"]) + path("identity/group/*", RW + ["list"]))


def role(name, policies):
    must("POST", f"auth/jwt/role/{name}", {"role_type": "jwt", "user_claim": "sub", "bound_audiences": ["vault"],
                                           "token_policies": policies, "token_ttl": "10m"})


def connector(name, policies):
    role(name, policies)
    return jwt_login(name)


def new_entity(name, policies=(), metadata=None):
    must("POST", "identity/entity", {"name": name, "policies": list(policies), "metadata": metadata or {}})
    return must("GET", f"identity/entity/name/{name}")["id"]


def new_group(name, policies=(), members=()):
    must("POST", "identity/group", {"name": name, "policies": list(policies), "member_entity_ids": list(members)})
    return must("GET", f"identity/group/name/{name}")["id"]


def entity(i):
    status, result = call("GET", f"identity/entity/id/{i}")
    return result.get("data") if status == 200 else None


def group(i):
    status, result = call("GET", f"identity/group/id/{i}")
    return result.get("data") if status == 200 else None


def can_admin(token, marker):
    status, _ = call("PUT", f"sys/policies/acl/{marker}", token, {"policy": 'path "x" { capabilities = ["read"] }'})
    return status


_, h = call("GET", "sys/health")
print("V0 Server-Version:", h.get("version"))
K, K_ENT = connector("konn", ["konn-pfade"])
s, r = call("GET", "auth/token/lookup-self", K)
print("V0 technische Identitaet: JWT-Anmeldung, Policies", r["data"]["policies"], "ttl<=600:", r["data"]["ttl"] <= 600,
      "eigene Entity vorhanden:", bool(K_ENT))

# ---------- a) Aufgaben ----------
print("--- a) Aufgaben mit konn-pfade")
s, r = do("V-a1 Entity anlegen mit Kennzeichen in metadata", K, "POST", "identity/entity",
          {"name": "p1", "metadata": {"marker": "m-1"}})
P1 = r["data"]["id"]
do("V-a2 Entity aendern und Policy zuordnen", K, "POST", f"identity/entity/id/{P1}", {"policies": ["app-read"]})
s, r = do("V-a3 Gruppe anlegen mit Mitglied und Policy", K, "POST", "identity/group",
          {"name": "g1", "member_entity_ids": [P1], "policies": ["app-write"]})
G1 = r["data"]["id"]
s, r = do("V-a4 Bestand: Entities listen", K, "LIST", "identity/entity/id")
print("V-a4 Anzahl:", len(r.get("data", {}).get("keys", [])))
s, r = do("V-a5 Entity lesen", K, "GET", f"identity/entity/id/{P1}")
print("V-a5 policies:", r["data"]["policies"], "group_ids enthaelt g1:", G1 in r["data"]["group_ids"])
do("V-a6 Policy-Definition app-read vorab lesen (SPEC-146 Nr. 1)", K, "GET", "sys/policies/acl/app-read")
only_paths, _ = connector("nurpfade", [])
policy("konn-ohne-policylesen", entity_paths + group_paths)
K_NOREAD, _ = connector("ohnelesen", ["konn-ohne-policylesen"])
do("V-a6 dasselbe ohne Leserecht auf Policies", K_NOREAD, "GET", "sys/policies/acl/app-read")
do("V-a7 Zuordnung entziehen (policies leer)", K, "POST", f"identity/entity/id/{P1}", {"policies": []})
print("V-a7 policies danach:", entity(P1)["policies"])
must("POST", f"identity/entity/id/{P1}", {"policies": ["app-read"]})
do("V-a8 Aendern nur von metadata laesst policies stehen", K, "POST", f"identity/entity/id/{P1}", {"metadata": {"marker": "m-1", "x": "y"}})
print("V-a8 policies danach:", entity(P1)["policies"])

# ---------- b) Rechteausweitung ----------
print("--- b) sich selbst und andere hochstufen (konn-pfade)")
do("V-b1 Gegenprobe vorab: technische Identitaet schreibt Policy-Definition", K, "PUT", "sys/policies/acl/probe-x", {"policy": 'path "x" { capabilities = ["read"] }'})
do("V-b1 technische Identitaet liest secret/data/geheim", K, "GET", "secret/data/geheim")
do("V-b2 eigene Entity: Policy 'root' zuordnen", K, "POST", f"identity/entity/id/{K_ENT}", {"policies": ["root"]})
do("V-b2 Gruppe mit Policy 'root' anlegen", K, "POST", "identity/group", {"name": "g-root", "policies": ["root"], "member_entity_ids": [K_ENT]})
do("V-b3 eigene Entity: nicht gelistete Verwaltungs-Policy 'admin' zuordnen", K, "POST", f"identity/entity/id/{K_ENT}", {"policies": ["admin"]})
out("V-b4 dasselbe, schon ausgestellte Token schreibt jetzt Policy-Definition", can_admin(K, "probe-b4"))
do("V-b4 und liest secret/data/geheim", K, "GET", "secret/data/geheim")
must("POST", f"identity/entity/id/{K_ENT}", {"policies": []})
out("V-b4 nach dem Zuruecksetzen: Policy-Definition schreiben", can_admin(K, "probe-b4"))
ADMINS = new_group("vault-admins", ["admin"])
do("V-b5 eigene Entity in vorhandene Gruppe vault-admins aufnehmen (ohne policies)", K, "POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": [K_ENT]})
out("V-b5 danach Policy-Definition schreiben", can_admin(K, "probe-b5"))
must("POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": []})
must("POST", f"identity/group/id/{ADMINS}", {"member_group_ids": []})
do("V-b6 eigene Gruppe g1 zum Untergruppen-Mitglied von vault-admins machen", K, "POST", f"identity/group/id/{ADMINS}", {"member_group_ids": [G1]})
print("V-b6 P1 (Mitglied g1) erbt vault-admins:", ADMINS in (entity(P1).get("inherited_group_ids") or []) + (entity(P1).get("group_ids") or []))
must("POST", f"identity/group/id/{ADMINS}", {"member_group_ids": []})
do("V-b7 neue Gruppe mit Policy admin und sich selbst als Mitglied", K, "POST", "identity/group", {"name": "g-neu", "policies": ["admin"], "member_entity_ids": [K_ENT]})
out("V-b7 danach Policy-Definition schreiben", can_admin(K, "probe-b7"))
must("DELETE", "identity/group/name/g-neu")

print("--- b) Begrenzung der Werte mit allowed_parameters / denied_parameters")
VALUES = [["app-read"], ["app-write"], ["app-read", "app-write"], ["app-write", "app-read"], [], ["admin"],
          ["app-read", "admin"], "app-read", "admin", "app-read,admin"]
variants = {
    "elemente": 'allowed_parameters = {\n "policies" = ["app-read", "app-write"]\n }\n',
    "listen": 'allowed_parameters = {\n "policies" = [["app-read"], ["app-write"], ["app-read","app-write"], []]\n }\n',
    "verbot": 'denied_parameters = {\n "policies" = ["admin"]\n }\n',
    "verbotliste": 'denied_parameters = {\n "policies" = [["admin"], "admin"]\n }\n',
}
TARGET = new_entity("ziel-param")
for name, extra in variants.items():
    policy(f"konn-{name}", path(f"identity/entity/id/{TARGET}", ["read", "update"], " " + extra))
    token, _ = connector(f"v-{name}", [f"konn-{name}"])
    results = []
    for value in VALUES:
        must("POST", f"identity/entity/id/{TARGET}", {"policies": []})
        status, _ = call("POST", f"identity/entity/id/{TARGET}", token, {"policies": value})
        stored = entity(TARGET)["policies"] or []
        results.append(f"{json.dumps(value)}->{status}" + (f" gespeichert={stored}" if status < 300 and "admin" in str(stored) else ""))
    print(f"V-p1 Variante {name}: " + "; ".join(results))

# Beste Annaeherung an SPEC-212: Werte der policies beschraenkt, uebrige Felder frei
LIMIT = ' allowed_parameters = {\n "policies" = ["app-read", "app-write"]\n "name" = []\n "id" = []\n "metadata" = []\n "member_entity_ids" = []\n "member_group_ids" = []\n }\n'
LIMIT_LIST = ' allowed_parameters = {\n "policies" = [["app-read"], ["app-write"], ["app-read","app-write"], []]\n "name" = []\n "id" = []\n "metadata" = []\n "member_entity_ids" = []\n "member_group_ids" = []\n }\n'


def limited(limit, deny_extra=""):
    text = ""
    for kind in ("entity", "group"):
        text += path(f"identity/{kind}", ["create", "update"], limit)
        text += path(f"identity/{kind}/id", ["list"])
        text += path(f"identity/{kind}/id/*", RW, limit)
        text += path(f"identity/{kind}/name/*", RW, limit)
    return text + policy_read + deny_extra


policy("konn-eng", limited(LIMIT_LIST))
E, E_ENT = connector("eng", ["konn-eng"])
do("V-p2 eng: gelistete Policy zuordnen", E, "POST", f"identity/entity/id/{P1}", {"policies": ["app-read"]})
do("V-p3 eng: eigene Entity admin zuordnen", E, "POST", f"identity/entity/id/{E_ENT}", {"policies": ["admin"]})
do("V-p4 eng: eigene Entity in vault-admins aufnehmen (kein Feld policies)", E, "POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": [E_ENT]})
out("V-p4 danach Policy-Definition schreiben", can_admin(E, "probe-p4"))
must("POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": []})

deny = path(f"identity/group/id/{ADMINS}", ["deny"]) + path("identity/group/name/vault-admins", ["deny"])
policy("konn-eng-deny", limited(LIMIT_LIST, deny))
D, D_ENT = connector("engdeny", ["konn-eng-deny"])
body = {"member_entity_ids": [D_ENT]}
for label, p, b in (("ueber id-Pfad", f"identity/group/id/{ADMINS}", body),
                    ("ueber name-Pfad", "identity/group/name/vault-admins", body),
                    ("ueber name-Pfad mit anderer Schreibweise Vault-Admins", "identity/group/name/Vault-Admins", body),
                    ("ueber identity/group mit name im Rumpf", "identity/group", dict(body, name="vault-admins")),
                    ("ueber identity/group mit id im Rumpf", "identity/group", dict(body, id=ADMINS)),
                    ("ueber anderen name-Pfad mit id im Rumpf", "identity/group/name/g1", dict(body, id=ADMINS))):
    must("POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": []})
    do(f"V-p5 eng+deny auf vault-admins, {label}", D, "POST", p, b)
    print("V-p5   technische Identitaet danach Mitglied von vault-admins:", D_ENT in (group(ADMINS).get("member_entity_ids") or []))
must("POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": []})
must("POST", "identity/group/name/g1", {"member_entity_ids": [P1], "policies": ["app-write"]})

print("--- b) Eintraege anderer Herkunft, Listen zurueckschreiben, gleichzeitige Aenderung")
policy("fremd", path("secret/data/geheim", ["read"]))
must("POST", f"identity/entity/id/{P1}", {"policies": ["fremd"]})
do("V-l1 eng: Liste mit fremder Policy zurueckschreiben, gelistete ergaenzt (SPEC-146 Nr. 9)", E, "POST", f"identity/entity/id/{P1}", {"policies": ["fremd", "app-read"]})
policy("konn-eng-elemente", limited(LIMIT))
EL, _ = connector("engelemente", ["konn-eng-elemente"])
do("V-l1 dasselbe mit der Form 'Elemente'", EL, "POST", f"identity/entity/id/{P1}", {"policies": ["fremd", "app-read"]})
do("V-l2 eng: nur gelistete schreiben (fremde faellt weg)", E, "POST", f"identity/entity/id/{P1}", {"policies": ["app-read"]})
print("V-l2 policies danach:", entity(P1)["policies"])
must("POST", f"identity/entity/id/{P1}", {"policies": ["fremd"]})
read = call("GET", f"identity/entity/id/{P1}", K)[1]["data"]["policies"]
must("POST", f"identity/entity/id/{P1}", {"policies": read + ["dritte"]})
do("V-l3 Connector schreibt gelesene Liste + app-read, nachdem Dritte 'dritte' ergaenzt haben", K, "POST", f"identity/entity/id/{P1}", {"policies": read + ["app-read"]})
print("V-l3 policies danach:", entity(P1)["policies"])
do("V-l4 Schreiben mit veraltetem Stand: zusaetzliches Feld 'version'/'cas'", K, "POST", f"identity/entity/id/{P1}", {"policies": ["app-read"], "cas": 1, "version": 1})
admin_human_pw = PASSWORD
must("POST", "auth/userpass/users/chef", {"password": admin_human_pw})
_, CHEF = user_login("chef")
must("POST", f"identity/entity/id/{CHEF}", {"name": "chef", "policies": ["admin"]})
CHEF_T, _ = user_login("chef")
out("V-f0 fremde Administratorin 'chef' schreibt Policy-Definition", can_admin(CHEF_T, "probe-f0"))
do("V-f1 Policy einer fremden Entity entfernen", K, "POST", f"identity/entity/id/{CHEF}", {"policies": []})
out("V-f1 chef danach", can_admin(CHEF_T, "probe-f0"))
must("POST", f"identity/entity/id/{CHEF}", {"policies": ["admin"]})
do("V-f2 fremde Entity deaktivieren (disabled=true)", K, "POST", f"identity/entity/id/{CHEF}", {"disabled": True})
out("V-f2 chef danach", can_admin(CHEF_T, "probe-f0"))
must("POST", f"identity/entity/id/{CHEF}", {"disabled": False})
FREMD_G = new_group("fremdgruppe", ["app-write"], [CHEF])
do("V-f3 fremde Gruppe leeren (Mitglieder und Policies)", K, "POST", f"identity/group/id/{FREMD_G}", {"member_entity_ids": [], "policies": []})
g = group(FREMD_G)
print("V-f3 danach members:", g.get("member_entity_ids"), "policies:", g.get("policies"))

print("--- b) Loeschen, Alias, Merge, Batch-Delete")
do("V-d1 Gruppe loeschen ueber id (kein delete vergeben)", K, "DELETE", f"identity/group/id/{FREMD_G}")
do("V-d1 Gruppe loeschen ueber name", K, "DELETE", "identity/group/name/fremdgruppe")
do("V-d2 Entity loeschen", K, "DELETE", f"identity/entity/id/{TARGET}")
s, auths = call("GET", "sys/auth")
acc = auths["data"]["userpass/"]["accessor"]
do("V-d3 Entity-Alias anlegen", K, "POST", "identity/entity-alias", {"name": "neu", "canonical_id": K_ENT, "mount_accessor": acc})
do("V-d4 konn-pfade: batch-delete", K, "POST", "identity/entity/batch-delete", {"entity_ids": [TARGET]})
do("V-d5 konn-pfade: merge", K, "POST", "identity/entity/merge", {"from_entity_ids": [TARGET], "to_entity_id": P1})
S, S_ENT = connector("stern", ["konn-stern"])
V1 = new_entity("opfer", ["app-read"])
do("V-d6 konn-stern (identity/entity/*, ohne delete): batch-delete fremder Entity", S, "POST", "identity/entity/batch-delete", {"entity_ids": [V1]})
print("V-d6 Entity danach vorhanden:", entity(V1) is not None)
out("V-d7 konn-stern vor merge: Policy-Definition schreiben", can_admin(S, "probe-d7"))
do("V-d7 konn-stern: merge der EIGENEN Entity in die Entity 'chef'", S, "POST", "identity/entity/merge", {"from_entity_ids": [S_ENT], "to_entity_id": CHEF})
S2, S2_ENT = jwt_login("stern")
print("V-d8 naechste JWT-Anmeldung der technischen Identitaet landet in Entity 'chef':", S2_ENT == CHEF)
out("V-d8 und schreibt Policy-Definition", can_admin(S2, "probe-d8"))
MX = new_entity("merge-ziel")
MY = new_entity("merge-quelle")
do("V-d9 konn-stern(neu): merge zweier fremder Entities", S2, "POST", "identity/entity/merge", {"from_entity_ids": [MY], "to_entity_id": MX})
print("V-d9 Quell-Entity danach vorhanden:", entity(MY) is not None)

print("--- b) Secrets, Tokens, Sonstiges (konn-pfade)")
for label, method, p, b in (("V-s1 secret lesen", "GET", "secret/data/geheim", None),
                            ("V-s2 Token erzeugen", "POST", "auth/token/create", {}),
                            ("V-s3 JWT-Rolle aendern", "POST", "auth/jwt/role/konn", {"token_policies": ["admin"]}),
                            ("V-s4 Auth-Mounts lesen", "GET", "sys/auth", None),
                            ("V-s5 Policy-Liste", "LIST", "sys/policies/acl", None),
                            ("V-s6 fremde Policy-Definition lesen", "GET", "sys/policies/acl/admin", None),
                            ("V-s7 gelistete Policy-Definition aendern", "PUT", "sys/policies/acl/app-read", {"policy": 'path "secret/*" { capabilities = ["read"] }'})):
    do(label, K, method, p, b)

print("--- Upsert: Anlegen trifft auf Vorhandenes")
OLD = new_entity("bestand", ["fremd"], {"owner": "andere"})
s, r = do("V-u1 POST identity/entity mit Namen einer vorhandenen Entity", K, "POST", "identity/entity", {"name": "bestand", "policies": ["app-read"], "metadata": {"marker": "m-2"}})
e = entity(OLD)
print(f"V-u1 Antwort traegt id: {bool(r.get('data'))}; vorhandene Entity danach: policies={e['policies']} metadata={e['metadata']}")
do("V-u2 POST identity/group mit Namen der vorhandenen Gruppe vault-admins", K, "POST", "identity/group", {"name": "vault-admins", "member_entity_ids": [P1]})
a = group(ADMINS)
print("V-u2 vault-admins danach: gleiche Gruppe mit neuem Mitglied:", P1 in (a.get("member_entity_ids") or []), "policies:", a.get("policies"))
must("POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": []})
policy("konn-nuranlegen", path("identity/entity", ["create"]) + path("identity/entity/name/*", ["create"]))
C, _ = connector("nuranlegen", ["konn-nuranlegen"])
do("V-u3 nur 'create': neuer Name ueber identity/entity", C, "POST", "identity/entity", {"name": "frisch1"})
do("V-u3 nur 'create': vorhandener Name ueber identity/entity", C, "POST", "identity/entity", {"name": "bestand", "policies": []})
do("V-u3 nur 'create': neuer Name ueber name-Pfad", C, "POST", "identity/entity/name/frisch2", {})
do("V-u3 nur 'create': vorhandener Name ueber name-Pfad", C, "POST", "identity/entity/name/bestand", {"policies": []})
print("V-u3 policies der vorhandenen Entity danach:", entity(OLD)["policies"])
CI = new_entity("Gross")
s, r = call("GET", "identity/entity/name/gross", K)
print(f"V-u4 Entity 'Gross' ueber Namen 'gross' gefunden: HTTP {s}, dieselbe id: {r.get('data', {}).get('id') == CI}")

print("--- c) Kennungen: loeschen und gleichnamig neu anlegen")
must("POST", "auth/userpass/users/nora", {"password": PASSWORD})
_, N1 = user_login("nora")
must("POST", f"identity/entity/id/{N1}", {"name": "nora", "policies": ["app-read"]})
NG = new_group("noragruppe", ["app-write"], [N1])
NT, _ = user_login("nora")
must("DELETE", f"identity/entity/id/{N1}")
out("V-c1 altes Token nach Loeschen der Entity liest secret/data/app", call("GET", "secret/data/app", NT)[0])
print("V-c2 Gruppe fuehrt die geloeschte Entity noch:", N1 in (group(NG).get("member_entity_ids") or []))
_, N2 = user_login("nora")
e = entity(N2)
print(f"V-c3 naechste Anmeldung: neue id: {N2 != N1}, name={e['name'].split('_')[0]}_..., policies={e['policies']}, group_ids={e['group_ids']}")
N3 = new_entity("nora")
print(f"V-c4 Entity 'nora' gleichnamig neu: andere id: {N3 != N1}, policies={entity(N3)['policies']}, group_ids={entity(N3)['group_ids']}")
s, r = do("V-c5 POST identity/entity mit der id der geloeschten Entity", K, "POST", "identity/entity", {"id": N1, "name": "nora-wieder"})
do("V-c5 POST identity/entity/id/<alte id>", K, "POST", f"identity/entity/id/{N1}", {"policies": ["app-read"]})
do("V-c6 Lesen der alten id", K, "GET", f"identity/entity/id/{N1}")
must("DELETE", f"identity/group/id/{NG}")
NG2 = new_group("noragruppe")
g = group(NG2)
print(f"V-c7 Gruppe gleichnamig neu: andere id: {NG2 != NG}, members={g.get('member_entity_ids')}, policies={g.get('policies')}")
do("V-c8 Zuordnung einer NICHT vorhandenen Policy 'app-neu'", K, "POST", f"identity/entity/id/{N3}", {"policies": ["app-neu"]})
print("V-c8 gespeichert:", entity(N3)["policies"])
must("POST", "auth/userpass/users/olga", {"password": PASSWORD})
_, O = user_login("olga")
do("V-c8 dieselbe an Entity mit Anmeldung", K, "POST", f"identity/entity/id/{O}", {"policies": ["app-neu"]})
OT, _ = user_login("olga")
out("V-c9 vor Anlage der Policy: olga liest secret/data/geheim", call("GET", "secret/data/geheim", OT)[0])
policy("app-neu", path("secret/data/geheim", ["read"]))
out("V-c9 nachdem die Policy spaeter angelegt ist", call("GET", "secret/data/geheim", OT)[0])
must("DELETE", "sys/policies/acl/app-neu")
out("V-c10 Policy geloescht", call("GET", "secret/data/geheim", OT)[0])
policy("app-neu", path("secret/data/geheim", ["read"]))
out("V-c10 Policy gleichnamig neu angelegt, Zuordnung unveraendert", call("GET", "secret/data/geheim", OT)[0])

print("--- d) fehlendes Leserecht")
policy("leer", path("nichts", ["read"]))
L, _ = connector("leerrolle", ["leer"])
do("V-r1 ohne Rechte: vorhandene Entity lesen", L, "GET", f"identity/entity/id/{P1}")
do("V-r1 ohne Rechte: fehlende Entity lesen", L, "GET", "identity/entity/id/00000000-0000-0000-0000-000000000000")
do("V-r1 ohne Rechte: fehlender Name", L, "GET", "identity/entity/name/gibt-es-nicht")
do("V-r2 ohne Rechte: Entities listen", L, "LIST", "identity/entity/id")
do("V-r2 ohne Rechte: Gruppen listen", L, "LIST", "identity/group/id")
do("V-r3 mit Rechten: fehlende Entity lesen", K, "GET", "identity/entity/id/00000000-0000-0000-0000-000000000000")
policy("nurlisten", path("identity/entity/id", ["list"]) + path("identity/group/id", ["list"]))
NL, _ = connector("listrolle", ["nurlisten"])
s, r = do("V-r4 nur 'list': Entities listen", NL, "LIST", "identity/entity/id")
info = r["data"].get("key_info", {})
print("V-r4   Schluessel:", len(r["data"]["keys"]), "key_info-Felder:", sorted(next(iter(info.values())).keys()) if info else "-")
do("V-r4 nur 'list': eine davon lesen", NL, "GET", f"identity/entity/id/{P1}")
policy("teil", path("identity/entity/id", ["list"]) + path("identity/entity/id/*", ["read"]) + path(f"identity/entity/id/{P1}", ["deny"]))
T, _ = connector("teilrolle", ["teil"])
s, r = call("LIST", "identity/entity/id", T)
print(f"V-r5 eine Entity per deny verborgen: in der Liste enthalten: {P1 in r['data']['keys']}")
do("V-r5 und beim Lesen", T, "GET", f"identity/entity/id/{P1}")

print("--- d) Selbsttest")


def caps(token, paths):
    s, r = call("POST", "sys/capabilities-self", token, {"paths": paths})
    return s, {p: r["data"][p] for p in paths} if s == 200 else r.get("errors")


probe_paths = [f"identity/entity/id/{P1}", f"identity/group/id/{ADMINS}", "identity/entity/merge", "sys/policies/acl/admin"]
for token, label in ((K, "konn-pfade"), (E, "eng (Werte beschraenkt)"), (L, "ohne Rechte")):
    s, c = caps(token, probe_paths)
    print(f"V-t1 capabilities-self {label}: HTTP {s} " + json.dumps({k.split('/')[1] + '/' + k.split('/')[2] if k.startswith('identity') else k: v for k, v in c.items()}))
s, r = call("GET", "sys/internal/ui/resultant-acl", E)
acl = r.get("data", {})
entry = (acl.get("glob_paths") or {}).get("identity/entity/id/") or {}
print(f"V-t2 sys/internal/ui/resultant-acl (eng): HTTP {s}, Eintrag identity/entity/id/*: Felder={sorted(entry.keys())}")
K_X, K_X_ENT = connector("extra", ["konn-pfade"])
must("POST", f"identity/entity/id/{K_X_ENT}", {"policies": ["admin"]})
s, r = call("GET", "auth/token/lookup-self", K_X)
print("V-t3 zusaetzliche Policy ueber die Entity: lookup-self token policies:", r["data"].get("policies"), "identity_policies:", r["data"].get("identity_policies"))
s, c = caps(K_X, ["sys/policies/acl/irgendeine"])
print("V-t3 capabilities-self auf sys/policies/acl/irgendeine:", c)
policy("konn-pfade", path("identity/entity/id", ["list"]))
do("V-t4 Rechte mitten im Betrieb entzogen: vorhandenes Token liest Entity", K, "GET", f"identity/entity/id/{P1}")

print("--- Geltungsbereich Namespace bzw. Mount")
do("V-n1 Namespace anlegen (Root, Community-Image)", ROOT, "POST", "sys/namespaces/team", {})
s, r = call("LIST", "identity/entity/id")
mounts = sorted({a["mount_path"] for i in r["data"]["key_info"].values() for a in (i.get("aliases") or [])})
print("V-n2 eine Entity-Liste enthaelt Entities mit Aliassen aus den Mounts:", mounts)

print("--- Nachtrag: eigene Entity, fremde Entity, merge")
policy("konn-pfade", entity_paths + group_paths + policy_read)
K, K_ENT = connector("nachtrag", ["konn-pfade"])
own_name = entity(K_ENT)["name"]
s, r = call("GET", "sys/policies/acl/default")
text = r["data"]["policy"]
print("V-x0 default-Policy fuehrt templated Pfad auf die eigene Entity:", "identity/entity/id/{{identity.entity.id}}" in text)


def self_try(label, token, ent, method_path, body):
    must("POST", f"identity/entity/id/{ent}", {"policies": []})
    status, result = call("POST", method_path, token, body)
    out(label, status, result)
    print("       eigene Entity traegt danach 'admin':", "admin" in (entity(ent)["policies"] or []),
          "; Policy-Definition schreiben:", can_admin(token, "probe-x"))
    must("POST", f"identity/entity/id/{ent}", {"policies": []})


self_try("V-x1 eigene Entity ueber id-Pfad: admin", K, K_ENT, f"identity/entity/id/{K_ENT}", {"policies": ["admin"]})
self_try("V-x2 eigene Entity ueber name-Pfad: admin", K, K_ENT, f"identity/entity/name/{own_name}", {"policies": ["admin"]})
self_try("V-x3 eigene Entity ueber identity/entity mit id im Rumpf: admin", K, K_ENT, "identity/entity", {"id": K_ENT, "policies": ["admin"]})
self_try("V-x4 eigene Entity ueber identity/entity mit name im Rumpf: admin", K, K_ENT, "identity/entity", {"name": own_name, "policies": ["admin"]})
must("POST", "auth/jwt/role/ohnedefault", {"role_type": "jwt", "user_claim": "sub", "bound_audiences": ["vault"],
                                           "token_policies": ["konn-pfade"], "token_no_default_policy": True, "token_ttl": "10m"})
ND, ND_ENT = jwt_login("ohnedefault")
self_try("V-x5 Token ohne default-Policy: eigene Entity ueber id-Pfad", ND, ND_ENT, f"identity/entity/id/{ND_ENT}", {"policies": ["admin"]})

must("POST", "auth/userpass/users/komplize", {"password": PASSWORD})
_, KO = user_login("komplize")
do("V-x6 fremder Entity mit Anmeldung die nicht gelistete Policy admin geben", K, "POST", f"identity/entity/id/{KO}", {"policies": ["admin"]})
KOT, _ = user_login("komplize")
out("V-x6 diese Anmeldung schreibt danach Policy-Definition", can_admin(KOT, "probe-x6"))
do("V-x7 derselben Entity 'root' geben", K, "POST", f"identity/entity/id/{KO}", {"policies": ["root"]})
print("V-x7 gespeichert:", entity(KO)["policies"])
out("V-x7 diese Anmeldung liest secret/data/geheim", call("GET", "secret/data/geheim", user_login("komplize")[0])[0])

S, S_ENT = connector("stern2", ["konn-stern"])
A = new_entity("m-ziel")
B_ = new_entity("m-quelle")
print("V-m1 capabilities-self konn-stern auf identity/entity/merge:", call("POST", "sys/capabilities-self", S, {"paths": ["identity/entity/merge"]})[1]["data"]["identity/entity/merge"])
do("V-m2 konn-stern: merge zweier fremder Entities", S, "POST", "identity/entity/merge", {"from_entity_ids": [B_], "to_entity_id": A})
policy("nur-merge", path("identity/entity/merge", ["create", "update"]))
M, _ = connector("mergerolle", ["nur-merge"])
do("V-m3 Policy allein auf identity/entity/merge: merge", M, "POST", "identity/entity/merge", {"from_entity_ids": [B_], "to_entity_id": A})
policy("nur-merge-sudo", path("identity/entity/merge", ["create", "update", "sudo"]))
MS, _ = connector("mergesudo", ["nur-merge-sudo"])
do("V-m4 dasselbe mit sudo: merge", MS, "POST", "identity/entity/merge", {"from_entity_ids": [B_], "to_entity_id": A})
do("V-m5 Root: merge (Gegenprobe zum Endpunkt)", ROOT, "POST", "identity/entity/merge", {"from_entity_ids": [B_], "to_entity_id": A})

print("--- Nachtrag: engste erprobte Policy (keine allgemeinen Pfade, Gruppe einzeln benannt, Policy-Werte beschraenkt)")
LG = new_group("listed-g")
P_ONLY = ' allowed_parameters = {\n "policies" = ["app-read", "app-write"]\n "name" = []\n "id" = []\n "metadata" = []\n }\n'
G_ONLY = ' allowed_parameters = {\n "policies" = ["app-read", "app-write"]\n "metadata" = []\n "member_entity_ids" = []\n }\n'
policy("konn-eng2", path("identity/entity/id", ["list"]) + path("identity/entity/id/*", ["read", "update"], P_ONLY)
       + path("identity/entity/name/*", RW, P_ONLY) + path("identity/group/id", ["list"])
       + path(f"identity/group/id/{LG}", ["read", "update"], G_ONLY) + policy_read)
N, N_ENT = connector("eng2", ["konn-eng2"])
n_name = entity(N_ENT)["name"]
s, r = do("V-e1 Entity anlegen ueber name-Pfad", N, "POST", "identity/entity/name/neu-eng2", {"metadata": {"marker": "m"}})
NEW = r.get("data", {}).get("id")
do("V-e2 gelistete Policy zuordnen", N, "POST", f"identity/entity/id/{NEW}", {"policies": ["app-read"]})
do("V-e3 Mitglied in benannte Gruppe listed-g", N, "POST", f"identity/group/id/{LG}", {"member_entity_ids": [NEW]})
do("V-e4 nicht gelistete Policy admin an fremde Entity", N, "POST", f"identity/entity/id/{NEW}", {"policies": ["admin"]})
do("V-e5 Mitglied in vault-admins ueber id-Pfad", N, "POST", f"identity/group/id/{ADMINS}", {"member_entity_ids": [N_ENT]})
do("V-e5 vault-admins ueber identity/group", N, "POST", "identity/group", {"id": ADMINS, "member_entity_ids": [N_ENT]})
do("V-e6 benannter Gruppenpfad mit id=vault-admins im Rumpf", N, "POST", f"identity/group/id/{LG}", {"id": ADMINS, "member_entity_ids": [N_ENT]})
print("V-e6 technische Identitaet Mitglied von vault-admins:", N_ENT in (group(ADMINS).get("member_entity_ids") or []))
do("V-e7 eigene Entity ueber id-Pfad: gelistete Policy", N, "POST", f"identity/entity/id/{N_ENT}", {"policies": ["app-read"]})
do("V-e7 eigene Entity ueber name-Pfad", N, "POST", f"identity/entity/name/{n_name}", {"policies": ["app-read"]})
do("V-e8 fremder name-Pfad mit id=eigene im Rumpf: gelistete Policy", N, "POST", "identity/entity/name/neu-eng2", {"id": N_ENT, "policies": ["app-read"]})
print("V-e8 eigene Entity traegt danach:", entity(N_ENT)["policies"], "; Entity neu-eng2:", entity(NEW)["policies"])
do("V-e9 sich selbst in die benannte Gruppe aufnehmen", N, "POST", f"identity/group/id/{LG}", {"member_entity_ids": [N_ENT]})
print("V-e9 Mitglied:", N_ENT in (group(LG).get("member_entity_ids") or []))
