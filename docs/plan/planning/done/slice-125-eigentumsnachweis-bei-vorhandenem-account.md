# Slice slice-125: Eigentumsnachweis bei vorhandenem `account`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle

Die [Roadmap](../in-progress/roadmap.md#nächste-wellen) führt die offenen Folgearbeiten bei `wave-005-iam`.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) (Eigentumsnachweis).
Herkunft: Bedrohung F-14 aus Review und Verifikation von
[slice-060](../done/wave-002-ports/slice-060-konto-und-sollzustand-der-provisionierung.md), Grenzen in
[slice-114](../done/wave-002-ports/slice-114-nacharbeit-zu-konto-und-sollzustand.md) §3 und §6.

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

- **Zweite Linie — gemindert am Auftrag, mit diesem Slice:** `SEC-103` (b) bis (g); (h) und (i) sind die Gegenproben.
  „Gemindert“ gilt erst, wenn die Fälle laufen und je Bedingung eine Mutation sie rot färbt (DoD 1 und 2). Die Leser
  der Kennung ohne Code im Repo (Bestandsaufnahme, Erstübernahme, Ablösen, Verschwundensein, Löschen der Identität,
  Bestand verwalteter Konten) und `SEC-103` (j) sind nicht gebaut: weiter offen, Träger je Leser in §6.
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
- **Die Leser der Kennung ohne Code im Repo und `SEC-103` (a) und (j)** — Bestandsaufnahme (`SPEC-363` Nr. 3 und
  Nr. 7), Erstübernahme und Ablösen (`SPEC-365` Nr. 2 d), `SPEC-364` Nr. 2 a)), Verschwundensein (`SPEC-450` Nr. 2 g)),
  Löschen der Identität (`SPEC-125` i)), Bestand verwalteter Konten (`SPEC-225` Nr. 1): Es gibt keinen Leser, an dem
  ein Fall hängen könnte; ein Fall ohne Leser wäre ein Double. Je Leser ein Träger mit Trigger in §6.
- **`lockShared` gemeinsamer Zielobjekte** — `wave-006-adapter` (R-6b in CO-008); eine andere Grenze.
- **`allowDelete` und das Löschen von `account`** (R-37) — Zeile `wave-005-iam`, ein eigener Gegenstand.

## 2. Definition of Done

Drei Liefer-Punkte:

- [x] **(1) Schutz nach der Festlegung:** Die Festlegung steht in der Spezifikation; gebaut ist sie (Quelle der
      Kennung ist das Paar, nicht das `account`; Neuschreibung nach `SPEC-253` Nr. 10 c)). Ein Fall je Zusage und je
      Bedingung von „geltend“, je Fall eine Mutation, rot: Weglassen von `everManaged` (g), `account_of` (d),
      `externalId` (b) oder `stableId` (e) aus „geltend“ färbt je einen Fall rot, ebenso „immer neu schreiben“ (h),
      „nach der Nachführung messen“ (i) und „nie neu schreiben“. Die Bedingung „Mandant“ gibt es nicht.
- [x] **(2) Die Grenzen am Auftrag (`SEC-103` (b) bis (i)):** Ein Fall hält je Grenze, dass der Zustand nach der
      Minderung gilt: ein `account` mit fremder oder nicht bestehender Kennung führt den Auftrag nicht, auch nicht den
      Sperrauftrag (c); (b), (d), (e), (g) je Bedingung von „geltend“ am Auftrag; nach einer Änderung des
      Abgleichsmerkmals entsteht kein zweites Zielobjekt (f); die Gegenproben (h) und (i) bleiben grün. Beleg:
      `KontoEigentumTest`, 15 Mutationen der Verifikation rot (Verifikation des Codes, Abschnitt Mutationen). Nicht
      Gegenstand der DoD: (a), (j) und die Leser ohne Code — §1, §6.
- [x] **(3) Bedrohungsregister:** Das Register in der Spezifikation führt die Bedrohung als `THR-085` mit dem
      Pflichtfall `SEC-103` (Beleg: Zeile `THR-085` und `SEC-103` in `spec/specification.md`, `make docs-check-host`
      grün); der Kopf nennt sie.
