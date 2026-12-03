# Review-Report: slice-137 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan, `SPEC-382`, `SPEC-387`, `SPEC-388`,
`SPEC-500`, `SPEC-279` und die Entscheidungen; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-137, Zweig `slice-137` auf Stand 4938ccd1 (`origin/slice-137`), Diff `cf092aa1..slice-137`;
Bau fda3889b, a3a940c0, e484c2bb, 6bfa067a, a7b20b3d; Review-Report `2026-12-03-slice-137-review` (d539fc95, 0 HIGH,
9 MEDIUM); Einarbeitung 41a7136e; Stempel 8e82c0a1, 0954ccaa, 4938ccd1.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w2; Bau, Review und Verifikation sind Subagenten
derselben Maschine — gleiche Maschine, anderer Kontext · Läufe im Worktree `/Development/open-iam-slice-137`,
Mutationen in einer Wegwerfkopie des committeten Stands, nie im Worktree.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-137`, `SPEC-382`,
> [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md)), `make <target>` und Baseline-Stellen als Tag + Pfad in
> Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill). Das Feld `Pfad` nennt den
> Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-137 (§1 bis §3, §6) auf 4938ccd1, Review-Report `2026-12-03-slice-137-review`
- [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
- `SPEC-382` Nr. 1 bis Nr. 8, `SPEC-383`, `SPEC-387` Nr. 1 und Nr. 6, `SPEC-388` Nr. 1 und Nr. 7, `SPEC-500`,
  `SPEC-279` Nr. 1, `SPEC-304` Nr. 1
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- `AGENTS.md` (§3.2, §3.6, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers (alle auf 4938ccd1):**

- `make gates` — Exit 0; danach Arbeitsbaum sauber (kein Stempel neu geschrieben); `make contract-test` im Lauf: Status
  PASS, im Bericht `POL-CT-01` bis `-05` und `-07` bis `-19`, `PDS-CT-01` bis `-05`, `SRP-CT-01` bis `-03`,
  `CKP-CT-01` bis `-03` je PASS, `POL-CT-06` fehlt wie im Plan benannt.
- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` — je Exit 0 (die Tasks `durchstichTest`,
  `keycloakTest`, `ganzerWegTest` liefen).
- Mutationen in einer Wegwerfkopie (siehe Negativbefunde): fünf Mutanten, alle rot an dem Test, der die Zusage hält.
- Zeilenlänge aller geänderten Kotlin-Dateien des Diffs gezählt; `make docs-check-host` auf diesen Report (siehe
  Commit).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

