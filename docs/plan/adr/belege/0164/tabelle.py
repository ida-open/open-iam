import sys; sys.path.insert(0,sys.argv[1])
from modell import *
from collections import defaultdict
designs=('weit','eng','fund','wert')
T=defaultdict(lambda:[0]+[0]*8); tot=Counter()
for cfg in cfgs():
    rs=[run(cfg,d) for d in designs]
    if rs[0] is None: continue
    i=rs[2][1]; e,skip,tree,ev,ub,p1,p2,u2=cfg
    weg='gleich' if i['weg'] else('anderer' if i['erreicht'] else 'O erreicht S nicht')
    # Lesung von b allein auf O, allein auf N, auf beiden, auf keiner
    n_h=dict(p1).get('h',ev['h'])
    les={(1,1):'beide',(1,0):'nur O',(0,1):'nur N',(0,0):'keine'}[(ev['h']=='ja',n_h=='ja')]
    leser=i['E'] if i['E'] in('END','-') else('Rolle' if i['E'] in 'AB' else i['E'])
    leser={'END':'entzieht','-':'nichts','Rolle':'vergibt','K':'anderer Befehl'}[leser]
    k=(weg,'gleich' if i['wert'] else 'anderer','ja' if i['nand'] else 'nein','ja' if i['oand'] else 'nein',les,leser)
    t=T[k]; t[0]+=1
    for x,(bad,j) in enumerate(rs):
        t[1+2*x]+=bool(bad); t[2+2*x]+=j['res']=='FAILED'; tot[designs[x],'Fehler']+=bool(bad); tot[designs[x],'Halt']+=j['res']=='FAILED'
    tot['n']+=1
print('| Weg | Wert O/N | N ändert | O ändert | Lesung von `b` | O am Ende | Läufe | weit | eng | Fundstelle | Halt | Wert |\n|---|---|---|---|---|---|---|---|---|---|---|---|')
for k,t in sorted(T.items()): print('| '+' | '.join(k)+f' | {t[0]} | {t[1]} | {t[3]} | {t[5]} | {t[6]} | {t[7]} |')
print(dict(tot),file=sys.stderr)
