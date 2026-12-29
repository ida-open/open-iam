# Slice slice-561: Angebotslage und Stände der Wächter bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3 (Stand und Ersatzmenge), Nr.
4 (Lesung) und Nr. 8.

**Berührte Spec-Stellen:** `SPEC-366` Nr. 1 a) · `SPEC-402` Nr. 7 a), d), f), h), i) und Nr. 8 · `SPEC-440` Nr. 5 i)
und j) · `SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-401` Nr. 1, 2 und Nr. 4 d) · `SPEC-461` Nr. 3 ·
`SPEC-356` Nr. 7 · `SPEC-057` (`SEC-53` (q) ohne die Policy; Kern für (j) und (k)) · `ARC-004`.

**Verantwortlich:** Codex (slice-561)

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Konsequenzen: „danach der
Bau“), festgelegt in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md)
§3, Zeile F01b.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Ein Prozessbefehl prüft Bedingungen außerhalb der Stände, die
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) bauen: vorgemerkte
Zugriffe, das Angebot
einer Art, die Verknüpfung einer Identität mit einer Quelle und die Bedingungen der Policy. Ändert eine Person eine
dieser Grundlagen zu ihren Gunsten, prüft die Instanz ihre Wirkung ohne deren Urheber (Angriffe A1 bis A3 und (i) in
`SEC-53`). Dieser Slice schließt A1 am Prozessbefehl; A2 trägt
[slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md), A3
[slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), (i)
  die Frage an die Policy in
`wave-005-iam`.

**Ziel:** Ein Prozessbefehl kennt vor der Prüfung seiner Wächter alle Urheber der Stände, die er prüft. Schreibt er
ein Attribut einer Identität, zählt deren Verknüpfungslage `Link`; der Stand `Offers { relationTypeId }` besteht in
Port und beiden Persistenzadaptern. Die beiden Einzelschreiber, der Stand `Link` und die Architekturregeln
`ARCH-NEG-41` und `ARCH-NEG-42` stehen aus slice-315.

- `Offers` mit `unite`, `read` und der Ersatzmenge `OPERATION` (`SPEC-402` Nr. 7 h) (4)).
- Ein `MutationGuard` nennt mit `stands` die Stände, die seine Prüfung liest. `change` sagt ihm auch, was der Befehl
  verlangt und was gleich bleibt. Der Prozessbefehl vereinigt ihre Mengen, bevor er den ersten Wächter mit `check`
  ruft, und liest sie nach dem letzten erneut. Der Wächter der Identitäten nennt `Link`.
- Die Mengen der Validierungen stehen ebenfalls vor dem ersten `check` fest.

**Schnitt vom 2026-12-25** nach dem [Planreview](../../../reviews/2026-12-24-slice-561-plan-review.md): Zugriffsschranke
und Datensätze der Zugriffe gehen an
  [slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md),
  die
Policy-Bedingung an `wave-005-iam`, die übrigen Wege an die Slices unten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die beiden einzigen Fachschreiber mit dem tatsächlichen W4-Archivaufruf, der `Link`-Stand in beiden
  Persistenzadaptern und die Architekturprüfung samt all ihren Sensorbeispielen und Grenzen — Gegenstand von
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Dieser Slice übernimmt den
  vorhandenen
  Schreiberbestand und ändert ihn nicht.
- Der Träger `StandCauseStore`, die Pflichtangabe `causes` an `ObjectStore` und `RelationStore` — Gegenstand von
  [slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); die Lesungen eines
  Schritts — Gegenstand
  von
  [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md). Dieser Slice setzt
  beide voraus (§4).
- Das Anwenden des Löschprotokolls an einem Angebot
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b)) —
  [slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md),
  weil es `replayDeletion` aus
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) voraussetzt.
- Die Bestätigung von `unknown` in `Offers` und `Link` —
  [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) (Speicher) und
  [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).
- Die Zugriffsschranke, `DIRECT`, `REVOKED` und `revoke` am Schreiber der Zugriffsdatensätze mit `SEC-53` (h) —
  [slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md)
  in `wave-005-iam`, vor slice-508:
  `open-iam-access` hat noch keinen `MutationGuard`.
