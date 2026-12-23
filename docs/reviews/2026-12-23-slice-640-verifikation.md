# Review-Report: slice-640 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-640` @ `9ba816d61`, Basis `93803ef58`, Diff gegen den eingearbeiteten Stand `7c2a395af`
von `main`. Die Spezifikation ist zusätzlich auf `main` @ `b5a89d298` gelesen, weil der Slice dorthin geht.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-640, Code-Review vom selben Tag samt Nachschau zu F-1 und F-2
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-124, SPEC-386 Nr. 9 a), SPEC-401 Nr. 4 a) (6), SPEC-441 Nr. 9 (`PERS-CT-09`), SPEC-454 Nr. 11, SPEC-542 Anm. 10
- Lauf- und Mutationsprotokolle des Implementers; Pläne von slice-617, slice-625, slice-648, slice-652, slice-653

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `PERS-CT-09` hält weniger, als `main` seit `e52435d80` verlangt und als KDoc und Sensor-Beschreibung sagen. Es fehlen: `expected` ohne Wert trifft eine leere Liste oder 0 nicht; `update` auf eine Liste mit Eintrag, auf 0 und auf eine andere Zahl. Fünf eigene Mutationen lassen den Vertrag grün. Double und PostgreSQL verhalten sich richtig; ein anderer Adapter bestünde den Vertrag mit dem Fehler. | SPEC-441 Nr. 9 auf `main`; Zellen S2 und S7, Stufe Vertrag | `RecordStoreProbes.kt` · „`insert` und `update` halten jeden“; `harness/sensors/contract-test.md` · „über `insert` und `update`“ | ja — Mutationen V13 bis V16, P4 | Beleg schmaler als die Zusage |
| V-2 | LOW | Kein Fall hält, dass ein beschädigtes `adoptedCauses` ein Lesefehler ist. Der Fall zu S6 beschädigt allein einen Eintrag ohne dieses Feld. Liest der Code den Fehler als fehlendes Feld, bleibt alles grün. Der Code ist richtig. | SPEC-124 auf `main`: „auch seiner `causes` oder `adoptedCauses`“; Zelle S6 | `ProcessOriginalStateTest.kt` · `encodeOriginalState(entries.take(1))` | ja — Mutation V17 | Beleg schmaler als die Zusage |
| V-3 | LOW | Der Plan folgt dem Stand von `main` nicht mehr. Er sagt, SPEC-124 nenne keine Form von `expressionPath`; dort steht sie jetzt, Bildung und Prüfung trägt slice-617. In der Satztabelle fehlen Zeilen für `PERS-CT-09`, für den Lesefehler eines Eintrags und für den Zwischenstand von `startRevision` und `ownWrites`: Nach SPEC-454 Nr. 11 fehlen sie allein an Instanzen aus der Zeit vor der Spalte, bis slice-653 fehlen sie an jeder neuen. | DoD, Zeile „Jede Zelle“; SPEC-124 und SPEC-454 Nr. 11 | Plan slice-640 §3 · „`SPEC-124` nennt keine“ | nein — Lesen | Satztabelle weicht vom Wortlaut der Spezifikation ab |

**Vorschlag zu V-1:** Im Vertragsfall jeden der drei Stände je Spalte auch mit `update` schreiben und lesen und
`expected` ohne Wert gegen leere Liste, Eintrag, 0 und andere Zahl abweisen lassen; dazu je eine gezielte Verletzung am
Double. Danach laufen `make test`, `make contract-test`, `make integration-test` und `make spec-abdeckung` neu.
**Zu V-2:** ein Eintrag mit `"adoptedCauses":{}` in der Liste der beschädigten Texte.
**Zu V-3:** drei Zeilen und ein Satz im Plan.

## DoD-Punkte

