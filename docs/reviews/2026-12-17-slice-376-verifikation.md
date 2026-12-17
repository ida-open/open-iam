# Verifikation zu Slice 376 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Plan.

**Gegenstand:** `slice-376`, Prüfstand `247bbbb31` (Code, Fälle, Matrix und Stempel; `main` bis `64eaa31d3`
hereingemergt). Nach dem Start dieses Laufs kamen `9bb88e858` (Code-Review) und `55e7374f5` (Festlegung zu F-4 des
Reviews, Nacharbeit 4) in den Zweig. Sie ändern Plan und `SPEC-041` d), keinen Code; die Nacharbeit 4 ist nicht
Gegenstand dieses Berichts.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17.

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

- `slice-376` §1 (mit Planänderung 2026-12-17), §2, §3 (Matrix, Festlegung des Architects, Gesehen rot) und §6.
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) alle Absätze und
  Kriterien, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- `SPEC-041` a) bis i), `SPEC-382` Nr. 1 b), `SPEC-385` Nr. 5 und 6, `SPEC-386` Nr. 5, `SPEC-388` Nr. 1 a) und d),
  `SPEC-463` Nr. 1 bis 7.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5.
- `AGENTS.md` §3 und §6, `.claude/commands/implement-slice.md` Schritte 18, 19 und 22.

## Abgleich mit der Definition of Done

| Liefer-Punkt | Bestätigt | Beleg |
|---|---|---|
| Festlegung | ja | `SPEC-041` d) nennt kanonische Form, Lesbarkeit, `formatVersion`, `packageId` und `version` als Teil der Prüfung des `digest` beim Laden, mit Verweis auf e) und i), als **Lesart** zu [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) mit Beschreibung und Negative; Zeile in der Historie; „Keine ADR“ begründet. Die Lesart steht unten als Frage. |
| Laden | teilweise | L0 bis L6 nachgerechnet (unten). Die Prüfung von `formatVersion` (L5) ist nicht isoliert (F-2). Die Form ist an zwei Ladestellen der Regelpakete nicht geprüft, die die geschlossene Menge als passend führt (F-1). |
| Ausfall der Sicht | ja | S1 bis S5, G0/G1 und P1 nachgerechnet; die Probe aus slice-330 §6 selbst gefahren, rot. Fünf Glieder ohne Beleg im Plan selbst mutiert, alle rot (F-4). |
| Tags | ja, mit F-3 | Tags gegen den Rumpf gelesen; `make spec-abdeckung` selbst gefahren: Exit 0, `0 Befunde`, Matrix unverändert. Der Matrix-Commit `247bbbb31` liegt nach dem Merge `b9313fe50`. |
| `make gates` grün | ja | `.harness/state/gates-passed.head` nennt `247bbbb31`. `make stempel-check` selbst gefahren: Exit 0, keine Integrations- oder Generator-Einheit ohne gültigen Stempel. E2E nicht gefahren ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), Closure). |
| Review | ja | `docs/reviews/2026-12-17-slice-376-review.md` liegt vor (`9bb88e858`). |
| Closure-Pflichten | offen | Closure-Notiz, Register, Ausgänge der Risiken und Paarungen gehören der Closure. |

Abgleich mit den Listen des Plans: Der Plan führt keine Liste „Benannt statt gebaut“. Keine DoD-Zeile sagt zu, was
„Ausdrücklich NICHT“ ausschließt (`checkCandidate`, Weg des Audit-Ereignisses, Unterschriften, `installationId`,
`scope`). Die Planänderung 2026-12-17 (`blf-process`, Guard) steht vor dem Code (`3e08ad42e` vor `64bb7f0af`).

### Nachrechnung der Fälle in `TenantModelPolicyTest`

Aufbau: `stand(model(readAll))` schreibt `formatVersion "1"`, `packageId "model"`, `version "1"` und `policyModel` in
kanonischer Form, der Stand trägt `sha256` dieser Bytes. `checkedEnvelope` vergleicht `packageId`, `version`, den
Digest der kanonischen Form (`PackageEnvelope.digest`) und Gleichheit von gespeichertem Text und kanonischer Form;
`PackageEnvelope.read` wirft vorher für kein Objekt, `formatVersion` und ungültige Kennungen.

