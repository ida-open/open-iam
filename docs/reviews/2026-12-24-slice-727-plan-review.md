# Review-Report: Ausnahmen an einen offenen Slice binden (ADR, Spezifikation, `slice-727`) — 2026-12-24

**Review-Art:** Plan und Design — Entwurf gegen Spezifikation, Lastenheft, angenommene ADRs und Hard Rules.

**Gegenstand:** Entwurf `ausnahme-slice.md` vom 2026-12-24: Wortlaut für die Spezifikation, neue ADR mit der Nummer
0221 (Proposed), Plan von `slice-727`, Beispiele und Nutzerfragen. Gelesen gegen `main`, `b588b71bc`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- der Entwurf, `slice-726` §7, `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice`
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
- SPEC-054, SPEC-077 bis SPEC-082, SPEC-111, SPEC-121 Nr. 4, SPEC-513 Anm. 6, SPEC-537 Anm. 8, SPEC-542 Anm. 10
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (Proposed),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md),
  [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md)
- `AGENTS.md` §3, Vorgaben des Nutzers: Ausnahmen sind nur temporär; reine Doku-Stände brauchen kein `make gates`;
  `make solid-check` bekommt keinen Stempel; `make docs-check-host` bleibt schnell

**Selbst gefahren**, in einem Klon außerhalb des Repos mit einem kleinen Prototyp, danach gelöscht. Die drei
Werkzeugprüfungen vor `make docs-check-host` waren dabei abgeschaltet:

| Lauf | Prüfung als Vorbedingung in `repo.mk` | Prüfung in `tools/repo/d-check-gestempelt.sh` |
|---|---|---|
| Ausnahme mit offenem Slice, kein Stempel | Exit 0 | Exit 0 |
| dasselbe noch einmal, Stempel gültig | Prüfung läuft, d-check übernommen, Exit 0 | Prüfung läuft, d-check übernommen, Exit 0 |
| allein der Plan nach `done/` verschoben | Exit 2, d-check startet nicht | Exit 2, d-check startet nicht |

