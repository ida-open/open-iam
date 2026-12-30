# Slice slice-606: Kompositionen der Referenzanwendung mit getrenntem Classpath starten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md) · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 6 d) und e), Nr. 7 · `SPEC-061` · `SPEC-253` Nr. 4 · `SPEC-513`
· `SPEC-539` · `SPEC-542` Anm. 10 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Mess-Komposition steht mit Schemaprofil, Fällen und Messung im Projekt
`referenzanwendung-messkomposition`. Kein Prozess kann beide Kompositionen aus einem Classpath starten; die
Mess-Komposition führt `referenzanwendung-messung-types` als einziges Typmodul.

**Herkunft:** `SPEC-283` Nr. 6 d) und Nr. 7 mit dem Review dazu vom 2026-12-22 (Nachtrag 2); Tests und Profile sind am
selben Tag im Code geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Beide Kompositionen liegen im Hauptquellsatz, und `test`, `durchstich` und die Messung
haben je einen gemeinsamen Classpath. Sobald [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) die
Typmodule über `ServiceLoader` lädt, bekäme die Mess-Komposition auch die Typen der Basiskomposition.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Laden über `ServiceLoader` — in der Mess-Komposition
  [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md), in der Basiskomposition
  [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md).
- Keine weiteren Typartefakte in der Basiskomposition — das ändert ihren Start und liegt bei
  [slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md) und
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md). Ihr Fall hält hier den heutigen Bestand im
  Betrieb fest.
- Keine neue Messgröße und keine geänderte Grenze der Messung — ein anderer Vorgang.
- Kein geändertes Verhalten der Kompositionen — allein Ort und Classpath ändern sich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Projekt und Unit:** `referenzanwendung/referenzanwendung-messkomposition/` führt Komposition, Schemaprofil
      `modell` und ihre Unit-Fälle. Je Komposition hält ein Fall die Typmodule ihres Classpath im Betrieb und die Typen
      ihres Snapshots gegen die erwartete Menge.
- [ ] **E2E:** Die Fälle der Mess-Komposition laufen in `make e2e-embedded` als eigener Lauf; kein Fall geht verloren,
      und `make e2e-report` erwartet beide Läufe.
- [ ] **Messung:** Der gemeinsame Teil steht im Quellsatz `messung` der Bausteine und kennt keine Komposition; was nur
      ein Profil braucht, steht bei dessen Komposition. Steuerung und Replikat laufen je Profil mit eigenem Klassenpfad;
      ein Lauf je Profil endet mit Exit 0.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
