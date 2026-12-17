# Slice slice-358: Felder der abgewiesenen Allowlist-Übergabe festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 und 3 (Erfassung) · `SPEC-123` (Audit-Ereignis).

**Verantwortlich:** Claude (Zweig `slice-358`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-336` Nr. 1 legt für das Ereignis `ALLOWLIST_CHANGE` mit `REJECTED` `actor` und `objectRef` fest; die
Erfassung in `blf-catalog` und ein Fall folgen dem Satz.

Spec-Lücke 2 aus
[slice-329](../done/wave-011-testabdeckung/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md)
§6 (Code-Review F-3): Nr. 3 legt `actor` (`changedBy`, sonst `{ issuer = "system", principalId = "allowlist" }`) und
`objectRef` (`{ kind = ALLOWLIST, id, version }`) allein für die Übernahme mit `EXECUTED` fest. Für die abgewiesene
Übergabe nach Nr. 1 nennt die Spezifikation beide Felder nicht. `TenantAllowlist` setzt dort `{ system, allowlist }`
und `{ ALLOWLIST, tenantId, version }` mit der Version des geltenden Stands und lässt ein übergebenes `changedBy`
unbeachtet; kein Fall prüft das, weil es keine Zusage gibt.

Zuerst ein **Architect-Durchgang**: Der Architect legt beide Felder im Wortlaut von Nr. 1 fest, insbesondere ob ein
übergebenes `changedBy` als `actor` gilt und welche `version` `objectRef` vor der ersten Übernahme trägt. Danach baut
der Implementer den Fall und, wenn der Satz vom Ist abweicht, die Änderung der Erfassung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Feld `allowlistChange` für die Abweisung — Nr. 3 nennt die Felder einer Übernahme; ob die Abweisung die
  geprüften `keyId` nennt, ist nur dann Gegenstand, wenn der Architect es im selben Satz entscheidet.
- Keine Installations-Allowlist — ihr Träger ist die Zeile in [wave-004-kern](../wave-004-kern.md) §4
  („Installations-Allowlist der Freigabeschlüssel“); der Satz gilt für beide `scope`, der Fall prüft den Mandanten.
- Keine Prüfung, wer übergeben darf — `SPEC-336` Nr. 1 schließt sie aus (SPEC-202 Nr. 12).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt in `SPEC-336` Nr. 1 `actor` und `objectRef` des `ALLOWLIST_CHANGE` mit
      `REJECTED` fest, mit und ohne `changedBy` und vor wie nach der ersten Übernahme, mit Zeile in der Historie der
      Spezifikation; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-336` in `Schärft:`.
- [x] Die Erfassung in `TenantAllowlist` folgt dem Satz; Fälle zu
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) prüfen beide Felder
      einer abgewiesenen Übergabe mit und ohne `changedBy`, vor und nach der ersten Übernahme, im Mandanten der
      Übergabe; jedes Feld einzeln mutiert mit rotem Fall in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-336` Nr. 1, Historie) | update | Entscheidung des Architects |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/TenantAllowlist.kt` | update, falls der Satz vom Ist abweicht | Erfassung folgt dem Satz |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest`) | update | Fälle zu [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und `SPEC-336` Nr. 1 |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/AllowlistScenarios.kt` | update | KDoc von `AllowlistChange` (Zeile 19–21) nennt die Felder für beide Ausgänge; `ALW-SC-06` prüft sie je Geltungsraum |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryAllowlist.kt` | update | Referenzadapter der Szenarien folgt dem Satz; Defekte für die neuen Prüfungen |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/DrivingDefect.kt` | update | Neue Verletzungen der Abweisung |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/DrivingViolationTest.kt` | update | Rote Szenarien je Verletzung, `ALW-SC-06` für die Felder der Abweisung |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/TenantAllowlistPostgresTest.kt` | update | Felder der Abweisung nach dem Weg durch PostgreSQL; nicht erfassbare Abweisung |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Die Fälle zu ungültigen Listen aus slice-329 prüfen `ALLOWLIST_INVALID`, `REJECTED` und den unveränderten Stand, nicht
  `actor` und `objectRef`; sie bleiben und bekommen die beiden Felder dazu.

