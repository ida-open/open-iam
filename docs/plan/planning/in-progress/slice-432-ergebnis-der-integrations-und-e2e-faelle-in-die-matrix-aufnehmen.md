# Slice slice-432: Ergebnis der Integrations- und E2E-Fälle in die Matrix der Festlegungen aufnehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 3 c),
Re-Evaluierungs-Trigger zu Ergebnissen von Integration und E2E) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Codex · Zweig: `slice-432`.

**Autor:** Claude (Planner, benannte Lücke aus dem Anlass von
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md), Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Entschieden und, soweit die Entscheidung es trägt, gebaut ist, ob die Matrix der Festlegungen für die Arten
Integration und E2E ein Ergebnis führt statt `nicht bewertet`. Anlass: Die Matrix zählt getaggte Fälle dieser Arten,
nicht bestandene ([SPEC-545](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12, Grenze 2
des Sensors); danach tragen die Nachtag-Slices
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
[slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md)
Tags in diese Arten, deren Ergebnis die Matrix als `nicht bewertet` führt. Die abgeschlossenen Läufe von 426 und 429
zeigen die verfügbaren Quellen auf Einheits- und Fallebene (§3). Der Architect entscheidet über die Quelle, ihre
Bindung an den Laufstand und den Umgang mit fehlenden Belegen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Nachtaggen — Tags in Integrations- und E2E-Quellen tragen
  [slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
  [slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md); dieser Slice
  ändert keinen Testquelltext.
- Kein strenger Modus und keine Aufnahme der Matrix in `make gates` — das ist der erste Re-Evaluierungs-Trigger der
  ADR (`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`) und folgt der Closure der Nachtag-Slices.
- Kein Ergebnis je Fall für Unit — Alternative C2 der ADR ist an einen eigenen Beleg gebunden (ein Fall, der eine
  Annahme im Rumpf abbricht und eine Lücke verdeckt); sie ist nicht Gegenstand.
- Keine Änderung des Lastenhefts — die Matrix ist ein Werkzeug der Entwicklung
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), Konsequenzen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Eine Folge-ADR zu
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Supersedes oder Schärfung
      nach Prüfung) legt fest, ob und aus welcher Quelle die Matrix für Integration und für E2E ein Ergebnis führt und
      wie sie damit umgeht, dass die Laufnachweise der E2E nicht im Repo liegen; die Spezifikation führt die neue
      Fassung von `SPEC-545` Anm. 12 mit Historienzeile.
