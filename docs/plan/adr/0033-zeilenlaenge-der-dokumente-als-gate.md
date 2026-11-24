# ADR-0033: Zeilenlänge der Markdown-Dokumente als Gate mit dem Modul `linelength` von d-check

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** keine Anforderung des Lastenhefts; die Entscheidung betrifft die Form der Dokumente, nicht das Produkt.
Gate-Zuordnung: [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates) und die Festlegungen der
Harness-Werkzeuge ([`SPEC-023`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), das Doku-Gate)

**Schärft:** [`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Spezifikation, Lastenheft, Sicht, ADRs und Betriebsdoku sind auf höchstens 120 Zeichen je Zeile umbrochen und
inhaltlich gegliedert. Über 120 Zeichen liegen nur noch Zeilen, die sich nicht sinnvoll teilen lassen: Tabellenzeilen,
Code- und Mermaid-Blöcke und Zeilen mit einem Wort über der Grenze, etwa einer langen URL.

Kurze Zeilen machen einen Diff zeilengenau: Eine geänderte Aussage färbt eine Zeile, nicht einen Absatz von mehreren
tausend Zeichen. Review und Verifikation lesen die Spec-Straten und ADRs über Diffs; ein Absatz in einer einzigen Zeile
verbirgt die geänderte Stelle. Ohne Prüfung wächst die Länge mit jedem Lauf zurück, der Prosa ohne Umbruch schreibt.

Annahme: Die Dokumente sind UTF-8 und GitHub-flavored Markdown. Ein weicher Zeilenumbruch innerhalb eines Absatzes
ändert die Darstellung nicht.

Das Repo hatte die Prüfung zunächst als eigenes Skript in einem Alpine-Bild (BusyBox-sh und -awk) geführt, weil das
Bild von d-check keine Shell trägt und d-check die Zeilenlänge nicht prüfte. Das war als Überbrückung gedacht. d-check
0.92.0 bringt das Modul `linelength` mit; d-check 0.93.0 nimmt auf Anfrage dieses Repos (d-check#20) auch eine
eingerückte Tabellenzeile aus, wie sie eine Tabelle in einem Listenpunkt trägt.

## Entscheidung

Wir wählen **das Modul `linelength` von d-check als Teil des Doku-Gates `make docs-check`**: ein Eintrag `linelength`
in `modules:` von `.d-check.yml`, kein eigenes Target. Das Gate läuft damit in `make gates`, im Bild von d-check, das
`d-check.mk` per Digest festlegt, ohne Netz und mit dem Repo nur lesend eingehängt. Die Schwelle
(`linelength.max-chars`, 120) steht in `.d-check.yml`. Prüfbereich, Zählweise und die drei Ausnahmen des Moduls
(Code-Blöcke, Tabellenzeilen mit bis zu drei Leerzeichen vor dem `|`, ein Wort über der Grenze) legt
[`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge) fest, Grenzen und Ausgänge
[`harness/sensors/docs-check.md`](../../../harness/sensors/docs-check.md).

Geprüft wird die ganze Scan-Menge von d-check, nicht mehr nur `spec/`, `docs/plan/adr/` und `docs/user/`. Zwei
Dateigruppen stehen in `exempt-paths`, weil niemand sie von Hand umbricht: `harness/mk/ai-harness-init.md` (das
Werkzeug `ai-harness-init` schreibt sie bei jedem Lauf neu) und `.claude/**` (Rollen-Typen und Workflow-Commands, die
der Bootstrap aus Vorlagen ablegt; ihre `description` steht im Frontmatter in einer Zeile). Für Dateien, die das Repo
selbst schreibt, gibt es keine Ausnahme.

Damit entfallen das Skript, das eigene Bild, ein eigenes Target und die Kopplung des Bildes an das Transport-Bild des
Bootstraps. Der Abgleich dieses Pins entfällt mit ihnen, und mit ihm das Gate `make pin-sync-check`: Das Gate trägt
keinen eigenen Pin mehr. Das Modul `pinsync` bleibt für andere Pins als Teil von `make docs-check`; welche, regelt
[ADR-0025](0025-testinstanz-der-scim-integrations-e2e.md).

## Verglichene Alternativen

Regeln dieser Sektion: mindestens drei Optionen mit Pro/Contra — „nichts tun" ist eine davon (Baseline-Regelwerk
`modul-04-adrs.md` §Ziel-Form: ADR (MADR)).

