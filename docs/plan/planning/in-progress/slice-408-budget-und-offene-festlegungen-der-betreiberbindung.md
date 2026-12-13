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
| E7 a) | offen, Träger | Abweichung der Komposition von `SPEC-440` Nr. 6 g): Die Referenzanwendung bindet keinen `TargetRemovalParticipant`; Träger ist [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-45 mit der Zeile `wave-005-iam` der [Roadmap](roadmap.md). |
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
  [slice-352](../open/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md); der Satz zu E5
  sagt allein, was `blf-security` herausgibt.
- Der Löschlauf eines Mandanten (`SPEC-301` Nr. 5 b)) — nicht gebaut; der Satz zu E8 gilt der Freigabe, die er ruft.

## 2. Definition of Done

- [ ] E1 und E2: Budget nach `SPEC-445` in der Übernahme, die Komposition erhält es ohne Angabe; je ein Fall und eine
      rot gesehene Mutation.
- [ ] E3 bis E6, E7 b) und E8 bis E13: je Punkt ein Satz in `SPEC-357` mit Zeile in der Historie der Spezifikation;
      je aufgezählter Regel ein Fall in beiden Richtungen und eine rot gesehene Mutation oder ihr Ausgang (äquivalent,
      mit Grund). V7, V9 und K2 aus slice-332 folgen dem Satz.
- [ ] E7 a): Träger mit Kennung: CO-008 R-45, Zeile `wave-005-iam` der Roadmap.
- [ ] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). E2E-Targets laufen nicht: Der Diff
      ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Nr. 6 b)).
- [ ] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
  [slice-352](../open/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) (Verifikation
  V-4).
- Ob die Rückkehr eines Mandanten zu `ACTIVE` eine Übergabe auslöst: Endete in der Sperre eine Übergabe mit `TENANT_*`
  oder `PERSISTENCE_UNAVAILABLE`, oder startete die Instanz neu, gibt `blf-security` bis zur nächsten gelungenen
  Übergabe keine Zielbindung heraus; `SPEC-357` Nr. 1 nennt die Reaktivierung nicht als Anlass (Review F-1) —
  **Ausgang:** weiter offen, Träger [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
  Q2. Der Satz in Nr. 5 sagt das Ist mit seinen Bedingungen, und ein Fall mit M30 belegt es.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