- [ ] Umsetzung nach der Entscheidung: `tools/repo/spec-abdeckung.sh` mit Selbsttest (`make
      spec-abdeckung-selbsttest`) und Sensor-Beschreibung (`harness/sensors/spec-abdeckung.md`, Grenze 2) tragen sie;
      jedes neue Ergebnis hat ein Beispiel mit gestelltem Baum, jede Mutation der Liste ein rotes Beispiel.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0, die Matrix liegt mit Commit vor und zeigt für jede Art, für die
      die Entscheidung ein Ergebnis festlegt, dieses statt `nicht bewertet`. Ist der Integrationsstempel die Quelle,
      gilt `PASS` je Einheit. Ein Ergebnis je Fall braucht einen fallgenauen Nachweis (§3). Für E2E bleibt `nicht
      bewertet`, solange die Entscheidung keine Quelle für die eingecheckte Matrix nennt. Die Laufnachweise unter
      `build/e2e/` liegen außerhalb des Repositories.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` (Folge-ADR), `spec/specification.md` (`SPEC-545` Anm. 12, Historie) | neu, update | Entscheidung des Architects |
| `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/`, `harness/sensors/spec-abdeckung.md`, `harness/README.md` §Sensors | update | Umsetzung der Entscheidung |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |

- Der Slice ist ein Architect-Slice mit anschließender Umsetzung; trägt ein Lauf beides nicht, schneidet der Planner
  die Umsetzung als eigenen Slice ab.

### Quellenbelege aus den abgeschlossenen Läufen

**Integration.** Auf `ba627565d` liefen drei Integrationsquellsätze frisch. Dazu kamen ein Generatorlauf als
Stichprobe und ein übernommener Generatorstempel.
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md#ergebnis-und-belege)

Frischlauf und Stichprobe führen die gewählte Einheit aus. Bei Übernahme endet der
Pfad nach dem Hashabgleich am Einheitenstempel. Dessen `PASS` bezieht sich auf die Einheit. Der
[Integrationssensor](../../../../harness/sensors/integration-test.md#ablauf) hält die Herkunft der drei Ausgänge fest.

Die archivierten Gradle-JUnit-Dateien unter `build/test-results/integrationTest/` enthalten 151 Testzeilen aus den
frisch gelaufenen Einheiten. Alle 126 getaggten Integrationsfälle der Fallliste sind in diesen Zeilen über Projekt,
Klasse und normalisierten Fallnamen eindeutig gefunden worden. Die getrennten `contract-test.json`-Berichte der
Integrationsläufe führen Vertragsregeln je `portId` und `ruleId`. Diese IDs identifizieren Vertragsbefunde. Der
fallgenaue Teststatus steht in der JUnit-Zeile. Die Integrationstest-JUnit-Dateien bringen keinen Laufnachweis mit
Commit und Eingangshash mit. Das Archiv ordnet sie dem beobachteten Frischlauf zu. Bei einem bloß übernommenen
Stempel steht aus diesem Aufruf nur der Einheitenbeleg zur Verfügung.

**E2E.** Auf `f0b9bdb7b` meldet der Closure-Lauf drei saubere Laufnachweise für `embedded`.
[slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#ergebnis-und-belege)

Die Berichte je Lauf unter
`build/e2e-report/berichte/` führen jede JUnit-Zeile mit `class`, `case`, `status`, `runtime` und `commit`.
[`make e2e-report`](../../../../harness/sensors/e2e-report.md) prüft den Commit in `lauf.tsv` gegen `HEAD` und die
Komposition gegen die erwartete Laufliste, bevor es die JUnit-Berichte mit der Fallliste verbindet. Die drei Berichte
führen 184 `PASS`-Zeilen, darunter 182 mit leerer `scenarioId`. `ohne-szenario` meldet die fehlende
Szenariozuordnung. Der Fallstatus bleibt dabei `PASS`. Der Bericht endet mit Befunden und schreibt die Laufberichte.
`bericht.json` fasst die Abdeckung je Anforderung und Komposition zusammen.

Die archivierten Läufe belegen ihre jeweiligen Stände. Welche Quelle die Matrix auf einem anderen Stand auswertet,
welchen Herkunftsbeleg sie verlangt und welche Ergebnisse bei fehlenden fallgenauen Daten stehen, bleibt der
Entscheidung des Architects vorbehalten.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer oder der Architect hat die Aufnahme verlangt; mindestens ein
Nachtag-Slice für Integration
([slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md))
liegt in `done/`, damit die Matrix Fälle dieser Art trägt. Kein Slice in `in-progress/` ändert
`tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/` oder `SPEC-545` Anm. 12; das tut auch
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md),
und beide schärfen [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
mit einer Folge-ADR.
Wer zuerst startet, schließt zuerst; der zweite zieht seinen Plan nach dem Merge gegen den neuen Stand der Datei nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Entscheidung und Umsetzung passen nicht in einen Lauf.
- `in-progress` → `open` (blockiert): Die Entscheidung hängt an einem Beleg, den kein Lauf liefert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Folge-ADR steht auf `Accepted`, die Umsetzung hält ihren Selbsttest, die Matrix liegt mit Commit vor, und `make
gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der erste Re-Evaluierungs-Trigger der ADR (strenger Modus) und dieser Slice berühren dieselbe Matrix; die
  Reihenfolge entscheidet der Architect, damit kein Gate über einer Spalte ohne Ergebnis entsteht.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, ein ADR und das Werkzeug `make spec-abdeckung` dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
