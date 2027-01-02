# Slice slice-844: Unveränderte E2E-Testklassen übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) ·
[ADR-0249](../../adr/0249-ergebnisse-je-testklasse-uebernehmen.md) ·
[ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) ·
[ADR-0254](../../adr/0254-freigabemessung-mit-drei-laeufen-ueber-alle-testklassen.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1, 6, 12 und 13, `SPEC-513` Anm. 6 Nr. 7 und `SPEC-089`, mit dem Text
zur [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein serieller Lauf von `make e2e-embedded` fährt allein die Testklassen, deren Eingang sich geändert hat oder
nicht bestimmbar ist, und übernimmt das beobachtete `PASS` der übrigen, auch in wiederholten Läufen desselben Slice.

**Anlass.** `make e2e-embedded` ist der längste Pflichtlauf. Der Nutzer hat am 2027-01-01 angeordnet, die Stempel dafür
sofort zu bauen. Hochgerechnet fahren im Mittel 65 % der Klassenzeit; in 7 von 24 Slices fahren höchstens 5 von 18
Klassen, in 17 fast alle.

**Aufteilung.** Auswahl, Einträge, `WECHSELND`, Gründe und Ausnahmeliste mit Gate sind der gemeinsame Kern. Ihn baut
[slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md) zuerst als eigenen Commit. Dieser Slice
bindet das Target daran an und baut nichts davon ein zweites Mal. Braucht das Target eine Änderung am Kern, entsteht sie
im Kern.

**Ausdrücklich NICHT in diesem Slice**

- Keine Übernahme mit zwei Gruppen, keine bei `make keycloak-e2e-embedded` und kein Entfallen des vollen Laufs an der
  Welle-Closure: Das liefert [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md). Dieser Slice
  überspringt schon ohne sie Klassen in jedem Lauf.
  Die gemeinsamen Dateien der Freigabe führen schon hier, was `slice-863` davon braucht (A26 bis A28); benutzt wird es
  in diesem Slice nicht.
- Kein Ersatz eines Laufs durch die Vorhersage: `make e2e-embedded-vorhersage` zählt weder für `main` noch vor dem
  Review, an einer Closure oder im Release. Seine Auswahl überspringt Klassen, ohne dass ein bestandenes Ergebnis für
  sie zählt. Keine Vorhersage für die Integration und `make keycloak-e2e-embedded`; verlangt ist sie für den längsten
  Lauf.
- Kein Stempel der Integration und keine Änderung an `stempel.sh` oder `integration-test.sh`; sie gehören zu
  `slice-843`. Dessen Code geht mit ausgeschalteter Übernahme nach `main`; die erste Freigabe der Persistenz misst und
  schreibt dieser Slice (B6, B10, B11).
- Keine eigene Regel für den Start der Komposition; die
  [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) verwirft sie (Option D).
- Keine neue Aufteilung der Komposition und keine Liste der Klassen mit voller Anwendung. Diese Klassen laufen hier nur
  bei geändertem Eingang, wie jede andere.
- Keine Änderung an Ablageort und Regeln der Freigabe für zwei Gruppen und keine Wiederverwendung des erzeugten DDL; das
  ist [slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Auswahl mit Begründung.** Gilt die Freigabe des Targets, zeichnet `make e2e-embedded` ohne weitere Angabe
      auf, fährt jede Klasse mit geändertem Eingang oder Grund der Liste und übernimmt die übrigen, in einer Gruppe.
      Jede Klasse des Bestands ist genau einmal gelaufen oder übernommen, und der Laufnachweis nennt bei einer
      übernommenen die Herkunft. Alle Klassen fahren nur aus einem Anlass, den die
      [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) mit seinem Fehler nennt, an der
      Welle-Closure bis `slice-863` immer. Ohne Freigabe fährt der Lauf wie vorher.
      Dazu fährt `make e2e-embedded-vorhersage` allein die nach vorhandener Aufzeichnung betroffenen Klassen, nennt je
      Klasse den Grund und hinterlässt weder Stempel noch Nachweis (`SPEC-542` Anm. 10 Nr. 13 m)). Der Nutzer hat ihn am
      2027-01-02 freigegeben.
- [ ] **B. Sicherheitsnachweis.** Für E2E und Persistenz ist je eingebautem Fehler aus §3 belegt, dass die Auswahl
      keine Klasse zu Unrecht überspringt (`SPEC-542` Anm. 10 Nr. 13 l)). Für die Persistenz ist es die erste
      Freigabe, samt den fünf Mutationen der Verifikation mit echten Läufen (B11), aus `slice-843` übernommen.
- [ ] **C. Ausgewiesene Ersparnis.** Jeder Lauf nennt die Klassenzeit der übernommenen Klassen, die Zeit für Vergleich
      und Auswahl und die Summen je Grund; der Messbericht nennt dazu die Mehrzeit der Aufzeichnung. Für E2E
      gibt es keine Zeitgrenze. Für die Persistenz beträgt die Laufzeit mit Übernahme, samt Aufzeichnen, Vergleichen,
      Übersetzen, Auf- und Abbau, höchstens 50 % der vollen Läufe ohne Aufzeichnung; mindestens drei Änderungen sind
      gefahren (Nr. 13 a), B10). Klassen, die allein wegen `UNGUELTIG`, `KIND-UNVOLLSTAENDIG`, `DATEI`, `WECHSELND` oder
      einer Ausnahme laufen, brauchen höchstens 2 % der Klassenlaufzeit des vollen Laufs, sonst bleibt die Übernahme
      aus.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Vor dem Review läuft `make e2e-embedded` einmal zusätzlich und voll, weil der Slice den Start der Testprozesse
      ändert. Ist die [ADR-0254](../../adr/0254-freigabemessung-mit-drei-laeufen-ueber-alle-testklassen.md) dann
      angenommen, ist das der Lauf vorwärts der Messung (B8). §7 nennt Commit, Exit und ob er für die Messung zählte.
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor. Zum Umfang des Reviews gehören die
      Commits `536ff3748` und `dba2b4ecb` aus `slice-843`, die dessen Review nicht erfasste (V-5), vor der Messung.
- [ ] Bauanleitung, Sensor-Beschreibungen, die Target-Zeilen in `harness/README.md` und die Rollen-Anweisungen zu den
      Pflichtläufen sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

### Laufzeiten

Reine Laufzeit am Rechner, ohne Warten auf Plätze und ohne Wiederholung nach Korrekturen.

