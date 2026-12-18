# Verifikation für Slice 531 vom 2026-12-18

**Gegenstand:** `1ff532e7f` auf Zweig `slice-531` (Diff `8bb9b7efd..1ff532e7f`, Basis = letzter Merge von `main` in den
Zweig). Während des Laufs kamen `f1488acf0` (Entscheidung des Architects in §3) und `5bcf22786` (Code-Review) hinzu;
beide ändern allein Dokumente und sind gelesen, nicht geprüft.
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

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

## Prüfgrundlage

- slice-531 §1 bis §8: Ziel, Planänderung `modelCandidate`, „Ausdrücklich NICHT“, DoD, Datei-Tabelle, „Messung vor
  dem Code“, Weg, Matrix K1 bis S2, Satztabelle, „Grenzen des Wegs, benannt statt gebaut“, Mutationstabelle, §6; dazu
  die Entscheidung des Architects aus `f1488acf0`.
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Negative,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n); `SPEC-041` e), h), i),
  `SPEC-442`, `SPEC-382` Nr. 1 b), `SPEC-386` Nr. 5, `SPEC-004` j), `SPEC-542` Anm. 10 Nr. 6 und Nr. 7,
  `SPEC-513` Anm. 6 Nr. 3.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `AGENTS.md` §3.7, §3.8, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Belege des Implementers: Commit-Texte, Mutationstabelle in §3, Gate-Nachweis unter `.harness/state/`.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `1ff532e7f`. `tools/harness/working-tree-hash.sh` in
  einer Wegwerfkopie genau dieses Commits ergibt `3a866e4f…c371`, gleich `gates-passed.diffsha`. Im Arbeitsbaum des
  Zweigs weicht der Hash ab, weil dort inzwischen der Report des Code-Reviews liegt.
- **`make stempel-check`** ohne Docker, Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 Einheiten übernommen,
  Stichprobe `test-open-iam-access-types-jdk25` und `test-open-iam-testing-jdk25` PASS. Keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
  Nr. 4 a)); die drei Integrationsstempel sind in `1ff532e7f` erneuert.
- **`make umzugsbilanz`** Exit 0: Basis `8bb9b7efd`, Fälle 2937 → 2947, bilanzpflichtig 0, Befunde 0. Die zehn neuen
  Fälle sind genau die zehn des Diffs. Die Fälle in `FremderVertragInDerAktivierungTest` und
  `FremderVertragInDerObjektoperationTest` entstanden im Zweig (`037502643`) und zogen in `52135102a` um; gegen die
  Basis fällt kein Fall weg. Der Fall zu O2 zog nicht wortgleich um: Er prüfte vorher `delete`, jetzt `update`, wie
  die Matrix O2 es nennt.
- **`make spec-abdeckung`** in der Wegwerfkopie von `1ff532e7f`: Exit 0, „0 Befunde“; die erzeugte
  `docs/developer/spec-abdeckung.md` ist bytegleich mit der eingecheckten.
- **Mutationen** in einer Wegwerfkopie von `1ff532e7f` (`tools/repo/worktree-add.sh`, inzwischen entfernt), enger
  Testlauf mit den gepinnten JDKs unter `systemd-run --user --scope -p MemoryMax=6G`, bei höchstens einem fremden
  schweren Lauf und 14 bis 15 GB verfügbar:

| Lauf | Änderung | Tests | Ergebnis |
|---|---|---|---|
| M1 (Tabelle, K2) | `Rejection.loaded` fragt `LoadRejections.noted` nicht | `:blf-catalog:test --tests '*FremderVertragInDerAktivierungTest'` | rot: „Ausnahme eines anderen Vertrags in der Pruefung der Aktivierung ist kein Ladevorgang“ |
| M2 (Tabelle, R2) | `processJob` wertet Stand nach dem Typ | `:blf-engine:test --tests '*RecalculationLoadAuditTest'` | rot: allein „Ausnahme eines anderen Vertrags im Versuch zaehlt ohne Ladeaudit“, die übrigen zehn grün |
| M3 (Markierung) | `RecalculationPreparation.prepare` ruft `rights.current` ohne `LoadRejections.model` | `:blf-engine:test` | rot: „abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs“ |
| M4 (Markierung) | `ObjectMutationRights` ruft `targets.current` an beiden Stellen ohne Markierung | `:blf-engine:test`, `:blf-testing:test` | grün |
| M5 (Markierungen) | `RecalculationRightCheck.open` und `RecalculationScheduler.changesModelInput` ohne Markierung | `:blf-engine:test`, `:blf-testing:test` | grün |
| M6 | M4 und M5 zusammen | `:referenzanwendung:test`, `:blf-policy:test` | grün |

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Matrix | erfüllt, mit V-4 und V-5 | §3 trägt Zellen K1 bis S2 und die Satztabelle vor dem ersten Fall (`407d32e62` vor `037502643`). R4, P2 und A2 nannten keine Spec-Stelle; die Entscheidung des Architects (`f1488acf0`) trägt sie mit `SPEC-441` Nr. 2 a) nach, ohne Änderung der Spezifikation, also ohne Zeile in der Historie. Sie kam nach dem Code (V-5). |
| Stellen | erfüllt im Umfang der Fangstellen, mit V-1 und V-3 | Je Stelle aus §1 samt `modelCandidate` ein Fall: K2, K3, K4, O1, O2/O3, P1/P2, R2, R4, A2, S1/S2. Aufbau und Orakel nachgerechnet: K2 wirft am `find` der Zustandstabelle innerhalb von `unless` und außerhalb von `checkedLoad`; R2 zählt nach `countsAttempt`, das allein den Code wertet (die fremde `RejectedModelLoad` trägt `RULE_PACKAGE_INTEGRITY_FAILED`, also zählt sie); R4 läuft in den Zweig `else` mit `withoutStand`; S2 ergibt `null` und damit `POLICY_UNAVAILABLE`. Die Kontrolle der eigenen Prüfung fehlt für drei Ladeverträge des Wegs (V-1). |
| Mutation | erfüllt | Zwölf Zeilen mit Commit in §3, je Fangstelle eine. M1 und M2 bestätigt, je allein der erwartete Fall rot. Die Markierungen sind keine Fangstellen; zu ihnen V-1. |
| Tags | erfüllt | Jeder der zehn Fälle trägt `@spec`; Kennungen gegen Rümpfe ohne Abweichung (K2 `SPEC-041` e), h), i); O1 `SPEC-442` Nr. 1; O2 `SPEC-442` Satz 2; P1/P2 `SPEC-386` Nr. 5; R2/R4 `SPEC-004` j); S2 `SPEC-382` Nr. 1 b)). Matrix bytegleich nach dem letzten Merge von `main` erzeugt; zum seither gewachsenen `main` V-6. |
| `make gates` grün; `make stempel-check`; E2E | erfüllt | Gate-Nachweis an `1ff532e7f` bestätigt; `make stempel-check` oben. **Kein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7:** Der Diff ändert keine Datei unter `referenzanwendung/`, nichts vom Rahmen nach `SPEC-513` Anm. 6 Nr. 3 und kein Skript unter `tools/repo/`; `stempel/test-referenzanwendung-*` liegt unter `stempel/`. Keine E2E an der Closure, solange der Zweig bis zum Merge keinen Auslöser aufnimmt. |
| Review durchgeführt | erfüllt | `2026-12-18-slice-531-code.md` (`5bcf22786`), merge-blockierend bis F-1. |
| Doku-Update | erfüllt, nichts nötig | Kein öffentlicher Vertrag geändert; `LoadRejections` ist neu und öffentlich in `blf-model` (Code-Review F-4). |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure bzw. Wellen-Closure. Risiko 2 aus §6 hat in §3 („entschieden durch die Matrix“) einen Ausgang. |

