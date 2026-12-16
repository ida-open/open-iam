# Slice slice-341: PostgreSQL-Archiv abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6 ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-411` Nr. 1–10 · `SPEC-267` Nr. 1–8 und Nr. 11 c) ·
`SPEC-416` und `SPEC-417` · `SPEC-537` und `SPEC-539` (Abdeckung und Untergrenzen) ·
`SPEC-542` Anm. 10 (Prüfstufen) ·
[ARC-102](../../../../spec/architecture.md#arc-102) (PostgreSQL-Adapter der Ablage).

**Verantwortlich:** Codex (Implementer, Zweig `slice-341-umsetzung`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Zusagen des PostgreSQL-Adapters zur mandantenbezogenen Ablage, zur Verbindung
mit der jeweils gebundenen Rolle und zur Prüfung der Betriebskonfiguration. Die bestehende Integration belegt
das Verhalten von PostgreSQL, Treiber und TLS-Gegenstelle.

**Ist und Ziel:** `ArchiveSchemaFixtureTest` liegt bereits in `src/test`. Die Unit-Einheiten
`test-blf-archive-postgresql-jdk21` und `test-blf-archive-postgresql-jdk25` stehen in `stempel/`.
Beim Start auf dem veröffentlichten Hauptzweig misst der Implementer Modulabdeckung, Untergrenze und
ungedeckte Zeilen der Klassen aus §3 neu. Bezugsgröße ist allein `make test`. Das Ziel des Slice sind
mindestens 80 % Modulzeilen. §3 hält den erreichbaren Anteil an Zeilen mit belegbarer Zusage fest. Fehlt für den
verbleibenden Abstand eine Zusage, nennt §7 die Stelle und ihren Träger.
Eine JDBC-Ausnahme und die Folgepflicht bei der ersten ausgenommenen Klasse sind an §3 und §4 gebunden.

**Pilot für den JDBC-Schreibträger.** Die drei vorhandenen SQL-Schreiboperationen erhalten einen eigenen Träger
hinter `ArchiveWrites`. Die Sitzung behält Verbindung, berechtigende Rolle und Transaktion. Der Pilot misst das
kompilierte Modul mit vollem Nenner. Eine Aufnahme in die Ausnahmeliste braucht den Klassenbefund und die
zugehörige Gate-Bindung nach §4.

**Zuweisung der ersten Klassenausnahme.** Slice 341 übernimmt die gemeinsame Auswertung nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 6–8. Zugelassen ist in dieser Lieferung
`JdbcArchiveWrites.kt` auf Basis des Klassenbefunds und des vollständig grünen PostgreSQL-Trägers in §7.
Der erwartete Modulwert mit diesem Eintrag ist 300 von 371 Zeilen. Das Ziel bleibt 80 %.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- SQL-Wirkung, Rechtevergabe, Treiberbindung, tatsächliche Zertifikatsprüfung und Neustartfestigkeit halten die
  realen Träger in §3. Die Unit-Fälle führen die Adapterentscheidung oberhalb dieser Grenzen aus.
- `SPEC-411` Nr. 2, Nr. 6 b), Nr. 8 und Nr. 10 gehören zu Anlass, Löschlauf, Restore und Abschaltung oberhalb
  der beiden Ports. [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) trägt die
  Wiederanwendung
  der Kernmodule vor der Freigabe, [slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md) die
  Abschaltung und
  den Wiederanschluss. [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) bindet die
  Löschung
  einer IAM-Identität mit Quellenverknüpfung und die Wiederanwendung ihrer Sperrvermerke an diesen Rahmen.
- Aufbewahrung, Signatur und Prüfung der Audit-Kette folgen `SPEC-222` und `SPEC-482`. Den Adapteranteil an Audit-
  und Tresorpersistenz trägt
  [slice-340](../in-progress/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md).
- Die Änderungen am Hauptcode beschränken sich auf die Testnähte aus §3. Änderungen öffentlicher Verträge und
  bestehende Abweichungen erhalten einen benannten Träger. Die Schemadatei und deren DDL hält der vorhandene
  Fixture- und Generatornachweis. Ein ausführbarer Fall braucht eine Zusage mit beobachtbarem Orakel.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Ablage: Die Unit-Fälle zu `PostgresArchive` und `ArchiveCursors` belegen beide Ports mit getrennten
      Mandanten, Cursor-Geltungsraum, Seitenende, Schlüsseln, Nutzlast-Digest und Löschgrenze gemäß §3. Die
      Bestandsabfrage für die Initialisierung bleibt auf den angegebenen Mandanten begrenzt.
- [x] Verbindung und TLS: Die Unit-Fälle belegen Rollenauflösung, Transaktionsausgänge und wertfreie
      Fehlerabbildung an der Naht. Fälle zur Socket-Fabrik und zum Vertrauensprofil beweisen die Auswahl
      zulässiger Parameter und die Ablehnung außerhalb der jeweiligen Prüfgrenze gemäß §3.
- [x] Konfiguration: Die Unit-Fälle belegen gültige und fehlende Eingänge, getrennte Rollenreferenzen und die
      spezifizierten Timeout-Grenzen vor dem ersten Verbindungsversuch gemäß §3.

### Abnahme und Closure

Der Pilot belegt die Zeilen- und Zweigzahl des neuen Trägers mit der gepinnten JaCoCo-Auswertung. Der native
Archivlauf belegt beide Schreibformate und das vorhandene Löschverhalten. Die DoD gilt für den Slice-Abschluss.

- [x] §3 hält Zustands- und Satztabelle mit Unit- oder Integrationsträger beziehungsweise begründeter Grenze.
      §7 enthält die Start- und Closure-Messung, das Ziel von 80 % oder den konkret vermessenen Abstand mit Träger.
- [x] Untergrenze: Die Zeilen für `blf-archive-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke aus der Messung nach dem letzten Merge von `main` angehoben
      ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7).
      Beide Archivwerte sind gleich. Beide Dateien halten die veröffentlichten Werte der anderen Module.
      Die Historie der Spezifikation trägt die Änderung.
- [x] Die Ausnahme für `JdbcArchiveWrites.kt` erfüllt §3 und §4. §7 belegt 29 Klassenzeilen, null JaCoCo-Zweige
      und den vollständigen PostgreSQL-Träger. Gate und Diagnose verwenden dieselbe Auswertung und berichten den
      Träger separat. Die Festlegungsstellen und Fixture-Fälle belegen die gültige Auflösung sowie Ablehnung einer
      Klasse mit Zweig, einer fehlenden übersetzten Klasse und eines falschen oder unzulässigen Moduls.
- [x] Erwartungen und Tags: Jeder neue oder geänderte Fall prüft die in seinem `@spec`-Tag genannte Zusage.
      `make spec-abdeckung` meldet Exit 0 ohne Formbefund. Die Matrix liegt nach dem letzten Merge von `main`
      committet vor ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5).
      Den vorhandenen Bestand haben
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) und
      [slice-449](../done/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md) abgeglichen.
- [x] Nachweis der Einzelvarianten gemäß Operatorfreigabe. §3 hält 67 tatsächlich rot beobachtete Unit-Proben
      und ordnet die 27 weiteren Varianten je einem regulär geprüften Orakel zu. Drei Dubletten verweisen auf
      den beobachteten Einzelbeleg derselben Vergleichsstelle. Die regulären Tests bestehen am Lieferstand.
- [x] Reiner Test-Slice: §7 belegt den Diff vom Start- zum Closure-Commit. Neben Testquellen, Matrix, Untergrenze,
      Stempeln und Plan- und Review-Dokumenten ändert der Slice nur die Testnähte, Sensorbindung und bedingten
      Dateien in §3.
- [x] `make gates` und `make stempel-check` sind grün. Bei ungültiger Integrations- oder Generator-Einheit laufen
      `make contract-test` und `make integration-test`; die dabei geschriebenen Stempel liegen committet vor
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] §7 hält den E2E-Pfadabgleich gegen `SPEC-542` Anm. 10 Nr. 7 fest. Der Diff in `build-logic/` löst
      `make e2e-embedded` und `make keycloak-e2e-embedded` aus. Die Closure fährt sie nacheinander auf dem
      Stand, der nach `main` geht. §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-archive-postgresql/src/test/` | neu | Unit-Fälle zu Ports, Cursor, Verbindungsoptionen, Profil und Konfiguration. `ArchiveSchemaFixtureTest` belegt schon die Schemadatei. |
| `PostgresArchive.kt`, `ArchiveConnection.kt` in `blf/adapters/driven/blf-archive-postgresql/src/main/` | update | Schmale interne Archivoperationen und Verbindung zum Treiber. Der öffentliche Konstruktor bindet die JDBC-Umsetzung. |
| Interne JDBC-Umsetzung am selben Ort | neu | Rohwerte für Zeilen und Startproben, Ausführung parametrisierter SQL-Anweisungen und Verbindungsaufruf. |
| `JdbcArchiveWrites.kt` im Archivmodul | neu | Implementiert `ArchiveWrites` mit bestehendem Append für Löschprotokoll und Vermerk sowie Purge. Führt den ausschließlich von diesen Operationen genutzten Update-Pfad aus. |
| `JdbcArchiveSessions.kt` und `ArchiveSession.kt` im Archivmodul | update | Die Sitzung verwendet für ihre Schreibaufträge denselben JDBC-Anschluss und behält Startprüfungen, Leseoperationen und Transaktionsrahmen. Der Zeitbinder bleibt gemeinsam und zählt im Nenner. |
| `ArchiveIntegrationTest.kt` im Archivmodul | update | Reale Bestandsabfrage je Mandant und getrennte Zeitreste für Löschung, Aufnahme und Vermerk. Die Integration verwendet die bestehende Einheit. |
| `ArchiveCursors.kt`, `ArchiveDatabaseConfiguration.kt`, `ArchiveJdbcSocketFactory.kt`, `ArchiveTlsProfile.kt` | bei Bedarf | Bestehende reine Entscheidungen direkt prüfen. Für Socket-Parameter oder Zertifikatsprofil höchstens eine interne Testnaht zu Plattformwerten oder -delegaten. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` (`SPEC-539`, Historie) | update | Gemessene Untergrenze an gleicher Stelle in Gate und Spezifikation. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Erzeugte Matrix und Laufbelege. |
| `harness/README.md`, `harness/sensors/test.md` und `harness/sensors/integration-test.md` | update | Sensor-Zeile und Beschreibung zur veränderten Fallbindung gemäß `AGENTS.md` §4. |
| `tools/repo/coverage/jdbc-ausnahmen.tsv` | neu | Genau ein Eintrag mit Modul, Quelldatei und dem Grund „trägt der Durchstich“. | <!-- d-check:ignore (geplanter Konfigurationspfad) -->
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/JdbcArchiveWrites.kt` | Träger | 29 Zeilen, null JaCoCo-Zweige. Der PostgreSQL-Lauf hält das Anhängen beider Eintragstypen, Purge sowie Spalten- und Zeitbindung. |
| `build-logic/src/main/java/openiam/abdeckung/Abdeckung.java`, `tools/repo/coverage-check.sh`, `tools/repo/durchstich-abdeckung.sh` | update | Gemeinsame Zählung und separate Berichtswerte je ausgenommener Klasse. Die Auswertung löst Pfad und Modul anhand der kompilierten Klasse auf. |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | update | Die Gradle-Hülle liefert je Modul das Projektverzeichnis neben den Klassenverzeichnissen für den genauen Quellpfadabgleich. |
| `tools/repo/coverage-fixtures.sh`, `tools/repo/coverage/fixtures/`, `tools/repo/stempel.sh` | update | Gestellte Klassen und Fixture-Eingänge für gültigen Eintrag, Zweig, fehlende Klasse und unzulässige Zuordnung. |
| `spec/specification.md` (`SPEC-513`, `SPEC-537`, `SPEC-539`, `SPEC-540`), Sensorbeschreibungen und Sensor-Zeilen | update | Form, Zählung, Bericht, Fehlerfälle und Stempelbindung der ersten Klassenausnahme. |

**Liefernachweis für den geänderten Build-Rahmen.** Der gemeinsame Auswerter liegt in `build-logic/` und fällt
unter `SPEC-513` Anm. 6 Nr. 3. Das löst nach `SPEC-542` Anm. 10 Nr. 7 `make e2e-embedded` und
`make keycloak-e2e-embedded` am Lieferstand aus. Sie laufen nacheinander. Der Lieferlauf prüft die neu berechneten
Integrations- und Generator-Eingänge am gemeinsamen Stand. Der native Pilot in §7 trägt die fachliche Eignung.

**Orakel des Schreibträgers.** Eine feste Uhr liefert die Aufnahmezeit des Löschprotokolls. Das Orakel liest
nach den Portaufrufen Mikrosekundenwert und getrennten Nanosekundenrest für Löschzeit, Aufnahmezeit und
Aufnahmezeit des Vermerks aus den PostgreSQL-Zeilen. Die drei Restwerte sind verschieden und ungleich null.
Die vorhandenen Port-, Rollen- und Seitenfälle tragen Idempotenz, Purge, Mandantentrennung und Rücklesen.

**Teillieferung der Konfigurationsfälle.** `ArchiveDatabaseConfigurationTest.kt` prüft `SPEC-416` und `SPEC-417`
mit der produktiven Konfigurationsklasse. Die Unit-Fälle belegen die Voreinstellungen 5 s und 30 s, je Zeitbudget
die Annahme bei 1 s und den Fehler `ARCHIVE_CONFIGURATION_INVALID` bei 1 ns unterhalb dieser Grenze.
Die Matrix zählt die Zuordnungen.

**Startabgleich.** `make coverage-check` misst den Modulwert und den Abstand zum Ziel aus `make test` auf dem
Startcommit mit allen Archivklassen im Nenner. Beide Adapter binden `blf-api`, `blf-model` und für die Integration
`blf-testing` über eigene Build-Dateien ein. Die Archiveinheit bindet ihr eigenes `src/integration/compose.yaml`
und `src/integration/fixtures/ddl/schema.sql`. Die Testnähte bleiben im Archivmodul. Beim Anspruch und vor dem
Merge gilt der Pfadabgleich aus [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).
Die Auswertung nennt ungeprüfte Zeilen je `PostgresArchive`, `ArchiveCursors`, `ArchiveConnection`,
`ArchiveDatabaseConfiguration`, `ArchiveJdbcSocketFactory`, `ArchiveTlsProfile`, `ArchiveServerTrust` und
`CertificateSignatures`. Sie hält diese Zeilen gegen die Tabelle, beziffert Zeilen mit belegbarer Zusage,
isolierte JDBC-Zeilen und fehlende Festlegung. `make durchstich-abdeckung` ist dafür ein Diagnosebericht über
mit Testumgebung erreichte Zeilen. Beide bereits vorhandenen Unit-Einheiten liegen über `openiam.library` vor.

**Gemessener Startstand.** `make coverage-check` mit den festen Stichproben `test-blf-archive-postgresql-jdk21`
und `test-blf-archive-postgresql-jdk25` auf dem veröffentlichten Hauptzweig `615c79822` lief mit Exit 0. Beide
Stichproben meldeten `PASS`. Das Archiv hält 3 von 309 Zeilen (0,9 %) und 1 von 173 Zweigen (0,5 %), bei
Untergrenze 0 % und Abstand 79,1 Prozentpunkten. Die gepinnte JaCoCo-Auswertung aus `make test` aggregiert dieselben
Messdateien je Klassenfamilie. Die Familien zählen zusammen genau die Modulmessung. Das Laufprotokoll und die
Auswertung liegen unter dem Laufnachweis `slice-341/start-abgleich`.

| Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen offen | Zweige gedeckt / gesamt | Einordnung vor Code |
|---|---:|---:|---:|---|
| `PostgresArchive` | 3 / 82 | 79 | 1 / 36 | Portargumente, Schlüssel, Zeit und Seitenbildung zur Unit-Schicht; SQL und PostgreSQL-Wirkung über den Adapterlauf. |
| `ArchiveCursors` | 0 / 14 | 14 | 0 / 10 | Kontext und sichtbarer Seitenanker zur Unit-Schicht; Zeichenkodierung ist intern. |
| `ArchiveConnection` | 0 / 78 | 78 | 0 / 34 | Rolle, Auflösung, Transaktion und Fehler zur Unit-Schicht; JDBC-Anweisung, Treiberaufruf und Datenbankwirkung zum Adapterlauf. |
| `ArchiveDatabaseConfiguration` | 0 / 21 | 21 | 0 / 36 | Pflichtangaben und Zeitbudget zur Unit-Schicht; SQL-Bezeichner und IPv6-Schreibweise nach technischer Eingabeform. |
| `ArchiveJdbcSocketFactory` | 0 / 42 | 42 | 0 / 2 | Auswahl und Übergabe des TLS-Profils zur Unit-Schicht; tatsächlicher Handshake zum Adapterlauf. |
| `ArchiveTlsProfile` | 0 / 23 | 23 | 0 / 10 | Anker und Plattformbindung bleiben im TLS-Integrationsbeleg. |
| `ArchiveServerTrust` | 0 / 25 | 25 | 0 / 25 | Lokale Blattentscheidungen zur Unit-Schicht; Pfad, Name und Rückruf über die echte Verbindung. |
| `CertificateSignatures` | 0 / 24 | 24 | 0 / 20 | Lokale Auswahl und PSS-Parameter zur Unit-Schicht; Zertifikatsprüfung über die echte Verbindung. |

Mit sämtlichen Klassen im Nenner bleiben zunächst 306 Zeilen offen. Die Startmessung weist ausgeführte Zeilen
je Klasse aus. In `PostgresArchive` und `ArchiveConnection` teilen sich die portbezogenen Entscheidungen und der
JDBC-Zugriff dieselbe Klassenfamilie. Die Aufteilung von Zeilen mit beobachtbarer Zusage, reiner JDBC-Abbildung
und internen technischen Details wird nach der Naht auf dem gemessenen Bytecode festgehalten. Der bisherige
PostgreSQL-Beleg der Bestandsabfrage deckt ihre Mandantenwirkung nicht vollständig; die Klasse bleibt im Nenner.
Die Untergrenze richtet sich nach der zuletzt gemessenen tatsächlichen Archivabdeckung.

**Testnähte im Archivmodul.**

- Der Speicher übergibt je Auftrag ein internes typisiertes Lese- oder Schreibkommando mit Mandant,
  einschränkenden Eingängen und Seitenposition. Die zwei Listen liefern ihre Rohzeilen zurück. Die Tabellenwahl,
  die fachlichen Schlüssel, Zeitrest, Digest und Seitenbildung bleiben am Adapter oberhalb der JDBC-Naht.
  Die JDBC-Implementierung übernimmt die Anweisung, Spaltenzugriffe und Ressourcen. Der Fake hält den Auftrag fest
  und liefert vorgegebene Zeilen. Filter und Reihenfolge sind Gegenstand der PostgreSQL-Fälle.
- Die Verbindungslogik oberhalb des Treibers erzeugt aus der Konfiguration und der Rolle je Aufruf die
  Verbindungsparameter einschließlich TLS-Bindung und Zeitbudgets. Eine Modulschnittstelle liefert eine Session
  mit den Startproben und Transaktionsoperationen. Erfolg, Fehlerklassifikation und Rollback-Pfad sind dort
  beobachtbar. Der Fake hält die Operationen und ihre Argumente fest. Der Standardpfad führt weiterhin
  `DriverManager` und `ArchiveJdbcSocketFactory` aus. Die Tests setzen keine JDBC-Proxys ein.
- Cursor- und Konfigurationsfälle nutzen die vorhandenen internen Operationen. Für TLS kommen bei Bedarf ein
  schmaler Eingang für unterstützte TLS-Versionen und Suites und Tests der internen Blatt- und Signaturprüfung
  hinzu. Die Socket-Fabrik bildet für Versionen und Suites die Schnittmenge. Die Gruppen und Signaturverfahren
  übergibt sie als Profillisten an JSSE. Der Unit-Fall beobachtet die Einstellung am Socket. Die echte PKIX-Kette,
  der Servername, die Rückrufprüfung und die pgJDBC-Bindung bleiben beobachtete Integrationswirkungen.

### Zustands- und Satztabelle

| Stelle und Eingangszustände | Unit-Orakel im Adapter | Integrationsträger oder Grenze |
|---|---|---|
| `SPEC-411` Nr. 1: Löschung mit/ohne Objekt, Vermerk mit/ohne Nutzlast, Erfolg oder Fehler vor bzw. beim Commit, Limit unter/auf 1 | Auftrag führt Portfelder und Mandant. `append` kehrt erst nach bestätigtem Commit erfolgreich zurück. Eine unzulässige Seitengröße erreicht die Naht nicht. | `ArchiveIntegrationTest` „verbindliche Ablagefälle …“ mit `DLA-CT-02` und `DMA-CT-03` hält echte Fehler und Datenbestand. Ein gezielt beobachteter Fehler genau beim Commit ist im Bestand nicht getrennt nachgewiesen. Portpflicht bei der Initialisierung liegt bei der Komposition. |
| `SPEC-411` Nr. 2 und Nr. 6 b): Ablage erreichbar oder ausgefallen, ausstehender Eintrag, Fortsetzung oder Mandant gelöscht | Sichtbar sind der bestätigte oder abgewiesene Portaufruf und `purge` mit dem angegebenen Mandanten. Ausstehende Einträge, Backoff, Signale, Fortschritt des Löschlaufs und Verlustfenster liegen oberhalb der Portgrenze. | `E2E-026` ist der Kataloganker für Nachholen und Abbruch beim `purge`. [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) und [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) tragen die geplanten Belege zum Nachholen für ihre jeweiligen Teilnehmer. |
| `SPEC-411` Nr. 3 und Nr. 7: eigene lesbare Datenbank, Grundschema vorhanden, jede Tabelle fehlt oder ist unlesbar, Verbindung nicht erreichbar, TLS abgelehnt | Die Startprobe wird mit der Schreibrolle ausgeführt und prüft den Katalog und beide Tabellen. Die getrennten Ausgänge sind `ARCHIVE_CONFIGURATION_INVALID`, `ARCHIVE_UNAVAILABLE` und `TRANSPORT_NOT_SECURED`. Die Transportablehnung hat Vorrang vor allgemeinem Verbindungsfehler. | `ArchiveIntegrationTest` „Initialisierung verweigert Datenhaltung …“, „Mikrosekundenrest und UTF8 Ordnung …“ (Unterbrechung im Betrieb) und die beiden TLS-Fälle. Eine fehlende Erreichbarkeit genau beim Start ist dort nicht als eigener Fall getrennt. Standort, getrennte Sicherung und Wiederherstellung verantwortet der Betreiber laut [Betreiberanleitung](../../../../docs/user/betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten). |
| `SPEC-411` Nr. 4: Initialisierung und Ausgabe der Schemadatei | Öffentlich gelesene Ressource und Fixture sind bytegleich. Die Ausführung verwendet allein die vorgesehenen Daten- und Startoperationen. | `ArchiveSchemaFixtureTest` mit roter Gegenprobe einer abweichenden Kopie. Generator der Archiveinheit hält DDL zum neutralen Schema. `ArchiveIntegrationTest` hält Anwendbarkeit und Tabellenrechte. |
| `SPEC-411` Nr. 5 und Nr. 9: gleiche und verschiedene Schlüssel, Objekt- oder Mandanteneintrag, vorhanden/fehlend beim zweiten Mandanten, `since` vor/auf/nach Zeitpunkt | Schreibauftrag enthält alle Schlüsselfelder und den richtigen Digest. Verschiedene zulässige Zeitwerte erhalten ihren Nanosekundenrest. Suchauftrag erhält Mandant und inklusive Zeitgrenze. | `DLA-CT-01`, `DMA-CT-01`, `ISO-01` und `ISO-04` beider Ports, `ISO-06` des Löschprotokolls und „Mikrosekundenrest und UTF8 Ordnung …“ belegen Abfrage, Isolation und Konfliktwirkung. Die beiden `ISO-04`-Fälle prüfen die Idempotenz des Archivs. |
| `SPEC-411` Nr. 5: erstes bzw. nachfolgendes Blatt, 0/1/Limit/Limit plus 1 Zeilen, gleiche Grenze oder geänderter Geltungsraum | Bei Überhang endet die Seite am letzten sichtbaren Eintrag. Der nächste Aufruf erhält diesen Anker exklusiv. Geltungsraum umfasst Port, Mandant und Zeitgrenze bzw. Kategorie. Ungültige Form oder Geltungsraum erreicht die Naht nicht. Die konkrete Codierung bleibt für Aufrufer undurchsichtig. | „Mikrosekundenrest und UTF8 Ordnung …“ hält Fortschritt, Neustart und UTF-8-Byteordnung. `DLA-CT-01` und `DMA-CT-01` halten lückenfreie Seiten und `CLEAR` vor `SET`. |
| `SPEC-411` Nr. 6 und Nr. 9: Append/Lesen mit Schreibrolle, Purge mit Löschrolle, leerer oder gefüllter Zielmandant, anderer Mandant bleibt | Die Ausführung nutzt je Vorgang nur die zugehörige Rolle. Der Löschauftrag richtet sich allein an die Vermerke und bindet den Mandanten. | „nur die gebundene Rolle wird aufgelöst …“ hält tatsächliche Rechte und Rollenwechsel. `DMA-CT-02` und `ISO-03` halten idempotentes bzw. leeres Purge und unveränderte fremde Zeilen. |
| `SPEC-411` Nr. 7, `SPEC-416`, `SPEC-417`: je Angabe gültig oder fehlend, Port gültig oder außerhalb des Bereichs, Rollen gleich/verschieden, Timeout bei Voreinstellung, knapp unter und auf der Untergrenze | Ungültige Konfiguration führt vor Auflösung und Verbindung zu `ARCHIVE_CONFIGURATION_INVALID`. Die Zeitbudgets werden separat gebunden. Die Tests halten zugesagte Bedeutung und Bereich, nicht undokumentierte interne Treiberumrechnungen oder eine exakte Fehlermeldung. | „nur die gebundene Rolle wird aufgelöst …“ hält Auflösung je Verbindung, Änderung der Zugangsdaten und wertfreien Fehler. Die Katalogprobe zeigt Abweisung fehlender und unlesbarer Tabellen. |
| `SPEC-411` Nr. 7 und `SPEC-267` Nr. 1 a), Nr. 2–5 und Nr. 8: gebundene Verbindung `archive`, Profilwert von Plattform unterstützt oder nicht unterstützt | Der Auftrag verlangt Zertifikats- und Namensprüfung. Für Versionen und Suites beobachtet der Unit-Fall die Schnittmenge. Bei Gruppen und Signaturverfahren beobachtet er die Übergabe der Profilparameter. Die tatsächlich angebotenen Parameter und Protokollerweiterungen sind an der TLS-Verbindung beobachtbar. | Die vorhandenen TLS-Fälle belegen das Fehlerbild bei echter Verbindung. Eine vollständige Messung der angebotenen Parameter oder Erweiterungen weisen sie nicht aus. Nr. 1 b) und andere Verbindungen aus Nr. 1 liegen außerhalb des Archivpfads. |
| `SPEC-267` Nr. 6, Nr. 7 a)–d): geeigneter/ungeeigneter Blattschlüssel, Signaturverfahren im/außer Profil, Nutzung und Gültigkeit passend oder unpassend | Das Blatt- und Signaturprofil lässt den erlaubten Wert bis zur Plattformprüfung gelangen. Unpassende Werte scheiden an ihrer Entscheidungsstelle aus. Fehler erreichen das öffentliche Portorakel ohne Zugangsdaten. | „direkt eingetragene Serverblätter unterliegen …“ und „TLS lehnt fremde Kette …“ halten die reale Prüfung der Kette, des Namens und des Rückrufstatus, inklusive unveränderter Ablagedaten. Die Fälle tragen das Standardprofil. |
| `SPEC-411` Nr. 8 und Nr. 9: vorhandenes oder fehlendes Löschprotokoll des betrachteten Mandanten bei der Initialisierung | `hasArchivedDeletions` sendet eine Bestandsabfrage für den angegebenen Mandanten mit der Schreibrolle und bildet vorhandene oder fehlende Zeile auf wahr oder falsch ab. | `PrincipalIdentityDurchstichTest` prüft die Startschranke bei archivierter Löschung über `IdentityArchiveStartup`. Der ergänzte Archivfall beobachtet die Abfrage mit und ohne Eintrag in zwei Mandanten. |
| `SPEC-411` Nr. 8 und Nr. 10 a)–f): leerer/fortgesetzter Restore, Ausfall beim Seitenlesen, gekoppelte oder ausdrücklich deaktivierte Ablage | Sichtbar sind die einzelnen Seitenaufrufe und ihr Fehlerbild. Phasen der Initialisierung, Wiederanwendung, Audit und Wiederanschalten liegen oberhalb des Adapters. | `PrincipalIdentityDurchstichTest` hält die Startgrenzen bei unverfügbarer Ablage und fehlender Wiederanwendungsbindung. `E2E-025`, `E2E-028` und `E2E-029` sind Kataloganker. Den offenen Kompositionsumfang tragen die in §1 genannten Slices. |

