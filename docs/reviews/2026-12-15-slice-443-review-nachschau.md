# Review-Report: slice-443 — Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** slice-443, Korrekturdiff `a194e5c9..4d6116fc` auf `nachreview-slice-443`, Hauptbasis `d6b34d7a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- Erstbericht `docs/reviews/2026-12-15-slice-443-review.md` aus `30901b943af4ce3ce6d3938515a087e3e1f8e39d`.
  Der Bericht prüft die Klasse „Wächter-Rand ohne Träger“ in F-1 bis F-3. Nacharbeitsplan in slice-443 §3.
- `SPEC-545` Anm. 12 Nr. 1 c) (1) und (4), Nr. 4 und 5, `SPEC-121` Nr. 4 sowie die
  [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
  Die [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) hält die Herkunft.
- Der Diff berührt weder eine Lastenheftanforderung noch eine Vertrauensgrenze der Architektursicht.
  slice-432, slice-450, slice-451 und slice-464 betreffen getrennte Änderungen am Werkzeug.
  `AGENTS.md` §§3 und 4 binden Werkzeug und Sensoren. Die Nachschau von slice-442 trägt den Rand der Codezäune.
- Implementer-Belege der roten und grünen Fixture-Läufe auf `a0332b039` und `4b54a9df0` sowie
  `nacharbeit-final-4d6116fc64d2a21df4a96587b13c498f089da3e5.{log,tsv}`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | MEDIUM | Das doppelte Ausrufezeichen U+203C nach einem vollständigen Buchstabenmarker lässt dieselbe zu prüfende Stelle weiterhin aus der Prüfung fallen. Bei `@spec SPEC-150 Nr. 1 b)‼` mit vorhandener Nr. 1 und fehlendem b) zählt der Tag auf Grundlage der Nummer allein und meldet keinen Stellenbefund. | `SPEC-545` Anm. 12 Nr. 1 c) (1), (4) und Nr. 4, [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Entscheidung Nr. 1 und 3, slice-443 §3 Nacharbeit F-1 | `tools/repo/spec-abdeckung.sh` · `function markenende(s)`, `if (rest ~ /^[a-z][)]/ && markenende(substr(rest, 3)))` (Z. 348–352 und 372–375) | ja — vollständiger KDoc-Tag am gebundenen Fall in `make spec-abdeckung-selbsttest`, Sollbefund für Nr. 1 b) und Abwesenheit dieses Tags in der Ausgabe | Wächter-Rand ohne Träger |

### Ausgang der Erstbefunde

| Erstbefund | Ergebnis der Nachschau |
|---|---|
| F-1 | Die ursprünglichen Fälle mit `!`, `?` und Ellipse sind belegt. F-4 weist dieselbe Lücke nach einem vollständigen Marker bei weiterer typografischer Interpunktion nach. Die Klasse bleibt offen. |
| F-2 | Behoben. Komma oder `und` nach einer vorhandenen Anmerkung führen Nummer oder freien Buchstaben im Anmerkungskontext weiter. Die Fixture prüft auch einen Buchstaben, der allein vor der Anmerkung existiert, und gemischte Bereichsgrenzen. |
| F-3 | Behoben. Numerische Unterpunkte einschließlich `(0)`, `(01)` und aufeinanderfolgender Unterpunkte bleiben Teil des Freitextes. Eine folgende Stelle nach Komma, `und` oder `bis` wird geprüft. Ein ausgeschriebener Klammerzusatz beendet die Auswertung der Folge. |

### Ableitung des Randes

Der isolierte Aufruf der aus `4d6116fc` entnommenen AWK-Funktionen 348–446 unter `LC_ALL=C` setzt für
`SPEC-150` im Hauptabschnitt Nr. 1 und deren Buchstaben a) sowie in Anm. 1 Nr. 1. Diese Probe prüft
`fehlende_stelle` ohne vollständigen Werkzeug- oder Make-Lauf. Eine leere Rückgabe lässt den vorher gebundenen
Tag mit definierter Kennung in Gruppe `T` des Programms zur Ausgabeverarbeitung weiterlaufen.

| Freitextbeginn | Rückgabe der Funktion | Vertragsausgang |
|---|---|---|
| `Nr. 1 b)!` | `Nr. 1 b)` | Stellenbefund für fehlendes b) |
| `Nr. 1 b)‼` | leer | Stellenbefund für fehlendes b) |
| `Nr. 999 ?` mit schmalem geschütztem Abstand U+202F vor dem Fragezeichen | leer | Stellenbefund für fehlende Nr. 999 |
| `Nr. 1 a) (01) und b)` | `Nr. 1 b)` | Stellenbefund für fehlendes b) |
| `Anm. 1, Nr. 999` | `Anm. 1 Nr. 999` | Stellenbefund für fehlende Nr. 999 im Kontext der Anmerkung |
| `Anm. 1 (01) bis a)` | `Anm. 1 bis a)` | Befund für den Bereich mit unterschiedlichen Ebenen |

