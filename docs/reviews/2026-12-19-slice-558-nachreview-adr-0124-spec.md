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

## Nachschau 2026-12-19

**Gegenstand:** Commits `954159390`
([ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) `Proposed` und ADR-Index) und
`f000c7727` (Spezifikation, Sicht, Plan slice-558, slice-297, slice-528, slice-530) auf dem Zweig `slice-558` (liegt
nicht auf `main`), gelesen mit `git show`. Eine Runde: Ausgang je Befund B-1 bis B-7, dazu die Prüfung
der ADR gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
[ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md). Gleicher Skill, gleiches Modell.

| ID | Ausgang | Beleg |
|---|---|---|
| B-1 | offen, HIGH bleibt | k) (2) nennt die Prüfung über jeden Stand jetzt „Lesart“ und sagt selbst, sie sei „enger als die Boundary“. Das macht den Widerspruch zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sichtbar, hebt ihn aber nicht auf: Eine Lesart wählt zwischen zwei Bedeutungen eines mehrdeutigen Satzes, die Boundary ist hier nicht mehrdeutig. Auflösbar allein durch die Annahme von [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) und den Satz zu k) (2) danach; weitere Arbeit am Text vorher verlangt der Befund nicht. |
| B-2 | geschlossen | l) nimmt den Weg, wendet f), h), j) an und nennt jeden Aufrufer mit Kennung, auch `RightsChangeGuard` je `context` und `DerivedEffectGuard`; die Vertragszeile der Sicht ebenso. Die Abweichung trägt im Ergebnis: SPEC-388 Nr. 1 b) verweist auf Nr. 9, dort bindet l) den Guard. Die Begründung „außerhalb des `Schärft:`-Felds“ trägt dagegen nicht: Die Spezifikation ist ohne ADR fortschreibbar, das Feld begrenzt nur, was eine ADR für sich beansprucht. |
| B-3 | offen, MEDIUM bleibt, nicht blockierend | Die Abweichung trägt: [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) Nr. 2 legt `false` bei fehlender Umsetzung fest, und eine `Accepted`-ADR löst nur eine Folge-ADR ab (AGENTS.md §3.5). Die Pflicht steht in [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 2 mit Fall und roter Mutation; bis zur Annahme bleibt k) (4) fail-closed. |
| B-4 | geschlossen | SPEC-486 Nr. 5 b) zählt abschließend Einheiten auf, deren Ablauf der Lease als Versuch zählt; c) gilt für jede andere Einheit und nennt die Einheiten ohne Zählung in Arbeiten aus b). b) und c) sind so Komplemente über die Einheiten beider Tabellen; gegen SPEC-454 Nr. 3 c), Nr. 4, SPEC-236 Nr. 4, SPEC-359 Nr. 2, 3, 8 und SPEC-408 Nr. 7 d) (5) gelesen, ohne Lücke. ARC-008 zieht mit. |
| B-5 | geschlossen | slice-528 und slice-297 führen `PseudonymizedValue` aus `StepInputs`, `UndeterminedValue` und `TypedValue.Integer` für `DECIMAL` je mit Fall und roter Mutation. |
| B-6 | geschlossen | §6 nennt beide Richtungen und die Ablösung der ganzen Entscheidung. |
| B-7 | geschlossen | Begründung im Plan; [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 2 übernimmt den Wortlaut von k) (4). |

