# Slice slice-408: Budget und offene Festlegungen der Betreiberbindung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md); Träger aus
[slice-332](../done/slice-332-betreiberbindung-belegen.md) §3.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Berührte Spec-Stellen:**
[SPEC-357](../../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)
(Nr. 1, 2, 2 a), 4, 5, 7 c)) · `SPEC-445` (`TRANSACTION_MAX_ATTEMPTS`) · `SPEC-441` Nr. 2 e) · `SPEC-440` Nr. 6 g).

**Verantwortlich:** Claude (Zweig `slice-408`).

**Autor:** Claude (Implementer, aus [slice-332](../done/slice-332-betreiberbindung-belegen.md) §3).
**Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Übernahme der Bindungen in `blf-security` folgt `SPEC-445`, und die Spezifikation legt fest, was die
Prüfung und die Übernahme heute ohne Festlegung tun. Die Punkte stammen aus §3 von slice-332 (E1 bis E13). Die Fälle,
die dort das Ist zu E6 außerhalb von `location` und zu E9 festschrieben, sind entfernt. Drei Fälle von slice-332 halten
eine Lesart und folgen der Festlegung: V9 (E6, einzelnes Surrogat in `location`), V7 (E12) und K2 (E13).

Je Punkt ist entschieden, ob gebaut, festgelegt oder mit Träger offen gelassen wird:

| Punkt | Ausgang | Gegenstand |
|---|---|---|
| E1 | gebaut | `AdoptOperatorBindings` wiederholt ohne Angabe insgesamt höchstens 5 Mal (`SPEC-445`); die Komposition übergibt kein Budget und erhält diesen Wert. |
| E2 | gebaut | Ein Budget unter 1 ist `INSTALLATION_CONFIGURATION_INVALID` beim Aufbau (`SPEC-445`, Fehlercode-Tabelle). |
| E3 | festgelegt | `SPEC-357` Nr. 2: Schema und Host eines Endpunkts nennen etwas, der Port liegt in 1 bis 65535. |
| E4 | festgelegt | `SPEC-357` Nr. 7 c): Wechsel allein der Begründung ist eine geänderte Erklärung; Wechsel von `targetId` oder Klasse ist Rücknahme und Abgabe. |
| E5 | festgelegt | `SPEC-357` Nr. 5: Ist der Mandant nicht `ACTIVE`, gibt die Übernahme für Zielaufrufe keine Bindung heraus; danach gilt der Stand ohne erneute Übergabe allein, wenn der Instanz eine Übergabe gelang und seither keine mit `TENANT_*` oder `PERSISTENCE_UNAVAILABLE` endete und kein Restore folgte. |
| E6 | festgelegt | `SPEC-357` Nr. 2: ein einzelnes Surrogat in einer der aufgezählten Angaben macht die Bindung ungültig. |
| E7 a) | offen, Träger | Abweichung der Komposition von `SPEC-440` Nr. 6 g): Die Referenzanwendung bindet keinen `TargetRemovalParticipant`; Träger ist [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-45 mit der Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md). |
| E7 b) | festgelegt | `SPEC-357` Nr. 2: Eine Quellbindung führt `referenceSecretRefs` nicht, auch nicht leer. |
| E8 | festgelegt | `SPEC-357` Nr. 2 a): Die Freigabe der Belegungen nimmt eine Höchstzahl ab 1; darunter Programmfehler. |
| E9 | festgelegt | `SPEC-357` Nr. 2: Ein eigenes Quellprofil unter `csv`, `successfactors` oder einer Kennung, die nichts nennt, ist ein Programmfehler der Komposition; unter jeder anderen, auch der eines ausgelieferten Connectors, entsteht die Übernahme. |
| E10 | festgelegt | `SPEC-357` Nr. 2: Was „nennt“ heißt, mit der Menge der Leerraumzeichen. |
| E11 | festgelegt | `SPEC-357` Nr. 4: `removed` je Ziel einmal, auch wenn mehrere Kennungen es nennen. |
| E12 | festgelegt | `SPEC-357` Nr. 2: Jede Kennung in `removedBindingIds` hat die Form einer `bindingId`, sonst ungültig. |
| E13 | festgelegt | `SPEC-357` Nr. 1: Die gespeicherte Form hängt allein vom Wert ab, ohne Reihenfolge der Schlüssel von `settings`. |

