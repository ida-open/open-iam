# Review-Report: slice-237, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-6.

**Gegenstand:** `slice-237`, Stand `430d11b71b5d5ec9e34b094c183c2f9042ff41f7`, Basis `4f14cc13`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-237` §3, F-1 bis F-6 der Erstprüfung und `slice-187` §1 und §2.
- [SPEC-123, SPEC-239, SPEC-241, SPEC-341, SPEC-349, SPEC-382, SPEC-388 und SPEC-501](../../spec/specification.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. Die technischen Phasen verlangen jeweils ihren vorgesehenen Systemakteur. Die beiden Gegenproben ändern allein den Akteur. Jede technische Phase weist eine Freigabekennung ab, während die fachliche Phase sie weiterhin trägt. Die vorhandene Bedingung zu Ergebnis und Objektzahl der Migration bleibt erhalten. |
| F-2 | Erledigt. Der gültige Kontextabweisungsentwurf nennt einen Principal. Die Negativprobe ändert allein den Aussteller zu `system`. Die Vorprüfung des Writers erhält nach der Korrektur wieder einen zulässigen Entwurf dieser Gruppe. |
| F-3 | Erledigt. Erfolgreicher Start und Abschluss verlangen einen fachlichen Akteur. Eine Abweisung eines Systemaufrufs kann weiterhin erfasst werden. Getrennte Gegenproben verändern nur die jeweilige Anzahl. Ein Abschluss mit `NOT_FOUND` und null entfernten Referenzen ist zulässig. |
| F-4 | Erledigt. Zuordnung, Bootstrap und Pseudonymisierungslauf weisen `VERIFIED` getrennt ab. Der Lauf weist auch `PERMANENT_FAILURE`, `DISCARDED` und eine erfasste Abweisung ohne Grund ab. Die Wiederaufnahme und die Abweisung mit oder ohne Fortschrittsgruppe sind darstellbar. Für das Laufende bleiben `EXECUTED` und `QUARANTINED` darstellbar. Die Festlegung des genauen Ergebnisses und der Fehlerkennung in Quarantäne ist in `slice-187` eingetragen. Das separate Migrationsereignis bleibt bei `EXECUTED`. |
| F-5 und F-6 | Erledigt. Die Quellenkennung ist als UUID typisiert und in einem gefüllten Entwurf beobachtet. Ein sonst gültiger `AUDIT_RESTORE` wird beim Hinzufügen von `rightsChange` abgewiesen. |
| Bestand und Writer | Die Konstruktoren und die Hash-Vorprüfung sind von der Korrektur unberührt. Die Sicherheitsprobe führt weiter jede Feldgruppe separat direkt zum Hash und als zweiten Eintrag eines Stapels zu `append`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-6 sind erledigt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
