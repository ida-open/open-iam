# Review-Report: slice-696 — Verifikation — 2026-12-24

**Review-Art:** Verifikation (Modul 11) — gegen DoD und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-696` @ `7726bf7aa`, Basis `765f7c23a`. Während der Prüfung ging der Zweig auf `52840b279`
weiter; unter `blf-engine`, `blf-process` und `blf-testing` änderte sich dabei keine Kotlin-Datei.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-696 mit §3 (Zellen, Satztabelle, „Fall → Ziel“), Protokolle und Mutationsausgaben des Implementers,
  Review vom 2026-12-24 samt Nachschau
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h)
- SPEC-461 Nr. 3 und 6; SPEC-401 Nr. 2, 3 b), 3 e), 4 d); SPEC-402 Nr. 7 d) bis f) und Nr. 8; SPEC-123 „Ausgewertete
  Regeln“

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | SPEC-402 Nr. 7 f) verlangt die Urheber jeder Position eines `attr`-Knotens und jeder Kantenmenge seiner Pfade. Die Zellen D2a bis D2i belegen das nur für eine Regel, einen Pfadschritt und ein Ziel; der zweistufige Pfad in D2e prüft allein, wer nicht zählt. Fünf Mutationen lassen alle `*ProcessValidation*`-Fälle in `blf-engine` grün. Der Code ist an allen fünf Stellen richtig. | SPEC-402 Nr. 7 f); DoD „Jede Zelle … wird unter ihrer Mutation rot; die Satztabelle … stimmt“ | `ValidationReads.kt` · `addAll(path.edgeStands)`, `path.targets.mapTo`; `ObjectValidations.kt` · `read += reads.stands` | ja — sechs eigene Fälle, je Mutation genau der zugehörige rot | Tragende Stelle ohne Fall |
| V-2 | LOW | `RelationExpressionReads` behält neu die Kantenmengen eines gescheiterten Pfads. Nimmt man das zurück, bleiben dieselben Fälle grün. Der Befehl wirkt in beiden Lagen nicht; es ändern sich der Code und damit der Rückgriff auf O. | SPEC-402 Nr. 7 f), SPEC-401 Nr. 4 d) | `RelationExpressionReads.kt` · `failure, edgeStands = edgeStands` | ja — ein eigener Fall, unter der Mutation rot | Tragende Stelle ohne Fall |
| V-3 | INFO | Plan gegen Code: `Evaluator.kt` fehlt in der Dateitabelle; `harness/README.md` steht dort als geändert, ist es aber nicht; §3 nennt sieben Dateien im Hauptcode, es sind neun. D1 sagt „kein Attributwert in … Log“ zu, kein Fall liest das Log; der Diff fügt keine Logausgabe hinzu. | Plan §3 | `slice-696` · Dateitabelle, „Größe“, Zelle D1 | ja — `git diff --stat` | Plan nennt anderes als der Diff |

Zu V-1: Bräche eine dieser Stellen später, könnte eine Person über einen fremden Prozess ein Recht erhalten, dessen
Hindernis sie selbst beseitigt hat, ohne dass ein Fall rot wird.

| Mutation zu V-1 | Folge |
|---|---|
| nur die erste Kantenmenge eines Pfads zählt | der Urheber der Beziehung am zweiten Schritt fehlt |
| nur die letzte Kantenmenge zählt | der Urheber der Beziehung am ersten Schritt fehlt |
| nur die Stände der ersten Validierung zählen | der Urheber eines Werts der zweiten Regel fehlt |
| nur das erste Ziel zählt | bei mehreren Zielen fehlen Urheber |
| `$id` am Ziel zählt nicht | der Urheber der Anlage des Ziels fehlt |

Nicht gegen `blf-testing` und die Stufe E2E mutiert; die dort zu D2a gelesenen Validierungen nutzen eine Regel und
einen Pfadschritt.

## DoD-Punkte

| DoD-Punkt | Stand | Kritikalität | Beleg |
|---|---|---|---|
| Objektbefehle | erfüllt | korrektheitskritisch: ein verbotener Stand würde gespeichert | `ProcessValidationTest`, `ProcessValidationOrderTest`, `ProcessValidationStepTest`; Mutationen zu A1, A5, A6, B1 im Protokoll rot |
| Relationsbefehle | erfüllt | korrektheitskritisch, bei rechtegebenden Beziehungen sicherheitskritisch | dieselben Klassen und `ProcessValidationOrderRelationTest`; A2, A3, A6 rot |
| Eigener Vorteil | Code erfüllt, Fälle unvollständig (V-1) | sicherheitskritisch: unzulässiges Recht | W1 bis W5, D2a bis D2i; „Eigene Mutationen“ |
| Jede Zelle mit Fall und roter Mutation; Satztabelle | nicht bestätigt (V-1) | sicherheitskritisch | genannte Mutationen rot; die „jede“-Sätze ohne vollen Träger |
| Bestand PB-2 bis PB-5, S1 bis S6, „Fall → Ziel“ | erfüllt | korrektheitskritisch | `make umzugsbilanz`: 4144 zu 4179 Fälle, 12 bilanzpflichtig, 0 Befunde; reiner Move `67f3240af` |
| `docs/user/regelpakete.md` | erfüllt | unkritisch: beschreibt, entscheidet nicht | alle drei Folgen genannt, der Hinweis auf die Sperre ist entfallen |
| `@spec` und Matrix | erfüllt | unkritisch: Nachweis, keine Wirkung | `make spec-abdeckung` Exit 0 |
| Integrationsstempel | erfüllt | unkritisch: Nachweis, keine Wirkung | `make integration-test` Exit 0, fünf Einheiten; `make stempel-check` in `make gates` ohne Befund |
| E2E auf dem Stand für `main` | offen | korrektheitskritisch: Nachweis am produktiven Weg | „E2E“ |
| E2E zusätzlich vor dem Review | nicht fällig | – | kein Diff unter `referenzanwendung/src/main` |
| `make gates` | erfüllt | – | Exit 0 auf `7726bf7aa` |
| Review | erfüllt | – | Bericht liegt bei; F-1 und F-2 behoben, Mutationen dazu rot |
| Closure-Notiz, Register, Risiken aus §6 | ausstehend | – | Sache der Closure |
| Drei Paarungen | ausstehend | – | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Eigene Mutationen

Gefahren in einer Wegwerfkopie von `7726bf7aa`, danach gelöscht; der Grundlauf war in beiden Modulen grün. Keine steht
im Review. Die Mutationen des Implementers sind in seinen Protokollen gelesen, nicht wiederholt.

| Zelle | Mutation | Ergebnis |
|---|---|---|
| W3 | der Validierungsfehler verdrängt allein den Ausfall der Vorteilsprüfung, je Handler | rot, beide |
| D2a | die Handelnden der gelesenen Stände fehlen im Rechtevergleich | rot, fünf Fälle |
| D2 | fünf Mutationen aus V-1, eine aus V-2 | grün; erst mit den eigenen Fällen rot |
| A7 | der Ladefehler zählt nicht als Versuch | rot |
| A7 | der Ladefehler ist endgültig | rot |
| B3 | ein Versuch zu viel | rot |
| B3 | der letzte Versuch ohne Auditereignis | rot |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Übrige Sätze der Spezifikation im Umfang (SPEC-461, SPEC-401, SPEC-402 Nr. 7 d), SPEC-123) | Träger oder benannte Ausnahme mit Slice, ohne Befund |
| Vorteil vor Eindeutigkeit vor Validierung in beiden Handlern | geprüft, ohne Befund |
| Lesen, Rechnen und Melden ohne zweite Lesung | geprüft, ohne Befund |
| Ladefehler, Wiederholung und `FAILED` | geprüft, ohne Befund |
| Sensor-Beschreibungen `test.md` und `durchstich.md` | geprüft, ohne Befund |

## E2E

`make e2e-embedded` auf `7726bf7aa` endete rot, 271 von 272 Fällen waren grün; `make keycloak-e2e-embedded` lief danach
nicht. Rot war `ProzessKorrelationDurchstichTest` (16 Leihen erwartet, 17 gezählt). Der Fall weist die Kennung vor jeder
Leihe ab und berührt keine Validierung; das passt zur Ursache in §7, dem Archivtransport im Hintergrund. Die Korrektur
`ea19c79c6` ist hier nur gelesen. `ProzessValidierungPostgresTest`, `ValidierungDurchstichTest`,
`ProzessStandwahlPostgresTest` und `MutationRightsBackgroundPostgresTest` waren in diesem Lauf grün.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Plan nennt anderes als der Diff

## Verdikt

**Merge-blockierend:** ja — allein V-1. Der Produktcode erfüllt die drei Liefer-Punkte; es fehlen Fälle.

**Übergabe:** V-1 bis V-3 an den Implementer, die Finding-Klassen in die Closure. Offen bis zur Closure sind außerdem
`make gates` auf dem Endstand und beide E2E-Läufe auf dem Stand für `main`.

## Nachtrag: Nachverifikation

**Gegenstand:** `slice-696` @ `db82d1e7d` · **Datum:** 2026-12-24

Der Hauptcode von `blf-engine` ist seit `7726bf7aa` unverändert.

V-1, V-2 und V-3 sind behoben. Der DoD-Punkt „jede Zelle wird unter ihrer Mutation rot; die Satztabelle stimmt“ ist
bestätigt.

- **V-1:** `ProcessValidationPathCausesTest` belegt an sechs Fällen die erste und die zweite Kantenmenge und den Endwert
  eines zweistufigen Pfads (D2j), den allein von der zweiten Validierung gelesenen Wert (D2k), das zweite Ziel (D2l) und
  die Anlage eines gelesenen Ziels (D2m).
- **V-2:** Der siebte Fall belegt die Kantenmenge vor einem gescheiterten Schritt (D2n).
- **V-3:** Die Dateitabelle nennt `Evaluator.kt` und nicht mehr `harness/README.md`; die Zählung „27 Kotlin-Dateien,
  davon neun im Hauptcode“ stimmt mit dem Diff überein. D1 sagt zum Log nur noch, dass der Slice keine Ausgabe
  hinzufügt; das trifft zu.
- **Satztabelle:** Der Satz zu gelesenen Positionen und Kantenmengen nennt D2a bis D2c und D2i bis D2n als Träger; die
  Fälle dazu gibt es.

| Mutation nach §7 | Eigener Beleg | Ergebnis |
|---|---|---|
| nur Ziele einstufiger Pfade zählen (D2j) | auf `db82d1e7d` | rot, allein der Fall zum Endwert |
| nur die letzte Kantenmenge zählt (D2j) | auf `db82d1e7d` | rot, allein der Fall zur ersten Kantenmenge |
| Kantenmengen eines gescheiterten Pfads entfallen (D2n) | auf `db82d1e7d` | rot, allein der zugehörige Fall |
| nur die erste Kantenmenge zählt (D2j) | auf `7726bf7aa` mit inhaltsgleichem eigenem Fall | rot, allein dieser Fall |
| nur die erste Validierung zählt (D2k) | wie davor | rot, allein dieser Fall |
| nur das erste Ziel zählt (D2l) | wie davor | rot, allein dieser Fall |
| `$id` am Ziel zählt nicht (D2m) | wie davor | rot, allein dieser Fall |

Gefahren sind die `*ProcessValidation*`-Fälle in `blf-engine` in einer Wegwerfkopie; der Grundlauf ohne Mutation war
grün. Die letzten vier Mutationen habe ich nicht erneut gefahren, weil Hauptcode und Fallinhalt gleich geblieben sind.
Die Protokolle des Implementers zeigen am neuen Fallbestand alle sieben rot, je allein am eigenen Fall (37 Tests, einer
rot), und den Grundlauf grün. `make gates` ist auf `db82d1e7d` als bestanden vermerkt.

**Merge-blockierend:** nein, aus Sicht von V-1 bis V-3. Offen bis zur Closure bleiben `make e2e-embedded` und
`make keycloak-e2e-embedded` grün auf dem Stand für `main`, die Closure-Notiz mit Lerneintrag, der Registereintrag zur
Klasse „Tragende Stelle ohne Fall“ und die Ausgänge der Risiken aus §6.
