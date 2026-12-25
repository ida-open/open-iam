# Slice slice-602: Ziel nur mit handelndem Principal entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1

**Berührte Spec-Stellen:** `SPEC-357` Nr. 2 bis Nr. 4 · `SPEC-368` (`OPERATOR_BINDING_ACTOR_MISSING`) · `SPEC-402` Nr. 5
· `SPEC-440` Nr. 6 d) und g) · `SPEC-101` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-602.

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer ein Ziel entfernt, nennt mit `changedBy`, wer handelt. Fehlt die Angabe, weist das Framework die Übergabe
ab und übernimmt nichts daraus.

**Herkunft:** [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) §Konsequenzen,
Folgepflicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Die Prüfung liegt allein in `blf-security` und wirkt ohne den IAM-Teil. Die Schutzlage baut
[slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md), die Anbindung in der
Komposition
[slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Schreiben der Schutzlage —
  [slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md).
- Kein produktives Entfernen in der Referenzkomposition und kein Lauf von `CAU-E2E-21` oder `BES-E2E-009` —
  [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md).
- Keine Prüfung, ob die angegebene Person stimmt oder eine Identität hat —
  [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 verlangt sie nicht.
- Keine Auflösung von Identität und Person des `changedBy` (`SPEC-357` Nr. 4, `SPEC-348` Nr. 4) —
  [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md): Erst dort gibt es einen
  Teilnehmer, der
  die `causes` schreibt, und eine Komposition, die `PrincipalIdentity` bindet.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Prüfung:** Entfernt eine Übergabe ein Ziel und fehlt `changedBy`, nennt `issuer` oder `principalId` nichts
      (`SPEC-357` Nr. 2) oder ist der Aussteller `system`, endet sie mit `OPERATOR_BINDING_ACTOR_MISSING`. Nichts
      wird übernommen, auch nicht der Rest der Liste, und es entsteht genau ein `OPERATOR_BINDING_CHANGE` mit
      `REJECTED`. Dieselbe Übergabe mit Principal gelingt danach. Bei jeder Übergabe ist `actor` im Ereignis
      `changedBy`, wenn es einen handelnden Principal nennt, sonst der Systemakteur; nennt eine mitgegebene Angabe
      keinen, meldet das Log sie genau einmal mit `WARN`, ohne den Wert.
- [x] **Grenzen der Pflicht:** Ersatz einer Bindung, Hinzufügen und eine Kennung ohne Wirkung gelingen ohne `changedBy`.
      Ist die Übergabe auch sonst ungültig, endet sie mit `OPERATOR_BINDING_INVALID`, auch bei der Belegung durch einen
      anderen Mandanten; ein nicht aktiver Mandant geht beidem vor.
- [x] **Anleitung:** `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-restore.md` nennen die Pflichtangabe, auch
      beim Wiederholen nach einem Restore, die Folge für die übrige Liste und die Empfehlung, einen Principal mit
      zugeordneter Identität anzugeben.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). — steht aus, siehe §7.
- [ ] `make gates` grün. — Exit 0 auf `e023271a0`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` (`AdoptOperatorBindings.kt`) | update | Prüfung in der Transaktion der Übernahme, nach `removals` und `store.claims`, vor `store.change` und `notifyRemoval`; die Transaktion rollt zurück, samt neuer Belegungen. Eigene Ausnahme neben `InvalidOperatorBinding`; `reject` und `event` erhalten den Code und tragen ihn als Fehler und als `reasonCode` |
| `blf/domain/blf-model/src/main/` (`ActingPrincipal.kt`), `blf/testing/blf-model-tests/src/test/` (`ActingPrincipalTest.kt`) | neu | Gemeinsame Prüfung, ob eine Angabe einen handelnden Principal nennt; `slice-446` verwendet sie in `blf-catalog` |
| `blf/domain/blf-model/src/main/` (`AuditJson.kt`) | update | Die Zeichenprüfung aus `SPEC-440` Nr. 6 d) ist im Modul aufrufbar; Audit und Prüfung des Principals nutzen dieselbe |
| `blf/core/blf-security/src/test/` (`ChainedAuditWriterTest.kt`) | update | Nichtzeichen in einem Audit-Ereignis (`SPEC-440` Nr. 6 d)) |
| `blf/ports/blf-api/src/main/` (`Errors.kt`, Port der Betreiberbindung) | update | Fehlercode, KDoc des Ports; die Signatur bleibt |
| `blf/ports/blf-api/src/test/` (`ErrorCodeTest.kt`) | update | Name des neuen Codes (`SPEC-368`) |
| `tools/repo/ports/signaturstand.txt` | update | Neuer Code, geschrieben mit `make port-signaturen-schreiben` |
| `blf/testing/blf-testing/` (`OperatorBindingScenarios.kt`, `OperatorBindingOperationsTest.kt`) | update | Vertragsszenarien; bestehende Fälle ohne `changedBy` beim Entfernen nachziehen |
| `blf/testing/blf-testing/src/test/` (`OperatorBindingActorTest.kt`) | neu | Einheitsfälle P1 bis P9; `OperatorBindingOperationsTest.kt` hat schon über 800 Zeilen |
| `blf/testing/blf-testing/` (`MemoryOperatorBindings.kt`, `DrivingDefect.kt`, `DrivingViolationTest.kt`) | update | Regel im Double nach seiner Prüfung der Gültigkeit; je Mutation der Vertragszellen eine Verletzung mit ihrem Szenario |
| `blf/ports/blf-api/src/test/` (`BuildNachweisTest.kt`) | umziehen | Nach `io.github.pt9912.openiam.blf.api` (`SPEC-279` Nr. 2 f)); eigener Commit für `git mv`, Zeilen „Fall → Ziel“ in §3 für `make umzugsbilanz` |
| `referenzanwendung/src/durchstich/` (`OperatorBindingPostgresTest.kt`) | update | Entfernen mit Principal; löst die E2E-Targets aus |
| `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-restore.md` | update | Entfernen eines Ziels, Wiederholen nach dem Restore, Fehlertabelle; `ziele-und-quellen.md` nennt, wann statt der Person „System“ im Audit steht und dass das Log es meldet |
| `docs/developer/bauen-und-testen.md` | update | Beschreibung der Szenarien `OBP-SC` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix.** „Unit“ läuft in `make test` (`OperatorBindingActorTest.kt`), „Vertrag“ in denselben Szenarien am
Double (`DrivingMemoryContracts.kt`) und am Kern (`OperatorBindingAdoptionTest.kt`). An PostgreSQL laufen die Szenarien
seit `slice-402` nicht; dort hält `OperatorBindingPostgresTest.kt` Belegung und Ziele aus P6 und das Gelingen aus P8.
Wo nichts anderes steht, entfernt die Übergabe ein Ziel, und `changedBy` fehlt. Die Vertragszellen erweitern
`OBP-SC-07` und `OBP-SC-08`; eine neue Kennung entsteht nicht.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `changedBy` fehlt; `issuer` leer, Leerraum; `principalId` leer, Leerraum; `issuer` `system` mit anderer `principalId` als `operator-binding`; `issuer` oder `principalId` mit Surrogat bzw. Nichtzeichen, `issuer` mit U+0000; Gegenprobe `principalId` mit U+0000 | je `OPERATOR_BINDING_ACTOR_MISSING`; das Ereignis `REJECTED` trägt den Systemakteur, und bei einem mitgegebenen `changedBy` entsteht genau ein `WARN` ohne den Wert; die Gegenprobe gelingt | Unit | Prüfung entfällt; je Teilbedingung entfernt; `isEmpty` statt `isBlank`; Vergleich mit dem ganzen Systemkontext; je Zeichenklasse nicht geprüft; U+0000 in `principalId` gilt als „nennt nichts“; `actor` ist die Angabe; `WARN` fehlt oder nennt den Wert |
| P2 | Kennung mit Stand; Kennung ohne Stand, die `targetsNaming` einem Ziel zuordnet; zwei Kennungen ohne Stand, erst die zweite trifft; Ersatz des einen und Entfernen des anderen Ziels | je `OPERATOR_BINDING_ACTOR_MISSING` | Unit | Prüfung allein der Kennungen mit Stand; allein der ersten Kennung; ein Ersatz befreit die ganze Übergabe |
| P3 | Hinzufügen; Ändern; Ersatz einer Bindung mit Stand; Ersatz bei einer Kennung ohne Stand; Entfernen einer Quellbindung; wirkungslose Kennung | gelingt ohne `changedBy` | Unit | Prüfung bei jeder Übergabe; bei jeder nicht leeren `removedBindingIds`; Ersatz gilt als Entfernen |
| P4 | außerdem ungültig: Form der `bindingId`; weggelassene Bindung; `SecretRef` eines anderen Mandanten | je `OPERATOR_BINDING_INVALID` und ein `REJECTED` mit diesem `reasonCode` | Unit | Principal vor der Form, vor der Vollständigkeit bzw. vor der Belegung geprüft |
| P5 | Mandant fehlt, `SUSPENDED`; je ohne `changedBy` und mit leerem `issuer` | `TENANT_UNKNOWN`, `TENANT_SUSPENDED`; kein Ereignis; mit leerem `issuer` genau ein `WARN` | Unit | Principal vor dem Mandanten geprüft; `WARN` erst nach der Prüfung des Mandanten |
| P6 | Liste entfernt zwei Ziele, ändert eine Bindung und fügt eine mit neuer `SecretRef` hinzu | Stand, Version, Rechtezähler und Zielentfernungen unverändert; genau ein `REJECTED` mit `reasonCode` `OPERATOR_BINDING_ACTOR_MISSING`; der Zugang zum bisherigen Ziel besteht weiter; ein anderer Mandant kann die `SecretRef` binden | Unit; Stand, Ereignis und Belegung auch Vertrag | übrige Liste übernommen; Ereignis fehlt, doppelt oder mit `OPERATOR_BINDING_INVALID`; Zugang gesperrt; Belegung bleibt |
| P7 | das Ereignis der Abweisung lässt sich nicht erfassen, je ohne `changedBy` und mit leerem `issuer` | `PERSISTENCE_UNAVAILABLE`, Zugang gesperrt, bis eine Übergabe gelingt; mit leerem `issuer` genau ein `WARN` | Unit | Fehler beim Erfassen verschluckt; `WARN` allein bei erfasster Abweisung |
| P8 | die Übergabe aus P6 danach mit Principal U | gelingt; `removed` je Ziel einmal, mit `OPERATION` und U; `actor` des `EXECUTED` ist U | Unit; Gelingen auch Vertrag | `changedBy` nicht übernommen; nur ein Ziel erhält U |
| P9 | `changedBy` ist je: fehlt; `issuer` leer, Leerraum, mit Surrogat, mit U+FFFF, mit U+FDD0, mit U+0000; `principalId` leer, Leerraum, mit Surrogat, mit U+FFFF, mit U+FDD0; `{ system, provisioning-worker }`; Principal U; Principal mit U+0000 in `principalId`; jeweils (a) Übergabe mit Änderung, ohne ein Ziel zu entfernen, (b) Übergabe ohne Änderung, (c) ungültige Übergabe; dazu (d) wie (a), der erste Versuch endet mit einem Konflikt | (a) übernommen, genau ein Ereignis mit `EXECUTED`; (b) kein Ereignis; (c) `OPERATOR_BINDING_INVALID`, genau eines mit `REJECTED`; (d) wie (a), genau ein `WARN`. `actor` ist bei den beiden letzten Klassen der übergebene Principal, sonst `{ system, operator-binding }`. Nennt ein mitgegebenes `changedBy` keinen Principal: in (a) bis (d) genau ein `WARN` mit `operation`, `tenant_id` und `changedBy` als Ursache; der Wert steht weder im Ereignis noch im Log. Fehlt `changedBy` oder nennt es einen: kein solches `WARN` | Unit; `{ system, provisioning-worker }` in (a) und (c) sowie U in (c) auch Vertrag, ohne Log | `actor` ist `changedBy`, sobald es übergeben ist; Regel allein bei `EXECUTED`; Regel allein bei `REJECTED`; `actor` bei `REJECTED` stets der Systemakteur; allein `issuer` geprüft; je Zeichenklasse nicht geprüft; U+0000 in `principalId` gilt als „nennt nichts“; `WARN` fehlt, entsteht auch ohne `changedBy`, nennt den Wert oder entsteht je Versuch |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-357` Nr. 2: Entfernen ohne Principal, „mit denselben Folgen“ | P1, P2, P6, P7 |
| Nr. 2: `issuer` oder `principalId` nennt auch nichts mit einem Zeichen, das `SPEC-440` Nr. 6 d) ausschließt, `issuer` außerdem mit U+0000 | P1, P9 |
| Nr. 2 und Nr. 3: `actor` in `OPERATOR_BINDING_CHANGE`; eine Angabe, die keinen nennt, steht nicht im Ereignis und macht die Übergabe ohne Entfernen eines Ziels nicht ungültig | P9 |
| Nr. 2: genau ein Logeintrag `WARN` je Übergabe, auch abgewiesen und ohne Änderung, ohne den Wert | P1, P5, P7, P9 |
| Nr. 2: „sonst gültig“ | P4, P5 |
| Nr. 2: „gleich ob das Entfernen den Schutz eines Merkmals beendet“ | Ausnahme: `CAU-E2E-21` d) in `slice-603`; `blf-security` kennt keinen Schutz |
| Nr. 2: Ersatz, wirkungslose Kennung und jede andere Änderung | P3 |
| Nr. 2: Treffer von `TargetBindingParticipant.foreign`; Nr. 2 b): `DOMAIN_TARGET` | Ausnahme: beides ist nicht gebaut; der bauende Slice setzt die Prüfung des Principals dahinter |
| Nr. 4: `causes` ist `OPERATION` mit `changedBy` | P8 |
| Nr. 4: Identität und Person | Ausnahme: `slice-603` |
| Nr. 4 i): Wiederholen nach einem Restore mit `changedBy` | P2 (Kennung ohne Stand); ganzer Weg `BES-E2E-009` in `slice-603` |
| Nr. 4 h): Rechtezähler | P6; beim Gelingen Probe: `Entfernen einer Zielbindung nimmt den Rechtezaehler …` |
| `SPEC-368`: Code; dieselbe Übergabe mit `changedBy` ist zulässig | P1, P8; Name des Codes in `ErrorCodeTest` |
| Anwenderdokumentation: Pflichtangabe, Restore, übrige Liste, Empfehlung | Review |
| `SPEC-402` Nr. 5: leere `actors` nur, wo kein Urheber zu prüfen ist | P1, P8: Ein Entfernen ohne Principal erreicht den Teilnehmer nicht |
| `SPEC-440` Nr. 6 d): „Zeichenketten aus gültigem Unicode ohne einzelnes Surrogat und ohne Nichtzeichen …“ | `ChainedAuditWriterTest` (Unit), ergänzt um U+FDD0, U+FDEF, U+FFFE und U+10FFFF, Gegenprobe U+FDCF und U+FDF0; rot unter „Nichtzeichen nicht geprüft“ |
| `SPEC-440` Nr. 6 g): `TargetRemovalParticipant` ist Pflicht allein mit `open-iam-provisioning` | Ausnahme: unverändert; Bindung in `slice-603` |
| [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Fitness Function, „Einheitsfälle der Übergabe“ | P1, P3, P6 (Unit) |
| [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Fitness Function, `CAU-E2E-21` und „Einheitsfall je Beitrag“ | Ausnahme: `slice-603` (a) bis d), Weg des Entfernens) und `slice-563` (e), übrige Wege) |

