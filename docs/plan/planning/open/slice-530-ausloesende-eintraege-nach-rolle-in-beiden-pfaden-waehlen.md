# Slice slice-530: Auslösende Urhebereinträge in Handler, Zuweisungsschranke und Rechteprüfung nach ihrer Rolle wählen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant) — verschoben am 2026-12-19 bei der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): der Start hängt am ersten
Schreiber von `onlyBy`, und Kandidat ist neben slice-324 der Antragsweg von `wave-005-iam`.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), „Boundary (Aktivierung eines
Regelpakets)“, „Boundary (eigene genehmigte Anfrage)“ ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-402 Nr. 9 a), b), d) bis h), j) bis l) · SPEC-348 Nr. 5 · SPEC-386 Nr. 3 · SPEC-401 Nr.
3 e) (3) und die Menge der Abweisungen · SPEC-441 Nr. 4 c) · SPEC-388 Nr. 1 a) und b) · SPEC-304 (`RCG-CT-01` (f))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Drei Aufrufer wählen die auslösenden Urhebereinträge über eine gemeinsame Funktion nach SPEC-402 Nr. 9 l), für
alle drei Arten von `onlyBy`: `triggering` der Relationsbefehle eines Prozesses (`ObjectProcessRelationCommands`, an
`ObjectMutationRights.check`), `triggering` der Zuweisungsschranke (`AssignmentGate`, Zuweisen und Beenden) und die
Rechteprüfung `ModelRightsChangeGuard` in jedem `context`, auch beim Zurückschreiben berechneter Werte. Ein
Eintrag mit `onlyBy` ist nicht auslösend, solange nach dem Stand der Prüfung die Personen, an die Nr. 9 e) die Ausnahme
knüpft, nicht dieselbe sind: Ersteller und Freigebender bei `ACTIVATION`, Vorlegender und Freigebender bei
`TARGET_CHANGE`, Antragsteller und zählende Zustimmende bei `OWN_ASSIGNMENT`; eine Person bleibt nach Nr. 9 g)
auslösend, sobald einer ihrer zählenden Einträge keinen geltenden `onlyBy` trägt.

Vier Abweichungen des Bestands schließt der Slice:

- a) **Rolle der Einträge.** `ActorRecord` trägt keine Rolle, `OnlyBy.Activation` allein das Paket. Der Handler
  vergleicht deshalb jedes Paar mit demselben Bezug, auch den Eintrag des Aktivierenden (Nr. 9 b) setzt `ACTIVATION`
  an Unterzeichnende und Aktivierende) mit Ersteller und Freigebendem. Ist der Aktivierende dieselbe Person wie der
  Ersteller, zählen alle Einträge, und eine Wirkung zugunsten des Erstellers endet mit `OWN_ADVANTAGE_REJECTED` —
  entgegen [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Aktivierung eines
  Regelpakets)“. Die Zuweisungsschranke nimmt `ACTIVATION` und `TARGET_CHANGE` ohne jede Personenbedingung aus.
- b) **`OWN_ASSIGNMENT` an der Zuweisungsschranke.** `AssignmentGate.triggering` zählt einen Eintrag mit
  `OWN_ASSIGNMENT` als auslösend; der Handler nimmt ihn aus, prüft aber die zählenden Zustimmenden nicht nach.
- c) **`OWN_ADVANTAGE_REJECTED` als `BlfException`.** Wirft ein Handler den Code als Ausnahme statt als
  `CommandRejected`, übernimmt `ProcessKernel` ihn (`FINAL_CODES`) und beendet die Instanz ohne Wiederholung. Nach
  SPEC-401 Nr. 3 e) (3) ist jede andere Ausnahme ein gescheiterter Versuch nach `retryPolicy`. Heute wirft kein
  ausgelieferter Handler den Code so.
- d) **Rechteprüfung.** `ModelRightsChangeGuard` wählt nicht aus: Jeder bekannte Eintrag zählt, auch mit geltendem
  `onlyBy`. Er weist damit strenger ab als SPEC-402 Nr. 9 verlangt, und `RCG-CT-01` (f) besteht gegen ihn nicht
  (Code-Review zu slice-582, F-1).

