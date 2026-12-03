# Review-Report: slice-141 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code, Spec und Tests gegen DoD, Plan, `SPEC-501` Nr. 1, `SPEC-509` Nr. 1
und die Entscheidungen des Plans; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-141 auf `origin/main` (Stand `46f368f6`, nach `git pull`); Teilstück `3fb5474c`
(`TargetReferences`, `TargetReferencePort` und Typen, `FieldKey` mit `sameAs`, `FieldFlowDirectory`, vier `ErrorCode`,
`ErrorCodeTest`, `FieldKeyTest`), Review-Report `2026-12-03-slice-141-review` (4a29295b, 0 HIGH, 2 MEDIUM, 3 LOW,
3 INFO), Nacharbeit `46f368f6`. `origin/main` stand am Ende des Laufs auf `3abcc078`; die Commits danach prüft V-7.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1 — andere Maschine als der Bauer (Bau und Review:
Subagenten von w3); die Verifikation ist ein Verifier-Subagent in frischem Kontext · eigener Wegwerf-Worktree
`../open-iam-ver141` auf `46f368f6` (detached), Mutationen dort, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-141`, `SPEC-501`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-11-verification.md`). Das Feld `Pfad`
> nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-141 (§1 bis §8) und die Träger `slice-134`, `slice-140`, `slice-142`, `slice-143`, `slice-147`,
  `slice-148`, `wave-002-ports`, Roadmap
- Review-Report `2026-12-03-slice-141-review` mit F-1 bis F-8
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `SPEC-501` Nr. 1 und Fehlercode-Tabelle, `SPEC-509` Nr. 1, `SPEC-279`, `SPEC-500`, `SPEC-299` Nr. 2
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers** (Wegwerf-Worktree, `HEAD` = `46f368f6`, Arbeitsbaum danach sauber):

- `make test`: Exit 0; 34 von 36 Einheiten übernommen, zwei Stichproben (`test-open-iam-connector-keycloak-jdk21`,
  `test-open-iam-domain-jdk25`) gefahren, `PASS`. Die Einheiten `test-open-iam-api-*` und `test-blf-api-*` wurden
  übernommen; ihre Tests fuhren erst in den Mutationsläufen (unten).
- `make solid-check`: Exit 0, 0 Befunde. `make architecture-check`: Exit 0, 0 Befunde. `make architecture-fixtures`:
  Exit 0. `make contract-test`: Exit 0, 38 Fälle `PASS`, 0 `FAIL`. `make docs-check-host`: Exit 0, 0 Befunde.
  `make stempel-check`: Exit 0.
- Belegstand: `46f368f6` ist Vorfahr von `origin/main`. Nicht-Markdown seit `3fb5474c` in `src/main`: allein KDoc in
  `Errors.kt` und `FieldFlow.kt` (Diff gelesen, kein Code-Token); dazu `FieldKeyTest.kt` und Stempel.
- Zeilen ≤ 120 in allen geänderten `.kt`-Dateien (awk: 0 Treffer); kein `@Suppress`, `@SuppressWarnings`, `noqa` im
  Diff `29ab94fa..46f368f6`.
- Mutationen: 15 (unten), 14 rot, 1 überlebt (V-6).
- Nicht gefahren: die drei Durchstich-Targets (Docker bei anderen; V-5); `make gates` (der gemeinsame Nachweis im
  Hauptbaum blieb unberührt — er nennt `ad4f4831`, nicht `46f368f6`).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 `TargetReferences`, `TargetReferencePort`, Typen nach `SPEC-501` Nr. 1; `FieldKey` mit `sameAs` und `FieldFlowDirectory` nach `SPEC-509`; Test von `FieldKey` rot unter Mutation | bestätigt | Signaturen Zeile für Zeile gegen `SPEC-501` Nr. 1 gelesen (unten); `FieldKeyTest` rot unter M1 bis M7; Port-Signaturen selbst hält kein Test (V-6) |
