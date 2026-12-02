# Review-Report: Schlussfassung von `slice-035` (Tresorausfall, „nie `VERIFIED`“)

**Review-Art:** Design- und Spec-Review einer Fassung, die ohne Review festgeschrieben wurde. Nachholung der
Review-Lücke, die die [Verifikation](2026-12-02-slice-035-verifikation.md) als HIGH-1 führt. Geprüft gegen den Plan
von `slice-035` (Archiv `wave-010-durchstich`), die Nachschau des Slice (dort), das Lastenheft, die Spezifikation und
`v7.0.0` · `regelwerk/modul-03-spec.md`, `modul-08-agentenrollen.md`, `modul-10-review-harness.md`.

**Gegenstand:** Closure-Commit `195ab3c` von `slice-035` (Zweig `slice-103`, Stand `c0775c8`, gleich origin/main):
`SPEC-239` Nr. 2 d) („nie `VERIFIED`“) mit den Nachzügen in `SPEC-239` Nr. 2 c), `SPEC-119` Nr. 3 und der
Historie, `PSEUDO-E2E-019` (neu gefasst) und der Absatz „Tresor oder Schlüssel der Pseudonyme nicht verfügbar“ in
`docs/user/ziele-und-quellen.md`. Gelesen zum Vergleich: `SPEC-137` Nr. 11, `SPEC-210`, `SPEC-450` Nr. 2 g),
`PSEUDO-E2E-007`, `PSEUDO-E2E-018`, `POL-E2E-034`,
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o) und p) samt Akzeptanzkriterien,
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `docs/user/` (alle
Seiten, die Tresor oder Zusatzwissen nennen), [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) und
[ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md).

**Stand der Fassung:** Seit `195ab3c` hat kein Commit `SPEC-239` Nr. 2 c) und d), `PSEUDO-E2E-018`,
`PSEUDO-E2E-019` oder den Absatz der Anwenderdoku berührt (`git diff 195ab3c HEAD` auf diese Stellen: leer). Die Fassung
auf main ist die geprüfte.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** w2 war an slice-035 nicht beteiligt. Der Bericht verlässt sich nicht auf Angaben des Plans, der
Closure-Notiz oder der Verifikation, soweit er sie nicht am Text der Fassung nachgeprüft hat. Die Fälle `PSEUDO-E2E`
sind Szenarien ohne Code (Verifikation, INFO-3); eine Mutation ist deshalb eine Lektüre der erwarteten Werte gegen die
mutierte Regel, kein Lauf.

**Nicht Gegenstand:** Die Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ist eine
Entscheidung des Operators; der Bericht beschreibt sie (nächster Abschnitt) und entscheidet sie nicht.

---

## Die Ausnahme in p), nur beschrieben

[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) sagt: „Nicht erfasst ist außerdem ein Entzug, der
den Klartext eines pseudonymisierten Werts braucht, solange das Zusatzwissen
([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) nicht verfügbar ist“, mit
den drei Zwecken Adressieren, Bestimmen zurückzunehmender Werte und Mitsenden eines nicht gelieferten Felds beim
Ersetzen. Eingeführt hat sie die Session in `c0d9d6b` als Fix zu M-4; die Entscheidung des Operators vom 2026-12-01
betrifft allein den Mindestumfang. Der Nachtrag der Ergebnisnotiz
([`wave-010-durchstich-results.md`](../plan/planning/done/wave-010-durchstich-results.md)) führt sie als „akzeptiert mit
Begründung, Entscheidung beim Operator“, Trigger Abnahme des Lastenhefts.

Was an ihr hängt, falls die Entscheidung anders ausfällt: `SPEC-239` Nr. 2 a) (Zwecke), c) („allein für die Zwecke nach
a)“) und d); `SPEC-382` Nr. 5 g); `SPEC-119` Nr. 3 (Policy nicht auswertbar); `SPEC-210`; `PSEUDO-E2E-007`, `-018`,
`-019`, `POL-E2E-034`; das Akzeptanzkriterium „Negative (Entzug ohne Zusatzwissen)“; der Absatz der Anwenderdoku.
`SPEC-239` Nr. 2 d) selbst trägt auch ohne die Ausnahme: Sie hängt an
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) („scheitert die Mutation“)
und an p) („gilt nie als erfolgreich“).

