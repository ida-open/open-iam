# Review-Report: slice-218 — Verifikation (Modul 11) — 2026-12-04

**Review-Art:** Verifikation (Modul 11): Bau gegen Plan, DoD und Spezifikation. Das ist weder Review noch Validierung.

**Rolle und Kontext:** Verifier, gleiche Maschine, anderer Kontext (frischer Lauf). Ich übernehme weder die
Einschätzung des Implementers noch die des Reviewers. Die DoD-Kästchen habe ich nicht gesetzt.

**Gegenstand:** `slice-218`, geprüfter Stand `f6c09dc7` (Zweig `slice-218`, gleich `origin/slice-218`; Merge von
`main` auf `72b973ba`). Bau-Commits: Plan §3 `4ed9421e`, Fälle `23a83f7a`, Nacharbeit `f029bfc3`; Basis ist der Report
`docs/reviews/2026-12-04-slice-218-review.md` (0 HIGH, 4 MEDIUM, 2 LOW, 2 INFO). Ein zweiter Review-Lauf über die
Nacharbeit liegt nicht vor; ich habe sie selbst gegen Code, Plan und Spezifikation gelesen und gefahren.

**Skill:** `.harness/skills/reviewer.md` (Urteilsgrundlage) · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein: Kennung statt Adresse, Baseline-Stellen als Tag und Pfad in Inline-Code
> (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Eingangs-Kontext:**

- Plan `slice-218` §1 bis §8 und DoD §2, Plan `slice-169` (Träger), Review-Report `slice-218`
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `SPEC-235` Nr. 3, 4, 7; `SPEC-236` Nr. 3 bis 5, 7, 8; `SPEC-237` Nr. 3, 4; `SPEC-242` (`PSEUDO-E2E-011`);
  `SPEC-244`; `SPEC-246`; `SPEC-440` Nr. 2 d), 5 c) bis j); `SPEC-443` Nr. 3, 5. `spec/` ist auf `HEAD` und
  `origin/main` bytegleich (`git diff origin/main HEAD -- spec` leer).
- `AGENTS.md` §3.2, §3.7, §3.8, §4, §6

## Eigene Läufe

Alle Läufe auf `f6c09dc7`, Arbeitsbaum sauber. Die Mutationen liefen in einem Wegwerf-Worktree (`../open-iam-ver218`,
entfernt), nicht im Arbeitsbaum des Slice.

| Lauf | Ergebnis |
|---|---|
| `make gates` im Arbeitsbaum | Exit 0; `d-check` 1649 Dateien, 0 Befunde; `stempel-probe` 45 Fälle, 0 anders; `stempel-check` gültig; `contract-test` 461 Fälle PASS (`blf-testing` 356, `open-iam-testing` 105); die Stempel von `blf-testing` und `open-iam-testing` wurden übernommen, nichts neu geschrieben |
| `make durchstich` | Exit 0 |
| `make durchstich-keycloak` | Exit 0 |
| `make durchstich-ganzer-weg` | Exit 0 |
| `tools/repo/gradle.sh test` mit einer Kommentarzeile Änderung (echter Lauf, kein Stempel) | Exit 0; Stempel `test-blf-testing-jdk21` und `-jdk25` gelaufen `PASS`, ebenso `test-open-iam-testing` |
| Nur `:blf-testing:test` auf JDK 21, unverändert | 3344 Tests, 0 rot |

Grund für den echten Lauf: Beim `make gates` auf dem Stand wurden die Stempel übernommen; ein Stempel mit passendem
Hash belegt einen Lauf, den ich nicht gesehen habe (`AGENTS.md` §3.8). Der echte Lauf auf einem Stand, der sich nur
um eine Kommentarzeile unterscheidet, schließt das.

## Mutationen (Wegwerfkopie, `:blf-testing:test`, 3344 Tests)

