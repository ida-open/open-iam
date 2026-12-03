# Nachschau slice-103: Schlussfassungen von slice-035 und slice-037 am Stand von main — 2026-12-03

**Rolle:** Verifier und Reviewer in einem Lauf, getrennt vom Bau der Fassungen (Baseline-Regelwerk
`modul-08-agentenrollen.md`, `modul-10-review-harness.md`, `modul-11-verification.md`). Der Bericht ist der Bau von
`slice-103`: Er liefert keinen Spec-Edit und keine Korrektur; Befunde gehen an Slices (Plan §1).

**Vorbehalt: gleiche Maschine, anderer Kontext.** Lauf und Vorarbeit sind Subagenten der Maschine w2; derselbe Kontext
ist es nicht, dieselbe Maschine und dasselbe Modell schon. Das Modell hat die Fassungen weder geschrieben noch bei den
Slices `slice-101` und `slice-102` mitgearbeitet, die sie ändern; es hat aber dieselbe Prägung wie der Lauf der
Vorarbeit. Die Unabhängigkeit ist damit geringer als bei einem fremden Modell oder Menschen (Modul 8).

**Gegenstand** (Plan §2):

- `slice-035`, Closure-Commit `195ab3c`: `SPEC-239` Nr. 2 c) und d) („nie `VERIFIED`“), `SPEC-119` Nr. 3,
  `PSEUDO-E2E-018` und `PSEUDO-E2E-019`, der Absatz „Tresor oder Schlüssel der Pseudonyme nicht verfügbar“ in
  `docs/user/ziele-und-quellen.md` (Verifikation HIGH-1).
- `slice-037`, Closure-Commit `29b8246` (Korrektur N1 bis N3):
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) und f), `SPEC-506`
  Nr. 4 und Nr. 5, `SF-E2E-002`, die Anwenderdoku (Verifikation V-1 und V-4).
- Die zwei fehlenden Belege des Registers (Verifikation `slice-037` V-4, `slice-038` V-2): Teil C.

**Stand:** `8c08a1ce` = `origin/main`, Arbeitsbaum `slice-103` auf diesem Stand. Die Vorarbeit
(`2026-12-02-slice-035-schlussfassung.md`, `2026-12-02-slice-037-schlussfassung.md`) las `c0775c8`; die Fassungen dieser
Stellen sind seitdem **nicht** von `slice-101` und `slice-102` geändert (beide liegen in `in-progress/`, ihr Stand ist
nicht auf main). Der Start-Trigger des Plans (§4: beide in `done/`) ist deshalb nicht erfüllt; der Bericht liest die
Fassung vor ihren Änderungen und ist an dem Tag zu wiederholen, an dem sie auf main liegen (Lage des Slice, unten).

**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Nicht Gegenstand:** Die Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Entzug, der
den Klartext braucht) und die Abschwächungen für SAP SuccessFactors
([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), p)) sind Entscheidungen des Operators
(Plan §1); der Bericht beschreibt sie, wo ein Befund an ihnen hängt, und bewertet sie nicht.

**Ergebnis:** Kein HIGH. Die Schlussfassungen sind in der Sache annehmbar: „nie `VERIFIED`“ ist gegen `SPEC-137` Nr. 11,
`SPEC-450` Nr. 2 g) (1) und die Fälle `PSEUDO-E2E-018` und `-019` stimmig, und N1 bis N3 sind geschlossen. Beide
Fassungen
tragen Lücken, die kein Fall rot macht (Mutationstabellen unten), und Stellen, an denen Lastenheft und Spezifikation
auseinandergehen oder die Spezifikation etwas festlegt, was kein Satz des Lastenhefts trägt. Von den 22 Befunden der
Vorarbeit sind alle 22 am heutigen Stand bestätigt, einer ist enger gefasst (A-5), zwei sind um neuen Text ergänzt (A-2,
B-3); dazu kommen zwei neue Befunde (B-5, B-13) und die zwei Register-Belege.

## Zählung

| | HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|---|
| Teil A (`slice-035`) | 0 | 4 | 3 | 3 |
| Teil B (`slice-037`) | 0 | 7 | 4 | 3 |
| zusammen | 0 | 11 | 7 | 6 |

Gezählt ist am Text dieses Berichts: Die Zeilen `A-n` und `B-n` unten (A-1 bis A-10, B-1 bis B-14) tragen je eine
Kategorie; die Lage des Slice, Teil C und die Negativbefunde zählen nicht (`grep -c '^\*\*[AB]-[0-9]* '`: 24).

## Was sich seit der Vorarbeit geändert hat

Verglichen sind die Abschnitte und Fallzeilen des Berichts-Gegenstands zwischen `c0775c8` und `8c08a1ce`
(Abschnitt je `SPEC-*`, Fallzeile je Kennung, `diff`).

| Stelle | Heute gegenüber `c0775c8` |
|---|---|
| `SPEC-239` Nr. 2 c), d) | unverändert; Nr. 3 f) ist neu (Anfang einer Freigabe), ohne Bezug zu d) |
| `SPEC-119` Nr. 3, `SPEC-210`, `SPEC-382` Nr. 7 | unverändert |
| `PSEUDO-E2E-018`, `-019` | unverändert; die Reichweite „001 bis 021“ stimmt mit den 21 Zeilen |
| `PSEUDO-E2E-007` | verlängert: je ein Auftrag mit dem Entzug neben der Änderung für die drei Verstöße (Historie 2026-12-03) |
| `SPEC-137` Nr. 11 | stark erweitert: c) (1) bis (4) (Grund, Entzug nach einem Fehler, Ergebnis, Wiederholung), Nr. 5 „auch nicht zum Lesen“; berührt A-2 |
| `SPEC-450` Nr. 2 g) (1), h) | g) (1) unverändert; neu h) `rejectedRevocations` |
| `SPEC-505`, `SPEC-506`, `SPEC-507`, `SPEC-508`, `SPEC-225` Nr. 8, `SPEC-358` | unverändert |
| `SPEC-359` Nr. 3 | ergänzt (Probelauf ist ein Lauf), Nr. 7 a) unverändert |
| `SF-E2E-002`, `-011`, `-014`, `-015` | unverändert |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) | unverändert (Diff leer) |
| Anwenderdoku, Absatz „Tresor oder Schlüssel“ und Abschnitt der Quelle | unverändert; der Absatz „Teilweise ausgeführt“ davor ist umformuliert (jede Zielart) |
| `slice-101`, `slice-102` | beide `in-progress/`; DoD und „Berührte Spec-Stellen“ unten je Befund |

## Plan §2 und die Prüffragen

