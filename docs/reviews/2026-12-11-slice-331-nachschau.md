# Review-Report: slice-331 — 2026-12-11 (Nachschau)

**Review-Art:** Code, Nachschau zum Code-Review desselben Tages

**Gegenstand:** slice-331 · `git diff a81e60b84..cccb066ac`, Commits `4c5c8faf1`, `71fc43c09`, `716118d53` (Stempel)
und `cccb066ac` (slice-391 und `wave-004-kern`)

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

- Code-Review `docs/reviews/2026-12-11-slice-331-code.md`, Findings F-1 bis F-5, und sein Verdikt (Bedingung für F-1:
  ein Träger in `open/`, der L3, L5, L7 und W10 je mit Fall und Mutation führt).
- slice-331 §3 (Matrix, Mutationstabelle mit Runde 3) und §6; slice-391 §1 bis §6 und §8; slice-364, slice-375 und
  slice-377 je §1; `wave-004-kern` §4 und §5; Roadmap (Regel zu `wave-011-testabdeckung`).
- `SPEC-186` Nr. 1 bis 7, `SPEC-460` Nr. 3 bis 11, `SPEC-385` Nr. 3 bis 6, `SPEC-386` Nr. 1 bis 5, `SPEC-388` Nr. 1
  und 1 a), `SPEC-340` Nr. 7, `SPEC-384` Nr. 2 d).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); AGENTS.md §3.7, §3.9, §6; Reviewer-Skill
  MEDIUM „Tragende Stelle ohne Fall“ und „Kommentar sagt mehr als der Code“; Repo-Regel des Reviewer-Typs zu Befunden
  derselben Klasse in der Nachschau (seit slice-330).
- Hauptcode gelesen, nicht im Diff: `MutationCondition.kt`, `ModelEvaluation.kt`, `MutationModelComparison.kt`,
  `ModelRightsChangeGuard.kt` in `blf-policy`; `ScopeViolation` in `blf-api`.
- Eigener Lauf: Mutation M30 (`if (before == after) continue` in `MutationModelComparison.changedPathRoots` entfernt)
  in einer Wegwerfkopie von `cccb066ac` neben dem Repo, `:blf-policy:test` mit `ChangeKindGuardTest`, begrenzt auf
  6 GB. Ergebnis: 13 Fälle, einer rot, „gleiche Menge der Enden kostet unabhaengig von der Zahl der Dokumente gleich
  viel“ (A12); A13 grün. Die Kopie ist danach entfernt. M37, M38 und M39 sind nicht nachgefahren.

---

## Ausgang je Finding des Code-Reviews

