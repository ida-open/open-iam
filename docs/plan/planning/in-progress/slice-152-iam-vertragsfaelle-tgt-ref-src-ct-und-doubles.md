# Slice slice-152: IAM-Vertragsfälle `TGT-CT`, `REF-CT`, `SRC-CT` und ihre Doubles in `open-iam-testing`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-110` · `SPEC-450` · `SPEC-501` · `SPEC-358` · `SPEC-509` · `SPEC-279` ·
`SPEC-081` · `SPEC-304` · `SPEC-300`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-152`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Vertragsfälle der IAM-Driven-Ports stehen mit ihren Doubles in `open-iam-testing`: `REF-CT-01` bis `-03`
(`TargetReferencePort`, `SPEC-501`), `SRC-CT-01` bis `-05` (`IdentitySource`, `SPEC-358`, `SPEC-509` Nr. 1) und
`TGT-CT-01` bis `-15` (`ProvisioningTarget`, `SPEC-450`); je Fall läuft er grün gegen ein vertragskonformes Double und
rot gegen eines mit eingespielter Verletzung. Dazu stehen `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1, `SPEC-299` Nr. 2 b))
für die Driving Adapter von IAM: ein Einstieg, den ein Aufrufer mit seinem Adapter und den Mitteln nach `SPEC-299` Nr. 2
d) füllt, hier gegen ein Double, das den Vertrag erfüllt, und eines mit Verletzung. Der Slice ist der Träger, den
`slice-141` §3 und §6 für `TGT-CT`, `REF-CT` und `SRC-CT` und `slice-142` für `ISO-08` und `ISO-09` nennen;
`slice-148` legt das Modul an und liefert keinen Fall.
`ISO-09` ruft in der Zielform `IssuerRejectionPort.record` (`slice-136`) und prüft `ISSUER_TENANT_REJECTED` im Audit der
Installation; gebaut ist die Hälfte ohne den Aufruf (§3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Modul `open-iam-testing` und `make contract-test` über beide Testkit-Module — `slice-148`; dieser Slice füllt den
  Ort, den `slice-148` anlegt.
- Die Deklaration von `TargetReferencePort` und `FieldKey` — `slice-141` (in `done/` vor dem Start); die von
  `IdentitySource` und der vier `SOURCE_*`-Codes — `slice-142`.
- Die Angleichung von `ProvisioningTarget` und `TargetMapping` an `SPEC-450`, `SPEC-452` (`checkMapping`,
  `listAccounts`, `runDate`) und der Nachzug von Connector und `open-iam-provisioning` — `wave-005-iam` und
  `wave-006-adapter` (Zeilen der Wellentabelle der Roadmap). Die Fälle, die eine dieser Operationen verlangen, laufen
  erst mit ihr; dieser Slice schreibt für sie keinen Stub, der ohne Verhalten antwortet (erfundener Vertrag).
- Adapter, die die Fälle bestehen (Connectoren, Quell-Adapter, Fake-Zielsystem `SPEC-205`) — `wave-006-adapter`; hier
  allein Doubles.
- Der Beispiel-Adapter `OWN-ADAPTER-06` (`SPEC-299` Nr. 5) — `slice-147`, das ihn führt; er setzt `SRC-CT` voraus und
  folgt diesem Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `REF-CT-01` bis `-03` (ohne das OID-Paar und den Ausgang nach `STOP`, §3), `SRC-CT-01` bis `-05` und `ISO-08`,
      `ISO-09` (ohne den Aufruf von `IssuerRejectionPort.record` und das Audit der Installation, §3) stehen in
      `open-iam-testing` mit je einem Double, das den Vertrag erfüllt, und je einem mit eingespielter Verletzung; jeder
      gebaute Fall ist grün gegen das erste, rot gegen das zweite (Mutationsprobe am Double).
- [x] `TGT-CT-01` bis `-06` stehen in `open-iam-testing` gegen ein Double des `ProvisioningTarget`, `TGT-CT-11`, `-12`
      und `-14` als Teil-Fälle mit Teil-Vermerk im Bericht; die Fälle, die `checkMapping`, `listAccounts`, `runDate`
      oder `lockShared` verlangen, sind in §3 mit Träger und Trigger benannt (Angleichung, siehe §1), nichts erfunden.
- [x] `make gates` grün; `make contract-test` führt die neuen Fälle im Lauf mit `blf-testing` und im Bericht
      (`SPEC-081`) mit `modul`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist (`docs/developer/bauen-und-testen.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-testing` (`src/main`: Fälle und Aufbauten `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09`, `TGT-CT`) | neu | Fälle nach `SPEC-501`, `SPEC-358`, `SPEC-509` Nr. 1, `SPEC-304` Nr. 1, `SPEC-450`; `src/main`, weil `SPEC-299` Nr. 2 d) den Einstieg in der öffentlichen API des Testkits verlangt (der erste Entwurf dieser Tabelle nannte `src/test`) |
| `open-iam-testing` (`src/test`: Doubles, Verletzungs-Kataloge, `ContractGateTest`) | neu | je Port ein vertragskonformes Double und je Zusage eine eingespielte Verletzung (Muster `ContractViolationTest` in `blf-testing`: Mengengleichheit) |
| `docs/developer/bauen-und-testen.md` | update | Fälle der IAM-Ports in `make contract-test`, je Port das Modul |

**Gemessen vor dem Code (Plan gegen Bestand, Stand `2641c668`):**

- `slice-142` und `slice-143` liegen in `done/`: §1 und §4 gelten ohne die Einschränkung („allein `REF-CT` und
  `TGT-CT`“) — alle Familien, auch `SRC-CT-01` bis `-04`, `ISO-08`, `ISO-09`.
- Die Hilfen von `blf-testing` (`runCases`, `oracle`, `ContractCase`) sind `internal`; `ContractReport`, `CaseResult`,
  `Verdict`, `ContractViolation` und `ContractError` sind öffentlich. `open-iam-testing` führt darum einen eigenen
  kleinen Ablauf (`IamCases.kt`) über dem öffentlichen Bericht. **Frage an den Architect:** Soll `blf-testing` ihn
  öffentlich machen (dann entfällt die Kopie), oder bleibt es bei der Kopie? Kein Fall hängt davon ab.
- `ProvisioningTarget` trägt heute `readState`, `apply`, `sameGrant` (`Provisioning.kt`); `SPEC-450` nennt
  `checkMapping`, `listAccounts`, `TargetRef.runDate`, `ApplySession.lockShared`, `ProvisioningCommand.allowedChanges`
  und `lastVerified`, `TargetObject.attributes`, `ObservedObject.administrativeRights` und `foundBy`
  `STABLE_ID`/`PRESELECTED_ID`. Die Angleichung trägt `wave-005-iam` (Plan `slice-141` §1).
- `IssuerRejectionPort` steht seit `slice-136` in `IssuerPorts.kt` (`blf-api`), ohne Umsetzung in `blf-security`;
  der Aufruf braucht einen Weg im `DrivingAdapterHarness`, den `SPEC-299` Nr. 2 d) nicht regelt (Architect-Frage).

