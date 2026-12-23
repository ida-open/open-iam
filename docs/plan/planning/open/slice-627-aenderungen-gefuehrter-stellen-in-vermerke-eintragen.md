# Slice slice-627: Änderungen geführter Stellen in Vermerke eintragen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 a) (1) „Führen“ ab Satz 2 und „Auftrag“ ·
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 · `SPEC-386` Nr. 8 e) ·
`SPEC-401` Nr. 4 a) (4) „Warten“ · `SPEC-441` Nr. 6 e) · `SPEC-340` Nr.
1 und Nr. 5 · `POL-E2E-058` (f), (g), (h), (l), (m) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ändert jemand eine Stelle, die ein Vermerk führt, steht seine Änderung im selben Commit am Vermerk, auch
wenn die Stelle gerade nicht auf dem Weg der Berechnung liegt. Der Vermerk erhält dann eine eigene Aufgabe zur
Neuberechnung.

**Warum vor dem Ende:** Erst wenn jede spätere Änderung einer geführten Stelle am Vermerk steht, darf eine jüngere
die ältere ablösen. Sonst verlöre `POL-E2E-058` (g) die Änderung von U.

**Sicherer Zwischenstand:** Wie bei [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md)
wird nichts abgelöst und nichts zusätzlich beendet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ablösen und kein neues Ende — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md).
- Keine Regel aus einem fremden Auftrag —
  [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md); eine Transaktion außerhalb der
  Berechnung ändert keine Regel.
- Kein Austritt und kein Port zum Bestätigen von Ruheeinträgen —
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md); hier zählt der Schreibweg
  `DormantRelationWriter`, über den beide laufen.
