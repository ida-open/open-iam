# Review-Report: slice-558 — 2026-12-19

**Review-Art:** Spec-Review nach MR-005 an den Sätzen zur angenommenen
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) und an den Festlegungen F03, F17,
F18, F19 und F25. Geprüft wird gegen Lastenheft, ADR und bestehende Sätze; die DoD prüft dieser Lauf nicht.

**Gegenstand:** slice-558, Commit `18cfb61c7` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit
`git show`: `spec/specification.md`, `spec/architecture.md`, Plan slice-558 (§3 F03, F17 bis F19, F25, F29, F30,
Satztabelle Onlyby, Worker und Werttypen, §6 F03, F29/F30 und neue Operator-Frage zu `ACTIVATION`), Vermerke in
slice-290, slice-297, slice-434, slice-528 und slice-530.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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

- [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) (`Accepted`) samt `Schärft:`;
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`Proposed`)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ganz, besonders g) und „Boundary (Aktivierung
  eines Regelpakets)“, „Boundary (eigene genehmigte Anfrage)“, „Boundary (Abbildung für alle)“;
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
- Spezifikation: SPEC-402 Nr. 9 (ganz), SPEC-401 Nr. 1 e), 2, 3; SPEC-309 Nr. 3 h), j); SPEC-348 Nr. 5, 11;
  SPEC-386 Nr. 2, 3; SPEC-388 Nr. 1 b); SPEC-404 Nr. 2, 3; SPEC-041 c); SPEC-027 (`RulePackageLifecycle`);
  SPEC-486, SPEC-531, SPEC-359 Nr. 3, 8; SPEC-454 Nr. 3 c); SPEC-236 Nr. 2, 4; SPEC-241 Nr. 2; SPEC-001;
  SPEC-443 Nr. 3; SPEC-460; SPEC-461 Nr. 2; SPEC-385 Nr. 7; Sicht ARC-008, ARC-086, Tabelle der Verträge
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| B-1 | HIGH (blockierend: Widerspruch zu Lastenheft und ADR) | k) (2) legt als Festlegung fest, dass die Bedingung von `ACTIVATION` für jeden Stand gilt, der den Bezug gesetzt hat. Ein Eintrag aus der Aktivierung eines Stands mit zwei verschiedenen Unterzeichnenden mit Identität verliert so seine Ausnahme, sobald die Unterzeichnenden eines anderen Stands desselben Pakets zu einer Person zusammengeführt werden; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) knüpft die Ausnahme an das Paket, „dessen Aktivierung“ wirkt, und [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 1 an „den festgehaltenen Stand“. Der Plan führt das selbst als Verengung von „Boundary (Aktivierung eines Regelpakets)“ und offene Operator-Frage, lässt den Satz aber bis zur Antwort gelten. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 1 | `spec/specification.md` · „die Bedingung gilt deshalb für jeden Stand, der den Bezug“ (SPEC-402 Nr. 9 k) (2)) | ja — Fall: Paket mit Stand 1 (A, B) und Stand 2 (C, D), C und D danach zusammengeführt; die Zuordnung für A muss gelingen | Spezifikation verengt eine Zusage des Lastenhefts |
| B-2 | MEDIUM | l) verlangt, dass jede Stelle, die auslösende Urheber bestimmt, die Auswahl ruft, und keine selbst wählt; die Auswahl deckt aber allein e) und g). Die Ausnahmen f) (`checked` beim Zurückschreiben), h) (Entscheiden: jeder Eintrag zählt) und j) (`exemptAt`) stehen nicht an l). Die Tabelle der Sicht nennt als Aufrufer allein die Prozessbefehle und `AssignmentGate`, und SPEC-388 Nr. 1 b) lässt `RightsChangeGuard` „den jeweils einschlägigen Zweig aus SPEC-402 Nr. 9“ anwenden, ohne k) oder l) zu nennen; ebenso SPEC-404 Nr. 3 für `DerivedEffectGuard`. Ein Guard nach diesen Stellen liest `onlyBy` am Eintrag als geltend: Nach einer Zusammenführung von Vorlegendem und Freigebendem zählt der Prozesspfad den Eintrag, das Zurückschreiben nicht, also derselbe Pfadunterschied, den [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) beheben soll. Die Matrix der Fitness Function und von slice-530 führt nur zwei Pfade. | [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 3, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „Jede Stelle, die auslösende Urheber nach dieser Nummer bestimmt, ruft sie“ (SPEC-402 Nr. 9 l)); `spec/architecture.md` · „für die Prozessbefehle und `AssignmentGate`“ | ja — Fall der Matrix über den Weg Zurückschreiben (`RightsChangeGuard`) und `DerivedEffectGuard` | Aufrufer, der den Vertrag nicht ruft; Ausnahme nicht an der allgemeinen Regel |
| B-3 | MEDIUM | Ohne gebundene Umsetzung einer Art ergibt k) (4) `false`, und der Plan hält `OnlyByCondition` deshalb bewusst aus den Pflichtverträgen. Eine Komposition mit `open-iam-governance`, die die Umsetzung nicht bindet, startet und zählt jeden Eintrag mit `OWN_ASSIGNMENT`: Die Antragstellende in „Boundary (eigene genehmigte Anfrage)“ erhält Rolle und Zuordnung nicht, ohne Abweisung beim Start. Dasselbe gilt für `TARGET_CHANGE` („Boundary (Abbildung für alle)“) und `ACTIVATION`. Der geplante Fall „ohne gebundene Umsetzung: Eintrag zählt“ belegt den Ausfall, nicht die Zusage. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und Boundaries | `spec/specification.md` · „für die die Komposition keine Umsetzung bindet, ergeben `false`“ (SPEC-402 Nr. 9 k) (4)) | ja — Start einer Komposition mit dem setzenden Modul ohne gebundene Umsetzung | Zugesagte Grenze als Default |
| B-4 | MEDIUM | SPEC-486 Nr. 5 b) zählt abschließend die Arbeiten mit Zählung auf und sagt, die Einheit „endet über ihre Zählung“. Drei der genannten Arbeiten enthalten Einheiten ohne Zählung: `PSEUDONYMIZATION_RUN` den Abgleich des Schlüsselbestands (SPEC-236 Nr. 4, ohne Lease und Versuch), `PROCESS_STEP` `BRANCH` und Warteschritte („brauchen weder Lease noch Versuch“, SPEC-454 Nr. 3 c)), `SOURCE_RUN` den Start eines Laufs an einem erreichten Zeitpunkt vor seiner Lease. Ein anderer `Error` dort setzt die Arbeit in neuem Faden fort, scheitert nach jeder Wartezeit erneut, ohne Ende, ohne Anhalten und ohne `blf.work.halted`; beim Abgleich bleibt so etwa eine Kompromittierung unerfasst, und kein Lauf nach SPEC-241 entsteht. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), slice-558 §3 F03 | `spec/specification.md` · „Die Einheit kommt nach dem Ablauf ihrer Lease wieder und endet über ihre Zählung.“ (SPEC-486 Nr. 5 b)) | ja — Fall mit `LinkageError` im Abgleich des Schlüsselbestands und in einem `BRANCH`-Schritt | Quantor weiter als seine Grundmenge |
| B-5 | MEDIUM | e) (5) weist einen `PseudonymizedValue` und einen `UndeterminedValue` als Wert eines Felds `properties.<attributeId>` ab. Seit `StepInputs.values` `ObjectValue` führt, erreicht ein Schritt, der ein pseudonymisiertes Attribut liest, diesen Wert als `PseudonymizedValue` und kann ihn einem Objektbefehl für ein anderes Attribut übergeben. Die Zeile F25 führt Fall und Mutation allein für Text in der Textform eines anderen Typs; für die Abweisung der beiden Formen, deren stiller Ausfall ein Token in ein anderes Attribut kopiert, und für die Annahme von `TypedValue.Integer` als `DECIMAL` fehlt ein Fall. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), slice-558 §3 F25 | `spec/specification.md` · „ein `PseudonymizedValue` und ein `UndeterminedValue`, passt nicht zum Typ“ (SPEC-401 Nr. 1 e) (5)) | ja — Fall in slice-528 bzw. slice-297 mit `PseudonymizedValue` aus `StepInputs` an `UPDATE_OBJECT` | Tragende Stelle ohne Fall |
| B-6 | LOW | Die Operator-Frage zu `ACTIVATION` nennt allein den späteren Stand als Ursache; die Bedingung wirkt symmetrisch, auch eine Zusammenführung im früheren Stand nimmt einem späteren die Ausnahme. Dass k) (2) schon heute von [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 1 abweicht, steht nicht in der Frage; Option (b) löst damit die ganze ADR ab, nicht allein Nr. 4. | [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) | Plan slice-558 §6 · „Werden Ersteller und Freigebender eines späteren Stands später als dieselbe“ | nein | Frage nennt den Umfang nicht vollständig |
| B-7 | INFO | [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 2 lässt einen nicht lesbaren Bezug `false` ergeben; k) (4) macht den Ausfall eines Speichers zum Ausfall der Transaktion. Beides schützt, k) ist die engere Präzisierung; eine Abweichung ohne Wirkung auf eine Zusage. | [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 2 | `spec/specification.md` · „ein Ausfall eines Speichers ist ein Ausfall der Transaktion“ (SPEC-402 Nr. 9 k) (4)) | nein | — |
| B-8 | INFO | Der Schnitt von F03 aus slice-290 ist tragfähig und nötig: slice-290 trägt Engine-Grenzen ([LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)), F03 berührt Worker von Kern und IAM-Modulen, Komposition und Referenzanwendung ([LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)), dazu SPEC-359 Nr. 8 ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)), das von `Error` unabhängig ist. Ein vierter Liefer-Punkt bräche die Obergrenze von drei. Bis der Planner schneidet, trägt kein Slice mit passendem Bezug die Sätze. Zuständig: Planner. | slice-290 §2, slice-558 §3 F03 | Plan slice-290 §6 · „Der Bau ist ein vierter Liefer-Punkt neben den drei der DoD“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`spec/`, hinzugefügte Zeilen samt Historie) | geprüft, ohne Befund: keine ADR-, Slice-, Wellen- oder F-Kennung, kein Commit-Hash; ARC-086, ARC-008 und die Vertragszeile ohne ADR-Bezug und ohne eigene Zusage |
| `Schärft:` von [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) gegen die bewegten Stellen | geprüft, ohne Befund: SPEC-402 Nr. 9 e), k), l), SPEC-401 Nr. 2, SPEC-309 Nr. 3 h), j), ARC-086 und die Vertragstabelle liegen im Feld; F03, F17 bis F19 und F25 bewegen keine ADR-gebundene Stelle |
| Treue zu [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 1 bis 4 außer B-1, B-2, B-7 | geprüft, ohne Befund: Bedingung am Bezug, Person des Eintrags ohne Einfluss, drei Umsetzungen in den Modulen des Bezugs, Auswahl in `blf-api`, Kodierung von `causes` unverändert |
| Operator-Frage zu `ACTIVATION` | geprüft: in der Sache richtig gestellt, Empfehlung (b) hält das Lastenheft wörtlich; Umfang unvollständig (B-6); dass der Satz bis zur Antwort gilt, ist B-1 |
| Mandantenfall von `OnlyByCondition` | geprüft, ohne Befund: trennende Eingabe `tenantId` mit `ScopeViolation` gegen den Mandanten der Transaktion; fremder Bezug wie nicht vorhanden, Ausgang fail-closed, keine Existenzaussage ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)) |
| k) (1) und (3) gegen SPEC-402 Nr. 9 a), b), SPEC-310, SPEC-408 und SPEC-348 Nr. 5 | geprüft, ohne Befund: Bedingungen wie beim Setzen, Personen nach dem Stand der Prüfung; Identität aus dem festgehaltenen `ActorRecord`, ein späterer Verlust der Zuordnung nimmt die Ausnahme nicht |
| SPEC-386 Nr. 2, 3, SPEC-404 Nr. 2, SPEC-348 Nr. 11 b) gegen k), l) | geprüft, ohne Widerspruch außer B-2; Nr. 11 b) nennt die Ausnahme h) an der Stelle der Entscheidung |
| [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`Proposed`) | geprüft, ohne Befund: sie trägt `onlyBy` unverändert weiter und liest die Geltung nach [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) beim Bezug |
| F03: Aufteilung der Arbeiten auf b) und c) gegen beide Tabellen | geprüft: jede Arbeit aus SPEC-486 und SPEC-531 fällt in genau eine der beiden; Zählung je Einheit siehe B-4; Logfeld, Metriken SPEC-992/993, Momentwerte und Code `SOURCE_UNAVAILABLE` ohne Befund; [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) hält das Anhalten bis zum Neustart |
| F03: SPEC-359 Nr. 8 | geprüft, ohne Befund: Probelauf ohne Lease wird nicht neu geplant, also keine Schleife |
| F17: SPEC-385 Nr. 7 d), SPEC-440 Nr. 4 a), SPEC-236 Nr. 2 | geprüft, ohne Befund: eine Ordnung, erster endender Code, `HIDE` beendet nichts; Relationen als benannte Grenze |
| F18: SPEC-461 Nr. 2 gegen SPEC-460 Nr. 5, 7 c) und AGENTS.md §3.9 | geprüft, ohne Befund: Umwandlung, Stellengrenze und Gleichheit nach dem Zahlenwert |
| F19: SPEC-460 Nr. 3 c) gegen Nr. 4, SPEC-001 und SPEC-443 Nr. 3 | geprüft, ohne Befund: `DATETIME` mit sechs Nachkommastellen, Bytefolge also zeitlich; `LIST<T>` mit skalarem `T` nur im Ausdruck, ein Attribut daraus schließt die Typprüfung nach SPEC-461 Nr. 2 aus |
| Rote Mutation je Festlegung (F03, F17, F18, F19, F25, F29) | geprüft: jede Zeile nennt Fall und Mutation, auch F19 („Ordnung nach Kennung“, „Typprüfung nimmt `LIST` an“) und F25 („Text in kanonischer Form annehmen“); ein „—“ steht im Gegenstand allein bei F30 (keine Zusage). Lücken: B-2, B-5 |
| Vermerke in slice-290, slice-297, slice-434, slice-528, slice-530 | geprüft, ohne Befund außer B-8: sie geben die Sätze der Spezifikation wieder |
| Lastenheft-Punkte der neuen Sätze | geprüft, ohne Befund: SPEC-486 Nr. 5 an [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), SPEC-359 Nr. 8 an [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), SPEC-402 Nr. 9 k), l) an [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Spezifikation verengt eine Zusage des Lastenhefts · Aufrufer, der den Vertrag
nicht ruft · Ausnahme nicht an der allgemeinen Regel · Zugesagte Grenze als Default · Quantor weiter als seine
Grundmenge · Tragende Stelle ohne Fall · Frage nennt den Umfang nicht vollständig

„Aufrufer, der den Vertrag nicht ruft“ und „Quantor weiter als seine Grundmenge“ standen schon im Nachreview zu
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) dieses Slice (R-1, R-4,
R-5). Die Klassen verlangen vollständige Abdeckung: für B-2 jede Stelle, die
auslösende Urheber nach SPEC-402 Nr. 9 bestimmt oder einen `onlyBy` auswertet (Prozessbefehle, `AssignmentGate`,
`RightsChangeGuard`, `DerivedEffectGuard`, SPEC-348 Nr. 11, Zugriffsschranke), mit dem Zweig, den sie anwendet; für
B-4 jede Einheit jeder Arbeit aus b), nicht allein die Arbeit.

## Verdikt

**Merge-blockierend:** ja — B-1 widerspricht
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 1. Die Wirkung ist fail-closed
und tritt erst nach einer Zusammenführung von Personen über mehrere Stände ein; sie steht aber als Festlegung in der
Spezifikation, während der Plan sie als offene Operator-Frage führt. B-2 bis B-5 sind MEDIUM ohne Widerspruch zu ADR
oder Lastenheft und gehen an den Verfasser oder einen Folge-Slice; B-6 bis B-8 an Verfasser bzw. Planner.

**Übergabe:** Findings gehen an den Architect als Verfasser der Sätze, B-8 an den Planner; die Finding-Klassen gehen
in die Slice-Closure §7. Der Report ersetzt keine Verifikation.
