"""Messprobe SCIM: Neuanlage, alte id, externalId, Gruppen, Rechte. Nur Wegwerf-Instanzen."""
import base64, json, os, sys, time, urllib.error, urllib.parse, urllib.request

U = "urn:ietf:params:scim:schemas:core:2.0:User"
G = "urn:ietf:params:scim:schemas:core:2.0:Group"
P = "urn:ietf:params:scim:api:messages:2.0:PatchOp"


class C:
    def __init__(self, base, auth):
        self.base, self.auth = base, auth

    def req(self, method, path, body=None, headers=None):
        h = {"Authorization": self.auth, "Accept": "application/scim+json"}
        h.update(headers or {})
        data = None
        if body is not None:
            data = json.dumps(body).encode()
            h["Content-Type"] = "application/scim+json"
        r = urllib.request.Request(self.base + path, data=data, method=method, headers=h)
        try:
            with urllib.request.urlopen(r, timeout=20) as resp:
                return resp.status, parse(resp.read()), dict(resp.headers)
        except urllib.error.HTTPError as e:
            return e.code, parse(e.read()), dict(e.headers)
        except Exception as e:
            return None, {"exception": repr(e)}, {}


def parse(raw):
    if not raw.strip():
        return None
    try:
        return json.loads(raw)
    except ValueError:
        return raw.decode(errors="replace")[:200]


TAG = sys.argv[1]
BASE = sys.argv[2]


def out(case, text):
    print(f"[{TAG}] {case} | {text}", flush=True)


def err(b):
    if isinstance(b, dict):
        return f"scimType={b.get('scimType')} detail={str(b.get('detail'))[:110]!r}" if ("detail" in b or "scimType" in b) else ""
    return str(b)[:100] if b else ""


def filt(c, res, f):
    s, b, _ = c.req("GET", f"/{res}?filter=" + urllib.parse.quote(f, safe=""))
    if isinstance(b, dict) and "totalResults" in b:
        rs = b.get("Resources") or []
        return s, b["totalResults"], [r.get("id") for r in rs], rs
    return s, None, [], [err(b)]


def user(name, ext=None, **kw):
    d = {"schemas": [U], "userName": name, "active": True}
    if ext is not None:
        d["externalId"] = ext
    d.update(kw)
    return d


def mk_user(c, name, ext=None, **kw):
    s, b, h = c.req("POST", "/Users", user(name, ext, **kw))
    return s, (b.get("id") if isinstance(b, dict) else None), b, h


def mk_group(c, name, members=(), ext=None):
    d = {"schemas": [G], "displayName": name}
    if members:
        d["members"] = [{"value": m} for m in members]
    if ext:
        d["externalId"] = ext
    s, b, _ = c.req("POST", "/Groups", d)
    return s, (b.get("id") if isinstance(b, dict) else None), b


def members(c, gid):
    s, b, _ = c.req("GET", f"/Groups/{gid}")
    if s != 200:
        return f"status={s}"
    return [m.get("value") for m in (b.get("members") or [])]


def names(ids, known):
    if not isinstance(ids, list):
        return ids
    return sorted(known.get(i, i) for i in ids)


def wait(c):
    for _ in range(120):
        s, b, _ = c.req("GET", "/ServiceProviderConfig")
        if s == 200:
            return b
        time.sleep(1)
    raise SystemExit("not ready")


