# Slice slice-072: Hintergrundarbeit der IAM-Module über IamBackgroundWorkPort

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-531` · `SPEC-486` · `SPEC-279`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-072`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Worker der IAM-Module lösen ihre Arbeit allein über `IamBackgroundWorkPort` in `open-iam-api` aus
(`SPEC-531`, [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7). `open-iam-provisioning` setzt ihn
für seine Arbeit um und weist fremde ab; `ProvisioningWorker` hängt an ihm statt an `ProvisioningWorkPort`. Der Slice
gehört zum Umfang von `wave-002-ports`; die Roadmap führt ihn dort.

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-33 auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Worker der übrigen IAM-Module — sie entstehen mit `wave-005-iam` und hängen dann an denselben Port.
- Architekturprüfung der Bindung der Worker — der Slice der Welle, der die Bindung an `BackgroundWorkPort` prüft
  (`SPEC-279` Nr. 2 d)).
- Gruppengröße eines Laufs — `slice-054` (R-10b).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `IamBackgroundWorkPort` steht mit der geschlossenen Menge der Arbeiten nach `SPEC-531` in `open-iam-api`;
      `open-iam-provisioning` setzt ihn um, Bereich samt „alle Mandanten“, und weist die Arbeit der übrigen IAM-Module
      ab; Fall je Bereich, je ruhenden Mandantenzustand (`SUSPENDED`, `DELETION_PENDING`), je Fehlerweg des Bereichs
      „alle Mandanten“, für zwei gleichzeitige Aufrufe und für die Arbeit der übrigen IAM-Module; die Mutation der
      Stelle eines Falls färbt ihn rot, ausgenommen die Grenzen in §6.
