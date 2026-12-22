# Review-Report: slice-576 — 2026-12-22

**Review-Art:** Plan-Review mit Review des Spezifikations-Diffs, vor dem Bau.

**Gegenstand:** Zweig `plan-stempel-selbsttests`, Diff `8315b7a00..58e0b9e4d` (Plan `b7c38f91f`, Spezifikation
`41ecb6fee`, Architect-Antworten `58e0b9e4d`).

**Skill:** `.harness/skills/reviewer.md` Version 12 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-576; `SPEC-513` Anm. 6, `SPEC-542` Anm. 10, `SPEC-545` Anm. 12, `SPEC-283` Nr. 4
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `AGENTS.md` §3.4 bis §3.8, §4; Vorgaben des Operators vom 2026-12-22 (Umsetzung; Stempel auch für `stempel-probe`)
- `repo.mk`, `tools/repo/stempel.sh`, `stempel-probe.sh`, `integration-probe.sh`, `integration-test.sh`, `gradle.sh`,
  `e2e-report-selbsttest.sh`, `e2e-report.sh`, `e2e-lauf.sh`, `e2e-report/`, `tools/harness/working-tree-hash.sh`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das Ergebnis von `stempel-probe` erreicht `make` künftig allein über `satz`, also über den Prüfling. Behandelt `satz` ein Exit 1 des Skripts als `PASS`, bleibt die Kernprobe grün, die volle Probe läuft und meldet Rot, und `satz` endet mit Exit 0 und schreibt einen Stempel. Die Zusage, die volle Probe halte Zeile 1 bis 7, trägt für Zeile 5 bis 7 nicht; auch die Stichprobe läuft über `satz`. | `SPEC-513` Anm. 6 Nr. 7 und 10; [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7; Skill „Tragende Stelle ohne Fall“ | Plan §3 „Zu 3.“ · „und die hält alles Übrige“; `spec/specification.md` · „Ohne Stempel fährt der“; `tools/repo/stempel.sh` · `case "$rc" in 0) status=PASS` | ja — Probe unten; kein heutiger Gate-Lauf | Prüfergebnis läuft durch den Prüfling |
| F-2 | LOW | Zeile 10 der Matrix verlangt einen Fall, die Datei-Tabelle nennt keinen Träger: `stempel-probe.sh` trägt nur Zeile 1 bis 9. Liegt der Fall dort, liest die Probe `e2e-report-selbsttest.sh`, das in ihrer Eingangsliste fehlt. | Skill, Plan-Review „Lieferpunkt je Teilsatz“ | Plan §3 · „Fälle der Zeilen 1 bis 9 an gestellten Sätzen“ | nein — Lesen | Fall ohne Träger |
| F-3 | LOW | Dass `make stempel-probe` die Kernprobe und `make e2e-report-selbsttest` den Abgleich vor dem Satz ruft, hält nur `repo.mk`. Fällt die Rezeptzeile weg, wird kein Lauf rot; weder Plan noch `SPEC-513` Anm. 6 Nr. 10 nennen das als Grenze. | `SPEC-513` Anm. 6 Nr. 3 und 10 | `spec/specification.md` · „Grenze: Einen Defekt, der allein außerhalb des gestellten Baums wirkt“ | nein — Lesen | Verdrahtung ohne Fall oder Grenze |
| F-4 | INFO | Antwort 1 nennt zwei ADRs, die die Targets in ihrer Fitness Function führen; [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) nennt `make e2e-report-selbsttest` ebenso. Die Begründung gilt dort gleich. | [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) | Plan §3 „Zu 1.“ | nein | Aufzählung unvollständig |
| F-5 | INFO | Liest ein Selbsttest künftig eine neue Datei, die weder in `SATZ_EINGANG` noch in der Liste der Kernprobe steht, finden beide sie nicht. §6 führt das Risiko; die Grenze in Nr. 10 nennt es nicht. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Konsequenzen | Plan §6 · „Ein nicht erfasster Eingang“ | nein | Eingangsmenge ungeprüft |

### Beleg zu F-1

Wegwerfkopie von `tools/repo/stempel.sh` mit dem geplanten Eintrag `fixtures-stempel-probe` und einer Kernprobe streng
nach `SPEC-513` Anm. 6 Nr. 10 (ohne Stempel, gleicher Eingang, je Eingang geändert, Marke). „Rote Probe“ ist ein
Stellvertreter von `stempel-probe.sh` mit Exit 1.

| Mutation von `satz` | Kernprobe | `satz` bei roter Probe |
|---|---|---|
| keine | Exit 0 | Exit 1, kein Stempel |
| Vergleich des Hashes entfernt | Exit 1 | nicht erreicht |
| `tools/repo/stempel.sh` fehlt in der Eingangsliste | Exit 1 | nicht erreicht |
| falsches Laufskript | Exit 1 | nicht erreicht |
| Exit 1 des Skripts gilt als `PASS` | **Exit 0** | **Exit 0, Stempel `PASS`; zweiter Aufruf übernimmt** |
| Exit des Skripts verworfen (`\|\| true`) | **Exit 0** | **Exit 0, Stempel `PASS`; zweiter Aufruf übernimmt** |
| `FAIL` endet mit 0 | **Exit 0** | **Exit 0, kein Stempel** |

Die heutige `stempel-probe` hat keinen Fall für einen roten Satz: Mit der ersten dieser drei Mutationen endet sie mit
322 Fällen und Exit 0. Heute käme das Rot neuer Fälle aber direkt bei `make` an, weil das Rezept das Skript selbst ruft.

## Antworten auf die Prüffragen

1. **ADR und `AGENTS.md` §3.6:** Ja, ohne Folge-ADR.
   [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) nimmt weitere Fixture-Sätze mit Eintrag
   in der Spezifikation „ohne eigene ADR“ auf, Nr. 1 ist die von §3.6 verlangte, Nr. 3 schließt keinen der drei aus.
   Ein Verbot der Selbstübernahme steht in keiner ADR. Nr. 7 verlangt ein beobachtetes `PASS`; dafür braucht der
   Fall der Selbstübernahme F-1.
2. **Eingangslisten:** vollständig. Belege unter Negativbefunde.
3. **Kernprobe:** Sie findet den fehlenden Vergleich, die unvollständige Liste und die falsche Skriptwahl (Tabelle
   oben) und ist nach Spezifikation und Plan nie gestempelt. Ein realistischer Defekt umgeht beide: F-1.
4. **Listenabgleich:** richtig geschnitten. `kopplung` läuft als eigener Aufruf vor `satz`; das Skript ohne Argument
   fährt den Rest. Eine Übernahme überspringt ihn nicht. Träger des Falls: F-2.
5. **Matrix, DoD, Messung:** prüfbar, drei Liefer-Punkte, rote Gegenproben je Satz in Zeile 5 bis 7. Es fehlt der
   defekte Mechanismus, der Rot als `PASS` wertet (F-1).
6. **Spezifikation und Harness:** kein Widerspruch, keine Verletzung der Decken-Regel, Historie-Zeile vorhanden. Die
   Zeilen in `harness/README.md` und die Sensor-Beschreibungen sind Pflicht in DoD und Datei-Tabelle.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Eingänge `fixtures-stempel-probe` | geprüft, ohne Befund: Das Skript lief in einer Kopie allein mit `stempel-probe.sh`, `stempel.sh` und `gradle.sh` mit 322 Fällen grün (26 s) |
| Eingänge `fixtures-e2e-report-selbsttest` | geprüft, ohne Befund: Das Skript lief in einer Kopie allein mit den sechs Dateien der Liste und einer leeren `laeufe.tsv` für den Abgleich grün, 60 Beispiele, 76 Mutationen (230 s) |
| Eingänge `fixtures-integration-probe` | gelesen, nicht gefahren, ohne Befund: jeder Zugriff über `$wurzel`, dazu `gradle.sh gestellt` und `build-logic/settings.gradle.kts` (`../gradle/libs.versions.toml`), steht in der Liste; JDK und `.cache-gradle/` stehen in Nr. 9 als Grenze |
| Ordnungskanten in `repo.mk` | geprüft, ohne Befund: nach `test`, vor `stempel-check`, `solid-fixtures` danach; kein Zyklus. Der leere Cache im frischen Klon steht in §6 |
| Andere Stellen derselben Festlegung | geprüft, ohne Widerspruch: Suche nach `stempel-probe`, `integration-probe`, `e2e-report-selbsttest`, `nie übernommen`, `SPEC-513` in `spec/`, `harness/`, `docs/developer/`, ADRs, `tools/`, `repo.mk` |
| Decken-Regel, Referenzrichtung | geprüft, ohne Befund: Der Diff der Spezifikation nennt keine ADR, keinen Slice, keine Welle |
| Vorgabe „auch `stempel-probe` bekommt einen Stempel“ | umgesetzt; die Prüfung wird durch sie schwächer als beschrieben, bis F-1 geschlossen ist |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Prüfergebnis läuft durch den Prüfling · Fall ohne Träger · Verdrahtung ohne Fall oder
Grenze · Aufzählung unvollständig · Eingangsmenge ungeprüft

## Verdikt

**Merge-blockierend:** ja, allein F-1. Der Plan ist noch nicht baureif; `SPEC-513` Anm. 6 Nr. 10 und Zeile 8/9 der
Matrix decken den roten Ausgang des Satzes nicht. F-2 und F-3 blockieren nicht.

**Übergabe:** F-1 geht an den Architect (Spezifikation) und den Planner (Matrix, §3); danach eine gezielte Nachschau zu
F-1. Die Finding-Klassen gehen in die Slice-Closure §7. Der Report ersetzt keine Verifikation.
