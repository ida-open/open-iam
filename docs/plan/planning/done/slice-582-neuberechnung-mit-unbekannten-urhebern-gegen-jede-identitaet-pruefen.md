# Slice slice-582: Neuberechnung mit unbekannten Urhebern gegen jede Identität prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l) und m) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Löschen nach Restore) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 3, Nr. 5 und Nr. 9 a) · `SPEC-402` Nr. 8 · `SPEC-404` Nr. 4 · `SPEC-441` Nr.
6 d), f) und i) · `SPEC-399` (`POL-E2E-047`, Anteil der Berechnung) · `SPEC-388` Nr. 1 a) und b) (1) und (3) ·
`SPEC-392` · `SPEC-304` (`RCG-CT-01`) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-582.

**Autor:** Claude (Planner). **Datum:** 2026-12-22, am selben Tag startreif ausgearbeitet.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Trägt eine Neuberechnung unbekannte Urheber, gilt ihr Ergebnis nur, wenn es für keine Identität des
Mandanten zu Gunsten wirkt. Sonst, und bei überschrittener Grenze, wird der Wert unbestimmt. Der Vermerk hält je
Auftrag fest, mit welchen Urhebern er beitrug, und verliert keinen.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) hat mit dem Anwenden des
Löschprotokolls den ersten Erzeuger unbekannter Urheber nach `main` gebracht. `RecalculationRightCheck` gibt
dem Guard allein die bekannten Urheber; ein Ergebnis mit allein unbekannten Urhebern prüft damit niemand auf Vorteile.
Der [Bericht](../../../reviews/2026-12-22-unbekannte-urheber-neuberechnung.md) belegt das mit einer Probe an
PostgreSQL (Schwere HIGH): Nach dem erneuten Anwenden einer Löschung liest eine Person ein Objekt, das ihr vorher
verweigert war. Diese Probe ist der erste Fall dieses Slice (Zelle E1). Es gibt noch kein
Release; keine Installation ist betroffen.

**Warum ein eigener Slice:** Er schützt Rechte nach jedem Restore und braucht weder Quellmenge noch Tilgung. Deshalb
liegt er in `wave-004-kern` vor den übrigen Slices zu
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md).

**Angabe `unknown`:** Dieser Slice führt sie in `RightsChange` ein (`SPEC-388` Nr. 1 b)). Jeder Aufrufer nennt den
Wert derselben `CauseSet`, aus der `actors` stammt, auch `ObjectMutationRights` und `AssignmentGate`; keiner setzt
fest `false`. Gebaut werden hier (1) und (3). Bei `PROCESSING` ändert der Guard sein Verhalten nicht und weist
`unknown` nicht ab; die Antwort nach (2) und `RCG-CT-02` baut
[slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) unmittelbar danach.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Schutz vor neuem Bedarf an Konten und Zuordnungen (`SPEC-404` Nr. 4). Diese Prüfung fehlt heute für jeden
  Urheber, nicht nur für unbekannte: `DerivedEffectGuard` hat keine Umsetzung, und eine Komposition mit registriertem
  Typ `account` endet beim Start mit `PORT_NOT_CONFIGURED`. Sie baut
  [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md), auch für unbekannte
  Urheber.
- Keine Nacharbeit an Werten, die vor diesem Slice ohne Prüfung geschrieben wurden — es gibt kein Release, der Weg
  liegt erst seit dem 2026-12-22 auf `main`, und der frühere Wert ist nicht bekannt. Entwicklungsbestände mit einem
  Restore seit diesem Tag werden neu aufgesetzt.
