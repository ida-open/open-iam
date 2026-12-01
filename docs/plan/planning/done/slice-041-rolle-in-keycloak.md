# Slice slice-041: Rolle in Keycloak anlegen und entziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md)

**Berührte Spec-Stellen:** `SPEC-093` · `SPEC-220` · `SPEC-225` · `SPEC-450` · `SPEC-451` · `SPEC-452`

**Verantwortlich:** Claude Code auf open-iam-w1 (Zweig `slice-041`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine wirksame Zuweisung einer Rolle erscheint als Recht in Keycloak und verschwindet mit ihrem Ende wieder.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zuweisen und Entziehen selbst, auch direkt (`role.assign`, `role.revoke`, `SPEC-309` Nr. 4 und 5) — Zuweisungsschranke
  und Zuweisung aus dem Prozess sind `slice-042`, die direkte Zuweisung `wave-005-iam`. `open-iam-access` gehört auf
  diesem Weg allein zu `slice-042`; dieser Slice beginnt an der Meldung der Schranke (§3).
- Das Target für den ganzen Weg mit Zuweisung über die Regel — `slice-044`.
- Freigabe der Abbildung durch eine zweite Person (`SPEC-408`) — `wave-005-iam`; die Referenzanwendung führt die
  Abbildung als Konfiguration (benannte Grenze, §3).
- Weitere Ziele — `wave-006-adapter`.
- Bestandsaufnahme und Übernahme vorhandener Konten — `wave-005-iam`.
- Führende Quellen — der Weg beginnt bei der Anwendung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Meldet die Schranke eine Zuweisung über `DesiredStateParticipant` (`SPEC-451` Nr. 6), entsteht in derselben
      Transaktion ein Auftrag (`SPEC-225` Nr. 3), und das Recht der Rolle wird über `ProvisioningTarget` in Keycloak
      angelegt; der Auftrag gilt erst nach dem Zurücklesen als verifiziert
      ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
      [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)).
      Beleg: Verifikation, DoD-Tabelle Zeile 1 mit Rot-Belegen M1 und K4; den Fall „nimmt an und wirkt nicht“ hält
      allein das Double in `make test` (K5).
- [x] Das gemeldete Ende der Zuweisung entfernt das Recht, durch Zurücklesen belegt. Beleg: Verifikation Zeile 2 mit
      Rot-Belegen M7 und K1.
