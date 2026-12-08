# Slice slice-261: Pseudonymtresor in PostgreSQL

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

**Berührte Spec-Stellen:** `SPEC-202` Nr. 9 · `SPEC-236` Nr. 1, 2 und 8 · `SPEC-256` Nr. 7 ·
`SPEC-441` Nr. 2 · `SPEC-470` Nr. 3 e) · `SPEC-500`.

**Verantwortlich:** Codex (Zweig slice-261).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Tresor speichert gesiegelte Formen, Suchschlüssel und Referenzzähler im Tresorschema
und nimmt an der Transaktion der Mutation teil.

Klartextverarbeitung, Schlüsselerzeugung beim Betreiber und Regeln der Rückführungsfreigabe gehören ihren
jeweiligen Aufrufern.

## 2. Definition of Done

- [x] Die Funktionen des Tresors verwenden die Verbindung der aufrufenden `UnitOfWork`. Ein gemeinsamer
      Commit macht Objekt und Tresor sichtbar, ein gemeinsamer Rollback verwirft beide. Die Rollentrennung
      hält mit einem produktionsgleichen Anwendungslogin und getrenntem Zugriff des Betreibers.
- [x] `VLT-CT-01` bis `VLT-CT-06` sowie die Tresor-Isolationsfälle halten auf PostgreSQL. Die Gegenproben
      unterscheiden fehlende Werte, Konflikt, Kontext- und Geltungsraumfehler, Zahlengrenze und Speicherausfall.
      Ein unzulässiger Kontext wird vor jeder Tresor-SQL-Anweisung abgewiesen.
- [x] Die Anwendung kann allein die ausdrücklich gewährten Tresor-Funktionen ausführen. Direkter Tabellenzugriff,
      Rollenwechsel und ein Funktionsaufruf als unberechtigter Login scheitern in PostgreSQL. Die Betreiberanleitung
      beschreibt die Einrichtung am vorhandenen Schema und die Vergabe dieser Rechte.
- [x] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | neu | PseudonymVault über die vorhandene JDBC-Transaktion |
| SQL-Betreiberressource im PostgreSQL-Adapter | neu | Rollen, Funktions-DDL und Rechte für die bestehenden Tresortabellen |
| PostgreSQL-Durchstich, Vertragsfälle und Sensorbindung | update | Rollen, Atomarität, Geltungsraum und Werte |
| Betreiberanleitung für den PostgreSQL-Adapter | update | Tresorschema und Rechte außerhalb der Schemaformatdatei |

**Verbindung und Rollen.** Die beiden vorhandenen Tabellen `blf_vault_entry` und `blf_vault_lookup` liegen
nach der Einrichtung im Schema `blf_vault` derselben Datenbank. Die Komposition bindet den Tresor-Port. Der
Adapter ruft darin eng typisierte `SECURITY DEFINER`-Funktionen über das `JdbcTransaction` des Aufrufers auf.
Die Funktionen besitzen ausschließlich die für den jeweiligen Port-Aufruf nötigen Abfragen und Änderungen.
Sie erhalten Daten gebunden und verwenden fest qualifizierte Tabellennamen und einen festgelegten `search_path`.
Das Betreiber-DDL liegt als adaptereigene Ressource neben der Schemadatei. Schemaformat 1.0 führt die
Tabellenstruktur. Schema, Rollen, Funktionsdefinitionen und Rechte wendet der Betreiber vor der Laufzeit an.

Eine getrennte `NOLOGIN`-Rolle besitzt die Funktionen und erhält die nötigen Rechte auf den Tresortabellen.
Der Betreiber vergibt der Laufzeitrolle ausschließlich `USAGE` am Funktionsschema und `EXECUTE` je benötigter
Funktionssignatur. Die Einrichtung entzieht `PUBLIC` den Zugriff auf Schema und Routinen und gewährt dem
Objektlogin weder Tabellenrechte noch die Möglichkeit zum Wechsel in die Tresorrolle. Die Wirkung von
`EXECUTE` beschränkt sich auf die dokumentierten Fachoperationen. Den Aufrufmandanten und den Kontext prüft
der Adapter vor dem Funktionsaufruf. Die Funktionen binden Mandant und Kontext in jeder Datenabfrage.

**Speicheroperationen.** Der vorhandene Primärschlüssel hält `(context, token)`; der Lookup-Primärschlüssel
hält `(context, keyId, mac)`. `mac` und `sealed` werden als Base64url-Text gespeichert.
`addRef`, `release` und `reseal` koordinieren sich über die Eintragszeile. Ein Wechsel der Suchschlüssel
ist atomar. `release` bei 0 und `eraseTenant` löschen die Lookup-Zeilen vor dem Eintrag.
Eindeutigkeitsverletzungen aus den dafür benannten Schlüsseln erhalten die Vertragsform. Meldungen enthalten
keine Siegelung, MAC-Werte, Schlüsselkennung oder Mandantenkennung. Die Eindeutigkeitskollision wird im
Funktionsaufruf zurückgenommen. Ein Fehler führt auch dann zu keinem Teilzustand, wenn der Aufrufer ihn fängt.

