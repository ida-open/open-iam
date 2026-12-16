# Review-Report: slice-466 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `d0cda469b35d89f74f7acd0f2878c6b3fc1bafb3` bis zum technischen
Kandidaten `a8f98681b9bf92f6b468020767bd10682eee61e9`.
Die Erstsichtung prüfte zwei vorbereitete Testdateien auf der veröffentlichten Basis `a364faa3a`.
Die Korrekturprüfung folgte auf dem festen Messstand `dbeac13af`. Der offizielle Quellstand `12e4b1284`
übernimmt die geprüften Testdateien. Der technische Kandidat ergänzt deren Matrix und Stempel.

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

- Slice 466 §1 und §3, Welle 011 §3 und §5 sowie die Referenznachweise der Slices 353 und 465.
- `SPEC-256` Nr. 2, Nr. 2 c) und Nr. 6, `SPEC-470` Nr. 7, `SPEC-538`, `SPEC-539`, `SPEC-542` Anm. 10 und
  `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-009`, `ARC-069` und `ARC-103` für Persistenzadapter, Referenzanwendung und Lebenszyklus.
  [Architektur](../../spec/architecture.md)
- [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.6 bis §3.8, §4 und §6 sowie die Vorgängerbefunde für
  [Slice 353](2026-12-16-slice-353-abschluss-review.md) und [Slice 465](2026-12-16-slice-465-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Tag nennt mehr als der Fall prüft

- **Befund.** In der Erstsichtung prüfte der Herkunftsfall die Zeile `provenance: { type: json }` im gesamten YAML-Text.
  Verschiebt die gemeinsam von Projektion und Planvalidierung genutzte Ausgabe die Zeile in ein anderes Mapping
  derselben Tabelle, können die Textprüfung und der Aufruf des Quelllieferanten weiterhin gelingen.
- **Quelle.** `AGENTS.md` §3.7 und `SPEC-256` Nr. 2 c).
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad.** `ObjectVersionProvenanceUpgradePlanTest.kt` in der Messkopie auf `a364faa3a` · `target.contains(column)`
  und `assertEquals(source, target.replace(column, ""))`.
- **Durch ein Gate verifizierbar.** Nein. Die Matrix prüft die Tag-Stelle. Die Zuordnung der Spalte ergibt sich
  erst aus dem Orakel am geparsten Artefakt.
- **Nachschau.** Geschlossen auf `dbeac13af` und in `a8f98681b` bestätigt. Der Fall liest Quelle und Ziel jeweils
  am Pfad `tables.obj_blf_messperson_history.columns`. Das Ziel enthält `provenance` mit genau `type: json`.
  Die gefilterten Zielspalten entsprechen den Quellspalten. Der Dateivergleich hält den übrigen Inhalt gleich.
  Eine falsch platzierte Spalte macht den Fall bereits vor `prepare` rot. Plan §3 nennt dieses Orakel.

### Geltung der Belege

- Die Profilfälle rufen `Referenzschema.main` an regulären temporären Ausgabepfaden auf. Sie vergleichen die Bytes
  und berechnen den SHA-256-Digest aus den geschriebenen Dateien. `legacy` prüft die Auswahl ohne Profilargument und
  mit explizitem Profil. `modell` prüft Tabellen, Attributnamen und beide Primärschlüssel. `recalculation-stand`
  vergleicht die Ein-Tabellen-Datei bytegleich mit der Fixture und prüft ihren Primärschlüssel. Slice 353 hält
  das vollständige Legacy-Tabelleninventar am Ableitungsobjekt und den fehlenden DDL-Eingang am Installer.
- Der Herkunftsfall verwendet zusammenpassende neutrale Dateien, einen gestellten Generatorbericht und eine
  passende DDL-Datei. Der Quellverbindungslieferant wird einmal aufgerufen und wirft die beobachtete Ausnahme.
  Zielbezug und Manifest bleiben aus. Der Fall endet vor physischem Katalogzugriff, Migration und Initialisierung.
  Generator, Katalogvergleich, DDL, SQL-NULL-Erhalt und Rollback liegen bei ihren vorhandenen Produktfällen.
- `harness/README.md` §Sensors nennt „Schema“ in der Zeile zu `make test`. Die Zelle hat 197 Zeichen bei einer
  Grenze von 200. `harness/sensors/test.md` beschreibt die Dateiorakel und den ersten Quellverbindungsbezug.
  Beide Stellen sind im Quellcommit zusammen mit den neuen Fällen gebunden.
- `SPEC-539`, seine Historie und `tools/repo/coverage/untergrenzen.txt` führen 70 % für die Referenzanwendung.
  Die Konfigurationszeile und der Wert in `SPEC-539` stimmen bytegleich überein.
  Nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 sind 70 %
  das größte Vielfache von fünf unter 857 von 1.187 gedeckten Unit-Zeilen (72,1 %). Gegenüber 814 von 1.187
  Zeilen beträgt der Zuwachs 43. Bis zur Zielmarke von 80 % nach `SPEC-538` fehlen 93 Zeilen.

## Negativbefunde

- `referenzanwendung/src/test/` ist geprüft, ohne offenen Befund. Die Testdateien des technischen Kandidaten
  stimmen mit der geschärften Messfassung überein.
- `harness/`, `spec/` und `tools/repo/coverage/` sind geprüft, ohne Befund. Sensorbeschreibung, Index, Regel,
  Historie und Konfiguration sind aufeinander abgestimmt.
- `docs/plan/planning/` ist geprüft, ohne Befund. Die Satzmatrix entspricht den Fallgrenzen und die
  Vorabmessung ist am veröffentlichten Hauptstand und am beschriebenen Dateiunterschied verankert.
- `docs/developer/` und `stempel/` sind geprüft, ohne Befund. Die Matrix zählt vier zusätzliche Unit-Fälle
  zu `SPEC-256`. Die Stempel-Köpfe entsprechen dem protokollierten Eingang beider gelaufenen Einheiten.

## Gelesene Laufbelege

- Der reguläre Lauf auf `12e4b1284e7cb4ad613c8622189bda4eb5091bb5` endete um 12:38:01 MEZ mit Exit 0. Die XML-Suiten
  weisen einen Herkunftsfall und drei Profilfälle auf JDK 21 und 25 aus, jeweils ohne Fehler oder Auslassungen.
  Beide Unit-Stempel tragen `PASS`. Die Messdatei von JDK 21 trägt den Eingangs-Hash ihres Unit-Stempels.
- Der Abdeckungsbericht weist 857 von 1.187 Zeilen und 410 von 749 Zweigen aus. Der Matrixlauf meldet 2.344 Fälle
  mit Kennung und null Formbefunde. `git diff --check` für den vollständigen Kandidatendiff blieb leer.
- Das statische Review hält den fachlichen Diff und die gelesenen Unit-Belege fest. Die unabhängige Verifikation
  prüft technische DoD, Gate und Stempel. Die Slice-Closure trägt die E2E-Belege.
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr als der Fall prüft.

## Verdikt

**Merge-blockierend:** nein. F-1 ist am technischen Kandidaten `a8f98681b` geschlossen.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klasse geht
in die Closure von Slice 466 §7 ein.