- [x] `make gates` grün (Exit 0 auf `972b9cbd`, dem Stand vor `a0293764`; `a0293764` ändert allein einen Report; §7).
- [x] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf `a0293764`
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); §7).
- [x] Review durchgeführt, Report unter `docs/reviews/2026-12-03-slice-125-code.md` liegt vor
      (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (§7).
- [x] Jedes Risiko aus §6 trägt einen Ausgang (§6).

**Plan-Änderung vor Closure (2026-12-03):** DoD (2) hieß „(b) bis (j)“ samt Bestandsaufnahme, Erstübernahme, Ablösen,
Verschwundensein, Löschen der Identität und Bestand. Grund: Diese Leser gibt es im Repo nicht (`git grep
serviceExternalIds`, `SPEC-363` in `*.kt`: ohne Treffer); die Zusage hatte keinen Code, an dem ein Fall hängt
(Verifikation des Codes V-1, Review des Codes F-4). Die DoD sagt jetzt, was gebaut ist; der Rest steht mit Träger in §6
und in der Roadmap.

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
| `blf-api` (`AuditEventDraft`), `blf-security` (`ChainedAuditWriter`), `blf-persistence-postgresql` (`PostgresAuditLog`), `schema/durchstich.sql` | update | Feld `drift` des Ereignisses (`SPEC-123` g)) trägt `ACCOUNT_REPLACED` (Typ `Map<String, String>`; Überschneidung mit [`slice-055`](../done/wave-002-ports/slice-055-audit-ereignis-nach-der-spezifikation.md), das `AuditEventDraft` und den kanonischen Inhalt ebenfalls ändert, §6): im kanonischen Inhalt nur, wo es nicht leer ist (`SPEC-123` Manipulationserkennung a) (2)), als Zeilen `Schlüssel=Wert` in der Spalte `drift` von `blf_audit`; roter Fall: `SecurityTest` unter der Mutation „`drift` nicht im Inhalt“ |
| `PostgresAuditLogTest` (`blf-persistence-postgresql`), `KetteMitDriftTest` und die Leser der Kette in `DurchstichTest`, `NeuberechnungTest`, `GanzerWegTest`, `Pruefung.kt` | neu / update | Der Adapter schreibt die Spalte `drift` (Gate-Fall mit JDBC-Double); die vier Stellen, die die Kette aus den Spalten von `blf_audit` nachrechnen, lesen `drift`; ein Durchstich-Fall rechnet eine Kette mit `ACCOUNT_REPLACED` nach und bricht bei geänderter Spalte; `SecurityTest` hält den Hash ohne `drift` gegen einen festen Wert |
| `schema/durchstich.sql` (`stable_id`) | update | Die Spalte kommt wie `blf_audit.drift` mit `ALTER TABLE … ADD COLUMN IF NOT EXISTS`, damit eine bestehende Tabelle sie bekommt |
| `docs/user/ziele-und-quellen.md` | keine Änderung | Tabelle der Werte von `finding`: Die Zeile `ACCOUNT_REPLACED` steht seit dem Nachtrag zu `slice-105`; die Dokumentation folgt der Spezifikation, nicht dem Bau |
| `KontoEigentumTest`, `ProvisioningFixture`, `Doubles`, `KontoTest`, `ProvisioningTest` | update | Die Fälle, die die Grenzen pinnten (R-4, R-4b, `Grenze bis MANAGED_TYPE_WRITE_REJECTED …`), sind Fälle der Minderung: `SEC-103` (b) bis (i) je Bedingung ein Fall; (h) und (i) sind die Gegenproben; das Testdouble des Ziels meldet `stableId` |
| `KeycloakDurchstichTest` | update | Das Paar führt nach `VERIFIED` die Kennung des Zielobjekts (`SPEC-451` Nr. 4) |
| `docs/reviews/<datum>-slice-125-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |
| `referenzanwendung/src/durchstich/…/Kette.kt` | neu | Hilfsfunktion `driftFelder` der vier Leser der Kette |

**Benannt statt gebaut:** die Prüfung der Form von `permissions` beim Schreiben der Rolle (Zeile `wave-005-iam`).
**Leser der Kennung ohne Code im Repo — Träger ist die Zeile `wave-005-iam` der Roadmap, Trigger je Leser: Start des
Slice, der ihn baut:** Bestandsaufnahme (`SPEC-363` Nr. 3 und Nr. 7, `serviceExternalIds`; `SEC-103` (b) und (d) dort),
Erstübernahme und Ablösen (`SPEC-365` Nr. 2 d), `SPEC-364` Nr. 2 a)), Verschwundensein (`SPEC-450` Nr. 2 g)) mit
`ACCOUNT_MISSING`, Löschen der Identität (`SPEC-125` i) (1); `SEC-103` (j)) und Bestand verwalteter Konten
(`SPEC-225` Nr. 1). `SEC-103` (b) und (d) sind deshalb nur am Auftrag gehalten, (j) gar nicht; (a) trägt
`wave-007-kompositionen`. Der Sperrauftrag (c) und die Nachführung (i) laufen am Auftrag.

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
- **Bedrohung `THR-085`, zweite Linie, am Auftrag** — **Ausgang:** gemindert mit diesem Slice; Beleg: `SEC-103` (b)
  bis (g) mit (h) und (i) als Gegenproben in `KontoEigentumTest`, je Bedingung eine Mutation rot.
- **Leser der Kennung ohne Code im Repo** (Bestandsaufnahme mit `SEC-103` (b) und (d) dort, Erstübernahme und Ablösen,
  Verschwundensein, Löschen der Identität mit `SEC-103` (j), Bestand verwalteter Konten; Verifikation V-1, Review F-4)
  — **Ausgang:** weiter offen, Träger die Zeile `wave-005-iam` der Roadmap; Trigger: Start des Slice, der den jeweiligen
  Leser baut. Bis dahin gilt „gemindert“ für den Auftrag, für die übrigen Leser ist es Festlegung ohne Wirkung.
- **Typ von `drift`** (`Map<String, String>` gegen `count` als Zahl und `found` als Wahrheitswert nach `SPEC-123` g);
  gebaut ist allein `ACCOUNT_REPLACED` mit Zeichenketten; Verifikation V-2, Review F-6) — **Ausgang:** weiter offen,
  Träger die Zeile `wave-005-iam` der Roadmap; Trigger: der erste Slice, der ein `finding` mit `count` oder `found`
  schreibt (`OUTSIDE_MAPPING`, `ACCOUNT_MISSING`). Überschneidung mit
  [`slice-055`](../done/wave-002-ports/slice-055-audit-ereignis-nach-der-spezifikation.md)
  (`AuditEventDraft`, kanonischer Inhalt,
  Speicherform): dessen Plan nennt die Vorarbeit dieses Slice.
- **`accountRef` fehlt in `ACCOUNT_REPLACED`** (das Modul bildet nie einen Suchwert; Verifikation V-4) — **Ausgang:**
  weiter offen, Träger die Zeile `wave-005-iam` der Roadmap; Trigger: Start des Slice, der im Modul einen Suchwert
  bildet (`LookupKeyProvider`).
- **Aufbau von `KontoEigentumTest` enger als `SEC-103`:** (g) ohne Nachweis der Anlage des Paars (belegt „das Paar führt
  die Kennung, das `account` wird ersetzt“, nicht „verwaltet durch den Nachweis“, `SPEC-365` Nr. 3 b)); (b) setzt
  `serviceAccount` nicht wahr; (d) tauscht eine Rolle statt der Aufbauten des Registers (Verifikation V-5, Review F-11)
  — **Ausgang:** weiter offen, Träger die Zeile `wave-005-iam` der Roadmap; Trigger: Start des Slice, der Erstübernahme
  baut (Nachweis der Anlage) bzw. die Bestandsaufnahme (`serviceAccount`); dort wird der Fall auf den Aufbau des
  Registers gebracht.
- **Bedrohung `THR-085`, erste Linie** (`MANAGED_TYPE_WRITE_REJECTED` an den Objekt- und Relationsports, nirgends
  gebaut) — **Ausgang:** offen, Träger die Zeilen `wave-003-persistenz` (Wächter) und `wave-007-kompositionen` (Fall in
  den Kompositionen) der Roadmap; Trigger: Start der Welle.
- **Bei Plan-Änderung vor Closure** (§2): das Risiko „DoD verspricht Leser ohne Code“ — **Ausgang:** eingetreten, mit
  der Plan-Änderung behoben; die Folgen stehen in den Punkten oben.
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

**Stand und Belege.** Code `239cb870`, `a0ffe3e4`, Nacharbeit `972b9cbd`; Review der Spezifikation
[`2026-12-03-slice-125`](../../../reviews/2026-12-03-slice-125.md), Review des Codes
[`-code`](../../../reviews/2026-12-03-slice-125-code.md), Verifikation der Spezifikation
[`-verifikation`](../../../reviews/2026-12-03-slice-125-verifikation.md), Verifikation des Codes
[`-verifikation2`](../../../reviews/2026-12-03-slice-125-verifikation2.md) (0 HIGH, 3 MEDIUM, 2 LOW, 3 INFO).
**Sensoren auf einem Commit des Hauptzweigs** (Verifikation V-3), vom Orchestrator gefahren am 2026-12-03:
`make gates` Exit 0 auf `972b9cbd`; `a0293764` ändert gegen ihn allein den Report der Verifikation, der Code ist
identisch. `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf `a0293764`,
Arbeitsbaum sauber, nacheinander, ohne laufende Container davor. Die Logs liegen im Scratchpad des Orchestrators, nicht
im Repo; der Beleg ist die Aussage des Orchestrators, kein Artefakt, das ein Leser öffnen kann.
**Wer was gelesen hat:** Spezifikation und Code stammen von Architect und Implementer, gelesen haben sie Reviewer- und
Verifier-Subagenten; die Verifikation der Spezifikation und die des Codes hat nach Auftrag der Orchestrierung `w3`
(andere Maschine) gemacht. Der Report des Codes nennt im Vorbehalt „gleiche Maschine, anderer Kontext“ — die Angabe zur
Maschine habe ich nicht prüfen können. Ein Mensch hat keinen dieser Texte gelesen; `LF-125-1` ist unbeantwortet.

