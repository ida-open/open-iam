# Slice slice-290: Grenzen der Auswertung einstellen und überall durchsetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) · Träger des Nachweises in der
Basiskomposition zu
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary
und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt). Den kompositionsübergreifenden Nachweis trägt
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)

**Berührte Spec-Stellen:** `SPEC-006` · `SPEC-043` · `SPEC-047` · `SPEC-120` · `SPEC-127` · `SPEC-172` bis `SPEC-174` ·
`SPEC-208` · `SPEC-128` · `SPEC-385` Nr. 6 · `SPEC-386` Nr. 4 f) und Nr. 5 · `SPEC-388` Nr. 1 d) · `SPEC-428` Nr. 3 a) ·
`SPEC-457` Nr. 2 · `SPEC-460` Nr. 11 · `SPEC-057` (`SEC-05`) — im Slice nicht geändert; der Text des Architects geht
vorher auf `main` (§4). Träger von `SPEC-047` und `SPEC-173` nach
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md) (Klasse Produkt).

**Verantwortlich:** Codex (slice-290)

**Autor:** Codex. **Datum:** 2026-12-09; Einstieg und Matrix neu am 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die fünf Grenzen einer Auswertung sind in der Basiskomposition einstellbar und gelten an jeder Auswertung:
Validierung am Objekt, Neuberechnung, Prozessschritt, Vorschau und Lesen der Relationspfade. Ein Prozessschritt hat
dabei ein Budget für alle seine Felder. `maxDuration` bricht mit `EVALUATION_TIMEOUT` ab.

