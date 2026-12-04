# Verifikations-Bericht: slice-195 — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 3, LOW 5, INFO 3 (der Kopf des Textes nannte 4 LOW; maßgeblich ist die Tabelle unten).

**Review-Art:** Verifikation (Modul 11) — Code und Plan gegen DoD, Spec und Hard Rules.

**Gegenstand:** `slice-195`, Stand `897c416c` (origin/main nach `git pull`, Wegwerf-Worktree `../open-iam-ver195`,
detached, nach dem Lauf entfernt). Verglichen mit dem Review-Stand `58fdab18`.

**Skill:** `.harness/skills/reviewer.md` (Urteilsgrundlage)
**Rolle:** Verifier, andere Maschine als der Bauer (w3). **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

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

- Plan `slice-195` (§1 bis §8) und `slice-204` in `open/`.
- `wave-002-ports.md`, `roadmap.md`.
- `docs/reviews/2026-12-04-slice-195-review.md` (0 HIGH, 6 MEDIUM, 8 LOW, 5 INFO).
- `SPEC-408`, `SPEC-483` Nr. 5, `SPEC-119` Nr. 3, `SPEC-348` Nr. 2, 5, 12, 13, `SPEC-126` (Existenzaussagen).
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), l), j),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
  [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) nur als Verweis aus
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a).
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), `AGENTS.md` §3.2, §3.6,
  §3.7, §3.8, §4, §6.
- Kotlin-Quellen des Testkits (`ProvisioningOrderContract`, `TargetChangeScenarios`, `TargetMappingContract`, die
  Doubles und die Kataloge).

**Eigener Lauf** (Worktree, `.harness/state/bin` kopiert, `tools` als Symlink):

- `bash tools/repo/gradle.sh test` auf `897c416c`: grün, 41 von 44 Einheiten übernommen. `open-iam-testing` war ein
  gültiger Stempel, die Stichprobe lief grün (80 s).
- `bash tools/repo/gradle.sh test` nahm keinen Filter an. Der Aufruf kennt kein `--tests`, und das Skript reicht keine
  Argumente durch. Der engste Test ist deshalb die geänderte Einheit selbst: Jede Mutation ändert den Hash von
  `open-iam-testing`, und nur diese Einheit fährt (984 Tests).
- Mutationen je auf das vertragskonforme Double, einzeln, danach per `git checkout` zurückgesetzt. Der Worktree war
  nach jedem Lauf sauber. Kein Docker, kein `make gates`.
- `make stempel-check`: „Selbstprobe und Stempel gueltig“, 42 von 44 Einheiten übernommen.

| Nr. | Port | Änderung am Double | Ergebnis |
|---|---|---|---|
| M1 | `TargetMappingPort` | `applyStand`: `mappingVersion` bleibt bei `APPROVE` gleich | rot: `ContractGateTest` „jeder Fall besteht“ |
| M2 | `TargetAdoptionPort` | `disabled`: bei schon ausgeschalteter Einstellung bleibt die offene Änderung `PENDING` | rot: `ContractGateTest` (ADP-SC-10 hält Architect-Frage 8 als Wahrheit fest, siehe V-7) |
| M3 | `ProvisioningOrderPort` | `checkReason`: `DISCARD` wird wie `RESUME` nach Ursachencode abgewiesen | rot: `ContractGateTest` |
| M4 | `ProvisioningOrderPort` | `list`: `limit < 1` wird vor der Berechtigung abgewiesen | `ContractGateTest` grün, überlebt; zwei `ViolationTests` rot nur, weil `ZERO_ACCEPTED` und `NEGATIVE_ACCEPTED` dadurch wirkungslos werden |
| M5 | `ProvisioningOrderPort` | `decide`: unbekannte Kennung wird vor der Berechtigung `OBJECT_NOT_FOUND` | überlebt, Exit 0 (V-3) |

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**; bei Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

