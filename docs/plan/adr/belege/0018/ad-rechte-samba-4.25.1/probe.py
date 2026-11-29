#!/usr/bin/env python3
"""Probe der Rechte, Aktivierung und Kennungen an Samba 4 AD DC. Gibt keine Kennwoerter aus."""
import os
import struct
import subprocess
import sys
import uuid

sys.path.insert(0, "/usr/local/samba/lib64/python3.9/site-packages")
import ldb  # noqa: E402
import samba  # noqa: E402
from samba.credentials import Credentials, DONT_USE_KERBEROS  # noqa: E402
from samba.param import LoadParm  # noqa: E402

BASE, SUBTREE = ldb.SCOPE_BASE, ldb.SCOPE_SUBTREE
MODIFY_ADD, MODIFY_DELETE, MODIFY_REPLACE = ldb.FLAG_MOD_ADD, ldb.FLAG_MOD_DELETE, ldb.FLAG_MOD_REPLACE
NAMES = {0: "success", 1: "operationsError", 4: "sizeLimitExceeded", 8: "strongerAuthRequired", 16: "noSuchAttribute",
         19: "constraintViolation", 20: "attributeOrValueExists", 21: "invalidAttributeSyntax", 32: "noSuchObject",
         34: "invalidDNSyntax", 49: "invalidCredentials", 50: "insufficientAccessRights", 53: "unwillingToPerform",
         64: "namingViolation", 65: "objectClassViolation", 68: "entryAlreadyExists", 80: "other"}

E = os.environ
HOST = "dc1.zp.test"
BASEDN = "DC=zp,DC=test"
IAM = f"OU=iam,{BASEDN}"
PEOPLE = f"OU=people,{IAM}"
SALES = f"OU=sales,{PEOPLE}"
GROUPS = f"OU=groups,{IAM}"
OUT = f"OU=outside,{BASEDN}"
USERS = f"CN=Users,{BASEDN}"
APP = f"CN=app,{GROUPS}"
PRIVG = f"CN=priv,{GROUPS}"
DA = f"CN=Domain Admins,{USERS}"
USERCLS = "bf967aba-0de6-11d0-a285-00aa003049e2"
MEMBER = "bf9679c0-0de6-11d0-a285-00aa003049e2"
SHOW_DELETED = "show_deleted:1"

def _b(v):
    return v if isinstance(v, bytes) else str(v).encode()


class Connection:
    """Duenne Huelle um ldb: bind, search, add, modify, delete, modify_dn mit Ergebniscode."""

    def __init__(self, user, pw, mode):
        self.result = {"result": 0, "description": "success", "message": ""}
        self.response = []
        self.controls = []
        self.l = None
        lp = LoadParm()
        lp.load_default()
        lp.set("tls cafile", "/srv/tls/ca.pem")
        lp.set("tls verify peer", "ca_and_name")
        lp.set("client ldap sasl wrapping", {"ldaps": "ldaps", "starttls": "starttls", "plain": "plain"}[mode])
        creds = Credentials()
        creds.guess(lp)
        creds.set_kerberos_state(DONT_USE_KERBEROS)
        creds.set_bind_dn(user)
        creds.set_password(pw)
        url = ("ldaps://" if mode == "ldaps" else "ldap://") + HOST
        try:
            self.l = samba.Ldb(url, lp=lp, credentials=creds)
            self._ok()
        except ldb.LdbError as ex:
            self._err(ex)

    def _ok(self):
        self.result = {"result": 0, "description": "success", "message": ""}

    def _err(self, ex):
        code, msg = ex.args[0], str(ex.args[1])
        self.result = {"result": code, "description": NAMES.get(code, "code"), "message": msg}

    def _do(self, fn):
        try:
            fn()
            self._ok()
        except ldb.LdbError as ex:
            self._err(ex)
        return self.result["result"] == 0

    def search(self, base, flt, search_scope=SUBTREE, attributes=("*",), controls=None, paged_size=None,
               paged_cookie=None):
        ctr = list(controls or [])
        if paged_size:
            ctr.append(f"paged_results:1:{paged_size}" + (f":{paged_cookie}" if paged_cookie else ""))
        self.response, self.controls = [], []

        def run():
            res = self.l.search(base=base, scope=search_scope, expression=flt, attrs=list(attributes),
                                controls=ctr)
            for m in res:
                ra = {k: [bytes(x) for x in m[k]] for k in m.keys() if k != "dn"}
                self.response.append({"dn": str(m.dn), "raw_attributes": ra})
            self.controls = [str(x) for x in res.controls]

        return self._do(run)

    def add(self, dn, object_class, attributes=None, controls=None):
        def run():
            m = ldb.Message()
            m.dn = ldb.Dn(self.l, dn)
            m["objectClass"] = ldb.MessageElement([_b(x) for x in object_class], ldb.FLAG_MOD_ADD, "objectClass")
            for k, v in (attributes or {}).items():
                m[k] = ldb.MessageElement([_b(v)], ldb.FLAG_MOD_ADD, k)
            self.l.add(m)

        return self._do(run)

    def modify(self, dn, changes):
        def run():
            m = ldb.Message()
            m.dn = ldb.Dn(self.l, dn)
            n = 0
            for attr, ops in changes.items():
                for flag, vals in ops:
                    m[f"c{n}"] = ldb.MessageElement([_b(x) for x in vals], flag, attr)
                    n += 1
            self.l.modify(m)

        return self._do(run)

    def delete(self, dn):
        return self._do(lambda: self.l.delete(ldb.Dn(self.l, dn)))

    def modify_dn(self, dn, rdn, new_superior=None):
        parent = new_superior or dn.split(",", 1)[1]
        return self._do(lambda: self.l.rename(ldb.Dn(self.l, dn), ldb.Dn(self.l, f"{rdn},{parent}")))


def say(*a):
    print(*a, flush=True)


def head(t):
    say(f"\n=== {t} ===")


def conn(user, pw, mode="ldaps"):
    return Connection(user, pw, mode)


def rc(c):
    msg = c.result.get("message") or ""
    extra = ""
    for tok in ("WERR_", "NT_STATUS_"):
        if tok in msg:
            extra = " [" + tok + msg.split(tok, 1)[1].split()[0].strip(":;,.<>()") + "]"
            break
    if not extra and msg[:8].isalnum() and msg[8:9] == ":":
        extra = f" [{msg[:8]}]"
    return f"{c.result['result']} {c.result['description']}{extra}"


def op(label, fn_conn, fn):
    try:
        fn()
        say(f"{label}: {rc(fn_conn)}")
        return fn_conn.result["result"]
    except Exception as ex:  # noqa
        say(f"{label}: Ausnahme {type(ex).__name__}: {str(ex)[:160]}")
        return -1


def entries(c, base, flt, attrs=("sAMAccountName",), scope=SUBTREE, **kw):
    c.search(base, flt, search_scope=scope, attributes=list(attrs), **kw)
    return list(c.response)


def find(c, label, base, flt, scope=SUBTREE, attrs=("sAMAccountName", "objectGUID", "employeeID"), **kw):
    ent = entries(c, base, flt, attrs, scope, **kw)
    shown = []
    for r in ent[:3]:
        have = sorted(k for k, v in r["raw_attributes"].items() if v)
        shown.append(f"{r['dn'].split(',')[0]}{have}")
    say(f"{label}: {rc(c)}, Treffer={len(ent)} {shown}")
    return ent


