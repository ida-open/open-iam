# Review-Report: Start von `make e2e-embedded` über den Budget-Runner in den Rollen — Nachschau — 2026-12-31

**Review-Art:** Gezielte Nachschau im Code-Review (reine Dokumentation) zu F-1 bis F-3 des ersten Berichts
(`2026-12-31-e2e-runner-in-rollen-review`) und zu den dabei geänderten Sätzen.

**Gegenstand:** Commit `f1753491e` auf Zweig `e2e-runner-in-rollen`, Vorgänger `d8251529b`

**Skill:** `.harness/skills/reviewer.md`, Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Er nennt Kennungen statt Adressen; ein
> Zitat aus dem geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** der erste Bericht, `docs/plan/adr/belege/0241/embedded.py`, `tools/repo/durchstich.sh`,
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).

---

## Findings

| Befund des ersten Berichts | Ausgang |
|---|---|
| F-1 MEDIUM · Zeitgrenze umfasst Wartezeit | Behoben. Bei 18000 s bleiben nach 12600 s Wartezeit noch die vollen 5400 s des Targets. Die Anleitung nennt die stille Wartezeit und Exit 124; Planner und Implementer-Workflow trennen ihn vom roten Lauf. |
| F-2 INFO · Ausgabewert ohne Erklärung | Behoben. Die Zuordnung der vier Gründe stimmt mit `book()` überein. |
| F-3 INFO · Ausnahme nicht an der Grundregel genannt | Behoben. |

Neue Befunde, keiner blockiert:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | LOW | Läuft die innere Grenze von 5400 s ab, endet der Aufruf mit Exit 1, das Protokoll enthält aber `Prozesszeit_s … Exit 124`. Nur der Planner-Text sagt „Exit 124 des Aufrufs“. Wer den Wert aus dem Protokoll liest, wiederholt ein hängendes Target, statt es als gescheitert zu behandeln. | Maintainability | `docs/developer/bauen-und-testen.md` · „Exit 124 meldet den Ablauf dieser Grenze“; `.claude/commands/implement-slice.md` · „Bei Exit 124 den Lauf“ | ja — Probe unten, kein Gate | Gleicher Wert mit zwei Bedeutungen |
| F-5 | INFO | Dauert der Abbau nach Ablauf der äußeren Grenze länger als 60 s, beendet `-k 60s` den Runner hart, und `timeout` meldet 137 statt 124. Die Reservierung kann dann stehen bleiben. Der Text nennt diesen Ausgang nicht. Aus dem Verhalten von GNU timeout hergeleitet, nicht geprobt. | Maintainability | `docs/developer/bauen-und-testen.md` · „timeout -k 60s 18000 python3“ | nein | Randform eines Ausgangs nicht genannt |
| F-6 | INFO | Läuft die äußere Grenze während des Targets ab, kann das Protokoll schon einen gescheiterten Fall zeigen. Exit 124 belegt ihn nicht, widerlegt ihn aber auch nicht. Der Text verlangt allein die Wiederholung. Das setzt mehr als 12600 s Wartezeit voraus. | Maintainability | `docs/developer/bauen-und-testen.md` · „den Slice nicht an den Implementer zurückgeben“ | nein | Randform eines Ausgangs nicht genannt |

**Probe.** Klon des Commits mit eigener Ablage, `make e2e-embedded` durch `sleep 300` ersetzt, kein E2E-Lauf. Die echte
Ablage `adr239-host` blieb unverändert.

| Fall | Exit des Aufrufs | Beobachtung |
|---|---|---|
| Äußere Grenze (8 s) bei laufendem Target, sechsmal | 124 | Zeile `Profil` vorhanden, Target beendet, Reservierung entfernt |
| Äußere Grenze beim Warten (erster Bericht) | 124 | keine Ausgabe |
| Innere Grenze (5 statt 5400 s) | 1 | Protokoll nennt `Prozesszeit_s 5.02 Exit 124`, danach `RuntimeError` |

Die Aussage zu Exit 124 stimmt damit auch bei laufendem Target, und der Exit des Aufrufs trennt beide Grenzen richtig.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zeile `Profil` als Merkmal für „begonnen“ | geprüft, ohne Befund: Der Runner schreibt sie sofort nach der Reservierung und vor dem Start des Targets |
| Planner, „kein roter Lauf im Sinn des vorigen Absatzes“ | geprüft, ohne Befund: Der Slice bleibt ohne Beleg, die Closure bleibt nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2 offen. Die Wiederholung ist ein neuer vollständiger Lauf, kein automatischer Ersatz nach [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 4 |
| Verifier, Ausnahme „nach dem nächsten Absatz“ | geprüft, ohne Befund: Der Verweis trifft den Absatz |
| `qualify` mit „derselben Zeitgrenze“ | geprüft, ohne Befund: weiterhin 18000 s |
| Reste der alten Grenze 6000 in Rollen, Workflows, `harness/` und Entwicklerdoku | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Gleicher Wert mit zwei Bedeutungen · Randform eines Ausgangs nicht genannt

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind behoben. F-4 bis F-6 gehen an den Verfasser.