| 2 vier `ErrorCode` in `blf-api`; Test hält sie in der Menge, rot bei fehlendem oder anders benanntem | bestätigt | `ErrorCodeTest`: M8 (Eintrag entfernt) und M9 (Name geändert) je 2 Tests rot; Namen gegen die Fehlercode-Tabelle der Spezifikation gelesen |
| 3 `make gates` grün; drei Durchstiche grün | Teile selbst bestätigt, Durchstiche Behauptung | die Gate-Bestandteile oben grün; die Durchstiche fuhr der Verifier nicht, der Beleg steht nicht im Repo (V-5) |
| 4 Review, Report unter `docs/reviews/` | bestätigt | `2026-12-03-slice-141-review.md`; Ausgang je Finding siehe unten |
| 5 Doku-Update, falls Vertrag berührt | bestätigt (nichts nötig) | keine Spec-Stelle, keine Target-Zeile, kein Gate geändert; `harness/README.md` §Sensors bleibt richtig |
| 6 bis 9 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; jedes Risiko in §6 trägt einen Ausgang, drei davon mit unzureichendem Träger (V-1 bis V-3) |

Keine DoD-Zeile sagt zu, was „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ ausschließt: `TGT-CT`, `REF-CT`,
`SRC-CT`, Doubles, `IdentitySource` und die Angleichung von `ProvisioningTarget` stehen in keiner Zeile der DoD.

## Signaturen gegen die Spezifikation

| Zusage | Code | Urteil |
|---|---|---|
| `SPEC-501` Nr. 1: `TargetReferencePort.find(context, targetId, query)` und `remove(context, targetId, query, references[], findingsDigest, includeHeld)` | `TargetReferences.kt`: gleiche Namen, Reihenfolge, Typen; Ergebnis `ReferenceFindings` bzw. `ReferenceRemovalResult` | bestätigt |
| `TargetReferences { targetType, find(access, query), remove(access, reference, session), within(dn, base) }` | gleiche vier Mitglieder | bestätigt |
| `ReferenceSession.lockShared(objectKeys): PROCEED \| STOP` | `fun interface`, Rückgabe `WriteDecision { PROCEED, STOP }` (bestehender Typ in `Provisioning.kt`) | bestätigt, Wahl im Plan §3 benannt |
| `ReferenceQuery`, `Reference`, `ReferenceFindings`, `ReferenceResult`, `ReferenceRemovalResult` | sieben Felder von `ReferenceQuery` mit Nullbarkeit wie `?`; `holders[] { dn, value }` und `results[] { reference, outcome, reasonCode? }` als benannte Typen | bestätigt; die Benennung der anonymen Satzformen ist Auslegung (Review F-8, INFO) |
| `SPEC-509` Nr. 1: `FieldKey { system, field, selector }`; verschieden bei abweichendem `system` oder `field` (ohne Groß-/Kleinschreibung) oder gleichem `selector`-Namen mit verschiedenem Wert | `sameAs` mit `equals(ignoreCase = true)` auf beiden Feldern und `selector.none { … != … }` | bestätigt für den Stand `46f368f6`; Lesart der Spezifikation kam danach (V-7) |
| `SPEC-509` Nr. 4: `FieldFlowDirectory { readKeys(tx, tenantId), writtenKeys(tx, tenantId) }` | zwei Operationen mit `Transaction`, `TenantId` | bestätigt |
| `SPEC-501` Fehlercodes: `REFERENCE_STATE_CHANGED`, `REFERENCE_NAME_IN_USE`, `CONNECTOR_CONFIGURATION_INVALID`, `PRINCIPAL_KEY_UNAVAILABLE` | vier Einträge am Ende von `ErrorCode`; der KDoc sagt „deklariert und haben keine Umsetzung“ | bestätigt; `git grep` in `src/main`: je 0 Verwendungen, alle 21 älteren Codes mindestens eine |
| `.a-check.yml`, `SPEC-279`: `TargetReferences` in der Driven-Liste | `make architecture-check` 0 Befunde | bestätigt |

## Review F-1 bis F-8: behoben oder mit Ausgang