- [x] Wiederholung ist wirkungsgleich, und nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach; Nachweis über
      ein `make`-Target
      ([LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
      Beleg: Verifikation Zeile 3, `make durchstich-keycloak` 5 von 5, Rot-Belege M4, K2, M8 und K3; das Target ist
      kein Gate (V-4, §7).
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 auf `b3e007c`); Closure-Lauf mit dieser Notiz (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report und Nachschau vom 2026-12-01 auf open-iam-w2, Implementer auf open-iam-w1; zur Korrektur von N-1
      ohne eigenen Report siehe §7.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Zeile `make durchstich-keycloak` in
      `harness/README.md`, `docs/developer/bauen-und-testen.md`, `SPEC-450` a) mit Historie; Rest V-7 in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning`, `open-iam-connector-keycloak` | neu | Auftrag und Adapter |
| Compose-Datei für Keycloak mit Digest-Pin | neu | [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4; Version nach `SPEC-170`: Linie 26.8, Release 26.8.2 |
| `repo.mk`, `harness/README.md` | update | Target für den Weg dieses Slice gegen Keycloak |
| Tests | neu | Anlegen, Entziehen, Wiederholung, Ausfall nach [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |

Ansatz:

- Eingang ist allein der Vertrag `DesiredStateParticipant` mit dem Stand der Relation `role_assignment`, die Regeln und
  Sollzustand lesen (`SPEC-309` Nr. 1 c), `SPEC-225` Nr. 7 a)). In den Tests dieses Slice setzt ein Testdouble der
  Schranke beides; es ist kein Weg der Komposition und keine Herkunft `DIRECT`. Die echte Schranke bringt `slice-042`,
  die Verbindung beider `slice-044`.
- Die Abbildung (`SPEC-452`) führt die Berechtigung der Rolle auf ein Recht in Keycloak; die Referenzanwendung legt sie
  als Konfiguration ohne Freigabe nach `SPEC-408` an. Das ist eine benannte Grenze, keine Festlegung.
- Erprobt die vorgeschlagenen [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0039](../../adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md).

Plan des Laufs (Schritt 4). Eine Probe gegen Keycloak 26.8.2 vor dem ersten Code hält den Vertrag: Suche mit
`exact=true`, Anlage mit 201 und 409 beim zweiten Mal, Zuordnen und Entziehen einer Realm-Rolle je wirkungsgleich mit
204. Der Client der technischen Identität braucht den Client-Scope `kc-admin-api`, sonst 401 (`SPEC-095` b)).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` | update | `RecordStore` um `find` über einen Index (`SPEC-446` Nr. 3 f)) neben `get`, `update` und `find` über den Primärschlüssel aus `slice-040`, `RelationStore` mit `insert`, `delete` und `byTarget` (`SPEC-441` Nr. 4), `SecretProvider` (`SPEC-095` f)) |
| `blf-model` | update | JSON lesen, für die Zielvorgabe im Auftrag und die Antworten des Ziels |
| `blf-persistence-postgresql` | update | JDBC-Umsetzung der drei Ports |
| `open-iam-api` | update | `ProvisioningTarget` mit `readState` und `apply`, die Typen ihrer Signaturen und `TargetMapping` (`SPEC-450`, `SPEC-452`), `DesiredStateParticipant` (`SPEC-451` Nr. 6), ein Driving Port für die fällige Arbeit des Workers |
| `open-iam-provisioning` | neu | Sollzustand, Paar und Auftrag (`SPEC-225` Nr. 3, `SPEC-451`), Zustandsmaschine (`SPEC-119` Nr. 3), Worker im Paket `adapter.driving` |
| `open-iam-connector-keycloak` | neu | Driven Adapter über die Admin-REST-API mit dem HTTP-Client der JDK (`SPEC-220`, `SPEC-135`) |
| `spec/specification.md` | update | `SPEC-450` a): die Typen der Signatur liegen in `open-iam-api`, wie es `SPEC-279` Nr. 2 e) verlangt |
| Referenzanwendung: Komposition, Schema, `compose-keycloak.yaml` mit TLS und Realm-Import, Test | update | Ziel als Konfiguration, Tabellen `iam_target_pair`, `iam_provisioning_order`, `obj_role`, `rel_role_assignment` |
| `tools/repo/`, `repo.mk`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Target `make durchstich-keycloak`, kein Gate |

Tests ohne Docker in `make test`: Zustandsmaschine, Entstehen und Überholen des Auftrags, Wiederholung und Ausfall gegen
ein Testdouble des Ziels; JSON lesen. Gegen Keycloak in `make durchstich-keycloak` die drei Liefer-Punkte; der Ausfall
hält den Container mit `docker compose pause` an.

Benannt statt gebaut, vor dem ersten Code; der Lauf ergänzt die Liste, wo er weiter auslässt:

1. Lebenszyklus der Identität: Der Sollzustand nimmt `ACTIVE` an, den Anfangszustand nach `SPEC-338` Nr. 2, und liest
   weder Zustand noch Grund (`IdentityDirectory`, `SPEC-341` Nr. 1 a); `SPEC-225` Nr. 2 und Nr. 3).
2. Berechtigungen einer Rolle: Die Komposition nennt sie als Funktion; das Attribut `permissions` des Objekts `role`
   (`SPEC-308` Nr. 1 a)) liest der Weg nicht, Listenwerte führt `TypedValue` nicht.
3. Objekt `account` (`SPEC-253` Nr. 10, `SPEC-225` Nr. 1): Die externe Kennung führt das Paar, auch für Identitäten
   (`SPEC-451` Nr. 4 sieht das allein für Subjekte ohne `account` vor); `everManaged` fehlt.
