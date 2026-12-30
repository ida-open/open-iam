# Slice slice-793: Bestätigung unbekannter Urheber in der Referenzanwendung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` ([Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 d).

**Berührte Spec-Stellen:** `SPEC-994` Nr. 8, 9 und 11 (`CNF-07`) · `SPEC-399` und `SPEC-402` Nr. 6 (`CAU-E2E-22`) ·
`SPEC-348` Nr. 1 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** In der Referenzanwendung bestätigen zwei Personen nach einem Restore die Stände mit unbekannten Urhebern.
Danach wirkt ein Prozess wieder, nur nicht zum Vorteil der beiden.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md), F-4): aus
[slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).

**Welle:** nach [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und vor
[slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md), der die Bestätigung in `CAU-E2E-21` e) nutzt. Der
Nutzer hat die Verschiebung nach `wave-005-iam` nach Angabe des Koordinators am 2026-12-25 bestätigt.

**Ist:** Die Basiskomposition übergibt keinen `SystemRoleProvider`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Port und kein Anwendungsfall — [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).
- Kein Speichervertrag —
  [slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
- Kein `CAU-E2E-21` e) nach der Bestätigung —
  [slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md).
- Kein REST-Zugang — die Referenzanwendung hat noch keinen; ihn baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Bindung:** Die Basiskomposition bindet Port, Inhalte und `SystemRoleProvider` mit zwei Personen je Mandant (D1,
      D2).
- [ ] **Durchstich:** `CNF-07` und `CAU-E2E-22` laufen in `make e2e-embedded` (D1, D2).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] **E2E-Szenarien:** `POL-E2E-003` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht. Das gilt allein, wenn dieser Slice den `SystemRoleProvider` als erster von
      [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md),
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) und
      [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) in die Basiskomposition einbindet;
      sonst entfällt die Zeile mit Verweis auf den ersten.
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
| `Basiskomposition.kt` | update | `SystemRoleProvider`, Port und Inhalte der IAM-Module; [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) und [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) nutzen den Provider |
| `referenzanwendung/src/durchstich/` | neu | D1, D2 und die Teilfälle von `POL-E2E-003` |
| `docs/user/`, `docs/referenzanwendung/` | update | Bestätigen nach einem Restore, Grenze im kleinen Mandanten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 5 Kotlin-Dateien, davon 1 im Hauptcode.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| D1 | `CNF-07`: Restore mit angewandtem Löschprotokoll; ein Prozess weist vor und nach der Bestätigung des betroffenen Objekts zu | vorher keine Zuweisung, nachher genau eine | E2E | Zuweisung geschieht vor der Bestätigung; sie bleibt danach aus |
| D2 | `CAU-E2E-22`: nach der Bestätigung durch V und F ergäbe ein Prozess eine Rolle an eine Identität von V | keine Rolle, `OWN_ADVANTAGE_REJECTED` auditiert; aus der Bestätigung weder Ereignis noch Auftrag | E2E | V geht nicht in die Urheber ein |

Die Teilfälle von `POL-E2E-003` trägt §3 vor dem Start ein, wenn dieser Slice den `SystemRoleProvider` als erster
bindet.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-994` Nr. 8: beide sind Urheber | D2 |
| Nr. 9: Stand nach einem Restore | D1 |
| `CNF-07`; `CAU-E2E-22` | D1; D2 |
| [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), Fitness Function (`make e2e-embedded`) | D1, D2 |
| DoD Bindung / Durchstich | D1, D2 / D1, D2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Planreview dieses Slice ist eingearbeitet.

**Start** (`next` → `in-progress`): [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `Basiskomposition.kt` (Ort: die Pläne in `in-progress/`),
namentlich [slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md). Der Nutzer gibt
den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `POL-E2E-003` geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Der Restore der Referenzanwendung hinterlässt keinen Stand mit `unknown`; der
  Architect entscheidet, wie `CNF-07` entsteht.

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

Keine offenen Risiken.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
