# Abschlussprüfungen für Slice 562

Am 30.12.2026 bestanden auf `40095d977` alle 485 E2E-Fälle. Keiner wurde übersprungen.
Die beiden Targets liefen nacheinander. Die Stempelprüfung bestätigte alle Einheiten.

## Stand und Umfang

Die [Verifikation](2026-12-30-slice-562-verifikation.md) prüfte die Änderungen gegen
`3afd3c876e55dc4ee7bc867193b1bfbf4f852fbf` einschließlich des Abgleichs der Matrix.
Die Übernahme der Planung aus `main` auf `42e9e52430c50b1e9616b25eb16ce2290fa0352e`
änderte gegenüber dem ersten Elternteil nur Planungs- und Reviewdokumente.
Danach änderte `40095d97728c95fd2875068b8dce90160cf1bbb6` die Zeilen 1500 bis 1502 der
[Abdeckungsmatrix](../developer/spec-abdeckung.md).

Der Gate-Lauf auf dem Zweig bei `42e9e5243` belegt den Baum
`44b6adbb7cfb43f7f5d520bc06131bd09a4db3e6` einschließlich der erzeugten Matrix.
Das ist der Baum von `40095d977`. Die Prüfung auf `main` gehört zur Integration.

| Prüfung | Commit | Zeitpunkt MEZ | Exit | Befund |
|---|---|---|---|---|
| `make stempel-check` | `40095d977` | 22:35:03 bis 22:35:38 | 0 | Selbstprobe und Stempel gültig. Keine Integrations- oder Generatoreinheit fehlt. |

## Rechner und Isolation

Die erste Anfrage für Embedded auf `legion7i16` am 30.12.2026 um 21:44:16 MEZ führt
`40095d97728c95fd2875068b8dce90160cf1bbb6` auf dem Zweig `slice-562`.
Der Host meldete 2000 % CPU und 33.362.550.784 Byte RAM. Das Profil enthält 200 % CPU und 2 GiB
Hostreserve. Damit betrug das gemeinsame RAM-Budget 31.215.067.136 Byte. Maßgeblich sind
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Die Scopes hatten 300 % CPU und 4 GiB ohne Swap, PostgreSQL 200 % und 1 GiB, jeder Archivplatz
100 % und 512 MiB. Zur Buchung gehörten jeweils 100 % und 256 MiB für die Beobachtung.
Embedded belegte mit vier Archivplätzen 7,25 GiB. Der zweite Lauf belegte mit zwei Archivplätzen
und dem exklusiven Keycloak-Dienst mit 200 % und 1,5 GiB zusammen 7,75 GiB.
Die Zeitgrenze je Make-Aufruf betrug 3600 s. Beide Aufrufe endeten ohne Timeout und ohne Abbruch.

Beide Läufe nutzten den Arbeitsbaum `open-iam-562` mit eigener physischer Gradle-Ablage.
Während der ersten Wartezeit lief eine Embedded-Prüfung von slice-816. Die Überwachung erfasste
je Compose-Projekt die Ressourcen einschließlich Ports, Netzen und Volumes. Keycloak lief unter
`keycloak.lock`. Der Beobachter prüfte vor Freigabe der jeweiligen Buchung den Abbau der
Container, Netze und Volumes. Die Tabelle nennt die zu Beginn nach Reserve verfügbaren Bytes
und die während der Ausführung beobachteten parallelen Make-Aufrufe.

| Target | Commit | Beginn und Ende MEZ | Exit | RAM nach Reserve | Wartezeit ab Anfrage | Laufzeit | Parallele Targets |
|---|---|---|---|---|---|---|---|
| `make e2e-embedded` | `40095d977` | 21:57:58 bis 22:30:40 | 0 | 19.847.778.304 | 821,266 s | 1963 s | `gates` von odata-recorder, `schema-generate`, `docs-check`, `test` |
| `make keycloak-e2e-embedded` | `40095d977` | 22:30:44 bis 22:34:04 | 0 | 18.684.964.864 | 0,219 s | 200 s | `test` von odata-recorder |

## Beobachtungen je Scope und Dienst

Der Spitzenwert ist das Maximum der erfassten Einzelwerte. Die CPU-Zeiten und Drosselungen
sind Summen über die erfassten Instanzen. Die Laufzeiten sind separat auf ganze Sekunden gerundet.

| Lauf | Scope oder Dienst | Spitzenwert in Byte | CPU-Zeit in s | Drosselung in s | OOM-Kills |
|---|---|---|---|---|---|
| Embedded | Gradle | 1.291.411.456 | 700,544 | 5,498 | 0 |
| Embedded | PostgreSQL | 1.073.762.304 | 671,422 | 0,089 | 0 |
| Embedded | Archive | 113.258.496 | 605,937 | 10,982 | 0 |
| Keycloak | Gradle | 899.280.896 | 149,708 | 5,699 | 0 |
| Keycloak | PostgreSQL | 143.110.144 | 13,030 | 0,000 | 0 |
| Keycloak | Archive | 102.449.152 | 5,582 | 0,016 | 0 |
| Keycloak | Keycloak | 1.107.111.936 | 119,643 | 67,489 | 0 |
| Keycloak | Vorbereitung | 77.389.824 | 0,407 | 0,011 | 0 |

## Laufnachweise

| Aufgabe | Laufkennung | Commit und Sauberkeit | Fälle | Fehler | Fehlschläge | Übersprungen |
|---|---|---|---|---|---|---|
| `durchstichTest` | `openiam-durchstich-3968179-25695` | `40095d977`, sauber | 470 | 0 | 0 | 0 |
| `keycloakTest` | `openiam-keycloak-370257-7324` | `40095d977`, sauber | 14 | 0 | 0 | 0 |
| `ganzerWegTest` | `openiam-keycloak-392193-1127` | `40095d977`, sauber | 1 | 0 | 0 | 0 |

Alle drei `lauf.tsv` nennen `gradle-9.9.3-bin`, Exit 0 und dasselbe Artefakt
`sha256:30cddd3f26e514545c2f873edd4b228dde1ce193ecfe020f57a65d05e053a46d`.
Die sortierten Falllisten aus den JUnit-Berichten haben folgende SHA-256-Prüfsummen.

| Fallliste | SHA-256 |
|---|---|
| `e562close.json` | `e59444419a018d76ee5d743f92740563986950d456ac6870382d3af6157c0241` |
| `k562close.json` | `63d3d3d719ad82d0f9654809cf373a217b43de2ad129537c274ccfee72c3130f` |

Die Laufzeiten ergeben ohne Wartezeit 2163 Sekunden. Damit ist die Schwelle von 1200 Sekunden
für T3 aus [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) überschritten.
Die erneute Abwägung gehört zur [Wellen-Closure](../plan/planning/wave-004-kern.md).
