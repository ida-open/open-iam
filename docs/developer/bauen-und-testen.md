# Bauen und testen

Für Entwicklerinnen und Entwickler des Frameworks, auf Linux x86_64. Vorausgesetzt sind `git`, GNU `make`, `curl` und
Docker mit Compose.

## Einrichten

```bash
./.viper.sh    # einmal je Klon und Arbeitsbaum, braucht Netz
make gates
```

`.viper.sh` legt die gepinnten Werkzeuge ab (Verzeichnis `~/.local/share/open-iam-tools`), verknüpft im Klon
`.harness/state/tools` damit und holt mit `make build-fetch`, was der Build braucht. Die übrigen Wirkungen nennt sein
Kopfkommentar, darunter die rechnerweiten Verknüpfungen in `~/.local/bin`. Das Skript legt ab und verknüpft; Exit 0
heißt „abgelegt“, Exit 1 heißt unter anderem, dass das abgelegte d-check nicht das Image aus `d-check.mk` führt. Das
Skript vergleicht VOR dem Laden die gemeldete Version und lädt nur bei Abweichung neu; ob die abgelegte Version die
gepinnte ist, prüft allein `make build-tools-verify` (Teil von `make gates`).

Das Skript darf in einer eigenen Shell laufen: Kein Aufruf danach braucht eine Variable oder ein Shell-Profil daraus.
Ein anderes Werkzeugverzeichnis wählt `VIPER_HOME` beim Aufruf von `.viper.sh`; die Verknüpfung im Klon merkt es sich.

## Parallele Worktrees

Jeder Checkout speichert sein Gradle-User-Home unter `.cache-gradle/`. Der
[Anlegebefehl](../../tools/repo/worktree-add.sh) richtet den Cache im neuen Worktree ein, verknüpft den bereitgestellten
d-check und prüft die Werkzeugumgebung. Nach dem Anspruchs-Commit läuft der Befehl im vorbereiteten Checkout. Der
Quellcache ist während der Einrichtung frei von Gradle-Läufen. Für eine ältere Basis ohne versionierte Ignore-Regel
trägt der Anlegebefehl den Cache im lokalen Git-Ausschluss des Klons ein. Ein Vollgate mit lokalem Cache setzt
die aktuellen Cache-Ausschlüsse in der Doku- und Architekturprüfung des Worktrees voraus.

```bash
bash tools/repo/worktree-add.sh ../open-iam-pruefung slice-pruefung main
```