**Ist „nie `VERIFIED`“ gegen Lastenheft, Nachbarstellen und Fälle stimmig?** In der Sache ja. `SPEC-137` Nr. 11 c)
(„nie `VERIFIED`, solange ein Teil nicht gelungen ist“, jetzt mit (1) bis (4)) und `SPEC-239` Nr. 2 c) und d) sagen
dasselbe; das Wiederholen, der Zähler (`SPEC-210`: „zählt allein ein Übergang ohne schreibenden Aufruf dazu“) und die
Ausnahme beim verschwundenen Konto (`SPEC-450` Nr. 2 g) (1): „endet ohne schreibenden Aufruf `VERIFIED`“) passen
zusammen. Die Gegenlesart, dass ein Auftrag mit wirksamen und gelesenen Entzügen `VERIFIED` ist, schließt
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) („Ein Auftrag, bei dem ein Teil abgewiesen wird oder
scheitert, gilt nie als erfolgreich“) nur aus, wenn der Vergleich des Attributs ein Teil des Auftrags ist; ausdrücklich
steht das nicht da (A-4). `SPEC-137` Nr. 11 c) (4) sagt neuerdings „`VERIFIED` entscheidet das Lesen, nicht die Antwort
eines Aufrufs“, ohne den Vorbehalt von d); die Übergänge in `SPEC-119` führen ihn nicht (A-2).

**Steht „nie `VERIFIED`“ in einem Fall, der unter Mutation rot wird?** Für den Kern ja, für die Ränder nein. Die
Mutationen sind gelesen (die Fälle sind Szenarien ohne Code, `SPEC-242`), nicht gefahren:

| Mutation | Fall | Ergebnis |
|---|---|---|
| alte Ausnahme („`VERIFIED` ohne Bedarf an der Auflösung“) | `PSEUDO-E2E-019` (a), (b), (d) | rot |
| d) nur, wenn der Versuch den Wert schreibt | `PSEUDO-E2E-019` (a), (b), (d) | rot |
| Ausnahme „verschwundenes Konto“ entfällt | `PSEUDO-E2E-019` (c) | rot |
| Ausnahme gilt schon im Versuch, der selbst löscht | `PSEUDO-E2E-019` (c) | rot |
| Lesewiederholung zählt als Versuch | `PSEUDO-E2E-018` (a) | rot |
| Auslöser nur `lastVerified` oder nur Sollzustand | `PSEUDO-E2E-019` | grün (A-3) |
| „in `RECONCILING` gilt der Istzustand als abweichend“ entfällt | `PSEUDO-E2E-018`, `-019` | grün (A-2) |
| einschränkendes Feld wird geändert oder geleert | `PSEUDO-E2E-018`, `-019` | grün (A-1) |
| Ausnahme beim verschwundenen Konto gilt auch für das Deaktivieren | `PSEUDO-E2E-019` (a) | rot nur wenn das Konto besteht; ein Fall „verschwunden und deaktivieren“ fehlt (A-3) |

**Widerspricht die Anwenderdoku?** Dem Kern nicht (Absatz „Tresor oder Schlüssel der Pseudonyme nicht verfügbar“: „endet
er solange nie `VERIFIED`“, Ausnahme beim verschwundenen Konto, keine Zielwirkung außer Entzügen). Der Satz zu
einschränkenden Feldern trägt [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) („ist jedes Entfernen
und
Ändern kein Entzug, sondern ein neues Recht“), hat aber keinen Fall (A-1). Drei Ungenauigkeiten: A-7.

**Folgt die Korrektur N1 bis N3 der Nachschau?** Ja. N1: wiedereingestellt mit altem Verhältnis ohne Wert hat Regel
([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c), `SPEC-506` Nr. 5 a) bis c)),
Kriterium „Austritt nach beendeten Verhältnissen“ und Fall (`SF-E2E-002`, Ablauf 12). N2:
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) sagt „unter der ihm
vorbehaltenen Zielart“ und „das System erkennt eine solche nicht“, wie `SPEC-453` Nr. 2 und
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md); Kriterium und `SF-E2E-014` sagen „eigene Zielart“
(Wortlaut-Nuance: B-13). N3: „jeder Auftrag im Fehler“ ist auf „findet keine Beschäftigungsverhältnisse“ zurückgenommen,
und `SPEC-505` Nr. 8 führt die Erkennung als Annahme.

**Mehrere Beschäftigungsverhältnisse, Zeitzone des Laufs, Auswahlregel nach `SPEC-506` Nr. 4.**

- *Auswahlregel:* Nr. 4 („Laufend ist eines ohne `endDate` oder mit `endDate` ab heute“; vorrangig das einzige laufende,
  unter mehreren das einzige mit `User.isPrimaryAssignment`, ohne laufendes das mit dem spätesten `endDate`) stimmt mit
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) („ohne laufendes das zuletzt
  beendete“) und `SPEC-507` Nr. 4 überein; „beendet“ („vor heute“) und „laufend“ („ab heute“) sind komplementär.
  Die Ränder der Regel (mehrere mit gesetztem `isPrimaryAssignment`, gleiches spätestes `endDate`) enden in `defect`;
  kein Fall führt sie (B-3).
- *Austrittsspalte (Nr. 5):* in sich stimmig und gegen die fünf Fälle des Kriteriums gelesen richtig; Widersprüche zum
  Lastenheft: B-4 (mehrere Werte), B-5 (Eintrittsdatum), B-6 (Reichweite der `defect`-Ausnahme).
- *Zeitzone des Laufs:* B-2 (Port ohne Uhr und Zone), B-8 (Tagesgrenze, zwei Zonen), B-1 (Bedeutung von `endDate`).

## Befunde

Schema nach `.harness/skills/reviewer.md`. „V“ ist der Bezug zur Vorarbeit (Bericht und Nummer).

### Teil A: Schlussfassung von `slice-035` (Closure-Commit `195ab3c`)

**A-1 MEDIUM** | quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | verifizierbar: nein |
klasse: Fall gestrichen, Regel verallgemeinert | V: 035-F-2, am heutigen Stand bestätigt

- pfad: `spec/specification.md` · „Abbildung mit `TOKENIZED`-Attribut, das Attribut unverändert; Tresor nicht
  verfügbar“ (`PSEUDO-E2E-019`); `docs/user/ziele-und-quellen.md` · „auch einschränkende Felder ändert und leert er
  nicht“.
- befund: d) gilt für jedes `TOKENIZED`-Attribut der Abbildung ohne Rücksicht auf das Feld; der Fall „Attribut in einem
  freigeschalteten Feld“ ist gestrichen, und kein Fall von `PSEUDO-E2E-018` oder `-019` nennt die Art des Felds. Ein
  einschränkendes Feld ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): „ist jedes Entfernen und
  Ändern kein Entzug, sondern ein neues Recht“) kommt unter Tresorausfall in keinem Fall vor (`grep einschränk` in
  beiden Zeilen: leer); der Satz der Anwenderdoku hat damit keinen Fall.
- Wirkung: Ein Aufbau leert bei Tresorausfall ein einschränkendes Feld, weil das Entfernen wie ein Entzug aussieht und
  der
  Wert aus `lastVerified` bestimmbar scheint; das Ziel erlaubt danach mehr, alle Fälle bleiben grün.
- Träger-Vorschlag: `slice-101` (berührt `PSEUDO-E2E-019`; die DoD nennt einen Fall zur Feldart nicht: DoD Punkt 1
  ergänzen).

**A-2 MEDIUM** | quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | verifizierbar: nein |
klasse: Tragende Stelle ohne Fall | V: 035-F-3, heute durch `SPEC-137` Nr. 11 c) (4) verschärft

