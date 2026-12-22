# Review-Report: Neuberechnung mit unbekannten Urhebern — 2026-12-22

**Review-Art:** Code — geprüft gegen Lastenheft, Spezifikation und angenommene Entscheidungen. Anlass ist ein Verdacht
des Planners, kein Diff.

**Gegenstand:** `main` @ `b049d1788` (enthält slice-315 mit `df54d2336`)

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l), m) und
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschung nach Restore“
- SPEC-125 g) (9), SPEC-386 Nr. 3, 4, 8 und 9, SPEC-402 Nr. 7 und 8, SPEC-404 Nr. 4, SPEC-994, SPEC-998 Nr. 5
- Pläne slice-354 und slice-582
- `AGENTS.md` (Hard Rules)

---

## Ergebnis

**Der Verdacht stimmt.** Sind alle Urheber unbekannt, prüft die Neuberechnung niemanden auf Vorteile und schreibt den
neuen Wert. Eine Probe an PostgreSQL belegt es: Eine Person liest danach ein Objekt, das ihr vorher verweigert war.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Neuberechnung übergibt dem Guard allein die bekannten Handelnden; `unknown` wertet sie nicht aus. Ist die Menge der Handelnden leer, prüft der Guard kein Subjekt und antwortet `Allow`: Nach einem Restore entsteht aus einer erneut angewendeten Löschung ein Recht, statt dass der Wert unbestimmt wird. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und m); SPEC-386 Nr. 3; SPEC-402 Nr. 8 | `RecalculationRightCheck.kt:66` · `val actors = comparisonCauses.actors.toList()`; `ModelRightsChangeGuard.kt:144` · `return RightsCheck.Allow(subjects.mapTo(linkedSetOf()) { it.actorIndex })` | ja — Probe unten rot; kein Fall in `make gates` oder den E2E-Targets deckt es | Unbekannte Urheber gelten in der Prüfung als niemand |
| F-2 | INFO | Ein so geschriebener Wert trägt keinen Vermerk und keine Abweisung im Audit. Nach der Zählung `blf.causes.unknown` beim Start weist am Wert selbst nichts darauf hin, dass seine Prüfung fehlte. | SPEC-386 Nr. 9 a); SPEC-406 | `RecalculationRightCheck.kt:72` · `is RightsCheck.Allow -> {` | ja — Ausgabe der Probe: Vermerk `false`, Audit zweimal `EXECUTED` ohne Fehlercode | Unbekannte Urheber gelten in der Prüfung als niemand |

**Fehlerszenario zu F-1:** Ein Prüfobjekt zeigt auf ein Objekt O. Solange O besteht, ergibt ein berechnetes Attribut
„gesperrt“, und eine Regel verweigert Person X das Lesen. O wird gelöscht, danach geht die Datenhaltung auf eine
Sicherung vor der Löschung zurück. Der Start wendet die Löschung ohne Urheber erneut an, die Beziehung zu O entfällt,
und die Neuberechnung ergibt den Wert, aus dem X lesen darf. Hätte X die Beziehung selbst entfernt, wäre das
abgewiesen.

## Antworten auf die Fragen

Pfadkürzel: `E` = `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine`.

### 1. Was verlangt ist

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) (`spec/lastenheft.md:6036`): Sind die Urheber
  mit einem Restore verloren, kann jede Person auslösend sein. Nach g) und h) gewinnt niemand aus einer selbst
  ausgelösten Verarbeitung ein Recht, auch nicht über ein berechnetes Attribut.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (`spec/lastenheft.md:285`): Die
  erneut angewendete Löschung gewinnt und entfernt Beziehungen. Eine Ausnahme von der Prüfung steht dort nicht.
- SPEC-386 Nr. 3 (`spec/specification.md:6481`): Bei `unknown` ist die zu prüfende Menge jede Identität des Mandanten.
- SPEC-402 Nr. 8 (`spec/specification.md:5697`): Wirkt der neue Wert für keine Identität zu Gunsten, wird er
  geschrieben. Sonst, auch bei überschrittener Grenze, wird er unbestimmt und bekommt einen Vermerk.
