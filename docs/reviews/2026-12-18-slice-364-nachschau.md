# Review-Report: slice-364 — 2026-12-18 (Nachschau)

**Review-Art:** Code, Nachschau — gegen Plan, Entscheidungen und Hard Rules (Modul 10 §Drei Review-Arten), allein
für die Befunde der beiden Berichte vom selben Tag.

**Gegenstand:** slice-364, Zweig `slice-364`, Diff `350aff727..96dc50db2`: `3f46af695` (Tags, Zeilen, Fragen) und
`96dc50db2` (Matrix und Stempel).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Berichte `2026-12-18-slice-364-code.md` (F-1, F-2, F-5) und `2026-12-18-slice-364-verifikation.md` (F-1, F-4, F-6)
- slice-364: Kopf, §3 (Matrix T1 bis T9, Lesart), §6
- `SPEC-186` Nr. 2, 3, 5, 7; `SPEC-460` Nr. 4 bis 7 und 10 a) bis e); `SPEC-384` Nr. 4 a) bis e); `SPEC-385` Nr. 4,
  6 und 8 c); `SPEC-386` Nr. 4 a); `SPEC-387` Nr. 9 b) (1)
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- `AGENTS.md` §3 (Hard Rules), insbesondere §3.7

---

## Ausgang je Befund der Vorberichte

