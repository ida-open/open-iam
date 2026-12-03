# Slice slice-125: Eigentumsnachweis bei vorhandenem `account`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** `wave-005-iam` (die Roadmap führt ihn dort als Träger; der Slice gehört keiner geöffneten Welle).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) (Eigentumsnachweis).
Herkunft: Bedrohung F-14 aus Review und Verifikation von
[slice-060](../done/slice-060-konto-und-sollzustand-der-provisionierung.md), Grenzen in
[slice-114](../done/slice-114-nacharbeit-zu-konto-und-sollzustand.md) §3 und §6.

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 c) · `SPEC-365` Nr. 3 d) · `SPEC-451` Nr. 4 · `SPEC-450` Nr. 2 g) ·
`SPEC-363` Nr. 3 und Nr. 7 · `SPEC-364` Nr. 2 a) · `SPEC-365` Nr. 2 d) · `SPEC-125` i) (1) · `SPEC-225` Nr. 1 ·
`SPEC-123` g) — festgelegt (Architect);
`SPEC-253` Nr. 10 d) (`MANAGED_TYPE_WRITE_REJECTED`) · `SPEC-138` Nr. 8 — gelesen, nicht geändert.
Grenze der Bedrohung: `ARC-095` (Eigentumsnachweis) und `ARC-049` (Provisionierungs-Port).
**Bedrohung:** `THR-085` im Bedrohungsregister der Spezifikation; Pflichtfall `SEC-103`.

**Verantwortlich:** w2 (Claude Code), Zweig slice-125

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Auftrag führt kein `account` als verwaltet, das das System nicht angelegt hat und nicht nachweist.
Bedrohung, im Wortlaut: *Ein `account`-Objekt mit einer fremden `external_id` — geschrieben von einem Weg, der `account`
schreiben darf — würde der Auftrag als verwaltet führen; er läse, deaktivierte oder entzöge dann ein Konto, das dem
System nicht gehört.* Gebaut wird Weg 2 (Wahl und Lesart unten); Weg 1 ist kein Gegenstand dieses Slice:

1. `MANAGED_TYPE_WRITE_REJECTED` (`SPEC-253` Nr. 10 d)): Ein Weg schreibt kein Objekt der verwalteten Typen `account`
   und `account_of`; oder
2. der Fund über `EXTERNAL_ID` zählt nur mit `account_of` zu einer Identität des Mandanten und dem Kennzeichen des
   Paars, nicht schon mit `everManaged`.

**Wahl (Architect): Weg 2.** *Lesart von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k):* Der
Satz nennt drei Nachweise des Eigentums — die gelieferte Kennung, die vorab gewählte Kennung, das Kennzeichen am
Objekt. Dass die Übereinstimmung der Daten nie einer ist, sagt allein `SPEC-365` Nr. 3, nicht das Lastenheft. Ein
Objekt `account` ist keiner der drei; es spiegelt, was das Paar festhält. Die Festlegung präzisiert k) so (Lesart der
Spezifikation, kein Zitat des Lastenhefts) und widerspricht ihm nicht: Sie zählt das `account` nirgends mehr als
Quelle der Kennung. Weg 1 ist keine Lesart von k), sondern eine Zugriffsregel des Typs, die allein in `SPEC-253` Nr.
10 d) steht, und dort nicht zur Wahl: Ein Weg, der `account` schreibt, verletzt die Spezifikation. Weg 1 ist die erste
Linie, Weg 2 die zweite, die auch hält, wenn die erste einen fremden Stand hinterlässt. Begriff: Das „Kennzeichen des
Paars“ des Weges 2 heißt in der Festlegung **Kennung des Paars** (`TargetPair.externalId`, `stableId`); das
„Kennzeichen“ am Objekt aus k) (`ownershipMarker`) ist etwas anderes und bleibt dem Nachweis der Anlage.

**Festlegung (Spezifikation, Architect):**

