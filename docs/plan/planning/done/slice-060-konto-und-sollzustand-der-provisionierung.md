# Slice slice-060: Konto und Sollzustand der Provisionierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md).

**Berührte Spec-Stellen:** `SPEC-341` · `SPEC-225` · `SPEC-340` · `SPEC-253` · `SPEC-451` · `SPEC-365`

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-060.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Sollzustand eines Kontos folgt dem Lebenszyklus der Identität (`SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2 und
3), zuerst, weil sonst ein Konto nach dem Austritt aktiv bliebe. Dazu ist das Konto ein Objekt `account` mit
`everManaged`, das Paar trägt die externe Kennung allein für Subjekte ohne `account` (`SPEC-451` Nr. 4, `SPEC-253` Nr.
10), und eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene (`SPEC-365`).

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-4, R-5, R-6, R-8, R-28 und R-29 auf
(R-28, R-29: Review der Closure von `wave-010-durchstich` F-2).

Dazu M-6 des Berichts zu `slice-015`: `SPEC-451` Nr. 3 und `SPEC-225` Nr. 3 b) lesen „unbekannter Ausgang“ verschieden;
bei verzögerter Sichtbarkeit kann der entziehende Auftrag die Zuordnung noch nicht sehen und ohne Aufruf als verifiziert
gelten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übergänge des Lebenszyklus in `open-iam-identity` (Austritt, Sperre) — `wave-005-iam`; hier liest die Provisionierung
  den Zustand.
- Erstübernahme fremder Konten über den Eigentumsnachweis hinaus (`SPEC-365` übrige Nummern) — `wave-005-iam`.
- Deaktivieren als Entzug nach einer Abweisung — `slice-054`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `DesiredStateRecorder` liest Zustand und Grund über `IdentityDirectory` (`SPEC-341` Nr. 1 a)) und leitet den
      Sollzustand nach `SPEC-225` Nr. 2 und 3 ab; Fall mit einer Identität in `DISABLED`, deren Konto deaktiviert wird,
      rot unter Mutation. Ein Abgleichsmerkmal ohne Wert erzeugt den Auftrag nach `SPEC-340` Nr. 7 d). Der Auftrag
      trägt `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds` und die `correlationId` der Mutation
      (`SPEC-451`, `SPEC-119` Nr. 3). `SPEC-451` Nr. 3 und `SPEC-225` Nr. 3 b) lesen „unbekannter Ausgang“ gleich (M-6);
      Fall mit verzögerter Sichtbarkeit: Ein entziehender Auftrag ohne gesendeten Aufruf gilt nicht als verifiziert.
- [x] Das Konto ist `account` nach `SPEC-253` Nr. 10 mit `everManaged`; das Paar führt die externe Kennung allein für
      Subjekte ohne `account` (`SPEC-451` Nr. 4). Die Zuordnungen des Sollzustands kommen aus `permissions` der
      Rolle (`SPEC-308` Nr. 1 a), `SPEC-253` Nr. 10 a)), nicht aus einer Funktion der Komposition.
- [x] Eine Anlage mit verlorener Antwort erkennt der nächste Versuch über den Eigentumsnachweis als eigene (`SPEC-365`)
      statt mit `SCOPE_VIOLATION` in Quarantäne; Fall mit verlorener Antwort; `make durchstich`, `make
      durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
| `open-iam-api` · `IdentityDirectory.kt` | neu | Vertrag im Umfang des Sollzustands: Zustand, Grund, Personen |
| `open-iam-api` · `Provisioning.kt` | update | `correlationId` in `changed`; `creation`, `marker`, `recordCreation`; `matchValue` nullbar |
| `blf-api` · `Persistence.kt`; `blf-persistence-postgresql` · `PostgresStores.kt` | update | `RelationStore.bySource` |
| `open-iam-access` · `AssignmentGate.kt` | update | reicht die `correlationId` an `changed` |
| `harness/README.md` | update | Zeile von `make durchstich-keycloak` |
| `open-iam-identity`, `open-iam-domain` · Lebenszyklus | neu, update | `RecordIdentityDirectory`; der Datensatz führt `reason` |
| `open-iam-provisioning` · `DesiredStateRecorder.kt` | update | Ableitung nach Zustand und Grund, Felder des Auftrags, `permissions` |
| `open-iam-provisioning` · `ProvisioningOrder.kt`, `OrderStateMachine.kt` | update | neue Felder, `everManaged`, Wartezeit im Fenster |
| `open-iam-provisioning` · `Accounts.kt` | neu | `account`, `account_of`, `AccountCreation` lesen und schreiben |
| `open-iam-provisioning` · `OrderProcessor.kt` | update | Kennung aus `account`, Eigentumsnachweis, Auftrag ohne Abgleichswert |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | update | Kennzeichen als Benutzerattribut |
| Referenzanwendung · Schema, Komposition, Realm, Tests | update | Tabellen, Verdrahtung, User Profile, `permissions` der Rolle |
| Tests der berührten Module | update, neu | Fälle je Zusage; `FakeTarget` mit verzögerter Sichtbarkeit und Kennzeichen |

**Plan (Schritt 4), je Liefer-Punkt.** Reihenfolge: Punkt 2 (Konto), Punkt 1 (Sollzustand, M-6), Punkt 3
(Eigentumsnachweis); Punkt 2 zuerst, weil Punkt 1 und 3 die Kennung des Kontos lesen.

1. **Sollzustand** (`SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2 und 3, `SPEC-340` Nr. 7 d), `SPEC-451`).
   - `IdentityDirectory.lifecycle` liefert Zustand und Grund; `DesiredStateRecorder` leitet ab: `PLANNED` kein Auftrag;
     `ACTIVE` `ACTIVE` mit `E`; `DISABLED` mit `LEFT` `DISABLED` ohne Zuordnung, mit `TEMPORARY_ABSENCE` oder
     `SECURITY_HOLD` `DISABLED` mit `E`; `DELETED` `DISABLED` ohne Zuordnung (das Löschen kennt kein Connector, siehe
     unten). Ein Ziel ohne Paar erhält keinen Auftrag, der anlegt, wenn die Identität nicht `ACTIVE` ist; ein Auftrag
     mit Sollzustand `DISABLED` legt nichts an und endet ohne Konto `VERIFIED` (`needsAccount` verlangt `ACTIVE`).
   - Ohne Wert des Abgleichsmerkmals entsteht der Auftrag (`matchValue` nullbar). Mit Sollzustand `ACTIVE` führt er
     allein die Entzüge aus, die er verlangt, und endet `MAPPING_VIOLATION` (derselbe Weg wie die verbotene Zuordnung,
     anderer `reasonCode`); `DISABLED` läuft ohne das Feld.
   - Der Auftrag trägt `bindingId` (`TargetAccess.bindingId` der Bindung), `subjectTypeId`, `subjectPersonIds`
     (`IdentityDirectory.personIds`), `causes` (die der Meldung) und die `correlationId` der Mutation: `changed` bekommt
     sie als Parameter (die `AssignmentGate` hat sie im Kontext).
   - **M-6.** Ein gesendeter schreibender Aufruf gilt als unbekannt, bis das Lesen ihn klärt (`SPEC-451` Nr. 3); bei
     verzögerter Sichtbarkeit klärt eine Abweichung ihn nicht, solange das Fenster läuft. Die Bindung nennt
     `visibilityWindow` (`SPEC-161`, ohne Angabe: sofort sichtbar); der Auftrag trägt `visibleUntil` ab dem schreibenden
     Aufruf; innerhalb des Fensters liest er erneut, ohne `apply` und ohne Versuch (`RECONCILING` nach `RECONCILING`);
     ein überholter Auftrag geht erst nach der Klärung nach `DISCARDED`, der jüngere beginnt danach. Fall: Zuweisung,
     Ende, Ziel zeigt die Zuweisung nach 60 s; unter dem Bruch gilt der entziehende Auftrag ohne Aufruf als verifiziert,
     und die Rolle bleibt.
2. **Konto** (`SPEC-253` Nr. 10, `SPEC-451` Nr. 4, `SPEC-308` Nr. 1 a)).
   - Objekt `account` (`targetId`, `externalId`, `state`, `serviceAccount`, `stableId`) mit Relation `account_of`, in
     der Transaktion von `VERIFIED` angelegt, wenn das Zielobjekt verwaltet ist (Kennung der Anlage, `SPEC-253` Nr. 10
     c)), und nachgeführt (`state` aus `Verification.state`). Kennung `account` aus `(targetId, identityId)`: höchstens
     ein Konto. `TargetPair.everManaged` wird in derselben Transaktion wahr. Die externe Kennung für den nächsten
     Versuch liest der Auftrag aus `account`, nicht aus dem Paar; das Paar führt `externalId` allein für Subjekte ohne
     `account`, und solche Subjekte gibt es hier nicht.
   - `permissions` der Rolle ersetzt `RolePermissions`: das Objekt `role` trägt `permissions` als JSON-Array in einem
     `TEXT`-Attribut (die Form der Spalte `json` aus `SPEC-254`; `TypedValue` führt keinen `LIST`-Typ, siehe unten).
3. **Eigentumsnachweis** (`SPEC-365` Nr. 2 b), Nr. 3 c)).
   - Das Kennzeichen: Der Connector wählt es (128 Bit), meldet es mit `recordCreation` vor dem Senden; das Framework
     speichert `AccountCreation(targetId, objectId, marker)` in eigener Transaktion und gibt es dem Auftrag je Versuch
     in `TargetObject.creation` zurück. Der Connector schreibt es mit der Anlage in das Feld `ownershipMarker` der
     Abbildung und meldet es beim Lesen in `ObservedObject.marker`. Findet ein Versuch ein Objekt über das
     Abgleichsmerkmal, dessen Kennzeichen dem gespeicherten gleicht, ist es verwaltet; er führt es mit seiner Kennung
     weiter. Ein anderes Kennzeichen oder keines bleibt `SCOPE_VIOLATION`; Übereinstimmung des Abgleichsmerkmals ist nie
     ein Nachweis. Dasselbe gilt für `ALREADY_PRESENT`.
   - Keycloak: Benutzerattribut, im User Profile des Realms deklariert (Betreiberpflicht, `SPEC-365` Nr. 3).

**Mutationen (Schritt 5), je Zusage.** Jeder Bruch lief in einer Wegwerfkopie des Stands `54d72a3`, im Modul allein
(`:open-iam-provisioning:test`, `:open-iam-connector-keycloak:test`, `:open-iam-identity:test`); jeder genannte Fall war
unter dem Bruch rot, danach setzte der Lauf die Kopie zurück. `54d72a3` lief vor dem Rebase auf `ebea43c`; sein
Nachfolger auf dem Hauptzweig ist `8c48f70`, und zwischen den Basen `8da65af` und `ebea43c` änderte sich unter `iam/`
keine Datei. Die Nummern sind die der Läufe.

- **Punkt 1, Zustand und Grund.**
  - M1: `DISABLED` und `DELETED` ergeben `ACTIVE`; rot: `SollzustandTest` · `eine Identität in DISABLED mit LEFT
    deaktiviert …`, `bei SECURITY_HOLD …`, `bei TEMPORARY_ABSENCE …`, `eine gelöschte Identität …`, `die Rückkehr nach
    ACTIVE …`.
  - M2: `LEFT` behält die Zuordnungen; rot: `… DISABLED mit LEFT deaktiviert das Konto und entzieht die Zuordnungen`.
  - M3: jeder Grund entzieht die Zuordnungen; rot: `bei SECURITY_HOLD …` und `bei TEMPORARY_ABSENCE …`.
  - M32: `DELETED` behält die Zuordnungen; rot: `eine gelöschte Identität ergibt DISABLED ohne Zuordnung …`.
  - M4: `PLANNED` ergibt einen Auftrag; rot: `für eine Identität in PLANNED entsteht kein Auftrag und kein Paar`.
  - M5: Kontobedarf ohne den Sollzustand `ACTIVE`; rot: `eine Identität, die nicht ACTIVE ist, bekommt … keinen
    anlegenden Auftrag`, `ein Auftrag mit Sollzustand DISABLED legt nichts an …`.
  - M33: Identität ohne Datensatz wird übersprungen; rot: `eine Identität ohne Datensatz des Lebenszyklus bricht die
    Meldung ab …`.
  - M28: `reason` des Datensatzes nicht gelesen; rot: `RecordIdentityDirectoryTest` · `Zustand und Grund kommen aus dem
    Datensatz`.
- **Punkt 1, Abgleichsmerkmal ohne Wert.**
  - M6: kein Auftrag ohne Wert (Stand vor dem Slice); rot: `ohne Wert des Abgleichsmerkmals …`, `ohne Abgleichswert
    führt …`, `… läuft ein Auftrag mit DISABLED …`.
  - M7: kein `MAPPING_VIOLATION` mit Sollzustand `ACTIVE`; rot: `ohne Abgleichswert führt ein Auftrag mit ACTIVE allein
    die Entzüge aus und endet MAPPING_VIOLATION`.
- **Punkt 1, Felder des Auftrags.**
  - M8, M10, M11, M12: `causes` fremd, `bindingId` die Zielkennung, `subjectPersonIds` leer, `subjectTypeId` falsch;
    rot: `der Auftrag trägt causes, bindingId, subjectTypeId, subjectPersonIds und die correlationId der Meldung`.
  - M9: neue statt übernommene `correlationId`; rot: dieser Fall und `jede Meldung gibt dem Auftrag die correlationId
    ihrer Änderung`.
- **Punkt 1, M-6 (unbekannter Ausgang bei verzögerter Sichtbarkeit).**
  - M13: `waitsForVisibility` ist immer falsch; rot: `bei verzögerter Sichtbarkeit gilt der entziehende Auftrag … nicht
    als verifiziert`, `im Sichtbarkeitsfenster liest ein Auftrag ohne erneutes apply …`.
  - M14: ein überholter Auftrag geht ohne Klärung nach `DISCARDED`; rot: `bei verzögerter Sichtbarkeit gilt der
    entziehende Auftrag … nicht als verifiziert` (die Rolle bleibt, der jüngere ruft nichts).
  - M15: `mismatch` kennt das Fenster nicht; rot: beide Fälle zum Fenster.
- **Punkt 2, Konto.**
  - M16: `VERIFIED` schreibt kein Konto; rot: `KontoTest` · `mit VERIFIED entsteht das Konto mit der Relation
    account_of, vorher nicht`, `höchstens ein Konto …`, `ProvisioningTest` · erster Fall.
  - M17: `everManaged` bleibt falsch; rot: `Zuweisung legt Konto und Recht an …`, `mit VERIFIED entsteht das Konto …`.
  - M18: die Kennung kommt nicht aus `account`; rot: jeder Fall mit verwaltetem Konto (`managed()`), etwa `ein späterer
    Auftrag liest die Kennung aus dem Konto …`.
  - M29: `Verification.state` fehlt, der `state` des Kontos folgt nicht; rot: `eine Identität in DISABLED mit LEFT
    deaktiviert das Konto …` (`account.state` `DISABLED`).
  - M19: `permissions` der Rolle werden nicht gelesen; rot: `KontoTest` · `die Zuordnungen kommen aus permissions der
    Rolle` und alle Fälle mit Zuweisung.
- **Punkt 3, Eigentumsnachweis.**
  - M20: das Kennzeichen zählt nicht; rot: `EigentumsnachweisTest` · `eine Anlage mit verlorener Antwort erkennt der
    nächste Versuch als eigene`.
  - M21: jedes gefundene Objekt ist verwaltet; rot: `… anderem Kennzeichen … nicht verwaltet`, `ohne gemeldetes
    Kennzeichen …`, `ein vorhandener, nicht verwalteter Benutzer …`.
  - M22: der Nachweis wird nicht gespeichert; rot: `eine Anlage mit verlorener Antwort erkennt der nächste Versuch als
    eigene`.
  - M23: `ALREADY_PRESENT` endet immer `SCOPE_VIOLATION`; rot: `meldet das Ziel bereits erreicht, führt der Nachweis den
    Auftrag weiter …`.
  - M24: ein anderer Nachweis ersetzt den gespeicherten; rot: `der Nachweis der Anlage bleibt je Paar, ein anderer wird
    nie ersetzt`.
  - M25: `recordCreation` nach `beforeWrite`; rot: `KeycloakTargetOwnershipTest` · `die Anlage meldet ein Kennzeichen
    mit 128 Bit vor dem Senden …`.
  - M26: das Attribut fehlt im Rumpf der Anlage; rot: dieser Fall und `mit gespeichertem Nachweis schreibt die Anlage
    dasselbe Kennzeichen …`.
  - M27: `observe` meldet das Kennzeichen nicht; rot: `das Lesen meldet das Kennzeichen des gefundenen Benutzers`, `ein
    Benutzer ohne das Attribut …`.

**Benannt statt gebaut** (was `spec/` nicht oder anders festlegt, ohne dass dieser Slice es ändert):

- `TypedValue` und `AttributeType` führen keinen `LIST`-Typ (`SPEC-254`); `permissions` steht als JSON-Text. Offen für
  den Architect.
- `DELETED` ergibt `DISABLED`: Der Port hat kein `accountDelete` und der Connector kein Löschen (`SPEC-225` Nr. 2 und
  Nr. 4, `SPEC-450` Nr. 3); ein Löschauftrag und die Entfernung des `account` (`SPEC-225` Nr. 6) bleiben aus.
- Der Port hat kein `checkMapping` mit `delayedVisibility`; die Bindung nennt `visibilityWindow` statt des Connectors.
- `AccountCreation` führt `grant`, `deliveredId` und `stableId` nicht; die gelieferte Kennung steht weiter am Auftrag
  (`SPEC-365` Nr. 3 a)). Der Satz entfällt nicht mit dem Konto: Der `RecordStore` hat kein Löschen.
- `account.activationPending` (nur Active Directory) und `serviceAccount` aus dem Lesen fehlen; `serviceAccount` ist
  `false`.
- Das Sichtbarkeitsfenster beginnt am Ende von `apply`, nicht mit der Antwort jedes schreibenden Aufrufs (`SPEC-138` Nr.
  5); das Lesen im Fenster folgt dem festen Abstand `backoff(1)`, nicht dem wachsenden Backoff.
- `CreationProof` führt allein `marker`, nicht `grant` und `preselectedId` (`SPEC-450` Nr. 2); `ownershipMarker = NONE`
  und `checkMapping` fehlen: Ein Keycloak-Ziel ohne das Feld legt zur Laufzeit nichts an (`MAPPING_VIOLATION`) statt
  beim Vorlegen abgewiesen zu werden (`CONNECTOR_CONFIGURATION_INVALID`).
- Der Keycloak-Connector sucht ohne `matchValue` und ohne Kennung nicht, er endet mit `MAPPING_VIOLATION`, auch bei
  Sollzustand `DISABLED`; `SPEC-340` Nr. 7 d) verlangt dort einen Lauf ohne das Feld.
- Kein Konto entsteht oder ändert sich bei `VERIFIED` ohne Zielobjekt; ein verschwundenes Konto (`SPEC-450` Nr. 2 g))
  und das Entfernen von `account` (`SPEC-225` Nr. 6) sind nicht gebaut.
- Das Schema `durchstich.sql` ist von Hand geschrieben, `ever_managed` und die neuen Spalten haben keine Migration
  (`SPEC-282`).
- Die Ausnahme `AUS-005` in `tools/repo/solid/ausnahmen.txt` (Komplexität von `OrderProcessor.kt`) deckt nach dem
  Zuschnitt von `run()` keinen Befund mehr; ihr Eintrag bleibt für `slice-064`.

**Nachtrag nach dem Review (`docs/reviews/2026-12-02-slice-060.md`), Plan vor dem Code.**

- F-1, F-11: Ein Fehler beim Schreiben des Kontos hebt die Transaktion von `VERIFIED` auf. Fall: `KontoTest` ·
  `scheitert das Schreiben des Kontos …` (der Speicher wirft beim Anlegen des Kontos). Grenze, benannt: Die Ausnahme
  verlässt `process` und `runDue`; der Auftrag bleibt `IN_PROGRESS` und läuft nach der Lease erneut, bei
  `outcomeUnknown` ohne Zählung einer lesenden Wiederholung; ein dauerhafter Fehler dort endet nie in der Quarantäne.
- F-2: Zeigt das Lesen nach der Anlage dieses Auftrags (die Kennung kam mit `recordDelivered`) das Kennzeichen nicht,
  endet der Auftrag `QUARANTINED` mit `TARGET_DEFINITION_MISSING` (`SPEC-365` Nr. 3 c)). Fall: `EigentumsnachweisTest` ·
  `zeigt das Lesen nach der Anlage das Kennzeichen nicht …` (das Doppel verwirft das Attribut). Gegen den Test-Realm
  gibt es keinen Fall: Er deklariert das Attribut, ein Realm ohne bräuchte eine zweite Instanz.
- F-3: `subjectPersonIds` hält die Person der Identität, bei `PERSON` sie selbst, bei einer Dienstidentität das Ziel von
  `identity_responsible`, nie leer (`SPEC-348` Nr. 5). `RelationStore.bySource` liest die Relation; das Schema führt
  `rel_identity_responsible`. Fälle: `RecordIdentityDirectoryTest`, `SollzustandTest` · `die Person im Auftrag …`,
  `ProvisionierungsspeicherTest` · `bySource …`.
- F-7: `visibilityWait` liest nie hinter dem Ende des Fensters. Fall: `OrderStateMachineTest` · `der nächste Lauf im
  Sichtbarkeitsfenster …`.

Mutationen, Wegwerfkopie des Stands vor dem Rebase (M41 bis M43 `d262252`, M44 bis M46 `9e7e7fc`); auf `main` sind das
`cbdce24` und `18c8b67`. Jeder genannte Fall war rot:
  - M41: das Konto in einer zweiten Transaktion nach dem Übergang; rot: `scheitert das Schreiben des Kontos …` (F-1).
  - M42: die Prüfung des Kennzeichens nach der Anlage entfällt; rot: `zeigt das Lesen nach der Anlage das Kennzeichen
    nicht …` (F-2).
  - M43: `visibilityWait` ohne `minOf` mit dem Ende des Fensters; rot: `der nächste Lauf im Sichtbarkeitsfenster …`
    (F-7).
  - M44: `personIds` ignoriert `identity_responsible`; rot: `die Person einer Dienstidentität …` (F-3).
  - M45: `personIds` liefert leer; rot: drei Fälle von `RecordIdentityDirectoryTest` zu `personIds`.
  - M46: der Auftrag trägt `emptyList()`; rot: `die Person im Auftrag …` und `der Auftrag trägt causes …`.

**Nachtrag nach der Verifikation (`docs/reviews/2026-12-02-slice-060-verifikation.md`).**

- V-3: Fall `KontoTest` · `je Ziel ein Konto, die Kennung des einen Ziels gilt nicht für das andere`: Eine Identität,
  zwei Ziele; je Ziel ein Konto mit der Kennung seines Ziels.
- V-4: Fall `EigentumsnachweisTest` · `ein späterer Auftrag zu einem bestehenden Konto prüft das Kennzeichen nicht …`:
  `SPEC-365` Nr. 3 c) verlangt das Kennzeichen nach einer beantworteten Anlage; ein späterer Auftrag zu einem Konto,
  dessen Kennzeichen im Ziel wechselt, wird `VERIFIED`.
- V-6: `RelationStore.bySource` führt wie `byTarget` den Cursor `after?` der Signatur in der Spezifikation nicht; der
  Weg liest höchstens eine Verantwortliche und höchstens `MAX_ASSIGNMENTS` Zuweisungen mit `limit`, kein Blättern. Offen
  für den Architect: `after?` angleichen oder streichen. Die Dateitabelle oben führt die geänderten Dateien.
- V-8, benannt: Der Fall „Identität in `DISABLED`, deren Konto deaktiviert wird“ läuft gegen das Doppel des Ziels, nicht
  gegen Keycloak; `open-iam-identity` führt keinen Übergang aus `ACTIVE`, den ein Durchstich auslösen könnte.

Mutationen, Wegwerfkopie des Stands `17d123f` (vor dem Push; derselbe Inhalt wie sein Nachfolger auf `main`), jeder Fall
rot:
  - M51: die Kennung des Kontos ohne `targetId`; rot: `je Ziel ein Konto …` (V-3).
  - M52: die Prüfung des Kennzeichens ohne die Bedingung, dass der Auftrag die Kennung selbst erhielt; rot: `ein
    späterer Auftrag zu einem bestehenden Konto …` (V-4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md` in
`done/`), und `slice-054` liegt in `done/`; beide ändern `OrderProcessor.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `account` verlangt mehr als die Felder, die der Weg liest;
  DoD Punkt 2 geht dann in einen eigenen Slice, Punkt 1 liefert der Slice trotzdem.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt `IdentityDirectory` anders fest.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten und im Slice geschlossen: F-1 (M41), F-7 (M43), V-3 (M51) und V-4 (M52) hatten keinen Fall
  und haben ihn jetzt. Offen bleibt F-8 (`readable &&` in `mismatch`, N-10 grün; die Spezifikation legt das Verhalten
  nicht fest): Träger offen, Frage an w1 (Architect). V-5 (O4, O6, O7) ist folgenlos oder gleichwertig und trägt
  keinen Fall.
- Eine andere Ausnahme als `TransactionFailed` beim Schreiben des Kontos verlässt `process` und `runDue`, der Auftrag
  bleibt `IN_PROGRESS` und läuft nach der Lease erneut; bei `outcomeUnknown` zählt keine lesende Wiederholung, ein
  dauerhafter Fehler endet nie in der Quarantäne (F-11) — **Ausgang:** weiter offen, benannte Grenze (§3, Nachtrag);
  Träger offen, Frage an w1 (Architect); `ProvisioningWorker` fängt die Ausnahme nicht.
- Der Fall „Identität in `DISABLED`, deren Konto deaktiviert wird“ läuft gegen das Doppel, nicht gegen Keycloak (V-8);
  `open-iam-identity` führt keinen Übergang aus `ACTIVE`, den ein Durchstich auslösen könnte — **Ausgang:** weiter
  offen, benannte Grenze; Träger Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (`open-iam-identity`).
- Der Weg einer Dienstidentität durch das Schema (`identity_responsible` bis `subjectPersonIds`) läuft im Durchstich
  nicht; allein `bySource` ist gegen PostgreSQL belegt (`ProvisionierungsspeicherTest`) — **Ausgang:** weiter offen,
  benannte Grenze; Träger Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md).
- Der Test-Realm deklariert `openiam_owner`; ein Realm ohne das Attribut ist gegen Keycloak nicht gefahren, F-2 hält
  allein der Fall gegen das Doppel (F-10) — **Ausgang:** weiter offen, benannte Grenze; Träger offen, Frage an w1
  (Architect).
- `ProvisionierungsspeicherTest` liegt im Quellsatz `durchstich` und läuft allein unter `make durchstich`, nicht unter
  `make test` oder `make gates` — **Ausgang:** weiter offen, permanent nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); die Verifikation fuhr `make
  durchstich` (4 Fälle), die Pflichtläufe an der Closure halten es.
- `durchstich.sql` ist von Hand geschrieben, `ever_managed` und die neuen Spalten haben keine Migration; ein vorhandener
  Bestand scheitert laut beim ersten Auftrag (F-13) — **Ausgang:** weiter offen; Träger Zeile `wave-003-persistenz` der
  [Roadmap](../in-progress/roadmap.md) (Schemadatei, `SPEC-282`).
- `AUS-005` deckt nach dem Umbau von `run()` keinen Befund mehr und deckt `OrderProcessor.kt` ohne Obergrenze (F-9,
  `BEO-ALL/ausnahme-deckt-mehr-als-ihren-befund`) — **Ausgang:** weiter offen, Träger
  [slice-064](../in-progress/slice-064-bestand-unter-die-solid-schwellen.md) (Frist 2027-03-31).
- Grenzen des Reviews ohne eigenen Träger: F-12 (Lease zwischen `recordCreation` und Senden; höchstens ein Nachweis ohne
  Objekt), F-14 (`account` mit fremder `external_id` gälte als verwaltet, `MANAGED_TYPE_WRITE_REJECTED` nirgends gebaut;
  Wächter-Rand), F-15 (`permissions` und `MAX_ASSIGNMENTS` werfen in der Transaktion, fail-closed) — **Ausgang:** weiter
  offen, im Review benannt; F-14 Träger Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md), F-12 und F-15
  Träger offen, Frage an w1 (Architect).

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

- **Was hat funktioniert:** Bau (w3), Review (w1) und Verifikation (w2) liefen auf drei Maschinen. Die Mutationsproben
  des Reviews (N-1, N-8, N-10 grün) fanden F-1 und F-7, die des Verifiers (O1 bis O8, fünf grün) V-3 und V-4; alle vier
  haben ihren Fall, rot unter M41, M43, M51, M52. Plan §3 ordnet jeder Zusage Fall und Mutation zu (M1 bis M52). Auf
  `720b3eb` sind die drei Liefer-Punkte, `make gates` und die drei Durchstich-Targets (je Exit 0) bestätigt; nach V-3
  und V-4 grün mit Stempel `8f9ad83`. Zwei Spec-Lücken schloss der Architect noch im Lauf (F-5, F-6).
- **Was ging anders als geplant:**
  - Rückspringen 5→4: Die Lücke „PrincipalLink fehlt“ trug als Grund für leere `subjectPersonIds` nicht; die
    Spezifikation legt `personIds` fest (`SPEC-348` Nr. 5, nie leer), F-3 ist behoben (M44 bis M46).
  - F-1 (MEDIUM): Das Konto in einer zweiten Transaktion nach dem Übergang ließ alle Fälle grün; jetzt ein Fall zur
    Atomarität (M41). F-2 (MEDIUM): Das Kennzeichen nach der Anlage wurde nie geprüft, weder gebaut noch benannt; jetzt
    `TARGET_DEFINITION_MISSING` (M42). F-7 (LOW): `visibilityWait` ohne Fall zum Ende des Fensters (M43).
  - V-1 (MEDIUM): Die Zeile R-6 nannte zwei Teile, `recordCreation` und `lockShared`; §1 sagte „löst R-6 auf“, §3
    benannte `lockShared` nicht. Die Closure teilt: R-6 aufgelöst, R-6b bei `wave-006-adapter`.
  - V-2 / F-4 (MEDIUM): CO-008 war im Slice nicht angefasst; die Zeilen stehen mit dieser Closure (R-36 bis R-42).
  - V-6: Die Dateitabelle in §3 nannte `Persistence.kt`, `PostgresStores.kt` und `AssignmentGate.kt` nicht; nachgezogen.
    `RelationStore.bySource` führt den Cursor `after?` der Signatur nicht (wie `byTarget`); Frage an w1.
- **Berichte:** [Review](../../../reviews/2026-12-02-slice-060.md),
  [Verifikation](../../../reviews/2026-12-02-slice-060-verifikation.md). Die Closure ist von einem Planner
  geschrieben, der seine eigene Notiz nicht reviewt; ein anderer Kontext hat sie nicht gelesen.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Die Mutationsprobe
  des Bauers läuft je Bestandteil einer Kennung und je Bedingung einer Zusage, nicht nur je Zeile der Tabelle: Die
  Kennung des Kontos ohne `targetId` (V-3) und die Bedingung „der Auftrag erhielt die Kennung selbst“ (V-4) hatten keine
  Zeile in §3 und blieben auch nach dem Review grün. Dazu: Wer eine Zeile von CO-008 „auflöst“, liest sie Teil für Teil
  gegen den Code (V-1), und eine gebaute Abweichung bekommt ihre Zeile im selben Slice, nicht erst nach dem Review
  (F-4). **Benannte Spec-Lücken:** `TargetObject.matchValue` nullbar gegen `SPEC-450` Nr. 2 (R-42, Träger `slice-108`,
  dessen §2 den Punkt noch nicht führt); `RelationStore.bySource` ohne `after?`; F-8 (`mismatch` bei nicht lesbarem
  Istzustand). Geschlossen im Lauf: F-5 (Facetten von `IdentityDirectory`) und F-6 (`changed` mit `correlationId`). Es
  wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-060.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-1, F-7, V-3, V-4; F-8 benannt)
  - `BEO-ALL/auslassung-ohne-benennung` (F-2 Kennzeichen, V-1 `lockShared`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-4, V-2: Abweichungen ohne CO-008-Zeile und ohne Träger)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-6)
  - `BEO-ALL/zugesagte-handlung-ohne-port` (F-5, `IdentityDirectory`)
  - Keine Klasse trifft: `dod-sagt-ungebautes-zu` (die drei Liefer-Punkte sind gehalten; die Reste stehen in CO-008).
    Alle fünf Klassen stehen schon auf `verkörpert`; kein Eintrag erreicht neu die Schwelle von 3.
- **Folge-Slices:** Kein neuer Slice. Träger:
  [slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md) (R-41),
  [slice-108](../done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (R-42),
  [slice-064](../in-progress/slice-064-bestand-unter-die-solid-schwellen.md) (`AUS-005`). Zeilen der
  [Roadmap](../in-progress/roadmap.md) ohne Slice: `wave-002-ports` (R-36, R-38), `wave-003-persistenz` (Migration),
  `wave-005-iam` (R-37, R-38, R-40, V-8, F-14), `wave-006-adapter` (R-6b `lockShared`, R-39). Ohne Träger, Frage an
  w1: F-8, F-11, F-12, F-15, Realm ohne Attribut, `bySource` mit `after?`.
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) sind R-4, R-5, R-8, R-28
  und R-29 aufgelöst, R-6 geteilt (aufgelöst; Rest R-6b); neu R-36 bis R-42. Die Reste von R-4, R-8 und R-28 stehen
  als R-37, R-39 und R-36.
- **Validation:** nicht nötig; der Slice ist interne Wartung der Provisionierung, ein End-Nutzer-Wert entsteht mit
  `wave-005-iam`.
- **Risiken aus §6:** alle neun mit Ausgang (siehe §6): eingetreten und geschlossen (Fälle ohne Bruch-Probe); acht
  weiter offen als benannte Grenze oder mit Träger.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-064`, `slice-108` und
  `slice-113` liegen als Dateien in `open/`; die übrigen Träger sind Zeilen der Roadmap. Register: die fünf
  Verzeichnisse oben tragen je `evidence/slice-060.md`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
