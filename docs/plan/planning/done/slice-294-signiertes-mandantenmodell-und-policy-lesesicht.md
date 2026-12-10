# Slice slice-294: Signiertes Mandantenmodell und Policy-Lesesicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** SPEC-041 · SPEC-382 · SPEC-384 · SPEC-385 · SPEC-388 · SPEC-441.

**Verantwortlich:** Codex (Zweig `slice-294`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die ausgelieferte Policy entscheidet lesend nach dem signierten, aktiven Mandantenmodell mit den
persistierten Objekten und Relationswegen desselben Mandanten.

**Übernimmt:** Den lesenden Modell- und Policy-Anteil aus
[Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md). Grundlage sind die verifizierten
Modellstände und das Messprofil aus Slice 267 und 268 sowie die Objekt- und Relationsspeicher aus Slice 257.

**Abgrenzung**

- Slice 073 ersetzt die feste Zuteilung in der Referenzkomposition erst nach Anbindung der Pflichtverträge und
  belegt den Rollenweg. Dieser Slice liefert den lesenden Port auf PostgreSQL separat, ohne die produktive
  Startfreigabe der identitätsführenden Anwendung oder neue Schreibrechte.
- [Slice 291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md)
  trägt `RightsChangeGuard`, Vorschau, Sperrwahl und Prüfung von Objektmutationen.
  Die IAM-Mitschreiber und fachlichen Schutzregeln bleiben
  bei den zuständigen Modulen nach SPEC-341 Nr. 1 und SPEC-366 Nr. 1. Das Installationsmodell bleibt bei Wave 005.
- Die Policy nutzt die für ihre Entscheidungen relevanten Leseverträge. Offene Anträge und vorgemerkte Zugriffe
  aus `unended` und `planned` gehören zum Vorher-/Nachher-Vergleich (SPEC-386 Nr. 4 c), SPEC-388 Nr. 1 e)).
  Rollen- und Antragsmutation sowie deren Schutz entstehen dadurch nicht.
- Die vier eingebauten Datensatzpfade `reviewer`, `beneficiary`, `requestedRole` und `requestedTarget` nach
  SPEC-384 Nr. 2 c) folgen mit ihren produktiven IAM-Datensatzlesern in `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `PolicyModelCompiler` und `PolicyPort` verarbeiten die Objekt- und Relationsregeln des Mandantenmodells
      nach SPEC-384 und SPEC-385 mit derselben Auswertung für Modellprüffall und reale Anfrage. Regeln mit `permission`,
      `subject`, Ressourcen- und Zielbedingungen, auflösbaren Richtungen und Wiederholungen verwenden die
      kanonischen Modellformen und Budgets. Ohne aktiven Stand gilt `DENY`. Nicht auswertbarer, aktiver Stand
      bleibt ein Fehler. Modellprüffälle unterscheiden fehlende Quellen, harte Fehler und Verbotsvorrang.
- [x] Ein isolierter PostgreSQL-Durchstich liest den signierten aktiven Modellstand über den Katalog und
      entscheidet am produktiven `PolicyPort` anhand realer Objekte, Berechtigungsdaten und Relationswege.
      Der `PolicyDataSource` belegt `PDS-CT` mit Richtung, Zahl, Cursor, ruhender Relation und Geltungsraum.
      Das Modell erlaubt mit passender Berechtigung und durchgehend aktivem Weg. Wird nur die Berechtigung
      entfernt, fällt der einzige Weg aus oder ruht eine seiner Kanten, lautet die Entscheidung `DENY`.
      Die passende Kante im Nachbarmandanten mit denselben Objektkennungen wirkt ebenfalls nicht.
      Eine nicht lesbare Quelle führt zu `FAILED` oder einem Transaktionsfehler gemäß SPEC-382.
      Der Aufruf bleibt lesend. Schreibt eine zweite PostgreSQL-Verbindung zwischen Modell- und Graphabfrage
      fest, bleibt der laufende Aufruf beim alten Stand. Erst der nächste Aufruf sieht das neue Ergebnis.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, soweit ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder Ausgang.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-policy`: `TenantModelPolicy`, `ModelPackageReader`, `ModelEvaluation` | update | Kanonisches Mandantenmodell und gemeinsame Auswertung nach SPEC-384/385 |
| `blf-persistence-postgresql`: `PolicyDataSource` | neu / update | `PolicyReadView` auf vorhandenen Objekt- und Relationstabellen nach SPEC-388 Nr. 7 |
| `TenantModelPostgresTest` und PostgreSQL-Falladapter für `PDS-CT` | update | Signierter Stand, reale Relationen, Mandantentrennung und lesender Fehlerpfad (POL-E2E-011) |

Die Lesesicht verwendet `TransactionScope` und dieselbe Transaktion für bestätigten Modellstand, Objekte und
Relationen (SPEC-385 Nr. 10–11, SPEC-388 Nr. 7 a)–e)). Für den lesenden Nachweis beginnt der PostgreSQL-Lesestand
mit der Entscheidung. Im isolierten PostgreSQL-Aufbau setzt `PostgresUnitOfWork.readOnlySnapshot` dafür
`REPEATABLE READ READ ONLY`. Die neutrale Persistenzschicht liest vorhandene Tabellen, einschließlich `count`
ohne Traversierung und der Leserichtung.