Heute ist a), b) und d) unerreichbar: Kein Hauptquelltext setzt `onlyBy`; allein `CauseSetCodec` in `blf-api` bildet es
beim Lesen. Die Auswahl muss stehen, bevor der erste Schreiber landet (§4).

Herkunft: [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md), Code-Review
F-3 und Nachschau N-1 (a) und (b), §3 „Benannt statt gebaut“ und §6; c) ist N-2 der Nachschau zum Code-Review von
[slice-376](../done/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md), dort mit diesem Slice
als Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Schreiber von `onlyBy` selbst (SPEC-402 Nr. 9 a) und b)) — Aktivierung mit zwei Unterzeichnenden ist
  [slice-324](slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md), Antragsweg und Zieländerung gehören zu
  `wave-005-iam`. Dieser Slice prüft die Auswahl an gesetzten Einträgen; sein Start hängt am ersten Schreiber (§4).
- Das KDoc von `AssignmentGate`, das Nr. 9 e) heute als erfüllt nennt — Liefer-Punkt 1 von
  [slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md). Dessen
  Liefer-Punkte 2 (Personenbedingung für `ACTIVATION` und `TARGET_CHANGE` an der Zuweisungsschranke) und 3 (Quelle von
  Ersteller, Freigebendem und Vorlegendem) sind dieselbe Auswahl wie hier und gehen beim Start dieses Slice hierher
  (§4); so hat jede Auswahl mit jeder Art genau einen Träger.
- Das Zusammenwirken selbst beantragter Rollen auf dem ganzen Weg —
  [slice-325](slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md) braucht den gebundenen Antragsweg und
  `DerivedEffectGuard`. Dieser Slice hält Nr. 9 g) an der Auswahl in `make test`, nicht im Durchstich.
- Die Person der Identität beim Stand des Auslösens (SPEC-402 Nr. 9 e) „auch nach dem Stand der Prüfung“ ist hier die
  heutige Person) — [slice-355](slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md).
- Das Setzen von `checked` und `exemptAt` (Nr. 9 c) und j)) und die Prüfung mit `unknown` — das Setzen gehört zum
  jeweiligen Schreiber, `unknown` am Guard ist mit
  [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) belegt.
  Das Lesen beider Angaben in der Auswahl gehört dazu (Liefer-Punkt 1).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

**Festgelegt vor dem Code**
([slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, 2026-12-18):
a) und b) legt [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) fest (angenommen
2026-12-19; die Sätze stehen in SPEC-402 Nr. 9, b), e), k) und l)): Die Geltung von `onlyBy` liest die Prüfung beim
Bezug zur Prüfzeit, bei `ACTIVATION` allein am Stand ihrer `version`; ein Vertrag in `blf-api` mit Umsetzungen in
`blf-catalog`, `open-iam-provisioning` und `open-iam-governance`, Pflicht, sobald das Modul komponiert ist; eine
Auswahl in `blf-api` für alle Aufrufer; keine Rolle am Eintrag, gespeicherte `causes` mit `OWN_ASSIGNMENT` und
`TARGET_CHANGE` bleiben unverändert, `ACTIVATION` erhält `version`. c) steht in SPEC-401 Nr. 3 e) (3): Allein
`CommandRejected` ist eine Abweisung; eine andere Ausnahme mit dem Code einer Abweisung ist ein gescheiterter Versuch
nach `retryPolicy`.

### Liefer-Punkte

