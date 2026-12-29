# Slice slice-747: Texte von außen, die ein Audit-Ereignis nicht führen kann, je Vertrag festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)

**Berührte Spec-Stellen:** `SPEC-440` Nr. 6 d) (Zeichen eines Ereignisses) · `SPEC-442` Nr. 3 · `SPEC-123` e) ·
`SPEC-300` Nr. 2 e) · `SPEC-301` Nr. 4 · `SPEC-308` Nr. 1 · `SPEC-357` Nr. 2 · `SPEC-440` Nr. 4 b) · `SPEC-554` ·
`SPEC-647` · `SPEC-649` Nr. 4. Welche davon sich ändern, legt der Architect fest.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für jeden Vertrag, der einen Text von außen in ein Audit-Ereignis übernimmt, nennt die Spezifikation
Fehlercode, Stelle in der Prüfreihenfolge und Inhalt des Ereignisses, und der Code folgt ihr.

**Herkunft:** [Review](../../../reviews/2026-12-24-spec-382-aussteller-review.md). Für den Sicherheitskontext, die
Freigeberschlüssel, die Zuordnung eines Principals und den Aussteller des OIDC-Adapters steht die Festlegung schon; für
die übrigen Texte fehlt sie. Geprüft am 2026-12-24 in `open/`, `next/`, `in-progress/` und `done/`: Kein Plan trägt sie.

**Reihenfolge:** Zuerst legt der Architect fest und lässt es prüfen, dann gibt der Nutzer die Festlegung frei, dann wird
gebaut. Bis dahin entsteht kein Code.

**Eingang, nicht vollständig:**

- `principalId` in `IssuerRejectionPort.record` (`SPEC-300` Nr. 2 e))
- `targetId`
- `createdBy` der Vertrauenskonfiguration (`SPEC-554`)
- Kennungen in Schreibanfragen der Objektports (`SPEC-123` e))
- `accessId`, Subjekt und Ressource (`SPEC-647`)
- `signalId` (`SPEC-649` Nr. 4)
- `owners` und `approvers` einer Rolle (`SPEC-308` Nr. 1)
- Diese Festlegung steht schon (`SPEC-123` c)); hier wird sie gebaut, je rot unter „leere `id`“. `objectRef.id` ist
  `-` statt leer bei:
  - abgewiesener Anlage eines Objekts oder einer Relation (`E2E-033`; `ObjectRejectionTarget`),
  - Abweisung eines Regelpakets ohne `packageId` (`RulePackageCatalog`).

  Bei `ISSUER_TENANT_REJECTED` ohne `tenantId` bleibt `id` leer (`SPEC-300` Nr. 2 e), `IRP-SC-01`). Schon
  gespeicherte Ereignisse ändert niemand.

**Vorgabe:** Bestehende Festlegungen gehen vor: `SPEC-300` Nr. 2 e), `SPEC-301` Nr. 4 (`invalid`), `SPEC-357` Nr. 2,
`SPEC-440` Nr. 4 b).

**Bis dahin:** Lässt sich ein verlangtes Ereignis nicht schreiben, gilt `SPEC-442` Nr. 3: `PERSISTENCE_UNAVAILABLE`,
nichts geändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein ungültiger Principal im Sicherheitskontext —
  [slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md).
- Keine Zeichen in Freigeberschlüsseln —
  [slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md)
  Nr. 12.
- Kein `LINK` eines Principals — [slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md).
- Kein Aussteller in der Konfiguration des OIDC-Adapters —
  [slice-511](slice-511-providerneutrale-authentisierung-bauen.md).
- Kein Code eines Vertrags, den noch kein Slice gebaut hat — die Festlegung gilt, und seine Zelle geht mit Kennung an
  den Slice, der ihn baut.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festlegung:** Eine Tabelle in §3 nennt jeden Text von außen, der in ein Ereignis eingeht, mit Code, Reihenfolge
      und Inhalt des Ereignisses; die Spezifikation legt das je Vertrag fest, geprüft und vom Nutzer freigegeben.
- [ ] **Bau:** Jede Zeile der Tabelle hat danach eine Zelle mit roter Mutation; die gebauten Verträge folgen der
      Festlegung, die übrigen nennen den Slice, der sie trägt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `spec/specification.md` | update | Festlegung je Vertrag, durch den Architect, eigener Commit mit Review |
| `docs/plan/planning/open/slice-747-texte-von-aussen-im-audit-ereignis-je-vertrag-festlegen.md` | update | Tabelle der Texte, Matrix und Dateien des Baus nach der Festlegung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Dateien des Baus stehen erst mit der Festlegung fest; §3 führt sie vor `next` → `in-progress` (§4).

**Matrix:** folgt aus der Tabelle der Festlegung, je Zeile eine Zelle mit Teststufe und roter Mutation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Festlegung** (in `open/`, ohne Code): kann jederzeit beginnen; der Architect erhebt die Texte am Code und an der
Spezifikation, nicht allein aus dem Eingang in §1.

**Einplanung** (`open` → `next`): Die Festlegung ist geprüft, vom Nutzer freigegeben und liegt auf `main`; §3 führt
Tabelle, Dateien und Matrix, und die Zellen noch nicht gebauter Verträge stehen in den Plänen ihrer Slices.

**Start** (`next` → `in-progress`): `wave-004-kern` liegt in `done/`, das Planreview liegt unter `docs/reviews/` und ist
eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** [slice-745](../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) baut
`IssuerRejectionPort`. Liegt die Festlegung zu `principalId` vor seinem Start auf `main`, übernimmt er die Zelle.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau ändert mehr Verträge, als ein Review trägt; je Modul
  entsteht ein eigener Slice.
- `in-progress` → `open` (blockiert): Ein Vertrag nimmt einen Text auf, den die Tabelle nicht nennt; der Architect
  ergänzt ihn.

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

- Ein Text von außen fehlt in der Tabelle; seine Abweisung endet mit `PERSISTENCE_UNAVAILABLE`, und es ändert sich
  nichts. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); welche Module der Bau ändert, folgt aus der
Festlegung.

**Vorgelagert — offene Beobachtungen sichten:** beim Start gegen das [Register](../observations/README.md); vorgemerkt
ist `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
