# Verifikation von Slice 285 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-285` auf `ba8ca8eeb3bcbbc1f111bea653c04fdd812a97df`.
Vergleichsstände sind `3717f8ed47ca4ee384d4af32abdfd4496bf9f917` und
`c4cd794815e6e14fae86bca4a23cb00e356956a2`. Die Mutation basiert auf `3717f8ed`.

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

- `slice-285` §§1–7, skalare Auswertung aus `slice-281` und Rückwärtssuche aus `slice-282`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik).
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) ·
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- SPEC-254 Nr. 2 und 6, SPEC-255 Nr. 3, SPEC-443, SPEC-460, SPEC-461 und REG-E2E-016 (SPEC-466).
- `AGENTS.md` §3.9, `.claude/agents/verifier.md` und
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Ausdruck, produktiver Schreibpfad und historische Werte

Die Typprüfung übernimmt Kardinalität und Elementtyp der deklarierten Endattribute. Die
Relationsauswertung behält einen Eintrag je Weg und die Auswertung sortiert Texte anhand
ihrer UTF-8-Bytes und Zahlen numerisch. `MultiRelationPathDurchstichTest` dreht die Kennungsfolge
zweier ansonsten gleicher Graphen um und erreicht dasselbe Endobjekt über zwei Wege. Beim Text
unterscheidet ein Paar aus U+E000 und U+10000 die UTF-8-Bytefolge von einer UTF-16-Sortierung. Die
Dezimalwerte `9007199254740992.01` und `9007199254740992.02` bleiben exakt unterscheidbar.

Der Fall aktiviert ein signiertes Paket und ruft die produktive Neuberechnung über
`Basiskomposition` auf. Die erste Runde liefert pro Graph einen typisierten leeren Wert und das
gefüllte Ergebnis. Der Vergleich der PostgreSQL-Versionen hält das ursprünglich fehlende Attribut
getrennt von der geschriebenen leeren Liste. Die zweite Runde ändert das gemeinsame Endobjekt,
löst den Folgeauftrag mit einem öffentlichen lokalen Änderungsbefehl aus und liest den berechneten
neuen Stand sowie die bisherigen Stände über `PostgresRegisteredObjectStore`. Die Rückwärtssuche
über Mehrfachpfade hat einen eigenen Plananschluss. Die Probe belegt zudem die Heraufstufung eines
Ganzzahlwerts zu einem Dezimalwert über den aktivierten Katalog und die Historie.

## Grenzen, Kodierung und Bestandsvektoren

`DecimalListEvaluationTest` prüft `(4, 2)` einschließlich `0.0100` und `99.99`, die abgewiesenen
`0.001`, `1.001`, `100.00`, sowie die Grenze bei `(2, 2)`. Der Gegenfall mit 39 signifikanten Stellen
bei einem 39-stelligen Ziel belegt das unabhängige Ausdruckslimit. Die Prüfung bricht vor Bildung
des Schreibentwurfs mit `EVALUATION_ERROR` ab. `ObjectCommandContentTest` belegt Positions- und
Längensensitivität, drei getrennte typisierte Leerlisten und Wertsymmetrie bei `1.0` und `1`.

Der PostgreSQL-Codec-Fall liest Objektspalte und Historie nach dem Schreiben. Die native Form ist
JSON mit exakten kanonischen Dezimalstrings `"0"` und `"1E+3"`, die aus `0.00` und `1000` entstehen.
Beide Lesepfade verwerfen jeweils das ganze Array bei `"-0"`, `"1000"`, `"-2.50"`, einer JSON-Zahl
oder `null`. Die Text- und Ganzzahlvektoren bleiben bei Befehlsbytes, Digest, Snapshot und
Objektspeicher stabil. `SnapshotFormTest` weist Elementtypwechsel trotz gemeinsamer `json`-Spalte als
`INCOMPATIBLE` aus. Die Migration vorhandener Attribute bei einem Elementtypwechsel liegt bei der Anwendung.

