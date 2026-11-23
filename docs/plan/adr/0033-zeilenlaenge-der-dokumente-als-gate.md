# ADR-0033: Zeilenlänge der Spec-, ADR- und Betriebsdokumente als Gate

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** keine Anforderung des Lastenhefts; die Entscheidung betrifft die Form der Dokumente, nicht das Produkt.
Gate-Zuordnung: [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates) und die Festlegungen der
Harness-Werkzeuge ([`SPEC-023`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), das Doku-Gate)

**Schärft:** [`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Spezifikation, Lastenheft, Sicht, ADRs und Betriebsdoku sind auf höchstens 120 Zeichen je Zeile umbrochen und
inhaltlich gegliedert. Über 120 Zeichen liegen nur noch Zeilen, die sich nicht sinnvoll teilen lassen: ein einzelner
Inline-Code-Span (etwa eine Datenstruktur-Signatur) oder ein einzelner Link mit langem Anker, dazu Überschriften,
Tabellenzeilen sowie Code- und Mermaid-Blöcke.

Kurze Zeilen machen einen Diff zeilengenau: Eine geänderte Aussage färbt eine Zeile, nicht einen Absatz von mehreren
tausend Zeichen. Review und Verifikation lesen die Spec-Straten und ADRs über Diffs; ein Absatz in einer einzigen Zeile
verbirgt die geänderte Stelle. Ohne Prüfung wächst die Länge mit jedem Lauf zurück, der Prosa ohne Umbruch schreibt.

Annahme: Die Dokumente sind UTF-8 und GitHub-flavored Markdown. Ein weicher Zeilenumbruch innerhalb eines Absatzes
ändert die Darstellung nicht. Ein Code-Span ließe sich technisch ebenfalls umbrechen (der Umbruch wird zum
Leerzeichen), aber die Suche nach einer Signatur oder einem Anker fände ihn dann nicht mehr in einer Zeile; darum gilt
er als unteilbar.

## Entscheidung

Wir wählen **ein eigenes Gate `make line-length-check` in `make gates`**: ein Prüfskript unter `tools/harness/`
(POSIX-sh und awk), das im Container ohne Netz jede Zeile über 120 Zeichen in `spec/*.md`, `docs/plan/adr/*.md` und
`docs/user/*.md` meldet, mit fünf festen Ausnahmen (Code-Blöcke, Überschriften, Tabellenzeilen,
Link-Referenzdefinitionen, Zeilen mit genau einem Code-Span, Link oder einer URL). Prüfregel, Ausnahmen und Exit-Codes
stehen in [`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge).

Das Bild ist `curlimages/curl` mit dem Digest, den das Repo für den Transport des Trägers bereits pinnt (Alpine mit
BusyBox-sh und -awk). Das Bild von d-check trägt keine Shell und scheidet aus; ein weiteres Basis-Image wäre ein
zusätzlicher Pin ohne zusätzlichen Nutzen. Damit beide Stellen denselben Digest tragen, prüft das Gate
`make pin-sync-check` in `make gates` den Pin des Gate-Bilds gegen den des Transport-Bilds
(`tools/harness/traeger-fetch.sh`); Quellen, Befunde und Exit-Codes stehen in
[`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge). Die Ausnahmen sind Regeln des
Skripts, kein Marker im Text: Ein Marker wäre ein Ausweg, den jeder Lauf setzen kann, und hebt die Grenze für beliebige
Prosa auf.

## Verglichene Alternativen

Regeln dieser Sektion: mindestens drei Optionen mit Pro/Contra — „nichts tun" ist eine davon (Baseline-Regelwerk
`modul-04-adrs.md` §Ziel-Form: ADR (MADR)).

| Option | Pro | Contra |
|---|---|---|
| **A — Gate in `make gates` (gewählt)** | Rückfall wird vor dem Handoff rot, mit Datei, Zeile und Länge; netzlos, im gepinnten Bild; die Ausnahmen sind prüfbar festgelegt | Ein Skript mehr in `tools/harness/`; die Ausnahmen sind eine eigene Grammatik neben Markdown und müssen bei neuen Formen nachgezogen werden |
| B — nur Konvention in `AGENTS.md` | Kein Werkzeug, keine Wartung | Halb durchgesetzt (Baseline-Regelwerk `modul-09-implementierung.md` §Hard Rules): ein Lauf unter Druck vergisst sie, und der Rückfall fällt erst im Review auf |
| C — Formatierer oder Autowrap beim Commit | Kein Befund, die Länge wird hergestellt statt gemeldet | Schreibt Text ohne Review um; ein Markdown-Formatierer bräuchte ein weiteres Bild und ändert auch Listen, Tabellen und Hervorhebungen; ein Hook greift erst nach `make hooks-install` und ist mit `--no-verify` umgehbar |
| D — Zeilenlänge im Lastenheft verlangen | Abnahmebindend | Die Zeilenlänge ist keine Zusage an den Auftraggeber, sondern eine Form des Repos; ändern ließe sie sich nur per Change Request |
| E — nichts tun | Kein Aufwand | Die Länge wächst mit jedem Lauf zurück; der Umbruch und die Gliederung wären einmalige Arbeit ohne Bestand |

## Konsequenzen

- Positiv: Diffs der Spec-Straten, ADRs und Betriebsdoku bleiben zeilengenau; ein Lauf, der einen Absatz in eine Zeile
  schreibt, ist vor dem Handoff rot.
- Positiv: Die Ausnahmen stehen an einer Stelle (Skript und
  [`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) statt als Marker verstreut.
- Negativ: Eine neue Form, die sich nicht teilen lässt (etwa ein Code-Span mit Text danach), ist rot, bis die Zeile
  anders gesetzt oder die Ausnahme per Folge-ADR erweitert ist.
- Negativ: Das Gate misst die Länge, nicht die Gliederung; ob ein Absatz sinnvoll umbrochen ist, prüft der Reviewer.
- Folgepflicht: Zeile in `harness/README.md` §Sensors; ein Wechsel des Bildes oder der Schwelle ist eine Folge-ADR
  (`AGENTS.md` §3.6). Eine eigene Hard Rule in `AGENTS.md` bekommt die Regel nicht: Das Gate setzt sie durch, und die
  Festlegung steht in `SPEC-286`.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| `tools/harness/line-length-check.sh` mit BusyBox-awk | Keine Zeile über 120 Zeichen außerhalb der fünf Ausnahmen; Exit 1 mit `datei:zeile: länge` je Befund | `make line-length-check` |
| d-check, Modul `pinsync` | Das Bild des Gates und das Transport-Bild tragen denselben Digest; ein abweichender Wert ist `pinsync-mismatch`, eine Quelle ohne Treffer des Musters `pinsync-no-match`, Exit 1 ([`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make pin-sync-check` |

Gegenprobe in beiden Richtungen (Baseline-Regelwerk `modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz):

- Bei jedem Lauf prüft eine Selbstprobe feste Beispielzeilen, darunter eine zu lange Prosazeile (Befund erwartet),
  eine Zeile aus 120 Umlauten (Zählung in Zeichen, kein Befund) und je eine Zeile jeder Ausnahme; weicht das Ergebnis
  ab, endet der Lauf mit Exit 2.
- Eine Testdatei mit einer absichtlich zu langen Prosazeile, als Parameter übergeben, ergibt Exit 1 mit genau dieser
  Zeile; Tabellenzeile, Mermaid-Block und Link-Zeile derselben Datei bleiben still. Der unveränderte Bestand ergibt
  Exit 0.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Zeile des Prüfbereichs sich weder teilen noch einer der fünf Ausnahmen zuordnen lässt;
- der Prüfbereich wächst, etwa um Slice-Pläne unter `docs/plan/planning/` oder um Review-Reports;
- das Bild `curlimages/curl` mit dem gepinnten Digest nicht mehr bezogen werden kann oder ohne BusyBox-awk erscheint;
- ein Lauf des Bootstraps den Digest des Transport-Bilds in `tools/harness/traeger-fetch.sh` ändert (Befund
  `pinsync-mismatch` in `make pin-sync-check`): dann das Bild des Gates nachziehen oder die Kopplung lösen;
- das Repo einen Markdown-Formatierer als Gate oder Werkzeug aufnimmt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