**Prüfung von [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md):**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| A-1 | MEDIUM (blockiert die Vorlage) | Nr. 3 lässt den Aufrufer die Ausnahmen f), h) und j) „nach seinem Weg auf das Ergebnis“ anwenden; SPEC-402 Nr. 9 l) aus `f000c7727` legt das Gegenteil fest: Die Auswahl nimmt den Weg und wendet sie an, und kein Aufrufer wendet f), h) oder j) selbst an. Nach Annahme stünden ADR und Satz gegeneinander, und zwei Bauten nach je einer Stelle wählten verschieden. | [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 3, SPEC-402 Nr. 9 l) | `docs/plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md` · „wendet der Aufrufer nach seinem Weg auf das Ergebnis an“ | nein | Widerspruch zwischen ADR und Spezifikation |
| A-2 | MEDIUM | Die Fitness Function führt als Aufrufer Prozessbefehl, Zuweisungsschranke, `RightsChangeGuard` und `DerivedEffectGuard`; Nr. 3 und l) nennen außerdem Anfrage der Verarbeitung, Zugriffsschranke, Abgleichsmerkmal und `MutationGuard`. Für die Wege nach f), h) und j) nennt die ADR keinen Fall (die Matrix von slice-530 hat sie). Eine eigene Auswahl in einem der nicht genannten Aufrufer bliebe so grün. | [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Fitness Function | `docs/plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md` · „eine Matrix Aufrufer (Prozessbefehl, Zuweisungsschranke“ | ja — Matrix in `make test` über jeden Aufrufer aus l) | Quantor enger als seine Grundmenge |
| A-3 | INFO | Die Pflicht nach Nr. 2 wird nach der Folgepflicht in k) (4) geschrieben; die Aufzählung der Orte der Pflichtverträge über der Sicht-Tabelle nennt SPEC-440 Nr. 6 g) und andere, nicht SPEC-402 Nr. 9. Das Feld deckt die Aufzählung („samt der Aufzählung der Pflichtverträge darüber“); sie muss k) (4) mit aufnehmen, sonst prüft ein Leser der Sicht den falschen Ort. | [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 2 | `spec/architecture.md` · „Welche Pflicht sind, steht in“ | nein | — |

**Ohne Befund geprüft:**

| Bereich | Ergebnis |
|---|---|
| [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | Nr. 1 knüpft die Ausnahme allein an den aktivierten Stand; „Boundary (Aktivierung eines Regelpakets)“, „Boundary (eigene genehmigte Anfrage)“ und „Boundary (Abbildung für alle)“ gelten wörtlich; der Aktivierende bleibt gleichgültig wie in [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) |
| [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) gegen [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) | `Supersedes` ganz, die übernommenen Teile sind benannt; Abweichungen allein Verweisform, Pflicht und Aufrufer; Index-Zeile `Proposed` |
| `version` bestimmt den Stand | ja: Ein Stand ist `(scope, packageId, version, digest)` (SPEC-041 g) (1)); den Mandanten trägt `tenantId` von `holds`; nur eine Aktivierung setzt `ACTIVATION`, und nach ihr nimmt g) (3) zu dieser Version keinen anderen `digest` an |
| Eintrag ohne `version` | fail-closed: Nr. 1 („gilt nicht“) und k) (4) („Angabe der Bedingung fehlt“ ergibt `false`, der Eintrag zählt); kein Bestand |
| `Schärft:`-Feld | deckt Verweisform, b), e), k), l), SPEC-348 Nr. 4 und 11, SPEC-309, SPEC-401 Nr. 2, SPEC-388 Nr. 1 b), SPEC-404 Nr. 3, ARC-086 und die Sicht samt Pflichtverträgen; die übrigen Aufrufer erreicht es über SPEC-348 Nr. 11 |
| Trigger | beobachtbar: CR zu g), neue Art, Formwechsel der Kennung eines Stands |
| Decken-Regel in `f000c7727` | keine ADR-, Slice- oder Wellenkennung in `spec/`; k) (2) nennt die Ablösung ohne Kennung |
| Wiederkehrende Klassen | „Aufrufer, der den Vertrag nicht ruft“ in l) und Sicht geschlossen, in der Fitness Function der ADR offen (A-2); „Quantor weiter als seine Grundmenge“ in SPEC-486 Nr. 5 geschlossen; Mandantenfall unverändert ohne Befund |

**Verdikt der Nachschau:** Der Merge bleibt blockiert, allein wegen B-1. Das endet mit der Annahme von
[ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) und dem Satz zu k) (2) danach.
[ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) ist noch nicht vorlagefähig:
A-1 widerspricht dem gerade geschriebenen l). Nach der Angleichung von Nr. 3 und, nicht blockierend, der Liste der
Aufrufer in der Fitness Function (A-2) ist sie vorlagefähig. Nach dieser Runde wird nichts mehr korrigiert, was
dieser Bericht prüft; Neues gehört in einen Folge-Slice.

## Nachschau 2026-12-19, nach Annahme von ADR-0128

