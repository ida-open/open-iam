# Review-Report: slice-582, Spezifikation und Plan — 2026-12-22

**Review-Art:** Design (Spezifikation gegen Lastenheft und ADRs) und Plan (gegen Lastenheft, Spezifikation und ADRs).

**Gegenstand:** (A) Spezifikation, `616320a91..5025b4694`, Zweigstand, nicht auf `main`; (B) Plan slice-582 mit den
Änderungen an slice-354 und slice-523, Commit e5e56005b; der spätere Commit b63a86fcf ändert am Plan slice-582 allein
Verweise auf slice-571

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h), l) und m),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
- [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6,
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)
- SPEC-386 Nr. 1 bis 5, 8 und 9, SPEC-388 Nr. 1, SPEC-402 Nr. 1 bis 9, SPEC-403 Nr. 4, SPEC-404, SPEC-226, SPEC-304
- Bericht zur Neuberechnung mit unbekannten Urhebern vom 2026-12-22; Pläne slice-582, slice-354, slice-523
- Hauptcode und Tests, die `RightsChange` bilden oder den Vertrag des Guards prüfen
- `AGENTS.md` (Hard Rules)

Alle Befunde stammen aus dem Lesen. Es lief kein Gate, kein Test und keine Mutation, auch nicht `make docs-check-host`
auf dem Stand der Spezifikation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan führt `SPEC-388` Nr. 1 b) als „gelesen, nicht geändert“ und stellt Fragen, die `5025b4694` beantwortet. Frage 1 sagt außerdem, der Guard weise `PROCESSING` mit `unknown` mit `POLICY_UNAVAILABLE` ab. So gebaut bliebe jeder erlaubte Entzug eines Prozesses mit `unknown` stehen, und das Ergebnis widerspräche Nr. 1 b) (2). Was slice-582 bei `PROCESSING` übergibt und was der Guard bis slice-354 antwortet, sagt der Plan nicht. | SPEC-388 Nr. 1 b) (2) | slice-582 Kopf, §1, §4, §6 Frage 1 bis 3 | nein — Lesen | Plan auf überholtem Stand der Spezifikation |
| F-2 | MEDIUM | Der Vertragsfall `RCG-CT-01` fehlt in DoD, Matrix und Dateitabelle. Es fehlen auch die Dateien, die er und die neue Pflichtangabe verlangen: Vertrag, Aufbaumittel, Double, Katalog, Anwenderdokumentation. Ein eigener Guard, der `unknown` übergeht, bestünde den Vertrag weiter. Der ausgelieferte `ModelRightsChangeGuard` läuft heute gar nicht durch den Vertrag, allein das Double. | SPEC-304 (`RCG-CT-01`), SPEC-388 Nr. 1 | slice-582 §2, §3 | ja — `make test`, `make contract-test` | gekoppelte Datei fehlt im Plan |
| F-3 | MEDIUM | Neue Sätze haben keine Zelle: `unknown` in einem anderen `context` ist `IllegalArgumentException`; leere `actors` ohne `unknown` ergeben `Allow`; `onlyBy`, `checked` und `exemptAt` nehmen neben `unknown` niemanden aus; jede gelesene Identität zählt zum Aufwand. P10 nimmt einen bekannten Urheber ohne Ausnahme. Ein Guard, der bei `onlyBy` die Prüfung auslässt, bliebe grün und ließe den Vorteil wieder durch. | SPEC-386 Nr. 3, SPEC-388 Nr. 1 b), SPEC-392 | slice-582 §3 Matrix P, Satztabelle | ja — `make test` | Satz ohne Zelle |
| F-4 | LOW | slice-354 führt die Festlegung in der Spezifikation noch als Liefer-Punkt 1 und als Dateizeile „update“; sie ist mit `5025b4694` erledigt. `RCG-CT-02` und `POL-E2E-057` (a), (b), (d) nennt kein Plan. Der Start hängt am ersten Erzeuger von `unknown`, der seit slice-315 auf `main` liegt. | SPEC-402 Nr. 8, SPEC-304, SPEC-399 | slice-354 §1 bis §4 | nein — Lesen | Plan auf überholtem Stand der Spezifikation |
| F-5 | LOW | slice-523 verweist auf eine offene „Frage 3“ und nennt weder die Pflichtangabe `unknown` in `DerivedEffectGuard.check` noch `POL-E2E-057` G, H und (c). | SPEC-404 Nr. 4 und Nr. 7 | slice-523 §2 | nein — Lesen | Plan auf überholtem Stand der Spezifikation |
| F-6 | LOW | „Kennt der Aufrufer die Urheber nicht, sagt das allein `unknown`, nie die leere Liste“ passt nicht zu SPEC-402 Nr. 2: `OPERATION` ohne bekannten Principal führt leere `actors` ohne `unknown`, und nach `CAU-E2E-21` gelingt die Zuweisung dann. Das Verhalten bestand schon vor dem Diff; der neue Satz beschreibt es nur nicht richtig. | SPEC-402 Nr. 2, Nr. 5 und Nr. 6 | SPEC-388 Nr. 1 b), Absatz nach (3) | nein — Lesen | zwei Stellen derselben Festlegung ohne Abgleich |

