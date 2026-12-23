"""Rechenmodell zu ADR-0164. X ist die Identitaet von U; alle Befehle betreffen X.

R0(h) -> R1(b) | direkt | anderer Befehl K; dann S: c := Ausdruck; dann L ueber (c oder k) und g.
k ist berechnet: 'ja', wenn c 'ja' ist und m nicht 'nein'. Massstab ist die sofortige Verarbeitung: derselbe Prozess
ohne fremde Aenderung nach dem Ausloeser, mit abgeschlossener Neuberechnung.
"""
from itertools import product
from collections import Counter
from multiprocessing import Pool

OPEN = object()
ATTRS = 'hbscmg'
EXPR = ['nein', 'kopie_s', 'result', 'result_oder_s', 'pfad_s']
DESIGNS = ['main', 'A', 'immer', 'eng', 'B']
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


def possible(order, acts, skip, st):
    """Alle Ergebnisse, zu denen O je nach Wert der offenen Position kommen kann."""
    act, _ = step_l(order, acts, skip, st)
    if act is not OPEN:
        return {act}
    name = next(a for a in order if st[a] is OPEN)
    return possible(order, acts, skip, st | {name: 'ja'}) | possible(order, acts, skip, st | {name: 'nein'})


def run(cfg, design):
    expr, skip, order, acts, base, u_before, before, p_after, u_after, state, active, deleted = cfg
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

    for person, a in before:
        change(person, a)
    o, n = step_s(expr, skip, event), step_s(expr, skip, now)
    if not n[1]:
        return None
    pick = o if (o[0], o[2]) == (n[0], n[2]) else n
    changed = now['c'] != pick[2]
    now['c'] = pick[2]
    who['c'] = who['c'] | set().union(*(who[a] for a in pick[3]))
    entry = set().union(*(who[a] for a in o[3]))
    O = dict(event)
    if design == 'main':
        if changed and o[0] == n[0] and o[2] == n[2]:
            O['c'] = now['c']
    elif o[1]:
        lost = expr == 'pfad_s' and deleted and o[2] not in (now['c'], event['c'])
        O['c'] = OPEN if lost else o[2]
    for a in p_after:
        change('P', a)
    for a in u_after:
        change('U', a)
    fresh = calc(now['c'], now['m'])
    if active:
        fresh = 'ja' if 'ja' in (now['c'], now['m']) else 'nein'
    truth = who['k']
    # Die neuen Fassungen warten auf den eigenen Auftrag und auf den der Aktivierung.
    ready = 'fertig' if design != 'main' else state
    if ready != 'offen':
        now['k'] = fresh
        who['k'] = who['k'] | who['c'] | who['m']
        truth = who['k'] | ({'U'} if active else set())
        if ready == 'fertig':
            who['k'] = truth
            foreign.setdefault('k', set()).update({'U'} if active else ())
    if design != 'main' and O['c'] != event['c']:
        # Ohne fremde Aenderung an den Eingaengen ist das gespeicherte k auch das von O.
        own_only = O['c'] == now['c'] and not foreign.get('m') and not active
        O['k'] = now['k'] if own_only and design != 'immer' else OPEN
    ao, ro = step_l(order, acts, skip, O)
    an, rn = step_l(order, acts, skip, now)

    def causes(reads, original):
        out = set().union(*(who[a] for a in reads))
        return out | entry if original and design != 'main' and reads & {'c', 'k'} else out

    co, cn = causes(ro, True), causes(rn, False)
    src = set(rn) | ({'c', 'm'} if 'k' in rn else set())
    # Auch zaehlt, was die eigene Schreibung von c las, samt Weg und ohne Wirkung; 'eng' laesst es fuer k weg.
    if 'c' in src and not (design == 'eng' and 'c' not in rn):
        src |= pick[3]
    added = any('U' in foreign.get(a, ()) for a in src)
    if design == 'immer' and 'k' in rn and changed and 'U' in who['k']:
        added = True  # alte Urheber ueber die Neuberechnung aus eigener Schreibung
    grant = ('A', 'B')
    own = an in grant and 'U' in cn
    if ao is OPEN:
        if an == 'END' or not added and not own:
            act, by = an, 'N'
        elif design != 'A' and 'END' in possible(order, acts, skip, O):
            act, by = 'END', 'Zweifel'
        else:
            act, by = 'FAILED', '-'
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
    elif by == 'N' and act in grant and 'k' in rn and 'U' in truth:
        bad = 'Recht aus eigener Angabe'
    elif by != 'N' and ideal == 'END' and act != 'END':
        bad = 'Entzug bleibt aus'
    elif by == 'N' and act not in (current, 'abgewiesen'):
        bad = 'Wirkung aus veraltetem berechnetem Wert'
    way = 'unerreicht' if not o[1] else 'gleich' if o[0] == n[0] else 'anderer'
    return bad, dict(act=act, by=by, ideal=ideal, weg=way, wert=o[2] == n[2], k='k' in order, deleted=deleted,
                     active=active, open=ao is OPEN, still=not (before or p_after or u_after or active))


