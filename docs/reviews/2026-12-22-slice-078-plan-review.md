# Review-Report: slice-078 — 2026-12-22

**Review-Art:** Plan — geprüft gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** slice-078 (Plan) auf `main`, Stand `63c0ec4ae`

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

- Plan slice-078; Pläne in `in-progress/` (slice-075, slice-302, slice-317, slice-566, slice-571)
- [ADR-0021](../plan/adr/0021-workflow-engine.md), [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed, Stand `5b4a3775d` auf dem
  Zweig `adr-0074`)
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-076, SPEC-082, SPEC-279 Nr. 2 d) und Nr. 4, SPEC-388 Nr. 7 b), SPEC-432, SPEC-454 Nr. 9
- `.a-check.yml`, `erwartet.txt`, `AGENTS.md` (Hard Rules)

**Eigene Proben:** a-check v0.26.0 mit dem gepinnten Digest, Wegwerfkopie von `63c0ec4ae`. Beide Regeln mit den Zonen
des Plans und `composition_root: forbid`, aber **ohne** `strings: ignore`.

| Probe | Ergebnis |
|---|---|
| Bestand | 0 Befunde |
| K1, K2, K3, K4, S1 und S2 (`blf-engine`, `open-iam-access`) | je genau ein `construct-leak` |
| K6: Zeilenkommentar, KDoc, Textliteral | Kommentar und KDoc ohne Befund, das Literal ist ein Befund |
| S3: Worker in `blf-process-temporal` | kein Befund |
| Worker in `blf-process` importiert `ProcessStepPort` | mit der Zone des Plans kein Befund |
| derselbe Worker, zusätzlich `api.ProcessStepPort` in der Verbotsliste `blf-process-driving` | `forbidden-construct`; Bestand 0 Befunde |
| `blf-spring-boot-starter` importiert `PseudonymKeyProvider` | `construct-leak` |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan setzt `strings: ignore` an beide neue Einträge. [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f) sagt im vorlagereifen Stand: kein weiterer Eintrag bekommt den Schalter; SPEC-076 zählt die drei Ausnahmen abschließend auf. Gebaut wie geplant widersprechen sich Konfiguration und Spezifikation, und ein IAM-Modul, das `PostgresPseudonymVault` über seinen Namen als Text lädt, bleibt grün. Der Bestand braucht den Schalter nicht. | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f); SPEC-076 | slice-078 §1 „Form“, §3 Zelle K6 | ja — `make architecture-fixtures` mit K6 | Plan gegen parallele Entscheidung nicht abgeglichen |
| F-2 | LOW | Der Worker im Paket `adapter.driving` von `blf-process` darf `ProcessStepPort` nennen, ohne dass das Gate es meldet. SPEC-454 Nr. 9 und SPEC-279 Nr. 2 d) verbieten ihm das. Der Plan nennt die Lücke und gibt sie dem Review; ein Eintrag in der vorhandenen Verbotsliste schließt sie (geprobt). | SPEC-454 Nr. 9; SPEC-279 Nr. 2 d) | slice-078 §3 Satztabelle „liegt in der Zone, Ausnahme: Review“ | ja — `make architecture-fixtures` | schließbare Lücke dem Review überlassen |
| F-3 | LOW | Die Zone der ersten Regel lässt `blf-spring-boot-starter` und `blf-micronaut` aus. Beide bilden `FrameworkLifecycle` aus den Ports, die die Anwendung als Beans bereitstellt; nennt ihre Verdrahtung `PseudonymKeyProvider`, ist sie rot. `ARCH-NEG-11` verbietet das nicht. Heute haben beide keinen solchen Code. | SPEC-432 Nr. 2; SPEC-082 `ARCH-NEG-11` | slice-078 §3 „Zonen“ | ja — Probe oben | Regel weiter als ihre Festlegung |

### Fertiger Wortlaut

**F-1**, vier Stellen.

§1 „Form“, erster Satz:

> `constructs` mit Zone und `composition_root: forbid`, wie bei den Audit-Zeilen, aber ohne `strings: ignore`: Ein Name
> in einer Zeichenkette bleibt ein Befund
> ([ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f)), auch in Kotlin.
> Der Bestand nennt keinen der Namen in
> einer Zeichenkette außerhalb der Zonen (Probe vom 2026-12-22).

Zelle K6, ersetzt durch zwei Zellen:

| Zelle | Beispiel | Ausgang | Rote Mutation |
|---|---|---|---|
| K6 | IAM-Modul mit den Namen allein in Zeilenkommentar und KDoc | kein Befund | die Kommentarzeile wird Code |
| K7 | IAM-Modul mit `Class.forName` und dem vollen Namen von `PostgresPseudonymVault` als Textliteral | `construct-leak` | `strings: ignore` gesetzt |

