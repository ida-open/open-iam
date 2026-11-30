#!/usr/bin/env python3
"""Probe: Was bleibt von einem Verweis, wenn das einzige Mitglied geloescht wird? Gibt keine Kennwoerter aus."""
import os
import time

from ldap3 import BASE, MODIFY_ADD, MODIFY_REPLACE, Connection, Server

E = os.environ
SRV = Server(E["SRV"], port=389, get_info=None, connect_timeout=5)
SFX = "dc=zp,dc=test"
IAM = f"ou=iam,{SFX}"
PEOPLE = f"ou=people,{IAM}"
SALES = f"ou=sales,{PEOPLE}"
OUT = f"ou=outside,{SFX}"
PRIV = f"ou=privgroups,{SFX}"
SYS = f"ou=system,{SFX}"
SVC = f"cn=svc,{SYS}"
PH = f"cn=placeholder,{SYS}"
SUPER = f"cn=superadmins,{PRIV}"
UNIQ = f"cn=uniq,{PRIV}"
TWO = f"cn=two,{PRIV}"
POSIX = f"cn=wheel,{PRIV}"
MDB = "olcDatabase={1}mdb,cn=config"
ALICE = f"uid=alice,{PEOPLE}"
BOB = f"uid=bob,{PEOPLE}"


def conn(user=None, pw=None):
    c = Connection(SRV, user=user, password=pw, raise_exceptions=False, check_names=False,
                   auto_referrals=False, receive_timeout=30)
    c.bind()
    return c


def rc(c):
    return f"{c.result['result']} {c.result['description']}"


def say(*a):
    print(*a, flush=True)


def head(t):
    say(f"\n=== {t} ===")


def op(label, c, fn):
    fn()
    say(f"{label}: {rc(c)}")


def attr(c, dn, name):
    c.search(dn, "(objectClass=*)", search_scope=BASE, attributes=[name])
    ent = [r for r in (c.response or []) if r.get("type") == "searchResEntry"]
    return ent[0]["attributes"].get(name) if ent else None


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
for dn in (SYS, IAM, PEOPLE, SALES, OUT, PRIV):
    root.add(dn, ["organizationalUnit"], {"ou": dn.split(",")[0][3:]})
root.add(SVC, ["person"], {"cn": "svc", "sn": "x", "userPassword": E["PW_SVC"]})
root.add(PH, ["person"], {"cn": "placeholder", "sn": "x"})
root.add(f"uid=ext,{OUT}", ["inetOrgPerson"], {"uid": "ext", "cn": "ext", "sn": "ext"})

S = f'by dn.exact="{SVC}"'
RULES = [f'to * by group.exact="{SUPER}" manage by * break',
         "to attrs=userPassword by anonymous auth by * none",
         f'to dn.subtree="{PEOPLE}" attrs=children {S} write by * break',
         f'to dn.subtree="{PEOPLE}" attrs=entry,objectClass,uid,cn,sn,employeeNumber {S} write by * break',
         "to * by * none"]
cfg.modify(MDB, {"olcAccess": [(MODIFY_REPLACE, [f"{{{i}}}{r}" for i, r in enumerate(RULES)])]})
say("ACL gesetzt (Dienstkonto schreibt allein unter ou=people):", rc(cfg))


def person(dn, name, pw):
    return {"uid": name, "cn": name, "sn": name, "employeeNumber": "E1", "userPassword": pw}


def reset():
    for dn in (ALICE, BOB, f"uid=alice2,{PEOPLE}", f"uid=alice,{SALES}", SUPER, UNIQ, TWO, POSIX):
        root.delete(dn)
    root.add(ALICE, ["inetOrgPerson"], person(ALICE, "alice", E["PW_USER"]))
    root.add(BOB, ["inetOrgPerson"], person(BOB, "bob", E["PW_USER"]))
    root.add(SUPER, ["groupOfNames"], {"cn": "superadmins", "member": [ALICE]})
    root.add(UNIQ, ["groupOfUniqueNames"], {"cn": "uniq", "uniqueMember": [ALICE]})
    root.add(TWO, ["groupOfNames"], {"cn": "two", "member": [ALICE, BOB]})
    root.add(POSIX, ["posixGroup"], {"cn": "wheel", "gidNumber": "10", "memberUid": ["alice"]})