- `SPEC-365` Nr. 3 d): Das `account` ist kein Nachweis. **Geltend** ist es bei `everManaged`, `account_of` auf die
  Identität des Paars und gleicher `externalId` und `stableId` wie das Paar; jede Bedingung entscheidet für sich. Jeder
  Leser der Kennung liest die des Paars: der Auftrag, Verschwundensein (`SPEC-450` Nr. 2 g)), Bestandsaufnahme
  (`SPEC-363` Nr. 3 und Nr. 7), Erstübernahme (`SPEC-365` Nr. 2 d)), Ablösen (`SPEC-364` Nr. 2 a)). Ein `account`, das
  nicht geltend ist, bleibt unbeachtet.
- `SPEC-451` Nr. 4: `externalId` und `stableId` des Paars bleiben die Quelle und werden mit jedem `VERIFIED`
  nachgeführt, das ein anderes Zielobjekt verifiziert; das `account` spiegelt sie. Ein Paar mit `everManaged` und ohne
  Kennung (Stand vor diesem Slice) führt keine; einen Bestand gibt es nicht, ein Übergang entfällt.
- `SPEC-253` Nr. 10 c): Die Komponente sucht das `account` unter einer aus Ziel und Identität abgeleiteten Kennung und
  **ersetzt** es, wenn es nicht geltend ist: alle Attribute nach Nr. 10 b) aus Verifikation und Paar, `account_of` auf
  die Identität, Paar `everManaged`; Erweiterungsattribute bleiben. Dieselbe Transaktion erfasst `DRIFT_REPORTED` mit
  `ACCOUNT_REPLACED`. Scheitert sie, bleibt der Auftrag in `RECONCILING`; lesende Wiederholungen, danach `QUARANTINED`
  mit `RETRIES_EXHAUSTED`.

**Bedrohung `THR-085`, Ausgang je Linie.** Stufe `Hoch` (gleiche Folge wie `THR-059`: Entzug und Deaktivierung am
fremden Konto). Herstellbarer Aufbau und Gegenprobe: `SEC-103`.

- **Zweite Linie — gemindert, mit diesem Slice:** `SEC-103` (b) bis (g) und (j); (h) und (i) sind die Gegenproben.
  „Gemindert“ gilt erst, wenn die Fälle laufen und je Bedingung eine Mutation sie rot färbt (DoD 1 und 2).
- **Erste Linie — offen, Träger Roadmap:** `MANAGED_TYPE_WRITE_REJECTED` an den Objekt- und Relationsports
  (`blf-engine`) ist nirgends gebaut. Träger: die Zeile `wave-003-persistenz` (Wächter, Fall `SEC-103` (a) im Modul)
  und die Zeile `wave-007-kompositionen` (Fall in den Kompositionen); Trigger: Start der Welle. Bis dahin sagt das
  Register die erste Linie als Festlegung, nicht als Wirkung.

Gebaut ist heute allein die Prüfung auf `everManaged` (`Accounts.externalId`); sie mindert den Fund ohne verwaltetes
Paar (`slice-114`). Zwei Grenzen bleiben bis zu diesem Slice, beide heute nicht erreichbar, weil kein Weg `account`
schreibt (die Referenzanwendung gibt allein `identity` frei):

- Ein geänderter `external_id` eines `account` bei einem Paar mit `everManaged` wird befolgt; der Fund über
  `EXTERNAL_ID` gilt als verwaltet, ohne Kennzeichen.
