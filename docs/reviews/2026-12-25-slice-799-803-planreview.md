# Review-Report: Planreview slice-799 bis slice-803 mit Nachträgen — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** `plan-start` `4e381c3d3`, Unterschied zu `0b0cd6578`: slice-799 bis slice-803 neu, Nachträge in
slice-304, slice-510, slice-541, slice-656, slice-794, slice-797 und slice-798, zwei Wellenpläne, Roadmap; Code auf
`main`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-1013, SPEC-411, SPEC-428 Nr. 1 und Nr. 3, SPEC-674 Nr. 3, SPEC-675 Nr. 5 f), SPEC-677 Nr. 2, SPEC-679 Nr. 2,
  `PRV-CT-70`, `PRV-CT-222` bis `PRV-CT-224`, `E2E-026`, `E2E-069`
- [ADR-0231](../plan/adr/0231-einschraenkungen-externer-fachdomaenen.md),
  [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md),
  [ADR-0234](../plan/adr/0234-verlangte-vertraege-je-fachdomaene-pruefen.md)
- der noch nicht freigegebene Text `s-798-e2e020-r2.patch` und sein Review mit der Portliste
- Vorgabe des Koordinators: slice-798 wartet auf slice-799, kein weiterer Schnitt

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | slice-799 lässt offen, wie die Vorprüfung liest, und nennt nicht, in welcher Transaktion. Beides entscheidet über das Ergebnis. In der Basiskomposition mit Mandantenmodell ist `readUnitOfWork` ein `rightsSnapshot`: Er nimmt die geteilte Sperre des Rechtezählers schon vor dem Beginn der Transaktion. Eine Vorprüfung darin sperrt ihn also und wartet auf eine laufende Erhöhung. V1 mit Doubles bleibt dabei grün, M7 von slice-798 wird rot. Eine neue Port-Operation braucht es nicht: `TenantRegistry.find` mit `NONE` genügt, und `beginMutation` liest schon heute allein den Mandanten. | Text zu SPEC-300 Nr. 3 e): „sperrt den Rechtezähler nicht“ | slice-799 §3; `PostgresUnitOfWork.kt`, `Basiskomposition.kt` · `rightsReads` | ja — Unit, E2E | Entscheidung offen |
| F-2 | MEDIUM | slice-799, V8 und V9 sind in `ModuleCreationTest.kt` nicht herstellbar. Dort ist die Objektkomponente ein Lambda, und das Modul hat keine Kante auf `blf-engine`. Beide gehören in die Tests der Referenzanwendung. | Modulkanten von `open-iam-identity` | slice-799 §3 | ja — Review | Zelle nicht herstellbar |
| F-3 | MEDIUM | slice-798 widerspricht der Vorgabe: „Die übrigen Zellen haben keinen Vorgänger“, und die Rückführung teilt den Slice, wenn slice-799 fehlt. Wellenplan, Roadmap und die Bindung in slice-799 sprechen ebenso nur von M7. | Vorgabe des Koordinators | slice-798 §4; slice-799 §4; `wave-004-kern`; Roadmap | ja — Review | Startbedingung |
| F-4 | MEDIUM | slice-803 legt zwei Regeln als „Zusatz“ in slice-801 (H-1) und slice-689 (ZU-12). Beide liegen beim Start von slice-803 in `done/`, und keiner nennt die `domainId`. Der Satz „auch deren Fehler nennt dann die `domainId`“ hat damit keine Zelle. | SPEC-674 Nr. 3 h) | slice-803 §3, Satztabelle | ja — Unit | Satz ohne Zelle |
| F-5 | MEDIUM | slice-801: Die nicht lesbare Tabelle der Einträge beim Start hat keine Zelle; B-1 prüft allein die fehlende, B-3 in slice-800 schließt sie aus. „Das Löschen eines Objekts lässt sie stehen“ fehlt ganz. In der Zeile zur Fitness Function fehlen (g) und mehrere Zellen. | SPEC-1013 Nr. 7, Nr. 8; SPEC-411 Nr. 7 | slice-801 §3 | ja — E2E | Satz ohne Zelle |
| F-6 | LOW | slice-802: Vier Sätze haben keine Zelle: der Logeintrag je Übernahme mit seinen Feldern; keine Situation und keine Sperre aus dem Warten; ein Lesen ändert `results` nicht; bei verlorener Lease entsteht kein Eintrag. | SPEC-677 Nr. 2 h) (1), (4); SPEC-674 Nr. 3 | slice-802 §3 | ja — Unit | Satz ohne Zelle |
| F-7 | LOW | slice-656: Die Zelle zu `PRV-CT-70` nennt `outcomeUnknown` und `results`, aber keine Mutation dazu. | SPEC-675 Nr. 5 f) | slice-656 §3 | ja — Review | Mutation fehlt |
| F-8 | LOW | Die Startbedingung von slice-801, slice-802 und slice-803 prüft allein die Pläne in `in-progress/`. slice-799 und slice-800 prüfen auch die Zweige, wie es das letzte Planreview verlangt hat. | Planreview zu slice-304 und slice-796 bis slice-798, F-5 | je §4 | ja — Review | Startbedingung |
| F-9 | LOW | Die Roadmap-Zeile zu slice-794 beginnt mit der Freigabe. Das ist kein Umplanen; die Umplanung ist die Reihenfolge. | `AGENTS.md` §3.7 | Roadmap, letzte Zeilen | ja — Review | Chronik |
| F-10 | LOW | `wave-016-fachdomaenenunabhaengiges-blf` spricht zweimal von dreiundsechzig zugeordneten Slices, die Tabelle führt 64. Der Fehler um eins bestand schon vorher (59 statt 60). | Tabelle der Welle | `wave-016-fachdomaenenunabhaengiges-blf` | ja — Zählung | Zahl gegen den Bestand |

