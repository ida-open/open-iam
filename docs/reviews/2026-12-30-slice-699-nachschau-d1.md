# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Dokumentation, gezielte unabhängige Nachschau zur Korrektur von D-1 aus der Validierung.

**Gegenstand:** slice-699, Basis auf main `c8ce827acc454c443c651e0718aaf5cb318e6c62`.
Geprüft ist der Diff von `0e26db9ef42b2261211810f8dd66bea7fcdfea85` bis
`0c0fd9de16cfac81292a3b6344678e3404d86f25` auf dem Lieferzweig.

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

- D-1, slice-699 §§3 und 4, [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 2, 5 und 6 sowie R3, R6, R9 und
  R10.
- `AGENTS.md` §§3 und 6, `harness/README.md`, SPEC-401 Nr. 4 d) und k) (1), (2) und (6).
  Suchbegriffe in Spezifikation und Anleitung waren `OWN_ADVANTAGE_REJECTED`, `CAUSES_MISSING`,
  `VALIDATION_RULE_REJECTED` und `Weiterlaufen`.
- `ProcessCommandStep.kt`, `ProcessRejectionTest.kt`, `ProcessValidationStepTest.kt`,
  archivierte Fallberichte der Prozesskomponente und Dokuprüfung der Übergabe.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad und Anker | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| D-1 | MEDIUM | Teilweise behoben. Die Anleitung beschränkt die Ausnahme vom sofortigen Ende auf das Auslassen. Beim letzten Entzug kann trotz auditierter Abweisung ein weiterer Versuch anstehen. | [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) R9, SPEC-401 Nr. 4 d), k) (2), (6) | `docs/user/regelpakete.md` Z. 269 „den Befehl nicht auslassen darf, scheitert der Versuch“, Z. 276 „Instanz ihn nicht auslassen, endet sie ohne weiteren Versuch“, Z. 489 „Auch hier endet die Instanz ohne Wiederholung“ | nein, der Textabgleich bleibt im Review | Abweisung eines Kandidaten als Ausgang der Instanz beschrieben |

### Ausgang und Gegenfälle

Der in der Validierung genannte Rollenwechsel ist geklärt. Bei einem ausstehenden Entzug kann die
abgewiesene Vergabe ausbleiben, und die Abweisung bleibt im Audit. Ohne Entzug endet die endgültig
abgewiesene Vergabe in `FAILED`. Beide Fälle stehen in `ProcessRejectionTest.kt` Z. 138 und 163.
Die Verweise erreichen den Abschnitt über Prozessbefehle. `CAUSES_MISSING` bleibt ausgenommen.

Die Einschränkung auf das Auslassen erfasst folgende Ausgänge nicht.

- In `ProcessRejectionTest.kt` Z. 444–459 ist `REPLACE_RELATION` der letzte Entzug.
  Der aktuelle Stand N scheitert mit `RELATION_INVALID`, der Ereignisstand O mit
  `OWN_ADVANTAGE_REJECTED`. Die Ersetzung ist nicht auslassbar. Das Audit nennt beide Fehler,
  die Instanz zählt einen Versuch und liefert `RETRY`. Wer von einem sofortigen Ende ausgeht,
  kann eine noch ausstehende Wiederholung übersehen. SPEC-401 Nr. 4 k) (6) regelt diesen Fall ausdrücklich.
- In `ProcessValidationStepTest.kt` Z. 101–115 führt die Abweisung wegen eigenen Vorteils allein
  auf N zur erfolgreichen Vorbereitung und Wirkung auf O. Der Fall prüft `OWN_ADVANTAGE_FALLBACK`,
  `EXECUTED` und den folgenden Entzug. Der Befehl wird ausgeführt. Die Aussage über das bleibende
  Abweisungsereignis betrifft die endgültige Abweisung auf O.
- Auch eine bei der Vorbereitung auf N verletzte Validierung kann nach SPEC-401 Nr. 4 k) (1) und (2)
  zur zulässigen Ersetzung auf O führen, wenn die bisherige Beziehung besteht.
  `ProcessCommandStep.resume` bereitet die Ersetzung dann vor. Der Ausdruck „nicht auslassen darf“
  umfasst damit auch einen erfolgreichen Schritt. Der R3-Fall ab Z. 376 von `ProcessRejectionTest.kt`
  prüft den Mechanismus mit zwei anderen Abweisungsgründen.

Die gemeinsame Klasse betrifft die drei geänderten Aussagen zu Validierung, eigenem Vorteil und
Wiederholung. Der Abgleich umfasst den erfolgreichen Rückgriff, das Auslassen, das endgültige Scheitern
und den gezählten Versuch bei zwei verschiedenen Fehlern.

### Laufbeleg

Der Diff umfasst allein Plan und Anleitung. Sein SHA-256-Wert lautet
`29b36556accbd0c7e38d51cd43601cbc5ae163fb80a03ea0b62286537781b200`.
`git diff --check` blieb ohne Befund. Der übergebene Lauf von `make docs-check-host` endete mit
Exit 0 und null Befunden. Die Nachschau lief lesend am eigenen Archiv ohne weitere Builds oder Tests.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan von slice-699 §4, Abgrenzung nach Übernahme von slice-562 | geprüft, ohne Befund |
| `docs/user/` · Verweise und Ausnahme für unbekannte Urheber | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweisung eines Kandidaten als Ausgang der Instanz beschrieben.

## Verdikt

**Merge-blockierend:** ja, D-1 ist teilweise offen.

**Übergabe:** Zurück an den Implementer zur fachlichen Klärung der betroffenen Aussagen.
Der Befund betrifft die Anleitung. Die geprüften Prozessfälle stimmen mit der Spezifikation überein.
