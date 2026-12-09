# Verifikation zu slice-278 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-278`, Quellstand `43fa6795606e74a28b837a8cfaa9bb9ac116f206`.
Gemeinsamer Prüfstand `6016f7c07f7bb5c5b3674846d2e12a55fae6a518` auf Hauptstand
`df8e846fd2fab974197fe34ef14f9b449df97206`.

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

- Definition of Done und Liefergrenzen in `slice-278`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
  [ADR-0021](../plan/adr/0021-workflow-engine.md) ·
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
- SPEC-124, SPEC-126, SPEC-288, SPEC-300, SPEC-454, SPEC-462, SPEC-486 und SPEC-491.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  `AGENTS.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.
- Die Code-Nachschauen `2026-12-09-slice-278-code-r3.md` und `2026-12-09-slice-278-code-r4.md` schließen die Befunde
  zu Frist, Cleanup und gemeinsamer Intervallbindung.
- Die gemeinsame Code-Nachschau `2026-12-09-slice-278-code-r5.md` prüft die Zusammenführung
  mit dem laufgeprüften Principal-Stand. Die Nachschau `2026-12-09-slice-278-code-r6.md`
  prüft das neutrale Prozess-Upgrade und seinen Katalogvergleich.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Gezieltes Fortschalten | Die PostgreSQL-Fälle halten eine zweite fällige Instanz unverändert. Sie prüfen den Timer, das Warteereignis und `DONE` für die abgebrochene Instanz. `ProcessKernelTest` verankert die exakte Clock-Dauer und die Grenze der Lease. Das Vor-/Nach-Frist-Orakel belegt Wiederaufnahme nach Restart mit dem gespeicherten Markierungszeitpunkt. |
| Prozesslesesicht | Der PostgreSQL-Fall verwendet Rollen mit und ohne Objektleserecht, prüft fremde und unbekannte Kennungen, kombiniert die laufende Phase mit Definitions- und Korrelationsfilter und setzt nach geordneter UUID-Seite fort. Cursorwechsel, Audit-Zähler und unveränderte Prozessschritte sind geprüft. |
| Lokaler Worker und Adapter | Der gemeinsame Kern führt lokale und gezielte Arbeit aus. Die Adapterfälle belegen commitgebundenes WAKE, einmalige Übernahme bei Konkurrenz, Wiederaufnahme nach Lease-Ablauf, neues Backoff nach einer alten Auswahl und die erhaltene CANCEL-Generation nach später WAKE-Quittung. |
| Vormerkung und Betriebsgrenzen | PostgreSQL belegt frühe Vormerkung, Verbrauch, passende wartende und unveränderte andere Instanz und Ablauf. Der reale Intake verarbeitet dieselbe gespeicherte Nachricht je Brokerrolle und die kompositionseigene Startprüfung weist eine fehlende Bindung ab. Das Aufbewahrungsorakel prüft die konfigurierte Frist an Intake und Bereinigung. |
| Prozessschema im Bestand | Der PostgreSQL-Migrationsfall übernimmt das historische neutrale Ausgangsschema vom Hauptstand. Nach dem separaten Typ-Vorschritt erzeugt und installiert d-migrate die Prozessdifferenz. Der Test belegt den unveränderten Inhalt einer alten Prozesszeile und SQL-NULL für die neuen Felder. Spalten, Constraints und Indizes der sieben betroffenen Tabellen stimmen mit dem Neuaufbau überein. |
| Fehlertrennung und Intervall | Der Port behandelt weitere Mandanten bei einem Speicherfehler. Zwei Worker-Unit-Fälle decken die getrennte reguläre Arbeit bei Cleanup-Fehler ab. Der gemeinsame Stand reicht dasselbe konfigurierte Bereinigungsintervall an beide Worker durch. |

`slice-289` trägt den produktiven Aktivierungsabbruch, `slice-296` die deklarierten Prozessereignisse und
`slice-297` die Prozess-Activities. `slice-277` trägt den Broker-Rollen-Dispatch. Die vier benannten Szenarien
des Prozess- und Messaging-Ports sind `slice-153` zugeordnet.

Der Typ-Vorschritt gilt für Bestände vor den nativen Speichertypen. Die aus neutralen Schemas erzeugte
Prozessdifferenz beginnt am Stand mit nativen Typen vor den Warte- und Dispatch-Feldern und wird
transaktional installiert. Die historische Ressource entspricht bytegenau der Prozessressource von `df8e846fd`.

## Laufbelege

- `make gates` liefert auf `6016f7c0` Exit 0. Das JUnit-Archiv enthält 13451 Fälle
  in 212 Suiten. Der Vertragsbericht zählt 556 bestandene Fälle und der
  SOLID-Bericht null Befunde.
- Auf demselben Prüfstand liefern `make durchstich` 304, `make durchstich-keycloak` 13
  und `make durchstich-ganzer-weg` 1 bestandene Fälle mit je Exit 0. Die Rohberichte
  aller vier Läufe enthalten null Fehlschläge, Fehler und Auslassungen.
- Der OOM-Kill-Zähler blieb über die vier Läufe und die gemeinsame isolierte Gegenprobe unverändert.

Der gemeinsame Prüfstand beider Slices verwendet die Principal- und Ruhenssicht des Hauptstands
und die korrigierte Referenzkomposition mit einem Import für die Broker-Bindung.
Die fokussierte PostgreSQL-Nachweisreihe umfasst 30 Fälle in vier Suiten. Das Vollgate belegt die getrennte lokale
und adaptergebundene Prozessarbeit bei Bereinigungsfehler auf JDK 21 und JDK 25.

## Gezielte Gegenprobe

Die Gegenprobe verlängert das beim Prozesseingang gespeicherte Ablaufdatum um eine Sekunde. Das unveränderte Orakel
erwartet beim vorgesehenen Ablauf einen bereinigten Datensatz und beobachtet null.

Der Test „Eingang und Prozessbereinigung halten dieselbe Aufbewahrungsfrist“ scheitert im getrennten Prüfstand
`072cfe0a7e42c9c88168f4f80fa4a1f0f58913be`.
Die Gegenprobe lief auf dem integrierten Stand `d75ef1a6`. Der Diff zu `6016f7c0` ändert
ausschließlich Planung, Bedien- und Sensorbeschreibung, Migrationstest und dessen historische
Testressource. Laufzeitcode, Modulressourcen und die beiden geprüften Suiten sind bytegleich.
Die Suite enthält 3 Fälle und genau diesen vorgesehenen Fehler. Die
gemeinsame `make -j1 durchstich`-Gegenprobe liefert Exit 2 mit zwei
gezielt ausgelösten Fehlern in zwei getrennten Suiten. Die übrigen 5
Fälle bestehen. Die gefilterte Testauswahl, die Produktdifferenz, die Prüf-Commits, Roh-XML
und Logs bleiben als getrennte Belege erhalten.

Der SHA-256 der gemeinsamen Produktdifferenz lautet `24a5f5a1a8fa8b1d6a6d6a8c6a10abef21021133fd56c9dbc51c75f12e25c52a`.
Der SHA-256 der Testauswahl lautet `2a13c5f1d6e268e091f313473f4100a98ac639bdab1c7d88320e5fef900fb742`.

## Verdikt

Die technischen Lieferpunkte für Fortschalten, Lesesicht, Worker und Vormerkung sind bestätigt.
Die formale Closure verankert Review, Verifikation, Risikoausgänge und den Lerneintrag.
Die Wellen-Closure prüft Anker, Folge-Slices und Beobachtungs-Register.