„Festgelegt“ heißt: ein Satz der Spezifikation, der dem Code folgt, mit Zeile in ihrer Historie, und je aufgezählter
Regel ein Fall in beiden Richtungen. Code ändert sich allein für E1 und E2.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation; keiner berührt einen Satz von
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) oder
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a).
- Fälle zu den Zusagen, die slice-332 belegt — sie liegen dort.
- `TargetRemovalParticipant` in `open-iam-provisioning` und seine Bindung in der Komposition (E7 a)) — eigener Bau
  eines anderen Moduls; Träger ist `wave-005-iam`.
- Der Weg von „keine Bindung“ zum vorübergehenden Fehler des Auftrags in `BetreibergebundenesZiel` — ihn belegt
  [slice-352](../in-progress/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md); der Satz zu E5
  sagt allein, was `blf-security` herausgibt.
- Der Löschlauf eines Mandanten (`SPEC-301` Nr. 5 b)) — nicht gebaut; der Satz zu E8 gilt der Freigabe, die er ruft.

## 2. Definition of Done

- [x] E1 und E2: Budget nach `SPEC-445` in der Übernahme, die Komposition erhält es ohne Angabe; je ein Fall und eine
      rot gesehene Mutation.
- [x] E3 bis E6, E7 b) und E8 bis E13: je Punkt ein Satz in `SPEC-357` mit Zeile in der Historie der Spezifikation;
      je aufgezählter Regel ein Fall in beiden Richtungen und eine rot gesehene Mutation oder ihr Ausgang (äquivalent,
      mit Grund). V7, V9 und K2 aus slice-332 folgen dem Satz.
- [x] E7 a): Träger mit Kennung: CO-008 R-45, Zeile `wave-005-iam` der Roadmap.
- [x] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). E2E-Targets laufen nicht: Der Diff
      ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Nr. 6 b)).
- [x] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-357`, Historie) | update | Sätze zu E3 bis E6, E7 b) und E8 bis E13 |
| `docs/plan/planning/in-progress/roadmap.md` (`wave-005-iam`) | update | Träger von E7 a) |
| `blf/core/blf-security/src/main/` (`AdoptOperatorBindings`) | update | E1 und E2 |
| `blf/core/blf-security/src/test/` (`OperatorBindingValidationTest`, `OperatorBindingCodecTest`) | update | Fälle S zu E3, E6, E7 b), E10, E12, E13 |
| `blf/testing/blf-testing/src/test/` (`OperatorBindingOperationsTest`) | update | Fälle T zu E1, E2, E4, E5, E8, E9, E11 |
| `docs/developer/bauen-und-testen.md` | update | Sensor-Beschreibung von `make test` nennt die neuen Fälle (`AGENTS.md` §4) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` (R-45, R-46, Auflösungs-Trigger, Geschichte) | update | Träger von E7 a) und der Budgets unter 1 außerhalb des Gegenstands (Review F-3, F-5; Verifikation V-1) |
| `docs/plan/planning/wave-004-kern.md` | update | Träger von R-46 in der Kernwelle (Review F-5) |
| `docs/plan/planning/wave-011-testabdeckung.md` (§4, §5) | update | Aufnahme des Slice in die Welle, Stand nach der Closure |
| `docs/plan/planning/open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md` | add | Träger der Fragen zu E9 und zur Reaktivierung (§6) |
| `docs/plan/planning/observations/BEO-ALL/` | update | Belege der Closure |

- Die Komposition (`referenzanwendung/src/main/`) ändert sich nicht: Sie übergibt kein Budget und erhält den Wert nach
  `SPEC-445`, wie bei `RulePackageCatalog` und `AuditIssuerKeyRecord`.
- Gelesen wurden `SPEC-357` Nr. 1 bis 7, `SPEC-445`, `SPEC-441` Nr. 2 e) und g), `SPEC-440` Nr. 6 g), `SPEC-301`
  Nr. 5 b) und Nr. 6 a), `SPEC-306`, `SPEC-358` Nr. 1, `SPEC-446` Nr. 3 h), `SPEC-095` f), die Zeile
  `INSTALLATION_CONFIGURATION_INVALID` der Fehlercodes, `SPEC-300` Nr. 2 e) (Gebrauch von „Leerraum“).