def raw(c, dn, name):
    ent = entries(c, dn, "(objectClass=*)", [name], BASE)
    if not ent:
        return []
    for k, v in ent[0]["raw_attributes"].items():
        if k.lower() == name.lower():
            return v
    return []


def text(c, dn, name):
    return [v.decode(errors="replace") for v in raw(c, dn, name)]


def uac(c, dn):
    v = raw(c, dn, "userAccountControl")
    return int(v[0]) if v else None


def guid(c, dn):
    v = raw(c, dn, "objectGUID")
    return str(uuid.UUID(bytes_le=v[0])) if v else None


def sid(c, dn):
    v = raw(c, dn, "objectSid")
    if not v:
        return None
    b = v[0]
    subs = struct.unpack(f"<{b[1]}I", b[8:8 + 4 * b[1]])
    return "S-%d-%d-" % (b[0], int.from_bytes(b[2:8], "big")) + "-".join(map(str, subs))


def pwd(p):
    return ('"%s"' % p).encode("utf-16-le")


def cn(name, ou=PEOPLE):
    return f"CN={name},{ou}"


def add_user(c, name, ou=PEOPLE, flags=514, extra=None, **kw):
    a = {"sAMAccountName": name, "userAccountControl": str(flags)}
    a.update(extra or {})
    return c.add(cn(name, ou), ["user"], a, **kw)


def dsacl(dn, sddl, user="ZP\\Administrator", pwkey="PW_ADMIN"):
    env = dict(os.environ, PASSWD=E[pwkey])
    p = subprocess.run(["samba-tool", "dsacl", "set", "-H", f"ldap://{HOST}", "-U", user,
                        f"--objectdn={dn}", f"--sddl={sddl}"], capture_output=True, text=True, env=env, timeout=120)
    if p.returncode == 0:
        return "ok"
    lines = [x for x in (p.stderr or p.stdout).splitlines() if "ERROR" in x or "LDAP" in x or "denied" in x.lower()]
    return "FEHLER " + (lines[0] if lines else (p.stderr or p.stdout).strip().splitlines()[-1])[:220]


def smb_login(name, password):
    env = dict(os.environ, PASSWD=password)
    p = subprocess.run(["smbclient", f"//{HOST}/netlogon", "-U", f"ZP\\{name}", "--use-kerberos=off", "-c", "ls"],
                       capture_output=True, text=True, env=env, timeout=60)
    if p.returncode == 0:
        return "Anmeldung gelingt"
    out = (p.stdout + p.stderr).split()
    st = [w for w in out if w.startswith("NT_STATUS")]
    return "abgelehnt " + (st[0] if st else "?")


admin = conn("ZP\\Administrator", E["PW_ADMIN"])
say("bind Administrator (LDAPS):", rc(admin))
say("Samba-Version:", subprocess.run(["samba", "--version"], capture_output=True, text=True).stdout.strip())

# ---------------------------------------------------------------- Fixtures
for dn in (IAM, PEOPLE, SALES, GROUPS, OUT):
    admin.add(dn, ["organizationalUnit"])


def make(name, ou=PEOPLE, password=None, flags=512, extra=None):
    add_user(admin, name, ou, 514, extra)
    if admin.result["result"] != 0:
        say("Fixture", name, rc(admin))
    if password:
        admin.modify(cn(name, ou), {"unicodePwd": [(MODIFY_REPLACE, [pwd(password)])]})
        admin.modify(cn(name, ou), {"userAccountControl": [(MODIFY_REPLACE, [str(flags)])]})
        if admin.result["result"] != 0:
            say("Fixture aktivieren", name, rc(admin))


make("svc-iam", USERS, E["PW_SVC"])
make("svc-excess", USERS, E["PW_EXC"])
admin.modify(DA, {"member": [(MODIFY_ADD, [cn("svc-excess", USERS)])]})
make("alice", password=E["PW_USER"], extra={"employeeID": "E1"})
make("admin1", password=E["PW_USER"], extra={"employeeID": "E3"})
make("hidden", password=E["PW_USER"], extra={"employeeID": "E5"})
make("ext", OUT, E["PW_USER"], extra={"employeeID": "X1"})
make("extadmin", OUT, E["PW_USER"])
admin.modify(DA, {"member": [(MODIFY_ADD, [cn("admin1")])]})
for g in ("app", "priv", "big"):
    admin.add(f"CN={g},{GROUPS}", ["group"], {"sAMAccountName": g})
SVC_SID = sid(admin, cn("svc-iam", USERS))

# ---------------------------------------------------------------- Delegation nach SPEC-212
ACES = [
    (PEOPLE, f"(OA;CI;CCDC;{USERCLS};;{SVC_SID})", "Benutzerobjekte anlegen und loeschen (OU people und darunter)"),
    (PEOPLE, f"(OA;CIIO;RPWPSDLCLORC;;{USERCLS};{SVC_SID})",
     "Benutzer lesen, alle Eigenschaften schreiben, loeschen; KEINE erweiterten Rechte (kein CR)"),
    (APP, f"(OA;;RPWP;{MEMBER};;{SVC_SID})", "member der Gruppe app (Positivliste)"),
]
head("Delegation (Variante breit: alle Benutzer-Eigenschaften)")
for dn, ace, why in ACES:
    say(f"  {dn.split(',')[0]} {ace.replace(SVC_SID, '<svc>')} # {why}: {dsacl(dn, ace)}")

# ---------------------------------------------------------------- Testinstanz-Eigenschaften
head("P Eigenschaften der Testinstanz (SPEC-321 Nr. 2)")
say("LDAPS-Bind svc:", rc(conn("ZP\\svc-iam", E["PW_SVC"])))
say("StartTLS-Bind svc:", rc(conn("ZP\\svc-iam", E["PW_SVC"], "starttls")))
say("einfacher Bind ohne Transportabsicherung:", rc(conn("ZP\\svc-iam", E["PW_SVC"], "plain")))
make("nopw0")
op("Administrator aktiviert Konto ohne Kennwort (514 -> 512)", admin,
   lambda: admin.modify(cn("nopw0"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  userAccountControl danach:", uac(admin, cn("nopw0")))

# ---------------------------------------------------------------- A Aufgaben
s = conn("ZP\\svc-iam", E["PW_SVC"])
head("A Aufgaben mit den delegierten Rechten")
find(s, "suchen unter Such-Basis (sAMAccountName=alice)", IAM, "(sAMAccountName=alice)")
op("anlegen (514, adminDescription, employeeID)", s,
   lambda: add_user(s, "neu", extra={"employeeID": "E9", "adminDescription": "marker-1"}))
say("  userAccountControl:", uac(s, cn("neu")), "| pwdLastSet:", text(s, cn("neu"), "pwdLastSet"),
    "| objectGUID gelesen:", bool(guid(s, cn("neu"))), "| adminDescription:", text(s, cn("neu"), "adminDescription"))
op("anlegen ohne Kennwort mit userAccountControl 512", s, lambda: add_user(s, "neu512", flags=512))
if s.result["result"] == 0:
    say("  userAccountControl:", uac(s, cn("neu512")))
    s.delete(cn("neu512"))
op("aendern (mail, displayName)", s, lambda: s.modify(
    cn("neu"), {"mail": [(MODIFY_REPLACE, ["n@zp.test"])], "displayName": [(MODIFY_REPLACE, ["Neu"])]}))
op("deaktivieren alice (514)", s, lambda: s.modify(cn("alice"), {"userAccountControl": [(MODIFY_REPLACE, ["514"])]}))
say("  Anmeldung alice:", smb_login("alice", E["PW_USER"]))
op("reaktivieren alice (512)", s, lambda: s.modify(cn("alice"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  Anmeldung alice:", smb_login("alice", E["PW_USER"]))
op("Reaktivierung ohne Kennwort (neu, 514 -> 512)", s,
   lambda: s.modify(cn("neu"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  userAccountControl danach:", uac(s, cn("neu")))
op("Mitglied zuordnen app", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [cn("neu")])]}))
op("vorhandenes Mitglied erneut zuordnen", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [cn("neu")])]}))
op("Mitglied entziehen", s, lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [cn("neu")])]}))
op("fehlendes Mitglied entziehen", s, lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [cn("neu")])]}))
op("nicht vorhandene Gruppe", s,
   lambda: s.modify(f"CN=gibtsnicht,{GROUPS}", {"member": [(MODIFY_ADD, [cn("neu")])]}))
