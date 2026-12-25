# Slice slice-637: Portablen Zugang zu Vermerken von jedem Speicher verlangen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)

**Berührte Spec-Stellen:** `SPEC-441` Nr. 6 (Teile des Ports), Nr. 6 i) und Nr. 10 · `PERS-CT-25` · `SPEC-386` Nr. 9
a) (Ausgangswert) — gelesen, nicht geändert.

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

**Ziel:** Jeder Speicher der Neuberechnungsaufträge führt den Ausgangswert eines Vermerks in jeder Form. Eine
abgewiesene Berechnung setzt den Wert deshalb immer unbestimmt, auch bei Dezimalzahl, Datum, Zeitpunkt und Liste, und
ein Recht aus dem bisherigen Wert endet.

**Ist:** Der Zugang ist die gesonderte Schnittstelle `PortableRecalculationBlocks`. Bietet ein eigener Speicher sie
nicht, bricht die Engine bei einem solchen Wert mit `POLICY_UNAVAILABLE` ab, und der bisherige Wert bleibt samt seinem
Recht bestehen. Beide Speicher dieses Repos bieten sie.

**Herkunft:** Zweiter Gegenstand von
[slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md), aus dem Review von
[slice-379](../done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md). Der Architect hat
am 2026-12-23 entschieden, dass der Zugang Pflicht ist; der Wortlaut steht in `SPEC-441` Nr. 6 i).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Wegfall von `findBlock`, `blocksOf`, `putBlock` und `blocks` — die Spezifikation behält den skalaren Zugang
  samt `IllegalStateException` bei einer anderen Form.
- Keine neuen Felder am Vermerk — [slice-625](slice-625-beitraege-eines-vermerks-speichern.md), liegt vorher.
- Keine Änderung an Schema und Bestand — der PostgreSQL-Adapter speichert jede Form schon heute.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Port:** `RecalculationStore` schließt den Teil `RecalculationStorePortableBlocks` ein; er ersetzt
      `PortableRecalculationBlocks`. `PERS-CT-25` prüft den Zugang ohne Bedingung, im Speicher des Testkits und gegen
      PostgreSQL.