- Nach einer Änderung des Abgleichsmerkmals legt der Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an,
  das erste bleibt aktiv und verwaist. Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account`
  nicht fest; der Zweig `existing != null` von `Accounts.verified` setzt weder `everManaged` noch `account_of`
  (`slice-114`, Fälle R-4, R-4b).

**Start-Trigger:** entfällt. Er hing an Weg 1; ein Weg, der `account` schreibt, ist ein Fehler an `SPEC-253` Nr. 10 d),
kein Zustand, auf den der Slice wartet. Die Festlegung steht in der Spezifikation; der Code folgt ihr.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Prüfung der Form von `permissions` beim Schreiben der Rolle und die Obergrenze der Zuweisungen** — eine Grenze der
  Zusage, kein Ausgang der Bedrohung; Träger bleibt die Zeile `wave-005-iam` der Roadmap, Trigger „ein Betreiber meldet
  einen blockierten Entzug“.
- **`lockShared` gemeinsamer Zielobjekte** — `wave-006-adapter` (R-6b in CO-008); eine andere Grenze.
- **`allowDelete` und das Löschen von `account`** (R-37) — Zeile `wave-005-iam`, ein eigener Gegenstand.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Schutz nach der Festlegung:** Die Festlegung steht in der Spezifikation; gebaut ist sie (Quelle der
      Kennung ist das Paar, nicht das `account`; Neuschreibung nach `SPEC-253` Nr. 10 c)). Ein Fall je Zusage und je
      Bedingung von „geltend“, je Fall eine Mutation, rot: Weglassen von `everManaged` (g), `account_of` (d),
      `externalId` (b) oder `stableId` (e) aus „geltend“ färbt je einen Fall rot, ebenso „immer neu schreiben“ (h),
      „nach der Nachführung messen“ (i) und „nie neu schreiben“. Die Bedingung „Mandant“ gibt es nicht.
- [ ] **(2) Die Grenzen und die Leser (`SEC-103` (b) bis (j)):** Ein Fall hält je Grenze, dass der Zustand nach der
      Minderung gilt: ein `account` mit fremder oder nicht bestehender Kennung führt den Auftrag nicht, auch nicht den
      Sperrauftrag (c); die Bestandsaufnahme stuft ein fremdes Konto nicht `MANAGED` ein (b); nach einer Änderung des
      Abgleichsmerkmals entsteht kein zweites Zielobjekt (f); die Gegenproben (h) und (i) bleiben grün; ein nicht
      geltendes `account` lässt das Löschen der Identität nicht zu (j).
- [x] **(3) Bedrohungsregister:** Das Register in der Spezifikation führt die Bedrohung als `THR-085` mit dem
      Pflichtfall `SEC-103` (Beleg: Zeile `THR-085` und `SEC-103` in `spec/specification.md`, `make docs-check-host`
      grün); der Kopf nennt sie.
- [ ] `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Stand des Plans: gebauter Stand des Implementers; die Zeilen folgen dem Diff.

