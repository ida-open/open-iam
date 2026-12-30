# Slice slice-808: Fremde und verdeckte Zeilen in der Audit-Prüfung melden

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
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)

**Berührte Spec-Stellen:** `SPEC-441` Nr. 7 · `SPEC-222` Nr. 4 a), b) (2) und e), Nr. 5 (a) bis (d) · `SPEC-352` Nr. 1 —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-808)

**Autor:** Claude (Planner). **Datum:** 2026-12-26.

---

## 1. Ziel und Abgrenzung

**Ziel:** Fügt jemand in den Bestand der Audit-Kette der Installation eine Zeile mit fremder Kennung ein, oder in eine
Kette eine Zeile mit `sequence` 0 oder kleiner, meldet die Prüfung sie. Der Restore zählt eine fremde Zeile nicht zur
Kette.

**Anlass:** Beide Zeilen bleiben heute unbemerkt, die Prüfung antwortet `OK`
([Review](../../../reviews/2026-12-25-audit-kette-der-installation-spec-review.md), Ergebnisse der Proben). Der Text
der Spezifikation ist seit dem 2026-12-26 klargestellt; er gehört nicht zum Diff dieses Slice.

**Ist, gelesen auf `0809f607e`:**

- `eventRows` in `PostgresAuditChainStore.kt` liest für `records` und `verificationRecords` dieselbe Seite: allein
  Zeilen mit der eigenen Kennung und ohne `after` allein solche mit `sequence` über 0.
- Die Prüfoperation meldet eine lesbare fremde Zeile als `CHAIN_BROKEN`, sobald der Leseweg sie liefert; sie bleibt
  unverändert.
- `RestoredChain` liest mit `verificationRecords` und kennt keine fremde Zeile. Liefert der Leseweg sie, zählte ohne
  Änderung ein fremdes `AUDIT_RESTORE` mit derselben `restoreId` als erfasst, und das eigene bliebe aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- [slice-809](../done/slice-809-audit-daten-ohne-mandantensatz-melden.md) meldet bereits Audit-Daten ohne
  Mandantensatz. Die Ermittlung mit `chainTenantIds` und das gemeinsame Lesebild bleiben erhalten.
- [slice-807](../done/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md) belegt die Abweisung
  beim Schreiben und den Befund an der Prüfoperation. Die Proben legen fremde Zeilen direkt im Bestand an.
- Kein Entfernen fremder Zeilen — die Prüfung meldet, der Betreiber bereinigt.
- Keine Bedingung in der Datenbank und keine Änderung am DDL — sie verhinderte, statt zu melden, und wer in den
  Speicher schreibt, umgeht sie oft.
- Keine Änderung an der Signatur von `AuditChainStore` und kein Vertragsfall — über den Port lässt sich keine fremde
  Zeile anlegen; Integration und E2E belegen den Leseweg.

## 2. Definition of Done

### Liefer-Punkte

- [x] **Leseweg der Prüfung:** I1 bis I7.
- [x] **Restore:** U1 bis U3.
- [x] **Meldung an den Betreiber:** E1; `docs/user/betrieb-audit.md` nennt, dass open-iam eine eingefügte Zeile nicht
      entfernt.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Der Adapter ist Eingang der Einheit
      der Persistenz; I1 bis I7 laufen dort.
- [x] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (E1 unter `referenzanwendung/`): Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

**Stand nach 807 und 809:** `AuditPruefBestand` bindet das Log an `PRUEF_INSTALLATION`. U1 bis U3 ändern den Bestand
nach dem Schreiben. E1 verwendet wie der Fall ohne Mandantensatz aus slice-809 eine eigene Datenbank und prüft die
Ausgabe der Operator-JVM. Das Lesebild und die Abfrage der Mandantenkennungen aus slice-809 bleiben Gegenstand der
bestehenden Integrations- und E2E-Fälle.

