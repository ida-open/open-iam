# Slice slice-180: Lücken der Objekt-Ports: Architect-Entscheid, danach Fälle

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
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-441` · `SPEC-125` · `SPEC-238` · `SPEC-383` · `SPEC-299` · `SPEC-102`

**Verantwortlich:** Codex (Zweig `slice-180`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-170` bei `ObjectCommandPort` und `ObjectQueryPort` benannt statt gebaut hat, stehen in
der Spezifikation fest, und Double, Szenarien und Fälle der Objekt-Ports (`object-command`, `object-query`) folgen
ihr, soweit die Festlegung am Port sichtbar ist. Gewählt sind heute die Formen in Klammern (`slice-170` §3); der
Architect bestätigt oder legt anders fest:

- **G-1** Ein abweichender Quell- oder Zieltyp führt beim Anlegen zu `RELATION_INVALID` (`SPEC-440` Nr. 2 b)).
- **G-2** Nach Kontext, Form der Typkennung und bei Relationen genau einem Ende prüft der Port die Berechtigung
  vor Angaben zur Deklaration, Cursor und Seitengröße (`SPEC-440` Nr. 4 b)). Kombinierte Fehlerfälle beobachten die
  Reihenfolge.
- **G-3** Nicht lesbare Relationen belegen keinen Seitenplatz und begründen keinen Folgecursor (`SPEC-440` Nr. 4 c)).
- **G-4** `removeRelations` behandelt eine unbekannte oder einer anderen Quelle zugeordnete Kennung nach `SPEC-126`
  und `SPEC-440` Nr. 2 c) und Nr. 4 e). Die Fälle prüfen die Existenzaussage bei voller und eingeschränkter Erlaubnis.
- **G-5** Bei ausdrücklich entfernter Relation gelten Zielprüfung und Existenzaussagen aus `SPEC-383` Nr. 3.
  Das automatische Entfernen beim Objektlöschen folgt `SPEC-440` Nr. 2 f).
- **G-6** Bei `delete` ist das Feld `relations` leer. `decisions` führt ausgewertete Stände mit Entscheidungskennung
  nach `SPEC-440` Nr. 2 h). Der produktspezifische Nachweis ausgeführter Regeln folgt der Umsetzung in `wave-004-kern`.
- **G-7** `SPEC-299` Nr. 7 führt die beiden vorhandenen Port- und Szenariokennungen.
- **G-8** `OBJECT_REFERENCED` bei ausgehender Relation und `RELATION_INVALID` bei fehlender Quelle
  (`SPEC-441` Nr. 4 c) nennt „eingehend“ nicht ausdrücklich; `SPEC-440` Nr. 2 f) lässt den Anwendungsfall die
  ausgehenden Relationen vorher entfernen). Heute prüfen die Fälle von `object-store` und `relation-store` nur
  eingehende Relationen und das Ziel; das Double meldet `OBJECT_REFERENCED` allein bei eingehender Relation. Das ist
  die Frage an den Architect aus `slice-149` §6 und `slice-170` §1; der Träger in der Roadmap (Zeile
  `wave-004-kern`) bleibt, dieser Slice führt die Festlegung.
- **G-9** Ein `cursor` in Form einer Kennung, die nichts nennt (Verifikation V-5 von `slice-170`): Das Double nimmt
  ihn an (`QRY_CURSOR_MUST_EXIST` färbt `OQP-SC-02` und `-06` rot); `SPEC-440` Nr. 4 b) und `SPEC-441` Nr. 4 e)
  nennen als Abweisung die Form. Festlegung: Abweisung oder Annahme.

Die Kennungen heißen hier `G-1` bis `G-9` **von `slice-170`**; Verweise in §7 nennen sie mit dem Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Umsetzung in `ObjectComponent` und die Fälle gegen sie — `slice-181`.
- `ObjectStore` und `RelationStore` im PostgreSQL-Adapter (`OBJECT_REFERENCED` bei jedem Fremdschlüssel) —
  `wave-003-persistenz`; hier die Fälle der Driven Ports, soweit G-8 sie ändert.
- Audit-Ereignisse, Ereignisse der Outbox, Regeln, verwaltete Typen, Eindeutigkeit, Pseudonymisierung und die
  Fehlerinjektion von Policy und Datenhaltung — `wave-004-kern`, `slice-170` §3 „Benannt statt gebaut“.
- Eine Wahl, die die Festlegung hinter den Port legt: ein Fall am Port wäre nicht herstellbar. Der Slice nennt sie
  dann in §7, statt einen Fall zuzusagen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Double, Szenarien und KDoc der Objekt-Ports entsprechen der Festlegung zu den Lücken der Liste in §1; jede Form,
      die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist belegt (Kennung der Stelle im Bericht).
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall, grün gegen ein vertragskonformes Testdouble und rot gegen
      eines mit Verletzung (Kataloge `ObjectPortDefect` und der Speicher); darunter G-8 an `object-store` und
      `relation-store` (ausgehende Relation, fehlende Quelle) und G-9 (`cursor`). Eine Festlegung, die der Architect
      hinter den Port legt, steht mit dieser Angabe in §7.
