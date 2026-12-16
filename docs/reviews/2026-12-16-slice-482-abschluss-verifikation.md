# Verifikation zu Slice 482 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 482 mit Anspruchsbasis `9091f549de671718da62dab48f2214c47db2f086`,
Quellstand `feeef211bb74c48f43f0b9776e1d96e302ff0aee`
und technischem Lieferstand `d119cf5b16cb2b85fe4a4ace5ec414d56085da8e`.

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

- Slice 482 §1–3 und §5–7, Slice 350 §4 sowie
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-441 Nr. 2, Nr. 3 a), Nr. 4 d) und Nr. 7, SPEC-385 Nr. 10, SPEC-352 Nr. 1,
  SPEC-537 Anm. 8 Nr. 5 a) und SPEC-542 Anm. 10 Nr. 6 und 7.
- [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

| Zusage | Nachweis |
|---|---|
| Zählersitzung | Die Unit-Fakes prüfen aktiven und beendeten Lesestand, den Autocommit-Guard, dieselbe fachliche Antwort und ursprüngliche Fehlerinstanzen. Der Ablauf zeichnet Rücknahme, Autocommit und Freigabe auf. Unterdrückte Folgefehler bleiben am vorigen Fehler. Der native Fall liest unter `PostgresUnitOfWork.rightsSnapshot` denselben Rechtesschlüssel aus `pg_locks` wie bei einer gewöhnlichen geteilten Transaktionssperre. Beide Aufrufe leihen dieselbe physische Verbindung. Ein eigener beobachtender PostgreSQL-Zugang identifiziert sie über die Backend-PID und sieht dieselbe Sperre vor und unmittelbar nach dem delegierten Rollback. Nach der Rückgabe enthält `pg_locks` keine Sperre. Der Pool setzt Autocommit zurück. Die Freigabe der Sitzungssperre liegt im Sitzungsadapter. |
| Zählertilgung | Die Modul-Tests prüfen Mandant, Bindung vor der Limitprüfung, Rechte vor Paketzeilen, das Restlimit und die Zeilensumme. Die native Probe beobachtet zwei Mandanten und die Löschserien 2, 1 und 0 über den öffentlichen Store. |
| Audit-Kopf | Der Kopffake unterscheidet Anlage und gesperrtes oder freies Lesen. Die Funde prüfen fehlenden Kopf, nullbare Felder und Sequenz jenseits der 32-Bit-Grenze. Installations-ID und Wurzel werden vor der Kopfprojektion geprüft. Der native Zugriff hält Statement und Ergebnis bis zum Ende der Projektion auf derselben Verbindung. Lesebild, Audit-Altwerte und Rücknahme werden in der Adapterintegration beobachtet. |
| Öffentliche JVM-Sicht | Der gepinnte `javap -public -s` vergleicht Store, Companion, AuditLog, AuditChainStore und UnitOfWork. Die fünf Deklarationen samt JVM-Deskriptoren sind bytegleich zum archivierten Ausgang. Kotlin-Helfer sind `internal`. Ihre JVM-Deklarationen liegen außerhalb der fünf geprüften Adapter-Schnittstellen. |
| Umfang und Sensoren | Fünf Hauptquellen des Adapters, zwei Unit-Suiten, eine bestehende Integrationssuite, Slice-Plan und beide Sensorbeschreibungen samt Index ändern sich im Quellcommit. Die Auslöserprüfung nach SPEC-542 Anm. 10 Nr. 7 ergibt für den Lieferdiff keinen E2E-Pflichtlauf. Der Umbau umfasst Zählersitzung, Zählertilgung und Audit-Kopf. |

## Zählung und native Prüfträger

Die veröffentlichte Ausgangsmessung in Slice 480 weist 2.268 von 3.233 Unit-Zeilen und
1.385 von 1.988 Zweigen aus.
Für 80 % sind auf dieser Bezugsgröße 2.587 gedeckte Zeilen nötig, der Rest beträgt 319 Zeilen.
Die Untergrenze braucht 2.264 Zeilen und entspricht 70 %.

| Auswertung mit `make coverage-check` | Zeilen | Zweige | Nötige Zeilen für 80 % | Noch zu decken |
|---|---:|---:|---:|---:|
| Veröffentlichter Ausgang aus Slice 480 (`6fc5b4e31`) | 2.268/3.233 | 1.385/1.988 | 2.587 | 319 |
| Umbau `feeef211`, neue JDBC-Klassen im Nenner | 2.313/3.261 | 1.403/1.988 | 2.609 | 296 |
| Lieferstand `d119cf5b`, beide Klassen separat | 2.313/3.240 | 1.403/1.988 | 2.592 | 279 |

Die aufgelösten Klassen messen `JdbcAuditRow` mit 0/6 und `JdbcCounterErasure` mit 0/15 Unit-Zeilen,
jeweils mit null JaCoCo-Zweigen. Die beiden Class-Dateien sind zwischen Lieferarbeitsbaum und getrennter
Kompilierung im Gegenprobenbaum bytegleich. Die unabhängige Klassenanalyse der vollständigen Persistenz
meldet 3.304 Zeilen. `make coverage-check` führt davon die zwei bereits veröffentlichten Outbox-Ausnahmen
mit 22 und 21 Zeilen separat und zählt dadurch 3.261 Zeilen im Modulnenner. Die Ausnahmemessung
endete um 20:56:51 MEZ mit Exit 0. Der technische Commit übernimmt die neu gemessenen Ausnahmen mit
beiden exakten Quelldateien. Er enthält außerdem Matrix und ausgeführte Stempel. Nach Herausnahme von
21 ungedeckten Zeilen weist das Gate 71,3 % bei einer Untergrenze von 70 % aus. Für Slice 350 bleiben
279 gedeckte Unit-Zeilen bis zum 80-%-Ziel offen.

| Beantragte Klasse | Direkter nativer Prüfträger |
|---|---|
| `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcCounterErasure` | `PostgresCounterStoreIntegrationTest` · „Zählerschlüssel bleiben mandantengebunden und Löschen hält die Batch-Grenze“. `eraseRights` entfernt die Rechtezeile im ersten Budget. `erasePackages` bindet beide Mandantenparameter und das Restlimit. Die nachfolgenden Lösch- und Bestandsabfragen prüfen Budget und Isolation. Der native Methodenbericht zu `db0d66e440e75d1c` weist im Konstruktor 3/3, in `eraseRights` 4/4 und in `erasePackages` 8/8 Zeilen aus, jeweils mit null Zweigen. |
| `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcAuditRow` | `AuditLesepfadIntegrationTest` · „Altzeile und exakte Fachwerte behalten ihre Siegel im additiv erweiterten Referenzschema“ und `AuditPruefLesebildIntegrationTest` · „PostgreSQL erhält Signaturzeit und große Sequenzen für beide Verfahren exakt“. `raw` liest Zeit, `integer` Zeitrest und Sequenz, `text` die Fachspalten, `flag` die alte und neue ID-Form und `value` die typisierten UUID- und Versionswerte. Der native Bericht weist in Klasse `a96b873bfe583052` Konstruktor und fünf Getter mit je 1/1 Zeile und null Zweigen aus. |

## Unit-, Integrations- und Lieferbelege

Der erste Befehl `make test` auf `291336841` scheiterte beim Kompilieren des Integrationsquellsatzes.
Dieser Quellsatz sieht die internen Funktionen `tx.jdbc` und `withSharedRights` nicht. `21d134604`
nutzt den öffentlichen `PostgresUnitOfWork` und `rightsSnapshot` auf genau einer gepoolten Verbindung.
`feeef211` liest den Sperrbestand zusätzlich über einen getrennten PostgreSQL-Zugang nach dem Rollback.
Die Unit- und Hauptquelldateien sind zum ersten Quellcommit bytegleich.

Der korrigierte Unit-Lauf auf `feeef211` lief auf JDK 21 und 25. Die echte JUnit-Ablage enthält je JDK
39 Suiten mit 289 bestandenen Modul-Fällen, davon sieben für `PostgresCounterSessionTest` und fünf für
`PostgresAuditHeadTest`. Alle Suiten haben null Skips, Failures und Errors. Das Testprotokoll nennt beide
Stempel als tatsächlich gelaufen und bestanden. Die Vertragsprüfung meldet 558 bestandene Fälle.
Die Matrix vor dem nativen Lauf nennt 2.377 Fälle mit Kennung, 488 Festlegungen ohne Nachweis und null Befunde.

Der native Integrationslauf auf `feeef211` endete um 20:54:54 MEZ mit Exit 0. Die echte PostgreSQL-Integration
lief als Stichprobe. Ihre 30 archivierten JUnit-Suiten enthalten 145 bestandene Fälle ohne Skips, Failures oder
Errors. Der neue Sitzungsfall lief gemeinsam mit dem Löschfall in `PostgresCounterStoreIntegrationTest`.
Die archivierten Audit-Suiten belegen lesbaren Altbestand, schreibfreies Lesebild, großes Sequenzformat und die
Sperr- und Rollbackwirkung. Der Klassenbericht wurde aus der JaCoCo-Aufzeichnung dieses Laufs erzeugt.

Fünf Integrations- und Generator-Einheiten meldeten PASS. Der PostgreSQL-Stempel trägt den Eingangshash
`8bd6be248173b39de3dc8d145c47a208aed8de5d183a716d398f8f99707ea7a4` und die Matrix führt die Einheit als PASS.
Die Fallliste führt den einzelnen nativen Sitzungsfall als `nicht bewertet`. Dessen Fallausgang ist separat
im echten JUnit-Bericht bestätigt. Der Matrix- und Stempellauf endete um 20:55:25 MEZ mit Exit 0 und
meldete 2.377 Fälle mit Kennung, 488 Festlegungen ohne Nachweis, null Befunde und gültige Stempel.

Im getrennten Arbeitsbaum auf `feeef211` endete `make test` um 20:52:31 MEZ mit Make-Exit 2.
Auf jedem JDK meldet JUnit zwei gezielte `AssertionFailedError` und keine weiteren Fehlschläge, Errors oder Skips.
Ein in der Fixture schon beendeter Lesestand lässt im tatsächlichen Ablauf `ROLLBACK` entfallen.
Das Sitzungsorakel erwartet diesen Aufruf und fängt die Abweichung. Der Audit-Fake liefert einen anderen
Hash derselben Zeile. Das Projektionsergebnis übernimmt ihn und scheitert am bekannten Sollkopf.
Im Korrekturcommit kompiliert der Integrationsquellsatz auch in der Probe erfolgreich.

`make gates` endete auf `d119cf5b` um 21:01:28 MEZ mit Exit 0. Der Gate-Stempel nennt exakt
`d119cf5b16cb2b85fe4a4ace5ec414d56085da8e`. Der Lieferworktree war beim Abgleich sauber.
Die Doku-Prüfung meldet null Befunde, die Vertragsprüfung 558 bestandene Fälle und die Abdeckungsprüfung
22 Module auf oder über ihrer Untergrenze. `make stempel-check` bestätigt seine Selbstprobe und gültige
Stempel für alle Integrations- und Generator-Einheiten. Der Lieferlauf reproduziert die Zeilen- und Zweigzählung
mit den beiden neuen separaten Klassen.

## Verdikt

**Verdikt.** Die technischen Lieferbedingungen aus Slice 482 §2 sind erfüllt. Die beiden klassengenauen
JDBC-Ausnahmen sind durch die kompilierten Zweigzahlen und beobachtete PostgreSQL-Wirkung jeder Operation getragen.
Die Liefermessung beziffert für Slice 350 den Rest von 279 Unit-Zeilen bis 80 %. Die Closure-Notiz verankert die
Risikoausgänge und den geprüften Registerbezug. Die drei Paarungen prüft die Wellen-Closure.
