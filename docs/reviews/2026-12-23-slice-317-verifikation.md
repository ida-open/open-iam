# Review-Report: slice-317 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-317` @ `50ffbdde3`, Diff gegen `main` @ `b5a89d298` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-317, Code-Review vom selben Tag samt Nachschau zu F-1 bis F-6
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-235, SPEC-236, SPEC-237, SPEC-241, SPEC-253 Nr. 6, SPEC-366 Nr. 1, SPEC-388 Nr. 1, SPEC-440, SPEC-441,
  SPEC-542 Anm. 10
- Pläne von slice-280, slice-625, slice-627, slice-628, slice-636, slice-641, slice-650 und slice-665
- Lauf- und Mutationsprotokolle des Implementers

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die DoD verlangt für [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative einen Fall, der den Wortlaut prüft. Der getaggte Fall prüft von „neuer Schlüssel fehlt einer Instanz“ allein die Anlage. Es fehlen der Migrationsauftrag auf der Instanz und die Gleichheitsabfrage auf den anderen Instanzen danach. Der Plan benennt „Teil Anlage“, die DoD-Zeile nicht. Der Rest hat keinen Träger: slice-280 baut den Auftrag, seine DoD nennt aber nur [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary. | DoD, Zeile „Positionen“; [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `ProtectedValuesDurchstichTest.kt` · `Negative „neuer Schlüssel fehlt einer Instanz“, Teil Anlage` | ja | DoD sagt mehr zu als der Fall prüft |
| V-2 | LOW | Zu L8 nennt der Plan vier Mutationen, der Implementer fuhr zwei. Es fehlten „`PUBLIC` behält das Ausführungsrecht“ und „der Nachtrag legt die Funktion mit den Rechten des Betreibers an“. Beide hat die Verifikation nachgetragen, beide sind rot. | DoD, Zeile „Zelle“ | Plan slice-317 §3 · L8 | ja | Mutation genannt, nicht gefahren |
| V-3 | LOW | O5 und O9 nennen U und E für die ganze Zelle. In E fehlen bei O5 „Suchbezug entfallen“, bei O9 der gewöhnliche Wert, der andere Mandant und der fehlende Wert; sie stehen allein in U. Die tragende Eigenschaft ist in beiden Stufen rot belegt. | DoD, Zeile „Zelle“ | Plan slice-317 §3 · O5, O9 | ja | Teststufe im Plan weiter als gebaut |
| V-4 | LOW | `abortEverywhere` wiederholt den Aufruf, bis er gelingt, und prüft nicht, ob der eingespielte Abbruch ihn scheitern ließ. Scheitert er aus eigenem Grund mit `PERSISTENCE_UNAVAILABLE`, endet der Fall nie. Eine eigene Mutation lief dort über zehn Minuten ohne Ergebnis. Ein falsches Grün entsteht nicht. | Zelle L3 | `ProtectedValuesDurchstichTest.kt` · `while (true)` | ja | Testschleife ohne Abbruchbedingung |

**Vorschläge.** V-1: Den Fall `ein Ausfall der Schlüsselverwaltung hinterlässt nichts und kein Klartext wird sichtbar`
zusätzlich mit [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
Negative „Zusatzwissen nicht verfügbar“ taggen. Er prüft dessen Wortlaut: Anlage und Änderung
scheitern mit Kennung, ohne Klartext, Teilzustand und Ereignis; die Ablage deckt der Fall zu den Datenbankfehlern.
Danach die Matrix neu erzeugen. Migrationsauftrag und Gleichheitsabfrage bekommen eine Zeile in der DoD von slice-280.
V-3: Die Zellen nennen je Klasse ihre Teststufe. V-4: Nach dem Aufruf `failed` behaupten, wenn er scheiterte.

## DoD-Punkte

Beide Liefer-Punkte sind kritisch. Der Objektport ist sicherheitskritisch: Ein Fehler speichert oder zeigt Klartext
eines geschützten Werts oder lässt einen eigenen Vorteil zu. Die Lebensdauer ist korrektheitskritisch: Eine falsche Zahl
der Verweise löscht einen noch gebrauchten Tresoreintrag oder lässt nach dem Löschen einen zurück.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Objektport (O1 bis O20) | bestätigt | Reihenfolge nach SPEC-440 Nr. 5 am Code gelesen; jede Zelle rot belegt |
| Lebensdauer und PostgreSQL (L1 bis L9) | bestätigt | jede Zelle rot belegt; `PSEUDO-E2E-011` ohne Relation läuft mit dem produktiven Writer |
| Zellen, Mutationen, Satztabelle | bestätigt mit V-2 und V-3 | siehe „Rote Belege“ |
| Tags und Matrix | bestätigt | `make spec-abdeckung`: 0 Befunde, 3455 Fälle; Matrix nach dem Merge erzeugt |
| Position [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy | bestätigt | L6; die Matrix führt sie nicht mehr unter „Ohne Nachweis“ |
| Position [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative | teilweise | V-1 |
| `make gates` | bestätigt | Exit 0 auf `50ffbdde3` |
| `make e2e-embedded` vor dem Review | bestätigt | Exit 0 auf `7c3b6ea68`, vor dem Review auf `967ea069d` |
| `make stempel-check` | bestätigt | im Gate-Lauf auf `50ffbdde3`: „Selbstprobe und Stempel gueltig“, keine Einheit genannt |
| Review | bestätigt | Bericht und Nachschau liegen vor, nicht blockierend |
| Verträge und Bedienung | bestätigt | `docs/user/pseudonymisierung.md`: Fehlercodes, Nachtrag am Tresor, Warnung zu `FINEST` |
| E2E an der Closure | ausstehend | siehe „Läufe“ |
| Closure-Notiz, Register, Risiken | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

### Kritische Eigenschaften

| Eigenschaft | Ergebnis |
|---|---|
| Kein Klartext in Datenbank, Log, Audit, Fehler, Ereignis | hält. Gespeichert wird die gebildete Version, der Tresor trägt Chiffrat, `requireUnique` nennt allein den Attributpfad. Der E2E-Fall liest Speicher, Log, Ausgabe und Meldungen |
| Zahl der Verweise | hält. Neuer Wert, Wiederverwendung und fortgeführtes Token zählen je Version einmal; das Löschen gibt alle Versionen frei |
| Einstufung von Datenbankfehlern | hält. `vaultQuery` ist der einzige SQL-Weg des Tresors und wirft `TransactionFailed` nach SQLSTATE mit fester Meldung. Am Objektport wird daraus `PERSISTENCE_UNAVAILABLE`, aus einem Ausfall der Schlüsselverwaltung `PSEUDONYMIZATION_UNAVAILABLE` |
| Abbruch ohne Teilzustand | hält. Der E2E-Fall bricht nach jedem Schreiben und beim Commit ab und vergleicht jede Zeile des Mandanten in beiden Schemas |

## Rote Belege

Gelesen sind alle 99 Mutationsbelege des Implementers mit Diff und Meldung. Vier Mutationen blieben grün, je mit rotem
Ersatz: `E-L1` (durch `R-E-L1`), `E-L6` (Schemafehler, durch `E-L6b`), `E-O4a` (in U und durch `E-O4c`), `E-O9` (der
Index fängt; in U und durch `E-O9b`). Alle Mutationen nach dem Review sind rot. Den Hauptcode ändern seither
allein die Korrekturen zu F-1 und F-6, dazu Umbrüche; die früheren Belege gelten weiter.

Selbst gefahren in einer Wegwerfkopie von `50ffbdde3`, allein die engsten Klassen. Die Läufe ohne Mutation sind in
allen drei Stufen grün.

| Mutation | Unit | Integration | E2E |
|---|---|---|---|
| Der Writer speichert den Klartext statt der Form | rot | — | rot |
| Der Tresor legt den Klartext statt des Chiffrats ab | rot | — | rot |
| Das Audit trägt die gespeicherte Form | rot | — | rot |
| `UNIQUENESS_VIOLATED` nennt den Wert | rot | — | — |
| Jede Version zählt ihre Token ein zweites Mal | rot | — | rot |
| Die Wiederverwendung zählt keinen Verweis | rot | — | — |
| Ein Datenbankfehler wird unabhängig von seiner Art wiederholt | — | — | rot |
| `PUBLIC` behält das Ausführungsrecht der gebundenen Lesung (L8) | — | rot | — |
| Der Nachtrag legt die Funktion mit den Rechten des Betreibers an (L8) | — | rot | — |

Die Mutation am Audit lief in E zuerst mit allen Formen und überschritt eine Spaltenlänge; der Lauf hing (V-4) und wurde
beendet. Rot ist der zweite Lauf mit einer Form, am Fall zum Ausfall der Schlüsselverwaltung.

## Nicht gebaute Teile

Die DoD ist ohne diese Teile erfüllbar; keine ihrer Zeilen sagt einen davon zu, mit Ausnahme von V-1.

| Teil | Träger | Ergebnis |
|---|---|---|
| Neue Werte im Prozessbefehl, `propose` und `record`, `PSEUDO-E2E-024` (a) bis (c), (g), (h) | slice-650 | trägt, mit Zellen und Satztabelle; bis dahin hält O19 den alten Ausgang |
| Relation in `PSEUDO-E2E-011`, `PSEUDO-E2E-024` (d) und (e) als Szenario | slice-636 | trägt |
| `PSEUDO-E2E-024` (f) | slice-641 | trägt |
| Entzüge bei Ausfall des Tresors | slice-665 | trägt, nennt `PERSISTENCE_UNAVAILABLE` und slice-317 als Herkunft |
| Beiträge und Ende von Vermerken | slice-625, slice-627, slice-628 | kein Teil von slice-317; keiner dieser Pläne nennt ihn, und keine DoD-Zeile hier hängt an ihnen |
| Migrationsauftrag im Negative von [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | slice-280 | nicht ausdrücklich getragen, V-1 |

## Befunde des Reviews

F-1 bis F-6 sind behoben; die Nachschau und die eigene Lesung stimmen überein. F-7 und F-8 betreffen den Wortlaut der
Spezifikation und halten die DoD nicht auf.

## Läufe

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make test`, `make contract-test` | `f9ada4b89` | 0 | Vertragsfälle: 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `f9ada4b89` | 0 | Persistenz: 188, keiner übersprungen |
| `make e2e-embedded` | `6b7bf9e64` | 2 | ein Löschfall erwartete den früheren Fehlercode |
| `make e2e-embedded` | `6aa9a1e0a` | 0 | 248, keiner übersprungen |
| `make keycloak-e2e-embedded` | `6b7bf9e64` | 0 | 15 (14 und 1), keiner übersprungen |
| `make gates` | `50ffbdde3` | 0 | — |

Seit `f9ada4b89` ändert sich kein Hauptcode: allein Stempel, Matrix, Plan und `ObjectDeletionCleanupDurchstichTest.kt`.
Dieser Fall läuft nicht im Keycloak-Lauf. Er liegt aber unter `referenzanwendung/` und ist nach SPEC-542 Anm. 10 Nr. 6
keine Ausnahme. Für die Closure zählt der Keycloak-Lauf deshalb nicht: Beide E2E-Targets laufen auf dem Stand, der
nach `main` geht, nach dem letzten Merge und nach der Korrektur zu V-1.

## Restrisiken

- **Bestehender Tresor ohne Nachtrag:** Jede Wiederverwendung eines Tokens endet mit `PERSISTENCE_UNAVAILABLE`, bis der
  Betreiber ihn ausführt; geschrieben wird nichts. Belegt durch L8, beschrieben in der Anleitung.
- **Echter Deadlock im Tresor:** nicht erzeugt. Die Fehler sind am JDBC-Weg oder in der Funktion eingespielt.
- **Form im Objektzustand unter den übergebenen Formen** (aus slice-630): für den Objektport durch O1 belegt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `EngineObjectWriter`, `PseudonymVersionForms`, `ObjectTransactions`, `ObjectDeletionCleanup` | geprüft, ohne Befund |
| `PseudonymWriteForms`, `PseudonymEqualityForms` | geprüft, ohne Befund |
| `PostgresPseudonymVault`, `PostgresVaultSetup`, SQL der gebundenen Lesung | geprüft, ohne Befund |
| `Basiskomposition`, Prozessbefehl (O19) | geprüft, ohne Befund |
| Umbenannte und umgezogene Fälle | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD sagt mehr zu als der Fall prüft · Mutation genannt, nicht gefahren · Teststufe im
Plan weiter als gebaut · Testschleife ohne Abbruchbedingung

## Verdikt

**Merge-blockierend:** nein für den Code. Beide Liefer-Punkte erfüllen DoD und Spezifikation. V-1 hält allein das
Häkchen an [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
Negative auf; Tag, Matrix und die Zeile in slice-280 genügen, vor den E2E-Läufen der Closure. V-3
und V-4 behebt die Closure mit, V-2 ist mit diesem Bericht erledigt. Eine Nachverifikation braucht es dafür nicht.

**Übergabe:** an den Planner für die Closure.

## Nachtrag 2026-12-23: Endstand

Geprüft ist `615d87166` bis `53a994149`: die Korrektur `0bd684b3b`, der Merge `bfeb15101` mit slice-639 und slice-640
sowie Stempel und Matrix danach. Eigene Tests liefen nicht; gelesen sind Diff, Protokolle, Testberichte und Stempel.

### Befunde

| Befund | Stand | Beleg |
|---|---|---|
| V-1 | in slice-317 behoben, Rest offen | Zwei Fälle tragen „Zusatzwissen nicht verfügbar“, Teil Schlüssel und Teil Ablage. Zusammen prüfen sie den Wortlaut. Die Matrix zählt drei E2E-Fälle. Die Zeile für den Rest fehlt in slice-280, auch auf `main` @ `4d1b2eee1` |
| V-2 | erledigt | im Bericht oben |
| V-3 | behoben | O5 und O9 nennen je Klasse ihre Stufe, wie gebaut |
| V-4 | behoben | `assertTrue(failed)` nach jedem Fehlschlag. Mit einer fehlenden Tresorfunktion endet der Fall rot statt nie: `R-E-abbruch-eigener-fehler`, Lauf 25 s |

### Merge mit slice-639 und slice-640

- **Code und Tests:** Jede Datei außerhalb von `docs/` und `stempel/`, die eine Seite ändert, steht im Merge
  unverändert. Ausgenommen sind `soll.tsv`, `harness/README.md` und vier Sensor-Beschreibungen, die beide ändern; dort
  fehlt keine Ergänzung einer Seite.
- **`soll.tsv`:** 3561 Zeilen auf beiden Seiten und im Merge, kein Schlüssel verloren. Wo die Prüfsummen abweichen, gilt
  die der Seite, die die Zeile geändert hat; keine Zeile änderten beide. `make process-proof-check` meldet 0 Befunde.
- **Testfälle:** 3837 und 3831 Testannotationen auf den Seiten, 3788 in der Basis, 3880 im Merge. Das ist die Summe
  beider Zuwächse.

### Läufe

| Lauf | Stand | Exit | Nachgesehen |
|---|---|---|---|
| `make process-proof-check` | `bfeb15101` | 0 | 3562 Formen, 0 Befunde |
| `make test`, `make contract-test` | `bfeb15101` | 0 | Vertragsfälle: 599 `PASS`, 0 `FAIL`; Klassen von slice-317 ohne Fehler |
| `make integration-test` | `bfeb15101` | 0 | Persistenz: 190, keiner übersprungen; Stempel aller Einheiten `PASS` |
| `make spec-abdeckung` | `23f86a7a6` | 0 | 3497 Fälle, 0 Befunde |
| `make e2e-embedded` | `53a994149` | 0 | 249, keiner übersprungen; Laufnachweis nennt Commit und sauberen Baum |
| `make keycloak-e2e-embedded` | `53a994149` | 0 | 15 (14 und 1), keiner übersprungen; Laufnachweis ebenso |
| `make gates` | `53a994149` | 0 | „Selbstprobe und Stempel gueltig“ |

Zwischen `bfeb15101` und `53a994149` ändern sich allein Stempel und Matrix.

### DoD am Endstand

Die Liefer-Punkte, Zellen mit Mutationen und Satztabelle, Tags und Matrix, beide Positionen, `make gates`,
`make e2e-embedded` vor dem Review, `make stempel-check`, Review und Dokumentation sind belegt.

Die E2E-Läufe der Closure sind auf `53a994149` belegt. `main` @ `4d1b2eee1` ist seit dem Merge weiter, ändert aber
allein `docs/` und `spec/`. Nach SPEC-542 Anm. 10 Nr. 6 gelten die Läufe nach dem Einarbeiten weiter, solange keine
andere Datei dazukommt. `make gates` läuft danach neu. `spec/specification.md` hat dabei einen Konflikt.

Offen bleiben für die Closure: Closure-Notiz mit Exit und Commit je E2E-Target, Register, Ausgänge der drei Risiken und
die Häkchen. Die drei Paarungen prüft die Wellen-Closure.

| Weitergegebener Teil | Träger | Stand im Plan des Trägers |
|---|---|---|
| Migrationsauftrag und Gleichheitsabfrage aus „neuer Schlüssel fehlt einer Instanz“ | slice-280 | fehlt; die Closure trägt ihn dort ein |
| SPEC-239 Nr. 2, Entzüge bei Ausfall des Tresors | slice-665 | eingetragen, T2 und T3 |
| Relation unter einer Validierung | slice-636 | eingetragen, E3 |
| Prozessbefehl mit neuem Wert | slice-650 | eingetragen, P1 bis P17 |

**Verdikt am Endstand:** nicht merge-blockierend, die Closure kann beginnen. Bedingung vor `done/` ist die Zeile in
slice-280. Eine weitere Nachverifikation braucht es nicht.