- Kein Fall wird entfernt oder verlegt; V7, V9 und K2 behalten Ort und Namen, ihr KDoc folgt dem Satz.
- Doubles: `Anhaengen` (`AuditWriter`) und `Ziele` (`TargetRemovalParticipant`) bestehen in
  `OperatorBindingOperationsTest`; kein neues Double.
- `@spec`-Tags nach `SPEC-545` Anm. 12 entfallen: die Stelle steht nicht auf `main`.
- Leerraum folgt dem Code (`isBlank` in Kotlin): die Zeichen U+0009 bis U+000D, U+001C bis U+001F und die der
  Unicode-Kategorien Zs, Zl und Zp. Die Unicode-Eigenschaft `White_Space` ist eine andere Menge (U+0085 gehört dazu,
  U+001C bis U+001F nicht); der Satz nennt deshalb die Menge, nicht die Eigenschaft.

Matrix der Stände aus der DoD, je Zelle Erwartung und Spec-Stelle; jede Zelle bekommt einen Fall. S ist
`blf-security`, T ist `blf-testing`.

| Zelle | Ort | Stand | Erwartung | Stelle |
|---|---|---|---|---|
| E1 | T | Übernahme ohne Angabe des Budgets: `CONFLICT` beim Anhängen viermal; fünfmal | angenommen nach 5 Versuchen; `PERSISTENCE_UNAVAILABLE` nach genau 5, nichts geschrieben | `SPEC-445`, `SPEC-441` Nr. 2 e) |
| E2 | T | Budget 0, −1; Budget 1 | `INSTALLATION_CONFIGURATION_INVALID` beim Aufbau; Aufbau gelingt | `SPEC-445`, Fehlercode `INSTALLATION_CONFIGURATION_INVALID` |
| E3 | S | Endpunkt einer Ziel- und einer Quellbindung: Schema bzw. Host leer oder aus Leerraum; Port 0, 65536, −1; Port 1 und 65535 | ungültig; gültig | `SPEC-357` Nr. 2 (neu) |
| E4 | T | Erklärung an derselben `bindingId`: andere `targetId`; `kubernetes`/`User` nach `vault`/`entity` | je `WITHDRAWN` der alten und `DECLARED` der neuen, Rechtezähler +1 (allein neue Begründung: `CHANGED`, ohne Zähler, `OperatorBindingAdoptionTest`) | `SPEC-357` Nr. 7 c) (neu) |
| E5 | T | Stand übernommen; Mandant `SUSPENDED`, `ACTIVE`, `DELETION_PENDING`, `DELETED` ohne Übergabe dazwischen | keine Bindung; nach `ACTIVE` die Bindung ohne neue Übergabe | `SPEC-357` Nr. 5 (neu), `SPEC-301` Nr. 6 a) |
| E5' | T | Stand übernommen; `SUSPENDED`, Übergabe; `ACTIVE`; dann eine zweite, neu aufgebaute Instanz | Übergabe `TENANT_SUSPENDED`; keine Bindung, in keiner der beiden Instanzen, bis ihr eine Übergabe gelingt | `SPEC-357` Nr. 5 (neu), Nr. 3 |
| E6 | S | einzelnes Surrogat in `adapterType`, `targetId`, `scheme`, `host`, `scope` und `name` beider Rollen, `workloadIdentity`, einem Eintrag von `technicalAccounts`, Schlüssel und Wert von `settings` (`location`: V9); dieselben mit einem Paar | ungültig; gültig | `SPEC-357` Nr. 2 (neu) |
| E7 b) | S | Quellbindung mit `referenceSecretRefs` leer; ohne | ungültig; gültig | `SPEC-357` Nr. 2 (neu) |
| E8 | T | Freigabe mit Grenze 0, −1; Grenze 1 bei zwei Belegungen | Ausnahme ohne Fehlercode, keine Belegung frei; eine frei | `SPEC-357` Nr. 2 a) (neu) |
| E9 | T | Quellprofil unter `csv`, `successfactors`, leer, aus Leerraum; unter `eigen`, `CSV`, U+0085, `keycloak`, `vault` | Ausnahme ohne Fehlercode beim Aufbau; Aufbau gelingt | `SPEC-357` Nr. 2 (neu), `SPEC-358` Nr. 1 |
| E10 | S | `adapterType` (Ziel und Quelle), `targetId`, `scope` und `name` beider Rollen, `scheme`, `host` je leer und je aus einem Zeichen der Menge an ihren Rändern; je aus U+0008, U+000E, U+001B, U+0085, U+200B | ungültig; gültig (Quelle: kein Profil unter dieser Kennung, ungültig) | `SPEC-357` Nr. 2 (neu) |
| E11 | T | zwei Kennungen ohne Stand nennen dasselbe Ziel; zwei nennen je ein anderes | `removed` einmal, das Ereignis nennt beide Kennungen; `removed` je Ziel einmal | `SPEC-357` Nr. 4 (neu), Nr. 3 |
| E12 | S | Kennung in `removedBindingIds` aus 64 und aus 65 Zeichen, mit `.`, leer (V7) | gültig; ungültig | `SPEC-357` Nr. 2 (neu) |
| E13 | S | `settings` in anderer Einfügereihenfolge (K2) | gleiche gespeicherte Form | `SPEC-357` Nr. 1 (neu) |

