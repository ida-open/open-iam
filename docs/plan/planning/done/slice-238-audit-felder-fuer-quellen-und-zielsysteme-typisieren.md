# Slice slice-238: Audit-Felder für Quellen und Zielsysteme typisieren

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-364` · `SPEC-365` · `SPEC-366` · `SPEC-382` · `SPEC-408` · `SPEC-483`

**Verantwortlich:** Codex (Zweig `slice-238`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der öffentliche Audit-Typ in `blf-api` führt die Feldgruppen source, sourceRun, inventory,
targetSetting, targetChange, bindingChange und accountRelease mit der festgelegten Form und der
Aktionsbindung aus der Spezifikation.

**Übernimmt:** Teil der Lücke G-7 aus `slice-136`, ausgegliedert aus `slice-186` nach dessen §4.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreiber, produktive Serialisierung der neuen Felder und kanonischer Hash — Umsetzungswelle;
  hier liefern die Port-Typen und ihre Tests die Grundlage.
- Neue fachliche Festlegungen — tatsächlich unbestimmte Felder erhalten eine konkrete Frage an `slice-187`.
  Der Slice übernimmt die aus den genannten Quellen ableitbaren Felder.
- Änderungen an der Installation-/Mandanten-Unterscheidung — `slice-186` liefert diese Grundlage.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die in §1 genannten Felder stehen entsprechend §3 im öffentlichen Audit-Typ. Jede optionale
      Gruppe bleibt für alte Aufrufe abwesend. Die gewählte Form wahrt ihre bestehende Aufrufsemantik.
- [x] Typ- und Formtests prüfen die gültige Bindung und die Abweisung einer unzulässigen Aktion je Gruppe.
      Die vorhandenen Vertragsszenarien laufen grün.
- [x] `make gates` und die nach der Repo-Regel erforderlichen drei Durchstiche grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/`, jeweils mit geprüftem Commit.
- [x] Doku aktualisiert, soweit ein öffentlicher Vertrag oder seine Bedienung sich ändert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die drei Paarungen prüft die nächste Welle-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` | Update / neu | Audit-Entwurf, Feldtypen und Aktionsbindung |
| `blf/ports/blf-api/src/test` | Update | Gültige Gruppe, falsche Aktion, vorhandene Aufrufe |
| `blf/core/blf-security/src/main`, `blf/core/blf-security/src/test` | Update | Hash und Stapel vor dem ersten Append prüfen |
| `harness/README.md`, `docs/user/eigenen-adapter-schreiben.md` | Update | Sensorbindung und öffentlicher Audit-Umfang |

Die sieben optionalen Gruppen stehen in der Mandantenkette (`SPEC-123` a), `SPEC-300` Nr. 4, `SPEC-352`).
Der Entwurf behält die bisherigen Konstruktoren und Default-Aufrufe. Die Prüfung umfasst die JVM-Aufrufpfade.

- `source` trägt `sourceId`, `runId` und optional den freigebenden Principal bei einer Änderung aus einem Quellenlauf.
  Tragen Lebenszyklus oder Organisation ebenfalls eine Quellenkennung, muss sie übereinstimmen (`SPEC-366` Nr. 3 a)).
  Gegenproben verwenden abweichende Kennungen und eine fachfremde Aktion.
- `sourceRun` trägt codierten Übergang und Laufzustand bei `SOURCE_RUN_CHANGE` am `SOURCE_RUN`. Für Anhaltegründe
  und Zahlen gibt die Berichtsform in `SPEC-359` Nr. 10 den Anhaltspunkt. `SPEC-360` Nr. 4 bindet die vier Gründe.
  Gegenproben verwenden eine fachfremde Aktion oder Referenz.
- `inventory` trägt codierten Übergang, Ziel und gegebenenfalls Identität, Ausnahme und Suchwert. `INVENTORY_RUN`
  bezeichnet den Lauf, `INVENTORY_ACTION` eine Identität oder Ausnahme (`SPEC-366` Nr. 3). Der skalare Suchwert
  hält eine eigene Kopie von 32 Bytes aus HMAC-SHA-256 nach `SPEC-364` Nr. 5. Seine Herkunft prüft der Produzent.
  `REPLACED` nennt die Identität, den Suchwert des bisherigen Kontos und den bestätigenden Principal
  (`SPEC-365` Nr. 5 f)). Gegenproben prüfen Länge, Stabilität bei Pufferänderung, Bezug und Akteur einzeln.
- `targetSetting` trägt `enabled` nur bei `TARGET_SETTING_CHANGE` am Ziel. `targetChange` bindet Felder an
  `MAPPING_CHANGE` oder `TARGET_SETTING_CHANGE`. Freigegebene Felder tragen nur `sourceTypeId` und `field`.
  Der Abbildungsbezug nennt bei ausgeführter Aktion die wirksame Version. `TARGET_REMOVED` kann die Abbildung
  oder die offene Änderung der Erstübernahme betreffen (`SPEC-408` Nr. 8 und 9).
  Ein ausgeführter Übergang mit dem Code `APPROVE` führt `derivationId` (`SPEC-408` Nr. 4 und 9).
  `DERIVATION_FAILED` nennt die Neuableitung und das Subjekt des gescheiterten Paars, `RESUMED` die Neuableitung
  (`SPEC-408` Nr. 7 d) und 9). Gegenproben ändern Aktion, Bezug oder jeweils eine Angabe des belegten Übergangs.
- `bindingChange` trägt Listen der hinzugefügten, entfernten und geänderten Bindungskennungen. `singleHolder`
  trägt Klasse und Änderung und gegebenenfalls den Verweis auf die Begründung. Kontext und Referenz folgen
  `SPEC-357` Nr. 3 und 7 und `SPEC-366` Nr. 3. Gegenproben prüfen falsche Referenz und Verweis bei `WITHDRAWN`.
- `accountRelease` trägt `targetIds` nur bei `ACCOUNT_RELEASE` an der Identität. Ein ausgeführter Vorgang nennt
  mindestens ein freigegebenes Ziel und einen fachlichen Principal. Die Abweisung trägt ihren Fehlercode
  und kann einen abgewiesenen Systemaufruf erfassen (`SPEC-382` Nr. 4, `SPEC-483` Nr. 9).

Bei den gewöhnlichen Quellen-, Bestands- und Zielaktionen ist das Ergebnis `EXECUTED` oder `REJECTED` mit Grund.
Die Neuableitung verwendet in den genannten Übergängen `QUARANTINED` oder `RESUMED` (`SPEC-123` d),
`SPEC-366` Nr. 3 c), `SPEC-408` Nr. 7 d) und 9). Gegenproben halten die gültige Aktion jeweils fest und ändern
allein das Ergebnis. `source` bezeichnet die Herkunft eines anderen fachlichen Ereignisses.

Die Prüfungen des Writers weisen jede noch nicht kanonisch kodierte Feldgruppe vor dem Hashen und vor dem
ersten Append eines Stapels ab. Die sieben Gruppen umfassen mit Anhaltegrund, freigegebenem Feld und
Eindeutigkeitserklärung insgesamt zehn Datensatzformen.

[Slice 187](../in-progress/slice-187-luecken-der-audit-ports-architect-entscheid-danach-faelle.md) trägt die offenen
Audit-Formen und Übergangsmatrizen. Der Draft führt `releasedBy` als Principal-Paar. Freie Übergangscodes
und optionale Zahlen übernehmen die belegten Felder der Berichtsform als Eingabe für den Port.
Die bestehende Kettenkodierung erhält keine neue Darstellung dieser Felder.

Die ausgehenden Felder enthalten Kennungen, Codes und Zählwerte nach `SPEC-366` Nr. 3 b). Typen und
Gegenproben prüfen die vorhandenen Typ-, Längen- und Aktionsgrenzen. Der Produzent setzt gültige Werte für
noch offene Textcodes und bildet Suchwerte aus zulässigen Quellen. Er entscheidet auch, ob ein Entwurf zu
seinem Lauf gehört, welche Konten die Sollmenge bilden und welche Kennungen er offenlegt. Die kanonische
Kodierung trägt `wave-003-persistenz`.
Gelesen wurden auch `SPEC-356` Nr. 1, `SPEC-357` Nr. 2, 3 und 7, `SPEC-359` Nr. 1 und 10, `SPEC-360` Nr. 4 und 7
und `SPEC-363` Nr. 1.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-186` liegt in `done/`. Die Feldmatrix aus §3 ist gegen die
Spezifikation geprüft. Kein Slice ändert gleichzeitig `Audit.kt` oder dieselben Direktverbraucher.
Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die sachlich bestimmte Feldfamilie überschreitet die §4-Grenze von etwa zehn
  eigenständig geformten Typen und muss nach den Quellen weiter getrennt werden.