- [ ] **Engine:** Sie liest und schreibt Vermerke allein über diesen Zugang, ohne Fallunterscheidung.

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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt`, `PortableRecalculationBlocks.kt` | update | Fünfter Teil des Ports unter dem neuen Namen; die Datensätze bleiben |
| `tools/repo/ports/signaturstand.txt` | erzeugt | `make port-signaturen-schreiben` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockAccess.kt`, `InitialCalculationProof.kt`, `RecalculationScheduler.kt` | update | Fallunterscheidung entfällt; reicht `RecalculationBlockAccess` danach nur noch durch, entfällt die Klasse |
| `CheckedRecalculationStore.kt` in `blf-engine`, dazu `CheckedRecalculationStoreTest.kt` | update | Die Hülle gegen fremde Zeilen aus [slice-783](../in-progress/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md) hat heute zwei Formen, mit und ohne den Zugang; die ohne entfällt samt ihrem Fall. Der portable Teil bleibt geprüft |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresRecalculationStore.kt`, `PostgresRecalculationBlocks.kt`) | update | Name des Teils |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryStores.kt`, `MemoryRecalculationStoreBlocks.kt`, `MemoryPersistence.kt`) | update | Name des Teils; `recalculationStoreTypedOnly` entfällt |
| `blf/testing/blf-testing/` (`TypedOnlyRecalculationStore.kt`, `TypedOnlyStoreContractTest.kt`) | entfernt | Einen Speicher ohne den Zugang gibt es nicht mehr |
| `blf/testing/blf-testing/src/main/` (`RecalculationStorePortableCases.kt`) | update | Fall ohne Bedingung |
| `blf/testing/blf-testing/src/test/` (`ObjectPortBlockDeletionTest.kt`, `ObjectPortKernelFixture.kt`, `ModelRecalculationTest.kt`) | update | Fälle ohne Zugang gehen in den Fällen mit Zugang auf; Zellen A1, E1, L1 |
| `blf/core/blf-engine/src/test/` (`InMemory.kt`, `RecalculationRightCheckTest.kt`, `RecalculationRightCheckTenantTest.kt`, `InitialCalculationProofTest.kt`, `RuleGraphCalculationPreviewTest.kt`) | update | Double führt jede Form; gesonderte Objekte mit Zugang entfallen |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PortableRecalculationBlocksIntegrationTest.kt`) | update | Name des Teils |
| `docs/user/komposition.md` („Beim Umstellen auf portable Ausgangswerte“), `docs/user/eigenen-adapter-schreiben.md` | update | Neuer Name; der Zugang ist Pflicht jedes Speichers |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der Fälle, Stempel aus den Läufen |

**Größe:** etwa 18 Kotlin-Dateien, die meisten mit wenigen Zeilen.

**Verbleib der entfallenden Fälle:** Vor dem Entfernen trägt der Implementer die Tabelle „Fall → Ziel“ nach `SPEC-544`
hier ein, mit den Kennungen auf dem Stand nach [slice-625](slice-625-beitraege-eines-vermerks-speichern.md). Ziele und
Reste:

- `TypedOnlyStoreContractTest`, Vertragslauf ohne Zugang: Vertragslauf des Speichers im Testkit (P1). Der Lauf ohne
  Zugang entfällt mit der Zusage.
- `ObjectPortBlockDeletionTest`, Löschen eines Vermerks mit Einzelwert ohne Zugang: L1.
- `ModelRecalculationTest`, Erstbestimmung ohne Zugang abgewiesen: E1.
- `RecalculationRightCheckTest`, Einzelwert schreiben und bestehenden Vermerk fortführen: A1, A2. Dass ein Listenwert
  `POLICY_UNAVAILABLE` ergibt, entfällt mit der Zusage.

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| P1 | `PERS-CT-25`, portabler Zugang: ohne Ausgangswert und jede Form der Aufzählung dort | jede unverändert zurück; der skalare Zugang endet bei anderer Form mit `IllegalStateException` | andere Form gilt als abwesend; `putPortableBlock` verwirft eine Liste | U, I |
| P2 | Schnitt des Ports | fünf Teile, jede Operation in genau einem | Teil fehlt in `RecalculationStore`: `make port-signaturen-check` rot | Gate |
| A1 | Abgewiesene Berechnung; bisheriger Wert `DECIMAL`, `DATE`, `DATETIME`, Liste und Einzelwert; das Recht hängt an ihm | Wert unbestimmt, Vermerk mit dem bisherigen Wert in seiner Form, das Recht endet | bei einem Ausgangswert außerhalb von `TypedValue` bleibt der bisherige Wert | U |
| A2 | Bestehender Vermerk mit Einzelwert bzw. Liste, weitere abgewiesene Berechnung | Ausgangswert und `since` bleiben, `version` steigt um 1 | Ausgangswert ersetzt; Liste gilt als kein Vermerk | U |
| E1 | Nachweis der Erstbestimmung und Vorschau neben einem Vermerk mit Einzelwert bzw. Liste | Nachweis abgewiesen; Vorschau rechnet mit dem Ausgangswert | Lesen über den skalaren Zugang | U |
| L1 | Löschen eines Objekts mit Vermerk, Einzelwert bzw. Liste | entfernt | Suche über den skalaren Zugang; falsche Version | U |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 6: 32 Operationen in fünf Teilen, jede genau einmal | P2; die Zahl erreicht [slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) |
| Nr. 6 i): Der Teil gehört zum Vertrag; jeder Speicher bietet den Zugang | P1, P2 |
| i): Ein abgewiesener Wert jedes Datentyps wird unbestimmt | A1 |
| i): beide Zugänge führen dieselben Vermerke; Schlüsselbindung; Compare-and-Set; Reihenfolge; Entfernen unabhängig von der Wertform | P1; bestehende Fälle zu Nr. 6 d) bis f) und zur Mandantenbindung bleiben grün |
| i): Wert vollständig; abwesend bleibt abwesend; `IllegalStateException` am skalaren Zugang | P1 |
| i): Rückschreiben, Vorschau, Löschen und Nachweis der Erstbestimmung lesen, Rückschreiben schreibt allein über den Zugang | A1, A2, E1, L1 |
| i): entfernt allein mit `removeBlock` je Attribut und Version | L1 |
| Nr. 10 a) und b): Name des Teils, Vereinigung ohne eigene Funktion | P2; Name im Review |
| Nr. 10 c): Ein Adapter setzt den Port um, nicht einen Teil allein | P1 |
| `SPEC-386` Nr. 9 a): letzter bestimmter Wert als Ausgangswert | A1, A2 |
| Fitness Function einer ADR | Ausnahme: Die Pflicht folgt aus dem Lastenheft, keine ADR verlangt dafür eine Prüfung |
| DoD Port / Engine | P1, P2 / A1, A2, E1, L1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-625](slice-625-beitraege-eines-vermerks-speichern.md) liegt in `done/`, `SPEC-441` Nr. 6 i) liegt mit der
Pflicht auf `main`, und kein Slice in `in-progress/` ändert den Port `RecalculationStore`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) und
[slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) beginnen.
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) ändert denselben Port.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Port, Speicher und Vertragsfälle gehen der Engine in einem eigenen Slice voraus.
- `in-progress` → `open` (blockiert): Ein Speicher des Repos kann eine Form der Aufzählung in `PERS-CT-25` nicht führen.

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

- Wer einen eigenen Speicher schreibt, muss vier Operationen ergänzen. Es gibt noch kein Release — **Ausgang:** bei
  der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, das Testkit,
`blf-persistence-postgresql` und `blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall` und
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (Verbleib der entfallenden Fälle).

Alle berührten Sub-Areas GF.
