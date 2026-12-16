# Slice slice-426: Integrationsfälle von Persistenz, Archiv und Keycloak-Connector mit Tags versehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1, Nr. 3
c) und Nr. 5) · [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 und Nr. 4 a)) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:**
[`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12
(Tag und Herkunft der Vertragsfälle).

**Verantwortlich:** Codex (Implementer, Zweig `slice-426`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Integrationsfälle der PostgreSQL-Persistenz, des Archivs und des Keycloak-Connectors tragen ihre
Festlegungen als `@spec` im KDoc, soweit sie sie prüfen: 32 Dateien mit 151 Fällen in drei Gruppen (Stand 2026-12-14).
Eine Datei mit sechs Fällen trägt schon ein `@spec`. 14 weitere Dateien mit 90 Fällen nennen Kennungen im Kommentar.
Eine Datei mit sechs Fällen nennt eine Katalog-Kennung im Fallnamen. 16 Dateien mit 49 Fällen nennen keine Kennung.
Dazu kommen elf Hilfsdateien ohne Fall.

1. Audit, Auditkette, Tresor und Signaturen: `AuditPruefLesebildIntegrationTest`, `AuditSchreibpfadIntegrationTest`,
   `AuditLesepfadIntegrationTest`, `AuditSupplementIntegrationTest`, `AuditCheckpointSignaturenIntegrationTest`,
   `KetteMitDriftIntegrationTest`, `PostgresPseudonymVaultIntegrationTest` und `PersistenzSignaturenIntegrationTest` —
   acht Dateien mit 30 Fällen; vier Dateien mit 18 Fällen nennen heute eine Kennung im Kommentar, vier mit 12 Fällen
   keine.
2. Objekt-, Relations- und Datensatzspeicher, Sperren, Zähler, Befehlsspeicher, Provisionierungsspeicher und Registry:
   `ObjektUndRelationsspeicherIntegrationTest`, `RecordstoreUndMandantensatzIntegrationTest`,
   `ProvisionierungsspeicherIntegrationTest`, `PostgresRecordValuesIntegrationTest`,
   `PostgresRecordMigrationIntegrationTest`, `PostgresCounterStoreIntegrationTest` (trägt ein `@spec`),
   `PostgresCommandStoreIntegrationTest`, `PostgresCommandLockIntegrationTest`, `PostgresTenantLockIntegrationTest`,
   `RegistryObjectPortIntegrationTest`, `ObjectVersionProvenanceIntegrationTest`, `DezimallistenIntegrationTest` und
   `PrincipalLinkIntegrationTest` — 13 Dateien mit 60 Fällen. Sechs Dateien mit 47 Fällen nennen eine Kennung im
   Kommentar einschließlich des Tags. Eine Datei mit sechs Fällen nennt eine Katalog-Kennung im Fallnamen.
   Sechs Dateien mit sieben Fällen nennen keine Kennung.
3. Outbox, Neuberechnungsspeicher, Schema und Upgrades der Persistenz, Archiv und Keycloak-Connector:
   `OutboxUndNeuberechnungsspeicherIntegrationTest`, `PostgresOutboxStoreIntegrationTest`,
   `PostgresRecalculationIntegrationTest`, `PortableRecalculationBlocksIntegrationTest`,
   `PostgresSchemaIntegrationTest`, `NeutralesUpgradeIntegrationTest`, `AuftragsspeicherUpgradeIntegrationTest`,
   `BerechnungsstandUpgradeIntegrationTest`, `PersistenzVertragsfaelleTest` (Vertragsnachweise aus dem Bericht,
   Tags für zusätzlich geprüfte Festlegungen), `ArchiveIntegrationTest` und `KeycloakIntegrationTest` — elf
   Dateien mit 61 Fällen; sechs Dateien mit 37 Fällen nennen heute eine Kennung im Kommentar, fünf mit 24 Fällen keine.

Der Slice trägt den Gegenstand von `slice-427` und `slice-428`: Alle drei Gruppen brauchen dieselbe Testumgebung
(`make integration-test` mit Docker) und denselben Lauf der Closure, und kein Start-Trigger einer Gruppe hängt an einem
Slice der anderen.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt), `slice-427` und `slice-428` (Gegenstand, §3 und DoD sind hier zusammengeführt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Keine Tags in den Dateien ohne Fall (`AuditSupplementVectors.kt`, `PruefpunktBytes.kt`, `CommitFehler.kt`,
  `SatzspeicherTabellen.kt`, `PolicyDatenSicht.kt`, `MitPersistenzUmgebung.kt`, `PersistenzTestumgebung.kt`,
  `OutboxZeilen.kt`, `ArchiveTestumgebung.kt`, `KeycloakTestumgebung.kt`, `KeycloakZiel.kt`) — sie sind Hilfsdateien des
  Quellsatzes; ein Tag an einer Klasse ohne Fall gilt für keinen Fall und das Werkzeug meldet ihn als Hinweis. Ihre
  Kennungen im Kommentar bleiben, wie sie sind.
- Kein Tag für eine Kennung, die der Fall nicht prüft; `SPEC-542` (Rahmen der Stufe) ist keine Festlegung, die ein
  Fall prüft, wenn er allein den Rahmen nutzt — der Tag nennt, was der Fall belegt, nicht, womit er läuft.
- Kein Ergebnis in der Matrix: Integration zählt getaggt, nicht bestanden
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 c)); ob und wie das
  Ergebnis lesbar wird, trägt
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md),
  nicht dieser
  Slice.
- Kein strenger Modus — Re-Evaluierungs-Trigger der ADR, nach dem letzten Nachtag-Slice.
- Kein Umbenennen von Fällen und keine Änderung der Fixtures, des DDL oder der Compose-Datei — die Eingänge der
  Generator-Einheit bleiben unberührt, nur der Quellsatz `src/integration/kotlin` ändert sich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Tags: Jeder Fall der Dateien aus §3, der eine Festlegung prüft, trägt sie als `@spec`
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)). Der Bericht liefert die Vertragskennungen
      von `PersistenzVertragsfaelleTest` (`SPEC-545` Anm. 12 Nr. 2 b)). Dort steht ein Tag nur für zusätzlich geprüfte
      Festlegungen. §7 nennt ungetaggte Fälle mit Datei und Grund.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form; die Matrix liegt mit Commit vor, erzeugt
      nach dem letzten Merge von `main` in den Zweig.
- [x] Läufe: `make gates` grün; `make integration-test` Exit 0 mit gültigem Stempel jeder berührten
      Integrationseinheit, die Stempel sind committet; `make stempel-check` nennt keine Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags entfällt (interne Testzuordnung).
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
| 30 Dateien unter `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/` (Gruppe 1: acht, Gruppe 2: 13, Gruppe 3: neun; Liste in §1 und in der Tabelle unten) | update | Tag-Form und Zuordnung nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `ArchiveIntegrationTest.kt` unter `blf/adapters/driven/blf-archive-postgresql/src/integration/` | update | dito |
| `KeycloakIntegrationTest.kt` unter `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` | update | dito |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| Persistenz, Quellsatz `integration`: Audit, Tresor, Signaturen | Test-Slices der Persistenz ändern `src/test`, nicht `src/integration`: [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) | alle Fälle der acht Dateien | jetzt; drei Gruppen, ein Lauf `make integration-test` |
| Persistenz, Quellsatz `integration`: Objekte, Datensätze, Sperren, Zähler | [slice-338](../done/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md), [slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md), [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) ändern `src/test` | alle Fälle der 13 Dateien | jetzt |
| Persistenz, Archiv, Connector: Quellsatz `integration` | [slice-341](../in-progress/slice-341-postgresql-archiv-abdecken.md), [slice-349](../in-progress/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md), [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md), [slice-339](../open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md) ändern `src/test` | alle Fälle der elf Dateien | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`a267612d8`, 2026-12-14) mit `git ls-files` über die
Kotlin- und Java-Dateien in `src/integration` der drei Projekte. Messbefehle je Datei:

```sh
grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b' "$datei"
grep -cE '^\s*(/\*\*|\*)\s*@spec\b' "$datei"
grep -E '^\s*(//|/\*|\*)' "$datei" |
  grep -oE '\b(LH-(FA|QA|RB)-[0-9]+|SPEC-[0-9]+|[A-Z]+(-[A-Z]+)*-CT-[0-9]+|ISO-[0-9]+)\b' | sort -u
```

Die Zuordnung der Kennungen zum Kommentar und zum Fallnamen folgt den Fundzeilen. Summen stehen in §1.
Die Wiederholungsmessung am Stand von `33e02aa77` bestätigt 32 Testdateien mit 151 Fällen und elf Hilfsdateien.
Die letzte Spalte zeigt die fallweise Zuordnung nach Abgleich der Assertions mit der Spezifikation.
Die Festlegungen mit ihren Unterpunkten stehen im KDoc des Falls oder seiner Klasse.
Die Kennungen im Fallnamen und im Rumpf sind unter der Tabelle ausgewiesen.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `AuditPruefLesebildIntegrationTest.kt` | 6 | 0 | SPEC-222 | `SPEC-441` `SPEC-314` |
| `AuditSchreibpfadIntegrationTest.kt` | 3 | 0 | — | `SPEC-441` `SPEC-352` |
| `AuditLesepfadIntegrationTest.kt` | 5 | 0 | — | `SPEC-441` · 1 ohne Tag |
| `AuditSupplementIntegrationTest.kt` | 2 | 0 | SPEC-123 SPEC-441 | `SPEC-123` `SPEC-441` |
| `AuditCheckpointSignaturenIntegrationTest.kt` | 1 | 0 | — | `SPEC-222` `SPEC-441` |
| `KetteMitDriftIntegrationTest.kt` | 1 | 0 | SPEC-123 SPEC-441 | `SPEC-123` `SPEC-441` |
| `PostgresPseudonymVaultIntegrationTest.kt` | 3 | 0 | — | `SPEC-236` |
| `PersistenzSignaturenIntegrationTest.kt` | 9 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-402 SPEC-441 SPEC-446 | `SPEC-446` `SPEC-441` `SPEC-451` |
| `AuditSupplementVectors.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PruefpunktBytes.kt` | 0 | — | SPEC-222 | kein Fall, kein Tag-Ziel |
| `CommitFehler.kt` | 0 | — | SPEC-087 SPEC-441 | kein Fall, kein Tag-Ziel |
| `ObjektUndRelationsspeicherIntegrationTest.kt` | 12 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 | `SPEC-300` `SPEC-441` `SPEC-256` · 2 ohne Tag |
| `RecordstoreUndMandantensatzIntegrationTest.kt` | 14 | 0 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 SPEC-446 | `SPEC-446` `SPEC-300` `SPEC-256` `SPEC-441` |
| `ProvisionierungsspeicherIntegrationTest.kt` | 7 | 0 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-300 SPEC-446 | `SPEC-300` `SPEC-441` `SPEC-451` |
| `PostgresRecordValuesIntegrationTest.kt` | 6 | 0 | — | `SPEC-446` `PERS-CT-14` |
| `PostgresRecordMigrationIntegrationTest.kt` | 3 | 0 | — | — · 3 ohne Tag |
| `PostgresCounterStoreIntegrationTest.kt` | 6 | 1 | SPEC-441 | `SPEC-441` (Klassentag) |
| `PostgresCommandStoreIntegrationTest.kt` | 2 | 0 | — | `SPEC-441` · 1 ohne Tag |
| `PostgresCommandLockIntegrationTest.kt` | 2 | 0 | SPEC-443 | `SPEC-441` `SPEC-443` |
| `PostgresTenantLockIntegrationTest.kt` | 1 | 0 | — | `SPEC-441` |
| `RegistryObjectPortIntegrationTest.kt` | 4 | 0 | — | `SPEC-441` `SPEC-256` `SPEC-254` · 1 ohne Tag |
| `ObjectVersionProvenanceIntegrationTest.kt` | 1 | 0 | — | `SPEC-441` |
| `DezimallistenIntegrationTest.kt` | 1 | 0 | — | `SPEC-254` |
| `PrincipalLinkIntegrationTest.kt` | 1 | 0 | — | `SPEC-349` |
| `SatzspeicherTabellen.kt` | 0 | — | SPEC-446 | kein Fall, kein Tag-Ziel |
| `PolicyDatenSicht.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `MitPersistenzUmgebung.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PersistenzTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `OutboxUndNeuberechnungsspeicherIntegrationTest.kt` | 8 | 0 | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) SPEC-441 | `SPEC-441` |
| `PostgresOutboxStoreIntegrationTest.kt` | 7 | 0 | — | `SPEC-441` · 1 ohne Tag |
| `PostgresRecalculationIntegrationTest.kt` | 6 | 0 | — | `SPEC-441` |
| `PortableRecalculationBlocksIntegrationTest.kt` | 5 | 0 | — | `SPEC-441` |
| `PostgresSchemaIntegrationTest.kt` | 1 | 0 | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) `SPEC-256` `SPEC-446` |
| `NeutralesUpgradeIntegrationTest.kt` | 3 | 0 | SPEC-542 | — · 3 ohne Tag |
| `AuftragsspeicherUpgradeIntegrationTest.kt` | 2 | 0 | — | `SPEC-441` |
| `BerechnungsstandUpgradeIntegrationTest.kt` | 4 | 0 | — | — · 4 ohne Tag |
| `PersistenzVertragsfaelleTest.kt` | 13 | 0 | SPEC-081 SPEC-542 | `SPEC-441` `SPEC-256` `SPEC-446` · 8 ohne Tag |
| `OutboxZeilen.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `ArchiveIntegrationTest.kt` | 6 | 0 | SPEC-411 SPEC-542 | `SPEC-411` `SPEC-267` |
| `ArchiveTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `KeycloakIntegrationTest.kt` | 6 | 0 | SPEC-135 SPEC-212 SPEC-220 SPEC-450 SPEC-542 | `SPEC-212` `SPEC-135` `SPEC-220` · 1 ohne Tag |
| `KeycloakTestumgebung.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| `KeycloakZiel.kt` | 0 | — | SPEC-299 | kein Fall, kein Tag-Ziel |

Kosten der Läufe: Der Eingang einer Integrationseinheit sind der Rahmen, die Verzeichnisse der Hülle und die Dateien
der Compose-Datei ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `tools/repo/stempel.sh`); der
Quellsatz `src/integration` liegt im Projektverzeichnis. Ein Kommentar dort macht den Stempel der Einheiten des
Projekts ungültig — die Integrationseinheit und die Test-Einheit `test-<Projekt>-jdk<z>` samt Einheiten, die das
Projekt im Klassenpfad nennen. Erwartet, nicht belegt: `make test` fährt sie neu, `make stempel-check` nennt die
Integrationseinheiten, und die Closure fährt `make integration-test` mit Docker (je Projekt `make
integration-test-<Projekt>`), die Stichprobe eingeschlossen, und committet die Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Die Generator-Einheit `ddl-<Projekt>` ändert
sich nicht, solange kein neutrales Schema und kein DDL berührt wird. Kein E2E-Lauf: Der Diff liegt nicht unter
`referenzanwendung/` und nicht im Rahmen.

