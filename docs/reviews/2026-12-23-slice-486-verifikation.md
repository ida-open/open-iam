# Review-Report: slice-486 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Entscheidung und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-486` @ `0066583b3`, Diff gegen `main` @ `1ef8d8a37` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-486 mit den Zellen S1 bis S17, U1 bis U4, G1 und Z1; Code-Review vom selben Tag samt Fix-Nachweis
- [ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-513 Anm. 6, SPEC-537 Anm. 8, SPEC-542 Anm. 10, SPEC-545 Anm. 12; Beschreibung von `make stempel-check`
- Protokolle, Skripte und Mutationsausgaben des Implementers

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | `make spec-abdeckung` führt eine Integrationseinheit als `Einheit PASS`, deren Stempel ungültig ist, weil der letzten Zeile das LF fehlt. Verlangt ist `nicht bewertet` mit `Stempelform ungültig`: Der Leser prüft auf einen gültigen Stempel nach Anm. 6 Satz 2, gültig ist er nur im Aufbau seiner Formatversion, und dieser verlangt das LF. Probe: LF entfernt, `stempel.sh check` Exit 1, `spec-abdeckung.sh` Exit 0 mit `Einheit PASS`. | SPEC-545 Anm. 12 Nr. 2 c) und Nr. 3; SPEC-513 Anm. 6 Satz 2 | `tools/repo/spec-abdeckung.sh` · `END { if (NR == 4 && format` | ja — Beispiel `integrationsstatus` in `make spec-abdeckung-selbsttest` | Leser prüft die Geltung schwächer als `stempel.sh` |
| V-2 | LOW | Dasselbe bei der Messdatei: `make coverage-check` nimmt eine Messdatei ohne letztes LF an (Exit 0). Verlangt ist Exit 2, wenn eine Messdatei Nr. 2 nicht folgt, und Nr. 2 schließt den Aufbau ein. Ein fremder Klassenname endet dagegen richtig mit Exit 2. | SPEC-537 Anm. 8 Nr. 2 und Nr. 6 | `build-logic/src/main/java/openiam/abdeckung/Abdeckung.java` · `Files.readAllLines(datei` | ja — Beispiel in `make coverage-fixtures` | wie V-1 |
| V-3 | LOW | Der Diff ändert `harness/sensors/integration-test.md` (Schreiben der Stempel, `STICHPROBE_INTEGRATION`); die Dateitabelle nennt die Datei nicht. Die Änderung selbst ist richtig und nach `AGENTS.md` §4 geschuldet. | Plan slice-486 §3 | Plan slice-486 §3 · Dateitabelle | ja — `git diff --name-only` | Datei im Diff fehlt im Plan |
| V-4 | INFO | „Laufende Zweige“ ist an `slice-566` und `slice-582` geprüft; beide liegen auf `main`. Offen sind jetzt `slice-302`, `slice-317` und `slice-630`. Die Regeln des Abschnitts gelten für sie unverändert, siehe „Folge für andere Zweige“. | Plan slice-486 §3 und §4 | Plan slice-486 §3 · „Laufende Zweige“ | ja — `git worktree list` | Aufzählung eines vergänglichen Zustands |

**Zur Klasse von V-1 und V-2.** F-1 des Reviews war derselbe Rand in `stempel.sh`. Geprüft ist deshalb jeder Leser:
`stempel.sh` (Passprüfung, `check`, `satz`, `integration`) hält das LF; `spec-abdeckung.sh` und `Abdeckung.java` halten
es nicht. Weitere Leser des Aufbaus gibt es nicht. Eine Korrektur umfasst beide, nicht einen.

**Warum LOW.** Beide Fälle entstehen allein von Hand, und kein Inhalt geht verloren. `make gates` lässt sie nicht
durch: Bei einer Test-Einheit fährt die Passprüfung die Einheit neu, und `make stempel-check` ist in jedem Fall rot.
Falsch ist allein die Aussage eines einzeln gerufenen Werkzeugs. Gegen den Plan verstößt keiner der beiden Fälle:
Zelle S12 verlangt für das LF `make stempel-check` und die Passprüfung, Zelle S4 für `make spec-abdeckung` allein die
Prüfsumme.

## DoD-Punkte