**Hinweis für den Bau, Handelnder.** `reject` im Double übergibt `changedBy` an `record`; eine Verletzung „`actor` bei
`REJECTED` stets der Systemakteur“ steht in `DrivingDefect.kt`. Die Prüfung der Angabe liegt in `blf-model`. Den Eintrag
schreibt `FrameworkLog` aus `blf-model` ohne `ObservabilityPort` (`SPEC-455` Nr. 5), einmal je Aufruf von `apply`, vor
der Prüfung des Mandanten und außerhalb der Wiederholung. `operation` ist `applyOperatorBindings`.

**Hinweis für den Bau, bestehende Fälle.** Den Principal erhalten allein Aufrufe, die ein Ziel entfernen:

- `OperatorBindingOperationsTest.kt`: `ein spaeter genanntes Ziel …`, `Entfernen einer Zielbindung …` (nur der letzte
  Aufruf) und `ein Ziel zweier Kennungen …`
- `OperatorBindingPostgresTest.kt`: `Claims werden erst nach dem letzten Verweis frei …`
- `OperatorBindingScenarios.kt`: Aufrufe in `OBP-SC-05` bis `OBP-SC-08` und `OBP-SC-10`

`apply` in `OperatorBindingScenarios.kt` bekommt keinen Principal als Voreinstellung: Sonst verschwänden die Gegenproben
aus P3 und der Fall „ohne `changedBy` ist der Urheber `operator-binding`“ (`OBP-SC-01`). `OBP-SC-11` bleibt ohne
Principal; der Fall belegt, dass eine fremde `tenantId` vorgeht.