In einem vorhandenen Klon oder Worktree bindet das [Bindeskript](../../tools/repo/bind-worktree-tools.sh) die
bereitgestellten Werkzeuge. Bei der Erstanlage übernimmt es aus einem angegebenen Quellcache den Abhängigkeitscache
und die gepinnte Gradle-Distribution. Locks und Cache-Bereinigungszustand bleiben beim Kopieren außen vor.
[Gradle-Doku zur Cache-Kopie](https://docs.gradle.org/current/userguide/dependency_caching.html#sec:ephemeral-ci-cache).

Das folgende Beispiel nutzt den Cache des vorbereiteten Checkouts `open-iam` neben diesem Checkout. Der Quellcache
ruht während des Kopierens. Die Umgebungsprüfung verwendet den bereitgestellten
d-check und prüft die Werkzeug- und Gradle-Versionen.

```bash
quelle="$(cd ../open-iam && pwd -P)"
bash tools/repo/bind-worktree-tools.sh "$HOME/.local/share/open-iam-tools" "$quelle/.cache-gradle"
mkdir -p .harness/state/bin
ln -s "$quelle/.harness/state/bin/d-check" .harness/state/bin/d-check
make environment-check-repo d-check-verify build-tools-verify
```

Bei einer vorhandenen externen Bindung dient `$(cd -P .harness/state/tools/gradle && pwd)` als Quellcache.
`tools/repo/gradle.sh` setzt das Gradle-User-Home auf `.cache-gradle/`. Der Cache ist in Git
und im Doku-Scan ignoriert. Beim Entfernen des Worktrees wird die lokale Ablage mit entfernt.

E2E-Targets laufen je Slice nacheinander. Verschiedene Slices dürfen erst nach dem Isolations- und
Parallelitätsnachweis je Target-Paar auf diesem Rechner gleichzeitig starten.
Die RAM-Limits einschließlich der Container gemeinsam reservieren und den verfügbaren RAM nach Reserve prüfen.
CPU-Limits je Scope und Dienst setzen und prüfen. Ihre Summe darf die Rechnerkapazität übersteigen.
Bei Engpässen CPU-Zeit und Drosselung je Scope und Dienst mit der Laufzeit vergleichen.
Wartezeit ab der ersten Startanfrage separat erfassen. Bei Wiederholungen derselben Anfrage zählt der erste Zeitpunkt.
Siehe [ADR-0239](../../docs/plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../docs/plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

### Embedded mit zwei Testprozessen

Der [lokale Runner](../plan/adr/belege/0241/embedded.py) ruft `make e2e-embedded` im Arbeitsbaum auf.
Er benötigt Linux mit cgroup v2, einen systemd-Benutzerdienst, Python 3, GNU timeout und Docker Compose.
Den Runner von der Wurzel des Arbeitsbaums aus unter einem eigenen Speicher- und CPU-Limit starten.

```bash
systemd-run --user --scope -p MemoryMax=256M -p CPUQuota=100% \
  timeout -k 60s 18000 python3 -IB docs/plan/adr/belege/0241/embedded.py auto --closure
```

Mit `--closure` laufen die Abschlussläufe eines Slice und einer Welle. Sie haben beim Warten Vorrang.
Für einen Vorlauf, auch den vor dem Review, entfällt `--closure`. Die Ausgabezeile `Profil` nennt den Grund
für die gewählte Betriebsart, die Limits und die Wartezeit. `Freigabe` bedeutet zwei Gruppen. `RAM`,
`keine Freigabe`, `Kontrolle` und `Kontrolle nach rotem Lauf` bedeuten eine. Hinter `keine Freigabe` stehen die
Abweichungen: Dateien, `target` für den Befehl des Targets, `parts` für die Grenzen, `cpu`, `ram` und `boot` für den
Rechner und seinen Start.

Zwei Gruppen reservieren 8 GiB, eine Gruppe 5,625 GiB. Mit der Reserve von 2 GiB genügen 10 GiB beziehungsweise
7,625 GiB verfügbarer RAM.

Die Zeitgrenze von 18000 Sekunden schließt die Wartezeit auf den Platz ein. Während des Wartens nennt der Runner in
einer Zeile `WARTEN` den Grund: zu wenig Speicher mit Bedarf und Bestand, den belegten Platz oder einen vorrangigen
Abschluss. Eine weitere Zeile erscheint, wenn der Grund wechselt. Exit 124 des Aufrufs meldet den Ablauf dieser
Grenze und belegt keinen roten Test. Dann das Protokoll lesen: Steht darin eine Zeile `Profil`, hatte der Lauf
begonnen, sonst wartete er noch. In beiden Fällen fehlt der Nachweis.
Den Lauf wiederholen, den Slice nicht an den Implementer zurückgeben.

Vor der ersten parallelen Nutzung am Rechner mit `qualify` anstelle
von `auto --closure` und derselben Zeitgrenze den Abbruch, die beiden Gruppen und die serielle Kontrolle
am selben sauberen Stand prüfen. Die Messdaten liegen unter `build/embedded-profile/`. Nach einer Freigabe
wählt `auto` die Gruppen nach verfügbarem RAM. Bei Platz für nur eine Gruppe, fehlendem Nachweis oder im
Modus `serial` laufen alle Klassen in einem Prozess. Die erste Gruppe verwendet den Projektnamen des
Laufnachweises, die zweite erhält den Zusatz `-g2`. Der direkte Aufruf von `make e2e-embedded` ohne Runner
arbeitet seriell. Die Messung unter `make durchstich-abdeckung` bleibt ein serieller Lauf.
Die Freigabe betrifft nur Gruppen innerhalb eines Targets. Für überlappende Aufrufe verschiedener Slices
gilt weiterhin der Nachweis für das Paar der benutzten Profile.
Die Startsperre behandelt nur Reservierungen mit dem Feld `"kind": "check"` als sonstige Prüfungen.
Eine fehlende Kennzeichnung sperrt die Überschneidung.

**Geltung der Freigabe.** Neue und geänderte Tests heben sie nicht auf. Sie gilt am Rechner für jeden Arbeitsbaum mit
gleichen Eingängen bis zum nächsten Systemstart. Eingänge sind die Dateien in `BOUND` des Runners, der Befehl des
Targets, die Grenzen und die Dateien des Quellsatzes `durchstich`, die einen Dienst starten oder die Gruppe
einrichten. Ändert sich einer davon, braucht es einen neuen Lauf mit `qualify`. Der Arbeitsbaum muss dafür
außerhalb von `stempel/` ohne Änderung sein. Dieser Freigabelauf ersetzt die vorige Freigabe, sobald er seinen
Platz gebucht hat, auch wenn er danach scheitert oder abbricht. Bis zur Buchung bleibt sie bestehen.
Er fährt in einem frischen Arbeitsbaum ohne `build/`, damit er auch den Speicher der vollständigen Übersetzung
misst. Vorher läuft dort kein `make build-fetch`, weil es übersetzt.

**Nach einem roten Lauf mit zwei Gruppen.** Die Freigabe erlischt sofort bei einer gemeinsam genutzten Ressource,
fremden Grenzen, einem überzähligen Dienst, unvollständigem Abbau oder Speicherabbruch. Bei jedem anderen Fehler,
etwa einem roten Test, bleibt sie, und der nächste Aufruf des Runners im selben Arbeitsbaum ist die Kontrolle:

1. Den Stand unverändert lassen und den Runner erneut aufrufen. Er läuft seriell und meldet
   `Kontrolle nach rotem Lauf`. Besteht die Kontrolle, trat der Fehler nur im Parallelbetrieb auf, und die Freigabe
   erlischt.
2. Danach geht der Slice nach
   [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2 an den Implementer
   zurück, auch wenn die Kontrolle besteht. Ihr Exit 0 ist kein Abschlussbeleg.

Eine rote oder abgebrochene Kontrolle bleibt offen. Ein geänderter Stand oder ein direkter Aufruf von
`make e2e-embedded` lässt sie entfallen. Ein Ende beim Warten, vor Beginn der Gruppen oder durch den Aufrufer
verändert die Freigabe nicht. Ausgenommen ist ein Freigabelauf mit `qualify` ab seiner Buchung.

## Targets

| Target | Wirkung | Netz |
|---|---|---|
| `make build-tools-verify` | vergleicht jedes Werkzeug aus `tools/repo/tool-pins.txt` und Gradle mit dem Pin; übernimmt das letzte grüne Ergebnis, solange sich nichts daran ändert ([Sensor](../../harness/sensors/environment-check.md#lokaler-stempel)); läuft vor jedem inhaltlichen Check | nein |
| `make a-check-verify` | verlangt das Image von a-check unter dem Digest aus `a-check.mk` und die dort gepinnte Version in der Ausgabe von `--version`; läuft vor jedem inhaltlichen Check, wenn der Aufruf `make architecture-check` oder `make architecture-fixtures` umfasst ([Sensor](../../harness/sensors/environment-check.md)) | nein |
| `make test` | übersetzt alle Artefakte samt Quellsätzen `integration` und fährt die Tests ohne Docker (`PATH` ohne `docker`, `DOCKER_HOST` ins Leere), übernimmt gestempelte (unten); Teil von `make gates` | nein |
| `make stempel-check` | Selbstprobe der Hash-Funktion, prüft jeden Stempel unter `stempel/`; mit `VOLLER_LAUF` auch den vollen Lauf der Integration am Commit; fährt vorher `make test` und `make architecture-fixtures`; Teil von `make gates` | nein |
| `make stempel-probe` | fährt in jedem Lauf die Kernprobe `tools/repo/stempel-kernprobe.sh` (Vergleich und roter Ausgang von `stempel.sh satz`), danach als drei Fixture-Sätze die Berichts- und Satz-Zweige von `tools/repo/stempel.sh` gegen gestellte Läufe in einem temporären Baum (Übernahme, Ablage, Vergleich der Stichprobe, Prüfung der Berichtsdateien), die Fälle des Rahmens der Integrationsstufe ([Beispiele](../../harness/sensors/integration-test.md#beispiele)) und die der lokalen Stempel von `make docs-check-host` und `make build-tools-verify` samt der Prüfung der Ausnahmen davor; ohne Docker; übernimmt bei passendem Stempel; Teil von `make gates` | nein |
| `make stempel-treiber` | richtet den Merge-Treiber für `stempel/` ein; Teil von `make hooks-install` | nein |
| `make vorabversion` | legt die BLF-Module des Commits mit BOM als [lokale Vorabversion](#lokale-vorabversion) ab; kein Gate ([Sensor](../../harness/sensors/vorabversion.md)) | nein |
| `make vorabversion-probe` | prüft die Ablage der Vorabversion an einem Klon des Commits und nutzt sie mit je einem Verbraucher in Gradle und Maven; kein Gate ([Sensor](../../harness/sensors/vorabversion.md)) | beim ersten Lauf |
| `make architecture-check` | prüft mit a-check, ohne Gradle, Importe, Textmuster und die Allowlists der Build-Dateien gegen `.a-check.yml`; Bericht unter `build/reports/architecture-check/`; Teil von `make gates` ([Sensor](../../harness/sensors/architecture-check.md)) | nein |
| `make architecture-fixtures` | fährt die Beispiele des Architektur-Gates in einem Lauf über eine Kopie des Arbeitsbaums und vergleicht die Befunde mit der erwarteten Menge; übernimmt bei passendem Stempel, fährt vorher `make test`; Teil von `make gates` ([Beispiele](../../harness/sensors/architecture-check.md#beispiele)) | nein |
| `make contract-test` | fährt nichts, er liest den Bericht der Testkit-Einheiten aus `make test` (Lauf oder Stempel, Datei `herkunft`); der Bericht trägt die Fälle der Driven Ports und die Szenarien von `BackgroundWorkPort`, `RecalculationJobPort`, `FrameworkLifecycle`, `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort`, `UndeterminedValuePort`, `ObjectCommandPort`, `ObjectQueryPort`, `ReidentificationPort`, `PseudonymizationRunPort` und `PolicyQueryPort` (`check`, `explain`, `objects`, `identities`, `checkModel`, `simulate`, dazu der Isolationsfall `ISO-10` für den aktiven Stand je Geltungsraum) aus `blf-testing` (gegen Testdoubles im Speicher; die Szenarien von `BusinessLogicRuntime` tragen im Bericht einen Teil-Vermerk: ohne die Gleichheitsauswahl nach einem pseudonymisierten Attribut, `PSEUDONYM_QUERY_UNSUPPORTED`, und ohne mehrere Werte des Mandantenclaims), dazu die Fälle von `open-iam-testing` (Modul der Fälle für die Ports von `open-iam-api`: `provisioning-target` (`TGT-CT`, soweit der Port sie trägt), `target-references` (`REF-CT`, `REF-CT-01` ohne Namen in anderer Schreibweise), `identity-source` (`SRC-CT`) und die Isolationsfälle `ISO-08` und `ISO-09` für Driving Adapter (`ISO-09` ohne das Ereignis `ISSUER_TENANT_REJECTED` und das Sammelereignis), dazu die Szenarien der Driving Ports `RoleCatalogPort` (`role-catalog`, `ROL-SC`), `RoleAssignmentPort` (`role-assignment`, `ASG-SC`), `AccessOfferPort` (`access-offer`, `OFR-SC`), `AccessGrantPort` (`access-grant`, `GRT-SC`), `DeputyPort` (`deputy`, `DEP-SC`), `SodExceptionPort` (`sod-exception`, `SOD-SC`), `AccessReportPort` (`access-report`, `RPT-SC`), `AccessRequestPort` (`access-request`, `ARQ-SC`), `RecertificationPort` (`recertification`, `REC-SC`), `ProvisioningOrderPort` (`provisioning-order`, `POR-SC`), `TargetMappingPort` (`target-mapping`, `MAP-SC`), `TargetAdoptionPort` (`target-adoption`, `ADP-SC`) und `InventoryPort` (`inventory`, `INV-SC`), je Port mit Teil-Vermerken, wo ein Szenario etwas nicht prüft (bei `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort`: was der Bericht je Fall für Gruppen mit Rest, Wiederanlauf, weitergehende Zeitsteuerung und atomare Fehlerfälle ausweist; was Selbstbenennung, Mehrnutzer- und Service-Account-Rechte, Funktionstrennung, `ROLE_IN_USE`, `ACCESS_OFFER_IN_USE`, die Zugriffsschranke, Ruheeinträge und den Weg über Objekt- und Relationsports verlangt, solange `open-iam-access` fehlt; was einen Code verlangt, den `ErrorCode` nicht führt, etwa `ACCESS_OFFER_INVALID`; bei `DeputyPort`, `SodExceptionPort` und `AccessReportPort`: Ablauf am Rand über `GOVERNANCE_DUE`, ausgelöste Zustandswechsel, ausgewählte Audit- und Outbox-Folgen, Ausnahmen und Beziehungen ohne Zugriffsdatensatz im Bericht; die Teil-Vermerke nennen weitere Auslöser, die Systemrolle, fehlende Berichtsfelder und nicht verfügbare Fehlercodes; die Szenarien prüfen den Anlegebeginn der Version, die sichtbaren Versionswechsel der Vertretung, die Existenzaussagen bei objektgebundenem und uneingeschränktem Lesen und ACCESS vor ROLE; die Version der abgelaufenen oder beendeten Ausnahme ist über den Konfliktbericht nicht lesbar; bei `AccessRequestPort` und `RecertificationPort`: was Audit, Ereignisse, die Zeitsteuerung der Fristen, die Ausführung genehmigter Anfragen, den Bestellkatalog, Anfragen auf Zugriffe und Sammelanfragen, den Start einer Kampagne mit `autoRevoke`, die Entscheidung in Vertretung mit wirksamer Vertretung und einen Code verlangt, den `ErrorCode` nicht führt, etwa `ACCESS_REQUEST_STATE_INVALID` oder `CAMPAIGN_INVALID` (Träger offen, siehe den Plan von `slice-199` §3); bei `ProvisioningOrderPort`, `TargetMappingPort` und `TargetAdoptionPort`: Audit, Ereignisse, Fehleinträge der Neuableitung, Systemkontext, nicht verfügbare Fehlercodes und Inhalte der Abbildung (`wave-005-iam`). Eigene Adapter stellen die Quelltypen mit `ProvisioningOrderTypeFixture` für die Typprüfung her. Die optionale `ProvisioningReleaseObservation` beobachtet den vollständigen Bestätigenden und unveränderte Zielbindung, Paarversion, Kennungen und Kontogrundfelder; die Teil-Vermerke von `InventoryPort` stehen unten bei „Bestandsaufnahme“); die übrigen Use-Case-Ports von `open-iam-api` führt der Lauf nicht; sein Bericht gilt auch ohne Fall) ; ein Bericht JSON und JUnit XML unter `build/reports/contract-test/` mit Port und Teil-Vermerk je Fall (die Berichte der Module liegen darunter in `blf-testing/` und `open-iam-testing/`), der schlechtere Zweig bestimmt den Exit 0, 1 oder 2; ein Modul ohne Fall ist kein Fehler, solange der Bericht in der Summe Fälle trägt, ein fehlender Bericht eines Moduls ist Exit 2 (Infrastruktur nicht erreichbar oder Frist des Adapters verstrichen: Exit 2; ein Timeout, den der Fall selbst hält: Exit 1); fährt vorher `make test` und endet mit Exit 1, wenn das Ergebnis einer Einheit nicht `PASS` ist, mit Exit 2, wenn `herkunft`, ein Bericht oder der Stempel zur Zeile fehlt oder nicht passt; Teil von `make gates` | nein |
| `make contract-test-probe` | probt die Exit-Zweige von `tools/repo/contract-test.sh` gegen gestellte Berichte und Stempel; kein Gate | nein |
| `make a-check-fetch` | holt das Image von a-check unter dem Digest aus `a-check.mk` | ja |
| `make build-fetch` | holt Gradle-Distribution, Plugins und Bibliotheken; übersetzt dabei, führt keinen Test aus | ja |
| `make build-checksums` | ergänzt die Prüfsummen nach geänderten Abhängigkeiten | ja |
| `make aufzeichnung-werte-check` | prüft die Listen wechselnder Werte der Aufzeichnung je Testklasse; Teil von `make gates` | nein |
| `make compose-pin-check` | prüft, dass jedes Image der versionierten Compose-Dateien per Digest gepinnt ist; Teil von `make gates` | nein |
| `make integration-test` | fährt nach `make test` und `make contract-test` die Integrations- und Generator-Einheiten der Adapter gegen ihre Testumgebung aus `src/integration/compose.yaml`, übernimmt gestempelte; `make integration-test-<Projekt>` je Adapter; eine freigegebene Einheit fährt allein Testklassen mit geändertem Eingang ([Auswahl](../../harness/sensors/klassenauswahl.md)); `VOLLER_LAUF=welle-closure`, `release-kandidat` oder `release` fährt alles; kein Gate ([Sensor](../../harness/sensors/integration-test.md)) | beim ersten Lauf |
| `make e2e-embedded` | fährt die E2E in einer oder zwei isolierten Gruppen der Referenzanwendung gegen PostgreSQL und separate TLS-Ablage aus Docker Compose, ohne die Fälle mit Keycloak; kein Gate ([Sensor](../../harness/sensors/durchstich.md)) | beim ersten Lauf |
| `make keycloak-e2e-embedded` | fährt die E2E gegen PostgreSQL und Keycloak aus Docker Compose in zwei Läufen: die Provisionierung (Tag `keycloak`), dann den ganzen Weg (Tag `ganzer-weg`); kein Gate | beim ersten Lauf |
| `make aufzeichnung-probe` | prüft die Aufzeichnung des Eingangs je Testklasse und ihre Vorschau an gestellten Testklassen. `OPENIAM_AUFZEICHNUNG=1 make integration-test` zeichnet auf, schreibt keinen Stempel und nennt ab dem zweiten Lauf je Testklasse, ob und warum sie laufen müsste. [Sensor](../../harness/sensors/aufzeichnung.md) | nein |
| `make durchstich-abdeckung` | fährt nach `make test` die Integrationseinheiten und E2E-Targets mit dem Agent von JaCoCo und berichtet je Modul Zeilen und Zweige dieser Läufe allein und vereinigt mit `make test`, ohne Schwelle; kein Gate ([Sensor](../../harness/sensors/durchstich-abdeckung.md)) | beim ersten Lauf |
| `make spec-abdeckung` | fährt `make test` und schreibt die [Matrix](spec-abdeckung.md) samt Integrationsnachweisen je geprüfter Einheit und die Fallliste. [Sensor](../../harness/sensors/spec-abdeckung.md) | nein |
| `make spec-abdeckung-selbsttest` | prüft `make spec-abdeckung` an gestellten Bäumen und mit Mutationen seines Skripts, ohne den Bestand zu lesen; Teil von `make gates` | nein |
| `make e2e-report` | fährt `make spec-abdeckung` und schreibt danach aus den Läufen der E2E-Targets auf demselben Commit je Lauf und Fall einen Bericht und die Matrix LH-FA → Szenario je Komposition unter `build/e2e-report/`; fährt keinen E2E-Fall; Exit 1 bei einem Befund, etwa einer Anforderung ohne bestandenes Szenario oder einem Fall mit `failure`, `skipped` oder ohne Szenario, Exit 2 bei fehlendem, abgebrochenem oder fremdem Lauf und bei einem Fall mit `error`; kein Gate ([Sensor](../../harness/sensors/e2e-report.md)) | nein |
| `make e2e-report-selbsttest` | hält in jedem Lauf die Liste der E2E-Läufe gegen `repo.mk` und die Tasks der Referenzanwendung, prüft danach `make e2e-report` an gestellten Läufen und mit Mutationen seines Skripts; übernimmt bei passendem Stempel; Teil von `make gates` | nein |

`make test` und jeder andere inhaltliche Check der Gate-Kette fahren zuerst die Werkzeugprüfungen.

Nach einem Pull, der Abhängigkeiten oder Pins ändert: `make build-fetch`, bei neuem JDK-Pin vorher `.viper.sh`.
`make test` übersetzt bei jedem Lauf, was sich geändert hat, und übernimmt Test-Tasks mit passendem Stempel (unten).

## Stempel der Test-Tasks

Jeder Test-Task eines Projekts mit Tests ist je JDK eine Einheit, Kennung `test-<artifactId>-jdk<n>`. Nach
beobachtetem `PASS` schreibt `make test` ihren Stempel nach `stempel/<Kennung>`: Format, Kennung, Hash der Eingänge,
`PASS`, bei einer gemessenen Einheit die Prüfsumme ihrer Messdatei (unten;
[Dateiaufbau](../../harness/sensors/stempel-check.md#dateiaufbau)).
Eingänge sind die Build-Dateien der Wurzel, `build-logic/`, `gradle/`, die Make-Dateien, `tools/repo/gradle.sh`,
`tools/repo/tool-pins.txt`, `tools/repo/stempel.sh` und die Verzeichnisse der Projekte, die Gradle in den
Klassenpfaden des Projekts nennt. Gleicht der Hash dem Stempel, übernimmt `make test` das Ergebnis, statt den Task zu
fahren. Nach einer Änderung allein unter `docs/` oder `spec/` fährt keine Einheit
([ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md)).

Die Ausgabe nennt je Einheit `gelaufen`, `stichprobe`, `uebernommen` oder `nicht stempelbar` mit Ergebnis und Hash und
am Ende die Zahl der übernommenen. Die Stempel, die ein Lauf schreibt, gehören in den Commit; von Hand schreibt sie
niemand (`AGENTS.md` §3.8). Einen Merge-Konflikt unter `stempel/` löst der Treiber, den `make hooks-install`
einrichtet: Die eigene Seite bleibt, und ein unpassender Stempel lässt die Einheit fahren.

Wer eine Einheit trotz passendem Stempel fahren will, ruft `make test STICHPROBE=<Kennung>[,<Kennung>]`; verlangt wird
das nirgends. Ein genannter Fixture-Satz fährt danach mit seinem Target. Ist die Einheit `PASS`, ändert der Lauf unter
`stempel/` nichts, sonst löscht er ihren Stempel und endet rot. Eine Kennung ohne passenden Stempel ist ein Fehler mit
Exit 2.

Die Einheiten `test-blf-testing-jdk<n>` und `test-open-iam-testing-jdk<n>` mit der JDK `default` aus
`gradle/jvm-targets.properties` tragen zum Stempel den Bericht von `make contract-test`:
`stempel/<Kennung>.bericht.json` und `stempel/<Kennung>.bericht.xml`. Der Test-Task schreibt ihn in sein
Arbeitsverzeichnis, der Lauf legt ihn nach `PASS` neben den Stempel, und bei einem Treffer übernimmt `make test` ihn
von dort. Ein Stempel ohne beide Dateien passt nicht, und die Einheit fährt. Nennt `STICHPROBE` die Einheit,
vergleicht der Lauf den frischen Bericht Byte für Byte mit dem abgelegten; weicht er ab, löscht der Lauf Stempel und
Berichtsdateien und endet rot. Scheitert Gradle, bleibt für eine gefahrene Einheit ein gültiger Altbeleg mit
anderem Hash bytegleich erhalten. Neue Belege entstehen nach erfolgreichem Testabschluss.
`make contract-test` liest aus `build/reports/contract-test/` die Datei `laufstatus` des aktuellen Testabschlusses.
Mit Status `0` liest es die Modulberichte und ihre jeweilige `herkunft` (Kennung, Entscheidung, Hash, Ergebnis) und
prüft beim Belegabgleich den Hash gegen den Stempel. Ein fehlgeschlagener Testabschluss ergibt Exit 1 und ein
fehlender oder ungültiger Status Exit 2. Beide Fälle bleiben ohne Summenbericht.

Je Projekt misst die Einheit auf seinem Übersetzungsziel (`default` aus `gradle/jvm-targets.properties` oder der
Eintrag des Projekts) die Abdeckung mit JaCoCo und legt nach `PASS` die Messdatei `stempel/<Kennung>.abdeckung` neben
den Stempel, der ihre Prüfsumme nennt; fehlt die Messdatei oder weicht ihre Prüfsumme ab, passt der Stempel nicht, und
die Einheit fährt. Die Messdatei gehört wie der Stempel in den Commit. Die frische Messung einer Stichprobe liegt allein
unter `build/stempel/abdeckung/`; dass sie von der abgelegten abweicht, ist kein Befund. `make coverage-check` wertet
die Messdateien des letzten Laufs aus, bei einer Stichprobe die frische, ohne Tests zu fahren
([Sensor](../../harness/sensors/coverage-check.md)).

Der Build übersetzt die Hauptquellen eines geänderten Projekts ganz, ohne Zustand einer früheren Übersetzung. Eine
benutzte und eine frische Arbeitskopie ergeben so dieselben Klassen, und `build/` muss vor einem Lauf niemand löschen.

Ein Test liest Dateien seines Projekts über den Klassenpfad, nie über einen relativen Pfad: Er läuft in einem leeren
Arbeitsverzeichnis außerhalb des Klons, mit `TZ=UTC` und `LANG=C.UTF-8`. Ein Test mit Testumgebung (Docker Compose,
Netz, laufender Dienst) gehört in einen eigenen Task wie `durchstichTest`, nie in `test`.

## Woher `make` die Werkzeuge nimmt

`tools/repo/gradle.sh` braucht dafür keine Umgebungsvariable außer `PATH`. `JAVA_HOME`, `GRADLE_USER_HOME` und
`VIPER_HOME` wirken nicht auf `make test`. Optionen an die JVM aus der Umgebung (`GRADLE_OPTS`, `JAVA_OPTS`,
`JAVA_TOOL_OPTIONS`, `JDK_JAVA_OPTIONS`, `_JAVA_OPTIONS`) entfernt das Skript.

| Was | Ort |
|---|---|
| Werkzeugverzeichnis | Ziel der Verknüpfung `.harness/state/tools` |
| JDKs | darin `jdk<n>-<version>`; Version aus `tools/repo/tool-pins.txt` |
| Gradle-User-Home (Distribution, Caches) | `.cache-gradle/` des Checkouts |
| Gradle selbst | Wrapper `gradlew`, Version und Prüfsumme in `gradle/wrapper/` |

`make test` startet keinen Daemon, der den Lauf überdauert, auch keinen Kotlin-Daemon. Die Bindung kann dieselben
bereitgestellten JDKs in vielen Checkouts verwenden. Jeder Checkout hält die veränderlichen Gradle-Daten in seinem
eigenen `.cache-gradle/`.

## Versionen und Prüfsummen

| Gegenstand | Version | Prüfsumme |
|---|---|---|
| JDKs | `tools/repo/tool-pins.txt` | ebenda |
| Gradle-Distribution | `gradle/wrapper/gradle-wrapper.properties` | ebenda (`distributionSha256Sum`) |
| Wrapper-JAR | wie die Distribution | `gradle/wrapper/gradle-wrapper.jar.sha256` |
| Kotlin, JUnit | `gradle/libs.versions.toml` | `gradle/verification-metadata.xml` |
| Transitive Abhängigkeiten, Plugins | folgen aus den Zeilen darüber | `gradle/verification-metadata.xml` |

Neue Abhängigkeit: Version in `gradle/libs.versions.toml` eintragen, im Modul verwenden, `make build-checksums`, die
neuen Prüfsummen mit dem Diff prüfen. Die erzeugten Prüfsummen belegen, was beim Erzeugen geladen wurde, nicht seine
Herkunft. `make build-checksums` ergänzt Einträge und entfernt keine.

## Artefakte

Jedes Artefakt der Modulmatrizen (`SPEC-107`, `SPEC-110`) ist ein Gradle-Projekt gleichen Namens, und sein
Verzeichnis heißt wie das Artefakt. Der Projektpfad ist `:<artifactId>`, unabhängig vom Verzeichnis. Gemeinsame
Konfiguration steht in `build-logic/`.

Die Verzeichnisse zeigen die Hauptrolle im Hexagon (`SPEC-279` Nr. 2,
[ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md)):

| Verzeichnis | Hauptrolle | Artefakte |
|---|---|---|
| `blf/domain/` | Kern: Domain-Modell | `blf-model` |
| `blf/ports/` | Kern: Port-Module | `blf-api`, `blf-provisioning-api` |
| `blf/core/` | Kern | `blf-rules`, `-engine`, `-process`, `-catalog`, `-security`, `-policy` |
| `blf/adapters/driving/` | Driving Adapter | OIDC, Spring Boot, Micronaut |
| `blf/adapters/driven/` | Driven Adapter | Persistenz, Ablage, Messaging, Temporal, Telemetrie |
| `blf/testing/` | Werkzeug außerhalb des Hexagons | `blf-testing` |
| `iam/testing/` | Werkzeug außerhalb des Hexagons | `open-iam-testing` |
| `iam/ports/` | Anwendungsschicht: Port-Modul | `open-iam-api` |
| `iam/domain/` | Anwendungsschicht: Domain-Modell | `open-iam-domain` |
| `iam/application/` | Anwendungsschicht | `open-iam-identity`, `-access`, `-governance`, `-provisioning` |
| `iam/types/` | Deklaration ohne Rolle im Hexagon | `open-iam-*-types` |
| `iam/adapters/driven/connectors/` | Driven Adapter | `open-iam-connector-*` |
| `iam/adapters/driven/sources/` | Driven Adapter | `open-iam-source-*` |
| `blf/bom/`, `iam/bom/` | ohne Laufzeitrolle | `blf-bom`, `open-iam-bom` |

Eine zweite Rolle eines Moduls (`SPEC-279` Nr. 2 b)) ist ein Paket darin, kein eigenes Verzeichnis.

Ein neues Artefakt braucht:

1. eine Zeile in `settings.gradle.kts`, in der Gruppe seiner Rolle;
2. dort ein Verzeichnis mit `build.gradle.kts`: Plugin `openiam.library` (JAR) oder `openiam.bom` und die Projektkanten.

Welche Kanten erlaubt sind, nennt die jeweilige Matrix. Kein Gate prüft sie.

## Lokale Vorabversion

Ein anderes Repository auf demselben Rechner baut gegen die BLF-Module eines Commits, ohne dass es ein Release gibt
(`SPEC-1015`).

**Ablegen**, in einem Checkout von Open IAM ohne offene Änderungen:

```bash
make vorabversion
```

Der Lauf arbeitet ohne Netz und nennt die Version, etwa `0.0.0-dev.<n>.g<sha>`, und ihr Verzeichnis
`~/.local/share/open-iam/vorabversionen/<version>/`. Einen anderen Ort nennt
`make vorabversion VORABVERSION_ABLAGE=<verzeichnis>`. Abgelegt sind `blf-bom` und jedes BLF-Modul mit Hauptquellen; die
übrigen Module nennt die Ausgabe. Eine vorhandene Version bleibt unverändert.

**Voraussetzungen des Verbrauchers:** eine JDK ab dem Übersetzungsziel der Module und für Kotlin mindestens die Version,
mit der sie übersetzt sind (`kotlin` in `gradle/libs.versions.toml`). Das Ziel steht in `gradle/jvm-targets.properties`:
`default` gilt für jedes Modul ohne eigene Zeile; ein einzelnes Modul kann dort ein höheres haben.

**Einbinden mit Gradle.** In `gradle.properties` steht die Version, `openIamVersion=<version>`, in
`settings.gradle.kts` das Repository, auf diese Gruppe beschränkt:

```kotlin
dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository {
                val version = providers.gradleProperty("openIamVersion").get()
                maven(uri("${System.getProperty("user.home")}/.local/share/open-iam/vorabversionen/$version"))
            }
            filter { includeGroup("io.github.pt9912.openiam") }
        }
        mavenCentral()
    }
}
```

In `build.gradle.kts` nennt allein das BOM die Version:

```kotlin
dependencies {
    implementation(platform("io.github.pt9912.openiam:blf-bom:${providers.gradleProperty("openIamVersion").get()}"))
    implementation("io.github.pt9912.openiam:blf-api")
    testImplementation("io.github.pt9912.openiam:blf-testing")
}
```

Prüft der Verbraucher Prüfsummen (`gradle/verification-metadata.xml`), nimmt er diese Gruppe als `trusted-artifacts` auf
oder trägt die Prüfsummen der gewählten Version ein.

**Einbinden mit Maven:**

```xml
<properties>
  <open-iam.version>VERSION</open-iam.version>
</properties>
<repositories>
  <repository>
    <id>open-iam-vorabversion</id>
    <url>file://${user.home}/.local/share/open-iam/vorabversionen/${open-iam.version}</url>
  </repository>
</repositories>
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.pt9912.openiam</groupId>
      <artifactId>blf-bom</artifactId>
      <version>${open-iam.version}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Die benötigten Module stehen danach ohne Version unter `<dependencies>`.

**Wechseln:** eine neue Version ablegen und die eine Versionsangabe ändern. Der Verbraucher nennt immer genau eine
Version, keine Spanne. **Entfernen:** das Verzeichnis der Version löschen; Maven behält eine Kopie unter
`~/.m2/repository/io/github/pt9912/openiam/`.

**Grenze:** Eine Vorabversion ist kein Release. Sie sagt keine Kompatibilität zu einer anderen Version zu, trägt weder
Signatur noch SBOM und gehört in keinen ausgelieferten Stand. Die Nachweise des Release ersetzt sie nicht.

`make vorabversion-probe` prüft Ablage und Einbindung am Commit `HEAD`
([Sensor](../../harness/sensors/vorabversion.md)).

## JDKs

`gradle/jvm-targets.properties` nennt die Test-JDKs, das Übersetzungsziel und die Ausnahmen je Artefakt
([ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md)); ein anderer Schlüssel bricht den Build.
Ein Artefakt wird für sein Ziel übersetzt und auf
jeder aufgeführten JDK ab diesem Ziel getestet (`test`, `testJdk<n>`).

## Tests

Tests liegen unter `src/test/kotlin` ihres Gradle-Projekts und laufen mit JUnit. Berichte stehen nach einem Lauf im
Projekt unter `build/reports/tests/`. `BuildNachweisTest` in `blf-api` hält fest, auf welcher JDK der Lauf steht und
für welche Version übersetzt ist.

Die Beispiele der Anleitung [Eine Anwendung aus dem Framework zusammensetzen](../user/komposition.md) liegen im
Testquellsatz der Referenzanwendung im Paket `beispiele`. Die Anleitung zeigt daraus wörtliche Ausschnitte. Ändern Sie
ein Beispiel, ziehen Sie den Ausschnitt im selben Commit nach; kein Lauf vergleicht beide.

Die Fälle zur Neuberechnung laufen in den Testeinheiten von `blf-engine` und `blf-testing`.
Die [Sensorbeschreibung](../../harness/sensors/test.md#testbindung-der-neuberechnung) nennt ihre Bindung.

`PostgresSchema.derive` nimmt die Snapshots der Typregistratur, den Classloader und die Artefaktnamen der Module
mit Schemaressourcen entgegen. Die Ressourcen liegen unter `META-INF/open-iam/schema/` und sind nach SPEC-470
geschrieben. `PostgresSchemaFile.toByteArray()` liefert die kanonische Datei. `persistenceSchemaDigest` ist ihr
SHA-256-Digest. Der Adapter liest dabei keine Datenbank und führt kein DDL aus. `make e2e-embedded` prüft die Datei
mit dem gepinnten Schema-Generator auf einer leeren PostgreSQL-Datenbank und prüft das Lesen, die Eindeutigkeit,
die Fremdschlüsselabweisung und die Indexwirkung für zwei Mandanten.

Der Test des Autorisierungsschritts in `blf-security` prüft die Ablehnung inaktiver Identitäten,
vorbehaltene Aktionen und die Zuteilung von Systemrollen pro Policy-Entscheidung. Bei Ausfall des `SystemRoleProvider`
prüft er die Abweisung vor der Policy und die Erholung beim nächsten Aufruf. Mit kontrollierter monotoner Uhr erfasst
ein Test das an den Warteaufruf übergebene Budget von genau 1.000 ms. Ein weiterer Test beobachtet die Abweisung
des blockierenden Providers innerhalb von fünf Sekunden und seine Unterbrechung. Fehler aus Lesesicht und Policy
werden ebenfalls geprüft.
Der Konstruktor von `DefaultAuthorizationStep` nimmt optional einen `SystemRoleProvider` als fünftes Argument an.
Der Vier-Argument-Aufruf bindet keinen Provider.

`StoredAuditVerifierTest`, `AuditPruefoperationTest` und `AuditIssuerKeyRecordTest` in `blf-testing` prüfen die
Befunde, Grenzen und Rangfolge der Kettenprüfung und den Ausstellerleser aus `blf-security` über der Kette im Speicher;
`StoredAuditVerifierTest` bindet dazu die Vertragsfälle der Betreiberprüfung an `StoredAuditVerifier`. Ihr Aufbau
`AuditPruefBestand` liegt über den Fakes, die die Vertragsfälle von `UnitOfWork`, `AuditLog`, `AuditChainStore`,
`TenantRegistry` und `AuditKeyProvider` (`MemoryAuditKeys`) bestehen. Er ändert und entfernt Glieder, setzt den
Kettenkopf und ersetzt Prüfpunkte an `AuditLog` vorbei im Bestand; beschädigte Glieder und Prüfpunkte markiert er allein
in einer Lesesicht.
`AuditPruefLesebildIntegrationTest` prüft, wie PostgreSQL beschädigte Glieder und Prüfpunkte, eine nicht lesbare Kette
und die Rohformen der Governance liefert.

`OperatorBindingAdoptionTest`, `OperatorBindingOperationsTest`, `PseudonymKeyStoreTest`, `PseudonymSiegelTest`,
`PseudonymSchluesselstandTest`, `TenantAllowlistCatalogTest`, `RulePackageRejectionTest` und
`RuleActivationRejectionTest` in `blf-testing` prüfen die Übernahme der Betreiberbindung mit Zugang zur Zielbindung,
auch bei nicht aktivem Mandanten, Budget und Wiederholung, Quellprofil, Wechsel einer Erklärung, Entfernen je Ziel,
Löschlauf und Restore, Schlüsselbestand und Siegel, die Freigeberliste und die Abweisungen von Empfang
und Aktivierung eines Regelpakets. Ihr Aufbau `SatzWelt` und
`KatalogWelt` liegt über den Fakes, die die Vertragsfälle von `UnitOfWork`, `RecordStore`, `TenantRegistry`,
`CounterStore`, `AuditLog`, `AuditChainStore`, `RecalculationStore` und `PseudonymKeyProvider` bestehen; der
Satzspeicher bedient die deklarierten Tabellen von `blf-security` und `blf-catalog`. Wie `Basiskomposition` diese Teile
verdrahtet, prüft `make e2e-embedded`.

`ModellKatalogTest` in `blf-testing` prüft Modellpakete im Katalog mit `TenantModelPolicy` als Compiler: Prüfung beim
Einreichen, Integrität und Geltungsraum beim Laden samt Audit `LOADED`, die Reihenfolge der Abweisungen bei der
Aktivierung. Ihr Aufbau `ModellWelt` liegt über `SatzWelt` mit `RulePackageCatalog`, `TenantAllowlist`, `SchemaQuery`
und `ObjectComponent`. Wie `BlfModelComposition` diese Teile verdrahtet, prüft `make e2e-embedded`; was sie bietet,
steht unter [Modelle der Messprofile](../referenzanwendung/messprofile.md).

`RecalculationSchedulerTest`, `RecalculationTest`, `RecalculationCatchupTest` und `InitialCalculationProofTest` in
`blf-engine` prüfen
Auftragsursachen und offene Eingaben, fällige Änderungen über mehrere Gruppen sowie den Nachweis der Erstbestimmung.

`RecalculationCatchupTest`, `BrokerMessageIntakeTest`, `ModelRecalculationTest`, `EmbeddedRelationCommandTest`,
`RecalculationAuthorsTest`, `ProcessWorkTest` und `ProcessInstanceQueriesTest` in `blf-testing` prüfen Nachholen
offener Neuberechnungen, Brokereingang, Anlagenachweis, Objektbefehl mit eingebetteter Relation, Urheber beim
Rückschreiben, Arbeit des Prozesskerns und die Lesesicht der Prozessinstanzen. Ihr Aufbau `EngineWorld`,
`MutationRightsWorld` und `ProcessWorld` liegt über den Fakes, die die Vertragsfälle bestehen, darunter
`MemoryRecordStore` über den Tabellen von `blf-process`. Wie `Basiskomposition` und `BlfModelComposition` diese Teile
verdrahten, mit Frist und Gruppengröße des Nachholens und der Lesesicht ohne Audit, prüft `make e2e-embedded`.

`AccessSourcesContractTest` und `RoleResponsibilitiesTest` in `open-iam-access` fahren die ISO-01-Kataloge der
Rollen- und der Vormerkungsquelle und die Abweisung nicht kanonischer Owner-Paare über den Test-Fixtures von
`blf-testing`: `MemoryRecordStore` über der Schemaressource des Moduls, `MemoryObjectStore` und `MemoryUnitOfWork`.
`AccessMemory` zählt jeden Aufruf der Quelle an `RecordStore` und `ObjectStoreReads` für die Abweisung vor dem
Datenzugriff. Den Weg über die Komposition und PostgreSQL prüft `make e2e-embedded`.

Die Modelltests liegen im internen Testprojekt `:blf-model-tests` unter `blf/testing/blf-model-tests/`.
`make test` führt seine Tests für die JDK-Matrix aus. Das Projekt bindet `:blf-model` im Testquellsatz ein.
Die Gradle-Konfiguration verlangt einen leeren Hauptquellsatz und weist Projektabhängigkeiten auf
`:blf-model-tests` ab. `:blf-model` ist das veröffentlichte Modell-Artefakt.

`BGW-SC-01`, `BGW-SC-02` und `BGW-SC-05` beobachten für `ISSUER_REJECTION_SUMMARY` den leeren Bestand,
die Gruppe mit Rest und die Scope-Abweisung. Jede Einheit ist eine fällige Zählerzeile der Installation.
Der Testkit-Aufbau gibt die Gruppengröße für `EVENT_CAUSES_CLEANUP_BATCH_SIZE` an.

Die Szenarien `OCP-SC` und `OQP-SC` prüfen für Objekte und Relationen die Form- und Berechtigungsreihenfolge,
Existenzaussagen, Seitengröße und Folgecursor anhand lesbarer Relationen. Beide expliziten Löschpfade prüfen
die Ziel-Lesbarkeit auch bei gleichzeitig fehlendem Löschrecht. Der Textvergleich verdeckter Existenz unterscheidet
Anfragekennungen von zusätzlichen Angaben zur Relation. `PERS-CT-04` prüft beide Enden einer
Relation im Speicher. `ISO-01` prüft `bySource` und `byTarget` ab einer unbelegten Kennung. Die Entscheidungen
tatsächlich ausgewerteter Regelpakete bei `delete` sind ein Teil-Vermerk des Objekt-Vertragsberichts und folgen der
produktiven Regelumsetzung.

Die Audit-Szenarien in `blf-testing` registrieren `audit-query` (`AUQ-SC`), `audit-verifier` (`AVR-SC`),
`audit-retention` (`ART-SC`), `issuer-rejection` (`IRP-SC`) und `issuer-key-record` (`IKR-SC`). Der Adapter verbindet
pro Szenario den jeweiligen öffentlichen Driving Port mit `AuditQueryFixture`, `FixtureAuditVerifier`,
`FixtureAuditRetention`, `IssuerRejectionFixture` oder `IssuerKeyRecordFixture`. Die Fixtures richten Policy,
Prüfdaten, Zeit und Fehler für die beteiligten Pfade ein und lesen die gespeicherte Kette unabhängig vom Driving Port.
`AuditRecordFixture` hält hierfür Archivlage und Commit-Zeitpunkt getrennt vom Zeitpunkt des Audit-Ereignisses.
`AuditQueryFixture.queryReadCount` zählt Zugriffe des Ports auf die Kette unabhängig von der Fixture-Einrichtung.
Für den Feldschutz gibt die Fixture den Policy-Ausfall mit `FAILED_UNAVAILABLE` oder `FAILED_LIMIT_EXCEEDED` vor.
Bei Aufbewahrung und Abweisungsstatistik weisen Teil-Vermerke die noch nicht geprüften Zusatznutzlasten aus.


`PolicyContract` vergleicht in `ISO-01` die vollständigen `DENY`-Antworten für fremde und unbekannte Objekte.
Mit `PolicyModelPlacement` als optionaler Facette von `PolicyDeterminations` richtet der Adapter für beide
Mandanten unterschiedliche Stände ein. `placeModel` stellt dafür den Stand bereit, unter dem die Festlegungen
ausgewertet werden. Ohne die Facette weist der Bericht die Prüfgrenze für die Herkunft des Modellstands aus.

Vor jedem Fall legt `PolicyContract.run` über `ObjectSeed` in beiden Mandanten die Identität der Anfragen an, als
Objekt des Typs `identity` mit der `identityId` als Kennung. Für reguläre Objektfragen legt der Lauf außerdem die
beiden Standardobjekte des Prüftyps an. Der Vertragsbericht ordnet die Ausführung desselben Policy-Katalogs je Fall
`memory` und `blf-policy` zu. `POL-CT-24` und `POL-CT-25` verlangen `DENY` mit
derselben Entscheidung für eine Identität bzw. ein Ziel von `relation.*`, das allein der andere Mandant oder keiner
führt. `POL-CT-26` verlangt für ein Attribut ohne Festlegung `ALLOW` oder `HIDE` und mit `explicit` `HIDE`.
Die Relationsart der Fälle verbindet Objekte desselben Typs; ihr Ziel ist ein Objekt vom Typ der Ressource, der
zugleich der Zieltyp der Relationsart ist. Ein Objekt anderen Typs mit derselben Kennung zählt nicht als vorhanden.

Die Fälle für Rollen und Zugriffe lesen Audit und ungesendete Outbox aus `AccessFixture`. `ASG-SC-08` und
`GRT-SC-06` führen `ASSIGNMENT_DUE` mit gesetzter Uhr aus und prüfen Zustand, Version, physische Relation und
die Folgen der Übergänge. `GRT-SC-02` prüft den Entzug in einem zweiten Mandanten. `GRT-SC-03` prüft
`relation.delete` mit einer Erlaubnis an der vollständigen Relation aus Quelle, Art und Ziel.

`ROL-SC-15` beobachtet die ausstehenden Rollenaufträge mit `FixtureReads.pendingRoleRecalculationJobs()`.
Er vergleicht die Urheber einer freigegebenen Berechtigungsänderung, beobachtet eine reine Metadatenfreigabe
und prüft `ROLE_RECALCULATION` im richtigen Mandanten samt Wiederaufruf. Gleiche Auftragssichten bleiben als
einzelne Listeneinträge lesbar.

Die Fälle `DEP-SC` und `SOD-SC` erhalten je Fall den Adapter-Port, eine zusammengesetzte
`GovernanceChangeFixture` und den `IamBackgroundWorkPort` desselben Aufbaus. `setNow` stellt nur die Uhr.
Der Fall ruft `GOVERNANCE_DUE` selbst auf. Die Fixture löst Lebenszyklus und Vorgesetztenwechsel über
die Identitätsverwaltung aus und liest Audit, Outbox und Datenstand. `AccessReportFixture` erstellt eine
bestehende Angebotsbeziehung über den Relationsport und genehmigt die Ausnahme für den Aufbau des Berichts.

Die Fälle `ARQ-SC` und `REC-SC` im Bericht von `make contract-test` nutzen `GovernanceFixture`. Der frische Aufbau
verwendet 14 Tage für `ACCESS_REQUEST_PERIOD` und hält die Zeitsteuerung und den Ausführungs-Worker während der Fälle
an. `setNow` steuert die Port-Prüfung. Bei Rezertifizierung darf ein Principal allein mit `recertification.approve`
die Kampagne über `get` lesen. Der Zugriff auf den Bericht erfordert eine dafür geltende Berechtigung.

`FixtureRights.allow(actor, action, on)` bindet die Erlaubnis an `ResourceRef.Object`, `ResourceRef.Relation` oder
`ResourceRef.CampaignProposal`. `REC-SC-02` verwendet den Vorschlag. Die Fixture vergleicht alle vorgeschlagenen
Prüfer-Verknüpfungen aus `identityId` und `dormant` einschließlich ihrer Häufigkeiten, unabhängig von der Reihenfolge.
Bei dieser Frage fehlen `call` und `principalType`. `assumed` enthält die vorgesehene Verknüpfung des geprüften
Principals zur Kampagne. `reset` entfernt die Erlaubnisse.

Die Szenarien `RJP-SC` prüfen verworfene Neuberechnungsaufträge über die Liste von `RecalculationJobPort`:
seitenweise ohne Statusfilter, mit `status = DISCARDED`, kombiniert mit `objectId` und nach `discard`.
Im Testdouble erzeugt `RecalculationJobFixture.seed` Aufträge mit diesem Zustand. Die Listenfälle prüfen auch
Mandantengrenze und beide Rechte am Objekt. Eine Gegenprobe liefert nach erfolgreichem `discard` den alten
Port-Status, während `statusOf` den Wechsel anzeigt.

Die Ausfalltabelle in `SPEC-087` benennt die Adapteraufrufe, bei denen ein `java.lang.Error` im
Vertragsbericht zu `ERROR` führt. Erwartete Ausnahmen werden nach dem jeweiligen Vertrag geprüft.
Erfolg trotz eingespieltem Ausfall und verletzte Aussagen ergeben `FAIL`. In gemischten Fällen folgt
die fachliche Abweisung weiterhin ihrem eigenen Orakel.

Die Archiv-Portfälle in `make contract-test` prüfen UUID-Text des Löschprotokolls und die UTF-8-Ordnung der
Vermerke, jeweils auch über Cursor-Grenzen. Bei Vermerken bleiben kanonisch äquivalente Schreibungen getrennt.
Bei derselben Kennung ordnen `CLEAR` vor `SET` und bei gleicher Operation der Nutzlast-Digest.

Für `ReidentificationPort` führt der Bericht die Adapter `memory` und `core`. Die Fixture stellt zwei Objekte
desselben Typs mit unterschiedlichen Werten für `email` und `phone` bereit. Das stabile Attribut heißt `nationalId`.
Mit `ReidentificationUnboundAssignments` bereitet sie über `assign` die Zuordnungen vor der Einbindung vor.
Mit `ReidentificationObjectRights.readOnlyAt` ersetzt sie das Leserecht durch das am gewählten Objekt.
Nach dem Löschen genügt weder das frühere Recht noch das an einem anderen Objekt für eine neue oder wiederholte
Anforderung. Beide Schnittstellen sind optional. Fehlt eine, nennt der Bericht den ausgelassenen Teil.

Die Rückführungsfälle stellen die Uhr mit `ReidentificationFixture.advance` auch zurück. Sie beobachten, dass
vor der Fristprüfung abgewiesene Aufrufe den Ablauf nicht feststellen. Ein berechtigt festgestelltes
`EXPIRED` bleibt beim Zurückstellen der Uhr bestehen.

Die Rückführungsfälle unterscheiden das erlaubte `REJECT` von der Vier-Augen-Regel für `APPROVE` und lesen beide
Actor-Records ohne Identitätsverwaltung. `PSEUDO-E2E-006.16` prüft den Ausfall von Provider und Tresor bei
freigegebener, offener und verbrauchter Rückführungsanfrage. Die optionale Fixture-Lesesicht zählt die Aufrufe
beider Backends. Der Bericht weist die fehlende Beobachtung bei Bestandsfixtures ohne diese Lesesicht aus.

Der Rückführungsfall `PSEUDO-E2E-006.20` prüft den fehlenden Mandanten im READY-Zustand vor den weiteren
Prüfungen. Die optionale Fixture-Lesesicht zählt auch erfolglose Zugriffe auf Principal-Zuordnungen.
Der Zähler bleibt bei fehlendem Mandanten unverändert und steigt beim berechtigten Kontrollaufruf.
Der Fall prüft die Fehlercodes und Freigaben auch ohne Lesesicht. Der Bericht weist dann die
fehlende Beobachtung der Zugriffe aus. Bei einer vorhandenen
Principal-Zeile geht die Prüfung der genannten Identität dem Zustand des zugeordneten Datensatzes voraus.
Passende und fehlende Angaben werden auch mit einer fehlenden oder inaktiven zugeordneten Identität geprüft.
Der echte Verwaltungspfad gehört zur Mandantenverwaltung.

Die Wiederholungsfälle im Bericht von `make contract-test` prüfen `commandId` an `ReidentificationPort` und
`PseudonymizationRunPort` bei gesperrtem Mandanten und an der Rückführung nach dem Löschen des Objekts. Beide Ports
werden vor, genau am und nach dem Aufbewahrungsende geprüft. Ein Formfehler an `request`, `decide` oder `resume`
ergibt nach den Kontextprüfungen auch ohne fachliche Berechtigung `SCHEMA_VALIDATION_FAILED`.
Beide Testkit-Fixtures in `blf-testing` erweitern `TenantStateFixture`. Der Adapter
stellt mit `setTenantState` den Mandanten auf `ACTIVE`, `SUSPENDED`, `DELETION_PENDING` oder `DELETED`. Die
`ReidentificationFixture` löscht das Fixture-Objekt mit `deleteObject`. Beide Fixtures stellen die Uhr mit `advance`
vor und liefern die konfigurierte Aufbewahrungsdauer mit `commandIdRetention`. Die Szenarien erhalten jeweils einen
frischen Aufbau. Der Aufbau des Laufports hält den Worker während der Szenarien an, damit `PENDING` nach `resume`
lesbar bleibt.

Die Szenarien `ALW-SC` unterscheiden den leeren Stand mit Version 0, den ersten mit Version 1 und Folgestände.
Sie verwenden kanonisch kodierte Ed25519- und P-256-Schlüssel und prüfen Form, Algorithmus und Kurve getrennt.
Ein simulierter Fehlschreiber meldet `PERSISTENCE_UNAVAILABLE` und lässt Stand und Audit intakt. Die erfolgreiche
Wiederholung übernimmt die beantragte Liste und erfasst die hinzugefügte Schlüsselkennung.
`AllowlistInstallationFixture` stellt zusätzlich fehlende, ungültige und gültige `INSTALLATION_ID` in einem frischen
Aufbau her. Damit prüft `ALW-SC-09` den Vorrang des Konfigurationsfehlers und die Audit-Kennung der Installation.
`ALW-SC-05` und `ALW-SC-06` prüfen den Urheber im Ereignis für den Mandanten und die Installation, wenn `changedBy` den
Aussteller `system` oder einen Principal nennt, `ALW-SC-06` auch die Abweisung eines Nichtzeichens in `keyId` und in
`principal`. Den Logeintrag sieht der Vertrag nicht; ihn hält `TenantAllowlistInputTest`.
`AllowlistKernelContractTest` in `blf-testing` fährt dieselben Szenarien gegen `TenantAllowlist` in `blf-catalog`;
dessen Aufbau liegt über `SatzWelt`.

Die Szenarien `OBP-SC` prüfen gleiche Bindungen je `bindingId` bei vertauschter Listenreihenfolge, die Form der
CSV- und Netzquellen einschließlich der HTTPS-Form von SuccessFactors. Nennt eine Kennung mehrere wirksame Ziele,
werden alle entfernt. Die Menge entfernter Kennungen des Audit-Ereignisses enthält genau diese Kennung.
Beim Fehlschreiber bleiben vorhandene
Belegungen erhalten und die beantragten Belegungen frei. `OperatorBindingSourceFixture` registriert zusätzlich
eigene lokale und netzgebundene Quellenprofile für `OBP-SC-04`. Die Identität eines unter einer reservierten Kennung
registrierten Adapters ist über `apply` nicht sichtbar (SPEC-358 Nr. 1).
`OBP-SC-07` und `OBP-SC-08` prüfen, dass das Entfernen eines Ziels ohne `changedBy` samt der übrigen Liste abgewiesen
wird und mit Principal gelingt. `OBP-SC-07` prüft außerdem den Urheber im Ereignis, wenn `changedBy` den Aussteller
`system` oder einen Principal nennt. Den Logeintrag sieht der Vertrag nicht; ihn hält `OperatorBindingActorTest`.

Der Bericht nennt Fälle ohne diese optionalen Aufbauten. Den produktiven Aufbau, Aktivierungen und Quellen- oder
Zielläufe nach Schreibfehlern sowie konkurrierende Übernahmen prüft die Anbindung in
[`wave-004-kern`](../plan/planning/in-progress/roadmap.md#nächste-wellen).

Die Szenarien `BLR-SC` stellen gleichzeitig mögliche Fehler getrennt und überlappend her. `NOT_INITIALIZED`
geht dem Mandantenfehler voraus. Bei Auswertung und Validierung folgen dem Recht die Schemaversion und
die Existenzprüfung. Eine objektbezogene Erlaubnis ergibt bei fehlender Kennung `ACCESS_DENIED`. Mit der optionalen
`RuntimeTypeReadFixture` stellt der Test `ALL_OF_TYPE` und beobachtet `OBJECT_NOT_FOUND` sowie den Vorrang der
Schemaversion bei nicht vorhandener Kennung. Die Gleichheitsauswahl prüft `OTHER` nach Recht und vor Index.
Die Auswertung nennt Regelkennungen und Wirkungen in Paketfolge. Sie unterscheidet eine formungültige Kennung von
einem nie aktivierten Stand und liefert Abweisungen bei Simulation. Die Validierung liefert leere `decisions`.
Gibt ein Adapter beim Auswerten eines gespeicherten Zustands ohne Simulation Abweisungen zurück, schlägt genau
`BLR-SC-06` fehl. Dieses Orakel trägt `OWN-ADAPTER-02` im isolierten Beispielprojekt.

`UVP-SC` vergleicht UUIDs vorzeichenlos und Attributkennungen nach ihren UTF-8-Bytes. Der Cursor folgt allein aus
einem gelieferten Eintrag mit lesbarem Nachfolger. Beide Cursorteile werden geprüft. Die Tests unterscheiden
`calculated.value.read` und `calculated.value.confirm` mit der zusätzlichen Policy-Lesbarkeit. Derselbe Principal
bestätigt und wiederholt mit der Bestätigungsaktion. Die produktive Anbindung in
[`wave-004-kern`](../plan/planning/in-progress/roadmap.md#nächste-wellen) trägt die Initialisierung, weitere
Mandantenzustände, getrennte Policy-Entscheide für Objekt und Attribut und den bestätigenden Principal im
`CALCULATION_CONFIRMATION`-Audit. Die Fixture liest Attribut und Regelstand.

Die Pseudonymisierungsfälle `OCP-SC-17` bis `OCP-SC-26` lesen die Wirkung über Objekt- und Relationsports.
`ObjectPseudonymFixture` erweitert den Aufbau von `ObjectCommandScenarios.run` um gezielte Fehler von
Provider- oder Tresor-Aufrufen und doppelte Suchschlüssel. Bei einem konkurrierenden Eintrag liefert die Fixture
dessen erwartete Tokenform. `vaultFindCalls` zählt alle Suchaufrufe und belegt, dass eine Abweisung an der
Siegelzeile der Tresorsuche zuvorkommt. Der Bericht weist fehlende Fehlersteuerung oder Tresorbeobachtung aus.
Die Fixture bindet am Port mindestens zwei `MutationGuard`, die jede Änderung zulassen. `guardedChanges` nennt je
Wächter die Änderungen, die er erhielt, `comparePseudonyms` schaltet den Vergleich des Klartexts mit der gespeicherten
Form ein und aus.
Der Speicherbeleg prüft die Siegelzeile und das verbrauchte Providerbudget nach einem Abbruch. Persistierte
Tresoreinträge in der Produkttransaktion, Audit, Ereignis und Log gehören zu `PSEUDO-E2E-011`.
`ObjectPortKernelContractTest` fährt dieselben Fälle gegen den Kern mit gebundener Formbildung aus `blf-security`.

`LifecycleScenarios.runWithParticipants(adapterId) { ... }` führt unter `framework-lifecycle` die Basis- und
Teilnahmeszenarien aus. Die Factory liefert je Fall ein frisches `LifecycleParticipationSubject` mit dem
`FrameworkLifecycle`, der Basis-Fixture und einer `LifecycleParticipationFixture`. Deren `bind` übergibt die
Teilnehmer ausdrücklich an die Testkomposition. Die Fixture stellt Mandanten und Ablage bereit, beobachtet die
gebundenen Verträge, liest die festgeschriebenen Effekte über `readEffects` und kontrolliert Haltepunkte vor
Start- und Stoppsignal. Der bisherige Einstieg
`LifecycleScenarios.run` führt die Basisszenarien aus. `make contract-test` erfasst den vollständigen Katalog.

Die Referenzanwendung (`referenzanwendung/`, kein Artefakt) trägt die E2E im Quellsatz `src/durchstich/kotlin`.
`make e2e-embedded` startet PostgreSQL aus `referenzanwendung/compose.yaml` je Gruppe separat, mit einem
vom Host vergebenen Port an `127.0.0.1`, fährt die Fälle ohne die Tags `keycloak` und `ganzer-weg` und entfernt die
Umgebung danach. Das Image holt Docker beim ersten Lauf, den JDBC-Treiber `make build-fetch`; danach laufen die E2E
ohne Netz. `make test` übersetzt sie,
führt sie aber nicht aus. Die Archivfälle starten über `referenzanwendung/compose-archive.yaml` eine zweite Instanz
mit eigenem Volume. Der Lauf erzeugt dafür Testzertifikate und getrennte Rollenzugänge und leitet das Archivschema
aus der Adapterressource ab. Bei der Einrichtung spielt die Eigentümerrolle dieses Schema ein. Der Adapter löst
Zugangsdaten für die Schreib- und Bereinigungsrolle getrennt auf und prüft das Serverzertifikat.

Ihr eigenes Regelpaket liefert die Referenzanwendung unter `src/main/resources/regelpakete/` als Datei nach SPEC-463.
Die E2E übergeben und aktivieren es je Mandant über `RuleCatalogPort`; der Worker der Neuberechnung läuft je
Instanz der Komposition (`Basiskomposition.worker`), gestartet vom Aufrufer. Den Freigabenachweis unterschreibt eine
`Freigabe` mit zwei Ed25519-Schlüsseln, die der Testlauf im Speicher erzeugt. Die E2E und die
Messsteuerung übergeben die öffentlichen Schlüssel nach Mandantenanlage über `Basiskomposition.allowlistPort`.
Replikate lesen den übernommenen Stand und die versionierte Schlüsselhistorie aus derselben Datenbank.

`make keycloak-e2e-embedded` startet dazu Keycloak aus `referenzanwendung/compose-keycloak.yaml` (Realm-Import aus
`referenzanwendung/keycloak/`) und fährt im ersten Lauf die Tests mit dem Tag `keycloak`. Ein Test hält Keycloak mit
`docker compose pause` an und setzt es fort. Je Lauf erzeugt das Skript das Client-Geheimnis der technischen Identität,
das Kennwort des Keystores und ein selbstsigniertes Zertifikat für `127.0.0.1`; Keycloak spricht allein HTTPS, und der
Test vertraut allein diesem Zertifikat. Das Geheimnis setzt Keycloak über einen Platzhalter im Realm-Import ein, der
Test erhält es aus der Umgebung; im Repo steht es nicht. Die Komposition erhält Zugangsdaten über den Port
`SecretProvider`, nie als Wert in ihrer Konfiguration. Den Provider speist eine Datei des Laufs
(`DateiSecretProvider`, Art `CLIENT_CREDENTIALS`): Das Skript legt sie im Verzeichnis des Laufs außerhalb des
Arbeitsbaums ab und entfernt sie am Ende; ihren Pfad erhält der Test als Eigenschaft `openiam.keycloak.secretFile`.
Ohne Provider endet der Bau der Komposition mit `PORT_NOT_CONFIGURED`, sobald ein Ziel eine Referenz nennt.

Der zweite Lauf von `make keycloak-e2e-embedded` startet eine neue Umgebung derselben Form mit demselben Skript und
fährt den Test mit dem Tag `ganzer-weg`: Identität anlegen, Anzeigenamen neu rechnen, Rolle über Prozess und
Zuweisungsschranke zuweisen, in Keycloak provisionieren und zurücklesen, nach einer Änderung der Abteilung wieder
entziehen; am Ende rechnet er die Audit-Kette des Mandanten nach. Neuberechnung, Prozess und Provisionierung laufen
nebeneinander in der JVM des Tests, der auf Zustände in der Datenbank wartet.

### Bestandsaufnahme

Die `INV-SC`-Szenarien verwenden `InventorySubject` mit dem Driving Port und `InventoryFixture`. Die Fixture stellt
freigegebene Abbildungen, Zielkonten, gespeicherte Läufe, Berichte und Ausnehmungen bereit. Über dieselbe Fixture lesen
die Fälle die Läufe, unveränderte Zielkonten, die Zuordnungen samt Änderungsposten, Aufträgen und Sollversionen
sowie das Audit. Die Vorschau variiert Kontostand, vier Versionen und Solländerungen getrennt. Die Liste vergleicht
den berechtigten Abruf und die Abweisung desselben Ziels mit Ausnehmen- oder Aufheben-Recht. Den
angeforderten Lauf und neue Ausnehmungen erzeugen die Operationen des Ports.

Die Teil-Vermerke führen die produktiven Nachweise bei der Umsetzung von `open-iam-provisioning` in
[`wave-005-iam`](../plan/planning/in-progress/roadmap.md).
`request` und `report` belegen keine Connector-Seiten, Wiederanläufe, Replikatrennen, Klassifizierung, Maskierung
beim Speichern oder den atomaren Berichtstausch. Die Vorschau und Bestätigung prüfen kein Ablösen, keine
zielabhängige Normalisierung oder Pseudonymisierung, keine Genehmigungspflicht bereits zugeteilter Rollen, keinen
Rechtezähler und keine physische Transaktion. Der Nachweis des Ausnehmungsstands im Vorschau-Digest folgt, sobald
der produktive ID- und MATCH-Abgleich verfügbar ist. Der produktive Auftrag belegt die anschließende Verarbeitung
der gespeicherten Änderungsposten. Bei Ausnehmungen bleiben HMAC, NFC, Sperrrennen, Systemablauf,
CLEAR und Restore der Ablage offen. Die Listensicht wird mit einem wiederhergestellten Anfangszustand geprüft.
Wo `ErrorCode` einen fachlichen Code nicht führt, belegen die Fälle die Abweisung und unveränderte Wirkungen
(SPEC-363, SPEC-364 und SPEC-366).

### Audit-Vertragsfälle

`AKP-CT-01` liest die öffentlichen Schlüssel als X.509-SPKI für Ed25519 und ECDSA mit P-256 neu ein.
Für ECDSA besteht der Signaturvergleich in DER. Der Fall weist eine sonst gültige Folge aus je 32 Bytes für
`r` und `s` ab. `AKP-CT-02` und `ISO-01` vergleichen Ausnahmeart und neutrale Meldung für fremde und unbekannte
Schlüssel. Ein Laufzeitfehler bei dieser fachlichen Abweisung ergibt `FAIL`. Die injizierten Ausfälle von
`AKP-CT-03` folgen der Einstufung aus SPEC-087.

`PERS-CT-16` prüft das Lesen ab einem gültigen Archivcursor sowie die neutrale Ausnahme für entfernte,
nie angelegte und einer anderen Kette zugehörige Cursor.

`AVR-SC-02` prüft `FINDINGS` bei einem einzelnen `CHECKPOINT_OVERDUE` mit Schwere `NOTICE`. Die Fälle zum
Schlüsselbestand halten `NOT_EXECUTED` und die leeren Ergebnisfelder. `FLC-SC-08` prüft die geordneten
Restore-Berichte vor der Installation. Der Exit der eigenständigen Audit-Prüfung sowie die Erfassung und
kanonische Kodierung der fachlichen Ereignisse gehören zur jeweiligen Produktionsumsetzung. Die API-Tests prüfen
bereits die zulässigen Feldformen für Organisation, Quellen, Bestandsaufnahme und Zielübergänge. Dazu gehören die
UUID einer ruhenden Stellung, Quarantäne mit Laufgruppe und Fehlercode, die vollständigen Quellenlaufzähler und
die jeweils zulässigen Zustände abgewiesener Zielübergänge.

## Festlegungen am Testfall

Ein Testfall nennt die Festlegung, die er prüft, mit einer Zeile `@spec <Kennung>` im KDoc der Klasse oder des Falls
([`SPEC-545`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 1). Die Kennung ist eine
`SPEC-<NNN>`, eine Kennung des Lastenhefts, eine Verfeinerung oder eine Katalog-Kennung aus der ersten Spalte
einer Spezifikationstabelle. Die Tabelle kann eingerückt sein. Nach `LH-FA-<NN>` darf `Happy`, `Boundary` oder
`Negative` folgen. Der Rest der Zeile ist Freitext. Ein Tag der Klasse gilt für jeden ihrer Fälle. Zwischen KDoc
und Klasse oder Fall stehen allein Annotationen. Ab der Annahme von
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5) trägt ein neuer Fall seine
Kennungen in dieser Form, ebenso ein Fall, dessen KDoc sich ohnehin ändert. Eine Kennung, die der
Fall nicht prüft, bekommt keinen Tag; das hält das Review, nicht das Werkzeug.

```kotlin
/**
 * Persistenz und Transaktionssperren des PostgreSQL-Zähleradapters.
 *
 * @spec SPEC-441 Nr. 3
 */
class PostgresCounterStoreIntegrationTest {
```

Unit-Fälle zählen mit der Herkunft ihrer Test-Einheit. Die externe Verbraucher-Probe von `open-iam-testing` nennt
`OWN-ADAPTER-06` im KDoc-Fließtext. Der Tag steht am Fall des IAM-Testkits, der die Ergebnisdatei des
Verbraucher-Laufs prüft.

`make spec-abdeckung` schreibt danach die [Matrix](spec-abdeckung.md); der Slice, der Tags setzt, committet sie mit.
Form, Art, Ergebnis und Grenze stehen im [Sensor](../../harness/sensors/spec-abdeckung.md).
Erneuert ein Integrationslauf den Stempel und ändert sich dadurch der Einheitenstatus, gehören der Stempel und
die neu erzeugte Matrix in denselben Commit. Der fallgenaue E2E-Bericht wird für den zugehörigen sauberen Commit
ausgewertet. [Sensor für den E2E-Bericht](../../harness/sensors/e2e-report.md)

## IDE und direkter Aufruf von `gradlew`

`make` ist der geprüfte Weg. Wer `gradlew` oder eine IDE direkt nutzt, muss die zweite JDK selbst nennen, sonst
scheitert die Übersetzung von `blf-micronaut`:

```bash
tools="$(cd -P .harness/state/tools && pwd)"
JAVA_HOME="$tools/jdk21" GRADLE_USER_HOME="$PWD/.cache-gradle" ./gradlew \
  -Dorg.gradle.java.installations.paths="$tools/jdk21,$tools/jdk25" jvmMatrixTest
```

Für eine IDE gehört dieselbe Eigenschaft `org.gradle.java.installations.paths` in die `gradle.properties` ihres
Gradle-User-Home. Der Import in eine IDE ist nicht erprobt.

### Portable Objektwerte im Port-Vertrag

`ObjectCreation`, `ObjectUpdate`, `ObjectInstance`, `ValidationRequest` sowie der COLUMN-Vergleich des
Objektspeichers verwenden `ObjectValue`. `TypedValue` ist ein Untertyp. Aufrufende mit `Map<String, TypedValue>`
können ihre bisherigen Werte weiter übergeben. Kotlin-Overrides von `ObjectStore.pageByValue` verwenden
`List<ObjectValue>`. Java-Aufrufer lesen Objektwerte als `ObjectValue`.
Für Leser, die einen einzelnen Eigenschaftswert verarbeiten, gehört `ObjectValue` in die Fallunterscheidung.

Die Objektvarianten für Dezimalzahlen, Kalendertage, UTC-Zeitpunkte und Listen stehen in `ObjectValue`.
ENUM-Namen und kanonische UUID bleiben `TypedValue.Text`; der registrierte Snapshot unterscheidet sie.
Ein Objektbefehl kürzt Zeitpunkte auf Mikrosekunden. Im Replay gelten die kanonische Zeit und die übergebene
Listenreihenfolge. Die neuen Wertfamilien unterscheiden sich auch bei gleicher innerer JSON-Form.
Eine leere Liste ist ein Wert. `null` im Änderungsbefehl entfernt das Attribut.
`Resource.proposed` führt die portablen Werte für die Autorisierung. Geschützte Attribute nennt allein
`proposedProtected` als Kennungen. Zielfeldwerte und die Werte des `RecordStore` tragen ihre jeweiligen Wertformen.

### Bestandslesung im Objektspeicher

Ein Adapter implementiert `ObjectStoreDeletions.lockReplaySubject(tx, tenantId, objectId)` innerhalb der
Aufrufertransaktion. Das Ergebnis enthält den gespeicherten Typ und die Menge der tatsächlich beteiligten
eingehenden und ausgehenden Relationsarten desselben Mandanten. Der Adapter hält die Objektsperre bis zum
Transaktionsende. Ein vollständiger Nachweis für ein fehlendes Objekt liefert `null`.
Der [Restore-Leitfaden](../user/betrieb-restore.md) beschreibt den physischen Installationsstand bei PostgreSQL.

Für `PERS-CT-22` übergibt die Adapter-Factory dem `ObjectStoreSubject` zusätzlich `openReader`.
Diese Funktion öffnet eine neue Lesekomposition über derselben Datenhaltung mit den übergebenen Objekt-
und Relationsartkennungen. Das zurückgegebene `ObjectStoreReader` weist die tatsächlich gebundene Registrierung
aus. Der Vertragsfall schreibt die Objekte und Kanten vor dem Öffnen dieser Leser fest.
