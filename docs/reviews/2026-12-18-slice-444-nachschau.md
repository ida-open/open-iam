# Review-Report: slice-444 (Nachschau) — 2026-12-18

**Review-Art:** Code, Nachschau. Geprüft wird gegen den Plan (§3 Nr. 10 und 11, „Umsetzung je Nummer“, „Mutationen“,
„Fall → Ziel“), die Spezifikation am Stand des Zweigs, die ADRs und die Hard Rules, nicht gegen die DoD. Dies ist die
einzige Nachschau des Slice.

**Gegenstand:** Zweig `slice-444`, Diff `3ad57d854..5172f4e8d`. Er enthält den Spec-Commit `928f588fe`, den der
Architect nach dem Review geschrieben hat (`SPEC-401` Nr. 3 c)), dazu `9b14a748f` (Fälle), `be0b052ff` (Plan) und
`5172f4e8d` (Stempel, Matrix). Geprüft ist der Spec-Commit `928f588fe`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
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

- slice-444 (Plan am Stand `5172f4e8d`, Kopf, DoD, §3)
- Vorberichte: `docs/reviews/2026-12-18-slice-444-code.md` (F-1 bis F-3),
  `docs/reviews/2026-12-18-slice-444-verifikation.md` (F-1, F-2)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (alle Absätze und Kriterien)
- Spezifikation: `SPEC-386` Nr. 6; `SPEC-401` Nr. 3 c) und e); `SPEC-441` Nr. 2 c) bis e); `SPEC-445`;
  `SPEC-462` Nr. 6 e) und Nr. 7
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5
- Code am Stand `5172f4e8d`: `ProcessKernel` (`step`, `applyWithRights`, `finishStepFailure`, `fail`, `retrying`,
  `Conflicts`), `ProcessCommandStep.checkMode`, `ProcessWorker.loop`, `ProcessKernelFixture`
- `AGENTS.md` (Hard Rules §3.3, §3.7, §3.8)

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Schema-Regel:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | Nach dem neuen Satz endet die Ausführung, die einen Wechsel über die Grenze verlangt, „mit `CONFLICT`“. `SPEC-441` Nr. 2 e) nennt als Ergebnis erschöpfter Wiederholungen `PERSISTENCE_UNAVAILABLE`. Die Folge ist gleich, denn nach `SPEC-401` Nr. 3 e) ist beides ein gescheiterter Versuch. Auch der Kern behandelt `TransactionFailed(CONFLICT)` wie die erschöpften Konflikte aus `retrying`. | `SPEC-441` Nr. 2 e), `SPEC-401` Nr. 3 e) | `spec/specification.md` · „endet die Ausführung ohne Wirkung mit `CONFLICT`“ | nein | Zwei Namen für das Ende erschöpfter Wiederholungen |
| F-2 | INFO | Die Zeile von `SPEC-445` beschreibt `TRANSACTION_MAX_ATTEMPTS` weiter allein als „Höchstzahl der Ausführungen eines Transaktionsskripts bei `CONFLICT`“. Seit dem neuen Satz in `SPEC-401` Nr. 3 c) begrenzt der Wert auch die Sperrwechsel. In der Tabelle steht diese zweite Verwendung nicht. | `SPEC-445`, Skill §Spec-Review „Vollständige Zuordnung“ | `spec/specification.md` · „Höchstzahl der Ausführungen eines Transaktionsskripts bei `CONFLICT`“ | nein | Zweite Verwendung einer Konstante nicht in ihrer Zeile |
| F-3 | INFO | Im neuen Fall löst allein die Sperrwahl die Wechsel aus (`checkMode`). Der Satz zählt Wechsel „gleich ob eine Wiederholung oder das Ergebnis des Schritts sie auslöst“. Keinen Fall gibt es für Wechsel, die eine gefundene Aufzeichnung auslöst. Der Code fängt beide Auslöser an derselben `catch`-Stelle, eine Mutation müsste sie erst trennen. | `SPEC-401` Nr. 3 c), Skill „Tragende Stelle ohne Fall“ | `ProcessKernelTest.kt` · „Die Sperrwahl verlangt abwechselnd `ADVANCE` und `SHARED`“ | nein | Ein Auslöser einer Grenze nur strukturell gehalten |
| F-4 | INFO | Laut KDoc der Worker-Fälle „ruft der Worker das Entfernen nach dem Abstand erneut“. Geprüft wird eine Obergrenze: in zwanzig Durchläufen weniger als zehn Aufrufe, insgesamt mindestens zwei. Ruft ein Worker das Entfernen jeden dritten Durchlauf, bleibt der Fall grün. Das KDoc des Helfers nennt die Prüfung genau. Den Fehler aus Review F-1 (ein Aufruf je Durchlauf) fängt der Fall. | `SPEC-462` Nr. 6 e), AGENTS.md §3.7 | `ProcessWorkerTest.kt` · „und der Worker ruft das Entfernen nach dem Abstand erneut“ | ja — Mutation „Entfernen jeden dritten Durchlauf“ | Abstand über Obergrenze statt Zeit belegt |