`doku-weg.sh` wertet diesen Move als reinen Doku-Stand. `solid-check.sh --nur-ausnahmen` brauchte 0,16 s.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan ändert `repo.mk`. Jede `*.mk` der Wurzel gehört zum Rahmen der Stempel, und der Rahmen ist ein Auslöser der E2E. Damit fahren alle Test-Einheiten neu, die fünf Integrations- und Generator-Stempel werden ungültig, und an der Closure sind Docker-Läufe und E2E Pflicht. DoD und §6 des Entwurfs sagen das Gegenteil; der Slice schlösse ohne Pflichtläufe. | SPEC-513 Anm. 6 Nr. 3, SPEC-542 Anm. 10 Nr. 6 und Nr. 7 | §8, DoD · „Keine E2E: kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7“; §6 · „Zwei Fixture-Sätze fahren einmal neu“ | ja — `make stempel-check` mit geändertem `repo.mk` | Folge eines Eingangs nicht nachgerechnet |
| F-2 | MEDIUM | „Jedes Mal, ohne Stempel“ ist die tragende Zusage des Doku-Wegs, und kein Fall prüft sie bei gültigem Doku-Stempel. AS-8 liest nur `make -n`; in AS-9 macht schon der Move den Stempel ungültig. Rutscht die Prüfung beim Umbau hinter die Übernahme, bleiben beide grün. | Reviewer-Skill „Tragende Stelle ohne Fall“ | §8, §3 · Zeilen „AS-8 Verdrahtung“ und „AS-9 Abschluss auf dem Doku-Weg“ | ja — `make stempel-probe` mit dem fehlenden Fall | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Bestand und Nutzerfrage 2 nennen zehn JDBC-Klassen und zwei Testkit-Module, aber nicht das auf 75 % gesenkte Ziel von `blf-persistence-postgresql`. Dessen Ende ist schon eingetreten: Der letzte Bericht nennt 3456 von 4068 Zeilen, 84,9 %; ab 80 % soll wieder das allgemeine Ziel gelten. Kein offener Slice nennt das. Der Nutzer entschiede auf unvollständiger Grundlage. | [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 1 und erster Re-Evaluierungs-Trigger | §2 · „dauerhafter Zuschnitt“ (Zeile der JDBC-Klassen); §9 · „das sind bewusste Dauerentscheidungen“ | ja — `make coverage-check`, `regelUntergrenze` 80 bei `untergrenze` 75 | Eingetretener Trigger nicht bemerkt |
| F-4 | LOW | Der Spec-Satz sagt, die Ausnahme sei beim Abschluss entfernt. ADR und §1 des Entwurfs lassen auch zu, dass die Zeile vorher einen anderen offenen Slice nennt. | ADR-Entwurf, Konsequenzen | §4 b) · „spätestens in dem Stand entfernt, in dem der Plan nach `done/` geht“ | nein | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | LOW | Liegt zu einer Nummer ein Plan in `open/` und einer in `done/`, ist der Slice nach dem Spec-Text zugleich offen und abgeschlossen. Das kann entstehen, wenn zwei parallele Zweige dieselbe Nummer vergeben. | Reviewer-Skill „Wächter-Rand“ | §4 b) · „Offen ist er, wenn sein Plan unmittelbar in …“ | ja — `make solid-fixtures` mit dem Fall | Randform ohne Fall |
| F-6 | INFO | Auf dem ersten Weg des Hooks läuft beim Push nichts; dort trägt der Nachweis von `make gates`, dessen Lauf `make solid-check` enthielt. Gedeckt ist der Stand trotzdem. Die ADR sagt es richtig. | SPEC-054 | §1 Nr. 4 · „bei jedem Push nach `main` über den Hook, auf beiden Wegen“ | nein | Begleittext ungenau |
| F-7 | INFO | [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (Proposed) verlangt für 17 geplante Ausnahmen schon ein `reviewIssue`, das auf einen Plan zeigt, sonst Exit 2. Das passt zur neuen Regel, der Entwurf nennt es nicht. | dort, Folgepflicht Ausnahmen | §7 · Feld „Bezug“ | nein | Parallele ADR nicht genannt |

## Fertiger Wortlaut

**Zu F-1 und F-2 — empfohlen: Aufruf in `tools/repo/d-check-gestempelt.sh` statt in `repo.mk`.** Diese Datei gehört dem
Repo, `make docs-check-host` ruft sie immer, und sie ist kein Auslöser der E2E. Dann stimmen „Zwei Fixture-Sätze“ und
„Keine E2E“ so, wie sie dastehen. Das Target `ausnahmen-check` und seine Zeile in `harness/README.md` entfallen.

In §6 und in §3 des Plans ersetzt diese Zeile die Zeile `repo.mk`:

```markdown
| `tools/repo/d-check-gestempelt.sh` | update | Ohne Argument ruft es vor dem Stempel `solid-check.sh --nur-ausnahmen`; ein roter Ausgang beendet den Lauf, bevor d-check startet und bevor ein Stempel gelesen wird; Kopfkommentar |
```

Zeile der Probe:

```markdown
| `tools/repo/lokaler-stempel-probe.sh` | update | Stellvertreter für `solid-check.sh` im gestellten Baum; Fälle zu AS-8 |
```

AS-8 in §3 des Plans, AS-9 bleibt mit neuer Mutation „Aufruf entfernt“:

```markdown
| AS-8 Jedes Mal, vor dem Stempel | P: neuer Fall | (a) Stempel gültig, Prüfung grün: Die Prüfung startet genau einmal, d-check wird übernommen, Exit 0. (b) Stempel gültig, Prüfung mit Exit 2: Exit 2, keine Übernahme, d-check startet nicht. (c) Aufruf mit Argument: Die Prüfung startet nicht | Aufruf entfernt; Aufruf hinter die Übernahme verschoben |
```

Zeile der Fitness Function in der ADR:

```markdown
| `tools/repo/lokaler-stempel-probe.sh` | `make docs-check-host` prüft die Ausnahmen auch bei gültigem Stempel; ein roter Ausgang verhindert die Übernahme | `make stempel-probe` |
```

Zelle „Vertrag“ der Zeile `make docs-check` in `harness/README.md`, statt der neuen Zeile, dazu die Bindung an die ADR:

```markdown
Referenzen außerhalb der Laufablagen, Zeilenlänge (`SPEC-286`), gepinnte Werte (`SPEC-294`), Review-Zusagen (`SPEC-504`); Gate `make docs-check-host`, lokal gestempelt, davor Ausnahmen (`SPEC-080`)
```

Rückführung `in-progress` → `open` in §4 des Plans und Start-Bedingung:

```markdown
- `in-progress` → `open` (blockiert): Die Prüfung lässt sich nicht vor den lokalen Stempel setzen, ohne eine
  Make-Datei zu ändern.
```

```markdown
… und kein Slice in `in-progress/` ändert `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh` oder
`tools/repo/d-check-gestempelt.sh`.
```

**Bleibt es bei `repo.mk`**, lautet der Punkt der DoD:

```markdown
- [ ] `make gates` grün; die Stempel schreibt der Lauf. `repo.mk` gehört zum Rahmen (`SPEC-513` Anm. 6 Nr. 3): Alle
      Test-Einheiten fahren neu, `make integration-test` schreibt die Stempel der Integrations- und
      Generator-Einheiten, und die E2E-Targets laufen an der Closure je einmal (`SPEC-542` Anm. 10 Nr. 6 und Nr. 7).
```

**Zu F-3 — Zeile für den Bestand in §2 des Entwurfs und Satz in Nr. 5 der ADR:**

```markdown
| Ziel 75 % statt 80 % für `blf-persistence-postgresql` (`ziele:` in `tools/repo/coverage/untergrenzen.txt`) | 1 Modul, ohne Ablauf | nein; ADR-0116 nennt das Ende selbst: ab 80 % gilt wieder das allgemeine Ziel. Eingetreten, 84,9 % auf `b588b71bc`; braucht einen eigenen Slice |
```

```markdown
5. **Geltung.** Die Regel gilt für jede Ausnahme nach `SPEC-080`, heute allein bei `make solid-check`. Die Listen und
   das abweichende Ziel der Abdeckung haben kein Ablaufdatum; über sie entscheiden ihre eigenen ADRs und deren
   Re-Evaluierungs-Trigger.
```

**Zu F-4 und F-5 — SPEC-080, Absatz „Auflösender Slice“ ganz:**

```markdown
**Auflösender Slice:** Eine Ausnahme gilt nur vorübergehend. `reviewIssue` nennt mit seiner Kennung den einen Slice,
der sie auflöst. Offen ist er, wenn sein Plan unmittelbar in `open/`, `next/` oder `in-progress/` unter
`docs/plan/planning/` liegt und keiner mit dieser Kennung unter `done/`. Ist er abgeschlossen, auch archiviert, oder
gibt es ihn nicht, oder ist der Wert keine Kennung eines Slice, endet `solid-check` vor dem Prüfen mit Exit `2`
(SPEC-121 Nr. 4) und nennt Ausnahme und Slice. Spätestens in dem Stand, in dem der Plan nach `done/` geht, ist die
Ausnahme damit entfernt oder nennt einen anderen offenen Slice. `make docs-check-host` hält vor den Dokumenten jede
Ausnahme gegen dieselben Regeln, ausgenommen den Ablauf, und endet bei einem Verstoß rot; so fällt auch ein reiner
Doku-Stand (SPEC-054) auf, der den Slice abschließt. Diese Prüfung läuft jedes Mal, ohne Stempel.
```

Dazu ein Beispiel. Das gestellte Planungsverzeichnis bekommt `open/slice-907-beispiel.md` und
`done/slice-907-beispiel.md`; die Mutation ist „`done/` wird erst gelesen, wenn kein offener Plan da ist“:

```markdown
| `E13-BEIDE` | `slice-907` | ist abgeschlossen (done/slice-907- |
```

Unter `done/` liegen heute zu mehreren Nummern zwei Dateien, etwa zu `slice-008` und `slice-432`. Die Suche verträgt
mehrere Treffer, und die Meldung nennt einen davon.

**Zu F-6 — §1 Nr. 4 des Entwurfs:** „Damit ist jeder Push nach `main` über den Hook gedeckt: auf dem ersten Weg durch
den Nachweis von `make gates`, auf dem Doku-Weg durch `make docs-check-host`.“

**Zu F-7 — im Feld „Bezug“ der ADR ergänzen:**

```markdown
[ADR-0076](0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (Proposed; ihre Ausnahmen brauchen nach der Annahme
einen offenen Slice, wie sie es schon vorsieht)
```

## Antworten auf die Prüffragen

- **Exit 2:** passt. SPEC-121 Nr. 4 nennt den ungültigen Prüfaufbau als Exit 2, und `solid-check.sh` endet heute schon
  so bei leerem Feld, fremder Regel, fremder Datei und falschem Tag. Der Ablauf bleibt Exit 1 (`ARCH-NEG-06`). SPEC-178
  bis SPEC-181 betreffen nur die Schwellen und bleiben unberührt.
- **Lastenheft:** kein Widerspruch. Es nennt Angaben, ohne die keine Ausnahme gilt; die neue Regel lässt keine weitere
  Ausnahme zu.
- **Gültiger Doku-Stempel:** Die Prüfung greift trotzdem, in beiden Bauformen gemessen. Es fehlt nur der dauerhafte
  Fall (F-2). `harness/mk/` bleibt in beiden Bauformen unberührt.
- **Abschluss, Archiv, Umbenennung, parallele Zweige:** Erst geht die Zeile, dann der Plan; in dieser Reihenfolge ist
  jeder Stand grün. Archivierte Pläne bleiben als Kurzfassung unter `done/` und gelten als abgeschlossen. Ein neuer
  Titel ändert nichts, weil nur die Nummer zählt. Bringt ein Zweig die Ausnahme und ein anderer den Abschluss, wird der
  zusammengeführte Stand vor dem Push rot.
- **`make architecture-check`, Schlüsselprobe:** unverändert; die Sätze dazu in SPEC-080 bleiben stehen.
- **Referenzrichtung:** eingehalten. Der Spec-Text nennt keine ADR, keine Slice-Nummer und keine Welle; Pfade der
  Planung nennt die Spezifikation schon bei SPEC-504 und SPEC-544.
- **ADR-Form:** Alternativen, Fitness Function, Trigger und `Schärft:` sind vorhanden. `0221` ist frei, `0219` und
  `0220` liegen als Entwürfe vor. **Slice-Form:** zwei Liefer-Punkte, Ausschlüsse mit Grund; `slice-727` ist frei und
  `wave-019-pruefregeln-und-pruefwerkzeuge` passt.
- **Testabdeckung:** Zehn JDBC-Klassen (eine in `blf-archive-postgresql`, neun in `blf-persistence-postgresql`) und zwei
  Testkit-Module stimmen, ein Ablaufdatum haben sie nicht. Unbedingt sind sie nicht: Eine Klasse mit Zweig endet mit
  Exit 2; mehr als zehn Klassen oder eine über 50 Zeilen lösen eine neue Entscheidung aus.
  Gerechnet aus dem letzten Bericht: Zählten die neun Klassen der Persistenz mit, läge das Modul bei 3524 von 4209
  Zeilen, 83,7 %, also über 80 %. Zählte die eine des Archivs mit, läge es bei 301 von 404, 74,5 %, unter seiner
  Untergrenze von 80 %. Ein Weg zum Abbau der neun besteht also; der Grund der ADR, dass sie ohne Datenbank nichts zu
  prüfen haben, gilt davon unabhängig weiter.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlaut für SPEC-054, SPEC-111, SPEC-513 und Historie | geprüft, ohne Befund |
| ADR-Entwurf gegen [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) und [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) | geprüft, ohne Befund |
| `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh`, Ausnahmelisten | geprüft, ohne weiteren Befund als F-5 |
| `.githooks/pre-push`, `tools/repo/doku-weg.sh`, Stop-Hook | geprüft, ohne Befund |
| Zahlen: 0 echte Ausnahmen, 7 Beispiele, 10 Klassen, 2 Module, 2 Carveouts, 1 Beleg im Register | nachgezählt, stimmen |
| `make gates`, `make solid-fixtures`, `make stempel-probe` mit der Änderung | nicht gefahren; das leistet der Bau |
| Abdeckung | gelesen im Bericht des letzten Laufs im Hauptbaum (2026-12-24, 08:59), nicht neu gefahren |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Folge eines Eingangs nicht nachgerechnet · Tragende Stelle ohne Fall · Eingetretener
Trigger nicht bemerkt · Zwei Stellen derselben Festlegung ohne Abgleich · Randform ohne Fall · Begleittext ungenau ·
Parallele ADR nicht genannt

## Verdikt

**Merge-blockierend:** ja, bis F-1 und F-2 im Plan und F-3 in der Nutzerfrage berichtigt sind. Die Regel selbst, Exit 2
und der Doku-Weg tragen. Am Spec-Text blockiert nichts; F-4 und F-5 lassen sich mit demselben Einbau erledigen.

**Übergabe:** an den Architect als Verfasser. Nach dem Einbau genügt eine Nachschau zu F-1 bis F-3, danach kann der
Entwurf dem Nutzer vorgelegt werden. Dieser Report ersetzt keine Verifikation.

## Nachschau — 2026-12-24

**Gegenstand:** die überarbeiteten Entwürfe (Spezifikation, ADR mit der Nummer 0221, `slice-727`, Index, Roadmap),
geprüft gegen `main`, `c18092bcb`.

| Befund | Behoben | Beleg |
|---|---|---|
| F-1 | ja | `repo.mk` bleibt unverändert; der Aufruf steht in `tools/repo/d-check-gestempelt.sh`. „Zwei Fixture-Sätze“ und „Keine E2E“ stimmen damit |
| F-2 | ja | AS-9 prüft bei gültigem Stempel den grünen und den roten Ausgang; „hinter die Übernahme verschoben“ ist als Mutation genannt |
| F-3 | ja | Bestand und Nutzerfrage 2 nennen das Ziel von 75 % und sein eingetretenes Ende; Folge ist `slice-728` |
| F-4 | ja | SPEC-080 und die ADR lassen beide auch den Wechsel zu einem anderen offenen Slice zu |
| F-5 | ja | SPEC-080 verlangt, dass kein Plan mit der Kennung in `done/` liegt; AS-7 mit `E13-BEIDE` belegt es |
| F-6 | ja | §1 Nr. 4 trennt die beiden Wege des Hooks |
| F-7 | ja | [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) steht im Bezug |

**Neue Stellen:** Der Aufruf in `tools/repo/d-check-gestempelt.sh` und AS-7 bis AS-10 sind ohne Befund. AS-7 bis AS-10
nennen je Erwartung und Mutation; ihre Läufe leistet der Bau.

**Neue Befunde:**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Die Patches für Spezifikation und ADR-Index lassen sich auf `c18092bcb` nicht anwenden. Beide scheitern allein an der letzten Tabellenzeile, weil dort neue Zeilen dazugekommen sind. | Maintainability | `ausnahme-spec.patch`, Historie; `adr-0221-index.patch` | ja — `git apply --check` | Patch gegen alten Stand |
| N-2 | LOW | In SPEC-513 Anm. 6 Nr. 11 haben fünf neu umbrochene Zeilen die Einrückung des Listenpunkts verloren. Die Darstellung bleibt gleich, die Form weicht vom Rest der Liste ab. | Maintainability | `ausnahme-spec.patch` · „Ausnahmen vor den Dokumenten (SPEC-080) gehört nicht“ | nein | Einrückung verloren |

**Zu N-1:** Beide Zeilen unverändert als letzte Zeile ihrer Tabelle einsetzen, im Index nach 0220, in der Historie nach
den Einträgen von `c18092bcb`.

**Zu N-2, fertiger Wortlaut:**

```text
    der Stempel nicht lesbar, fährt sie; ihr Exit gilt unverändert. `make docs-check` übernimmt nie. Die Prüfung der
    Ausnahmen vor den Dokumenten (SPEC-080) gehört nicht zum Ergebnis, das `make docs-check-host` übernimmt; sie läuft
    jedes Mal. **Grenze:** Unbemerkt bleiben ein Werkzeug mit anderem Inhalt bei gleichem Namen, gleicher Größe und
    gleichen Zeiten, eine Änderung außerhalb der Werkzeugverzeichnisse, etwa an einer Systembibliothek, eine von git
    ignorierte Datei, die ein Dokument verlinkt oder d-check liest, und der Wegfall eines verlinkten Verzeichnisses, in
    dem keine versionierte und keine neue, nicht ignorierte Datei liegt, etwa eines leeren.
```

**Gefahren** in einem Klon von `c18092bcb`: alle vier Patches (die zwei aus N-1 von Hand zusammengeführt), ADR und beide
Pläne; d-check meldet 0 Befunde. Nicht gefahren: `make gates`, `make solid-fixtures`, `make stempel-probe`.

**Verdikt der Nachschau:** nicht blockierend. Der Entwurf kann dem Nutzer vorgelegt werden; N-1 und N-2 erledigt der
Einbau. Eine weitere Nachschau ist nicht nötig.
