# Slice slice-237: Audit-Felder für Identitäten, Datenschutz und Rechte typisieren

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

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-341` · `SPEC-349` · `SPEC-239` · `SPEC-241` · `SPEC-388` ·
`SPEC-501`

**Verantwortlich:** Codex (Zweig `slice-237`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der öffentliche Audit-Typ in `blf-api` führt die Feldgruppen organisation, zoneChange,
principalLink, principalOpening, reidentification, pseudonymizationRun, rightsChange und referenceRemoval
mit der festgelegten Form und der Aktionsbindung aus der Spezifikation.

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
| `blf-api`: `Audit.kt`, `AuditIdentityChanges.kt` und Audit-Formtests | Update / neu | Acht optionale Gruppen, zehn eigenständige Formen einschließlich Kontextabweisung und Referenzeintrag |
| `blf-security`: `ChainedAuditWriter.kt`, `SecurityTest.kt` | Update | Jede befüllte Gruppe vor Hash und vor dem ersten Append eines Stapels abweisen |
| Audit-Adapterdoku, Sensorzeile von `make test` | Update | Typumfang und Laufnachweis beschreiben |
| `stempel/` | Laufbelege | Die jeweilige Einheit schreibt nach PASS |

Alle befüllten Gruppen gehören in die Mandantenkette. Vorhandene Aufrufe lassen sie abwesend.
Negativproben tragen je Gruppe eine unzulässige Aktion und eine Installationskette.

| Gruppe | Form, Bindung und zusätzliche Gegenprobe |
|---|---|
| `organisation` | `ORGANISATION_CHANGE`, `RESPONSIBLE_CHANGE`, `RESPONSIBLE_LOST`, `DORMANT_LINK_CHANGE`; Bezug `OBJECT`. Codierter `transition`, Identitäts-, Einheits-, Eltern-, Vorgesetzten-, Verantwortlichen- und Endpunktkennungen als UUID, mit benannten vorherigen Kennungen, Quelle als UUID, Relationstyp als Text, Ruheart nach SPEC-340 Nr. 2. Die exakten Audit-Codes, Pflichtkombinationen und `linkRef` stehen beim offenen Träger unten. SPEC-341 Nr. 3. |
| `zoneChange` | `LIFECYCLE_TIME_ZONE_CHANGE`, `LIFECYCLE_SETTING/time-zone`; alte und neue Zeitzone als `ZoneId`. SPEC-339 Nr. 2, SPEC-341 Nr. 3. |
| `principalLink` | Link-Ereignis mit den neun Übergängen und optionalen Feldern aus SPEC-349 Nr. 3 a) oder Kontextabweisung mit allein optionaler UUID. Link-/Antragsbezug, ersatzweise Mandant bei Abweisung; Kontextabweisung durch Principal mit Mandantbezug, `REJECTED` und den zwei festgelegten Gründen. Abgetrennte und abgelehnte/beendete Anträge ohne Principal-Felder; Fristübergänge mit Scheduler als Akteur. |
| `principalOpening` | `PRINCIPAL_BOOTSTRAP_OPENING`, Mandant als Kennung des Bootstrap-Bezugs; `OPENED/CLOSED`, `openingId` als Text und `until` als Zeitstempel. Systemakteur gemäß SPEC-349 Nr. 3 b). |
| `reidentification` | `REIDENTIFICATION`; sechs Phasen, vier Antrags- und zwei Systemzwecke mit Phasenbindung; Attributkennungen, optionale Freigabe-UUID für fachliche Phasen und Objektzahl bei Migration; technische Phasen nennen ihre Systemakteure. Bezug und Ergebnis je Phase nach SPEC-239 Nr. 5/7. |
| `pseudonymizationRun` | `PSEUDONYMIZATION_RUN`, passende Lauf-UUID im Bezug und im Feld; `processed` und `total` als Zahlen. Wiederaufnahme `RESUMED`, Abweisung `REJECTED` mit Grund. Fachfremde Outcomes sind ausgeschlossen. Fehlt einer Abweisung die autorisierte Sicht auf den Fortschritt, bleibt die optionale Gruppe leer. SPEC-241 Nr. 2 c), SPEC-484 Nr. 3/4. |
| `rightsChange` | Attribut- und Relationstypkennungen nach SPEC-388 Nr. 3 und SPEC-404 Nr. 1. Eindeutig kettebezogene Wartungs-/Prüfaktionen und die lesende `PSEUDONYM_QUERY` tragen die Gruppe nicht. Rechterelevanz einer Mutation hängt an ihrem Inhalt. |
| `referenceRemoval` | `REFERENCE_REMOVAL`, `TARGET_REFERENCE` mit der Zielkennung oder `-`; Phasen und Teilfelder nach SPEC-501 Nr. 7. Start und Abschluss nennen einen fachlichen Principal; die Zählung folgt den erfassten bzw. entfernten Referenzen. Referenzeintrag mit Suchwerten, geprüftem Attribut und optionalem Ergebnis. Abweisung kann ohne Suchwerte erfasst werden. Die Bildung der Suchwerte bleibt beim Produzenten. |

`AuditEventDraft` behält Namen und Reihenfolge der 26 Bestandsparameter. Der 26er-Konstruktor behält seine Defaults
durch eine delegierende Form. Die Bytecode-Prüfung vergleicht alle bestehenden Konstruktor-Deskriptoren und die neuen
Defaultmasken beiderseits Position 32. Die generierten Kopiermethoden behalten Kotlin-Aufrufe auf Quelltextebene.
Für Akteur, Ergebnis, Feldbindung und Referenzzählung ändern Gegenproben jeweils eine Eigenschaft.
Bestehende Hash-Vektoren und Scope-Gegenproben bleiben im Sensor. Die neue Stapelprobe setzt jede Form an zweite Stelle.

**Offener Träger:** [`slice-187`](../open/slice-187-luecken-der-audit-ports-architect-entscheid-danach-faelle.md)
trägt die genaue `organisation.transition`- und `linkRef`-Matrix. SPEC-340 Nr. 2 ordnet den Ruheeintrag nach Art und
Bezug, während SPEC-341 Nr. 3 die ausgegebene Referenz und Übergangscodes benennt. Die Matrix braucht eine
Festlegung für verwaltete Schreibabweisungen, Wegfall, Relation und die vier Stellungstypen.
Ergänzend trägt `slice-187` den Ergebniscode eines Pseudonymisierungslaufendes in Quarantäne und seinen Grund.
Die übrigen Audit-Feldfamilien sind damit typisierbar. Der nachfolgende Quell- und Zielzuschnitt bleibt in
[`slice-238`](../in-progress/slice-238-audit-felder-fuer-quellen-und-zielsysteme-typisieren.md).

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
  **Ausgang:** eingetreten bei der generierten JVM-Kopierform. Konstruktoren und Default-Aufrufe sind belegt.
- Eine Feldform ist auch mit ihrer Querverweisquelle unbestimmt.
  **Ausgang:** weiter offen für die Übergangsmatrix der Organisation und das Audit-Ergebnis am Laufende in
  Quarantäne. Beide Fragen trägt `slice-187`.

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

- **Was hat funktioniert:** Acht optionale Audit-Gruppen prüfen Geltungsraum, Bezug und fachlich bestimmte Formen.
  Der Writer weist jede Gruppe vor der Hash-Berechnung und vor dem ersten Append eines Stapels ab.
  Die bisherigen JVM-Konstruktoren und Default-Aufrufe liefen in der Kompatibilitätsprüfung auf beiden JDKs.
- **Was ging anders als geplant:** Die Nachschau ergänzte gezielte Gegenproben für technische Akteure,
  unzulässige Ergebnisse, Referenzmengen und Quellenkennungen. `copy` und `copy$default` führen auf der JVM
  die erweiterten Parameter. `slice-147` erfasst erstmals den öffentlichen Signaturstand.
- **Belege:** Auf `58905180` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `a0b5ea85`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `58905180` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-237-verifikation.md).
- **Steering-Loop-Eintrag:** Bei mehreren Audit-Phasen belegt je eine isolierte Gegenform die Bindung an den
  richtigen Akteur, das fachliche Ergebnis oder die passende Referenz. Ein falscher Aktionsname allein reicht
  für diese Orakel nicht aus.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall` trägt den Nachweis der phasenspezifischen Form.
- **Folge-Slices:** `slice-238` typisiert die Feldgruppen für Quellen und Ziele. `slice-187` trägt die offenen
  Organisationsübergänge und die Audit-Ergebnisform des Pseudonymisierungslaufs bei Quarantäne. Der produktive
  Schreiber kodiert die Felder in `wave-003-persistenz`. [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Aufrufformen und Masken sind geprüft. Der Befund zur generierten Kopierform sowie die offenen
  Feldformen stehen im Verifikationsbericht.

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

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Die API hat Feld-, Default- und
Konstruktorkonventionen aus den vorigen Audit-Gruppen. Die gebundenen Formen stehen in den technischen Quellen
und sind für die Schnittstelle reif. Formabweichungen gefährden den Ausgabevertrag, eine verlorene Gruppe den Hash.
Typ-, Bytecode- und Stapelproben halten diese Zusagen. Produktive Kodierung und der offene Teil der Organisationsmatrix
haben getrennte Träger und bleiben außerhalb der Reconciliation dieses Slice.