- Vorgehen: Eine Kennung im KDoc oder Kommentar wird `@spec`, wo der Fall sie prüft
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5). Nennt der Kommentar
  keine Kennung, ordnet der Lauf den Fall der Festlegung zu, die er belegt — aus dem Namen der Klasse und des Falls
  gegen den Wortlaut der Stelle, nicht aus dem Ist; ist keine Festlegung zu benennen, bleibt der Fall ohne Tag, und §7
  nennt ihn. Die Zuordnung ist Urteil; deshalb liest das Review jeden neu gesetzten Tag vollständig gegen den
  Wortlaut. Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen: Der Slice schreibt keinen Fall.
- Ein Fall der Persistenz, der ein Vertragsfall (`PERS-CT-<NN>`, `VLT-CT-<NN>`) ist, braucht den Tag nicht: Der
  Bericht von `make contract-test` liefert die Kennung. Ein Tag mit derselben Kennung wiederholte sie.
- `PERS-CT-14` und `PERS-CT-16` stehen in der ersten Spalte der eingerückten Tabelle von `SPEC-441` und sind als
  Tag-Kennungen zulässig (`SPEC-545` Anm. 12 Nr. 1 a)). Der Fall in `PostgresRecordValuesIntegrationTest` prüft
  Textvergleich und UUID-Wertsemantik direkt. Ein Katalog-Tag setzt die Prüfung der Katalogzeile voraus.
