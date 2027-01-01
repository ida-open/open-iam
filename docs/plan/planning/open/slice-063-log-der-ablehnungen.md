# Slice slice-063: Log der Ablehnungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) (Scope).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-128` · `SPEC-442` · `SPEC-455` ·
`SPEC-382` Nr. 4 · `SPEC-042` a) · `SPEC-300` Nr. 3

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Ablehnung des Wegs ohne Audit-Ereignis schreibt einen Logeintrag nach `SPEC-128` ohne Attributwerte,
Tokens oder Secrets (`SPEC-123` e), `SPEC-442` Nr. 3). Heute schreibt der Weg keinen.

Befund: `slice-039` §7, Liste Nr. 12; Verifikation von `slice-039` V-2. Nicht gebaut und ohne Abweichung, deshalb ohne
Carveout.

Zum Weg gehören die Ablehnungen von `DefaultAuthorizationStep` (`blf-security`), die kein Ereignis erzeugen und am Stand
kein Log schreiben: `ACCESS_DENIED` für einen ungültigen Principal in `resolve` (`SPEC-382` Nr. 4),
`TENANT_CONTEXT_MISSING`, `TENANT_UNKNOWN` und `TENANT_SUSPENDED` in `resolve`, `ACCESS_DENIED` für eine reservierte
Aktion ohne Security Officer, `ACCESS_DENIED` bei `DENY` der Policy (auch für `submit` und `activate` des Katalogs,
`SPEC-041` g) (4)), `POLICY_UNAVAILABLE` ohne Lesesicht und bei `HIDE` außerhalb des Lesens von Attributen, und der Code
einer gescheiterten Entscheidung ohne abgewiesenen Stand. Ein Eintrag schon heute schreibt `AuthorizationLog` allein für
den Ausfall des Providers, den Abbruch und die inaktive Identität; die Ablehnungen mit `AuditedAuthorizationRejection`
erzeugen ein Ereignis und gehören nicht dazu. Der Fall zu `DENY` prüft zugleich, dass keine
`AuditedAuthorizationRejection` entsteht (`SPEC-041` g) (4)); `SecurityTest` prüft am Stand allein `BlfException`.
Eingang: Review von slice-444 (Spec F-1, Code F-4, F-5).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Prüfung des Principals nach `SPEC-382` Nr. 4 und ihr verlangtes Ereignis —
  [slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md), am 2026-12-24 abgeteilt: Sie schützt eine
  Vertrauensgrenze und erzeugt ein Ereignis, dieser Slice trägt die Ablehnungen ohne Ereignis.
- Spans, Metriken und der OTLP-Export (`SPEC-455` übrige Operationen) — `wave-006-adapter` mit `blf-observability-otel`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jede Ablehnung ohne Audit-Ereignis — `ACCESS_DENIED`, Versionskonflikt, Pflichtattribut, Werttyp, Wertebereich,
      Kardinalität und `PERSISTENCE_UNAVAILABLE` nach gescheitertem Ereignis — schreibt über `ObservabilityPort.log`
      einen Eintrag mit den Feldern nach `SPEC-128`; Fall je Ablehnung.
- [ ] Kein Eintrag nennt einen Attributwert, ein Token oder ein Secret; Fall mit einem Wert im abgewiesenen Befehl,
      rot unter Mutation.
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
| `blf-engine` (`ObjectComponent`) | update | Logeintrag je Ablehnung |
| `blf-security` (`DefaultAuthorizationStep`, `AuthorizationLog`) | update | Logeintrag je Ablehnung aus §1 ohne Ereignis |
| Basiskomposition der Referenzanwendung | update | Umsetzung von `ObservabilityPort`, die Logeinträge ausgibt |
| Tests | neu / update | je Ablehnung ein Fall |

**Matrix zum ungültigen Principal** (Werte wie in Zelle G1 von
[slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | ungültiger Principal, lesend und schreibend, ohne verlangtes Ereignis | genau ein Logeintrag nach `SPEC-128` mit `ACCESS_DENIED`, ohne die Werte | Unit | Eintrag entfällt; Log nennt den Wert |
| L2 | derselbe bei einer entscheidenden Handlung, deren Ereignis gelingt bzw. scheitert | gelingt: Werte nicht im Log; scheitert: ein Eintrag mit dem Code der Abweisung, ohne die Werte | Unit | Log nennt den Wert; Eintrag entfällt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-002-ports` liegt in `done/`; damit ist `ObservabilityPort` deklariert.
`slice-053` liegt nicht in `in-progress/`; beide ändern `ObjectComponent.kt`.
[slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md) liegt in `done/`; er prüft den Principal in
`DefaultAuthorizationStep`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Ablehnung entsteht außerhalb von `ObjectComponent` in
  mehr als einem Modul; die übrigen gehen in einen eigenen Slice.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` deklariert `ObservabilityPort` ohne `log`.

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