4. Ein Driving Port für den Worker der Provisionierung fehlt in der Spezifikation (`SPEC-279` Nr. 2 b) nennt den Worker
   nicht, `SPEC-486` gilt allein für den Kern); der Weg legt ihn in `open-iam-api` an.
5. `checkMapping`, `listAccounts`, `TargetMappingPort` mit Freigabe (`SPEC-408`), Prüfung der Bindung (`SPEC-357`
   Nr. 5), Selbsttest (`SPEC-220` Nr. 9), Standard-Rolle allein ausgeblendet (`SPEC-220` Nr. 6 a)).
6. Rechte der technischen Identität: `manage-users`, `view-users` und `query-users` statt der Rollen nach `SPEC-095` b)
   mit feingranularen Berechtigungen (`SPEC-212`).
7. Zuordnungen der Arten `CLIENT_ROLE` und `GROUP`, Attribute der Abbildung, Deaktivieren und Löschen (`SPEC-220`
   Nr. 5), Konten von Programmen (`SPEC-220` Nr. 8), Seiten der Suche über die erste hinaus (`SPEC-140`).
8. Eigentumsnachweis und Erstübernahme (`SPEC-365`): Eine Anlage, deren Antwort verloren geht, findet der nächste
   Versuch über das Abgleichsmerkmal und geht nach `QUARANTINED` mit `SCOPE_VIOLATION`; `lockShared` und
   `recordCreation` fehlen.
9. Audit der Provisionierung (`PROVISIONING_DECISION` und die Ereignisse nach `SPEC-123`), Policy vor einer Anlage
   (`SPEC-119` Nr. 3, `SPEC-382` Nr. 7), manuelle Entscheidungen und `ProvisioningOrderPort` (`SPEC-483`), Drift-Prüfung
   (`SPEC-182`), verzögerte Sichtbarkeit (`SPEC-138` Nr. 5), `Retry-After` (`SPEC-166`), Jitter des Backoffs.
10. Persistenz: Schemaressource des Moduls (`SPEC-446` Nr. 2, wie F-13 in `slice-039`); Werte als Text, Boolean und
    Ganzzahl, Zeitpunkte als Millisekunden seit der Epoche und JSON als kanonischer Text statt der Typen nach
    `SPEC-470` Nr. 4; `RecordQuery` ohne `from`, `after`, `descending` und Seiten; `insertIfAbsent`, `delete`, `count`,
    `eraseTenant`; `get` mit Sperre sperrt einen fehlenden Schlüssel nicht (`SPEC-446` Nr. 3 d)); `RelationStore` ohne
    `find`, `between`, `bySource`, `eraseTenant`, ohne Seiten. Zwischenform mit Abweichung von `SPEC-446` Nr. 3:
    `RecordStore` führt zwei `find` statt eines mit `index?`, das über den Primärschlüssel aus `slice-040` und eines
    über einen Index, dessen Angabe Pflicht ist; zusammengeführt auf die Signatur der Spezifikation sind sie nicht.
11. Zeitsteuerung des Workers und Liste der Mandanten (`TenantRegistry.list`): Den Lauf löst der Aufrufer aus.
12. `causes` am Auftrag (`SPEC-402`), `subjectPersonIds`, `traceContext`, `bindingId` aus einer Zielkonfiguration
    (`SPEC-453`), Tabellen `iam_account_release` und `blf_installation_target_lock`.

Im Lauf ergänzt (5→4):

13. `MutationParticipant` von `open-iam-provisioning` (`SPEC-341` Nr. 1 c), `SPEC-451` Nr. 6): Eine Änderung der
    Identität, etwa des Abgleichsmerkmals, erzeugt keinen Auftrag; Löschen des Quellobjekts verwirft keinen
    (`SPEC-125`). Eine Identität ohne Wert des Abgleichsmerkmals erhält keinen Auftrag, statt `SPEC-340` Nr. 7 d) zu
    folgen.
14. Die Positivliste (`SPEC-137` Nr. 8) prüft die Auftragsbearbeitung vor dem Aufruf: Eine verlangte Zuordnung
    außerhalb wird nie aufgerufen, nach den verlangten Entzügen endet der Auftrag mit `PRIVILEGE_EXCEEDED`. Verglichen
    wird nach Gleichheit von `TargetGrant`, nicht nach den Vergleichsregeln des Ziels (`SPEC-452` Nr. 2 e)); der
    Connector selbst begrenzt allein die Entzüge.