- **Was hat funktioniert:** Fall und Mutation je Bedingung von „geltend“ trugen: Die Verifikation fuhr 15 Mutationen
  neu, alle rot, und rechnete den Hash-Vektor gegen den Stand vor dem Diff (gleich) — alte Ketten bleiben nachrechenbar.
  Das Review des Codes fand die Atomarität von `ACCOUNT_REPLACED`, den Adapter und die vier Leser der Kette (F-1 bis
  F-3, F-5, F-8 bis F-10), die Nacharbeit `972b9cbd` arbeitete sie ein.
- **Was ging anders als geplant:** Die DoD sagte `SEC-103` (b) bis (j) mit Bestandsaufnahme, Erstübernahme, Ablösen,
  Verschwundensein, Löschen der Identität und Bestand zu; diese Leser gibt es im Repo nicht. Der Plan sprach in §1, §6
  und der Roadmap von drei verschiedenen Reichweiten. Behoben vor der Closure als Plan-Änderung (§2): gebaut ist
  `SEC-103` (b) bis (i) am Auftrag; der Rest steht mit Träger und Trigger in §6 und der Roadmap. Der Code war nicht der
  Mangel. Der Typ von `drift` (`Map<String, String>`) und die Überschneidung mit `slice-055` standen in keinem der
  beiden Pläne; `slice-055` nennt sie jetzt. Der Aufbau von `KontoEigentumTest` ist enger als `SEC-103` (§6).