| `referenzanwendung/referenzanwendung-messkomposition/` | neu | Build-Datei ohne IAM-Modul; `BlfModelComposition.kt`, `BlfModelMeasurement.kt` und ihre Fälle im Paket nach `SPEC-283` Nr. 7 b) |
| `Referenzschema.kt` | update | Das Profil `modell` in `main` und `standCauseProfile` zieht um; `tools/repo/gradle.sh schema` wählt das Projekt nach dem Profil |
| `settings.gradle.kts`, `referenzanwendung/build.gradle.kts`, `tools/repo/architecture-settings.gradle.kts`, Sollformen `tools/repo/architecture-<Projekt>.gradle.kts` | update | Projekt, Kanten nach `SPEC-283` Nr. 7 d), eine Sollform je Projekt; die Testkante auf die Test-Fixtures bleibt allein bei `referenzanwendung` (`SPEC-061`) |
| `.a-check.yml` | update | Quellwurzeln, Sollform; erlaubte Orte des neuen Projekts: `referenzanwendung/referenzanwendung-messkomposition/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/messkomposition/` und `referenzanwendung/referenzanwendung-messkomposition/src/durchstich/`, beide zu `ARCH-NEG-11`, `-20`, `-29` und `-30`. Grund: `BlfModelComposition.kt` nennt `PostgresPseudonymVault`, `PostgresAuditChainStore` und `PostgresAuditLog`. Liegt unter dem ersten Pfad auch anderes als Verdrahtung, etwa das Schemaprofil, wird er auf das Unterpaket der Verdrahtung verengt |
| `tools/repo/architecture/beispiele/`, `tools/repo/architecture-fixtures.sh`, `tools/repo/stempel.sh` | update | Rotes Beispiel zur neuen Sollform; beide Skripte nennen heute allein `architecture-referenzanwendung.gradle.kts` |
| `tools/repo/coverage/untergrenzen.txt` mit dem Pin zu `SPEC-539` | update | Eintrag des neuen Projekts; `referenzanwendung` bleibt bei 80. Der Quellsatz `messung` der Bausteine zählt nicht zur Abdeckung |
| `KompositionsStartTest.kt`, `BasiskompositionTest.kt` (`src/test`) | teilen | Starten beide Kompositionen in einem Prozess |
| `BlfModelCompositionTest.kt`, `BlfModelMeasurementTest.kt`, `PolicyLesesichtTest.kt`, `StandCauseUpgradePlanTest.kt`, `ObjectVersionProvenanceUpgradePlanTest.kt`, `ReferenzschemaOfflineProfileTest.kt` (`src/test`) | umziehen oder teilen | Nutzen die Mess-Komposition oder ihr Schema; der Teil zum Profil `legacy` bleibt |
| `ManifestWiringTest.kt` (`src/test`) | teilen | Je Projekt ein Fall über die eigene Ausgabe; die erwarteten Aufrufer und ihre Anzahl teilen sich auf, der Aufbau in den Bausteinen bekommt seinen Teil dort |
| `RuleActivationPostgresTest.kt` (`src/durchstich`) | teilen | Ein Fall startet beide Kompositionen |
| `ModelRecalculationPostgresTest.kt`, `TenantModelPostgresTest.kt`, `StandCauseUpgradePostgresTest.kt`, `ModelWritePermissionFixture.kt` (`src/durchstich`) | umziehen oder teilen | `StandCauseUpgradePostgresTest` nutzt `MemoryObservability` aus den Test-Fixtures; die Kante ist im neuen Projekt nicht erlaubt (`SPEC-061`), der Fall braucht dort ein eigenes Double |
| `tools/repo/gradle.sh`, `tools/repo/durchstich.sh`, `tools/repo/durchstich-abdeckung.sh`, `tools/repo/e2e-report/laeufe.tsv` | update | Zweiter Lauf von `make e2e-embedded`; `openiam.durchstich.childClasspath` je Lauf |
| `tools/repo/e2e-report-selbsttest.sh`, `tools/repo/stempel-probe.sh` | update | Suchen jeden Task und die Ergebnisse allein in `referenzanwendung/`; künftig in jedem Projekt mit E2E, mit einem Fall je fehlender Build-Datei (`SPEC-513`) |
| `referenzanwendung/referenzanwendung-bausteine/src/messung/` mit Sollform | neu | Gemeinsamer Teil: Ablauf, Prüfung, Auswertung, Gegenprobe, Aufnahme, Markendaten, Verbindungen und der neutrale Kern von `Replikat.kt` und `Steuerung.kt`, ohne Driving Adapter; `Messprofil.kt` führt allein neutrale Werte. Nur die Messungs-Quellsätze der Kompositionen hängen daran |
| `referenzanwendung/src/messung/`, Quellsatz `messhilfe` | teilen | Bei der Basiskomposition bleiben `MessIdentity.kt`, `MessLookup.kt`, `MessArchivProbe.kt`, `MarkenVorprobe.kt`, `Sperrenprobe.kt`, `laden`, Profil A, `messhilfe` und der Teil von `Replikat.kt`, der `RecalculationWorker` startet: Er ist ein Driving Adapter, den die Bausteine nicht kennen dürfen |
| `referenzanwendung/referenzanwendung-messkomposition/src/messung/` | neu | `modell-laden`, Profil B und der eigene Start von `RecalculationWorker` im Replikat |
| `tools/repo/skalierungsmessung.sh`, `tools/repo/messarchiv.sh`, `referenzanwendung/compose-messung.yaml`, `referenzanwendung/compose-messung-identity.yaml` | update | `MESSUNG_KLASSENPFAD` je Profil statt eines Verzeichnisses; auch die Hilfsdienste lesen es |
| `docs/developer/bauen-und-testen.md`, `docs/user/autorisierung-einrichten.md` | update | Nennen die Mess-Komposition |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Typen je Komposition | Basiskomposition; Mess-Komposition; je Snapshot und Typmodule des Classpath | `referenzanwendung-messung-types` im Classpath der Basis; `open-iam-identity-types` im Classpath der Mess-Komposition |
| Kanten | Kante zwischen den Kompositionen, direkt und über ein drittes Projekt; Test-Fixtures in der Mess-Komposition | Sollform fehlt; Kante als Konfiguration des Quellsatzes statt als Dateien |
| Textmuster | je Regel (`ARCH-NEG-11`, `-20`, `-29`, `-30`) ein grüner Fall in der Verdrahtung, einer in der E2E und ein roter im selben Projekt außerhalb | Zone fehlt; ganzes Projekt statt Paket erlaubt |
| Umzug der Fälle | jeder Fall vorher und nachher, je Task gezählt | ein Fall steht in keinem Lauf; ein Lauf fehlt in `laeufe.tsv`; Task steht in keiner Build-Datei |
| Kindprozess | `RuleActivationProcessTest` mit dem Classpath seines Laufs | Classpath des anderen Laufs |
| Messung | Profil A und Profil B, je Steuerung und Replikat; je Komposition ein Fall, der die neutralen Werte in `Messprofil` gegen ihre eigenen Konstanten hält | beide Profile mit einem Verzeichnis; Profil A lädt eine Klasse der Mess-Komposition; ein Wert weicht von der Konstante ab; `main` hängt am Quellsatz `messung` der Bausteine; der Quellsatz `messung` der Bausteine importiert `RecalculationWorker` |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-607](slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md) liegt in `done/`,
[slice-078](../done/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md)
liegt auf `main` (Textmuster zu `ARCH-NEG-11` und `ARCH-NEG-20`; abgeschlossen am 2026-12-23), und kein Slice in
`in-progress/` nennt in §3 eine der Dateien, die dieser Slice umzieht oder teilt, oder `Basiskomposition.kt`.

**Bindung nach außen:** [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) startet erst, wenn dieser
Slice in `done/` liegt.
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md),
[slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md),
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) und
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) (nach
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) und
[slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md))
ändern `BlfModelComposition.kt`; wer später startet, arbeitet am neuen Ort.
`Referenzschema.kt` ruft für das Modellprofil `BlfModelComposition.moduleInventory()`, um den Nachweis der
Modultabellen zu erzeugen; der Aufruf zieht mit um.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Messung geht in einen eigenen Slice vor `slice-595`. Er muss unmittelbar folgen,
  weil der Quellsatz `messung` bis dahin beide Kompositionen nennt und `SPEC-283` Nr. 7 d) verletzt.
- `in-progress` → `open` (blockiert): Ein Fall braucht beide Kompositionen in einem Prozess, um seine Zusage zu belegen;
  der Architect entscheidet.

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

- Umgezogene Fälle fallen in `make umzugsbilanz` auf; §3 führt vor dem Start die Tabelle „Fall → Ziel“ — **Ausgang:**
  bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung, ihre
Tests, die E2E und die Messung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
