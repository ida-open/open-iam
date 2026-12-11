# `make integration-test` — fährt die Integrations- und Generator-Einheiten der Adapter gegen ihr echtes System

## Vertrag

Eine Integrationseinheit (`integration-<Projekt>-jdk<z>`) fährt den Quellsatz `integration` eines Adapters gegen die
Testumgebung aus seiner Datei `src/integration/compose.yaml`, ohne Komposition und ohne Core; eine Generator-Einheit
(`ddl-<Projekt>`) erzeugt das DDL aus dem eingecheckten neutralen Schema und vergleicht es mit dem eingecheckten.
Vertrag nach [`SPEC-542`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 2 bis 5 und
Nr. 8; Entscheidung [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md).

Rot (Exit 1) heißt: Ein Fall einer Einheit ist rot, ihr Bericht trägt nicht `PASS`, er nennt andere Ports als die
Datei `src/integration/ports` des Projekts (je Zeile eine `portId`), die Menge ihrer Vertragsfälle je Port weicht von
der des Fake-Laufs im Bericht von `make contract-test` ab, oder das erzeugte DDL weicht vom
eingecheckten ab. Exit 2 heißt Werkzeugfehler oder fehlende Vorbedingung, nie grün: Hülle aus `make test` oder Bericht
von `make contract-test` fehlt, `STICHPROBE_INTEGRATION` nennt keine Einheit, eine Compose-Datei verletzt die Form,
Docker oder ein Image fehlt, der Bericht der Fälle fehlt, die Gegenprobe des DDL-Vergleichs greift nicht. Exit-Codes
nach [`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4.

`make integration-test-<Projekt>` fährt die Einheiten eines Projekts, die Generator-Einheit zuerst. `make
integration-ddl-schreiben-<Projekt>` schreibt neutrales Schema und DDL neu. Keines der drei steht in `make gates`.

## Ablauf

`tools/repo/stempel.sh integration` liest die Hüllen, die `make test` unter `build/stempel/integration/` ablegt, prüft
die Vorbedingungen und die Form jeder Compose-Datei vor Docker und rechnet den Hash jeder Einheit. Eine Einheit mit
passendem Stempel wird übernommen; im Aggregat fährt eine davon als Stichprobe. Gefahren wird über
`tools/repo/integration-test.sh`: Compose-Projekt je Lauf, Gradle-Task `integrationTest` über `tools/repo/gradle.sh`,
danach `down -v`. Nach `PASS` schreibt der Lauf den Stempel, sonst löscht er ihn.

`make stempel-check` rechnet die Hashes ohne Docker, nennt jede Einheit ohne gültigen Stempel und ist rot für eine
verletzte Form und für eine Abweichung der Zeile „Umgestellte Adapter“ der Spezifikation von den Projekten mit
Quellsatz `integration`.

## Beispiele

`make stempel-probe` (in `make gates`, nie übernommen) fährt `tools/repo/integration-probe.sh` ohne Docker: Form je
verbotener und erlaubter Schreibweise, Hash je eingebrachter Form und je Eingang der Generator-Einheit, Vorbedingungen
ohne Docker-Aufruf, Lauf mit Übernahme, Stichprobe und Löschen, `STICHPROBE` in `make test`, `make stempel-check`, der
Vergleich der Vertragsfälle, die Umgebung, mit der `tools/repo/gradle.sh test` Gradle startet (ein Stellvertreter von
`gradlew` findet kein `docker` und keinen Socket unter `DOCKER_HOST`), und die Stufengrenze des Klassenpfads an einem
gestellten Gradle-Build.

## Einheiten

- `blf-archive-postgresql`: Ablage gegen PostgreSQL mit TLS und eine fremde Datenhaltung; Generator-Einheit für das
  DDL.
- `open-iam-connector-keycloak`: Connector gegen Keycloak allein. Der Connector spricht mit einem HTTPS-Proxy im Test.
  Der Proxy leitet weiter, schreibt die schreibenden Aufrufe mit und spielt die Störungen der Vertragsfälle ein. Die
  Fälle laufen mit den Fähigkeiten `uniqueMatchKey` und `targetDerivedReasonCode`
  ([`SPEC-450`](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 10). Dazu
  kommen die Rechtegrenze des Service-Accounts, Fehlerantworten (Rechte, Geheimnis, fehlende Gruppe) und der Realm
  `master`. Den Realm bringt `src/integration/realm-openiam-ziel.json` mit.

## Grenze

Keycloak spricht in der Einheit des Connectors HTTP. TLS endet am Proxy; die TLS-Einrichtung von Keycloak selbst prüft
der Durchstich.


Die Probe fährt kein Docker. Dass `integration-test.sh` Compose, Gradle und den Generator richtig ruft, belegt allein
ein Lauf von `make integration-test`. Die Stufengrenze folgt den erklärten Projektkanten, nicht den aufgelösten
Klassenpfaden; eine Kante, die erst die Auflösung erzeugt (etwa über eine Ersetzungsregel), sieht sie nicht.

Der Wächter der Unit-Stufe erkennt Docker allein über den Namen im `PATH` und über `DOCKER_HOST`. Ein Test, der
`docker` über einen absoluten Pfad (`/usr/bin/docker`) startet oder den Standard-Socket direkt öffnet, kommt durch;
ob eine Bibliothek wie Testcontainers nach der fehlgeschlagenen Strategie über `DOCKER_HOST` auf den Standard-Socket
zurückgreift, ist nicht belegt.