| Zelle | Zustand nach Aufbau | Erste scheiternde Prüfung | Orakel | Fall |
|---|---|---|---|---|
| L0 | Stand und Inhalt gleich | keine | `ALLOW`, `model` gesetzt, kein `rejectedStand` | in L1 und L1b als Kontrolle |
| L1 | Digest `sha256:0…0` bzw. Digest der Form mit `": "` | Digest | `FAILED`, `POLICY_UNAVAILABLE`, `rejectedStand(model, 1, Stand-Digest)`; `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` | stimmt |
| L1a | Inhalt `other`/`2`, Stand `model`/`1` | `packageId` (Digest, `version` weichen auch ab) | wie L1 | stimmt |
| L1b | wie L1 über `mutationModel`, `activeReadReferences` | Digest | `RejectedModelLoad` mit Stand und Code | stimmt |
| L2 | Stand `other`, Digest passt | allein `packageId` | wie L1 mit `rejectedStand(other, 1, …)` | stimmt, isoliert |
| L3 | Stand `version 2`, Digest passt | allein `version` | wie L2 | stimmt, isoliert |
| L4 | erster `:` mit Leerzeichen, Digest der kanonischen Form passt | allein Form | wie L2 | stimmt, isoliert |
| L5 kein Objekt | Inhalt `[]` | `PackageEnvelope.read` | wie L2 | stimmt; Digest passt nicht (F-2) |
| L5 `formatVersion` | `"2"` im Inhalt, Stand-Digest des Originals | `formatVersion`, danach auch Digest | wie L2 | stimmt, nicht isoliert (F-2) |
| L6 | Regel auf Typ `invoice`, nicht im Snapshot; Digest passt | `reader.read` | `FAILED`, `POLICY_UNAVAILABLE`, ohne `rejectedStand` (`SPEC-385` Nr. 6) | stimmt |

S1 bis S3: `Failing` wirft beim Lesen eines Objekts; jede `BlfException` und `IllegalStateException` ergeben
`POLICY_UNAVAILABLE`, `TransactionFailed`, `ScopeViolation` und `StackOverflowError` erreichen den Aufrufer
(`SPEC-382` Nr. 1 b)). S4: `count` bzw. `relations` werfen `POLICY_LIMIT_EXCEEDED`; die Kontrolle `ALLOW` über
denselben Weg zeigt, dass beide Aufrufe erreicht werden. S5: `withinPolicyBudget` wirft vor der Arbeit. G1: Sicht
(`find`, `relations`) und `EffectiveRoleSource.unended` werfen beide Codes, Ergebnis `Reject(POLICY_UNAVAILABLE)`
(`SPEC-388` Nr. 1 a)). P1: `standContent` liefert den Inhalt `p`/`1` unter dem Stand `q`/`1` bzw. `p`/`2`, Digest
passt; `RejectedRulePackageLoad` mit dem Stand, keine Instanz, Kontrolle legt eine an (`SPEC-041` d), e)).

## Mutationen

In einer Wegwerfkopie des committeten Stands (`worktree-add.sh`, danach Kopie und Zweig entfernt), je Mutation
allein, Gradle-Test des Moduls unter `systemd-run` mit 4 GiB.

| Mutation | Rot | Im Plan |
|---|---|---|
| `outcome` des Guards nach dem Code der `BlfException` statt nach dem Typ | G1 „Grenz- und Vorteilscode aus Sicht oder Rollen …“; `GuardPreviewTest` grün | ja |
| `checkedEnvelope` ohne Abgleich der Form | L4 („Paket Version Form …“, Meldung `L4 Form`) | ja |
| `checkedEnvelope` ohne Abgleich von `packageId` | L2 (`L2 packageId`); L1a bleibt rot über den Digest | ja |
| `ProcessKernel.definitions` ohne Abgleich von `packageId` | P1 | ja |
| `ProcessKernel.definitions` ohne Abgleich von `version` | P1 | ja |
| `attempt` übernimmt `POLICY_LIMIT_EXCEEDED` nach dem Code (Probe aus slice-330 §6) | S2, S4, S5 (drei Fälle) | nein |
| `ModelEvaluation.step` wirft allgemeine `BlfException` | sieben Fälle `ModelPathDecisionTest`, ein Fall `TypeQuestionPrecedenceTest` | nein |
| `ExpressionValues.checkValueBytes` wirft allgemeine `BlfException` | zwei Fälle `ModelPathDecisionTest`, ein Fall `ModelConditionNestingTest` | nein |
| `ModelPath` (Tiefe) wirft allgemeine `BlfException` | vier Fälle `ModelPathDecisionTest` | nein |

