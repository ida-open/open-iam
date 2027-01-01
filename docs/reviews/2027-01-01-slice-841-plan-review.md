# Review-Report: slice-841 — 2027-01-01

**Review-Art:** Plan, vor dem Bau.

**Gegenstand:** Planänderung gegen `6c10d2f2c`: neuer Plan slice-841, zwei Stellen der Roadmap, Nachträge zu AE-33 in
slice-835.

**Skill:** `.harness/skills/reviewer.md` @ Version 19
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- `SPEC-542` Anm. 10 Nr. 1, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
- Runner `embedded.py`, `startprobe.py`, `durchstich.sh`, `durchstich-schema.sh`, `DerivedSchemaProbe.kt`
- Testquellen des Quellsatzes `durchstich`, Generatorstarts je Klasse aus einem seriellen Lauf auf `1ce453386`

Gelesen und gezählt. Kein Gradle-, Gate- oder E2E-Lauf, keine Mutation.

---

## Findings

| # | Kategorie | Befund |
|---|---|---|
| F-1 | MEDIUM | Der Anlass nennt nur das Abmelden. `gradle.sh` ist ein Eingang der Freigabe und änderte sich mit slice-827 am selben Morgen. Die Freigabe wäre am gemessenen Stand `1ce453386` auch ohne Abmelden ungültig gewesen. Eingänge änderten sich seit dem 2026-12-22 an fast jedem Tag. Die Pflicht, dann einen neuen Freigabelauf zu fahren, steht allein in §4 dieses Slice, den nach der Closure kein späterer Slice liest. |
| F-2 | MEDIUM | Die Roadmap vergibt alle vier Arbeitsbäume: zwei an die Kette ab slice-824, zwei an `wave-004-kern`. slice-841 gehört zu `wave-019` und soll „auf dem nächsten freien Platz“ beginnen. Beides zugleich gilt nicht. |
| F-3 | MEDIUM | B7 ist nach einem Merge von `main` mit geänderten E2E-Fällen nicht entscheidbar: Schritt 1 läuft dann ohne die Schlüsselzeile, und die erwartete Zahl fehlt. Der Lauf vorher kostet außerdem einen vollen seriellen E2E-Lauf für eine Frage, die schon beantwortet ist (siehe Zählung). |
| F-4 | LOW | A4 prüft den Ort ohne gesetztes `XDG_STATE_HOME`. Ohne gestelltes `HOME` arbeitet die Probe an der echten Freigabe des Rechners und kann sie löschen. |
| F-5 | LOW | Das Ziel sagt `make e2e-embedded`. Der direkte Aufruf bleibt nach Bauanleitung und Sensor seriell, zwei Gruppen startet allein der Runner. |

### Szenario und Ersatztext

**F-1.** Ein Slice ändert `referenzanwendung/build.gradle.kts` und schließt ab. Niemand fährt `qualify`. Alle folgenden
Läufe sind wieder seriell, obwohl die Datei der Freigabe noch liegt.

- §1 Anlass, nach „seriell 3.020, 3.715 und 4.282 s, unter fremder Last“: „Am Stand dieser Läufe hatte sich mit
  slice-827 zudem `tools/repo/gradle.sh` geändert; auch eine erhaltene Freigabe hätte dort nicht gegolten.“
- §2, Abschlusspunkt „Bauanleitung, Sensor und Messbericht“: „Bauanleitung, Sensor und Messbericht sind nachgezogen.
  Die Bauanleitung und `.claude/commands/implement-slice.md` verlangen: Ändert ein Slice einen Eingang der Freigabe,
  fährt er nach dem letzten Merge von `main` `embedded.py qualify` vor seinen Abschlussläufen.“
- §3, Zeile `docs/developer/bauen-und-testen.md` um diese Regel ergänzen; neue Zeile
  „`.claude/commands/implement-slice.md` | update | A: Freigabelauf bei geändertem Eingang“.
- Roadmap, Begründung der neuen Zeile: „Ohne gültige Freigabe für zwei Gruppen sind die Läufe seriell. Jeder folgende
  E2E-Lauf profitiert.“

**F-2.** Wird ein Platz von `wave-004-kern` frei, beanspruchen ihn nach der Roadmap sowohl deren nächster Slice als auch
slice-841. Der Nutzer entscheidet mit der Baufreigabe. Ersatztext für die Liste der Plätze in der Roadmap:
„Ausnahme: [slice-841] nimmt einmalig den nächsten frei werdenden Platz von `wave-004-kern`; danach gilt die
Aufteilung wieder.“

**F-3.** Ersatz für Schritt 1 und den Absatz darunter: „Vorher: der vorhandene serielle Lauf auf `1ce453386` mit 231
Starts, seiner Fallliste und seiner Laufzeit. Nach der Zählung im Planreview haben 164 von 219 Aufrufen einen schon
benutzten Schlüssel.“ Ersatz für die Erwartung in B7: „`schema migrate` startet den Generator immer. Je Testprozess
schreibt die Hilfe ins Protokoll: Aufrufe, verschiedene Schlüssel, Starts von `schema migrate`. In jedem der beiden
Läufe ist die Zahl der Dateien unter `generators/` gleich 2 für die gemeinsame Datenbank plus der Summe aus
verschiedenen Schlüsseln und Starts von `schema migrate` beider Prozesse.“ C1 vergleicht dann serielle Kontrolle und
zwei
Gruppen miteinander und mit der Fallliste auf `1ce453386`; abweichende Fälle nennt der Messbericht mit dem Slice, der
sie geändert hat. Der Rückweg in §4 wegen des Viertels entfällt.