**Fehler im Bestand:** Das ist allein ein Fehler im Code gegen `SPEC-460` Nr. 11; die Spezifikation ändert sich
dafür nicht. Heute bekommt ein Prozessschritt je Feld ein neues Budget (`ProcessStepEvaluation.kt` ruft
`Evaluator.evaluateStep` je Feld). Nach dieser Stelle ist der Schritt mit allen Ausdrücken eine Auswertung. Ein
Befehl mit mehreren Feldern überschreitet `maxSteps` und `maxInputBytes` deshalb um das Vielfache, ohne abzubrechen.
Dieser Slice behebt das (G4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `BusinessLogicRuntime.evaluate` und `validate` — sie gibt es noch nicht;
  [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
  übernimmt die Einstellungen beim Bau.
- Verhalten der Worker nach `java.lang.Error` — es trägt
  [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- Nicht `TimedOut` an Aufrufern der Vorschau, die es noch nicht gibt: die Prüfung nach `SPEC-404` trägt
  [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md), die nach `SPEC-648` Nr. 7
  [slice-539](../open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md).
- Nicht das Entscheidungsmodell: Es ist noch nicht gebaut; dass es bei 32 bleibt, belegt
  [slice-539](../open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md)
  (D-6).
- Nicht der Vergleich zweier Kompositionen —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Grenzen:** Die eingestellten Grenzen gelten an jeder Auswertung, je Prozessschritt einmal (G1 bis G8, K1, K2).
- [x] **Laufzeit:** `maxDuration` bricht ohne Teilzustand ab, und das Lesen zählt nicht mit (T1 bis T5).
- [x] **Nachweis:** SEC-05 (a) bis (f) läuft in `make e2e-embedded` (S1 bis S6). Fixture, Einstellungen und
  Ergebnisse stehen für den Vergleich in
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) bereit.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [x] Der Bericht der Basiskomposition ordnet die bestätigten Grenzen und den Fehlerausgang der Teilprüfung von
      [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
      Boundary und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) zu. Die
      Basisfälle tragen
      die geprüften SPEC-Stellen als Tags. Für `SPEC-047` und `SPEC-173` weist die erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      je mindestens einen bestandenen Fall aus, der ihren Wortlaut prüft. Die LH-Tags für den vollständigen
      Paritätsnachweis und dessen Matrixbeleg entstehen mit dem Vergleich in 512.
- [x] Die Betriebsdokumentation nennt die fünf Einstellungen mit Vorgabe, zulässigem Bereich und Folge einer
      Überschreitung. Zum Senken von `maxDepth` sagt sie: Aufträge in `QUARANTINED` brauchen eine Wiederaufnahme, bis
      dahin bleibt der bisherige Wert; Prozesse in `FAILED` bleiben beendet, und ein Entzug, den sie bewirken sollten,
      kann ausbleiben (`SPEC-043` e) (1)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `EngineLimits.kt`, `RulePackageDepth.kt` | neu | gemeinsame Grenzen je Lauf, Tiefe je Regel und Prozessschritt |
| `RuleStands.kt`, `ObjectValidations.kt`, `ValidationReads.kt`, `PackageContentReader.kt` | update | Grenzen beim Laden, bei der Aktivierung und beim Auswerten |
| `TenantModelPolicy.kt`, `ModelEvaluation.kt`, `ModelPackageReader.kt`, `MutationCondition.kt` | update | Wertgrenze für Modell und Vergleich |
| `Evaluator.kt` (`blf-engine`) | update | Budget aus Einstellungen, Laufzeit, Eingabe einmal je Auswertung |
| `ValidationRules.kt`, `RecalculationPreparation.kt`, `RuleGraphCalculationPreview.kt`, `RelationExpressionReads.kt` | update | Einstellungen je Weg |
| `ProcessStepEvaluation.kt` | update | ein Budget je Schritt; behebt den Fehler im Bestand (§1) |
| `RulePackageReader` in `RulePackage.kt` (`blf-model`), `RulePackageCatalog.kt` (`blf-catalog`) | update | eingestellte Tiefe bei Übergabe und Aktivierung, 32 beim Laden; Logeintrag |
| `ExpressionValues.kt` (`blf-policy`) | update | eingestellte Wertgrenze |
| `CalculatedValuePreview.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | Ergebnis `TimedOut` |
| `ModelRightsChangeGuard.kt`, `MutationModelComparison.kt` (`blf-policy`) | update | `TimedOut` wird `POLICY_UNAVAILABLE` |
| `CalculatedValuePreviewContract.kt`, `MemoryPreview.kt` (`blf-testing`) | update | Testkit und Double |
| `Basiskomposition.kt`, `BlfModelComposition.kt` | update | fünf Einstellungen, Prüfung beim Start |
| `EvaluatorTest.kt`, `RelationEvaluationBudgetTest.kt`; neue Klasse für G1 bis T5 | update / neu | Stufe Unit |
| neue Klasse zu SEC-05 unter `referenzanwendung/src/durchstich/` | neu | Stufe E2E |
| `docs/user/regelpakete.md` (Absatz „Grenzen“) | update | nennt heute 32 als feste Grenze |
| `docs/user/`, `tools/repo/process-proof/soll.tsv`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, Matrix, Stempel | update | Folgen |

**Größe:** rund 13 Hauptdateien, 21 Zellen, drei Liefer-Punkte.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | je Weg (Validierung, Neuberechnung, Prozessschritt, Vorschau, Relationspfad) eine eingestellte, kleinere Grenze `maxSteps` | Validierung, Neuberechnung, Prozessschritt und Relationspfad brechen mit `limit = maxSteps` ab. Die Vorschau behält nach `SPEC-386` Nr. 4 f) den gespeicherten Wert. | Unit | ein Weg nimmt die Vorgabe |
| G2 | `maxSteps`, `maxInputBytes`, `maxValueBytes` je genau an der Grenze und eins darüber | Abschluss; Abbruch mit dem eigenen `limit` | Unit | Grenze um eins verschoben; falsches `limit` |
| G3 | `maxDepth` unter die Tiefe eines Ausdrucks gesenkt, je Regel und Prozessdefinition: aktiver Stand; Übergabe eines solchen Pakets; Aktivierung eines vor dem Senken übergebenen | Laden gelingt, Auswertung bricht mit `limit = maxDepth` ab; Übergabe und Aktivierung weisen je ab | Unit | Laden weist ab; Auswertung nimmt 32; allein die Übergabe prüft |
| G4 | Schritt mit mehreren Befehlsfeldern, einmal in Summe über `maxSteps`, einmal mit zwei einzeln zulässigen Relationspfaden in Summe über `maxInputBytes`; Ausgangsobjekt passt einmal, aber nicht dreimal in die Eingabe | die ersten beiden brechen ab; der dritte schließt ab | Unit | Budget je Feld; Objekt je Feld gezählt |
| G5 | Zwei gültige Berechnungsregeln mit verschiedenen Zielattributen am selben Objekt in einem Lauf. Jede liegt für sich unter `maxSteps`, die Summe darüber. | Beide schließen ab und schreiben ihren jeweiligen Wert. | Unit | gemeinsames Schrittbudget für beide Regeln am Objekt |
| G6 | eingestellte Wertgrenze an einer Policy-Bedingung; eigener Lauf: `maxDepth` gesenkt, Bedingung des Berechtigungsmodells tiefer als der eingestellte Wert, höchstens 32 | Abbruch nach `SPEC-385` Nr. 6 mit dem eingestellten Wert; die tiefere Bedingung wird übergeben, geladen und ausgewertet | Unit | Policy nimmt die Vorgabe; Übergabe oder Auswertung des Modells nimmt den eingestellten Wert |
| G7 | Ein Replikat lädt einen Stand mit zwei Regeln mit je einem zu tiefen Ausdruck und einem Prozessschritt mit zwei verschieden tiefen Ausdrücken über `maxDepth`. Der weniger tiefe steht zuerst. Mehrere Auswertungen, Neustart mit erneutem Laden und Gegenprobe ohne Überschreitung. | Beim ersten Laden drei WARN-Einträge mit Feldern nach `SPEC-128`, je Regel und Schritt einer. Beim Schritt nennt `depth` die größere Tiefe. Ausdruck und Wert fehlen. Wiederholte Auswertung erzeugt keinen weiteren Eintrag, Neustart erneut drei, Gegenprobe keinen. | Unit | kein Eintrag, je Auswertung, je Ausdruck, je Stand, erste statt größter Tiefe, Ausdruck oder Wert im Eintrag |
| G8 | Änderung am Ende eines Relationspfads, der länger ist als das gesenkte `maxDepth` | Der Auftrag am abhängigen Objekt entsteht und scheitert sichtbar mit `limit = maxDepth`; kein Wert | Unit | Suche der Abhängigen endet bei `maxDepth`, es entsteht kein Auftrag |
| K1 | keine Einstellung; alle fünf eingestellt | Vorgaben nach `SPEC-006`, `SPEC-172` bis `SPEC-174`, `SPEC-208`; die eingestellten Werte | Unit | ein Wert wird nicht durchgereicht |
| K2 | je Grenze null und negativ; `maxDepth` 33; Gegenprobe `maxDepth` 1 und 32 | die Initialisierung scheitert mit `INSTALLATION_CONFIGURATION_INVALID` und dem Namen der Grenze in `parameter`; die Gegenprobe startet | Unit | unzulässiger Wert gilt; `parameter` fehlt oder nennt eine andere Grenze |
| T1 | gestellte monotone Uhr genau an und nach `maxDuration` | Abschluss; `EVALUATION_TIMEOUT` ohne `limit` | Unit | Wanduhr; Abbruch an der Grenze |
| T2 | Neuberechnung mit `EVALUATION_TIMEOUT` | ein gezählter Versuch, kein Wert, kein Ereignis | Unit | Wert wird geschrieben; Versuch zählt nicht |
| T3 | Prozessschritt mit `EVALUATION_TIMEOUT` | Ausgang nach `SPEC-457` Nr. 2, keine Wirkung | Unit | Schritt gilt als erledigt |
| T4 | Vorschau mit `EVALUATION_TIMEOUT`, an ihr selbst und an jedem gebauten Aufrufer; Gegenprobe `EVALUATION_ERROR` | `TimedOut`, die Prüfung endet mit `POLICY_UNAVAILABLE`, und die Änderung entsteht nicht; Gegenprobe: bisheriger Wert | Unit | bisheriger Wert auch beim ersten; ein Aufrufer behandelt `TimedOut` als „kein Vorteil“ |
| T5 | Lesen eines Relationspfads und der Gleichheitsformen dauert länger als `maxDuration` | kein Abbruch: Lesen zählt nicht | Unit | Uhr läuft beim Lesen |
| S1 | SEC-05 (a): Validierung am Schreiben eines Objekts über `maxSteps`; über einem nach der Aktivierung gesenkten `maxDepth` | Fehler mit dem jeweiligen `limit`; Objekt, Version und Outbox gleich | E2E | Objekt wird trotz Abbruch geschrieben |
| S2 | SEC-05 (b): Kette aus 16 Verdopplungen auf 1 KiB, `maxInputBytes` 4 MiB, sonst Vorgaben | Abbruch mit `limit = maxValueBytes` an der elften Ebene; die Werte der Ebenen 1 bis 10 bleiben, ab der elften entsteht weder Wert noch Ereignis | E2E | Wertgrenze fehlt; der Abbruch nimmt frühere Ebenen zurück; Ereignis der elften Ebene |
| S3 | SEC-05 (c): Objekt über `maxInputBytes`, zweimal derselbe Aufruf | beide Male `limit = maxInputBytes`, Objekt und Outbox gleich | E2E | Eingabe wird nicht gezählt |
| S4 | SEC-05 (d) mit gestellter Uhr in der Basiskomposition | `EVALUATION_TIMEOUT` ohne Teilzustand | E2E | wie T1 |
| S5 | SEC-05 (e): je eine Regel mit genau `maxSteps`, genau `maxDepth`, einer Eingabe von genau `maxInputBytes`, einem Wert von genau `maxValueBytes` | jede schließt ab und schreibt ihren Wert | E2E | Abbruch schon an der Grenze |
| S6 | SEC-05 (f): Entwurf mit direktem und mit transitivem Selbstbezug; Pfad über Relationen A, B, A; Pfad länger als ein nach der Aktivierung gesenktes `maxDepth` | `RULE_CYCLE_DETECTED`, aktiver Stand bleibt; Ergebnis des Pfads; `limit = maxDepth` ohne Teilmutation | E2E | allein der direkte Selbstbezug wird erkannt; der Pfad bricht am wiederholten Objekt ab; Pfadschritte zählen nicht |

**Lesewege T5:** Die Pfadprobe stellt die Uhr am Relationsspeicher vor. Für die Gleichheitsformen liest der
Testadapter beim Öffnen der Vorschau eine Form aus der Lesesicht. Die Rechenzeit beginnt nach dieser Vorbereitung.
Der direkte Leseweg der pseudonymisierten Operanden von `validate` und `evaluate` gehört zu
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), E9.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-043` a), b) | G2; Größen je Datentyp gebaut (`EvaluatorTest`) |
| `SPEC-043` c) | S1 bis S3, S5; Vergleich zweier Kompositionen: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SPEC-043` d), `SPEC-120`, `SPEC-173` | T1 bis T5, S4 |
| `SPEC-043` e), `SPEC-006` | G3, K2 |
| `SPEC-043` e) (1) / (2), `SPEC-128` / (3) | G3, Betriebsdokumentation nach §2 / G7 / G6; Entscheidungsmodell: Ausnahme, [slice-539](../open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md), D-6 |
| [`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation): Suche der Abhängigen bis `MAX_EXPRESSION_DEPTH` | G8 |
| `SPEC-043` f), `SPEC-047`; frühere Ergebnisse bleiben | G1 bis G5, S1 bis S3; S2 |
| `SPEC-043` g), `SPEC-127`, `SPEC-172` bis `SPEC-174`, `SPEC-208`; `SPEC-428` Nr. 3 a) | K1, K2; K2 |
| `SPEC-043` h), `SPEC-385` Nr. 6 | G6 |
| `SPEC-460` Nr. 11 | G4, G5 |
| `SPEC-388` Nr. 1 d), `SPEC-386` Nr. 4 f) und Nr. 5 zu `EVALUATION_TIMEOUT` | T4; `SPEC-404`: Ausnahme, [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md); `SPEC-648` Nr. 7: Ausnahme, [slice-539](../open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) |
| SEC-05 (a) bis (f), Basiskomposition | S1 bis S6; weitere Komposition: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `BusinessLogicRuntime.validate` und `evaluate` | Ausnahme: [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), Zelle B1; liegt er früher in `done/`, ist der Port ein weiterer Weg in G1 |
| DoD Grenzen / Laufzeit / Nachweis | G1 bis G8, K1, K2 / T1 bis T5 / S1 bis S6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle:

