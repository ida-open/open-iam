# Verifikation slice-092: Abläufe der Sicht als Sequenzdiagramme — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
Spezifikation und Lastenheft. Gegenstand sind die Commits mit „slice-092“ in der Message bis `b8d9b8d0`: Sicht und Plan
(`02e07ceb`, `eb4d9ee0`), Spec `2c68073a`, Review `53df7445`, die Einarbeitung der Befunde F-1 bis F-12 (Spec
`b6a7f469`, Sicht `9ad09c1e`, Plan `f717ce1e`, Doku `b8d9b8d0`) und die reinen Moves. Das Review
[`2026-12-03-slice-092.md`](2026-12-03-slice-092.md) ist Eingang, nicht Beleg.

**Vorbehalt:** gleiche Maschine (open-iam-w1), anderer Kontext, eigener Arbeitsbaum (`ver092`, detached auf
`origin/main` `b8d9b8d0`, Symlink `.harness/state/tools`, nicht committet). Es hat kein anderer Mensch gebaut, gelesen
oder geprüft; das ist kein unabhängiger Prüfer im Sinn von Modul 8. Ein blinder Fleck, den das Modell teilt, kann allen
Läufen entgehen. Es lag kein Sensor-Beleg des Implementers vor; beide Läufe unten sind selbst gefahren. **Zweitleser der
Spec-Commits:** `b6a7f469` (Sperre je Versuch, Giftlauf, `SEC-97`, `E2E-053`, `PERS-CT-12`) und die Sicht-Nacharbeit
`9ad09c1e` hatten vor diesem Lauf keinen zweiten Leser; das Review sah allein bis `2c68073a`. Diese Verifikation ist ihr
erster zweiter Leser und kein Ersatz für einen unabhängigen.

**Stand:** `b8d9b8d0` · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die drei Liefer-Punkte sind im Text erfüllt, alle sechs Diagramme tragen gegen die Spezifikation, die
zwölf Funde des Reviews sind eingearbeitet. `make docs-check-host` und `make gates` sind grün. Die Nacharbeit lässt zwei
MEDIUM: `E2E-053` ist ohne Gruppengröße nicht eindeutig herstellbar (V-1), und der angenommene Giftlauf der
Bestandsaufnahme steht gegen den Wortlaut „scheitert sie“ in
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), ohne dass die
Lesart einen Träger hat (V-2). Dazu drei LOW und fünf INFO. Kein HIGH.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 2 | 3 | 5 |

## Läufe (selbst gefahren)

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` | Exit 0; „1055 Datei(en) geprüft, 0 Befund(e)“; Zeilenlänge, Pins, Review-Zusagen grün |
| `make gates` | Exit 0 (alle inneren Gates, `solid-check` 0 FAIL, `solid-fixtures` und `stempel-check` PASS); Arbeitsbaum danach sauber (`git status` leer, kein Stempel geändert) |
| Durchstiche (`make durchstich`, `-keycloak`, `-ganzer-weg`) | nicht gefahren, **entfallen**: Die Commits von `slice-092` ändern allein `spec/`, `docs/` und Markdown (`git show --name-only` über alle zwölf Commits); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt den Beleg nur für Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine Markdown-Datei sind |
| Mermaid | **nicht gerendert** (kein Renderer, kein Netz); von Hand per Skript über alle 23 Sequenz-Blöcke der Sicht, darunter die sechs neuen (Zeilen 1070, 1153, 2452, 2523, 3191, 3557): `alt`/`loop`/`rect` und `end` ausgewogen (0 offen, 0 überzählig), jedes `else` innerhalb eines `alt`, jede Nachricht genau ein Doppelpunkt, kein `;` und kein `#` im Text, jede Lebenslinie deklariert |
| Zeilenlänge | 0 Zeilen über 120 Zeichen in den geänderten Zeilen der Sicht außer der `init`-Zeile der Diagramme (wie in jedem Diagramm der Sicht) und Link-Zeilen mit einem Wort über der Grenze (ausgenommen) |

