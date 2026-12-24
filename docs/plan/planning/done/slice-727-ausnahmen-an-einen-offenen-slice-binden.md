# Slice slice-727: Ausnahmen an einen offenen Slice binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) ·
[ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ·
[ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md)

**Berührte Spec-Stellen:** `SPEC-080` · `SPEC-111` (`SOLID-EXC-01`) · `SPEC-054` · `SPEC-513` Anm. 6 Nr. 11 — geändert
mit der Annahme der ADR, hier gebaut.

**Verantwortlich:** Claude (Implementer), Zweig slice-727.

**Autor:** Claude (Architect, Entwurf). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** `make solid-check` und `make docs-check-host` weisen eine Ausnahme ab, deren auflösender Slice nicht offen
ist.

**Herkunft:** Hinweis des Operators vom 2026-12-24 zu `ZEIT-POLICY-BUDGET`; Vorschlag in §7 von
[slice-726](../done/slice-726-zeitlimit-der-policy-ohne-warten-pruefen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- JDBC-Klassen, `testkit` und das Ziel 75 % von `make coverage-check` — ohne Ablaufdatum, eigene ADRs mit eigenen
  Triggern; das Ziel stellt `slice-728` zurück.
- Folge-Slices der Carveouts — sie prüft der Audit der Wellen-Closure.
- Ein Stempel für `make solid-check` — vom Operator abgelehnt.
- Ob der genannte Slice die Ausnahme inhaltlich auflöst — das liest das Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Prüfung:** `solid-check.sh` weist eine Ausnahme ohne offenen Slice mit Exit 2 vor den Werkzeugen ab; AS-1 bis
      AS-7 sind belegt, ihre Mutationen rot.
- [x] **Doku-Weg:** `make docs-check-host` prüft die Ausnahmen jedes Mal vor dem Stempel, ohne Werkzeuge; AS-8 bis
      AS-10 sind belegt, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] `harness/README.md` §Sensors, `harness/sensors/solid-check.md` und `harness/sensors/docs-check.md` im selben
      Commit nachgezogen.
- [ ] `make gates` grün; die Stempel schreibt der Lauf. Keine E2E: kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7;
      `repo.mk` bleibt unverändert. — Exit 0 auf `3ea2597fd`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice` bekommt den
      Stand „verkörpert“ mit dem Zielort.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/solid-check.sh` | update | Optionen `--planung <verz>` (Vorgabe `docs/plan/planning`) und `--nur-ausnahmen`; Prüfung nach dem Ablauf-Format; die Ausnahmen stehen vor der Detekt-Konfiguration; mit `--nur-ausnahmen` liegt der Bericht im Arbeitsverzeichnis, der letzte Bericht bleibt; Kopfkommentar |
| `tools/repo/solid-fixtures.sh` | update | Planungsverzeichnis im Arbeitsverzeichnis, `--planung` an jedem Lauf mit Ausnahmen, `E08` bis `E16` mit Meldung, Fälle zu AS-8; `E01` bis `E07` und die doppelte Kennung mit `slice-901` |
| `tools/repo/solid/fixtures/ausnahmen.txt` | update | `slice-901`, `slice-902`, `slice-903` statt `BEISPIEL-1` bis `-6` |
| `tools/repo/solid/ausnahmen.txt` | update | Kopf nennt die Bedeutung von `reviewIssue` |
| `tools/repo/d-check-gestempelt.sh` | update | Ohne Argument ruft es vor dem Stempel `solid-check.sh --nur-ausnahmen`; ein roter Ausgang beendet den Lauf, bevor d-check startet und bevor ein Stempel gelesen wird; Kopfkommentar |
| `tools/repo/lokaler-stempel-probe.sh` | update | Stellvertreter für `solid-check.sh` im gestellten Baum; Fälle zu AS-9 |
| `harness/README.md`, `harness/sensors/solid-check.md`, `harness/sensors/docs-check.md`, `docs/developer/bauen-und-testen.md` | update | Zeilen, Form der Kennung, Beispiele, Grenze |
| `stempel/` | update | schreibt der Lauf |

Träger F ist `make solid-fixtures`, P `make stempel-probe`, W eine Probe in einer Wegwerfkopie des committeten Stands.

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| AS-1 Offen, je Ordner | F: `A-GUELTIG`, `A-GUELTIG-NEBEN`, `Z-GUELTIG` | Ausnahme gilt; Befundmenge wie `erwartet.txt` | ein Ordner fehlt in der Suche |
| AS-2 Abgeschlossen | F: `E10-DONE` | Exit 2 vor den Werkzeugen, Meldung „ist abgeschlossen“ | `done` zählt als offen |
| AS-3 Archiviert | F: `E11-ARCHIV` | wie AS-2, mit dem Pfad im Wellen-Ordner | Suche in `done/` nur eine Ebene tief |
| AS-4 Fehlt | F: `E09-FEHLT`; `E14-TIEFER` (Plan allein in einem Unterordner von `open/`) | Exit 2, Meldung „liegt nicht in“ | fehlender Slice wird angenommen; Suche in `open/` über Unterordner |
| AS-5 Nummer ist nur Anfang einer anderen | F: `E12-PRAEFIX` (längere Nummer in `open/`); `A-GUELTIG` (längere Nummer in `done/`) | wie AS-4; die längere Nummer in `done/` schließt den Slice nicht ab | Muster ohne Bindestrich hinter der Kennung, in den offenen Ordnern und in `done/` |
| AS-6 Falsche Form | F: `E08-FORM`; `E15-TITEL`, `E16-PFAD` | Exit 2, Meldung „hat nicht die Form“ | Prüfung der Form entfernt; ohne Ende des Musters; ohne Anfang des Musters |
| AS-7 Offen und abgeschlossen zugleich | F: `E13-BEIDE` | wie AS-2, mit dem Pfad in `done/` | `done/` wird erst gelesen, wenn kein offener Plan da ist |
| AS-8 `--nur-ausnahmen` | F: Beispielliste; dazu `E10-DONE` | Exit 0 ohne „Werkzeuge starten“, trotz abgelaufener Beispiele; vorhandener Bericht unverändert; `E10-DONE` Exit 2 | Ende vor den Werkzeugen entfernt; Bericht nicht umgelenkt |
| AS-9 Jedes Mal, vor dem Stempel | P: neuer Fall | (a) Stempel gültig, Prüfung grün: Die Prüfung startet genau einmal, d-check wird übernommen, Exit 0. (b) Stempel gültig, Prüfung mit Exit 2: Exit 2, keine Übernahme, d-check startet nicht. (c) Aufruf mit Argument: Die Prüfung startet nicht. (d) Kein Stempel, Prüfung mit Exit 2: Exit 2, d-check startet nicht | Aufruf entfernt; Aufruf hinter die Übernahme verschoben; Aufruf vor die Weiche der Argumente |
| AS-10 Abschluss auf dem Doku-Weg | W | Ausnahme mit offenem Slice, `make docs-check-host` Exit 0; danach allein den Plan nach `done/` verschoben und committet: `make docs-check-host` rot mit der Meldung aus AS-2 | Aufruf entfernt |

**Satztabelle:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-080`, Satz 2 | ohne offenen Slice blockiert die Ausnahme | AS-2 bis AS-7 |
| `SPEC-080`, Absatz „Auflösender Slice“ | Ordner, Archiv, Form, Exit, Meldung | AS-1 bis AS-7 |
| `SPEC-080`, `SPEC-054`, `SPEC-513` Anm. 6 Nr. 11 | Prüfung vor den Dokumenten, ohne Ablauf und Stempel | AS-8 bis AS-10 |
| `SPEC-111`, `SOLID-EXC-01` | auflösender Slice offen | AS-1, AS-2 |
| [ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md), Fitness Function | vier Zeilen | AS-1 bis AS-9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) ist
`Accepted`, ihr Text steht in der Spezifikation, der Nutzer hat den Bau am 2026-12-24 freigegeben,
und kein Slice in `in-progress/` ändert `tools/repo/solid-check.sh`,
`tools/repo/solid-fixtures.sh` oder
`tools/repo/d-check-gestempelt.sh`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Satz `fixtures-solid-check` braucht doch einen neuen Eingang.
- `in-progress` → `open` (blockiert): Die Prüfung lässt sich nicht vor den lokalen Stempel setzen, ohne eine
  Make-Datei zu ändern.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` ist grün, und die Closure-Notiz nennt Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zum Bau entsteht eine neue Ausnahme mit anderem Text in `reviewIssue`; der Bau wäre dann rot. Sie bekommt vorher
  ihren Slice. — **Ausgang:** entfallen. Bis zum Bau entstand keine Ausnahme;
  `tools/repo/solid/ausnahmen.txt` ist auch nach dem Merge von `main` (`5b98748bf`) ohne Eintrag.

## 7. Closure-Notiz

**Closure, 2026-12-24.** Eine Ausnahme von `make solid-check` gilt nur noch, solange der Slice offen ist, der sie
auflöst. Ist er abgeschlossen, fehlt er oder hat `reviewIssue` eine andere Form, endet der Lauf mit Exit 2.
`make docs-check-host` prüft dasselbe bei jedem Aufruf, damit auch ein Abschluss auf dem Doku-Weg auffällt.

- **Was hat funktioniert:** Die Prüfung steht vor den Werkzeugen und vor dem lokalen Stempel. Sie brauchte keinen neuen
  Eingang im Satz `fixtures-solid-check` und keine Änderung an einer Make-Datei.
- **Was ging anders als geplant:** Zu AS-5 fehlte der Fall für eine längere Nummer in `done/`; `c54d6e266` ergänzt ihn
  mit eigener Mutation. Das Skript blieb gleich.
- **Berichte:** [Plan-Review](../../../reviews/2026-12-24-slice-727-plan-review.md),
  [Review](../../../reviews/2026-12-24-slice-727-review.md) und
  [Verifikation](../../../reviews/2026-12-24-slice-727-verifikation.md). Review und Verifikation blockieren nicht und
  haben je zwei INFO-Befunde (F-1, F-2, V-1, V-2), alle ohne Aktion.
- **Läufe zur Closure:** `make gates` Exit 0 auf `3ea2597fd`, der Gate-Nachweis nennt diesen Commit. Danach kamen der
  Review-Bericht, der Merge von `main` (`5b98748bf`) und die Closure dazu. `stempel.sh check` nennt auf dem
  zusammengeführten Stand keine Einheit ohne gültigen Stempel. E2E ist nicht geschuldet: Der Diff ändert keinen Auslöser
  nach `SPEC-542` Anm. 10 Nr. 7.
- **Ausstehend:** `make gates` auf `main` nach dem Merge dieses Slice. `main` brachte seit der Basis Code mit, deshalb
  deckt der Lauf auf `3ea2597fd` den zusammengeführten Stand nicht. Der Zweig geht mit Merge nach `main`, nicht mit
  Rebase; die Belege nennen Commits des Zweigs.
- **Lerneintrag, neuer Sensor:** Eine Ausnahme ohne offenen Slice wird rot, bevor sie abläuft
  — liegt in `tools/repo/solid-check.sh` · seit slice-727.
- **Beobachtungs-Register:** `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice` steht auf „verkörpert“. Kein neuer
  Beleg, es gab keinen weiteren Vorfall.
- **Folge für andere Slices:** Wer einen Slice abschließt, den eine Ausnahme nennt, entfernt die Ausnahme vorher oder
  trägt einen anderen offenen Slice ein.
- **Risiken aus §6:** eines, entfallen.

### Mutationsproben des Implementers

Gelaufen am 2026-12-24 in einer Wegwerfkopie des Zweigs, die danach gelöscht ist: Stand `f4f080710`, die Mutation in
`done/` zu AS-5 auf `c54d6e266`. Der Fall dazu und die Zeile AS-5 in §3 sind der einzige Unterschied der Stände. F lief
bis vor die Konfigurationsfälle; ohne Mutation endeten F und P auf beiden Ständen mit Exit 0.

| Zelle | Mutation | Rot |
|---|---|---|
| AS-1 | `open/`, `next/` oder `in-progress/` fehlt in der Suche, je für sich | Lauf der Beispiele: Exit 2 statt 1 |
| AS-2 | `done/` zählt als offen | `E10-DONE`, `E13-BEIDE`, `E10-DONE` mit `--nur-ausnahmen` |
| AS-3 | Suche in `done/` nur eine Ebene tief | `E11-ARCHIV` |
| AS-4 | fehlender Slice wird angenommen | `E09-FEHLT`, `E12-PRAEFIX`, `E14-TIEFER` |
| AS-4 | Suche in `open/` über Unterordner | `E14-TIEFER` |
| AS-5 | ohne Bindestrich in den offenen Ordnern | `E12-PRAEFIX` |
| AS-5 | ohne Bindestrich in `done/` | Lauf der Beispiele: Exit 2 statt 1 |
| AS-6 | Prüfung der Form entfernt | `E08-FORM`, `E15-TITEL`, `E16-PFAD` |
| AS-6 | Muster ohne Ende | `E15-TITEL` |
| AS-6 | Muster ohne Anfang | `E16-PFAD` |
| AS-7 | `done/` zählt nur ohne offenen Plan | `E13-BEIDE` |
| AS-8 | Ende vor den Werkzeugen entfernt | Lauf mit `--nur-ausnahmen`: Exit 1 statt 0 |
| AS-8 | Bericht nicht umgelenkt | Vergleich des Berichts |
| AS-9 | Aufruf entfernt | `L14` (a), (b) und (d) |
| AS-9 | Aufruf hinter der Übernahme | `L14` (a) und (b) |
| AS-9 | Aufruf vor der Weiche der Argumente | `L14` (c) |
| AS-10 | Aufruf entfernt | der Abschluss bleibt mit Exit 0 unbemerkt |

AS-10 ohne Mutation: Mit offenem Slice endet `make docs-check-host` mit Exit 0, auch bei gültigem Stempel; nach dem Move
des Plans nach `done/` mit Exit 2 und „ist abgeschlossen“. Der Plan der Probe war gestellt, ohne eingehende Verweise.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice` (1 Beleg), der
Anlass dieses Slice.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
