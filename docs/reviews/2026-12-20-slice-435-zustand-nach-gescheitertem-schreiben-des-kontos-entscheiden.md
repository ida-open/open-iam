# Review-Report: slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden — 2026-12-20

**Review-Art:** Code

**Gegenstand:** slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden, Hauptzweig-Basis `f80f31f2d` mit
Änderungen an OrderProcessor, OrderStateMachine, Kontofällen, Testbindung, Abdeckungsmatrix, Stempeln und Plan §7.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- Slice-Plan §1–3 und §7, Festlegung F43 aus slice-558.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), SPEC-119 Nr. 3, SPEC-210, SPEC-253 Nr. 10 c), SPEC-441
  Nr. 2 d) und e), Architektur-Sicht Provisionierung.
- [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5, AGENTS.md §§3–6,
  Harness-Konventionen und Reviewer-Skill.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Ein einzelner Serialisierungskonflikt beim Speichern von VERIFIED verbraucht eine lesende Wiederholung und kann an deren Grenze den bereits passenden Auftrag quarantänisieren. Beim Speichern des Folgezustands beendet derselbe Konflikt den Lauf sofort mit PERSISTENCE_UNAVAILABLE. Beide Stellen überspringen die Wiederholung der betroffenen Transaktion im Transaktionsbudget. | SPEC-441 Nr. 2 e), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) | OrderProcessor.kt · `verifiedNotWritten(failure)`, `persistence { writeTransition(retry) }` | Ja, mit je einem einmaligen CONFLICT an beiden Schreibstellen in `make test`. | Transaktionskonflikt verbraucht falsches Wiederholbudget |
| F-2 | HIGH | Nach UNAVAILABLE beim Schreiben von VERIFIED und erfolgreichem Speichern des Folgezustands kehrt runDue mit einem bearbeiteten Auftrag zurück. Die Folgepersistenz hält den Wiederanlauf fest, der Aufrufer erhält aber den vorgeschriebenen Fehlercode für den ausgefallenen Port nicht. | SPEC-441 Nr. 2 d) und e), SPEC-253 Nr. 10 c) | OrderProcessor.kt · `verifiedNotWritten(failure)` und `return true` in process | Ja, im bestehenden UNAVAILABLE-Fall zusätzlich Worker-Ergebnis und lastFailure prüfen. | Persistenzausfall als erfolgreicher Lauf gemeldet |
| F-3 | LOW | Der Fall zum abgebrochenen ACCOUNT_REPLACED nennt den Auftrag unverändert. Er prüft gerade dessen Wechsel nach RECONCILING. | AGENTS.md §3.7 | KontoEigentumTest.kt · `bleiben account, Paar und Auftrag unverändert` | Nein, Beschreibung gegen Assertion lesen. | Test belegt nicht was sein Name sagt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zustandsentscheidung | Der laufende Versuch trägt writeSent. Ein bereits abgleichender Auftrag bleibt nach Rollback in RECONCILING. Vorab-Abgleich, bleibender Fehler und Quarantänegrenze haben eigene Assertions. |
| Teilwirkung und Fencing | Auftrags-CAS, Konto, Paar und Audit teilen die Transaktion. Erst nach Rollback schreibt die Folgetransaktion mit derselben leaseVersion und version. Ein vom neuen Lease-Inhaber überholter CAS endet vor Konto und Ereignis. |
| Unbestätigter Commit | OUTCOME_UNKNOWN bei VERIFIED verlässt store vor der Folgepersistenz. Der Fall simuliert eine verlorene Bestätigung nach tatsächlichem Commit und prüft Fehlercode, Konto, Auftragszustand und Zielschreiben. |
| Belege | §7 benennt beide beobachteten Mutationsausgänge. Testbindung, Matrix und Stempel sind im Diff. Gate- und Mutationsläufe stammen aus der Implementer-Übergabe. Der Reviewer hat den festen Stand gelesen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Transaktionskonflikt verbraucht falsches Wiederholbudget · Persistenzausfall als
erfolgreicher Lauf gemeldet · Test belegt nicht was sein Name sagt

## Verdikt

**Merge-blockierend:** ja, F-1 und F-2 betreffen das Ergebnis des Provisionierungslaufs und die Quarantäneentscheidung.

**Übergabe:** Implementer zur Korrektur der Persistenzfehlerbehandlung und der Fallbeschreibung, anschließend Nachschau.
