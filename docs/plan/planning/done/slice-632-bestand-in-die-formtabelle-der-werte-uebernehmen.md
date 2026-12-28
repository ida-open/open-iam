# Slice slice-632: Bestand in die Formtabelle der Werte übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln,
c)) · [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Konsequenzen)

**Berührte Spec-Stellen:** `SPEC-256` Nr. 2 und Nr. 9 e) und f) · `SPEC-235` Nr. 7 e) · `SPEC-237` Nr. 3 · `SPEC-240`
Nr. 3 · `SPEC-241` Nr. 1 · `SPEC-124` · `SPEC-402` Nr. 3 c) · `SPEC-418` · `SPEC-462` Nr. 6 c) · `SPEC-492` Nr. 3 a) —
gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-632.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Richtet eine Bereitstellung die Tabelle `pfv_` an einem Typ mit Objekten ein, übernimmt sie den Bestand.
Läuft dabei noch ein Prozess oder ist ein Ereignis zu einer Objektänderung offen, bricht sie ohne Wirkung ab.

**Warum ein eigener Slice:** Der Schritt läuft einmal je Installation und berührt weder Speicher noch Auswertung. Es
gibt noch kein Release; betroffen sind heute nur Entwicklungsbestände.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Formen für frühere Werte unter weiteren Schlüsseln — sie sind ohne Klartext nicht bildbar; eine frühere
  Version erhält nur ihre eigene Form.
- Keine Spalte für `stepDeferrals` —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Übernahme:** Ein Target nimmt die neutrale Schemadatei der Anwendung (Pflichtangabe), bestimmt daraus die
      Tabellen `pfm_` und `pfv_` je Typ (`SPEC-256` Nr. 9), richtet die fehlenden `pfv_` in einer Transaktion ein und
      füllt sie. Führt die Datei keine `pfv_`, endet der Lauf mit Fehler (B1 bis B3, B6, B7, B9, B10).
