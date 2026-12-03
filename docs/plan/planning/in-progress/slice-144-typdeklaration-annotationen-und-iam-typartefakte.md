# Slice slice-144: Typdeklaration: Annotationen und `TypeModuleProvider` in `blf-api`, die drei IAM-Typartefakte

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen);
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
(Scope); [ADR-0002](../../adr/0002-code-first-objektmodell.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-253` · `SPEC-254` · `SPEC-076` · `SPEC-110` · `SPEC-279` · `SPEC-079` · `SPEC-308`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-144`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Typmodul lässt sich nach `SPEC-253` deklarieren: `blf-api` trägt die Annotationen (`@ObjectType`,
`@Attribute`, `@Relation`, `@Required`, die Ergänzungen nach Nr. 3, `@Extensible`, `@Managed`,
`@ParticipantRequired`) in der Form von `SPEC-253` Nr. 12 und den Provider `TypeModuleProvider`; die Typartefakte
setzen die Kennzeichnungen nach Nr. 12 d). `open-iam-identity-types`, `open-iam-access-types` und
`open-iam-provisioning-types` deklarieren
ihre Typen `identity`, `org_unit`, `role`, `access_offer` und `account` mit den Attributen aus `SPEC-253` Nr. 10 und
registrieren sich über `ServiceLoader`. Bei der Planung steht keine der Annotationen in `blf-api`, und die drei
Typartefakte tragen nur ihre Build-Datei.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Laden, Prüfen und Registrieren der Typen (`TYPE_REGISTRATION_INVALID`), der Snapshot, die Prüfung der
  Kennzeichnungen an fremden Typen und `@ExtendsType` (`SPEC-253` Nr. 8 b)) — `slice-145`; es nennt sie in Ziel und
  Tabelle.
- Der Test, dass ein Typmodul keine Logik trägt — `slice-075` (ohne Welle; Zuordnung zur Welle ist Entscheidung der
  Roadmap).
- Ableitung der Schemadatei — `wave-003-persistenz`; Typen der Beispieldomäne der Anwendung — Referenzanwendung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Annotationen und `TypeModuleProvider` stehen in `blf-api` in der Form von `SPEC-253` Nr. 12 (ohne
      `@ExtendsType`, `slice-145`); die Ergänzungen sind die geschlossene Menge nach `SPEC-253` Nr. 3, die Datentypen
      die nach `SPEC-254`.
