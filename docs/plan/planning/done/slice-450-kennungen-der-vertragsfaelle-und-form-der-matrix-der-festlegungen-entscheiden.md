# Slice slice-450: Kennungen der Vertragsfälle und Form der Matrix der Festlegungen entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Architect-Slice am Werkzeug der Matrix, ohne
eigene Untergrenze wie
[slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md);
er zählt nicht gegen das WIP-Limit in §5 der Welle, weil er weder `tools/repo/coverage/untergrenzen.txt` noch
`SPEC-539` schreibt. Er steht nicht in `wave-004-kern`: Er ändert `SPEC-545` Anm. 12 und die Zeilen der Kataloge, kein
Verhalten des Hauptcodes.

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1, Nr. 3 und Nr. 5;
ist `Accepted` und wird nicht überschrieben, eine Änderung kommt als Folge-ADR) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Teststufen, E2E-Szenarien) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Keine neue Anforderung
des Lastenhefts.

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b) und Nr. 4 · `SPEC-242` (Zeilen
`PSEUDO-E2E-nnn`) · `SPEC-283` Nr. 4 und `SPEC-089` (Katalog der Szenarien, nur gelesen) · die Tabellen der
Katalog-Kennungen der Vertragsfälle (`*-CT-*`, `*-SC-*`, `ISO-*`).

**Verantwortlich:** Codex · Zweig `slice-450`

**Autor:** Claude (Planner, aus der Frage des Nutzers vom 2026-12-14, was `PSEUDO-E2E-009.10` sei und wo sie stehe).
**Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet, wie eine Kennung eines Vertragsfalls im Testcode
(`ContractCase("PSEUDO-E2E-009.10",
…)`) und in der Matrix `docs/developer/spec-abdeckung.md` zur Spezifikation findbar und prüfbar ist, und legt es in
`SPEC-545` Anm. 12 fest. Anlass: Die Kennung `PSEUDO-E2E-009.10` steht in keiner Zeile der Spezifikation; die Zeile
`PSEUDO-E2E-009` in `SPEC-242` beschreibt drei Fälle in Prosa („zweiter Fall“, „dritter Fall“), die Teilnummern
`.1` bis `.11` nennt nur der Code. Kein Wächter sieht das: `.d-check.yml` führt keine `ids`-Klasse für diese
Kennungen, und `make spec-abdeckung` liest die Kennung eines Vertragsfalls aus dem Bericht ohne Definition
(Anm. 12 Nr. 2 b): „ein Tag ist dafür nicht nötig“). Der Nutzer will zusätzlich Markdown-Links je Kennung in der
Matrix, die `d-check` prüft.

**Ausgangsstand** (gemessen 2026-12-14 am Stand `d05bd69f5`; das Werkzeug-Slice
[slice-451](../in-progress/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md)
misst am Start neu):

- **`ContractCase("…")` in `blf/testing/blf-testing/src/main`, Kennung der Form `<FAM>-<TYP>-<n>[.<m>]`:** 307
  Vorkommen, 287 verschieden, davon 33 mit Teilnummer. Messbefehl:
  `grep -rhoE 'ContractCase\("[A-Z]+-[A-Z0-9]+-[0-9]+(\.[0-9]+)?"' blf/testing/blf-testing/src/main | sort | uniq -c`
- **alle `ContractCase(` im selben Baum:** 368 Aufrufe; außerhalb der Form: `ISO-01` bis `ISO-10` ohne Familie (acht
  verschiedene) und `"PQP-SC-%02d".format(number)` (Schablone, die ein Textleser nicht auflöst). Messbefehl:
  `grep -rho 'ContractCase(' …` und `grep -rhoE 'ContractCase\("[^"]*"' …`
- **Kennungen im Code, Basis ohne `.m`:** 265 verschieden. Messbefehl: wie oben, `.m` abgeschnitten, `sort -u`
- **davon als Tabellenzeile (`| KENNUNG |` am Zeilenanfang) in `spec/specification.md`:** 34. Messbefehl:
  ``grep -qE "^\| .?$i.? \|" spec/specification.md`` je Kennung (`.` steht für den optionalen Backtick)