| Lauf | Dauer | Art |
|---|---|---|
| Persistenz, alle 46 Testklassen mit Aufzeichnung | 326 bis 556 s | gemessen, Fremdlast verschieden |
| Persistenz ohne Änderung, keine Testklasse fährt | 29 s | gemessen |
| E2E seriell, alle 100 Testklassen mit Aufzeichnung | 56 min | gemessen |
| Freigabemessung der Persistenz nach Nr. 13 l) (B6) | rund 1 bis 2 h | geschätzt |
| Laufzeitnachweis der Persistenz (B10): drei Änderungen, je ein Lauf mit Auswahl und ein voller | rund 20 bis 36 min | geschätzt |
| Fünf Mutationen der Verifikation (B11): je ein voller Lauf und einer mit Auswahl | rund 30 bis 60 min | geschätzt |
| Freigabemessung der E2E (B1, B2, B4, B5), darin der Lauf vor dem Review (B8) | rund 3,2 bis 3,9 h | geschätzt |
| **Summe der Messungen** | **rund 5 bis 7½ h** | geschätzt |
| dieselbe mit eigenem Lauf vor dem Review nach geändertem Code und zweitem Lauf vorwärts | rund 7 bis 9½ h | geschätzt, nur bei Abweichung |
| Abschlussläufe Embedded und Keycloak | rund 1 h, nicht in der Summe | geschätzt |
| `make integration-test` | rund 9 min, nur bei ungültigem Stempel | Angabe ohne Messbericht |

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | update | A: Filter der Klassen an `durchstichTest` |
| `tools/repo/durchstich.sh` | update | A: Übersetzen, Schema ableiten, auswählen, dann erst Testdienste starten |
| `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt`, `EmbeddedSession.kt`, Runner `embedded.py` | update | A: Bestand des Aufrufs; Soll ist gelaufen plus übernommen; eine Gruppe in jedem Lauf mit Aufzeichnung; Lauf ohne fahrende Klasse gültig |
| `tools/repo/e2e-lauf.sh`, `tools/repo/e2e-report.sh`, `tools/repo/e2e-report-selbsttest.sh` | update | A: Nachweis mit gelaufenen und übernommenen Klassen, Angabe „voll“ |
| `wechselnd-e2e.tsv` unter `tools/repo/aufzeichnung/` | update | A: geschlossene Liste der Werte des Laufs aus `slice-845`, je mit Grund; dazu Zeilen für `OPENIAM_EMBEDDED_LIMITS` und die Datei `groups` mit dem Grund unten |
| `erzeugt-e2e.tsv` unter `tools/repo/aufzeichnung/`, `make klassenauswahl-listen` | create, update | A: geschlossene Liste der Dateien, die ein gestartetes Programm erzeugt, mit Programm, Aufruf, Quelle der Eingabe und Grund; das Gate prüft die Angaben gegen Skripte und Quelltexte |
| `e2e.regelsatz` unter `tools/repo/aufzeichnung/` | create | C: `grenze-zeit` ist `keine` |
| `Regelsatz`, `Freigabe` und `Auswahl` in `openiam.aufzeichnung` | update | C: Wert `keine`, Freigabe ohne Zeitangabe, Ersparnis im Bericht; die 50 der Integration bleibt |
| `Auswahl`, `Eintrag` und `Eintraege` in `openiam.aufzeichnung` | update | A: übersetzter Stand je Eintrag, Vergleich mit Angaben anderer Einträge; gebaut vor dem Einschalten, weil er das Format der Einträge ändert |
| `freigabe.tsv` unter `tools/repo/aufzeichnung/` | update | A, B: Zeile für `make e2e-embedded` mit der Angabe, dass sie für eine Gruppe gilt, erst nach Annahme der [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md); dazu die erste Zeile der Persistenz, vor der der E2E |
| `tools/repo/aufzeichnung-probe.sh`, `tools/repo/klassenauswahl-probe.sh`, `tools/repo/aufzeichnung-freigabe.sh` | update | A, B: Proben und Messung: Berechnung ohne Testlauf, auch am Stand jedes Teils, Teile je Fehlermenge, Wiederholung ohne Fehler, Einzelläufe |
| `Reihenfolge`, `Freigabe` und `Gegenwart` in `openiam.aufzeichnung` | update | B: Lauf einer Klasse allein, Belege je Fehler, Dateien je Stufe |
| `AbschlussE2e`, `openiam.aufzeichnung.gradle.kts`, `referenzanwendung/build.gradle.kts`, `klassenauswahl.sh` | update | B7: Teile der E2E in eigene Dateien, auch Folge der Testklassen, `maxParallelForks` und `forkEvery` von `durchstichTest` |
| `tools/repo/durchstich.sh` | update | B5: Lauf einzelner Klassen ohne Aufzeichnung, allein in der Messung und ohne Laufnachweis |
| `repo.mk`, `durchstich-auswahl.sh`, `durchstich.sh`, `klassenauswahl.sh`, `e2e-lauf.sh` und `durchstich-auswahl-probe.sh` unter `tools/repo/`, Runner `embedded.py`, `Auswahl.java`, `Klassenauswahl.java` und `AbschlussE2e` in `openiam.aufzeichnung` | update | A21 bis A23: Target `make e2e-embedded-vorhersage`, Modus ohne Aufzeichnung, Eintrag und Nachweis, der nur liest; der Probelauf bildet den Eingang je Klasse; gebaut vor der Messung nach B, weil er Dateien der Freigabe ändert |
| Messbericht von `slice-842` | update | C: Werte mit Auswahl bei E2E; Laufzeit und Anteil der Persistenz (B10), fünf Mutationen (B11) |
| Liste der fünf Mutationen neben `fehler-blf-persistence-postgresql.tsv` unter `tools/repo/aufzeichnung/` | create | B11: Datei, Text und Ersatz je Mutation, festgelegt vor der Messung |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, Sensor-Beschreibungen, `.claude/agents/`, `.claude/commands/` | update | Verhalten, Grenze, Pflichtläufe |

**Stand am Code.** Gebaut wird vorab und ohne Freigabezeile; die Übernahme bleibt aus, bis der Freigabelauf
bestanden ist. Gegenstand ist der serielle Lauf. Wo diese Liste von der Tabelle darüber abweicht, gilt sie.

**Vorgezogen für `slice-863`:** Der Vermerk einer Übernahme an einem anderen Stand mit den bestätigten Testklassen, das
Lesen einer Freigabe für zwei Gruppen und die Fehlerarten je Ziel (A26 bis A28) entstehen hier, weil sie gemeinsame
Dateien der Freigabe ändern. Später gebaut, lösten sie die Messung jedes Ziels neu aus (`SPEC-542` Anm. 10 Nr. 13 l)
(10)). Benutzt werden sie erst in `slice-863`; die Verteilung auf zwei Gruppen, die Auswahl bei Keycloak und die
Welle-Closure bleiben dort. Das Format der Einträge wird 4; ältere gelten nicht, ihre Testklassen fahren einmal mit
`UNGUELTIG`. Geändert werden `Auswahl`, `Eintrag`, `Eintraege`, `Freigabe` und `Klassenauswahl`.

**Build-Datei der Einheit:** `Stand` nennt die nächste über der Compose-Datei, nie eine außerhalb des Arbeitsbaums.

| Datei | Änderung |
|---|---|
| `tools/repo/durchstich-auswahl.sh` (neu), `tools/repo/durchstich.sh` | Auswahl vor dem Start der Dienste, zweite Runde, Abbau vor dem Abschluss, Vermerk und Verwerfen |
| `tools/repo/aufzeichnung/e2e.regelsatz`, `erzeugt-e2e.tsv` (neu) | Regelsatz; Dateien des Schemagenerators und des Archivaufbaus |
| `wechselnd-e2e.tsv`, `probe/e2e-werte.tsv` | Ordner für temporäre Dateien, den jeder Aufruf von Gradle neu anlegt |
| `tools/repo/gradle.sh`, `referenzanwendung/build.gradle.kts` samt beiden Sollkopien von `make architecture-check` | Aufruf der Vorgabe, feste Folge der Testklassen, Klassenpfad des Kindprozesses und Heap-Grenze als Argument |
| `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt`, `EmbeddedResultCheckTest.kt` | Bestand vor dem Lauf, Abgleich von Auswahl und Übernahme |
| `tools/repo/e2e-lauf.sh`, `tools/repo/e2e-report.sh`, Selbsttest und Beispiele | gelaufene und übernommene Testklassen getrennt, `--voll` |
| `docs/plan/adr/belege/0241/embedded.py` | eine Gruppe mit Auswahl, Prüfung von Messung und Fällen |
| `tools/repo/durchstich-auswahl-probe.sh` mit Stellvertreter (neu), `tools/repo/aufzeichnung-e2e-probe.sh` | Proben ohne Docker mit Mutationen |

**Eingebaute Fehler der Freigabemessung.** Jeder macht im vollen Lauf mindestens eine Testklasse rot; bestätigt ist das
erst mit dem Messlauf. Text und Ersatz stehen in `tools/repo/aufzeichnung/fehler-e2e-embedded.tsv`.