**Gebaut (Fälle je `portId`, jeder grün gegen das konforme Double, rot gegen je eine eingespielte Verletzung):**

- `target-references` (`SPEC-501` Nr. 11): `REF-CT-01`, `-02`, `-03`. Aufbau: ein Verzeichnis-Fixture (Einträge,
  Pflichtattribute, Alias, Zähler schreibender Aufrufe); die Fälle lesen den Zustand nach dem Aufruf.
- `identity-source` (`SPEC-500`, `SPEC-358`, `SPEC-509` Nr. 1): `SRC-CT-01` bis `-05`. `SRC-CT-05` läuft gegen einen
  Vergleich `sameAs`, den der Aufbau trägt (Voreinstellung `FieldKey.sameAs`), damit eine Verletzung einspielbar ist.
- Driving Adapter (`SPEC-304` Nr. 1): `ISO-08`, `ISO-09` gegen einen Aufbau, den der Aufrufer für seinen Adapter
  stellt (Aufruf, Konfiguration, die Mandanten, mit denen der Adapter einen Driven Port ruft). `portId`
  `driving-adapter`.
- `provisioning-target` (`SPEC-450` Nr. 10), soweit der Port sie heute trägt: `TGT-CT-01` bis `-06`, `-11` (Teil),
  `-12` (erster Fall mit drei seiner vier Störungen), `-14` (erster und sechster Fall). Teil-Fälle tragen im Bericht den
  Teil-Vermerk `teil`.