Die AWK-Klasse `[:punct:]` unter `LC_ALL=C` erfasst ASCII-Interpunktion. Die anschließenden Alternativen
erfassen einzelne typografische Zeichen. U+203C fällt durch beide Bedingungen, obwohl derselbe geschlossene
Marker `b)` vorliegt. U+202F steht ebenfalls hinter der vollständigen Zahl und verändert deren Ziffernfolge nicht.
Die Tag-Erfassung in `kdoc` normalisiert ASCII-Leerzeichen und Tabulatoren, die beiden Zeichen bleiben im
Freitext erhalten. Beide Randfälle betreffen den Übergang von der vollständigen Stelle zum übrigen Freitext.

Die geschlossene Klasse betrifft diese Grenze zwischen vollständigem Marker und Fortsetzung. Der Wortlaut von
`SPEC-545` Anm. 12 Nr. 1 c) (1) verwendet den Abstand in `Nr. k` und `Anm. n` innerhalb des Markers.
Er begrenzt die erste weitere Fortsetzung weder auf ein vorgeschriebenes Leerzeichen noch auf eine Liste
einzelner Satzzeichen. Davon unabhängig verlangt Nr. 1 c) (3) Leerraum nach `k.` in der Gliederungszeile.
Der Befund setzt keinen weiteren Typ von Leerraum **innerhalb** von `Nr. k` oder `Anm. n` voraus.

Die Fixture hält unmittelbar angehängte Wortfortsetzungen für Zahlen und Buchstaben. Der isolierte Aufruf
liefert leer bei `Nr. 999abc`, `Nr. 999ä`, `Nr. 999_suffix`, `Nr. 1 b)Zusatz`, `Nr. 1 b)ä` und
`Nr. 1 b)_Zusatz`. `Nr. 9992?` meldet die ganze fehlende Nr. 9992. Die bestehende Punktziffernlesart bleibt
an zwei unabhängigen Fällen sichtbar: `Nr. 777.5` meldet `Nr. 777`, während `Nr. 1 und 777.5` leer liefert.
Zusätzlicher Freitext wie `Anm. 1 bis Abschnitt Nr. 999` bleibt vollständig erhalten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/spec-abdeckung.sh`, Anmerkungen und Bereichsgrenzen | Geprüft, ohne weiteren Befund. Anmerkung, Nummer und Buchstabe behalten Abschnitt und Kontext. Erkannte gemischte Grenzen ergeben den Bereichsbefund. Eine weitere Anmerkung nach `bis` und eine Abschnittsangabe beginnen nach der beschlossenen Grammatik Freitext. |
| `tools/repo/spec-abdeckung.sh`, Befundvorrang und Zusammenführung | Geprüft, ohne weiteren Befund. Die Prüfung der gebundenen definierten Kennung liegt vor der Zusammenführung. Der Stellenbefund verwirft den betroffenen Tag. Eine weitere gültige Zuordnung derselben Kennung bleibt erhalten. |
| `tools/repo/spec-abdeckung-selbsttest.sh` und `tools/repo/spec-abdeckung/beispiele.sh` | Geprüft, ohne weiteren Befund außerhalb F-4. Der rote Fixture-Lauf auf `a0332b039` meldete zwei statt 20 erwarteten Befunden und übernahm 18 betroffene Tags. Der grüne Lauf auf `4b54a9df0` meldete 34 Beispiele und 82 rote Varianten. Alle acht neuen Mutationen werden durch `stellen_formgrenzen` erkannt. |
| `harness/README.md` und `harness/sensors/spec-abdeckung.md` | Geprüft, ohne weiteren Befund. Die Sensorzeilen und die Detailbeschreibung führen die erweiterte Prüfung mit den Werkzeug- und Fixture-Änderungen. Sie halten tagbezogene Formprüfung und fachliches Orakel auseinander. |
| `spec/`, `docs/plan/`, Matrix und Stempel | Geprüft, ohne weiteren Befund. Die angenommene Entscheidung und Spezifikation stehen außerhalb des Korrekturdiffs. Die archivierte Fallliste und Matrix stimmen per `cmp` bytegleich mit den geprüften Ausgaben aus slice-347 überein. Das Implementer-Vollgate auf `4d6116fc` meldet Exit 0 nach 321 s, 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis, 0 Formbefunde, 558 bestandene Vertragsfälle und gültige Integrations- und DDL-Einheiten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter-Rand ohne Träger

## Verdikt

**Merge-blockierend:** ja. F-4 hält F-1 in der Befundklasse „Wächter-Rand ohne Träger“ offen. F-2 und F-3 sind behoben.

**Übergabe:** Der Implementer erhält den konkreten Eingangs- und Sollbefund. Die nächste Nachschau prüft die
vollständige Klasse der Wort- und Zahlengrenzen einschließlich weiterer Freitext-Fortsetzungen.