| Grund | Datei und Zeile | Fehler |
|---|---|---|
| `SCHEMA` | `SnapshotSchemaTables.kt` 139 | `versionColumn` mit falschem Spaltentyp |
| `METHODE` | `PostgresTimestamp.kt` 12 | Nanosekunden fest 0 |
| `METHODE` im Kindprozess | `RuleActivationProcessTest.kt` 175 | `RuleActivationChild.main` scheitert |
| `AUFBAU` | `Audit.kt` 9 | `ObjectRef` mit überschriebenem `equals` |
| `RESSOURCE` | `recalculation-job-legacy.sql` in den Ressourcen von `durchstich` | Tabelle mit anderem Namen |
| `BIBLIOTHEK` | `referenzanwendung/build.gradle.kts` 90 | Quellsatz `durchstich` ohne den PostgreSQL-Treiber |
| `DIENST` | `referenzanwendung/compose.yaml` 9 | PostgreSQL mit höchstens sechs Verbindungen |
| `JVM`, `UMGEBUNG` | `referenzanwendung/build.gradle.kts`, Task `durchstichTest` | Startmechanismus für Prozesse ungültig; `DOCKER_HOST` zeigt ins Leere |
| `METHODE` der Einrichtung | `ArchivePostgresFixture.kt`, `start` | Das Archiv wird angelegt, aber nicht gestartet |
| `RESSOURCE`, Diensteintrag | `META-INF/services/…TypeModuleProvider` in `open-iam-access-types` | Der Eintrag nennt kein Typmodul |
| `METHODE` über Reflexion | `IdentityTypes.kt` 37, `OrgUnit` | Der Konstruktor, den allein der Katalog über Reflexion ruft, weist jeden Wert ab |

`einrichtung-archiv` ist der Fehler in einer Hilfe für einmalige Arbeit: `ArchivePostgresFixture.start` läuft im
Konstruktor von `ReferenzStartarchiv$Resource`, den `einmalig-e2e.tsv` nennt.

**Fünf Mutationen der Verifikation von `slice-843`**, an der Persistenz. Sie stehen in der Liste der
eingebauten Fehler und fahren in deren Messung mit (B11):

| Name | Grund | Änderung | Muss rot sein |
|---|---|---|---|
| `m1` | `METHODE` | `JdbcCounterErasure.erasePackages` löscht eine Zeile über die Grenze | `PostgresCounterStoreIntegrationTest` |
| `m2` | `SCHEMA` | `postgresql-vault-bound-read.sql` ohne das Ausführungsrecht der Laufzeitrolle | keine gefahren: Jede Testklasse fährt, weil der Inhalt jeder SQL-Datei für alle zählt |
| `m3` | `METHODE` in einer Hilfsklasse der Tests | `Lesefehlerquelle.failNext` setzt immer `42883` | `RechtepruefungLesefehlerIntegrationTest`, `ModulverzeichnisLesefehlerIntegrationTest` |
| `m4` | Statische Initialisierung | SQL-Text `PACKAGE` in `PostgresCounterStore` schreibt den Zähler um eins zu hoch | `PostgresCounterStoreIntegrationTest` |
| `m5` | `AUFBAU` | `PostgresAuditChainStore` verliert den Überschreiber `verificationRecords` | `AuditPruefLesebildIntegrationTest` |

„Muss rot sein“ ist aus dem Quelltext hergeleitet und ungefahren; es entscheidet die Messung.

**Berichtigte Zeilen der Persistenz.** Die Vorprüfung an echten Einträgen der 46 Testklassen zeigte fünf Zeilen, die
so nie belegt worden wären:

| Zeile | Befund | Jetzt |
|---|---|---|
| `methode-abweisung` | `PostgresCatalogDigest` erreichen 2 von 46, kein Fehler hatte mittlere Breite | `JdbcRecordSql.execute` weist sofort ab, 21 von 46 führen es aus |
| `methode-konstante` | Die Konstante steht übersetzt in `outboxSubmicroCheck`, das jede ausführt | Gegenstand berichtigt, gemeinsame Berechnung |
| `methode-einmalige-hilfe` | Die Hilfe gehört zu `JdbcTransaction`, und jede führt sie aus | ebenso |
| `ressource-altform` | Eine SQL-Datei zählt für jede als `SCHEMA`, nie als `RESSOURCE` | ersetzt durch `ressource-signatur`: andere Signatur in `audit/checkpoint-signatures.tsv` |
| `m2` | ebenso | `SCHEMA`, gemeinsame Berechnung |

**Änderungen am gemeinsamen Kern.** Sie liegen auf diesem Zweig. `slice-843` misst keine Freigabe; die erste der
Persistenz entsteht hier, mit ihnen.

| Datei | Änderung |
|---|---|
| `openiam.integration.gradle.kts` | Die Auswahl hängt allein an `integrationTest`, wenn der Lauf diesen Task nennt |
| `listen-pruefen.sh` | erkennt die Klasse `XKt`, in die Kotlin Funktionen außerhalb einer Klasse übersetzt |
| `Sonde.java`, `Umbau.java` | Ein über seine `jar:`-Adresse gelesener Eintrag zählt allein als Ressource, auch bei der ersten Leserin der JVM. Das ganze Archiv zählt, wenn der Aufruf mehr bekommen kann (`getJarFile`, Kopfzeilen der Verbindung) oder der Stand den Eintrag nicht unter seinem Namen führt (kodierter Name, Klasse eines fremden Archivs) |
| `Auswahl.java` | Vorgängerinnen fahren bei jedem Ergebnis außer `PASS` mit, auch nach einem übersprungenen Fall |
| `Auswahl.java` | Ein nicht bestandenes Ergebnis zählt, bis die Klasse mit gültiger Aufzeichnung besteht; kein späteres nicht bestandenes und keine ungültige Aufzeichnung löscht es |
| `Messung.java`, `Freigabe.java` | Weg `nachlauf` für den Grund `EINRICHTUNG`; die E2E verlangt Archiv, Diensteintrag und weitere JVM je als eigenen Fehler |
| `Klassenauswahl.java` | Befehl `vorpruefen`: Mängel, die schon die Berechnungen zeigen |

| Fall in der Probe | Erwartung | Rote Mutation |
|---|---|---|
| Eintrag über `jar:`-Adresse oder `getResourceAsStream`, mit und ohne Zwischenspeicher | allein dieser Eintrag | ganzes Archiv zählt; Eintrag zählt nicht |
| `getResources`, `ServiceLoader` | dieser Name in jedem Archiv | Suche nicht gemeldet; Diensteintrag nicht für alle |
| gesuchter, fehlender Eintrag | sein Hinzukommen | Eintrag zählt nicht |
| `getJarFile`, auch am schon offenen Archiv | ganzes Archiv | Aufruf nicht gemeldet |
| Kopfzeile, kodierter Name, Klasse eines fremden Archivs | ganzes Archiv | jeder Aufruf und jeder Name zählt als Eintrag |
| Verbindung, die eine andere Testklasse anlegte | beide | Lesen nicht gemeldet |
| übersprungene Testklasse, Lauf mit Auswahl und mit `aus` | Vorgängerinnen fahren mit, bis sie besteht | Vorgängerinnen allein bei roter Testklasse |

**Folgen nicht bestandener Läufe.** R rot, S übersprungen, U bestanden mit ungültiger Aufzeichnung, P bestanden mit
gültiger, p und u dasselbe ohne die Vorgängerinnen. Zwischen den Läufen ändert sich nichts, wenn die Zeile nichts
anderes sagt. Erwartung nach `SPEC-542` Anm. 10 Nr. 13 f): Nach jedem Ergebnis außer `PASS` ist die Klasse mit demselben
Eingang `WECHSELND`.

| Folge | Erwartung | Rote Mutation |
|---|---|---|
| jede aus einem oder zwei Läufen R, S, U, darunter R oder S, dann P; mit Vorgängerinnen alle, ohne R,S · R,U · U,S, weil derselbe Code entscheidet | `WECHSELND`, der nächste Lauf fährt sie | der nächste nicht bestandene Lauf löscht den roten Eintrag; übersprungen zählt nicht; ungültig löscht |
| U oder U, U, dann P | `PASS`, danach übernommen | ungültig zählt als nicht bestanden |
| R oder S, dann p oder u | kein Eintrag; der nächste Lauf fährt die Vorgängerinnen mit, sein P ergibt `WECHSELND` | Sperre allein bei gültiger Aufzeichnung |
| R, Eingang geändert, R, Eingang zurück, P | `WECHSELND` | ein roter Lauf löscht den roten eines anderen Eingangs |
| R, Eingang geändert, P, Eingang zurück, P | erst `PASS`, dann `WECHSELND` | ein bestandener Lauf löscht den roten eines anderen Eingangs |
| R oder R, S, dann Vorgängerin geändert, P; R, Vorgängerin geändert, U, P | `PASS`, danach übernommen | geänderte Vorgängerin erklärt nichts |
| R, U, dann Vorgängerin geändert, P | `WECHSELND`, weil sie schon vor der Änderung bestand | wie erste Zeile |

