# Slice slice-863: Übernahme mit zwei Gruppen, bei Keycloak und an der Welle-Closure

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
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) ·
ADR-0249 (Stempel und Auswahl je Testklasse) · <!-- d-check:ignore (liegt noch nicht auf main) -->
ADR-0252 (Übernahme bei E2E) · <!-- d-check:ignore (liegt noch nicht auf main) -->
ADR-0254 (Freigabemessung) <!-- d-check:ignore (liegt noch nicht auf main) -->

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1, 6, 12 und 13, `SPEC-513` Anm. 6 Nr. 7 und `SPEC-089`, mit dem Text
zu den drei zuletzt genannten ADRs. Sie und die Nummern 12 und 13 liegen noch nicht auf `main` (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Übernahme aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) gilt auch mit zwei Gruppen
und bei `make keycloak-e2e-embedded`, und der volle Lauf an der Welle-Closure entfällt, wenn keine Übernahme
unbestätigt ist.

**Anlass.** `slice-844` überspringt Klassen seriell. Fährt fast jede Klasse, ist das langsamer als zwei Gruppen;
Keycloak fährt noch jede Klasse, und die Welle-Closure ebenso.

**Ausdrücklich NICHT in diesem Slice**

- Keine Änderung an Gründen, Regelsatz und Listen für `make e2e-embedded`; sie liefert `slice-844`, und dieser Slice
  benutzt sie. Er ändert dort allein, wie viele Gruppen die ausgewählten Klassen fahren.
- Keine Änderung an den gemeinsamen Dateien der Freigabe (`SPEC-542` Anm. 10 Nr. 13 l) (9)). Was sie für diesen Slice
  brauchen, liefert `slice-844` vor seiner Freigabemessung (§4); sonst misst jedes Ziel neu.
- Kein Stempel der Integration; er gehört zu
  [slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md).
- Keine Änderung an Ablageort und Regeln der Freigabe für zwei Gruppen und keine Wiederverwendung des erzeugten DDL; das
  ist [slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md).
- Kein Entfallen des vollen Laufs an Release-Kandidat oder Release ohne gleichen Commit und Artefakt-Digest:
  [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) verlangt ihn je Release.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Zwei Gruppen.** Gelten beide Freigaben, verteilt `make e2e-embedded` die fahrenden Klassen auf zwei Gruppen,
      zeichnet jede auf und übernimmt die übrigen. Mit einer fahrenden Klasse oder mitfahrenden Vorgängern hat der Lauf
      eine Gruppe.
- [ ] **B. Keycloak.** `make keycloak-e2e-embedded` fährt mit seiner Freigabe in beiden Aufrufen allein die Klassen mit
      geändertem Eingang oder einem Grund und übernimmt die übrigen.
