# Slice slice-181: ObjectComponent: `delete`, `list` und Relationen umsetzen, Szenarien `OCP` und `OQP` fahren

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
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-441` · `SPEC-125` · `SPEC-126` · `SPEC-383` · `SPEC-299`

**Verantwortlich:** Codex (Zweig `slice-181`).

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Object-Komponente in `blf-engine` setzt die Operationen um, die `ObjectCommandPort` und
`ObjectQueryPort` seit `slice-170` deklarieren und die heute mit `UnsupportedOperationException` enden
(`slice-170` §3, „Benannt statt gebaut“; KDoc von `ObjectComponent`, Grenze): `delete`, `createRelation`,
`deleteRelation`, `list`, `getRelation`, `listRelations` und die Relationen in `create` und `update`
(`relations[]`, `addRelations[]`, `removeRelations[]`). Die Szenarien `OCP-SC-01` bis `-16` (`object-command`) und
`OQP-SC-01` bis `-07` (`object-query`) aus `blf-testing` laufen gegen die Komponente, mit den Speichern im Speicher
als Unterbau, und sind dort grün; jede Zusage, die sie prüfen, hat einen Fall, der unter einem Einbau in der
Komponente rot wird.

Die Schreibpfade übernehmen den Schutz verwalteter Typen aus
[Slice 257](../done/wave-003-persistenz/slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md)
für `delete`, `createRelation`, `deleteRelation` und eingebettete Relationsänderungen in `create` und `update`.
Die Prüfungen folgen SPEC-253 Nr. 10 d) und der Reihenfolge aus SPEC-440 Nr. 5.
Sie tragen diesen Teil von `SEC-103` (a).

Gelesen vor dem Bauen: `slice-170` §3 (Lücken G-1 bis G-7 und die gewählten Formen des Doubles), `slice-149` §6
(`OBJECT_REFERENCED` und `RELATION_INVALID` bei ausgehender Relation und fehlender Quelle, Trigger: Start dieses
Slice) und die Festlegung des Architects dazu (`slice-180`, G-170-8). Was die Komponente bei `delete` und
`createRelation` meldet, folgt dieser Festlegung, nicht der Wahl des Doubles.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Berechtigung, Audit-Ereignisse, Ereignisse der Outbox, Regeln und `decisions`, Eindeutigkeit und
  Pseudonymisierung — soweit `ObjectComponent` sie für `create` und `update` nicht schon trägt, bleiben sie bei dem
  Slice der Welle, der sie baut; dieser Slice gibt `delete`, `list` und den Relationen dieselben Hilfswege wie
  `create` und `update`, keine neue Fähigkeit. Was er dabei offen lässt, nennt §7 mit Träger.
- Der vollständige `ObjectWriter` für andere Kernaufrufer bleibt Gegenstand von
  [Slice 287](../done/slice-287-objectwriter-und-autorisierung-trennen.md) und seinen Anschlüssen.
  Die Abfragen nutzen die Deklarationssicht aus SPEC-440 Nr. 6 und den gebundenen Relationsspeicher.
- Bei aktivem Modell weist der Kern neue Relationswirkungen und Objektlöschungen bis zur Anbindung von
  [Slice 291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) mit
  `POLICY_UNAVAILABLE` ab (SPEC-388 Nr. 1 und SPEC-386 Nr. 4). Unveränderte Relationen bleiben wiederholbar.
- Die generische Löschung weist Typen mit Pflichtteilnehmer und Objekte mit offenen Aufträgen oder Urhebern mit
  `POLICY_UNAVAILABLE` ab. Werte im Tresor, auch in älteren Versionen, führen zu `PSEUDONYMIZATION_UNAVAILABLE`.
  Berechnungsvermerke mit ihrem Basiswert halten das Objekt ebenfalls im Bestand. Die Bereinigung der Aufträge,
  Urheber, Vermerke und Tresorreferenzen trägt
  [Slice 293](../done/slice-293-daten-gewoehnlicher-objekte-beim-loeschen-bereinigen.md) nach SPEC-125 d).
  Die Modulfolgen der Identitätslöschung trägt der Lebenszyklus.
- Die allgemeinen OCP/OQP-Szenarien verwenden Speicher im Speicher. PostgreSQL-Durchstiche beobachten
  die Sperrfolge, den Digest-Entzug und die Initialisierungsgrenzen der gebundenen Kompositionen.
- `ObjectStore` und `RelationStore` (`OBJECT_REFERENCED` des Adapters bei jedem Fremdschlüssel) —
  `wave-003-persistenz`, `slice-149` §6.
- Die Lücken G-1 bis G-7 von `slice-170` und die Frage zu `OBJECT_REFERENCED` — `slice-180`; die Komponente folgt
  der Festlegung, sie entscheidet sie nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `ObjectComponent` setzt `delete`, `createRelation`, `deleteRelation`, `list`, `getRelation`, `listRelations`
      und die Relationen in `create` und `update` um; keine dieser Operationen endet mehr mit
      `UnsupportedOperationException`, und die KDoc der Komponente nennt keinen Vorbehalt dazu.
- [x] Die Szenarien `OCP-SC-01` bis `-16` und `OQP-SC-01` bis `-07` laufen gegen die Komponente grün; zu jeder Zusage
      der Operationen (Version plus 1 bei `delete`, Relationen in einer Transaktion, `OBJECT_REFERENCED` bei
      eingehender Referenz, Kardinalität, `limit` und `cursor`, Mandantentrennung) färbt ein Einbau in der Komponente
      mindestens einen Fall rot (Mutationsprobe in der Verifikation).
- [x] Der Schutz verwalteter Typen und Relationen weist die neuen Schreibpfade nach der Berechtigungsprüfung ab.
      Die Fälle belegen `MANAGED_TYPE_WRITE_REJECTED`, Abweisungsaudit und unveränderte Objekt- und Relationsstände.
- [x] `make gates` grün; die drei Durchstiche grün, soweit Code in Kern oder Referenzanwendung sich ändert.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` (`CatalogView`), `blf-catalog` und Referenzkomposition | update | Deklaration und Kennzeichnungen einer Relation aus der Typregistratur lesen und den vorhandenen Relationsspeicher binden |
| `blf-engine` (`ObjectComponent`, Abfragen, Writer und Relationsmutation) | neu, update | Mandant, Berechtigung und Replay im Aufrufer, Seiten nach sichtbaren Zeilen, Schreiben unter Quellsperre |
| `blf-testing/src/test` | neu, update | OCP/OQP und Mutationsorakel am echten Kern mit produktivem Ledger und transaktionalen Speichern im Speicher |
| `blf-engine/src/test` | update | Unit-Fälle mit lokalem Ledger-Port-Double |
| `harness/README.md` und Testsensor | update | Bindung der Vertragsfälle an die Object-Komponente nennen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| PostgreSQL-Befehlsspeicher und Referenz-Durchstiche | update | Schlüsselsperre vor Objektzeile, Digest-Entzug nach Objektzeile, Legacy-Pflichtteilnehmer und Replikatfreigabe |

