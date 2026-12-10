# Erster Bericht von `make durchstich-abdeckung`

Der Lauf nach [ADR-0099](../../../0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9, auf dem
die Entscheidung über das Abdeckungsziel der Adapter mit Durchstichen aufsetzt. Ein Image für den Lauf selbst gibt es
nicht; Gradle lief am Rechner mit den gepinnten Werkzeugen, die Testumgebungen aus den Compose-Dateien der
Referenzanwendung mit den dort per Digest gepinnten Images.

**Aufbau.** 2026-12-10, Linux x86_64, 20 Kerne, 31 GB Speicher, Arbeitskopie des Repos auf Commit `0999b2e7d`,
Arbeitsbaum vor und nach dem Lauf sauber (Kopfzeile `# stand` in [`bericht.tsv`](bericht.tsv)). Aufruf
`make durchstich-abdeckung`: zuerst `make test` (43 von 45 Einheiten übernommen, zwei in der Stichprobe gefahren), dann
die drei Durchstiche mit dem Agent von JaCoCo 0.8.15 auf JDK 21, jeder mit eigener Testumgebung. Konkurrierende
Arbeit im Messfenster: keine weitere Messung und kein weiterer Gradle-Lauf; der Rechner lief mit dem Container der
lokalen Registry. Ein einzelner Lauf ohne Wiederholung.

| Probe | Aufruf | Protokoll | Ergebnis |
|---|---|---|---|
| Abdeckung je Modul durch die Durchstiche, durch `make test` und vereinigt | `make durchstich-abdeckung` | [`lauf.log`](lauf.log) | Exit 0; [`bericht.tsv`](bericht.tsv), Auswertungen [`roh-durchstiche.txt`](roh-durchstiche.txt), [`roh-test.txt`](roh-test.txt), [`roh-vereinigt.txt`](roh-vereinigt.txt) |

Abgelegt, wie der Lauf sie schrieb: `lauf.log` ist die Ausgabe von `make` samt `time`, die übrigen Dateien liegen unter
`build/reports/durchstich-abdeckung/`. Nicht abgelegt sind die Messdateien unter `build/durchstich-abdeckung/` und die
Messdateien aus `make test`; die letzten liegen auf dem Commit unter `stempel/`.

## Werte je Modul

Grundlage ist [`bericht.tsv`](bericht.tsv): Prozent sind gedeckt mal 100 durch gesamt, auf ein Zehntel abgeschnitten,
wie die Ausgabe des Laufs in [`lauf.log`](lauf.log) sie nennt; in Klammern die gedeckten Zeilen. „Durchstiche“ sind
die drei Targets vereinigt, „vereinigt“ ist dieselbe Menge mit den 21 Messdateien aus `make test`.

| Modul | Zeilen gesamt | Zeilen Durchstiche | Zeilen `make test` | Zeilen vereinigt | Zweige gesamt | Zweige Durchstiche | Zweige `make test` | Zweige vereinigt |
|---|---|---|---|---|---|---|---|---|
| `blf-api` | 2337 | 76,5 % (1788) | 91,6 % (2142) | 95,9 % (2242) | 1302 | 49,0 % | 84,4 % | 85,9 % |
| `blf-archive-postgresql` | 309 | 87,0 % (269) | 0,0 % (0) | 87,0 % (269) | 173 | 60,6 % | 0,0 % | 60,6 % |
| `blf-catalog` | 1350 | 83,9 % (1133) | 77,6 % (1048) | 97,1 % (1311) | 1052 | 62,6 % | 71,0 % | 89,2 % |
| `blf-engine` | 3146 | 88,5 % (2786) | 64,2 % (2020) | 91,3 % (2874) | 2532 | 64,7 % | 46,6 % | 73,1 % |
| `blf-model` | 1394 | 92,0 % (1283) | 78,2 % (1091) | 96,3 % (1343) | 1175 | 70,4 % | 66,3 % | 82,1 % |
| `blf-persistence-postgresql` | 3179 | 94,4 % (3003) | 23,2 % (740) | 95,5 % (3038) | 1877 | 78,3 % | 21,5 % | 81,7 % |
| `blf-policy` | 1182 | 84,3 % (997) | 15,1 % (179) | 84,7 % (1002) | 1431 | 60,7 % | 8,1 % | 61,4 % |
| `blf-process` | 923 | 94,6 % (874) | 67,6 % (624) | 95,9 % (886) | 676 | 67,0 % | 44,2 % | 70,5 % |
| `blf-rules` | 179 | 88,2 % (158) | 87,1 % (156) | 91,0 % (163) | 187 | 70,5 % | 71,6 % | 79,1 % |
| `blf-security` | 1017 | 90,9 % (925) | 29,1 % (296) | 96,1 % (978) | 976 | 72,6 % | 20,6 % | 77,4 % |
| `blf-testing` | 14619 | 31,1 % (4547) | 94,9 % (13877) | 94,9 % (13881) | 4840 | 18,1 % | 73,7 % | 73,7 % |
| `open-iam-access` | 261 | 97,3 % (254) | 59,3 % (155) | 97,3 % (254) | 98 | 84,6 % | 14,2 % | 87,7 % |
| `open-iam-access-types` | 23 | 43,4 % (10) | 100,0 % (23) | 100,0 % (23) | 0 | – | – | – |
| `open-iam-api` | 841 | 13,0 % (110) | 71,7 % (603) | 71,9 % (605) | 16 | 18,7 % | 100,0 % | 100,0 % |
| `open-iam-connector-keycloak` | 399 | 82,4 % (329) | 97,7 % (390) | 97,9 % (391) | 403 | 46,1 % | 79,6 % | 80,1 % |
| `open-iam-domain` | 38 | 89,4 % (34) | 73,6 % (28) | 94,7 % (36) | 52 | 50,0 % | 44,2 % | 71,1 % |
| `open-iam-identity` | 382 | 94,5 % (361) | 9,6 % (37) | 94,5 % (361) | 374 | 63,9 % | 5,8 % | 65,2 % |
| `open-iam-identity-types` | 5 | 100,0 % (5) | 100,0 % (5) | 100,0 % (5) | 0 | – | – | – |
| `open-iam-provisioning` | 1036 | 77,7 % (806) | 98,7 % (1023) | 98,7 % (1023) | 631 | 45,4 % | 89,2 % | 89,2 % |
| `open-iam-provisioning-types` | 11 | 100,0 % (11) | 100,0 % (11) | 100,0 % (11) | 0 | – | – | – |
| `open-iam-testing` | 7159 | 0,0 % (0) | 93,8 % (6717) | 93,8 % (6717) | 3036 | 0,0 % | 71,6 % | 71,6 % |
| `referenzanwendung` | 1144 | 81,9 % (938) | 19,0 % (218) | 84,4 % (966) | 729 | 53,7 % | 14,6 % | 59,5 % |

`blf-testing` und `open-iam-testing` sind Testkits; ihr `src/main` ist Testcode. Für die drei Adapter mit Durchstichen
(`blf-persistence-postgresql`, `blf-archive-postgresql`, `referenzanwendung`) liegen die vereinigten Zeilen bei 95,5 %,
87,0 % und 84,4 %.

## Laufzeit

Aus [`lauf.log`](lauf.log): das Target insgesamt 9 min 6 s (`real`), davon das Skript nach `make test` 530 s (letzte
Zeile des Skripts). Je Durchstich die Zeit des Gradle-Laufs, der die Tests fährt (die zweite Zeile
`BUILD SUCCESSFUL` je Target; die erste gehört zur Ableitung des Schemas): `make durchstich` 6 min 35 s,
`make durchstich-keycloak` 21 s, `make durchstich-ganzer-weg` 12 s. Start und Abbau der Testumgebungen liegen
außerhalb dieser Zeiten. Läufe ohne Agent sind hier nicht gemessen.

## Grenze

- Prozesse, die ein Durchstich-Test startet, laufen ohne Agent; ihr Code zählt in keiner Spalte.
- Gemessen auf JDK 21; ein einzelner Lauf, Streuung nicht gemessen.
- Abdeckung sagt, dass Code lief, nicht, dass ein Test einen Fehler darin fände.
