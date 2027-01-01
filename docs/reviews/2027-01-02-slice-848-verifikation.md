# Verifikation: slice-848 — 2027-01-02

**Review-Art:** Verifikation — Umsetzung gegen DoD, Plan und Spezifikation.

**Gegenstand:** slice-848, `38b9d8010..76b51e953`. Teil 1 am 2027-01-01 auf `d60825283` ohne Testumgebung, Teil 2 auf
`76b51e953` mit den Belegen der E2E-Läufe.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — die Slice-Kennung statt des
> Lifecycle-Pfads, der Name eines Targets statt eines Links auf die
> Sensor-Datei, eine Baseline-Stelle als Tag und Pfad in Inline-Code statt als
> Link.

**Eingangs-Kontext:** Plan und Code-Review zu slice-848,
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `SPEC-283` Nr. 2, `SPEC-336`, `SPEC-428`,
`SPEC-542` Anm. 10, Protokolle des Implementers.

**Selbst gefahren** in eigenen Klonen mit JDK 21: 89 Fälle der Kompositionsklassen ohne Änderung grün, danach die
Mutationen unten; der Prozessnachweis mit beiden JDKs; die Prüfung der Stempel. Auf `76b51e953` erneut
`KatalogAusschnittTest` und `BausteinUebergabenTest`. **Nicht gefahren:** E2E und `make gates`. Deren Ergebnisse sind
aus Protokollen und JUnit-Berichten gelesen.

## Verdikt

**Bestanden.** Alle drei Liefer-Punkte sind erfüllt, kein Befund betrifft den Code. Vor dem Übergang nach `done/`
sind die Auflagen V-1 bis V-3 zu erledigen. Sie brauchen keinen neuen E2E-Lauf.

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| A. Datenhaltung | bestätigt | Der Bau steht an der Stelle des bisherigen Vorrats, nach allen Prüfungen ohne Verbindung. S1 bis S5 rot |
| B. Regelkatalog | bestätigt | Klassendateien ohne fremden Teil; je Eingang ein roter Fall oder eine benannte Begründung; S6 rot |
| C. Schmaler Start | bestätigt | 7, 5 und 2 Fälle, Zahl der Prüfungen gleich; K1 bis K4, V2 rot; M1 nachgerechnet |
| `make gates`, Mutationen mit Meldung | teilweise | Exit 0 auf dem Inhalt von `c63e6aa88`; auf dem Endstand neu, siehe V-1. Mutationen vollständig |
| Zusatzläufe vor dem Review | abweichend | siehe V-2 |
| Kein Eingang der Freigabe für zwei Gruppen | bestätigt | keine Datei aus `BOUND` geändert, kein Merkmal aus `MARKS` in einer neuen Datei |
| `make stempel-check` | bestätigt | auf `76b51e953` grün; fünf Integrations- und Generator-Einheiten neu gerechnet, alle passen |
| E2E an der Closure | bestätigt | beide Targets Exit 0 auf `dd569e5d1`; danach allein Markdown |
| Matrix | bestätigt | Änderungen passen zu den neuen Tags; seither kam kein Tag hinzu. Nicht selbst neu erzeugt |
| Review und Verifikation | erfüllt, sobald dieser Bericht im Repo liegt | Code-Review ohne blockierenden Befund |
| §7, Register, Risiken | teilweise | Lerneintrag und Register vorhanden; drittes Risiko ohne Träger, siehe V-3 |

Keine DoD-Zeile sagt zu, was unter „Ausdrücklich NICHT“ steht, und der Diff baut nichts davon.

## Befunde

| ID | Schwere | Befund | Auflage |
|---|---|---|---|
| V-1 | vor dem Push | Der Gate-Nachweis passt nicht zum Endstand. Nach dem Lauf änderte sich die Sensor-Beschreibung `harness/sensors/test.md`; sie gehört nicht zur Menge des Doku-Wegs nach `SPEC-054`. | `make gates` auf dem Endstand |
| V-2 | vor `done/` | Die DoD verlangt je Target einen zusätzlichen Lauf vor dem Review. Es gab keinen; jedes Target lief einmal voll, an der Closure. §7 nennt die Reihenfolge, nicht den fehlenden Lauf. | ein Satz in §7 |
| V-3 | vor `done/` | Das dritte Risiko in §6 steht auf „weiter offen“ ohne Träger, und §7 nennt keinen Folge-Slice. | Träger in §6 und §7 nennen, dort eintragen |

Zu V-2: Der Zweck ist erreicht. Die Hauptquellen sind seit dem Stand des Code-Reviews unverändert, und beide Läufe
sind auf ihnen grün. Ein Nachholen brächte keinen weiteren Beleg.

Zu V-3: Träger sollte slice-850 sein. Er stellt als nächster Slice Klassen um und misst M1 nach demselben Verfahren.
Liegt die Aufzeichnung aus slice-845 bei seiner Closure noch nicht auf `main`, gibt er die Aufgabe an seinen Nachfolger
weiter. slice-849 baut Regel und Liste, keine Messung.

## E2E-Läufe

