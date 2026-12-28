# Review-Report: Nachschau slice-279 — 2026-12-28

**Review-Art:** Code

**Gegenstand:** slice-279, `534f45e8f..9f621e2e3`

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

- Erstbericht slice-279 vom 2026-12-28, Plan §3 G1–G14, R1 und R2, `AGENTS.md` §3.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- Statische Nachschau im eigenen Arbeitsbaum. Die Nachprüfung umfasst `51d0ce71d` und die Fristprobe in `bce9d7aa9`.
  Gesucht nach `replay`, `CommandReplay`, `expiresAt`, `PseudonymKeyState`, `REIDENTIFICATION` und `attribute.read`.
  Gelesen dazu `SPEC-239` Nr. 3 bis 5, `SPEC-237` Nr. 5, `SPEC-443` Nr. 4 und `SPEC-484` Nr. 1.

## Findings

| ID | Ergebnis | Beleg |
|---|---|---|
| F-1 | geschlossen | `GrantSession.command` übergibt die gespeicherten Fragen an `GrantRights.replay`, das bei gelöschtem Objekt die Typebene wählt. `GrantTransactions.rollbackReplay` trägt die erneute Entscheidung mit `Rechecked` aus der zurückgerollten Transaktion. `GrantWorkflowTest` vergleicht die Commitzahl nach beiden Treffern und prüft die gespeicherten Fragen. |
| F-2 | geschlossen | Der Fall zur einmaligen Antwort prüft Phasenfolge, Zweck, Attributliste und Objektbezug neben den Ergebnissen und der Kennung. |
| F-3 | geschlossen | Die getrennten Stichtage für Lesen, Entscheiden und Ausführen treffen beide offenen Zustände. Die letzte Probe ruft execute bei genau einer Stunde auf REQUESTED vor der ersten Lesung auf und liest nach Rückstellung EXPIRED. |
| F-4 | geschlossen | Die Schlüsselproben trennen erfasste und vom Anbieter gemeldete Sperren, ruhende und vernichtete Schlüssel sowie Verlust nach vorübergehendem Ausfall. Die Anforderung eines stabilen Attributs allein und neben dem Token scheitert. |
| F-5 | geschlossen | Die Löschprobe verweigert am Typ erst die Entscheidung, danach das Lesen des Attributs bei der Ausführung. Der PostgreSQL-Fall bindet einen gesonderten inaktiven Entscheider. |
| F-6 | geschlossen | Das Store-Doppel beobachtet die geschriebenen Ergebnisse und deren Anzahl. Die Standardkanäle sind während beider Ausführungen auf die Marker geprüft. Die Aussage über Ausgaben betrifft diese Kanäle. |
| F-7 | geschlossen | Die geänderten Hauptquellen halten die 120-Zeichen-Grenze auf `9f621e2e3` ein. Die Aufteilung von `question.copy` behält den Attributbezug. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security/src/main` · Rechtesatz und Transaktionsausgang | Geprüft, ohne weiteren Fachbefund. |
| `blf/core/blf-security/src/test` · Schlüsselzustände | Geprüft, ohne Befund. |
| `referenzanwendung/src/test` und `referenzanwendung/src/durchstich` · geänderte Falltrennung | Geprüft, ohne Befund. |
| `blf/adapters/driven/blf-persistence-postgresql` · Modultabellenprüfung | Geprüft, ohne Befund am Nachweis. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier nach Übergabe der Laufbelege durch den Implementer. Eigene Builds entfielen.