## Was die Fassung gegenüber dem geprüften Stand `c0d9d6b` ändert

Geprüft hat die Nachschau `c0d9d6b`; `195ab3c` ändert danach:

- **`SPEC-239` Nr. 2 d):** Die Ausnahme „`VERIFIED` ohne Bedarf an der Auflösung“ mit ihren drei Bedingungen entfällt.
  Neu: Solange eine nötige Auflösung fehlt, ist der Auftrag nie `VERIFIED`, in `RECONCILING` gilt der Istzustand als
  abweichend. Nötig ist die Auflösung jeder Form eines `TOKENIZED`-Attributs der Abbildung, das Sollzustand oder
  `lastVerified` führt, gleich ob der Versuch es schreibt oder vergleicht. Einzige Ausnahme: das verschwundene
  verwaltete Konto (`SPEC-450` Nr. 2 g) (1)).
- **`SPEC-239` Nr. 2 c):** Der Satz „Sind die Bedingungen nach d) erfüllt, ist der Auftrag `VERIFIED`“ entfällt; Zustand
  und Zähler nach c) (1) bis (3) gelten für jeden Auftrag bei Tresorausfall.
- **`SPEC-119` Nr. 3:** Beide Übergänge nach `VERIFIED` führen den Vorbehalt nicht mehr (Verifikation LOW-3, bei
  `slice-101`); der Satz „zählt nicht gegen `PROVISIONING_MAX_READ_RETRIES`“ entfällt mit der Ausnahme.
- **Zähler, Folge:** Ein Auftrag, der vorher im ersten Versuch `VERIFIED` war, braucht jetzt einen Versuch und bis zu
  acht lesende Wiederholungen (`SPEC-165`, `SPEC-210`), dann `QUARANTINED` mit `RETRIES_EXHAUSTED`. Bei den Wartezeiten
  nach `SPEC-166` (2 s, Faktor 2, Höchstwert 300 s) sind das ohne Jitter 510 s (eigene Rechnung).
- **`PSEUDO-E2E-019`:** Fall (c) Löschen war `VERIFIED` im ersten Versuch, ist jetzt `RETRYABLE`, im zweiten `VERIFIED`;
  Fall (d) war „Attribut geändert“, ist jetzt „neben einer neuen Zuordnung“; Fall (f) („Attribut in einem
  freigeschalteten Feld“) entfällt; Wiederaufnahme steht im Schlusssatz.
- **Anwenderdoku:** Der Absatz sagt „nie `VERIFIED`“ statt der Bedingungen; neu der Satz zu einschränkenden Feldern und
  zum verschwundenen Konto.
- **Historie:** Die Zeile 2026-12-01 (Lastenheft 0.91.0) ist umformuliert (F-9).
- **Unverändert:** Lastenheft (nicht im Diff), `SPEC-137` Nr. 11, `SPEC-450`, `SPEC-210` (Zähler-Satz stimmt), die
  Reichweite „001 bis 019“. Kein ADR trägt die Regel; keiner widerspricht ihr.

Zusagen des Lastenhefts ändert die Fassung nicht. Die Strenge (Quarantäne trotz ausgeführtem Entzug) liegt in der
Spezifikation; ob das Lastenheft sie trägt, ist F-5.

## Ausgang der Befunde der Nachschau

| Befund | Ausgang |
|---|---|
| N-H-1 | behoben: kein Weg nach `VERIFIED` ohne Vergleich, außer beim verschwundenen Konto |
| N-M-1 | durch die Regel behoben (Feldart unterschieden nichts mehr); der Fall dazu entfiel (F-2) |
| N-M-2 | behoben: `PSEUDO-E2E-019` (d) neben dem Entzug ein offener Teil ohne Pseudonym |
| N-I-1 | Entscheidung des Operators, nicht Gegenstand |

