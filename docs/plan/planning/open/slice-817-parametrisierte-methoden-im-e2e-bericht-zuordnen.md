# Slice slice-817: Parametrisierte Methoden im E2E-Bericht zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Der Bericht lässt sich an den betroffenen Methoden prüfen.

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 c) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f).

**Berührte Spec-Stellen:** `SPEC-088`, `SPEC-089`, `SPEC-121` Nr. 4, `SPEC-283` Nr. 4,
`SPEC-513` Anm. 6 Nr. 3, `SPEC-542` Anm. 10, `SPEC-545` und `ARC-040`.

**Verantwortlich:** —

**Autor:** OpenAI Codex (Planner). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

**Ziel:** `make e2e-report` ordnet die Ergebnisse parametrisierter Fälle ihrer Methode in der Fallliste zu,
auch wenn mehrere Methoden derselben Klasse gleichlautende Anzeigenamen verwenden.

**Anlass.** Im ersten [Vergleich](../../adr/belege/0241/messbericht.md) von slice-816 auf `82cbf7f2b`
meldeten beide Betriebsarten dieselben sechs Methoden als `nicht-ausgefuehrt`. Die Ereignisse belegen
alle 15 Instanzen. Für spätere Stände ist der Bestand gesondert zu erheben.

| Klasse | Methoden | Instanzen | Anzeige im JUnit-Bericht |
|---|---:|---:|---|
| `AuftragssperrfolgeDurchstichTest` | 4 | 8 | je viermal `[1] SUSPENDED` und `[2] DELETION_PENDING` |
| `AuftragssperrfolgeDurchstichTest` | 1 | 3 | LESEN, SCHREIBEN und ANTWORT mit Index |
| `ProzessEreignisVorteilDurchstichTest` | 1 | 4 | START, RECALCULATE, WAIT und COMMAND mit Index |

Der [Sensor](../../../../harness/sensors/e2e-report.md) beschreibt unter Grenze 6 die Zuordnung über
Namen. Die Klasse und der Anzeigename allein unterscheiden die vier Methoden der ersten Zeile nicht.
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) erweitert
die Liste der erwarteten Läufe. Die Zuordnung innerhalb eines Laufs bleibt hier.

**Abgrenzung**

- Die fachliche Prüfung der übrigen Befunde übernimmt
  [slice-818](slice-818-offene-szenarionachweise-aus-dem-e2e-bericht-traegern-zuordnen.md).
  Eine erkannte Methode kann ohne Szenariokennung bleiben.
- Die Testauswahl, die Gruppeneinteilung und die fachlichen Orakel bleiben bestehen. Die Lücke betrifft
  die Verbindung der vorhandenen Resultate mit der Fallliste.

## 2. Definition of Done

- [ ] **Zuordnung.** Jede registrierte Instanz der Methoden aus §1 ist mit ihrem Ergebnis genau einmal
      ihrer Methode zugeordnet. Gleiche Anzeigenamen und die Reihenfolge der Ergebnisse ändern das nicht.
      Eine fehlende Instanz verhindert den vollständigen Nachweis auch dann, wenn eine andere Instanz
      derselben Methode bestanden hat. Mehrdeutige Zuordnungen bleiben als Fehler sichtbar.
- [ ] `make gates` ist grün. Sensorbeschreibung und Index nennen die geprüfte Zuordnung und ihre Grenzen.
- [ ] Bei einem Auslöser nach `SPEC-542` Anm. 10 Nr. 7 laufen alle E2E-Targets nach Nr. 1 und 6 b)
      nacheinander am Übernahmestand. §7 belegt je Target Exit 0, Commit, Rechnerprofil, Limits,
      gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
