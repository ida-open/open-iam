# Slice slice-849: Einen Test am Ganzen als Regel halten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-020-basiskomposition-in-bausteinen](../wave-020-basiskomposition-in-bausteinen.md).

**Bezug:**
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-111` (`SOLID-E2E-01`), `SPEC-253` (`ARCH-NEG-45`), `SPEC-283` Nr. 2 und
Nr. 4 · `SPEC-080`. Der Bau ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** `make solid-check` hält mit `SOLID-E2E-01`, dass allein `GanzerWegTest` die Basiskomposition
als Ganzes startet. Jede vorhandene Datei mit vollem Start trägt eine befristete Ausnahme mit dem Slice,
der sie umstellt.

**Anlass.** Der Nutzer hat am 2027-01-01 festgelegt: In der vollen Basiskomposition läuft ein Test, jede
andere E2E-Klasse startet nur, was ihre Aussage braucht. Regel und Umfang stehen in
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umstellung einer Klasse: Jede hat ihren Slice; die Ausnahme nennt ihn.
- Weitere Komposition und `GanzerWegDistributedTest`: Ihre Wurzel gibt es noch nicht; sie kommen mit
  `slice-512`.
- Start des Dienstes als eigener Prozess: Es gibt ihn noch nicht. Form und Beispiel ergänzt
  [slice-812](slice-812-basiskomposition-als-eigenstaendigen-dienst-starten.md).
- Ende der Ausnahmemöglichkeit: [slice-859](slice-859-test-am-ganzen-abschliessen.md), nach der letzten
  Umstellung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Regel.** `SOLID-E2E-01` findet jede in `SPEC-111` genannte Form des Starts, auch in einer
      Hilfsdatei, und meldet, wenn die Klasse des Tests am Ganzen fehlt oder das Ganze nicht startet.
      Jede Ausnahme in `tools/repo/solid/ausnahmen.txt` gilt einer Datei und nennt einen offenen Slice.
- [ ] **B. Bericht.** `make e2e-report` weist das Ergebnis des Tests am Ganzen aus und endet mit Exit 1,
      wenn es fehlt oder nicht bestanden ist.
- [ ] **C. Messung.** `AuftragsdurchsatzMessung` liegt außerhalb des Quellsatzes der E2E und misst wie
      vorher.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (`BOUND`, `MARKS` im
      [Runner](../../adr/belege/0241/embedded.py)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt
      es eine, läuft `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6
      a)).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm.
      10 Nr. 6 b) und Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach
      `main`. `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt
      Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und
      deren Grund.
- [ ] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste
      Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/solid/pruefer/`, `tools/repo/solid-check.sh` | update | A |
| `tools/repo/solid/fixtures/` | update | A: Beispiele zu `ARCH-NEG-45` |
| `tools/repo/solid/ausnahmen.txt` | update | A: eine Zeile je Datei |
| `tools/repo/e2e-report.sh` und sein Selbsttest | update | B |
| `referenzanwendung/src/auftragsmessung/`, `tools/repo/auftragsmessung.init.gradle.kts` | create / update | C: eigenes Verzeichnis, Quellsatz allein im Init-Skript |
| `docs/plan/adr/belege/0241/startprobe.py` | update | C: Die Probe kopiert die Messung als unbeteiligte Datei; der Name entfällt dort |
| `harness/README.md`, `harness/sensors/solid-check.md`, `harness/sensors/e2e-report.md` | update | A, B |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Ausnahmen.** Der Bau leitet sie aus dem Lauf der Regel ab. Welcher Slice eine Testklasse umstellt,
steht in dessen Tabelle. Eine Hilfsdatei mit vollem Start nennt den letzten Slice, dessen Klassen sie
nutzen. Ein Slice der Welle, der vorher auf `main` liegt, braucht keine. Zulässig ist eine Ausnahme
nur für eine Datei, die bei Einführung der Regel schon startet (`SPEC-111`). Startet eine keinem Slice
zugeordnete Datei, nimmt der Planner sie vor der Ausnahme in einen offenen Plan auf.

**Messung.** `referenzanwendung/build.gradle.kts` bleibt unverändert, denn sie ist Eingang der Freigabe
für zwei Gruppen.

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| G1 Formen | je Form aus `SPEC-111` ein Beispiel, eines in einer Hilfsdatei ohne Testfall, eines über eine zweite Hilfe unter `src/test/`; Klasse des Tests am Ganzen, Begleitobjekt, Kommentar, Unit-Test | je Form ein Befund, sonst keiner | je Form ihre Erkennung entfernen; Hilfsdateien auslassen; nur die erste Hilfe verfolgen | `make solid-fixtures` |
| G2 Genau einer | Klasse des Tests am Ganzen fehlt; sie startet das Ganze nicht | Befund an ihrem Pfad | Prüfung auf Vorhandensein entfernen | `make solid-fixtures` |
| G3 Ausnahme | offener Slice; abgeschlossener Slice | kein Befund; Exit 2 | Regel nicht unter den ausnehmbaren; Slice nicht prüfen | `make solid-fixtures` |
| G4 Bericht | Test am Ganzen fehlt; nicht bestanden | Exit 1 | Prüfung entfernen | `make e2e-report-selbsttest` |
| G5 Messung | ein kurzer Lauf von `auftragsmessung.sh` am neuen Ort; Startprobe | Protokoll mit denselben Spalten; Probe grün | Quellsatz im Init-Skript nicht anlegen | Messung, Startprobe |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-111`, `SPEC-253`, `SPEC-080` | G1, G2, G3 |
| DoD B; `SPEC-283` Nr. 4 | G4 |
| DoD C | G5 |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 4: G1; Nr. 2, genau einer: G2; Nr. 5: G3; Bericht: G4. Nr. 1 und Nr. 2 (alle Bausteine, Start und Beenden) nicht hier: slice-861, slice-859 und die Slices der Bausteine |
| Fitness Function der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) | G3 |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- Lastenheft 0.140.0 ist freigegeben,
  [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) ist angenommen, und die
  Ergänzungen der Spezifikation liegen auf `main` (erfüllt).
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er ändert keine Hauptquelle und läuft neben jedem Slice der Welle. Gemeinsam ist
allein `tools/repo/solid/ausnahmen.txt`.

**Rückführungen:**

- `in-progress` → `open`: Eine Form des Starts lässt sich im Syntaxbaum nicht erkennen; dann entscheidet
  der Architect.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Einen Start über eine Hilfe in den Hauptquellen sieht die Regel nicht. Die Klassenladerfälle je
  Baustein und das Review halten das. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Name und Beschreibung eines geänderten Falls nennen, was er danach belegt.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