## Prüffragen

**Folgt die Fassung der blockierenden Nachschau?** In der Sache ja, in der Form nicht (F-1). Die Nachschau verlangte
vor der Closure eine Entscheidung, „mindestens einen Slice in `open/`“. Die Closure nimmt die Regel selbst zurück,
schreibt „Folge-Slices: keine“ und „diese letzte Änderung ist nicht reviewt“. Die Rücknahme geht in die Richtung der
Nachschau (der Erfolg ohne Vergleich entfällt), und die drei Befunde sind nach Lektüre behoben. Neue Lücken der
Rücknahme stehen in F-2 bis F-6.

**Passt `SPEC-239` Nr. 2 d) zu `SPEC-137`, zum Lastenheft und zu den Fällen?**
- `SPEC-137` Nr. 11 c): „nie `VERIFIED`, solange ein Teil nicht gelungen ist“ und „bis dahin wird er wiederholt“ stimmen
  mit d) und c) überein. Nr. 11 e) (neue Rechte erst nach den Entzügen) und f) (ein nicht bestimmbares Feld fehlt in
  `attributes`) stehen nicht im Widerspruch; d) macht aus f) „Feld fehlt“ keinen Erfolg.
- `SPEC-450` Nr. 2 g) (1): Die Ausnahme verweist richtig. Dass ein Löschen, das selbst das Konto entfernt, im ersten
  Versuch `RETRYABLE` bleibt und erst der zweite `VERIFIED` ist, folgt aus (1) („verschwunden“ = Lesen ohne Treffer) und
  steht so in `PSEUDO-E2E-019` (c).
- Lastenheft: p) („gilt nie als erfolgreich“) und
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) tragen d) für den Fall,
  dass die Auflösung ein Teil des Auftrags ist; ausdrücklich gesagt ist es nicht (F-5).
- Fälle: `PSEUDO-E2E-018` (a) und (c) bis (f) und `PSEUDO-E2E-019` (a) bis (e) stimmen mit c) und d) überein;
  `PSEUDO-E2E-007` verweist richtig. Die Lücken der Fälle stehen in F-2 bis F-4.

**Steht „nie `VERIFIED`“ in einem Fall, der unter Mutation rot wird?** Ja, für den Kern; nein für Ränder.

| Mutation (gelesen) | Fall | Ergebnis |
|---|---|---|
| alte Ausnahme (`VERIFIED` bei ausgeführten Entzügen, Form unverändert) | 019 (a), (b), (d) | rot |
| d) nur, wenn der Versuch den Wert schreibt | 019 (a), (b), (d) | rot |
| Ausnahme „verschwundenes Konto“ entfällt | 019 (c) | rot |
| Ausnahme gilt schon im Versuch, der selbst löscht | 019 (c) | rot |
| Lesewiederholung zählt als Versuch | 018 (a) | rot |
| Auslöser nur `lastVerified` oder nur Sollzustand | 019 | grün (F-4) |
| „in `RECONCILING` gilt der Istzustand als abweichend“ entfällt | 018, 019 | grün (F-3) |
| einschränkendes Feld wird geändert oder geleert | 018, 019 | grün (F-2) |

**Widerspricht die Anwenderdoku?** Dem Kern nicht: „nie `VERIFIED`“, Ausnahme beim verschwundenen Konto und „keine
Zielwirkung außer Entzügen“ decken sich mit c) und d). Drei Ungenauigkeiten stehen in F-7; ein Satz ohne Fall in F-2.

**Löcher (Zähler, Wiederholung, Teilausfall)?** Zähler und Wiederholung: stimmig (`SPEC-210`, c) (1) und (2), Versuch 1
mit schreibendem Aufruf, danach allein lesende Wiederholungen; Wiederaufnahme setzt den Zähler zurück). Teilausfall und
dauerhaft nicht Auflösbares: nicht gesagt (F-6).

**Spielt die Lage am heutigen Stand von main eine Rolle?** Ja, F-10: `slice-101` ist `open` und ändert dieselben
Stellen; [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) und
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) berühren die Regel nicht.

