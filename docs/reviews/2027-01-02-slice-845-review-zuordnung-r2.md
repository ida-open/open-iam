# Review-Report: slice-845/843, Nachschau Zuordnung und abgebrochene Läufe — 2027-01-02

**Review-Art:** Code, Nachschau zu F-1, F-2, F-4 und gezielte Prüfung der abgebrochenen Läufe.

**Gegenstand:** `224a642bc` (Zuordnung), `c35a28c1e` (Vermerk, Laufskript in der Freigabe, temporärer Ordner), beide am
Stand `224a642bc`.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

**Eingangs-Kontext:** [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md),
SPEC-542 Anm. 10 Nr. 13, Sensor-Beschreibung der Klassenauswahl, erster Report.

## Ausgang der früheren Findings

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | behoben | alle vier Fälle der Tabelle richtig, Konstruktor, `beforeAll` und `Class.forName` je in beiden Reihenfolgen |
| F-2 | behoben | Mutation `return false` durch `continue`: die Bibliotheksfälle, `Gebaut` und die beiden eigenen mit `Class.forName` rot |
| F-3 | bleibt INFO | kein Handlungsbedarf |
| F-4 | behoben | die Fälle heißen „Vorbereitung …“ |

Regulärer Weg ist allein: JDK und Sonde, darüber JUnit, darunter JDK und die Starter `org.gradle.`,
`worker.org.gradle.`, `probe.`. Jeder andere Rahmen, `ServiceLoader` und ein Faden ohne Starter zählen für alle.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R2-1 | MEDIUM | Stirbt der Testprozess, bevor eine Testklasse einen Fall meldet (etwa in `beforeAll`), hat sie kein Ergebnis. `abschliessen` verwirft allein Testklassen mit Ergebnis ungleich `PASS`, gibt 1 zurück, und das Laufskript löscht den Vermerk. Ihr früheres `PASS` bleibt. Nach einem roten Lauf mit `voll` übernimmt der nächste alle Testklassen und endet grün. | SPEC-542 Anm. 10 Nr. 13 e) `NICHT-BESTANDEN`; Sensor-Beschreibung „Jeder rote Lauf löscht …“; Kopf von `integration-test.sh` | `Auswahl.java` · `for (String klasse : ergebnisse.faelle.keySet())` in `abschliessen`; `integration-test.sh` · `[ "$rc" -gt 1 ] \|\| OFFEN=0` | ja, unten; kein vorhandener Fall | Roter Lauf lässt bestandenes Ergebnis stehen |
| R2-2 | INFO | Endet Gradle rot, obwohl jeder gemeldete Fall `PASS` ist, bleiben oder entstehen die Einträge, und der nächste Lauf ist grün, ohne zu fahren. Mit `aus` verwirft derselbe Ausgang alle. Nr. 13 d) lässt Einträge eines roten Laufs zu; ob das auch ohne rote Testklasse gemeint ist, entscheidet der Verfasser. | SPEC-542 Anm. 10 Nr. 13 d) | `integration-test.sh` · `GRADLE="$rc"` | ja | Roter Lauf lässt bestandenes Ergebnis stehen |

### Gegenbeispiel zu R2-1

Laufskript mit den Stellvertretern der Probe für Gradle und Docker; die Testklassen fahren wirklich.

| Schritt | Ergebnis |
|---|---|
| grüner Lauf mit Auswahl | 8 gelaufen |
| `voll`, der Bericht von `EinsTest` fehlt, Gradle-Exit 1 | „EinsTest: kein Ergebnis“, Exit 1 |
| Lauf mit Auswahl | 0 gelaufen, 8 übernommen, Exit 0 |

Dasselbe mit Auswahl, wenn `EinsTest` als Ausnahme trotz passendem Eintrag fuhr und die Ausnahme danach entfällt. In
echtem Gradle endete ein Testprozess in `@BeforeAll` hart: Für diese Testklasse entstand kein Bericht, der Ordner mit
dem Bericht einer früheren bestand. Stirbt er in einem laufenden Fall, meldet Gradle ihn als übersprungen; dann wird
verworfen.

**Abdeckung der Klasse:** Jede gefahrene Testklasse ohne `PASS` verliert ihr bestandenes Ergebnis, auch ohne Ergebnis,
in jedem Modus. Dazu je ein Fall für `voll` und für eine Ausnahme.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Echter Gradle-Testprozess, 5 Testklassen | nachgestellt: Feldtyp allein bei der Testklasse, die ihn nennt; in `einmalig.tsv` keine dieser Klassen. Mit der fremden Erweiterung zählt ihr Laden für alle |
| Unbekannter Faden, der über JUnit lädt | nachgestellt: zählt für alle, beide Reihenfolgen |
| Zwei Läufe mit verschiedener Auswahl, der erste hart beendet | gelesen: je Prozess ein eigener Vermerk; der spätere verwirft die Testklassen des ersten, auch solche außerhalb seiner Auswahl |
| Nachlauf ersetzt den Vermerk | gelesen: `laufen` nennt dann beide Runden, der Vermerk verliert keine |
| Löschen des Vermerks | gelesen: erst nach Verwerfen oder Urteil; Abbruch dazwischen lässt ihn stehen oder trifft schon verworfene Einträge |
| Abbruch zwischen Auswahl und Vormerken | gelesen: noch kein Testprozess gestartet |
| TERM, KILL, leerer oder fremder Vermerk, Ablage nicht beschreibbar | Fälle der Probe gelesen, nicht gefahren |
| Roter Lauf ohne Auswahl, Messlauf, Probelauf | gelesen: verwirft alle Einträge der Einheit |
| Temporärer Ordner je Aufruf | ohne Befund (gelesen) |