### Fertiger Wortlaut

**F-1**, Kopf, statt „`SPEC-388` Nr. 1 b) — gelesen, nicht geändert“:

> `SPEC-388` Nr. 1 a) und b) (1) und (3) · `SPEC-392` · `SPEC-304` (`RCG-CT-01`)

§1, Absatz „Angabe `unknown`“:

> **Angabe `unknown`:** Dieser Slice führt sie in `RightsChange` ein (`SPEC-388` Nr. 1 b)). Jeder Aufrufer nennt den
> Wert derselben `CauseSet`, aus der `actors` stammt, auch `ObjectMutationRights` und `AssignmentGate`; keiner setzt
> fest `false`. Gebaut werden hier (1) und (3). Bei `PROCESSING` ändert der Guard sein Verhalten nicht und weist
> `unknown` nicht ab; die Antwort nach (2) und `RCG-CT-02` baut slice-354 unmittelbar danach.

§1, Punkt „Keine Nacharbeit …“, zweiter Halbsatz:

> — es gibt kein Release, der Weg liegt erst seit dem 2026-12-22 auf `main`, und der frühere Wert ist nicht bekannt.
> Entwicklungsbestände mit einem Restore seit diesem Tag werden neu aufgesetzt.

§4, Einplanung, Satz 1:

> Die Festlegung zu `unknown` (`SPEC-388` Nr. 1 b), `SPEC-386` Nr. 3, `RCG-CT-01`) steht auf `main`.

§6: Die drei Fragen entfallen. Frage 1 und 3 beantwortet die Spezifikation, Frage 2 der Punkt in §1.

In der Satztabelle:

> | `SPEC-388` Nr. 1 b) (2), `RCG-CT-02` | Ausnahme: slice-354; bis dahin bleibt das Verhalten bei `PROCESSING` gleich,
> vorhandene Fälle zu `END_ASSIGNMENT` und `DELETE_RELATION` |

**F-2**, Liefer-Punkt 1, Zusatz am Ende:

> `RCG-CT-01` besteht gegen das Double und gegen `ModelRightsChangeGuard`.

Neue Zeilen der Dateitabelle:

> | `blf/testing/blf-testing/src/main/` (`RightsChangeGuardContract.kt` mit `RightsModels`) | update | `RCG-CT-01` (a)
> bis (j); Aufbaumittel für Attribut, Bedingung und Rolle |
> | `blf/testing/blf-testing/src/testFixtures/` (`MemoryRightsGuard.kt` mit Modellen und Defekten) | update | Double
> wertet `unknown` aus; je Gegenprobe ein Defekt |
> | `blf/testing/blf-testing/src/test/` (`PolicyMemoryContracts.kt`, `ContractGateTest.kt`,
> `ModuleScopeViolationTest.kt`), `tools/repo/ports/module.tsv` | update | Pflichtfall `RCG-CT-01` im Katalog |
> | `blf/core/blf-policy/src/test/` (`RightsChangeGuardTest.kt`, Vertragslauf) | update, neu | Erzeuger der neuen
> Angabe; `ModelRightsChangeGuard` durch den Vertrag |
> | `tools/repo/ports/signaturstand.txt` | update | mit `make port-signaturen-schreiben` |
> | `docs/user/eigenen-adapter-schreiben.md`, `harness/sensors/contract-test.md` | update | Fall `RCG-CT-01`, neue
> Aufbaumittel, Pflichtangabe `unknown` |