1. [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
   `main`; er ändert `Evaluator.kt`, `RelationExpressionReads.kt`, `RuleGraphCalculationPreview.kt` und
   `RecalculationPreparation.kt`.
2. Der Text zu `SPEC-043` e) bis g), `SPEC-006`, `SPEC-128`, `SPEC-386` Nr. 4 f) und Nr. 5, `SPEC-388` Nr. 1 d),
   `SPEC-460` Nr. 11, `SPEC-648` Nr. 7 e) und `SEC-05` (a), (b) und (f) liegt auf `main`; der Nutzer hat ihn am
   2026-12-25 angenommen.
3. Kein Zweig eines Slice in `in-progress/` ändert gegenüber `main` eine Hauptdatei aus §3
   (`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3.

Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Berührung:** [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
[slice-312](../done/slice-312-produktive-prozessausdruecke-anbinden.md),
[slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md),
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md),
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md),
[slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) und
[slice-789](../done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)
ändern dieselben Auswertungsdateien,
[slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) und ebenfalls slice-789
`ModelRightsChangeGuard.kt`, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md),
[slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) und
[slice-738](../done/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) `RulePackage.kt`,
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
[slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) und
[slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) die Kompositionen. `TimedOut` nennt die
ausgewerteten Regeln, sobald slice-789 das für die übrigen Ergebnisse der Vorschau baut; wer von beiden als Zweiter
baut, zieht das Feld nach. Keiner ist Vorgänger; keiner
läuft daneben an denselben Dateien.
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) ist kein
Vorgänger.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Laufzeit (T1 bis T5, S4) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Startbedingung erweist sich als nicht erfüllt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine frühzeitige Zeitüberschreitung in einem Paritätslauf muss als Ausführungsfehler erkennbar bleiben — **Ausgang:**
  weiter offen, geht an [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md),
  der die
  Paritätsläufe fährt.
- Ein Budget je Schritt kann einen Prozess abbrechen, der heute durchläuft (G4) — **Ausgang:** eingetreten.
  G4 belegt den Abbruch bei gemeinsam überschrittenem Budget. Die Betriebsdokumentation nennt die Folge.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**2026-12-27** · Im [Review](../../../reviews/2026-12-27-slice-290.md) fanden sich zwei mittlere Befunde.
`40bc52332` ergänzt die Einzelproben zu G4 und den Grenznamen bei der Neuberechnung in G1.
Bei der Vorschau gilt der gespeicherte Ersatzwert. Die [Nachschau](../../../reviews/2026-12-27-slice-290-nachschau.md)
bestätigt beide Korrekturen. [Verifikation](../../../reviews/2026-12-27-slice-290-verifikation.md) und
[Validierung](../../../reviews/2026-12-27-slice-290-validierung.md) liegen vor. Die Validierung stützt sich auf die
vier bestandenen Fälle in der Basiskomposition mit PostgreSQL.

**Läufe** · Der Vorlauf auf `28803d18d` endete mit Exit 0. Nach der Korrektur bestanden `make gates` und
`make spec-abdeckung` sowie alle fünf Einheiten von `make integration-test`. Auf `1c0316e84` liefen nacheinander
`make e2e-embedded`, `make keycloak-e2e-embedded` und `make stempel-check` mit jeweils Exit 0.
Auf `main` endete `make gates` mit Exit 0.

Der ergänzende Lauf von `make e2e-report` endete mit Exit 2. Die Erzeugung der Abdeckung änderte die Matrix
gegenüber `1c0316e84` vor der Auswertung. Die Matrix nennt 4 349 Fälle mit Kennung und null Befunde.
Die separate Auswertung nennt 373 Befunde, darunter vier Fälle ohne Szenariokennung aus diesem Slice.
Für `SPEC-047` führt sie einen Fall, für `SPEC-173` zwei. Den Paritätsnachweis übernimmt slice-512.

**Lerneintrag** · Für eine Summengrenze muss jeder Summand am selben Limit einzeln durchlaufen.
G4 lässt jetzt beide Relationspfade einzeln zu und bricht beim gemeinsamen Lesen ab.
G1 prüft den Grenznamen dort, wo der Aufrufer ihn erhält. Die Vorschau prüft den gespeicherten Wert.

**Register** · Der geplante Aufbau einer Berechnungsregel mit Bedingung und Wert scheitert an der Grammatik
von `SPEC-461` Nr. 1 bis 4. G5 trennt die Budgets zweier Regeln am selben Objekt, G4 bündelt die Felder eines
Schritts. G7 prüft zwei Tiefen am Schritt.
[Beleg](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-290.md) zu
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`. Bei `BEO-ALL/verhalten-erst-im-ganzen-weg` zeigte sich keine
zusätzliche Wechselwirkung der Worker. Die drei Paarungen prüft die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-policy`,
`blf-model`, `blf-catalog` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/verhalten-erst-im-ganzen-weg`,
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`.

Alle berührten Sub-Areas GF.