**Messskript.** Mängel zeigen sich, bevor ein Lauf Stunden kostet, und kein Ergebnis belegt mehr, als es zeigt.

| Fall | Erwartung | Rote Mutation |
|---|---|---|
| Ein Fehler, dessen Grund oder Gegenstand die Berechnung nicht nennt | Exit 1 nach den Berechnungen, vor dem umgekehrten Lauf und jedem Lauf mit Fehler; der Fehler ist genannt | Vorprüfung entfernt |
| Eine verlangte Art ohne Zeile, kein Fehler mit mittlerer Breite | ebenso | je Prüfung entfernt |
| Schritt `teil`: jeder Bericht `PASS`, Exit ungleich 0 | kein Ergebnis, Exit 2 | Exit ungeprüft |
| Ausgewählte Klasse übersprungen statt rot | kein Ergebnis, Exit 2, in `wirkung`, `teil` und `nachlauf` | übersprungen gilt als rot; als bestanden |
| Schritt `nachlauf` (B12): geänderte Klasse grün, übrige rot, anderer Grund, eine bleibt übernommen | keine Freigabe, Klasse genannt | je Prüfung entfernt |

**Matrix der Probe ohne Docker.** Erwartung nach `SPEC-542` Anm. 10 Nr. 13; die Zellen des Kerns prüft
`make klassenauswahl-probe`.

| Stand davor | Lauf | Erwartung |
|---|---|---|
| keine Freigabe | Vorgabe | jede Testklasse, keine Aufzeichnung, kein Eintrag, Grund genannt |
| bestanden, nichts geändert | Vorgabe | keine Testklasse, weder PostgreSQL noch Testprozess, Nachweis mit Exit 0 und Herkunft |
| bestanden, eine Testklasse geändert | Vorgabe | allein diese |
| bestanden, Schema geändert | Vorgabe | jede Testklasse |
| bestanden, Laufskript geändert | Vorgabe | jede Testklasse, Freigabe gilt nicht |
| bestanden, dann rot | Vorgabe, `aus`, `voll` | nächster Lauf fährt die rote wieder und bleibt rot |
| eine Testklasse hinterlässt Daten, eine spätere wird daran rot | `voll`, `aus`, dann zweimal Vorgabe | die hinterlassende fährt in beiden mit, die spätere bleibt rot |
| am selben Eingang rot und grün, dann roter Lauf ohne rote Testklasse | Vorgabe, zweimal | die wechselnde Testklasse fährt in beiden |
| bestanden, dann `SIGTERM` oder `SIGKILL` | Vorgabe, `aus` | nächster Lauf fährt, was lief |
| Dienst ausgefallen, Reste nach dem Abbau | Vorgabe | kein Eintrag; Reste sind Exit 2 |
| bestanden | `voll`: Dienst startet nicht, Testlauf rot ohne rote Testklasse, Testklasse ohne Ergebnis, `lauf.tsv` fehlt, JUnit-Bericht leer, Reste nach dem Abbau | Exit ungleich 0; nächster Lauf fährt jede Testklasse |
| bestanden, Runner weist einen grünen Lauf ab | Vorgabe | Einträge der gefahrenen Testklassen gehen, die der übernommenen bleiben |
| Eintrag fehlt während des Laufs | Vorgabe | zweite Runde mit neuem PostgreSQL |
| bestanden | `voll`, `aus`, Ablage nicht beschreibbar, Probelauf | jede Testklasse |
| beliebig | `freigabelauf` mit einem Teil der Testklassen | dieser Teil, Nachweis unter `build/aufzeichnung/`, `build/e2e/` unverändert |

**Werte des Laufs.** Ohne diese Liste fährt jede Klasse in jedem Lauf wegen `JVM` oder `UMGEBUNG`. Gelesen aus
`durchstich.sh`, `durchstich-schema.sh`, `embedded.py` und der Build-Datei der Referenzanwendung; vor dem Einschalten an
zwei echten Läufen aus verschiedenen Arbeitsbäumen, einer davon über den Runner, mit Aufzeichnung abzugleichen. Die
Messung aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) geht dem Lesen vor: Ein dort
wechselnder Wert ohne Zeile bekommt eine mit Grund, eine Zeile, deren Wert an ihrem Target gleich bleibt, entfällt:

| Name | Was zählt |
|---|---|
| `openiam.durchstich.jdbcUrl`, `OPENIAM_DURCHSTICH_JDBC_URL` | Adresse ohne Rechner und Port |
| `openiam.embedded.run`, `OPENIAM_EMBEDDED_RUN`, `OPENIAM_EMBEDDED_PROJECT`, `OPENIAM_EMBEDDED_SLOT`, `OPENIAM_EMBEDDED_CONTROL`, `OPENIAM_EMBEDDED_LIMITS` | nichts |
| `OPENIAM_EMBEDDED_GENERATORS`, `OPENIAM_EMBEDDED_ARCHIVES` | Pfad ab der Wurzel |
| `OPENIAM_ARCHIVE_COMPOSE_PROJECT`, `OPENIAM_ARCHIVE_DIR` | nichts |
| Dateien `url` und `project` im Laufverzeichnis | Inhalt ohne Port und Projektnamen; er steht ohne sie schon vor der Auswahl fest |
| Datei `groups` im Laufverzeichnis | nichts; Grund in der Liste: Die Zahl bestimmt allein, welcher Testprozess welches Verzeichnis belegt; kein Testfall liest sie, und die Trennung der Gruppen prüft jeder Lauf |
| Weitere JVM: `OPENIAM_ACTIVATION_PROBE_JDBC`, `OPENIAM_AUDIT_VERIFY_JDBC_URL` | Adresse ohne Rechner und Port |
| Weitere JVM: `OPENIAM_START_ARCHIVE_CLIENT`, `OPENIAM_AUDIT_VERIFY_KEYS`, Argument mit dem Pfad der Markierungsdatei von `RuleActivationProcessTest` | nichts; der Inhalt entsteht aus Code, den die Testklasse ausführt |
| `openiam.durchstich.childClasspath`, `openiam.audit.verify.classpath`, `openiam.manifest.runtimeClasspath`, `OPENIAM_ARCHIVE_COMPOSE_FILES` | Einträge in ihrer Reihenfolge, ab der Wurzel oder mit Archivnamen; ihr Inhalt zählt als Aufbau, Bibliothek oder Dienst |