## Läufe

Fälle „Vorbereitung“ der Probe mit vier eigenen: grün. Dieselben mit der Mutation zu F-2: rot. Gradle offline mit drei
Zusammenstellungen und drei hart beendeten Testprozessen. Laufskript mit vier eigenen Abläufen.

Nicht gefahren: beide Proben vollständig, `make gates`, Integration, E2E, Docker.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Roter Lauf lässt bestandenes Ergebnis stehen

## Verdikt

**Merge-blockierend:** ja, wegen R2-1. Die Zuordnung (F-1, F-2, F-4) ist frei.

Die Freigabemessung fährt ihre vollen Läufe mit `aus` und ist von R2-1 nicht verfälscht. Die Korrektur ändert aber eine
Datei, deren Prüfsumme in der Freigabe steht, und macht eine vorher gemessene Freigabe ungültig. Sie gehört davor.

**Übergabe:** an den Implementer; es genügt, die beiden neuen Fälle zu R2-1 zu belegen. Die DoD prüft der Verifier.

## Nachtrag: Nachschau der Korrektur

**Gegenstand:** `b84f2d9b7`, allein die Korrektur zu R2-1 und R2-2. · **Datum:** 2027-01-02

| ID | Ausgang | Beleg |
|---|---|---|
| R2-1 | behoben | `voll`, Auswahl und Ausnahme, die danach entfällt: Die Testklasse ohne Ergebnis fährt im nächsten Lauf (Fälle des Slice, selbst gefahren) |
| R2-2 | behoben | Gradle rot ohne rote Testklasse: Alle gefahrenen fahren wieder, die nicht gefahrenen bleiben übernommen (ebenso) |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R2-3 | MEDIUM | `klassenauswahl_verwerfen` entfernt das ganze Verzeichnis der Testklasse, auch den Vermerk `WECHSELND`. Nach einem Gradle-Ende ohne rote Testklasse fährt eine wechselnde einmal als `NEU`, besteht und wird danach bei unverändertem Eingang übernommen. Jeder rote Lauf mit `aus` nimmt denselben Weg, schon vor dieser Korrektur (gelesen). | SPEC-542 Anm. 10 Nr. 13 f) „bekommt keinen Eintrag, bis sich ihr Eingang ändert“ | `klassenauswahl.sh` · `mv -T "$ort/$1${klasse:+/$klasse}"` | ja, unten; kein vorhandener Fall | Verwerfen nimmt mehr als das `PASS` |
| R2-4 | LOW | Mit `voll` nennt der Bericht keine gelaufenen Testklassen. `klassenauswahl_erklaert` findet deshalb nie eine rote, meldet „keine Testklasse ist rot“, obwohl eine rot ist, und verwirft die Einträge aller. Das ist sicher, aber die Meldung ist falsch, und unbeteiligte Testklassen verlieren ihr `PASS`. | Sensor-Beschreibung „Roter Lauf und Stempel“ | `klassenauswahl.sh` · `grep -q '^  gelaufen  *[^ ]* FAIL$'`; `Auswahl.java` · `if (!an)` in `berichten` | ja, nachgestellt; kein vorhandener Fall | Verwerfen nimmt mehr als das `PASS` |

Ablauf zu R2-3: `EinsTest` erst rot, dann grün, also `WECHSELND`, und fährt in jedem Lauf. Gradle-Exit 1 ohne rote
Testklasse. Nächster Lauf: `EinsTest` fährt und besteht. Übernächster Lauf: keine Testklasse fährt.

**Abdeckung der Klasse:** Verwerfen nimmt allein bestandene Einträge, wie es der Vermerk nach einem harten Ende schon
tut; rote und wechselnde bleiben, ohne Auswahl ebenso. Dazu je ein Fall für `aus` und für das Ende ohne rote Testklasse
sowie einer für `voll` mit einer roten Testklasse, deren Eingang sich geändert hat.

**Nicht gefahrene Testklassen:** Mit Auswahl behalten sie ihre Einträge. Zu Unrecht behält keine ihr `PASS`.

**Verdikt:** Merge-blockierend: ja, wegen R2-3. Die Messwerte verfälscht es nicht, aber die Korrektur ändert eine Datei,
deren Prüfsumme in der Freigabe steht, und gehört deshalb vor die Messung. Sind die Fälle dazu grün, ist sie frei; eine
weitere Nachschau braucht es nicht.
