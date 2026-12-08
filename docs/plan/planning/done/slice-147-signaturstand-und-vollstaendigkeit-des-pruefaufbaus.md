# Slice slice-147: Signaturstand der Ports ablegen, `make contract-test` gegen die geschlossene Liste vervollständigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) (Scope);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-078` · `SPEC-079` · `SPEC-063` · `SPEC-279` · `SPEC-081` · `SPEC-532`

**Verantwortlich:** Codex (Implementer, Zweig `slice-147`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Signaturstand der Ports liegt auf `main`, und `make contract-test` prüft gegen die geschlossene Liste aus
`SPEC-279` Nr. 1: Ein Driven Port ohne `portId` oder ohne Fall und eine `portId` ohne Port enden mit Exit `2`
(`SPEC-299` Nr. 1 b)); die Beispiel-Adapter `OWN-ADAPTER-01`, `-02`, `-04` und `-06` laufen in den Testkit-Tasks.
`-05` prüft den fehlenden Katalog. Der Slice schließt M2 mit `make contract-test` grün gegen Testdoubles.
Die Anwenderdokumentation führt je Port Art, Modul und Vertrag (`SPEC-299` Nr. 4). Die sechs Modulverträge aus
`slice-191` sind im Signaturstand erfasst. Ihr Vertragsverzeichnis erhält denselben Vollständigkeitsabgleich anhand
seiner eigenen Kennungen.

**Festlegung vor dem Bau:** `SPEC-532` legt Ort, Textform, Ableitung und Prüfung des Signaturstands fest (§4).
Er umfasst die Kotlin-Hauptquellen von `blf-api` und `open-iam-api` einschließlich der Annotationen für die
Typdeklaration (`Types.kt`, SPEC-253 Nr. 12, SPEC-532 Nr. 2 und 3 e)). `SPEC-079` umfasst beide veröffentlichten
Testkits einschließlich öffentlicher Hilfen und der von Adapter-Autoren implementierten Schnittstellen. Die
Referenz je Artefakt ist die letzte freigegebene Version. Der Release-Vergleich folgt in `wave-008-release`;
dieser Slice hält den Textstand der Ports und führt die isolierten Verbraucherprojekte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `make api-compatibility-check` und der ABI-Vergleich gegen ein Release — `wave-008-release`. Die Bezugsgröße ist je
  Artefakt die letzte freigegebene Version nach `SPEC-079`.
- `OWN-ADAPTER-03` und die Probe eines nur intern erreichbaren `SecretProvider` aus `OWN-ADAPTER-05` prüft
  `make api-compatibility-check` in `wave-008-release`.
- Adapter und Testumgebungen — `wave-003-persistenz`, `wave-006-adapter`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Signaturstand der Ports liegt nach der Festlegung des Architect auf `main`, ist aus dem Quelltext ableitbar,
      und eine Prüfung weist eine Abweichung zwischen Stand und Quelltext ab; die Zeile in `harness/README.md` §Sensors
      steht, falls ein Target entsteht.
- [x] `make contract-test` führt jeden Driven Port der geschlossenen Liste mit `portId` und mindestens einem Fall, endet
      bei einem Port ohne Fall oder einer `portId` ohne Port mit Exit `2`. `OWN-ADAPTER-01`, `-02`, `-04`, der
      Fall zum fehlenden Katalog von `-05` und der getrennte Consumer für `-06` laufen. Die Anwenderdokumentation
      führt je Port Art, Modul und Vertrag. Der Abgleich weist auch fehlende, doppelte oder falsch zugeordnete
      Kennungen der Modulverträge gemäß der Festlegung aus `slice-226` ab.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| beide Testkits | update | Katalogregistrierungen und unabhängige Maven-Verbraucherprojekte |
| `tools/repo`, `repo.mk` | update | Signaturstand, SIG-Proben und Vollständigkeitsabgleich mit Exit `2` |
| `build-logic` | prüfen, ggf. update | lokale Prüfpublikation und Ausführung in der bestehenden Test-Task-Kette |
| [Anwenderdokumentation](../../../user/eigenen-adapter-schreiben.md) | update | Art, Modul und Vertrag je Port |
| `harness/README.md` | update | Sensor-Bindung und Ausgänge |