| Datei / Komponente | Änderungs-Art | Begründung und roter Fall |
|---|---|---|
| `Accounts.kt` (`externalId`) | update | Quelle der Kennung ist `TargetPair.externalId`, nie die des `account`; roter Fall: `SEC-103` (b), (c) unter der Mutation „Kennung aus dem `account`“ |
| `Accounts.kt` (`verified`, KDoc) | update | „Geltend“ am Stand vor der Transaktion gemessen (`everManaged`, `account_of`, `externalId`, `stableId`, je Bedingung für sich); nicht geltend: Neuschreibung aller Attribute nach `SPEC-253` Nr. 10 b) (`x_`-Attribute bleiben), `account_of` auf die Identität, Paar `everManaged`; Nachführung von `externalId` und `stableId` des Paars; der KDoc-Absatz „Zwei Grenzen gelten … Trigger“ entfällt. Rote Fälle: `SEC-103` (g) ohne `everManaged`, (d) ohne `account_of`, (b) ohne `externalId`, (e) ohne `stableId`, (h) unter „immer neu schreiben“, (b) bis (g) unter „nie neu schreiben“, (i) unter „nach der Nachführung messen“ |
| `Accounts.kt` (Lesarten des Bauers) | update | Ohne `externalId` der Verifikation gilt die des Paars (`SPEC-253` Nr. 10 c)), mit `state` `DISABLED`, wenn der Sollzustand `DISABLED` ist (`SPEC-450` Nr. 2 g) (1), nur dieser Teil); trägt auch das Paar keine Kennung, schreibt `verified` nichts (Lesart von `SPEC-451` Nr. 4: ein Paar ohne Kennung führt keine); ohne Paar schreibt es nichts (Fälle). Ein geltendes `account` verliert allein `stable_id` und behält `state` ohne verifizierten Wert; alle Attribute des Paars entfallen nur beim ersetzten und beim neuen `account`. Nicht gebaut: das Entfernen des `account` bei `DELETED` (`SPEC-450` Nr. 2 g) (1)) |
| `OrderProcessor.kt`, `OrderWriter.kt` | update | Der Auftrag liest die Kennung aus dem Paar; mit dem Ersetzen erfasst dieselbe Transaktion `DRIFT_REPORTED` mit `finding` `ACCOUNT_REPLACED` (`OrderWriter.accountReplaced`; `accountRef` fehlt, kein Suchwert); `Verification.stableId` aus `ObservedObject.stableId` |
| `ProvisioningOrder.kt` (`TargetPair`, `Verification`), `schema/durchstich.sql` | update | Paar und Verifikation führen `stableId`; Tabelle `iam_target_pair`: Spalte `stable_id` neu |
| `open-iam-api` (`ObservedObject`) | update | `stableId?` nach `SPEC-450` Nr. 2, additiv mit Voreinstellung `null`; ohne sie hat das Paar keine Quelle der `stableId` |
| `blf-api` (`AuditEventDraft`), `blf-security` (`ChainedAuditWriter`), `blf-persistence-postgresql` (`PostgresAuditLog`), `schema/durchstich.sql` | update | Feld `drift` des Ereignisses (`SPEC-123` g)) trägt `ACCOUNT_REPLACED`: im kanonischen Inhalt nur, wo es nicht leer ist (`SPEC-123` Manipulationserkennung a) (2)), als Zeilen `Schlüssel=Wert` in der Spalte `drift` von `blf_audit`; roter Fall: `SecurityTest` unter der Mutation „`drift` nicht im Inhalt“ |
| `PostgresAuditLogTest` (`blf-persistence-postgresql`), `KetteMitDriftTest` und die Leser der Kette in `DurchstichTest`, `NeuberechnungTest`, `GanzerWegTest`, `Pruefung.kt` | neu / update | Der Adapter schreibt die Spalte `drift` (Gate-Fall mit JDBC-Double); die vier Stellen, die die Kette aus den Spalten von `blf_audit` nachrechnen, lesen `drift`; ein Durchstich-Fall rechnet eine Kette mit `ACCOUNT_REPLACED` nach und bricht bei geänderter Spalte; `SecurityTest` hält den Hash ohne `drift` gegen einen festen Wert |
| `schema/durchstich.sql` (`stable_id`) | update | Die Spalte kommt wie `blf_audit.drift` mit `ALTER TABLE … ADD COLUMN IF NOT EXISTS`, damit eine bestehende Tabelle sie bekommt |
| `docs/user/ziele-und-quellen.md` | keine Änderung | Tabelle der Werte von `finding`: Die Zeile `ACCOUNT_REPLACED` steht seit dem Nachtrag zu `slice-105`; die Dokumentation folgt der Spezifikation, nicht dem Bau |
| `KontoEigentumTest`, `ProvisioningFixture`, `Doubles`, `KontoTest`, `ProvisioningTest` | update | Die Fälle, die die Grenzen pinnten (R-4, R-4b, `Grenze bis MANAGED_TYPE_WRITE_REJECTED …`), sind Fälle der Minderung: `SEC-103` (b) bis (i) je Bedingung ein Fall; (h) und (i) sind die Gegenproben; das Testdouble des Ziels meldet `stableId` |
| `KeycloakDurchstichTest` | update | Das Paar führt nach `VERIFIED` die Kennung des Zielobjekts (`SPEC-451` Nr. 4) |
| `docs/reviews/<datum>-slice-125-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Benannt statt gebaut:** die Prüfung der Form von `permissions` beim Schreiben der Rolle (Zeile `wave-005-iam`).
**Leser der Kennung ohne Code im Modul (Träger: Entscheidung des Planners, siehe Bericht des Implementers):** die
Bestandsaufnahme (`SPEC-363` Nr. 3 und Nr. 7, `serviceExternalIds`), Erstübernahme und Ablösen (`SPEC-365` Nr. 2 d),
`SPEC-364` Nr. 2 a)), das Verschwundensein (`SPEC-450` Nr. 2 g)) mit `ACCOUNT_MISSING`, das Löschen der Identität
(`SPEC-125` i) (1)) und der Bestand verwalteter Konten (`SPEC-225` Nr. 1) gibt es im Repo nicht; `SEC-103` (b) und (d)
sind deshalb nur am Auftrag, (j) gar nicht gehalten. Der Sperrauftrag (c) und die Nachführung (i) laufen am Auftrag.

## 4. Trigger

**Start** (`open` → `next`): Die Spezifikation legt den Eigentumsnachweis bei einem vorhandenen `account` fest — erfüllt
(Festlegung des Architect, siehe §1). Kein anderer Slice in `in-progress/` ändert `Accounts.kt`.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Minderung verlangt einen neuen Zustand des Auftrags oder einen neuen Port.
- `in-progress` → `open` (blockiert): Die Festlegung berührt einen Lastenheft-Satz — Change Request zuerst.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Start-Trigger „ein Weg kann `account` schreiben“ — **Ausgang:** entfallen. Er hing an Weg 1, der schon in
  `SPEC-253` Nr. 10 d) steht.
- Die Festlegung des Eigentumsnachweises fehlte in der Spezifikation — **Ausgang:** entfallen, festgelegt (§1).
- **Bedrohung `THR-085`, zweite Linie** — **Ausgang:** gemindert mit diesem Slice; Beleg beim Bau: `SEC-103` (b) bis
  (g).
- **Bedrohung `THR-085`, erste Linie** (`MANAGED_TYPE_WRITE_REJECTED` an den Objekt- und Relationsports, nirgends
  gebaut) — **Ausgang:** offen, Träger die Zeilen `wave-003-persistenz` (Wächter) und `wave-007-kompositionen` (Fall in
  den Kompositionen) der Roadmap; Trigger: Start der Welle.
- **Lesarten der Spezifikation (Architect, keine Frage an den Operator):** Ein Paar mit `everManaged` zählt für den
  Sperrauftrag auch bei nicht geltendem `account` (`SPEC-225` Nr. 3), damit eine Sicherheitssperre nie an einem
  fremden Stand scheitert; das Löschen der Identität zählt jedes `account` mit (`SPEC-125` i), ein nicht geltendes
  hindert es und gibt es nie frei; „geltend“ wird nur für die Neuschreibung am Stand vor dem `VERIFIED` gemessen.
- **`LF-125-1`** — Lesart-Frage an den Operator. Wortlaut von
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates):
  „jede als hoch/kritisch eingestufte Bedrohung benötigt eine geprüfte Gegenmaßnahme oder eine ausdrückliche,
  befristete Risikoakzeptanz des Security Owners“. `THR-085` steht auf `Hoch`. **Frage:** Gehört ein Schreibzugriff
  auf den Datenspeicher (Paar und `account` zugleich beschrieben, ohne Port) zu dieser Bedrohung? Antwort „ja“: Das
  Register führt dafür „Nicht verhindert“, und es braucht eine befristete Risikoakzeptanz des Security Owners (ADR
  `Proposed`, die Annahme trifft der Operator). Antwort „nein“: Das Register nennt den Umfang ausdrücklich. Bis zur
  Antwort führt das Register den Umfang weder so noch so. — **Ausgang:** weiter offen, Träger Operator-Entscheidung
  (Trigger: Antwort des Operators); sie steht dann in der Closure-Notiz oder als Änderung des Registers. Artefakt
  außerhalb des Plans: die Zeile `wave-005-iam` der Roadmap.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Beobachtung trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