- [x] Die drei Typartefakte deklarieren die Typen und Attribute nach `SPEC-253` Nr. 10 mit den Kennzeichnungen nach
      Nr. 12 d) und hängen allein von `blf-api` ab; `make architecture-check` grün, `make architecture-fixtures`
      unverändert grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` (neue Datei `Types.kt`) | neu | die Annotationen nach `SPEC-253` Nr. 2, 3, 12 (mit `@Extensible`, `@Managed`, `@ParticipantRequired` und den Kennzeichnungen von `@Relation`), `TypeModuleProvider` |
| `blf-api` (neue Testdatei `TypeDeclarationTest.kt`, Testressource `META-INF/services`) | neu | Retention, Werte, Kennzeichnungen und Wiederholbarkeit zur Laufzeit; Provider über `ServiceLoader` |
| `open-iam-identity-types` (`IdentityTypes.kt`, `IdentityTypeModule.kt`, `META-INF/services`) | neu | `identity` (ohne Konstruktorfelder) und `org_unit` mit den Relationen nach `SPEC-253` Nr. 10 d), e) und den Kennzeichnungen nach Nr. 12 d) |
| `open-iam-access-types` (`AccessTypes.kt`, `AccessTypeModule.kt`, `META-INF/services`) | neu | `role` nach Nr. 10 a), `access_offer` nach Nr. 10 f), mit den Kennzeichnungen nach Nr. 12 d) |
| `open-iam-provisioning-types` (`ProvisioningTypes.kt`, `ProvisioningTypeModule.kt`, `META-INF/services`) | neu | `account` nach Nr. 10 b) mit `AccountState` und den Kennzeichnungen nach Nr. 12 d) |
| die drei Typartefakte (`DeclarationReader.kt` und je ein Test unter `src/test`) | neu | liest die Deklaration per Java-Reflection und hält Typ (bei Listen mit Elementtyp), Feld, Pflicht, Ergänzung, Relation und Kennzeichnung gegen Nr. 10 und Nr. 12 d) |
| `stempel/` | update | schreibt `make test` |

`tools/repo/architecture-settings.gradle.kts` und `.a-check.yml` bleiben unverändert: kein neuer Pfad, die Build-Dateien
der Typartefakte tragen weiter allein `blf-api`.

- Die Attributlisten stehen in `SPEC-253` Nr. 10 a) bis f) und `SPEC-308` Nr. 1; wo ein Attribut dort nicht steht, ist
  es eine Spec-Lücke.
- **Gelesen wurden:** `SPEC-254` (Datentypen, zulässige Ergänzungen), `SPEC-337` Nr. 1, `SPEC-338` Nr. 3 (Relationen),
  `SPEC-125` b), `SPEC-308` Nr. 1.

**Benannt statt gebaut:**

- `@ExtendsType` (`SPEC-253` Nr. 8 b)) ist nicht gebaut; Träger ist `slice-145` (Ziel, Tabelle und DoD nennen es).
- Das Prüfen der Kennzeichnungen an fremden Typen und das Halten als eigene Sicht (`SPEC-253` Nr. 12 d)) ist nicht
  gebaut; Träger ist `slice-145`.
- Der Test des Typartefakts hält die Kennzeichnungen je Typ und Relation; die Typregistratur prüft nicht, dass der
  genannte Typ sie trägt (`SPEC-253` Nr. 12 d)).
- Der Leser der Deklaration (`DeclarationReader`) steht in jedem der drei Typartefakte in gleichem Wortlaut; ein Modul
  dafür brächte eine neue Kante zu den Typartefakten, die `SPEC-076` d) nicht vorsieht. Grenze bis `slice-145`: Mit der
  Typregistratur liest sie die Deklaration selbst, und die Tests der Typartefakte stützen sich dann auf sie statt auf
  drei Kopien.
- Die Untergrenze von `maxAssignmentDays` (und `maxAccessDays`) trägt der Typ nicht; der Anwendungsfall prüft sie
  (`SPEC-253` Nr. 10 a), Lesart der Spezifikation).

**Lesarten der Spezifikation, die der Slice baut (geschlossen in `SPEC-253` Nr. 10 und Nr. 12):** `identity` ist eine
Klasse ohne Konstruktorfeld; `account.state` ist Pflicht, `activationPending` nullbar; `Class<*>` statt `KClass` in
`TypeModuleProvider.types` (`SPEC-076` d)).

**Öffentliche API von `blf-api` nach
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
mit der ersten Veröffentlichung** (Änderung nur mit der Versionsentscheidung nach `SPEC-079`): `RELATION_UNBOUNDED`
(`Int.MAX_VALUE`), `@Range(min: String, max: String)`, die Voreinstellungen `min = 0` und `max = Int.MAX_VALUE` von
`@Size`, `min = 0` von `@Relation`, die Voreinstellungen `false`, `false`, `true` der Kennzeichnungen von `@Relation`,
`@Pseudonymized(value)`. Ein Gate für den API-Diff führt `harness/README.md` nicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Typen von `role` und `access_offer` brauchen Festlegungen
  jenseits `SPEC-253` Nr. 10; sie wandern in einen Slice mit der Spec-Änderung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-253` oder `SPEC-254` wird geändert, oder
  [ADR-0002](../../adr/0002-code-first-objektmodell.md) wird abgelöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen bis auf eine. Die Kennzeichnungen nach `SPEC-253` Nr. 10 d)
  (Review F-1), die Setzungen der Annotationen (F-4, F-5) und die Untergrenze von `maxAssignmentDays` (F-9) stehen in
  `SPEC-253` Nr. 12 bzw. in §3 (Architect `cb2b77a1`, Einarbeitung `deafaed3`). **Weiter offen — Lücke, Träger:
  Architect (Antwort in Closure-Notiz bzw. Spec-Nachzug):** `SPEC-253` Nr. 12 nennt für `managed`, `removedWithTarget`
  und `readableViaObjectPorts` keine Voreinstellung und sagt „ein Element ohne Voreinstellung ist Pflicht“; der Code
  setzt `false`, `false`, `true` (Verifikation V-2, Test hält sie). Der Architect nennt die Voreinstellungen in der
  Spezifikation oder macht die Elemente zu Pflicht; dieser Slice ändert `spec/` nicht. Register:
  `BEO-ALL/spec-setzung-wird-oeffentliche-api` (Datei `slice-144`); Trigger: die erste Veröffentlichung von `blf-api`
  (`SPEC-079`), vorher klärt der Architect.
