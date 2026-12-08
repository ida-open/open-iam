# Review-Report: slice-193, Code — 2026-12-08

**Review-Art:** Code, gegen Plan und Konventionen.

**Gegenstand:** `5cef02d0..af00537a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-193` §§1–3 und §8. Vorbefunde aus `slice-163`, `slice-182`, `slice-192`, `slice-215` sowie der
  Spezifikationsprüfung für G-163-2.
- [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-382` Nr. 1 b) und k), `SPEC-385` Nr. 6 und 10, `SPEC-387` Nr. 7 c) und Nr. 11,
  `SPEC-441` Nr. 2, `SPEC-087`, `ARC-082` bis `ARC-084`.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) und
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), `AGENTS.md` §§3 und 6.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Abweisung eines Aufrufs ohne aktuellen Schlüssel wird als gewöhnlicher Ausfall eingestuft. Der eingebaute Mutant, bei dem eine erreichbare Verwahrung statt der verlangten Ausnahme einen `Error` wirft, erzeugt `ERROR`, obwohl dieser Nichtausfall ein fachliches Orakel hat. | `SPEC-087` (Abweisung einer unbekannten Referenz/fremden Schlüssels und Grenze auf bezeichnete Ausfallaufrufe), `SPEC-387` Nr. 7 c), `slice-193` §2 | `CursorKeyContract.kt` · `attemptWithException(what, includeErrorMessage = false)` in `readsStayInTheTenant`, `PolicyViolationTest.kt` · `KEY_ERROR_WHEN_MISSING` | ja, `make test` zeigt das Urteil des bereits eingebauten Mutanten | Fachliche Abweisung als Infrastrukturfehler |
| F-2 | MEDIUM | Die beiden DENY-Antworten können denselben fremden Modellstand enthalten und die neue Gleichheitsprüfung bestehen. Die Gegenprobe ändert nur eine Antwort. Für den Driven Port ist die Herkunft eines in beiden Antworten gleichen Modells weder beobachtet noch als Grenze seiner Fixture gekennzeichnet. | `SPEC-382` Nr. 1 k), [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), Reviewer-Skill „Tragende Stelle ohne Fall“ | `PolicyIsolationCases.kt` · `expectSameDenials`, `PolicyContract.kt` · `interface PolicyDeterminations` | nein, statische Orakellesung. Ein Mutant mit derselben fremden Referenz in beiden Antworten würde bestehen. | Modellherkunft durch Gleichheit unbelegt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` | Die drei Änderungen betreffen KDoc. Die öffentlichen Signaturen und Felder bleiben erhalten. |
| `blf/testing/blf-testing/src/main`, Lesestörung | Die geöffnete Sicht liefert vor Injektion das vorbereitete Objekt. Der Fall beobachtet erst dann den Fehler bei `find`. Der Policy-Fall verlangt davor ALLOW für dieselbe Anfrage, während Transaktionsfehler und expliziter `Error` über die Instanzgleichheit geprüft werden. Die optionale Ausfallsteuerung erhält die vorhandenen Konstruktoren. |
| `blf/testing/blf-testing/src/test`, Lesestörung und Mandantenantwort | Die drei Ausnahmen an der Policy-Lesegrenze haben getrennte Mutanten. Der Mutant für die nicht lesbare Sicht liefert am betroffenen Adapteraufruf `null`. Unterschiede der Felder `code` und `model` in den zwei DENY-Antworten sind im Katalog getrennt. |
| `blf/testing/blf-testing/src/main`, Schlüsselanbieter | Rotation sowie unbekannte und fremde Kennung decken vorhandene, getrennte `byId`-Orakel ab. Fehlender aktueller Schlüssel wird wiederholt angefragt, der diagnostische Test erkennt die gespeicherten Testmuster in Byte-Array-, Hex- und Base64-Darstellung. |
| Berechtigungsabfragen, Grenze des Aufbaus | `PolicyQueryFixture` konfiguriert keinen `CursorKeyProvider`. `PolicyQueryListings.nextCursor` erzeugt einen Index. Der fehlende Signierschlüssel für eine begonnene Seite ist deshalb in diesem Aufbau unbeobachtbar. Die Modellreferenz der Driving-Abfragen wird separat mit gesetzten Ständen in A und B und ohne Stand in C geprüft. |
| `harness/README.md` und Git-Diff | Die Sensorzeile hält den Scope des Vertragslaufs nach. `git diff --check` meldet keine Befunde. |

**Außerhalb des geprüften Diffs:** Die ausgelieferte Policy-Abfrage mit produktiver Cursor-Kodierung gehört zu
`wave-004-kern`. Dort ist die fehlende Beobachtung eines Ausgangsschlüssels zu tragen. Der vorhandene
`DefaultAuthorizationStep` fängt an den beiden Adaptergrenzen breit `RuntimeException`. Die neu präzisierte
Weitergabe von `TransactionFailed` und `ScopeViolation` am echten Schritt gehört mit `slice-160` in
`wave-003-persistenz`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fachliche Abweisung als Infrastrukturfehler · Modellherkunft durch Gleichheit
unbelegt.

## Verdikt

**Merge-blockierend:** ja. Zwei MEDIUM-Befunde.

**Übergabe:** Der Bericht geht an Implementer und Planung. Der Lauf war statisch. Die Verifikation der DoD und des
integrierten Gate-Laufs liegt beim Verifier.
