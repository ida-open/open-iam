# Verifikations-Report: slice-433 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und die Hard Rules (`AGENTS.md` §3.7, §3.8)
zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Gefragt ist „Bauen wir es richtig?“, nicht
„das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report `2026-12-14-slice-433-review.md`). Es folgt
keine weitere Nachschau; Auflagen gehen als Liste an den Implementer.

**Gegenstand:** slice-433, Zweig `slice-433`, Kopf `c08772a4e`; `main` steht auf `15931fc72` und ist der
Merge-Base des Zweigs. Nacharbeit zum Review in `790355746`, `080703138`, `cbd6f1432`.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff, `spec/specification.md` `SPEC-387` Nr. 9 b) (4) (selbst gelesen). Läufe selbst
gefahren, Gradle unter `systemd-run --user --scope` mit `MemoryMax=8G` und `timeout`, nie zwei schwere Läufe zugleich;
vor den Läufen `free -g` (8 GB verfügbar) und `pgrep -ax make` (ein fremdes `make gates` aus slice-407). Kein
`make gates`, kein E2E-Target, kein Docker, kein Push, keine Änderung an Code oder Plan.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `git diff main...slice-433` ohne `docs` und `stempel` | vier Testdateien in `blf-policy` (495 Zeilen hinzu, 88 weg); kein `src/main`, keine Spezifikation, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, also kein E2E-Lauf |
| Review-Report `d36a68b92` gegen `c08772a4e`, ohne Link-Syntax und Umbrüche verglichen | gleich bis auf zwei Stellen: Backticks um die Lastenheft-Kennung im Eingangs-Kontext weg (jetzt verlinkt), Backticks um `slice-448` (totes Linkziel ersetzt); 6 Findings, Schweregrade (0 HIGH, 2 MEDIUM, 2 LOW, 2 INFO), Klassen und Verdikt unverändert |
| Dateigrößen der Testklassen (`wc -l`) | `ModelRuleReadingTest` 454, `ModelCaseReadingTest` 419, `ModelNeighbors` 246 Zeilen: unter 600 |
| Grundlauf Wegwerfkopie auf `c08772a4e`: `:blf-policy:cleanTest :blf-policy:test` über beide Klassen | grün, 11 + 17 Tests |
| `make docs-check-host` (4 GB, vor Anlage dieses Reports) | Exit 0, 2575 Dateien, 0 Befunde |
| `make umzugsbilanz` | PASS; Basis `15931fc72`; Fälle 2309 → 2310; bilanzpflichtig 0, Befunde 0 |
| `bash tools/repo/spec-abdeckung.sh` | Exit 0, 1244 Fälle, 0 Befunde; `docs/developer/spec-abdeckung.md` byte-gleich zur committeten (`git status` sauber) |
| `make stempel-check` im Arbeitsbaum | Exit 0, „Selbstprobe und Stempel gueltig“; **nennt** `integration-open-iam-connector-keycloak-jdk21` als „Stempel ungueltig“ (Befund 1) |
| dasselbe in `main` | gleiche Ausgabe, gleicher Hash: Vorbestand, nicht aus diesem Diff |
| `.harness/state/gates-passed.head` / `.diffsha` | Kopf `c08772a4e` und Hash des Arbeitsbaums stimmen mit dem jetzigen überein: Nachweis des Implementers gehört zum belegten Stand; `make gates` fuhr ich selbst nicht |

---

## Mutationsproben (eigener Lauf)

Wegwerfkopie `../open-iam-s433-ver` (`git worktree add --detach` auf `c08772a4e`, nur `src/main` mutiert, je Probe
zurückgesetzt, Kopie danach mit `git worktree remove` entfernt). Rot heißt: mindestens ein Fall rot.