- [x] `ProvisioningWorker` ruft allein diesen Port, `ProvisioningWorkPort` entfällt; `make durchstich`, `make
      durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
| `open-iam-api` (`Provisioning.kt`) | update | `IamBackgroundWork` (fünfzehn Werte nach `SPEC-531`) und `IamBackgroundWorkPort` statt `ProvisioningWorkPort`; `WorkResult` und `WorkScope` sind die Typen von `blf-api`, der Typ `WorkResult` von `open-iam-api` entfällt |
| `open-iam-provisioning` (`OrderProcessor`) | update | setzt den Port für `PROVISIONING_ORDER` um: Bereich `TENANT` und `ALL_TENANTS` (`SPEC-486` Nr. 1 a), b)), gesperrter Mandant `processed` 0, unbekannter Mandant `TENANT_UNKNOWN`, `INSTALLATION` und jede andere Arbeit `SCHEMA_VALIDATION_FAILED`; liest den Mandanten über `TenantRegistry` |
| `open-iam-provisioning` (`adapter.driving.ProvisioningWorker`) | update | hängt an `IamBackgroundWorkPort` und ruft `PROVISIONING_ORDER` mit `WorkScope.AllTenants` (`SPEC-486` Nr. 1 a)); der Parameter `tenants` entfällt, die Ausnahme eines Aufrufs endet den Lauf (§6) |
| Basiskomposition (`Basiskomposition.kt`) | update | `provisioningWork` ist `IamBackgroundWorkPort`; reicht `tenants` an `OrderProcessor`; `provisioningWorker()` nimmt keine Mandantenliste |
| Durchstiche der Referenzanwendung (`GanzerWegTest`, `KeycloakDurchstichTest`) | update | rufen `provisioningWorker()` ohne Mandantenliste |
| `.a-check.yml` | update | der Name `IamBackgroundWorkPort` kommt in die Liste der Port-Namen unter `constructs` (Folgepflicht Code von [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7) |
| Tests (`open-iam-provisioning`) | update, neu | `MemoryTenantRegistry` und `activeTenants` als Doubles; Fälle des Ports in `IamBackgroundWorkPortTest`; Fälle des Workers in `MandantenbindungTest`; die Aufrufstellen von `OrderProcessor` tragen die Registry mit den Mandanten des Falls |

**Benannt statt gebaut** (die DoD sagt es nicht zu; Träger `wave-005-iam`, Zeile der Roadmap, soweit nicht anders
genannt):

- `TARGET_DERIVATION`, `INVENTORY_RUN`, `DRIFT_CHECK` und `EXEMPTION_EXPIRY`: eigene Arbeiten von
  `open-iam-provisioning`, die es noch nicht gibt. Der Port nennt sie (geschlossene Menge), die Umsetzung führt sie
  nicht und lehnt sie mit `SCHEMA_VALIDATION_FAILED` ab; kein Fall hält das als Vertrag, die Spezifikation kennt für
  diesen Zustand keinen Code (Lücke in §6).
- Die Arbeiten der Module `open-iam-identity`, `open-iam-access` und `open-iam-governance`: ihre Module führen noch
  keinen Code.
- Die Einheit „Aufruf beginnt oder setzt je Mandant höchstens eine Gruppe fort“ (`SPEC-531` Nr. 1) gilt für
  `PROVISIONING_ORDER` als Gruppe der Länge `groupSize` (`slice-054`), unverändert; `more` ist bei einer vollen
  Gruppe wahr (§6).

**Gelesen wurden** (nicht geändert): `SPEC-486`, `SPEC-531`, `SPEC-301` Nr. 6 a), `RecalculationRunner` als Muster der
Umsetzung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-002-ports` ist eröffnet und führt diesen Slice in ihrer Slice-Liste, und kein
Slice, der `OrderProcessor.kt` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bereich „alle Mandanten“ verlangt eine Änderung an
  `TenantRegistry` über `slice-052` hinaus; sie geht dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-531` wird für Name oder Menge geändert.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten, im Slice behoben. Das Review fuhr elf Mutationen, drei überlebten: M5 (Weiterwerfen eines
  anderen Fehlers als `PERSISTENCE_UNAVAILABLE`), M8 (Umhüllung von `tenants.list`), M11 (`DELETION_PENDING` ruht);
  `ca96ae29` führt je einen Fall, die Verifikation wiederholte sie als V4, V5 und V3, alle rot.
- Der Worker ruft mit `ALL_TENANTS` (`SPEC-486` Nr. 1 a)), so entschieden vom Architect (die Spezifikation gewinnt).
  Verloren geht, was `slice-048` je Mandant baute: `lastFailure` und das Log nennen den Mandanten nicht mehr,
  und die Ausnahme eines Mandanten endet den Aufruf, sodass die Mandanten mit größerer Kennung in diesem Aufruf nicht
  folgen; `SPEC-486` Nr. 1 b) setzt allein bei `PERSISTENCE_UNAVAILABLE` mit den übrigen fort. Die Fälle zur Bindung
  (Auftrag ohne Bindung `RETRYABLE`, der Mandant ohne Bindung vor und hinter dem gebundenen) laufen weiter, weil
  `OrderProcessor.releaseUnbound` die Ausnahme dort nicht wirft; der Fall zum Fang je Mandant (`slice-048`) ist durch
  den Fall zur Ausnahme eines Aufrufs ersetzt. Dazu (Verifikation F-2): Scheitert ein Mandant mit
  `PERSISTENCE_UNAVAILABLE`, bearbeitet der Port die übrigen und wirft danach; `ProvisioningWorker.runOnce` fängt, setzt
  `lastFailure`, liefert 0 und beendet die Gruppen, sodass `processed` der gesunden Mandanten dieses Aufrufs verloren
  geht und weitere Gruppen (`more`) erst im nächsten Lauf folgen. Das befolgt `SPEC-486` Nr. 1 b). **Grenze, Trigger:**
  ein Fehler eines Mandanten außer `PERSISTENCE_UNAVAILABLE` hält im Betrieb Mandanten auf, oder ein Betreiber braucht
  die Kennung des Mandanten im Log eines Ausfalls oder die Zahl der bearbeiteten Aufträge bei einem Ausfall — dann
  entscheidet der Architect über die Fortsetzung bei weiteren Fehlern in `SPEC-486` Nr. 1 b). **Ausgang:** weiter
  offen; Träger: Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (Halbsatz „Reste aus
  `slice-072`“), Trigger wie dort.
- Lücke der Spezifikation: `SPEC-531` Nr. 3 reserviert `SCHEMA_VALIDATION_FAILED` für die Arbeit eines anderen Moduls
  und `INSTALLATION`; für die eigene, noch ungebaute Arbeit nennt keine Stelle Zustand oder Code. Die Umsetzung lehnt
  sie wie fremde ab, ohne Fall. **Trigger:** `wave-005-iam` baut die Arbeit; dort ist die Lücke in `SPEC-531` Nr. 3
  zu schließen, bevor ein Fall sie festhält. **Ausgang:** weiter offen; Träger: Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md) (Halbsatz „Reste aus `slice-072`“), Trigger: Start des Slice, der
  `TARGET_DERIVATION`, `INVENTORY_RUN`, `DRIFT_CHECK` oder `EXEMPTION_EXPIRY` baut.
- `more` ist bei genau einer Gruppe Fälligem wahr (`due.size == groupSize`), die Spezifikation sagt „wahr, wenn
  weitere fällig sind“ (`SPEC-486` Nr. 1); der nächste Aufruf liefert `processed` 0 und `more` falsch. Der Stand ist der
  von `RecalculationRunner` (`claimed.size >= claimSize`); `slice-054` belegt allein 501 Aufträge bei Gruppe 500, nicht
  den Rand. Ein Fall hält den Rand fest (V2 rot). **Grenze, Trigger:** ein Contract-Test oder Betreiber verlangt `more`
  falsch bei genau einer Gruppe — dann holt die Abfrage einen Auftrag mehr. **Ausgang:** weiter offen; Träger: Zeile
  `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (Halbsatz „Reste aus `slice-072`“), Trigger wie dort.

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Review und Verifikation sind „gleiche Maschine, anderer Kontext“ (`modul-08-agentenrollen.md`): Bauer,
Reviewer, Verifier und Planner sind Subagenten desselben Kontexts der Maschine `open-iam-w1`, kein zweiter Mensch und
keine zweite Maschine.