**F-3**, neue Zellen:

> | P16 | `unknown` mit `COMMAND`, `PROCESS_REQUEST_DECISION` und `CONFIRM_UNDETERMINED`, je mit und ohne aktives
> Modell | `IllegalArgumentException` ohne Kennungen und ohne Datenzugriff | U, V | `unknown` in jedem `context`
> angenommen; Prüfung erst nach dem Modell |
> | P17 | keine Handelnden, kein `unknown`; eine Identität gewinnt | `Allow` mit leerer Menge | U, V | leere Liste gilt
> als unbekannt |
> | P18 | `unknown` neben einem bekannten Urheber, dessen Identität gewinnt, je mit geltendem `onlyBy`, mit `checked`
> und mit `exemptAt`; Gegenfall je ohne `unknown` | `OWN_ADVANTAGE_REJECTED`; Gegenfall `Allow` | U; V für `onlyBy` |
> die Ausnahme des Eintrags gilt trotz `unknown`, je Angabe eine |

P12, Eingang:

> `unknown`; Suche mit bekannter Zahl gelesener Identitäten, Aufwand genau an der Grenze; eine Identität mehr

P12, rote Mutation:

> gelesene Identitäten zählen nicht zum Aufwand

Satztabelle:

> | `SPEC-386` Nr. 3 „bleibt `P` jede Identität; kein `onlyBy`, `checked` oder `exemptAt`“ | P10, P18 |
> | `SPEC-386` Nr. 3 „Sind `actors` leer und fehlt `unknown`“ | P17 |
> | `SPEC-386` Nr. 3 „jede dabei gelesene Identität“, `SPEC-392` | P12 |
> | `SPEC-388` Nr. 1 a) „`unknown` hat keine Position“ | P15 |
> | `SPEC-388` Nr. 1 b) Herkunft der Angabe | W1, W2 |
> | `SPEC-388` Nr. 1 b) (1) | P1, P10 |
> | `SPEC-388` Nr. 1 b) (3) | P16 |
> | `SPEC-304` `RCG-CT-01` | Vertragsfall (a) bis (j), Double und `ModelRightsChangeGuard` |

**F-4**, slice-354: Liefer-Punkt 1 entfällt, die Zeile `spec/specification.md` wird „read“. Neu in der DoD:

> - [ ] `RCG-CT-02` besteht gegen das Double und gegen `ModelRightsChangeGuard`; `POL-E2E-057` (a), (b) und (d) laufen
>   in `make e2e-embedded`, auch mit eigener Policy. Jede dort genannte Gegenprobe wird rot.

§4, Start:

> slice-582 liegt in `done/`; dieser Slice folgt unmittelbar, weil slice-315 `unknown` bereits erzeugt.

**F-5**, slice-523, Liefer-Punkt 2, statt „Frage 3 dort klärt den Vertrag“:

> der Vertrag führt `unknown` als Pflichtangabe nach `SPEC-404` Nr. 7. `POL-E2E-057` G, H und (c) laufen hier

**F-6**, letzter Satz des Absatzes nach (3):

> Kennt der Aufrufer die Urheber nicht, sagt das allein `unknown`, nie die leere Liste; ausgenommen ist `OPERATION`
> ohne bekannten Principal, die nach SPEC-402 Nr. 2 leere `actors` ohne `unknown` führt.

## Antworten auf die gestellten Fragen

- **Schließt die Regel die Lücke?** Ja, für die Rechte bei der Neuberechnung. Gemischte Mengen, `onlyBy`, `checked` und
  `exemptAt` deckt SPEC-386 Nr. 3, belegt durch `RCG-CT-01` (b) und (e). Für `checked` und `exemptAt` belegt es allein
  P18. Ohne aktives Modell ist nichts rechterelevant. Mit eigener Policy entfällt die Prüfung der Rechte für bekannte
  wie für unbekannte Urheber; Konten und Zuordnungen prüft SPEC-404 dennoch, gebaut erst mit slice-523.
