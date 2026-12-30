# Slice slice-563: Schutzlage und Angebotslage beim Löschprotokoll bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) und Nr. 2
b), c).

**Berührte Spec-Stellen:** `SPEC-402` Nr. 7 a), f), h), i) und Nr. 8 · `SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) ·
`SPEC-423` Nr. 4 b) · `SPEC-365` Nr. 4 g) · `SPEC-366` Nr. 1 a) · `SPEC-440` Nr. 5 d) · `SPEC-125` g) · `ARC-004` —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-563)

**Autor:** Claude (Planner). **Datum:** 2026-12-19; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) und
Nr. 2 (Konsequenzen, Bau), festgelegt in
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, Zeile F01c.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-563-plan-review.md), F-1): Die Wege,
die `Protection` schreiben, trägt [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) in
`wave-005-iam`. Hier bleibt, was in dieser Welle einen Leser oder Schreiber hat.

**Bedrohung, im Wortlaut**
([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Kontext, Nr. 1 und
2): Nach einem Restore löscht das Löschprotokoll ein Angebot, ohne in die Angebotslage zu vereinigen; ein Prozess legt
danach eine Beziehung der Art für die Person an, deren Löschung das Angebot beendete. Und eine Person beendet den Schutz
eines Merkmals allein (`source.remove`, Ende eines Laufs oder Auftrags, Entfernen eines Ziels); ein Prozess schreibt
danach das Merkmal an ihrer eigenen Identität.

**Ziel:**

- Neuer Stand `Protection { typeId, memberId }` mit Ersatzmenge `OPERATION` in Port und beiden Persistenzadaptern.
- Ein Prozessbefehl, der ein Attribut oder eine Beziehung schreibt, liest `Protection` jedes Mitglieds, das er
  verlangt, auch bei `NO_EFFECT`, vor der ersten Prüfung eines Wächters.
- Ein Relationsbefehl mit einer Identität als Quelle liest deren `Link` und hält den Quellstand geteilt.
- `replayDeletion` von `open-iam-access` vereinigt die `causes` des Eintrags in die Angebotslage jeder Art, die das
  gelöschte Angebot als `relationTypeId` oder `responsibleRelationTypeId` nennt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `MutationParticipant.replayDeletion` selbst und das Anwenden des Löschprotokolls vor `READY` —
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md); dieser Slice ergänzt die
  Vereinigung im
  Teilnehmer von `open-iam-access` (§4).
- Modulverzeichnis, Bindung und Austragen
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7) —
  [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md);
  Wiederanwenden als `unknown` und
  Bindung beim Einschränkungsprotokoll (Nr. 5 und 6) —
  [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md).
- Bestätigung von `unknown` in der Schutzlage (Nr. 2 d)) —
  [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md), Fall `CNF-02`.
- Die Pflicht, beim Entfernen eines Ziels den Handelnden zu nennen —
  [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md).
- Kein Schreibweg der Schutzlage und kein `CAU-E2E-21` e) —
  [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md):
  Abbildungen lassen sich vorher nicht ändern,
  und kein Modul schützt ein Merkmal. Bis dahin schreibt kein Weg `Protection`.
- Kein `SEC-53` (l) im E2E —
  [slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) baut die
  Zugriffsschranke, die die Angebotslage liest.
- Der Weg „Entfernen eines Ziels“ mit `CAU-E2E-21` a) bis d) —
  [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md), nach
  [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md).
- Die Quellenwege und `SEC-53` (m) —
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Ein Einschränkungsprotokoll, das den letzten schützenden Auftrag überholt —
  [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md):
  Das Protokoll gibt es vorher nicht.
- Direkte Commands einer Person an der eigenen Identität — sie folgen `SPEC-365` Nr. 4 c) und `SPEC-348` unverändert
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Konsequenzen,
  Grenze).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Stand** (S1 bis S4): `Protection` in `StandCauseStore` und beiden Adaptern. Der Teil-Vermerk von `PERS-CT-29`
      nennt danach allein die Bestätigung
      ([slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)).
- [x] **Lesung** (P1 bis P7): Ein Prozessbefehl kennt vor der ersten Prüfung eines Wächters die Urheber aus `Protection`
      jedes Mitglieds, das er verlangt, und aus `Link` der Identität an der Quelle einer Beziehung.
- [x] **Löschprotokoll** (A1 bis A3): Ein gelöschtes Angebot vereinigt in die Angebotslage jeder Art, die es nennt.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle in
      §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [x] Doku-Update: Die Anwenderdokumentation nennt das Verbot, ein Merkmal an der Identität der Person zu ihrem
      Vorteil zu ändern, die den Schutz beendet hat und als Auslöser zählt. Sie nennt auch die Ausnahmen.
      Die Reihenfolge vor einem Release trägt
      [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md).
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api` (`StandCauseStore.kt`), `tools/repo/ports/signaturstand.txt` | update | Art `Protection` am `StandCauseStore`; Signaturstand mit `make port-signaturen-schreiben` |
| `JdbcStandCauses.kt`, `MemoryStandCauseStore.kt` | update | Schlüssel und Ersatzmenge von `Protection` |
| `ObjectValidations.kt`, `InMemory.kt`, `open-iam-provisioning` (`Doubles.kt`) | update | Neue Art in den Fallunterscheidungen, bestehender `stand_key` und leere Objektbezüge wie bei `Offers` genügen ohne DDL-Änderung |
| `StandCauseStoreContract.kt` | update | S1 bis S4, Teil-Vermerk |
| `blf/core/blf-engine` (`ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`, `ProcessCommandChecks.kt`) | update | Lesung von `Protection` je verlangtem Mitglied, `Link` und Sperre am Relationsbefehl |
| `iam/application/open-iam-identity` (`IdentityMutationGuard.kt`) | update | nennt `Link` auch beim Relationsbefehl. `IdentityMutationParticipant.lock` hält den Quellstand bei `objectTypeId` gleich `identity` geteilt |
| `iam/application/open-iam-access` (`AccessMutationParticipant.kt`) | update | `replayDeletion` liest das Angebot und vereinigt in `Offers` |
| `tools/repo/process-proof/soll.tsv` | update | Konstruktor der Basiskomposition mit Quelltyp am Identitätswächter und Objektspeicher am Zugriffsteilnehmer, geprüft auf beiden JDKs |
| `Basiskomposition.kt`, `ProvisioningModuleStartTest.kt` | update | Objektspeicher für das Lesen des Angebots (F-6), Quelltyp einer Relation für den Wächter, Archivstart im Speicher für A1 bis A3 |
| `ProcessProtectionTest.kt`, `ProcessValidationTest.kt`, `ObjectValidationFixture.kt`, `ProcessValidationFixture.kt`, `MutationGuardTest.kt` | neu, update | P1 bis P5 und P7 mit dem Quelltyp `identity` |
| `GuardStandPostgresTest.kt`, `RelationStandPostgresTest.kt`, `BoundUpdateCommand.kt` | neu, update | P1, P5, P6 und A1 in der Komposition |
| `docs/user/regelpakete.md` | update | Satz aus §2 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Abgleich mit dem Planreview und den Vorgängern.** Der Vertrag zu
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) betrifft hier den
eigenen Vorteil durch Prozessbefehle und unbekannte Auslöser (P1 bis P7). Die Bestätigung, die Schreibwege und die
Entscheidung am Zugriff aus
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) bleiben bei den
Trägern in §1. A1 bis A3 prüfen die Vereinigung beim Wiederanwenden. Die Freigabe und Grenzen des Angebots selbst
berührt das Löschen nach dem Restore nicht.