---

## Findings

F-1 INFO | quelle: Nachschau `slice-035` (N-H-1, N-M-1, N-M-2); Verifikation HIGH-1 | verifizierbar: nein
klasse: Verdikt „blockierend“ in der Sache aufgelöst, in der Form nicht

- Pfad: Plan `slice-035` (Archiv) §7 · „diese letzte Änderung ist nicht reviewt“ und „**Folge-Slices:** keine“;
  `spec/specification.md` · „Nie `VERIFIED` ohne die Auflösung“.
- Befund: Die Forderung der Nachschau (Entscheidung, mindestens ein Slice in `open/`) erfüllte die Closure nicht; die
  Ersetzung der Regel entschied die ausführende Session. Der Ausgang liegt heute im Nachtrag der Ergebnisnotiz
  (`slice-101`, `slice-103`, Operator). Dieser Bericht schließt die Review-Lücke an der Fassung; er stuft HIGH-1 der
  Verifikation nicht um, das Urteil über den Prozessbruch bleibt dort.

F-2 MEDIUM | quelle: `SPEC-239` Nr. 2 d), `PSEUDO-E2E-019`, Anwenderdoku | verifizierbar: nein
klasse: Fall gestrichen, Regel verallgemeinert

- Pfad: `spec/specification.md` · „Abbildung mit `TOKENIZED`-Attribut, das Attribut unverändert; Tresor nicht
  verfügbar“ (`PSEUDO-E2E-019`); `docs/user/ziele-und-quellen.md` · „auch einschränkende Felder ändert und leert er
  nicht“.
- Befund: d) gilt für jedes `TOKENIZED`-Attribut der Abbildung ohne Rücksicht auf das Feld. Der alte Fall (f) „Attribut
  in einem freigeschalteten Feld“ ist gestrichen, und kein Fall nennt die Art des Felds; ein einschränkendes Feld
  (`SPEC-137` Nr. 11 e), `SPEC-452` Nr. 2 l) (5)) kommt in keinem Fall vor. Der Satz der Anwenderdoku zu einschränkenden
  Feldern hat damit keinen Fall.
- Szenario: Ein Aufbau leert bei Tresorausfall ein einschränkendes Feld, weil das Entfernen wie ein Entzug aussieht und
  der Wert aus `lastVerified` bestimmbar scheint; das Ziel erlaubt danach mehr. Alle Fälle bleiben grün.
- Schon geführt: `slice-101` nennt `PSEUDO-E2E-019` als berührt, aber keinen Fall zur Feldart. Richtung: `slice-101`.

F-3 MEDIUM | quelle: `SPEC-239` Nr. 2 d), `SPEC-119` Nr. 3 | verifizierbar: nein
klasse: Tragende Stelle ohne Fall

- Pfad: `spec/specification.md` · „`RECONCILING` gilt sein Istzustand als abweichend“.
- Befund: Der Satz entscheidet, was geschieht, wenn der Ausgang eines schreibenden Aufrufs unbekannt war und das Lesen
  den Entzug zeigt, ein `TOKENIZED`-Attribut aber unverändert ist. `PSEUDO-E2E-018` (c) und (d) laufen über
  `RECONCILING`, ändern aber das Attribut; dort weicht der Sollzustand ohnehin ab. `PSEUDO-E2E-019` kennt keinen
  Timeout. Dazu führen die Übergänge `RECONCILING → VERIFIED` und `IN_PROGRESS → VERIFIED` in `SPEC-119` den Vorbehalt
  nicht (Verifikation LOW-3).
- Szenario: Ein Aufbau meldet nach einem Timeout mit Wirkung bei unverändertem Attribut `VERIFIED`, weil der gelesene
  Istzustand dem lesbaren Teil des Sollzustands entspricht; der Auftrag gilt als erfolgreich, ohne dass das Attribut
  verglichen wurde (die Art von N-H-1). Kein Fall wird rot.