- `in-progress` → `open`: Eine offene kanonische Form verhindert, dass die abgegrenzte Familie lieferbar ist.
  Der Rückführungshinweis nennt die genaue Frage und ihren Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Berichte und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Optionale Feldgruppen verändern bestehende Konstruktoren oder ihre Verbraucher.
  **Ausgang:** eingetreten für die generierten JVM-Kopiermethoden. Die bestehenden Konstruktoren sind belegt.
- Eine Feldform ist auch mit ihrer Querverweisquelle unbestimmt.
  **Ausgang:** weiter offen für die in §3 benannten Audit-Formen und Übergangsmatrizen. Träger ist `slice-187`.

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

- **Was hat funktioniert:** Sieben optionale Audit-Gruppen typisieren Quellen, Bestandsaufnahme und Ziele.
  Die Formtests prüfen Aktionen, Bezugsobjekte und belegte Akteure. Der Writer prüft jede nicht kodierte Gruppe
  vor dem Hashen und vor dem ersten Append eines Stapels. Die bisherigen JVM-Konstruktoren und Default-Aufrufe
  bestehen auf beiden JDKs.
- **Was ging anders als geplant:** Die Nachschau ergänzte die Kennung der Neuableitung bei ausgeführtem `APPROVE`
  und den unveränderlichen 32-Byte-Suchwert. `copy` und `copy$default` führen auf der JVM die erweiterten
  Parameter. `slice-147` erfasst erstmals den öffentlichen Signaturstand.
