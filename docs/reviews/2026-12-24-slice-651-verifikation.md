# Verifikation: slice-651, Entzug aus dem Stand des Ereignisses — 2026-12-24

**Review-Art:** Verifikation — geprüft gegen Plan, DoD, Spezifikation und Entscheidungen (Modul 11).

**Gegenstand:** slice-651, Zweig `slice-651` am Stand `6e76fde28`, Diff ab `f99b4e156`.

**Rolle:** Verifier · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei.

**Eingangs-Kontext:**

- Plan von slice-651; dazu die Pläne von slice-296, slice-297, slice-642, slice-643, slice-648, slice-652 und slice-703
- [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- SPEC-123, SPEC-124, SPEC-340 Nr. 3 d) und 7 a), SPEC-401 Nr. 4 a) (6) und (7), c) bis h), SPEC-402 Nr. 7 d),
  SPEC-457 Nr. 5 a), SPEC-462 Nr. 2 c) und 3
- Protokolle und Mutationslisten des Implementers. Das parallele Review ist nicht gelesen.

## Ergebnis

Der Code erfüllt beide Liefer-Punkte. Vor der Closure fehlt ein Testbeleg: Kein Fall hält, dass ein Entzug **hinter
einem anderen Befehl** nicht wirkt (V-1). Die übrigen Befunde sind klein und betreffen Belege und Plan.

## DoD

| Punkt | Ergebnis | Beleg |
|---|---|---|
| Befehl | im Code erfüllt, Beleg unvollständig | V1, V3 bis V12; für „jeder andere Befehl von O“ fehlt der Fall mit einem Entzug dahinter (V-1); der Satz ist weiter als die Abgrenzung (V-4) |
| Regelschritt | erfüllt | V2 bis V6, V8, V10 bis V13; `decisionId` ist nicht an die Auswertung gebunden geprüft (V-2) |
| Zellen, rote Mutationen, Satztabelle | teilweise | alle Zellen haben ihren Fall, die Mutationen des Plans sind rot; offen V-1 und V-3 |
| `@spec` und Matrix | erfüllt | beide neuen Klassen tragen Kennungen; `make spec-abdeckung`: 0 Befunde |
| `make stempel-check` | auf dem Zweig ohne Befund | letzte Zeile in `make gates`: „Selbstprobe und Stempel gueltig“ |
| `make gates` | erfüllt auf dem Zweig | Exit 0; der Nachweis unter `.harness/state/` nennt `6e76fde28` und dessen Baum |
| `make e2e-embedded`, `make keycloak-e2e-embedded` | ausstehend | laufen nach dem Einmischen von `main`; kein Mangel |
| Review, Closure-Notiz, Register, Risiken, Paarungen | offen | Closure-Pflichten |

**Kritikalität:** Sicherheitskritisch sind V4 und V9: Eine Verletzung vergäbe eine Rolle oder höbe ein Verbot zu
Gunsten eines Urhebers auf. V1 bis V3 sind es ebenso, denn eine bestehen gebliebene Rolle ist eine unzulässige
Berechtigung. Korrektheitskritisch sind V5 bis V8 und V10 bis V13: Eine Verletzung entzöge zu Unrecht, verlöre einen
Schritt oder eine Folgeinstanz. Die `decisionId` in V2 und V13 ist für sich eine Diagnoseangabe.

## Zellen

Ohne Angabe liegt der Fall in `ProcessUndeterminedAttributeTest`; „Stand“ ist `ProcessUndeterminedReadStandTest`.

| Zelle | Fall | Urteil |
|---|---|---|
| V1 | „fälliger Entzug wirkt aus dem Stand des Ereignisses“ für beide Befehle; E2E „… hält den Entzug nicht auf“ mit `END_ASSIGNMENT` | belegt |
| V2 | „fälliger Regelschritt hält das Resultat …“, „Regelschritt hält auch die früheren Resultate …“; E2E wie V1 | belegt, siehe V-2 |
| V3 | „Wegwechsel führt über Regel und Warteschritt zum Entzug“, „der Weg des Ereignisstands endet am nächsten Befehl“ | belegt für `WAIT_FOR_TIMER`, siehe V-3 |
| V4 | „ohne Entzug auf dem Weg des Ereignisstands …“, sechs Läufe; E2E „… vergibt keine Rolle“ | belegt, soweit kein Entzug folgt; siehe V-1 und V-5 |
| V5 | „ein auch beim Ereignis unbestimmtes Attribut …“, „der Fehler des Ereignisstands geht dem des gesperrten vor“ | belegt |
| V6 | „ohne leere Liste …“, „Regelschritt eines anderen Auslösers …“ | belegt |
| V7 | „unmittelbar gelesenes Attribut …“, „unbestimmter Wert in einem Feld von properties …“; `ProcessStepEvaluationTest` | belegt |
| V8 | „ein anderer Fehler des gesperrten Stands …“, „ein Fehler der Vorbereitung …“, „fehlende Grundlage …“ | belegt |
| V9 | „eigener Vorteil eines Urhebers …“; Stand „der eigene Vorteil des letzten Urhebers …“ | belegt |
| V10 | „hinzugekommene betroffene Person …“; der nicht betroffene Dritte in V1 und V2 | belegt |
| V11 | „Auswertungen enden vor der ersten Schreibung“ | belegt |
| V12 | Stand, drei Fälle: Zielobjekt und Kante, gelesene und nicht gelesene Urhebermenge | belegt |
| V13 | „Regelschritt mit Ergebnis …“, „Ergebnis unter der Sperre …“ | belegt, siehe V-2 |
| K1 | `CandidateOriginStructureTest`, Bildungsorte `originalCandidate` und `choose` | belegt |

