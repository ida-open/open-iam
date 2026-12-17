# Slice slice-168: Szenarien der Rückführung und der Läufe mit dem Kern (Ereignisse, Scanner, 501 Objekte)

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-484` · `SPEC-242` · `SPEC-057` · `SPEC-239` · `SPEC-441` · `SPEC-241` · `SPEC-288`
Träger nach
[slice-492](../in-progress/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-242`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien, die `slice-138` am Port nicht bauen konnte, laufen gegen den Kern in `blf-security`:
`PSEUDO-E2E-006` mit dem Ereignis `REIDENTIFICATION` je Versuch ohne Klartext und dem Scanner, `SEC-24` (a) bis (f)
einschließlich (d) „Freigabe für ein anderes Objekt oder Attribut“ (am Port nicht ausdrückbar, `execute` nimmt allein
`grantId`) und dem Leserecht je Attribut (die Fixture kennt es nur als Gesamtrecht), `PSEUDO-E2E-009` über 501 Objekte
und der Lauf `REKEY_VAULT` selbst.

Die Fixture von `ReidentificationScenarios` (`mixedObject`, `makeNotReidentifiable`, aus `slice-166`) hat im Kern ihre
Umsetzung: ein Objekt mit stabilem und rückführbarem Attribut, und ein Tresoreintrag, der fehlt, oder ein vernichteter
Schlüssel.

Dazu die Mittel aus `slice-167`: `setReady` (beide Fixtures), `bindIdentityManagement` und `assign` (Zuordnung eines
Principals zu einer Identität nach Art und Zustand), `failResolution` (Ausfall von Tresor oder Provider bei der
Auflösung), `commandIdRetention` (Dauer der Aufzeichnung einer `commandId`) und `principal` mit Aussteller; im Kern
braucht jedes eine Umsetzung, die den Zustand herstellt, den der Port nicht herstellt.
`G-217-2` (aus `slice-217`): Ohne eingebundene Identitätsverwaltung gibt es weder Zuordnung noch Person
(`SPEC-346` Nr. 3 f)); dass die Person dort nicht zählt, ist am Port nicht herstellbar und steht als Teil-Vermerk von
`PSEUDO-E2E-006.19`. Ob der Kern es herstellen kann (Zuordnung vor der Einbindung), prüft dieser Slice; gelingt es,
bekommt `006.19` den Fall und die Verletzung `PERSON_CHECKED_UNBOUND`.
Dazu kommen aus `slice-217` Identität und Person je Zuordnung (`assign` mit `AssignedIdentity`; der Wechsel der
Person einer Dienstidentität; die im Sicherheitskontext genannte Identität, `PSEUDO-E2E-006.19` und `.20`) und aus
`slice-219` Mandantenzustand, Uhr des Laufports und Löschen eines Objekts, soweit diese Slices vor diesem laufen; sonst
zieht jener Slice sie im Kern nach. Aus `slice-219` sind es `setTenantState` (beide Fixtures, Zustände `ACTIVE`,
`SUSPENDED`, `DELETION_PENDING`, `DELETED`), `deleteObject` (`ReidentificationFixture`) sowie `advance` und
`commandIdRetention` (`PseudonymizationRunFixture`), und zwei Reste, die am Port nicht herstellbar oder nicht sichtbar
sind: `G-219-1` (das Leserecht je Objekt: `principal` kennt es nur als Gesamtrecht; die Wiederholung von `request` nach
dem Löschen endet für einen Principal mit Leserecht allein an einem anderen Objekt mit `ACCESS_DENIED`, `SPEC-443`
Nr. 4: Frage auf Typebene; `PSEUDO-E2E-006.22` bekommt den Fall samt Verletzung `REPEAT_AFTER_DELETE_OBJECT_LEVEL`)
und `G-219-2` (ein abgewiesenes `request` im gesperrten Mandanten legt keine Freigabe an, `SPEC-300` Nr. 3 d): der
Port zählt keine Freigaben; der Kern prüft die Tabelle).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien, die am Port sichtbar sind — `slice-138` (gebaut) und `slice-166` (festgelegte Abweisungen); sie
  bleiben Fälle gegen Testdoubles und laufen zusätzlich mit der Fixture des Kerns (§2).
- `PrincipalIdentity` (G-1) — Träger ist die Roadmap, Zeile `wave-004-kern` (Rest aus `slice-052`); dieser Slice liest
  ihn, ohne ihn zu tragen.
- Die Adapter-Vertragsfälle für PostgreSQL und `blf-archive-postgresql` trägt `wave-003-persistenz`. Dieser Slice
  trägt die Kernfälle mit Port-Doubles und den physischen Zustandsnachweis für die Rückführungsfreigabe.


