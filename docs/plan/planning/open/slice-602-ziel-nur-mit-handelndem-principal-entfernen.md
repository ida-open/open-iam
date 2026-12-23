# Slice slice-602: Ziel nur mit handelndem Principal entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1

**Berührte Spec-Stellen:** `SPEC-357` Nr. 2 und Nr. 4 · `SPEC-368` (`OPERATOR_BINDING_ACTOR_MISSING`) · `SPEC-402` Nr. 5
· `SPEC-440` Nr. 6 g) · `SPEC-101` — gelesen, nicht geändert.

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

**Ziel:** Wer ein Ziel entfernt, nennt mit `changedBy`, wer handelt. Fehlt die Angabe, weist das Framework die Übergabe
ab und übernimmt nichts daraus.

**Herkunft:** [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) §Konsequenzen,
Folgepflicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Die Prüfung liegt allein in `blf-security` und wirkt ohne den IAM-Teil. Die Schutzlage baut
[slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md), die Anbindung in der Komposition
[slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Schreiben der Schutzlage — [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md).
- Kein produktives Entfernen in der Referenzkomposition und kein Lauf von `CAU-E2E-21` oder `BES-E2E-009` —
  [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md).
- Keine Prüfung, ob die angegebene Person stimmt oder eine Identität hat —
  [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 verlangt sie nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfung:** Entfernt eine Übergabe ein Ziel und fehlt `changedBy`, ist `issuer` oder `principalId` leer oder der
      Aussteller `system`, endet sie mit `OPERATOR_BINDING_ACTOR_MISSING`. Nichts wird übernommen, auch nicht der Rest
      der Liste, und es entsteht genau ein `OPERATOR_BINDING_CHANGE` mit `REJECTED`. Dieselbe Übergabe mit Principal
      gelingt danach.
- [ ] **Grenzen der Pflicht:** Ersatz einer Bindung, Hinzufügen und eine Kennung ohne Wirkung gelingen ohne `changedBy`.
      Ist die Übergabe auch sonst ungültig, gilt die Rangfolge nach `SPEC-357`.
- [ ] **Anleitung:** `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-restore.md` nennen die Pflichtangabe, auch
      beim Wiederholen nach einem Restore, die Folge für die übrige Liste und die Empfehlung, einen Principal mit
      zugeordneter Identität anzugeben.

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
| `blf/core/blf-security/src/main/` (`AdoptOperatorBindings.kt`) | update | Prüfung vor jeder Wirkung, Abweisung mit eigenem Code; `notifyRemoval` übergibt `changedBy`, eine leere Liste kommt dort nicht mehr vor |
| `blf/ports/blf-api/src/main/` | update | Fehlercode, KDoc des Ports; Signaturstand |
| `blf/testing/blf-testing/` (`OperatorBindingScenarios.kt`, `OperatorBindingAdoptionTest.kt`, `OperatorBindingOperationsTest.kt`) | update | Vertragsszenario und Einheitsfälle; bestehende Fälle ohne `changedBy` beim Entfernen nachziehen |
| `blf/ports/blf-api/src/test/` (`BuildNachweisTest.kt`) | umziehen | Nach `io.github.pt9912.openiam.blf.api` (`SPEC-279` Nr. 2 f)); eigener Commit für `git mv`, Zeilen „Fall → Ziel“ in §3 für `make umzugsbilanz` |
| `referenzanwendung/src/durchstich/` (`OperatorBindingPostgresTest.kt`) | update | Entfernen mit Principal; löst die E2E-Targets aus |
| `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-restore.md` | update | Entfernen eines Ziels, Wiederholen nach dem Restore, Fehlertabelle |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Angabe (Unit) | fehlt; `issuer` leer; `principalId` leer; `issuer` `system`; vollständig | „Prüfung entfällt“; je Teilbedingung entfernt |
| Art der Übergabe (Unit) | Entfernen, Ersatz, Hinzufügen, wirkungslose Kennung, je ohne `changedBy` | „Prüfung bei jeder Übergabe“; wirkungslose Kennung gilt als Entfernen |
| Schutz endet nicht (Unit) | ein anderes Ziel schützt weiter, ohne `changedBy` | „Abweisung allein beim Ende eines Schutzes“ |
| Wirkung der Abweisung (Vertragsszenario) | Liste mit Entfernen und Hinzufügen; danach mit Principal | die übrige Liste wird übernommen; das Ereignis fehlt oder entsteht zweimal |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `AdoptOperatorBindings.kt` oder
`OperatorBindingScenarios.kt` als Datei, die er ändert.

**Bindung nach außen:** [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) startet erst, wenn
dieser Slice in `done/` liegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Fehlercode verlangt eine Änderung der Signatur des Ports;
  Port und Doubles gehen dann voraus.
- `in-progress` → `open` (blockiert): Die Rangfolge gegenüber einer sonst ungültigen Übergabe ist in `SPEC-357` nicht
  eindeutig; der Architect entscheidet.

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

- Bestehende Fälle entfernen Ziele ohne `changedBy`; einer kann dabei eine andere Zusage prüfen, die mit der Umstellung
  nicht verloren gehen darf. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-security`,
`blf-testing` und zwei Seiten der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Formen eines
fehlenden Principals).

Alle berührten Sub-Areas GF.