- Logik rutscht in ein Typmodul, bevor `slice-075` den Test baut; bis dahin hält das Review die Regel (`SPEC-076` d)) —
  **Ausgang:** entfallen: Review und Verifikation lasen alle Quelldateien unter `src/main` der drei Typartefakte und
  `Types.kt`, kein Befund; der Trigger von [ADR-0002](../../adr/0002-code-first-objektmodell.md) (ein übersehener Fall)
  ist nicht eingetreten. Der Test selbst bleibt bei `slice-075` (`open/`).
- `DeclarationReader` steht dreimal gleichlautend; eine Änderung an einer Kopie lässt die anderen stehen — **Ausgang:**
  weiter offen, akzeptiert; Träger: `slice-145` (Ziel und Risiko nennen den Leser seit dieser Closure; Verifikation
  V-3), Trigger: Start von `slice-145`; Register `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (Datei `slice-144`).
  Die Kopien sind in Wortlaut gleich (Verifikation: `diff` ohne Paketzeile leer).
- Review F-2 (`@ExtendsType` ohne Träger): **Ausgang:** weiter offen mit Träger `slice-145` (Ziel, Tabelle und §3 nennen
  es seit `984a22db`); Trigger: Start von `slice-145`;
  [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) hängt an ihm.
- Review F-1, F-3, F-8, F-9 und Verifikation V-1, V-3, V-5: **Ausgang:** entfallen. F-1: Form der Kennzeichnungen in
  `SPEC-253` Nr. 12 d) und im Code, je Typ und Relation gehalten (18 Mutationen der Verifikation rot); F-3: der Leser
  führt den Elementtyp, Mutation `List<Long>` rot; F-8: Konstante und KDoc geändert; F-9: §3 nennt die Lesart; V-1: die
  Durchstiche sind gefahren (§7); V-3: Halbsatz in `slice-145`; V-5: der Nachweis wird durch den Lauf in §7 ersetzt.
- Review F-4 und Verifikation V-4 (Java-Fall): `@Pseudonymized` trägt `value` (`SPEC-253` Nr. 12 c)), ein Fall in Java
  fehlt (nur Kotlin-Probe) — **Ausgang:** weiter offen, akzeptiert als Grenze; Träger: Register
  `BEO-ALL/spec-setzung-wird-oeffentliche-api`; Trigger: ein Typmodul in Java kommt in den Bestand oder ein Fall von
  `slice-145` liest `@Pseudonymized` an einem Java-Typ. Die beiden Test-Zeilen über 120 Zeichen (V-4) sind kein
  Verstoß: die Regel gilt für `src/main`.
- Review F-5: Setzungen als öffentliche API von `blf-api`
  ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität): `RELATION_UNBOUNDED`,
  `@Range(String, String)`, Voreinstellungen von `@Size` und `@Relation`, `@Pseudonymized(value)`), kein Gate für den
  API-Diff —
  **Ausgang:** weiter offen, akzeptiert; Träger: `slice-147` (der Architect legt dort die Form des Signaturstands fest
  und nennt, ob er die Annotationen trägt; Halbsatz in §1 seit dieser Closure); Trigger: die Festlegung des
  Signaturstands bzw. die erste Veröffentlichung (`SPEC-079`).
- Review F-6 (`Class<*>` statt `KClass`) und F-7 (Pflicht am Verhalten gelesen) — **Ausgang:** weiter offen, akzeptiert.
  F-6: Lesart aus `SPEC-076` d), Trigger: `SPEC-253` Nr. 4 a) legt `KClass` fest oder die Importliste von `SPEC-076` d)
  ändert sich. F-7: der Test wird rot, nicht still grün, wenn die Parameterprüfung des Compilers entfällt; Trigger:
  `-Xno-param-assertions` in `build-logic` oder ein Java-Typmodul mit `@Required` (der Leser liest dort nur den Namen).
  Träger beider: Register `BEO-ALL/spec-setzung-wird-oeffentliche-api` (Datei `slice-144`) und das Review.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review, Verifikation und Closure sind „gleiche Maschine, anderer Kontext“ (`modul-08-agentenrollen.md`):
Bauer, Reviewer, Verifier und Planner sind Subagenten derselben Maschine `open-iam-w1`, kein zweiter Mensch und keine
zweite Maschine.

- **Ergebnis:** `blf-api` trägt die Annotationen der Typdeklaration (`Types.kt`: `@ObjectType`, `@Attribute`,
  `@Relation`, `@Required`, die sieben Ergänzungen, `@Extensible`, `@Managed`, `@ParticipantRequired`) und
  `TypeModuleProvider`; `open-iam-identity-types`, `open-iam-access-types` und `open-iam-provisioning-types`
  deklarieren `identity`, `org_unit`, `role`, `access_offer` und `account` mit den Attributen nach `SPEC-253` Nr. 10 und
  den Kennzeichnungen nach Nr. 12 d), je mit einem Test, der die Deklaration per Reflection gegen Nr. 10 hält. Bau
  `f8ce5426`, `fdd6f875`, `a0d55bea` (zwei davon Stempel nach dem Rebase); Spec-Nachzug `cb2b77a1`; Träger der
  Erweiterung in `slice-145` `984a22db`; Einarbeitung des Reviews `deafaed3`, Stempel `6d1a5720`. Review
  [`docs/reviews/2026-12-03-slice-144.md`](../../../reviews/2026-12-03-slice-144.md) (`834e0a83`): 0 HIGH, 3 MEDIUM,
  1 LOW, 5 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-144-verifikation.md`](../../../reviews/2026-12-03-slice-144-verifikation.md)
  (`8fc465db`): 0 HIGH, 1 MEDIUM, 2 LOW, 2 INFO; Zeilen 1 bis 5 der DoD bestätigt, 18 Mutationen rot.