Der PostgreSQL-Schlüssel bleibt bis zum Commit per Advisory Lock gesperrt. Die Befehlszeile wird beim Lookup gelesen
und erst bei der Wirkung geschrieben. Der Löschpfad hält beim Digest-Entzug die Objektzeile. Die Gegenproben halten
Lookup und Objektzeile in beiden Reihenfolgen an und prüfen auch ein erst während der Löschplanung gebundenes Digest.
Die Legacy-Löschung prüft einen Pflichtteilnehmer ohne Relationsscan. Das Modellreplikat prüft die Anbindung an einen
vorhandenen Mandanten ausdrücklich, bevor es den Objektport freigibt.

Der Lesepfad führt die Typvorbedingung und Endberechtigung vor der Auswertung der Seitenparameter aus. Er liest
Speicherseiten weiter, bis ein weiterer erlaubter Eintrag folgt oder der Speicher keine weiteren Zeilen liefert.
Für unbekannte Relationsarten entscheidet die Berechtigung auf Grundlage des bekannten Relationsendes oder der
angegebenen Typkennung; erst danach darf das Fehlen der Deklaration sichtbar werden.

Der Schreibpfad nutzt den gemeinsamen Writer für Objektwerte und den Relationsplan in derselben Unit of Work.
Er sperrt betroffene Enden nach Typ und Kennung und liest vorbereitete Relationen unter der Sperre erneut.
Beim Löschen liefert die Typregistratur Pflichtteilnehmer und die vollständige eingehende Deklarationssicht.
Eine für einen registrierten Typ fehlende Sicht führt zu `PORT_NOT_CONFIGURED` (SPEC-440 Nr. 6 i)).
Objekt- und Relationsversionen werden vor Klartextschema und Kardinalität geprüft. Die Fälle beobachten Rollback
und Abweisungsaudit für verwaltete Objekte und Relationen, ein aktives Modell, einen Pflichtteilnehmer,
Tresorhistorie sowie offene Aufträge, Urheber und Berechnungsvermerke.

