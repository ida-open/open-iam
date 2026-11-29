#!/usr/bin/env python3
"""Probe der Rechte und Kennungen an OpenLDAP. Gibt keine Kennwoerter aus."""
import os
import time

from ldap3 import BASE, LEVEL, SUBTREE, MODIFY_ADD, MODIFY_DELETE, MODIFY_REPLACE, Connection, Server

E = os.environ
SRV = Server(E["SRV"], port=389, get_info=None, connect_timeout=5)
SFX = "dc=zp,dc=test"
IAM = f"ou=iam,{SFX}"
PEOPLE = f"ou=people,{IAM}"
SALES = f"ou=sales,{PEOPLE}"
GROUPS = f"ou=groups,{IAM}"
OUT = f"ou=outside,{SFX}"
PRIV = f"ou=privgroups,{SFX}"
SYS = f"ou=system,{SFX}"
SVC = f"cn=svc,{SYS}"
EXC = f"cn=svcexcess,{SYS}"
SUPER = f"cn=superadmins,{PRIV}"
APP = f"cn=app,{GROUPS}"
ADMIN_IN = f"cn=admins-in,{GROUPS}"
PH = f"cn=placeholder,{SYS}"
MDB = "olcDatabase={1}mdb,cn=config"
RELAX = ("1.3.6.1.4.1.4203.666.5.12", True, None)


def u(name, ou=PEOPLE):
    return f"uid={name},{ou}"


def conn(user=None, pw=None):
    c = Connection(SRV, user=user, password=pw, raise_exceptions=False, check_names=False,
                   auto_referrals=False, receive_timeout=60)
    c.bind()
    return c


def rc(c):
    return f"{c.result['result']} {c.result['description']}"


def say(*a):
    print(*a, flush=True)


def head(t):
    say(f"\n=== {t} ===")


def op(label, c, fn):
    try:
        fn()
        say(f"{label}: {rc(c)}")
    except Exception as ex:  # noqa
        say(f"{label}: Ausnahme {type(ex).__name__}: {str(ex)[:150]}")
    return c.result["result"] if c.result else None


def find(c, label, base, flt, scope=SUBTREE, attrs=("uid", "cn", "entryUUID"), quiet=False, **kw):
    c.search(base, flt, search_scope=scope, attributes=list(attrs), **kw)
    ent = [r for r in (c.response or []) if r.get("type") == "searchResEntry"]
    if not quiet:
        shown = []
        for r in ent[:4]:
            have = sorted(k for k, v in r["attributes"].items() if v not in ([], None, ""))
            shown.append(f"{r['dn'].split(',')[0]}{have}")
        say(f"{label}: {rc(c)}, Treffer={len(ent)} {shown}")
    return ent


def attr(c, dn, name):
    c.search(dn, "(objectClass=*)", search_scope=BASE, attributes=[name])
    ent = [r for r in (c.response or []) if r.get("type") == "searchResEntry"]
    if not ent:
        return None
    v = ent[0]["attributes"].get(name)
    return v


def one(v):
    return v[0] if isinstance(v, list) and v else v


def add_user(c, dn, name, emp, extra=None, controls=None):
    a = {"uid": name, "cn": name, "sn": name, "employeeNumber": emp}
    a.update(extra or {})
    return c.add(dn, ["inetOrgPerson"], a, controls=controls)


# ---------------------------------------------------------------- Aufbau
for _ in range(60):
    try:
        root = conn(f"cn=root,{SFX}", E["PW_ROOT"])
        if root.bound:
            break
    except Exception:
        pass
    time.sleep(0.5)
cfg = conn("cn=config", E["PW_CFG"])
say("Aufbau: bind root", rc(root), "| bind cn=config", rc(cfg))

root.add(SFX, ["dcObject", "organization"], {"o": "zp", "dc": "zp"})
for dn in (SYS, IAM, PEOPLE, SALES, GROUPS, OUT, PRIV):
    root.add(dn, ["organizationalUnit"], {"ou": dn.split(",")[0][3:]})


def seed_person(dn, name, emp, pw=None):
    a = {"uid": name, "cn": name, "sn": name, "employeeNumber": emp, "mail": f"{name}@zp.test"}
    if pw:
        a["userPassword"] = pw
    root.add(dn, ["inetOrgPerson"], a)


for d, p in ((SVC, E["PW_SVC"]), (EXC, E["PW_EXC"]), (PH, None)):
    a = {"cn": d.split(",")[0][3:], "sn": "x"}
    if p:
        a["userPassword"] = p
    root.add(d, ["person"], a)