| Target | Exit | Fälle laut JUnit | Fehler, übersprungen | Betriebsart |
|---|---|---|---|---|
| `make e2e-embedded` | 0 | 518 | 0, 0 | Runner, `auto --closure`, eine Gruppe, 99 Klassen |
| `make keycloak-e2e-embedded` | 0 | 16 (14 und 2) | 0, 0 | — |

Der Runner nennt als Grund für die eine Gruppe „keine Freigabe: kein Freigabelauf“. §7 gibt ihn wörtlich wieder. Commit,
Limits, Rechnerprofil, Wartezeit und Laufzeit in §7 stimmen mit dem Protokoll überein. Zeitgleiche Targets anderer
Slices sind nicht erfasst; §7 sagt das offen. Der Fall zum Altschema in `GanzerWegTest` ist einer der 16.

## Änderungen nach dem Code-Review

- **`KatalogAusschnittTest`:** ausdrücklich gelesen, weil kein Reviewer sie sah. Die Schemaabfrage wird vor dem Start
  und nach dem Ende mit `NOT_INITIALIZED` abgewiesen und liefert dazwischen den Typ `identity`. Die Tabellenzuordnung
  für die Bereitstellung läuft im abweisenden Klassenlader. Keine frühere Prüfung fiel weg. Der Ausschnitt bekommt dafür
  das Recht `schema.read` statt der Paketrechte; die Übernahme der Liste braucht beide nicht. Die Beschreibung stimmt
  mit dem Code überein.
- **`BausteinUebergabenTest`:** allein die Beschreibung eines Falls, aus F-1 des Code-Reviews.

## Eigene Mutationen

| Zelle | Mutation | Ergebnis |
|---|---|---|
| S2 | Bindungsverlust nicht abgefragt | rot, keine Ausnahme statt `NOT_INITIALIZED` |
| S3 | Startfehler ohne Blick auf die Bindung | rot, `PERSISTENCE_UNAVAILABLE` statt `PORT_UNAVAILABLE` |
| S4 | Vorrat vor dem Modulverzeichnis | rot, `[1, 2]` statt `[2, 1]` |
| S5, S6 | zweite Transaktionsführung; kein Teilnehmer | je ein Befund im Prozessnachweis, am jeweiligen Konstruktor |
| S6 | kein Teilnehmer | rot, `Aktivierungsteilnehmer fehlt` |
| K1 | beide Klassenlader über `Basiskomposition`, je für sich; Feld `IdentityPort` | rot, der fremde Name steht in der Meldung |
| K2 | Bereitschaft fest wahr; Schemaabfrage ohne Bereitschaft | rot, `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED` |
| V1 | `PersistenceSettings`, Kennung, Uhr, Typstände, Altschlüssel, Tiefe, Korrelation, Modellübersetzer | je rot |
| eigene | Lesestand der Rechte aus der Arbeitstransaktion | ein Befund im Prozessnachweis |
| eigene | zweites Ende wirkt erneut | rot |

Zwei Lücken aus Teil 1 sind geschlossen: die Schemaabfrage ohne Bereitschaft und der Klassenlader der
Tabellenzuordnung. Beide waren auf `d60825283` grün und sind jetzt rot.

Aus den Protokollen und Berichten gelesen: S1, der Prozesskern mit festem `READY` (S2), `lease`, Speicher,
`AuthorizationStep`, `TypeRegistry` sowie die sechs E2E-Mutationen. Fälle und Meldungen stimmen mit §7 überein. §7 nennt
auch den ersten Lauf zu K3 und K4, der nicht zählt, weil schon der Aufbau scheiterte.

## Einstufung

| Punkt | Stufe | Geschützte Eigenschaft und Folge einer Verletzung |
|---|---|---|
| A | korrektheitskritisch | Arbeit ohne bestehende Modulbindung könnte Daten nach einem Modulwechsel verfälschen |
| B | sicherheitskritisch | Falsche Schlüsselliste, Berechtigung oder Typstände ließen ein unzulässiges Regelpaket zu |
| C, Matrix, Sensortexte | unkritisch | Umfang der Tests und Darstellung, ohne Wirkung auf eine Entscheidung |

## Messung M1

Aus den Klassenladeprotokollen nachgerechnet; alle Werte in §7 stimmen.

| Testklasse | gesamt vorher | nachher | fremde Teile beim Ausführen vorher | nachher |
|---|---|---|---|---|
| `TenantAllowlistPostgresTest` | 1171 | 721 | 209 | 0 |
| `TenantAllowlistInstallationPostgresTest` | 1049 | 609 | 198 | 0 |
| `SchemaRestartDurchstichTest` | 1029 | 571 | 199 | 0 |

Die 305 Klassen, die JUnit beim Erkennen lädt, sind auf beiden Ständen gleich, darunter 28 fremder Teile.

## Register und Lerneintrag

`evidence/slice-848.md` liegt in der passenden Beobachtung, dort stehen acht Belege, wie §7 sagt. Der Lerneintrag folgt
aus den Läufen. Die Ausgänge der ersten beiden Risiken sind begründet.