- [ ] **Eine Auswahl, drei Aufrufer.** `ObjectProcessRelationCommands`, `AssignmentGate` und `ModelRightsChangeGuard`
      wählen die auslösenden Einträge über dieselbe Stelle nach SPEC-402 Nr. 9 e) und g) für `OWN_ASSIGNMENT`,
      `ACTIVATION` und `TARGET_CHANGE`; die Fälle folgen der Matrix in §3, je Pfad. Darunter: Aktivierender und
      Ersteller sind dieselbe Person, Ersteller und Freigebender nicht — die Einträge sind nicht auslösend, die Wirkung
      zugunsten des Erstellers tritt ein; Ersteller und Freigebender sind nach dem Stand der Prüfung dieselbe Person —
      die Einträge zählen, `OWN_ADVANTAGE_REJECTED`; eine zählende Zustimmende ist dieselbe Person wie der Antragsteller
      — `OWN_ASSIGNMENT` zählt; ein weiterer Eintrag derselben Person ohne `onlyBy` hebt die Ausnahme auf (Nr. 9 g)).
      Nach dem Nachreview (2026-12-19,
      [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3 F29): Die Auswahl
      nach SPEC-402 Nr. 9 l) nimmt den Weg und wendet f), h) und j) an; die Matrix in §3 führt jeden dort genannten
      Aufrufer mit denselben Erwartungen, je Weg von `RightsChangeGuard` einen Fall (Zurückschreiben mit `checked`,
      Entscheiden und Bestätigen mit jedem Eintrag) und einen Zugriff mit `exemptAt`; rot unter einer eigenen Auswahl in
      einem Aufrufer. Aufrufer außerhalb dieser drei bekommen ihren Fall mit ihrem Bau. Stand nach k) (2): Stand 1 mit A
      und B, Stand 2 mit C und D, C und D zusammengeführt — die Ausnahme aus Stand 1 gilt, die aus Stand 2 nicht; rot
      unter „Bedingung über jeden Stand“ und „allein der jüngste Stand“. An `ModelRightsChangeGuard` gelten die Zellen
      G1 bis G7 in §3. `RCG-CT-01` (f) besteht gegen ihn, und die Ausnahme, die slice-582 im Vertragslauf für (f)
      festhält, entfällt. `ACTIVATION` mit `version` geht durch den Codec hin und zurück, ohne `version` gilt es nicht.
      Komposition mit `open-iam-governance` ohne gebundene `OnlyByCondition` scheitert mit `PORT_NOT_CONFIGURED`, rot
      unter „fehlende Umsetzung ergibt `false`“ (k) (4)).
