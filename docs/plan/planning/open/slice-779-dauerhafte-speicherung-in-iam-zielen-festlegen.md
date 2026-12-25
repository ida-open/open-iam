# Slice slice-779: Dauerhafte Speicherung in IAM-Zielen festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) · je Ziel
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
[LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) ·
[ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) (Grenze zu `iam`)

**Berührte Spec-Stellen:** Stellen je Ziel, darunter `SPEC-220` (Keycloak), `SPEC-142`, `SPEC-144`, `SPEC-146`,
`SPEC-148`, `SPEC-319` und `SPEC-507` · `SPEC-137` · `SPEC-450` (Vertragsfälle `TGT-CT-*`) · `SPEC-212` (Pflichten des
Betreibers) · `SPEC-057` (`SEC-541`), `SPEC-113` (`THR-520`). Muster, gelesen und nicht geändert: `SPEC-678` Nr. 1
„Dauerhaft gespeicherter Stand“, `PTC-CT-37`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Für jedes Ziel der Fachdomäne `iam`, auch Keycloak, sagt die Spezifikation, unter welcher Einstellung eine
gelesene Änderung einen Absturz des Ziels übersteht, ob der Betreiber das zusichert oder der Connector es belegt, und
was ohne beides gilt. Die Betreiberanleitung nennt die Einstellung.

**Bedrohung (offen, `THR-520`):** Ein Neustart oder Absturz des Ziels nimmt einen verifizierten Entzug zurück, und der
Zugang besteht wieder.

**Herkunft:** [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) regelt andere Fachdomänen und nimmt
`iam` aus; angelegt am 2026-12-25 nach dem
[Review](../../../reviews/2026-12-25-adr-0230-dauerhafte-speicherung-review.md).

**Befund am Text:** Der Keycloak-Connector ist gebaut und gilt nach einem Lesen als verifiziert; welche Einstellung die
Datenbank dahinter braucht, sagt keine Stelle. PostgreSQL darf mit `synchronous_commit = off` laut Hersteller die
letzten Transaktionen bei einem Absturz verlieren. Für die übrigen Ziele ist es nicht untersucht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau der Connectoren und ihrer Fälle — [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md),
  [slice-502](slice-502-ldap-connector-als-provisionierungsziel-bauen.md),
  [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md),
  [slice-504](slice-504-jdbc-connector-als-provisionierungsziel-bauen.md),
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) und
  [slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md); dieser Slice trägt ihnen die Pflichtfälle
  ein.
- Ziele anderer Fachdomänen — entschieden in [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md),
  gebaut in [slice-778](slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md).
- Rückkehr zu einer älteren Sicherung — das zeigt die Bestandsaufnahme.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] Je Ziel nennt die Spezifikation Einstellung, Träger der Zusage und Folge ohne sie; `THR-520` und `SEC-541` nennen
      den Ausgang für `iam`.
- [ ] Die Betreiberanleitung nennt die Einstellung, für Keycloak die der Datenbank.
- [ ] slice-501 bis slice-506 und, soweit nötig, ein Slice zum Keycloak-Connector tragen ihre Pflichtfälle.

### Abnahme- und Closure-Pflichten

- [ ] Spec-Review von Entwurf und ADR gemeinsam vor der Annahme, Report unter `docs/reviews/`
      (`.harness/skills/reviewer.md`), kein Self-Review; danach unabhängige Verifikation der DoD.
- [ ] `make docs-check-host` grün; ändert der Diff mehr als Dokumente, `make gates`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, Stellen je Ziel, `SPEC-212`, `SPEC-220` | update | Einstellung, Träger der Zusage, Folge ohne sie |
| `spec/specification.md`, `SPEC-450`, `SPEC-057`, `SPEC-113`, Historie | update | Vertragsfall, soweit einer nötig ist; Ausgang für `iam` |
| `docs/plan/adr/` samt Index | neu, falls nötig | Entscheidung für `iam`, neben [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) |
| §3 von slice-501 bis slice-506; Slice zum Keycloak-Connector in `open/`, soweit nötig | update / neu | Pflichtfälle je Ziel |
| `docs/user/ziele-und-quellen.md`, Betreiberanleitung zu Keycloak | update | Einstellung, für Keycloak die der Datenbank |
| `docs/reviews/` | neu | Spec-Review und Verifikation |

**Zustandsraum** (Fragen an die Festlegung, keine Antworten):

| Dimension | Stände |
|---|---|
| Ziel | Keycloak mit seiner Datenbank · SCIM · LDAP (OpenLDAP) · Active Directory · JDBC `APPLICATION_TABLES` und `ACCOUNTS_AND_ROLES` · AWS IAM · AWS IAM Identity Center · Azure RBAC · Google · Kubernetes RBAC · HashiCorp Vault · SAP SuccessFactors |
| Träger der Zusage | Ziel speichert vor der Antwort · Einstellung, die der Betreiber zusichert · Einstellung, die der Connector liest · keiner |
| Verlust | Absturz unmittelbar nach dem Lesen · Wechsel auf eine Kopie, die zurückliegt |
| Folge | Entzug · Löschen · Anlage |

Zu bilden sind mindestens Ziel × Träger und Verlust × Folge. Der Architect schreibt die Zellen mit Ausgang und roter
Mutation vor der Normänderung hierher und streicht eine allein mit Grund.

**Belege je Ziel:** Hat ein Ziel eine gepinnte Testinstanz, belegt eine Probe an ihr das Verhalten. Sonst genügt die
Dokumentation des Herstellers mit Fundstelle; die Spezifikation nennt das dann als vorausgesetztes Verhalten des Ziels.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat die Arbeit an diesem Slice freigegeben (am 2026-12-25 allein die
Anlage), und kein Slice in `in-progress/` führt eine der berührten Spec-Stellen in seiner Datei-Tabelle als Änderung;
das betrifft auch [slice-730](slice-730-verschwiegenes-beim-lesen-von-iam-zielen-festlegen.md). Die Eröffnung der Welle
ist keine Bedingung.

**Reihenfolge:** slice-501 bis slice-506 starten erst, wenn dieser Slice in `done/` liegt; die Bedingung steht in §4
dort. Er wartet nicht auf `blf-provisioning`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Keycloak geht als eigener Slice voraus, weil sein Connector
  schon gebaut ist.
- `in-progress` → `open` (blockiert): Die Festlegung für `iam` braucht einen Satz in
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung). Er geht ihr vor, und der Nutzer hat noch nicht
  entschieden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Festlegung steht auf `main`, eine nötige ADR ist `Accepted`, §3 von slice-501 bis slice-506 führt die Pflichtfälle,
Spec-Review und Verifikation liegen vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Zu einem Cloud-Ziel nennt der Anbieter keine Zusage. — **Ausgang:** offen bis zur Closure.
- Bis dahin gilt ein Entzug in Keycloak nach dem Lesen als verifiziert, auch wenn dessen Datenbank ihn bei einem Absturz
  verlieren kann. — **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Bei der Closure ausfüllen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` ist
verwandt: Auch hier stützt sich eine Festlegung auf ungenanntes Verhalten des Ziels. Ob dieser Fall als Beleg zählt,
entscheidet die Closure.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
