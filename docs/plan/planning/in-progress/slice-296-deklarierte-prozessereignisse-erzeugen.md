# Slice slice-296: Deklarierte Ereignisse aus einem Prozess erzeugen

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
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 5 · `SPEC-124` · `SPEC-402` Nr. 3 · `SPEC-454` Nr. 3 · `SPEC-457` Nr. 3 ·
`SPEC-462` Nr. 7–8 und Schritttabelle · `SPEC-465` Nr. 3–4.

**Verantwortlich:** Claude (Implementer), Zweig slice-296.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `EMIT_EVENT` erzeugt einen von der Anwendung deklarierten Ereignistyp im Commit des fälligen Prozessschritts.

**Abgrenzung**

- Der bestehende `EventWriter` und die Broker-Anbindung behalten ihre Verträge. Die neue Wirkung beginnt am
  deklarierten Schritt. Andere Auslöser und deren zusätzliche Herkunft bleiben bei Slice 061.
- Die Registrierung und Ausführung von Activities folgen ihrem eigenen Plan. Die Ablaufverträge aus
  [Slice 278](../done/slice-278-produktive-prozessports-anbinden.md)
  und die Deklarationsbindung aus
  [Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  werden wiederverwendet.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Paketübergabe und Aktivierung lassen `EMIT_EVENT` für einen von der Komposition deklarierten Typ zu.
      Ein Framework- oder unbekannter Ereignistyp ergibt `PROCESS_DEFINITION_INVALID` am Schrittpfad.
      Doppelte Deklaration ergibt `EVENT_CONFIGURATION_INVALID` vor der Initialisierung (E2E-013).
- [ ] Der fällige Schritt schreibt genau ein fachliches Ereignis und seinen Ausgang in derselben Transaktion.
      PostgreSQL belegt den Umschlag und Schlüssel aus SPEC-465, Objektversion bzw. Rückfall ohne Objekt,
      `definitionId`, `instanceId`, `typeId?`, Korrelation und Urheber in der persistenten Outbox-Zeile.
      Der Nutzinhalt enthält keine Attribute und keine auslösenden Personen.
- [ ] Ausfall vor Commit, verlorene Bestätigung und doppelte Fortsetzung belegen Rollback bzw. genau eine
      festgeschriebene Ereigniswirkung. Lokaler Worker und `advance` benutzen dieselbe Schrittausführung.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] **E2E-Szenarien:** `POL-E2E-033` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`, Paketprüfung in `blf-catalog` / `blf-rules` | Update | Schrittform und Deklaration nach SPEC-005, SPEC-462. |
| `blf-process`, `EventWriter`-Bindung in der Komposition | Update | Outbox-Append in derselben Arbeitseinheit wie der Schrittausgang. |
| PostgreSQL-Durchstich | Update | E2E-013, Ereignisform, Ursachen und Wiederanlauf. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

Die Deklarationen kommen über `ProcessDeclarations` des Prozess-Teilnehmers. Der Schritt verwendet den
gebundenen Stand und die Instanzursachen. Objektversion, Outbox-Append und erneute Prozessaufnahme folgen
der festgelegten Reihenfolge aus SPEC-386 Nr. 6 und der Korrelationssperre aus SPEC-462 Nr. 6. Für ein
ausgegebenes Ereignis trifft der Kern die Rollenwahl über die vorhandene Komposition.

- **Folgelauf zu V4 aus**
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md):
  O führt zum Entzug erst hinter `EMIT_EVENT`, und ein berechnetes Attribut wurde allein durch die Änderung eines
  anderen Objekts unbestimmt, je am `EVALUATE_RULE` und am Befehl. Erwartung nach `SPEC-401` Nr. 4 a) (7): Der Versuch
  scheitert; weder `EMIT_EVENT` noch der Entzug wirkt. Rote Mutation: Die Suche nach dem nächsten Befehl geht über
  `EMIT_EVENT` hinweg.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet.
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) ist abgeschlossen.
[Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
trägt die verfügbare Ereignisdeklaration am Prozess-Teilnehmer.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der gemeinsame Outbox- und Schrittausgang erfordert
  einen zusätzlichen Portvertrag.
- `in-progress` → `open` (blockiert — Carveout?): Ein Prüf- oder Sperrpfad aus Slice 278 oder 289 fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Schritt ist mit seinem Paket- und PostgreSQL-Nachweis auf `main` integriert. `make gates` und
`make e2e-embedded` bestehen, unabhängiger Review und Verifikation sind verankert, §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Lokales Vormerken beim Outbox-Append kreuzt die Sperrfolge zum Fortschalten der aktuellen Instanz.
  **Ausgang:** bei Closure.
- Ein wiederholter Aufruf nach verlorenem Commit legt ein zweites Ereignis an. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