| Vorbefund | Ausgang |
|---|---|
| Code F-1 (MEDIUM, Tags) | behoben für die zwei genannten Fälle: `if` nennt `SPEC-186` Nr. 3 und 7, A1 `SPEC-460` Nr. 7. Die verlangte Prüfung aller Tags findet einen Fall derselben Klasse, der dem Wortlaut seiner Stelle widerspricht (N-1). |
| Code F-2 (LOW, Zeilenlänge) | behoben; jede geänderte Zeile unter `src/main` hat höchstens 117 Zeichen |
| Code F-5 (INFO) | als Frage an den Architect in §6, ohne Zusage; der Satz über `YIELDS_MISSING` stimmt mit `ExpressionValues.operation` |
| Verifikation F-1 (LOW, Matrix) | behoben; `96dc50db2` ändert allein `docs/developer/spec-abdeckung.md` und Stempel unter `stempel/`, die drei Integrationseinheiten stehen auf „Einheit PASS“ |
| Verifikation F-4 (LOW, Lesart) | als Lesart in §3 gekennzeichnet, Frage in §6, `Grenze`-Satz am Fall T1/T2; keine Zusage |
| Verifikation F-6 (INFO, Kopf) | teilweise; der Kopf nennt jetzt `SPEC-384` Nr. 4, `SPEC-460` Nr. 5 und 10, `SPEC-386` Nr. 4 a), aber nicht alle Stellen, die die neuen Tags belegen (N-2) |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | `SPEC-387` Nr. 9 b) (1) lässt allein `add` bis `toNumber` das unpassende Argument nennen; `if` gehört zu „jede andere Funktion nennt ihren Knoten“. `callType` meldet eine Bedingung außerhalb von `BOOLEAN` aber an `.args[0]` des `if`, und T1/T2 erwartet `$node.args[0].args[0]` unter dem neuen Tag dieser Stelle. Ein Modellautor bekommt einen anderen Feldpfad als zugesagt, und die Matrix zählt den Fall als Beleg der Stelle, der er widerspricht; die Planmatrix (T2 „Verstoß an `.args[0]`“) führt dieselbe Abweichung. | `AGENTS.md` §3.7; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1; `SPEC-387` Nr. 9 b) (1) | `ModelExpressionTypes.kt` · `malformed("$path.args[0]", "Bedingung ist nicht boolesch")`; `ModelExpressionTypesTest.kt` · `to "$node.args[0].args[0]"` | ja — `make test` nach Abgleich von Code oder Stelle | `@spec`-Tag nennt Stelle, die der Fall nicht prüft |
| N-2 | INFO | „Berührte Spec-Stellen“ nennt `SPEC-387` Nr. 9 b) (1), `SPEC-186` Nr. 7, `SPEC-460` Nr. 7 und `SPEC-385` Nr. 4 nicht, obwohl die neuen Tags sie den Fällen T1 bis T7, A1 bis A3 zuordnen. Wiederholung der Klasse aus Verifikation F-6: verlangt ist der Abgleich des Kopfs gegen alle Tags der neuen Fälle, nicht eine weitere Einzelergänzung. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Slice-Plan, Kopf · „`SPEC-460` Nr. 4, 5, 6 und 10“ | ja — Lesen der Tags | Kopf des Plans gegen Diff |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| T1/T2 Tags `SPEC-460` Nr. 6 `if`, `SPEC-186` Nr. 3 und 7 gegen Rumpf (Annahme in `eq`/`lt`, Bedingung, Zweige) | geprüft, ohne Befund |
| T3 bis T7 `SPEC-460` Nr. 5 und 6 und `SPEC-387` Nr. 9 b) (1): Verstöße von `eq`, `lt`, `ge`, `containsItem` am Knoten | geprüft, ohne Befund |
| T9 Pfade (`attr` pseudonymisiert nennt seinen Knoten) gegen `SPEC-387` Nr. 9 b) (1) | geprüft, ohne Befund |
| A1 `SPEC-384` Nr. 4, `SPEC-460` Nr. 6 und 7 (Zahlenwert `20.0` in `[3, 20]`), `SPEC-186` Nr. 7 | geprüft, ohne Befund |
| A2 `SPEC-460` Nr. 10 a) bis d), `SPEC-385` Nr. 4: fehlender Zweig fehlend, unbestimmter nicht gewählter Zweig unbekannt | geprüft, ohne Befund |
| A3, „Pruefall liest …“, A5: `SPEC-460` Nr. 10 c) (`exists`/`isNull`), `SPEC-385` Nr. 4, `SPEC-386` Nr. 4 a) | geprüft, ohne Befund; „unbekannt“ bei `eq` bleibt die benannte Grenze aus Code F-3 |
| Entfernte Klassen-Tags beider Testklassen: jeder Fall trägt eigene Tags, `SPEC-460` Nr. 4 bleibt durch W1 bis W5 belegt | geprüft, ohne Befund |
| `Grenze`-Sätze an T1/T2 und T5 nach `AGENTS.md` §3.7: Indikativ, beschreiben das Verhalten des Lesers, stimmen mit Rumpf und Code | geprüft, ohne Befund |
| KDoc-Umbrüche in `ModelCaseReader.kt` und `ModelPackageReader.kt`: Wortlaut unverändert, kein Verhalten geändert | geprüft, ohne Befund |
| §3 Lesart und §6 Fragen: keine neue Zusage, keine DoD-Zeile berührt | geprüft, ohne Befund |
| `96dc50db2`: allein Matrix und Stempel; Rückgang der Zähler in der Matrix folgt aus den entfernten Klassen-Tags | geprüft, ohne Befund |
| Hard Rules: kein `@Suppress`, kein `git mv`, Stempel aus Läufen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** `@spec`-Tag nennt Stelle, die der Fall nicht prüft · Kopf des Plans gegen Diff

Beide Klassen treten zum zweiten Mal in diesem Slice auf. Verlangt ist die vollständige Abdeckung je Klasse: jeder
Tag der neuen Fälle gegen den Wortlaut seiner Stelle, auch dort, wo der Fall eine Erwartung zum Feldpfad trägt, und
der Kopf gegen die Menge aller Tags.

## Verdikt

**Merge-blockierend:** ja, allein wegen N-1. Der neue Code weicht von einer Festlegung ab, die der Fall als belegt
ausweist. Weicht der Code ab, folgt er der Stelle. Hält der Architect die Lesart des Plans für richtig, ändert die
Spezifikation `SPEC-387` Nr. 9 b) (1), bevor der Slice schließt. Eine weitere Nachschau gibt es nicht; den Abgleich
prüft die Closure. N-2 blockiert nicht.

**Übergabe:** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