Korrektheitskritisch sind die ersten beiden Punkte: Bricht die Bindung von Stempel und Messdatei oder die Gleichheit der
Klassen, gilt ein Ergebnis als `PASS`, das kein Lauf beobachtet hat, oder das Gate nimmt einen fremden Stand frei.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Prüfsumme im Stempel, Stichprobe ändert `stempel/` nicht, S1 bis S17 und G1 belegt | bestätigt | „Rote Belege“; G1 am Endstand selbst gefahren |
| Übersetzung ohne Verlauf, U1 bis U4 | bestätigt | „Einmalige Proben“; Einstellung und U4 am Endstand selbst gefahren |
| ADR `Accepted`, Spezifikation, Beschreibung und Träger im Stand des Codes, Schritt 18, Z1 | bestätigt bis auf V-1 bis V-3 | beide Regeln in Schritt 18 entfernt; Z1 unten |
| Review und unabhängige Verifikation | bestätigt | Review ohne HIGH und MEDIUM, F-1 bis F-3 behoben; dieser Bericht |
| `make gates` grün, `make integration-test` hat jede Einheit neu gestempelt | bestätigt | „Läufe“ |
| E2E je Target einmal auf dem Stand für `main`, `make stempel-check` ohne ungültige Einheit | Läufe bestätigt; §7 ausstehend | „Läufe“; `stempel.sh check` auf `0066583b3` selbst gefahren: Exit 0, kein Hinweis |
| Closure-Notiz, Register, Risiken aus §6 | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Rote Belege

Seit den Mutationen vor dem Review ändert `stempel.sh` allein `messung_vorhanden`, `stempel_lesen` und
`messdatei_form`. Die davon berührten Zellen S2, S3, S9, S10, S11 (Satz) und S12 hat der Implementer nach dem Review
wiederholt. Die übrigen sind hier am Endstand nachgefahren: `tools/repo/stempel-probe.sh` je Mutation in einer
Wegwerfkopie, unverändert 1348 Fälle, 0 abweichend, Exit 0.

| Zelle | Abweichende Fälle | Erste Meldung zum Gegenstand |
|---|---|---|
| S1 | 21 | Stempel mit Prüfsumme der Messdatei |
| S4 | 28 | andere JDK mit Prüfsumme: „uebernommen“, erwartet „gelaufen“ |
| S5 | 2 | Stichprobe, Messung weicht ab: Gruppe nicht byte-gleich |
| S6 | 2 | Herkunft nennt die abgelegte statt der frischen |
| S7 | 24 | Stichprobe, Bericht weicht ab: Stempel liegt noch |
| S8 | 2 | `check`, andere Prüfsumme: Exit 0, erwartet 1 |
| S13 | 2 | `check`, beide Berichtsdateien fehlen: Exit 0, erwartet 1 |
| S14 doppelt, Stelle, Großbuchstaben, Länge | 3, 3, 1, 2 | je Form ihr Fall |
| S15 | 4 | andere Einheit rot: Gruppe nicht byte-gleich |
| S16 | 8 | Gradle rot, Stichprobe `PASS`: Gruppe liegt noch |
| S17 | 28 | unterbrochene Veröffentlichung: Bericht nicht zurückgenommen |

Jede Mutation endet mit Exit 1. Für S4 und S11 an Integrationseinheiten und S4 in `make spec-abdeckung-selbsttest`
tragen die Protokolle des Implementers: Die mutierten Stellen in `integration` und `spec-abdeckung.sh` sind seither
unverändert. U2 hält der vorhandene Fall in `make coverage-fixtures`.

## Einmalige Proben

### U1, U3 und U4

Tragen am Endstand. Sie legen allein `gradle.properties` und `build-logic/` des Baus über zwei feste alte Stände, und
beide sind von `c7fe98e70` bis `0066583b3` unverändert, ebenso `gradle/`, `settings.gradle.kts` und jede Build-Datei.

Protokoll des Implementers: Bau `c7fe98e70`, alter Stand `7850d3dad`, neuer Stand `b049d1788`. Befehl je Schritt:
`./gradlew --no-daemon --offline --dependency-verification strict -I einst.init.gradle classes`, ohne
`-Pkotlin.incremental`; jeder gewertete Schritt Exit 0. „Einstellung“ gilt für alle 44 Projekte mit `openiam.library`.