**Verbindungsfehler vor und nach der Initialisierung.** Für eine fehlende Archivdatenbank (`3D000`) hält
`ArchiveConnectionTest.trenntTransportfehlerUnerreichbarkeitUndKonfiguration` den Startfehler
`ARCHIVE_CONFIGURATION_INVALID`. `ArchiveConnectionTest.meldetFehlendeArchivdatenbankImBetriebAlsAusfall`
beobachtet nach erfolgreicher Initialisierung `ARCHIVE_UNAVAILABLE` beim Lesen am Archivport (`SPEC-411` Nr. 7).

**Einzelproben vor dem Review.** Auf dem committeten Stand wird je tragendem Glied eine Probe ausgeführt. Dazu
gehören die Zuordnung eines getrennten Mandanten zum Schreib-, Such-, Bestands- und Löschauftrag, ein fehlender
Schlüsselteil oder falscher Digest, ein verschobener letzter sichtbarer Eintrag am Seitenanker und jede zugesagte
Limitgrenze mit Nachbarwert. Weitere Proben betreffen vertauschte Rollen, Erfolg vor Commit, übergangene Startproben
für Katalog und Tabellen, Verbindungs- und Anweisungsbudget am unteren Grenzwert, Vorrang des Transportfehlers,
jede eigenständige Prüfung des Blattprofils, die Auswahl der TLS-Versionen und Suites sowie die Übergabe der
Profilparameter. Der Unit-Fall beobachtet den jeweiligen Auftrag oder die lokale Entscheidung. Die in der Tabelle
benannten Integrationsträger prüfen die reale Isolation, Schlüsselwirkung, Seitenordnung und TLS-Bindung.