| Nr. | Änderung | Erwartet | Gemessen |
|---|---|---|---|
| M1 | Orakel gelockert: `lenient = true` auch für die `VAULT`-Zeilen von `OCP-SC-17` | `ObjectPortViolationTest` rot, weil die Erwartungsmengen der `precedes`-Kopplungen nicht mehr stimmen | 9 rot: `CMD_CREATE_RIGHT_UNCHECKED`, `CMD_UPDATE_RIGHT_UNCHECKED`, `CMD_UNKNOWN_ATTRIBUTE_ACCEPTED`, `CMD_VERSION_UNCHECKED`, `CMD_VERSION_ONLY_LOWER_REJECTED`, `CMD_PSEUDO_BEFORE_PERMISSION`, `_VERSION`, `_SCHEMA`, `_RELATIONS` |
| M2 | Orakel gelockert: `probe.precedes(what)` der Zeilen „fehlender Schlüssel“ von `OCP-SC-19` entfernt | rot | 10 rot: `CMD_CREATE_RIGHT_UNCHECKED`, `CMD_UPDATE_RIGHT_UNCHECKED`, `CMD_UNKNOWN_ATTRIBUTE_ACCEPTED`, `CMD_VERSION_UNCHECKED`, `CMD_VERSION_ONLY_LOWER_REJECTED`, `CMD_RELATION_TARGET_MISSING_NOT_FOUND`, `CMD_PSEUDO_BEFORE_PERMISSION`, `_VERSION`, `_SCHEMA`, `_RELATIONS` |
| M3 | Double nach dem Wortlaut von `SPEC-440` Nr. 5 c): aktiver `MAC`-Schlüssel wird vor der Berechtigung geprüft (`create` und `update`) | alle Fälle grün: Das Orakel ist an dieser Stelle nicht enger als die Spezifikation | alle Fälle und alle Verletzungen grün; allein `CMD_PSEUDO_TOKENIZED_WITHOUT_MAC` rot, weil der frühe `MAC`-Check diese Verletzung selbst verdeckt (Artefakt der Mutation, kein Orakel-Befund) |
| M4 | Double: ein als aktiv genannter `MAC`-/`VAULT`-Schlüssel mit `retiredAt` endet mit `UNAVAILABLE` (Lesart von `G-218-2`) | grün: Die Fälle behaupten zu `G-218-2` nichts | grün |
| M5 | Double: Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel endet mit `UNAVAILABLE` (Wortlaut von `SPEC-236` Nr. 7 a)) | grün: Der Grenzfall `addRef` hat einen aktiven Schlüssel | grün |
| M6 | Double: alle Mandanten teilen den Schlüsselsatz des ersten | rot, wenn die Fälle die Trennung der Schlüsselsätze behaupten | grün (überlebt, siehe V-6; der Plan sagt dazu nichts zu) |