**Erster Schritt, vor jeder Änderung am Hauptcode:** I1 und I4 bauen und am unveränderten Adapter fahren. Beide müssen
rot sein. Bleibt einer grün, stimmt die Ableitung nicht; der Slice geht nach `open/` und an den Architect (§4).
Auf `4493b9758` mit neuen Tests scheiterten beide Assertions (I1 und I4) in
`make integration-test-blf-persistence-postgresql` am unveränderten Adapter (Exit 2). §7 hält den Beleg.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresAuditChainStore.kt` | update | `eventRows` unterscheidet die zwei Lesewege; ohne `after` keine untere Grenze |
| `PostgresAuditChainStoreTest.kt` | update | Die Probe folgt der geänderten internen Schnittstelle |
| `TabellenDatenbank.kt` | update | Die Probe der Referenzanwendung erkennt die SQL-Abfrage der Seite am Cursor-Join und bildet die Reihenfolge nach. |
| `RestoredChain.kt`, `AuditChainId.kt` | update | lesbare Ereignisse mit fremder Kennung überspringen; ob ein Ereignis zur Kette gehört, sagt `AuditChainId` |
| `Audit.kt` (`blf-api`) | update | allein KDoc von `records` und `verificationRecords`; der Signaturstand der Ports bleibt gleich |
| `AuditPruefLesebildIntegrationTest.kt` | update | I1 bis I7 |
| `RestoreErfassungTest.kt`, `RestoreNachholenTest.kt`, `AuditPruefBestand.kt` (`blf-testing`) | update | U1 bis U3; der Aufbau legt die fremde Zeile unmittelbar in den Bestand, weil `append` sie abweist |
| `AuditVerifierDurchstichTest.kt`, soweit nötig `AuditVerifierPostgresFixture.kt` | update | E1 |
| `docs/user/betrieb-audit.md` | update | nach der Tabelle der Befunde, im Commit mit dem Code: „Eine eingefügte Zeile entfernt open-iam nicht. Jede Prüfung meldet sie, bis der Betreiber sie bereinigt hat.“ |
| `harness/README.md`, `harness/sensors/test.md` | update | Zeilen zu `make test`, `make integration-test` und `make e2e-embedded` sowie Restore-Abschnitt für U1 bis U3 |
| `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Integration nennt I1 bis I7, der Durchstich die fremde Zeile E1 |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | schreibt der Lauf |

**Lösung:**

- `verificationRecords` liefert in `INSTALLATION` auch Zeilen mit anderer `installation_id`, `records` nicht. Geordnet
  ist nach (`sequence`, `installation_id`); der Primärschlüssel macht das Paar eindeutig.
- Cursor bleibt die `audit_id`. `ux_blf_installation_audit_id` hält sie über alle Kennungen eindeutig, sie bestimmt
  also genau ein Paar. Die nächste Seite beginnt hinter diesem Paar.
- Die Seite vereinigt drei Bereiche des Primärschlüssels, jeder mit `limit`: eigene Kennung, kleinere, größere.
  Das gemeinsame Limit schneidet die sortierte Vereinigung auf Seitengröße. Bei einem leeren Fremdbereich setzt die
  Abfrage sein Limit anhand von Minimum und Maximum der Kennungen auf null. Der eigene Bereich
  führt `sequence >=` der des Cursors zusätzlich für den Index.
- Kopf und Bindung an die eigene Kennung bleiben, ebenso `archive` und `remove`. In `TENANT(t)` entfällt allein die
  untere Grenze.
- `RestoredChain` bildet Cursor und Ende aus der ungefilterten Seite und filtert danach. Der Filter greift vor der
  Auswahl der ersten Zeile, der Kopfzeit und der erfassten Restores. Eine beschädigte Zeile trägt
  keine Kennung und zählt wie bisher.