**Prüffälle.** Das Vertragstestkit prüft Token, Suchschlüssel, Siegelung, Mandant, Kontext, Referenzzählung,
Konflikte und begrenztes Löschen gegen PostgreSQL. Die Rollenprobe führt direkten Zugriff und Rollenwechsel
als Anwendung aus. Ein getrennter Login mit Schemazugriff und ohne Funktionsfreigabe unterscheidet den
beabsichtigten Schutz an der Funktion vom Zugriff auf das Schema. Die Atomaritätsprobe beobachtet Objekt
und Tresor über eine unabhängige Verbindung nach Rollback, Commit und Ausfall der Tresoroperation.

**Zusage der Schichten.** Die Anwendung richtet die Datenbank nach der Schemaableitung ein. Der Tresor
nimmt die Werte der mitgelieferten `PseudonymVault`-Signatur entgegen. Die Verarbeitung des Klartexts,
die Schlüsselverwaltung und die produktiven Rückführungs- und Provisionierungsvorgänge folgen in ihren
Fachpfaden. Die Fälle des Slice messen die Speichergrenze mit gesiegelten Werten.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Tresor-Schemaressource ist verfügbar und eine Rollenprobe im vorhandenen
PostgreSQL-Durchstich auf dem vorgesehenen Hauptzweigstand belegt die Einrichtung der separaten Tresorrolle.

Die vorgelagerte Probe nutzt einen Wegwerfklon und temporäre Schemaobjekte mit denselben Zugriffsgrenzen.
Der Anwendungslogin darf weder Tresortabellen lesen oder ändern noch in die Tresorrolle wechseln.
Sein erlaubter Funktionsaufruf schreibt ein Tresormerkmal. Ein anderer Login ohne Funktionsfreigabe wird
abgewiesen. Dieselbe Verbindung schreibt vor dem Funktionsaufruf ein Objektmerkmal, rollt beide Schreibvorgänge
gemeinsam zurück und wiederholt sie danach mit Commit. Ein Beobachter sieht nach Rollback keines der Merkmale
und nach Commit beide. Der Beleg nennt den Basiscommit und die beobachteten Rechte- und Transaktionsergebnisse.
Die Probe ändert keine getrackten Dateien. Die dauerhafte Bindung folgt nach dem Claim in diesem Slice.

Die PostgreSQL-Vorprobe auf `308a5234` belegt die Rollenrechte sowie gemeinsamen Commit und Rollback.
[Rollen- und Transaktionsbeleg](../../../reviews/2026-12-08-slice-261-rollenprobe.md)

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Geerbte Rechte oder die Vorgabe für `PUBLIC` eröffnen einen ungewollten Zugang. Die Rollenprobe beobachtet
  den tatsächlichen Anwendungslogin und einen zweiten Login ohne Ausführungsrecht. **Ausgang:** entfallen.
  Die gezielte Direktgrant-Gegenprobe kann eine Tresortabelle lesen und widerlegt dadurch die Rollenabgrenzung.
- Ein Scope-Fehler verrät, ob ein fremder Token existiert. Die Fälle beobachten den SQL-Zugriff und
  vergleichen die Abweisung. **Ausgang:** entfallen.
  Ohne frühe Kontextprüfung erreicht der Aufruf SQL und die Verträge melden die falsche Abweisung.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die produktiven PostgreSQL-Fälle belegen Kontext, Eindeutigkeit, Zahlen- und
  Löschgrenzen. Objektmutation und Tresoroperation nutzen dieselbe JDBC-Transaktion und werden gemeinsam sichtbar.
- **Was ging anders als geplant:** Die Vorprobe legte die Rollen und eng freigegebenen Funktionen fest. Die
  Nachschau ergänzte einen Negativfall für jeden der drei DDL-Bezeichner.
- **Steering-Loop-Eintrag:** Scope wird vor dem Speicherzugriff geprüft. Der Beobachter prüft getrennte Rechte und
  beobachtet den realen Commit oder Rollback der gemeinsamen Transaktion.
- **Beobachtungs-Register:** BEO-ALL/szenario-der-nachweisliste-ohne-fall und BEO-ALL/tragende-stelle-ohne-fall
  gesichtet.
- **Folge-Slices:** Die Aufrufer für Klartextverarbeitung, Schlüsselerzeugung und Rückführungsfreigabe behalten ihre
  Lieferpunkte.
- **Belege auf `main` (`0a4512ef`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 134 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-261-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-wave-003-ablage-tresor-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
