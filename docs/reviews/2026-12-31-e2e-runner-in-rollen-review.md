# Review-Report: Start von `make e2e-embedded` über den Budget-Runner in den Rollen — 2026-12-31

**Review-Art:** Code (reine Dokumentation) gegen Entscheidungen, Konventionen und den Code des Runners.

**Gegenstand:** `main...e2e-runner-in-rollen`, Commit `70ec45a04` auf Basis `a28437292`

**Skill:** `.harness/skills/reviewer.md`, Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Er nennt Kennungen statt Adressen; ein
> Zitat aus dem geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Auftrag: Die Rollen starten `make e2e-embedded` über den Runner statt direkt. Einen Slice-Plan gibt es nicht.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md)
- SPEC-542 Anm. 10 Nr. 1, 6 und 7; [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
- `docs/plan/adr/belege/0241/embedded.py` und `messbericht.md`, `docs/plan/adr/belege/0239/budget.py`
- `AGENTS.md` (Hard Rules)
- Nicht Gegenstand laut Auftrag: Freigaberegel und Speichergrenzen (eigener Slice)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Grenze von 6000 s umfasst auch das Warten auf den Platz. Der Runner begrenzt das Warten nicht und gibt dabei nichts aus. Nach rund 55 bis 64 Minuten Wartezeit reicht der Rest für einen seriellen Lauf nicht mehr. Der Abbruch endet mit Exit 124 und löscht zusätzlich die Freigabe `embedded.proof`. Kein geänderter Text nennt das oder trennt es von einem roten Lauf. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Nr. 2 und 5, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 1 | `docs/developer/bauen-und-testen.md` · „timeout -k 60s 6000 python3“; `.claude/commands/implement-slice.md` · „Speicherdeckel und Zeitgrenze stehen im“ | ja — Probe unten, kein Gate | Zeitgrenze umfasst Wartezeit |
| F-2 | INFO | Die Rollen verlangen die Betriebsart (eine oder zwei Gruppen). Die Zeile `Profil` nennt sie nicht wörtlich; sie folgt aus Grund und Limits. `Freigabe` steht für zwei Gruppen, `RAM`, `keine Freigabe` und `Kontrolle` für eine. Die Anleitung führt diese Zuordnung nicht. | Maintainability | `docs/developer/bauen-und-testen.md` · „Die Ausgabezeile `Profil` nennt den Grund“ | nein | Ausgabewert ohne Erklärung |
| F-3 | INFO | Der bestehende Absatz sagt ohne Einschränkung, die Verifikation verlange von den E2E-Targets keinen Beleg. Der neue Absatz verlangt einen für den Lauf vor dem Review. Er ist als Sonderfall erkennbar und in der Sache gedeckt (Negativbefunde). | [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 3 | `.claude/agents/verifier.md` · „nicht und verlangt keinen Beleg von ihnen“ | nein | Ausnahme nicht an der Grundregel genannt |

**Failure-Szenario zu F-1.** Ein Abschlusslauf wartet 65 Minuten auf fremde Läufe und startet dann seriell. Der
serielle Lauf braucht laut Messbericht 2.155 bis 2.687 s. `timeout` beendet ihn kurz vor dem Ende. Die Rolle sieht
einen Exit ungleich 0. Nach der Planner-Regel geht der Slice an den Implementer zurück, obwohl kein Test rot war.
Danach laufen alle Aufrufe am Rechner mit einer Gruppe, bis jemand `qualify` erneut fährt. Der Messbericht nennt
Wartezeiten von 2.170, 4.000 und 4.283 s; sie stammen aus Qualifikationen mit 18000 s Zeitgrenze.

**Probe zu F-1.** Klon des Commits, eigenes `XDG_RUNTIME_DIR` mit fremder Reservierung und einer Platzhalterdatei als
Freigabe, dokumentierter Aufruf mit 10 statt 6000 Sekunden: keine Ausgabe, Exit 124, `embedded.proof` gelöscht. Es
startete kein E2E-Lauf. Die echte Ablage `adr239-host` blieb unverändert. Die Ursache ist `run()`: Es löscht die
Freigabe bei jeder Ausnahme aus `execute()`, und `execute()` enthält das Warten in `book()`.

Der Wert 6000 stand schon vor diesem Diff in der Anleitung. Der Diff macht ihn für alle Rollen verbindlich.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Modi, `--closure`, Rückfall, Ausgabe gegen `embedded.py` | geprüft, ohne Befund: `auto` ist die Voreinstellung; `--closure` meldet den Lauf als wartend an und geht Vorläufen vor; ohne Freigabe oder RAM für zwei läuft eine Gruppe; `Profil` nennt Grund, Limits und Wartezeit |
| „Der direkte Aufruf läuft immer seriell“ | geprüft, ohne Befund: `durchstich.sh` teilt nur mit `OPENIAM_EMBEDDED_SLOT`, den allein der Runner setzt |
| Laufnachweis für `make e2e-report` | geprüft, ohne Befund: Der Runner ergänzt `exit 0` nach seiner Abschlussprüfung |
| Beschränkung der Verifier-Regel auf den Lauf vor dem Review | geprüft, ohne Befund: [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 3 regelt die Läufe der Closure. Der Vorlauf ist ein DoD-Punkt mit Bericht des Implementers (SPEC-542 Anm. 10 Nr. 6 b)). Die Verifikation liest ihn und fährt nichts |
| [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) | geprüft, ohne Befund: Die Anrechnung ist nicht gebaut; bis dahin fährt die Closure beide Targets selbst, wie der Text es vorgibt |
| `.claude/agents/`, `.claude/commands/`, `.harness/skills/`, `AGENTS.md`, `harness/` | geprüft, ohne Befund: keine verbliebene Vorgabe eines direkten Abschluss- oder Vorlaufs. Die Rollen sind untereinander gleich: Closure und Welle mit `--closure`, Vorlauf ohne |
| Pläne in `in-progress/`, Stichprobe in `open/` | geprüft, ohne Befund: Sie nennen das Target und keinen Startweg; der Startweg folgt aus den Rollen |
| `wave-016`, „nacheinander“ statt „seriell“ | geprüft, ohne Befund: entspricht SPEC-542 Anm. 10 Nr. 6 b) |
| Startbarkeit allein aus Rollendatei und Verweis | geprüft, ohne Befund außer F-1: Die Verweise führen zum vollständigen Aufruf mit Arbeitsverzeichnis, 256M und 100 % CPU. Genau diese Limits verlangt der Runner |
| Frischer Klon der Welle | geprüft, ohne Befund: `.cache-gradle/` für die Sperrdatei entsteht mit der Werkzeugbindung, die auch der direkte Aufruf braucht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zeitgrenze umfasst Wartezeit · Ausgabewert ohne Erklärung · Ausnahme nicht an der
Grundregel genannt

## Verdikt

**Merge-blockierend:** ja, allein wegen F-1. F-2 und F-3 blockieren nicht.

**Übergabe:** Findings gehen an den Verfasser der Änderung. Dieser Report ist ein Lauf-Beleg und ersetzt keine
Verifikation.
