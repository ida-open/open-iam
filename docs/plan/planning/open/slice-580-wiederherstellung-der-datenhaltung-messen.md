# Slice slice-580: Wiederherstellung der Datenhaltung mit RPO und RTO messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-008-release](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) und c) ·
[LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) (Nachweis im
Restore-Test) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)

**Berührte Spec-Stellen:** `SPEC-203` Nr. 4 · `SPEC-211` · `SPEC-189` · `SPEC-282` · `SPEC-222` Nr. 5 · `SPEC-428` Nr. 3
· `SPEC-125` g) · `SPEC-542` Anm. 10 Nr. 7 (Tabelle der Targets). `SPEC-203` Nr. 4 und `SPEC-211` übernimmt er von
slice-513.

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

**Ziel:** Ein Lauf stellt die Datenhaltung mit dem Datenumfang des Lastprofils nach einem Totalausfall wieder her,
misst Recovery Point Objective und Recovery Time Objective und schlägt über 5 Minuten bzw. 1 Stunde fehl.

**Herkunft:** Die Verifikation von [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
(V-2). [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) nannte `SPEC-203` und
`SPEC-211`, lieferte daraus aber allein die Lastmessung.

**Warum ein eigener Slice:** slice-513 startet mit höchstens einem neuen Target und führt schon mehrere. Der
Restore-Test braucht eine eigene Umgebung mit Sicherung, WAL-Archiv und getrennter Ablage.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau der Wiederanwendung — Löschprotokoll und Vermerke liefert slice-315, die Restore-Angabe
  [slice-578](../in-progress/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md), das
  Einschränkungsprotokoll
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), das
  Zurückhalten
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md).
- Ausfall und Rückkehr einzelner Komponenten —
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d) trägt
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md); die Datenhaltung ist dort
  ausgenommen (`SPEC-488` Nr. 4).
- Keine Vorgabe für Backup und Restore einer Anwendung — `SPEC-203` Nr. 4 c) legt sie nicht fest; der Slice
  richtet allein die Testumgebung ein.
- Die Aufnahme des Laufs in den Release-Nachweis — sie bleibt bei
  [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Messung:** Ein Target fährt den Restore-Test nach `SPEC-203` Nr. 4 a) und b) mit dem Datenumfang von
      `PERF_LOAD_PROFILE` und weist RPO und RTO aus. Die Zellen T-1 bis T-5 in §3 sind belegt.
- [ ] **Prüfungen nach dem Restore:** Derselbe Lauf prüft `SPEC-203` Nr. 4 c) und d) (a) bis (e) mit zwei Mandanten und
      nennt jeden Fall im Bericht. Die Zellen T-6 bis T-12 sind belegt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `referenzanwendung/` (Compose-Datei des Restore-Tests, Images mit Digest) | neu | PostgreSQL mit Basis-Backup und WAL-Archiv, getrennte Datenbank der Ablage |
| `referenzanwendung/src/` (Quellsatz des Restore-Tests) | neu | Datenaufbau, Ausfall, Prüfungen, Bericht |
| `tools/repo/` (Runner), `repo.mk` | neu | ein neues Target mit Exit 0, 1 und 2 |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Zeile und Beschreibung des Targets |
| `docs/user/betrieb-restore.md` | update | gemessene Werte und Einstellung `WAL_ARCHIVE_TIMEOUT` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | aus den Läufen |

