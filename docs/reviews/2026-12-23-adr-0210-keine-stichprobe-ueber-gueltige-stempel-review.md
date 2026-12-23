# Review-Report: ADR-0210 — Keine Stichprobe über gültige Stempel

**Review-Art:** ADR-Review samt Entwurf der Spezifikation

**Gegenstand:** [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) (`Proposed`) am Commit
`a77e580a1`, Zweig `plan-start`, samt Entwurf zu SPEC-513 Anm. 6 und SPEC-542 Anm. 10.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> Zitier-Form: Kennungen, Nummern und wörtliche Anfänge statt Zeilennummern; Zeilen wandern.

## Eingangs-Kontext

Der Koordinator nennt als Entscheidung des Operators: „Stichprobe bitte sofort und dauerhaft abschalten“, der Bau ist
freigegeben, von Hand geschriebene Stempel müssen nicht abgefangen werden. Geprüft ist, ob der Text sie vollständig und
widerspruchsfrei trägt. Die Entscheidung selbst ist nicht Gegenstand.

## Vorgehen

- Jede Nennung von „Stichprobe“ in Spezifikation, `docs/plan/adr/`, `harness/`, `tools/repo/`, `AGENTS.md`, `repo.mk`
  und `docs/developer/` am genannten Commit gesucht und gegen Umfangstabelle, Entwurf und Textliste gehalten.