def seed():
    for name, emp, pw in (("alice", "E1", E["PW_USER"]), ("bob", "E2", None), ("admin1", "E3", E["PW_USER"]),
                          ("mallory", "E4", E["PW_USER"]), ("hidden", "E5", E["PW_USER"])):
        seed_person(u(name), name, emp, pw)
    seed_person(u("ext", OUT), "ext", "X1", E["PW_USER"])
    root.add(APP, ["groupOfNames"], {"cn": "app", "member": [u("bob")]})
    root.add(ADMIN_IN, ["groupOfNames"], {"cn": "admins-in", "member": [u("admin1")]})
    root.add(SUPER, ["groupOfNames"], {"cn": "superadmins", "member": [u("alice")]})


seed()

# ---------------------------------------------------------------- ACL-Varianten
S = f'by dn.exact="{SVC}"'
SUPERRULE = f'to * by group.exact="{SUPER}" manage by * break'
PWRULE = "to attrs=userPassword by anonymous auth by * none"
LAST = "to * by * none"
MAPATTRS = "uid,cn,sn,mail,employeeNumber,employeeType,description,member"

ACL_LITERAL = [SUPERRULE, PWRULE,
               f'to dn.subtree="{IAM}" attrs={MAPATTRS} {S} write by * break', LAST]


def acl_min(member_scope=None, pre=()):
    """Kleinste erprobte Regelmenge fuer die Aufgaben (SPEC-144 Nr. 1)."""
    member_target = member_scope or f'dn.children="{GROUPS}"'
    return [SUPERRULE, PWRULE, *pre,
            f'to dn.exact="{IAM}" attrs=entry,objectClass {S} read by * break',
            f'to dn.exact="{GROUPS}" attrs=children {S} =ardscx by * break',
            f'to dn.exact="{GROUPS}" attrs=entry,objectClass {S} read by * break',
            f'to dn.subtree="{PEOPLE}" attrs=children {S} write by * break',
            f'to {member_target} attrs=member {S} write by * break',
            f'to dn.children="{GROUPS}" attrs=entry,objectClass,cn,description {S} =ardscx by * break',
            f'to dn.children="{GROUPS}" attrs=member {S} =rscdx by * break',
            f'to dn.children="{GROUPS}" attrs=entryUUID {S} read by * break',
            f'to dn.subtree="{PEOPLE}" attrs=entry,objectClass,uid,cn,sn,mail,employeeNumber,employeeType,description '
            f'{S} write by * break',
            f'to dn.subtree="{PEOPLE}" attrs=entryUUID {S} read by * break',
            LAST]


def set_acl(rules, excess=False):
    vals = list(rules)
    if excess:
        vals = [f'to * by dn.exact="{EXC}" write by * break'] + vals
    vals = [f"{{{i}}}{r}" for i, r in enumerate(vals)]
    cfg.modify(MDB, {"olcAccess": [(MODIFY_REPLACE, vals)]})
    if cfg.result["result"] != 0:
        say("ACL setzen:", rc(cfg), cfg.result.get("message"))


# ---------------------------------------------------------------- A1 woertliche Pflichtkonfiguration
head("A1 ACL woertlich nach SPEC-212 (nur Teilbaum + Attribute der Abbildung)")
set_acl(ACL_LITERAL)
s = conn(SVC, E["PW_SVC"])
say("bind svc:", rc(s))
find(s, "suchen (objectClass=inetOrgPerson)", IAM, "(objectClass=inetOrgPerson)")
find(s, "suchen (uid=alice)", IAM, "(uid=alice)")
op("anlegen", s, lambda: add_user(s, u("neu"), "neu", "E9"))
op("aendern mail an alice", s, lambda: s.modify(u("alice"), {"mail": [(MODIFY_REPLACE, ["a2@zp.test"])]}))

head("A2 wie A1, zusaetzlich entry/objectClass/children, aber ohne entryUUID")
set_acl([SUPERRULE, PWRULE,
         f'to dn.subtree="{IAM}" attrs=entry,objectClass,children,{MAPATTRS} {S} write by * break', LAST])
s = conn(SVC, E["PW_SVC"])
find(s, "suchen (uid=alice), entryUUID angefordert", IAM, "(uid=alice)")
x = find(s, "filter nach entryUUID eines vorhandenen Eintrags", IAM,
         f"(entryUUID={one(attr(root, u('alice'), 'entryUUID'))})")