- Keine Suche nach Werten, die eine Stelle nicht führen —
  [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Alternative C.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Eintragen:** Jede Transaktion, die eine geführte Stelle ändert, trägt ihren Beitrag in jeden Vermerk des
      Mandanten ein, der sie führt, auf jedem Schreibweg.
- [ ] **Löschen:** Das Löschen eines Objekts trägt die Relationen ein, die es entfernt.
- [ ] **Auftrag:** Dieselbe Transaktion erhöht die `version` des Vermerks und legt eine Aufgabe für sein Attribut an.
      Ein Prozessschritt, dessen eigene Schreibung am Vermerk steht, wartet auf sie.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt`, `ObjectRelationWriter.kt`, `ObjectDeletionCleanup.kt`, `RecalculationScheduler.kt` | update | gemeinsamer Aufruf nach jeder festgeschriebenen Änderung; Aufgabe des Vermerks |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt` | update | Vermerke über `blockKeysBySites` finden und ergänzen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`: Abfrage aus [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md); `blf/core/blf-process/src/test/` | update | Aufgabe des Vermerks in der Abfrage zum Warten; Zellen W1 bis W3 |
| `iam/application/open-iam-identity/src/main/kotlin/io/github/pt9912/openiam/iam/identity/DormantRelationWriter.kt`, `IdentityMutationParticipant.kt` | update (bedingt) | nur soweit die Änderung eines Ruheeintrags die Engine heute nicht erreicht |
| `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/` (`RecalculationBlockJobsTest.kt`, `ObjectPortBlockDeletionTest.kt`, `BlockBaselineWorld.kt`), `iam/application/open-iam-identity/src/test/` | update | Zellen |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `referenzanwendung/src/durchstich/` | update | Zellen S2 und D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| N1 | Schreibwege: Objektbefehl, Relationsbefehl, Prozessbefehl, Lauf einer Quelle, erneut angewendete Löschung | je Weg ein Beitrag mit `revision` und Urhebern der Änderung | ein Weg übergeht den Aufruf, je Weg eine | U |
| N2 | Attribut: anderer Wert; derselbe Wert, auch in anderer Kodierung; Wert entfernt | Beitrag; keiner; Beitrag | jeder Schreibvorgang zählt | U |
| N3 | Pseudonymisiertes Attribut: gleicher und anderer Wert, auch nach einem Schlüsselwechsel | im Commit der Änderung ein Beitrag mit `sameValue` am Vermerk und am offenen Eintrag, dazu eine Aufgabe; ebenso, `sameValue` falsch | gespeicherte Formen werden verglichen; `sameValue` wird nicht gesetzt; der Beitrag entsteht erst mit einer Berechnung | U |
| N9 | Pseudonymisiertes Attribut ohne gemeinsamen lesbaren Schlüssel, gleicher und anderer Klartext; der andere auch, während die Relation dorthin entfernt ist (`POL-E2E-058` (q), Eintragen) | wie der gleiche Wert in N3; U steht am Vermerk, auch ohne Weg; die Änderung scheitert nicht | nicht entscheidbar gilt als anderer Wert; `sameValue` steht erst nach einer Berechnung am Vermerk | U |
| N4 | Relation zum geführten Ziel angelegt, entfernt; zu einem anderen Ziel | Beitrag; Beitrag; keiner | Ziel wird nicht verglichen | U |
| N5 | Ruheeintrag der geführten Relation angelegt, erneuert, bestätigt, entfernt (`POL-E2E-058` (m)) | je ein Beitrag an der Relation | Ruheeintrag ist keine Änderung der Relation, je Art eine | U |
| N6 | Stelle nicht mehr auf dem Weg: C entfernt die Relation, U ändert E1 (`POL-E2E-058` (g)) | Beitrag von U steht am Vermerk | Suche allein über abhängige Objekte | U |
| N7 | Stelle, die kein Vermerk führt; zwei Vermerke mit derselben Stelle; anderer Mandant | keiner; an beiden; keiner | allein der erste Vermerk; Mandant übergangen | U |
| N8 | Urheber unbekannt an einer schon neu geschriebenen Stelle (`POL-E2E-058` (f)) | Beitrag mit `unknown` | `unknown` wird dort nicht eingetragen | U |
| L1 | Löschen eines Objekts mit einer geführten Stelle, mit zwei Relationen darauf; über Befehl und Löschprotokoll mit `unknown` (`POL-E2E-058` (l)) | beide entfernten Relationen als Beiträge mit den Urhebern des Löschens | Löschen trägt die Relationen nicht ein; allein die geführte | U |
| T1 | Beitrag eingetragen; zweiter in derselben Transaktion; später ein weiterer (`POL-E2E-058` (h)) | eine Aufgabe je neuer `version`, `causeId` gleich `blockId`, `causes` sind die Urheber der Beiträge | geänderter Vermerk legt keine Aufgabe an; zweite Aufgabe fällt mit der ersten zusammen | U |
| T2 | Aufgabe läuft, Ergebnis ungleich `baseline` | zurückgehalten, keine neue Aufgabe | jede Berechnung legt eine Aufgabe an | U |
| T3 | Löschen eines Objekts, an dem eine Stelle liegt, ohne Relation | Aufgabe entsteht | Aufgabe allein nach einem Beitrag | U |
| S1 | Rollback der Änderung; gleichzeitige Änderung des Vermerks | keine Spur; Konflikt und neuer Versuch, beide Beiträge stehen | Eintrag in eigener Transaktion; Versionsvergleich entfällt | U |
| S2 | S1 und N6 mit zwei Verbindungen gegen PostgreSQL | wie U | wie S1 | I |
| W1 | Prozess schreibt S, je mit `APPLY_COMMAND` und aus einer Activity, und liest danach K, das aus S berechnet ist und einen Vermerk trägt; die Definition hört nicht auf die Änderung von K; der gewöhnliche Auftrag ist fertig, die Aufgabe des Vermerks `PENDING`, `IN_PROGRESS`, durch eine jüngere ersetzt; danach ergibt sie `baseline` | keine Wahl, `WAIT`, je Stand; danach Wahl mit dem Wert, der Entzug wirkt | der Schritt kennt die Aufgabe des Vermerks nicht; allein die erste Aufgabe zählt | U |
| W2 | wie W1; die Aufgabe steht `PENDING`, ein Zwischenwert dahinter hat einen Auftrag in `QUARANTINED`; einen, der zuletzt mit `POLICY_LIMIT_EXCEEDED` endete (Zustände gestellt) | wartet nicht; seine `causes` zählen für O und N | der Schritt wartet ohne Ende | U |
| W3 | Vermerk allein mit Beiträgen an Stellen, die der Prozess nicht schrieb, auch von einer anderen Instanz; Version einer Activity ohne `processWrite` (Bestand); Vermerk mit der Regel einer nach dem Auslöser aktivierten Änderung | wartet nicht; wartet nicht; wartet | jeder Vermerk hält an; Aktivierung übergangen | U |
| D1 | `POL-E2E-058` (g) bis zur Änderung von U, mit Worker | Vermerk nennt U an E1 | wie N6 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Führen: jede Transaktion, die eine geführte Stelle ändert, trägt ihren Beitrag in jeden Vermerk des Mandanten ein | N1, N7 |
| auch wenn die Stelle nicht mehr auf dem Weg liegt | N6 |
| Änderung ist ein anderer Wert, Anlegen oder Entfernen einer Relation, Anlegen, Erneuern, Bestätigen oder Entfernen ihres Ruheeintrags; derselbe Wert ist keine | N2 bis N5 |
| Das Löschen trägt die Relationen ein, die es entfernt | L1 |
| Eine Änderung an einer Stelle, die kein Vermerk führt, ist kein Beitrag | N7 |
| Nr. 8 e): `sameValue`; nicht entscheidbar gilt als derselbe Wert | N3, N9 |
| `SPEC-401` Nr. 4 a) (4) „Warten“: Aufgabe des Vermerks; Ausnahme bei Zwischenwerten; `causes` für beide | W1 bis W3; `SPEC-401` Nr. 4 h), achtens: W1 bis W3, seine Signale [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md) W6; dass eine Aufgabe auf Zwischenwerte wartet, baut [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| Auftrag: `version` erhöht, Aufgabe im selben Commit mit `blockId`, `version` und den Urhebern | T1, T3, S1 |
| Auftrag nach einer Berechnung, die einen abgelösten Beitrag lässt | Ausnahme: [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) |
| [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1: Zwei Ursachen sind nur gleich, wenn Kennung und Version gleich sind; die Aufgabe entsteht ohne Ereignis | T1 |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), hingenommene Bedrohungen 1 und 2 | N7 hält die Grenze fest |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function `POL-E2E-058` (f), (g), (h), (l), (m) | N8, N6, T1, L1, N5 für das Eintragen; bis zum Endwert: [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) |
| DoD Eintragen / Löschen / Auftrag | N1 bis N9, S1, S2, D1 / L1 / T1 bis T3, W1 bis W3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) und
[slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md) liegen in `done/`, und kein Slice in
`in-progress/` nennt in §3 `EngineObjectWriter.kt`, `ObjectDeletionCleanup.kt` oder `RecalculationScheduler.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Schreibwege haben keine gemeinsame Stelle; dann gehen Löschen und
  Ruheeinträge in einen eigenen Slice, der vor [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md)
  liegt.
- `in-progress` → `next` (zu groß): W1 bis W3 gehen als eigener Slice nach diesem; der Schritt wartet bis dahin nicht
  auf den Vermerk und scheitert, wie heute, ohne ein Recht zu geben.
- `in-progress` → `open` (blockiert): Die Sperrfolge aus `SPEC-441` erlaubt der Transaktion keinen Zugriff auf
  Vermerke anderer Objekte.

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

- Jede Änderung liest zusätzlich Vermerke unter der Sperre. Gemessen wird das mit `make skalierungsmessung` vor und
  nach dem Slice; §7 nennt beide Werte — **Ausgang:** bei der Closure.
- Eine Schleife aus Aufgaben entsteht, wenn eine Berechnung selbst als Änderung einer Stelle zählt; T2 hält das —
  **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`,
`open-iam-identity`, das Testkit, `blf-persistence-postgresql` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle N1).

Alle berührten Sub-Areas GF.
