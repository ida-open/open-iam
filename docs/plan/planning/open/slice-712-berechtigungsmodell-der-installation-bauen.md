# Slice slice-712: Berechtigungsmodell der Installation bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e), j), Boundary (keine Aussperrung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md)
(Fitness Function, Zeile „Autorisierungs-E2E“) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)

**Berührte Spec-Stellen:** `SPEC-384` Nr. 1, Nr. 5, Nr. 6 und Nr. 8 · `SPEC-383` Nr. 1 · `SPEC-041` a) bis i) ·
`SPEC-336` Nr. 4 und Nr. 5 · `SPEC-301` Nr. 3 · `SPEC-352` · `SPEC-446` Nr. 5 · `SPEC-354` · `SPEC-399`
(`POL-E2E-012`, `POL-E2E-013`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Installation hat ein eigenes, freigegebenes Berechtigungsmodell. Es entscheidet über die
Mandantenverwaltung und über seine eigene Änderung. Ohne aktives Modell ist die Mandantenverwaltung verweigert; das
erste Modell und der Weg aus einer Aussperrung brauchen zwei zugelassene Unterschriften, keine Erlaubnis.

**Befund:** `TenantModelPolicy.decideInstallation` und `GrantPolicy.decideInstallation` antworten fest mit `DENY`. Der
Katalog nimmt allein Pakete eines Mandanten an, und `TenantModelPolicy.checkCandidate` weist den Geltungsraum der
Installation mit `ScopeViolation` ab; eine Ablage für Pakete der Installation gibt es nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anlegen, Sperren und Löschen von Mandanten —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) baut den Port und belegt daran
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative (Mandantenverwaltung).
- `principal.principalId` und `principal.principalType` als Quellen des Ausdrucks —
  [slice-308](../done/slice-308-sammlungs-regelausdruecke-anbinden.md) hat sie gebaut,
  [slice-366](../done/slice-366-principal-quellen-im-modellausdruck-belegen.md) belegt sie. Die Abweisung von
  `principal.systemRoles` im Modell der Installation (`SPEC-384` Nr. 8) liegt hier (K5), weil es vorher keinen Weg gibt,
  ein solches Modell zu prüfen.
- Simulation und Berechtigungsabfragen über das Modell —
  [slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md).
- Kein Startweg, der Rechte zuteilt — `SPEC-384` Nr. 7 schließt ihn aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übergabe und Aktivierung:** Der Katalog nimmt Pakete mit `scope` `INSTALLATION` an, speichert, prüft, aktiviert
      und auditiert sie in der Kette der Installation (K1 bis K12).
- [ ] **Entscheidung:** `decideInstallation` wertet das aktive Modell der Installation aus (H1 bis H5).
- [ ] **Szenarien:** `POL-E2E-012` und `POL-E2E-013` laufen für Mandant und Installation in `make e2e-embedded` (X1 bis
      X6).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Anwenderdokumentation nennt das erste Modell der Installation, seine Quellen und den Weg aus einer
      Aussperrung.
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
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt`, `PackageApprovals.kt` | update | Übergabe und Aktivierung im Geltungsraum der Installation; Vergleich der Principals statt der Identitäten |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicy.kt`, `GrantPolicy.kt`, `ModelPackageReader.kt`, `ModelActions.kt` | update | Entscheidung; Prüfung der zugelassenen Quellen und Aktionen. Bestand seit slice-726: Der primäre Konstruktor von `TenantModelPolicy` ist `private` und nimmt die Zeitquelle; `attempt` misst mit ihr, die öffentlichen Konstruktoren bleiben |
| `tools/repo/process-proof/soll.tsv` | update | hält Prüfwerte von `TenantModelPolicy`; Delta vor dem Fortschreiben lesen |
| Schema des Katalogs, DDL und neutrale Schemas der Persistenz | update | `blf_installation_package_receipt` und aktiver Stand der Installation, aus den neutralen Daten erzeugt |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Verwaltungskontext und Modell der Installation eingebunden |
| Tests der drei Module, `blf/testing/blf-testing/` (Vertragsfälle der Policy), `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Fälle je Teststufe |
| `docs/user/`, `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | erstes Modell und Weg aus einer Aussperrung; Matrix und Beschreibung |

**Größe:** etwa 7 Kotlin-Dateien im Hauptcode und zwei Tabellen.