- pfad: `spec/specification.md` · „in `RECONCILING` gilt sein Istzustand als abweichend“ (`SPEC-239` Nr. 2 d));
  ebenda · „`RECONCILING → VERIFIED`: Der Istzustand entspricht dem Sollzustand; es folgt kein weiteres `apply`“
  (`SPEC-119` Nr. 3); ebenda · „`VERIFIED` entscheidet das Lesen, nicht die Antwort eines Aufrufs“ (`SPEC-137` Nr. 11
  c) (4)).
- befund: Der Satz in d) entscheidet, was bei unbekanntem Ausgang eines schreibenden Aufrufs und unverändertem
  `TOKENIZED`-Attribut geschieht. `PSEUDO-E2E-018` (c) und (d) laufen über `RECONCILING`, ändern aber das Attribut (der
  Sollzustand weicht dort ohnehin ab); `PSEUDO-E2E-019` kennt keinen Timeout. Die beiden Übergänge nach `VERIFIED`
  führen
  den Vorbehalt von d) nicht, und `SPEC-137` Nr. 11 c) (4), erst nach der Vorarbeit eingefügt, sagt für den Entzug das
  Gegenteil des Vorbehalts, wenn man es allein liest.
- Wirkung: Ein Aufbau meldet nach einem Timeout mit Wirkung bei unverändertem Attribut `VERIFIED`, weil das Lesen den
  Entzug zeigt; das Attribut ist nie verglichen (die Art von N-H-1), und kein Fall wird rot.
- Träger-Vorschlag: `slice-101` (DoD Punkt 2 trägt die Übergänge; ein Fall mit Timeout bei `PSEUDO-E2E-019` fehlt in
  der DoD).

**A-3 LOW** | quelle: Maintainability | verifizierbar: nein | klasse: Bedingung mit zwei Auslösern, ein Auslöser
belegt |
V: 035-F-4, bestätigt

- pfad: `spec/specification.md` · „das sein Sollzustand oder `lastVerified` führt“ (`SPEC-239` Nr. 2 d)).
- befund: Jeder Fall von `PSEUDO-E2E-019` beginnt mit einem „verifizierten Auftrag“, also mit `lastVerified`; der
  Auslöser „Sollzustand führt das Attribut, `lastVerified` fehlt“ (erster Auftrag eines Paars, der ein Entzug ist) hat
  keinen Fall. Die Ausnahme beim verschwundenen Konto ist allein am Löschen belegt, nicht am Deaktivieren oder am
  Entziehen bei Austritt, Beurlaubung und Sicherheitssperre, die die Anwenderdoku nennt.
- Träger-Vorschlag: `slice-101`, gleiche Zeile wie A-1.

**A-4 MEDIUM** | quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Akzeptanzkriterien |
verifizierbar: nein | klasse: Strenge der Spezifikation ohne Satz im Lastenheft | V: 035-F-5, bestätigt

- pfad: `spec/lastenheft.md` · „Negative (Entzug ohne Zusatzwissen)“ und „Wenn: der Connector die Operation erfolgreich
  bestätigt“ (Happy Path).
- befund: d) macht aus einem Auftrag, dessen Entzüge ausgeführt und gelesen sind und der nichts mehr zu schreiben hat,
  einen, der in der Quarantäne endet. Das Kriterium bestimmt nur für den ersten Auftrag („Zuordnung ist … entzogen“) und
  für den zweiten („gilt nicht als erfolgreich“) ein Ergebnis, und für den zweiten nur, weil dort ein Feld fehlt; ein
  Auftrag mit unverändertem Attribut kommt nicht vor. Tragen kann d) nur die Lesart, dass der Vergleich des Attributs
  ein
  Teil des Auftrags ist ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p), „nie als erfolgreich“;
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)); ausdrücklich gesagt ist
  sie nicht. Das Lastenheft ist heute unverändert (Diff leer).
- Wirkung: Die Verifikation fährt den Happy Path bei Tresorausfall und liest „erfolgreich“, die Spezifikation verlangt
  Quarantäne; beide Lesarten sind ableitbar.
- Träger-Vorschlag: `slice-101` DoD Punkt 3 (Operator gibt die Änderung am Lastenheft frei).

**A-5 MEDIUM** | quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | verifizierbar: nein |
klasse: Erfolgsregel nur für eine von mehreren Ursachen | V: 035-F-6, **enger gefasst**

- pfad: `spec/specification.md` · „endet dauerhaft mit `MAPPING_VIOLATION`“ (`SPEC-239` Nr. 2, Einleitung) und
  „je ein Auftrag mit dem Entzug einer Zuordnung neben der Änderung“ (`PSEUDO-E2E-007`).
- befund: Die Vorarbeit hielt das Ergebnis bei verweigerter oder nicht auswertbarer Policy für nicht gesagt. Das ist
  nicht mehr zu halten: Die Einleitung von Nr. 2 sagt, ein Auftrag führe dann „allein seine Entzüge aus“ und ende
  `MAPPING_VIOLATION`, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt „eine verweigerte oder
  nicht
  auswertbare Rückführung“ ausdrücklich, und `PSEUDO-E2E-007` führt seit 2026-12-03 den Entzug neben der Änderung für
  alle
  drei Verstöße. Offen bleibt (a) der **Entzug allein bei unverändertem `TOKENIZED`-Attribut** unter verweigerter Policy
  (die Einleitung „Nennt die Abbildung ein Attribut nicht“ gilt dem Wortlaut nach für den Auftrag, der das Attribut
  braucht; `PSEUDO-E2E-007` führt allein „neben der Änderung“); (b) ein **dauerhaft fehlender Tresoreintrag**
  (Eintrag entfernt, Schlüssel vernichtet; `SPEC-240` sagt über offene Aufträge nichts): Der Auftrag wiederholt sich bis
  `RETRIES_EXHAUSTED`, jede Wiederaufnahme führt in dieselbe Quarantäne; (c) der **Teilausfall** (ein Schlüssel von
  mehreren fehlt; c) und d) sprechen von „der Auflösung“ im Singular).
- Wirkung: (a) ein Aufbau lässt den Entzugsauftrag bei Policy-Verweigerung `VERIFIED` enden, bei Tresorausfall in der
  Quarantäne; (b) und (c) sind ohne Quellenlektüre nicht entscheidbar; ob (b) erreichbar ist, habe ich nicht geprüft.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Spec-Lücke, Architect). `slice-101` führt den Zähler dort, wo die Policy
  nicht auswertbar ist, und nennt das Zusammentreffen als „Ausdrücklich NICHT“.

**A-6 LOW** | quelle: Maintainability | verifizierbar: nein | klasse: Doku-Satz, den eine zweite Lesart trägt | V:
035-F-7,
bestätigt

- pfad: `docs/user/ziele-und-quellen.md` · „Entzüge unterbleiben nur,“; ebenda · „auch nachdem der Auftrag das Konto
  selbst gelöscht hat“; ebenda · „nehmen Sie die Aufträge wieder auf“.
- befund: (1) Der Absatz „Teilweise ausgeführt“ nennt die Gründe, aus denen Entzüge „nur“ unterbleiben, der nächste
  Absatz einen weiteren (den Klartext). (2) „enden dann ohne Schreiben `VERIFIED`, auch nachdem der Auftrag das Konto
  selbst gelöscht hat“ lässt sich als Ende im selben Versuch lesen; nach `PSEUDO-E2E-019` (c) ist der Versuch, der
  löscht, `RETRYABLE`. (3) „nehmen Sie die Aufträge wieder auf“ gilt erst nach der Quarantäne; vorher wiederholt der
  Auftrag selbst, und die Dauer (A-8) steht nicht da.
