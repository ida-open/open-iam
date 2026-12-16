# Slice slice-451: `make spec-abdeckung` prüft Kennungen aus Vertragsberichten und verlinkt die Matrix

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Werkzeug-Slice ohne eigene Untergrenze, wie
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md) und
slice-371 (§4 der Welle); er zählt nicht gegen das WIP-Limit in §5 der Welle, weil er weder
`tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` schreibt.

**Bezug:** [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) nach Annahme ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4, Nr. 5 und Nr. 6 in der Fassung nach
[slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
(hier nur gelesen, nicht geändert) · `SPEC-121` Nr. 4 (Exit, unverändert gelesen)
· `SPEC-286` (Zeilenlänge der Matrix, gelesen).

**Verantwortlich:** Codex · Zweig: `slice-451`

**Autor:** Claude (Planner, aus der Frage des Nutzers vom 2026-12-14, ob falsche Kennungen im Testcode vergeben
werden können). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach Annahme der Variante C von [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md)
setzt dieser Slice die Übergabe aus §7 von
[slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
um. `make spec-abdeckung` prüft die Kennungen und Paare der Vertragsberichte. Die Matrix
`docs/developer/spec-abdeckung.md` verlinkt alle definierten Kennungen. Ein Formbefund nennt `pfad:zeile`, Grund
und Kennung. Die Fallliste führt auch gültige fehlgeschlagene Fälle, die Contract-Spalte zählt nur `PASS`.

**Warum ein eigener Slice und nicht
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md)
erweitern:**
slice-443 prüft die *Stelle* (`Nr. k`, `x)`) eines Tags aus dem Quelltext der Fälle; seine Quelle sind KDoc-Tags, sein
Zustandsraum die Gliederung einer `SPEC-<NNN>`, und er trägt bereits drei Liefer-Punkte (Entscheidung, Werkzeug,
Beschreibung). Dieser Slice prüft die *Kennung* eines Vertragsfalls aus dem Bericht oder dem `ContractCase`-Aufruf gegen
die Tabellen der Spezifikation, hat eine eigene Quelle, einen eigenen Zustandsraum und eine eigene Entscheidung
(slice-450). Beide Slices ändern `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/beispiele.sh` und
`SPEC-545` Anm. 12 Nr. 4. Eine Zusammenlegung ergäbe sechs Liefer-Punkte und zwei Architect-Entscheidungen.
Die Prüfung folgt Frage 7 A aus slice-450. Sie läuft in `make spec-abdeckung` und der Selbsttest in `make gates`.

**Mit der Matrix:** Der Erzeuger setzt je definierter Kennung einen Link auf die definierende Überschrift. Bei
mehreren möglichen Überschriften prüft er die eindeutige kanonische Zuordnung gegen die Definitionsstellen.
Bei `matrix-linkziel-ungueltig` beendet er den Lauf mit Exit 1 und lässt eine vorhandene Matrix unverändert.
`make docs-check-host` prüft die regenerierte Matrix auf existierende Markdown-Anker.

**Reihenfolge im Slice:** Der Implementer beginnt nach Annahme der ADR und nachdem die Spezifikation die Entscheidung
aus §7 von slice-450 trägt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung über Form, Ort oder Doppelung der Kennungen — das trägt
 [slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md);
 das Werkzeug setzt um, was die Spezifikation festlegt.
- Keine Zeilen in der Spezifikation und keine Umnummerierung im Testcode — die Zeilen der Kataloge schreibt der
  Architect
  (Spezifikation), die Umnummerierung trägt ein Folge-Slice, den der Planner nach slice-450 schneidet; sonst wäre
  dieser Slice ein Test-Slice mit Werkzeug-Gegenstand. Liegt der Bestand nach slice-450 rot, ist das die Rückführung in
  §4, kein Befund des Werkzeugs.
- Kein Urteil, ob ein Fall die Zeile trägt, die seine Kennung nennt — Grenze 1 der ADR ist permanent
  (`SPEC-545` Anm. 12 Nr. 6); das Werkzeug prüft Existenz, Teilnummer und Doppelung.
- Die Doku-Konfiguration bleibt durch Frage 7 A von slice-450 außerhalb des Scopes. `make spec-abdeckung` ist
  ein Diagnosewerkzeug. Sein Selbsttest prüft die Formfehler in `make gates`.
- Keine Änderung der Untergrenzen und kein Ergebnis für Integration und E2E — das trägt
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md);
  beide Slices ändern
  dasselbe
  Werkzeug, die Reihenfolge regelt §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Prüfung: Das Werkzeug meldet je Befund aus §3 (Zustandsraum) die Kennung mit `pfad:zeile` und Grund und endet mit
      dem Exit, den `SPEC-545` Anm. 12 Nr. 4 in der Fassung von slice-450 festlegt. Der Selbsttest
      (`make spec-abdeckung-selbsttest`) trägt je Zelle des Zustandsraums in §3 ein Beispiel mit gestelltem Baum und
      genauer Befundmenge, und jede Mutation der Prüfung aus §3 ist in `MUTATIONEN` und macht mindestens ein Beispiel
      rot. Bei einer Eingabe ohne Befund bleiben Fallliste, Matrix (bis auf die Links) und Exit byte-gleich zum Stand
      davor.