| Option | Pro | Contra |
|---|---|---|
| **A — Modul `linelength` von d-check in `modules:`, Teil von `make docs-check` (gewählt)** | Kein eigenes Skript, kein zweites Bild, kein eigenes Target, kein Pin-Abgleich; dasselbe Werkzeug und dasselbe Bild wie das Doku-Gate; eine Antwort auf die Frage, was Code-Block und Tabellenzeile ist; Rückfall wird vor dem Handoff rot, mit Datei, Zeile und Länge; netzlos | Kein Marker im Text; strenger als das frühere Skript: Überschriften, Link-Referenzdefinitionen und eine Zeile mit einem einzelnen Link oder Code-Span sind nicht ausgenommen; eine Tabelle ab vier Leerzeichen Einrückung (verschachtelte Liste) wird gemessen; die Ausnahmen sind die des Moduls und ändern sich mit seinen Releases |
| B — eigenes Skript im Alpine-Bild (der frühere Stand) | Die fünf Ausnahmen genau so, wie das Repo sie wollte; keine Abhängigkeit von Release-Notes eines Werkzeugs | Eine eigene Grammatik neben Markdown, die an Randformen anders liest als CommonMark; ein Skript, ein Bild und ein Pin-Abgleich mehr; die Selbstprobe belegt nicht jede Form |
| C — Formatierer oder Autowrap beim Commit | Kein Befund, die Länge wird hergestellt statt gemeldet | Schreibt Text ohne Review um; ein Markdown-Formatierer bräuchte ein weiteres Bild und ändert auch Listen, Tabellen und Hervorhebungen; ein Hook greift erst nach `make hooks-install` und ist mit `--no-verify` umgehbar |
| D — Zeilenlänge im Lastenheft verlangen | Abnahmebindend | Die Zeilenlänge ist keine Zusage an den Auftraggeber, sondern eine Form des Repos; ändern ließe sie sich nur per Change Request |
| E — nichts tun | Kein Aufwand | Die Länge wächst mit jedem Lauf zurück; der Umbruch und die Gliederung wären einmalige Arbeit ohne Bestand |

## Konsequenzen

- Positiv: Diffs der Spec-Straten, ADRs und Betriebsdoku bleiben zeilengenau; ein Lauf, der einen Absatz in eine Zeile
  schreibt, ist vor dem Handoff rot.
- Positiv: Das Gate hat keinen eigenen Pin und keine eigene Grammatik; ein Hub des Pins von d-check ändert es mit dem
  Doku-Gate in einem Schritt.
- Negativ: Eine neue Form, die sich nicht teilen lässt (eine Überschrift, eine Link-Referenzdefinition oder ein langer
  Code-Span mit Text davor), ist rot, bis die Zeile anders gesetzt ist; ein Marker im Text nimmt sie nicht aus.
- Negativ: Die Ausnahmen sind die des Moduls. Eine Änderung der Ausnahmen in einem Release von d-check ändert das Gate;
  [`harness/sensors/docs-check.md`](../../../harness/sensors/docs-check.md) nennt die Grenzen, und ein Wechsel des Pins
  prüft `make docs-check` vor und nach dem Wechsel.
- Negativ: Das Gate misst die Länge, nicht die Gliederung; ob ein Absatz sinnvoll umbrochen ist, prüft der Reviewer.
- Folgepflicht: Die Zeile von `make docs-check` in `harness/README.md` §Sensors nennt die Zeilenlänge; eine Senkung der
  Schwelle oder ein Eintrag für eigene Dateien in `exempt-paths` ist eine Folge-ADR (`AGENTS.md` §3.6). Eine eigene Hard
  Rule in `AGENTS.md` bekommt die Regel nicht: Das Gate setzt sie durch, und die Festlegung steht in `SPEC-286`.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| d-check, Modul `linelength` | Keine Zeile über 120 Zeichen in den Markdown-Dateien der Scan-Menge außerhalb der drei Ausnahmen und der Dateien in `exempt-paths`; Exit 1 mit `datei:zeile` und Länge je Befund; ein Eingabefehler der Konfiguration endet mit Exit 2 ([`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`harness/sensors/docs-check.md`](../../../harness/sensors/docs-check.md)) | `make docs-check` |

Gegenprobe in beiden Richtungen (Baseline-Regelwerk `modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz):

- Eine Datei mit einer absichtlich zu langen Prosazeile ergibt Exit 1 mit genau dieser Zeile; eine Tabellenzeile in
  einem Listenpunkt mit drei Leerzeichen, ein Zaun-Block und eine Zeile mit einer langen URL derselben Datei bleiben
  still. Der unveränderte Bestand ergibt Exit 0.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Zeile des Prüfbereichs sich weder teilen noch einer der drei Ausnahmen zuordnen lässt, etwa eine Tabelle in einer
  verschachtelten Liste;
- ein Release von d-check die Ausnahmen oder die Zählweise des Moduls ändert;
- die Scan-Menge von d-check wächst, etwa um Slice-Pläne unter `docs/plan/planning/` oder um Review-Reports;
- das Repo einen Markdown-Formatierer als Gate oder Werkzeug aufnimmt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