- Richtung: `slice-101` (Übergänge, `PSEUDO-E2E-019`).

F-4 LOW | quelle: `SPEC-239` Nr. 2 d) | verifizierbar: nein
klasse: Bedingung mit zwei Auslösern, ein Auslöser belegt

- Pfad: `spec/specification.md` · „das sein Sollzustand oder `lastVerified` führt“; ferner „allein beim verschwundenen
  verwalteten Konto gilt weiter `SPEC-450` Nr. 2 g) (1)“.
- Befund: Jeder Fall der `PSEUDO-E2E-019` beginnt mit einem verifizierten Auftrag, also mit `lastVerified`. Der Auslöser
  „Sollzustand führt das Attribut, `lastVerified` fehlt“ (erster Auftrag eines Paars, der ein Entzug ist) hat keinen
  Fall. Die Ausnahme beim verschwundenen Konto ist allein am Löschen belegt, nicht am Deaktivieren oder am Entziehen
  beim Austritt, die die Anwenderdoku nennt.

F-5 MEDIUM | quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Akzeptanzkriterien |
verifizierbar: nein
klasse: Strenge der Spezifikation ohne Satz im Lastenheft

- Pfad: `spec/lastenheft.md` · „Wenn: der Connector die Operation erfolgreich bestätigt“ (Happy Path) und
  „Negative (Entzug ohne Zusatzwissen)“.
- Befund: d) macht einen Auftrag, dessen Entzüge ausgeführt und gelesen sind und der nichts mehr zu schreiben hat, zu
  einem Auftrag, der in der Quarantäne endet. Das Lastenheft sagt es nicht ausdrücklich: Der Happy Path nennt
  „bestätigt, dann erfolgreich“ ohne Tresorausfall, und das Negative-Kriterium bestimmt für den ersten Auftrag („am
  ersten entzogen“) kein Ergebnis. Tragen kann d) nur die Lesart, dass der Vergleich des Attributs ein Teil des
  Auftrags ist und sein Scheitern ein temporärer Fehler (p),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)).
  Geprüft als „Anforderung am falschen Ort“ (HIGH-Liste) und nicht so eingestuft: d) präzisiert, es erweitert keine
  Zusage, und die Gegenlesart (VERIFIED ohne Vergleich) widerspräche p).
- Szenario: Die Verifikation fährt den Happy Path bei Tresorausfall und liest „erfolgreich“, die Spezifikation
  verlangt Quarantäne; beide Lesarten sind aus dem Lastenheft ableitbar.
- Schon geführt: `slice-101` DoD 3 (Kriterium bestimmt das Ergebnis je Auftrag; Lastenheft-Änderung ist eine
  Entscheidung des Operators). Der Befund behält seine Kategorie und blockiert nicht.

F-6 MEDIUM | quelle: `SPEC-239` Nr. 2, `POL-E2E-034` | verifizierbar: nein
klasse: Erfolgsregel nur für eine von mehreren Ursachen

- Pfad: `spec/specification.md` · „verweigert die Policy dem Systemkontext“ (Nr. 2, Einleitung) und
  „kein Auftrag endet vor dem Zielaufruf, solange er einen Entzug verlangt“ (`POL-E2E-034`).
- Befund: „Nötig ist die Auflösung …“ und „nie `VERIFIED`“ stehen in d) und gelten für „nicht verfügbar“. Nicht gesagt
  ist das Ergebnis eines Entzugsauftrags mit unverändertem `TOKENIZED`-Attribut bei verweigerter oder nicht auswertbarer
  Policy (die Einleitung nennt `MAPPING_VIOLATION`, `POL-E2E-034` prüft nur „die Änderung“), bei einem Eintrag, der
  dauerhaft fehlt (Tresoreintrag entfernt, Schlüssel vernichtet, `SPEC-240`), und beim Teilausfall (ein Schlüssel von
  mehreren fehlt; c) spricht von „der Auflösung“ im Singular). Das Zusammentreffen nannten Nachschau und Verifikation
  als ungeprüft.
