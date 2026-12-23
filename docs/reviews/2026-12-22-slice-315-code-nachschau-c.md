# Review-Report: slice-315 — Nachschau Teil C — 2026-12-22

**Review-Art:** Code — abschließende Nachschau gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** Zweig `slice-315`, allein `b499022f0..59b733cd0` (Zweig-Stand, nicht auf `main`). Der Code steht in
`59b733cd0`, die Festlegungen und Zellen in den Commits davor. Teilbefunde aus den Nachschauen A und B desselben Tages.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Plan slice-315 (§3, Zellen L-16 bis L-18, M-1 bis M-10, W-1 bis W-6, P-1, Q-1 bis Q-5)
- `docs/reviews/2026-12-22-slice-315-code-nachschau-a.md`, `docs/reviews/2026-12-22-slice-315-code-nachschau-b.md`
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- SPEC-125 e) und g), SPEC-319 Nr. 6, SPEC-362 Nr. 5 und 6, SPEC-364 Nr. 5 und 7, SPEC-365 Nr. 2 und 3,
  SPEC-446 Nr. 3 c), je am geprüften Stand
- `AGENTS.md` §3 (Hard Rules)
- Mutationsprotokoll des Implementers; seine Aussagen sind Behauptungen, nicht Beleg

SPEC-362 Nr. 6 f) gehört nicht zu diesem Slice (Träger slice-510) und ist hier kein Befund.

---

## Ausgang je Punkt

| Punkt | Ausgang | Beleg |
|---|---|---|
| NB-1 | geschlossen | `until` wird beim Lesen des Eintrags auf Mikrosekunden gekürzt; Fall P-1 mit zweitem Anwenden |
| NB-2 | geschlossen | `replayMarks` ist an `initialize` und `check` Pflicht, `UNBOUND` entfallen |
| N-1 (Nachschau A), drei Fälle | geschlossen | L-16 (`deliveredBefore`), L-17 (`VERIFIED` an anderem Objekt), L-18 (`holdActivation` nach „besteht schon“); jeder Fall trifft seine Stelle. Rest der Klasse: NC-1 |
| N-2 (Nachschau A) | geschlossen | SPEC-362 Nr. 6 e) legt den Widerspruch bei Quellen fest, `sameMark` entspricht ihr |
| O-1 | geschlossen | SPEC-364 Nr. 7 f) legt die verglichenen Angaben fest; Vergleich vor dem Ablauf, `ENDED` ohne Wirkung |
| SPEC-362 Nr. 5, Suchwerte | erfüllt | eine Textform in `MacText`, geprüft beim Lesen je Feld; Fälle M-9 und M-10 |
| SPEC-362 Nr. 5 a), 6 b), 6 c) | erfüllt | `close` schreibt allein `ClosedMark`; `CLEAR` mit Nutzlast vor jeder Wirkung abgewiesen; `closed` vor der Nutzlast; Fälle M-5 bis M-8 |
| SPEC-362 Nr. 6 e) | erfüllt | Fälle Q-1 bis Q-5 decken Bezug, Schlüssel, Lauf, Zeitpunkt, Personen und Verknüpfung |
| SPEC-125 e) (2), g) (9) | erfüllt | Urheber vereinigt, `correlationId` des Auftrags bleibt, das Ereignis trägt die der Löschung; Fälle M-1 und M-2 |
| SPEC-365 Nr. 3 a), Lease | erfüllt | allein `leaseVersion` entscheidet; Fälle M-3 und M-4 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NC-1 | MEDIUM | Elf Mutationen des Implementers bleiben am geprüften Stand grün. Neun davon ändern Verhalten, das die Spezifikation festlegt oder die Datenhaltung schützt; der Code ist an allen neun Stellen richtig, es fehlt der Fall. Aufschlüsselung und Fälle unten. Dieselbe Klasse trugen F-3 und N-1, deshalb ist hier die ganze Liste genannt. | SPEC-365 Nr. 2 und 3, SPEC-319 Nr. 6, SPEC-362 Nr. 6 b) | `OrderProcessor.kt` · `beforeWrite`, `holdActivation`, `created`, `known`, `verdict`, `recordDelivered`; `Accounts.kt` · `verified`; `RecordSourceMarks.kt` · `applyArchived`; `RecordAccountExemptions.kt` · `markId` | ja — `make test` mit den Fällen unten | Tragende Stelle ohne Fall |
| NC-2 | LOW | Zwei neue Kommentarzeilen in `src/main` sind 121 Zeichen lang. Es sind die einzigen im Diff. | F-7 des ersten Berichts | `RecordSourceMarks.kt` · „Ein beendeter Vermerk macht ein `SET`“; `OrderProcessor.kt` · „Löschen des Quellobjekts (SPEC-365 Nr. 3 a))“ | ja — Zeilenlänge messen | Zeilenlänge |

### Zu NC-1

Für sieben der neun Stellen liegen Fälle uncommittet im Arbeitsbaum des Implementers (L-19 bis L-25). Ich habe sie
gelesen: Jeder trifft seine Mutation und prüft die festgelegte Wirkung. Ihre roten Läufe stehen aus.