Der PostgreSQL-Durchstich zu `PSEUDO-E2E-006.24` beobachtet `blf_reidentification_grant` in der primären
Datenhaltung mit einer frischen Verbindung. Eine Abweisung an der Berechtigungsprüfung lässt den Zustand
`APPROVED` oder `REQUESTED` bestehen. Berechtigte Aufrufe an der Zeitgrenze stellen den Ablauf fest. Das
gilt für `read` sowie für das wegen der Frist abgewiesene `decide` oder `execute`. Die SQL-Abfrage sieht
daraufhin `EXPIRED`, und die Zeile behält diesen Zustand auch nach zurückgestellter Uhr.
Die Prüfreihenfolge bindet [SPEC-239 Nr. 3 g) und 4](../../../../spec/specification.md#spec-239--rückführung).
Die Tabelle bindet [SPEC-441 Nr. 6](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `PSEUDO-E2E-006` (Ereignis `REIDENTIFICATION` je Versuch ohne Klartext, Scanner) und `SEC-24` (a) bis (f) laufen
      gegen den Kern grün und sind rot, wenn eine der geprüften Eigenschaften gebrochen wird (Mutation im Klon).
      Der Teilfall `006.24` belegt im primären PostgreSQL-Durchstich die fortbestehende Zeile mit Status `EXPIRED` (§1).
- [ ] `PSEUDO-E2E-009` über 501 Objekte (mehr als eine Gruppe) und der Lauf `REKEY_VAULT` laufen gegen den Kern grün;
      die Lesepunkte nach dem Anlegen und nach der ersten Gruppe (`SPEC-241` Nr. 2) sind gehalten.
- [ ] Die Szenarien von `ReidentificationPort` und `PseudonymizationRunPort` laufen auch mit der Fixture des Kerns: Er
      setzt `setReady`, `bindIdentityManagement`, `assign`, `failResolution` und `commandIdRetention`
      (`ReidentificationFixture`) sowie `setReady` und `principal` mit Aussteller (`PseudonymizationRunFixture`) um, und
      jedes Szenario, das sie nutzt, bleibt dabei grün. Dazu der Prüfauftrag `G-217-2` (§1): Der Kern stellt
      entweder die Zuordnung vor der Einbindung her, und `006.19` bekommt den Fall samt `PERSON_CHECKED_UNBOUND`,
      oder der Teil-Vermerk von `006.19` bleibt mit der Begründung aus der Prüfung. Dazu die Mittel aus `slice-219`
      (`setTenantState`, `deleteObject`, `advance` und `commandIdRetention` des Laufports) und die Prüfaufträge
      `G-219-1` (Leserecht je Objekt, Fall in `006.22`) und `G-219-2` (keine Freigabe nach abgewiesenem `request`).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Stelle `SPEC-242` trägt mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security` (`test`) | neu bzw. update | Kernszenarien gegen die Rückführung aus slice-279 und die Läufe aus slice-280 |
| `blf/testing/blf-testing/src/main` | update | Szenarien der Driving Ports um die Kern-Anteile (Ereignis, Scanner, 501 Objekte, `REKEY_VAULT`, `SEC-24`) |
| `blf/testing/blf-testing/src/test` | update | Fixture mit Leserecht je Attribut und mit Freigabe für ein anderes Objekt oder Attribut |
| Primärer PostgreSQL-Durchstich | update | Zustandsnachweis für `PSEUDO-E2E-006.24` an `blf_reidentification_grant` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-138`, [slice-279](slice-279-produktive-rueckfuehrung-anbinden.md)
und [slice-280](slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegen in `done/`. `blf-security`
führt die produktiven Umsetzungen von `ReidentificationPort` und `PseudonymizationRunPort`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Szenarien teilen sich nach Port: Rückführung (`SEC-24`)
  und Läufe (`REKEY_VAULT`, 501 Objekte).
- `in-progress` → `open` (blockiert — Carveout?): Eine Änderung an den Port-Verträgen blockiert die Kernszenarien.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Slice der Welle, der die Rückführung baut, schneidet diese Szenarien in seine DoD und dieser Slice verdoppelt
  sie — **Ausgang:** bei Closure.
- Der Aufbau von `PSEUDO-E2E-009` (angehaltener Worker für die Lesepunkte, `SPEC-241` Nr. 2) ist am Kern nicht
  herstellbar — **Ausgang:** bei Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert);
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert); `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`: ein Lauf trägt
höchstens die zwei Liefer-Punkte oben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
