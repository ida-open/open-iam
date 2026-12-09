# Verifikation zu slice-294 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-294`, Quellstand `49c02c10d80fcc2a8b3a57354af3153f7a18f8e1`.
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

- Definition of Done und Liefergrenzen in `slice-294`.
- SPEC-041, SPEC-382, SPEC-384, SPEC-385, SPEC-388 und SPEC-441.
- [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- Unabhängige Code-Nachschau auf `49c02c10d`. Der dortige Sensorbefund ist im
  Sensorindex des gemeinsamen Kandidaten nachgezogen. Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Modellprüfung und Auswertung | Die realen Regeltests vergleichen Compiler und Policy bei Typprüfung, Mikrosekundenpräzision, Verbotsvorrang und verbrauchtem Budget. Die Graphprobe beginnt ohne aktiven Stand mit `DENY`. Ein defekter aktiver Inhalt liefert auditiertes `FAILED`. Die Katalogprobe bindet Signatur, Mandant, Paketart und die höchste Aktivierungssequenz. |
| Lesender PostgreSQL-Port | Ein signiertes, aktives Modell liest persistierte Objektwerte, zugewiesene Berechtigungen und Wege in beiden Richtungen. Entzug, unterbrochener Weg, ruhende Kante und gleiche Kennungen im Nachbarmandanten liefern `DENY`. Die PDS-Vertragsfälle lesen an der registrierten PostgreSQL-Sicht mit Richtung, Zahl, Cursor, Ruhemerkmal und Geltungsraum. |
| Gemeinsamer Lesestand | Ein zweiter Datenbankaufruf unterbricht einen Weg nach der Modelllesung. Der aktuelle Aufruf bleibt bei `ALLOW`, der nächste liefert `DENY`. Die Objektportprobe belegt den Lesestand auch am normalen Einstieg. Weitere Fälle lesen nach der regulären Rechte-Sperre und am erstmals angelegten Rechtezähler. |
| Fehlersignale | Der PostgreSQL-Fall entzieht dem Port gezielt seine Relationsquelle. Der direkte Port liefert `FAILED` mit `POLICY_UNAVAILABLE` und liest in derselben Transaktion weiter. Nach Wiederherstellung entscheidet er erneut mit `ALLOW`. Ein nativer Sperrkonflikt bleibt `TransactionFailed.Kind.CONFLICT`. Die Unit-Fälle trennen Verbindungsverlust und missglückte Wiederherstellung. |

Die ausgelieferte PostgreSQL-Lesesicht deckt den geplanten Objekt- und Relationsweg ab.
`slice-073` trägt die Umstellung des produktiven Starts und den Rollenweg. `slice-291`
trägt die Prüfung und Sperrwahl für rechtewirksame Mutationen. `reviewer`, `beneficiary`,
`requestedRole` und `requestedTarget` folgen mit ihren IAM-Datensatzlesern in Welle 005.


## Laufbelege

- `make gates` auf `838da135` liefert Exit 0, 556 bestandene Vertragsfälle
  und null SOLID-Befunde. Das JUnit-Archiv enthält 13632 ausgeführte Fälle in
  244 Suiten ohne Fehlschläge, Fehler und Auslassungen.
- Auf demselben Prüfstand liefert `make durchstich` 277 bestandene Fälle.
  `make durchstich-keycloak` liefert 13 bestandene Fälle. `make durchstich-ganzer-weg`
  liefert 1 bestandenen Fall. Alle drei Durchstiche liefern Exit 0 und die Rohberichte
  enthalten null Fehlschläge, Fehler und Auslassungen.
- Der OOM-Kill-Zähler blieb über alle vier Läufe und beide getrennten Gegenproben unverändert.

Der fokussierte PostgreSQL-Lauf auf `49c02c10d` bestand mit 23 Fällen in vier Suiten.
Das Vollgate belegt die beiden Unit-Fälle zur Fehlerweitergabe auf JDK 21 und JDK 25.

## Gezielte Gegenprobe

Der separate Prüfstand `664a51fe` über `838da135` ändert die Zuordnung
für SQLSTATE `42P01` nach erfolgreicher Savepoint-Wiederherstellung. Der unveränderte
Ausfall der Relationsquelle erzeugt so am direkten Policy-Aufruf eine technische Ausnahme.
Der Prüfzusatz liest danach erfolgreich das gespeicherte Dokument in derselben
Transaktion. Anschließend scheitert die Assertion auf die geforderte öffentliche
Antwort `FAILED` mit `POLICY_UNAVAILABLE` an der technischen Ausnahme. Die unveränderten
Kontrollfälle für Statement-Timeout und nativen Sperrkonflikt bestehen. Die Rohsuite
enthält drei Fälle, einen gezielten Assertion-Fehler und keine weiteren Fehler oder
Auslassungen. `make -j1 durchstich` liefert Exit 2.

Der SHA-256 des Produktdiffs lautet
`4cae2d79a37223728606c350c5fa51d66bc4131e8b7e48d47d70dbce7b349a44`. Der SHA-256 des Prüfdiffs lautet
`43769622857c82de1c4576aa10b9f0d5d9c4536aaf1d4349cf8b1dea0f250913`. Prüf-Commits, Roh-XML und Logs
bleiben als getrennte Belege erhalten.

## Verdikt

Die technischen Lieferpunkte im vorgesehenen Objekt- und Relationsumfang sind bestätigt.
Die formale Closure verankert Review, Verifikation, Risikoausgänge und den Lerneintrag.
