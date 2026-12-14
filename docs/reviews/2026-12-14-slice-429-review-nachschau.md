# Review-Report: slice-429 — Nachschau — 2026-12-14

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** slice-429, Diff `36d1c5556..ce6dbe53d` auf `review-nachschau-slice-429`.
Erstbericht `2026-12-14-slice-429-review.md`, Commit `c60cbd579` auf `review-slice-429`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-14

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

- slice-429 §1, §3 und §7 sowie F-1 bis F-4 des Erstberichts. Vorbefunde zur gleichen Klasse aus slice-419,
  slice-422 und slice-442.
- `SPEC-085` (`E2E-002`, `E2E-007`), `SPEC-466` (`REG-E2E-016`), `SPEC-123` (ausgewertete Regeln), `SPEC-384`
  Nr. 2, `SPEC-440` Nr. 3 und Nr. 5 g), `SPEC-446` Nr. 3 i), `SPEC-356` Nr. 7 und `SPEC-545` Anm. 12 Nr. 1,
  3 und 6. Architektur-Sicht `ARC-003`, `ARC-034`, `ARC-071`, `ARC-082` und `ARC-083`.
- Akzeptanzkriterien zur konkurrierenden Objektänderung und zur Neuberechnung sowie die Vorgabe zur E2E-Abnahme.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
- `AGENTS.md` §3.5 bis §3.8, Harness-Einstieg und Entscheidungen zu Tags, Teststufen und E2E-Läufen.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- Protokolle `nacharbeit-*` unter `.harness/state/runs/slice-429/` im Implementer-Arbeitsbaum. Der Gate-Stand steht
  in `nacharbeit-gate-head.log`.

---

## Findings

Die genannten Kotlin-Dateien liegen unter
`referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die direkte Relationsfrage und die beiden Relationsfragen aus den Prüffällen des aktivierten Modells verwenden `PARENT` mit `name = oben`. Der DENY-Prüffall greift über das unabhängige Verbot bei `resource.name = verboten`, sodass eine Policy, die die Zielbedingung `target.name == oben` der Erlaubnis immer als erfüllt behandelt, alle Orakel dieses Falls erfüllt. | `SPEC-384` Nr. 2 f), `SPEC-545` Anm. 12 Nr. 6, AGENTS.md §3.7, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 und 6 | `TenantPolicyGraphDurchstichTest.kt` · `Rolle, Beziehungsweg und Zielbedingung` · `TenantPolicyGraphModel.kt` · `case("prohibition", "DENY", target = true, forbid = true)` | nein, Quelltextvergleich von Testorakel und behaupteter Zielbedingung | Tag nennt mehr, als der Fall prüft |

### Ausgang der Erstbefunde

| ID | Ausgang am korrigierten Diff |
|---|---|
| F-1 | Behoben. Der Calculation-Fall behält das Kriterium zur wiederholten Zustellung. Der Registry-Fall führt die funktionale Anforderung ohne Akzeptanzkriterium. Der Fall zum Anzeigenamen beobachtet Zielwert und Regelstand nach der Änderung des Familiennamens. Der Tag nennt dafür die engere Festlegung Nr. 2 der Recalculation-Verfeinerung. §7 nennt den fehlenden Nachweis der Ursachenversion beim Änderungsauftrag. Die Happy-Zeile erscheint in *Ohne Nachweis*. |
| F-2 | Behoben. Der Tag zu `SPEC-440` Nr. 3 und Nr. 5 g) nennt allein den Versionskonflikt. Die Assertions erfassen einen erfolgreichen Aufruf, `OBJECT_VERSION_CONFLICT` und die Anzahl der Einträge in Historie und Audit. §7 nennt den fehlenden Rückleseabgleich von aktueller Objektzeile und Gewinnerwert für `E2E-007` und das zugehörige Boundary-Kriterium. Die Katalogzeile ist aus der Matrix entfernt. |
| F-3 | Behoben. Klassen-KDoc, Fall-Tag und §7 benennen durchgängig die direkten `eraseTenant`-Aufrufe je Modul-RecordStore. Der Fall prüft das Leeren aller betroffenen Tabellen für A und die erhaltenen Zeilen von B. Der fehlende Aufrufnachweis des produktiven Löschlaufs steht in §7. |
| F-4 | Behoben. `SPEC-356` Nr. 7 trägt den Vergleich gleicher Klartexte über Gleichheitsformen, die Abweisung abweichender geführter Werte und das Audit der Abweisung am Objektport. Der Fall hält gespeicherte Form, Version und Tresorbestand bei den Gleichheitsfällen fest. §7 hält den Quelllauf mit zurückgehaltenem Wert offen. |

### Katalogzuordnung

- `E2E-002` bindet die Ursachen der beiden Blattänderungen mit gleicher Version und der beiden Relationsoperationen
  jeweils an genau eine Aufgabe der Wurzel. Die Gegenprobe stellt dasselbe Ereignis mehrfach zu und verlangt
  dieselben Aufgaben. Die drei Zustände der berechneten Felder stimmen zwischen lokalem Commit und
  Calculation-Eingang überein. Audit-Einträge nennen den geprüften Regelstand, die treffenden Regeln und die
  Korrelation zu abgeschlossenen Aufgaben.
- `REG-E2E-016` erwartet für zwei Kennungsvergaben dieselben Text-, Integer- und Dezimallisten. Der Fall liest
  den aktuellen Zustand und die Historie nach den Neuberechnungen. Er unterscheidet nachweisbar Byte- von
  UTF-16-Ordnung sowie Zahlen- von Textordnung, erwartet doppelte Beiträge bei zwei Wegen und typisierte leere
  Listen am Gegenobjekt. Der Anforderungs-Tag ohne Kriterium zählt keine Zeile eines Akzeptanzkriteriums.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich/` · Quellumfang | Geprüft, ohne weiteren Befund. Kotlin-Diff und Bilanz halten die Fallmenge und die Rümpfe. Die Tags stehen an den Methoden. Die Nachschau liest die geänderten Tags und ihre jeweiligen Assertions, einschließlich der Rücknahme der Tags zu offenen Urhebern bei zwei Proben ohne das behauptete Orakel. |