- **DoD, Stand der Closure:** Zeile 1 und 2 (Annotationen, Typartefakte) bestätigt durch die Verifikation,
  Zeile 3 (`make gates`) durch den Lauf unten, Zeile 4 und 5 (Review, Doku) durch die beiden Reports und
  `SPEC-253` Nr. 12; Zeile 6 bis 9 durch diese Notiz. Keine Zeile hängt an einer `Proposed`-ADR. Die Lücke der
  Voreinstellungen (V-2) ändert keine Zeile: Sie betrifft die Spezifikation, nicht die Zusage der DoD.
- **Beleg der Pflichtläufe nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3
  (Verifikation V-1):**
  - Gefahren in dieser Closure im Arbeitsbaum außerhalb des Repos (`git worktree`),
    nacheinander: `make gates` (23:33 bis 23:38), `make durchstich` (23:38), `make durchstich-keycloak` (23:38 bis
    23:39), `make durchstich-ganzer-weg` (23:39 bis 23:40), je **Exit 0**; Arbeitsbaum vor und nach jedem Lauf sauber
    (`git status` leer); `docker ps` vor jedem Lauf und danach ohne Container, nichts Fremdes angefasst.
  - Stand: `8fc465db` (Hauptzweig, gleich `origin/main` zur Zeit des Laufs; die Closure-Commits folgen ihm). Dateiliste
    seit dem Beleg: allein Markdown unter `docs/` (diese Closure: Plan, Register, `slice-145`, `slice-147`) und
    `stempel/`; kein Kotlin, keine Build-Datei.
  - Zwischen dem Stand der Verifikation (`6d1a5720`) und `8fc465db` liegen Änderungen anderer Slices (`slice-138`,
    Ports der Pseudonymisierung in `blf-api` und `blf-testing`); der Lauf deckt den Stand mit ihnen, das Urteil über sie
    fällt der Review von `slice-138`.
  - Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf dem Hauptzweig bis zur Übernahme nicht
    weiter ändern.
- **Was hat funktioniert:** Die Mutationstabellen von Review (15) und Verifikation (18) fuhren in Wegwerfkopien und
  fanden, was „rot unter Mutation“ nur behauptet hätte: die einzige grüne Mutation (Elementtyp der Textlisten, F-3)
  wurde behoben und von der Verifikation rot gesehen. Die Benennung der Lesarten vor dem Bau (`identity` ohne
  Konstruktorfeld, `account.state` Pflicht, `Class<*>`) hielt: Review und Verifikation fanden keine, die der Plan nicht
  nannte, außer F-9.
