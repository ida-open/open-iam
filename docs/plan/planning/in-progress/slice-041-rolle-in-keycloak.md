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

- [ ] Meldet die Schranke eine Zuweisung über `DesiredStateParticipant` (`SPEC-451` Nr. 6), entsteht in derselben
      Transaktion ein Auftrag (`SPEC-225` Nr. 3), und das Recht der Rolle wird über `ProvisioningTarget` in Keycloak
      angelegt; der Auftrag gilt erst nach dem Zurücklesen als verifiziert
      ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
      [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)).
- [ ] Das gemeldete Ende der Zuweisung entfernt das Recht, durch Zurücklesen belegt.
- [ ] Wiederholung ist wirkungsgleich, und nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach; Nachweis über
      ein `make`-Target
      ([LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

- Der Vertrag von `ProvisioningTarget` verlangt eine Garantie, die Keycloak nicht gibt — **Ausgang:** bei Closure.
- Eine zugesagte Grenze ist nur ein verstellbarer Default (`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`) —
  **Ausgang:** bei Closure.
- Das Testdouble der Schranke nimmt etwas an, das die Schranke aus `slice-042` nicht tut, etwa beim Zeitpunkt des
  Aufrufs oder beim Stand von `role_assignment` — **Ausgang:** bei Closure; was offen bleibt, prüft `slice-044`.
- Was der Weg von Auftrag und Sollzustand auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** bei Closure.
- Der Neuschnitt verliert eine in diesem Plan festgehaltene Entscheidung (`BEO-ALL/umschnitt-verliert-entschiedenes`)
  — **Ausgang:** bei Closure.
- Spec-Lücke: `ProvisioningWorkPort` steht nicht in der Spezifikation (§3 Nr. 4), und `SecretProvider` hat weder eine
  Umsetzung für den Betrieb noch einen Ort in der Komposition (§3 Nr. 18); zuständig Planner — **Ausgang:** bei
  Closure.
- Der Mindestrest der Lease vor einem Schreiben ist fest 35 s (`ProvisioningLimits.WRITE_BUDGET`, `SPEC-162` plus
  `SPEC-163`), die Zeitgrenzen des Connectors nimmt `KeycloakTarget` frei an; ein größerer `requestTimeout`
  überschreitet ihn, und keine Stelle prüft die Kopplung — **Ausgang:** bei Closure.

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

Offen.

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