- Träger-Vorschlag: `slice-101` (Doku-Update bei Änderung der Fassung).

**A-7 LOW** | quelle: `v7.0.0` · `regelwerk/modul-03-spec.md` (Historie-Zeile ist ein Protokoll) | verifizierbar: ja |
klasse: Protokollzeile nach dem Review umformuliert | V: 035-F-9, bestätigt (Zeile unverändert)

- pfad: `spec/specification.md` · „nie `VERIFIED`, solange eine nötige Auflösung nicht verfügbar ist“ (Historie,
  2026-12-01, Lastenheft 0.91.0).
- befund: Die Zeile stand bei der Nachschau mit „`VERIFIED` ohne Bedarf an der Auflösung“ und ist in `195ab3c` an Ort
  und
  Stelle ersetzt (`git log -S`: ein Commit), statt eine Zeile zu ergänzen; der Wechsel der Regel steht nirgends mehr als
  solcher da.
- Träger-Vorschlag: `slice-101` ergänzt bei der nächsten Änderung der Fassung eine Zeile, statt zu ersetzen; die
  bestehende Zeile bleibt, wie sie ist.

**A-8 INFO** | quelle: Maintainability | verifizierbar: nein | klasse: Preis einer Regel, die den stillen Erfolg
ausschließt | V: 035-F-8, bestätigt

- pfad: `spec/specification.md` · „wird er nie `VERIFIED`, auch wenn alle Entzüge ausgeführt und gelesen sind“.
- befund: Fällt der Tresor länger aus als die lesenden Wiederholungen tragen, enden alle Entzugsaufträge mit Abbildung
  eines `TOKENIZED`-Attributs in der Quarantäne, auch eine Sicherheitssperre, deren Entzug wirkt. Die Frist ist
  nachgerechnet: acht Wartezeiten nach `SPEC-166` (2 s, Faktor 2) ergeben 2 + 4 + … + 256 = 510 s; mit dem Jitter von
  ±20 % je Wartezeit (die Höchstwartezeit von 300 s gilt nach dem Jitter) 408 bis 612 s. `SPEC-165` und `SPEC-210`
  sagen „nach Erschöpfung“, nicht, ob die achte oder erst eine neunte Wiederholung erschöpft; die Rechnung nimmt die
  achte. Wo die Identitätsverwaltung eingebunden ist, ist jede Wiederaufnahme eine entscheidende Handlung. Folge der
  Regel, kein Fehler; zur Entscheidung des Operators über p) mitzulesen.

**A-9 INFO** | quelle: Plan `slice-035` (Archiv `wave-010-durchstich`) §7 | verifizierbar: nein | klasse: Verdikt
„blockierend“ in der Sache aufgelöst, in der Form nicht | V: 035-F-1, bestätigt

- pfad: Plan `slice-035` §7 · „diese letzte Änderung ist nicht reviewt“ und „**Folge-Slices:** keine“.
- befund: Die Nachschau verlangte vor der Closure eine Entscheidung, „mindestens einen Slice in `open/`“; die Closure
  nahm die Regel selbst zurück. In der Sache folgt die Fassung der Nachschau (der Erfolg ohne Vergleich entfällt;
  N-H-1, N-M-1, N-M-2 sind am Text behoben). Dieser Bericht schließt die Review-Lücke an der Fassung; das Urteil über
  den Prozessbruch bleibt bei der Verifikation (HIGH-1) und wird hier nicht umgestuft.

**A-10 INFO** | quelle: [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md),
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) | verifizierbar: nein | klasse: Namensnähe „Tresor“ |
V: 035-F-10 (2), bestätigt

- befund: Beide ADRs betreffen den `SecretProvider`, also Zugangsdaten der Ziele, nicht den `PseudonymVault`; fällt er
  aus,
  scheitert der Entzug selbst („keine Verbindung oder Anmeldung“, `SPEC-137` Nr. 11 d)) und liegt außerhalb von d).
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) (beide `Proposed`) tragen die Tresorregel nicht; sie
  steht allein in der fortschreibbaren Spezifikation, und kein Satz einer ADR widerspricht ihr.

### Teil B: Schlussfassung von `slice-037` (Closure-Commit `29b8246`)

**B-1 MEDIUM** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) |
verifizierbar: nein | klasse: Zusage stützt sich auf ein Verhalten, das dieselbe Spezifikation als nicht angenommen
führt | V: 037-F-1, bestätigt

- pfad: `spec/specification.md` · „ob `endDate` der letzte Tag der Beschäftigung ist“ (`SPEC-505` Nr. 8, dort „nicht
  angenommen, die Abbildung wählt das Feld“) gegen „`endDate` liegt vor heute (Zeitzone der Installation)“ (`SPEC-506`
  Nr. 5 a)); `spec/lastenheft.md` · „es gilt als letzter Tag“.
- befund: Der Rückfall auf `endDate` und die Einstufung „beendet“ (`endDate` vor heute) rechnen `endDate` als letzten
  Tag. Nr. 8 nimmt das nicht an, und der Satz „die Abbildung wählt das Feld“ stimmt seit der Korrektur nicht mehr:
  „beendet“ liest das feste Feld, nicht die gewählte Spalte. Der Beleg (`belege/0066/README.md`) belegt von
  `EmpEmployment.endDate` allein, dass es `null` sein kann; die Anwenderdoku nennt es „das Beendigungsdatum“ und lässt
  prüfen, „was bei Ihnen darin steht“.
- Wirkung: Führt ein Mandant in `EmpEmployment.endDate` den ersten Tag nach der Beschäftigung, bleibt die Identität
  einen
  Tag länger aktiv (Rückfall) oder ein Verhältnis gilt am Tag seines `endDate` zu früh oder zu spät als beendet. Ein
  Tag,
  nur beim Rückfall ohne Wert in der gewählten Spalte; deshalb MEDIUM.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Entscheidung und Beleg zur Bedeutung von `endDate`, Architect). `slice-102`
  berührt `SPEC-505` Nr. 5 und Nr. 7, nicht Nr. 8; Nr. 8 in §3 von `slice-102` aufzunehmen wäre die kleinere Lösung.

**B-2 MEDIUM** | quelle: `SPEC-358` Nr. 1 (Port `IdentitySource`), `SPEC-226` Nr. 4 | verifizierbar: nein |
klasse: Handlung ohne Port (Tag und Zeitzone des Laufs) | V: 037-F-2, bestätigt

- pfad: `spec/specification.md` · „`open(tenantId, binding, request): SourceSnapshot`“ und „`SourceRequest   {
  columns[],
  exitDateColumn? }`“ (`SPEC-358` Nr. 1); „(Zeitzone der Installation)“ (`SPEC-506` Nr. 5 a)).
