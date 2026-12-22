# Slice slice-609: Konten in der Basiskomposition registrieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle, wie slice-605).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 6 d) · `SPEC-253` Nr. 10 und Nr. 11 · `SPEC-341` Nr. 1 i) · `SPEC-404` ·
`SPEC-428` Nr. 3 a) — gelesen, nicht geändert.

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

**Ziel:** Die Basiskomposition führt `open-iam-provisioning-types` im Betrieb, registriert `account` und startet mit
allen Ports, die der Typ verlangt.

**Herkunft:** `SPEC-283` Nr. 6 d) und Nr. 7 mit dem Review dazu vom 2026-12-22 (Nachtrag 2), Befund F-10; Start und
Bindungen sind am selben Tag im Code geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Mit registriertem `account` endet der Start heute immer mit `PORT_NOT_CONFIGURED` für
`DerivedEffectGuard`: Der Vertrag hat keine Umsetzung. Sie baut
[slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md); danach ist die Registrierung ein
eigener, kleiner Schritt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umsetzung von `DerivedEffectGuard` —
  [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md).
- Kein vorläufiger Wächter, der alles zulässt oder abweist — er würde eine Zusage aus `SPEC-404` vortäuschen.
- Kein Ende der Speicherung ohne Typregister —
  [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Start:** `Basiskomposition.registry()` enthält `account`, die Abhängigkeit steht unter `implementation`. Der
      Start bindet `DerivedEffectGuard`, `DesiredStateParticipant` und `MultiUserTargetPermissions`; fehlt einer, endet
      er mit `PORT_NOT_CONFIGURED` und dem Namen.
- [ ] **Kleinere Basis:** Ohne Provisionierung führt die Komposition kein `account`, weil kein eingebundenes Modul es
      verlangt, oder sie bindet den Teilnehmer; der Fall nennt, welcher Weg gilt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
| `referenzanwendung/build.gradle.kts` mit Sollform | update | `open-iam-provisioning-types` von `testImplementation` nach `implementation` |
| `Basiskomposition.kt` | update | `registry()`, `requireProvisioningStart` und `requireBaseStartupPorts`: Der Wurf ohne Bedingung für `DerivedEffectGuard` entfällt; `MultiUserTargetPermissions` hat heute keine Umsetzung |
| `iam/application/open-iam-provisioning/src/main/` (`ProvisioningInitializationPorts.kt`) | update | `DerivedEffectGuard` ist dort als nicht verfügbar geführt, soweit `slice-523` das nicht schon ändert |
| `BasiskompositionTest.kt`, `ParticipantPortsTest.kt`, `TypartefakteTest.kt` | update | Heute rot erwartete Starts mit `account` werden grün; je Port bleibt ein roter Fall |
| E2E mit Provisionierung (`KeycloakDurchstichTest.kt`, `GanzerWegTest.kt`, `BetreibergebundenesKeycloakZielTest.kt`) | update | Laufen mit registriertem `account` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Bestand | erwartete Menge der drei Typartefakte und der Erweiterung | ein Artefakt fehlt im Betrieb |
| Ports | je verlangtem Port gebunden und nicht gebunden | ein Port wird nicht geprüft; falscher Name |
| Provisionierung aus | mit und ohne `account`, mit und ohne Teilnehmer | `account` ohne Teilnehmer startet |
| Wirkung | Konto anlegen, ändern, entziehen; eigener Vorteil abgewiesen | Wächter gebunden, aber nicht gerufen |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md)
und [slice-608](slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md) liegen in `done/`,
`MultiUserTargetPermissions` hat unter `src/main/` eine umsetzende Klasse (heute keine), und kein Slice in
`in-progress/` nennt in §3 `Basiskomposition.kt`.

**Bindung nach außen:** [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md),
[slice-611](slice-611-verlangte-typen-der-iam-module-beim-start-pruefen.md) und
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) starten erst, wenn dieser Slice in `done/` liegt.
[slice-324](slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md) und
[slice-325](slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md) warten auf denselben Wächter.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Portbindung braucht neuen Hauptcode in einem IAM-Modul; er geht in einen
  eigenen Slice davor.
- `in-progress` → `open` (blockiert): `slice-523` deckt einen Weg nicht, den der Start der Basiskomposition verlangt.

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

- **Frage an den Architect und zur Reihenfolge:**
  [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) wartet auf `slice-507`, `slice-508`
  und `slice-510` in `wave-005-iam`. Liegt dieser Slice vor `slice-595`, wartet auch der größte Teil von
  `wave-017-natives-image` darauf. Empfehlung: `slice-595` stellt die Registratur um, die Basiskomposition übergibt ihre
  Provider bis `slice-610` ausdrücklich, und erst `slice-610` lädt sie über `ServiceLoader`. Ist dieser Zwischenstand
  gegenüber `SPEC-253` Nr. 4 zulässig? — **Ausgang:** bei der Closure.
- Für `MultiUserTargetPermissions` fand die Suche keine Umsetzung unter `src/main/` und keinen Bau-Slice, der sie nennt.
  Vor dem Start steht hier ihr Träger — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung,
`open-iam-provisioning` und die E2E.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