| Mutation | Folge des Bruchs | Fall |
|---|---|---|
| `z-satz-stets` | ein Schreiben am bestehenden Konto legt einen Satz `AccountCreation` an | L-19 |
| `z-hold-paar` | am schon geführten Konto beginnt ein ausstehendes Aktivieren neu | L-20 |
| `z-hold-kennzeichen` | ein fremdes Konto löst ausstehendes Aktivieren aus | L-21 |
| `z-stable` | ein Objekt mit anderer `stableId` gilt als verwaltet und wird beschrieben | L-22 |
| `z-known` | ein im Ziel umbenanntes eigenes Konto wird nicht gefunden | L-23 |
| `z-verdict-kennung` | die Ausnehmung des Kontos mit der gelieferten Kennung schützt es nicht | L-24 |
| `z-geliefert-neu` | das Lesen nach der Anlage nennt das ausstehende Aktivieren nicht | L-25 |
| `z-stufe-verified` | endet der Auftrag ohne Objekt, entfällt der Nachweis einer noch unbeantworteten Anlage; taucht das Konto später auf, gilt es als fremd | fehlt, Fall unten |
| `z-qu-markid` | ein `CLEAR` mit `markId` in Großbuchstaben entfernt den Vermerk, der Abschluss steht unter der fremden Schreibweise; das `SET` gilt danach wieder | fehlt, Fall unten |
| `z-ledger-mandant` | keine: Der Speicher weist den fremden Mandanten selbst ab, der Fall verlangt `ScopeViolation` und bleibt erfüllt | keiner nötig |
| `z-satz-jeder-aufruf` | keine beobachtbare: Der zweite Aufruf derselben Anlage liest den Satz nur erneut | keiner nötig |

Fertiger Fall für `z-stufe-verified`, für `GelieferteKennungTest` mit dem dort erweiterten `insertCreation`:

```kotlin
/** @spec SPEC-365 Nr. 3 ohne Objekt in der Verifikation bleibt der Satz der Anlage */
@Test
fun `L-26 ein ohne Objekt erfüllter Auftrag lässt den Satz der Anlage bestehen`() {
    managed()
    target.users.clear()
    insertCreation(null, "eigenes")
    hold()

    worker.runOnce()

    assertEquals(OrderState.VERIFIED, orders().single().state)
    assertEquals(TypedValue.Text("eigenes"), creations().single().fields["marker"])
}
```

Fertiger Fall für `z-qu-markid`: In `SourceMarkArchiveReplayTest` steht die Schreibweise nur an einem `SET`, das auch
der Leser der Nutzlast abweist. In die Liste `invalid` gehört dazu ein `CLEAR`:

```kotlin
holdbackSet().copy(markId = UUID(0, 10).toString().uppercase(), op = MarkOp.CLEAR, payload = null),
```

Dieselbe Lücke hat `AccountExemptionArchiveStartTest`: Die Mutation `z-aus-markid` ist nur rot, weil sie beide
Prüfungen zugleich entfernt. In die Liste der ungültigen Einträge gehört dort:

```kotlin
valid.copy(markId = UUID(0, 10).toString().uppercase(), op = MarkOp.CLEAR, payload = null),
```

Die drei Fälle sind gegen den Code gelesen, nicht gefahren.

## Regelfragen ohne Schaden

Keine neue.

## Proben und Grenzen

Eigene Läufe gab es nicht: Der Rechner war mit einem fremden `make` und den Mutationen des Implementers belegt, und
keine Frage verlangte einen. Das Protokoll ist vollständig. Es nennt alle Mutationen zu L-16 bis L-18, M-1 bis M-10,
W-1 bis W-6, P-1 und Q-1 bis Q-5 rot; ich habe es gelesen, nicht nachgefahren. Grün sind allein die elf aus NC-1. Ein
`make gates` am Stand und `make docs-check` über diesen Bericht stehen aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-model`: `MacText.kt` | Länge, Alphabet und Restbits geprüft, ohne Befund |
| `open-iam-identity`: `RecordDurableMarkLedger.kt`, `RecordSourceMarks.kt`, `SourceMarkRecords.kt` | Reihenfolge, Widerspruch und Abschluss geprüft; außer NC-1 und NC-2 ohne Befund |
| `open-iam-provisioning`: `RecordAccountExemptions.kt`, `AccountExemptionArchiveReplay.kt`, `AccountExemptionCheck.kt` | Reihenfolge, Vergleich, Frist und Textform geprüft; außer NC-1 ohne Befund |
| `open-iam-provisioning`: `OrderWriter.kt`, `OrderProcessor.kt` | Herkunft, Korrelation und Lease geprüft; außer NC-1 und NC-2 ohne Befund |
| `referenzanwendung`: `IdentityArchiveStartup.kt` | geprüft, ohne Befund |
| Suppression, Wanduhr, Slice- oder ADR-Nummern in neuen Kotlin-Zeilen | gesucht, ohne Treffer |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (wiederkehrend, Liste vollständig für die gemessenen
Mutationen) · Zeilenlänge (wiederkehrend, beide Stellen genannt).

## Verdikt

**Merge-blockierend:** nein. Der Diff enthält keinen gefundenen Fehler im Verhalten. NB-1, NB-2, N-1 und O-1 sind
geschlossen. NC-1 ist eine behebbare Testlücke und gehört in diesen Slice: L-19 bis L-25 committen, L-26 und die
beiden `CLEAR`-Einträge ergänzen, die neun Mutationen erneut fahren, `z-aus-markid` je Prüfung
einzeln. Eine weitere Nachschau ist dafür nicht nötig, solange der Hauptcode unverändert bleibt.

**Übergabe:** NC-1 und NC-2 an den Implementer. DoD und Spezifikation prüft der Verifier separat.