- Vormerken, Beginn, Verlängerung und Ablauf eines Zugriffs, die Vereinigung in `Offers` bei `APPLIED`, die
  Einrichtung von `Offers` je genannter Art und `SEC-53` (j) —
  [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
  das Angebote und Anfragen baut.
- Die übrigen Wege der Zugriffsdatensätze: Rezertifizierung in slice-509, `LEFT` in slice-623, Löschen der Identität
  in slice-460.
- Die Frage an die Policy bei einem geschützten Merkmal mit `SEC-53` (i) und dem Anteil der Policy an `SEC-53` (q) —
  `wave-005-iam` (Roadmap): Kein Modul schützt heute ein Merkmal.
- `Link` bei einem Relationsbefehl, dessen Quelle eine Identität ist — slice-563, mit der Schutzlage: Allein der Schutz
  des Korrelationsmerkmals braucht diese Lesung. Dieser Slice hält dafür `mutations.lock` auch am Relationsbefehl vor
  jeder Lesung eines Objekts: slice-563 nennt dort in `MutationTargets` den Quelltyp aus der Deklaration der
  Relationsart, nicht den gelesenen Typ.
- `SEC-43`, `SEC-77` und die Fälle zu `SPEC-408` Nr. 6 — die Slices, die diese Freigaben bauen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Angebotslage: `Offers` in `StandCauseStore` und beiden Adaptern (§3, Zellen O1 bis O6). Der Teil-Vermerk von
      `PERS-CT-29` nennt danach allein `Protection` (slice-563) und die Bestätigung (slice-562).
- [x] Stände der Wächter: Ein Prozessbefehl kennt vor dem ersten `check` die Urheber der Stände, die ein Wächter
      nennt, und derer, die seine Validierungen lesen; der Wächter der Identitäten nennt `Link` (§3, Zellen L1 bis
      L15, `SEC-53` (q) ohne die Policy).
- [x] Befehlsmenge: Die in der Basiskomposition gebundenen Befehlsarten liegen in der Menge nach `SPEC-401` Nr. 1
      (§3, Zelle B1).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) und [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 stehen |
| `blf/ports/blf-api` (`StandCauseStore.kt`) | update | `StandKey.Offers` |
| `blf/ports/blf-api` (`Mutation.kt`) | update | `MutationGuard.stands` ohne Voreinstellung, `fun interface` entfällt; `MutationChange` nennt die verlangten Attribute je Objekt und die verlangten Relationen, Anlegen und Entfernen getrennt |
| `tools/repo/ports/signaturstand.txt` | update | mit `make port-signaturen-schreiben` |
| `blf/core/blf-engine` (`ObjectMutationHooks.kt`) | update | Stände aller Wächter vor dem ersten `check`; `RelationPlan.mutation` nimmt die verlangten Relationen auf |
| `blf/core/blf-engine` (`ObjectProcessObjectCommands.kt`) | update | verlangte Attribute aus dem Befehl; Validierungen lesen, Stände vereinigen, Handelnde neu bestimmen, Wächter, zweite Lesung; Ergebnis der Validierungen an seiner bisherigen Stelle; auch bei `NO_EFFECT` |
| `blf/core/blf-engine` (`ObjectProcessRelationCommands.kt`) | update | dieselbe Folge; verlangte Relationen aus dem Befehl, nicht aus dem Plan, damit auch das Entfernen einer fehlenden Relation genannt ist |
| `blf/core/blf-engine` (`ObjectValidations.kt`) | update | `when` über `StandKey`; `read` hält auch `PSEUDONYMIZATION_UNAVAILABLE`, einen anderen fachlichen Fehler beim Lesen der Sichten und `PORT_NOT_CONFIGURED` ohne Bindung fest, samt der bis dahin gelesenen Stände. Nach den Wächtern meldet der Befehl `PSEUDONYMIZATION_UNAVAILABLE` und `PORT_NOT_CONFIGURED` vor der Prüfung auf eigene Vorteile, die übrigen danach (`SPEC-401` Nr. 4 d)). `PERSISTENCE_UNAVAILABLE` und `TransactionFailed` enden weiter sofort. |
| `postgresql-base.yaml` in `blf-persistence-postgresql` | update | siehe „Spalten“ unter der Tabelle |
| DDL-Stände der Persistenz | erzeugt | `make integration-ddl-schreiben-blf-persistence-postgresql` |
| `JdbcStandCauses.kt`, `MemoryStandCauseStore.kt` | update | Schlüssel und Ersatzmenge von `Offers` |
| `StandCauseStoreContract.kt` und seine Probe | update | Zellen O1 bis O5, Teil-Vermerk |
| `iam/application/open-iam-identity` (`IdentityMutationGuard.kt`) | update | nennt `Link` jeder bestehenden Identität, für die `change` ein verlangtes Attribut nennt, auch ohne Verknüpfung und bei gleichem Wert; bei der Anlage keinen |
| Testumsetzungen von `MutationGuard` in `blf-engine`, `blf-testing`, `referenzanwendung` | update | ausdrückliche leere Liste |
| Testquellen der Module, `referenzanwendung/src/durchstich/` | neu | Zellen aus der Matrix |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Läufe |
| `ProcessCommandChecks.kt`, `ObjectMutationHooks.kt` | update | Beide Prozesspfade teilen sich das Vereinigen der Lesemengen und die erneute Prüfung |
| `ProcessGuardTest.kt`, `ProcessValidationFixture.kt`, `ObjectValidationFixture.kt`, `TestGuard.kt` | update oder neu | L4 bis L6, L10, L12 bis L15 |
| `PostgresStores.kt` | update | L9: Im Rechtesnapshot liest `get` die vorhandene gesperrte Zeile mit `FOR SHARE` |
| `GuardStandPostgresTest.kt`, `MutationRightsFixture.kt`, `MutationRightsModel.kt`, `BoundUpdateCommand.kt` | update oder neu | L1 bis L3 im Prozess, L8 und L9 am gebundenen Handler |
| `Basiskomposition.kt`, `BasiskompositionTest.kt` | update | B1 und interne Bindung des Handlers für die Wahl des Isolationsgrads |

