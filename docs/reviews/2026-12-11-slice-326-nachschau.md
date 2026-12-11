# Review-Report: slice-326 — 2026-12-11 (Nachschau r2)

**Review-Art:** Code, Nachschau zum Code-Review desselben Tages

**Gegenstand:** slice-326 · `git diff ce0fe2ef0 c82e31e03`, Commits `fd67a7740`, `021ddbf0d`, `ea0cf1a4c`, `b3bfd08ad`
und `c82e31e03` (Stempel)

**Skill:** `.harness/skills/reviewer.md` @ Version 11 ·
**Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11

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

- Code-Review `docs/reviews/2026-12-11-slice-326-code.md`, Findings F-1 bis F-7.
- slice-326 §1, §3 (Fortschreibung nach dem Code-Review, Ergebnis nach dem Review) und §6.
- SPEC-388 Nr. 1 d), SPEC-403 Nr. 1, SPEC-539 samt Historie, REG-E2E-016 (Ordnung berechneter Listen).
- slice-331 und slice-334 (beide `open/`), `docs/user/eigenen-adapter-schreiben.md`.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), AGENTS.md §3 und §4.
- Eigener Lauf: `make test` mit Mutation M1 in einer Wegwerfkopie von `c82e31e03`, begrenzt auf 6 GB; die Kopie ist
  danach entfernt.

---

## Ausgang je Finding des Code-Reviews

| ID | Kategorie | Ausgang | Beleg |
|---|---|---|---|
| F-1 | LOW | offen, angenommen mit Begründung | Plan §3 „Fortschreibung nach dem Code-Review“: Der Verlauf bleibt, die Closure nimmt das auf. Der nicht übersetzbare Stand `6faa142ac` geht so auf `main`. |
| F-2 | LOW | geschlossen | KDoc von `MissingInput`: „die Form eines Werts löst `MissingInput` nie aus“. Deckt sich mit SPEC-388 Nr. 1 d), 119 Zeichen. |
| F-3 | LOW | geschlossen | SPEC-388 Nr. 1 d) nennt als Gegenstand die Vorschau berechneter Objektwerte bei einer vorgesehenen Änderung und grenzt sie von `UndeterminedValuePort.preview` (SPEC-403 Nr. 1) ab. Die Historie hat eine Zeile ohne ADR- und Slice-Verweis, die Decken-Regel ist eingehalten. |
| F-4 | INFO | geschlossen | `RuleGraphCalculationPreviewTest` in `blf-engine/src/test` prüft den Listenwert in seiner Form, die fehlende Referenz (Beziehung und Kandidat) und die Aufwandsgrenze. M1, vom Reviewer nachgefahren: rot, `test-blf-engine` auf JDK 21 und 25 `FAIL`, je in „ein berechneter Listenwert kommt vorher und nachher in seiner Form“ und „der gemeldete Aufwand reicht genau, ein Schritt weniger ergibt LimitExceeded“; deckt sich mit der Ergebnistabelle in §3. §1 nimmt die Fälle ausdrücklich in den Slice; damit stimmen der Verweis von slice-334 und `wave-011-testabdeckung` jetzt. |
| F-5 | INFO | Träger benannt, noch nicht eingetragen | Plan §6 nennt die vier Stellen ohne Fall und als Träger slice-331, dessen DoD „die Closure erweitert“. slice-331 ist auf `c82e31e03` unverändert und sagt die Abbildung von `MissingInput`, die Buchung des Aufwands im Budget und die Wahl zwischen `all` und `withoutDormant` noch nicht zu. |
| F-6 | INFO | geschlossen | `docs/user/eigenen-adapter-schreiben.md` nennt die beiden Attribute, die `PreviewWorld.activateStand` aktiviert, und die Erwartung von `CVP-CT-01`. §1 des Plans ist nachgezogen. |
| F-7 | INFO | offen, angenommen mit Begründung | Plan §6: Ein `toString` änderte den Textstand der Ports über den Gegenstand hinaus. Diese Begründung trägt. |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | slice-334 §1 nennt für `blf-engine` „64,2 % … Untergrenze 60“. Auf `c82e31e03` liegt die Untergrenze bei 70, das Ist laut Plan von slice-326 bei 71,2 %, und die Vorschau-Klassen sind gedeckt. Die Zahlen gelten als Ausgang, der Lauf misst neu; der Abstand zum Ziel wird kleiner. Zuständig: der Planner von slice-334 beim Start. | slice-334 §1 | slice-334 · „`blf-engine` 64,2 % (2020 von 3146 Zeilen, Untergrenze 60)“ | ja — `make coverage-check` | Ausgangszahl eines offenen Slice überholt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-engine/src/test` `RuleGraphCalculationPreviewTest` | Geprüft, ohne Befund. Die Erwartung `[3, 5]` → `[5, 7]` folgt der numerisch aufsteigenden Ordnung nach REG-E2E-016 und nicht der Kantenfolge (`[7, 5]`); das Orakel stammt also aus der Festlegung. Beide Sichten sind gleich, weil keine Beziehung ruht (Fake liefert `ViewRelation(it, false)` und eine Quelle ohne Einschränkung). Die KDocs der Klasse, von `View` und von `NoOpenJobs` decken sich mit dem Code. Kein JDBC, keine Suppression. |
| `blf-api` `CalculatedValuePreview.kt` | Geprüft, ohne Befund (F-2). Allein das KDoc geändert, der Signaturstand bleibt unberührt. |
| `spec/specification.md` SPEC-388 Nr. 1 d), SPEC-539, Historie | Geprüft, ohne Befund. Die Untergrenze von `blf-engine` steigt nach der Regel von 60 auf 70, gleich in `tools/repo/coverage/untergrenzen.txt`, und ist kein Senken. Keine ADR, kein Slice, keine Welle in den Spec-Zeilen. |
| `docs/user/eigenen-adapter-schreiben.md` | Geprüft, ohne Befund (F-6). |
| Plan slice-326 §1, §3, §6 | Geprüft. Keine Zusage über den Code hinaus. Die Ergebnistabelle der Mutationen deckt sich für M1 mit dem eigenen Lauf. Offen bleibt allein F-5 (Eintrag in slice-331). |
| Commits `fd67a7740` bis `c82e31e03` | Geprüft, ohne Befund. Jeder Commit ist thematisch geschlossen, kein Move, Betreffzeilen ohne `SPEC-*`/`ARC-*`. Die Stempel stammen aus dem Gate-Lauf (nicht nachgerechnet). |
| `harness/README.md` §Sensors | Geprüft, ohne Befund. Neue Einheitenfälle in `make test` ohne neue Testumgebung oder Bindung. Die Zeile nennt Gruppen, und die Slices dieser Art ändern sie nicht. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 neu; F-1 offen, angenommen |
| INFO | 1 neu; F-5 bis zur Closure offen, F-7 angenommen |

**Finding-Klassen dieses Laufs:** Ausgangszahl eines offenen Slice überholt

## Verdikt

**Merge-blockierend:** nein. F-2, F-3, F-4 und F-6 sind geschlossen, F-1 und F-7 begründet angenommen. Offen bis zur
Closure ist F-5: Der Träger slice-331 ist benannt, seine DoD trägt die vier Stellen noch nicht.

**Übergabe:** An den Implementer und die Closure (F-5, F-1), an den Planner von slice-334 (N-1). Dieser Report ersetzt
keine Verifikation gegen die DoD.
