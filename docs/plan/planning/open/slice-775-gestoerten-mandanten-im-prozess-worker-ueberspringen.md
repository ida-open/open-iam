# Slice slice-775: Gestörten Mandanten im Prozess-Worker überspringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 a) und b), Nr. 3 und Nr. 5 · `SPEC-454` Nr. 7 · `SPEC-005` Nr. 4 a) ·
`SPEC-492` Nr. 3 e) · `SPEC-455` Nr. 2 · `SPEC-128` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich in einem Mandanten ein Stand nicht laden, laufen Prozessschritte und das Nachholen der
Neuberechnung in allen übrigen Mandanten weiter, und der Betreiber erfährt, welcher Mandant gestört ist.

**Ist, gelesen am 2026-12-25** auf `main` und auf dem Zweig von
[slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md):

- **Ursache:** Der Lauf über alle Mandanten im `ProcessKernel` fängt je Mandant allein `PERSISTENCE_UNAVAILABLE`. Jeder
  andere Code verlässt die Schleife; die Mandanten dahinter kommen nicht an die Reihe, bei jedem Lauf wieder dieselben.
- **Auslöser bei `PROCESS_STEP`:** Die Übernahme lädt die Definition jeder fälligen Instanz. Eine Ladeabweisung mit
  Stand wird dort schon zu `PERSISTENCE_UNAVAILABLE` und stört nicht. `RULE_SNAPSHOT_UNAVAILABLE` stört: Inhalt
  abgewiesen (etwa nach einer entfernten Deklaration), Stand oder Definition fehlt, Zuordnung der Sequenz ungeklärt.
- **Kein Signal:** `ProcessWorker` hält die Ausnahme allein in `lastFailure`; Log und Metrik schweigen.

| Lauf | Befund |
|---|---|
| `PROCESS_STEP` | betroffen |
| `RECALCULATION_CATCHUP` | betroffen: lädt die aktiven Stände des Mandanten, dieselbe Schleife; auch `RULE_PACKAGE_INTEGRITY_FAILED` |
| `RECALCULATION` | Auftrag selbst nicht, sein Fehler wird gebucht; betroffen allein die Prüfung nach dem letzten Versuch bei einem Code, den sie nicht kennt |
| `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP` | laden keinen Stand; dieselbe Schleife |
| `RULE_ACTIVATION` | nicht betroffen: Ladefehler werden `PERSISTENCE_UNAVAILABLE` |
| `EVENT_PROCESSING` | nicht betroffen: Jede Zeile hat ihre Transaktion, jede Ausnahme verschiebt allein sie |
| `PSEUDONYMIZATION_RUN` ([slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)) | nicht betroffen: Ein Ausfall des Schlüsselanbieters ist kein Fehler des Mandanten |
| `PROVISIONING_ORDER` | nicht betroffen: Fehler werden je Auftrag gebucht |
| Zustellung an die Ablage | nicht betroffen: Fehler und Wartezeit je Mandant und Art |
| Versand der Outbox | kein eigener Lauf im Hauptquelltext |

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Trennung innerhalb eines Mandanten: Eine nicht ladbare Instanz hält heute die ganze Übernahme ihres Mandanten an,
  auch Instanzen anderer Pakete. Dafür fehlt eine Festlegung (§6); ein eigener Slice folgt der Antwort.
