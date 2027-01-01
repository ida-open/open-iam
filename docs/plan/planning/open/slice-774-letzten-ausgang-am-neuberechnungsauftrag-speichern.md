# Slice slice-774: Letzten Ausgang am Neuberechnungsauftrag speichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)

**Berührte Spec-Stellen:** `SPEC-004` (`lastCode`, d), h) und j)) · `SPEC-441` Nr. 9 (`PERS-CT-24`) · `SPEC-532` —
gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Auftrag der Neuberechnung nennt in `lastCode`, ob sein letzter Durchlauf mit `POLICY_UNAVAILABLE` oder
`POLICY_LIMIT_EXCEEDED` endete. Eine vorhandene Datenbank lässt sich dafür nachrüsten.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-767-plan-review.md)): Teil aus
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md), das sonst zu groß wäre. Port, Speicher und
Nachrüstung sind ohne das Warten lieferbar und prüfbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Warten eines Prozessschritts — [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) liest das Feld.
- Kein Entfernen bei der Wiederaufnahme —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) baut die Wiederaufnahme.
- Kein Fehlercode bei Quarantäne —
  [slice-519](slice-519-fehlercodes-erschoepfter-und-voruebergehender-auftraege-setzen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Feld:** `lastCode` entsteht, bleibt und entfällt je Ausgang eines Durchlaufs nach `SPEC-004`, in beiden
      Speichern (W18).
- [ ] **Bestand:** Eine Datenbank ohne die Spalte lässt sich nachrüsten; ihre Aufträge laufen danach weiter (W22).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `Persistence.kt` in `blf-api`, Speicher in `blf-persistence-postgresql` und Testkit, neutrales Schema und DDL-Stände, Vertragsfall, `signaturstand.txt` | update | `lastCode` am Auftrag (`SPEC-004`), Spalte optional, `PERS-CT-24` |
| `RecalculationRunner.kt` in `blf-engine` | update | `lastCode` setzen und entfernen, auch nach `writeCompared` und nach einer Ladeabweisung des Modells |
| `DdlFixtureQuellen.kt`, Migrationspaar unter `src/integration/fixtures/ddl/`, `NeutralesUpgradeIntegrationTest.kt` | update | Spalte `last_code` im Bestand (W22) |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Spalte `last_code` nachrüsten, bevor die neue Anwendung startet |
| Klasse der Neuberechnung in `blf-engine` (Tests) | update | W18 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 8 Kotlin-Dateien.

**Matrix nach Klassen** (Zellen mit den Nummern aus [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W18 | Neuberechnung endet a) mit `POLICY_UNAVAILABLE`, b) mit `POLICY_LIMIT_EXCEEDED`, c) nach b) mit einem gezählten Fehler, d) nach b) mit `COMPLETED`; e) nach b) Übernahme und Ablauf der Lease; f) nach b) Quarantäne; g) nach b) mit a); b) je als Ausnahme und aus der Rechteprüfung beim Rückschreiben (`writeCompared`); a) je als Ausnahme und als Ladeabweisung des Modells | `lastCode` a) und b) der Code; c), d) und f) fehlt; e) bleibt `POLICY_LIMIT_EXCEEDED`; g) `POLICY_UNAVAILABLE` | Unit, `PERS-CT-24` in beiden Speichern | je Übergang: Feld bleibt bzw. geht verloren |
| W22 | Bestand ohne die Spalte `last_code`: Migrationspaar, danach Übernahme und Abschluss eines vorhandenen Auftrags | Auftrag unverändert, `lastCode` fehlt; Übernahme und Abschluss gelingen | Integration | Paar fehlt; Spalte als Pflichtfeld |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-004`: `lastCode` nennt den Code des letzten Durchlaufs; entsteht im Commit nach `PENDING` | W18 a), b) und g) |
| `SPEC-004`: Übernahme und abgelaufene Lease lassen es stehen | W18 e) |
| `SPEC-004`: jeder andere Ausgang entfernt es | W18 c), d) und f) |
| `SPEC-004`: `lastCode` fehlt im Bestand | W22 |
| `SPEC-004`: Wiederaufnahme entfernt `lastCode` | Ausnahme: [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) baut die Wiederaufnahme |
| `SPEC-004`: bestimmt allein, ob ein Prozessschritt wartet | Ausnahme: [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) W4 |
| `SPEC-441` Nr. 9, `PERS-CT-24` | W18 |
| DoD Feld / Bestand | W18 / W22 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `lastCode` in `SPEC-004` steht in der Fassung vom 2026-12-25 auf `main`.

**Start** (`next` → `in-progress`):
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md),
[slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt),
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegen in `done/`; die ersten drei
ändern `blf-engine`, slice-280 erzeugt DDL-Stände. Auch
[slice-825](../done/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md) liegt in `done/`; er
ändert die Speicher der Neuberechnung und legt den Ausgang fest, auf dem W18 aufsetzt. Danach liegt
[slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) in `done/`; er ändert
`RecalculationRunner.kt` und die Ausgänge der Durchläufe, deren Code `lastCode` nennt. Neben
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) kann dieser Slice laufen. Ihm
folgt [slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md) in derselben Datei; er setzt nach der Prüfung des
letzten Versuchs den Auftrag nach `PENDING` und belegt dort `lastCode` mit AE-31, den W18 deshalb nicht nennt. Kein
Slice in `in-progress/` nennt in §3 `RecalculationRunner.kt`
(Ort: die Pläne in `in-progress/`). Das [Planreview](../../../reviews/2026-12-25-slice-767-plan-review.md) umfasst W18
und W22; ihre Wortlaute sind eingearbeitet. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25
freigegeben, nach slice-642, slice-434, slice-280 und slice-775.

**Berührungen:** [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md),
[slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md) und
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  erzeugen ebenfalls DDL-Stände. Wer später auf
`main` geht, erzeugt die Stände neu. Läuft einer davon zugleich, stimmt der Koordinator die Reihenfolge vor dem Start
ab.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md),
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) und
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Schema und Nachrüstung (W22) gehen als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Ausgang eines Durchlaufs passt zu keinem Satz von `SPEC-004`; der Architect
  entscheidet.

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

- Ohne die Nachrüstung scheitert in einer vorhandenen Datenbank jede Übernahme eines Auftrags; die Anleitung nennt den
  Schritt vor dem Start der neuen Anwendung. — **Ausgang:** bei der Closure.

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
die Persistenz und das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