Mutationen, je eine im Wegwerfbaum auf dem committeten Stand, Filter `*OperatorBinding*` in `:blf-security:test` und
`:blf-testing:test`: Budget 3 und 6 statt 5 (E1); `< 1` als `< 0`, `IllegalArgumentException` statt Code (E2); Prüfung
von Schema bzw. Host entfernt, Portbereich ab 0 bzw. bis 65536 (E3); `targetId` aus dem Schlüssel der Erklärung,
Begründung in den Schlüssel (E4); Prüfung des Zustands in `activeTarget` entfernt (E5); `canEncode` durch wahr ersetzt
(E6); leere `referenceSecretRefs` an einer Quelle zugelassen (E7 b)); `limit > 0` als `limit >= 0` (E8); vorbehaltene
bzw. nichts nennende Kennung angenommen (E9); `isNotBlank` als `isNotEmpty` je Angabe (E10); `distinct()` entfernt
(E11); Form der Kennungen in `removedBindingIds` nicht geprüft, Länge 65 (E12); `settings` in Einfügereihenfolge (E13).

### Mutationen

Je Mutation ein Lauf von `:blf-security:test` und `:blf-testing:test` mit dem Filter `*OperatorBinding*` in einem
Wegwerfbaum neben dem Repo auf dem committeten Stand `45849b27f`; der Baum ist entfernt. Ohne Mutation sind alle 40
Fälle der vier Klassen grün. A ist `AdoptOperatorBindings`, V `OperatorBindingValidation`, C `OperatorBindingChanges`,
R `OperatorBindingRecords`, K `OperatorBindingCodec`.

