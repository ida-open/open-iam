# ADR-0033: Zeilenlänge der Spec-, ADR- und Betriebsdokumente als Gate und Gleichlauf seines Bild-Pins

**Status:** Proposed

**Datum:** 2026-11-23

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
Link-Referenzdefinitionen, Zeilen mit genau einem Code-Span, Link oder einer URL). Prüfregel und Ausnahmen stehen in
[`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), Exit-Codes, Grenzen des Skripts und
Selbstprobe in [`harness/sensors/line-length-check.md`](../../../harness/sensors/line-length-check.md).

Das Bild ist `curlimages/curl` mit dem Digest, den das Repo für den Transport des Trägers bereits pinnt (Alpine mit
BusyBox-sh und -awk). Das Bild von d-check trägt keine Shell und scheidet aus; ein weiteres Basis-Image wäre ein
zusätzlicher Pin ohne zusätzlichen Nutzen. Die Ausnahmen sind Regeln des Skripts, kein Marker im Text: Ein Marker wäre
ein Ausweg, den jeder Lauf setzen kann, und hebt die Grenze für beliebige Prosa auf. Das Skript liest einige Randformen
anders als CommonMark (eingerückter Code-Block, Tabulator nach einem Zitat- oder Listenmarker); diese Grenzen nennt
[`harness/sensors/line-length-check.md`](../../../harness/sensors/line-length-check.md), und ausgebaut wird es nicht,
solange es eine Überbrückung bis zu einer Prüfung der Zeilenlänge durch d-check ist.

**Gleichlauf der Pins (Teilentscheidung 2).** Damit Gate-Bild und Transport-Bild denselben Digest tragen, prüft das
Gate `make pin-sync-check` in `make gates` mit dem Modul `pinsync` von d-check den Pin des Gate-Bilds
(`tools/mk/line-length.mk`) gegen den des Transport-Bilds (`tools/harness/traeger-fetch.sh`); Quellen und Befunde
stehen in [`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), Exit-Codes und
Eingabefehler in [`harness/sensors/pin-sync-check.md`](../../../harness/sensors/pin-sync-check.md). Ein neuer Digest
desselben Bildes `curlimages/curl`, den ein Lauf des Bootstraps in das Transport-Bild schreibt, ist kein Wechsel des
Bildes im Sinn der Folgepflicht unten: Der Pin des Gates zieht in derselben Änderung nach, ohne Folge-ADR, wenn die
Selbstprobe mit dem neuen Digest besteht. Ein anderes Bild oder eine andere Schwelle bleibt eine Folge-ADR.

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

Teilentscheidung 2: Wie bleibt der Pin des Gate-Bilds gleich dem des Transport-Bilds?

| Option | Pro | Contra |
|---|---|---|
| **A — Prüfung mit d-check `pinsync` als eigenes Gate in `make gates` (gewählt)** | Beide Quellen bleiben, wie ihre Eigentümer sie schreiben; ein abweichender Digest ist vor dem Handoff rot, mit beiden Fundstellen; netzlos im bereits gepinnten Bild von d-check; ein Muster, das nicht genau eine Zeile trifft, besteht nie still | Ein weiteres Gate und ein Block in `.d-check.yml`; das Gate meldet nur, der Pin des Gates wird von Hand nachgezogen |
| B — Eine Stelle: `tools/mk/line-length.mk` liest den Digest aus `tools/harness/traeger-fetch.sh` | Kein zweiter Wert, kein Abgleich | Das Makefile hinge am Text eines Skripts, das der Bootstrap neu schreibt; ändert sich dessen Form, fällt der Wert still leer oder falsch aus; die umgekehrte Richtung scheidet aus, weil das Repo das Skript des Bootstraps nicht ändert |
| C — Abgleich nur im Review | Kein Werkzeug | Halb durchgesetzt: ein Lauf des Bootstraps hebt den Digest ohne Diff im Prüfbereich des Reviewers, und die beiden Pins laufen still auseinander |
| D — Eigenes Bild mit eigenem Pin für das Gate, ohne Kopplung | Keine Kopplung an den Bootstrap | Ein zusätzlicher Pin ohne zusätzlichen Nutzen, mit eigener Pflege und eigener Prüfung im Lizenz- und Advisory-Gate |

## Konsequenzen