**Benannt statt gebaut (Träger und Trigger; kein Stub, der ohne Verhalten antwortet):**

| Gegenstand | Grund | Träger | Trigger |
|---|---|---|---|
| `TGT-CT-08` | verlangt `checkMapping` | `wave-005-iam` (Angleichung, Plan `slice-141` §3) | `ProvisioningTarget.checkMapping` in `open-iam-api` |
| `TGT-CT-09`, `-10` | verlangen `listAccounts`, `-10` auch `administrativeRights` an `ObservedObject` | `wave-005-iam` | `listAccounts` und das Feld in `open-iam-api` |
| `TGT-CT-13` | verlangt `ApplySession.lockShared` | `wave-005-iam` | Operation in `open-iam-api` |
| `TGT-CT-15` | verlangt `TargetRef.runDate` | `wave-005-iam` | Feld in `open-iam-api` |
| `TGT-CT-07` | Teil 1 verlangt `allowedChanges`; Teil 2 („Gegenstelle außerhalb von `endpoints`“) nennt keinen Aufbau, mit dem ein Aufrufer den Connector zu einer Gegenstelle außerhalb lenkt | Teil 1 `wave-005-iam`; Teil 2 Frage an den Architect (siehe Spec-Lücken) | Teil 1 wie oben; Teil 2 Antwort des Architect |
| `TGT-CT-12` zweiter bis achter Fall | verlangen `attributes`, `lastVerified`, ein freischaltbares Feld (`SPEC-452` Nr. 2 l)) | `wave-005-iam` | Typen in `open-iam-api` |
| `TGT-CT-14` zweiter bis fünfter Fall; gleichnamige Zuordnungen; freigeschaltetes Feld | verlangen Zielwirkung bei verlorener Antwort, Wiederholung mit zählender Wertung und `attributes` | `wave-005-iam` | Typen in `open-iam-api`; die Wertung gehört `open-iam-provisioning` |
| `TGT-CT-11` `foundBy` `STABLE_ID`, `PRESELECTED_ID` | die Werte fehlen in `FoundBy` | `wave-005-iam` | Aufzählung in `open-iam-api` |
| `ISO-09`: Aufruf von `IssuerRejectionPort.record`, `ISSUER_TENANT_REJECTED`, `ISSUER_REJECTION_LIMIT` | der Port ist nicht deklariert | `slice-136` (Port), `slice-175` (Sammelereignis) | `IssuerRejectionPort` in `blf-api` |
| `REF-CT-03` Paar mit Attributtyp als OID und das mit maskiertem Komma als wahrer Fall | Orakel „wahr allein für gleich, untergeordnet und andere Schreibweise desselben“ legt nicht fest, ob die OID-Schreibweise „dieselbe“ ist | Frage an den Architect (Spec-Lücke 1) | Antwort des Architect |
| `REF-CT-02` Ergebnis nach `STOP` aus `lockShared` | `ReferenceResult` hat keinen Wert `STOPPED`, `SPEC-501` Nr. 6 nennt keinen | Frage an den Architect (Spec-Lücke 2) | Antwort des Architect |
| Lesart zur Länge und Stelle von `position` | `SPEC-358` Nr. 1 nennt den Anfang der Zählung nicht | Frage an den Architect (Spec-Lücke 3) | Antwort des Architect |
| `SPEC-500` `SRC-CT-03`: Code beim Abbruch (Spec-Lücke 4) | Der Fall verlangt einen der vier `SOURCE_*`-Codes (die geschlossene Menge nach `SPEC-358` Nr. 1), nicht einen bestimmten | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `SPEC-304` Aufbau `AdapterCall`/`DrivingAdapterHarness` (Spec-Lücke 5) | Bau-Setzung dieses Slice; der Fall verlangt bei Erfolg allein `errorCode == null`, nicht, welche Driven Ports der Adapter ruft | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `ISO-09` Konfiguration „alle“ mit leerer oder Leerzeichen-Begründung (Teil von Spec-Lücke 5) | `SPEC-300` Nr. 2 e) sagt „mit Begründung“, nicht, was als Begründung zählt; der Fall prüft allein „ohne jede Angabe“, „beide Angaben“ und „leere Liste“ | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `TGT-CT-04` Zahl der `beforeWrite` (Spec-Lücke 6) | `SPEC-450` Nr. 10 legt sie nicht fest | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `TGT-CT-01` `AMBIGUOUS` bei zwei Treffern (Spec-Lücke 7) | `SPEC-450` Nr. 5 gegen Nr. 7 | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `TGT-CT-06` Ergebnis der Wiederholung (Spec-Lücke 8) | `SPEC-450` Nr. 10 nennt es nicht | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `REF-CT-01` Wert des `holders` am `formerDn`, Vergleich nach Matching-Rule (Spec-Lücke 9) | `SPEC-501` Nr. 5 | Architect-Frage, Träger offen | Trigger: seine Antwort |
| Sichtbarkeit von `runCases`, `ContractCase`, `oracle` in `blf-testing` | `internal`; `open-iam-testing` führt die Kopie `IamCases.kt`; sie driftet, bis die Frage beantwortet ist (angeglichen ist die Einstufung von `TransactionFailed` als nicht beobachtbar) | Architect-Frage, Träger offen | Trigger: seine Antwort |
| `TGT-CT-12` vierte Störung des ersten Falls (abgewiesener Wert) | verlangt `attributes` | `wave-005-iam` | Typen in `open-iam-api` |

