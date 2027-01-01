# Slice slice-834: Freigabenachweis im Audit jedes Regelpakets führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Übergabe und Aktivierung von Regelpaketen sind Teil des Katalogs, mit
dessen gemeinsamem Stand die Welle schließt.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)

**Berührte Spec-Stellen:** `SPEC-041` e), g) (2) und (4), h) und i) · `SPEC-123` · `SPEC-442` Nr. 1. Der Slice baut die
Texte und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Audit nennt zu jeder Übergabe und jeder Aktivierung eines Regelpakets Version, Digest und die Principals,
deren Unterschriften gelten, in derselben Form wie beim Berechtigungsmodell. Eine Abweisung nennt Version und Digest des
abgewiesenen Stands.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Prüfung der Unterschriften — sie gilt vor der Aktivierung und bleibt, wie sie ist.
- Frühere Ereignisse — das Audit wird nur fortgeschrieben (`SPEC-123`); für sie bleibt die Entgegennahme der Beleg.
- Das Berechtigungsmodell der Installation —
  [slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md).
- Die Szenarien der Übergabe im E2E —
  [slice-709](slice-709-regelpaket-und-prozess-im-e2e-belegen.md), dort U1 bis U9.
- Spezifikation, ADR und Schema — das Feld `ruleApproval` besteht an Port, Speicher und Kette.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Gelungene Vorgänge:** `RULE_PACKAGE_CHANGE` zu Übergabe und Aktivierung eines Regelpakets trägt `ruleApproval`
      mit `transition`, `version`, `digest` und je Rolle dem Principal und Schlüssel der zuletzt entgegengenommenen
      Unterschrift; `outcome` bleibt `EXECUTED` (FN-1 bis FN-5, FN-9).