### Entscheidung des Architects (DoD-Punkt 1)

Reine Präzisierung von `SPEC-336` Nr. 1 im Rahmen von
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) („abgewiesen und
auditiert“, Angabe des ändernden Principals ungeprüft) und
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n); keine ADR, weil der Weg
keine Architektur-Wirkung hat. [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md) Option A
(„Der Handelnde ist nur die Angabe der Anwendung“) und
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) Nr. 1 decken den Satz; keine
Accepted-ADR wird berührt. Die Rückführung nach `next` greift nicht: Nr. 3 bleibt unverändert, und der Satz gilt für
beide `scope`, wie §1 es vorsieht.

1. **`actor` = `changedBy`, sonst `{ system, allowlist }` — wie bei `EXECUTED`.** Das Ereignis erfasst die Übergabe;
   beide Ausgänge nennen denselben Urheber. So halten es die übrigen Abweisungen der Spezifikation (der Aufrufer ist
   `actor` bei `TENANT_CHANGE`, `IDENTITY_CONTEXT_REJECTED`, `OBJECT_UPDATE` mit `REJECTED`). Ungeprüft ist die Angabe
   bei der Übernahme ebenso (Nr. 1); gerade bei einer ungültigen Liste — zwei Principals an einem Schlüssel —
   ist die Angabe, wer übergab, der Nachweis, den das Audit tragen soll. Folge: Ein `changedBy`, das sich nicht
   erfassen lässt, macht aus `ALLOWLIST_INVALID` ein `PERSISTENCE_UNAVAILABLE` (Audit einer Abweisung, n) oben); der
   Satz hält fest, dass daraus keine Sperre nach Nr. 5 entsteht, weil nichts übernommen werden sollte (Ist von
   `adopt`).
2. **`objectRef.version` nach einer Übernahme = Version des weiter geltenden Stands** (Ist, `SPEC-123` c)).
3. **`objectRef.version` vor der ersten Übernahme = 0.** Nr. 2 führt 0 als Kennung des ungespeicherten Anfangsstands,
   und dieser Stand ist es, der nach der Abweisung weiter gilt. Damit lautet die Regel ohne Fallunterscheidung „Version
   des weiter geltenden Stands“, und `objectRef` eines `ALLOWLIST` trägt immer eine `version`. Der Referenzadapter
   `MemoryAllowlist` erfasst schon 0, das Testkit-Feld `AllowlistChange.version` ist `Long` und bleibt es; geändert wird
   allein `version.takeIf { it > 0 }` in `TenantAllowlist.append`. „Feld fehlt“ verlangte dagegen ein nullbares Feld im
   Testkit-Vertrag.
4. **Kein `allowlistChange` bei `REJECTED`** (Ist, `SPEC-123` a), von `AuditEventDraft` schon erzwungen). Es hat sich
   nichts geändert; die `keyId` einer abgewiesenen Liste wären ungeprüfte Angaben ohne Wirkung. `reasonCode =
   ALLOWLIST_INVALID` steht jetzt im Satz (Ist).
5. **Zweiter `scope`.** Der Satz gilt für Mandant und Installation; `id` = `installationId`, das Ereignis steht im Audit
   der Installation (Nr. 3, SPEC-352). `TenantAllowlist` weist `INSTALLATION` heute mit `PORT_NOT_CONFIGURED` ab, das
   ist kein Fehlercode von Nr. 1; Träger ist die Zeile „Installations-Allowlist der Freigabeschlüssel und vollständige
   Initialisierung von `AllowlistPort`“ in [wave-004-kern](../wave-004-kern.md) §4 — kein neuer Träger. In diesem Slice
   prüft `ALW-SC-06` die Felder für beide Geltungsräume gegen `MemoryAllowlist`, `TenantAllowlistTest` und der
   Durchstich nur den Mandanten.

**Zustandsmatrix** — Übergabe einer ungültigen Liste in den aktiven Mandanten A, `outcome = REJECTED`, `reasonCode =
ALLOWLIST_INVALID`, kein `allowlistChange`, Ereignis allein in der Kette von A (`tenantId` = A), Stand und Version
unverändert:

| `changedBy` | Stand | `actor` | `objectRef` | Abweichung vom Ist |
|---|---|---|---|---|
| ja | vor der ersten Übernahme | `changedBy` | `{ ALLOWLIST, A, 0 }` | `actor` (Ist `system`), `version` (Ist fehlt) |
| nein | vor der ersten Übernahme | `{ system, allowlist }` | `{ ALLOWLIST, A, 0 }` | `version` (Ist fehlt) |
| ja | nach Übernahme von Version n | `changedBy` | `{ ALLOWLIST, A, n }` | `actor` (Ist `system`) |
| nein | nach Übernahme von Version n | `{ system, allowlist }` | `{ ALLOWLIST, A, n }` | keine |
| ja, nicht erfassbar | beliebig | — | — | Ist: `PERSISTENCE_UNAVAILABLE`, kein Ereignis, keine Sperre |

Für die Installation gilt dieselbe Matrix mit `id` = `installationId` in der Kette der Installation.

**Hauptcode ändert sich:** `TenantAllowlist.applyToActiveTenant` übergibt im Zweig `entries == null` den `actor` statt
`SYSTEM`; `append` setzt `version` ohne `takeIf { it > 0 }`. Was der Implementer dazu anfasst:

- `TenantAllowlistTest`: die vier Zeilen der Matrix je Feld; die Fälle ungültiger Listen aus slice-329 bekommen
  `actor` und `objectRef` dazu. Mandant B bleibt ohne Ereignis.
- `AllowlistScenarios.kt`: KDoc Zeile 19–21 — `actor`, `objectId` und `version` (des weiter geltenden Stands, vor der
  ersten Übernahme 0) gelten für beide Ausgänge, die drei Mengen sind bei `REJECTED` leer; `ALW-SC-06` prüft die
  Felder mit und ohne `changedBy`, vor und nach der ersten Übernahme, für Mandant und Installation.
- `MemoryAllowlist.kt`: `requireValidList` reicht `changedBy` durch und erfasst bei `REJECTED` leere Mengen (heute
  stehen dort die Schlüssel des geltenden Stands als `addedKeyIds`); Defekte, die jede neue Prüfung rot machen.
- `TenantAllowlistPostgresTest.kt`: die Abweisung mit `changedBy` vor und nach der ersten Übernahme liest `actor` und
  `objectRef.version` aus PostgreSQL zurück; die ungültige Liste mit nicht erfassbarem `changedBy` meldet
  `PERSISTENCE_UNAVAILABLE` ohne Ereignis, und die Aktivierung gegen den Stand gelingt.

Akzeptierte Negative, im Satz entschieden statt offen: `SEC-36` nennt die Felder der Abweisung nicht und bleibt so —
`SPEC-336` Nr. 1 ist die Quelle, auf die der Fall zeigt; für die Installation in `blf-catalog` entsteht kein Fall vor
der Zeile der Welle.

### Satztabelle (Implementer)

Jeder Satz und Teilsatz der zitierten Stellen gegen die Zeilen der Zustandsmatrix (Z1 bis Z4 in ihrer Reihenfolge, Z5
die nicht erfassbare Abweisung). „Fall“ nennt den Träger je Ebene: `blf-catalog` (`TenantAllowlistTest`), Testkit
(`ALW-SC-06` gegen `MemoryAllowlist`, Mandant und Installation), Durchstich (`TenantAllowlistPostgresTest`).