- [x] Matrix: Jede definierte Kennung verweist nach Frage 6 aus slice-450 auf ihre definierende Überschrift.
      Der Selbsttest prüft die korrekte kanonische Zuordnung sowie fehlende, doppelte, unauflösbare und fachfremde
      Zuordnungen. Die Fehlerfälle ergeben je einen Formbefund und Exit 1. Eine bestehende Matrix bleibt bytegleich,
      ein Baum ohne Matrix bleibt ohne Ausgabedatei.
      `docs/developer/spec-abdeckung.md`
      steht auf dem Stand eines Laufs von `make spec-abdeckung` und `make docs-check-host` meldet 0 Befunde.
- [x] Beschreibung: `harness/sensors/spec-abdeckung.md` (Grenze, Ausgabe und Ausgänge, Beispiele), die Zeile des
      Targets in `harness/README.md` §Sensors tragen die neue Prüfung im selben Commit wie das Werkzeug.
      Eine Bestandszahl in der Beschreibung braucht einen Lauf, der sie gegen den Bestand hält.
- [x] Satztabelle (§7): Jeder Satz der zitierten Stellen — `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4,
      Nr. 5 und Nr. 6 in der Fassung von slice-450 und die Grenzen des Sensors — steht mit seinem Ausgang: Zelle mit
      Fall, Probe mit Träger oder Ausnahme mit Grund.
- [x] Zustandsraum: §3 nennt je Eingang seine Stände und, wo die Festlegung eine Rangfolge setzt, die Paare; die Fälle
      des Selbsttests folgen aus dieser Matrix, nicht aus Einzelbeispielen.
- [x] Bestand: Das Werkzeug meldet am Stand nach dem letzten Merge von `main` keinen Befund der neuen Prüfung
      (§4, Rückführung, falls es einen meldet); §7 nennt die Messbefehle und die Zahlen.
- [x] Kein Stempel entsteht neu: `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, belegt in §7 ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff berührt
      keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/`, nicht der Rahmen nach
      `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets), also fährt die Closure kein E2E-Target.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Die Liefer-Punkte sind die ersten drei: Prüfung, Matrix, Beschreibung; Satztabelle, Zustandsraum, Bestand und die
