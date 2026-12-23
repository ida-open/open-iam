# Review-Report: ADR-0163, Gleichheit pseudonymisierter Werte in Regeln — 2026-12-22

**Review-Art:** Design — ADR, Spezifikations- und Sicht-Entwurf gegen Lastenheft, übrige Spezifikation und angenommene
ADRs.

**Gegenstand:** `e916cff55` (Klarstellung zum Fehlercode) und `44fc2052c` (ADR, Index, Entwurf) auf dem Zweig
`spec-gleichheit`, Basis `8e8e14c2b`. Die beiden Commits liegen nicht auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  dazu Auszüge aus [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md)
- `SPEC-004`, `SPEC-082`, `SPEC-120`, `SPEC-124`, `SPEC-214`, `SPEC-235` bis `SPEC-238`, `SPEC-242`, `SPEC-385`,
  `SPEC-386`, `SPEC-388`, `SPEC-393`, `SPEC-401`, `SPEC-440`, `SPEC-441`, `SPEC-456`, `SPEC-457`, `SPEC-460` bis
  `SPEC-462`, soweit sie den Gegenstand berühren; `ARC-061` und die Port-Tabelle der Sicht
- Zweig `slice-078`, nur gelesen
- `AGENTS.md` (Hard Rules)

Die Abläufe sind am Text hergeleitet. Kein Test wurde gefahren; gelaufen ist allein die Doku-Prüfung.

---

## Findings

S1 ist der frühere, S2 der neue `MAC`-Schlüssel. Beide sind lesbar, solange nichts anderes dasteht.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Vergleich einer früheren Prozessposition unter S2 mit einem Bestandswert, der allein Formen unter S1 trägt, endet mit `EVALUATION_ERROR`, obwohl S1 lesbar ist. Das Lastenheft sagt die Gleichheit für diesen Fall zu und nimmt allein vernichtete Schlüssel aus (Ablauf 1). | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) „Solange ein früherer Schlüssel lesbar ist, bleiben Gleichheit und Eindeutigkeit über Pseudonyme unter altem und neuem Schlüssel hinweg entscheidbar“ | `spec/specification.md` · „einen früheren Wert, zu dem das Framework keine Gleichheitsformen mehr führt“; [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 3 | ja — Engine-Fall nach Ablauf 1 in `make test` | Benannte Grenze hebt Zusage auf |
| F-2 | MEDIUM | Die Folge eines Ausfalls von `keys` für die Verarbeitung ohne Aufrufer fehlt in der ADR: Ein Prozessschritt verbraucht Versuche und endet in `FAILED`, einem Endzustand. Derselbe Ausfall in der Prüfung auf Vorteile desselben Schritts wird als `POLICY_UNAVAILABLE` ohne Höchstzahl wiederholt (Ablauf 2). | SPEC-457 Nr. 2, SPEC-214, SPEC-124; SPEC-401 Nr. 3 e) (3) | [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) · „auch beim Anlegen“; keine Zeile der Fitness-Tabelle nennt die Folge für Instanz oder Auftrag | ja — Fall mit Ausfall über alle Versuche | Folge der Entscheidung nicht benannt |
| F-3 | MEDIUM | Die Regel zu `keys` erkennt allein `.keys(` und `::keys`. Ein Aufruf mit implizitem Empfänger (`with(keyProvider) { keys(tenantId) }`) und einer mit Leerraum oder Zeilenumbruch zwischen Punkt, Name und Klammer bleiben ohne Befund. Beide sind weder Beispiel noch benannte Grenze. Die ADR sagt die Regel ohne Einschränkung zu. | Reviewer-Skill „Wächter-Rand“; [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) | `spec/specification.md` · „ruft `keys` an einem Empfänger auf (`.keys(`) oder verweist darauf“; [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 8 | ja — Beispiel in `make architecture-fixtures` | Wächter-Rand |
| F-4 | MEDIUM | Der Entwurf und `slice-078` ändern in SPEC-082 denselben Absatz und legen je eine Tabellenzeile `ARCH-NEG-11` an. Der Merge hat dort einen Konflikt. Auch inhaltlich gehen die Texte auseinander: `slice-078` lässt den Lesepfad in `blf-engine` ganz beim Review, der Entwurf weist den Aufruf dort ab; der Entwurf lässt `-20` beim Review, `slice-078` weist den Namen ab. | Reviewer-Skill „zwei Stellen derselben Festlegung ohne Abgleich“ | `spec/specification.md` · „`-11` außer dem Aufruf von `keys` (unten), `-19`, `-20`“ | ja — `git merge-tree` der beiden Zweige meldet den Konflikt | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | LOW | Die Konsequenz „in der Regel nicht entscheidbar“ trifft nicht zu. Eine frühere Position unter S1 ist gegen jeden Wert mit einer Form unter S1 entscheidbar, also auch gegen neu gesetzte. Es scheitert allein die Richtung aus F-1. Der Operator erhält so ein falsches Bild vom Umfang der Grenze. | SPEC-235 Nr. 7, SPEC-238 Nr. 1 d) | [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) · „ist nach einem Schlüsselwechsel in der“ | nein | Begründung weiter als die Quelle |
| F-6 | LOW | „Zwei solche Positionen sind nicht vergleichbar“ gilt auch bei gleicher Form unter demselben lesbaren Schlüssel, etwa für `eq` eines Attributs mit sich selbst. Der allgemeine Satz in Nr. 1 nennt zwei Werte mit derselben Form unter einem lesbaren Schlüssel gleich. | SPEC-238 Nr. 1, Grundsatz vor a) | `spec/specification.md` · „Zwei solche Positionen sind nicht vergleichbar.“ | ja | Zwei Stellen derselben Festlegung ohne Abgleich |

