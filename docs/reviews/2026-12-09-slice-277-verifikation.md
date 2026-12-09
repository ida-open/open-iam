# Verifikation zu slice-277 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-277`, Quellstand `af7b3e669d5759da53d023d38bb504cf34a35ffd`.
Gemeinsamer Prüfstand `b9bbdd611d6aeaacc30e3d658fe7945c09f23ab1` auf Hauptstand
`c3ad8fc6`. Der Diff zwischen Quell- und Prüfstand übernimmt zwischenzeitliche Änderungen
von `main`. Anpassungen an Dateien des Slice betreffen die Sensorbeschreibungen
und den Portsignaturstand.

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

- Definition of Done, Anfangsprofil und Liefergrenzen in `slice-277`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-026, SPEC-300 Nr. 8, SPEC-402 Nr. 3, SPEC-428, SPEC-429 Nr. 3–6 und 9,
  SPEC-462 Nr. 6 sowie SPEC-492 Nr. 8.
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- Unabhängige Code-Nachschau auf `af7b3e669`. Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Rollen und Mandant | `BrokerIntakeBinding` ordnet die konfigurierten Typmengen den Abonnements zu. Die Mandantentransaktion trennt gleiche Ereigniskennungen. Ein aus einem fremden Mandanten übernommener Prüfwert bindet dort keine Wirkung. |
| Prüfwert und Reihenfolge | Der Port prüft Zeile, Urheber und Zeitgrenze vor dem Digest. Der Bytevektor belegt Längenpräfixe und SHA-256. Der PG-Fall verändert Typ, Body, Mandant und Nachrichten-ID, einschließlich der Großschreibung derselben UUID. Eine abgekürzte UUID wird schon als unlesbare Eingabe abgewiesen. |
| Commit und Wiederholung | Der Haltepunkt beobachtet die offene Bestätigung vor Commit. Der Rollen-`RETRY` rollt die Wirkung zurück. Ein unbekannter Commit bleibt wiederholbar. Dieselbe Nachricht erreicht Prozess- und Neuberechnungsanschluss unabhängig. |
| Aufnahme und Abschaltfrist | Adapterprüfung und `READY` geben die Aufnahme frei. Der Wechsel zu `SHUTTING_DOWN` sperrt sie vor `stopWorkers`. Der Test hält einen offenen Commit bis `CLOSED` fest und prüft `RETRY`, persistierte Wirkung und idempotentes Replay. Der Vorfristfall quittiert. |
| Erklärte Verbraucher | Der Port reicht eine eigene geprüfte Hülle weiter. Ein Verbraucher öffnet seine eigene Transaktion. `RETRY` führt beim nächsten Versuch zum erneuten Aufruf beider Teilnehmer. Nach dem ersten erfolgreichen `VERIFIED` verwendet dieselbe Bindung das festgehaltene Ergebnis. |
| Altbestand und Abweisung | Eine ausstehende und eine versandte Zeile mit altem Body-Prüfwert werden quittiert und gezählt. Ihre Prüfwerte bleiben erhalten. Die neue Zeile erreicht den Rollenhandler. Ein vorübergehender Speicherfehler erreicht den Handler nicht und erzeugt keine endgültige Abweisung. |

Der gesicherte Erstprofil-Beleg des Plans prüft das leere Anfangsschema und die beiden
Ausgangszustände einer Altzeile. Der PostgreSQL-Fall verwendet für den produktiven
Eingang die deklarierte Rollenbindung mit echtem Writer, Trace und Datenbank-Commit.
Eine Brokerkomposition bindet die Zustandszelle `LifecycleWorkAdmission` an ihren
Lebenszyklus. Weiterer Initialisierungsablauf, Fristberechnung und Shutdown-Bericht
haben eigene Träger. Die Betriebsanleitung beschreibt die Verdrahtung und den
Umgang mit vorhandenen Altzeilen. [Betriebsanleitung](../user/betrieb-messaging.md).