| Zelle | Seite | Einstellung Kotlin, Java | Ergebnis gegen die frische Übersetzung (3499 Klassen) |
|---|---|---|---|
| U1 | Bau, alter Stand, darüber neuer | nicht inkrementell, nicht inkrementell | 0 Klassen weichen ab |
| U1 | Mutation Kotlin | inkrementell, nicht inkrementell | `RecalculationPreparation` weicht ab |
| U1 | Mutation Java | nicht inkrementell, inkrementell | Protokoll nennt `compileJava` inkrementell |
| U3 | Altbestand, darüber Bau | nicht inkrementell, nicht inkrementell | 0 weichen ab, `:blf-engine:compileJava` läuft |
| U3 | Mutation ohne `inputs.property` | nicht inkrementell, nicht inkrementell | `:blf-engine:compileJava` `UP-TO-DATE` |
| U3 | eigene Reihe, ohne Kotlin-Einstellung | inkrementell, nicht inkrementell | `compileKotlin` `UP-TO-DATE`, `RecalculationPreparation` weicht ab |
| U3 | eigene Reihe, mit Kotlin-Einstellung | nicht inkrementell, nicht inkrementell | `compileKotlin` läuft, 0 weichen ab |
| U4 | zweiter Lauf ohne Änderung | nicht inkrementell, nicht inkrementell | 88 von 88 Tasks aktuell oder ohne Quelle |
| U4 | Mutation `upToDateWhen { false }`, zweiter Lauf | nicht inkrementell, nicht inkrementell | 26 Tasks laufen |

Der abgebrochene Schritt `u3-bau-kotlin` zählt nicht; die eigene Reihe ersetzt ihn.

**Selbst gefahren am Endstand** (Klon von `0066583b3` nach `make gates`, derselbe Befehl): Exit 0, alle 44 Projekte
nicht inkrementell in Kotlin und Java, 88 von 88 Tasks aktuell oder ohne Quelle.

### G1

Befehl: `STICHPROBE=test-referenzanwendung-jdk21 make gates` im Klon, danach `.githooks/pre-push` mit gestellter
Ref-Zeile für `main`, ohne Push.

| Stand | Lauf | Exit | Abweichende Messzeilen | `git status` | Hook |
|---|---|---|---|---|---|
| `85756cb65` (Implementer) | 1 und 2 | 0 und 0 | 4 und 5 | leer, leer | 0 und 0 |
| `0066583b3` (selbst gefahren) | 1 | 0 | 2 | leer | 0 |
| Gegenprobe `5bac22600`, vor dem Bau (Implementer) | 1 | 0 | 2 | Messdatei unter `stempel/` geändert | 1 |

In jedem Lauf nach dem Bau nennt die Herkunft die Datei unter `build/stempel/abdeckung/`, und der Nachweis nennt den
Commit. Ein gestellter Kopf in dieser Datei endet bei `make coverage-check` mit Exit 2; das Gate liest sie also. Der
Lauf auf `0066583b3` belegt zugleich `make gates` auf dem Merge.

### Z1

Protokoll des Implementers: Bau `85756cb65`, Zweigstand `d8e286762`, zusammengeführt `cb7d15bc0`, `stempel/` von der
Seite des Zweigs.

| Seite | Befehl | Exit | Ergebnis |
|---|---|---|---|
| Bau | `make test` | 0 | 44 gelaufen, 0 übernommen |
| Bau | die sieben Targets der Fixture-Sätze | 0 | alle acht Sätze gelaufen |
| Bau | `stempel.sh integration-hash` je Einheit | 0 | alle fünf Hashes weichen vom Stempel ab |
| Bau | `make stempel-check` danach | 0 | gültig |
| Mutation, Eingangsliste ohne `stempel.sh` | `make umzugsbilanz-fixtures` | 0 | Satz mit altem Stempel als passend erkannt (`stichprobe`) |

Am Endstand nachgerechnet: Von den 57 Stempeln auf `main` @ `1ef8d8a37` nennt keiner den Hash, den der Stempel derselben
Einheit auf `0066583b3` nennt. Dass diese gelten, zeigen `make gates` und `stempel.sh check`. Damit wird nach dem Merge
kein alter Stempel übernommen, auch keiner einer Integrations- oder Generator-Einheit.

## F-1 bis F-3 gegen den Code

