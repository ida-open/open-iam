# Slice slice-295: Herkunft von Objektversionen bewahren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Berührte Spec-Stellen:** SPEC-256 · SPEC-386 · SPEC-402 · SPEC-440 · SPEC-441.

**Verantwortlich:** Codex (Zweig `slice-295`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice.

**Ziel:** Die Objektpersistenz liefert zu einer mandantengebundenen Objektversion die für den Prozessentscheid
erforderliche Herkunft. Version, Ereignisbezug und Herkunft werden gemeinsam festgeschrieben. Ein bestätigter Beleg
bleibt nach Bereinigung der Outbox lesbar und folgt den Vorgaben für Löschung und Pseudonymisierung der Historie.

**Übernimmt:** Den Persistenz-Port aus
[Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
Die Spezifikation aus [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bestimmt die Form
des Belegs einschließlich Urhebern, Ereignisbezug und positions- und wegbezogener Herkunft belegter Prozessschreibungen.

**Abgrenzung**

- Slice 057 erzeugt die Positions- und Wegbelege im produktiven Prozessschritt und belegt Kandidatenwahl,
  Rückwechsel und Fehlerabschluss. Dieser Slice belegt den lesenden und schreibenden Persistenzvertrag
  einschließlich gespeicherter Testbelege.
- Der vorhandene Versionsleser bleibt für seine bisherigen Aufrufer erhalten. Form und Namen des ergänzenden
  Vertrags sowie der Upgrade-Schritte folgen der nachgezogenen Spezifikation.

## 2. Definition of Done

- [x] Der Port unterscheidet Version mit Beleg, Altversion ohne Beleg, fehlende Version und Lesefehler.
      Der Mandantenfilter trennt gleiche Kennungen. Die vorhandene Versionslesung behält ihr Verhalten.
- [x] Die produktiven Pfade für Anlage, Änderung und Neuberechnung schreiben Version und Herkunft atomar mit dem
      Ereignis. PostgreSQL belegt die Kennung, den fachlichen Zeitpunkt und die Korrelation am selben Ereignis.
      Der Abbruch rollt Version, Beleg und Outbox zurück. `record` weist die Altversion, fehlende Version und
      den zweiten Beleg für dieselbe Version getrennt ab.
- [x] Das neutral abgeleitete Upgrade erhält alte Versionen mit SQL-NULL im Herkunftsfeld. Der Beleg bleibt
      nach Outbox-Bereinigung in einer frischen Transaktion lesbar. Objekt- und Mandantenlöschung löschen ihn
      mit der Historie. Die Probe prüft das `CauseSet` derselben Mutation, den Schutz der gebundenen Urheber
      und die erlaubte historische Form pseudonymisierter Werte nach SPEC-441 Nr. 4 f).
- [x] `make gates` grün.
- [x] Unabhängiger Review und Verifikation mit Report unter `docs/reviews/`.
- [x] Doku-Update, soweit ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder Ausgang.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: Objektversionsleser und Schreibvertrag | ergänzen | Historische Herkunft im Transaktions- und Mandantenkontext lesen und schreiben |
| `blf-persistence-postgresql`: Objekthistorie beider Speicherbindungen | ergänzen | Atomare Ablage und Löschung der Belege, neutrales Schema und Upgrade |
| `blf-engine`: `EngineObjectWriter`, `ObjectComponent.writeBack` | ergänzen | Ereignisgebundene Belege in Anlage, Änderung und Neuberechnung |
| Kern- und PostgreSQL-Fälle | ergänzen | Vertragsfälle, Altbestand, echter Versionscommit, Rollback und Outbox-Bereinigung |

Anlage und Änderung laufen über `EngineObjectWriter`, Neuberechnung über den direkten Aufruf in
`ObjectComponent.writeBack`. Beide Pfade binden genau die im Commit geschriebene Ereigniskennung, den
fachlichen Zeitpunkt und die Korrelation. Der Beleg für eine Prozessschreibung entsteht im Test über
denselben Port. Die produktive Erzeugung von Feld- und Wegbelegen folgt in Slice 057.

`record` akzeptiert nach SPEC-441 Nr. 4 f) nur eine in derselben UnitOfWork geschriebene Version und nur
einen Beleg. Der Versionsleser und der ergänzende Vertrag tragen dieselbe registrierte Historie. Der
`PostgresObjectStore` bleibt der vorhandene Fallback der Basiskomposition und bindet denselben Vertrag
für die damit unterstützten Typen. Die DDL für `obj_<typeId>_history.provenance` folgt als nullbares JSON
nach SPEC-256 Nr. 2 c) aus dem neutralen Schema und dem gepinnten d-migrate.

## 4. Trigger

**Start** (`next` → `in-progress`): [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ist
`Accepted`. Der Spec-Nachzug legt Lesefälle, atomare Schreibgrenze, Persistenzform und Altversionen ohne Beleg fest.

**Rückführungen**

- `in-progress` → `next`: Ein für den Beleg erforderlicher Schreibpfad braucht zusätzlichen eigenständigen
  Lieferwert und wird vorgezogen.
- `in-progress` → `open`: Portvertrag oder neutrales Schema lassen einen nötigen Beleg offen.

## 5. Closure-Trigger

Der Vertrag und der PostgreSQL-Durchstich belegen zusammen die produktiven Versionsschreibpfade, ihre atomare
Ablage und ihren historischen Lebenszyklus auf dem Hauptzweig. Version ohne Beleg, fehlende Version und
Lesefehler bleiben unterscheidbar. §7 verankert Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die bereinigte Outbox ist die letzte Quelle eines Belegs. Der Durchstich liest die Herkunft nach realer
  Bereinigung und erneut aus einer frischen Transaktion. **Ausgang:** entfallen.
- Die alte Version bleibt lesbar, der Herkunftsmangel wird fälschlich als leere Urhebermenge behandelt.
  Die Vertragsfälle trennen Altversion, fehlende Version und Lesefehler. **Ausgang:** entfallen.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der Writer bindet Version, Ereignis und Ursachen atomar. Der gespeicherte Beleg
  bleibt nach der Outbox-Bereinigung lesbar. Das neutrale Upgrade erhält den historischen Versionsbestand.
- **Was ging anders als geplant:** Die Upgrade-Prüfung klassifiziert Historien anhand ihres Versionsschlüssels
  und prüft unter der Sperre die vollständige Tabellenmenge auch bei einem vorhandenen Typ namens `audit_history`.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-295-code.md),
  [Nachschau R6](../../../reviews/2026-12-09-slice-295-code-r2.md) und
  [Nachschau R7](../../../reviews/2026-12-09-slice-295-code-r3.md).
- **Steering-Loop-Eintrag:** Für Betreiber-Upgrades neben dem vollständig erzeugten Plan einen lauffähigen
  Teilplan am tatsächlichen Vollkatalog prüfen. Die PostgreSQL-Probe liest nach Abweisung dasselbe Altschema.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-295.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-295-verifikation.md).
- **Folge-Slices:** [Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
- **Risiken aus §6:**
  Beide Risiken entfallen: Die Herkunft bleibt nach Outbox-Bereinigung lesbar. Der Port unterscheidet SQL-NULL im
  Altstand, eine fehlende Version und einen Lesefehler.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` nach `harness/conventions.md`). Der neutrale
Objektpersistenz-Vertrag und seine PostgreSQL-Bindung folgen den bestehenden Modulgrenzen.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
führt lesbare Altversion, fehlenden Beleg und produktiven PostgreSQL-Nachweis als getrennte Prüffälle.
