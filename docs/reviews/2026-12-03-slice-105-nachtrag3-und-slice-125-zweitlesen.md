# Zweitlesen: Nachtrag 3 zu Drift (slice-105) und Korrekturen zu slice-125 — 2026-12-03

**Rolle:** Leser in frischem Kontext (gleiche Maschine, anderer Kontext). Nur lesen, nur Befunde, kein Umbau.

**Vorbehalt:** Gleiche Maschine, anderer Kontext: kein Beleg und kein Urteil der Bauer ist übernommen; jede
Stelle ist in einer Wegwerfkopie von `origin/main` (Stand `e1ed8548`, detached) geöffnet. Die Lastenheft-Stellen
([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit))
sind im Wortlaut gelesen, bevor die Spezifikation gelesen wurde.

**Gegenstand:**

- Aufgabe A: `e1ed8548` (Tabelle in `SPEC-450` Nr. 8, Verweis in `SPEC-123` g), `PROV-E2E-007`, `PROV-E2E-016`, Sicht,
  Roadmap).
- Aufgabe B: `f3b27e17` (Spezifikation) und `df0a1f19` (Plan, Roadmap) gegen V-1 bis V-8 von
  [`2026-12-03-slice-125-verifikation.md`](2026-12-03-slice-125-verifikation.md).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 8 | 10 | 3 |

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `grep -oE "^\| (THR\|SEC\|…-E2E\|…-CT)-[0-9]+ " spec/specification.md \| sort \| uniq -d` | leer |
| `grep -oE '^### (SPEC\|ARC)-[0-9]+' spec/specification.md spec/architecture.md \| sort \| uniq -d` | leer |
| Suche ADR, Slice, Welle, Hash in den hinzugefügten Zeilen von `e1ed8548` und `f3b27e17` unter `spec/` | kein Treffer |
| Zeilen über 120 Zeichen in den hinzugefügten Zeilen unter `spec/` | allein Tabellenzeilen (wie der Bestand) |
| Historie-Zeile `Nachtrag 3` (Zellenzahl) | zwei Zellen, mit Datum |
| Zellenzahl `SEC-103` 5, `PROV-E2E-007` und `-016` je 3 | Form der Nachbarn |
| `make docs-check-host` mit dieser Datei | siehe Commit (Exit 0 vor dem Commit) |

## Aufgabe A — `e1ed8548`

Maßstab: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Kriterium „Boundary (Drift)“ sagt allein, die
Abweichung werde erkannt und auditiert, die
Drift-Policy entscheide über Rückführung oder Meldung; „Boundary (Fremdbestand)“: gemeldet, nie geändert; „Boundary
(Meldung nennt den Gegenstand)“ und o): das verschwundene Konto und der Service-Account mit Verwaltungsrechten werden
gemeldet. Die Tabelle widerspricht dem Lastenheft nirgends; sie liegt zwischen `SPEC-450` Nr. 2 f) und g) (3) und
`SPEC-123` g).

### A-1. MEDIUM — Zeile 1 sagt „Konto mit `administrativeRights`“, nicht „verwaltetes“, und überschneidet Zeile 5

- `pfad`: `spec/specification.md` · `SPEC-450` Nr. 8, Tabelle, Zeile „Konto mit `administrativeRights`“
- `befund`: `SPEC-450` Nr. 2 f) und `SPEC-123` g) (`ADMINISTRATIVE_RIGHTS`) führen allein das **verwaltete** Konto;
  ein nicht verwaltetes Konto mit Verwaltungsrechten gehört nach Nr. 2 f) („wird nicht zugeordnet“) und
  `SPEC-138` Nr. 6 zu „außerhalb der Abbildung“ (die Bestandsaufnahme führt es als `NOT_ASSIGNABLE`, `KC-E2E-015`
  Anm. 5). Zeile 1 verspricht „bei Abweichung `DRIFT_DETECTED` und ein
  Auftrag“, Zeile 5 „nie ein Auftrag“: Für ein nicht verwaltetes Konto mit Verwaltungsrechten gelten dem Wortlaut nach
  beide. Ein nicht verwaltetes Konto hat keinen Sollzustand, die Spalte „jeder“ ist für es sinnlos.
