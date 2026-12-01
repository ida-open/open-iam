# Slice slice-037-successfactors-quelle-und-ziel: SAP SuccessFactors als führende Quelle und Zielsystem

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md).

**Berührte Spec-Stellen:** neu `SPEC-505` bis `SPEC-509`,
[LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) und
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) als Verfeinerung;
geändert `SPEC-057`, `SPEC-067`, `SPEC-110`, `SPEC-113`, `SPEC-121`, `SPEC-125`, `SPEC-137` bis `SPEC-141`, `SPEC-150`,
`SPEC-155`, `SPEC-212`, `SPEC-225`, `SPEC-234`, `SPEC-279`, `SPEC-280`, `SPEC-299`, `SPEC-307`, `SPEC-356` bis
`SPEC-359`, `SPEC-365`, `SPEC-408`, `SPEC-450` bis `SPEC-453`, `SPEC-500`; Sicht `ARC-113`, `ARC-114`.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lastenheft, Spezifikation und Sicht sagen SAP SuccessFactors als führende Quelle und als Zielsystem zu.

Entschieden vom Nutzer am 2026-12-01: in Lastenheft und Spezifikation aufnehmen, lesen und zurückschreiben.

Festlegungen der ausführenden Session, dem Nutzer genannt, widerrufbar:

- Zweiter ausgelieferter Quell-Adapter neben CSV und ein weiterer Connector.
- Zurückschreiben ändert allein Angaben an vorhandenen Personen (etwa dienstliche E-Mail-Adresse, Benutzername); es
  legt keine Beschäftigten an, deaktiviert und löscht keine.
- Kein Kreislauf: Was die Quelle führt, schreibt der Connector nicht, und was er schreibt, führt die Quelle nicht.
- Anmeldung allein über OpenID Connect oder OAuth 2.0.
- Testumgebung ist eine Attrappe, bis es einen Test-Mandanten gibt.

Festlegungen der ausführenden Session im Lauf, widerrufbar; der Nutzer kann widersprechen:

- Abschwächungen im Lastenheft, allein für SAP SuccessFactors mit dem ausgelieferten Connector:
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (seine Konten hindern das Löschen
  einer Identität in `DELETED` nicht),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Gründe und Löschfrist wirken dort
  nicht, auch nicht die Sicherheitssperre) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (das Entfernen eines Werts ist dort kein
  erfasster Entzug).
- Voraussetzung ist ein Mandant mit Employee Central (Empfehlung der Session): Grundmenge, Eintritt, Austritt und der
  Ausschluss von Angehörigen und Bewerbern stützen sich auf dessen Objekte. Ohne sie scheitern Lauf, Auftrag und
  Bestandsaufnahme; ein leerer Erfolg entsteht nicht.

Beleg: SAP SuccessFactors API Reference Guide, Stand 2H 2026 (2026-11-13), abgerufen 2026-12-01 von
<https://help.sap.com/doc/a7c08a422cc14e1eaaffee83610a981d/2611/en-US/SF_HCM_OData_API_DEV.pdf>:

- Anmeldung, Basic Auth abgekündigt (S. 13, 30).
- `upsert` wirkt ohne Angabe inkrementell; `purgeType=full` löscht alle Zeitscheiben eines Satzes (S. 160). Der
  Connector sendet es nie.
- Ohne Datumsangabe gilt der heutige Stand; Historie und Zukunft brauchen `fromDate`/`toDate` (S. 646).
- Serverseitige Paginierung für den Vollbestand (S. 139, 664); Ratengrenzen und `429` (S. 40, 262); höchstens 1000
  Sätze je `upsert` (S. 262).
- `$metadata` nennt je Objekt und Feld, was änderbar ist (S. 93).

Offen: Bestimmung der dienstlichen und der Hauptadresse in `PerEmail`, Schreibweg des Benutzernamens, Konfiguration
des Mandanten, Test-Mandant.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Code, Attrappe und Läufe gegen SuccessFactors — der Adapter-Slice der Welle baut sie.
- Weitere HR-Systeme — nicht entschieden.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Das Lastenheft sagt Quelle und Ziel mit Akzeptanzkriterien zu; die Aussage „genau ein Quell-Adapter“ ist
      angepasst.
- [x] Spezifikation, Sicht und ADR legen Anmeldung, Lesen, Zurückschreiben, Grenzen, gesperrte Felder, Prüffälle und
      Testumgebung fest; jede Aussage über SuccessFactors hat einen abgelegten Beleg oder ist offen genannt.
- [x] Anwenderdoku zu Quelle und Ziel in `docs/user/`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` (0.92.0), `spec/specification.md`, `spec/architecture.md` | update | Quelle und Ziel |
| `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md`, `docs/plan/adr/belege/0066/` | neu | Entscheidung und Belege |
| `docs/plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md`, `docs/plan/adr/README.md` | update | zweiter Quell-Adapter, Index |
| `docs/plan/planning/in-progress/roadmap.md` | update | Artefakte der Adapter-Welle |
| `docs/user/` | update | Quelle anbinden, Zurückschreiben, Rechte |

Tests: [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[LH-QA-41](../../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e).

Kein Code, keine Testdatei; geprüft wird mit `make gates` und `make doc-trace`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-001` und `slice-035` liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Quelle und Ziel werden zwei Slices.
- `in-progress` → `open` (blockiert — Carveout?): Die Regeln für Zielsysteme lassen ein Ziel nur zum Ändern nicht zu,
  und eine Ausnahme im Lastenheft ist nicht entschieden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ohne Test-Mandant bleiben Zusagen über das Verhalten von SuccessFactors unbelegt; beim Zurückschreiben kann eine
  falsche Annahme Daten im HR-System ändern. — **Ausgang:** weiter offen: →
  `BEO-ALL/empfehlung-auf-ungepruefter-annahme`; die offenen Annahmen führt die Spezifikation, der Adapter-Slice der
  Welle braucht einen Test-Mandanten.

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

- **Was hat funktioniert:** Das Handbuch als lokaler Beleg mit abgelegten Auszügen.
- **Was ging anders als geplant:** Die Vorgabe der ausführenden Session zum Austrittsdatum erzeugte ein neues HIGH
  (N1 der Nachschau); die Korrektur dazu ist nicht reviewt.
- **Offen im Bericht:** die MEDIUM und LOW des ersten Reviews außer M1, M8, M9 sowie N4 der Nachschau; sie liest der
  Slice, der den Adapter baut.
- **Reviews:** `docs/reviews/2026-12-01-slice-037.md`, `docs/reviews/2026-12-01-slice-037-nachschau.md`. Ein eigener
  Verifikationslauf fand nicht statt.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Verhalten von SuccessFactors, das nur ein Test-Mandant belegt.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-037.md` ergänzt in
  `BEO-ALL/korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine.
- **Risiken aus §6:** siehe §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/empfehlung-auf-ungepruefter-annahme`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
