# Verifikation zu slice-288 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-288`, Quellstand `331dfb995047abb8325191f4c491d8fc065ed35c`.
Gemeinsamer Prüfstand `6cd4b58c909a85c0d94716d2aee05f484da068a5` auf Hauptstand `062e18f1f`.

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

- Definition of Done, Liefergrenzen und Risikostellen in `slice-288`.
- [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) a) Nr. 1–3,
  SPEC-026, SPEC-123, SPEC-386 Nr. 8 b) und e), E2E-002 und REG-E2E-016.
- Unabhängige Code-Nachschau auf `331dfb99`. Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Betroffene bei Anlage und Löschung | Der öffentliche Relationsbefehl verwendet lokal das Vorherbild einer Sammeländerung mit zwei gelöschten Kanten. Der Calculation-Eingang verwendet die Endpunkte aus dem bestätigten Ereignis und bestimmt die erreichbaren Wurzeln im aktuellen Graphen. Unabhängige Datenbanken prüfen beide Broker-Zustellreihenfolgen. |
| Je Wurzel, Stand und Ursache eine Aufgabe | Das PostgreSQL-Orakel prüft exakte Ursachentupel für zwei Endobjekte gleicher Version, die Bindung der Urheber und Auftragsbezüge an offene Eingaben sowie zwei gleichzeitige Zustellungen. Nach Abschluss und späterer Kantenanlage hält ein Replay die vorhandenen Auftragskennungen fest. Die verspätete Blatt-Anlage prüft separat die Ursache der Anlage und die Ursache der Kante. |
| E2E-002 und Decision Trace | Beide Betriebswege prüfen Aufgaben, berechnete Werte, Vollständigkeit der offenen Eingaben und das mit dem Rückschreiben abgelegte Audit einschließlich Regelstand und rechnenden Regeln. Der Fall für eine gemeinsame Pfadlöschung belegt die gleichen Endwerte bei den im Vertrag zulässigen unterschiedlichen Auftragsmengen. REG-E2E-016 prüft eine betroffene Wurzel hinter einem Mehrfachpräfix. |

Das Nachholen aus fehlender oder abgelaufener Outbox-Zeile ist an `slice-284` gebunden. Der vollständige
Nachweis des Rollenwegs und der Rechtewirkung folgt in `slice-073` und in der Wellen-Closure. Der
Durchstich bindet die produktive Calculation-Rolle über kontrollierte Zustellung. Ein Brokerprodukt
und die Versandsteuerung haben eigene Träger.

Die Wiederholung vergleicht bestätigte kanonische Kennungen und bereits gebundene Auftragsbezüge.
Die Typen des Objektpfads verwenden ihre vorhandene Wertgleichheit. `ObjectCommandContentTest` vergleicht eine
Dezimalliste mit zwei zulässigen Skalierungen und prüft denselben Replay-Digest. Der bestehende
`BrokerIntakePostgresTest` weist eine nicht kanonische Transportkennung vor der Fachwirkung ab.

## Laufbelege

- `make gates` liefert Exit 0, 556 bestandene Vertragsfälle und null SOLID-Befunde. Das JUnit-Archiv
  enthält 8910 ausgeführte Fälle in 94 Suiten.
- `make durchstich` liefert Exit 0 und 281 bestandene Fälle in 52 Suiten. Der Rohbericht enthält die
  vier Calculation-Fälle. `make durchstich-keycloak` liefert Exit 0 und 13 bestandene Fälle.
  `make durchstich-ganzer-weg` liefert Exit 0 und einen bestandenen Fall.
- Die Rohberichte enthalten null Fehlschläge, Fehler und Auslassungen. Der OOM-Kill-Zähler
  steht vor und nach jedem Lauf auf 268.
- Der fokussierte PostgreSQL-Lauf auf `331dfb99` belegt zusätzlich 16 bestandene Fälle in vier Suiten.
  Der letzte Merge in `6cd4b58c` übernimmt ausschließlich Planungsdokumente.

Der gemeinsame Prüfstand bindet den schreibenden Unit-of-Work-Pfad mit Versionsherkunft und
Rückschreib-Audit. Die gesonderte Policy-Lesesicht und die Mandantengrenze bleiben gebunden.
Die Laufbelege für die unveränderte Produktfassung sind dem gemeinsamen Commit zugeordnet.

## Gezielte Gegenprobe

Im separaten Prüfklon begrenzt `0a3fb2e4` die Auswahl auf `CalculationMessagingDurchstichTest`.
Der darauf basierende Prüfabschnitt `a8423969` stellt die frühere Auswahl bei Blatt-Anlage wieder her
und verlegt die örtliche Rückwärtssuche hinter die Löschung. `make -j1 durchstich` liefert gezielt Exit 2.
Vier PostgreSQL-Fälle werden ausgeführt. Genau zwei scheitern an den vorgesehenen Assertions:

- Beim Anlageereignis erwartet die Probe die offenen Eingaben `null` und `name`. Der Ist-Bestand ist leer
  (`createAndConnectLeaf`).
- Das örtliche Vorherbild erwartet für beide Wurzeln die Ursachentupel der Präfix- und Endkante.
  Es fehlen die zwei Tupel der Endkante (`deleteTwoSteps`).

Die skalare Parität und die verspätete Zustellung nach Quellenlöschung sind grüne Kontrollfälle.
Der Rohbericht enthält keine weiteren Fehler oder Auslassungen und der OOM-Kill-Zähler bleibt unverändert.

Der SHA-256 des Produktdiffs lautet
`9adb93a9559bc8f02da7a305a8ef1e9847a859b9b4bee6fc127941a014e14624`.
Der SHA-256 des Auswahlpatches lautet
`b30caa94cc2a0dbd3f1d888d6bb0810512ddd838cd4e10944389f673afc7cab7`.
Git-Bundle, Prüfdiffs, Roh-XML und Pfad des Prüflaufs sind getrennt archiviert.

## Verdikt

Die drei fachlichen Lieferpunkte sind bestätigt. Beide gezielten Gegenproben reagieren an den
vorgesehenen fachlichen Assertions. Die Code-Nachschau führt den Nachzug der zwei Sensorindexzeilen
als offenen LOW-Befund auf. Die formale Closure hält dessen Nachzug, Risiken und Lerneintrag fest.
