# Verifikation zu Slice 466 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-466`, veröffentlichte Anspruchsbasis `d0cda469b35d89f74f7acd0f2878c6b3fc1bafb3`,
technischer Prüfstand `a8f98681b9bf92f6b468020767bd10682eee61e9`.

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

- Slice 466 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Liefergrenzen von Slice 353 und Slice 465.
  `SPEC-256` Nr. 2, Nr. 2 c) und Nr. 6, `SPEC-259`, `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- Schemaableitung und reproduzierbare Dateien.
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- Referenzkomposition, Stempel, Abdeckung, Festlegungen und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen. Die Prüfung liest feste Git-Objekte, JUnit-XML und
  Laufquittungen im Slice-Worktree und in der getrennten Gegenprobenkopie.

## Plan- und DoD-Abgleich

- **Offline-Profile.** Die öffentlichen Aufrufe ohne Profil und mit `legacy` schreiben bytegleich in
  getrennte Dateien. Die Legacy-Datei enthält `iam_provisioning_order` und `blf_command` und führt
  keine Objekttabelle. Zweimal `modell` schreibt bytegleiche Dateien mit Objekt- und Historientabelle,
  vier Attributspalten in der Objekttabelle und den erwarteten Primärschlüsseln beider Tabellen.
  Zweimal `recalculation-stand` schreibt bytegleich die eingecheckte Ein-Tabellen-Fixture.
  Das Orakel liest ihren zusammengesetzten Primärschlüssel. Jeder Profilfall berechnet SHA-256
  über tatsächlich geschriebene Bytes und vergleicht den Digest mit dem der neutralen Ableitung.
- **Herkunftsplan.** Eine echte Messpersonenableitung liefert die Projektion. Das gelesene
  `columns`-Mapping und der Text belegen exakt die zusätzliche Historienzeile. Die Spalte
  ist `type: json` und führt keine Pflichtmarkierung. Ein zusammenpassender Bericht mit einer
  Hinzufügung und die DDL-Datei führen zu genau einem Bezug vom Quelllieferanten. Der Fall
  sieht dieselbe kontrollierte `SQLException`. Der Ziellieferant hätte einen eigenen Testfehler
  ausgelöst. `upgrade.properties` bleibt aus.
- **Reguläre Unit-Läufe und Satzmatrix.** JDK 21 und 25 liefern je vier bestandene Fälle. Die Tags aus
  `SPEC-256` Nr. 2 und Nr. 6 decken die beobachteten Profile, Dateiformen und Schlüssel ab.
  Der Herkunfts-Tag beansprucht aus Nr. 2 c) allein die neutrale Spaltendeklaration.
  Sensorindex und Beschreibung benennen die beiden neuen Testbindungen.
- **Messung.** Das technische Gate zeigt 857/1.187 gedeckte Zeilen, 43 zusätzlich gegenüber 814/1.187.
  Die Sperrklinke ergibt 70 %. Spezifikation, Historie und Gate-Konfiguration stimmen überein.
  Bis zum 80-%-Ziel fehlen 93 Zeilen.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **E2E.** Beide Quellpfade unter `referenzanwendung/` erfüllen den Auslöser. Die Closure fährt
  die beiden Targets nacheinander nach dem letzten Hauptstandsabgleich und belegt Exit und Commit in §7.
- **Getrennte Berichte.** Der unabhängige Code-Review und diese Verifikation prüfen
  denselben technischen Stand. Die Closure verankert beide Berichte unter `docs/reviews/`.
- **Closure und Register.** §7 braucht Lerneintrag, Registersichtung und belegte Risikoausgänge.
  Die drei Paarungen prüft die Wellen-Closure.

**Liefergrenzen.** Die Dateivergleiche beobachten Offline-Ausgabe und neutrale Deklaration. Der Herkunftstest
endet beim Quellbezug, vor einem gelieferten JDBC-Objekt. Physische Kataloge, ausführbarer Plan, DDL-Wirkung,
erhaltene Historienzeilen mit SQL-NULL und Rollback haben ihre bestehenden Träger. `RegistryTextUpgradeTest`
beobachtet abweichende Artefaktdigests sowie eine verpflichtende Herkunftsspalte vor dem Schreiben.
Der technische Nettodiff umfasst zehn Dateien und zwei neue Unit-Suiten. Die produktiven Quellsätze sind
bytegleich. Die DoD-Zeilen bleiben mit der unten benannten Wortlautpräzisierung innerhalb der Liefergrenzen.

## Messung und Laufbelege

- Der reguläre Lauf auf `12e4b1284e7cb4ad613c8622189bda4eb5091bb5` endete um 12:38:01 MEZ mit Exit 0.
  Die archivierten JUnit-Suiten belegen je JDK drei Profilfälle und einen Vorbereitungsfall
  ohne Auslassungen, Fehlschläge oder Laufzeitfehler. `a8f98681b` übernimmt Matrix und echte
  Stempel bei bytegleichen Unit-Quellen. Beide Unit-Stempel nennen `PASS`. Die JDK-21-Messdatei
  führt dieselbe Eingabekennung wie ihr Unit-Stempel.
- Der veröffentlichte Ausgang `a364faa3a` misst 814/1.187 Zeilen. Bis zur veröffentlichten
  Anspruchsbasis änderten sich ausschließlich die vier Planungsdokumente.
  `make coverage-check` misst 857/1.187 Zeilen (72,1 %) und 410/749 Zweige (54,7 %).
  Bei unverändertem Nenner braucht das 80-%-Ziel mindestens 950 Zeilen. Die Untergrenze nach
  `SPEC-539` ist das größte Vielfache von fünf unter dem gemessenen Wert.
  Die Messung vereint Unit-Eingänge. E2E-Daten zählen separat. Der Diff enthält keine neue Ausnahme.
- Die Matrix nennt 2.344 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und null Befunde.
  `SPEC-256` steigt von 17 auf 21 Unit-Fälle. Den Umfang jedes Nachweises belegen die jeweiligen
  Satz- und Zustandsorakel.
- Das Vollgate lief am 16. Dezember von 12:38:31 bis 12:42:52 MEZ auf dem sauberen Stand
  `a8f98681b` und endete mit Exit 0. Das Doku-Gate prüfte 2.777 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `c07bb83634cf8608cee0346f57910137f3867375c204ba85b5cb76aefec76521`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- oder Generatoreinheiten. Die drei Integrationsstempel und die zwei DDL-Stempel
  sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `a8f98681b`. Drei zusätzliche, getrennte Varianten verändern allein
synthetische Eingänge oder gelesene Testwerte. Der Lauf `make test` endete um 12:42:48 MEZ mit dem
erwarteten Exit 2. Die vier archivierten XML-Dateien belegen je JDK drei gezielte
`org.opentest4j.AssertionFailedError` und vier weiterhin bestandene reguläre Fälle.
Die beiden XML-Suiten je JDK enthalten null Auslassungen und Laufzeitfehler.

- **Profilwahl.** Der Vergleich zwischen Standardaufruf und explizitem `modell` meldet
  unterschiedliche Dateilängen (19.454 und 14.850 Bytes), Zeile 40 der Profiltests in der Prüfkopie.
- **Herkunftsmapping.** Die Filterung der gelesenen Spalte liefert null beim Vergleich mit
  `{type=json}`, Zeile 77 des Vorbereitungstests in der Prüfkopie.
- **Lieferantenfolge.** Vertauschte Testlieferanten führen zur kontrollierten `AssertionError`
  des ursprünglich als Ziel vorgesehenen Lieferanten, Zeile 148. Das Orakel erwartet dort
  den `SQLException`-Typ der Quellprobe. Die beiden XML-Stacks zeigen diese Abweichung ausdrücklich.

## Befund am Plan und Verdikt

§2 des technischen Plans lässt offen, auf welche Tabelle sich die Messpersonenattribute beziehen.
Das Orakel prüft vier Attributspalten in der Objekttabelle und die Primärschlüssel beider Tabellen.
Die Historie führt nach `SPEC-256` Nr. 2 den Zustand in `state`. Der Closure-Inhaltscommit ordnet die
Attributspalten daher ausdrücklich der Objekttabelle zu. §3 benennt bereits denselben Beobachtungsumfang.

**Verdikt.** Die technische DoD, der Plan-vs-Code-Abgleich und die belegten Unit-Prüfungen sind bestätigt.
Vor dem Merge liegen die präzisierte DoD-Zeile in §2, die Closure-Notiz, beide Berichte und das Vollgate
auf dem Liefercommit vor. Die E2E-Belege trägt die Closure gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ein.