M1 und M2 zeigen, dass die Strenge der `VAULT`-, Grenzen- und Bestandszeilen von der Erwartungsmenge gehalten wird.
M3 bis M5 zeigen, dass ein Provider, der eine zweite Lesart der Spezifikation umsetzt, die Fälle besteht.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Träger der Lücken `G-218-1` bis `G-218-4` ist eine Datei, aber ein Absatz ohne Gegenstück im Träger: `slice-169` nennt in Ziel („die vier Lücken, die `slice-165` benannt statt gebaut hat“), DoD (Zeile 1 nennt `G-165-1`, `-3`, `-4`, `-5`) und „Berührte Spec-Stellen“ (`SPEC-236` · `SPEC-441` · `SPEC-500`) weder die Lücken von `slice-218` noch `SPEC-440` und `SPEC-443`, die `G-218-4` berührt. Die Vorschlagstexte stehen allein in `slice-218` §6 und „wandern mit der Closure“ — das ist eine Zusage, noch kein Zustand. `slice-169` kann schließen, ohne eine der vier zu entscheiden. | Register `BEO-ALL/spec-luecke-ohne-traeger`; Plan `slice-218` §8; Reviewer-Skill „Träger muss eine Datei sein“ | `docs/plan/planning/in-progress/slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md` · `**G-218-1 bis G-218-4**`; dort `**Ziel:** Die vier Lücken` | ja — Suche nach `G-218` in Ziel und DoD von `slice-169` (kein Treffer) | Träger genannt ohne Gegenstück in Ziel und DoD des Trägers |
| V-2 | LOW | Zwei Stellen sagen ohne Einschränkung, die Fehler früherer Schritte gingen vor; der Code lässt bei nicht nutzbarem `MAC`-Schlüssel beide Reihenfolgen zu. Die Einschränkung steht erst in `precedes`, im Teil-Vermerk und in §3 „Lesarten und Lücken“. | `AGENTS.md` §3.7 (Kommentar sagt mehr als die Stelle) | `ObjectPseudonymScenarios.kt` · `die Fehler früherer Schritte gehen vor`; Plan §3 · `Die Fehler früherer Schritte gehen vor` | nein — Lesung von KDoc und Plan gegen `lenient` | Kommentar sagt die Ordnung ohne ihre Ausnahme |
| V-3 | INFO | `G-218-1` (zweite Hälfte) heißt „offen“: Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel. `SPEC-236` Nr. 7 a) entscheidet sie ausdrücklich (wer „einen vorhandenen Eintrag wiederverwendet“, fährt nur fort, wenn `activeKeyId(VAULT)` den Schlüssel der Zeile nennt, sonst `UNAVAILABLE`). Offen ist nichts; ungeprüft ist es, weil das Double keine Siegelzeile führt (der Folge-Slice-Vorschlag nennt „Vorrang der Siegelzeile“). Das Double lässt die Wiederverwendung ohne `VAULT`-Schlüssel gelingen. Als Frage an den Architect (`slice-169`) ist der Punkt irreführend. | `SPEC-236` Nr. 7 a); Plan §6 `G-218-1` | Plan · `offen ist, ob die Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel gelingt (`SPEC-236` Nr. 7 a) sagt `UNAVAILABLE` | nein — Lesung | Lücke genannt, die die Spezifikation entscheidet |
| V-4 | INFO | Der Teil-Vermerk von `OCP-SC-17` bis `-19` nennt, was die Fälle auslassen, aber nicht alles: nicht `G-218-2` (`retiredAt` als aktiv genannt), nicht `G-218-3` (fehlender `VAULT`-Schlüssel in `keys`), nicht die Wiederverwendung ohne `VAULT`-Schlüssel, nicht das Entfernen eines Werts (`null`) ohne Schlüssel. Für `G-218-2` bis `-4` sagt der Plan „behaupten nichts“; ein Leser des Berichts sieht es nicht. | `AGENTS.md` §3.7 | `ObjectPseudonymScenarios.kt` · `private const val SEEN`; `stempel/test-blf-testing-jdk21.bericht.json` · `"ruleId":"OCP-SC-17"` | ja — Lesung des Berichts | Teil-Vermerk nicht vollständig |
| V-5 | INFO | Der Review-Report sagt, kein Code-Commit enthalte Stempel. `23a83f7a` (Fälle) und `f029bfc3` (Nacharbeit) tragen Code und Stempel im selben Commit. `AGENTS.md` §3.8 verbietet das nicht (die Stempel schreibt der Lauf, und `make gates` hat sie unverändert übernommen); die Aussage des Reviews stimmt nicht. | `AGENTS.md` §3.8; Review-Report, Negativbefund `stempel/` | `docs/reviews/2026-12-04-slice-218-review.md` · `kein Code-Commit enthält Stempel` | ja — `git show --stat 23a83f7a` | Review-Negativbefund gegen den Bestand falsch |
| V-6 | INFO | Die Fälle prüfen, dass die Siegelungsgrenze je Mandant gilt (Mandant B), nicht, dass die Schlüsselsätze je Mandant getrennt sind (`SPEC-236` Nr. 1): Ein Double mit einem gemeinsamen Schlüsselsatz besteht alle Fälle (M6). Der Plan behauptet nur „Mandant B ist unberührt“ bei der Grenze; ein Befund am Plan ist es nicht. | `SPEC-236` Nr. 1 | `ObjectPseudonymScenarios.kt` · `inB.createsWith("Mandant B an der Grenze von Mandant A"` | ja — Mutation M6 | Mandantentrennung des Schlüsselsatzes ungeprüft |
| V-7 | INFO | `main` ist seit dem Merge-Stand um 34 Commits weitergegangen, darunter Code in `blf-testing` (`1f6530fd`: „Hilfen der Fälle öffentlich“; `slice-182`) und die Zeile `make contract-test` in `harness/README.md`. `git merge-tree` meldet keinen Konflikt, die Zelle „Vertrag“ bleibt bei 189 Zeichen. Mein Beleg gilt für `f6c09dc7`, nicht für das Ergebnis eines weiteren Merges. | `AGENTS.md` §6 (Beleg mit Commit auf dem Hauptzweig) | `harness/README.md` · `make contract-test` | ja — `git merge-tree --write-tree HEAD origin/main` | Beleg gilt für einen Stand vor dem nächsten Merge |

## Abgleich der Prüfpunkte

**DoD je Zeile (Behauptung gegen Beleg; Kästchen nicht gesetzt):**

| Zeile der DoD | Befund |
|---|---|
| Fixture stellt Schlüsselstand her (kein aktiver Schlüssel, Siegelungsgrenze, Schlüssel fehlt im Bestand) | erfüllt: `ObjectPortFixture` führt `declareType(…, pseudonymized)`, `setKeys`, `recordKeys`, `limitSeals`; das Double setzt sie um (`MemoryObjectPseudonyms`). Die Schnittstelle zählt 9 Funktionen (Grenze 11); gemessen, nicht dem Plan geglaubt |
| Je Ursache ein Fall mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung, rot gegen ein Double mit Verletzung | erfüllt: `OCP-SC-17`, `-18`, `-19` laufen im Bericht (Teil-Vermerk je Fall); 32 Verletzungen `CMD_PSEUDO_*` im Katalog und im Test, je eine Zeile; der Lauf `:blf-testing:test` ist grün, M1 und M2 färben ihn rot. Die DoD-Zeile nennt nur, was die Fälle liefern (`SPEC-242` erste Hälfte, Ausfall von Provider und Tresor, steht unter „Benannt statt gebaut“) |
| `make gates` grün | erfüllt auf `f6c09dc7` (siehe Läufe); für das Ergebnis eines weiteren Merges mit `main` (V-7) neu zu fahren |
| Review durchgeführt, Report liegt vor | der Report liegt vor; die Nacharbeit hat kein zweites Review; diese Verifikation ersetzt es nicht (anderes Prüf-Artefakt) |
| Doku-Update | die Zeile `make contract-test` trägt [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (additiv, Zelle „Vertrag“ unverändert, 189 Zeichen, keine Zahl aus dem Bestand); sonst ist kein öffentlicher Vertrag berührt |
| Closure-Notiz mit Steering-Loop-Lerneintrag | offen: §7 trägt „offen bis zur Closure“ in allen sechs Zeilen |
| Beobachtungs-Register fortgeschrieben | offen: unter `observations/` steht keine Datei zu `slice-218` |
| Jedes Risiko aus §6 trägt einen Ausgang | offen: beide Risiken tragen „Ausgang: bei Closure“. Meine Messung: Risiko 1 (Ursache an keinem Port herstellbar) **entfallen** (alle drei Ursachen sind am `ObjectCommandPort` herstellbar); Risiko 2 (Klassengrenze) **entfallen** (`ObjectPortDefect` 461, `MemoryObjectCommands` 481, `MemoryObjectPseudonyms` 236, `ObjectPseudonymSupport` 269, `ObjectPseudonymScenarios` 165, `ObjectCommandScenarios` 23 Zeilen; Grenze 600; `make solid-check` grün) |
| Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen | offen: Anker ist V-1; der Folge-Slice-Vorschlag „Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`“ steht mit Titel, Start-Trigger, Dateien und Gegenstand in Plan §3, die Datei in `open/` legt der Planner an; Register siehe oben |
| Durchstich-Beleg ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): geänderte Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` ohne Markdown) | der Slice ändert Kotlin: die drei Targets sind von mir gefahren (Exit 0); der Beleg im Plan fehlt bis zur Closure |

**Spec-Konformität (Orakel gegen Spezifikation, Stelle für Stelle):**

- **`SPEC-236` Nr. 5 und `SPEC-244`:** Fünf Aufbauten je Zweck (kein Schlüssel aktiv; als aktiv genannt mit `revokedAt`,
  `compromisedFrom`, `destroyedAt`, 127 Bit); 128 Bit gelingt (Rand von `PSEUDONYM_KEY_BITS`). Der
Zustand `retiredAt` als
  aktiv genannt ist nicht Teil eines Falls (M4 grün).
- **`SPEC-246`:** Rest 2: zwei Anlagen mit neuem Klartext gelingen, die dritte und das `update` enden mit
  `UNAVAILABLE`; Wiederverwendung (`addRef`), stabiles Attribut und Mutation ohne Wert an der Grenze gelingen; Rest 0
  in Mandant B bei erschöpftem A; neuer aktiver Schlüssel mit Abgleich hebt die Grenze auf. Jeder Aufruf von `seal`
  zählt, auch der verweigerte (Double: `seals[counter] = left - 1` vor der Abweisung). Die Zahl 2^32 steht allein als
  Anfangswert (`SEAL_LIMIT`); die Fälle prüfen am Rest.
- **`SPEC-236` Nr. 4 und Nr. 5 (fehlender Schlüssel):** erfasst und einst aktiv, nur `retiredAt`, nur `revokedAt`, nur
  `compromisedFrom` halten an; eingeführt und nie aktiv (erfasst oder nicht) und erfasst vernichtet halten nicht an
  (`SPEC-236` Nr. 3 d), Nr. 5 „ohne `destroyedAt`“). Stimmt mit dem Wortlaut überein.
- **Reihenfolge (F-1, jetzt `G-218-4`):** Für die `MAC`-Zeilen von `OCP-SC-17` lässt das Orakel beide Reihenfolgen zu
  (`lenient`); M3 (Prüfung vor der Berechtigung nach `SPEC-440` Nr. 5 c)) besteht alle Fälle. Für die `VAULT`-Zeilen,
  die Siegelungsgrenze und den fehlenden Schlüssel bleibt die Reihenfolge von `SPEC-235` Nr. 4: Der Inhalt der
  `commandId` braucht nach `SPEC-443` Nr. 3 allein den aktiven `MAC`-Schlüssel; die Siegelung (`SPEC-236` Nr. 7 a)) und
  die Bildung der Gleichheitsformen und Suchschlüssel (Schritt j)) kommen nach Berechtigung, Version, Schema und
  Relationsziel. Das Orakel ist an keiner dieser Stellen enger als die Spezifikation.
- **Lesart `L-218-1`:** Eine Mutation ohne genannten pseudonymisierten Wert gelingt (`plain`); sie ist aus `SPEC-235`
  Nr. 7 a), `SPEC-236` Nr. 5 („Operation, die Formen oder Suchschlüssel bildet“) und `SPEC-443` Nr. 3 („für jeden
  genannten Wert“) tragbar. Der Plan nennt sie jetzt als gebaut (F-6 behoben).
- **`SPEC-235` Nr. 3, `SPEC-237` Nr. 3 und Nr. 4:** Das gelesene Objekt trägt eine `PseudonymizedValue` mit `D1.`- bzw.
  `T1.`-Präfix, die Form enthält den Klartext nicht.
- **`SPEC-440` Nr. 2 d):** Das Double führt sie nicht (KDoc von `MemoryObjectPseudonyms` nennt es); die Fälle ändern den
  Wert, sodass die Lücke nicht trifft.

**Erwartungsmengen aus der Wirkung nachgerechnet (Stichprobe, nicht aus dem Katalog abgeschrieben):**

| Verletzung | Rechnung | Katalog | Bestätigt durch |
|---|---|---|---|
| `CMD_PSEUDO_BEFORE_PERMISSION` | `create ohne Recht` pseudonymisiert vor `ACCESS_DENIED`: `UNAVAILABLE` in jeder streng geprüften Zeile (`VAULT` von `-17`, `-18`, `-19`); die lockeren `MAC`-Zeilen allein färben `-17` nicht | 17, 18, 19 | M1 (ohne die strengen `VAULT`-Zeilen färbt die Verletzung `-17` nicht mehr, die Erwartungsmenge bricht) |
| `CMD_PSEUDO_BEFORE_VERSION` | nur ein `update` mit Recht und falscher Version: `UNAVAILABLE` statt `OBJECT_VERSION_CONFLICT`; streng in denselben drei Fällen | 17, 18, 19 | Lauf grün |
| `CMD_UPDATE_RIGHT_UNCHECKED` | `update ohne Recht` läuft durch, endet in den strengen Zeilen mit `UNAVAILABLE` statt `ACCESS_DENIED` | 11, 17, 18, 19 | M1 (rot) |
| `CMD_PSEUDO_LIMIT_ALSO_DETERMINISTIC` | ein stabiles Attribut zählt als Siegelung: allein `OCP-SC-18` ruft eines an der Grenze (`limit-stable`) | 18 | Lauf grün |
| `CMD_PSEUDO_UNAVAILABLE_IS_REPLAYED` | `refuses` merkt die `commandId`, `succeeds` ruft dieselbe: wiederholt `UNAVAILABLE` | 17, 18, 19 | Lauf grün |
| `CMD_PSEUDO_MISSING_UNUSED_COUNTS` | nur die Zeile „erfasst, nie aktiv“ (`UNUSED_RECORDED`) soll gelingen und hält an; in `-17` und `-18` fehlt nie ein Schlüssel in `keys` | 19 | Lauf grün |
| `CMD_PSEUDO_SHORT_KEY_BOUNDARY` | 128 Bit gilt als zu kurz: allein der Schlussblock von `-17` verlangt Gelingen bei 128 Bit | 17 | Lauf grün |

**Review-Findings F-1 bis F-8:** F-1 behoben (`lenient`, M3 belegt). F-2 behoben (eigener Teil-Vermerk, siehe aber V-4).
F-3: (a) und (d) tragen jetzt `slice-169` und `G-218-4`, aber V-1; (b) und (c) sind „Vorschlag an den Planner“, wie
beauftragt. F-4 behoben (DoD nennt `PSEUDO-E2E-011`, „kein aktiver Schlüssel und Siegelungsgrenze“,
ausdrücklich nicht den
Ausfall von Provider und Tresor). F-5 behoben (der Kopf von `ObjectPortViolationTest` nennt die Kopplungen). F-6 behoben
(Plan: „behaupten die erste Hälfte von `G-218-1`“). F-7 war eine Bewertung. F-8 behoben (`update ohne Recht` in
`precedes`; `CMD_UPDATE_RIGHT_UNCHECKED` färbt `-17` bis `-19`, belegt durch M1).

**Hard Rules:** §3.2 kein `@Suppress`, `noqa`, `nolint` im Diff. §3.3 kein Rename im Diff. §3.7 siehe
V-2, V-4. §3.8 siehe
V-5; kein Stempel von Hand geschrieben. §4 die Zeile von `make contract-test` im selben Commit nachgezogen
(Bindung). Commit-Texte: keine `SPEC-*`- oder `ARC-*`-Kennung, jede nennt `slice-218` und
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Klassengrößen (`SPEC-180`: 600) | geprüft, ohne Befund: größte neue oder geänderte Klasse `MemoryObjectCommands` 481, `ObjectPortDefect` 461 |
| Zeilenlänge Kotlin (≤ 120) | geprüft, ohne Befund: keine Zeile über 120 Zeichen in den geänderten Kotlin-Dateien |
| Konfliktmarker | geprüft, ohne Befund: kein Zeilenanfang `<<<<<<<` oder `>>>>>>>` außerhalb von `.harness/baseline` |
| `harness/README.md` Zelle „Vertrag“ der Zeile `make contract-test` | geprüft, ohne Befund: 189 Zeichen (≤ 200), nach dem Merge-Test von `main` ebenso |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund: keine Fallzahl in einer Target-Zeile oder Sensor-Beschreibung |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund über V-5 hinaus: `make stempel-check` grün, die Stempel passen zum Stand (übernommen), echter Lauf auf einem Stand mit einer Kommentarzeile Unterschied grün |
| Spezifikation im Diff (Decken-Regel) | geprüft, ohne Befund: keine Datei unter `spec/` geändert |
| Durchstiche | geprüft, ohne Befund: `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` Exit 0 auf `f6c09dc7` |
| `blf-api` | nicht berührt; `PseudonymizedValue`, `PseudonymKeyState`, `KeyPurpose`, `PseudonymizationMode` wiederverwendet |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 5 |

**Finding-Klassen dieses Laufs:** Träger genannt ohne Gegenstück in Ziel und DoD des Trägers · Kommentar sagt die
Ordnung ohne ihre Ausnahme · Lücke genannt, die die Spezifikation entscheidet · Teil-Vermerk nicht vollständig ·
Review-Negativbefund gegen den Bestand falsch · Mandantentrennung des Schlüsselsatzes ungeprüft · Beleg gilt für einen
Stand vor dem nächsten Merge

## Verdikt

**Merge-blockierend:** nein für den Code. Die DoD-Zeilen 1 bis 3 sind belegt, F-1, F-2, F-4, F-5, F-6 und F-8 sind
behoben, und das Orakel ist an den geprüften Stellen nicht enger als die Spezifikation (M3). V-1 gehört vor die Closure
(Anker der Paarungen), nicht vor den Code.

**Offene DoD-Punkte (Closure, nicht gesetzt):** Closure-Notiz mit Lerneintrag; Register; Ausgang beider Risiken
(gemessen: entfallen); Paarungen (Anker nach V-1, Folge-Slice als Datei in `open/` durch den Planner);
Durchstich-Beleg im
Plan, mit einem Commit auf dem Hauptzweig oder nach der Beleg-Regel (V-7); `make gates` und Durchstiche nach dem
nächsten Merge mit `main` neu; optional ein zweites Review über die Nacharbeit.

**Übergabe:** Alles geht an den Planner. V-1 (Ziel, DoD und „Berührte Spec-Stellen“ von `slice-169` um `G-218-1` bis
`-4` mit `SPEC-440`, `SPEC-443` und `SPEC-235` ergänzen; die Vorschlagstexte aus `slice-218` §6 dorthin oder dorthin
verweisen, bevor `slice-218` nach `done/` geht), V-3 (`G-218-1` auf die ungeprüfte Hälfte verengen und dem Folge-Slice
zuordnen), V-2 und V-4 an den Implementer (Kommentare, Teil-Vermerk). Die Finding-Klassen gehen in die
Closure §7 und von
dort in den Zähler.