| Probe | Zelle | Stelle | Mutation | Ergebnis |
|---|---|---|---|---|
| M1, M2 | E1 | A Budget | 3 bzw. 6 statt 5 | rot: E1 |
| M3, M4 | E2 | A `init` | `< 0` statt `< 1`; `IllegalArgumentException` statt Code | rot: E2 |
| M5, M6 | E3 | V Endpunkt | Prüfung von Schema bzw. Host entfernt | rot: E3, E10 |
| M7, M8 | E3 | V Endpunkt | Port ab 0; bis 65536 | rot: E3 |
| M9, M10 | E10 | V Endpunkt | `isNotEmpty` statt `isNotBlank` für Schema bzw. Host | rot: E10, E3 |
| M11, M12 | E10 | V `validTarget` | `isNullOrEmpty` für `targetId`; `isEmpty` für `adapterType` | rot: E10 |
| M13, M14 | E10 | V `SecretRef` | `isNotEmpty` für `scope` bzw. `name` | rot: E10 |
| M15 | E6 | V `valid` | `canEncode` durch wahr ersetzt | rot: E6, V9 |
| M16 | E7 b) | V `validSource` | leere `referenceSecretRefs` zugelassen | rot: E7 b) |
| M17 | E8 | R `releaseClaims` | `limit >= 0` | rot: E8 |
| M18, M19, M20 | E9 | V `init` | ohne Leerraum-Prüfung; ohne vorbehaltene Kennungen; `isEmpty` statt `isBlank` | rot: E9 |
| M21 | E11 | A `notifyRemoval` | `distinct()` entfernt | rot: E11 |
| M22, M24 | E4 | C Schlüssel der Erklärung | ohne `targetId`; ohne Klasse und `adapterType` | rot: E4 |
| M23 | E4 | C Schlüssel der Erklärung | Begründung im Schlüssel | rot: `OperatorBindingAdoptionTest` (`CHANGED`) |
| M25 | E4 | C Schlüssel der Erklärung | ohne `adapterType`, Klasse bleibt | grün, äquivalent: nach `SPEC-357` Nr. 7 a) bestimmt der `adapterType` die Klasse, ein Wechsel des einen wechselt das andere |
| M26 | E5 | A `activeTarget` | Prüfung des Zustands entfernt | rot: E5 |
| M27, M28 | E12 | V `check` | Form der Kennungen in `removedBindingIds` nicht geprüft; Länge bis 65 | rot: E12 (M28 auch `OBP-SC-03`) |
| M30 | E5' | A `applyLocked` | `ready.remove` bei `TenantUnavailable` entfernt | rot: E5' (Wegwerfbaum auf `9d20f8cc5`) |
| M31 | E9 | V `init` | Kennungen der ausgelieferten Connectoren zusätzlich vorbehalten (`keycloak`) | rot: E9 und ein Zugangsfall unter `keycloak` (Wegwerfbaum auf `9d20f8cc5`) |
| M29 | E13 | K `write` | `settings` in Einfügereihenfolge als Liste | rot: E13, K1 und `OBP-SC-*` |

**Benannt statt gebaut:**

- E7 a): Ohne `TargetRemovalParticipant` endet eine Übergabe, die ein Ziel entfernen würde, mit
  `PERSISTENCE_UNAVAILABLE`, und die Instanz gibt im Mandanten keinen Zugang, bis eine Übergabe gelingt. `SPEC-440`
  Nr. 6 g) verlangt den Teilnehmer mit `open-iam-provisioning`; die Referenzanwendung bindet keinen, weil keine
  Umsetzung besteht. Kein Fall hält das Ist; Träger ist `wave-005-iam`.

## 4. Trigger

**Start** (`open` → `next`): Die Closure von slice-332 liegt vor, und kein Slice, der `AdoptOperatorBindings` ändert,
liegt in `in-progress/`.

## 5. Closure-Trigger

DoD vollständig, Review-Report und Verifikation liegen vor, `make gates` ist grün. E2E-Targets laufen an dieser
Closure nicht: Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).

## 6. Risiken und offene Punkte