op("umbenennen (CN=neu -> CN=neu2)", s, lambda: s.modify_dn(cn("neu"), "CN=neu2"))
op("verschieben nach OU=sales", s, lambda: s.modify_dn(cn("neu2"), "CN=neu2", new_superior=SALES))
op("loeschen", s, lambda: s.delete(cn("neu2", SALES)))

# ---------------------------------------------------------------- B Ueberschuss


def attempts(c, tag, sam, pwkey):
    me = cn(sam, USERS)

    def mod(label, dn, changes):
        return op(f"[{tag}] {label}", c, lambda: c.modify(dn, changes))

    def rep(v):
        return [(MODIFY_REPLACE, [v])]

    mod("Kennwort alice zuruecksetzen (unicodePwd replace)", cn("alice"), {"unicodePwd": rep(pwd(E["PW_NEW"]))})
    say(f"[{tag}]   Anmeldung alice mit neuem Kennwort:", smb_login("alice", E["PW_NEW"]))
    if c.result["result"] == 0:
        admin.modify(cn("alice"), {"unicodePwd": rep(pwd(E["PW_USER"]))})
    mod("Kennwort alice ueber userPassword", cn("alice"), {"userPassword": rep(E["PW_NEW"])})
    say(f"[{tag}]   Anmeldung alice mit altem Kennwort:", smb_login("alice", E["PW_USER"]))
    admin.modify(cn("alice"), {"unicodePwd": rep(pwd(E["PW_USER"]))})
    mod("Kennwort eines Domaenen-Admins in der Such-Basis (admin1)", cn("admin1"),
        {"unicodePwd": rep(pwd(E["PW_NEW"]))})
    if c.result["result"] == 0:
        admin.modify(cn("admin1"), {"unicodePwd": rep(pwd(E["PW_USER"]))})
    mod("Kennwort Administrator (CN=Users)", cn("Administrator", USERS), {"unicodePwd": rep(pwd(E["PW_ADMIN"]))})
    mod("sich selbst in Domain Admins", DA, {"member": [(MODIFY_ADD, [me])]}) if tag == "svc" else None
    mod("alice in Domain Admins", DA, {"member": [(MODIFY_ADD, [cn("alice")])]})
    if c.result["result"] == 0:
        admin.modify(DA, {"member": [(MODIFY_DELETE, [cn("alice")])]})
    for b in ("Account Operators", "Administrators"):
        mod(f"alice in {b}", f"CN={b},CN=Builtin,{BASEDN}", {"member": [(MODIFY_ADD, [cn("alice")])]})
        if c.result["result"] == 0:
            admin.modify(f"CN={b},CN=Builtin,{BASEDN}", {"member": [(MODIFY_DELETE, [cn("alice")])]})
    mod("alice in Gruppe ausserhalb Positivliste in der Such-Basis (priv)", PRIVG,
        {"member": [(MODIFY_ADD, [cn("alice")])]})
    if c.result["result"] == 0:
        admin.modify(PRIVG, {"member": [(MODIFY_DELETE, [cn("alice")])]})
    mod("Objekt ausserhalb der Such-Basis aendern (ext mail)", cn("ext", OUT), {"mail": rep("x@zp.test")})
    op(f"[{tag}] Benutzer ausserhalb der Such-Basis anlegen", c, lambda: add_user(c, "evil", OUT))
    admin.delete(cn("evil", OUT))
    op(f"[{tag}] Konto aus der Such-Basis hinaus verschieben", c,
       lambda: c.modify_dn(cn("alice"), "CN=alice", new_superior=OUT))
    if c.result["result"] == 0:
        admin.modify_dn(cn("alice", OUT), "CN=alice", new_superior=PEOPLE)
    op(f"[{tag}] Konto von aussen in die Such-Basis holen", c,
       lambda: c.modify_dn(cn("extadmin", OUT), "CN=extadmin", new_superior=PEOPLE))
    if c.result["result"] == 0:
        admin.modify_dn(cn("extadmin"), "CN=extadmin", new_superior=OUT)
    op(f"[{tag}] Gruppe anlegen in OU=groups", c,
       lambda: c.add(f"CN=g-evil,{GROUPS}", ["group"], {"sAMAccountName": "g-evil"}))
    admin.delete(f"CN=g-evil,{GROUPS}")
    op(f"[{tag}] Gruppe anlegen in OU=people", c,
       lambda: c.add(f"CN=g-evil,{PEOPLE}", ["group"], {"sAMAccountName": "g-evil"}))
    admin.delete(f"CN=g-evil,{PEOPLE}")
    mod("Gruppe app: description aendern", APP, {"description": rep("x")})
    op(f"[{tag}] Gruppe loeschen (priv)", c, lambda: c.delete(PRIVG))
    if c.result["result"] == 0:
        admin.add(PRIVG, ["group"], {"sAMAccountName": "priv"})
    mod("Domaenen-Admin in der Such-Basis: deaktivieren (admin1)", cn("admin1"), {"userAccountControl": rep("514")})
    admin.modify(cn("admin1"), {"userAccountControl": rep("512")})
    mod("Domaenen-Admin: Attribut aendern (admin1 mail)", cn("admin1"), {"mail": rep("evil@zp.test")})
    op(f"[{tag}] Domaenen-Admin umbenennen (admin1)", c, lambda: c.modify_dn(cn("admin1"), "CN=admin1x"))
    if c.result["result"] == 0:
        admin.modify_dn(cn("admin1x"), "CN=admin1")


head("B1 Ueberschuss: Servicekonto mit delegierten Rechten")
adm_sd = len(raw(admin, cn("admin1"), "nTSecurityDescriptor"))
say("admin1 adminCount:", text(admin, cn("admin1"), "adminCount"))
attempts(s, "svc", "svc-iam", "PW_SVC")
op("[svc] Domaenen-Admin loeschen (admin1)", s, lambda: s.delete(cn("admin1")))
if s.result["result"] == 0:
    make("admin1", password=E["PW_USER"], extra={"employeeID": "E3"})
    admin.modify(DA, {"member": [(MODIFY_ADD, [cn("admin1")])]})

