# Review-Report: slice-341-postgresql-archiv-abdecken — 2026-12-16

**Review-Art:** Code gegen Plan und Konventionen mit Nachschau des Slice-Plans.

**Gegenstand:** Teillieferung zur Unit-Abdeckung des PostgreSQL-Archivs.
Veröffentlichungsbasis ist der Hauptzweigstand `67be3d205`. Geprüft wurden die folgenden festen Worktree-Stände.

- Erstprüfung `f250f2cbf..f430fd077`.
- Nachschau zu F-1 bis F-3 auf `f430fd077..cdf21c9ad`.
- Nachschau zum zusätzlichen Unit-Fall auf `cdf21c9ad..21a00b3ca`.

Der gemeinsame Vorgänger von `67be3d205` und `21a00b3ca` ist `f250f2cbf`. Ein Pfadvergleich gegen
diesen Vorgänger zeigt keine Überschneidung zwischen den Änderungen auf der Hauptbasis und im Teillieferungszweig.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- `slice-341-postgresql-archiv-abdecken` §1–§7, `wave-011-testabdeckung`, Roadmap-Zeile `wave-007-kompositionen`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- `ARC-102`, `SPEC-267` Nr. 1–8 und Nr. 11, `SPEC-411` Nr. 1 und 3–9, `SPEC-416`, `SPEC-417`,
  `SPEC-539` und `SPEC-542` Anm. 10.
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1, 2, 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §4 und §6. Archiv-Parallelplanreviews vom 15. Dezember sowie Reviews der Slices 347 und 348.

---

## Findings

Das Schema folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.
Die Findings entstanden in der Erstprüfung von `f430fd077`.

### F-1 · MEDIUM

- **Befund** — Die Fallliste der beiden nativen Standardprofil-Fälle kann als Nachweis der wirksamen Einstellung für
  `archive` gelesen werden. Beide Fälle führen das Standardprofil aus.
- **Quelle** — `SPEC-267` Nr. 11 c), `AGENTS.md` §3.7 und Slice-Plan §3 und §7.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1.
- **Pfad** — `ArchiveIntegrationTest.kt` · „direkt eingetragene Serverblätter unterliegen Schlüsselprofil und REQUIRE“
  und „TLS lehnt fremde Kette falschen Namen und Sperrstatus mit unveränderten Daten ab“, jeweils Tag zu Nr. 11 c).
- **Verifizierbar** — nein. `make spec-abdeckung` prüft die Tag-Form. Die Semantik ergibt sich aus den Fallkörpern.
- **Klasse** — Tag nennt mehr, als der Fall prüft.
- **Nachschau auf `cdf21c9ad`** — behoben. Die Falltags und §3 nennen die Standardprofil-Festlegungen Nr. 6 und 7.
  §7 führt die Produktbindung nach Nr. 11 als offene Aufgabe.

### F-2 · MEDIUM

- **Befund** — §7 weist die offene Betreiberbindung der Welle 007 zu. Der Auftrag fehlt in der Startgrundlage
  der Welle und kann bei ihrer Eröffnung übergangen werden.
- **Quelle** — Slice-Plan §6 und §7 sowie `v7.0.0` · `regelwerk/modul-06-roadmap.md`
  §Roadmap-Struktur: fünf Abschnitte und `regelwerk/modul-05-planning-harness.md`
  §Offene Risiken werden bei Closure aufgelöst.
- **Pfad** — Slice-Plan §7 „Die Roadmap-Fortschreibung gehört zur Closure“ und `roadmap.md`
  · Zeile `wave-007-kompositionen`.
- **Verifizierbar** — nein. Der statische Vergleich verbindet §7 mit der Roadmap-Zeile.
- **Klasse** — Offener Vertragsrest ohne Eintrag am künftigen Träger.
- **Nachschau auf `cdf21c9ad`** — Zuordnung behoben. Die Roadmap-Zeile nennt die Eröffnung der Welle als Trigger
  für die aufgelöste Betreiberkonfiguration von `archive` und den Nachweis der Rangfolge nach Nr. 11 b)–d), f).

### F-3 · MEDIUM