- **Steering-Loop-Eintrag:** drei Lerneinträge.
  1. **Geschärfte Regel (Klasse `dod-sagt-ungebautes-zu`, schon verkörpert):** Die DoD wurde vor dem Bau geschrieben und
     nannte Leser, die kein Modul hat; die Regel stand im Review-Skill, der Planner hielt sie beim Schnitt nicht. Die
     Prüffrage beim Schnitt: Hat jeder Leser, den ein Liefer-Punkt nennt, Code im Repo (`git grep`)? Wenn nein, gehört
     er mit Träger und Trigger in §6, nicht in die DoD. Kein neuer Sensor; Träger der Regel bleiben Review und
     Verifikation.
  2. **Benannte Spec-Lücke:** Der Pflichtfall `SEC-103` und der Satz „jeder Leser liest die Kennung des Paars“
     (`SPEC-365` Nr. 3 d)) reichen bis zu Lesern, die noch kein Slice baut; das Register unterscheidet nicht „am
     Auftrag“ von „am Leser“. Die Lücke ist benannt, nicht geschlossen; Träger: der Slice, der den jeweiligen Leser
     baut, zieht den Fall nach (Roadmap, `wave-005-iam`).
  3. **Neue Prüffrage beim Schnitt (Klasse `uebergebener-befund-ohne-traeger`):** Ändert ein Slice einen Typ oder ein
     Feld, das ein offener Slice ebenfalls ändert (`AuditEventDraft`: `slice-125` und `slice-055`), nennen beide Pläne
     den anderen; ein Satz im Plan des offenen Slice genügt. Kein Sensor, ein Planner-Griff: `git grep` des Typs in
     `docs/plan/planning/` beim Schnitt.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (V-1, F-4; die Klasse ist
  verkörpert), `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (V-5, F-11: Aufbau enger als das Register; nah, nicht
  deckungsgleich), `BEO-ALL/uebergebener-befund-ohne-traeger` (V-2, V-4, F-6); je eine Datei `evidence/slice-125.md`,
  keine neue Klasse. Alle drei haben die Schwelle von drei längst überschritten und sind `verkörpert`; kein neuer
  Ausgang zu vergeben.
- **Folge-Slices:** keiner angelegt. Träger ist die Zeile `wave-005-iam` der Roadmap (Leser der Kennung, Typ von
  `drift`, `accountRef`, Aufbau des Pflichtfalls, `LF-125-1`) und die Zeile `wave-007-kompositionen` (`SEC-103` (a)
  und (b) bis (j) in den Kompositionen), dazu `wave-003-persistenz` (Wächter) und `slice-055` (Typ von `drift`).
- **Risiken aus §6:** Start-Trigger — entfallen. Festlegung fehlte — entfallen, festgelegt. `THR-085` zweite Linie am
  Auftrag — gemindert. `THR-085` erste Linie — weiter offen, `wave-003-persistenz` und `wave-007-kompositionen`.
  Leser ohne Code — weiter offen, `wave-005-iam`, Trigger Start des Slice des Lesers. Typ von `drift` — weiter offen,
  `wave-005-iam` und `slice-055`. `accountRef` — weiter offen, `wave-005-iam`. Aufbau des Pflichtfalls — weiter offen,
  `wave-005-iam`. DoD verspricht Leser ohne Code — eingetreten, behoben. Lesarten des Architect — Lesart der
  Spezifikation, kein offener Punkt. `LF-125-1` — weiter offen, Träger Operator-Entscheidung, Zeile `wave-005-iam`,
  Trigger: Antwort des Operators.
- **Grenzen des Codes, nicht Risiken:** Bei gleicher `externalId` und fehlender `stableId` am Paar übernimmt das Paar
  eine später gemeldete `stableId` nicht (V-6, folgt `SPEC-451` Nr. 4); Zeilen über 120 Zeichen stehen allein in
  `src/test`, `src/durchstich`, `src/messung` (V-7, kein Gate).
- **Nachtrag 2026-12-03 (Closure von `slice-055`):** Der Typ von `drift` (`count` Zahl, `found` Wahrheitswert nach
  `SPEC-123` g)) ist gebaut: `slice-055` führt `Drift` in `blf-api`, `AuditJson` schreibt ihn, und `SecurityTest` hält
  ihn in einem festen Vektor (Verifikation von `slice-055` V-6). Der Ausgang „Typ von `drift` — weiter offen,
  `wave-005-iam` und `slice-055`“ gilt für den Typ als erledigt; offen bleibt allein ein Slice, der ein `finding` mit
  `count` oder `found` schreibt (`OUTSIDE_MAPPING`, `ACCOUNT_MISSING`), Träger die Zeile `wave-005-iam` der Roadmap.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Beobachtung trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
