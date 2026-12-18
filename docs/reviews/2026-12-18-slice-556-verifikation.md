# Verifikation für Slice 556 vom 2026-12-18

**Review-Art:** Verifikation, gegen DoD, Spec und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `170926aab` auf Zweig `slice-556` (Diff `9471ccd59..170926aab`, Basis `git merge-base main`). Das
Code-Review `3d91daff8` kam während des Laufs auf den Zweig; seine Befunde sind gelesen und hier je Stelle zugeordnet,
geprüft ist der Stand `170926aab`.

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

**Eingangs-Kontext:**

- slice-556 §1 bis §8 am Stand `170926aab`: Ziel, „Ausdrücklich NICHT“, DoD, Dateitabelle, Zustandsraum P1 bis P7w
  und Z1 bis Z4, Fälle je Zelle, Mutationsproben, Fall → Ziel, „Gelesen wurden“, Satztabelle, §6.
- [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) (Accepted mit
  `c57d23366`, vor dem ersten Code-Commit zu a) `a3980ed60`; danach unverändert),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e) und h),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Spezifikation: `SPEC-235` Nr. 4 und 7, `SPEC-236` Nr. 3 a), `SPEC-240` Nr. 3, `SPEC-385` Nr. 4 a),
  `SPEC-386` Nr. 4 a) und 5, `SPEC-388` Nr. 1 b) und 7 b), `PDS-CT-06`, `SPEC-460` Nr. 5 und 6, `SEC-530` (a) bis
  (d), `SPEC-542` Anm. 10 Nr. 7; Sicht `ARC-061`, `ARC-083`.
- Code-Review `3d91daff8` (F-1 bis F-10, dort die Nummern (1), (2), (5), (6), (8) der Restrisiken des Implementers).
- `AGENTS.md` §3.7, §3.8, §4, §6.

---

## Laufbelege

| Lauf | Ort | Exit | Ergebnis |
|---|---|---|---|
| `make gates` (`systemd-run`, 8G) | Worktree, Kopf am Ende `3d91daff8` (allein der Review-Report über `170926aab`) | 0 | d-check 0 Befunde; 47 von 49 Einheiten übernommen, Stichprobe `test-open-iam-connector-keycloak-jdk25` und `test-referenzanwendung-jdk21` PASS; `contract-test` 561 Fälle PASS; `coverage-check` 0 Module unter der Untergrenze; `umzugsbilanz` PASS, bilanzpflichtig 2, 0 Befunde; Arbeitsbaum danach sauber |
| `make stempel-check` | Worktree | 0 | „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| `make spec-abdeckung` | Worktree | 0 | 2707 Fälle mit Kennung, 0 Befunde; die erzeugte Matrix weicht von der committeten ab (V-5); die Änderung ist zurückgenommen |
| Grundlauf `:blf-policy:test` (`PseudonymEqualityDecisionTest`, `PseudonymOwnAdvantageTest`) | Wegwerfkopie aus `git archive 170926aab` | 0 | 13 Fälle grün |
| M1 bis M6 | Wegwerfkopie, je Mutation einzeln, danach mit `cmp` gegen `170926aab` zurückgenommen | siehe Mutationen | siehe Mutationen |

E2E-Targets sind nach `SPEC-542` Anm. 10 Nr. 1 nicht gefahren.

### Mutationen

