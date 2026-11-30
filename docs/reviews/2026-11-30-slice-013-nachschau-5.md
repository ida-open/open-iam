# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Nachschau 5

**Review-Art:** Spec-Review, letzte Nachschau nach Ende-Regel 5. Gegenstand ist allein NS4-H-1 aus
`docs/reviews/2026-11-30-slice-013-nachschau-4.md`: ob er behoben ist, ob die Behebung etwas Neues bricht und wie das
vom Bearbeiter genannte Fenster bei mehreren Prozessen einzustufen ist. Keine DoD-Prüfung.

**Gegenstand:** Arbeitskopie auf `ab8cdcd` (`main`), nicht festgeschriebene Änderungen.

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

**Eingangs-Kontext:**

- Plan `slice-013-review-autorisierung-audit-mandanten` mit „Fünfte Korrektur nach der Nachschau 4“
- Berichte der Nachschau 4 und, zum Maßstab für Fenster, der Nachschau 3
- [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) mit Kriterien,
  [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), `SPEC-091`, `SPEC-301`,
  `SPEC-428`, `SPEC-480`, `SPEC-497`, `SEC-82`, `ARC-055`
- [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) (`Proposed`), `docs/user/komposition.md`
- Entscheidung des Nutzers laut Plan: fail closed in beide Richtungen

## NS4-H-1

**Behoben.** Eine nicht erfasste Abweichung lässt kein Token des Ausstellers zu, auch nicht in einer Komposition, die
den Adapter nicht an die Initialisierung übergibt.

- [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) und das Kriterium „nicht
  erfasste Abweichung“ verlangen das für abgesenkte und angehobene Werte; ersatzweise gilt keine andere Länge.
- `SPEC-480` Nr. 6 d), `SPEC-497`, `SEC-82` (f), `ARC-055`,
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und `komposition.md` verlangen dasselbe.
- Die frühere Fassung („wirkt ab der Konstruktion“, „den strengeren Wert“) steht in `spec/`, `docs/user/` und
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) an keiner Stelle mehr.
- Ein Wert außerhalb von 2048 bis 4096 oder ohne Begründung ist eine Abweichung, die nie erfasst wird; er wirkt auch
  ohne Teilnahme nicht (NS5-I-1).

**Keine Aussperrung bei korrektem Aufbau.** Der teilnehmende Adapter nimmt nach `READY` und
`issuerKeyPoliciesRecorded()` an. Ein Aussteller ohne Abweichung, auch mit ausdrücklich 3000, braucht den Aufruf
nicht. Eine gescheiterte Initialisierung bedient nichts und ist wiederholbar. Ausgesperrt ist allein ein abweichender
Aussteller in einem Aufbau ohne Teilnahme; das ist die Entscheidung des Nutzers und steht in Kriterium, ADR und
Anleitung.

## Das Fenster bei mehreren Prozessen

Es hält NS4-H-1 nicht offen (anderer Weg, alle beteiligten Prozesse nehmen teil), ist aber selbst HIGH, siehe NS5-H-1.
Die fünfte Korrektur hat es nicht erzeugt: Es folgt aus `SPEC-480` Nr. 6 a) und c), die die Nachschau 4 ohne Befund
geführt hat.

## Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS5-H-1 | HIGH | Führen zwei Prozesse für denselben Aussteller verschiedene Mindestlängen, entfernt die Initialisierung des Prozesses ohne Abweichung den Eintrag der Installation, während der andere weiter mit dem abweichenden Wert prüft. Ein danach angelegter Mandant, für den der Aussteller gilt, erhält kein `SECURITY_POLICY_RELAXED`, obwohl die Abweichung für seine Tokens wirkt. | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i), `SPEC-480` Nr. 6 a) und c) | `spec/specification.md` · „der eines genannten mit `minBits` 3000 entfällt“; „Während eines Wechsels der Konfiguration über mehrere Prozesse gilt der zuletzt“; `spec/lastenheft.md` · „sie stehen zusätzlich im Audit jedes nicht gelöschten Mandanten, für den der Aussteller gilt“ | nein, erst am Code; `SEC-82` hat keinen Fall mit zwei Konfigurationen zugleich | Installationsweiter Stand folgt dem zuletzt initialisierten Prozess |

Versagen zu NS5-H-1, jeweils bei genauer Befolgung der Spezifikation:

- **Rollierendes Zurücknehmen:** P1 prüft Aussteller I mit 2048 Bit. P2 startet ohne `rsaMinBits` und entfernt den
  Eintrag. Bevor P1 endet, entsteht Mandant N, für den I gilt (`allTenants` oder vorab genannt). P1 nimmt für N Tokens
  mit 2048 Bit an. Die Kette von N trägt kein Ereignis, auch keine spätere Initialisierung ergänzt es.
- **Rollierendes Einführen:** Startet eine noch nicht umgestellte Instanz nach einer umgestellten neu, fehlt der
  Eintrag, bis wieder eine umgestellte initialisiert; Mandanten dazwischen entstehen ohne Ereignis.