## DoD Zeile für Zeile

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | **Katalog:** Sequenzdiagramm der Aktivierung (`ARC-025`) mit Abbruch der Instanzen und Aktivierungsauftrag | Diagramm bei Zeile 1070 gegen `SPEC-005` Nr. 4 a) bis c) und Nr. 6, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und `SPEC-441` Nr. 6 gelesen: Berechtigung vor den Inhalten, Prüfliste, `REJECTED`, Compare-and-Set und `RETIRED`, `activated`, Notiz „je betroffenem Typ ein Aktivierungsauftrag“ ohne Kante (kein Träger erfunden), `ACTIVATED`, nach dem Commit `PROCESS_ABORT` und `PROCESS_INSTANCE_ABORT`, `RULE_ACTIVATION` mit „je Objekt seines Typs“ (Nachricht und Prosa; F-2 behoben) | ja |
| (2) | **Audit und Schlüssel:** Prüfpunkt (`ARC-056`), Schlüsselwechsel mit Lauf (`ARC-062`) | Prüfpunkt gegen `SPEC-222` Nr. 2 d) und e), Nr. 3, Nr. 5 (d), Nr. 6 a), `SPEC-458` Nr. 2 und Nr. 3, `SPEC-486`: `loop` über ganze Versuche, je Versuch sperren, lesen, `keys`, `sign`; Erfolg mit „Sperre fällt mit dem Commit“, Ausfall mit „Versuch endet, Sperre fällt“, „zwischen den Versuchen keine Sperre“ = neuer Satz in `SPEC-222` Nr. 3. Schlüsselwechsel gegen `SPEC-236` Nr. 3 d), Nr. 4, Nr. 7 d) und e), `SPEC-241` Nr. 2 a) und b): zwei Schritte, Abgleich je Mandant, Siegelzeile vor den Läufen, Notiz zur Reihenfolge, drei Ausgänge je Gruppe in der Rangfolge der Spezifikation (fehlender Schlüssel geht vor) | ja, mit V-3 |
| (3) | **Bestand und Kampagne:** Bestandsaufnahme (`ARC-095`), Rezertifizierung (`ARC-079`) | Bestandsaufnahme gegen `SPEC-363` Nr. 2, Nr. 3, Nr. 8, `SPEC-531` Nr. 1, Zustandsdiagramm des Laufs; Rezertifizierung beide Diagramme gegen `SPEC-312` Nr. 2 a) bis d), Nr. 3 a) bis c), Nr. 4 und Nr. 4 b), Nr. 7 (Tabelle, a), b)), Nr. 8 und die Zustandsdiagramme der Kampagne: „ohne Position nach `CLOSED`“ an Start und Zustimmung, Eskalation als Audit-Ereignis und Outbox-Ereignis getrennt, `CLOSED` „auch vor `deadline`“, Notiz zur Transaktion des Entzugs | ja, mit V-1 bis V-5 am Rand |
| — | `make gates` grün | Exit 0 (oben); Durchstiche entfallen (oben) | ja |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-092.md` (Skill Version 9); F-1 bis F-12 unten behandelt; der Stand nach der Einarbeitung ist vom Review nicht gelesen, von dieser Verifikation | ja |
| — | Doku-Update in `docs/user/`: `auftraege-und-warteschlangen.md`, `ziele-und-quellen.md` nachgeführt | beide Seiten gegen [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und `SPEC-363` Nr. 2 gelesen; der Plan sagt zu, Prüfung gegen übrige Seiten und Häkchen folgten bei der Closure | ja, mit V-4 |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen, Closure) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 nennt „kein Treffer“ | nein (offen, Closure) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6: Risiko 1 „bei Closure“, Risiko 2 „akzeptiertes Negativ“ mit Re-Evaluierung; Bestätigung gehört in die Closure, mit V-2 | offen |
| — | Drei Paarungen getragen | von der nächsten Welle-Closure | offen |

**Zählung der Liefer-Punkte:** drei (Katalog, Audit und Schlüssel, Bestand und Kampagne), das Maximum nach Modul 5.

**Abgleich mit „Ausdrücklich NICHT“ und den Grenzen der Vorgänger.** Keine Zeile der DoD sagt zu, was §1 ausschließt:
die Verlinkung der Kennungen (Gegenstand von `slice-077`, die Prosa folgt dem Muster und ist verlinkt, `docs-check-host`
grün), Zustandsmaschinen anderer Slices (die Zustandsdiagramme von `slice-090` und `slice-091` sind unberührt),
Änderungen der Sicht über die sechs Diagramme hinaus (der Diff der Sicht ändert nur die Abschnitte der sechs Diagramme
und den Frische-Marker `2026-12-03`). Die Spec-Änderungen stehen seit `f717ce1e` in §1 (Lücke in der Spezifikation
schließen, die Regel steht in `.claude/commands/implement-slice.md`, „seit slice-089“), im Kopf und in §3; F-1 des
Reviews ist damit behoben. Der Kopf des Plans gegen den Diff: alle geänderten Spec-Stellen
([`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, `SPEC-441` Nr. 6, `PERS-CT-12`, `SPEC-222`
Nr. 3, `SPEC-363` Nr. 2, `SPEC-531` Nr. 1, `E2E-053` in `SPEC-085`, `BES-E2E-014` in `SPEC-367`, `SEC-97` in `SPEC-057`,
Rückverfolgung zu [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), Historie) sind
genannt, keine fehlt (`git show` der Spec-Commits gegen den Kopf, Überschriften der Abschnitte nachgeschlagen). Die
Grenzen der Vorgänger (`slice-088` bis `slice-091`: Zustandsdiagramme, Lücken „in der Spezifikation geschlossen oder mit
Träger“) sind gehalten; der Giftlauf ist der eine Fall, dessen Träger allein der Plan ist (V-2).

