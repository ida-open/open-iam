# `make docs-check` — Doku-Gate: Referenzen, Zeilenlänge und Gleichlauf gepinnter Werte

## Vertrag

Verletzt ist: ein Verweis der Dokumente löst nicht auf, eine Kennung trägt keinen Link, eine Regel der Module in
`modules:` von `.d-check.yml` ist verletzt, eine Zeile einer Markdown-Datei der Scan-Menge hat mehr als 120
Zeichen, oder ein Pin des Blocks `pinsync` hat in seinen Quellen nicht denselben Wert. Die Referenzen legt
[`SPEC-023`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest; Prüfbereich, Zählweise, Ausnahmen
und Schwelle der Zeilenlänge legt [`SPEC-286`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest.
Diese Datei sagt zur Zeilenlänge, wo das Grün endet und wie ein Lauf zu lesen ist. Die Scan-Menge legt der Block `scan`
in `.d-check.yml` fest. Das lokale Gradle-User-Home `.cache-gradle/` liegt außerhalb der Scan-Menge.

## Grenze — was das Grün der Zeilenlänge nicht abdeckt

1. **Eingerückter Code-Block ohne Zaun** — er ist keine Ausnahme; seine Zeilen zählen wie Prosa. Ein Zaun hinter `>`
   (Zitat) ebenso: Seine Zeilen werden gemessen.
2. **Eingerückte Tabellenzeile ab vier Leerzeichen** — ausgenommen sind nur Zeilen mit bis zu drei Leerzeichen vor dem
   `|`. Eine Tabelle unter einer Listenmarke von vier Spalten (`10. `) oder in einer verschachtelten Liste steht mit
   vier und mehr Leerzeichen davor und wird gemessen, ebenso eine Zeile mit Tabulator oder geschütztem Leerzeichen
   (U+00A0) vor dem `|`, eine Zeile `> |` und eine Zeile ohne führendes `|`.
3. **Kein Listenkontext** — das Modul kennt keine Listen; eine Tabelle auf der Zeile der Listenmarke (`- | a | b |`)
   beginnt nicht mit Leerzeichen und `|` und wird gemessen.
4. **Ein Wort über der Grenze** — eine Zeile mit einem Wort, das allein länger als 120 Zeichen ist (etwa eine lange
   URL), ist ausgenommen, auch mit umbrechbarem Text davor.
5. **Kein Zeilen-Marker** — `d-check:ignore` wirkt für diese Prüfung nicht.
6. **Ausgenommene Dateien** — `harness/mk/ai-harness-init.md` schreibt das Werkzeug `ai-harness-init` bei jedem Lauf
   neu, und die Rollen-Typen und Workflow-Commands unter `.claude/` legt der Bootstrap aus Vorlagen ab; beide stehen in
   `exempt-paths` des Blocks `linelength` in `.d-check.yml` und werden nicht gemessen.

**Wie groß der Ausschnitt ist, sagt der Lauf, nicht diese Datei:** `make docs-check` nennt auf stderr zur Zeilenlänge
die Zahl der geprüften Dateien und Zeilen und die über ein Wort ausgenommenen Zeilen. Sie sagt etwas über die
Scan-Menge, nicht über das Repo.

## Grenze — was das Grün des Gleichlaufs der Pins nicht abdeckt

Das Modul `pinsync` prüft nur die Pins und Quellen im Block `pinsync` von `.d-check.yml`; ein Wert, der an zwei
Stellen steht und dort nicht eingetragen ist, fällt nicht auf. Pins und Befundarten legt
[`SPEC-294`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest.
Die zweite Quelle der Pins neben der Spezifikation ist
[`ADR-0025`](../../docs/plan/adr/0025-testinstanz-der-scim-integrations-e2e.md).
Eingabefehler enden mit Exit 2 ohne Befund: ein Pin mit weniger als zwei Quellen, ein Muster ohne genau eine
Fanggruppe, eine Quelle, die fehlt, ein Verzeichnis oder ein Symlink ist oder sich nicht lesen lässt, und jede andere
ungültige Konfiguration. Trifft ein Muster keine oder mehr als eine Zeile, ist das ein Befund (`pinsync-no-match`,
`pinsync-ambiguous`), kein stilles Grün.

## Grenze — was das Grün der Review-Zusagen nicht abdeckt

Das Modul `reviews` prüft, dass zu einem abgeschlossenen Plan mit Review-Zusage ein Report mit seiner Nummer im Namen
vorliegt, nicht, was darin steht. Archivierte Kurzfassungen zählen nicht. Was geprüft wird, legt
[`SPEC-504`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) fest; die Entscheidung ist
[`ADR-0065`](../../docs/plan/adr/0065-pruefung-der-review-zusagen.md).

## Ausgabe und Ausgänge

Je Befund eine Zeile mit Datei und Zeile, dem Grund-Code und der Meldung; für die Zeilenlänge `max-chars=120`,
`line-chars-exceeded` und die gemessene Länge.

| Exit | Bedeutung |
|---|---|
| 0 | kein Befund |
| 1 | mindestens ein Befund |
| 2 | eine Ausnahme von `make solid-check` ohne offenen Slice oder sonst ungültig; Eingabefehler: eine Konfiguration von d-check ist ungültig, etwa `linelength.max-chars` fehlt oder ist keine ganze Zahl, ein Schlüssel ist unbekannt, oder ein Glob in `targets.makefiles` trifft keine Datei |

Der Lauf ist netzlos. In `make gates` fährt `make docs-check-host` das mit `make dcheck-fetch` abgelegte Programm am
Rechner; `make docs-check` fährt ihn im Image, wo das Programm nicht liegt, und hängt das Repository dann nur lesend
ein. Tag und Digest legt `d-check.mk` fest.

## Ausnahmen von `make solid-check`

`make docs-check-host` hält vor den Dokumenten jede Ausnahme in `tools/repo/solid/ausnahmen.txt` gegen die Regeln aus
[`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag), ausgenommen den Ablauf. Rot wird damit
auch ein reiner Doku-Stand, der den Plan des auflösenden Slice nach `done/` verschiebt. Die Prüfung läuft bei jedem
Aufruf, auch wenn der lokale Stempel gilt; bei Exit 2 startet d-check nicht. Sie braucht keines der Werkzeuge von
`make solid-check`; Form und Meldungen stehen in [`solid-check.md`](solid-check.md#ausnahmen). `make docs-check` prüft
die Ausnahmen nicht. Die Fälle fahren `make solid-fixtures` und `make stempel-probe`.

Grenze: Den Ablauf meldet allein `make solid-check`. Exit 2 gibt auch eine Prüfmenge, die `make solid-check` abweist,
etwa ein Kotlin-Pfad mit Leerraum.

## Lokaler Stempel

`make docs-check-host` übernimmt sein letztes grünes Ergebnis mit Exit 0 und nennt das in der Ausgabe, solange keine
versionierte oder neue Datei des Arbeitsbaums und nicht das Programm d-check sich ändert; unter `stempel/` zählen allein
Pfad und Modus. Merkmal und Ablauf legt
[`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 11 fest. Der Stempel liegt
unter `.harness/state/lokaler-stempel/`. `make docs-check` übernimmt nie. Die Fälle fährt `make stempel-probe`.

Grenze: Ein übernommenes Ergebnis bemerkt keine Änderung an einer von git ignorierten Datei, die ein Dokument verlinkt
oder d-check liest, und nicht den Wegfall eines verlinkten Verzeichnisses, in dem keine versionierte und keine neue,
nicht ignorierte Datei liegt, etwa eines leeren.

## Bindung

[`ADR-0033`](../../docs/plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md) (Zeilenlänge) und
[`ADR-0025`](../../docs/plan/adr/0025-testinstanz-der-scim-integrations-e2e.md) (Pins der Testinstanz),
[`ADR-0211`](../../docs/plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) (lokaler Stempel),
[`ADR-0221`](../../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) (Ausnahmen) ·
Spec-Kennungen
[`SPEC-023`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-080`](../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-286`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) und
[`SPEC-294`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) · Schwelle 120 Zeichen