- `verifizierbar`: ja (Lesen).
- `klasse`: Zeile ohne trennenden Bezug; Widerspruch zweier Zeilen

### A-2. MEDIUM — Zahl und Gegenstand des `DRIFT_DETECTED` beim verschwundenen Konto mit Sollzustand `ACTIVE` offen

- `pfad`: Tabelle, Zeile „verschwundenes verwaltetes Konto · `ACTIVE`“, beide Spalten
- `befund`: `SPEC-123` g) legt `DRIFT_DETECTED` „je Abweichung“ fest: ein Befund je Objekt und Attribut bzw. je
  Zuordnung, bei einem Konto auch der Zustand. Ein im Ziel fehlendes Konto weicht in Zustand, Attributen und
  Zuordnungen zugleich ab. Die Zelle sagt „`DRIFT_DETECTED`“ im Singular; ob ein Ereignis (der Zustand) oder eines je
  Attribut und Zuordnung entsteht, steht weder dort noch in `SPEC-450` Nr. 2 g) (3). Die Lesart-Frage der Roadmap
  fragt nur, **ob** eines entsteht. Gegenprobe der Gegenseite: Bei `DISABLED` und `DELETED` kein Ereignis, weil
  `SPEC-450` Nr. 2 g) (1) den `state` auf `DISABLED` setzt bzw. das Konto entfernt; die Begründung steht nicht in der
  Tabelle.
- `verifizierbar`: nein (Zählung der Ereignisse offen).
- `klasse`: Menge der Ereignisse nicht bestimmt

### A-3. MEDIUM — `PROV-E2E-016`: Zusatz ohne Auftrag zur Identität des Principals und ohne Fehlercode

- `pfad`: `spec/specification.md` · `PROV-E2E-016`, neuer Teil
- `befund`: Der Aufbau nennt „ein Principal mit allen Berechtigungen, dessen zugeordnete Identität `DISABLED` ist, gegen
  Aufträge zu dieser Identität“; die Aufträge des Aufbaus gelten aber P, ihrer Dienstidentität und einer anderen Person.
  Dass zur `DISABLED` Identität Aufträge in `QUARANTINED` entstehen, steht nicht da; ohne sie unterscheidet das Orakel
  nicht, ob die Bedingung vor dem Ausschluss der eigenen Person geprüft wird. Das Orakel sagt „die Abweisung der
  Bedingung (`SPEC-348` Nr. 2)“ und nennt weder den Code (`SPEC-348` Nr. 2: `ACCESS_DENIED`) noch das Audit
  (`PROVISIONING_DECISION` mit `REJECTED`), noch den Weg (einzeln oder gesammelt); die Nachbarsätze nennen jeweils
  Code und Audit.
- `verifizierbar`: nein (Aufbau ohne die Aufträge nicht herstellbar).
- `klasse`: Aufbau nicht herstellbar; Orakel ohne benannte Folge

### A-4. MEDIUM — Keine Pflichtfälle zu den Zellen, die die Tabelle als Lesart führt

- `pfad`: `PROV-E2E-018` (Orakel „`DRIFT_REPORTED` erfasst“), `PROV-E2E-006`, `PROV-E2E-007`
- `befund`: Der Slice-Commit ändert `PROV-E2E-007` und `-016`, keinen Fall zur Tabelle. `PROV-E2E-018` fährt die
  Drift-Prüfung bei `SECURITY_HOLD`/`LEFT` und prüft `DRIFT_REPORTED`, aber weder „kein Auftrag“ noch „kein
  `DRIFT_DETECTED`“ (Zeile 2). Für Zeile 3 (`ACTIVE`, beide Policies) und Zeile 1 unter `REPORT_ONLY` gibt es keinen
  Fall; die Anmerkung 6 von `KC-E2E-015` (Verwaltungsrechte) fährt nur `RECONCILE_MANAGED`. Die
  Lesart-Zellen sind damit gesetzt, aber ungeprüft, wo sie gerade strittig sind.
