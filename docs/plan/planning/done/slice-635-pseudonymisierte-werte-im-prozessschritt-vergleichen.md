# Slice slice-635: Pseudonymisierte Werte im Prozessschritt vergleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln, c)) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 1, 3 und 6)

**Berührte Spec-Stellen:** `SPEC-238` Nr. 1 d) und f) · `SPEC-401` Nr. 1 und Nr. 4 · `SPEC-457` Nr. 2 und Nr. 5 a) ·
`SPEC-124` · `SPEC-441` Nr. 2 e) · `SPEC-460` Nr. 5 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-635)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozessschritt vergleicht pseudonymisierte Werte wie eine Regel. Das gilt für alle vier Wege: das
gespeicherte Objekt, beide Kandidaten, die beobachtete Auswertung und die erneute Auswertung gespeicherter Eingaben. Das
gilt auch für den Wert der Version, die den Prozess ausgelöst hat: Das Ergebnis hängt nicht davon ab, wann der Schritt
läuft. Prozessfelder und Entscheidungsregeln dürfen den Vergleich über Relationspfade nennen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein neuer Vergleich — er steht seit
  [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) an
  einer Stelle;
  dieser Slice bindet ihn an die Auswertung des Schritts.
- Keine Wiederholung und kein Zähler —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
  baut sie;
  hier prüft ein Fall den Code bis zum Prozesskern.