- Kein Bestätigen durch Personen — die Stände bestätigt
  [slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md), den Wert
  [slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Keine Prozessbefehle mit unbekannten Urhebern — sie trägt
  [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) (`SPEC-402` Nr. 8,
  Teil zu
  `END_ASSIGNMENT` und `DELETE_RELATION`).
- Nicht das ganze Szenario `POL-E2E-047` — Kampagne, Austrittsdatum und Ausnehmung entstehen in `wave-005-iam`; den
  ganzen Lauf trägt [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md). Hier laufen
  die
  Zellen B bis F mit einem Auftrag, dessen Urheber unbekannt sind.
- Kein `baselineErased` am Vermerk — es entsteht erst mit der Tilgung in
  [slice-585](../open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Prüfung gegen jede Identität:** Bei unbekannten Urhebern prüft die Neuberechnung nach `SPEC-386` Nr. 3 gegen
      jede Identität, die das geänderte Objekt ist oder über einen Weg erreicht, und bei einer Regel ohne Weg gegen
      jede, für die ihre übrigen Teile nicht sicher falsch sind. Der Aufwand zählt zur Grenze nach Nr. 5.
      `RCG-CT-01` besteht gegen das Double ganz und gegen `ModelRightsChangeGuard` bis auf (f). Die Auswahl nach
      `onlyBy`, `checked` und `exemptAt` ohne `unknown` und damit (f) am Guard trägt
      [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md).
- [x] **Vermerk:** `jobs` führt je Auftrag seine Urheber. Ein neuer Auftrag, neue Urheber desselben Auftrags und eine
      Wiederholung ohne Änderung wirken nach `SPEC-386` Nr. 9 a) (2) und (3), im Double und in PostgreSQL und mit
      einem Weg für vorhandene Vermerke. Liest das aktive Modell das Attribut nicht mehr, trägt das Halten
      [slice-622](../open/slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md).
- [x] **Nachweis:** Die Zellen B bis F aus `POL-E2E-047` laufen in `make e2e-embedded` bis zum unbestimmten bzw. bei C
      neuen Wert, F mit einem vorgemerkten Zugriff als letzter Beziehung. Das Bestimmen nach dem Neuschreiben aller
      Eingaben (E5) trägt nach dem Neuschnitt slice-628 (kommt mit der Fassung der Spezifikation zu den Beiträgen eines
      Vermerks); die Beiträge selbst hält
      [slice-618](../open/slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) fest. F mit einer offenen
      Anfrage am ganzen Weg [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
      Dazu läuft ein Restore mit erneut angewendeter Löschung, dessen neuer Wert einmal keiner und einmal einer
      unbeteiligten Identität ein Recht gibt.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle außer E5 (slice-628) wird unter ihrer
      Mutation rot.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Schema und Startdaten, und E1 bis E4 und E6 laufen dort. Die Läufe an der Closure bleiben
      geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/` (`PlannedChange.kt` mit `RightsChange`), `tools/repo/ports/signaturstand.txt` | update | Pflichtangabe `unknown`; Signaturstand mit `make port-signaturen-schreiben` |
| `blf/ports/blf-api/src/main/` (`PortableRecalculationBlocks.kt`, `Persistence.kt` mit `RecalculationBlock` und `RecalculationBlockJob`) | update | `jobs` mit Urhebern |
| `blf/core/blf-engine/src/main/` (`RecalculationRightCheck.kt`, `RecalculationRunner.kt`, `RecalculationBlockAccess.kt`) | update | `unknown` übergeben, je Vermerk eine eigene Prüfung, Urheber eines beitragenden Auftrags an die Position |
| `blf/core/blf-engine/src/main/` (`RecalculationInputs.kt`, `RecalculationBlockNotes.kt`) | neu | gelesene und auslösende Eingaben; Anlegen, Ergänzen und Beenden des Vermerks mit `jobs` |
| `blf/core/blf-engine/src/main/` (`ObjectMutationRights.kt`), `iam/application/open-iam-access/src/main/` (`AssignmentGate.kt`) | update | Übrige Erzeuger von `RightsChange` nennen die Angabe; Verhalten unverändert |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`) | update | Prüfung gegen jede gefundene Identität; `TenantModelPolicy` bleibt in der Form, die `make process-proof-check` hält |
| `blf/core/blf-policy/src/main/` (`UnknownCauseSearch.kt`) | neu | Suche der Identitäten, auch für Regeln ohne Weg, mit Zählung zur Grenze |
| `blf/core/blf-policy/src/test/` (`UnknownCausesGuardTest.kt` neu, `GuardFixture.kt`, `RightsChangeGuardTest.kt`) | neu, update | Zellen P |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckUnknownTest.kt` neu, `RecalculationRightCheckTest.kt`, `RecalculationRightCheckTenantTest.kt`, `InitialCalculationProofTest.kt`) | neu, update | Zellen W1, W2, W5, W8 und W9; ein Handle je Prüfung |
| `blf/testing/blf-testing/src/main/` (`RightsChangeGuardContract.kt` mit `RightsModels`, `RightsChangeGuardUnknownCases.kt` neu) | update, neu | `RCG-CT-01` (a) bis (j); Aufbaumittel für Attribut, Bedingung und Rolle |
| `blf/testing/blf-testing/src/main/` (`RecalculationStoreSupport.kt`, `RecalculationStorePortableCases.kt`, `RecalculationStoreKeyCases.kt`) | update | Vertragsfälle V7 und V8 |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryRightsGuard.kt`, `MemoryUnknownCauses.kt` neu, `PolicyDefect.kt`, `MemoryRecalculationStoreBlocks.kt`, `MemoryRecalculationStoreInputs.kt`, `Defect.kt`) | update, neu | Doubles mit `unknown` und `jobs`; je Gegenprobe ein Defekt |
| `blf/testing/blf-testing/src/test/` (`RecalculationBlockJobsTest.kt`, `ModelRightsGuardContractTest.kt`, `ModelRightsGuardWorld.kt` neu; `BlockBaselineWorld.kt`, `EngineWorld.kt`, `ContractViolationTest.kt`, `PolicyViolationTest.kt` und Aufrufstellen des Vermerks) | neu, update | Zellen V, W2 bis W4, W6, W7, W10 bis W15; `ModelRightsChangeGuard` durch den Vertrag; Defekte |
| `tools/repo/ports/module.tsv` | update | Pflichtfall `RCG-CT-01` im Katalog |
| `docs/user/eigenen-adapter-schreiben.md`, `harness/sensors/contract-test.md` | update | Fall `RCG-CT-01`, neue Aufbaumittel, Pflichtangabe `unknown` |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresRecalculationBlocks.kt`, `postgresql-base.yaml`, `PostgresRecalculationBlockUpgrade.kt` neu) | update, neu | Spalte `jobs` und ihre Ergänzung am Bestand |
| `blf/adapters/driven/blf-persistence-postgresql/src/` (`PostgresRecalculationBlocksTest.kt`, `DdlFixtureQuellen.kt`, `VermerkUpgradeIntegrationTest.kt` neu, Aufrufstellen des Vermerks, `fixtures/`) | update, neu | V7 bis V10; Migrationspaar `vermerk-upgrade`; DDL neu erzeugt |
| `repo.mk`, `tools/repo/gradle.sh`, `tools/repo/recalculation-block-upgrade.sh` (neu), `referenzanwendung/src/main/` (`Referenzschema.kt`, `durchstich.sql`), `ReferenzschemaOfflineProfileTest.kt`, `docs/referenzanwendung/registry-text-upgrade.md` | update, neu | Weg für vorhandene Vermerke: `make recalculation-block-upgrade` |
| `referenzanwendung/src/durchstich/` (`UnknownCausesRestorePostgresTest.kt` neu; `MutationRightsFixture.kt`, `MutationRightsModel.kt`, `ObjectDeletionCleanupDurchstichTest.kt`) | neu, update | Zellen E; Ausgang ist die Probe aus dem Bericht ohne deren Testfilter in `tools/repo/gradle.sh` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/integration-test.md`, `stempel/` | update | Matrix, neues Target, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Reihenfolge im Bau: Prüfung (P, W), Vermerk (V), dann der ganze Weg (E). Den roten Stand von E1 zeigt der Lauf an einer
Kopie ohne die Prüfung.