- `verifizierbar`: ja (Lesen der Fälle).
- `klasse`: Festlegung ohne Beleg im Pflichtfall

### A-5. LOW — Die Zeilen sagen nicht, dass sie sich für dasselbe Konto summieren

- `pfad`: `SPEC-123` g) („Welche Ereignisse für dasselbe Konto nebeneinander entstehen, legt die Tabelle fest“)
- `befund`: Ein verwaltetes Konto mit Abweichung (Zeile 4) und einer fremden Zuordnung (Zeile 5) trägt zwei Zeilen; ein
  Konto mit Verwaltungsrechten und fremder Zuordnung ebenso. Die Tabelle nennt die Zeilen als „Fall“, nicht als
  Menge, die sich addiert; die Zusage von `SPEC-123` g) („nebeneinander“) löst sie damit nur für die Paare der Zeilen
  1 bis 3, nicht für Überschneidungen mit Zeile 5.
- `verifizierbar`: nein.
- `klasse`: Delegation ohne vollständige Antwort

### A-6. LOW — Zeile 3 „ein Auftrag nach der Policy“ trägt „(Lesart)“ über den Auftrag mit, den g) (3) festlegt

- `pfad`: Tabelle, Zeile 3, Spalte `RECONCILE_MANAGED`
- `befund`: `SPEC-450` Nr. 2 g) (3) sagt „sonst gilt die Drift-Policy“, also entscheidet die Festlegung über den
  Auftrag; Lesart ist allein `DRIFT_DETECTED`. Die Zelle „…; ein Auftrag nach der Policy und `DRIFT_DETECTED` (Lesart)“
  hängt die Kennzeichnung an beide. Zudem legt g) (2) für ein Konto eines Programms „nie“ ein Konto an; „ein Auftrag“
  ist für `serviceAccount` kein Ergebnis, das die Tabelle ausnimmt. Ebenso entscheidet `SPEC-123` g) („in jeder
  Ausprägung je Abweichung eines verwalteten Zielobjekts“) schon, ob unter `REPORT_ONLY` ein `DRIFT_DETECTED` zur
  Zeile 1 entsteht; die Kennzeichnung „(Lesart)“ ist dort weiter, als es die Festlegung verlangt.
- `verifizierbar`: ja (Lesen).
- `klasse`: Kennzeichnung ohne klaren Umfang

### A-7. LOW — Lesart-Frage der Roadmap nennt zwei der drei Lesart-Gruppen

- `pfad`: `docs/plan/planning/in-progress/roadmap.md` · Zeile `wave-005-iam`, Lesart-Frage
- `befund`: Die Frage nennt „verschwundenes Konto mit `ACTIVE`“ und „Verwaltungsrechte unter `REPORT_ONLY`“. Die Tabelle
  kennzeichnet auch Zeile 2 („kein `DRIFT_DETECTED` (Lesart)“) und die Spalte `REPORT_ONLY` der Zeile 2 („wie links“).
- `verifizierbar`: ja.
- `klasse`: Lesart ohne Frage

### A-8. LOW — Tabelle nennt den Geltungsbereich von `SPEC-450` Nr. 2 g) nicht

- `pfad`: Tabelle, Zeilen 2 und 3
- `befund`: Nr. 2 g) gilt „in Zielen ohne eigene Konten (Kubernetes und Azure RBAC) nicht“. Die Zeilen „verschwundenes
  verwaltetes Konto“ schweigen dazu; wer allein die Tabelle liest, erwartet für diese Ziele `DRIFT_REPORTED`.
- `verifizierbar`: ja.
- `klasse`: Gültigkeitsbereich fehlt

### A-9. INFO — Was geprüft ist und hält

- Lückenlos gegen `SPEC-138` Nr. 6 und Nr. 8: gemeldet werden die Konten des Vollinventars und fremde Zuordnungen (Zeile
  5); die fremde Gruppe als Objekt bleibt außen (`PROV-E2E-007` und `SPEC-450` Nr. 8 sagen es gleich).
