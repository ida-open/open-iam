# Review-Report: slice-796 — 2026-12-28

**Review-Art:** Nachschau
**Gegenstand:** slice-796, Testaufbau bis `e2c5e3f0a`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-28

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
- `AGENTS.md` §3, `ARC-019`, `ARC-034`, slice-304 zur Portbindung und slice-303 zur Aktionswirkung.
- [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md) und
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).
- Vorbefunde aus slice-615, slice-290, slice-614, slice-772 und slice-785 zu Orakeln und Aussagegrenzen.

Ergänzende statische Prüfung der Testeinrichtung nach der ersten Nachschau. Gelesen wurden die SQL-Beobachtung,
die Rechte der Basiskomposition und die Pakete vor der Graphabfrage. Suchausdrücke waren `schema.read`,
`rulepackage.activate`, `DECIDE`, `SET_CALCULATED_ATTRIBUTE` und `analyzeDependencies`. Maßgeblich sind `SPEC-300`
Nr. 3 d), `SPEC-456` Nr. 7 und `REG-E2E-017`. Eigene Builds und Testläufe entfallen bei der statischen Prüfung.

## Findings

Keine offenen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich` · Komposition | Geprüft, ohne Befund. Allein der Aufbau der Abhängigkeitsanalyse wählt für die Paketfreigabe die Lesekomposition. Die Standardrechte tragen Übergabe und Aktivierung. Die Abfrage hat zusätzlich das mandantenweite Leserecht. |
| `referenzanwendung/src/durchstich` · Beobachtung | Geprüft, ohne Befund. Der SQL-Mitschnitt umfasst den aufrufenden Faden. Die Abfrage läuft synchron. Sperrmodus und Rückruf hängen weiterhin an der vorbereiteten Anweisung. F-1 und F-2 bleiben geschlossen. |
| `referenzanwendung/src/durchstich` · Auswahl | Geprüft, ohne Befund am Zielstand. Je Mandant schreibt allein z die Zusammenfassung. Das zweite Paket liefert je eine unbedingte Entscheidung. Die Lesewege von Ablehnung und Entscheidung in z bleiben unterscheidbar. F-3 bleibt geschlossen. |

Die Vorprüfung des Integritätsfalls erwartet nach der Korrektur den ersten Abruf mit vier Regeln.
Eine Regel aus Paket a und drei Regeln aus Paket z bilden die Summe. Erst anschließend ändert der Aufbau den
gespeicherten Inhalt von z und ruft dieselbe Abfrage erneut auf. Die im Zwischenstand fehlerhafte Zusicherung
ist am geprüften Stand ersetzt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier für die Laufbelege.
