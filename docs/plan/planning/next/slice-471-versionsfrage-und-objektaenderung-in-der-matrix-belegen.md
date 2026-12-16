# Slice slice-471: Versionsfrage und Objektänderung in der Matrix belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Happy Path),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-009` (veraltete erwartete Version, Berechtigung und Mutation),
`SPEC-126` (Reihenfolge der Zugriffsentscheidung), `SPEC-249` (bestehende Audit-Kettenprüfung),
`SPEC-545` Anm. 12 (Fall und Matrix), `SPEC-542` Anm. 10 Nr. 6 und 7 (Pflichtläufe und Auslöser).

**Verantwortlich:** Codex · Zweig: `slice-471`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zwei bestehende Methoden belegen die erlaubte Objektfrage vor dem Versionskonflikt und die reguläre
Objektänderung von gelesenem Stand 5 auf gespeichertem Stand 6. Die Matrix erhält je eine Zuordnung.

Der Quelltextdiff enthält Testorakel und Fall-KDoc. Die Unit trägt die Konfliktzusage von `SPEC-009` im
beobachteten Geschäftsstand. Der PostgreSQL-Fall trägt allein das Happy-Kriterium der Objektänderung. Konkurrenz,
Relations- und Löschfälle gehören zu den separaten Boundary-Sätzen. Der vorhandene Abbruchfall hält die
atomare Rücknahme. Das vorhandene Audit-Orakel prüft Wurzel, Verknüpfung und Hash mit dem verlängerten
Ablauf. Der separate Abweisungsfall trägt seinen eigenen Audit-Nachweis.

## 2. Definition of Done

- [ ] Der regulär berechtigte Unit-Aufrufer speichert aus Version 1 zunächst Version 2. Beim folgenden Aufruf
      mit erwarteter Version 1 beobachtet der Test genau die erlaubte `object.update`-Frage am selben Objekt
      und den öffentlichen Fehler `OBJECT_VERSION_CONFLICT`. Vollständiges Objekt, Historie, Befehlsbestand,
      Teilnehmerwirkung sowie Ereigniskennungen, Digests und Bodybytes der Outbox entsprechen dem Stand
      nach der erfolgreichen Änderung.
      Der Reviewer hält die Reihenfolge der Produktprüfungen gegen `SPEC-009` und `SPEC-126`.
- [ ] Der berechtigte PostgreSQL-Fall liest Objektversion 5 samt vorhandenem Wert, ändert das Attribut mit
      erwarteter Version 5 und erhält Version 6 derselben Objektkennung. Er liest Version 6 und den geänderten
      Wert zurück. Historie, Outbox-Digests, Auditaktionen und Kette sowie Lebenszyklus werden am fortgeführten
      Ablauf geprüft. Der bestehende Rollback-Fall bleibt der Begleitträger der atomaren Abbruchseite.
- [ ] `make spec-abdeckung` erzeugt die Matrix ohne Befund. `SPEC-009` steht als bestandener Unit-Fall.
      [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) `Happy` steht als
      E2E-Zuordnung. Das konkrete XML und der Laufzettel aus dem gültigen E2E-Lauf belegen das Fallergebnis.
      Der Matrixvergleich weist beide Abgänge aus *Ohne Nachweis* und den Fallbezug aus.
- [ ] `make test` belegt den Unit-Fall auf JDK 21 und 25. `make coverage-check`, `make spec-abdeckung` und
      `make gates` sind auf dem Prüfstand belegt. `make stempel-check` bestätigt Integrations- und
      Generatorstempel. Bei einem fehlenden oder ungültigen Stempel fährt `make integration-test`.
- [ ] `make e2e-embedded` und `make keycloak-e2e-embedded` laufen je einmal und nacheinander nach dem letzten
      Abgleich mit `main` und vor der Zusammenführung. §7 nennt je Target den Laufstand und Exit 0 sowie den
      konkreten nativen JUnit-Fall. Bei weiteren Eingangsänderungen greift `SPEC-542` Anm. 10 Nr. 6 b).