**Plan-Kopf gegen Diff:** Bezug, Welle und Verantwortlich stimmen; der Diff ändert keine Spec-Stelle. Die
Satztabelle nennt seit `f1488acf0` `SPEC-441` Nr. 2 a), die Zeile „Berührte Spec-Stellen“ nicht (V-7).
**Datei-Tabelle §3 gegen gebauten Stand:** Jede Zeile außer `spec/specification.md` (bedingt, nicht eingetreten) ist
gebaut. Abweichungen: `RuleActivationWork` steht als „update“ in der Tabelle und ist unverändert (A2 brauchte keinen
Code); `PackageContentReader` (KDoc) liegt im Verzeichnis der Katalog-Zeile, ohne Namen (V-7).
**DoD gegen „Ausdrücklich NICHT“ und „Benannt statt gebaut“:** V-3.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Fangstellen geben einer Ladeabweisung den Stand nur noch, wenn der Aufruf des Ladevertrags sie vermerkt. Für drei Aufrufe hält kein Fall die Markierung: Ohne sie bleiben `blf-engine`, `blf-testing`, `referenzanwendung` und `blf-policy` grün (M4 bis M6), und eine eigene Abweisung aus `targets.current`, `RecalculationRightCheck.open` oder `commandRights` ginge ohne Ladeaudit ab. Die Markierung in `prepare` hält ein bestehender Fall (M3). Die Aufrufe von `guard.open` in `ObjectComponent` und `ObjectProcessRelationCommands` sind nicht mutiert; kein Testdouble von `RightsChangeGuard` wirft aus `open`. | [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Negative; slice-531 §2 „Die eigene Prüfung bleibt mit Stand und Ereignis die Kontrolle“ | `RecalculationScheduler.kt` · `commandRights?.let { LoadRejections.model { it.current(tx, after.tenantId) } }`; `RecalculationRightCheck.kt` · `LoadRejections.model { guard.open(tx, job.tenantId) }`; `ObjectMutationRights.kt` · `LoadRejections.model { targets.current(tx, tenantId) }` | ja — M4 bis M6 oben | Tragende Stelle ohne Fall |
| V-2 | LOW | Die Entscheidung des Architects nimmt als Negativ an, eine fremde `RejectedModelLoad` trage `POLICY_UNAVAILABLE` und zähle in R2 deshalb nicht. Der Code gibt einer nicht vermerkten Abweisung in `processJob` keinen anderen Code, und der Fall R2 zeigt sie mit `RULE_PACKAGE_INTEGRITY_FAILED` als gezählten Versuch (`attempts` 1). Das Negativ gilt allein für eine fremde Abweisung, die selbst einen Code `POLICY_*` trägt. | `SPEC-004` h), j) | slice-531 §3 · „Eine fremde `RejectedModelLoad` trägt `POLICY_UNAVAILABLE`. In R2 zählt der Versuch daher nach `SPEC-004` h) nicht.“ | ja — `RecalculationLoadAuditTest` „Ausnahme eines anderen Vertrags im Versuch zaehlt ohne Ladeaudit“ | Plan beschreibt Verhalten, das der Code nicht hat |
| V-3 | LOW | Die DoD sagt für jede Stelle „ohne Stand und ohne Ereignis eines Ladevorgangs“ zu. An P2 verlässt eine fremde `RejectedRulePackageLoad` den Befehl mit ihrem Stand (der Fall prüft `assertSame`), und `ProcessKernel` auditiert sie danach als Ladeabweisung. Das steht unter „Grenzen des Wegs, benannt statt gebaut“ und liegt bei slice-530. Die Fangstelle selbst hält die Zusage. | `v7.0.0` · `regelwerk/modul-11-verification.md`; slice-531 §3 „Grenzen des Wegs“ | slice-531 §2 · „der Fall zeigt den Ausgang nach Spec ohne Stand und ohne Ereignis eines Ladevorgangs“ | nein — Lesart der DoD | DoD-Zeile sagt zu, was „Benannt statt gebaut“ ausnimmt |
| V-4 | INFO | Die Satztabelle gibt dem lesenden Weg nach `SPEC-041` i) den Ausgang „Probe ohne Träger nötig, der Slice ändert den Weg nicht“. Das ist keiner der drei Ausgänge der DoD (Zelle mit Fall, Probe mit Träger, Ausnahme mit Grund); der Wortlaut meint eine Ausnahme mit Grund. | slice-531 §2 Matrix | slice-531 §3 · „lesend: Probe ohne Träger nötig“ | nein | Ausgang außerhalb der zugelassenen Formen |
| V-5 | INFO | Die DoD verlangt die Entscheidung des Architects vor dem Code; sie kam nach Code, Fällen und Mutationen (`f1488acf0` nach `037502643`). Die Entscheidung ändert weder Spezifikation noch Fälle, die Reihenfolge hat keine Folge im Ergebnis. | slice-531 §2 Matrix | slice-531 §3 · „Der DoD-Punkt ‚entscheidet der Architect vor dem Code‘ ist mit diesem Abschnitt erfüllt.“ | nein | Entscheidung nach dem Code |
| V-6 | INFO | `main` liegt neun Commits vor dem letzten Merge in den Zweig (slice-548), darunter `docs/developer/spec-abdeckung.md` und Stempel. Vor dem Merge nach `main` braucht der Zweig einen neuen Merge, danach Matrix und Stempel neu; nimmt er dabei eine Datei nach `SPEC-542` Anm. 10 Nr. 7 auf, laufen die E2E-Targets. | `SPEC-542` Anm. 10 Nr. 6 b); slice-531 §2 Tags | `git log 8bb9b7efd..main` · 9 Commits | ja — `make spec-abdeckung` nach dem Merge | Zweig hinter dem Hauptzweig |
| V-7 | INFO | Plan-Kopf und Datei-Tabelle weichen vom Stand ab: `SPEC-441` Nr. 2 a) fehlt unter „Berührte Spec-Stellen“, `RuleActivationWork` steht als „update“ und ist unverändert, `PackageContentReader` fehlt als Name. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Rücksprungkanten-Regeln | slice-531 §3 · „(`ObjectTransactions`, `RecalculationRunner`, `RuleActivationWork`, …) \| update“ | nein | Plan-Tabelle gegen gebauten Stand |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fangstellen aus §1 gegen den Code: `unless`, `modelCandidate`, `executePrepared`, `processJob`, `expireFailure`, `verifiedStand`, beide `checkActiveModel`, `authorize` | geprüft, ohne Befund |
| Wurfstellen von `RejectedRulePackageLoad` und `RejectedModelLoad` in den Hauptquellen gegen die Markierungen: Jede erreicht eine Fangstelle über einen markierten Aufruf oder über einen Fang nach Typ außerhalb des Vorgangs | geprüft, ohne Befund |
| E2E-Fälle unter `referenzanwendung/src/durchstich`, die Ladeabweisungen einspielen (`ModelRecalculationPostgresTest`, `RuleActivationPostgresTest`, `ProzessLadeauditDurchstichTest`), gegen den neuen Weg gelesen: Sie werfen über `standContent` in `RuleStands` (markiert) oder an Fängen nach Typ | geprüft, ohne Befund; nicht gefahren |
| Aufbau und Orakel der zehn neuen Fälle | geprüft, ohne Befund |
| Tags gegen Rümpfe | geprüft, ohne Befund |
| Umzug nach `FremderVertragInDerAktivierungTest` und `FremderVertragInDerObjektoperationTest` | geprüft, ohne Befund |
| Stempel nach `AGENTS.md` §3.8 und [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff | geprüft, ohne Befund (keiner) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Plan beschreibt Verhalten, das der Code nicht hat ·
DoD-Zeile sagt zu, was „Benannt statt gebaut“ ausnimmt · Ausgang außerhalb der zugelassenen Formen · Entscheidung nach
dem Code · Zweig hinter dem Hauptzweig · Plan-Tabelle gegen gebauten Stand

## Verdikt

**Merge-blockierend:** ja, wegen V-1. Die Fangstellen erfüllen `SPEC-041` i) und die Zellen der Matrix, jede ist durch
eine Mutation belegt, und die Gates sind an `1ff532e7f` grün. Mit dem Vermerk hängt das Negative von
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) aber an jedem Aufruf
eines Ladevertrags, und drei davon hält kein Fall. V-1 gehört zur Klasse des Code-Reviews F-1; die Abdeckung gilt der
Klasse, also jedem markierten Aufruf, auch `guard.open` in beiden Objektpfaden. V-2 bis V-7 blockieren nicht; V-2
korrigiert der Plan.