- [ ] **Abgewiesene Vorgänge:** Das Ereignis zu einem lesbaren Paket trägt `transition`, `version` und `digest` ohne
      Unterzeichner; zu einer nicht lesbaren Datei fehlt das Feld (FN-6 bis FN-9). Auch ein
      Fehlercode nach bestandener Prüfung steht im Audit, ein Ausfall der Datenhaltung nicht (FN-11).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt` | update | `successEvent` ohne Unterscheidung nach Modell und Paket; `publishRegular` nutzt es mit `ACTIVATED`; `submit` und `activate` geben jeder Abweisung eines lesbaren Stands das Feld mit; `keepTolerated` macht jede `BlfException` außer einer mit `PERSISTENCE_UNAVAILABLE` zur Abweisung, auch ohne vorgemerkte Ereignisse; `PORT_NOT_CONFIGURED` bei fehlendem Modell-Compiler ist ebenso geprüft; KDoc der Klasse |
| `blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/FremderVertragInDerAktivierungTest.kt`, `FreigabenachweisTest.kt` | update | Erwartung nach `SPEC-041` h): `ACTIVATED` mit Version und Digest des angefragten Stands, ohne Unterzeichner; kein Stand eines anderen Vertrags |
| `blf/core/blf-catalog/src/test/` (neue Klasse) | create | FN-1 bis FN-8, FN-10, FN-11 |
| `blf/testing/blf-testing/src/test/` (`AbloesungsWelt.kt`, `RegelpaketAbloesungTest.kt` mit ihren Nachbarn, `ProcessValidationKernelWorld.kt`) | update | FN-9; Folgen der Ereignisse nennen `RECEIVED` bzw. `ACTIVATED`; Helfer, die Ladeabweisungen am Vorhandensein des Felds erkennen, wählen nach `LOADED` |
| `blf/testing/blf-testing/src/test/` (`RegelpaketAbloesungAusnahmenTest.kt` aus slice-829) | update | Der Fall zur abgewiesenen Anlage ohne nicht ladenden Stand erwartet nach FN-11 ein Ereignis; Name und Tag ändern sich mit |
| `referenzanwendung/src/durchstich/` (`MutationRightsPostgresTest.kt`, `ValidierungDurchstichTest.kt`) | read, update wenn nötig | Erwartungen, die am Vorhandensein von `ruleApproval` hängen |
| `tools/repo/process-proof/soll.tsv` | update, wenn nötig | Sollform des Katalogs neu abgeleitet, falls sich Aufrufe ändern |
| `docs/user/regelpakete.md` | update | Erfolg der Übergabe und Aktivierung: `outcome` und `ruleApproval` richtig zugeordnet. slice-829 beschreibt dort offen, dass die Angabe fehlt; dieser Slice berichtigt den Text mit dem Bau |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Port-Aufrufe:** Die Übergabe und die Aktivierung eines Regelpakets lesen die Entgegennahme für das Ereignis in ihrer
Transaktion, wie das Modell.

| Aufrufstelle | Art der Ausnahme | Satz | Ausgang | Fall |
|---|---|---|---|---|
| `successEvent`: `RecordStore.get` der Entgegennahme | `TransactionFailed` `CONFLICT` | `SPEC-441` Nr. 2 e) | Wiederholung, danach genau ein Ereignis | FN-10 |
| ebenda | `TransactionFailed` `UNAVAILABLE` | `SPEC-441` Nr. 2 e) | `PERSISTENCE_UNAVAILABLE`, kein Stand aktiv, kein Ereignis | FN-10 |
| ebenda | jede andere Ausnahme | `SPEC-441` Nr. 2 a) | unverändert weiter, Transaktion ohne Wirkung | FN-10 |

**Zustandsraum:** Vorgang (Übergabe, Aktivierung) mal Ausgang (gelungen, abgewiesen) mal Unterschriften (allein
Ersteller, beide, eine Rolle mehrfach) mal Lesbarkeit der Datei. `A1`, `A2` sind Ersteller, `F1` ist Freigebender, `H`
handelt und unterschreibt nicht.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| FN-1 | `H` übergibt ein Paket, allein `A1` hat unterschrieben | `EXECUTED`, `RECEIVED`, Version, Digest, `author` nennt `A1` mit Schlüssel; `approver` fehlt; `actor` ist `H` | Feld allein beim Modell; Unterzeichner aus `actor` | Unit |
| FN-2 | `H` übergibt ein Paket mit den Unterschriften von `A1` und `F1` | `author` `A1`, `approver` `F1` | Rollen vertauscht; `approver` fehlt | Unit |
| FN-3 | erst FN-1, danach derselbe Stand mit der Unterschrift von `F1` | zweites Ereignis nennt `A1` und `F1`, `sequence` unverändert | allein die Unterschriften der laufenden Übergabe | Unit |
| FN-4 | Stand mit `A1` und `F1`, danach weitere Unterschrift von `A2` als Ersteller; `H` aktiviert | `ACTIVATED` mit `author` `A2`, `approver` `F1`; `objectRef` nennt die `sequence` | erste statt letzte Unterschrift | Unit |
| FN-5 | wie FN-4; `H` weicht von jedem Unterzeichner ab | `actor` ist `H` und steht in keinem der beiden Felder | Unterzeichner aus `actor` | Unit |
| FN-6 | Übergabe eines lesbaren Pakets, abgewiesen a) wegen des Inhalts, b) wegen einer Prozessdefinition, c) wegen der Unterschrift, d) wegen eines abweichenden Digests, e) weil `approvalPolicyVersion` bzw. `signedAt` des Nachweises nicht die Form nach `SPEC-463` Nr. 6 b) hat | `REJECTED` mit `reasonCode`, bei e) `SCHEMA_VALIDATION_FAILED`, `RECEIVED`, Version und Digest der Datei, ohne `author` und `approver`; nichts gespeichert | Feld allein beim Modell; Unterzeichner des Nachweises genannt; e) Formprüfung außerhalb der erfassten Abweisung | Unit |
| FN-7 | Aktivierung abgewiesen: a) kein entgegengenommener Stand, b) fehlende Freigabe, c) überholter Stand, d) aktiver Stand eines anderen Pakets lädt nicht, ohne Ereignis nach i), e) der angefragte Stand besteht die Prüfung beim Laden nicht | `REJECTED`, `ACTIVATED`, Version und Digest des angefragten Stands, ohne Unterzeichner | je Abweisung: Feld fehlt; Stand des anderen Pakets genannt | Unit |
| FN-8 | Übergabe einer nicht lesbaren Datei, je mit und ohne lesbare `packageId`, auch mit ungültigem Nachweis | `REJECTED` wie im Bestand, `ruleApproval` fehlt | Feld mit leeren Angaben | Unit |
| FN-9 | Ablösung eines nicht ladenden Stands 1 durch Stand 2: a) gelingt, b) danach aus einem anderen Grund abgewiesen | a) `LOADED` mit Stand 1, danach `ACTIVATED` mit Stand 2 und dessen Unterzeichnern; b) `LOADED` mit Stand 1 und `REJECTED` mit `ACTIVATED` und Stand 2 | Reihenfolge vertauscht; Stand 1 in beiden Ereignissen | Unit |
| FN-10 | Lesen der Entgegennahme für das Ereignis scheitert, je Zeile der Zuordnung | wie dort | Ereignis ohne Feld statt Abbruch | Unit |
| FN-11 | alle Stände laden, Stand 2 führt eine geänderte Regel; a) kein Zugang zu den Aktivierungsaufträgen, b) Anlage wirft `BlfException` mit einem anderen Code als `PERSISTENCE_UNAVAILABLE`, c) Anlage endet mit `TransactionFailed` `UNAVAILABLE`, in einem zweiten Lauf mit `BlfException` `PERSISTENCE_UNAVAILABLE` | a) und b) genau ein `REJECTED` mit dem Code, `ACTIVATED`, Version und Digest von Stand 2, ohne Unterzeichner; c) `PERSISTENCE_UNAVAILABLE` ohne Ereignis; je bleibt Stand 1 aktiv, kein Auftrag angelegt | a), b) `BlfException` verlässt die Veröffentlichung unverändert; c) Ausfall wird erfasst | Unit |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): das Audit nennt Ersteller und Freigebenden | FN-2, FN-4 |
| `SPEC-041` h): `submit` und `activate` mit `objectRef` und `ruleApproval` | FN-1 bis FN-5 |
| `SPEC-041` h): `author` und `approver` je mit Aussteller, Principal und Schlüssel | FN-1, FN-2 |
| `SPEC-041` h): Abweisung mit `REJECTED` und `reasonCode` | FN-6 bis FN-8 |
| `SPEC-041` g) (2): je Rolle die zuletzt entgegengenommene Unterschrift | FN-4 |
| `SPEC-041` g) (4): kein Ereignis bei `ACCESS_DENIED` | Bestand; E2E: [slice-709](slice-709-regelpaket-und-prozess-im-e2e-belegen.md) U7 und U8 |
| `SPEC-041` e), f): Aktivierung des schon aktiven Stands; ungültige Form der Anfrage an `activate` | kein Ereignis, Bestand |
| `SPEC-041` e): Fehlercode nach bestandener Prüfung | FN-11 |
| `SPEC-041` i): `LOADED` vor `ACTIVATED`, bei späterer Abweisung mit deren Ereignis | FN-9 |
| `SPEC-123`: Ereignis ohne Attributwerte; Speichern und Kette | Bestand: Vektor `approval` der Audit-Ergänzungen in der Integration der Persistenz |
| Berechtigungsmodell unverändert | Bestand: `ModellKatalogTest`, `TenantModelPostgresTest` |
| DoD Gelungene / Abgewiesene Vorgänge | FN-1 bis FN-5, FN-9, FN-10 / FN-6 bis FN-9, FN-11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md) liegt in `done/`
  (erfüllt); beide ändern `RulePackageCatalog.kt`, und FN-9 setzt dessen Ablösung voraus.
- Das unabhängige Planreview ist bestanden ([Nachschau](../../../reviews/2027-01-01-slice-833-834-835-nachschau.md),
  erfüllt).
- Kein anderer laufender Slice ändert `RulePackageCatalog.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-709](slice-709-regelpaket-und-prozess-im-e2e-belegen.md) (U9 liest `author`),
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md),
[slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md) und
[slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md) beginnen; die drei letzten ändern
`RulePackageCatalog.kt`. Er liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`), weil sich Ereignisse nicht nachtragen lassen.
Neben [slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md),
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) und
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) kann er laufen; er teilt mit
ihnen keine Hauptdatei.

**Rückführungen:**

- `in-progress` → `next`: Der Bau verlangt Hauptcode außerhalb von `RulePackageCatalog.kt`.
- `in-progress` → `open`: Eine Abweisung lässt sich weder der lesbaren noch der nicht lesbaren Datei zuordnen; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Fälle außerhalb der genannten Klassen erkennen eine Ladeabweisung am Vorhandensein von `ruleApproval` und zählen nach
  dem Bau mehr Ereignisse. `make test` und die E2E-Läufe zeigen sie. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-catalog`, Tests im Testkit und eine Seite der Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig sind
`BEO-ALL/genehmigung-ohne-pruefbaren-nachweis` und `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht`. Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
