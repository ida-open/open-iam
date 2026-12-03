# Slice slice-056: SecretProvider: alle Arten und Anbindung in der Komposition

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
[ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md).

**Berührte Spec-Stellen:** `SPEC-095` · `SPEC-141`

**Verantwortlich:** w3 (Zweig slice-056)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SecretValue` führt die vier Arten nach `SPEC-095` f), und die Basiskomposition nimmt einen `SecretProvider`
an, sodass eine Referenz ohne angebundenen Port die Initialisierung mit `PORT_NOT_CONFIGURED` abbricht (`SPEC-095` f)
(2)).

Löst [CO-007](../../carveouts/CO-007-secretprovider-ohne-arten-und-anbindung.md) auf. Befunde: Review von `slice-041`
F-6 (`SecretValue`) und F-8 (`SecretProvider`), Closure von `slice-041` Liste Nr. 5.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Verwahrung und Rotation der Secrets — `SPEC-095` f) legt sie nicht fest; woher der Provider im Betrieb kommt,
  entscheidet [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 (Dateien des Betriebs), dieser Slice
  folgt ihr.
- Verbindungen der Installation nach `SPEC-267` Nr. 1 und gegenseitige Authentisierung mit `KEY_AND_CERTIFICATE_CHAIN` —
  ihre Adapter bauen `wave-003-persistenz` und `wave-006-adapter`; hier entsteht allein die Art.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `SecretValue` führt `PASSWORD`, `BEARER_TOKEN`, `CLIENT_CREDENTIALS` und `KEY_AND_CERTIFICATE_CHAIN`; keine
      Textform nennt einen Wert (`SPEC-095` f) (3)); Fall je Art.
- [ ] Die Basiskomposition nimmt den `SecretProvider` an und reicht ihn an die Connectoren; nennt die Konfiguration eine
      Referenz und ist kein Provider angebunden, endet die Initialisierung mit `PORT_NOT_CONFIGURED`; Fall rot unter
      Mutation. Der Provider der Referenzanwendung liest nach [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)
      Nr. 9 aus Dateien des Betriebs.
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
| `blf-api` (`Secrets.kt`) | update | vier Arten von `SecretValue` |
| Basiskomposition der Referenzanwendung | update | `SecretProvider` annehmen, `PORT_NOT_CONFIGURED` |
| `open-iam-connector-keycloak`, Durchstich-Tests | update | Provider aus der Komposition statt im Test gebaut |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md` in
`done/`), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) steht mit Nr. 9 auf `Accepted`, die Spezifikation
legt das Format der Datei je Art fest, und `slice-048` liegt in `done/` (beide ändern `KeycloakTarget.kt` und die
Basiskomposition).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Quelle nach
  [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 verlangt einen eigenen Adapter; der gehört dann in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt den Signaturstand von `SecretValue` anders fest.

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

- [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) wird anders angenommen als mit Nr. 9, sodass die
  Komposition keinen Provider annimmt — **Ausgang:** bei Closure; dann ist DoD Punkt 2 neu zu schneiden.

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

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer für den berührten Port.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