| ID | Kategorie | Ausgang | Beleg |
|---|---|---|---|
| F-1 | HIGH | Bedingung erfüllt; Klasse nicht vollständig abgedeckt (N-2) | slice-391 liegt in `open/` und führt L3 (B1 bis B4, B8; K1, K2, K4), L5 (B5; K5), L7 (B7; K7) und W10 (E1; K9) je mit Zelle und Mutation, P2c als Fall durch `check` und den Closure-Trigger „unter K1 rot“. Bedrohung mit Ausgang *offen* in §1, Vorrang in `wave-004-kern` §4 und §5, Start-Trigger und Rückführungen in §4. Die Zustandsmatrix trägt in zwei Zellen eine Erwartung, die nicht aus dem Wortlaut folgt (N-1). |
| F-2 | MEDIUM | geschlossen | A12 hält `SPEC-386` Nr. 4 d) für gleiche Enden, A13 Nr. 4 d) und f) für den geänderten Wert und die Vorprüfung. M30 vom Reviewer nachgefahren: A12 rot. §6 führt M30 nicht mehr als offen; die Mutationstabelle führt M30 und M37 bis M39 mit rotem Fall. Die übrigen grünen Proben sind belegt: M13 (Roadmap `wave-005-iam`), M28 (slice-391 Frage 3), R6 und R9 (Äquivalenz). |
| F-3 | MEDIUM | geschlossen bis auf N-4 | Alle Spec-Anker im Diff des Slice gegen `spec/specification.md` gelesen: jede genannte Nummer existiert. `SPEC-460` Nr. 7, 8 und 10 c) tragen Zahlenwert, Codepunkte und `exists` über die leere Liste; `SPEC-186` Nr. 3 und 7 tragen die Operatoren der Bedingung; A10 mit Nr. 4 e) trägt die neu angelegte Identität. Rest: N-4. |
| F-4 | INFO | geschlossen | slice-331 §6 nennt die Grenze über `SPEC-402` Nr. 9 c); Träger von M28 und der Ausnahme des Adapters ist slice-391 (Fragen 2 und 3, Zellen E4, E5, Mutationen K10, K11). |
| F-5 | INFO | teilweise geschlossen (N-3) | W5 und W6 führen „ohne Kennungen“ in Matrix und KDoc; `withoutIds` prüft den Text jeder Ausnahme in beiden Fällen auf die Mandantenkennungen und auf die Form einer UUID. Die Kennungen der Handelnden prüft der Fall nicht. |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Matrix von slice-391 heißt „aus dem Wortlaut“, zwei Zellen setzen eine Erwartung, die er nicht trägt. B3 führt pseudonymisierte Werte als unbestimmt und erwartet in `exists` und `isNull` unbekannt; `SPEC-340` Nr. 7 nennt allein unbestimmte berechnete Attribute, und `SPEC-186` Nr. 5 lässt `exists`, `isNull` und `eq` auf pseudonymisierten Attributen zu. Das ist das Ist beider Auswertungen (`PseudonymizedValue` wird `UndeterminedValue`). B6 vergleicht `eq(call.x, 1)` mit `eq(call.x, 1.0)`. Nach `SPEC-460` Nr. 3 b) und `SPEC-384` Nr. 2 d) gibt es keine Quelle `call.*` mit Zahl, das Modell lädt die Zelle nicht. Ob der Restausdruck den Typ nach der Umwandlung `INTEGER` nach `DECIMAL` (`SPEC-460` Nr. 5) trägt, sagt `SPEC-386` Nr. 4 a) nicht, und keine Architect-Frage stellt das. K6 hängt allein an B6. Folge: Der Implementer fixiert in B3 das Ist als Erwartung, oder er baut für B6 eine Welt, die das Modell abweist. Dann bleibt K6 ohne roten Fall. | `SPEC-340` Nr. 7; `SPEC-186` Nr. 5; `SPEC-386` Nr. 4 a); `SPEC-460` Nr. 3 b) und 5; AGENTS.md §3.9; Prüfung „Geschlossene Soll-Mengen stammen aus der führenden Festlegung“ | slice-391 §3 · `` (U: `SPEC-340` Nr. 7, auch pseudonymisiert) ``; · `` Verbot mit `eq(call.x, 1)` vorher und `eq(call.x, 1.0)` nachher `` | nein — Lesen gegen `spec/specification.md` | Erwartung einer Zelle nicht aus dem Wortlaut abgeleitet |
| N-2 | MEDIUM | Gleiche Klasse wie F-1 („Auswertung der Ausdrücke im Änderungsvergleich“). Die Abdeckung nach dieser Nachschau ist unvollständig: slice-364 (Operatoren, Typen, pseudonymisierte Attribute) und slice-375 (Lesart „außerhalb von `exists` …“, Grenze von 38 Stellen für gelesene Werte) ändern nach slice-391 allein `ModelEvaluation` und nennen `MutationConditionReader` nicht. slice-391 §6 sagt „ihre Pläne nennen das beim Start“, sie tun es nicht; und das gilt dort nur bei Mitbenutzung nach Frage 1. Frage 1 entscheidet zudem `checkDigits` im Vergleich, die Abgrenzung zu slice-375 nennt nur dessen erste Frage. Fällt Frage 1 gegen die Mitbenutzung aus, weicht der Vergleich nach slice-364 wieder von der Entscheidung ab: ein angenommener Operator ergibt `POLICY_UNAVAILABLE`, ein pseudonymisiertes Attribut unter `exists` ergibt eine andere Erwartung. Kein Träger hält das. | Code-Review F-1; slice-391 DoD „Reader und `decide` … denselben Wert“; Repo-Regel des Reviewer-Typs (Klasse in der Nachschau) | slice-391 §6 · `ihre Pläne nennen das beim Start`; slice-391 §1 · `Keine Lesart von „außerhalb von`; slice-375 §1 · `Ob die Grenze von 38 Stellen` | nein — Lesen der Pläne | Auswertung der Ausdrücke im Änderungsvergleich |
| N-3 | MEDIUM | Gleiche Klasse wie F-5. Die KDocs von W5 und W6 sagen „ohne Kennungen“; `withoutIds` prüft allein `t1`, `t2` und Text in der Form einer UUID. Issuer und `principalId` der Handelnden (`https://idp.example`, `own`, `third`) prüft der Fall nicht. Eine Ausnahme wie „Ungültiges Prüfhandle für own“ bliebe in W5 grün. Die KDoc von `withoutIds` selbst („ohne Mandanten- und Objektkennung“) trifft den Code; die der Fälle sagt mehr. | AGENTS.md §3.7; `SPEC-388` Nr. 1 und 1 a); Reviewer-Skill MEDIUM „Kommentar sagt mehr als der Code“; Repo-Regel des Reviewer-Typs (Klasse in der Nachschau) | `RightsChangeGuardTest.kt` · `` `IllegalArgumentException` ohne Kennungen ab ``; · `` sind `ScopeViolation` ohne Kennungen, ohne Sperre `` | ja — eine Mutation von `require(handle is Handle) { "Ungültiges Prüfhandle" }` auf den `principalId` eines Eintrags bliebe unter `make test` grün | Teilsatz einer Zusage ohne Zelle |
| N-4 | LOW | Gleiche Klasse wie F-3. Fall und Zeile L5 sagen „Zeitpunkte … ordnen nach ihrem Wert“; keiner der genannten Anker trägt Zeitpunkte. `SPEC-460` Nr. 7 regelt Zahlen, Nr. 8 Text. | AGENTS.md §3.7 | `MutationConditionReaderTest.kt` · `L5: SPEC-460 Nr. 7 und`; slice-331 §3 · Zeile `L5` | nein | Spec-Anker zeigt auf fremde oder fehlende Nummer |
| N-5 | LOW | Die Aufzählung „Dateien seit fb2070f19“ entstand vor `cccb066ac` und nennt slice-391 und `wave-004-kern.md` nicht. Für die Durchstich-Pflicht ändert das nichts, beide sind Planungsdokumente. | AGENTS.md §6 (Beleg mit Commit nennt die geänderten Dateien) | slice-331 §3 · `Dateien seit fb2070f19: die drei Testdateien` | ja — `git diff --stat fb2070f19..HEAD` | Aufzählung geänderter Dateien unvollständig |
| N-6 | INFO | `wave-004-kern` sagt den Vorrang zweimal: in §4 ohne Bedingung („ist der nächste zu startende Slice“), in §5 mit Bedingung („sobald slice-331 … in `done/` liegt“). Bis zur Closure von slice-331 hält §4 damit jeden anderen Slice der Welle an. Zuständig: Planner. | Maintainability | `wave-004-kern` §4 · `**Vorrang:**`; §5 · `startet als nächster` | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ChangeKindGuardTest.kt` A12, A13 | Geprüft, ohne Befund. Die Szenarien bilden `SPEC-386` Nr. 4 d) (gleiche Menge der Enden über `identity_unit` einer fremden Identität) und Nr. 4 d), f) (geänderter Wert, Vorprüfung ohne Objektsuche) ab. Das Orakel ist die Gleichheit der kleinsten Grenze bei 1 und 20 Objekten, aus dem Wortlaut („gleich wie viele Objekte daran hängen“), nicht aus einem Lauf. Die Kennungen von `documents` kollidieren nicht mit den Konstanten der Fixture. |
| Mutationstabelle slice-331 §3 | Geprüft, ohne Befund außer dem Hinweis oben: Jede grüne Probe hat Fall, Äquivalenzbeleg oder Träger. Die Matrix hat 44 Zellen (42 + A12, A13). Die Klasse „Aufwand unabhängig von der Zahl der Objekte“ ist an den Zusagen der Matrix gelesen; `SPEC-386` Nr. 7 a) (Rollenänderung ohne Objektsuche) liegt außerhalb des Wegs über `ObjectCommandPort`. |
| `RightsChangeGuardTest.kt` W5, W6 | Geprüft: alle acht `assertThrows` auf `IllegalArgumentException` und `ScopeViolation` laufen durch `withoutIds`; Rest siehe N-3. Das Ist ist konform (`"Ungültiges Prüfhandle"`, `ScopeViolation` mit festem Text). |
| `MutationConditionReaderTest.kt` | Geprüft: Klassen-KDoc, L3, L5 (Text) mit `SPEC-460` Nr. 7, 8 und 10 c) richtig verankert; Rest siehe N-4. |
| slice-391 Herkunft und Glieder | Geprüft, ohne Befund: L3, L5, L7 und W10 je mit Spec-Stelle und Probe P1 bis P4; die Lesart von L3 deckt sich mit `SPEC-385` Nr. 4 und `SPEC-460` Nr. 10 b). Zellen B1, B2, B4, B5, B7, B8 und E1 bis E3 folgen dem Wortlaut. E3 folgt über `SPEC-460` Nr. 7 a) als Auswertungsfehler nach `SPEC-385` Nr. 6. |
| slice-391 Abgrenzung zu slice-377 | Geprüft, ohne Befund: Wege, Relationen und ihr Aufwand bleiben bei slice-377; B8 zählt Ausdrucksknoten, keine Beziehungen. |
| slice-391 Spec-Lücken | Geprüft, ohne Befund: M28 und die Ausnahme des Adapters gehen als Fragen 2 und 3 an den Architect. Die Festlegung steht in `SPEC-388` mit Historie ohne ADR-, Slice- oder Commit-Verweis (DoD); E4, E5, K10 und K11 warten auf sie. |
| slice-391 Bedrohung | Geprüft, ohne Befund: Ausgang *offen* mit Träger, Übergang zu *gemindert* über [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) benannt (`v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang). |
| slice-391 §8 Register | Geprüft, ohne Befund: alle zitierten `BEO-ALL/…` liegen unter `docs/plan/planning/observations/BEO-ALL/`. |
| `wave-004-kern` Start und Roadmap | Geprüft, ohne Befund außer N-6: Der Start-Trigger von slice-391 hängt an slice-331 in `done/`; die Roadmap-Regel zu `wave-011-testabdeckung` widerspricht dem nicht. |
| Commit-Messages `a81e60b84..cccb066ac` | Geprüft, ohne Befund: jede nennt slice-331 und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), keine Struktur-ID, kein Move. |
| Umfang des Diffs | Geprüft, ohne Befund: kein Hauptcode, keine Spec-Änderung, Stempel aus `make gates` (AGENTS.md §3.8). |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Erwartung einer Zelle nicht aus dem Wortlaut abgeleitet · Auswertung der Ausdrücke im
Änderungsvergleich · Teilsatz einer Zusage ohne Zelle · Spec-Anker zeigt auf fremde oder fehlende Nummer · Aufzählung
geänderter Dateien unvollständig