- SPEC-404 Nr. 4 (`spec/specification.md:7765`): Dasselbe gilt für neue Konten und Zuordnungen.
- SPEC-125 g) (9) (`spec/specification.md:4485`): Das Anwenden gibt `unknown` an Outbox und Aufträge weiter.
- SPEC-994 (`spec/specification.md:7603`) mit SPEC-403 Nr. 4: Erst zwei Personen bestätigen die Stände, dann lässt sich
  der Wert bestätigen. Dieser Weg setzt den unbestimmten Wert voraus.
- Der Pflichtfall `POL-E2E-047` (`spec/specification.md:14651`) nennt genau diesen Fehler als Mutation, die rot sein
  muss: „`unknown` prüft allein bekannte Urheber“.

### 2. Was der Code tut

| Schritt | Fundstelle | Verhalten |
|---|---|---|
| Erzeugen | `E/ArchivedObjectDeletion.kt:208` | `{DELETION}`, keine Handelnden, `unknown = true` |
| Aufruf | `Basiskomposition.kt:778` | beim Start, vor der Freigabe |
| Einplanen | `E/RecalculationScheduler.kt:104`, `:259` | die entfernte Beziehung ergibt einen Auftrag mit denselben Urhebern |
| Speichern | `E/ObjectWriteBack.kt:46`, `E/RecalculationRightCheck.kt:124` | `unknown` bleibt beim Vereinigen erhalten |
| Prüfen | `E/RecalculationRightCheck.kt:66` bis `:71` | allein `actors` gehen an den Guard; `RightsChange` hat kein Feld für `unknown` |
| Guard | `ModelRightsChangeGuard.kt:120` bis `:144` | keine Handelnden, kein Subjekt, `Allow` |
| Schreiben | `E/RecalculationRunner.kt:344` | der Wert wird geschrieben |

**Sperren an anderer Stelle greifen hier nicht:**

- Prozessbefehle weisen `unknown` mit `CAUSES_MISSING` ab (`E/ObjectProcessObjectCommands.kt:165`,
  `E/ObjectProcessRelationCommands.kt:155`, `AssignmentGate.kt:238`). Die Neuberechnung geht nicht durch sie.
- Der Start hält Neuberechnungen nach dem Anwenden nicht zurück.
- Die Policy sieht nach dem Schreiben einen gewöhnlichen, bestimmten Wert und erlaubt den Zugriff.
- Ohne gebundenes Modell (`tenantPolicyEnabled` aus) lehnt `E/RecalculationPreparation.kt:81` rechterelevante Werte
  über einen Beziehungspfad ab. Mit Modell hilft das nicht.

### 3. Erreichbarkeit

Ja, über den regulären Restore, ohne Eingriff in die Datenbank. Alle Bedingungen müssen zusammenkommen:

1. Ein aktives Berechtigungsmodell, und eine Regel liest ein berechnetes Attribut.
2. Das Attribut liest über eine Beziehung.
3. Ein Objekt an dieser Beziehung wurde nach dem Stand der Sicherung gelöscht, und die Sicherung wird eingespielt.
4. Der ohne die Beziehung berechnete Wert gibt jemandem ein Recht.

Gezielt ausnutzen lässt sich das nur, wenn ein Restore auf einen passenden Stand folgt. Ohne Absicht genügt ein
Restore. Ein regulärer Weg ohne Restore ist nicht gefunden: Im Bestand der Hauptquellen erzeugt allein
`ArchivedObjectDeletion` Aufträge ganz ohne bekannte Urheber.

### 4. Vor oder nach slice-315