- Szenario: Ein Aufbau lässt den Entzugsauftrag bei verweigerter Policy `VERIFIED` enden, bei Tresorausfall in der
  Quarantäne; ein Auftrag zu einem gelöschten Objekt, dessen Tresoreintrag entfernt ist, wiederholt sich bis
  `RETRIES_EXHAUSTED`, und jede Wiederaufnahme führt in dieselbe Quarantäne. Nur der zweite Fall ist ohne Quellenlektüre
  nicht entscheidbar; ob er erreichbar ist, habe ich nicht geprüft.
- Richtung: Spec-Lücke für den Architect; `slice-101` führt den Zähler dort, wo die Policy nicht auswertbar ist.

F-7 LOW | quelle: Anwenderdoku gegen `SPEC-239`, `PSEUDO-E2E-019` | verifizierbar: nein
klasse: Doku-Satz, den eine zweite Lesart trägt

- Pfad: `docs/user/ziele-und-quellen.md` · „Entzüge unterbleiben nur,“; ebenda · „auch nachdem der Auftrag das Konto
  selbst“; ebenda · „nehmen Sie die Aufträge wieder auf“.
- Befund: (1) Der Absatz „Teilweise ausgeführt“ sagt, Entzüge unterbleiben „nur“ bei den dort genannten Gründen, der
  nächste Absatz nennt als weiteren den Klartext. (2) „enden dann ohne Schreiben `VERIFIED`, auch nachdem der Auftrag
  das Konto selbst gelöscht hat“ lässt sich als Ende im selben Versuch lesen; nach `PSEUDO-E2E-019` (c) ist der Versuch,
  der löscht, `RETRYABLE`. (3) „nehmen Sie die Aufträge wieder auf“ gilt erst nach der Quarantäne; vorher wiederholt der
  Auftrag selbst, und die Dauer (F-8) steht nicht da.

F-8 INFO | quelle: Maintainability | verifizierbar: nein
klasse: Preis einer Regel, die den stillen Erfolg ausschließt

- Pfad: `spec/specification.md` · „wird er nie `VERIFIED`, auch wenn alle Entzüge ausgeführt und gelesen sind“.
- Befund: Fällt der Tresor länger als rund acht Minuten aus (F-1-Rechnung oben), enden alle Entzugsaufträge mit
  Abbildung eines `TOKENIZED`-Attributs in der Quarantäne, auch eine Sicherheitssperre, deren Entzug wirkt. Wo die
  Identitätsverwaltung eingebunden ist, ist jede Wiederaufnahme eine entscheidende Handlung
  (`SPEC-119` Nr. 3, Manuelle Entscheidung). Das Löschen eines Kontos kommt über `SPEC-450` Nr. 2 g) (1) im zweiten
  Versuch zu `VERIFIED`, das Deaktivieren nicht. Das ist die Folge der Regel, kein Fehler; hier festgehalten, weil es
  bei der Entscheidung zu p) mitzulesen ist.

F-9 LOW | quelle: `v7.0.0` · `regelwerk/modul-03-spec.md` (Historie-Zeile ist ein Protokoll) |
verifizierbar: nein
klasse: Protokollzeile nach dem Review umformuliert

- Pfad: `spec/specification.md` · „nie `VERIFIED`, solange eine nötige Auflösung nicht verfügbar ist“ (Historie,
  2026-12-01, Lastenheft 0.91.0).
- Befund: Die Zeile stand bei der Nachschau mit „`VERIFIED` ohne Bedarf an der Auflösung“ und ist in `195ab3c` an Ort
  und Stelle ersetzt, statt eine Zeile zu ergänzen. Die Spezifikation führt dafür eine Historie; der Wechsel der Regel
  steht nirgends mehr als solcher da.

F-10 INFO | quelle: Plan `slice-103` §4; [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md);
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) | verifizierbar: nein
klasse: Start-Trigger nicht erfüllt, Lage heute