**Wiederkehrende Klassen** (Repo-Regel des Reviewer-Typs): N-2, N-3 und N-4 gehören zu den Klassen von F-1, F-5 und
F-3. Verlangt ist je die vollständige Abdeckung der Klasse, nicht die Korrektur der einzelnen Stelle:

- N-2: jeder Slice, der die Auswertung in `ModelEvaluation` ändert (slice-364, slice-375), trägt den Gleichlauf des
  Vergleichs oder setzt die Mitbenutzung voraus;
- N-3: jede Kennung in der Eingabe von `open` und `check`;
- N-4: jeder Teil einer verankerten Behauptung.

## Verdikt

**Merge-blockierend:** nein. Die Bedingung des Code-Reviews für F-1 ist erfüllt, F-2 bis F-5 sind geschlossen
oder eingegrenzt. N-1 und N-2 betreffen slice-391, der in diesem Diff entsteht. Sie gehören vor seinen Start, weil
sonst eine Matrixzelle das Ist festschreibt und die Klasse von F-1 nach slice-364 neu aufgeht. N-3 betrifft einen
Fall dieses Slice.

**Übergabe:** Findings an den Implementer; N-1 bis N-3 vor der Übergabe an den Verifier korrigieren oder mit
Begründung annehmen; N-4 und N-5 nach Ermessen. Die Klassen gehen in die Closure-Notiz §7.