### Ablauf 1 zu F-1

1. Objekt M trägt im Attribut `email` den Klartext K, geschrieben unter S1. Seine Gleichheitsformen: allein S1.
2. S2 wird eingeführt und aktiv. S1 bleibt lesbar.
3. Objekt O wird auf `email` = K geändert (Version 5). Der Objektzustand trägt die Form unter S2, die Gleichheitsformen
   stehen unter S1 und S2. Das Ereignis löst einen Prozess aus, dessen Schritt `email` von O mit `email` von M
   vergleicht.
4. Vor dem Schritt ändert jemand `email` von O auf L (Version 6). SPEC-235 Nr. 7 a) ersetzt die Gleichheitsformen; die
   Form von K unter S1 ist weg.
5. Der Kandidat der Ereignisgrundlage liest die Position aus Version 5, also K unter S2. Diese Form steht weder unter
   den gespeicherten noch ist sie die des gesperrten Stands. Für sie zählt allein S2; M hat dort keine Form.
6. Ergebnis: `EVALUATION_ERROR`. Ohne Schritt 4 wäre das Ergebnis „gleich“. Ob der Vergleich gelingt, hängt am
   Zeitpunkt des Workers. Jede Wiederholung scheitert gleich, solange niemand M neu setzt; nach erschöpften
   Versuchen geht die Instanz nach
   `FAILED`. Das gilt auch, wenn der Kandidat des gesperrten Stands auswertbar wäre, und auch für einen Schritt, der
   eine Rolle entzieht.

[ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) verwirft ihre Alternative B
mit genau diesem Grund: Nicht entscheidbar, solange der frühere Schlüssel noch lesbar ist, schließe das
Lastenheft aus. Der
Re-Evaluierungs-Trigger von [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) behandelt die
Zusage dagegen als künftige Forderung. Die Zeile „Engine-Tests, Lesebild“ würde die Abweichung als Soll festschreiben.

### Ablauf 2 zu F-2

`keys` antwortet nicht. Ein Prozess entzieht nach einem Abteilungswechsel eine Rolle (`END_ASSIGNMENT`), wenn ein
Vergleich zweier pseudonymisierter Werte zutrifft. Nach SPEC-214 gelten 8 Versuche mit Backoff ab 2 s und Faktor 2,
zusammen gut vier Minuten Wartezeit. Dauert der Ausfall länger, endet die Instanz in `FAILED`; nach der Rückkehr der
Schlüsselverwaltung holt sie den Entzug nicht nach, die Rolle bleibt.

Was ein Ausfall von `keys` sonst aufhält:

