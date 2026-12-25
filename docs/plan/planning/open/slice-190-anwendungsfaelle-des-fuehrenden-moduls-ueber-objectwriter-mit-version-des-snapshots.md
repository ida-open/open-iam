# Slice slice-190: Anwendungsfälle des führenden Moduls schreiben über `ObjectWriter` mit der Version des Snapshots

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` (Zeile der [Roadmap](../in-progress/roadmap.md), noch nicht eröffnet; sie trägt
`open-iam-provisioning`).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-001` · `SPEC-256` Nr. 2 · `SPEC-440` Nr. 6 · `SPEC-253`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das führende Modul (`open-iam-provisioning`, Klasse `Accounts`) schreibt ein `account` über
`ObjectWriter` (`SPEC-440` Nr. 6 b)) statt über den `ObjectStore`, und der Datensatz trägt die Version des Snapshots
als `schemaVersion` (`SPEC-001`, `SPEC-256` Nr. 2: Pflichtfeld, Form `sha256:<Digest>`). Der Wert
`NO_CATALOG_VERSION` (`''`) entfällt. Die von Hand geschriebenen Zeilen der Durchstiche tragen `schema_version` aus
einem Snapshot oder entstehen über den Weg des Moduls.

Herkunft: `slice-170` führt die Abweichung als „Benannte Abweichung von `SPEC-001` und `SPEC-256` Nr. 2“ (§3): Das
Modul liest keinen Snapshot, und `account` entsteht ohne Katalog; die fünf Stellen mit `''` sind `ProzessTest`,
`ProvisionierungsspeicherTest`, `GanzerWegTest`, `KeycloakDurchstichTest` und `Steuerung` der Referenzanwendung. Ob
ein anderer Slice den Gegenstand schon trägt, ist geprüft: Weder `slice-142` noch `slice-143` noch die Zeile
`wave-005-iam` der Roadmap nennen ihn (Stand 2026-12-04).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ObjectWriter` selbst und die Object-Komponente — `wave-004-kern`; dieser Slice nutzt sie (Start-Trigger).
- Weitere Anwendungsfälle von `open-iam-identity`, `open-iam-access` und `open-iam-governance` über `ObjectWriter`
  — ihre Slices in `wave-005-iam`; dieser Slice nennt allein `account` des führenden Moduls. Schreiben sie
  Objekte mit leerer Version, gehört der Befund in deren Plan.
- Der Mapper zwischen Typ und `properties` mit mehreren Sichten je Typ (`SPEC-253` Nr. 5 und Nr. 9) — Zeile
  `wave-004-kern` der Roadmap, Trigger dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `Accounts` schreibt `account` über `ObjectWriter` mit der Version des Snapshots; `NO_CATALOG_VERSION` und die
      KDoc, die ihn nennt, entfallen. Ein Fall belegt: Der Datensatz trägt die Version des Snapshots, und eine
      Zeile mit leerer Version wird abgewiesen.
- [ ] Die fünf Stellen der Durchstiche mit `schema_version ''` tragen eine Version aus einem Snapshot oder schreiben
      über den Weg des Moduls; `make e2e-embedded` und `make keycloak-e2e-embedded` grün
      (nicht in `make gates`, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); der Beleg
      nennt den Stand).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `iam/application/open-iam-provisioning/src/main` (`Accounts.kt`) | update | Schreiben über `ObjectWriter`, Version des Snapshots statt `NO_CATALOG_VERSION` |
| `blf/ports/blf-api` (`ObjectWriter.prepare`), `blf/core/blf-engine` | update | Vertrag erweitert, sodass der Worker den Bedarf der Erhöhung des Rechtezählers für `account` und `account_of` genau bestimmt (`SPEC-386` Nr. 6): Frage auch für Relationen, gelesene Stände und ihr Vergleich nach der Sperre; heute erhöht der Worker bei jeder Änderung am Konto ([slice-785](../in-progress/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md)) |
| `iam/application/open-iam-provisioning/src/test` | update | Fall: Version des Snapshots im Datensatz, leere Version abgewiesen |
| `referenzanwendung` (Durchstich-Tests, `Steuerung.kt`) | update | eine Ursache: `schema_version` der von Hand geschriebenen Zeilen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen nach seiner Lesung, **bevor** er Code schreibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-170` liegt in `done/`, `wave-005-iam` ist eröffnet, und `ObjectWriter`
liegt in `blf-engine` gebaut (`SPEC-440` Nr. 6 b); heute gibt es ihn im Code nicht). Kein Slice, der `Accounts.kt`
ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Weg über `ObjectWriter` verlangt Änderungen an anderen
  Modulen als `open-iam-provisioning` über die Erweiterung von `ObjectWriter.prepare` hinaus; sonst wird die Erweiterung
  ein eigener Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `ObjectWriter` trägt die Version des Snapshots nicht, wie
  `SPEC-440` Nr. 6 sie verlangt.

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

- `ObjectWriter` liegt bei Start nicht gebaut vor, weil kein Slice ihn trägt — **Ausgang:** bei Closure; Träger:
  der Schnitt von `wave-004-kern` (siehe `slice-181` §6).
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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die DoD sagt nur zu, was die Spezifikation am Port festlegt;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit Einbau, der ihn rot färbt;
`BEO-ALL/uebergebener-befund-ohne-traeger` (offen): was dieser Plan benennt, trägt eine Kennung in `open/`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
