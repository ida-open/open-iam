# Verifikation zu slice-295 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-295`, Quellstand `305611c16495468b43c1a9f577c01c6b201149c1`.
Gemeinsamer Prüfstand `838da135bbb96b591ba509f3d51a89253896a297` auf Hauptstand `de16a9d4b`.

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

- Definition of Done und Liefergrenzen in `slice-295`.
- SPEC-253 Nr. 2, SPEC-256 Nr. 2 c), SPEC-441 Nr. 4 f) und SPEC-446 Nr. 1.
- [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- Unabhängige Code-Nachschau auf `305611c1`. Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Lesefälle und Mandant | Das Bereichsorakel trennt fehlende Version, Altversion ohne Beleg und vorhandene Version mit Beleg. Für identische Objektkennungen hält der Datenbankport die Mandanten und Geltungsräume auseinander. Der reguläre `versions`-Aufruf erhält Reihenfolge und Inhalt. Die Probe auf dem Altbestand erwartet beim fehlenden Herkunftsfeld `TransactionFailed.Kind.UNAVAILABLE`. |
| Ereignis und Commit | Anlage und Änderung vergleichen Ereignis-ID, fachlichen Zeitpunkt und Korrelation mit dem tatsächlich geschriebenen Ereignis. Der Prüffall gleicht die Urheber mit dem `CauseSet` desselben Ereignisses ab. Die Neuberechnung liest den Beleg mit Job-Korrelation und dem Ereignis der gespeicherten Version. Eine unveränderte Aktualisierung erzeugt keine neue Version. Der simulierte Abbruch erhält Versionen und Outbox auf dem vorherigen Stand. |
| Herkunftsablage und Löschung | Unzulässiges `record` für Altversion, fehlende Version und doppelten Beleg wird getrennt geprüft. Nach physischer Outbox-Bereinigung bleibt der Beleg lesbar. Objekt- und Mandantenlöschung löschen die zugehörige Historie. Der PostgreSQL-Fall prüft die gespeicherte pseudonymisierte Form und die Herkunftsurheber in der Historienzeile. |
| Upgrade | Neutraler Plan und gepinntes d-migrate liefern die Herkunftsspalte für Registry und Legacy. Bestehende Versionen behalten ihre Werte und erhalten SQL-NULL als Herkunft. Der Typ `audit_history` belegt die Trennung von Objekt- und Historientabellen. Ein physisch gültiger Teilplan wird gegen vollständige Kataloge vor der DDL abgewiesen. Die Zielkatalogprobe belegt die atomare Rücknahme eines fehlgeschlagenen Upgrades. |

`slice-057` erzeugt die Positions- und Wegbelege im produktiven Prozessschritt und
führt Kandidatenwahl, Rückwechsel und Fehlerabschluss aus. Dieser Slice belegt die
entsprechende Portform mit einem gespeicherten Testbeleg. `slice-190` übernimmt die
Umstellung des direkten Account-Schreibpfads auf den Kernwriter. Die öffentliche
Adapterbeschreibung führt die explizite Bindung des Herkunftsports.

## Laufbelege

- `make gates` auf `838da135` liefert Exit 0, 556 bestandene Vertragsfälle
  und null SOLID-Befunde. Das JUnit-Archiv enthält 13632 ausgeführte Fälle in
  244 Suiten ohne Fehlschläge, Fehler und Auslassungen.
- Auf demselben Prüfstand liefert `make durchstich` 277 bestandene Fälle.
  `make durchstich-keycloak` liefert 13 bestandene Fälle. `make durchstich-ganzer-weg`
  liefert 1 bestandenen Fall. Alle drei Durchstiche liefern Exit 0 und die Rohberichte
  enthalten null Fehlschläge, Fehler und Auslassungen.
- Der OOM-Kill-Zähler blieb über alle vier Läufe und beide getrennten Gegenproben unverändert.

Der fokussierte PostgreSQL-Lauf auf `0d0047e8` bestand mit 24 Fällen in sieben Suiten.
Der Quellstand `305611c1` ergänzt daran allein die Sensorzeile. Im gemeinsamen Stand
nutzt der lesende Objektpfad einen eigenen Transaktionsträger. Die Schreibbindung der
Herkunft bleibt im selben Commit und wird im gemeinsamen Durchstich erneut geprüft.

## Gezielte Gegenprobe

Der separate Prüfstand `3a67e136` über `838da135` speichert in einer Zeile die
Ereignis-ID als Herkunftskorrelation. Das Outbox-Ereignis und das Prüforakel verwenden
weiterhin die Korrelation des Aufrufs. `make -j1 durchstich` liefert Exit 2. Die Rohsuite
enthält zwei Fälle. Einzig `assertWriterProvenance` meldet die falsche Korrelation.
Ereignis-ID und fachlicher Zeitpunkt stimmen in Soll und Ist überein. Im Ist entspricht
die Korrelation der Ereignis-ID. Der Kontrollfall für den transaktionsgebundenen Beleg
und die Bereichsabfrage besteht. Die Rohsuite enthält null weitere Fehler und Auslassungen.

Der SHA-256 des Produktdiffs lautet
`9ec5123decafb2d0b3010dad4161cb93494e3768f30a70aa0401b7e18ad3af4d`. Der SHA-256 des Auswahlpatches lautet
`6ef69497d8dba413c0fe5d8e6d185b7ca2b8fee6e6ad082ef2556909b544c7a6`. Prüf-Commits, Roh-XML und Logs
bleiben als getrennte Belege erhalten.

## Verdikt

Die technischen Lieferpunkte sind bestätigt. Das Herkunftsorakel erkennt die gezielt
falsche Korrelation. Die formale Closure verankert Review, Verifikation, Risikoausgänge
und den Lerneintrag.