**Rot gesehen.** Am 2026-12-24 in einer Wegwerfkopie von `1bd3710a1`, je Mutation einzeln mit
`OperatorBindingActorTest`, `OperatorBindingAdoptionTest` und, wo die Zeichen betroffen sind, `ActingPrincipalTest` und
`ChainedAuditWriterTest`. Die Mutationen der letzten Spalte zu P1 bis P9 und zu `SPEC-440` Nr. 6 d) färbten je einen
Fall ihrer Zelle rot. Drei Hinweise:

- P5, „Principal vor dem Mandanten geprüft“: Allein färbt diese Mutation nur P3 und P4, weil das Erfassen der Abweisung
  den Mandanten erneut prüft. Zusammen mit dem Wegfall dieser zweiten Prüfung wird P5 rot.
- P8, zusätzlich: `causes` ohne Urheber. P9, zusätzlich: `WARN` ohne `tenant_id`, `WARN` ohne `operation`, `WARN` allein
  bei einer Änderung, die Angabe macht die Übergabe ungültig. Alle rot.
- Vertrag: Die Verletzungen `OB_REMOVAL_*`, `OB_ACTOR_MISSING_*`, `OB_CHANGE_ACTOR_UNCHECKED` und `OB_REJECT_ACTOR_*` in
  `DrivingDefect.kt` färben je genau die Szenarien, die `DrivingViolationTest` nennt.