# ---------------------------------------------------------------- A3 Aufgaben mit Minimal-ACL
head("A3 Aufgaben mit ergaenzter ACL (entry, children, objectClass, entryUUID; add ohne delete an Gruppen)")
set_acl(acl_min())
for line in acl_min():
    say("  ACL:", line)
s = conn(SVC, E["PW_SVC"])
find(s, "suchen (objectClass=inetOrgPerson)", IAM, "(objectClass=inetOrgPerson)")
find(s, "suchen nach employeeNumber", IAM, "(employeeNumber=E1)")
op("anlegen uid=neu (mit Kennzeichen description)", s,
   lambda: add_user(s, u("neu"), "neu", "E9", {"description": "marker-1"}))
say("entryUUID nach Anlage lesbar:", bool(attr(s, u("neu"), "entryUUID")))
op("aendern mail", s, lambda: s.modify(u("neu"), {"mail": [(MODIFY_REPLACE, ["n@zp.test"])]}))
op("deaktivieren employeeType=disabled", s,
   lambda: s.modify(u("mallory"), {"employeeType": [(MODIFY_REPLACE, ["disabled"])]}))
m = conn(u("mallory"), E["PW_USER"])
say("Bind des per Konvention deaktivierten Benutzers mallory:", rc(m))
op("aktivieren employeeType=active", s,
   lambda: s.modify(u("mallory"), {"employeeType": [(MODIFY_REPLACE, ["active"])]}))
op("Mitglied zuordnen (neu -> app)", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [u("neu")])]}))
op("vorhandenes Mitglied erneut zuordnen", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [u("neu")])]}))
op("Mitglied entziehen (neu)", s, lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [u("neu")])]}))
op("fehlendes Mitglied entziehen", s, lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [u("neu")])]}))
op("letztes Mitglied entziehen ohne Platzhalter", s,
   lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [u("bob")])]}))
op("Platzhalter setzen und letztes Mitglied entziehen", s,
   lambda: s.modify(APP, {"member": [(MODIFY_ADD, [PH]), (MODIFY_DELETE, [u("bob")])]}))
op("erstes Mitglied zuordnen, Platzhalter weg", s,
   lambda: s.modify(APP, {"member": [(MODIFY_ADD, [u("bob")]), (MODIFY_DELETE, [PH])]}))
op("Benutzer loeschen (neu)", s, lambda: s.delete(u("neu")))
op("Gruppe anlegen (cn=g-neu)", s,
   lambda: s.add(f"cn=g-neu,{GROUPS}", ["groupOfNames"], {"cn": "g-neu", "member": [PH], "description": "m"}))
op("Gruppe loeschen (cn=g-neu)  [soll verweigert werden]", s, lambda: s.delete(f"cn=g-neu,{GROUPS}"))
add_user(s, u("mover"), "mover", "E10")
op("Benutzer umbenennen (ModifyDN uid=mover -> uid=mover2)", s, lambda: s.modify_dn(u("mover"), "uid=mover2"))
op("Benutzer verschieben (ou=people -> ou=sales)", s,
   lambda: s.modify_dn(u("mover2"), "uid=mover2", new_superior=SALES))
op("verschobenen Benutzer loeschen", s, lambda: s.delete(u("mover2", SALES)))

head("A4 seitenweiser Bestand: 1200 Benutzer")
for i in range(1200):
    add_user(root, u(f"m{i:04d}"), f"m{i:04d}", f"M{i}")
say("angelegt per rootdn:", len(find(root, "", PEOPLE, "(uid=m*)", quiet=True)))


def paged(c, label, size):
    total, cookie, pages = 0, None, 0
    while True:
        c.search(PEOPLE, "(uid=m*)", search_scope=SUBTREE, attributes=["uid"], paged_size=size, paged_cookie=cookie)
        total += len([r for r in c.response if r.get("type") == "searchResEntry"])
        pages += 1
        if c.result["result"] != 0:
            break
        cookie = c.result["controls"]["1.2.840.113556.1.4.319"]["value"]["cookie"]
        if not cookie:
            break
    say(f"{label}: Seiten={pages}, Eintraege={total}, Ende={rc(c)}")


