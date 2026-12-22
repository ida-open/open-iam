# Slice slice-581: Quellmengen berechneter Werte führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschumfang,
berechneter Wert“ ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 1 ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-997` Nr. 1 bis Nr. 5 · `SPEC-683` · `SPEC-004` j) und l) · `SPEC-441` Nr. 4 f) und
Nr. 9 (`PERS-CT-34`, `PERS-CT-35`) · `SPEC-446` · `SPEC-256` Nr. 1 · `SPEC-301` Nr. 5 · `SPEC-386` Nr. 6 · `SPEC-532`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Zu jedem gespeicherten berechneten Wert steht je Version fest, aus welchen Objekten er allein über
Berechnungen stammt, auch über mehrere Stufen. Der Wert und seine Quellmenge entstehen im selben Commit, und ein
gleichzeitiges Löschen eines Quellobjekts geht nicht verloren.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; das Repo führt keine Herkunft berechneter Werte. Ohne sie findet eine Löschung die Werte nicht mehr, sobald
die Beziehung zum gelöschten Objekt schon entfernt ist.

**Warum ein eigener Slice:** Er ist die Grundlage von
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) und ändert Schreibweg, Port und Datenhaltung.
Mit der Tilgung zusammen wären es mehr als drei Liefer-Punkte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Tilgungsauftrag beim Löschen, kein Worker und keine Tilgung im Betrieb — sie tragen
  [slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) und
  [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md). Der Port entsteht hier vollständig,
  damit sich der Signaturstand einmal ändert; `erase`, `openErasure` und `closeErasure` ruft bis dahin allein der
  Vertragsfall.
- Keine Quellmengen für nicht berechnete Attribute — ein durch einen Befehl übernommener Wert ist Wert des neuen
  Objekts (`SPEC-997` Nr. 1 b)).
- Keine Aussage zu Urhebern — die Quellmenge geht in keine Prüfung auf eigene Vorteile ein (`SPEC-997` Nr. 1 d)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ablage:** `DerivationStore` steht in `blf-api` und hat eine Umsetzung in beiden Persistenzadaptern.
      `PERS-CT-34` und `PERS-CT-35` laufen in `make contract-test` und `make integration-test`. `ObjectStore.delete`
      entfernt die Quellmengen des gelöschten Objekts, das Löschen des Mandanten alle.
- [ ] **Schreiben:** Jede Transaktion der Neuberechnung, die einen berechneten Wert zurückschreibt, bestätigt oder
      unbestimmt setzt, schreibt seine Quellmenge nach `SPEC-997` Nr. 1 bis Nr. 3 mit. Fälle belegen direkte und
      mehrstufige Quellen, den nicht gewählten Zweig, die Vereinigung bei gleichem Wert, die weitergetragene Version
      und das inzwischen gelöschte Quellobjekt.
- [ ] **Bestand:** Die Bereitstellung richtet die Ablage in einer vorhandenen Datenhaltung ein und legt je Typ mit
      berechneten Attributen einen Aktivierungsauftrag an. Danach führt jeder geltende Wert eine bestimmte Menge,
      frühere Versionen behalten `unknown`. Die Betreiberanleitung nennt den Schritt und die Bedingung an die Uhren
      der Instanzen (`SPEC-997` Nr. 5 b)).

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich
      vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/` | neu | `DerivationStore` und seine Typen; Signaturstand |
| `blf/core/blf-engine/src/main/` (`ObjectWriteBack.kt`, `RecalculationPreparation`, `RecalculationRunner.kt`) | update | Quellmenge bilden, Quellobjekte halten, im Commit schreiben |
| `blf/adapters/driven/blf-persistence-postgresql/` | update | Adapter, neutrales Schema, DDL |
| `blf/testing/blf-testing/` | update | Double, Vertragsfälle `PERS-CT-34` und `PERS-CT-35` |
| `referenzanwendung/`, `tools/repo/`, `repo.mk` | update | Bindung, Einrichtung im Bestand |
| `docs/user/betrieb-restore.md`, `docs/referenzanwendung/` | update | Bereitstellung, Bedingung an die Uhren |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet, und kein Slice in `in-progress/`
ändert den Rückschreibweg der Neuberechnung in `blf-engine` oder das Grundschema der Persistenz.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Einrichtung im Bestand verlangt mehr als ein Schema und
  die vorhandene Aktivierung; dann trägt ein Folge-Slice den dritten Liefer-Punkt.
- `in-progress` → `open` (blockiert): Eine Quelle nach `SPEC-997` Nr. 1 a) ist am Rückschreibweg nicht erreichbar, und
  die Spezifikation nennt keinen Weg.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zahl der Datensätze je Wert und Dauer der geteilten Sperren sind eine Annahme der ADR, nicht gemessen; ein Lauf von
  `make skalierungsmessung` vor und nach dem Bau hält sie fest (Ort: §7). — **Ausgang:** bei der Closure.
- Die einmalige Neuberechnung im Bestand kann lange dauern; die Anleitung nennt, woran der Betreiber ihr Ende erkennt.
  — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (jede Zelle mit roter
Mutation) und `BEO-ALL/wachstum-gespeicherter-urhebermengen-ungemessen` (auch Quellmengen wachsen durch Vereinigung).

Alle berührten Sub-Areas GF.
