# Review-Report: Grenzen der Restore-Angabe — 2026-12-24

**Review-Art:** Design — Entwurf an der Spezifikation gegen Lastenheft, übrige Spezifikation und den Code, den er
beschreibt.

**Gegenstand:** `f3-spec.patch` gegen `main` `6d43d9c29` samt Begründung `f3.md`; Code gelesen auf slice-578
`5525577c4`. Anlass ist F-3 aus dem Code-Review zu slice-578.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- SPEC-222 Nr. 2 bis 5, SPEC-339 Nr. 2, SPEC-428 Nr. 4 bis 6, SPEC-432 Nr. 2 und Nr. 3, SPEC-440 Nr. 6 d)
- [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md)
- `AGENTS.md` (Hard Rules)

**Verfahren:** Patch in einem Klon angewendet, alten und neuen Text wortweise verglichen, Code gelesen. Kein Testlauf,
kein `make docs-check-host`; die Szenarien folgen aus dem Quelltext.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Entwurf sagt nicht, dass die Prüfung von n allein beim ersten Erfassen gilt. `f3.md` §3 legt sie in `RestoredChain.gap`, und `record` ruft das vor der Frage, ob die `restoreId` schon erfasst ist. Eine Wiederholung mit derselben Angabe scheitert dann, obwohl nichts mehr zu vergeben ist. | SPEC-222 Nr. 5 (bei erfasster `restoreId` kein Ereignis); SPEC-428 Nr. 6 | `f3-spec.patch` · „Ist n größer als 2^53 − 1“; `StoredAuditRecovery.kt` · „val computed = stand.gap(restore)“ | ja — Zelle E-4 unten | Fehlerregel ohne Geltungsbereich |
| F-2 | LOW | Derselbe Buchstabe (d) sagt zum strukturell beschädigten jüngsten Prüfpunkt: „Der Start gelingt“. Trägt dieser eine zu hohe `sequence`, gelten beide Sätze, mit entgegengesetztem Ergebnis. | SPEC-222 Nr. 5 (d) | `f3-spec.patch` · „Die Initialisierung scheitert mit“ | nein — Review | Ausnahme nicht als Ausnahme benannt |
| F-3 | LOW | Beim beschädigten Bestand hilft kein erneuter Versuch, der Code klingt aber nach einem Ausfall der Datenhaltung. Die geplanten Sätze der Anleitung nennen den Fall nicht. | SPEC-339 Nr. 2; Fehlertabelle, Zeile `PERSISTENCE_UNAVAILABLE` | `f3.md` · „Dazu zwei Stellen in der Betreiberanleitung“ | nein — Review | Fehler ohne Handlungshinweis |
| F-4 | LOW | Die Nutzerfrage nennt nur die Grenzen der Angabe. Dass der Start bei einer beschädigten gespeicherten Nummer mit festem Fehlercode endet, gehört ebenfalls zum Patch und fehlt. | Vollständigkeit der Vorlage | `f3.md` · „Dürfen wir unsinnige Werte sofort abweisen“ | nein — Review | Frage deckt den Patch nicht ganz |
| F-5 | INFO | „zwischen … und“ lässt offen, ob die Ränder zulässig sind. Die Testzellen und vorhandene Fälle (`Instant.EPOCH`) setzen sie als zulässig voraus. | Maintainability | `f3-spec.patch` · „liegt zwischen 0 und 1 000 000 000 000 000“ | nein — Review | Grenze ohne Einschluss |

### Szenario zu F-1

Der Restore ist erfasst, seine Schritte haben gewirkt, die Angabe wird noch übergeben. Danach wird die `sequence` des
jüngsten Prüfpunkts beschädigt und steht auf 2^53 − 1. Heute startet jede weitere Instanz: `gap` bricht erst bei
`Long.MAX_VALUE` ab, das Ergebnis ist „steht aus, Angabe weicht ab“ oder „unverändert“, und die Prüfung meldet den
Schaden. Mit der Prüfung in `gap` startet keine Instanz mehr, für keinen Mandanten, bis die Angabe entfernt ist.
Dasselbe trifft den Fall, den E-3 als gelungen verlangt: r = 2^53 − 2 ergibt n = 2^53 − 1, und schon der nächste Start
mit derselben Angabe scheitert.

### Wortlaute

**SPEC-222 Nr. 5 (d), statt des neuen Satzes (F-1, F-2):**

> Ist beim Erfassen einer neuen `restoreId` n größer als 2^53 − 1, die höchste ganze Zahl in einem Audit-Ereignis
> (SPEC-440 Nr. 6 d)), stammt das aus einem beschädigten Bestand. Abweichend vom Start mit schadhaftem Prüfpunkt oben
> scheitert die Initialisierung dann mit `PERSISTENCE_UNAVAILABLE` und `sequence` in `parameter`, bei der Kette eines
> Mandanten mit dessen `tenantId`; an diese Kette ist nichts angefügt. Bei schon erfasster `restoreId` gilt diese
> Grenze nicht: Der Start läuft weiter, und die Prüfung meldet den Schaden.

**SPEC-428 Nr. 6 (F-5):**