15. Die Lease wird während der Bearbeitung nicht verlängert (`SPEC-119` Nr. 3); `beforeWrite` verweigert ein Schreiben,
    wenn sie nicht mehr `TARGET_CONNECT_TIMEOUT` plus `TARGET_REQUEST_TIMEOUT` gilt. Die Gruppengröße eines `runDue`
    (50) legt der Weg fest, die Spezifikation nennt keine.
16. Vertragsfälle `TGT-CT-*` (`SPEC-450` Nr. 10, `make contract-test`) und die Fälle `KC-E2E-*` (`SPEC-117`); der Test
    gegen Keycloak deckt allein die Liefer-Punkte dieses Slice. Er setzt `TARGET_REQUEST_TIMEOUT` des Connectors auf
    5 s, damit der angehaltene Container nicht 30 s bindet; die übrigen Grenzen sind die Werte der Spezifikation. Die
    Testinstanz spricht HTTPS mit einem je Lauf erzeugten Zertifikat; Client-Geheimnis und Keystore-Kennwort entstehen
    je Lauf ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4).
17. Version der Commands und Results (`SPEC-079`).
18. `SecretValue` kennt allein `ClientCredentials`, nicht die vier Arten aus `SPEC-095` f); eine Umsetzung von
    `SecretProvider` für den Betrieb gibt es nicht, und die Komposition nimmt keinen an, sodass `PORT_NOT_CONFIGURED`
    (`SPEC-095` f) (2)) keinen Ort hat.
