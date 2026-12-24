# Slice slice-730: Verschwiegenes beim Lesen von IAM-Zielen festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) (nachgewiesene
Abwesenheit) · je Ziel [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
[LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Grenze „`iam` ist nicht erfasst“),
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) (dieselbe Grenze für Teile)

**Berührte Spec-Stellen:** `SPEC-137` · `SPEC-138` · `SPEC-450` (Vertragsfälle `TGT-CT-*`) · `SPEC-142` · `SPEC-144` ·
`SPEC-146` · `SPEC-148` · `SPEC-319` · `SPEC-507` · `SPEC-212` · `SPEC-220` Nr. 9 und 10 · `SPEC-057`, `SPEC-113`
(THR-519, SEC-540). Muster, gelesen und nicht geändert: `SPEC-678` Nr. 1 „Belegtes Leserecht“ und „Teile und
Leserecht“, `PTC-CT-36`, `PTC-CT-14` (a) bis (d).

**Verantwortlich:** —

**Autor:** Claude (Architect, Entwurf). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Für jedes geplante Ziel der Fachdomäne `iam` außer Keycloak sagt die Spezifikation, woran der Connector
erkennt, dass sein Konto alles Nötige lesen darf, und was gilt, wenn er es nicht belegen kann. Für Keycloak ist geklärt,
ob ein User Profile Attribute verbirgt.

**Bedrohung (offen, THR-519):** Das Ziel lässt beim Lesen weg, was das Konto des Connectors nicht sehen darf. Ein Konto,
eine Zuordnung oder ein Feld sieht dann aus wie entfernt, und ein Entzug gilt als erledigt, während der Zugang weiter
besteht. Betroffen ist die Grenze zwischen Connector und Zielsystem.

**Herkunft:** Review
[Belegtes Leserecht des Connectors](../../../reviews/2026-12-24-spec-leserecht-des-connectors-review.md), L-5. Für
andere Fachdomänen ist die Frage mit [ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) entschieden. Der
Nutzer hat diesen Slice am 2026-12-24 vor slice-501 bis slice-506 gestellt.

**Befund am Text** (aus der Spezifikation gelesen, an keinem Ziel gemessen):

- Kein Fall `TGT-CT-*` prüft ein verschwiegenes Feld, eine verschwiegene Zuordnung oder ein verschwiegenes Konto. Allein
  für das Abgleichsmerkmal gibt es einen nicht sicher lesbaren Wert (`TGT-CT-16`, `TGT-CT-17`).
- `SPEC-212` verlangt die Rechte vom Betreiber; ob das Leserecht reicht, prüft nach dieser Stelle niemand.
- `SPEC-144` und `SPEC-319` lassen allein ein erkennbares Teilergebnis als gescheitert gelten.
- Bei JDBC kann eine Datenbank Rechte je Tabelle abweisen und Zeilen still filtern; `SPEC-212` verlangt eine Rolle ohne
  `BYPASSRLS`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau der Connectoren und ihrer Fälle —
  [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md),
  [slice-502](slice-502-ldap-connector-als-provisionierungsziel-bauen.md),
  [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md),
  [slice-504](slice-504-jdbc-connector-als-provisionierungsziel-bauen.md),
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) und
  [slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) bauen sie; dieser Slice trägt ihnen die
  Pflichtfälle ein.
- Ziele anderer Fachdomänen — entschieden; `SPEC-678` Nr. 1 gilt dort.
- Der Selbsttest von Keycloak nach `SPEC-220` Nr. 9 — er besteht und bleibt. Offen ist allein das User Profile.
- Schreibrechte und Rechtebegrenzung im Ziel — [slice-006](slice-006-rechtebegrenzung-in-den-zielen.md) führt sie; hier
  geht es um das Lesen.
- Eine führende Quelle, die Inhalte verschweigt — anderer Vorgang: Hier geht es um das Lesen eines Ziels, aus dem ein
  bestätigter Entzug folgt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Festlegung:** Die Spezifikation nennt je Ziel aus §3 den Weg des Belegs, wie lange er gilt und das Ergebnis ohne
      Beleg für Lesen, Auftrag und Bestandsaufnahme. Jede Zelle in §3 hat genau einen Ausgang. Bleibt an einem Ziel eine
      Lücke, nennt die Spezifikation sie, und eine ADR nimmt sie mit Trigger hin.
- [ ] **Pflichtfälle:** Ein Vertragsfall `TGT-CT-*` prüft Verschwiegenes für jeden Connector. §3 von slice-501 bis
      slice-506 führt je Ziel den Fall mit roter Mutation. Kein Fall gilt durch diesen Slice als erbracht.
- [ ] **Keycloak:** Belegt ist, ob ein User Profile dem Service-Account ein Attribut verbirgt. Wenn ja, sagt `SPEC-220`,
      was gilt, und ein Bau-Slice in `open/` trägt den Fall.

### Abnahme- und Closure-Pflichten