- Die sechs ersetzten Zitate zu Nr. 9, Nr. 10 und SPEC-542 Nr. 4 maschinell mit der Spezifikation verglichen.
- P1 bis P8 gegen `tools/repo/stempel.sh` und die drei Proben gelesen. Keine Mutation wurde gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | [ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 1 begründet, warum die Berichte der Testkit-Einheiten keine Prüfsumme bekommen: „Die Stichprobe vergleicht sie schon Byte für Byte“. Dieser Grund entfällt mit der automatischen Stichprobe. Die Umfangstabelle nennt nur Nr. 2 und die Konsequenzen; nach „Alles hier nicht Genannte gilt fort“ bliebe der Grund stehen | [ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 1; [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 5 | Umfang der Ablösung | ja, Textvergleich | Teilablösung lässt eine Stelle aus |
| F-2 | LOW | Vorgaben und Geschichte nennen nur „Stichprobe bitte abschalten“. „Sofort und dauerhaft“ und die Freigabe des Baus fehlen | Auftrag | Kontext; Geschichte | ja | Entscheidung unvollständig festgehalten |
| F-3 | LOW | Der zweite Trigger („ein CI-Runner hinzukommt“) stellt die Entscheidung ohne neuen Anlass wieder zur Wahl. Das passt nicht zu „dauerhaft“ | Auftrag | Re-Evaluierungs-Trigger | ja | wie F-2 |
| F-4 | LOW | `harness/sensors/stempel-check.md` §Grenze sagt auch: „Eine geänderte Messdatei mit nachgetragener Prüfsumme findet sie allein, wenn …“. „Sie“ ist die Stichprobe; die Textliste nennt nur den Satz davor | Texte außerhalb | Tabelle | ja | Textliste unvollständig |
| F-5 | LOW | Entwurf zu `AGENTS.md` §3.8: „darüber hält der Reviewer die Regel“ ist verkürzt aus „Darüber hinaus“ und sagt etwas anderes | `AGENTS.md` §3.8 | Texte außerhalb | ja | Wortlaut |
| F-6 | INFO | `BEO-ALL/eingang-eines-stempels-fehlt/observation.md` sagt „bis die Stichprobe sie trifft“. Auf diese Beobachtung zeigt der erste Trigger | Trigger | Texte außerhalb | ja | wie F-4 |

F-2 bis F-6 blockieren nicht. F-1 ist kein Widerspruch zur Entscheidung; er gehört vor die Annahme, weil die ADR danach
nicht mehr geändert wird.

## Wortlaut

**F-1**, neue Zeile der Umfangstabelle vor
„[ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 2“:

| Stelle | Ausgang |
|---|---|
| [ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 1, Grund „Die Stichprobe vergleicht sie schon Byte für Byte“ | abgelöst: Die Berichte der Testkit-Einheiten bleiben ohne Prüfsumme. Ein von Hand geänderter Bericht hält, bis ein Eingang sich ändert; nach Vorgabe des Operators muss ihn kein Lauf finden |

**F-2**, Kontext, letzter Satz der Vorgaben, statt „Stichprobe bitte abschalten“:

> Die Stichprobe wird sofort und dauerhaft abgeschaltet; der Bau ist freigegeben.

Geschichte, Verweis zu „Proposed“:

> Entscheidung des Operators vom 2026-12-23: Stichprobe sofort und dauerhaft abschalten, Bau freigegeben

**F-3:** Den zweiten Trigger streichen. Der erste genügt als beobachtbare Bedingung.

**F-4**, Zeile `harness/sensors/stempel-check.md` der Textliste:

> Grenze: Den von Hand geschriebenen Stempel findet kein Lauf von sich aus. Eine geänderte Messdatei mit nachgetragener
> Prüfsumme fällt allein auf, wenn `STICHPROBE` die Einheit nennt und ein Modul mit der frischen Messung unter seine
> Untergrenze fällt.

**F-5:**

> Einen von Hand geschriebenen Stempel mit passendem Hash findet kein Lauf von sich aus; hier und darüber hinaus hält
> der Reviewer die Regel.

**F-6**, in die Textliste aufnehmen; Satz in `observation.md`:

> … und die Einheit gilt weiter als `PASS`, bis sich ein bekannter Eingang ändert.

## Negativbefunde

- **[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md):** Leitsatz, Nr. 8, Konsequenzen, Zeile der
  Fitness Function und Trigger sind vollständig erfasst. Kein
  Volllauf und die Hash-Funktion als Eingang gelten fort.
- **Weitere ADRs:** [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) sind erfasst.
  [ADR-0104](../plan/adr/0104-ausfuehrung-von-gradle-in-den-gates.md) und
  [ADR-0105](../plan/adr/0105-trennung-der-gradle-daemons-je-klon.md) sind `Deprecated`.
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) brauchen keine Änderung.
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) meint eine andere
  Stichprobe. Der Trigger in [ADR-0160](../plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md)
  „bei lauter passenden
  Stempeln und grüner Stichprobe“ bleibt auch ohne Stichprobe sinnvoll.
- **SPEC-513 Nr. 6:** Gegenüber heute fehlen allein die Wahl nach dem Hash und ihre Folgen. Reihenfolge der
  drei Selbsttests, Beleggruppe, Testkit-Vergleich, Gradle-Exit und Bericht sind erhalten. Dass eine Kennung ohne
  passenden Stempel Exit 2 ist, steht neu im Text und entspricht dem Skript.
- **Folgestellen:** Alle sechs Zitate sind wortgleich. SPEC-513 Nr. 1, 5, 7 und 8, SPEC-537, SPEC-542 Nr. 10 und 11 und
  SPEC-545 setzen keine automatische Stichprobe von `make test` voraus.
- **`STICHPROBE_INTEGRATION`:** unberührt. Die Auswahlregel zieht mit gleichem Inhalt nach SPEC-542 Nr. 4; P8 hält sie.
- **Fälle:** P1 bis P3 treffen beide Zweige der Wahl im Skript. P4, P7 und P8 haben Vorgänger in den Proben. P5 und P6
  haben im Skript eine Stelle, die ihre Mutation entfernt.
- **Decken-Regel:** Der Entwurf nennt in der Spezifikation weder ADR noch Slice.

## Verdikt

**Annehmbar: ja**, mit dem Wortlaut zu F-1 vor der Annahme. F-2 bis F-6 sind Textkorrekturen und können im selben Zug
mitgehen. Eine weitere Runde ist nicht nötig.

## Nachtrag: Übernahme gegengelesen

**Gegenstand:** Commit `ddf8db33b` auf `plan-start`. **Ergebnis: in Ordnung**, keine neuen Befunde.

- **F-1 bis F-5:** eingearbeitet wie vorgeschlagen; der Trigger zum CI-Runner ist gestrichen.
- **F-6:** Die Abweichung ist richtig. `observation.md` ist nach Baseline-Regelwerk `modul-06-roadmap.md` ab Anlage
  unveränderlich, `state.md` trägt den veränderlichen Stand. Mein Vorschlag hatte das übersehen.
- **SPEC-513 Anm. 6 Nr. 6:** maschinell wortgleich mit dem geprüften Entwurf, bis auf den Umbruch. Nr. 9 (vier
  Änderungen), Nr. 10 und SPEC-542 Anm. 10 Nr. 4 (zwei Änderungen) stimmen beim Lesen mit ihm überein.
- **Reststellen:** Jede verbliebene Nennung in der Spezifikation meint die Wahl von Hand, den Wert der Herkunft, die
  Integrationsstufe oder die Historie. Die Texte in `AGENTS.md`, `harness/` und `docs/developer/` ändert erst der Bau.
- **ADR-Index:** Die Teilablösung steht bei allen fünf betroffenen ADRs.