- Positiv: Diffs der Spec-Straten, ADRs und Betriebsdoku bleiben zeilengenau; ein Lauf, der einen Absatz in eine Zeile
  schreibt, ist vor dem Handoff rot.
- Positiv: Die Ausnahmen stehen an einer Stelle (Skript und
  [`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) statt als Marker verstreut.
- Negativ: Eine neue Form, die sich nicht teilen lässt (etwa ein Code-Span mit Text danach), ist rot, bis die Zeile
  anders gesetzt oder die Ausnahme per Folge-ADR erweitert ist.
- Negativ: Das Gate misst die Länge, nicht die Gliederung; ob ein Absatz sinnvoll umbrochen ist, prüft der Reviewer.
- Negativ: In den Randformen, die das Skript anders liest als CommonMark, kann eine lange Zeile ungemeldet bleiben
  oder eine Zeile eines Zauns gemeldet werden; die Selbstprobe belegt nicht jede Form, die das Skript liest
  ([`SPEC-286`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)).
- Negativ: Hebt ein Lauf des Bootstraps den Digest des Transport-Bilds, ist `make pin-sync-check` rot, bis der Pin des
  Gates nachgezogen ist.
- Folgepflicht: Zeile in `harness/README.md` §Sensors; ein Wechsel des Bildes oder der Schwelle ist eine Folge-ADR
  (`AGENTS.md` §3.6), ein neuer Digest desselben Bildes nach Teilentscheidung 2 nicht. Eine eigene Hard Rule in
  `AGENTS.md` bekommt die Regel nicht: Das Gate setzt sie durch, und die Festlegung steht in `SPEC-286`.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| `tools/harness/line-length-check.sh` mit BusyBox-awk | Keine Zeile über 120 Zeichen außerhalb der fünf Ausnahmen; Exit 1 mit `datei:zeile: länge` je Befund | `make line-length-check` |
| d-check, Modul `pinsync` | Das Bild des Gates und das Transport-Bild tragen denselben Digest; ein abweichender Wert ist `pinsync-mismatch`, eine Quelle ohne Treffer des Musters `pinsync-no-match`, eine mit mehr als einer treffenden Zeile `pinsync-ambiguous`, jeweils Exit 1; ein Eingabefehler (Pin mit weniger als zwei Quellen, Muster ohne genau eine Fanggruppe, fehlende, nicht lesbare Quelle, Verzeichnis oder Symlink) endet mit Exit 2 ohne Befund ([`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`harness/sensors/pin-sync-check.md`](../../../harness/sensors/pin-sync-check.md)) | `make pin-sync-check` |

Gegenprobe in beiden Richtungen (Baseline-Regelwerk `modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz):

- Bei jedem Lauf prüft eine Selbstprobe feste Beispielzeilen, darunter eine zu lange Prosazeile (Befund erwartet),
  eine Zeile aus 120 Umlauten (Zählung in Zeichen, kein Befund) und je Ausnahme eine freie und eine gemeldete Zeile;
  weicht das Ergebnis ab, endet der Lauf mit Exit 2. Sie belegt die Formen ihrer Liste, nicht jede Form, die das
  Skript liest.
- Eine Testdatei mit einer absichtlich zu langen Prosazeile, als Parameter übergeben, ergibt Exit 1 mit genau dieser
  Zeile; Tabellenzeile, Mermaid-Block und Link-Zeile derselben Datei bleiben still. Der unveränderte Bestand ergibt
  Exit 0.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Zeile des Prüfbereichs sich weder teilen noch einer der fünf Ausnahmen zuordnen lässt;
- der Prüfbereich wächst, etwa um Slice-Pläne unter `docs/plan/planning/` oder um Review-Reports;
- das Bild `curlimages/curl` mit dem gepinnten Digest nicht mehr bezogen werden kann oder ohne BusyBox-awk erscheint;
- ein Lauf des Bootstraps ein anderes Bild als `curlimages/curl` in `tools/harness/traeger-fetch.sh` schreibt oder
  die Selbstprobe mit einem neuen Digest desselben Bildes scheitert: dann die Kopplung lösen (Option D der zweiten
  Teilentscheidung) oder ein anderes Bild wählen;
- eine Version von d-check die Zeilenlänge selbst prüft: dann das Gate auf d-check umstellen und das Skript entfernen;
- das Repo einen Markdown-Formatierer als Gate oder Werkzeug aufnimmt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