**Matrix nach Klassen** (U ist die Person der Identität I, V löst den Prozess aus, X ist unbeteiligt):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `unite` zu zwei Mitgliedern eines Typs und zum gleichnamigen Mitglied eines anderen Typs | je Mitglied genau seine Menge | Vertrag, beide Adapter | Schlüssel ohne `typeId`; ohne `memberId` |
| S2 | Lesen ohne Träger, mit und ohne Einrichtung | `OPERATION` ohne Handelnde | Vertrag, beide Adapter | Ersatzmenge `unknown` |
| S3 | dasselbe Mitglied in zwei Mandanten; `eraseTenant` in einem; Löschen eines Objekts des Typs | Mengen getrennt; der andere bleibt; das Löschen des Objekts lässt sie stehen | Vertrag, beide Adapter | Abfrage ohne Mandant; `removeObject` trifft den Stand |
| S4 | zwei Transaktionen vereinigen gleichzeitig in dasselbe Mitglied ohne Träger | beide Urheber stehen | Integration | Sperre des Schlüssels entfernt |
| P1 | U steht in `Protection` eines Attributs; der Prozess setzt es a) an I, b) an der Identität von X; je bei Anlage und Änderung, geschützt oder nicht | a) `OWN_ADVANTAGE_REJECTED`; b) geschrieben, die Position enthält U | Unit; a) und b) auch E2E | Stand nicht gelesen; allein am geschützten Mitglied gelesen |
| P2 | wie P1 mit einer Relationsart, je `CREATE_RELATION`, `REPLACE_RELATION` und `DELETE_RELATION` | wie P1, ein Entzug ohne Vorteil gelingt, bei `NO_EFFECT` enthält die Kantenmenge U | Unit | allein Attribute gelesen, allein bei Änderung gelesen |
| P3 | zwei Attribute, U steht allein beim zweiten; Wert gleicht dem gespeicherten (`NO_EFFECT`) | U zählt; beide Positionen enthalten U | Unit | allein das erste Mitglied; Lesung nur bei Änderung |
| P4 | `unknown` in `Protection`: Schreiben; Entfernen einer Beziehung | `CAUSES_MISSING`; entfernt, die Kantenmenge trägt `unknown` | Unit | `unknown` nicht weitergegeben; auch der Entzug abgewiesen |
| P5 | Relationsbefehl mit I als Quelle, U allein in `Link` von I; Gegenprobe: I ist allein das Ziel | U zählt; Gegenprobe: `Link` nicht gelesen | Unit und E2E | `Link` allein bei Attributen |
| P6 | gleichzeitiges Entknüpfen: a) hält den Quellstand zuerst, b) kommt nach der Sperre des Befehls | a) der Befehl wartet, U zählt; b) das Entknüpfen wartet | E2E | ohne Sperre des Quellstands; `Link` vor der Sperre gelesen |
| P7 | zwischen erster Lesung und letztem Wächter kommt U in `Protection` | `CONFLICT` ohne Wirkung, in der Wiederholung zählt U | Unit | zweite Lesung lässt `Protection` aus |
| A1 | Löschprotokoll löscht ein Angebot mit zwei verschiedenen Arten; ein anderes Angebot nennt eine davon weiter | beide Lagen tragen `DELETION` und `unknown` | Unit; E2E gegen PostgreSQL, am Stand gelesen | allein `relationTypeId`; Anwenden vereinigt nicht |
| A2 | Eintrag eines Objekts anderen Typs; Angebot ohne verantwortliche Art | keine bzw. genau eine Lage | Unit | jeder Eintrag schreibt |
| A3 | Eintrag erneut angewandt; Schreiben der Lage scheitert | keine zweite Wirkung; das Objekt bleibt, der Start endet mit Fehler | Unit | Lage in eigener Transaktion |