| ID | Urteil | Beleg |
|---|---|---|
| F-1 (KDoc von `ErrorCode` behauptet Umsetzung) | behoben | KDoc nennt die vier Codes als deklariert ohne Umsetzung; `git grep` bestätigt |
| F-2 (Randformen von `ignoreCase`, Grenze unbenannt) | behoben | vier Fälle in `FieldKeyTest` (Locale, `ı` und Kelvin, `ß`, NFC/NFD), KDoc von `sameAs`, §3 und §6 des Plans; M7 (ROOT-Kleinschreibung) rot allein am Fall `ı` |
| F-3 (§1 gegen §3) | behoben | §1 nennt Connectoren und Angleichung als ausgeschlossen mit Träger; Träger selbst siehe V-1 bis V-3 |
| F-4 (Trigger der Spec-Lücke) | behoben | `FieldKey` und `SourceRecord.defect` stehen in getrennten Punkten von §6 |
| F-5 ([ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) als geltend behandelt) | behoben | §4 und §6 sagen `Proposed`; Träger der Fälle siehe V-1 |
| F-6, F-7, F-8 (INFO) | kein Ausgang nötig | M8, M9 belegen, dass `ErrorCodeTest` die Namen hält |

## Mutationen (Wegwerf-Worktree, je danach `git checkout`)

Stand `46f368f6`, Test `:open-iam-api:test` und `:blf-api:test` (Gradle mit den Optionen von `tools/repo/gradle.sh`).

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M1 | `sameAs`: `system` mit `ignoreCase = false` | rot, 4 von 12 Tests |
| M2 | `sameAs`: `field` mit `ignoreCase = false` | rot, 2 von 12 |
| M3 | `selector.none` zu `selector.any` | rot, 9 von 12 |
| M4 | `?: false` zu `?: true` (fehlender Name in der Gegenseite) | rot, 2 von 12 |
| M5 | `it != value` zu `it == value` | rot, 4 von 12 |
| M6 | `&&` zwischen `system` und `field` zu `\|\|` | rot, 6 von 12 |
| M7 | `system` mit `lowercase(Locale.ROOT)` statt `ignoreCase` | rot, 1 von 12 (Fall dotloses `ı`) |
| M8 | `REFERENCE_NAME_IN_USE` aus `ErrorCode` entfernt | rot, 2 von 20 |
| M9 | `PRINCIPAL_KEY_UNAVAILABLE` zu `PRINCIPAL_KEY_UNAVAILABEL` | rot, 2 von 20 |
| M10 | Port-Signaturen: `includeHeld` aus `remove` entfernt, `KEPT` aus `ReferenceOutcome`, `lockShared` liefert `Boolean`, `within` ohne `base` | **überlebt**: `classes testClasses`, `make architecture-check`, `make contract-test` Exit 0 (V-6) |

Stand `3abcc078` (nach V-7), Test `:open-iam-api:test`, Ausgang 16 Tests grün:

| Nr. | Mutation | Ergebnis |
|---|---|---|
| N1 | `system` mit `ignoreCase = false` | rot, 4 von 16 |
| N2 | `field` mit `ignoreCase = false` | rot, 4 von 16 |
| N3 | `field` mit `lowercase(Locale.ROOT)` | rot, 2 von 16 |
| N4 | `field` mit `uppercase()` (ändert die Länge bei `ß`) | rot, 1 von 16 |
| N5 | Wert des `selector` ohne Groß-/Kleinschreibung verglichen | rot, 2 von 16 |

## Findings