**PostgreSQL.** `OperatorBindingPostgresTest` lief am 2026-12-24 auf dem Code von `c643bbf71` allein gegen ein eigenes
PostgreSQL, 6 Fälle grün. Es ersetzt die E2E-Targets der Closure nicht.

### Fall → Ziel

Der Test wechselt allein das Paket, Klasse und Methoden behalten ihren Namen.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `BuildNachweisTest` „der Lauf steht auf der JDK, die sein Task nennt“ | `BuildNachweisTest` „der Lauf steht auf der JDK, die sein Task nennt“ | Ziel hält alles |
| `BuildNachweisTest` „die Klassen sind fuer Java 21 uebersetzt“ | `BuildNachweisTest` „die Klassen sind fuer Java 21 uebersetzt“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `AdoptOperatorBindings.kt` oder
`OperatorBindingScenarios.kt` als Datei, die er ändert, ohne dass die Änderung auf seinem Zweig committet ist. Der
Nutzer hat den Bau am 2026-12-24 freigegeben (nach Angabe des Koordinators). Das
[Planreview](../../../reviews/2026-12-24-slice-602-plan-review.md) und die
[Nachschau](../../../reviews/2026-12-24-slice-602-446-plan-nachschau.md) sind eingearbeitet.

**Kein Hindernis für den Start:** [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
ändert zugleich `Errors.kt`, `ErrorCodeTest.kt` und `signaturstand.txt`. Wer als Zweiter auf `main` geht, löst den
Konflikt und schreibt den Signaturstand mit `make port-signaturen-schreiben` neu.

**Bindung nach außen:** [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) und
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) starten
erst, wenn
dieser Slice in `done/` liegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Diff geht nicht in einem Review durch; der Umzug
  von `BuildNachweisTest.kt` wird dann ein eigener Slice.
