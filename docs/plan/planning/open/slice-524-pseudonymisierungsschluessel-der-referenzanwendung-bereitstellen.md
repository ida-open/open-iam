# Slice slice-524: Pseudonymisierungsschlüssel der Referenzanwendung bereitstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-243](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-245](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[SPEC-246](../../../../spec/specification.md#3-defaults-und-konstanten) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-236` Nr. 3, 4 und 7 · `SPEC-237` — gelesen, nicht geändert; eine Änderung ist ein
eigener Schritt
des Architects.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzanwendung bindet einen `PseudonymKeyProvider` in `src/main`, der den MAC mit HMAC-SHA-256
ungekürzt bildet, Token aus 256 Bit von `randomBytes` liefert und Tresoreinträge mit AES-256-GCM siegelt. Heute
gibt es diese Verfahren nur in `testFixtures` (`MemoryKeyProviders`).

**Herkunft:**
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund mit dem gelesenen Pfad.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreiben pseudonymisierter Werte und Läufe — sie bauen
  [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
  [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md);
  dieser Slice liefert den Provider, den alle
  nutzen.
- Keine Schlüsselverwaltung des Betreibers — sie ist nach `SPEC-202` Nr. 9 keine Rolle des Repositories.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Ein `PseudonymKeyProvider` in `src/main` der Referenzanwendung hält `SPEC-243`, `SPEC-245` und `SPEC-246`
      und besteht die Vertragsfälle `PKP-CT-01` bis `05`; die Basiskomposition bindet ihn.
- [ ] Writer (slice-317) und Läufe (slice-280, slice-739, slice-740) laufen mit diesem Provider statt mit dem aus
      `testFixtures`.
- [ ] Jede `SPEC-*` aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren
      Wortlaut prüft; die neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von
      ihnen mehr unter „Ohne Nachweis“.
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) in **Bezug**
      bindet dieser Slice nur mit den Positionen, die er nach den Zuordnungstabellen von slice-490 und slice-492 trägt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` je Position aus **Bezug** den Zustandsraum aus dem
      Wortlaut und jeden Satz mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/` (Provider) | neu | `SPEC-243`, `SPEC-245`, `SPEC-246` |
| `Basiskomposition` (`referenzanwendung`) | update | Bindung des Providers |
| Testquellen der Referenzanwendung | update | Vertragsfälle `PKP-CT` gegen den Provider, Fälle mit Tag |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` neu erzeugt |

**Zustandsraum und Satztabelle.** Vor dem Start trägt §3 je Position aus **Bezug** die Matrix des Zustandsraums, den
der Wortlaut aufspannt, und die Satztabelle mit dem Ausgang jedes Satzes.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-317, slice-280, slice-739 und slice-740 liegen in `done/`, und §3 trägt Matrix
und Satztabelle je Position.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Provider braucht eine eigene Ablage der Schlüssel
  mit Schema; der Planner schneidet sie dann ab.
- `in-progress` → `open` (blockiert — Carveout?): Der Wortlaut zum Siegelungszähler lässt zwei Lesarten zu;
  §6 nennt sie.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine `SPEC-*` aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Provider aus `testFixtures` und der neue weichen im Format der Token ab. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Hauptcode der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: kein Eintrag betrifft den Provider.

Alle berührten Sub-Areas GF.
