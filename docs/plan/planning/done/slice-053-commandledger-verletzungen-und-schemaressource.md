# Slice slice-053: CommandLedger, RecordViolation und Schemaressourcen der IAM-Module

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Scope);
[ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md).

**Berührte Spec-Stellen:** `SPEC-443` · `SPEC-446` ·
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation)

**Verantwortlich:** Codex (Zweig slice-053).

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Persistenzweg des Durchstichs führt Principal-Anlage und -Änderung sowie die Prozessbefehle
`ASSIGN_ROLE` und `END_ASSIGNMENT` über `CommandLedger` (SPEC-443). Der PostgreSQL-Adapter unterscheidet die
benannten Datenbankverletzungen nach SPEC-446 Nr. 3 g). Die fünf IAM-Tabellen des Wegs kommen aus den
Schemaressourcen ihrer Module (SPEC-446 Nr. 2). Je Zusage beschreibt §3 den eigenen Pfad. Die Rückführung
in §4 spaltet eine blockierte Zusage ab.

Löst [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) mit seinen Teilen 1 bis 3 auf.
Befunde: `slice-039` §7, Liste Nr. 1, und Review F-13; Review von `slice-040` F-8, Verifikation V-1, Nachschau N-2;
`slice-041` §3 Nr. 10; `slice-042` §3 zu `SPEC-401` Nr. 3; Review der Carveouts F-3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übrige Punkte aus „benannt statt gebaut“ von `slice-039` (Rechtezähler, Relationen, Eindeutigkeit, Ableitung der
  Schemadatei, Migrationsschritt) — übriger Umfang von `wave-003-persistenz`.
- SPEC-021 führt `RecalculateObject.v1` als internen versionierten Command des Workers
  ([ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md)). Das Zurückschreiben hält die
  Objektversion und den Abschluss per Compare-and-Set auf `leaseVersion` in derselben
  Transaktion (SPEC-004 i) und j), SPEC-213). SPEC-443 Nr. 6 d) weist den Workerpfad diesem CAS-/Lease-Verfahren zu.
  Der bestehende Pfad liegt in `ObjectComponent.writeBack` und `RecalculationRunner.process`.
  [slice-263](../in-progress/slice-263-rechtezaehler-im-neuberechnungslauf.md)
  trägt die offene Anbindung des Rechtezählers
  im Neuberechnungslauf. `resume` und `discard` nach SPEC-489 sind eigene Befehle mit `commandId`.
- Die Adapter der Persistenzports und die Textform von `Tenant.locks` haben eigene Träger in
  [wave-003-persistenz](../wave-003-persistenz.md). Hier wird der vorhandene `CommandStore` im Ledger verwendet.
- [slice-059](../in-progress/slice-059-werte-und-typen-der-datenhaltung.md) trägt die durch CO-008 R-7 abgegrenzten
  Schlüsselsperren des `RecordStore` einschließlich fehlender Schlüssel. Die Typumstellung des Wegs liegt
  ebenfalls dort. Die Schemaressourcen übernehmen hier den durch den Produktweg verwendeten Typstand.
- Die fachlichen Schreibpfade für pseudonymisierte Werte, die übrigen Objekt- und Relationsbefehle sowie die
  Ausführung weiterer Prozessbefehlsarten bleiben bei ihren Umsetzungs-Slices. Das Ledger muss die
  vorhandenen fachlichen Grenzen halten und nimmt bei fehlender Schlüsselbindung keinen Klartext in den Digest auf.
- Die produktive Zuordnung des Principals nach SPEC-346 Nr. 3 folgt mit
  [slice-161](../open/slice-161-pol-ct-06-entscheidende-handlung-ueber-den-autorisierungsschritt.md). Der
  Referenzweg mit `GrantPolicy` hat keinen Zuordnungsbestand. Eine gebundene inaktive Identität wird vor Lookup
  abgewiesen. Die Sperrmodus-Vorprüfung mit aktivem Modell und versionierten Regel- und Abbildungsständen folgt mit
  `ObjectWriter.prepare` in [wave-004-kern](../in-progress/roadmap.md) und der produktiven Policy aus
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
- Der produktive Tresor hat seinen Adapterträger in
  [slice-261](../in-progress/slice-261-pseudonymtresor-in-postgresql.md).
  Die geschützte Schreibstrecke muss ihn mit dem Objektpfad in [wave-004-kern](../in-progress/roadmap.md) verbinden.
  Die Angleichung von `ProcessCommands` und der restlichen Prozessverträge liegt ebenfalls dort, siehe
  [slice-153](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `blf-api` deklariert `CommandLedger`; der Signaturstand enthält den internen Modulvertrag.
      Principal-Anlage und -Änderung liefern nach Inhaltsvergleich und erneuter Erlaubnis das erste Ergebnis
      ohne zweite Wirkung. Abweichender Inhalt ist `COMMAND_ID_CONFLICT`. Die Prozessbefehle `ASSIGN_ROLE` und
      `END_ASSIGNMENT` liefern das erste Ergebnis auch bei abweichenden Werten. Rechteentzug, abgewiesene
      Erstaufrufe und das Entfernen der Prozessaufzeichnungen beim Abschluss sind belegt. Je Zusage eine Gegenprobe.
- [x] `insert` gegen einen bereits belegten Primärschlüssel liefert `RecordViolation(primary_key)`, sowohl nach
      einem früheren Commit als auch bei einem zweiten `insert` in derselben Transaktion. `insertIfAbsent` liefert
      bei Belegung `false`. Der konkurrierende Fall liefert dasselbe Ergebnis oder `CONFLICT` nach SPEC-446 Nr. 3 g).
      PostgreSQL belegt auch den Indexnamen aus `PERS-CT-09` sowie Fremdschlüssel, `check` und `required`.
      Den vollständigen Sperrnachweis von `PERS-CT-09` trägt
      [slice-059](../in-progress/slice-059-werte-und-typen-der-datenhaltung.md).
