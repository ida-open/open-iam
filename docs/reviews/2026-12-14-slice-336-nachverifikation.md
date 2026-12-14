# Nachverifikation für slice-336 — 2026-12-14

**Gegenstand:** `8b694db75` auf `verify-nachrunde-slice-336`, Nacharbeit zu V-1 aus `2aaafc85d`.
Der Testdiff liegt in `f41a772de..87587c296`. Der Plan belegt die Gegenprobe ab `2ba7db649`.

**Rolle:** Verifier · **Modell:** Codex (GPT-6).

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

- Slice-Plan §2 und §3, `SPEC-492` Nr. 8 e) mit Nr. 3 e), `SPEC-128` und
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `AGENTS.md` §§3 und 6 und
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Implementer-Berichte `verifikation-v1-*` unter `.harness/state/runs/slice-336/`, erzeugte Stempel und Gate-Nachweis.

## Abgleich zu V-1

| Prüfpunkt | Ergebnis |
|---|---|
| Vorzustand | `BrokerConsumerIntakeTest` setzt eine eigene UUID im zulässigen `targetId` eines Relationsereignisses. Das Orakel liest die tatsächlich übergebene Hülle und bestätigt den Wert im Payload vor dem Aufruf des Eingangs. |
| Warntext | Jede WARN-Meldung des gescheiterten Zustellversuchs wird auf die einzelne UUID geprüft. Anzahl, Stufe und die vollständige Menge strukturierter Felder stehen weiterhin unter eigenen Assertions. |
| Rote Gegenprobe | Die isolierte Probe am Commit `87587c296` ergänzt allein `payload.targetId` im Freitext. `LogLevel.WARN`, `logged` und die beiden Verbraucherfehler behalten ihre Werte. `ergebnisse.tsv` hält Exit 2 fest. Das JUnit-XML führt genau einen Fehler bei drei Fällen, `targetId im WARN-Freitext` im Fall zur Wiederholung von `RETRY` und Ausnahme. |
| Grüner Vergleich | Der unveränderte Fokuslauf auf `87587c296` ist grün. Die drei JUnit-Fälle bestanden auf JDK 21 und 25 mit je null Fehlern und Auslassungen. |

## Laufbelege und Schnitt

- **Unit und Matrix.** `verifikation-v1-matrix-vertrag-doku.log` meldet 558 Portverträge mit `PASS`,
  94,2 % Zeilen- und 81,3 % Zweigabdeckung für `blf-engine` bei 90 % Zeilenuntergrenze.
  Eigenes `make -o test spec-abdeckung` reproduziert Matrix und Fallliste bytegleich, 1.902 getaggte Fälle und
  0 Formbefunde. Vorbedingung waren die erzeugten Laufmetadaten und der Vertragsbericht des Implementers.
- **Integration.** Der Lauf auf `dab56eb73` meldet fünf Einheiten mit `PASS`. Die drei Adaptertests liefen frisch,
  Persistenz-DDL als Stichprobe. Archiv-DDL wurde mit gültigem Stempel übernommen. Die Hashes stimmen mit dem Kopf
  `8b694db75` überein. Eigenes `make stempel-check` mit den erzeugten Laufmetadaten und `make -o` für die belegten
  Test- und Fixture-Vorbedingungen meldet Exit 0 ohne Integrations- oder Generatorwarnung.
- **Vollgate.** `verifikation-v1-gates.log` und `gates-passed.head` belegen den grünen Lauf auf `8b694db75`.
  Der separat berechnete Inhaltshash ist `9d574d2290894983844b02ea78380188eb11ac086e334509d8ee4457d15bcbe9`.
  Er stimmt mit `gates-passed.diffsha` des sauberen Implementer-Worktrees überein.
- **Schnitt.** Seit `f41a772de` ändern sich ein Test, der Plan und erzeugte Stempel. Die Testquelle stimmt ab
  `87587c296` überein. Der Diff `565b9e0c4..195e5c878` auf `main` umfasst allein Markdown-Dateien in `docs/`.
  Die Closure führt diesen Hauptstand zusammen und hält den Abgleich zu `SPEC-542` Anm. 10 Nr. 7 fest.
- **Doku.** `make docs-check-host` auf dem Prüfbaum mit diesem Bericht und `git diff --check` auf dem Nacharbeitsdiff.

## Verdikt

V-1 ist geschlossen. Die Nachverifikation enthält keine weiteren Merge-Blocker. Für die Closure bleiben die
Zusammenführung mit `main`, ihre Laufbelege sowie die Übergabe- und Registerpflichten aus dem Plan offen.