**Herkunft der 2 %.** Die zwei Klassen mit eigener JVM brauchten am 2027-01-01 zusammen 22 von 1.858 s, also 1,2 %. Die
Messung darf die Grenze senken. Anheben kann sie nur der Nutzer.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Nichts geändert | Zweiter Lauf am selben Stand mit anderem Port, Projektnamen und Arbeitsbaum: keine Klasse läuft, Exit 0, jede übernommene mit `runId` und Commit; allein der Schemagenerator startet, kein Testdienst und kein Testprozess. Auch über den Runner ist dieser Lauf gültig: Exit 0 ohne Gruppe, Ereignisse und Messung der Dienste, mit Laufnachweis | Auswahl ignoriert; Testdienste vor der Auswahl gestartet; Runner verlangt mindestens eine Gruppe | Probe mit gestelltem `docker`, E2E |
| A2 Werte des Laufs | Je Zeile der Liste ein anderer Wert: keine Klasse läuft. Zwei Läufe einer weiteren JVM mit anderem Port, Laufverzeichnis und anderer Markierungsdatei: die startende Klasse läuft nicht. Anderer Datenbankname, andere Reihenfolge im Klassenpfad des Kindprozesses, Variable `OPENIAM_X` außerhalb der Liste: jede läuft mit `JVM` oder `UMGEBUNG`. Erst seriell ohne `OPENIAM_EMBEDDED_SLOT` und `OPENIAM_EMBEDDED_LIMITS`, dann mit zwei Gruppen und beiden, und umgekehrt: keine läuft | Je Zeile der rohe Wert, auch der des Arguments; fehlende Variable gilt als anderer Wert; Muster `OPENIAM_*` ganz ausgenommen | Probe |
| A3 Auswahl und Abgleich | Auswahl von 0, 1, 2 und mehr Klassen: jede ausgewählte läuft genau einmal. Nicht ausgewählte Klasse ohne Eintrag, Klasse in beiden Listen, Eintrag ohne eine Testmethode der Klasse: kein Erfolg. `EmbeddedInventory` schreibt den ganzen Bestand des Aufrufs, `EmbeddedResultCheck` hält gelaufen plus übernommen dagegen; eine neue Testklasse läuft | Soll aus der Auswahl statt aus dem Bestand; je Verstoß seine Prüfung entfernt | Probe, E2E |
| A4 Eine Gruppe | Geltende Übernahme und zugleich eine Freigabe für zwei Gruppen: jeder Lauf mit Aufzeichnung außer einem Freigabelauf hat eine Gruppe, auch über den Runner, und der Nachweis nennt den Grund | Zwei Gruppen trotz Aufzeichnung | Probe |
| A6 Kindprozess | Allein im Kind geändert: Methode, fremdes Archiv, Variable, Argument. Jedes Mal läuft die startende Klasse und keine andere. Fehlende oder unfertige Kinddatei: `KIND-UNVOLLSTAENDIG` | Je Art der Eingang des Kindes weggelassen; unfertige Datei gilt als fertig | Probe; Methode auch E2E |
| A7 Wiederholter Lauf | Ein Fall rot, Abbau gelungen: Der nächste Lauf fährt die rote Klasse und übernimmt die bestandenen. Auch ihre Vorgänger fahren, mit `VORGAENGER`: A hinterlässt Daten, an denen B scheitert; der zweite und der dritte Lauf fahren A und B und bleiben rot. Ändert sich B, ohne dass der Fehler behoben ist, fahren A und B und bleiben rot; ändert sich A so, dass es aufräumt, fahren beide und sind grün, und B ist nicht `WECHSELND`. Abbruch oder gescheiterter Abbau: Jede Klasse, die in diesem Lauf fuhr, fährt erneut; früher übernommene bleiben übernommen | Kontrolle übernimmt die rote Klasse; allein B fährt; Änderung an B lässt die Vorgänger weg; die Vorgänger fehlen im dritten Lauf; nach Abbruch fahren alle; Einträge trotz Abbruch | Probe |
| A8 Ohne Freigabe | Fehlende oder nicht passende Freigabedatei: keine Aufzeichnung, jede Klasse läuft, Nachweis wie vorher, Grund genannt. Die Freigabe der Integration genügt nicht | Übernahme ohne Freigabe; Freigabe einer Einheit gilt für das Target | Probe |
| A9 Volle Läufe | Angabe „voll“, Freigabelauf für zwei Gruppen (`qualify` mit Abbruchprobe, zwei Gruppen und seriellem Lauf) und Messlauf der Abdeckung: jede Klasse läuft trotz passender Einträge. Auf einem frischen Klon ohne die Angabe übernimmt der Lauf, und `make e2e-report` mit ihr endet mit Exit 1, an der Welle-Closure auch dann, wenn keine Übernahme unbestätigt ist | Angabe wirkungslos; Abbruchprobe mit Auswahl; Nachweis mit Übernahme oder Aufzeichnung angenommen | Probe |
| A10 Laufnachweis | Gelaufene und übernommene Klassen mit Herkunft; `make e2e-report` zählt jeden Fall genau einmal; die Fälle einer übernommenen Klasse liest es aus deren JUnit-Datei, die als Beigabe am Eintrag liegt. Übernommene ohne Herkunft oder ohne JUnit-Datei: kein Erfolg | Übernommene als gelaufen genannt; ihre Fälle fehlen im Bericht | Probe |
| A11 Anrechnung | Ein Vorabtest mit übernommener Klasse stellt keinen Stempel zur Anrechnung aus; ein voller wie bisher | Stempel trotz Übernahme | Probe |
| A12 Kern am Target | Je Grund der Liste eine gestellte Klasse am Target; Zellen des Kerns in `slice-843` (A2 bis A10, A12 bis A18) | Anbindung reicht einen Grund nicht weiter | Probe |
| A14 Für alle oder nur für Benutzer | Geänderter Diensteintrag, den eine Testklasse außerhalb einer Initialisierung liest: allein sie läuft; einer, den eine Initialisierung oder der Testlauf vor der ersten Klasse liest: jede. Geänderte Methode aus `einmalig-e2e.tsv`: mit festgelegter engerer Zählung allein die Benutzer ihrer Klasse, ohne sie jede; eine Initialisierung, die einen Zustand außerhalb ihrer Klasse ändert, trifft auch die Klasse, die allein den Zustand liest | Diensteintrag aus der Initialisierung zählt nur für die auslösende Klasse; Zeile ohne Festlegung zählt enger; Festlegung wirkungslos | Probe |
| A15 Volle Anwendung | Zwei gestellte Klassen, die die ganze Komposition starten, eine Methode allein im Ablauf der einen geändert: allein sie läuft; ohne Änderung keine | Start der Komposition gilt als Grund | Probe, E2E |
| A17 Schwankende Klasse | Lauf 1 erreicht Methode m und n, Lauf 2 allein m, beide bestanden: Änderung an n lässt die Klasse fahren, auch wenn sich zwischen den Läufen anderes änderte. Passender Eintrag aus der Zeit vor Lauf 1 bei geändertem n: fährt; bei unverändertem n, das im Eintrag eines anderen Zweigs anders ist: übernommen. Zweig 2 ändert x und n und besteht, Zweig 3 übernimmt allein das neue n: fährt. Eintrag ohne seinen übersetzten Stand: `UNGUELTIG`. Eine von keinem gespeicherten Lauf erreichte geänderte Methode: übernommen, die benannte Grenze. Nach acht weiteren bestandenen Läufen ohne n zählt n nicht mehr, wenn Lauf 1 einer mit Auswahl war; fuhren in ihm alle Klassen, zählt n weiter | Allein der letzte Lauf zählt; Vergleich mit dem Stand des anderen Eintrags; Vereinigung nur bei gleichem Eingang; weitergegebene Angaben zählen unbegrenzt; der Eintrag des Laufs mit allen fällt weg | Probe |
| A18 Angelegte Dateien | Anderer Port, Projektname und andere Zahl der Gruppen in `url`, `project` und `groups`: keine Klasse läuft, und die Auswahl liegt vor dem Start der Testdienste. Anderer Datenbankname in `url`: jede läuft | Datei des Laufverzeichnisses gilt als unbekannt; ihr Inhalt zählt gar nicht | Probe, E2E |
| A19 Erzeugte Dateien | `schema.sql` des Generators bei gleichem Image-Digest, Aufruf und `schema.yaml`: Leser läuft nicht, auch wenn sie einmalige Arbeit las. Digest, Aufruf oder Eingabe geändert: Leser läuft. Erzeugte Datei ohne Zeile: Leser läuft mit `UNGUELTIG`. Gelistete Datei, deren Quelle allein im Eingang einer anderen Testklasse steht: Leser läuft mit `UNGUELTIG`. Zeile mit fehlendem Programm, Aufruf oder fehlender Quelle oder ohne Grund: Gate Exit 2 | Erzeugte Datei zählt nie; je Angabe ihr Eingang weggelassen; Gate prüft allein die Form; Zeile der Liste genügt ohne Blick in den Eingang | Probe |
| A20 Aufzeichnung im gültigen Lauf | Mit Freigabe schreibt der Lauf seinen Laufnachweis und nennt Aufzeichnung und Übernahme als an; er gilt als Pflichtlauf, auch über den Runner mit `--closure`. Der Schalter von `slice-845` ohne Freigabe bleibt ein Probelauf ohne Nachweis | Kein Nachweis trotz Freigabe; Probelauf schreibt einen Nachweis | Probe |
| A21 Vorhersage, Auswahl | Eine geänderte Methode: allein ihre Testklassen fahren, seriell über den Runner und auch ohne Freigabe in einer Gruppe (`choosing()` liefert dort heute `False`), je mit Grund und Gegenstand vor dem Start; mit und ohne Freigabe, aus Klasseneinträgen und ohne sie aus dem Eingang des letzten Probelaufs. Neue Klasse und zuletzt rote fahren. Nichts geändert: kein Dienst, kein Testprozess, Exit 0. Keine Aufzeichnung: Exit 2, nichts fährt, der Aufruf zum Aufzeichnen ist genannt | Freigabe verlangt; fehlende Aufzeichnung fährt jede Klasse; neue Klasse ausgelassen; Grund fehlt; Eingang erst beim Vorhersagelauf gebildet; ohne Freigabe zwei Gruppen | Probe; E2E |
| A22 Vorhersage, keine Spuren | Nach grünem, rotem und abgebrochenem Lauf sind Stempel, Einträge, Vermerke, Aufzeichnung und `build/e2e` byte-gleich; ein Vermerk eines abgebrochenen früheren Laufs bleibt stehen. Dasselbe durch den Runner, mit vorhandenem Laufnachweis und offenem Vermerk `kontrolle`: `embedded.py` löscht heute `lauf.tsv` und schreibt Vermerke, `Auswahl.waehlen` verwirft beim Wählen Einträge; der neue Modus liest nur | Roter Lauf löscht Einträge; Vermerk eingelöst; Eintrag nach grünem Lauf geschrieben; Laufnachweis geschrieben; Runner löscht `lauf.tsv` oder löst `kontrolle` ein; Auswahl verwirft einen Eintrag | Probe |
| A23 Vorhersage, kein Nachweis | `make e2e-report` endet mit ihm allein wie ohne Lauf; der Runner weist ihn mit `--closure` ab und stellt keinen Stempel zur Anrechnung aus. Die Ausgabe nennt ihn Vorhersage und jede ausgelassene Klasse `nicht gefahren`; eine rote Klasse ist Exit 1 | Bericht angenommen; `--closure` angenommen; ausgelassene als `uebernommen` genannt; Exit 0 trotz roter Klasse | Probe |
| A24 Ganze Umgebung | Lauf 1 liest sie nicht, Lauf 2 eines anderen Stands liest sie. Zurück am ersten Stand: ohne neue Variable übernommen, mit einer neuen fährt die Klasse; danach wieder übernommen, bis eine weitere dazukommt | Ganze Umgebung eines anderen Eintrags zählt nicht; der neue Eintrag führt die Variablen nicht | Probe |
| A25 Folge der Archive | Zwei Archive, deren Name sich allein in der Version unterscheidet, tauschen den Platz: jede Klasse fährt mit `JVM` | Folge vergleicht allein Namen ohne Version | Probe |
| A26 Vermerk und Bestätigung | Ein Lauf übernimmt an einem anderen Stand: Der Eintrag trägt danach den Vermerk, und jede weitere Auswahl nennt die Testklasse unbestätigt; am Stand ihres Laufs und nach rotem Lauf kein Vermerk. Ein voller Lauf, der sie bei gleichem Eingang besteht, nennt sie bestätigt; `bestaetigen` schreibt sie mit Commit in die Freigabedatei, danach ist sie nicht mehr unbestätigt. Ein Widerspruch und eine neue Freigabe leeren die Liste des Ziels, die eines anderen bleibt. Eine beschädigte Zeile ist Exit 2 | Vermerk nie gesetzt; Vermerk auch am selben Stand; voller Lauf bestätigt jede; Widerspruch lässt die Liste stehen; neue Freigabe lässt sie stehen | Probe |
| A27 Freigabe für zwei Gruppen | Mit dem Beleg dafür schreibt `freigeben` eine weitere Spalte mit der 2, und die Auswahl nennt 2 Gruppen; ohne Beleg 1, ohne geltende Freigabe 0. Eine andere Angabe: Die Freigabe gilt nicht. Kein Skript liest die Zahl | Spalte ungelesen; Spalte ohne Beleg geschrieben; jede Zahl gilt | Probe |
| A28 Fehlerarten je Ziel | `e2e-embedded` verlangt Einrichtung, Diensteintrag, Methodenfehler und Breite; ein anderes Ziel derselben Stufe (`keycloak-e2e-embedded`) erhält seine Freigabe mit den fünf gemeinsamen Arten und der geltenden der Persistenz | Arten an der Stufe statt am Ziel; Breite an der Stufe | Probe |
| B1 Fehler, die jede Klasse auslösen | Eine Berechnung ohne Testlauf mit `spaltentyp`, `bibliothek-treiber`, `dienst-verbindungen`, `jvm-prozessstart` und `umgebung-docker`: Jede Klasse nennt alle fünf Gründe mit Gegenstand | Je Grund sein Eingang entfernt: Die Berechnung belegt den Fehler nicht | Messung; Probe |
| B2 Übrige Fehler | `methode-kindprozess`, `einrichtung-archiv`, Diensteintrag und `methode-reflexion`: je eine Berechnung und ein Lauf mit wenigen ausgewählten Klassen, mindestens eine rot. Einer bricht sofort ab und trifft 10 bis 90 % der Klassen. Die Liste steht hier, bevor die Messung beginnt | Fehler ohne rote Klasse gilt; Breite nicht geprüft | Messung; Probe |
| B3 Gegenprobe | Ein voller Lauf widerspricht einem Eintrag mit gleichem Eingang: Exit 1, alle Einträge des Targets gelöscht, die der Integration nicht, Klasse genannt | Widerspruch nur gemeldet; alle Einträge des Rechners gelöscht | Probe |
| B4 Reihenfolge | Je ein Lauf über alle Klassen vorwärts und rückwärts; der erste liefert die Einträge der Messung. Ein zweiter vorwärts fährt nur bei einer sonst nicht erklärten Abweichung, und zwar vor den Läufen einzelner Klassen. Die Klasse, die die Folge setzt, liegt außerhalb der Projektpakete und steht in keiner Aufzeichnung. Eine vom Vergleich genannte Testklasse fährt allein, ohne ihren Eintrag und in frischer Testumgebung; nennt die Aufzeichnung nicht genau sie, Exit 2. Je Testklasse dieselben Methoden samt einmaliger Arbeit; jede Abweichung ist nach Nr. 13 a) erklärt, und der Messbericht nennt Methode, Testklasse und warum sie keine einmalige Arbeit ist | Ein Eintrag aus `einmalig-e2e.tsv` entfernt; eine wandernde einmalige Methode gilt als schwankend; ein Lauf mit zwei Klassen zählt als allein gefahren; die Klasse der Folge zählt als Abweichung | Messung; Probe |
| B5 Übersprungene Klassen | Jede Klasse fährt einmal ohne Einträge und Aufzeichnung mit genau den Fehlern aus B2, bei denen sie übersprungen war, in Teilen gleicher Fehlermenge: jede `PASS`. Vor jedem Teil nennt die Auswahl an seinem Stand jeden seiner Fehler mit Gegenstand und überspringt jede seiner Klassen. Ein roter Teil fährt noch einmal ohne Fehler: dann grün heißt keine Freigabe, auch wenn die Klasse allein grün ist. Auch rot: Die Klasse fährt allein mit und ohne Fehler; mit ihnen grün zählt sie als geprüft, nur mit ihnen rot heißt keine Freigabe, in beiden rot erst nach Behebung oder mit Ausnahme. Gestellter Fall: P ist zu Unrecht übersprungen und grün, K scheitert an seinem Wert | Ein Fehler der Menge fehlt; ein Fehler ist im Stand des Teils nicht eingebaut; eine Klasse fährt mit einem Fehler, der sie auswählt; ein Teil fährt mit Einträgen; rot im Teil gilt nach grünem Einzellauf als erklärt; Lauf ohne Fehler entfällt | Messung; Probe |
| B6 Persistenz auf dem Endstand | Dieselbe Messung mit ihrer Liste, ohne `methode-ausgefuehrt`: eine Berechnung für die gemeinsamen Fehler, die übrigen einzeln, dazu B12. Es ist ihre erste Freigabe, mit der Laufzeit aus B10. Sie liegt vor der der E2E und nennt dieselben Prüfsummen der gemeinsamen Dateien | Freigabe der E2E ohne die der Persistenz | Messung; Probe |
| B7 Getrennte Dateien | `AbschlussE2e`, der Zweig für `durchstichTest`, die Listen und Skripte der E2E und der Teil der Build-Datei, der Aufzeichnung und Auswahl einrichtet oder Folge der Testklassen, `maxParallelForks` und `forkEvery` festlegt, liegen in eigenen Dateien. Eine Änderung daran lässt die Freigabe der Integration gelten; eine an gemeinsamen Dateien lässt keine gelten. Die Integration fährt ohne die Dateien der E2E. Nach geänderter Liste einmaliger Arbeit oder geändertem `e2e.regelsatz` verlangt die Erneuerung auch die Auswahl für `einrichtung-archiv` und den Diensteintrag, verglichen mit der im Messbericht | Datei der E2E zählt für die Integration; gemeinsame Datei zählt nur für eine Stufe; geänderte Folge lässt die Freigabe gelten; Erneuerung ohne diese Auswahl gilt | Probe |
| B8 Lauf vor dem Review | Der Lauf vorwärts nach B4 läuft vor dem Review als Freigabelauf über den Budget-Runner, seriell, jede Klasse gefahren und `PASS`. Die übrigen Läufe folgen nach dem Review, am selben Stand. Ändert sich bis zum Ende der Messung eine Datei der Freigabe nach `SPEC-542` Anm. 10 Nr. 13 l) (9), auch der Runner unter `docs/`, oder eine andere außerhalb der Ausnahme nach Nr. 6, nimmt das Messskript seine Einträge nicht an und verlangt einen neuen; `freigabe.tsv` und die Liste der eingebauten Fehler zählen dabei nicht | Einträge eines anderen Stands angenommen; geänderter Runner gilt als Dokument; neue Zeile der Persistenz in `freigabe.tsv` verlangt einen neuen Lauf; Lauf mit nicht gefahrener Klasse genügt | Messung; Probe |
| B9 Unveränderter Lauf | Jede gefahrene Klasse nennt allein `WECHSELND`, `UNGUELTIG`, `KIND-UNVOLLSTAENDIG`, `DATEI` oder eine Ausnahme, zusammen höchstens 2 % der Klassenzeit; sonst endet die Messung vor dem ersten Fehler und nennt Klassen und Gründe. Bei jedem Fehler ist eine Klasse übersprungen, oder jede nennt seinen Grund, ohne die schon im unveränderten Lauf gefahrenen | Jede Klasse wegen `UNGUELTIG` oder eine wegen `JVM` gefahren, und die Messung läuft weiter; Grenze von 2 % nicht geprüft; Fehler gilt, obwohl jede Klasse aus anderem Grund fährt | Messung; Probe |
| B10 Laufzeit der Persistenz | Mindestens drei abgeschlossene Änderungen, die die Einheit auslösten, je mit Auswahl und voll ohne Aufzeichnung gefahren, die übrigen gerechnet: In der Summe höchstens 50 %, mit Aufzeichnen, Vergleichen, Übersetzen, Auf- und Abbau. Unbestimmte Eingänge höchstens 2 % der Klassenzeit. Der Messbericht nennt Änderungen, Zahl, Median und höchsten Wert. Über einer Grenze, mit zwei gefahrenen Änderungen oder ohne Zeitangabe schreibt `freigeben` keine Zeile | Grenze nicht geprüft; zwei Änderungen genügen; Zeit des Abbaus nicht gezählt | Messung; Probe |
| B11 Fünf Mutationen der Persistenz | `m1` bis `m5` stehen in der Liste der eingebauten Fehler und fahren mit B6. `m1`, `m3`, `m4` und `m5`: Mindestens eine ausgewählte Testklasse ist rot, und jede übersprungene fährt einmal mit der Mutation und besteht. `m2` ändert eine SQL-Datei; jede Testklasse fährt dann mit `SCHEMA`, es gibt keine übersprungene, und die Berechnung genügt. Ohne rote Testklasse wird die Mutation ersetzt | entfällt: Die Zelle fährt selbst Mutationen | Messung |
| B12 Grund `EINRICHTUNG` | Persistenz, ein Fehler mehr: Eine Testklasse lässt die unveränderte Einrichtung eine andere Compose-Datei aufrufen. Die Berechnung wählt allein sie. Im Freigabelauf über alle Klassen ist sie rot; danach nennt jede übrige allein `EINRICHTUNG` mit dem neuen Aufruf, fährt nach und ist `PASS`. Der Fehler fährt in keinem Teil nach B5. Die geänderte Methode der Einrichtung, auch `einrichtung-archiv`, belegt `METHODE`. Für `make e2e-embedded` verlangt die Freigabe weiter Archiv, Diensteintrag und weitere JVM, je mit eigenem Fehler | Nachschau entfernt: die übrigen bleiben übernommen, keine Freigabe; nachgefahrene Klasse nennt einen anderen Grund und gilt; Fehler der Persistenz fehlt und die Freigabe entsteht; Fehler des Archivs fehlt und die der E2E entsteht | Messung; Probe |
| B13 Erster echter Lauf nach der Freigabe | A1 und A14 aus `slice-843`, an der Persistenz mit ihrer Zeile in `freigabe.tsv` und ohne weitere Angabe im Aufruf. Der erste Lauf zeichnet auf, fährt jede Testklasse, für die es noch keinen Eintrag gibt, mit `NEU`, schreibt bei `PASS` Einträge und Stempel, und der Bericht nennt je Klasse `gelaufen` oder `uebernommen`. Danach ändert sich allein ein Kommentar, und der Stempel passt nicht mehr: Keine Testklasse läuft, Exit 0, jede ist mit Commit übernommen, Docker startet nicht, und der Stempel ist neu. §7 nennt Commit und Dauer; geschätzt zusammen rund 6 bis 10 min, nicht in der Summe in §2 | entfällt: Am echten Lauf ein Beleg; die Mutationen zu A1 und A14 liefen in den Proben von `slice-843` | Integration |
| C1 Ersparnis | Ein Lauf mit gelaufenen und übernommenen Klassen nennt die Klassenzeit der übernommenen nach ihren Einträgen, die Zeit für Vergleich und Auswahl und Summen je Grund. Belege ohne Zeile `zeit` ergeben eine Freigabe, wenn der Regelsatz `grenze-zeit` auf `keine` setzt; bei einem Regelsatz mit Zahl nicht | Übernommene zählen mit 0; `keine` gilt auch für die Integration; Freigabe verlangt die Zeitangabe trotz `keine` | Probe |
| C2 Anteil der Gründe | Der Bericht rechnet den Anteil aus und nennt über 2 % einen Befund | Grenze nicht geprüft | Probe, Messung |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1 bis A4, A6, A7, A12, A18 bis A20 |
| DoD A, Satz zur Vorhersage | A21 bis A23 |
| DoD A, zweiter bis vierter Satz | A3, A10; A9, A15; A8 |
| DoD B | B1, B2, B4 bis B9, B11 bis B13; B3 im vollen Lauf |
| DoD C | C1, C2; B10 für die Persistenz |
| `SPEC-542` Anm. 10 Nr. 6 b), Übernahme im Abschlusslauf und danach; 6 b) (5) | A7, A10; A11 |
| Nr. 6 c), Welle-Closure | A9: immer voll; das Entfallen liefert `slice-863` |
| Nr. 12 a) und b), Geltung für das Target und Angabe im Nachweis | A8, A20 |
| Nr. 13 a), Laufzeit und Anteil der Persistenz | B10 |
| Nr. 13 a), Abweichungen; b), d), e), f), i) und j), andere Läufe, acht Einträge, übersetzter Stand und behobener Vorgänger | B4; A17, A7 |
| Nr. 13 k) (1) Freigabe; letzte Sätze zu einer Gruppe | A8, B1, B2, B4, B5, C1, C2; A4 |
| Nr. 13 l) Freigabemessung | (1) B2, B6; (2) B1; (3) B2, B12; (7) B2; (4) bis (6) B5; (9) B7; (10) B7, B9, Erneuerung selbst als Probe; (11) B1, B2, B5 bis B7, B9, B12; (12) B8 |
| Nr. 1, Zeile der Tabelle, und Nr. 13 m) Vorhersagelauf | (1), (5), (6) A22, A23; (2) bis (4) A21; (7) A21 bis A23; (8) Ausnahme: Grenze, in der Sensor-Beschreibung |
| Nr. 13 l) (8) Grenze | Ausnahme: Sie nennt, was nicht gesucht wird |
| Fitness Function und rote Mutationen der [ADR-0254](../../adr/0254-freigabemessung-mit-drei-laeufen-ueber-alle-testklassen.md) | B1, B2, B4 bis B9, B12 |
| Nr. 13 k), Satz zur ganzen Anwendung; (2) weitere JVM, (3) Werte und Dateien des Laufs, Diensteintrag und Liste | A15; A6; A1, A2, A14, A18, A19 |
| Nr. 13 k) (4) Soll und Ablauf, (5) Vorgänger | A1, A3; A7 |
| Nr. 13 k) (6) Nachweis, (7) volle Läufe | A10; A9, B3 |
| Nr. 13 k) (9) Proben | A1 bis A3, A6, A7, A9, A14, A18, A19 |
| Nr. 13 k) (10) Grenze | Ausnahme: Sie nennt, was nicht gesehen wird; Sensor-Beschreibung und B3 |
| `SPEC-089` und `SPEC-513` Anm. 6 Nr. 7, übernommenes Resultat | A9, A10 |
| Nr. 1, 13 k) (5) und (8) zu zwei Gruppen, (7) zum Entfallen des vollen Laufs, beide Nummern an Keycloak | Ausnahme: `slice-863` |
| Fitness Function und rote Mutationen der [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) | A1 bis A4, A6 bis A11, A17 bis A19, B2 bis B5; Nr. 14: A9 bis A12 von `slice-845`; übrige in `slice-863` |

