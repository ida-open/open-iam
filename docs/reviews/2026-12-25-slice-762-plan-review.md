# Review-Report: Planreview slice-762 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-762 auf `main` `2e2a37650`; Zweig slice-434 `e24f55d9b`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-300 Nr. 5 und 6, SPEC-441 Nr. 1 a) und b), SPEC-385 Nr. 5, SPEC-388 Nr. 1 und 7; Plan und
Code
von slice-434; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** slice-434 verwirft fremde Zeilen für die Speicher der Objektpfade (`CheckedStores.kt`) und in
`MutationReadView`, also auch im Vergleich der Prüfung auf Vorteile. Offen sind die Entscheidung der Policy, die
Anwesenheitsprüfung am Anfang der Vorteilsprüfung und alle Leser von `RecalculationStore`. `ModelPath` liest schon heute
keine Zwischenobjekte; P2 hält den Bestand.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Policy und Neuberechnung teilen keine Datei. `blf-policy` ändert derzeit kein Zweig; der Teil könnte sofort beginnen. Der Teil in `blf-engine` wartet auf slice-434 und steht dann neben slice-642, slice-774 und slice-777 an denselben Dateien. Ungeschnitten wartet der Schutz der Entscheidung mit. | Plan §4 | Plan §3, Dateitabelle | ja — Dateitabelle | Schnitt verzögert die Abhilfe |
| F-2 | MEDIUM | Die Anwesenheitsprüfung der Vorteilsprüfung liest die rohe Sicht. Ein fremdes Objekt am Ende einer geplanten Beziehung zählt dort als vorhanden, statt `POLICY_UNAVAILABLE` zu ergeben. Weder slice-434 noch eine Zelle deckt das. | SPEC-388 Nr. 1 a) „für eine unbekannte und eine fremde Kennung gleich“ | `ModelRightsChangeGuard.kt` · „if (view.find(typeId, id) == null)“ | ja — P7 | Leser übersehen |
| F-3 | MEDIUM | Zwei Sichten erkennt die Policy am Typ: `BudgetedPolicyReadView` begrenzt die Dauer, `CaseFormView` bestimmt im Prüffall die Gleichheit von Pseudonymen. Eine vorgeschaltete Hülle, die den Typ verliert, hebt die Zeitgrenze auf oder macht Prüffälle unbestimmt. Kein Test der Matrix sähe das. | SPEC-385 Nr. 4 a) und Nr. 6 | `TenantModelPolicy.kt` · „view is BudgetedPolicyReadView“; `ModelEvaluation.kt` · „view is CaseFormView“ | ja — P8 | Hülle verliert Eigenschaft |
| F-4 | MEDIUM | Eine vertragswidrige Seite (doppelt, über `limit`, falsche Ordnung) verwendet die Entscheidung weiter. slice-434 deckt allein `MutationReadView`, und kein anderer Plan trägt den Entscheidungsweg. Es ist dieselbe Stelle. | SPEC-441 Nr. 1 a) „bei einer Entscheidung … `POLICY_UNAVAILABLE`“ | `ModelPath.kt` · „if (page.size < PAGE_SIZE) break“ | ja — P9 | Zusage ohne Träger |
| F-5 | MEDIUM | `due` hat keinen Cursor. Stehen vorn so viele fremde Aufträge wie die Gruppe groß ist, liefert jede Runde dieselben, und die eigenen dahinter laufen nie. Wer nur filtert, erfüllt Q1 nicht; auch die Prüfung auf weitere Arbeit fragt mit eigener Grenze. | SPEC-300 Nr. 5 „die Seite liest weiter, als fehlte sie“ | `RecalculationRunner.kt` · „limit = deferred.size + 1“ | ja — Q1 | Aushungern durch fremde Zeilen |
| F-6 | MEDIUM | Die Dateitabelle nennt vier Leser nicht: `RecalculationScheduler.kt`, `InitialCalculationProof.kt`, `RuleGraphCalculationPreview.kt`, `RecalculationRightCheck.kt`. Drei Stellen erkennen den Speicher zudem am Typ `PortableRecalculationBlocks`; eine Hülle ohne ihn lässt Vermerke mit anderen Ausgangswerten scheitern. | SPEC-441 Nr. 6 i) | `RecalculationBlockAccess.kt` · „jobs as? PortableRecalculationBlocks“ | ja — Q5 | Leser übersehen |
| F-7 | LOW | §2 behauptet Änderungen an `referenzanwendung/` und am Start; §3 nennt keine. Der zusätzliche E2E-Lauf entfällt. | SPEC-542 Anm. 10 Nr. 7 | Plan §2, §3 | nein — Review | Haken ohne Gegenstand |