- [ ] Reviewer und Verifier prüfen in getrennten Kontexten. §7 verankert die Berichte unter `docs/reviews/`,
      den Lerneintrag, die Registersichtung und je Risiko einen belegten Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` · `ObjectComponentTest.kt` | update | Berechtigungsfrage und voller beobachteter Geschäftsstand im bestehenden Versionskonfliktfall. Tag `SPEC-009` am Fall. |
| `referenzanwendung/src/durchstich/` · `DurchstichTest.kt` | update | Autoritatives Lesen 5, reguläres Update und PostgreSQL-Rücklesen 6 im bisherigen Identitätsfall. Happy-Tag ergänzen und `SPEC-249`-Orakel mitführen. |
| `harness/README.md` §Sensors, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | Prüfgrenzen in der Bindung von `make test` und `make e2e-embedded` im selben Commit erfassen. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel aus gültigen Läufen auf dem abgeglichenen Stand. |
| Wellenplan, Roadmap, `docs/reviews/` und Beobachtungs-Register | ergänzen | Folge, Messstand, getrennte Berichte und fällige Evidence verankern. |

### Bestandsabgleich vor der Zuordnung

Auf dem veröffentlichten Ausgang `c85b34431` sind beide vorgesehenen Matrixschlüssel ohne Nachweis.
Der Technikstand hinter Slice 470 `475f59a46` weist 502 offene Matrixpositionen aus. Die Methoden stehen in
zwei Dateien mit folgenden Fallannotationen und Kennungs-Tags. Der Anspruch prüft diesen Bestand erneut.

| Datei | Fallannotationen | Kennungs-Tags | Erwartete zusätzliche Fallzuordnung |
|---|---:|---:|---|
| `ObjectComponentTest.kt` | 33 | 0 | `SPEC-009` an „veraltete erwartete Version ist OBJECT_VERSION_CONFLICT“. |
| `DurchstichTest.kt` | 12 | 12 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) `Happy` an „Identitaet anlegen und aendern bis zur Datenbank“. |

```bash
for pfad in \
    blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponentTest.kt \
    referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/DurchstichTest.kt; do
    git ls-files -- "$pfad"
    rg -c '^\s*@(Test|TestFactory|ParameterizedTest)(\b|\()' "$pfad"
    { rg '@spec\s+(SPEC|LH)-' "$pfad" || true; } | wc -l