- Signaturstand aus den beiden Kotlin-Hauptquellbäumen ableiten. Die Selbstprobe hält `SIG-01` bis `SIG-08`
  Byte für Byte. Der Schreibtarget ersetzt den Stand erst nach vollständiger Ableitung. Drift, fehlerhafte
  Quellen und Werkzeugfehler haben die drei Ausgänge aus `SPEC-532`.
- Driven-Sollkennungen nach `SPEC-279` und `SPEC-299` unabhängig vom Testkit führen. Modulverträge und ihre
  Pflichtfälle stammen aus `SPEC-388` Nr. 1 f) und `SPEC-304` Nr. 1. Die Laufberichte führen die Registry vor
  verlustbehafteter Verdichtung. Der Leser prüft Struktur nach Laufstatus und Herkunft. Für `OWN-ADAPTER-05`
  entfernt die Leserprobe jeden der 29 Driven Ports der geschlossenen Liste einzeln aus den gültigen Ist-Katalog-Daten.
  Eine Änderung der Runner-Registrierung belegt den Laufpfad zusätzlich. Weitere Proben prüfen Doppelung, fremde
  Kennung, falsche Linie und falsches Verzeichnis gezielt.
- Die Prüfpublikation liefert die aktuellen JARs und Maven-POMs in einen privaten Baum. Getrennte Verbraucher
  verwenden ihn mit bestehenden Werkzeugpins. Ihre Positiv- und Negativläufe sind Teil der zugehörigen
  Testkit-Tasks. Bestehende Belege bleiben an dieselbe Eingabemenge gebunden. `OWN-ADAPTER-06` gehört auch zu
  Ziel und Lieferung. Für `OWN-ADAPTER-02` hält der Verbraucher genau `BLR-SC-06` im Gegenlauf fest.
- Vor dem vollständigen Lauf die Ableitung, die Maven-Auflösung und die strukturellen Exit-Codes einzeln prüfen.
  Die Belege führen Commit, JDK, Fälle und tatsächlichen Prozess-Exit. Der Release-ABI-Vergleich liegt in Welle 008.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Alle Slices `slice-134` bis `slice-146`, `slice-149` bis `slice-151` (Rest von
`slice-135`), `slice-052`, `slice-055`, `slice-071` und
`slice-072` liegen in `done/`. Für die sechs Modulverträge liegen `slice-226` (Festlegung) und anschließend
`slice-191` (Deklarationen und Fälle) in `done/`. Die übrigen Vorgänger stehen in der Reihenfolge von
[`wave-002-ports`](../wave-002-ports.md#4-slices-in-dieser-welle). Die Spec-Lücke zum Signaturstand ist
beantwortet: `SPEC-532` (Anm. 7 in §7
der Spezifikation) legt Ort (`tools/repo/ports/signaturstand.txt`), Form, Ableitung aus dem Quelltext, Prüfung mit
Exit-Codes, Nachziehen (`make port-signaturen-schreiben`) und die Pflichtfälle `SIG-01` bis `SIG-08` fest;
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) trägt die Entscheidung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Form des Signaturstands verlangt Werkzeug jenseits eines
  Skripts (etwa ein ABI-Werkzeug); sie geht in einen eigenen Slice davor, und die Vollständigkeitsprüfung bleibt hier.
- `in-progress` → `open` (blockiert — Carveout?):
  [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) wird anders angenommen. Ein
  Port, der sich nach dem Erststand ändert, ist kein Grund: Der Stand zieht nach `SPEC-532` Nr. 6 nach.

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

- Der Signaturstand ändert sich mit einem späten Slice der Welle; er entsteht darum erst nach allen Port-Slices (§4) —
  **Ausgang:** entfallen. Der Textstand wurde nach den letzten Port-Slices erzeugt.
- Die Entscheidung zum Textstand steht auf `Accepted`
  ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
  Der Textstand und seine Prüfung bleiben Lieferpunkte dieses Slice.
  **Ausgang:** entfallen. Die Entscheidung trägt die ausgelieferte Textform.