### Konkrete Orakel und Gegenproben

Die Quellpfade liegen in `blf-archive-postgresql`. Der Abgleich vergleicht den veröffentlichten Startcommit mit
`8352de7ef` und `e3c1cc08d` gegen ihren jeweiligen gemeinsamen Vorfahren. Die drei Archivbereiche für Hauptcode,
Unit- und Integrationstests einschließlich Compose und DDL haben keine gemeinsamen Änderungen mit diesen Zweigen.
Die gemeinsame Untergrenze und die Testbindung folgen dem letzten Merge von `main` und der Messung in der Closure.

Die Archivoperationen erhalten typisierte Aufträge. Der Adapter entscheidet über Schlüssel, Digest, lesbare
Ergebnisse und Cursor. Die PostgreSQL-Bindung übersetzt dieselben Aufträge in die vorhandenen Anweisungen und
Spaltenbindungen. Eine modulintern bereitgestellte Sitzung hält Verbindungsparameter und Transaktionsrahmen oberhalb
des physischen Treiberzugriffs. Die PostgreSQL-Fälle halten dessen Wirkung. Die öffentliche Archivsignatur bleibt
über den bestehenden Konstruktor erreichbar.

| Zusage | Eingänge und Orakel | Jeweils einzelne Gegenprobe |
|---|---|---|
| `SPEC-411` Nr. 1, Nr. 5, Nr. 9, Löschauftrag | Zwei verschiedene Mandanten, Eintrag mit und ohne Objekt. Beobachtet werden Mandant, Objektschlüssel, optionales Objekt und Zeit mit Nanosekundenrest. | Mandant festsetzen, Objektschlüssel weglassen, optionales Objekt falsch abbilden, Zeitrest kürzen. |
| `SPEC-411` Nr. 1, Nr. 5, Nr. 9, Vermerkauftrag | Zwei Mandanten, verschiedene Kategorien, Schlüssel und Aktionen, Nutzlast `null` und kanonisches JSON mit Mehrbytezeichen. Beobachtet werden getrennte Schlüsselteile, Nutzlast und erwarteter SHA-256-Digest. | Jedes Schlüsselfeld einzeln festsetzen, Null-Digest anders bilden, Digest der vorhandenen Nutzlast verändern. |
| `SPEC-411` Nr. 5, Nr. 9, Löschleseauftrag | `since` auf einer Grenze mit Nanosekundenrest, erste und zweite Seite bei zwei Mandanten. Der Auftrag führt die unveränderte Zeituntergrenze, `limit + 1` und den letzten sichtbaren Schlüssel. Ausgabe gibt Mandant, Objekt und Zeit je Zeile wieder. | `since` verschieben, Mandant festsetzen, Überhang entfernen, Cursor aus der überzähligen oder ersten Zeile bilden, Schlüsselteil weglassen. |
| `SPEC-411` Nr. 5, Nr. 9, Vermerkleseauftrag | Zwei Mandanten und Kategorien, `CLEAR` und `SET` am selben `markId`; Seite und Folgeauftrag erhalten `markId`, Aktion und Digest des sichtbaren Endes. | Mandant oder Kategorie festsetzen, Cursor ohne Aktion oder Digest bilden, falsche Zeile wählen. |
| `SPEC-411` Nr. 1 und Nr. 5, Seitengrenze | Eingänge `Int.MIN_VALUE`, 0 und 1, 0/eine/genau `limit`/mehr als `limit` Zeilen. Der negative Ausgang ruft kein Lesen auf; die Seite trägt genau die sichtbaren Einträge und nur bei Überhang einen Cursor. | Limit- oder Seitengrenze um eins verschieben, Überhang im Ergebnis lassen, Cursor ohne Überhang ausgeben. |
| `SPEC-411` Nr. 5 und Nr. 9, Cursorkontext | Cursor aus derselben bzw. fremder Portart, Mandant, Zeitgrenze oder Kategorie. Fremder Kontext erreicht den Speicher nicht. Die konkrete Zeichenkodierung bleibt intern. | Je Kontextteil den Vergleich einzeln entfernen, Cursor ohne verbleibenden Schlüssel weitergeben. |
| `SPEC-411` Nr. 6 a), Nr. 8 und Nr. 9, Bestands- und Löschauftrag | Derselbe Fake hält Vermerke und Löschprotokoll für zwei Mandanten. `purge` bindet den Zielmandanten; Bestandsabfrage bindet jeweils den gefragten Mandanten und liefert wahr oder falsch aus der Antwort. | Je Bindung Mandant festsetzen oder den Antwortwert entkoppeln. |
| `SPEC-411` Nr. 1, Commit vor Erfolg | Die Fake-Sitzung trennt vorbereiteten vom bestätigten Eintrag. Erfolgreicher Commit liefert die bestätigte Wirkung; Schreib- und Commit-Fehler liefern keinen Erfolg und keinen bestätigten Eintrag. | Commit überspringen, Eintritt in den Commit vor der Operation erlauben, Fehler nach Statement oder Commit schlucken. |
| `SPEC-411` Nr. 3 und Nr. 7, Startprobe | Katalog akzeptiert oder verworfen, Lösch- oder Vermerktabelle je lesbar/unlesbar, Transport fehlerhaft vor oder nach erfolgreichem Verbindungsaufbau. Beobachtet werden beide Startproben mit Schreibrolle und der jeweilige Fehler nach der Spec. | Katalogprüfung oder je eine Tabellenprüfung umgehen, falsche Rolle wählen, Transportausgang verlieren. |
| `SPEC-411` Nr. 6 und Nr. 7, Rollen und Fehler | Lesen/Schreiben mit Writer, Purge mit Purger. Zweiter Aufruf derselben Rolle erhält geänderte Zugangsdaten. Fehlender Wert, falsche Art und leere Werte führen in der Startprobe zur Konfigurationsmeldung. SQLState und TLS-Ursache werden gegenüber allgemeinem Verbindungsfehler getrennt; die Fehlermeldung enthält keinen Secret-Wert. | Pro Vorgang jeweils Rolle vertauschen, Ergebnis der Secret-Auflösung zwischenspeichern, Zulässigkeitsglied entfernen, TLS- oder Konfigurationsvorrang ändern, Ursache samt Secret weitergeben. |
| `SPEC-411` Nr. 7, `SPEC-416`, `SPEC-417`, Konfiguration | Je Pflichtangabe gültig oder ausgelassen, Writer/Purger getrennt oder gleich. Beide Zeitbudgets je Voreinstellung, knapp unter und genau auf 1 s sowie getrennte gültige Werte. Fehlfall endet vor SecretProvider und Sitzung; gültige Budgets kommen getrennt an. | Je Pflichtprüfung einzeln weglassen, Gleichheit am Mindestwert ändern, Zeitbudgets zusammenlegen oder vertauschen. |
| `SPEC-267` Nr. 1 a), Nr. 2–5, Transportparameter | Eine kontrollierte JVM-Fabrik meldet erlaubte und veraltete Protokolle und Suites, eine erlaubte fehlt. Der Socket trägt die erlaubte Schnittmenge, Gruppen, Verfahren und Namensprüfung. Die tatsächliche TLS-Verbindung hält die Integration. | Protokoll- oder Suitefilter umgehen, je eine Profilbindung verlieren. |
| `SPEC-267` Nr. 5–7, Blatt und Signatur | Blattschlüssel passend/zu schwach/falsche Art, Gültigkeit passend/nicht gültig, Key Usage und EKU je vorhanden/fehlend, CA-Bit an/aus. Der Plattformprüfer wird nur mit einem erlaubten Blatt erreicht. Für Signaturen erlaubte ECDSA-, PKCS#1- und PSS-Form sowie falscher Algorithmus oder ungültige PSS-Parameter. | Jede Blattbedingung einzeln umgehen; je Entscheidung der Signaturwahl und PSS-Validierung unzulässigen Wert passieren lassen. |

