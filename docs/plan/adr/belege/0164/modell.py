"""Modell der Standwahl fuer ADR-0164. X ist die Identitaet von U; alle Befehle betreffen X.
R0(h) -> R1(b) | ueberspringen | anderer Befehl K; dann S: c := Ausdruck; dann Leser L ueber c und g."""
from itertools import product
from collections import Counter
OPEN=object()
EXPR=['ja','nein','kopie_s','result','rechnung_s','result_oder_s']
def S_value(e,s,r1):              # r1 None = nicht ausgewertet
    return {'ja':'ja','nein':'nein','kopie_s':s,'rechnung_s':s,
            'result':'ja' if (True if r1 is None else r1) else 'nein',
            'result_oder_s':'ja' if (r1 is True or s=='ja') else 'nein'}[e]
def evalS(e,skip,st):
    """Weg, erreicht?, Wert, gelesene Attribute"""
    reads={'h'}; r1=None
    if st['h']=='ja': r1=st['b']=='ja'; reads.add('b'); way='R1'
    else:
        way=skip
        if skip=='K': return way,False,None,reads
    if e in('kopie_s','rechnung_s','result_oder_s'): reads.add('s')
    return (way,r1),True,S_value(e,st['s'],r1),reads
def evalL(tree,skip,st):
    order,acts=tree; reads={'h'}
    if st['h']!='ja' and skip=='K': return 'K',reads
    for a,act in zip(order,acts):
        reads.add(a)
        if st[a] is OPEN: return OPEN,reads
        if st[a]=='ja': return act,reads
    return acts[2],reads
def run(cfg,design):
    e,skip,tree,ev,ub,p1,p2,u2=cfg
    now=dict(ev); W={a:{'V'} for a in ev}
    for a in ub: W[a]={'U'}
    event=dict(now)
    foreign={}                                   # Attribut -> Personen nach dem Ausloeser
    def change(who,a,v):
        now[a]=v; W[a]=W[a]|{who}; foreign.setdefault(a,set()).add(who)
    for a,v in p1: change('P',a,v)
    # Schritt S
    o=evalS(e,skip,event); n=evalS(e,skip,now)
    O=dict(event); extra=set(); info={}
    if n[1]:                                     # gelaufener Weg fuehrt zu S
        same=(o[0],o[2])==(n[0],n[2]); pick=o if same else n
        before=now['c']; now['c']=pick[2]; W['c']=W['c']|set().union(*(W[r] for r in pick[3]))
        changed=before!=now['c']
        ideal=o[2] if o[1] else event['c']
        oc=set().union(*(W[r] for r in o[3]))
        info=dict(weg=o[0]==n[0],erreicht=o[1],wert=o[2]==n[2],nand=changed,oand=o[1] and o[2]!=event['c'])
        if design=='weit':   O['c']=now['c'] if changed and o[1] and o[2]==n[2] else event['c']
        elif design=='eng':  O['c']=now['c'] if changed and o[1] and o[2]==n[2] and o[0]==n[0] else event['c']
        elif design=='fund':
            if o[1]:
                extra=oc
                found=o[2] in (now['c'],event['c']) or e!='rechnung_s'
                O['c']=o[2] if found else OPEN
        elif design=='wert':
            if o[1]: extra=oc; O['c']=o[2]
        if not o[1] and design in('fund','wert'): extra=oc
    else: return None
    trueO=dict(event); trueO['c']=ideal
    for a,v in p2: change('P',a,v)
    for a,v in u2: change('U',a,v)
    # Schritt L
    ao,ro=evalL(tree,skip,O); an,rn=evalL(tree,skip,now)
    co=set().union(*(W[r] for r in ro))|(extra if 'c' in ro else set()); cn=set().union(*(W[r] for r in rn))
    # Fremdherkunft von N; ueber c auch die Eingaenge von S
    src=set(rn)|(pick[3] if 'c' in rn else set())
    added='U' in set().union(set(),*(foreign.get(r,set()) for r in src))
    grant=lambda a:a in('A','B')
    if ao is OPEN:
        if added: res,by='FAILED','-'
        elif grant(an) and 'U' in cn: res,by='FAILED','-'
        else: res,by=an,'N'
    else:
        if ao==an: act,by,c=ao,'O',co
        elif added: act,by,c=ao,'O',co
        else: act,by,c=an,'N',cn
        if grant(act) and 'U' in c:
            if by=='N' and not(grant(ao) and 'U' in co): act,by=ao,'O'
            else: act,by='abgewiesen',by
        res=act
    E,_=evalL(tree,skip,trueO)
    # Ereignislauf ohne die Aenderungen von U vor dem Ausloeser
    ev0=dict(event)
    for a in ub: ev0[a]='nein' if ev0[a]=='ja' else 'ja'
    o0=evalS(e,skip,ev0); t0=dict(ev0)
    if o0[1]: t0['c']=o0[2]
    E0,_=evalL(tree,skip,t0)
    bad=[]
    if by=='O' and grant(res) and res!=E: bad.append('Recht ohne Ereignisgrundlage')
    if by=='O' and grant(res) and res==E and E0!=E and ub: bad.append('Recht aus eigener Angabe von U')
    if by=='O' and E=='END' and res!='END' and res!='FAILED': bad.append('Entzug still ausgeblieben')
    info.update(res=res,by=by,E=E,an=an,added=added)
    return bad,info
attrs='hbscg'
def cfgs():
    trees=[(o,a) for o in(('c','g'),('g','c')) for a in(('A','B','-'),('A','-','END'),('END','A','-'),('-','B','A'),('-','A','END'))]
    vals=['ja','nein']
    for e,skip,tree in product(EXPR,['S','K'],trees):
        for evv in product(vals,repeat=5):
            ev=dict(zip(attrs,evv)); fl=lambda a:'nein' if ev[a]=='ja' else 'ja'
            for ub in((),('b',),('s',),('h',)):
                for p1 in((),('h',),('b',),('s',),('c',),('h','c'),('h','s')):
                    for p2 in((),('h',),('g',)):
                        for u2 in((),('g',)):
                            yield e,skip,tree,ev,ub,tuple((a,fl(a)) for a in p1),\
                              tuple((a,ev[a] if a in p1 else fl(a)) for a in p2),tuple((a,fl(a)) for a in u2)
if __name__=='__main__':
    for d in('weit','eng','fund','wert'):
        c=Counter(); ex={}; n=0; keys=Counter(); failed=Counter()
        for cfg in cfgs():
            r=run(cfg,d)
            if r is None: continue
            n+=1; bad,i=r
            c['FAILED']+=i['res']=='FAILED'
            if i['res']=='FAILED': failed[cfg[0]]+=1
            for b in bad:
                c[b]+=1; ex.setdefault(b,(cfg,i)); keys[(i['weg'],i['wert'],i['nand'],i['oand'],b)]+=1
        print('==',d,n,dict(c),dict(failed))
        for k,v in sorted(keys.items(),key=str): print('  ',k,v)
        for b,x in ex.items(): print('   Bsp',b,x)
