# Slice slice-060: Konto und Sollzustand der Provisionierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md).

**Berührte Spec-Stellen:** `SPEC-341` · `SPEC-225` · `SPEC-340` · `SPEC-253` · `SPEC-451` · `SPEC-365`

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-060.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Sollzustand eines Kontos folgt dem Lebenszyklus der Identität (`SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2 und
3), zuerst, weil sonst ein Konto nach dem Austritt aktiv bliebe. Dazu ist das Konto ein Objekt `account` mit
`everManaged`, das Paar trägt die externe Kennung allein für Subjekte ohne `account` (`SPEC-451` Nr. 4, `SPEC-253` Nr.
10), und eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene (`SPEC-365`).

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-4, R-5, R-6, R-8, R-28 und R-29 auf
(R-28, R-29: Review der Closure von `wave-010-durchstich` F-2).

Dazu M-6 des Berichts zu `slice-015`: `SPEC-451` Nr. 3 und `SPEC-225` Nr. 3 b) lesen „unbekannter Ausgang“ verschieden;
bei verzögerter Sichtbarkeit kann der entziehende Auftrag die Zuordnung noch nicht sehen und ohne Aufruf als verifiziert
gelten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übergänge des Lebenszyklus in `open-iam-identity` (Austritt, Sperre) — `wave-005-iam`; hier liest die Provisionierung
  den Zustand.
- Erstübernahme fremder Konten über den Eigentumsnachweis hinaus (`SPEC-365` übrige Nummern) — `wave-005-iam`.
- Deaktivieren als Entzug nach einer Abweisung — `slice-054`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `DesiredStateRecorder` liest Zustand und Grund über `IdentityDirectory` (`SPEC-341` Nr. 1 a)) und leitet den
      Sollzustand nach `SPEC-225` Nr. 2 und 3 ab; Fall mit einer Identität in `DISABLED`, deren Konto deaktiviert wird,
      rot unter Mutation. Ein Abgleichsmerkmal ohne Wert erzeugt den Auftrag nach `SPEC-340` Nr. 7 d). Der Auftrag
      trägt `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds` und die `correlationId` der Mutation
      (`SPEC-451`, `SPEC-119` Nr. 3). `SPEC-451` Nr. 3 und `SPEC-225` Nr. 3 b) lesen „unbekannter Ausgang“ gleich (M-6);
      Fall mit verzögerter Sichtbarkeit: Ein entziehender Auftrag ohne gesendeten Aufruf gilt nicht als verifiziert.
- [ ] Das Konto ist `account` nach `SPEC-253` Nr. 10 mit `everManaged`; das Paar führt die externe Kennung allein für
      Subjekte ohne `account` (`SPEC-451` Nr. 4). Die Zuordnungen des Sollzustands kommen aus `permissions` der
      Rolle (`SPEC-308` Nr. 1 a), `SPEC-253` Nr. 10 a)), nicht aus einer Funktion der Komposition.
- [ ] Eine Anlage mit verlorener Antwort erkennt der nächste Versuch über den Eigentumsnachweis als eigene (`SPEC-365`)
      statt mit `SCOPE_VIOLATION` in Quarantäne; Fall mit verlorener Antwort; `make durchstich`, `make
      durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning` (`DesiredStateRecorder`, `OrderProcessor`, `ProvisioningOrder`) | update | Sollzustand, Konto, Eigentumsnachweis |
| `open-iam-identity` | update | Umsetzung von `IdentityDirectory` (Zustand und Grund) |
| Schema der Referenzanwendung, Tests | update | `account`, Paar, Fälle |

Ansatz:

- Ist `IdentityDirectory` noch nicht deklariert, deklariert der Slice ihn im Umfang von `SPEC-341` Nr. 1 a), soweit der
  Sollzustand ihn liest; `wave-002-ports` übernimmt die Deklaration in den Signaturstand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md` in
`done/`), und `slice-054` liegt in `done/`; beide ändern `OrderProcessor.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `account` verlangt mehr als die Felder, die der Weg liest;
  DoD Punkt 2 geht dann in einen eigenen Slice, Punkt 1 liefert der Slice trotzdem.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt `IdentityDirectory` anders fest.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
