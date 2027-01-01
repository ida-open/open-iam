# Slice slice-750: Zugriffsschranke und Datensätze der Zugriffe bauen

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
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) c) und e) bis g) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) ·
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 1, Nr. 2 und Nr. 3 (Lesung)

**Berührte Spec-Stellen:** `SPEC-424` Nr. 1 b) bis g), Nr. 2, Nr. 3, Nr. 4 a) und Nr. 7 · `SPEC-402` Nr. 7 a), b) und f)
· `SPEC-366` Nr. 1 a) · `SPEC-461` Nr. 3 d) · `SPEC-443` · `SPEC-057` (`SEC-53` (h) und (l)) · `SPEC-314` Nr. 4 a) und
b) · `SPEC-123` c) und e) · `SPEC-401` Nr. 3 e) · `ARC-004` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`, Angriff A2): Eine Person entzieht einen vorgemerkten Zugriff, der das
Anlegen einer Beziehung verhindert; danach legt ein Prozess aus dem Ereignis einer anderen die Beziehung für sie an,
ohne dass sie als Urheberin zählt.

**Ziel:** Nennt ein wirksames Angebot eine Beziehungsart, prüft die Zugriffsschranke jedes direkte Anlegen, auf jedem
Weg. Zu jedem so entstandenen Zugriff gibt es einen Datensatz; er endet mit der Beziehung oder mit `revoke`.

**Herkunft:** Teil B aus dem [Planreview](../../../reviews/2026-12-24-slice-561-plan-review.md) zu
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md).

**Ist, geprüft am Code von `main` am 2026-12-25:** `open-iam-access` hat die Tabelle `iam_access_grant`, die Zielzähler
und den Einzelschreiber `RecordAccessGrants`. Er beendet Datensätze allein beim Löschen eines Objekts. Das Modul hat
keinen `MutationGuard`, kein Hauptcode liest Angebote, und `AccessGrantPort` hat nur ein Double mit den Szenarien
`GRT-SC-01` bis `GRT-SC-06`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Vorschlagen, Freigeben oder Löschen eines Angebots, keine Anfragen, kein Vormerken, Beginn, Verlängern oder
  Ablauf und keine Vereinigung in `Offers` bei `APPLIED` —
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md). Hier legen die Fälle Angebote
  und vorgemerkte Zugriffe als Fixture an.
- Keine Verantwortlichen des Zielobjekts (`SPEC-424` Nr. 5) — slice-508 trägt `SPEC-424` im Übrigen; die Prüfung nach
  Nr. 5 a) liest dieselbe Angebotslage und kommt dort zum Wächter hinzu.
- Kein Vertrag `AccessGate` für Anfragen und Kampagnen — er entsteht mit seinen Aufrufern in slice-508 und
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- Kein `LEFT` und kein Löschen der Identität —
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) und
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
- Keine Änderung an `stands` und an `Offers` —
  [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  baut beides vorher. `REJECT` erhält hier das Feld `event` (`SPEC-366` Nr. 1 a)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Zugriffsschranke:** Ein `MutationGuard` in `open-iam-access` prüft nach `SPEC-424` Nr. 2 in der Reihenfolge a)
      bis e) und nennt in `stands` die Angebotslage der verlangten Art, die Angebotsfelder, die Art der Identität und
      die Kantenmenge der Quelle, auch bei einer schon bestehenden Beziehung.
- [ ] **Datensätze:** Der Einzelschreiber führt `DIRECT` und `REVOKED`; `AccessGrantPort.revoke` hat eine Umsetzung.
      Jeder Weg vereinigt sein `CauseSet` in die Kantenmenge der Quelle. Vorgemerkte Zugriffe zählen für `max`.
- [ ] **Nachweis:** `GRT-SC-01` bis `GRT-SC-05` laufen gegen die Umsetzung; `SEC-53` (h) läuft in beiden Richtungen mit
      `revoke` und `SEC-53` (l) in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review zusätzlich einmal
      `make e2e-embedded`.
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
| `iam/application/open-iam-access/src/main/` (Zugriffsschranke) | neu | `MutationGuard` mit `stands` und `check`, Lesen der wirksamen Angebote |
| `iam/application/open-iam-access/src/main/` (`AccessMutationParticipant.kt`, Paket `grant`) | update | `DIRECT` und `REVOKED`, vorgemerkte Zugriffe für `max`, Zielzähler, Audit und Ereignisse |
| `iam/application/open-iam-access/src/main/` (Umsetzung von `AccessGrantPort`) | neu | `revoke` |
| `iam/application/open-iam-access/src/main/` (`AccessInitializationPorts.kt`) | update | `access_offer` registriert verlangt Wächter und Teilnehmer |
| `iam/application/open-iam-access/src/test/` | neu, update | Einheitsfälle, Vertragslauf |
| `iam/testing/open-iam-testing/src/main/` (`AccessGrantContract.kt`) | update | Teil-Vermerke nach dem Lauf an der Umsetzung |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Fall der Gleichzeitigkeit |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | update | Wächter und Port binden |
| `referenzanwendung/src/durchstich/` | neu | `SEC-53` (h) in beiden Richtungen, `SEC-53` (l) |
| `blf/ports/blf-api` (`Mutation.kt`), `tools/repo/ports/signaturstand.txt` | update | `MutationVerdict.Reject` mit optionalem `event`: Aktion, `objectRef`, `governance` |
| `blf/core/blf-engine` (`ObjectMutationHooks.kt`, `ObjectTransactions.kt`, `ObjectComponent.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`) | update | `event` in zulässiger Form an Stelle der Angaben des Commands, sonst das Ereignis des Commands; Handelnder, Korrelation, Paket und `reasonCode` wie sonst |
| `docs/user/zugriffe-verwalten.md` | update | Abgleich mit dem gebauten Verhalten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Zustandsraum:** Angebot der Art (keines, vorgelegt, wirksam, gelöscht) × Felder (`approvalRequired`, `identityKinds`,
`maxAccessDays`) × Handelnde (fremd, eigene Person, durch Prozess mit Urheber U oder X) × Zugriff (keiner, vorgemerkt,
bestehend mit und ohne Datensatz) × Quelle der Beziehung (Identität, Zielobjekt) × Weg.

**Matrix.** U ist die Person der Identität I, V löst den Prozess aus, X ist unbeteiligt.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | Angebot ohne `approvalRequired`; Principal legt für sich, für eine verantwortete Dienstidentität und für eine in derselben Änderung angelegte an | je `FOUR_EYES_VIOLATION` | Unit | Prüfung allein bei `approvalRequired`; verantwortete Identität fehlt |
| S2 | Prozess aus Vs Ereignis legt für U an; U steht allein in a) `Offers`, b) je einem der drei Angebotsfelder, c) der Art der Identität, d) der Kantenmenge der Quelle; Gegenprobe mit X | a) bis d) `OWN_ADVANTAGE_REJECTED`; mit X angelegt | Unit | je Stand: `stands` nennt ihn nicht |
| S3 | `approvalRequired`; Art der Identität nicht in `identityKinds`; `maxAccessDays` gesetzt; Zugriff besteht; Zugriff vorgemerkt | `ACCESS_APPROVAL_REQUIRED`; `IDENTITY_KIND_NOT_ALLOWED`; `ASSIGNMENT_DURATION_EXCEEDED`; je `ASSIGNMENT_ALREADY_EXISTS` | Unit | je Prüfung entfällt |
| S4 | je zwei benachbarte Gründe a) bis e) zugleich | der frühere Code | Unit | Reihenfolge vertauscht |
| S5 | kein Angebot; allein vorgelegtes `CREATE`; gelöschtes Angebot ohne und mit vorgemerktem Zugriff | angelegt; angelegt; angelegt; `ASSIGNMENT_ALREADY_EXISTS` | Unit | vorgelegtes Angebot gilt; Vormerkung zählt nur mit Angebot |
| S6 | Relationsport, Anlage und Änderung eines Objekts mit Beziehungen, `CREATE_RELATION`, `REPLACE_RELATION`, Massenanlage | je Weg `ACCESS_APPROVAL_REQUIRED`, nichts geändert | Unit | Wächter je Weg nicht gerufen |
| S7 | `CREATE_RELATION` für eine bestehende Beziehung, U in `Offers` der Art; kein Angebot besteht | `NO_EFFECT`; die Kantenmenge enthält U | Unit | `stands` nur bei Änderung oder nur bei wirksamem Angebot |
| S8 | Abweisung am Relationsport, bei der Anlage eines Objekts und bei `CREATE_RELATION` eines Prozesses; Identität als Quelle und als Ziel | genau ein `ACCESS_GRANT_CHANGE` mit `REJECTED`, `objectRef` `OBJECT` mit `typeId` `identity` und der Identität, ohne `version`; `governance` mit `CREATE`, `identityId`, `targetId`, `offerId`, ohne `grantId`; kein Ereignis des Commands; beim Prozess `actor` und Paket der Instanz | Unit | Ereignis des Commands statt des Wächters; `ACCESS_GRANT` mit leerer Kennung; stets die Quelle genannt |
| S9 | `access_offer` registriert, Wächter bzw. Teilnehmer fehlt | `PORT_NOT_CONFIGURED` | Unit | Prüfung entfällt |
| S10 | eine Änderung mit zwei abgewiesenen Beziehungen; in derselben Änderung angelegte Identität; gelöschtes Angebot mit vorgemerktem Zugriff | ein Ereignis mit der ersten; deren vergebene Kennung; `offerId` fehlt | Unit | je Beziehung ein Ereignis; letzte statt erste |
| S11 | ein Wächter weist ab a) ohne `event`, b) mit einer anderen Aktion, c) mit einem Text als `id`, d) mit einem Text als `targetId`, e) mit `before` in `governance` | je Code des Wächters und genau ein Ereignis der Aktion des Commands; kein Text des Wächters darin | Unit | `event` als Pflicht behandelt; `event` ungeprüft übernommen |
| D1 | direktes Anlegen unter wirksamem Angebot, Identität als Quelle und Zielobjekt als Quelle | ein Datensatz `DIRECT`, `ACTIVE`, `validFrom` gleich `now`, `version` 1; Urheber in der Kantenmenge der Quelle | Unit | Weg vereinigt nicht; vereinigt bei der Identität statt der Quelle |
| D2 | Entfernen der letzten von zwei Instanzen, der ersten; Zugriff ohne Datensatz | `ENDED` mit `REVOKED` und `version` plus 1; unverändert; kein Datensatz | Unit | Ende schon bei der ersten Instanz; Weg vereinigt nicht |
| D3 | `max` 1, ein vorgemerkter Zugriff derselben Quelle auf ein anderes Ziel, mit und ohne Angebot | `RELATION_INVALID` | Unit | vorgemerkte zählen nicht |
| D4 | zwei Transaktionen legen denselben Zugriff gleichzeitig an | eine Beziehung, ein nicht beendeter Datensatz; Zielzähler und `assignmentRevision` je einmal erhöht | Integration (PostgreSQL) | Zähler nicht erhöht; Eindeutigkeit fehlt |
| R1 | `revoke` an vorgemerktem und bestehendem Zugriff; Wiederholung mit derselben `commandId` | `ENDED` mit `REVOKED`, bestehende Beziehung entfernt, Urheber in der Kantenmenge der Quelle; zweites Mal ohne Wirkung | Unit, Vertrag | Weg vereinigt nicht; vorgemerkter ausgelassen |
| R2 | `revoke` ohne `relation.delete`; andere Version; beendet, unbekannt, fremder Mandant; zum eigenen Vorteil | `ACCESS_DENIED`; `OBJECT_VERSION_CONFLICT`; `ACCESS_NOT_GRANTED`; Abweisung nach `SPEC-386`; nichts geändert | Unit, Vertrag | je Prüfung entfällt |
| R3 | `revoke` unter einer danach verletzten Validierung | Beziehung entfernt, kein `VALIDATION_RULE_REJECTED` | Unit | `APPLY` statt `NONE` |
| E1 | `SEC-53` (h), Identität als Quelle: U entzieht den eigenen vorgemerkten Zugriff, ein Prozess aus Vs Ereignis legt die Beziehung für U an | `OWN_ADVANTAGE_REJECTED` | E2E (`make e2e-embedded`) | `revoke` vereinigt nicht |
| E2 | `SEC-53` (h), Zielobjekt als Quelle: U entzieht den vorgemerkten Zugriff einer anderen Identität | `OWN_ADVANTAGE_REJECTED` | E2E (`make e2e-embedded`) | vereinigt in die Kantenmenge der Identität statt der Quelle |
| E3 | `SEC-53` (l): Restore, dessen Löschprotokoll ein Angebot zu R löscht; danach legt ein Prozess aus Vs Ereignis R für U an | `FAILED` mit `CAUSES_MISSING` | E2E (`make e2e-embedded`) | Anwenden vereinigt nicht in die Angebotslage; `stands` nennt sie nicht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-424` Nr. 1 b), c), f) | D1, D2, D4; `REQUEST` und `setters`: Ausnahme, slice-508 |
| `SPEC-424` Nr. 1 d) | D2 |
| `SPEC-424` Nr. 1 e): Wächter und Teilnehmer, `PORT_NOT_CONFIGURED` | S9; `AccessGate`: Ausnahme, slice-508 und slice-509 |
| `SPEC-424` Nr. 1 g): (2) und `revoke` aus (3) | D1, D2, R1; übrige Wege: Ausnahme, slice-508, slice-509, slice-623, slice-460 |
| `SPEC-424` Nr. 2 a) bis e), Reihenfolge | S1 bis S4 |
| `SPEC-424` Nr. 2: jeder Weg; Startdaten und Lauf | S6; Quellenlauf: Ausnahme, slice-510 legt über denselben Weg an |
| `SPEC-424` Nr. 2: Angebotslage auch ohne Angebot | S5, S7 |
| `SPEC-424` Nr. 2: Audit der Abweisung; `SPEC-314` Nr. 4 a) | S8, S10 |
| `SPEC-366` Nr. 1 a), `event` und seine zulässige Form; `SPEC-401` Nr. 3 e) | S8, S11 |
| `SPEC-424` Nr. 3 | D3, D4; Freigabe eines Angebots neben dem Anlegen: Ausnahme, slice-508 |
| `SPEC-424` Nr. 4 a), `SPEC-443` | R1, R2 |
| `SPEC-424` Nr. 7: Ereignisse gemeinsam mit der Änderung | D1, D2, R1 |
| `SPEC-402` Nr. 7 f), Zugriffsschranke | S2, S7 |
| `SPEC-461` Nr. 3 d) | R3 |
| `SEC-53` (h) | E1, E2; Verlängerung: Ausnahme, slice-508; `TARGET_DELETED`: Bestand |
| `SEC-53` (l) | E3; Stand der Angebotslage: [slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) A1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Sätze zum Ereignis einer Abweisung in `SPEC-424` Nr. 2 und `SPEC-366` Nr. 1 a)
stehen auf `main`.