**Übergabe:** an den Planner; V-1 an den Implementer im selben Slice. Die Finding-Klassen gehen in §7 und von dort in
den Zähler. Dieser Report ist ein Lauf-Beleg und ersetzt kein Review.

## Nachschau

**Gegenstand:** `0aec53dda` auf Zweig `slice-531`. Gegenüber `1ff532e7f` kommen hinzu: `807d73e72` (Fälle und KDoc),
`8f91b9b81` (Plan), zwei Merges von `main` (`395e71cc2`, `4166f53bf`) und `0aec53dda` (Stempel und Matrix). Der letzte
Merge-Vorfahr ist `6a611c1e1`, zugleich der Kopf von `main` zum Zeitpunkt der Nachschau.

**Laufbelege:**

- **Gate-Nachweis.** `gates-passed.head` nennt `0aec53dda`; `tools/harness/working-tree-hash.sh` in einer Wegwerfkopie
  dieses Commits ergibt `1b3adfc9…394a`, gleich `gates-passed.diffsha`.
- **`make stempel-check`** ohne Docker, Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 Einheiten übernommen;
  keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- **Mutationen** in der Wegwerfkopie von `0aec53dda` (inzwischen entfernt), `MemoryMax=6G`, höchstens ein fremder
  schwerer Lauf, 9 GB verfügbar:

