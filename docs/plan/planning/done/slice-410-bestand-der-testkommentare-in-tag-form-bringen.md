# Slice slice-410: Bestand der Testkommentare in Tag-Form bringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Proposed; Nr. 1 und
Nr. 5) · [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** —

**Autor:** Claude (Architect, Folge-Slice aus slice-342). **Datum:** 2026-12-13. Geteilt am 2026-12-13 durch den
Planner (§7).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen unter `blf/`, `iam/` und
`referenzanwendung/` heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Die
Matrix von `make spec-abdeckung` zeigt danach den Bestand statt einer Probe, und der Planner kann aus *Ohne Nachweis*
Fall-Slices schneiden.

Vorgehen nach Nr. 5 der ADR — umformen, nicht umschreiben:

- Eine Kennung im KDoc der Klasse oder des Falls wird `@spec`; der Unterpunkt bleibt Freitext.
- Eine Kennung in einem Zeilenkommentar im Rumpf wandert als `@spec` an das KDoc des Falls.
- Eine Kennung, die der Fall nicht prüft, bekommt keinen Tag.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare; Lücken zeigt die Matrix, die
  Fälle tragen Fall-Slices des Planners.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung darüber ist der erste
  Re-Evaluierungs-Trigger der ADR und folgt der Closure dieses Slice, nicht ihr voraus.
- Keine Tags für Lücken, die ein anderer Slice als Ist ohne Festlegung führt (etwa `slice-408`, `slice-409`) — ein Tag
  auf die benachbarte Festlegung behauptete einen Nachweis, den es nicht gibt.
- Kein Umbenennen von Fällen — die Kennung gehört in das KDoc, nicht in den Namen; ein umbenannter Fall wäre für
  `make umzugsbilanz` ein Wegfall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Testquellen nennen keine Kennung aus Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall sie
      prüft; jede Ausnahme (Kennung ohne Prüfung, Lücke eines anderen Slice) steht mit Datei in §7.
- [ ] `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form; die Matrix liegt mit Commit vor.
- [ ] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8), jeder
      Integrationsstempel ist gültig, und die E2E-Targets sind gelaufen, wenn der Diff den E2E-Quellsatz ändert
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4).
- [ ] Review entfällt: Der Gegenstand liegt bei `slice-418` bis `slice-431`; ihre Pläne führen das Review (§7,
      Zeile `Gegenstand:`).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Testquellen unter `blf/`, `iam/`, `referenzanwendung/` mit Kennung im Kommentar | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert |
| `spec-abdeckung.md` unter `docs/developer/` | update | Matrix neu erzeugt |

- Eine Gruppen-Änderung über viele Testdateien mit derselben Begründung: Umformen nach Nr. 5 der ADR. Ob der Fall die
  Festlegung prüft, liest der Reviewer gegen ihren Wortlaut (`AGENTS.md` §3.7, letzter Absatz), stichprobenweise je
  Modul und vollständig bei jedem Tag, der aus einem Zeilenkommentar an das KDoc wandert.
- Messung am Start: Zahl der Dateien und Kennungen je Modul; trägt ein Lauf sie nicht, teilt der Planner nach
  Modulgruppen (§4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-342` liegt in `done/`,
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ist `Accepted`, `make spec-abdeckung`
und sein Selbsttest liegen auf `main`; kein Slice in `in-progress/` ändert Testdateien desselben Moduls in großem
Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf; dann
  teilt der Planner nach Modulgruppen (`blf/`, `iam/`, `referenzanwendung/`).
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert dieselben Testdateien in großem Umfang; das
  Umformen dieses Moduls wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Tag an der Klasse gilt für jeden ihrer Fälle
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e)); eine Klasse, deren
  Fälle verschiedene Festlegungen prüfen, meldet Nachweise, die einzelne Fälle nicht tragen. Das Umformen setzt den Tag
  dann an die Fälle statt an die Klasse.
- Das Umformen ändert den Eingang vieler Einheiten; `make gates` fährt sie alle, und die Integrationseinheiten brauchen
  vor der Closure einen Lauf mit Docker.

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

- **Gegenstand:** übernommen von `slice-418`, `slice-419`, `slice-420`, `slice-421`, `slice-422`, `slice-423`,
  `slice-424`, `slice-425` (Quellsatz `src/test`), `slice-426`, `slice-427`, `slice-428` (Quellsatz `src/integration`)
  und `slice-429`, `slice-430`, `slice-431` (Quellsatz `src/durchstich`). Der Plan wurde geteilt, weil ein Lauf weder
  die Läufe noch das Review für rund 200 Unit-Dateien, 32 Integrationsdateien und 44 E2E-Dateien trägt (Rückführung
  nach Modulgruppen in §4), und weil `slice-334` und `slice-411` Testdateien ihrer Module ändern; die Gruppen
  `blf-engine` und `blf-policy` warten dort auf deren Closure. Die E2E-Fälle verlangen eine Zuordnung zu den Szenarien
  des Katalogs, die dieser Plan nicht vorsah. Das Ergebnis der Arten Integration und E2E in der Matrix trägt
  `slice-432`.
- **Steering-Loop-Eintrag:** Nachtag-Slices bemessen den Umfang nach Dateien und Fällen je Teststufe und Testumgebung.
  Die E2E-Träger ordnen vor dem Taggen die bestehenden Fälle den Szenarien des Katalogs zu.
  Die Regel zur Größe liegt in `.claude/commands/plan-welle.md §In diesem Repo` · seit wave-011-testabdeckung.
- **Risiken aus §6:** (1) Ein Klassen-Tag reicht über Fälle mit unterschiedlichen Festlegungen: eingetreten in
  [slice-418](../done/slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md)
  §7 (V-2 und V-3). Den verbliebenen Befund trägt
  [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md).
  (2) Geänderte Eingänge lösen Wiederholungsläufe aus: eingetreten in
  [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)
  §7 (Kosten der Stempel und PostgreSQL-Lauf).
- **Beobachtungs-Register (`../observations/`):** Die Übergabe selbst ergab keine Beobachtung. Die Befunde der
  Nachfolger stehen in ihren Abschlussnotizen und Registerbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie nach diesem Slice sichtbar.

Alle berührten Sub-Areas GF.