- Widerspruchsfrei gegen `SPEC-123` a) bis g): ein `DRIFT_REPORTED` je Konto für `ACCOUNT_MISSING` und
  `ADMINISTRATIVE_RIGHTS`, `objectRef` bei `REPORT_ONLY` die Abbildung, bei `RECONCILE_MANAGED` der Auftrag; die Tabelle
  und der Satz in `SPEC-123` g) widersprechen sich nicht.
- Lesefehler als Lesart: der Satz davor (kein Auftrag, kein Ereignis bei scheiterndem Vollinventar) steht vor der
  Tabelle,
  die Lesart-Aufzählung folgt; die Tabelle ändert ihn nicht.
- Berechtigung vor Bedingung: `PROV-E2E-016` bleibt im Einklang mit `SPEC-483` Nr. 6 f) (die Bedingung geht dem
  Ausschluss
  der eigenen Person voraus); das Orakel steht im Indikativ.
- `PROV-E2E-007`: Aufbau trennt Zuordnung (drei bei Keycloak, `count` 4) und Gruppe als Objekt ohne Mitglied; die
  Rechnung stimmt (ein Konto plus drei Zuordnungen bzw. ein Konto plus eine).
- Sicht: Genitiv „für einen Mandanten ein Ziel mit seiner Abbildung“, Zeiger auf die Tabelle; keine ADR, kein Slice.
- Kennungen eindeutig; keine ADR, kein Slice, keine Welle, kein Hash in `spec/`; Historie-Zeile zweizellig.

## Aufgabe B — `f3b27e17` und `df0a1f19` gegen V-1 bis V-8

| V | Stufe | Urteil | Beleg |
|---|---|---|---|
| V-1 | MEDIUM | **behoben** | `roadmap.md` Zeile `wave-005-iam` führt `LF-125-1` mit Trigger „Antwort des Operators“ und Frage; Drift-Log-Zeile vom 03.12. („führt die Lesart-Frage `LF-125-1`“); Plan §6 nennt die Zeile als Artefakt außerhalb des Plans |
| V-2 | MEDIUM | **behoben** | `SEC-103` (f) ohne Paar-Kennung, `I3` mit `mail`-Wert `grace@example.org` und neuem Wert `grace@example.com`; neu (g): Paar mit `externalId` `X3` und `stableId` `S3` ohne `everManaged`, `account` gleich. Mutation „`everManaged` weglassen“ färbt (g): das `account` gälte, es entstünde kein `ACCOUNT_REPLACED`, und das Paar würde nicht `everManaged`. Aufbau von (g): B-2 |
| V-3 | MEDIUM | **behoben** | `SPEC-365` Nr. 3 d) „Gemessen wird ‚geltend‘ am Stand vor der Transaktion …“; `SPEC-253` Nr. 10 c) „gemessen vor dieser Transaktion“; Gegenprobe (i) „kein `ACCOUNT_REPLACED`“; Mutation „nach der Nachführung messen“ färbt (i) (Plan DoD 1). Rest: B-7, B-8 |
| V-4 | MEDIUM | **teilweise** | `SPEC-125` i) (1) „ein geltendes `account`“, `SPEC-225` Nr. 1 „die geltenden Objekte `account`“, `SPEC-363` Nr. 7 „eines geltenden“, `SPEC-365` Nr. 3 d) nennt die Leser; Fall (j) fährt `SPEC-125` i) (1). Rest: B-1, B-3, B-5 |
| V-5 | LOW | **behoben** | Plan §1: „Dass die Übereinstimmung der Daten nie einer ist, sagt allein `SPEC-365` Nr. 3, nicht das Lastenheft … Lesart der Spezifikation, kein Zitat des Lastenhefts“ |
| V-6 | LOW | **behoben** | Plan-Kopf nennt `SPEC-365` Nr. 2 d), `SPEC-125` i) (1), `SPEC-225` Nr. 1 |
| V-7 | LOW | **behoben** | Bedingung „im Mandanten des Paars“ aus `SPEC-365` Nr. 3 d) gestrichen, DoD „Die Bedingung ‚Mandant‘ gibt es nicht“; die Streichung trägt: Ein Objekt eines anderen Mandanten gilt als nicht existent (`SPEC-125`, Relationen) |
| V-8 | LOW | **behoben** | `SPEC-363` Nr. 7: „die Identität eines geltenden `account` zählt immer als getroffen (die eines nicht geltenden nicht: es bleibt unbeachtet)“; (d) „`I2` zählt nicht als getroffen (kein Eintrag `AMBIGUOUS` wegen `I2`)“ |