- [ ] **C. Welle-Closure.** Der volle Lauf dort ist allein verlangt, wenn eine unbestätigte Klasse nach einer Änderung
      übernommen wurde oder die Einträge fehlen; die Freigabedatei führt die bestätigten Klassen.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ein Freigabelauf des Runners am Übernahmestand endet mit Exit 0 (`SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei
      Gruppen“), mit Aufzeichnung und vor den Abschlussläufen. Er läuft nach einem Merge von `main` nur erneut, wenn der
      Runner eine Abweichung nach Nr. 1 a) nennt.
- [ ] Die serielle Kontrolle des Freigabelaufs ist zugleich der Lauf in gewöhnlicher Folge der Freigabemessung und der
      Vergleichslauf für A4; sie legt ihre Einträge in der Ablage der Messung ab.
- [ ] Die Freigabe von `make e2e-embedded` ist nach Nr. 13 l) (10) erneuert, weil A Dateien der E2E ändert, und die
      Freigabemessung für `make keycloak-e2e-embedded` ist bestanden (B3).
- [ ] Den Lauf vor dem Review, den der Slice wegen des geänderten Starts der Testprozesse schuldet, erfüllt der serielle
      Lauf der Freigabemessung (Nr. 13 l) (12)); ein eigener läuft nur, wenn sich danach eine Datei außerhalb der
      Ausnahme ändert.
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibungen, die Target-Zeilen in `harness/README.md` und die Rollen-Anweisungen zu den
      Pflichtläufen sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

### Laufzeiten

Reine Laufzeit am Rechner, ohne Warten auf Plätze und ohne Wiederholung nach Korrekturen aus dem Review.

| Lauf | Dauer | Art |
|---|---|---|
| Embedded seriell, ohne Aufzeichnung | 31,5 min (478 Fälle); 48,5 min (518 Fälle) | gemessen, Fremdlast verschieden |
| Embedded seriell, mit Aufzeichnung | 51,7 min (518 Fälle); 56 min (100 Klassen) | gemessen |
| Embedded, zwei Gruppen, ohne Aufzeichnung | 17,0 min | gemessen |
| Embedded, zwei Gruppen, mit Aufzeichnung | 18 bis 30 min | geschätzt, nie gemessen |
| Freigabelauf für zwei Gruppen, ohne Aufzeichnung | 51,5 min (Abbruchprobe 3,0, zwei Gruppen 17,0, seriell 31,5) | gemessen |
| Freigabelauf für zwei Gruppen, mit Aufzeichnung | 52 bis 95 min | geschätzt |
| Erneuerung der Freigabe von Embedded, wie geplant | 1,1 bis 1,2 h; ihr serieller Lauf ist im Freigabelauf enthalten | geschätzt |
| dieselbe, wenn sich auch der Regelsatz ändert | bis 1,3 h | geschätzt, nicht geplant |
| dieselbe, wenn sich auch `einmalig-e2e.tsv` ändert | 2,1 bis 2,2 h | geschätzt, nicht geplant (§6) |
| Neumessung von Persistenz und Embedded, wenn sich eine gemeinsame Datei ändert | 4 bis 6 h, höchstens erwartet 6 bis 8 h; übrige Integrationseinheiten nicht eingerechnet | geschätzt, nicht geplant |
| Keycloak, beide Aufrufe, ohne Aufzeichnung | 3,1 und 3,4 min | gemessen |
| Keycloak, beide Aufrufe, mit Aufzeichnung | 6,6 und 7,2 min | gemessen |
| Freigabemessung Keycloak | 20 bis 35 min: zwei Läufe 7 bis 15, unverändert mit Auswahl 2 bis 4, Berechnung 4 bis 8, Rest Vorbereitung. Der zweite Lauf dient zugleich der Werteliste; dafür kommt kein weiterer hinzu | geschätzt |
| `make integration-test` | rund 9 min, nur bei ungültigem Stempel | Angabe ohne Messbericht |
| Abschlussläufe Embedded und Keycloak | 21 bis 37 min mit zwei Gruppen, 54 bis 72 min seriell | geschätzt |

| Summe für den Slice | Dauer, geschätzt |
|---|---|
| wie geplant: gemeinsame Teile aus `slice-844`, serielle Läufe zusammengelegt | rund 2¼ bis 3½ h |
| serielle Läufe getrennt | rund 3 bis 4¾ h |
| gemeinsame Dateien erst in diesem Slice geändert | rund 5 bis 8½ h, ungünstig über 10 h |

## 3. Plan (vor Code)

**Reihenfolge im Slice:** Keycloak (B) wird zuerst gebaut, dann A und C. Gemessen werden A und B an einem Stand, weil B
mit `referenzanwendung/build.gradle.kts` auch einen Eingang der Freigabe für zwei Gruppen ändert.

**Eigene Dateien:** Keycloak hat einen eigenen Regelsatz und eigene Listen der Werte, der erzeugten Dateien und der
Ausnahmen; die Listen von Embedded bleiben unverändert. `einmalig-e2e.tsv` benutzen beide Targets. Ändert der Slice
dennoch eine gemeinsame Datei, misst jedes Ziel neu, die Persistenz zuerst; ändert er eine Datei der E2E, die Embedded
benutzt, erneuert er dessen Freigabe nach `SPEC-542` Anm. 10 Nr. 13 l) (10).
A tut das mit `durchstich.sh` und dem Runner.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/durchstich.sh`, `tools/repo/durchstich-auswahl.sh`, `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt`, `EmbeddedSession.kt`, Runner `embedded.py` | update | A: fahrende Klassen auf zwei Gruppen verteilen; je Gruppe eine Aufzeichnung, Zusammenführung; `durchstich-auswahl.sh` liest die Ereignisse jeder Gruppe statt allein der ersten; Überschneidung allein ohne Übernahme; `qualify` zeichnet auf |
| eigene Gradle-Datei `keycloak-auswahl.gradle.kts` der Referenzanwendung | neu | B: Auswahl, Aufzeichnung und feste Folge der Testklassen an `keycloakTest` und `ganzerWegTest`; das Messskript kehrt die Folge um |
| `referenzanwendung/build.gradle.kts` und ihre Sollform für `make architecture-check` | update | B: bindet die eigene Datei ein; `maxHeapSize` an beiden Tasks |
| `tools/repo/durchstich-keycloak.sh` | update | B: auswählen, dann erst Testdienste starten; `compose-generator.yaml` als Dienst nennen |
| `keycloak.regelsatz`, `wechselnd-keycloak.tsv`, `erzeugt-keycloak.tsv`, `ausnahmen-keycloak.tsv` und die Liste der eingebauten Fehler für Keycloak unter `tools/repo/aufzeichnung/` | neu | B: Regeln, Werte und Dateien allein von Keycloak, je mit Grund |
| `freigabe.tsv` unter `tools/repo/aufzeichnung/` | update | A, B, C: Zeile von Embedded gilt auch für zwei Gruppen; Zeile für Keycloak; bestätigte Klassen |
| `tools/repo/e2e-report.sh`, `tools/repo/e2e-report-selbsttest.sh` | update | C: liest den Vermerk der Übernahme und die bestätigten Klassen, die `slice-844` schreibt, und entscheidet, ob die Welle-Closure übernehmen darf |
| `tools/repo/aufzeichnung-probe.sh`, `tools/repo/aufzeichnung-freigabe.sh` | update | Proben und Freigabeläufe |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, Sensor-Beschreibungen, `.claude/agents/`, `.claude/commands/` | update | Verhalten, Grenze, Pflichtläufe |

**Werte des Laufs bei Keycloak**, gelesen aus `durchstich-keycloak.sh` und der Build-Datei der Referenzanwendung, vor
dem Einschalten an den zwei Läufen aus B3 abzugleichen; die Messung geht dem Lesen vor:

| Name | Was zählt |
|---|---|
| `OPENIAM_KEYCLOAK_COMPOSE_PROJECT`, `openiam.keycloak.composeProject`, `OPENIAM_KEYCLOAK_CLIENT_SECRET`, `OPENIAM_KEYCLOAK_CA_FILE`, `OPENIAM_KEYCLOAK_SECRET_FILE`, `openiam.keycloak.caFile`, `openiam.keycloak.secretFile` | nichts; das Geheimnis steht in keiner Aufzeichnung |
| Dateien `keycloak-zugang.json` und `server.pem` im Laufverzeichnis | Inhalt ohne Geheimnis und Zertifikat; er steht ohne sie schon vor der Auswahl fest |
| `OPENIAM_KEYCLOAK_URL`, `openiam.keycloak.url` | Adresse ohne Rechner und Port |
| `OPENIAM_KEYCLOAK_COMPOSE_FILES`, `openiam.keycloak.composeFiles` | Einträge in ihrer Reihenfolge, ab der Wurzel |
| `OPENIAM_KEYCLOAK_KEYSTORE_PASSWORD`, `OPENIAM_KEYCLOAK_TLS_DIR` | nichts; das Kennwort ist ein Geheimnis und steht in keiner Aufzeichnung |
| `java.io.tmpdir` | Pfad ohne den je Aufruf neuen Ordner; eigene Zeile in `wechselnd-keycloak.tsv` |
| Dateien des Schemagenerators unter `java.io.tmpdir` | Image, Aufruf und Schema; eigene Zeile in `erzeugt-keycloak.tsv` |
| `tools/repo/integration/compose-generator.yaml` | zählt als Dienst des Targets |
| `-Xmx` der Testprozesse | der Wert; `maxHeapSize` steht ausdrücklich an `keycloakTest` und `ganzerWegTest`, sonst setzt Gradle ihn erst beim Start, und die Auswahl kennt ihn nicht |

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Verteilung | Auswahl von 0, 1, 2 und mehr Klassen bei beiden Freigaben: keine, eine, zwei, zwei Gruppen; jede ausgewählte läuft genau einmal. Klasse in beiden Gruppen: kein Erfolg. Zwei Klassen ohne zeitliche Überschneidung, andere übernommen: Exit 0, der Nachweis nennt die fehlende Überschneidung; ohne Übernahme wie bisher kein Erfolg | Zwei Gruppen bei einer Klasse; Überschneidung immer oder nie verlangt; Klasse in beiden Gruppen angenommen | Probe, E2E |
| A2 Zwei Aufzeichnungen | Zwei Gruppen mit gemeinsam benutzter Klasse: Eingang je Testklasse wie seriell; eine Testklasse in beiden Aufzeichnungen: Exit 2 | Aufzeichnung der zweiten Gruppe ausgelassen; letzte gewinnt | Probe, E2E |
| A3 Roter Lauf | A hinterlässt Daten, an denen B in derselben Gruppe scheitert: Der zweite und der dritte Lauf fahren A und B in einer Gruppe und bleiben rot. Besteht die serielle Kontrolle bei gleichem Eingang, erlischt die Freigabe für zwei Gruppen, und die Klasse ist `WECHSELND`. Die Vorgänger beider Gruppen fahren, die der ersten zuerst | Zwei Gruppen trotz mitfahrender Vorgänger; allein die Vorgänger der ersten Gruppe; Freigabe bleibt | Probe |
| A4 Freigabe | Ohne den Beleg mit zwei Gruppen hat jeder Lauf mit Aufzeichnung außer einem Freigabelauf eine Gruppe. Lauf mit zwei Gruppen und serielle Kontrolle desselben Freigabelaufs: je Testklasse dieselben Methoden samt einmaliger Arbeit; jede Abweichung ist nach Nr. 13 a) erklärt. `qualify` fährt voll und zeichnet auf, auch in der Abbruchprobe; die Einträge der seriellen Kontrolle liegen in der Ablage der Messung | Zeile für eine Gruppe gilt für zwei; eine wandernde einmalige Methode gilt als schwankend; `qualify` mit Auswahl; Kontrolle ohne Einträge | Probe, E2E |
| B1 Nichts geändert | Zweiter Lauf am selben Stand mit anderem Port, Projektnamen, Arbeitsbaum, Geheimnis und Zertifikat: keine Klasse läuft, Exit 0, kein Testdienst startet, und das Geheimnis steht in keiner Datei der Aufzeichnung. Anderer Image-Digest: jede läuft mit `EINRICHTUNG`. Anderer Aufruf für das Zertifikat: jede läuft. | Geheimnis zählt roh; Dienste vor der Auswahl gestartet | Probe, E2E |
| B2 Zwei Aufrufe | `keycloakTest` und `ganzerWegTest` haben je eigenen Bestand, eigene Auswahl und eigenen Abgleich unter der einen Freigabe des Targets; hat ein Aufruf keine fahrende Klasse, startet sein Keycloak nicht. Nachweis und `make e2e-report` nennen jeden Fall einmal | Bestand beider Aufrufe vermischt; Auswahl im zweiten Aufruf ohne Freigabe | Probe, E2E |
| B3 Freigabe Keycloak | Freigabemessung nach Nr. 13 l): je Aufruf ein Lauf in gewöhnlicher und einer in umgekehrter Folge mit denselben Methoden je Testklasse, ein unveränderter Lauf mit Auswahl und eine gemeinsame Berechnung für Schema, Bibliothek, Dienst, Argument und Umgebung der Test-JVM, in der jede Klasse jeden Grund mit Gegenstand nennt. Der Lauf in umgekehrter Folge ist zugleich der zweite Lauf für die Werteliste, aus einem anderen Arbeitsbaum am selben Stand; die Angabe der Folge ist beim Vergleich der Werte ein erwarteter Unterschied. Voraussetzung ist die geltende Freigabe der Persistenz mit denselben Prüfsummen der gemeinsamen Dateien. Unbestimmte Eingänge höchstens 2 % der Klassenzeit. Die Freigabe von Embedded genügt nicht | Je Fehler der zugehörige Eingang entfernt; Folge wird nicht umgekehrt; Freigabe ohne die der Persistenz; Freigabe von Embedded gilt für Keycloak | E2E, Probe |
| B4 Dateien je Ziel | Eine geänderte Datei allein von Keycloak lässt die Freigabe von Embedded gelten und hebt die von Keycloak auf; eine allein von Embedded umgekehrt. `einmalig-e2e.tsv` hebt beide auf | Dateien der E2E zählen für beide Ziele; `einmalig-e2e.tsv` zählt für eines allein | Probe |
| C1 Wann der volle Lauf entfällt | Ein Pflichtlauf übernahm Klasse X nach einer Änderung: Welle-Closure mit Übernahme ist Exit 1. Ein voller Lauf besteht X mit gleichem Eingang: X steht als bestätigt in der Freigabedatei, und die nächste Welle-Closure darf übernehmen, auch wenn X erneut übernommen wurde. Kommt eine übernommene Klasse Y dazu, ist sie wieder Exit 1. Übernahme am unveränderten Stand verlangt keinen vollen Lauf. Klasse nach der Übernahme geändert und gefahren: kein voller Lauf verlangt. Widerspruch oder fehlende Ablage: voller Lauf verlangt. Eine neue Freigabe leert die Liste der bestätigten Klassen; verlangt ist er danach nur bei einem passenden Eintrag mit Vermerk. Voller Lauf am selben Commit und Digest: Nachweis auch für Kandidat und Release; bei anderem Commit oder Digest nicht | Voller Lauf bestätigt eine Klasse ohne vorherige Übernahme; Klassen bleiben nach Widerspruch bestätigt; Y gilt als bestätigt; Digest nicht verglichen; neue Freigabe allein verlangt den vollen Lauf | Probe |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A | A1 bis A4 |
| DoD B | B1 bis B4 |
| DoD C; `SPEC-542` Anm. 10 Nr. 6 c) und Nr. 13 k) (7), Entfallen des vollen Laufs | C1 |
| Nr. 1, Verteilung und Kontrolle; Nr. 13 k) (5) Gruppen | A1 bis A3 |
| Nr. 13 k) (1), Lauf mit zwei Gruppen; (8) Freigabelauf mit Aufzeichnung | A4 |
| Nr. 13 l) (1), (2), (4), (9), (10) und (12) | B3, B4 und die Pflichtläufe in §2; Wirkung, übersprungene Klassen und Breite verlangt (1) für Keycloak nicht |
| Nr. 12 und 13 am Target Keycloak | B1 bis B4; der Kern ist derselbe wie in `slice-844` |
| Fitness Function der [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | A1 und der Freigabelauf |
| Fitness Function und rote Mutationen von ADR-0252 und ADR-0254 zu Gruppen, Welle-Closure und Keycloak <!-- d-check:ignore (liegt noch nicht auf main) --> | A1 bis A4, B1 bis B4, C1 |

## 4. Trigger

**Freigabe:** Der Schnitt teilt den Umfang, dessen Bau der Nutzer am 2027-01-01 mit `slice-844` angeordnet hat.
ADR-0252 und ADR-0254 hat der Nutzer am 2027-01-02 angenommen. <!-- d-check:ignore (liegt noch nicht auf main) -->
Am selben Tag hat er dem Schnitt und den Laufzeiten in §2 zugestimmt. Gebaut wird nach Abschluss von `slice-844`.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Der Nutzer hat dem Schnitt und den Laufzeiten in §2 zugestimmt (erfüllt am 2027-01-02).
- ADR-0249, ADR-0252 und ADR-0254 liegen auf `main`, <!-- d-check:ignore (liegt noch nicht auf main) -->
  ebenso ihr Text der Spezifikation (`SPEC-542` Anm. 10 Nr. 12 und 13).
- [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) liegt in `done/`. Er enthält vor seiner
  Freigabemessung: den Vermerk der Übernahme und die bestätigten Klassen in `Eintrag`, `Eintraege` und `Freigabe`, das
  Lesen einer Freigabe für zwei Gruppen und die Fehlerarten je Ziel statt je Stufe. Das ist dort beauftragt.
- Ein unabhängiges Planreview ist ohne offenen blockierenden Befund (erfüllt am 2027-01-02 mit der Nachschau zum
  [Planreview](../../../reviews/2027-01-02-slice-863-plan-review.md)).
- Kein Slice in `in-progress/` ändert den Runner, `tools/repo/durchstich.sh` oder `tools/repo/durchstich-keycloak.sh`,
  auch `slice-841` nicht.

**Reihenfolge:** 844, 863, 841, nie zwei davon zugleich, weil alle den Runner ändern. `slice-841` folgt zuletzt: Seine
erhaltene Freigabe für zwei Gruppen hilft erst, wenn auch aufgezeichnete Läufe zwei Gruppen haben.

Zwei Gruppen, Keycloak und Welle-Closure schalten sich einzeln ein, je nach ihrem Beleg aus A4, B3 und C1.

- `in-progress` → `next`, wenn Keycloak die 2 % verfehlt: A und C werden geliefert, B geht in einen eigenen Slice.
- `in-progress` → `open`, wenn A4 eine Abweichung zeigt, die Nr. 13 a) nicht erklärt. Zwei Gruppen übernehmen dann
  nicht, und der Architect entscheidet über den fehlenden Eingang.

