# Slice slice-040: Eigene Regel berechnet ein Attribut; dauerhafte Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-004` · `SPEC-027` · `SPEC-213` · `SPEC-460` · `SPEC-461` · `SPEC-463`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-040`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine deklarative Regel aus einem eigenen Regelpaket der Referenzanwendung berechnet ein Attribut der
Identität, und jede Änderung, die es betrifft, rechnet es über einen dauerhaften Auftrag neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zuweisung und Entzug der Rolle — `slice-042`. Eine Regel weist keine Rolle zu: Ihre Wirkungen sind abschließend, und
  `REQUEST_ACTION` führt nichts aus (`SPEC-186` Nr. 4, `SPEC-461` Nr. 4); eine Zuweisung mit Herkunft `RULE` entsteht
  allein aus einem Prozess desselben Pakets (`SPEC-225` Nr. 7 a), `SPEC-309` Nr. 4, `SPEC-401`).
- Prozesse — `slice-042` für den dünnen Weg, `wave-004-kern` für den Rest.
- Skalierungsmessung — `slice-043`; sie misst die Warteschlange dieses Slice.
- Unterschrift und Freigabe von Regelpaketen — `wave-004-kern`; auf dem Weg eine benannte Grenze (§3).
- Provisionierung der Rolle — `slice-041`.
- Neuberechnung mit Messaging-Adapter — `wave-006-adapter`; ohne Broker entstehen die Aufträge im Commit der Mutation.
- Nachholen ohne Ereignis aus den offenen Urhebern (`SPEC-386` Nr. 8 e)) — `wave-004-kern`; die offenen Urheber gehören
  zu den Zählern, die schon `slice-039` benannt statt gebaut hat.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Das Regelpaket der Referenzanwendung wird übergeben, nach Form, Typen und Zyklen geprüft und aktiviert; ein
      fehlerhaftes Paket wird abgewiesen, ohne dass etwas gespeichert wird; durch Tests belegt
      ([LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).
      Beleg: Verifikation, DoD-Tabelle Zeile 1 mit Rot-Belegen M7a, M7b, M11 und M12.
- [x] Anlage und Änderung einer Identität legen im Commit der Mutation einen deduplizierbaren Neuberechnungsauftrag an;
      ein Worker im Prozess der Anwendung schreibt den Wert über die Object-Komponente mit neuer Objektversion,
      Outbox-Eintrag und Glied der Audit-Kette zurück, nicht als versionierten Command (§3, Ergänzung nach dem Review
      zu F-8), und die Änderung eines gelesenen Attributs rechnet neu. Nachweis über `make durchstich`
      ([LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)).
      Planänderung bei der Closure (V-1, §7). Beleg: Verifikation Zeile 2 mit Rot-Belegen M1, M8a und M8b; „im Commit
      der Mutation“ belegt der Fall aus `8be3961` (V-2, §7); `make durchstich` im Closure-Lauf (§7).
- [x] Ein abgebrochener Auftrag wird nach Ablauf seiner Lease erneut verarbeitet, ohne doppelte wirksame Änderung,
      auch wenn zwei Worker dieselbe Warteschlange verarbeiten; durch Tests belegt. Beleg: Verifikation Zeile 3 mit
      Rot-Beleg M2 und Gegenprobe M13; Fencing des Fehlerpfads im Fall aus `8be3961` (V-3); dass beide Worker
      arbeiten, zeigen allein die Proben R1 und R2 der Verifikation (V-4, §7).
- [x] `make gates` grün. Beleg: Verifikation (Stand `93a402d`); Closure-Lauf auf `175fc3f` (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report und Nachschau vom 2026-12-01 auf open-iam-w1, Implementer auf open-iam-w3; zu den Commits nach der
      Verifikation ohne Report siehe §7.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: `docs/developer/bauen-und-testen.md`
      (`ee35bb8`), Spezifikation (`1c23f1e`, `ed37348`), Zeile von `make durchstich` in `harness/README.md` (`f1c0883`,
      V-6).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, `blf-model` | update | Ports, Verträge und Datentypen, die der Weg aufruft |
| Regel- und Auswertungsmodule des Kerns (`blf-rules`, `blf-catalog`, `blf-engine`) | neu / update | Paket, Ausdrücke, Regel und Neuberechnung — der Weg, so dünn wie möglich |
| `blf-persistence-postgresql` | update | Aufträge, Mandantenliste, Datensätze des Katalogs |
| Regelpaket der Referenzanwendung | neu | Eigene Regel eines Anwenders |
| Schema der Referenzanwendung, `tools/repo/durchstich.sh` | update | Paket, Aufträge, berechnetes Attribut |
| `spec/specification.md` | update | Was der Code zeigt |
| Tests | neu | Paket, Neuberechnung und Wiederholung nach [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |

Ansatz:

- Die Regel steht ausschließlich deklarativ im Paket; Code des Anwenders läuft nicht im Kern.
- Das Paket führt zunächst die Regel des berechneten Attributs; `slice-042` ergänzt in einem späteren Stand die Regel
  `DECIDE` und die Prozesse.
- Die Warteschlange ist die, die `slice-043` misst: dauerhaft, deduplizierbar, mit Lease und Versuchszähler (`SPEC-004`,
  `SPEC-213`); mehrere Worker-Replikate auf einer Datenbank sind ihr Normalfall. Was `SPEC-004` b) offen lässt, etwa
  ob Übernahme und Abschluss gebündelt committen, wählt der Lauf und nennt es in §7 als Wahl, nicht als Vorgabe; die
  Wahl bestimmt die Quote der Messung.
- Benannt statt gebaut, vor dem ersten Code bekannt: Unterschriften und Freigabe des Pakets (`SPEC-041`, `SPEC-463`
  Nr. 6 und 7); Pfade über Relationen (`SPEC-186` Nr. 3), weil der Weg keine Relationen hat; der Aktivierungsauftrag
  für schon bestehende Objekte; Quarantäne und Wiederaufnahme über `RecalculationJobPort` (`SPEC-489`). Der Lauf ergänzt
  die Liste in Schritt 4 Nummer für Nummer gegen `SPEC-004`, `SPEC-461` und `SPEC-463`, bevor Code entsteht.
- Erprobt die vorgeschlagenen [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
  [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md); sie sind keine Vorbedingung.
  [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) erprobt der Weg nicht, weil er ohne
  Unterschriften läuft.

Plan des Laufs (Schritt 4). Was der Weg aufruft, und nichts darüber hinaus:

- `blf-api`: `RuleCatalogPort` (`submit` mit den Bytes der Datei, `activate`), `BackgroundWorkPort` (`runDue`),
  `RecalculationStore` (`find`, `findByCause`, `insert`, `update`, `due`), `TenantRegistry.list`, `RecordStore` um
  `get`, `update` und `find` ergänzt; `CatalogView` nennt die aktiven Stände und den Inhalt eines Stands;
  `AttributeDeclaration.calculated`; `ResourceKind.TENANT`; Fehlercodes des Wegs; `AuditEventDraft` um
  `rulePackageId` und `rulePackageVersion`.
- `blf-model`: strenges Lesen der Paketdatei (`SPEC-463` Nr. 1 und 2), kanonische Form und Digest (Nr. 3 und 4),
  Datentypen von Ausdruck und Regel (`SPEC-460` Nr. 1, `SPEC-457` Nr. 4).
- `blf-rules`: Typprüfung gegen die Snapshots, `dependencyGraph`, höchstens ein Schreiber je Attribut und Zyklen
  (`SPEC-461` Nr. 2). `blf-engine`: Auswertung der Ausdrücke; Anlage der Aufträge im Commit der Mutation; Umsetzung von
  `BackgroundWorkPort` für `RECALCULATION` mit Übernahme, Zurückschreiben und Abschluss; Worker im Paket
  `adapter.driving`. `blf-catalog`: `RuleCatalogPort` über `RecordStore` (`SPEC-041` g) und h), `SPEC-446` Nr. 5).
- `blf-persistence-postgresql`: `RecalculationStore`, `TenantRegistry.list`, `RecordStore.get`, `update`, `find`.
- `referenzanwendung/`: Regelpaket `anzeigename.json` (berechnetes Attribut `display_name` aus `given_name` und
  `family_name`), Komposition mit Katalog und Worker, Tabellen als angehängter Block in `durchstich.sql`, Fälle im
  Durchstich-Test.
- `spec/specification.md`: Präzisierung von `SPEC-004` (Wahl zu b), Grundeinstellung der Worker) und
  [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2 (gelesenes Attribut), eigener Commit.

Wahlen dieses Laufs, die `SPEC-004` b) und `SPEC-486` offen lassen:

- **Übernahme gebündelt, Abschluss je Auftrag.** Eine Transaktion übernimmt bis zu einer Gruppe fälliger Aufträge
  (`due` sperrt die gelieferten Zeilen und überspringt gesperrte; je Auftrag Compare-and-Set auf `leaseVersion`,
  `attempts` + 1) und schreibt fest, bevor einer verarbeitet wird. Je Auftrag schreibt danach eine Transaktion den Wert
  zurück und setzt `COMPLETED` per Compare-and-Set auf die eigene `leaseVersion`; scheitert es, rollt das
  Zurückschreiben mit zurück (`SPEC-213`). Ein Fehler der Auswertung setzt den Auftrag nach `PENDING` mit Backoff, ab
  `MAX_RECALC_ATTEMPTS` nach `QUARANTINED`.
- **Grundeinstellung**, je konfigurierbar: ein Faden je Replikat (`RECALCULATION_WORKER_THREADS` = 1), 16 Aufträge je
  Übernahme (`RECALCULATION_CLAIM_SIZE` = 16), Wartezeit ohne Fälliges 1 s, Lease `ORDER_LEASE_DURATION`.
- **Auftrag nur bei gelesenem Attribut.** Eine Änderung legt für einen Stand einen Auftrag an, wenn sie ein Attribut
  ändert, das eine Regel des Stands am Objekt liest; eine Anlage immer, wenn eine Regel des Stands den Typ liest. Das
  Zurückschreiben legt so für dasselbe Paket keinen weiteren an.