Prüfung von Stempel und E2E-Auslösern belegen sie.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/spec-abdeckung.sh` | update | Kennungen, Bereiche, Teilnummern und Paare aus den Vertragsberichten prüfen. Definierende Überschriften verlinken und kanonische Ziele vor der Matrixausgabe prüfen. |
| `tools/repo/spec-abdeckung/beispiele.sh` | update | je Zelle des Zustandsraums ein gestellter Baum (`b_nicht_definiert` und `b_randformen` sind die Nachbarn); Beispiel je Form des Links |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update | Mutationen der Prüfung und des Links in `MUTATIONEN` |
| `docs/developer/spec-abdeckung.md` | update (Erzeugnis) | mit `make spec-abdeckung` neu erzeugt, nie von Hand (Anm. 12 Nr. 3 b)); nur die Links ändern sich bei grünem Bestand |
| `harness/sensors/spec-abdeckung.md` | update | Grenze, Ausgabe und Ausgänge (neue Gründe), Beispiele, Form des Links |
| `harness/README.md` §Sensors | update | Zeile von `make spec-abdeckung` und `make spec-abdeckung-selbsttest`; keine Zahl aus dem Bestand ohne Lauf |

- **Ansatz:** Das Werkzeug liest Definitionen, Überschriften und kanonische Zuordnungen in der Spezifikation
  sowie die Berichte der beiden Testkits. Erst der Bericht enthält die generierten Kennungen wie `PQP-SC-01`.
  Der Test am Bestand folgt dem Vertragsbericht aus `make test`.
- **Zustandsraum der Prüfung** aus der Übergabe in §7 von slice-450:

| Eingang | Stände |
|---|---|
| Definition der Berichtskennung | Tabellenzeile am Zeilenanfang oder eingerückt · Einzelwert · untere und obere inklusive Bereichsgrenze · Wert danach · falsches Padding · keine Definition |
| Teilnummer | zulässige Teilnummer · oberes Ende der Teilmenge · außerhalb der Teilmenge · `.0` · führende Null |
| Paar aus Port und Kennung | einzeln · dieselbe Kennung an zwei Ports · wiederholtes Paar am selben Port |
| Berichtsergebnis | gültiges `PASS` zählt · gültiges `FAIL` steht in der Fallliste und in *Getaggt, nicht bestanden*, Contract-Wert `0` |
| Matrixzeile | `LH-FA` mit und ohne Kriterium · `LH-QA` · Verfeinerung · `SPEC` aus reinem Unit-Tag · `SPEC` ohne Nachweis · Katalog-Kennung · *Festlegungen eines Werkzeugs* |
| Linkziel | eigene Überschrift · Überschrift der Definitionszeile · mehrere Definitionen unter derselben Überschrift · gültiges kanonisches Ziel · fehlende oder mehrfache Zuordnung · fehlender Anker · vorhandene Überschrift ohne Definition |
| Bestehender Tag | gültige Tag-Stelle nach [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) · unauflösbare Stelle mit bisherigem Befund |

- **Rangfolge:** Ein unlesbarer Eingang (Exit 2) geht vor einem Formbefund (Exit 1). Eine Kennung ohne
  Nachweis allein ergibt Exit 0. Ein ungültiges kanonisches Ziel führt zu `matrix-linkziel-ungueltig`
  und belässt eine ältere Matrix bytegleich.
- **Mutationen:** Bereiche lassen die falsche Breite oder einen Wert jenseits der Grenze zu. Teilmengenprüfung
  und Paarprüfung fehlen. `FAIL` erhöht den Contract-Wert. Der Link fehlt für eine reine Tag-Zeile oder
  eine Zeile ohne Nachweis. Die Linkprüfung übernimmt das erste Ziel oder eine vorhandene fremde Überschrift.
- **Konkrete Beispiele:** `PSEUDO-E2E-009.10` als Teilnummer, `PERS-CT-01` an zwei Ports, `K-CT-02` mit
  `FAIL` und `ISO-01` unter zwei definierenden Überschriften mit einer dritten fachfremden Überschrift.
  Eine allein durch Tabellenzeilen unter zwei Abschnitten definierte `SPEC`-Kennung verlinkt im Selbsttest
  die kanonisch zugeordnete Überschrift, deren Definition nach der anderen Definitionszeile steht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
ist in `done/` und seine Entscheidung steht in dessen §7 — ohne sie wäre jede Lesart des Zustandsraums geraten; und kein
Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/` oder `SPEC-545` Anm. 12; das
tun auch [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md),
[slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md) und
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md).
Geprüft wird am Start mit `git grep -l 'spec-abdeckung' -- docs/plan/planning/in-progress/`.
Wer zuerst startet, schließt zuerst; der zweite zieht seinen Plan nach dem Merge gegen den neuen Stand der Datei nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Matrix und Prüfung brauchen zusammen mehr als einen Lauf — das
  Linkziel verlangt die Anker-Prüfung nach der Slug-Regel von `d-check` und die Berichtsprüfung einen eigenen
  Definitionsleser. Brauchen die beiden Liefer-Punkte getrennte Läufe, teilt der Planner nach Matrix und Prüfung.
  §7 nennt den Umfang der Ziel-Formen und der Berichtsprüfung.
