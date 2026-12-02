# Verifikation slice-050: Vorrat der Verbindungen im Persistenzadapter — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen der Spec-Stellen des Kopfes (`SPEC-441` Nr. 2 h), `SPEC-514`, `SPEC-515`, `SPEC-530`) mit
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) und
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht gegen den Diff; den hat das Review getan.

**Vorbehalt:** Gebaut hat die Maschine w1, reviewt hat w2 ([Review](2026-12-02-slice-050.md), F-1 bis F-5, INFO). Der
Verifier hat weder gebaut noch reviewt. Keine Aussage aus Slice, Review oder Stempel ist ohne eigenen Lauf übernommen.

**Stand:** `fe6a67e` (Arbeitsbaum `/Development/open-iam-verif-050`, detached, sauber). Slice-Commits seit dem
Anspruchs-Commit `783ec6f`: `8f01aa2` Plan, `6551900` Code, `058eddc` Review-Report, `c90f858` Fälle zu F-1 bis F-3,
`fe6a67e` Spezifikation zu F-4 und F-5. Mutationen in einer zweiten Wegwerfkopie (`…-verif-050-mut`, danach
zurückgesetzt).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02.

**Ergebnis:** Die Liefer-Punkte 1 und 2 der DoD und `make gates` sind auf `fe6a67e` bestätigt; alle acht verlangten
Mutationen (M25, M24, M15, M18, M8, M14, M3, M9) sind rot, dazu neun weitere ebenfalls. Die drei Durchstich-Targets
enden
mit Exit 0. Liefer-Punkt 3 (`make skalierungsmessung`) habe ich auftragsgemäß nicht gefahren: nicht bestätigt. Ein LOW
(V-1), drei INFO; kein HIGH, kein MEDIUM. Alle zehn Kästchen von §2 stehen noch offen.

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst gefahren) | bestätigt |
|---|---|---|---|
| 1 | `PostgresUnitOfWork` leiht aus Vorrat oder Quelle der Komposition, Prüfung, Ersatz (unbrauchbar, Höchstalter), Wartegrenze mit `UNAVAILABLE`, ungültiger Wert `INSTALLATION_CONFIGURATION_INVALID`; je Zusage ein Fall, rot unter Mutation | Test-Task `blf-persistence-postgresql` in Kopie ohne passenden Stempel direkt gefahren (`make test STICHPROBE=…jdk21,…jdk25`, beide `stichprobe PASS`): `PostgresConnectionPoolTest` 18, `PostgresUnitOfWorkTest` 4, `PersistenceSettingsTest` 3 Fälle je JDK 21 und 25, 0 übersprungen, 0 Fehler. Mutationen siehe unten. Ungültige Werte: Untergrenzen 1 und 1 ns gültig, 0 und negativ ungültig, Meldung nennt den Wert | ja, mit V-1 |
| 2 | Basiskomposition verdrahtet den Vorrat in der Grundeinstellung; drei Durchstiche grün | `Basiskomposition` baut `PostgresConnectionPool(connections, persistence)` mit `PersistenceSettings()`. `make durchstich` Exit 0 (32 Fälle in vier Klassen: 11, 11, 3, 7; 0 übersprungen), `make durchstich-keycloak` Exit 0 (10 Fälle), `make durchstich-ganzer-weg` Exit 0 (1 Fall). Vor jedem Lauf `docker ps` leer, kein fremdes Compose-Projekt | ja |
| 3 | `make skalierungsmessung` läuft auf der Grundeinstellung und nennt die Vorratsgröße im Protokoll | nicht gefahren (Auftrag). Gelesen: `skalierungsmessung.sh` hat den Parameter der Varianten nicht mehr, `repo.mk` ebenso, `grep` nach `VARIANTEN`/`JE_TRANSAKTION` findet außerhalb des Plans in §3 nichts mehr; das Protokoll nennt laut Plan Vorrat, Fäden, Übernahme. Lauf und Protokoll selbst unbelegt | nicht bestätigt (nicht gefahren) |
| 4 | `make gates` grün | Exit 0, 38 s, `28 von 30 stempelbaren Einheiten uebernommen`, Stichproben `PASS`; `gesamt: 0 Befund(e)`; `solid-check: 7 Befund(e), davon 0 FAIL` (alle `AUS-*`, keiner in den Dateien des Slice); `git status` danach leer | ja |
| 5 | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-02-slice-050.md` von w2 (nicht Bauer w1); F-1 bis F-3 in `c90f858`, F-4 und F-5 in `fe6a67e` gehalten; Kästchen offen | Report ja; Kästchen offen |
| 6 | Doku-Update, falls öffentlicher Vertrag berührt | Slice ändert keine Datei unter `docs/developer` oder `harness/README.md` (die dortige Änderung seit dem Plan gehört einem anderen Slice); keine Zeile nennt noch Varianten oder eine Zahl aus der Messung; `make docs-check-host` siehe Läufe | ja; Kästchen offen |
| 7 | Closure-Notiz mit Lerneintrag | §7 steht auf „offen bis zur Closure“ | steht aus |
| 8 | Beobachtungs-Register fortgeschrieben | kein Eintrag zu slice-050 unter `docs/plan/planning/observations/` | steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | beide Zeilen „Ausgang: bei Closure“ (noch kein Wert); Risiko 1 (Vorrat 10 gegen `RECALCULATION_WORKER_THREADS = 1`) ist offen bis zum Messwert | steht aus |
| 10 | Die drei Paarungen getragen | Closure-Pflicht | steht aus |

## Mutationen

Wegwerfkopie, je eine Mutation an `PostgresConnectionPool.kt`, danach zurückgesetzt, je
`:blf-persistence-postgresql:test`
(JDK 21, strenge Prüfsummen, ohne Netz) mit den drei Testklassen. Basislauf grün.

| M | Mutation | Ergebnis | Fall |
|---|---|---|---|
| M25 | Einheit der Wartegrenze `MICROSECONDS` statt `NANOSECONDS` | rot | `ohne freie Verbindung endet die Leihe nach der Wartegrenze …` |
| M24 | Ersatz nicht im Platz eingetragen | rot | `die Ersatzverbindung steht im Platz …` |
| M15 | doppelte Rückgabe nicht abgefangen | rot | `ein zweites close derselben Leihe …` |
| M18 | Fehler beim Rollback der Rückgabe nicht gemerkt | rot | `scheitert das Rollback bei der Rueckgabe …` |
| M8 | Ausnahme von `isValid` gilt als gültig | rot | `wirft die Pruefung eine Ausnahme …` |
| M14 | Abweisung nach `close` entfällt | rot | `nach close endet jede Leihe sofort …` |
| M3 | Interrupt-Flag nicht wiederhergestellt | rot | `eine Unterbrechung beim Warten …` |
| M9 | Prüffrist 30 statt 5 | rot | `die Pruefung vor dem Verleihen hat fuenf Sekunden Frist` |
| X1 | Höchstalter `<` statt `<=` | rot | `… eine genau darauf nicht` |
| X2 | Höchstalter ignoriert | rot | derselbe |
| X3 | Merker `failed` ignoriert | rot | 2 Fälle |
| X4 | SQLSTATE-Klasse `40` statt `08` | rot | 2 Fälle |
| X5 | Rollback der Rückgabe entfällt | rot | 2 Fälle |
| X6 | Platz wird bei Fehler in `invoke` nicht freigegeben | rot | `scheitert das Oeffnen einer Ersatzverbindung …` |
| X7 | Wartegrenze meldet `SQLException` statt `SQLTimeoutException` | rot | 2 Fälle |
| X8 | `close` schließt freie Verbindungen nicht | rot | 3 Fälle |
| X9 | Prüfung vor dem Verleihen entfällt | rot | 5 Fälle |

Keine Mutation grün; keine dokumentierte Grenze nötig. Grenzen: Die Mutationen liefen allein auf JDK 21. M3 ist mit
einem Faden gesehen, wie vom Autor angegeben. Die Variante von M25 mit `MILLISECONDS` ließ im ersten Versuch den
Testlauf hängen (V-2).

## Frist nach der neuen Fassung von `SPEC-441` Nr. 2 h) (F-4, F-5)

Code gegen Spec: Prüfung `isValid(5)` (Konstante, Fall `…fuenf Sekunden Frist`, M9 rot), Öffnen mit der Frist der Quelle
(der Vorrat setzt keine eigene), `poll(wait)` allein für das Warten auf einen freien Platz. Eigener Fall (Wegwerf, nicht
übernommen): Ersatz-`open()` blockiert 400 ms bei Wartegrenze 100 ms, die Leihe gelingt nach mindestens 400 ms und ist
nicht `UNAVAILABLE`; `isValid` blockiert 400 ms bei Wartegrenze 100 ms, ebenso; ein zweites Warten auf einen belegten
Platz endet nach 100 bis 2000 ms mit `SQLTimeoutException`. Drei Fälle grün. Die Spec wird so getragen, wie sie
jetzt sagt.

## Befunde

| Nr. | Stufe | Befund |
|---|---|---|
| V-1 | LOW | Die Zusage „Prüfung und Öffnen zählen nicht in die Wartegrenze“ (`SPEC-441` Nr. 2 h) (3), Spec-Commit `fe6a67e`) trägt der Code, aber kein eingechecktes Fall hält sie; nur KDoc und der Fall zur Prüffrist. Ein Umbau auf eine Gesamtfrist bliebe grün. Mein Wegwerf-Fall zeigt, wie er aussähe. |
| V-2 | INFO | Mehrere Fälle warten ohne obere Schranke (Wartegrenze 50 ms ohne `assertTimeoutPreemptively`); bei einer stark verlängerten Wartegrenze (`MILLISECONDS`) hängt der Lauf statt rot zu werden. Mit der Mutation M25 aus dem Review ist er rot. |
| V-3 | INFO | Liefer-Punkt 3 und die Messung stehen unbelegt: ich habe `make skalierungsmessung` nicht gefahren. Die Zahlen 262,6 gegen 353,3 und die Quote 1,345 stehen nur im Review-Report, in Slice, Spec und Doku nirgends als Zusage; §1 behauptet die Messung nicht. |
| V-4 | INFO | Risiko §6 Nr. 1 (Vorrat 10 gegen ein Faden je Replikat) hat noch keinen Ausgang. Der Wert der Grundeinstellung ist größer als die Fadenzahl; der Ausgang mit Messwert steht aus. |

Plan gegen Code: §3 deckt sich mit den Dateien des Code-Commits (`PostgresConnectionPool`, `PersistenceSettings`,
Kommentar in `PostgresUnitOfWork`, drei Testklassen, `Basiskomposition`, Durchstich-Tests, Messaufbau,
`skalierungsmessung.sh`
und `repo.mk`); keine neue Abhängigkeit, keine Änderung an `blf-api`. Keine Inline-Suppression im Diff des Slice;
`AGENTS.md` §3.1 bis §3.8 nicht verletzt (Stempel kommen aus Läufen).

## Offene Closure-Zeilen (ohne Wertung)

§2: Review-Kästchen, Doku-Update-Kästchen, Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgang je Risiko aus
§6,
drei Paarungen; zusätzlich Liefer-Punkt 3 (Messung) und die Kästchen der übrigen Zeilen.

## Verdikt

slice-050 ist aus Sicht des Verifiers bis auf die Closure und die nicht gefahrene Messung (Liefer-Punkt 3) verifiziert.