- Pfad: `docs/plan/planning/in-progress/slice-103-nachschau-ungepruefter-schlussfassungen.md` · „liegen in `done/`“.
- Befund: (1) Der Start-Trigger von `slice-103` (`slice-101` und `slice-102` in `done/`) ist nicht erfüllt, beide liegen
  in `open/`. Der Bericht liest deshalb die Fassung vor `slice-101`. `slice-101` ändert `SPEC-239` Nr. 2 c) und d), die
  Übergänge in `SPEC-119` und `PSEUDO-E2E-018`/`-019`; F-2, F-3, F-4 und F-6 sind für diesen Slice Eingang, und was er
  ändert, prüft ein Folgelauf. (2) [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) und
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) betreffen den `SecretProvider`, also Zugangsdaten der
  Ziele, nicht den `PseudonymVault`. Fällt er aus, ist der Entzug selbst nicht möglich („keine Verbindung oder
  Anmeldung“, `SPEC-137` Nr. 11 d)), nicht Gegenstand von d). Die Regel beeinflussen sie nicht; die Namensnähe
  „Tresor“ und `vault` als Ziel im selben Kapitel hebt die Doku durch „der Pseudonyme“ auf.
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) (beide `Proposed`) tragen die Tresorregel nicht; sie
  steht allein in der fortschreibbaren Spezifikation, und kein Satz einer ADR widerspricht ihr.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: geänderte Zeilen der Spezifikation | geprüft, ohne Befund (keine ADR, kein Slice) |
| Lastenheft: Diff von `195ab3c` | geprüft, ohne Befund (nicht berührt) |
| `SPEC-137` Nr. 11 c), e), f) gegen d) | geprüft, ohne Befund |
| `SPEC-210`, `SPEC-165`: Zähler bei Tresorausfall | geprüft, ohne Befund |
| `SPEC-450` Nr. 2 g) (1): Verweis und Wirkung | geprüft, ohne Befund |
| `PSEUDO-E2E-018` (a) bis (f), `PSEUDO-E2E-007` gegen c) und d) | geprüft, ohne Befund |
| Reichweite „001 bis 019“ (`SPEC-242`, `SPEC-280`) | geprüft, ohne Befund |
| `docs/user/pseudonymisierung.md`, `mandanten-verwalten.md` | geprüft, ohne Befund |
| [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) | geprüft, ohne Befund |
| [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) | geprüft, ohne Befund |
| Familienabschnitte der Ziele (`SPEC-146`, `SPEC-148`, `SPEC-220`) auf Folgen von d) | nicht geprüft |
| Zusammentreffen Tresorausfall und nicht auswertbare Policy über die Zählung hinaus | nicht geprüft (F-6) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Verdikt „blockierend“ in der Sache aufgelöst, in der Form nicht · Fall gestrichen,
Regel verallgemeinert · Tragende Stelle ohne Fall · Bedingung mit zwei Auslösern, ein Auslöser belegt · Strenge der
Spezifikation ohne Satz im Lastenheft · Erfolgsregel nur für eine von mehreren Ursachen · Doku-Satz, den eine zweite
Lesart trägt · Preis einer Regel, die den stillen Erfolg ausschließt · Protokollzeile nach dem Review umformuliert ·
Start-Trigger nicht erfüllt

## Verdikt

**HIGH:** keines. Die Schlussfassung von `SPEC-239` Nr. 2 d) ist in der Sache annehmbar: Sie schließt N-H-1 und N-M-1
der Nachschau, trägt in `PSEUDO-E2E-019` (a) bis (d) einen Fall, der unter Mutation rot wird, und widerspricht weder
`SPEC-137` noch der Anwenderdoku im Kern.

**Blockierend:** nein. F-2, F-3, F-5 und F-6 (MEDIUM) sind Eingang für `slice-101`; F-5 ist dort schon geführt und
hängt an einer Entscheidung des Operators. F-4, F-7 und F-9 (LOW) lassen sich bei der Änderung der Stellen nachziehen.

**Übergabe:** an den Orchestrator von `slice-103`; ein Folgelauf nach `slice-101` prüft die dort geänderten Stellen.
Dieser Bericht ersetzt keine Verifikation.