- **Korrelationskennung des Zurückschreibens** ist die `jobId` des Auftrags; Urheber der Zeilen sind die `causes` des
  Auftrags, Handelnder im Audit `system`/`recalculation`.

Benannt statt gebaut, Nummer für Nummer (was nicht genannt ist, ist gebaut):

- `SPEC-004`: e) der Code `RECALCULATION_ATTEMPTS_EXHAUSTED` steht an keinem Feld, die Metrik (`SPEC-490`) fehlt;
  f) Wiederaufnahme, `RecalculationJobPort` (`SPEC-489`); g) Verlängern der Lease während der Bearbeitung; h) Prüfung
  auf Vorteile mit vereinigten und offenen Urhebern (`SPEC-386` Nr. 8 b) und e), Nr. 9 a)), Rechtezähler; Vereinigen der
  Urheber bei einem schon vorhandenen gleichen Auftrag.
- [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation): Nr. 1 und 2 Ursachen aus Relationen und
  ruhenden Relationen, Pfade (`SPEC-186` Nr. 3); Nr. 3 Weg mit Messaging-Adapter; Nr. 4 Aktivierungsauftrag für schon
  bestehende Objekte; Nr. 5 Nachholen ohne Ereignis, offene Urheber (`SPEC-386` Nr. 8 e)). Vorabprüfung berechneter
  Attribute im Speicher (`SPEC-386` Nr. 4 f), `SPEC-404` Nr. 3).
- `SPEC-441` Nr. 6: von `RecalculationStore` allein die fünf Operationen oben. `SPEC-486`: allein `RECALCULATION`,
  jede andere Arbeit `SCHEMA_VALIDATION_FAILED`; `NOT_INITIALIZED`; Contract-Szenarien (Nr. 4).
- `SPEC-460`: Typen allein `TEXT`, `BOOLEAN`, `INTEGER`; Knoten allein `literal`, `attr` ohne `path` und ohne `$id`,
  `concat`, `trim`, `lower`, `upper`, `coalesce`, `if`, `eq`, `ne`, `and`, `or`, `not`, `isNull`, `exists`; jede andere
  Funktion weist die Übergabe mit `RULE_PACKAGE_REJECTED` ab. Budgets nach `SPEC-043` außer der Tiefe (Nr. 11),
  `EVALUATION_TIMEOUT`, unbestimmte Werte (`SPEC-340` Nr. 7).
- `SPEC-461`: Nr. 1 und 3 bis 5 — Regeln `REJECT`, `DECIDE` und `REQUEST_ACTION` weist die Übergabe ab (Validierung,
  Entscheidung und `slice-042`); `DecisionTrace` und `evaluations` im Audit.
- `SPEC-463`: Nr. 1 `processes`, `processAborts`, `segregationRules` und `policyModel` weist die Übergabe ab;
  Nr. 6 und 7 Unterschriften und Freigabenachweis — `submit` nimmt allein die Bytes der Datei.
- `SPEC-041`: a) bis f) Unterschriften, Allowlist, `installationId` und `scope`, Verschiedenheit der Personen;
  g) (1) und (2) Entgegennahme nur mit Unterschrift, `signatures` der Entgegennahme; h) `ruleApproval` im Ereignis;
  i) Audit beim Laden — ein Stand, dessen Digest oder Typprüfung beim Laden scheitert, bricht den Vorgang ohne
  Ereignis ab.
- `SPEC-027`: `causes` des Lifecycle-Eintrags; Pakete der Installation und Berechtigungsmodelle.
- `SPEC-446`: Nr. 2 Schemaressourcen (die Tabellen stehen in `durchstich.sql`); Nr. 3 von `RecordStore` allein `get`,
  `insert`, `update` und `find` über den Primärschlüssel mit `equals` und `limit`.

Fortgeschrieben nach dem Code (Schritt 5 → 4):

