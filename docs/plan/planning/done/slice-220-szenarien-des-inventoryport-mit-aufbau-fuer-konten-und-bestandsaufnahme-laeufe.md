# Slice slice-220: Szenarien des InventoryPort mit Aufbau für Konten und Bestandsaufnahme-Läufe

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

**Berührte Spec-Stellen:** `SPEC-363` · `SPEC-364` · `SPEC-366` · `SPEC-299`

**Verantwortlich:** Codex (Zweig `slice-220`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien der Operationen von `InventoryPort` (`request`, `report`, `previewAssignment`, `assign`,
`exempt`, `liftExemption`, `exemptions`) in `open-iam-testing`, gegen ein vertragskonformes Testdouble und rot unter
eingespielter Verletzung, in der Form von `slice-195` und `slice-204` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je
Port, Katalog der Verletzungen je Zusage), mit einem Aufbau für Ziele mit freigegebener Abbildung, Konten im Ziel,
Läufe, Berichte und Ausnehmungen. Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan nicht, er
nennt sie als Lücke an den Architect.

**Übernimmt:** den Posten `InventoryPort` aus §3 „Benannt statt gebaut“ von `slice-204`, den dieser Lauf nicht trug
(Rückführung nach dessen §4, `in-progress` → `next`, Zerlegung); er geht auf `slice-195` (§3, „Benannt statt gebaut“)
zurück.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien von `resumeTarget`, `releasableTargets` und `confirmAccountRelease` — `slice-204`; sie liegen gebaut
  vor, ihre Fixture ist der Aufbau, den dieser Slice um Konten und Läufe ergänzt.
- Die Architect-Fragen zu Abbildung, Erstübernahme, Aufträgen und Freigabe — `slice-205`; dieser Slice wählt keine
  Antwort und prüft nur, was die Spezifikation schon festlegt. Findet der Lauf Lücken von `InventoryPort`, stehen sie
  in seinem §7 und bekommen einen Träger als Datei in `open/`.
- Die Form des Aufbaus für Mittel (Herstellen, Lesen, Uhr, Hintergrundarbeit) — `slice-183` entscheidet sie
  (Entscheid liegt auf `main`); dieser Slice folgt ihr und setzt keine eigene Form.
- Umsetzung des Ports in `open-iam-provisioning` und Fehlercodes, die `ErrorCode` nicht führt — `wave-005-iam`; die
  Szenarien laufen gegen Doubles des Testkits.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

<!-- BEDIENHINWEIS: je Zeile ein pruefbares Kriterium. -->

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Aufbau: Fixture in `open-iam-testing` für Ziele mit freigegebener Abbildung, Konten im Ziel, Läufe, Berichte und
      Ausnehmungen, in der Form, die `slice-183` festlegt.
- [x] Lauf und Bericht: `request` und `report` von `InventoryPort` mit Fixture-Kennung `INV-SC-nn` (Tabelle in §3),
      grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Zusage mindestens eine, die
      genau ihre Szenarien färbt); was ein Szenario nicht prüft, steht als Teil-Vermerk im Bericht.
- [x] Zuordnen und Ausnehmen: `previewAssignment`, `assign`, `exempt`, `liftExemption` und `exemptions` ebenso.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku und Register: Zeile von `make contract-test` in `harness/README.md` und Teil-Vermerke in
      `docs/developer/bauen-und-testen.md`, ohne Zahl (`AGENTS.md` §4).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | neu und update | Szenarien `INV-SC-nn` je Operation von `InventoryPort`; Fixture für Konten, Läufe, Berichte und Ausnehmungen (`SPEC-363`, `SPEC-364`, `SPEC-366`) |