Die Pfadwirkung von pgJDBC, Rollengrants, SQL-Wirkung, PKIX-Pfad und die PostgreSQL-Byteordnung liegen in den
vorhandenen Integrationsfällen. `SPEC-267` Nr. 11 c) ist der Betreiber-/Kompositionsnachweis für das eigene Profil
und seine Abweichung. Lokale Grenzen für ein ungültiges Cursorformat, Rundung für pgJDBC oder Freigabe nach einem
bereits fehlgeschlagenen Commit sind technische Fälle. Sie erhalten einen eigenen Ausgang in der Probentabelle.

**JDBC-Ausnahme.** Nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 und
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 ist allein eine konkret übersetzte
JDBC-Klasse ohne JaCoCo-Zweig und mit vollständigem Träger in der Archiveinheit ausnehmbar. Die Startprobe,
Fehlerabbildung, Seitenlogik und TLS-Auswahl bleiben im Nenner. Wo die Integration nur Teilwirkung zeigt,
bleibt auch die ausgelagerte JDBC-Klasse im Nenner. Das gilt für die Klasse mit der Bestandsabfrage, solange
deren Mandantenbindung keinen eigenen Beleg in der Archiveinheit hat. Die Archivarbeit beginnt mit sämtlichen
Klassen im Nenner. Zeigt die Messung einen zulässigen Ausschluss, benennt §3 die Klasse und den Träger. Ist die
Auswertung auf `main` offen, folgt der gemeinsame Schnitt erst nach der Zuweisung aus
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Bis dahin laufen die Archivproben mit vollem Nenner.
Beim Ausschluss trägt der Klasseneintrag den Quellpfad und den Integrationsträger. `make coverage-check` weist
die Klasse separat aus und nimmt ihre Zeilen und Zweige aus der Modulwertung. `make coverage-fixtures` belegt
den zulässigen Eintrag und Exit 2 jeweils bei JaCoCo-Zweig, fehlender übersetzter Klasse und Eintrag außerhalb
der zugelassenen Module. `SPEC-537`, `SPEC-539` und die berührten
Sensorbeschreibungen halten die Regel fest. §7 nennt Pfad und Integrationsträger oder den Ausgang ohne Ausschluss.

### Benannt statt gebaut

- **Standardprofil:** `ArchiveTlsProfile` erhält Vertrauensanker und bindet einen PKIX-Trust-Manager sowie die
  Blatt- und Signaturprüfung. Die Unit-Fälle beobachten die gebundenen Socket-Parameter und lokalen Ablehnungen.
  Die reale `ArchiveIntegrationTest`-Einheit belegt im Standardprofil die Namens- und Kettenprüfung und den
  verpflichtenden Rückrufstatus (`SPEC-267` Nr. 1 a), Nr. 6 und 7).
- **Konfigurierbare Werte:** `SPEC-267` Nr. 11 a) nennt RSA-Mindestlänge, PKCS#1 in Zertifikaten und Rückrufprüfung.
  Nr. 11 c) (2) wählt je Parameter zuerst die Einstellung des Namens `archive`, dann die globale Einstellung,
  dann die Voreinstellung. Nr. 11 b) und c) (4) binden Begründung und Initialisierung an denselben Geltungsbereich.
- **Fehlender Kompositionsübergang:** Der bestehende öffentliche Konstruktor von `PostgresArchive` nimmt ein bereits
  gebautes `ArchiveTlsProfile` und öffnet die Ablage für die Startprüfung. `ArchiveTlsProfile` erhält bislang
  Vertrauensanker, jedoch keine aufgelöste Einstellung dieser drei Werte. `Basiskomposition` übernimmt die fertigen
  Archive und reicht sie an `IdentityArchiveStartup` weiter. Dieser Pfad kennt die wirkende Verbindungsprüfung,
  aber keine Auswertung der Rangfolge `archive` → global → Voreinstellung vor dem Verbindungsaufbau. Der
  Standardprofil-Beleg endet an dieser bestehenden Grenze. Die Zuordnung des Übergabetriggers und des Trägers
  bleibt beim Planner und Architect. Slice 341 ändert die Komposition nicht.

### Gemessener Aufbau und Grenze des Archiv-Gegenstands

`make -j2 coverage-check solid-check` endete auf `f75597193` mit Exit 0. Die Archiv- und Referenz-Units beider JDKs
liefen neu. Die Modulzeilen liegen bei 291 von 392 (74,2 %) und die Zweige bei 150 von 177 (84,7 %).
80 % von 392 Zeilen verlangen mindestens 314 gedeckte Zeilen, also fehlen im vollen Nenner 23. Gegenüber dem
Start sind 288 weitere Zeilen bedeckt. Die Endmessung nach dem letzten Merge von `main` trägt die Sperrklinke.

