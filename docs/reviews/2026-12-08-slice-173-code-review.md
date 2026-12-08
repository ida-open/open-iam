# Review-Report: slice-173 — 2026-12-08

**Review-Art:** Code.
**Gegenstand:** `slice-173`, Diff `6f972287..ffbfe1f8`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v7.0.0` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-173` §§1, 3 und 4, Spezifikationsentscheidungen `0b7e7a52` und `a9892178`, deren Nachschau
  sowie die früheren Einstiegs-Reviews zu `slice-140`, `slice-172` und `slice-187`.
- `SPEC-357`, `SPEC-403`, `SPEC-411`, `SPEC-428`, `SPEC-453`, `SPEC-456`, `SPEC-486`,
  `SPEC-492`, `SPEC-236` und die Grenzen `ARC-008`, `ARC-061`, `ARC-101`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und `AGENTS.md` §§3–6.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `OBP-SC-11` weist einen Adapter ab, der denselben Bindungsstand in abweichender Reihenfolge liefert. Der Zustand ist über `bindingId` bestimmt, und die Reihenfolge der übergebenen Liste ist unerheblich. | `SPEC-357` Nr. 3 · [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `OperatorBindingScenarios.kt` · „fixture.adopted(A) == stand“ | ja, `make contract-test` gegen ein Double mit anderer Ausgabereihenfolge | Pflichtfall widerspricht der Zusage |
| F-2 | MEDIUM | `FLC-SC-08` erwartet die Verbraucherangabe auch ohne belegte Broker-Bindung. Das Double gibt sie ohne gebundenen Adapter zurück. Bei fehlender Bindung ist die Erklärung wirkungslos und der Bericht bleibt ohne `brokerConsumers` (E2E-049). | `SPEC-492` Nr. 8 a) · `SPEC-085` E2E-049 | `LifecycleScenarios.kt` · „report.brokerConsumers == listOf("c1", "c2")“ und `MemoryLifecycle.kt` · „brokerConsumers = consumers“ | ja, `make contract-test` mit ungebundenem Broker und einer Verbraucherangabe | Pflichtfall widerspricht der Zusage |
| F-3 | MEDIUM | `FLC-SC-04` erwartet den Archiv-Code, ohne die Broker-Bindung für diese Einzelkontrolle festzulegen. Ist der Broker mit angemeldeten Verbrauchern eingerichtet, fehlen zugleich deren Erklärung und die Ablage-Begründung. Die Spezifikation gibt zwischen den beiden Konfigurationsfehlern keine Reihenfolge vor. | `SPEC-428` Nr. 3 a), `SPEC-411` Nr. 10 a), `SPEC-492` Nr. 8 a) | `LifecycleScenarios.kt` · „configuration.configureArchive(enabled = false, justification = null)“ | ja, `make contract-test` gegen Aufbau mit vorgebundenem Broker und registriertem Verbraucher | Testaufbau mit konkurrierenden Fehlern |
| F-4 | INFO | Die injizierte `MESSAGING_CONFIGURATION_INVALID` verbindet einen Broker-Zielparameter mit einer Mandantenkennung. Die Mandantenkennung wird am produktiven Fehler der Ziellistenprüfung benötigt. Der generische Feldtest belegt die Weitergabe, keine Ziellistenprüfung. | `SPEC-428` Nr. 3 c), `SPEC-453` Nr. 2 | `LifecycleScenarios.kt` · „parameter = "retention", target = "orders"“ | ja, Ziellistenprüfung gegen eine wirksame Abbildung im Startaufbau | Prüfumfang kleiner als die Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` · Lifecycle und Fehlercodes | Die neuen Codes bilden die in der Spezifikation getrennten Kategorien ab. Bestehende Signaturen und Reihenfolge der Enumwerte bleiben erhalten. Die Zustandshülle ist von `InitializationFailed` getrennt. |
| `blf/testing/blf-testing` · Restore und Lifecycle-Zustand | Die Werttests decken die Grenzen 0/1/64/65 und repräsentative ausgeschlossene Zeichen ab. Der Vertragsfall sieht eigene Kettensequenzen. In READY, CLOSED und am Haltepunkt für INITIALIZING sieht er den angegebenen Code in der gewöhnlichen Ausnahme. |
| `blf/testing/blf-testing` · BackgroundWork | `BGW-SC-04` sieht ruhende Läufe vor und nach einem eigens vorbereiteten Schlüsselabgleich. Er fordert den abgearbeiteten Abgleich und unveränderte Läufe in beiden Mandantenzuständen. Ohne zusätzliche Fixture trägt der Bericht einen bedingten Teil-Vermerk. |
| `blf/testing/blf-testing` · Laufzeit und unbestimmte Werte | Code und Attributpfad werden als Paar geprüft. Die neuen Digest-Orakel sehen 64 kleingeschriebene Hexadezimalzeichen mit und ohne Vorschauwert. Die kanonische Eingabe bleibt als Prüfgrenze ausgewiesen. |
| `docs/user` und `harness` | Anwenderdokumentation nennt den unveränderten Vorschau-Digest und die optionalen Fixture-Fähigkeiten. Der Sensor verweist auf die Fallgrenzen und die getrennte Vorbereitung von Läufen und Schlüsselabgleich. |

Die Roadmap führt `FrameworkLifecycle` im Kern und die produktive Ziellistenprüfung in
`wave-005-iam`. Die Verbindung der nachgelagerten Initialisierungsschritte mit echten Adaptern
und die exakte Digest-Kanonisierung bleiben außerhalb der gesehenen Fixture. Für die spätere
Prüfung der Digest-Bytes braucht die Closure einen konkreten Trigger bei der produktiven
Implementierung von `UndeterminedValuePort`.

`git diff --check 6f972287 ffbfe1f8` endete ohne Befund. Dieses Code-Review hat keine Build- oder Testläufe ausgeführt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Pflichtfall widerspricht der Zusage · Testaufbau mit konkurrierenden Fehlern ·
Prüfumfang kleiner als die Zusage.

## Verdikt

**Merge-blockierend:** ja, F-1 bis F-3.

**Übergabe:** F-1 bis F-3 gehen zum Implementer. F-4 bezeichnet die Grenze des allgemeinen Diagnosenachweises
für die produktive Ziellistenprüfung. Ein Rücklauf prüft den korrigierten Diff. Die JVM-Matrix und
das Urteil zum Slice-Abschluss liegen beim separaten Verifier.
