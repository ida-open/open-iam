# Verifikation: slice-345 — 2026-12-13

**Gegenstand:** slice-345, Zweig `slice-345`, Stand `26aae6a03` auf der Basis `68bb745ea`. Der Stand enthält die
Nacharbeit zum Review und dessen Nachschau. `main` ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (samt „Ausdrücklich NICHT“), §3 (Matrix der Stände, Fall je Zelle, Mutationen M1 bis M35),
§5 und §6 des Plans; der Plan von slice-413 (E1 bis E7) und die DoD von slice-333;
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), Nr. 4,
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `SPEC-337` Nr. 1 bis 3,
`SPEC-338` Nr. 2 und 3, `SPEC-339` Nr. 2 und 3 a), `SPEC-340` Nr. 1 bis 3, `SPEC-346` Nr. 1 bis 3, `SPEC-382` Nr. 1,
`SPEC-539`, `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7, `SPEC-545` Anm. 12;
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten); das Review samt Nachschau (F-1 bis F-4,
I-1, I-2).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe in einem Wegwerf-Arbeitsbaum von `26aae6a03`, mit `systemd-run --user --scope -p MemoryMax=…` und `timeout`,
höchstens einer zur selben Zeit. Der Baum ist danach entfernt.

- **`make test` mit `STICHPROBE=test-open-iam-identity-jdk21,test-open-iam-identity-jdk25`** (8G): Exit 0. 46 von 48
  stempelbaren Einheiten übernommen, beide Einheiten von `open-iam-identity` liefen als Stichprobe mit `PASS` unter
  demselben Hash wie der eingecheckte Stempel. Danach war der Baum unverändert, auch die Messdatei
  `stempel/test-open-iam-identity-jdk21.abdeckung` ist byte-gleich.
- **`make stempel-check`** ohne Docker (4G): Exit 0 mit „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit wird mit fehlendem oder ungültigem Stempel genannt
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make coverage-check`** (4G): Exit 0. `open-iam-identity`: Zeilen 68,7 % (268/390), Zweige 48,7 % (188/386),
  Untergrenze 65, kein Hinweis auf eine höhere Untergrenze. Hinweise nennt der Bericht allein für Module, die der Slice
  nicht berührt.
- **Zeilen je Quelldatei:** Die Messdateien aller Einheiten der Herkunft habe ich mit JaCoCo (Klassenpfad aus
  `build/stempel/abdeckung/werkzeug`) gegen die Klassen von `open-iam-identity` ausgewertet. Die Summe ist 268 von 390
  wie im Gate. Ergebnis unter *Ungedeckte Zeilen* unten.
- **`make spec-abdeckung`** (4G): Exit 0, 0 Befunde. Die Fallliste führt sieben Tags mit `LH-*` aus den Testquellen von
  `open-iam-identity`, alle mit Kriterium `-`. Die Matrix führt
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) als Zeilen ohne Kriterium (3 bzw. 2
  Unit-Fälle). Happy, Boundary und Negative beider stehen weiter unter *Ohne Nachweis*. Es erscheint also kein
  Kriterium fälschlich als gedeckt.
- **Mutationen** (6G), je ein Lauf von `:open-iam-identity:test` (51 Fälle). Gewählt habe ich drei Stellen, die weder
  §3 noch das Review mutiert hat:

  | Mutation | Änderung | Ergebnis |
  |---|---|---|
  | V-M1 | `RecordDormancy.isDormant`: `rows.any { … == key }` zu `rows.all { … }` | rot: R5 („der Eintrag des Principals auf der zweiten Seite zählt“) |
  | V-M2 | `PrincipalRecords.detached`: allein die erste genannte `keyId` (`referenced.take(1)`) | rot: S6 („die Zeile ohne Aussteller wird unter jeder genannten keyId gesucht“) |
  | V-M3 | `resolveActor`: Person des `ActorRecord` ist `identityId` statt der heutigen Person | rot: I13 („der Stand einer Handlung hält Identität und Person des Principals“) |

- **`make docs-check-host`** auf dem Stand mit diesem Bericht: Exit 0.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `.harness/state/gates-passed.head` nennt `29cf7ac40`. Danach folgen allein Plan, slice-413, der Review-Report und
  Stempel aus diesem Gate-Lauf (`stempel/test-open-iam-identity-*`, `stempel/test-referenzanwendung-*`). Die Stempel
  halten mein `make stempel-check`, die Doku mein `make docs-check-host`.