| Weg | Folge |
|---|---|
| Löschen eines Objekts, Austritt, Fristende, Widerruf, Entzug aus Rezertifizierung | nicht betroffen, dort läuft keine Validierung (SPEC-461 Nr. 3 a) und d)) |
| `deleteRelation`, `removeRelations` von Hand | abgewiesen, solange der Ausfall dauert, wenn eine Validierung den Vergleich erreicht; danach wiederholbar |
| Neuberechnung | jeder Fehler zählt einen Versuch; nach 8 Versuchen Quarantäne, von dort Wiederaufnahme durch Berechtigte (SPEC-004) |
| Prozessschritt, auch `DELETE_RELATION` und `END_ASSIGNMENT` | nach erschöpften Versuchen `FAILED`, endgültig |

Nicht blockierend: Dieselbe Folge hat heute jeder andere technische Fehler eines Schritts, und nichts Unerlaubtes wird
erlaubt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Rahmen des Lastenhefts: nur Existenz und Gleichheit, kein Klartext, kein fremder Mandant | geprüft, ohne Befund: Die Regel erhält nur das Ergebnis, die Sicht gilt für einen Mandanten, eine fremde Kennung ergibt die leere Liste (`PDS-CT-06`) |
| Rückschluss über unterscheidbare Fehler | geprüft, ohne Befund: `validate` und `evaluate` verlangen Leserechte auf alles Gelesene und für vorgegebene Werte `pseudonym.query` mit Audit (SPEC-456 Nr. 6). `EVALUATION_ERROR` verrät höchstens, dass ein gemeinsamer Schlüssel fehlt |
| `CONFLICT` bei nicht zueinander passendem Wert und Formen | geprüft, ohne Befund: keine Endlosschleife. SPEC-441 Nr. 2 e) begrenzt auf 5 Ausführungen, danach `PERSISTENCE_UNAVAILABLE`; jede Ausführung liest neu. Ein vernichteter Schlüssel bei gleicher Version löst keinen `CONFLICT` aus |
| Eigene Schreibvorgänge, gesetzte Werte, `validate` ohne Tresoreintrag | geprüft, ohne Befund |
| Neuberechnung und wiederholte Auswertung | geprüft, ohne Befund außer der Folge des Ausfalls in F-2 |
| Startbedingung ohne `blf-policy` | geprüft, ohne Befund: SPEC-235 Nr. 1 und SPEC-388 Nr. 1 stimmen überein; Attribute allein mit `TOKENIZED` brauchen die Quelle zu Recht nicht. Die ADR verlangt den Fall an der gebauten Komposition ohne und mit `blf-policy`, mit roter Mutation |
| Bestand gegen die Regel `.keys(` | durchsucht: Keine Hauptquelle außerhalb von `blf-security` und Testkit trifft sie heute. Den Fehlbefund an fremden Typen nennt der Entwurf als Grenze |
| `e916cff55` | geprüft, ohne Befund: reine Klarstellung. SPEC-460 Nr. 5 und SPEC-462 Nr. 8 legen `PROCESS_DEFINITION_INVALID` schon fest. Die Zeilen halten 120 Zeichen; das Doku-Gate lief nicht an diesem Commit allein |
| Referenz-Richtung, `Schärft:`, Historie | geprüft, ohne Befund: Der Entwurf nennt weder ADR noch Slice, `Schärft:` deckt jeden geänderten Abschnitt der Spezifikation, `44fc2052c` führt keine Historie-Zeile |
| Verhältnis zu [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) | Leseweg und Filter passen, Ergänzung ohne `Supersedes` ist richtig; Widerspruch allein in F-1 |

**Suchausdrücke** in `spec/`: `Gleichheitsformen`, `equalityForms`, `PolicyDataSource`, `PSEUDONYMIZATION_UNAVAILABLE`,
`PORT_NOT_CONFIGURED`, `EVALUATION_ERROR`, `EVALUATION_TIMEOUT`, `EVALUATION_BASIS_DORMANT`, `ARCH-NEG-11`.
Im Quelltext:
`keys(` und `::keys` in Kotlin und Java. Gelesen sind die Abschnitte aus dem Eingangs-Kontext; die übrigen Treffer sind
allein in der Trefferzeile gesichtet.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Benannte Grenze hebt Zusage auf · Folge der Entscheidung nicht benannt ·
Wächter-Rand ·
Zwei Stellen derselben Festlegung ohne Abgleich · Begründung weiter als die Quelle

„Benannte Grenze hebt Zusage auf“ stand schon im Report vom selben Tag zu den Urhebern früherer Prozessschritte.

## Verdikt