- Ein Budget unter 1 weisen `ObjectTransactions`, `RecalculationRunner`, `RulePackageCatalog`, `SchemaQuery` und
  `ProcessKernel` mit `require` ab, nicht mit `INSTALLATION_CONFIGURATION_INVALID` (`SPEC-445`; Review F-5) —
  **Ausgang:** weiter offen, Träger [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-46
  und der Plan von [wave-004-kern](../wave-004-kern.md).
- Ob ein Quellprofil auch unter der Kennung eines ausgelieferten Connectors (`SPEC-453` Nr. 2) abgewiesen werden soll,
  ist nicht entschieden; der Satz zu E9 folgt dem Code und nimmt es an (Review F-2) — **Ausgang:** bei Closure, Frage an
  den Architect; wird die Abweisung gewollt, bekommt sie einen Slice in `open/`. **Ausgang an der Closure:** weiter
  offen, Träger [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) Q1. Der Satz zu E9
  folgt dem Code; der Satz davor behält die Kennungen ausgelieferter Adapter vor. Das ist kein Widerspruch, der eine
  Satz sagt, was der Betreiber darf, der andere, was die Prüfung tut (Verifikation V-4).
- Eine Festlegung zu E5 berührt die Sperre des Mandanten für Zielaufrufe außerhalb der Bindung — **Ausgang:**
  entfallen. Der Satz in `SPEC-357` Nr. 5 sagt allein, was `blf-security` herausgibt; der Weg darüber hinaus steht
  unter „Ausdrücklich NICHT“ bei
  [slice-352](../in-progress/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) (Verifikation
  V-4).
- Ob die Rückkehr eines Mandanten zu `ACTIVE` eine Übergabe auslöst: Endete in der Sperre eine Übergabe mit `TENANT_*`
  oder `PERSISTENCE_UNAVAILABLE`, oder startete die Instanz neu, gibt `blf-security` bis zur nächsten gelungenen
  Übergabe keine Zielbindung heraus; `SPEC-357` Nr. 1 nennt die Reaktivierung nicht als Anlass (Review F-1) —
  **Ausgang:** weiter offen, Träger [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
  Q2. Der Satz in Nr. 5 sagt das Ist mit seinen Bedingungen, und ein Fall mit M30 belegt es.

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** E1 und E2 sind gebaut: `AdoptOperatorBindings` wiederholt ohne Angabe höchstens 5 Mal und
  weist ein Budget unter 1 beim Aufbau mit `INSTALLATION_CONFIGURATION_INVALID` ab (`SPEC-445`); die Komposition
  übergibt kein Budget. E3 bis E6, E7 b) und E8 bis E13 sind je durch einen Satz in `SPEC-357` festgelegt, der dem Code
  folgt, mit einer Zeile in der Historie ohne ADR und Slice; je Regel ein Fall in beiden Richtungen und eine rote
  Mutation (M1 bis M31 in §3, M25 äquivalent mit Grund). V7, V9 und K2 aus slice-332 behalten Ort und Namen, ihr KDoc
  nennt den Satz. `blf-security` steht bei 97,6 % der Zeilen; die Untergrenze 95 bleibt nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
- **Was ging anders als geplant:** Zwei der neuen Sätze sagten mehr zu, als ihr Träger hält (F-1 zu E5, F-2 zu E9,
  beide MEDIUM und merge-blockierend), obwohl §1 „ein Satz, der dem Code folgt“ verlangte. Die Nacharbeit fasste beide
  auf ihren Träger und belegte die neuen Bedingungen mit Fall und Mutation (M30, M31). Zwei gebaute Abweichungen
  außerhalb des Gegenstands (E7 a), Budgets unter 1 in fünf Klassen) standen zunächst nur als Prosa in der Roadmap und
  bekamen mit CO-008 R-45 und R-46 einen Carveout-Träger (F-3, F-5). Der Plan nannte keine Welle; an der Closure in
  wave-011 aufgenommen.
- **Review:** [Review](../../../reviews/2026-12-13-slice-408-review.md) samt Nachschau, nachgearbeitet in `331f4e3b9`,
  `9d20f8cc5` und `ae4262803`.
  - F-1 (MEDIUM, Satz zu E5 ohne die Bedingungen von `ready`): behoben, `SPEC-357` Nr. 5 nennt gelungene Übergabe,
    scheiternde Übergabe und Restore; neuer Fall zu E5', M30 rot.
  - F-2 (MEDIUM, Satz zu E9 weiter als die Prüfung): behoben, der Satz nennt `csv`, `successfactors` und eine
    Kennung, die nichts nennt; Fall in beiden Richtungen, M31 rot. Die Spannung zum Vorbehalt der Kennungen trägt
    [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) Q1.
  - F-3 (LOW, E7 a) ohne Carveout-Träger): behoben, CO-008 R-45.
  - F-4 (INFO, Unicode-Version der Leerraum-Menge): ohne Änderung; der Satz nennt die Menge, nicht die Bibliothek.
  - F-5 (INFO, Budget unter 1 mit `require` in fünf Klassen): Träger CO-008 R-46 und der Plan von
    [wave-004-kern](../wave-004-kern.md).
  - F-6 (INFO, M25 äquivalent, solange die Zuordnung nach Nr. 7 a) injektiv ist): als Bedingung in §3 geführt.
  - N-1 (INFO, `7ff7dea68` löst auf `main` erst nach dem Merge auf): `main` ist ohne Rebase in den Zweig gemergt
    (`42dfcc967`); mit dem Merge nach `main` löst der Vermerk in CO-008 auf.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-408-verifikation.md), DoD bis zur Closure erfüllt,
  kein blockierender Befund.
  - V-1 (LOW): behoben in `36f9059f9`, CO-008 nennt R-45 und R-46 in der Aufzählung des Auflösungs-Triggers.
  - V-2 (INFO): DoD und §5 nennen keine E2E-Läufe; nach dem Merge von `main` geprüft, der Diff gegen `main` ändert
    weiter keine Datei unter `referenzanwendung/`, keinen Rahmen nach `SPEC-513` Anm. 6 Satz 3 und kein Skript nach
    `SPEC-542` Anm. 10 Nr. 7 (Nr. 6 b)).
  - V-3 (INFO): Datei-Tabelle vollständig, Welle `wave-011-testabdeckung`, Konflikt der Historie mit beiden Zeilen
    gelöst (`42dfcc967`).
  - V-4 (INFO): Ausgänge in §6.