- `in-progress` → `open` (blockiert): Eine Festlegung, auf der eine Zelle beruht, trägt nicht; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bestehende Fälle entfernen Ziele ohne `changedBy`; einer kann dabei eine andere Zusage prüfen, die mit der Umstellung
  nicht verloren gehen darf. — **Ausgang:** entfallen. Die Verifikation hat den Diff gelesen: In bestehenden Fällen kam
  der Principal allein zu Übergaben, die ein Ziel entfernen; ihre übrigen Prüfungen sind unverändert. Die Gegenproben
  ohne Principal hält P3.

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

**Closure, vorbereitet am 2026-12-25.** Wer ein Ziel entfernt, nennt mit `changedBy`, wer handelt. Fehlt die Angabe oder
nennt sie niemanden, weist das Framework die ganze Übergabe mit `OPERATOR_BINDING_ACTOR_MISSING` ab und übernimmt
nichts. Im Audit steht nur, wer wirklich genannt ist, sonst das System; eine unbrauchbare Angabe meldet das Log ohne
den Wert.

- **Ausstehend vor `done/`:**
  - `make e2e-embedded` und `make keycloak-e2e-embedded`: `OperatorBindingPostgresTest.kt` ist ein Auslöser nach
    `SPEC-542` Anm. 10 Nr. 7. Beide laufen gemeinsam mit
    [slice-735](../in-progress/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) auf dem
    gemischten Stand. Commit und Exit fehlen noch in der Tabelle unten.
  - `make gates` auf `main` nach dem Merge.