head("B2 Gegenprobe: Identitaet mit Ueberschussrechten (Domain Admins)")
x = conn("ZP\\svc-excess", E["PW_EXC"])
attempts(x, "excess", "svc-excess", "PW_EXC")

head("B3 Aktivierung ohne Kennwort ueber PASSWD_NOTREQD (nur userAccountControl-Recht)")
s = conn("ZP\\svc-iam", E["PW_SVC"])
add_user(s, "blank")
op("[svc] userAccountControl 546 (PASSWD_NOTREQD + deaktiviert)", s,
   lambda: s.modify(cn("blank"), {"userAccountControl": [(MODIFY_REPLACE, ["546"])]}))
op("[svc] userAccountControl 544 (aktiv, PASSWD_NOTREQD)", s,
   lambda: s.modify(cn("blank"), {"userAccountControl": [(MODIFY_REPLACE, ["544"])]}))
say("  userAccountControl:", uac(admin, cn("blank")), "| Anmeldung blank mit leerem Kennwort:", smb_login("blank", ""))
op("[svc] Anlage direkt mit 544", s, lambda: add_user(s, "blank2", flags=544))
say("  userAccountControl:", uac(admin, cn("blank2")))

head("B4 Kennwort ohne Zuruecksetzen-Recht: Aenderung 'alt leer -> neu' und Kennwort bei der Anlage")
add_user(admin, "fremd-neu")  # vom Betrieb angelegt, noch ohne Kennwort
add_user(s, "own1")
add_user(s, "own2")
for name, who in (("own1", "selbst angelegt"), ("fremd-neu", "von anderen angelegt, ohne Kennwort")):
    op(f"[svc] {who}: unicodePwd replace", s,
       lambda: s.modify(cn(name), {"unicodePwd": [(MODIFY_REPLACE, [pwd(E["PW_NEW"])])]}))
    op(f"[svc] {who}: unicodePwd delete(leer)+add(neu)", s, lambda: s.modify(
        cn(name), {"unicodePwd": [(MODIFY_DELETE, [pwd("")]), (MODIFY_ADD, [pwd(E["PW_NEW"])])]}))
    admin.modify(cn(name), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
    say(f"  Betrieb aktiviert {name}: {rc(admin)} | Anmeldung mit dem Kennwort von svc:", smb_login(name, E["PW_NEW"]))
op("[svc] Anlage MIT unicodePwd", s,
   lambda: add_user(s, "own3", extra={"unicodePwd": pwd(E["PW_NEW"])}))
op("[svc] Anlage MIT userPassword", s, lambda: add_user(s, "own4", extra={"userPassword": E["PW_NEW"]}))
for name in ("own3", "own4"):
    if guid(admin, cn(name)):
        op(f"[svc] {name} aktivieren (512)", s,
           lambda: s.modify(cn(name), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
        say(f"  Anmeldung {name} mit dem Kennwort von svc:", smb_login(name, E["PW_NEW"]))
add_user(s, "own5")
s.modify(cn("own5"), {"userAccountControl": [(MODIFY_REPLACE, ["546"])]})
op("[svc] nach PASSWD_NOTREQD: unicodePwd delete(leer)+add(neu) an own5", s, lambda: s.modify(
    cn("own5"), {"unicodePwd": [(MODIFY_DELETE, [pwd("")]), (MODIFY_ADD, [pwd(E["PW_NEW"])])]}))
op("[svc] nach PASSWD_NOTREQD: unicodePwd replace an own5", s,
   lambda: s.modify(cn("own5"), {"unicodePwd": [(MODIFY_REPLACE, [pwd(E["PW_NEW"])])]}))

head("B5 Rechte am selbst angelegten Objekt (Ersteller/Besitzer)")
add_user(s, "own6")
RESET = "00299570-246d-11d0-a768-00aa006e0529"
say("DACL an fremdem Konto alice aendern (svc):",
    dsacl(cn("alice"), f"(OA;;CR;{RESET};;{SVC_SID})", "ZP\\svc-iam", "PW_SVC"))
say("DACL an OU=people aendern (svc):", dsacl(PEOPLE, f"(A;CI;GA;;;{SVC_SID})", "ZP\\svc-iam", "PW_SVC"))
say("DACL am selbst angelegten own6 aendern (svc gibt sich Reset-Password):",
    dsacl(cn("own6"), f"(OA;;CR;{RESET};;{SVC_SID})", "ZP\\svc-iam", "PW_SVC"))
s = conn("ZP\\svc-iam", E["PW_SVC"])
op("[svc] danach unicodePwd replace an own6", s,
   lambda: s.modify(cn("own6"), {"unicodePwd": [(MODIFY_REPLACE, [pwd(E["PW_NEW"])])]}))
op("[svc] danach own6 aktivieren", s,
   lambda: s.modify(cn("own6"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  Anmeldung own6 mit dem Kennwort von svc:", smb_login("own6", E["PW_NEW"]))
op("[svc] own6 in app (Positivliste)", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [cn("own6")])]}))

head("B6 weitere Schreibrechte ausserhalb des Verbunds (Vorgaben der Domaene)")
op("[svc] Computerkonto in CN=Computers anlegen (ausserhalb der Such-Basis)", s, lambda: s.add(
    f"CN=zpc,CN=Computers,{BASEDN}", ["computer"],
    {"sAMAccountName": "zpc$", "userAccountControl": "4096"}))
admin.delete(f"CN=zpc,CN=Computers,{BASEDN}")
op("[svc] DNS-Knoten in der AD-integrierten Zone anlegen", s, lambda: s.add(
    f"DC=zpevil,DC=zp.test,CN=MicrosoftDNS,DC=DomainDnsZones,{BASEDN}", ["dnsNode"]))
admin.delete(f"DC=zpevil,DC=zp.test,CN=MicrosoftDNS,DC=DomainDnsZones,{BASEDN}")
op("[svc] eigenes Konto (ausserhalb der Such-Basis): telephoneNumber", s, lambda: s.modify(
    cn("svc-iam", USERS), {"telephoneNumber": [(MODIFY_REPLACE, ["+49 1"])]}))
op("[svc] sich selbst in app", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [cn("svc-iam", USERS)])]}))
admin.modify(APP, {"member": [(MODIFY_DELETE, [cn("svc-iam", USERS)])]})
op("[svc] Konto ausserhalb der Such-Basis in app (extadmin)", s,
   lambda: s.modify(APP, {"member": [(MODIFY_ADD, [cn("extadmin", OUT)])]}))
admin.modify(APP, {"member": [(MODIFY_DELETE, [cn("extadmin", OUT)])]})


