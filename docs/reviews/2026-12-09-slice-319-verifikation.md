# Verifikation zu slice-319 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-319`, Quellstand `9672abcdc8f6b51bbc4a0c6499ba4441e27a3a65`.
Gemeinsamer Prüfstand `db74fff90ba1fdb09957c16da227b0e2fb97f39e` in Welle 004.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-319`, Speichergrundlage von `slice-291`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
  SPEC-386 Nr. 9 a), SPEC-441 Nr. 6 i), SPEC-446 und `AGENTS.md` §3.9.
- Code-Erstprüfung und Nachschau R2 zu Portvertrag, Betrieb und Textform am Stand
  `99c14a5f`. Nachschau R3 prüft `9672abcd` und die Integration. Der Zuschnitt bündelt die
  bestehenden Zustandsprüfungen in derselben Löschprobe.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Portabler bestimmter Ausgangswert | Die additive Datenform erhält Typ und Wert für Dezimal, Datum, Zeitpunkt und typisierte Listen. PostgreSQL belegt Zahl, Text, Wahrheitswert, SQL-NULL und pseudonymisierte Altformen unverändert an beiden Leseeinstiegen. Die älteren Einzel-, Objekt- und Seitenleser weisen portable Werte außerhalb der Skalarform ausdrücklich ab. |
| Schreiben, Wertsemantik und Transaktion | Die PostgreSQL-Orakel prüfen Einfügen, Versions-CAS, Seitenfortsetzung, Entfernen, Mandantengrenze und Rollback. Zwei zulässige Textdarstellungen desselben Dezimalwerts ergeben denselben Zahlenwert im Einzelwert und im Dezimallisten-Element. Die beiden gültigen Unicode-Darstellungen ergeben denselben Text; eine unzulässige Eingabe beim Schreiben erhält die vorhandene Version. Eine ungültige oder unbekannte Speicherform liefert einen ausdrücklichen Lesefehler. |
| Aktive Leser und produktive Löschung | Die Referenzkomposition bindet denselben Speicher an Scheduler und laufende Neuberechnung. Der Erstberechnungsprüfer verwendet bei vorhandener Capability die portable Sicht. Der PostgreSQL-Löschfall belegt die Entfernung des portablen Vermerks innerhalb derselben Transaktion sowie sein Fortbestehen nach einem Rollback. |

Die additive Fähigkeit verwendet die bestehende PostgreSQL-Spalte und lässt die skalaren Deklarationen
erhalten. Die JVM-Signaturen des geprüften Artefakts weisen die vorhandenen skalaren Methoden,
den parameterlosen PostgreSQL-Adapterkonstruktor und die zusätzliche Capability aus.
SPEC-441 Nr. 6 i) und die Kompositionsanleitung legen die Reihenfolge der Umstellung fest.
Die Leser einschließlich Worker werden vor den Schreibern portabler Ausgangswerte umgestellt.
Der Betrieb mit rein skalaren Altadaptern behält seinen bisherigen Speichervertrag.

Die Rechteprüfung, Pfadvorschau und Bedingungen für die Aufhebung eines Vermerks liegen bei `slice-291`.
Die Verifikation prüft die portable Speichervoraussetzung und ihre bestehenden produktiven Leser.

## Laufbelege

- `make gates` liefert auf `db74fff9` Exit 0. Das JUnit-Archiv enthält 13700 Fälle
  in 256 Gate-Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht. Der Lauf übernimmt 0 der 44 stempelbaren Einheiten.
- Auf demselben Prüfstand liefern `make durchstich` 355 bestandene PostgreSQL-Fälle in
  65 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält nur von den Prüfläufen geschriebene Stempel.

## Verdikt

Die drei technischen Lieferpunkte des portablen Blockspeichers sind bestätigt. Die formale Closure
verankert Integration, Review, Risikoausgänge und den Lerneintrag.
