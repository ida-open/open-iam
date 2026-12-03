# Slice slice-144: Typdeklaration: Annotationen und `TypeModuleProvider` in `blf-api`, die drei IAM-Typartefakte

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code);
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen);
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
(Scope); [ADR-0002](../../adr/0002-code-first-objektmodell.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-253` · `SPEC-254` · `SPEC-076` · `SPEC-110` · `SPEC-279`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-144`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Typmodul lässt sich nach `SPEC-253` deklarieren: `blf-api` trägt die Annotationen (`@ObjectType`,
`@Attribute`, `@Relation`, `@Required`, die Ergänzungen nach Nr. 3, `@Extensible`) und den Provider
`TypeModuleProvider`; `open-iam-identity-types`, `open-iam-access-types` und `open-iam-provisioning-types` deklarieren
ihre Typen `identity`, `org_unit`, `role`, `access_offer` und `account` mit den Attributen aus `SPEC-253` Nr. 10 und
registrieren sich über `ServiceLoader`. Bei der Planung steht keine der Annotationen in `blf-api`, und die drei
Typartefakte tragen nur ihre Build-Datei.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Laden, Prüfen und Registrieren der Typen (`TYPE_REGISTRATION_INVALID`) und der Snapshot — `slice-145`.
- Der Test, dass ein Typmodul keine Logik trägt — `slice-075` (ohne Welle; Zuordnung zur Welle ist Entscheidung der
  Roadmap).
- Ableitung der Schemadatei — `wave-003-persistenz`; Typen der Beispieldomäne der Anwendung — Referenzanwendung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Annotationen und `TypeModuleProvider` stehen in `blf-api`; die Ergänzungen sind die geschlossene Menge nach
      `SPEC-253` Nr. 3, die Datentypen die nach `SPEC-254`.
- [ ] Die drei Typartefakte deklarieren die Typen und Attribute nach `SPEC-253` Nr. 10 und hängen allein von `blf-api`
      ab; `make architecture-check` grün, `make architecture-fixtures` unverändert grün.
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
| `blf-api` (neue Datei `Types.kt`) | neu | die Annotationen nach `SPEC-253` Nr. 2, 3 und `@Extensible` (Nr. 8), `TypeModuleProvider` |
| `blf-api` (neue Testdatei `TypeDeclarationTest.kt`, Testressource `META-INF/services`) | neu | Retention, Werte und Wiederholbarkeit zur Laufzeit; Provider über `ServiceLoader` |
| `open-iam-identity-types` (`IdentityTypes.kt`, `IdentityTypeModule.kt`, `META-INF/services`) | neu | `identity` (ohne Konstruktorfelder) und `org_unit` mit den Relationen nach `SPEC-253` Nr. 10 d), e) |
| `open-iam-access-types` (`AccessTypes.kt`, `AccessTypeModule.kt`, `META-INF/services`) | neu | `role` nach Nr. 10 a), `access_offer` nach Nr. 10 f) |
| `open-iam-provisioning-types` (`ProvisioningTypes.kt`, `ProvisioningTypeModule.kt`, `META-INF/services`) | neu | `account` nach Nr. 10 b) mit `AccountState` |
| die drei Typartefakte (`DeclarationReader.kt` und je ein Test unter `src/test`) | neu | liest die Deklaration per Reflection und hält Typ, Feld, Pflicht, Ergänzung und Relation gegen Nr. 10 |
| `stempel/` | update | schreibt `make test` |

`tools/repo/architecture-settings.gradle.kts` und `.a-check.yml` bleiben unverändert: kein neuer Pfad, die Build-Dateien
der Typartefakte tragen weiter allein `blf-api`.

- Die Attributlisten stehen in `SPEC-253` Nr. 10 a) bis f) und `SPEC-308` Nr. 1; wo ein Attribut dort nicht steht, ist
  es eine Spec-Lücke.
- **Gelesen wurden:** `SPEC-254` (Datentypen, zulässige Ergänzungen), `SPEC-337` Nr. 1, `SPEC-338` Nr. 3 (Relationen),
  `SPEC-125` b), `SPEC-308` Nr. 1.

**Benannt statt gebaut (Spec-Lücken, ohne Träger bis zur Closure):**

- Die Form der Kennzeichnungen nach `SPEC-253` Nr. 10 d) (verwaltet, teilnehmerpflichtig, Entfernen beim Löschen des
  Ziels, Ausschluss von `getRelation`/`listRelations`) steht in keiner Spezifikationsstelle; die Typartefakte tragen sie
  nicht.
- `identity` hat in Nr. 10 keine Attribute; die Klasse trägt keine Konstruktorfelder (keine `data class`, Kotlin
  verlangt mindestens ein Feld).
- Die Darstellung „ohne Obergrenze“ einer Relation (`role_assignment`) steht nicht fest; `RELATION_UNBOUNDED`
  (`Int.MAX_VALUE`) ist eine Setzung dieses Slice.
- Der Typ der Grenzen von `@Range` ist nicht festgelegt; `Long` kann Grenzen eines `DECIMAL` mit Nachkommastellen nicht
  nennen. Die Voreinstellungen von `@Size` sind ebenfalls nicht festgelegt (`min` 0, `max` `Int.MAX_VALUE`).
- Ob `account.state` Pflicht ist, sagt Nr. 10 b) nicht; `state` ist Pflicht, `activationPending` nullbar (Boolean, nur
  Active Directory).
- `@ExtendsType` (Nr. 8 b)) steht nicht in der Liste dieses Slice und ist nicht gebaut.
- `TypeModuleProvider.types` ist `List<Class<*>>`; ob `KClass` oder `Class` gilt, legt `SPEC-253` Nr. 4 a) nicht fest.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Typen von `role` und `access_offer` brauchen Festlegungen
  jenseits `SPEC-253` Nr. 10; sie wandern in einen Slice mit der Spec-Änderung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-253` oder `SPEC-254` wird geändert, oder
  [ADR-0002](../../adr/0002-code-first-objektmodell.md) wird abgelöst.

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

- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Logik rutscht in ein Typmodul, bevor `slice-075` den Test baut; bis dahin hält das Review die Regel (`SPEC-076` d)) —
  **Ausgang:** bei Closure.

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
