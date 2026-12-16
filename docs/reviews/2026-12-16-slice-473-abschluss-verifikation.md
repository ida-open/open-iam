# Verifikation zu Slice 473 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-473`, veröffentlichte Anspruchsbasis `0e938b8fadf1aee31758a0f9a84fb84b778bab91`,
technischer Prüfstand `8da16bea67d904df4ddfab578ae0eeae272b591e`.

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

- Slice 473 §1–3 und §5–7 sowie Welle 011 §3 und §5. `SPEC-245`, `SPEC-254`, `SPEC-255`,
  `SPEC-256`, `SPEC-259`, `SPEC-263`, `SPEC-542` Anm. 10 Nr. 6 und 7 und
  `SPEC-545` Anm. 12.
- Schemasummen, Pseudonymisierung und Schemaableitung.
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen).
- Stempel, Abdeckung, Kennungen und Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Snapshot-Version und Schemadigest.** Die bestehende Golden-Suite berechnet die erwartete
  vollständige Snapshot-Version aus unabhängig festgehaltenen kanonischen Bytes. Sie prüft
  einen festen Hexwert und die Unabhängigkeit vom Versionsfeld. Die benachbarte Methode belegt
  die Form der Golden-Bytes. Der Schemafall berechnet SHA-256 über die tatsächlich ausgegebenen
  vollständigen Dateibytes und prüft Präfix und Hexform. Die beiden schon fachlich anerkannten
  Orakel erhalten jetzt jeweils ihren direkten Unit-Tag zu `SPEC-259`.
- **Neutrale Schemadatei.** Die abgeleitete Objektspalte führt jeweils `text` ohne
  `max_length` für die beiden pseudonymisierten Attribute mit Eingabelängengrenze. Das
  Testorakel bindet die konkret benannte Formtabelle zu `test.secret` und beobachtet
  `form` als erforderlichen Text mit `max_length: 128`.
- **Reguläre D1-Form.** Die synthetische Probe wählt die gültige 64-Zeichen-Kennung.
  Das Orakel vergleicht den vollständigen erwarteten Formwert, 111 Zeichen Gesamtlänge und 43
  ungepolsterte Zeichen des MAC-Anteils. Die Form bleibt eine regulär erzeugte Testform.
- **Unit-Läufe, Sensoren und Matrix.** Beide JDKs führen die vier tragenden Methoden
  regulär aus. Sensorindex und Beschreibung nennen die ausgeführten Orakel mit ihren
  Grenzen. Die Matrix enthält die direkten Unit-Zuordnungen und null Formbefunde.
- **Native Einheit.** Der neue Unit-Eingang macht den bisherigen Integrationsstempel
  unpassend. Die Zwischenmatrix meldet diesen Zustand als `nicht bewertet`.
  Der Vertragslauf liest gültige übernommene Berichte. Das Integrationstarget prüft den
  vorhandenen Generatorstempel und führt die PostgreSQL-Integration neu aus. Der
  nachfolgende Matrixlauf führt die Persistenzeinheit als `Einheit PASS`.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **Slice-E2E.** Der Nettodiff umfasst die drei Unit-Quellen, Harness- und Planungs-Markdown,
  Matrix sowie Unit- und Integrationsstempel. Die Prüfung nach `SPEC-542` Anm. 10 Nr. 7
  ergibt keinen Slice-E2E-Auslöser. Die Closure verankert den Pfadabgleich in §7.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert beide
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

Die Formspaltenaussage gilt der neutralen Schemadatei. Die installierte Datenbankspalte
gehört zum nativen Träger. Die D1-Aussage gilt der Formprobe. Die T1-Token-Erzeugung gehört
zu `SPEC-245`. Die Produktquellen, Builddateien und ausführbaren Harness-Pfade bleiben bytegleich.

## Messung und Laufbelege

- Der reguläre Lauf `make coverage-check spec-abdeckung` auf
  `ef5bb0a9c1e63507f902012b183c88da894cfe9d` endete um 15:38:58 MEZ mit Exit 0.
  Die archivierten JUnit-Suiten belegen je JDK elf Snapshot-, neun Schema- und acht Formfälle
  ohne Fehler, Fehlschläge oder Auslassungen. Die geprüften Kotlin-Quellen bleiben bis
  zum Kandidaten bytegleich.
