# Slice slice-553: Wegfall der Verantwortung schreiben und in der Wirksamkeit lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-338` Nr. 3, Nr. 5, Nr. 6 und Nr. 7 · `SPEC-343` · `SPEC-309` Nr. 3 b) · `SPEC-348`
Nr. 5 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Wegfall einer Verantwortlichen nach `SPEC-338` Nr. 5 wird geschrieben, und die Wirksamkeit nach Nr. 3
liest `lost`. Der Übergang der Verantwortlichen nach `DISABLED` mit `LEFT` und ihr Löschen setzen `lost` und `lostAt`
an jeder Dienstidentität, deren Relation auf sie zeigt. Jeder Übergang, der eine wirksame Verantwortung unwirksam macht
oder `lost` wahr setzt, schreibt Wegfalleintrag, `RESPONSIBLE_LOST` und `ServiceIdentityResponsibilityLost.v1`
(`SPEC-343`) und erhöht die `assignmentRevision` der Dienstidentität, alles in seiner Transaktion. Eine Dienstidentität
mit `lost` wahr ist ohne wirksame Verantwortliche, auch nach der Rückkehr der Verantwortlichen nach `ACTIVE`, bis jemand
benannt ist; der Bericht nach Nr. 7 liefert `effective`, `lostAt` und die Wegfalleinträge.
Der E2E-Fall zum Wegfall prüft mit dem produktiven Schreiber von `ServiceIdentityResponsibilityLost.v1`
den Prozessbeginn an `serviceIdentityId` im selben Commit (`SPEC-465` Nr. 4, slice-738).

Herkunft: Code-Review F-1 von
[slice-370](../done/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md). Die Ablage
führt `responsibility.lost` nicht (KDoc von `RecordIdentityDirectory`), und kein Slice trug Schreiber oder Leser:
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md) trägt die Rücknahme von `lost` beim Benennen
(`SPEC-338` Nr. 4),
[slice-355](slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md) nennt den Schreiber
nur als Trigger, [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md) liest `responsible.lost` nur
für den Berechtigungsbericht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Lebenszyklus-Übergänge selbst, der Lauf der Zeitsteuerung mit `EXIT_DUE` und das Löschen einer Identität — sie
  bauen [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) und
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md); dieser Slice hängt den Wegfall in deren
  Transaktion.
- Benennen einer Verantwortlichen und Rücknahme von `lost` (`SPEC-338` Nr. 4) — Gegenstand von
  [slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md).
- Szenario `IDN-E2E-014` im E2E — es braucht Neubenennung und Zuweisung und läuft in
  [slice-754](slice-754-datierung-und-dienstidentitaeten-im-e2e-belegen.md); dieser Slice liefert die
  Bausteine und ihre Fälle in `make test`.
- REST-Abbildung von `GET /v1/service-identities` und `GET /v1/service-identities/responsibility-losses` (`SPEC-342`)
  — ein Transportweg, kein Verhalten des Ports; er gehört zu dem Slice, der die Endpunkte der Identität abbildet.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Wegfall schreiben** (`SPEC-338` Nr. 5, `SPEC-343`): Je Übergang der Verantwortlichen aus `ACTIVE` ohne fälligen
      Austritt nach `SECURITY_HOLD`, `TEMPORARY_ABSENCE`, `EXIT_DUE`, `DISABLED`/`LEFT` und Löschen sowie je Übergang
      aus Sperre oder Abwesenheit nach `LEFT` und Löschen belegt ein Fall genau einen Wegfalleintrag,
      `RESPONSIBLE_LOST` und ein Outbox-Ereignis je Dienstidentität und die erhöhte `assignmentRevision`; `lost` und
      `lostAt` genau bei `LEFT` und Löschen, beim Löschen den Entfall der Relation. Ein erzwungener Rollback nimmt alles
      gemeinsam zurück. Gegenfälle: Ein Übergang ohne verantwortete Dienstidentität schreibt nichts.