def common(c):
    spc = wait(c)
    out("S0", "SPC " + " ".join(f"{k}={spc.get(k, {}).get('supported')}" for k in ("patch", "filter", "etag", "bulk")))

    # R1 Loeschen und Neuanlegen
    s1, id1, b1, h1 = mk_user(c, "recreate1", "ext-r1")
    out("R1", f"POST userName=recreate1 externalId=ext-r1 -> {s1} id1={id1}")
    s, _, b, _ = mk_user(c, "recreate1", "ext-other")
    out("R1-gegenprobe", f"POST gleicher userName OHNE vorheriges Loeschen -> {s} {err(b)}")
    s, _, b, _ = mk_user(c, "RECREATE1", "ext-other2")
    out("R1-gegenprobe", f"POST userName in anderer Schreibweise OHNE Loeschen -> {s} {err(b)}")
    if s == 201:
        c.req("DELETE", f"/Users/{b['id']}")
    etag1 = h1.get("ETag") or h1.get("Etag") or h1.get("etag")
    s, b, _ = c.req("DELETE", f"/Users/{id1}")
    out("R1", f"DELETE id1 -> {s} {err(b)}")
    s2, id2, b2, h2 = mk_user(c, "recreate1", "ext-r1")
    out("R1", f"POST erneut gleicher userName+externalId -> {s2} id2={id2} id2!=id1: {id2 != id1}")
    seen = {id1, id2}
    cur, n, dup = id2, 0, 0
    for _ in range(50):
        c.req("DELETE", f"/Users/{cur}")
        s, cur, _, _ = mk_user(c, "recreate1", "ext-r1")
        n += s == 201
        dup += cur in seen
        seen.add(cur)
    out("R1", f"50 weitere Zyklen DELETE/POST: angelegt={n} wiederverwendete ids={dup}")
    id2 = cur

    # R2 alte id
    s, b, _ = c.req("GET", f"/Users/{id1}")
    out("R2", f"GET alte id -> {s} {err(b)}")
    s, b, _ = c.req("GET", f"/Users/{id2}")
    out("R2-gegenprobe", f"GET neue id -> {s} userName={b.get('userName') if isinstance(b, dict) else b}")
    for label, args in (("PUT", ("PUT", f"/Users/{id1}", user("recreate1", "ext-r1", displayName="via-put-old"))),
                        ("PATCH", ("PATCH", f"/Users/{id1}", {"schemas": [P], "Operations": [{"op": "replace", "path": "active", "value": False}]})),
                        ("DELETE", ("DELETE", f"/Users/{id1}"))):
        s, b, _ = c.req(*args)
        out("R2", f"{label} alte id -> {s} {err(b)}")
    s, tot, ids, _ = filt(c, "Users", f'id eq "{id1}"')
    out("R2", f"filter id eq alte id -> {s} totalResults={tot}")
    s, tot, ids, _ = filt(c, "Users", f'id eq "{id2}"')
    out("R2-gegenprobe", f"filter id eq neue id -> {s} totalResults={tot}")
    s, b, _ = c.req("GET", f"/Users/{id2}")
    out("R2", f"neue Ressource nach Zugriffen auf alte id: active={b.get('active')} displayName={b.get('displayName')}")
    s, b, _ = c.req("PUT", "/Users/ffffffffffffffffffffffff", user("put-upsert", "ext-up"))
    out("R2", f"PUT auf nie vergebene id -> {s} {err(b)}")
    s, tot, _, _ = filt(c, "Users", 'userName eq "put-upsert"')
    out("R2", f"danach filter userName eq put-upsert -> totalResults={tot}")
    s, b, _ = c.req("PUT", f"/Users/{id2}", user("recreate1", "ext-r1", displayName="via-put-new"))
    out("R2-gegenprobe", f"PUT neue id -> {s}")
    out("R2", f"ETag erste Anlage={etag1!r} ETag zweite Anlage={(h2.get('ETag') or h2.get('Etag') or h2.get('etag'))!r}")

    # R3 vom Client vorgegebene id
    for label, wanted in (("id des geloeschten", id1), ("frei gewaehlte id", "chosen-0001")):
        s, b, _ = c.req("POST", "/Users", dict(user(f"cid-{label[:3]}", None), id=wanted))
        got = b.get("id") if isinstance(b, dict) else None
        out("R3", f"POST mit {label} im Body -> {s} id uebernommen={got == wanted} {err(b) if s != 201 else ''}")
        if got:
            c.req("DELETE", f"/Users/{got}")

    # E externalId
    sa, a, _, _ = mk_user(c, "ext-a", "SAME")
    sb, bb, b, _ = mk_user(c, "ext-b", "SAME")
    out("E1", f"zwei Benutzer gleiche externalId: {sa}, {sb} {err(b) if sb != 201 else ''}")
    s, tot, ids, _ = filt(c, "Users", 'externalId eq "SAME"')
    out("E1", f"filter externalId eq SAME -> {s} totalResults={tot}")
    s, tot, ids, _ = filt(c, "Users", 'externalId eq "same"')
    out("E1-gegenprobe", f"filter externalId eq same (Kleinschreibung) -> {s} totalResults={tot}")
    c.req("DELETE", f"/Users/{a}")
    if bb:
        c.req("DELETE", f"/Users/{bb}")
    s, tot, _, _ = filt(c, "Users", 'externalId eq "SAME"')
    out("E2", f"nach DELETE beider: filter externalId eq SAME -> totalResults={tot}")
    s, n1, _, _ = mk_user(c, "ext-renamed", "SAME")
    s, tot, ids, rs = filt(c, "Users", 'externalId eq "SAME"')
    out("E2", f"neues Konto mit alter externalId und anderem userName: totalResults={tot} trifft neue id={ids == [n1]} alte id={a in ids}")
    s, b, _ = c.req("PATCH", f"/Users/{n1}", {"schemas": [P], "Operations": [{"op": "replace", "path": "externalId", "value": "CHANGED"}]})
    s2_, tot, _, _ = filt(c, "Users", 'externalId eq "CHANGED"')
    out("E3", f"PATCH externalId -> {s}; filter CHANGED totalResults={tot}")
    s, b, _ = c.req("PUT", f"/Users/{n1}", user("ext-renamed", None))
    s_, g_, _ = c.req("GET", f"/Users/{n1}")
    out("E3", f"PUT ohne externalId -> {s}; danach externalId={g_.get('externalId')!r}")
    s, n2, _, _ = mk_user(c, "ext-none", None)
    s_, g_, _ = c.req("GET", f"/Users/{n2}")
    out("E4", f"Anlage ohne externalId -> {s}; Attribut vorhanden={'externalId' in g_}")

    # M Gruppen
    known = {}
    _, ua, _, _ = mk_user(c, "mem-a", "m-a")
    _, ub, _, _ = mk_user(c, "mem-b", "m-b")
    known.update({ua: "A_alt", ub: "B"})
    sg, gid, gb = mk_group(c, "grp-x", [ua, ub], "g-x")
    out("M1", f"Gruppe mit A,B -> {sg}; members={names(members(c, gid), known)}")
    s_, g_, _ = c.req("GET", f"/Users/{ua}")
    out("M1", f"Benutzer A: Attribut groups={[x.get('value') == gid for x in g_.get('groups', [])]}")
    s, b, _ = c.req("DELETE", f"/Users/{ua}")
    out("M2", f"DELETE Benutzer A -> {s}; members sofort={names(members(c, gid), known)}")
    time.sleep(5)
    out("M2", f"members nach 5 s={names(members(c, gid), known)} (B bleibt = Gegenprobe)")
    s, tot, ids, _ = filt(c, "Groups", f'members.value eq "{ua}"')
    out("M2", f"filter Groups members.value eq alte id -> {s} totalResults={tot}")
    _, ua2, _, _ = mk_user(c, "mem-a", "m-a")
    known[ua2] = "A_neu"
    out("M3", f"A neu angelegt (neue id={ua2 != ua}); members={names(members(c, gid), known)}")
    s_, g_, _ = c.req("GET", f"/Users/{ua2}")
    out("M3", f"neues Konto: Attribut groups={g_.get('groups')}")
    if ua in members(c, gid):
        s, b, _ = c.req("PATCH", f"/Groups/{gid}", {"schemas": [P], "Operations": [{"op": "remove", "path": f'members[value eq "{ua}"]'}]})
        out("M4", f"PATCH remove der verwaisten id -> {s} {err(b) if s and s >= 400 else ''}; members={names(members(c, gid), known)}")
    else:
        s, b, _ = c.req("PATCH", f"/Groups/{gid}", {"schemas": [P], "Operations": [{"op": "remove", "path": f'members[value eq "{ua}"]'}]})
        out("M4", f"PATCH remove einer nicht (mehr) enthaltenen id -> {s} {err(b) if s and s >= 400 else ''}; members={names(members(c, gid), known)}")
    for label, val in (("geloeschter", ua), ("nie vergebener", "0000-never")):
        known.setdefault(val, "alt" if val == ua else "never")
        s, b, _ = c.req("PATCH", f"/Groups/{gid}", {"schemas": [P], "Operations": [{"op": "add", "path": "members", "value": [{"value": val}]}]})
        known[ua] = "A_alt"
        out("M5", f"PATCH add id eines {label} Benutzers -> {s} {err(b) if s and s >= 400 else ''}; members={names(members(c, gid), known)}")
    s, b, _ = c.req("PATCH", f"/Groups/{gid}", {"schemas": [P], "Operations": [{"op": "add", "path": "members", "value": [{"value": ua2}]}]})
    out("M5-gegenprobe", f"PATCH add vorhandener Benutzer -> {s}; members={names(members(c, gid), known)}")

    # G Gruppe geloescht und neu angelegt (durch Dritte)
    sg2, gid_b, b = mk_group(c, "grp-x", ext="g-x")
    out("G1", f"zweite Gruppe gleicher displayName+externalId, erste besteht -> {sg2} {err(b) if sg2 != 201 else ''}")
    if gid_b:
        c.req("DELETE", f"/Groups/{gid_b}")
    s, b, _ = c.req("DELETE", f"/Groups/{gid}")
    s_, g_, _ = c.req("GET", f"/Users/{ub}")
    out("G2", f"DELETE Gruppe -> {s}; Benutzer B danach groups={g_.get('groups')}")
    sg3, gid2, _ = mk_group(c, "grp-x", ext="g-x")
    s, b, _ = c.req("GET", f"/Groups/{gid}")
    out("G2", f"Gruppe neu: {sg3} neue id={gid2 != gid}; members={members(c, gid2)}; GET alte id -> {s}")
    s, b, _ = c.req("PATCH", f"/Groups/{gid}", {"schemas": [P], "Operations": [{"op": "add", "path": "members", "value": [{"value": ub}]}]})
    out("G2", f"PATCH add member an alte Gruppen-id -> {s} {err(b)}")


