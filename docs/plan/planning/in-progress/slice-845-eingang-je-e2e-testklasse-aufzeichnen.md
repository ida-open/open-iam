# Slice slice-845: Eingang je E2E-Testklasse aufzeichnen und messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md)

**Berührte Spec-Stellen:** keine geänderte. Der Slice hält `SPEC-540` Anm. 9, `SPEC-542` Anm. 10 und `SPEC-513` Anm. 6
ein.

**Verantwortlich:** pt9912, Zweig `slice-845`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Lauf eines E2E-Targets mit eingeschalteter Aufzeichnung hält je Testklasse fest, wovon ihr Ergebnis
abhängt, auch im Kindprozess. Der Messbericht sagt danach, ob sich das Überspringen bei E2E lohnt.

**Anlass.** Hochgerechnet blieben bei E2E 65 bis 67 % der Laufzeit, aus 15 bis 18 von 99 Klassen und 24 Slices. Den
Bau von [slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) hat der Nutzer am 2027-01-01
angeordnet; die Messung zeigt, was das Überspringen dort spart. Werkzeug, Gründe und Vorschau kommen aus
[slice-842](../done/slice-842-eingang-je-testklasse-aufzeichnen.md).

**Ausdrücklich NICHT in diesem Slice**

- Kein Test wird übersprungen, und der Schalter bleibt aus: Kein Pflichtlauf ändert sich, also braucht es keine ADR.
- Keine Änderung an Auswahl, Ausnahmeliste, `einmalig.tsv` und Stempel der Integration; sie gehören zu
  [slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md), das daneben laufen darf.
- Kein eigener Freigabelauf für zwei Gruppen, solange
  [slice-841](../open/slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md)
  noch folgt (§4); gemessen wird seriell.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Aufzeichnung.** Mit Schalter liegt nach dem Lauf jedes E2E-Targets je Testklasse ihr Eingang nach §3 von
      `slice-842` vor, auch aus Kindprozessen und aus zwei Testprozessen. Fälle, Ergebnisse und Exit sind dieselben wie
      ohne Schalter. Ohne Schalter läuft kein Agent, und nichts wird abgelegt.
- [ ] **B. Messung.** `make e2e-embedded` ist seriell einmal ohne Schalter, einmal mit und einmal mit Schalter in
      umgekehrter Reihenfolge der Testklassen gefahren. Der Messbericht nennt Rest der Laufzeit je Slice, Anteil jedes
      Grunds, Mehrkosten an Zeit und Speicher und den Anteil, der allein am Aufbau der Komposition hängt.

### Pflichtläufe und Abschluss

- [ ] `make aufzeichnung-probe` zählt ein Archiv auf dem Klassenpfad einer weiteren JVM, aus dem sie keine Ressource
      liest (`N3-kind`), und ein Archiv, das beim Lesen über seine `jar:`-Adresse schon offen ist (`N3-adresse`). Beide
      Mutationen aus `slice-842` §7 sind rot.
- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Erlischt durch den Slice die Freigabe einer Integrationseinheit, ist sie nach §3 erneuert.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Vor dem Review läuft `make e2e-embedded` einmal zusätzlich ohne Schalter, weil der Slice den Start der
      Testprozesse ändert.