Der PostgreSQL-Prüfaufrufer liest die zu seinem festen Abrufzeitpunkt wirksame Prüfzuweisung mit `RecordStore`
aus `iam_role_assignment` und die freigegebenen `permissions` des zugehörigen Objekts `role` mit `ObjectStore`.
Die echte Relation `role_assignment` und die Zuordnung zum selben Mandanten gehören zum Prüfaufbau.
Der Aufrufer reicht den gelesenen `RoleGrant` als `Subject.roles` an den öffentlichen `PolicyPort`. Die Produktbindung
des vollständigen `EffectiveRoleSource` einschließlich Endzeit und Anfragen bleibt eine Anschlussbedingung für 291.

Den Ruhend-Gegenfall speichert der Prüfaufbau als eigene Relationszeile eines nur dort registrierten Markertyps
in PostgreSQL. Sein Testadapter liest sie mit `RelationStore` in derselben Mandantentransaktion und meldet das
betroffene Tripel über `RestrictedRelationSource`. Die geprüfte `PolicyDataSource` ordnet das Kennzeichen der
richtigen Kante zu und der produktive Policy-Port prüft beide Sichten. Diese Probe belegt weder die fachliche
Herleitung des Ruhens noch die `open-iam-identity`-Bindung. Beide bleiben Voraussetzungen der IAM-Komposition.
Nicht lesbare erforderliche Eingaben bleiben gemäß SPEC-382/385 Fehler.

Den PostgreSQL-Aufbau aus `TenantModelPostgresTest` für Schema und verifizierte Modellstände nutzen. Ein
Produktions-Portaufruf in der Testkomposition liest Graph, Ruhend-Kennzeichen und Rollenbezüge aus bestehenden
Persistenzformen. Die Testdaten können über die vorhandenen Speicherports angelegt werden. Eine Rolle ohne
wirksame Zuweisung deckt die `permission`-Regel auch bei vorhandenem Weg nicht. Der Aufbau ändert keine
Zulassungsbedingungen für Produktivkompositionen und gibt den ungeprüften Mutationspfad nicht frei. Konkrete
Gegenproben wie `POL-E2E-001`, `-004`, `-006` und `-011` als lesende Teilbelege kennzeichnen. Vollständige
E2E-Fälle mit Änderungswirkung bleiben bei den vorgesehenen Trägern.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Wave 004 ist eröffnet. Die signierte Modellaktivierung aus Slice 267/268
und die abgeleiteten PostgreSQL-Objekt- und Relationsspeicher aus Slice 257 liegen in `done/`. Der Plan benennt vor
Code die bestehenden lesbaren Träger für die Testentscheidungen und die Grenze zur Bindung von IAM-Schreibwegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Pflichtteil des Modellprofils lässt sich nur mit
  einem eigenen Lieferwert und zusätzlicher Schicht belegen. Die kanonische Policy-Semantik bleibt maßgeblich.
- `in-progress` → `open` (blockiert): Ein nötiger lesender Datenvertrag ist für den echten PostgreSQL-Aufbau
  nicht bindbar und hat keinen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die beiden Lieferpunkte sind auf dem gemeinsamen Hauptstand nachgewiesen, `make gates` ist grün und §7
verankert Review, Verifikation und Lerneintrag. Der nachgewiesene Leser steht 291 und 073 zur Verfügung.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Relation aus einem Nachbarmandanten liefert während des Wegs eine falsche Erlaubnis. Die Probe belegt
  Mandant, Richtung und Grenze mit mehrfach genutzten Kennungen. **Ausgang:** entfallen.
- Ein Modell- oder Graphwechsel zwischen Abfragen mischt Entscheidungsstände. Der PostgreSQL-Nachweis hält
  die Lesestandgrenze und unterscheidet Lesefehler von fachlicher Abwesenheit. **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Der signierte Modellstand und der Objekt- und Relationsgraph verwenden denselben
  PostgreSQL-Lesestand. Die Entscheidung bleibt bei Mandant, Richtung und Auswertungsgrenze.
- **Was ging anders als geplant:** Ein eigener Lese-UnitOfWork sichert die gemeinsame Rechtssperre vor der ersten
  Snapshot-Abfrage. Ein zurückgesetzter Policy-Savepoint hält die Transaktion nach einem behebbaren Lesefehler nutzbar.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-294-code.md),
  [Nachschau R4](../../../reviews/2026-12-09-slice-294-code-r2.md),
  [Nachschau R5](../../../reviews/2026-12-09-slice-294-code-r3.md) und
  [Nachschau R6](../../../reviews/2026-12-09-slice-294-code-r4.md).
- **Steering-Loop-Eintrag:** Rechtewechsel am ersten Zählereintrag und eine Wartezeit vor dem Snapshot getrennt
  prüfen. Für einen unlesbaren Graphen sowohl den Fehlercode als auch eine Folgeabfrage im selben Lesestand prüfen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-294.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-294-verifikation.md).
- **Folge-Slices:** [Slice 291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
  [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
- **Risiken aus §6:**
  Beide Risiken entfallen durch die beobachteten Mandanten- und Richtungstests sowie den PostgreSQL-Snapshot nach
  gemeinsamer Rechtssperre. Der unlesbare Graph liefert den erwarteten Fehlercode.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` nach `harness/conventions.md`). Der Kernport und seine
PostgreSQL-Lesebindung folgen den vorhandenen Modulgrenzen. Die Referenzanwendung ist der Testaufbau.

**Vorgelagert — offene Beobachtungen sichten:** Die Welle führt `BEO-ALL/pruefumfang-kleiner-als-die-zusage` und
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`. Die Nachweise unterscheiden den neutralen Modelldurchstich
vom vollständigen Mandantenmodell und dessen realem Graphen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