- [x] `iam_identity_lifecycle` kommt aus `open-iam-identity`, `iam_role_assignment` aus `open-iam-access`.
      `iam_target_pair`, `iam_provisioning_order` und `iam_account_creation` kommen aus `open-iam-provisioning`.
      Der Produktweg installiert diese Tabellen aus den Modulressourcen und `blf_command` aus dem Grundschema in
      derselben Datenbank. Die fünf IAM-Definitionen entfallen in `durchstich.sql`. Die drei Durchstiche sind grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, `blf-security`, `blf-engine`, `blf-process` | neu / update | Ledger, Anschluss und atomare Aufzeichnung nach SPEC-440 und SPEC-443 |
| `PostgresRecordStore` | update | Benannte Verletzungen aus strukturierten PostgreSQL-Feldern und Primärschlüssel-Duplikate nach SPEC-446 Nr. 3 g) |
| `blf-catalog` | update | Regelpaket-Zähler und Empfangszeile erkennen konkurrierende Initialisierung über `insertIfAbsent` |
| `open-iam-access`, `open-iam-identity`, `open-iam-provisioning` | neu | Schemaressourcen der fünf IAM-Tabellen |
| Referenzanwendung und Werkzeuge | update | Installation der Module, `blf_command` und `blf_policy_revision` vor Durchstichen und Messaufbau |
| Tests | neu / update | Aktualisierte Erlaubnis, Wiederholung, Rollback, reale Constraints und Ressourcennachweis |

Der Ledger-Vertrag ist nach SPEC-440 Nr. 6 ein gebundener Modulvertrag. Fehlt die Pflichtbindung, scheitert die
Initialisierung mit `PORT_NOT_CONFIGURED`. Der Ledger verwendet `CommandStore` und Uhr. Der Aufrufer führt
die Transaktion, prüft Mandant und Identität vor `lookup` und trennt Principal und Prozess bei Geltung und Replay.

- Anlage und Änderung sperren den Schlüssel im Mandanten nach SPEC-440 Nr. 5. Der Schlüssel bindet den Principal
  aus Aussteller und Kennung, Port und Methode sowie `commandId`. Der neue Inhalt umfasst auch erwartete Versionen
  und unterscheidet einen zu entfernenden Wert von einem fehlenden Feld. Beim Replay werden die erlaubten Fragen
  aus den aufgezeichneten Kennungen und dem aktuellen Aufruf rekonstruiert. Ein inzwischen fehlendes Objekt wird
  auf Typebene gefragt. Erlaubter Replay rollt zurück und liefert das gespeicherte Ergebnis ohne weiteren Effekt.
  Die Referenzkomposition bindet die Aufbewahrung in ganzen Tagen mit Default sieben und prüft die Untergrenze
  beim Bau. Der spätere Entsorgungsworker gehört zur Aufbewahrungsstrecke der Kernwelle.
- Ein pseudonymisierter Eingabewert geht als MAC nach SPEC-443 Nr. 3 in den Inhalt ein. Beim Erstaufruf entsteht der
  MAC nach Berechtigung, Version und Schema mit dem aktiven Schlüssel. Beim Vergleich gilt die gespeicherte
  `macKeyId`. Ein nicht nutzbarer nötiger Schlüssel führt zu `PSEUDONYMIZATION_UNAVAILABLE`. Der Referenzweg
  weist die Änderung deklarierter geschützter Felder mit demselben Code ab, bis der produktive Schreibpfad
  gebunden ist. Die Ledger-Fälle belegen die Schlüsselwahl und ihre Reihenfolge mit der gebundenen Schnittstelle.