Die neue Position und `$id` übernehmen bei Anlage auch die Ersatzmenge `OPERATION` der Schutzlage
(`SPEC-402` Nr. 7 h) (5), `ProcessValidationTest`).
P1 und P2 verwenden im Unit-Test den Typ `identity` mit steuerbarem Rechtevergleich. Ein gebundener Wächter
lässt die Änderung ausdrücklich zu, die Gegenprobe läuft ohne ihn. Die Anlage erhält erst im Schreiber eine neue
Kennung. Die Zuordnung eines Vorteils an U bei Anlage stellt daher der Rechtevergleich des Unit-Tests her. Im E2E
prüft P1 beide Ausgänge an einer bestehenden Identität mit einer wirksamen Rolle und die Urheber einer
neu angelegten Identität. Der Schreiber des Schutzes bleibt bei den Trägern in §1.

P6 verwendet einen eigenen Typ `identity` mit frei schreibbarer Beziehung. Das ausgelieferte Typartefakt verwaltet
alle seine Beziehungen selbst, eine Erweiterung darf keine hinzufügen (`SPEC-253` Nr. 8).
A1 im E2E registriert `access_offer` über ein eigenes Typverzeichnis und legt das Angebot am Objektspeicher an.
Die E2E-Fälle P1, P5 und P6 tragen die geprüften Teile von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), A1 den Teil von m) zu unbekannten
Auslösern. Die vollständigen Szenarien `SEC-53` (l) und (m) bleiben bei den Trägern in §1.