- [ ] `make stempel-check` nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel.
      Andernfalls läuft `make integration-test` und die erzeugten Stempel werden eingecheckt
      (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 nennt den Lerneintrag, den Ausgang jedes Risikos und den Beleg im Register oder den Grund
      für den Verzicht auf einen Eintrag. Die nächste Wellen-Closure prüft Anker, Folge-Slices und Register.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/e2e-report.sh` | prüfen, bei Bedarf ändern | Zuordnung und Status je Methode |
| `referenzanwendung/src/durchstich/` und `tools/repo/e2e-lauf.sh` | prüfen, bei Bedarf ändern | Herkunft der Methodenkennung in den frischen Ergebnissen |
| `tools/repo/e2e-report/beispiele.sh` und `tools/repo/e2e-report-selbsttest.sh` | ändern | Gestellte Läufe und Gegenproben zu §2 |
| `harness/README.md` und `harness/sensors/e2e-report.md` | ändern | Verhalten des Berichts und Grenzen der Zuordnung |

**Prüffälle.** Für eine Methode ohne Parameter, eine mit mehreren Instanzen und verschiedene Methoden
mit gleichem Anzeigenamen stehen die Fallliste und die Registrierung je Instanz vor dem Ergebnisabgleich
fest. Die Registrierung liefert das Soll der Instanzen unabhängig von den JUnit-Zeilen.

| Satz | Teststufe und Erwartung | Rote Gegenprobe |
|---|---|---|
| Fall und Methode | `make e2e-report-selbsttest` mit eigener Szenariokennung je Methode und vertauschter Reihenfolge | Zuordnung allein über Klasse und Anzeigename oder Reihenfolge |
| Ergebnis | Derselbe Selbsttest mit einer abweichenden Instanz. Nur die betroffene Methode trägt das schlechtere Ergebnis | Fehler einer anderen Methode zuschlagen oder durch PASS verdecken |
| Fehlende Methode | Derselbe Selbsttest mit fehlender Methode und mit mehrdeutigem Ergebnis | Eine gleichnamige Instanz belegt beide Methoden |
| Fehlende Instanz | Der Selbsttest entfernt allein das Ergebnis A[2] bei erhaltener Registrierung. A[1] und beide Instanzen von B bestehen. A[2] und B[2] haben denselben Anzeigenamen. A fehlt ein Nachweis, B bleibt vollständig | Ein PASS pro Methode oder das gleichnamige Ergebnis von B genügt für A |
| Gleiche Anzahl | Im selben Gegenfall das Ergebnis A[1] doppelt liefern. Der Nachweis für A[2] fehlt weiterhin | Die Gesamtzahl genügt trotz doppelter Instanz |
| Anzeigen aus §1 | Der Selbsttest stellt alle drei Zeilen aus §1 mit den dortigen Häufigkeiten nach. Die Zuordnung wird je Instanz mit dem Soll verglichen | Nur die Gesamtzahl vergleichen |

**Lauf am Bestand.** Ein Diff allein an den Berichtsskripten löst nach `SPEC-542` Anm. 10 Nr. 7 und
`SPEC-513` Anm. 6 Nr. 3 keine E2E aus. Ohne Auslöser belegen die gestellten Läufe des Selbsttests die
Zuordnung. Für slice-818 gilt dann der nächste reguläre Bericht am Bestand mit der Korrektur.

Bei einem Auslöser nach §2 laufen `make spec-abdeckung`, die E2E-Targets und anschließend
`make e2e-report` auf demselben sauberen `HEAD`. Fallliste, Laufnachweise und Ergebnisse gehören
zu diesem Commit. Die tatsächliche Zuordnung wird je Methode gegen die Registrierung geprüft.
Ein früherer Lauf eines anderen Commits kann diesen Bericht nicht liefern.

Die Satztabelle vor dem Bau folgt dem auf dem aktuellen Stand gewählten Weg der Methodenkennung.
Der Bericht weist offene fachliche Befunde weiterhin aus.

## 4. Trigger

**Start** (`next` → `in-progress`). Die Fallliste und die Ergebnisse von slice-816 sind zugänglich.
Kein laufender Slice bearbeitet dieselbe Zuordnung oder die Übergabe der Ergebnisse.

- `in-progress` → `next`, wenn neben der Zuordnung ein eigenständiger Umbau des Runners nötig wird.
- `in-progress` → `open`, wenn die Zuordnung eine noch ausstehende Festlegung des Berichtvertrags erfordert.

## 5. Closure-Trigger

Die Gegenproben des Selbsttests aus §3 liegen vor. Bei einem E2E-Auslöser liegt zusätzlich
der Vergleich am Bestand vor.
Review und Verifikation bestätigen §2. §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Gleichlautende Anzeigen können eine fehlende Methode verdecken. Der Gegenfall entfernt eine Methode
  bei erhaltener Anzeige der anderen.
- Das Ergebnis des Make-Aufrufs allein trennt einen Abbruch und einen geschriebenen Bericht mit Befunden
  nicht. Die Auswertung nennt den Ausgang des Skripts und die entstandenen Berichte.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Sub-Area.** Der E2E-Bericht hat eine eigene Zuordnungsregel, einen prüfbaren Bestand an Laufberichten
und eigene Skripte unter `tools/repo/e2e-report/`.

**Register.** Auf dem Stand der [Sichtung](../observations/README.md) vor der Closure von slice-816
führen `BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle`,
`BEO-ALL/soll-menge-groeber-als-ihre-festlegung` und
`BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make` jeweils einen Beleg. §3 und §6 greifen sie auf.

Alle berührten Sub-Areas GF nach den [Konventionen](../../../../harness/conventions.md).