**Aufbau der Probe:** Der Prüftyp `rights_restore` hat je Regelform ein berechnetes Attribut mit eigenem Regelpaket.
Jedes liest über `rights_restore_blocker` den Namen eines Objekts vom Typ `rights_blocker` und ergibt ohne diese
Beziehung `frei`, was die Regel verlangt. E3 entfernt die Beziehung mit der begünstigten Person. E1, E2 und E4 tragen
die Löschung des Objekts vom Typ `rights_blocker` allein in das Löschprotokoll der Ablage ein und starten danach die
Komposition; die Löschung beendet die Beziehung, und jeder Auftrag trägt allein unbekannte Urheber. Die letzte Beziehung
zu F besteht in E4 allein als vorgemerkter Zugriff: Keine Komposition bindet heute offene Anfragen an die Prüfung. Die
offene Anfrage belegt P6 am Port, der beide in derselben Form nennt. F läuft in einem eigenen Mandanten: Die Suche nimmt
jede Identität mit einem vorgemerkten Zugriff auf auch bei D und E.

### Abgleich vor dem Bau

Stand 2026-12-22, Plan gegen Spezifikation und Code gelesen. Vier Stellen weichen vom Plan ab:

- **`onlyBy`, `checked`, `exemptAt` ohne `unknown`:** `ModelRightsChangeGuard` wählt die auslösenden Einträge heute
  nicht aus, jeder bekannte Eintrag zählt; kein Hauptquelltext setzt `onlyBy`. Die Auswahl nach `SPEC-402` Nr. 9 am
  Guard baut [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md)
  (Zellen G1 bis G7). Hier belegt P18 deshalb allein die Hälfte mit `unknown`; `RCG-CT-01` (f) besteht gegen das
  Double, der Lauf gegen `ModelRightsChangeGuard` hält fest, dass allein (f) abweicht.
- **`rewritten`:** Kein Hauptquelltext setzt die Angabe; sie wird nur gespeichert und gelesen. Ein Vermerk mit Eingaben
  endet im Betrieb heute allein durch eine Berechnung, die `baseline` ergibt. W6 belegt das Ende mit gesetzter Angabe
  am Speicher. E5 ist auf dem regulären Weg nicht erreichbar, bis `SPEC-386` Nr. 9 a) (1) gebaut ist; das Festhalten
  trägt [slice-618](../open/slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md),
  E5 selbst slice-628.
  Statt dessen läuft W7 in E2E als E6.
- **Eingaben des Vermerks:** Die Berechnung nach dem Entfernen einer Beziehung liest die entfernte nicht mehr. `inputs`
  nimmt deshalb auch die offenen Einträge auf, deren `jobs` den Auftrag nennen (`SPEC-386` Nr. 9 a), „die Änderungen
  ihrer Auftragsursachen“) — Zelle W8.
- **Vergleich bei bestehendem Vermerk:** Ein Handle gilt für genau eine Prüfung (`SPEC-388` Nr. 1 a)). Die Berechnung
  öffnet je Vermerk des Objekts eines mehr. Zuerst prüft sie die Attribute ohne Vermerk gemeinsam, danach jedes mit
  Vermerk für sich, je gegen den bis dahin angenommenen Stand; für ein Attribut mit Vermerk ist `baseline` der Wert
  vorher (`SPEC-386` Nr. 4 f)). So bleibt ein Vorteil sichtbar, den erst zwei Attribute zusammen ergeben — Zelle W9.

**Suche bei `unknown`:** `PlannedRelationSource` antwortet je Identität. Liest eine Regel den geänderten Wert als
`resource.*` oder `target.*`, liest die Suche deshalb jede Identität des Mandanten seitenweise, zählt jede zum Aufwand
und vergleicht allein die, die der Weg erreicht, die vorgemerkte Beziehungen trägt oder für die eine Regel ohne Weg
nicht sicher falsch ist.

### Matrix

Teststufen: **U** = Unit (`make test`), **V** = Vertrag gegen das Double (`make test`), **I** = Vertrag gegen PostgreSQL
(`make integration-test-blf-persistence-postgresql`), **E** = `make e2e-embedded`. „Gewinn“ heißt: Eine Erlaubnis kommt
hinzu oder ein Verbot fällt weg (`SPEC-386` Nr. 4).