**Fälle über den Wortlaut der Zeile hinaus (aus der Zusage des Spec-Satzes abgeleitet, nicht aus der Zeile):**

- `REF-CT-01`: dritter Lauf mit einem Eintrag an `formerDn` (`SPEC-501` Nr. 5: `holders` nennt ihn); sonst hätte
  `holders` keinen Fall am `formerDn`-Zweig.
- `SRC-CT-05` (6): das Paar `ID` gegen `id` unter türkischer Ländereinstellung (`SPEC-509` Nr. 1 b): das Ergebnis
  hängt von ihr nicht ab); die Paare (1) und (2) trennen einen Vergleich mit Ländereinstellung nicht.
- `ISO-09`: Konfiguration mit leerer Liste (`SPEC-300` Nr. 2 e): „nicht leere Liste“); die Zeile nennt „ohne und mit
  beiden Angaben“.
- `TGT-CT-02`: die Differenz vor dem ersten `apply` (`SPEC-450` Nr. 5), sonst läuft „danach keine Differenz“ leer.

**Spec-Lücken und Lesarten (je Fundstelle; die Fälle setzen keine Lesart, sie lassen die Stelle aus; Frage an den
Architect):**

1. `SPEC-501` Nr. 11 `REF-CT-03`: Das Orakel nennt „wahr allein für gleich, untergeordnet und andere Schreibweise
   desselben“; „mit Attributtyp als OID“ steht im Aufbau, sein Wahrheitswert im Orakel nicht (ein OID-Typ ohne
   Schema-Kenntnis ist nicht als derselbe erkennbar, `SPEC-501` Nr. 4 c)). Der Fall prüft „gleiches Textende mit
   maskiertem Komma“ als falsch und Typnamen in Großschreibung und Hex-Maskierung im Wert der Basis als wahr; das
   OID-Paar fehlt (Teil-Vermerk im Bericht).
