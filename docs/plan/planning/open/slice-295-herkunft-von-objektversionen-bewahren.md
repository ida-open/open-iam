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

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice.

**Ziel:** Die Objektpersistenz liefert zu einer mandantengebundenen Objektversion die für den Prozessentscheid
erforderliche Herkunft. Version, Ereignisbezug und Herkunft werden gemeinsam festgeschrieben. Ein bestätigter Beleg
bleibt nach Bereinigung der Outbox lesbar und folgt den Vorgaben für Löschung und Pseudonymisierung der Historie.

**Übernimmt:** Den Persistenz-Port aus [Slice 057](slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
Die Spezifikation aus [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bestimmt die Form
des Belegs einschließlich Urhebern, Ereignisbezug und positions- und wegbezogener Herkunft belegter Prozessschreibungen.

**Abgrenzung**

- Slice 057 erzeugt die Positions- und Wegbelege im produktiven Prozessschritt und belegt Kandidatenwahl,
  Rückwechsel und Fehlerabschluss. Dieser Slice belegt den lesenden und schreibenden Persistenzvertrag
  einschließlich gespeicherter Testbelege.
- Der vorhandene Versionsleser bleibt für seine bisherigen Aufrufer erhalten. Form und Namen des ergänzenden
  Vertrags sowie der Upgrade-Schritte folgen der nachgezogenen Spezifikation.

## 2. Definition of Done

- [ ] Der Port unterscheidet Version mit Beleg, Altversion ohne Beleg, fehlende Version und Lesefehler.
      Der Mandantenfilter trennt gleiche Kennungen. Die vorhandene Versionslesung behält ihr Verhalten.
- [ ] PostgreSQL belegt echte Versionsschreibungen, gebundene Ereignis- und Ursachenbelege, Wiederanlauf nach
      Outbox-Bereinigung und gemeinsamen Rollback von Version und Beleg. Das neutral abgeleitete Upgrade erhält
      alte Versionen. Bereinigung und Löschung halten die Vorgaben für die Historie.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und Verifikation mit Report unter `docs/reviews/`.
- [ ] Doku-Update, soweit ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder Ausgang.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: Objektversionsleser und Schreibvertrag | ergänzen | Historische Herkunft im Transaktions- und Mandantenkontext lesen und schreiben |
| `blf-persistence-postgresql`: registrierte Objekthistorie | ergänzen | Atomare Ablage und Löschung der Belege, neutrales Schema und Upgrade |
| Kern- und PostgreSQL-Fälle | ergänzen | Vertragsfälle, Altbestand, echter Versionscommit, Rollback und Outbox-Bereinigung |

Die vom Objektbefehl und seinem Ereignis stammende Herkunft am jeweiligen Versionsschreibpfad binden. Testdaten
für belegte Prozessschreibungen verwenden den neuen Schreibvertrag. Die Löschprüfung benutzt den produktiven
Objektlöschpfad und prüft das Verschwinden zugehöriger Belege. Die DDL folgt aus dem neutralen Schema und dem
gepinnten d-migrate.

## 4. Trigger

**Start** (`next` → `in-progress`): [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ist
`Accepted`. Der Spec-Nachzug legt Lesefälle, atomare Schreibgrenze, Persistenzform und Altversionen ohne Beleg fest.

**Rückführungen**

- `in-progress` → `next`: Ein für den Beleg erforderlicher Schreibpfad braucht zusätzlichen eigenständigen
  Lieferwert und wird vorgezogen.
- `in-progress` → `open`: Portvertrag oder neutrales Schema lassen einen nötigen Beleg offen.

## 5. Closure-Trigger

Der Vertrag und der PostgreSQL-Durchstich belegen zusammen die Schnittstelle, ihre atomare Ablage und ihren
historischen Lebenszyklus auf dem Hauptzweig. §7 verankert Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die bereinigte Outbox ist die letzte Quelle eines Belegs. Der Durchstich liest die Herkunft nach realer
  Bereinigung und erneut aus einer frischen Transaktion. **Ausgang:** bei Closure.
- Die alte Version bleibt lesbar, der Herkunftsmangel wird fälschlich als leere Urhebermenge behandelt.
  Die Vertragsfälle trennen Altversion, fehlende Version und Lesefehler. **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** bei Closure.
- **Was ging anders als geplant:** bei Closure.
- **Steering-Loop-Eintrag:** bei Closure.
- **Beobachtungs-Register (`../observations/`):** bei Closure.
- **Folge-Slices:** [Slice 057](slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
- **Risiken aus §6:** bei Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` nach `harness/conventions.md`). Der neutrale
Objektpersistenz-Vertrag und seine PostgreSQL-Bindung folgen den bestehenden Modulgrenzen.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
führt lesbare Altversion, fehlenden Beleg und produktiven PostgreSQL-Nachweis als getrennte Prüffälle.