## Ausgang der Vorbefunde

| Vorbefund | Ausgang |
|---|---|
| Code F-1 (MEDIUM, Abstand des Entfernens ungeprüft) | **geschlossen.** `keepsWorkingAfterFailure` zählt das Entfernen in den ersten 20 Durchläufen und verlangt 1 bis 9 Aufrufe. Scheitert das Entfernen, meldet die Prozessarbeit dort weitere Arbeit, und der Worker schläft nicht. Scheitert die Prozessarbeit, schläft er je Durchlauf 10 ms, zusammen etwa 0,2 s. Unter beiden Plan-Mutationen kommt das Entfernen in jedem Durchlauf: Der Zähler steht auf 20, und der Fall wird rot. Rand: F-4. |
| Code F-2 (MEDIUM) und Verifikation F-1 (MEDIUM): Ist ohne Festlegung | **geschlossen.** `SPEC-401` Nr. 3 c) nennt den Rückwechsel und die Grenze. Das KDoc des dritten Falls nennt kein Ist mehr, und der neue Fall prüft die Grenze. Durchgerechnet für 5: Der Schritt beginnt mit `SHARED`. Die Aufrufe 1 bis 5 der Sperrwahl lösen die Wechsel 1 bis 5 aus, und jeder beginnt neu. Aufruf 6 verlangt einen sechsten Wechsel, und `++changes > 5` wirft `CONFLICT`. `finishStepFailure` zählt einen Versuch (`step_attempts` 1, `RETRY`), ohne Handler und ohne Rechtestand. So sagt es der Satz: „Höchstens … Wechsel beginnen neu“, der nächste ist ein gescheiterter Versuch. |
| Code F-3 (INFO, Rest ohne Form) | **beantwortet.** Unter „Fall → Ziel“ steht, warum „Ziel hält alles“ bleibt. |
| Verifikation F-2 (LOW, Mutation Nr. 8 ohne Beleg) | **geschlossen.** Die Tabelle „Mutationen“ nennt den Implementer-Lauf und M-8 der Verifikation. |

## Eigene Mutation