- **F-1:** behoben. `messdatei_form` prüft Klassenname und LF, `stempel_lesen` das LF; Passprüfung und `check` rufen
  dieselbe Funktion. Der Rand außerhalb von `stempel.sh` ist V-1 und V-2.
- **F-2:** behoben; die Beschreibung nennt `make integration-test`.
- **F-3:** behoben; beide Zeilen im Gate-Index binden die ADR.

## Testaufbau `AustrittUeberAlleModuleTest` (`c92979759`)

Die Zusagen sind erhalten: jede Modultabelle trägt vor dem Löschen je eine Zeile von A, danach keine von A und eine
von B. Die Prüfungen und die Menge der Tabellen sind unverändert, `eraseTenant` läuft auf jedem Speicher bis 0. Der
neue Zustand der Mandanten entleert den Fall nicht: Der Archivversand überspringt sie (`MarkArchiveDelivery` prüft
`erasureStartedAt`), und die Referenzanwendung startet keinen Löschlauf, der A oder B neben dem Test leert. Das Fenster
von 3 s macht die alte Fassung rot und die neue grün. Das Urteil über die Änderung selbst trifft das gesonderte Review.

## Läufe

| Lauf | Stand | Exit | Ergebnis |
|---|---|---|---|
| `make test` | `1763a3f5e` | 0 | 4 von 52 Einheiten übernommen, alle Fälle `PASS` |
| `make contract-test` | `acef1788c` | 0 | 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `9730c7bd7` | 0 | alle 5 Einheiten gelaufen |
| `make integration-test` | `acef1788c` | 0 | 3 gelaufen, 1 Stichprobe, 1 übernommen; 195 Fälle, keiner übersprungen |
| `make e2e-embedded` | `702cb39e5` | 0 | 237 Fälle, keiner übersprungen |
| `make keycloak-e2e-embedded` | `702cb39e5` | 0 | 15 Fälle (14 und 1), keiner übersprungen |
| `make spec-abdeckung`, `make gates` | `702cb39e5` | 0 | — |
| `make gates` (selbst gefahren) | `0066583b3` | 0 | Arbeitsbaum danach unverändert |
| `spec-abdeckung.sh` (selbst gefahren) | `0066583b3` | 0 | 0 Befunde, Matrix unverändert |

Von `702cb39e5` bis `0066583b3` ändern sich allein Dateien unter `docs/`, `spec/` und `stempel/`. Das ist die Ausnahme
nach SPEC-542 Anm. 10 Nr. 6; die E2E-Läufe gelten für den Merge. Bringt der Zweig oder `main` vor dem Merge eine Datei
außerhalb der Ausnahme, laufen beide erneut.

**Merge:** Der Diff von `spec/specification.md` hat gegen beide Eltern genau den Umfang der jeweils anderen Seite
(65 und 46 Zeilen, 727 und 255 Zeilen). Es ist nichts verloren und nichts dazugekommen.

## Folge für andere Zweige

Der Plan nennt sie in §3 „Laufende Zweige“ und §6: Kein Stempel aus der Zeit davor gilt, der Zweite fährt
`make gates` und `make integration-test` einmal ganz, Konflikte unter `stempel/` löst der Merge-Treiber, und der Lauf
dieses Slice meldet sich bei den offenen Zweigen. Das stimmt mit Z1 überein. Offen sind `slice-302`, `slice-317` und
`slice-630`; keiner ändert `stempel.sh`, die Proben, `build-logic/`, `gradle.properties` oder die Abdeckung.

## Plan gegen Code

Jede Datei des Diffs steht in §3 bis auf V-3. `.githooks/pre-push`, `tools/harness/record-gates.sh`, `.gitattributes`
und `repo.mk` sind gegen `main` unverändert, wie zugesagt. Untergrenzen und Ausnahmen der Abdeckung sind unverändert.

## Restrisiken

- Messdatei und Prüfsumme beide von Hand geändert: akzeptiertes Negativ der ADR, sichtbar im Diff.
- Der Wert eines Moduls schwankt mit der Stichprobe; reißt er eine Untergrenze, greift der Re-Evaluierungs-Trigger.
- Eine kleine Änderung übersetzt ihr Projekt ganz; der Aufwand dafür ist nicht gemessen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Leser prüft die Geltung schwächer als `stempel.sh` · Datei im Diff fehlt im Plan ·
Aufzählung eines vergänglichen Zustands

## Verdikt