„Speichern“ ist korrektheitskritisch: Fällt Fehlen mit Leere oder 0 zusammen, gilt eine Instanz als vollständig belegt,
an der frühere Schreibungen fehlen, und ein Entzug bleibt aus. „Nicht nach außen“ ist sicherheitskritisch: Die Felder
nennen handelnde Personen und Objekte. Das Fehlen an neuen Instanzen ist aus demselben Grund wie „Speichern“ kritisch.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Speichern | am Produktcode bestätigt; Vertragsbeleg unvollständig (V-1, V-2) | S1 bis S3, S6 bis S9 |
| Nicht nach außen | bestätigt | S4, S5 |
| Zellen, Mutationen, Satztabelle | offen: V-1 bis V-3 | siehe „Zellen“ |
| `@spec` und Matrix | bestätigt | jeder neue Fall trägt Tags, ausgenommen der zur JVM-Form, der keinen Satz der Spezifikation prüft; `make spec-abdeckung` Exit 0, 0 Befunde |
| `make stempel-check` | bestätigt, selbst gefahren | auf `1fdd11049` „Selbstprobe und Stempel gueltig“, keine Einheit ohne gültigen Stempel |
| E2E bei Auslöser | bestätigt: kein Auslöser | keine Datei des Diffs steht in SPEC-542 Anm. 10 Nr. 7; beide Targets liefen dennoch |
| `make gates` | bestätigt | Exit 0 auf `9ba816d61`; nach V-1 und dem Merge erneut |
| Review | bestätigt | Bericht liegt vor; F-1 behoben, der Vermerk zu F-2 steht auf `main` im Plan von slice-625 |
| Closure-Notiz, Register, Risiko | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

Gelesen sind Skripte und Protokolle: 79 Mutationen in Unit und Szenario, 13 in der Integration, alle rot. Zwei
übersetzten zunächst nicht; der zweite Lauf ersetzt sie. Seit dem mutierten Stand `9b332f7ad` änderte sich keine Datei
unter `blf/`.

| Zelle | Beleg im Code | Tragender Fall | Rot durch | Urteil |
|---|---|---|---|---|
| S1 | `ProcessEvidenceJson` | jeder Eintrag liest sich wie geschrieben; Feldnamen der Textform | je Feld, Reihenfolge | trägt |
| S2 | Cast auf den nullbaren Typ, kein Ersatzwert | Belegfelder mit Wert, leer, fehlend; `PERS-CT-09`; Upgrade der Belegfelder | beide Richtungen am Kern, am Double und an PostgreSQL | trägt beim Lesen; `expected` und `update` im Vertrag: V-1 |
| S3 | `up.sql` | Upgrade der Belegfelder; Startschlüssel über drei Paare | Vorgabewert, geänderte Zeilen | trägt |
| S4 | Anlage und Schritt nennen keine Spalte | neue Instanz nach `UPDATE_OBJECT`; Folgeinstanz | je Feld an der Anlage, Folgeanlage, Schritt | trägt |
| S5 | Sicht und Audit aus einzelnen Spalten | Abfragen und Audit; Befehlskontext, Audit und Log; Abbruch | je Ausgabe die ganze Instanz | trägt |
| S6 | jede fremde Form ist eine Ausnahme | beschädigte Listen, beschädigtes Belegfeld | Fehler als fehlend, als leer, fremdes Feld | trägt bis auf V-2 |
| S7 | wie S2; `ContributionSite` | jede Stelle mit ihrem Stand; sonst wie S2 | je Feld und Stelle, fehlend wird 0 oder leer | wie S2 |
| S8 | `decisionId` nullbar, fehlt in der Textform | Ergebnis ohne `decisionId` | Lesen scheitert, Kennung erzeugt | trägt |
| S9 | Übergänge nennen ihre Spalten einzeln | Übernahme und Schritte, Fehlversuch, Warten, Adapteraufruf, Abbruch | jede Art von Übergang, am Schritt alle vier Felder | trägt |

**S4, S5 und S9** waren vor dem Bau nie rot. Die Mutationen genügen als Beleg: Jeder Fall vergleicht alle vier Felder,
und die eigenen Mutationen brechen dieselben Fälle auf anderem Weg.

### Eigene Mutationen

Wegwerfkopie von `9ba816d61`, danach gelöscht. Ohne Mutation sind beide engen Läufe grün.