**Aufwand:** PostgreSQL mit 200.000 eigenen Zeilen und keiner fremden, Seite zu 100 ohne Cursor und nach Zeile
190.000: `EXPLAIN ANALYZE` mit generischem Plan ergab 0,75 und 0,77 ms, mit eigens geplantem 0,42 und 0,30 ms.
Die eigene Seite nutzt den Primärschlüssel. Die Indexabfragen auf Minimum und Maximum schließen beide Fremdbereiche aus.
Fremde Zeilen liegen im Primärschlüssel nach Kennung, nicht nach Position. Pro Seite kann die Abfrage alle
fremden Zeilen zusätzlich lesen und sortieren.

**Matrix:**

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I1 | zusätzliche Zeile mit fremder Kennung hinter dem letzten Glied | `verificationRecords` liefert sie mit ihrer Kennung | Integration | allein die eigene Kennung lesen (Ausgangsstand) |
| I2 | fremde Zeilen mit kleinerer und größerer Kennung bei gleicher `sequence` wie eine eigene, `limit` 1 | jede Zeile genau einmal nach (`sequence`, `installation_id`), auch hinter fremdem Cursor | Integration | Cursor vergleicht allein `sequence` |
| I3 | Kennung einer mittleren eigenen Zeile geändert | sie erscheint an ihrer Position | Integration | allein die eigene Kennung lesen |
| I4 | eigene Zeilen mit `sequence` −1 und 0, je für Mandant und Installation, `limit` 1 | `records` und `verificationRecords` liefern erst −1, dann über den Cursor 0 | Integration | ohne `after` allein `sequence` über 0 (Ausgangsstand) |
| I5 | Bestand aus I1: `records` ohne `after`, dann mit der fremden `auditId` als `after` | ohne die fremde Zeile; `AuditCursorNotFound` | Integration | fremde Bereiche auch in `records`; getrennt nur die Cursorsuche für fremde Kennungen öffnen |
| I6 | fremde Zeile mit unlesbarem Inhalt, `limit` 1 | `Damaged` mit ihrer `auditId`, danach die nächste Seite | Integration | unlesbare Zeile wird verworfen |
| I7 | Zeilen von B im Bestand, Lesen für A | keine Zeile von B, in beiden Lesewegen | Integration | `tenant_id` nicht eingeschränkt |
| U1 | Restore der Installation; ihre Kette führt ein fremdes `AUDIT_RESTORE` mit derselben `restoreId` | das eigene `AUDIT_RESTORE` und sein Prüfpunkt entstehen | Unit | Filter in `RestoredChain` fehlt |
| U2 | die erste Seite besteht allein aus 100 fremden Zeilen, dahinter ein eigenes `AUDIT_RESTORE` mit dieser `restoreId` | es zählt als erfasst, kein weiteres entsteht, der Lauf endet | Unit | Filter vor der Bildung von Cursor und Seitengröße |
| U3 | der Kettenkopf nennt eine Zeile mit fremder Kennung (Kennung des letzten eigenen Glieds geändert) | `from` der Lücke ist `1970-01-01T00:00:00Z` | Unit | Filter allein für `AUDIT_RESTORE`; `from` stammt aus der fremden Zeile |
| E1 | zusätzliche lesbare fremde Zeile nach dem letzten Glied der Installation, der Betreiber prüft | Exit 1, `CHAIN_BROKEN` mit ihrer `auditId`; die Ausgabe nennt die fremde Kennung nicht | E2E | allein die eigene Kennung lesen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Leseweg der Prüfung / Restore / Meldung an den Betreiber | I1 bis I7 / U1 bis U3 / E1, Text der Anleitung: Review |
| `SPEC-441` Nr. 7: Beide Lesewege liefern jedes Ereignis der Kette, gleich welche Position es trägt | I4 |
| ebenda: `verificationRecords` in `INSTALLATION` auch mit anderer `installationId`, mit dieser Kennung und an seiner Position | I1, I3 |
| ebenda: als `after` zulässig, und `records` liefert es nicht | I2, I5 |
| ebenda: gleiche Position, über alle Seiten gleich geordnet, genau einmal | I2 |
| ebenda: In `TENANT(t)` allein Ereignisse von t | I7 |
| ebenda: beschädigte Struktur allein mit `auditId` an ihrer Stelle | I6; für eigene Zeilen bestehender Fall |
| `SPEC-222` Nr. 5 (a): Ein lesbares Ereignis mit anderer `installationId` zählt für (a) bis (g) nicht; sein `AUDIT_RESTORE` erfasst keine `restoreId` | U1, U2 für `restoreId`; U3 für (b); übrige: (a) Anfang der Kette betrifft allein Mandanten, (c) bis (g) folgen aus denselben Werten |
| `SPEC-222` Nr. 4 b) (2) und e): eingefügtes oder entferntes Ereignis ist `CHAIN_BROKEN`; fremde Kennung ebenso, mit seiner `auditId` | E1; an der Prüfoperation K2 aus [slice-807](../done/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md) |
| `SPEC-222` Nr. 4 a): Ein Befund `MANIPULATION` ergibt Exit 1 für den Lauf | E1 |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, Security-Negativtest: eingefügter Eintrag gemeldet | E1, `make e2e-embedded` |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, Lastmessung mit aktiver Kette | Ausnahme: Das Anfügen ändert sich nicht |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, übrige Zeilen | Ausnahme: ihr Gegenstand ändert sich nicht; ihre Fälle bestehen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Stand der Freigabe:** Der Nutzer hat nach Angabe des Koordinators am 2026-12-26 den Text der Spezifikation
angenommen. Der Nutzer hat den Bau nach slice-807 am 2026-12-27 freigegeben
([Welle](../wave-004-kern.md)). slice-807 und slice-809 liegen in `done/`. Beim Planabgleich auf `0809f607e`
liegt in `in-progress/` allein die Roadmap.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau freigegeben, und das Planreview ist bestanden und
eingearbeitet. [slice-807](../done/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md)
liegt in `done/`.
Kein Slice in `in-progress/` ändert `Audit.kt`, `RestoredChain.kt` oder `PostgresAuditChainStore.kt` (Ort: §3 der
Pläne dort).