Die Rollenhandler im Durchstich belegen Dispatch, Transaktionsgrenzen und den
Wiederholungsanschluss. Die fachliche Vormerkung und die fachliche
Neuberechnung hängen an `slice-278` und `slice-288`. `slice-153` bindet
`MSG-CT-15` an den Kern und `slice-289` trägt den Wirkbeginn und den Abbruch
bei Paketaktivierung. Die Freigabe eines Betreiberbestands braucht die im
Slice-Plan benannte eigenständige Prüfung am tatsächlichen Broker.

## Laufbelege

- Der fokussierte PostgreSQL-Lauf vom Quellstand `af7b3e669` bestand in drei Suiten mit 19
  Fällen. Die separate Testauswahl `085a5eb9` änderte ausschließlich den Gradle-Filter.
  Der reguläre gemeinsame Lauf belegt die zehn Broker-Fälle erneut.
- `make gates` liefert auf `b9bbdd61` Exit 0, 556 bestandene Vertragsfälle und null
  SOLID-Befunde. Das JUnit-Archiv enthält 13624 ausgeführte Fälle in
  240 Suiten ohne Fehlschläge, Fehler und Auslassungen. Startcommit
  und Gate-Bestätigung nennen denselben Prüfstand.
- `make durchstich` liefert auf `b9bbdd61` Exit 0. Die Rohberichte enthalten 257
  bestandene PostgreSQL-Fälle in 46 Suiten.
- `make durchstich-keycloak` liefert 13 bestandene Fälle auf `b9bbdd61`.
  Der Gesamtdurchstich `make durchstich-ganzer-weg` liefert beim selben Prüfstand
  1 bestandenen Fall. Beide Prozesse liefern Exit 0. Die Rohberichte der drei
  Durchstiche enthalten jeweils null Fehlschläge, Fehler und Auslassungen.
- Der OOM-Kill-Zähler blieb über alle vier Läufe und die getrennte Gegenprobe unverändert.

## Gezielte Gegenprobe

Die isolierte Prüfkopie verwendet `make -j1 durchstich` auf `8ef0d26d`. Sie enthält einen
Produkteingriff über dem gemeinsamen Prüfstand `b9bbdd61` und einen engeren Testfilter.
Der Eingriff lässt im synchronisierten Quittungsentscheid allein die Auswertung von
`CLOSED` aus. Die offene Zustellung wartet weiterhin im Test auf den PostgreSQL-Commit.

Die Rohsuite enthält drei Fälle. Der Lauf liefert Exit 2. Beim einzigen Assertion-Fehler
erwartet der Spätcommit-Fall `RETRY` und beobachtet `ACKNOWLEDGE`. Der Kontrollfall
für den Commit vor Fristende und der historische Body-Digest bleiben grün. Die Suite
enthält null weitere Fehler und Auslassungen. Damit ist der beobachtete Fehler an die
Quittungsentscheidung gebunden.

Der SHA-256 des Produktdiffs lautet
`7ffe95db708af23c545bd0df7a0c58f4b3e7a15234d31a8463eefeb96f45e84e`. Der SHA-256 des Auswahlpatches lautet
`c6c39ad3646806ae68a7a61072e7047afba2e59125f7c309c4c948eccc156c36`. Roh-XML, Prüfdiffs und die reproduzierbaren
Probe-Commits bleiben als getrennte Belege erhalten.

## Verdikt

Die technischen Lieferpunkte von `slice-277` sind bestätigt. Das Vollgate und alle
drei regulären Durchstiche bestehen auf dem gemeinsamen Stand. Die Gegenprobe
erfasst den erwarteten Fehler an der Abschaltgrenze. Die formale Closure verankert
Review, Verifikation, Risikoausgänge und den Lerneintrag. Der fachliche Dispatch
über bestehende Prozess- und Berechnungszustände folgt in den zugeordneten Slices.