Die Klassen „Zelle nicht herstellbar“ und „Startbedingung“ kommen aus dem letzten Planreview wieder. Alle Zellen und
Startbedingungen der fünf neuen Pläne sind deshalb darauf geprüft; F-2, F-3 und F-8 sind die vollständige Liste. Für
„Satz ohne Zelle“ sind es F-4 bis F-6.

## Je Slice

| Slice | Frei | Grund |
|---|---|---|
| slice-799 | nein | F-1, F-2; mit dem Wortlaut unten ja |
| slice-800 | ja | ohne Befund |
| slice-801 | nein | F-5, F-8; mit dem Wortlaut unten ja |
| slice-802 | ja | F-6, F-8 dabei einarbeiten |
| slice-803 | nein | F-4, F-8; mit dem Wortlaut unten ja |
| slice-798 | nein | F-3; mit dem Wortlaut unten ja |
| slice-656 | ja | F-7 dabei einarbeiten |
| slice-304, slice-510, slice-541, slice-794, slice-797 | ja | Nachträge ohne Befund |

„Frei“ heißt: Der Plan ist richtig. Startbedingungen und die Freigabe des Nutzers bleiben davon unberührt.

## Wortlaut

**F-1, slice-799 §1, nach „Bestand“:**

> **Weg:** `ObjectComponent` erhält den vorhandenen Port `TenantRegistry`. Vor jedem Versuch liest eine eigene
> Transaktion von `unitOfWork` den Mandantensatz mit `find` und `NONE`; erst danach beginnt die Lesetransaktion über
> `readUnitOfWork`. Diese nimmt den Rechtezähler schon beim Beginn und eignet sich deshalb nicht für die Vorprüfung.
> Die zweite Prüfung ist der vorhandene Aufruf von `beginMutation` bzw. `resolve` mit `SHARED`, vor `verify` gezogen.
> `beginMutation` liest allein den Mandanten. Ist `rightsMutation` gebunden und `TenantRegistry` nicht, scheitert der
> Aufbau mit `PORT_NOT_CONFIGURED`. Kein Port ändert sich.

**F-1 und F-2, slice-799 §3.** Die Zeilen zu `Authorization.kt`, `signaturstand.txt`, `ReferenceIdentityReads.kt` und
`ModuleCreationTest.kt` entfallen. Neu:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | bindet `TenantRegistry` an `ObjectComponent`; `BlfModelComposition` bindet `rightsMutation` nicht und bleibt unverändert |
| Tests in `blf-engine` und `blf-testing`, die `rightsMutation` binden | update | binden `TenantRegistry` |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, neue Testklasse | neu | V8, V9 mit `PersonCreation`, `OrganisationRootCreation` und `IdentityReadAuthorization` über `ObjectComponent` |