**Merge-blockierend:** nein. Prüfsumme, Stichprobe und Übersetzung erfüllen DoD, ADR und Spezifikation am Endstand.

- **V-1 und V-2** gehören zusammen in eine Korrektur mit je einem Beispiel. V-2 ändert `build-logic/` und entwertet
  damit jeden Test-Stempel, verlangt also `make gates`, `make integration-test` und beide E2E-Targets neu. Empfehlung:
  in diesem Slice nur, wenn das gesonderte Review ohnehin Code ändert; sonst ein Slice in `open/`, den §7 nennt.
- **V-3 und V-4** behebt die Closure im Plan.

**Übergabe:** an den Planner für die Closure.

## Nachtrag: Nachschau zu V-1 bis V-3

**Datum:** 2026-12-23. **Umfang:** allein die Korrekturen `fe0faf8d9`, `32a527c97` und `f5773a187`, geprüft am Stand
`1d2b334bd`, dazu die Schlussläufe danach. Keine neue Runde über den übrigen Slice.

**Ergebnis:** V-1, V-2 und V-3 sind behoben. Kein neuer Befund.

| ID | Korrektur | Eigener Beleg |
|---|---|---|
| V-1 | `tools/repo/spec-abdeckung.sh` verwirft einen Integrationsstempel, dessen letzte Zeile kein LF trägt; die Matrix nennt `Stempelform ungültig` | Beispiel `integrationsstatus` grün; Mutation `integrationsstempel-ohne-letztes-lf` rot in diesem Beispiel |
| V-2 | `Abdeckung.java` trennt allein an LF und verwirft eine Messdatei ohne letztes LF; `make coverage-check` endet mit Exit 2 | `coverage-fixtures.sh` mit der Korrektur Exit 0; ohne die Prüfung des LF Exit 1 mit Befund `ohne-letztes-lf`; mit dem Leser vor der Korrektur Exit 1 mit Befund an `ohne-letztes-lf` und `zeilenende-crlf` |
| V-3 | Die Dateitabelle nennt `harness/sensors/integration-test.md` und `tools/repo/coverage-fixtures.sh`; die Zeilen der Leser und der Beispiele sowie Zelle S12 beschreiben die Prüfung des LF | Abgleich mit `git diff --name-only` |

Die Mutationen liefen in einer Wegwerfkopie von `1d2b334bd`, die gelöscht ist. Aus dem Selbsttest von
`spec-abdeckung` lief dort allein das eine Beispiel mit der einen Mutation; den vollen Satz (75 Beispiele, 120
Mutationen, `PASS`) belegt das Protokoll von `make gates`.

**U1, U3 und U4 sind nicht zu wiederholen.** Sie messen die Übersetzung der Hauptquellen und hängen an
`gradle.properties`, `build-logic/src/main/kotlin/openiam.library.gradle.kts` und den übrigen Build-Dateien. Von
`c7fe98e70` bis `1d2b334bd` ändert sich darunter allein `Abdeckung.java`, der Leser der Messdatei. Er übersetzt nichts
und stellt keinen Übersetzungs-Task ein; auch der Merge mit slice-630 ändert keine Build-Datei.

**Schlussläufe nach der Korrektur**, aus den Protokollen gelesen, nicht wiederholt:

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test` | `f5773a187` | Exit 0 |
| `make contract-test` | `7fcbe1488` | Exit 0 |
| `make integration-test` | `7fcbe1488` | Exit 0 |
| `make spec-abdeckung` | `513d43d0b` | Exit 0, 0 Befunde |
| `make e2e-embedded` | `513d43d0b` | Exit 0 |
| `make keycloak-e2e-embedded` | `513d43d0b` | Exit 0 |
| `make gates` | `513d43d0b` | Exit 0 |

Keiner dieser Läufe änderte eine Datei außerhalb von `stempel/`. Nach `513d43d0b` ändern sich bis `83db73434` (Merge
von `main`) allein Stempel, Dokumente und Spezifikation; das löst nach `SPEC-542` Anm. 10 keinen neuen
E2E-Lauf aus. `stempel.sh check` endet auf `83db73434` mit Exit 0 und ohne Hinweis. `make gates` ist auf diesem Merge
nicht belegt; den Lauf für den Stand, der nach `main` geht, schuldet die Closure.

**Verdikt:** bestätigt.
