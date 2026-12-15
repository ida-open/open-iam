# Review-Report: slice-443 — zweite Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** slice-443, Korrekturdiff `4d6116fc..38e35d236` auf `nachreview2-slice-443`, Hauptbasis `d6b34d7a`.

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

- Erstbericht `docs/reviews/2026-12-15-slice-443-review.md` aus `30901b943af4ce3ce6d3938515a087e3e1f8e39d`
  (F-1 bis F-3) und erste Nachschau `docs/reviews/2026-12-15-slice-443-review-nachschau.md` aus
  `0e54e9423d8a65159ea42178d1ecec3c76466ed9` (F-4). Nacharbeit in slice-443 §§ 3 und 7.
- `SPEC-545` Anm. 12 Nr. 1 c) (1), (4) und Nr. 4–5, `SPEC-121` Nr. 4,
  [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
  Die laufbezogene Herkunft bleibt durch
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  gebunden.
- `AGENTS.md` §§ 3–4 zu Werkzeugbindung und Sensoren. Der Diff berührt keine Lastenheftanforderung
  und keine Vertrauensgrenze der Architektursicht.
- Archiv des Implementer-Laufs `unicode-final-3d17e24ccd16f2686fa1e5da918a9aad4e26df1a` mit Log, Laufprotokoll,
  Prüfsummen, Fallliste und Matrix sowie die Vergleichsausgaben aus slice-347.

---

## Findings

Keine neuen Findings bei der Nachschau der Befunde F-1 bis F-4.

### Ausgang der bisherigen Befunde

| Befund | Ergebnis der zweiten Nachschau |
|---|---|
| F-1 und F-4 | Behoben. Die Wortgrenze nach der vollständigen Zahl oder dem geschlossenen Buchstabenmarker prüft die Klasse der Fortsetzungen. Ein Buchstabe, eine Zahl oder ein Unterstrich bindet an die vorangehende Form. Unicode-Interpunktion, Unicode-Abstand am Marker und weitere Nichtwortzeichen lassen den vollständigen Marker in die Stellenprüfung eingehen. |
| F-2 | Bleibt behoben. Die Gegenproben mit Komma und `und` prüfen die nachfolgende Nummer im Kontext der Anmerkung. Die Fixture prüft zusätzlich nachfolgende Buchstaben sowie Folgen mit gemischten Bereichsgrenzen. |
| F-3 | Bleibt behoben. Bei `(0)` und `(01)` nach `Nr. 1 a)` erreicht ein folgendes `und b)` die Stellenprüfung. Die Fixture deckt verkettete Unterpunkte, weitere Trenner und den Ausschluss ausgeschriebener Klammerprosa ab. |

### Unabhängige Gegenproben

Das unveränderte AWK-Programm `ZUSAMMEN` aus `38e35d236` lief separat unter `LC_ALL=C.UTF-8` über 21 synthetische
Datensätze. `SPEC-150` war definiert und an erkannte Unit-Fälle mit Herkunft `PASS` gebunden. Der Hauptabschnitt
und Anm. 1 enthielten jeweils Nr. 1 a). Die Probe ergab neun exakte `stelle-nicht-definiert`-Ausgaben und zwölf
vollständige Freitexte an bestandenen Fällen. Jeder Eingabetag erschien in genau einer der beiden Ausgaben.

