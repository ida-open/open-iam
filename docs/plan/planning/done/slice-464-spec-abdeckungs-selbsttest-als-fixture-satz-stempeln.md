# Slice slice-464: Spec-Abdeckungs-Selbsttest als Fixture-Satz stempeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) §Re-Evaluierungs-Trigger,
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c), 4 b), 7 und 8,
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 bis 3,
[ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4.

**Berührte Spec-Stellen:** [`SPEC-513`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 6 Nr. 1 und 3, [`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 12 Nr. 5, [`SPEC-542`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 10 Nr. 6 a) und b), Nr. 7.

**Verantwortlich:** Codex (Implementer, Zweig `slice-464`)

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make spec-abdeckung-selbsttest` übernimmt einen beobachteten grünen Lauf desselben Fixture-Eingangs und nimmt
an der rotierenden Stichprobe von `make gates` teil.

Am 2026-12-14 dauerte der Selbsttest auf `main`-Commit `565b9e0c4` 59,111 s (Exit 0, 28 Beispiele, 58 Mutationen).
Die Vergleichsläufe von `make gates` mit gültigen Stempeln dauerten 405 s auf `e669bfefb` und 438 s auf
`f0b9bdb7b`. Damit beansprucht der Selbsttest knapp eine Minute gegenüber rund sieben Minuten Vollgate im Vergleich.
Das sind Einzelmessungen auf drei Ständen. Die Rohwerte stehen in `selbsttests.tsv`, `spec-abdeckung-selbsttest.log`
und `gate-stichprobe.tsv` im lokalen Messarchiv unter
`.harness/state/runs/wave-011/worktree-archiv/open-iam-wave-011-trigger/runs/wave-011-trigger/`.

[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) §Re-Evaluierungs-Trigger verlangt
bei einem spürbaren Beitrag des Selbsttests zum Vollgate einen Fixture-Satz nach
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c). Die bestehende Entscheidung deckt
die Bindung, wenn der Satz allein Prüfer und Fixtures liest. Vor der ersten Übernahme erhält der Satz seinen
Eintrag in der Spezifikation. Anm. 12 Nr. 5 beschreibt bis dahin den stempelfreien Lauf.

**Abgrenzung**

- `make e2e-report-selbsttest` ist ein eigener Messwert. Das Target prüft die tatsächliche Target- und Taskliste.
  Ein Stempel dafür hat einen eigenen Entscheidungsgegenstand.
- Das Auswerten von Tags am Bestand, das Einlesen von Integrationsergebnissen sowie die Form und Verlinkung der
  Matrix gehören zu den Werkzeug-Slices in §4. Dieser Slice übernimmt ausschließlich den Lauf an gestellten Bäumen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Spezifikation nennt `fixtures-spec-abdeckung-selbsttest`, seinen vollständigen Eingang und seine Bindung.
      Für den ersten Stempel ist ein frischer `PASS` des Satzes beobachtet. `make stempel-check` prüft den erzeugten
      Stempel als Teil der vorhandenen Einheitenliste. Sensorzeile und Sensor-Beschreibung führen die Bindung im
      selben Commit.
- [x] Gegenproben an einem festen Stand zeigen je benannter Eingangsklasse einen anderen Hash und erneute Ausführung.
      Eine Änderung an einer unabhängigen Projektquelle lässt den Hash des Satzes gleich. Die Beispiel-Solls,
      Exit-Codes, byte-gleiche Matrix und Fallliste sowie rote Mutationsproben entsprechen weiter Anm. 12 Nr. 5.
- [x] Ein regulärer Lauf mit passendem Eingang belegt die Übernahme als `PASS` mit Kennung und Hash. Der Satz steht
      im regulären Auswahlplan der rotierenden Stichprobe. Eine gezielte Stichprobe belegt Ausführung trotz gültigen
      Stempels. Schlägt diese fehl, endet das Gate rot und der Lauf entwertet den Stempel. §7 verlinkt die Laufbelege.

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Belege stehen im jeweiligen
      `evidence/`-Verzeichnis. Die Zahl der Belege ergibt sich aus den Dateien. §7 nennt den Ausgang auch
      dann, wenn keine Beobachtung angefallen ist.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen. Die nächste Welle-Closure prüft sie
      auch für Slices ohne Wellen-Zugehörigkeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-513` Anm. 6 Nr. 1 und 3 führen Kennung und vollständige Eingänge, `SPEC-545` Anm. 12 Nr. 5 die Bindung und den Bezug auf den Satz. |
| `repo.mk` | update | Bestehendes Target über den Fixture-Mechanismus aufrufen. Enthält der Aufruf auch die Testplanung, folgt der Satz dem Plan; `make stempel-check` folgt dem Satz. |
| `tools/repo/stempel.sh` | update | Laufskript und Eingänge registrieren. Die Nacharbeit bindet den Git-Kontext und die Dateimenge an den Satz. |
| `tools/repo/stempel-probe.sh` | update | Die gestellten Regressionen halten eigenen Git-Kontext und begrenzte Dateimenge. |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update | Kopf und Bindung beschreiben. Die gestellte Wurzel samt deterministischen Fixture-Eingängen bleibt Grundlage des Laufs. |
| `harness/README.md` §Sensors, `harness/sensors/spec-abdeckung.md` | update | Übernahme, Stichprobe, echte Ausführung und Grenze am bestehenden Target erklären. |
| `stempel/fixtures-spec-abdeckung-selbsttest` und betroffene Beleggruppen unter `stempel/` | vom Lauf erzeugt | Die Läufe der jeweiligen Einheiten erzeugen den ersten bzw. den erneuerten Beleg nach `PASS`. |

**Eingang am Stand `9ebad8b07`.**

- `tools/repo/spec-abdeckung-selbsttest.sh` führt Mutationen, Erzeugung der Baumgrundlage und Sollvergleiche.
  `tools/repo/spec-abdeckung/beispiele.sh` liefert die Beispiele und ihre Erwartungen. `basis` und `pruefe`
  erzeugen Lastenheft, Spezifikation, Quelltext, Herkunft und Vertragsbericht im Wegwerfbaum. `git init --template=`
  erzeugt sein eigenes Repository. Die isolierte Git-Konfiguration gilt auch bei geerbten Aufrufvariablen
  wie `GIT_CONFIG_COUNT`, `GIT_CONFIG_PARAMETERS` und `GIT_COMMON_DIR`.
- `tools/repo/spec-abdeckung.sh` liest mit `--wurzel .` den jeweiligen Baum. Sein AWK-Erkennungsblock stammt aus
  `tools/repo/umzugsbilanz.sh`, das der Aufruf über `SPEC_ABDECKUNG_UMZUGSBILANZ` auch für mutierte Kopien festlegt.
- `Makefile` bindet `repo.mk` und die Gate-Kette. `repo.mk` trägt die Rezept- und Ordnungskanten.
  `tools/repo/stempel.sh` trägt Hash-Funktion, Registrierung, Übernahme und Entwertung. Diese drei Pfade und die
  vier Pfade des Laufs bilden den Hash-Eingang. Die Stempelhülle nutzt Git-Metadaten zur Pfadauswahl und den Eintrag
  des Satzes im Plan aus `make test` zur Ausführung. Die Rotation hat einen eigenen Arbeitsbaum-Hash
  nach `SPEC-513` Anm. 6 Nr. 6. Projektquellbytes beeinflussen die Rotation, der Hash des Satzes bleibt gleich.
- Die Umgebungsinventare prüfen die verwendeten Programme, darunter Bash, Git, AWK, Sed, die Dateibefehle und
  die Prüfsummenwerkzeuge des Rahmens. Der Satz wertet keinen aufgelösten Werkzeug-Pin aus. Die Shell-Skripte setzen
  `LC_ALL=C`, der Tag-Abgleich setzt `LC_ALL=C.UTF-8`. `A_CHECK_REF` bindet den Architektur-Fixture-Satz.

**Bindung am öffentlichen Target.** Die bestehende Funktion `satz` nutzt `SATZ_LAUF`, `SATZ_EINGANG` und
`build/stempel/saetze`. `plan` in `tools/repo/stempel.sh` nimmt jede registrierte Kennung in die gemeinsame
Auswahl auf. `make test` übergibt die gezielte Auswahl aus `STICHPROBE` wie bei den übrigen Fixture-Sätzen.
`spec-abdeckung-selbsttest` bleibt in `GATE_CHECKS` und wird Ordnungsvorgänger von `stempel-check`. Es erhält die
Ordnungskante zu `test`, wenn `MAKECMDGOALS` den Plan über `gates`, `record-gates`, `stempel-check`, `test` oder
ein bestehendes Target mit Ordnungskante zu `test` anfordert. Die vorhandenen Kanten lassen sich dafür in einer
Liste in `repo.mk` gemeinsam binden und abfragen. `durchstich-abdeckung` behält seine Kante zu `contract-test`.
Ein Aufruf allein mit `spec-abdeckung-selbsttest` erreicht das Fixture-Rezept ohne Testplanung. Kanten und einmalige
Ausführung bei gemischten Zielen mit `make -j` anhand von Gates, Stempelprüfung und der Paarung mit `spec-abdeckung`
belegen.

**Abgleich vor der Umsetzung (`00cfe0c58`).** `TOOL_CHECKS` führt beim Einzelziel heute auch `build-tools-verify`
aus, dessen letzter Schritt `tools/repo/gradle.sh version` aufruft. Die Einzelbindung in `SPEC-545` Anm. 12 Nr. 5
präzisiert die Ausnahme zu Anm. 4. Die beiden Inventarprüfungen und `d-check-verify` laufen bei jeder Ausführung
des Satzes. Bei allen anderen Inhalts-Gates gelten deren bisherige vier Prüfungen.

| Aufruf oder Ziel neben dem Selbsttest | Kanten des Selbsttests | Nachweis |
|---|---|---|
| `make spec-abdeckung-selbsttest` | beide Inventarprüfungen, d-check, eigener Satz | Kein `test` oder `build-tools-verify` im Make-Graph und beim Frischlauf. |
| `make -j gates`, `make -j record-gates`, `make -j stempel-check` | alle vier Vorprüfungen, `test`, Satz | Satz vor `stempel-check`, dieses vor dem Gate-Nachweis. |
| `test`, `coverage-check`, `contract-test`, `spec-abdeckung`, `e2e-report`, `durchstich-abdeckung` oder vorhandenes gestempeltes Fixture-Target | alle vier Vorprüfungen, `test`, Satz | Je im gemischten Aufruf `make -j <Ziel> spec-abdeckung-selbsttest` oder umgekehrt. |
| `make -j spec-abdeckung-selbsttest docs-check-host` | alle vier Vorprüfungen für Satz und Doku-Check | Doku-Check erhält seine volle Werkzeugkette. Kein `test`. |
| `make` ohne Ziel | unverändertes Standardziel der Make-Datei | Der Graph zeigt dasselbe Standardziel wie die Basis. |

`git rev-parse --local-env-vars` listet die Einstellungen der aufrufenden Arbeitskopie. Der Lauf entfernt sie vor
`git init --template=`. Geerbte ungültige Werte von `GIT_CONFIG_COUNT` und `GIT_CONFIG_PARAMETERS` sowie ein fremder
`GIT_COMMON_DIR` bleiben ohne Einfluss auf den gestellten Baum. Die Prüfhülle für den Stempel bleibt am Repository.
Für die rote Stichprobe im isolierten Prüfbaum erhält allein das Fixture-Skript ein fehlendes
Temporärverzeichnis. Die reale Verzeichniserzeugung bricht ab. §7 belegt denselben Hash, das Stichprobenergebnis
und den entwerteten Stempel.

**Abnahme der äußeren Stempelhülle.** Die Isolation beginnt vor der Git-Selbstprobe des Satzaufrufs. Die Selbstprobe
führt ihre Git-Operationen in einem eigenen Repository mit eigener Umgebung aus. Die Pfadauswahl für den Satz bleibt
an den Worktree gebunden, in dem das Stempelskript liegt.

Die Dateitabelle des Satzaufrufs liest nur die sieben deklarierten Eingänge. Eine unlesbare Projektdatei außerhalb
dieser Eingänge lässt die Übernahme eines gültigen Stempels zu. Die Hash-Tabelle für die reguläre Rotation umfasst
weiterhin den Arbeitsbaum. `make stempel-probe` hält die Git-Isolation und die Eingangsgrenze an gestellten Bäumen fest.

**Laufbelege.** In einer Wegwerfkopie je einen der sieben Eingangspfade ändern und neuen Hash plus erneuten
Fixture-Lauf belegen. Bei einer unabhängigen Projektquelle dieselbe Einheit mit identischem Hash übernehmen.
Zum festen Stand einen frischen und einen übernommenen Lauf messen. Die normale Rotation am Plan und die
gezielte Auswahl mit `STICHPROBE=fixtures-spec-abdeckung-selbsttest make gates` an einem gültigen Stempel belegen.
Für die rote Stichprobe in der Wegwerfkopie denselben Hash und die gleiche Auswahl verwenden. Am Gate-Ausgang
den Fehler des Satzes, Exit 1 seines Rezepts und den entwerteten Stempel belegen.

**Gemeinsamer Rahmen.** `repo.mk` und `tools/repo/stempel.sh` sind Byte-Eingänge sämtlicher Unit-, Integrations-
und Generator-Einheiten. `stempel.sh` liegt auch in den Eingängen sämtlicher vorhandenen Fixture-Sätze.
Nach dem letzten Merge von `main` hängt die Erneuerung daher am vollständigen Gate-Lauf samt `make test` und
`make contract-test` und am realen Aggregat `make integration-test`. Vor dem Push `make stempel-check` samt
Hinweisen zu Integration und Generator lesen. Erneuerte Beleggruppen kommen aus den zuständigen Läufen.
Die Änderung am Rahmen löst nach `SPEC-542` Anm. 10 Nr. 7 die E2E-Pflicht aus. Die Planner-Closure fährt alle
E2E-Targets nacheinander nach dem letzten Merge von `main` und vor der Veröffentlichung des Lieferstands.
Sie hält je Target Exit 0 und Commit fest.
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) bindet beide an den Lieferstand.
Für die Verifikation gelten die Integrationsstempel nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).

### Nacharbeit zur isolierten Stempelhülle

Der unabhängige [Review](../../../reviews/2026-12-15-slice-464-review.md) auf `e9f0a88bb` hält zwei Befunde fest.
F-1 betrifft die Git-Umgebung vor dem Fixture-Einstieg. F-2 betrifft die Dateimenge vor der Hash-Berechnung.

| Aufrufe von `tabelle` | Git-Kontext und Dateimenge nach der Korrektur |
|---|---|
| `selbstprobe_in` für den festen Hash und seine Mutationen | Die Subshell entfernt die repo-lokalen Variablen aus `git rev-parse --local-env-vars` und Vorgaben für die Pathspec-Auswertung. `git init --template=` legt ein eigenes Repository ohne Vorlage an. Die Selbstprobe tabelliert ihren ganzen gestellten Baum. |
| `satz` vor `einheit_hash` | Die Git-Abfragen sind an den tatsächlichen Worktree gebunden. `tabelle` und `einheit_hash` erhalten dieselben `SATZ_EINGANG`-Pathspecs. Die bestehende Prüfsumme, Stempelentscheidung und Werte aus `SATZ_WERTE` führen weiter. |
| `plan` mit `arbeitsbaum_hash` sowie `integration`, `check` und `integration-hash` | Der Aufruf ohne Pathspecs tabelliert den ganzen Baum. Rotation, Hüllen und Integrationsprüfung lesen weiterhin die bisherige Dateimenge. `einheit_hash` grenzt für die jeweilige Einheit ein. |

Der Satz-Aufruf entfernt die repo-lokalen Git- und Pathspec-Vorgaben vor der lesenden Pfadauswahl. Der Worktree
ist für die Hash-Routinen explizit gesetzt und bleibt für den Aufruf des Fixture-Skripts dessen eigener Kontext.
Die gemeinsame Selbstprobe entfernt außerdem geerbte Standardformate für neue Repositories und verwendet ihre
eigene Konfiguration. Die anderen Einstiege behalten ihre Umgebung außerhalb der Selbstprobe.

Der Review belegt die beiden Befunde vor der Korrektur. `make stempel-probe` hält die Regressionen auf gestellten
Bäumen. Ein künstlicher Aufruferindex bleibt bytegleich, und die Satzprüfung behält den eigenen Worktree bei
fremden Git-Daten und Vorlagen. Eine unlesbare versionierte Datei außerhalb des Satz-Eingangs lässt die Übernahme
bei gleichem Hash zu. Ein Stellvertreter für `sha256sum` hält den Lesetest auch bei privilegierten Läufen.
Der geänderte gemeinsame Stempelrahmen erfordert den Frischlauf und neue Vollbelege. Der Stand in §7 trägt den
engen Lauf, das Vollgate und die Erneuerung der Integrations- und Generatorstempel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der gemessene Trigger steht in §1. Vor dem Anspruch mit
`git grep -l 'spec-abdeckung\|SPEC-545' -- docs/plan/planning/in-progress/` laufende Überschneidungen prüfen.
Gemeinsame Schreibstelle ist `SPEC-545` Anm. 12 mit
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md),
[slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md),
[slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
und [slice-451](../done/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).
Für
slice-443, slice-432 und slice-451 kommen je nach Plan Prüfer, Laufskript, Beispiele und Sensor-Dokumentation hinzu.
Alle Schreibarbeiten an der gemeinsamen Anmerkung laufen nacheinander. Der nächste Slice zieht den Plan
und den Satz-Eingang vor seinem Start auf den neuen Stand von `main`. Vor der Zusammenführung
den Pfadvergleich gegen `main` wiederholen. Bei einer Änderung an einem Satz-Eingang die Proben darauf erneuern.

**Rückführungen**

- `in-progress` → `next`, wenn der geprüfte Lauf einen Eingang vom echten Projektbestand braucht und sich der
  Fixture-Teil nur durch einen neuen Schnitt isolieren lässt. Beleg in §7 festhalten.
- `in-progress` → `open`, wenn ein neuer tatsächlich gelesener Eingang nach
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) nicht erfasst werden darf
  und eine Entscheidung über den Gate-Vertrag aussteht. Beleg in §7 festhalten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Satz ist auf dem geprüften Stand in `make gates` eingebunden und `make stempel-check` prüft seinen durch
den Lauf erzeugten Stempel. Die Laufbelege zeigen Ausführung, Übernahme und rotierende Stichprobe sowie die
rote Gegenprobe. Unabhängiges Review und Verifikation sind abgeschlossen. §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein indirekt gelesener Eingang kann einen passenden Hash trotz veränderter Prüfwirkung ergeben.
  **Ausgang entfallen.** Die Hash-Abfragen lesen dieselben sieben Pfade. Änderungen daran lösen den Satz aus,
  und eine Änderung an einer unabhängigen Projektquelle erhält die Übernahme. §7 belegt beide Fälle.
- Eine falsche Reihenfolge der Targets kann die Auswahl der Stichprobe oder die Stempelprüfung vom Satz trennen.
  **Ausgang entfallen.** Die Make-Graphen und das bestätigte Vollgate auf dem Lieferstand belegen die Reihenfolge.
- Beim Commit kann eine vom Lauf erzeugte Stempeldatei fehlen. **Ausgang entfallen.** Der Verifier hat die
  eingecheckten Dateien mit den Laufbelegen abgeglichen. Der Stempelcheck bestätigt auch alle fünf nativen Einheiten.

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

**Entscheidungsbezug (Codex, Architect, 2026-12-15).** Der Messbeleg in §1 erfüllt den Re-Evaluierungs-Trigger von
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Für den isolierten Satz
trägt [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c), 4, 7 und 8 die Übernahme,
den Stempelschreibpunkt und die Stichprobe. `SPEC-513` Anm. 6 Nr. 1 und 3 führen die Einheit und ihren Eingang,
und `SPEC-545` Anm. 12 Nr. 5 führt ihre Bindung. Der eigenständige Aufruf bleibt nach Nr. 4 von
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Gradle-frei. Die Beispiele der
Stellenprüfung halten weiter [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md).

**Erster Lauf.** Auf `daa8103e7` endete `make spec-abdeckung-selbsttest` mit Exit 0 nach 124 Sekunden. Alle 34
Beispiele bestanden und alle 83 Mutationen wurden erkannt. Der Lauf erzeugte in `f7f9f557f` den Stempel mit dem Hash
`e56e67c9e224f1bed817b79416da0e35d81867651a95ef28b78c34135e5ceae3`. Das einzige Make-Ziel führte die
Inventarprüfungen, die d-check-Prüfung und das Rezept des Satzes aus. Die Make-Graph-Proben belegen die Kanten aus
§3, auch bei beiden Reihenfolgen der Ziele. Der Einzelbeleg und die Graph-Proben liegen lokal unter
`.harness/state/runs/slice-464/`.

**Fixture-Eingang vor der Nacharbeit.** Die Beschreibung der Stichprobenbindung im Stempelrahmen gehört zum
Hash-Eingang.
Der Frischlauf auf `bfafe8fe5` endete nach 127 Sekunden mit Exit 0, 34 bestandenen Beispielen und 83 erkannten
Mutationen. Sein Hash ist `f27c8589e3f376ac5c8e93e9dc8dd5cc51980eb55bdb64f049c08fc21c24b26e`, der erzeugte Stempel
liegt in `e1afe5720`. Der erneute Aufruf übernahm ihn nach zwei Sekunden mit `PASS`. Zur gesonderten Bestandsmessung
in §1 gehören andere Werkzeugstände. Die beiden Laufzeiten hier beziehen sich auf den gleichen Eingangs-Hash.

**Einzelproben der Eingänge.** Im sauberen Gegenprobenbaum auf `e1afe5720` änderte ein Kommentar in jedem der sieben
Eingangspfade den Hash und führte zur erneuten Ausführung. In jedem Lauf meldete der `mktemp`-Stellvertreter den
erreichten Einstieg des Satzes. Dessen Abbruch war `gelaufen ERROR`, der jeweilige Make-Exit war 2. Die Änderung an
`IdentityArchiveStartup.kt` erhielt dagegen den Hash bytegleich und übernahm `PASS`. Für jeden Fall gingen Patch,
vollständiger Eingangs- und Probehash, Ausgang und geprüfter Rückbau in `hashpfade.tsv` und die zugehörigen Logs und
Patches unter `.harness/state/runs/slice-464/` ein. Der Gegenprobenbaum blieb auf seinem unmodifizierten Feststand.

**Reguläres Vollgate.** `make -j2 gates spec-abdeckung` endete auf `5ae7211a9` nach 544 Sekunden mit Exit 0.
Der Plan führte 44 JVM-Testeinheiten und fünf Fixture-Sätze. 44 JVM-Einheiten und vier Fixture-Sätze liefen frisch
und bestanden. Die gewöhnliche Rotation nach Arbeitsbaum-Hash wählte `fixtures-spec-abdeckung-selbsttest`. Die
Stichprobe führte den Satz mit dem Hash `f27c8589e3f376ac5c8e93e9dc8dd5cc51980eb55bdb64f049c08fc21c24b26e` aus
und meldete `PASS`. `make contract-test` führte 558 bestandene Fälle. Die Fallliste für 2094 Fälle und die Matrix
mit 511 Festlegungen ohne Nachweis waren im Bytevergleich mit den Ergebnissen des Verifiers von Slice 443 gleich.
Der Lauf nannte 0 Formbefunde. `e88977823` committet die 70 aus dem Gate erneuerten Belegdateien.

**Native Integrationen.** `make stempel-check` nannte trotz Gate-Exit 0 fünf ungültige Integrationseingänge.
`make integration-test` endete auf `e88977823` nach 224 Sekunden mit Exit 0. Die Generatoren für Archiv und
Persistenz sowie die Integrationen von Archiv, PostgreSQL-Persistenz und Keycloak liefen frisch und bestanden.
`4f9b8f223` committet genau deren fünf Stempel. Die Logs, `vollgate-saetze.tsv`, `vollgate-matrix.sha256` und
`integration-einheiten.tsv` liegen unter `.harness/state/runs/slice-464/`. Der abgebrochene erste Gate-Anlauf mit
zu langer Sensor-Vertragszelle und Gradle-Arbeitsverzeichnis im Worktree liegt getrennt unter
`erster-vollgate-anlauf/`. Der grüne Lauf verwendet eine kürzere Zelle und ein privates Laufverzeichnis
außerhalb des Worktrees.

**Feste Stichprobe.** Auf `d587cd190` endete `make -j2 gates spec-abdeckung` mit
`STICHPROBE=fixtures-spec-abdeckung-selbsttest` nach 328 Sekunden mit Exit 0. Der Gate-Inhaltshash lautet
`25c7e20823ce837922ba4bd316593db1bef79c7e3572b25ae63fbb8f00e5effb`. Der Satz lief bei unverändertem Hash trotz
passendem Stempel. Alle 34 Beispiele bestanden und alle 83 Mutationen wurden erkannt, auch mit den vor dem Start
des Fixture-Skripts eingesetzten ungültigen Git-Umgebungswerten. `make stempel-check` fand die fünf nativen und
Generator-Stempel gültig. Die 558 Vertragsfälle bestanden und beide Bytevergleiche zu Slice 443 endeten mit Exit 0.

**Rote Gegenprobe.** Auf demselben `d587cd190` und mit demselben Stempel meldete `make -j2 gates` im gesonderten
Gegenprobenbaum Exit 2 nach 400 Sekunden. Die gezielt gewählte Stichprobe erreichte den `mktemp`-Stellvertreter,
meldete `stichprobe ERROR` für den unveränderten Hash und entwertete den Stempel. Ihr Rezept endete mit Exit 1.
Der Gegenprobenbaum erhielt keinen Gate-Nachweis. Erst nach dieser Prüfung stellte `git restore` den Stempel aus
dem geprüften Commit wieder her. Beide Worktrees waren sauber. Die Ausgänge und der Rückbau sind in
`gezielt-gruen.log`, `gezielt-rot.log` und ihren Stand- und Ausgabedateien unter
`.harness/state/runs/slice-464/` belegt.

**E2E-Auslöser.** Die Änderung an `repo.mk` betrifft den gemeinsamen Rahmen nach `SPEC-513` Anm. 6 Satz 3.
Die E2E-Targets laufen nach `SPEC-542` Anm. 10 Nr. 7 und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) in der Planner-Closure.

**Nacharbeit.** Auf `417be4f76` endete `make -j2 stempel-probe spec-abdeckung-selbsttest` nach 131 Sekunden mit
Exit 0. Die Stempelprobe meldete 322 und die Integrationsprobe 245 Fälle, jeweils ohne Abweichung. Der
Spec-Abdeckungs-Selbsttest bestand alle 34 Beispiele und erkannte alle 83 Mutationen. Der Lauf erzeugte den
PASS-Stempel mit Hash `08d88e23c0308fc3411be0e391225ee22712df6db40e282c992611f2e601f53c`.
`bb1ea4eac` enthält diese einzige vom Lauf geänderte Datei. Die Rohbelege liegen in
`.harness/state/runs/slice-464/nacharbeit-eng.log` und den zugehörigen Stand- und Ausgabedateien.

**Vollgate nach der Nacharbeit.** `make -j2 gates spec-abdeckung` auf `4609c7116` endete nach 458 Sekunden mit
Exit 0. Die 558 Vertragsfälle bestanden. Matrix und Fallliste sind bytegleich mit den geprüften Ergebnissen von
Slice 443. Die reguläre Stichprobe traf den Selbsttest am bisherigen Eingangs-Hash und meldete `PASS`.
`fab75472d` verankert die 70 geänderten Belegdateien der 44 frisch gelaufenen JVM-Einheiten und vier weiteren
Fixture-Sätze. `stempel-check` nannte zwei geänderte Generator- und drei geänderte Integrationseingänge.

**Integration am zusammengeführten Stand.** `77d2c0a4` enthält den Hauptzweigstand `c59162ff5`. Der Abgleich der
geänderten Plan- und Werkzeugdiagnosepfade gegen die Fixture- und Integrationsdateien und ihre Hüllen ergab
gleiche Eingänge. `make integration-test` auf `77d2c0a4` endete nach 214 Sekunden mit Exit 0. Alle fünf Einheiten
liefen frisch und meldeten `PASS` mit den vom Vollgate genannten Eingangs-Hashes. `cc254b878` enthält genau diese
fünf Stempel. Die Rohbelege zu Vollgate, Basisabgleich und Integration liegen unter `.harness/state/runs/slice-464/`.

**Unabhängige Nachschau.** Der [Nachschau-Bericht](../../../reviews/2026-12-15-slice-464-review-nachschau.md) in
`d5caf9a00` schließt F-1 und F-2 am begutachteten Stand `fab75472d`.

**Erneuerte Eingangspfadproben.** Auf `522d50dd2` übernahm `make spec-abdeckung-selbsttest` den gültigen
Stempel mit `08d88e23c0308fc3411be0e391225ee22712df6db40e282c992611f2e601f53c` im unveränderten Prüfbaum.
Der Lauf nach einer Kommentaränderung in einer fachfremden Projektdatei übernahm denselben Hash. Ein Kommentar
in jeweils einem der sieben deklarierten Eingänge ergab sieben unterschiedliche neue Hashes. Make führte den Satz
auf jedem geänderten Eingang aus. Der gestellte Fehler beim Anlegen des Temporärverzeichnisses ergab jeweils
`gelaufen FAIL` und Make-Exit 2. Die Tabelle `lieferstand-fixture-pfade.tsv` erfasst Pfade, Hashes und Ergebnisse.

**Feste Stichprobe nach der Nacharbeit.** Auf demselben `522d50dd2` endete `make -j2 gates` mit
`STICHPROBE=fixtures-spec-abdeckung-selbsttest` nach 480 Sekunden mit Exit 0. Der fest gewählte Satz meldete
`stichprobe PASS` beim gültigen Fixture-Hash, prüfte 34 Beispiele und erkannte 83 Mutationen. Das Gate bestätigte
558 Vertragsfälle und gültige Stempel, einschließlich der fünf Integrations- und Generatorstempel.
Der Gate-Inhaltshash lautet `301caedfce4f3c6ab754502ed9132351ebd7f3f23258136e7916007d6d1258f1`.

Mit derselben festen Auswahl und demselben gültigen Fixture-Hash endete das Gate nach 91 Sekunden mit Exit 2.
`mktemp` scheiterte beim Aufbau der Wurzel im isolierten Fixture. Der Satz meldete `stichprobe FAIL`, löschte
seinen Stempel und beendete sein Rezept mit Exit 1. Der zuletzt grüne Gate-Nachweis behielt Inhalt und Dateizeit.
Nach `git restore` entsprach der Stempel wieder bytegleich dem geprüften Commit. Der Prüfbaum war sauber.
Die Laufbelege `lieferstand-fixture-pfade*` und `lieferstand-fixture-fest-*` liegen unter
`.harness/state/runs/slice-464/`.

**Lieferbasis und Vollgate.** `ab3baedd` integriert den veröffentlichten Hauptstand `7650287b`. Auf `8068b9f3a`
endete `make -j4 gates spec-abdeckung` nach 253 s mit Exit 0. Die 558 Vertragsfälle bestanden. Die feste Auswahl
fuhr den gültig gestempelten Satz `fixtures-spec-abdeckung-selbsttest` mit dem Hash
`1c70f419ee295b4e3368643f2d30e77a341c51f60fcc9f3a2ad82f57bdf8a020`. Alle 34 Beispiele bestanden,
83 Mutationen wurden erkannt und alle fünf nativen Integrations- und Generatorstempel waren gültig.
Die Rohbelege stehen im Lieferarchiv `lieferbasis-934081210`.

**Gegenbelege.** Auf `18e8beb86` erzeugten die sieben getrennten Änderungen je einen neuen Hash und führten den
Satz aus. Die Änderung an einer unabhängigen Projektquelle behielt den ursprünglichen Hash und übernahm `PASS`.
Die feste rote Probe auf `8068b9f3a` meldete beim selben Hash `stichprobe FAIL` und entwertete den Stempel.
Make endete mit Exit 2. Der grüne Gate-Nachweis blieb bytegleich, der Prüfbaum wurde wiederhergestellt.

**Rollenbelege und Matrix.** Der [Reviewbericht](../../../reviews/2026-12-15-slice-464-review-lieferbasis.md) in
`955b03ae6` meldet keine offenen Befunde. Die
[Verifikation](../../../reviews/2026-12-15-slice-464-verifikation-lieferbasis.md) in `1f1dc1d3a` schließt V-1.
Ihr `make -j2 stempel-check spec-abdeckung` auf `955b03ae6` endete nach 59 s mit Exit 0.
Matrix und Fallliste stimmen mit dem Vollgate und der veröffentlichten Hauptbasis bytegleich überein.
Sie melden 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Der zusätzliche
`SPEC-388`-Tag gegenüber Slice 443 liegt bereits auf der öffentlichen Hauptbasis.

**Validator.** Schritt 23 des Implementer-Workflows ist n/a. Der Slice liefert interne Wartung des
Fixture-Satzes und seiner Stempelhülle.

### E2E-Abnahme am Lieferstand

Die Planner-Closure prüfte den sauberen Stand `955b03ae6d7725c1f6c2d83f15c3d896a91296a4`. Beide Targets
liefen am 15. Dezember 2026 nacheinander. Die drei Laufzettel belegen denselben Commit und Artefakt-Digest
`sha256:be6bb9743d8033a6ca0d731b74f2060df1b84ee880eb7db1956c5c27e16e2f8f`.

- `make e2e-embedded` endete nach 246 s mit Exit 0. `durchstichTest` bestand 171 Tests im Compose-Projekt
  `openiam-durchstich-466194-27545`.
- `make keycloak-e2e-embedded` endete nach 139 s mit Exit 0. `keycloakTest` bestand 12 Tests im Projekt
  `openiam-keycloak-515445-5093`. `ganzerWegTest` bestand einen Test im Projekt `openiam-keycloak-529530-7906`.

Kein Test wurde übersprungen. Laufzettel und JUnit-Berichte sind unter der Laufkennung `955b03ae6.j2mXOT` archiviert.

### Steering Loop und Wellen-Closure

**Lerneintrag.** Die Fixture-Einheit bestimmt ihre Dateimenge vor der Hash-Berechnung. Ein geänderter Eingang
fordert neue Einzelproben und einen festen Grün-/Rot-Gegenlauf am neuen Hash. Diese Proben belegen die
Ausführung und Entwertung unabhängig von der gewöhnlichen Stichprobenauswahl.

**Beobachtungs-Register.** Keine neue Beobachtung angefallen. Der Abgleich hat den Registereintrag
[BEO-ALL/commit-loescht-stempel-seiner-einheiten](../observations/BEO-ALL/commit-loescht-stempel-seiner-einheiten/state.md)
gesichtet. Die kontrollierte Entwertung im Gegenprobenbaum wurde restauriert, die Lieferung enthält sämtliche
erzeugten Stempel.

**Wellen-Closure.** `wave-011-testabdeckung` prüft Anker, Folge-Slices und Register gesammelt. Die
Wellen-Closure führt ihre eigenen E2E-Läufe und die Integration auf einem frischen Klon aus.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `harness/conventions.md` führt `ALL` als Sub-Area für das Repo.
Der Harness hat eine Regel für Stempel in `AGENTS.md` und einen eigenständig prüfbaren Abgleich von
Stempelbindung und `SPEC-513`. Die unter `tools/repo/` liegenden Prüfer und der Sensor-Index gehören
zur deklarierten Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Auf dem gemergten Stand am 2026-12-14 ist
[BEO-ALL/commit-loescht-stempel-seiner-einheiten](../observations/BEO-ALL/commit-loescht-stempel-seiner-einheiten/state.md)
mit einem Beleg offen. Betroffen ist die Übernahme des vom Lauf erzeugten Stempels in den Commit.

Alle berührten Sub-Areas sind Greenfield. Die Spec-Straten führen und die Werkzeuge folgen.