Die Löschung entzieht die werttragenden Digests atomar (SPEC-443 Nr. 7). In neuen `create`- und
`update`-Aufzeichnungen steht das Objekt dafür in `subjects`, wenn mindestens ein Attributwert außer `null`
übermittelt wurde. Leere und nur aus `null` bestehende Änderungen sowie reine Kennungsbefehle tragen keinen
Wertbezug. Ältere Aufzeichnungen mit Objekt-Subject gelten mangels unterscheidbarer Eingabedaten konservativ als
werttragend. Eine erfolgreiche reine Kennungsoperation behält ihr Replay bei erneuter Erlaubnis.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-170` liegt in `done/`, die Welle `wave-004-kern` ist eröffnet, und die
Spezifikation schließt die Frage `OBJECT_REFERENCED` bei ausgehender Relation und `RELATION_INVALID` bei fehlender
Quelle (`slice-180`, G-170-8; `slice-180` liegt in `done/`). Für den Schreibteil steht der gemeinsame
`ObjectWriter` aus [slice-287](../done/slice-287-objectwriter-und-autorisierung-trennen.md) bereit.
Kein anderer Slice in `in-progress/` ändert dieselben Produktionsdateien in `blf-engine`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Umsetzung zieht Berechtigung, Audit oder Ereignisse
  nach, die `create` und `update` noch nicht tragen; der Slice teilt sich dann nach Befehle und Abfragen.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung zu G-170-8 ändert sich nach dem Start, oder
  `ObjectWriter` fehlt dem Weg.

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

- Die Komponente braucht `ObjectWriter` (`SPEC-440` Nr. 6 b)).
  [slice-287](../done/slice-287-objectwriter-und-autorisierung-trennen.md) liefert ihn für `create` und `update`.
  **Ausgang:** Entfallen. Der produktive Writer trägt auch Löschung und Relationswirkungen.
- Relationsschreiber sperren die Quellzeile vor der Mutation. Die Auswertung vorbereiteter Relationspfade
  liest ihre Grundlage unter derselben Sperre erneut (`SPEC-441` Nr. 4 b)).
  **Ausgang:** Entfallen. PostgreSQL belegt gleiche Objektsperrreihenfolge und atomaren Digest-Entzug.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** Eingetreten und behoben. Rot-Belege und gesonderte Transaktionsfälle liegen vor.
- Die Szenarien setzen einen Aufbau voraus, den die Komponente anders herstellt als das Double
  (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`) —
  **Ausgang:** Eingetreten und behoben. Der produktive Legacy-Fall belegt die vorgesehenen Abweisungen.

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

- **Was hat funktioniert:** Die Objekt- und Relationsports sind in beiden Kompositionen gebunden. Die Kernfälle
  belegen Berechtigungsreihenfolge, Seiten, Mandantentrennung, Versionen und atomare Schreibpfade.
- **Prüfstand:** `8ff4e7d7` bestand `make gates`. Auf seinem Vorgänger `7fe5909c` bestanden 215
  PostgreSQL-Fälle, 13 Keycloak-Fälle und der Ende-zu-Ende-Fall. Zwischen beiden Prüfständen liegen
  Testmodulwechsel, Dokumentation und Prüfstempel. Der Produktcode und die Durchstichquellen sind identisch.
- **Was ging anders als geplant:** Der Review stellte die Löschschutzgrenzen, die Reihenfolge der Versionsprüfung
  und die vollständige Rückwärtssicht im Katalog klar. PostgreSQL belegt den Legacy-Pfad, ausstehende
  Befehlsdigests, zwei gegenläufige Relationsbefehle und die frühe Initialisierungsprüfung.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-181-code.md),
  [erste Nachschau](../../../reviews/2026-12-09-slice-181-code-r2.md),
  [weitere Nachschau](../../../reviews/2026-12-09-slice-181-code-r3.md) sowie
  [Nachschau der Testbindung](../../../reviews/2026-12-09-slice-181-code-r4.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-181-verifikation-r2.md).
- **Steering-Loop-Eintrag:** Sperrtests beobachten die tatsächlichen PostgreSQL-Wartekanten und zählen die
  Ausführungsversuche. Eine erfolgreiche Wiederholung allein belegt die vorgesehene Sperrreihenfolge nicht.
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-181.md).
- **Folge-Slices:**
  [Slice 288](../done/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md)
  bindet Relationsänderungen an die Neuberechnung.
  [Slice 291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md)
  ergänzt die Rechteprüfung für aktive Modelle.
  [Slice 293](../done/slice-293-daten-gewoehnlicher-objekte-beim-loeschen-bereinigen.md)
  schließt die Bereinigung gespeicherter Neuberechnungsdaten und Tresorreferenzen an.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die DoD sagt nur zu, was die Spezifikation am Port festlegt;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit Einbau, der ihn rot färbt;
`BEO-ALL/uebergebener-befund-ohne-traeger` (offen): was dieser Plan benennt, trägt eine Kennung in `open/`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