## 4. Trigger

**Freigabe:** Der Nutzer hat am 2027-01-01 den sofortigen Bau angeordnet, auch den der Übernahme, und am 2027-01-02
die [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) samt dem Schnitt mit
[slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) angenommen. Bau und Entscheidung sind damit
freigegeben; eingeschaltet wird die Übernahme mit dem bestandenen Freigabelauf. Am 2027-01-02 hat er außerdem
zugestimmt, dass die Integration nur einmal gemessen wird, in diesem Slice; `slice-843` geht vorher mit ausgeschalteter
Übernahme nach `main`.

Der Vorhersagelauf braucht keine eigene ADR: Er übernimmt kein Ergebnis, kein Pflichtlauf und kein Gate ändert sich, und
die Freigabe der Übernahme bleibt, wie sie ist.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Der Kern liegt auf dem Zweig von `slice-843` und ist auf dem Zweig `slice-844` übernommen (erfüllt; spätere Commits
  von `slice-843` folgen per Merge).
- Die Aufzeichnung am Target aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) ist
  gebaut und auf dem Zweig `slice-844` übernommen (erfüllt). Beide Slices dürfen auf einem Zweig liegen.
- Ein unabhängiges Planreview ist ohne offenen blockierenden Befund (erfüllt, mit dem
  [Review zur ADR-0252](../../../reviews/2027-01-01-adr-0252-review.md), das diesen Plan einschließt).