**V-1 · MEDIUM** — `wave-002-ports.md` und Roadmap führen `slice-204` nicht, und die Welle sagt für `slice-195`
weiter „vier Ports“
- Quelle: Auftrag (Träger-Prüfung); Reviewer-Skill „Träger ohne Welle“; Review F-5; `slice-194` Verifikation F-2;
  `AGENTS.md` §6 (Roadmap-Drift-Log)
- Pfad: `docs/plan/planning/wave-002-ports.md` Z. 145 („Szenarien der vier Ports von Provisionierung und
  Bestandsaufnahme“) und Z. 213 („Szenarien der vier Ports“); `grep slice-204` trifft in `wave-002-ports.md` und
  `roadmap.md` nichts. `open/slice-204-…md` Kopf („**Welle:** `wave-002-ports`“, „**Verantwortlich:** —“);
  `slice-195` §4 („ob `slice-147` ihm vorausgeht, legt der Planner fest“)
- Befund:
  - `slice-204` existiert als Datei in `open/` und trägt `InventoryPort`, `resumeTarget`, `releasableTargets` und
    `confirmAccountRelease`. Sein DoD hat je einen Liefer-Punkt dafür. Die Datei nennt eine Welle, die sie nicht
    aufführt. Ein Eintrag im Drift-Log fehlt, und die Reihenfolge zu `slice-147` und zu den Slices, die dieselben
    Dateien in `open-iam-testing` ändern (`slice-199`, `-200`, `-201`, `-202`), steht nirgends.
  - `slice-195` führt Titel und Ziel jetzt korrekt als drei Ports. Die Welle sagt noch „vier Ports“.
  - Der Reviewer hatte das als F-5 gemeldet. Die Nacharbeit hat Plan, README und Entwicklerdoku angeglichen, Welle und
    Roadmap aber nicht.
  - Ohne Welleneintrag ist die Zusage „`slice-204` trägt `InventoryPort`“ im Repo nicht auffindbar. Der Trigger
    („`slice-195` liegt in `done/`“) steht nur in zwei Dateien.
- Verifizierbar: ja — `grep -n "slice-204" docs/plan/planning/wave-002-ports.md
  docs/plan/planning/in-progress/roadmap.md`
- Klasse: Träger ohne Welle (nicht behoben)

**V-2 · MEDIUM** — Die acht Architect-Fragen aus `slice-195` §3 haben keinen benennbaren Träger, und §6 führt sie
veraltet
- Quelle: Auftrag („alle Fragen §3 ehrlich offen mit benennbarem Träger?“); Plan §3 „Architect-Fragen (Träger offen,
  Trigger: seine Antwort)“; §6 Risiko 1
- Pfad: `slice-195-…md` §6 („Die zwölf Architect-Fragen aus `slice-178` §3 und die sechs aus §3 sind offen …
  Träger: Architect-Slice nach der Verifikation von `slice-178`“); §1 vorletzter Punkt; `slice-204` §1 („Träger offen,
  Trigger: seine Antwort“); `wave-002-ports.md` Z. 213 bis 227
- Befund:
  - Es gibt keinen Slice, der die Fragen 1 bis 8 trägt. Weder `slice-204` noch ein Architect-Slice der Welle nimmt sie
    an. `slice-204` schließt sie ausdrücklich aus. `slice-200` trägt die elf Fragen von `slice-194`, `slice-197` die
    Fragen 5 bis 15 von `slice-178`. Für `slice-195` fehlt das Gegenstück.
  - „Träger offen“ ist ein Trigger ohne Träger. Der Ausgang von Risiko 1 („bei Closure“) lässt sich nicht erfüllen,
    weil „Architect-Slice nach der Verifikation von `slice-178`“ erledigt ist: `slice-178` und `slice-197` liegen in
    `done/`.
  - §6 sagt „sechs“, §3 führt nach der Nacharbeit acht.
  - §1 sagt noch „gehen nach der Verifikation von `slice-178` als Architect-Slice an den Planner“.
  - Der Planner muss vor der Closure einen Träger anlegen („Lücken der Ports von Provisionierung und
    Zielkonfiguration: Architect-Entscheid, danach Fälle“) oder die Fragen einem bestehenden Architect-Slice
    zuweisen. Dann gehört er auch in die Welle (V-1).
