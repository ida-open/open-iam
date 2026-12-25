# Verifikations-Report: slice-775 — Gestörten Mandanten im Prozess-Worker überspringen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-775` am Stand `a9c5088a9`, Diff gegen `main` (`37d92bba7`).

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-775` §1 bis §8, Planreview, Code-Review (Stand `160d072e1`); die Nachschau zu F-1 und F-2 lief
  parallel und ist hier nicht eingerechnet
- SPEC-005 Nr. 3 und Nr. 4, SPEC-041 i), SPEC-124, SPEC-128, SPEC-166, SPEC-442 Nr. 1 c), SPEC-454 Nr. 3 b), Nr. 7 und
  Nr. 11, SPEC-455 Nr. 4, SPEC-486 Nr. 1, 3 und 5, SPEC-542 Anm. 10, SPEC-684, SPEC-1011
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Trennung: sicherheitskritisch.** Ein Prozessschritt kann ein Entzug sein. Hält eine fremde Störung ihn auf, bleibt
  eine unzulässige Berechtigung bestehen.
- **Buchung der Übernahme und der Wiederholung: korrektheitskritisch.** Geht eine Lease verloren oder wird sie zweimal
  vergeben, wirkt ein Schritt doppelt.
- **Meldung: unkritisch für die Entscheidung**, aber zugesagt. Ohne sie bleibt ein ausstehender Entzug unbemerkt.
- **Anleitung: unkritisch.**

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Trennung | erfüllt | Code gelesen; Mutationen A und D rot, C rot, siehe unten. M10 in `ProzessWorkerStoerungDurchstichTest` ist im E2E-Lauf grün |
| Meldung | erfüllt | M9 und M14 gelesen; Meldung der Wiederholung nach dem Commit, kein Text der Ausnahme in Zähler oder Log |
| Anleitung | erfüllt | Beide Seiten gegen Code und Spezifikation gelesen: Zähler, Codes, Felder, 5 Minuten stimmen. Kein Baustand, keine Planung. Beim Einmischen von `slice-742` siehe V-3 |
| Jede Zelle mit Fall und roter Mutation, Satztabelle | erfüllt | Jede Zelle hat ihren Fall in der genannten Stufe; die Satztabelle stimmt. Stichprobe unten. V-1 betrifft eine Lage, die keine Zelle nennt |
| `@spec`, Matrix | erfüllt | Neue Fälle tragen Tags, die Matrix ist im Diff; SPEC-1011 ist belegt |
| `make stempel-check` | erfüllt auf `a9c5088a9` | `stempel.sh check` selbst gefahren, ohne Docker: gültig, keine Einheit genannt |
| E2E-Targets | offen | Pflicht, weil der Diff `referenzanwendung/` ändert. Beide laufen auf dem Stand für `main` |
| `make gates` | erfüllt auf `a9c5088a9` | Gate-Nachweis nennt diesen Commit, der Baum ist sauber. Nach dem Einmischen neu |
| Review | offen | Report im Zweig, F-1 bis F-4 behoben; die Nachschau fehlt noch |
| Closure-Notiz, Register, Risiken, Paarungen | offen | §7; vier Risiken in §6 ohne Ausgang |

Keine Zeile der DoD sagt zu, was §1 ausschließt: Die übrigen Läufe trägt `slice-777`, den Wiederanlauf nach
`java.lang.Error` `slice-567`.

## Eigene Mutationen

Umschaltbar in einer Wegwerfkopie von `a9c5088a9`. Je Mutation liefen alle Unit-Fälle von `blf-process`, `blf-testing`
und `blf-model-tests`; ohne Mutation sind sie grün.

| Mutation | Zusage | Ergebnis |
|---|---|---|
| A: `TenantRun.all` endet nach dem ersten gescheiterten Mandanten | Trennung der Mandanten | rot: je zwei Fälle in `TenantRunTest` und `ProcessUnavailableStandTest`, einer in `ProcessWorkTest` |
| C: `ProcessClaimBooking.claim` ohne Instanzsperre und ohne Abbruch bei verlorener Schreibung | keine doppelte Ausführung | rot: sieben Fälle in `ProcessKernelGrundlageTest`, einer in `ProcessUndeterminedAttributeTest` |
| D: `claimGroup` vergleicht die Entscheidung zum Abbruch unter der Paketsperre nicht | Abbruch vor der Übernahme | rot: `eine vor der Paketsperre ungeklärte Zuordnung verhindert die geplante Übernahme` |
| B1: `defer` ohne Instanzsperre | Wiederholung bucht nur am gelesenen Stand | grün. Die Bedingung der Schreibung (`lease_version`, Status, Schritt) weist eine fremde Übernahme weiter ab |
| B2: wie B1, und eine abgewiesene Schreibung gilt als gebucht | wie B1 | grün, siehe V-1 |

Eine doppelte Ausführung entsteht auch unter B2 nicht: Die bedingte Schreibung lässt die fremde Lease stehen. Falsch
wären allein Meldung und Zahl der bearbeiteten Einheiten. Der eigene Probefall zu V-1 ist am gebauten Code grün und
unter B2 rot.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Kein Fall belegt, dass eine Wiederholung ohne Versuch entfällt, wenn ein anderer Kern die Instanz zwischen Planung und Paketsperre übernimmt. Die Lage entsteht, wenn allein ein Teil der Replikate die Deklaration bindet. Der Code verhält sich richtig. | SPEC-454 Nr. 11, SPEC-124 | `ProcessClaimBooking.defer` | ja, Mutation B2 | fehlender Testbeleg |
| V-2 | INFO | Der Worker misst Backoff und Abstand ab Beginn der Runde. Dauert ein scheiternder Aufruf länger als das Backoff, folgt der nächste ohne Pause. SPEC-486 Nr. 1 b) nennt keinen Bezugszeitpunkt. | SPEC-486 Nr. 1 b) | `WorkRounds.kt` | ja | Unschärfe der Festlegung |
| V-3 | INFO | Die Tabelle „Eigene Ereignistypen“ liegt erst im Zweig von `slice-742`. Dort sagt die Zeile „Zu früh entfernt, in anderen Mandanten?“ noch, der Worker führe auch dort keine Schritte mehr aus. Ohne Handgriff beim Einmischen kehrt die falsche Aussage zurück. | Plan §3, DoD Anleitung | `docs/user/komposition.md` | ja, Textsuche | Zusammenführung |
| V-4 | INFO | Plan §3 nennt `harness/README.md`, der Diff ändert es nicht. Eine Änderung ist nicht nötig: Die Zeile des Targets stimmt weiter. | Plan §3 | Plan §3 | ja | Plan gegen Diff |

### Vorschlag zu V-1

In `ProcessUnavailableStandTest.kt` erhält `Case.racing` einen Parameter:
`fun racing(types: List<EventTypeDeclaration> = TYPES, change: () -> Unit): ProcessKernel`, und die letzte Zeile ruft
`kernel(types, counters = locking, ledger = clearing)`. Dazu dieser Fall, so gelaufen:

```kotlin
    /**
     * Ein anderer Kern, dem die Deklaration nicht fehlt, übernimmt die Instanz, nachdem ihre Wiederholung geplant und
     * bevor das Paket gesperrt ist. Seine Übernahme bleibt unberührt, und nichts ist als Wiederholung gemeldet.
     *
     * @spec SPEC-454 Nr. 11 Instanzsperre vor der Buchung
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `eine vor der Paketsperre übernommene Instanz wird nicht als Wiederholung gebucht`() {
        for (advance in listOf(false, true)) {
            val case = Case()
            val tenant = case.tenant("wettlauf")
            val created = case.instance(tenant, REPORTING)
            var taken: Record? = null
            val kernel = case.racing(TYPES.filterNot { it.declared }) {
                case.full.claim(tenant).single()
                taken = case.now(tenant, created)
            }

            if (advance) assertEquals(ProcessNext.WAIT, kernel.advance(case.ref(tenant, created)).next)
            else assertEquals(WorkResult(0, false), steps(kernel, WorkScope.Tenant(tenant)))

            assertEquals(taken, case.now(tenant, created), "advance=$advance")
            assertEquals(TypedValue.Integer(1), case.now(tenant, created).fields["step_attempts"])
            assertEquals(emptyList<ReceivedSignal>(), case.signals(), "advance=$advance")
        }
    }
```

Rote Mutation: Eine abgewiesene Schreibung in `defer` gilt als gebucht. Im Plan genügt eine Zeile M12b in der Matrix und
ihre Nennung in der Satztabelle bei SPEC-124; danach Matrix und Stempel neu.

### Vorschlag zu V-3

Beim Einmischen entfällt die Zeile „Zu früh entfernt, in anderen Mandanten?“. Die Zeile davor wird:

```markdown
| Zu früh entfernt? | Änderungen an Objekten scheitern, auch solche, die mit dem Prozess nichts zu tun haben. Eine Instanz, deren Stand sie nennt, wartet, bis die Deklaration wieder besteht; andere hält sie nicht auf, siehe [Prozessinstanzen](auftraege-und-warteschlangen.md#prozessinstanzen) |
```

Danach findet `grep -n "Zu früh entfernt" docs/user/komposition.md` genau eine Zeile.

## Plan gegen Code

- Alle Änderungen im Hauptquelltext stehen in §3. Die Abweichungen (`ProcessClaimBooking`, Ort des Backoffs,
  Prüfsummen der Körper, M12a) sind als Planänderung genannt.
- „Körper der Übernahme“ stimmt mit `JvmProofPolicy` und der Sollform überein.
- `make umzugsbilanz` selbst gefahren: 0 Befunde; der eine umbenannte Fall steht in „Fall → Ziel“.
  `port-signaturen.sh check`: Exit 0.
- **Änderungen seit `160d072e1`:** Im Hauptquelltext ändern sich allein Umbrüche in `ProcessKernel`, die lokale Variable
  `stand` in `recordClaimRejection` und KDoc in `WorkRounds` und `TenantRun`. `stand` hält denselben Wert, den der
  Ausdruck vorher an derselben Stelle las, vor der Transaktion. Das Verhalten ist gleich.

## Läufe der E2E-Targets

Der Laufnachweis im Arbeitsbaum nennt `e2e-embedded` auf `160d072e1`, sauberer Baum, 301 Fälle, keiner gescheitert oder
ausgelassen. Das belegt M10 für den Slice, ersetzt aber den Lauf auf dem Stand für `main` nicht.

## Verdikt

**Closure frei: ja**, sobald die Punkte unten erledigt sind. Kein Befund sperrt. V-1 ist klein und sollte beim
Einmischen
mitgehen, weil Tests und Stempel dann ohnehin neu laufen.

## Ausstehend für die Closure

1. Nachschau zu F-1 und F-2 frei; Review, Nachschau und dieser Report liegen unter `docs/reviews/`.
2. `main` samt `slice-434`, `slice-742`, `slice-782` und `slice-280` einmischen; V-3 anwenden, V-1 aufnehmen. Die
   Sollform von `make process-proof-check` neu erzeugen und ihr Delta lesen.
3. `make test`, danach `make spec-abdeckung`; `make integration-test`, falls `make stempel-check` eine Einheit nennt;
   `make gates`.
4. `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für `main`; §7 nennt Exit und Commit.
5. §7 mit Lerneintrag, Register und Ausgang der vier Risiken; Häkchen; `git mv` nach `done/` als eigener Commit.
