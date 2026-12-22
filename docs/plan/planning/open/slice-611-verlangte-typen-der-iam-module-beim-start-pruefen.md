# Slice slice-611: Verlangte Typen der IAM-Module beim Start prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle; Vorgänger liegen in `wave-014-nachtraege-am-kern` und `wave-005-iam`).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [ADR-0002](../../adr/0002-code-first-objektmodell.md)

**Berührte Spec-Stellen:** `SPEC-253` Nr. 11 · `SPEC-428` Nr. 3 b) · `SPEC-368` — gelesen, nicht geändert.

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

**Ziel:** Fehlt einem eingebundenen IAM-Modul ein Typ, den es verlangt, endet die Initialisierung mit
`TYPE_REGISTRATION_INVALID` und der `typeId` in `parameter`, vor dem ersten Zugriff auf die Datenhaltung.

**Herkunft:** [wave-004-kern](../wave-004-kern.md) §Anschlussbedingungen aus der Roadmap und der Hinweis des Architects
vom 2026-12-22; ein Träger fehlte. Es gibt noch kein Release.

**Warum ein eigener Slice:** Die Prüfung gibt es heute nicht: Die Basiskomposition startet mit `open-iam-access`, ohne
dass `role` registriert ist. [wave-004-kern](../wave-004-kern.md) nennt sie nur mit dem Trigger „Slice, der
`FrameworkLifecycle` baut“; [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) hat dafür
keinen Liefer-Punkt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umsetzung von `FrameworkLifecycle` —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- Keine neuen Typen in der Basiskomposition —
  [slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md) und
  [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md).
- Keine Prüfung der Ports — sie steht in `SPEC-428` Nr. 3 a) und läuft vorher.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Erklärung:** Jedes IAM-Modul nennt die Typen, die es nach der Tabelle in `SPEC-253` Nr. 11 verlangt,
      `open-iam-provisioning` abhängig von `identity`.
- [ ] **Prüfung:** Die Initialisierung in `blf-engine` prüft sie nach der Registrierung und vor der Verbindung; der
      kleinste Satz nach Nr. 11 a) startet.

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
| `blf/ports/blf-api/src/main/` | update | Erklärung der verlangten Typen am Teilnehmer der Initialisierung; Signaturstand |
| `blf/core/blf-engine/src/main/` | update | Prüfung im Schritt b) der Initialisierung |
| `iam/application/open-iam-identity/src/main/`, `iam/application/open-iam-access/src/main/`, `iam/application/open-iam-governance/src/main/`, `iam/application/open-iam-provisioning/src/main/` | update | Verlangte Typen je Modul, soweit das Modul Hauptcode hat |
| `referenzanwendung/src/main/` | update | Die Komposition reicht die Erklärungen weiter |
| `docs/user/komposition.md` | update | Fehlerbild und Abhilfe |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Je Modul und Typ | jede Zeile der Tabelle, je Typ einmal fehlend; `open-iam-provisioning` mit und ohne `identity` | ein Typ fehlt in der Erklärung; Bedingung `identity` umgekehrt |
| Kleinster Satz | `open-iam-identity` allein mit seinen Typen | Typen eines nicht eingebundenen Moduls verlangt |
| Reihenfolge | fehlender Port und fehlender Typ; ungültige Deklaration und fehlender Typ; fehlender Typ und nicht erreichbare Datenhaltung | Prüfung nach der Verbindung; Prüfung vor den Ports |
| Fehlerform | Code, `parameter`; zwei fehlende Typen | `typeId` fehlt; Name des Moduls statt des Typs |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md)
(Umsetzung von `FrameworkLifecycle`) und [slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) liegen in
`done/`; ohne den zweiten weist die Prüfung den Start der Basiskomposition ab.

**Bindung nach außen:** Kein Slice wartet auf diesen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Erklärung verlangt eine neue Form des Teilnehmervertrags; der Vertrag geht mit
  seinen Doubles voraus.
- `in-progress` → `open` (blockiert): `SPEC-253` Nr. 11 legt nicht fest, welcher von mehreren fehlenden Typen gemeldet
  wird, und die Prüfung kann es nicht offenlassen; der Architect entscheidet.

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

- Der Ausgang bei mehreren fehlenden Typen steht nicht in `SPEC-253` Nr. 11. Vor dem Start nennt §3 die Lesart, etwa den
  kleinsten Namen wie in Nr. 4 f) (4) — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die IAM-Module und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