| Probe | Änderung am Leser | Ergebnis | roter Fall |
|---|---|---|---|
| CbF1 | unbekannte Systemrolle nur mit Wert von `principalType` | rot | `Verweise auf Identitaeten lesen …` |
| Cb3 | Eintrag von `call.permissions` nur mit Wert von `time` | rot | `call liest kein anderes Feld des Pruefalls` |
| Cb2 | `principalType` nur mit Wert von `issuer` | rot | `Verweise auf Identitaeten lesen …` |
| N4 | `identityId` eines Principals nur mit Wert von `issuer` | rot | `Verweise auf Identitaeten lesen …` |
| M4 | `assignedTo` einer Rolle nur mit Wert von `permissions` | rot | `Verweise auf Identitaeten lesen …` |
| N6 | `call` nur mit Wert von `caseId` | rot | `call liest kein anderes Feld des Pruefalls` |
| Ca | `objectId` eines Objekts nur mit Wert von `typeId` | rot | `Werte eines Objekts …`, `Doppel und Enden …` |
| Ra | `permission` einer Regel nur mit Wert von `effect` | rot, sechs Fälle | wie Plan (sechs Fälle, F-5 des Reviews erledigt) |
| Rb | `path` einer Regel nur mit Wert von `effect` | rot, dieselben sechs Fälle | `Weg und Quelle der Regel lesen resource` u. a. |