Der unabhängige dritte Code-Review `2026-12-09-slice-285-code-r3.md` schließt F-5 und F-6.
Der Prozessfall beobachtet `EVALUATION_BASIS_DORMANT`, den Status `FAILED` im aktuellen DECIDE-Schritt
und eine leere Folge-Claimliste. Die Integration behält den Produktfall und den Decoder aus
`6d15595ced70f11afb709f52595512bf67db6384` bei. Sensorindex und Signaturstand enthalten die Bindung.

## Sensorbelege und bewusste Gegenproben

Der erste Einzelstand `6d15595c` besteht `make gates` und `make durchstich`. Die archivierten
PostgreSQL-Rohdaten führen 218 Tests ohne Fehler, Fehlschläge oder ausgelassene Fälle. Die
Kern-, Digest- und Snapshot-Proben sind in den JUnit-Suites für JDK 21 und 25 jeweils grün. Auf
`3717f8ed` sind beide Mehrfachpfad-Fälle und der DECIDE-Fall belegt. Der Lauf meldet einen
Aufbaufehler in der getrennten Löschprobe. Bis `c4cd7948` ändert sich ausschließlich deren
Tabellenreferenz außerhalb der Stempel.

Die drei Durchstichtargets enden auf `c4cd7948` jeweils mit Exit 0. Die Rohberichte
weisen 240 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Fall über den ganzen Weg aus.
Fehlschläge, Fehler und ausgelassene Fälle sind jeweils null. Das Vollgate endet in
`solid-check` wegen der Funktionslänge im Löschtest mit Exit 2. Die Auslagerung der beiden
Abbruchassertionen auf `a235b79c` lässt diesen Befund bestehen. `ba8ca8ee` zieht zusätzlich den
Aufbau der Tresorrollen und die Prüfungen des Workerabschlusses in eigene Methoden. Die fachlichen
Prüfungen laufen in derselben Reihenfolge mit denselben Assertions. Die 42 Stempelübernahmen aus
dem bestandenen R2-Testlaufteil stimmen einzeln in Kennung und Hash mit dessen Log überein.

`make gates` endet auf `ba8ca8ee` mit Exit 0. Start- und Nachweis-Hash stimmen überein.
Der Vertragsbericht weist 556 bestandene Fälle aus. Architektur und SOLID melden null Befunde.
Der Lauf übernimmt 40 von 44 stempelbaren Einheiten und ändert ausschließlich die beiden
Stempel der Referenzanwendung.

Die drei Durchstichtargets enden auf `ba8ca8ee` mit Exit 0. Die Rohberichte
weisen 240 PostgreSQL-Fälle, 13 Keycloak-Fälle sowie den Fall über den ganzen Weg aus.
Es gibt jeweils null Fehler, Fehlschläge und ausgelassene Fälle.

Die isolierte Gegenprobe `990db2984060601753a736fcdfd57009c4efda0e` dreht nur die
Dezimalsortierung um und entfernt die Kanonizitätsprüfung des Dezimaldecoders. REG-E2E-016
scheitert beim Versionsvergleich an der Dezimalliste. Der Codec-Fall scheitert, weil für den
ersten nichtkanonischen String die erwartete `IllegalStateException` ausbleibt. Beide Namen
und die Fehlerstellen stehen im Roh-XML von `MultiRelationPathDurchstichTest`. Der fokussierte
Lauf endet mit Exit 2 nach drei JUnit-Fehlschlägen, darunter die Sperrprobe für `slice-293`.
Die getesteten Klassen und ihre jeweiligen Produktpfade sind von `3717f8ed` bis `ba8ca8ee`
dateigleich.

## Verdikt

Die technischen Lieferpunkte aus §2 sind auf `ba8ca8ee` belegt. Die §6-Proben decken
Dezimalgrenzen, Abweisung nichtkanonischer Kodierungen, Wertgleichheit und Bestandstreue ab.
Die Closure verankert die unabhängigen Prüfberichte, hält die Risikoausgänge fest und
vermerkt die Registersichtung. Die Wellen-Closure prüft die Bezüge zwischen Anker,
Folge-Slice und Register.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
