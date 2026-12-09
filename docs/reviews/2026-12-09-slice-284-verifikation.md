# Verifikation zu slice-284 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-284`, Quellstand `ef5bdcb17d1d2caaa489add584f5948f0788d4d1`.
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

- Definition of Done und Liefergrenzen in `slice-284`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
  · [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
  [ADR-0006](../plan/adr/0006-transaktionale-outbox.md) ·
  [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) ·
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)
- SPEC-386, SPEC-402, SPEC-419, SPEC-420 und SPEC-486.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  `AGENTS.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.
- Die Code-Nachschau `2026-12-09-slice-284-code-r2.md` schließt die Befunde zur gemeinsam genutzten Sperrfolge und
  zur einmaligen Verarbeitung ohne Quellenzeile.
- Die gemeinsame Code-Nachschau `2026-12-09-slice-278-code-r5.md` prüft die Zusammenführung
  mit dem laufgeprüften Principal-Stand. Die Nachschau `2026-12-09-slice-278-code-r6.md`
  prüft das neutrale Prozess-Upgrade und seinen Katalogvergleich.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Auswahl und Fälligkeit | PostgreSQL verarbeitet entfernte und abgelaufene Outbox-Zeilen an der beobachteten Frist. Eine ungesendete Zeile bleibt ungebunden. Ein gesperrter Mandant ruht, ein fälliger Seitenrest wird angezeigt. |
| Atomare Bindung | Der PostgreSQL-Fall liest die Jobs samt Urhebern je Änderung und prüft die Bindung der vorhandenen Eingaben. Im Quellabgleich vereinigt `RecalculationScheduler.materialize` Herkunft und Akteure aus allen Eingaben. Jobanlage und Eingabebindung laufen im selben Transaktionsblock. Wiederholung und verspätete Zustellung lassen die Jobmenge unverändert. Der verifizierte Eingang meldet den fehlenden Ursachennachweis. PostgreSQL belegt die neu berechneten Objektwerte. |
| Konkurrenz und Reihenfolge | Der Fall mit fehlender Quellzeile beobachtet beide Wartekanten und zählt einen Anlass genau einmal. Der Typfolge-Fall hält die Zeile des zuerst sortierten Typs und weist vor Freigabe den exklusiven Zugriff auf die Zeile des späteren Typs nach. |

Der verteilte Nachweis E2E-042 mit aktivem Berechtigungsmodell und Prozessstart-Orakel ist unter
Slice 073 und in der Wellen-Closure verankert. Der Prüfstand bestätigt die Lieferpunkte des Nachhol-Slice
auf PostgreSQL.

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
Der fokussierte PostgreSQL-Nachweis auf dem Quellstand belegt vier bestandene Fälle in einer Suite.

## Gezielte Gegenprobe

Die Gegenprobe sortiert die Quellsperren allein nach UUID. Der Test hält die Quelle des zuerst sortierenden Typs.
Der Worker belegt nun zusätzlich die Zeile des späteren Typs mit kleinerer UUID, und die PostgreSQL-Probe kann diese
Zeile nicht mehr unmittelbar exklusiv lesen.

Der Test „PostgreSQL sperrt Quellen nach Typ auch bei umgekehrter Kennungsreihenfolge“ scheitert im getrennten
Prüfstand `072cfe0a7e42c9c88168f4f80fa4a1f0f58913be`.
Die Gegenprobe lief auf dem integrierten Stand `d75ef1a6`. Der Diff zu `6016f7c0` ändert
ausschließlich Planung, Bedien- und Sensorbeschreibung, Migrationstest und dessen historische
Testressource. Laufzeitcode, Modulressourcen und die beiden geprüften Suiten sind bytegleich.
Die Suite enthält 4 Fälle und genau diesen vorgesehenen Fehler. Die
gemeinsame `make -j1 durchstich`-Gegenprobe liefert Exit 2 mit zwei
gezielt ausgelösten Fehlern in zwei getrennten Suiten. Die übrigen 5
Fälle bestehen. Die gefilterte Testauswahl, die Produktdifferenz, die Prüf-Commits, Roh-XML
und Logs bleiben als getrennte Belege erhalten.

Der SHA-256 der gemeinsamen Produktdifferenz lautet `24a5f5a1a8fa8b1d6a6d6a8c6a10abef21021133fd56c9dbc51c75f12e25c52a`.
Der SHA-256 der Testauswahl lautet `2a13c5f1d6e268e091f313473f4100a98ac639bdab1c7d88320e5fef900fb742`.

## Verdikt

Auswahl, Jobbindung, Wiederholung und verspätete Zustellung sind am vorgesehenen PostgreSQL-Umfang bestätigt.
Die formale Closure verankert Review, Verifikation, Risikoausgänge und den Lerneintrag.
Die Wellen-Closure prüft Anker, Folge-Slices und Beobachtungs-Register.