| Freitextbeginn | Beobachtete Ausgabe |
|---|---|
| `Nr. 1 b)‼` und `Nr. 1 b)🌿` | Je `SPEC-150 Nr. 1 b)` als Stellenbefund, U+203C und U+1F33F direkt nach dem geschlossenen Marker. |
| `Nr. 999 ?` und `Nr. 9992?` | `SPEC-150 Nr. 999` bei U+202F nach der Zahl und `SPEC-150 Nr. 9992` bei einer zusätzlichen ASCII-Ziffer, jeweils als Stellenbefund. |
| `Nr. 1 a)‼` | Fall mit vollständigem Freitext und `PASS`. |
| `Nr. 999é`, `Nr. 999α`, `Nr. 999٢`, `Nr. 999字`, `Nr. 999_suffix` | Je ein Fall mit vollständigem Freitext und `PASS`. Die unmittelbar folgenden Unicode-Buchstaben, die arabisch-indische Ziffer U+0662 und der Unterstrich lassen keinen verkürzten Zahlenmarker entstehen. |
| `Nr. 1 b)alpha`, `Nr. 1 b)α`, `Nr. 1 b)2` | Je ein Fall mit vollständigem Freitext und `PASS`. Das angehängte Wort oder die Ziffer führt die Form nach `b)` fort. |
| `Nr. 999?` mit U+202F innerhalb der Markerform | Fall mit vollständigem Freitext und `PASS`. Das syntaktische Leerzeichen in `Nr. k` bleibt ASCII. |
| `Anm. 1, Nr. 999` und `Anm. 1 und Nr. 999` | Je `SPEC-150 Anm. 1 Nr. 999` als Stellenbefund. |
| `Nr. 1 a) (01) und b)` und `Nr. 1 a) (0) und b)` | Je `SPEC-150 Nr. 1 b)` als Stellenbefund. |
| `Nr. 777.5` und `Nr. 1 und 777.5` | Explizite Nr. 777 mit Stellenbefund. Die Folge mit `und 777.5` steht vollständig im Freitext eines bestandenen Falls. |
| `Anm. 1 bis Abschnitt Nr. 999` | Fall mit vollständigem Freitext und `PASS`. Die Abschnittsprosa beendet die strukturierte Verarbeitung. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/spec-abdeckung.sh`, Grenzprüfung und Werkzeugumgebung | Geprüft, ohne Befund. `markenende` hält die Wortfortsetzung mit `[:alnum:]` und Unterstrich für Zahl und Buchstabe. `C.UTF-8` wird allein für `ZUSAMMEN` gesetzt. Quellen-, Definitions- und Matrixverarbeitung sowie Sortierung behalten `C`. Der bestehende Werkzeugrahmen in `tools/repo/gradle.sh` verwendet dieselbe Locale. |
| `tools/repo/spec-abdeckung.sh`, Befundvorrang und Zusammenführung | Geprüft, ohne Befund. Die Prüfung erhält den Kontext aus Abschnitt, Anmerkung und Nummer. Ein Stellenbefund beendet die Verarbeitung des betroffenen Tags vor der Fallliste. Gültige Tags behalten den vollständigen Freitext und die Herkunftsauswertung. |
| `tools/repo/spec-abdeckung-selbsttest.sh` und `tools/repo/spec-abdeckung/beispiele.sh` | Geprüft, ohne Befund. `stellen_formgrenzen` enthält 66 Eingänge mit 32 Stellenbefunden und 34 vollständigen Freitexten. Der archivierte Lauf beobachtete 34 grüne Beispiele und 83 rote Mutationen. `wortgrenze-ohne-utf8` fährt allein `ZUSAMMEN` in `C` und scheitert an `stellen_formgrenzen`. |
| `harness/README.md` und `harness/sensors/spec-abdeckung.md` | Geprüft, ohne Befund. Die Sensorzeilen und ihre Beschreibung führen dieselbe Wortgrenze im Commit der Werkzeug- und Fixture-Änderung. Die gezählte Einheit bleibt die Kennung. |
| `spec/`, `docs/plan/adr/` und Slice-Plan | Geprüft, ohne Befund. Der Korrekturdiff enthält keine Änderung an Spec oder ADR. Von Laufstand `3d17e24c` bis `38e35d236` ändert sich allein der Slice-Plan in der Abschlussdokumentation. |
| Archivierter Vollgate- und Bestandslauf | Geprüft, ohne Befund. `make -j2 gates spec-abdeckung` auf `3d17e24c` endete nach 318 s mit Exit 0. Die protokollierten Eingangs-Hashes stimmten überein. Das Werkzeug meldete 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Befunde. Der Lauf enthielt 558 bestandene Vertragsfälle, fünf gültige Integrations- und DDL-Einheiten und 0 Doku-Befunde. Eigene `cmp`-Aufrufe für die archivierte Fallliste und Matrix gegen slice-347 lieferten beide Exit 0. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. F-1 und F-4 sind geschlossen. Für F-2 und F-3 bestätigt die Nachschau die Korrekturen.

**Übergabe:** Der Verifier erhält den Bericht und die archivierten Laufbelege für die unabhängige DoD-Prüfung.
Die Nachschau hat den kombinierten Gate- und Bestandslauf am korrigierten Stand aus dem Archiv geprüft und
den Zusammenführungsschritt separat ausgeführt.
