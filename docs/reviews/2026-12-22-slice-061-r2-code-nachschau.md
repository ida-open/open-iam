# Review-Report: slice-061 R2-Produktbau — gezielte Nachschau

**Review-Art:** Code, gezielte Nachschau H-1/M-1/M-2.

**Gegenstand:** `f4a32ce9a..95d8b47f5`, fester Commit `95d8b47f5`.
Die übernommenen Plan- und Belegänderungen sind gesondert behandelt.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- [R2-Code-Review](2026-12-22-slice-061-r2-code-review.md), H-1/M-1/M-2.
- [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-004 j), SPEC-253 Nr. 10 c),
  SPEC-386 Nr. 9 a), SPEC-402 Nr. 7 c), SPEC-441 Nr. 4 g), slice-061 §2/3 und AGENTS.md.
- Unveränderlicher Gegenstand; tatsächliche Laufbelege R8 sowie frühere R7-Integrationsbelege.
  Die Nachschau war lesend. Keine eigene Codeänderung oder Testausführung.

## Findings der Nachschau

| R2-Befund | Ausgang | Nachgeprüfter Beleg im Korrekturstand |
|---|---|---|
| H-1 | geschlossen | `Accounts.write` Z. 93–109 bildet den tatsächlichen Umfang aus den gelieferten Positionen und der Schnittmenge der zu entfernenden verwalteten Felder mit dem vorhandenen Objektbestand. Unter dem Legacy-Layout ohne optionale `activation_pending` existiert somit keine falsche benannte Position. Die vorhandene optionale `stable_id`-Entfernung bleibt gebunden und der Adapter prüft weiterhin registrierte Positionen. Der bereits ausgeführte normale Memory-VERIFIED-Fall prüft die tatsächliche optionale Entfernung mit erhaltenem Nachbar. Neuer `KeycloakDurchstichTest` mit der tatsächlich gebundenen Legacy-Komposition prüft den verifizierten Nachführungsauftrag, Version, Werte und Historie, die Standmengen der fachlichen Kontoattribute sowie den unveränderten Objektanker. R8 hat die Durchstichquellen tatsächlich kompiliert. Der reale Keycloak-E2E bleibt zur Closure geschuldet. |
| M-1 | geschlossen | `StandCauseStoreContract.creation` und `rejectedObjectUpdates` ergänzen den gemeinsamen neutralen öffentlichen Speichervertrag um die vorgeschriebenen Gültigkeits-/Programmfehler- und No-Write-Orakel. Sie beobachten Objekt, Versionshistorie und betroffene Standträger in regulären gebundenen Transaktionen. Der reguläre positive Update-, Versionskonflikt- und Rücklauffall bleibt erhalten. Beide Adapterproben prüfen den vor dem Speicherzugriff geschlossenen Eingangsvertrag. Beide tatsächlichen Vertragsbindings (`MemoryContracts`, `PersistenzVertragsfaelleTest`) rufen denselben PERS-CT29-Vertragsbestand auf. R8 hat die Unit- und Memory-Vertragsfälle auf beiden JDKs ausgeführt. Der PG-Vollnachweis auf dem korrigierten Stand bleibt erforderlich. |
| M-2 | geschlossen | `RecalculationRunnerClaimTest.keepsAnUnchangedMarkerWhileAnotherResultIsWritten` läuft über den gebundenen normalen Worker. Er beobachtet einen fortbestehenden Vermerk und dessen unveränderte gespeicherte Menge, einen weiteren regulär geschriebenen Wert samt dazugehöriger Standmenge, neue Objektversion, `COMPLETED` und `REJECTED` mit normiertem Fehlercode. Der bisherige Policy-Wiederholungs-/Vermerkende-Fall bleibt erhalten. R8 hat die betreffende Testeinheit auf beiden JDKs tatsächlich ausgeführt. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Per-Ergebnis-Fehlerbindung | In `RecalculationPreparation.Prepared` hält `standInputErrors` die Fehler der noch nicht vollständigen Herkunftszuordnung je Ausgabe. Die bestehende fachliche Auswertung bleibt wirksam. `completeHeld`, `writeWithoutGuard` und `writeCompared` geben der neuen `ObjectWriteBack.causes` allein den tatsächlich zu bestätigenden oder zu schreibenden Umfang. Dort bleibt der Fehler für jeden geschuldeten nicht vollständig gebundenen Ergebnisstand wirksam, der entsprechende fachliche Abschluss kann somit erst mit gebundener Zuordnung erfolgen. Die bestehende Transaktions-, Sperr-, Retry-, Vermerk- und Abschlussstruktur ist im Diff erhalten. Der zusätzlich geplante eigenständige Fachfall und seine tatsächlichen Laufbelege stehen noch aus. |
| R8 Unit | `BUILD SUCCESSFUL in 2m 38s` ist im tatsächlichen R8-Log beobachtet, einschließlich PG-Adapter-, Engine-, Testing- und Provisioning-Unit-Einheiten beider JDKs und `compileDurchstichKotlin`. Der tatsächliche R8-Hash der `test-blf-testing-jdk21`-Einheit (`190be662…`) und der Unit-Stempel der PG-Einheit (`e23f6e71…`) stimmen mit dem überprüften Commit überein. |
| PG / Abschluss | Der aufgezeichnete PG-Integrationsstempel `191240cc…` stammt aus dem R7-Lauf vor dem Korrekturstand, welcher die neu ergänzten gemeinsamen Vertragsfälle daher noch nicht nachweist. Der reguläre erneut ausgeführte PG-/Vertragslauf auf dem Abschlussstand, Formprüfung, Matrix/Gates und die seriellen E2E-Abnahmen bleiben geschuldet. |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

Die drei konkreten R2-Reviewbefunde sind geschlossen. Für den zusätzlichen per-Ergebnis-Fehlerweg ist der
Codeabgleich nachvollziehbar, die geplante eigene reguläre Prüfung und der tatsächliche Laufbeleg stehen noch aus.
Der vollständige neue PG-Vertragsnachweis und die E2E-Closure-Nachweise werden am tatsächlichen Abschlussstand erhoben.