Lauf in einer Wegwerfkopie des Stands `5172f4e8d`: `:blf-process:test --tests ProcessKernelTest` unter `systemd-run`
(6G). Die Mutation in `applyWithRights` wirft nach der Grenze `StepSourceFailure(BlfException(POLICY_UNAVAILABLE))`
statt `CONFLICT`. Der Schritt endet dann ohne gezählten Versuch und bliebe ohne Höchstzahl offen. Der Plan führt diese
Mutation nicht. **Rot:** 28 Fälle, davon scheitert einer, „nach transactionAttempts Wechseln der Sperre endet der
Schritt als Konflikt mit gezaehltem Versuch“. Er scheitert an `step_attempts` (erwartet 1). Die Kopie ist gelöscht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spec-Commit `928f588fe` gegen [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse): Wiederanlauf, idempotente Verarbeitung, Boundary „kein doppelter fachlicher Effekt“. An der Grenze endet die Ausführung ohne Wirkung, als Versuch nach `retryPolicy`. Der Satz erweitert nichts, er schließt einen unbegrenzten Neubeginn aus. Keine neue Zusage ohne Lastenheft. | geprüft, ohne Befund |
| `928f588fe` gegen `SPEC-386` Nr. 6 und [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5: Der Rückwechsel folgt aus „als erste Anweisung“ und aus der Sperrreihenfolge, denn eine spätere Erhöhung gibt es nicht. Der Wechsel von erhöhend auf geteilt nach dem Befehlsergebnis folgt aus „jede andere ändernde Transaktion … geteilt“. | geprüft, ohne Befund |
| `928f588fe` gegen `SPEC-441` Nr. 2 e) und `SPEC-445`: Ein Neubeginn zählt nicht gegen die Konflikte. Das Budget bleibt über alle Neubeginne geteilt (`Conflicts`). Rand: F-1, F-2. | geprüft (F-1, F-2) |
| Decken-Regel in Satz und Historienzeile von `928f588fe`: keine ADR, kein Slice, keine Welle, kein Commit. | geprüft, ohne Befund |
| Code gegen den Satz: `applyWithRights` zählt `changes` je Aufruf von `step`, also je Ausführung, für beide Auslöser an einer `catch`-Stelle. `finishStepFailure` zählt `TransactionFailed(CONFLICT)` als Versuch. Der Hauptcode ist unverändert, wie §3 Nr. 11 sagt. | geprüft, ohne Befund |
| `ProcessWorkerTest` auf Flakiness: Der Test nutzt keine Wanduhr. Ohne Fehler im Worker wird er erst rot, wenn 20 Durchläufe länger als 9 s dauern, also erst knapp vor der Grenze von 10 s. Die Zähler schreibt allein der Worker-Faden, gelesen werden sie nach `close` (`join`). | geprüft, ohne Befund |
| Tags gegen Rümpfe: der neue Fall mit `SPEC-401 Nr. 3 c)` und `SPEC-462 Nr. 7` (gezählter Versuch, `RETRY`), die drei Worker-Fälle mit `SPEC-462 Nr. 6 e)`. Rand: F-3, F-4. | geprüft (F-3, F-4) |
| KDocs nach AGENTS.md §3.7: kein Ist neben der Festlegung, kein Konjunktiv, kein abwesender Text. Der Hinweis des dritten Falls auf den neuen ist eine Kopplung. | geprüft, ohne Befund |
| Plan: Der Kopf nennt `SPEC-462` Nr. 7 und `SPEC-445`, Nr. 11 nennt die Schärfung. DoD und „Mutationen“ führen Nr. 8, 10 und 11 übereinstimmend. Nach dem Rechenweg oben ist jede Mutation der Tabelle rot. | geprüft, ohne Befund |
| Stempel und Matrix (`5172f4e8d`): eigener Commit nach dem Lauf. Die Zählungen `SPEC-401` +1 und `SPEC-462` +1 passen zum neuen Fall (AGENTS.md §3.8). | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Zwei Namen für das Ende erschöpfter Wiederholungen · Zweite Verwendung einer
Konstante nicht in ihrer Zeile · Ein Auslöser einer Grenze nur strukturell gehalten · Abstand über Obergrenze statt
Zeit belegt

## Verdikt

**Merge-blockierend:** nein. Die beiden MEDIUM des Code-Reviews und das MEDIUM der Verifikation sind geschlossen. Der
Spec-Commit `928f588fe` widerspricht weder Lastenheft noch ADR und hält die Decken-Regel. Die vier INFO verlangen im
Slice keine Aktion. F-2 kann der Architect aufnehmen, wenn er `SPEC-445` das nächste Mal berührt.

**Übergabe:** an den Verifier. Die Finding-Klassen gehen in die Closure §7.
