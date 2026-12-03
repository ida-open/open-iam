# Review-Report: slice-138 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code und Plan gegen DoD, `SPEC-236`, `SPEC-239`, `SPEC-241`, `SPEC-288`,
`SPEC-299`, `SPEC-304` Nr. 1, `SPEC-346`, `SPEC-348` Nr. 7, `SPEC-362`, `SPEC-411`, `SPEC-443`, `SPEC-484`, `SPEC-500`
und die Entscheidungen; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-138 auf dem Zweig `slice-138`, Spitze `09d03826` (`origin/slice-138`), Diff `main...slice-138`
(Basis `cf092aa1`); Bau `bd3e3a3d`, `c81b2fe9`; Review-Report `2026-12-03-slice-138-review` (`3fc76972`, `1333dec2`;
1 HIGH, 6 MEDIUM, 1 LOW, 4 INFO); Einarbeitung `4e35305b`; Stempel `ab7a1c56`, `09d03826`.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w2; Bau, Review und Verifikation sind Subagenten
derselben Maschine — gleiche Maschine, anderer Kontext · Worktree `open-iam-slice-138` (nur lesend, Stand sauber),
Mutation in einer Wegwerfkopie des committeten Stands (`git archive`), nie in der Arbeitskopie.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-138`, `SPEC-239`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-138 (§1 bis §8) und der Review-Report zum Slice
- [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [`ADR-0060`](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `AGENTS.md` (§3.1 bis §3.8, §4, §6)

**Läufe dieses Verifiers (alle auf `09d03826`, Arbeitsbaum sauber):** `make gates` Exit 0 (`d-check`: 1284 Dateien,
0 Befunde; `make contract-test` Status `PASS`, 84 Fälle `PASS`, 0 `FAIL`; `make stempel-check` Selbstprobe und Stempel
gültig; Stempel übernommen, nach dem Lauf kein geänderter Stempel im Arbeitsbaum), `make durchstich`,
`make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0, eine Mutation im Klon (Negativbefunde).
`make docs-check-host` läuft nach dem Schreiben dieses Reports, vor dem Commit.

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Sieben Ports mit Typen der Signaturen, Fehlercodes und Mandantenbindung nach `SPEC-*` | bestätigt, mit V-1, V-2, V-4 | `blf-api`: `PseudonymKeyProvider`, `PseudonymVault`, `LookupKeyProvider`, `DeletionLogArchive`, `DurableMarkArchive`, `ReidentificationPort`, `PseudonymizationRunPort` gegen `SPEC-236`, `SPEC-239`, `SPEC-241`, `SPEC-346`, `SPEC-362`, `SPEC-411`, `SPEC-484` gelesen; acht neue `ErrorCode` = die in `SPEC-484` Nr. 6 neuen; jede Operation des Tresors und der Schlüssel nimmt `tenantId`; Typen von Tresor-Operationen, `grantId`, `runId`, `cursor`, `markId` gewählt, nicht festgelegt (Lücken G-2, G-4) |
| 2 Fälle `PKP-CT`, `VLT-CT-01` bis `-05`, `LKP-CT-01` bis `-03`, `DLA-CT-01` bis `-02`, `DMA-CT-01` bis `-03` und `ISO-*` grün gegen Double, rot gegen Verletzung | bestätigt, mit V-7 | `ContractGateTest` und `PseudonymViolationTest` im `make gates` grün; die Liste der Kennungen je Port (`PseudonymContracts.expectedFixtures`) trägt jeden genannten Fall; `ISO-01` bis `-04`, `-06` je Port nach §3; Mutation (Negativbefunde) färbt den Fall rot |
| 3 Szenarien zu `ReidentificationPort` und `PseudonymizationRunPort`; wo `SPEC-484` keine nennt, steht die Lücke im Bericht | bestätigt für das, was am Port sichtbar ist; Wortlaut weiter als gebaut: V-1 | `PSEUDO-E2E-006.1` bis `.11`, `PSEUDO-E2E-009.1` bis `.5` laufen; die Lücken stehen in §3 des Plans (nicht in einem Bericht) |
| 4 `make gates` grün | bestätigt, selbst gefahren | Exit 0 auf `09d03826` (oben) |
| 5 Review mit Report unter `docs/reviews/` | bestätigt | `docs/reviews/2026-12-03-slice-138-review.md`; Ausgang je Befund unten |
| 6 Doku-Update | bestätigt, mit V-6 | `harness/README.md` §Sensors und `docs/developer/bauen-und-testen.md`: Zeile von `make contract-test` nennt die zwei Driving Ports; kein öffentlicher Vertrag der Doku sonst berührt |
| 7 bis 10 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 „offen bis zur Closure“; die drei Risiken in §6 tragen „bei Closure“; die Folge-Slices der Lücken fehlen (V-3); kein Befund vor der Closure |
| Pflichtlauf der drei Durchstich-Targets ([`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | bestätigt, selbst gefahren | Der Diff ändert Kotlin-Dateien unter `blf/` (Nicht-Markdown außerhalb der ausgenommenen Verzeichnisse); alle drei Targets Exit 0 auf `09d03826`, das der Spitze des Zweigs entspricht; ein Beleg des Implementers mit Commit lag der Verifikation nicht vor, deshalb eigener Lauf |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD Punkt 3 sagt „die Szenarien, die `SPEC-484` nennt“ zu; `SPEC-484` Nr. 7 nennt `PSEUDO-E2E-006`, `PSEUDO-E2E-009` und `SEC-24`, und §3 führt die Ereignisse `REIDENTIFICATION`, den Scanner, `SEC-24`, `PSEUDO-E2E-009` über 501 Objekte und `REKEY_VAULT` als „benannt statt gebaut“ (die Szenarien laufen „soweit am Port sichtbar“). Die Zeile sagt zu, was §3 als benannt führt. | `slice-138` §2 gegen §3 „Benannt statt gebaut“; Verifier-Auftrag (DoD gegen „Benannt statt gebaut“) | `slice-138` §2 · „die Szenarien, die `SPEC-484` nennt“ | nein | DoD sagt zu, was §3 als benannt statt gebaut führt |
| V-2 | LOW | DoD Punkt 1 sagt „mit den Typen ihrer Signaturen; … entsprechen den genannten `SPEC-*`“ zu; für die Operationen des Tresors, `grantId`, `runId`, `cursor`, `markId` und `payload` nennt keine `SPEC-*` einen Typ (G-2, G-4 in §3: „gewählt“), und die Ausnahme-Semantik von `activeKeyId` steht in keiner Stelle (G-3). Die Zeile trägt mehr als die Spezifikation, §3 benennt es. | `slice-138` §2 gegen §3 „Spec-Lücken“ | `slice-138` §2 · „Fehlercodes und Mandantenbindung entsprechen den genannten“ | nein | DoD-Wortlaut weiter als die Spezifikation |
| V-3 | MEDIUM | Die Lücken G-1 bis G-4, G-5 (Übergang nach `EXPIRED`), G-6 und G-9a haben einen zugesagten, noch nicht angelegten Ausgang: §3 sagt „je Lücke ein Slice in `open/`, den die Closure anlegt“; heute liegt keiner in `open/`, §7 steht auf „offen“, und die gewählten Signaturen stehen schon in der versionierten `blf-api`. G-1 (`PrincipalIdentity`) hat in der Roadmap bereits einen Träger (`wave-004-kern`, Rest aus `slice-052`, Trigger: Start des Slice, der einen Erzeuger außer `COMMAND` baut); der Plan nennt einen zweiten, ohne den ersten zu erwähnen. „Je Lücke ein Slice“ lässt offen, ob sechs oder ein Slice entstehen. | `slice-138` §3, §6, §7; Roadmap `wave-004-kern`; [`ADR-0060`](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) | `slice-138` §3 · „je Lücke ein Slice in `open/`, den die Closure anlegt“; `roadmap.md` · „`PrincipalIdentity` (`SPEC-348` Nr. 7), Trigger Start des Slice“ | ja — `ls docs/plan/planning/open` nennt keinen Slice zu G-1 bis G-9a | Spec-Lücke mit zugesagtem, nicht angelegtem Träger |
| V-4 | LOW | Drei der acht neuen `ErrorCode` kommen in keinem Fall und in keinem Teil-Vermerk vor: `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING`, `PSEUDONYMIZATION_UNAVAILABLE` (Suche über `blf-testing`: kein Treffer). Der Review hat allein `COMMAND_ID_CONFLICT` geführt (F-6, behoben); dieselbe Klasse bleibt für die drei. | `SPEC-484` Nr. 6; Review-Skill, MEDIUM „fehlende Negativtests bei neuem öffentlichem Vertrag“ | `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` · `NOT_INITIALIZED` | ja — Suche `ErrorCode.NOT_INITIALIZED` in `blf-testing` | Fehlercode ohne Fall |
| V-5 | LOW | Die Form der `commandId` (1 bis 128 Zeichen, `[A-Za-z0-9_.:-]`) prüft allein `PSEUDO-E2E-006.11` und nur an `request`; `decide` (im Double mit derselben Prüfung) und `resume` (im Double ohne Prüfung) haben keinen Fall mit ungültiger Form, und der Teil-Vermerk in §3 nennt es nicht. | `SPEC-443` Nr. 1 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPseudonymizationRuns.kt` · „override fun resume“ | ja — Fall `resume` mit leerer `commandId` | Wächter-Rand ohne Fall |
| V-6 | LOW | Die Sensor-Zeile von `make contract-test` in `harness/README.md` nennt „Szenarien zweier Driving Ports“; kein Lauf hält die Zahl gegen den Bestand (`docs/developer/bauen-und-testen.md` nennt die zwei Ports beim Namen, ohne Zahl). | `AGENTS.md` §4 (Zahl aus dem Bestand nur mit Lauf) | `harness/README.md` · „Szenarien zweier Driving Ports“ | nein | Zahl aus dem Bestand in Beschreibung ohne Lauf |
| V-7 | INFO | `ISO-06` für den Schlüsselsatz (`PseudonymKeyProvider`, `LookupKeyProvider`) ist das Orakel von `PKP-CT-02` bzw. `LKP-CT-03` (§3 sagt es) und steht im Bericht von `make contract-test` nicht als eigene Zeile; die DoD nennt „`ISO-06` für … Schlüsselsatz“. Inhaltlich erfüllt, ein Abgleich je Kennung fände die Zeile nicht. | `SPEC-304` Nr. 1; `slice-138` §2, §3 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymContracts.kt` · „"pseudonym-key" to listOf(“ | nein | Fall unter fremder Kennung geführt |
| V-8 | INFO | §3 sagt „je Port eine Datei mit Einstieg und Fällen“ für `blf-testing/src/main`; `DeletionLogArchive` und `DurableMarkArchive` teilen `ArchiveContracts.kt`, ebenso teilen die Doubles `MemoryArchives.kt` und `MemoryKeyProviders.kt`. Ohne Wirkung auf DoD und Code. | `slice-138` §3 gegen den Diff | `slice-138` §3 · „je Port eine Datei mit Einstieg und Fällen“ | nein | Plan-Wortlaut weicht im Detail vom Diff ab |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan gegen Diff (`git diff main...slice-138`) | geprüft, ohne Befund über V-8 hinaus: fünf neue Dateien in `blf-api` und `Errors.kt` geändert; je Port Einstieg und Fälle in `blf-testing/src/main`, zwei Dateien mit Szenarien, Hilfen in `ContractExpect.kt`; Doubles, `PseudonymDefect`, `PseudonymContracts`, `PseudonymViolationTest` und die zwei Stellen in `ContractGateTest`; `blf-model` unverändert; keine Datei unter `spec/` und `docs/plan/adr/` im Diff (der Plan sagt, der Diff ändere keine Stelle der Spezifikation) |
| Mutation aus dem Katalog `PseudonymDefect` (Wegwerfkopie von `09d03826`, `tools/repo/gradle.sh contract` Exit 1) | geprüft: In `MemoryReidentification.lapsed` wurde im Pfad ohne Defekt `!now.isBefore(limit)` durch `now.isAfter(limit)` ersetzt (entspricht `REID_EXPIRY_INCLUSIVE`, dem Defekt zu Review F-3). Ergebnis: 317 Tests, 17 rot — `ContractGateTest` (das vertragskonforme Double besteht `PSEUDO-E2E-006.3` nicht mehr) und je ein Fall von `PseudonymViolationTest` je Einbau der Rückführung, weil deren Vergleich das Double ohne Einbau voraussetzt. Der Fall hält die Fristgrenze |
| Review-Befunde F-1 bis F-12 | geprüft: F-1 behoben (KDoc von `worksFor` beschreibt, was die Funktion tut); F-2 behoben (Ziel ohne `PrincipalIdentity`, Punkt in „Ausdrücklich NICHT“); F-3 behoben (Fristgrenze `!now.isBefore(limit)`, Szenario `.3` mit `advance(ttl)` für `execute` und `REJECT`, Defekt `REID_EXPIRY_INCLUSIVE`, Mutation oben); F-4 behoben (`PSEUDO-E2E-006.9`, Fixture `canRead`, Defekte `REID_READ_NOT_REQUIRED` und `REID_OBJECT_TENANT_IGNORED`); F-5 behoben (`.10`, Fixture `issuer`, Defekt `REID_COMPARES_ID_ONLY`, auch `.5` rot unter `REID_EXECUTE_BY_ANY_PRINCIPAL`); F-6 für `COMMAND_ID_CONFLICT` behoben (`.11` und `009.5`, vier Defekte), Rest als V-4 und V-5; F-7 mit Ausgang „je Lücke ein Slice, Closure“ — Träger noch nicht angelegt, V-3; F-8 behoben (Satz geordnet, nennt `mac`); F-9 übernommen (Lückenliste: G-5 auf den Übergang nach `EXPIRED` gekürzt, G-7 und G-8 als Nicht-Lücke, G-9a); F-10 für das Löschprotokoll behoben (Eintrag mit gesetztem höchsten Bit, Defekt `ARCHIVE_TIE_BY_SIGNED_UUID`), für die Läufe als Teil-Vermerk benannt; F-11 behoben (DoD führt `ISO-01` bis `-04`, `-06`); F-12 behoben (Satz zu den Fixture-Kennungen in §3) |
| Spec-Konformität gelesen (`SPEC-236` Nr. 1 bis 5, `SPEC-239` Nr. 3, `SPEC-241` Nr. 2, `SPEC-288`, `SPEC-411` Nr. 1 bis 6, `SPEC-443` Nr. 1 bis 3, `SPEC-484` Nr. 1 bis 6) | geprüft, ohne Befund über V-4 und V-5 hinaus: Prüfreihenfolge der Läufe, Fristgrenze „vor `expiresAt`“, Vier-Augen-Regel über `(issuer, principalId)`, Seitengröße 100 und Höchstwert 1000 mit Abweisung außerhalb, Form und Geltung der `commandId` je Mandant, Principal und Operation, unbekannte Kennung wie fremde |
| Lücken G-1 bis G-4, G-6, G-9a gegen die Spezifikation | geprüft: jede ist echt (keine der genannten Stellen legt Operation, Typ oder Code fest); `SPEC-348` Nr. 7 nennt `PrincipalIdentity` als „Vertrag“ ohne Signatur; Ausgang nur zugesagt (V-3); der Diff erfindet keine Spezifikationsstelle |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft: `docs/developer/bauen-und-testen.md` ohne Zahl; Sensor-Zeile in `harness/README.md` mit V-6; Zählungen im Plan (§3: Dateien, Codes) stehen in einem Plan, nicht in einer Target-Zeile oder Sensor-Beschreibung |
| Stempel (`AGENTS.md` §3.8, [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) | geprüft, ohne Befund: Stempel nur in `ab7a1c56` und `09d03826` (Lauf nach Bau bzw. nach der Einarbeitung); `make gates` übernimmt sie und lässt den Arbeitsbaum sauber, `make stempel-check` bestätigt Selbstprobe und alle Hashes; keine Handschrift erkennbar (nicht beweisbar am Diff) |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund: Suche nach Konjunktiv- und Vergleichsmustern (`sonst`, `wäre`, `würde`, `früher`, `statt`) in allen geänderten Kotlin-Dateien; Treffer sind Beschreibungen von Einbauten im Katalog (`PseudonymDefect`) und „frühere Schlüssel bleiben lesbar“ (Zusage); die KDoc der Ports sagen Zusage, Kopplung oder Grenze am Verhalten |
| Hard Rules §3.1, §3.2, §3.3, §3.6 | geprüft, ohne Befund: keine Host-Toolchain, kein `@Suppress`/`@SuppressWarnings` im Diff, kein `git mv`, keine Schwelle gesenkt |
| Commits (Traceability) | geprüft, ohne Befund: jede Commit-Nachricht nennt [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (der Bau auch [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)), keine `SPEC-*`- oder `ARC-*`-Kennung |
| Grenzen der Vorgänger und „Ausdrücklich NICHT“ | geprüft, ohne Befund über V-1 hinaus: keine Zeile sagt `PrincipalIdentity`, das Verfahren der Pseudonymisierung, den Tresor im Adapter oder `blf-archive-postgresql` zu |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** DoD sagt zu, was §3 als benannt statt gebaut führt · DoD-Wortlaut weiter als die
Spezifikation · Spec-Lücke mit zugesagtem, nicht angelegtem Träger · Fehlercode ohne Fall · Wächter-Rand ohne Fall ·
Zahl aus dem Bestand in Beschreibung ohne Lauf · Fall unter fremder Kennung geführt · Plan-Wortlaut weicht im Detail
vom Diff ab

## Verdikt

**Merge-blockierend:** nein. Code, Doubles, Fälle und Szenarien halten gegen DoD Punkt 1 bis 6, Plan und die gelesenen
`SPEC-*`; `make gates` und die drei Durchstich-Targets sind auf der Spitze `09d03826` grün; die Review-Befunde
F-1 bis F-12 sind behoben oder tragen einen Ausgang. Kein Befund ist eine Code-Änderung gegen eine Festlegung der
Spezifikation.

**Closure-Auflagen:** V-3 blockiert die Closure, bis die Folge-Slices der Lücken (G-1 bis G-4, G-5, G-6, G-9a) in
`open/` liegen und §7 sie nennt; G-1 verweist dabei auf den Träger in `wave-004-kern`, statt einen zweiten zu führen.
V-1 und V-2 sind Wortlaut der DoD (Punkt 3: „soweit am Port sichtbar“; Punkt 1: Typen der Lücken G-2 bis G-4
ausnehmen) und gehören vor die Closure-Notiz; V-4 und V-5 als Teil-Vermerk in §3 oder als Fall; V-6 als Streichung der
Zahl oder als Konstante, die ein Lauf hält. V-7 und V-8 bleiben im Bericht.

**Übergabe:** Findings gehen an den Planner (V-1 bis V-3: DoD und Träger; V-4 bis V-6: Teil-Vermerk, Fall oder
Beschreibung), die Finding-Klassen in die Slice-Closure §7. Die DoD-Kästchen setzt die Closure, nicht diese
Verifikation. Diese Verifikation ersetzt weder Review noch Validierung.