- Verifizierbar: ja — Lesen von §1, §3, §6 und `wave-002-ports.md`
- Klasse: Träger nimmt den Punkt nicht an / Träger fehlt

**V-3 · MEDIUM** — Berechtigung vor Existenz bei `decide` (und `resumeDerivation`) hat keinen Fall; die
Spezifikation entscheidet sie, anders als Architect-Frage 2 sagt
- Quelle: `SPEC-483` Nr. 5 („in dieser Reihenfolge Berechtigung (`ACCESS_DENIED`) …“); `SPEC-126` Existenzaussagen
  („Die Berechtigung wird vor jeder Aussage über Existenz oder Zustand eines Objekts geprüft“); Plan §3 Frage 2;
  Review „Negativbefunde“ (Berechtigung vor Existenz je Operation)
- Pfad: `ProvisioningOrderContract.kt` · `decides` (nur „decide ohne Berechtigung“ an einem vorhandenen Auftrag),
  `POR-SC-05`-Vermerk „ohne den Fall einer unbekannten Kennung bei decide (Architect-Frage 2)“;
  `TargetChangeScenarios.kt` Z. 245 bis 250 (`resumeDerivation` ohne Fall „unbekannte Kennung ohne Berechtigung“)
- Befund:
  - Mutation M5 (`decide` meldet bei unbekannter Kennung `OBJECT_NOT_FOUND` vor der Berechtigung) überlebt. Ein
    Adapter, der so Existenz verrät, besteht alle Fälle von `POR-SC`.
  - Für jede andere Operation der Ports hat der Katalog eine `…_EXISTENCE_BEFORE_PERMISSION`-Verletzung. Nur `decide`
    und `resumeDerivation` fehlen. Das trägt die Lesart von Frage 2: „`SPEC-483` Nr. 5 nennt die Reihenfolge zur
    Berechtigung nicht“.
  - Das ist die Lesart des Verifiers, die der Planner prüft: Frage 2 betrifft den Code bei Berechtigung und
    unbekannter Kennung. Dass ohne Berechtigung `ACCESS_DENIED` vor jeder Existenzaussage kommt, stünde in `SPEC-126`
    und `SPEC-483` Nr. 5 schon entschieden da. Kommt der Planner zu derselben Lesart, gehört der Fall in `slice-195`,
    nicht in die Frage.
- Verifizierbar: ja — Mutation M5
- Klasse: Überlebende Mutation / Lesart verdeckt Entscheidung der Spezifikation

**V-4 · LOW** — Für `ProvisioningOrderPort` fehlt der Fall „zweite `PERSON`-Identität derselben Person“, und der
Vermerk sagt es nicht
- Quelle: Auftrag; `SPEC-348` Nr. 13 („… bestehen jede Regel, die zwei Handelnde unterscheidet oder einen Betroffenen
  ausschließt, wie zwei Personen:“, Aufzählung ohne `SPEC-119`); `slice-194` Verifikation F-3
- Pfad: `slice-195-…md` §3 Absatz nach „Benannt statt gebaut“ („Für `ProvisioningOrderPort` nennt `SPEC-348` Nr. 13
  den Fall nicht; dort prüft der Fall allein die Identität des Aufrufers“); `ProvisioningOrderContract.kt` ·
  `ownPerson` (nur `twin` = zweiter Principal derselben Identität), `POR-SC-05`-Vermerk