- Der Fall `AuditChainStore erfüllt die Kettenverträge einschließlich PERS-CT-16` in `PersistenzVertragsfaelleTest`
  prüft auch, dass sein Bericht diesen Vertragsfall enthält. Die Matrix erhält die Vertragskennung über die
  `ruleId` im Bericht. Die DoD verlangt einen eigenen Tag für eine zusätzliche Festlegung, wenn der Fall sie prüft.

**Fälle ohne Tag:** [Fallgenaue Ausnahmen und Nachweisträger in §7](#fälle-ohne-tag).

**Prüfpunkt-Rundlauf**

`AuditPruefLesebildIntegrationTest` vergleicht den vollständigen gespeicherten Prüfpunkt im Lese- und im
Prüfpfad mit der Eingabe und verifiziert seine Signatur mit `PruefpunktBytes` (`SPEC-441` Nr. 7).
Die Byteprojektion nach `SPEC-222` Nr. 2 c) hält `AuditCheckpointSignaturenIntegrationTest` mit externen
Signaturen und einer Änderung der gespeicherten Signaturzeit um eine Nanosekunde. Der Vektortest vergleicht auch
den vollständigen gespeicherten Prüfpunkt im Lese- und Prüfpfad mit der Eingabe (`SPEC-441` Nr. 7).

