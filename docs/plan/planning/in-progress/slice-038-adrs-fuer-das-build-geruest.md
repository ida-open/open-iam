# Slice slice-038-adrs-fuer-das-build-geruest: ADRs für das Build-Gerüst annehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-061`, `SPEC-107`, `SPEC-279`, `SPEC-487`, `SPEC-501`.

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

**Ziel:** Die ADRs, die das Build-Gerüst tragen, stehen auf `Accepted`.

Entschieden vom Nutzer am 2026-12-01: erst korrigieren, dann annehmen. Befunde der Durchsicht:
`docs/reviews/2026-12-01-slice-038-adr-durchsicht.md`;
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) war nicht Teil davon.

- [ADR-0008](../../adr/0008-generischer-framework-kern.md): Der Kern hängt nicht von IAM-Modulen ab; neutrale Begriffe
  in Kern-Verträgen sind zulässig (Weg A). Die
  LDAP-Suchbasen (`referenceScope`) ziehen aus dem Kern in den LDAP-Teil.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Andere ADRs — sie bleiben `Proposed`, bis Code sie bestätigt.
- Das Build-Gerüst selbst — Gegenstand von `slice-003`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Befunde der Durchsicht zu [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), 0008, 0012, 0057 und 0063
      sind behoben; [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ist geprüft.
- [x] Eine Nachprüfung findet an den ADRs, die angenommen werden, nichts Blockierendes.
- [x] Diese ADRs stehen auf `Accepted`, der Index ist nachgeführt.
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
| `docs/plan/adr/`, `spec/` | update | Befunde, Annahme |
| `docs/user/ziele-und-quellen.md` | update | Angabe der Suchbasen in der Zielbindung (öffentlicher Vertrag) |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-037` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Befund verlangt einen Umbau der Spezifikation.
- `in-progress` → `open` (blockiert — Carveout?): Eine Frage verlangt eine Entscheidung des Nutzers.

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

- Eine angenommene ADR enthält einen Fehler, den erst der Code zeigt; sie ist dann nur per Folge-ADR änderbar. —
  **Ausgang:** entfallen: Die unerprobten
  Werkzeugannahmen stehen als Re-Evaluierungs-Trigger in den ADRs.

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

- **Was hat funktioniert:** Durchsicht vor der Annahme, eine Korrektur, eine Nachprüfung.
- **Was ging anders als geplant:** Die Durchsicht fand in allen fünf ADRs Mängel;
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) brauchte eine zweite Runde.
- **Ergebnis:** [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
  [ADR-0008](../../adr/0008-generischer-framework-kern.md),
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) und
  [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) stehen auf `Accepted`. Die LDAP-Basen
  stehen nicht mehr in den Kern-Verträgen.
- **Reviews:** `docs/reviews/2026-12-01-slice-038-adr-durchsicht.md`, `-adr-nachpruefung.md` und `-adr-0014.md`.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: `AGENTS.md` §3.1 nennt die Build-Konfiguration nicht als Ort der Pins.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen.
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