**Zustandsraum:** Geltungsraum (Mandant, Installation) × Stand (keiner, aktiv, überholt, ohne zweite Unterschrift) ×
Principal (ohne Identität; mit Identität aktiv, `PLANNED`, `DISABLED` je Grund, `DELETED`, fälliger Austritt, nicht
vorhanden) × Erlaubnis (ja, nein).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| K1 | gültiges Modell der Installation im Verwaltungskontext | entgegengenommen, eigene `sequence` ab 1, aktivierbar | Unit, Integration | `sequence` mit einem Mandanten geteilt |
| K2 | Paket der Installation im Kontext eines Mandanten und umgekehrt | je `RULE_PACKAGE_SCOPE_MISMATCH` | Unit | `scope` nicht verglichen |
| K3 | fremde `installationId` | `RULE_PACKAGE_SCOPE_MISMATCH` | Unit | Kennung nicht verglichen |
| K4 | Paket der Installation, das kein Modell ist | abgewiesen, nichts gespeichert | Unit | Regelpaket angenommen |
| K5 | Modell mit `permission`, `path`, `target`, `subject.*`, `resource.*`, `principal.systemRoles`, anderer Aktion oder Ressource | je abgewiesen mit Feldpfad | Unit | je Name: Prüfung entfällt |
| K6 | ohne Prüffall, scheiternder Prüffall | `POLICY_MODEL_TESTS_FAILED`; der bisherige Stand bleibt | Unit | Prüffälle allein beim Mandanten gefahren |
| K7 | dieselbe Person: gleicher Principal, gleicher Schlüssel, je allein und zusammen | `RULE_PACKAGE_NOT_APPROVED` | Unit | allein der Schlüssel wird verglichen |
| K8 | zwei gleichzeitige Aktivierungen | genau eine Reihenfolge; der überholte Stand ist `RULE_PACKAGE_SUPERSEDED` | Integration | Sperre des aktiven Stands entfällt |
| K9 | Audit von Übergabe, Aktivierung und Abweisung | je ein Ereignis nach `SPEC-352` in der Kette der Installation, keines in der eines Mandanten; ein beim Laden gescheiterter Stand ergibt `LOADED` mit `REJECTED` | Unit, Integration | Ereignis im Mandanten |
| K10 | Übergabe mit einer Unterschrift, ohne und mit aktivem Modell; mit beiden Unterschriften; Aktivierung | ohne aktives Modell und mit beiden Unterschriften ohne Erlaubnis; sonst verlangt sie `rulepackage.submit` aus dem Modell der Installation; Aktivieren fragt nie | Unit | jede Übergabe fragt die Policy; keine fragt sie |
| K11 | die letzte Übernahme der Freigeberschlüssel der Installation ist gescheitert: Aktivierung sofort, nach einer ungültigen Liste, nach einer gelungenen Übergabe; daneben Laden des aktiven Modells und Aktivierung in einem Mandanten | sofort und nach der ungültigen Liste `RULE_PACKAGE_NOT_APPROVED`, der bisherige Stand bleibt aktiv; nach der gelungenen Übergabe aktiviert; Laden und Mandant unberührt | Unit | Aktivierung in der Installation fragt die Sperre nicht; ungültige Liste hebt sie auf; Sperre gilt auch für Mandanten |
| K12 | eine Übernahme der Installation hält vor dem Schreiben des neuen Stands an, dann beginnt eine Aktivierung in der Installation; danach läuft die Übernahme weiter und (a) scheitert, (b) gelingt und entfernt den Schlüssel einer Unterschrift, den die Liste eines Mandanten weiter nennt, (c) gelingt und nimmt einen Schlüssel wieder auf, der bei der Entgegennahme im Stand war und seither fehlt | (a) `RULE_PACKAGE_NOT_APPROVED`; (b) `RULE_PACKAGE_INTEGRITY_FAILED`; (c) aktiviert | Unit | Reihenfolge von Übernahme und Aktivierung gilt nicht für die Installation; Liste des Mandanten statt der Installation geprüft |
| H1 | kein aktives Modell | jede Aktion `DENY` | Unit, Vertrag | Rückfall auf `ALLOW` |
| H2 | Erlaubnis für `tenant.manage`, `rulepackage.submit`, `policy.model.simulate`, je zutreffend und nicht | `ALLOW` bzw. `DENY` | Unit, Vertrag | Aktion nicht verglichen |
| H3 | Verbot neben Erlaubnis; Auswertung scheitert | `DENY`; `FAILED` | Unit | erste Regel entscheidet |
| H4 | aktives Modell eines Mandanten erlaubt `tenant.manage` | in der Installation ohne Wirkung | Unit | Modell des Mandanten mitgelesen |
| H5 | Entscheidung während einer Aktivierung | der Stand des Aufrufs gilt bis zu seinem Ende | Integration | Stand je Regel neu gelesen |
| X1 | `POL-E2E-012`: früher aktivierter Stand; vor dem aktiven entgegengenommener, erneut übergeben mit späterer Angabe | je `RULE_PACKAGE_SUPERSEDED`, auditiert; Mandant und Installation | E2E | Reihenfolge aus dem Paket |
| X2 | `POL-E2E-012`: eine Unterschrift; zweimal dieselbe Person; je auch als erstes Modell | je `RULE_PACKAGE_NOT_APPROVED`, auditiert; Mandant und Installation, durch einen Principal mit allen Erlaubnissen | E2E | erstes Modell ohne zweite Unterschrift |
| X3 | `POL-E2E-013`: Modell, unter dem niemand etwas darf; Principal ohne Identität und ohne Erlaubnis übergibt und aktiviert einen außerhalb unterschriebenen Stand | aktiv; Audit mit Principal, Ersteller und Freigebendem; Mandant und Installation | E2E | Aktivierung fragt die Policy |
| X4 | `POL-E2E-013`: davor derselbe Versuch mit Identität `DISABLED` je Grund, `PLANNED`, `DELETED` | je `ACCESS_DENIED` ohne Änderung, auditiert | E2E | je Zustand: gilt als „ohne Identität“ |
| X5 | wie X4 mit fälligem Austritt | wie X4 | E2E | allein der Zustand zählt |
| X6 | wie X4 mit nicht vorhandener Identität | wie X4 | E2E | gelöschte Zuordnung gilt als „ohne Identität“ |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-384` Nr. 5 Prüffälle | K6 |
| Nr. 6 a), b) Erlaubnis | K10 |
| Nr. 6 c) keine Aussperrung; Freigabe und Reihenfolge | X3 bis X6; K7, K8, X1, X2 |
| Nr. 7 kein Startweg | H1 |
| Nr. 8 Aktionen, Ressource, ausgeschlossene Quellen | K5, H2 |
| Nr. 8 gehört keinem Mandanten, `scope` | K1, K2, H4 |
| Nr. 8 ohne aktives Modell verweigert | H1 |
| `SPEC-041` d), e): Verschiedenheit, Kennung, `scope` | K7; K2 und K3 |
| `SPEC-041` g), h), i): Ablage, Audit, Audit beim Laden | K1, K4; K9; K9 |
| `SPEC-336` Nr. 4: Unterschrift gegen den übernommenen Stand der Installation, je Aufruf gelesen | K12 |
| `SPEC-336` Nr. 5: nach einem Fehlschlag keine Aktivierung bis zur nächsten gelungenen Übergabe; Laden unberührt | K11, K12 (a) |
| `SPEC-352` Kette der Installation | K9 |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) j) | H1 bis H4, K9 |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary (keine Aussperrung) | X3 |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative (Mandantenverwaltung) | Ausnahme: [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), weil der Port fehlt |
| [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), Fitness Function: `POL-E2E-012`, `POL-E2E-013` | X1, X2; X3 bis X6; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Übergabe und Aktivierung / Entscheidung / Szenarien | K1 bis K12 / H1 bis H5 / X1 bis X6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-366](../done/slice-366-principal-quellen-im-modellausdruck-belegen.md) liegt in `done/`; er belegt die
Quellen, die
[slice-308](../done/slice-308-sammlungs-regelausdruecke-anbinden.md) gebaut hat: Rechte der Installation entstehen
allein aus Bedingungen über Aufrufer und Aufruf.
[slice-743](../done/slice-743-freigabeschluessel-der-installation-uebernehmen.md) liegt in `done/`; er übernimmt
die Freigeberschlüssel der Installation und führt die Sperre nach einem Fehlschlag, die K11 und K12 an der Aktivierung
belegen.
[slice-834](slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md) liegt in `done/`; beide
ändern `RulePackageCatalog.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor der Teil von
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Mandantenverwaltung
beginnt; ohne Modell der Installation ist jede ihrer Aktionen verweigert. Er liegt auch vor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Szenarien verteilt
wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): K1 bis K12 gehen voraus, H und X folgen in einem eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Satz zum Verwaltungskontext fehlt in `SPEC-301` Nr. 3 oder `SPEC-352`; der
  Architect entscheidet.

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

- Was die Policy über die Mandantenverwaltung entscheidet, ist bis
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) nur am Port zu sehen; H2 belegt
  die Entscheidung, nicht die Verwaltung — **Ausgang:** bei der Closure.
- [slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md),
  [slice-597](slice-597-fehlendes-signaturverfahren-als-fehler-melden.md) und
  [slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) nennen dieselben Dateien im Katalog oder
  in der Policy; ist einer beim Start in `in-progress/`, laufen beide nacheinander — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-catalog`,
`blf-policy`, die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` (Festlegung und Szenario standen in der Spezifikation und in keinem
Plan).

Alle berührten Sub-Areas GF.
