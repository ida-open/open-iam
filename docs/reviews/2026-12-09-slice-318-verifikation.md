# Verifikation zu slice-318 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-318`, Quellstand `b409c2cb2f77daecc2c99bc7d83ae502da8b3a61`.
Gemeinsamer Prüfstand `2bd399616d62a4af8add19ce3ad62e84f07f8694` auf Hauptstand `bfb77af94`.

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

- Definition of Done und Liefergrenzen in `slice-318`.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- SPEC-236 Nr. 3 bis 5 und 7, SPEC-441 und die neutrale Schemaableitung. `AGENTS.md` §3.9 und §6.
- Unabhängige Code-Nachschau `2026-12-09-slice-318-code.md`.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Neutrale Datenhaltung und gespeicherter Bestand | PostgreSQL beobachtet den zunächst leeren Mandantenbestand, den wieder geöffneten Bestand nach erneuter Komposition und die Mandantentrennung. Der MAC-Leser führt erfasst gebrauchte Schlüssel einschließlich noch lesbarer früherer Zustände. Bloß angekündigte oder vernichtete Kennungen liegen außerhalb der Lesemenge. Ein additives d-migrate-Upgrade erhält den vorhandenen Betreiberbestand und ergänzt die beiden anfangs leeren Tabellen. |
| Erste Siegelbindung und Konkurrenz | Ein absichtlich abgebrochener Erstschreibvorgang hinterlässt keine Siegelzeile. Eine bestätigte erste Bindung ist für den konkurrierenden Aufruf nach dessen Wiederholung sichtbar. Die Probe belegt den Konflikt vor der Wiederholung und den atomaren Abbruch bei abweichendem Provider-Bestand. Die bestehende Zeile bleibt erhalten. |
| Transaktionales Fortführen und Genauigkeit | Die Probe prüft bedingte Fortschreibung und die Ablehnung eines alten erwarteten Zustands. Der parallel laufende Abgleich wartet auf die bestehende Schreibtransaktion. Nach bestätigter Fortschreibung verwendet die spätere Sicht den neuen Schlüssel. Die Zeitwerte bleiben im PostgreSQL-RecordStore auch bei einer Nanosekunde Abstand unterscheidbar. |

Die schreibende Anwendung des Bestands liegt in `slice-317`, der Quellvergleich in `slice-314` und der
periodische Abgleich mit Audit, Laufanlage und Worker in `slice-280`. Der Betreiber-Port bleibt
für Verwahrung und Vernichtungsbestätigung zuständig.

## Laufbelege

- `make gates` liefert auf `2bd39961` Exit 0. Das JUnit-Archiv enthält 13694 Fälle
  in 254 Gate-Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht.
- Auf demselben Prüfstand liefern `make durchstich` 339 bestandene PostgreSQL-Fälle in
  62 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält nur von den Prüfläufen geschriebene Stempel.

## Verdikt

Die drei technischen Lieferpunkte zu Schlüsselbestand, Erstbindung und Fortschreibung sind bestätigt.
Die formale Closure verankert Integration, Review, Risikoausgänge und Lerneintrag.