- befund: Der Adapter entscheidet nach dem heutigen Tag in der Zeitzone der Installation, ob ein Verhältnis beendet ist.
  Der Port nennt weder Uhr noch Zone; `SPEC-505` bis `SPEC-508` und `SPEC-359` enthalten das Wort `Clock` nicht
  (Zählung:
  0). Die Uhr des Frameworks ist der Port `Clock` (`SPEC-226` Nr. 4); dass der Adapter ihn bekommt und woher er
  `LIFECYCLE_TIME_ZONE` kennt, steht nirgends. `SPEC-505` Nr. 6 setzt `fromDate` auf „heute in der Zeitzone der
  Installation“; dort ist es eine Abfrage, hier trägt es die Entscheidung über den Austritt.
- Wirkung: Der Adapter nimmt die Systemzeit und UTC, weil der Port nichts anderes nennt; in `Europe/Berlin` gilt
  zwischen
  00:00 und 01:00 oder 02:00 Ortszeit für das Lifecycle-Datum der Folgetag, für die Beendigung der Vortag. Tests mit
  fixierter Uhr (`SPEC-084`) setzen den Port `Clock`, nicht die Systemzeit des Adapters.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Spec-Lücke, kein Code-Befund; Architect). Kein Slice in `open/` oder
  `in-progress/` nennt `SPEC-358` Nr. 1 oder `SPEC-506`.

**B-3 MEDIUM** | quelle: Reviewer-Skill „Tragende Stelle ohne Fall“; `SPEC-506` Nr. 4 und Nr. 5, `SF-E2E-002`,
`SF-E2E-011`, `SF-E2E-015` | verifizierbar: ja (Mutation) | klasse: Zusage der Korrektur ohne Fall unter ihrem Bruch |
V: 037-F-3, bestätigt und um zwei Ränder ergänzt

Mutation auf dem committeten Stand gedacht (Fälle sind Szenarien), je Stelle der Fall, der rot würde, oder dessen
Fehlen:

| Mutation | Fall |
|---|---|
| beendet ab `endDate` vor dem Tag des Laufs (`<` statt `<=`, Nr. 5 a)) | keiner mit `endDate` gleich Tag des Laufs; Abläufe 1, 12, 15, 16 bleiben grün |
| Zeitzone der Installation statt UTC (Nr. 5 a), Nr. 4) | keiner mit Zone ungleich UTC oder Uhr an der Tagesgrenze; grün |
| „allein die nicht beendeten, das späteste“ (Nr. 5 b)) | Abläufe 1, 13, 15 prüfen allein „leer“; keiner mit mehreren nicht beendeten, alle mit Wert („früheste statt späteste“ grün), keiner mit beendetem ohne Wert neben laufendem mit künftigem Wert (Wiedereinstellung mit geplantem Austritt, der Mehrheitsfall von N1) |
| mehrere Werte eines Verhältnisses (Nr. 5 c) gegen d)) | keiner (B-4) |
| Ausnahme für `defect` ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) Schluss, `SPEC-359` Nr. 7 a)) | allein Ablauf 17 „alle beendet“; `defect` mit einem Datum nach Nr. 5 b) hat keinen Fall |
| „für `DISABLED` und `DELETED` wird nichts gelesen“ ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f), `SPEC-507` Nr. 5, `SPEC-225` Nr. 8) | `SF-E2E-011` fragt „kein schreibender Aufruf“; ein Aufruf von `readState` bleibt grün; `SF-E2E-015` führt „Metadaten ohne `EmpEmployment` und leere Grundmenge“ mit einem Auftrag, aber der Sperrauftrag an einem solchen Mandanten (`VERIFIED` ohne Lesen, die Korrektur von N3) fehlt |
| Rand der Auswahl (Nr. 4): zwei laufende mit gesetztem `User.isPrimaryAssignment`, zwei beendete mit gleichem spätestem `endDate` (jeweils `defect`) | keiner; Ablauf 3 hat ein vorrangiges, Ablauf 2 keines, Ablauf 7 gilt der Auswahl von `PerEmail` nach Nr. 6 |

- pfad: `spec/specification.md` · „Zusammengefasste Spalten“ (`SPEC-506` Nr. 5) und Zeile `SF-E2E-002`.
- Wirkung: Die Umsetzung vergleicht mit `<=` oder liest für `DISABLED` doch; die Spezifikation führt beides als
  zugesagt,
  jede Prüfung bleibt grün, und am Mandanten ohne Employee Central scheitert ein Sperrauftrag am Lesen statt
  `VERIFIED` zu
  enden.
- Träger-Vorschlag: `slice-102` (berührt `SPEC-508` und `SPEC-225` Nr. 8, DoD Punkt 1 nennt Fälle für „OData-Literale,
  DTD, höchstens ein Schreiben je Person“, nicht diese): DoD Punkt 1 um die Fälle dieses Befunds ergänzen oder neuer
  Slice, w1 vergibt.

**B-4 MEDIUM** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) gegen
`SPEC-506` Nr. 5 c) und d) | verifizierbar: nein | klasse: Zwei Lesarten derselben Daten je nach Zustand der anderen
Verhältnisse | V: 037-F-4, bestätigt

- pfad: `spec/specification.md` · „Mehrere Werte eines Verhältnisses zählen alle mit; `defect` entsteht daraus nicht“
  (Nr. 5 c)) gegen „Hat im Fall b) ein Verhältnis mehrere verschiedene Werte, trägt der Datensatz `defect`“ (Nr. 5 d));
  `spec/lastenheft.md` · „abgewiesen; geraten wird nicht“
  ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b)).
- befund: Dieselbe Lage, ein Verhältnis mit mehreren verschiedenen Werten in der Austrittsspalte, ist mit einem nicht
  beendeten Verhältnis in der Person ein `defect` und ohne ein solches kein Befund.
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle)
  b) kennt keine Ausnahme für die Austrittsspalte, c) nennt den Fall nicht; die Spezifikation schreibt eine Ausnahme von
  b), die kein Satz des Lastenhefts trägt.
- Wirkung: Eine Person wird an dem Tag, an dem ihr letztes laufendes Verhältnis endet, von `INVALID` zu einem gültigen
  Datensatz, dessen übrige Änderungen angewandt werden; das Datum ist in beiden Fällen das späteste.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Planner: Lastenheft und Spezifikation sagen dasselbe, oder die Abweichung
  hat ihre Zusage).

**B-5 MEDIUM** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) und
c) |
verifizierbar: ja (Lektüre) | klasse: Verweis auf eine Regel, die der Verwiesene nicht trägt | **neu** (nicht in der
Vorarbeit)

- pfad: `spec/lastenheft.md` · „Eintritts- und Austrittsdatum werden nach c) zusammengefasst“
  ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b));
  `spec/specification.md` · „`EmpEmployment.startDate` ist das früheste der laufenden, ohne laufendes das des
  vorrangigen“ (`SPEC-506` Nr. 5).
- befund: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) schickt für die
  Zusammenfassung des **Eintrittsdatums** nach c); c) regelt das Austrittsdatum und
  sagt zum Eintrittsdatum nur „liefert Eintritts- und Austrittsdatum, auch künftige“. Die Regel „früheste der laufenden“
  steht allein in der Spezifikation, zählt keine Abweisung („mehrere Beschäftigungsverhältnisse ohne ein vorrangiges mit
  verschiedenen Werten, wird ihr Datensatz abgewiesen“, b)) und hat in `SF-E2E-002` keinen Fall (kein Ablauf nennt
  `startDate`; Ablauf 3 prüft „Wert des vorrangigen“). Die Regel stammt aus `e16de134`, nicht aus der Korrektur; sie ist
  hier genannt, weil sie die Frage „mehrere Beschäftigungsverhältnisse“ des Plans (§2) trifft und keine frühere Prüfung
  sie las (Suche nach `startDate` in den Berichten zu `slice-037`: leer).
