# Review-Report: slice-178 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation nach Modul 11. Der Lauf prüft gegen DoD, Plan und Spec, nicht gegen den Diff.

**Gegenstand:** `slice-178`, Liefer-Punkt 1 (`RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort`,
`AccessGrantPort`). Stand `origin/main` = `85c6f395`. Das ist derselbe Stand, den w3 meldet.

**Skill:** Verifier (Modul 11) · **Modell:** Sonnet 5.5 · **Datum:** 2026-12-04
**Maschine:** andere Maschine als der Bauer — der Bauer ist w3, die Verifikation läuft auf w1.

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

- Plan `slice-178` §1 bis §3, §6, §8
- `slice-194` und `slice-195` (beide in `open/`)
- `wave-002-ports`
- Review-Report `2026-12-04-slice-178-review`: 0 HIGH, 5 MEDIUM, 7 LOW, 3 INFO
- `SPEC-126`, `SPEC-299`, `SPEC-300` Nr. 6, `SPEC-308`, `SPEC-309`, `SPEC-314`, `SPEC-423`, `SPEC-424`, `SPEC-441`
  Nr. 4 e), `SPEC-443`
- [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Proposed),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md)
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6

**Eigene Läufe im Wegwerf-Worktree `../open-iam-ver178`:**

- `bash tools/repo/gradle.sh contract` auf `85c6f395`: `BUILD SUCCESSFUL`.
  - `open-iam-testing` PASS mit 54 Befunden, `blf-testing` PASS mit 330. Zusammen 384, wie von w3 gemeldet.
  - 35 der 54 sind die Szenarien von slice-178 (12 `ROL-SC`, 7 `ASG-SC`, 11 `OFR-SC`, 5 `GRT-SC`).
  - Der Lauf schließt `ViolationTests` ein (371 Tests, 0 Fehler).
- 4 Mutationen, je mit `gradle.sh contract`, Ergebnisse unter V-1 bis V-3.
- `make docs-check-host`: 0 Befunde.
- Nicht gefahren, wie beauftragt: `make gates`, Docker und die Durchstiche.
  - Das grüne `make gates` ist damit allein w3s Aussage und nicht von mir belegt.
  - Der `make gates`-Beleg liegt im Plan nicht vor, denn §7 ist bis zur Closure offen.
- Der Worktree ist entfernt, nichts wurde committet oder gepusht.
- Hinweis: Mein `compileTestKotlin` für `blf-testing` druckte `w:`-Warnungen mit Pfaden aus
  `/Development/open-iam-ver171`. Beide Worktrees stehen auf demselben Stand `85c6f395`, daher ist die Aussage
  unberührt. Die Herkunft der Warnzeilen habe ich nicht geklärt.

## Durchstich-Beleg

