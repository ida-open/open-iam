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

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Objekt- und Relationsports speichern und lesen ihre Instanzen im nach SPEC-256 abgeleiteten Schema.
Implizite und explizite Schreibwege für verwaltete Typen und Relationen halten die Grenze aus SPEC-253.

Slice 059 liefert physische Wertformen und Sperren des Recordspeichers. Die allgemeinen Objekt- und
Relationsanwendungsfälle trägt
[slice-181](slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md).
Die vollständige Migration und die Parität der Kompositionen gehören zu Wave 007.

## 2. Definition of Done

- [ ] `ObjectStore` nutzt registrierte Typen für Livewerte, JSON-Historie, `typeOf`, `pageByValue` und
      Gleichheitsformen. `PERS-CT-04`, `PERS-CT-20` und `PERS-CT-21` belegen CAS, Eindeutigkeit, Seiten und Formen.
- [ ] Beide Speicher halten den Geltungsraum, die definierten Fremdschlüsselfehler und die Löschgrenzen.
      `PERS-CT-01`, `PERS-CT-04`, `PERS-CT-18` und `PERS-CT-22` prüfen Rollback, Enden, Scope und Löschprotokoll.
- [ ] Die Registry-basierte Komposition bindet die Speicher auf dem abgeleiteten Schema. Der negative Teil von
      `SEC-103` (a) weist verwaltete Änderungen an den in diesem Slice gebundenen Schreibwegen ab. Die Prüfung
      hält die Rangfolge aus SPEC-440. Der allgemeine Komponenten-, Regel- und Prozesspfad folgt seinen Trägern.
- [ ] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [ ] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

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

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-251` ist abgeschlossen. Die Werte- und Sperrgrundlage aus `slice-059`
liegt auf `main`. [Slice 266](../in-progress/slice-266-portable-objektwerte.md) belegt die portable Form sämtlicher
registrierter Objektattribute am Objektport.

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Der Legacy-Durchstich verwendet die bisherige Objektspaltenform. Der Vertragsnachweis installiert die
  abgeleitete Datei separat und liest Snapshot-Attribute und JSON-Historie über die produktiven Speicher.
  Eine Bestandsprobe erhält Objekt, zwei Historienversionen und Relation. **Ausgang:** bei Closure.
- Die verwaltete Abweisung hängt an Stub-Pfaden der Objektkomponente. Der direkte und eingebettete Negativweg
  beobachtet den fachlichen Code, die Auswirkung auf Audit und die unveränderten Objekte und Relationen.
  Erfordert der Weg einen eigenständigen Lieferpunkt, wird der Plan vor der Umsetzung zurückgeführt.
  **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