- Der Textstand meldet einen Fehlalarm (Umbruch, neuer Import, geänderter Ausdruck nach `=`, umgeordnete Operationen)
  und sieht Binärform, Kotlin-Metadaten und den Inhalt eines Typs hinter einem Namen nicht (`SPEC-532` Nr. 9); ein
  Parser ist nicht Teil des Slice — **Ausgang:** weiter offen für neue Fälle der lexikalischen Ableitung,
  getragen durch den Trigger der ADR.
- Der Stand wird abgelegt, aber nie gegen den Quelltext gehalten (`BEO-ALL/tragende-stelle-ohne-fall`); die Prüfung
  steht in §2 — **Ausgang:** entfallen. Quelltextänderung und fehlende Probe wurden getrennt nachgewiesen.
- Ein Port der Liste ohne Fall bleibt unentdeckt, weil die Liste im Testkit von Hand gepflegt wird
  (`BEO-ALL/abschliessende-liste-unvollstaendig`); die Liste wird gegen `SPEC-279` Nr. 1 gehalten.
  **Ausgang:** eingetreten und behoben. Der Gate-Leser weist die mutierte Registrierung ab.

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

- **Was hat funktioniert:** Der Signaturstand führt die Kotlin-Hauptquellen von `blf-api` und `open-iam-api`.
  Der unabhängige Schreib-Check liefert bytegleichen Text. Eine geänderte öffentliche Signatur erzeugt den
  erwarteten Diff mit Exit 1. Bei einer fehlenden Selbstprobe meldet das Skript Exit 2.
- **Was ging anders als geplant:** Die Auswertung trennt Fehler in einem Vertragsfall von der Struktur des
  Katalogs. Die entfernte Runner-Registrierung wird nach dem Testlauf mit Namen erkannt. Je Port wurden auch
  eine verlorene Katalogzeile und eine erhaltene Registrierung ohne Fall aus einem realen Bericht abgewiesen.
- **Steering-Loop-Eintrag:** Der Vertragsbericht behält die Registrierungszeilen bis zur Katalogprüfung. So
  unterscheiden die Diagnose und ihre Gegenproben einen fehlenden Eintrag, eine leere Registrierung, ein
  doppeltes Fixture und eine falsche Zuordnung.
- **Beobachtungs-Register:** Beleg in `BEO-ALL/abschliessende-liste-unvollstaendig` zur Kopplung zwischen
  Runner-Registrierung, Berichtsstruktur und Sollverzeichnis.
- **Folge-Slices:** `slice-161` ergänzt `POL-CT-06` nach dem Autorisierungsschritt und zieht den
  Policy-Verbraucher nach. `wave-008-release` führt den Release-ABI-Vergleich samt den zugehörigen
  Gegenproben von `OWN-ADAPTER-03` und `OWN-ADAPTER-05`.
- **Risiken aus §6:** Die Ausgänge sind an den jeweiligen Risiken eingetragen.
- **Nachweis:** Auf `d6a8cb647806b8d7b8afc18d7f8115c672719790`
  meldete `make gates` Exit 0. Das Katalog-Gate meldete
  556 bestandene Fälle (404 BLF und 152 IAM). Die zwei getrennten Maven-Verbraucher prüften die vier
  Adapterbeispiele auf beiden gepinnten JDKs. Die JUnit-Berichte weisen je Testkit
  und JDK einen grünen Test aus.
  Die einzigen gewollt roten Vertragsfall-Kennungen lauten `SPV-CT-03`, `BLR-SC-06`, `POL-CT-05` und `SRC-CT-03`.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` liefen mit
  73, 13 und einem Test jeweils ohne Fehler auf demselben Quellstand.
- **Review und Verifikation:** [Signaturen](../../../reviews/2026-12-08-slice-147-signaturen-nachschau-r3.md),
  [Katalog](../../../reviews/2026-12-08-slice-147-katalog-finale-nachschau.md),
  [Build](../../../reviews/2026-12-08-slice-147-finaler-build-review.md) und
  [Verifikation](../../../reviews/2026-12-08-slice-147-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.
`BEO-ALL/tragende-stelle-ohne-fall` (41×, verkörpert) als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
