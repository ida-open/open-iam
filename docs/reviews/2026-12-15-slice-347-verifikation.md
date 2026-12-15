# Review-Report: slice-347 — Verifikation — 2026-12-15

**Review-Art:** Verifikation der DoD, der Entscheidungen und des Lieferdiffs.

**Gegenstand:** `slice-347` · `615c79822ac2079d011edc85672e8c39232f4890` bis
`2cb6c893739114a1bfbc48245fa3f20fe137018c`.
Arbeitsbaum des Laufs ist `open-iam-slice-347-pruefung`, Zweig `verifikation-slice-347`.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** Codex (GPT-6, unabhängiger Verifier) · **Datum:** 2026-12-15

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

## Eingangs-Kontext

- Slice 347 §1 bis §7. Die Persistenzfolge trägt das Gesamtziel bis Slice 350. Registrierte Objekte und die weiteren
  Speicherbereiche bleiben den in §1 benannten Folgeslices zugeordnet.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-300` Nr. 5,
  `SPEC-441` Nr. 2, `SPEC-446` Nr. 2 und 3, `SPEC-470` Nr. 4, `SPEC-539`, `SPEC-542` Anm. 10 und `SPEC-545` Anm. 12.
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3, 4 und 6. Erstbericht `8bbb0711f` (`2026-12-15-slice-347-review.md`) und Nachreview `cb98c82dc`
  (`2026-12-15-slice-347-nachreview.md`). Der Nachreview des geprüften Kopfs schließt F-1 bis F-5.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die abschließende Pfadliste „Reiner Test-Slice“ in §2 enthält `src/test/` und die Bindung von `make test`. Die lokale PostgreSQL-Probe und ihre Integrationssensorbeschreibung sind im Lieferdiff und ausdrücklich in §3 zugeordnet. Ihre Pfade fehlen in dieser DoD-Zeile. | Slice 347 §§2 und 3, `AGENTS.md` §4 | Slice 347 §2, `PostgresRecordValuesIntegrationTest.kt`, `harness/sensors/integration-test.md` | Ja, Pfadabgleich mit §3 | DoD-Pfadliste enger als geplanter Prüfpfad |
| V-2 | LOW | Die Zeile „Erwartungen aus Spezifikation und Lastenheft“ verlangt „Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle“. Für die beiden in §3 abgegrenzten technischen Bestandsnachweise gibt es keine fachliche Kennung. Sie stehen deshalb ohne `@spec` in den Testquellen. | Slice 347 §§2 und 3, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | Slice 347 §2, `PostgresRecordStoreTest.kt` und `PostgresRecordValuesTest.kt` | Ja, Fall- und Tag-Quellabgleich | DoD-Tag-Zusage weiter als fachlicher Fallbestand |

Die zwei Befunde betreffen den DoD-Wortlaut. Die sachliche Zuordnung in §3 und die beobachteten Sensoren tragen
beide Abgrenzungen. Der Planner gleicht die betreffenden DoD-Zeilen vor dem Abhaken mit §3 und dem Lieferdiff ab.

## DoD- und Entscheidungskonformität

| DoD | Urteil | Beobachtung |
|---|---|---|
| Datensätze, Geltungsraum und Mandant | bestätigt | Die Store-Fälle prüfen passenden und fremden Geltungsraum vor der Naht, Tabellen- und Schlüsselformen, Lesen, Anlegen und Compare-and-Set mit vollständig gebundenen Prädikaten. Trefferzahl und benannte Datenbankverletzungen werden an die Portausgänge abgebildet. Der reale Integrationsfall hält die SQL-Wirkung, die vorhandenen Transaktionsfälle die Rollback- und Fehlerklassifizierung. |
| Spalten, Werte und Sperren | bestätigt | Die Unit-Fälle beobachten gebundene Spaltenwerte, Wertvergleich, Geltungsraum der Schlüssel und die gelieferte Sperrseite mit dem gehaltenen Schlüsselsatz. Die Katalognaht liefert rohe Metadaten. Typentscheidung, Präzision und Skala liegen im darüberliegenden Adapter. Den Unterschied von BOOLEAN `false` und SQL-NULL hält eine reale Lese-/CAS-Probe. |
| Fall- und Satztabelle und einzelne Gegenproben | bestätigt | Die Tabelle in §3 ordnet Geltungsräume, Schlüssel, Vergleich und Mutationen, Fehler, Cursor, Wertformen und Sperren den Unit- oder benannten Trägern zu. Sie grenzt äquivalente Varianten, private Wiederholungszahlen und technische Katalogkompatibilität von Vertragsnachweisen ab. 86 normative rote Unit-Varianten und die gezielte reale BOOLEAN-Gegenprobe sind belegt. |
| JDBC-Klassenausnahme | Übergabe an den Planner | Sämtliche JDBC-Klassen bleiben im Modulnenner. Der konkrete Diff ändert weder Auswertungslogik noch Ausnahme-Konfiguration und setzt keine Klassenregel. §7 nennt den Ausgang und die weitere Folgepflicht nach Welle §5. |
| Untergrenze nach Sperrklinke | bestätigt am geprüften Kopf | Der Modulbericht meldet 1.072 von 3.228 Zeilen (33,2 Prozent) und 662 von 1.932 Zweigen (34,2 Prozent). Das größte Vielfache von fünf unter dem Zeilenwert ist 30. `SPEC-539`, seine Historienzeile und `tools/repo/coverage/untergrenzen.txt` führen denselben neuen Modulwert. Das Archivmodul bleibt bei 0. |
| Lieferpfade, Sensorbindung und öffentlicher Vertrag | sachlich bestätigt, V-1 zur Closure | Der Lieferdiff umfasst die §3-Nähte, Unit-Fälle, den einen erweiterten Integrationsfall, beide beschriebenen Teststufen, Plan, Matrix, Untergrenze und Laufstempel. Sensoren und Teständerung sind in `7473b063a` und anschließenden Doku-Formkorrekturen nachvollziehbar. Portsignaturen, Lastenheft, Architektur und ADRs bleiben im Diff bytegleich. |
| Erwartungen und Fall-Tags | sachlich bestätigt, V-2 zur Closure | Die eigene Fallliste enthält 38 Zuordnungszeilen zu 29 neuen Unit-Fällen mit Ergebnis `PASS` sowie die Zeile des erweiterten und umbenannten Integrationsfalls zu `SPEC-446`. Die beiden technischen Fälle sind im Quellcode und in §3 identifizierbar und emittieren keine fachliche Zuordnung. |
| Gates, Stempel und E2E-Auslöser | bestätigt am geprüften Kopf | Implementer-Vollgate und eigene Stempel-/Matrixprüfung enden grün. Der eigene Stempelcheck bestätigt drei Integrations- und zwei Generator-Einheiten. Kein Pfad des Lieferdiffs löst E2E an der Slice-Closure aus. |
| Review und Abschlussartefakte | Review bestätigt, Closure beim Planner | Erstbericht und Nachreview liegen als getrennte Commits vor. Der Planner führt die Verifikation, Risikoausgänge, Beobachtungen und den Lerneintrag in §7 zusammen. Die Wellen-Closure prüft die drei Paarungen. |

## Ausführungsbelege

- **Implementer-Vollgate:** `make -j2 gates spec-abdeckung` endete auf `2cb6c8937` nach 317 s mit Exit 0.
  Das Protokoll weist 558 Vertragsfälle `PASS`, 22 Module innerhalb ihrer Abdeckungsgrenzen und die gültigen
  Stempel aus. Die Umzugsbilanz auf `615c79822` meldet 2.456 Fälle am Start, 2.487 am Ende und ein ausgewiesenes
  Umzugspaar ohne Befund. Der Gate-Inhaltshash stimmt mit der unabhängigen Berechnung überein.
  `74d46ac48ae5c293423f98890f87a512bb7a9635ceed6f65b1eb74c4c947dd66`.
- **Unit-Gegenproben:** Der eigene statische Abgleich der 67 gültigen Altbelege bestätigt die Quellblobs am alten
  Kopf und am Prüfkopf, die identischen Fallkörper-Hashes und jeweilige Positiv- und Negativ-Orakel auf JDK 21
  und 25. Bei den 24 neuen Varianten von `ac6ced66f` stimmen die Quellblobs zum Prüfkopf, die Patch-SHA-256,
  je ein Patch-Hunk und die jeweils vier archivierten XML-Orakel überein. 19 normative und vier technische Varianten
  waren auf beiden JDKs rot. Der zulässige Vergleich gleicher Schlüsselmengen bei Neusortierung war beidseitig grün.
- **PostgreSQL-Gegenprobe:** Der Integrationserfolg `1089f7b28` ist mit Eingangs-Hash `cfd8ed93…` am geprüften
  Stempel gebunden. Der Lauf bestätigt 139 JUnit-Fälle, davon sechs im benannten Suite-XML, und 109 bestandene
  Integrationsvertragsfälle. Die umbenannte Probe liest geschriebenes `false` und danach die per CAS genullte Spalte.
  Der archivierte Einzelpatch entfernt ausschließlich die BOOLEAN-Nullabfrage. Das rote XML desselben Falls und
  der PostgreSQL-Lauf belegen genau einen Fehler unter 139 Fällen, mit `false` an der Stelle von SQL-NULL.
- **Eigener Stempel- und Matrixlauf:** `make -j2 stempel-check spec-abdeckung` auf `2cb6c8937` endete nach 88 s mit
  Exit 0. Die festen Stichproben `test-blf-engine-jdk21` und `test-open-iam-access-jdk21` bestanden. Für drei
  Integrations- und zwei Generator-Einheiten ergab sich kein Hinweis auf fehlende oder ungültige Stempel.
  Die Matrix meldet 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Fallliste und Matrix
  stimmen per `cmp` bytegleich mit den Implementerreferenzen überein. Der Prüfworktree blieb sauber.
  Falllisten-SHA-256 `ff34a6a47a6387e2a8c8f0a7afaf766e24878d74a97561e0963a50702af5fc75`.
  Matrix-SHA-256 `1b38c47d54307bc9b3ead209105151f2b67e52ed765a9ec9a1b4c21ad7dc590d`.
- **E2E-Auslöser:** Der statische Vergleich gegen `SPEC-542` Anm. 10 Nr. 7 ergibt keine Änderung an der
  Referenzanwendung, am E2E-Rahmen oder an den benannten Laufskripten.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD-Pfadliste enger als geplanter Prüfpfad · DoD-Tag-Zusage weiter als fachlicher
Fallbestand. Beide gehen als Doku-Befunde an den Planner.

## Verdikt

**Merge-blockierend:** nein. Die Verifikation bestätigt den Implementierungsstand und seine Belege. Die beiden
Doku-Befunde sind im DoD-Wortlaut vor dem Abhaken zur Slice-Closure zu klären.

**Übergabe:** Der Planner erhält den geprüften Commit, den unabhängigen Stempel- und Matrixvergleich, die zwei
Doku-Befunde und die Orakelgrenzen für §7. Das gemeinsame Gate belegt den Stand auf `main`.
