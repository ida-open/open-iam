# Verifikations-Report: slice-280 — Schlüsselbestand abgleichen und Läufe anlegen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-280`, Zweig `slice-280`, Stand `ce156307d`, Diff gegen `main` ab `f91eb3fed`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-280` §1 bis §8, Teilreview vom 2026-12-24, Code-Review vom 2026-12-25
- Mutationslisten und -ergebnisse des Implementers, Gate-Protokoll, Protokoll und Laufnachweis von `make e2e-embedded`
- SPEC-236 Nr. 3 bis 7, SPEC-241 Nr. 2, SPEC-486 Nr. 1, SPEC-495, `PSEUDO-E2E-015`, SPEC-542 Anm. 10 Nr. 5 bis 7
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Prüfung des aktiven Schlüssels (A9), Siegelzeile (A4, A5, A13): sicherheitskritisch.** Sonst entstehen neue Werte
  unter einem widerrufenen oder kompromittierten Schlüssel.
- **Erfassung je Mandant, genau einmal, in einer Transaktion (A1 bis A6, A12, A17): sicherheitskritisch.** Ein nicht
  erfasster Widerruf fehlt im Audit, und seine Läufe fehlen.
- **Worker und Abstand (A7, A14, A16): korrektheitskritisch.** Ohne Abgleich bleibt die Siegelzeile beim alten
  Schlüssel, und nach dem Wechsel scheitert jedes Ablegen rückführbarer Werte.
- **Migration (A15): korrektheitskritisch.** Der erfasste Bestand darf nicht verloren gehen.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Abgleich | erfüllt | A1, A2, A4 bis A6, A8, A10 bis A13, A17 grün; Code gegen SPEC-236 Nr. 4 und Nr. 7 d) gelesen |
| Läufe | erfüllt | A3, A5, A12, A14, A15 grün; Felder und Anlässe nach SPEC-241 Nr. 2 a) |
| Komposition | erfüllt | A7, A9, A16 grün, A9 und A16 mit eigenen Fällen gegen PostgreSQL; zur Anleitung V-2 |
| Jede Zelle in ihrer Stufe, rot unter ihrer Mutation; Satztabelle | nicht ganz erfüllt | Jede Zelle hat ihren Fall in der genannten Stufe. Drei Mutationen zu A9 und A16 sind allein auf Unit-Stufe rot belegt (V-3). Die Satztabelle stimmt |
| `@spec` und Matrix | erfüllt auf `ce156307d` | nach dem Einmischen von `main` neu zu erzeugen |
| SPEC-495 mit Fall | erfüllt | zwei Unit- und drei E2E-Fälle; steht nicht mehr unter „Ohne Nachweis“ |
| Regel zum Vernichten in der Anleitung | erfüllt | ohne Baustand, mit Ausnahme beim Löschen des Mandanten |
| Signaturstand | erfüllt | Diff ist allein `PSEUDONYMIZATION_CONFIGURATION_INVALID`; Prüfung im Gate-Lauf |
| `make e2e-embedded` vor dem Review | erfüllt | Lauf auf dem Stand des Reviews, `69bfb73bd` |
| Gültige Stempel der Integrations- und Generator-Einheiten | **nicht erfüllt** | drei ungültig (V-1) |
| E2E an der Closure | offen | beide Targets, siehe unten |
| `make gates` | erfüllt auf `ce156307d` | Nachweis und Protokoll nennen den Commit, Exit 0; auf `main` offen |
| Review | erfüllt | F-1 bis F-3 behoben: neuer Fall an der Siegelzeile, A5 und §1 im Plan |
| Closure-Notiz, Register, Ausgang der sechs Risiken | offen | §6 und §7 „bei der Closure“ |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Stempel der drei Integrationseinheiten (`blf-archive-postgresql`, `blf-persistence-postgresql`, `open-iam-connector-keycloak`) sind auf `ce156307d` ungültig. Sie entstanden auf `aa7b9acee`, danach änderte sich ihr Eingang. `make gates` nennt sie und bleibt dabei nach SPEC-542 Anm. 10 Nr. 5 grün. Auch die Matrix führt alle drei als „nicht bewertet“ | DoD; SPEC-542 Anm. 10 Nr. 6 a); [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) | `stempel/integration-*` | ja, `make stempel-check` | Stempel an der Closure ungültig |
| V-2 | MEDIUM | Mit dem Einmischen von slice-742 kommt eine Anleitung nach `docs/user/komposition.md`, die alle Worker und ihren Start zeigt. Der neue Worker fehlt dort in Tabelle und Beispiel. Wer ihr folgt, gleicht den Bestand nie ab: Nach einem Wechsel des Tresorschlüssels endet jedes Ablegen eines rückführbaren Werts mit `PSEUDONYMIZATION_UNAVAILABLE`, und Widerrufe fehlen im Audit. Heute nennt ihn allein `docs/referenzanwendung/` | SPEC-236 Nr. 4 und Nr. 7 a) | `komposition.md` · „Hintergrundarbeit“, `Hintergrundarbeit.kt`, beide auf `slice-434` | ja, Lesart | Anleitung nach Merge unvollständig |
| V-3 | LOW | Drei im Plan genannte Mutationen der Stufe E2E sind dort nicht gefahren: gesperrter Mandant übergangen (A9), Worker ruft nicht auf und Abgleich allein beim Start (A16). Der Lauf des Implementers brach davor ab. Auf Unit-Stufe sind alle drei rot | Plan §3, DoD „jede Zelle“ | `PseudonymSchluesselabgleichDurchstichTest` | ja, drei Läufe der Klasse | Mutation in anderer Stufe belegt |
| V-4 | INFO | §3 sagt noch „gefahren ist noch keine“ (Zelle). In der Tabelle der Dateien fehlt `harness/sensors/test.md`, das der Diff ändert | Plan §3 | Plan | ja, Diff | Plan weicht vom Stand ab |

