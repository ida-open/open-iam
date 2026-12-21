# Review-Report: slice-560 und slice-572 — Nachschau R2, 2026-12-20

**Review-Art:** Gezielte Nachschau zu F-1 bis F-5 des gemeinsamen Design- und Planreviews.
**Gegenstand:** Kombinierter Entwurf gegen `98d91439a`. Architekturpatch R2 `70c282c36fc3`, Planungspatch
`4ce1779d936a` (jeweils SHA-256-Präfix).
**Skill:** `.harness/skills/reviewer.md`, Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

**Eingangs-Kontext:** Erstreview vom 2026-12-20, gemeinsamer R2-Entwurf einschließlich Welle und Roadmap,
[ADR-0136](https://github.com/ida-open/open-iam/blob/fbc8c65a7df54252610fbdde0111015d7490dbba/docs/plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md)
R2 und Produktstand in `fbc8c65a7`, [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Die Zuordnung des Architect
wurde gegen die Texte und den Produktbestand gegengelesen.

## Findings aus der ersten Runde

| ID und Kategorie | Ausgang | Nachgeprüfter Beleg |
|---|---|---|
| F-1 HIGH | Geschlossen | SPEC-256 Nr. 1 „Herkunft der Tabellen beim Austragen“ verlangt den Nachweis der Artefaktherkunft für alle noch installierten Layouts einschließlich Ressourcen, Relationen, Historie und gemeinsam genutzter Tabellen. Für Upgrade und Restore braucht es ein unabhängiges Inventar des Ausgangsstands und den Abgleich mit dem physischen Schema. SPEC-428 Nr. 8 b) und SPEC-441 Nr. 2 i) binden die Leerheitsentscheidung an diesen Nachweis unter eigenem Ausschluss. Ein Lesefehler liefert erst nach Rollback IN_USE. Schema und Zuordnung werden gemeinsam freigegeben. Slice 572 prüft verbliebene historische Daten, fehlende Herkunft und positiv belegte Leere. |
| F-2 MEDIUM | Geschlossen | SPEC-428 Nr. 8 a) „Hat der Versuch noch nicht READY erreicht“ erhält den Wiederholungsvertrag aus Nr. 5. Nach Initialisierungsfehler darf dieselbe Komposition erneut binden und registrieren. Die frühere Bindung bleibt unwirksam. Für erkannten Verlust in READY sind Sperre weiterer Übernahmen, Abschaltfrist, Abschluss bereits geschützter Arbeit und erneuter Start mit einer neuen Komposition geregelt. Der Eigenaufrufer wartet bei der Abschaltung nicht auf den eigenen Abschluss. Das Testorakel in 572 §3 trennt beide Zustände. |
| F-3 MEDIUM | Geschlossen | SPEC-428 Nr. 3 a), b) und c) bestimmt die Menge nach Typregistrierung und prüft dann den bedingten Pflichtport. Leere Menge überspringt Portpflicht und Registrierung. [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1 und der Lebenszyklusfall verlangen den Start ohne zusätzliche Sitzung. Die übrige Initialisierung läuft weiter. |
| F-4 MEDIUM | Geschlossen | SPEC-441 Nr. 9 und SPEC-299 Nr. 6 nennen module-use-store. PERS-CT-30 prüft unabhängige Bindungen, doppelte Freigabe und den Schutz bis zum Ende der einzelnen Transaktion. Für Ausschluss und Leerheitsurteil im Mandantenraum gilt ScopeViolation vor dem Zugriff. Im Installationsraum verlangt die Leerheitsprüfung den Ausschluss derselben Transaktion. Der öffentliche Testkit-Aufbau stellt den gemeinsamen Bestand und getrennte Transaktionen bereit. Slice 572 ergänzt am PostgreSQL-Adapter den Verlust der physischen Bindung bei funktionsfähiger Arbeitsverbindung. |
| F-5 MEDIUM | Geschlossen | Plan 560 beschränkt Ziel, DoD und Closure auf Festlegung und Übergabe. Plan 572 übernimmt Implementierung, Dokumentation, Fälle und Leistungsbeleg. Seine Startbedingung verlangt 564 und 560 in done sowie die angenommene Entscheidung auf main. Wellenplan und Roadmap bezeichnen dieselbe Reihenfolge. |

## Formnachzug im Bauplan

| ID | Kategorie | Befund | Quelle | Pfad · Anker | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW · geschlossen | Im abschließend geprüften Planungspatch führt §2 die Betriebsanleitung im dritten Lieferpunkt. Die drei Lieferpunkte umfassen weiterhin alle verlangten Inhalte. | Slice-Vorlage, §2 „≤ 3 Liefer-Punkte“ | Slice 572 · „den erfolgreichen Leerfall. Die Betriebsanleitung erklärt Verbindungsbudget“ | ja, durch direkten Planabgleich geprüft | Lieferpunkt unter den Closure-Pflichten |


## Negativbefunde und Restgrenze

| Bereich | Ergebnis |
|---|---|
| [ADR-0136](https://github.com/ida-open/open-iam/blob/fbc8c65a7df54252610fbdde0111015d7490dbba/docs/plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md) und R2 von Slice 564 | Geprüft, ohne Widerspruch. Der bestehende Wiederanwendungskatalog weist Typ bzw. Art und physisches Layout aus. Die für die Austragung zusätzlich benötigte Herkunft ist in R2 ausdrücklich Aufgabe der Schemabereitstellung. |
| Produktbestand in fbc8c65a7 | Die Referenz bildet die Zuordnung aktuell aus Typprovidern und Snapshots in ReferenceModuleRegistry.kt. PostgresInstallationModules.kt ermittelt Tabellen aus recordModuleTables und SnapshotSchemaTables.derive. Der neue Altstandsnachweis und seine Bindung an den Schemawechsel sind ein Auftrag an 572. |
| Sitzungsbindung und Installationswechsel | Reihenfolge „Transaktionsschutz, dann Bestätigung auf der ursprünglichen Bindungssitzung“ und der Fortbestand des Transaktionsschutzes nach Sitzungsverlust geprüft, ohne weiteren Befund im Nachschauumfang. |

Ohne historisch belegbare Herkunft liefert das Werkzeug auch bei tatsächlich leeren Tabellen IN_USE. Das Modul bleibt
dann im Verzeichnis und bei der Mandantenlöschung erforderlich. Die technische Tragfähigkeit des Migrationsnachweises
je unterstütztem Ausgangsstand sowie Sitzungskosten und Schreibdurchsatz sind in 572 empirisch zu belegen. Dieser
Bericht erfasst eine statische Nachschau. Die Dokuprüfung läuft beim koordinierenden Agenten.

## Summary

Alle fünf Erstbefunde geschlossen. Der niedrig eingestufte Formbefund am Bauplan ist ebenfalls erledigt.
**Finding-Klasse dieses Laufs:** Lieferpunkt unter den Closure-Pflichten.

## Verdikt

**Merge-blockierend:** nein. **ADR, Spezifikation und Sicht in R2 sind zur gemeinsamen Freigabe durch den Operator
geeignet.** Diese Nachschau trifft keine Annahmeentscheidung. Der formelle Start von 560 und der Bau in 572 folgen
ihren eigenen Triggern.