- [x] **Abbruch:** Eine Instanz in `RUNNING` oder ein offenes `ObjectChanged.v2` bricht den Lauf vor jeder Wirkung ab;
      die Meldung nennt Art und Zahl, keine Werte (B4, B5, B8).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `d72e6a5ef` und auf `main` nach dem Merge (`7d3053aa0`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/`: neue Klasse `ValueFormUpgradePlan` neben `StandCauseUpgradePlan.kt` | neu | Pflichtangaben und Schemadatei prüfen, je `pfv_` das Schemapaar für den Generator schreiben, sein DDL lesen |
| ebenda `Referenzschema.kt` | update | Profile `value-form-upgrade-plan` und `value-form-upgrade` |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/`: neue Klasse `PostgresValueFormUpgrade` neben `PostgresStandCauseUpgrade.kt` | neu | Sperren, Prüfung und Übernahme in einer Transaktion |
| ebenda `AdvisoryLockKeys.kt` | update | Schlüssel der Sperre des Upgrades |
| `tools/repo/`: neues Skript `value-form-upgrade.sh`, dazu `tools/repo/gradle.sh`, `tools/repo/environment-inventory.txt`, `repo.mk` | neu / update | Target `value-form-upgrade`, Ablauf Paar, Generator, Übernahme; Verwender von `realpath` |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`: neue Klasse `ValueFormUpgradePlanTest`, dazu `ToolConnectionTest.kt` | neu / update | B7; Kennwort der neuen Adresse bleibt verborgen |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/`: neue Klasse `FormtabelleDerWerteUpgradeIntegrationTest`, `PersistenzTestumgebung.kt`; `blf/adapters/driven/blf-persistence-postgresql/src/test/`: `DdlFixtureQuellen.kt`, `AdvisoryLockKeysTest.kt` | neu / update | B1 bis B6, B8 bis B10; Quelle der Fixtures; Schlüssel der Sperre |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/`: Ausgangsstand `formtabellen-vorher` und je `pfv_` ein Migrationspaar | neu | Ausgang mit einem klein und einem mit Großbuchstaben geschriebenen stabilen Attribut an einem Typ und einem stabilen Attribut am Typ ohne Objekte; DDL aus dem Generator |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Bedienung |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Targetzeile, Beschreibung der neuen Fälle, Matrix, Stempel aus den Läufen |

**Größe:** etwa 4 Kotlin-Dateien im Hauptcode und 6 in den Tests.

**Abgleich mit dem Code beim Start (2026-12-24).** Die Aussagen dieses Abschnitts zu `RegisteredTableNames`,
`SnapshotSchemaTables`, den Spalten von `blf_outbox`, `blf_expected_event` und `blf_process_instance` und zu `state`
stimmen am Stand `f1f59b81a`. Drei Ergänzungen ohne neue Festlegung:

- Die Schemadatei führt CHECK-Ausdrücke für `ENUM`; der Ressourcenleser des Adapters weist sie ab. Gelesen wird sie
  deshalb wie in `StandCauseUpgradePlan` in der Referenzanwendung.
- Das Paar für den Generator führt je `pfv_` allein die Tabelle ihres Fremdschlüssels, einmal ohne und einmal mit der
  `pfv_`. Die Migrationspaare der Fixtures haben dieselbe Form.
- Eine Installation ohne das Prozessmodul führt weder `blf_process_instance` noch `blf_expected_event`. Dort läuft
  keine Instanz, und das Merkmal nach (a) entfällt; die Merkmale (b) und (c) gelten.

**Schemadatei als Pflichtangabe.** Die Upgrade-Targets ohne Schemaangabe (Berechnungsstand, Vermerke,
Prozessaktivierung) legen Tabellen mit festem Namen an. `make stand-cause-upgrade-plan` verlangt die Schemadateien.
`make object-version-provenance-upgrade-plan` nimmt sie wahlweise und fällt sonst auf die Basiskomposition zurück.
Dieser Rückfall geht hier nicht: Kein Typ der Referenzanwendung führt ein stabiles Attribut, der Lauf fände also nichts.
Die Datei schreibt die Anwendung im Build mit `PostgresSchema.derive`.

**Zuordnung aus der Schemadatei.** `pfm_` und `pfv_` eines Attributs tragen dieselben 16 Hexziffern, und ihr
Fremdschlüssel nennt `obj_<typeId>`. Die Spalte `a_<attributeId>` steht in Kleinschreibung, die Hexziffern entstehen
aber aus der `attributeId` wie deklariert (`SPEC-256` Nr. 2 und Nr. 9). Aus der Spalte allein lässt sich der Name also
nicht bilden, etwa bei `emailAddress`. Der Lauf nimmt die `attributeId` deshalb aus den Schlüsseln von `state` in
`obj_<typeId>_history`: Es gilt der Schlüssel, für den `<typeId>.<Schlüssel>` die Hexziffern ergibt. Findet er keinen,
obwohl `pfm_` Zeilen führt, bricht er ab.

**DDL.** Das gepinnte d-migrate erzeugt es aus der Datei, je `pfv_` getrennt; der Lauf wendet allein das der fehlenden
Tabellen an.

**Reihenfolge.** Der Lauf steht vor jeder anderen Migration, die `pfv_` anlegt; die Bedienung sagt es zuerst. Fehlt zu
einer `pfv_` der Datei die `pfm_` oder die Tabelle `obj_` in der Datenbank, legt der Lauf diese `pfv_` nicht an, sondern
nennt sie als Aufgabe der übrigen Migration. Führt die Historie für ein solches Attribut dennoch Werte der Form
`D1.<keyId>.<mac>`, bricht er ab. Fehlt danach keine andere `pfv_`, endet er ohne Wirkung.

**Sperren.** Der Lauf nimmt zuerst die Sperre des Upgrades und `ACCESS EXCLUSIVE` auf alle Tabellen des Ausgangs, danach
prüft er.

**Offenes Ereignis.** Verarbeitung heißt die der Prozesse (`SPEC-492` Nr. 3 a), `SPEC-462` Nr. 6 c)); nur sie liest
frühere Werte. Ein `ObjectChanged.v2` ist abgeschlossen verarbeitet, wenn (a) `blf_expected_event` seine `event_id` im
selben Mandanten führt, (b) `handled_at` gesetzt ist oder (c) `sent_at` plus `EVENT_CAUSES_RETENTION` erreicht ist, weil
der Empfang es dann abweist (`SPEC-402` Nr. 3 c)). Sonst ist es offen. Die Frist ist Pflichtangabe des Laufs. Ist das
Merkmal nach (a) schon abgelaufen und entfernt, bricht der Lauf ab; das ist die sichere Seite, und die Bedienung sagt
es. Nach dem Versand ist `type` leer: Eine solche Zeile ohne Merkmal zählt als offen, weil ihre Art nicht mehr lesbar
ist.

**Matrix nach Klassen.** Jede Zelle hat ihren Fall; jede genannte Mutation lief auf dem Stand `daadee889`, die
der Isolationsstufe in B8 auf `7cba7376c`, und macht ihren Fall rot.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Objekt mit geltendem Wert und Formen unter `k1` und `k2`; `attributeId` einmal klein geschrieben, einmal mit Großbuchstaben; eine frühere Version führt das Attribut zusätzlich in anderer Schreibung | beide Zeilen aus `pfm_` stehen unter der Form des geltenden Werts; dieser Schlüssel zählt nicht | Integration | Ablage unter der jeweiligen Form; Hexziffern aus dem Namen der Spalte gebildet; Vergleich ohne Unterschied der Schreibung |
| B2 | frühere Version mit anderem Wert; dieselbe Form in mehreren Versionen; auch eine Form gleich der des geltenden Werts | je verschiedener Form eine Zeile unter sich selbst, mit der `keyId` aus der Form; die Zeilen des geltenden Werts aus `pfm_` bleiben | Integration | frühere Versionen fehlen; Lauf scheitert an der doppelten Form |
| B3 | Version ohne Wert, `TOKENIZED`-Wert, Klartext einer Version vor der Deklaration; zweiter Mandant mit gleicher Kennung | keine Zeile für die ersten drei; übernommen werden allein Werte der Form `D1.<keyId>.<mac>`; Zeilen je Mandant getrennt | Integration | jeder Wert wird übernommen; Mandant fehlt |
| B4 | Instanz in `RUNNING`; je eine in `COMPLETED`, `FAILED`, `ABORTED` | `RUNNING` bricht ab, Tabelle nicht angelegt, die Meldung nennt Art und Zahl, keine Werte; die übrigen brechen nicht ab | Integration | Prüfung auf `RUNNING` fehlt; jede Instanz bricht ab |
| B5, offen | (a) Zeile ohne Merkmal; (b) mit `sent_at` innerhalb der Frist, ohne `blf_expected_event` | Abbruch, Tabelle nicht angelegt; Meldung wie B4 | Integration | (a) Prüfung fehlt; (b) `sent_at` gilt als verarbeitet |
| B5, verarbeitet | (c) `blf_expected_event` vorhanden, `handled_at` und `sent_at` leer; (d) allein `handled_at`; (e) `sent_at` nach Ablauf der Frist; (f) nicht versandtes Ereignis anderer Art ohne Merkmal | kein Abbruch | Integration | (c) allein die Spalten der Outbox zählen; (d) allein `blf_expected_event` zählt; (e) Frist nicht gelesen; (f) Art nicht gelesen |
| B6 | Abbruch mitten in der Übernahme; Typ ohne Objekte; zweiter Lauf nach Erfolg, dazwischen Formen entfernt | keine Teilwirkung; leere Tabelle; bestehen die `pfv_` des Ziels, endet der Lauf ohne Prüfung und ohne Wirkung mit „bereits eingerichtet“, auch wenn seither Formen entfernt wurden | Integration | mehrere Transaktionen; der zweite Lauf füllt nach |
| B7 | Datei ohne `pfv_`; `pfv_` ohne zugehörige `pfm_` oder ohne die Tabelle `obj_` ihres Fremdschlüssels; Angabe der Datei oder der Frist fehlt | Fehler vor der Verbindung | Unit | leere Menge gilt als Erfolg; je Angabe: Vorgabewert statt Fehler |
| B8 | eine zweite Verbindung hat eine Instanz in `RUNNING` geschrieben und noch nicht festgeschrieben, wenn der Lauf beginnt | der Lauf wartet und bricht nach ihrem Commit ab, auch in einer Sitzung mit `REPEATABLE READ` | Integration | Prüfung vor der Sperre; Isolationsstufe nicht gesetzt |
| B9 | `pfm_` mit Zeilen, aber kein Schlüssel der Historie ergibt ihre Hexziffern; ein Ziel mit zwei `pfv_`, von denen eine besteht | im ersten Fall Abbruch ohne Wirkung; im zweiten entsteht und füllt sich allein die fehlende, die andere bleibt unverändert | Integration | Attribut ohne Treffer wird übergangen; eine vorhandene Tabelle beendet den Lauf |
| B10 | (a) zwei stabile Attribute in der Datei, `pfm_` nur für eines vorhanden; (b) wie (a), aber die Historie führt Formen des anderen | (a) die `pfv_` des vorhandenen entsteht und ist gefüllt, die andere fehlt und ist genannt; (b) Abbruch ohne Wirkung | Integration | (a) fehlende `pfm_` bricht ab; oder die leere `pfv_` wird angelegt; (b) Historie nicht gelesen |

**Grenzen der Belege:**

- Kein automatischer Fall fährt das Skript mit dem Generator. B7 hält die Schemapaare gegen die der Migrationspaare,
  deren DDL der Generator schreibt; den ganzen Weg belegt der Lauf von Hand unten.
- B8 belegt das Warten an einer offenen Prozessinstanz. Ein zweiter gleichzeitiger Lauf des Upgrades hat keinen Fall.
- Ein Klartext, der genau die Form `D1.<keyId>.<mac>` hat, ist von einer Form nicht zu unterscheiden und wird
  übernommen; die Zeile kopiert ihn aus der Historie desselben Objekts.
- Der Lauf kennt den Zustand der Schlüssel nicht und übernimmt auch Formen eines vernichteten Schlüssels.
  `PURGE_KEY_FORMS` entfernt sie danach: Ohne die `pfv_` eines Attributs kann dieser Lauf dort nicht abgeschlossen
  sein, weil `removeForms` beide Tabellen liest. Den Nachweis führt
  [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md),
   B16a und B16b.

**Lauf von Hand:** `make value-form-upgrade` auf Commit `7cba7376c` an PostgreSQL 19 mit der Vorgabe
`repeatable read`. Bestand: das Schema `formtabellen-vorher`, ein Objekt mit zwei Versionen und je einer Form von
`email`, eine Zeile in `pfm_`, ein offenes `ObjectChanged.v2`.

| Aufruf | Exit | Ausgabe und Wirkung |
|---|---|---|
| mit offenem Ereignis | 2 | „Übernahme abgebrochen, der Bestand ist unverändert: 0 laufende Prozessinstanzen (RUNNING), 1 offene Ereignisse (ObjectChanged.v2)“; keine `pfv_` |
| nach gesetztem `handled_at` | 0 | „Formtabellen der Werte eingerichtet: …“ mit allen drei `pfv_`; die geltende und die frühere Form stehen je unter sich selbst |
| Wiederholung | 0 | „Formtabellen der Werte bereits eingerichtet“ |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-256` Nr. 9 f) Satz 1: Zeilen aus `pfm_` unter der Form des geltenden Werts | B1, B10 |
| f) Satz 1: jede Form einer früheren Version unter sich selbst | B2, B3 |
| f) Satz 2: Abbruch bei `RUNNING` oder offenem `ObjectChanged.v2`, ohne Wirkung | B4, B5, B6, B8 |
| f) Satz 3: Grund | Ausnahme: Begründung, keine Zusage |
| `SPEC-256` Nr. 9 e): Aufbau der Tabelle, vorhandene Zeile bleibt | B2, B9; der Aufbau selbst: Bestand, `PostgresSchemaTest` |
| `SPEC-256` Nr. 2 und Nr. 9: Spalte klein geschrieben, Hexziffern aus der `attributeId` wie deklariert | B1, B9 |
| `SPEC-235` Nr. 7 e): Formen je Wert unter der Form der Version | B1, B2 |
| `SPEC-237` Nr. 3, `SPEC-241` Nr. 1: nur stabile Formen, alter Klartext bleibt | B3 |
| `SPEC-240` Nr. 3: entfernte Formen entstehen nicht neu | B6 |
| `SPEC-402` Nr. 3 c), `SPEC-462` Nr. 6 c), `SPEC-492` Nr. 3 a): abgeschlossen verarbeitet | B5 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Konsequenzen: Zeitpunkt ohne laufende Instanz und ohne offenes Ereignis; nur eigene Form | B2, B4, B5 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function | Ausnahme: Keine Zeile dort prüft den Bestand; Träger ist diese Matrix |
| DoD Übernahme: Pflichtangabe, Fehler ohne `pfv_`, eine Transaktion, füllen | B7, B6, B1 bis B3, B9, B10 |
| DoD Abbruch vor jeder Wirkung | B4, B5, B8 |
| DoD Abbruch: Meldung nennt Art und Zahl, keine Werte | B4, B5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist vom Nutzer freigegeben (2026-12-24).