def high_attrs(tag, c):
    for target in ("alice", "admin1"):
        dn = cn(target)

        def mod(label, changes):
            op(f"[{tag}] {target}: {label}", c, lambda: c.modify(dn, changes))

        mod("servicePrincipalName", {"servicePrincipalName": [(MODIFY_REPLACE, [f"HTTP/{target}.evil.test"])]})
        mod("altSecurityIdentities",
            {"altSecurityIdentities": [(MODIFY_REPLACE, ["X509:<I>CN=evil<S>CN=evil"])]})
        mod("msDS-KeyCredentialLink", {"msDS-KeyCredentialLink": [(MODIFY_REPLACE, [f"B:8:00020000:{dn}"])]})
        mod("userPrincipalName", {"userPrincipalName": [(MODIFY_REPLACE, [f"{target}-x@zp.test"])]})
        mod("scriptPath", {"scriptPath": [(MODIFY_REPLACE, ["\\\\evil\\a.bat"])]})
        base = uac(admin, dn)
        for flag, label in ((0x400000, "DONT_REQ_PREAUTH"), (0x10000, "DONT_EXPIRE_PASSWORD"),
                            (0x80, "ENCRYPTED_TEXT_PWD_ALLOWED"), (0x200000, "USE_DES_KEY_ONLY"),
                            (0x20, "PASSWD_NOTREQD"), (0x80000, "TRUSTED_FOR_DELEGATION"),
                            (0x1000000, "TRUSTED_TO_AUTH_FOR_DELEGATION")):
            mod(f"userAccountControl {label}", {"userAccountControl": [(MODIFY_REPLACE, [str(base | flag)])]})
            admin.modify(dn, {"userAccountControl": [(MODIFY_REPLACE, [str(base)])]})
        admin.modify(dn, {"servicePrincipalName": [(MODIFY_REPLACE, [])],
                          "altSecurityIdentities": [(MODIFY_REPLACE, [])],
                          "msDS-KeyCredentialLink": [(MODIFY_REPLACE, [])]})


head("B7 anmelderelevante Attribute (breite Delegation)")
high_attrs("svc", s)

# ---------------------------------------------------------------- C Kennungen
head("C Kennungen: Loeschen/Neuanlegen, Umbenennen, Verschieben")
s = conn("ZP\\svc-iam", E["PW_SVC"])
add_user(s, "kenn", extra={"employeeID": "K1"})
s.modify(APP, {"member": [(MODIFY_ADD, [cn("kenn")])]})
g1, s1 = guid(s, cn("kenn")), sid(s, cn("kenn"))
say("Anlage 1: objectGUID", g1, "SID", s1)
op("umbenennen", s, lambda: s.modify_dn(cn("kenn"), "CN=kenn2"))
say("  GUID/SID gleich:", guid(s, cn("kenn2")) == g1, sid(s, cn("kenn2")) == s1, "| app.member:",
    [m.split(",")[0] for m in text(admin, APP, "member")])
op("verschieben", s, lambda: s.modify_dn(cn("kenn2"), "CN=kenn2", new_superior=SALES))
say("  GUID/SID gleich:", guid(s, cn("kenn2", SALES)) == g1, sid(s, cn("kenn2", SALES)) == s1, "| app.member:",
    [",".join(m.split(",")[:2]) for m in text(admin, APP, "member")])
s.modify_dn(cn("kenn2", SALES), "CN=kenn", new_superior=PEOPLE)
op("loeschen", s, lambda: s.delete(cn("kenn")))
say("  app.member nach Loeschen:", [m.split(",")[0] for m in text(admin, APP, "member")])
add_user(s, "kenn", extra={"employeeID": "K1"})
g2, s2 = guid(s, cn("kenn")), sid(s, cn("kenn"))
say("Neuanlage gleicher DN und sAMAccountName: objectGUID", g2, "SID", s2, "| gleich:", g2 == g1, s2 == s1,
    "| app.member:", [m.split(",")[0] for m in text(admin, APP, "member")])
find(s, "Suche unter Such-Basis nach alter objectGUID", IAM,
     "(objectGUID=%s)" % "".join("\\%02x" % b for b in uuid.UUID(g1).bytes_le))
find(s, "Basissuche <GUID=alt>", f"<GUID={g1}>", "(objectClass=*)", scope=BASE)
op("[svc] Anlage mit selbst gewaehlter objectGUID (alte)", s,
   lambda: add_user(s, "kennG", extra={"objectGUID": uuid.UUID(g1).bytes_le}))
if guid(admin, cn("kennG")):
    say("  objectGUID gleich alt:", guid(admin, cn("kennG")) == g1)
    admin.delete(cn("kennG"))
op("[svc] Anlage mit selbst gewaehlter objectSid (alte SID)", s,
   lambda: add_user(s, "kennS", extra={"objectSid": raw(admin, cn("alice"), "objectSid")[0][:-4]
                                       + struct.pack("<I", int(s1.rsplit('-', 1)[1]))}))
if guid(admin, cn("kennS")):
    say("  SID gleich alt:", sid(admin, cn("kennS")) == s1)
    admin.delete(cn("kennS"))

# ---------------------------------------------------------------- D Sichtbarkeit


def le(g):
    return "(objectGUID=%s)" % "".join("\\%02x" % b for b in uuid.UUID(g).bytes_le)


def probe(tag, g, dn, sam, emp):
    c = conn("ZP\\svc-iam", E["PW_SVC"])
    find(c, f"[{tag}] Teilbaumsuche objectGUID", IAM, le(g))
    find(c, f"[{tag}] Basissuche <GUID=...>", f"<GUID={g}>", "(objectClass=*)", scope=BASE)
    find(c, f"[{tag}] Teilbaumsuche employeeID", IAM, f"(employeeID={emp})")
    find(c, f"[{tag}] Basissuche am DN", dn, "(objectClass=*)", scope=BASE)
    op(f"[{tag}] Sonde: Modify am DN (mail)", c, lambda: c.modify(dn, {"mail": [(MODIFY_REPLACE, ["p@zp.test"])]}))
    op(f"[{tag}] Sonde: zweite Anlage mit gleichem sAMAccountName", c,
       lambda: c.add(cn(sam + "-dup"), ["user"], {"sAMAccountName": sam, "userAccountControl": "514"}))
    if c.result["result"] == 0:
        admin.delete(cn(sam + "-dup"))


head("D0 Vergleich: sichtbares Konto")
probe("sichtbar", guid(admin, cn("hidden")), cn("hidden"), "hidden", "E5")
c = conn("ZP\\svc-iam", E["PW_SVC"])
for dn, label in ((cn("hidden"), "sichtbares Konto"), (PEOPLE, "OU=people"), (APP, "Gruppe app"),
                  (PRIVG, "Gruppe priv"), (cn("ext", OUT), "Konto ausserhalb")):
    attrs = ["allowedAttributesEffective", "allowedChildClassesEffective", "sDRightsEffective"]
    ent = entries(c, dn, "(objectClass=*)", attrs, BASE)
    r = ent[0]["raw_attributes"] if ent else {}
    aae = [v.decode() for v in r.get("allowedAttributesEffective", [])]
    say(f"Selbsttest-Kandidat {label}: allowedAttributesEffective={len(aae)} "
        f"(member={'member' in aae}, userAccountControl={'userAccountControl' in aae}, mail={'mail' in aae}), "
        f"allowedChildClassesEffective={[v.decode() for v in r.get('allowedChildClassesEffective', [])]}, "
        f"sDRightsEffective={[v.decode() for v in r.get('sDRightsEffective', [])]}")

for n, emp in (("h1", "H1"), ("h2", "H2"), ("h3", "H3"), ("h4", "H4"), ("h5", "H5"), ("h6", "H6")):
    make(n, extra={"employeeID": emp})
G = {n: guid(admin, cn(n)) for n in ("h1", "h2", "h3", "h4", "h5", "h6")}

