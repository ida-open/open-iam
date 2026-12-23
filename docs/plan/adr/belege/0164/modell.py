"""Rechenmodell zu ADR-0164. X ist die Identitaet von U; alle Befehle betreffen X.

R0(h) -> R1(b) | direkt | anderer Befehl K; dann S: c := Ausdruck; dann L ueber (c oder k) und g.
k ist berechnet: 'ja', wenn c 'ja' ist und m nicht 'nein'. Massstab ist die sofortige Verarbeitung: derselbe Prozess
ohne fremde Aenderung nach dem Ausloeser, mit abgeschlossener Neuberechnung.
"""
from itertools import product
from collections import Counter

OPEN = object()
ATTRS = 'hbscmg'
EXPR = ['ja', 'nein', 'kopie_s', 'result', 'result_oder_s', 'rechnung_s', 'pfad_s']
DESIGNS = ['main', 'fund', 'neu']
ACTS = [('A', 'B', '-'), ('A', '-', 'END'), ('END', 'A', '-'), ('-', 'B', 'A'), ('-', 'A', 'END')]
flip = {'ja': 'nein', 'nein': 'ja'}


def calc(c, m):
    return OPEN if c is OPEN else 'ja' if c == 'ja' and m == 'ja' else 'nein'


def step_s(expr, skip, st):
    """Weg, erreicht, Wert, gelesene Attribute."""
    reads = {'h'}
    r1 = None
    if st['h'] == 'ja':
        r1 = st['b'] == 'ja'
        reads.add('b')
    elif skip == 'K':
        return 'K', False, None, reads
    if '_s' in expr:
        reads.add('s')
    value = {'ja': 'ja', 'nein': 'nein', 'kopie_s': st['s'], 'rechnung_s': st['s'], 'pfad_s': st['s'],
             'result': 'ja' if r1 is None or r1 else 'nein',
             'result_oder_s': 'ja' if r1 or st['s'] == 'ja' else 'nein'}[expr]
    return ('S', r1), True, value, reads


def step_l(order, acts, skip, st):
    reads = {'h'}
    if st['h'] != 'ja' and skip == 'K':
        return 'K', reads
    for name, act in zip(order, acts):
        reads.add(name)
        if st[name] is OPEN:
            return OPEN, reads
        if st[name] == 'ja':
            return act, reads
    return acts[2], reads


def immediate(cfg, event):
    expr, skip, order, acts = cfg[:4]
    st = dict(event)
    _, reached, value, _ = step_s(expr, skip, st)
    if reached:
        st['c'] = value
    st['k'] = calc(st['c'], st['m'])
    return step_l(order, acts, skip, st)[0]


def run(cfg, design):
    expr, skip, order, acts, base, u_before, p_before, p_after, u_after, pending, deleted = cfg
    event = dict(base)
    event['k'] = calc(event['c'], event['m'])
    now = dict(event)
    who = {a: {'V'} for a in ATTRS}
    for a in u_before:
        who[a] = {'U'}
    who['k'] = who['c'] | who['m']
    foreign = {}

    def change(person, a):
        now[a] = flip[now[a]]
        who[a] = who[a] | {person}
        foreign.setdefault(a, set()).add(person)

    for a in p_before:
        change('P', a)
    o, n = step_s(expr, skip, event), step_s(expr, skip, now)
    if not n[1]:
        return None
    pick = o if (o[0], o[2]) == (n[0], n[2]) else n
    changed = now['c'] != pick[2]
    now['c'] = pick[2]
    who['c'] = who['c'] | set().union(*(who[a] for a in pick[3]))
    entry = set().union(*(who[a] for a in o[3]))
    O = dict(event)
    unknown = False
    if design == 'main':
        if changed and o[0] == n[0] and o[2] == n[2]:
            O['c'] = now['c']
    elif o[1]:
        O['c'] = o[2]
        if o[2] != now['c']:
            unknown = expr == 'pfad_s' and deleted and o[2] != event['c']
            if design == 'fund':
                unknown = unknown or o[2] != event['c'] and expr == 'rechnung_s'
        if unknown:
            O['c'] = OPEN
    for a in p_after:
        change('P', a)
    fresh = calc(now['c'], now['m'])
    if not pending:
        now['k'] = fresh
        who['k'] = who['k'] | who['c'] | who['m']
    stored = now['k']
    if design == 'neu':
        O['k'], now['k'] = calc(O['c'], O['m']), fresh
    elif design == 'fund':
        same = O['c'] is not OPEN and O['c'] == now['c'] and O['m'] == now['m']
        O['k'] = stored if same and not pending else OPEN
    for a in u_after:
        change('U', a)
    ao, ro = step_l(order, acts, skip, O)
    an, rn = step_l(order, acts, skip, now)

    def causes(reads, original):
        out = set().union(*(who[a] for a in reads))
        if 'k' in reads and design == 'neu':
            out |= who['c'] | who['m']
        own = 'c' in reads or ('k' in reads and design == 'neu')
        return out | entry if original and own and design != 'main' else out

    co, cn = causes(ro, True), causes(rn, False)
    src = set(rn) | ({'c', 'm'} if 'k' in rn else set())
    if 'c' in src:
        src |= pick[3]
    added = any('U' in foreign.get(a, ()) for a in src)
    grant = ('A', 'B')
    if ao is OPEN:
        if design == 'neu':
            safe = an == 'END' or not added and not (an in grant and 'U' in cn)
            act, by = (an, 'N') if safe else ('FAILED', '-')
        elif added or an in grant and 'U' in cn:
            act, by = 'FAILED', '-'
        else:
            act, by = an, 'N'
    else:
        act, by = (ao, 'O') if ao == an or added else (an, 'N')
        if act in grant and 'U' in (co if by == 'O' else cn):
            if by == 'N' and not (ao in grant and 'U' in co):
                act, by = ao, 'O'
            else:
                act = 'abgewiesen'
    ideal = immediate(cfg, event)
    without = dict(event)
    for a in u_before:
        without[a] = flip[without[a]]
    true_now = dict(now)
    true_now['k'] = fresh
    current = step_l(order, acts, skip, true_now)[0]
    bad = None
    if by == 'O' and act in grant and act != ideal:
        bad = 'Recht, das sofort nicht entstünde'
    elif by == 'O' and act in grant and u_before and immediate(cfg, without) != act:
        bad = 'Recht aus eigener Angabe'
    elif by != 'N' and ideal == 'END' and act != 'END':
        bad = 'Entzug bleibt aus'
    elif by == 'N' and act not in (current, 'abgewiesen'):
        bad = 'Wirkung aus veraltetem berechnetem Wert'
    way = 'unerreicht' if not o[1] else 'gleich' if o[0] == n[0] else 'anderer'
    return bad, dict(act=act, by=by, ideal=ideal, current=current, weg=way, wert=o[2] == n[2], nand=changed,
                     oand=o[1] and o[2] != event['c'], k=order[0] == 'k' or order[1] == 'k', pending=pending,
                     deleted=deleted, expr=expr, open=unknown)


