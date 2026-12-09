# Nachverifikation von Slice 283 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-283` auf `89db655d3afe8b9a8ac34ef6f8c4281e934e7ceb` sowie auf dem
gemeinsamen Stand mit `slice-273` und den integrierten Objektports,
`1fc7198b147c32166cd31e0331cc72e3d75c21f1`.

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

- `slice-283` §§1–7, Vorgänger `slice-292`, Anschlüsse `slice-286` und `slice-289`.
- Die erste unabhängige Verifikation `2026-12-09-slice-283-verifikation.md` hält Befund V-1 fest.
- `AGENTS.md`, `.claude/agents/verifier.md` und
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) ·
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- SPEC-041 b) bis g), SPEC-402 Nr. 1, 7 und 9, SPEC-087, SPEC-441 Nr. 6 und 7 und E2E-053 (SPEC-466).

## Prozessgrenze nach der ersten Gruppe

`RuleActivationProcessTest` erzeugt das PostgreSQL-Schema aus dem registrierten Typbestand.
Zwei öffentliche Paketaktivierungen ergeben einen offenen Auftrag für jeden der beiden
betroffenen Typen des ersten Stands und einen weiteren für den geänderten Typ des zweiten Stands.
Jedes Kind erhält für `EVENT_CAUSES_CLEANUP_BATCH_SIZE` dieselbe kleine Größe und läuft in einer
eigenen begrenzten JVM. Die maximale Heap-Größe je Kind ist 192 MiB und die Frist umfasst auch
einen blockierten JDBC-Aufruf.

1. Das erste Kind ruft den öffentlichen Aktivierungsport der `Basiskomposition` für genau eine
   Gruppe auf und meldet das Ergebnis atomar an den Elternprozess. Während das Kind lebt, liest
   der Elternprozess in eigener Transaktion den festgeschriebenen Cursor und zwei Aufträge des
   ersten Stands. Die beiden anderen Aktivierungsaufträge stehen unverändert.
2. Der Test beendet das blockierende erste Kind erzwungen und wartet auf seinen nicht normalen
   Exit. Der Status für den Ablauf der Kindfrist gilt als Fehler.
3. Das zweite Kind hat eine andere PID und öffnet die gleiche Datenbank mit einer neuen
   `Basiskomposition` und frischen PostgreSQL-Verbindungen. Es prüft den bereits vorhandenen
   aktiven Mandanten und startet den öffentlichen periodischen Worker. Der Pfad lädt und benutzt
   die vorhandenen Aktivierungsaufträge. Die Paketaktivierungen liegen im Vorbereitungspfad
   des Elternprozesses vor beiden Kindstarts.
4. Der Elternprozess zählt sieben persistierte Einzelfälle und vergleicht pro Kombination aus
   Aktivierungsfolge, Regelversion und Typ die genaue Objektmenge. Zusammen mit der Gesamtsumme
   unterscheidet der Vergleich eine vollständige Anlage von Doppelanlage. Die typisierte
   Paketursache stimmt in jeder Zeile. Die Liste offener Aktivierungen ist danach leer.

Die Standalone-JUnit-Suite `RuleActivationProcessTest` trägt einen bestandenen Fall. Ihr Roh-XML
nennt PID 3294628 mit Cursor `00000000-0000-0000-0000-000000000002` und zwei Aufträgen sowie
PID 3294765 mit sieben Aufträgen und leerer offener Liste. Die Wiederholung im gemeinsamen Stand
meldet denselben Cursor und dieselben Auftragszahlen mit den PIDs 3404858 und 3404957.

## DoD, Entscheidung und Integration

