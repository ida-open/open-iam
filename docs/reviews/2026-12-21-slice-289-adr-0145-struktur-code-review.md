# Review-Report: slice-289 — Struktur- und Testträger — 2026-12-21

**Review-Art:** Ergänzung desselben unabhängigen Code-Reviews gegen Plan, Spezifikation und Konventionen.

**Gegenstand:** `a95a8755b8dc4a46218e82732e5daaacc5ae6ed0` einschließlich des vorherigen Produktstands
`e09d3d123` und der zugeordneten eingefrorenen Quell-/JVM-Berichte beider JDKs.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3 und [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).
- SPEC-005 Nr. 7, SPEC-440 Nr. 6 g), SPEC-441 Nr. 3 a) (2), SPEC-082, SPEC-282 Nr. 4, SPEC-446 Nr. 3 i),
  SPEC-301 Nr. 5 b), SPEC-401 Nr. 4 f), SPEC-386 Nr. 6.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), AGENTS.md §§3–6.
- Produktzwischenreview zu `e09d3d123`. Die weitere Prüfung umfasst die tatsächlichen Quellen, die Hauptartefakt- und
  Quellformberichte sowie die Implementer-Laufprotokolle aus dem eingefrorenen Stand. Keine eigenen Testläufe.

---

## Findings

F-1 und F-2 aus dem früheren Produktabgleich sind in `a95a8755b` behoben. Die folgenden technischen Befunde sind
Ergebnisse der Prüfung des neu hinzugekommenen Sensors und seiner tatsächlichen Ausgabe.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-3 | MEDIUM | Die getrennt geschuldete legitime Modulressourcen-/Mandantenlöschkante ist im geschlossenen Körper- und Wirkungsinventar noch nicht vollständig als tatsächliche Bindung aufgenommen. | SPEC-082, SPEC-005 Nr. 7 e), SPEC-446 Nr. 3 i), SPEC-301 Nr. 5 b) | `JvmProofPolicy`, `AuthorityRules` und `Basiskomposition.moduleRecords` | ja — tatsächlicher Strukturbericht des regulären Löschpfads | Unvollständige tatsächliche Wirkungskette im Strukturorakel |
| F-4 | MEDIUM | In der tatsächlichen normalisierten JVM-Ausgabe fehlen die vollständigen Switch-Verzweigungszuordnungen und der unmittelbare Zusammenhang von dynamischem Aufruf und aufgelöster Bootstrap-Bindung. | SPEC-082 | `JvmClassParser`, `JvmShapes`, `jvm-bodies.txt` | ja — vollständiger Strukturbericht und reguläre neutrale Mehrzweig-/Lambdaform | Verkürzte Instruktionsform im Strukturorakel |
| F-5 | MEDIUM | Der Reader erfasst die lokale Abbruchrelation als Aufruf, die vollständige konkrete Quell-/Ergebnisbrücke bleibt außerhalb des gesicherten Körperkreises. Die tatsächlichen UnitOfWork-Klammern und der Lease-Leseanker fehlen ebenfalls in diesem Kreis. | SPEC-005 Nr. 7 a), d), g), SPEC-082 | `JvmProofPolicy`, `RulePackageReader.content`, `RulePackageCatalog.transaction`, `ProcessKernel.retrying` und Lease-Leseweg | ja — gebaute Körperberichte der konkreten Methoden | Unvollständige tatsächliche Wirkungskette im Strukturorakel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Reentry-Orakel | Der neutrale Vertragsfall verwendet `LockSubject`: Die reguläre Gegenanforderung einer zweiten Transaktion beobachtet den gehaltenen Modus nach dem erneuten SHARED-Erwerb, einschließlich zuvor exklusiver und erhöhender Bindung. Der tatsächliche Zahlenstand wird zusätzlich bestätigt. |
| F-2 · Endliche lokale Relationen | Die Teilnahme-Tabelle prüft nun jede Kombination der leeren/nichtleeren Definitions- und Abbruchlisten mit und ohne Teilnahmewert. Das Markierungsorakel hält zwei unterschiedliche neue Kennungen, ein Duplikat und die erhaltene alte Festlegung als vollständige erwartete Zuordnung. |
| Produktergänzung | Die Teilnahmeentscheidung verwendet dieselbe reine Relation und erhält Fehlercode und Feldpfad. Prozessaktivierung konsumiert die tatsächlich gebundenen Deklarationen. Handlermethoden projizieren Tx und Instanz aus Continue; die Versandübergaben prüfen ihre tatsächliche Auftragsart. Keine neue fachliche Produktabweichung festgestellt. |
| Quellbindung | `SourceShapes` liest mit `JavacTask.parse/analyze` die drei tatsächlichen Java-Hauptquellen und aufgelöste Symbolsätze; die Gradle-Aufgabe liefert die wirklichen Main-Quellen, Klassenverzeichnisse und Übersetzungspfade. |
| Hauptartefakte | Die Modulmenge wird auf Vollständigkeit geprüft, je Klasse ist die tatsächliche Lektüre bestätigt. Die Ortsregeln begrenzen konkret die tatsächlich gebauten Prozess-RecordStore- und Handler-Senken. Synthetische Klassen und MethodHandles werden aufgenommen. Die offenen Einzelheiten halten F-3 bis F-5. |
| Tatsächliche Formberichte | Je JDK 2531 tatsächliche Formeinträge stimmen mit gemeinsamer und jeweiliger JDK-Sollform überein. JVM-Körperberichte sind bytegleich; der einzige Java-Unit-Unterschied betrifft die Prettyprint-Darstellung von Apostrophen im SQL-String. Beide direkten Ortsberichte sind leer. |
| Neutrale technische Formen | Die acht erwarteten Befunde an den separaten tatsächlich kompilierten Farbsammlungsformen liegen für beide JDKs identisch vor. Sie beziehen sich auf lokale Mengenbeziehung, Kontextdeskriptor, Schreibziel, Aufrufzahl, Fabrikbesitzer, Feldform und konkreten neutralen Wirkungsort. |
| Restore und Ereigniseingang | Der PG-Träger liest die vollständige relevante Zeilenprojektion des vorigen tatsächlichen Bestands und der Template-Kopie einschließlich Katalog, Prozess, Ledger, Outbox, Empfang, Mandant und Audit. Die neue Runtime setzt die gebundene Instanz fort und beobachtet die tatsächliche Neuaktivierung. Der gekoppelte Broker-Modultest beobachtet Rights-Erwerb, Trace-Lesung und erneuten Rights-Erwerb derselben Tx; der vorhandene Referenz-Broker-Durchstich führt den regulären gebundenen Eingang. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unvollständige tatsächliche Wirkungskette im Strukturorakel ·
Verkürzte Instruktionsform im Strukturorakel.

## Verdikt

Die bisherige rein fachliche Produktprüfung hat keine neuen Produktfehler ergeben. F-1 und F-2 sind statisch behoben.
Die konkret benannten F-3 bis F-5 betreffen die Vollständigkeit der freigegebenen konstruktiven Prüfform. Der
Implementer hat die Befunde erhalten und ergänzt diese vorhandenen lokalen Körperregeln im selben Slice.
Die gezielte Nachschau folgt auf dem stabilen korrigierten Stand. Die unabhängige DoD-Verifikation einschließlich
regulärer Port-/PG-/E2E-Läufe und tatsächlicher Gleich- oder Höherwertigkeit bleibt gesondert.
