# Slice slice-583: Bestätigen unbestimmter berechneter Werte bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 ·
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1

**Berührte Spec-Stellen:** `SPEC-403` Nr. 1 bis Nr. 7 · `SPEC-348` · `SPEC-404` Nr. 3 · `SPEC-441` Nr. 4 g)
(`confirmers`) · `SPEC-443` · `SPEC-123` · `SPEC-085` (`E2E-054`) — gelesen, nicht geändert.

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

**Ziel:** Eine berechtigte Person sieht, welche berechneten Werte unbestimmt sind, was die Regel ergäbe, und bestätigt
einen Wert, an dem sie nichts gewinnt. Bei unbekannten Urhebern ist das eine dritte Person, nachdem zwei andere die
Stände bestätigt haben.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; `UndeterminedValuePort` hat nur eine Umsetzung im Testkit. Den Bau trug bisher
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) in `wave-007-kompositionen`; die
Tilgung macht Werte aber schon vorher unbestimmt und braucht diesen Ausweg.

**Warum ein eigener Slice:** Der Port ist für sich nutzbar und Voraussetzung für die Fälle mit Bestätigung in
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md).
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) behält den REST-Zugang.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein REST-Zugang nach `SPEC-405` — ihn trägt
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) mit dem REST-Adapter.
- Kein Bestätigen der Stände selbst und kein Schreiben von `confirmedBy` — das Schreiben trägt
  [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md), das Bestätigen
  [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md); hier wird `confirmers` gelesen.
- Kein Vergleich mit `baselineErased` — ihn ergänzt
  [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) mit seinem Erzeuger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Port:** `UndeterminedValuePort` hat eine Umsetzung in `blf-engine`, besteht die vorhandenen Vertragsfälle und
      ist in der Basiskomposition gebunden. Lesen, Berechtigung, Seiten und Vorschau folgen `SPEC-403` Nr. 2 und Nr.
      3; `previewDigest` ist gegen einen unabhängig berechneten Wert geprüft.
- [ ] **Bestätigen:** `confirm` schreibt Wert, Urheber der Position, Ende des Vermerks und Audit in einem Commit und
      weist nach der Reihenfolge in `SPEC-403` Nr. 4 ab. `CALCULATION_CONFIRMATION` nennt `issuer` und `principalId`
      der bestätigenden Person.
- [ ] **Unbekannte Urheber:** Vor der Bestätigung der Stände, durch eine der beiden Personen und nach erneut
      eingetragenen unbekannten Urhebern ist es `FOUR_EYES_VIOLATION`; eine dritte Person gelingt. Ein Lauf in
      `make e2e-embedded` belegt den Weg nach einem Restore.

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
- [ ] **Security-Fälle:** `SEC-55`, `SEC-102` (`SPEC-057`) laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht. Die Köpfe der Antworten aus `SEC-102` belegt
      [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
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
| `blf/core/blf-engine/src/main/` | neu | Umsetzung des Ports |
| `referenzanwendung/src/main/` (`komposition/`) | update | Bindung |
| `blf/core/blf-engine/src/test/`, `referenzanwendung/src/durchstich/` | neu | Fälle und Lauf |
| `docs/user/regelpakete.md`, `docs/user/autorisierung-einrichten.md` | update | Unbestimmte Werte finden und bestätigen, nötige Rechte |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| B1 | `POL-E2E-058` (d), (e); `POL-E2E-059` (g); `POL-E2E-061` (g); `POL-E2E-062` (f), (i), (j) mit Bestätigen; `POL-E2E-063` (d) | wie dort | wie dort, je Teilfall | `make test` |
| B2 | Bestätigende Person steht an einem Beitrag, der nicht `rejected` ist; an der Regel, die an dem Objekt noch nicht gerechnet ist; über einen zweiten Principal | `FOUR_EYES_VIOLATION`, Vermerk bleibt | je eine: allein `rejected` Beiträge; Regel nicht geprüft; Principal statt Person | `make test` |
| B3 | Nach dem Bestätigen: Berechnungsstand des Attributs; Eintrag des Attributs | Stand mit der `sequence` von `ruleStand`; Beiträge des Vermerks, jeder zusätzlich mit den Bestätigenden | Bestätigen hält keinen Berechnungsstand fest; der Eintrag nennt allein die Bestätigenden | `make test` |
| B4 | Ergebnis der Regel unbestimmt; kein Vermerk | `UNDETERMINED_CONFIRMATION_INVALID` in Vorschau und Bestätigung; `list` nennt den Wert im ersten Fall | bestätigt wird auch ohne bestimmten Wert | `make test` |
| B5 | `unknown` in einem Beitrag: Stände bestätigt; ein gelesener Stand oder der Stand der Stelle noch mit `unknown` | gelingt mit dritter Person; `FOUR_EYES_VIOLATION` | allein die Position selbst geprüft | `make test` |
| B6 | `confirm` und `preview` ohne Leserecht am Objekt bzw. am Attribut, je `HIDE` und `DENY`, auch an einem ungeschützten Attribut (`SPEC-403` Nr. 2) | `ACCESS_DENIED`, Vermerk bleibt | `calculated.value.confirm` genügt; allein geschützte Attribute gefragt | `make test` |

Diese Zellen verlangen
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) beim Bestätigen; die übrigen Teilfälle ihrer
Szenarien tragen andere Slices.

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet;
[slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md),
[slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und
[slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) liegen in
`done/`: Das Bestätigen prüft gegen die Beiträge am Vermerk und gegen die Urheber einer noch nicht
gerechneten Regel.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Lesen und Bestätigen gehen nicht in einem Review durch; dann
  zuerst Liste und Vorschau.
- `in-progress` → `open` (blockiert): `confirmers` aus
  [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)
  liefert nicht, was `SPEC-403` Nr.
  4 verlangt.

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

- Die Anschlussbedingungen zu `UndeterminedValuePort` in [wave-004-kern](../wave-004-kern.md) §4 (Initialisierung,
  Mandantenzustände, Leserechte, Bytefolge von `previewDigest`, Akteur im Audit) haben hier ihren Träger; vor dem
  Start wird die Liste gegen die Satztabelle gelesen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` (die
Anschlussbedingungen der Welle) und `BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (mehrere Wege zu
`FOUR_EYES_VIOLATION`).

Alle berührten Sub-Areas GF.