Ergänzung nach dem Abgleich: In den Testquellen nennen auch die Doppel der Provisionierung und der Engine den
neuen Schlüssel, die Probe der Prozesspseudonyme setzt den Pflichtvertrag um. Die Prüfung umfasst die Doppel und die
Kommandofälle. O3 und O6 belegen Mandantentrennung und Sperre, L5 und L12 bis L15 die Randformen. Die eigentliche
Änderung bleibt getrennt von den verlangten Eingaben. Die Portzusage deckt die Bindung an fremde Wächter ab, die der
Code nicht überprüfen kann (§6).

**Spalten:** In `blf_stand_cause` werden `object_id` und `object_type_id` optional; bei `Offers` sind beide leer, ohne
Ersatzwert. `removeObject` trifft solche Zeilen nicht, `eraseTenant` schon. Entwicklungsdatenbanken werden neu
angelegt.

**Matrix.** U ist die Person der Identität I, V löst den Prozess aus, X ist unbeteiligt.

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| O1 | `unite` zu zwei Arten R und R2 mit verschiedenen Urhebern | je Art genau ihre Menge | Vertrag, beide Adapter | Schlüssel ohne `relationTypeId` |
| O2 | Lesen ohne Träger, Mandant mit und ohne Einrichtung | `OPERATION` ohne Handelnde | Vertrag, beide Adapter | Ersatzmenge `unknown` |
| O3 | dieselbe Art in zwei Mandanten; `eraseTenant` in einem | Mengen getrennt; der andere bleibt | Vertrag, beide Adapter | Abfrage ohne Mandant |
| O4 | zwei `unite` nacheinander, eines mit `unknown`; danach Abbruch eines dritten | beide Mengen vereinigt, `unknown` bleibt, der dritte fehlt | Vertrag, beide Adapter | `unite` ersetzt |
| O5 | Löschen eines Objekts, dessen Typ wie die Art heißt | `Offers` bleibt | Vertrag, beide Adapter | Löschen nach Typnamen |
| O6 | zwei Transaktionen vereinigen gleichzeitig in dieselbe Art ohne Träger | beide Urheber stehen | Integration | Sperre des Schlüssels entfernt |
| L1 | U steht in `Link` von I; Prozess aus Vs Ereignis setzt ein Attribut von I, aus dem ein Recht folgt | `FAILED`, `OWN_ADVANTAGE_REJECTED`, Wert unverändert | E2E | Wächter nennt `Link` nicht |
| L2 | wie L1, in `Link` steht X | Wert geschrieben | E2E | — (Gegenprobe) |
| L3 | Vermerk `UNLINKED` aus der Ablage angewandt, danach derselbe Prozess | `FAILED`, `CAUSES_MISSING` | E2E | Engine übergeht Stände der Wächter |
| L4 | je am Objekt- und am Relationsbefehl: zwei Wächter nennen je einen Stand, in einer Menge steht X, in der anderen U; ein dritter weist ab, wenn U handelt; mit und ohne Änderung | jeder Wächter erhält V, X und U; Code des dritten, kein Schreiben | Unit | `check` vor der Lesung der Stände; nur der erste Wächter zählt; Lesung nur bei Änderung |
| L5 | Befehl setzt zwei Attribute; Werte gleichen den gespeicherten (`NO_EFFECT`) | Urheber aus `Link` in beiden Positionen | Unit | Lesung nur bei Änderung |
| L6 | Wächter weist ab, alle Mengen ohne `unknown` | sein Code, kein Schreiben | Unit | Stände ersetzen die Abweisung |
| L7 | Identität ohne Verknüpfung und ohne Träger, von U angelegt | `Link` genannt, Menge von `$id` der Identität, U zählt | Unit | leere Verknüpfungslage nicht genannt |
| L8 | `READ COMMITTED`: Eine Transaktion hält den Quellstand, entfernt die Verknüpfung und vereinigt U; der Prozess wartet; dann Commit | `OWN_ADVANTAGE_REJECTED` | E2E | `Link` vor der Sperre gelesen |
| L9 | wie L8 unter `REPEATABLE READ`, Quellstand fortgeschrieben | Konflikt ohne Wirkung; im neuen Versuch `OWN_ADVANTAGE_REJECTED` | E2E | Lesung ohne Sperre des Quellstands |
| L10 | am Objektbefehl und an `CREATE_RELATION`: zwischen der ersten Lesung und dem letzten `check` kommt in eine genannte Menge a) U, b) allein `unknown` | je `CONFLICT` ohne Wirkung; in der Wiederholung a) Code des dritten Wächters, b) `CAUSES_MISSING` | Unit | ohne zweite Lesung; zweite Lesung vergleicht `unknown` nicht |
| L11 | Anlage einer Identität | Wächter nennt keine Verknüpfungslage | Unit | Verknüpfungslage auch bei der Anlage |
| L12 | `CREATE_RELATION` für eine bestehende Beziehung; `DELETE_RELATION` für eine fehlende; ein Wächter nennt den Stand der verlangten Art, darin steht U | `NO_EFFECT`; die Kantenmenge enthält U | Unit | `stands` erhält allein die Änderungen |
| L13 | `UPDATE_OBJECT` mit einem gleich bleibenden neben einem geänderten Attribut; ein Wächter nennt allein den Stand des gleich bleibenden, darin steht U | beide geschriebenen Positionen enthalten U; ein ungenanntes drittes Attribut nennt `change` nicht als verlangt | Unit | `stands` erhält allein die Änderungen; alle Attribute als verlangt genannt |
| L14 | je am Objekt- und am Relationsbefehl: U steht allein in der Menge eines Stands, den eine Validierung liest; ein Wächter weist ab, wenn U handelt; die Validierung ist a) erfüllt, b) verletzt, c) endet mit `PSEUDONYMIZATION_UNAVAILABLE` beim Lesen eines Ziels, d) endet mit einem anderen Fehler der Auswertung | Code des Wächters in a) bis d); ohne diesen Wächter in b) `VALIDATION_RULE_REJECTED`, in c) `PSEUDONYMIZATION_UNAVAILABLE`, auch wenn der Befehl zugleich zum eigenen Vorteil wäre, in d) der Fehler der Auswertung | Unit | Mengen der Validierungen erst nach den Wächtern; Validierung meldet vor den Wächtern; `PSEUDONYMIZATION_UNAVAILABLE` endet beim Lesen |
| L15 | `DELETE_RELATION` für eine bestehende Beziehung ohne Vorteil; `unknown` steht allein in der Menge eines Stands, den a) ein Wächter, b) eine Validierung nennt; Gegenprobe `CREATE_RELATION` | a) und b) Beziehung entfernt, die Kantenmenge trägt `unknown`; Gegenprobe `CAUSES_MISSING` | Unit | `unknown` aus genannten Ständen weist jeden Befehl ab; `unknown` nicht weitergegeben |
| B1 | alle gebundenen Befehlsarten der Basiskomposition | Teilmenge von `SPEC-401` Nr. 1 | Unit | Handler für eine Anfrage auf einen Zugriff angemeldet |

