# Verifikation für Slice 451 — 2026-12-16

**Review-Art:** Verifikation der DoD, der Entscheidungen und des Plan-vs-Code-Diffs.

**Gegenstand:** `slice-451`, veröffentlichte Basis `fd4f68976`, Prüfstand `d69d6067a`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 451 §1–§3 und §5–§7, Entscheidungsübergabe aus Slice 450 §7.
- `SPEC-545` Anm. 12 Nr. 1 a), 1 c), 2 b), 3 b), 4, 5 und 6, `SPEC-542` Anm. 10 Nr. 6 und 7.
- [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md) für Paare, Bereiche und Ziele.
- [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) für Tag-Stellen.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) für Laufbelege.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `AGENTS.md` §3, §4 und §6.

## Befunde

Keine offenen Abweichungen bei den geprüften Lieferpunkten. Die Code-Nachschau auf `d69d6067a` hat
F-1 bis F-5 aus dem getrennten Review aufgelöst. Die Plan-Closure trägt Satztabelle und Risikoausgänge nach.

## Abgleich der Lieferpunkte und der Satztabelle

1. **`SPEC-545` Anm. 12 Nr. 1 a) und 1 c).** `katalogtabellen`, `katalog_im_beispiel` und
   `codezaun_am_listenmarker` halten Tabellen als Definitionsquelle samt Einrückung, Zitat- und Zaungrenzen.
   `stellen_*` hält Abschnitt, Anmerkung, Nummer, Buchstabe, Bereich, Wortgrenze und Vorrang je eigenem Orakel.
2. **Nr. 2 b), Berichte und Definitionen.** `vertragskennungen` setzt nackte und eingerückte Tabellen,
   Einzelwerte, beide eingeschlossenen Bereichsgrenzen, Über- und Unterschreitung, falsche Breite und
   unbekannte Kennung. Teilnummern halten gültigen inneren Wert und obere Grenze, zu große Nummer,
   Null, führende Null und fehlende Teilmenge. `vertragspaare` ordnet dieselbe Kennung zwei Ports zu und weist
   das zweite Paar am selben Port mit exaktem Pfad und Zeile ab. Die beiden Berichte des echten Laufs führen
   die Port- und Regelkennungen zusammen. Geführte Definitionen ohne aktuelle Fallzuordnung sind zulässig.
3. **Nr. 3 b), Zählung und Links.** `voll` vergleicht die ganze Matrix, die Fallliste und den zweiten Lauf.
   `kriterium_ohne_nachweis` hält die Kriterien neben der freien Zeile. `bericht_error_lesbar` hält ein
   gültiges `FAIL` in Fallliste und *Getaggt, nicht bestanden* und seinen Contract-Wert auf null.
   `matrixziele_kanonisch` hält Katalog- und Spec-Definitionen unter derselben und verschiedenen Überschriften
   samt Auswahl eines späteren Definitionsorts. `anker_satzzeichen` hält die Ankerform bei Unicode-Zeichen
   und die Überschriftgrenze. Der Git-Vergleich belegt nach Normalisierung der Kennungslinks bytegleiche Matrix.
4. **Nr. 4, Befund und Ausgabe.** `matrixziel_fehlt`, `matrixziel_doppelt`, `matrixziel_unaufloesbar` und
   `matrixziel_fachfremd` verlangen je den genauen Formbefund mit Zielkandidaten und Exit 1. Die Fälle
   halten die alte Matrix bytegleich oder lassen den leeren Zielbaum ohne Matrix. `bericht_exit_vorrang`,
   die fehlenden Berichtseingänge und die Berichtsrahmenfälle halten Exit 2 vor Exit 1. Der Fall eines
   Verzeichnisses am Falllistenpfad belegt den Ausgabeabbruch vor der Matrixablage. Festlegungen ohne
   Nachweis bleiben eine Auskunft des Diagnosewerkzeugs.
5. **Nr. 5, Selbsttest und Beleg.** `integration-matrix-fd4f68976.log` meldet 49 Beispiele und 101 rote
   Gegenproben mit `PASS`. Der frisch erzeugte Fixture-Stempel `ad610ccc59870…` stimmt vollständig mit
   dem Git-Stempel überein. Das Vollgate übernimmt genau diesen Stempel. Die Target-Bindung steht in
   `harness/README.md` §Sensors. Die Eingänge, Beispielorakel und die Stichprobe stehen in der Sensorbeschreibung.
6. **Nr. 6 und Sensorgrenzen.** Das Review trägt die Semantik der Kennung. `make test` liefert das Ergebnis
   je Unit-Einheit. Erkennung und Definitionen folgen dem zeilenweisen Textmodell. Das Doku-Gate löst die
   erzeugten Anker auf. Integration und E2E bleiben bei `nicht bewertet`. Die Matrix ist ein Diagnosebericht
   des jeweiligen Commits. Quelltextabdeckung und Untergrenzen liegen außerhalb des Slice.

## Prüfbelege auf dem integrierten Stand

- `integration-matrix-fd4f68976.log` meldet für `make spec-abdeckung` 2.165 Fälle mit Kennung,
  508 Festlegungen ohne Nachweis und 0 Befunde. Die gelesenen Berichte liefern 406 plus 152 PASS-Fälle.
  Die Fallliste enthält 558 gültige PASS-Vertragspaare aus 489 Kennungen. Alt- und Neulauf enden mit Exit 0.
- `vergleich-fd4f68976/` verankert die beiden Stände, die vier gemeinsamen Eingänge, Exit und alte Fallliste.
  Unabhängiger `cmp` der alten und der aktuellen Fallliste meldet Exit 0. Beide führen SHA-256
  `ac2c8a56b0d27c479d6dc53373bd9cb73c2f25d1c3a6ff3bfa2a5c06452555eb`.
  Unabhängiger `cmp` der beiden Git-Matrizen nach Ersetzung der Kennungslinks durch Code-Spans meldet Exit 0.
- `gates-d69d6067a.log` meldet 2.722 geprüfte Dateien und 0 Doku-Befunde, 558 bestandene Vertragsfälle
  sowie gültige Stempel. Der Inhalts- und der HEAD-Nachweis des Vollgates liegen im Worktree vor.
  Der HEAD-Nachweis nennt `d69d6067abf19303bce677a8d0924d2873ce5d80`.
- Der Git-Diff nennt als einzigen neuen Stempel `fixtures-spec-abdeckung-selbsttest`.
  Integrations- und Generator-Stempel sowie ihre Eingangspfade sind unverändert. `stempel-check` meldet
  gültige Stempel. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt keinen E2E-Auslöser.
- Der Diff entspricht den geplanten Werkzeug-, Matrix- und Sensorpfaden samt echter Stempeldatei.
  Die öffentliche Spezifikation und die Testquellen sind unverändert. Validator entfällt bei diesem
  internen Diagnosewerkzeug.

## Verdikt

Die geprüften Lieferpunkte und Entscheidungen sind auf `d69d6067a` bestätigt. Freigabe zur Planner-Closure.
Der Planner übernimmt Satztabelle, Review- und Verifikationsartefakte, Risikoausgänge, Register und Lerneintrag.
Das Vollgate auf dem späteren Liefercommit bleibt der Nachweis für dessen Veröffentlichung.
Die Paarungsprüfung gehört zur Wellen-Closure.