- Kein `result` und keine Eingaben daraus —
  [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md). Keine
  Wirkung `REQUEST_ACTION` — [slice-303](../in-progress/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Auswertung:** `EVALUATE_RULE` und `APPLY_COMMAND` vergleichen über Gleichheitsformen, für das gespeicherte
      Objekt und für beide Kandidaten und für gespeicherte Eingaben, auch mit dem Wert einer früheren Version.
- [x] **Übergabe:** `exists`, `isNull` und `eq`/`ne` desselben Attributs sind auch über Relationspfade im `when` von
      `DECIDE` und in Feldern von `APPLY_COMMAND` zulässig; ein anderer Gebrauch endet wie bei
      [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | Vergleich je Weg, eine Sicht je `work` |
| `Evaluator.kt`, `ProtectedEquality.kt`, `ProcessEqualityViews.kt` in `blf-engine` | update / neu | Vergleich in Schritt, Kandidat und gespeichertem Feld. Die Basiskomposition bindet die Sicht an die Arbeit des Prozesskerns. P7 prüft auch die Transaktionsidentität und das Ende nach Abbruch |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | Sperre des Pfads in Prozessfeldern und `when` ersetzen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Quelle an die Auswertung des Schritts |
| `RuleCheckerRelationspfadTest.kt` | update | Ausdruckspfad bei unmittelbarer Ausgabe des Pfadwerts |
| `PseudonymizedAttributeUseTest.kt` (`blf-rules`) | update | T1, T2; U5 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) wechselt |
| `ProcessEqualityTest.kt` in `blf-testing` | neu | P1 bis P4, P6 bis P9 direkt, am Pfad und mit gespeicherten Eingaben. Dieselbe Klasse prüft Beobachtungen und Urheber. |
| `ProcessPseudonymKernelWorld.kt`, `ProcessEqualityKernelTest.kt` in `blf-testing` | update / neu | P5, P8, P9 am Prozesskern |
| `TabellenSql.kt` in `referenzanwendung` | update | C1 liest für die Standwahl mit dem JDBC-Doppel das geschlossene Versionsintervall. |
| Kompositionsklasse aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) (`referenzanwendung/src/test/`) | update | C1 |
| Testaufbauten, die `ProcessStepEvaluation` erzeugen | update | neuer Parameter |
| `tools/repo/process-proof/` | update | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/regelpakete.md` | update | Vergleiche in Prozessen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Kompositionsprobe.** Die Probe legt den Auslöser und dessen Versionsherkunft im registrierten Speicher an. Sie
übergibt die Ereignishülle an `ProcessKernel.start` und führt Übernahme und Schritt gegen das JDBC-Doppel aus. Die
aufzeichnende Quelle beantwortet die Formen der Werte und überlässt die Sicht auf übrige Daten dem PostgreSQL-Port.

**Prüfung der Sollform.** Die unabhängige JVM-Nachschau hat vor dem Fortschreiben die Instruktionen beider JDKs
gegen die Quelldifferenz und die bisherige Sollform gelesen. Je JDK weichen allein die gleichen beiden Körper in
`RuleChecker.kt` ab. In `attributeValueType` bleibt ein geschützter Pfad in der Validierung gesperrt mit dem Pfad
`.name`. Einzelpfade in Regelbedingungen und Befehlsfeldern erreichen die Prüfung der zulässigen Verwendung. In
`checkTyped` läuft die Berechnung über den Standardparameter des Ergebnistyps, die Maske 32 wählt `GENERAL`.
Beide Körper tragen in beiden JDKs dieselbe neue Form. Nur ihre beiden Zeilen in `tools/repo/process-proof/soll.tsv`
wechseln den Digest. Auswahl, Prüfschlüssel und JDK-Ergänzungen bleiben gebunden.
Nach dem Abgleich prüft `make process-proof-check` jede der 3955 Formen je JDK ohne Befund.

**Größe:** etwa 13 Kotlin-Dateien, davon rund 6 mit einer Zeile. **Gemeinsame Dateien:** `ProcessStepEvaluation.kt`
und `RuleChecker.kt` mit [slice-303](../in-progress/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) und
[slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md), die danach folgen.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | Zellen U1 bis U4 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) im `when` von `DECIDE` | zulässige angenommen, übrige `RULE_PACKAGE_REJECTED` | Unit | Sperre bleibt; Pfadlesung ungeprüft |
| T2 | dieselben in Feldern von `APPLY_COMMAND`: Feld `BOOLEAN` mit `eq` über Pfad; `if(eq(…), "x", "y")`; Wert selbst über Pfad, auch in `properties.*` | die ersten beiden angenommen, der Wert `PROCESS_DEFINITION_INVALID` mit Ausdruckspfad | Unit | nur Regeln werden geprüft; gleiches Zielattribut gilt als zulässig |
| P1 | O unter `k1` und `k2`, M nur unter `k1`; Schritt wertet die Ereignisversion aus, vor und nach einer Zwischenänderung von O | beide Male „gleich“ | Unit | Formen des geltenden statt des gelesenen Werts |
| P2 | P1 mit vernichtetem `k1`, Formen noch gespeichert und schon entfernt | jedes Mal `EVALUATION_ERROR` | Unit | nur die Form im Zustand; unlesbarer Schlüssel zählt |
| P3 | Auswertung des gespeicherten Objekts, des Kandidaten N und des Ausweichkandidaten, je direkte Position und Pfad | gleiches Ergebnis bei gleichem Wert; Lesungen und Urheber wie ohne Pseudonymisierung | Unit | ein Weg vergleicht noch die Form; Position des Kandidaten mit Formen des gespeicherten Objekts |
| P4 | O bzw. das Ziel des Pfads verschwindet zwischen dem Lesen des Werts und dem der Formen; Gegenprobe: Es fehlt schon beim Lesen | `CONFLICT` ohne Wirkung; Gegenprobe wie bisher | Unit | `EVALUATION_ERROR` oder „ungleich“ |
| P5 | `keys` fällt aus; beschädigte Form; danach behoben, mit dem echten Prozesskern | `PSEUDONYMIZATION_UNAVAILABLE`, kein Versuch gezählt, danach genau eine Wirkung | Unit | Code geht auf dem Weg zum Kern verloren und zählt als Versuch |
| P6 | V4 und V5 aus [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) je einmal im Schritt | fehlender Wert vor Fehler; `TOKENIZED` ohne Lesung | Unit | Weg umgeht den gemeinsamen Vergleich |
| P7 | aufzeichnende Quelle: beide Kandidaten und mehrere Felder in einem `work` | höchstens eine Sicht, allein `valueEqualityForms`, Mandant und Transaktion des Schritts | Unit | Sicht je Kandidat; eigene Transaktion |
| P8 | Audit, Log und Ergebnis des Schritts | weder Form noch `keyId` | Unit | Form in der Meldung |
| P9 | `evaluateRecorded`: Feld mit `eq` zwischen O und einem Pfadziel, beide aus gespeicherten früheren Versionen: (a) gleicher Klartext unter zwei Schlüsseln mit gemeinsamem lesbarem, (b) verschiedener, (c) kein gemeinsamer lesbarer Schlüssel, (d) `keys` fällt aus; je einmal bis zur Wahl im echten Prozesskern | (a) wahr, (b) falsch; (c) `EVALUATION_ERROR`, die Position ist offen; (d) `PSEUDONYMIZATION_UNAVAILABLE`, keine Wahl, kein Versuch gezählt | Unit | Weg vergleicht die Form im Zustand; Formen des geltenden Werts; Ausfall gilt als offen |
| C1 | gebaute Basiskomposition, ohne und mit `blf-policy`: `EVALUATE_RULE` und ein Feld von `APPLY_COMMAND` mit `eq` über einen Pfad; Schlüssel vernichtet, Formen gespeichert; Gegenprobe im selben Aufbau mit lesbarem Schlüssel | Versuch gezählt, keine Wirkung; Gegenprobe wirkt | Unit (`make test`) | Quelle ohne Dekorator; Quelle nicht übergeben |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1 vor a): jede Auswertung der Engine, auch im Prozessschritt | P3, P9 |
| a) Dekorator in der Komposition | C1 |
| c) Satz 1 und 2: gesetzter und vorgegebener Wert | Ausnahme: [slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md); [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) |
| c) Satz 3: Wert auf der Ereignisgrundlage | Ausnahme: [slice-787](../in-progress/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) (O6, O14); bis dahin ist ein solches Feld `EVALUATION_ERROR` und die Position offen, nie „ungleich“ |
| `SPEC-238` Nr. 1: gilt auch im Prozessschritt; Zulässigkeit mit `PROCESS_DEFINITION_INVALID` | T1, T2, P3 |
| d) Satz 2: frühere Version und Position eines Kandidaten | P1, P3 |
| d) Satz 3: Zwischenänderung macht den Vergleich weder anders noch unentscheidbar | P1 |
| d) Satz 4 bis 6: entscheidbar, solange ein gemeinsamer Schlüssel lesbar ist; Einführung eines Schlüssels | P1, P2 |
| d) letzter Satz: Objekt gelöscht ist `CONFLICT` | P4 |
| e), f): nicht entscheidbar; Ausfall; Wiederholung nach `SPEC-124` | P2, P5, P6 |
| a), b): Sicht, Mandant, Transaktion, keine Ausgabe | P7, P8 |
| `SPEC-457` Nr. 2: Fehler der Auswertung, `PSEUDONYMIZATION_UNAVAILABLE` ohne Versuch | P5 |
| `SPEC-457` Nr. 5 a): Vergleich eines Kandidatenwerts nach `SPEC-238` Nr. 1 d); fremder Mandant vor jedem Zugriff | P3; bestehender Fall |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile „frühere Version“ | P1, P2 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile „Prozesskern-Tests, Ausfall“ | [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); Verbindung P5 |
| `PSEUDO-E2E-023` | [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| DoD Auswertung / Übergabe | P1 bis P9, C1 / T1, T2 |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PseudonymizedAttributeUseTest` „der Vergleich am Pfad bleibt in Bedingungen und Befehlen gesperrt“ | `PseudonymizedAttributeUseTest` „einzelne Werte am Pfad sind in Entscheidung und Befehl zulaessig“ | `PseudonymizedAttributeUseTest` „der Vergleich am Pfad bleibt in Validierungen gesperrt“ · `PseudonymizedAttributeUseTest` „ein Pfad gibt weder fremde Attribute noch Sammlungen oder Ausdruecke frei“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
liegt in
`done/`;
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) ist
erfüllt. [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt
auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessStepEvaluation.kt` oder `Evaluator.kt` (Ort: Pläne in
`in-progress/`), namentlich [slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md) und
[slice-303](../in-progress/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md). Das
[Planreview](../../../reviews/2026-12-25-slice-635-plan-review.md) ist eingearbeitet. Der Nutzer hat den Bau nach Angabe
des Koordinators am 2026-12-25 freigegeben, nach slice-615 und slice-434.

**[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) darf daneben laufen:**
Beide geben in
`RuleChecker.kt` je eine eigene Art von Ausdruck frei und reichen in `Basiskomposition.kt` dieselbe Quelle an
verschiedene Klassen. Wer als Zweiter auf `main` geht, gleicht beide Stellen ab und erzeugt die Sollform neu.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Übergabe mit T1 und T2 folgt in einem eigenen Slice; bis dahin bleibt die
  Sperre.
- `in-progress` → `open` (blockiert): Der Kandidat trägt die Form der früheren Version nicht bis zum Vergleich.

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

- Die Urheber der Lesungen über Pfade
  ([slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)) könnten durch die
  Formlesung zusätzliche Stände nennen; **Ausgang entfallen.** P3 vergleicht die Urheber über beide Kandidaten
  und die Befehlsfelder mit den Lesungen ohne Pseudonymisierung. Die Formlesung fügt keinen Stand hinzu.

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

**Lieferung.** Der Prozesskern vergleicht die Formen der gelesenen Version. P9 belegt, dass eine Zwischenänderung
die Wahl beim zweiten Befehl aus den gespeicherten Eingaben bestehen lässt. T1 und T2 prüfen die erlaubten
Vergleiche und die Sperre für die Ausgabe eines geschützten Pfadwerts. C1 prüft die Quelle mit und ohne Policy.

[Code-Review](../../../reviews/2026-12-28-slice-635.md),
[Verifikation](../../../reviews/2026-12-28-slice-635-verifikation.md) und
[Validierung](../../../reviews/2026-12-28-slice-635-validierung.md) belegen T1, T2, P1 bis P9 und C1.
P7 prüft die übergebene Transaktion auf Identität und zählt die Sichten. Die Umkehr der Bedingung erzeugt
zusätzliche Sichten. Ihr bloßes Entfernen bleibt unbeobachtbar, weil `SPEC-441` Nr. 2 b) im selben Thread
eine zweite gleichzeitig gültige Transaktion ausschließt. Die persönliche Abnahme steht aus.

**Vor dem Review.** Auf `f428dc921` bestanden `make test process-proof-check` und `make gates spec-abdeckung`.
Beide JDKs meldeten je 3955 Formen ohne Befund. `make integration-test` bestand mit fünf Einheiten, drei davon
neu ausgeführt. `make spec-abdeckung stempel-check` bestätigte die Stempel. Auf dem sauberen Stand
`6bd1b5de2` mit diesen Stempeln bestand der zusätzliche Lauf von `make e2e-embedded` mit Exit 0 in 1312 Sekunden.

**Abschluss.** Auf `f44711a83` bestand `make gates spec-abdeckung stempel-check` mit gültigen Stempeln und
4517 Fällen mit Kennung bei null Befunden. Bis `ff07c187a` kam die Abschlussdokumentation von slice-737 hinzu.
Auf diesem Stand bestand `make gates` auf `main` mit Exit 0.

| Target | Commit | Exit | Laufzeit |
|---|---|---:|---|
| `make e2e-embedded` | `ff07c187a` | 0 | 22:19:58 bis 22:41:50, 1312 s |
| `make keycloak-e2e-embedded` | `ff07c187a` | 0 | 22:42:55 bis 22:45:29, 154 s |

Von 20 CPUs und 31 GiB RAM blieben zwei CPUs und 2 GiB reserviert. Je Target galten 300 % CPU, 3 GiB RAM,
kein Swap im Scope und 3600 Sekunden, für PostgreSQL 200 % und 1 GiB, für vier Archivdienste je 100 % und
512 MiB. Embedded lief parallel zu slice-646 auf `a71faa1e4` in getrennten Arbeitsbäumen mit eigenen
Gradle-Verzeichnissen und Compose-Projekten. Beide Profile zusammen belegten 18 CPUs und 12 GiB.
Keycloak lief allein mit zusätzlich 200 % und 1,5 GiB. Beide Compose-Projekte sind abgebaut.

**Beobachtung.** Für `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` liegt ein
[Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-635.md) vor.
Die Wellen-Closure von [wave-004-kern](../wave-004-kern.md) prüft T3 und die drei Paarungen.

**Steering-Loop.** Neuer Sensor in `ProcessEqualityTest`. Die aufzeichnende Quelle zählt Sichten über beide
Kandidaten und mehrere Felder hinweg. Nach Abbruch verlangt der nächste Versuch eine frische Sicht. So erkennt
der Test sowohl eine Sicht je Feld als auch die Wiederverwendung einer Sicht über die Transaktionsgrenze.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-rules`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
