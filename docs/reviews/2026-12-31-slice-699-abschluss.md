# Abschlussprüfungen für Slice 699

Am 31.12.2026 bestanden auf `098611043` alle 491 Fälle der beiden Abschlussläufe.
Die Targets liefen nacheinander. Kein Fall wurde übersprungen.

## Stand und Umfang

Die [Zusammenführung](2026-12-30-slice-699-zusammenfuehrung.md) auf `341e195b0` übernahm
`c8ce827acc454c443c651e0718aaf5cb318e6c62` von `main` und `826e2a98b` aus dem Lieferzweig.
Die Auflösung betraf zwei Sensorbeschreibungen und die neu erzeugte
[Matrix](../developer/spec-abdeckung.md). Auf `a1d66ca36` lagen die Matrix und die
Stempel der gemeinsamen Prüfungen vor.

Die [Verifikation](2026-12-30-slice-699-verifikation.md) forderte V-1 zu R14 nach.
Die [Nachschau](2026-12-30-slice-699-nachschau-v1.md) und die
[Nachverifikation](2026-12-30-slice-699-nachverifikation.md) belegen den Vertragsfall
`audit-log/PERS-CT-07` auf dem korrigierten Stand. Der Primärbericht des Testkits enthält
bei der Mutation der bisherigen Auswahl 483 bestandene Fälle und genau diesen Fehlschlag.
Die inhaltlich identische Vertragsprüfung auf dem Lieferstand meldet für den Fall sowohl
im Speicher als auch auf PostgreSQL `PASS`. Die gemeinsame Mandantenkette bei `CHAIN_SHARED`
löst die erwarteten Befunde von `ISO-06` und `PERS-CT-07` aus.

Die angegebenen Zeitfenster stammen aus den jeweiligen Aufrufen vom 30.12.2026.
Die erste Integration lief mit Keycloak als Stichprobe, die zweite mit PostgreSQL.
Die Abschlussprüfungen der Anwendung laufen getrennt.

| Prüfungen | Commit | Zeitfenster MEZ | Exit | Befund |
|---|---|---|---|---|
| `make port-signaturen-schreiben`, `make port-signaturen-check`, `make test`, `make contract-test`, `make process-proof-check` | `341e195b0` | 22:39:59 bis 22:52:59 | 0 | Portsignaturen unverändert, je 361 Prozessfälle und 4056 Formen auf JDK 21 und 25, 637 Vertragsfälle bestanden. |
| `make integration-test` | `341e195b0` | 22:53:06 bis 22:59:02 | 0 | Acht Archiv-, 269 Persistenz- und zehn Keycloak-Fälle bestanden. Beide DDL-Stempel waren gültig. |
| `make port-signaturen-check`, `make test`, `make contract-test`, `make spec-abdeckung`, `make process-proof-check`, `make gates`, `make stempel-check` | `341e195b0` | 22:59:08 bis 23:02:31 | 0 | Selbstprobe und Stempel gültig. Die Umzugsbilanz bestätigt alle vier bisherigen Fälle aus §3. |
| `make test`, `make contract-test` | `d87bc172d` | 23:21:24 bis 23:28:39 | 0 | Zwölf Testeinheiten frisch, 637 Vertragsfälle bestanden. Auf beiden JDKs je 784 Fälle von `ContractViolationTest` und 13 von `ContractGateTest`. |
| `make integration-test` | `d87bc172d` | 23:28:46 bis 23:35:15 | 0 | Acht Archiv-, 269 Persistenz- und zehn Keycloak-Fälle bestanden. Der frische PostgreSQL-Bericht bestätigt R14. |
| `make test`, `make contract-test`, `make spec-abdeckung`, `make gates`, `make stempel-check` | `d87bc172d` | 23:35:21 bis 23:38:38 | 0 | 53 Testeinheiten übernommen, drei Integrationen und zwei Generatoren mit gültigem Stempel. 4991 Fälle mit Kennung, 565 Festlegungen ohne Nachweis, kein Befund der Matrix. |

Der Stand `0e26db9ef42b2261211810f8dd66bea7fcdfea85` ergänzt zum Inhaltsstand
`d87bc172d77a39a1998350c7ea23031697cb75c1` die Stempel und Messdateien für 15 frisch
geprüfte Einheiten. Die [Validierung](2026-12-30-slice-699-validierung.md) benennt D-1.
Der Stand `0c0fd9de1` ändert Plan und Anleitung. `make docs-check-host` endete mit Exit 0.
Die [Nachschau zu D-1](2026-12-30-slice-699-nachschau-d1.md) verlangt die Unterscheidung
zwischen der Abweisung eines Kandidaten und dem Ende der Instanz.
Die weitere Korrektur auf `098611043` betrifft die Anleitung zu Regelpaketen.
`make docs-check-host` endete am 30.12.2026 um 23:45:57 MEZ mit Exit 0 und ohne Befund.
Die [zweite Nachschau](2026-12-30-slice-699-nachschau-d1-2.md) und die
[Nachverifikation](2026-12-30-slice-699-nachverifikation-d1.md) bestätigen die Korrektur.
Die [Nachvalidierung](2026-12-30-slice-699-nachvalidierung-d1.md) schließt D-1 auf
`09861104318d71ce16fed75e9fb27336575ce54e`.
Die Prüfung auf `main` übernimmt die Koordination bei der Integration.

## Rechner und Isolation