| Familie mit Zeilenlücke | Offen | Beleg und Grenze |
|---|---:|---|
| `JdbcArchiveSession` | 86 | Echte Rollenrechte, Idempotenz, Purge, Zeitrest, Sortierschlüssel, Tabellen- und Katalogzugriff liegen in `ArchiveIntegrationTest`. Seine Select-Probe im Löschprotokoll ergänzt den fehlenden PostgreSQL-Träger der Bestandsabfrage je Mandant. Die Klasse hat 18 JaCoCo-Zweige aus ResultSet-Navigation, Katalog und Bindungsform und bleibt im Nenner. |
| `JdbcArchiveSessions` | 4 | Der reale Verbindungsaufruf und die Treiberbindung liegen im Archiv-Integrationslauf. Die Klasse hat keine Zweige, führt aber den Aufbau der Verbindung aus. Sie bleibt im Nenner. |
| `PostgresArchive` | 6 | Der öffentliche Produktionspfad öffnet die Ablage; die Rollen-/TLS-Fälle und Portverträge überprüfen diesen Pfad gegen PostgreSQL. Die Unit-Fälle belegen die Zusagen oberhalb dieser Naht. |
| `ArchiveServerTrust` | 4 | Client-Trust-Delegation und Abfrage akzeptierter Aussteller gehören zur Plattformhülle einer ausgehenden Archivverbindung. `SPEC-267` Nr. 7 hält die Prüfung des Servers im Archiv; die ausgehende Verbindung erhält keine eigene Client-Trust-Entscheidung. |
| `ArchiveTlsProfile` | 1 | Die Prüfung auf einen von der Plattform gelieferten `X509ExtendedTrustManager` schützt den Initialisierungsaufbau. Dem Fehlen eines solchen Providers auf der eingerichteten Plattform entspricht kein eigener Archiv-Vertragsfall. |

Die Archiv-Integration erhält einen Fall für zwei Mandanten, um `hasArchivedDeletions` mit der echten
SQL-Mandantenbindung zu halten (`SPEC-411` Nr. 9). Der Fall verwendet die vorhandenen Tabellen und die
Schreibrolle. Der E2E-Träger für die Anwendung der Archivdaten bei der Initialisierung bleibt
`PrincipalIdentityDurchstichTest` im beschriebenen Kompositionsweg. Die Betreiberbindung einer vom
Standard abweichenden `archive`-Profileinstellung (`SPEC-267` Nr. 11 c)) ist weiterhin getrennt vom Standardprofil.

### Laufbeleg auf gemeinsamem Stand

`930d006f4` enthält den veröffentlichten Hauptzweig `d6b34d7af`. Die Archiv-Produktionspfade und beide
Archiv-Testquellsätze gleichen bytegenau dem getrennten Gegenprobenstand `8170668f5`. Der neue Integrationsfall
ändert den Unit-Eingang. `make -j2 contract-test spec-abdeckung coverage-check stempel-check` endete nach 46 s
mit Exit 0. Die Archiv- und Referenz-Units beider JDKs liefen neu. 558 Vertragsfälle bestanden, die Matrix
meldete 2.120 Fälle mit Kennung, 509 Festlegungen ohne Nachweis und 0 Formbefunde. Die Messung bestätigt
291 / 392 Zeilen und 150 / 177 Zweige bei vollem Nenner. Der Stempelcheck nannte genau den Archiv-Eingang
`integration-blf-archive-postgresql-jdk21` ungültig. Der beobachtete Eingangs-Hash beginnt mit `739ac7b1`.

`make integration-test` endete am selben Quellstand nach 46 s mit Exit 0. Die Einheit `ddl-blf-archive-postgresql`
lief als gültige Stichprobe. `ArchiveIntegrationTest.prueftBestandDesLoeschprotokollsJeMandantInPostgreSQL`
lief auf PostgreSQL mit Exit 0 des Integrationslaufs. Er beobachtet beide Mandanten ohne Eintrag, dann nur den
ersten mit Eintrag und zuletzt beide mit Eintrag. Der nachgerechnete Eingang entspricht dem neu erzeugten
PASS-Stempel `739ac7b1…`. Alle Integrations- und Generator-Einheiten sind gültig. Der Pfadabgleich enthält keinen
E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Wellen-Closure hält den kompositionsweiten Nachweis.

**PostgreSQL-Gegenprobe zur Bestandsabfrage.** Auf dem separaten Arbeitsbaum `8170668f5` stimmen die Archivquellen
zum Integrationsstand `930d006f4`, Hauptzweigvorgänger `d6b34d7af`, und die positiven Integrationseingänge
`739ac7b1…` bytegenau überein. `make contract-test` endete auch mit der isoliert entfernten Mandantenbedingung
mit 558 bestandenen Verträgen. `make integration-test-blf-archive-postgresql` lief für den abweichenden Eingang
`01f7e1b3…` mit Exit 2. In der XML der sieben Fälle scheiterte genau der Bestandsfall: Für den zweiten Mandanten
beobachtete er `true` anstelle des erwarteten `false`, solange nur der erste einen Eintrag hatte. Die Rückkehr
zum sauberen Probe-Stand ergibt wieder den unveränderten positiven Hash `739ac7b1…`.

### Beobachtete Unit-Gegenproben

Die Positivkontrollen auf dem getrennten, sauberen Archivstand `8170668f5` enthalten beide JDK-Läufe aus dem
jeweils grünen Vertrags- beziehungsweise Unit-Lauf. Die folgenden Einzelproben endeten jeweils mit Make-Exit 2.
Die genannte Methode ist auf JDK 21 und 25 in je einer frisch erzeugten XML rot. Nach jedem Lauf ist die unveränderte
Probe-Basis wiederhergestellt.

| Stelle | Einzeländerung | Rot beobachteter Fall |
|---|---|---|
| `PostgresArchive.append(DeletionEntry)` | Objektschlüssel auf leeren Schlüssel gesetzt | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `PostgresArchive.append(DeletionEntry)` | Mandant des Auftrags auf den ersten festgesetzt | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `PostgresArchive.append(DeletionEntry)` | Objekt des Auftrags entfernt | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `PostgresArchive.append(DeletionEntry)` | Löschzeit um eine Nanosekunde verschoben | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `PostgresArchive.append(MarkEntry)` | Mandant des Auftrags auf den ersten festgesetzt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.append(MarkEntry)` | Kategorie des Auftrags auf die erste festgesetzt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.append(MarkEntry)` | Vermerkskennung des Auftrags auf die erste festgesetzt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.append(MarkEntry)` | Vermerkaktion des Auftrags auf `SET` festgesetzt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.append(MarkEntry)` | Nutzlast des Auftrags entfernt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.append(MarkEntry)` | Vorhandene Nutzlast durch leere Bytefolge zur Digestbildung ersetzt | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.digest` | Bei fehlender Nutzlast eine nichtleere Bytefolge verwendet | `PostgresArchiveTest.bindetVermerkschluesselUndDigest` |
| `PostgresArchive.list(since)` | Mandant der Löschabfrage auf den ersten festgesetzt | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(since)` | Zeituntergrenze der Löschabfrage um eine Nanosekunde verschoben | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(since)` | Abfrage ohne Überhangzeile gebunden | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(since)` | Gelesene Objektkennung bei der Rückgabe entfernt | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(since)` | Objektschlüssel der folgenden Abfrage auf leeren Schlüssel gesetzt | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(since)` | Zeit des Fortsetzungsschlüssels um eine Nanosekunde verschoben | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `PostgresArchive.list(category)` | Mandant der Vermerkabfrage auf den ersten festgesetzt | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(category)` | Kategorie der Vermerkabfrage auf die erste festgesetzt | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(category)` | Abfrage ohne Überhangzeile gebunden | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(category)` | Vermerkskennung des Fortsetzungsschlüssels auf leeren Schlüssel gesetzt | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(category)` | Aktion des Fortsetzungsschlüssels auf `CLEAR` festgesetzt | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(category)` | Digest des Fortsetzungsschlüssels auf leeren Wert gesetzt | `PostgresArchiveTest.setztVermerkseiteMitAktionUndDigestFort` |
| `PostgresArchive.list(since)` | Seitengrenze null für Löschprotokoll zugelassen | `PostgresArchiveTest.prueftBeideSeitengrenzenVorDemLesen` |
| `PostgresArchive.list(since)` | Zulässige Seitengrenze eins für Löschprotokoll abgewiesen | `PostgresArchiveTest.prueftBeideSeitengrenzenVorDemLesen` |
| `PostgresArchive.list(category)` | Seitengrenze null für Vermerkprotokoll zugelassen | `PostgresArchiveTest.prueftBeideSeitengrenzenVorDemLesen` |
| `PostgresArchive.list(category)` | Zulässige Seitengrenze eins für Vermerkprotokoll abgewiesen | `PostgresArchiveTest.prueftBeideSeitengrenzenVorDemLesen` |
| `ArchiveCursors.page` | Folgecursor schon bei exakt gefüllter Seite erzeugt | `PostgresArchiveTest.prueftBeideSeitengrenzenVorDemLesen` |
| `ArchiveCursors.page` | Überhang einer Zeile als letzte Seite ohne Folgecursor behandelt | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `ArchiveCursors.page` | Erste sichtbare Zeile als Fortsetzungsschlüssel verwendet | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `ArchiveCursors.page` | Überhangzeile in der sichtbaren Antwort ausgegeben | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `ArchiveCursors.key` | Portart beim Abgleich des Cursorkontexts ausgelassen | `PostgresArchiveTest.verwirftFehlformUndPortwechselAuchBeiGleicherSchluessellaenge` |
| `ArchiveCursors.key` | Mandant beim Abgleich des Cursorkontexts ausgelassen | `PostgresArchiveTest.weistCursorAusFremdemGeltungsraumVorDemLesenAb` |
| `ArchiveCursors.key` | Filter beim Abgleich des Cursorkontexts ausgelassen | `PostgresArchiveTest.weistCursorAusFremdemGeltungsraumVorDemLesenAb` |
| `ArchiveCursors.key` | Cursor mit zu wenigen Schlüsselfeldern zugelassen | `PostgresArchiveTest.verwirftFehlformUndPortwechselAuchBeiGleicherSchluessellaenge` |
| `PostgresArchive.hasArchivedDeletions` | Mandant der Bestandsabfrage auf den ersten festgesetzt | `PostgresArchiveTest.trenntBestandsabfrageUndPurgeNachMandant` |
| `PostgresArchive.purge` | Mandant des Löschauftrags auf den ersten festgesetzt | `PostgresArchiveTest.trenntBestandsabfrageUndPurgeNachMandant` |
| `ArchiveTimestamp.instant` | Nanosekundenrest beim Lesen verloren | `PostgresArchiveTest.setztLoeschseiteAmLetztenSichtbarenEintragFort` |
| `ArchiveTimestamp.from` | Nanosekundenrest beim Schreiben auf null gesetzt | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `ArchiveTimestamp.from` | Ungekürzte Zeit als Mikrosekundenstempel übergeben | `PostgresArchiveTest.bindetObjektUndMandantImLoeschauftrag` |
| `ArchiveConnection.transaction` | Erfolg ohne vorherigen Commit zugelassen | `ArchiveConnectionTest.bestaetigtBeideEintraegeErstBeimCommit` |
| `ArchiveConnection.transaction` | Rollback-Aufruf bei Schreib- oder Commitfehler ausgelassen (technisch) | `ArchiveConnectionTest.uebergibtDerSitzungDenRollbackNachSchreibUndCommitfehler` |
| `ArchiveConnection.writer` | Löschrolle für den Schreibpfad gewählt | `ArchiveConnectionTest.loestJedeVerbindungNurFuerIhreRolleAuf` |
| `ArchiveConnection.purge` | Schreibrolle für die Löschung der Vermerke gewählt | `ArchiveConnectionTest.loestJedeVerbindungNurFuerIhreRolleAuf` |
| `ArchiveConnection.checkDatabase` | Löschrolle bei der Startprüfung verwendet | `ArchiveConnectionTest.prueftDatenbankUndBeideTabellenBeimStart` |
| `ArchiveConnection.checkDatabase` | Unpassenden Datenbankkatalog akzeptiert | `ArchiveConnectionTest.prueftDatenbankUndBeideTabellenBeimStart` |
| `ArchiveConnection.checkDatabase` | Startprüfung der Löschprotokolltabelle ausgelassen | `ArchiveConnectionTest.prueftDatenbankUndBeideTabellenBeimStart` |
| `ArchiveConnection.checkDatabase` | Startprüfung der Vermerktabelle ausgelassen | `ArchiveConnectionTest.prueftDatenbankUndBeideTabellenBeimStart` |
| `ArchiveConnection.classify`, Teilglied `startup` | Die fehlende Datenbank (`3D000`) wird auch im Betrieb als Startfehler klassifiziert. | `ArchiveConnectionTest.meldetFehlendeArchivdatenbankImBetriebAlsAusfall` |
| `ArchiveConnection.resolve` | Clientkennung aus Leerraum bei nichtleerem Secret zugelassen | `ArchiveConnectionTest.weistFehlendeUnpassendeUndLeereZugangsdatenAb` |
| `ArchiveConnection.login` | Anweisungsbudget für den Verbindungsaufbau verwendet | `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` |
| `ArchiveConnection.login` | Verbindungsbudget für Anweisungen verwendet | `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` |
| `ArchiveDatabaseConfiguration` | Port null zugelassen | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` |
| `ArchiveDatabaseConfiguration` | Port 65536 zugelassen | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` |
| `ArchiveDatabaseConfiguration.check` | Zeitbudget von genau einer Sekunde abgewiesen | `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` |
| `ArchiveLogin.jdbcProperties` | Anweisungsbudget als Startbudget an pgJDBC gebunden | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber` |
| `ArchiveLogin.jdbcProperties` | Startbudget als Anweisungsbudget an pgJDBC gebunden | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber` |
| `ArchiveDatabaseConfiguration` | Voreinstellung des Verbindungsbudgets von 5 auf zulässige 4 s verkürzt | `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` |
| `ArchiveDatabaseConfiguration` | Voreinstellung des Anweisungsbudgets von 30 auf zulässige 29 s verkürzt | `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` |
| `ArchiveJdbcSocketFactory.secured` | Nur `secp256r1` als benannte Gruppe gebunden | `ArchiveSocketProfileTest.bindetNurErlaubteProtokolleUndSuitesMitVollstaendigemProfil` |
| `ArchiveJdbcSocketFactory.secured` | Signaturverfahren auf `rsa_pss_rsae_sha256` verengt | `ArchiveSocketProfileTest.bindetNurErlaubteProtokolleUndSuitesMitVollstaendigemProfil` |
| `ArchiveServerTrust.checkLeaf` | RSA-Schlüssel genau an der Mindestlänge abgewiesen | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` |
| `ArchiveServerTrust.checkLeaf` | EC-Gruppenordnung genau an der Mindestlänge abgewiesen | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` |
| `ArchiveServerTrust.checkLeaf` | Endzertifikat mit `serverAuth` abgewiesen | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` |
| `ArchiveServerTrust.checkLeaf` | Endzertifikat mit `anyExtendedKeyUsage` abgewiesen | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` |
| `CertificateSignatures.check` | Erlaubte ECDSA-Zertifikatssignatur abgewiesen | `ArchiveTrustProfileTest.trenntErlaubteZertifikatssignaturenVonAnderenVerfahren` |
| `CertificateSignatures.check` | Erlaubte PKCS#1-Zertifikatssignatur abgewiesen | `ArchiveTrustProfileTest.trenntErlaubteZertifikatssignaturenVonAnderenVerfahren` |