**Berührungen:**

- [slice-589](../open/slice-589-uebergaben-zu-fehlerhaften-vermerken-anwenden.md) ändert ebenfalls `Audit.kt`; nicht
  nebeneinander.
- [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
  [slice-648](../done/slice-648-entzug-im-zweifel.md) und
  [slice-789](../done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) ändern
  `docs/user/betrieb-audit.md`
  an anderer Stelle; [slice-707](../open/slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) ergänzt in
  `AuditVerifierDurchstichTest.kt` allein Tags. Gleichzeitig möglich.
- [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) teilt die
  Kompositionen der Referenzanwendung und kann E1 samt Fixture verschieben. Wer später kommt, zieht nach.
- [slice-791](../in-progress/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) nimmt die Prüfung der Kette aus
  seiner Hülle
  aus, damit eine fremde Zeile gemeldet wird; das bleibt so.
- [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md),
  [slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) und
  [slice-806](../done/slice-806-decideforauthorization-in-process-proof-check-halten.md) teilen keine Datei des
  Hauptcodes;
  `soll.tsv` nennt keine Klasse der Audit-Kette.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): I1 oder I4 ist am unveränderten Adapter grün. Der Architect klärt, warum die
  Zeile heute schon gelesen wird, und fasst Lösung und Zellen neu.
- `in-progress` → `next` (zu groß): Die untere Grenze (I4) geht zuerst; sie braucht weder die fremden Bereiche noch
  die Änderung am Restore. Die fremden Zeilen gehen nie ohne U1 bis U3 auf `main`.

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

- Sehr viele fremde Zeilen verlängern jede Seite und damit die Prüfung und den Start nach einem Restore; gemessen ist
  allein der Fall ohne fremde. — **Ausgang:** weiter offen. §3 misst Seiten ohne fremde Kennung.