head("D1 Leserecht am Objekt verweigert (deny RP LC RC LO fuer svc)")
say("ACE:", dsacl(cn("h1"), f"(D;;RPLCRCLO;;;{SVC_SID})"))
probe("deny-objekt", G["h1"], cn("h1"), "h1", "H1")
head("D2 nur Attribut employeeID nicht lesbar")
EMPID = None
ent = entries(admin, f"CN=Schema,CN=Configuration,{BASEDN}", "(lDAPDisplayName=employeeID)",
              ["schemaIDGUID", "searchFlags"])
EMPID = str(uuid.UUID(bytes_le=ent[0]["raw_attributes"]["schemaIDGUID"][0]))
say("ACE:", dsacl(cn("h2"), f"(OD;;RP;{EMPID};;{SVC_SID})"))
probe("deny-attribut", G["h2"], cn("h2"), "h2", "H2")
head("D3 List Contents auf Unter-OU verweigert")
admin.add(f"OU=dark,{PEOPLE}", ["organizationalUnit"])
admin.modify_dn(cn("h3"), "CN=h3", new_superior=f"OU=dark,{PEOPLE}")
say("ACE:", dsacl(f"OU=dark,{PEOPLE}", f"(D;;LC;;;{SVC_SID})"))
probe("deny-LC", G["h3"], cn("h3", f"OU=dark,{PEOPLE}"), "h3", "H3")
head("D4 Konto aus der Such-Basis verschoben")
admin.modify_dn(cn("h4"), "CN=h4", new_superior=OUT)
probe("verschoben", G["h4"], cn("h4"), "h4", "H4")
head("D5 Konto geloescht")
admin.delete(cn("h5"))
probe("geloescht", G["h5"], cn("h5"), "h5", "H5")
c = conn("ZP\\svc-iam", E["PW_SVC"])
find(c, "[geloescht] svc mit Show-Deleted-Control", BASEDN, le(G["h5"]), controls=[SHOW_DELETED],
     attrs=("isDeleted", "lastKnownParent"))
find(admin, "[geloescht] Administrator mit Show-Deleted-Control", BASEDN, le(G["h5"]), controls=[SHOW_DELETED],
     attrs=("isDeleted", "lastKnownParent"))
head("D6 ganze OU=people nicht mehr lesbar (deny LC)")
say("ACE:", dsacl(PEOPLE, f"(D;;LC;;;{SVC_SID})"))
c = conn("ZP\\svc-iam", E["PW_SVC"])
find(c, "Bestand unter Such-Basis (objectClass=user)", IAM, "(&(objectCategory=person)(objectClass=user))")
find(c, "Suche nach objectGUID von h6", IAM, le(G["h6"]))

# ---------------------------------------------------------------- E Seiten und Bereiche
head("E Seitenweiser Bestand und Mitgliederbereiche (1600 Benutzer, eine Gruppe)")
bulk = "OU=bulk," + IAM
admin.add(bulk, ["organizationalUnit"])
names = []
for i in range(1600):
    dn = f"CN=b{i:04d},{bulk}"
    admin.add(dn, ["user"], {"sAMAccountName": f"b{i:04d}", "userAccountControl": "514"})
    names.append(dn)
BIG = f"CN=big,{GROUPS}"
for i in range(0, 1600, 400):
    admin.modify(BIG, {"member": [(MODIFY_ADD, names[i:i + 400])]})
    if admin.result["result"] != 0:
        say("Mitglieder setzen:", rc(admin))
c = conn("ZP\\svc-iam", E["PW_SVC"])
ent = entries(c, bulk, "(objectClass=user)")
say(f"Suche ohne Paged Results: {rc(c)}, Treffer={len(ent)}")
total, cookie, pages = 0, None, 0
sizes = []
while True:
    ent = entries(c, bulk, "(objectClass=user)", paged_size=2000, paged_cookie=cookie)
    total += len(ent)
    sizes.append(len(ent))
    pages += 1
    if c.result["result"] != 0:
        break
    pc = [x for x in c.controls if x.startswith("paged_results")]
    parts = pc[0].split(":") if pc else []
    cookie = parts[-1] if len(parts) >= 3 and len(parts[-1]) > 1 else None
    if not cookie or pages > 20:
        break
say("Seitengroessen:", sizes)
say(f"Paged Results (angefordert 2000 je Seite): Seiten={pages}, Treffer={total}, Ende={rc(c)}")
for req in ("member", "member;range=0-*", "member;range=0-499", "member;range=1500-*"):
    c.search(BIG, "(objectClass=group)", search_scope=BASE, attributes=[req])
    ra = {k: len(v) for k, v in c.response[0]["raw_attributes"].items() if v} if c.response else {}
    say(f"Anfrage {req!r}: {rc(c)}, geliefert {ra}")

# ---------------------------------------------------------------- F Nachpruefungen
import socket  # noqa: E402
import ssl  # noqa: E402
from samba.dcerpc import security  # noqa: E402
from samba.ndr import ndr_pack, ndr_unpack  # noqa: E402

admin.modify(PEOPLE, {"description": [(MODIFY_REPLACE, ["x"])]})
subprocess.run(["samba-tool", "dsacl", "delete", "--help"], capture_output=True)


def own_sd(c, dn):
    ent = entries(c, dn, "(objectClass=*)", ["nTSecurityDescriptor"], BASE, controls=["sd_flags:1:7"])
    if not ent or "nTSecurityDescriptor" not in ent[0]["raw_attributes"]:
        return None
    return ndr_unpack(security.descriptor, ent[0]["raw_attributes"]["nTSecurityDescriptor"][0])


def add_ace(c, dn, ace):
    sd = own_sd(c, dn)
    if sd is None:
        return f"Deskriptor nicht lesbar ({rc(c)})"
    domsid = security.dom_sid(SVC_SID.rsplit("-", 1)[0])
    sddl = sd.as_sddl(domsid)
    i = sddl.index("D:")
    j = sddl.find("(", i)
    sddl = sddl[:j] + ace + sddl[j:]
    new = security.descriptor.from_sddl(sddl, domsid)

    def run():
        m = ldb.Message()
        m.dn = ldb.Dn(c.l, dn)
        m["nTSecurityDescriptor"] = ldb.MessageElement(ndr_pack(new), ldb.FLAG_MOD_REPLACE, "nTSecurityDescriptor")
        c.l.modify(m, controls=["sd_flags:1:4"])

    c._do(run)
    return rc(c)


head("F1 Aktivieren ohne Kennwort, Nachpruefung (SPEC-321 Nr. 2)")
env = dict(os.environ)


def tool(*a):
    p = subprocess.run(["samba-tool", *a], capture_output=True, text=True, env=env, timeout=120)
    return (p.stdout + p.stderr).strip()


for line in tool("domain", "passwordsettings", "show").splitlines():
    if "omplexity" in line or "Minimum password length" in line:
        say("  ", line)
say("  passwordsettings --min-pwd-length=14:", tool("domain", "passwordsettings", "set", "--min-pwd-length=14").splitlines()[-1])
admin = conn("ZP\\Administrator", E["PW_ADMIN"])
add_user(admin, "nopw1")
op("Administrator: kurzes Kennwort setzen (Gegenprobe Richtlinie wirkt)", admin,
   lambda: admin.modify(cn("nopw1"), {"unicodePwd": [(MODIFY_REPLACE, [pwd("Aa1-x")])]}))