Größe: „etwa zwölf Kotlin-Dateien (Schätzung), 10 Zellen“. Neue Zelle, dazu V10 im ersten Liefer-Punkt und in der
Satztabelle bei Nr. 3 e) „Vorprüfung ohne Sperre“:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V10 | gesperrter und unbekannter Mandant, `unitOfWork` und `readUnitOfWork` getrennt aufgezeichnet | eine Transaktion von `unitOfWork`, keine von `readUnitOfWork`; bei aktivem Mandanten beide in dieser Folge | Unit | Vorprüfung in der Lesetransaktion der Sperrart |

In §4 Nr. 3 steht statt „`ObjectComponent.kt`“ „`ObjectComponent.kt` oder `Basiskomposition.kt`“, und „nennt die Datei“
wird „nennt eine davon“. In §2 kommt der Punkt aus slice-803 dazu: „Der Slice ändert Start und Verdrahtung: Der
Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review.“ In §8 kommt die Referenzanwendung dazu und
`open-iam-identity` entfällt.

**F-3, slice-798 §4, Anfang von „Start“:**

> **Start** (`next` → `in-progress`): slice-799 liegt in `done/`; er ändert den Hauptcode, den M7 belegt. Beide Texte
> liegen auf `main`:

Der Satz „T1 bis T5 und S1 bis S7 hängen nicht daran.“ entfällt. Die Rückführung lautet:

> - `in-progress` → `next` (zu groß): M1 und M3 bis M7 gehen als eigener Slice direkt danach.

slice-799 §4, Bindung nach außen: „Dieser Slice liegt in `done/`, bevor slice-798 beginnt.“ `wave-004-kern`:

> slice-798 ändert allein Tests und Testkit, wartet auf zwei Sätze der Spezifikation und folgt auf slice-799; der
> startet nach slice-434 und nicht neben Slices, die `ObjectComponent.kt` oder `Basiskomposition.kt` ändern.

Roadmap, Zeile zu slice-799: statt „M7 von slice-798 folgt ihm“ „slice-798 folgt ihm“.

**F-4, slice-803 §3.** Neue Zelle, dazu im ersten Liefer-Punkt „P-1 bis P-5, P-9, P-10“, Größe „10 Zellen“:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P-10 | Vertrag, den eine andere Stelle verlangt, gebunden allein für Y, von keinem Teilnehmer genannt; je ein Lauf: X führt `restrictions` ohne `InitializationHoldCheck`; X hat einen `DeferredConnector` ohne `ConnectorAdmission` | `PORT_NOT_CONFIGURED`; `port` nennt den Vertrag, `parameter` X | Unit | `parameter` leer; Bindung von Y genügt |

Satztabelle, Zeile „Vertrag, den eine andere Stelle verlangt“: Ausgang „P-10; zweite Umsetzung: P-5“.

**F-5, slice-801 §3.** B-1 und D-1 lauten:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B-1 | (d): Modul mit `restrictions`; je ein Lauf: Tabelle der Einträge fehlt; ist ohne Leserecht; sie und `blf_archive_mark` fehlen | `ARCHIVE_CONFIGURATION_INVALID`; `parameter` nennt `blf_archive_domain_restriction:MISSING`, `blf_archive_domain_restriction:NOT_READABLE`, `blf_archive_mark:MISSING` | E2E | Tabelle nicht geprüft; `parameter` leer; Gründe vertauscht; die letzte statt der ersten genannt |
| D-1 | (e): Löschen eines Mandanten mit ausstehendem und übertragenem Eintrag; davor Löschen eines Objekts, dessen Kennung ein Eintrag in `objectId` nennt | nach dem Löschen des Objekts bestehen die Einträge; nach dem des Mandanten kein Eintrag von ihm in Ablage und Datenhaltung, die des anderen bleiben | E2E | `purge` wird nicht gerufen; ausstehender Eintrag bleibt; Löschen des Objekts entfernt Einträge |

Satztabelle, Zeile zur Fitness Function: „`E2E-069` (a) bis (h), je `make e2e-embedded`“ mit dem Ausgang
„S-1 / H-1, H-2 / S-2, S-3 / B-1, B-2, B-4 / D-1 bis D-3 / S-5 / H-4 / S-4“.