Die Kästchen setzt die Closure, nicht diese Verifikation.

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 `PolicyPort`, `PolicyReadView`, `AuthorizationStep`, `PolicyQueryPort`, `PolicyDataSource`, `SystemRoleProvider`, `CursorKeyProvider` mit ihren Typen, eingeschränkt auf die Ausnahmen in der Zeile | bestätigt | `Authorization.kt` stimmt mit dem Block `PolicyRequest`/`Subject`/`Resource`/`PolicyDecision` aus `SPEC-382` Nr. 1 überein (Felder, sechs Ressourcenarten, `init`-Regel für den Typ, vier Operationen); `PolicyData.kt` mit `SPEC-388` Nr. 7; `PolicyQuery.kt` führt `check`, `explain`, `objects`, `identities` und die Typen aus `SPEC-387` Nr. 1 bis auf `limits` und `path[]`; die Auslassungen stehen wörtlich in der Zeile, in §3 und in der KDoc des Ports; `SystemAccess.kt`: geschlossene Menge, `toString` ohne Schlüsselmaterial |
| 2 `POL-CT` (ohne `-06`), `PDS-CT`, `SRP-CT-01` bis `-03`, `CKP-CT-01` bis `-03` grün gegen Double, rot gegen Verletzung | bestätigt | Bericht von `make contract-test` (oben); `PolicyViolationTest` bindet jede Verletzung an ihre Fälle, darunter `POLICY_INACTIVE_ALLOWED` an `POL-CT-05`, `ROLE_ON_OUTAGE` an `SRP-CT-03`; der Test lief im `make gates` grün; die Soll-Liste in `ContractGateTest` führt `POL-CT-06` nicht — bestätigt gegen den Bericht |
| 3 Aufrufer nachgezogen, `make durchstich` grün | bestätigt, mit V-3 | `GrantPolicy`, `DefaultAuthorizationStep`, `Basiskomposition` ziehen den Konstruktor nach; `make durchstich` Exit 0 (auch die beiden anderen Targets Exit 0) |
| 4 `make gates` grün | bestätigt | eigener Lauf, Exit 0 |
| 5 Review mit Report | bestätigt | `docs/reviews/2026-12-03-slice-137-review.md`, 0 HIGH, 9 MEDIUM, alle mit Ausgang (Findings-Tabelle unten) |
| 6 Doku-Update | bestätigt | `harness/README.md` §Sensors, Zeile `make contract-test`: Bindung um [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ergänzt, im selben Commit wie die Fälle (a3a940c0 bis 6bfa067a), keine Zahl aus dem Bestand (`AGENTS.md` §4) |
| 7 bis 10 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; vier Risiken in §6 tragen „bei Closure“ statt eines Ausgangs; kein Befund vor der Closure |

## Plan gegen Code (`git diff cf092aa1..slice-137`)

| Zeile der Datei-Tabelle in §3 | Urteil |
|---|---|
| `blf-api` `Authorization.kt` update; `PolicyQuery.kt`, `PolicyData.kt`, `SystemAccess.kt`, `PolicyValues.kt` neu | im Diff, wie benannt |
| `blf-testing` main (vier Einstiege, `ObjectSeed`) und test (Doubles, `PolicyDefect`, `PolicyMemoryContracts`, Verletzungstest), `ContractGateTest` | im Diff, wie benannt |
| Aufrufer `GrantPolicy`, `DefaultAuthorizationStep`, `Basiskomposition` | im Diff, wie benannt |
| `referenzanwendung` `NoPolicyData` (nicht öffentlich, in der Komposition) | im Diff als Umbenennung aus `EmptyPolicyData` (blf-policy); kein Rest von `EmptyPolicyData` im Baum außer im Review-Report |
| `harness/README.md` | im Diff |
| `PostgresStores`, `ProvisioningOrder`, `BindTest`, `TargetObjectJsonTest` | im Diff, `bind` auf `internal` gehoben, damit der Test es ruft |

Nicht im Plan, aber im Diff: nichts außer den Stempeln (`stempel/`, nur in 8e82c0a1, 0954ccaa, 4938ccd1) und dem
Review-Report. Keine Datei unter `spec/` oder `docs/plan/adr/`, keine Änderung an `.a-check.yml` (`AGENTS.md` §3.6),
keine Suppression (§3.2), keine `SPEC-*`/`ARC-*` in einer Commit-Nachricht.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Träger der benannten Reste existieren noch nicht. §3 sagt, der Planner lege sie bei der Closure an, und nennt je Posten, was ein Träger führt; im Repo trägt aber weder ein Slice in `open/` noch die Roadmap `POL-CT-06`, die Anbindung von `SystemRoleProvider` samt Prüfung vorbehaltener Aktionen, `checkModel`/`simulate` samt Schließung der Spec-Lücken, `limits`/`path[]` oder die `ISO-*`-Fälle der drei Ports (Suche in `slice-142`, `slice-147` und der Roadmap). Bis dahin hält kein Gate die Posten; die Zusage der DoD („ohne …“) ist in §3 und §6 präzise, ihr Anker ist es noch nicht. | `SPEC-382` Nr. 8 (`POL-CT-06`), Nr. 2 d); `SPEC-387` Nr. 1 und Nr. 8; `SPEC-304` Nr. 1; `SPEC-388` Nr. 1; Plan §3 „Benannt statt gebaut“, §6 vierter Punkt | `docs/plan/planning/in-progress/slice-137-policy-ports-und-systemrollen.md` · „Der Träger nimmt den Posten auf, wenn der Planner ihn in der Closure anlegt oder erweitert“ | nein — Zuständigkeit Planner; Prüfung: Suche nach `POL-CT-06`, `checkModel`, `ISO-` in `docs/plan/planning/` nach der Closure | Benannter Träger bei Verifikation noch nicht angelegt |
| V-2 | LOW | §3 nennt als nicht gebaut die Zuordnung der Identität (`POL-CT-06`), den Aufruf von `SystemRoleProvider` und die Prüfung vorbehaltener Aktionen (Nr. 2 d)). Nicht genannt ist Nr. 2 c): Der Schritt weist eine zugeordnete, nicht aktive Identität ab, ohne den Port zu fragen. `DefaultAuthorizationStep.authorize` reicht `caller.identity` an den Port; die Abweisung hält allein die Umsetzung (`GrantPolicy`, seit 41a7136e). `resolve` setzt `identity` nie, deshalb heute folgenlos; die Zeile „Ein Träger führt `POL-CT-06` … samt `Caller.identity`“ trägt sie nur mittelbar. | `SPEC-382` Nr. 2 c); Plan §3 „Benannt statt gebaut“ | `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultAuthorizationStep.kt` · `val subject = Subject(caller.principal, systemRoles = emptySet(), identity = caller.identity)` | ja — `SecurityTest` mit einem `Caller`, dessen `identity.active` falsch ist: der Port wird gefragt | Teil der Schritt-Reihenfolge nicht als benannt geführt |
| V-3 | LOW | Der Beleg der drei Durchstich-Targets gilt für 4938ccd1 auf dem Zweig `slice-137`, nicht für einen Commit auf dem Hauptzweig. `origin/main` trägt inzwischen Commits mit Kotlin-Änderungen (etwa `slice-135`, `slice-141`); ein Rebase oder Merge ändert den Eingang. Die Closure braucht den Beleg auf dem Stand, der in `main` geht, oder den Vorgänger auf dem Hauptzweig mit der Dateiliste bis zum belegten Stand. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit) | Läufe dieses Reports · 4938ccd1 | ja — die drei Targets nach dem Rebase | Durchstich-Beleg auf Zweigstand, nicht auf dem Hauptzweig |
| V-4 | INFO | Review-F-13 zweiter Teil: `endsUnavailable` lässt jede `RuntimeException` des Adapters als „nicht auswertbar“ gelten; weder behoben noch mit Ausgang in §3 oder §6 geführt (F-13 war INFO, der erste Teil — Verletzung für `relations` und `count` — ist behoben). | Review `F-13`; `SPEC-382` Nr. 1 b) | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/PolicyDefect.kt` | nein | Hinweis des Reviews ohne Ausgang |
| V-5 | INFO | Zwei neue Testzeilen über 120 Zeichen (`SecurityTest` Zeile 147 mit 122 und Zeile 150 mit 126, im Test aus 41a7136e); die Regel gilt für `src/main`, dort keine neue Zeile über 120 (Review-F-10 behoben). | Reviewer-Skill LOW „Kotlin-Zeile über 120 Zeichen“ (Geltung `src/main`) | `blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/SecurityTest.kt` · `scheitert der Adapter der Lesesicht` | ja — Zeilenlänge | Kotlin-Zeile über 120 Zeichen (Test) |

### Review-Findings F-1 bis F-14 gegen den Stand 4938ccd1

| Review-Finding | Urteil | Beleg |
|---|---|---|
| F-1 DoD sagt Ungebautes zu | behoben | DoD-Zeile 1 nennt je Port die Auslassungen („ohne Aufruf von `SystemRoleProvider` …“, „ohne `checkModel` und `simulate`, ohne `limits` und `path[]`“), Rest siehe V-2 |
| F-2 Träger tragen nicht | Ausgang benannt, **nicht eingelöst** | §3 trägt den Wortlaut je Posten, §6 führt das Risiko mit Ausgang „bei Closure“; die Träger legt der Planner an — V-1 |
| F-3 `GrantPolicy` lässt nicht aktive Identität durch | behoben | Zeile `identity?.active == false` → `DENY`; Mutant ohne die Zeile: `GrantPolicyTest` rot; KDoc nennt die Zusage |
| F-4 `EmptyPolicyData` im Kern | behoben | `NoPolicyData`, `internal`, in `referenzanwendung`; KDoc nennt Gegenstand und Grenze; Kern trägt keinen Ersatz mehr |
| F-5 Aufbau über `ObjectStore.insert` | behoben | `ObjectSeed` in `blf-testing`; `POL-CT-08` und `PDS-CT-04` legen über `seed` an; `PostgresStores.bind` weist die Werte weiter ab — gewollt |
| F-6 Felder ohne Grenzvermerk | behoben | `ObjectResult.model` und `IdentityResult.model` nicht nullbar (gegen `SPEC-387` Nr. 1 gelesen); `limits`, `path[]`, `unconsidered` in der KDoc des Ports als Lücke der Spezifikation benannt; die Aussagen stimmen mit dem Text von `SPEC-387` Nr. 1 und Nr. 6 überein |
| F-7 Ausnahme beim Bilden der Sicht | behoben | `try`/`catch (RuntimeException)` → `BlfException(POLICY_UNAVAILABLE)`; Mutant ohne den Block: `SecurityTest` „scheitert der Adapter der Lesesicht …“ rot |
| F-8 KDoc von `SystemRoleProvider` | behoben | KDoc nennt jetzt Ausnahme oder Menge ohne die Rolle; stimmt mit `SRP-CT-03` und dem Double (`ROLE_ON_OUTAGE`, `ROLE_STALE_ON_OUTAGE`) überein |
| F-9 Arme ohne Fall | behoben | `BindTest`, `TargetObjectJsonTest`; Mutanten (Arm ohne Abweisung) beider Stellen: beide Tests rot |
| F-10 Zeile über 120 in `src/main` | behoben | `SystemAccess.kt` neu umbrochen; Zeilenlänge des Diffs: in `src/main` keine neue Zeile über 120 |
| F-11 Bewertung der Spec-Lücken | übernommen | §3 und KDoc unterscheiden `SimulationResult` (offen allein Typ von `draft`/`active`) von `packageRef`/`ModelCheckReport`; Anlage der Träger — V-1 |
| F-12 Testzeilen, Importordnung | behoben, mit V-5 | `ResourceTest`, `PolicyMemoryContracts` umbrochen, Importe in `PostgresStores`, `SecurityTest`, `Basiskomposition` geordnet; neue Testzeilen siehe V-5 |
| F-13 Verletzung `relations`/`count` | teilweise | `VIEW_RELATIONS_IGNORE_TENANT` in `PolicyDefect`, Double, `PolicyViolationTest` an `PDS-CT-02`; zweiter Teil — V-4 |
| F-14 `PseudonymizedValue` gegen `slice-138` | bestätigt: keine Kollision | `slice-138` (`origin/slice-138`) deklariert den Typ weder im Plan noch im Code (Suche in Plan und `*.kt`); `SPEC-235` Nr. 3 nennt `PseudonymizedValue`, `slice-137` legt ihn als Art von `TypedValue` an. Absprache bleibt Sache der Closure von `slice-138` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spec-Treue `PolicyPort`/`PolicyReadView`/`PolicyDataSource` gegen `SPEC-382` Nr. 1 und `SPEC-388` Nr. 7 | geprüft, ohne Befund: Felder, Operationen, Ressourcenarten und `Resource`-Regel stimmen; `decideBatch`, `decideInstallation`, `deleteTenant` mit Vertrag aus Nr. 1 a) und g) |
| `PolicyQueryPort`-Typen gegen `SPEC-387` Nr. 1 | geprüft, ohne Befund über die benannten Auslassungen hinaus; `QueryDecision.model?` stimmt, `ObjectResult.model` und `IdentityResult.model` nicht nullbar wie im Text |
| `SystemRoleProvider`, `CursorKeyProvider`, `CursorKey` gegen `SPEC-382` Nr. 3, `SPEC-387` Nr. 7 c), `SPEC-500` | geprüft, ohne Befund; `portId` und Fall-Kennungen stimmen mit `SPEC-500` überein |
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 1, 6, 7, 8 | geprüft, ohne Widerspruch; Nr. 6 (vorbehaltene Aktionen verlangt das Framework zusätzlich) ist im Schritt nicht gebaut und in §3 benannt — kein Widerspruch zur ADR, solange V-1 den Träger einlöst; die heutige Zuteilung der Komposition (`object.*`, `rulepackage.*`) führt keine der Systemrolle vorbehaltene Aktion |
| Fitness Function der ADR | geprüft: `POL-CT` und `PDS-CT` gegen Doubles grün; der Test des Autorisierungsschritts zu `java.lang.Error` ist in der ADR „Soll, nicht gebaut“; `catch (RuntimeException)` fängt keinen `Error` — Verhalten stimmt |
| Mutationen in Wegwerfkopie (fünf Mutanten, drei Läufe von `tools/repo/gradle.sh test`) | geprüft, alle rot: (1) Zeile der Identitätsprüfung in `GrantPolicy` entfernt → `GrantPolicyTest`; (2) `try`/`catch` um `policyData.view` entfernt → `SecurityTest`; (3) Arm für `UndeterminedValue`/`PseudonymizedValue` in `PostgresStores.bind` auf `Unit` → `BindTest`; (4) derselbe Arm in `ProvisioningOrder` auf `emptyMap()` → `TargetObjectJsonTest`; (5) `require` in `Resource.init` entfernt → `ResourceTest` (beide Fälle). Mutanten 3 bis 5 liefen in einem Lauf; jeder fällt an seinem eigenen Test. Danach zurückgesetzt, Worktree unverändert |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: Stempel nur in den drei Commits, die allein `stempel/` ändern; `make gates` nach dem Lauf: Arbeitsbaum sauber, `stempel-check` „Selbstprobe und Stempel gültig“; keine Handschrift erkennbar |
| Gate nicht gelockert (`AGENTS.md` §3.6) | geprüft, ohne Befund: `.a-check.yml` und Linter-Konfiguration nicht im Diff |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund: KDoc von `PolicyQueryPort`, `SystemRoleProvider`, `GrantPolicy`, `NoPolicyData`, `ObjectSeed` nennt Zusage, Grenze und Kopplung im Indikativ; die Aussagen stimmen mit der Stelle darunter überein (gegen Code und Spec gelesen) |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund: Zeile `make contract-test` und Plan nennen Kennungs-Bereiche, keine Anzahl; die „67 Fälle“ stehen nur in der Ausgabe des Laufs |
| Grenzen der Vorgänger und „Ausdrücklich NICHT“ (§1) | geprüft, ohne Befund: keine DoD-Zeile sagt `blf-policy`-Umsetzung, Persistenzadapter oder `OWN-ADAPTER-04` zu; die DoD sagt `checkModel`, `simulate`, `POL-CT-06`, Systemrollen-Aufruf und `ISO-*` nicht zu (Abgleich Zeile für Zeile mit „Benannt statt gebaut“); `slice-134`-Gerüst unverändert benutzt |
| Spec und ADRs im Diff (Decken-Regel, Hard Rule `Accepted`) | geprüft, ohne Befund: kein Eintrag unter `spec/` oder `docs/plan/adr/` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Benannter Träger bei Verifikation noch nicht angelegt · Teil der Schritt-Reihenfolge
nicht als benannt geführt · Durchstich-Beleg auf Zweigstand, nicht auf dem Hauptzweig · Hinweis des Reviews ohne
Ausgang · Kotlin-Zeile über 120 Zeichen (Test)

## Verdikt

**Merge-blockierend:** nein für Code, Plan und Entscheidungen — DoD-Zeilen 1 bis 6 halten gegen den Beleg, alle
Review-Findings sind behoben oder tragen einen benannten Ausgang, `make gates` und die drei Durchstich-Targets enden
mit Exit 0, fünf Mutanten werden rot. **Die Closure ist blockiert** durch V-1 (die Träger der benannten Reste legt der
Planner an, bevor `done/` gilt; sonst bleibt F-2 des Reviews offen) und V-3 (Durchstich-Beleg auf dem Stand, der in
`main` geht). V-2 gehört in die Zeile des Trägers zu `POL-CT-06`; V-4 und V-5 sind INFO.

**Offene DoD-Punkte:** Zeilen 7 bis 10 (Closure-Notiz mit Lerneintrag, Register, Ausgänge der vier Risiken in §6,
Paarungen); das Kästchen von Zeile 1 bis 6 setzt die Closure nach V-1 und V-3.

**Übergabe:** Findings gehen an den Planner (V-1: Träger anlegen für `POL-CT-06` samt Zuordnung und `Caller.identity`
und Nr. 2 c) (V-2), Anbindung von `SystemRoleProvider` samt Prüfung vorbehaltener Aktionen, `checkModel`/`simulate`
samt Schließung der Spec-Lücken in `SPEC-387`, `limits`/`path[]`/`unconsidered`, `ISO-*` je Port; V-3: Beleg nach dem
Rebase); die Finding-Klassen in die Slice-Closure §7. Diese Verifikation ersetzt weder Review noch Validierung.