| Stelle | Satz / Teilsatz | Zellen | Fall |
|---|---|---|---|
| `SPEC-336` Nr. 1 | ungültige Liste mit `ALLOWLIST_INVALID` nicht übernommen | Z1–Z4 | `rejected` (Code, Stand gleich) in jedem Fall ungültiger Listen; `ALW-SC-06` `rejects`; Durchstich „Abweisung“ |
| `SPEC-336` Nr. 1 | `ALLOWLIST_CHANGE` mit `REJECTED` erfasst | Z1–Z4 | dieselben |
| `SPEC-336` Nr. 1 | übernommener Stand gilt weiter, Aktivierungen bleiben möglich | Z1–Z4 | `rejected` (`canActivate`); `ALW-SC-06` (Stand, gleiche Liste ohne Änderung); Durchstich (Aktivierung) |
| `SPEC-336` Nr. 1 | Ereignis im Audit des Mandanten der Übergabe bzw. der Installation | Z1–Z4 | Matrixfall: `tenantId` = A für jedes Ereignis, Mandant B ohne Stand; `ALW-SC-06` je Geltungsraum; Installation in `blf-catalog`: Ausnahme, Träger [wave-004-kern](../wave-004-kern.md) §4 |
| `SPEC-336` Nr. 1 | `reasonCode = ALLOWLIST_INVALID` | Z1–Z4 | `rejected`; Durchstich. Testkit: Ausnahme — sein `AllowlistChange` führt kein `reasonCode`; Träger sind die beiden anderen Ebenen |
| `SPEC-336` Nr. 1 | als `actor` `changedBy` | Z1, Z3 | Matrixfall und `rejected` (Vorgabe `officer`); `ALW-SC-06` „mit changedBy“ vor und nach der ersten Übernahme; Durchstich |
| `SPEC-336` Nr. 1 | sonst `{ system, allowlist }` | Z2, Z4 | Matrixfall; `ALW-SC-06` ohne `changedBy`; Durchstich |
| `SPEC-336` Nr. 1 | `objectRef { kind = ALLOWLIST, id, version }`, `id` wie nach Nr. 3 | Z1–Z4 | `rejected` (ganzes `ObjectRef`); `ALW-SC-06` (`objectId` = `tenantId`, in der Installation gleich dem der Übernahme) |
| `SPEC-336` Nr. 1 | `version` des weiter geltenden Stands | Z3, Z4 | Matrixfall nach zwei Übernahmen (2, weder 1 noch 3); `ALW-SC-06`; Durchstich |
| `SPEC-336` Nr. 1 | vor der ersten Übernahme 0 (Nr. 2) | Z1, Z2 | Matrixfall; `ALW-SC-06`; Durchstich |
| `SPEC-336` Nr. 1 | kein `allowlistChange` | Z1–Z4 | `rejected` (`assertNull`); `ALW-SC-06` (drei leere Mengen) |
| `SPEC-336` Nr. 1 | nicht erfassbar: `PERSISTENCE_UNAVAILABLE` | Z5 | `scheitert die Erfassung einer ungueltigen Liste …` (kein Ereignis, Stand 1); Durchstich mit `changedBy`, das PostgreSQL nicht speichert |
| `SPEC-336` Nr. 1 | keine Sperre nach Nr. 5 | Z5 | derselbe Fall (`canActivate`); Durchstich (Aktivierung gelingt) |
| `SPEC-123` a) | `allowlistChange` nur bei `ALLOWLIST_CHANGE` (Nr. 3) | Z1–Z4 | als „kein `allowlistChange`“ oben |
| `SPEC-123` a) | `tenantId` ist der Mandant der Kette; die Installation trägt `installationId` | Z1–Z4 | als „im Audit des Mandanten …“ oben |
| `SPEC-123` c) | `ALLOWLIST`: `id` = `tenantId` bzw. `installationId`, `version` des übernommenen Stands | Z1–Z4 | als `objectRef` oben; vor der ersten Übernahme gilt die 0 aus Nr. 1 (Kennung des ungespeicherten Anfangsstands, Nr. 2) |

Die übrigen Sätze von Nr. 1 (Signatur des Ports, Prüfung der Liste, `NOT_INITIALIZED`, Mandantenzustand,
`INSTALLATION_ID`) ändert der Slice nicht; ihre Fälle bleiben.

Je Prüfung von `ALW-SC-06` eine Verletzung des Testdoubles, die sie rot färbt (`DrivingViolationTest`): `actor` mit
`changedBy` `AL_REJECTION_ACTOR_SYSTEM` (neu) und `AL_EVENT_ACTOR_IGNORES_CHANGED_BY`; ohne `changedBy`
`AL_EVENT_DEFAULT_ACTOR_WRONG`; `objectId` des Mandanten `AL_EVENT_OBJECT_WRONG`, der Installation
`AL_REJECTION_INSTALLATION_ID_WRONG` (neu); `version` 0 `AL_REJECTION_INITIAL_VERSION_ONE` (neu), `version` n
`AL_REJECTION_VERSION_NEXT` (neu); leere Mengen `AL_REJECTION_NAMES_KEYS` (neu). Die vorhandenen Verletzungen dieser
Liste und `AL_EVENT_VERSION_STALE` und `AL_SCOPES_SHARE_STATE` färben neben ihren bisherigen Szenarien jetzt auch
`ALW-SC-06` rot.