**Sperre am Relationsbefehl:** `MutationTargets` nennt als Objekttyp den Quelltyp aus der Deklaration der
Relationsart, nicht den gelesenen Typ des Objekts; `mutations.lock` bleibt so vor jeder Lesung eines Objekts. Weicht
der gelesene Typ ab, bleibt es bei `RELATION_INVALID`. `Protection` und `Link` liest der Befehl nach der Sperre der
Objekte, zusammen mit den Ständen der Wächter aus
  [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 4 g), `PERS-CT-29`, Anteil `Protection`; `SPEC-402` Nr. 7 h) (5) | S1 bis S4 |
| `SPEC-402` Nr. 7 f): Schutzlage jedes geschriebenen Mitglieds, geschützt oder nicht | P1 bis P3 |
| `SPEC-402` Nr. 7 f): an einer Identität ihre Verknüpfungslage | P5, P6; bei Attributen [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) |
| `SPEC-402` Nr. 7 i) und Nr. 8: `unknown` | P4 |
| `SPEC-366` Nr. 1 a): Mengen vor der Prüfung, zweite Lesung | P7 |
| `SPEC-423` Nr. 4 b), [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) | A1 bis A3; Wirkung am Prozess: Ausnahme, [slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) |
| `SPEC-365` Nr. 4 g); [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2 und 3: Schreibwege | Ausnahme: [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md); Entfernen eines Ziels [slice-603](../open/slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md); Quellen [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness Function, Zeile `PERS-CT-29` | S1 bis S3 |
| [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness Function, Zeile `SEC-53` (l) | A1 am Stand; Wirkung am Prozess: Ausnahme, [slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) |
| [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness Function, Einheitsfälle der Schutzlage und der Aktivierung | Ausnahme: [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) |
| [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness Function, Zeile `SEC-53` (m) | P1 am Kern; Ausnahme: [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| DoD Stand / Lesung / Löschprotokoll | S1 bis S4 / P1 bis P7 / A1 bis A3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  liegt in
`done/`, damit auch
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md). Kein Slice in
`in-progress/` nennt in §3 `ObjectProcessObjectCommands.kt` oder `ObjectProcessRelationCommands.kt` (Ort: Pläne in
`in-progress/`). Ausgenommen ist allein die Übergabe an die Validierung aus
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) §§3 und 4.
Wer später integriert,
belegt die dort genannten gemeinsamen Prüfungen vor dem Merge in §7.
Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben. Das
[Planreview](../../../reviews/2026-12-25-slice-563-plan-review.md) ist eingearbeitet.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md),
[slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) und
[slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Löschprotokoll (A1 bis A3) geht als eigener Slice danach.
- `in-progress` → `open` (blockiert): Die Sperre des Quellstands am Relationsbefehl lässt sich nicht vor die Sperre der
  Objekte legen; der Architect entscheidet.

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

- Bis [slice-786](../open/slice-786-ende-des-schutzes-eines-merkmals-festhalten.md)
  schreibt kein produktiver Weg `Protection`. **Ausgang: eingetreten.**
  Der Folge-Slice stellt die Schreiber bereit. Die Tests dieses Slice geben die Schutzlage vor.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

**Abschluss am 29.12.2026.** Der [Review](../../../reviews/2026-12-29-slice-563.md) fand zwei Abweichungen.
Die [Nachschau](../../../reviews/2026-12-29-slice-563-nachschau.md) schließt beide nach `42e52579f`.
Die [Verifikation](../../../reviews/2026-12-29-slice-563-verifikation.md) bestätigt alle drei Lieferpunkte,
die Gegenproben aus §3 und die Grenze der Teilnachweise.

**Was hat funktioniert.** S1 bis S4 belegen die Trennung nach Typ, Mitglied und Mandant. Auch bei zwei ersten
Vereinigungen am selben Schlüssel bleiben beide Urheber erhalten. Der Teilvermerk von `PERS-CT-29` betrifft
noch die Bestätigung. P1 bis P7 unterscheiden die Person an der Quelle von der Person am Ziel. In P6 beobachtet
die Probe den wartenden PostgreSQL-Prozess in beiden Sperrfolgen. Ohne Sperre läuft die zweite Transaktion durch.
P7 erkennt eine nachträglich geänderte Schutzlage vor der Wirkung. A1 bis A3 belegen beide Angebotslagen,
die Wiederholung ohne zweiten Schreibaufruf und das gemeinsame Zurückrollen von Löschung und Vereinigung.

**Validierung.** Bei vorgegebener Schutzlage verhindert der Prozess einen Vorteil für die auslösende Person.
Die Änderung zugunsten einer anderen Person gelingt. Beim Neustart bleibt die unbekannte Herkunft der Löschung
an beiden betroffenen Arten erhalten. Das belegen die Fälle in `GuardStandPostgresTest` und
`RelationStandPostgresTest`. Die externe Abnahme des vollständigen Vorgangs vom Schutzende bis zur Entscheidung
steht mit den Schreibwegen und der Zugriffsschranke aus.

**Was ging anders als geplant.** Die [Anleitung](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses)
knüpft das Verbot nach F-1 an die Auslösung. Eine alleinige Mitwirkung über die ausgenommene Paketaktivierung
genügt dafür nicht. F-2 betraf die Suche nach der Anforderung. Die sechs neuen Durchstiche trugen bereits
SPEC-Tags, in der Fallliste fehlte aber die Zuordnung zu
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m).

**Steering-Loop-Eintrag — geschärfte Prüfung.** Für jeden neuen Durchstich die Fallliste zweimal lesen,
einmal nach der Festlegung und einmal nach der Anforderung. Beim zweiten Blick muss der konkrete Fall
unter der Teilzusage stehen. Bei A1 ist das die unbekannte Herkunft nach dem Neustart. Den Nachweis der späteren
Zugriffsentscheidung trägt E3 in slice-750. Eine fehlerfreie Formprüfung der Matrix allein erkennt die fehlende
Zuordnung nicht.

**Beobachtungs-Register.** F-1 gehört zu `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle`
([Beleg](../observations/BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle/evidence/slice-563.md)).
Bei F-2 fehlte der Anforderungstag in neuen Fällen
([Beleg](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-563.md) zu `BEO-ALL/neuer-fall-ohne-tag`).
Die Laufzeit liegt über 1200 Sekunden. Die Wellen-Closure wägt T3 erneut ab
([Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-563.md) zu
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`).

**Risiko aus §6 und Folge-Slices.** Die Schreibwege liegen bei slice-786, der Anschluss der Zielentfernung bei
slice-603 und der Quellen bei slice-510. Die Bestätigung im Speicher übernimmt slice-562, die Vorlage zur Freigabe
slice-792. Die Zugriffsschranke in slice-750 prüft die Wirkung der Angebotslage. Die Bindungen und Grenzen stehen
in §§1 und 3. Die gemeinsame Prüfung von Validierung und Schutzlage nach §4 trägt bei der späteren Integration
slice-704. Die drei Paarungen bleiben der Wellen-Closure vorbehalten.

### Prüfungen und Lieferstand

Vor dem Review bestand `make e2e-embedded` auf `b2d7d3312` mit Exit 0 und 404 Fällen.
Nach der Zusammenführung mit dem Stand von slice-446 in `9c97c42f8` bestanden `make test`,
`make contract-test` mit 602 Fällen, `make integration-test` mit fünf Einheiten, `make spec-abdeckung`
mit 4630 Fällen mit Kennung und ohne Formbefund, `make stempel-check` und `make gates`. Alle Integrations-
und Generatorstempel sind gültig. Beide JDKs bestätigten jeweils 3955 Prozessformen. Der geprüfte Baum stimmt
mit `5ecd4ee6b` überein. Seit dem gemeinsamen Stand `3429882ba` änderte `main` bis `2b1d5804f` ausschließlich
Markdown unter `docs/`. Die Übernahme in `d8f26f761` fällt damit unter `SPEC-542` Anm. 10 Nr. 6 b).

Nach [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) liefen beide
Abschlussprüfungen nacheinander auf demselben Stand.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `5ecd4ee6b` | 0 | 408 | 0,092 s | 1540 s |
| `make keycloak-e2e-embedded` | `5ecd4ee6b` | 0 | 15 | 142,266 s | 195 s |

Die beiden Laufzeiten ergeben 1735 Sekunden. Auf `legion7i16` standen 20 logische CPUs und rund 31 GiB RAM
zur Verfügung, davon 2 GiB als Reserve. Je Scope galten 300 % CPU, 3 GiB RAM, kein Swap und 3600 s Zeitlimit.
PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB. Embedded belegte mit vier Archivplätzen
eine Reservierung von 6 GiB. Zwei Archivplätze und Keycloak mit 200 % und 1,5 GiB ergaben zusammen mit
PostgreSQL und Scope 6,5 GiB. Die CPU-Zeit im Scope betrug 627,99 s und 160,93 s, die Drosselung 3,11 s und
5,48 s. Grundlage sind die [Paarversuche](../../adr/belege/0239/README.md) nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und die CPU-Limits nach
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Während Embedded liefen zeitweise folgende Prüfungen parallel.

- slice-446 mit `make e2e-embedded`, danach `make keycloak-e2e-embedded`
- slice-168 mit `make docs-check-host`
- slice-704 mit `make test process-proof-check`, `make docs-check-host` und `make test`
- slice-738 mit `make port-signaturen-check test contract-test integration-test spec-abdeckung stempel-check gates`,
  `make docs-check-host gates`, `make architecture-check architecture-fixtures docs-check-host gates` und
  `make e2e-embedded`
- slice-745 mit `make docs-check-host`, `make test contract-test integration-test spec-abdeckung gates` und
  einer Gegenprobe mit `make test`

Keycloak wartete auf das Ende des Keycloak-Laufs von slice-446. Mit dem eigenen Lauf überschnitten sich
`make e2e-embedded` von slice-738 sowie `make test` und `make e2e-embedded` von slice-704, dort auch in
getrennten Gegenproben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/urheberregeln-oeffnen-ketten` (verkörpert) — jede Lesung bekommt einen Fall, der ohne sie rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