L1, L2, L8 und L9 vereinigen U bzw. X über `StandCauseStore.unite`: Der Aufruf `source.unlink` entsteht in slice-460,
das `SEC-53` (k) damit führt. L8 und L9 warten auf die Sperre in der Datenbank, nicht auf eine Zeit.
L9 ruft den Handler der Basiskomposition in einer Transaktion von `PostgresUnitOfWork.rightsSnapshot`, weil die
Prozesse selbst unter `READ COMMITTED` laufen. Beide Fälle beobachten den wartenden Backend-Prozess mit
`pg_blocking_pids`. Die Schlüsselsperre der Datensätze ordnet die Zugriffe auf die Quellrevision. Bei der Lesung
unter `REPEATABLE READ` macht `FOR SHARE` eine inzwischen fortgeschriebene Zeile zum Konflikt.
L9 deckt den Konflikt an einer vorhandenen Quellrevision ab. Die Prüfung umfasst die erste Anlage einer
Quellrevision außerhalb des Snapshots nicht.

**Satztabelle.**

| Satz | Zellen |
|---|---|
| `SPEC-366` Nr. 1 a), Vereinigung vor `check`, und `SEC-53` (q) | L4, L5, L6 |
| `SPEC-366` Nr. 1 a), was der Befehl verlangt | L5, L12, L13 |
| `SPEC-366` Nr. 1 a), übrige Mengen vor `check`, Anteil Validierungen | L14 |
| `SPEC-366` Nr. 1 a), zweite Lesung | L10 |
| `SPEC-402` Nr. 7 f), Prüfung geführter Attribute | L1, L2, L5, L7, L8, L9 |
| `SPEC-402` Nr. 7 f), angelegtes Objekt | L11 |
| `SPEC-402` Nr. 7 h) (2) und (4) | L7; O2 |
| `SPEC-402` Nr. 7 i), Weitergabe von `unknown` | L3, L10, O4 |
| `SPEC-402` Nr. 8, entziehender Befehl mit `unknown` | L15 |
| `SPEC-441` Nr. 4 g) und `PERS-CT-29`, Anteil `Offers` | O1 bis O6 |
| `SPEC-401` Nr. 1 | B1 |