- Kein Wiederanlauf nach `java.lang.Error` — [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- Keine Änderung an den nicht betroffenen Läufen: Dort ist kein Weg gefunden, auf dem ein nicht ladbarer Stand den Lauf
  verlässt. Verlangt die Antwort auf Frage 1 aus §4 mehr, ergänzt der Planner §3 vor `next`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Trennung:** Ein Mandant, dessen Stand nicht lädt, hält bei `PROCESS_STEP` und `RECALCULATION_CATCHUP` keinen
      anderen auf, gleich an welcher Stelle er steht; der Aufruf endet danach mit `PERSISTENCE_UNAVAILABLE` (M1 bis M8).
- [ ] **Meldung:** Der Betreiber sieht je gestörtem Mandanten Arbeit, Mandant und Code, ohne Inhalt (M9).
- [ ] **Anleitung:** `docs/user/komposition.md` sagt nicht mehr, dass eine entfernte Deklaration Prozessschritte in
      anderen Mandanten anhält; `docs/user/auftraege-und-warteschlangen.md` nennt die Meldung und was hilft.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Lauf über alle Mandanten; Code am Ende |
| `RecalculationCatchup.kt`, `RecalculationRunner.kt` in `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update | dieselbe Trennung |
| Stelle der Meldung, nach der Festlegung (§4) | update | M9 |
| neue Klasse in `blf-process`; Klassen zu Nachholen und Neuberechnung in `blf-engine` (Tests) | neu / update | Zellen der Stufe Unit |
| neue Klasse unter `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`, mit eigener Datenbank | neu | M10 |
| `docs/user/komposition.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Satz unter „Deklaration entfernen“ endet nach „nichts zu tun haben“; Meldung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

**Größe:** etwa 6 Kotlin-Dateien.

**Matrix nach Klassen** (Mandanten A, B und C in `ACTIVE`, aufsteigend nach Kennung, je mit einer fälligen Einheit;
„gestört“ heißt: Ein Stand des Mandanten lädt nicht):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `PROCESS_STEP`, gestört ist A; der Inhalt ist abgewiesen, weil die Deklaration fehlt | B und C führen ihren Schritt aus; danach `PERSISTENCE_UNAVAILABLE`; die Instanz von A ist unverändert, ohne Versuch | Unit | allein `PERSISTENCE_UNAVAILABLE` gefangen |
| M2 | wie M1, gestört ist B | A und C laufen, danach derselbe Code | Unit | Schleife endet nach dem ersten Fehler |
| M3 | wie M1, gestört ist C | A und B laufen und bleiben festgeschrieben, danach derselbe Code | Unit | Fehler des letzten Mandanten verschluckt |
| M4 | wie M2, je Auslöser: Stand fehlt; Definition fehlt im Stand; Zuordnung der Sequenz ungeklärt | wie M2 | Unit | allein die Abweisung des Inhalts gefangen |
| M5 | A gestört, B mit Ausfall der Datenhaltung, C gesund; A und B gestört, C gesund | C läuft; der Aufruf endet mit `PERSISTENCE_UNAVAILABLE` | Unit | zweiter Fehler beendet den Lauf |
| M6 | A dauerhaft gestört, B hat Arbeit für drei Gruppen, C für eine; vier Läufe; danach lädt der Stand von A wieder | B und C sind nach drei Läufen fertig; der vierte führt A aus | Unit | Lauf beginnt nach einem Fehler nicht wieder bei allen; gestörter Mandant bleibt ausgenommen |
| M7 | `RECALCULATION_CATCHUP`, gestört ist A, B, C, je mit abgewiesenem Inhalt und mit falschem Digest; `RECALCULATION` mit einem Code, den die Prüfung nach dem letzten Versuch nicht kennt | die übrigen holen nach bzw. rechnen; der Eintrag bzw. Auftrag des gestörten bleibt | Unit | je Lauf: allein `PERSISTENCE_UNAVAILABLE` gefangen |
| M8 | Aufruf mit `TENANT` für den gestörten Mandanten; eine Ausnahme ohne Fehlercode in B bei `ALL_TENANTS`; ein `java.lang.Error` in B | Festlegung folgt (§4); der `Error` verlässt den Aufruf unverändert | Unit | Festlegung folgt (§4); `Error` gefangen |
| M9 | B gestört, zwei Läufe; danach B gesund | Meldung nennt Arbeit, B und Code, weder A noch C, ohne Inhalt und ohne Text der Ausnahme; Form und Häufigkeit: Festlegung folgt (§4) | Unit | Meldung fehlt; nennt den falschen Mandanten; trägt den Text der Ausnahme |
| M10 | Start der Komposition ohne eine Deklaration, die ein aktiver Stand in A nennt; laufende Instanzen in A, B und C; `ProcessWorker` läuft | B und C erreichen ihr Ende; A bleibt `RUNNING`; nach einem Start mit der Deklaration endet auch A | E2E | allein `PERSISTENCE_UNAVAILABLE` gefangen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 a): je Mandant höchstens eine Gruppe, aufsteigend | M1 bis M3, M6; Reihenfolge und Gruppe: Bestand, `BGW-SC-06` |
| `SPEC-486` Nr. 1 b): die übrigen bearbeitet, danach der Code | M1 bis M5, M7 |
| `SPEC-486` Nr. 3: allein die genannten Codes verlassen den Port | M1 bis M4, M7, M8 |
| `SPEC-486` Nr. 5: `Error` unverändert | M8; Behandlung im Worker: Ausnahme, [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) |
| `SPEC-005` Nr. 4 a): gescheiterte Vorbereitung der Übernahme lässt die Instanz unverändert | M1, M4 |
| `SPEC-454` Nr. 7: der Worker führt fällige Instanzen aus | M6, M10 |
| `SPEC-492` Nr. 3 e): Trennung je Zeile bei `EVENT_PROCESSING` | Ausnahme: Bestand, unverändert |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-300` Nr. 11 (getrennt sind Daten, nicht Betriebsmittel) | Ausnahme: verlangt die Trennung des Laufs nicht; sie folgt aus `SPEC-486` |
| DoD Trennung / Meldung / Anleitung | M1 bis M8, M10 / M9 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Architect hat zwei Fragen beantwortet, und §3 nennt M8 und M9 ohne „Festlegung
folgt“:

1. Gilt `SPEC-486` Nr. 1 b) für jeden Fehler eines Mandanten? Der Text nennt allein `PERSISTENCE_UNAVAILABLE`; Nr. 3
   lässt aber keinen anderen Code aus einem gestörten Mandanten zu, und die Ladeabweisung mit Stand endet heute schon
   so. Der Plan liest es deshalb für jeden Fehlercode so. Offen sind eine Ausnahme ohne Fehlercode und der Code bei
   `TENANT`.
2. Wie erfährt der Betreiber vom gestörten Mandanten? Verlangt ist heute nichts. Vorschlag: ein Logeintrag der Stufe
   `WARN` mit `operation`, `tenant_id` und `code` und ein Zähler je `work` und `code`; dazu die Häufigkeit, weil der
   Worker sonst jede Sekunde meldet.

**Start** (`next` → `in-progress`): [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt`, `RecalculationCatchup.kt` oder
`RecalculationRunner.kt` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses Slice liegt unter `docs/reviews/` und
ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice geht den übrigen Slices an `ProcessKernel.kt` voraus:
[slice-642](slice-642-urheber-ueber-berechnete-attribute-zaehlen.md), [slice-648](slice-648-entzug-im-zweifel.md),
[slice-699](slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) und
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): M7 geht als eigener Slice danach; die Prozessschritte sind davon unabhängig.
- `in-progress` → `open` (blockiert): Ein weiterer Lauf verlässt die Schleife auf einem Weg, den §1 nicht nennt; der
  Planner schneidet neu.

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

- **Innerhalb eines Mandanten:** Eine nicht ladbare Instanz hält weiter alle Prozesse ihres Mandanten an, auch Entzüge
  aus anderen Paketen. `SPEC-005` Nr. 4 a) lässt die Instanz unverändert; ob die Übernahme die übrigen dann ausführt,
  steht nirgends. Frage an den Architect, eigener Slice nach der Antwort. — **Ausgang:** bei der Closure.
- **Tempo:** Endet ein Lauf mit einem Fehler, wartet der Worker vor dem nächsten, auch wenn andere Mandanten noch Arbeit
  haben. Sie kommen je Pause eine Gruppe weiter; niemand bleibt stehen (M6). — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine`, die Tests der Referenzanwendung und die Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
