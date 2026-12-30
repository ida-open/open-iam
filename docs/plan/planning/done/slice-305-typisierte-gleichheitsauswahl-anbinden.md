# Slice slice-305: Typisierte Gleichheitsauswahl an die Runtime anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-025 · SPEC-042 · SPEC-238 · SPEC-288 · SPEC-292 · SPEC-442.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Runtime findet lesbare Objekte nach einem gewöhnlichen oder pseudonymisierten Attribut
unter der vorgeschriebenen Prüfreihenfolge und mit lesebezogener Seitenbildung.

**Gegenstandsübernahme:** [Slice 304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
enthält diesen
vollständigen Liefergegenstand und sämtliche
zugehörigen Nachweise als Teil des gemeinsamen produktiven Runtime-Ports und trägt dessen Produktabnahme.
Die ursprünglichen Lieferpunkte bleiben hier als Herkunft der Übernahme erhalten. Der gemeinsame Plan ist am
2026-12-22 freigegeben, belegt durch die
[Nachschau](../../../reviews/2026-12-21-wave-004-runtime-strang-302-305-umplanung-nachschau.md)
und den Drift-Log-Eintrag der Roadmap.

**Abgrenzung**

- Die Abfrage bindet den vorhandenen typisierten Suchpfad. Die schreibende Pflege der Formen und die
  Indizes kommen aus dem registrierten Schema und der bestehenden Persistenzbindung.
- Die Erweiterung auf Transport-Adapter gehört in deren Anbindung. Der Driving Port verwendet das vorhandene
  `AttributeQuery` mit `addressUse` und liefert `ObjectPage`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `findByAttribute` prüft die Korrelationskennungen aus Aufrufkontext und Anfrage vor Datenzugriff.
      Fehlerform, Policy-Reihenfolge und Version/Typ folgen SPEC-042 h), SPEC-238 Nr. 3 und SPEC-288.
      E2E-039 belegt die Kennung am produktiven Port.
- [ ] Normale und pseudonymisierte Suche verwenden die vorhandene typisierte Gleichheit. SEC-29 belegt
      die lesbaren Treffer in Kennungsreihenfolge und den Folgecursor nach dem letzten lesbaren Treffer.
      Gegenfälle prüfen Attributleserechte, Adressverwendung und fehlenden Index.
- [ ] Die pseudonymisierte Gleichheitsauswahl berücksichtigt die lesbaren Schlüssel und hat keine Nebenwirkung
      am Tresor. PostgreSQL belegt das festgeschriebene Ereignis vor Antwort bzw. die Fehlerantwort bei Ausfall
      des Auditpfads. Die Antwort und das Audit nennen weder Suchwert noch Gleichheitsform.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Produktreview entfällt hier: Der Gegenstand liegt bei slice-304; dessen Plan trägt Review und Verifikation.
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, Runtime-Komposition | Update | Prüfreihenfolge, Suchbindung, sichtbare Seite und Audit. |
| PostgreSQL-Durchstich | Update | E2E-039 und SEC-29 am produktiven Aufruf und der gespeicherten Gleichheitsform. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Typisierte Indexsuche und Gleichheitsformen sind produktiv bindbar.
Die Runtime-Komposition hat die Sicherheitskontext- und Kennungsprüfung aus Slice 062.
Die produktive Gleichheitsbildung liefert
[Slice 314](../done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md).

**Rückführungen**

- `in-progress` → `next`: Die produktive Leserprüfung der Objekt- und Attributberechtigung braucht einen eigenen Träger.
- `in-progress` → `open`: Das referenzierte Schema oder die Gleichheitsform ist im Produktaufbau nicht verfügbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine gefilterte Kandidatenzeile könnte in Seitengröße oder Folgecursor einfließen.
  **Ausgang:** entfallen als eigenes Risiko dieses Slice; slice-304 §6 trägt das Risiko samt Produktnachweis.
- Ein abgelehnter pseudonymisierter Aufruf könnte das vorgeschriebene Audit verlieren.
  **Ausgang:** entfallen als eigenes Risiko dieses Slice; slice-304 §6 trägt das Risiko samt Produktnachweis.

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

- **Gegenstand:** übernommen von [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
  — der gemeinsam nachgeprüfte Runtime-Plan bindet alle vier Methoden des bestehenden Ports. Der vollständige
  Suchpfad einschließlich E2E-039, SEC-29, lesebezogener Seiten und bestätigtem Pseudonymaudit steht in dessen §2.
  Der [Nachschaubericht](../../../reviews/2026-12-21-wave-004-runtime-strang-302-305-umplanung-nachschau.md)
  und die Operator-Wellenfreigabe vom 2026-12-22 tragen die Übernahme.
- **Was ging anders als geplant:** Der Startabgleich zeigte, dass die typisierte Persistenzsuche verfügbar war,
  der gemeinsame öffentliche Runtime-Port seine vollständige produktive Bindung jedoch noch benötigte.
  304 übernimmt den vollständigen Liefergegenstand vor Beginn des Baus.
- **Steering-Loop-Eintrag:** Die vollständige Bindung eines gemeinsamen öffentlichen Ports beim Schnitt nach
  Lieferwert anhand der regulären Produktaufrufe und vollständigen Vertragsfälle prüfen. Die bestehende
  Trigger- und Trägerprüfung hat den konkreten Träger 304 ermittelt.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt/evidence/slice-305.md)
  zur Zuordnung der Runtime-Bindung. Ausgang: die Planungslücke ist geschlossen, die fachliche Lieferung in 304 offen.
- **Folge-Slices:** [slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
- **Risiken aus §6:** Beide entfallen als eigene Risiken dieses Slice und stehen in 304 §6 bis zu deren Produktabnahme.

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