- `in-progress` → `open` (blockiert): Das Werkzeug meldet am Bestand mindestens einen Befund der neuen Prüfung, weil
  slice-450 Zeilen nicht gedeckt hat oder weil der Bestand eine Form trägt, die der Zustandsraum nicht kennt. Dann nennt
  §7 die Kennungen mit Datei und Zeile, der Planner schneidet einen Folge-Slice, der die Zeilen oder die Kennungen
  nachzieht, und dieser Slice schließt nach seinem Merge. Eine Matrix mit Befund wird nicht committet (Sensor, Grenze
  4).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung-selbsttest` und `make gates` sind auf dem Stand grün, der nach `main` geht, das Werkzeug meldet am
Bestand keinen Befund der neuen Prüfung, `make docs-check-host` meldet 0 Befunde mit der neu erzeugten Matrix, und die
Satztabelle in §7 hat für jeden Satz einen Ausgang. Der Lerneintrag benennt, ob die Regel 3 in §5 der Welle
(„`make spec-abdeckung` prüft allein Form und Existenz der Kennung“) nach der Closure so weiterhin stimmt, und welcher
Sensor die Kennung eines neuen Vertragsfalls künftig vor dem Review fängt.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Slug-Regel des Ankers (Umlaute, `—`, Satzzeichen) liest ein `awk`-Skript anders als `d-check`; ein Link auf einen
  Anker, den es dort nicht gibt, bricht `make docs-check-host`. Gegenmittel: Das Werkzeug schreibt den Link nur, wenn
  die
  Überschrift im Text der Zieldatei steht und die Regel des Selbsttests an Umlaut-Beispielen belegt ist; der Lauf von
  `make docs-check-host` am Stand für `main` ist der Beleg in §7.
- Ein Merge von `main` in den Zweig ändert `tools/repo/spec-abdeckung.sh` durch slice-432, slice-442 oder slice-443; die
  Reihenfolge regelt §4.
- Für einen Formbefund am Bestand prüft der Lauf, ob die Definitionen, Teilmengen oder Zuordnungen aus
  slice-450 vollständig sind. §4 regelt die Rückführung bei einer Lücke im Bestand.
- Die Prüfung der Existenz erweckt den Eindruck, die Kennung trage den Fall. Gegenmittel: Grenze 1 des Sensors und
  `SPEC-545` Anm. 12 Nr. 6 sagen ausdrücklich, dass der Fall nicht geprüft wird; die Satztabelle führt sie als Ausnahme
  mit Grund.
- Eine Matrix mit Links wächst auf über 1200 Zeilen mit je einem Link; die Zeilen mit einem Wort über 120 Zeichen
  nimmt `make docs-check-host` aus (Messung in slice-450), eine Zeile mit Leerzeichen im Linktext nicht. Gegenmittel:
  Der
  Linktext ist die Kennung ohne Leerzeichen; ein Beispiel im Selbsttest stellt die längste Zeile.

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

### Lieferung und Laufbelege

Der geprüfte Implementer-Stand ist `d69d6067a` mit Hauptzweigbasis `fd4f68976`. `make -j3 spec-abdeckung
spec-abdeckung-selbsttest` meldete Exit 0, 2.165 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Befunde.
Die beiden Testkits lieferten 406 und 152 bestandene Vertragsfälle mit zusammen 489 verschiedenen Kennungen.
Der Selbsttest beobachtete 49 Beispiele und 101 rote Gegenproben. Dazu gehört der regulär erzeugte Stempel
`fixtures-spec-abdeckung-selbsttest` mit Eingang `ad610ccc…`.

Die Fallliste blieb bei identischen Eingängen bytegleich zum veröffentlichten Werkzeugstand. Nach Rückführung der
Kennungslinks auf die frühere Darstellung ist auch die Matrix bytegleich zu `fd4f68976`.
`make -j3 --keep-going gates` endete auf `d69d6067a` mit Exit 0. Die Dokuprüfung meldete 2.722 Dateien und
0 Befunde. Die Integrations- und Generator-Stempel passten zu ihren Eingängen. Der Diff hat nach `SPEC-542`
Anm. 10 Nr. 7 keinen E2E-Auslöser. Die Übernahme prüft den vollständigen Lieferstand nach dem Doku-Nachzug.

[Code-Review](../../../reviews/2026-12-16-slice-451-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-451-verifikation.md) bestätigen Code und DoD.
Der Validator ist bei der internen Werkzeugänderung ohne Endnutzerwirkung nicht anwendbar.

### Satztabelle zu SPEC-545 Anm. 12

| Festlegung | Ausgang und Beleg |
|---|---|
| Nr. 1 a), Katalogdefinitionen | `katalogtabellen`, `katalog_im_beispiel`, `codezaun_am_listenmarker` |
| Nr. 1 c), bestehende Stellenprüfung | `stellen_*` und Gegenproben der vorhandenen Stellenbindung |
| Nr. 2 b), Herkunft aus beiden Testkits | `vertragskennungen`, wirklicher Vertragsbericht mit 406 und 152 Einträgen |
| Nr. 2 b), Identität aus Port und Regel | `vertragspaare`, Familiengrenzen und Teilnummern in `vertragskennungen` |
| Nr. 2 b), Eintrag und Zustand des Falls | `voll`, `bericht_error_lesbar` |
| Nr. 3 b), Zählung bestandener Vertragsfälle | `voll`, `vertragspaare`, `bericht_error_lesbar` |
| Nr. 3 b), fehlender Testbeleg | `kriterium_ohne_nachweis` |
| Nr. 3 b), kanonische Matrixlinks | `matrixziele_kanonisch`, `anker_satzzeichen` |
| Nr. 4, Formfehler und Vorrang | `matrixziel_*`, `bericht_exit_vorrang`, `bericht_falsches_fallfeld` |
| Nr. 4, Zustand und Ablage | `bericht_ohne_*`, `bericht_offenes_katalogkomma`, `falllistenablage_verzeichnis` |
| Nr. 5, Bindung des Selbsttests | Laufbeleg des Fixture-Satzes, 49 Beispiele, 101 Gegenproben, gültiger Stempel |
| Nr. 6, Reichweite von Tag und Matrix | Sensorgrenzen 1–5. Das Review bestätigt die Beziehung von Zusage und Orakel. |

### Risikoausgänge

- **Ankerdarstellung — entfallen.** Die Beispiele prüfen Satzzeichen, Umlaute und Überschriftengrenzen. Der Doku-Lauf
  löst die aus dem Bestand erzeugten Links auf.
- **Parallele Werkzeugänderung — entfallen.** Der Basisabgleich übernimmt die Archiv-Teillieferung. Der Werkzeug-Diff
  gegenüber `fd4f68976` stammt aus diesem Slice.
- **Formbefund am Bestand — entfallen.** Der integrierte Lauf meldet 0 Befunde und liest beide realen Testkit-Berichte.
- **Reichweite des Belegs — entfallen.** Nr. 6 und die Sensorgrenzen benennen die formale Prüfung. Das Review prüft die
  Aussage des getaggten Falls.
- **Zeilenlänge der Matrix — entfallen.** Die Kennung steht ohne Leerzeichen als Linktext. Das Doku-Gate akzeptiert
  sämtliche Zeilen der erzeugten Matrix.

### Steering-Loop und Beobachtungs-Register

Beim nächsten Vertragsfall meldet `make spec-abdeckung` undefinierte Berichtskennungen, wiederholte Port-Regel-Paare und
unzulässige Matrixziele vor dem Review. Der Satz zur Werkzeugprüfung in der Welle trägt diese Zusage.

liegt in `docs/plan/planning/wave-011-testabdeckung.md §5 Abhängigkeiten, Regel 3`.

- [Wächter am Rand](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-451.md)
- [Werkzeug-Inventar](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/evidence/slice-451.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt das Werkzeug
`make spec-abdeckung`, seine Matrix und die Sensor-Beschreibung dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — die Kennung eines Vertragsfalls ist dieselbe Behauptung wie ein Tag;
dieser Slice prüft Existenz, nicht Bedeutung, und lässt die Beobachtung offen;
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — Frage 7 A belässt die Matrix als Diagnose und prüft das
Verhalten im Selbsttest mit gestellten Eingängen.

Alle berührten Sub-Areas GF.