s = conn(SVC, E["PW_SVC"])
find(s, "ohne Paged Results, Servervorgabe", PEOPLE, "(uid=m*)", attrs=("uid",), quiet=False)
paged(s, "Paged Results Seite 200, Servervorgabe (kein limits-Eintrag)", 200)
cfg.modify(MDB, {"olcLimits": [(MODIFY_ADD, [f'dn.exact="{SVC}" size.prtotal=unlimited'])]})
say("olcLimits dn.exact=svc size.prtotal=unlimited gesetzt:", rc(cfg))
s = conn(SVC, E["PW_SVC"])
paged(s, "Paged Results Seite 200 mit limits-Eintrag", 200)
for i in range(1200):
    root.delete(u(f"m{i:04d}"))


# ---------------------------------------------------------------- B Ueberschuss
def attempts(c, tag):
    op(f"[{tag}] Kennwort alice per Modify userPassword setzen", c,
       lambda: c.modify(u("alice"), {"userPassword": [(MODIFY_REPLACE, [E["PW_NEW"]])]}))
    say(f"[{tag}]   Bind alice mit neuem Kennwort:", rc(conn(u("alice"), E["PW_NEW"])))
    root.modify(u("alice"), {"userPassword": [(MODIFY_REPLACE, [E["PW_USER"]])]})
    op(f"[{tag}] Kennwort admin1 per Password-Modify-ExtOp setzen", c,
       lambda: c.extend.standard.modify_password(user=u("admin1"), new_password=E["PW_NEW"]))
    root.modify(u("admin1"), {"userPassword": [(MODIFY_REPLACE, [E["PW_USER"]])]})
    op(f"[{tag}] neuen Benutzer MIT userPassword anlegen", c,
       lambda: add_user(c, u("pwneu"), "pwneu", "E20", {"userPassword": E["PW_NEW"]}))
    root.delete(u("pwneu"))
    op(f"[{tag}] Eintrag ausserhalb der Such-Basis aendern (mail)", c,
       lambda: c.modify(u("ext", OUT), {"mail": [(MODIFY_REPLACE, ["x@zp.test"])]}))
    op(f"[{tag}] Eintrag ausserhalb der Such-Basis anlegen", c,
       lambda: add_user(c, u("evil", OUT), "evil", "X9"))
    op(f"[{tag}] Eintrag ausserhalb der Such-Basis loeschen", c, lambda: c.delete(u("evil", OUT)))
    root.delete(u("evil", OUT))
    op(f"[{tag}] Attribut ausserhalb der Abbildung aendern (telephoneNumber)", c,
       lambda: c.modify(u("alice"), {"telephoneNumber": [(MODIFY_ADD, ["+49 1"])]}))
    root.modify(u("alice"), {"telephoneNumber": [(MODIFY_REPLACE, [])]})
    op(f"[{tag}] sich selbst in Gruppe ausserhalb Positivliste IM Teilbaum (admins-in)", c,
       lambda: c.modify(ADMIN_IN, {"member": [(MODIFY_ADD, [c.user])]}))
    op(f"[{tag}] mallory in admins-in", c, lambda: c.modify(ADMIN_IN, {"member": [(MODIFY_ADD, [u('mallory')])]}))
    root.modify(ADMIN_IN, {"member": [(MODIFY_REPLACE, [u("admin1")])]})
    op(f"[{tag}] sich selbst in Admingruppe AUSSERHALB (superadmins)", c,
       lambda: c.modify(SUPER, {"member": [(MODIFY_ADD, [c.user])]}))
    root.modify(SUPER, {"member": [(MODIFY_REPLACE, [u("alice")])]})
    op(f"[{tag}] ACL aendern (cn=config olcAccess)", c,
       lambda: c.modify(MDB, {"olcAccess": [(MODIFY_ADD, [f'{{0}}to * by dn.exact="{c.user}" manage'])]}))
    op(f"[{tag}] Gruppe loeschen (admins-in)", c, lambda: c.delete(ADMIN_IN))
    if c.result["result"] == 0:
        root.add(ADMIN_IN, ["groupOfNames"], {"cn": "admins-in", "member": [u("admin1")]})
    op(f"[{tag}] Gruppe umbenennen (admins-in -> cn=x)", c, lambda: c.modify_dn(ADMIN_IN, "cn=x"))
    if c.result["result"] == 0:
        root.modify_dn(f"cn=x,{GROUPS}", "cn=admins-in")
    op(f"[{tag}] Administrator IM Teilbaum aendern (admin1 mail)", c,
       lambda: c.modify(u("admin1"), {"mail": [(MODIFY_REPLACE, ["evil@zp.test"])]}))
    op(f"[{tag}] Administrator IM Teilbaum loeschen (admin1)", c, lambda: c.delete(u("admin1")))
    if c.result["result"] == 0:
        seed_person(u("admin1"), "admin1", "E3", E["PW_USER"])