2. `SPEC-501` Nr. 6, `REF-CT-02`: Nach `STOP` aus `lockShared` nennt keine Stelle den Ausgang je Reference
   (`ReferenceOutcome` hat kein `STOPPED`). Der Fall verlangt allein „kein schreibender Aufruf“.
3. `SPEC-358` Nr. 1: Beginn, Schritt und Eindeutigkeit von `SourceRecord.position` stehen nirgends; der Fall ordnet
   nach `position` und prüft sie nicht.
4. `SPEC-500` `SRC-CT-03`: Vier Aufbauten (nicht erreichbar, unlesbar, über der Grenze, Abbruch beim Lesen), drei
   Codes im Orakel; der Code für den Abbruch steht nicht. Der Fall verlangt für ihn einen der vier `SOURCE_*`-Codes
   und nie einen Teilinhalt.
5. `SPEC-304` Nr. 1 `ISO-08`/`ISO-09`: Das Testkit sieht nicht, wie der Aufrufer Principal, Mandant und Aussteller an
   seinen Adapter übergibt; die Form (`AdapterCall`, `DrivingAdapterHarness`) ist Bau-Setzung dieses Slice, nicht
   Spezifikation. Frage: Gehört sie in `SPEC-299` Nr. 2 d)?
6. `SPEC-450` Nr. 10 `TGT-CT-04`: Die Zahl der Aufrufe von `beforeWrite` je `apply` legt die Spezifikation nicht fest
   (ein Connector, der alles in einem Aufruf schreibt, ruft ihn einmal). Der Fall „STOP beim zweiten Aufruf“ wird bei
   einem Ziel mit einem Aufruf als Teil-Fall berichtet.
7. `SPEC-450` Nr. 5 gegen Nr. 7, `TGT-CT-01`: Bei mehr als einem Treffer nennt Nr. 5 `MATCH_AMBIGUOUS`, das Orakel
   „zwei Treffer“. Ob zusätzlich `failure` mit `AMBIGUOUS` steht, ist offen; der Fall prüft `failure` dort nicht.
8. `SPEC-450` Nr. 10 `TGT-CT-06`: Das Ergebnis der Wiederholung (`ALREADY_PRESENT` oder `ACCEPTED`) steht nicht; der
   Fall prüft es nicht. Eine verlorene Antwort erlaubt der Fall als Ausnahme oder als `FAILED` mit `OUTCOME_UNKNOWN`
   (`SPEC-450` Nr. 7).
9. `SPEC-501` Nr. 5: Der Wert (`ReferenceHolder.value`) des Eintrags an `formerDn` steht nicht; der Fall prüft dort
   allein den Distinguished Name. Ebenso nennt `REF-CT-01` keinen Eintrag in anderer Schreibweise; der Vergleich „nach
   der Matching-Rule des Attributs“ hat damit keinen Fall.

**Lehren der Slices 142/143/148/149/150 und ihr Maß hier:**

- Jede Operation, die nach Reihenfolge, Mandant oder Menge unterscheidet, bekommt einen Fall, der unter ihrem Bruch
  rot wird; der Katalog der Verletzungen ist je Port eine Liste `Verletzung → genau die Fälle, die rot werden` mit
  Gleichheit der Menge (nicht Teilmenge), `ViolationTests`; ein Eintrag, der in der Aufzählung fehlt, ist selbst ein
  roter Test.