- **davon nur als Wort im Text der Spezifikation, ohne Zeile:** 94. Messbefehl: `grep -qF "$i" spec/specification.md`
- **davon nirgends in der Spezifikation:** 137 (Familien `ALW-SC`, `BGW-SC`, `BLR-SC`, `FLC-SC`, `OBP-SC`, `OCP-SC`,
  `OQP-SC`, `PQP-SC`, `RJP-SC`, `UVP-SC`, Teile von `MSG-CT`). Messbefehl: wie oben
- **Teilnummern im Code:** `PSEUDO-E2E-006.1` bis `.24` (22 von 24; es fehlen `.16`, `.20`) und `PSEUDO-E2E-009.1` bis
  `.11` (11 von 11); die Spezifikation nennt keine. Messbefehl:
  `grep -rhoE 'ContractCase\("[A-Z]+-[A-Z0-9]+-[0-9]+\.[0-9]+"' …`
- **Doppelungen im Code:** 4 Kennungen, 24 Vorkommen: `PERS-CT-01` elfmal (elf Datei-Verträge), `PERS-CT-18` neunmal,
  `PERS-CT-04` und `PERS-CT-07` je zweimal in zwei Verträgen. Messbefehl: `… | sort | uniq -cd`
- **Kennungen in `iam/testing/open-iam-testing` (`ContractCase`):** 111 verschieden; 16 mit Tabellenzeile, 2 nur im
  Text, 93 nirgends. Messbefehl: wie oben, Pfad `iam/testing/open-iam-testing`
- **`<FAM>-E2E-<n>` in `referenzanwendung`, `tools`, `iam` (Quelltext, Skripte):** 7 verschiedene. Messbefehl:
  `grep -rhoE '\b[A-Z]{2,}-E2E-[0-9]+' --include=*.kt --include=*.sh referenzanwendung tools iam`
- **Zeilen der Matrix mit Code-Span-Kennung ohne Link:** 992, davon `SPEC-<NNN>` 495 (277 mit Überschrift in der
  Spezifikation, 218 nur als Tabellenzeile), übrige 497 (496 verschieden: 58 als Tabellenzeile, 96 nur im Text, 342
  nirgends). Messbefehl: `` grep -c '^| `' docs/developer/spec-abdeckung.md `` und `grep -v` je Familie
- **Zeilen der Matrix mit Link:** 212 (172 `LH-FA`, 40 `LH-QA`), dazu die Verfeinerung `LH-FA-<NN>.<a>` auf ihre
  Überschrift in der Spezifikation. Messbefehl: `grep -c '^| \[' docs/developer/spec-abdeckung.md`
- **Link auf einen Anker, den die Zieldatei nicht hat:** `d-check` meldet `anchor-missing` („Anker entspricht keinem
  Heading-Slug und keinem HTML-Anker der Zieldatei“), `make docs-check-host` Exit 1; ein Heading-Slug oder ein
  HTML-Anker (`<a id>`) genügt. Messbefehl: gestellt am 2026-12-14: Zeile der Matrix auf `…specification.md#adp-sc-01`
  gesetzt, `make docs-check-host`, zurückgesetzt
- **Zeilenlänge der Matrix:** `docs-check-host` nimmt Zeilen mit einem Wort über 120 Zeichen aus (523 Zeilen im Repo,
  11 in der Matrix); eine Zeile mit langem Link bleibt damit zulässig. Messbefehl: `make docs-check-host` (Meldung der
  Zeile `linelength`)
- **Erwähnungen von `<FAM>-(CT|SC|E2E)-<n>` in Markdown:** 3073 in 291 Dateien, davon 1535 in `spec/specification.md`.
  Messbefehl: `git grep -hoE '\b[A-Z]{2,8}-(CT|SC|E2E)-[0-9]+' -- '*.md' ':!.harness'`

Die Zahlen belegen: Nur 34 von 265 Kennungen im Code haben eine Tabellenzeile (231 keine); die Spezifikation nummeriert
keine der 33 Teilnummern (`PSEUDO-E2E-006.n` und `-009.n`); die
Matrix führt Kennungen, die kein Mensch und kein Werkzeug zur Spezifikation zurückverfolgt.

**Fragen an den Architect** — je Frage mit Lesarten und Wortlaut; der Planner schlägt keine vor:

1. **Form der Teilfall-Kennung.** Wortlaut `SPEC-545` Anm. 12 Nr. 1 a): „eine Katalog-Kennung: ein Wert der Form
   `<PRÄFIX>-<Nummer>` … in der ersten Spalte einer Tabelle dieser Spezifikation“; Nr. 2 b): Bei Vertragsfällen ist
   die `ruleId` die Kennung, „ein Tag ist dafür nicht nötig“. `SPEC-242`: Die Tabelle führt `PSEUDO-E2E-009` als eine
   Zeile, die Spalte „Ablauf“ nennt „zweiter Fall“ und „dritter Fall“.
   Lesart A: Die Spezifikation nummeriert die Teilfälle `<ID>.<n>` als eigene Zeilen (oder eigene Spalte) der Tabelle;
   `<Nummer>` in Nr. 1 a) schließt `.<n>` ein. Lesart B: Die Teilnummern bleiben Interna des Katalogs im Code; die Zeile
   der Spezifikation ist die Familie, und jeder Teilfall trägt die Zeile als Eltern-Kennung, die ein Werkzeug aus der
   Kennung abschneidet (`.<n>`). Lesart C: Es gibt keine Teilnummern; jeder Teilfall bekommt eine eigene Kennung der
   Form `<PRÄFIX>-<Nummer>` mit Zeile.
2. **Ort und Form der Liste.** Lesart A: Je Familie eine Tabelle in der Spezifikation, deren erste Spalte die Kennung
   ist (wie `SPEC-242`, `SPEC-304`); die 231 Kennungen ohne Zeile bekommen eine. Lesart B: Der Katalog im Testkit ist
   die Quelle, die Spezifikation führt je Familie eine Zeile mit Spanne und Art („`FLC-SC-01` bis `FLC-SC-23`: …“);
   Nr. 1 a) und Nr. 4 sagen dann, wann eine Kennung dieser Spanne „definiert“ ist. Lesart C: Eine Kennung ohne Zeile
   bleibt zulässig, wenn ihre Familie in einer Überschrift der Spezifikation steht (kein Wächter für die Einzelnummer).
3. **Gewollte Doppelungen.** `PERS-CT-01` steht in elf Verträgen (je ein Port-Vertrag), `PERS-CT-18` in neun, `-04`
   und `-07` in je zwei. Lesart A: Eine Kennung ist je Vertrag (`portId`) gleich zu lesen; die Spezifikation sagt es und
   führt die vier Kennungen als Liste mit erlaubter Zahl; jede andere Doppelung ist Befund. Lesart B: Die Kennung
   trägt den Port (`PERS-CT-01` je `portId` als Paar); die Matrix führt das Paar. Lesart C: Keine Doppelung; die Fälle
   bekommen je Vertrag eigene Kennungen.
4. **Reichweite.** Gemessen sind `blf-testing/src/main` (307), `iam/testing/open-iam-testing` (111 verschiedene) und
   sieben `…-E2E-<n>` in Quelltext und Skripten von `referenzanwendung`, `tools`, `iam`. Lesart A: nur
   `ContractCase`-Kennungen beider Testkits. Lesart B: zusätzlich Szenario-Kennungen der E2E-Quellsätze und
   Integrations-Skripte. Lesart C: jede Kennung der Form `<FAM>-(CT|SC|E2E)-<n>` im Quelltext. Die Wahl bestimmt, ob
   `SPEC-283` Nr. 4 und `SPEC-089` (Katalog der Szenarien je Familie, bereits Gate in `make e2e-report`) dieselbe
   Prüfung zweimal tragen.
5. **Richtung der Prüfung.** Lesart A: Code → Spezifikation (jede Kennung im Code ist geführt). Lesart B: auch
   Spezifikation → Code (jede Zeile hat einen Fall; heute haben `PSEUDO-E2E-001` bis `-022` außer `006` und `009` im
   Testkit keinen `ContractCase`, ihr E2E-Träger steht in offenen Slices wie slice-168 und slice-280). Lesart C:
   Teilnummern
   zusätzlich lückenlos und ohne Doppelung (`.16` und `.20` in `PSEUDO-E2E-006` fehlen heute).