def configs():
    orders = [('c', 'g'), ('g', 'c'), ('k', 'g'), ('g', 'k')]
    for expr, skip, order, acts in product(EXPR, 'SK', orders, ACTS):
        for values in product(('ja', 'nein'), repeat=6):
            base = dict(zip(ATTRS, values))
            for u_before in ((), ('b',), ('s',), ('h',)):
                for p_before in ((), ('h',), ('b',), ('s',), ('c',), ('h', 'c'), ('h', 's')):
                    for p_after, u_after in product(((), ('h',), ('g',), ('m',)), ((), ('g',))):
                        for pending in (False, True) if 'k' in order else (False,):
                            for deleted in (False, True) if expr == 'pfad_s' else (False,):
                                yield (expr, skip, order, acts, base, u_before, p_before, p_after, u_after, pending,
                                       deleted)


if __name__ == '__main__':
    kinds = ['Recht, das sofort nicht entstünde', 'Recht aus eigener Angabe', 'Entzug bleibt aus',
             'Wirkung aus veraltetem berechnetem Wert']
    total, table, rest = {d: Counter() for d in DESIGNS}, {}, Counter()
    worse = Counter()
    for cfg in configs():
        results = [run(cfg, d) for d in DESIGNS]
        if results[0] is None:
            continue
        info = results[-1][1]
        leser = {'END': 'entzieht', '-': 'nichts', 'K': 'anderer Befehl'}.get(info['ideal'], 'vergibt')
        ja = {True: 'ja', False: 'nein'}
        key = (info['weg'], 'gleich' if info['wert'] else 'anderer', ja[info['nand']], ja[info['oand']],
               'berechnet' if info['k'] else 'direkt', leser)
        row = table.setdefault(key, [0] * 5)
        row[0] += 1
        for i, (design, (bad, got)) in enumerate(zip(DESIGNS, results)):
            total[design]['Läufe'] += 1
            total[design][bad] += bad is not None
            total[design]['Halt'] += got['act'] == 'FAILED'
            total[design]['N entzieht'] += got['open'] and got['act'] == 'END' != got['ideal']
            row[1 + i] += bad is not None
        row[4] += info['act'] == 'FAILED'
        if results[0][0] is None and (results[-1][0] or info['act'] == 'FAILED'):
            worse[results[-1][0] or 'Halt', info['open'], results[0][1]['act'], info['act'], info['ideal']] += 1
        if results[-1][0]:
            rest[results[-1][0], info['expr'], info['deleted'], info['open'], info['current']] += 1
    print('| Fassung | ' + ' | '.join(kinds) + ' | Halt |')
    print('|---' * (len(kinds) + 2) + '|')
    for d in DESIGNS:
        print(f'| `{d}` | ' + ' | '.join(str(total[d][k]) for k in kinds) + f" | {total[d]['Halt']} |")
    print('\nLäufe:', total['neu']['Läufe'])
    print('Offen, N entzieht, sofort nicht:', total['neu']['N entzieht'])
    print('Rest:', dict(rest))
    print('Schlechter als main:', dict(worse), '\n')
    print('| Weg | Wert O/N | N ändert | O ändert | Leser liest | Sofort | Läufe | `main` | `fund` | `neu` | Halt |')
    print('|---' * 11 + '|')
    for key in sorted(table):
        print('| ' + ' | '.join(key) + ' | ' + ' | '.join(map(str, table[key])) + ' |')
