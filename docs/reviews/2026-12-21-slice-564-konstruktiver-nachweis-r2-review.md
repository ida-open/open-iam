# Review-Report: slice-564, konstruktiver Quellen- und Wirkungsnachweis R2 — 2026-12-21

**Review-Art:** Design und Plan, Machbarkeitsprüfung.

**Gegenstand:** `564-konstruktiver-nachweis-r2.md`, einschließlich der konkreten Präzisierungen,
Prüfstand `84d58336f`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-564 §§2 und 5, V-1 des ursprünglichen Verifikationsberichts, Testkanten-Verifikation, frühere
  unabhängige Machbarkeitsentscheidungen. Die vom Operator bestätigte Nachweisregel bleibt vollständig.
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 3, 6 und 7 samt Fitness Function,
  [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) und die angenommene Entscheidung zur
  Bindung eines Moduls bis zum letzten Schreiben auf Zweig `adr-0137` (`367d32777`) für den späteren Stand.
- [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).
- SPEC-125, SPEC-256, SPEC-301, SPEC-341 Nr. 1 i), SPEC-428, SPEC-441, SPEC-446, SPEC-470,
  SPEC-542 Anm. 10. AGENTS.md §§3.1, 3.5 und 3.6, `harness/conventions.md` §Kritikalität,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen,
  `v7.0.0` · `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.

---

## Prüfergebnis zum vorhandenen Unterbau

Die neue Konstruktion hat eine kleine, präzise lokale mathematische Grundlage. Der Nachweis der vollständigen
Menge folgt aus Teilmengenbeziehung und gleicher Kardinalität, wenn beide Beobachtungen denselben stabilen
Bestand betreffen. Der vorhandene Schlüsselvertrag (SPEC-446 Nr. 3 d)) sperrt auch einen fehlenden Datensatz
bis Ende der Transaktion. Der Geltungsraum `INSTALLATION` ist allein noch keine exklusive Sperre.
Eine gesonderte gemeinsam verwendete Verzeichnissperre ist daher als zusätzliche Vertragszusage sachgerecht.

Die vorhandenen `ContractViolationTest`-XMLs für `test` und `testJdk25` melden jeweils 684 bestandene Fälle,
null Fehler und null übersprungene Fälle. Die gewöhnlichen Paging-/Zähl-Sensitivitätsfälle zu `PERS-CT-10`
sind darin enthalten. Der Testträger prüft die generische Portsemantik an einer Mandantentabelle.
`PERS-CT-18`, `RecordStoreScope.checkInstallation()`, beobachtet separate echte Installationsdatensätze und
prüft installationsweites `find` und `count` mit derselben Abfrage sowie Sicht über Geltungsräume.
`PERS-CT-09`, `PERS-CT-14` und `PERS-CT-01`/`PERS-CT-28` tragen die zugehörigen Schlüssel-, Wert- und
Transaktionsverträge. Die Produktquellen seit dem Schlussgate auf `09f8d217a` sind unverändert.
Der neue verbindliche installationsweite Sperr-/Snapshot- und Lesereihenfolgevertrag muss konkret am neuen
Autoritätseingang hinzukommen; die bestehenden generischen Belege können als solche verwendet werden.

Der JDK-Compiler ist gepinnt. `JavacTask` und die öffentliche Tree-/Compiler-API ermöglichen eine begrenzte
mechanische Prüfung tatsächlich attribuierter Java-Quellformen und Symbolbindungen. `java-library` und der
bestehende `javac`-Aufruf in `coverage-fixtures.sh` bestätigen einen realen Werkzeugausgangspunkt.
Ein solcher begrenzter Sensor ist technisch machbar. Er muss die zum Beweis gehörende konkrete vollständige
Grammatik, die wirklichen Gradle-Eingänge sowie die tatsächlich gebauten API-/Erzeugerformen prüfen.
Verifizierte unveränderliche kanonische Werte, defensive Kopie, geschlossene Ergebniskonstruktion und die exakt
freigegebenen Standardbibliotheksoperationen tragen das lokale Mengenlemma. Für diese neue technische Regel
ist ein unabhängiger neutraler kausaler Sensor-Fitness-Beleg konkret vorsehbar. Eine zusätzliche universelle
JVM-/SQL-Verifikationswerkzeugkette ist dafür nicht nötig.

## Befunde zu R2


**F-1 · MEDIUM · SPEC-441 Nr. 2 / SPEC-446 Nr. 3 · Lebensdauer der Lesebestätigung mehrdeutig.**

R2 §2 nennt den „Erfolg des UnitOfWork-Rücklaufs“ als Voraussetzung der Lesebestätigung. Zugleich fordert
§10 den aktiven transaktionsgebundenen Nachweis bei der tatsächlichen Wirkung. Der bestätigte Rücklauf
beendet die Sperre. Ein unter derselben aktiven Transaktion verwendeter vorläufiger Lese-/Bindungswert und
der nach bestätigtem Commit gültige Registrierungs- oder Diagnosewert brauchen unterschiedliche Gültigkeitsformen.
Verifizierbar: ja, reale Transaktions-/Lifecycle-Verträge und neue lokale Formregel.

**F-2 · LOW · SPEC-428 Nr. 8 b) · Aufzählung erzeugter Tabellenarten unvollständig.**

R2 §10 bezeichnet T als Vereinigung der Ressourcentabellen und „Objekt-/Relations-/Versions-/Historientabellen“.
`SnapshotSchemaTables.derive` erzeugt auch Pseudonym-Formentabellen. Die geschlossene Definition muss alle
Ausgaben der tatsächlichen Ableitung umfassen. Verifizierbar: ja, Schemaableitungs-/Generatorfälle.

**F-3 · MEDIUM · SPEC-341 Nr. 1 i) · Zeitpunkt und Quelle der Sollprojektion mehrdeutig.**

R2 §10 nennt die an den erfolgreichen Bindungswert gekoppelte Projektion `requiredPorts()`. Die verpflichtende
Sollmenge muss bereits aus der tatsächlich aktiven unveränderlichen Verpflichtungsstruktur vor Auflösung der
Instanzen stammen. Eine allein aus vorhandenen Instanzen abgeleitete Namensmenge verlöre die noch ungebundene
Verpflichtung. Verifizierbar: ja, exakte finite Solltabellen-/Projektionsregel und reale Startverträge.

## Bewertung der sechs konstruktiven Zusagen

| Nr. | Prüfbarkeit unter dem neuen stärkeren Produktvertrag |
|---|---|
| 1 | Tatsächliche vollständige Registry-Quelle, unverwechselbarer Bindungswert und exakte Differenz. |
| 2 | Kompositionsgebundener Registrierungsnachweis nach Commit und verpflichtender Startempfänger. |
| 3 | Exakte lokale Mengenregel mit einzigem Erzeuger der vollständigen Löschlauf-Bindung. |
| 4 | Vollständiger stabiler Lesebestand, disjunkte Fehlerart und ausschließliche Erfolgsfabrik. |
| 5 | Verbindliches vollständiges aktuelles Layout, reale vollständige Lesefakten und geschlossene Leerheitsregel. |
| 6 | Vollständige finite normative Portvarianten, gebundene Sollpflichten und verpflichtender Startvertrag. |

Die mechanische Regel für jeden Erzeuger muss die tatsächlichen produktiven Eingänge und Empfänger erfassen.
Die disjunkte Ergebniskonstruktion, korrekte Mengenregel und verbindliche Erzeuger-/Empfängerkante lassen die
jeweilige Fehlerklasse konstruktiv ausschließen, sofern die realen Store-, Layout- und Kompositionsverträge
vollständig belegt sind. Die zusätzlichen lokalen Struktur-Fixtures müssen genau die jeweils neu formulierte
Regel durchsetzen. Der echte Adapter-/Port-/Wirkungsbeleg bleibt Bestandteil der vollständigen Prüfung.

## Negativbefunde

- **Store-Sperre.** Der gesonderte installationsweite Schlüssel und der ausschließlich dafür gebundene
  Manifest-Store sind eine konkrete, implementierbare technische Zusage. Der aktuelle PostgreSQL-RecordStore
  bindet zulässige Ressourcentabellen bereits explizit, das Memory-Double verwendet Deklarationen. Der
  reservierte Manifest-Zugang muss durch beide tatsächlichen Speicherverträge geschützt sein. Die feste
  Query, erfolgreiche Lesung, Cursorfortschritt, Eindeutigkeit und Kardinalität sind vorgesehen. Die spätere
  Wirkung erwirbt die Verzeichnissperre in ihrer eigenen passenden Transaktion nach den bereits vorgeschriebenen
  vorgelagerten Sperren; kein inverser Mandantenpfad und keine externe Archivabfrage innerhalb derselben Tx.
- **Kompositionsquelle.** R2 unterscheidet den dauerhaft gespeicherten Bestand R von der tatsächlichen aktuellen
  Komposition C und den beiden Varianten B für Replay und Mandantenlöschlauf. Der verbindliche Startnachweis
  umfasst die tatsächlichen vorhandenen `Basiskomposition.init`, `IdentityArchiveStartup.initialize`,
  `BlfModelComposition.initialize` und `attach` samt publizierten Driving Ports, Workern und Consumern.
  Die Registrierung enthält auch leere Module. Der neue Vertrag muss die tatsächliche Writer-Phase binden.
- **Layout.** Die neue Regel knüpft die Eigentümermenge an die tatsächliche Schemaableitung und die logische
  Speicherentsprechung. Jede erforderliche Tabellenbeobachtung trägt ihre tatsächliche Identität und
  Transaktion. Erst vollständige Domain und durchgehend lesbare Leerheit ermöglichen den Erfolg. Die
  aktuelle Layoutzusage wird von der zukünftigen Herkunfts-/Altbestands- und Laufzeitbindung auf Zweig
  `adr-0137` (`367d32777`) abgegrenzt. Der Umfang dieser Folgeentscheidung wird nicht vorweggenommen.
- **Ports.** Die endliche Tabelle des in 564 geltenden Normteils umfasst vier, zwei, eine und acht
  Bedingungenkombinationen der vier IAM-Teilnehmer. Insgesamt 15 unabhängige symbolische Sollvarianten.
  Die realen unterstützten Kompositionen, vorgeschriebenen gewöhnlichen Startfälle und die künftig zu
  prüfende tatsächliche Projektions-/Auswahlregel ergänzen diese vollständige finite Prüfung. Die
  Einschränkungsprotokoll-Portzeilen bleiben bei ihrem geltenden Umfang.
- **Toolchain und Abnahme.** Die bestehende Werkzeugsituation enthält keinen technischen Hinderungsgrund
  für die begrenzte neue AST-/Symbolprüfung der tatsächlichen Java-Kernfunktionen. Der neue Sensor und seine
  negativen neutralen Struktur-Fixtures, echte Adapter-/Vertrags- und Kompositionsläufe müssen erst gebaut
  und beobachtet werden. Die geltenden kausalen Baseline-Regeln bleiben Maßstab. Eine stärkere neue konkrete
  Spec/ADR-Fitness darf die alten ausdrücklichen Bedingungen erst nach nachgewiesener höherwertiger
  Produktinvariante und gemeinsam geprüftem Normabgleich ablösen. Keine Änderung der Baseline-Regeln.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lebensdauer der Lesebestätigung mehrdeutig · Aufzählung erzeugter Tabellenarten
unvollständig · Zeitpunkt und Quelle der Sollprojektion mehrdeutig

## Verdikt

R2 beschreibt nach den konkret benannten Präzisierungen einen grundsätzlich vollständig ausführbaren technischen
Bau- und Prüfweg für die sechs Zusagen. Die Machbarkeit der lokalen mechanischen Formprüfung und der realen
Port-/Kompositionsbindung ist bestätigt. Die drei Befunde betreffen konkrete, begrenzte Vertragspräzisierungen;
es wurde kein weiterer tatsächlicher technischer Machbarkeitsblocker gefunden. Die genaue stärkere Norm und
zugehörige Prüfnorm müssen gemeinsam reviewt und vom Operator freigegeben werden. Ein bereits ausgeführter
vollständiger Kausalbeleg oder erfüllte Closure wird daraus nicht abgeleitet. V-1 bleibt bis zu den tatsächlichen
Nachweisen und der normgerechten Annahme der im Produkt nachweislich stärkeren Zusagen offen.

Keine Produktänderung, neue Testausführung oder Repositoryänderung im Review.