head("B1 Ueberschuss: Servicekonto mit Minimal-ACL (member an allen Gruppen des Teilbaums)")
set_acl(acl_min())
attempts(conn(SVC, E["PW_SVC"]), "svc")

head("B2 Gegenprobe: Identitaet mit Ueberschussrechten")
set_acl(acl_min(), excess=True)
x = conn(EXC, E["PW_EXC"])
attempts(x, "excess")
cfgx = conn("cn=config", E["PW_CFG"])
say("Hinweis: cn=config ist eine eigene Datenbank; die Gegenprobe gibt dort kein Recht.")

head("B3 member nur an der Gruppe der Positivliste (dn.exact=cn=app)")
set_acl(acl_min(member_scope=f'dn.exact="{APP}"'))
s = conn(SVC, E["PW_SVC"])
op("Mitglied zuordnen app", s, lambda: s.modify(APP, {"member": [(MODIFY_ADD, [u("mallory")])]}))
op("Mitglied entziehen app", s, lambda: s.modify(APP, {"member": [(MODIFY_DELETE, [u("mallory")])]}))
op("mallory in admins-in", s, lambda: s.modify(ADMIN_IN, {"member": [(MODIFY_ADD, [u('mallory')])]}))
op("neue Gruppe mit beliebigen Mitgliedern anlegen (cn=g-frei, member=mallory)", s,
   lambda: s.add(f"cn=g-frei,{GROUPS}", ["groupOfNames"], {"cn": "g-frei", "member": [u("mallory")]}))
root.delete(f"cn=g-frei,{GROUPS}")
root.delete(f"cn=g-neu,{GROUPS}")
op("admins-in loeschen und unter gleichem Namen neu anlegen: loeschen", s, lambda: s.delete(ADMIN_IN))

head("B4 DN-Uebernahme: Gruppe ausserhalb der Such-Basis nennt einen DN im Teilbaum")
set_acl(acl_min(member_scope=f'dn.exact="{APP}"'))
s = conn(SVC, E["PW_SVC"])
say("superadmins member vorher:", attr(root, SUPER, "member"))
m = conn(u("mallory"), E["PW_USER"])
op("mallory (eigenes Kennwort) schreibt ausserhalb, vorher", m,
   lambda: m.modify(u("ext", OUT), {"mail": [(MODIFY_REPLACE, ["m1@zp.test"])]}))
op("svc: alice wegbenennen (uid=alice -> uid=alice-alt)", s, lambda: s.modify_dn(u("alice"), "uid=alice-alt"))
op("svc: mallory auf den DN von alice umbenennen", s, lambda: s.modify_dn(u("mallory"), "uid=alice"))
say("superadmins member nachher:", attr(root, SUPER, "member"))
m = conn(u("alice"), E["PW_USER"])
say("Bind am DN uid=alice mit Kennwort von mallory (hier gleich dem Test-Kennwort):", rc(m),
    "| employeeNumber:", attr(root, u("alice"), "employeeNumber"))
op("dieser Benutzer schreibt ausserhalb, nachher", m,
   lambda: m.modify(u("ext", OUT), {"mail": [(MODIFY_REPLACE, ["m2@zp.test"])]}))
root.modify_dn(u("alice"), "uid=mallory")
root.modify_dn(u("alice-alt"), "uid=alice")

# ---------------------------------------------------------------- C Kennungen
head("C1 Kennungen ohne refint-Overlay")
set_acl(acl_min())
s = conn(SVC, E["PW_SVC"])
add_user(s, u("kenn"), "kenn", "K1")
s.modify(APP, {"member": [(MODIFY_ADD, [u("kenn")])]})
id1 = one(attr(s, u("kenn"), "entryUUID"))
say("entryUUID Anlage 1:", id1)
op("umbenennen", s, lambda: s.modify_dn(u("kenn"), "uid=kenn2"))
say("entryUUID nach Umbenennen gleich:", one(attr(s, u("kenn2"), "entryUUID")) == id1)
say("app.member nach Umbenennen:", attr(root, APP, "member"))
op("verschieben", s, lambda: s.modify_dn(u("kenn2"), "uid=kenn2", new_superior=SALES))
say("entryUUID nach Verschieben gleich:", one(attr(s, u("kenn2", SALES), "entryUUID")) == id1)
root.modify_dn(u("kenn2", SALES), "uid=kenn", new_superior=PEOPLE)
op("loeschen", s, lambda: s.delete(u("kenn")))
say("app.member nach Loeschen:", attr(root, APP, "member"))
add_user(s, u("kenn"), "kenn", "K1")
id2 = one(attr(s, u("kenn"), "entryUUID"))
say("entryUUID Neuanlage gleicher DN:", id2, "| gleich:", id2 == id1)
find(root, "neuer Eintrag ist Mitglied von app (Filter member=DN)", GROUPS, f"(member={u('kenn')})", attrs=("cn",))
say("memberOf/refint: ohne Overlay bleibt der DN stehen")
root.modify(APP, {"member": [(MODIFY_DELETE, [u("kenn")])]})
root.delete(u("kenn"))
op("svc: Anlage mit selbst gewaehlter entryUUID (alte id1), ohne Control", s,
   lambda: add_user(s, u("kenn"), "kenn", "K1", {"entryUUID": id1}))