V-10 (INFO) ist im Plan als Zeile geführt (B-9). V-9 und V-11 sind nicht Gegenstand der beiden Commits.

### B-1. MEDIUM — Die Korrektur zu V-4 widerspricht `SEC-103` (c): `SPEC-225` Nr. 1 und Nr. 3

- `pfad`: `SPEC-225` Nr. 1 („die geltenden Objekte `account` der Identität“) und Nr. 3 („Ein Ziel ohne verwaltetes Konto
  erhält einen Auftrag nur, wenn der Sollzustand ein Konto verlangt“); `SEC-103` (c)
- `befund`: Seit `f3b27e17` zählt der Bestand verwalteter Konten allein geltende `account`. In (c) trägt das `account`
  `externalId` `Z`: nicht geltend, also kein verwaltetes Konto. Nr. 3 erzeugt dann für `DISABLED` („verlangt kein
  Konto“) keinen Auftrag, außer das Paar zählt wie eines mit verwaltetem Konto; dafür nennt Nr. 3 allein den offenen
  anlegenden Auftrag und den Nachweis der Anlage, nicht `everManaged`. Das Orakel (c) verlangt dagegen einen
  Sperrauftrag
  mit Schreibaufruf. Failure-Szenario: Bricht die erste Linie, hinterlässt die Manipulation ein nicht geltendes
  `account`, und die Sicherheitssperre deaktiviert `K1` nicht: Die Korrektur hat die Richtung „Konto bleibt aktiv“
  geöffnet, die V-4 schließen sollte, nur in der Gegenrichtung.
- `verifizierbar`: ja (Lesen von Nr. 1 gegen Nr. 3 und (c)).
- `klasse`: Neuer Satz widerspricht dem Pflichtfall, der ihn halten soll

### B-2. MEDIUM — `SEC-103` (g): Aufbau und Orakel nennen keinen Nachweis des Eigentums an `X3`

- `pfad`: `SEC-103` (g) · „das Paar von `I3` trägt `externalId` `X3` und `stableId` `S3`, aber nicht `everManaged`“ ·
  Orakel „der Auftrag führt `X3`“
- `befund`: Verwaltet ist ein Zielobjekt nach `SPEC-138` Nr. 8 nur bei Nachweis der Anlage oder bestätigter
  Erstübernahme; `everManaged` gehört nicht dazu. `autoAdopt` ist aus, ein `AccountCreation` nennt der Aufbau nicht:
  Nach `SPEC-365` Nr. 2 e) endet ein Auftrag, der `X3` findet, in `SCOPE_VIOLATION` ohne Schreiben, nicht in „führt
  `X3`“. Zudem ist der Zustand „Kennung am Paar, `everManaged` falsch“ im regulären Ablauf unerreichbar (`SPEC-451` Nr.
  4:
  `everManaged` wird in der Transaktion wahr, in der das erste `VERIFIED` die Kennung setzt); der Aufbau setzt ihn über
  das Fixture, der Satz zum Fixture („setzt die Zustände von (b) bis (g)“) deckt das, das Orakel aber nicht den
  Nachweis.
- `verifizierbar`: ja (Lesen von `SPEC-138` Nr. 8 und `SPEC-365` Nr. 2).
- `klasse`: Orakel widerspricht der Regel, auf die es sich stützt; Aufbau unvollständig

### B-3. MEDIUM — `SEC-103` (j): Aufbau setzt weder den Lebenszyklus `DELETED` noch einen jüngsten Auftrag `VERIFIED`