- Kein Slice auf einem anderen Zweig ändert den Runner oder `tools/repo/durchstich.sh`, ausgenommen `slice-845`, dessen
  Stand hier übernommen ist.

`slice-843` muss dafür nicht abgeschlossen sein, und `slice-841` ist keine Voraussetzung.

**Vor dem Einschalten und dem Merge nach `main`:**

- [ADR-0252](../../adr/0252-e2e-ergebnisse-je-testklasse-uebernehmen.md) ist angenommen (erfüllt am 2027-01-02), ihr
  Text der Spezifikation auf `main` oder im selben Merge.
- Der Kern und die Korrekturen aus dem Code-Review zu `slice-842` liegen auf `main` oder im selben Merge.
- `slice-843` liegt mit ausgeschalteter Übernahme auf `main`.
- Die erste Freigabe der Persistenz ist auf dem Endstand dieses Zweigs gemessen, mit Laufzeitnachweis (B10) und den
  fünf Mutationen (B11). Diese Messung braucht keinen Platz im Embedded-Budget.
- [ADR-0254](../../adr/0254-freigabemessung-mit-drei-laeufen-ueber-alle-testklassen.md) ist angenommen
  (erfüllt am 2027-01-02).
- Die Messung nach B1, B2, B4 bis B6, B8 bis B12 und C2 ist bestanden; erst sie schreibt die Zeile in `freigabe.tsv`.
  Vorher übernimmt allein ein Freigabelauf in einer Kopie. Jeder Lauf darin startet über den Budget-Runner im Modus
  `serial`.