**Zellen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| T-1 | Totalausfall unter laufenden Mutationen, danach Restore | RPO ist der Abstand zwischen der letzten bestätigten Mutation und dem letzten wiederhergestellten Stand, höchstens 5 Minuten | WAL-Archivierung abgeschaltet | E2E |
| T-2 | derselbe Lauf | RTO reicht vom Beginn der Wiederherstellung bis zur bestätigten Prüfung von Objekten, Schemaversionen, Outbox, Audit und Aufträgen, höchstens 1 Stunde | Messung endet vor der Konsistenzprüfung | E2E |
| T-3 | gestellte Messwerte an, unter und über den Grenzen | über der Grenze `FAIL` mit Exit 1, an der Grenze bestanden | Vergleich mit „größer oder gleich“ bzw. Exit 0 | Unit am Runner |
| T-4 | Sicherung fehlt oder ist unlesbar | `ERROR` mit Exit 2, kein Messwert als bestanden | Abbruch endet mit Exit 0 | Unit am Runner |
| T-5 | nach dem Restore fehlt je ein Objekt, eine Schemaversion, eine Zeile der Outbox, ein Ereignis und ein Auftrag | die Konsistenzprüfung meldet jeden der fünf Fälle | Bestandteil aus der Prüfung entfernt | E2E |
| T-6 | Ereignisse vor dem Ausfall erzeugt, Versand im Verlustfenster | mindestens einmal erneut zugestellt, der Empfänger wirkt einmal | Outbox nach dem Restore nicht aufgenommen | E2E |
| T-7 | d) (a): Prüfpunkt im Verlustfenster | `RESTORE_GAP` als `NOTICE`, kein `MANIPULATION`, `AUDIT_RESTORE` und Prüfpunkt mit `gap` je Kette, keine doppelte `sequence` | Start ohne Restore-Angabe | E2E |
| T-8 | d) (b): Ereignis neben der Lücke entfernt | `CHAIN_BROKEN` | Prüfoperation ausgelassen | E2E |
| T-9 | d) (c): Entität nach dem Stand der Sicherung gelöscht | nicht vorhanden; Payload-Scanner ohne Treffer in Objekten, Historie, Ereignissen und Aufträgen | Löschprotokoll nicht angewendet | E2E |
| T-10 | d) (d): Löschung, die allein die Ablage kennt | wie T-9; die Ablage behält ihren Stand | Ablage mit zurückgesetzt | E2E |
| T-11 | d) (e): Sperre, Austritt, gelöste Zuordnung und beendete Zuweisung im Verlustfenster | alle vier vor der ersten Anfrage wirksam; erlaubende Aufträge `HELD`, Entzüge laufen, je im Ziel gelesen; dazu die drei Gegenproben aus `SPEC-203` Nr. 4 d) (e) | eine der vier Anwendungen ausgelassen | E2E |
| T-12 | ein Fall aus T-7 bis T-11 fehlt im Bericht | `FAIL` mit Exit 1 | fehlender Fall gilt als bestanden | Unit am Runner |

T-11 schreibt dieser Slice. Er stützt sich auf die Fälle `LC-E2E-015` aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) und
`LC-E2E-017` aus
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-542` nennt in der Tabelle der Targets den Restore-Test mit Namen, Stufe und
Pflichtläufen. Heute steht er dort nicht, und `SPEC-203` Nr. 4 nennt keinen Namen; den Nachtrag schreibt der Architect.

**Start** (`next` → `in-progress`): [wave-008-release](../in-progress/roadmap.md#nächste-wellen) ist eröffnet;
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md),
[slice-578](../in-progress/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md),
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) und
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md)
liegen in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) den Release-Nachweis abschließt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Datenaufbau nach `PERF_LOAD_PROFILE` braucht ein eigenes
  Werkzeug, das auch die Lastmessung benutzt; dann trägt es ein eigener Slice vor beiden.
- `in-progress` → `open` (blockiert): Ein Messwert verfehlt den Zielwert, und die Ursache liegt in der Wiederanwendung;
  §6 nennt sie, und ihr Slice bekommt die Korrektur.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, der Bericht des Laufs mit RPO und RTO auf dem Stand für `main` ist in §7 genannt,
Review und Verifikation liegen vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Wiederanwendung der Ablage zählt zum RTO; bei vielen Einträgen kann sie die Stunde überschreiten.
  — **Ausgang:** bei der Closure.
- Jeder Start mit Restore-Angabe liest jede Audit-Kette von Anfang an und hält dabei die Sperre ihres Kettenkopfs; die
  geteilten Sperren aller Mandantensätze halten bis zum Commit (Closure von slice-578). Bei vielen Mandanten und langen
  Ketten zählt das zum RTO; der Bericht weist die Dauer dieses Schritts aus. — **Ausgang:** bei der Closure.
- Datenumfang und Dauer passen nicht in die Umgebung der CI. — **Ausgang:** bei der Closure.
- Der Nachweis kommt erst vor dem Release; bis dahin sind RPO und RTO ungemessen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Testumgebung, Runner und
Harness-Dokumente.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (Träger zu V-2 der
Verifikation von slice-315) und `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (der Lauf bekommt ein eigenes
Target und verlängert `make e2e-embedded` nicht).

Alle berührten Sub-Areas GF.