**Prüfung im Guard** (`blf-policy`, Kontext `RECALCULATION_WRITE`):

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `unknown`, keine Handelnden; Gewinn einer Identität über einen Weg (B) | `OWN_ADVANTAGE_REJECTED` | U, E | `unknown` prüft allein bekannte Urheber |
| P2 | `unknown`; Gewinn für keine Identität (C) | `Allow` | U, E | `unknown` macht jeden Wert unbestimmt |
| P3 | `unknown`; Regel mit `permission` und `resource.*` ohne `path` (D); eine Identität hält die Berechtigung | `OWN_ADVANTAGE_REJECTED` | U, E | Regeln ohne Weg nicht geprüft |
| P4 | wie P3, keine Identität hält die Berechtigung; `subject.*` ist für jede sicher falsch | `Allow` | U | übrige Teile der Regel nicht ausgewertet |
| P5 | `unknown`; `target.*` ohne `path` in `target`, Regel mit `path` (E) | `OWN_ADVANTAGE_REJECTED` | U, E | `path` der Regel gilt auch für das Ziel |
| P6 | `unknown`; letzte Beziehung des Wegs allein aus einer offenen Anfrage (F); aus einem vorgemerkten Zugriff | je `OWN_ADVANTAGE_REJECTED` | U beide, E vorgemerkter Zugriff | Suche allein über bestehende Beziehungen |
| P7 | `unknown`; letzte Beziehung ruht | wie Nr. 4 c): zählt | U | ruhende Beziehungen übergangen |
| P8 | `unknown`; das geänderte Objekt ist selbst die Identität (`subject.*`) | `OWN_ADVANTAGE_REJECTED` | U | Suche nennt das geänderte Objekt nicht |
| P9 | `unknown`; ein Verbot fällt weg, statt dass eine Erlaubnis hinzukommt | `OWN_ADVANTAGE_REJECTED` | U | allein Erlaubnisse verglichen |
| P10 | `unknown` neben einem bekannten Handelnden ohne Gewinn; eine dritte Identität gewinnt | `OWN_ADVANTAGE_REJECTED` | U | `unknown` zählt allein bei leeren Handelnden |
| P11 | kein `unknown`, bekannter Handelnder ohne Gewinn; eine dritte Identität gewinnt | `Allow` | U | jede Prüfung läuft gegen jede Identität |
| P12 | `unknown`; Suche mit bekannter Zahl gelesener Identitäten, Aufwand genau an der Grenze; eine Identität mehr | Ergebnis der Prüfung; `POLICY_LIMIT_EXCEEDED` | U | gelesene Identitäten zählen nicht zum Aufwand |
| P13 | `unknown`; allein in Mandant B gewinnt eine Identität mit gleicher Kennung | `Allow` | U | Suche ohne Mandant |
| P14 | `unknown` ohne aktives Modell; mit nicht auswertbarem Modell | `Allow` ohne Positionen; `POLICY_UNAVAILABLE` | U | `unknown` ohne Modell abgewiesen; Fehler als `Allow` |
| P15 | `unknown` neben zwei Handelnden, einer ohne Identität, ohne Gewinn | `evaluatedActorIndexes` nennt allein den anderen | U | jede gefundene Identität trägt eine Position bei |
| P16 | `unknown` mit `COMMAND`, `PROCESS_REQUEST_DECISION` und `CONFIRM_UNDETERMINED`, je mit und ohne aktives Modell | `IllegalArgumentException` ohne Kennungen und ohne Datenzugriff | U, V | `unknown` in jedem `context` angenommen; Prüfung erst nach dem Modell |
| P17 | keine Handelnden, kein `unknown`; eine Identität gewinnt | `Allow` mit leerer Menge | U, V | leere Liste gilt als unbekannt |
| P18 | `unknown` neben einem bekannten Urheber, dessen Identität gewinnt, je mit `onlyBy`, mit `checked` und mit `exemptAt`; ohne `unknown`: slice-530 | `OWN_ADVANTAGE_REJECTED` | U; V für `onlyBy` | die Ausnahme des Eintrags gilt trotz `unknown`, je Angabe eine |

**Zurückschreiben** (`RecalculationRightCheck`):

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| W1 | `unknown` allein im Auftrag; allein in einem offenen Eintrag einer gelesenen Eingabe; allein in einem haltenden Vermerk | je `unknown` in `RightsChange` | U | allein der Auftrag zählt |
| W2 | `unknown` allein in einem offenen Eintrag, den die Berechnung nicht liest; allein in der Urhebermenge des Attributs | kein `unknown` in `RightsChange` | U | jeder Eintrag des Mandanten zählt; Urhebermenge geht in die Prüfung ein |
| W3 | Guard weist einen Gewinn ab; Guard überschreitet die Grenze | je `UndeterminedValue` und Vermerk, Audit `REJECTED`; Auftrag abgeschlossen bzw. wiederholt | U, E (Gewinn) | Grenze schreibt den neuen Wert |
| W4 | `POLICY_UNAVAILABLE` bei `unknown` | nichts geschrieben, Auftrag wiederholt | U | Wert unbestimmt gesetzt |
| W5 | Vermerk mit `unknown`: Berechnung las drei Eingaben, für eine besteht ein offener Eintrag | `inputs` führt alle drei | U | allein offene Einträge im Vermerk |
| W6 | Vermerk mit `unknown`, alle Eingaben von Unbeteiligten neu geschrieben | Wert bestimmt, Vermerk beendet; Urhebermenge behält `unknown` | U | Vermerk hält trotz neu geschriebener Eingaben; `unknown` aus der Urhebermenge entfernt |
| W7 | Vermerk mit `unknown`, Berechnung ergibt `baseline` | Vermerk beendet | U, E | Vergleich mit dem unbestimmten Wert |
| W8 | Auftrag aus einer entfernten Beziehung, die die Berechnung nicht mehr liest | `inputs` führt die Beziehung | U | allein gelesene Einträge im Vermerk |
| W9 | zwei Attribute, eines mit endendem Vermerk; erst beide neuen Werte zusammen ergeben den Vorteil | Vermerk bleibt | U | jedes Attribut gegen den Stand vor der Berechnung verglichen |
| W10 | Gewinn und Grenze am rechterelevanten Attribut; ein nicht rechterelevantes derselben Berechnung mit neuem Wert | allein das rechterelevante unbestimmt; das andere trägt neuen Wert und Urhebermenge, kein Vermerk | U | Abweisung verwirft jeden neuen Wert; Urhebermenge allein für das abgewiesene |
| W11 | wie W10, das nicht rechterelevante liest das abgewiesene | Wert aus dem gespeicherten Stand, nicht der abgewiesene | U | Auswertung auf den Ergebnissen derselben Berechnung |
| W12 | das rechterelevante liest ein weiteres berechnetes Attribut | auch dieses unbestimmt mit Vermerk | U | allein die Attribute des Modells zurückgehalten |
| W13 | Gewinn und Grenze unter dem neueren Paketstand, danach ein Auftrag des älteren, beide wiederholt; dazu ein Vermerk, der das Ergebnis des neueren zurückhält | der ältere lässt seine Ergebnisse aus und endet; Werte, Version und Vermerk bleiben | U | kein Berechnungsstand an der Grenze; keiner für ein zurückgehaltenes Ergebnis |
| W14 | je Ausgang: geschrieben, abgewiesen, Grenze, bestätigt, zurückgehalten; `POLICY_UNAVAILABLE` | Berechnungsstand für jedes gerechnete Attribut; bei `POLICY_UNAVAILABLE` für keines | U | wie W13; kein Berechnungsstand nach einer Abweisung; keiner beim Bestätigen |
| W15 | wie W11, danach der Folgeauftrag, danach die Eingabe wieder auf dem Ausgangswert | das lesende Attribut unbestimmt, danach mit dem Ende des Vermerks wieder bestimmt; kein weiterer Auftrag fällig | U | Zurückschreiben ohne Folgeauftrag |