- **Ergebnis:** Alle Liefer-Punkte der DoD sind geliefert: `IamBackgroundWorkPort` mit den fünfzehn Arbeiten nach
  `SPEC-531` in `open-iam-api`; `open-iam-provisioning` setzt ihn für `PROVISIONING_ORDER` um (Bereich `TENANT` und
  `ALL_TENANTS`, ruhender Mandant, unbekannter Mandant, fremde Arbeit `SCHEMA_VALIDATION_FAILED`);
  `ProvisioningWorker` ruft allein diesen Port mit `WorkScope.AllTenants`, `ProvisioningWorkPort` und der Parameter
  `tenants` entfallen. Bau `6e96c78e`, `e55f837b`, `b00edca1`; Einarbeitung des Reviews `ca96ae29`, `644324ee`. Review
  [`docs/reviews/2026-12-03-slice-072.md`](../../../reviews/2026-12-03-slice-072.md) (`9187139c`): 0 HIGH, 5 MEDIUM,
  2 LOW, 2 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-072-verifikation.md`](../../../reviews/2026-12-03-slice-072-verifikation.md)
  (`dfb1fe8c`): 0 HIGH, 1 MEDIUM, 2 LOW, 2 INFO; Zeilen 1, 2a und 4 der DoD bestätigt, 2b und 3 nicht bestätigt
  (Verifikation F-1), 5 bis 9 offen bis zu dieser Closure. Neun Mutationen der Verifikation (V1 bis V9) färben rot,
  darunter die drei, die im Review überlebten.
- **DoD, Stand der Closure:**
  - Zeile 1 (Port, Umsetzung, Fälle), Zeile 2a und Zeile 4 (Review): gesetzt, belegt durch Review und Verifikation.
  - Zeile 2b (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`) und Zeile 3
    (`make gates`): gesetzt, gefahren in dieser Closure, siehe den Beleg unten.
  - Zeile 5 (Doku-Update): gesetzt ohne Änderung eines Dokuments. Kein Dokument außerhalb von Reports, Register und
    `done/` nennt `ProvisioningWorkPort` (Suche in dieser Closure, wie in der Verifikation); der Nachzug an `CO-008`
    R-33 steht unten unter „Carveouts“.
  - Zeile 6 bis 9: gesetzt mit dieser Notiz, §6 und dem Register.
  - Klasse `dod-sagt-ungebautes-zu`: kein Auftreten. Keine DoD-Zeile sagt zu, was §1 oder „Benannt statt gebaut“ (§3)
    ausschließt (Verifikation, Abschnitt Plan gegen Code).
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (Verifikation F-1):**
  - Vor dieser Closure lag kein Beleg im Repo: Die Verifikation fuhr `make gates` und die Durchstiche nicht (gemeinsamer
    Nachweis unter `.harness/state/`, Docker bei anderen Läufen), und kein Artefakt nannte einen Lauf des Bauers.
  - Gefahren in dieser Closure im Arbeitsbaum außerhalb des Repos (`git worktree` von `origin/main`), Commit
    `d31055a7` auf dem Hauptzweig (der Code gleich dem von `d3438292`, dem Stand beim Push: dieser Commit ändert allein
    Markdown), Arbeitsbaum sauber vor und nach den Läufen, nacheinander: `make gates`, `make durchstich`,
    `make durchstich-keycloak`, `make durchstich-ganzer-weg`, je Exit 0; `docker ps` vor dem Lauf ohne Container. Zwei
    Vorläufe auf `dfb1fe8c` und `620049cb` endeten ebenso mit Exit 0 bei allen vier Targets; beim Start der
    Durchstiche des ersten stand der Container eines fremden Durchstichs (`openiam-durchstich-…`) in `docker ps`, den
    der Lauf nicht abwartete (jeder Lauf trägt einen eigenen Compose-Namen mit Prozesskennung, er berührte ihn nicht);
    als Beleg gilt deshalb der Lauf auf `d31055a7` bei freiem Docker.
  - Änderungen seit dem Stand der Verifikation (`644324ee`) bis `d31055a7` in `blf/`, `iam/` und `referenzanwendung/`
    (`git diff --name-only 644324ee..d31055a7`), außer Markdown und Stempeln unter `stempel/`, aus zwei Slices fremder
    Hand: `slice-052` (`ec9b4da3`) in `PostgresRecalculationStore.kt`, `CauseSetCodec.kt`, `Causes.kt`,
    `CauseSetTest.kt`, `OrderProcessor.kt`, `IamBackgroundWorkPortTest.kt` und `PersistenzSignaturenTest.kt`;
    `slice-055` in `PostgresStores.kt`, `PostgresAuditLogTest.kt`, `AuditJson.kt`, `CanonicalJson.kt`,
    `AuditJsonTest.kt` und `AssignmentGateTest.kt`. Davon berührt `slice-072` allein die Änderung in
    `OrderProcessor.allTenants`: `tenants.list` liest jetzt mit `TenantState.ACTIVE`, und ein Fall hält, dass ein
    gelöschter Mandant mit Ausfall `ALL_TENANTS` nicht scheitern lässt; beides ist Nacharbeit von `slice-052` an der
    Signatur von `list`, Review und Verifikation dieses Slice haben sie nicht gelesen. Die Läufe oben decken den Stand
    mit diesen Änderungen, das Urteil über sie fällt der Review von `slice-052` bzw. `slice-055`. Der Beleg gilt,
    solange sich `iam/` und `blf/` auf dem Hauptzweig bis zur Übernahme nicht weiter ändern.