- [ ] **Abweisung aus einem Handler.** Eine `BlfException(OWN_ADVANTAGE_REJECTED)` aus einem Handler ist nach SPEC-401
      Nr. 3 e) (3) ein gescheiterter Versuch nach `retryPolicy`; Fall in `make test` mit einem Handler, der den Code
      als Ausnahme wirft, gegen `CommandRejected` mit demselben Code. Eine `StoreViolation` an einer Operation, die
      ihren Code nach SPEC-441 Nr. 4 c) meldet, ist nach SPEC-401 Nr. 3 e) `CommandRejected` mit diesem Code und ohne
      Ereignis (SPEC-123 e) nennt die Codes nicht): `RELATION_INVALID` und `UNIQUENESS_VIOLATED` an
      `relations.insert` in `AssignmentGate.write`; `UNIQUENESS_VIOLATED` in `ObjectRelationWriter.apply` ist erledigt
      durch slice-528. Je Code ein Fall mit einem Speicher, der die Verletzung meldet; rot, wenn die `StoreViolation`
      unverändert durchgeht. Eine `RecordViolation` aus `records.insert` und die Ausnahme auf ein `false` von
      `records.update` bzw. `relations.delete` bleiben gescheiterte Versuche; je ein Fall hält das fest.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Entscheidung und vor dem ersten Code-Commit die Matrix
      (Pfad × Art von `onlyBy` × Personenstand der Rollen × weitere Einträge der Person) und jeden Satz von SPEC-402 Nr.
      9 a), b), e) bis h) und j) bis l), SPEC-401 Nr. 3 e) mit (3) und SPEC-441 Nr. 4 c) mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie, je Aufrufer: Rolle übergangen (jedes Paar verglichen),
      Personenvergleich übergangen, `OWN_ASSIGNMENT` immer auslösend bzw. nie, g) übergangen; je mit dem Fall, der rot
      wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] Die KDoc von `triggering` in beiden Pfaden nennen keine Grenze zur Rolle mehr; der Verweis auf diesen Slice in
      `ObjectProcessRelationCommands` entfällt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (`blf-api`, Signaturstand nach
      [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Reihenfolge: erst Matrix und Satztabelle hier gegen
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) und ihre Spec-Sätze, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (SPEC-402 Nr. 9 e), k), l) nach [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md), SPEC-401 Nr. 3 e) (3)) | read | Constraint; der Slice ändert sie nicht |
| `blf/ports/blf-api/` | update | Vertrag der Geltung je Bezug und gemeinsame Auswahl nach [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md); `OnlyBy.Activation` und `CauseSetCodec.kt` erhalten `version` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `blf/core/blf-engine/…/ObjectProcessRelationCommands.kt` | update | `triggering` liest die gemeinsame Auswahl, Liefer-Punkt 2 |
| `iam/application/open-iam-access/…/AssignmentGate.kt` | update | `triggering` liest die gemeinsame Auswahl, `OWN_ASSIGNMENT` nach Nr. 9 e) (b)), Liefer-Punkt 2 |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelRightsChangeGuard.kt` | update | ruft die gemeinsame Auswahl in jedem `context`; `RCG-CT-01` (f) |
| `blf/core/blf-policy/src/test/`, Vertragslauf von `RCG-CT-01` in `blf/testing/blf-testing/` | update | Gegenfälle ohne `unknown`; Ausnahme für (f) entfällt |
| Umsetzungen des Vertrags in `blf-catalog`, `open-iam-provisioning`, `open-iam-governance` | neu | Personenbedingung je Bezug nach [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) Nr. 2 |
| `referenzanwendung/…/komposition/Basiskomposition.kt` | update | Bindung der Umsetzungen |
| `blf/core/blf-process/…/ProcessKernel.kt` | update | `FINAL_CODES` und Code einer fremden Ausnahme nach SPEC-401 Nr. 3 e) (3), Liefer-Punkt 3 |
| `ObjectProcessRelationCommandsTest`, `AssignmentGateTest`, `ProcessKernelTest` | update | Fälle der Matrix und Liefer-Punkt 3 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |

**Zellen der Rechteprüfung** (`ModelRightsChangeGuard`; ohne `unknown`, soweit nicht genannt. Die Matrix der übrigen
Aufrufer folgt vor dem Code):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| G1 | Zurückschreiben, Eintrag mit geltendem `onlyBy`, seine Identität gewinnt (`RCG-CT-01` (f)) | `Allow` | jeder bekannte Eintrag zählt | `make test`, `make contract-test` |
| G2 | wie G1, der `onlyBy` gilt nach Nr. 9 k) nicht | `OWN_ADVANTAGE_REJECTED` | `onlyBy` gilt ohne Nachfrage | `make test` |
| G3 | Zurückschreiben, Eintrag von Q mit `checked`, daneben ein geltender `onlyBy`, sonst niemand (Nr. 9 f)) | `Allow` | `checked` wird nicht gelesen | `make test` |
| G4 | Zurückschreiben, Eintrag mit `checked`, kein `onlyBy` in der Menge | `OWN_ADVANTAGE_REJECTED` | `checked` nimmt allein aus | `make test` |
| G5 | `COMMAND` und `PROCESSING`: Eintrag mit geltendem `onlyBy`; Eintrag mit `checked` neben einem fremden `onlyBy` | `Allow`; `OWN_ADVANTAGE_REJECTED` | f) gilt in jedem `context` | `make test` |
| G6 | `PROCESS_REQUEST_DECISION` und `CONFIRM_UNDETERMINED`, Eintrag mit geltendem `onlyBy` bzw. mit `checked` (Nr. 9 h)) | `OWN_ADVANTAGE_REJECTED` | Auswahl gilt auch dort | `make test` |
| G7 | `exemptAt`: Erlaubnis zu der genannten Identität und Beziehung; andere Erlaubnis; Zurückschreiben (Nr. 9 j)) | `Allow`; sonst `OWN_ADVANTAGE_REJECTED` | `exemptAt` nimmt für jede Erlaubnis aus | `make test` |

Mit `unknown` bleibt es bei der Abweisung; das hält P18 aus slice-582.

**Übernommen am 2026-12-23** aus der Fitness Function der
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| G8 | Ein nach dem Auslöser aktivierter Stand gibt U eine Rolle; U hat ihn unterschrieben und ist nach zwei Unterschriften ausgenommen; der Prozess hat die Neuberechnung abgewartet | U erhält die Rolle | Ausnahme gilt am Auftrag, aber nicht am Prozessbefehl | `make test`, `make e2e-embedded` |

Das Warten selbst baut [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md); liegt es beim Start nicht
in `done/`, geht G8 dorthin.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Slice, dessen §3 in einem Hauptquelltext `onlyBy` setzt, geht nach
`in-progress/`; jener landet nicht vor diesem. Gemessen wird mit `grep -rlE --include=*.kt` und dem Muster
`OnlyBy\.(OwnAssignment|Activation|TargetChange)\(` über `blf`, `iam` und `referenzanwendung`, Treffer unter
`src/main/`, auf dem Zweig jenes Slice; heute nennt es allein `CauseSetCodec.kt`, jede weitere Datei löst aus.
Kandidaten sind [slice-324](slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md) und der Antragsweg von
`wave-005-iam`. Abhängigkeit: [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) und
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegen in
`done/`, und [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) ist angenommen, mit ihren Sätzen
in SPEC-402 Nr. 9. Im Start-Commit nimmt der Planner Liefer-Punkte 2 und 3 aus
[slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md) mit Verweis auf
diesen Slice heraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung):
  [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) verlangt eine Lesesicht der Personen über
  Paket, Zieländerung und Anfrage, die noch nicht gebaut ist (etwa SPEC-408); dann trägt ein eigener Slice die Art ohne
  Quelle, und dieser behält die übrigen.
- `in-progress` → `next` (zu groß): Der Umbau von `ModelRightsChangeGuard` braucht mehr als den Aufruf der Auswahl; er
  geht dann in einen eigenen Slice mit derselben Bindung an den ersten Schreiber von `onlyBy`.
- `in-progress` → `open` (blockiert): [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) wird
  abgelehnt, oder die Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; dann wartet der Slice auf die neue
  Festlegung bzw. den Change Request nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Landet der erste Schreiber von `onlyBy` vor diesem Slice, wirkt die heutige Auswahl: An der Zuweisungsschranke ist
  `OWN_ASSIGNMENT` auslösend, im Handler zählt ein Aktivierender derselben Person wie der Ersteller. Der Start-Trigger
  hält das an; die Reihenfolge steht in der Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen).
- Kommt die Rolle als Feld in `blf-api`, ändern sich `ActorRecord` oder `OnlyBy` und ihre Kodierung im gespeicherten
  `CauseSet`; gespeicherte Ursachen ohne Rolle brauchen dann eine Lesart, die die Entscheidung festlegt.
- c) ändert den Ausgang eines Handlers, der den Code als Ausnahme wirft, von `FAILED` ohne Wiederholung auf
  Wiederholung nach `retryPolicy`; der Bestand der Handler ist vor dem Code mit
  `grep -rn 'OWN_ADVANTAGE_REJECTED' --include=*.kt */*/*/src/main` zu messen und hier zu nennen.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation,
gegebenenfalls `blf-api`, `blf-engine`, `blf-process`, `open-iam-access` und die Komposition.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am
2026-12-17 gesichtet. Treffer: `BEO-ALL/auslassung-ohne-benennung` (verkörpert; Beleg von slice-300 nennt dieselbe
Auswahl an der Zuweisungsschranke) — die Matrix in §3 führt jede Art je Pfad; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — die Mutationen in §2. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