**F-4.** A4, Probe: „… Jeder Fall setzt `HOME`, `XDG_STATE_HOME` und `XDG_RUNTIME_DIR` auf ein Wegwerfverzeichnis; die
Freigabe des Rechners bleibt unberührt.“ Dasselbe gilt für A1 und A5.

**F-5.** „**Ziel:** Der Runner fährt `make e2e-embedded` auch nach dem Abmelden mit zwei Gruppen, solange die Eingänge
der Freigabe gleich sind, und jeder Testprozess erzeugt gleiches DDL nur einmal.“

## Antworten auf die Prüffragen

**1. Ort und Bindung.** Gleichwertig. Spezifikation und ADR nennen keinen Ablageort; sie binden an CPU, RAM,
Systemstart, Grenzen und Dateien. Alle stehen in der Freigabe selbst und werden bei jedem Start verglichen. Die Kennung
des Systemstarts ersetzt das, was bisher das Löschen des Laufzeitverzeichnisses leistete, und trennt auch Rechner mit
gemeinsamem Benutzerverzeichnis. Teilen sich zwei Rechner die Datei, überschreiben sie einander; die Folge ist ein
serieller Lauf, keine falsche Freigabe. Das Verzeichnis bekommt Rechte 0700 wie bisher. Buchungen bleiben am alten Ort.
Eine ADR oder eine Änderung der Spezifikation braucht die Verlegung nicht.

**2. Schlüssel.** Vollständig: Das Ergebnis hängt an Schema, Image mit Digest und Argumenten. Benutzerkennung,
Speichergrenze und Pfad des Arbeitsverzeichnisses ändern es nicht, das Netz ist abgeschaltet. Kein Aufrufer liest
nach einem Erfolg `generator.log` oder eine andere Nebendatei. Kein Fall vergleicht zwei Ergebnisse desselben Schemas;
ein nicht deterministischer Generator fiele heute ebenso wenig auf. Ich habe keinen Fehler gefunden, den heute ein Test
fände und danach keiner.

**3. Wirkung.** Hoch. Teil B bleibt, eine Ablage über Läufe hinweg ist nicht nötig.

| Zählung | Aufrufe |
|---|---|
| Starts im Lauf, davon für die gemeinsame Datenbank | 231, davon 2 |
| `schema migrate` in den Tests | 10 |
| `schema generate` in den Tests | 219 |
| davon verschiedene Schemas | 55 |
| davon Wiederholungen in einem Prozess (seriell) | 164, also 75 % |
| davon Wiederholungen bei zwei Gruppen, 2 000 zufällige Aufteilungen | 144 bis 154, Median 148 |

Die größte Gruppe ist das Schema der Archivablage mit 45 Aufrufen. Es folgen 18 Aufrufe für das Schema der
Berechnungsketten und je 12 für das der Basiskomposition und das der Testtypen des Objektspeichers. Innerhalb
einzelner Klassen wiederholen sich 76 Aufrufe.
Mit 1,3 bis 2,0 s je Start aus der früheren Ausgleichsrechnung spart das seriell rund 215 bis 330 s und bei zwei
Gruppen rund 95 bis 150 s Laufzeit. Eine Ablage über Läufe brächte bei zwei Gruppen höchstens weitere 45 bis 70 s.
Grundlage ist die Zuordnung jedes Aufrufs zu seiner Typregistratur im Quelltext; die Zahl je Klasse stimmt für alle
Klassen mit dem Lauf überein. Aufgezeichnete Schlüssel aus Einzelläufen von elf Klassen passen dazu. Die Sekunden sind
geschätzt, nicht gemessen.

**4. Zellen, DoD, Roadmap.** A1 bis A6 und B1 bis B6 sind entscheidbar, jede Mutation trifft ihre Zelle. B7 und die
Roadmap siehe F-3 und F-2. Die Zugehörigkeit zu `wave-019` passt zum Gegenstand.

**AE-33 in slice-835.** Stimmt mit dem bestandenen Text überein: Ein nicht lesbares Verzeichnis tritt nur am Zugang auf,
„kein weiterer Zugriff“ ist schärfer als „kein weiterer Durchlauf“, und die eigene Registry je Fall ändert keine
Erwartung.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Erlöschen und Ersetzen der Freigabe nach b) bis d) | ohne Befund: Alle Stellen benutzen `PROFILE`, die Verlegung zieht sie mit |
| Mindestens zwei Generatorstarts in der Messprüfung | ohne Befund: Die zwei Starts der gemeinsamen Datenbank bleiben |
| Trennung der Gruppen | ohne Befund: Die Ablage liegt im Speicher je Prozess |
| `schema.yaml` und `schema.sql` bei einem Treffer | ohne Befund: Zwei Klassen lesen `schema.sql` später, B1 deckt das ab |
| Hilfe unter `src/test` | ohne Befund für diesen Slice; das Risiko zu einer späteren Trennung steht in §6 |

## Verdikt

**Nicht bestanden, mit kleinen Korrekturen annehmbar.** F-1 bis F-3 vor dem Start beheben, F-4 und F-5 gleich mit.
Danach genügt eine Nachschau auf diese Stellen.