- **Was hat funktioniert:** Die Mutationstabelle des Reviews (elf) und die der Verifikation (neun) fuhren in
  Wegwerfkopien statt der Zusage des Plans („rot unter Mutation“) zu glauben: Das fand drei Stellen, die hielten, ohne
  dass ein Fall rot wurde (M5, M8, M11), und nach der Nacharbeit sind alle rot. Der Plan nannte die Abweichung des
  Workers (je Mandant statt `ALL_TENANTS`) offen in §3 und §6; der Architect entschied „die Spezifikation gewinnt“, der
  Worker ruft jetzt `ALL_TENANTS` (V1 rot). Die Lücke in `SPEC-531` Nr. 3 und Nr. 4 (eigene, ungebaute Arbeit) wurde
  nicht in Stille gebaut: Plan, KDoc und §6 nennen sie, der Fall hält sie nicht als Vertrag.
- **Was ging anders als geplant:**
  - **Review F-1:** Der Plan baute den Worker je Mandant (Parameter `tenants`); die Entscheidung des Architects stellte
    ihn auf `ALL_TENANTS` um. Die Folgen (`lastFailure` und Log ohne Mandant, Ausnahme beendet den Aufruf) stehen in §6.
  - **Verifikation F-2:** Die Umstellung erzeugte eine Folge, die §6 nicht nannte: `runOnce` liefert 0, obwohl andere
    Mandanten bearbeitet sind. §6 führt sie jetzt unter dem Risiko des Worker-Bereichs.
  - **Review F-2:** Spec-Lücke zu eigener, ungebauter Arbeit; kein Fall, Ausgang in §6 (`wave-005-iam`).
  - **Review F-3:** Der Name „bei genau so vielen wie die Gruppe falsch“ behauptete mehr als der Rumpf prüfte; der Fall
    heißt jetzt wie sein Rumpf, und `more` bei genau einer Gruppe Fälligem steht als Abweichung von `SPEC-486` Nr. 1 in
    §6.
  - **Review F-4 bis F-6:** Fälle für `DELETION_PENDING`, den Ausfall von `tenants.list`, zwei gleichzeitige Aufrufe
    und den anderen Fehler (Nacharbeit `ca96ae29`). **F-7:** zwei Zeilen über 120 Zeichen umgebrochen. **F-8, F-9:**
    INFO, unverändert gültig; [`ADR-0073`](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
    ist `Proposed`, ihre Klausel gilt nicht, und kein Ausgang oder keine DoD-Zeile hängt an ihr.
  - **Verifikation F-1 und F-3:** Beleg der Läufe (oben) und Ausgänge ohne Wert in §6 (jetzt gesetzt).
  - **Verifikation F-4 und F-5 (INFO):** Testdateien tragen Zeilen über 120 Zeichen (Bestandsmuster, die Regel gilt für
    `src/main`); alle Sensoren der Rollen liefen auf der Maschine des Bauers, `make test` und die Stempel sind neu
    gerechnet, die Durchstiche erst hier.
- **Steering-Loop-Eintrag:** **Gezählt, nicht verkörpert:** Sechs Klassen trifft der Lauf, fünf sind schon
  verkörpert, und Review und Verifikation fanden sie, nicht der Bauer: `tragende-stelle-ohne-fall` (F-4, F-6;
  die Mutationsprobe des Reviews), `randwert-ohne-fall` (F-3), `beleg-und-gelaufener-stand-getrennt` (Verifikation
  F-1), `korrektur-erzeugt-neue-luecke` (Verifikation F-2: die Einarbeitung von Review F-1 schrieb den Weg von
  `runOnce`, dessen Folge der Review nicht sah). Neu im Register, je mit einer Datei:
  `szenario-der-nachweisliste-ohne-fall` (F-5, Stand `offen`) und `kotlin-zeile-ueber-120-zeichen` (F-7, Stand
  `verkörpert`, Regel im Reviewer-Skill seit `slice-111`). Die Regeln stehen in den Skills und Commands der Rollen
  und hielten im Review und in der Verifikation, nicht im Bau. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
  **Benannte Spec-Lücken:** `SPEC-531` Nr. 3 und Nr. 4 (eigene, ungebaute Arbeit eines Moduls hat weder Zustand noch
  Code; Träger `wave-005-iam`, Zeile der Roadmap) und `SPEC-486` Nr. 1 (`more` bei genau einer Gruppe Fälligem: „wahr,
  wenn weitere fällig sind“ gegen den Stand von `RecalculationRunner`; Träger dort). Gemeldet hat die erste das Review
  (F-2), die zweite der Plan (§6). **Kein neuer Sensor:** Kein Gate prüft, mit welchem Bereich ein Worker ruft
  (Review F-1: `verifizierbar` nein; [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) führt es als
  Grenze); Träger ist
  [`slice-146`](../in-progress/slice-146-architektur-fixtures-fuer-ports-und-typen.md) (Architektur-Fixtures,
  Worker-Bindung `SPEC-279` Nr. 2 d)), der `slice-072` voraussetzt.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-072.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-4: M8, M11; F-6: M5)
  - `BEO-ALL/randwert-ohne-fall` (F-3: der Rand der Gruppe bei `more`)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Verifikation F-1)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (Verifikation F-2)
  - neu `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (F-5: „zwei gleichzeitige Aufrufe“ aus `SPEC-486` Nr. 4)
  - neu `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-7)
  - Keine Klasse trifft: `abweichung-gedeckt-von-proposed-adr` (keine Abweichung von einer `Accepted`-ADR, die allein
    eine `Proposed` trägt: die Abweichung des Workers entschied der Architect,
    [`ADR-0073`](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) berührt allein F-8, INFO);
    `fall-legt-verstoss-gegen-die-spezifikation-fest` (der Plan nannte die Abweichung des Workers offen, kein Fall
    hielt sie als Vertrag fest; F-2 ist eine Lücke, kein Verstoß); `kommentar-beschreibt-nicht-den-code` (der Name aus
    F-3 steht unter `randwert-ohne-fall`, nicht doppelt); `uebergebener-befund-ohne-traeger` (Verifikation F-3, Ausgang
    „bei Closure“ vor der Closure zulässig; jetzt je mit Träger).
  - Schwelle 3: Fünf Klassen tragen den Ausgang `verkörpert`, die sechste (neu) hat eine Datei; durch diese
    Closure erreicht keine Klasse mit dem Stand `offen` 3 Dateien. Der Lese-Schritt der Welle-Closure ist nicht
    ausgelöst.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: die Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md) (Halbsatz „Reste aus `slice-072`“: Worker-Bereich, eigene ungebaute Arbeit,
  `more` am Rand); Träger des Sensors zur Worker-Bindung: `slice-146`.
- **Carveouts:** [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-33 („Worker hängt an einem
  Port je Modul statt an `IamBackgroundWorkPort`“) ist aufgelöst: Die Spalte „Träger“ der Zeile nennt `slice-072` als
  aufgelöst, eine Geschichtszeile hält es fest, `slice-072` steht in der Folge-Slice-Liste. Der Slice ändert keine
  andere Zeile.
- **Risiken aus §6:** alle mit Ausgang: eines eingetreten und im Slice behoben (Sicherung ohne Fall), drei weiter
  offen mit Träger (Worker-Bereich, eigene ungebaute Arbeit, `more` am Rand), je mit Trigger.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner angelegt; die Zeile
  `wave-005-iam` ist Träger, keine Slice-Datei, und `slice-146` trägt den Sensor. Register: die sechs Dateien oben;
  jedes Verzeichnis trägt ein nicht leeres `evidence/`.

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
