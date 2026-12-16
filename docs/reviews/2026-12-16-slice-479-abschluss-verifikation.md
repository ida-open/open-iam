# Verifikation zu Slice 479 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 479 mit Anspruchsbasis `008725842e3f5cb48d9893ba4ac4c318bf771839`,
Quellstand `80e3a5ee5681f96a5cc4be15e79a09202ba32e96`
und technischem Lieferstand `9c861607efda025cecf116d900576ddcee0a3756`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 479 §1–3 und §5–7, [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
  Happy und Negative sowie [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [SPEC-256](../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) und
  [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) Nr. 1–3.
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

| Zusage | Nachweis |
|---|---|
| Ableitung, Speicher- und Lesevorgang, Eindeutigkeit und Index | Der Happy-Fall vergleicht Bytes und Digest zweier Ableitungen und die neutralen Fixture-Bytes. Die Umgebung installiert das eingecheckte DDL in der frischen Vorlage. Die Adapter-Rundreise auf ihrer Kopie schreibt ein typisiertes Objekt und liest den vollständigen festgeschriebenen Wert über eine zweite Transaktion. PostgreSQL weist den doppelten Feldwert mit `23P01` ab. Der Gleichheitsplan verweist auf den ausgewiesenen Index und verliert ihn beim Entfernen des Constraint. |
| Betrieb mit DML-Rechten und ohne Schemaverkehr am Adapter | Die zweite Datenbankkopie bindet beide Transaktionen über echte JDBC-Verbindungen direkt an die neu angelegte DML-Rolle. Der Administrationszugriff prüft vor und nach dem Lauf fehlende Erstellungs- und Eigentümerrechte und vergleicht Relationen, Spalten, Constraints und Indizes. Bis zum Abschluss der Adapter-Initialisierung beobachtet der Test keinen Verbindungsabruf. Im Betrieb protokolliert er pro Transaktion sämtliche JDBC-Verbindungsaufrufe und die ausgeführten Anweisungen. Es erscheinen genau Live- und Historieninsert, die Objektlesung sowie die beiden Transaktionsabschlüsse. Die Spalte `schema_version` bezeichnet den Schema-Stand der Objektinstanz. |
| Fachlicher Umfang und Sensoren | Neue Testtags bezeichnen die beiden nachgewiesenen Kriterien Happy und Negative. Der JDBC-Nachweis beginnt an den öffentlichen Konstruktoren von Objektadapter und Unit of Work. Das Quell-Delta umfasst ausschließlich den Integrationsfall und die beiden Sensorbeschreibungen. Der technische Lieferdiff fällt außerhalb der E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |

## Nativer Lauf und Matrix

Der native Lauf auf `80e3a5ee5` endete um 19:22:27 MEZ mit Exit 0. Der Vertragsbericht nennt 558
bestandene Port-Vertragsfälle. Die 30 archivierten JUnit-Suiten summieren sich auf 144 bestandene
PostgreSQL-Fälle ohne Auslassungen, Fehlschläge und Fehler. Darin stehen die beiden Testfälle
„abgeleitetes Schema trennt Mandanten und setzt Schlüssel und Index durch“ und „Objektadapter startet
und arbeitet mit DML-Rechten ohne Schemaverkehr“ jeweils ohne Fehler- oder Auslassungselement.

Die Integration schrieb nach PASS den Stempel der Einheit `integration-blf-persistence-postgresql-jdk21`
mit Eingangshash `141081c65f4fc62c74235c83c83631b7bb1087d32dded7b62a950ed48b8e0049`. Der bestehende
Generatorstempel für PostgreSQL wurde passend übernommen.

Der Matrix- und Stempellauf endete um 19:23:08 MEZ mit Exit 0. Die Matrix enthält zu
[LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Happy und Negative
je einen Integrationsfall. Genau diese zwei Einträge entfallen im offenen Block, der 490 Einträge
mit null Befunden zählt. Die Fallliste verbindet die beiden Kotlin-Testmethoden mit den Kriterien.
Gemäß [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) weist
die Matrix je Integrationseinheit `Einheit PASS` aus. Die fallgenauen Ergebnisse stammen aus dem
JUnit-Lauf. `make stempel-check` meldete eine gültige Selbstprobe und gültige Stempel.
Der Bytevergleich am technischen Liefercommit bestätigte Matrix und PostgreSQL-Integrationsstempel
identisch zu den archivierten Laufartefakten. Gegenüber dem geprüften Quellstand enthält der technische
Liefercommit allein die Matrix und die im beobachteten Lauf geschriebenen Stempel und Messdateien.

## Empfindlichkeit der Orakel

Die getrennte PostgreSQL-Prüfkopie auf `80e3a5ee5` endete um 19:25:25 MEZ mit dem erwarteten Exit 2.
145 Fälle liefen. Das archivierte JUnit-XML der Schema-Suite weist genau drei
`AssertionFailedError` und null Auslassungen oder Laufzeitfehler aus.

| Abweichung im Prüfstand | Beobachteter Grund |
|---|---|
| Die Happy-Transaktion überspringt das Schreiben. | Statt des vollständigen erwarteten Objekts liest der Adapter `null`. |
| Die Indexabfrage läuft erneut, nachdem die erste Prüfung den Constraint entfernt hat. | Im Abfrageplan fehlt die erwartete Indexkennung. |
| Die Initialisierungsprobe leiht eine Verbindung und führt `SELECT 1` aus. | Der Beobachter erfasst den Verbindungsabruf und die Zusage für den Aufbau schlägt fehl. |

## Lieferstand und Verdikt

`make gates` endete auf `9c861607e` um 19:29:51 MEZ mit Exit 0.
`make contract-test` meldete 558 bestandene Fälle. `make stempel-check` meldete eine gültige
Selbstprobe und gültige Stempel. Die Coverage-Auswertung weist für PostgreSQL-Persistenz
2.242 von 3.233 gedeckten Unit-Zeilen (69,3 %) und 1.346 von 1.988 gedeckten Zweigen aus.
Die konfigurierte Untergrenze von 65 % ist erfüllt. Die Klassendaten der beiden aktualisierten
Unit-Messdateien stimmen bytegleich mit dem Ausgangsstand überein. Das Vollgate und der abgeglichene
Lieferdiff bestätigen den technischen Stand.

**Merge-blockierend:** nein.

**Übergabe:** Der Planner verankert Laufbelege, Risikoausgänge, Registersichtung und Steering-Loop-Eintrag
in §7 vor dem getrennten Lifecycle-Move. Die Prüfung der drei Paarungen folgt an der Wellen-Closure.
