# Review-Report: Pläne slice-688 bis slice-690 und slice-692 bis slice-694 — 2026-12-23

**Review-Art:** Plan — Slice-Pläne gegen Spezifikation und Entscheidungen, vor `next/`.

**Gegenstand:** Zweig `plan-start`, Stand `098c73ae5`: slice-688, 689, 690, 692, 693 und 694 ganz, dazu die Stellen in
slice-541, 656, 660, 675, 678 und 682, die auf sie zeigen, und die Reihenfolge in `wave-016`. slice-681 bis 687 und
slice-691 liest ein zweiter Reviewer; hier sind sie allein als Voraussetzung gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
  [ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) Teil B,
  [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md),
  [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md), je mit ihren roten Mutationen
- SPEC-674 Nr. 3, SPEC-675 Nr. 4 und 5, SPEC-677 Nr. 2, 8 und 9, SPEC-678 Nr. 1 und 2, SPEC-679 Nr. 3 und 4, SPEC-682

**Vorgehen:** Jeder Teilfall der genannten Fälle ist einer Zelle zugeordnet, danach jeder Satz der zitierten Stellen und
jede Mutation der ADRs. Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ein Satz hat keine Zelle: Trägt der Auftrag schon `CONNECTOR_NOT_ADMITTED` und wäre der Grund jetzt `ADMISSION_UNAVAILABLE`, bleiben Grund und `lockId` stehen, ohne neues Ereignis. AQ-15 prüft allein die Instanz, die `DENIED` selbst gelesen hat, AQ-17 keinen Auftrag mit Sperre | SPEC-677 Nr. 2 a) 6. (4) | slice-690 §3 | ja, Zelle | Satz ohne Zelle |
| F-2 | MEDIUM | Vier Sätze haben keine Zelle: kein Befund bei einem Teil außerhalb der Bindung; derselbe Stand nach `RESUME` behält den Befund; der wieder eingetragene Wert beendet Befund und Bestätigung; `sets` und `removesSecrets` in der Gegenüberstellung | SPEC-675 Nr. 4 g) | slice-693 §3 | ja, Zelle | Satz ohne Zelle |
| F-3 | LOW | BE-12 nennt den anderen Auftrag allein in `IN_PROGRESS`; die Spezifikation sperrt auch bei `RECONCILING`. BE-3 erwartet eine leere `targetIdentity`, ohne Mutation dafür | SPEC-675 Nr. 4 g), SPEC-678 Nr. 1 | slice-693 §3 | ja, Zelle | Teilfall |
| F-4 | LOW | Die genannten Nähte ergäben bei einer Teilung keinen sicheren oder keinen lauffähigen ersten Teil (Abschnitt „Größe und Naht“) | SPEC-677 Nr. 2, SPEC-678 Nr. 1 | slice-689, 690, 693 §4 | nein, Review | Naht |
| F-5 | LOW | Bis slice-690 hat `admit` keine Zeitgrenze; kehrt es nicht zurück, stehen alle Fachdomänen. Der Zwischenstand sendet nichts Falsches, steht aber weder im Übergangsfall noch unter den Risiken | SPEC-674 Nr. 3 g) | slice-689 §6 | nein, Review | Übergang |
| F-6 | LOW | BZ-6 sagt nicht, welcher Auftrag wartet. Steht nach dem Löschen des Quellobjekts noch ein Entzug aus, entsteht ein neuer Auftrag, der ebenfalls wartet; die Metrik ist dann nicht 0 | SPEC-679 Nr. 4 c) bis e) | slice-688 §3 | ja, Zelle | Orakel |
| F-7 | LOW | §1 nennt die Entscheidung zum bestätigten Entzug „nicht entschieden“; sie ist angenommen, und slice-693 trägt den Punkt | [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) | slice-688 §1 | ja, Text | Folgestelle |
| F-8 | LOW | ZU-12 trägt Teilfälle aus `PRV-CT-182`. Die berührten Spec-Stellen von slice-689 und beide Zeilen in `wave-016` nennen das nicht | SPEC-682 | slice-689 Kopf, `wave-016` | ja, Text | Folgestelle |

## Korrekturen

**F-1,** slice-690, neue Zelle; AQ-10 bis AQ-20 in §2 und AQ-1 bis AQ-20 in §4 werden AQ-21:

> | AQ-21 Sperre schon am Auftrag | B, Zusatz nach `SPEC-677` Nr. 2 a) 6. (4) | Auftrag trägt
> `CONNECTOR_NOT_ADMITTED` mit
> L1; eine Instanz ohne frühere Antwort übernimmt ihn im Ausfall: kein Aufruf, Grund und L1 bleiben, weder Ereignis noch
> Meldung | `ADMISSION_UNAVAILABLE` ersetzt den Grund; `lockId` wird leer; ein weiteres Ereignis entsteht |

**F-2 und F-3,** slice-693:

- BE-1, Erwartung: „; bei einem verengenden `UPDATE` steht der zu schreibende Wert in `sets`“; Mutation: „`sets` bleibt
  leer“.
- BE-2, Erwartung: „; eines, das der Auftrag entfernt oder verengt, steht allein mit Namen in `removesSecrets`“;
  Mutation: „`sets` oder `removes` nennt seinen Wert“.
- BE-3, Mutation: „`targetIdentity` ist neben `confirmedState` gesetzt“.
- BE-10, Fall: „`PRV-CT-193`; Teil außerhalb als Zusatz nach `SPEC-675` Nr. 4 g)“; Erwartung: „Teil außerhalb der
  Bindung“ in der Liste; Mutation: „Befund entsteht trotz eines Teils außerhalb der Bindung“.
- BE-12, Erwartung: „anderer Auftrag in `IN_PROGRESS` und in `RECONCILING`“.
- Neue Zelle; BE-25 in §2 und §4 wird BE-26:

> | BE-26 Befund bleibt oder endet | B, Zusatz nach `SPEC-675` Nr. 4 g) | `RESUME` ohne Bestätigung bei gleichem Stand:
> gleiche `findingId`, kein Aufruf. Der Test trägt nach der Bestätigung den ursprünglichen Wert ein: Befund und
> Bestätigung entfallen, der Entzug läuft mit `targetIdentity` und ohne `confirmedState` | Jedes Lesen ergibt einen
> neuen
> Befund; `confirmedState` steht auch nach der Wiederherstellung |

**F-5,** slice-689 §6:

> Bis slice-690 wartet die Bibliothek unbegrenzt auf `admit`; eine hängende Quelle hält alle Fachdomänen auf. Ein Aufruf
> geht dabei nicht hinaus, und davor gibt es kein Release.

**F-6,** slice-688, BZ-6: „Quellobjekt einer wartenden Erweiterung gelöscht, kein Entzug steht aus: `DISCARDED`,
`waitingSince` leer, Metrik 0“.

**F-7,** slice-688 §1: „Bestätigter Entzug für einen gelesenen Stand — slice-693“ mit Link, ohne den Satz zur ADR.

**F-8,** slice-689 Kopf: „`PRV-CT-182` zur Bindung des Vertrags“; in `wave-016` bei slice-689 ebenso, bei slice-690
„`PRV-CT-182` ohne Bindung des Vertrags und `iam`“.

## Antworten auf die gestellten Fragen

### 1. Träger je Fall

Jeder Teilfall hat genau einen Träger.

| Fall | Träger |
|---|---|
| `PRV-CT-176` | slice-694 |
| `PRV-CT-181` | slice-689 |
| `PRV-CT-182` | slice-690; Bindung des Vertrags slice-689 (ZU-12); `iam` slice-660 (U-69) |
| `PRV-CT-183` | slice-689, auch für `iam` (ZU-21) |
| `PRV-CT-190` | slice-692 |
| `PRV-CT-191` | slice-692; `releaseOwnership` slice-682 (B-27) |
| `PRV-CT-192` bis `PRV-CT-194`, `PTC-CT-26` | slice-693 |
| `PRV-CT-200` | slice-688; `iam` slice-660 (U-69) |
| `PRV-CT-201`, `PTC-CT-27` | slice-688 |
| `PTC-CT-06` | slice-541; beigelegte Beschreibung slice-689 (ZU-20) |
| `SEC-535` | slice-689 zur Sperre, slice-690 zum Ausfall |
| `SEC-536`, `SEC-537` | slice-692, slice-693 |

### 2. Reihenfolge und Zwischenstände

- **Kette:** 685 → 688 → 660 → 679 → 656 → 657 → 686 → 658 → 689 → 690 → 692 → 693 → 659 → 694 → 687. Start und Bindung
  nach außen passen je Paar zusammen. Kein Slice braucht etwas Späteres.
- **Voraussetzungen:** 688 hat Ausgang (678), Löschen (666) und Teile (663). 689 hat Session (657) und öffnendes Löschen
  (658). 692 hat Umbenennung (682), Lesesicht (656) und Abwesenheit (686). 693 hat zusätzlich Werte je Versuch (669,
  über
  657) und den Versionswechsel (685). 694 hat alle fünf Stellen.
