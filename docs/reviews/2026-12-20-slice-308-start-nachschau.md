# Nachschau des Startplans für Slice 308

20.12.2026 · unabhängiges Planreview nach Reviewer-Skill v12. Geprüft wurden der vollständige R2-Patch
`/tmp/w004-308-start-r2.patch`, die Zuordnung `/tmp/308-start-planreview-r2-antwort.md` und die drei Befunde aus
`/tmp/308-start-planreview.md`. Basis ist `98d91439a`, mit den Eingangsständen 377 `42831ba0c`, 545 `f15d1ea48` und 564
`e6daa3035`. Der Patch besteht auf der Basis `git apply --check --whitespace=error-all`.

| Befund | Ausgang | Nachgeprüfte Bedingung im R2-Patch |
|---|---|---|
| F1 · Abnahmegegenstand außerhalb der Schreibpfade | geschlossen | 308 §5 und Welle §5 schreiben die Integration von 377 und 545 vor 308 vor. V-2 und F-1 müssen in der jeweiligen Closure vollständig belegt sein. Für den integrierten Stand prüft die Verifikation ausdrücklich die gebundene Relationsauswertung und den Schreibpfad. Erfordert die Änderung einen neuen Beleg, wartet der Merge von 308 auf dessen Bestätigung. |
| F2 · Integrationsrisiko am gelesenen Produktpfad | geschlossen | Der Implementer von 308 führt den Handlerfall auf dem gemeinsamen Lieferstand mit den dann geltenden Port- und Beleganforderungen aus. Der Fall reicht die drei ausgewerteten Paketliterale zum gebundenen Handler, verlangt APPLIED und liest alle drei Attribute erneut am Objekt. Pfad, Einheit, Stand und Ergebnis werden festgehalten. Für die schemafremde Enum-Konstante bleibt die Prüfung auf PROCESS_DEFINITION_INVALID bei der Paketübergabe in §2 und §5 verankert. |
| F3 · Bereits parallel geänderte gemeinsame Sensorzeile | geschlossen | §4 verlangt den beim Anspruch belegten Schreibpfadabgleich einschließlich ausstehender Änderungen und Verantwortlicher sowie die Meldung neuer Abnahmeforderungen vor dem Schreiben. Kollisionen führen zum Anhalten und zur Rückführung. §5 verlangt nach beiden Integrationen eine Inhaltsprüfung der gemeinsamen Zeilen und Sensorbeschreibungen. Erst dann erstellt und committet 308 seine Fälle gemeinsam mit den Sensoränderungen. |

**WIP und Entscheidungsreife.** Der Vorschlag eignet sich zur Entscheidung über den begrenzten Parallelstart. Nach der
Closure und Integration von 564 darf ein freier Implementer-Lauf gemäß AGENTS.md §6 den Anspruch auf dem Hauptzweig
erheben, sobald der Abgleich nach 308 §4 vorliegt. Jeder Lauf hat einen eigenen Zweig und Arbeitsbaum und bearbeitet
genau einen Slice. Die frühe Phase von 308 umfasst ausschließlich disjunkten Produktionscode und die Vorbereitung der
Nachweise. Gemeinsame Test- und Sensorarbeit sowie die Integration sind ausdrücklich den späteren Schritten zugeordnet.
Die offene Abnahme von 377 und 545 bleibt bei deren Verantwortlichen.

**Prüfgrenze.** Der Befundschluss betrifft die Planbedingungen. Am untersuchten Hauptzweigstand liegt 564 in
`in-progress/`. Ob 564 inzwischen geschlossen ist, welche Pfade beim tatsächlichen Anspruch reserviert sind und ob die
Integrationsnachweise bestehen, ist bei den jeweiligen Übergängen zu prüfen. Dieses Review war statisch und hat weder
einen Implementierungslauf gestartet noch Projektdateien geändert.