- Der Auftrag führt `typeId`, weil die Objekte je Typ in eigenen Tabellen liegen; `SPEC-004` nennt es seitdem.
- Absicherung von Abschluss und Fehlerpfad allein durch das Compare-and-Set auf die `leaseVersion`. Eine zweite
  Prüfung der `leaseVersion` unter der Zeilensperre machte jede der beiden Stellen bei einer Mutation wirkungslos.
- `activate` mit einem Stand, den der Katalog nicht entgegengenommen hat (auch mit anderem Digest), ist
  `RULE_PACKAGE_INTEGRITY_FAILED`; `SPEC-041` e) nennt den Code für einen falschen Digest, für einen unbekannten
  Stand nennt die Spezifikation keinen. Eine Form der Kennungen außerhalb von `SPEC-463` Nr. 1 a) und 4 weist vor der
  Transaktion ohne Ereignis ab, wie die Formprüfung der Object-Komponente.
- `rulePackageId` und `rulePackageVersion` gehen in den Hash eines Kettenglieds allein ein, wo das Ereignis sie führt;
  den kanonischen Inhalt legt die Spezifikation weiter nicht fest (offene Spec-Lücke aus der Closure von `slice-039`).
- Grenze von `TenantRegistry.list`: Das Auslassen von `DELETED` prüft kein Fall; der Läufer arbeitet allein in
  Mandanten in `ACTIVE`.
- Den Worker hält `close` per Unterbrechung des Fadens an; ein laufender JDBC-Aufruf endet davor regulär.

Fortgeschrieben nach dem Review (`docs/reviews/2026-12-01-slice-040.md`):

- F-1: `activate` prüft `SPEC-041` g) (3) wie `submit`; zu `(packageId, version)` wird höchstens ein Digest aktiviert.
- F-2: Verarbeitung und Fehlerpfad lesen den Mandantensatz geteilt gesperrt in ihrer Transaktion, vor Auftrag und
  Objekt; in einem Mandanten, der nicht `ACTIVE` ist, bleibt der übernommene Auftrag unverändert, bis seine Lease
  abläuft. Seine nächste Übernahme zählt einen weiteren Versuch.
- F-3: Katalog und Läufer wiederholen bei `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`; der Adapter bildet eine
  Eindeutigkeitsverletzung auf `CONFLICT` ab (`SPEC-441` Nr. 2 d)). Grenze: auch eine aus einem Fehler des Aufrufers;
  `RecordViolation` (`SPEC-446` Nr. 3 g)) führt der Adapter nicht.
- F-4: Grundeinstellungen als `SPEC-510` bis `SPEC-512`. F-6: `AuditEventDraft` lässt sich mit nur einem der beiden
  Felder des Stands nicht bilden.