- [ ] **Wirksamkeit liest `lost`** (`SPEC-338` Nr. 3 und Nr. 6, `SPEC-309` Nr. 3 b)): `assignee(D).responsibleEffective`
      ist falsch bei `lost` wahr, auch mit `P` wieder `ACTIVE`; die Zuweisungsschranke weist Zuweisung und
      Verlängerung dann mit `IDENTITY_NOT_ASSIGNABLE` ab, ein Entzug bleibt möglich. `personIds(D)` bleibt `[P]` und
      `members(P)` `{P, D}` (`SPEC-348` Nr. 5). Die Grenze im KDoc von `RecordIdentityDirectory` und die Zeile
      „`ACTIVE` nach Rückkehr, `lost` wahr“ aus slice-370 §3 bekommen damit ihren Fall.
- [ ] **Bericht** (`SPEC-338` Nr. 7): `serviceIdentities(ALL | WITHOUT_RESPONSIBLE)` liefert `effective` und `lostAt`
      je Zustand der Matrix aus §3, `responsibilityLosses(since?)` die Einträge seitenweise; ohne
      `identity.responsibility.read` abgewiesen.
- [ ] Zustandsraum und Satztabelle in §3 vor dem Code: je Zustand der Verantwortlichen (Zeilen wie slice-370 §3) und je
      Übergang die erwarteten Schreibungen; jeder Satz von `SPEC-338` Nr. 3, Nr. 5 und Nr. 7 mit Fall, Probe oder
      Ausnahme mit Grund. Mutation je tragender Stelle (Setzen von `lost`, Lesen in der Wirksamkeit, Eintrag je
      Übergang), Ergebnis in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt seine Kennungen als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)); `make spec-abdeckung`
      endet mit Exit 0 ohne Befund der Form, die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`.
      Die Closure belegt `make stempel-check` nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und die E2E-Läufe, wenn der Diff einen
      Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ändert.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RecordIdentityDirectory` (`open-iam-identity`) | update | Liefer-Punkt 2: `assignee` liest `responsibility.lost` |
| `IdentityLifecycleRecorder` und die Übergänge aus slice-623 und slice-460 | update | Liefer-Punkt 1: Wegfall in der Transaktion des Übergangs |
| Datensatz der Identität und seine Ablage (`responsibility { lost, lostAt? }`, Wegfalleintrag) | update / neu | Liefer-Punkte 1 und 3 |
| `IdentityPort` (`serviceIdentities`, `responsibilityLosses`) | update | Liefer-Punkt 3 |
| `RecordIdentityDirectoryTest`, `AssignmentGateTest`, Testklassen der Übergänge | update / neu | Liefer-Punkte 1 bis 3 nach `SPEC-338` Nr. 3, 5, 7 zu [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Die Dateien der Übergänge und der Ablage stehen erst, wenn slice-623 und slice-460 in `done/` liegen; der Planner trägt
sie vor `open → next` mit Pfad in diese Tabelle ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md),
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) und
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bericht nach Liefer-Punkt 3 braucht eine eigene
  Lesesicht oder Ablage außerhalb des Datensatzes; dann geht er in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Übergang aus Liefer-Punkt 1 hat keinen produktiven Schreiber; der Plan nennt
  dessen Träger vor dem Neustart.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, jede Mutation aus §3 ist rot, `make gates` ist grün, und die Closure-Notiz verankert
Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Stelle `SPEC-343` ordnet slice-492 [slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md) zu
  (DoD-Zeile dort); ihr Ereignis schreibt allein der Wegfall dieses Slice. Startet slice-462 zuerst, erfüllt er die
  Zeile nicht mit einem Fall des Ereignisses. Der Planner von `wave-005-iam` legt beim Eröffnen der Welle fest, welcher
  der beiden Slices die Zeile trägt.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt in `open-iam-identity`
und `open-iam-access`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten;
`BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` ist die Herkunft.

Alle berührten Sub-Areas GF.
