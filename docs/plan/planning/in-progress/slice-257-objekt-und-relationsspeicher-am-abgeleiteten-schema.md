# Slice slice-257: Objekt- und Relationsspeicher am abgeleiteten Schema

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-253 Nr. 10 d) · SPEC-256 · SPEC-441 Nr. 4 und Nr. 9`.

**Verantwortlich:** Codex (Zweig slice-257)

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Objekt- und Relationsports speichern und lesen ihre Instanzen im nach SPEC-256 abgeleiteten Schema.
Die bestehenden Objektbefehle `create` und `update` schützen verwaltete Typen nach SPEC-253 Nr. 10 d).

Slice 059 liefert physische Wertformen und Sperren des Recordspeichers.
[Slice 181](../open/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md)
bindet denselben Schutz bei `delete`, direkten Relationsänderungen und eingebetteten Relationen.
Die vollständige Migration und die Parität der Kompositionen gehören zu Wave 007.

## 2. Definition of Done

- [x] `ObjectStore` nutzt registrierte Typen für Livewerte, JSON-Historie, `typeOf`, `pageByValue` und
      Gleichheitsformen. `PERS-CT-04`, `PERS-CT-20` und `PERS-CT-21` belegen CAS, Eindeutigkeit, Seiten und Formen.
- [x] Beide Speicher halten den Geltungsraum, die definierten Fremdschlüsselfehler und die Löschgrenzen.
      `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18` und `PERS-CT-22` prüfen Rollback, Enden, Scope und Löschprotokoll.
- [x] Die Registry-basierte Komposition bindet die Speicher auf dem abgeleiteten Schema. Der negative Teil von
      `SEC-103` (a) weist `create` und `update` verwalteter Objekte ohne eingebettete Relationsänderungen ab.
      Die Prüfung hält die Rangfolge aus SPEC-440. Die Abweisung wird auditiert und lässt den Stand unverändert.
- [x] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | update | Snapshot-Abbildung, Zustandshistorie, Formen und transaktionale Löschgrenzen |
| `blf-engine` und Referenzkomposition | update | Verwaltete Schreibgrenze und produktive Registry-Bindung |
| Datenbank- und Portfälle, `harness/README.md` | update | Verträge auf abgeleiteter Ausgabe, Altdaten- und Negativproben |

Die PostgreSQL-Fixtures registrieren zulässige Typ- und Relationskennungen. Beide bestehenden Vertragsläufe
verwenden ihre fachlichen Fälle weiter. Ein Negativlauf variiert die Löschaktion beider zusammengesetzter
Fremdschlüssel zwischen `RESTRICT` und der Voreinstellung. Der Adapter meldet beim Löschen referenzierter
Objekte `OBJECT_REFERENCED` und beim Einfügen einer Relation mit fehlendem Ende `RELATION_INVALID`.

Die Objektlöschung sperrt die aktuelle Version vor dem Entfernen der Formen. Die beiden Löschläufe arbeiten
mit einer einmal ausgewählten Zeilenmenge, die Mandant und fachlichen Schlüssel bindet. Das Löschprotokoll
behält beim Wiederholen den ersten Zeitpunkt und den Bestätigungszustand. `typeOf` und `pageByValue` lesen
allein Liveobjekte des Mandanten. `FORM_TABLE` bestimmt die Treffermenge vor ihrer Seitengrenze.
Die produktive PostgreSQL-Probe liest alle portablen Objektwertarten nach SPEC-001 aus Live- und Versionszeilen
und prüft `pageByValue` für verschiedene indizierte Dezimal-, Datums- und Zeitwerte. Beim Zeitwert vergleicht
sie die in Slice 266 normalisierte Mikrosekunde mit Live-Wert, Historie und Suchtreffer.

Die gewählten Registry-Snapshots binden Adapter, Schemadatei und Objektkomponente der Basiskomposition.
Die PostgreSQL-Fixture richtet diesen Pfad aus der abgeleiteten Datei ein. Die bisherigen Durchstiche und
die Messkomposition wählen ihren Bestandsaufbau ausdrücklich. Der Datenbankadapter behält die gewählte
Schemaform im laufenden Betrieb. Der Registry-Nachweis nutzt Anlegen und Lesen am normalen Objektport.

`typeOf` fragt die bekannten Live-Tabellen im Mandanten ab. Wenn eine beschädigte Datenbank dieselbe UUID
in zwei Typen des Mandanten führt, meldet der Adapter einen neutralen Integritätsfehler. Ein eigener
Fixture-Fall belegt ihn. Eine nur in einem fremden Mandanten vorhandene UUID ergibt `null`.

Die Historie hält einen unbestimmten Wert unter seiner logischen Attributkennung als `{"undetermined":true}`.
Die Live-Zeile nennt seine Kennung in `undetermined_attributes`. Drei Versionen eines optionalen berechneten
Attributs belegen die Unterscheidung zwischen fehlend, unbestimmt und bestimmt.

Das Löschprotokoll erhält den Zeitpunkt eines Eintrags mit der PostgreSQL-Zeitspalte und einer Spalte für
den Rest unter einer Mikrosekunde. Die älteren Zeilen behalten ihren gespeicherten Zeitpunkt mit einem
Rest von 0 Nanosekunden. PERS-CT-22 prüft zwei Zeitpunkte derselben Mikrosekunde in umgekehrter UUID-Reihenfolge
sowie eine Wiederholung mit abweichendem Zeitpunkt.

Die Bestandsprobe überträgt eine Identität mit zwei Historienversionen und einer Relation zu einer zweiten
Live-Identität aus dem bisherigen Schema in eine getrennt abgeleitete Registry-Datenbank. Sie erhält
Mandant, Kennungen, Schemaversionen und Werte. Der Objektport liest diesen Stand und schreibt eine weitere
Version. Die vollständige Migration und die Behandlung unvollständiger Bestandswerte bleiben bei Wave 007.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-251` ist abgeschlossen. Die Werte- und Sperrgrundlage aus `slice-059`
liegt auf `main`. [Slice 266](../done/slice-266-portable-objektwerte.md) belegt die portable Form sämtlicher
registrierter Objektattribute am Objektport.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Der Legacy-Durchstich verwendet die bisherige Objektspaltenform. Der Vertragsnachweis installiert die
  abgeleitete Datei separat und liest Snapshot-Attribute und JSON-Historie über die produktiven Speicher.
  Eine Bestandsprobe erhält Objekt, zwei Historienversionen und Relation. **Ausgang:** entfallen. Registry-DDL und
  Bestandsübertragung sind im produktiven PostgreSQL-Fall belegt.