- **Was hat funktioniert:** Der Planreview fand vor dem Bau, dass eine Prüfung vor jeder Wirkung den falschen Code
  meldet (F-1). Die Prüfung steht deshalb nach der Belegung und vor dem ersten Schreiben des Stands; P4 hält das.
- **Was ging anders als geplant:**
  - Der Plan nannte die Vertragsszenarien auch an PostgreSQL. Dort laufen sie seit `slice-402` nicht mehr;
    `OperatorBindingPostgresTest` prüft den Teil, der die Datenbank braucht.
  - „Principal vor dem Mandanten geprüft“ färbt P5 nicht allein, weil die Abweisung den Mandanten erneut prüft (§3).
- **Review und Verifikation:** beide nicht blockierend
  ([Review](../../../reviews/2026-12-24-slice-602-review.md),
  [Verifikation](../../../reviews/2026-12-25-slice-602-verifikation.md)). F-1, F-2 und V-1 sind eingearbeitet. Von 55
  eigenen Mutationen der Verifikation sind 54 rot, die eine Ausnahme ist die genannte zu P5.
- **Übergaben:**
  - [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md): bindet den Teilnehmer und löst
    Identität und Person auf. Bis dahin endet das Entfernen in der Komposition mit `PERSISTENCE_UNAVAILABLE`, bevor der
    Principal geprüft wird.
  - [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) und
    [slice-748](../open/slice-748-ungueltige-principals-am-driving-port-abweisen.md) nutzen `ActingPrincipal`. Die
    Zeichenprüfung allein ist nur in `blf-model` sichtbar; slice-446 braucht sie für Nr. 12 und macht sie aufrufbar.
  - [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) ändert ebenfalls `Errors.kt`,
    `ErrorCodeTest.kt` und den Signaturstand (§4).
- **Lerneintrag, benannte Lücke:** Die Satztabelle fasste mehrere Sätze der Festlegung zur Anleitung in einer Zeile
  zusammen. Ein Satz fehlte darin, und erst die Verifikation fand ihn (V-1). Die Regel „jeder Satz“ besteht schon; es
  fehlte nicht die Regel, sondern ihre Anwendung auf Sätze, die allein das Review hält.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** neu
  [Satz ohne Zeile](../observations/BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle/evidence/slice-602.md)
  (V-1, Nachschau F-2); Beleg zu
  [Datei-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-602.md) (F-2,
  Nachschau F-1). `BEO-ALL/abschliessende-liste-unvollstaendig` und
  `BEO-ALL/double-und-adapter-weichen-an-randform-ab` aus §8 traten nicht ein. F-1 ohne Eintrag: im Slice behoben.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Die Folge-Slices liegen vor und nennen, was sie von
  hier brauchen. Die Belege im Register liegen vor. Die Prüfung der Wellen-Closure steht aus.
- **Risiko aus §6:** entfallen, Begründung dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make test` | `c643bbf71` | 0 |
| `make contract-test` | `c643bbf71` | 0 |
| `make integration-test` | `c643bbf71` | 0 |
| `make spec-abdeckung` | `c643bbf71` | 0 |
| `make gates` | `e023271a0` | 0 |
| `make e2e-embedded` | steht aus | steht aus |
| `make keycloak-e2e-embedded` | steht aus | steht aus |

Nach `e023271a0` ändern sich auf diesem Zweig allein Markdown-Dateien unter `docs/`, `spec/` und `harness/`.
`stempel.sh check` nennt keine Einheit ohne gültigen Stempel.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-security`,
`blf-testing` und zwei Seiten der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Formen eines
fehlenden Principals). Beim Start am 2026-12-24 wiederholt; hinzu kommt
`BEO-ALL/double-und-adapter-weichen-an-randform-ab`: Double und Kern prüfen den Principal mit derselben Funktion aus
`blf-model`.

Alle berührten Sub-Areas GF.