def averted(cfg, design, info):
    """Der Entzug waere sofort faellig, bleibt mit N aus und traete ohne die Handlungen von U nach dem Ereignis ein."""
    if info['by'] != 'N' or info['ideal'] != 'END' or info['act'] == 'END':
        return False
    expr, skip, order, acts, base, u_before, before, p_after, u_after, state, active, deleted = cfg
    rest = [x for x in before if x[0] != 'U']
    if len(rest) == len(before) and not u_after and not active:
        return False
    other = run((expr, skip, order, acts, base, u_before, rest, p_after, (), state, False, deleted), design)
    return other is not None and other[1]['act'] == 'END'


def configs(exprs):
    orders = [('c', 'g'), ('g', 'c'), ('k', 'g'), ('g', 'k')]
    for expr, skip, order, acts in product(exprs, 'SK', orders, ACTS):
        for values in product(('ja', 'nein'), repeat=6):
            base = dict(zip(ATTRS, values))
            for u_before in ((), ('b',), ('s',), ('h',)):
                for person, names in [('P', ())] + list(product('PU', (('h',), ('b',), ('s',), ('c',), ('h', 's')))):
                    before = [(person, a) for a in names]
                    for p_after, u_after in product(((), ('h',), ('m',), ('c',)), ((), ('g',), ('m',))):
                        states = [('fertig', False)]
                        if 'k' in order:
                            states += [('offen', False), ('fertig', True), ('offen', True), ('eigener', True)]
                        for state, active in states:
                            for deleted in (False, True) if expr == 'pfad_s' else (False,):
                                yield (expr, skip, order, acts, base, u_before, before, p_after, u_after, state,
                                       active, deleted)


KINDS = ['Recht, das sofort nicht entstünde', 'Recht aus eigener Angabe', 'Entzug bleibt aus',
         'Wirkung aus veraltetem berechnetem Wert',
         'Entzug von U abgewendet']


def count(expr):
    total, table, worse, rest = {d: Counter() for d in DESIGNS}, {}, Counter(), Counter()
    for cfg in configs([expr]):
        results = [run(cfg, d) for d in DESIGNS]
        if results[0] is None:
            continue
        results = [('Entzug von U abgewendet' if averted(cfg, d, got) else bad, got)
                   for d, (bad, got) in zip(DESIGNS, results)]
        info = results[-1][1]
        leser = {'END': 'entzieht', '-': 'nichts', 'K': 'anderer Befehl'}.get(info['ideal'], 'vergibt')
        key = (info['weg'], 'gleich' if info['wert'] else 'anderer', 'berechnet' if info['k'] else 'direkt', leser)
        row = table.setdefault(key, [0] * 7)
        row[0] += 1
        for i, (design, (bad, got)) in enumerate(zip(DESIGNS, results)):
            total[design]['Läufe'] += 1
            total[design][bad] += bad is not None
            total[design]['Halt'] += got['act'] == 'FAILED'
            extra = got['by'] == 'Zweifel' and got['ideal'] != 'END'
            total[design]['Zweifel'] += extra
            total[design]['ohne Änderung'] += got['still'] and (got['by'] == 'Zweifel' or got['act'] == 'FAILED')
            total[design]['auch main'] += extra and results[0][1]['act'] == 'END'
            row[1 + i] += bad is not None
            if i and got['act'] != 'END' == results[0][1]['act']:
                worse[design, 'main entzieht', got['act'], got['by'], got['ideal']] += 1
            if i and bad and not results[0][0]:
                worse[design, 'main ohne Fehler', bad, got['act'], got['by']] += 1
        row[6] += info['act'] == 'FAILED'
        if results[-1][0]:
            rest[results[-1][0], info['act'], info['by'], info['open'], info['active'], info['weg']] += 1
    return total, table, worse, rest


if __name__ == '__main__':
    kinds = KINDS
    total, table, worse, rest = {d: Counter() for d in DESIGNS}, {}, Counter(), Counter()
    with Pool(len(EXPR)) as pool:
        for part_total, part_table, part_worse, part_rest in pool.imap(count, EXPR):
            for d in DESIGNS:
                total[d].update(part_total[d])
            for key, row in part_table.items():
                table[key] = [a + b for a, b in zip(table.get(key, [0] * 7), row)]
            worse.update(part_worse)
            rest.update(part_rest)
    print('| Fassung | ' + ' | '.join(kinds) + ' | Halt | Entzug im Zweifel, sofort nicht'
          ' | davon auch `main` | Zweifel oder Halt ohne fremde Änderung |')
    print('|---' * (len(kinds) + 5) + '|')
    for d in DESIGNS:
        print(f'| `{d}` | ' + ' | '.join(
            str(total[d][k]) for k in kinds + ['Halt', 'Zweifel', 'auch main', 'ohne Änderung']) + ' |')
    print('\nLäufe:', total['B']['Läufe'])
    print('Fehler von B:', dict(rest))
    for key, count in sorted(worse.items(), key=str):
        print('Abweichung:', key, count)
    print('\n| Weg | Wert O/N | Leser liest | Sofort | Läufe | `main` | `A` | `immer` | `eng` | `B` | Halt `B` |')
    print('|---' * 11 + '|')
    for key in sorted(table):
        print('| ' + ' | '.join(key) + ' | ' + ' | '.join(map(str, table[key])) + ' |')