Die erste Anfrage für Embedded auf `legion7i16` am 30.12.2026 um 23:47:16 MEZ nennt
`09861104318d71ce16fed75e9fb27336575ce54e` auf dem Zweig `slice-699`.
Der Host meldete 2000 % CPU und 33.362.550.784 Byte RAM. Das Profil enthält 200 % CPU und 2 GiB
Hostreserve. Damit betrug das gemeinsame RAM-Budget 31.215.067.136 Byte. Maßgeblich sind
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Die Scopes hatten 300 % CPU und 4 GiB ohne Swap, PostgreSQL 200 % und 1 GiB, jeder Archivplatz
100 % und 512 MiB. Zur Buchung gehörten jeweils 100 % und 256 MiB für die Beobachtung.
Embedded belegte mit vier Archivplätzen 7,25 GiB. Der zweite Lauf belegte mit zwei Archivplätzen
und dem exklusiven Keycloak-Dienst mit 200 % und 1,5 GiB zusammen 7,75 GiB.
Die Zeitgrenze je Make-Aufruf betrug 3600 s. Beide Aufrufe endeten ohne Timeout und ohne Abbruch.

Beide Läufe nutzten den Arbeitsbaum `open-iam-699` mit eigener physischer Gradle-Ablage.
Während der ersten Wartezeit lief `make durchstich-abdeckung` von slice-816. Die Überwachung
erfasste je Compose-Projekt die Ressourcen einschließlich Ports, Netzen und Volumes.
Keycloak lief unter `keycloak.lock`. Der Beobachter prüfte vor Freigabe der jeweiligen Buchung
den Abbau der Container, Netze und Volumes. Die Tabelle nennt die zu Beginn nach Reserve verfügbaren
Bytes und die während der Ausführung am 31.12.2026 beobachteten parallelen Make-Aufrufe.

| Target | Commit | Beginn und Ende MEZ | Exit | RAM nach Reserve | Wartezeit ab Anfrage | Laufzeit | Parallele Targets |
|---|---|---|---|---|---|---|---|
| `make e2e-embedded` | `098611043` | 00:01:52 bis 00:34:41 | 0 | 18.558.566.400 | 876,060 s | 1968 s | `gates` von odata-recorder |
| `make keycloak-e2e-embedded` | `098611043` | 00:34:44 bis 00:37:54 | 0 | 18.332.663.808 | 0,256 s | 190 s | `gates` von odata-recorder, `schema-validate`, `schema-generate` |

## Beobachtungen je Scope und Dienst

Der Spitzenwert ist das Maximum der erfassten Einzelwerte. Die CPU-Zeiten und Drosselungen
sind Summen über die erfassten Instanzen. Die Laufzeiten sind separat auf ganze Sekunden gerundet.

| Lauf | Scope oder Dienst | Spitzenwert in Byte | CPU-Zeit in s | Drosselung in s | OOM-Kills |
|---|---|---|---|---|---|
| Embedded | Gradle | 1.013.829.632 | 710,011 | 6,830 | 0 |
| Embedded | PostgreSQL | 1.073.758.208 | 687,192 | 0,457 | 0 |
| Embedded | Archive | 112.545.792 | 621,392 | 11,742 | 0 |
| Keycloak | Gradle | 1.034.203.136 | 146,469 | 5,100 | 0 |
| Keycloak | PostgreSQL | 141.447.168 | 12,021 | 0,000 | 0 |
| Keycloak | Keycloak | 1.127.800.832 | 114,597 | 71,397 | 0 |
| Keycloak | Archive | 101.675.008 | 4,744 | 0,021 | 0 |

## Laufnachweise

| Aufgabe | Laufkennung | Commit und Sauberkeit | Fälle | Fehler | Fehlschläge | Übersprungen |
|---|---|---|---|---|---|---|
| `durchstichTest` | `openiam-durchstich-1824670-31650` | `098611043`, sauber | 476 | 0 | 0 | 0 |
| `keycloakTest` | `openiam-keycloak-2478004-19347` | `098611043`, sauber | 14 | 0 | 0 | 0 |
| `ganzerWegTest` | `openiam-keycloak-2500189-1601` | `098611043`, sauber | 1 | 0 | 0 | 0 |

Alle drei `lauf.tsv` nennen `gradle-9.9.3-bin`, Exit 0 und dasselbe Artefakt
`sha256:4a8f0a99da83b9c13235cf30a9234f09109631c069d29ad11a8f2c07dc487f52`.
Die sortierten Falllisten aus den JUnit-Berichten haben folgende SHA-256-Prüfsummen.

| Fallliste | SHA-256 |
|---|---|
| `e699close.json` | `176eba09453bc131e7b1a137e99b3ef2d48f40a5167b9b7cfb3f619c4a38f52a` |
| `k699close.json` | `63d3d3d719ad82d0f9654809cf373a217b43de2ad129537c274ccfee72c3130f` |

Die sechs Fälle aus `ProzessfortsetzungDurchstichTest` bestanden. Für `POL-E2E-064` prüft P1
die Kollision bei der Kopie mit einer fremden Änderung und einmaligem Entzug (R1 und R7) sowie
die entfernte Eingabe und die Division durch null (R4). P2 prüft zwei Fälle der eigenen Versetzung
und der zusätzlich benannten Person (R9). Der Neustart belegt R11 und R15, der Schreibkonflikt R12.

Die Laufzeiten ergeben ohne Wartezeit 2158 Sekunden. Damit ist die Schwelle von 1200 Sekunden
für T3 aus [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) überschritten.
Die erneute Abwägung gehört zur [Wellen-Closure](../plan/planning/wave-004-kern.md).