- Befund:
  - Für `TargetMappingPort` und `TargetAdoptionPort` ist der Fall gebaut. `needsASecondPerson` lässt
    `cast.sameAsProposer` (zweite Identität `PERSON`, gleiches Personenlabel) freigeben und erwartet Erfolg. Der
    zweite Principal derselben Identität (`twin`) wird abgewiesen. `SPEC-408` Nr. 6 und `SPEC-348` Nr. 13 sind
    gelesen und richtig angewandt. Das behebt Review F-14.
  - Bei `decide` auf einen Auftrag zur eigenen Person gibt es nur den `twin`-Fall. Ob `SPEC-348` Nr. 13 die Aufträge
    (`SPEC-119` Nr. 3 e)) einschließt, entscheidet der erste Satz „jede Regel … einen Betroffenen ausschließt“ oder
    die Aufzählung. Der Plan wählt die Aufzählung stillschweigend.
  - Das ist eine Lesart. Sie steht weder unter den Architect-Fragen noch im Vermerk von `POR-SC-05`.
- Verifizierbar: nein
- Klasse: Lesart ohne Kennzeichnung

**V-5 · LOW** — Zeile von `make contract-test` in `harness/README.md` §Sensors führt
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) nicht in der Bindung
- Quelle: `AGENTS.md` §4 („neue Bindung … zieht er dessen Zeile nach“);
  Plan Bezug ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen))
- Pfad: `harness/README.md` Z. 74 (Bindung:
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), `-21`, `-38`, `-52`, `-39`, `-40`,
  `-43`, `-50`, `-51`, `-09`, `-03`, `-36`,
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation))
- Befund: `slice-194` hat [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) und
  [-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) ergänzt. `slice-195` bindet die Szenarien an
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) l) und d), ergänzt
  die Bindung aber nicht. Der Fließtext und die Zeile in `bauen-und-testen.md` sind nachgezogen.
- Verifizierbar: ja — Lesen der Zeile
- Klasse: Bindung nicht nachgezogen

**V-6 · LOW** — Bezug nennt
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und
[LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen), die kein
Szenario dieses Slice trägt
- Quelle: Auftrag (Lastenheft zuerst); Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d),
  l); [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) (Identitäten aus
  führenden Quellen);
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
  (Bestandsaufnahme)