**Einplanung** (`open` → `next`): Der Planreview hat den Start blockiert
([Bericht](../../../reviews/2026-12-24-slice-632-plan-review.md)); F-1 bis F-8 sind eingearbeitet. Die Nachschau
ist bestanden.

**Start** (`next` → `in-progress`): Die Nachschau ist bestanden.
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) liegt
in `done/`. Der Slice hält
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-635](../in-progress/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) nicht auf.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Bedienung (Target, Skript, Doku) und Übernahme trennen sich.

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

- Zwischen Prüfung und Übernahme könnte ein Prozess starten; die Sperren aus §3 schließen das aus, B8 belegt es —
  **Ausgang:** entfallen. B8 wartet auf einen offenen Schreiber und bricht nach dessen Commit ab. Ohne Tabellensperre,
  mit der Prüfung davor oder ohne gesetzte Isolationsstufe wird der Fall rot; die Verifikation hat das selbst gefahren.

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

**Closure, 2026-12-24.** `make value-form-upgrade` richtet die fehlenden Formtabellen der Werte aus der Schemadatei der
Anwendung ein und füllt sie in einer Transaktion aus dem Bestand. Läuft noch ein Prozess oder ist ein
`ObjectChanged.v2` offen, bricht der Lauf ohne Wirkung ab und nennt Art und Zahl.