- Benannt statt gebaut, ergänzt: `TenantRegistry.list(tx)` ohne den Filter `state?` und mit festem Auslassen von
  `DELETED` (`SPEC-441` Nr. 3, F-5); das Zurückschreiben als versionierter Command `RecalculateObject.v1` über den
  `CommandLedger` (F-8, Hinweis für die Bestätigung von
  [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
  [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)).
- Nach der Verifikation (`docs/reviews/2026-12-01-slice-040-verifikation.md`): Das Zurückschreiben als versionierter
  Command ist nicht gebaut, obwohl DoD Punkt 2 es zusagt (V-1); den Ausgang (Planänderung) trifft die Closure.
  `RecalculationWorker` weist eine Wartezeit, die nicht mehr als 0 ist, und weniger als einen Faden beim Bau ab (V-5).
- F-7: [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2 löst bei einem Pfad ohne
  Relationsschritt nach geändertem gelesenem Attribut aus, bei einem Pfad mit Relationsschritt weiter nach dem Typ;
  den zweiten Maßstab legt fest, wer die Pfade baut.

Tests (Belege der DoD):

- DoD 1: Lesen, kanonische Form (Digest von `SPEC-464`) und Abweisungen in `blf-model`; Typ- und Zyklusprüfung in
  `blf-rules`; Übergabe, Aktivierung und Abweisung ohne Speichern in `blf-catalog`; im Durchstich gegen PostgreSQL.
- DoD 2: Anlage und Deduplizierung der Aufträge, Auswertung und Zurückschreiben in `blf-engine`; im Durchstich Anlage,
  Änderung eines gelesenen und eines nicht gelesenen Attributs, Mandantentrennung der Aufträge.
- DoD 3: Lease-Ablauf und Fencing mit zwei Läufern in `blf-engine`; im Durchstich zwei Worker auf einer Datenbank und
  ein Auftrag mit abgelaufener Lease.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-039` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Regelweg und Messung passen nicht in einen Lauf; die Messung wird ein eigener Slice.
  **Grund des Übergangs:** eingetreten, und mehr als benannt: Der Plan war nicht baubar, weil eine Regel keine Rolle
  zuweist und §1 Prozesse ausschloss. Die Messung ist `slice-043`, Zuweisung und Entzug sind `slice-042`.
- `in-progress` → `next`: Paket und dauerhafte Neuberechnung passen nicht in einen Lauf; das Laden des Pakets wird ein
  eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Die Regelform der Spezifikation trägt das berechnete Attribut nicht.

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

- Die Skalierungszusage hält auch mit mehreren Mandanten nicht — **Ausgang:** entfallen: Die Messung ist nicht mehr
  Gegenstand dieses Slice; das Risiko steht wortgleich in `slice-043` §6.
- Die Regelsprache der Spezifikation reicht für die Zuweisung nicht — **Ausgang:** entfallen: Die Spezifikation trägt
  die Zuweisung, über einen Prozess desselben Pakets statt über die Regel (`SPEC-401`, `SPEC-464`); der Fehler lag im
  Plan, der Prozesse ausschloss. Die Zuweisung ist Gegenstand von `slice-042`.
- Was der Weg von Paket und Neuberechnung auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** weiter offen: → `BEO-ALL/auslassung-ohne-benennung` im Register (Begründung in §7).
- Eine Wahl dieses Laufs an der Warteschlange wird zur Vorgabe der Messung in `slice-043`
  (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) — **Ausgang:** entfallen (Begründung in §7).
- Der Neuschnitt verliert eine in diesem Plan festgehaltene Entscheidung (`BEO-ALL/umschnitt-verliert-entschiedenes`)
  — **Ausgang:** entfallen (Begründung in §7).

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

- **Was hat funktioniert:** Der Weg läuft: Das Paket `anzeigename.json` der Referenzanwendung wird übergeben, geprüft
  und aktiviert, ein fehlerhaftes abgewiesen, ohne dass etwas gespeichert wird. Anlage und Änderung einer Identität
  legen im Commit der Mutation einen Auftrag an, der Worker rechnet `display_name` neu und schreibt mit Kettenglied
  zurück; zwei Worker, Lease-Ablauf und verlorene Lease enden ohne doppelte wirksame Änderung. `make durchstich` im
  Closure-Lauf auf `175fc3f`: Exit 0, `DurchstichTest` 7 und `NeuberechnungTest` 10 Fälle, 0 Fehler. Jede Mutation an
  Deduplizierung, Fencing beim Abschluss, Mandantenfilter, Mandantenzustand, zweitem Digest, Wiederholung bei
  `CONFLICT` und Zyklusprüfung wurde aus dem behaupteten Grund rot (Verifikation M1, M2, M4a bis M9, M11, M12).
  `make gates` im Closure-Lauf auf `175fc3f` mit dieser Notiz: Exit 0.
- **Wahl, nicht Vorgabe** (§3, Ansatz): Übernahme gebündelt, Abschluss je Auftrag; ein Faden je Replikat, 16 Aufträge
  je Übernahme, 1 s Wartezeit ohne Fälliges. Die Spezifikation führt die Wahl seitdem als `SPEC-004` j) und `SPEC-510`
  bis `SPEC-512`; das Review hat sie als Präzisierung ohne Zusage über das Lastenheft hinaus gelesen (Antwort 1). Sie
  bestimmt die Quote der Messung in `slice-043`; eine andere Wahl, etwa Übernahme und Abschluss in einer Transaktion,
  ist nicht gebaut und nicht gemessen.
- **Was ging anders als geplant:**
  - Der erste Plan war nicht baubar: Eine Regel weist keine Rolle zu, und §1 schloss Prozesse aus. Der Slice ging
    zurück nach `next/` (§4), Zuweisung und Entzug gingen an `slice-042`, die Messung an `slice-043`.
  - Zwei Prüfrunden mit Korrektur: Review mit 1 HIGH (F-1, zweiter Digest derselben Version bei `activate`), 2 MEDIUM
    und 3 LOW, Nachschau ohne neuen HIGH, MEDIUM oder LOW, Verifikation mit 1 MEDIUM (V-1) und 5 LOW. Die Korrekturen
    zu F-2 und F-3 brachten N-1 und N-2 mit, beide INFO und als Grenze genannt.
  - Die Liste „benannt statt gebaut“ war dreimal unvollständig (F-5, F-8, V-5), und DoD Punkt 2 sagte zu, was F-8
    danach in §3 als nicht gebaut führte (V-1).
  - Vier tragende Stellen hielten im Code, ohne dass ein Fall auf ihren Bruch reagierte. Zwei fand der Implementer mit
    Mutationen: zwei Prüfungen der `leaseVersion`, die sich gegenseitig verdeckten (`b9fea52`), und Fencing und
    `RecordStore` ohne Fall gegen PostgreSQL (`6a93c8d`). Zwei fand die Verifikation (V-2, V-3).
  - Ein Mutationslauf des Implementers setzte die Arbeitskopie zurück und löschte dabei nicht committete Änderungen
    desselben Laufs. Quelle ist der Bericht des Implementers an diese Closure; im Repository bleibt keine Spur.
- **Reviews:** `docs/reviews/2026-12-01-slice-040.md` (Stand `ee35bb8`), Nachschau
  `docs/reviews/2026-12-01-slice-040-nachschau.md` (Stand `5d869e7`), Verifikation
  `docs/reviews/2026-12-01-slice-040-verifikation.md` (Stand `5d869e7` auf `93a402d`).
- **Planänderung zu V-1 (DoD Punkt 2):** Entschieden: den Wortlaut auf das Gebaute ziehen, den Command nicht bauen.
  - Alt: „ein Worker im Prozess der Anwendung schreibt den Wert als versionierten Command mit Glied der Audit-Kette
    zurück“. Neu: „ein Worker im Prozess der Anwendung schreibt den Wert über die Object-Komponente mit neuer
    Objektversion, Outbox-Eintrag und Glied der Audit-Kette zurück, nicht als versionierten Command“. Die Stelle in §3
    ist „Fortgeschrieben nach dem Review“, Punkt „Benannt statt gebaut, ergänzt“ (F-8), und der Satz „Nach der
    Verifikation“ dort.
  - Der `CommandLedger` (`SPEC-443`) steht seit `slice-039` §7 als erste offene Abweichung des Wegs, übergeben an den
    Closure-Trigger der Welle; Anlage und Änderung der Object-Komponente schreiben ebenfalls ohne ihn. Ihn allein für
    das Zurückschreiben zu bauen, hieße eine Hälfte des Schreibwegs mit Ledger und die andere ohne zu führen, und
    entscheiden würde damit dieser Slice, was der Welle übergeben ist.
  - Was das Lastenheft zusagt, hält ohne den Command:
    [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) verlangt
    Auftrag, deterministische Aktualisierung, nachvollziehbare auslösende Version und keine doppelte wirksame Änderung,
    nicht die Form des Zurückschreibens. „Als versionierte Commands“ steht in
    [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) und in den Proposed-ADRs
    [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
    [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) Nr. 3; diese Abweichung steht in der
    übergebenen Liste unten.
- **Commits nach der Verifikation ohne Review-Report (`8be3961`, `f1c0883`, `175fc3f`):** Entschieden: keine weitere
  Nachschau.
  - Seit der Nachschau ist kein HIGH offen; die drei Commits schließen V-2, V-3, V-5 und V-6, alle LOW. Die Welle sieht
    eine zweite Runde nur bei HIGH vor (`wave-010-durchstich` §1), und die lief wegen F-1.
  - Produktionscode ändert allein `8be3961`: zwei `require` beim Bau von `RecalculationWorker` (V-5) und der Text einer
    Meldung in `RecalculationRunner`; dazu je ein Fall zu V-3 und V-5 in `RecalculationTest` und ein Fall zu V-2 in
    `NeuberechnungTest`. `f1c0883` ändert die Zeile von `make durchstich` in `harness/README.md` und §3, `175fc3f`
    allein Stempel, die `make test` schrieb (AGENTS.md §3.8).
  - Die Fälle zu V-2 und V-3 übernehmen Aufbau und Zusicherung der Proben, mit denen die Verifikation unter M10 und M3
    rot wurde; bei dieser Closure gegen den Bericht gelesen. Dass die Fälle selbst unter ihrer Mutation rot werden,
    meldet der Implementer; anders als bei `slice-039` und `slice-004` hat das kein anderer Kontext nachgefahren. Das
    ist die Grenze dieser Entscheidung. Die Zusagen selbst hat die Verifikation mit ihren Proben belegt.
  - Die DoD-Zeile „Review“ stützt sich auf Report und Nachschau. Dieselbe Lesart wie bei `slice-039` und `slice-036`
    (dort V-4) und bei `slice-004` (W-2).
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-010-durchstich`: Vor dem ersten Code hält der Plan jeden Liefer-Punkt der DoD gegen „benannt statt gebaut“,
  die eigene Liste in §3 und die übergebenen Listen der Vorgänger; was dort steht, sagt die DoD nicht zu. Ergänzt der
  Lauf die Liste, prüft er die DoD im selben Commit. Anlass ist V-1: Den `CommandLedger` führte `slice-039` als nicht
  gebaut, DoD Punkt 2 sagte ihn zu, F-8 benannte ihn in §3, und erst die Verifikation sah den Widerspruch.
  `BEO-ALL/auslassung-ohne-benennung` erreicht mit diesem Slice 3×; Ausgang und Zielort weist der Lese-Schritt zu.
  Dazu eine Arbeitsregel für denselben Lese-Schritt: Mutationsproben laufen allein auf committetem Stand oder in einer
  Wegwerfkopie, wie es das Review dieses Slice tat. `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` erreicht damit
  3×. Kein Zielort und kein Herkunfts-Anker hier: Verkörpert ist mit diesem Slice nichts
  (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-040.md` in `BEO-ALL/auslassung-ohne-benennung` ergänzt (F-5, F-8, V-5) — 3×, Schwelle erreicht.
    Der Stand bleibt `offen` bis zum Lese-Schritt der Welle (Vorschlag im Steering-Loop-Eintrag).
  - `evidence/slice-040.md` in `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` ergänzt — 3×, Schwelle erreicht. Als
    dieselbe Beobachtung gelesen: Ein Lauf, der einen festen Stand voraussetzt, und Änderungen eines anderen
    Arbeitsschritts teilten eine Arbeitskopie, und der eine überschrieb den anderen still. Stand `offen` bis zum
    Lese-Schritt; der Beleg stützt sich allein auf den Bericht des Implementers.
  - `evidence/slice-040.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (N-1, N-2) — 10×, Stand bleibt
    `verkörpert`. Wie bei `slice-004` benannt: Die verkörperte Regel steht im Abschnitt Spec-Review des
    Reviewer-Skills, dieses Auftreten ist ein Code-Slice.
  - `BEO-ALL/tragende-stelle-ohne-fall/` neu angelegt (`b9fea52`, `6a93c8d`, V-2, V-3) — 1×.
  - `BEO-ALL/dod-sagt-ungebautes-zu/` neu angelegt (V-1) — 1×.
  - Geprüft und nicht zitiert: `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` und
    `BEO-ALL/umschnitt-verliert-entschiedenes` — Risiken 4 und 5, beide entfallen.
    `BEO-ALL/abweichung-gedeckt-von-proposed-adr` — F-8 und V-1 weichen von
    [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
    [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ab, beide Proposed, nicht von einer
    Accepted-ADR. `BEO-ALL/aussage-ueber-den-messumfang-hinaus` — V-4 betrifft einen Fall der Suite, keinen
    Messbericht.
  - Über der Schwelle stehen neu `auslassung-ohne-benennung` und `zwei-gegenstaende-in-einer-arbeitskopie`, dazu die
    schon verkörperte `korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine neuen. Folge dieser Closure: Mit diesem Slice in `done/` ist der Start-Trigger von
  `slice-042` erfüllt und die erste Bedingung von `slice-043`; dessen zweite, die Festlegung der Messgrößen in der
  Spezifikation (`slice-043` §4), hängt nicht an diesem Slice. Die Übergänge sind nicht Teil dieser Closure.
- **Befunde ohne Korrektur im Code, je Ausgang:**
  - V-4 (LOW, mit F-10) — **weiter offen**, Folge `slice-043`: Der Fall „zwei Replikate auf einer Datenbank“ belegt
    das Ergebnis, nicht die Verteilung. Dass beide Worker arbeiten, zeigen die Proben R1 und R2 der Verifikation (je 20
    von 40 Aufträgen). `slice-043` misst mit einem und zwei Replikaten und protokolliert jede Zuteilung (DoD Punkte 1
    und 2); trägt die Warteschlange zwei Replikate nicht, ist das dort eine Rückführung (§4).
  - F-9 und V-9 (INFO) — **weiter offen:** Die Fälle gegen PostgreSQL für Fencing, Mandantenfilter, Mandantensperre und
    `23505` laufen allein in `make durchstich`, das kein Gate ist; bis zur Aufnahme fängt eine Regression nur, wer das
    Target fährt. Trigger: Das Target des ganzen Wegs aus `slice-044` liegt vor (Closure-Trigger der Welle, zweiter
    Punkt); dann entscheidet der Operator bei der Closure der Welle, ob es oder `make durchstich` in `make gates`
    kommt.
  - V-11 (INFO) — **bewusst stehen gelassen:** `make doc-commits` und `make doc-immutable` laufen im `git worktree`
    nicht; beide stammen aus Werkzeug-Fragmenten. Bei dieser Closure aus der Haupt-Arbeitskopie gefahren, Bereich
    `fb58f55..175fc3f` (57 Commits): je Exit 0, 0 Befunde.
  - N-1 (INFO) — **bewusst stehen gelassen:** Im ruhenden Mandanten wirkt der Auftrag nicht; er verzögert die
    Wiederaufnahme um höchstens eine Lease. §3 nennt es (F-2), die Verifikation bestätigte es im Durchstich.
  - N-2 (INFO) — **bewusst stehen gelassen** bis `RecordViolation` (`SPEC-446` Nr. 3 g)) im Adapter steht; §3 nennt es
    als Grenze (F-3). Der Adapter wird in `wave-003-persistenz` vollständig.
  - F-11 (INFO) — **bewusst stehen gelassen:** Der Läufer filtert selbst auf `ACTIVE`; das Auslassen von `DELETED` in
    `TenantRegistry.list` ist Grenze in §3 und wird für den ersten Aufrufer tragend, der sich darauf stützt.
  - V-7 (INFO) — **bewusst stehen gelassen:** Plan-Zeile ohne Gegenstück im Code, ohne Wirkung; das Schema kommt über
    `Basiskomposition.schema()` aus `durchstich.sql`.
  - V-8 (INFO) — **bewusst stehen gelassen:** Beide Hälften des Zyklus über zwei Pakete haben rote Fälle, die
    Zyklusprüfung (M11) und die Prüfung mit den aktiven Ständen anderer Pakete (M12); die Verbindung belegt die Probe
    der Verifikation.
  - V-10 (INFO) — **übergeben, ohne eigenen Slice:** Die Deduplizierung in der Datenbank wird tragend mit wiederholter
    Zustellung (`wave-006-adapter`) oder dem Aktivierungsauftrag (`wave-004-kern`); beide stehen in §1 bzw. §3 als
    nicht gebaut.
  - F-5, F-7 und F-8 (LOW, INFO) gehen mit der Liste unten.
- **Offene Abweichungen zwischen Spezifikation und Code — hier nicht entschieden, übergeben an den Closure-Trigger
  von `wave-010-durchstich` (§3, dritter Punkt):**
  1. Die Liste „Benannt statt gebaut, Nummer für Nummer“ in §3.
  2. Ihre Ergänzungen nach dem Review: `TenantRegistry.list(tx)` ohne den Filter `state?` (F-5, `SPEC-441` Nr. 3) und
     das Zurückschreiben ohne `CommandLedger` und ohne `RecalculateObject.v1` gegen
     [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) „als versionierte Commands“ (F-8, V-1).
  3. Zwei Auslöse-Maßstäbe in [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2 (F-7);
     den zweiten legt fest, wer die Pfade baut.
  4. `RecordViolation` führt der Adapter nicht (N-2).

  Hinweis für die Annahme von
  [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) und
  [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md): Der Weg erprobt beide ohne versionierte
  Commands (Punkt 2) und ohne `RECALCULATION_ATTEMPTS_EXHAUSTED` an einem Feld. Die offene Spec-Lücke zum kanonischen
  Inhalt eines Audit-Ereignisses aus `slice-039` bleibt offen; `rulePackageId` und `rulePackageVersion` gehen allein
  in den Hash ein, wo das Ereignis sie führt (§3).
- **Risiken aus §6:**
  1. Skalierungszusage mit mehreren Mandanten — **entfallen:** wie in §6; das Risiko steht wortgleich in `slice-043`
     §6.
  2. Regelsprache trägt die Zuweisung nicht — **entfallen:** wie in §6; die Zuweisung ist Gegenstand von `slice-042`.
  3. Auslassung in der Liste — **weiter offen:** → `BEO-ALL/auslassung-ohne-benennung`, 3×. Eingetreten ist es dreimal
     (F-5, F-8, V-5). In diesem Slice ist jede der drei nachgezogen: F-5 und F-8 stehen in §3, V-5 ist gebaut. Das
     Muster aber wiederholt sich über Slices, und die Antwort darauf ist eine Regel, die der Lese-Schritt der Welle
     zuweist, kein Folge-Slice.
  4. Wahl wird Vorgabe der Messung — **entfallen:** Die Wahl steht in §7 als Wahl und in der Spezifikation als
     Präzisierung (`SPEC-004` j), `SPEC-510` bis `SPEC-512`), vom Review als solche gelesen; sie ist damit keine
     stillschweigende Festlegung eines Laufs mehr. Was die Messung aus offenen Größen macht, trägt `slice-043` §6 mit
     demselben Eintrag.
  5. Der Neuschnitt verliert eine Entscheidung — **entfallen:** Jede Festlegung des Plans vor dem Neuschnitt hat einen
     Träger: Zuweisung und Entzug in `slice-042`, die Messung mit mindestens zwei Mandanten und die Festlegung von
     Fäden, Mandanten und Arbeitsmenge in der Spezifikation in `slice-043` (§4 und DoD), die Entscheidung über die
     Folge für [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) im
     Closure-Trigger der Welle, die Abgrenzungen (Unterschrift und Freigabe, Provisionierung) in §1. Geändert, nicht
     verloren: Prozesse stehen statt in `wave-004-kern` für den dünnen Weg in `slice-042`.
- **Drei Paarungen:** prüft die Closure der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/auslassung-ohne-benennung` (1×),
`BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (1×) und `BEO-ALL/umschnitt-verliert-entschiedenes` (1×), je als
Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
