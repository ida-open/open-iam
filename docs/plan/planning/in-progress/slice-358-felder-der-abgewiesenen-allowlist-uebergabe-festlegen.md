# Slice slice-358: Felder der abgewiesenen Allowlist-Übergabe festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 und 3 (Erfassung) · `SPEC-123` (Audit-Ereignis).

**Verantwortlich:** Claude (Zweig `slice-358`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-336` Nr. 1 legt für das Ereignis `ALLOWLIST_CHANGE` mit `REJECTED` `actor` und `objectRef` fest; die
Erfassung in `blf-catalog` und ein Fall folgen dem Satz.

Spec-Lücke 2 aus [slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md)
§6 (Code-Review F-3): Nr. 3 legt `actor` (`changedBy`, sonst `{ issuer = "system", principalId = "allowlist" }`) und
`objectRef` (`{ kind = ALLOWLIST, id, version }`) allein für die Übernahme mit `EXECUTED` fest. Für die abgewiesene
Übergabe nach Nr. 1 nennt die Spezifikation beide Felder nicht. `TenantAllowlist` setzt dort `{ system, allowlist }`
und `{ ALLOWLIST, tenantId, version }` mit der Version des geltenden Stands und lässt ein übergebenes `changedBy`
unbeachtet; kein Fall prüft das, weil es keine Zusage gibt.

Zuerst ein **Architect-Durchgang**: Der Architect legt beide Felder im Wortlaut von Nr. 1 fest, insbesondere ob ein
übergebenes `changedBy` als `actor` gilt und welche `version` `objectRef` vor der ersten Übernahme trägt. Danach baut
der Implementer den Fall und, wenn der Satz vom Ist abweicht, die Änderung der Erfassung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Feld `allowlistChange` für die Abweisung — Nr. 3 nennt die Felder einer Übernahme; ob die Abweisung die
  geprüften `keyId` nennt, ist nur dann Gegenstand, wenn der Architect es im selben Satz entscheidet.
- Keine Installations-Allowlist — ihr Träger ist die Zeile in [wave-004-kern](../wave-004-kern.md) §4
  („Installations-Allowlist der Freigabeschlüssel“); der Satz gilt für beide `scope`, der Fall prüft den Mandanten.
- Keine Prüfung, wer übergeben darf — `SPEC-336` Nr. 1 schließt sie aus (SPEC-202 Nr. 12).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt in `SPEC-336` Nr. 1 `actor` und `objectRef` des `ALLOWLIST_CHANGE` mit
      `REJECTED` fest, mit und ohne `changedBy` und vor wie nach der ersten Übernahme, mit Zeile in der Historie der
      Spezifikation; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-336` in `Schärft:`.
- [ ] Die Erfassung in `TenantAllowlist` folgt dem Satz; Fälle zu
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) prüfen beide Felder
      einer abgewiesenen Übergabe mit und ohne `changedBy`, vor und nach der ersten Übernahme, im Mandanten der
      Übergabe; jedes Feld einzeln mutiert mit rotem Fall in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `spec/specification.md` (`SPEC-336` Nr. 1, Historie) | update | Entscheidung des Architects |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/TenantAllowlist.kt` | update, falls der Satz vom Ist abweicht | Erfassung folgt dem Satz |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest`) | update | Fälle zu [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und `SPEC-336` Nr. 1 |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Die Fälle zu ungültigen Listen aus slice-329 prüfen `ALLOWLIST_INVALID`, `REJECTED` und den unveränderten Stand, nicht
  `actor` und `objectRef`; sie bleiben und bekommen die beiden Felder dazu.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-catalog` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält kein Slice `in-progress/`, der die Untergrenze von `blf-catalog` anhebt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung ändert auch die Felder der Übernahme nach
  Nr. 3 oder das Ereignis der Installation; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts; dann wartet der Slice auf
  den Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Satz weicht vom Ist ab, und eine Prüfung der Auditkette liest gespeicherte Abweisungen mit den alten Feldern.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-catalog`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Feld einzeln mutieren;
`BEO-ALL/spec-luecke-ohne-traeger` (verkörpert) — dieser Slice ist der Träger der Lücke.

Alle berührten Sub-Areas GF.