## Entscheidung zum Schnitt

**Vor dem Start schneiden.** slice-762 behält die Policy, ein neuer Slice trägt die Neuberechnung.

| Teil | slice-762 | neuer Slice „Fremde Zeilen in der Neuberechnung verwerfen“ |
|---|---|---|
| Zellen | P1 bis P9, Q4 für die Policy | Q1 bis Q3, Q5, Q4 für die Neuberechnung |
| Code | allein `blf-policy` | allein `blf-engine` |
| Start | sofort | slice-434 in `done/`; nicht neben slice-642, slice-774 und slice-777 |

## Wortlaute

### slice-762

**§1, Ist:**

> `ModelPath` und `ModelEvaluation` in `blf-policy` lesen Objekte und Beziehungen der Lesesicht, ohne ihren Mandanten zu
> prüfen; ebenso die Anwesenheitsprüfung in `ModelRightsChangeGuard`. `ModelPath` liest keine Zwischenobjekte. Den
> Vergleich danach schützt slice-434 in `MutationReadView`.

**§1, Ausschluss:**

> - Keine Leser von `RecalculationStore` — der Slice zur Neuberechnung; er wartet auf slice-434.

**§3, nach der Matrix:**

> **Eine Stelle:** Eine Hülle in `blf-policy` steht vor jeder Sicht, die `TenantModelPolicy` und
> `ModelRightsChangeGuard` erhalten. Sie verwirft fremde Objekte und Beziehungen, liest die Seite hinter ihnen weiter
> und prüft jede Seite nach
> `SPEC-441` Nr. 1 a). Die Zeitgrenze einer `BudgetedPolicyReadView` umschließt sie; eine `CaseFormView` bleibt als
> solche erkennbar. Verworfene Zeilen zählen nicht gegen den Aufwand.

**§3, Matrix:** P4 erhält die Mutation „fremde Zeile zählt gegen den Aufwand“. P5 erhält den Zusatz „Bestand aus
slice-434, sobald er auf `main` liegt“. Neue Zellen:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P7 | Prüfung auf Vorteile: Die Sicht liefert zu einem Objekt mit Vorherbild bzw. zu einem Ende einer geplanten Beziehung ein fremdes Objekt; Gegenprobe: unbenutzte Kennung; im Delta angelegtes Ende | `POLICY_UNAVAILABLE`, bei der unbenutzten Kennung ebenso; angelegtes Ende: Ausgang des Vergleichs | Unit | fremdes Objekt zählt als vorhanden |
| P8 | a) `BudgetedPolicyReadView`, deren Lesung die Zeitgrenze überschreitet, bei der Entscheidung; b) Prüffall, der zwei Pseudonyme gleicher und verschiedener Textform vergleicht | a) `POLICY_UNAVAILABLE` nach der Zeitgrenze; b) wahr und falsch wie zuvor | Unit | Hülle ohne Zeitgrenze; Hülle verbirgt den Prüffall: Ergebnis unbestimmt |
| P9 | Entscheidung über einen Weg: Seite mit doppelter Kennung; mehr als `limit` Zeilen; falsche Ordnung; Beziehung anderer Art oder an anderem Knoten; Objekt mit anderer Kennung | je `POLICY_UNAVAILABLE`; ein Logeintrag ohne Werte und Kennungen | Unit | Seite wird verwendet; je Verstoß nicht geprüft |

Q4 gilt hier für P1, P3, P6 a), P7 und P9.

**§3, Satztabelle:** ergänzen

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 1 a): vertragswidrige Antwort bei einer Entscheidung | P9; Prüfung auf Vorteile: slice-434 |
| `SPEC-388` Nr. 1 a): Vorherbild und Enden liegen in der Mandantensicht | P7 |
| `SPEC-385` Nr. 4 a) und Nr. 6: Prüffall, Zeitgrenze | P8 |