**Merge-blockierend:** ja, allein wegen F-1. F-2 bis F-4 blockieren nach dem Maßstab des Auftrags nicht
(blockierend ist,
was falsch, unsicher oder nicht baubar ist): F-2 betrifft die Verfügbarkeit, F-3 einen Rand, den das Review weiter hält,
F-4 die Reihenfolge der Übernahme. Der Leseweg, der Dekorator, die Startbedingung und der Umgang mit `CONFLICT` tragen.

**Entscheidungen des Operators:**

- **Anforderung (zu F-1):** Gilt die Zusage in
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) auch für frühere Werte,
  die ein laufender Prozess noch vergleicht? Nach dem Wortlaut ja. Soll sie es nicht, ist das eine Änderung des
  Lastenhefts und keine Festlegung der ADR.
- **Technik (nur bei Ja):** Der Architect legt fest, wie der Vergleich entscheidbar bleibt, und
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 3 ändert sich vor der Annahme.
- **Technik (zu F-2):** Soll ein Prozessschritt bei Ausfall der Schlüsselverwaltung nach erschöpften Versuchen endgültig
  scheitern, auch wenn er ein Recht entzieht?

**Übergabe:** Die Findings gehen an den Architect. Der Report ersetzt keine Verifikation.

## Nachtrag: Nachschau an `7d4f7a022`

**Gegenstand:** `5d0734378..7d4f7a022` auf `spec-gleichheit`, gelesen gegen die Findings oben und die fünf Fragen des
Auftrags. Es zählen neue oder nicht behobene blockierende Fehler; alles Übrige ist ein Hinweis. Kein Test gefahren.

### Ausgang der Findings

| Finding | Ausgang |
|---|---|
| F-1 | behoben: Jede Version führt ihre Gleichheitsformen, der Vergleich nimmt die der gelesenen Version (SPEC-235 Nr. 7 e), SPEC-238 Nr. 1 d)) |
| F-2 | behoben: Wiederholung ohne Versuch, Zähler, Logeintrag und Folge sind benannt (SPEC-124, SPEC-684) |
| F-3 | behoben: Impliziter Empfänger, Verweis und Zeilenumbruch sind erfasst, der Rest ist als Grenze benannt |
| F-4 | übergeben: Die ADR nennt die parallele Änderung als Folgepflicht dessen, der als Zweiter auf den Hauptzweig geht |
| F-5 | behoben: Der Satz ist durch die Regel in SPEC-238 Nr. 1 d) ersetzt |
| F-6 | behoben: SPEC-238 Nr. 1 e) nennt den Fall derselben Position eindeutig |

### Antworten auf die fünf Fragen

1. **Schließt es F-1?** Ja. Der später gebildete Wert trägt Formen unter jedem dann lesbaren Schlüssel, also auch unter
   dem früheren. Das gilt für O und M vertauscht, für zwei Zwischenänderungen und für einen Wechsel zwischen Setzen und
   Vergleich. Ein unveränderter Wert behält die Formen seiner Vorversion.
2. **Bleibt etwas zurück?** Kein Befund. Objekt- und Mandantenlöschung nehmen die Formen mit der Historie, auch nach
   einem Restore. Ein vernichteter Schlüssel zählt sofort nicht mehr, der Lauf entfernt seine Formen an jeder Version.
   Audit, Löschprotokoll und Ereignisse tragen keine Formen. Neu ist: Wer einen Datenbankabzug hat, erkennt länger, dass
   ein früherer Wert unter altem und neuem Schlüssel derselbe ist, bis der alte Schlüssel vernichtet ist. Diese
   Gleichheit verlangt
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c); sie ist kein Verstoß.
3. **Gibt es eine einfachere Lösung?** Ja, sie ist nicht verglichen; siehe F-7.
4. **Unbegrenzte Wiederholung:** Sie hält keine Sperre zwischen den Durchläufen und keine andere Instanz an, und sie ist
   am Zähler sichtbar. Sie gilt aber für den Code, nicht allein für den Ausfall (Hinweis 1). Aus
   [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) folgt sie nicht: Dort steht der
   Wiederanlauf, keine Wiederholung ohne Höchstzahl. Sie widerspricht der Anforderung auch nicht und gleicht der
   bestehenden Regel bei nicht erreichbarer Policy (SPEC-382 Nr. 7). Es ist eine technische Entscheidung.