- Wirkung: Zwei laufende Verhältnisse mit verschiedenem Beginn und ohne vorrangiges: Das Lastenheft sagt „abgewiesen“
  oder „Eintritt nach c)“ (unbestimmt), die Spezifikation liefert das früheste; ein Aufbau mit der Lesart „vorrangiges
  oder abgewiesen“ besteht jeden Fall. Der Eintritt steuert nach
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) den Zeitpunkt der Aktivierung.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Lastenheft-Satz oder Streichen der Regel, ein Fall in `SF-E2E-002`);
  zusammen mit B-4, beide sind die Frage „Ausnahme von b)“.

**B-6 MEDIUM** | quelle:
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c),
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) Schluss | verifizierbar: nein |
klasse: Ausnahme der Spezifikation reicht über die Zusage des Lastenhefts hinaus | V: 037-F-5, bestätigt

- pfad: `spec/specification.md` · „Ebenso, wenn der Datensatz `defect` trägt (SPEC-358 Nr. 1) und sein
  Korrelationsmerkmal die Identität nach Nr. 5 trifft“ (`SPEC-359` Nr. 7 a)); `SPEC-358` Nr. 1 · „ein Wert in
  `exitDateColumn` gilt auch an ihm“.
- befund: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) kennt die
  Ausnahme von der Abweisung allein für „eine Validierungsregel“;
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) erweitert sie
  für den Adapter von SAP SuccessFactors auf Datensätze, die nach b) abgewiesen sind. `SPEC-359` und `SPEC-358` gelten
  für
  jeden Datensatz mit `defect` und damit für jeden Adapter, auch einen eigenen, den die Zusage nicht nennt. Der Satz in
  `SPEC-359` Nr. 7 a) setzt voraus, dass der Datensatz ein Korrelationsmerkmal trägt; trägt die Korrelationsspalte
  selbst
  den `defect` (Nr. 4 und Nr. 6 von `SPEC-506` erlauben es für jede Spalte), ist das Merkmal und damit die getroffene
  Identität unbestimmt, und was `fields` an dieser Spalte trägt, legt keine Stelle fest.
- Wirkung: Die Abbildung wählt `User.username` als Korrelationsmerkmal; eine Person mit zwei laufenden Verhältnissen
  ohne
  vorrangiges hat verschiedene Benutzernamen; der Adapter entscheidet, welcher Wert oder keiner in `fields` steht, und
  ein
  Austrittsdatum wird an die Identität angewandt, die dieser Wert trifft. Bei einem eigenen Adapter ohne Zusage im
  Lastenheft.
- Einordnung: nicht HIGH, weil die Ausnahme das späteste Datum liefert, ein Treffer auf eine fremde Identität einen Wert
  aus Daten derselben Person voraussetzt und die Schutzschwellen und Sperren nach
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und j) gelten.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Spec-Lücke zu `fields` bei `defect` und zur Reichweite der Ausnahme;
  Architect).

**B-7 MEDIUM** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e),
`SPEC-506` Nr. 2, Nr. 8 und Nr. 9 | verifizierbar: ja | klasse: Feste Felder der Regel ohne Recht und ohne Fehler |
V: 037-F-7, bestätigt

- pfad: `spec/specification.md` · „an den abgebildeten Entitäten und Feldern aller betroffenen Personen“ (`SPEC-506`
  Nr. 9); `docs/user/betrieb-rechte-im-ziel.md` · „Ansichtsrechte an den abgebildeten Objekten und Feldern“.
- befund: Die Entscheidung „beendet“ liest `EmpEmployment.endDate` auch dann, wenn keine Spalte es abbildet (Nr. 5 a)),
  ebenso `isECRecord`, `assignmentClass` und `User.isPrimaryAssignment` (Nr. 3 und 4). Die Pflichtkonfiguration nennt
  Rechte an den abgebildeten Feldern und das Recht auf `hiringNotCompleted`, nicht diese. Für eine fehlende feste
  Eigenschaft hat `SPEC-506` Nr. 8 nur für `hiringNotCompleted` und `EmpEmployment` einen Fehler; „Eine Entität oder
  Eigenschaft, die die Metadaten nicht führen, ist `SOURCE_COLUMN_MISSING`“ (Nr. 2) gilt für Spalten der Abbildung. Ein
  verborgenes Feld erscheint als leer oder als Fehler: Nr. 8 in `SPEC-505` führt es als nicht dokumentiert.
- Wirkung: Ein Betreiber befolgt die Anleitung (Rechte an den abgebildeten Feldern und am Bewerber-Kennzeichen);
  `endDate` ist verborgen und erscheint leer: jedes Verhältnis „laufend“, der Rückfall greift nie, für keine Person
  entsteht ein Austrittsdatum, ohne Fehler und ohne Bericht (das Verhalten von N1); die Schutzschwellen zählen Verluste,
  nicht ausbleibende Austritte.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Rechte-Liste und Fehler für feste Felder in Spezifikation und Anleitung,
  Planner; ein Fall in `SPEC-508`).

**B-8 LOW** | quelle: Maintainability; `SPEC-359` Nr. 8, `SPEC-339` Nr. 2 | verifizierbar: nein | klasse: Tagesgrenze
eines
Laufs und Zone nicht festgelegt | V: 037-F-6, bestätigt

- pfad: `spec/specification.md` · „(Zeitzone der Installation)“ (`SPEC-506` Nr. 5 a)) gegen „Je Mandant steht die
  zuletzt erfasste Zeitzone in `iam_tenant_time_zone`“ (`SPEC-339` Nr. 2); „Laufend ist eines ohne `endDate` oder mit
  `endDate` ab heute“ (Nr. 4: keine Zone); „endet er in `FAILED` mit `SOURCE_APPLY_INCOMPLETE`“ (`SPEC-359` Nr. 8).
- befund: (a) „Der Tag des Laufs“ ist nicht festgelegt; ein Lauf kann Mitternacht überschreiten (Seiten, Wiederholung
  nach
  Lease), und das zweite Lesen beim Anwenden liefert einen anderen `digest`, wenn ein Verhältnis mit `endDate` am Vortag
  der Mitternacht seine Einstufung ändert: der Lauf endet in `FAILED`, der nächste holt nach. (b) Das Datum des
  Austritts rechnet in der Zone des Mandanten, die Beendigung in der der Installation; sie weichen nach einer Änderung
  von `LIFECYCLE_TIME_ZONE` ab, bis jeder Mandant angepasst ist. (c) Nr. 4 („ab heute“) nennt keine Zone, Nr. 5 a)
  schon.
  Folgt aus B-2.
- Träger-Vorschlag: mit B-2.

