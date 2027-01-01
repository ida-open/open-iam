# Slice slice-801: Einschränkungen einer Fachdomäne im Arbeitsbereich führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0231](../../adr/0231-einschraenkungen-externer-fachdomaenen.md) ·
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md) ·
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md)

**Berührte Spec-Stellen:** `SPEC-1013` · `SPEC-411` Nr. 2, Nr. 6 b), Nr. 7 und Nr. 10 · `SPEC-446` Nr. 1, Nr. 5 und Nr.
7 · `SPEC-674` Nr. 3 c) und e) · `SPEC-677` Nr. 6 f) · `SPEC-301` Nr. 5 b) und Nr. 6 a) · `SPEC-085` (`E2E-069`) ·
`SPEC-057` (`SEC-542`) — gelesen, nicht geändert.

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

**Ziel:** Eine Fachdomäne außerhalb des Frameworks hält ihre Einschränkungen in der Ablage fest und erkennt nach einem
Restore, welche der Stand nicht enthält. Bis sie das ausgewertet hat, beginnt in ihr keine Erweiterung, auch wenn der
Betreiber den Restore nicht angibt; Entzüge laufen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht das Auswerten durch eine wirkliche Fachdomäne — das baut sie selbst; hier genügen zwei Testmodule.
- Nicht `RestrictionLedger` und Restore-Sperre —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md).
- Nicht eine Aufbewahrungsfrist — sie ist nicht zugesagt.
- Nicht der Löschlauf der Zeitsteuerung —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); wer von beiden später schließt,
  führt D-2 und D-3 (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Arbeitsbereich:** `restrictions` mit `record`, `states` und `list`, Übertragung, Rückstand und Löschen des
      Mandanten (S-1 bis S-7, A-1, A-2, D-1 bis D-4).
- [ ] **Zurückhalten und Start:** `InitializationHoldCheck` ist Pflicht, und die Initialisierung prüft Tabelle und
      Ablage (H-1 bis H-5, B-1, B-2, B-4).
- [ ] **Anleitungen:** Betreiber: Verhalten beim Start, Berichtigen eines Eintrags in falscher Form, Port gebunden
      lassen, solange ein Mandant Einträge haben kann. Fachdomäne: erlaubter Inhalt, Pflicht und Ende des Zurückhaltens,
      Verhalten bei `UNREADABLE` und `DISABLED`.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf
      dem
      Stand für `main`; §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [ ] Der Slice ändert Start und Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor
      dem Review.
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

Den Arbeitsbereich legt [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md) an, die Bibliothek
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839; vor
`next/` wird die Tabelle gegen
den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/`, `tools/repo/ports/signaturstand.txt` | update | `ModuleWorkspace.restrictions`, `DomainRestrictions`, `RestrictionInput` |
| `blf/core/blf-engine/` | update | Arbeitsbereich, Übertragung als eigene Art der Ablage, Rückstand im Bericht, Löschen, Bindung an die Fachdomäne |
| `blf/adapters/driven/blf-persistence-postgresql/`, Schemaressource, DDL der Integration | update | Tabelle `blf_domain_restriction` |
| `blf/adapters/driven/blf-archive-postgresql/` | update | Prüfung der vierten Tabelle allein mit einem Modul mit `restrictions` |
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update | `InitializationHoldCheck` als Pflicht einer Fachdomäne mit `restrictions` |
| `blf/testing/blf-testing/` | update | Speichervertrag zu `blf_domain_restriction`, Double |
| `referenzanwendung/src/durchstich/` | neu | `E2E-069` mit zwei Testmodulen |
| `docs/user/betrieb-restore.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa 20 Kotlin-Dateien (Schätzung), 21 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A-1 | Modul mit `restrictions`, Port nicht gebunden, Ablage nicht abgeschaltet | `PORT_NOT_CONFIGURED` mit `DomainRestrictionArchive` | Unit | Port nur beim ersten `record` geprüft |
| A-2 | `restrictions` an `iam` gebunden; zwei Module an derselben Fachdomäne | je `PORT_NOT_CONFIGURED` | Unit | zweite Bindung ersetzt die erste; `iam` zulässig |
| S-1 | `E2E-069` (a): Einschränkung, eine zurückgerollte, Ablage zeitweise nicht erreichbar | die Einschränkung gelingt, der Rückstand steht in `blf.archive.pending.age` und `pendingArchiveEntries`; danach genau ein Eintrag, keiner zur zurückgerollten | E2E | Übertragen vor dem Commit; Rückstand ohne diese Art |
| S-2 | (c) (1): Eintrag einer Fachdomäne in falscher Form | `UNREADABLE` allein für diese; ein Logeintrag `WARN` mit Mandant, Fachdomäne und `entryId`, ohne anderen Wert | E2E | Eintrag übersprungen; `UNREADABLE` für beide; Wert im Log |
| S-3 | (c) (2): Tabelle der Einträge nach dem Start nicht lesbar, danach wieder | `UNREADABLE` für beide, danach vollständig; die Instanz bedient, ein Entzug läuft | E2E | verkürzte Liste; Instanz hält an |
| S-4 | (h): `list` vor `READY`; bei gesperrtem Mandanten | `NOT_INITIALIZED`; `TENANT_SUSPENDED` | E2E | Zustand des Mandanten nicht geprüft; vor `READY` leere Liste |
| S-5 | (f): `objectId`, `kind`, Schlüssel und Wert von `codes`, Zahl der `codes`, je außerhalb der Form; bekannte `entryId` mit anderem Inhalt | Programmfehler ohne Wirkung; der Wert steht in keinem Log | E2E; Grenzen je Feld Unit | Form eines Werts nicht geprüft; anderer Inhalt überschreibt |
| S-6 | bekannte `entryId` mit gleichem Inhalt, nachdem die Ablage den Eintrag verloren hat; `states` davor, danach und für eine unbekannte Kennung | erneut `PENDING`, danach `ARCHIVED` und genau einmal in der Ablage; die unbekannte fehlt in `states` | Unit | bekannter Eintrag bleibt `ARCHIVED`; unbekannte gilt als `PENDING` |
| S-7 | `installationId` mit und ohne `INSTALLATION_ID`; zwei Instanzen übertragen denselben Eintrag; Fehler bei einem Mandanten | Wert der Installation bzw. leer; ein Eintrag; andere Mandanten und Arten der Ablage laufen weiter | Unit | Wert aus der Eingabe; ein Backoff für alle |
| H-1 | (b): dieselbe Komposition ohne `InitializationHoldCheck` | `PORT_NOT_CONFIGURED`, nichts wird bedient | E2E | fehlender Vertrag nicht geprüft |
| H-2 | (b): Restore vor den Eintrag, mit und ohne `RestoreNotice`; Auswerten erst nach mehreren Arbeitsläufen | `list` nennt den Eintrag, `states` nicht; davor kein erweiternder Schreibaufruf, der Entzug läuft; danach wirkt das Ergebnis der Fachdomäne | E2E | Abfrage allein mit `RestoreNotice`; Framework wendet den Eintrag an |
| H-3 | Fachdomäne ohne `restrictions` und ohne den Vertrag | startet | Unit | Pflicht für jede Fachdomäne |
| H-4 | (g): abgeschaltete Ablage, offener erweiternder Auftrag | `DISABLED`; der Auftrag läuft, sobald das Modul die Ursache beendet | E2E | Bibliothek hält bei `DISABLED` weiter an |
| H-5 | gesperrter Mandant mit offenem Entzug und offener Erweiterung | kein Auftrag läuft; nach dem Aufheben läuft der Entzug, die Erweiterung erst nach dem Auswerten | Unit | Ursache endet mit dem Aufheben |
| B-1 | (d): Modul mit `restrictions`; je ein Lauf: Tabelle der Einträge fehlt; ist ohne Leserecht; sie und `blf_archive_mark` fehlen | `ARCHIVE_CONFIGURATION_INVALID`; `parameter` nennt `blf_archive_domain_restriction:MISSING`, `blf_archive_domain_restriction:NOT_READABLE`, `blf_archive_mark:MISSING` | E2E | Tabelle nicht geprüft; `parameter` leer; Gründe vertauscht; die letzte statt der ersten genannt |
| B-2 | (d): Tabelle fehlt, kein Modul mit `restrictions` | `READY` | E2E | Tabelle immer verlangt |
| B-4 | (d): Ablage beim Start nicht erreichbar | `ARCHIVE_UNAVAILABLE`, nichts wird bedient | E2E | Start gelingt ohne erreichbare Ablage |
| D-1 | (e): Löschen eines Mandanten mit ausstehendem und übertragenem Eintrag; davor Löschen eines Objekts, dessen Kennung ein Eintrag in `objectId` nennt | nach dem Löschen des Objekts bestehen die Einträge; nach dem des Mandanten kein Eintrag von ihm in Ablage und Datenhaltung, die des anderen bleiben | E2E | `purge` wird nicht gerufen; ausstehender Eintrag bleibt; Löschen des Objekts entfernt Einträge |
| D-2 | (e): Modul ausgetragen, zuerst ohne, dann mit gebundenem Port; eigener Lauf bei abgeschalteter Ablage | `DELETION_PENDING` mit Logeintrag, der `DomainRestrictionArchive` nennt; dann `DELETED`; abgeschaltet `DELETED` ohne Port und ohne `purge` | E2E | Löschlauf ohne Port endet mit `DELETED` |
| D-3 | (e): Abbruch nach `purge` | die Einträge der Datenhaltung bestehen noch, der nächste Lauf ruft `purge` erneut | E2E | Datenhaltung zuerst geleert |
| D-4 | ausstehender Eintrag ab `erasureStartedAt`; laufender Versand beim Beginn des Löschens | kein späterer Eintrag in der Ablage; das Löschen beginnt erst nach dem laufenden Versand | Unit | Versand prüft `erasureStartedAt` nicht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-1013` Nr. 1: Pflicht des Ports | A-1; Port und Typen: Ausnahme, [slice-800](slice-800-eintraege-einer-fachdomaene-in-der-ablage.md) |
| Nr. 2: Bindung an genau eine Fachdomäne | A-2, S-2 |
| Nr. 2 a) / b) / c) | S-1, S-5, S-6, S-7 / S-6, H-2 / S-2, S-3, S-4, H-4 |
| Nr. 3: Form; keine Werte in Log, Fehler, Trace und Metrik | S-5; S-2, S-5 |
| Nr. 3: keine Personendaten | Ausnahme: verantwortet die Fachdomäne; Anleitung |
| Nr. 4: Übertragen, Rückstand, mehrere Instanzen | S-1, S-7 |
| Nr. 5: Zurückhalten bis zum Auswerten; `DISABLED`; gesperrter Mandant | H-1, H-2, H-3; H-4; H-5 |
| Nr. 5: `RestrictionLedger.confirmed` ist bis dahin falsch | Ausnahme: beantwortet die Fachdomäne; Anleitung, das Testmodul in H-2 antwortet so |
| Nr. 6: Prüfung der ganzen Ablage | B-4 |
| Nr. 7: Tabelle allein mit einem Modul mit `restrictions` | B-1, B-2 |
| Nr. 8: Löschen; abgeschaltete Ablage | D-1 bis D-4; D-2 |
| `SEC-542` | S-3, S-2, H-2, D-1; `DRA-CT-01` bis `DRA-CT-03`: [slice-800](slice-800-eintraege-einer-fachdomaene-in-der-ablage.md) |
| [ADR-0231](../../adr/0231-einschraenkungen-externer-fachdomaenen.md), Fitness Function, `E2E-069` (a) bis (h), je `make e2e-embedded` | S-1 / H-1, H-2 / S-2, S-3 / B-1, B-2, B-4 / D-1 bis D-3 / S-5 / H-4 / S-4 |
| DoD Arbeitsbereich / Zurückhalten und Start / Anleitungen | A-1, A-2, S-1 bis S-7, D-1 bis D-4 / H-1 bis H-5, B-1, B-2, B-4 / Review der Anleitungen gegen `SPEC-1013` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-800](slice-800-eintraege-einer-fachdomaene-in-der-ablage.md) und
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) liegen in `done/`; mit
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) liegen
[slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md),
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und
[slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) dort. Kein Zweig eines Slice in
`in-progress/` ändert gegenüber `main` `blf-provisioning` oder `blf-archive-postgresql`
(`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3. Der Nutzer hat den Bau noch nicht
freigegeben.

[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) und
[slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md) sind keine
Voraussetzung.

**Löschlauf:** Liegt [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) beim Start
nicht auf `main`, ruft der Test zu D-1 das Entfernen des Mandanten wie in
[slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md), und D-2 und D-3 gehen an
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); §7 nennt das. Sonst belegt dieser
Slice beide am Löschlauf der Zeitsteuerung.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Zurückhalten (H-1 bis H-5) geht als eigener Slice direkt danach; bis dahin
  bindet keine Komposition ein Modul mit `restrictions`.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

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

- Geht die Datenhaltung verloren, bevor ein Eintrag übertragen ist, fehlt er in der Ablage; das ist die Grenze aus
  `SPEC-411` Nr. 2 und steht in der Anleitung — **Ausgang:** bei der Closure.
- Ein Mandant mit Einträgen wird ohne gebundenen Port nicht gelöscht (D-2) — **Ausgang:** bei der Closure.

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
`blf-provisioning`, die beiden PostgreSQL-Adapter, `blf-testing` und die Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag`,
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
