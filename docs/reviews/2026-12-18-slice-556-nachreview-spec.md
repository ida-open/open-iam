# Review-Report: slice-556 (Nachreview Spec-Commit) — 2026-12-18

**Review-Art:** Plan und Code — Nachreview des Spec-Commits nach der Nachschau gegen Lastenheft,
[ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md), ungeänderte Stellen der
Spezifikation und die Decken-Regel; dazu der Fall, die Mutationsproben und der Ausgang von N-1 und N-2 der Nachschau.

**Gegenstand:** Zweig `slice-556`, Stand `228bb066b`: `71d3cc963` (Spezifikation und Plan), `b3a3a599a` (Fall P7t),
`593af9061` (Mutationsproben), `228bb066b` (Stempel und Matrix).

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

**Eingangs-Kontext:**

- Nachschau `docs/reviews/2026-12-18-slice-556-nachschau.md` (N-1, N-2, N-3)
- slice-556 am Stand `228bb066b`: §3 Zellen P3m, P3r, P7t, P7n, Satztabelle, Mutationsproben, §6
- [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) (Accepted), Entscheidung
  Nr. 1 bis 5 und Alternativen
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Wirkungsbereich,
  Mandant, b), c), Akzeptanzkriterien zum Schlüsselwechsel) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)
- Spezifikation: `SPEC-235` Nr. 1 bis 7, `SPEC-237` Nr. 2 bis 5, `SPEC-238` Nr. 1, `SPEC-385` Nr. 4 und 4 a), Nr. 11,
  `SPEC-386` Nr. 4 a) und 5, `SPEC-388` Nr. 1 a) und b), `SPEC-440` Nr. 5 j) und k)
- Code, lesend: `MutationModelComparison` (`pseudonym`, `pending`, `advantage`), `MutationConditionReader`
  (`pseudonyms`, `residual`), `PseudonymEquality`, `GuardWorld`; Test `PseudonymOwnAdvantageTest`
- slice-317 (Ziel, Schreibweg vor der Prüfung)
- `AGENTS.md` (Hard Rules §3.4, §3.5, §3.7, §3.8)

Mutationen sind nicht nachgefahren; sie sind gegen Code und Fall gelesen.

---

## Prüfung des Spec-Satzes

| Prüfung | Ergebnis |
|---|---|
| Richtigkeit | Richtig. Offen muss ein Vergleich nachher sein, wenn er vor dem Commit nicht bestimmbar ist und nach dem Commit bestimmt wird; das trifft auf einen `D1`-Wert ohne `afterEqualityForms` zu, dessen Formen erst der Commit schreibt. Ein `T1`-Wert hat keine Gleichheitsformen (`SPEC-235` Nr. 7), die Policy vergleicht ihn nach dem Commit allein über die Form (`SPEC-385` Nr. 4 a)), und diese Form steht schon in `after`. Der Vergleich vorher und nachher liefert damit dasselbe Ergebnis wie die Policy nach dem Commit; ein Vorteil, den er übersieht, entsteht auch danach nicht |
| [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich | Kein Widerspruch. „Für sie ist der Wert vorhanden und unbekannt“ gilt der Policy des Ports; die Prüfung auf eigene Vorteile nimmt [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 4 ausdrücklich aus. Die `T1`-Form stand schon vor `71d3cc963` in `after`; der Satz gibt dem Vergleich keine neue Form |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) | Kein Widerspruch; eine Änderung zu eigenen Gunsten über einen `T1`-Wert wird abgewiesen (P7t (i)) |
| [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 2 und 4 | Kein Widerspruch. Nr. 2: rückführbare Formen genau bei gleicher Form gleich. Nr. 4 spricht von stabilen Werten („je gesetztem stabilem Wert“); „neben einem offenen Teil ist der Vergleich offen“ bleibt im Satz danach erhalten („Steht ein pseudonymisierter Wert in `eq` oder `ne` neben einem offenen Teil“) |
| Mandantentrennung | Gewahrt. Der Suchschlüssel enthält `tenantId`, `typeId` und `attributeId` (`SPEC-237` Nr. 2 und 4); ein Token wird allein im selben Kontext wiederverwendet. Verglichen werden nur Werte desselben Attributs (`SPEC-238` Nr. 1, Abweisung bei der Veröffentlichung), und die Sicht liest allein den Mandanten der Anfrage (`SPEC-385` Nr. 11). Eine gleiche `T1`-Form in einem anderen Kontext erreicht den Vergleich nicht |
| `T1` neben `D1` | Unbekannt nach `SPEC-385` Nr. 4 a), vor und nach dem Commit gleich; ein Attribut trägt nur eine Art (`SPEC-235` Nr. 1), ein Wechsel der Deklaration ist keine Funktion ([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b)). Kein fail-open |
| `T1` neben Klartext | Ein Vergleich mit einem Text-Literal wird bei der Veröffentlichung abgewiesen (`SPEC-238` Nr. 1). Ein Wert ohne Form in `after` ist durch `SPEC-235` Nr. 3 ausgeschlossen; Rest INFO R-3 |
| Vernichteter Schlüssel, Rotation | Kein fail-open. Ist kein Schlüssel der Suchschlüssel eines Eintrags mehr lesbar, erhält derselbe Klartext ein neues Token; der Vergleich nachher nennt ihn ungleich, die Policy nach dem Commit ebenso. Gegenüber den Pseudonymen eines vernichteten Schlüssels gilt die Gleichheit nach [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) nicht mehr. Rest INFO R-4 |
| Ungeänderte Stellen | `SPEC-385` Nr. 4 a) („bestimmt, wenn beide aus Objekten der Lesesicht stammen“) schärft `SPEC-386` Nr. 4 a) für das Nachherbild schon vorher; `SPEC-388` Nr. 1 b) nennt für ein gesetztes `T1`-Attribut weiter die leere Liste, die der `T1`-Vergleich nicht liest; `SPEC-440` Nr. 5 pseudonymisiert in j) vor der Prüfung in k). Kein Widerspruch |
| Decken-Regel | Gewahrt. Der Diff von `spec/` nennt allein `SPEC-*`, die Historienzeile keine ADR, keinen Slice, keine Welle, keinen Commit. Lastenheft und ADR sind in `71d3cc963` nicht geändert |
| Zusage ohne Prüfform | Keine. P7t |