def refs(tag):
    say(f"[{tag}]   superadmins.member (einziges): {attr(root, SUPER, 'member')}")
    say(f"[{tag}]   uniq.uniqueMember (einziges):  {attr(root, UNIQ, 'uniqueMember')}")
    say(f"[{tag}]   two.member (eines von zwei):   {attr(root, TWO, 'member')}")
    say(f"[{tag}]   wheel.memberUid (Name, kein DN): {attr(root, POSIX, 'memberUid')}")


def delete_recreate(tag, pause=1.5):
    reset()
    s = conn(SVC, E["PW_SVC"])
    op(f"[{tag}] svc loescht alice", s, lambda: s.delete(ALICE))
    time.sleep(pause)
    op(f"[{tag}] svc legt uid=alice mit eigenem Kennwort neu an (Pause {pause}s)", s,
       lambda: s.add(ALICE, ["inetOrgPerson"], person(ALICE, "alice", E["PW_NEW"])))
    time.sleep(1.5)
    refs(tag)
    m = conn(ALICE, E["PW_NEW"])
    say(f"[{tag}]   Bind neues alice: {rc(m)}")
    op(f"[{tag}]   neues alice schreibt ausserhalb seines Bereichs", m,
       lambda: m.modify(f"uid=ext,{OUT}", {"description": [(MODIFY_REPLACE, [tag])]}))


def refint(extra, attrs=("member", "uniqueMember")):
    a = {"olcOverlay": "refint", "olcRefintAttribute": list(attrs)}
    a.update(extra)
    cfg.add("olcOverlay=refint," + MDB, ["olcOverlayConfig", "olcRefintConfig"], a)
    say("refint aktiviert:", rc(cfg), cfg.result.get("message", ""))


def refint_off():
    cfg.delete("olcOverlay={0}refint," + MDB)
    say("refint entfernt:", rc(cfg))


head("R1 Gegenprobe: refint ohne Platzhalter")
refint({})
delete_recreate("ohne")
refint_off()

head("R2 refint mit olcRefintNothing=<Platzhalter>: Loeschen und Neuanlegen")
refint({"olcRefintNothing": PH})
delete_recreate("nothing")

head("R3 wie R2, Neuanlage ohne Pause nach dem Loeschen")
for i in range(5):
    delete_recreate(f"sofort-{i}", pause=0)

head("R4 wie R2: Umbenennen und Verschieben des einzigen Mitglieds")
reset()
s = conn(SVC, E["PW_SVC"])
op("[umbenennen] uid=alice -> uid=alice2", s, lambda: s.modify_dn(ALICE, "uid=alice2"))
time.sleep(1.5)
refs("umbenennen")
op("[verschieben] uid=alice2 -> ou=sales", s,
   lambda: s.modify_dn(f"uid=alice2,{PEOPLE}", "uid=alice", new_superior=SALES))
time.sleep(1.5)
refs("verschieben")

head("R5 Kann das Dienstkonto den Platzhalter-DN selbst besetzen?")
s = conn(SVC, E["PW_SVC"])
op("[platzhalter] svc legt Eintrag am Platzhalter-DN an", s,
   lambda: s.add(PH, ["person"], {"cn": "placeholder", "sn": "x", "userPassword": E["PW_NEW"]}))
op("[platzhalter] svc loescht den Platzhalter-Eintrag", s, lambda: s.delete(PH))
op("[platzhalter] svc benennt eigenen Eintrag auf den Platzhalter-DN um", s,
   lambda: s.modify_dn(BOB, "cn=placeholder", new_superior=SYS))

head("R6 Platzhalter-DN ohne Eintrag")
root.delete(PH)
delete_recreate("ohne-eintrag")
refint_off()