**Berührungen.** slice-280 ändert DDL-Stände und den Signaturstand; slice-735 und slice-602 ändern den
Signaturstand. Wer später integriert, erzeugt beide Stände nach dem Zusammenführen neu, statt Konflikte von Hand zu
lösen. Mit slice-296 und slice-735 teilt dieser Slice die Sensor-Beschreibungen. `soll.tsv` nennt von den hier
geänderten Klassen allein `JdbcStandCauses.eraseTenant`, das unverändert bleibt; `make process-proof-check` prüft es.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) sowie
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegen in `done/` ;
`StandCauseStore` , die
Pflichtangabe `causes`
und die Lesungen eines Schritts stehen damit auf `main`. Die Sätze zu `stands` in `SPEC-366` Nr. 1 a) und zu den Mengen
vor der Prüfung der Wächter in `SPEC-402` Nr. 7 f) stehen auf `main`. slice-280 liegt in `done/`, weil beide dieselben
DDL-Stände erzeugen.
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt in
`done/`, weil beide die Prozessbefehle und die Validierungen der Engine ändern. Das
[Planreview](../../../reviews/2026-12-25-slice-561-plan-review.md) dieses Schnitts ist bestanden, seine Befunde sind
eingearbeitet. Der Nutzer hat den Bau nach bestandenem Planreview und nach slice-280 freigegeben (nach Angabe des
Koordinators). Beide Vorgänger liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Mengen der Validierungen lassen sich nicht vor den
  Wächtern lesen, ohne die Reihenfolge der Abweisungen nach `SPEC-440` Nr. 5 zu ändern; dann folgt eine Festlegung
  vor dem Bau.
- `in-progress` → `open` (blockiert): Ein Weg ändert `iam_access_grant` oder `iam_source_link`, der in
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 bzw. Nr. 4 nicht steht
  (Re-Evaluierungs-Trigger der ADR); dann folgt eine Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Zellen O1 bis O6, L1 bis L15 und B1 sind grün und unter ihren Mutationen rot (L2 ist die Gegenprobe), `make test`
