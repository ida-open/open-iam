# Review-Report: slice-289 — 2026-12-21

**Review-Art:** Code-Review gegen freigegebenen Plan, Spezifikation, Architektur und Hard Rules.

**Gegenstand:** `edae4598f..3a38f85a10d1961804c9a8a96998d713a996632a`, stabiler Produktstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §§1–3 mit freigegebenem Einrichtungsweg R5, Spezifikationsstand `e0d019b6c` und
  [unabhängiger Entwurfsnachschau](2026-12-21-slice-289-aktivierung-plan-und-spec-nachschau.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-005, SPEC-041, SPEC-386 Nr. 6, SPEC-402 Nr. 2, SPEC-440 Nr. 6, SPEC-441 Nr. 3,
  SPEC-457, SPEC-462, SPEC-463, SPEC-486, ARC-004.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  AGENTS.md §§3–6, Harness-Konventionen und Reviewer-Skill.
- Vorherige Reviewberichte zu `slice-244`, `slice-278`, `slice-286` und `slice-557`; insbesondere die
  Befundklassen zu Dispatcher-CAS, Sammellauf und Wiederholung des externen Schemaübergangs.
- Eingefrorener Commit, gelesen über `git show`, `git diff` und eine temporäre Kopie ausgewählter Quellen.
  Der parallel erweiterte PostgreSQL-Durchstich gehört zur noch folgenden Ergänzung dieses Reviews.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Ereignisverarbeitung nimmt die Instanzsperre und ruft danach erstmals die Löschung der Befehlsschlüssel auf. Diese Löschung steht in der Abbruchkante hinter der Korrelations- und Instanzsperre, während die übrigen Abbruchpfade sie vor der Instanzsperre ausführen. | SPEC-386 Nr. 6 | `ProcessKernel.kt` · `markWaiting`, `clearCommands(tx, current)` und `finishAbort(tx, current, decision)`; `PostgresCommandStore.kt` · `removeByCaller` | ja, regulärer Sperrreihenfolge- und Commitabgleich der beteiligten Geschäftsvorgänge | Abweichende Sperrreihenfolge beim Abbruch |
| F-2 | HIGH | Die Abbruchzuordnung benötigt bei vorhandener Markierung das vollständige Laden des gebundenen Stands. Bei einem regulär auftretenden Ladefehler verlässt die Ausnahme die Claim-Planung vor deren Ladefehlerbehandlung, beziehungsweise tritt in der Folge-Transaktion zur Behandlung eines gescheiterten Schritts erneut auf; die vorgesehene Fehlerfortschreibung und Erfassung tragen diese Fälle damit nicht durchgängig. | SPEC-005 Nr. 3 und 4, SPEC-041 i), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | `ProcessActivation.kt` · `catalog.standContent`; `ProcessKernel.kt` · `val marked = activation.abortFor(tx, current) != null`, `finishExpiredLease`, `auditedClaim` | ja, regulärer Ladefehler-/Wiederanlauf-Fall mit bestehendem Abbruchzustand, beobachtete Fehlerfortschreibung und Audit | Verlorene Fehlerfortschreibung bei neuer Vorprüfung |
| F-3 | MEDIUM | Die Abbruchgruppen liefern nach jeder nichtleeren Gruppe `more = true`, auch wenn ihr letzter Eintrag die letzte noch abzubrechende Instanz beendet hat. Das Abarbeiten der internen Vormerkung wird im selben Arbeitsweg als null bearbeitete Einheiten gezählt; die Aussage über weitere fällige Einheiten folgt damit nicht durchgängig dem Ergebnis der Instanzverarbeitung. | SPEC-486 Nr. 1 | `ProcessKernel.kt` · `WorkResult(audits.size, true)`, `if (selected.isEmpty())` | ja, regulärer Gruppenlauf mit genau einer letzten fälligen Instanz | Fälligkeitsaussage ohne Feststellung weiterer Einheiten |
| F-4 | MEDIUM | Der KDoc zu `enqueueCancellation` schreibt dem Aktivierungsteilnehmer die CANCEL-Vormerkung im Commit der Abbruchentscheidung zu. Der Teilnehmer erzeugt den dauerhaften Abbruchdatensatz; die eigentliche Instanzvormerkung entsteht beim späteren Übergang nach `ABORTED`. | AGENTS.md §3.7, SPEC-005 Nr. 4 a) und c) | `ProcessKernel.kt` · KDoc „Der Aktivierungs-Teilnehmer schreibt die Abbruchentscheidung und diese Vormerkung“ | nein, statischer Vertragsabgleich | Kommentar sagt mehr als der Code |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Leser und reguläre Übergabe | Die neue Abbruchliste durchläuft die geschlossene Feldprüfung, Kennungs- und Strukturprüfung. `PackageContentReader` bezieht die Deklarationen vom gebundenen Teilnehmer; sie werden bei der Aktivierung geprüft. Historische Abbruchkennungen sind auf aktivierte Lifecycle-Zeilen desselben Pakets und dessen geprüfte Quittungen bezogen. |
| Aktivierung und Teilnehmerport | Der Katalog führt die Transaktion, hält die exklusive Paketsperre und übergibt den ausgewählten Zeitwert, Actor und Unterzeichnerursprung an den neutralen Teilnehmer. Die Katalog-, Wirkbeginn- und Abbruchschreibvorgänge sowie das Aktivierungsaudit gehören demselben Commit an. Die Modulkomposition mit Prozesskern bindet den Teilnehmer; die Modellkomposition ohne Prozesskern führt keinen. |
| Dauerhafte Abbruchauswahl | Der Markerdatensatz trägt den Aktivierungs-Actor, die Urhebermenge und den Sequenzgrenzwert. Die Suche wählt die erste passende Grenze für den gebundenen Stand und die Worker-Schreibvorgänge ändern den Terminalzustand samt CANCEL-Vormerkung und Audit gemeinsam. Die gesonderten Ladefehler- und Sperrfragen sind F-1 und F-2. |
| Worker und Adapter | Der Worker ruft `PROCESS_ABORT` in beiden Kompositionen auf. Die Abbrucharbeit prüft den aktiven Mandantenzustand. Die CANCEL-Vormerkung verwendet vorhandene Dispatch-Generationen und den bestehenden Quittungspfad. Der neue Speicherkompositionsfall beobachtet zwei Actor-Zuordnungen und die ausstehende CANCEL-Zustellung beim Wiederanlauf. |
| Einrichtungsweg und DDL | Der Einstieg nutzt die vorgesehene Schemaableitung für die zwei neuen Tabellen, prüft den Altbestand unter Tabellensperren vor DDL und hält bei einer vorhandenen Zieltabelle an. Die Transaktionsklammer und die Anleitung zur unbekannten Commit-Folge folgen dem freigegebenen Einrichtungsweg. Die Integrationsfälle beobachten Altbestandserhalt und den Vergleich zum frischen Schema. |
| Werkzeuge und Konventionen | Der Diff setzt die vorhandenen Make-/Generatorpfade ein. Kein Inline-Suppressionsfund, keine Lockerung von Gate-Schwellen und keine Überschreibung einer angenommenen ADR im geprüften Stand. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweichende Sperrreihenfolge beim Abbruch ·
Verlorene Fehlerfortschreibung bei neuer Vorprüfung · Fälligkeitsaussage ohne Feststellung weiterer Einheiten ·
Kommentar sagt mehr als der Code.

## Verdikt

**Merge-blockierend:** ja. Die Befunde zur Abbruchverarbeitung und Fehlerfortschreibung sind im Slice zu beheben.
Der Implementer wurde über die Findings während des Reviews informiert. Die noch ausstehende Differenz der
PostgreSQL-Durchstiche ist Teil der weiteren Prüfung. Der Lauf ist ein statisches Review eines eingefrorenen
Produktstands; eine DoD-Verifikation und weitere Testläufe stehen separat an.