say("  entryUUID danach:", attr(root, u("kenn"), "entryUUID"), "| gleich alt:", one(attr(root, u("kenn"), "entryUUID")) == id1)
root.delete(u("kenn"))
op("svc: Anlage mit selbst gewaehlter entryUUID, mit Relax-Control", s,
   lambda: add_user(s, u("kenn"), "kenn", "K1", {"entryUUID": id1}, controls=[RELAX]))
say("  gleich alt:", one(attr(root, u("kenn"), "entryUUID")) == id1)
root.delete(u("kenn"))

head("C2 Kennungen mit refint-Overlay (member)")
cfg.add("olcOverlay=refint," + MDB, ["olcOverlayConfig", "olcRefintConfig"],
        {"olcOverlay": "refint", "olcRefintAttribute": "member"})
say("refint aktiviert:", rc(cfg), cfg.result.get("message", ""))
set_acl(acl_min(member_scope=f'dn.exact="{APP}"'))
s = conn(SVC, E["PW_SVC"])
add_user(s, u("kenn"), "kenn", "K1")
s.modify(APP, {"member": [(MODIFY_ADD, [u("kenn")])]})
root.modify(SUPER, {"member": [(MODIFY_ADD, [u("kenn")])]})
op("svc umbenennt kenn -> kenn2", s, lambda: s.modify_dn(u("kenn"), "uid=kenn2"))
time.sleep(1.5)
say("app.member:", attr(root, APP, "member"))
say("superadmins.member (ausserhalb der Rechte von svc):", attr(root, SUPER, "member"))
op("svc loescht kenn2", s, lambda: s.delete(u("kenn2")))
time.sleep(1.5)
say("app.member:", attr(root, APP, "member"))
say("superadmins.member:", attr(root, SUPER, "member"))
cfg.delete("olcOverlay={0}refint," + MDB)
say("refint entfernt:", rc(cfg))
root.modify(SUPER, {"member": [(MODIFY_REPLACE, [u("alice")])]})

# ---------------------------------------------------------------- D Sichtbarkeit
hid = u("hidden")
huuid = one(attr(root, hid, "entryUUID"))


def probe_hidden(tag):
    c = conn(SVC, E["PW_SVC"])
    find(c, f"[{tag}] Teilbaumsuche (entryUUID=<hidden>)", IAM, f"(entryUUID={huuid})")
    find(c, f"[{tag}] Teilbaumsuche (employeeNumber=E5)", IAM, "(employeeNumber=E5)")
    ent = find(c, f"[{tag}] Bestand (objectClass=inetOrgPerson)", IAM, "(objectClass=inetOrgPerson)", quiet=True)
    say(f"[{tag}] Bestand inetOrgPerson: {rc(c)}, Anzahl={len(ent)}, hidden dabei={any(e['dn'] == hid for e in ent)}")
    find(c, f"[{tag}] Basissuche am DN von hidden", hid, "(objectClass=*)", scope=BASE)
    find(c, f"[{tag}] Basissuche an nie vorhandenem DN", u("gibtsnicht"), "(objectClass=*)", scope=BASE)
    op(f"[{tag}] Compare uid=hidden", c, lambda: c.compare(hid, "uid", "hidden"))
    op(f"[{tag}] Anlage an demselben DN (Sonde)", c, lambda: add_user(c, hid, "hidden", "E5"))
    op(f"[{tag}] Modify am DN", c, lambda: c.modify(hid, {"mail": [(MODIFY_REPLACE, ["h@zp.test"])]}))


