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

**Berührte Spec-Stellen:**
[`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 2 c), 3 b) und 4 bis 6.

**Folgeentscheidung:** [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).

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

**Ziel:** Die Matrix der Festlegungen zeigt für jede registrierte Integrationseinheit den Status ihres geprüften
Stempels. Die Integrations- und E2E-Spalten zeigen die Zahl getaggter Fälle. Anm. 12 Nr. 6 beschreibt die Grenze
der Statusaussage. Integrationstestfälle führen in der Fallliste `nicht bewertet`. Das fallgenaue E2E-Ergebnis
ist über [`make e2e-report`](../../../../harness/sensors/e2e-report.md) an den ausgewerteten Commit gebunden.
[ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md)
legt Quelle, Herkunftsprüfung und die Anzeige fehlender Belege fest.
Die Nachtag-Slices
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
[slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md) tragen die Tags.
Die Laufbelege von 426 und 429 unterscheiden Einheitsstatus und Fallresultat (§3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Nachtaggen — Tags in Integrations- und E2E-Quellen tragen
  [slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
  [slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md); dieser Slice
  ändert keinen Testquelltext.
- Kein strenger Modus und keine Aufnahme der Matrix in `make gates` — das ist der erste Re-Evaluierungs-Trigger der
  ADR (`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`) und folgt der Closure der Nachtag-Slices.
- Die dauerhafte Ablage und Veröffentlichung von Fallberichten braucht eine Quelle mit überprüfbarer Zuordnung
  der Fälle zum Eingang oder Commit (§Re-Evaluierungs-Trigger der Folge-ADR).
- Kein Ergebnis je Fall für Unit — Alternative C2 der ADR ist an einen eigenen Beleg gebunden (ein Fall, der eine
  Annahme im Rumpf abbricht und eine Lücke verdeckt); sie ist nicht Gegenstand.
- Keine Änderung des Lastenhefts — die Matrix ist ein Werkzeug der Entwicklung
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), Konsequenzen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md)
      steht auf `Accepted`. Die Spezifikation führt
      [`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 2 c), 3 b)
      und 4 bis 6 mit Historienzeile zu Einheitenstatus, Herkunft, Fehlerfällen und der Grenze des Status.
- [x] Umsetzung: Erzeuger, Sensorbindung und Fixture-Satz tragen die Entscheidung. Der Selbsttest deckt die
      Statuszeilen samt Fehlerfällen und die E2E-Eingangsform ab. Jede Änderung aus der Mutationsliste lässt
      mindestens ein gestelltes Beispiel fehlschlagen.