19. TLS-Profil (`SPEC-267`): Der Connector setzt Protokolle und prüft Kette und Servernamen über den übergebenen
    `SSLContext`; Cipher-Suites, Gruppen, Signaturverfahren und die Rückrufprüfung stellt er nicht ein. Gegenseitige
    Authentisierung (`SPEC-141` Nr. 3 d)) fehlt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-039` liegt in `done/`; `slice-041` läuft neben `slice-040` und `slice-042`.

**Rückführungen:**

- `in-progress` → `next`: Anlegen, Entzug und Wiederanlauf passen nicht in einen Lauf.
- Zurück nach `open` (aus `in-progress`): Der Port-Vertrag lässt sich gegen Keycloak nicht halten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag. Auf
`slice-040` und `slice-042` wartet die Closure nicht; den ganzen Weg prüft `slice-044`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Vertrag von `ProvisioningTarget` verlangt eine Garantie, die Keycloak nicht gibt — **Ausgang:** entfallen
  (Begründung in §7).
- Eine zugesagte Grenze ist nur ein verstellbarer Default (`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`) —
  **Ausgang:** weiter offen: → `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` im Register (Begründung in §7).
- Das Testdouble der Schranke nimmt etwas an, das die Schranke aus `slice-042` nicht tut, etwa beim Zeitpunkt des
  Aufrufs oder beim Stand von `role_assignment` — **Ausgang:** entfallen: nicht mehr Gegenstand dieses Slice; das
  Risiko steht gleichlautend in `slice-044` §6, dessen §1 die Naht führt.
- Was der Weg von Auftrag und Sollzustand auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** weiter offen: → `BEO-ALL/auslassung-ohne-benennung` im Register (Begründung in §7).
- Der Neuschnitt verliert eine in diesem Plan festgehaltene Entscheidung (`BEO-ALL/umschnitt-verliert-entschiedenes`)
  — **Ausgang:** entfallen (Begründung in §7).
- Spec-Lücke: `ProvisioningWorkPort` steht nicht in der Spezifikation (§3 Nr. 4), und `SecretProvider` hat weder eine
  Umsetzung für den Betrieb noch einen Ort in der Komposition (§3 Nr. 18); zuständig Planner — **Ausgang:** weiter
  offen: → `BEO-ALL/zugesagte-handlung-ohne-port` im Register; die Entscheidung trägt der Closure-Trigger der Welle
  (§7).
- Der Mindestrest der Lease vor einem Schreiben ist fest 35 s (`ProvisioningLimits.WRITE_BUDGET`, `SPEC-162` plus
  `SPEC-163`), die Zeitgrenzen des Connectors nimmt `KeycloakTarget` frei an; ein größerer `requestTimeout`
  überschreitet ihn, und keine Stelle prüft die Kopplung — **Ausgang:** weiter offen: →
  `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` im Register (Begründung in §7).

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

- **Was hat funktioniert:** Der Weg läuft: Meldet die Schranke eine Zuweisung über `DesiredStateParticipant`, entsteht
  in derselben Transaktion ein Auftrag, Konto und Realm-Rolle entstehen in Keycloak 26.8.2, und der Auftrag wird erst
  nach dem Zurücklesen `VERIFIED`; das gemeldete Ende entzieht die Rolle, Wiederholung ist wirkungsgleich, ein Ausfall
  des Ziels wird nachgeholt. Die Probe vor dem ersten Code (§3, Plan des Laufs) hielt den Vertrag gegen Keycloak. In der
  Verifikation `make durchstich-keycloak` 5 von 5, und jede Mutation an Zurücklesen, Entzug, Wiederholung, Ausfall,
  Transaktion, Positivliste, Transport, Compare-and-Set, Mandantenfilter und Versionsprüfung wurde aus dem behaupteten
  Grund rot (M1 bis M8, K1 bis K4, D1 bis D3). Kein Geheimnis im Baum und in den Logs. `make docs-check` und
  `make gates` im Closure-Lauf mit dieser Notiz: je Exit 0.
- **Was ging anders als geplant:**
  - Drei HIGH im Review, jeder gegen eine Zusage, die vor dem Code lesbar war: F-1 Positivliste
    ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e)), F-2 Transport
    ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), Negative), F-3 Client-Geheimnis als Literal
    ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4, Accepted). §3 nannte F-1 nur zur
    Hälfte (Nr. 14 sprach allein vom fehlenden `PRIVILEGE_EXCEEDED`), F-2 und F-3 gar nicht. Zwei weitere derselben
    Art fand die Verifikation als LOW: V-2
    ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f)) und V-3
    ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)).
  - Drei Prüfrunden: Review (3 HIGH, 2 MEDIUM, 1 LOW, 4 INFO), Nachschau (1 MEDIUM, 2 INFO), Verifikation (3 LOW,
    6 INFO). Die Korrekturen zu F-1 und F-2 brachten N-1 bis N-3 mit.
  - Zwei tragende Stellen hielten im Code ohne Fall, der unter ihrem Bruch rot wurde: Compare-and-Set (F-4) und
    Mandantenfilter (F-5); die Fälle aus `cd34944` gegen PostgreSQL laufen allein in `make durchstich`.
  - `b53bfa5` und `e7ce771` übersetzen einzeln nicht (F-9).
- **Reviews:** `docs/reviews/2026-12-01-slice-041.md` (Stand `4abaab5`), Nachschau
  `docs/reviews/2026-12-01-slice-041-nachschau.md` (Stand `c5841ef`), Verifikation
  `docs/reviews/2026-12-01-slice-041-verifikation.md` (Code-Stand `0e16585` auf `b3e007c`).
- **Korrektur von N-1 ohne eigenen Report (`0e16585`):** Entschieden: keine weitere Nachschau. Der Reviewer
  (open-iam-w2) hat die Korrektur im Gruppen-Chat bestätigt und die Mutation rot nachgefahren; im Repository bleibt
  davon keine Spur. Im Repository belegt sie die Verifikation, ein anderer Kontext als der Implementer, mit M5 und P4.
  Die DoD-Zeile „Review“ stützt sich auf Report und Nachschau; dieselbe Lesart wie bei `slice-040` und `slice-004`.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-010-durchstich`: Vor dem ersten Code hält der Plan jedes Boundary- und Negative-Kriterium der `LH-*` im Bezug
  und jede Nummer einer Accepted-ADR, auf die §3 sich stützt, gegen den Weg — je Kriterium ein Fall, der unter seinem
  Bruch rot wird, oder eine Zeile in „benannt statt gebaut“, die es als ungehaltenes Verbot nennt, nicht als
  ausgelassene Funktion. Anlass sind F-1 bis F-3 und V-2, V-3 oben: Die Liste war nach Funktionen der Spezifikation
  geschrieben, und die Verbote fielen zwischen den Zeilen durch. Die Regel ergänzt die aus `slice-040` (DoD gegen die
  Liste) an der anderen Kante: dort sagte die DoD zu viel zu, hier nannte die Liste zu wenig.
  `BEO-ALL/auslassung-ohne-benennung` steht damit bei 4×; Ausgang und Zielort weist der Lese-Schritt zu. Kein Zielort
  und kein Herkunfts-Anker hier: Verkörpert ist mit diesem Slice nichts (`grundlagen-traceability.md`
  §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-041.md` in `BEO-ALL/auslassung-ohne-benennung` ergänzt (F-2, F-3, F-6, V-1, V-2, V-3, V-5) — 4×,
    über der Schwelle; Stand `offen` bis zum Lese-Schritt der Welle.
  - `evidence/slice-041.md` in `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` ergänzt (N-2, F-10; Risiken 2 und
    7) — 3×, Schwelle erreicht; Stand `offen` bis zum Lese-Schritt. Als dieselbe Beobachtung gelesen, eine Schicht
    tiefer: Nicht die Spezifikation, der Code führt eine zugesagte Grenze als Parameter mit Default — die Prüfung der
    Kette, die `SPEC-141` Nr. 3 b) „nicht abschaltbar“ nennt, und das Zeitbudget, an das `SPEC-119` Nr. 3 den Rest der
    Lease koppelt. Trägt die Lesart beim Lese-Schritt nicht, steht der Eintrag bei 2×.
  - `evidence/slice-041.md` in `BEO-ALL/zugesagte-handlung-ohne-port` ergänzt (F-8, Risiko 6) — 3×, Schwelle
    erreicht; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-041.md` in `BEO-ALL/tragende-stelle-ohne-fall` ergänzt (F-4, F-5, K3) — 2×.
  - `evidence/slice-041.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (N-1 bis N-3) — 11×, Stand bleibt
    `verkörpert`; wie bei `slice-040` benannt: Die Regel steht im Abschnitt Spec-Review des Reviewer-Skills, dieses
    Auftreten ist ein Code-Slice.
  - `BEO-ALL/target-zeile-hinter-dem-inhalt/` neu angelegt (V-7) — 1×. Dieselbe Klasse fand die Verifikation von
    `slice-040` (V-6); deren Closure hat sie nicht eingetragen, der Beleg nennt sie.
  - Geprüft und nicht zitiert: `BEO-ALL/umschnitt-verliert-entschiedenes` — Risiko 5, entfallen.
    `BEO-ALL/dod-sagt-ungebautes-zu` — die Verifikation bestätigt jeden Liefer-Punkt.
    `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — N-1 trifft eine Sperre im Produktcode, nicht einen Wächter des
    Harness; gezählt unter
    `korrektur-erzeugt-neue-luecke`. `BEO-ALL/abweichung-gedeckt-von-proposed-adr` — die Abweichung von
    [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) (F-3) ist behoben, keine Proposed-ADR deckt eine
    offene. `BEO-ALL/werkzeugfehler-statt-befund` — V-9 ist eine Grenze des Arbeitsorts, keine verbotene Kante.
  - Über der Schwelle stehen mit diesem Slice `auslassung-ohne-benennung` (4×), neu
    `zugesagte-grenze-als-verstellbarer-default` und `zugesagte-handlung-ohne-port` (je 3×), dazu die schon
    verkörperte `korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine mit Kennung. Vorschlag an die Closure von `wave-010-durchstich`, die Kennung vergibt der
  Operator: ein Slice „Mandantenbindung und Verbote am Keycloak-Ziel“
  ([slice-048](../open/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md)) für V-3 (Bindung und `SecretRef`
  je Mandant, `SPEC-453` Nr. 1), V-2 (`service-account-` vor dem Aufruf mit `MAPPING_VIOLATION` abweisen, `SPEC-220`
  Nr. 8 c)) und V-5 (Grund-Codes einer Weiterleitung, `SPEC-141` Nr. 5). V-2 und V-3 brechen eine Zusage des
  Lastenhefts; das hält heute allein, dass die Referenzanwendung `email` abgleicht und einen Mandanten fährt.
- **Befunde ohne Korrektur im Code, je Ausgang:**
  - V-4 (INFO, mit K3) — **weiter offen:** Mandantenfilter, Versionsprüfung von `delete` und der Ausfall des
    Connectors laufen allein in `make durchstich` bzw. `make durchstich-keycloak`, keines davon ist Gate. Trigger wie
    bei `slice-040` (F-9, V-9): Liegt das Target des ganzen Wegs aus `slice-044` vor, entscheidet der Operator bei der
    Closure der Welle, welches Target in `make gates` kommt. Den fehlenden Fall für den Verbindungsabbruch in
    `KeycloakTargetTest` (K3) trägt `BEO-ALL/tragende-stelle-ohne-fall`.
  - V-7 (INFO) — **weiter offen:** Die Zeile von `make durchstich` in `harness/README.md` nennt die Fälle aus
    `ProvisionierungsspeicherTest` nicht; → `BEO-ALL/target-zeile-hinter-dem-inhalt`. Nachzuziehen von dem Lauf, der
    die Zeilen der Targets als nächster ändert (`slice-044`, §3).
  - V-6 (INFO) — **bewusst stehen gelassen:** Plan-Zeile weiter als der Code, ohne Wirkung; §3 Nr. 18 sagt, dass es
    für `SecretProvider` keine Umsetzung gibt.
  - V-9 (INFO) — **bewusst stehen gelassen:** `make doc-commits` läuft im `git worktree` nicht. Bei dieser Closure im
    Worktree von Hand geprüft: jeder der 13 Commits `a595d85` bis `4717a74` mit `slice-041:` nennt eine `LH-*`.
  - F-9 (INFO) — **bewusst stehen gelassen:** Keine Regel verlangt einen grünen Stand je Commit, und `main` wird nicht
    umgeschrieben; `git bisect` trifft die beiden Commits als nicht übersetzbar.
  - N-1 (MEDIUM) — **geschlossen** mit `0e16585` (oben).
  - F-7, F-8, F-10, N-2, N-3, V-1, V-2, V-3, V-5 und V-8 gehen mit der Liste unten.
- **Offene Abweichungen zwischen Spezifikation und Code — hier nicht entschieden, übergeben an den Closure-Trigger
  von `wave-010-durchstich` (§3, dritter Punkt):**
  1. Die Liste „benannt statt gebaut“ in §3, Nr. 1 bis 19.
  2. Nicht oder nur mittelbar in §3 genannt (Verifikation): V-1 (`verification.assignments` mit Rollen außerhalb der
     Positivliste, `SPEC-451` Nr. 3), V-2, V-3 und V-5 (Vorschlag unter Folge-Slices).
  3. Zwischenform von `RecordStore` gegen `SPEC-446` Nr. 3 (§3 Nr. 10, F-6): zwei `find`, `index` Pflicht statt
     `index?`. Die Zusammenführung ändert eine Signatur in `blf-api`; Kandidat ist `wave-002-ports`, die die Port- und
     Typdeklarationen von `blf-api` führt.
  4. Spec-Lücke `ProvisioningWorkPort` (§3 Nr. 4, F-8): `SPEC-279` Nr. 1 und Nr. 2 b) nennen keinen Driving Port für
     den Worker der Provisionierung. Der Start-Trigger von `wave-002-ports` verlangt, dass die Spezifikation jeden
     Driving Port führt; die Lücke hält ihn an, bis sie geschlossen ist.
  5. Spec-Lücke `SecretProvider` (§3 Nr. 18, F-8): keine Umsetzung für den Betrieb, die Komposition nimmt keinen an,
     `PORT_NOT_CONFIGURED` (`SPEC-095` f) (2)) hat keinen Ort, `SecretValue` kennt allein `ClientCredentials`.
     [ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md) ist Proposed.
  6. Spec-Lücke N-2: Ob „nicht abschaltbar“ in `SPEC-141` Nr. 3 b) auch die Naht der Komposition bindet, über die der
     Connector einen beliebigen `SSLContext` annimmt; zuständig Planner bzw. Architect.
  7. Spec-Lücke N-3: Ob das Aktivieren eines Kontos zu den Änderungen gehört, die `SPEC-137` Nr. 8 vor
     `PRIVILEGE_EXCEEDED` zulässt.
  8. `manage-users` statt der Rollen nach `SPEC-095` b) mit feingranularen Rechten (`SPEC-212`; §3 Nr. 6, F-7, V-8):
     benannte Grenze. Die Positivliste hält allein das System vor dem Aufruf (M2), nicht das Ziel. Der
     Release-Nachweis nach
     [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) braucht
     die Pflichtkonfiguration (§3 Nr. 16, `KC-E2E-*`); die offenen Fragen der Rechtebegrenzung im Ziel führt
     `slice-006`.
  9. Kopplung von `WRITE_BUDGET` an die Zeitgrenzen des Connectors (F-10, Risiko 7).
- **Risiken aus §6:**
  1. `ProvisioningTarget` verlangt eine Garantie, die Keycloak nicht gibt — **entfallen:** Probe vor dem Code und
     `make durchstich-keycloak` halten den Vertrag im Umfang des Wegs: Suche mit `exact=true`, Anlage und Zuordnung
     wirkungsgleich, `VERIFIED` erst nach dem Zurücklesen. Was Keycloak darüber hinaus nicht zusagt (verzögerte
     Sichtbarkeit, Seiten der Suche), nutzt der Weg nicht; es steht in §3 Nr. 7 und 9.
  2. Zugesagte Grenze als verstellbarer Default — **weiter offen:** →
     `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`, 3×. Eingetreten als N-2; Repo, Komposition
     und Tests übergeben keinen abweichenden `SSLContext`.
  3. Annahmen des Testdoubles der Schranke — **entfallen:** wie in §6; das Risiko steht gleichlautend in `slice-044`
     §6.
  4. Auslassung in der Liste — **weiter offen:** → `BEO-ALL/auslassung-ohne-benennung`, 4×. Eingetreten mit F-2, F-3,
     F-6, V-1, V-2, V-3 und V-5; F-2 und F-3 sind gebaut, F-6 steht in §3, die übrigen in der Liste oben. Das Muster
     wiederholt sich über Slices; die Antwort ist die Regel im Steering-Loop-Eintrag, kein Folge-Slice.
  5. Der Neuschnitt verliert eine Entscheidung — **entfallen:** Jede Festlegung des Plans vor dem Neuschnitt
     (`bcfc3db`) hat einen Träger: das Target des ganzen Wegs `slice-044`, das Warten auf `slice-040` dessen
     Start-Trigger, die direkte Zuweisung in den Tests das Testdouble der Schranke, Zuweisen und Entziehen `slice-042`
     und `wave-005-iam` (§1). Die Verifikation fand im Abgleich von Plan und Code nichts Gebautes ohne Plan.
  6. Spec-Lücke `ProvisioningWorkPort` und `SecretProvider` — **weiter offen:** →
     `BEO-ALL/zugesagte-handlung-ohne-port`, 3×; entschieden wird mit Punkt 4 und 5 der Liste oben.
  7. Kopplung von `WRITE_BUDGET` und `requestTimeout` — **weiter offen:** →
     `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`, 3×. Nicht eingetreten: Die Defaults von `KeycloakTarget`
     sind die Werte von `SPEC-162` und `SPEC-163`, der Test setzt 5 s, also weniger.
- **Drei Paarungen:** prüft die Closure der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (2×),
`BEO-ALL/auslassung-ohne-benennung` (1×) und `BEO-ALL/umschnitt-verliert-entschiedenes` (1×), je als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