## 5. Closure-Trigger

Beide Freigabeläufe sind bestanden und im Messbericht belegt, und C1 ist grün. Review und Verifikation bestätigen §2, §7
hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Zwei Testprozesse mit Agent könnten mehr Speicher brauchen, als die Grenzen lassen. Das zeigt erst der Freigabelauf.
  **Ausgang:** offen bis zur Closure.
- Gradle verteilt die Klassen während des Laufs. Eine Klasse kann je Lauf andere Vorgänger haben und deshalb andere
  Methoden erreichen. **Ausgang:** offen bis zur Closure.
- Entfällt der volle Lauf an der Welle-Closure, liegt ein nicht erkannter Fehler bis zum Release-Kandidaten auf `main`.
  **Ausgang:** offen bis zur Closure.

- `einmalig-e2e.tsv` benutzen beide Targets. Braucht Keycloak dort eine Zeile, wird auch die Freigabe von Embedded mit
  einem Lauf in umgekehrter Folge erneuert, 2,1 bis 2,2 h statt 1,1 bis 1,2 h (geschätzt). **Ausgang:** offen bis zur
  Closure.
- `slice-844` könnte ohne einen der gemeinsamen Teile aus §4 messen. Dann ändert dieser Slice gemeinsame Dateien, und
  jedes Ziel misst neu. Der Abgleich vor dem Start zeigt es. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Der Freigabelauf mit Aufzeichnung misst die Speicherspitze.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