| Kennung | Mutation | Ergebnis |
|---|---|---|
| V1 | frühere JVM-Form von `copy` verliert zwei Felder | rot, Fall zur JVM-Form |
| V2 | übernommene Instanz verliert `ownWrites` | rot, S9 |
| V3, V4, V5 | Stelle ungeprüft; Reihenfolge von `ownWrites`; Feld mit `null` geduldet | rot, S6 bzw. S7 |
| V6 | Schritt ergänzt fehlendes `own_writes` als leere Liste | rot, S4 |
| V7 | `blockWaits` liest `start_revision` | rot, S7 und S9 |
| V8, V9 | Abfrage nennt allein `start_revision`; Log nennt allein `blockWaits` | rot, S5 |
| V10 | Fehlversuch setzt `block_waits` auf 0 | rot, S9 |
| V11, V12 | Double: `expected` mit leerer Liste bzw. 0 trifft das Fehlen | rot, Vertragsfälle des Satzspeichers |
| V13, V14 | Double: `expected` ohne Wert trifft leere Liste bzw. 0 | **grün** (V-1) |
| V15, V16 | Double: `update` verliert 0 bzw. leert eine Liste mit Eintrag | Vertrag **grün** (V-1); rot allein in Szenarien |
| V17 | beschädigtes `adoptedCauses` liest sich als fehlend | **grün** (V-2) |
| P1 | PostgreSQL: `expected` mit Wert trifft das Fehlen | rot, Vertrag des Satzspeichers |
| P2 | PostgreSQL: `json` ohne Wert liest sich leer | rot, Vertrag und Upgrade |
| P3 | Hinweg mit `NOT NULL DEFAULT 0` an `start_revision` | rot, Upgrade |
| P4 | PostgreSQL: `expected` ohne Wert trifft leere Liste und 0 | **grün** (V-1) |

An PostgreSQL schreibt der Upgrade-Fall alle Stände mit `update`; V15 und V16 haben dort also einen Beleg.

## Kritische Punkte

- **Schreibwege:** Alle Übergänge in `ProcessTransitions.kt` und die Anlage im Kern sind gelesen; keiner nennt eine der
  vier Spalten. `update` ändert allein genannte Spalten, belegt am Double und an PostgreSQL.
- **Ausgaben:** Der einzige Logeintrag nennt Schritt und Grund. Die Textform trägt keinen Attributwert.
- **Migration:** `up.sql` enthält genau vier `ALTER TABLE … ADD COLUMN`, ohne Vorgabe und ohne `NOT NULL`. Paar 2
  endet bytegleich im Ausgang von Paar 3, sein eigenes Skript ist unverändert.
- **`soll.tsv`:** Vier Prüfsummen ändern sich, keine Zeile kommt hinzu oder fällt weg. Es sind die Methoden, deren
  Quelltext oder Feldzahl der Diff ändert: `Claim.getTaken`, `encodeResults`, `decode`, `decodeResult`. Die Zeile
  `SOURCE-UNIT` im Delta gehört zur Sollliste je JDK. `make process-proof-check`: 3562 Formen, 0 Befunde.