| Lauf | Änderung | Tests | Ergebnis |
|---|---|---|---|
| N-M1 (vorher M4) | `ObjectMutationRights` ruft `targets.current` an beiden Stellen ohne Markierung | `:blf-engine:test --tests '*FremderVertragInDerObjektoperationTest'` | rot: „eine abgewiesene Quelle des Modells der gebundenen Pruefung steht als Ladevorgang im Audit“ |
| N-M2 (vorher M5) | `RecalculationRightCheck.open` ohne Markierung | `:blf-testing:test --tests '*RecalculationAuthorsTest'` | rot: „eine abgewiesene Rechtepruefung des Rueckschreibens steht als Ladevorgang im Audit“ |

**Befunde gegen die Nacharbeit:**

| Befund | Urteil | Beleg |
|---|---|---|
| V-1 | behoben, bis auf die benannte Ausnahme (N-1) | Der Fall der Objektoperation wirft je Quelle des Modells (Modell und Abbildungen in Vorbereitung und Abgleich, `guard.open`, Rechte der Befehle in der Planung) und prüft danach, dass die Änderung ohne Abweisung schreibt; `RecalculationAuthorsTest` hält `RecalculationRightCheck.open`. N-M1 und N-M2 rot; die Mutationstabelle in §3 nennt jede Markierung. |
| V-2 | behoben | Das akzeptierte Negativ nennt jetzt den eigenen Code und den gezählten Versuch; deckt sich mit `countsAttempt` und dem Fall R2. |
| V-3 | behoben | DoD „Stellen“ nimmt P2 mit Verweis auf „Grenzen des Wegs“ aus. |
| V-4 | behoben | Ausgang des lesenden Wegs ist „Ausnahme mit Grund“. |
| V-5 | bleibt INFO | Reihenfolge nicht nachholbar, ohne Folge im Ergebnis. |
| V-6 | behoben | Zweig enthält `main` bis `6a611c1e1`; Matrix und Stempel in `0aec53dda` nach dem letzten Merge. |
| V-7 | behoben | Kopf nennt `SPEC-441` Nr. 2 a); Datei-Tabelle nennt `PackageContentReader`, `RuleActivationWork` als unverändert und `blf-model-tests`. |
| Code-Review F-1 | behoben | `LoadRejectionsTest` prüft Aufräumen (auch nach Ausnahme und außerhalb eines Vorgangs) und Einschluss; gelesen gegen `within`: Ohne `noted.remove()` bleibt `ended` vermerkt, ohne den Einschluss löscht der innere Vorgang die Menge des äußeren. Beide Mutationen stehen mit Commit in §3; nicht selbst gefahren. |
| Code-Review F-2 | behoben | KDoc von `DefaultAuthorizationStep` nennt `TransactionFailed`, `ScopeViolation` und `Error` als unverändert durchgereicht; stimmt mit `policyAttempt`. |

Tags der neuen Fälle gegen Rümpfe ohne Abweichung (`LoadRejectionsTest` `SPEC-041` i); `RecalculationAuthorsTest`
`SPEC-041` i) und `SPEC-004` j), der Rumpf prüft `attempts` 0). **E2E:** Der Diff gegen `main` (`6a611c1e1`) ändert
keine Datei unter `referenzanwendung/`, nichts vom Rahmen nach `SPEC-513` Anm. 6 Nr. 3 und kein Skript unter
`tools/repo/`; kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Neuer Befund:**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | §3 „Grenzen des Wegs“ macht slice-530 zum Träger der unwirksamen Markierungen in `ObjectProcessRelationCommands` („ein Vorgang dort macht die Markierungen wirksam“). slice-530 nennt weder `LoadRejections`, noch einen Vorgang in `ProcessKernel`, noch einen Fall dazu; seine Zeile zu `ProcessKernel.kt` betrifft `FINAL_CODES` und SPEC-401 Nr. 3 e) (3). Der benannte Träger trägt die Ausnahme damit nicht. | `v7.0.0` · `regelwerk/modul-11-verification.md`; slice-531 §3 „Grenzen des Wegs“ | slice-530 §3 · „`blf/core/blf-process/…/ProcessKernel.kt` \| update \| `FINAL_CODES` und Code einer fremden Ausnahme nach SPEC-401 Nr. 3 e) (3)“ | nein — Planinhalt | Ausnahme mit Träger, der sie nicht nennt |

**Urteil der Nachschau:** V-1 bis V-4, V-6, V-7 und Code-Review F-1, F-2 sind behoben; die Gates sind an `0aec53dda`
grün, die Stempel gültig. Kein Befund blockiert den Merge des Codes. N-1 ist vor der Closure zu schließen: slice-530
nennt den Vorgang in `ProcessKernel` und den Fall dazu in seinem Plan, oder die Closure-Notiz von slice-531 benennt
einen anderen Träger. **Merge-bereit** unter dieser Bedingung.