## Behandlung der Review-Befunde

| Befund | Stand | Beleg |
|---|---|---|
| F-1 Plan §1 gegen §3, Kopf | behoben | §1 „Ausdrücklich NICHT“ neu gefasst, Kopf und §3 nennen alle Stellen |
| F-2 „je Objekt“ in der Nachricht | behoben | `W->>J: runDue RULE_ACTIVATION, Aufgaben je Objekt seines Typs in Gruppen anlegen` |
| F-3 Sperre des Kettenkopfs | behoben | `SPEC-222` Nr. 3 neuer Satz, Diagramm als `loop` über ganze Versuche, `SEC-97` fügt Append in der Pause ein |
| F-4 Giftlauf | teilweise | Grenze steht in `SPEC-363` Nr. 2 und §6; Re-Evaluierung nur im Plan, Lesart gegen [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) nicht benannt (V-2) |
| F-5 Auslöser des Prüfpunkts | teilweise | Prosa nennt Abstand, `compromisedFrom`, Restore „sofort“; die Notiz im Diagramm führt Restore und Löschlauf weiter als `runDue`-Fälligkeit (V-3) |
| F-6 `E2E-053` | teilweise | Zahl gestrichen, Läufe getrennt, Auftrag des abgelösten Stands im Orakel; Aufbau neu lückenhaft (V-1) |
| F-7 Lease bei `InventoryRun` | behoben | `SPEC-531` Nr. 1: Lease gilt nicht für `InventoryRun`, „einmal“ heißt: Bericht einmal (siehe I-3) |
| F-8 Zusage am Port | behoben | `PERS-CT-12` um Eindeutigkeit, `updateActivation`, `openActivations` erweitert |
| F-9 Satz ohne Prädikat | behoben | „der Verfall am Fristende die Zeitsteuerung“ (elliptisch, lesbar) |
| F-10 Beschriftungen enger | behoben | „ohne Position nach `CLOSED`“ an Start und Zustimmung; „auch vor `deadline`“ an der Entscheidung |
| F-11 Ereignis der Eskalation, Reihenfolge | behoben | Audit-Ereignis und Outbox-Ereignis als zwei Kanten; Noten „Reihenfolge nicht festgelegt“ am Entzug und am Abgleich |
| F-12 Anwenderdoku | behoben, mit V-4 | beide Seiten nachgeführt |
| I-1 bis I-7 | I-3 und I-6 unverändert (INFO, keine Pflicht); I-1 durch diese Verifikation für `b6a7f469` und `9ad09c1e` nachgeholt | — |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `E2E-053` behauptet „Die Gruppengröße des Workers ist nicht festgelegt, der Fall hängt von keiner Zahl ab“ und baut T1 mit „mehrere Objekte“; „Haltepunkt und Abbruch liegen nach der ersten Gruppe, die der Worker für T1 anlegt“. Hat T1 nicht mehr Objekte als die erste Gruppe, ist der Auftrag von T1 nach dieser Gruppe schon abgeschlossen ([`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4: abgeschlossen, sobald für jedes Objekt die Aufgabe angelegt ist): Das Orakel „der Auftrag von T1 aus Stand 1 ist offen“, „die übrigen Aufgaben“ (Stand 2) und „solange der Auftrag von T1 offen ist, nennt `openActivations` allein ihn“ trifft dann nicht zu, und der Fall prüft nichts. Der Aufbau hängt also doch von der Gruppengröße ab (T1 größer als sie); `SPEC-486` Nr. 1 nennt `RULE_ACTIVATION` nicht in der Liste mit `EVENT_CAUSES_CLEANUP_BATCH_SIZE`, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 sagt „in Gruppen“ ohne Größe, `SPEC-420` nennt die Konstante allgemein für Hintergrundarbeiten. Zweitens hängt das Orakel von der Reihenfolge der Aufträge im Worker ab: „`openActivations` nennt beide“ (Stand 2, Lauf 1) und „allein ihn“ (Lauf 2) gelten nur, wenn der Auftrag von T2 vor dem Halt schon abgeschlossen ist; der Worker hält „nach der ersten Gruppe von T1“, ob T2 vorher an der Reihe war, legt keine Stelle fest. Drittens steht „der Auftrag von Stand 1 wird weder verworfen noch überschrieben“ als Orakel, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 sagt es nicht (gestützt allein durch `openActivations` über alle Typen in `SPEC-441` Nr. 6). | [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, `SPEC-486` Nr. 1, `SPEC-420`, `SPEC-441` Nr. 6 | `spec/specification.md` Zeile 8263 · „Die Gruppengröße des Workers ist nicht festgelegt, der Fall hängt von keiner Zahl ab“ | ja (Lesen) | Aufbau nicht eindeutig herstellbar (zweites Auftreten nach F-6 des Reviews; die Korrektur trug eine neue Lücke) |
| V-2 | MEDIUM | `SPEC-363` Nr. 2 sagt neu: „Der Datensatz zählt keine Versuche; ein Lauf, der den Worker jedes Mal abstürzen lässt, endet erst mit Entfernen des Ziels oder Restore“. [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a): „Kann der Bestand nicht vollständig gelesen werden, scheitert sie und weist kein Ergebnis als vollständig aus.“ Ein Ziel, dessen Seite den Prozess jedes Mal beendet, ist ein Bestand, der sich nicht vollständig lesen lässt, und der Lauf scheitert nie: Er bleibt `RUNNING`, jede Anforderung ist `INVENTORY_RUN_ACTIVE`. Ob „scheitert“ den Absturz des Prozesses deckt, sagt weder die Spezifikation noch §6 des Plans (Lastenheft sticht; die Hard Rule „seit slice-091“ verlangt für eine Festlegung, die einen Satz des Lastenhefts berührt, die Lesart in der Closure-Notiz und die Frage an den Operator, ohne den Vermerk steht sie nicht als „Festlegung“ in der Spezifikation). Der Plan §3 nennt unter „nicht gelesen“ die Akzeptanzkriterien im Ganzen. Dazu: Die Re-Evaluierung („Meldung eines Betreibers“, „Versuchsgrenze für andere Läufe“) steht nur in §6 des Plans, der mit der Closure nach `done/` geht; die Spezifikation und die Anwenderdoku tragen die Grenze ohne Trigger, die Doku nennt sie gar nicht. Ob der Fall eine Bedrohung (Verfügbarkeit) ist, die nach `MR-004` einen Ausgang im Register oder eine ADR braucht, ist offen; der Plan führt ihn als Risiko des Slice. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), `SPEC-363` Nr. 2 und Nr. 3, `MR-004`, `.claude/commands/implement-slice.md` (seit slice-091) | `spec/specification.md` · „Der Datensatz zählt keine Versuche“; Plan §6 | ja (Lesen) | Grenze der Entscheidung gegen Lastenheft-Wortlaut ohne benannte Lesart; Träger der Re-Evaluierung nur im Plan |
| V-3 | LOW | Die Notiz `fällig: Abstand, Aufbewahrungsverfahren, Restore, Löschlauf, compromisedFrom eines Schlüssels` steht über `W->>A: runDue AUDIT_CHECKPOINT`; die Prosa darunter und der Plan sagen es genauer: der Prüfpunkt nach `compromisedFrom` entsteht durch das Lesen von `keys` (`SPEC-458` Nr. 3), der nach einem Restore „sofort“ in `AuditRecovery.recordRestore` mit `gap` (`SPEC-222` Nr. 5 (d)), nicht über `runDue`. Das Diagramm zeigt `runDue` als einzigen Auslöser. `SPEC-222` Nr. 3 selbst führt „nach einem Restore“ in der Fälligkeit, `SPEC-486` nennt „fälliger Prüfpunkt (Nr. 3)“; die Notiz folgt also dem Wortlaut von Nr. 3 und ist nicht falsch, aber weiter als der Weg, den Nr. 5 (d) beschreibt (Rest von F-5 des Reviews). | `SPEC-222` Nr. 3 und Nr. 5 (d), `SPEC-458` Nr. 3, `SPEC-486` | `spec/architecture.md` · „fällig: Abstand, Aufbewahrungsverfahren, Restore, Löschlauf, compromisedFrom eines Schlüssels“ | ja (Lesen) | Beschriftung weiter als die Festlegung |
| V-4 | LOW | `docs/user/ziele-und-quellen.md`: „`INVENTORY_RUN_ACTIVE` … Lauf läuft bereits, auch einer, dessen Worker abbrach, bis der nächste Aufruf ihn von vorn beginnt“. Mit dem Neubeginn ist der Lauf wieder `RUNNING` und jede Anforderung bleibt `INVENTORY_RUN_ACTIVE`, bis `COMPLETED` oder `FAILED` (`SPEC-363` Nr. 2); „bis“ liest sich wie das Ende der Abweisung. Die Doku sagt weder, dass ein Lauf, der den Worker jedes Mal abstürzen lässt, so bleibt, noch was ihn beendet (Entfernen des Ziels, Restore; die Seite nennt beides an anderer Stelle, Zeile 281). | `SPEC-363` Nr. 2; Hard Rule „allein/nur/immer/ohne“ gegen die tragende Stelle (seit slice-124) | `docs/user/ziele-und-quellen.md` · „bis der nächste Aufruf ihn von vorn beginnt“ | ja (Lesen) | Anwenderdoku enger als die Zusage |
| V-5 | LOW | `BES-E2E-014` nennt „erster Fall: Neustart … zweiter Fall: zwei Prozesse rufen `runDue` … für den verwaisten Lauf“. Der erste Fall endet mit `COMPLETED`; der zweite braucht wieder einen verwaisten Lauf, der Aufbau sagt nicht, dass beide Fälle je vom Abbruch ausgehen (frischer Aufbau je Fall). | `SPEC-363` Nr. 2 | `spec/specification.md` Zeile 17315 · „erster Fall … zweiter Fall“ | ja (Lesen) | Aufbau nicht eindeutig (Reihenfolge der Fälle) |
| I-1 | INFO | Zweitleser: siehe Vorbehalt. `b6a7f469`, `9ad09c1e`, `f717ce1e` und `b8d9b8d0` waren vor dieser Verifikation ungelesen; gelesen sind die Hunks aller vier gegen die Stellen. | `modul-03-spec.md` §Ziel-Form: Spezifikation | — | nein | Spec-Commit ohne zweiten Leser (sechstes Auftreten) |
| I-2 | INFO | Mermaid ist nicht gerendert; die Prüfung von Hand ist belegt (Läufe oben). | `harness/README.md` §Sensors | `spec/architecture.md` | nein | Diagramm nicht gerendert |
| I-3 | INFO | `SPEC-531` Nr. 1: „Die Lease nach `SPEC-486` Nr. 1 gilt für die Aufträge der Warteschlange, nicht für `InventoryRun`“. `SPEC-486` Nr. 1 gilt für alle Arbeiten, auch Zeilen und Läufe, die keine Aufträge sind (`EVENT_PROCESSING`, `SOURCE_RUN`); „Aufträge der Warteschlange“ grenzt enger ab, als die Stelle es tut. Die Wirkung (ein Bericht) ist belegt. | `SPEC-486` Nr. 1, `SPEC-531` Nr. 1 | `spec/specification.md` Zeile 9437 | ja (Lesen) | — |
| I-4 | INFO | `SEC-97` und `E2E-053` nennen „Haltepunkt“ bzw. „hält die Fehlerinjektion die Wiederholung an“ mit Verweis auf `SPEC-087`; dort steht „Fault Injection … reproduzierbar und vom Test orchestriert“, der Begriff Haltepunkt nicht (so schon `E2E-051`). `TEST_DEADLINE_BUDGET` existiert (`SPEC-175`, 60 s, für Security-Tests); ein hängender Append endet nach `SPEC-087` als `ERROR`, nicht `PASS`. | `SPEC-087`, `SPEC-175` | `spec/specification.md` · `SEC-97` | ja | — |
| I-5 | INFO | Nicht erneut gelesen in diesem Lauf, übernommen aus dem Review: `SPEC-041` g), `SPEC-386` Nr. 6, `SPEC-440` Nr. 6 g), `SPEC-239` Nr. 7 b), `SPEC-366` Nr. 3, `SPEC-314`, `SPEC-315`. Selbst gegen die Stelle gelesen: `SPEC-005` Nr. 4, `SPEC-222`, `SPEC-458`, `SPEC-236` Nr. 7, `SPEC-241` Nr. 2 a) und b), `SPEC-312` Nr. 2 bis Nr. 4 und Nr. 7, `SPEC-363` Nr. 2 und Nr. 3, `SPEC-531` Nr. 1, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, `SPEC-441` Nr. 6 und die Vertragsfälle, [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a). | — | — | nein | — |

## Negativbefunde (geprüft, ohne Befund)

| Gegenstand | Ergebnis |
|---|---|
| Aktivierung: Nachrichten gegen `SPEC-005` Nr. 4 und Nr. 6, [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4; Notiz zur Reihenfolge | ohne Befund |
| Prüfpunkt: Sperre je Versuch gegen `SPEC-222` Nr. 2 d) und Nr. 3 (Sperre bis zum Commit des Versuchs, zwischen Versuchen keine) | ohne Befund (V-3 betrifft nur die Notiz zum Auslöser) |
| Schlüsselwechsel: Rangfolge der drei Ausgänge, Siegelzeile vor den Läufen, `PSEUDONYM_KEY_CHANGE` je Änderung | ohne Befund |
| Bestandsaufnahme: Kanten gegen das Zustandsdiagramm des Laufs, Restore und Entfernen des Ziels stehen dort | ohne Befund |
| Rezertifizierung rA und rB: Beschriftungen gegen `SPEC-312` und die Zustandsdiagramme von `slice-090`; „Fristende oder Restore“ ohne Kante, mit Notiz | ohne Befund |
| [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 „je betroffenem Typ“ gegen [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Beschreibung und Kriterien) | kein Satz des Lastenhefts berührt, ohne Befund |
| `SEC-97`: Aufbau herstellbar (Append in der Pause), Orakel prüfbar (Append innerhalb `TEST_DEADLINE_BUDGET`, sonst `ERROR`) | ohne Befund |
| `PERS-CT-12`: Eindeutigkeit je `(packageId, sequence, typeId)`, `updateActivation` mit veralteter und passender `version`, `openActivations` | ohne Befund |
| Plan-Kopf gegen Diff (Spec-Stellen, Historie, Rückverfolgung) und DoD gegen „Ausdrücklich NICHT“ | ohne Befund |
| Decken-Regel (`AGENTS.md` §3.4): Wellen, Slices, ADR, Hash in Sicht und Spezifikation (grep über die Zeilen der Diffs) | 0 Treffer, ohne Befund |
| Neue Anforderung unter `ARC-*` oder `SPEC-*` („muss“, „darf nicht“, „soll“) in den Zusätzen der Sicht | 0 Treffer, ohne Befund |
| Frische-Marker der Sicht `2026-12-03`; keine Historie in der Sicht; Historie der Spezifikation: drei Zeilen angehängt, keine geändert | ohne Befund |
| Commit-Messages (`LH-*` und `slice-092`, keine `SPEC-*`/`ARC-*`), Moves rein (`a1233f37`, `0daae859`), Hard Rules §3.1 bis §3.8 | ohne Befund |
| Anwenderdoku gegen [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4: „ein Typ ohne neue oder geänderte Regel erhält keinen“, „die Aktivierung wartet auf keinen“ | ohne Befund |
| Giftlauf-Grenze benannt | ja: `SPEC-363` Nr. 2, Historie der Spezifikation, Plan §6 (Träger und Lesart: V-2) |

## Summary

0 HIGH, 2 MEDIUM, 3 LOW, 5 INFO. Alle drei Liefer-Punkte sind im Text erfüllt, die zwölf Funde des Reviews sind
eingearbeitet (F-4, F-5, F-6 zur Hälfte), `make docs-check-host` und `make gates` grün, Durchstiche entfallen (nur
Markdown). Vor der Closure: V-1 (Aufbau und Orakel von `E2E-053` an eine Gruppengröße oder Reihenfolge binden, die die
Spezifikation nennt) und V-2 (Lesart zu
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) in die
Closure-Notiz, Frage an den Operator, Träger der Re-Evaluierung außerhalb des Plans). Die DoD-Kästchen setzt der
Planner; Closure-Notiz, Register und Paarungen bleiben offen. Ein unabhängiger Zweitleser der Spec-Commits fehlt.