- Pfad: `slice-195-…md` Kopf „**Bezug:**“; `wave-002-ports.md` Z. 145
- Befund:
  - Die Szenarien prüfen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) (Entscheidung über
    Aufträge, eigene Person) und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) l) (Freigabe durch
    zweite Person, Erstübernahme, Ausschalten).
  - [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) trägt
    `InventoryPort`, also `slice-204`.
    [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) regelt Quellen für
    Identitäten und hat mit `TargetAdoptionPort` nichts zu tun.
    [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) steht nicht im Bezug,
    [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a) verweist nur darauf, und das ist richtig so.
  - Der Bezug sagt mehr zu, als das Szenarienset trägt. Die Zeile folgt Plan §1 und führt bei Closure zu falscher
    RTM-Abdeckung für
    [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und
    [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
  - Die DoD selbst sagt nichts Ungebautes zu: `InventoryPort`, `resumeTarget`, `releasableTargets` und
    `confirmAccountRelease` stehen weder in der DoD noch im Titel, und §1 und „Benannt statt gebaut“ nennen
    `slice-204`. Das ist ein Befund am Kopf, nicht an der DoD.
- Verifizierbar: ja — Lesen von Kopf, Lastenheft und DoD
- Klasse: Bezug ohne Zusage

**V-7 · LOW** — Plan sagt „Die Fälle halten diese Lesarten nicht als Wahrheit fest“, aber die Fälle zu Frage 7 und
Frage 8 tun es
- Quelle: Plan §3 Einleitung der Architect-Fragen; `AGENTS.md` §3.7; Review F-18, F-19 (INFO)
- Pfad: `ProvisioningOrderContract.kt` Z. 228 und 233 (`after.version > resumed.version`,
  `gone.version > discarded.version`); `TargetChangeScenarios.kt` Z. 596 bis 606 (`noPendingChange` und Version bei
  schon ausgeschalteter Einstellung). Teil-Vermerke von `POR-SC-04` und `ADP-SC-10` nennen beide
- Befund:
  - Die Vermerke sind ehrlich („nimmt an“, „Lesart“). Der Satz im Plan stimmt für Frage 1 bis 6 und für 7 und 8
    nicht.
  - M2 belegt es: Ein Adapter, der bei schon ausgeschalteter Einstellung die offene Änderung bestehen lässt, wird rot.
    Antwortet der Architect anders, färbt der Fall einen richtigen Adapter rot.
- Verifizierbar: ja — Mutation M2
- Klasse: Lesart als Wahrheit (im Plan falsch gesagt, im Code gekennzeichnet)

**V-8 · LOW** — Beleg der Durchstiche: kein Artefakt im Repo, und der Beleg liegt vor dem Rebase auf dem Stand
- Quelle: [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6
  („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt. Lief er vor einem Rebase, nennt er den
  Vorgänger … und die Dateien, die sich bis zum belegten Stand ändern, oder er läuft neu.“); Auftrag
- Pfad: `slice-195-…md` §7 (offen bis zur Closure; kein Beleg-Text); Beleg liegt allein in der Meldung von w3
  („Exit 0 auf `58fdab18`“)
- Befund:
  - `58fdab18` liegt auf `origin/main` (`git merge-base --is-ancestor` bestätigt). Zwischen `58fdab18` und `897c416c`
    ändern sich außerhalb von `docs/`, `spec/` und `stempel/` diese Nicht-Markdown-Dateien: `4b6688ee` mit sieben
    Kotlin-Dateien unter `iam/testing/open-iam-testing`, dazu `repo.mk` und `tools/repo/stempel-probe.sh` aus
    `slice-203` (Rebase-Einfluss).
  - Die `referenzanwendung` und die drei Durchstich-Targets hängen laut `gradle`-Dateien nicht an
    `open-iam-testing` (`settings.gradle.kts` und `architecture-settings.gradle.kts` nennen es nur als Modul; die
    Referenzanwendung zieht es nicht). `repo.mk` ergänzt nur `stempel-probe`. Der Durchstich-Eingang ist damit nicht
    geändert, das ist meine Lesart aus den Gradle-Dateien.
  - Ich konnte den Lauf nicht selbst fahren (Auftrag: kein Docker) und habe die Ausgabe nicht gesehen. Der Beleg ist
    eine Behauptung, bis der Implementer ihn mit Commit und Dateiliste in §7 ablegt.
- Verifizierbar: nein — Docker, Beleg liegt außerhalb des Repos
- Klasse: Behauptung ohne Bestätigung

**V-9 · INFO** — Überlebende Mutation M4: Reihenfolge von `limit` und Berechtigung bei `list` ist nicht festgelegt
- Quelle: Plan §3 Frage 1; `SPEC-288`; `SPEC-314` Nr. 8 e)
- Befund: `limit < 1` vor der Berechtigung abgewiesen besteht alle Fälle. Das ist Frage 1 und steht in den Vermerken
  von `POR-SC-02` und `-03`. Keine Handlung im Slice, offen beim Architect (V-2).
- Verifizierbar: ja — Mutation M4
- Klasse: Ehrlich offen

**V-10 · INFO** — Review-Findings F-1 bis F-4, F-6 bis F-14, F-17 sind behoben
- Befund: Mandant B je Operation (`resumeDerivation im Mandanten B`, `disableAutomaticAdoption im Mandanten B`,
  Gegenbeispiele `…_FOREIGN_TENANT`). `RENEW` je Zustand, Paar und zweiter Aufruf (`RENEW_ANY_STATE`,
  `RENEW_PAIR_BY_*`, `RENEW_NEWEST_IGNORES_RENEWED`, `again`). Bedingung vor eigener Person
  (`FOUR_EYES_BEFORE_CONDITION`, `conditionBeforePerson`) und Berechtigung vor Bedingung
  (`*_CONDITION_BEFORE_PERMISSION`). Ursachencodes der Wiederaufnahme (`VERIFICATION_MISMATCH` u. a., Z. 270).
  `propose`, `withdraw` und Ausschalten ohne Identität (`needsNoIdentityToProposeAndWithdraw`,
  `PROPOSE_NEEDS_IDENTITY`). Der KDoc der `REJECT`-Zeile ist korrigiert. Der Fixture-Vertrag „kein Worker,
  Neuableitung bleibt `RUNNING`“ steht in §6. Die README nennt die Träger je Punkt. F-5 ist nur im Plan, nicht in
  Welle und Roadmap behoben (V-1).

**V-11 · INFO** — Die Doubles der Nacharbeit sind vertragskonform, und je Port fängt eine neue Mutation die Verletzung
- Befund: M1 (Abbildung), M2 (Erstübernahme) und M3 (Aufträge) färben `ContractGateTest` rot. Die Mengengleichheit von
  `ViolationTests` bleibt grün (Ausgangslauf). Die Nacharbeit ändert nur Testkit-Code.

## Negativbefunde

- **DoD je Zeile:** Liefer-Punkte `POR-SC`, `ADP-SC` und `MAP-SC` stehen als Szenarien mit `portId` und Kürzel im
  Code, Teil-Vermerke je Fall. Die Häkchen sind offen bis zur Closure, und die DoD sagt nichts zu, was „Benannt
  statt gebaut“ oder „Ausdrücklich NICHT“ ausschließt: geprüft, ohne Befund (außer V-6 am Kopf).
- **`InventoryPort`, `resumeTarget`, `releasableTargets`, `confirmAccountRelease`:** weder gebaut noch zugesagt. Die
  Doubles werfen `UnsupportedOperationException` mit Begründung, die README sagt „tragen keinen Fall (Träger
  `slice-204`)“: geprüft, ohne Befund. Die Datei `slice-204` existiert, ihr DoD und ihre Ausschlüsse tragen genau
  diese Punkte, nicht die Architect-Fragen: geprüft; Welle und Roadmap fehlen (V-1).
- **Lastenheft vor Spezifikation:**
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) (eigene Person, jüngster Auftrag) und l)
  (Freigabe, Ausschalten, eine offene Änderung) gegen `SPEC-408` Nr. 1 bis 7 und `SPEC-119` Nr. 3, `SPEC-483` Nr. 5.
  Die Szenarien lesen nur, was die Spezifikation sagt. Die Lesarten stehen in den Vermerken (Fragen 1 bis 8), nicht
  als Wahrheit außer V-7: geprüft, ohne Befund.