| `referenzanwendung/src/durchstich/` · weitere geänderte Klauseln | Geprüft, ohne weiteren Befund. Die korrigierten Consumer-Tags verweisen auf die tatsächliche Pfadauflösung. Erster Rechtezähler und vorhandener Rechtezähler sind am wartenden Leseport beobachtet. Die beiden Altversionen ergeben bei der Herkunftslesung einen vorhandenen Datensatz mit fehlendem Beleg. Die Wiederholungs- und Rollback-Tags nennen die jeweils beobachtete Operation. |
| `docs/plan/` | Geprüft, ohne weiteren Befund. Die Fallliste in §7 stimmt in beiden Richtungen mit den 128 Fällen aus 33 Testdateien überein. Zwei Fälle tragen einen Katalogtag. 126 Fälle stehen unter den Kataloglücken, davon 18 ohne jeden Tag. Die Abgrenzung des Kriteriums folgt der Tag-Form und dem nachgewiesenen Akzeptanzfall. |
| `docs/developer/` | Geprüft, ohne Befund zur Erzeugung. `make spec-abdeckung` meldet null Formbefunde. Die Fallliste weist 126 Tag-Zuordnungen in 110 Fällen mit `nicht bewertet` aus. |
| `stempel/` | Geprüft, ohne Befund. Auf `ce6dbe53d` belegt der Implementer-Lauf `make gates` mit gelaufenem `PASS` beide neuen Test-Stempel der Referenzanwendung. Der mitlaufende `stempel-check` meldet gültige Stempel. |

Die Laufbelege stammen aus dem Implementer-Arbeitsbaum. Die Nachschau prüft die fachlichen Orakel am Quelltext.
Die Planner-Closure fährt die bestehenden E2E-Targets nacheinander auf dem Stand für `main` und erstellt den
E2E-Bericht. [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr, als der Fall prüft.

## Verdikt

**Merge-blockierend:** ja, N-1. F-1 bis F-4 sind auf dem Prüfstand behoben. Der neue Befund betrifft eine geänderte
Zuordnung derselben Klasse.

**Übergabe:** N-1 an den Implementer. Die nächste Nachschau prüft die Behauptung zur Zielbedingung und alle in
seiner Korrektur berührten Tags am Quelltext. Die Finding-Klasse geht in §7 der Closure. Die DoD prüft der Verifier.