- **Dauerhaft verschieden konfiguriert:** Nichts verlangt oder prüft gleiche Werte. Jeder nach dem Start des Prozesses
  ohne Abweichung angelegte Mandant bleibt ohne Ereignis, bis ein abweichender Prozess erneut initialisiert.

Zur Einstufung:

- [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) sagt das Ereignis für jeden
  nicht gelöschten Mandanten zu, für den der Aussteller gilt, ohne Ausnahme. Der neue Satz in i) „Sie wirkt nie still“
  ist ebenso unbedingt. Das Audit des Mandanten ist lückenhaft, in der lockernden Richtung.
- Der Satz in Nr. 6 c) benennt, welcher Eintrag gilt, und nur für den Wechsel. Eine benannte Grenze, die eine Zusage
  aufhebt, bleibt nach dem Leitfaden HIGH; das Lastenheft nennt sie nicht.
- [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) nennt den Fall nicht und ist nicht aktiv. Kein
  Slice in `open/` führt ihn.
- Gegen HIGH spricht, dass mehrere Bedingungen zusammentreffen und die Abweichung im Audit der Installation und der
  schon vorhandenen Mandanten steht. Das trägt die Herabstufung nicht: Anders als bei NS3-M-1 bricht hier die
  verbindliche Festlegung selbst die Zusage, bei einem gewöhnlichen rollierenden Update.

### MEDIUM

Keine.

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS5-L-1 | LOW | „Ohne erfasste Abweichung“ lässt sich auch als „ohne Abweichung“ lesen und sperrte dann jeden Aussteller; gemeint ist die abweichende, nicht erfasste Länge. | [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) | `docs/plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md` · „erfasste Abweichung nimmt der Adapter kein Token des Ausstellers an“ | nein | Wortlaut mit zweiter Lesart |
| NS5-L-2 | LOW | Das Kriterium sagt für den dritten Aussteller ohne Teilnahme die Voreinstellung zu; `SEC-82` (f) prüft von ihm allein die Annahme mit 3072 Bit, nicht die Abweisung mit 2048 Bit in diesem Aufbau. | [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), `SEC-82` | `spec/specification.md` · „das von J akzeptiert, und nirgends ein `SECURITY_POLICY_RELAXED`“ | nein, erst am Code | Pflichtfall prüft die halbe Zusage |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS5-I-1 | INFO | Ohne Teilnahme scheitert bei einem Wert außerhalb oder ohne Begründung nicht die Initialisierung, sondern jedes Token des Ausstellers; die Abweisung bei der Initialisierung setzt wie die übrige Prüfung nach `SPEC-480` Nr. 1 b) die Teilnahme voraus. Keine Schutzwirkung fehlt. | [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) | `spec/lastenheft.md` · „Bereichs und eine Abweichung ohne Begründung werden bei der Initialisierung abgewiesen“ | nein | Abweisungsort hängt an der Teilnahme |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` — i), Kriterien zur Mindestlänge, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | geprüft, ohne Befund über NS5-H-1 und NS5-I-1 hinaus |
| `spec/specification.md` — `SPEC-091`, `SPEC-480` Nr. 1 und Nr. 6 b), d), e), `SPEC-497`, `SPEC-428` Nr. 1 und Nr. 3 | geprüft, ohne Befund |
| `spec/specification.md` — `SEC-82`, `SPEC-096` | geprüft, ohne Befund über NS5-H-1 und NS5-L-2 hinaus |
| `spec/architecture.md` — `ARC-055`, Teilnehmer und Ablauf der Initialisierung | geprüft, ohne Befund |
| `docs/plan/adr/` — 0029 | geprüft, ohne Befund über NS5-H-1 und NS5-L-1 hinaus |
| `docs/user/` — `komposition`, `betrieb-transportabsicherung` zur Mindestlänge | geprüft, ohne Befund über NS5-H-1 hinaus |
| `docs/referenzanwendung/` — Schlüssellänge | geprüft, ohne Befund |

**Grenzen:** Kein Code, kein Netz, keine Container. Die gleichartige Regel der Transportabsicherung (`SPEC-267` Nr. 11)
bei verschieden konfigurierten Prozessen ist nicht geprüft; sie liegt außerhalb von NS4-H-1. Die übrigen Befunde der
Nachschau 4 sind nicht nachgeprüft.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Installationsweiter Stand folgt dem zuletzt initialisierten Prozess · Wortlaut mit
zweiter Lesart · Pflichtfall prüft die halbe Zusage · Abweisungsort hängt an der Teilnahme

## Verdikt

**Merge-blockierend:** ja — NS4-H-1 ist behoben; NS5-H-1 ist ein offenes HIGH.

**Übergabe:** NS5-H-1 geht mit diesem Bericht an den Autor der Korrekturen und an den Nutzer. Ende-Regel 5 sieht nach
der letzten Nachschau keine weitere für ein anderes HIGH vor; wie es weitergeht, entscheidet der Nutzer. Widerspricht
der Autor der Einstufung, läuft der Konflikt-Pfad über den Architect. Der Report ersetzt keine Verifikation.
