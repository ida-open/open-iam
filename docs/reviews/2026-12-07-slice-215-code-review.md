# Review-Report: slice-215, Code — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-215`, Stand `bcd416c332855446a22c2a3fb7842aa48966c101`, Basis `49ea80ac`; Planstand `8a0f8b61`.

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

- `slice-215` §1 und §3, Bereitschaftsprüfung sowie [AGENTS.md](../../AGENTS.md).
- [SPEC-087](../../spec/specification.md#spec-087--asynchronität-fehler-und-recovery) und
  [SPEC-500](../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports).
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fehlergrenze | Der enge Aufrufpfad wandelt `java.lang.Error` in den vorgesehenen Berichtszustand `ERROR`. Eine erwartete `Exception` erreicht das jeweilige Orakel. Erfolg und die Prüfungen danach bleiben außerhalb der Hülle. `runCases`, dessen Ursachenprüfung und die gemeinsamen fachlichen Ausnahmehelfer behalten ihr Verhalten. |
| Fachliche Zweige | Der fremde Schlüssel des Lookup-Vertrags und die unbekannte Referenz im Secret-Vertrag behalten ihr bestehendes Orakel. Der Secret-Ausfall prüft bei erwarteter Ausnahme weiterhin die Meldungen ihrer Ursachenkette. |
| Secret-Diagnose | Der Adapterfehler im neuen Ausfallmutanten enthält den Fixture-Secretwert. Das Urteil prüft den exakt neutralen Berichtseintrag mit Operation und Fehlerklasse. Das Berichtsfeld übernimmt die Fehlernachricht der neutralen Hülle, die Ursachenmeldung erscheint dort nicht. |
| Gegenproben | Vierzehn Ausfallpfade in sieben bestehenden Fällen. `LKP-CT-03` trennt Lesen und MAC, `DLA-CT-02` und `DMA-CT-03` trennen Schreiben und Lesen, `AKP-CT-03` trennt beide Operationen je Scope, dazu kommen `PKP-CT-03`, `SPV-CT-03` und die zwei Operationen in `PRC-CT-06`. Spätere Aufrufe bleiben erreichbar, weil davor liegende Aufrufe weiter die erwartete gewöhnliche Ausnahme liefern. Die Kataloge vergleichen genau Kennung und Urteil der beobachteten Abweichungen. |
| Registrierung und Dokumentation | Bestehende Fälle und Registrierungen bleiben erhalten. Die Sensorzeile von `make contract-test` nennt die Ausfallaufrufe und Exit 2. Die Entwickleranleitung beschreibt die Testkit-Grenze und das getrennte fachliche Orakel für gemischte Fälle. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. Die Änderung setzt das Ausfallverdikt an den bezeichneten Aufrufen um.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
