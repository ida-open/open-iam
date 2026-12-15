# Review-Report: slice-443 — Verifikation — 2026-12-15

**Review-Art:** Verifikation der DoD, der Entscheidungen und des Lieferdiffs.

**Gegenstand:** `slice-443` · Lieferdiff ab `d6b34d7aff85bfc1ca9b2a230118a3cc3e0b180c`.
Fachlich geprüft auf `c949e3ee13f0cdb7ffd719f54aaefda70fe22ac6`. Die Korrektur des Review-Berichts
`da702b5d588f859982bd9207300a25be18420ba1` ändert Überschrift und Satzumbruch.
Arbeitsbaum `open-iam-slice-443-pruefung`, Zweig `verifikation-slice-443`.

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

- Slice 443 §§1–7 und `SPEC-545` Anm. 12 Nr. 1 a) bis c), Nr. 4–6 samt Historie. Kein Bezug zu einer
  Anforderung des Lastenhefts. Grenze 1 und 5 von `make spec-abdeckung`.
- [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) halten die Stellenprüfung
  und die Tag-Form. [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  und [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) halten die Herkunft.
- `SPEC-542` Anm. 10 Nr. 7 und `SPEC-513` Anm. 6 Satz 3,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3, 4 und 6, `.claude/commands/implement-slice.md` und die Vorberichte zu den Funden aus
  Slice 334, 418, 420, 424 und 442. Der Erstbericht `2026-12-15-slice-443-review.md` steht in `30901b943`,
  die erste Nachschau `2026-12-15-slice-443-review-nachschau.md` in `0e54e9423`.
  Die [zweite Nachschau](2026-12-15-slice-443-review-nachschau-r2.md) schließt F-1 bis F-4.
- Implementer-Vollgate, rote und grüne Fixture-Läufe, Referenz von Slice 347 und eigener Stempel- und Matrixlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Im Kopf unter „Berührte Spec-Stellen“ fehlen die in §2 zitierten Stellen `SPEC-542` Anm. 10 Nr. 7 und `SPEC-513` Anm. 6 Satz 3. Der statische Abgleich bestätigt den Ausgang der E2E-Auslöserprüfung. | `.claude/commands/implement-slice.md`, „Der Kopf des Plans … geht vor der Übergabe gegen den Diff“ | Slice 443 Kopf und §2 „Kein Stempel entsteht neu“ | Ja, Zitatabgleich zwischen Kopf und §2 | DoD-Verweise fehlen im Plankopf |

## DoD- und Entscheidungskonformität

| DoD | Urteil | Beobachtung |
|---|---|---|
| Entscheidung und Vertrag | Bestätigt | Die angenommene Option B, der Index und die vier Antworten in §7 entsprechen `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 4–6 samt Historie. Die Entscheidung beschränkt sich auf die Existenz eines strukturierten Freitextbeginns. Die Zuordnung zum Wortlaut bleibt Review-Aufgabe. |
| Werkzeug und Formbefunde | Bestätigt | Definierte Spec-Tags werden je Tag in Abschnitt, Anmerkung und Nummer geprüft. Je Zeile entscheidet der erste Grund. Die Reihenfolge ist `ohne-kennung`, `ohne-ziel`, `nicht-definiert`, `stelle-nicht-definiert`. Ein Stellenbefund fällt vor der Vereinigung aus. Eine gültige Zuordnung derselben Kennung bleibt erhalten. Exit 2 hat Vorrang. |
| Zustandsraum und Stellenfolgen | Bestätigt | Die Beispiele in §3 halten Kennungsart, Gliederungsform, Markerform, Platzierung und Befundpaare. Sie prüfen leeren Nummernkontext, feste Tabellenbindung, Abschnittsgrenzen, freie und gebundene Buchstaben, Bereiche und Lücken. Die Formgrenzen lesen Unicode-Interpunktion nach vollständigen Markern. Wortfortsetzungen bleiben im Freitext. |
| Beschreibung und Sensorbindung | Bestätigt | Beide Sensorzeilen und die Detailbeschreibung führen Prüfung, Beispiele und Grenze im jeweiligen Werkzeugcommit. `3d17e24c` enthält die letzte Änderung dieser Bindung. Der Selbsttest läuft in `make gates`. Der Bestandslauf bleibt ein Entwicklungssensor. |
| Satztabelle und Abgrenzung | Bestätigt | Die 62 Zeilen in §7 decken Nr. 1 a) bis c), Nr. 4–6 und die Sensorgrenzen 1 und 5 über Fixture, Probe oder begründete Ausnahme ab. Die DoD bleibt innerhalb der Abgrenzung aus §1 und §3. Satzbezug, Korrekturen von Test-Tags, Bewertung von Integration und E2E, strenger Modus und Untergrenzen liegen außerhalb des Lieferdiffs. |
| Bestand und bytegleiche Ausgaben | Bestätigt am Prüfkopf | Der eigene Lauf meldet Exit 0, 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Beide Ausgaben stimmen mit den archivierten Referenzen aus Slice 347 und dem Implementer-Lauf für Slice 443 bytegleich überein. |
| Stempel und E2E-Auslöser | Sachlich bestätigt, V-1 zur Closure | Der Prüfbaum enthält dieselben Versionen aller Stempel. Die Eingangs-Hashes von drei Integrations- und zwei Generator-Einheiten stimmen mit den fünf PASS-Stempeln überein. Der Lieferdiff berührt weder die Referenzanwendung noch den benannten Spec-Rahmen oder die aufgezählten Laufskripte. |
| Vollgate, Review und Vertragsdoku | Bestätigt am belegten Stand | Der Implementer-Vollgate lief grün auf `3d17e24c`. Der Diff bis zum Prüfkopf ergänzt den Planbeleg und den Nachschaubericht. Das Doku-Gate fand am übernommenen Bericht eine zu lange Zeile. Der Integrationscommit `da702b5d` dokumentiert die Formatkorrektur gesondert. |
| Closure | Übergabe an den Planner | Der Planner schließt die Risikoausgänge, den Lerneintrag und die Registerzuordnung und führt Regel 3 in Welle §5 nach. Die Wellen-Closure prüft die drei Paarungen. Das Abschlussgate belegt den Stand, der nach `main` geht. |

## Ausführungsbelege

- **Implementer-Vollgate:** `make -j2 gates spec-abdeckung` endete auf `3d17e24ccd16f2686fa1e5da918a9aad4e26df1a`
  nach 318 s mit Exit 0. Die protokollierten Arbeitsbaum- und Gate-Hashes stimmen überein.
  `e6ee14e96197caad8dc1b46b814ecd3da9958f35ede8fa80e6ba02e0ca2c4287`.
  Das Log bestätigt 558 bestandene Vertragsfälle, 34 grüne Beispiele und 83 rote Mutationen.
  `stelle-aus-nachbarabschnitt` und `tabellenbindung-ohnedieselbe-anmerkung` werden in `stellen_anmerkungen` rot.
  `tote-kennung-meldet-stelle` wird in `stellen_vorrang` rot, `herkunft-ungeprueft` in `ohne_herkunft`.
  Die Varianten zu Buchstaben-, Nummern- und Bereichsprüfung, zur Aufnahme eines beanstandeten Tags und zur
  Unicode-Wortgrenze werden ebenfalls rot.
- **Formgrenzen:** Der erste rote Fixture-Lauf auf `a0332b039` meldete zwei von 20 erwarteten Befunden und
  übernahm 18 betroffene Tags. Der Lauf auf `4b54a9df0` meldete 34 Beispiele und 82 rote Varianten. Die endgültige
  Fixture `stellen_formgrenzen` enthält 66 Tags, 32 exakte Befundzeilen und 34 vollständige Freitexte.
  `wortgrenze-ohne-utf8` setzt ausschließlich die Zusammenführung unter `C` und wird in dieser Fixture rot.
  Die zweite Nachschau fuhr das echte AWK-Programm separat mit 21 Tags und beobachtete neun exakte
  Befunde und zwölf vollständige Freitexte. U+203C, U+202F und weitere Nichtwortzeichen bilden eine Grenze
  hinter vollständigen Markern. Unicode-Buchstaben, Ziffern und Unterstrich setzen ein Wort unmittelbar fort.
- **Eigener Stempel- und Matrixlauf:** `make -j2 stempel-check spec-abdeckung` auf `c949e3ee1` endete nach 87 s
  mit Exit 0. Die festen Stichproben `test-blf-engine-jdk21` und `test-open-iam-access-jdk21` bestanden. Für drei
  Integrations- und zwei Generator-Einheiten ergab der Einzelvergleich je einen gültigen Stempel am aktuellen
  Eingangs-Hash. Der Arbeitsbaum blieb sauber. Vier `cmp`-Aufrufe bestätigen die Bytegleichheit mit den
  Ausgabepaaren von Slice 347 auf `2cb6c8937` und von Slice 443 auf `3d17e24c`. Der fünfte Abgleich bestätigt
  die Bytegleichheit mit der in `2cb6c8937` versionierten Matrix.
  Falllisten-SHA-256 `ff34a6a47a6387e2a8c8f0a7afaf766e24878d74a97561e0963a50702af5fc75`.
  Matrix-SHA-256 `1b38c47d54307bc9b3ead209105151f2b67e52ed765a9ec9a1b4c21ad7dc590d`.
- **Erster eigener Dokucheck:** `make docs-check-host` auf `c949e3ee1` endete nach 3 s mit Exit 2. Zeile 31 der
  zweiten Nachschau hatte 129 Zeichen. Der einzelne Befund führte zum dokumentarischen Korrekturcommit
  `da702b5d`. Diese Prüfung erfasst die Berichtsfassung. Der fachliche Prüfstand bleibt `c949e3ee1`.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD-Verweise fehlen im Plankopf.

## Verdikt

**Merge-blockierend:** nein. Die fachliche Verifikation bestätigt den Lieferdiff und die beobachteten Sensoren.
Der Planner ergänzt die beiden Spec-Stellen aus V-1 im Plankopf vor dem Abhaken der DoD.

**Übergabe:** Der Planner erhält den Lieferstand, den eigenen Stempel- und Matrixnachweis und den DoD-Befund V-1.
Die Closure führt die Status- und Risikoausgänge sowie den Lerneintrag zusammen und belegt den Stand auf `main`.