## Prüfung des Falls P7t

| Prüfung | Ergebnis |
|---|---|
| Hält der Fall den Satz | Ja. `alias` wird im Snapshot `TOKENIZED`, `afterEqualityForms` nennt ihn nicht. (i) Vorher `T1.other` gegen `T1.own` ungleich, nachher `T1.own` gegen `T1.own` gleich: Erlaubnis nachher sicher, vorher nicht, `OWN_ADVANTAGE_REJECTED`. (ii) Nachher `T1.third` bestimmt ungleich, beide Seiten falsch, kein Vorteil. Das Orakel folgt aus `SPEC-386` Nr. 4 a) und `SPEC-385` Nr. 4 a), nicht aus dem Laufbericht |
| Vorbedingung erreichbar | Ja. Derselbe Klartext im selben Kontext ergibt nach `SPEC-237` Nr. 4 dieselbe `T1`-Form; das Vorherbild `other` stimmt mit dem Zustand der Welt überein |
| Beide Stände belegt | Ja. Ohne (ii) bliebe die Mutation „auch `T1` offen“ grün, ohne (i) die Mutation „`T1` unbekannt“ |
| Mutationen | Plausibel. `D1.`-Glied in `pending` entfernt: (ii) nachher offen, Erlaubnis möglich, vorher nicht sicher, abgewiesen statt `allowed`, rot. `T1` neben `T1` unbekannt: (i) Erlaubnis nachher nicht möglich, `allowed` statt abgewiesen, rot. Laut Plan im Wegwerfbaum aus `git archive` des Falls gelaufen |
| KDoc | Stimmt mit der Stelle überein (AGENTS.md §3.7) |
| Tag | `@spec SPEC-386 Nr. 4 a)`; Rest INFO R-2 |
| Stempel und Matrix (`228bb066b`) | Allein Stempel und eine Matrixzeile (`SPEC-386` 223 → 224), im Commit nach dem Lauf (AGENTS.md §3.8) |

