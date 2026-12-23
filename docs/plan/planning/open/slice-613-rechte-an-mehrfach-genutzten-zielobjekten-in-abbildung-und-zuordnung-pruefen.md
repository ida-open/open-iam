# Slice slice-613: Rechte an mehrfach genutzten Zielobjekten in Abbildung und Zuordnung prüfen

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
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) ·
[ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md)

**Berührte Spec-Stellen:** `SPEC-309` Nr. 8 d) und e) · `SPEC-408` Nr. 5 b) und Nr. 7 a) · `SPEC-364` Nr. 4 · `SPEC-317`
(`GOV-E2E-042`) · `SPEC-057` (`SEC-81`) — gelesen, nicht geändert.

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

**Ziel:** Auch die Freigabe einer Abbildung und das Zuordnen eines Service-Accounts geben niemandem ohne Genehmigung
solche Rechte. `GOV-E2E-042` und `SEC-81` belegen alle vier Stellen.

**Herkunft:** Befund zu `MultiUserTargetPermissions` beim Schnitt von
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md); von
[slice-612](slice-612-rechte-an-mehrfach-genutzten-zielobjekten-in-zuweisung-und-rollenfreigabe-pruefen.md) getrennt,
weil beide Hälften zusammen mehr als drei Liefer-Punkte haben. Es gibt noch kein Release.

**Warum ein eigener Slice:** Beide Prüfungen liegen in `open-iam-provisioning` und fragen über `UnapprovedAssignments`
zurück; die E2E braucht dazu Anfragen und einen Start mit `account`.
[slice-612](slice-612-rechte-an-mehrfach-genutzten-zielobjekten-in-zuweisung-und-rollenfreigabe-pruefen.md) liefert die
Rechte selbst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an Zuweisungsschranke und Rollenfreigabe —
  [slice-612](slice-612-rechte-an-mehrfach-genutzten-zielobjekten-in-zuweisung-und-rollenfreigabe-pruefen.md).
- Kein Lauf in der weiteren Komposition —
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md); `SEC-81` gilt für beide.
- Kein registriertes `account` im Betrieb der Basiskomposition —
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md). Die E2E übergibt ihre Registry.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Freigabe der Abbildung:** Machte die vorgelegte Abbildung eine nicht beendete direkte Zuweisung
      genehmigungspflichtig, endet `APPROVE` mit `ROLE_APPROVAL_REQUIRED`. Die Änderung bleibt `PENDING`, und es
      entsteht kein Auftrag; nach dem Entzug gelingt sie.
- [ ] **Zuordnen eines Service-Accounts:** Führt die Identität eine solche Zuweisung, wird die ganze Anfrage abgewiesen,
      und nichts entsteht. Gleichzeitig mit einer direkten Zuweisung gelingt höchstens eine von beiden.
- [ ] **Nachweis:** `GOV-E2E-042` und `SEC-81` laufen vollständig in `make e2e-embedded`.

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
| `iam/application/open-iam-provisioning/src/main/` (Umsetzung von `TargetConfiguration` aus slice-507, Zuordnen aus slice-510) | update | Prüfung über `MultiUserTargetPermissions` und `UnapprovedAssignments`; Rechtezähler mit `ADVANCE` als erste Anweisung |
| `iam/testing/open-iam-testing/` | update | Fake-Zielsysteme mit Gruppen-, Rollen-, Dienstkonten- und Benutzerklasse und mit `serviceAccount` je Konto; Vertragsfälle |
| `referenzanwendung/src/durchstich/` | neu | `GOV-E2E-042` und `SEC-81` mit Fehlerinjektion für die Gleichzeitigkeit |
| Integrationsfälle von `blf-persistence-postgresql` | update | Beide Reihenfolgen am Rechtezähler, soweit die Fälle aus slice-612 sie nicht schon belegen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Abbildung | Ziel wird Mehrnutzerziel; Ziel ist Service-Account-Ziel der Identität; Rolle bekommt oder verliert Rechte; Entzug und erneute Freigabe | geprüft wird die bisherige statt der vorgelegten Abbildung; Auftrag entsteht trotz Abweisung |
| Zuordnen | Eintrag mit und ohne `serviceAccount`; Zuweisung direkt, aus Regel, aus Anfrage; mehrere Einträge, einer unzulässig | nur der unzulässige Eintrag fällt weg; Regelzuweisung zählt nicht |
| Gleichzeitigkeit | Freigabe bzw. Zuordnen gegen direkte Zuweisung, je beide Reihenfolgen | Prüfung vor dem Rechtezähler |
| Erklärung des Betreibers | Rücknahme mit bestehender Zuweisung; ein Principal versucht, sie abzugeben | Rücknahme wird abgewiesen; ein Weg für Principals besteht |
| Klassenwechsel | von der Mehrnutzerklasse auf die Benutzerklasse bei vorhandenem Konto, auch nach Entfernen und erneutem Binden | Wechsel wird freigegeben |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-612](slice-612-rechte-an-mehrfach-genutzten-zielobjekten-in-zuweisung-und-rollenfreigabe-pruefen.md),
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
[slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) und
[slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) (Entfernen eines Ziels, für `GOV-E2E-042`)
liegen in `done/`, und kein Slice in `in-progress/` ändert `open-iam-provisioning`.

**Bindung nach außen:** [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) startet erst, wenn dieser
Slice in `done/` liegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Freigabe der Abbildung und Zuordnen gehen in je einen Slice; die E2E folgt dem
  zweiten.
- `in-progress` → `open` (blockiert): Die E2E kann die Basiskomposition nicht mit übergebenem `account` starten; dann
  zieht der Planner den dritten Liefer-Punkt hinter `slice-609`.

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

- `GOV-E2E-042` verlangt Fehlerinjektion an zwei Stellen und Fake-Zielsysteme mit vier Klassen; der Aufbau kann den
  dritten Liefer-Punkt sprengen — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
`open-iam-testing` und die E2E der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Wege, auf denen
eine Zuweisung genehmigungspflichtig wird).

Alle berührten Sub-Areas GF.