6. **Form der Matrix.** Wortlaut Nr. 3 b): „Eine Kennung des Lastenhefts trägt einen Link auf ihre Überschrift dort.“
   Die Matrix führt `SPEC-<NNN>` und Katalog-Kennungen als Code-Span ohne Link. Lesart A: Link nur, wo die Zieldatei
   eine Überschrift hat (`SPEC-<NNN>` mit Überschrift: 277 von 495), der Rest bleibt Code-Span; Nr. 3 b) sagt es.
   Lesart B: Jede Kennung trägt einen Link; wo keine Überschrift steht, führt er auf die Überschrift des Abschnitts, der
   die Tabelle trägt. Lesart C: Jede Kennung trägt einen Link; die Spezifikation setzt je Tabellenzeile einen
   HTML-Anker (`<a id>`), den `d-check` als Ziel kennt. Lesart D: Eine Spalte „Fundstelle“ trägt den Link, die Kennung
   bleibt Code-Span. Der Entwurf des Architects nennt je Familie das Ankerziel und was für Kennungen ohne Anker
   gilt; ein Link auf einen Anker, den es nicht gibt, bricht `make docs-check-host` (siehe Messung).
7. **Träger der Prüfung.** Lesart A: ein Befund von `make spec-abdeckung` (Exit 1 wie `nicht-definiert`; das Target
   steht außerhalb von `make gates`, der Selbsttest darin). Lesart B: ein eigenes Target in `make gates`, das den
   Quelltext liest und kein `make test` braucht (`PQP-SC-%02d` ist dann eine Grenze). Lesart C: `.d-check.yml` führt
   eine `ids`-Klasse für Katalog-Kennungen (3073 Erwähnungen in Markdown müssten dann einen Link tragen; `.d-check.yml`
   ändert dieser Slice nicht, er nennt nur die Lesart).
8. **Folge-ADR.** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) legt Nr. 1 (Tag)
   und
   Nr. 5 (Reichweite) fest und ist `Accepted`; ob die Prüfung der Kennungen der Vertragsfälle eine Folge-ADR mit
   `Schärft:` auf `SPEC-545` verlangt, oder ob [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) betroffen
   ist,
   entscheidet der Architect als erste Aufgabe; der Planner schreibt sie nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Werkzeug, an der Matrix, am Selbsttest oder an `harness/` — das trägt
  [slice-451](../in-progress/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md);
  die Entscheidung geht dem Bau voraus, sonst baut der Lauf eine Lesart.
- Keine Änderung von Testquelltext und keine Umnummerierung von Kennungen im Code — bei Lesart C der Fragen 1 oder 3
  trägt
  sie ein Folge-Slice, den der Planner nach der Entscheidung schneidet; dieser Slice bliebe sonst ein Test-Slice mit
  einem Entscheidungs-Gegenstand.
- Keine Änderung des Lastenhefts und keine Anforderung — die Kennung eines Vertragsfalls ist Technik; sie ist
  fortschreibbar ohne Change Request.
- Keine Änderung von `.d-check.yml` — Lesart C der Frage 7 wäre eine Konfigurationsänderung des Gates (AGENTS.md §3.6
  gilt
  für Senkungen, diese wäre eine Verschärfung), sie gehört in den Werkzeug-Slice, wenn der Architect sie wählt.
- Keine Entscheidung über die Fragen von
  [slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)
  (eingerückte Tabelle, Herkunft des Verbraucher-Projekts) und
  [slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md)
  (Stelle des Tags) — sie berühren dieselbe Anm. 12; die Reihenfolge regelt §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Der Architect hat die Fragen 1 bis 8 aus §1 beantwortet, je Frage mit der gewählten Lesart und dem
      Grund in §7; die Messung aus §1 ist am Start neu gelaufen, und jede Abweichung von der Tabelle steht in §7.
- [x] Spezifikation: Die gewählten Lesarten stehen in `SPEC-545` Anm. 12 (Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4) und, wo
      Frage 1 oder 2 es verlangt, in den Tabellen der Kennungen; jede Änderung trägt eine Historienzeile ohne ADR- oder
      Slice-Kennung. Die Zeile je Kennung, die die Entscheidung verlangt, steht in der Spezifikation: Die Zahl der
      neuen Zeilen steht in §7 und wird mit dem Messbefehl aus §1 belegt.