- [x] `make gates` grün; Doku-Update (`docs/user/eigenen-adapter-schreiben.md`), soweit die Festlegung die Form für
      Adapter-Autoren ändert.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: `Objects.kt`, `Persistence.kt` | update | KDoc zum Lese-, Lösch- und Speichervertrag; keine neue Signatur |
| `blf-testing`: `ObjectWriteScenarios.kt`, `ObjectRelationWriteScenarios.kt` | update | G-1 sowie G-4 bis G-6, bestehende OCP-Fälle |
| `blf-testing`: `ObjectQueryScenarios.kt`, `RelationQueryScenarios.kt` | update | G-2, G-3, G-9 und vorhandene OQP-Kennungen |
| `blf-testing`: `ObjectStoreContract.kt`, `RelationStoreContract.kt` | update | G-8 in `PERS-CT-04` |
| `blf-testing`: `memory/`, `ObjectPortViolationTest.kt`, `ContractViolationTest.kt` | update | Double und genaue Fallmengen der Gegenproben |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Katalog, beobachtbare Grenzen und Sensor-Bindung |
| `stempel/` | update | schreibt der Lauf der betroffenen Einheit |

- **G-1 · OCP-SC-08:** Ein vorhandener, lesbarer Endpunkt hat den anderen deklarierten Typ. Je Ende isoliert bleibt
  die Relation unverändert und die Antwort ist `RELATION_INVALID`. Ein gezielter Einbau unterscheidet die beiden
  Typprüfungen. Der vorhandene Fall mit fehlender Quelle bleibt getrennt.
- **G-2 · OQP-SC-04 und OQP-SC-06:** Formfehler und fehlende Berechtigung werden mit gültiger Gegenprobe kombiniert.
  Ein syntaktisch zulässiger, unbekannter Typ bleibt ohne Recht verborgen, und ungültige Seiteneingaben ändern
  weder diesen Ausgang noch die Abweisung eines unlesbaren Relationsendes.
- **G-3 · OQP-SC-06:** Eine unsichtbare Relation liegt vor und eine nach den sichtbaren Treffern. Beide Richtungen,
  nach Quelle und Ziel, prüfen Seitengröße und Folgecursor anhand der sichtbaren Kennungen. Gegenproben zählen
  versteckte Einträge gegen das Budget oder erzeugen ihretwegen einen Cursor.
- **G-4 · OCP-SC-05:** Fehlende, nicht zur Quelle gehörende und im anderen Mandanten gespeicherte Relationen stehen
  mit voller bzw. eingeschränkter Typleseberechtigung gegen dasselbe Orakel je Berechtigungsstufe. Danach bleiben
  die Relationen und der Stand des Quellobjekts intakt.
- **G-5 · OCP-SC-05, OCP-SC-08 und OCP-SC-09:** Bei expliziten Relationsänderungen kann der Aufbau
  die Leseberechtigung am Ziel unabhängig von der Änderungsberechtigung wählen. Eine fehlende Zielberechtigung
  wird fachlich abgewiesen, auch beim Entfernen im Update. Die vorhandene Gegenprobe zum automatischen Entfernen
  beim Objektlöschen bleibt in `OCP-SC-07`. Die Interaktion der Autorisierung mit der Policy erfolgt im Kern.
- **G-6 · OCP-SC-07:** Nach `delete` mit ausgehenden Relationen ist die Ergebnisliste leer. Ein Einbau projiziert
  gelöschte Relationen zurück in die Ergebnisliste. Entscheidungen ausgeführter Regelpakete kann die Objekt-Fixture
  nicht vorbereiten; der Teil-Vermerk verweist auf die Umsetzung in `wave-004-kern`.
- **G-7:** Bestehende Kennungen im Testkit stimmen mit der auf `main` veröffentlichten Zuordnung überein.
- **G-8 · PERS-CT-04:** Je ein Fall hält ein Objekt mit ausgehender Relation fest und weist eine Relation ohne
  Quelle ab. Gegenproben lassen genau das jeweils geprüfte Ende unberücksichtigt.
- **G-9 · OQP-SC-02, OQP-SC-06, PERS-CT-20 und ISO-01:** Die Objekt-Port-Fälle und der Objektspeicher
  behalten ihre Proben zur unbelegten Startposition. `ISO-01` des Relationsspeichers ergänzt diese Position für
  `bySource` und `byTarget` zwischen der vorletzten und letzten Relationskennung samt Gegenprobe.