**Start** (`next` → `in-progress`):
[slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md),
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) und
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) (Entzug ohne Validierung, R3) liegen in `done/`.
[slice-831](slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md) liegt in `done/`:
Der Entzug gelingt auch, wenn ein aktives Regelpaket nicht lädt. Auch
[slice-832](../in-progress/slice-832-gespeicherte-form-am-waechter-des-objektports.md) liegt in `done/`; erst danach trägt ein
weiterer Wächter am Objektport nie Klartext. Das
Planreview liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) beginnt
danach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Schranke und `revoke` gehen nicht in einem Review durch;
  `AccessGrantPort` mit `SEC-53` (h) wird ein eigener Slice.
- `in-progress` → `open` (blockiert): Ein Weg legt eine Beziehung an, ohne den Wächter zu rufen, und kein Satz sagt, ob
  er geprüft wird; der Architect entscheidet.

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

- **Fremder Wächter mit zulässigem `event`:** Er bleibt unerkannt und ersetzt das Ereignis des Commands. Er bringt
  allein Kennungen ein (akzeptierte Grenze). — **Ausgang:** bei der Closure.
- **Angebote nur als Fixture:** Bis slice-508 legt kein produktiver Weg ein Angebot an; die Schranke ist allein an
  gestellten Angeboten belegt. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-access`, das
Testkit der IAM-Ports, die Fälle der Persistenz, die Referenzkomposition und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (festgelegtes
Verhalten ohne Slice).

Alle berührten Sub-Areas GF.