Die acht restriktiven Proben zum Socketprofil, zu Schlüsselgrenzen, Zertifikatsverwendungen und
Signaturfamilien verwenden zulässige, synthetische Eingaben. Sie belegen die zugesagte Annahme
an der jeweils geänderten Stelle. Die gesonderten Abweisungsorakel aus §3 bleiben erforderlich.

Der Einzelbeleg für `3D000` ersetzt Arbeitslistenvariante 54 am selben Teilglied `startup`.
Der Betriebspfad liefert in der Probe einen Konfigurationsfehler. Der vorhandene Startfall bleibt grün.

### Einzelproben an inklusiven Untergrenzen

Eine rot beobachtete Gleichheitsprobe trägt den Vergleich an der Grenze. Die vorhandenen
Positivfälle prüfen weiterhin Werte genau auf und knapp unter der jeweiligen Grenze.

| Vergleichsstelle | Beobachtetes Einzelorakel für die Gegenprobe | Zweite vorbereitete Variante derselben Stelle |
|---|---|---|
| `ArchiveDatabaseConfiguration.check`, Mindestbudget | Variante 66 weist genau eine Sekunde ab. `ArchiveConnectionTest.bindetBeideZeitbudgetsMitInklusiverUntergrenze` war auf beiden JDKs rot. | Variante 65 verschiebt dieselbe Grenze um eine Nanosekunde. |
| `ArchiveServerTrust.checkLeaf`, RSA-Mindestlänge | Variante 73 weist das Endzertifikat genau an der RSA-Mindestlänge ab. `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` war auf beiden JDKs rot. | Variante 74 verschiebt denselben Vergleich um ein Bit. |
| `ArchiveServerTrust.checkLeaf`, Mindestlänge der EC-Gruppenordnung | Variante 75 weist das Endzertifikat genau an der EC-Mindestlänge ab. Derselbe Blattprofil-Fall war auf beiden JDKs rot. | Variante 76 verschiebt denselben Vergleich um ein Bit. |

Die Varianten 65, 74 und 76 entfallen als zweite Mutation derselben Vergleichsstelle.
Die getrennten Vergleiche sowie die Abnahme für Verbindungs- und Anweisungsbudget bleiben Teil des Slice.

### Nachweise nach der Operatorentscheidung

Der Operator hat am 16.12.2026 für Slice 341 die vorhandenen Gegenproben und die passenden regulären Tests
anerkannt. Die Tabelle „Beobachtete Unit-Gegenproben“ enthält 67 tatsächlich rot beobachtete Unit-Proben.
Davon entsprechen 64 den Nummern 1–49, 55, 56, 58, 59, 66, 69, 70, 73, 75, 78, 79, 85, 86, 90 und 91
in der Arbeitsliste. Variante 54 trägt der beobachtete Ersatzbeleg zu `3D000`. Zwei weitere beobachtete
Einzelproben halten die Zeitbudget-Voreinstellungen. Die beobachtete native Bestandsprobe steht separat in §3.
Die Dubletten der Arbeitsliste sind 65 → 66, 74 → 73 und 76 → 75, je an derselben Vergleichsstelle.

Die folgenden 27 Varianten tragen reguläre Orakel. Der Nachweisstand hierfür ist der grüne reguläre Lauf
in §7. Der Rotstatus der Einzelproben steht in der obigen Tabelle.