Je Finding eine Zeile, ohne Lösungsvorschlag.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `TGT-CT`, `REF-CT`, `SRC-CT` und die Doubles haben auf `main` keinen Träger, der sie baut: `slice-141` §3/§6 nennt den Architect und die Annahme von [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md); `slice-148` §1 schließt sie aus und verweist auf `slice-141` bis `slice-143`; `slice-134` §1 nennt `slice-141` für `TGT-CT`; `slice-148` §1 sagt, `OWN-ADAPTER-06` „braucht `SRC-CT` aus `slice-141`“. Die Verweise bilden einen Kreis. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst (Ausgang „weiter offen“ braucht Träger); AGENTS.md §6 | `slice-141` §6 Punkt 2 · `slice-148` §1 · `slice-134` §1 | ja — `git grep 'REF-CT' -- docs/plan/planning` | Träger ohne Träger (Kreis) |
| V-2 | MEDIUM | `IdentitySource`, `SourceRequest`, `SourceSnapshot`, `SourceRecord` und die vier `SOURCE_*`-Codes: `slice-141` §3/§6 nennt `slice-140` und `slice-142` als Träger; weder `slice-140` noch `slice-142` noch Roadmap-Zeile `wave-005-iam` nennt `IdentitySource` oder `SOURCE_*` (`git grep`: 0 Treffer). `slice-142` führt „Quellen“ als `SourcePort`, nicht als Driven Port. | wie V-1 | `slice-141` §3 „Benannt statt gebaut“, §6 · `slice-142` §1 | ja — `git grep 'IdentitySource' -- 'docs/plan/planning/open'` | Träger ohne Träger (Zusage ohne Gegenstelle) |
| V-3 | MEDIUM | Angleichung von `ProvisioningTarget` und `TargetMapping` (`SPEC-450`, `SPEC-452`): Der genannte Träger `wave-005-iam`, `wave-006-adapter` ist auf der Roadmap kein Halbsatz; `git grep 'checkMapping'` und `'Angleichung'` in Roadmap und Wellen-Zeilen nennt sie nicht (das einzige `listAccounts` dort gehört zu `slice-102` I-3). | wie V-1 | `slice-141` §3, §6 Punkt 4 · `roadmap.md` Zeilen `wave-005-iam`, `wave-006-adapter` | ja — `git grep` | Träger ohne Träger (Welle statt Eintrag) |
| V-4 | LOW | `slice-143` setzt `slice-141` in `done/` als „Typen der Ziele“ voraus (Start, DoD „nutzt die Typen von `slice-141`“), `wave-002-ports` ebenso; gebaut sind allein die Typen der Verweisfunktionen, die Typen von `SPEC-450` fehlen. Der Titel in `wave-002-ports` Zeile `slice-141` und im Plan nennt weiter `ProvisioningTarget` und `IdentitySource`. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Abhängigkeit trägt, was geliefert wird) | `slice-143` §2, §4 · `wave-002-ports` Reihenfolge und Tabelle | ja — Lesen | Abhängiger Plan setzt Ungebautes voraus |
| V-5 | LOW | Der Beleg der drei Durchstiche auf `3fb5474c` (Exit 0) steht nur im Auftrag; im Repo trägt ihn kein Dokument (`git grep 3fb5474c -- docs` nennt allein den Review-Report als Gegenstand). §7 des Plans ist noch leer. Seit `3fb5474c` ändert `src/main` allein KDoc, der Beleg gilt damit für den Code des Stands. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | `slice-141` §7 · Verifier fuhr die Durchstiche nicht | nein — Docker bei anderen | Beleg nur als Behauptung |
| V-6 | LOW | Keine Prüfung hält die Signaturen von `TargetReferencePort`, `TargetReferences`, `ReferenceSession` und die Menge von `ReferenceOutcome`: M10 übersteht Übersetzung, `make architecture-check` und `make contract-test`. Es gibt keinen Aufrufer und keine Umsetzung; allein Review und Verifikation tragen das. Die DoD verlangt keinen Test dafür. | `SPEC-501` Nr. 1; Durchsetzung: `slice-147` (Signaturstand), `slice-148` (`REF-CT`) | `TargetReferences.kt` · M10 | ja — Mutation M10 | Deklaration ohne Wächter (Grenze benannt, Träger vorhanden) |
| V-7 | INFO | `origin/main` ging nach `46f368f6` weiter: `ad4f4831` schließt die Spec-Lücke (`SPEC-509` Nr. 1 a) bis c)), `1bf7e0ae` zieht KDoc, Plan §3/§6 und vier Tests nach (`FieldFlow.kt`: nur KDoc). Gegen `3abcc078`: `:open-iam-api:test` 16 Tests grün, N1 bis N5 rot. Der Plan-Stand dieses Reports (§6 Punkt `FieldKey` „weiter offen“) ist damit überholt: „entfallen“ stimmt. Die vier `SOURCE_*`-Codes trägt laut Plan jetzt `slice-142` — siehe V-2. | `SPEC-509` Nr. 1 | `FieldFlow.kt`, `FieldKeyTest.kt` @ `3abcc078` | ja — Lauf | Stand bewegt sich |
| V-8 | INFO | Die KDoc von `TargetReferencePort`, `TargetReferences` und `FieldFlowDirectory` nennen Umsetzungen (`open-iam-provisioning`, `open-iam-connector-ldap`, `open-iam-identity`), die es nicht gibt; der KDoc von `ErrorCode` sagt dagegen ausdrücklich „keine Umsetzung“. Klasse „Zusage“ nach §3.7, kein Verstoß. | `AGENTS.md` §3.7 | `TargetReferences.kt`, `FieldFlow.kt` · KDoc | nein — Review liest Kommentare | Kommentar-Zusage ohne Gegenstück |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `iam/ports/open-iam-api` (Signaturen gegen `SPEC-501` Nr. 1, `SPEC-509` Nr. 1 und 4) | geprüft, ohne Befund außer V-6 |
| `blf/ports/blf-api` (`ErrorCode`, `ErrorCodeTest`) | geprüft, ohne Befund; Test rot unter M8 und M9 |
| `FieldKeyTest` (Randformen, `selector`, Symmetrie, Nicht-Transitivität) | geprüft, ohne Befund; sieben Mutationen am Vergleich rot |
| Zeilenlänge ≤ 120, Suppression, §3.7, §3.8 (Stempel nur durch den Lauf) | geprüft, ohne Befund; KDoc der Tests nennt, was der Fall belegt |
| `AGENTS.md` §4 (Zahlen in Target-Zeilen) | geprüft, ohne Befund; keine Target-Zeile und kein Sensor geändert; die Zahlen im Plan (`TGT-CT-01` bis `-15` usw.) stehen nicht in einer Target-Zeile |
| DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ | geprüft, ohne Befund in der DoD; Träger siehe V-1 bis V-3 |
| Grenzen der Vorgänger (`slice-134`, `slice-072`, `slice-146`) | geprüft, ohne Befund außer V-1 (`slice-134` verweist `TGT-CT` auf `slice-141`) |
| [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) | geprüft, ohne Befund: Status `Proposed`, Plan benennt es so |
| `harness/README.md` §Sensors, Spezifikation | geprüft, ohne Befund: nichts nachzuziehen, der Diff ändert keine Spec-Stelle |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Träger ohne Träger (Kreis, Zusage ohne Gegenstelle, Welle statt Eintrag) · Abhängiger
Plan setzt Ungebautes voraus · Beleg nur als Behauptung · Deklaration ohne Wächter · Stand bewegt sich ·
Kommentar-Zusage ohne Gegenstück

## Verdikt

**Merge-blockierend:** nein für den Code — beide Liefer-Punkte der DoD sind gegen `SPEC-501` und `SPEC-509` bestätigt,
die Sensoren laufen grün, 14 von 15 Mutationen sind rot, die eine überlebende ist als Grenze benannt (V-6).
**Closure blockiert:** ja, bis V-1 bis V-3 einen Träger auf `main` haben, der den Gegenstand auch nennt (eine Zeile in
`slice-142`, `slice-143` bzw. der Roadmap oder ein neuer Slice in `open/`). Das sind Änderungen an Plänen und Roadmap,
nicht am Code. V-5 schließt die Closure-Notiz mit dem Beleg der Durchstiche.

**Übergabe:** Findings gehen an den Planner (Rückkante Verifikation → Plan, keine am Code); die **Finding-Klassen**
gehen zusätzlich in die Slice-Closure §7 und von dort in den Zähler. Dieser Report ist ein **Lauf-Beleg**.