- **`ConnectorAdmission` bis 689:** sicher. Der Start scheitert, statt eine Umsetzung zu binden, die niemand fragt. Der
  Übergangsfall nennt je Lauf den ablösenden Fall. U-69 bleibt vor und nach 689 grün.
- **`STOPPED` bis 688:** sicher. Bis 678 endet es in Quarantäne, danach wartet es ohne Zähler und ohne Meldung. Beide
  Übergangsfälle nennen die Ablösung, auch der zur Schutzmaßnahme in slice-675.
- **`releaseOwnership` in 682:** richtig. Die Falle entsteht so in keinem Stand. Bis 692 bleibt das Objekt mehrdeutig,
  und nichts wird geschrieben; B-27 trägt den Wert im Test selbst ein.
- **slice-656, fünfter Auftrag:** Der Test stellt den Stand bis 689 über den `OrderStore` her; ZU-1 löst das ab.
- **Personenvergleich bis 694:** Ein zweites Anmeldekonto genügt bis dahin; slice-694 §6 und der Übergangsfall nennen
  es.

### 3. Operationen erst in slice-692 und slice-693

Verträglich. Der erste Signaturstand trägt, was ein Connector liest; `confirmedState` steht deshalb schon in slice-541.
Die neuen Operationen und Werte von `AuthorityOperation` setzt kein Connector um. `OrderSummary` und `ResourceView`
entstehen erst in slice-656. Beide Slices ziehen den Textstand nach
([ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)), und ein Release gibt es erst
nach slice-687. Eine Fachdomäne außerhalb dieses Repositories kann davor nichts dagegen veröffentlichen.

### 4. Mutationen, Größe und Naht

**Mutationen:** Jede rote Mutation der vier ADRs zu diesen Fällen steht in einer Zelle, die sie trifft; die zu `iam` in
U-69. Die Lücken nennen F-2 und F-3.

**Größe und Naht:** slice-693 nicht an der genannten Naht teilen. Der erste Teil enthielte `confirmRemoval` ohne den
Vergleich mit dem Stand; ein geändertes Objekt würde beschrieben. Ich empfehle, ihn ganz zu lassen: Die Zellen
gehören zu
einem Ablauf, und slice-682 hat mehr. Wird er im Bau zu groß, trägt diese Naht:

> **slice-693:** zuerst Gegenüberstellung und Connector-Vertrag, ohne jedes Schreiben (BE-1, BE-2, BE-9 bis BE-11 für
> `identityFinding`, BE-21 bis BE-25, aus BE-26 der gleiche Stand); danach Bestätigung, Wirkung und Vergleich.

> **slice-690:** AQ-10, AQ-11 und AQ-14 gehören zum ersten Teil; sonst liefe ein Entzug im Ausfall ohne Ende der Frist.

> **slice-689:** Der erste Teil ist die späte Erzeugung mit ZU-1. Mit umgesetztem Vertrag ist allein ein
> `DeferredConnector` zulässig (ZU-18); die Sperre liefe ohne ihn nicht.

Die Nähte in slice-688, 692 und 694 tragen.

## Negativbefunde

- slice-694: Jeder Satz zu „Dieselbe Person“ hat eine Zelle. PV-3, PV-4 und PV-5 unterscheiden früheren und heutigen
  Stand
  je Handelnder; keine der drei Mutationen bleibt grün.
- slice-692: Alle Teilfälle beider Fälle sind verteilt; kein Befund.
- slice-541, 656, 660, 675, 678 und 682: Die geänderten Stellen nennen die richtigen Slices und Zellen; kein Befund.

## Verdikt

Kein Befund verlangt einen neuen Schnitt oder eine andere Reihenfolge.

| Slice | Befunde | Startreif bis auf die Baufreigabe |
|---|---|---|
| slice-688 | F-6, F-7 (LOW) | ja |
| slice-689 | F-4, F-5, F-8 (LOW) | ja |
| slice-690 | F-1 (MEDIUM), F-4 (LOW) | nein; ja, sobald AQ-21 steht |
| slice-692 | keine | ja |
| slice-693 | F-2 (MEDIUM), F-3, F-4 (LOW) | nein; ja, sobald die Korrekturen zu F-2 stehen |
| slice-694 | keine | ja |

Werden die Korrekturen im Wortlaut übernommen, braucht es keine weitere Nachschau.