Unmutiert: `TenantModelPolicyTest` 19, `RightsChangeGuardTest` 18 und `ProcessKernelTest` 17 Fälle grün. Die letzten
drei Zeilen liefen auf `55e7374f5`; der Code dort gleicht `247bbbb31`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SPEC-041` d) zählt die kanonische Form zur Prüfung beim Laden. `RuleStands.verify` und `ProcessKernel.definitions` vergleichen `read.digest`, den Digest der neu gebildeten kanonischen Form, nie den gespeicherten Text; ein nicht kanonischer Inhalt mit passendem Digest besteht. Die geschlossene Menge in §3 führt `RuleStands.verify` als „passt“ und `ProcessKernel` nur mit `packageId` und `version`; auch die Nacharbeit 4 nennt die Form dort nicht. Im ausgelieferten Katalog hält der Hash der gespeicherten Bytes (`PackageContentReader.canonical`) die Form. | `SPEC-041` d); [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RuleStands.kt` · `read.digest != stand.digest ||`; `ProcessKernel.kt` · `content.stand.digest != digest \|\| read.digest != digest` | ja — Fall mit Inhalt in nicht kanonischer Form unter passendem Digest über einen eigenen `CatalogView` | Prüfung beim Laden nicht an jeder Ladestelle |
| F-2 | MEDIUM | Die Zelle L5 `formatVersion` isoliert ihre Prüfung nicht: Der Stand behält den Digest des Originals, ohne die Prüfung in `PackageEnvelope.read` weist der Digest ab, und der Fall bleibt grün. Das KDoc sagt „Der Digest des Stands passt in jedem Fall zur kanonischen Form des Inhalts“; für beide L5-Fälle stimmt das nicht. Deckt sich mit F-2 des Code-Reviews. | DoD Laden („je Prüfung der Matrix“); `AGENTS.md` §3.7 | `TenantModelPolicyTest.kt` · `"L5 formatVersion" to active.copy(` | ja — Stand mit dem Digest des geänderten Inhalts, Mutation ohne Prüfung von `formatVersion` muss rot sein | Zelle ohne isolierende Vorbedingung |
| F-3 | LOW | Die Tags zu [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) im Fall zum Digest und im Fall zu Paket, Version und Form nennen kein Kriterium; die Matrix zählt sie ohne Kriterium und führt das Kriterium Negative weiter ohne Fall. §3 ordnet L1 bis L5 dem Negative-Kriterium zu. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1; Sensor `make spec-abdeckung` §Der Tag | `TenantModelPolicyTest.kt` · „manipulierter Stand wird nicht ausgewertet“; `docs/developer/spec-abdeckung.md` · Zeile „Negative“ ohne Fall | ja — `make spec-abdeckung` | Tag ohne Kriterium |
| F-4 | INFO | Die Liste „Gesehen rot“ in §3 nennt die Probe aus slice-330 §6 nicht, die DoD-Punkt 3 verlangt, und keine Mutation der drei Wurfstellen der Auswertung und von `attempt`. Selbst gefahren: alle rot (Tabelle Mutationen). | DoD Ausfall der Sicht | Plan §3 · „Gesehen rot, je Mutation am committeten Stand“ | ja — Tabelle oben | Mutation ohne Beleg im Plan |
| F-5 | LOW | „Boundary und Negative der Bezüge“ nennt von [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) allein das erste Negative. Boundary, Boundary (Freigabeschlüssel), Negative (Freigabeschlüssel), (Unterschriften), (früherer Stand) und (anderer Mandant) haben weder Fall noch Zeile. | Auftrag dieser Verifikation | Plan §3 · „Boundary und Negative der Bezüge“ | nein — Lesen | Kriterien des Bezugs nicht vollständig zugeordnet |
| F-6 | INFO | §6 sagt, im Zweig seien die Dateien des Stempels `test-blf-persistence-postgresql-jdk21` entfernt. Nach dem Merge von `main` (slice-486) liegen sie gleich `main` vor; der Ausgang gehört an die Closure. | Plan §6 | Plan §6 · „Im Zweig sind die beiden Dateien des Stempels“ | ja — `git diff main...247bbbb31 -- stempel/` ist leer für das Modul | Zustandsangabe nach Merge veraltet |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `TenantModelPolicy.checkedActive` und `attempt` | geprüft; `RejectedModelLoad` mit Stand und `RULE_PACKAGE_INTEGRITY_FAILED` für L1 bis L5, `reader.read` ohne Stand, `checkCandidate` unverändert |
| `ModelRightsChangeGuard.outcome` und `open` | geprüft; Codes allein nach Typ; `open` wirft für L1 bis L5 jetzt `RejectedModelLoad`, die Aufrufer in `blf-engine` fangen sie (`ObjectTransactions.executePrepared`, `RecalculationRunner`) |
| Kopf gegen Diff | geprüft; geändert ist allein `SPEC-041` d) samt Historie, im Kopf; `SPEC-382` Nr. 1 b) zitiert die DoD, im Kopf; `SPEC-388` Nr. 1 und `SPEC-463` stehen unter „Gelesen wurden“ |
| §3-Tabelle gegen geänderte Dateien | geprüft, jede Datei des Diffs hat ihre Zeile |
| `@spec`-Tags der neuen und geänderten Fälle | geprüft; Stellen und Freitext decken den Rumpf, außer F-3 |
| Spezifikation gegen Referenz-Richtung | geprüft; `SPEC-041` d) und die Historie verweisen allein auf [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) |
| Architektur-Sicht und Nutzerdoku | geprüft; `spec/architecture.md` und `docs/user/regelpakete.md` bleiben stimmig |
| Stempel | `make stempel-check` Exit 0, Integration ohne Befund |