hält `ARCH-NEG-41` und `ARCH-NEG-42` am geänderten Stand, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Wächter eines Anwenders, der einen Stand liest und dafür die leere Liste angibt, umgeht die Prüfung. Der
  Vertrag macht die Angabe zur Pflicht; kein Lauf findet einen Verstoß in fremdem Code (akzeptierte Grenze in
  `SPEC-366` Nr. 1 a)). **Ausgang:** entfallen für den gelieferten Wächter. `stands`
  ist Pflicht. Der Anbieter muss die Vollständigkeit der Angaben für jeden eigenen Wächter
  prüfen. L1 bis L3 belegen die Angabe der Verknüpfungslage im Identitätsmodul.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

**2026-12-28** · Die Objektkomponente fragt vor dem ersten `check` alle Wächter nach ihren Ständen. Der
Identitätswächter nennt die Verknüpfungslage auch dann, wenn das verlangte Attribut seinen Wert behält.
Im Prozessversuch löst eine dritte Person die Verarbeitung aus. Stammt die Verknüpfung von der begünstigten
Person, bleiben Abteilung und Version gleich. Der Auditbeleg nennt `OWN_ADVANTAGE_REJECTED`. Bei einem
fremden Urheber gelingt dieselbe Änderung. Die
[Validierung](../../../reviews/2026-12-28-slice-561-validierung.md) bestätigt diesen Schutz am Prozessbefehl.
Die persönliche Betreiberabnahme steht aus.

**Prüfung.** Der [Erstbericht](../../../reviews/2026-12-28-slice-561.md), die
[Nachschau](../../../reviews/2026-12-28-slice-561-nachschau.md) und die
[Integrationsnachschau](../../../reviews/2026-12-28-slice-561-nachschau-2.md) bestätigen die Lösung.
Im Prozess unter `READ COMMITTED` wartet die Prüfung auf die Fortschreibung der Quelle und weist den eigenen Vorteil ab.
Im Rechtesnapshot unter `REPEATABLE READ` führt die Zeilensperre auf der bestehenden Revision zum Konflikt.
Erst der neue Versuch entscheidet auf dem fortgeschriebenen Stand. Ohne die Zeilensperre fällt allein L9 aus.
Die [Verifikation](../../../reviews/2026-12-28-slice-561-verifikation.md) belegt O1 bis O6, L1 bis L15 und B1.
Die Vertragsprobe liest die Angebotslage einer anderen Relationsart und eines anderen Mandanten schon nach der
ersten Vereinigung. Der PostgreSQL-Adapter und der Speicheradapter erfüllen denselben Vertrag.

**Läufe.** Auf `ec36c0304` bestanden die Gates und alle fünf Integrationseinheiten. Bis `d75d8be1a`
folgten die Abdeckungsmatrix und die beiden Berichte. Alle Integrations- und Generatoreinheiten tragen gültige
Stempel. Die beiden E2E-Läufe folgten nacheinander.

| Ziel | Commit | Exit |
|---|---|---|
| `make stempel-check` | `d75d8be1a` | 0 |
| `make e2e-embedded` | `d75d8be1a` | 0 |
| `make keycloak-e2e-embedded` | `d75d8be1a` | 0 |
| `make gates` auf `main` | `d75d8be1a` | 0 |

**Steering-Loop-Eintrag.** Bei einem gemeinsamen Vertragslauf belegt der erste Fehler genau die erreichte
Prüfung. Für jede spätere Zusage braucht es einen eigenen Lauf, der die früheren Prüfungen passiert. Bei der
Mandantentrennung zeigt die erste Lesung vor dem zweiten Schreiben, ob schon der erste Schlüssel zu breit ist.

**Register.** [Früher Abbruch](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-561.md).
Die nächste Wellen-Closure prüft die drei Paarungen.

**Übergabe.** Die Zugriffsschranke liegt bei slice-750, die produktiven Schreiber für die Angebotslage bei
slice-508. Die Löschwiederholung trägt slice-563, die Bestätigung unbekannter Urheber liegt bei slice-562 und
slice-792. Die Vertragsgrenze für fremde Wächter steht in §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen, beim Start zu wiederholen.
Treffer: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` (offen) — `stands` ist Pflichtangabe des
Wächters; `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (verkörpert) — Randformen in L5, L10 bis L15.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
