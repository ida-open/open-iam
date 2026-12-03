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

- [ ] `IamBackgroundWorkPort` steht mit der geschlossenen Menge der Arbeiten nach `SPEC-531` in `open-iam-api`;
      `open-iam-provisioning` setzt ihn um, Bereich samt „alle Mandanten“, und weist die Arbeit der übrigen IAM-Module
      ab; Fall je Bereich, je ruhenden Mandantenzustand (`SUSPENDED`, `DELETION_PENDING`), je Fehlerweg des Bereichs
      „alle Mandanten“, für zwei gleichzeitige Aufrufe und für die Arbeit der übrigen IAM-Module; die Mutation der
      Stelle eines Falls färbt ihn rot, ausgenommen die Grenzen in §6.
- [ ] `ProvisioningWorker` ruft allein diesen Port, `ProvisioningWorkPort` entfällt; `make durchstich`, `make
      durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
  **Ausgang:** bei Closure.
- Der Worker ruft mit `ALL_TENANTS` (`SPEC-486` Nr. 1 a)), so entschieden vom Architect (die Spezifikation gewinnt).
  Verloren geht, was `slice-048` je Mandant baute: `lastFailure` und das Log nennen den Mandanten nicht mehr,
  und die Ausnahme eines Mandanten endet den Aufruf, sodass die Mandanten mit größerer Kennung in diesem Aufruf nicht
  folgen; `SPEC-486` Nr. 1 b) setzt allein bei `PERSISTENCE_UNAVAILABLE` mit den übrigen fort. Die Fälle zur Bindung
  (Auftrag ohne Bindung `RETRYABLE`, der Mandant ohne Bindung vor und hinter dem gebundenen) laufen weiter, weil
  `OrderProcessor.releaseUnbound` die Ausnahme dort nicht wirft; der Fall zum Fang je Mandant (`slice-048`) ist durch
  den Fall zur Ausnahme eines Aufrufs ersetzt. **Grenze, Trigger:** ein Fehler eines Mandanten außer
  `PERSISTENCE_UNAVAILABLE` hält im Betrieb Mandanten auf, oder ein Betreiber braucht die Kennung des
  Mandanten im Log eines Ausfalls — dann entscheidet der Architect über die Fortsetzung bei weiteren Fehlern in
  `SPEC-486` Nr. 1 b). **Ausgang:** weiter offen, Träger bei Closure.
- Lücke der Spezifikation: `SPEC-531` Nr. 3 reserviert `SCHEMA_VALIDATION_FAILED` für die Arbeit eines anderen Moduls
  und `INSTALLATION`; für die eigene, noch ungebaute Arbeit nennt keine Stelle Zustand oder Code. Die Umsetzung lehnt
  sie wie fremde ab, ohne Fall. **Trigger:** `wave-005-iam` baut die Arbeit; dort ist die Lücke in `SPEC-531` Nr. 3
  zu schließen, bevor ein Fall sie festhält. **Ausgang:** weiter offen, Träger `wave-005-iam`.
- `more` ist bei genau einer Gruppe Fälligem wahr (`due.size == groupSize`), die Spezifikation sagt „wahr, wenn
  weitere fällig sind“ (`SPEC-486` Nr. 1); der nächste Aufruf liefert `processed` 0 und `more` falsch. Der Stand ist der
  von `RecalculationRunner` (`claimed.size >= claimSize`); `slice-054` belegt allein 501 Aufträge bei Gruppe 500, nicht
  den Rand. Ein Fall hält den Rand fest. **Grenze, Trigger:** ein Contract-Test oder Betreiber verlangt `more` falsch
  bei genau einer Gruppe — dann holt die Abfrage einen Auftrag mehr. **Ausgang:** weiter offen, Träger bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
