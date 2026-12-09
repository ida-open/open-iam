# Verifikation von Slice 244 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `cdb2539007ac522894d4044a31b4155c3077c595`. Vergleichsbasis `3ad5f48a5`.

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

## Verträge und Plan

Slice 244 §1 bis §7, R-31b, `SPEC-005` Nr. 3 und 5, `SPEC-462` Nr. 2, `SPEC-457` Nr. 3 und `SPEC-465` Nr. 4.
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0021](../plan/adr/0021-workflow-engine.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

## Lieferpunkte und Belege

1. Die Reader-Gegenproben prüfen fehlende und ausdrücklich angegebene `typeId` mit festem Typ `identity`,
   den falschen Typ, `relationTypeId`, `change` sowie den fehlenden eingebundenen Erzeuger. Der Checker bindet
   die geladene `DECIDE`-Definition an die registrierte Identität und weist die Verwendung ohne Erzeuger ab.
   Die Prüfung einer fehlenden Typangabe bei `ObjectChanged.v2` bleibt separat erhalten.

Die Katalogproben unterscheiden die drei maßgeblichen Übergänge. Bei gebundenem Prozesskern ohne Erzeuger
wird die Übergabe abgewiesen. Ohne Prozesskern wird der strukturell gültige Entwurf gespeichert und beim Versuch
seiner Aktivierung ohne aktiven Stand mit `PROCESS_DEFINITION_INVALID` abgewiesen. Ein strukturell angenommener
Entwurf scheitert auch bei späterer Aktivierung mit einem gebundenen Kern ohne Erzeuger. Fehlercode, Audit und
aktive Stände sind Teil der Orakel.

**Altbestand.** Die Zwischenprüfung an `6bc288e83` fand eine Blockade durch aktive Stände anderer Pakete, die
bereits Prozessdefinitionen enthalten. Der Fix prüft die Prozesskernbindung bei der Aktivierung des Zielstands.
Die Altstandsprobe baut über den Katalog einen alten aktiven `ObjectChanged.v2`-Stand auf, verbindet denselben
Bestand mit der prozesslosen Variante und aktiviert ein Paket mit unabhängigem Zielattribut. Die Aktivierung
eines Pakets mit demselben Schreibschlüssel wie im Altbestand scheitert. Nur diese beiden unabhängigen aktiven
Stände bleiben im Bestand. Der Altstandsgraph bleibt für Kollisionsprüfungen wirksam.

2. Die PostgreSQL-Probe aktiviert ein signiertes Regelpaket, erzeugt aus der echten Rollenzuweisung eine Outbox-Zeile
   und liest die Instanz aus `blf_process_instance`. Das Orakel vergleicht Paketkennung, Version, Digest,
   Subjekt, Ereigniskennung und `COMPLETED`. Das Ereignis verwendet eine andere Aggregatkennung als die Identität.
   Ein Wiederholungsaufruf mit der wieder gelesenen Outbox-Zeile lässt diese eine Instanz bestehen. Eine weitere
   Rollenzuweisung nach Aktivierung eines Paketstands ohne die Definition erzeugt ein weiteres Ereignis. Die
   Datenbank enthält weiterhin nur die erste Beobachterinstanz.

Der unabhängige XML-Abgleich der Gegenmutation `entry.key` statt `payload.identityId` ergibt auf JDK 21 und 25
je denselben erwarteten Fehlschlag. Das Orakel erwartet das Subjekt `…b1`, die Mutation wählt `…b2`, die
Routing-Kennung. Auch die Probe zur zwingenden Payload-Angabe wird rot. `make test` endet im Mutationsklon
mit Exit 2. Die Testquellen im Mutationsstand stimmen mit `78a891e33` und `cdb253900` bytegleich überein.

Die Replay-Gegenmutation auf `cdb253900` entfernte die Startprüfung auf eine vorhandene Instanz in
`ProcessKernel.start`. Der PostgreSQL-Durchstich wurde im Scratch auf `ProzessTest` begrenzt und endete mit Exit 2.
Von 14 Fällen waren der neue Rollenzuweisungsfall und der vorhandene Wiederholungsfall rot. In beiden meldet
das XML beim erneuten Start `RecordViolation: blf_process_instance: primary_key`.

Die Gegenmutation zur Fremdtypabweisung auf `cdb253900` löste allein die Ablehnung eines fremden Typs im Reader.
Die XML-Suites auf JDK 21 und 25 dokumentieren je zwei falsche Annahmen mit und ohne gebundenen Kern.
Die erwartete `PackageFormatException` blieb bei der unzulässigen Typangabe aus. Der vollständige Lauf und die
auf die Reader-JDK-Matrix begrenzte Wiederholung endeten mit Exit 2.
Die getrennte Mutation der Reader-Erzeugerbindung ließ den Guard für den gebundenen Kern aus. Im Scratch
beschränkte sich `make test` auf die Reader-JDK-Matrix. Exit 2, auf beiden JDKs je ein Fehlschlag.
Bei fehlendem Erzeuger blieb die erwartete `PackageFormatException` aus. Die Zielstelle in der Suite
ist der Fall `assertInvalidTrigger` zur nicht gebundenen Ereignisart.

Die Lieferpunkte decken die in Slice 071 benannte Lücke der Instanzanlage. Sonstige Ereignisse, weitere Filter,
`schemaVersion`, `validTo?` und der Start über Messaging bleiben den im Plan bezeichneten Trägern zugeordnet.

## Sensorbelege

- Im unabhängigen Prüfklon war `make docs-check` auf `cdb253900` grün mit null Befunden.
- `make port-signaturen-check` war im unabhängigen Prüfklon auf `78a891e33` grün. Die Port-Signaturdatei ist
  im Diff zum Zwischenstand unverändert.
- Der Vorläufer `b80fef9af` bestand den PostgreSQL-Durchstich mit 204 Fällen und ohne Fehler, Fehlschläge oder
  ausgelassene Tests. Der gezielte neue Fall zur Instanzanlage steht im XML von `ProzessTest`. Dieser frühe Lauf
  belegt den produktiven Startfall am Vorläufer. Die Pflichtläufe für den verifizierten Stand folgen separat.
- Auf `cdb253900` endeten `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` jeweils
  mit Exit 0. Die XML-Suites enthalten 204, 13 und einen Test ohne Fehlschläge, Fehler oder ausgelassene Tests.
  Der neue Fall zur Instanzanlage steht erfolgreich im XML von `ProzessTest`.
- Das Katalog-XML des Fixpunktlaufs enthält je JDK zehn Tests ohne Fehler. Enthalten sind die Gegenproben
  zur Stufentrennung und zum Altstandsgraph.
- `make gates` endete auf `cdb253900` mit Exit 0. Die Vertragsprüfung meldete 556 PASS und null FAIL.
  Architektur und SOLID meldeten null Befunde. Die Stempelprobe meldete 254 erwartete Ergebnisse und keine
  Abweichung. Der Lauf beobachtete alle 44 Prüfeinheiten selbst.
- Die Exitdateien und Rohprotokolle der Umgebung liegen im Fixpunkt-Unterordner `cdb253900` des Smoke-Klons.
  Das Vollgate ist durch `slice-244-gates.commit`, `slice-244-gates.exit` und `slice-244-gates.log` belegt.

## Verdikt

Die technische DoD für Slice 244 ist auf `cdb253900` erfüllt. Phasentrennung, Altstandsgraph, Instanzanlage und
Definitionsauswahl sind durch die Tests und Gegenmutationen bestätigt. Die getrennten Review-Berichte tragen
ihren eigenen Prüfstand. Die Closure-Notiz, Registerentscheidung, Risikoausgänge und Paarungen liegen beim Planner.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