> `restoredAt` liegt von `1970-01-01T00:00:00Z` bis einschließlich zum Ende des Jahres 9999 in UTC. Jeder Wert in
> `lastKnownSequences` und der von `installationSequence` ist eine ganze Zahl von 0 bis einschließlich 10^15; 0 heißt,
> dass es für die Kette nie einen Prüfpunkt gab.

**Anleitung (F-3), zusätzlich zu den zwei geplanten Stellen:**

> Endet der Start mit `PERSISTENCE_UNAVAILABLE` und `sequence`, ist die gespeicherte Nummer eines Prüfpunkts
> beschädigt; der Fehler nennt den Mandanten, ohne Mandant ist es die Kette der Installation. Ein erneuter Start hilft
> nicht. Stellen Sie eine andere Sicherung wieder her.

**Nutzerfrage (F-4), im Absatz „Technik“ nach der Frage anfügen, und „Nein“ genauer:**

> Außerdem: Ist die gespeicherte Nummer selbst beschädigt und so hoch, dass keine weitere mehr möglich ist, bricht der
> Start mit einem festgelegten Fehlercode ab, der den Mandanten nennt. Er bricht auch heute ab, aber ohne Code.
>
> **Nein:** Eine negative Zahl wird weiter still übergangen. Eine viel zu große bricht den Start mit einer
> unverständlichen Meldung ab; dann kann ein Teil der Mandanten schon bearbeitet sein.

### Code und Testzellen

- `StoredAuditRecovery.record` prüft die Grenze erst im Zweig der neuen `restoreId`, vor dem Anfügen. `gap` darf bei
  schon erfasster `restoreId` nicht werfen und nicht überlaufen, auch nicht bei `Long.MAX_VALUE`.
- E-1 bis E-3 decken die Grenzen. Bei E-1 gehört ein Fall dazu, in dem allein der zweite Eintrag von
  `lastKnownSequences` ungültig ist. Es fehlt:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| E-4, `RestoreNachholenTest` | `restoreId` erfasst, Prüfpunkt vorhanden; danach r = 2^53 − 1, ebenso `Long.MAX_VALUE`; dieselbe Angabe erneut | kein Fehler, kein zweites `AUDIT_RESTORE`, kein neuer Prüfpunkt, `recordRestore` liefert `true` | Prüfung steht vor der Frage nach der erfassten `restoreId` |

- Das KDoc von `InitializationFailed` nennt `parameter` allein für die Konfiguration und `tenantId` allein für die
  Abbildungen; beides beim Bau nachziehen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Beschreibung des heutigen Verhaltens: negative Werte, 0, 2^53 − 2, 2^53 − 1, `Long.MAX_VALUE` | stimmt beim ersten Erfassen; bei schon erfasster `restoreId` wirft heute allein `Long.MAX_VALUE` (F-1) |
| Reihenfolge der Mandanten, Rückstand nach dem Fehler | stimmt: aufsteigend, Installation zuletzt; die betroffene Kette bleibt unverändert |
| Grenze 10^15 | begründet: Die aus `restoredAt` gebildete Nummer erreicht höchstens 253 402 300 799; echte Werte sind nicht betroffen |
| Grenzen von `restoredAt` | begründet: davor keine Sekundenzahl ab 0, danach keine signierbare Form (SPEC-222 Nr. 2 c)) |
| 0 gegen fehlende Angabe | stimmt: 0 ergibt n = r + 1, eine fehlende Angabe n aus `restoredAt`; der Hinweis in der Anleitung ist nötig |
| `PERSISTENCE_UNAVAILABLE` mit `sequence` | passt zu SPEC-339 Nr. 2 und SPEC-428 Nr. 4; `RestoreInitialization` reicht `InitializationFailed` unverändert durch; ein neuer Code ist nicht nötig |
| Umbruch in SPEC-428 Nr. 6 | wortweise verglichen: geändert sind allein die neuen Sätze und der Satz über den Konstruktor, alles Übrige ist gleich |
| SPEC-446 Nr. 5, SPEC-386 Nr. 6 | kein Widerspruch; Marke und Sperrreihenfolge sind nicht berührt |
| Integrationen (SPEC-432) | kein Widerspruch; die Abweisung im Konstruktor wirkt wie bei `restoreId` |
| Decken-Regel, Zeilenlänge, Historie-Zeile | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Fehlerregel ohne Geltungsbereich · Ausnahme nicht als Ausnahme benannt · Fehler ohne
Handlungshinweis · Frage deckt den Patch nicht ganz · Grenze ohne Einschluss

## Verdikt

**Blockierend:** ja, allein wegen F-1, weil der Entwurf einer bestehenden Zusage zur Wiederholung widerspricht. Mit dem
Wortlaut oben ist F-1 behoben und F-2 gleich mit; eine weitere Nachschau ist dann nicht nötig. Die Lösung selbst ist
richtig: Grenzen im Konstruktor, `PERSISTENCE_UNAVAILABLE` beim beschädigten Bestand, Bau noch in slice-578.

**Übergabe:** F-1 bis F-5 an den Verfasser des Entwurfs, die Testzelle und das KDoc an den Implementer von slice-578.