**§2:** beide Haken zu `referenzanwendung/` und zum zusätzlichen E2E-Lauf streichen; stattdessen „Ändert der Diff einen
Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander“.

**§4, Start:**

> Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-policy` (Ort: die Pläne in `in-progress/`). `SPEC-441`
> Nr. 1 b) steht auf `main`. Der Nutzer gibt den Bau frei. slice-434 ist kein Vorgänger: Er ändert `blf-policy` nicht,
> und die Hülle steht vor `MutationReadView`; die Regeln des Verwerfens sind in beiden dieselben.

### Neuer Slice

**Ziel:**

> Liefert `RecalculationStore` einen Auftrag, einen Vermerk oder einen offenen Urheber eines anderen Mandanten, entsteht
> daraus keine Neuberechnung, und kein eigener Auftrag bleibt seinetwegen liegen.

**Zellen:** Q2 und Q3 unverändert; Q1 und Q5:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1 | `due`, `find`, `findByCause` und `unfinished` liefern einen fremden Auftrag, allein und neben eigenen; bei `due` stehen vor dem ersten eigenen mehr fremde als eine Gruppe, auch bei jedem weiteren Aufruf | der fremde bleibt unberührt und unausgeführt; die eigenen laufen im selben Aufruf bis zur Gruppengröße; `more` stimmt für die eigenen | Unit | fremder Auftrag ausgeführt; allein gefiltert, die Grenze der Abfrage nicht erhöht; `more` nach fremden Zeilen bestimmt |
| Q5 | Speicher mit `PortableRecalculationBlocks`: Vermerk mit einem Ausgangswert außerhalb von `TypedValue`, je beim Lesen, Schreiben und beim Nachweis der ersten Berechnung | wie ohne Prüfung vor dem Speicher | Unit | Hülle ohne diesen Zugang: `IllegalStateException` |

**Dateitabelle:** die Zeile zu `blf-engine`, ergänzt um `RecalculationScheduler.kt`, `InitialCalculationProof.kt`,
`RuleGraphCalculationPreview.kt` und `RecalculationRightCheck.kt`. **Grenze in §1:** `due` sperrt auch die fremden
Zeilen
bis zum Ende der Transaktion; das ist Sache des Adapters.

**Start:**

> slice-434 liegt in `done/`; er legt mit `CheckedStores.kt` die Form fest. Kein Slice in `in-progress/` ändert den
> Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`), auch nicht slice-642, slice-774 oder slice-777.
> Der
> Nutzer gibt den Bau frei.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| P1 bis P4, P6 | geprüft gegen SPEC-300 Nr. 5 und 6 und SPEC-441 Nr. 1 b), ohne weiteren Befund |
| Q2, Q3 | ohne Befund; `blocks` und `unattachedCauses` haben einen Cursor |
| Grenze (`count`, Gleichheitsformen) | stimmt; sie tragen keinen Mandanten |
| slice-280, slice-296, slice-366, slice-775 | keine gemeinsame Datei im Hauptquelltext von `blf-policy` und den Lesern in `blf-engine` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Schnitt verzögert die Abhilfe · Leser übersehen (zweimal) · Hülle verliert Eigenschaft · Zusage
ohne Träger · Aushungern durch fremde Zeilen · Haken ohne Gegenstand

**Klasse „Leser übersehen“:** F-2 und F-6 gehören zur Klasse, aus der dieser Slice entstand (F-3 zu slice-434). Beide
führen deshalb vor dem Bau eine vollständige Liste der Aufrufer (`PolicyReadView` in `blf-policy`, `RecalculationStore`
in
`blf-engine`) mit Zelle oder Ausnahme je Aufrufer.

## Verdikt

**Baubar:** ja, geschnitten. slice-762 (Policy) kann beginnen, sobald F-2 bis F-4 und F-7 eingearbeitet sind und der
Nutzer den Bau freigibt; eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden. Der Slice zur
Neuberechnung folgt nach slice-434, mit F-5 und F-6 und einer kurzen Nachschau auf die Liste der Aufrufer.