### Abweichungen, die der Implementer nennt

| Abweichung | Urteil |
|---|---|
| E2E zu V1, V2 und V4 schreibt den unbestimmten Wert direkt | zutreffend, in Plan und `harness/sensors/durchstich.md` genannt. Dass die Berechnung einen eigenbegünstigenden Wert als unbestimmt speichert, belegt `MutationRightsBackgroundPostgresTest`, „bei einer bestehenden regulären Rolle …“. Kein Fall fährt beides hintereinander; tragbar, denn der Prozess liest nur den gespeicherten Wert |
| V4 mit `INVOKE_ACTIVITY` und `EMIT_EVENT` nicht herstellbar | zutreffend: `RulePackageReader` führt beide in `NOT_SUPPORTED_STEPS`, `Step` hat sie nicht. Der Träger fehlt (V-5) |
| V6 mit `ObjectChanged.v1` nicht herstellbar | zutreffend: Der einzige Objektauslöser ist `ObjectChanged.v2`. `RoleAssignmentChanged.v1` prüft dieselbe Bedingung |

## Plan gegen Diff

Der Diff enthält nichts, was §1 ausschließt; die Spezifikation ist unverändert, wie der Kopf des Plans sagt. Nutzertexte
und Sensor-Beschreibungen stimmen mit dem Bau überein. Zu den Dateien in §3 siehe V-6. Ein Probe-Merge mit `main`
(`b3573b461`) hat keinen Konflikt.

## Läufe

Aus den Protokollen des Implementers, nicht selbst gefahren:

| Lauf | Commit | Exit | Nachgesehen |
|---|---|---|---|
| `make test` | `24bc6682e` | 0 | neue Klassen mit 20 und 4 Fällen, ohne Fehler und ohne übersprungene, auf JDK 21 und 25 |
| `make contract-test`, `make integration-test` | `24bc6682e` | 0 | Stempel `PASS` |
| `make spec-abdeckung` | `24bc6682e` | 0 | 0 Befunde |
| `make gates` | `6e76fde28` | 0 | Nachweis gleich Stand und Baum |

Nach `24bc6682e` ändern sich allein Stempel, Matrix und Plan.

**Mutationen des Implementers:** Die Ergebnislisten sind gelesen; zu jeder Zelle V1 bis V13 gibt es rote. Die eine
grüne zur nicht gelesenen Urhebermenge (V12) ist nach einer Schärfung des Falls in `24bc6682e` rot.

**Eigene Mutationen**, Wegwerfkopie von `6e76fde28`, Ausgangslauf grün:

| Nr. | Mutation | Ergebnis |
|---|---|---|
| P01 | O führt nie zu einem Entzug | rot |
| P02 | `WAIT_FOR_TIMER` beendet die Suche (V3) | rot |
| P03 | die Suche überspringt andere Befehle bis zum Entzug | **grün**, siehe V-1 |
| P04 | der zweite Kandidat liest neu (V12) | rot |
| P05 | der Regelschritt wertet N nicht als Kandidaten aus (V12) | rot |
| P06 | `UNDETERMINED_ATTRIBUTE` auch mit N zulässig | rot |
| P07 | `UNDETERMINED_ATTRIBUTE` verdrängt `ADDED_IDENTITY` (V10) | rot |
| P08 | O mit den Urhebern der Instanz (V9) | rot |
| P09 | ein Eintrag in `originalState` gilt als leere Liste (V6) | rot |
| P10, P11 | beliebige `decisionId` am Regelschritt ohne Wahl | **grün**, siehe V-2 |
| P12 | `WAIT_FOR_EVENT` beendet die Suche | **grün**, siehe V-3 |

Die vier grünen liefen danach gegen alle Fälle von `blf-process` und die Klassen `*Process*` und `*Candidate*` aus
`blf-testing`: weiter grün.

## Findings

### V-1 — MEDIUM — Kein Fall mit einem Entzug hinter einem anderen Befehl

