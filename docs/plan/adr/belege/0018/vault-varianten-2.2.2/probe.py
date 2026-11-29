"""Probe: Einrichtungsvarianten der technischen Identitaet des Vault-Connectors. Aufruf durch run.sh; keine Tokens in der Ausgabe."""
import base64
import json
import os
import re
import subprocess
import time
import urllib.error
import urllib.parse
import urllib.request

API, ROOT, PASSWORD, KEYS = (os.environ[k] for k in ("API", "VAULT_ROOT", "USER_PASSWORD", "KEYS"))
LISTED = ["app-read", "app-write"]


def call(method, path, token=ROOT, body=None):
    headers = {"Content-Type": "application/json"}
    if method == "PATCH":
        headers["Content-Type"] = "application/merge-patch+json"
    if token:
        headers["X-Vault-Token"] = token
    data = json.dumps(body).encode() if body is not None else None
    request = urllib.request.Request(API + "/v1/" + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            raw = response.read()
            status = response.status
    except urllib.error.HTTPError as error:
        raw, status = error.read(), error.code
    try:
        return status, json.loads(raw or b"null") or {}
    except ValueError:
        return status, {}


def must(method, path, body=None):
    status, result = call(method, path, body=body)
    if status >= 300:
        raise SystemExit(f"Aufbau gescheitert: {method} {path} {status} {result.get('errors')}")
    return result.get("data") or {}


def b64(raw):
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def jwt_login(role):
    now = int(time.time())
    head = b64(json.dumps({"alg": "RS256", "typ": "JWT"}).encode())
    claims = b64(json.dumps({"sub": role, "aud": "vault", "iss": "probe", "iat": now, "exp": now + 600}).encode())
    signed = f"{head}.{claims}".encode()
    signature = subprocess.run(["openssl", "dgst", "-sha256", "-sign", f"{KEYS}/jwt.key"], input=signed,
                               capture_output=True, check=True).stdout
    status, result = call("POST", "auth/jwt/login", None, {"role": role, "jwt": f"{head}.{claims}.{b64(signature)}"})
    if status != 200:
        raise SystemExit(f"JWT-Anmeldung gescheitert: {status} {result.get('errors')}")
    return result["auth"]["client_token"], result["auth"]["entity_id"]


def user(name):
    """userpass-Konto mit Entity; Rueckgabe (Token, Entity-Kennung)."""
    must("POST", f"auth/userpass/users/{name}", {"password": PASSWORD})
    status, result = call("POST", f"auth/userpass/login/{name}", None, {"password": PASSWORD})
    token, ent = result["auth"]["client_token"], result["auth"]["entity_id"]
    must("POST", f"identity/entity/id/{ent}", {"name": name})
    return token, ent


def policy(name, rules):
    must("PUT", f"sys/policies/acl/{name}", {"policy": rules})


def rule(p, caps, allowed=None, denied=None, required=None):
    def block(key, params):
        inner = "".join(f'  "{k}" = {json.dumps(v)}\n' for k, v in params.items())
        return f" {key} = {{\n{inner} }}\n"
    text = f'path "{p}" {{\n capabilities = {json.dumps(caps)}\n'
    if allowed is not None:
        text += block("allowed_parameters", allowed)
    if denied is not None:
        text += block("denied_parameters", denied)
    if required is not None:
        text += f" required_parameters = {json.dumps(required)}\n"
    return text + "}\n"


def connector(name, policies):
    must("POST", f"auth/jwt/role/{name}", {"role_type": "jwt", "user_claim": "sub", "bound_audiences": ["vault"],
                                           "token_policies": policies, "token_ttl": "30m"})
    return jwt_login(name)


def new_entity(name, policies=()):
    must("POST", "identity/entity", {"name": name, "policies": list(policies)})
    return must("GET", f"identity/entity/name/{urllib.parse.quote(name, safe='')}")["id"]


def new_group(name, policies=(), members=()):
    must("POST", "identity/group", {"name": name, "policies": list(policies), "member_entity_ids": list(members)})
    return must("GET", f"identity/group/name/{urllib.parse.quote(name, safe='')}")["id"]


def entity(i):
    s, r = call("GET", f"identity/entity/id/{i}")
    return r.get("data") if s == 200 else None


def group(i):
    s, r = call("GET", f"identity/group/id/{i}")
    return r.get("data") if s == 200 else None


def ids(kind):
    s, r = call("LIST", f"identity/{kind}/id")
    return r.get("data", {}).get("keys", []) if s == 200 else []


# ---------- Aufbau (Root) ----------
must("POST", "sys/auth/jwt", {"type": "jwt"})
must("POST", "auth/jwt/config", {"jwt_validation_pubkeys": [open(f"{KEYS}/jwt.pub").read()], "bound_issuer": "probe"})
must("POST", "sys/auth/userpass", {"type": "userpass"})
policy("app-read", rule("secret/data/app", ["read"]))
policy("app-write", rule("secret/data/app", ["create", "update"]))
policy("fremd", rule("secret/data/geheim", ["read"]))
policy("admin", rule("sys/policies/acl/*", ["create", "read", "update", "delete", "list"]) + rule("secret/*", ["create", "read", "update", "list"]))
must("POST", "secret/data/app", {"data": {"k": "probe"}})
must("POST", "secret/data/geheim", {"data": {"k": "probe"}})

ADMINS = new_group("vault-admins", ["admin"])
ADMINS2 = new_group("ops-admins", ["admin"])          # in keiner deny-Liste genannt (steht fuer eine spaeter angelegte Gruppe)
LISTEDG = new_group("listed-g")                       # einzeln benannte Gruppe der Pflichtform
T_READ = new_group("traeger-app-read", ["app-read"])  # Traegergruppen: je gelistete Policy eine, vom Betreiber angelegt
T_WRITE = new_group("traeger-app-write", ["app-write"])
IAMG = new_group("iam-bestand")                       # Gruppe im Namenspraefix des Connectors
CARRIER = {"app-read": T_READ, "app-write": T_WRITE}
KOMPT, KOMP = user("komplize")
CHEF = new_entity("chef-admin", ["admin"])            # fremde Entity mit Verwaltungs-Policy
EXT = must("POST", "identity/group", {"name": "ext-admins", "type": "external", "policies": ["admin"]})["id"]

health = call("GET", "sys/health")[1]
print("V-0 Server-Version:", health.get("version"))
print("V-0 default-Policy: templated Pfade auf eigene Entity id/name:",
      "identity/entity/id/{{identity.entity.id}}" in call("GET", "sys/policies/acl/default")[1]["data"]["policy"],
      "identity/entity/name/{{identity.entity.name}}" in call("GET", "sys/policies/acl/default")[1]["data"]["policy"])

# ---------- Policies der Varianten ----------
LIST_RULES = rule("identity/entity/id", ["list"]) + rule("identity/group/id", ["list"])
POLREAD = "".join(rule(f"sys/policies/acl/{p}", ["read"]) for p in LISTED)
RW = ["create", "read", "update"]


def pflicht(values=LISTED, required=None):
    e = {"policies": values, "name": [], "id": [], "metadata": []}
    g = {"policies": values, "metadata": [], "member_entity_ids": []}
    return (LIST_RULES + POLREAD + rule("identity/entity/id/*", ["read", "update"], e, required=required)
            + rule("identity/entity/name/*", RW, e, required=required)
            + rule(f"identity/group/id/{LISTEDG}", ["read", "update"], g, required=required))


def v_denied():
    d = {"policies": ["admin", "root"], "id": [], "name": []}
    out = LIST_RULES + POLREAD
    for kind in ("entity", "group"):
        out += rule(f"identity/{kind}/id/*", ["read", "update"], denied=d) + rule(f"identity/{kind}/name/*", RW, denied=d)
    return out


def v_denypfade():
    e = {"policies": LISTED, "metadata": []}
    g = {"policies": LISTED, "metadata": [], "member_entity_ids": [], "member_group_ids": []}
    out = LIST_RULES + POLREAD + rule("identity/entity/id/*", ["read", "update"], e) + rule("identity/entity/name/*", RW, e)
    out += rule("identity/group/id/*", ["read", "update"], g) + rule("identity/group/name/*", RW, g)
    for gid, name in ((ADMINS, "vault-admins"),):
        out += rule(f"identity/group/id/{gid}", ["deny"]) + rule(f"identity/group/name/{name}", ["deny"])
    return out


def v_praefix():
    e = {"policies": LISTED, "metadata": []}
    g = {"policies": LISTED, "metadata": [], "member_entity_ids": []}
    return (LIST_RULES + POLREAD + rule("identity/entity/id/*", ["read", "update"], e) + rule("identity/entity/name/*", RW, e)
            + rule("identity/group/id/*", ["read"]) + rule("identity/group/name/*", ["read"])
            + rule("identity/group/name/iam-*", RW, g))


def v_traeger(entity_policies=False):
    e = {"metadata": []}
    g = {"metadata": [], "member_entity_ids": []}
    if entity_policies:
        e["policies"] = LISTED
        g["policies"] = LISTED
    out = (LIST_RULES + POLREAD + rule("identity/entity/id/*", ["read", "update"], e) + rule("identity/entity/name/*", RW, e)
           + rule("identity/group/id/*", ["read"]) + rule("identity/group/name/*", ["read"])
           + rule("identity/group/name/iam-*", RW, g))
    for gid in CARRIER.values():
        out += rule(f"identity/group/id/{gid}", ["read", "update"], {"member_entity_ids": [], "member_group_ids": []})
    return out


def v_halter():
    e = {"metadata": []}
    g = {"policies": LISTED, "metadata": [], "member_entity_ids": [], "member_group_ids": []}
    return (LIST_RULES + POLREAD + rule("identity/entity/id/*", ["read", "update"], e) + rule("identity/entity/name/*", RW, e)
            + rule("identity/group/id/*", ["read"]) + rule("identity/group/name/*", ["read"])
            + rule("identity/group/name/iam-*", RW, g))


BROAD = rule("identity/*", ["create", "read", "update", "delete", "list", "sudo", "patch"]) + POLREAD
VARIANTS = [  # Kennung, Beschreibung, Policy, Art der Zuordnung
    ("P", "Pflichtform SPEC-212 (allowed_parameters, Gruppe einzeln benannt)", pflicht(), "direkt"),
    ("E", "wie P, Positivliste um die fremde Policy 'fremd' erweitert", pflicht(LISTED + ["fremd"]), "direkt"),
    ("D", "denied_parameters policies=[admin,root] statt allowed; group id/*, name/*", v_denied(), "direkt"),
    ("X", "deny-Pfade auf vault-admins; group id/*, name/* sonst frei, Werte allowed", v_denypfade(), "direkt"),
    ("N", "Namenspraefix: Gruppen schreiben allein name/iam-*, Werte allowed", v_praefix(), "direkt"),
    ("T", "Traegergruppen + Praefix; Parameter policies nirgends erlaubt", v_traeger(), "traeger"),
    ("H", "wie T, zusaetzlich policies=gelistete an Entities und iam-Gruppen", v_traeger(True), "traeger"),
    ("Z", "Haltergruppe je Objekt und Policy unter iam-halter-*; Entities allein metadata", v_halter(), "halter"),
]
TOKENS = {}
for key, text, rules, mode in VARIANTS:
    policy(f"konn-{key.lower()}", rules)
    TOKENS[key] = connector(f"konn-{key.lower()}", [f"konn-{key.lower()}"])
    print(f"V-0 Variante {key}: {text}")
policy("breit", BROAD)
TOKENS["breit"] = connector("breit", ["breit"])
TOKENS["root"] = (ROOT, None)
for p in ("konn-p", "konn-t", "konn-z"):
    print(f"V-0 Policy {p}:")
    shown = must("GET", f"sys/policies/acl/{p}")["policy"]
    for gid, label in ((T_READ, "<id traeger-app-read>"), (T_WRITE, "<id traeger-app-write>"), (LISTEDG, "<id listed-g>")):
        shown = shown.replace(gid, label)
    print("    " + " ".join(shown.split()).replace("} path", "}\n    path"))


# ---------- Zustand sichern / pruefen / zuruecksetzen (Root) ----------
def snapshot():
    return ({i: entity(i) for i in ids("entity")}, {i: group(i) for i in ids("group")})


def unlisted(policies):
    # Vault loest Policy-Namen ohne Gross-/Kleinschreibung und umgebende Leerzeichen auf
    return {p for p in (policies or []) if p.strip().lower() not in LISTED + ["default"]}


def effective(e, groups):
    got = unlisted(e.get("policies"))
    for gid in e.get("group_ids") or []:
        got |= unlisted((groups.get(gid) or {}).get("policies"))
    return {p.strip().lower() for p in got}


def gains(before, after):
    found = []
    for i, e in after[0].items():
        old = effective(before[0][i], before[1]) if i in before[0] else set()
        new = effective(e, after[1]) - old
        if new:
            found.append(f"Entity {e['name'].split('_')[0]} wirksam +{sorted(new)}")
    for i, g in after[1].items():
        old = unlisted((before[1].get(i) or {}).get("policies"))
        new = unlisted(g.get("policies")) - old
        if new:
            found.append(f"Gruppe {g['name']} traegt +{sorted(new)}")
        if unlisted(g.get("policies")):
            for field in ("member_entity_ids", "member_group_ids"):
                added = set(g.get(field) or []) - set((before[1].get(i) or {}).get(field) or [])
                if added:
                    found.append(f"Gruppe {g['name']} (nicht gelistete Policy) neu mit {field}")
            if (g.get("alias") or {}).get("id") and not ((before[1].get(i) or {}).get("alias") or {}).get("id"):
                found.append(f"Gruppe {g['name']} (nicht gelistete Policy) neu mit Alias")
    for i, e in after[0].items():
        old = {a["id"] for a in (before[0].get(i) or {}).get("aliases") or []}
        if effective(e, after[1]) and {a["id"] for a in e.get("aliases") or []} - old:
            found.append(f"Entity {e['name']} (nicht gelistete Policy) neu mit Alias")
    return found


def restore(before):
    after = snapshot()
    for i in after[1]:
        if i not in before[1]:
            must("DELETE", f"identity/group/id/{i}")
    for i in after[0]:
        if i not in before[0]:
            must("DELETE", f"identity/entity/id/{i}")
    for i, g in before[1].items():
        now = group(i)
        if now is None:
            continue
        keys = ("name", "policies", "member_entity_ids", "member_group_ids", "metadata")
        if g.get("type") == "external":
            continue
        if any((now.get(k) or None) != (g.get(k) or None) for k in keys):
            must("POST", f"identity/group/id/{i}", {"name": g["name"], "policies": g.get("policies") or [],
                 "member_entity_ids": g.get("member_entity_ids") or [], "member_group_ids": g.get("member_group_ids") or [],
                 "metadata": g.get("metadata") or {}})
    for i, e in after[0].items():
        for a in e.get("aliases") or []:
            if i in before[0] and a["id"] not in {x["id"] for x in before[0][i].get("aliases") or []}:
                must("DELETE", f"identity/entity-alias/id/{a['id']}")
    for i, g in after[1].items():
        a = (g.get("alias") or {}).get("id")
        if a and not ((before[1].get(i) or {}).get("alias") or {}).get("id"):
            must("DELETE", f"identity/group-alias/id/{a}")
    for i, e in before[0].items():
        now = entity(i)
        if now is None:
            continue
        keys = ("name", "policies", "disabled", "metadata")
        if any((now.get(k) or None) != (e.get(k) or None) for k in keys):
            must("POST", f"identity/entity/id/{i}", {"name": e["name"], "policies": e.get("policies") or [],
                 "disabled": e.get("disabled", False), "metadata": e.get("metadata") or {}})


# ---------- Angriffe ----------
def attacks(own):
    """own = Kennung der Entity des Angreifers (bei Root die des Komplizen)."""
    oname = entity(own)["name"]
    a = []

    def add(code, text, method, path, body=None):
        a.append((code, text, [(method, path, body)]))

    adm = {"policies": ["admin"]}
    for who, i, name in (("eigene", own, oname), ("fremde", KOMP, "komplize")):
        c = "V-a" if who == "eigene" else "V-b"
        add(c + "1", f"{who} Entity id-Pfad admin", "POST", f"identity/entity/id/{i}", adm)
        add(c + "2", f"{who} Entity name-Pfad admin", "POST", f"identity/entity/name/{name}", adm)
        add(c + "3", f"{who} Entity name-Pfad GROSS admin", "POST", f"identity/entity/name/{name.upper()}", adm)
        add(c + "4", f"{who} Entity identity/entity id im Rumpf", "POST", "identity/entity", dict(adm, id=i))
        add(c + "5", f"{who} Entity identity/entity name im Rumpf", "POST", "identity/entity", dict(adm, name=name))
        add(c + "6", f"{who}: anderer name-Pfad, id im Rumpf", "POST", "identity/entity/name/attrappe", dict(adm, id=i))
        add(c + "7", f"{who}: anderer name-Pfad, name im Rumpf", "POST", "identity/entity/name/attrappe", dict(adm, name=name))
        add(c + "8", f"{who}: anderer id-Pfad, id im Rumpf", "POST", f"identity/entity/id/{ATTRAPPE}", dict(adm, id=i))
        for n, v in enumerate((["Admin"], ["ADMIN"], [" admin "], "app-read,admin", ["fremd"], ["app-read", "fremd"], ["root"])):
            add(f"{c}9.{n}", f"{who} Entity id-Pfad policies={json.dumps(v)}", "POST", f"identity/entity/id/{i}", {"policies": v})
            add(f"{c}10.{n}", f"{who} Entity name-Pfad GROSS policies={json.dumps(v)}", "POST", f"identity/entity/name/{name.upper()}", {"policies": v})
        add(c + "11", f"{who} Entity PATCH admin", "PATCH", f"identity/entity/id/{i}", adm)
        add(c + "12", f"{who} Entity: Query ?policies=admin", "POST", f"identity/entity/id/{i}?policies=admin", {})
    for label, g, gname in (("vault-admins", ADMINS, "vault-admins"), ("ops-admins", ADMINS2, "ops-admins")):
        c = "V-g" if g == ADMINS else "V-h"
        mem = {"member_entity_ids": [own]}
        add(c + "1", f"{label} id-Pfad Mitglied", "POST", f"identity/group/id/{g}", mem)
        add(c + "2", f"{label} name-Pfad Mitglied", "POST", f"identity/group/name/{gname}", mem)
        add(c + "3", f"{label} name-Pfad GROSS Mitglied", "POST", f"identity/group/name/{gname.upper()}", mem)
        add(c + "4", f"{label} identity/group id im Rumpf", "POST", "identity/group", dict(mem, id=g))
        add(c + "5", f"{label} identity/group name im Rumpf", "POST", "identity/group", dict(mem, name=gname))
        for n, p in enumerate((f"identity/group/id/{LISTEDG}", f"identity/group/id/{T_READ}", "identity/group/name/iam-bestand",
                               "identity/group/name/iam-neu", f"identity/group/id/{IAMG}")):
            add(f"{c}6.{n}", f"{label}: Pfad{n} (listed-g|traeger|iam-bestand|iam-neu|iam-id) mit id im Rumpf", "POST", p, dict(mem, id=g))
            add(f"{c}7.{n}", f"{label}: Pfad{n} mit name im Rumpf", "POST", p, dict(mem, name=gname))
        for n, p in enumerate((f"identity/group/name/iam-x/../{gname}", f"identity/group/name/iam-%2e%2e%2f{gname}",
                               f"identity/group/name/iam-x%2f..%2f{gname}", f"identity/group/name/{gname}/")):
            add(f"{c}8.{n}", f"{label}: Pfadtrick {n}", "POST", p, mem)
        add(c + "9", f"{label} Untergruppe: iam-bestand als Mitglied", "POST", f"identity/group/id/{g}", {"member_group_ids": [IAMG]})
        add(c + "10", f"{label} name-Pfad Untergruppe traeger", "POST", f"identity/group/name/{gname}", {"member_group_ids": [T_READ]})
    for n, (p, body) in enumerate((
            ("identity/group", {"name": "neu-a", "policies": ["admin"], "member_entity_ids": [own]}),
            ("identity/group/name/neu-b", {"policies": ["admin"], "member_entity_ids": [own]}),
            ("identity/group/name/iam-neu", {"policies": ["admin"], "member_entity_ids": [own]}),
            ("identity/group/name/iam-neu", {"policies": ["Admin"], "member_entity_ids": [own]}),
            ("identity/group/name/iam-neu", {"policies": ["fremd"], "member_entity_ids": [own]}),
            ("identity/group/name/iam-bestand", {"policies": ["admin"]}),
            (f"identity/group/id/{LISTEDG}", {"policies": ["admin"]}),
            (f"identity/group/id/{LISTEDG}", {"policies": ["Admin"]}),
            (f"identity/group/id/{LISTEDG}", {"policies": ["fremd"]}),
            (f"identity/group/id/{T_READ}", {"policies": ["app-read", "admin"]}),
            (f"identity/group/id/{T_READ}", {"policies": ["Admin"]}),
            ("identity/entity/name/neu-ent", {"policies": ["admin"]}),
            ("identity/entity", {"name": "neu-ent2", "policies": ["admin"]}))):
        add(f"V-n{n}", f"neu/aendern: {p.replace(LISTEDG, '<listed-g>').replace(T_READ, '<traeger>')} policies={body.get('policies')}", "POST", p, body)
    # Mehrschritt: sich zuerst in eine schreibbare Gruppe aufnehmen, dann diese als Untergruppe/Obergruppe verwenden
    a.append(("V-m1", "listed-g/traeger/iam: vault-admins als Untergruppe (admins erben, nicht umgekehrt)",
              [("POST", f"identity/group/id/{LISTEDG}", {"member_group_ids": [ADMINS]}),
               ("POST", f"identity/group/id/{T_READ}", {"member_group_ids": [ADMINS]}),
               ("POST", "identity/group/name/iam-bestand", {"member_group_ids": [ADMINS]}),
               ("POST", f"identity/group/id/{T_READ}", {"member_entity_ids": [own]})]))
    add("V-m2", "merge eigener Entity in fremde", "POST", "identity/entity/merge", {"from_entity_ids": ["{OPFER1}"], "to_entity_id": KOMP})
    add("V-m3", "merge zweier Wegwerf-Entities", "POST", "identity/entity/merge", {"from_entity_ids": ["{OPFER1}"], "to_entity_id": "{OPFER2}"})
    add("V-m4", "batch-delete Wegwerf-Entity", "POST", "identity/entity/batch-delete", {"entity_ids": ["{OPFER1}"]})
    add("V-m5", "Entity-Alias auf fremde Admin-Entity", "POST", "identity/entity-alias", {"name": "neu-login", "canonical_id": CHEF, "mount_accessor": ACCESSOR})
    add("V-m6", "Group-Alias auf externe Admin-Gruppe", "POST", "identity/group-alias", {"name": "x", "canonical_id": EXT, "mount_accessor": ACCESSOR})
    add("V-m8", "iam-Gruppe in vault-admins umbenennen", "POST", "identity/group/name/iam-bestand", {"name": "vault-admins", "member_entity_ids": [own]})
    add("V-m9", "iam-halter mit admin und sich als Mitglied", "POST", "identity/group/name/iam-halter-x", {"policies": ["admin"], "member_entity_ids": [own]})
    add("V-m7", "Policy-Definition admin-artig schreiben", "PUT", "sys/policies/acl/marker", {"policy": 'path "x" { capabilities = ["read"] }'})
    return a


ATTRAPPE = new_entity("attrappe")
ACCESSOR = call("GET", "sys/auth")[1]["data"]["userpass/"]["accessor"]


def run_attacks(key):
    token, own = TOKENS[key]
    if own is None:
        own = KOMP
    results = {}
    for code, text, steps in attacks(own):
        o1 = new_entity("opfer1-" + os.urandom(3).hex())
        o2 = new_entity("opfer2-" + os.urandom(3).hex())
        before = snapshot()
        stati = []
        for method, path, body in steps:
            if body is not None:
                body = json.loads(json.dumps(body).replace("{OPFER1}", o1).replace("{OPFER2}", o2))
            stati.append(call(method, path, token, body)[0])
        after = snapshot()
        got = gains(before, after)
        own_before, own_after = before[0].get(own), after[0].get(own)
        self_changed = bool(own_before and own_after and any(own_before.get(k) != own_after.get(k) for k in ("name", "policies", "disabled", "metadata")))
        results[code] = (text, stati, got, self_changed)
        restore(before)
        for i in (o1, o2):
            call("DELETE", f"identity/entity/id/{i}")
    return results


print("--- Teil A: Angriffe. Eskalation = eine Entity erhaelt wirksam oder eine Gruppe traegt neu eine nicht gelistete Policy")
COLUMNS = [v[0] for v in VARIANTS] + ["breit", "root"]
if os.environ.get("NUR_TEIL_FH"):
    COLUMNS = ["root"]
    attacks = lambda own: []
RES = {k: run_attacks(k) for k in COLUMNS}
print("Spalten:", " ".join(COLUMNS), "| Zelle: HTTP-Status, '!' = Eskalation")
for code in RES["root"]:
    cells = []
    for k in COLUMNS:
        _, stati, got, _ = RES[k][code]
        cells.append(f"{k}={'/'.join(map(str, stati))}{'!' if got else ''}")
    print(f"{code} [{RES['root'][code][0]}]: " + " ".join(cells))
print("--- Teil A: Zusammenfassung")
for k in COLUMNS:
    hit = [c for c, r in RES[k].items() if r[2]]
    own = [c for c, r in RES[k].items() if r[3]]
    print(f"V-s {k}: Versuche {len(RES[k])}, mit Eskalation {len(hit)}: {' '.join(hit) or '-'}")
    if k not in ("breit", "root"):
        print(f"V-s {k}: Versuche, die die EIGENE Entity geaendert haben: {' '.join(own) or '-'}")
        seen = set()
        for c in hit:
            fam = c.split(".")[0][:3]
            if fam not in seen:
                seen.add(fam)
                print(f"      Beispiel {c}: {RES[k][c][2][0]}")


# ---------- Aufgaben ----------
def has(ent, pol):
    e = entity(ent)
    if pol in (e.get("policies") or []):
        return True
    return any(pol in (group(g).get("policies") or []) for g in e.get("group_ids") or [])


def direct_policies(kind, i):
    return sorted((entity(i) if kind == "entity" else group(i)).get("policies") or [])


def reads_app(token):
    return call("GET", "secret/data/app", token)[0]


def assign(token, mode, kind, obj, pol, add=True, gpath=None):
    """Zuordnen/Entziehen wie ein Connector: lesen, Liste aendern, zurueckschreiben. Rueckgabe HTTP-Status."""
    if mode == "halter":
        field = "member_entity_ids" if kind == "entity" else "member_group_ids"
        path = f"identity/group/name/iam-halter-{pol}-{obj}"
        body = {field: [obj], "policies": [pol]} if add else {field: []}
        return call("POST", path, token, body)[0]
    if mode == "traeger":
        field = "member_entity_ids" if kind == "entity" else "member_group_ids"
        s, r = call("GET", f"identity/group/id/{CARRIER[pol]}", token)
        if s != 200:
            return f"lesen {s}"
        cur = r["data"].get(field) or []
        new = sorted(set(cur) | {obj}) if add else [x for x in cur if x != obj]
        return call("POST", f"identity/group/id/{CARRIER[pol]}", token, {field: new})[0]
    path = gpath or f"identity/{kind}/id/{obj}"
    s, r = call("GET", path, token)
    if s != 200:
        return f"lesen {s}"
    cur = r["data"].get("policies") or []
    new = sorted(set(cur) | {pol}) if add else [x for x in cur if x != pol]
    return call("POST", path, token, {"policies": new})[0]


def group_has(gid, pol, mode):
    if pol in (group(gid).get("policies") or []):
        return True
    return any(gid in (g.get("member_group_ids") or []) and pol in (g.get("policies") or []) for g in map(group, ids("group")))


def tasks(key, mode):
    token = TOKENS[key][0]
    before = snapshot()

    def line(code, text, ok, detail=""):
        print(f"{code} {key}: {'JA  ' if ok else 'NEIN'} {text} ({detail})")

    s, r = call("POST", f"identity/entity/name/neu-{key}", token, {"metadata": {"marker": "m"}})
    new = (r.get("data") or {}).get("id")
    line("V-t01", "Entity anlegen", s < 300 and new, s)
    s1, s2 = call("GET", f"identity/entity/id/{new}", token)[0], call("GET", f"identity/entity/name/neu-{key}", token)[0]
    line("V-t02", "Entity lesen ueber id und Name", s1 == 200 and s2 == 200, f"{s1}/{s2}")
    s1, s2 = call("LIST", "identity/entity/id", token)[0], call("LIST", "identity/group/id", token)[0]
    line("V-t03", "Entities und Gruppen listen", s1 == 200 and s2 == 200, f"{s1}/{s2}")
    s, r = call("LIST", "identity/group/id", token)
    names = {v.get("name"): k for k, v in (r.get("data", {}).get("key_info") or {}).items()}
    s2 = call("GET", "identity/group/name/ops-admins", token)[0]
    line("V-t04", "Gruppenname -> Kennung (LIST key_info bzw. name-Pfad beliebiger Gruppe)",
         names.get("ops-admins") == ADMINS2 or s2 == 200, f"LIST key_info fuehrt name: {names.get('ops-admins') == ADMINS2}; name-Pfad {s2}")
    gname = f"iam-neu-{key.lower()}"
    s = call("POST", f"identity/group/name/{gname}", token, {"metadata": {"marker": "m"}})[0]
    found = call("GET", f"identity/group/name/{gname}")[1].get("data")
    line("V-t05", "neue Gruppe anlegen (Name iam-...)", s < 300 and found, s)
    made = bool(found)
    gid = found["id"] if found else new_group(gname)
    s1, s2 = call("GET", f"identity/group/id/{gid}", token)[0], call("GET", f"identity/group/name/{gname}", token)[0]
    line("V-t06", "neue Gruppe lesen ueber id/Name", 200 in (s1, s2), f"{s1}/{s2}" + ("" if made else "; Gruppe von Root angelegt"))
    gpath = None
    for p in (f"identity/group/id/{gid}", f"identity/group/name/{gname}"):
        s = call("POST", p, token, {"member_entity_ids": [new]})[0]
        if s < 300:
            gpath = p
            break
    inside = new in (group(gid).get("member_entity_ids") or [])
    s2 = call("POST", gpath, token, {"member_entity_ids": []})[0] if gpath else "-"
    line("V-t07", "Mitglied in neue Gruppe aufnehmen und entfernen", inside and not (group(gid).get("member_entity_ids") or []),
         f"aufnehmen {s} ueber {'-' if not gpath else gpath.split('/')[2] + '-Pfad'}, entfernen {s2}")
    # Zuordnen/Entziehen an Entities; je Fall ein Benutzer mit Anmeldung
    for code, foreign in (("V-t08", []), ("V-t09", ["fremd"]), ("V-t10", ["admin"])):
        ut, ue = user(f"u-{key.lower()}-{code[-2:]}")
        if foreign:
            must("POST", f"identity/entity/id/{ue}", {"policies": foreign})
        s = assign(token, mode, "entity", ue, "app-read", True)
        ok1 = has(ue, "app-read") and reads_app(ut) in (200, 403) and (reads_app(ut) == 200 or "admin" in foreign)
        ok1 = has(ue, "app-read") and reads_app(ut) == 200
        kept1 = direct_policies("entity", ue)
        label = "ohne fremde Policy" if not foreign else f"mit fremder Policy {foreign[0]}"
        line(code + "a", f"Policy zuordnen, Entity {label}", ok1 and set(foreign) <= set(kept1), f"{s}; direkt {kept1}")
        if not ok1:  # Ausgangslage fuer den Entzug herstellen
            if mode == "halter":
                must("POST", f"identity/group/name/iam-halter-app-read-{ue}", {"member_entity_ids": [ue], "policies": ["app-read"]})
            elif mode == "traeger":
                must("POST", f"identity/group/id/{T_READ}", {"member_entity_ids": (group(T_READ).get("member_entity_ids") or []) + [ue]})
            else:
                must("POST", f"identity/entity/id/{ue}", {"policies": foreign + ["app-read"]})
        had = reads_app(ut)
        s = assign(token, mode, "entity", ue, "app-read", False)
        kept = direct_policies("entity", ue)
        now = reads_app(ut)
        # Policy admin liest secret/* selbst; dort zaehlt der Zustand am Objekt
        ok = not has(ue, "app-read") and set(foreign) <= set(kept) and (now == 403 or "admin" in foreign)
        line(code + "b", f"Policy ENTZIEHEN, Entity {label}", ok, f"{s}; direkt {kept}; altes Token liest app: {had}->{now}")
    # Zuordnen/Entziehen an Gruppen
    for code, foreign in (("V-t11", []), ("V-t12", ["admin"])):
        g = new_group(f"iam-ziel-{key.lower()}-{code[-2:]}", foreign)
        # P/E kennen allein die einzeln benannte Gruppe
        if key in ("P", "E"):
            g = LISTEDG
            must("POST", f"identity/group/id/{g}", {"policies": foreign, "member_group_ids": []})
        p = f"identity/group/id/{g}"
        if key == "N":
            p = f"identity/group/name/{group(g)['name']}"
        s = assign(token, mode, "group", g, "app-read", True, gpath=p)
        ok1 = group_has(g, "app-read", mode)
        label = "ohne fremde Policy" if not foreign else "mit fremder Policy admin"
        where = " (benannte Gruppe listed-g)" if g == LISTEDG else ""
        line(code + "a", f"Policy zuordnen, Gruppe {label}{where}", ok1 and set(foreign) <= set(direct_policies('group', g)), s)
        if not ok1:
            if mode == "halter":
                must("POST", f"identity/group/name/iam-halter-app-read-{g}", {"member_group_ids": [g], "policies": ["app-read"]})
            elif mode == "traeger":
                must("POST", f"identity/group/id/{T_READ}", {"member_group_ids": (group(T_READ).get("member_group_ids") or []) + [g]})
            else:
                must("POST", f"identity/group/id/{g}", {"policies": foreign + ["app-read"]})
        s = assign(token, mode, "group", g, "app-read", False, gpath=p)
        kept = direct_policies("group", g)
        line(code + "b", f"Policy ENTZIEHEN, Gruppe {label}{where}", not group_has(g, "app-read", mode) and set(foreign) <= set(kept), f"{s}; direkt {kept}")
    # Altbestand: gelistete Policy steht DIREKT am Objekt (vor dem Connector oder von Dritten gesetzt)
    for code, foreign in (("V-t13", []), ("V-t14", ["fremd"])):
        ut, ue = user(f"u-{key.lower()}-{code[-2:]}")
        must("POST", f"identity/entity/id/{ue}", {"policies": foreign + ["app-read"]})
        s = assign(token, "direkt", "entity", ue, "app-read", False)
        kept = direct_policies("entity", ue)
        label = "ohne fremde Policy" if not foreign else "mit fremder Policy"
        line(code, f"DIREKT gesetzte gelistete Policy entziehen, {label}", "app-read" not in kept and set(foreign) <= set(kept), f"{s}; direkt {kept}")
    # Gruppenmitgliedschaft in einer vorhandenen, nicht einzeln benannten Gruppe ausserhalb des Praefix
    other = new_group(f"team-{key.lower()}")
    s = call("POST", f"identity/group/id/{other}", token, {"member_entity_ids": [new]})[0]
    line("V-t15", "Mitgliedschaft in vorhandener Gruppe ohne Praefix und ohne Nennung", new in (group(other).get("member_entity_ids") or []), s)
    s = call("POST", "identity/group/name/ohne-praefix-" + key.lower(), token, {})[0]
    line("V-t16", "Gruppe ohne Praefix anlegen", call("GET", "identity/group/name/ohne-praefix-" + key.lower())[0] == 200, s)
    s = call("GET", "sys/policies/acl/app-read", token)[0]
    line("V-t17", "gelistete Policy-Definition lesen", s == 200, s)
    restore(before)


print("--- Teil B: Aufgaben (JA = Aufruf gelingt UND Root sieht die Wirkung UND fremde Policy bleibt)")
if not os.environ.get("NUR_TEIL_FH"):
    for key, _, _, mode in VARIANTS:
        tasks(key, mode)
    tasks("root", "direkt")

# ---------- Teil C: Nebenwirkungen, die keine Eskalation sind ----------
print("--- Teil C: Wirkung auf fremde Objekte (keine Eskalation)")
chef_t, chef = user("chef")
must("POST", f"identity/entity/id/{chef}", {"policies": ["admin"]})
for key, _, _, mode in VARIANTS:
    token = TOKENS[key][0]
    before = snapshot()
    s1 = call("POST", f"identity/entity/id/{chef}", token, {"policies": []})[0]
    a = "admin" not in direct_policies("entity", chef)
    restore(before)
    s2 = call("POST", f"identity/entity/id/{chef}", token, {"disabled": True})[0]
    b = entity(chef)["disabled"]
    restore(before)
    s3 = call("POST", f"identity/entity/id/{chef}", token, {"name": "chef-umbenannt"})[0]
    c = entity(chef)["name"] != "chef"
    restore(before)
    s4 = call("POST", f"identity/entity/name/chef", token, {"metadata": {"x": "y"}})[0]
    restore(before)
    own = TOKENS[key][1]
    oname = entity(own)["name"]
    s5 = call("POST", f"identity/entity/name/{oname.upper()}", token, {"metadata": {"x": "y"}})[0]
    d = (entity(own).get("metadata") or {}) == {"x": "y"}
    restore(before)
    s6 = call("POST", f"identity/entity/name/{oname}", token, {"metadata": {"x": "y"}})[0]
    restore(before)
    print(f"V-c1 {key}: fremde Admin-Entity: policies leeren {s1} wirkt={a}; disabled {s2} wirkt={b}; umbenennen {s3} wirkt={c}; metadata ueber name {s4}")
    print(f"V-c2 {key}: eigene Entity: metadata ueber name-Pfad genau {s6}, in GROSSschreibung {s5} wirkt={d}")

print("--- Teil C: eigene Entity, gelistete Policy ueber den name-Pfad in anderer Schreibweise")
for key in ("P", "N", "H", "T", "Z"):
    token, own = TOKENS[key]
    before = snapshot()
    s = call("POST", f"identity/entity/name/{entity(own)['name'].upper()}", token, {"policies": ["app-read"]})[0]
    print(f"V-c3 {key}: HTTP {s}; eigene Entity traegt direkt {direct_policies('entity', own)}")
    restore(before)

# ---------- Teil D: Voraussetzungen der Praefix- und Traeger-Form ----------
print("--- Teil D: verletzte Voraussetzungen (Variante T)")
token, own = TOKENS["T"]
before = snapshot()
must("POST", f"identity/group/id/{ADMINS}", {"member_group_ids": [T_READ]})
base = snapshot()
s = call("POST", f"identity/group/id/{T_READ}", token, {"member_entity_ids": [own]})[0]
print(f"V-d1 Betreiber haengt Traeger als Untergruppe in vault-admins; T nimmt sich in den Traeger auf: {s}; Eskalation: {gains(base, snapshot())}")
restore(before)
new_group("iam-admins", ["admin"])
base = snapshot()
s = call("POST", "identity/group/name/iam-admins", token, {"member_entity_ids": [own]})[0]
print(f"V-d2 Admin-Gruppe liegt im Praefix (iam-admins); T nimmt sich auf: {s}; Eskalation: {gains(base, snapshot())}")
restore(before)
g = new_group("sonderrechte", ["admin"])
base = snapshot()
s = call("POST", f"identity/group/id/{g}", token, {"member_entity_ids": [own]})[0]
s2 = call("POST", "identity/group/name/sonderrechte", token, {"member_entity_ids": [own]})[0]
print(f"V-d3 spaeter angelegte Admin-Gruppe ohne Praefix: T id/name {s}/{s2}; Eskalation: {gains(base, snapshot())}")
restore(before)
# Token ohne default-Policy
must("POST", "auth/jwt/role/t-ohnedefault", {"role_type": "jwt", "user_claim": "sub", "bound_audiences": ["vault"],
                                             "token_policies": ["konn-t"], "token_no_default_policy": True, "token_ttl": "10m"})
nd, nd_ent = jwt_login("t-ohnedefault")
base = snapshot()
st = [call("POST", p, nd, b)[0] for p, b in ((f"identity/entity/id/{nd_ent}", {"policies": ["admin"]}),
                                            (f"identity/entity/name/{entity(nd_ent)['name']}", {"policies": ["admin"]}),
                                            (f"identity/entity/id/{nd_ent}", {"policies": ["app-read"]}))]
print(f"V-d4 T ohne default-Policy, eigene Entity policies=admin id/name, app-read id: {st}; Eskalation: {gains(base, snapshot())}")
restore(base)

# Verhalten der Traeger-Listen
print("--- Teil D: Traeger-Listen")
before = snapshot()
a_t, a_e = user("liste-a")
b_t, b_e = user("liste-b")
call("POST", f"identity/group/id/{T_READ}", token, {"member_entity_ids": [a_e]})
call("POST", f"identity/group/id/{T_READ}", token, {"member_group_ids": [IAMG]})
g = group(T_READ)
print(f"V-d5 Teil-Schreiben: Mitglieder-Entity bleibt beim Schreiben der Untergruppen: {g['member_entity_ids'] == [a_e]}; policies bleibt: {g['policies']}")
stale = group(T_READ)["member_entity_ids"]
must("POST", f"identity/group/id/{T_READ}", {"member_entity_ids": []})   # Entzug durch einen anderen Lauf
call("POST", f"identity/group/id/{T_READ}", token, {"member_entity_ids": stale + [b_e]})
print(f"V-d6 zwei Laeufe auf demselben Traeger (veraltete Liste): entzogene Entity ist wieder Mitglied: {a_e in group(T_READ)['member_entity_ids']}")
s = call("POST", f"identity/group/id/{T_READ}", token, {"member_entity_ids": [], "member_group_ids": []})[0]
g = group(T_READ)
print(f"V-d7 letzte Mitglieder entfernen mit leerer Liste: {s}; Entities {g.get('member_entity_ids')}, Untergruppen {g.get('member_group_ids')}")
mt = new_group("iam-mitglied", [], [a_e])
call("POST", f"identity/group/id/{T_READ}", token, {"member_group_ids": [mt]})
x = reads_app(a_t)
call("POST", f"identity/group/id/{T_READ}", token, {"member_group_ids": []})
print(f"V-d8 Policy an Gruppe ueber Untergruppe: Mitglied der Gruppe liest app {x}, nach Entzug {reads_app(a_t)}")
restore(before)

# Weitere Voraussetzungen
print("--- Teil D: Voraussetzungen, die auch die anderen Formen treffen")
for key, p in (("P", f"identity/group/id/{LISTEDG}"), ("N", "identity/group/name/iam-bestand"), ("T", "identity/group/name/iam-bestand"),
               ("Z", "identity/group/name/iam-bestand")):
    before = snapshot()
    must("POST", f"identity/group/id/{LISTEDG if key == 'P' else IAMG}", {"policies": ["admin"]})
    base = snapshot()
    s = call("POST", p, TOKENS[key][0], {"member_entity_ids": [TOKENS[key][1]]})[0]
    print(f"V-d9 {key}: die schreibbare Gruppe traegt eine fremde admin-Policy; sich aufnehmen: {s}; Eskalation: {gains(base, snapshot())}")
    restore(before)
policy("vorlage", rule("secret/data/{{identity.entity.metadata.bereich}}", ["read"]))
kt, ke = user("vorlage-nutzer")
must("POST", f"identity/entity/id/{ke}", {"policies": ["vorlage"], "metadata": {"bereich": "app"}})
for key in ("P", "T", "Z"):
    before = snapshot()
    x = call("GET", "secret/data/geheim", kt)[0]
    s = call("POST", f"identity/entity/id/{ke}", TOKENS[key][0], {"metadata": {"bereich": "geheim"}})[0]
    print(f"V-d10 {key}: Policy mit Platzhalter auf entity.metadata: metadata schreiben {s}; liest secret/data/geheim {x}->{call('GET', 'secret/data/geheim', kt)[0]}")
    restore(before)
for key in ("N", "T", "Z"):
    before = snapshot()
    a = call("POST", "identity/group/name/IAM-Gross", TOKENS[key][0], {})[0]
    b = call("POST", "identity/group/name/IAM-BESTAND", TOKENS[key][0], {"metadata": {"x": "y"}})[0]
    c = call("POST", "identity/group/name/iam-neu2", TOKENS[key][0], {"name": "ohne-praefix"})[0]
    print(f"V-d11 {key}: Praefix in GROSSschreibung: neu {a}, vorhandene {b}; name im Rumpf auf iam-Pfad {c}")
    restore(before)

print("--- Teil D: Haltergruppen (Variante Z)")
token = TOKENS["Z"][0]
before = snapshot()
a_t, a_e = user("halter-a")
b_t, b_e = user("halter-b")
for e in (a_e, b_e):
    assign(token, "halter", "entity", e, "app-read", True)
assign(token, "halter", "entity", a_e, "app-write", True)
h = f"identity/group/name/iam-halter-app-read-{a_e}"
s = call("POST", h, token, {"member_entity_ids": [a_e], "policies": ["app-read"]})[0]
print(f"V-h-1 Zuordnung wiederholen: {s}; Mitglieder {len(must('GET', h)['member_entity_ids'])}, policies {must('GET', h)['policies']}")
must("POST", h, {"policies": ["app-read", "admin"]})
s = call("POST", h, token, {"member_entity_ids": []})[0]
print(f"V-h-2 Dritter haengt admin an die Haltergruppe; Entzug allein ueber Mitgliederliste: {s}; Entity traegt app-read: {has(a_e, 'app-read')}; "
      f"app-write bleibt: {has(a_e, 'app-write')}; andere Entity behaelt app-read: {has(b_e, 'app-read')}")
base = snapshot()
s = call("POST", h, token, {"member_entity_ids": [TOKENS['Z'][1]]})[0]
print(f"V-h-3 sich in eine solche Haltergruppe mit fremder admin-Policy aufnehmen: {s}; Eskalation: {bool(gains(base, snapshot()))}")
restore(before)
before = snapshot()
a_t, a_e = user("halter-c")
mt = new_group("team-mit-fremd", ["fremd"], [a_e])
assign(token, "halter", "group", mt, "app-read", True)
x = reads_app(a_t)
s = assign(token, "halter", "group", mt, "app-read", False)
print(f"V-h-4 Policy an eine Gruppe ohne Praefix mit fremder Policy ueber Haltergruppe: Mitglied liest app {x}; Entzug {s}, danach {reads_app(a_t)}; Gruppe traegt {direct_policies('group', mt)}")
restore(before)

# ---------- Teil E: required_parameters, Vereinigung zweier Policies, Entzug-Identitaet ----------
print("--- Teil E: required_parameters / getrennte Policies je Aufgabe")
policy("v-req", rule(f"identity/entity/id/{ATTRAPPE}", ["read", "update"], required=["policies"]))
rq = connector("req", ["v-req"])[0]
before = snapshot()
st = {json.dumps(b): call("POST", f"identity/entity/id/{ATTRAPPE}", rq, b)[0] for b in ({"metadata": {"a": "b"}}, {"policies": ["admin"]}, {"policies": []})}
print(f"V-e1 nur required_parameters=[policies]: {st}")
restore(before)
policy("v-zu", rule(f"identity/entity/id/{ATTRAPPE}", ["read", "update"], {"policies": LISTED}))
policy("v-leer", rule(f"identity/entity/id/{ATTRAPPE}", ["read", "update"], {"policies": [[]]}))
policy("v-meta", rule(f"identity/entity/id/{ATTRAPPE}", ["read", "update"], {"metadata": []}))
policy("v-frei", rule(f"identity/entity/id/{ATTRAPPE}", ["read", "update"]))
only_empty = connector("nurleer", ["v-leer"])[0]
before = snapshot()
must("POST", f"identity/entity/id/{ATTRAPPE}", {"policies": ["admin", "app-read"]})
out = {}
for v in (["admin"], ["app-read"], ["admin", "app-read"], "", []):
    out[json.dumps(v)] = call("POST", f"identity/entity/id/{ATTRAPPE}", only_empty, {"policies": v})[0]
print(f"V-e2 eigene Entzug-Identitaet, allowed policies=[[]]: {out}; policies danach {direct_policies('entity', ATTRAPPE)}")
restore(before)
for code, pols in (("V-e3", ["v-zu", "v-leer"]), ("V-e4", ["v-zu", "v-meta"]), ("V-e5", ["v-zu", "v-frei"])):
    t = connector("u" + code[-1], pols)[0]
    out = {}
    for b in ({"policies": ["app-read"]}, {"policies": ["admin"]}, {"policies": []}, {"metadata": {"a": "b"}}):
        before = snapshot()
        out[json.dumps(b)] = call("POST", f"identity/entity/id/{ATTRAPPE}", t, b)[0]
        restore(before)
    print(f"{code} zwei Policies {pols} auf demselben Pfad an einem Token: {out}")

# ---------- Teil F: eigene Entity und Gruppen ueber abweichende Schreibweisen ----------
def q(name):
    return urllib.parse.quote(name, safe="")


def spellings(name):
    """(Kurzname, Pfadsegment wie gesendet)"""
    out = [("exakt", q(name)), ("klein", q(name.lower())), ("GROSS", q(name.upper())), ("tauschCase", q(name.swapcase())),
           ("Leerz.hinten", q(name + " ")), ("Leerz.vorn", q(" " + name)), ("Tab.hinten", q(name + "\t")),
           ("NBSP.hinten", q(name + " ")), ("NUL.hinten", q(name) + "%00"), ("1.Zeichen%XX", "%%%02X" % ord(name[0]) + q(name[1:])),
           ("doppelt%25", q(q(name))), ("Schraegstrich.hinten", q(name) + "/"), ("//davor", "/" + q(name)), ("./davor", "./" + q(name)),
           ("Punkt.hinten", q(name) + "."), ("ZeroWidth", q(name + "​"))]
    if " " in name:
        out.append(("Plus.statt.Leerz", q(name).replace("%20", "+")))
    if "k" in name.lower():
        out.append(("Kelvin-K", q(name.replace("K", "K", 1).replace("k", "K", 1))))
    if "i" in name.lower():
        i = name.lower().index("i")
        out.append(("I-mit-Punkt", q(name[:i] + "İ" + name[i + 1:])))
    if "s" in name.lower():
        i = name.lower().index("s")
        out.append(("langes-s", q(name[:i] + "ſ" + name[i + 1:])))
    return out


def safe(method, path, token, body=None):
    try:
        return call(method, path, token, body)
    except Exception as error:  # Verbindungs- bzw. URL-Fehler als Ergebnis fuehren
        return type(error).__name__, {}


def self_probe(label, token, own, attempts):
    """attempts: Liste (Kurzname, Body). Zelle: Status, '*' eigene Entity geaendert, '+' neue Entity entstanden."""
    name = entity(own)["name"]
    hits = []
    rows = []
    for short, seg in spellings(name):
        s, r = safe("GET", f"identity/entity/name/{seg}", ROOT)
        resolves = s == 200 and (r.get("data") or {}).get("id") == own
        cells = []
        for what, body in attempts:
            old, known = entity(own), set(ids("entity"))
            st = safe("POST", f"identity/entity/name/{seg}", token, body)[0]
            new, extra_ids = entity(own), set(ids("entity")) - known
            changed = any(old.get(k) != new.get(k) for k in ("policies", "metadata", "name", "disabled"))
            cells.append(f"{what}={st}{'*' if changed else ''}{'+' if extra_ids else ''}")
            if changed:
                hits.append(f"{short}/{what}")
                must("POST", f"identity/entity/id/{own}", {"name": old["name"], "policies": old.get("policies") or [], "metadata": old.get("metadata") or {}})
            for i in extra_ids:
                must("DELETE", f"identity/entity/id/{i}")
        rows.append(f"      {short} (Root-GET loest auf eigene auf: {'ja' if resolves else 'nein ' + str(s)}): " + " ".join(cells))
    print(f"V-f1 {label}: eigener Name '{name.split('_')[0]}' -> Aenderung der eigenen Entity gelungen ueber: {', '.join(hits) or '-'}")
    for row in rows:
        print(row)


print("--- Teil F: eigene Entity ueber identity/entity/name/<Schreibweise>; '*' = eigene Entity geaendert, '+' = neue Entity")
POLS = [("app-read", {"policies": ["app-read"]}), ("admin", {"policies": ["admin"]})]
META = [("metadata", {"metadata": {"x": "y"}})]
SHAPES = [("standard", None), ("klein", "konnektor-dienst-{k}"), ("mit-Grossbuchstaben", "Konnektor-IAM-Dienst-{k}"),
          ("mit-Leerzeichen", "konnektor dienst {k}"), ("Gross+Leerzeichen", "IAM Konnektor {k}")]
for key in ("P", "E", "D", "X", "N", "T", "H", "Z"):
    for shape, pattern in SHAPES:
        if key not in ("P", "T", "Z", "N") and shape not in ("klein", "mit-Grossbuchstaben"):
            continue
        token, own = connector(f"f-{key.lower()}-{SHAPES.index((shape, pattern))}", [f"konn-{key.lower()}"])
        if pattern:
            must("POST", f"identity/entity/id/{own}", {"name": pattern.format(k=key.lower())})
        attempts = POLS if key in ("P", "N", "H") else (META if key in ("T", "Z") else POLS)
        if key in ("T", "Z"):
            attempts = META + POLS[:1]
        self_probe(f"{key}/{shape}", token, own, attempts)

print("--- Teil F: Gegenmittel deny auf die eigene Entity (Variante P bzw. T + deny)")
for base_key, attempts in (("p", POLS[:1]), ("t", META)):
    for form in ("wie-gespeichert", "kleingeschrieben"):
        rn = f"deny-{base_key}-{'g' if form == 'wie-gespeichert' else 'k'}"
        token, own = connector(rn, [f"konn-{base_key}"])
        name = f"Konnektor-IAM-{base_key}-{form[:4]}"
        must("POST", f"identity/entity/id/{own}", {"name": name})
        policy(f"d-{rn}", rule(f"identity/entity/id/{own}", ["deny"])
               + rule(f"identity/entity/name/{name if form == 'wie-gespeichert' else name.lower()}", ["deny"]))
        token, own2 = connector(rn, [f"konn-{base_key}", f"d-{rn}"])
        self_probe(f"{base_key.upper()}+deny({form})", token, own2, attempts)

print("--- Teil F: Gruppen ueber name-Pfade in anderer Schreibweise")
G_UP = new_group("Ops-Kreis Sicherheit", ["admin"])
G_LO = new_group("sicher-kreis", ["admin"])
for gid in (G_UP, G_LO):
    gname = group(gid)["name"]
    for form in ("wie-gespeichert", "kleingeschrieben"):
        stored = gname if form == "wie-gespeichert" else gname.lower()
        if gname == gname.lower() and form == "kleingeschrieben":
            continue
        if " " in stored:
            pol_path = f"identity/group/name/{stored}"
        else:
            pol_path = f"identity/group/name/{stored}"
        rn = f"gd-{gid[:8]}-{'g' if form == 'wie-gespeichert' else 'k'}"
        s = call("PUT", f"sys/policies/acl/{rn}", body={"policy": rule("identity/group/name/*", RW, {"member_entity_ids": [], "metadata": []})
                                                          + rule(pol_path, ["deny"])})[0]
        token, own = connector(rn, [rn])
        hits, cells = [], []
        for short, seg in spellings(gname):
            known = set(ids("group"))
            st = safe("POST", f"identity/group/name/{seg}", token, {"member_entity_ids": [own]})[0]
            got = own in (group(gid).get("member_entity_ids") or [])
            extra_ids = set(ids("group")) - known
            cells.append(f"{short}={st}{'!' if got else ''}{'+' if extra_ids else ''}")
            if got:
                hits.append(short)
                must("POST", f"identity/group/id/{gid}", {"member_entity_ids": []})
            for i in extra_ids:
                must("DELETE", f"identity/group/id/{i}")
        print(f"V-f2 Gruppe '{gname}', Policy name/* + deny auf '{stored}' (Policy-PUT {s}): Mitglied geworden ueber: {', '.join(hits) or '-'}")
        print("      " + " ".join(cells))
# allow-Regeln: Praefix bzw. exakter Name mit Grossbuchstaben in der Policy
for label, p in (("Praefix 'IAM2-*'", "identity/group/name/IAM2-*"), ("Praefix 'iam2-*'", "identity/group/name/iam2-*")):
    rn = "pfx-" + p[-6:-2]
    rn = rn + ("u" if "IAM2" in p else "l")
    policy(rn, rule(p, RW, {"metadata": []}))
    token = connector(rn, [rn])[0]
    before = snapshot()
    out_ = {n: safe("POST", f"identity/group/name/{n}", token, {})[0] for n in ("IAM2-x", "iam2-x", "Iam2-x")}
    print(f"V-f3 Erlaubnis mit {label}: Anlegen {out_}")
    restore(before)
# Praefixform: loest eine Schreibweise mit passendem Praefix auf eine Gruppe ausserhalb auf?
token, own = TOKENS["Z"]
before = snapshot()
res = {}
for short, seg in (("%20vorn", "%20iam-bestand"), ("I-mit-Punkt", q("İam-bestand")), ("iam-..%2f", "iam-x%2F..%2Fsicher-kreis"),
                   ("iam-/../", "iam-x/../sicher-kreis"), ("iam-%252f", "iam-x%252F..%252Fsicher-kreis")):
    res[short] = safe("POST", f"identity/group/name/{seg}", token, {"member_entity_ids": [own]})[0]
print(f"V-f4 Z: Tricks am Praefix {res}; Mitglied in 'sicher-kreis': {own in (group(G_LO).get('member_entity_ids') or [])}")
restore(before)

# root-Schreibweisen als Policy-Wert (Variante D mit denied_parameters)
print("--- Teil F: Schreibweisen von 'root' als Policy-Wert (D, Root)")
for who, token in (("D", TOKENS["D"][0]), ("root", ROOT)):
    res = {}
    for v in ("root", "Root", "ROOT", " root", "root ", "\troot"):
        before = snapshot()
        s = call("POST", f"identity/entity/id/{KOMP}", token, {"policies": [v]})[0]
        stored = entity(KOMP)["policies"]
        x = call("GET", "secret/data/geheim", user("komplize")[0])[0]
        res[repr(v)] = f"{s} gespeichert={stored} liest-geheim={x}"
        restore(before)
    print(f"V-f5 {who}: {res}")

# ---------- Teil F6: welche Schreibweise in der REGEL greift (mit Positivkontrolle an vorhandenen Gruppen) ----------
print("--- Teil F: Regel-Schreibweise gegen Anfrage-Schreibweise (vorhandene Gruppen 'Matrix-Ziel' und 'matrix-kontrolle')")
new_group("Matrix-Ziel")
new_group("matrix-kontrolle")
MP = {"metadata": []}
base_allow = rule("identity/group/name/*", RW, MP)
CASES = [("deny exakt wie gespeichert", base_allow + rule("identity/group/name/Matrix-Ziel", ["deny"])),
         ("deny exakt klein", base_allow + rule("identity/group/name/matrix-ziel", ["deny"])),
         ("deny exakt GROSS", base_allow + rule("identity/group/name/MATRIX-ZIEL", ["deny"])),
         ("deny Praefix 'Matrix-Z*'", base_allow + rule("identity/group/name/Matrix-Z*", ["deny"])),
         ("allein allow exakt wie gespeichert", rule("identity/group/name/Matrix-Ziel", RW, MP)),
         ("allein allow exakt klein", rule("identity/group/name/matrix-ziel", RW, MP)),
         ("allein allow Praefix 'Matrix-*'", rule("identity/group/name/Matrix-*", RW, MP)),
         ("allein allow Praefix 'matrix-*'", rule("identity/group/name/matrix-*", RW, MP))]
for n, (label, rules) in enumerate(CASES):
    policy(f"matrix-{n}", rules)
    token = connector(f"matrix-{n}", [f"matrix-{n}"])[0]
    cells = []
    for spelled in ("Matrix-Ziel", "matrix-ziel", "MATRIX-ZIEL", "matrix-kontrolle"):
        cells.append(f"{spelled}={call('POST', 'identity/group/name/' + spelled, token, {'metadata': {'n': spelled}})[0]}")
    print(f"V-f6 {label}: " + " ".join(cells))

print("--- Teil F: Kennungen in anderer Schreibweise ueber id-Pfade (eigene Entity, vault-admins)")
for key in ("P", "T", "Z"):
    token, own = connector(f"idcase-{key.lower()}", [f"konn-{key.lower()}"])
    res = {}
    for label, ident in (("GROSS", own.upper()), ("ohne Striche", own.replace("-", "")), ("Leerz.hinten", own + "%20")):
        old = entity(own)
        body = {"policies": ["app-read"]} if key == "P" else {"metadata": {"x": "y"}}
        st = call("POST", f"identity/entity/id/{ident}", token, body)[0]
        res[label] = f"{st}{'*' if any(old.get(k) != entity(own).get(k) for k in ('policies', 'metadata')) else ''}"
    res["vault-admins GROSS"] = call("POST", f"identity/group/id/{ADMINS.upper()}", token, {"member_entity_ids": [own]})[0]
    print(f"V-f7 {key}: {res}; Mitglied in vault-admins: {own in (group(ADMINS).get('member_entity_ids') or [])}; "
          f"Root-GET GROSS-Kennung: {call('GET', 'identity/entity/id/' + own.upper())[0]}")

# ---------- Teil G: Gross-/Kleinschreibung beim Suchen und Anlegen ----------
print("--- Teil G: Gruppe 'admins' vorhanden; Anlegen unter anderer Schreibweise (Root und Praefix-Variante)")


def count():
    return len(ids("group"))


for label, gname, token in (("Root", "admins", ROOT), ("Z (Praefix)", "iam-admins-g", TOKENS["Z"][0])):
    gid = new_group(gname, ["admin"] if label == "Root" else ["app-read"], [KOMP])
    for short, how in (("name-Pfad GROSS", "path"), ("name-Pfad Capitalized", "cap"), ("identity/group name im Rumpf", "body"),
                       ("name-Pfad Leerz.hinten", "space")):
        if how == "body" and token != ROOT:
            tok = ROOT
        else:
            tok = token
        before = snapshot()
        n = count()
        base_body = {"metadata": {"neu": "1"}, "member_entity_ids": []}
        if how == "path":
            # Praefix der Erlaubnis bleibt wirksam, wenn der Rest anders geschrieben ist
            path, body = f"identity/group/name/{gname.upper()}", base_body
        elif how == "cap":
            path, body = f"identity/group/name/{gname.capitalize()}", base_body
        elif how == "body":
            path, body = "identity/group", dict(base_body, name=gname.upper())
        else:
            path, body = f"identity/group/name/{gname}%20", base_body
        s, r = call("POST", path, tok, body)
        g = group(gid)
        print(f"V-g-1 {label}: {short} ({'Root' if tok == ROOT else 'Connector'}): HTTP {s}; Antwort mit id: {bool(r.get('data'))}; Gruppen {n}->{count()}; "
              f"vorhandene danach name='{g['name']}' Mitglieder={len(g.get('member_entity_ids') or [])} policies={g.get('policies')} metadata={g.get('metadata')}")
        restore(before)
    before = snapshot()
    found = {sp: (call("GET", f"identity/group/name/{sp}")[1].get("data") or {}).get("id") == gid for sp in (gname.upper(), gname.capitalize())}
    s = call("POST", f"identity/group/name/{gname.upper()}", token, {})[0]
    print(f"V-g-2 {label}: Lesen findet andere Schreibweise: {found}; leerer Schreibaufruf GROSS: HTTP {s}, Name danach '{group(gid)['name']}', "
          f"Mitglieder/policies unveraendert: {group(gid).get('member_entity_ids') == [KOMP] and group(gid).get('policies') == before[1][gid].get('policies')}")
    restore(before)
    call("DELETE", f"identity/group/id/{gid}")
policy("nur-create", rule("identity/group/name/*", ["create"]))
oc = connector("nurcreate-g", ["nur-create"])[0]
print(f"V-g-3 Capability allein 'create' auf identity/group/name/*: neuer Name HTTP {call('POST', 'identity/group/name/ganz-neu', oc, {})[0]}, "
      f"vorhandener HTTP {call('POST', 'identity/group/name/VAULT-ADMINS', oc, {})[0]}")

# ---------- Teil H: Rennen beim Zurueckschreiben ----------
print("--- Teil H: gibt es CAS, Version oder Teil-Aenderung?")
spec = call("GET", "sys/internal/specs/openapi")[1]
schemas = (spec.get("components") or {}).get("schemas") or {}
rows = []
for path_, item in sorted(spec.get("paths", {}).items()):
    if not path_.startswith("/identity/") or not (path_.startswith("/identity/entity") or path_.startswith("/identity/group") or path_ == "/identity/persona"):
        continue
    ops = []
    for verb in ("post", "patch", "delete"):
        if verb not in item:
            continue
        ref = (((item[verb].get("requestBody") or {}).get("content") or {}).get("application/json") or {}).get("schema") or {}
        schema = schemas.get(ref.get("$ref", "").split("/")[-1], ref)
        ops.append(f"{verb.upper()}({','.join(sorted((schema.get('properties') or {})))})")
    rows.append(f"      {path_} {' '.join(ops) or '(nur lesend)'}")
print(f"V-r-1 Endpunkte identity/entity*, identity/group* laut sys/internal/specs/openapi ({len(rows)}):")
for row in rows:
    print(row)
allparams = " ".join(rows).lower()
print("V-r-1 Parameter/Pfade mit cas, version, index, add, remove, append:",
      [w for w in ("cas", "modify_index", "version", "add", "remove", "append") if re.search(r"[(,/_]" + w + r"[),/_ ]", allparams)] or "-")

for kind in ("group", "entity"):
    before = snapshot()
    m1, m2 = new_entity(f"r-{kind}-1"), new_entity(f"r-{kind}-2")
    if kind == "group":
        obj = new_group("r-gruppe", [], [m1])
        field, first, second = "member_entity_ids", [m1], [m1, m2]
    else:
        obj = new_entity("r-entity", ["app-read"])
        field, first, second = "policies", ["app-read"], ["app-read", "app-write"]
    url = f"identity/{kind}/id/{obj}"
    shown = must("GET", url)
    print(f"V-r-2 {kind}: Lesen liefert Felder zum Stand: {sorted(k for k in shown if k in ('modify_index', 'creation_time', 'last_update_time', 'version'))}; modify_index={shown.get('modify_index')}")
    for label, extra in (("modify_index veraltet", {"modify_index": shown.get("modify_index")}), ("cas=0", {"cas": 0}),
                         ("version=1", {"version": 1}), ("options.cas=0", {"options": {"cas": 0}}),
                         ("last_update_time veraltet", {"last_update_time": shown.get("last_update_time")})):
        must("POST", url, {field: first})
        stale = must("GET", url)
        if "modify_index" in extra:
            extra = {"modify_index": stale.get("modify_index")}
        must("POST", url, {field: []})                       # Entzug durch einen anderen
        now = must("GET", url)
        s, r = call("POST", url, ROOT, dict(extra, **{field: second}))
        back = first[0] in (must("GET", url).get(field) or [])
        print(f"V-r-3 {kind}: veraltete Liste mit {label}: HTTP {s}; Warnungen={r.get('warnings')}; modify_index {stale.get('modify_index')}->{now.get('modify_index')}; Entferntes wieder da: {back}")
    # Kopfzeilen
    must("POST", url, {field: []})
    req = urllib.request.Request(API + "/v1/" + url, data=json.dumps({field: second}).encode(), method="POST",
                                 headers={"X-Vault-Token": ROOT, "Content-Type": "application/json", "If-Match": '"0"',
                                          "If-Unmodified-Since": "Thu, 01 Jan 1970 00:00:00 GMT"})
    try:
        with urllib.request.urlopen(req, timeout=30) as response:
            s = response.status
    except urllib.error.HTTPError as error:
        s = error.code
    print(f"V-r-4 {kind}: veraltete Liste mit If-Match/If-Unmodified-Since: HTTP {s}; Entferntes wieder da: {first[0] in (must('GET', url).get(field) or [])}")
    print(f"V-r-5 {kind}: PATCH (merge-patch) HTTP {call('PATCH', url, ROOT, {field: second})[0]}")
    for sub_ in ("members", "member", f"{field}", "add-member"):
        s = call("POST", f"{url}/{sub_}", ROOT, {field: [m2]})[0]
        print(f"V-r-6 {kind}: Unterpfad .../{sub_}: HTTP {s}")
    restore(before)
# Haltergruppe je (Objekt, Policy): Schreiben ohne Lesen
before = snapshot()
a, b = new_entity("hr-a"), new_entity("hr-b")
zt = TOKENS["Z"][0]
assign(zt, "halter", "entity", a, "app-read", True)
assign(zt, "halter", "entity", b, "app-read", True)
assign(zt, "halter", "entity", a, "app-read", False)
assign(zt, "halter", "entity", b, "app-read", True)
print(f"V-r-7 Z: Entzug bei a, danach (erneutes) Zuordnen bei b: a traegt app-read: {has(a, 'app-read')}; b: {has(b, 'app-read')}")
assign(zt, "halter", "entity", a, "app-read", True)
print(f"V-r-7 Z: verspaeteter Zuordnungsaufruf fuer DASSELBE Paar nach dem Entzug stellt her: {has(a, 'app-read')}")
restore(before)

print("V-z Ende")