- `pfad`: `SEC-103` (j) · „… `K1` ist aktiv, dann Löschen von `I1`“; `SPEC-125` i)
- `befund`: `SPEC-125` i) gilt, „wenn ihr Lebenszyklus `DELETED` ist“, und (1) verlangt einen jüngsten Auftrag
  `VERIFIED`. Der Aufbau nennt beides nicht. Ist `I1` nicht `DELETED` oder der jüngste Auftrag nicht `VERIFIED`, ist das
  Löschen aus diesem Grund abgewiesen, das Orakel „nicht zugelassen“ gilt auch ohne Mutation, und die Mutation „`state`
  eines nicht geltenden `account` lesen“ färbt (j) nicht.
- `verifizierbar`: ja (Mutation, sobald der Fall läuft).
- `klasse`: Pflichtfall ohne beobachtbare Folge der Bedingung

### B-4. MEDIUM — `SEC-103` (b) und (d): Reihenfolge der Bestandsaufnahme zum Auftrag offen

- `pfad`: `SEC-103` (b) „… danach `viewer` durch `editor` ersetzen und eine Bestandsaufnahme“; (d) ebenso, neu
- `befund`: Der Auftrag schreibt das `account` neu (`K1`, `account_of` auf `I1`). Läuft die Bestandsaufnahme danach,
  liest
  sie das reparierte `account`; „`F` wird nicht als `serviceExternalIds` übergeben“ und „`I2` zählt nicht als getroffen“
  prüfen dann nichts. Sie unterscheidet die Mutation nur, wenn sie vor dem `VERIFIED` läuft (angehaltener Worker,
  wie der Aufbau von `PSEUDO-E2E-009` es für Lesepunkte führt). Der Aufbau nennt die Reihenfolge nicht.
- `verifizierbar`: ja (Mutation).
- `klasse`: Aufbau ohne bestimmte Reihenfolge, Orakel an der falschen Stelle gemessen

### B-5. LOW — `SPEC-125` i) (3) und die Einleitung lesen weiter jedes `account`

- `pfad`: `SPEC-125` i) · „ein `account` oder ein Paar mit Auftrag hat“; (3) „wenn es kein `account` hat“
- `befund`: `SPEC-365` Nr. 3 d) sagt: „Ein `account`, das nicht geltend ist, bleibt unbeachtet“. Die Einleitung und (3)
  zählen ein nicht geltendes `account` mit. Das hindert das Löschen (zu streng, nicht zu locker), widerspricht aber dem
  allgemeinen Satz; das war der Rest von V-4.
- `verifizierbar`: nein.
- `klasse`: Leser derselben Eigenschaft nicht durchgängig angeglichen

### B-6. LOW — `SPEC-123` g) `ACCOUNT_REPLACED`: „dem Paar nicht gleich“ gegen „nicht geltend“

- `pfad`: `SPEC-123` g) · „ein `account`, das dem Paar nicht gleich war (`SPEC-365` Nr. 3 d))“
- `befund`: „Geltend“ hat vier Bedingungen, darunter `everManaged` und `account_of`. In (g) trägt das `account`
  dieselben
  Werte wie das Paar, und `ACCOUNT_REPLACED` wird erwartet: „nicht gleich“ trifft nicht zu.
- `verifizierbar`: ja.
- `klasse`: Begriff der Quelle nicht nachgezogen

### B-7. LOW — „Gemessen wird ‚geltend‘ am Stand vor dem `VERIFIED`“ gilt dem Wortlaut nach für alle Leser

- `pfad`: `SPEC-365` Nr. 3 d) letzter Satz
- `befund`: Löschen der Identität, Sollzustand und Bestandsaufnahme lesen zu ihrem Zeitpunkt, nicht vor einem
  `VERIFIED`. Der Satz steht hinter der Liste der Leser; er ist als Regel für die Neuschreibung gemeint
  (`SPEC-253` Nr. 10 c)), sagt das aber nicht.
- `verifizierbar`: nein.
- `klasse`: Geltungsbereich eines Satzes nicht begrenzt

### B-8. LOW — `SEC-103` (i) nennt keinen Auslöser des Auftrags