Der separate PostgreSQL-Fall zur Aktivierung belegt die Aufträge je betroffenem Typ. Der folgende
Stand erzeugt nur für den geänderten Typ einen Auftrag. Ein reiner Prozess-Folgestand lässt die
Auftragsmenge unverändert. Die Fehler vor dem Aktivierungs-Commit und beim Audit rollen den
Aktivierungsstand und beide Auftragsarten zurück. Die Positiv- und Rotbelege für die Cursor-Konkurrenz,
den historischen Stand und den Gruppen-Rollback bleiben in der Erstverifikation einzeln
nachvollziehbar. Der neue Prozessfall belegt die tatsächliche Wiederaufnahme der festgeschriebenen
Gruppen, der frühere Rollbackfall ergänzt den Fehler vor dem Commit und während des Audits.
Die Abgrenzung entspricht der materiellen Anlage und dem Wiederanlauf aus E2E-053. Der
PostgreSQL-Migrationsfall vergleicht den migrierten Katalog mit dem frisch aus dem neutralen
Schema erzeugten Katalog, liest den vorhandenen UUID-Auftrag und legt die Paketursache
`rules.ACTIVE` an. Die getrennte Probe hält eine gleichlautende UUID- und Paketursache
auseinander und prüft die Deduplizierung bei konkurrierender Einfügung. Beide Fälle stehen im
Roh-XML des gemeinsamen Stands.

Der fünfte unabhängige Code-Review `2026-12-09-slice-283-code-r5.md` schließt F-8 zur
Eigenfrist der Kinder. Der Integrationsreview `2026-12-09-slice-273-slice-283-integration.md`
prüft die gemeinsame Komposition. Die integrierte Modellkomposition erhält `attach(tenantId)` für
einen bestehenden Mandanten. Der Prozessnachweis gilt für die öffentliche eingebettete `Basiskomposition`.
Der Funktionskörper der Urheberbildung bleibt bei der Auslagerung aus `RulePackageCatalog`
auf dem gemeinsamen Stand gleich. `RuleActivationProcessTest` ist zwischen den geprüften Ständen
dateigleich. Die eigene Autorisierung der Referenzkomposition dokumentiert den Urhebersatz und
die Voraussetzung für `onlyBy` weiterhin anhand der tatsächlichen Personenbindung.
Die spätere historische und aktuelle Auflösung in `PackageApprovals` und `ReceivedSignature` sowie
`CAU-E2E-19` und `GOV-E2E-021` bleiben der in §3 benannte Folgepfad. Die Closure hält seinen
Risikoausgang fest.

Atomarer Schreibvorrang beim Rückschreiben des gerechneten Werts gehört zu `slice-286`.
Wirkbeginn und Abbruch der Prozesse gehören zu `slice-289`. Die neue Konfigurationsbindung
nutzt `EVENT_CAUSES_CLEANUP_BATCH_SIZE` in den Referenzkompositionen. Entwicklerdoku und
Sensorindex beschreiben die Produktbindung und den echten Neustart.

## Sensorbelege

Die drei Standalone-Exits von `make durchstich`, `make durchstich-keycloak` und
`make durchstich-ganzer-weg` auf `89db655d` lauten 0. Die XML-Suites weisen 218 PostgreSQL-Fälle,
13 Keycloak-Fälle und einen Ende-zu-Ende-Fall aus. Alle Suites melden null Fehler, Fehlschläge und
ausgelassene Fälle. Ältere Unit-JUnit-Dateien in derselben Belegkopie wurden bei der Zählung
ausgeschlossen. Die Exitdateien und XML-Suites des kombinierten Stands umfassen auch die zusätzlichen
Produktpfade der Audit-Prüfung und Objektports.

Auf `1fc7198b` enden die drei Durchstiche jeweils mit Exit 0. Die XML-Suites belegen 235
PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Fall über den ganzen Weg, jeweils ohne Fehler,
Fehlschläge oder ausgelassene Fälle. Für `make gates` stimmen der aufgezeichnete Start- und
Abschluss-Hash mit `1fc7198b` überein. Das Vollgate endet mit Exit 0, 556 bestandenen
Vertragsfällen sowie null tatsächlichen Architektur- und SOLID-Befunden. Der Lauf erzeugt
42 Stempeländerungen. `cb969148` enthält ausschließlich diese Änderungen.

## Verdikt

Die technischen Lieferpunkte sind auf `1fc7198b` belegt. V-1 ist geschlossen. Die Closure
verankert Review und Nachverifikation, vermerkt die Ausgänge für §6 und schreibt das
Beobachtungs-Register fort. Die Wellen-Closure prüft die Bezüge zwischen Anker, Folge-Slice und
Register.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