Einen Fehler im Code habe ich nicht gefunden.

## Vorschläge

**V-1:** nach dem Einmischen von `main` `make integration-test`, Stempel committen, danach `make spec-abdeckung`.

**V-2:** im Merge-Stand, vor den Schlussläufen. Neue Zeile der Tabelle:

> Worker `PseudonymizationRunWorker` (`blf-security`) · Arbeit „Abgleich des Schlüsselbestands; nur mit
> Schlüsselverwaltung“ · Betrieb „eigener Faden: `start`, `close`“

`Hintergrundarbeit.kt` und der gleiche Auszug in der Anleitung:

```kotlin
class Hintergrundarbeit(anwendung: Basiskomposition) : AutoCloseable {
    private val neuberechnung = anwendung.worker()
    private val prozesse = anwendung.processWorker()

    /** Gleicht den Schlüsselbestand ab; ohne Schlüsselverwaltung gibt es ihn nicht. */
    private val schluessel = anwendung.pseudonymizationWorker()

    fun starten() {
        neuberechnung.start()
        prozesse.start()
        schluessel?.start()
    }

    /** Die letzten Fehler der Worker, für Ihre Überwachung; ein Fehler hält keinen Worker an. */
    fun letzteFehler(): List<Throwable> = listOfNotNull(
        neuberechnung.lastFailure.get(), prozesse.lastFailure.get(), schluessel?.lastFailure?.get(),
    )

    /** Wartet, bis jeder Worker seinen laufenden Aufruf beendet hat. */
    override fun close() {
        schluessel?.close()
        prozesse.close()
        neuberechnung.close()
    }
}
```

Der Kotlin-Text ist nicht übersetzt.

**V-3:** die drei Mutationen in einer Wegwerfkopie an der E2E-Klasse fahren:

| Mutation | Änderung | Erwartet rot |
|---|---|---|
| gesperrter Mandant übergangen | `reconcilable()` verlangt zusätzlich `state != TenantState.SUSPENDED` | „eine Instanz mit älterer Sicht …“ |
| Worker ruft nicht auf | `run()` im Worker liefert `false` ohne Aufruf | „der Worker gleicht nach dem Start …“ |
| Abgleich allein beim Start | in `reconcileDue` allein `former != null` als Bedingung | „der Worker gleicht …“, „der eingestellte Abstand …“ |

Die Erwartung ist am Fall abgeleitet, nicht gefahren.

**V-4:** in §3 „Alle Zellen sind im Planreview und seiner Nachschau gelesen.“ ohne den Halbsatz danach; in der Tabelle
`harness/sensors/test.md` neben die drei Sensor-Dateien.

## Antworten auf die Fragen des Auftrags

1. **A9 und A16 auf Unit-Stufe:** Beide haben ihre Fälle auf der Stufe E2E, und die liefen grün. Allein auf Unit-Stufe
   liegt der rote Beleg der drei Mutationen aus V-3. Für den Schutz der Eigenschaft reicht das, denn jede tragende
   Stelle ist rot belegt. Für den Wortlaut reicht es nicht: §Kritikalität lässt ausdrücklich festgelegte
   Abnahmebedingungen nach ihrem Wortlaut gelten, und §3 ordnet nur Marke und Länge je Stelle dem Unit-Test zu.