**Reihenfolge:** `slice-842`, Kern aus `slice-843`, dann dieser Slice mit `slice-845` und der Rest von `slice-843`
nebeneinander, danach [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md). Zuletzt kommt `slice-841`; die
Folge ist 844, 863, 841, nie zwei davon zugleich, weil alle den Runner ändern. `slice-841` legt das erzeugte DDL ab und
nimmt dessen Schlüssel in den Eingang auf.

**Betriebsart:** Der Slice ändert Eingänge der Freigabe für zwei Gruppen; sie erlischt. Bis `slice-863` laufen alle
E2E-Läufe seriell, auch solche, in denen fast jede Klasse fährt.

- `in-progress` → `next`, wenn die Messung die 2 % aus C verfehlt. Die Übernahme bleibt aus, und der Nutzer
  entscheidet auf den Messwerten.
- `in-progress` → `next`, wenn die Persistenz die 50 % oder die 2 % verfehlt. Ohne ihre Freigabe entsteht auch keine der
  E2E; Messort ist der Messbericht, und der Nutzer entscheidet auf den Messwerten.
- `in-progress` → `open`, wenn B5 oder B11 eine zu Unrecht übersprungene Klasse zeigt. Die Übernahme bleibt
  aus, und der Architect entscheidet über den fehlenden Eingang.

## 5. Closure-Trigger

Die Messung nach B ist für Persistenz und E2E bestanden, die fünf Mutationen eingeschlossen. Die 2 % aus C und die 50 %
der Persistenz sind gehalten, und alles steht im Messbericht. Ein voller Lauf
widersprach keinem Eintrag. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Ein nicht erkannter Eingang lässt eine rote Klasse als bestanden gelten, bis der nächste volle Lauf sie findet.
  **Ausgang:** offen bis zur Closure.
- Fährt fast jede Klasse, dauert der serielle Lauf länger als einer mit zwei Gruppen. Das endet mit `slice-863`.
  **Ausgang:** offen bis zur Closure.
- Testklassen teilen eine Datenbank; läuft eine nicht, fehlen ihre Daten den übrigen. Eine Klasse, die darauf
  angewiesen ist, wird mit Auswahl rot; eine, die daran scheitern würde, bleibt unbemerkt. **Ausgang:** offen bis zur
  Closure.
- Die Messung aus `slice-845` hielt fünf Testklassen in zwei Aufzeichnungen gegeneinander: keine müsste laufen. Für die
  übrigen und für die Auswahl vor dem Lauf fehlt der Beleg; fehlt dort ein Name oder eine Datei, fahren Klassen ohne
  Änderung. **Ausgang:** offen bis zur Closure.
- Die Persistenz könnte die 50 % verfehlen; gemessen ist die Laufzeit mit Auswahl an echten Änderungen noch nicht.
  **Ausgang:** offen bis zur Closure.
- Der Agent verschiebt Zeitabläufe und macht einen wackligen Fall rot. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Der Freigabelauf hält den Anteil unbestimmter Eingänge gegen die 2 % aus C.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