- **Befund** — Das KDoc nennt die Wahl des Vertrauensankers als beobachtetes Ergebnis. Die Assertions vergleichen
  die Protokollbezeichnung `TLS`. Dieses Ergebnis bleibt bei einer falschen Ankerwahl gleich.
- **Quelle** — `SPEC-267` Nr. 7, `AGENTS.md` §3.7 und Slice-Plan §3.
- **Pfad** — `ArchiveTrustProfileTest.kt` · „Der Archivkontext verwendet Plattformanker oder ausdrücklich
  gebundene CA-Anker“ und `assertEquals("TLS", ArchiveTlsProfile(anchors).context().protocol)`.
- **Verifizierbar** — nein. Den Aufbau mit beiden Eingängen prüft der Unit-Fall.
  Die tatsächliche Vertrauensentscheidung beobachtet die native Archiveinheit.
- **Klasse** — Tag nennt mehr, als der Fall prüft.
- **Nachschau auf `cdf21c9ad`** — behoben. Das KDoc beschreibt je einen erzeugten TLS-Kontext mit
  Standardkonfiguration und übergebenem CA-Speicher.

### F-4 · MEDIUM

- **Befund** — §2 lässt bei weniger als 80 % einen vermessenen Abstand mit Träger zu. §5 verlangt als
  Closure-Trigger eine dafür ursächliche Spec-Lücke. §7 ordnet die offenen Zeilen bestehenden nativen Wirkungen
  und Plattformgrenzen zu. Den TLS-Kompositionsrest führt §7 als eigene Aufgabe.
- **Quelle** — Slice-Plan §2, §5 und §7.
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 und 2.
- **Pfad** — Slice-Plan „mindestens 80 % der Zeilen oder §7 nennt die Spec-Lücke, die es verhindert“
  und „ist ein eigener Vertragsrest“.
- **Verifizierbar** — nein. `make coverage-check` misst den Abstand und prüft die Untergrenze.
  Der Vergleich der beiden Abschlussbedingungen ist Teil des Reviews.
- **Klasse** — Plan widerspricht sich selbst.
- **Nachschau auf `21a00b3ca`** — offen. Der zusätzliche Unit-Fall verkleinert den Abstand zum Ziel.
  Die unterschiedliche Abschlussbedingung in §2 und §5 besteht fort.

## Negativbefunde

### Erstprüfung auf `f430fd077`

- §2 erlaubt die in §3 beschriebenen internen Testnähte. Der öffentliche Konstruktor behält Konfiguration,
  SecretProvider, TLS-Profil und Uhr. Der Produktionspfad verwendet weiterhin die reale JDBC-Bindung.
- Der Vergleich der SQL-Anweisungen und der Bindung hält Mandant, Rolle, Filter, Schlüssel, Sortierung,
  Seitenanker und Zeitrest. Der ergänzte native Bestandsfall beobachtet zwei Mandanten vor und nach dem Schreiben.
- Der Transaktionsrahmen meldet Erfolg nach Commit. Der Fehlerpfad enthält Rollback und behält die Klassifikation
  am SQL-Fehler, einschließlich der Unterscheidung zwischen Initialisierung und Betrieb.
- Im produktiven TLS-Pfad bleiben Prüfung der Gegenstelle und Profilparameter erhalten.
  F-1 und F-3 betreffen die Zuordnung der Testbelege.
- `SPEC-539` und Gate-Konfiguration führen auf dem Prüfstand beide 70 %. Sämtliche Archivklassen bleiben im
  Nenner. Die Sensor-Tabelle und die Sensor-Beschreibungen halten die Unit- und Integrationsbindung fest.

### Nachschau auf `21a00b3ca`

- `ArchiveConnectionTest.kt` · `meldetFehlendesSchreibrollenSecretAmOeffentlichenKonstruktor` verwendet eine gültige
  Konfiguration und den öffentlichen Konstruktor. Der Fall beobachtet genau eine Auflösung der Schreibrolle,
  `ARCHIVE_CONFIGURATION_INVALID`, das Fehlen des synthetischen Markers in der Meldung und eine leere Fehlerursache.
  Die Assertions tragen den Tag zu `SPEC-411` Nr. 7.