## Ausgang N-1 und N-2 der Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| N-1 | geschlossen | Reichweite auf `DETERMINISTIC` eingeschränkt in `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 1 b); `T1` bestimmt über die Form; Fall P7t mit beiden Ständen und rotem `D1.`-Glied |
| N-2 | teilweise | Die zitierten Stellen (P3m, Erwartung von P3r, zwei Zeilen der Satztabelle, §6) nennen den Ist-Stand. Dieselbe Klasse steht an weiteren Stellen desselben Plans: R-1 |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | LOW | Die Klasse aus N-2 ist nur an den dort zitierten Stellen behoben: Die Satztabelle nennt für `SPEC-385` Nr. 4 a) „`ExpressionValues` macht heute jeden pseudonymisierten Wert … unbestimmt: ändert sich“ und für `SPEC-386` Nr. 4 a) „`MutationCondition.evaluate` macht heute …: ändert sich“, und die Mutationsspalte von P3r führt `PlainView` als „(heutiger Code)“; keines davon ist seit dem Bau der Stand. Die Klasse wiederholt sich nach der Nachschau; verlangt ist ihre vollständige Abdeckung im Plan, keine weitere Einzelkorrektur. | AGENTS.md §3.7 (Zustandsfelder) | slice-556 §3 · „macht heute jeden pseudonymisierten Wert außer unter“ | nein | Plan nennt Stand, den der Code nicht mehr hat |
| R-2 | INFO | Die Satztabelle ordnet P7t `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 1 b) zu; der Tag des Falls nennt allein `SPEC-386` Nr. 4 a). Der neue Satz in `SPEC-388` Nr. 1 b) erscheint in der Matrix nicht über P7t. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | `PseudonymOwnAdvantageTest.kt` · „@spec SPEC-386 Nr. 4 a) gesetzter `TOKENIZED`-Wert“ | ja — `make spec-abdeckung` | — |
| R-3 | INFO | Der Satz setzt voraus, dass `after` für ein `TOKENIZED`-Attribut eine Form trägt; das sagen `SPEC-235` Nr. 3 (Wert in `ObjectInstance.properties` ist `PseudonymizedValue`) und für die Objektports `SPEC-440` Nr. 5 j) vor k). `SPEC-235` Nr. 4 nennt die Pseudonymisierung vor der Prüfung ausdrücklich nur für `DETERMINISTIC`; slice-317 nennt sie im Ziel für den Writer allgemein. Der Code entscheidet „offen“ an der Form (`D1.`), die Spezifikation an der Deklaration; unter `SPEC-235` Nr. 3 ist das gleichwertig. | `SPEC-235` Nr. 3 und 4 | `spec/specification.md` · „Nachher vergleicht das Framework ihn über seine Form in `after`“ | nein | — |
| R-4 | INFO | „die bei gleichem Klartext im selben Kontext gleich ist“ gilt, solange ein Schlüssel der Suchschlüssel des Eintrags lesbar ist (`SPEC-237` Nr. 4); danach erhält derselbe Klartext ein neues Token. Der Vergleich nennt dann ungleich, die Policy nach dem Commit ebenso; kein Vorteil geht durch. | `SPEC-237` Nr. 4; [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) | `spec/specification.md` · „die bei gleichem Klartext im selben Kontext gleich ist“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` Diff von `71d3cc963` gegen Lastenheft, [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) und ungeänderte Stellen | geprüft, ohne Befund; Rest R-3, R-4 |
| Decken-Regel in `spec/`, auch Historie | geprüft, ohne Befund |
| `spec/lastenheft.md`, `docs/plan/adr/` | im Gegenstand nicht geändert, geprüft |
| `PseudonymOwnAdvantageTest` P7t gegen `MutationModelComparison`, `MutationConditionReader`, `PseudonymEquality` | geprüft, ohne Befund; Rest R-2 |
| Mutationsproben zu P7t | geprüft, ohne Befund |
| slice-556 Plan im Diff (`71d3cc963`, `593af9061`) | geprüft; R-1 |
| Stempel und Matrix `228bb066b` (AGENTS.md §3.8) | geprüft, ohne Befund |
| Kommentare im Diff (AGENTS.md §3.7) | geprüft, ohne Befund |
| Suppression im Diff | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Plan nennt Stand, den der Code nicht mehr hat (zweites Auftreten, nach N-2 der
Nachschau)

## Verdikt

**Merge-blockierend:** nein. Der Spec-Satz ist richtig und fail-closed: Er widerspricht weder Lastenheft noch
[ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
hält die Decken-Regel ein und hat mit P7t einen Fall, der beide Stände belegt und unter beiden Mutationen rot wird.
Die Mandantentrennung bleibt gewahrt; `T1` neben `D1`, ein vernichteter Schlüssel und Rotation öffnen keinen Weg, auf
dem ein Vorteil durchgeht. N-1 ist geschlossen, N-2 teilweise.

**Übergabe:** R-1 an den Implementer oder die Closure §7: die Klasse im ganzen Plan abdecken. R-2 bis R-4 ohne Aktion.
Die Klasse geht in die Closure §7.
