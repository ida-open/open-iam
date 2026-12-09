# Nachverifikation von Slice 181 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** Testbindung auf `e8107c934` und Integrationsstand
`8ff4e7d7bcaa207d4051ddcce3d8a9f5ed713732`. Der erste Verifikationslauf prüfte den Produktstand
`7fe5909cf` und den Integrationsstand `b7f6ffc0`.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Prüfkontext:** `slice-181` §1 bis §7, `SPEC-125`, `SPEC-428`, `SPEC-440`, `SPEC-441`, `SPEC-443`,
`AGENTS.md` §3.6 und §6 sowie
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Korrektur des Gate-Befunds

Der erste Vollgate-Lauf meldete `shape-unlisted` für die neuen Projektabhängigkeiten
`:blf-testing` und `:blf-security` im Engine-Build. `e8107c93` bindet die vier Objektport-Dateien
im Testquellsatz von `blf-testing`. Der Engine-Build verwendet wieder die drei bisher zugelassenen
Projektabhängigkeiten. Die Testbindung von `:blf-engine` und `:blf-security` entspricht dem bestehenden
Modulvertrag des Testkits. Die Architekturregeln bleiben bytegleich. Die Vorabprüfung
`make architecture-check` auf `8ff4e7d7` meldete null Befunde.

Die Testfactory ruft weiterhin den echten `ObjectComponent` mit denselben OCP- und OQP-Szenarien auf.
Der neue Aufbau verwendet den produktiven `DefaultCommandLedger` und die gemeinsame `MemoryDatabase`
für Objekt-, Relations-, Audit-, Outbox- und Befehlsdaten. Die Orakel beobachten festgeschriebene
Speicherwerte. Im Grenzfall eines Abschlussauditfehlers vergleichen sie nach der erwarteten Abweisung
Objekt, Relation, Outbox, Befehlsdaten und Audit. Die gezielt vorbereiteten Fälle legen Tresorhistorie,
Urheber, Aufträge und Berechnungsvermerke jetzt über die Speicherports der Fixture an. Der im Engine-Modul
verbleibende private Ledger-Aufbau betrifft dessen eigene Writer- und Digest-Prüfungen.

## Zuordnung der Produktbelege

`7fe5909c` und `e8107c93` sind Vorfahren von `8ff4e7d7`. Von `7fe5909c` bis `e8107c93`
ändern sich die `build.gradle.kts`-Dateien von Engine und Testkit, die privaten Engine-Testaufbauten
in `InMemory.kt` und `ObjectComponentTest.kt`, die bisherigen `InMemoryRelations.kt`- und
`ObjectPort*`-Testdateien sowie `slice-181` und `harness/README.md`. Ab `e8107c93` folgen
Planungs- und Review-Dokumente, Nachbarslice-Änderungen in `spec/specification.md` und aus
`main` übernommene Stempel. Kein Commit in dieser Strecke ändert den Produktquellsatz,
die Durchstichquellen, Durchstichskripte oder die gepinnte Gradle-Konfiguration.

Die auf `7fe5909c` protokollierten drei Durchstiche haben den identischen Produktpfad ausgeführt.
`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten dort
jeweils mit Exit 0. Die XML-Suites führen 215 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen
Ende-zu-Ende-Fall, jeweils ohne Fehlschläge, Fehler und ausgelassene Tests. Der Erstbericht
nennt die drei PostgreSQL-Sperrfälle, Legacy-Löschung und Replikatfreigabe. Die Zuordnung
dieser Belege folgt dem konkreten Stand- und Dateidiff nach `AGENTS.md` §6.

## Verschobene Test-Suites

Die integrierten JUnit-Berichte auf `8ff4e7d7` enthalten auf beiden JDKs exakt die erwarteten
`OCP-SC-01` bis `OCP-SC-16` und `OQP-SC-01` bis `OQP-SC-07`, außerdem je 16 Grenzfälle und
drei Replay- und Digest-Fälle. Alle bestanden ohne ausgelassene Fälle. Die drei rohen XML-Suites
je JDK tragen das Paket `io.github.pt9912.openiam.blf.testing` im Namen:
`ObjectPortKernelContractTest`, `ObjectPortMutationBoundaryTest` und `ObjectPortDeletionReplayTest`.

Die Transaktions- und Mandantengrenze liegt im neuen Speicheraufbau auch in `MemoryDatabase` und
`MemoryUnitOfWork`. Die sieben früheren Gegenproben bleiben im Erstbericht am dortigen Stand
verankert. Die Nachprüfung der verschobenen Tests prüft insbesondere, ob die beobachteten
Festschreibungen und Mandanten auch in der neuen Fixture abweichen, wenn der Produktpfad bricht.

## Gegenproben auf dem neuen Testpfad

Der fokussierte Mutationslauf auf `8ff4e7d7` führte die beiden verschobenen Kernklassen aus.
Der Patch hat SHA-256 `2f8d5e972bfd7000ae57135691a9ab7cf409087fdefce47deda68e2fee8dc175`.
Für die Mandantenprobe routet er den Aufruf aus B vor der Transaktion bewusst nach A.
Dadurch vergleicht der Fall die fachlichen Ergebnisse beider Mandanten auch bei gebundener
Scope-Prüfung im Speicher. Die übrigen sechs Mutationen entsprechen dem ersten Lauf.

| Zusage | Beobachtete Assertion |
|---|---|
| Löschversion | `OCP-SC-06` liest Version 3 anstelle von 4. |
| Eingehende Referenz | `OCP-SC-07` sieht `OBJECT_NOT_FOUND` anstelle von `OBJECT_REFERENCED`. |
| Mindestkardinalität | `OCP-SC-10` beobachtet eine bestätigte Anlage ohne die erforderliche Relation. |
| Mandantentrennung | `OCP-SC-16` beobachtet nach dem Update in A beim Lesen aus B das veränderte Objekt. |
| Cursor | `OQP-SC-02` liest null am Ende der ersten und damit keine zweite Seite. |
| Limit | `OQP-SC-03` weist die Abweichung von Seiten mit 100 und einem Eintrag aus. |
| Atomarität | Der Abschlussauditfall meldet an Zeile 310 den festgeschriebenen Objektzustand nach der erwarteten Abweisung. |

`make test` endete im Wegwerfklon wie erwartet mit Exit 2 und 16 roten von 39 fokussierten Fällen.
Die rohen XML-Suites `TEST-io.github.pt9912.openiam.blf.testing.ObjectPortKernelContractTest.xml` und
`TEST-io.github.pt9912.openiam.blf.testing.ObjectPortMutationBoundaryTest.xml` enthalten die
sieben gezielten Fehlschläge. Im grünen Referenzlauf prüft der Abschlussauditfall nach dem Objekt
auch Relation, Outbox, Befehlsdaten und Audit.

## Vollgate und Verdikt

`make gates` endete auf `8ff4e7d7` mit Exit 0. Der Gate-Nachweis nennt denselben Commit.
Architektur und SOLID meldeten null Befunde. Die Vertragsprüfung meldete 556 PASS und null
FAIL. Die Stempelprobe meldete 254 erwartete Ergebnisse ohne Abweichung. Im unabhängigen
Prüfklon waren `git diff --check` und `make docs-check` grün.

Die technische DoD für Slice 181 ist auf `8ff4e7d7` erfüllt. Die drei Produktdurchstiche, die
unveränderten fachlichen Grenzen aus dem Erstbericht, die Korrektur der Testbindung und die
Gegenproben im verschobenen Modul tragen die Freigabe. Die Closure hält die Ausgänge,
den Registerbezug und die Folge-Slices fest.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