- **Die fehlende Prüfung ist älter.** Sie besteht seit `b167d0037` (2026-12-09), mit dem die Klasse entstand.
- **Erreichbar ist der Fall seit slice-315** (`df54d2336`, 2026-12-22). Vorher trugen seit slice-061 nur Stände
  `unknown`; Stände gehen nach SPEC-386 Nr. 8 b) nicht in diese Prüfung ein.
- slice-354 verlangte, dass der erste Erzeuger von `unknown` nicht vor ihm landet. Sein Plan nennt diese Bindung selbst
  als nicht eingehalten. Er deckt nur Prozessbefehle ab, nicht die Neuberechnung.
- slice-582 beschreibt genau diese Lücke. Seine Aussage „Eine Probe dazu gibt es noch nicht“ ist mit diesem Lauf
  überholt.

### 5. Probe

Lauf in einer Wegwerfkopie von `b049d1788`, `tools/repo/durchstich.sh` mit Filter auf die Probeklasse
`UnbekannteUrheberProbeTest`, Basiskomposition mit PostgreSQL und eigener Ablage. Die Hauptquellen sind unverändert;
geändert sind Testquellen (ein Typ, eine Beziehung, zwei Regeln) und der Testfilter in `tools/repo/gradle.sh`.

| Fall | Erwartet | Beobachtet |
|---|---|---|
| Kontrolle: Die begünstigte Person entfernt die Beziehung selbst | `OWN_ADVANTAGE_REJECTED` | `OWN_ADVANTAGE_REJECTED`, grün |
| Die Löschung kommt beim Start aus der Ablage | unbestimmt mit Vermerk | Wert `berichte`, kein Vermerk, **rot** |

Im zweiten Fall trug der Auftrag `origins=[DELETION], actors=[], unknown=true`. Das Lesen durch die begünstigte Person
ergab vorher `ACCESS_DENIED` und nachher Erfolg.

**Grenze der Probe:** Sie spielt keine Sicherung ein. Sie stellt den Zustand danach her: Das Objekt besteht in der
Datenhaltung, seine Löschung steht in der Ablage. Der Start läuft danach auf dem regulären Weg.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Weitergabe von `unknown` vom Anwenden der Ablage bis zum Auftrag | geprüft, ohne Befund |
| Vereinigen und Speichern der Urhebermengen | geprüft, ohne Befund |
| Objekt- und Beziehungsbefehle eines Prozesses, Zuweisen einer Rolle | geprüft, `unknown` wird abgewiesen |
| Gleiche Änderung mit bekanntem Urheber | geprüft, wird abgewiesen (Kontrolle) |
| Neuer Bedarf an Konto oder Zuordnung (SPEC-404 Nr. 4) | nicht geprüft; Teil von slice-582 |
| Gemischte Mengen aus bekannten und unbekannten Urhebern | nur gelesen: Geprüft werden allein die bekannten. Ob sie vor slice-315 entstehen konnten, ist nicht abschließend geklärt |
| Vollständiger Restore mit Sicherungswerkzeug | nicht geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Unbekannte Urheber gelten in der Prüfung als niemand

## Verdikt

**Merge-blockierend:** ja, für die Freigabe eines Stands, mit dem jemand produktiv einen Restore fährt. Der Code liegt
schon auf `main`; ein Diff ist nicht angehalten.

**Empfehlung:** slice-582 schließt die Lücke und wird als nächster freier Slice gestartet, vor slice-583 und slice-585.
Vor dem Start legt der Planner mit slice-354 fest, wer die Angabe `unknown` in `RightsChange` einführt; dafür bietet
sich slice-582 an, weil seine Lücke belegt und erreichbar ist. Die Probe wird sein erster Fall. Bis dahin gilt: kein
produktiver Restore mit aktivem Berechtigungsmodell. Werte, die vorher bei einem Restore entstanden sind, tragen keinen
Vermerk; slice-582 klärt, ob für sie etwas zu tun ist.

**Übergabe:** F-1 und F-2 gehen an den Planner für slice-582, die Finding-Klasse in dessen Closure §7.
Dieser Report ersetzt keine Verifikation.