**Quelle:** DoD „Befehl“: „Jeder andere Befehl von O bleibt ein gescheiterter Versuch“; SPEC-401 Nr. 4 a) (7), „der
nächste Befehl von O“.
**Stelle:** `ProcessUndeterminedAttributeTest.kt:284`; Bedingung in `ProcessStandwahl.kt`, `revocation`.

V4 verlangt ausdrücklich, dass auf dem Weg von O kein Entzug folgt. Die Bedingung `is Step.ApplyCommand` hält damit
niemand: Sucht der Kern stattdessen den nächsten **Entzug**, überspringt er still eine Zuweisung oder Änderung und
entzieht. Alle Fälle bleiben grün (P03). Der Code am Stand ist richtig: Ein Probefall mit `ASSIGN_ROLE` bzw.
`UPDATE_OBJECT` vor dem Entzug, je am Regelschritt und am Befehl, ist grün und unter P03 rot. Der Punkt ist
korrektheitskritisch und braucht seinen Beleg; slice-703 baut auf derselben Suche auf.

**Vorschlag:** Den Probefall als Lauf von V4 übernehmen: Schritte `pruefen`, `BRANCH` (`END` / `ziel`), `ziel`,
`entzug`; `k` wird nach dem Ereignis unbestimmt; Erwartung `assertFailedAttempt`. Zelle V4 entsprechend ergänzen.

### V-2 — LOW — `decisionId` ist nicht an die Auswertung gebunden geprüft

**Quelle:** Plan V2 und V13, „mit `decisionId`“.
**Stelle:** `ProcessUndeterminedAttributeTest.kt:195` und `:598`.

`assertHeldWithoutChoice` vergleicht Ergebnis, `processBasis` und Urheber, nicht die `decisionId`. V2 prüft nur, dass
sie von der späteren abweicht. Eine beliebige Kennung bleibt grün (P10, P11).

**Vorschlag:** In beiden Fällen die Kennung mit der vergleichen, die die gestellte Auswertung für `pruefen` lieferte.

### V-3 — LOW — Warten auf ein Ereignis ist nicht gefahren

**Quelle:** SPEC-401 Nr. 4 a) (7), „auch hinter Warteschritten“.
**Stelle:** `ProcessUndeterminedAttributeTest.kt:224`.

V3 fährt allein `WAIT_FOR_TIMER`. Beendet `WAIT_FOR_EVENT` die Suche, bleibt alles grün (P12), und der Entzug fiele aus.
Der Code behandelt beide gleich.

**Vorschlag:** V3 um einen Lauf mit `WAIT_FOR_EVENT` ergänzen.

### V-4 — LOW — DoD-Satz „Befehl“ ist weiter als die Abgrenzung

**Stelle:** Plan von slice-651, §2, Zeile 105.

Der Satz gilt ohne Bedingung. §1 schließt Instanzen mit eigenen Einträgen und ohne Liste aus, und der Code verlangt die
leere Liste. Der Befund betrifft die DoD, nicht den Code.

**Vorschlag:** „… bei leerer Liste `originalState` …“ einfügen.

### V-5 — LOW — Kein benannter Träger für V4 hinter `INVOKE_ACTIVITY` und `EMIT_EVENT`

**Stelle:** Plan von slice-651, §3, Zeile 197, und die Zeile „nächster Befehl“ der Satztabelle.

Der Plan nennt „den Slice, der die Schrittart einführt“. Das sind slice-296 und slice-297; keiner führt den Lauf. U2 in
slice-703 und Z13 in slice-648 prüfen verwandte Fälle mit anderer Erwartung. Die Satztabelle nennt für diesen Satz
weiter V4 als Beleg.

**Vorschlag:** Den Lauf in slice-296 und slice-297 eintragen und in der Satztabelle als Ausnahme mit beiden Kennungen
führen.

### V-6 — INFO — Dateitabelle in §3 und Diff weichen ab

Nicht in der Tabelle, aber geändert: `OriginalStateFixture.kt`, `ProzessRechteFixture.kt` und
`CandidateOriginStructureTest.kt`; das letzte nennt K1. Genannt, aber unverändert: `ProcessStandwahlTest.kt`,
`ProcessWegwechselTest.kt`, `CandidateReadStandTest.kt` und `harness/README.md`. Für `harness/README.md` ist das
richtig: Die Zeilen decken die neuen Fälle ab.

## Grenzen dieser Verifikation

- Die E2E-Targets sind nicht gefahren; `ProzessStandwahlPostgresTest` lief beim Implementer mit 12 Fällen ohne Fehler,
  allerdings vor `24bc6682e` und nicht als ganzes Target.
- Nebenläufigkeit an der Datenbank zwischen beiden Kandidaten ist nur mit gestellten Speichern belegt (V12).

## Verdikt

**Bestätigt mit einer Auflage:** V-1 vor der Closure schließen. V-2 bis V-5 sind klein und im selben Slice behebbar.
Eine neue Verifikationsrunde braucht es nicht; der ergänzte Fall und seine rote Mutation genügen als Beleg.