done
```

### Satz- und Zustandsmatrix

| Festlegung / Satz | Orakel | Grenze und Begleitträger |
|---|---|---|
| `SPEC-009` · veraltete erwartete Version nach bestandener Berechtigung | Die normale erlaubte Änderung schreibt von 1 auf 2. Ein weiterer Aufruf desselben berechtigten `writer` nennt erwartete Version 1. Die protokollierte Frage bindet `object.update` an dasselbe Objekt. Der Aufruf meldet `OBJECT_VERSION_CONFLICT`. | Öffentlicher Objektport mit normalem Katalog-/Speichertestträger. Review prüft die tatsächliche Auswertungsreihenfolge. Der native Konfliktfall bleibt ein eigener Träger. |
| `SPEC-009` · keine Mutation | Vor der Abweisung ist Version 2 mit erwartetem Attributwert gespeichert. Danach sind das vollständige Objekt, Historie, Befehle und Teilnehmerwirkung gleich. Outbox-Vergleich umfasst Ereignis-ID, Digest und Bodybytes. | Der Geschäftszustand ist der Gegenstand. Ein Abweisungsaudit hat seinen eigenen Vertrag. |
| [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) · `Happy` | Der vorhandene berechtigte Client schreibt mit regulären Änderungen bis 5. Ein Leseaufruf beobachtet 5 mit dem gespeicherten Wert. Das Update bindet erwartete Version 5. Die Antwort nennt dieselbe Kennung und 6. Ein neuer Leseaufruf beobachtet 6 sowie den neuen Attributwert. Die Historie enthält 1 bis 6. | Native Basiskomposition und PostgreSQL. Die atomare Abbruchseite belegt der unveränderte Folgefall „ein Fehler nach dem Schreiben hinterlaesst nichts, eine Abweisung ebenso“. |
| `SPEC-249` · Schreiben und Kette am bestehenden Träger | Die geänderte Methode prüft den Hash jedes gespeicherten Audit-Eintrags sowie Wurzel und Verknüpfung. Sie prüft eine Anlage und die fünf Updates als `EXECUTED`. Sie prüft außerdem die sechs Outbox-Digests und den erwarteten Lebenszyklus. | Der vorhandene separate Abweisungsfall behält seine eigenen Kettenorakel. |

### Mess- und Laufbelege

Der publizierte Referenzstand `3862c1ffe` aus Slice 469 enthält dieselben Ausgangsmethoden. Sein Liefergate
belegt gültige Engine-Einheiten beider JDKs. Die native Quittung trägt im Satz `durchstichTest` die Suite
`TEST-io.github.pt9912.openiam.referenzanwendung.DurchstichTest.xml` mit den vorhandenen Methoden.
[Slice 469 §7](../done/slice-469-rollenbindung-neuberechnung-und-messmodelle-belegen.md#7-closure-notiz)
verankert Stand und Laufbelege. Der Matrix-Ausgang kommt vom veröffentlichten Slice 470. Der aktualisierte
Unit-/Matrixlauf und die nativen Quittungen für den neuen Diff stehen aus.

Der Lieferlauf sichert vor und nach der Änderung die Matrix, die Fallliste und den Prüfstand. Er hält die
beiden beabsichtigten Abgänge aus *Ohne Nachweis* fest. Bei einem E2E-Tag zählt die Matrix die Zuordnung.
Das tatsächliche Ergebnis kommt aus dem JUnit-Bericht und der Quittung des sauberen Durchstichstands.
Für die Unit prüft die getrennte Verifikation gezielt ein abweichendes erwartetes Konfliktmerkmal oder
Geschäftsresultat. Die nativen Orakel werden am regulären Ablauf und den konkreten XML-Fällen gelesen.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 470](../done/slice-470-zwei-katalognachweise-in-der-matrix-verankern.md) liegt auf veröffentlichtem
`main` in `done/`. §3 verankert die belegten vorhandenen Träger und die beiden weiterhin offenen
Matrixschlüssel. Der Anspruch gleicht die beiden Testpfade und die gemeinsamen Schreibpfade gegen laufende
Slices ab. Der gemeinsame E2E-Lauf folgt an der Closure auf dem exakten abgeglichenen Technikstand.

**Rückführungen**

- `in-progress` → `next`, falls eine Zuordnung weitere Kriterien, Produktlogik oder einen neuen Träger braucht.
- `in-progress` → `open`, falls die benannten Träger oder der freie Schreibpfad entfallen.

## 5. Closure-Trigger

Die beiden Orakel sind auf dem zusammengeführten Stand mit Unit-Berichten beider JDKs, Matrix und
Vollgate belegt. Der Diff unter `referenzanwendung/` löst Slice-E2E aus. `make e2e-embedded` und
`make keycloak-e2e-embedded` laufen nacheinander auf dem genauen Technikstand nach dem letzten Abgleich
mit `main`. §7 nennt Commit, Exit 0 und native Prüfberichte. Für den Happy-Fall nennt §7 die konkrete
bestandene Methode aus `TEST-io.github.pt9912.openiam.referenzanwendung.DurchstichTest.xml` und den
zugehörigen `durchstichTest`-Laufzettel. Stempelabgleich, unabhängige Rollenberichte, Lerneintrag,
Registersichtung und Risikoausgänge liegen vor.

## 6. Risiken und offene Punkte

- Die Konfliktprobe beansprucht mehr als den beobachteten Geschäftsstand oder die direkte Policy-Frage.
  Review und Verifier halten die Reichweite gegen `SPEC-009`. **Ausgang** · bei Closure eintragen.
- Der Happy-Fall wird mit dem vorhandenen Konfliktfall oder einer Matrixzuordnung verwechselt. Die Closure
  bindet die bestandene konkrete Methode und ihren Laufstand. **Ausgang** · bei Closure eintragen.
- Geänderte zusätzliche Schreibschritte schwächen ein bestehendes Audit-, Outbox- oder Lifecycle-Orakel.
  Der native JUnit-Fall hält die vollständigen bisherigen Fachbelege am neuen Zustand.
  **Ausgang** · bei Closure eintragen.

## 7. Closure-Notiz

- **Liefermessung und Matrix** · Stand, Unit-Quittungen, Fallbezug, Zuordnung und tatsächliche Differenz.
- **Review, Verifikation und Gates** · Berichte, Gegenproben und Stempel.
- **E2E-Belege** · beide Targets je mit Laufstand und Exit, konkretes XML und Methode aus §5.
- **Steering-Loop-Eintrag, Registersichtung und Risikoausgänge** · bei Closure belegen.
- **Drei Paarungen** · Prüfung durch die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Zwei Testquellsätze belegen verschiedene Ausgänge derselben Objektversionierung. Die Unit und der native
Durchstich haben eigene Testläufe. Die Pfade folgen der Default-Sub-Area.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (32 Evidence-Dateien bei Sichtung). Die Satzmatrix begrenzt beide Tags auf beobachtete Ausgänge.
[Messaussage und Messumfang](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
ist verkörpert (12 Evidence-Dateien). Der Ergebnisbeleg für die native Methode kommt aus dem sauberen Lauf.
§7 verankert etwaige Evidence.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.
