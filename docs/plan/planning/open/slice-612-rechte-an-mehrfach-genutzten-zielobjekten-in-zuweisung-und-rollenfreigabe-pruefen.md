# Slice slice-612: Rechte an mehrfach genutzten Zielobjekten in Zuweisung und Rollenfreigabe prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) g) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) n) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f) ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md)

**Berührte Spec-Stellen:** `SPEC-309` Nr. 8 a) bis f) · `SPEC-357` Nr. 7 · `SPEC-308` Nr. 3 f) · `SPEC-341` Nr. 1 i) ·
`SPEC-440` Nr. 6 · `SPEC-386` Nr. 6 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Niemand gibt allein Rechte an einem Zielobjekt, das mehrere nutzen, oder an einem Service-Account: Die direkte
Zuweisung einer solchen Rolle und die Freigabe einer Rollenänderung, die ihr solche Rechte gibt, enden mit
`ROLE_APPROVAL_REQUIRED`.

**Herkunft:** Befund zu `MultiUserTargetPermissions` beim Schnitt von
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md): kein Slice trug die Umsetzung. Es gibt noch kein
Release.

**Warum ein eigener Slice:** `MultiUserTargetPermissions` ist heute allein ein Vertrag, und `OperatorDeclarations` fehlt
ganz; die Zuweisungsschranke prüft nur `approvalRequired`. Dieser Slice baut beide Verträge und die zwei Prüfungen in
`open-iam-access`; die zwei Prüfungen in `open-iam-provisioning` und die E2E trägt
[slice-613](slice-613-rechte-an-mehrfach-genutzten-zielobjekten-in-abbildung-und-zuordnung-pruefen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüfung bei der Freigabe einer Abbildung und beim Zuordnen eines Service-Accounts —
  [slice-613](slice-613-rechte-an-mehrfach-genutzten-zielobjekten-in-abbildung-und-zuordnung-pruefen.md).
- Keine Antwort des Connectors, ob eine Klasse mehrfach genutzt wird — `checkMapping` baut
  [slice-247](slice-247-connector-mapping-und-sichtbarkeitsfenster.md).
- Kein registriertes `account` in der Basiskomposition —
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Verträge:** `OperatorDeclarations` steht in `blf-api` und liest in `blf-security` den übernommenen Stand der
      Bindungen. `open-iam-provisioning` setzt `MultiUserTargetPermissions` nach `SPEC-309` Nr. 8 a) und b) um; die
      Basiskomposition bindet beide.
- [ ] **Zuweisungsschranke:** Jede direkte Zuweisung einer genehmigungspflichtigen Rolle wird abgewiesen: durch einen
      Principal, aus einem Prozess, geplant und ohne eingebundene Governance. Der Stand bleibt unverändert, und die
      Abweisung ist auditiert. Eine Zuweisung aus einer genehmigten Anfrage gelingt.
- [ ] **Rollenfreigabe:** Bekäme eine Rolle mit nicht beendeter direkter Zuweisung solche Rechte, wird `APPROVE`
      abgewiesen, und der Vorschlag bleibt `PENDING`. Gleichzeitig mit einer direkten Zuweisung gelingt höchstens eine
      von beiden.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `blf/ports/blf-api/src/main/` | update | `OperatorDeclarations` mit `singleHolder` und `targetSettings`; Signaturstand |
| `blf/core/blf-security/src/main/` | neu | Umsetzung aus dem übernommenen Stand; ohne Stand, auch nach einem Restore, gilt keine Erklärung |
| `iam/application/open-iam-provisioning/src/main/` | neu | `MultiUserTargetPermissions`: wirksame Abbildung mit `identityOnMultiUserClass`, `serviceAccount` am Konto und an der offenen Zuordnung. Den gespeicherten Wert aus `checkMapping` ergänzt dieser Slice, soweit `slice-247` es nicht tut |
| `iam/application/open-iam-access/src/main/` (`AssignmentGate.kt`, Umsetzung von `RoleCatalog` aus slice-507) | update | Prüfung über `approvalRequired` hinaus; Rechtezähler geteilt bzw. mit `ADVANCE` als erste Anweisung |
| `Basiskomposition.kt` | update | Bindung beider Verträge; ohne registriertes `account` hat keine Rolle solche Rechte |
| `blf/testing/blf-testing/`, `iam/testing/open-iam-testing/` | update | Doubles, Vertragsfälle beider Verträge und der Rollenfreigabe |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Mehrnutzerziel | Klasse mehrfach genutzt oder nicht; mit und ohne Erklärung; andere Klasse als die erklärte; Name mit leerem und nicht leerem `grants` | Erklärung nicht gelesen; Erklärung eines anderen Ziels zählt; Positivliste oder `accountRule` zählt mit |
| Service-Account | Konto mit `serviceAccount`; allein offene Zuordnung; keines von beiden; zwei Identitäten | offene Zuordnung übergangen; Rechte gelten für jede Identität |
| Schranke | je Weg der Zuweisung mit genehmigungspflichtiger und freier Rolle; Zuweisung aus Anfrage | ein Weg prüft allein `approvalRequired`; Anfrage wird abgewiesen |
| Rollenfreigabe | direkte Zuweisung nicht beendet, noch nicht begonnen, beendet; Zuweisung aus Regel und aus Anfrage | noch nicht begonnene Zuweisung zählt nicht; Vorschlag verlässt `PENDING` |
| Gleichzeitigkeit (Integration) | Freigabe und direkte Zuweisung in beiden Reihenfolgen | Rechtezähler nicht als erste Anweisung oder nur geteilt genommen |
| Port | `account` registriert und Vertrag nicht gebunden | Start läuft durch |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md),
[slice-247](slice-247-connector-mapping-und-sichtbarkeitsfenster.md) und
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) liegen in `done/`, und kein Slice in
`in-progress/` nennt in §3 `AssignmentGate.kt` oder `Basiskomposition.kt`.

**Bindung nach außen:**
[slice-613](slice-613-rechte-an-mehrfach-genutzten-zielobjekten-in-abbildung-und-zuordnung-pruefen.md) startet erst,
wenn dieser Slice in `done/` liegt, und mit ihm [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `OperatorDeclarations` mit seiner Umsetzung geht als eigener Slice voraus; er
  braucht keinen der Vorgänger.
- `in-progress` → `open` (blockiert): Ein Weg der Zuweisung geht an der Zuweisungsschranke vorbei; der Architect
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

- Zwischen der Closure von `slice-507` und diesem Slice prüft keine Rollenfreigabe diese Rechte. Wirksam wird das erst
  mit registriertem `account`, also mit `slice-609`, der danach liegt — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-security`,
`open-iam-access`, `open-iam-provisioning` und die Basiskomposition.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Wege, auf denen
eine Zuweisung genehmigungspflichtig wird).

Alle berührten Sub-Areas GF.
