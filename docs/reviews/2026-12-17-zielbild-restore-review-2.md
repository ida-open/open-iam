# Review-Report: Zielbild von Restore, Einschränkungsprotokoll und Wiederanlaufsperre, Nachschau — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md), einzige Nachschau zum
Report `2026-12-17-zielbild-restore-review.md` (Befunde F-1 bis F-13); Gegenstand sind die Korrekturen und der Merge

**Gegenstand:** Zweig `zb-restore`, zwei Commits: `1ef845ea1` (Merge von `main` auf `ee8e28ce8`, Konflikte von Hand
gelöst) und `f5b346285` (Korrekturen zu F-1 bis F-11). Die Commits liegen bisher nur auf dem Zweig.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Lastenheft, wörtlich gelesen:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) Beschreibung, a) bis i),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Abschnitt „Löschfrist“,
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) Messmethode
- Spezifikation nach `f5b346285`: Wortdiff der Korrekturen ganz; dazu die Abschnitte zur Wiederanlaufsperre und zur
  Freigabe ganz, Ablage Nr. 4 bis Nr. 9, Initialisierung Nr. 3 d) bis h) mit den Aufrufen der Teilnehmer, die Ablage
  der Vertrauensstände Nr. 2, der Datensatz des Lebenszyklus Nr. 1, der fällige Austritt (`exitDue`), die Kennungen
  der Driving Ports (UUID-Regel) und die Quelle (`sourceId`)
- Sicht: Sequenz der Initialisierung, Zustandsdiagramm, Ablauf der Freigabe, Kennungsliste
- [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 3 und Nr. 6,
  [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) auf Bezug zur
  Initialisierung
- Pläne slice-534, slice-535, Roadmap (Diff)
- Merge: Zeilen, die `main` seit der gemeinsamen Basis hinzufügte und der Zweig vorher, je gegen das Ergebnis des
  Merges; doppelte Überschriften, Kennungen und Tabellenzeilen
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | F-1 ist für die Klasse nicht geschlossen. Die Freigabe setzt `retainedHold` allein für Paare mit einem Auftrag in `HELD`. Ein erlaubender Auftrag zur Person von S1, der bei der Freigabe noch `PENDING`, `RETRYABLE`, `IN_PROGRESS` oder `RECONCILING` ist, bleibt ohne Vorbehalt. Das trifft einen offenen Auftrag aus dem Sicherungsstand, den der Worker noch nicht erreicht hat, ebenso wie einen, dessen Ziel ausgefallen ist und der deshalb nie bis zur Prüfung kommt. Nach dem Ende der Sperre findet die Prüfung weder eine aktive Sperre noch `retainedHold`, und der Auftrag führt die erlaubende Operation ohne zweite Person aus. Das Lastenheft hält jeden offenen Auftrag des Sicherungsstands und jeden bis zur Freigabe entstandenen zurück, nicht nur die schon geprüften. Kein Fall deckt das ab (`LC-E2E-017`, `SEC-528` (d) und `GOV-E2E-064` nehmen den Auftrag von S1 als `HELD` an). | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) („gilt für die offenen Aufträge des Sicherungsstands und für jeden erlaubenden Auftrag, der im Mandanten bis zur Freigabe entsteht“), h) | `spec/specification.md` · „mit eingebundenen Identitäten bleibt jeder Auftrag `HELD`, dessen `subjectPersonIds` sich mit den Personen des“ | nein — Fall: Ziel ausgefallen, Auftrag von S1 `RETRYABLE`, Freigabe durch S1, Ziel kehrt zurück | Ausnahme der eigenen Person über Folgeauftrag umgangen |
| N-2 | MEDIUM | Die neue Lesart lässt die Löschfrist eines angewendeten, von der Sperre aufgeschobenen Austritts erst mit dem Aufheben beginnen. Das Lastenheft sagt ohne Bedingung, die Frist eines angewendeten Austritts beginne mit dem Zeitpunkt seines Eintrags, und die Spezifikation nennt das Ergebnis selbst `APPLIED`. Eine nähere Lesart widerspricht keiner der beiden Stellen: Die Sperre bleibt nach [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c), und der Übergang nach `LEFT` beim Aufheben trägt die Frist ab dem Eintrag. Mit der gewählten Lesart liegen Daten über die zugesagte Frist hinaus vor; das folgt nicht aus dem Lastenheft. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Löschfrist“ | `spec/specification.md` · „der Zeitpunkt des Eintrags gilt für einen angewendeten Austritt, den die Sperre aufschiebt, nicht“ | nein | Lesart weicht vom Wortlaut des Lastenhefts ab |
| N-3 | MEDIUM | `sourceExitDue.sourceId` ist sonst die Kennung einer Quelle, und Kennungen einer Quelle sind UUIDs in Kleinbuchstaben. Der Wert `restriction-log` ist keine UUID, und weder Datensatz noch Spalte nennen einen anderen Typ. Der Bau-Slice muss raten, ob das Feld Text wird oder ob er einen zweiten Weg baut. Eine Prüfung gegen registrierte Quellen gibt es nicht; die Lesart „keine Kennung einer Quelle“ steht im Text, die Erweiterung des Wertebereichs nicht. | Maintainability (Lücke, die ein Bau-Slice raten müsste) | `spec/specification.md` · „dann ist `sourceId` `restriction-log`, keine Kennung einer“; dazu „wie `identityId`, `unitId` und `sourceId` eine UUID“ | nein | Wertebereich eines Felds still erweitert |
| N-4 | LOW | Die Regel „plus 1 µs“ vergleicht mit dem bisherigen `since` des Datensatzes, nicht mit dem letzten Eintrag. Setzt ein nicht protokollierter Übergang (etwa nach `TEMPORARY_ABSENCE`) `since` auf eine Uhr, die hinter der vorigen Instanz liegt, kann ein späterer Eintrag `SECURITY_HOLD` vor einem früheren `HOLD_RELEASE` liegen. Das setzt eine Uhr voraus, die zwischen Instanzen um mehr als den Abstand der Handlungen zurückliegt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) | `spec/specification.md` · „liegt `now` nicht nach dem bisherigen `since`, ist `occurredAt`“ | nein | Tie-Break in sortierender Operation nicht dokumentiert |
| N-5 | INFO | Die Regel „plus 1 µs“ verschiebt `since` und damit `deletionDueAt` nur, wenn die Uhr steht oder zurückliegt, und dann um 1 µs. Einen fachlichen Zeitpunkt (Kalendertag, Frist in ganzen Tagen) ändert sie nicht spürbar. | — | `spec/specification.md` · „dieses plus 1 µs“ | — | — |
| N-6 | INFO | „Ein Paar, das erst nach der Freigabe entsteht, trägt keinen“ Vorbehalt ist die nächstliegende Lesart: Die Sperre gilt bis zur Freigabe, und ein Auftrag danach ist nicht zurückgehalten. Die Lücke liegt allein bei den vor der Freigabe entstandenen Aufträgen (N-1). | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), h) | `spec/specification.md` · „ein Paar, das erst nach der Freigabe entsteht, trägt keinen“ | — | — |