Alle neun Farben stimmen mit der Mutationsliste in §3 überein. Der Reviewer fuhr N4, M4, Rb, Ca, Cb2 nicht nach; ich
schon, dazu Cb3 und CbF1 (F-1 des Reviews: jetzt rot).

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | §3: fünfter Stand, Zelle je Lese-Regel mit Nachbarfeld, Satztabelle | erfüllt | Zustandsraum, Nachbarn je Eintrag, Matrix R01 bis K02 und Stand 6 stehen vor den Fällen; gegen (4) gelesen (unten); die Satztabelle ist ein Absatz statt einer Tabelle (Hinweis A-3) |
| 2 | Fälle: Stand 5 für Regeln und Prüffall, je Zelle ein Fall, rot unter der Mutation | erfüllt | 35 + 33 `reading`-Aufrufe, jeder mit `Near.`-Nachbarn (Skript über beide Dateien: keiner ohne); neun Proben rot, auch N4, N6, M4 |
| 3 | `make gates` grün; E2E nur bei Auslöser | offen (Closure) | Nachweis des Implementers zum Kopf passt (Hash gleich); kein Auslöser im Diff: kein E2E |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-433-review.md`; Inhalt unverändert gegen `d36a68b92` |
| 5 | Doku-Update bei öffentlichem Vertrag | entfällt | nur Testquellen, Matrix (`SPEC-387` 45 → 46), Stempel, Plan, Review |
| 6 | Closure-Notiz mit Lerneintrag | offen (Closure) | §7 trägt den Platzhalter; Klassen des Reviews gehören hinein |
| 7 | Beobachtungs-Register fortgeschrieben | offen (Closure) | nichts unter `docs/plan/planning/observations/` im Diff |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | zwei Risiken: das erste entfallen (kein Fall zeigte (4) verletzt, `src/main` unberührt), das zweite entfallen (Helfer genügten) |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Closure) | gehört der Wellen-Closure |

---

## Plan gegen Code und Spec

- **Spec gelesen.** `SPEC-387` Nr. 9 b) (4) stimmt in den Ausnahmen mit §3 überein: `process` liest `resource`,
  `actions`, `permission`, `path`, `condition`, `target` (R23 bis R29); `target` liest je nach Punkt `effect`,
  `resource`, `typeId`, `relationTypes`; unter einem unzulässigen Feld wird nichts geprüft (Ausnahme 1); `attributes`
  und `relationTypes` lesen `resource` und `actions`, ihre Einträge allein `resource`; Doppel und Prüffall-Verweise
  wie die Zellen C01 bis C27.
- **`readByResource`.** Nur `proposed` (F-3 des Reviews erledigt); trägt der Wortlaut von (4) („`proposed`,
  `attributeId` … lesen den Typ der Ressource“). `attributeId` und `relationTypeId` sind keine Paarausnahme, weil sie
  im Fall der Anfrage eigene Zellen mit `typeId` als gelesenem Feld haben.
- **Listeneintrags-Nachbarn.** `Bad(…, entry = …)` und `Near.listed` liefern den Eintrag `[0]` neben dem Feld
  (`actions`, `path`, `systemRoles`, `permissions`, `owners`, `assignedTo`, `undetermined`, `call.permissions`);
  Stand 5 stellt ihn einzeln, Stand 6 paarweise. Ohne ihn überlebte CbF1; mit ihm ist sie rot.
- **Fall `call liest kein anderes Feld des Pruefalls`.** Prüft, was KDoc und Klassen-Tag sagen: `time` und
  `permissions` je allein, dann je neben `caseId`, `state`, `request`, `expected`, unbekanntem Feld, dem anderen Feld
  von `call`, dessen Eintrag und unbekanntem Feld von `call`. Die Erwartung sortiert nach `fieldPath`; bei null
  `ruleId` und einem Verstoß je Pfad gleich der Ordnung nach Nr. 10 c). Der zweite Prüffall (`otherCase`) fehlt hier;
  das KDoc nennt ihn nicht. Kein Fall prüft weniger als sein Tag.
- **KDocs (§3.7).** „sechs Stände“ in `assertReadings`, „die Stände aus [assertReadings]“ in beiden Klassen: stimmt
  mit der Schleife (vier Stände, je Nachbar, je Paar).
- **Abweichung „Schritt-Ansatz, kein Träger“.** Stimmt. Die offenen Slices 440, 442, 443, 444, 446, 448, 450 tragen
  `SPEC-387` Nr. 9 b) (4) nicht (`grep` nach `Nr. 9 b)`, `SPEC-387`, `Modellbericht`, `Ansatz`, `ModelRelations`):
  allein slice-448 nennt `SPEC-387` Nr. 9 b) (1) für `typeId` je Art, slice-377 berührt `ModelRelations` unter
  `SPEC-385`. Der Plan erfindet keine Nummer und sagt: die Closure legt den Architect-Slice an (F-2 des Reviews
  erledigt).
- **`src/main`.** Unverändert (null Pfade im Diff).

---

## Befunde und Auflagen

| ID | Art | Befund | Folge |
|---|---|---|---|
| V-1 | Befund, Vorbestand | `make stempel-check` nennt `integration-open-iam-connector-keycloak-jdk21` als „Stempel ungueltig“ — auf `main` gleich; der Diff berührt weder Connector noch Stempel der Einheit. [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) macht eine solche Nennung zum Befund | Closure: `make integration-test-open-iam-connector-keycloak` (Docker) schreibt den Stempel neu, oder der Planner legt es als Befund auf `main` ab; kein Mangel an slice-433 |
| A-1 | LOW | `ModelNeighbors.kt`: Vor dem KDoc von `Bad` steht ein verwaister Einzeiler („Wert, der einem Feld den Wert nimmt …“); zwei KDocs hintereinander, das erste hängt an nichts (`AGENTS.md` §3.7, Trümmer) | Zeile löschen |
| A-2 | INFO | `reading` in beiden Klassen hängt `Near.otherRule` bzw. `Near.otherCase` an `near`; die Sperre „kein Nachbarfeld“ in `assertReadings` ist damit nie wahr. Heute hat jede Zelle Nachbarn (belegt oben); die Sperre schützt nicht | Sperre auf `near` ohne den Zusatz stellen, oder weglassen |
| A-3 | INFO | Die Satztabelle in §3 ist ein Absatz mit Verweis auf die Zellen aus slice-411, keine Tabelle je Satz | Hinweis; die drei Sätze, die der Slice trägt, nennt der Absatz mit Zelle und Ausnahme |

Keine HIGH-, keine DoD-blockierende Abweichung.

## Verdikt

**erfüllt mit Auflagen.** Auflagen an den Implementer (keine weitere Nachschau):

1. Closure: V-1 klären, bevor oder mit dem Merge (Stempel der Keycloak-Integrationseinheit neu schreiben oder als
   Vorbestand benennen); vollständiges `make gates` auf dem Stand, der nach `main` geht.
2. A-1: den verwaisten KDoc-Einzeiler in `ModelNeighbors.kt` entfernen.
3. A-2: die Sperre „kein Nachbarfeld“ wirksam machen oder entfernen (nicht blockierend).
4. Closure-Notiz: Finding-Klassen des Reviews (Mutationsprobe als gleichwertig geführt, Abweichung ohne Träger-Zeile,
   Ausnahme weiter als die Spec, Stand-Zählung im KDoc) in §7; den Architect-Slice zur Abweichung „Ansatz eines
   Schritts“ anlegen; Register und Risiken-Ausgänge nach DoD 7 und 8.

`make gates` bestätigte ich nicht selbst; der Nachweis des Implementers zum Kopf liegt vor (Hash gleich).
