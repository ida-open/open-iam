# Slice slice-247: Connector-Abbildungsprüfung und Sichtbarkeitsfenster

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` ([Roadmap](../in-progress/roadmap.md))

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a) und Negative ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-138` Nr. 5 · `SPEC-450` Nr. 3 · `SPEC-452` · `SPEC-161` — Träger von `SPEC-161`
nach slice-491 (Klasse Produkt). `SPEC-220` Nr. 1 a) und b) und Nr. 6 a) für `checkMapping`, Vorlegen und Freigeben —
gelesen, nicht geändert; Träger nach slice-440.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine echte Connector-Antwort zu `checkMapping` bestimmt das Sichtbarkeitsfenster im
Provisionierungs-Worker. Keycloak und die Vertragsfälle benutzen dieselbe API.

CO-008 R-38 verweist auf diesen Slice. Die Träger der übrigen Angleichung von `ProvisioningTarget`
(`listAccounts`, `runDate`, `lockShared` und weitere Aufruf- und Ergebnistypen) folgen den schon eingetragenen
Zeilen der Roadmap für `wave-005-iam` und `wave-006-adapter`. Die übrigen Connectoren binden ihre
eigenen Fähigkeiten in `wave-006-adapter` an die hier gelieferte API.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die öffentliche Operation `checkMapping(mapping: TargetMapping): MappingCheck` mit spezifiziertem Ergebnis
      ist aufrufbar. Keycloak prüft die tatsächliche Abbildung und meldet seine unmittelbare Sichtbarkeit mit
      `delayedVisibility=false`. Der gemeinsam nutzbare Vertragsfall `TGT-CT-08` prüft die Abbildungsoperation
      einschließlich Abweisung. Keycloak meldet als Verstoß am Feld `scope` eine Abbildung mit Realm `master` in jeder
      Schreibweise (auch `maſter`), mit keinem oder mehr als einem Realm und mit einem Namen, den `SPEC-220` Nr. 1 c)
      nicht annimmt (leer, Leerraum am Anfang oder Ende, ein einzelnes Surrogat, ein reserviertes Zeichen, `.`, `..`,
      über 255 Codepunkte, eine Vergleichsform, die sich nach Nr. 1 c) (1) als `master` lesen lässt, wie `mästér`,
      `maßter`, `mæster` oder `mas-ter`; Gegenproben `Мастер`, `maßer`), mit derselben Regel wie `readState` und `apply`
      (`KeycloakTarget.realmName`), dazu eine,
      deren `ownershipMarker` fehlt oder `NONE` ist, und eine, die die Standard-Rolle unter
      einem ihrer Namen nennt (Kleinschreibung des Realms ohne Sprache, unter Türkisch und unter Litauisch);
      Vorlegen und Freigeben weisen jede mit `CONNECTOR_CONFIGURATION_INVALID` ab, ohne Verbindung zum Ziel
      (`SPEC-220` Nr. 1 a) bis c), Nr. 6 a)). Das Vorlegen und Freigeben einer Abbildung
      prüft die skalare Korrelationsform gegen den Typsnapshot (SPEC-452 Nr. 2 b)). Der Fehlerfall
      einer bereits wirksamen inkompatiblen Abbildung schützt Anlage und Änderung und belegt den möglichen Entzug.
- [ ] Der Worker verwendet die Connector-Antwort. Ein prüfbarer Ablauf mit steuerbarer Uhr unterscheidet
      sofortige und verzögerte Sichtbarkeit. Für die verzögerte Antwort aus einer Fixture belegt er den Start bei
      Antwort bzw. Timeout oder Verbindungsabbruch und den wachsenden Backoff nach `SPEC-138` Nr. 5.
- [ ] `SPEC-161` trägt mindestens einen bestandenen Fall, dessen `@spec`-Tag die Stelle nennt und der den Default von
      `TARGET_VISIBILITY_WINDOW` prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-api`, `ProvisioningTarget` | ändern | `checkMapping` und `MappingCheck` nach dem öffentlichen Vertrag. |
| Zielkonfiguration und Sollzustandspfad | ändern | Typverträglichkeit der Korrelation bei Vorlegen, Freigeben und bestehender Abbildung (SPEC-452 Nr. 2 b)). |
| `open-iam-provisioning`, `OrderProcessor`, Zustandsübergänge | ändern | Ursprung, Zeitbeginn und Wiederholungen des Sichtbarkeitsfensters. |
| `open-iam-connector-keycloak` und `open-iam-testing` | ändern | Tatsächliche Abbildungsprüfung und Connector-Fähigkeiten mit `TGT-CT-08`; Keycloak weist Realm `master`, einen Realm-Namen außerhalb von `SPEC-220` Nr. 1 c), fehlendes oder `NONE`-Kennzeichen und die Standard-Rolle ab (`SPEC-220` Nr. 1 a) bis c), Nr. 6 a)), je mit Fall für `checkMapping`, Vorlegen und Freigeben. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der produktive Pfad der Zielkonfiguration in `wave-005-iam` ruft die
Abbildungsprüfung auf ([slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) liegen in `done/`), und Keycloak kann
seine Abbildung und Fähigkeit tatsächlich prüfen.

**Rückführungen:**

- `in-progress` → `next`: Der Zielkonfigurationspfad braucht eine eigenständig lieferbare Vorarbeit.
- `in-progress` → `open`: Spezifizierter Startpunkt oder Connector-Fähigkeiten sind nicht verlässlich beobachtbar.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Vertragsfall und Worker-Ablauf sind auf dem Hauptzweig belegt. Der Übergabebeleg für weitere Connectoren, der Ausgang
von CO-008 R-38 und der Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Unterschiedliche Connectoren melden unterschiedliche Sichtbarkeit. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** —
- **Was ging anders als geplant:** —
- **Steering-Loop-Eintrag:** —
- **Beobachtungs-Register:** —
- **Folge-Slices:** —
- **Risiken aus §6:** —

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl:** Ziel-API, Provisionierungs-Worker und Connector-Ausführung haben
getrennte Modulpfade und eine explizite Vertragsgrenze.

**Vorgelagert — offene Beobachtungen sichten:** `slice-141`, `slice-152` und `slice-183` führen die
Abgrenzung der Teilverträge. Offene Beobachtungen zu `TGT-CT` werden vor Beginn geprüft.

**Modus:** GF laut `harness/conventions.md` §Modus-Deklaration pro Sub-Area.
