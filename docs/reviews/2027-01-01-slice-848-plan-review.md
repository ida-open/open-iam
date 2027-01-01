# Review-Report: slice-848 (Plan) — 2027-01-01

**Review-Art:** Plan — Prüfung gegen Spezifikation, ADRs, Hard Rules und den Code, den der Plan verschiebt.

**Gegenstand:** Patch mit `slice-848-datenhaltung-und-regelkatalog-der-basiskomposition-herausloesen` und den
zugehörigen Zeilen der Roadmap (`wave-020-basiskomposition-in-bausteinen`) gegen `fb1b34dc0`.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 (`6116ac154`) · **Modell:** claude-opus-5-6 · **Datum:**
2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen — es zitiert den Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- Slice-Plan und Roadmap aus dem Patch; die Pläne `slice-842`, `slice-843`, `slice-845`, `slice-661`, `slice-833`
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md); `SPEC-283`, `SPEC-336`,
  `SPEC-382` Nr. 10, `SPEC-428`, `SPEC-542` Anm. 10
- [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
- `AGENTS.md` §3 und §4, `harness/conventions.md`
- Code: `Basiskomposition.kt`, `ReferenceModuleRegistry.kt`, `Freigabe.kt`, `RulePackageCatalog`, `StaticCatalog`, die
  drei E2E-Klassen, die Startfälle der Unit-Stufe, der Prozessnachweis, `.a-check.yml`

Gelaufen ist allein das Doku-Werkzeug auf dem angewendeten Patch (Exit 0, kein Befund), direkt aufgerufen:
`make docs-check-host` brach in der Kopie vorher an der fehlenden Gradle-Ablage ab. Kein Testlauf, kein Gradle. Die
Aussagen zu den Mutationen beruhen auf Lesen.

---

## Findings

Jedes Finding folgt dem §Output-Schema des Reviewer-Skills (`v7.0.0` · `regelwerk/modul-10-review-harness.md`
§Ziel-Form:
Reviewer-Skill). Fertige Ersatztexte stehen getrennt unter den Findings.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Katalog erhält heute zwei verschiedene Angaben: ohne übergebene Registry die Typstände `listOf(IDENTITY)`, daneben die Registry, die auch `org_unit` enthält. Der Plan nennt nur `TypeRegistry`; baut der Baustein die Typstände daraus, lädt die volle Anwendung Regelpakete auf `org_unit`, die sie heute abweist, und keine Zelle verlangt dafür einen Fall. | DoD A/B, „verhält sich wie vorher“ | `slice-848` §3 · „Speicher von `blf-catalog`, `AuthorizationStep`, `TypeRegistry`“; `Basiskomposition.kt` · `registry?.snapshots ?: listOf(IDENTITY)` | ja — Unit-Fall in `make test` | Eingang eines herausgelösten Bausteins fehlt im Plan |
| F-2 | MEDIUM | Der Negativfall zu [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) belegt heute, dass die volle Anwendung mit inkompatiblem Typstand am Altschema startet, samt Restore, Löscharchiv und Modulteilnehmern. Nach der Umstellung startet nur der Ausschnitt; weist einer der übrigen Teile den Start künftig ab, bleibt K4 grün. Einen anderen Fall dazu gibt es nicht, und der Plan nennt den Verlust nicht. | [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) Negative | `slice-848` §3 · „K4 Schemaabfrage \| 2 vorhandene Fälle \| unverändert“; `SchemaRestartDurchstichTest.kt` · „Ein inkompatibler Typstand startet“ | ja — E2E-Fall mit voller Anwendung | Verdrahtungsbeleg geht bei Verkleinerung eines Tests verloren |
| F-3 | LOW | `Freigabe` allein mit leeren `ProcessDeclarations` läuft über den Konstruktor mit Vorgaben; dessen Rumpf nennt `Basiskomposition`. Nach der Regel der benutzten Klassen aus `slice-842` bleibt `Basiskomposition` Eingang beider Allowlist-Klassen, und jede Änderung dort trifft sie weiter. | DoD C, Ziel des Slice | `slice-848` §3 · „`Freigabe` bekommt in ihnen die leeren `ProcessDeclarations`“; `Freigabe.kt` · `= Basiskomposition.INSTALLATION_ID` | ja — Aufzeichnung aus `slice-845` | Abhängigkeit über Vorgabewert übersehen |
| F-4 | LOW | DoD B sagt, der Regelkatalog **nenne** keinen der übrigen Teile; die Satztabelle belegt das mit K1, das nur **geladene** Klassen sieht. Ein ungenutztes Feld vom Typ eines IAM-Ports ließe K1 grün. | DoD B Satz 2 | `slice-848` §3 · „DoD B, zweiter Satz \| K1“ | ja — `make test` | Zelle belegt weniger als der zugeordnete Satz |
| F-5 | LOW | Die neuen Fälle ändern, was `make test`, `make e2e-embedded` und `make process-proof-check` fahren; die Dateiliste nennt nur die Beschreibung des Letzteren. Die Beschreibung von `make e2e-embedded` sagt zu zwei der umgestellten Klassen danach Falsches („zwei Instanzen der Basiskomposition“). | `AGENTS.md` §4 | `slice-848` §3 · Tabelle „Datei / Komponente“; `harness/sensors/durchstich.md` · „über zwei Instanzen der Basiskomposition“ | nein — Review | Nachführung der Sensor-Beschreibung fehlt |
| F-6 | LOW | Der Prozesskern wertet heute den vollen Zustand aus und meldet bei verlorener Bindung `SHUTTING_DOWN`. Der Plan beschreibt als Ausgang der Datenhaltung nur den Wahrheitswert „`READY` und keine verlorene Bindung“. | `SPEC-428` | `slice-848` §3 · „Er führt den Zustand der Bereitschaft“ | ja — vorhandene Fälle zum Bindungsverlust | Eingang eines herausgelösten Bausteins fehlt im Plan |
| F-7 | LOW | Die Abhängigkeit der Umzüge von `slice-848` steht im Diagramm, aber nicht im Trigger von `wave-018-aufteilung-der-referenzanwendung`. `slice-605`, `slice-606` und `slice-607` könnten nach ihrem eigenen Trigger vorher starten. | `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Roadmap-Struktur: fünf Abschnitte | `roadmap.md` · „kann nach Priorisierung und bei freiem Platz für den Architect starten“ | nein — Review | Wellen-Abhängigkeit nur im Diagramm |
| F-8 | INFO | `AllowlistPort` hat allein `apply`, keine Abfrage; K1 und K2 sprechen von einer „Abfrage am `AllowlistPort`“. | Maintainability | `slice-848` §3 · „Abfrage am `AllowlistPort` und Ende“ | nein | Begriff passt nicht zum Port |
| F-9 | INFO | `slice-845` zählt den Aufbau der Komposition über eine Liste mit `Basiskomposition.<init>`. Der Aufbau des Ausschnitts steht dort nicht; die Messwerte der drei Klassen sind vorher und nachher nur mit diesem Wissen vergleichbar. | Maintainability | `slice-848` §4 · „ändern keine Hauptquelle aus §3“ | nein | Kopplung an Parallelzweig |

### Ersatztexte

**F-1**, in §3 „Baustein Regelkatalog“ statt „`TypeRegistry`“:

> `TypeRegistry` und getrennt davon die Typstände des Katalogs; ohne übergebene Registry ist das wie heute allein
> `identity`, obwohl die Registry auch `org_unit` führt

Dazu unter „V1 im Einzelnen“:

> Ein Unit-Fall startet die volle Anwendung ohne übergebene Registry und übergibt ein Regelpaket auf `org_unit`; es wird
> abgewiesen wie vorher. Rote Mutation: Typstände aus der Registry ableiten.

**F-2**, neue Zeile der Zellentabelle:

> | V2 Start am Altschema | volle Anwendung mit inkompatiblem Typstand auf einer Datenbank mit Altschema, in einer
> E2E-Klasse, die die volle Anwendung ohnehin startet | Start gelingt, physischer Katalog unverändert |
> `Basiskomposition` weist beim Start einen Typstand ab, der vom Schema der Datenbank abweicht | E2E |

Dazu in der Satztabelle:
„[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) Negative an der
vollen Anwendung | V2“, und in der Dateiliste die gewählte E2E-Klasse.

**F-3**, in §3 „Feste Werte“ statt des Satzes zu `Freigabe`:

> `Freigabe` bekommt in ihnen beide Argumente, die Kennung der Installation und die leeren `ProcessDeclarations`: Der
> Konstruktor mit Vorgaben nennt `Basiskomposition`. Außer `const`-Werten verweisen die drei Klassen auf kein Mitglied
> von `Basiskomposition`.

**F-4**, Ergänzung der Zelle K1, Spalte Aufbau:

> dazu: die Klassendateien von `Datenhaltung`, `Regelkatalog` und ihren inneren Klassen nennen keinen dieser Namen

Zweite rote Mutation: „ein Feld vom Typ `IdentityPort` in `Regelkatalog`“.

**F-5**, Zeile der Dateiliste:

> | `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; die drei
> Klassen starten Datenhaltung und Regelkatalog statt der Basiskomposition |

**F-6**, in §3 „Baustein Datenhaltung“ nach „keine verlorene Bindung“:

> Neben diesem Wahrheitswert gibt er den Zustand selbst heraus; nach `READY` mit verlorener Bindung ist das
> `SHUTTING_DOWN`, wie ihn der Prozesskern heute erhält.

**F-7**, Anhang an die Trigger-Zelle von `wave-018-aufteilung-der-referenzanwendung`:

> Für `slice-605`, `slice-606` und `slice-607` zusätzlich: `slice-848` (`wave-020-basiskomposition-in-bausteinen`) liegt
> in `done/`.

**F-8**, in K1 und K2 statt „Abfrage“: „Übernahme einer leeren Liste am `AllowlistPort`“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Herauslösen der Felder aus `Basiskomposition.kt` bei gleicher Reihenfolge von Aufbau, Start, Bereitschaft und Ende | geprüft, ohne Befund außer F-1 und F-6; der Kreis zwischen Autorisierung und Katalog löst sich über die vorhandenen Lambdas |
| Katalog ohne Prozesskern und ohne Modellübersetzer | geprüft, ohne Befund; beide Parameter dürfen schon heute fehlen |
| Eintrag einer Teilmenge der Artefakte im Modulverzeichnis bei vollem Schema | geprüft, ohne Befund |
| Stufe der umgestellten Klassen ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `SPEC-542` Anm. 10 Nr. 1 c), `SPEC-283` Nr. 2) | geprüft, ohne Befund; ein Testaufbau aus Core und Adapter gegen eine Testumgebung ist dort ausdrücklich E2E, und keine der drei Klassen trägt eine Szenariokennung |
| [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md), Referenzrichtung, a-check-Regeln | geprüft, ohne Befund; eine Wurzel bleibt, die neuen Hauptquellen liegen im zugelassenen Paket, `src/test/` ist von der Prüfung ausgenommen |
| Zellen S1 bis S6, K2, K3 | gelesen, ohne Befund; jede Mutation trifft den genannten Fall auf der genannten Stufe, S4 braucht einen neuen Fall |
| Wechsel von `TenantAllowlistPostgresTest` auf eine eigene Datenbank | geprüft, ohne Befund |
| Prozessnachweis ([ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)) | geprüft, ohne Befund; der Plan nennt die gehaltenen Körper und die Kante zum Prozesskern |
| Freigabe für zwei Gruppen (`BOUND`, `MARKS`) | geprüft, ohne Befund |
| `slice-661`, `slice-833`, `slice-842`, `slice-843`, `slice-845` | Diffs gegen `main` gelesen, ohne Befund außer F-9; die Aussagen in §4 stimmen |
| Form von Plan und Roadmap, Verweise, Zeilenlänge | geprüft, ohne Befund außer F-7 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 5 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Eingang eines herausgelösten Bausteins fehlt im Plan · Verdrahtungsbeleg geht bei
Verkleinerung eines Tests verloren · Abhängigkeit über Vorgabewert übersehen · Zelle belegt weniger als der zugeordnete
Satz · Nachführung der Sensor-Beschreibung fehlt · Wellen-Abhängigkeit nur im Diagramm · Begriff passt nicht zum Port ·
Kopplung an Parallelzweig

## Verdikt

**Merge-blockierend:** ja, bis F-1 und F-2 im Plan stehen. Beide sind mit den Ersatztexten erledigt; eine weitere
Reviewrunde ist dafür nicht nötig. Die LOW-Findings sind im selben Zug einsetzbar und blockieren nicht. Der Schnitt
trägt, der Slice ist allein lieferbar und braucht keine Regeländerung.

**Übergabe:** Findings gehen an den Planner; die Finding-Klassen gehen zusätzlich in die Slice-Closure §7. Der Report
ersetzt keine Verifikation.
