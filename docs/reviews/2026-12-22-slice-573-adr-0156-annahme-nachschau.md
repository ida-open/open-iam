# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005 (ADR mit Spezifikation), letzte gezielte unabhängige Nachschau:
Korrektur von S-2 und S-3 des [vorigen Berichts](2026-12-22-slice-573-adr-0156-spec-r3-nachtrag2-nachschau.md) und
Annahme der ADR.

**Gegenstand:** `449af0d6d`, Differenz zu `88e0fb52b` ohne `docs/reviews/` (Patch SHA-256
`d89e8a9bd3a6cba358b54b5de39a7efb641c28f1d6bdd29d4e8c881c90cfdcd7`).

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-573`, Bauanschluss in `slice-541`, voriger Bericht.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)
  (im Delta von Proposed auf Accepted).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs).
- Spezifikation: SPEC-119 Nr. 3, SPEC-225 Nr. 3, SPEC-280, SPEC-676 Nr. 1 und 3, SPEC-677 Nr. 1 bis 3, SPEC-682
  (`PRV-CT-05`, `-48`).
- Angabe des Koordinators zur Freigabe: Der Operator hat die ADR am 2026-12-22 freigegeben und für die
  Erweiterungssperre die ganze Ressource gewählt.
- `AGENTS.md` (Hard Rules), MR-005.

---

## Findings

Ausgang der Befunde des vorigen Berichts:

| Befund | Ausgang | Beleg |
|---|---|---|
| S-1 MEDIUM | **behoben** | Neuer Satz in Entscheidung Nr. 2 der ADR, Wahl der ganzen Ressource in ihrer Geschichte |
| S-2 MEDIUM | **behoben** | SPEC-677 Nr. 1 e), SPEC-676 Nr. 3 b), `PRV-CT-05`, Bau-Zelle mit roter Mutation in `slice-541` |
| S-3 INFO | **behoben** | `PRV-CT-48`: „die unter den geführten Bedarfen als einzige die höchste `priority` trägt“ |

Neue Befunde der Nachschau:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| U-1 | INFO | `PRV-CT-05` erwartet den älteren Auftrag nach der Antwort als `DISCARDED`. Der Fließtext lässt ihn „vor seinem nächsten Schreibaufruf“ enden. Ein Auftrag mit nur einem Schreibaufruf hat keinen nächsten; dort könnte eine Umsetzung noch verifizieren und `VERIFIED` melden. Auf das Ziel wirkt sich das nicht aus, der Entzug läuft in beiden Fällen. | Maintainability | `spec/specification.md` · `PRV-CT-05` „endet der ältere Auftrag `DISCARDED`“, SPEC-676 Nr. 3 b), SPEC-677 Nr. 1 e) „verlässt diese Zustände danach“ | ja, `PRV-CT-05` nach dem Bau | Tabelle und Fließtext verschieden genau |

### Antworten zu den Prüffragen

1. **S-2: Die Lücke ist geschlossen, und das Warten endet von selbst.**
   - Der jüngere Auftrag beginnt auch keinen Vorab-Abgleich, solange ein älterer in `IN_PROGRESS` oder `RECONCILING`
     steht. Er kann X also nicht mehr als abwesend lesen, während `ADD_MEMBER` noch unterwegs ist. Entsteht der jüngere
     zwischen Prüfung und Versand des älteren, steht der ältere schon in `IN_PROGRESS`, und der jüngere wartet.
   - `IN_PROGRESS` ist durch die Lease begrenzt, `RECONCILING` durch die Grenzen für Lesen und Sichtbarkeit
     (SPEC-119 Nr. 3, SPEC-210, SPEC-138 Nr. 5). Gewartet wird nur auf kleinere Sollversionen, ein Kreis entsteht nicht.
   - Verlässt der ältere diese Zustände mit unbekanntem Ausgang, etwa nach `RETRYABLE` oder `QUARANTINED`, hält ihn die
     Schreibsperre nach SPEC-677 Nr. 3 fest. Allein sie kann einen Entzug dauerhaft aufhalten. Das verlangt
     [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
     e), und der blockierte Entzug wird dann als `PROTECTIVE_MEASURE_BLOCKED` gemeldet.
   - Der Entzug nach einem Restore bleibt „sofort“ im Sinn von j): Er wartet auf keine Freigabe.
   - Die Bau-Zelle entfernt genau die neue Prüfung und beobachtet das Szenario aus S-2.
2. **S-3: behoben.** Der Text ist in Spezifikation und `slice-541` gleich (Hash).
3. **Annahme: richtig wiedergegeben.**
   - **Entscheidung Nr. 2:** Der Satz nennt beide Auslöser, die ganze Ressource, unbeteiligte Inhalte, die fehlende
     Frist, das Ende durch die Fachdomäne, die weiterlaufenden belegten Entzüge und die Ausnahme `iam`. Das entspricht
     SPEC-676 Nr. 3 a) bis d) und der angegebenen Wahl.
   - **`Schärft:`** nennt jetzt SPEC-676 Nr. 1–3 und SPEC-677 Nr. 1–4 und deckt alle geänderten Stellen. Die
     Reihenfolge der Sollversionen steht in SPEC-677 Nr. 1 und ist damit erfasst.
   - **Index und Geschichte:** Status Accepted an beiden Stellen, die Geschichte nennt die Wahl der ganzen Ressource.
   - **Historie der Spezifikation:** nennt Inhalt, Fälle und Stellen vollständig, ohne ADR oder Slice.
   - **Matrix (SPEC-280):** SPEC-680 gehört zu
     [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
     weil Nr. 2 den Vollständigkeitsbeleg nach dem Restore regelt. `PRV-CT-48` gehört zu
     [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
     weil der Fall Schutzmaßnahme, Erweiterungssperre und Entzug nach Restore prüft.

**Grenze zu 3:** Die Freigabe selbst kann ich aus dem Repository nicht belegen; ich habe den Text gegen die Angabe des
Koordinators gelesen. Der in der Geschichte verlinkte Bericht prüfte `88e0fb52b`; die Korrektur zu S-2 und den neuen
Entscheidungssatz deckt erst dieser Bericht ab.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-677 Nr. 1 e) gegen SPEC-119 Nr. 3 und SPEC-225 Nr. 3 | geprüft, ohne Befund |
| SPEC-677 Nr. 1 e) gegen Nr. 1 (Reihenfolge der Arten derselben Sollversion) | geprüft, ohne Befund |
| Decken-Regel in den neuen Spec-Zeilen einschließlich Historie | geprüft, keine ADR-, Slice- oder Wellen-Nennung |
| `docs/plan/adr/` (ADR und Index) | geprüft, ohne Befund |
| `docs/plan/planning/` (Zeilen des Deltas) | geprüft, ohne Befund |

**Suchausdrücke:** `IN_PROGRESS`, `RECONCILING`, `überholt`, `SPEC-225`, `Erweiterungssperre`, `PRV-CT-05`,
`PRV-CT-48`.

**Nicht geprüft:** unveränderte Teile, der spätere Merge von `main` in den Zweig, Gates, Doku-Lauf und Produktläufe.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Tabelle und Fließtext verschieden genau.

## Verdikt

**Merge-blockierend:** nein — S-1 bis S-3 sind behoben, und die Annahme gibt die angegebene Entscheidung richtig wieder.
U-1 kann in `slice-541` geklärt werden.

**Übergabe:** Der Report geht an den Verfasser (Architect) und an den Verifier; die Finding-Klasse geht zusätzlich in
die Closure von `slice-573`. Der Report ersetzt keine Verifikation.