5. **Angenommene ADRs:** Ergänzung, keine Ablösung.
   [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 5 verlangt eine Formtabelle je Attribut und den
   Vergleich in Regeln über diese Formen; eine zweite Tabelle für Versionen schließt sie nicht aus.
   [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) behält Leseweg und
   Dekorator.
   [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
   [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) sind nur mit einer Suche nach
   „Version“ und „Historie“ geprüft; kein Treffer widerspricht.

### Neues Finding

**F-7 — MEDIUM, nicht blockierend: Alternative H ist mit einer unzutreffenden Begründung verworfen.**

- **Stelle:** [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Tabelle „Vergleich früherer
  Werte“, Zeile H: „dagegen hilft nur ein weiterer Vermerk je Version“.
- **Befund:** Den Vermerk gibt es schon. Jede Version führt in ihrem Zustand die eigene Form des Werts, und diese ist
  stets eine seiner Gleichheitsformen (SPEC-235 Nr. 7). Der Lauf nach einer Vernichtung ändert den Zustand nicht
  (SPEC-241 Nr. 2 b)). Formen, die je Objekt unter dieser eigenen Form abgelegt sind, findet jede Version ohne Suche
  nach der setzenden Version; ein fremder älterer Wert hat eine andere eigene Form.
- **Failure-Szenario:** Der Operator wählt F, weil H als nicht tragfähig dargestellt ist. Danach schreibt jede Änderung
  irgendeines Attributs je stabilem Attribut und lesbarem Schlüssel eine Zeile, und das Entfernen der Formen muss gegen
  das gleichzeitige Übernehmen gesichert werden (SPEC-441 Nr. 4 d)). Beides entfällt bei einer Ablage je Wert. Nach der
  Annahme lässt sich die Begründung nicht mehr ändern.
- **Einordnung:** F ist richtig, sicher und baubar. Der Fehler betrifft den Vergleich, nicht die Festlegung. Die
  Ablage je Wert ist hier am Text durchdacht, nicht entworfen oder erprobt.

### Hinweise für die Bau-Slices

1. `PSEUDONYMIZATION_UNAVAILABLE` meldet auch eine ungültige gespeicherte Form (SPEC-235 Nr. 3). Ein solcher Schritt
   wiederholt sich, bis jemand die Daten berichtigt oder die Instanz abbricht. Der Satz „sobald die Schlüsselverwaltung
   wieder antwortet“ in SPEC-124 trifft dafür nicht zu; ein Testfall fehlt.
2. Der Backoff wächst mit der Zahl der Versuche, hier wird keiner gezählt. Woraus die Wartezeit wächst, fand ich für den
   Prozessschritt nicht festgelegt. Bleibt sie bei 2 s, entsteht je Durchlauf eines abgewiesenen Befehls ein
   Audit-Ereignis.
   Das gilt schon heute bei nicht erreichbarer Policy.
3. „Zwei Werte haben deshalb einen gemeinsamen lesbaren Schlüssel“ (SPEC-238 Nr. 1 d)) gilt nicht, wenn eine Instanz den
   neuen, noch nicht aktiven Schlüssel nicht sah und der frühere danach vernichtet ist. Das Ergebnis ist dann
   `EVALUATION_ERROR`, nie „ungleich“; die Zusage des Lastenhefts ist nicht verletzt.
4. Die Abdeckungszeile zu
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nennt `PDS-CT-06`, nicht
   `PDS-CT-07`.

### Verdikt der Nachschau

**Merge-blockierend:** nein. F-1 bis F-3, F-5 und F-6 sind behoben, F-4 ist als Folgepflicht übergeben. **Vorlagereif:**
ja, sobald Zeile H berichtigt ist (F-7), weil der Operator nach dieser Tabelle entscheidet.

**Entscheidungen des Operators:**

- **Technik:** Formen je Version speichern (F) oder je Wert (H in der Form von F-7)? Beide halten die Anforderung ein.
- **Technik:** Soll ein Prozessschritt bei Ausfall der Schlüsselverwaltung ohne Höchstzahl wiederholt werden? Dann geht
  kein Entzug verloren, aber eine Instanz kann lange stehen, und der Betrieb muss den Zähler überwachen.
- **Anforderung:** keine Änderung nötig.

## Zweiter Nachtrag: Nachschau an `e1fb8a6df`