def jwt(role):
    from cryptography.hazmat.primitives import hashes, serialization
    from cryptography.hazmat.primitives.asymmetric import padding
    key = serialization.load_pem_private_key(open("/keys/private.pem", "rb").read(), None)
    enc = lambda raw: base64.urlsafe_b64encode(raw).rstrip(b"=")
    now = int(time.time())
    claims = {"iss": "test.i2scim.io", "aud": "aud.test.i2scim.io", "sub": f"svc-{role}", "upn": f"svc-{role}", "iat": now, "exp": now + 600,
              "scope": role, "groups": [role]}
    head = enc(json.dumps({"alg": "RS256", "typ": "JWT"}).encode()) + b"." + enc(json.dumps(claims).encode())
    return (head + b"." + enc(key.sign(head, padding.PKCS1v15(), hashes.SHA256()))).decode()


def rights(admin, role):
    """Je Rolle eine frische Instanz: i2scim veraendert gespeicherte Ressourcen beim eingeschraenkten Lesen."""
    c = C(admin.base, "Bearer " + jwt(role))
    forged = C(admin.base, "Bearer " + jwt(role)[:-8] + "AAAAAAAA")
    s, _, _ = forged.req("GET", "/Users")
    out("P0-gegenprobe", f"Token mit veraenderter Signatur GET /Users -> {s}")
    _, vis, _, _ = mk_user(admin, "vis-1", "ext-vis")
    _, hid, _, _ = mk_user(admin, "hid-1", "ext-hid")
    _, gone, _, _ = mk_user(admin, "vis-gone", "ext-gone")
    admin.req("DELETE", f"/Users/{gone}")
    _, gid, _ = mk_group(admin, "grp-rights", [vis, hid])
    known = {vis: "vis-1", hid: "hid-1"}

    def admin_view(step):
        for name, i in (("vis-1", vis), ("hid-1", hid)):
            _, tot, _, _ = filt(admin, "Users", f'userName eq "{name}"')
            _, tot2, _, _ = filt(admin, "Users", f'externalId eq "ext-{name[:3]}"')
            s, g, _ = admin.req("GET", f"/Users/{i}")
            out("P10-admin", f"{step}: {name}: filter userName totalResults={tot}, filter externalId totalResults={tot2}, GET id -> {s} externalId={g.get('externalId') if s == 200 else None}")

    admin_view("VOR dem Rollen-Zugriff")
    for label, i in (("sichtbar vis-1", vis), ("verborgen hid-1", hid), ("geloescht", gone)):
        s, b, _ = c.req("GET", f"/Users/{i}")
        keys = sorted(k for k in b if k not in ("schemas", "meta", "id")) if isinstance(b, dict) and s == 200 else err(b)
        out("P1", f"GET {label} -> {s} {keys}")
    for label, f in (("userName vis-1", 'userName eq "vis-1"'), ("userName hid-1", 'userName eq "hid-1"'),
                     ("externalId ext-vis", 'externalId eq "ext-vis"'), ("externalId ext-hid", 'externalId eq "ext-hid"')):
        s, tot, ids, rs = filt(c, "Users", f)
        out("P2", f"filter {label} -> {s} totalResults={tot} ressourcen={len(ids)}" + ("" if s == 200 else f" {rs}"))
    s, b, _ = c.req("GET", "/Users?startIndex=1&count=100")
    if isinstance(b, dict) and "totalResults" in b:
        rs = b.get("Resources") or []
        out("P3", f"Liste Users -> {s} totalResults={b['totalResults']} geliefert={len(rs)} userNames={sorted(r.get('userName', '?') for r in rs)}")
    else:
        out("P3", f"Liste Users -> {s} {err(b)}")
    out("P4", f"Gruppe members={names(members(c, gid), known)}")
    admin_view("NACH dem Rollen-Zugriff (nur Lesen)")

    if role == "narrow":
        s, _, b, _ = mk_user(c, "hid-1", "ext-hid")
        out("P5", f"POST userName eines verborgenen Kontos -> {s} {err(b)}")
        for label, args in (("PATCH active=false", ("PATCH", f"/Users/{hid}", {"schemas": [P], "Operations": [{"op": "replace", "path": "active", "value": False}]})),
                            ("PUT", ("PUT", f"/Users/{hid}", user("hid-1", "ext-hid", displayName="put-by-narrow")))):
            s, b, _ = c.req(*args)
            _, g, _ = admin.req("GET", f"/Users/{hid}")
            out("P5", f"{label} verborgenes Konto -> {s} {err(b)}; admin sieht active={g.get('active')} displayName={g.get('displayName')}")
        s, _, _ = admin.req("GET", f"/Users/{hid}")
        out("P5-vorher", f"admin GET verborgenes Konto vor DELETE -> {s}")
        s, b, _ = c.req("DELETE", f"/Users/{hid}")
        out("P5", f"DELETE verborgenes Konto -> {s} {err(b)}")
        s, b, _ = c.req("DELETE", f"/Users/{gone}")
        out("P5", f"DELETE geloeschtes Konto -> {s} {err(b)}")
        s, _, _ = admin.req("GET", f"/Users/{hid}")
        out("P5-nachher", f"admin GET verborgenes Konto nach DELETE durch narrow -> {s}")

    if role == "conn":
        s, b, _ = c.req("DELETE", f"/Groups/{gid}")
        out("P6", f"DELETE Group ohne delete-Recht auf /Groups -> {s} {err(b)}; besteht={admin.req('GET', f'/Groups/{gid}')[0]}")
        s, i, b, _ = mk_user(c, "conn-made", "cm")
        out("P6-gegenprobe", f"POST User -> {s}")
        s, b, _ = c.req("DELETE", f"/Users/{i}")
        out("P6-gegenprobe", f"DELETE User -> {s}")
        s, b, _ = c.req("PATCH", f"/Users/{vis}", {"schemas": [P], "Operations": [{"op": "add", "path": "roles", "value": [{"value": "admin"}]}]})
        out("P7", f"PATCH roles=admin an einem User (modify '*' auf /Users) -> {s} {err(b)}; roles={admin.req('GET', f'/Users/{vis}')[1].get('roles')}")
        s, b, _ = admin.req("DELETE", f"/Groups/{gid}")
        out("P6-gegenprobe", f"admin DELETE Group -> {s}")


if __name__ == "__main__":
    if TAG == "scim2":
        admin = C(BASE, "Bearer " + os.environ["TOKEN"])
    else:
        admin = C(BASE, "Basic " + base64.b64encode(("admin:" + os.environ["ROOT_PW"]).encode()).decode())
    wait(admin)
    if TAG.startswith("i2-"):
        rights(admin, TAG[3:])
    else:
        common(admin)
        bad = C(BASE, "Bearer invalid" if TAG == "scim2" else "Basic " + base64.b64encode(b"admin:wrong").decode())
        s, b, _ = bad.req("GET", "/Users")
        out("A0-gegenprobe", f"ungueltige Zugangsdaten GET /Users -> {s}")