- Auf dem offiziellen Quellstand laufen die Unit-Einheiten von `blf-catalog`,
  `blf-persistence-postgresql`, `blf-security`, `blf-testing` und `referenzanwendung` auf
  beiden JDKs tatsächlich und melden jeweils `PASS`. Der Kandidat enthält die zehn Unit-Stempel
  und fünf zugehörige Messdateien. `make coverage-check` bestätigt die Moduluntergrenzen.
- Der Vertragslauf endete um 15:39:18 MEZ mit Exit 0 und weist 558 übernommene bestandene
  Vertragsfälle aus. Die Persistenzintegration endete um 15:41:13 MEZ mit Exit 0.
  Die 30 archivierten JUnit-Suiten belegen 143 native Fälle ohne Fehler,
  Fehlschläge oder Auslassungen. `ddl-blf-persistence-postgresql` ist gültig übernommen.
  `integration-blf-persistence-postgresql-jdk21` meldet `gelaufen PASS`. Der neue
  Eingangs-Hash `7dc006ded3002bde0bffff6b76d736b952551b5a8b30294799427c397394eb92`
  steht identisch im archivierten und im eingestellten Integrationsstempel.
- Der Matrix-Nachlauf endete um 15:41:37 MEZ mit Exit 0. Die offiziellen Vorher-/Nachher-Dateien
  stimmen bytegleich mit den Git-Matrixständen `0e938b8fa` und `8da16bea6` überein.
  Ein unabhängiger Zeilenvergleich bestätigt 498 auf 496 Positionen in *Ohne Nachweis*.
  Genau `SPEC-259` und `SPEC-263` sind abgegangen. Es gibt keine Zugänge.
  Die Fallliste weist je zwei direkte Unit-Zuordnungen mit `PASS` aus. Die Matrix nennt
  2.361 gekennzeichnete Fälle, null Formbefunde und die Persistenzeinheit wieder als `Einheit PASS`.
- Das Vollgate lief am 16. Dezember von 15:42:22 bis 15:46:53 MEZ auf dem sauberen Stand
  `8da16bea6` und endete mit Exit 0. Das Doku-Gate prüfte 2.811 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `ecc284c87336de9892aabd29c29e5b4d16c1bec84d38daeade68dc2a90378c52`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Gegenüber der veröffentlichten Basis
  ändert sich der frisch erzeugte Persistenz-Integrationsstempel. Die übrigen
  Integrationsstempel und beide DDL-Stempel sind bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `8da16bea6`. Der Diff ändert in drei zusätzlichen Unit-Methoden
je einen erwarteten Testwert. Die regulären Methoden und Eingaben bleiben im Testbestand.
`make test` endete um 15:47:00 MEZ mit dem erwarteten Exit 2. Die archivierten XML-Suiten
belegen je JDK genau drei gezielte `org.opentest4j.AssertionFailedError` und dieselben
28 regulären Fälle der drei Suiten als bestanden. Beide JDKs melden dort null Laufzeitfehler
und null Auslassungen.

- **Snapshot-Digest.** In Zeile 64 von `SnapshotFormTest` der Prüfkopie erwartet das feste
  Hexorakel das Endzeichen `8`. Die tatsächlich abgeleitete Versionskennung endet mit `9`.
- **Formspalte.** Die neutrale Formspalte erfüllt die reguläre Erwartung mit 128 Zeichen.
  Die Variante sucht den Block mit 127. In Zeile 137 von `PostgresSchemaTest` ist der
  beobachtete Textvergleich deshalb `false`.
- **D1-Form.** Der Längenvergleich in Zeile 87 von `PseudonymEqualityFormsTest` erwartet
  110 und liest 111 Zeichen. Der davor liegende reguläre Vergleich des vollständigen
  Formwerts bleibt bestanden.

## Verdikt

**Verdikt.** Die technische DoD, beide Unit-Zuordnungen und der neue native Lauf sind bestätigt.
Die Closure verankert die beiden Berichte, den Lerneintrag, die Risikoausgänge, den Pfadabgleich
und das Vollgate auf dem Liefercommit. Die Pflichtlaufbindung folgt
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
