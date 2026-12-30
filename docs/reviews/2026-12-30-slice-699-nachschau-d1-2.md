# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Dokumentation, zweite gezielte unabhängige Nachschau zu D-1.

**Gegenstand:** slice-699, Basis auf main `c8ce827acc454c443c651e0718aaf5cb318e6c62`.
Geprüft ist der Diff von `0e26db9ef42b2261211810f8dd66bea7fcdfea85` bis
`09861104318d71ce16fed75e9fb27336575ce54e` auf dem Lieferzweig.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Validierung und erste Nachschau zu D-1, slice-699 §§3 und 4,
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 2, 5 und 6 mit R3, R6, R9 und
  R10.
- `AGENTS.md` §§3 und 6, `harness/README.md`, SPEC-401 Nr. 4 d) und k) (1), (2) und (6).
  Suchbegriffe in Spezifikation und Anleitung waren `OWN_ADVANTAGE_REJECTED`, `CAUSES_MISSING`,
  `VALIDATION_RULE_REJECTED`, `REPLACE_RELATION` und `Weiterlaufen`.
- `ProcessCommandStep.kt`, `ProcessRejectionTest.kt`, `ProcessValidationStepTest.kt`,
  archivierte Fallberichte der Prozesskomponente und Dokuprüfung der Übergabe.

## Findings

Keine neuen Befunde.

### D-1 · Abweisung und Ausgang der Instanz

**Behoben.** Die drei überarbeiteten Stellen in `docs/user/regelpakete.md` stimmen für die Gegenfälle
der ersten Nachschau überein.

1. Z. 268–270 und 285–289 binden den gescheiterten Versuch an die maßgebliche Validierungsabweisung.
   Ein zulässiger Entzug kann auf dem Ereignisstand ausgeführt werden. Der Absatz ab Z. 609 nennt die
   bisherige Beziehung als Voraussetzung einer Ersetzung. Der R3-Fall in `ProcessRejectionTest.kt`
   belegt beide Ausgänge abhängig vom Bestehen der bisherigen Beziehung.
2. Z. 280–283 unterscheiden die Abweisung am aktuellen Stand von der folgenden Prüfung des Ereignisstands.
   Für die verworfene Fassung entsteht kein Wirkungs-Audit. `ProcessValidationStepTest.kt` ab Z. 101
   prüft die Ausführung auf dem Ereignisstand, die Auswahl `OWN_ADVANTAGE_FALLBACK` und den späteren Entzug.
3. Z. 489–492 und 632–637 trennen die auditierte Abweisung von der Entscheidung über die Wiederholung.
   Das Beispiel der letzten Ersetzung entspricht `ProcessRejectionTest.kt` ab Z. 444. Der Versuch zählt
   wegen `RELATION_INVALID`, während die Abweisung wegen eigenen Vorteils zusätzlich erfasst wird.
   Der Absatz nennt auch den Vorrang eines Fehlers auf dem Ereignisstand, der keinen Versuch zählt.

Bei der Rollenvergabe mit folgendem Entzug bleiben das Auslassen ohne Fehlversuch und die auditierte
endgültige Abweisung erkennbar. Ohne folgenden Entzug endet die endgültig abgewiesene Vergabe in
`FAILED`. Dies deckt die Fälle in `ProcessRejectionTest.kt` ab Z. 138 und 163.
`CAUSES_MISSING` bleibt vom Weiterlaufen ausgenommen. Die beiden Verweise führen zum Abschnitt
„Nachschlagen: Befehle eines Prozesses“.

### Laufbeleg

Der Diff umfasst ausschließlich den Plan und die Anleitung. Sein SHA-256-Wert lautet
`ba3019928213d3c0373b15ff8b9db6d19f6ddd337c486ff8797284a240c69919`.
`git diff --check` blieb ohne Befund. Der übergebene Lauf von `make docs-check-host` endete um
23:45:57 MEZ mit Exit 0 und null Befunden. Die Nachschau lief lesend am eigenen Archiv ohne
zusätzliche Builds oder Tests.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan von slice-699 §4, Abgrenzung nach Übernahme von slice-562 | geprüft, ohne Befund |
| `docs/user/` · Validierung, Wiederholung, Rückgriff und Audit | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. D-1 ist geschlossen.

**Übergabe:** Das geprüfte Dokumentationsdelta ist aus Sicht des Reviews freigegeben.