W10 bis W12 folgen aus F-2 des Code-Reviews. `SPEC-386` Nr. 8 regelt allein die Urheber je zurückgeschriebenem
Attribut. Den Umfang legen Nr. 9 a) („erhält das Attribut den Wert `UndeterminedValue`“) und `SPEC-004` j) fest: Ohne
Stand bleiben allein ein nach dem Vorrang ausgelassenes und ein durch einen Vermerk zurückgehaltenes Ergebnis.

W13 und W14 folgen aus V-1 der Verifikation: `SPEC-004` j) bindet den Berechnungsstand an jeden gesicherten und jeden
unbestimmt gesetzten Wert, nicht an den Abschluss des Auftrags. Auch ein zurückgehaltenes Ergebnis hält ihn fest: Der
Vorrang lässt ein Ergebnis aus, sobald eine Berechnung mit höherer Aktivierungsfolge festgeschrieben ist. Der Satz nennt
zurückgehaltene Ergebnisse nicht; der Architect hat am 2026-12-23 bestätigt, dass es so gilt. Der Wortlaut folgt. W15
beantwortet den Prüfpunkt zu W11: Der Folgeauftrag rechnet das lesende Attribut neu.

**Vermerk** (`SPEC-386` Nr. 9 a) (2) und (3), `SPEC-441` Nr. 6):

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| V1 | erster Gewinn aus Auftrag J1 | Vermerk mit `jobs` `[J1, causes]` | U | `jobs` leer |
| V2 | J1 wiederholt, `causes` unverändert, je Ergebnis Gewinn und Grenze | Vermerk, `version` und Urhebermenge unverändert | U | Wiederholung schreibt erneut |
| V3 | J2 mit Gewinn; J2 über der Grenze | Vermerk, `inputs`, `jobs` ergänzt; `causes` von J2 in der Urhebermenge, die bisherigen nicht erneut | U | Auftrag nicht verglichen; bisherige `causes` erneut vereinigt |
| V4 | J2 trägt `unknown`, der Vermerk trägt es schon | `unknown` dennoch in die Urhebermenge vereinigt | U | `unknown` am Vermerk überspringt die Vereinigung |
| V5 | J1 trägt nach einem Zusammenfassen einen weiteren Urheber | Vermerk, Eintrag von J1 und Urhebermenge allein um ihn ergänzt | U | Vergleich allein nach `jobId` |
| V6 | J2 ohne Gewinn, der Vermerk hält noch | Wert bleibt unbestimmt, Vermerk unverändert | U | J2 schreibt den Wert |
| V7 | Vermerk mit zwei Einträgen in `jobs`, einer mit `unknown`, über `putPortableBlock` und `putBlock` gelesen und ersetzt | jedes Feld unverändert zurück | V, I | `jobs` nicht gespeichert; `causes` je Auftrag vertauscht |
| V8 | `eraseTenant` mit einem Vermerk mit zwei Einträgen in `jobs` | zählt eins (`PERS-CT-26`); `limit` halbiert ihn nicht | V, I | Zeilen aus `jobs` mitgezählt |
| V9 | vorhandener Vermerk ohne `jobs` nach dem Upgrade; nächster Auftrag mit Gewinn | `jobs` leer gelesen; der Auftrag gilt als neu (V3) | I; Upgrade wie bei den vorhandenen Upgrade-Fällen | Lesen scheitert an der fehlenden Angabe |
| V10 | zwei gleichzeitige Übergänge neben einer offenen Transaktion, die einen Vermerk ohne `jobs` schreibt | beide warten; nach dem Commit richtet genau einer die Spalte ein, der Vermerk trägt jedes Feld | I; dazu `make recalculation-block-upgrade` gegen einen Bestand, einmal wiederholt | Übergang ohne Tabellensperre |

**Zusammentreffen mit [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)**
(`SPEC-388` Nr. 1 b), `SPEC-402` Nr. 7 f) und Nr. 8):

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | `DELETE_RELATION` ohne `unknown` am Prozess; die Kantenmenge oder `$id` eines Endes trägt es | Befehl wirkt, `RightsChange.unknown` ist wahr | U | Angabe am Guard fest falsch; Guard erhält allein die Urheber des Prozesses |
| Z2 | `END_ASSIGNMENT` ohne `unknown` am Prozess; die Zuweisungslage der Identität bzw. einer weiteren derselben Person oder `$id` der Identität bzw. Rolle trägt es | wie Z1; ohne einen solchen Stand ist die Angabe falsch | U | wie Z1; dazu je Stand: Lesung ausgelassen |

**Ganzer Weg** (`make e2e-embedded`):

| Zelle | Eingang | Ausgang | Rote Mutation |
|---|---|---|---|
| E1 | Probe des Berichts: Löschung kommt beim Start aus der Ablage, der neue Wert gibt einer unbeteiligten Person das Lesen | Wert unbestimmt mit Vermerk; das Lesen bleibt `ACCESS_DENIED` | wie P1 |
| E2 | wie E1, der neue Wert gibt niemandem ein Recht | neuer Wert, kein Vermerk | wie P2 |
| E3 | Kontrolle: Die begünstigte Person entfernt die Beziehung selbst | `OWN_ADVANTAGE_REJECTED` am Befehl | Prüfung am Befehl entfernt |
| E4 | B bis F aus `POL-E2E-047`, je Attribut mit einem Auftrag, dessen Urheber unbekannt sind | C neu; B, D, E, F unbestimmt | wie P1 bis P6, je Attribut eine |
| E5 | danach alle Eingaben von B, D, E und F neu geschrieben | wieder bestimmt, kein Vermerk | Ausnahme: [slice-628](../open/slice-628-vermerk-beenden-und-beitraege-abloesen.md), siehe „Abgleich vor dem Bau“ |
| E6 | nach E1 ergibt eine weitere Berechnung wieder `baseline` | bestimmt, kein Vermerk | wie W7 |