Der Durchstich `Abweisung nennt …` prüft die Felder je Zelle einzeln (`assertAll`) und die Kette des Mandanten mit der
produktiven Prüfung (`OK` ohne Befund); das ist der Beleg für den Ausgang des Risikos in §6.

### Mutationen (Implementer)

In einer Wegwerfkopie (`git worktree` neben dem Repo, danach entfernt) auf dem committeten Stand, je Zeile ein Lauf
mit Exit ungleich 0: `blf-catalog` mit `make test` auf b0e63675d, die Durchstich-Zeilen mit `make durchstich` auf
8277a5ec4.

| Mutation an `TenantAllowlist` bzw. am Fall | Zelle | rot |
|---|---|---|
| Abweisung mit `SYSTEM` statt `actor` (Ist vor dem Slice) | Z1, Z3 | Matrixfall (Z1), `eine doppelte keyId …` (Z3) und jeder Fall ungültiger Listen mit `officer` |
| Abweisung mit falschem Systemactor, nur vor der ersten Übernahme | Z2 | Matrixfall |
| dasselbe, nur nach einer Übernahme | Z4 | Matrixfall |
| `version.takeIf { it > 0 }` (Ist vor dem Slice) | Z1, Z2 | Matrixfall, `ein Schluessel unter zwei keyId …` und die Fälle ungültiger Listen vor der ersten Übernahme |
| Abweisung mit `version + 1`, nur nach einer Übernahme | Z3, Z4 | Matrixfall, `eine doppelte keyId …`, `eine P-256-Koordinate ab p …` |
| `objectRef.id` der Abweisung `allowlist` | Z1–Z4 | Matrixfall und alle Fälle ungültiger Listen |
| `allowlistChange` bei der Abweisung gesetzt | Z1–Z4 | Matrixfall und alle Fälle ungültiger Listen |
| `tenantId` der Abweisung ein anderer Mandant | Z1–Z4 | Matrixfall und alle Fälle ungültiger Listen |
| Sperre auch bei gescheiterter Erfassung einer Abweisung | Z5 | `scheitert die Erfassung einer ungueltigen Liste …` |
| Durchstich: Actor vertauscht (`changedBy` → `system`, `system` → fremd), `version` ohne 0, nach einer Übernahme + 1 | Z1–Z4 | `Abweisung nennt …`: acht Befunde, `actor` und `objectRef` je Zelle |
| Durchstich: `correlation_id` der Kette des Mandanten vor der Prüfung geändert | Kette | `Abweisung nennt …`: `FINDINGS` mit `HASH_MISMATCH` |
| Durchstich: Sperre auch bei gescheiterter Erfassung einer Abweisung | Z5 | `nicht erfassbare Abweisung …`: Aktivierung abgewiesen |

Im Lauf der beiden letzten Zeilen wurden außerdem zwei Fälle von `NeuberechnungTest` rot (`PERSISTENCE_UNAVAILABLE`
im Worker), die keine der Mutationen berührt. `reasonCode`, `allowlistChange` und `tenantId` der Abweisung prüft der
Durchstich ohne eigene Mutation; ihr Verhalten ändert der Slice nicht, die Mutationen in `blf-catalog` färben die Fälle
dort rot. Die Prüfungen von `ALW-SC-06` färbt die Liste der Verletzungen oben rot (`DrivingViolationTest` in jedem
`make test`).