### Stand der Befunde der ersten Runde

| Befund | Stand |
|---|---|
| F-1 | offen für die Klasse: Der überholende Auftrag eines gehaltenen Paars ist gedeckt, nicht der vor der Freigabe entstandene Auftrag, der noch nicht `HELD` ist (N-1) |
| F-2 | geschlossen für die Klasse: Ein angewendeter Austritt lässt eine Sperre des Stands bestehen, `HOLD_RELEASE` bleibt ohne Wirkung, und kein anderer Eintrag hebt eine Sperre auf; Fall H2 in `LC-E2E-015`. Die neue Lesart zur Frist ist N-2 |
| F-3 | geschlossen: Die Einträge einer Identität zu Sperre, Aufheben und Austritt haben steigende Zeitpunkte, `RLA-CT-01` prüft die Ordnung, J2 in `LC-E2E-015` die stehende Uhr; Rest N-4 |
| F-4 | geschlossen: Restore-Fall mit allen Sätzen und Gegenproben der Messmethode, Zusatzdauer in Lastprofil und Leistungsbericht |
| F-5 | geschlossen: M und N (Sperre aus `LEFT` und `DELETED`), `RELINK`, unbekannter `reasonCode` und Nutzlast ohne `keyId` in `SEC-528` (b), `LC-E2E-015` je Ziel |
| F-6 | geschlossen: vier Tabellen in Rechten und Initialisierung, Mandantenregel, Umstellung, `purge`; Reihenfolge der Initialisierung gleich in der ADR, der Ablage, der Initialisierung, den Vertrauensständen und der Sicht |
| F-7 bis F-11 | geschlossen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Merge: von `main` und vom Zweig hinzugefügte Zeilen im Ergebnis | geprüft; jede fehlende Zeile ist von Hand in eine Fassung mit beiden Inhalten zusammengeführt (Audit-Liste mit `TRUST_*`, `RESTRICTION_APPLIED` und `PROVISIONING_HOLD_RELEASE`, Policy-Ausnahmen, Aktionen, `DF-24`, Komponenten der Ablage); nichts doppelt, nichts verloren |
| Doppelte Überschriften, Kennungen und Tabellenzeilen in Spezifikation, Sicht, Lastenheft und ADR-Index nach dem Merge | geprüft, ohne Befund |
| Reihenfolge der Initialisierung: Einträge ohne Mandant, je Mandant Löschprotokoll, Einschränkungsprotokoll, Vermerke, Abgleich der Vertrauensstände, Prüfoperation | geprüft, ohne Befund |
| Bezug von [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) zur Initialisierung; die Nummer 0119 ist nicht vergeben | geprüft, kein Bezug |
| Decken-Regel in den geänderten Zeilen von Spezifikation und Sicht | geprüft, ohne Befund |
| Mermaid-Kanten der Sequenz der Initialisierung, Zustandsdiagramm und Ablauf der Freigabe gegen die Spezifikation | geprüft, ohne Befund |
| Neue Kennungen im Korrektur-Commit | keine; Kennungen gegenüber `main` eindeutig |
| Hard Rule 3.5: Accepted-ADRs im Diff | unverändert; [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) ist `Proposed` |
| Roadmap und Pläne zu A-3 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Ausnahme der eigenen Person über Folgeauftrag umgangen · Lesart weicht vom Wortlaut
des Lastenhefts ab · Wertebereich eines Felds still erweitert · Tie-Break in sortierender Operation nicht dokumentiert

Die Klasse „Ausnahme der eigenen Person über Folgeauftrag umgangen“ tritt zum zweiten Mal auf. Verlangt ist die
vollständige Abdeckung: Jeder erlaubende Auftrag zur Person des Freigebenden, der vor der Freigabe entstand, bleibt
zurückgehalten, gleich in welchem Zustand er bei der Freigabe ist, samt Pflichtfall für jeden dieser Zustände.

## Verdikt

**Merge-blockierend:** ja, allein wegen N-1. N-2 und N-3 sind kleine Festlegungen, die der Architect mit N-1 zieht;
N-4 geht an slice-534. Eine weitere Nachschau findet nicht statt: Die Korrektur zu N-1 bis N-3 prüft der Verifier
von slice-535 bzw. slice-534 gegen diesen Report.

**Übergabe:** N-1 bis N-3 an den Architect, N-4 an slice-534. Dieser Report ersetzt keine Verifikation.