| ID | Frage | Stelle · Mutation | Exit | Roter Fall |
|---|---|---|---|---|
| M1 | 1, 4 (P2) | `PseudonymEquality` · „return common.any { … }“ wird `return true` (gemeinsamer Schlüssel ohne Formvergleich) | 1 | `PseudonymEqualityDecisionTest` „P2 …“ und „P6 Ressource gegen Ziel …“; `PseudonymOwnAdvantageTest` P7, P7v, P7w; `MutationConditionReaderTest` zwei Fälle (7 von 28 rot) |
| M2 | 3, 4 (P3v) | `ReadableEqualityForms` · lesbar nur `MAC` ohne `destroyedAt` **und** ohne `retiredAt`, `revokedAt`, `compromisedFrom` | 0 | **keiner**, 5 von 5 grün (V-1) |
| M3 | 4 (Z1 bis Z4) | `DecimalChoices.widened` · gibt den Wert unverändert zurück | 1 | `NumberBranchEvaluationTest` (2), `NumberBranchRecalculationTest`; `ModelExpressionValuesTest`, `ModelDecisionTest`, `MutationConditionReaderTest` (3) |
| M4 | 5 (P7w) | `MutationModelComparison.pseudonym` · `Pending` nie gewählt | 1 | `PseudonymOwnAdvantageTest` „P7w fehlende Formen der Mutation machen den Vergleich offen“ |
| M5 | 3 (`SPEC-388` Nr. 1 b)) | `MutationReadView.equalityForms` · gesetztes Attribut ohne Eintrag nennt die Formen der Quelle | 1 | `MutationReadViewTest` „Nachherbild nennt die Gleichheitsformen der Mutation“ |
| M6 | 5 (Restrisiko 6) | `KeysWithinDeadline` · keine Liste wird zur leeren Liste | 0 | **keiner**, 5 von 5 grün (V-2) |

### Zwei Pflichtfälle nachgerechnet