| `iam/testing/open-iam-testing/src/test` | neu und update | Testdouble von `InventoryPort`, Katalog der Verletzungen, `ContractGateTest`, `MemoryContracts`, `ViolationTests` nehmen die Szenarien auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` und Teil-Vermerke |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

| Kennung | Zusage und Quelle | Gezieltes Gegenbeispiel |
|---|---|---|
| INV-SC-01 | Lauf je Ziel, Abbildungsversion, Auslöser, Wiederholung und Audit (SPEC-363 Nr. 2, SPEC-366 Nr. 3 und 11 a)) | Ein zweiter Lauf beginnt am laufenden Ziel, die Abbildung fehlt oder eine Wiederholung legt erneut an. |
| INV-SC-02 | Jüngster vollständiger Bericht, numerische Seitenordnung, Maskierung und Lese-Audit (SPEC-363 Nr. 8, SPEC-366 Nr. 3 und 11 b)) | Eine leere Seite ersetzt einen fehlenden Bericht, die Nummern sind lexikalisch sortiert oder ein verborgener Wert erscheint. |
| INV-SC-03 | Reihenfolge, Differenzen, Attributsicht und Digest ohne Schreibwirkung (SPEC-364 Nr. 2 und 3, SPEC-366 Nr. 11 c)) | Die Vorschau ordnet um, zeigt nur Zugänge oder legt einen Auftrag an. Der Digest übergeht Kontostand, Abbildungs-, Soll-, Identitäts- oder Lebenszyklusversion oder Solländerungen. |
| INV-SC-04 | Zwei Zuordnungen mit Änderungsposten, je einem Auftrag, erhöhter Sollversion und Audit. Vollständige Abweisung bei Fehlern (SPEC-364 Nr. 2 und 4, SPEC-348 Nr. 2 und 5) | Eine teilweise Zuordnung bleibt stehen oder Änderungsposten fehlen. Der Port akzeptiert einen veralteten Digest, Doppelungen oder fehlendes Leserecht. |
| INV-SC-05 | Geltende Ausnehmung, Grenzen von Grund und Frist, Wiederholung, Selbstausschluss und Audit (SPEC-364 Nr. 5, SPEC-366 Nr. 3) | Eine doppelte Ausnehmung, leere Begründung oder Frist gleich der Uhrzeit wird angenommen. |
| INV-SC-06 | Aufheben mit Version und Recht, auch ohne Person; Datensatz bleibt, Begründung entfällt (SPEC-364 Nr. 6, SPEC-366 Nr. 3) | Aufheben lässt den Grund stehen, entfernt den ganzen Datensatz oder prüft die Version nicht. |
| INV-SC-07 | Geltende und beendete Ausnehmungen je Ziel und Mandant, UUID-Seitenordnung und Restore-Lesesicht (SPEC-364 Nr. 6 und 7, SPEC-366 Nr. 11 d)) | Beendete Datensätze fehlen, ein anderes Ziel wird sichtbar, die UUID-Ordnung nutzt Vorzeichen oder das eigene Ziel ist ohne Leserecht sichtbar. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-204` und `slice-205` liegen in `done/`, der Entscheid von `slice-183` zur
Form des Aufbaus liegt auf `main` (Mittel Herstellen, Lesen, Uhr, Hintergrundarbeit), und kein Slice, der dieselben
Dateien in `open-iam-testing` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit die
geschlossene Liste der Ports keinen Port ohne Fall führt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Aufbau für Konten und Läufe wächst über die Form von
  `slice-183` hinaus; der Slice teilt sich dann in Aufbau und Szenarien.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` von `InventoryPort` ändert Name, Operation oder Typ,
  oder `slice-143` ändert eine Signatur nach.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Aufbau für Konten und Läufe folgt dem gemeinsamen Fixture-Entscheid. Der Adapter und die unabhängigen
  Beobachtungen laufen mit derselben Zeitbasis — **Ausgang:** entfallen.
- Die Vertragsfälle beobachten die in §3 beschriebenen Wege. Audit im Produktionsmodul, weitere Varianten und
  noch nicht verfügbare Fehlercodes bleiben an den Teil-Vermerken und der Roadmap-Zeile zu `wave-005-iam` gebunden
  — **Ausgang:** weiter offen für diese produktiven Nachweise.
- Die Slices 204 und 205 lagen vor dem Start unter `done/`. Die neuen Fälle laufen in der gemeinsamen IAM-Matrix
  — **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Die sieben Vertragsfälle führen Antrag, Bericht, Vorschau, Bestätigung und die drei
  Ausnehmungsoperationen über dieselbe Fixture. Das Leseorakel prüft dasselbe besetzte Ziel mit und ohne das passende
  Recht. Die Bestätigung vergleicht die je Konto gespeicherten Änderungsposten mit der Vorschau.
- **Was ging anders als geplant:** Die Nachschau verfolgte Leserecht und Datenposten jeweils bis zu einem
  beobachtbaren Ergebnis. Die Digest-Gegenproben ändern stabile Kontokennung, Abbildungs-, Soll-, Identitäts-
  und Lebenszyklusversion sowie Solländerungen einzeln. Der produktive Ausnehmungsabgleich trägt den Rest.
- **Belege:** `make gates` hatte auf `057a012e` Exit 0 und 549 grüne Vertragsfälle. Das IAM-Testkit
  führte je 1603 Tests auf JDK 21 und 25. Die drei Durchstiche hatten auf dem Vorgänger `7d880266` Exit 0
  mit 73, 13 und einem Test. Seit dem Vorgänger änderten sich in `open-iam-testing` die vier Quellen
  `InventoryAssignmentScenarios.kt`, `InventoryContract.kt`, `InventoryExemptionScenarios.kt` und `InventoryFixture.kt`
  sowie die vier Testquellen `InventoryCatalog.kt`, `MemoryInventoryAssignments.kt`,
  `MemoryInventoryExemptions.kt` und `MemoryInventoryWorld.kt`. Die übrigen Änderungen betreffen Markdown,
  die IAM-Teststempel und einen zugehörigen Bericht.
  [Review](../../../reviews/2026-12-08-slice-220-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-220-code-review-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-220-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Abweisungsprobe behält ein erreichbares und besetztes Ziel bei, wenn gerade das
  Leserecht variiert. Ein Änderungsorakel liest die tatsächlichen Änderungsposten und prüft das Ergebnis je Konto.
- **Beobachtungs-Register:** Beleg in `BEO-ALL/pruefumfang-kleiner-als-die-zusage` zur Reichweite von Digest und
  gespeicherten Änderungsposten.
- **Folge-Slices:** Die Roadmap-Zeile zu `wave-005-iam` trägt den produktiven Bestandsabgleich. Beim Bau der
  Vorschau und Bestätigung wird der Stand der Ausnehmungen als eigener Digest-Eingang geprüft.
- **Risiken aus §6:** Die Teil-Vermerke im IAM-Bericht weisen die verbliebenen Nachweise je Fall aus.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
Lücken, die der Lauf findet, bekommen eine Datei in `open/`; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert):
dieser Slice ist der Träger des Postens `InventoryPort` aus `slice-204`; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