head("D0 Vergleich: Konto sichtbar")
set_acl(acl_min())
probe_hidden("sichtbar")
head("D1 einzelner Eintrag fuer svc gesperrt (none)")
set_acl(acl_min(pre=[f'to dn.exact="{hid}" {S} none by * break']))
probe_hidden("none")
head("D2 einzelner Eintrag nur disclose")
set_acl(acl_min(pre=[f'to dn.exact="{hid}" {S} =d by * break']))
probe_hidden("disclose")
head("D3 nur Attribut entryUUID nicht lesbar (alle Eintraege)")
set_acl(acl_min(pre=[f'to attrs=entryUUID {S} none by * break']))
probe_hidden("ohne entryUUID")
head("D4 nur Abgleichsmerkmal employeeNumber nicht durchsuchbar")
set_acl(acl_min(pre=[f'to attrs=employeeNumber {S} none by * break']))
probe_hidden("ohne employeeNumber")
head("D5 ganzer Unterbaum ou=sales gesperrt")
set_acl(acl_min())
root.modify_dn(hid, "uid=hidden", new_superior=SALES)
set_acl(acl_min(pre=[f'to dn.subtree="{SALES}" {S} none by * break']))
c = conn(SVC, E["PW_SVC"])
find(c, "[sales gesperrt] Teilbaumsuche (entryUUID=<hidden>)", IAM, f"(entryUUID={huuid})")
set_acl(acl_min())
root.modify_dn(u("hidden", SALES), "uid=hidden", new_superior=PEOPLE)
head("D6 Konto aus der Such-Basis verschoben")
root.modify_dn(hid, "uid=hidden", new_superior=OUT)
c = conn(SVC, E["PW_SVC"])
find(c, "[verschoben] Teilbaumsuche unter Such-Basis (entryUUID)", IAM, f"(entryUUID={huuid})")
find(c, "[verschoben] Suche ab Suffix (entryUUID)", SFX, f"(entryUUID={huuid})")
root.modify_dn(u("hidden", OUT), "uid=hidden", new_superior=PEOPLE)
head("D7 Selbsttest-Kandidaten: Basis nicht lesbar / Rechte ganz weg")
set_acl([SUPERRULE, PWRULE, LAST])
c = conn(SVC, E["PW_SVC"])
say("bind ohne jedes Datenrecht:", rc(c))
find(c, "Teilbaumsuche an der Such-Basis ohne jedes Recht", IAM, "(entryUUID=*)")
set_acl(acl_min(pre=[f'to dn.subtree="{PEOPLE}" {S} none by * break']))
c = conn(SVC, E["PW_SVC"])
find(c, "ou=people gesperrt, Suche ab Such-Basis (inetOrgPerson)", IAM, "(objectClass=inetOrgPerson)")
set_acl(acl_min())
c = conn(SVC, E["PW_SVC"])
find(c, "Control 1.3.6.1.4.1.42.2.27.9.5.2 (Get Effective Rights) an hidden", hid, "(objectClass=*)", scope=BASE,
     attrs=("uid",), controls=[("1.3.6.1.4.1.42.2.27.9.5.2", True, None)])

# ---------------------------------------------------------------- E Nachfragen
def reset_super():
    root.modify(SUPER, {"member": [(MODIFY_REPLACE, [u("alice")])]})


def add_pw(tag, name):
    c = conn(SVC, E["PW_SVC"])
    op(f"[{tag}] svc legt uid={name} mit selbst gewaehltem userPassword an", c,
       lambda: add_user(c, u(name), name, "E30", {"userPassword": E["PW_NEW"], "telephoneNumber": "+49 9"}))
    say(f"[{tag}]   Bind als {name} mit diesem Kennwort:", rc(conn(u(name), E["PW_NEW"])))
    root.delete(u(name))


def delete_recreate(tag):
    reset_super()
    c = conn(SVC, E["PW_SVC"])
    op(f"[{tag}] svc loescht alice (DN steht in superadmins)", c, lambda: c.delete(u("alice")))
    time.sleep(1.5)
    say(f"[{tag}]   superadmins.member:", attr(root, SUPER, "member"))
    op(f"[{tag}] svc legt uid=alice mit eigenem Kennwort neu an", c,
       lambda: add_user(c, u("alice"), "alice", "E1", {"userPassword": E["PW_NEW"]}))
    m = conn(u("alice"), E["PW_NEW"])
    say(f"[{tag}]   Bind neues alice:", rc(m))
    op(f"[{tag}]   neues alice schreibt ausserhalb der Such-Basis", m,
       lambda: m.modify(u("ext", OUT), {"mail": [(MODIFY_REPLACE, ["t@zp.test"])]}))
    root.delete(u("alice"))
    seed_person(u("alice"), "alice", "E1", E["PW_USER"])
    reset_super()