**B-9 LOW** | quelle: Konvention: `docs/user` folgt der Spezifikation; `SPEC-359` Nr. 7 a) | verifizierbar: nein |
klasse: Anwenderdoku enger als die Zusage | V: 037-F-9, bestätigt (Absätze unverändert)

- pfad: `docs/user/ziele-und-quellen.md` · „Es wirkt auch, wenn der Datensatz sonst nicht eindeutig ist.“
- befund: Der Satz steht unter „Sind alle beendet“;
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) und `SPEC-359` Nr. 7 a)
  gelten für jeden Datensatz mit
  `defect`, der ein Datum setzt oder vorzieht, und der Abschnitt „Austritt trotz Validierung“ nennt allein die
  Validierung. Der Hinweis zu Tag des Laufs und Zeitzone fehlt; die Doku nennt `endDate` „das Beendigungsdatum“ und
  rechnet es als letzten Tag (B-1).
- Träger-Vorschlag: mit B-1 und B-2.

**B-10 LOW** | quelle: `v7.0.0` · `regelwerk/modul-03-spec.md` (Historie ist Protokoll) | verifizierbar: ja | klasse:
Historie-Zeile nach ihrem Commit umgeschrieben | V: 037-F-10, bestätigt (Zeilen unverändert)

- pfad: `spec/lastenheft.md` · Zeile `| 0.92.0 | 2026-12-01 |`; `spec/specification.md` · Historie-Zeile 2026-12-01 zu
  Lastenheft 0.92.0.
- befund: `29b8246` hat beide Zeilen geändert, ohne eine neue Version (`git show 29b8246 -- spec/lastenheft.md`: die
  Zeile
  ist im Diff). Das Lastenheft ist `Draft`, beide Zeilen standen seit `e16de13` auf demselben Tag; wer `0.92.0` nach dem
  Closure-Commit liest, liest einen anderen Inhalt als bei `e16de13`.
- Träger-Vorschlag: keine Aktion außer Regel „eine Zeile ergänzen“ bei der nächsten Änderung; kein Slice.

**B-11 LOW** | quelle: Maintainability | verifizierbar: ja | klasse: Sammelzeile mit Zuordnung nach Position | V:
037-F-12,
**mit Rechnung bestätigt**

- pfad: `spec/specification.md` · Zeile `SF-E2E-002`.
- befund: Die Zeile hat 18 Abläufe und 17 Orakel, getrennt durch `; `, Zuordnung nach Position (Python, am Text
  gezählt: 18
  und 17). Die Ablaufe 5 („Angehörige ohne Beschäftigungsverhältnis“) und 6 („Klasse außerhalb von `assignmentClasses`“)
  teilen sich das Orakel „keine Datensätze“, von Ablauf 7 an liegt das Orakel eine Stelle früher (Ablauf 7: „`INVALID`“,
  Ablauf 18: „`SOURCE_FORMAT_INVALID`“ an Stelle 17). Die Zuordnung der Korrektur (Abläufe 12 bis 18) stimmt unter
  dieser
  Verschiebung; eine Einfügung vor Ablauf 5 verschiebt alles, und ein roter Pflichtfall ist an der Zeile nicht einzeln
  anzeigbar.
- Träger-Vorschlag: `slice-102` (berührt `SPEC-508`; Zeile in Einzelfälle teilen) oder mit B-3.

**B-12 INFO** | quelle: Maintainability | verifizierbar: nein | klasse: Übergang zwischen Verhältnissen und Löschung |
V:
037-F-8, bestätigt

- befund: (1) Wiedereinstellung im Onboarding: Ist das neue Verhältnis noch `hiringNotCompleted` gleich `true`, steht in
  der Grundmenge allein das alte, beendete; die Regel liefert dessen Enddatum, die Identität tritt aus
  ([LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)); nach Abschluss des
  Onboardings reaktiviert der Lauf nie (`STILL_DELIVERED`), das Wiedereintrittsdatum setzt ein Mensch. Mit der Korrektur
  häufiger, aber zur Zusage gehörig; die Anwenderdoku nennt ihn nicht. (2) Entfällt ein Verhältnis, rechnet die Regel
  mit
  den übrigen; entfällt die Person, gilt das Verschwinden nach
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) d). (3) Eine Klasse
  außerhalb von
  `assignmentClasses` zählt nicht zur Grundmenge; ist das einzige laufende Verhältnis von solcher Klasse, gelten die
  übrigen als „alle beendet“; Ablauf 6 prüft den Ausschluss, nicht diese Folge.

**B-13 INFO** | quelle: [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a),
`SPEC-453` Nr. 2 | verifizierbar: nein | klasse: Zusage „wird nicht erkannt“ nur halb wahr | **neu**

- pfad: `spec/lastenheft.md` · „das System erkennt eine solche nicht“
  ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a));
  `spec/specification.md` · „Eine
  eigene Implementierung unter einem vorbehaltenen Wert erkennt das Framework nicht“ und „eine zweite Implementierung
  eines `targetType`“ (`SPEC-453` Nr. 2).
- befund: Liefert die Komposition den ausgelieferten Connector `successfactors` und zusätzlich eine eigene
  Implementierung
  unter demselben `targetType`, ist das nach demselben Satz `CONNECTOR_CONFIGURATION_INVALID` (zweite Implementierung):
  erkannt. „Nicht erkannt“ gilt nur, wo der ausgelieferte Connector fehlt. Das ist eine Lesehilfe, kein Fehler: Die
  Voraussetzung steht richtig im Lastenheft, und die Strenge geht in die sichere Richtung. `SF-E2E-014` führt allein den
  eigenen Connector mit eigenem `targetType`.
- Träger-Vorschlag: keiner; bei der nächsten Änderung von `SPEC-453` Nr. 2 mitzulesen.

**B-14 INFO** | quelle: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Status `Proposed`) |
verifizierbar: nein | klasse: ADR nennt die Fassung nicht | V: 037-F-11, bestätigt

- pfad: `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` · „**Schärft:**“.
- befund: Die Korrektur ändert `SPEC-359` Nr. 7 a); der Abschnitt steht nicht im `Schärft:`-Feld (`SPEC-358` steht
  dort),
  und die Konsequenzen nennen die Regel „beendet“ und den Rückfall auf `endDate` nicht. Die ADR ist `Proposed` und
  darf bei
  der Annahme geschärft werden. Keine Aktion hier.

## Lage des Slice

Keine Befunde, Notizen für den Planner; sie zählen nicht in die Zählung.

- **Start-Trigger nicht erfüllt.** Plan §4 verlangt `slice-101` und `slice-102` in `done/`; beide liegen in
  `in-progress/`, der Bericht liest die Fassung vor ihren Änderungen. Was sie an `SPEC-239` Nr. 2 c) und d), `SPEC-119`
  Nr. 3, `PSEUDO-E2E-018` und `-019` (`slice-101`) und an `SPEC-507` Nr. 5, `SPEC-508`, `SPEC-225` Nr. 8, `SPEC-137`
  Nr. 11 (`slice-102`) ändern, prüft ein Folgelauf. A-1 bis A-3 und A-6 haben `slice-101` als Träger-Vorschlag, B-3 und
  B-11 haben `slice-102`; die DoD beider Slices nennt sie nicht.