**Gegenstand:** Commit `b5dac1cd0` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show`:
Sätze der angenommenen
[ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md)
in `spec/specification.md`, `spec/architecture.md`, Plan slice-558 (F29, Satztabelle, §6) und slice-530; dazu die
ADR selbst nach `f599a1d6f` und `4a3fb582a`. Gelesen gegen die gleichzeitig geschriebenen Sätze zu
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`fd5f7a0d4`) und gegen
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md).
Eine Runde, gleicher Skill, gleiches Modell. Die fehlende Angabe `exemptAt` in der
Typzeile `ActorRecord` zieht der Architect nach; sie ist hier kein Befund.

| ID | Ausgang | Beleg |
|---|---|---|
| B-1 | geschlossen | k) (2) prüft allein den Stand aus `packageId` und `version`; „Andere Stände desselben Pakets gehen nicht ein“. Die Lesart über jeden Stand ist entfallen, b) setzt `version` an der Aktivierung, und die Verweisform in Nr. 9 und SPEC-348 Nr. 4 trägt sie. „Boundary (Aktivierung eines Regelpakets)“ in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) gilt damit wörtlich; der Fall in slice-530 ist umgedreht und rot unter „Bedingung über jeden Stand“ und „allein der jüngste Stand“. |
| B-3 | geschlossen | k) (4): Ist ein Modul komponiert, das eine Art setzt, ist ihre Umsetzung Pflicht, sonst `PORT_NOT_CONFIGURED`; `false` bleibt allein für fehlenden Bezug, fehlende Angabe und nicht komponiertes Modul. Fall mit roter Mutation „fehlende Umsetzung ergibt `false`“ in slice-530. |
| A-1 | geschlossen | [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 3 lässt jetzt die Auswahl f), h) und j) anwenden, wie l). |
| A-2 | geschlossen | Die Fitness Function der ADR und die Matrix in slice-530 führen jeden Aufrufer aus l). |
| A-3 | geschlossen | Die Aufzählung über der Vertragstabelle der Sicht nennt SPEC-402 Nr. 9 k) (`OnlyByCondition`). |

**Ohne Befund geprüft:**

| Bereich | Ergebnis |
|---|---|
| Treue zu [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 1 bis 4 | Verweisform mit `version`, Bedingung allein am Stand mit `version` nach SPEC-041 g) (3), ohne `version` fehlende Angabe und damit fail-closed; Pflicht beim Start; Auswahl mit Weg und f), h), j), jeder Aufrufer genannt, auch `MutationGuard`; Kodierung von `OWN_ASSIGNMENT` und `TARGET_CHANGE` unverändert |
| `Schärft:`-Feld gegen die bewegten Stellen | SPEC-402 Nr. 9 (Verweisform, b), k), l)), SPEC-348 Nr. 4 und 11, SPEC-388 Nr. 1 b), SPEC-404 Nr. 3, Sicht samt Pflichtverträgen — jede liegt im Feld |
| Weitere Stellen mit der Verweisform | keine zweite Kodierung von `onlyBy` in Spezifikation oder Sicht; ARC-086 bleibt gültig |
| Gegen [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`fd5f7a0d4`) | gelesene Stände tragen `onlyBy` unverändert weiter (Nr. 9 d)), also mit `version`; SPEC-309 Nr. 3 k) prüft h) und j) mit der Vereinigung, beide nach l) ausgewählt; SPEC-388 Nr. 1 b) und SPEC-401 Nr. 2 bis 4 ohne Widerspruch zur Auswahl |
| Gegen [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | die Handelnden beim Löschen berühren `onlyBy` und die Auswahl nicht |
| Pflichtverträge an anderer Stelle | SPEC-440 Nr. 6 g) zählt nicht abschließend auf; kein Widerspruch zu k) (4) |
| Decken-Regel in `b5dac1cd0` | keine ADR-, Slice- oder Wellenkennung in `spec/`, kein Commit-Hash |
| Wiederkehrende Klassen | Aufrufer, Ausnahme an der allgemeinen Regel, Quantor und Mandantenfall ohne neuen Fund |

**Verdikt dieser Nachschau:** Der Merge ist nicht mehr blockiert. B-1 und B-3 sind geschlossen, A-1 bis A-3 ebenso;
neue Findings gibt es nicht. Offen aus diesem Bericht bleiben allein INFO B-8 beim Planner und die angekündigte
Ergänzung von `exemptAt` in `ActorRecord`.
