# Slice slice-382: Teststufen in der Spezifikation festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (§Folgen für die Spezifikation) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Berührte Spec-Stellen:** neuer Eintrag in `specification.md` §7 mit der nächsten freien `SPEC`-Kennung (Teststufen) ·
`SPEC-024` · `SPEC-513` Anm. 6 · `SPEC-054` · `SPEC-088` · `SPEC-540`.

**Verantwortlich:** Claude (Zweig `slice-382`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation führt die drei Teststufen nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
als neuen Eintrag in §7 mit eigener `SPEC`-Kennung, `SPEC-024`, `SPEC-513` Anm. 6, `SPEC-054`, `SPEC-088` und `SPEC-540`
sind nach §Folgen für die Spezifikation der ADR nachgezogen, und die Liste der umgestellten Adapter steht leer. Ohne
diese Stellen wird nichts gestempelt (ADR §Übergang, Schritt 1). Den Text schreibt der Architect; der Slice hat keinen
Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Code, kein Target, kein Stempel — Rahmen und erste Integrationseinheit baut `slice-384`; die Zeilen in
  `harness/README.md` §Sensors entstehen mit den Targets, nicht mit ihrer Festlegung.
- Kein Eintrag in die Liste der umgestellten Adapter — ihn trägt der Slice, der die Bedingungen herstellt (§Übergang der
  ADR): `slice-384`, `slice-387`, `slice-388`.
- Keine Änderung am Lastenheft — der Change Request nach §Folgen für das Lastenheft der ADR ist ein eigener Vorgang des
  Menschen. Der neue Eintrag führt die Stufe „Integration“ neben dem Begriff „Integrations-E2E“ des Lastenhefts und
  schränkt dessen Wortlaut nicht ein: Jeder Pflichtfall, den das Lastenheft je Komposition verlangt, bleibt E2E.
- Keine Umbenennung der Durchstich-Targets — sie bestehen bis zur vollständigen Umstellung (`slice-389`); die Liste der
  E2E-Auslöser nennt Pfade, keine Targets, die es noch nicht gibt.
- Kein Verweis der Spezifikation auf ADR, Slice oder Welle, auch nicht in der Historie — Decken-Regel; die Kante zeigt
  über `Schärft:` der ADR aufwärts.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Neuer Eintrag in §7 mit der nächsten freien `SPEC`-Kennung: Stufen nach Nr. 1 der ADR samt den Projekten des Core
      (`blf/core/`, `iam/application/`), Einheit und Eingänge der Integration nach Nr. 2, Stichprobe nach Nr. 3,
      Pflichtläufe nach Nr. 4 mit der geschlossenen Liste der E2E-Auslöser an der Slice-Closure, Targets je Stufe,
      DDL-Fixture, Ableitung und Generator-Einheit nach Nr. 8, die Bedingungen „umgestellt“ und „vollständige
      Umstellung“ nach §Übergang und die leere Liste der umgestellten Adapter.
- [ ] Nachzug der fünf Stellen nach §Folgen für die Spezifikation der ADR: `SPEC-024` (Unit-Tests), `SPEC-513` Anm. 6
      (Einheitenart Integration, Stichprobe im Aggregat, `make stempel-check` nennt ungültige Integrationsstempel und
      ist rot für den Stempel eines E2E- oder Durchstich-Laufs), `SPEC-054` und `SPEC-088` (Slice-Closure nach Nr. 4 a)
      und b), Welle-Closure nach Nr. 4 c), Stufe „Main / Integration“ mit einem Namen ohne „Integration“, Zeile
      „Release“ mit den Integrationseinheiten ohne Stempel), `SPEC-540` (Gegenstand des Messlaufs nach Nr. 6); je eine
      Zeile in der Historie.
- [ ] Übergang vollständig: §3 trägt vor dem Text die Matrix aus Umstellungsstand (kein Adapter · mindestens einer ·
      vollständig) und Diff-Art (allein Core · umgestellte Adapter und Core · übrige mit Code · allein Doku), je Zelle
      die Pflichtläufe der Slice-Closure; der neue Eintrag hat für jede Zelle einen Satz, und keine Zelle ist offen.
- [ ] `make gates` grün. Der Diff ändert allein Dokumente; die Closure fährt keine Durchstiche
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
      der Doku).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` §7 | neu | Eintrag der Teststufen mit eigener `SPEC`-Kennung (§2, erster Punkt) |
| `spec/specification.md` (`SPEC-024`, `SPEC-513`, `SPEC-054`, `SPEC-088`, `SPEC-540`, Historie) | update | Nachzug nach §Folgen für die Spezifikation der ADR |
| Zuordnung der Anforderungen in `spec/specification.md` | update | Die Zeilen von [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) nennen die neue Kennung, wenn die Tabelle die Stelle führt |

- Die Kennung vergibt der Architect beim Schreiben nach der höchsten in der Spezifikation vergebenen (`AGENTS.md` §5,
  Regel 2), nicht dieser Plan.
- Vor dem Text sucht der Lauf jede weitere Stelle der Spezifikation, die die Durchstich-Targets, den Pflichtlauf an der
  Closure, „Integrationstest“ oder die Stufe „Main / Integration“ nennt (etwa `SPEC-081`, `SPEC-136`, `SPEC-307`,
  `SPEC-089`), und nennt sie hier mit Ausgang: nachgezogen oder unberührt mit Grund. Die fünf Stellen der ADR sind die
  Untergrenze, nicht die Liste.
- Die Matrix des dritten Liefer-Punkts steht hier vor dem Text; ihre Zellen folgen aus §Übergang und Nr. 4 der ADR,
  nicht aus der Lesart des Lauf.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ist `Accepted`
(erfüllt am 2026-12-11); kein Slice in `in-progress/` ändert eine der berührten Spec-Stellen. Läuft neben `slice-383`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Suche nach weiteren Stellen (§3) findet so viele, dass der
  Nachzug nicht in einen Lauf passt; dann teilt der Planner in den neuen Eintrag und den Nachzug.
- `in-progress` → `open` (blockiert): Die ADR trägt eine Zelle der Matrix nicht eindeutig; dann entscheidet der
  Architect mit einer Folge-ADR oder der Mensch, bevor der Satz entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make docs-check` und `make gates` sind auf `main` grün, und die Closure-Notiz verankert Review und
Verifikation. Danach darf `slice-384` stempeln.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Weitere Stellen der Spezifikation hängen an der Pflicht der drei Durchstiche oder nutzen „Integration“ in einer
  anderen Bedeutung, und der Nachzug übersieht eine; die Spezifikation widerspricht sich dann selbst.
- Der neue Name der Stufe „Main / Integration“ und die Stufe „Integration“ kollidieren mit „Integrations-E2E“ des
  Lastenhefts, bis der Change Request entschieden ist; ein Leser liest die Integrationseinheit als Erfüllung einer
  Integrations-E2E.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (offen, 2×) — der neue Eintrag ergänzt die E2E je
Komposition, er ersetzt sie nicht; `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle` (offen, 2×) — jeder Satz
trägt sich aus einer Nummer der ADR; `BEO-ALL/pflichtgate-ohne-stufe` (offen, 1×) — jeder Pflichtlauf bekommt seine
Stufe; `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (offen, 2×) — die Suche nach weiteren Stellen in §3.

Alle berührten Sub-Areas GF.