| Nr. | Regulärer Fall | Orakel |
|---|---|---|
| 50 | `ArchiveConnectionTest.weistFehlendeUnpassendeUndLeereZugangsdatenAb` | Leerer Wert der Zugangsdaten führt bereits beim Start zum Konfigurationsfehler. |
| 51 | `ArchiveConnectionTest.trenntTransportfehlerUnerreichbarkeitUndKonfiguration` | Der TLS-Abweisungszustand wird als `TRANSPORT_NOT_SECURED` gemeldet. |
| 52 | `ArchiveConnectionTest.trenntTransportfehlerUnerreichbarkeitUndKonfiguration` | Eine TLS-Fehlerursache hält dieselbe Fehlerklasse. |
| 53 | `ArchiveConnectionTest.trenntTransportfehlerUnerreichbarkeitUndKonfiguration` | Eine Zertifikatsfehlerursache hält dieselbe Fehlerklasse. |
| 57 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Leere Serverangabe scheitert vor Secret-Auflösung und Sitzungsöffnung. |
| 60 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Leerer Datenbankname scheitert vor der Verbindungsöffnung. |
| 61 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Leerer Schemaname scheitert vor der Verbindungsöffnung. |
| 62 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Gleiche Rollenreferenzen führen zum Konfigurationsfehler. |
| 63 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Fehlender Scope in jeweils einer Rollenreferenz wird abgewiesen. |
| 64 | `ArchiveConnectionTest.weistFehlendeKonfigurationUndGleicheRollenAb` | Fehlender Name in jeweils einer Rollenreferenz wird abgewiesen. |
| 67 | `ArchiveSocketProfileTest.bindetNurVonDerPlattformAngeboteneProtokolle` | Der Socket erhält nur die Schnittmenge der erlaubten und angebotenen Protokolle. |
| 68 | `ArchiveSocketProfileTest.bindetNurErlaubteProtokolleUndSuitesMitVollstaendigemProfil` | Standard-, angebotene und gesetzte Suites des Socket-Profils stimmen mit der erlaubten Auswahl überein. |
| 71 | `ArchiveSocketProfileTest.bindetNurErlaubteProtokolleUndSuitesMitVollstaendigemProfil`, `ArchiveIntegrationTest` „TLS lehnt fremde Kette falschen Namen und Sperrstatus mit unveränderten Daten ab“ | Der Unit-Fall beobachtet die Servernamensprüfung am Socket. Die native Verbindung beobachtet die Namensabweisung. |
| 72 | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` | Ein abgelaufenes Blatt erreicht den Plattformprüfer nicht. |
| 77 | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` | Ein Blatt mit ungeeigneter Schlüsselart wird abgewiesen. |
| 80 | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` | Fehlende oder ungeeignete erweiterte Zertifikatsnutzung wird abgewiesen. |
| 81 | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` | Fehlende oder ungeeignete Schlüsselnutzung wird abgewiesen. |
| 82 | `ArchiveTrustProfileTest.laesstNurGeeigneteEndzertifikateZurPlattformWeiter` | Die Blattprüfung weist ein Blatt mit CA-Kennzeichnung ab. |
| 83 | `ArchiveTrustProfileTest.prueftDasEndzertifikatAuchAnSocketUndEngine` | Der Socket-Aufruf reicht ein geeignetes Blatt an die Plattform weiter und weist den ungeeigneten Eingang ab. |
| 84 | `ArchiveTrustProfileTest.prueftDasEndzertifikatAuchAnSocketUndEngine` | Der Engine-Aufruf hält dieselbe Blattprüfung vor der Plattformdelegation. |
| 87 | `ArchiveTrustProfileTest.trenntErlaubteZertifikatssignaturenVonAnderenVerfahren` | Die Signaturprüfung weist ein Verfahren außerhalb des Profils ab. |
| 88 | `ArchiveTrustProfileTest.trenntErlaubteZertifikatssignaturenVonAnderenVerfahren` | Die Signaturprüfung weist einen ungeeigneten PSS-Digest ab. |
| 89 | `ArchiveTrustProfileTest.trenntErlaubteZertifikatssignaturenVonAnderenVerfahren` | Ein zum PSS-Digest unpassender MGF-Digest wird abgewiesen. |
| 92 | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber` | Der JDBC-Verbindungsauftrag trägt den Verifikationsmodus `verify-full`. |
| 93 | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber`, `ArchiveSocketProfileTest.verwendetDieTLSFabrikNurInnerhalbIhrerTreiberbindung` | Der JDBC-Auftrag enthält Archiv-Socket-Fabrik und Bindungswert. Die Unit der Fabrik prüft ihre Bindung. |
| 94 | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber`, `ArchiveIntegrationTest` „nur die gebundene Rolle wird aufgelöst und direkte PostgreSQL-Zugriffe halten ihre Rechte“ | Der Auftrag enthält die aufgelöste Clientkennung. Die native Verbindung hält die Wirkung der Rolle. |
| 95 | `ArchiveConnectionTest.uebergibtZeitbudgetsUndTLSBindungAnDenTreiber`, `ArchiveIntegrationTest` „nur die gebundene Rolle wird aufgelöst und direkte PostgreSQL-Zugriffe halten ihre Rechte“ | Der Auftrag bindet den aufgelösten Zugangswert. Die native Verbindung beobachtet die Neuauflösung je Aufruf. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`. [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) steht auf `Accepted`.
Beim Anspruch nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) liegen die geplanten Schreibpfade
in Archivquellen und -fixtures außerhalb der Schreibbereiche der laufenden Slices. Weder
[slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) noch
[slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md) halten die betroffene Komposition `in-progress/`.
Vor der ersten Änderung am Code hält §3 die Startmessung mit sämtlichen Archivklassen und die Integrationsträger fest.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`, wenn das vermessene Ziel eine neue Portbindung, Erweiterung eines echten
  Integrationsträgers oder eine Aufteilung der Testnähte im Umfang eines eigenen Slice braucht. §7 nennt die
  betroffenen Zeilen mit der Vertragsstelle und den Grund für den Neuschnitt.
- `in-progress` → `open`, wenn einer der in der Startbedingung genannten Slices dieselbe Bindung ändert
  oder eine für diesen Schnitt notwendige Entscheidung über eine beobachtete Abweichung aussteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt und `make gates` ist auf `main` grün. `make coverage-check` meldet nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) mindestens 80 % Archivzeilen mit der geprüften
Klassenausnahme. §7 belegt Messwert, Klassenwerte, reguläre Integrationen, beide E2E-Läufe, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Startmessung zeigt einen Abstand zum Ziel, dessen Zeilen nur technische Detailformen ohne Spezifikationssatz
  oder ausgelagerten Zugriff betreffen. §7 nennt die gemessene Grenze und ihren Träger.
- Die Komposition erhält fertige Archivobjekte. `ArchiveTlsProfile` nimmt Vertrauensanker entgegen und prüft
  RSA-Mindestlänge, PKCS#1 und Rückruf nach dem Standardprofil. Ein Beleg für die wirksame Verbindungseinstellung
  im Geltungsbereich `archive` nach `SPEC-267` Nr. 11 c) braucht die Betreiberbindung. §7 hält den offenen Anteil
  mit Träger fest. Die Standardprofil-Fälle belegen die jeweils beobachtete Entscheidung.
- Eine geplante JDBC-Ausnahme braucht eine übersetzte Klasse mit vollständigem PostgreSQL-Beleg. §7 verankert
  deren Nachweis oder den Ausgang ohne Klassenausnahme.
- Der Testzuwachs ändert die Eingänge der vorhandenen Einheiten. Die Closure hält gültige Stempel und führt die
  Sensor-Zeile sowie Beschreibung der geänderten Testbindung nach.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Messung auf veröffentlichter Hauptbasis.** Der reguläre `make -j2 contract-test spec-abdeckung coverage-check