**Nachschau zu F-1 und F-2.** Bei einer lokalisierbaren Relation mit unlesbarem Ziel und fehlendem
`relation.delete` prüfen beide Löschpfade `RELATION_INVALID`. Mit lesbarem Ziel und weiterhin fehlendem Löschrecht
prüfen sie `ACCESS_DENIED`. Jeder Pfad hat eine eigene Gegenprobe, die das Löschrecht für vorhandene Relationen zu
früh prüft. Für Existenzauskünfte ersetzt der Textvergleich allein die jeweilige Anfragekennung vor dem Vergleich.
Eine Gegenprobe schreibt die Quelle einer fremden Relation in die Meldung. Die übrigen Teile der Fehlermeldung
bleiben im Vergleich erhalten.

Die Negative- und Boundary-Kriterien der verknüpften Anforderungen sind hier durch Berechtigungsisolation,
Versionskonflikte, Kardinalität, Referenzen, Seitenbildung und die Gegenproben der öffentlichen Kataloge vertreten.
Produktive Transaktion, Audit, Regelwirkung und ABI-Bericht gehören den im Plan genannten Trägern.

**Speicher-Regeln zu G-8 und G-9.** `SPEC-441` Nr. 4 bindet die Ausgabe von `ObjectStore.delete` und
`RelationStore.insert` an beide Fremdschlüssel-Enden nach `SPEC-256` Nr. 3. Objekt- und Relationsseiten beginnen an
der ersten passenden Kennung strikt hinter `after`. Die Vertragsfälle `PERS-CT-04` und `PERS-CT-20` benennen die
Nachweise. `make gates` endete auf `a140beeb` mit Exit 0 und 514 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-180-spec-review-g8-g9.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-180-spec-review-g8-g9-r2.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-1 bis G-9 von `slice-170`
(der Architect hat sie festgelegt oder als am Port nicht beobachtbar erklärt), `slice-170` liegt in `done/`, und kein
Slice, der dieselbe Datei in `blf-api` oder `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht `slice-147`
voraus: Der Signaturstand legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen wachsen auseinander; sie teilen sich dann
  nach Port in zwei Slices (Befehle; Abfragen und Speicher).
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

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

- Die Festlegung ändert die Signatur einer Operation oder eines Typs, nachdem `slice-147` den Signaturstand abgelegt
  hat — **Ausgang:** entfallen. Die Signaturen bleiben stabil, und der Signaturstand folgt in `slice-147`.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten und behoben. Der kombinierte Zielfall und der Mutant des fremden Quelltexts sind belegt.
- Der Slice wächst über drei Liefer-Punkte, weil die Lücken mehrere Ports treffen — **Ausgang:** entfallen. Die
  Fallgruppen und der Speicherfall bleiben innerhalb des geplanten Schnitts.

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

- **Was hat funktioniert:** Die Objekt- und Relationsfälle belegen Fehlerform, Zielprüfung und Seitenbildung. Ein
  lesbares Ende
  macht ein nicht lesbares Gegenende nicht sichtbar. Unlesbare Relationen begründen weder Seitenplätze noch Cursor.
  Die Speicherfälle prüfen beide Richtungen mit einem unbelegten Einstieg, die Löschfälle auch den Bestand ohne
  ausgehende Relationen.
- **Was ging anders als geplant:** Der Review ergänzte den kombinierten Fall für unlesbares Ziel und fehlendes
  Löschrecht. Der
  Fehlervergleich normalisiert ausschließlich die angefragte Kennung. Im ersten JVM-Lauf zeigte der Quellmutant auch
  die neue Rückwärtsseite. Seine erwartete Fallmenge enthält diese Seite.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten auf `6bb85616` mit Exit 0.
  [Code-Review](../../../reviews/2026-12-08-slice-180-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-180-code-review-r2.md) ·
  [Katalognachschau](../../../reviews/2026-12-08-slice-180-slice-216-katalog-nachschau.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-180-verifikation.md).
- **Steering-Loop-Eintrag:** Der Fall prüft die Meldung über fremde und unbekannte Objekte bei gleicher Anfrageaussage.
  Ein Echo der angefragten Kennung und eine Aussage aus einem gefundenen, fremden Datensatz lassen sich getrennt prüfen.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt den Beleg dieses Slice.
- **Folge-Slices:** Die produktive ausgeführte Regelentscheidung und die Prüfung am konkreten Relationstripel trägt
  `wave-004-kern`. `slice-181` und der jeweilige produktive Policy-Aufbau liefern diese Nachweise.
- **Risiken aus §6:** Die Ausgänge stehen bei den einzelnen Risiken.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die DoD sagt nur zu, was die Spezifikation am Port festlegt;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit Einbau, der ihn rot färbt;
`BEO-ALL/uebergebener-befund-ohne-traeger` (offen): was dieser Plan benennt, trägt eine Kennung in `open/`.

**Sicht und Gate:** Der spezifizierte Anwendungsfall entscheidet Berechtigung und Beziehungsregeln. Am Speicher
sind Fremdschlüssel und Wirkung der Transaktion prüfbar. Die vorhandenen GF-Verträge behalten ihre
öffentlichen Typen, Kataloge und Fehlercodes. `make contract-test` meldet die Vertragsfälle mit ihren Grenzen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
