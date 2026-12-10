import sys, re, xml.etree.ElementTree as ET
rows=[]; tot={'LINE':[0,0],'BRANCH':[0,0]}
for path in open(sys.argv[1]).read().split():
    root=ET.parse(sys.argv[2]+'/'+path, parser=ET.XMLParser()).getroot()
    mod=path.split('/build/')[0].lstrip('./')
    c={e.get('type'):(int(e.get('missed')),int(e.get('covered'))) for e in root.findall('counter')}
    r=[mod]
    for t in ('LINE','BRANCH'):
        m,cv=c.get(t,(0,0)); tot[t][0]+=m; tot[t][1]+=cv
        r.append((cv/(m+cv)*100 if m+cv else None, m+cv))
    rows.append(r)
rows.sort(key=lambda r: (r[1][0] if r[1][0] is not None else 999))
print(f"{'Modul':58} {'Zeilen%':>8} {'Zeilen':>7} {'Zweige%':>8} {'Zweige':>7}")
for mod,(lp,ln),(bp,bn) in rows:
    f=lambda p: '-' if p is None else f"{p:.1f}"
    print(f"{mod:58} {f(lp):>8} {ln:>7} {f(bp):>8} {bn:>7}")
for t,(m,cv) in tot.items(): print(f"GESAMT {t}: {cv/(m+cv)*100:.1f} % von {m+cv}")
