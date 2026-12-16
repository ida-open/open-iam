# Verifikation der Teillieferung zu Slice 341 — 2026-12-16

**Review-Art:** Verifikation der gelieferten Teilmenge gegen Plan, Definition of Done und Liefergrenzen.

**Gegenstand:** `slice-341`, öffentliche Basis `f250f2cbf` und Prüfstand `21a00b3ca`.
Nachschau der Sperrklinke auf `40617957e`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 341 §1–3 und §5–7. `SPEC-267`, `SPEC-411` Nr. 3–9, `SPEC-416`, `SPEC-417`,
  `SPEC-539` und `SPEC-542` Anm. 10.
- Vertrag für Ablage und Mandantentrennung.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Maßgabe für Untergrenze und Unit-Messung.
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md).
- Bindung der Teststufen, Kennungen und Läufe an der Closure.
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Review auf `f430fd077`, Nachschau `cdf21c9ad`, Review der Teillieferung `21a00b3ca`
  und Spec-Nachreview auf `40617957e`.
  Implementer-Belege unter `.harness/state/runs/slice-341/unit-zugang-cdf21c9ad/` im Archiv-Arbeitsbaum.
  `AGENTS.md` §4 und §6, `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee.

## Findings

**V-1 · MEDIUM · Abdeckungs-Untergrenze auf veraltetem Messstand.**
Die Archiv-Untergrenze steigt gegenüber der öffentlichen Basis erstmals von 0 % auf 70 %. Auf `21a00b3ca`
melden `make coverage-check` und das zugehörige Protokoll 75,7 % sowie die daraus folgende Untergrenze von 75 %.
`SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen übereinstimmend 70 % aus der früheren Messung mit
74,2 %. Für die Anhebung dieser Teillieferung sind beide Stellen und die Historie an der aktuellen Messung
auszurichten. Der Persistenzwert von 40 % bleibt dabei erhalten.

## Nachschau des Befunds V-1

Auf `40617957e5499cf43774ae996ceddbab78365def` führen `SPEC-539` und die Gate-Konfiguration die
Untergrenzen bytegleich. Das Archiv steht bei 75 %, die Persistenz bei 40 %. Die Spec-Historie verankert
die Archiv-Anhebung auf 75 % am 16. Dezember. Der Slice-Plan führt die korrigierte Sperrklinke in §7.

`untergrenze-21a00b3ca/abdeckung.log` meldet 297 von 392 Zeilen (75,7 %) und PASS bei 75 %.
Es gibt 0 Unterschreitungen unter den 22 Modulen. `doku.log` bestätigt 0 Befunde und Pin-Synchronität.
Der Git-Abgleich zeigt unveränderte Quell-, Rahmen-, Compose- und DDL-Eingänge der nativen Einheiten.
Die Spezifikationsänderung betrifft allein `SPEC-539` und die Historie. Die Stempel bleiben bytegleich.
V-1 ist behoben. `git diff --check 21a00b3ca..40617957e` ist grün.

## Abgleich mit der gelieferten Teilmenge

- **Ablage.** `PostgresArchiveTest` beobachtet typisierte Lösch- und Vermerkaufträge, Objektbezug,
  Digest, exklusiven Seitenanker und getrennte Mandanten. Der neue native Bestandsfall prüft den
  jeweiligen Mandanten vor und nach Einträgen in der realen Archiveinheit.
- **Verbindung, Transaktionen und TLS.** `ArchiveConnectionTest` prüft die Rollenauflösung, Commit und
  Rückabwicklung an `ArchiveSession`. Socket- und Trust-Tests beobachten Profilparameter und Delegation.
  Der neue Startfall verwendet den öffentlichen Konstruktor mit gültiger Konfiguration. Er beobachtet
  genau eine Secret-Auflösung für die Schreibrolle und `ARCHIVE_CONFIGURATION_INVALID` ohne
  Secret-Wert oder Fehlerursache. Die Auflösung endet vor JDBC. Der Tag zu `SPEC-411` Nr. 7 entspricht
  dem beobachteten Ausgang. Die Integration trägt PostgreSQL- und TLS-Wirkungen.