- **Belege:** Auf `b5a14e8b` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `39c08d30`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `b5a14e8b` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-238-verifikation.md).
- **Steering-Loop-Eintrag:** Die Prüfung eines Suchwerts hält auch nach Änderungen des Eingabe- und Ausgabepuffers.
  Wertgleichheit und Testfälle zum Nachladen belegen die Form über den Konstruktor hinaus.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall` trägt den Nachweis der dauerhaften Suchwertform.
- **Folge-Slices:** `slice-187` trägt zusätzliche Audit-Übergänge, optionale Feldmatrizen und Formate.
  Der produktive Schreiber kodiert die Felder in `wave-003-persistenz`.
  [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Der Verifikationsbericht belegt die bisherigen Aufrufe und die lokale Kopierform.
  Die offenen Feldformen stehen in `slice-187`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` betrifft nur
tatsächlich offene Feldformen. Beim Planungszuschnitt ist kein weiterer passender Registerfund angefallen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Feld-, Kotlin-Default- und JVM-
Konstruktorkonventionen sind durch die vorhandenen Audit-Gruppen dicht belegt. Die benannten Formen sind
für die Port-API reif. Falsche Bezüge oder eine still verlorene Gruppe gefährden Audit-Inhalt und Ketten-Hash.
Gezielte Typ- und Preflight-Proben prüfen die betroffenen Stellen. Produktive Kodierung und offene fachliche
Matrizen haben eigene Träger, der Abgleich umfasst hier API, Schreiber-Vorprüfung und Dokumentation.