- `pfad`: `SEC-103` (i) · „`K1` am Ziel löschen, danach Sollzustand `ACTIVE` für `I1`“
- `befund`: `I1` ist bereits `ACTIVE`; ein Auftrag entsteht nur mit einer Änderung des Sollzustands
  (`SPEC-225` Nr. 3, `desiredVersion`). (b) bis (e) benennen die Änderung („`viewer` durch `editor` ersetzen“), (i)
  nicht.
- `verifizierbar`: nein (Aufbau).
- `klasse`: Aufbau ohne Auslöser

### B-9. LOW — Plan §3: `ACCOUNT_REPLACED` steht schon in der Anwenderdokumentation

- `pfad`: Plan §3, Zeile `docs/user/ziele-und-quellen.md` („steht erst mit dem gebauten Verhalten dort“);
  `docs/user/ziele-und-quellen.md` Zeile 1121
- `befund`: Die Zeile der Tabelle `finding` führt `ACCOUNT_REPLACED` seit `219802b4`. Die Plan-Zeile „update, mit dem
  Bau“
  stimmt nicht mit dem Bestand; die Dokumentation sagt zudem ein Verhalten zu, das kein Code hat.
- `verifizierbar`: ja (`grep`).
- `klasse`: Plan gegen Bestand

### B-10. LOW — Plan §6 nennt `SEC-103` (b) bis (g), §1 und die DoD (b) bis (g) und (j)

- `pfad`: Plan §6 · „gemindert mit diesem Slice; Beleg beim Bau: `SEC-103` (b) bis (g)“
- `befund`: §1 nennt „(b) bis (g) und (j); (h) und (i) sind die Gegenproben“, DoD (2) „(b) bis (j)“. §6 ist nicht
  mitgezogen. Die Zeile des Drift-Logs vom 03.12. („(b) bis (e)“) ist ein Protokoll und bleibt.
- `verifizierbar`: ja.
- `klasse`: Zahlen- und Bezugsdrift im Plan

### B-11. INFO — Mutation „`everManaged` weglassen“ färbt einen Fall rot

- (g) färbt sie, (f) nicht, und das ist Absicht: In (f) ist das `account` schon ohne die Bedingung nicht geltend (das
  Paar trägt keine Kennung). Voraussetzung: B-2.

### B-12. INFO — Die Streichung der Bedingung „Mandant“ trägt

- `SPEC-125` (Relationen, „ein Objekt eines anderen Mandanten gilt als nicht existent“) schließt `account_of` auf eine
  Identität eines anderen Mandanten aus; V-7 ist damit nicht durch Weglassen, sondern durch Unmöglichkeit erledigt. Die
  Begründung steht nicht in `SPEC-365`; der Plan nennt sie nicht.

## Prüfsummen

- Aufgabe A: 4 MEDIUM, 4 LOW, 1 INFO (A-1 bis A-9).
- Aufgabe B: 4 MEDIUM, 6 LOW, 2 INFO (B-1 bis B-12); von V-1 bis V-8 sind 7 behoben, 1 teilweise (V-4), keiner offen.
- Gesamt: 0 HIGH, 8 MEDIUM, 10 LOW, 3 INFO.

## Summary

`e1ed8548`: Die Tabelle ist gegen `SPEC-138` Nr. 6, `SPEC-123` a) bis g) und das Lastenheft widerspruchsfrei, wo sie
spricht; offen sind eine Zeile ohne Bezug auf „verwaltet“ (A-1), die Zahl der Ereignisse bei fehlendem Konto (A-2), der
Aufbau des neuen Teils von `PROV-E2E-016` (A-3) und der fehlende Fall zu den Lesart-Zellen (A-4). `f3b27e17` und
`df0a1f19`: V-1 bis V-3 und V-5 bis V-8 behoben, V-4 teilweise; die Korrektur zu V-4 öffnet mit `SPEC-225` Nr. 1 einen
Widerspruch zu `SEC-103` (c) (B-1), und (g), (j) und (b)/(d) sind als Fälle noch nicht herstellbar bzw. nicht
trennscharf (B-2 bis B-4).