## Läufe

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make process-proof-check` | `be90239d6` | 0 | je JDK 3562 Formen, 0 Befunde |
| `make test` | `be90239d6` | 0 | — |
| `make contract-test` | `be90239d6` | 0 | 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `be90239d6` | 0 | 203, keiner übersprungen; 5 Einheiten `PASS` |
| `make spec-abdeckung` | `be90239d6` | 0 | 0 Befunde |
| `make e2e-embedded` | `9ba816d61` | 0 | 237, keiner übersprungen |
| `make keycloak-e2e-embedded` | `9ba816d61` | 0 | 15 (14 und 1), keiner übersprungen |
| `make gates` | `9ba816d61` | 0 | — |

Exit steht in jedem Protokoll, der Commit in der Ausgabe des Laufskripts; für `make gates` nennt ihn auch der
Gate-Nachweis. Von `be90239d6` bis `9ba816d61` ändern sich allein `stempel/` und die Matrix. Danach kam die Nachschau
des Reviews hinzu, bis `b5a89d298` auf `main` allein Dokumente und Spezifikation; der Merge ist ohne Konflikt.

## Satztabelle

Die Zeilen zu [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
(„Speichervertrag und Upgrade“, „Instanzabfrage“, „Instanz ohne Liste“) und zu
[ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) („Speichervertrag und Upgrade“) haben ihren
Fall. Die verschobenen Gegenstände stehen in den Zielen: Liste und Einträge in slice-617, Anlage von `startRevision` und
leerem `ownWrites` in slice-653 (R1), `blockWaits` in slice-652, Ergebnis ohne Kennung in slice-648 (Z11). Es fehlen
die Zeilen aus V-3.

## Plan gegen Diff

Jede Datei des Diffs steht in §3 und umgekehrt; 16 Kotlin-Dateien, davon 11 Testdateien, wie angegeben. Der Diff bildet
keine Einträge und ändert weder `blf-api` noch die Referenzanwendung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kern: Typen, Textform, Lesen, Übergänge, Abfrage | geprüft, ohne Befund |
| Schema, Fixtures, Migrationspaar | geprüft, ohne Befund |
| Anleitung zum Upgrade | geprüft gegen SPEC-454 Nr. 11, ohne Befund |
| Stempel der Integrations- und Generator-Einheiten | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Beleg schmaler als die Zusage · Satztabelle weicht vom Wortlaut der Spezifikation ab

## Verdikt

**Merge-blockierend:** ja, allein wegen V-1. Der Produktcode erfüllt beide Liefer-Punkte; zu ergänzen ist der
Vertragsfall, nicht das Verhalten. V-2 passt in denselben Commit, V-3 in den Plan.

**Übergabe:** an den Implementer für V-1 und V-2, an den Planner für V-3; die Klassen gehen in §7. Eine Nachverifikation
beschränkt sich auf den Vertragsfall, seine Verletzungen und die neuen Läufe.

## Nachtrag — V-1 bis V-3 und Endstand — 2026-12-23

**Gegenstand:** `slice-640` @ `0079035bd`; `main` @ `f0aa70c70` mit slice-639 ist enthalten. Gelesen sind Diff und
Protokolle; eigene Läufe gab es außer `make docs-check-host` nicht.

| ID | Ausgang | Beleg |
|---|---|---|
| V-1 | behoben | `PERS-CT-09` schreibt jeden Stand mit `insert`, führt mit `update` von jedem in jeden anderen und hält jeden in `expected` von `update` und `delete` gegen die anderen, bei Abweisung ohne Wirkung. Das deckt den Wortlaut von SPEC-441 Nr. 9; KDoc und Sensor-Beschreibung sagen dasselbe |
| V-2 | behoben | vier beschädigte Formen von `adoptedCauses`, dazu die gültige als Gegenprobe; die Mutation V17 ist rot |
| V-3 | behoben | Der Plan nennt das Format aus SPEC-124 und slice-617 als Träger; die drei Zeilen der Satztabelle stehen |

**Rote Belege zu V-1:** Mit dem alten Vertragsfall blieben 11 der 16 neuen Verletzungen unbemerkt (`v1-rot.log`). Mit
dem neuen sind V13 bis V16 am Double und P4 an PostgreSQL rot, jeweils am Vertrag selbst, ebenso drei weitere Mutationen
an PostgreSQL. Die Mutation V17b am Feld `causes` übersetzte nicht und zählt nicht; `causes` war schon vorher als
beschädigt geprüft.

**Teilung nach den Mutationen (`6f53f3a38`):** Der erneute Lauf der 16 Verletzungen reicht. Geändert hat sich allein
`updated` in `RecordGaps.kt`, die Funktion, die Verletzungen einspielt. Ohne Verletzung gibt sie davor wie danach
den Wert unverändert zurück. Vertragsfall, Adapter und der Vergleich mit `expected` sind seit den Mutationen gleich
geblieben, V13 bis V17 und die an PostgreSQL gelten also weiter. Alle 16 Fälle liefen nach der Teilung: Bericht von
`ContractViolationTest` mit 771 Fällen, 0 Fehler, keiner übersprungen. Jeder verlangt, dass genau `PERS-CT-09` rot wird.

**slice-639:** Sein Diff ändert unter `blf-process` nur Tests und schreibt keines der vier Felder. In `soll.tsv` bleiben
gegenüber `main` dieselben vier Zeilen.

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make process-proof-check` | `6f53f3a38` | 0 | je JDK 3562 Formen, 0 Befunde |
| `make test` | `6f53f3a38` | 0 | `blf-process` und `blf-testing` gelaufen, nicht übernommen |
| `make contract-test` | `6f53f3a38` | 0 | 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `6f53f3a38` | 0 | 204, keiner übersprungen; 5 Einheiten `PASS` |
| `make spec-abdeckung` | `fae7e8287` | 0 | 0 Befunde |
| `make e2e-embedded` | `0079035bd` | 0 | 238, keiner übersprungen |
| `make keycloak-e2e-embedded` | `0079035bd` | 0 | 15 (14 und 1), keiner übersprungen |
| `make gates` | `0079035bd` | 0 | darin `make stempel-check`: Stempel gültig |

Von `6f53f3a38` bis `0079035bd` ändern sich allein `stempel/` und die Matrix.

**Endverdikt:** nicht mehr merge-blockierend. Beide Liefer-Punkte und die Zeilen zu Zellen, Matrix, Stempeln, E2E, Gates
und Review sind bestätigt, neue Befunde gibt es nicht. Ausstehend sind Closure-Notiz, Register und der Ausgang des
Risikos aus §6; die drei Paarungen prüft die Wellen-Closure.