Durchstiche: an der Closure.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-catalog` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält kein Slice `in-progress/`, der die Untergrenze von `blf-catalog` anhebt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung ändert auch die Felder der Übernahme nach
  Nr. 3 oder das Ereignis der Installation; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts; dann wartet der Slice auf
  den Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Satz weicht vom Ist ab, und eine Prüfung der Auditkette liest gespeicherte Abweisungen mit den alten Feldern.
  Folge (Architect): Der Satz weicht in `actor` mit `changedBy` und in `version` vor der ersten Übernahme ab.
  Gespeicherte Ereignisse bleiben, wie sie sind, und ihre Hashes gültig; die Prüfung der Kette rechnet über die
  gespeicherten Felder und liest `actor` und `objectRef` eines `ALLOWLIST_CHANGE` nicht fachlich. Es gibt kein
  Release mit gespeicherten Abweisungen; keine Migration. Ausgang bei Closure: entfallen, wenn der Durchstich der Kette
  auf dem Endstand ohne Befund bleibt.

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

- **Was hat funktioniert:** Die Zustandsmatrix des Architects (Z1 bis Z5) trug die Fälle auf allen drei Ebenen; der
  Hauptcode änderte sich in zwei Stellen von `TenantAllowlist`, jede Mutation aus §3 war rot.
- **Was ging anders als geplant:** Im Mutationslauf der Durchstich-Zeilen wurden zwei Fälle von `NeuberechnungTest` rot
  (`PERSISTENCE_UNAVAILABLE` im Worker). Auf dem Endstand sind sie grün (`NeuberechnungTest` 12 Fälle, 0 Fehlschläge);
  Ursache ist die Laufumgebung des Mutationslaufs, nicht der Gegenstand.
- **Doku-Update:** `SPEC-336` Nr. 1 mit Zeile in der Historie; KDoc von `AllowlistChange`. Zu V-2:
  `docs/user/autorisierung-einrichten.md` §Wenn es scheitert nimmt die nicht erfassbare Abweisung einer ungültigen Liste
  von der Sperre aus.
- **Review:** [Review](../../../reviews/2026-12-11-slice-358-review.md), nicht Merge-blockierend.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-358-verifikation.md), bestanden nach Auflagen.
  V-1 (HIGH, unverlinkte Kennung im Review-Bericht) ist in `86fd90b0c` behoben; A-2 tragen die Durchstiche unten, A-3
  das Doku-Update oben.
- **Belege mit Commit:** Auf `f506adddf`, nach dem letzten Merge von `main` in den Zweig, liefen `make gates` (Exit 0)
  und nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nacheinander
  `make durchstich` (Exit 0, 436 Fälle, 717 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 62 s) und
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 54 s), je ohne Fehlschlag. Darunter die beiden neuen Fälle von
  `TenantAllowlistPostgresTest` (`Abweisung nennt …` mit Kette `OK` ohne Befund, `nicht erfassbare Abweisung …`).
  Danach ändern die Commits des Zweigs allein `docs/` und `stempel/`.
- **Risiken aus §6:**
  - Prüfung der Kette liest gespeicherte Abweisungen mit den alten Feldern: **entfallen** — `Abweisung nennt …` ist
    auf dem Endstand grün, und die produktive Prüfung meldet für die Kette des Mandanten `OK` ohne Befund.
- **Lerneintrag (benannte Spec-Lücke):** Spec-Lücke 2 aus slice-329 ist geschlossen: Eine Abweisung nennt `actor` und
  `objectRef` nach derselben Regel wie die Übernahme, `version` ist die des weiter geltenden Stands, vor der ersten
  Übernahme 0. Eine Festlegung, die ein Fehlerpfad des Ports trifft, berührt auch die Nutzer-Doku zu diesem Fehler;
  das fand erst die Verifikation (V-2). Offen bleibt der Fall der Installation in `blf-catalog`, Träger
  [wave-004-kern](../wave-004-kern.md) §4.
- **Beobachtungs-Register:** neue Evidenz zu
  [`BEO-ALL/bericht-einer-rolle-ohne-gate-lauf`](../observations/BEO-ALL/bericht-einer-rolle-ohne-gate-lauf/observation.md)
  (2×, V-1). Keine neue Beobachtung.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-catalog`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Feld einzeln mutieren;
`BEO-ALL/spec-luecke-ohne-traeger` (verkörpert) — dieser Slice ist der Träger der Lücke.

Alle berührten Sub-Areas GF.