- [ ] Liegt `slice-841` beim Start schon in `done/`, endet ein neuer Freigabelauf des Runners nach dem letzten Merge von
      `main` mit Exit 0 (`SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei Gruppen“).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibung und die Zeilen in `harness/README.md` §Sensors sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | update | A: Agent auch an `durchstichTest`, `keycloakTest` und `ganzerWegTest` |
| `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh` | update | A: Dienste, Schema und Einrichtung festhalten, Ablage abschließen; zusammen mit dem Schalter der Abdeckung Exit 2; Vorschau rufen |
| `tools/repo/e2e-lauf.sh`, `tools/repo/e2e-report.sh` | update | A: Mit Schalter entsteht kein Laufnachweis, weil der Lauf ein Probelauf ist. Ohne Schalter nennt der Nachweis, dass die Aufzeichnung aus war |
| `tools/repo/aufzeichnung/einmalig-e2e.tsv` | create | A: einmalige Arbeit allein der E2E-Targets: Aufbau von `ReferenzStartarchiv` und `LegacyIdentityFixture.archive`; dazu als benannter Abschnitt der Aufbau der Komposition; `einmalig.tsv` bleibt unverändert, weil die Freigabe der Integration an ihr hängt |
| `tools/repo/aufzeichnung-probe.sh` | update | A: Proben |
| `docs/plan/adr/belege/0241/embedded.py` | update | A: Mit Schalter liest und schreibt der Runner seinen Nachweis unter `build/aufzeichnung/`, der vorhandene Laufnachweis bleibt; `--closure` und `qualify` mit Schalter enden mit Exit 2 |
| Messbericht von `slice-842` | update | B: eigener Abschnitt E2E |
| `aufzeichnung.md` unter `harness/sensors/`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Aufruf, Ablage, Grenze |

**Sonde und Auswertung bleiben unverändert.** Agent im Kindprozess, Ablage je Testprozess und benannter Abschnitt kommen
fertig aus `slice-842`; hier laufen sie erstmals an echten E2E-Klassen.

**Gemeinsame Dateien mit `slice-843`:** das Gradle-Skript der Aufzeichnung, ihre Proben und die Anleitungen. Wer später
nach `main` geht, übernimmt `main` vorher und fährt die Proben und die Integration erneut. Das Format der Aufzeichnung
ändert dieser Slice nur mit neuer Formatversion.

**Freigabe der Integration.** Sie bleibt gültig, weil der Slice weder Sonde noch Auswertung noch `einmalig.tsv` ändert.
Zeigt ein E2E-Lauf einen Fehler der Sonde oder Auswertung, ist die Korrektur eine Planänderung. Liegt `slice-843` dann
schon auf `main`, erneuert dieser Slice die Freigabe vor seinem Merge: voller Lauf der Integration in umgekehrter
Reihenfolge und die eingebauten Fehler aus B1 und B2 von `slice-843`.

**Messung B.** Ohne weiteren schweren Lauf am Rechner, über den
[Budget-Runner](../../../developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen) im Modus `serial`.
Auswertung der 24 Slices wie in `slice-842` §3.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Kindprozess | `RuleActivationProcessTest` und `AuditVerifierDurchstichTest`: Die Methoden ihrer Kind-JVM stehen bei der Testklasse, keine trägt `KIND-UNVOLLSTAENDIG` | Agent nicht an das Kind weitergegeben | E2E |
| A2 Geteilte Arbeit | Fünf E2E-Klassen, allein und gemeinsam gefahren: Jede allein ausgeführte Methode steht gemeinsam bei der Klasse, in `init` oder `einmalig`. In umgekehrter Reihenfolge aller Klassen ist die Vereinigung je Klasse gleich; jede Abweichung ist durch Zeitablauf erklärt oder steht in `einmalig-e2e.tsv` | Ein Eintrag der Liste entfernt | E2E |
| A3 Zwei Testprozesse | Das Gradle-Skript gibt jedem der zwei Testprozesse von `durchstichTest` seine eigene Ablage; Zellen dazu: A17 von `slice-842` | Ein Pfad für beide Prozesse | Probe |
| A4 Gleiche Tests | Jedes E2E-Target mit und ohne Schalter: gleiche Fälle, Häufigkeiten, Ergebnisse, Exit; je Testklasse eine Datei | Listener nicht angemeldet | E2E |
| A5 Ohne Schalter | Kein Agent, keine Ablage. Zusammen mit dem Schalter der Abdeckung: Exit 2 vor dem ersten Test | Agent immer angehängt; beide Agenten zugleich | Probe |
| A6 Schema | Falscher Spaltentyp in `PostgresSchema`: Vorschau nennt `SCHEMA` mit Tabelle und Datei, und `PostgresSchemaDurchstichTest` ist darunter und im Lauf rot | Erzeugtes Schema nicht aufgenommen | E2E |
| A7 Laufnachweis | Lauf mit Schalter, grün und rot: kein neuer Laufnachweis, ein vorhandener bleibt byte-gleich, und `make e2e-report` rechnet den Lauf nicht an. Ohne Schalter: Nachweis wie bisher, dazu `Aufzeichnung aus`. Über den Runner ebenso; `--closure` oder `qualify` mit Schalter: Exit 2 | Nachweis trotz Schalter geschrieben; vorhandener gelöscht, auch vom Runner | Probe |
| B1 Messung | Drei Läufe an einem Stand, Auswertung je Slice | entfällt, Messung | E2E |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1, A2, A3, A6 |
| DoD A, zweiter Satz | A4 |
| DoD A, dritter Satz; `SPEC-540` Anm. 9 Nr. 1 und 3 | A5 |
| `SPEC-089`, Laufnachweis; kein Pflichtlauf ändert sich (§1) | A7 |
| DoD B | B1, A2 |
| Fitness Function der [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | vorhandener Abgleich je Lauf, unverändert |

## 4. Trigger

**Freigabe:** Der Umfang ist der E2E-Teil, den der Nutzer am 2027-01-01 mit `slice-842` freigegeben hat.

**Start** (`next` → `in-progress`), alle Bedingungen:

- `slice-842` liegt in `done/`. Der Nutzer hat am 2027-01-01 den sofortigen Beginn angeordnet: Der Bau setzt auf dem
  Zweig von `slice-842` auf und geht erst nach ihm nach `main`. Planreview und Bau laufen nebeneinander.
- Ein unabhängiges Planreview ist ohne offenen blockierenden Befund.
- Kein Slice in `in-progress/` ändert `tools/repo/durchstich*.sh`, den Runner oder die Sonde.

**Reihenfolge:** neben der Folge `slice-843`, `slice-841`, auf einem Platz von `wave-004-kern`, der dort frei ist;
[slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) geht ihm auf dem
zweiten Platz vor.
`slice-843` wartet nicht auf ihn.

**Zu `slice-841`:** Beide ändern den Runner und laufen nicht zugleich. Begann dieser Slice zuerst, gilt der Freigabelauf
von `slice-841` für beide, und bis dahin laufen die E2E-Läufe auf diesem Stand seriell. Liegt `slice-841` schon in
`done/`, übernimmt dieser Slice dessen Zelle B8 samt der Methode, die das erzeugte DDL ablegt, in `einmalig-e2e.tsv` und
fährt den neuen Freigabelauf selbst.

- `in-progress` → `next`, wenn A1 misslingt: Der Slice liefert dann ohne Agent im Kindprozess; zwei E2E-Klassen tragen
  `KIND-UNVOLLSTAENDIG`.
- `in-progress` → `open`, wenn A2 oder A6 eine Abhängigkeit zeigt, die weder Eingang noch Grund der Liste ist.

## 5. Closure-Trigger

Der Messbericht enthält die drei Läufe und die Auswertung der 24 Slices. Der Planner legt dem Nutzer die Zahlen
vor; der Bau von `slice-844` hängt nicht davon ab. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag
fest.

## 6. Risiken und offene Punkte

- Ein Versuch mit fünf Klassen kostete 16 % mehr Zeit. Für die ganze Suite und den Speicher ist nichts gemessen.
  **Ausgang:** offen bis zur Closure.
- Agent und Trefferdatei im Kindprozess sind allein an einer kleinen Kind-JVM erprobt. Misslingt es hier,
  tragen zwei E2E-Klassen den Grund `KIND-UNVOLLSTAENDIG`, zusammen 22 von 1.858 s. **Ausgang:** offen bis zur Closure.
- Fast jede Klasse baut die ganze Komposition auf; der Rest kann zu hoch für `slice-844` bleiben. **Ausgang:** offen bis
  zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md), 3 Belege, offen:
  Das ist die Hauptgefahr dieses Gegenstands; A1, A2, A3 und A6 suchen gezielt nach fehlenden Eingängen.
- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Der Agent braucht Speicher in einem knappen Rahmen; B misst ihn.
- [dod-messung-auf-anderem-weg-erhoben](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/observation.md),
  6 Belege, offen: §3 legt Gegenstand und Weg der Messung vor dem ersten Lauf fest.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
