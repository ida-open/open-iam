# Slice slice-794: Fremde Zeilen in den IAM-Modulen verwerfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und 6 · `SPEC-441` Nr. 1 b), Nr. 4 a) und c) · `SPEC-225` Nr. 2 · `SPEC-450`
Nr. 2 c) · `SPEC-220` Nr. 5 — im Slice nicht geändert; der Text des Architects zu `SPEC-225` Nr. 2 und `SPEC-441` Nr. 1
b) geht vorher auf `main` (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert ein Speicher den IAM-Modulen für Zugriff, Identitäten und Provisionierung eine Zeile eines anderen
Mandanten, verwerfen sie sie, bevor etwas daraus entsteht. Fehlt zu einer Zuweisung die Rolle oder die Identität,
scheitert der Versuch, statt mit weniger Berechtigungen weiterzugehen. Das Abschalten eines Kontos, bei
Austritt, Löschung oder Sperre, scheitert daran nie.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md), F-1 bis F-3): aus
[slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md), der die Prüfung nach `blf-model`
umzieht. Dieser Slice berührt andere Dateien als er.

**Ist, gelesen am 2026-12-25:** `ProvisioningMutationParticipant` prüft den Mandanten und bricht ab, statt die Zeile zu
verwerfen; die übrigen Aufrufer unten prüfen ihn nicht. Eine zugewiesene Rolle ohne Objekt gilt im Sollzustand als leer,
eine fehlende Identität wird übergangen. Am mitgelieferten PostgreSQL-Speicher entsteht beides regulär nur in einem
Wettlauf mit einer gleichzeitigen Löschung.

**Entschieden (Architect, 2026-12-25):** Fehlt bei `SECURITY_HOLD` oder `TEMPORARY_ABSENCE` zu einer Zuweisung die
Rolle, trägt der Auftrag `DISABLED` und kein Feld `assignments`. Das Konto wird deaktiviert, seine Zuordnungen im Ziel
bleiben, wie sie sind. Das Aufheben der Sperre endet als `CONFLICT`, bis der Bestand bereinigt ist (`SPEC-225` Nr. 2).

- **Nicht allein die vorhandenen Rollen:** Eine genannte Menge ist vollständig (`SPEC-450` Nr. 2 c)). Das Ziel entzöge
  die Zuordnungen der fehlenden Rolle; `SPEC-225` Nr. 2 und `SPEC-220` Nr. 5 erhalten sie bei diesen Gründen.
- **Sofort, ohne Wiederholung:** Fehlt die Rolle wegen einer gleichzeitigen Löschung, ist diese schon committet, und
  der Auftrag der Sperre überholt ihren. Die Zuordnung bleibt am deaktivierten Konto bis zur nächsten Ableitung,
  spätestens bis zum Aufheben, das sie vor dem Aktivieren entzieht.
- **Fehlende Identität:** Es bleibt bei `CONFLICT` (I8 b)). Die Meldung stammt aus einer Rollenänderung, sie schaltet
  kein Konto ab. Wird die Zuweisung selbst entfernt, ist die fehlende Identität ihr eigenes Ende und wird übergangen.
- **Löschung:** Die Frage besteht nicht. `LEFT` und `DELETED` verlangen keine Zuordnung, und das Löschen des Objekts
  verwirft die Aufträge, ohne einen Sollzustand abzuleiten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Hülle, kein Prozess und keine Sicherheit —
  [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md).
- Keine Lesesicht der Policy — [slice-762](slice-762-fremde-zeilen-in-der-policy-verwerfen.md).
- Keine Antwort ohne Mandant (`typeOf`, `Record`, Zählungen) — nicht erkennbar, Grenze in `SPEC-300` Nr. 5.
- Keine geänderte Sperrfolge und keine Mandantensperre an Aufträgen —
  [slice-785](slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
  [slice-788](slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Fremde Zeilen:** Zuweisung, Verantwortung, Konto und Sollzustand verwenden keine fremde Zeile (I1 bis I6, I7 a),
      I8 a)).
