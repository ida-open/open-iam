# Review-Report: slice-172, Code — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-172`, Stand `1b2e451e42610794e4ce33ac4fafc0bf682ac1ce`, Basis `4306e13b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-172` §3, Bereitschaftsprüfung zur Vorbereitung und [AGENTS.md](../../AGENTS.md).
- [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und 3–7.
- [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6.
- [ARC-103](../../spec/architecture.md#arc-103) und [ARC-055](../../spec/architecture.md#arc-055).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Beobachtungen zu Audit-Restore, Löschprotokoll, Aussteller-Commit und Audit entstehen als direkte Meldungen des Lifecycle-Doubles. Dahinter steht jeweils kein Aufruf an einen gebundenen Testport oder ein eigener beobachtbarer Zustand. Auch die Meldung über die abschließende Audit-Prüfung entsteht, bevor `MemoryLifecycle.finish` den Prüfbericht erzeugt. Dadurch kann die tatsächliche Lifecycle-Operation fehlen, während ihr Beleg im Fall stehen bleibt. Emittieren oder lesen soll die Fixture diese Belege an einfachen Testdoppeln der aufgerufenen Schnittstellen. Die Mutationen sollen die Aufrufe, Ergebnisse oder deren Reihenfolge ändern. | [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und 3 b)–g), [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6 a)–b), §3, AGENTS.md §3.7 | [MemoryLifecycleParticipation.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryLifecycleParticipation.kt#L94), [LifecycleParticipantScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/LifecycleParticipantScenarios.kt#L138) | Audit-Restore oder tenantbezogene Löschwiedergabe auslassen und die zugehörige Meldung stehen lassen. Die aktuellen Prüfungen von `FLC-SC-15` und `-16` sehen dieselbe Folge. Der aktuelle Ausstellerfall kann eine Meldung ohne Commit und ohne Audit-Anhang auswerten. | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Nach Freigabe des ausstehenden Startsignals prüft `FLC-SC-20` allein die Aufnahmeprobe. Ein verspäteter tatsächlicher `startWorkers`-Aufruf bleibt bei unabhängig geschlossenem Aufnahmetor grün. Der vorhandene Defekt setzt ausschließlich `lateRelease`. Den beobachteten Startaufruf nach dem Übergang prüfen und als separaten Defekt direkt auslösen. | [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und 7, §3 | [LifecycleParticipantScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/LifecycleParticipantScenarios.kt#L251), [MemoryLifecycleParticipation.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryLifecycleParticipation.kt#L190) | Ausschließlich `startWorkers` nach `SHUTTING_DOWN` ausführen und die bestehende Aufnahmeentscheidung beibehalten. Die erwarteten Werte für `tryTakeWork`, STOP, CLOSED und `unfinished` bleiben erreichbar. | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Das Ausstellerorakel prüft Häufigkeit und Wert der Momentaufnahme. Es belegt keine Erfassung in a) vor Typregistrierung und Verbindungsprüfung. Ein einmaliges Lesen in e) liefert auch die erste Antwort und fällt heute nicht durch. Zudem prüft das Double die Werte in a) nicht. Bei fehlender Begründung kann es erst in e) über `requireNotNull` statt mit dem vorgesehenen Initialisierungsfehler scheitern. Die Momentaufnahme gegen eine spätere beobachtbare Grenze verankern und den Prüfpfad der übernommenen Werte phasengerecht abbilden. | [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und 3 a), [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6 a) und d), §3 | [LifecycleParticipantScenarios.kt](../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/LifecycleParticipantScenarios.kt#L184), [MemoryLifecycleParticipation.kt](../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryLifecycleParticipation.kt#L110) | Das einzige Lesen hinter die Verbindungsprüfung verschieben, den gelesenen Wert unverändert in e) verwenden und den Bericht aus ihm bilden. Die aktuellen Aussagen erkennen den Unterschied nicht. | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Typen und Komposition | `InitializationParticipant` ist ein eigener Vertrag mit zehn neutral vorbelegten Methoden. `IssuerKeyPolicy` nutzt den vorhandenen Typ `PermittedTenants`. `FrameworkLifecycle` und bestehende Lifecycle-Fixture-Aufrufer behalten ihre Signaturen. Der Diff bindet weder produktive Adapter noch die Engine an die neue SPI. |
| Bestehender und offizieller Aufruf | `LifecycleScenarios.run` führt die Basisszenarien in der bisherigen Form. `EntryMemoryContracts` benutzt den separaten typisierten Pflichtpfad `runWithParticipants` und erwartet den vollständigen Bereich 01–22. Die Registrierungen vergleichen bei einer Gegenprobe die exakte Menge roter Fälle. |
| Weitere Kernbeobachtungen | Fehlender benannter Port und READY-Wiederholung sind sichtbar. Der Disabled-Fall prüft ausbleibende Vermerkrückrufe. Ausstellerfall und Auditfehler prüfen selektive Quittierung beziehungsweise ausbleibende Quittierung nach Fehler. Der gestartete Worker wird in einem eigenen Abschaltfall vor dem Stoppsignal mit bereits übernommener Arbeit geprüft. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall.

## Verdikt

**Merge-blockierend:** ja. Drei Orakel können einen Bruch der zugesagten Lifecycle-Abfolge grün lassen.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
