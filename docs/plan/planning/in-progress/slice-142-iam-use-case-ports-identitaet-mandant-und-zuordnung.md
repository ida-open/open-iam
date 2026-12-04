# Slice slice-142: IAM-Use-Case-Ports von Identität, Mandant, Zuordnung und Quellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung);
[LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries);
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen);
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte);
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Scope);
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-301` · `SPEC-341` · `SPEC-224` · `SPEC-349` · `SPEC-347` · `SPEC-366` · `SPEC-362` ·
`SPEC-104` · `SPEC-279` · `SPEC-304` · `SPEC-299` · `SPEC-358` · `SPEC-357`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-142`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports und Verträge des Moduls `open-iam-identity` stehen in `open-iam-api`:
`TenantAdministrationPort`, `IdentityPort`, `OrganisationPort`, `DormancyPort`, `IdentityLifecyclePort`,
`PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort`, die Verträge `IdentityLifecycleParticipant`,
`IdentityRemovalParticipant` und `DurableMarkLedger`, dazu der Driven Port `IdentitySource` mit `SourceRequest`,
`SourceSnapshot`, `SourceRecord` und den vier Fehlercodes `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`,
`SOURCE_LIMIT_EXCEEDED`, `SOURCE_COLUMN_MISSING` in `ErrorCode` (`SPEC-358` Nr. 1); das vorhandene `IdentityDirectory`
ist gegen `SPEC-341` Nr. 1 a)
gelesen. Java-Aufrufer nutzen sie ohne Kotlin-spezifische Annahmen (`SPEC-104`). Dazu stehen im Gerüst von `slice-134`
die Vertragsfälle `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1, `SPEC-299` Nr. 2 b)) für Driving Adapter: ein Einstieg, den
ein Aufrufer mit seinem Adapter und den Mitteln nach `SPEC-299` Nr. 2 d) füllt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in `open-iam-identity` und Typartefakte — `wave-005-iam` bzw. `slice-144`; Quell-Adapter, die
  `IdentitySource`
  umsetzen — `wave-006-adapter`.
- Die Vertragsfälle `SRC-CT-01` bis `-05` und das Double von `IdentitySource` —
  [`slice-152`](../open/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md); hier allein Deklaration.
- Ports von Zugriff, Governance und Provisionierung — `slice-143`.
- Contract-Szenarien einer Komposition (REST und In-Process, `SPEC-102`) — `wave-007-kompositionen`.
- Ein Driving Adapter, der `ISO-08` oder `ISO-09` besteht (REST-Adapter, OIDC-Adapter) — `wave-006-adapter` bzw.
  `wave-007-kompositionen`; hier allein die Fälle gegen ein Double, das den Vertrag erfüllt, und eines mit Verletzung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Ports und Verträge stehen mit den Typen ihrer Signaturen in `open-iam-api`, darunter `IdentitySource` mit
      seinen Typen und die vier `SOURCE_*`-Codes in `ErrorCode` von `blf-api`; `IdentityDirectory` ist gegen
      `SPEC-341` Nr. 1 a) abgeglichen (dort legt der Bau die Signaturen fest, sie gehen in den Signaturstand).
- [ ] Port-Namen ohne Operationen oder Typen in der Spezifikation (Prüfung beim Lesen, Kandidat `DurableMarkLedger` mit
      `record` und `closed` in `SPEC-362` Nr. 5 a)) sind im Bericht als Spec-Lücke benannt, nichts erfunden.
- [ ] `ISO-08` und `ISO-09` laufen im Gerüst von `slice-134` grün gegen einen vertragskonformen Driving Adapter als
      Double und rot gegen einen mit eingespielter Verletzung (Mandant aus dem Aufruf ohne Bindung an die
      Authentisierung, Aussteller ohne Bindung an den Mandanten).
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
| `open-iam-api` (`IdentityDirectory.kt`, neue Dateien) | update | Ports, Verträge, Typen, `IdentitySource` mit `SourceRequest`, `SourceSnapshot`, `SourceRecord` |
| `blf-api` (`Errors.kt`, `src/test`) | update | vier `SOURCE_*`-Codes in `ErrorCode`; der Test von `ErrorCode` hält sie in der Menge |
| `open-iam-domain` | update | Datensätze, soweit Domain-Modell (nur `blf-model`/`blf-api` als Kanten, `SPEC-076` g)) |
| Aufrufer in `open-iam-identity`, `referenzanwendung` | update | Signaturänderung, eine Ursache |
| `blf-testing` | update | Einstieg und Fälle `ISO-08`, `ISO-09` für Driving Adapter, Doubles |

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-072`
ebenso (er ändert `open-iam-api`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in
`in-progress/`.

**Vorbedingung von `IdentitySource`:**
[`slice-140`](../done/slice-140-einstiegs-ports-des-kerns.md)
liegt in `done/`:
`IdentitySource.open` nimmt `OperatorBinding` (`SPEC-358` Nr. 1, `SPEC-357` Nr. 1),
den Typ von `OperatorBindingPort`.
Bis
dahin steht der Slice ohne diesen Punkt; die übrigen Ports und Verträge laufen davon unberührt.

**Vorbedingung der Fälle:** [`slice-148`](../open/slice-148-testkit-modul-der-iam-ports.md) liegt in `done/`:
Die Fälle der IAM-Ports und ihre Doubles liegen in `open-iam-testing`, nicht in `blf-testing`
([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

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

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- `SourceRecord.defect` ist ein Wahrheitswert; `IdentitySource.open` wirft eine `BlfException` mit einem der vier
  `SOURCE_*`-Codes, auch beim Durchlauf von `records()`, und liefert nie einen Teilinhalt (`SPEC-358` Nr. 1): Der Bau
  hält das in KDoc und `ErrorCode`, der Fall folgt in `slice-152` — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Die Lesart-Fragen `LF-123-1` und `LF-094-1` bis `-4` (Operator) berühren Stellen dieser Ports; eine abweichende
  Antwort ändert einen Port — **Ausgang:** bei Closure.
- Die Zeile `blf-testing` in §3 ist so zu lesen, dass sie `open-iam-testing` meint
  ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)); ein Fall in `blf-testing` oder eine Kante von
  dort auf `open-iam-api` weist `make architecture-check` ab — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
