# Review-Report: slice-821 — 2026-12-31

**Review-Art:** Plan, gemeinsam mit dem Spezifikationstext vor dem Bau.

**Gegenstand:** Commits `538e44c77` (`spec/specification.md`, `SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei Gruppen“)
und `41e9d2904` (Plan von slice-821) auf dem Zweig `slice-821`. Code liegt noch nicht vor.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-821, `SPEC-542` Anm. 10 Nr. 1 und Nr. 6
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md)
- [`LH-QA-21`](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `AGENTS.md`,
  [MR-005](../../harness/conventions/MR-005-spec-review.md)
- Vorgaben des Nutzers: Tests heben die Freigabe nicht auf, nur Rechner, Dienste, Limits oder Startskripte;
  10 GiB einschließlich 2 GiB Reserve; kleiner Slice
- `embedded.py`, `budget.py`, `startprobe.py`, die Messberichte und Messwerte zu
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md), die
  Startskripte, `gradle.sh`, `stempel.sh`, die Compose-Dateien, der Quellsatz `durchstich`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die drei Ausdrücke binden neun Dateien, darunter gewöhnliche Tests (`AuditVerifierDurchstichTest`, `RuleActivationProcessTest`) und zwei Dateien, die Embedded nicht ausführt (`KeycloakDurchstichTest`, `AuftragsdurchsatzMessung`). Eine geänderte Assertion dort hebt die Freigabe auf, obwohl der Absatz davor und der Nutzer das ausschließen. `Runtime.getRuntime` trifft nur `halt` und einen Shutdown-Hook, keinen Prozessstart. | Vorgabe 1 des Nutzers, `SPEC-542` Anm. 10 Nr. 1 | `spec/specification.md` · „also einen Prozess startet oder die Gruppe einrichtet“ | nein, `git grep -nE` im Quellsatz | Wächter erkennt den Gegenstand an der falschen Form |
| F-2 | MEDIUM | „Beginn der Gruppen“ ist nicht bestimmt, und b) und d) überschneiden sich. Bei einem Speicherabbruch während Übersetzung oder Schemaerzeugung lässt b) die Freigabe erlöschen, d) lässt sie bestehen. [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) verlangt danach den seriellen Lauf. Scheitert der zweite Dienst oder Testprozess stets vor dem ersten Fall, entsteht nach dem Plan kein Vermerk, und jeder Aufruf läuft wieder mit zwei Gruppen. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) §Re-Evaluierungs-Trigger, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) §Re-Evaluierungs-Trigger | `spec/specification.md` · „Ein Ende vor Beginn der Gruppen“; Plan §3 B · „sobald eine Gruppe einen Fall begonnen hat“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |
| F-3 | MEDIUM | Eine abweichende Fallmenge erkennt `EmbeddedResultCheck` innerhalb von `make e2e-embedded`. Beim Runner kommt nur ein Exit ungleich 0 an, wie bei einem roten Test. `cases()` läuft erst nach Erfolg. Der Runner kann b) und c) hier nicht trennen, die Zelle „abweichende Fallmenge“ würde allein den Vergleich nach Erfolg belegen. | `SPEC-542` Anm. 10 Nr. 1 b) | Plan §3 · „`oom_kill`, abweichende Fallmenge, Rest nach Abbau“ | nein | Zusage ohne beobachtbares Merkmal |
| F-4 | MEDIUM | Der Zwischenzustand ist unvollständig festgelegt. Ein zweiter roter Lauf mit anderem Digest überschreibt den ersten, dessen Kontrolle entfällt. Der Digest umfasst Dokumente und `stempel/`; schon ein committetes Laufprotokoll löst den Vermerk. Der Runner gibt den Platz frei, bevor er Freigabe oder Vermerk ändert, sodass ein Wartender noch mit zwei Gruppen startet. `qualify` lässt einen alten Vermerk stehen, dessen grüne Kontrolle dann die neue Freigabe löscht. | `SPEC-542` Anm. 10 Nr. 1 c) | Plan §3 B · „legt der Runner den `artifactDigest` des roten Laufs neben die Freigabe“; `embedded.py` · `PROFILE.unlink(missing_ok=True)` in `run` | nein | Zustand ohne Schlüssel und Sperre |
| F-5 | MEDIUM | Spezifikation und Plan sagen nicht, was nach einem roten Abschlusslauf die grüne Kontrolle am selben Commit bedeutet. Wer `auto --closure` wiederholt, erhält Exit 0 für das Target und kann übernehmen, obwohl der Fehler nur parallel auftrat. [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2 gibt den Slice nach Rot an den Implementer zurück; ändert dieser den Stand, bleibt die Kontrolle aus. | [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 4 | `spec/specification.md` · „Der nächste Aufruf am selben Stand läuft dann“ | nein | Weg ohne Regel am Rand |
| F-6 | MEDIUM | Der Plan begründet die getrennte Übersetzung damit, dass die alten Obergrenzen nicht in 3 GiB passen, und lässt die Übersetzung mit eben diesen Einstellungen im selben Scope laufen: 2.048 + 1.024 MiB Heap und Metaspace, dazu rund 260 MiB, zusammen über 3.072 MiB. Die 2.963 MiB aus `epair` stehen neben 979 MiB in der seriellen Kontrolle, was auf die Übersetzung deutet. Nach `make gates` übersetzt der Freigabelauf nichts und zeigt den Fall nicht. | `SPEC-542` Anm. 10 Nr. 1 e), Vorgabe 2 des Nutzers | Plan §3 C · „in einem eigenen Gradle-Aufruf mit den bisherigen Einstellungen“ | nein, Übersetzung ohne Vorstand im Scope mit 3 GiB | Rechnung lässt eine Phase aus |
| F-7 | LOW | a) bindet JVM-Einstellungen und Überwachung. Der Plan lässt `openiam.library.gradle.kts` aus, das jeden Test-Task der Referenzanwendung einstellt, sowie `EmbeddedInventory.kt` und `EmbeddedResultCheck.kt`, auf deren Prüfung sich der Eingangssatz verlässt. Ein Fehler durch die erste Datei fällt im Lauf auf, eine geschwächte Prüfung nicht. | `SPEC-542` Anm. 10 Nr. 1 a) | Plan §3 A · „Gebunden sind die heutigen Dateien ohne `repo.mk`“ | nein | Liste deckt die Regel nicht |
| F-8 | LOW | `gradle.sh` steht im Rahmen der Stempel. Die Änderung macht alle Stempel der Test- und Integrationseinheiten ungültig, nach der Übernahme auch auf den anderen Zweigen einschließlich slice-798. Der Plan nennt weder diese Folge noch die Reihenfolge der Läufe vor dem Freigabelauf. `make durchstich-abdeckung` nutzt denselben Aufruf mit Agent und bekommt den kleineren Heap ungeprüft. | `SPEC-513` Anm. 6, Maintainability | Plan §3 · „`tools/repo/gradle.sh`, `tools/repo/durchstich.sh`“ | ja, `make stempel-check` | Nebenwirkung im Plan nicht genannt |
| F-9 | LOW | Der Satz „Ein Speicherabbruch im Freigabelauf verhindert die Freigabe“ hat keine Zelle; die Zeile „Freigabelauf“ ist eine Messung ohne Gegenprobe. | `SPEC-542` Anm. 10 Nr. 1 e) | Plan §3 · „`qualify` mit Exit 0, `oom_kill` 0 je Einheit“ | nein | Zusage ohne Fall |
| F-10 | LOW | e) verlangt beim Warten „jede Änderung“, der Plan meldet nur einen Wechsel der Art. Der Bestand ändert sich bei fast jeder Abfrage. Die Bauanleitung des Zweigs `e2e-runner-in-rollen` sagt „Während des Wartens gibt der Runner nichts aus“; der Plan nimmt diesen Absatz von der Änderung aus. | `SPEC-542` Anm. 10 Nr. 1 e) | `spec/specification.md` · „ebenso jede Änderung“; Plan §3 · „ändert dort“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |
| F-11 | LOW | §6 sagt, ein Dienst unter dem Projektnamen falle im Lauf auf. `inspect_services` meldet ihn nur bei fremden Grenzen oder überzähligem Platz. Einen Container mit anderem Namen sieht der Runner nicht. | Maintainability | Plan §6 · „Dienst unter dem Projektnamen fällt im Lauf auf“ | nein | Text sagt mehr als der Code |

## Korrekturvorschläge

Der Auftrag verlangt sie. Alle passen in diesen Slice, F-1, F-3 und F-10 verkleinern ihn.

- **F-1:** Als Ausdrücke `"docker"` und `openiam.embedded` verwenden. Sie treffen `ArchivePostgresFixture`,
  `DerivedSchemaProbe`, `EmbeddedSession` und `KeycloakDurchstichTest`; die letzte wegen ihres Tags ausnehmen. Den Satz
  in a) auf „einen Dienst startet oder die Gruppe einrichtet“ ändern und die Zelle „Neue Datei“ anpassen.
- **F-2:** Beginn ist der Start des Testaufrufs von Gradle nach Einrichtung beider Umgebungen. In b) ergänzen, dass ein
  Speicherabbruch im Profil mit zwei Gruppen in jeder Phase gilt, und d) mit „sofern nicht b) greift“ einleiten.
  Scheitert die Einrichtung der zweiten Umgebung, gilt c). Je eine Zelle.
- **F-3:** „Abweichende Fallmenge“ aus b) streichen. Der Fall folgt dann c), und die Kontrolle entscheidet.
- **F-4:** Je rotem Digest eine Datei in der Ablage des Rechners, geschrieben und gelöscht unter der Startsperre vor
  der Freigabe des Platzes. `qualify` räumt sie bei Erfolg ab. Im Plan festhalten, dass jeder Arbeitsbaum mit gleichem
  Digest die Kontrolle leistet und ein anderer Digest sie nicht berührt.
- **F-5:** In c) ergänzen: Die Kontrolle ersetzt den roten Lauf nicht als Abschlussbeleg. In der Bauanleitung: nach
  Rot mit zwei Gruppen zuerst die Kontrolle am unveränderten Stand, dann die Rückgabe nach
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2.
- **F-6:** Auch der Übersetzung und der Schemaerzeugung Obergrenzen geben, die in 3 GiB passen, und sie einmal ohne
  Vorstand unter `build/` im Scope mit 3 GiB messen, etwa in einem frischen Arbeitsbaum vor dem Freigabelauf.
- **F-7:** Die drei Dateien in die feste Liste aufnehmen. Seit dem 25.12.2026 änderte kein Commit
  `openiam.library.gradle.kts`.
- **F-8:** Reihenfolge nennen: `make gates` und `make integration-test`, Stempel committen, dann `qualify`. Die Folge
  für offene Zweige in §6 aufnehmen. `gradle.sh` nur einmal ändern. Den kleineren Heap bei gesetztem
  `OPENIAM_DURCHSTICH_ABDECKUNG` weglassen oder den Messlauf einmal fahren.
- **F-9:** Zelle mit gestelltem `oom_kill` in `qualify`, Erwartung: keine Freigabe.
- **F-10:** In e) „ebenso jeden Wechsel des Grundes“ schreiben und den Absatz der Bauanleitung in den Plan aufnehmen.
- **F-11:** Den Satz auf fremde Grenzen und überzählige Dienste begrenzen.

## Antworten auf die Prüffragen

- **Falsches Grün.** Ein nur parallel auftretender Fehler, der einen Fall rot macht, bleibt rot. Falsch grün wird
  allein ein Test, der fremde Daten liest und trotzdem besteht. Plan §1 nennt dieses Restrisiko richtig. Datenbank,
  Archiv, Projektname und Temporärverzeichnis sind je Gruppe getrennt, `java.io.tmpdir` ist beim JVM-Start gesperrt.
  Kein Hauptquellsatz der Testkits startet einen Prozess.
- **Folge-ADR.** Nicht nötig. [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) bis
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) verlangen Beleg je Rechner, neue Prüfung
  bei geänderten Diensten,
  Rechnern oder Grenzen und den seriellen Lauf nach einem nur parallelen Fehler. Keine nennt den Quellsatz, `repo.mk`
  oder eine Speichergrenze der Gruppen. F-2 verlangt eine Anpassung des Textes, nicht der ADR. Den Paarnachweis lässt
  der Plan offen, dafür bleibt die Regel „nacheinander“ aus
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Nr. 5.
- **Speicher.** 3.072 + 2 × 1.024 + 8 × 256 + 2 × 384 + 256 = 8.192 MiB, seriell 5.760 MiB. Mit 2 GiB Reserve sind es
  10 GiB. Die genannten Messwerte stimmen mit den Messdateien überein. Der Testaufruf blieb mit zwei Prozessen unter
  1.529 MiB bei einer Grenze von 8 GiB, die Annahme von 3 GiB ist damit plausibel. Offen ist die Übersetzung (F-6).
- **Andere Targets.** Bleibt die Änderung in `gradle.sh` im Zweig `durchstich`, ändern `make gates`,
  `make integration-test` und Keycloak ihr Verhalten nicht, nur ihre Stempel (F-8). Keycloak erhält die Archive mit
  256 MiB und reserviert 6 statt 6,5 GiB; der Pflichtlauf an der Closure prüft das. Der Generator läuft dort ohne
  Grenze, wie bisher.
- **Entbehrlich.** Die Meldung jeder Änderung beim Warten (F-10), „abweichende Fallmenge“ in b) (F-3) und die Bindung
  aller Prozessstarts (F-1).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel im neuen Spec-Text und in der Historie-Zeile | geprüft, ohne Befund |
| `SPEC-542` Anm. 10 Nr. 1, 6 und 11, `SPEC-540`, gesucht nach „zwei Gruppen“, „Freigabe“, „seriell“, `e2e-embedded` | geprüft, außer F-2 und F-10 ohne Befund |
| Verbot des automatischen seriellen Neustarts ([ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 4, [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) Nr. 4) | geprüft, c) betrifft den nächsten Aufruf, ohne Befund |
| Grenzen in Compose, `durchstich-schema.sh`, `DerivedSchemaProbe.kt`, `ONE`, `TWO`, `EMBEDDED`, `KEYCLOAK` | geprüft, der Plan nennt alle Stellen |
| Ende im Warten und Rückfall bei knappem RAM | geprüft, Zelle im Plan und `test_exact_available` vorhanden |
| E2E-Läufe, Messungen auf dem Rechner | nicht gefahren, auftragsgemäß |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 5 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter erkennt den Gegenstand an der falschen Form · zwei Stellen derselben
Festlegung ohne Abgleich · Zusage ohne beobachtbares Merkmal · Zustand ohne Schlüssel und Sperre · Weg ohne Regel am
Rand · Rechnung lässt eine Phase aus · Liste deckt die Regel nicht · Nebenwirkung im Plan nicht genannt · Zusage ohne
Fall · Text sagt mehr als der Code

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-6 sind vor dem Bau im Text von Spezifikation und Plan zu klären, F-2 wegen des
Widerspruchs zu [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md). Die LOW gehen ohne Sperre in
dieselbe Korrektur. Der Ansatz trägt, eine Folge-ADR oder ein
weiterer Slice ist nicht nötig. Es genügt eine Nachschau.

**Übergabe:** Findings gehen an den Verfasser von Spezifikation und Plan. Die DoD prüft der Verifier getrennt.