- Die Mutationstabelle M1 bis M35 in §3 und die Mutationen des Reviews (M-A bis M-C, M34 in der Nachschau).

Nicht gefahren habe ich `make gates`, `make integration-test` und die E2E-Targets; zu den E2E siehe V-2.

## DoD

- **Identität** (`RecordPrincipalIdentity`, `PrincipalRecords`, `PrincipalKeys`, `PersonCreation`,
  `OrganisationRootCreation`): erfüllt, mit V-1. Die Zellen I1 bis I14, S1 bis S8, P1 bis P12 und A1 bis A3 haben
  ihre Fälle in `PrincipalResolutionTest`, `PrincipalLookupTest`, `SamePersonTest` und `ModuleCreationTest`, wie die
  Tabelle „Fall je Zelle“ sie nennt. Je Zusage gibt es Treffer und Nicht-Treffer. Die Klassen sind bis auf eine Zeile
  gedeckt (V-1).
- **Verzeichnis und Ruhe** (`RecordIdentityDirectory`, `RecordDormancy`, `RecordSourceAttributes`,
  `ActorMembershipView`): erfüllt. R1 bis R7 in `DormancyTest`, Q1 in `RecordSourceAttributesTest`, P7 bis P11 über
  `ActorMembershipView`, V1 über die vorhandenen Fälle in `RecordIdentityDirectoryTest`. `RecordDormancy` ist ganz
  gedeckt.
- **Untergrenze:** erfüllt auf dem Stand des Zweigs. 268 von 390 sind 68,7 %, das größte Vielfache von 5 darunter ist
  65 ([ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7). `SPEC-539` und
  `tools/repo/coverage/untergrenzen.txt` führen Zeichen für Zeichen dieselbe Zeile mit `open-iam-identity 65`.
  `make coverage-check` meldet für das Modul keinen Hinweis. Die Historienzeile vom 2026-12-13 nennt allein Modul, Wert
  und `SPEC-539`, keine ADR, keinen Slice, keine Welle und keinen Commit. Der Closure-Stand ist ein anderer (V-3).
- **Erwartungen aus Spezifikation und Lastenheft:** erfüllt. Jeder neue Fall trägt einen Tag `@spec` an sich oder an
  seiner Klasse (`SPEC-545` Anm. 12 Nr. 1 d)). Meine Stichprobe gegen die Spezifikation:
  - I12: `SPEC-339` Nr. 2 und Nr. 3 a) legen die Fälligkeit auf den Beginn des Folgetags in der Zone des Mandanten.
    Für den 10. Dezember in `Europe/Berlin` ist das 23:00 Uhr UTC; der Fall prüft eine Nanosekunde davor und genau
    dann.
  - I9, I10: `SPEC-382` Nr. 1 führt `identity { identityId, kind, active }` im Subjekt. Eine nicht aktive Identität
    ist also ein Ergebnis der Auflösung, die Abweisung folgt im Autorisierungsschritt. `requireDecisive` folgt
    `SPEC-348` Nr. 2.
  - I6, I7: `SPEC-346` Nr. 3 Satz 3 stellt b) vor c); der Fall prüft `IDENTITY_CONTEXT_MISMATCH` vor `ACCESS_DENIED`.
  - R1, R6: `SPEC-340` Nr. 2 bestimmt eine Relation durch Art, Quelle und Ziel, höchstens ein Eintrag je Identität und
    Beziehung, ein erneutes Schreiben erhöht `version`.
  - A1, A2: `SPEC-338` Nr. 2 verlangt für die Person die Berechtigung zum Anlegen eines Objekts `identity`, keine
    eigene; `SPEC-337` Nr. 3 verlangt für die Einheit `organisation.manage`. Die Fälle prüfen genau das.

  Keine dieser Erwartungen folgt allein aus dem Ist. Kein Fall baut eine Identität in `DELETED` für `resolve`,
  `assignedIdentity` oder die P-Zellen auf (E1).
- **Mutationsproben:** erfüllt. Die Tabelle in §3 führt M1 bis M35 mit Stelle, Mutation und beobachtetem Lauf. Jede
  grüne Mutation (M4, M20, M23, M31, M35) trägt eine Begründung aus der Spezifikation, M33 zusätzlich den Träger E7.
  Meine drei Mutationen werden rot.