- [x] Matrix: `make spec-abdeckung` endet auf den Eingängen des Lieferstands mit Exit 0. Die eingecheckte
      Matrix führt die Integrationsnachweise je Einheit mit stabilen Verweisen auf die geprüften Stempel.
      Fallresultate für E2E kommen aus dem Bericht ihres zugeordneten sauberen Commits (§3).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` und sein Index, `spec/specification.md` | neu, update | Folgeentscheidung und Nachzug ihrer Planstellen |
| `tools/repo/spec-abdeckung.sh` | update | Einheitenbestand, Form- und Hashprüfung sowie Integrationstabelle |
| `tools/repo/spec-abdeckung/` und `tools/repo/spec-abdeckung-selbsttest.sh` | update | Fixtures für die Status- und Fehlerfälle |
| `harness/sensors/spec-abdeckung.md`, `harness/README.md` §Sensors | update | Ausgang und Grenze des Matrixsensors |
| `docs/developer/bauen-und-testen.md` | update | Integrationsnachweis und gemeinsamer Stand von Stempel und Matrix beim E2E-Bericht |
| `docs/developer/spec-abdeckung.md` | update | Regeneration auf dem letzten zusammengeführten Stand |

**Weg.** Nach unabhängiger Prüfung und Annahme der ADR zieht die Umsetzung Anm. 12 Nr. 2 c), 3 b) und 4 bis 6 nach.
In Nr. 6 beschreibt sie den geprüften Integrationsstatus je Einheit, den Eintrag `nicht bewertet` je getaggtem
Integrationstestfall und den fallgenauen E2E-Beleg im Laufbericht. Der Erzeuger liest
`build/stempel/einheiten` aus seinem bestehenden `make test`-Vorlauf. Er prüft die registrierten Integrationskennungen
und die zugehörigen Stempel im ausgewerteten Baum. Im eigenen Werkzeugbaum nutzt der Hashaufruf
`stempel.sh integration-hash` dessen Bestand. Der Selbsttest stellt für seine separaten Bäume explizite Hashdaten
aus dem Sollverzeichnis bereit. Die Prüfung nimmt allein den attestierten Einheitsstatus in die Matrix auf.
Für Tags, Fallliste und Vertragskennungen gilt die Umsetzung aus
[slice-451](../done/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).

**Laufstand des E2E-Berichts.** Ändert ein erneuerter Integrationsstempel den Status in der Matrix, liegen der
geprüfte Stempel und die neu erzeugte Matrix vor `make e2e-report` gemeinsam im Commit. Der Bericht startet mit
`make spec-abdeckung` und verlangt anschließend einen sauberen Arbeitsbaum mit der versionierten Matrix.
Seine Fallliste und Laufdaten beziehen sich auf diesen Commit.

**Belege.** Gestellte Bäume belegen jeden Status und Fehler nach der Folge-ADR, einschließlich Ausgabeform des
Hashaufrufs, fremder Kennung und abweichendem Eingangshash einer anderen Plattform. `make spec-abdeckung` belegt auf
Linux x86_64 die Statuszeilen über echte Hüllen und Stempel. `make e2e-report-selbsttest` hält die Falllistenbindung.
`make gates` führt den Fixture-Satz. Den jeweiligen Stempel schreibt der Lauf seiner Einheit.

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

Die archivierten Läufe belegen ihre jeweiligen Stände. Für den Eingang der Matrix gilt der Hashvergleich aus
[ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
Die Fallliste trägt bei Integration und E2E `nicht bewertet`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer oder der Architect hat die Aufnahme verlangt; mindestens ein
Nachtag-Slice für Integration
([slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md))
liegt in `done/`, damit die Matrix Fälle dieser Art trägt. Kein anderer Slice in `in-progress/` ändert
`tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/` oder `SPEC-545` Anm. 12.
Beim Anspruch auf `239a7b092` liegen 426,
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md) und
[slice-451](../done/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md)
in `done/`. Die Berichts- und Linkregeln von [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md)
bilden den Ausgangspunkt des Werkzeugdiffs.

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

### Entscheidung und Prüfbelege

Der Operator hat [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md)
angenommen. Die Matrix bildet den Integrationsnachweis je Einheit aus dem gültigen Stempel und der aktuellen
Hashnachrechnung. Auf der Basis `38c99b67e` belegen die drei nachgerechneten Einheiten den Status `Einheit PASS`.
Der Matrixdiff ergänzt dafür zehn Zeilen. Der reale Lauf auf `25121eecc` meldete 2.198 Fälle mit Kennung,
508 Festlegungen ohne Nachweis und 0 Befunde. Die Fallliste blieb bytegleich zum alten Werkzeuglauf.

Der formale Selbsttest auf `2c34ea631` bestätigte 59 Beispiele und 110 rote Gegenproben. Dazu gehört der regulär
erzeugte Stempel `fixtures-spec-abdeckung-selbsttest`, Eingang `ae889a68…`. Die Quell- und Stammdaten des
kanonischen Make-Aufrufs werden vor der Ausgabe geprüft. Die unzulässige Einspeisung gestellter Hashdaten endet
mit Exit 2 und bytegleichen Ausgaben. Die vorhandene Fallliste bindet `make e2e-report` weiter an den konkreten
Lauf-Commit. Der E2E-Berichtsselbsttest bestand im Vollgate. Der Slice-Diff hat nach `SPEC-542` Anm. 10 Nr. 7
keinen E2E-Auslöser.

### Abgleich der Festlegungen

| SPEC-545 Anm. 12 | Beleg |
|---|---|
| Nr. 2 c) und Nr. 3 b), Registrierung und Ergebnis | `integrationsstatus`, `voll`, reale Matrix auf Linux x86_64 |
| Nr. 4, Register- und Lesefehler mit Exit 2 | `integrationsregister_*`, `integrationsstempel_lesefehler` |
| Nr. 4, Herkunft, Hashfehler und Ausgaben | `integrationshash_fremdwurzel`, `integrationshash_scheitert` |
| Nr. 5, Selbsttest und Reihenfolge | 59 Beispiele, 110 Gegenproben und der reguläre Fixture-Stempel |
| Nr. 6, Reichweite von Einheit und Fall | Bytegleiche Fallliste und Selbsttest von `make e2e-report` |

### Risikoausgang und Lerneintrag

**Entfallen.** Die Matrix erfasst jetzt den Integrations-Einheitenstatus auch bei fehlendem oder unpassendem
Beleg. Ein strenger Matrixmodus bleibt der eigenständigen Re-Evaluierung der geltenden ADR zugeordnet.

Die Integrationstabelle bindet `Einheit PASS` an einen geprüften aktuellen Stempel. Der normale Make-Lauf
berechnet den Hash über seine Werkzeugwurzel. Fixture-Daten stammen aus einer eigenen Datenablage.

liegt in `harness/sensors/spec-abdeckung.md §Grenze`.

[Beobachtung zur Eingabegrenze](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-432.md)
und unabhängiges [Review](../../../reviews/2026-12-16-slice-432-review.md) halten die Nachschau fest.

[Verifikation](../../../reviews/2026-12-16-slice-432-verifikation.md),
[Review-Basisabgleich](../../../reviews/2026-12-16-slice-432-basisabgleich-review.md) und
[Verifikations-Nachschau](../../../reviews/2026-12-16-slice-432-basisabgleich-verifikation.md)
belegen die DoD und den beobachteten Basiswechsel. Der Validator ist für das interne Werkzeug
ohne unmittelbare Endnutzerwirkung nicht anwendbar.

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-16 geprüft. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix entsteht nach dem letzten Merge von `main` erneut.
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — fehlende gültige Einheitenbelege erscheinen als Hinweise
der Matrix. Der Fixture-Satz hält die richtige Ausgabe im Gate.

Alle berührten Sub-Areas GF.