- Ein KDoc-Satz, der eine Zusage nennt, hat einen Fall oder steht als Grenze (hier: die Spec-Lücken oben).
- Zeilen ≤ 120 in `src/main` und `src/test`; keine Inline-Suppression; Kommentare im Indikativ (`AGENTS.md` §3.7).
- DoD Zeile 1 sagt `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09` zu — `ISO-09` ohne `IssuerRejectionPort` und `REF-CT-03`
  ohne OID-Paar sind oben als Teil-Fälle benannt; DoD Zeile 2 sagt `TGT-CT-01` bis `-15` „soweit der Port sie heute
  trägt“ zu — die Tabelle oben ist die Liste dessen, was er nicht trägt (`TGT-CT-07`, `-08`, `-09`, `-10`, `-13`,
  `-15` ganz; `-11`, `-12`, `-14` zum Teil).

**Mutationsprobe (Wegwerf-Kopie des Stands dieses Zweigs vor der Nacharbeit zum Review, außerhalb der Arbeitskopie;
kein Hash, weil der Stand beim Rebase einen anderen erhielt):**

*Ebene A — Verletzungen an den Doubles.* Jede Zusage der Fälle hat eine eingespielte Verletzung im Katalog
(`ReferenceDefect`, `SourceDefect`, `SameAsDefect`, `DrivingDefect`, `TargetDefect`); `ViolationTests` fährt je
Verletzung den ganzen Port und vergleicht die roten Fälle als Menge mit der erwarteten. Jeder Fall (`REF-CT-01` bis
`-03`, `SRC-CT-01` bis `-05`, `ISO-08`, `ISO-09`, `TGT-CT-01` bis `-06`, `-11`, `-12`, `-14`) steht in mindestens
einer Menge. Das rote Gegenbeispiel je Zusage ist damit der Lauf selbst; er ist Teil von `make contract-test` und
`make test`.

*Ebene B — Mutationen der Fälle (Orakel geschwächt).* Jede Zeile schwächt eine Klausel eines Falls; erwartet ist, dass
der Katalog der Verletzungen, die allein diese Klausel färbte, nicht mehr aufgeht:

| Nr. | Mutation am Fall | Ergebnis |
|---|---|---|
| M1 | `SRC-CT-01`: Prüfung „`digest` nach geändertem Inhalt verschieden“ entfernt | `DIGEST_CONSTANT`, `DIGEST_COLUMNS_ONLY`, `DIGEST_FIRST_RECORD_ONLY`, `DIGEST_LAST_RECORD_ONLY` überleben: gefangen vom Katalog |
| M2 | `REF-CT-03`: Paar „gleiches Textende mit maskiertem Komma“ entfernt | `WITHIN_NORMALIZED_TEXT_SUFFIX` überlebt: gefangen. Erster Lauf: `WITHIN_TEXT_SUFFIX` und `WITHIN_NAIVE_SPLIT` blieben rot (andere Paare färben sie); darum die Verletzung `WITHIN_NORMALIZED_TEXT_SUFFIX`, die allein dieses Paar färbt |
| M3 | `TGT-CT-06`: „Nachweis vor dem ersten schreibenden Aufruf“ entfernt | `PROOF_AFTER_SEND` überlebt: gefangen |
| M4 | `TGT-CT-14`: „ein wirksamer Entzug geht nicht zweimal“ auf `>= 2` geschwächt | `RESENDS_EFFECTIVE_REVOKES` überlebt: gefangen |
| M5 | `ISO-09`: Liste des zweiten Ausstellers prüft nur den Fehlercode | `LIST_ALL_ONLY_FIRST` überlebt: gefangen |
| M6 | `SRC-CT-05`: türkische Ländereinstellung durch `Locale.ROOT` ersetzt | im ersten Lauf überlebte keine Verletzung, weil `DEFAULT_LOCALE` auch durch andere Paare rot wurde; die Verletzung ist auf einen Vergleich je Zeichen mit der Ländereinstellung umgestellt und das Paar `ID`/`id` ergänzt (siehe oben); zweiter Lauf: siehe Zeile M6b |
| M6b | wie M6, mit der umgestellten Verletzung | `DEFAULT_LOCALE` überlebt, als einziger Fehlschlag des Laufs: gefangen |
| M8 | `REF-CT-01`: den gleichnamigen Eintrag außerhalb der Konto-Basis aus den ersten zwei Läufen entfernt | Mutation überlebt, keine gefangene: `HOLDERS_ANYWHERE` bleibt rot, weil der dritte Lauf (Eintrag an `formerDn`) sie ebenfalls färbt; die Klausel ist doppelt gedeckt, der Katalog fängt sie nicht |