Maßgeblich sind [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
`AGENTS.md` §6.

`git diff --stat 627a663f..HEAD` ändert außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und
Markdown nur diese Dateien:

- `harness/README.md` (Markdown)
- 13 Dateien unter `blf/testing/blf-testing` (slice-171)
- 15 Dateien unter `iam/testing/open-iam-testing` (slice-178)

Kein Skript, Build-File oder Produktionsmodul ist dabei. Die Durchstich-Skripte und -Targets nennen weder
`open-iam-testing` noch `blf-testing`. Nur `settings.gradle.kts`, `gradle.sh`, `contract-test*.sh` und `.a-check.yml`
führen sie, und diese Dateien sind unverändert. Der Beleg Exit 0 auf `627a663f` trägt auf dem verifizierten Stand. Ich
habe ihn nicht neu gefahren und nicht gesehen; ich stütze mich auf w3s Meldung und die Diff-Analyse.

Eine Belegform nach `AGENTS.md` §6 liegt im Plan noch nicht vor, weil §7 offen ist. Sie muss in die Closure-Notiz:
Commit auf dem Hauptzweig, Hinweis auf den Rebase-Vorgänger und die Dateien seit dem belegten Stand.

## DoD je Zeile

| DoD-Zeile | Befund |
|---|---|
| 1. Zugriff und Rollen, je Port ein Satz Szenarien, grün und rot | **erfüllt, Teil-Vermerk-Klausel mit Befund (V-1).** 35 Szenarien, Kennungen und `portId` stimmen mit der Tabelle §3 und `ContractGateTest.expectedFixtures` überein. Die Menge der Teil-Vermerke (`ROL`/`OFR` 3, 5, 6, 7, 10, 11; `ASG` 1, 2, 5, 6, 7; `GRT` 1 bis 5) deckt sich mit der Spalte „Teil-Vermerk“ der Tabelle. Der Katalog ist mengengleich geprüft, `ViolationTests` ist grün. |
| 2. Governance, Provisionierung und Bestandsaufnahme „nicht gebaut“ | **Einschränkung steht, Träger tragen.** `slice-194` (Governance) und `slice-195` (Provisionierung) liegen in `open/` und nennen ihre Ports und `SPEC`-Stellen. Der Plan weist sie in §3 und §1 als Träger aus; auch `wave-002-ports` führt die Zeile mit „vier von dreizehn“. Zu den Zeilen siehe V-4 und V-5. |
| 3. `make gates` grün | Von mir nicht neu gefahren (Auftrag). Beleg ausstehend: Zusage von w3, `make test` und `contract` sind selbst grün. |
| 4. Review durchgeführt, Report liegt vor | erfüllt (`docs/reviews/2026-12-04-slice-178-review.md`). |
| 5. Doku-Update | `harness/README.md` (Zeile `make contract-test` mit [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) und [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)) und `bauen-und-testen.md` sind nachgezogen. `make docs-check-host` ist grün. |
| 6. bis 9. Closure-Pflichten | Bewusst offen bis zur Closure. §7 und §6 tragen „offen“. Das ist bis zur Closure korrekt. |

### Review-Findings (Stichprobe der Behebung)

| Finding | Stand |
|---|---|
| F-1 | behoben: `GRT-SC-05` trägt jetzt „ohne die Form der commandId“. |
| F-2 | behoben: `readsAChange` liest alle vier Zustände. |
| F-3 | behoben: Verletzungen für `propose`, `withdraw`, `revoke` und `assignments` im Katalog. |
| F-4 | behoben: `UNSIGNED_ID_ORDER`, `LIST_SIGNED_ORDER`, Architect-Frage 13. |
| F-5 | Träger für Punkt 2 und 3 liegen vor. Der Träger der Architect-Fragen ist als „folgt nach der Verifikation“ benannt, aber noch ohne Kennung. |
| F-6 | behoben: `DECIDE_FOUR_EYES_BEFORE_STATE`. |
| F-7 | behoben: Lesart im Teil-Vermerk und in der Tabelle. |
| F-8 | behoben: Fragen 14 und 15. |
| F-9 | teilweise behoben (V-5). |
| F-10 | behoben. |
| F-11 | behoben. |
| F-12 | behoben: „fünf“ im Plan. |
| F-15 | unverändert INFO. |

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v<X.Y.Z>` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill
— Tag einsetzen, denn diese Zeile wandert in den eingefrorenen Report.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Geltung der `commandId` (je Principal und je Operation) hält kein Szenario von `ASG-SC-06` und `GRT-SC-05`; die Zeile nennt „SPEC-443 Nr. 2 bis 4“ als Quelle. Mutation M4 (Schlüssel des `CommandLog` ohne `issuer`, `principalId`, aber mit Operation) überlebt: `ContractGateTest` bleibt grün. Der Teil-Vermerk dieser Szenarien nennt nur „ohne die Form“. Die Geltung je Operation fehlt auch bei `ROL-SC-09` und `OFR-SC-09`, die gar keinen Vermerk tragen. M3 (Schlüssel ohne Operation) überlebt dort ebenfalls. Die DoD sagt zu, was ein Szenario nicht prüft, stehe als Teil-Vermerk im Bericht. | `SPEC-443` Nr. 2; DoD-Zeile 1 | `RoleAssignmentContract.kt` · `IamCase("ASG-SC-06", ::repeatsByCommandId)`; `AccessGrantContract.kt` · `IamCase("GRT-SC-05", …)`; `ChangeScenarios.kt` · `repeatsByCommandId` | ja, Mutation M3 und M4: `ContractGateTest` 4 von 4 grün, `ViolationTests` rot allein an `DECIDE_REPLAY_RECHECKS_STATE`, einem Seiteneffekt des Schlüssels | Teil-Vermerk sagt weniger als nicht gefahren wird |
| V-2 | LOW | Eine bestehende `SCHEDULED`-Zuweisung derselben Rolle blockiert `assign` nicht gegen den Vertrag (`SPEC-309` Nr. 1 b), Nr. 3 e): „nicht `ENDED`“). Mutation M2 (`checkExisting` zählt nur `ACTIVE`) überlebt (375 Tests, 0 Fehler). `ASG-SC-02` prüft die Doppelzuweisung nur mit `ACTIVE`; der Teil-Vermerk nennt das nicht. | `SPEC-309` Nr. 1 b), Nr. 3 e) | `RoleAssignmentContract.kt` · `refused("assign einer bestehenden Zuweisung")` | ja, Mutation M2 | Zusage ohne Fall |
| V-3 | LOW | Ein `REJECTED`-Vorschlag blockiert weitere Vorschläge nicht. Mutation M1 (`isOpen` zählt `REJECTED` als offen) lässt jeden Fall grün. Nur der Katalog-Test `PENDING_BLOCKS_CREATE` färbt sich anders, ein Zufallstreffer über die Zeilenmenge. Der Plan sagt „höchstens ein offener Vorschlag“ (`SPEC-308` Nr. 2 a) „`PENDING`“). `ROL-SC-06` und `OFR-SC-06` prüfen die Freigabe nur nach `WITHDRAWN`. | `SPEC-308` Nr. 2 a) | `ChangeScenarios.kt` · `allowsOnePendingChange` | ja, Mutation M1 | Zusage ohne Fall |
| V-4 | MEDIUM | Die „In Punkt 1“-Liste unter „Benannt statt gebaut“ hat keinen Träger. Sie nennt `ROLE_IN_USE`, Selbstbenennung und Vorteil, Mehrnutzerrechte, Ruheeintrag, Neuberechnungsauftrag, Audit, Ereignisse, `AssignmentGate`, die Funktionstrennung der Zuweisung, die Zeitsteuerung (`SPEC-315` Nr. 4 bis 7), `ACCESS_OFFER_IN_USE`, die Zugriffsschranke (`SPEC-424` Nr. 2 bis 3) und das Mandanten-Szenario von `access-grant`. Der Kopf der Liste nennt als Träger allein `slice-194` und `slice-195`; die nennen diese Punkte nicht (`grep` ohne Treffer). Einzig die Fehlercodes verweisen auf `wave-005-iam`. Das ist dieselbe Klasse wie `BEO-ALL/benannt-statt-gebaut-ohne-traeger`, die der Plan in §8 selbst zitiert. | DoD-Zeile 1 gegen „Benannt statt gebaut“; `SPEC-299` Nr. 2 b) | Plan §3 · `In Punkt 1: die eigene Rolle des Freigebenden …` | ja, `grep` in `open/` und `next/` | benannt statt gebaut ohne Träger |
| V-5 | LOW | Ziel, Titel und Dateiname sagen weiter „dreizehn“, die DoD liefert vier. DoD-Zeile 2 ist ein Haken auf „nicht gebaut“; Modul 5 sagt, ein Haken auf etwas Nicht-Geliefertes behaupte eine Lieferung, und die Zeile zählt gegen die Grenze von drei Liefer-Punkten. Die neun Ports stehen nicht in der Liste „Ausdrücklich NICHT“, nur im Fließtext von §1. Der Rest von F-9 ist nur zur Hälfte behoben (Satz zwei von §1 und die Wellen-Zeile). | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt | Plan Titel, §1 Ziel und DoD-Zeile 2 | nein | Plan/DoD hinter den Entscheiden |
| V-6 | LOW | Die Lesart zu Frage 5 („`REJECT` durch den Vorschlagenden ist zulässig“) ist als offene Architect-Frage geführt. Die Tabelle in `SPEC-308` Nr. 2 nennt bei `REJECT` allein `role.change.approve`, und die Vier-Augen-Regel nur bei `APPROVE`. `SPEC-308` Nr. 3 sagt „bei `APPROVE` … Vier-Augen-Regel“. Die Spec liest sie; die Frage ist keine Lücke, sondern eine Bestätigung (Randfall zu Frage 13 bis 15, siehe unten). | `SPEC-308` Nr. 2 (Tabelle), Nr. 3 | Plan §3 Architect-Frage 5 | nein | Frage ohne Lücke |
| V-7 | INFO | Architect-Frage 13: Die Spec liest sie, die Lücke ist ein fehlender Querverweis. Siehe Abschnitt „Fragen 13 bis 15“. | `SPEC-441` Nr. 4 e), `SPEC-314` Nr. 8 e) | Plan §3 Frage 13 | nein | Frage ohne Lücke |
| V-8 | INFO | Architect-Frage 15 ist zu weit gefasst: Die Aussage „die Spezifikation legt beides nicht fest“ stimmt für den Fremdmandanten nicht. Siehe Abschnitt „Fragen 13 bis 15“. | `SPEC-300` Nr. 6, `SPEC-126` | Plan §3 Frage 15 | nein | Frage ohne Lücke |

### Fragen 13 bis 15: Spec-Lücke oder von der Spec gelesen

**Frage 13 (Ordnung der Kennungen) — von der Spec gelesen, keine Lücke.** `SPEC-441` Nr. 4 e)
(`spec/specification.md` Zeile 1120) legt allgemein fest: „Eine Kennung ordnet als vorzeichenlose Folge ihrer 16 Bytes,
ebenso die Textform in Kleinbuchstaben; jeder Speicher und jedes Testdoppel hält diese Ordnung.“ Der Satz hängt zwar an
`bySource` und `byTarget`, ist aber eine Eigenschaft der Kennung. `SPEC-314` Nr. 8 e) (Zeile 16124) ordnet „aufsteigend
nach der Kennung ihres Eintrags“. Beide Stellen sagen zusammen genau die Lesart der Szenarien; das PERS-CT-20-Beispiel
(Zeile 1362) bestätigt sie mit `0x7f` vor `0x80`. Es fehlt allenfalls ein Querverweis in `SPEC-314` Nr. 8 e). Ein
Wächter-Wert für den Architect ist das nicht. Die Szenarien dürfen die vorzeichenlose Ordnung als Orakel führen. Die
Frage gehört dann aus der Architect-Liste hinaus oder als Anmerkung zum Querverweis geführt.

**Frage 14 (`UPDATE` mit abweichender `relationTypeId`) — echte, enge Lücke.** `SPEC-423` Nr. 1 b) sagt nur „`UPDATE`
ändert `relationTypeId` nicht; eine andere Beziehungsart ist ein anderes Angebot“. Ob ein abweichender Wert in
`proposed` abgewiesen oder ignoriert wird, steht nicht dort. Nr. 1 f) („Ein Verstoß ist `ACCESS_OFFER_INVALID`“) trägt
die Abweisung nicht ohne Weiteres: Nr. 1 b) beschreibt eine Invariante des Zustands, keine Regel an einer Eingabe. Das
Double wirft zudem `UNIQUENESS_VIOLATED`, nicht `ACCESS_OFFER_INVALID`. Die Frage ist ehrlich offen, `OFR-SC-10` darf
die Abweisung als Lesart führen, solange sie im Teil-Vermerk steht.

**Frage 15 (`assignments` im fremden Mandanten) — zu zwei Dritteln gelesen.**

- `SPEC-300` Nr. 6 sagt: Ein Objekt eines anderen Mandanten „verhält sich wie nicht vorhanden“, die Antwort ist die für
  eine nicht vorhandene Kennung (`SPEC-126`). Das ist `OBJECT_NOT_FOUND` bzw. `ACCESS_DENIED` ohne
  Typ-Leseberechtigung. Damit liest die Spec die Abweisung von `assignments` für eine Identität des Mandanten A im
  Mandanten B.
- `list` von Rolle und Angebot nimmt keine fremde Kennung als Argument. Eine leere Seite im Mandanten B ist die
  Konsequenz „nichts aus A“ und keine Lücke.
- Offen bleibt allein, ob `assignments` auch für eine unbekannte Identität im eigenen Mandanten abweist oder eine leere
  Seite liefert (ein Argument-Verweis, nicht der Mandantenfall). Das deckt Frage 9 mit ab; `ASG-SC-07` liest diesen
  Fall nicht.
- Die Aussage „die Spezifikation legt beides nicht fest“ in Frage 15 ist deshalb zu weit gefasst.

**Träger der Architect-Fragen.** Der Plan nennt ihn: „Architect-Slice folgt nach der Verifikation“; Nummer ab 196 durch
w1, in dieser Verifikation nicht angelegt. Das ist benennbar, aber noch ohne Kennung. In der Closure muss die Kennung
eingetragen sein, sonst bleibt F-5 des Reviews offen. Die Fragen 5, 13 und 15 (Fremdmandant) sind vor der Übergabe zu
bereinigen, damit der Architect-Slice keine Fragen trägt, die die Spec schon beantwortet.

## Mutationsprobe (4, im Wegwerf-Worktree, engster Lauf `gradle.sh contract`)

| Nr. | Port | Mutation | Ergebnis |
|---|---|---|---|
| M1 | `role-catalog` | `ChangeEngine.isOpen` zählt `REJECTED` als offen | **überlebt** (alle Szenarien grün, siehe V-3) |
| M2 | `role-assignment` | `checkExisting` blockiert nur `ACTIVE` | **überlebt** (375 Tests, 0 Fehler, siehe V-2) |
| M3 | `access-offer` (und `role-catalog`) | Schlüssel von `ChangeEngine.once` ohne die Operation | **überlebt** (`ContractGateTest` 4 von 4 grün, siehe V-1) |
| M4 | `access-grant` (und `role-assignment`) | Schlüssel von `CommandLog.once` ohne Principal | **überlebt** (siehe V-1) |

Alle vier Mutationen liegen außerhalb des Katalogs der eingespielten Verletzungen. Dass sie überleben, widerlegt nicht
die DoD-Zeile „rot gegen eine Verletzung“ (die der Katalog je Szenario hält). Es zeigt, wo Szenario und Zusage der Spec
auseinanderliegen und ob der Teil-Vermerk das ausspricht. Bei M2 bis M4 tut er es nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Inline-Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`) unter `open-iam-testing/src` (`AGENTS.md` §3.2) | geprüft, ohne Befund |
| Kotlin-Zeilen über 120 Zeichen unter `open-iam-testing/src` | geprüft, ohne Befund |
| Gates gelockert (`AGENTS.md` §3.6): `.a-check.yml`, `ausnahmen.txt`, Schwellen, Konfigurationen im Diff `627a663f..HEAD` | geprüft, keine solche Datei geändert, ohne Befund |
| Kommentare nach `AGENTS.md` §3.7 in den geänderten Szenarien (Konjunktiv, abwesender Text) | Stichprobe an `ChangeScenarios`, `AccessGrantContract`, `ContractGateTest`, ohne Befund |
| Stempel (`AGENTS.md` §3.8): vier Dateien `stempel/test-{blf,open-iam}-testing-jdk{21,25}`, geändert nur im Feld `hash` | Die Stempel gehören zu Test-Tasks, die der Lauf schreibt. Von Hand erzeugt ist nichts erkennbar. Den Beweis liefert nur ein eigener `make test`-Lauf, den der Auftrag ausschloss. Nicht geprüft. |
| Zeile `make contract-test` in `harness/README.md` (`AGENTS.md` §4): keine Zahl aus dem Bestand, neue Bindung [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) und [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) | geprüft, ohne Befund |
| `docs/developer/bauen-und-testen.md`: Zeile nennt die vier Ports mit Teil-Vermerken, wo ein Szenario etwas nicht prüft, ohne Zahl | geprüft, ohne Befund |
| Spec-Straten: Szenarien lesen nur, was die Spec sagt; keine Erfindung in Kennungen und Formen | Stichprobe `SPEC-308`/`-309`/`-423`/`-424`/`-443`: Die Orakel folgen dem Wortlaut. Wo die Spec offen ist, steht die Lücke als Frage (Code von `withdraw`, `baseVersion`, Berechtigung von `change` und weitere). Ohne Befund außer V-6 bis V-8. |
| Benannter Träger `slice-194`, `slice-195`: Datei vorhanden, Ports, Bezug und Abgrenzung nennen die richtigen `SPEC`-Stellen | geprüft, ohne Befund |
| Durchstich-Targets (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`) | nicht gefahren (Auftrag: kein Docker). Belegform siehe oben. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 (V-1, V-4) |
| LOW | 4 (V-2, V-3, V-5, V-6) |
| INFO | 2 (V-7, V-8) |

**Finding-Klassen dieses Laufs:** Teil-Vermerk sagt weniger als nicht gefahren wird · Zusage ohne Fall · benannt statt
gebaut ohne Träger · Plan/DoD hinter den Entscheiden · Frage ohne Lücke

## Verdikt

**Merge-blockierend:** nein für den Code, ja für die Closure, solange V-1 und V-4 offen sind. Die beiden MEDIUM
betreffen die Zusage der DoD („was ein Szenario nicht prüft, steht als Teil-Vermerk“) und einen fehlenden Träger, nicht
die Gültigkeit der Szenarien.

**Übergabe an den Planner:**

- **V-1:** Teil-Vermerk für `ASG-SC-06` und `GRT-SC-05` um „ohne die Geltung je Principal und je Operation (`SPEC-443`
  Nr. 2)“ ergänzen. Für `ROL-SC-09` und `OFR-SC-09` einen Teil-Vermerk setzen oder die Zeile um die Geltung je
  Operation erweitern. Dazu `ContractGateTest.expectedFixtures` und den Teil-Vermerk-Test nachziehen.
- **V-4:** Für die „In Punkt 1“-Liste einen Träger nennen (ein benannter Slice oder ein Eintrag im Architect-Slice)
  oder die Liste als Teil-Vermerk je Port führen.
- **V-2 und V-3:** als Teil-Vermerk oder als Fall nachziehen. V-5: Titel, Ziel und DoD-Zeile 2 an die vier gelieferten
  Ports angleichen.
- **Fragen 5, 13 und 15:** vor der Übergabe an den Architect-Slice (Nummer ab 196, durch w1) bereinigen. 13 gilt als
  gelesen. 5 ist keine Lücke (Tabelle `SPEC-308` Nr. 2). 15 reduziert sich auf die unbekannte Identität im eigenen
  Mandanten. 14 bleibt echte, enge Lücke.
- **Closure:** Die Closure-Notiz trägt die Kennung des Architect-Slice, den Durchstich-Beleg nach `AGENTS.md` §6
  (Commit auf dem Hauptzweig, Rebase-Vorgänger und Dateien seit dem belegten Stand) und das grüne `make gates`.
  DoD-Häkchen bleiben bis dahin offen.

**Übergabe:** Die **Finding-Klassen** gehen in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Stand, dieser Skill, dieses Modell, dieses Verdikt) — er wird über Läufe hinweg
nicht wieder gelesen, und muss es nicht. Der Report ersetzt keine Validierung des Bedarfs (Modul 8).