- **Ein Bericht statt zwei.** Plan §3 führt „zwei Berichte“ unter `docs/reviews/`; geliefert ist ein Bericht mit zwei
  Teilen (A und B) auf Auftrag, die zwei Berichte der Vorarbeit liegen auf main. Plan §3 ist nachgezogen.
- **Prüfer nicht unabhängig.** Der Lauf ist Subagent derselben Maschine wie `slice-101`, `slice-102` und die Vorarbeit;
  „anderer Kontext“ ist das Fenster, nicht das Modell. Der Bericht übernimmt von der Vorarbeit nichts ungelesen (jede
  Aussage steht gegen den Text auf `8c08a1ce`), ein Vorbehalt bleibt; der Ausgang des Risikos in Plan §6 trägt ihn.

## Teil C: Die zwei Register-Belege

Beide stehen unter `docs/plan/planning/observations/BEO-ALL/`, je eine Datei in `evidence/`; der Zähler wird nicht
gesetzt, er folgt aus den Dateien.

| Datei | Beobachtung | Fund (am Quelltext der Verifikation belegt) |
|---|---|---|
| `empfehlung-auf-ungepruefter-annahme/evidence/slice-037.md` | Empfehlung auf ungeprüfter Annahme | Voraussetzung „Mandant mit Employee Central“ (Review M1 „Belegt: nein“, Nachschau N3 „Verhalten ohne Beleg unbedingt zugesagt“); Verifikation V-4 |
| `korrektur-erzeugt-neue-luecke/evidence/slice-038.md` | Korrektur erzeugt neue Lücke | Die erste Korrektur von [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) erzeugte K1 bis K4; Verifikation V-2 |

Vor dem Anlegen fehlte jede der beiden Dateien (`ls`), und der Plan von `slice-037` nennt `evidence/slice-037.md` für
`korrektur-erzeugt-neue-luecke` (vorhanden: unverändert, nicht diese Zeile), nicht für
`empfehlung-auf-ungepruefter-annahme`.
Die Datei `korrektur-erzeugt-neue-luecke/evidence/slice-037.md` bleibt, wie sie ist; die neue Datei zählt in der anderen
Beobachtung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: Lastenheft ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) und Spezifikation an den geprüften Stellen | geprüft, ohne Befund (kein Verweis auf ADR, Slice, Welle) |
| `SPEC-137` Nr. 11 e) und f) gegen d) | geprüft, ohne Befund |
| `SPEC-450` Nr. 2 g) (1) gegen `PSEUDO-E2E-019` (c) | geprüft, ohne Befund; der erste Versuch löscht und bleibt `RETRYABLE`, der zweite findet das Konto nicht |
| `SPEC-210`, `SPEC-165`: Zähler bei Tresorausfall | geprüft, ohne Befund |
| Reichweite „001 bis 021“ (`PSEUDO-E2E`) | geprüft, ohne Befund (21 Zeilen, `uniq -d` leer) |
| `uniq -d` auf `SF-E2E-*`, `PSEUDO-E2E-*`, `### SPEC-*` | leer, keine Doppelung |
| `SPEC-506` Nr. 4 und `SPEC-507` Nr. 4: „vorrangig“ | geprüft, ohne Befund |
| [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f) gegen `SPEC-225` Nr. 8, `SPEC-507` Nr. 5 | geprüft, ohne Befund (`DISABLED`/`DELETED`: weder `apply` noch `readState`) |
| `docs/user/pseudonymisierung.md`, `mandanten-verwalten.md` | nicht erneut geprüft (Vorarbeit: ohne Befund; heute nicht gelesen) |
| Familienabschnitte der Ziele (`SPEC-146`, `SPEC-148`, `SPEC-220`) auf Folgen von d) | nicht geprüft |
| `spec/architecture.md` | von den Schlussfassungen nicht berührt; der Stand ist seit der Vorarbeit stark verändert, nicht gelesen |
| Wirkung der Fälle unter Mutation | gelesen, nicht gefahren (Fälle sind Szenarien ohne Code) |

## Grenzen

- `make gates` und die Durchstich-Targets nicht gefahren: Der Slice ändert nur Markdown. Gefahren ist
  `make docs-check-host` (Ergebnis unter Verdikt).
- Das Zusammentreffen von Tresorausfall und nicht auswertbarer Policy ist über den Zähler hinaus nicht geprüft (A-5).
- Die Fälle `SF-E2E-*` laufen gegen eine Emulation; ob `EmpEmployment.endDate` bei SAP SuccessFactors der letzte Tag
  ist,
  kann kein Lauf dieses Repos zeigen (B-1).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 11 |
| LOW | 7 |
| INFO | 6 |

**Finding-Klassen dieses Laufs:** Fall gestrichen, Regel verallgemeinert · Tragende Stelle ohne Fall · Bedingung mit
zwei
Auslösern, ein Auslöser belegt · Strenge der Spezifikation ohne Satz im Lastenheft · Erfolgsregel nur für eine von
mehreren Ursachen · Doku-Satz, den eine zweite Lesart trägt · Protokollzeile nach dem Review umformuliert · Zusage
stützt
sich auf ein Verhalten, das dieselbe Spezifikation als nicht angenommen führt · Handlung ohne Port · Zusage der
Korrektur
ohne Fall unter ihrem Bruch · Zwei Lesarten derselben Daten je nach Zustand der anderen Verhältnisse · Verweis auf eine
Regel, die der Verwiesene nicht trägt · Ausnahme der Spezifikation reicht über die Zusage des Lastenhefts hinaus · Feste
Felder der Regel ohne Recht und ohne Fehler · Sammelzeile mit Zuordnung nach Position.

**Zur Beobachtung `BEO-ALL/korrektur-erzeugt-neue-luecke`:** A-2 (die neue Fassung von `SPEC-137` Nr. 11 c) (4) nimmt
dem
Satz in d) den Vorbehalt), B-4, B-5 und B-6 sind Lücken, die die Neufassung selbst erzeugt oder offenlässt; B-3 ist die
Prüfung, die der Closure-Commit nicht hatte. Eine weitere Datei dieser Beobachtung entsteht dadurch nicht (der Zähler
zählt Vorgänge, `slice-037` steht dort schon, `slice-035` ebenso).

## Verdikt

**HIGH:** keines. Plan §4 führt den Slice bei einem HIGH nach `open/`; das gilt hier nicht.

**Die Schlussfassungen sind annehmbar** in dem Sinn, dass `slice-035` N-H-1, N-M-1, N-M-2 und `slice-037` N1 bis N3
geschlossen sind und keine Lücke vom Rang der N1 aus ihnen folgt. **Nicht annehmbar als geprüfte Schlussfassung ohne
Folgearbeit:** A-1 bis A-4 und B-1 bis B-7 brauchen einen Träger, bevor `wave-006-adapter` auf `SPEC-506` baut oder die
Tresorregel gebaut wird. Träger ohne Slice heute: A-5 und B-1, B-2, B-4 bis B-7 (neue Slices, w1 vergibt).

**Übergabe:** an den Planner (Träger je Befund, oben) und an den Architect (B-1, B-2, B-6, A-5); an den Operator
A-4 (Lastenheft) und A-8 (Preis der Regel). Dieser Bericht ersetzt keine Verifikation von `slice-103`.