**F-6, slice-802 §3.** Zusätze zu bestehenden Zellen:

| Zelle | Zusatz zur Erwartung | Zusätzliche rote Mutation |
|---|---|---|
| R-1 | keine Situation und keine Sperre der Ressource | Warten sperrt die Ressource |
| R-10 | ein Lesen des Ziels ändert die Liste nicht | Lesen setzt `UNKNOWN` auf `APPLIED` |
| R-11 | je Übernahme genau ein Logeintrag `WARN` mit `tenant_id`, Fachdomäne, `orderId` und Namen des Vertrags | kein Eintrag; Vertrag fehlt |
| W3 | eigener Lauf: `UNKNOWN` ohne `PROCEED` nach verlorener Lease ergibt keinen Eintrag | Eintrag trotz verlorener Lease |

Satztabelle: „`SPEC-677` Nr. 2 h) (4): Log“ mit R-11 und W5.

**F-7, slice-656, Zelle „Ursache offener Aufträge“, Mutation:** Anhängen: „; `outcomeUnknown` ist immer falsch;
`results` bleibt leer“.

**F-8, slice-801, slice-802 und slice-803 §4.** Der Satz „Kein Slice in `in-progress/` nennt in §3 …“ lautet mit den
dort schon genannten Pfaden:

> Kein Zweig eines Slice in `in-progress/` ändert gegenüber `main` `<Pfade>` (`git diff --name-only main...<zweig>`),
> und kein Plan dort nennt sie in §3.

**F-9, Roadmap, Zeile zu slice-794:** „slice-794 startet nach `slice-791`, nicht neben `slice-785` oder `slice-788`.“,
Grund: „Die drei ändern dieselben Dateien; der Text zum Abschalten steht in der Spezifikation.“ Die Freigabe steht schon
in slice-794 §4.

**F-10, `wave-016-fachdomaenenunabhaengiges-blf`:** „Alle zugeordneten Slices liegen in `done/` …“ und „die zugeordneten
W16-Liefergegenstände“, beide ohne Zahl.

## Negativbefunde

| Gegenstand | Ergebnis |
|---|---|
| Portliste des Reviews zu `E2E-020` gegen den Bestand in slice-799 | geprüft, ohne Befund: alle sieben zu ändernden Operationen laufen über `ObjectComponent` |
| slice-799, V6: Vorprüfung vor jedem Versuch | geprüft, ohne Befund: `ObjectTransactions` ruft `prepare` je Versuch |
| slice-800 gegen SPEC-1013 Nr. 1, Nr. 7 und Nr. 8, `DRA-CT-01` bis `DRA-CT-03` und SPEC-411 Nr. 7; Dateipfade | geprüft, ohne Befund |
| Heimat von `results` und `outcomeUnknown` | geprüft, ohne Befund: Stand am Auftrag slice-541, Lesesicht slice-656, Schreibregeln slice-802 |
| [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) und [ADR-0234](../plan/adr/0234-verlangte-vertraege-je-fachdomaene-pruefen.md), Fitness Function gegen slice-802 und slice-803 | geprüft, ohne Befund: jede Zeile hat eine Zelle |
| Kette der Welle 16 und D-2, D-3 zwischen slice-801 und slice-510 | geprüft, ohne Befund: kein Zyklus; 46 Slices in der Kette |
| Tabellen der Wellenpläne und der Roadmap | geprüft, ohne Befund: Spalten der Vorlage |
| slice-304 E6 und V3, slice-797 Q2 und Q21 | geprüft, ohne Befund |

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 1 | 4 | 5 | 0 |

**Finding-Klassen:** Entscheidung offen, Zelle nicht herstellbar, Startbedingung, Satz ohne Zelle, Mutation fehlt,
Chronik, Zahl gegen den Bestand.

## Verdikt

slice-800 und slice-802 sind richtig geplant. slice-799, slice-801, slice-803 und slice-798 sind es mit dem Wortlaut
oben. slice-799 kommt ohne Portänderung aus. Eine Entscheidung des Architects ist nicht nötig.

**Übergabe:** an den Planner (F-1 bis F-10).
