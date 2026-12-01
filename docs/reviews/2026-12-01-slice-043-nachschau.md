# Review-Report: slice-043 Nachschau — 2026-12-01

**Review-Art:** Nachschau zum Code-Review `docs/reviews/2026-12-01-slice-043.md`; geprüft sind allein die Korrekturen zu
dessen Findings und neue HIGH- oder MEDIUM-Lücken aus ihnen. Keine volle neue Runde.

**Vorbehalt:** Review auf w1, Implementer auf w2. w1 hat den ersten Report geschrieben, die Korrekturen weder gebaut
noch geplant. Frischer Blick auf den Diff; die Aussagen von w2 zu den Korrekturen sind nicht übernommen, sondern je
Befund mit eigener Probe geprüft.

**Gegenstand:** slice-043, Diff `238388c..90da1c7` gefiltert auf slice-043: `b8dbbce` (Inventar), `cf76d24`
(Gegenprobe, Kommentar, Exit-Codes), `b9a493c` (Fall der Gegenprobe), `d91f770` (Messbericht), `90da1c7` (Probe,
Herkunft); Stand `90da1c7`. Die Commits zu slice-042, slice-044, slice-047 und slice-048 im selben Bereich sind nicht
Gegenstand.

**Skill:** `.harness/skills/reviewer.md` Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01

**Eingangs-Kontext:** erster Report (F-1 bis F-11); `AGENTS.md` §3.1 und §3.7;
[MR-001](../../harness/conventions/MR-001-belege-der-adrs.md);
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); Protokolle unter
`docs/plan/adr/belege/0023/skalierung-slice-043/protokoll/`.

## Stand je Befund

| Befund | Stand | Beleg |
|---|---|---|
| F-1 HIGH (`tail` in keinem Inventar) | geschlossen | `tail` und die übrigen Werkzeuge des Skripts stehen in `tools/repo/environment-inventory.txt` (28 Pflicht-Werkzeuge). Mutation der Umgebung: `environment-check.sh` mit einem `PATH` ohne `tail` meldet `umgebung: tail · Soll: anwesend · Ist: fehlt`, Exit 1 |
| F-2 MEDIUM (Obergrenze aus p50, „3 %“) | geschlossen | Nachgerechnet aus den Protokollen: Mittel der seriellen Spanne `anteil_seriell` × Dauer / Aufträge im Hauptlauf mit Vorrat 1,090 bis 1,134 ms (Bericht: 1,09 bis 1,13), in der Nachmessung 1,039 bis 1,140 ms (1,04 bis 1,14); Kehrwert 877 bis 962 je Sekunde (Bericht: rund 880 bis 960, rund 900 im Hauptlauf). §8 nennt 4 % auf Kern 0, wie `nachmessung.txt` |
| F-3 MEDIUM (Gegenprobe verallgemeinert) | geschlossen | Die Gegenprobe verlangt je Fall den zugehörigen Befund; jeder Befund aus `Pruefung.pruefen` hat einen Fall. Eigene Probe auf `90da1c7`: `GEGENPROBE 14 von 14 richtig`. §7 nennt, dass Hauptlauf und Nachmessung mit der alten Gegenprobe liefen, und führt das Ungeprüfte auf |
| F-4 LOW (Herkunft) | geschlossen | Das `README.md` der Belege ordnet jedem Protokoll Commit, Basis auf `main` und den Unterschied des Messaufbaus zu; `cfee4c9` und `ff9f9b9` sind wie zuvor nicht erreichbar, das ist dort benannt |
| F-5 LOW (Probe ohne Protokoll) | geschlossen | `probe-nach-review.txt` und `probe-nach-review-abbruch.txt` liegen bei, Nebenlast benannt |
| F-6 LOW (Kommentar zu `laden`) | geschlossen | Der Kommentar nennt Zählung und Prüfung nach jedem Lauf, wie der Code |
| F-7 LOW (Exit-Codes) | geschlossen | Mutation mit `false` in `haupt`: Exit 2. Status 1 gelangt über `pipefail` als Exit 1 nach außen (Nachbau der Struktur). Unveränderte Probe: Exit 0 |
| F-8 LOW (Struktur-ID in Commit-Message) | offen, nicht Gegenstand der Korrektur | die fünf neuen Commit-Nachrichten nennen keine `SPEC-*` |
| F-9 INFO (Messbestand) | aufgenommen | §10 „Mandant und Messbestand“ |
| F-10, F-11 INFO | unverändert | nicht Gegenstand der Korrektur |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Der Fall „Fehler eines Workers“ prüft allein `befundeDesLaufs`, nicht das Lesen der Datei `fertig-<n>` des Replikats; der Befund `abgebrochen` hat keinen Fall, und `verworfen` ist kein Befund, obwohl §7 „keine verworfene Verarbeitung“ unter der Prüfung führt (bestand schon vor der Korrektur). Keine Aussage zur Quote hängt daran. | [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); Maintainability | `docs/plan/adr/belege/0023/messbericht-slice-043.md` · „keine verworfene Verarbeitung“ (Z. 192) | ja — Liste der Befunde in `Steuerung.messen` | Rest der Gegenprobe außerhalb der Prüfung |

Keine neue HIGH- oder MEDIUM-Lücke aus den Korrekturen.

## Proben und Sensoren

Gelaufen im Worktree dieser Nachschau auf `90da1c7`; nichts geändert außer diesem Report, Mutationen zurückgenommen.

| Befehl bzw. Probe | Exit | Maßgebliche Zeilen |
|---|---|---|
| `make environment-check-repo` | 0 | `environment-check: grün — 28/28 Pflicht-Werkzeuge tragen ihr Soll.` |
| `environment-check.sh --inventar tools/repo/environment-inventory.txt` mit `PATH` ohne `tail` | 1 | `umgebung: tail · Soll: anwesend · Ist: fehlt` |
| Kopie des Skripts mit `false` nach der Zeile `LAST` | 2 | Protokoll endet nach `LAST`, Exit 2 über die ERR-Falle |
| `make skalierungsmessung AUFTRAEGE=1000 LAEUFE=1 VARIANTEN=VORRAT` | 0 | `COMMIT 90da1c7…` ohne Vermerk eines geänderten Arbeitsbaums, beide Läufe `pruefung=OK`, `GEGENPROBE 14 von 14 richtig`, `ENDE … status=0` |
| Nachrechnung der Mittel und Obergrenzen aus `hauptlauf.txt` und `nachmessung.txt` | — | siehe F-2 oben |
| `make docs-check` mit diesem Report | 0 | `d-check: 397 Datei(en) geprüft, 0 Befund(e)` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Rest der Gegenprobe außerhalb der Prüfung

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-7 sind geschlossen, F-9 ist aufgenommen; F-8, F-10 und F-11 bleiben bei der
Closure. Ein Konflikt-Pfad ist nicht offen.