### Satztabelle

| Satz | Träger |
|---|---|
| `SPEC-386` Nr. 3 „Tragen die Urheber einer Neuberechnung `unknown`, ist `P` jede Identität des Mandanten“ | P1, P2, P10, P11, P13 |
| dieselbe Stelle: Identitäten, „die es selbst sind oder deren Wege …, auch über die Beziehungen nach Nr. 4 c), es erreichen“ | P1, P6, P7, P8 |
| dieselbe Stelle: Regel ohne Weg, `resource.*` und `target.*` | P3, P4, P5 |
| dieselbe Stelle: „Diese Suche zählt zum Aufwand nach Nr. 5“, „jede dabei gelesene Identität“; `SPEC-392` | P12 |
| dieselbe Stelle: „bleibt `P` jede Identität; kein `onlyBy`, `checked` oder `exemptAt`“ | P10, P18 |
| dieselbe Stelle: „Sind `actors` leer und fehlt `unknown`“ | P17 |
| `SPEC-388` Nr. 1 a) „`unknown` hat keine Position“ | P15 |
| `SPEC-388` Nr. 1 b) Herkunft der Angabe | W1, W2 |
| `SPEC-388` Nr. 1 b) (1) | P1, P10 |
| `SPEC-388` Nr. 1 b) (2), `RCG-CT-02` | Ausnahme: slice-354; bis dahin bleibt das Verhalten bei `PROCESSING` gleich, vorhandene Fälle zu `END_ASSIGNMENT` und `DELETE_RELATION` |
| `SPEC-388` Nr. 1 b) (3) | P16 |
| `SPEC-304` `RCG-CT-01` | Vertragsfall (a) bis (j) am Double; an `ModelRightsChangeGuard` ohne (f), Träger slice-530 |
| dieselbe Stelle: `P` aus Personen der `actors`, Dienstidentitäten | Ausnahme: unverändert, vorhandene Fälle in `RightsChangeGuardTest` und `OwnAdvantageCommandTest` |
| `SPEC-386` Nr. 5 Ergebnisse | P1, P12, P14, W3, W4 |
| `SPEC-386` Nr. 9 a) Wert unbestimmt, Form des Vermerks | W3, V1, V7 |
| `SPEC-386` Nr. 9 a) allein „das Attribut“; `SPEC-004` j) Ergebnisumfang | W10, W11, W12 |
| `SPEC-004` j) Vorrang beim Rückschreiben, Berechnungsstand | W13, W14 |
| `SPEC-386` Nr. 9 a) (2) Ende mit `baseline`, abhängiges Attribut | W15 |
| `SPEC-386` Nr. 9 a) `baselineErased` | Ausnahme: [slice-585](../open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) |
| `SPEC-386` Nr. 9 a) (1) `rewritten` | Ausnahme: Träger slice-618 und slice-628; Wirkung der gesetzten Angabe in W6 |
| `SPEC-386` Nr. 9 a) (2) Ende des Vermerks | W6, W7, V6; Attribut nicht mehr rechterelevant: Ausnahme, slice-622 |
| `SPEC-386` Nr. 9 a) (2) Auftrag, der noch nicht beitrug; weitere Urheber desselben Auftrags | V3, V4, V5 |
| `SPEC-386` Nr. 9 a) (2) Prüfung jedes anderen Werts nimmt die `causes` jedes bestehenden Vermerks hinzu | W1 |
| `SPEC-386` Nr. 9 a) (3) | W3, W4, V2 |
| `SPEC-386` Nr. 9 a) (4) Vermerk des Verwerfens | Ausnahme: [slice-417](../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| `SPEC-402` Nr. 8 „Eine Berechnung prüft gegen jede Identität …“, „schreibt sie ihn zurück“, „macht sie ihn unbestimmt“ | P1, P2, W3, E1, E2 |
| `SPEC-402` Nr. 8 „sein Vermerk führt mindestens alle Eingaben, die die Berechnung liest“ | W5 |
| `SPEC-402` Nr. 8 „entfällt `unknown` mit seinen `causes`. Die Urhebermenge des Attributs behält `unknown`“ | W6, W7 |
| `SPEC-402` Nr. 8 Bestätigen | Ausnahme: [slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) |
| `SPEC-402` Nr. 8 Prozessinstanz mit `unknown` | Ausnahme: slice-354 |
| `SPEC-404` Nr. 4 | Ausnahme: slice-523 (§1) |
| `POL-E2E-057` | Ausnahme: (a), (b) und (d) slice-354; G, H und (c) slice-523 |
| `SPEC-441` Nr. 6 d), f) und i) | V7, V8, V9, V10 |
| `POL-E2E-047`, Anteil der Berechnung | E4; E5: [slice-628](../open/slice-628-vermerk-beenden-und-beitraege-abloesen.md); das Bestätigen dort: slice-583, das ganze Szenario: slice-509 |
| [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md), Fitness Function: `PERS-CT-34`, `PERS-CT-35` (`make contract-test`, `make integration-test`) | Ausnahme: [slice-581](../open/slice-581-quellmengen-berechneter-werte-fuehren.md), Quellmengen |
| dieselbe: `TGT-CT-18` (`make contract-test`) | Ausnahme: [slice-586](../open/slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md), je Connector slice-501 bis slice-506 |
| dieselbe: `E2E-063` (`make e2e-embedded`) | Ausnahme: [slice-584](../open/slice-584-berechnete-werte-geloeschter-objekte-tilgen.md), offener Teil von Lauf (8) [slice-585](../open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) |
| dieselbe: `E2E-064` (`make e2e-embedded`) | Ausnahme: [slice-585](../open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) |
| dieselbe: `POL-E2E-047` (`make e2e-embedded`) | Zeile darüber |
| dieselbe: `PROV-E2E-023` (E2E der Provisionierung) | Ausnahme: [slice-587](../open/slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md) |
| [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), Fitness Function: `POL-E2E-014`, `-015`, `-032`, `-035`, `-037`, `-039`, `-043`, `-044`, `-045` | Ausnahme: [slice-649](../open/slice-649-offene-szenarien-zu-eigenen-vorteilen-belegen.md); er nennt die vorhandenen Fälle |
| dieselbe: `POL-E2E-046` | Ausnahme: slice-647, kommt mit der nächsten Planung |
| dieselbe: `SEC-46`, `SEC-55`, `SEC-56` (Security-Negativtests) | Ausnahme: [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md), ganzer Katalog aus `SPEC-057` |
| [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Löschen nach Restore; [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und m) | E1, E2, E3 |

Den vollständigen Restore mit einem Sicherungswerkzeug fährt der Slice nicht: E1 stellt den Zustand danach her, und der
Start läuft auf dem regulären Weg.

### Überschneidungen

Stand 2026-12-22, Pläne und Zweige:

| Slice | Gemeinsam | Folge |
|---|---|---|
| [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) | `blf-engine` und `referenzanwendung`, andere Dateien | laufen nebeneinander |
| [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) | `blf-testing`, andere Dateien | laufen nebeneinander |
| [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | sein Produktabschnitt ändert `ObjectMutationRights.kt`, `MutationReadView.kt` und den Vergleich pseudonymisierter Werte | nicht zugleich mit dem Produktabschnitt; wer als Zweiter beginnt, wartet auf den Merge des Ersten |
| [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) | `blf-engine`, andere Dateien | laufen nebeneinander |
| [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md) | Vertrag des `RecalculationStore` mit seinem Double, `Defect`, DDL-Fixtures der Persistenz | abgeschlossen; dieser Slice setzt auf dessen Stand auf (§4) |

Matrix, Stempel und Sensorzeilen teilt jeder Slice; wer später nach `main` geht, erzeugt sie nach dem Merge neu.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Festlegung zu `unknown` (`SPEC-388` Nr. 1 b), `SPEC-386` Nr. 3, `RCG-CT-01`)
steht auf `main`. Der Plan-Review vom 2026-12-22 (`docs/reviews/`) ist eingearbeitet.
Der Operator hat den Bau nach slice-571 am 2026-12-22 freigegeben. Der Abgleich mit
[slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) ist getroffen (§1).

**Start** (`next` → `in-progress`): [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md)
liegt in `done/` (erfüllt am 2026-12-22): Er ändert ebenfalls den Vertrag des `RecalculationStore` mit seinem Double,
`Defect` und die DDL-Fixtures der Persistenz. Dieser Slice setzt auf dessen Stand auf und erzeugt Fixtures und
Signaturstand darauf neu. Außerdem ändert kein Slice in `in-progress/` `RecalculationRightCheck.kt`,
`ObjectMutationRights.kt`, den Vermerk der Neuberechnung oder den Guard in `blf-policy` (Ort: die Pläne in
`in-progress/`; bei slice-317 zählt der Beginn seines Produktabschnitts). Abgleich vom 2026-12-22 mit Plänen und Zweigen
von slice-075, slice-302, slice-317 und slice-566: Keiner ändert diese Dateien; der Produktabschnitt von slice-317 hat
nicht begonnen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md),
[slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) und
[slice-585](../open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vermerk und Prüfung gehen nicht in einem Review durch; dann
  zuerst die Prüfung.
- `in-progress` → `open` (blockiert): Die Suche nach Identitäten ohne Weg ist mit dem Vertrag von `RightsChangeGuard`
  nicht ausdrückbar; der Architect entscheidet über den Vertrag.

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

- In großen Mandanten kann die Prüfung ihre Grenze überschreiten; wie oft, ist nicht gemessen. Aufwand und Zeit misst
  [slice-620](../open/slice-620-aufwand-der-suche-bei-unbekannten-urhebern-messen.md). —
  **Ausgang:** weiter offen;
  gemessen wird in slice-620, Register
  [Aufwandsgrenze](../observations/BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/evidence/slice-582.md).
- Die Suche nach Identitäten zählt in großen Mandanten viel Aufwand: `EffectiveRoleSource` und `PlannedRelationSource`
  antworten nur je Identität, eine Suche von der Berechtigung oder der Beziehung aus bieten sie nicht. Eine
  Überschreitung ist sicher (der Wert wird unbestimmt), kann nach einem Restore aber viele Werte treffen. —
  **Ausgang:** weiter offen;
  gemessen wird in slice-620, Register
  [Aufwandsgrenze](../observations/BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/evidence/slice-582.md).
- Die Suche fragt die vorgemerkten Beziehungen je Identität ab; bei großen Mandanten kostet eine Berechnung mit
  unbekannten Urhebern entsprechend viele Abfragen unter dem Rechtezähler. — **Ausgang:** weiter offen;
  gemessen wird in slice-620, Register
  [Aufwandsgrenze](../observations/BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/evidence/slice-582.md).
- `rewritten` setzt kein Hauptquelltext (`SPEC-386` Nr. 9 a) (1)); ein Vermerk endet damit nur über `baseline`, und E5
  läuft hier nicht. E5 trägt slice-628, das Festhalten
  [slice-618](../open/slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md). —
  **Ausgang:** eingetreten und übergeben: slice-618 und slice-628.