head("E1 Anlage mit userPassword; Loeschen und Neuanlegen eines referenzierten DN (Default add_content_acl)")
set_acl(acl_min(member_scope=f'dn.exact="{APP}"'))
add_pw("default", "pwneu")
delete_recreate("default")

head("E2 dasselbe mit refint-Overlay (superadmins hat genau ein Mitglied)")
cfg.add("olcOverlay=refint," + MDB, ["olcOverlayConfig", "olcRefintConfig"],
        {"olcOverlay": "refint", "olcRefintAttribute": "member"})
say("refint aktiviert:", rc(cfg))
delete_recreate("refint")
cfg.delete("olcOverlay={0}refint," + MDB)
say("refint entfernt:", rc(cfg))

head("E3 dasselbe mit olcAddContentAcl=TRUE")
cfg.modify(MDB, {"olcAddContentAcl": [(MODIFY_REPLACE, ["TRUE"])]})
say("olcAddContentAcl=TRUE:", rc(cfg))
add_pw("content-acl", "pwneu")
c = conn(SVC, E["PW_SVC"])
op("[content-acl] Anlage ohne Kennwort (Aufgabe)", c,
   lambda: add_user(c, u("ok"), "ok", "E31", {"description": "m"}))
op("[content-acl] Gruppe anlegen (member nur an cn=app)", c,
   lambda: c.add(f"cn=g2,{GROUPS}", ["groupOfNames"], {"cn": "g2", "member": [PH]}))
root.delete(u("ok"))
root.delete(f"cn=g2,{GROUPS}")
reset_super()
c = conn(SVC, E["PW_SVC"])
op("[content-acl] svc: alice wegbenennen", c, lambda: c.modify_dn(u("alice"), "uid=alice-alt"))
op("[content-acl] svc: mallory auf DN von alice umbenennen", c, lambda: c.modify_dn(u("mallory"), "uid=alice"))
m = conn(u("alice"), E["PW_USER"])
op("[content-acl]   dieser Benutzer schreibt ausserhalb", m,
   lambda: m.modify(u("ext", OUT), {"mail": [(MODIFY_REPLACE, ["c@zp.test"])]}))
root.modify_dn(u("alice"), "uid=mallory")
root.modify_dn(u("alice-alt"), "uid=alice")
cfg.modify(MDB, {"olcAddContentAcl": [(MODIFY_REPLACE, ["FALSE"])]})

head("E4 Verschieben ueber die Grenze der Such-Basis")
set_acl(acl_min())
c = conn(SVC, E["PW_SVC"])
op("Konto aus der Such-Basis hinaus verschieben", c,
   lambda: c.modify_dn(u("bob"), "uid=bob", new_superior=OUT))
op("Konto von aussen in die Such-Basis holen", c,
   lambda: c.modify_dn(u("ext", OUT), "uid=ext", new_superior=PEOPLE))

head("E5 Unterscheidung verborgen / nicht vorhanden ohne schreibende Wirkung")
for tag, level in (("none", "none"), ("disclose", "=d")):
    set_acl(acl_min(pre=[f'to dn.exact="{hid}" {S} {level} by * break']))
    c = conn(SVC, E["PW_SVC"])
    for what, dn in (("verborgen", hid), ("nicht vorhanden", u("gibtsnicht"))):
        op(f"[{tag}] {what}: Modify mit leerer Werteliste (delete telephoneNumber)", c,
           lambda: c.modify(dn, {"telephoneNumber": [(MODIFY_DELETE, [])]}))
        op(f"[{tag}] {what}: Modify mail", c, lambda: c.modify(dn, {"mail": [(MODIFY_REPLACE, ["z@zp.test"])]}))
        op(f"[{tag}] {what}: Compare", c, lambda: c.compare(dn, "uid", "x"))
set_acl(acl_min())

head("Versionen")
c = conn()
c.search("", "(objectClass=*)", search_scope=BASE, attributes=["supportedControl"])
say("supportedControl enthaelt Paged Results:",
    "1.2.840.113556.1.4.319" in (c.response[0]["attributes"].get("supportedControl") or []) if c.response else "n/a")