## Frage an den Menschen: Lesart in `SPEC-041` d)

Die Lesart ist als solche markiert und verweist auf Beschreibung und Negative von
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete). Zu entscheiden ist:

1. Gilt ein gespeicherter Stand, dessen Inhalt nicht kanonisch, nicht lesbar oder mit anderem `packageId` bzw. anderer
   `version` als der Stand vorliegt, als „nach Freigabe manipuliert“, mit Abweisung und Audit beim Laden?
2. Seit `55e7374f5` ist eine Abweisung durch den Inhaltsleser bei nachgewiesenem `digest` „nicht ladbar“ ohne Audit.
   Das Negative von
   [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
   nennt auch ein Paket, das „einen nicht zugelassenen Operator“ enthält, beim Laden mit Audit. Ein freigegebener
   Stand mit einem Operator, den eine spätere Fassung nicht mehr zulässt, fiele unter den Leser und würde nicht
   auditiert. Trägt die Lesart das, oder braucht es einen Change Request?

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Prüfung beim Laden nicht an jeder Ladestelle · Zelle ohne isolierende Vorbedingung
· Tag ohne Kriterium · Mutation ohne Beleg im Plan · Kriterien des Bezugs nicht vollständig zugeordnet · Zustandsangabe
nach Merge veraltet

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2. Beide schließt der Slice mit seinen Mitteln: F-2 mit einem Stand-Digest
des geänderten Inhalts, F-1 mit dem Abgleich der Form an beiden Stellen oder als akzeptiertes Negativ mit Grund in §7,
am besten zusammen mit der Nacharbeit 4, die dieselben Stellen ändert. Die Nacharbeit 4 und der Spec-Commit
`55e7374f5` brauchen eine Nachverifikation und, als Spec-Commit nach dem Review, ein unabhängiges Review.

**Übergabe:** Findings an den Implementer, F-1 zusätzlich an den Architect, weil die geschlossene Menge seine
Festlegung ist; die Frage zur Lesart an den Menschen; die Klassen in die Closure §7.