**P7v** (`PseudonymOwnAdvantageTest`, `SEC-530` (b)): Regel `eq(resource.alias, subject.alias)`, eigene Identität
`D1.k1.y` mit Form `k1:y`, andere Identität vorher `D1.k1.x` mit `k1:x`. Vorher: beide Werte gespeichert,
gemeinsamer Schlüssel `k1`, `x ≠ y`, also ungleich (`SPEC-385` Nr. 4 a)), Bedingung falsch. Nachher setzt die
Änderung `D1.k2.y2`; `afterEqualityForms` nennt `k1:y` und `k2:y2`, der Wert ist also nicht offen. Das Nachherbild
nennt diese Formen, nicht `k1:x` (`SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 b)); gemeinsam ist `k1`, `y = y`, gleich,
Bedingung wahr. Vorher falsch, nachher wahr unter einer Erlaubnis: `OWN_ADVANTAGE_REJECTED`. Mit `k1:z` nachher bleibt
sie falsch: `Allow`. Fall und Spec stimmen überein.

**Z4** („gewaehlter Zweig traegt im Restausdruck den Typ des Knotens“): Verbot `eq(if(permitted, chosen, 2), 1)` mit
`chosen = if(eq(resource.name, "b"), 1, 1.0)`. `chosen` hat Zweige `INTEGER` und `DECIMAL`, also Typ `DECIMAL`
(`SPEC-460` Nr. 5), und steht in der Menge. `permitted` liest `call.*` und ist offen. Vorher `name = "b"`: Zweig `1`,
als `DECIMAL` 1; nachher `name = "c"`: Zweig `1.0`. Beide Restausdrücke `if(offen, DECIMAL 1, INTEGER 2)` sind gleich,
weil ein `DECIMAL` bei zwei Kodierungen desselben Werts gleich ist (`SPEC-386` Nr. 4 a)); kein Vorteil, `Allow`. Mit
`2` statt `1.0` ist der Aufruf `INTEGER`, die Werte `1` und `2` sind verschieden, das Verbot ist nachher nicht mehr
sicher: abgewiesen. Fall und Spec stimmen überein; M3 macht den ersten Teil rot.

## Abgleich je DoD-Punkt

Die Kästchen setzt die Verifikation nicht.

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Festlegung a) und b), Historie, ADR vor dem Code zu a) | Spec-Diff `SPEC-385` Nr. 4 a), `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 b) und 7 b), `PDS-CT-06`, `SPEC-235` Nr. 4 und 7 b), `SPEC-237` Nr. 4, `SPEC-238` Nr. 1, `SPEC-240` Nr. 3, `SPEC-460` Nr. 5, `SEC-530`, `THR-028`; drei Historienzeilen; `ARC-061`, `ARC-083`; `c57d23366` vor `a3980ed60`; Spec und ADR nach der Annahme unverändert | belegt; Nebenbefund V-6 |
| Gleichheit im Modell, `PDS-CT-06`, P1 bis P7 mit `ALLOW` und `DENY`, keine Form nach außen, jedes Glied einzeln mutiert | Fälle je Zelle vorhanden, M1, M4, M5 rot; `PDS-CT-06` gegen Testkit und PostgreSQL (`make contract-test` 561 PASS, Integrationsstempel gültig); Entscheidung ohne `D1.` und `T1.` geprüft | **nicht belegt**: M2 und M6 überleben, die Verdrahtung in der Komposition hat keinen Fall (V-1, V-2, V-3) |
| Zahlzweige in `ModelExpressionTypes`, `RuleChecker`, `ExpressionValues`, `Evaluator`, Z1 bis Z4 in Regel und Modell; T2 ohne `Grenze`-Satz | M3 rot in `blf-engine` und `blf-policy`; T2 nimmt beide Reihenfolgen an und nennt `SPEC-460` Nr. 5; jede Aufrufstelle von `Evaluator.evaluate` in Hauptquellen reicht `decimalChoices` | belegt |
| Tags, `make spec-abdeckung` Exit 0, Matrix mit Commit | Exit 0, 0 Befunde; committete Matrix nicht auf dem Stand von `170926aab`, Zweig ohne Merge von `main` | teilweise (V-5) |
| `make gates` grün; E2E an der Closure | Exit 0 (Laufbelege); der Diff ändert Dateien unter `referenzanwendung/` | belegt; **E2E an der Closure: ja** |
| Review mit Report, Nachreview des Spec-Commits | `2026-12-18-slice-556-spec.md`, `2026-12-18-slice-556-spec-nachschau.md`, `2026-12-18-slice-556-code.md` (`3d91daff8`, Verdikt blockierend) | belegt; Nachschau zu F-1 und F-2 steht aus |
| Doku `autorisierung-einrichten.md` „Bedingung“ | Sätze zu Gleichheit, Schlüsselwechsel, unbekannt und Zahlzweigen wie verlangt | belegt |
| Doku `eigenen-adapter-schreiben.md` | `equalityForms` als Pflicht, Randformen, `PDS-CT-06`, kein Filter im Adapter, `afterEqualityForms` | teilweise: Ausgang ohne Eintrag „unbekannt“ statt offen (V-4, gleich F-3) |
| Signaturstand | `signaturstand.txt` mit `equalityForms` und `afterEqualityForms`; `make port-signaturen-check` in `make gates` grün | belegt |

Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ ausschließt (Regeln mit pseudonymisiertem Vergleich, Schreiben der
Gleichheitsformen, `in`, slice-375, slice-305, slice-317).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Lesbarkeit der `MAC`-Schlüssel mit `retiredAt`, `revokedAt` oder `compromisedFrom` hat keinen Fall: Lässt der Dekorator ihre Formen weg (M2), bleibt jeder Fall grün. Nach einem Schlüsselwechsel trägt der frühere Schlüssel `retiredAt`; P1 (ii) würde produktiv unbekannt, und das Modell sähe die Gleichheit über den Wechsel nicht, die [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) zusagt. Der Fake führt `k5` mit `retiredAt`, aber keine gespeicherte Form unter ihm. | `SPEC-236` Nr. 3 a), `SPEC-388` Nr. 7 b); DoD „jedes Glied einzeln mutiert“ | `blf/core/blf-security/.../pseudonym/ReadableEqualityForms.kt` · „it.purpose == KeyPurpose.MAC && it.destroyedAt == null“ | ja — M2, `make test` | Tragende Stelle ohne Fall |
| V-2 | MEDIUM | Bestätigt F-2 durch Mutation: Wird „keine Liste“ zur leeren Liste (M6), bleibt `ReadableEqualityFormsTest` grün; die Randform aus `SPEC-388` Nr. 7 b) und aus der Erwartung von P3v („liefert nichts“) hat keinen Fall. | `SPEC-388` Nr. 7 b); slice-556 §3 P3v | `blf/core/blf-security/.../frist/KeysWithinDeadline.kt` · „keys?.let { java.util.List.copyOf(it) }“ | ja — M6, `make test` | Tragende Stelle ohne Fall |
| V-3 | MEDIUM | Bestätigt F-1 statisch: Außer `ReadableEqualityFormsTest` nennt keine Testquelle `ReadableEqualityForms`; die Spalte Mutation von P3v („kein Dekorator: … Fall rot“) hat für die Kompositionen keinen roten Fall. Restrisiko (5) ist damit ein Befund, keine Grenze. | `SPEC-388` Nr. 7 b), `SPEC-240` Nr. 3; slice-556 §3 P3v | `referenzanwendung/.../komposition/Basiskomposition.kt` · „ReadableEqualityForms(PostgresPolicyDataSource(checkNotNull(registry).snapshots), pseudonymKeys)“ | ja — Mutation der Zeile, `make test` | Tragende Stelle ohne Fall |
| V-4 | LOW | Die Doku nennt den Vergleich nach einer Änderung ohne Eintrag in `afterEqualityForms` „unbekannt“; `SPEC-386` Nr. 4 a) legt „offen, nicht unbekannt“ fest, und der Code folgt der Spec (M4). Gleich F-3. | `SPEC-386` Nr. 4 a); [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `docs/user/eigenen-adapter-schreiben.md` · „fehlt ein Eintrag, ist ein Vergleich über das Attribut nach der Änderung unbekannt“ | nein | Doku nennt anderen Ausgang als die Spezifikation |
| V-5 | LOW | Die committete Matrix (`3c00cd498`) führt `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` als „nicht bewertet“ mit „Eingangshash weicht ab“; `make spec-abdeckung` auf `170926aab` nennt beide „Einheit PASS“. Der Zweig enthält keinen Merge von `main`, und `main` ist seit `9471ccd59` weitergegangen. | DoD „Matrix … erzeugt nach dem letzten Merge von `main`“; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | `docs/developer/spec-abdeckung.md` · „Eingangshash weicht ab“ | ja — `make spec-abdeckung`, `git diff` | Erzeugtes Artefakt älter als der Stand |
| V-6 | INFO | Die Geschichte von [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) führt allein „Proposed“, der Kopf „Accepted“; der Slice nennt sie in „Bezug“ und DoD weiter „(Proposed)“. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR (MADR) | `docs/plan/adr/0123-…` · „Proposed \| slice-556“ | nein | Status an zwei Stellen verschieden |
| V-7 | INFO | Die Dateitabelle nennt `TenantModelPolicyTest` und `PostgresPolicyDataSourceTest` als „update“; beide sind unverändert, weil sie die Sicht delegieren bzw. keine eigene bilden. Ohne Wirkung. | slice-556 §3 | slice-556 §3 · „Umsetzungen der Lesesicht in Test- und Beispielquellen“ | ja — `git diff --stat` | Plan nennt Datei, die der Diff nicht ändert |
| V-8 | INFO | Die Restrisiken (1), (2) und (8) stehen nicht in §6, sondern im Bericht des Implementers. (1) `BlfObjectPolicyData` wirft `PORT_NOT_CONFIGURED`: zulässige Grenze, keine Komposition nutzt sie als Quelle. (2) `BlfModelComposition` ohne Provider: zulässige Grenze, fail-closed mit `POLICY_UNAVAILABLE`, ohne pseudonymisierte Attribute unerreichbar. (8) Abfrage und Erklärung ohne Fall: zulässige Grenze, `PolicyQueryPort` hat keine Umsetzung; die Erwartung „Abfrage `POLICY_UNAVAILABLE`“ aus P3v ist hier unerreichbar und gehört mit Folge-Slice (slice-514) in §6 und §7. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | slice-556 §6 · „Risiken und offene Punkte“ | nein | Grenze ohne Eintrag im Plan |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `PseudonymEquality`, `ModelEvaluation`, `MutationCondition`, `MutationModelComparison` gegen `SPEC-385` Nr. 4 a) und `SPEC-386` Nr. 4 a) | geprüft, ohne Befund; ein vorgeschlagener Wert (P6, `SEC-530` (a)) fragt die Sicht nicht, `Pseudonym.toString` trägt keine Form |
| Zellen P1 bis P7, P3v, P7v, P7w, Z1 bis Z4 gegen die Fälle in §3 | geprüft; jede Zelle hat ihren Fall, P1 bis P6 mit Erlaubnis und Verbot; Lücken allein V-1 bis V-3 |
| `MutationReadView`, Erzeuger von `PlannedObjectChange` gegen `SPEC-388` Nr. 1 b) und `SPEC-235` Nr. 4 | geprüft, ohne Befund; der Schreibweg der Engine weist weiter ab, das Feld ist leer, die Grenze steht in §6 |
| `ReadableEqualityForms`, `KeysWithinDeadline` gegen [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 3, `ARC-061`, `ARC-083`, `ARCH-NEG-11` | geprüft; `keys` im Lesepfad allein über `frist`, Restfrist in `withinPolicyBudget`, Ausfall nicht gehalten; Befunde V-1, V-2 |
| Kompositionen: Policy, Vergleich und Vorschau erhalten dieselbe dekorierte Quelle | geprüft, ohne Befund im Verhalten; der Fall fehlt (V-3) |
| `PostgresRegisteredObjectStore.equalityForms`, `PDS-CT-06` | geprüft, ohne Befund; Mandant, Sortierung `COLLATE "C"`, kein Filter; der Vertragsfall deckt jede Randform der Tabelle |
| `RuleChecker`, `ModelExpressionTypes`, `DecimalChoices`, `Evaluator`, Weg der Menge | geprüft, ohne Befund |
| Fall → Ziel (zwei Fälle) | geprüft; alte Namen fehlen, Ziele und Reste vorhanden, `make umzugsbilanz` 0 Befunde |
| „Gelesen wurden“ zu b) | geprüft, ohne Befund |
| DoD gegen „Ausdrücklich NICHT“ | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (dreimal; `BEO-ALL/tragende-stelle-ohne-fall`) · Doku
nennt anderen Ausgang als die Spezifikation · Erzeugtes Artefakt älter als der Stand · Status an zwei Stellen
verschieden · Plan nennt Datei, die der Diff nicht ändert · Grenze ohne Eintrag im Plan