- [ ] Spec-Review von Entwurf und ADR gemeinsam vor der Annahme, Report unter `docs/reviews/`
      (`.harness/skills/reviewer.md`), kein Self-Review; danach unabhängige Verifikation der DoD.
- [ ] `make docs-check-host` grün; ändert der Diff mehr als Dokumente, `make gates`.
- [ ] Eine neue Pflicht des Betreibers steht in `docs/user/ziele-und-quellen.md`.
- [ ] THR-519 und SEC-540 nennen den Stand für `iam`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `SPEC-137`, `SPEC-138`, `SPEC-450` | update | Gemeinsame Regel und Vertragsfall, nächste freie Kennung `TGT-CT-*` |
| `spec/specification.md`, Stellen je Ziel, `SPEC-212` | update | Weg des Belegs, Pflicht des Betreibers |
| `spec/specification.md`, `SPEC-220` | update, falls betroffen | Ergebnis zum User Profile |
| `spec/specification.md`, `SPEC-057`, `SPEC-113`, Historie | update | Stand der Bedrohung für `iam` |
| `docs/plan/adr/` samt Index | neu | Entscheidung für `iam`; sie ergänzt [ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) |
| §3 von slice-501 bis slice-506 | update | Pflichtfälle je Ziel |
| `docs/user/ziele-und-quellen.md` | update, falls betroffen | Pflicht oder Grenze für den Betreiber |
| `docs/reviews/` | neu | Spec-Review und Verifikation |

**Zustandsraum** (Fragen an die Festlegung, keine Antworten):

| Dimension | Stände |
|---|---|
| Ziel | SCIM · LDAP (OpenLDAP) · Active Directory · JDBC `APPLICATION_TABLES` und `ACCOUNTS_AND_ROLES` · AWS IAM · AWS IAM Identity Center · Azure RBAC · Google · Kubernetes RBAC · HashiCorp Vault · SAP SuccessFactors · Keycloak (allein User Profile) |
| Verschwiegen | Feld · Zuordnung · ganzes Konto · weiteres Konto in der Bestandsaufnahme · Angabe zu Eigentum oder Aktivsein · Angabe, aus der die betroffenen Teile folgen, auch an einem anderen Objekt wie einer Gruppe · Regel über die eigenen Rechte |
| Weg des Belegs | Ziel weist ab oder kennzeichnet, für jede Art von Beschränkung · Ziel kennt keine Leserechte unterhalb des Zugangs · Abfrage der eigenen Rechte · keiner |
| Zeitpunkt | Recht fehlt von Anfang an · entzogen zwischen Schreiben und Bestätigen · entzogen während des Lesens |
| Folge | Entzug · Löschen · Anlage · Erstübernahme · Drift-Prüfung · Bestandsaufnahme |

Zu bilden sind mindestens Ziel × Weg und Verschwiegen × Folge. Der Architect schreibt die Zellen mit Ausgang und roter
Mutation vor der Normänderung hierher und streicht eine allein mit Grund.

**Belege je Ziel:** Hat ein Ziel eine gepinnte Testinstanz, belegt eine Probe an ihr das Verhalten. Sonst genügt die
Dokumentation des Herstellers mit Fundstelle; die Spezifikation nennt das dann als vorausgesetztes Verhalten des Ziels.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat die Arbeit an diesem Slice freigegeben (am 2026-12-24 allein die
Anlage), und kein Slice in `in-progress/` führt eine der berührten Spec-Stellen in seiner Datei-Tabelle als Änderung.
Die Eröffnung der Welle ist keine Bedingung.

**Reihenfolge:** slice-501 bis slice-506 starten erst, wenn dieser Slice in `done/` liegt; die Bedingung steht in §4
dort.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung ändert eine Signatur von
  `ProvisioningTarget`; dann trennt der Planner Festlegung und Bau.
- `in-progress` → `open` (blockiert): Ein Ziel, das das Lastenheft zusagt, erlaubt keinen Weg des Belegs, und der
  Operator hat über die Grenze noch nicht entschieden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Festlegung steht auf `main`, die ADR ist `Accepted`, §3 von slice-501 bis slice-506 führt die Pflichtfälle,
Spec-Review und Verifikation liegen vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- An einem Cloud-Ziel lässt sich das Verhalten nicht messen, und die Dokumentation sagt nichts dazu. — **Ausgang:**
  offen bis zur Closure.
- Die Zahl der Ziele macht den Slice größer als geplant. — **Ausgang:** offen bis zur Closure.
- Dieser Slice hält den Start von slice-501 bis slice-506 auf; bei slice-506 wartet damit auch die Quelle SAP
  SuccessFactors, obwohl die Festlegung allein das Ziel betrifft. — **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Bei der Closure ausfüllen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` ist
verwandt: Auch hier stützt sich eine Festlegung auf ungenanntes Verhalten des Ziels. Ob dieser Fall als Beleg zählt,
entscheidet die Closure.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