- Der Prozesskern bindet den Ledger um den Handler und verwendet `PROCESS(instanceId)`,
  `ProcessCommands.execute` und die aus Instanz, Schritt und Ordinal gebildete Kennung. `END_ASSIGNMENT` erhöht den
  Rechtezähler vor Mandant und Command-Schlüssel. Ergibt das Lookup eine Wiederholung, rollt der Lauf die Erhöhung
  zurück und prüft den Treffer in einer neuen Transaktion unter geteilter Sperre. Der übrige Referenzweg hält den
  Zähler geteilt. Die Ledger-Sperre steht vor der Prozesszeile. Schritt und Lease werden vor Ausführung und beim
  abschließenden Prozess-CAS geprüft.
  Ein Treffer liefert `APPLIED` oder `NO_EFFECT` samt etwaiger Ergebniskennung ohne Inhaltsvergleich oder
  erneute Handler-Wirkung. Ein Erfolg wird im Schritt-Commit erfasst. Der Commit des Übergangs in den Endzustand
  entfernt die Datensätze des Prozessaufrufers. Der Prozess-Auditwriter sammelt die Entwürfe der Zuweisungsschranke
  und der Sollzustandsmeldung samt überholtem Auftrag und schreibt sie nach dem Prozess-CAS.
  Eine Abweisung hinterlässt keine Aufzeichnung und erfasst ihr etwaiges Ereignis getrennt.
- Die neuen IAM-Definitionen erhalten Spalten, Pflichtwerte, Indizes und `stable_id` des bisherigen Wegs. Die
  Anwendung bereitet deren DDL aus den Modulressourcen und den `blf_command`-Teil des Grundschemas mit dem
  gepinnten Generator vor. Der Rechtezähler des Wegs kommt ebenfalls aus dem Grundschema. Durchstiche und
  Skalierungsmessung nutzen die gemeinsame Schemavorbereitung. `make test` kompiliert sie ohne Generatorlauf.
  Die Bindungsgrenze der Installation aus [slice-254](../done/slice-254-recordstore-fuer-die-installation.md)
  gilt weiterhin. Der bestehende Mandantenpfad für Kern-Tabellen der Referenz bleibt bis zu deren
  Modulressourcen an den bestehenden Bestand gebunden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Wave 003 führt den Slice. Der Signaturstand enthält `CommandStore` und
`RecordViolation`. Die nutzbare Schemaableitung aus `slice-251` und der PostgreSQL-`CommandStore` aus
`slice-256` liegen auf `main`. Der Implementer grenzt je betroffenem Aufrufer die vorhandene Identitäts-,
Schlüssel- und Sperrenbindung gegen SPEC-440 Nr. 5 und SPEC-443 ab und benennt die produktiven Nachweisstellen.

- `in-progress` → `next`: Ein Ledger-Aufrufer verlangt zuerst einen neuen Vertrag, eine eigenständig lieferbare
  Identitäts- oder Schlüsselbindung oder eine Änderung des Sperrverfahrens. Die Zusage geht in einen eigenen
  Schnitt. [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) löst je Teil auf.
- `in-progress` → `open`: Eine benötigte Schema- oder Speicherbindung liegt nicht auf `main`, oder der
  Produktweg kann die fünf Moduldefinitionen und `blf_command` nicht in derselben Testdatenbank installieren.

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

- Eine Wiederholung nutzt veraltete Erlaubnisse, speichert vorgesehene Werte oder bildet einen MAC vor der
  Erstprüfung. Gegenproben halten Rechteentzug, den Zeitpunkt der MAC-Bildung sowie die Wahl der gespeicherten
  Schlüsselkennung mit gebundenem Provider gegen den Aufrufweg. **Ausgang:** entfallen.
  Die Gegenproben halten Rechteentzug, Erstprüfung und den Prozessabschluss.
- Ein Durchstich liest die fünf IAM-Tabellen weiterhin aus handgeschriebenem SQL oder nutzt für den Ledger
  eine andere Datenbank. Der Produktlauf belegt die Ressourcen und dieselbe Transaktion für Wirkung und
  `blf_command` (`BEO-ALL/tragende-stelle-ohne-fall`). **Ausgang:** entfallen.
  Die PostgreSQL-Fälle beobachten Grundschema, fünf Modulressourcen und den transaktionalen Ledger.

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

- **Was hat funktioniert:** Der Produktweg hält Ledger-Effekt und Aufzeichnung in derselben PostgreSQL-Transaktion.
  Principal-Replay prüft den aktuellen Zugriff. Die Prozessfälle halten das erste Ergebnis für `ASSIGN_ROLE` und
  `END_ASSIGNMENT` und beobachten das Aufräumen in der Abschlusstransaktion.
- **Was ging anders als geplant:** Die anfangs gemeinsam genutzten Fixtures hatten gleiche Command-Kennungen oder
  inzwischen bereits gebundene Objekttypen. Die Fälle wählen jetzt fachlich verschiedene Anlagen und einen
  ungebundenen Typ.
- **Steering-Loop-Eintrag:** Ein Replay-Fall prüft Wirkung, gespeicherten Wert und konkrete Transaktion. Ein
  Negativfall verwendet eigene Eingaben, an denen die neue Funktion keine Rolle spielt.
- **Beobachtungs-Register:** BEO-ALL/tragende-stelle-ohne-fall bei Replay und Transaktionsbindung gesichtet.
- **Folge-Slices:** Slice 059 übernimmt den Schlüsselwartefall. Slice 261 liefert den PostgreSQL-Tresor. Die übrigen
  Audit-Feldgruppen liegen bei Slice 265.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-053-r4.md) ·
  [Verifikation des Hauptstands](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