## Verdikt

**Merge-blockierend:** ja. Die DoD-Zeile „Gleichheit im Modell“ ist nicht erfüllt: Ihr Glied „jedes Glied einzeln
mutiert“ hält nicht, M2 und M6 überleben. Das Verhalten folgt an allen geprüften Stellen der Spezifikation; es fehlen
Fälle. Weil V-1 eine weitere Instanz derselben Klasse ist wie F-1 und F-2 des Code-Reviews, verlangt dieser Bericht
die vollständige Abdeckung der Klasse im Dekorator statt Einzelkorrekturen: jede Randform der Lesbarkeit aus
`SPEC-236` Nr. 3 a) (Zweck, `destroyedAt`, nicht genannt, lesbar trotz `retiredAt`, `revokedAt` oder
`compromisedFrom`), jede Randform von `keys` aus `SPEC-388` Nr. 7 b) (Wurf, Ablauf, keine Liste) und jede Quelle, die
eine Komposition Policy, Vergleich vorher und nachher und Vorschau übergibt. V-4 und V-5 sind im selben Slice zu
beheben, V-5 nach dem Merge von `main`.

**E2E an der Closure:** ja — der Diff ändert Dateien unter `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7).

**Übergabe:** V-1 bis V-5 an den Implementer, V-6 bis V-8 an den Planner für §6 und §7. Die Klassen gehen in die
Closure §7.