- [ ] **Fehlendes Ende:** Fehlt Rolle oder Identität einer Zuweisung, endet der Versuch als `CONFLICT`; das Abschalten
      eines Kontos gelingt dennoch (I7 b) bis d), I8 b) und c), I9 bis I13).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make integration-test-open-iam-connector-keycloak` ist gefahren, sein Stempel committet (I13).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `AssignmentGate.kt`, `RoleResponsibilities.kt`, `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt` (`open-iam-access`) | update | Lesen und Schreiben über die Hülle |
| `RecordIdentityDirectory.kt` (`open-iam-identity`) | update | Beziehungen über die Hülle |
| `Accounts.kt`, `DesiredStateRecorder.kt`, `ProvisioningMutationParticipant.kt` (`open-iam-provisioning`) | update | Lesen und Schreiben über die Hülle; Rolle ohne Objekt nach `SPEC-441` Nr. 1 b) |
| Tests in den drei IAM-Modulen | neu / update | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `FehlerwegeKontoTest.kt`, `KontoTest.kt` | update | Rollen der zusätzlichen Zuweisungen als Objekte anlegen; der Fall zur unbekannten Rolle erhält Namen und Erwartung aus I7, mit Zeile unter „Fall → Ziel“ |
| `ProvisioningTargetContract.kt`, `MemoryProvisioningTarget.kt`, `TargetCatalog.kt` (`open-iam-testing`) | update | Schritt und Defekt zu `TGT-CT-03` (I13) |
| `Basiskomposition.kt`, `ProvisioningModuleStartTest.kt` (`referenzanwendung`), `AuftragLoeschungTest.kt` | update | Objektspeicher am `ProvisioningMutationParticipant` |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 20 Kotlin-Dateien, davon 9 im Hauptcode (Schätzung).

**Zustandsraum:** Lesung (Kennung, Seite) × Zeile (eigene, fremde, fehlende) × Stelle (allein, neben eigenen, volle
Seite fremder); beim Sollzustand dazu der Zustand der Identität.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I1 | `ASSIGN_ROLE` und `END_ASSIGNMENT`: Identität bzw. Rolle ist fremd | `OBJECT_NOT_FOUND` wie bei einer unbenutzten Kennung; keine Zuweisung, keine Beziehung | Unit | fremde Rolle zugewiesen |
| I2 | wirksame Rollen, offene Zuweisungen und vorgemerkte Zugriffe einer Identität, deren Objekt fremd ist; Rolle der Zuweisung fremd | leer; bei fremder Rolle `POLICY_UNAVAILABLE` wie bei fehlender | Unit | Berechtigungen der fremden Rolle |
| I3 | Verantwortliche einer Rolle und Rollen einer Person: eine Seite nennt eine Rolle, deren Zeile fremd ist, daneben eigene | die fremde ist kein Kandidat, die eigenen stehen vollständig in der Antwort | Unit | Abbruch mit `POLICY_UNAVAILABLE`; fremde Rolle genannt |
| I4 | Dienstidentität: Vor der eigenen Beziehung zur verantwortlichen Person steht eine fremde, `limit` 1 | die eigene Person | Unit | fremde Person; keine Person |
| I5 | Mitglieder einer Person: volle erste Seite fremder Beziehungen, danach eine eigene | die eigene ist genannt | Unit | Ende nach der ersten Seite |
| I6 | Konto: gespeichertes `account` fremd; Beziehung `account_of` fremd | wie ohne Konto; die fremde Beziehung belegt nichts und wird nicht entfernt | Unit | Eigentum aus der fremden Zeile |
| I7 | Sollzustand: a) Zuweisungen fremd, auch mehr als die Grenze; b) eigene Zuweisung, deren Rolle fremd oder nicht vorhanden ist, Identität `ACTIVE`; c) wie b), Identität `DISABLED` mit `LEFT` bzw. `DELETED`; d) wie b), die Rolle fehlt nur beim ersten Versuch | a) fremde zählen nicht, auch nicht gegen die Grenze; b) `CONFLICT`, kein Auftrag mit weniger Berechtigungen; c) Auftrag mit `DISABLED` ohne Zuordnung, die Rollen werden nicht gelesen; d) der zweite Versuch gelingt | Unit | fremde Berechtigung im Auftrag; Rolle ohne Objekt gilt als leer; Berechtigungen auch bei `LEFT` gelesen |
| I8 | Mitwirkung der Provisionierung: a) Löschung, fremde Beziehung neben eigenen; b) geänderte Rolle, deren Zuweisung zu einer fremden oder fehlenden Identität führt; c) eine Rolle wird gelöscht, eine ihrer Zuweisungen führt zu einer fehlenden Identität | a) allein die eigenen, kein `ScopeViolation`; b) `CONFLICT`; c) die Löschung gelingt; für die fehlende Identität entsteht kein Auftrag, für die übrigen je einer | Unit | Abbruch; fremde übernommen; fehlende Identität still übergangen; `CONFLICT` am eigenen Ende der entfernten Zuweisung |
| I9 | Identität mit den Rollen R1 und R2, beide im Ziel zugeordnet; R1 fehlt oder ist fremd; Übergang nach `DISABLED`, je mit `SECURITY_HOLD` und `TEMPORARY_ABSENCE`; dazu ein Lauf ohne fehlende Rolle | ein Auftrag mit `DISABLED` ohne Feld `assignments`, beim ersten Versuch; das Konto ist deaktiviert, beide Zuordnungen bestehen im Ziel, der Auftrag endet `VERIFIED`; ohne fehlende Rolle nennt er beide | Unit | `CONFLICT`; allein R2 genannt; leere Liste statt fehlendem Feld; `assignments` fehlt immer |
| I10 | wie I9, danach nacheinander: a) Aufheben der Sperre; b) R2 wird entzogen, die Sperre besteht; c) die Relation der Zuweisung zu R1 wird im Speicher entfernt und die Änderung gemeldet, die Sperre besteht; d) nach c) Aufheben der Sperre | a) `CONFLICT`, Zustand und Konto unverändert; b) der Entzug gelingt im System, im Ziel bleibt die Zuordnung; c) ein Auftrag mit der vollständigen Menge, das Ziel entzieht R1 und R2; d) Konto aktiv, ohne R1 und R2 | Unit | aktiv ohne vollständige Berechtigungen; Entzug scheitert an R1; kein Auftrag nach c) |
| I11 | wie I9, der frühere Auftrag des Paars mit dem Entzug von R3 steht noch in `PENDING` | er ist `DISCARDED` mit `SUPERSEDED`; das Konto ist deaktiviert; nach I10 c) ist R3 im Ziel entzogen | Unit | Sperre wartet auf den früheren; R3 bleibt nach der Bereinigung |
| I12 | `E` nicht bestimmbar, je allein: a) so viele eigene Zuweisungen, wie `DesiredStateRecorder` höchstens liest; b) `permissions` einer zugewiesenen Rolle ist keine Liste von Texten, darunter `UndeterminedValue`; je Übergang nach `SECURITY_HOLD`, `TEMPORARY_ABSENCE` und `LEFT` | bei den ersten beiden wie I9; bei `LEFT` ein Auftrag ohne Zuordnung; das Konto ist jeweils deaktiviert; bei `ACTIVE` bricht die Änderung weiter ab | Unit | die Grenze bricht die Sperre ab; der Wert von `permissions` bricht die Sperre ab; ein solcher Wert gilt als leere Liste |
| I13 | `TGT-CT-03`, neuer Schritt: aktives Konto mit einer Zuordnung der Positivliste und einer fremden; Vorgabe `DISABLED` ohne `assignments` | Konto deaktiviert, beide Zuordnungen bestehen, keine Differenz | Unit (Double), Integration (Keycloak) | neuer Defekt im Double: `DISABLED` ohne `assignments` entzieht alles |

I12 gehört zur selben Klasse wie I9: Höchstzahl und Wert von `permissions` brechen heute jede Meldung, auch die einer
Sicherheitssperre. Bei `ACTIVE` bleibt der Abbruch.

Auf `main` gibt es keinen Übergang nach `DISABLED`. I9 bis I12 stellen den Zustand im Verzeichnis-Double um und rufen
`changed` in derselben Transaktion; den echten Übergang belegt
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).

`TGT-CT-03` prüft das fehlende `assignments` bisher allein mit `ACTIVE`. Dieser Slice ergänzt den Schritt `DISABLED`
ohne `assignments` an einem aktiven Konto mit Zuordnungen: Es ist deaktiviert, die Zuordnungen bestehen.

Welche Kennung aus einer entfernten Zuweisung stammt (I8 c)) und welche aus einer geänderten Rolle (I8 b)),
entscheidet `ProvisioningMutationParticipant`: Er übergeht die fehlende Identität einer entfernten Zuweisung; der
Recorder weist jede andere fehlende mit `CONFLICT` ab.

Ein Ziel ohne Deaktivieren bildet dieser Slice nicht ab; `DesiredStateRecorder` kennt es noch nicht. Der Satz dazu in
`SPEC-225` Nr. 2 geht an den Slice, der das erste solche Ziel baut.

**Aufrufer** (Suche am 2026-12-25 auf `main` und den Zweigen von slice-280, slice-296, slice-434 und slice-775; beim
Start zu wiederholen):

| Aufrufer | Ausgang |
|---|---|
| `AssignmentGate.kt`: `find` an vier Stellen; `insert` und `delete` der Beziehung | I1; Codes nach `SPEC-441` Nr. 4 c) über die Hülle, [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H2 |
| `RecordEffectiveRoles.kt`, `RecordPlannedAccess.kt`, `AccessReadStore.kt`: `find` | I2 |
| `RoleResponsibilities.kt`: `find`, `page` | I3 |
| `RecordIdentityDirectory.kt`: `bySource` an zwei Stellen; `byTarget` | I4; I5 |
| `Accounts.kt`, gebaut in `OrderProcessor.kt`: `find`, `bySource`; `insert`, `update`, `delete` | I6; Codes über die Hülle, [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H2 |
| `DesiredStateRecorder.kt`: `find` an zwei Stellen, `byTarget` | I7 |
| `ProvisioningMutationParticipant.kt`: `bySource`, `byTarget` | I8 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | I1 bis I8 |
| Nr. 5: nach Kennung wie eine unbenutzte Kennung, Nr. 6 | I1, I2, I6 |
| Nr. 5: Bestand, Seite, Höchstzahl | I3, I4, I5, I7 a), I8 a) |
| Nr. 5: Log; `SPEC-441` Nr. 1 a): vertragswidrige Antwort | Ausnahme: [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) H1, H2 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| `SPEC-441` Nr. 1 b): Relation ohne Ende | I7 b) bis d), I8 b); Sollzustand eines abzuschaltenden Kontos: I9, I12; eigene Enden: I8 c); `account_of` und `identity_responsible`: Ausnahme, die Module lesen dort allein die Kennung bzw. den Datensatz des Lebenszyklus, nicht das Objekt am Ende |
| `SPEC-225` Nr. 2: `LEFT` und `DELETED` | I7 c), I12 |
| `SPEC-225` Nr. 2, Abschalten ohne vollständiges `E` | I9; ausstehender Entzug: I10 b) und c), I11; `ACTIVE`: I7 b), I10 a); Ziel ohne Deaktivieren: Ausnahme, siehe oben; Ausfall eines Ports: Ausnahme, bestehendes Verhalten |
| `SPEC-450` Nr. 2 c): fehlendes Feld ändert nichts | I9, I13 |
| DoD Fremde Zeilen / Fehlendes Ende | I1 bis I6, I7 a), I8 a) / I7 b) bis d), I8 b) und c), I9 bis I13 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die [Nachschau](../../../reviews/2026-12-25-slice-794-plan-nachschau.md) zum
[Planreview](../../../reviews/2026-12-25-slice-791-plan-review.md) ist eingearbeitet, die Frage zum Abschalten
beantwortet (§1). Der Text des Architects zu `SPEC-225` Nr. 2 und `SPEC-441` Nr. 1 b) steht auf `main`; geprüft ist er
am 2026-12-25, die Freigabe des Nutzers steht aus.

**Start** (`next` → `in-progress`): [slice-791](slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 eine der Hauptcode-Dateien aus §3 (Ort: die Pläne in
`in-progress/`), namentlich
[slice-785](slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md). Der Nutzer gibt den Bau
eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Provisionierung (I6 bis I13) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Der Wettlauf in I7 d) lässt sich nicht wiederholen, ohne die Meldung zu ändern;
  der Architect entscheidet.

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

- **Verhalten bei fehlender Rolle:** Heute gilt eine zugewiesene Rolle ohne Objekt im Sollzustand als leer. Künftig
  scheitert der Versuch (I7). Mit einem Speicher, der `SPEC-441` Nr. 4 c) hält, entsteht das nur durch eine
  gleichzeitige Löschung, und die Wiederholung gelingt. Bei einem anderen scheitern Zuweisung und Entzug für diese
  Identität, bis der Bestand bereinigt ist; das Abschalten nicht. — **Ausgang:** bei der
  Closure.
- **Bereinigen bei fehlender Rolle:** `END_ASSIGNMENT` für die Zuweisung zur fehlenden Rolle endet als
  `OBJECT_NOT_FOUND` (I1). Bereinigt wird im Speicher, durch Entfernen der Zuweisung oder Wiederherstellen der Rolle.
  Bis dahin scheitert bei einer aktiven Identität auch der Entzug ihrer übrigen Rollen. Ist sie gesperrt, gelingt er
  im System (I10 b)); im Ziel wirkt er spätestens mit dem Aufheben. — **Ausgang:** bei der Closure.
- **Hingenommen:** Solange die Rolle fehlt, wird im Ziel keine Zuordnung des deaktivierten Kontos entzogen. Das Konto
  ist aus, und vor dem Aktivieren steht die vollständige Ableitung. Führt der Bestand eine Zuweisung ohne Identität,
  scheitert jede Änderung der Berechtigungen dieser Rolle, auch eine einschränkende; mit einem Speicher nach `SPEC-441`
  Nr. 4 c) entsteht das nur kurz durch eine gleichzeitige Löschung. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-access`,
`open-iam-identity` und `open-iam-provisioning`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