- **Was ging anders als geplant:**
  - **Review F-1, F-2:** Der Plan führte die Kennzeichnungen und `@ExtendsType` als Spec-Lücke ohne Ausgang;
    die Kennzeichnungen schloss der Architect (`cb2b77a1`), `@ExtendsType` bekam seinen Träger in `slice-145`
    (`984a22db`), und die Typartefakte setzen die Kennzeichnungen seit `deafaed3`.
  - **Review F-3, F-4, F-5, F-8, F-9:** Elementtyp der Liste, Element `value`, `@Range` mit `String`, Konstante und
    KDoc, Lesart in §3 — behoben (`cb2b77a1`, `deafaed3`).
  - **Verifikation V-1, V-3, V-5:** Beleg gefahren (oben); Halbsatz in `slice-145` (Ziel und §6); V-5 durch den Lauf
    ersetzt. **V-2:** Spec-Lücke, offen mit Träger Architect (§6). **V-4:** akzeptierte Grenze (§6).
  - **Spec-Commits:** `cb2b77a1` liegt nach dem Review; die Verifikation las ihn. Ein zweiter Leser einer anderen
    Maschine liegt nicht vor; die Frage geht an den Operator, bis dahin zählt die Closure ihn nicht als zweitgelesen
    (`BEO-ALL/spec-commit-nach-dem-review`).
- **Steering-Loop-Eintrag:** **Neuer Sensor:** die Tests der Typartefakte (`IdentityTypesTest`, `AccessTypesTest`,
  `ProvisioningTypesTest` mit `DeclarationReader` je Artefakt) und `TypeDeclarationTest` in `blf-api` halten
  Typ (mit Elementtyp), Feld, Pflicht, Ergänzung, Relation und die Kennzeichnungen je Typ und Relation gegen
  `SPEC-253` Nr. 10 und Nr. 12 d) in `make test`; 18 Mutationen der Verifikation sind je rot. **Geschärfte Regel:**
  keine neue; die Klasse `tragende-stelle-ohne-fall` (F-3) trat trotz der Zeile im Reviewer-Skill im Bau auf, Review
  und Verifikation fanden sie, nicht der Bauer. **Benannte Spec-Lücke:** die Voreinstellungen von `managed`,
  `removedWithTarget` und `readableViaObjectPorts` (V-2), Träger Architect (§6). **Gelernt:** Ein Wächter, der eine
  Deklaration über Reflection liest, hält nur, was sein Leser ausgibt; ein Leser, der den Typ auf den Klassennamen
  kürzt, lässt die Mutation des Elementtyps grün (F-3), und eine Setzung, die der Bau zur öffentlichen API macht,
  braucht vor der ersten Veröffentlichung eine Zeile in der Spezifikation (F-4, F-5, V-2) — sonst bindet sie die
  Binärkompatibilität ohne Entscheidung. Das Register zählt beide Seiten (unten).
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-144.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-3)
  - `BEO-ALL/auslassung-ohne-benennung` (F-1, F-2, F-9)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-8)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-1, V-5)
  - `BEO-ALL/spec-commit-nach-dem-review` (`cb2b77a1`)
  - neu `BEO-ALL/spec-setzung-wird-oeffentliche-api` (F-4, F-5, F-6, V-2)
  - neu `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (V-3)
  - Keine Klasse trifft: F-7 (INFO, akzeptiert, trat einmal auf) und die Test-Zeilen über 120 Zeichen (V-4; die Regel
    gilt für `src/main`, `BEO-ALL/kotlin-zeile-ueber-120-zeichen` zählt sie nicht).
  - Schwelle 3: Die fünf vorhandenen Klassen tragen `verkörpert`; die zwei neuen liegen bei 1×. `wave-002-ports` läuft,
    ein Lese-Schritt ist mit diesem Slice nicht fällig.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: `slice-145` (`@ExtendsType`, Kennzeichnungen an fremden
  Typen, Zusammenführung der drei Kopien des Lesers, Trigger: Start), `slice-147` (Signaturstand, ob er die Annotationen
  von `blf-api` trägt), `slice-075` (Test auf Logik im Typmodul), der Architect (Voreinstellungen, V-2) und das
  Register.
- **Risiken aus §6:** alle mit Ausgang (§6): entfallen Logik im Typmodul, F-1, F-3, F-8, F-9, V-1, V-3, V-5; weiter
  offen mit Träger und Trigger die Lücke V-2, `@ExtendsType`, die drei Kopien, die Setzungen als öffentliche API, der
  Java-Fall, F-6 und F-7.
- **Drei Paarungen:** Anker: keine neue Regel mit Anker `seit slice-144`; die Sensoren sind die Tests oben. Folge-Slice:
  keiner angelegt; Träger sind `slice-145`, `slice-147`, der Architect (V-2) und das Register. Register: die sieben
  Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
