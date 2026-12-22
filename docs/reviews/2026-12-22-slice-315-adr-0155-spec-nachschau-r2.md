# Review-Report: slice-315 — gezielte Nachschau R2 — 2026-12-22

**Review-Art:** gemeinsames Design-/Planreview, gezielte Nachschau der drei R1-Befunde nach
[MR-005](../../harness/conventions/MR-005-spec-review.md).

**Gegenstand:** slice-315, [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md)
R2, Basis `c3586da00dbe769548f1f167b9a23e035525ff90`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein Ausfüll-Hinweis).* Verweise auf den
> Gegenstand halten den Stand des Laufs fest. Baseline-Stellen stehen als Tag und Pfad in Inline-Code.
> Der Bericht zitiert die kanonische Kennung des Regelwerks.

**Eingangs-Kontext**

- [R1-Review](2026-12-22-slice-315-adr-0155-spec-r1-review.md) mit einem HIGH- und zwei MEDIUM-Befunden.
- R2-Patch `315-adr0155-r2.patch`, SHA-256 `90a9b2bc348714235aebcd8743414256138f06aa68c21793135e8e544194995f`,
  vollständige Prüfdokumente und Übergabe unter `/tmp/315-adr0155-r2.hUPVZo/`.
- R1-R2-Diff, die unveränderten kanonischen Quellen und derselbe Rollen-/Regelwerkskontext wie im R1-Bericht.
- Privater Planabzug `plan-worktree-snapshot.md`, SHA-256
  `22cd96f1de36f4af901a54518d8b557363b8623069009a16944cabca04d9c3a9`, und eingepasster Plan
  `plan-worktree-snapshot-eingepasst.md`, SHA-256
  `4d018257b98ab35829bf8228c9b74234b101df66cf9a9ebb757af4e0a2e36386`.

Der tatsächliche R2-Patch-Hash stimmt. Alle fünf vorhandenen Ausgangsdokumente sind bytegleich zum genannten
Basiscommit. `git apply --check --whitespace=error-all` besteht in der privaten Ausgangskopie. Der rekonstruierte
R1-Dokumentensatz ist bytegleich zur ursprünglich geprüften R1-Fassung. Die unabhängige Prüfung ist rein lesend.

---

## Findings

Keine neuen Befunde.

## Nachschau der R1-Findings

| ID | Ausgang | Befundbezogener Abgleich |
|---|---|---|
| F-1 HIGH | geschlossen | SPEC-440 Nr. 6 i) (3) benennt jetzt `applied` mit geschriebenem vollständigem Delta, Urhebern und Korrelation. Nr. 5 l), SPEC-125 g) (7)/(9), SPEC-341 Nr. 1 c) und SPEC-653 Nr. 2 b) tragen dieselbe Übergabe. Die ARC-218-Sequenz benennt `MutationParticipant.applied` mit Delta, Urhebern und Korrelation. Die Schärft-Liste führt SPEC-653 und ARC-218. Die erneute Suche findet keinen fortbestehenden widersprüchlichen direkten `MutationParticipant.apply`-Aufruf in den beiden Normdokumenten. Der Standard für Anlage/Änderung bleibt in SPEC-341 ausdrücklich erhalten. |
| F-2 MEDIUM | geschlossen | SPEC-082 bindet Module, Quellart, Verzeichnis und Dateien an die wirksame Hauptquellsatzdeklaration. Die Prüfung umfasst tatsächlich zusätzliche Hauptquellverzeichnisse und leere Hauptquellsätze; die geprüfte Dateimenge wird mit der baugebundenen Dateimenge verglichen. Die neutrale Probe verwendet dieselbe Ermittlung und Dateiübermittlung, eine unabhängig bestimmte Modul-/Quellart-/Verzeichnis-/Datei-Sollmenge und den konkreten Prüfer. Die Gegenproben beobachten die Fehlerfolge bei fehlerhafter Ermittlung, fehlender geschuldeter Datei und Lesefehler. Die Prüfform steht in ADR-Fitness und §3 des 315-Plans; der vorhandene ungestempelte Test-Task ist der Träger. |
| F-3 MEDIUM | geschlossen | SPEC-341 Nr. 1 c) verlangt jetzt je tatsächlichem regulärem Objekt-, Relations-, Prozess- und Rückschreibübergabeweg den Korrelationsabgleich am gebundenen Teilnehmer sowie den Audit-/Outbox-Ereignissen. 315 §3 bindet die realen regulären Pfade an `ObjectPortMutationBoundaryTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ObjectProcessRelationCommandsTest.kt` und `ObjectWriteBackTest.kt`. Das Orakel verwendet die Korrelation des jeweiligen tatsächlichen Aufrufs oder Auftrags. Mandant, ausgeführtes Delta, Ursachen und vorhandene Aufrufanzahl-/NO_EFFECT-Verträge bleiben erhalten. Die ADR-Fitness nennt denselben Abgleich. Der Archiv-Folgenachweis bleibt als gesonderte vorhandene Zeile vollständig. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R1-R2-Differenz | Geprüft, ohne Befund. Änderungen beheben F-1 bis F-3. Die fachliche Regelübernahme, der unveränderte vollständige Quellschutz und die technische Umstellung auf den zulässigen Testweg bleiben erhalten. |
| Ausnehmung: ActorRecord, Archivdatenschutz, Ursachen und Frist-/Endzustand | Geprüft, ohne Befund. Der Wortlaut von SPEC-364 und SPEC-366 sowie die Normsicht aus R1 sind inhaltlich unverändert. Normale Anlage und Wiederanwendung bleiben unterscheidbar. |
| Träger 510, öffentliche Signatur und übrige Abnahmepflichten | Geprüft, ohne Befund. Der 510-Dokumentdiff gegenüber R1 ist leer. Die bereits geprüften Liefer-, Speicher-, Schutz-, Audit-, Signatur-, PG- und E2E-Pflichten bleiben gebunden. |
| Tatsächliche Plan-Einpassung | Geprüft, ohne Befund für den angegebenen privaten Snapshot. Der Vergleich mit dem eingepassten Plan trägt sämtliche R2-Nachweise nach. Die laufende Bauarbeit und die Dateitabellen-Zeile mit `RecordSourceMarks.kt`, `SourceMarkRecords.kt` und `RecordAccountExemptions.kt` sind erhalten. Die bereits zusätzliche Testdateiliste einschließlich `ReferenzschemaTest.kt` bleibt erhalten. Der Planabzug trägt keine Konfliktmarker. |

Suchausdrücke über beide vollständigen Normtexte waren `MutationParticipant.apply`,
`MutationParticipant.applied`, `MutationParticipant`, `correlationId`, `ARCH-NEG-41`, `ARCH-NEG-42`,
`Hauptquellsatz`, `AccountExemption` und `exemptedBy`. Die gezielte Nachschau hat keinen weiteren
fachlichen Widerspruch ergeben. Die spätere tatsächliche Übernahme in die Arbeitskopie setzt voraus,
dass seit dem geprüften Abzug entstandene laufende Planänderungen erhalten bleiben.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen; alle drei R1-Befunde geschlossen.

## Verdikt

**Merge-blockierend:** nein. Die drei R1-Befunde sind im gemeinsamen Entwurf R2 geschlossen.
Die gemeinsame fachliche Freigabe durch den Operator kann erfolgen. Die tatsächliche Integration,
Produktimplementierung und die regulären Belege erfolgen in den zugeordneten Trägern.

**Übergabe:** Operator und Architect erhalten die nachgeprüften Entscheidungsdokumente. Die Verifikation
prüft danach den tatsächlichen Bau und dessen Belege.