Matrix, Satztabelle Zeile 2: „K2, K6“ wird „K2, K6, K7“.

§1 „Ausdrücklich NICHT“, Punkt zu [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md):

> Die Schalter und Zeilen aus
> [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md):
> Dieser Slice braucht sie nicht; ihre Umsetzung folgt der Annahme der ADR. Er
> hält sich an ihre Nr. 3 f) und setzt `strings: ignore` nicht.

**F-2**, Empfehlung: dritte Zeile in `.a-check.yml`, keine neue Regel. §3, nach den Zonen:

> Dazu nennt die Verbotsliste `blf-process-driving` unter `forbidden_constructs` den Namen `api.ProcessStepPort`: Der
> Worker des Kerns löst über `BackgroundWorkPort` aus (SPEC-279 Nr. 2 d)).

Matrix, neue Zelle:

| Zelle | Beispiel | Ausgang | Rote Mutation |
|---|---|---|---|
| S4 | Paket `adapter.driving` von `blf-process` importiert `ProcessStepPort` | `forbidden-construct` | Name aus der Verbotsliste entfernt |

Satztabelle, `SPEC-279` Nr. 2 d): Träger „S3, S4“. Im Nachzug der Texte entfällt dann die Grenze zum Paket
`adapter.driving` von `blf-process`, und SPEC-279 Nr. 4 zu `HEX-03` bekommt in b) nach „auch ein anderer als der des
Moduls“ den Zusatz:

> , außer `ProcessStepPort` in `blf-process` (Nr. 2 d))

`SPEC-279` steht dann im Kopf unter „geändert“. Nimmt der Verfasser F-2 nicht an, bleibt der Plan mit der benannten
Grenze zulässig.

**F-3**, Zone der ersten Regel, zusätzlich:

> `blf/adapters/driving/blf-spring-boot-starter/src/main/`, `blf/adapters/driving/blf-micronaut/src/main/` (sie
> verdrahten die Ports, SPEC-432 Nr. 2)

Zelle K5 nennt dann auch eine der beiden Integrationen. Für `ProcessStepPort` bleiben sie außerhalb der Zone, SPEC-454
Nr. 9 verbietet ihnen den Import.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang | geprüft, ohne Befund: zwei Regeln; die Audit-Regel steht mit slice-271 (`ARCH-NEG-29`, `-30`, Beispiele 33 bis 35) in `.a-check.yml`. Von den Regeln, die nach SPEC-082 noch auf eine Zeile warten, bleibt allein `ARCH-NEG-19`, mit Grund ausgeschlossen |
| Bestand ohne Fehlbefund | geprüft durch Probe und Suche in allen Hauptquellen, auch in `src/durchstich/`; ebenso die Zweige slice-075, slice-302, slice-317, slice-566, slice-571: kein Name außerhalb der Zonen |
| Zellen und Mutationen | geprüft: K1 bis K4, S1 und S2 sind rot und werden unter ihrer Mutation anders. Zonen ohne eigene Zelle (`blf-api`, Persistenz, Testkit, Durchstich) hält B1, weil der Bestand die Namen dort nennt |
| Startbedingung | geprüft, ohne Befund: slice-075 in `done/` ist nötig (derselbe Absatz in SPEC-082, `.a-check.yml`, Reviewer-Skill). Die Bedingung zu `.a-check.yml` fängt auch die spätere Umsetzung von [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) |
| Nummern | geprüft: 42 und 43 sind frei; [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 6 weicht auf die nächsten aus |
| Rest beim Review | geprüft: Lesepfad innerhalb von `blf-engine` und `blf-security`, Zugriffe ohne Namen (inferierter Typ, weitergereichtes Objekt), gespiegelter Pfad `komposition`, dazu das Paket aus F-2. Der Plan nennt alle |

Nicht gefahren: `make gates`, `make architecture-fixtures`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Plan gegen parallele Entscheidung nicht abgeglichen · schließbare Lücke dem Review
überlassen · Regel weiter als ihre Festlegung

## Verdikt

**Merge-blockierend:** ja — F-1. Mit dem Wortlaut zu F-1 ist der Plan startreif, sobald slice-075 in `done/` liegt.
F-2 und F-3 blockieren nicht.

**Übergabe:** Findings gehen an den Planner. Eine Nachschau ist nicht nötig, wenn er den Wortlaut zu F-1 übernimmt.