**Gegenstand:** `7d4f7a022..e1fb8a6df` auf `spec-gleichheit` und die Stellen, die der Diff berührt: Formen je Wert
statt je Version (Alternative H) und die Wartezeit aus `stepDeferrals`. Reine Textprüfung, kein Test gefahren.

**Ausgang:** F-7 ist behoben. Die Tabelle nennt H zutreffend und führt F, H2 und K2 mit ihren Nachteilen. Die Hinweise 1
bis 4 des ersten Nachtrags sind eingearbeitet. Kein neues Finding.

### Antworten auf die fünf Fragen

1. **Ablauf aus F-1 und Zuordnung:** H trägt. Ein früherer Wert findet seine Formen über die Form in seinem eigenen
   Zustand; Zwischenänderungen nehmen ihm nichts. Kehrt ein Wert nach einem Schlüsselwechsel zurück, entsteht ein
   eigener Satz unter der neuen Form, der auch die Form unter dem früheren, noch lesbaren Schlüssel enthält. Liegt die
   eigene Form unter einem vernichteten Schlüssel, dient sie nur noch als Ablageort; Formen unter anderen Schlüsseln
   bleiben auffindbar. Zwei verschiedene Werte teilen sich keine eigene Form: Sie ist ein ungekürzter HMAC-SHA-256 mit
   der `keyId`, und die Ablage gilt je Mandant, Objekt und Attribut.
2. **Nebenläufigkeit:** Zwei Schreiber desselben Objekts trennt die erwartete Version; eine schon vorhandene Zeile trägt
   denselben Inhalt. Übernommen wird nichts mehr, dieser Wettlauf entfällt. Übersehen kann der Lauf eine Form, die eine
   Mutation mit älterem Schlüsselbestand erst nach seinem Ende festschreibt. Das galt schon für die Tabelle des
   geltenden Stands. Es blockiert nicht: Der Dekorator zählt die Form nicht, und mit dem Objekt entfällt sie
   (Hinweis 1).
3. **Löschen, Mandant, Restore, H2:** Kein Befund. Die Zeilen hängen am Objekt, fallen mit ihm und sind
   mandantengebunden; nach einem Restore entsteht der Lauf erneut. H2 ist stichhaltig verworfen: Der eindeutige Index
   darf frühere Werte nicht erfassen, und das drückt das Schemaformat nicht unabhängig von der Datenbank aus.
4. **`stepDeferrals`:** Das Feld beginnt bei einem neuen Schritt und nach einem gezählten Versuch bei 0, die Wartezeit
   endet bei 300 s, und die Regel gilt auch bei nicht erreichbarer Policy. Die Wiederholung bei beschädigter Form ist
   tragbar: Sie wirkt nie falsch, ist an Zähler und Log sichtbar, und die Instanz lässt sich abbrechen. Der Preis steht
   in der ADR.
5. **Reste von F:** Keine gefunden, die etwas anderes festlegen.

### Hinweise für die Bau-Slices

1. Zeilen unter einem vernichteten Schlüssel können bleiben: durch die späte Mutation aus Antwort 2 und durch die
   Bestandsübernahme, die jede frühere Form ablegt, auch unter einem schon vernichteten Schlüssel (SPEC-256 Nr. 9 f)).
   Anders als am geltenden Stand ersetzt sie keine spätere Mutation.
2. „Beschädigt“ erkennt die Engine nur an der Gestalt der Form. Ist sie wohlgeformt, aber verändert, liegt unter ihr
   nichts: Das ergibt `EVALUATION_ERROR`, also gezählte Versuche und danach `FAILED`. `PSEUDO-E2E-023` (f) braucht eine
   nicht wohlgeformte Form, und die Gestalt ist vor dem Abruf zu prüfen.
3. `PSEUDO-E2E-023` (c) verlangt, dass keine Form unter S1 bleibt. Die Spalte `value_form` und der Objektzustand
   behalten die eigene Form nach SPEC-235 Nr. 7 e); der Test prüft also `key_id` und `form`, nicht jeden Text der
   Tabelle.
4. Das Log nennt bei beschädigter Form Objekt und Attribut (SPEC-235 Nr. 3); SPEC-128 führt dafür keine Felder.

### Verdikt der zweiten Nachschau

**Merge-blockierend:** nein. **Vorlagereif:** ja. Offene Findings: keine; F-4 bleibt Folgepflicht nach der ADR.