**Abweichungen und Träger**

- Der Fall zum doppelten Relationsschlüssel auf der Altform `durchstich-objekte.sql` erwartet eine Ausnahme
  außerhalb von `StoreViolation`.
  `SPEC-441` Nr. 4 c) verlangt `UNIQUENESS_VIOLATED` für die Eindeutigkeitsverletzung.
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 19 führt die Entscheidung über den Geltungsbereich und das Orakel für `RelationStore.insert`.
- `SPEC-220` Nr. 9 c) schließt `master` als Ziel aus. Der Integrationsfall beobachtet bei `readState` und `apply`
  `MAPPING_VIOLATION` und einen unveränderten Anfragezähler. `SPEC-220` Nr. 1 a) legt den Fehler der
  Abbildungsprüfung fest. Die Einordnung der Laufzeitreaktion trägt
  [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
  Nr. 4. Der Integrationsfall ergänzt den Aufruf von `apply`.
- Derselbe Slice trägt in Nr. 6 den Unterschied zwischen Testkit und Katalog von `provisioning-target`. Der
  Integrationsbericht führt `TGT-CT-01` bis `TGT-CT-06`, `TGT-CT-11`, `TGT-CT-12` und `TGT-CT-14`, die letzten
  drei als Teil. Die übergebenen Fähigkeiten legen den Aufbau von `TGT-CT-01` und dem sechsten Fall von
  `TGT-CT-14` fest. Den Gesamtumfang des Katalogs legt `SPEC-450` Nr. 10 fest.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` liegt auf `main`; kein Slice dieser Gruppe wartet. Kein Slice in `in-progress/`
ändert den Quellsatz `src/integration` oder die Testquellen der drei Projekte in großem Umfang (Ort: die Pläne in
`in-progress/`, derzeit
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)
für `blf-persistence-postgresql` und `blf-archive-postgresql`). Docker steht für die Closure bereit; die Closure fährt
einen Lauf `make integration-test` für alle drei Integrationseinheiten und keinen zweiten schweren Lauf zugleich.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung der Fälle ohne Kennung oder das Review der 151
  Fälle passt nicht in einen Lauf; dann teilt der Planner nach den drei Gruppen aus §1.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert dieselben Dateien in großem Umfang oder hält
  Docker für sich; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, `make gates` ist grün, und jede
berührte Integrationseinheit hat einen gültigen Stempel nach `make integration-test`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall ohne Kennung im Kommentar ist ein Urteil des Laufs, kein Umformen: Ein falscher Tag behauptete einen
  Nachweis, den es nicht gibt (`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`). Das Review liest jeden gesetzten Tag
  gegen den Wortlaut; ein zweifelhafter Fall bleibt ohne Tag. **Ausgang: eingetreten.** Die Korrekturen und die
  ausstehenden Vertragsentscheidungen mit Trägern stehen in §7.
- Die Integrationsspalte der Matrix zeigt Tags. Die Bewertung des Ergebnisses trägt
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
  **Ausgang: eingetreten.** Die Fallliste führt die Integrations-Tags als `nicht bewertet`. Der Vertragsbericht und
  die Laufbelege führen die Ergebnisse.
- Docker und Speicher: `make integration-test` läuft allein und mit gedeckeltem Speicher.
  **Ausgang: entfallen.** Der gemeinsame Integrationslauf beendete alle Einheiten mit Exit 0.
- Der Slice bündelt drei Gruppen mit 32 Dateien in einem Review; die Befundzahl wächst mit der Zahl der Fälle, nicht der
  Lieferpunkte. Das Review liest jede Gruppe einzeln. Reicht ein Lauf nicht, teilt der Planner nach Gruppen (§4).
  **Ausgang: entfallen.** Review, Nachschau und Verifikation erfassen alle drei Gruppen im selben Schnitt.
- Der gemeinsame Stand enthält die neu erzeugte Matrix. **Ausgang: entfallen.** Der Lauf auf `ba627565d`
  erzeugte die in `e669bfefb` enthaltene Fassung.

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

### Ergebnis und Belege

Die [Nachverifikation](../../../reviews/2026-12-14-slice-426-nachverifikation.md#fallliste-und-laufbelege) bestätigt
auf `884a0aa0d` 151 Integrationsfälle, davon 126 getaggt mit 144 Tag-Zeilen. Die 25 Ausnahmen stehen unten.
Der externe Signaturvektor vergleicht den vollständig gespeicherten Prüfpunkt und prüft unabhängig davon die
Signatur gegen das feste Fixture. Die beiden Orakel tragen `SPEC-441` Nr. 7 und `SPEC-222` Nr. 2 c).

| Rolle | Verdikt und Beleg |
|---|---|
| Review | Nacharbeit F-1 bis F-8, [Erstbericht](../../../reviews/2026-12-14-slice-426-review.md#verdikt), Erstcommit `7fa7f1d20`. |
| Nachschau | F-1 bis F-8 nachgesehen, N-1 und N-2, [Nachschau](../../../reviews/2026-12-14-slice-426-review-nachschau.md#verdikt), Erstcommit `ea0569711`. |
| Verifier | V-1 sowie Auflagen A-1 und A-2, [Erstverifikation](../../../reviews/2026-12-14-slice-426-verifikation.md#verdikt), Erstcommit `b49d85ee4`. |
| Nachverifikation | V-1 geschlossen, keine neuen Befunde, [Nachverifikation](../../../reviews/2026-12-14-slice-426-nachverifikation.md#verdikt), Erstcommit `63176118c`. |
| Validator | Entfällt bei interner Testzuordnung. |

Die vier Berichte liegen unverändert in `77db34c26`. A-1 ist mit der Ausnahmetabelle, A-2 mit den unten
verankerten Trägern erfüllt. Der letzte
[geprüfte Implementer-Stand](../../../reviews/2026-12-14-slice-426-nachverifikation.md#fallliste-und-laufbelege)
belegt auf `619a2c6da` die Matrixerzeugung mit Exit 0 und null Formbefunden sowie `make integration-test` mit Exit 0,
fünf Einheiten PASS und 139 frisch gelaufenen Persistenzfällen. Die korrigierte Matrix und die im Lauf geschriebenen
Stempel liegen in `884a0aa0d`. Dort enden `make gates` und der Stempelcheck mit Exit 0.

| Lauf auf dem gemeinsamen Stand | Ergebnis |
|---|---|
| `make spec-abdeckung` | `ba627565d`, Exit 0, null Formbefunde. Die [Matrix](../../../developer/spec-abdeckung.md) liegt in `e669bfefb`. |
| `make contract-test` | `ba627565d`, Exit 0, 558 Fälle PASS. |
| `make integration-test` | `ba627565d`, Exit 0 nach 214 s, fünf Einheiten PASS. Die drei Integrationsquellsätze liefen frisch, mit 151 Fällen PASS. |
| `make stempel-check` | `ba627565d`, Exit 0, Selbstprobe und Stempel gültig. |
| `make gates` | `e669bfefb` auf `main`, Exit 0 einschließlich Stempelprüfung. |

Die gemeinsame Fallliste bestätigt 126 Integrationsfälle mit 144 Tag-Zeilen. Die 25 Ausnahmen unten
vervollständigen das Inventar. Gegenüber `884a0aa0d` hat derselbe Bestand an Integrationsquellen diese
Fallzuordnung geliefert. Die Stempel aus den gemeinsamen Läufen liegen in `e669bfefb`.

Der Diff der Testzuordnung enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

### Fachliche Übergabe und Steering Loop

**Steering-Loop-Eintrag — benannte Nachweislücken.** Ein direkter Aufruf von `RelationStore.insert` auf dem Altschema
endet bei demselben Relationsschlüssel in einer Ausnahme außerhalb von `StoreViolation`. Der registrierte Pfad
übersetzt die Eindeutigkeitsverletzung in `UNIQUENESS_VIOLATED`. Den Geltungsbereich von `SPEC-441` Nr. 4 c) samt
Orakel und gegebenenfalls Folgeänderung entscheidet [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
Nr. 19. Bei Keycloak gilt die Abbildungsprüfung aus `SPEC-220` Nr. 1 a). Die Laufzeitreaktion
`MAPPING_VIOLATION` für `readState` und `apply` gehört in [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
Nr. 4. Nr. 6 dort vergleicht die sechs vollständigen, drei teilweisen und sechs fehlenden Kennungen des realen
`provisioning-target`-Laufs mit dem Katalog nach `SPEC-450` Nr. 10.

**Beobachtungs-Register:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-426.md)
hält die Reichweite der Tags fest.
[`BEO-ALL/uebergebener-befund-ohne-traeger`](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-426.md)
hält die Konkretisierung beider Folgeträger fest. Die Wellen-Closure liest beide Beobachtungen.

### Fälle ohne Tag

Die Namen und Gründe entsprechen dem fallgenauen Abgleich in der Verifikation. Wo eine Testkit-Hülle allein die
Vertragsfälle ausführt, trägt ihr Bericht den Nachweis. Die Nachweislücken zu Keycloak und zur direkten Doppelanlage
haben die in der Tabelle bezeichneten Träger. Die übrigen Fälle halten den beschriebenen technischen Rand im jeweiligen
Test fest.

| Datei | Fall | Grund |
|---|---|---|
| `AuditLesepfadIntegrationTest.kt` | „ein fremder erster Installationsprüfpunkt wird beim Wechsel vom leeren Kopf nicht zurückgegeben“ | Abweisung am gespeicherten Installationskopf bei vorhandener fremder Installation: konkreter Übergang bei zuerst allein gespeichertem Prüfpunkt ohne eigene Festlegung im Vertrag |
| `BerechnungsstandUpgradeIntegrationTest.kt` | „hoehere erledigte Berechnung stoppt das Upgrade fuer offene Jobs und historische Cursor“ | Upgrade-Wächter für ältere offene Aufträge und historische Aktivierungscursor; die Spec regelt das Rückschreiben des Workers, der Fall startet den Worker nicht |
| `BerechnungsstandUpgradeIntegrationTest.kt` | „vorinstallierte leere Zieltabelle verdeckt keinen Vorrangkonflikt im Altbestand“ | Upgrade-Wächter für ältere offene Aufträge und historische Aktivierungscursor bei leerer vorinstallierter Tabelle |
| `BerechnungsstandUpgradeIntegrationTest.kt` | „fehlende historische Quittung sperrt den nicht entscheidbaren Vorrang“ | Upgrade-Wächter bei fehlender historischer Quittung |
| `BerechnungsstandUpgradeIntegrationTest.kt` | „vorhandener unvollstaendiger Zielstand bricht ab und bleibt unveraendert“ | Upgrade-Wächter bei vorhandener unvollständiger Zieltabelle |
| `NeutralesUpgradeIntegrationTest.kt` | „Upgrade des Zugriffs erhält eine unbefristete Zuweisung mit bisheriger Version“ | Bestandsübergang einer Zuweisung: der Fall prüft Daten und Version beim Upgrade, keine Operation des Zuweisungsports |
| `NeutralesUpgradeIntegrationTest.kt` | „Upgrade der Identität ergänzt Revisionssätze und bewahrt Objekt und Lebenslauf“ | Bestandsübergang einer Identität: der Fall prüft Daten und Revisionssatz beim Upgrade, keine Operation des Identitätsports |
| `NeutralesUpgradeIntegrationTest.kt` | „Upgrade des Pseudonymstands erhält die Bindungszeile und ergänzt einen leeren Schlüsselstand“ | Bestandsübergang des Pseudonymstands: der Fall prüft Bindungszeile und leere Zieltabelle beim Upgrade |
| `ObjektUndRelationsspeicherIntegrationTest.kt` | „ein doppelter Schluessel der Relation ist keine RELATION_INVALID“ | Direkte Doppelanlage auf der Altform: Der Fall schließt `StoreViolation` aus. Den Geltungsbereich von `SPEC-441` Nr. 4 c) trägt [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md) Nr. 19. |
| `ObjektUndRelationsspeicherIntegrationTest.kt` | „Gleichheitsformen ohne Eintrag gelingen, ein Eintrag ist nicht umgesetzt“ | Gleichheitsform in der Altform: Fall hält deren fehlende Umsetzung für einen Eintrag; die Spezifikation verlangt die Speicherung im passenden Schema |
| `PersistenzVertragsfaelleTest.kt` | „CommandStore erfüllt den Persistenzvertrag und weist eine Grenze von null ab“ | Bericht: CommandStore-Vertragsfälle; der Zusatz prüft Null als Limit, dessen Fehlerfolge für diesen Port die Festlegung nicht nennt |
| `PersistenzVertragsfaelleTest.kt` | „OutboxStore erfüllt den Persistenzvertrag“ | Bericht: OutboxStore-Vertragsfälle |
| `PersistenzVertragsfaelleTest.kt` | „Tresor erfüllt VLT-CT und Isolation mit eingeschränktem Anwendungslogin“ | Bericht: Tresor- und Isolationsvertragsfälle; Nutzung des eingeschränkten Logins ist Teil des Aufbaus |
| `PersistenzVertragsfaelleTest.kt` | „AuditChainStore erfüllt die Kettenverträge einschließlich PERS-CT-16“ | Bericht: AuditChainStore-Vertragsfälle, einschließlich Prüfung des Berichtseintrags PERS-CT-16 |
| `PersistenzVertragsfaelleTest.kt` | „AuditLog erfüllt den Persistenzvertrag“ | Bericht: AuditLog-Vertragsfälle |
| `PersistenzVertragsfaelleTest.kt` | „CounterStore erfüllt den Persistenzvertrag“ | Bericht: CounterStore-Vertragsfälle |
| `PersistenzVertragsfaelleTest.kt` | „UnitOfWork erfüllt den Persistenzvertrag mit Fehlern vor und nach dem Commit“ | Bericht: UnitOfWork-Vertragsfälle |
| `PersistenzVertragsfaelleTest.kt` | „PolicyDataSource erfüllt PDS-CT und Isolation auf der Lesesicht“ | Bericht: PolicyDataSource- und Isolationsvertragsfälle |
| `PostgresCommandStoreIntegrationTest.kt` | „CommandStore bewahrt Nanosekunden beim Schreiben und Ersetzen“ | Aufbewahrung von Nanosekunden und Ersetzen der bestehenden Zeile: eine eigene Auflösung oder Ersetz-Semantik legt der Speichervertrag für diese Operation nicht fest |
| `PostgresOutboxStoreIntegrationTest.kt` | „Abgeleitete Submikrosekunden-CHECKs erlauben NULL und beide Grenzen und weisen Überläufe ab“ | Adapterinternes Restfeld und die beiden Grenzen seines CHECK; die Spec beschreibt fachliche Zeiten, keine PostgreSQL-Restspalte |
| `PostgresRecordMigrationIntegrationTest.kt` | „Vorschritt hält alte UUID Zeiten und JSON-Werte in einer Nicht-UTC-Sitzung“ | Erhalt alter PostgreSQL-Kodierungen im technischen Vorschritt |
| `PostgresRecordMigrationIntegrationTest.kt` | „Überlänge UUID-Kollision und später JSON-Fehler lassen den alten Stand bestehen“ | Atomarer PostgreSQL-Vorschritt bei drei Datenfehlern der Altform |
| `PostgresRecordMigrationIntegrationTest.kt` | „Vorschritt und neutrales Prozessupgrade ergeben den Katalog einer Neuinstallation“ | Gleichheit des installierten Katalogs mit dem Ziel nach technischem Vorschritt und Prozessupgrade |
| `RegistryObjectPortIntegrationTest.kt` | „eine innerhalb desselben Mandanten mehrdeutige Objektkennung meldet einen Integritaetsfehler“ | Mehrdeutiges typeOf in einem künstlichen Datenstand: die Signatur legt den konkreten Integritätsfehler nicht fest |
| `KeycloakIntegrationTest.kt` | „die Vertragsfaelle von provisioning-target bestehen gegen Keycloak“ | Bericht: sechs vollständige und drei teilweise belegte Vertragskennungen. Den Abstand zum Katalog trägt [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md) Nr. 6. |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `integration`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