stempel-check` endete auf `000604c10` nach 72 s mit Exit 0. Der Merge enthält den veröffentlichten Stand
`462da8ac2`. Die Archiv-Produktionspfade und beide Testquellsätze sind bytegleich zum getrennten Probe-Stand
`8170668f5`. Die gültigen Archiv-Unit-Stempel beider JDKs wurden übernommen. Die rotierende Stichprobe fuhr die
JDK-21-Einheiten von Policy und Keycloak mit PASS. Der Vertragsbericht umfasst 558 bestandene Fälle (406 BLF,
152 IAM). Die Stellenprüfung meldete 2.120 Fälle mit Kennung, 509 Festlegungen ohne Nachweis und 0 Befunde.
Die neu erzeugte Matrix ist bytegleich zur versionierten Matrix.

Die Archivabdeckung im vollen Nenner beträgt 291 von 392 Zeilen (74,2 %) und 150 von 177 Zweigen (84,7 %).
Die Sperrklinke ergibt 70 % nach `SPEC-539`. Zum Ziel von 80 % fehlen 23 gedeckte Zeilen bei erforderlichen
314 von 392. Die in §3 gemessenen offenen Zeilen liegen im nativen PostgreSQL-, Treiber- und öffentlichen
Verbindungspfad sowie in der Plattformhülle des Trust-Managers. Die Zuordnung zu den realen Integrationsträgern
und technischen Grenzen steht in §3. Die noch fehlende Kompositionsbindung für das konfigurierbare `archive`-Profil
nach `SPEC-267` Nr. 11 c) ist ein eigener Vertragsrest.

`make stempel-check` meldete gültige Stempel. Die erneute Hashberechnung bestätigte alle fünf Einheiten:
`ddl-blf-archive-postgresql` (`0178b5ab…`), `ddl-blf-persistence-postgresql` (`660fe3ca…`),
`integration-blf-archive-postgresql-jdk21` (`739ac7b1…`),
`integration-blf-persistence-postgresql-jdk21` (`cfd8ed93…`) und
`integration-open-iam-connector-keycloak-jdk21` (`f49d81e1…`). Der Archiv-Diff hat keinen E2E-Auslöser
nach `SPEC-542` Anm. 10 Nr. 7.

**Vollgate mit angehobener Untergrenze.** `make gates` endete auf `26dad5f12` nach 484 s mit Exit 0.
`make coverage-check` bestätigte 291 von 392 Archivzeilen (74,2 %) und 150 von 177 Zweigen bei einer
Untergrenze von 70 %. Alle 22 Module bestanden ihre Abdeckungsprüfung. `make contract-test` meldete
558 bestandene Fälle, `make solid-check` null FAIL und `make stempel-check` gültige Stempel.
Der Vollgate-Stand enthält den veröffentlichten Hauptzweigvorgänger `462da8ac2`.

**Zuordnung der 101 offenen Unit-Zeilen.** Die native Archiveinheit hält die vertraglich beobachtbaren
PostgreSQL-Wirkungen von `JdbcArchiveSession` (86 Zeilen), den physischen Treiberaufruf in
`JdbcArchiveSessions` (4) und den öffentlichen Startpfad von `PostgresArchive` (6).
`ArchiveIntegrationTest` beobachtet Rollenrechte, Idempotenz, Purge, Zeitrest und Sortierschlüssel,
Katalogzugriff, Starttabellen, die getrennte Bestandsantwort und die reale TLS-Verbindung.
`JdbcArchiveSession` enthält auch 18 JaCoCo-Zweige und bleibt im Nenner. Die JSSE-Clientdelegation und
Ausstellerabfrage in `ArchiveServerTrust` (4) sowie die technische Absicherung des fehlenden
PKIX-Providers in `ArchiveTlsProfile` (1) haben kein eigenständiges Archiv-Unit-Orakel.
Der Zielabstand beträgt bei diesem Nenner 23 zusätzlich zu deckende Zeilen.

**Archiv-TLS in der Komposition.** Der gesonderte Vertragsrest ist die Produktbindung der Einstellungen
für den Verbindungsnamen `archive` nach `SPEC-267` Nr. 11 b)–d), f). Vorgesehener Träger ist
`wave-007-kompositionen` in der [Roadmap](../in-progress/roadmap.md#nächste-wellen). Der Trigger ist ihre Eröffnung,
sobald Welle 005, 006 und 012 in `done/` liegen. Die beiden nativen Fälle belegen die Festlegungen
zum Standardprofil nach `SPEC-267` Nr. 6 und 7. Die Welle bindet und belegt die aufgelöste
Betreiberkonfiguration am Kompositionspfad für `archive` nach Nr. 11.

**Fehlende Archivdatenbank im Betrieb.** `make test` endete nach 100 s mit Exit 0. Die frischen JUnit-Berichte
für JDK 21 und JDK 25 enthalten den ergänzten Betriebsfall und melden je 13 bestandene Fälle der Testklasse.
Der Lauf enthält die auf `main` veröffentlichte Basis `462da8ac2` und die Ergänzung in `ArchiveConnectionTest`.

**Ersatzbeleg für Arbeitslistenvariante 54.** `make test` lief im getrennten Prüfworktree auf `146d5accd`,
mit dem Hauptzweigvorgänger `462da8ac2`, und endete nach 50 s mit Exit 2. Der Betriebsfall erhielt
`ARCHIVE_CONFIGURATION_INVALID` statt `ARCHIVE_UNAVAILABLE` auf beiden JDKs. Der Startfall bestand auf beiden JDKs.
Der Laufordner `startgrenze-3d000-rot` enthält Patch, frische JUnit-Berichte, Prüfsummen und den Nachweis
des wiederhergestellten Prüfstands.

**Parallele Gegenprobe auf getrennten Arbeitsbäumen.** Archivvariante 15 auf `8170668f5` lief im
Scope `openiam-slice-341-pilot-015.scope` mit 4 GiB und 300 % CPU parallel zur getrennten
Persistenz-Gegenprobe in `openiam-slice-348-pilot-002.scope` mit 5 GiB und 300 % CPU. Der Hostcheck
am 15. Dezember 2026 um 09:33:41 MEZ beobachtete beide `make test`-Prozesse in den jeweiligen
Arbeitsbäumen. Beide Gradle-Cache-Pfade waren physisch verschieden. Der Archiv-Make endete nach
41 s mit Exit 2. Die frischen JUnit-Ausgaben auf JDK 21 und 25 meldeten im erwarteten Fall die
fehlende Objektkennung. Der gemessene Speicherbedarf erreichte 1.274.904.576 Bytes, die Zähler
für Speicherlimit und OOM blieben null. Der Archiv-Probenbaum war nach dem Lauf wieder sauber.

**Prüfstand nach Übernahme von `a6048071d`.** Der Merge `028a92bd2` übernimmt die auf `main` veröffentlichte
Basis. Die Archiv-Produktions-, Unit- und Integrationsquellen stimmen bytegleich mit dem vorherigen
Slice-Zweig überein. `repo.mk`, `tools/repo/gradle.sh` und `tools/repo/stempel.sh` ändern den Hash-Rahmen.

`make -j4 contract-test spec-abdeckung coverage-check stempel-check` endete nach 60 s mit Exit 0.
Der Vertragsbericht meldete 558 bestandene Fälle, die Matrix 2.121 getaggte Fälle und 0 Formbefunde.
Sie führt den neuen Betriebsfall zu `SPEC-411` Nr. 7 als Unit mit PASS. Die Archivabdeckung beträgt
291 von 392 Zeilen (74,2 %) bei einer Untergrenze von 70 %. `stempel-check` meldete allein für die
Archiv-Integration einen ungültigen Stempel.

`make integration-test` endete nach 71 s mit Exit 0 und fünf bestandenen Einheiten. Die Archiv-Integration
lief nativ mit neuem Hash `3dd82931…`. Der DDL-Generator der Persistenz bestand die reguläre Stichprobe.
Der Pfadvergleich gegen `a6048071d` enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Öffentlicher Archivstart bei fehlendem Schreibrollen-Secret.** Der Unit-Fall beobachtet bei gültiger
Konfiguration und Standard-TLS-Profil ausschließlich die Auflösung der Schreibrolle. Er hält nach `SPEC-411` Nr. 7
`ARCHIVE_CONFIGURATION_INVALID` ohne Secret-Wert oder Fehlerursache. Die Prüfung endet vor dem JDBC-Aufruf.
`make -j2 coverage-check spec-abdeckung` bestätigte den Fall auf JDK 21 und 25. Die Unit-Abdeckung stieg von
291 auf 297 von 392 Zeilen (75,7 %), bei weiterhin 150 von 177 Zweigen. Die Sperrklinke nach `SPEC-539`
ergibt eine Untergrenze von 75 %. Zum Ziel von 80 % fehlen 17 Zeilen. Die übrigen PostgreSQL-Wirkungen
belegt die native Archiveinheit. Der bestehende
Unit-Zugang liegt oberhalb von SQL und Ergebnisnavigation. Die Matrix meldete 2.165 Fälle mit Kennung und
0 Formbefunde.

**Pilotmessung des Schreibträgers auf Basis von `fd4f68976`.** `make coverage-check` maß mit allen Klassen
300 von 400 Zeilen (75,0 %) und 150 von 177 Zweigen. Die Archiv-Units auf JDK 21 und 25 bestanden, der
Vertragsbericht meldete 558 bestandene Fälle. Dieselbe gepinnte JaCoCo-Auswertung hielt für die isolierte
kompilierte Klasse `JdbcArchiveWrites` 0 von 29 Unit-Zeilen und 0 Zweige fest. Die Gate-Konfiguration zählt
weiterhin den vollen Nenner. Der von Lesen und Schreiben verwendete Zeitbinder zählt in `JdbcArchiveSessions.kt`.

`make integration-test-blf-archive-postgresql` belegte die Anweisungen gegen PostgreSQL und das unveränderte
DDL. Alle acht nativen Fälle bestanden. Das neue Zeilenorakel las zur festen Aufnahmeuhr die getrennten
Zeitwerte und Zeitreste für Löschung, Aufnahme und Vermerk. Die übrigen Fälle hielten unter anderem
Rollenrechte, Mandantentrennung, wiederholtes Anhängen und Purge.

**Prüfung der Klassenregel.** `make coverage-check` zählt mit der JDBC-Ausnahme 300 von 371 Archivzeilen
und 150 von 177 Zweigen. Die Ausgabe nennt 80,8 % und den Regelwert 80 % bei der bisherigen Untergrenze
von 75 %. Der separate Bericht zählt `JdbcArchiveWrites` mit 0 von 29 Unit-Zeilen und null Zweigen.
`make coverage-fixtures` belegt den zulässigen Eintrag bei gleichnamiger Klasse in einem anderen Paket und
Exit 2 für die Übersetzung mit Zweig, eine fehlende Klasse und falsche oder unzulässige Modulzuordnung.

**Lieferprüfung auf Basis von `c773308a7acb56e213d2b0afc1c778a3d6a9d8df`.**
Der Merge `ee0450ffe118f87498a7916b6366c1f7f5c2f4a6`
übernimmt die veröffentlichten Persistenz-Integrationsfälle. `make coverage-check` hält 300 von 371 Archivzeilen
(80,8 %) und 150 von 177 Zweigen bei einer Untergrenze von 80 %. Die getrennte JDBC-Berichtszeile nennt
0 von 29 Unit-Zeilen und null Zweige. Die Persistenz hält 1618 von 3190 Zeilen (50,7 %) bei Grenze 50 %.
Alle 22 Modulprüfungen, die Coverage-Fixtures und die 558 Vertragstests bestanden.
Die neue Matrix zählt 2199 Fälle mit Kennung und meldet 0 Befunde.

**Native Prüfungen.** Die geprüften Eingänge aller fünf Einheiten passen am E2E-Stand. Die unveränderten
Integrations-Eingänge tragen den bereits beobachteten Lauf auf `a20c5587f`. Zeiten in MEZ am 16.12.2026.
Die XML-Berichte enthalten 8 Archivfälle, 142 Persistenzfälle und 6 Keycloak-Fälle, jeweils ohne Auslassung oder Fehler.

| Make-Target | Commit des Laufs | Beginn bis Ende (MEZ) | Exit | Eingang der Integration |
|---|---|---|---:|---|
| `make integration-test-blf-archive-postgresql` | `a20c5587f2dcb19cd65cc2b8f12906b6c7fc1201` | 05:05:21–05:06:07 | 0 | `7a921f3153e19671b404ec572ddd70a16e912b340729673dd12f99c380cff454` |
| `make integration-test-blf-persistence-postgresql` | `ee0450ffe118f87498a7916b6366c1f7f5c2f4a6` | 05:24:18–05:26:18 | 0 | `b7dccbb99fff4e22248ece6092861d8ce9271d8cedbac605452f8231d7b1c3fa` |
| `make integration-test-open-iam-connector-keycloak` | `a20c5587f2dcb19cd65cc2b8f12906b6c7fc1201` | 05:08:02–05:08:54 | 0 | `51571d0cf4d7ff36deae655d9df6f20aa880008bd842c61e5b738b07e338bb54` |

Die Generatorstempel für das Archiv und die Persistenz wurden übernommen. Ihre Eingänge sind
`e6e0634a9f6fdb9366dc5839443e1b1d136e5d900d8ccc9649dd2dc9cf0cb66e` und
`0cfcdcf11c8f5d23d170f553057650fddf1f0cc09f2f14b3758ba18dee58fd87`.

**E2E-Läufe.** Beide ausgelösten Targets liefen nacheinander auf `16b6bf246819b4c57bc6280ed24c8bf8c8200a2d`.
Die Laufnachweise nennen denselben Commit und einen sauberen Arbeitsbaum.

| Make-Target | Beginn bis Ende (MEZ) | Exit | Laufkennung |
|---|---|---:|---|
| `make e2e-embedded` | 05:26:34–05:30:55 | 0 | `openiam-durchstich-622973-13846` |
| `make keycloak-e2e-embedded` | 05:31:07–05:33:29 | 0 | `openiam-keycloak-688108-5680`, `openiam-keycloak-702450-12858` |

Der aufgezeichnete Digest des Arbeitsbaums ist
`sha256:52a2512f16383250655fdd7f7c4c933d427ea6e61b54c1be5c288f0612bf2d49`.

### Abschlussnachweise auf der veröffentlichten Persistenzbasis

Die auf `fd4f68976` veröffentlichte Teillieferung und der Abschlussstand sind getrennt belegt. Der neue Lieferdiff
führt den verzweigungsfreien PostgreSQL-Schreibträger, seine konkreten Integrationsorakel, die gemeinsame
Coverage-Auswertung nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) und die zugehörigen
Sensorbindungen. Der Auswerter prüft die tatsächliche Quelldatei im Gradle-Projekt und führt diese Klasse im Bericht
mit 29 Zeilen und null JaCoCo-Zweigen separat. Die übrigen Klassen ergeben 300 von 371 Unit-Zeilen (80,8 %).
Die Sperrklinke erhöht die Untergrenze des Archivs auf 80 %. Die Persistenz behält 50 %.

Die Operatorentscheidung ist in §3 fallgenau verkörpert. Der Verifier ordnet 67 beobachtete rote Archivproben,
27 Varianten mit regulären Nachweisen und drei Dubletten ohne Überschneidung zu. Beide JDKs führen die jeweils
zugeordneten Unit-Orakel mit PASS. Der veröffentlichte 338-Abschluss ging über `c773308a7` in den Lieferstand ein.
Die aktualisierte Matrix zählt 2.199 getaggte Fälle und meldet 0 Befunde. Der Vertragslauf meldet 558 PASS.

Der letzte Eingang für die seriellen E2E ist `16b6bf246`. Die zugeordneten regulären Integrationsläufe meldeten
8 Archiv-, 142 Persistenz- und 6 Keycloak-Fälle mit PASS. Für beide DDL-Einheiten waren die Stempel gültig.

Der vorstehende E2E-Laufbeleg hält beide Ergebnisse und Receipts fest.

[Code-Review](../../../reviews/2026-12-16-slice-341-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-341-abschluss-verifikation.md) tragen den Abschluss.
Der Validator ist beim internen Test- und Werkzeugzuschnitt ohne Änderung des öffentlichen Nutzungspfads nicht
anwendbar.

### Risikoausgänge

- **Entfallen.** Die registrierte JDBC-Klassenausnahme und die regulären Archiv-Orakel belegen den messbaren
  Unit-Anteil. Mit dem in §3 geprüften Nenner erreicht das Modul sein Zeilenziel.
- **Weiter offen.** Die Betriebsbindung des konfigurierbaren Profils `archive` nach `SPEC-267` Nr. 11 c) gehört
  in den Kompositionsstart von Welle 007. Die Roadmap und der verknüpfte Beobachtungsbeleg halten den Träger fest.
- **Entfallen.** Die übersetzte Klasse ist frei von JaCoCo-Zweigen. Das echte PostgreSQL-Orakel belegt die
  ausgenommene Wirkung, die Gate-Fixtures halten die abgewiesenen Einträge.
- **Entfallen.** Die nativen Eingänge sind nach dem Build-Rahmen und dem Persistenzabgleich geprüft. Die
  Sensorbeschreibungen halten die Laufbindung und die getrennte Angabe des ausgenommenen Klassenzählers fest.

### Lerneintrag und Beobachtungs-Register

Eine JDBC-Klassenausnahme identifiziert ihre konkrete Quelldatei im ausgewerteten Projekt. Der Bericht weist deren
Werte separat aus. Ein regulärer PostgreSQL-Fall trägt den Datenbankteil. Das Coverage-Gate beobachtet die
zulässige Klasse und weist ungültige Zuordnungen oder eine Verzweigung bei der Auswertung ab.

liegt in `harness/sensors/coverage-check.md §JDBC-Klassen`.

- [Wächter am Rand](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-341.md)
- [Kompositionsnachweis](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-341.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — das Verhalten der Datenbank
zeigt erst der Durchstich; der Unit-Test belegt den Adapter; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