- **Reiner Test-Slice:** erfüllt bis zur Closure. Der Diff `68bb745ea..26aae6a03` ändert außerhalb von `docs/plan/` und
  `docs/reviews/` allein `iam/application/open-iam-identity/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
  `tools/repo/coverage/untergrenzen.txt` und `stempel/`. Hauptcode und Testnähte gibt es nicht. Die Zeile mit
  `git diff --stat` in §7 steht aus.
- **`make gates`:** erfüllt nach `gates-passed.head`, wie oben. Zu den E2E-Targets siehe V-2.
- **Review:** erfüllt. Report mit Nachschau liegt vor, alle Findings geschlossen; I-1 ist erledigt, `main` führt die
  andere Kennung als slice-414.
- **Doku-Update bei öffentlichem Vertrag:** entfällt. Der Diff berührt keinen Vertrag.
- **Closure-Notiz, Register, Ausgang der Risiken, Paarungen:** stehen aus und gehören zur Closure. Zu den Risiken aus
  §6 liegt der Ausgang nach diesem Stand nahe: Das erste (80 % nicht erreichbar) ist eingetreten, getragen von
  slice-413 und slice-333; das zweite (Verhalten gegen die Spezifikation) ist eingetreten mit E1, Träger slice-413.
- **DoD gegen „Ausdrücklich NICHT“:** mit V-2. Keine Zeile der DoD verlangt Hauptcode, Fälle zur geschützten
  Änderung oder einen Durchstich als Ersatz. Die Zeile zu `make gates` sagt E2E-Läufe an der Closure zu, die die
  Spezifikation für diesen Diff ausschließt.

## Entscheidungs-Konformität

- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:** eingehalten, oben.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), Nr. 4:** Alle neuen Fälle liegen im
  Quellsatz `test` und binden keine Testumgebung. Die Stempel der Integrationseinheiten sind gültig (Nr. 4 a)). Einen
  Auslöser nach Nr. 4 b) gibt es nicht (V-2).
- **[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):**
  `IdentityWelt` nutzt allein `MemoryUnitOfWork`, `MemoryRecordStore`, `MemoryRelationStore` und `MemoryLookupKeys`.
  Die Sichten in `PrincipalLookupTest`, `DormancyTest` und `SamePersonTest` delegieren an das gebundene Double und
  spielen allein ein Verhalten ein, das der Vertrag zulässt.
- **[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md):** Die Tags folgen der Form;
  kein `LH-FA` trägt ein Kriterium (Lauf oben).
- **Hard Rules:** kein `@Suppress`, keine Wanduhr, kein Move. Jede Commit-Nachricht nennt `slice-345`,
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), keine `SPEC-` oder `ARC-`.

## Plan gegen Code

Jede Zeile der Tabelle in §3 hat ihre Änderung im Diff. Die Testquellen sind die in „Neue Testquellen“ genannten;
`RecordIdentityDirectoryTest` ist unverändert, weil V1 mit „V“ auf vorhandene Fälle zeigt. Jede Zelle mit „F“ hat
ihren Fall nach „Fall je Zelle“. Abweichend steht im Plan „Zweige 190 von 386“, gemessen sind 188 (V-4).

### Ungedeckte Zeilen

| Klasse | ungedeckt | Ausgang |
|---|---|---|
| `IdentityMutationParticipant`, `IdentityMutationGuard`, `IdentityRevisions` | 68, 25, 25 | slice-333 |
| `RecordSourceAttributes` | 2 (Zeilen 26, 37: Konfiguration fehlt, `PERSISTENCE_UNAVAILABLE`) | slice-413 E6 |
| `RecordIdentityDirectory` | 1 (Zeile 114: unbekannte Zeitzone) | slice-413 E2 |
| `RecordPrincipalIdentity` | 1 (Zeile 28: `lockAssignments`) | **ohne Fall und ohne Träger** (V-1) |
| übrige Klassen des Gegenstands | 0 | — |

Teilweise gedeckte Zeilen (ein Zweig fehlt) haben ihren Träger in E3 (`mac` anderer Länge), E4 (keine UTF-8-Form), E5
(zweite Bindung), E7 (abgewiesene Anlage) oder eine grüne Mutation mit Begründung (M4, M20). Drei Zweige in
`RecordIdentityDirectory` (`checkNotNull` des Lebenszyklus, Dienstidentität ohne `identity_responsible`, fremde Person
in `members`) haben keinen Träger; sie betreffen keine Zeile und liegen außerhalb der DoD.

## Befunde

### V-1 — LOW: `RecordPrincipalIdentity.lockAssignments` ohne Fall und ohne Träger

Zeile 28 (`fun lockAssignments(tx, tenantId) = links.lock(tx, tenantId)`) ist die einzige ungedeckte Zeile des
Gegenstands, die weder einen Fall noch einen Träger hat. Sie steht nicht unter E1 bis E7 und nicht in der DoD von
slice-333. Gerufen wird sie aus der Komposition der Referenzanwendung für `ModelRightsChangeGuard` und
`AssignmentPeople`; kein Fall unter `make test` erreicht sie. §3 des Plans sagt: Eine ungedeckte Zeile ohne Zusage
bekommt keinen Fall, §7 nennt sie als Spec-Lücke mit Träger. **Verlangt:** An der Closure entweder ein Fall (etwa die
Abweisung mit `ScopeViolation` in einer Transaktion eines anderen Mandanten, nach der Stelle, die P12 trägt) oder die
Zeile mit Träger in §7, als Punkt in slice-413 oder slice-333. Das blockiert den Merge nicht.

### V-2 — LOW: DoD und §5 sagen E2E-Läufe zu, der Diff hat keinen Auslöser

Die DoD-Zeile zu `make gates` sagt: „Die Closure fährt die bestehenden E2E-Targets nach
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)“. Der Diff berührt nichts unter
`referenzanwendung/`, keinen Rahmen des Builds und keines der Skripte nach `SPEC-542` Anm. 10 Nr. 7; die geänderten
Dateien `stempel/test-referenzanwendung-*` liegen unter `stempel/`. Nach Nr. 6 b) gilt: „Ein Diff ohne Auslöser fährt
keines.“ Das ist ein Befund an der DoD, nicht am Code. **Verlangt:** Die Closure fährt keine E2E-Targets und nennt in
§7 Nr. 6 b) als Grund. Ändert der Merge von `main` einen Auslöser in den Diff des Slice, gilt das neu.

### V-3 — INFO: Closure-Stand ist nicht der verifizierte Stand

Ein Probe-Merge von `26aae6a03` in `main` (`cf21f1931`) hat einen Konflikt in `spec/specification.md`, allein in der
Historie (beide Seiten hängen eine Zeile an). `main` hat seit der Basis den Hash von `test-open-iam-identity-jdk21`
geändert; die Eingänge der Einheit sind also andere. Die DoD verlangt die Untergrenze „aus dem Lauf auf dem
Closure-Stand“. Der Abstand von 3,7 Punkten zur Untergrenze macht ein Unterschreiten unwahrscheinlich. An der Closure
bestätigt `make gates` nach dem Merge: `open-iam-identity` mindestens 65 und kein Hinweis auf eine höhere.

### V-4 — INFO: Zweigzahl im Plan

§3 „Ist nach den Fällen“ nennt „Zweige 190 von 386“. `make coverage-check` misst auf `26aae6a03` 188 von 386; die
Zeilen (268 von 390) stimmen. Die Zweige stehen in keiner Zusage der DoD. Die Closure übernimmt die gemessene Zahl.

## Verdikt

**Die DoD ist bis zur Closure erfüllt. Kein Befund blockiert den Merge.**

- Erfüllt sind die beiden Liefer-Punkte, die Untergrenze 65 mit gleichem `SPEC-539` und gleicher Konfiguration, die
  Herkunft der Erwartungen, die Mutationsproben, die Begrenzung auf Testquellen, `make test`, `make stempel-check` und
  das Review. Die Stichprobe beider Einheiten bestätigt die eingecheckten Stempel und die Messdatei byte-gleich.
- `make spec-abdeckung` liest kein Kriterium von
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) oder
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) als gedeckt.
- Jede ungedeckte Zeile des Gegenstands hat einen Fall oder einen Träger, außer `lockAssignments` (V-1).

Offen für die Closure sind:

- V-1: Fall oder Träger für `lockAssignments`;
- V-2: keine E2E-Läufe, Grund in §7;
- V-3: `make gates` nach dem Merge von `main`, Untergrenze und Hinweis bestätigen;
- V-4: gemessene Zweigzahl übernehmen;
- die Pflichten der Closure aus der DoD: `git diff --stat` in §7, Notiz mit Lerneintrag, Register, Ausgang der Risiken
  aus §6, Paarungen.