- **Was hat funktioniert:** Der Planreview klärte vor dem Bau, woran ein offenes Ereignis zu erkennen ist und woher der
  Lauf die Typen kennt. Danach fand kein Review einen Fehler an der Übernahme selbst.
- **Was ging anders als geplant:**
  - F-1: Der Lauf setzte keine Isolationsstufe. Unter `repeatable read` als Vorgabe der Datenbank hätte die Prüfung
    nach der Sperre einen gerade festgeschriebenen Prozess nicht gesehen. Der Lauf setzt jetzt `READ COMMITTED`, und B8
    fährt mit der anderen Vorgabe.
  - B10 kam beim Start hinzu: Fehlt die `pfm_` zu einer `pfv_` der Datei, bleibt diese der übrigen Migration.
- **Review und Verifikation:** beide nicht blockierend
  ([Review](../../../reviews/2026-12-24-slice-632-review.md),
  [Verifikation](../../../reviews/2026-12-24-slice-632-verifikation.md)). F-1 bis F-4 sind eingearbeitet. Die
  Verifikation fuhr 36 eigene Mutationen, alle rot, und den ganzen Weg über das Target. V-1 steht bei den Grenzen in §3.
- **Nach dem Merge:** `make gates` auf `main`, `7d3053aa0`, Exit 0.
- **Übergabe:**
  [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
  belegt mit B16a und B16b, dass Formen eines vernichteten Schlüssels nach der Übernahme entfernt werden.
  Bis dahin hält allein die Lesesicht sie aus Vergleichen heraus.
- **Lerneintrag, benannte Lücke:** Eine Prüfung nach einer Sperre sieht nur dann den Stand, auf den sie gewartet hat,
  wenn die Transaktion danach neu liest. Das hängt an der Isolationsstufe, und deren Vorgabe gehört dem Betreiber. Der
  Fall zur Sperre war grün, weil die Testdatenbank die übliche Vorgabe hat.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Ein Fall zu einer Sperre mit anschließender Prüfung läuft
  auch in einer Sitzung mit `repeatable read` als Vorgabe.
- **Beobachtungs-Register:** neu
  [Prüfung nach der Sperre](../observations/BEO-ALL/pruefung-nach-der-sperre-ohne-festes-lesebild/evidence/slice-632.md)
  (F-1). F-2 bis F-4 ohne Eintrag: im Slice behoben. V-1 ohne Eintrag: Der Träger bestand schon.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Der Folge-Slice nennt B16a und B16b und liegt in
  `open/`. Der Beleg im Register liegt vor. Die Prüfung der Wellen-Closure steht aus.
- **Risiko aus §6:** entfallen, Begründung dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make test` | `c98643118` | 0 |
| `make contract-test` | `c98643118` | 0 |
| `make integration-test` | `c98643118` | 0 |
| `make spec-abdeckung` | `c98643118` | 0 |
| `make gates` | `d72e6a5ef` | 0 |
| `make e2e-embedded` | `d72e6a5ef` | 0 |
| `make keycloak-e2e-embedded` | `d72e6a5ef` | 0 |

`d72e6a5ef` trägt gegenüber `c98643118` allein Stempel. Der Diff ändert Dateien unter `referenzanwendung/`, deshalb
liefen beide E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7. Ihre Laufnachweise nennen `d72e6a5ef` mit sauberem Arbeitsbaum:
276 Fälle bei `e2e-embedded`, 14 und 1 bei `keycloak-e2e-embedded`, kein Fehler, keiner übersprungen. Danach kommen
`main` (`e2c197630`) und die Closure hinzu. Laut `git diff --name-only` ändern sie allein Dateien unter `docs/` und
`spec/`; nach Nr. 6 b) dort gelten die Läufe weiter. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert
`blf-persistence-postgresql`, die Referenzanwendung und `tools/repo`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start am 2026-12-24
gegen das [Register](../observations/README.md) wiederholt: keine offene Beobachtung zum Gegenstand. Für den Lauf
beachtet: `BEO-ALL/plan-nach-code`, `BEO-ALL/fitness-mutation-wirkungslos`, `BEO-ALL/anleitung-nennt-weg-ohne-fall`.

Alle berührten Sub-Areas GF.