- Das Ereignis des Zurückschreibens trägt die vereinigten Urheber der Prüfung, `SPEC-386` Nr. 8 d) nennt allein die des
  Auftrags. Die Menge ist größer als verlangt; die Abweichung bestand vor diesem Slice. Träger ist
  [slice-619](../open/slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md). Nach einer Abweisung
  nimmt das Ereignis auch die Urheber anderer Vermerke auf; kein Test hält das (Zelle E7 dort). —
  **Ausgang:** eingetreten und übergeben: slice-619.
- Ob nach einer Abweisung ein Folgeauftrag ein Attribut neu rechnet, das das abgewiesene liest, war nicht geprüft. Er
  tut es (Zelle W15). — **Ausgang:** entfallen.
- Nimmt eine Modelländerung einem Attribut die Rechterelevanz, während sein Vermerk besteht, hält der Vermerk nicht
  (V-4 der Verifikation). Träger ist
  [slice-622](../open/slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md). —
  **Ausgang:** eingetreten und übergeben: slice-622.
- Wird ein Regelpaket aktiviert, während eine geänderte Eingabe noch auf ihre Neuberechnung wartet, kann ihr Urheber
  bei der ersten Berechnung fehlen.
  Träger ist [slice-621](../open/slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md). —
  **Ausgang:** eingetreten und übergeben: slice-621.
