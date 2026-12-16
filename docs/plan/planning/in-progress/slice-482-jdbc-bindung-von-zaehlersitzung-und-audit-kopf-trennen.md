# Slice slice-482: JDBC-Bindung von Zählersitzung und Audit-Kopf trennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** [SPEC-441](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
Nr. 2, Nr. 3 a), Nr. 4 d) und Nr. 7 ·
[SPEC-385](../../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 10 ·
[SPEC-352](../../../../spec/specification.md#spec-352--audit-der-installation) Nr. 1 ·
[SPEC-537](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 8 Nr. 5 a) ·
[SPEC-542](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10.

**Verantwortlich:** Codex (Zweig `slice-482`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die PostgreSQL-Pfade der Zählersitzung, der Zählertilgung und des Audit-Kopfes über kleine interne
Schnittstellen an physische Zugriffe binden. Sitzungsablauf, Löschbudget und die Integritätsprüfung des Audit-Kopfes
bleiben im Unit-Messumfang. Der native Adapterlauf trägt die Wirkung der getrennten JDBC-Zugriffe.

Der Plan begrenzt den Umbau auf diese Aufrufe. Event- und Prüfpunktseiten sowie `PostgresRecordSql` haben eigene
Cursor-, Bindungs- oder Iterationsregeln und bleiben beim bestehenden Zuschnitt. Die veröffentlichte Untergrenze
von 70 % und das Abschlussziel von 80 % für
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger)
bleiben verbindlich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — höchstens drei Liefer-Punkte. Gate-Läufe und Closure-Pflichten zählen getrennt.

- [x] Die Zählersitzung bindet dieselbe Verbindung und denselben Rechtesschlüssel. Unit-Fälle belegen Erwerb,
      Fortsetzung, Rücknahme, Freigabe und Fehleridentität samt unterdrückten Folgefehlern. Die Zählertilgung
      behält Prüfzeitpunkt, Reihenfolge, Mandant, Restlimit und Zeilensumme. Native Fälle belegen die beiden Pfade.
- [x] Der Audit-Kopf behält die Auswahl zwischen Mandanten- und Installationskette, das leere Ergebnis,
      Sperrmodus und Bindungsprüfung. Ein interner Lesezugriff liefert Rohwerte. Unit-Fälle prüfen Projektion
      und Bindungsabweichung. Native Fälle belegen Zeilenabbildung und Lesebild. Die öffentliche JVM-Sicht ist geprüft.
- [x] Die Messung nennt den veröffentlichten Ausgang, den Umbau im Modulnenner und, falls qualifiziert,
      den Stand mit separater JDBC-Zählung. Jede Ausnahme nennt den vollständigen Klassennamen, null gemessene
      JaCoCo-Zweige und JUnit-Belege zur Wirkung jeder zugeordneten Operation. Der Zielrest für Slice 350 ist beziffert.
- [x] `make gates` und die erforderlichen Stempelprüfungen sind auf dem exakten Lieferstand grün.
      Der Sensorindex und die Sensorbeschreibung bilden jede neue Fallbindung ab.
- [x] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`.
- [x] §7 verankert Laufbelege, Risikoausgänge, Registersichtung und Steering-Loop-Lerneintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?
Die Tabelle hält Pfad-Kandidaten für §8 fest.

Die Kotlin-Pfade liegen im Modul `blf-persistence-postgresql` unter
`io.github.pt9912.openiam.blf.persistence.postgresql`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresCounterStore.kt` und interne Zugriffe | Refactor | Schlüssel- und Ressourcenbindung erhalten. Sitzung und Löschbudget separat prüfen. |
| `JdbcCounterErasure.kt` | Neu | Physische Mandanten- und Paketlöschungen auf derselben Verbindung. |
| `PostgresAuditChain.kt`, Kopfzugriff und `PostgresAuditRows.kt` | Refactor | SPEC-441 Nr. 7. Kopfprojektion und Kettenbindung separat vom physischen Zugriff messen. |
| `JdbcAuditRow.kt` | Bedingt neu | Den physischen Rohzugriff in einer eindeutig aufgelösten Datei führen. |
| `PostgresCounterSessionTest.kt` und `PostgresAuditHeadTest.kt` | Neu | SPEC-441 Nr. 2, 3 a) und 7 mit Fakes der schmalen Zugriffe belegen. |
| `PostgresCounterStoreIntegrationTest.kt` | Änderung | Die geteilte Sitzungssperre mit PostgreSQL am regulären Rechtesschlüssel prüfen. |
| Bestehende native Policy-Lesestand- und Audit-Fälle | Vorhandene Träger | Audit-Spalten, Bindung und schreibfreies Lesebild belegen. |
| [JDBC-Ausnahmeliste](../../../../tools/repo/coverage/jdbc-ausnahmen.tsv) | Bedingt | Ausschließlich jeweils tatsächlich qualifizierte physische Klassen mit genauer Quelladresse. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | Änderung | Die neue Unit-Fallbindung beschreiben. |
| [Integrationssensor](../../../../harness/sensors/integration-test.md) | Änderung | Die Zählersitzung im Sensorindex und in der Sensorbeschreibung ergänzen. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) und `stempel/` | Erzeugt | Reale Ergebnisse und bei Zuordnungsänderung die erzeugte Matrix übernehmen. |

Die Zählersitzung erwirbt die geteilte Sperre vor dem Lesen auf derselben Verbindung. Ihr äußeres Orakel hält
Rücknahme vor `autoCommit = true` und Freigabe fest. Ein Abbruch der Verbindung und unterdrückte Folgefehler werden
mit den bestehenden Vorrangregeln geprüft. Die Zählertilgung bindet vor der Limitprüfung. Sie löscht Rechte vor
Paketen und gibt die tatsächliche Summe zurück. `PostgresCounterStoreIntegrationTest` beobachtet die
Mandantentrennung und das Batchbudget. Die Sitzungsprobe vergleicht den realen Rechtesschlüssel beider Sperrwege
und beobachtet die Sperre während des Lesens und nach dem Rollback sowie die Freigabe auf derselben gepoolten
Verbindung. Der Beobachter liest über einen eigenen PostgreSQL-Zugang.
`TenantModelPostgresTest` beobachtet das Warten auf die reale geteilte
Sperre und den nach Freigabe wirksamen Rechtsstand mit vorhandener und neu angelegter Zählerzeile.
`TenantPolicyGraphDurchstichTest` trägt den zusammenhängenden Lesestand. Für die E2E-Pflichtläufe gilt Nr. 7.

Das Audit-Kopf-Orakel prüft, welche Bindung und welcher Sperrmodus die Rohdaten liefern, und beobachtet leeren Kopf,
Projektion sowie die Abweisung einer abweichenden Installationsbindung. `AuditLesepfadIntegrationTest` und
`AuditPruefLesebildIntegrationTest` tragen die Zeilenabbildung und das schreibfreie Lesebild.
`AuditSchreibpfadIntegrationTest` belegt Anlage, Sperrkonkurrenz und Rücknahme. Beim
JDBC-Lesen bleiben Parameter, Sperrklausel und Lebensdauer von Statement und Resultat an derselben Verbindung.

**Messung.** Die veröffentlichte Lieferung von
[Slice 480](../done/slice-480-bestehende-persistenzpfade-mit-unit-faellen-absichern.md#7-closure-notiz)
misst 2.268 von 3.233 Unit-Zeilen. Die drei Stände verwenden dasselbe `make coverage-check`. Zuerst bleibt jede neue
Klasse im Modulnenner. Für die Zählerlöschklasse und die Audit-Rohzeile kommen separate Klassenmessungen in Betracht.
Eine Klasse mit einem kompilierten Zweig bleibt im Nenner. Der PostgreSQL-Lauf belegt jede Operation der jeweils
qualifizierten Klasse. Die Closure hält je Stand Commit, gedeckte und gesamte Zeilen und Zweige fest.

Die regulären Prüfungen umfassen `make test`, `make integration-test-blf-persistence-postgresql`,
`make contract-test`, `make coverage-check` und `make gates`. Auf dem Lieferdiff nach dem letzten Hauptzweigabgleich
wird SPEC-542 Anm. 10 Nr. 7 geprüft. Greift der Auslöser, folgen die Pflichtläufe nach Nr. 6 b).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 480 ist mit Ausgangsmessung veröffentlicht. Der Komponentenabgleich ergibt
freie Zähler- und Audit-Kopf-Pfade. Slice 350 steht während des Umbaus in `open/` und berücksichtigt dessen
Liefermessung für die kumulative Rechnung.

- `in-progress` → `next`: Ein gelisteter Zugang braucht eine Änderung des Produktvertrags oder einen weiteren
  Adapterpfad.
- `in-progress` → `open`: Ein laufender Slice belegt dieselben Pfade oder die notwendige Datenbankwirkung ist
  auf dem Lieferstand unbeobachtbar.

## 5. Closure-Trigger

Unit-Fälle auf beiden JDKs und die nativen PostgreSQL-Fälle sind auf dem verifizierten Stand grün. Die drei
Messstände oder der Verbleib im Nenner, Liefergate, Stempel, E2E-Auslöserprüfung und getrennte Rollenberichte sind
belegt. Die aktualisierte Zielrechnung ist von Slice 350 aus auffindbar.

## 6. Risiken und offene Punkte

- Sperr- und Fehlerreihenfolge können sich beim Schnitt verschieben. Die Orakel vergleichen Reihenfolge, Identität
  und unterdrückte Fehler. **Ausgang** · siehe §7.
- Audit-Bindung oder Löschbudget können beim Verschieben der JDBC-Aufrufe verloren gehen. Die nativen Fälle prüfen
  die Zustandswirkung und die Update-Zahl. **Ausgang** · siehe §7.
- Kotlin kann in einer JDBC-Klasse Zweige erzeugen. Die Klassenausnahme richtet sich nach der kompilierten Klasse
  und dem zugehörigen nativen Beleg. **Ausgang** · siehe §7.

## 7. Closure-Notiz

**Lieferung.** Die Zählersitzung und der Audit-Kopf verwenden interne Schnittstellen zur Datenbank.
Die Zählertilgung hält Mandant, Prüfzeitpunkt und Restbudget außerhalb der beiden SQL-Anweisungen.
Der Audit-Kopf hält Bindungsprüfung und Projektion außerhalb der Rohzugriffe. Der Verifikationsbericht erfasst
den Vergleich der öffentlichen JVM-Deskriptoren und die internen Helfer.

**Messung.**

| Stand | Gedeckte Zeilen | Zeilen gesamt | Gedeckte Zweige | Zweige gesamt | Rest bis 80 % |
|---|---:|---:|---:|---:|---:|
| Ausgang `6fc5b4e31` | 2.268 | 3.233 | 1.385 | 1.988 | 319 |
| Umbau `feeef211b` im Modulnenner | 2.313 | 3.261 | 1.403 | 1.988 | 296 |
| Lieferstand `d119cf5b1` | 2.313 | 3.240 | 1.403 | 1.988 | 279 |

Die Untergrenze beträgt 70 %. Slice 350 übernimmt den gemessenen Rest von 279 Unit-Zeilen.

| Separat gezählte JVM-Klasse | Unit-Zeilen gedeckt/gesamt | JaCoCo-Zweige | Nativer Zugriff |
|---|---:|---:|---|
| `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcAuditRow` | 0/6 | 0 | Audit-Lesen und Prüflesebild. Alle fünf Rohzugriffe und der Konstruktor sind beobachtet. |
| `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcCounterErasure` | 0/15 | 0 | Zähler-Integration. Die beiden Löschoperationen und der Konstruktor sind beobachtet. |

**Laufbelege.** Die beiden neuen Unit-Suiten liefen auf JDK 21 und JDK 25. Die native Integration weist
145 bestandene Fälle aus. Der erste Lauf zeigte einen Sichtbarkeitsfehler im separat kompilierten Integrationsquellsatz.
Der korrigierte Fall nutzt den öffentlichen Lesestand. Die Zählersitzung wird in PostgreSQL beim Erwerb,
über einen Rollback
und nach der Freigabe auf derselben Verbindung beobachtet. `make stempel-check` bestätigt die gültigen
Integrations- und Generatorstempel. `make gates` endete auf `d119cf5b1` um 21:01:28 MEZ
mit Exit 0. Die getrennte Fixture-Gegenprobe auf `feeef211b` endete um 20:52:31 MEZ mit Exit 2.
Je JDK erkennt das Sitzungsorakel die fehlende Rücknahme und das Audit-Orakel den abweichenden Kopfwert.
Der Lieferdiff enthält keinen Auslöser nach SPEC-542 Anm. 10 Nr. 7.

[Review](../../../reviews/2026-12-16-slice-482-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-482-abschluss-verifikation.md) tragen die getrennten Befunde.

**Validierung.** n/a · technischer Umbau bestehender Persistenzoperationen.

**Risikoausgänge.** Aufräumreihenfolge und Fehleridentität sind durch Unit-Orakel belegt. Audit-Bindung und
Löschbudget sind an Unit- und PostgreSQL-Fälle gebunden. Die Klassenentscheidung stützt sich auf die
übersetzten Klassen und deren tatsächliche Ausführung im nativen Lauf.

**Steering-Loop.**
[Aussage über den Messumfang hinaus](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
ist gesichtet. Die Zuordnung von Unit-Zusagen und Datenbankwirkung folgt den gemessenen Klassen und Operationen.
Keine neue Beobachtung. Die drei Paarungen prüft die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der vorhandene Persistenzadapter hat eine eigene Gradle-Einheit und eigene
native Prüf- und Coverage-Ausgänge. Der separate Bericht der Coverage-Auswertung bindet die Klassenregel im Harness.

**Vorgelagert — offene Beobachtungen sichten.**
[Aussage über den Messumfang hinaus](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
bindet die Aussage an das tatsächliche Modul und die gemessene Klasse. Testfall und SQL-Operation werden je Klasse
in §7 zusammengeführt.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