2. **Bewusstes Brechen:** belegt, siehe unten.
3. **`make keycloak-e2e-embedded`: ja.** Der Diff ändert `referenzanwendung/`, einen Auslöser nach SPEC-542 Anm. 10
   Nr. 7; Nr. 6 b) verlangt dann alle E2E-Targets. Ein Lauf auf diesem Zweig ist mir nicht vorgelegt worden.
4. **Nach dem Einmischen von `main`:** Abschnitt „Ausstehend für die Closure“.

## Mutationen

Eigene, in einer Wegwerfkopie von `ce156307d` auf JDK 21, danach gelöscht: alle Fälle der Pseudonymisierung in
`blf-security` und `blf-testing` und `KompositionsStartTest`, 793 Fälle, ohne Änderung grün.

| Mutation | Ergebnis |
|---|---|
| Ergebnis des Vergleichs an der Siegelzeile übergangen | rot allein am neuen Fall zu F-1 |
| Marken am aktiven Schlüssel nicht geprüft (`canBeActive`) | rot in `PseudonymSiegelTest` |
| `activeKeyId(VAULT)` nach `keys` nicht erneut gelesen | rot in `PseudonymAbgleichTest`, Teilfall „wechselt beim Lesen“ |
| Worker auch ohne Schlüsselverwaltung | rot in `KompositionsStartTest` |

Aus den Ergebnisdateien des Implementers gelesen, nicht wiederholt:

| Stufe | Rot |
|---|---|
| E2E | Mandantensatz ohne Sperre; Läufe in eigener Transaktion; Formen allein unter S2; Grund vertauscht; Fehlen nicht geprüft; veraltete Sicht schreibt; Marke bzw. Länge an beiden Stellen ungeprüft; Abstand nicht weitergegeben |
| Integration | sechs Mutationen zu A15, darunter fehlende Spalte `destroyed_key_id` bzw. `unreadable` und geleerter Bestand |
| Unit | alle übrigen Mutationen der Tabelle in §3 sowie die drei aus V-3 |

Drei Unit-Mutationen und die zu Marke und Länge waren in einem ersten Lauf grün und sind nach neuen Fällen rot. Grün
blieb allein „Ausfall von `keys` als leerer Bestand“; §3 begründet, dass er gleich wirkt.

## Läufe

| Target | Commit | Exit | Geprüft an |
|---|---|---|---|
| `make gates` | `ce156307d` | 0 | Nachweis und Protokoll |
| `make e2e-embedded` | `69bfb73bd`, Baum sauber | 0 | Laufnachweis und JUnit-Berichte: 307 Fälle, keiner rot oder übersprungen, davon 7 zum Abgleich |
| `make integration-test` | `aa7b9acee` | 0 | Protokoll; Stempel überholt (V-1) |

Selbst gefahren ist keiner davon. Nach `69bfb73bd` kam eine Datei unter `blf/testing/` hinzu, sie ist keine Datei der
Ausnahme: Der Lauf zählt für die Closure nicht.

## Verdikt

**Closure noch nicht frei.** Der Code erfüllt die drei Liefer-Punkte. Vor der Closure nötig sind V-1 (Lauf) und V-2
(Anleitung im Merge-Stand). V-3 braucht drei kurze Läufe, damit das Häkchen zur Matrix stimmt. V-4 blockiert nicht.
Eine erneute Verifikation ist danach nicht nötig, wenn die Läufe grün sind und V-2 wie vorgeschlagen eingebaut ist.

## Ausstehend für die Closure

1. `main` mit slice-434, slice-742 und slice-782 einmischen. Im Probe-Merge mit `slice-434`, der alle drei trägt,
   kollidiert allein die Matrix: neu erzeugen, nicht von Hand mischen. Stempel nimmt der Merge-Treiber.
2. V-2 und V-4 einbauen, V-3 fahren. Alles vor den Schlussläufen, `Hintergrundarbeit.kt` ist ein Auslöser der E2E.
3. `make test`, `make contract-test`, `make integration-test`, dann `make spec-abdeckung`; Stempel und Matrix committen.
   `make stempel-check` nennt danach keine Einheit mehr.
4. `make gates`; es hält auch `soll.tsv` und den Signaturstand gegen den gemischten Stand.
5. `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf diesem Stand. Danach dürfen sich bis `main`
   allein Dateien der Ausnahme ändern, sonst laufen beide erneut.
6. §7 mit Exit und Commit je Target, Lerneintrag, Register, Ausgang der sechs Risiken, Häkchen; Report ablegen.
7. Merge nach `main`, `make gates` dort.