- **Ist die leere Liste ohne `unknown` sicher?** Weitgehend. `CauseSet` lässt sie allein bei `DRIFT` und `OPERATION` zu,
  und ohne Standardwert muss jeder Aufrufer die Angabe nennen. Ein Fall bleibt: Eine Übergabe durch den Betreiber ohne
  `changedBy` gilt als Handlung ohne Urheber (F-6). Das legt SPEC-402 seit Längerem so fest. Ob es vor
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) besteht, ist eine eigene Frage an den Architect
  und nicht Teil dieses Diffs.
- **Ist die engere Prüfung bei entziehenden Prozessbefehlen gedeckt?** Ja. Ein Entzug kann unmittelbar nur ein Verbot
  entfallen lassen oder neuen Bedarf an Konten auslösen; beides hält SPEC-402 Nr. 8 auf. Folgen über berechnete Werte
  prüft deren Berechnung gegen jede Identität. Bei Verboten ist die Regel strenger als das Lastenheft verlangt.
- **Ist „keine Regel für schon geschriebene Werte“ tragbar?** Ja, solange es kein Release gibt. Der Plan hält es fest
  (F-1).
- **Zusätzlicher Lauf von `make e2e-embedded`?** Die bedingte Regel der DoD genügt. Der Plan ändert Schema und
  Startdaten, und E1 bis E5 brauchen das Target ohnehin; ein voller Lauf vor dem Review ist deshalb sinnvoll.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft und ADRs gegen A | geprüft, ohne Befund: kein Widerspruch zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h), l), m), zu [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 oder [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) |
| Decken-Regel | geprüft, ohne Befund: Diff und Historie der Spezifikation nennen weder ADR noch Slice |
| Prüfform | geprüft, ohne Befund: Jede neue Zusage hat `RCG-CT-01`, `RCG-CT-02` oder `POL-E2E-057` mit Gegenproben. `checked`, `exemptAt` und die gezählten Identitäten nennt kein neuer Fall der Spezifikation; sie sind mit P18 und P12 prüfbar |
| Fälliges Löschen und Fristen mit `unknown` | geprüft, ohne Befund: Zeitgesteuerte Übergänge sind keine Handlung (SPEC-386 Nr. 2) und von SPEC-404 Nr. 2 ausgenommen; die Löschfrist entfernt kein Objekt. Das Löschprotokoll läuft ohne Guard. `IllegalArgumentException` nach (3) trifft diese Wege nicht |
| Bestätigen | geprüft, ohne Befund: SPEC-403 Nr. 4 weist ein unbestätigtes `unknown` vor der Prüfung ab; verglichen wird allein die bestätigende Person |
| Erzeuger von `RightsChange` | geprüft, ohne Befund: Der Hauptcode hat drei (`RecalculationRightCheck`, `ObjectMutationRights`, `AssignmentGate`), der Plan nennt sie; den vierten im Testkit nennt F-2 |
| Umfang des Plans | geprüft, ohne Befund: drei Liefer-Punkte, auch mit F-2 und F-3 |
| Startbedingung | geprüft, ohne Befund: slice-571 ändert denselben Speichervertrag, dessen Double und die DDL-Fixtures; das Warten ist begründet |
| Suche nach weiteren Stellen | `RightsCheckContext`, `CONFIRM_UNDETERMINED`, `DELETE_DUE`, `OPERATION`, `CAUSES_MISSING`, `changedBy`, `END_ASSIGNMENT`, `DELETE_RELATION`: außer F-6 keine abweichende Stelle |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Plan auf überholtem Stand der Spezifikation · gekoppelte Datei fehlt im Plan · Satz
ohne Zelle · zwei Stellen derselben Festlegung ohne Abgleich

## Verdikt

**Merge-blockierend:** Spezifikation nein; F-6 geht an den Verfasser und hält den Merge nicht auf. Plan ja: F-1, F-2 und
F-3. Mit dem Wortlaut oben und der Spezifikation auf `main` ist er für die Einplanung bereit; der Bau beginnt nach
slice-571. F-4 und F-5 halten slice-582 nicht auf, müssen aber vor dem Start von slice-354 und slice-523 erledigt sein.

**Übergabe:** F-1 bis F-5 gehen an den Planner, F-6 an den Verfasser der Spezifikation; die Finding-Klassen gehen in die
Slice-Closure §7. Der Report ersetzt keine Verifikation.