- **Konfiguration.** Die regulären Unit-Fälle prüfen fehlende Angaben, getrennte Rollenreferenzen und die
  inklusiven Grenzen der Verbindungs- und Anweisungsbudgets. Die echten Aufträge der Archivlogik liegen
  vor den JDBC-Bindepositionen und der SQL-Ausführung.
- **Liefergrenzen und Sensorbindung.** Der Hauptcode-Diff bleibt in der in §3 benannten Testnaht des
  Archivmoduls. Der öffentliche Konstruktor behält die bisherige Signatur und bindet JDBC.
  Öffentliche Ports, DDL, Compose und Gradle-Bindung sind unverändert. `harness/README.md` und die
  Sensorbeschreibungen zu Unit und Integration benennen die neue Fallbindung. Der E2E-Pfadabgleich
  erfasst keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

## Laufbelege

- Die JUnit-Berichte enthalten je 36 Archiv-Unit-Fälle auf JDK 21 und 25. Je Lauf stehen 0 Fehler und
  0 Auslassungen. Der neue Startfall steht in beiden Berichten. Die in `unit.log` beobachteten
  Eingangs-Hashes entsprechen den Unit-Stempeln des Git-Stands.
- `make coverage-check` meldet 297 von 392 Zeilen (75,7 %) und 150 von 177 Zweigen. Die 22 Modulprüfungen
  sind grün. Die Messung zählt alle Archivklassen. Die Zeilenzahl stieg gegenüber der vorigen Messung um
  sechs. Das Ziel von 80 % verlangt im gemessenen Nenner 314 Zeilen.
- Die native Archiv-JUnit-Suite enthält 7 bestandene Fälle. `archiv-integration.log` protokolliert den
  frischen Lauf zum Git-Stempel `539f5e9e…` sowie die Übernahme des passenden DDL-PASS `e6e0634a…`.
  `make contract-test` meldet 558 PASS. Das Stempelprotokoll meldet gültige Stempel.
- Die Matrix hat 2.165 Fälle mit Kennung und 0 Formbefunde. `make docs-check-host` meldet 0 Befunde.
  `git diff --check f250f2cbf..21a00b3ca` ist grün. Dieser Verifikationslauf liest Git und die
  vorhandenen Belege. Er startet keine neuen Builds oder Gegenproben.

## Offene Abschlussbedingungen

- Bis zum Zeilenziel fehlen 17 Unit-Zeilen. Die verbleibende Coverage-Lücke und der eigenständige
  Kompositionsnachweis für das konfigurierbare `archive`-Profil bleiben getrennt. Der Profil-Nachweis
  hat seinen Träger in Welle 007. Er erklärt den gemessenen Abdeckungsabstand nicht.
- Die bestehende DoD bindet die Gegenproben einzeln. Laut Arbeitsinventar stehen 27 Varianten aus.
  Historische Gegenproben und reguläre Unit- und Integrationsbelege bleiben auf ihre jeweilige Zusage
  und ihren jeweiligen Prüfstand begrenzt. Die Teillieferung ändert die bestehende DoD und den
  Lifecycle nicht.
- Nach der Zusammenführung gehören frisch erzeugte Matrix, gültige Einheitenstempel und das exakte
  Vollgate zum Push-Nachweis. Diese Prüfungen stehen für den endgültigen Liefer-Commit aus.

## Verdikt

Die Testfälle, interne Naht und vorhandenen Laufbelege tragen die Teillieferung auf `40617957e`.
Die Freigabe zur Veröffentlichung setzt den Nachweis auf dem endgültigen Liefer-Commit voraus.
Die Slice-Closure bleibt offen.