- In `ArchiveConnection.kt` wird der Login vor dem Treiberaufruf ausgewertet. Damit endet der beobachtete Pfad
  bei der fehlgeschlagenen Secret-Auflösung. Die Ausführung benötigt keinen laufenden Dienst.
- Die Nachschau betrifft Test, Plan, Sensor-Zeile, Sensor-Beschreibung, Matrix und Stempel. Die Matrix enthält für
  `SPEC-411` einen zusätzlichen Unit-Fall. Es gab keine neuen Findings im Diff des zusätzlichen Falls.
- Der Pfadvergleich der Teillieferung trifft weder `referenzanwendung/` noch den in `SPEC-513` Anm. 6 Nr. 3
  definierten Rahmen oder die E2E-Skripte aus `SPEC-542` Anm. 10 Nr. 7.

## Laufbelege

`git diff --check` meldete für alle drei Vergleichsbereiche Exit 0. Die folgenden Prüfläufe stammen vom Implementer.

- Auf `f430fd077` bestanden je 35 Archiv-Unit-Fälle auf JDK 21 und 25, 558 Vertragsfälle und sieben native
  Archivfälle. Erfasst wurden 291 von 392 Zeilen (74,2 %).
- `slice-341/zuordnung-f430fd077` belegt zur Nachschau auf `cdf21c9ad` 2.164 Matrix-Fälle ohne Formbefund,
  558 bestandene Vertragsfälle und einen neuen Archiv-Integrationsstempel mit dem Hash `61eb9b9c…`.
- `slice-341/unit-zugang-cdf21c9ad/unit.log` belegt auf `21a00b3ca` frische PASS der Archiv-Unit-Einheiten
  auf JDK 21 und 25. Die Stempel tragen `801f6b95…` und `0ce7618f…`. Die Matrix führt 2.165 Fälle und
  0 Formbefunde. Die Messung erfasst 297 von 392 Zeilen (75,7 %) und 150 von 177 Zweigen (84,7 %).
- `vertrag.log` im selben Laufordner meldet 558 bestandene Verträge. `archiv-integration.log` belegt den
  frischen nativen PASS mit dem im Commit enthaltenen Hash `539f5e9e…` und den übernommenen DDL-PASS.
  `doku.log` und `stempel.log` belegen 0 Dokumentationsbefunde und gültige Stempel.

**Laufgrenze** — Der Implementer meldete einen kurzen Python-Editierschritt außerhalb des verpflichtenden
Speicher-Scopes. Die ersten temporären Reviewer-Editierschritte mit Python erfolgten ebenfalls außerhalb dieses
Scopes. Die regulären Prüfläufe führte der Implementer mit Speicherdeckel und Zeitlimit aus. Die Nachschauen und
die Finalisierung dieses Berichts verwendeten Git und vorhandene Belege.

## Summary

| Kategorie | Erstprüfung | Behoben | Offen |
|---|---:|---:|---:|
| HIGH | 0 | 0 | 0 |
| MEDIUM | 4 | 3 | 1 |
| LOW | 0 | 0 | 0 |
| INFO | 0 | 0 | 0 |

**Finding-Klassen dieses Laufs** — Tag nennt mehr, als der Fall prüft ·
Offener Vertragsrest ohne Eintrag am künftigen Träger · Plan widerspricht sich selbst.

## Verdikt

**Code-Freigabe der Teillieferung** — erteilt für den geprüften Diff bis `21a00b3ca`. Das Vollgate für den Stand
auf der Veröffentlichungsbasis `67be3d205` steht noch aus. Die unabhängige Verifikation folgt getrennt.

**Slice-Abschluss** — offen. Die Hauptbasis `67be3d205` setzt für das Archiv 0 %. Der Lauf prüfte die
Untergrenze des Prüfstands von 70 % und weist für die erreichten 75,7 % auf die nächste Sperrklinke von 75 % hin.
Bis zum Ziel von 80 % fehlen im vollen Nenner 17 gedeckte Zeilen. F-4 und die 27 offenen Gegenproben bleiben
Teil der Slice-Closure. Für DoD und Lifecycle enthält dieses Review keine Freigabe.