- [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
  prüft Urheber an einem
  bestehenden Vermerk nach `SPEC-386` Nr. 9 a) (2); der Satz hat sich mit dem Lastenheft 0.115.0 geändert. Wer zuerst
  baut, prüft den geltenden Wortlaut. — **Ausgang:** entfallen. Dieser Slice hat
  zuerst gebaut (V3 bis V5); slice-568 liest den geltenden Wortlaut vor seinem Start.
- Das Upgrade vorhandener Vermerke trifft Installationen mit laufenden Aufträgen. — **Ausgang:** entfallen: V9 und
  V10 belegen, dass der Bestand jedes Feld behält und Schreiber warten; `make recalculation-block-upgrade`
  lief zweimal mit Exit 0, auch mit sechs Vermerken ohne Verlust. Ein Release gibt es noch nicht.

**Fragen an den Architect:** keine, die diesen Slice aufhält; die Klarstellung zu `SPEC-004` j) (Berechnungsstand
zurückgehaltener Ergebnisse) hat der Architect am 2026-12-23 bestätigt; der Wortlaut folgt.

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

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Sind Urheber eines Werts unbekannt, prüft die Neuberechnung, ob der neue Wert irgendeiner
  Identität ein Recht gäbe. Ist das so oder bleibt es offen, wird der Wert unbestimmt statt geschrieben. Das hält auch
  nach einem Restore und über die Urheber, die ein Prozess seit slice-566 aus Relationspfaden mitbringt.
- **Was ging anders als geplant:** Das Review fand, dass eine Abweisung auch unbeteiligte Werte zurückhielt (F-2). Die
  Korrektur ließ an der Aufwandsgrenze den Berechnungsstand aus; ein älterer Auftrag konnte den neueren Wert
  überschreiben (V-1). Beides ist behoben (W10 bis W14). Nach dem Einarbeiten von slice-566 fehlte ein Fall zum Beenden
  einer Zuweisung mit unbekannten Urhebern (V-8); ihn trägt Zelle Z2 (`2b7590a91`), unter sechs Mutationen rot. Der
  Code war dort richtig. Die Satztabelle führte die Fitness Functions zweier ADRs nicht (V-11); sie sind
  nachgetragen, die Szenarien ohne Träger sammelt slice-649.
  V-10 betraf die Planung zu slice-614 und ist mit dem Neuschnitt auf `main` erledigt.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-582-code-review.md) und
  [Verifikation](../../../reviews/2026-12-23-slice-582-verifikation.md).
- **Lauf vor dem Review:** `make e2e-embedded`, Exit 0, nach Zeitstempel auf `ecff04c7e`; nach `d3adf9aea` lief die
  betroffene Klasse erneut.
- **Läufe an der Closure**, alle nach dem Einarbeiten von slice-566 aus `main`:

  | Target | Commit | Exit | Umfang |
  |---|---|---|---|
  | `make test` | `f3e11f89e` | 0 | |
  | `make contract-test` | `f3e11f89e` | 0 | 598 Fälle |
  | `make integration-test` | `f3e11f89e` | 0 | 5 Einheiten |
  | `make spec-abdeckung` | `f3e11f89e` | 0 | 0 Befunde |
  | `make stempel-check` | `f3e11f89e` | 0 | jede Integrationseinheit gültig gestempelt |
  | `make e2e-embedded` | `0124c6790` | 0 | 236 Fälle, keiner übersprungen |
  | `make keycloak-e2e-embedded` | `0124c6790` | 0 | 15 Fälle, keiner übersprungen |
  | `make gates` | `0124c6790` | 0 | |

  Von `f3e11f89e` bis `0124c6790` ändern sich Matrix und Stempel. Nach `0124c6790` ändern sich nur Dokumente, auch durch
  den Merge von `main` (`0c8201db2`); sie lösen nach `SPEC-542` Anm. 10 Nr. 6 keinen Lauf aus. Frühere Läufe auf
  `80c8660a5` waren ebenfalls grün; sie zählen nicht, weil slice-566 danach Code brachte.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-004` j) nannte das durch einen Vermerk zurückgehaltene Ergebnis nicht,
  und kein Fall hielt, dass auch es den Berechnungsstand festhält. So blieb V-1 im Review unbemerkt. Der Architect hat
  den Satz am 2026-12-23 bestätigt. Eine neue Regel braucht es nicht: „je Zelle mit roter Mutation“ gilt schon.
- **Beobachtungs-Register:**
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-582.md),
  [Korrektur erzeugt neue Lücke](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-582.md),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-582.md),
  [Aufwandsgrenze](../observations/BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/evidence/slice-582.md),
  [Folgepflicht ohne Träger](../observations/BEO-ALL/folgepflicht-einer-adr-ohne-traeger/evidence/slice-582.md).
- **Folge-Slices:** slice-354 folgt unmittelbar. Reste tragen slice-618, slice-619, slice-620, slice-621, slice-622 und
  slice-628 (Kennung kommt mit der Fassung der Spezifikation), slice-530 (`RCG-CT-01` (f) am Guard), slice-583 und
  slice-509 (Rest von `POL-E2E-047`), slice-649 (offene Szenarien zu eigenen Vorteilen).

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
`blf-policy`, `blf-api` und die Persistenz.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/urheberregeln-oeffnen-ketten` und
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`.

Alle berührten Sub-Areas GF.