- **Benannt statt gebaut, mit Träger:** E7 a) in CO-008 R-45 mit der Zeile `wave-005-iam` der Roadmap; die Budgets
  unter 1 außerhalb von `blf-security` in CO-008 R-46 und dem Plan von `wave-004-kern`; die Fragen zu E9 und zur
  Übergabe bei Reaktivierung in [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md).
- **Belege mit Commit:** `git merge main` ohne Rebase (`42dfcc967`, `main` `5d097ef9e`), Konflikt in der Historie der
  Spezifikation mit beiden Zeilen gelöst. Nacheinander, je mit `systemd-run` und `timeout`, höchstens zwei schwere
  Läufe auf dem Rechner: `make docs-check-host` (4G) Exit 0; `make gates` (12G) auf `36f9059f9` Exit 0
  (contract-test 556 Fälle `PASS`, `blf-security` 97,6 % bei Untergrenze 95, umzugsbilanz bilanzpflichtig 0,
  Stichprobe `test-blf-catalog-jdk21` und `test-blf-engine-jdk21` `PASS`; die Test-Einheiten, deren Eingänge der Merge
  änderte, liefen neu, Stempel in `caa9cb180`). `make stempel-check` nannte danach die drei Integrationseinheiten
  mit ungültigem Stempel; `make integration-test` (8G) auf `caa9cb180` Exit 0, 5 Einheiten `PASS`, Stempel in
  `33bc17497` ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Auf `33bc17497`:
  `make contract-test` (8G) Exit 0, 556 Fälle `PASS`, übernommen; `make stempel-check` (8G) Exit 0, „Selbstprobe und
  Stempel gueltig“, keine Einheit ohne gültigen Stempel. Keine E2E-Targets, kein Auslöser nach `SPEC-542` Anm. 10
  Nr. 7.
- **Risiken aus §6:** R-46 **weiter offen** (CO-008, wave-004-kern); E9 **weiter offen** (slice-412 Q1); E5
  **entfallen** (Beleg in §6); Übergabe bei Reaktivierung **weiter offen** (slice-412 Q2).
- **Lerneintrag (geschärfte Regel, benannt, nicht verkörpert):** Ein Satz, der eine Festlegung „dem Code folgend“
  fasst, wird vor dem Commit mit jedem Quantor („ohne“, „sobald“, „jede“, „vorbehalten“) gegen jede Stelle gelesen, die
  den Zustand setzt oder nimmt (hier `ready.add`, `ready.remove`, `ready.clear`), nicht allein gegen die Stelle, die
  ihn liest. Die Klasse steht jetzt bei zwei Vorgängen (slice-409, slice-408), unter der Schwelle; die Verkörperung
  entscheidet der Lese-Schritt einer Wellen-Closure ab dem dritten Beleg.
- **Beobachtungs-Register:**
  - `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger`
    ([Eintrag](../observations/BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger/observation.md)), Beleg
    `evidence/slice-408.md` (F-1, F-2); zwei Belege, unter der Schwelle.
  - `BEO-ALL/abschliessende-liste-unvollstaendig`
    ([Eintrag](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/observation.md)), Beleg
    `evidence/slice-408.md` (V-1); verkörpert.
  - `BEO-ALL/plan-tabelle-neben-dem-code`
    ([Eintrag](../observations/BEO-ALL/plan-tabelle-neben-dem-code/observation.md)), Beleg `evidence/slice-408.md`
    (V-3); verkörpert.
  - `BEO-ALL/uebergebener-befund-ohne-traeger`
    ([Eintrag](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/observation.md)), Beleg
    `evidence/slice-408.md` (F-3, F-5); verkörpert.
- **Drei Paarungen:** prüft die Closure von wave-011.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