- Die verwaltete Abweisung muss in den bestehenden Objektbefehlen und den bei Slice 181 gebundenen Pfaden
  im richtigen Rang wirken. Die Fälle hier
  zeigen `ACCESS_DENIED` bei fehlender Berechtigung und bei erlaubtem Zugriff die verwaltete Abweisung.
  Beide Fälle halten Objektstand und Zielwirkungen unverändert. **Ausgang:** entfallen für create und update. Slice
  181 trägt den separaten Nachweis der übrigen Schreibpfade.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Basiskomposition bindet Objekt- und Relationsspeicher an die abgeleitete
  Registry-DDL.
  PostgreSQL belegt Live- und Versionswerte, Mandantengrenze, Fremdschlüssel, Gleichheitsformen, Suche und
  Löschprotokoll.
  Die Bestandsübertragung erhält beide Versionszeilen und die Relation. Die regulären Objektbefehle ordnen Dubletten
  fachlich zu und weisen verwaltete Objekte nach der Zugangsprüfung ab.
  [Verifikation](../../../reviews/2026-12-08-slice-257-verifikation.md).
- **Was ging anders als geplant:** Listensuche und Textlisten mit U+0000 benötigten eigene PostgreSQL-Gegenproben.
  Die zur Registry-Basiskomposition gehörenden Regelpakettabellen sind jetzt neutrale Katalogressourcen.
- **Steering-Loop-Eintrag:** Wertproben für eine PostgreSQL-Darstellung halten Live- und Historienwert, Suchtreffer,
  Reihenfolge und einen wörtlichen Markerkandidaten zusammen.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall`, mit dem PostgreSQL-Beleg zu Textlisten.
- **Folge-Slices:** Slice 181 trägt den Schutz weiterer Schreibpfade. Slice 270 übernimmt die vom Betreiber
  bestätigte verlustfreie Abbildung und den Umstieg für skalaren PostgreSQL-Objekttext. Die unabhängige
  PostgreSQL-Probe hat die bisherige TEXT-/VARCHAR-Grenze in beiden Kompositionen belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