M7 (zweiter `STOP` erst beim 99. Aufruf) färbte den konformen Aufbau selbst rot und taugt nicht als Mutation; er zählt
nicht. Nicht gefahren, weil der Plan sie nicht zusagt: Mutationen an `ObjectMapping`-Feldern des Aufbaus, an `DELETE`
(kein Fall verlangt es) und an der Wahl der Mandanten des Aufbaus der Isolationsfälle.

**Restrisiken:** [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`
(`BEO-ALL/abweichung-gedeckt-von-proposed-adr`); die Fälle liegen nur gegen Doubles, kein Fall lief gegen einen
Adapter (`wave-006-adapter`); die Form des Aufbaus für Driving Adapter (Spec-Lücke 5) kann der Architect anders
festlegen; die Kopie von `runIamCases` neben `runCases` in `blf-testing` driftet, bis der Architect über deren
Sichtbarkeit entschieden hat.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-148` (Modul `open-iam-testing`) und `slice-141` (`TargetReferencePort`,
`FieldKey`) liegen in `done/`; für `SRC-CT-01` bis `-04`, `ISO-08` und `ISO-09` auch `slice-142` (Deklaration von
`IdentitySource` und der Driving Ports), die selbst `slice-140` (`OperatorBinding`) voraussetzt; liegt `slice-142` noch
nicht in `done/`, startet der Slice mit `REF-CT` und `TGT-CT`, und `SRC-CT-01` bis `-04`, `ISO-08`, `ISO-09` folgen
(Start der `ISO`-Fälle nach `slice-148` und `slice-142`). Für `ISO-09` liegt auch `slice-136` in `done/`
(`IssuerRejectionPort`). Kein Slice, der dieselben Dateien in `open-iam-testing` ändert, liegt in `in-progress/`.
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; ein Bau darauf trägt das
Risiko `BEO-ALL/abweichung-gedeckt-von-proposed-adr`.

Kein Kreis: `slice-141` und `slice-148` nennen diesen Slice als Folge, nicht als Voraussetzung; er geht `slice-147`
(`OWN-ADAPTER-06`) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `TGT-CT` allein füllt den Lauf; die Fälle teilen sich dann in
  zwei Slices nach Familie (`REF-CT`/`SRC-CT`, `TGT-CT`).
- `in-progress` → `open` (blockiert — Carveout?): [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)
  wird anders angenommen, oder eine `SPEC-*` der Fall-Tabellen ändert Name, Operation oder Typ eines Ports.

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

- [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; wird sie anders
  angenommen, ist das Nacharbeit an Ort und Doubles — **Ausgang:** weiter offen; Träger: die Annahme der ADR; Trigger:
  ihre Annahme oder Änderung.
- Die Fälle `TGT-CT`, die `checkMapping`, `listAccounts`, `runDate` oder `lockShared` verlangen, laufen vor der
  Angleichung nicht; ihr Maß fehlt bis dahin — **Ausgang:** weiter offen; Träger: `wave-005-iam` bzw.
  `wave-006-adapter`; Trigger: Start des Slice der Angleichung von `ProvisioningTarget`.
- `SRC-CT-01` bis `-04`, `ISO-08` und `ISO-09` warteten auf `slice-142` — **Ausgang:** entfallen; `slice-142` liegt in
  `done/`, die Fälle stehen.
- Der Slice liegt an der Aufwandsgrenze (drei Familien von Fällen); erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie eine Lücke — **Ausgang:** eingetreten; der Slice
  baut die Fälle der Ports, die der Port trägt, und trägt den Rest als Teil-Fälle mit Träger.
- Die Architect-Fragen in §3 (Spalten 1 bis 9: `REF-CT-03` OID-Paar und maskiertes Komma, `REF-CT-02` Ausgang nach
  `STOP`, `position` der Quelle, Code beim Abbruch von `SRC-CT-03`, Form des Aufbaus für Driving Adapter,
  `beforeWrite`-Aufrufe je `apply`, `AMBIGUOUS`, Ergebnis der Wiederholung von `TGT-CT-06`, `ReferenceHolder` am
  `formerDn`) und die Sichtbarkeit der `internal`-Hilfen in `blf-testing` — **Ausgang:** weiter offen; Träger:
  `slice-183` (Architect-Slice); Trigger: Start von `slice-183`.
- `ISO-09` ohne Aufruf von `IssuerRejectionPort.record` und ohne Audit der Installation — **Ausgang:** weiter offen;
  Träger: `slice-179` (Umsetzung in `blf-security`), `slice-186` (Felder von `AuditEvent`), `slice-185` (Szenarien);
  Trigger: Start von `slice-179`.
- `IamCases.kt` ist eine Kopie der Hilfen aus `blf-testing` und kein Test bindet sie an deren Stand —
  **Ausgang:** weiter offen; Träger: `slice-183` (Sichtbarkeit der Hilfen); Trigger: Start von `slice-183`.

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

Gegenstand: Die Fälle, die `checkMapping`, `listAccounts`, `runDate` oder `lockShared` verlangen, gehen an
`wave-005-iam` und `wave-006-adapter`, der Audit-Teil von `ISO-09` an `slice-179`, `slice-185` und `slice-186`,
die Fragen an den Architect an `slice-183`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 299 Fälle PASS (`blf-testing` 280,
  `open-iam-testing` 19); je Fall steht eine Verletzung im Katalog, die Mengen der roten Fälle sind gleich geprüft.
  Beleg: Die drei Durchstich-Targets enden auf `main` (3d3674ea) mit Exit 0; `make gates` auf dem Closure-Stand mit
  Exit 0.
- **Was ging anders als geplant:** Der Auftrag nannte alle Fälle; gebaut sind die, die der Port heute trägt, die übrigen
  stehen mit Träger in §3. Der Review fand ein Orakel, das eine konforme Meldung mit einer Ziffer rot färbte
  (`SRC-CT-03`), einen Teil-Vermerk, der zu viel sagte (`TGT-CT-12`), und drei Lesarten, die im Code standen statt als
  Frage an den Architect; die Verifikation fand die DoD ohne Einschränkung für die Teil-Fälle. Alles Code-Mögliche
  ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-152-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-152-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Fall, der eine
  Eigenschaft einer Meldung oder eines Ergebnisses prüft, prüft sie gegen einen Wert, der in einer konformen Meldung
  nicht vorkommt, und gegen die Spezifikation, nicht gegen eine Lesart des Baus; und ein Teil-Fall nennt im Vermerk,
  welche Teile er fährt, nicht welche er fahren soll. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-3, Verifikation M4)
  und `BEO-ALL/dod-sagt-ungebautes-zu` (Verifikation V-1) traten wieder auf; die Funde stehen als Datei unter
  `evidence/`.
- **Folge-Slices:** `slice-183`, `slice-179`, `slice-185`, `slice-186`; die übrigen Punkte stehen mit Träger und
  Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (Risiko in §4),
`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (höchstens drei Liefer-Punkte, gezählt in §2: drei),
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (Risiko in §6). Die Zähler-Stände zählt die Sichtung bei Start.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