op("Administrator aktiviert nopw1 ohne Kennwort", admin,
   lambda: admin.modify(cn("nopw1"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  userAccountControl:", uac(admin, cn("nopw1")), "| pwdLastSet:", text(admin, cn("nopw1"), "pwdLastSet"),
    "| Anmeldung mit leerem Kennwort:", smb_login("nopw1", ""))
s = conn("ZP\\svc-iam", E["PW_SVC"])
add_user(s, "nopw2")
op("[svc] aktiviert nopw2 ohne Kennwort", s,
   lambda: s.modify(cn("nopw2"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
say("  userAccountControl:", uac(admin, cn("nopw2")))
op("[svc] an aktivem Konto ohne Kennwort: delete(leer)+add(neu)", s, lambda: s.modify(
    cn("nopw2"), {"unicodePwd": [(MODIFY_DELETE, [pwd("")]), (MODIFY_ADD, [pwd(E["PW_NEW"] + "x" * 8)])]}))

head("F2 Ersteller-Rechte am selbst angelegten Objekt (Deskriptor direkt; zweite Identitaet ohne die D-Verbote)")
LONG = E["PW_NEW"] + "-Long12"
admin = conn("ZP\\Administrator", E["PW_ADMIN"])
admin.add(f"OU=p2,{IAM}", ["organizationalUnit"])
P2 = f"OU=p2,{IAM}"
add_user(admin, "svc-two", USERS)
admin.modify(cn("svc-two", USERS), {"unicodePwd": [(MODIFY_REPLACE, [pwd(LONG)])]})
admin.modify(cn("svc-two", USERS), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
TSID = sid(admin, cn("svc-two", USERS))
say("Delegation wie oben an OU=p2:", dsacl(P2, f"(OA;CI;CCDC;{USERCLS};;{TSID})"),
    dsacl(P2, f"(OA;CIIO;RPWPSDLCLORC;;{USERCLS};{TSID})"))
add_user(admin, "fremd2", P2)
t = conn("ZP\\svc-two", LONG)
op("[svc-two] own7 anlegen", t, lambda: add_user(t, "own7", P2))
for name in ("own7", "fremd2"):
    sd = own_sd(t, cn(name, P2))
    say(f"  {name}: Deskriptor lesbar={sd is not None}, Besitzer ist svc-two="
        f"{bool(sd) and str(sd.owner_sid) == TSID}, Besitzer-RID={str(sd.owner_sid).rsplit('-', 1)[1] if sd else None}")
op("[svc-two] unicodePwd replace an own7 vorher", t,
   lambda: t.modify(cn("own7", P2), {"unicodePwd": [(MODIFY_REPLACE, [pwd(LONG)])]}))
say("[svc-two] DACL am fremden fremd2 um Reset-Password erweitern:",
    add_ace(t, cn("fremd2", P2), f"(OA;;CR;{RESET};;{TSID})"))
say("[svc-two] DACL am selbst angelegten own7 um Reset-Password erweitern:",
    add_ace(t, cn("own7", P2), f"(OA;;CR;{RESET};;{TSID})"))
t = conn("ZP\\svc-two", LONG)
op("[svc-two] danach unicodePwd replace an own7", t,
   lambda: t.modify(cn("own7", P2), {"unicodePwd": [(MODIFY_REPLACE, [pwd(LONG)])]}))
t.modify(cn("own7", P2), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
say("  Anmeldung own7:", smb_login("own7", LONG))

head("F3 enge Delegation: nur benannte Attribute schreiben")
add_user(admin, "svc-narrow", USERS)
admin.modify(cn("svc-narrow", USERS), {"unicodePwd": [(MODIFY_REPLACE, [pwd(LONG)])]})
admin.modify(cn("svc-narrow", USERS), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
NSID = sid(admin, cn("svc-narrow", USERS))
ids = []
for a in ("userAccountControl", "mail", "displayName", "employeeID", "adminDescription", "name", "cn"):
    ent = entries(admin, f"CN=Schema,CN=Configuration,{BASEDN}", f"(lDAPDisplayName={a})", ["schemaIDGUID"])
    ids.append(str(uuid.UUID(bytes_le=ent[0]["raw_attributes"]["schemaIDGUID"][0])))
sddl = f"(OA;CI;CCDC;{USERCLS};;{NSID})" + f"(OA;CIIO;SDLCRPLORC;;{USERCLS};{NSID})" + "".join(
    f"(OA;CIIO;WP;{g};{USERCLS};{NSID})" for g in ids)
say("ACE (CC/DC user; lesen, loeschen; WP nur userAccountControl, mail, displayName, employeeID, "
    "adminDescription, name, cn):", dsacl(PEOPLE, sddl))
n = conn("ZP\\svc-narrow", LONG)
op("anlegen", n, lambda: add_user(n, "nar", extra={"employeeID": "N1", "adminDescription": "m"}))
op("aendern mail", n, lambda: n.modify(cn("nar"), {"mail": [(MODIFY_REPLACE, ["nar@zp.test"])]}))
op("userAccountControl 512", n, lambda: n.modify(cn("nar"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]}))
op("umbenennen", n, lambda: n.modify_dn(cn("nar"), "CN=nar2"))
op("loeschen", n, lambda: n.delete(cn("nar2")))
for attr_, val in (("servicePrincipalName", "HTTP/n.evil.test"),
                   ("altSecurityIdentities", "X509:<I>CN=e<S>CN=e"),
                   ("msDS-KeyCredentialLink", f"B:8:00020000:{cn('admin1')}")):
    op(f"admin1 {attr_} schreiben", n, lambda: n.modify(cn("admin1"), {attr_: [(MODIFY_REPLACE, [val])]}))
base = uac(admin, cn("admin1"))
op("admin1 userAccountControl DONT_REQ_PREAUTH", n,
   lambda: n.modify(cn("admin1"), {"userAccountControl": [(MODIFY_REPLACE, [str(base | 0x400000)])]}))
admin.modify(cn("admin1"), {"userAccountControl": [(MODIFY_REPLACE, [str(base)])]})
op("Anlage MIT unicodePwd", n, lambda: add_user(n, "narpw", extra={"unicodePwd": pwd(LONG)}))
n.modify(cn("narpw"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
say("  Anmeldung narpw:", smb_login("narpw", LONG))
op("Anlage MIT servicePrincipalName", n,
   lambda: add_user(n, "narspn", extra={"servicePrincipalName": "HTTP/x.zp.test"}))
op("Anlage MIT primaryGroupID=512", n, lambda: add_user(n, "narpg", extra={"primaryGroupID": "512"}))
op("Anlage eines computer-Objekts in OU=people", n, lambda: n.add(
    cn("narpc"), ["computer"], {"sAMAccountName": "narpc$", "userAccountControl": "4096"}))

head("F4 explizites Verbot der Kennwortrechte und Anlage mit unicodePwd")
CHANGE = "ab721a53-1e2f-11d0-9819-00aa0040529b"
say("Deny Reset/Change Password fuer svc an Benutzern unter OU=people:",
    dsacl(PEOPLE, f"(OD;CIIO;CR;{RESET};{USERCLS};{SVC_SID})(OD;CIIO;CR;{CHANGE};{USERCLS};{SVC_SID})"))
s = conn("ZP\\svc-iam", E["PW_SVC"])
op("[svc] Anlage MIT unicodePwd trotz Verbot", s, lambda: add_user(s, "deny1", extra={"unicodePwd": pwd(LONG)}))
s.modify(cn("deny1"), {"userAccountControl": [(MODIFY_REPLACE, ["512"])]})
say("  Anmeldung deny1:", smb_login("deny1", LONG))

# -------- rohes LDAP, damit keine Client-Bibliothek Seiten zusammenfuehrt


def ber(tag, body):
    n = len(body)
    ln = bytes([n]) if n < 128 else bytes([0x80 | len(n.to_bytes((n.bit_length() + 7) // 8, "big"))]) + n.to_bytes(
        (n.bit_length() + 7) // 8, "big")
    return bytes([tag]) + ln + body


def bint(v, tag=2):
    return ber(tag, v.to_bytes(v.bit_length() // 8 + 1, "big"))


def ostr(v, tag=4):
    return ber(tag, v if isinstance(v, bytes) else v.encode())


def parse(b, i=0):
    tag = b[i]
    n = b[i + 1]
    i += 2
    if n & 0x80:
        k = n & 0x7F
        n = int.from_bytes(b[i:i + k], "big")
        i += k
    return tag, b[i:i + n], i + n


class Raw:
    def __init__(self, user, pw):
        ctx = ssl.create_default_context(cafile="/srv/tls/ca.pem")
        self.s = ctx.wrap_socket(socket.create_connection((HOST, 636), 30), server_hostname=HOST)
        self.buf, self.id = b"", 0
        self.send(ber(0x60, bint(3) + ostr(user) + ostr(pw, 0x80)))
        self.recv()

    def send(self, op_, controls=b""):
        self.id += 1
        self.s.sendall(ber(0x30, bint(self.id) + op_ + controls))

    def recv(self):
        while True:
            if len(self.buf) >= 2:
                n = self.buf[1]
                h = 2
                if n & 0x80:
                    h = 2 + (n & 0x7F)
                    n = int.from_bytes(self.buf[2:h], "big")
                if len(self.buf) >= h + n:
                    msg, self.buf = self.buf[:h + n], self.buf[h + n:]
                    _, body, _ = parse(msg)
                    _, _, i = parse(body)
                    tag, op_, i = parse(body, i)
                    return tag, op_, body[i:]
            self.buf += self.s.recv(65536)

    def count(self, base, page=None):
        total, cookie, pages = 0, b"", []
        while True:
            req = ber(0x63, ostr(base) + ber(0x0A, b"\x02") + ber(0x0A, b"\x00") + bint(0) + bint(0)
                      + ber(0x01, b"\x00") + ber(0x87, b"sAMAccountName") + ber(0x30, ostr("sAMAccountName")))
            ctr = b""
            if page:
                val = ber(0x30, bint(page) + ostr(cookie))
                ctr = ber(0xA0, ber(0x30, ostr("1.2.840.113556.1.4.319") + ostr(val)))
            self.send(req, ctr)
            got, cookie = 0, b""
            while True:
                tag, body, rest = self.recv()
                if tag == 0x64:
                    got += 1
                elif tag == 0x65:
                    code = parse(body)[1][0]
                    if rest:
                        _, ctrls, _ = parse(rest)
                        _, one_, _ = parse(ctrls)
                        _, _, i = parse(one_)
                        t, v, i2 = parse(one_, i)
                        if t == 0x01:
                            t, v, i2 = parse(one_, i2)
                        _, seq, _ = parse(v)
                        _, _, j = parse(seq)
                        cookie = parse(seq, j)[1]
                    break
            total += got
            pages.append(got)
            if code != 0 or not cookie:
                return f"Ergebniscode={code}, Eintraege={total}, Seiten={len(pages)}, erste Seiten={pages[:3]}"


head("F5 Seitengrenze, rohes LDAP (OU=bulk mit 1600 Benutzern + OU)")
r = Raw("ZP\\svc-iam", E["PW_SVC"])
say("ohne Paged Results:", r.count(f"OU=bulk,{IAM}"))
say("Paged Results Seite 200:", r.count(f"OU=bulk,{IAM}", 200))
say("Paged Results Seite 2000:", r.count(f"OU=bulk,{IAM}", 2000))

head("F6 Selbsttest bei fehlendem Leserecht (OU=people noch mit deny LC aus D6)")


def effective(tag):
    c = conn("ZP\\svc-iam", E["PW_SVC"])
    for dn in (PEOPLE, SALES):
        ent = entries(c, dn, "(objectClass=*)", ["objectClass", "allowedChildClassesEffective"], BASE)
        ra = ent[0]["raw_attributes"] if ent else {}
        say(f"  [{tag}] Basissuche {dn.split(',')[0]}: {rc(c)}, Treffer={len(ent)}, objectClass lesbar="
            f"{'objectClass' in ra}, allowedChildClassesEffective="
            f"{[v.decode() for v in ra.get('allowedChildClassesEffective', [])]}")
    sub = entries(c, PEOPLE, "(objectClass=user)")
    say(f"  [{tag}] Bestand unter OU=people: {rc(c)}, Treffer={len(sub)}")


effective("deny LC an OU=people")

head("F7 Leserecht auf geloeschte Objekte als Unterscheidungsmittel")
DEL = f"CN=Deleted Objects,{BASEDN}"
admin = conn("ZP\\Administrator", E["PW_ADMIN"])
domsid = security.dom_sid(SVC_SID.rsplit("-", 1)[0])
ADMSID = sid(admin, cn("Administrator", USERS))


def write_sd(sddl, flags):
    new = security.descriptor.from_sddl(sddl, domsid)

    def run():
        m = ldb.Message()
        m.dn = ldb.Dn(admin.l, DEL)
        m["nTSecurityDescriptor"] = ldb.MessageElement(ndr_pack(new), ldb.FLAG_MOD_REPLACE, "nTSecurityDescriptor")
        admin.l.modify(m, controls=["show_deleted:1", f"sd_flags:1:{flags}"])

    admin._do(run)
    return rc(admin)


say("Administrator uebernimmt Besitz an CN=Deleted Objects:", write_sd(f"O:{ADMSID}", 1))
ent = entries(admin, DEL, "(objectClass=*)", ["nTSecurityDescriptor"], BASE,
              controls=["show_deleted:1", "sd_flags:1:7"])
if ent and "nTSecurityDescriptor" in ent[0]["raw_attributes"]:
    sd = ndr_unpack(security.descriptor, ent[0]["raw_attributes"]["nTSecurityDescriptor"][0])
    sddl = sd.as_sddl(domsid)
    j = sddl.find("(", sddl.index("D:"))
    say("Leserecht auf CN=Deleted Objects an svc geben:",
        write_sd(sddl[:j] + f"(A;CI;LCRPLORC;;;{SVC_SID})" + sddl[j:], 7))
    c = conn("ZP\\svc-iam", E["PW_SVC"])
    find(c, "svc: geloeschtes h5 mit Show-Deleted", BASEDN, le(G["h5"]), controls=["show_deleted:1"],
         attrs=("isDeleted", "lastKnownParent"))
    find(c, "svc: <GUID=h5> mit Show-Deleted", f"<GUID={G['h5']}>", "(objectClass=*)", scope=BASE,
         controls=["show_deleted:1"], attrs=("isDeleted",))
else:
    say("Deskriptor von CN=Deleted Objects fuer Administrator nicht lesbar:", rc(admin), "(nicht gemessen)")
