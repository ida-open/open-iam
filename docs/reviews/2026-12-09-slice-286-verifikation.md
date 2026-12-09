# Verifikation zu slice-286 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-286`, Produktstand `94512f2a224a635bc5afea61ba0891f21884a7cd`.
Der gemeinsame Prüfstand `1718e0739400e91b885274c8e829841fe1a0e0d9` integriert
`slice-285` und `slice-293`. Gegenüber der Basis der Rotprobe ändern sich die
Prüfstempel und die Methodengrenzen eines Löschtests. Der Vergleich von
`84c8ae2a` zu `1718e073` enthält keine Änderung an den geprüften Produktionspfaden.

**Skill:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-286`, Vorgänger für Anlage und Verwerfen in
  `slice-283` und `slice-174`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-004 j), SPEC-027, SPEC-386, SPEC-441 Nr. 6 h), E2E-053 und PERS-CT-25.
- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- Unabhängige Code-Reviews bis R3 sowie Nachzüge R4 und R5. Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Vorrang und erfolgreicher Abschluss | Der Worker liest den gepinnten Paketstand aus der geprüften Quittung. Aktiver Stand, Objektversion und Lease begrenzen die Fortschreibung. Unter der Objektsperre prüft er den Marker erneut. Werte, Marker, Abschluss und Urheberbereinigung hängen am selben Commit. |
| Konkurrenz | Im produktiven PostgreSQL-Basispfad wartet der ältere Auftrag nach der Vorbereitung. Der neuere bestätigt den gleichen Wert und speichert die höhere Folge. Objektversion und Ereignisse bleiben gleich. Der ältere Auftrag schließt ohne Schreibwirkung und bereinigt seine offenen Einträge. |
| Ausstehende Berechnung | Solange der Nachfolger `IN_PROGRESS` ist, schreibt der ältere Auftrag `preferred` mit eigener Folge und schließt ab. Der Nachfolger ist weiterhin eingetragen und schreibt beim anschließenden Abschluss die höhere Folge. |
| Entfallene Regel | Das alte Paket enthält die Regel für `former`. Der aktive Stand führt das Attribut nicht mehr. Deshalb bleibt der Wert `keep` erhalten und der Marker für `former` fehlt. |
| Fehlender gepinnter Stand | Die PostgreSQL-Probe mit unbekannter Paketversion 9 beobachtet `RETRY` und `PENDING` bei unverändertem Objekt, Ereignisbestand, Markerbestand und offenen Urhebern. Der anschließend ausgeführte Auftrag mit Quittung schließt ab. Der Codezweig der Vorbereitung liefert `RULE_SNAPSHOT_UNAVAILABLE`. Der Worker gibt in diesem Fall den Wiederholungsstatus aus. |
| Atomarer Port und Rollback | Der Port verwirft bei höherem Marker alle vorgeschlagenen Attribute. Die PostgreSQL-Probe liest nach abgefangenem Konflikt noch in derselben Transaktion. Ersetzte Lease, erzwungenes Abschluss-CAS und abgewiesenes Audit lassen Objektversion, offene Urheber, Marker und Rechtezähler unverändert. |
| Löschung | Das PostgreSQL-Orakel prüft, dass ein überholter Löschstand Marker erhält und ein erfolgreicher Löschvorgang sie entfernt. Die Komposition mit Registry tilgt Marker im selben Löschpfad. |
| Upgrade und Startfreigabe | Vier Altbestandstabellen sind gegen Schreiber gesperrt. Offene Altaufträge, noch erreichbare Aktivierungscursor und mehrdeutige Quittungen führen vor dem DDL zum Abbruch. Die Vorrangprüfung läuft auch bei vorhandener Zieltabelle. Die Proben beobachten Werte, Aufträge, offene Urheber und Cursor nach Abweisung. |
| Neutraler Aufbau und Bediengrenze | Der PostgreSQL-Adapter liefert die neutrale Ein-Tabellen-Ergänzung. Das gepinnte d-migrate 1.18.0 erzeugt PostgreSQL-DDL. Die Betriebsanleitung bindet den Start neuer Worker an einen erfolgreichen Upgrade-Commit bei altem Schreibstopp. Bei unbestätigtem Commit führt der Wiederanlauf über eine getrennte Wiederherstellung. |

Die Zuordnung der Aufträge zu Aktivierungen und das manuelle Verwerfen folgen den Verträgen
der Vorgänger. Auftragsdoku und Adapteranleitung nennen die Auswirkungen auf Abschluss,
Objektversion und Referenzen. [Aufträge](../user/auftraege-und-warteschlangen.md),
[Adaptervertrag](../user/eigenen-adapter-schreiben.md).

Die Startfreigabe liegt beim Betreiber. Der reguläre Anwendungsstart liest keine separate
Upgrade-Quittung. Die PostgreSQL-Probe erzeugt das DDL mit d-migrate und ruft denselben
Installer auf wie der dokumentierte Make-Einstieg. Die Verbindung des Bedienbefehls mit der
JDBC-Adresse ist statisch geprüft. [Upgrade-Anleitung](../referenzanwendung/registry-text-upgrade.md).

## Nachweisgrenze der Welle

Alle vier Rückschreibfälle aus der Slice-DoD sind im PostgreSQL-Basispfad belegt. Die Vorrangfälle
verwenden zwei Replikate der Basiskomposition und legen ihre Aufgaben über den produktiven
Auftragsspeicher an. `slice-283` belegt Auftragsanlage und Prozessneustart separat. SPEC-085 führt
E2E-053 mit dem Laufumfang „beide“. Für diesen Paritätsbeleg braucht die Welle verlinkte Läufe
derselben Fixture in Basis- und weiterer Referenzkomposition mit Aufgaben aus der
Aktivierung. Das Orakel vergleicht Objektwerte, Regelstände, Auftragsstatus und die verbliebenen
offenen Einträge. Die Welle führt diesen ausstehenden Beleg unter Meilenstein M4.
[LH-FA-11](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen).

## Laufbelege

- Der PostgreSQL-Durchstich für `94512f2a` liefert Exit 0. Die Rohberichte enthalten 242
  Fälle ohne Fehlschläge, Fehler oder Auslassungen. Darunter sind fünf Upgradefälle, beide
  Vorrangfälle und der Modellfall für Lease, Audit und Abschluss-CAS.
- `make gates` liefert auf `94512f2a` Exit 0, 556 bestandene Vertragsfälle und null
  SOLID-Befunde. HEAD und Arbeitsbaum-Hash stimmen mit dem Gate-Beleg überein. Nach dem
  Lauf enthält der Arbeitsbaum ausschließlich erzeugte Prüfstempel.
- `make durchstich` meldet auf `1718e073` Exit 0. Die Rohberichte enthalten 247
  bestandene Fälle ohne Fehlschläge, Fehler und Auslassungen. Vorrang, Upgrade, Modellrollback
  und der gemeinsame Löschpfad sind belegt.
- `make durchstich-keycloak` belegt 13 und `make durchstich-ganzer-weg` einen bestandenen
  Fall auf `1718e073`. Beide Prozesse liefern Exit 0. Die Rohberichte enthalten keine
  Fehlschläge, Fehler oder Auslassungen.
- `make gates` liefert auf `1718e073` Exit 0, 556 bestandene Vertragsfälle und null
  SOLID-Befunde. HEAD und Arbeitsbaum-Hash stimmen mit dem Gate-Beleg überein. Das Gate
  erzeugte 43 Prüfstempel, die `94851a15` übernimmt. Der OOM-Kill-Zähler blieb über
  das Vollgate und die drei Durchstiche unverändert.

## Gezielte Gegenprobe

Die isolierte Prüfkopie verwendet `make -j1 durchstich` mit einem Filter für drei PostgreSQL-Fälle.
Die drei Änderungen betreffen den Gleichwert, den gemeinsamen Konfliktvorbehalt des Ports
und den Guard für offene Aufträge. Die Prüffälle behalten ihre fachlichen Erwartungen.

| Fall | Beabsichtigte Änderung | Erwarteter Befund |
|---|---|---|
| Gleichwert mit pausiertem Altauftrag | Marker nur bei geändertem Objektwert schreiben | Der neuere Auftrag meldet `COMPLETED`. Das Marker-Orakel erwartet `{preferred=2}` und liest `{}`. |
| Älterer Auftrag, Portkonflikt | Gemeinsamen Vorbehalt der vorgeschlagenen Attributmenge entfernen | Die abgefangene Port-Ablehnung hinterlässt zusätzlich `former=1`. Das erwartete Ergebnis enthält nur `preferred=2`. |
| Vorinstallierte Zieltabelle | Guard für offene Aufträge auslassen | Die erste Diagnose benennt nur die Aktivierungsgruppe. Der Test erwartet die Kennung des offenen Auftrags. |

Der Gegenlauf auf `84c8ae2a1463bceb01cf06a1d95bf4f6ae5f7fdc` liefert Exit 2.
Die beiden XML-Berichte enthalten genau drei ausgeführte Fälle, drei Assertion-Fehler
und keine Auslassung. Der Gleichwert-Fall liest `{}`, der Portfall liest
`{former=1, preferred=2}` und der Upgrade-Fall meldet die Aktivierungsgruppe
`priority-rules#1/priority_object`. Damit wird jeder der erwarteten Unterschiede
beobachtet. Der Hash des Prüfdiffs ist
`836337e29ac5050f6b375d8e7db6e98bff76f779cbe8e1b1b524746066f50a3a`.

## Verdikt

Die technischen Lieferpunkte von `slice-286` sind bestätigt. Die produktive Basiskomposition
belegt alle vier fachlichen Orakel. Der gemeinsame Stand besteht die drei Durchstiche und
das Vollgate. Die Gegenprobe zeigt die Wirkung der drei geprüften Sicherungen. Die
formale Closure verankert Review, Verifikation und Risikoausgang des Gleichwertfalls.
Der vollständige Vergleich beider Referenzkompositionen bleibt Nachweisbedarf für M4.