- [x] Übergabe: §7 nennt dem Werkzeug-Slice
      [slice-451](../in-progress/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md)
      je Befund der neuen Prüfung Grund, Exit und Form des Beispiels sowie die Form der Matrix
      (Link je Kennung, Ankerziel je Familie, Kennungen ohne Anker) und, wenn Frage 4 oder 5 es verlangt,
      die Slices für Umnummerierung im Code; eine
      Folge-ADR zu [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) trägt `Schärft:`
      auf `SPEC-545` und steht im ADR-Index, oder §7 sagt, warum keine nötig ist.
- [x] Kein Test-Slice: Zustandsraum und Satztabelle trägt der Werkzeug-Slice; dieser Slice ändert keinen Testquelltext
      und kein Werkzeug (Diff: `spec/`, gegebenenfalls `docs/plan/adr/`).
- [x] Kein Stempel entsteht neu: `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, belegt in §7 ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff berührt
      keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, also fährt die Closure kein E2E-Target.
- [x] `make gates` grün auf dem Umsetzungsstand. Die Closure prüft den vollständigen Lieferstand erneut.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Die Liefer-Punkte sind die ersten drei: Entscheidung, Spezifikation, Übergabe; die übrigen Punkte belegen sie.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4, Historie) | update | Form der Kennung, Doppelung, Befunde, Link je Kennung in der Matrix |
| `spec/specification.md` (Tabellen der Kennungen: `SPEC-242` und die Kataloge der Vertragsfälle) | update, je nach Frage 1 und 2 | Zeilen oder Spannen für die Kennungen, die heute keine haben; die Zahl steht in §7 |
| `docs/plan/adr/` (Folge-ADR, falls der Architect sie verlangt), `docs/plan/adr/README.md` | neu, update | Schärfung von [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) mit `Schärft:` auf `SPEC-545`; Index nach `AGENTS.md` §5 Nr. 3 |
| `docs/plan/planning/open/slice-451-…md` | update | Zustandsraum und Datei-Tabelle des Werkzeug-Slice gegen die Entscheidung nachziehen |

- **Ansatz:** Erst die Messung am Start neu fahren (Befehle in §1), dann je Frage Lesart wählen. Jede Lesart nennt,
  welche
  Stelle der Spezifikation sich ändert und wie viele Zeilen; der Architect stellt dazu je Frage die Gegenprobe
  („welche Kennung aus §1 fiele durch“) und trägt die Antwort in §7.
- **Nicht entschieden hier:** Welche Lesart gilt, entscheidet allein der Architect.
- **Abgleich mit den Nachbarn:** Anm. 12 Nr. 1 a) berührt auch
  [slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)
  (eingerückte Tabelle gilt als Definition?), Nr. 1 c), Nr. 4 und Nr. 5
  [slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md).
  Der Architect liest deren Plan vor Frage 1 und 7 und nennt in §7, wo seine Fassung mit ihnen zusammenfällt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `SPEC-545` Anm. 12. Geprüft wird am Start mit
`git grep -l 'spec-abdeckung\|SPEC-545' -- docs/plan/planning/in-progress/`; trifft es
[slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md) oder
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md),
wartet dieser Slice bis zu ihrer Closure oder die drei Architect-Läufe fallen in einen Lauf. Der Planner entscheidet
das am Start und hält es in §7 fest. Der Slice startet mit dem Architect. Der Werkzeug-Slice beginnt, wenn die
Entscheidung in §7 steht.

Auf `a6048071d` liegt
[Slice 464](../done/slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md)
in `done/`. Die laufenden Modul-Slices 341 und 348 ändern in der Spezifikation ihre Abdeckungs-Untergrenzen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die gewählten Lesarten verlangen mehr als 60 neue Zeilen
  in den Tabellen der Spezifikation (die Zahl steht in §7); dann teilt der Planner nach Familie der Kennung und der
  Architect-Lauf schließt mit der Form, die Zeilen je Familie tragen eigene Slices.
- `in-progress` → `open` (blockiert): Lesart C der Frage 1 oder 3 verlangt die Umnummerierung im Code, und
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) oder
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  steht
  in `in-progress/` und ändert dieselben Fälle (`git grep -l 'blf-testing' -- docs/plan/planning/in-progress/`); der
  Planner schneidet den Umnummerierungs-Slice nach deren Closure, §7 nennt die Dateien.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Entscheidung steht in §7 (acht Fragen mit Lesart und Grund), die Spezifikation trägt sie mit Historienzeile und,
falls
verlangt, Folge-ADR auf `Accepted`, `make gates` ist auf dem Stand grün, der nach `main` geht,
und §7 übergibt die Form an
[slice-451](../in-progress/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).
Der Lerneintrag benennt die Spec-Lücke oder die Regel: ob eine Kennung im Code eine Zeile der Spezifikation braucht,
bevor sie im Code stehen darf, und wo dieser Satz künftig steht
(Regel des Architects, `.claude/agents/`, oder `SPEC-545`).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Nummerierung der Teilfälle (Lesart A, Frage 1) und die Zeilen für 231 Kennungen (Frage 2) machen die
  Spezifikation länger und verlagern Wortlaut in den Test (`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`); die Kennung
  prüft ein Werkzeug auf Existenz, nicht darauf, ob der Fall die Zeile trägt. Gegenmittel: Der Architect nennt die
  Grenze in Anm. 12 Nr. 6.
- Zwei weitere Architect-Slices (442, 443) ändern dieselbe Anm. 12; getrennte Läufe schreiben gegeneinander.
  Gegenmittel:
  §4 (Start-Bedingung) und der Abgleich in §3.
- Die Messung zählt „Tabellenzeile“ an `^| KENNUNG |` am Zeilenanfang; eine eingerückte Tabelle
  ([slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md))
  zählt nicht mit und erhöht 34 und 94 zulasten von 137. Gegenmittel: Die Messung am Start benennt das Muster und zählt
  eingerückte Zeilen getrennt.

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

Der Umsetzungsstand `480ea7896` bestand `make gates` mit Exit 0. Die Nacharbeit `bbf3dd773` präzisiert
den Geltungsbereich der Zielzuordnung und führt den zusätzlichen Soll-Fall in der Übergabe.
Das [Review](../../../reviews/2026-12-15-slice-450-review.md) bestätigt beide Korrekturen. Die
[Verifikation](../../../reviews/2026-12-15-slice-450-verifikation.md) bestätigt auf der Nacharbeit
`make stempel-check` mit gültigen Integrations- und Generatorstempeln und `make docs-check-host`.
Der Diff enthält keinen E2E-Auslöser. Die Closure prüft den Lieferstand nach dem Lifecycle-Wechsel
mit `make gates`. Die Paarungsprüfung findet in der Wellen-Closure statt.


### Messung und Entscheidungsentwurf

Die Ist-Messung gilt für den veröffentlichten Stand `ad940fdd4`. Zwischen `a6048071d` und diesem Stand sind die
beiden Testkit-Quellbäume, die Spezifikation, das Werkzeug und die Matrix bytegleich. Die 558 Kennungsvorkommen
der vorhandenen Testkit-Berichte im Hauptcheckout stimmen beim Vergleich sortiert mit dem PASS-Vertragsbericht
des Archivlaufs auf der Basis `a6048071d` überein.

| Merkmal | Messung auf `ad940fdd4` |
|---|---|
| BLF, einfache bisherige Literalform | 309 Vorkommen, 289 Kennungen, 258 verschiedene Basiskennungen. |
| BLF, Definitionen der 258 Basiskennungen | 94 Katalogzeilen, 28 nur im Text, 136 im Spec-Text nicht gefunden. |
| IAM, einfache bisherige Literalform | 109 Kennungen, 16 Katalogzeilen, keine nur im Text, 93 im Spec-Text nicht gefunden. |
| Gesamte Kotlin-Quellen beider Testkits | 482 `ContractCase`-Aufrufe und 376 verschiedene statisch extrahierbare Literale. |
| PASS-Berichte beider Testkits | 558 Einträge, 489 verschiedene Kennungen, 456 Basiskennungen. 113 Kennungen fehlen als erfasstes Literal. |
| Fehlende Basisdefinitionen | 335 Werte in 32 Familien. Jede Familie bildet einen durchgehenden zweistelligen Bereich oder einen Einzelwert. |
| Teile | `PSEUDO-E2E-006` vollständig `1–24`, `PSEUDO-E2E-009` vollständig `1–11` im Bericht. Die frühere Lücke entfällt im Bericht. |
| Doppelung | Zehn Kennungen an verschiedenen Ports, kein wiederholtes Paar. `ISO-01` erscheint an 24 Ports. |
| Linkziel | Sechs Katalogkennungen der Matrix unter unterschiedlichen Spec-Überschriften. |
| Matrix | 1.001 Zeilen mit Code-Span, davon 499 Spec-Zeilen. 214 Linkzeilen, davon 173 fachliche und 41 Qualitätsanforderungen. |
| Spec-Fundstellen | 495 verschiedene Kennungen in diesen Zeilen, davon 277 mit Überschrift und 218 allein mit Tabellenzeile. |
| Enger BLF-Abgleich der Literale | Vier wiederholte Kennungen wie zuvor, zusammen 24 Vorkommen. Der Bericht deckt zusätzlich weitere Ports ab. |
| E2E-Kennungen der drei Suchbäume | Sechs unterschiedliche Quellvorkommen; die Berichtsauswertung folgt ihrer Stufe. |
| Markdown-Erwähnungen | 3.500 Vorkommen in 342 versionierten Dateien, davon 1.541 in der Spezifikation. |

Die Zeilen des Spec-Katalogs wurden mit dem vorhandenen Definitionsleser von `tools/repo/spec-abdeckung.sh`
ermittelt. Die Literalmessung und die Berichtsmessung unterscheiden Aufrufvorkommen, vollständige Kennung und
Basiskennung. Der Rohabgleich und die 32 fehlenden Familienbereiche liegen in der ignorierten
Laufablage zu Slice 450.

| Frage | Lesart und Gegenbeispiel |
|---|---|
| 1 · Teilfälle | B mit expliziter Teilmenge. `PSEUDO-E2E-009.10` führt zu seiner Szenarioüberschrift. `.12` ergibt einen Befund. |
| 2 · Liste | B mit exakten Bereichen. `PQP-SC-01` bis `PQP-SC-51` sind enthalten, `PQP-SC-52` und die Kurzform `PQP-SC-1` fallen auf. |
| 3 · Doppelung | B für die Fallidentität. `PERS-CT-01` bleibt je Port auswertbar. Die Contract-Spalte zählt nur gültige `PASS`-Paare. |
| 4 · Reichweite | A für die Berichte beider Testkits. Der Bericht wertet generierte Fallnamen aus, etwa bei `PQP-SC`. |
| 5 · Richtung | A. Eine geführte Kennung ohne Eintrag im aktuellen Bericht bleibt eine zulässige Festlegung. |
| 6 · Matrix | B. Alle definierten Kennungen verlinken ihre Überschrift. `ISO-01` braucht eine eindeutige kanonische Zuordnung. |
| 7 · Prüfung | A. Unbekannte Kennungen, doppelte Paare und ungültige Matrixziele ergeben Exit 1. Ohne Nachweis allein bleibt Exit 0. |
| 8 · ADR | Folge-ADR zur Vertrags- und Linkprüfung. Die bestehenden Stellenprüfungen und Teststufen gelten weiter. |

Für die doppelt geführten Kennungen zeigt das Matrixziel auf die Portdefinition beziehungsweise den allgemeinen
Mandantentrennungsnachweis.

| Kennung | Kanonisches Ziel | Weitere Definition |
|---|---|---|
| `AKP-CT-03` | `SPEC-458` | `SPEC-087` |
| `ISO-01` | `SPEC-304` | `SPEC-458` |
| `LKP-CT-03` | `SPEC-500` | `SPEC-087` |
| `PKP-CT-03` | `SPEC-236` | `SPEC-087` |
| `PRC-CT-06` | `SPEC-454` | `SPEC-087` |
| `SPV-CT-03` | `SPEC-500` | `SPEC-087` |

Die Folge-ADR [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) steht mit Variante C auf
`Accepted`. Der Operator hat am 2026-12-15 „adr 0114 accepted“ entschieden. Die Spec führt die Bereichs- und
Zieltabellen unter Anm. 12 und die zwei Teilmengen direkt in den Szenariozeilen von `SPEC-242`. Der Abgleich
expandiert die 32 Bereiche auf 335 verschiedene Basiskennungen aus dem gemessenen Bericht. Die sechs
kanonischen Links führen zu Überschriften, unter denen die jeweilige Kennung definiert ist. In Anm. 12
gelten die eingerückten Tabellen aus Slice 442 und die Tag-Stellenprüfung aus Slice 443 weiter. Frage 7 A
belässt das Diagnosewerkzeug außerhalb der Gates und dessen Selbsttest im Gate.

**Lerneintrag:** Eine Vertragskennung braucht eine Definition als Katalogzeile, als Mitglied eines exakt
deklarierten Bereichs oder als zulässige Teilnummer am Elternszenario. Die Definition steht in
`SPEC-545` Anm. 12 Nr. 2 b). Der Vertragsbericht umfasst auch generierte Kennungen.

**Risiko-Ausgänge:** Die erstgenannte umfangreiche Einzelauflistung entfällt durch die exakten Bereiche
und Teilmengen. Der Bedeutungsabgleich bleibt im Review und der entsprechende Beobachtungseintrag
offen. Der Konflikt mit Slice 442 und 443 ist entfallen. Der Bestandsabgleich hat den Definitionsleser
mit eingerückten Tabellen aus Slice 442 verwendet, damit ist auch dieses Messrisiko für den Lauf
aufgelöst. Die Beobachtung zum Gate über rotem Bestand bleibt offen. Der akzeptierte Entwurf hält den
Selbsttest im Gate, und Slice 451 prüft den vollständigen Bericht am Bestand.

### Übergabe an Slice 451 nach Annahme

- Berichtsparser: Namen und Reihenfolge der bestehenden Testkit-Eingänge beibehalten, Berichtszeile und
  `portId` für das eindeutige Paar auswerten. `vertrag-kennung-nicht-definiert` und `vertrag-kennung-doppelt`
  führen zu Exit 1. Ein unlesbarer Eingang hat mit Exit 2 Vorrang.
- Ergebnis: Kennung, Port und Status in der Fallliste führen. Nur gültige `PASS`-Paare zählen in der
  Contract-Spalte. Im Selbsttest steht `K-CT-02` mit `FAIL` in der Fallliste und unter
  *Getaggt, nicht bestanden*. Seine Contract-Spalte ist `0`.
- Definitionsleser und Ausgabe: Kennung oder expliziten geschlossenen Bereich auflösen, Teilnummer an ihrer
  Szenariozeile prüfen und die definierende Überschrift verlinken. Ein reiner Unit-Tag auf eine tabellarisch
  definierte `SPEC`-Kennung und eine `SPEC`-Kennung unter *Ohne Nachweis* erhalten je einen Link auf ihre
  jeweilige Überschrift. Ein weiterer Soll-Fall belegt die bestehende Tag-Stellenprüfung nach
  [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md).
- Gestellte Zielprobe: `ISO-01` steht unter `SPEC-304` und `SPEC-458`. Die kanonische Zuordnung zu
  `SPEC-304` ergibt den Link auf diese Überschrift und Exit 0. Für eine fehlende oder doppelte Zuordnung,
  einen nicht vorhandenen Anker und eine vorhandene dritte Überschrift ohne Definition verlangt der Selbsttest
  je `matrix-linkziel-ungueltig` mit Spec-Pfad, Zeile, Kennung, etwaigem Ziel und beiden zulässigen Überschriften.
  Diese Fälle ergeben Exit 1. Mit einer vorhandenen Matrix verlangt der Test bytegleichen Inhalt, auf einem
  gestellten Baum ohne Matrix das Fehlen der Ausgabedatei.
- Weitere Soll-Fälle: gültige Grenze, unmittelbar folgende ungültige Nummer, falsches Padding, Teilnummer
  außerhalb der Menge, eine Kennung an zwei Ports und ein doppeltes Paar.
- Regeneration am Bestand und `make docs-check-host` prüfen die Verweise. Die Umsetzung liegt in
  [Slice 451](../in-progress/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).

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
Spezifikation und eine mögliche ADR dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — eine Kennung im Code ist dieselbe Behauptung wie ein Tag; dieser Slice
legt die Existenz der Zeile fest, nicht die Bedeutung, und lässt die Beobachtung offen;
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — die Frage 7 entscheidet, ob die Prüfung in `make gates` läuft;
bei rotem Bestand (137 Kennungen ohne Zeile) gilt die Beobachtung, der Architect nennt den Ausgang.

Alle berührten Sub-Areas GF.