- `MemoryAuditChainStore` kennt keine eigene Kennung: Läge im Bestand des Doubles eine fremde Zeile, lieferte es sie
  auch in `records`. Kein Aufrufer in U1 bis U3 liest so. — **Ausgang:** eingetreten. 
  Die manipulierten Bestände dienen allein dem Prüfweg.
- Eine eingefügte Zeile ergibt meist einen zweiten Befund am nächsten Glied oder am Kopf; der Betreiber sieht zwei
  Meldungen für eine Ursache. — **Ausgang:** weiter offen. 
  E1 verlangt den Befund an der eingefügten Zeile und lässt weitere Befunde zu.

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

**2026-12-27** · [Review](../../../reviews/2026-12-27-slice-808.md) F-1 in §3 korrigiert und nachgeprüft.
Die [Verifikation](../../../reviews/2026-12-27-slice-808-verifikation.md) belegt alle Zellen.
Die [Validierung](../../../reviews/2026-12-27-slice-808-validierung.md)
gleicht E1 und Anleitung mit dem Betreiberbedarf ab.

**Gegenproben** · I1 und I4 wurden vor der Änderung am Adapter rot. Der Filter verbarg die fremde Zeile,
der Startwert die Positionen −1 und 0. Die Verifikation nennt die roten Mutationen je Zelle einschließlich der
beiden Cursor- und Lesefehler in I5. U2 belegt den Seitenwechsel nach hundert übersprungenen Ereignissen.

**Läufe** · Auf `4da8199a0` bestanden die fünf Integrationseinheiten. Die Matrix aus `make spec-abdeckung` nennt
4 324 Fälle mit Kennung und null Befunde. Auf `main` endete `make gates` mit Exit 0.

| Stand | Target in Laufreihenfolge | Exit |
|---|---|---|
| `bb44e9b3d` | `make e2e-embedded` | 0 |
| `bb44e9b3d` | `make keycloak-e2e-embedded` | 0 |
| `bb44e9b3d` | `make stempel-check` mit gültigen Stempeln | 0 |
| `bb44e9b3d` | `make e2e-report` vor der Auswertung | 2 |

Die Verifikation nennt die drei aktualisierten Statuszeilen der Integration und die gesonderte Auswertung
in der Wegwerfkopie. E1 trägt eine technische Kennung. Der Szenariomatrix fehlen 49 Nachweise, 318 Fälle haben
kein Szenario und zwei Fälle zur Auftragssperrfolge gelten als unausgeführt. Die Matrix gehört zu wave-007.

**Lerneintrag** · Für eine Seite aus mehreren Bereichen ist im Plan festzuhalten, welche Grenze je Bereich
gilt und welche die gemeinsame Ausgabe kürzt. F-1 fand den Unterschied zwischen dem gemeinsamen Limit und der
Begrenzung der Teilabfragen. Die Klasse des Reviews lautet „Planbeschreibung weicht vom SQL ab“.

[Beleg](../observations/BEO-ALL/abfrageplan-bei-anderer-verteilung-offen/evidence/slice-808.md) zu
`BEO-ALL/abfrageplan-bei-anderer-verteilung-offen` und
[Beleg](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-808.md) zu
`BEO-ALL/double-und-adapter-weichen-an-randform-ab`. Bei `BEO-ALL/weiterlesen-ohne-eigene-grenze` belegt U2 den
Fortschritt am ungefilterten Cursor. Die Prüfung der drei Paarungen liegt bei der Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert den PostgreSQL-Adapter,
`blf-security`, Tests und Anleitung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-26, beim Start gegen das
[Register](../observations/README.md) am 2026-12-27 wiederholt: `BEO-ALL/weiterlesen-ohne-eigene-grenze` (U2: Seiten
  allein aus
übersprungenen Zeilen) und `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (§6).

Alle berührten Sub-Areas GF.