- **Zweite `PERSON`-Identität bei Abbildung und Erstübernahme:** `SPEC-348` Nr. 13 und `SPEC-408` Nr. 6 gelesen, der
  Fall `MAP-SC-03` und `ADP-SC-03` steht (Freigabe gelingt, zweiter Principal derselben Identität wird abgewiesen).
  Die Lesart ist kein Fehler gegenüber `slice-194` Verifikation F-3. Offen bleibt nur der Fall bei `decide` (V-4).
- **Teil-Vermerke und Nummern der Architect-Fragen:** Kennzeichnung 1 bis 8 stimmt mit Plan §3 überein (`MAP-SC-01`
  Frage 3, `MAP-SC-03` Frage 4, `MAP-SC-04` Frage 2, `POR-SC-02/-03` Frage 1, `POR-SC-04` Frage 7, `POR-SC-05`
  Frage 2, `ADP-SC-10` Frage 8): geprüft, ohne Befund. Frage 7 und Frage 8 sind echte, im Plan sichtbare Lücken der
  Spezifikation (`SPEC-483` Nr. 5 nennt die `version`-Erhöhung nicht, `SPEC-408` Nr. 4 a) den Fall „schon aus“ nur
  für die Version).
- **`AGENTS.md` §3.2:** keine Suppression im Diff (`@Suppress`, `@SuppressWarnings`, `noqa`): geprüft, ohne Befund.
- **`AGENTS.md` §3.6:** `.a-check.yml` und die Detekt-Konfiguration sind unverändert: geprüft, ohne Befund.
- **`AGENTS.md` §3.7:** KDoc und Vermerke im Diff nennen den Zustand; die `REJECT`-Zeile ist korrigiert: geprüft,
  ohne Befund.
