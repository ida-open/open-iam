# Slice slice-161: `POL-CT-06` und `POL-CT-20` am Autorisierungsschritt belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` (Zeile der [Roadmap](../in-progress/roadmap.md), noch nicht eröffnet; sie trägt
`open-iam-identity` und `open-iam-governance`).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (j bis l);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (Scope: Zuordnung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 2, Nr. 3 und Nr. 8 (`POL-CT-06`, `POL-CT-20`) · `SPEC-346` Nr. 3 ·
`SPEC-348` Nr. 1 und Nr. 2 · `SPEC-383` · `SPEC-393` · `SPEC-087` · `SPEC-500`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel**

- `POL-CT-06` (`SPEC-382` Nr. 8) läuft im Gerüst von `slice-134` über den echten Autorisierungsschritt mit der
  ausgelieferten Policy und allen Erlaubnissen. Die entscheidende Handlung weist einen Principal ohne zugeordnete
  Identität mit `IDENTITY_CONTEXT_MISSING` ab und einen Principal mit Identität der Art `SERVICE` bzw. inaktiv mit
  `ACCESS_DENIED`. Jede Abweisung erscheint im Audit der Handlung mit `REJECTED` und hat keine Wirkung.
- `POL-CT-20` nutzt denselben Aufbau mit einer gewöhnlichen und einer vorbehaltenen Aktion. Die konkrete Policy
  erlaubt dem Principal beide Aktionen, und der kontrollierte `SystemRoleProvider` liefert im erreichbaren Zustand
  `security-officer`. Je Aktion wird der Provider werfend, länger als `POLICY_MAX_DURATION` blockierend und
  `null` liefernd geprüft. Jeder Ausfall ergibt `POLICY_UNAVAILABLE`, der Policy-Port bleibt unaufgerufen,
  die Handlung hat keine Wirkung und erzeugt kein Audit-Ereignis. Nach Wiederkehr liefert die Policy für beide
  Aktionen `ALLOW`.

**Herkunft:** `POL-CT-06` aus [slice-137](../done/wave-002-ports/slice-137-policy-ports-und-systemrollen.md) §3
„Benannt statt gebaut“ (Review F-2, Verifikation V-1 und V-2). `POL-CT-20` aus der Übergabe in §7 von
[slice-442](../done/wave-011-testabdeckung/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Implementierung der Prüfung inaktiver Identitäten, der Systemrollen oder der vorbehaltenen Aktionen. Beide Fälle
  setzen die Umsetzung aus `slice-160` voraus.
- Implementierung der Zuordnung (`SPEC-346`) oder der Handlungen (`SPEC-348` Nr. 1). Die Fälle brauchen vorhandene
  Operationen aus `wave-005-iam` und teilen ihren Testaufbau.
- Erneute Prüfung der Unit-Teilzusagen aus `SecurityTest`. Die Tags aus `slice-442` belegen bereits das Wartebudget
  und die Abweisung vor Policy-Port und Lesesicht. Der neue Fall hält das vollständige Orakel an der Operation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `POL-CT-06` läuft grün gegen den Schritt mit der Zuordnung der Identität und der Bedingung entscheidender
      Handlungen (`SPEC-348` Nr. 2) und rot gegen eine Umsetzung, die einen der drei Principals durchlässt;
      `ContractGateTest` führt die Kennung als Soll.
- [ ] Bei `POL-CT-06` erscheint die Abweisung im Audit der Handlung mit `REJECTED` und die Handlung ändert keinen
      Zustand (kein Objekt, keine Relation, kein Ereignis).
- [ ] `POL-CT-20` prüft mit echter Policy im Autorisierungsschritt sechs einzelne Ausfallaufrufe und zwei
      Wiederanläufe nach der Satztabelle in §3. Jeder Ausfall liefert `POLICY_UNAVAILABLE` und hinterlässt null
      Portaufrufe, keine fachliche Wirkung und kein Audit-Ereignis. Nach Wiederkehr mit `security-officer`
      liefert die konkrete Policy für beide Aktionen `ALLOW`. `ContractGateTest` führt den Fall als Soll und
      eine gezielte Vertragsverletzung macht ihn rot.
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
| `blf-testing` (`PolicyContract` und seine Fälle) | update | Katalogfälle `POL-CT-06` und `POL-CT-20` mit gemeinsamer Einrichtung der ausgelieferten Policy und des echten Autorisierungsschritts |
| `blf-testing` (`ContractGateTest`, `PolicyDefect`) | update | Soll-Liste und gezielte Vertragsverletzungen; für `POL-CT-20` zeigt ein roter Gegenfall, dass die Abweisung bei Ausfall an der richtigen Grenze beobachtet wird |
| Test der gewählten Operationen | update | Vorhandene Handlung mit Identitätszuordnung und ihr Audit; gewöhnliche und vorbehaltene Aktion mit Beobachtung von Policy-Port, Schreibwirkung und Audit am gemeinsamen Aufbau |
| `blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielPolicy.kt` | update | Bestehende Soll-Fallliste des Maven-Verbrauchers an den Vertragsbericht anbinden und gezielten Gegenfall für `POL-CT-05` erhalten |

Die Wahl der aufrufbaren Operationen und ihrer Testdateien steht vor dem Start in §3. Die entscheidende Handlung kommt
aus `SPEC-348` Nr. 1 und trägt `POL-CT-06`. Ist ihre Aktion auch für `POL-CT-20` geeignet, benutzt sie der zweite Fall
für ihren Aktionstyp. Die zweite Aktion läuft über dieselbe Schrittkonfiguration mit der ausgelieferten Policy. Ein
zählender Delegat beobachtet Aufrufe des Policy-Ports, und die vorhandene Operations-Fixture zeigt Schreibwirkung und
Audit-Differenz je Aufruf. Kontrolliert werden die Antworten des Providers über Fehlerinjektion nach `SPEC-087`.
Der Maven-Verbraucher führt `POL-CT-06` in der Soll-Fallliste, sobald seine vorhandene Fixture die echte Handlung
aufrufen kann. Seine Soll-Liste für `POL-CT-20` folgt derselben über den Autorisierungsschritt ausführbaren Fixture.

### Satztabelle und Zustände

| Festlegung | Zustand oder Aufruf | Beobachtung |
|---|---|---|
| `SPEC-382` Nr. 8, `POL-CT-06`, `SPEC-348` Nr. 2 | Erlaubnis der konkreten Policy. Je eine Ausführung ohne Identitätszuordnung, mit Art `SERVICE` und mit `active` falsch | Ohne Zuordnung `IDENTITY_CONTEXT_MISSING`, sonst `ACCESS_DENIED`. Je Fall keine Wirkung, Audit der Handlung `REJECTED`. |
| `SPEC-382` Nr. 3 und Nr. 8, `POL-CT-20`, `SPEC-087`, `SPEC-393` | Gewöhnliche Aktion × Provider wirft, blockiert über `POLICY_MAX_DURATION` oder liefert `null` | Je Aufruf `POLICY_UNAVAILABLE`, null Aufrufe am Policy-Port, keine Schreibwirkung und kein neues Audit-Ereignis. |
| `SPEC-382` Nr. 3 und Nr. 8, `POL-CT-20`, `SPEC-383` | Vorbehaltene Aktion × dieselben drei Ausfälle | Je Aufruf `POLICY_UNAVAILABLE`, null Aufrufe am Policy-Port, keine Schreibwirkung und kein neues Audit-Ereignis. |
| `SPEC-382` Nr. 8, `POL-CT-20` | Provider wieder erreichbar, liefert `security-officer`. Je ein neuer Aufruf beider Aktionen mit unveränderten Erlaubnissen und einem für beide Aktionen gültigen Principal | Je Aufruf `ALLOW` von der konkreten Policy. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-160`](../done/wave-003-persistenz/slice-160-autorisierungsschritt-identitaet-systemrollen-und-vorbehaltene-aktionen.md)
liegt in `done/`. `resolve` setzt `Caller.identity` aus der Zuordnung nach `SPEC-346` Nr. 3, und eine vorhandene
entscheidende Handlung nach `SPEC-348` Nr. 1 ruft die Bedingung nach Nr. 2. Im selben Aufbau sind gewöhnliche und
vorbehaltene Aktion mit der ausgelieferten Policy, austauschbarem `SystemRoleProvider` und beobachtbarer Schreib-
und Audit-Grenze aufrufbar.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine tragende Handlung oder ihre Schreib- oder Audit-Grenze
  müsste produktiv gebaut werden. Die fehlende Umsetzung geht in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-382` Nr. 8 ändert Aufbau oder Orakel von `POL-CT-06`
  oder `POL-CT-20`.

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

- `POL-CT-06` prüft die Sicherung aus `slice-160` erneut. Bleibt er bei einer Mutation des Schritts grün, fehlt ihm
  ein eigener Beobachter (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** bei Closure.
- Beide Fälle brauchen die beobachtbare Audit-Grenze der Handlung. `POL-CT-06` braucht zusätzlich die Zuordnung,
  `POL-CT-20` einen steuerbaren Provider und die beobachtbare Schreibgrenze. Fehlt ein Beobachter, lässt sich das
  jeweilige Orakel im Gerüst nicht herstellen (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`).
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert): der Aufbau des Falls wird vor
dem Bau gegen die Spezifikation hergestellt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
