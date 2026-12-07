# Review-Report: slice-172, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-3 und Integration.

**Gegenstand:** `slice-172`, Stand `1b6cd55a4cd77fa608a22423307ca1fd6c3b21ea`, Basis `1b2e451e`.
Teilnehmerkorrektur `a2e73752`, Zuordnung des OIDC-Fehlers `ae83431c`.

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

- `slice-172` §3, F-1 bis F-3 der Erstprüfung und [AGENTS.md](../../AGENTS.md).
- [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und 3–7.
- [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 1 b) und 6.

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. Restore, Löschprotokoll, Ausstellerabweichung und Audit-Anhänge haben lesbare Zustände im jeweiligen Testanschluss. Die Meldungen folgen diesen Wirkungen. Die Fälle vergleichen auch die getrennte Bestandssicht. Die Meldung zur Audit-Prüfung folgt der Ausführung und der Bildung des Prüfberichts. Die Mutationen lassen die jeweiligen Operationen aus und prüfen die genaue Menge fehlschlagender Fälle. |
| F-2 | Erledigt. `FLC-SC-20` prüft das Ausbleiben des Startaufrufs erneut, nachdem der wartende Initialisierungsthread weiterlief. Die Gegenproben lösen einen verspäteten Aufruf und eine unzulässig geöffnete Aufnahme getrennt aus. `FLC-SC-22` prüft den Aufnahmestopp beim bereits gestarteten Worker. |
| F-3 | Erledigt. `FLC-SC-18` hält den einmaligen Ausstellerabruf vor Typregistrierung und Persistenzprüfung fest. `FLC-SC-23` trennt einen unzulässigen Wert von einer fehlenden Begründung, prüft `OIDC_CONFIGURATION_INVALID`, den zugehörigen Parameternamen und den Abbruch vor späteren Phasen. Der korrigierte Aufbau wird anschließend erfolgreich ausgeführt. Die Gegenproben verschieben das Lesen und umgehen die Validierung getrennt. |
| Altbestand und Integration | Die Basisfälle behalten Aufrufform und Kennungen. Das offizielle Gate erwartet 01–23. Berührte Einträge der Mutationsmatrix beziehen die zusätzlichen beobachtbaren Fälle ein. Die Sensorzeile hält Lifecycle, Audit, `commandId` sowie Archiv und Rückführung fest. Der Merge übernimmt die Änderungen aus `slice-176` und belässt die erweiterte Teilnehmerregistrierung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind erledigt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
Die Gates des integrierten Stands laufen gesondert.