- **`AGENTS.md` §3.8:** `make stempel-check` grün. Die Stempel stammen vom Lauf, die geänderte Einheit
  `open-iam-testing` ist aus dem Lauf auf demselben Hash übernommen. Dass ein Stempel nicht von Hand geschrieben ist,
  prüft allein die Stichprobe, sie lief grün: geprüft, ohne Befund.
- **`AGENTS.md` §4:** Zeile und Fließtext nennen keine Zahl aus dem Bestand, nur Ports und Kürzel (außer V-5 an der
  Bindung): geprüft.
- **120 Zeichen:** In `src/main` des Diffs keine Zeile darüber (Vorgabe nur dort, `implement-slice.md` Schritt 14).
  Sechs Zeilen in `src/test` (`MemoryProvisioningOrders.kt`, `MemoryTargetChanges.kt`,
  `ProvisioningOrderCatalog.kt`) sind länger, von der Vorgabe nicht erfasst: geprüft, ohne Befund.
- **Fremde Änderungen im Diff `58fdab18..HEAD`:** `repo.mk`, `tools/repo/stempel-probe.sh` und
  `spec/specification.md` stammen aus `slice-203` und `slice-182`, nicht aus `slice-195`. Dessen Commits `4b6688ee`
  und `897c416c` ändern nur Testkit, Plan, README, Entwicklerdoku und Stempel: geprüft, ohne Befund.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 (V-1 bis V-3) |
| LOW | 5 (V-4 bis V-8) |
| INFO | 3 (V-9 bis V-11) |

**Finding-Klassen dieses Laufs:** Träger ohne Welle · Träger nimmt den Punkt nicht an · Überlebende Mutation · Lesart
ohne Kennzeichnung · Bindung nicht nachgezogen · Bezug ohne Zusage · Behauptung ohne Bestätigung

## Verdikt

**Merge-blockierend:** ja. **Verifikation nicht bestanden.** Die DoD ist gebaut, und die Nacharbeit trägt: alle sechs
MEDIUM des Reviews sind im Code behoben, drei neue Mutationen färben rot, und die zweite `PERSON`-Identität bei
Abbildung und Erstübernahme ist gelesen und als Fall gebaut. Drei MEDIUM blockieren die Closure, weil sie die
Träger-Zusagen betreffen (V-1, V-2) und eine Lücke bei Berechtigung vor Existenz, die die Spezifikation entscheidet
(V-3). Kein HIGH.

**Übergabe:**

- An den **Planner:**
  - V-1: `slice-204` in `wave-002-ports.md` und Roadmap-Drift-Log eintragen; „vier Ports“ in der Welle auf drei Ports
    und `slice-204` ändern; Reihenfolge zu `slice-147` und zu den Slices, die dieselben Dateien ändern, festlegen.
  - V-2: Träger für die acht Fragen benennen und §6 und §1 anpassen (sechs auf acht, Träger auf den neuen).
  - V-6: Bezug des Kopfes auf [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) begrenzen und
    [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) auf `slice-204`
    verweisen.
  - V-3 und V-4: Lesart entscheiden (Spezifikation oder Frage).
- An den **Implementer:**
  - V-3: Fall „unbekannte Kennung ohne Berechtigung“ für `decide` und `resumeDerivation`, wenn der Planner die Lesart
    bestätigt.
  - V-5: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) in die Bindung der README-Zeile.
  - V-7: Satz im Plan an Frage 7 und 8 anpassen.
  - V-8: Beleg der Durchstiche mit Commit und Dateiliste in §7 ablegen oder neu fahren.

DoD-Häkchen bleiben offen bis zur Closure. Die Finding-Klassen gehören in die Closure-Notiz §7.

Der Wegwerf-Worktree `../open-iam-ver195` ist entfernt (`git worktree list` zeigt ihn nicht mehr), und der Hauptbaum
war sauber.
