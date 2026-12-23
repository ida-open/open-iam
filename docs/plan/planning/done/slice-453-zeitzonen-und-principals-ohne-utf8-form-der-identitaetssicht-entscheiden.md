# Slice slice-453: Zeitzonen und Principals ohne UTF-8-Form der Identitätssicht entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode wie die übrigen Träger der Welle (etwa
[slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md)).

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (a), in der Lesart von g)) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-339` Nr. 2 (die zwei Sätze zur unbekannten Zeitzone) · Szenario `IDN-E2E-012` ·
`SPEC-346` Nr. 3 g) (Ausgang von `assignedIdentity`, `isDormant`, `samePerson`, `belongsTo`, `identitiesOfActors` mit
einem Principal ohne UTF-8-Form; Lesart mit Zeitbezug) · Historie (Zeile vom 2026-12-17).

**Verantwortlich:** Claude · Zweig `slice-453`

**Autor:** Claude (Planner, Closure von
[slice-413](../done/wave-011-testabdeckung/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md);
Review F-1, F-2 und F-5,
Verifikation „Folgepunkte beim Planner“). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für zwei Stellen der Identitätssicht, die slice-413 aufgedeckt hat, steht danach eine Entscheidung des
Architects. Kein offener Slice trägt sie:
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
führt
`RecordAssignmentRevision`, Teilnehmer und Wächter (G1 bis G13), nicht die Ruhenssicht oder den Personenvergleich
eines Principals ohne UTF-8-Form und nicht die Sätze von `SPEC-339` Nr. 2.

1. **Zwei Sätze „unbekannte Zeitzone“ in `SPEC-339` Nr. 2 (Review F-5).** Der Satz zur fehlenden oder unbekannten Zone
   des Mandanten (die Auflösung endet mit `PERSISTENCE_UNAVAILABLE`) steht vor dem Satz „Eine unbekannte Zeitzone ist
   `LIFECYCLE_CONFIGURATION_INVALID`, die erfasste bleibt“. Beide nennen „unbekannte Zeitzone“ mit verschiedenen
   Codes; der Gegenstand (Zeile des Mandanten bei der Auflösung, Zone der Konfiguration bei der Initialisierung)
   trennt sie, nennt es aber nicht. Der Architect legt die Fassung der beiden Sätze fest (Gegenstand je Satz nennen
   oder Reihenfolge ändern); der Code ändert sich dafür nicht.
2. **Ausgang ohne UTF-8-Form (Review F-1, F-2).** `PrincipalRecords.find` weist einen Principal, dessen `issuer` oder
   `principalId` keine UTF-8-Form hat, mit `ACCESS_DENIED` ab; `SPEC-346` Nr. 3 g) nennt allein die Auflösung. Das
   Ist trifft auch `samePerson`, `belongsTo` und `identitiesOfActors` (vorher `IllegalArgumentException` im Paar) und
   `RecordDormancy.isDormant` (über `PrincipalKeys.key`, `mac` wird nicht gefragt); ohne Ruheeintrag der Stellung
   liefert `isDormant` für denselben Principal `false`, nicht `ACCESS_DENIED`. Der Fall `ohne Festlegung ist der
   Ausgang …` in `IdentityViewGapsTest` trägt deshalb keinen Tag.
   - Lesart A: Der Satz in `SPEC-346` Nr. 3 g) gilt für jede Operation der Identitätssicht, die aus einem Principal
     oder Akteur ein Paar oder einen Schlüssel bildet (Auflösung, `isDormant`, Personenvergleich); der Fall bekommt den
     Tag, und ein Fall belegt, ob `isDormant` ohne Ruheeintrag `ACCESS_DENIED` oder `false` liefert.
   - Lesart B: Der Ausgang bleibt der Auflösung vorbehalten; die übrigen Operationen enden anders (etwa
     `IllegalArgumentException` als Vorbedingung), und der Code ändert sich dafür.
   - Beide Lesarten waren Fragen an den Architect; er hat Lesart A gewählt (§3 Nr. 2).

**Hinweis, kein Liefer-Punkt:** Die überlebenden Mutationen `source_id` und `columns` in `RecordSourceAttributes.led`
sind durch Daten nicht erreichbar (beide Spalten `NOT NULL` im Schema); neu zu entscheiden ist es nur, wenn das Schema
die Pflicht aufgibt. Kein Fall, kein Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects.
- Keine Änderung an E1 bis E8 aus slice-413 — sie sind entschieden und belegt; dieser Slice schärft allein zwei Stellen.
- Keine Änderung des Lastenhefts — keine Lesart steht dort; ein Widerspruch wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Der Architect legt je Nummer 1 und 2 eine Fassung fest; die Festlegung steht in
      `spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-346` Nr. 3 g), Szenario `IDN-E2E-012`) mit Zeile in der
      Historie, ohne ADR und Slice im Text (§3 Nr. 1 und Nr. 2).
- [x] Angleichung: Die Fälle zu Nr. 2 in `IdentityViewGapsTest` tragen `@spec SPEC-346 Nr. 3 g)` und belegen je
      Operation den Ausgang nach §3 Nr. 2 (F1 bis F8), ohne Änderung am Hauptcode; jede Mutation „Prüfung entfällt“
      (M1, M2) wird in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [x] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-346` Nr. 3 g), Szenario `IDN-E2E-012`, Historie) | update (Architect, schon eingetragen; Implementer: Nachschau N-1 und N-2) | Fassungen Nr. 1 und Nr. 2; Zeitbezug der Paraphrase von „Ruhende Beziehungen“ in g) und Historie-Zeile vom 2026-12-17 (Zuordnung für Stellungen, Vermerk der Lesart) |
| `iam/application/open-iam-identity/src/test/` (`IdentityViewGapsTest`) | update | Fall `ohne Festlegung ist der Ausgang …` geht in F1, F3, F5 und F6 auf (Fall → Ziel); Fälle F1 bis F8 |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

Der Hauptcode von `open-iam-identity` ändert sich nicht (Lesart B ist verworfen, Nr. 2).

**Gelesen wurden** (nicht geändert): `SPEC-340` Nr. 2 und Nr. 3 c), `SPEC-348` Nr. 7 und 7 a), `SPEC-346` Nr. 2 b),
Nr. 3 a) und Nr. 4 a); im Hauptcode `PrincipalRecords.find`, `PrincipalKeys.key`, `RecordDormancy.isDormant`,
`RecordPrincipalIdentity.samePerson`, `belongsTo`, `identitiesOfActors`, `PrincipalMembership.people` und
`ActorMembershipView.link`.

**Nr. 1 — Fassung zur unbekannten Zeitzone (Architect, eingetragen).** Beide Sätze nennen jetzt ihren Gegenstand:

- Satz zur Zeile: „Fehlt die Zeile des Mandanten in `iam_tenant_time_zone` oder nennt diese Zeile eine Zeitzone, die
  die Laufzeit nicht kennt, endet die Operation, die sie liest, mit `PERSISTENCE_UNAVAILABLE`; …“
- Satz zur Konfiguration: „Nennt die Konfiguration (`LIFECYCLE_TIME_ZONE`) eine unbekannte Zeitzone, wird sie mit
  `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen, und die je Mandant erfasste Zeitzone bleibt.“
- Begründung am Wortlaut: [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)
  §Zeitzone und das Kriterium „Boundary (Zeitzone)“ nennen allein die Zeitzone der Installation und weisen sie „bei
  der Konfiguration“ ab; die Zeile je Mandant ist eine Ablage, die das Lastenheft nicht nennt. Die Fassung folgt dem
  Wortlaut und ist keine Lesart.
- Menge „unbekannte Zeitzone“ gegen den Bestand: `SPEC-231`, die Zeile `LIFECYCLE_CONFIGURATION_INVALID` der
  Fehlercodes und `LC-E2E-012` nennen schon die Konfiguration; `IDN-E2E-012` nannte „unbekannte Zeitzone“ ohne
  Gegenstand und heißt jetzt „unbekannte Zeitzone in der Konfiguration“. Weitere Stellen gibt es nicht
  (`grep` nach „unbekannte Zeitzone“ in `spec/`).
- Code: `RecordIdentityDirectory.zone` endet bei fehlender Zeile und bei `DateTimeException` mit
  `PERSISTENCE_UNAVAILABLE`; das entspricht dem ersten Satz. Keine Änderung, kein neuer Fall; der Fall
  `eine fehlende oder unbekannte Zeitzone des Mandanten ergibt PERSISTENCE_UNAVAILABLE` behält `@spec SPEC-339 Nr. 2`.

**Nr. 2 — Principal ohne UTF-8-Form: Lesart A (Architect, eingetragen in `SPEC-346` Nr. 3 g)).**

- Fassung: Zuordnung für Stellungen (`assignedIdentity`), Personenvergleich (`SPEC-348` Nr. 7) und Ruhenssicht
  einer Stellung (`SPEC-340` Nr. 3 c)) weisen einen solchen Principal mit `ACCESS_DENIED` ab, sobald sie für ihn eine
  Zeile suchen oder einen Suchschlüssel bilden, ohne für ihn `mac` zu fragen. Den Ausgang ohne Zeile und Schlüssel
  nennt der Spec-Satz als Lesart der Spezifikation mit Verweis auf
  [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) und
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Ruhende Beziehungen“.
  Die Ruhenssicht bildet einen Suchschlüssel, wenn zu Art und `ref` ein Ruheeintrag gleich welchen Principals
  besteht, und prüft vorher die Schlüssel nach `SPEC-346` Nr. 2 b). Brauchen sie weder Zeile noch Suchschlüssel,
  enden sie wie für jeden Principal: Ruhenssicht ohne solchen Eintrag `false`, Vergleich mit sich selbst dieselbe
  Person, und ein Principal, dessen Zuordnung die Änderung nennt, wird nach der Änderung gelesen.
- Begründung: Das Lastenheft nennt die Kodierung eines Principals nicht
  ([LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis i),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) alle
  Absätze gelesen). Am nächsten bleibt der Ausgang, der nichts gewährt: `ACCESS_DENIED` folgt Deny-by-default
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)).
  Lesart B (etwa `IllegalArgumentException` als Vorbedingung) gewährt ebenfalls nichts, ändert aber Hauptcode und
  Stempel ohne Gewinn an Zusage; sie ist verworfen.
- `false` ohne Ruheeintrag ist richtig und gewährt nichts: Ein solcher Principal hat nie eine Zeile, also nie einen
  Ruheeintrag (`SPEC-340` Nr. 2 trägt allein `principalKey`); „ruht nicht“ ist der wahre Stand. Die Stellung wirkt
  trotzdem nicht, weil jeder Weg zu ihr den Principal vorher auflöst: In der Komposition (`Basiskomposition`,
  `RoleOwnerSource`) ruft `assignedIdentity` vor `isDormant` und endet schon dort mit `ACCESS_DENIED`; die übrigen
  Aufrufer (`AssignmentPeople.linked`, `ModelRightsChangeGuard`) reichen `ActorRecord` weiter, die aus einer Auflösung
  stammen. Geprüft an den Aufrufern im Hauptcode am Stand `e4e002443`.
- Menge der Operationen von `open-iam-identity` mit Principal oder Akteur, je mit Ausgang (am selben Stand):
  `resolve`, `actorRecord`, `resolveActor`, `requireDecisive`, `assignedIdentity` über `PrincipalRecords.find`:
  `ACCESS_DENIED` (schon belegt und getaggt); `samePerson`, `belongsTo`, `identitiesOfActors` über
  `PrincipalMembership.people` → `find`: `ACCESS_DENIED`, außer `samePerson` mit sich selbst (`true`, vor jedem Lesen)
  und einem Principal, den `change.principalLinks` nennt (Overlay, kein `find`); `isDormant` über `PrincipalKeys.key`:
  `ACCESS_DENIED` nur mit Ruheeintrag zu Art und `ref`, sonst `false`. Keine weitere Operation bildet einen
  Suchschlüssel (`PrincipalKeys.key` rufen allein `PrincipalRecords.detached` hinter der Prüfung von `find` und
  `isDormant`).
- **Lesart für den Menschen** (Schritt 18 „seit slice-091“; nicht blockierend): Der Ausgang ohne Zeile und
  Suchschlüssel (`isDormant` ohne Ruheeintrag `false`, `samePerson` mit sich selbst `true`) ist eine Lesart, weil das
  Lastenheft die Kodierung nicht nennt. Gegenlesart: `ACCESS_DENIED` vor jedem Lesen in allen vier Operationen. Ihre
  Folge, nachgerechnet am Code: Die Prüfung rückt in `RecordDormancy.isDormant` vor das Lesen der Einträge, in
  `RecordPrincipalIdentity.samePerson` vor den Vergleich des Paars und in `PrincipalMembership.people` vor das
  Overlay; das ist Hauptcode von `open-iam-identity`, und es fahren die Stempel der Einheit und der Einheiten, die sie
  im Klassenpfad nennen, neu (§6). Im Verhalten nach außen ändert sie nach dem Absatz oben nichts. Die Closure-Notiz
  nennt die Lesart und stellt die Frage; ein Change Request entsteht nur bei abweichender Antwort.
- **Fälle** (`IdentityViewGapsTest`, je mit beiden Principals aus `unencodable`, `@spec SPEC-346 Nr. 3 g)`; der Fall
  `ohne Festlegung ist der Ausgang …` geht in F1, F3, F5 und F6 auf, die je eine seiner vier Operationen tragen; F2,
  F4, F7 und F8 sind neu):
  - F1 `isDormant` mit Ruheeintrag eines anderen Principals zu Art und `ref`: `ACCESS_DENIED`, `readableKeyIds`
    gefragt, `mac` nicht.
  - F2 `isDormant` ohne Ruheeintrag zu Art und `ref`: `false`, kein Aufruf des Ports.
  - F3 `samePerson` mit einem anderen Principal, in beiden Reihenfolgen, ohne und mit einer Zeile ohne Aussteller und
    Kennung: `ACCESS_DENIED`; jede Eingabe von `mac` ist die eines gewöhnlichen Principals, für den Principal ohne
    UTF-8-Form wird `mac` nie gefragt. Die Lesereihenfolge legt g) nicht fest, der Fall prüft sie nicht
    (Verifikation F-1).
  - F4 `samePerson` des Principals mit sich selbst: `true`.
  - F5 `belongsTo`: `ACCESS_DENIED`.
  - F6 `identitiesOfActors`, der Principal nicht in `change.principalLinks`: `ACCESS_DENIED`.
  - F7 `identitiesOfActors`, der Principal in `change.principalLinks` mit `beforeIdentityId` und `afterIdentityId` auf
    zwei Identitäten verschiedener Personen: keine Abweisung; vorher die Person der ersten, nachher die der zweiten.
  - F8 `identitiesOfActors`, der Principal in `change.principalLinks` mit `beforeIdentityId` `null` und
    `afterIdentityId` auf eine Person, dann umgekehrt: keine Abweisung; die Seite ohne Zuordnung hat keine Person
    (`SPEC-348` Nr. 7 a)), die andere die genannte (Review F-1).
- **Mutationen** (eigener Arbeitsbaum, `AGENTS.md` §6): M1 die Prüfung in `PrincipalRecords.find` entfällt → F3, F5,
  F6 und der Fall zu `resolve` werden rot (die Fälle führen keine Zeile ohne Aussteller und Kennung, sonst fängt die
  Prüfung in `PrincipalKeys.key` sie auf); M2 die Prüfung in `PrincipalKeys.key` entfällt → F1 wird rot (`mac`
  gefragt oder anderer Ausgang).
- **Namen der Fälle** (Implementer): F1 „die Ruhenssicht mit Ruheeintrag zu Art und ref weist einen Principal ohne
  UTF-8-Form nach der Schlüsselprüfung ohne mac ab“, F2 „die Ruhenssicht ohne Ruheeintrag zu Art und ref ergibt für
  einen Principal ohne UTF-8-Form ruht nicht, ohne Port“, F3 „der Personenvergleich mit einem anderen Principal weist
  einen Principal ohne UTF-8-Form in beiden Reihenfolgen ab“, F4 „der Personenvergleich eines Principals ohne
  UTF-8-Form mit sich selbst ergibt dieselbe Person“, F5 „belongsTo weist einen Principal ohne UTF-8-Form ab“, F6
  „identitiesOfActors weist einen Principal ohne UTF-8-Form ab, dessen Zuordnung die Änderung nicht nennt“, F7
  „identitiesOfActors liest einen Principal ohne UTF-8-Form, dessen Zuordnung die Änderung nennt, nach der Änderung“,
  F8 „identitiesOfActors liest einen Principal ohne UTF-8-Form ohne Zuordnung auf einer Seite der Änderung nach der
  Änderung“. F3 hält die Mac-Eingaben fest (Liste der Eingaben je Aufruf von `mac`) und vergleicht sie mit den
  Eingaben der beiden gewöhnlichen Principals nach `SPEC-346` Nr. 2; keine andere Eingabe ist zugelassen.
- **Kriterien im Bezug:** Die Boundary- und Negative-Kriterien von
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) bleiben vom Slice unberührt:
  Er ändert keinen Hauptcode, und die Fälle F1 bis F8 halten allein `SPEC-346` Nr. 3 g); das Deny-by-default
  tragen F1, F3, F5 und F6 als `ACCESS_DENIED`.
- **Akzeptiertes Negativ:** `PrincipalLinkPort` (Eingabe eines solchen Principals bei `LINK` und Anforderung) hat im
  Hauptcode keine Umsetzung; `SPEC-346` Nr. 3 g) regelt die Lesesichten, nicht die Eingaben nach Nr. 4 a). Kein Pfad
  reicht heute einen solchen Principal dorthin; der Slice, der den Port umsetzt, liest Nr. 3 g) und Nr. 4 a) für seine
  Eingaben. Keine eigene Folgepflicht.
- Keine ADR: Die Fassungen präzisieren die Spezifikation ohne Architektur-Wirkung und weichen von keiner `Accepted`-ADR
  ab.

**Mutationsproben** am Commit `a29732b3d` in einem Wegwerfbaum außerhalb des Repos, je Probe allein
`IdentityViewGapsTest` (11 Fälle), je Exit 1:

| Mutation | Ort | rot |
|---|---|---|
| M1 Prüfung in `find` entfällt | `PrincipalRecords.find` | F3, F5, F6 und `ein Principal ohne UTF-8-Form wird mit ACCESS_DENIED abgewiesen, ohne Zeile und Port` |
| M2 Prüfung in `key` entfällt | `PrincipalKeys.key` | F1 |
| M3 Gegenlesart: Prüfung beider Principals vor dem Vergleich des Paars | `RecordPrincipalIdentity.samePerson` | F4 (und F3) |
| M4 Gegenlesart: Prüfung vor dem Lesen der Einträge | `RecordDormancy.isDormant` | F2 (und F1) |
| M5 Overlay der Änderung entfällt | `ActorMembershipView.link` | F7 |

**Nachprobe zu Review F-1 und Verifikation F-1** am Commit `6d969d432`, ebenso, je allein
`IdentityViewGapsTest` (12 Fälle), beobachtet:

| Mutation | Ort | Ergebnis |
|---|---|---|
| M6 `principal in links` wird `links[principal] != null` | `ActorMembershipView.link` | Exit 1, allein F8 rot |
| G1 Gegenprobe: Lesefolge getauscht (`people(second)` vor `people(first)`) | `RecordPrincipalIdentity.samePerson` | Exit 0, alle grün |
| M3 wie oben | `RecordPrincipalIdentity.samePerson` | Exit 1, allein F4 rot; F3 grün, denn M3 ändert allein, ob der gewöhnliche Principal vor der Abweisung gelesen wird, und das legt g) nicht fest |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `IdentityViewGapsTest` „ohne Festlegung ist der Ausgang von Ruhenssicht und Personenvergleich für einen Principal ohne UTF-8-Form“ | `IdentityViewGapsTest` „die Ruhenssicht mit Ruheeintrag zu Art und ref weist einen Principal ohne UTF-8-Form nach der Schlüsselprüfung ohne mac ab“ | `IdentityViewGapsTest` „der Personenvergleich mit einem anderen Principal weist einen Principal ohne UTF-8-Form in beiden Reihenfolgen ab“ · `IdentityViewGapsTest` „belongsTo weist einen Principal ohne UTF-8-Form ab“ · `IdentityViewGapsTest` „identitiesOfActors weist einen Principal ohne UTF-8-Form ab, dessen Zuordnung die Änderung nicht nennt“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat je Nr. 1 und 2 eine Fassung festgelegt (Plan §3), und slice-413
ist auf `main` gemergt; kein Slice in `in-progress/` ändert `open-iam-identity` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Entscheidung zu Nr. 2 zieht weitere Operationen mit Principal oder Akteur nach
  sich, die den Ausgang bisher nicht tragen; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fassungen des Architects stehen in der Spezifikation, Fall und gegebenenfalls Hauptcode entsprechen ihnen,
`make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Lesart B ändert den Code von `open-iam-identity`; dann ändern sich die Stempel der Einheit und jeder Einheit, die
  sie im Klassenpfad nennt, und die Fälle von slice-413 zu E4 prüft der Slice gegen die neue Ordnung. Der Architect hat
  Lesart A gewählt (§3 Nr. 2); das Risiko tritt nur ein, wenn die Antwort auf die Lesart die Gegenlesart wählt.
- Offener Punkt: Den Weg über die Konfiguration (`LIFECYCLE_TIME_ZONE` lesen, `LIFECYCLE_CONFIGURATION_INVALID`,
  Anpassung von `iam_tenant_time_zone` bei der Initialisierung, Szenario `IDN-E2E-012`) setzt der Hauptcode noch nicht
  um, und kein Slice trägt ihn; dieser Slice ändert daran nichts (§3 Nr. 1). Träger legt die Closure an.
- `make gates` endete auf `3a75f89e1` zweimal in `make coverage-check` mit `fremde-kennung` für `PostgresOutboxStore`
  (Messdatei `d4fd3b3faa317bc5`, übersetzte Klasse `68ad8e6dd5aa6348`), auch nach Löschen des Build-Verzeichnisses
  von `blf-persistence-postgresql`. Der Diff berührt das Modul nicht; die frisch übersetzte Klasse ist im Worktree von
  slice-376 bytegleich, dort trat derselbe Befund auf. Träger der Ursache:
  [slice-486](../in-progress/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md).
  Stempel und Messdatei von `test-blf-persistence-postgresql-jdk21` sind seit dem Merge von `main` (`64eaa31d3`)
  gleich denen auf `main`, die slice-486 aus frischer Übersetzung schrieb; `make gates` ist danach auf `242b813a3`
  grün.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Belege.** Spec-Nachreview: [Bericht](../../../reviews/2026-12-17-slice-453-spec-nachreview.md) (`8f9ba50d7`),
Nachschau `a8a50e54e`, F-1 bis F-4 geschlossen, nicht blockierend. Review:
[Report](../../../reviews/2026-12-17-slice-453-review.md) am Stand `242b813a3`, ohne HIGH und MEDIUM. Verifikation:
[Bericht](../../../reviews/2026-12-17-slice-453-verifikation.md), DoD-Punkte 1 bis 5 bestätigt, M1, M2, M4 und M5
selbst gefahren, LOW und INFO. Nacharbeit in `6d969d432`, Nachproben M6, G1 und M3 in §3: Review F-1 schließt F8 (M6
färbt allein F8 rot); Verifikation F-1 schließt F3, das nur noch die Eingaben für den Principal ohne UTF-8-Form prüft
(G1 mit getauschter Lesefolge grün). Verifikation F-2 schließt der Satz in §6. `make gates` ist auf `d2ec46e87` grün
(Stempel und Matrix nach F8 dort committet). Review F-3 (Beleg-Commit `a29732b3d` nicht auf `main`) löst sich mit dem
Merge ohne Rebase. Verifikation F-3 (Anforderung zur Authentisierung fehlt in den Commits der Lesart) trägt die
Nachricht dieses Commits; sie nennt
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).

**E2E.** Kein Lauf. Der Diff gegen `main` berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, kein Skript eines E2E-Targets, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3. Die
Verifikation hat das festgestellt; die Nacharbeit `6d969d432` und `d2ec46e87` ändert allein den Plan,
`IdentityViewGapsTest`, Stempel unter `stempel/` und die Matrix.

**Lesart (Frage an den Menschen, nicht blockierend).** `SPEC-346` Nr. 3 g) trägt eine Lesart der Spezifikation zu
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) und
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Ruhende Beziehungen“. Ein Principal
ohne UTF-8-Form endet dort, wo weder Zeile noch Suchschlüssel nötig ist, wie jeder Principal: `isDormant` ohne
Ruheeintrag zu Art und `ref` ergibt `false`, `samePerson` mit sich selbst `true`. Gegenlesart ist `ACCESS_DENIED` vor
jedem Lesen in allen vier Operationen. Nach außen ändert sie nichts, sie änderte aber Hauptcode von
`open-iam-identity` und dessen Stempel (§3, M3 und M4). Der Operator ist gefragt. Empfehlung: die Lesart behalten. Ein
Change Request nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) entsteht nur bei
abweichender Antwort.

**Ausgang der Risiken aus §6.**

- Lesart B bzw. Gegenlesart: *weiter offen*, bis der Operator antwortet. Der Architect hat Lesart A festgelegt, sie
  steht in der Spezifikation. Das Risiko tritt nur bei abweichender Antwort ein; dann gilt der Change Request oben, und
  der Slice, der Code und Stempel ändert, entsteht mit ihm. Träger der Antwort: die Closure von
  [wave-004-kern](../wave-004-kern.md), die sie liest.
- Weg über die Konfiguration (`LIFECYCLE_TIME_ZONE`, `LIFECYCLE_CONFIGURATION_INVALID`, `iam_tenant_time_zone` bei der
  Initialisierung, `IDN-E2E-012`): *weiter offen*, Träger
  [slice-529](../open/slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md). Er führt die
  sechs Sätze aus `SPEC-339` Nr. 2 im Ziel und in der DoD. Sein Start hängt an slice-522 und slice-510.
- `fremde-kennung` in `make coverage-check` für `PostgresOutboxStore`: *eingetreten*, Träger der Ursache
  [slice-486](../in-progress/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md). Im
  Zweig
  ist das Symptom seit dem Merge von `main` (`64eaa31d3`) weg, `make gates` auf `242b813a3` und `d2ec46e87` grün.

**Lerneintrag.**

- *Benannte Lücke mit Träger:* Der Satz zur Konfiguration in `SPEC-339` Nr. 2 und die Sätze zur Initialisierung und
  zum Anlegen haben keinen Hauptcode; keine Stelle liest `LIFECYCLE_TIME_ZONE` oder schreibt `iam_tenant_time_zone`.
  Die Spezifikation ist vollständig, es fehlt der Bau. Träger:
  [slice-529](../open/slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md).
- *Wiederkehr, gezählt, nicht verkörpert:* `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`
  (Verifikation F-1, Review F-2). Diesmal verlangte schon die Fallbeschreibung im Plan die Lesefolge („keine andere
  Eingabe ist zugelassen“). Das Review las F3 gegen den Plan und meldete INFO ohne Aktion. Erst die Verifikation las
  ihn gegen `SPEC-346` Nr. 3 g) und färbte ihn mit einer spezifikationskonformen Probe rot. Die Klasse ist verkörpert
  (Schritt 18 · seit wave-012-teststufen); die Wellen-Closure liest den Beleg.
- *Wiederkehr, gezählt, nicht verkörpert:* `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1). Eine fehlende Zuordnung
  auf einer Seite der Änderung hatte keinen Fall, bis F8 ihn brachte.

**Beobachtungs-Register.** `evidence/slice-453.md` in
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` und in `BEO-ALL/tragende-stelle-ohne-fall` ergänzt.
Beide Einträge sind verkörpert und lagen vor diesem Slice über 3×; keiner erreicht die Schwelle mit diesem Slice neu.
Keine weitere Beobachtung: Review F-3 und Verifikation F-3 schließen mit dem Merge und dieser Nachricht, Verifikation
F-2 mit der Nacharbeit.

**Folge-Slice:**
[slice-529](../open/slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md) (Zeitzone der
Installation lesen und bei der Initialisierung erfassen), eingetragen in [wave-004-kern](../wave-004-kern.md) §4.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, `open-iam-identity` (bedingt Hauptcode), Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/spec-luecke-ohne-traeger` — die Klasse dieses Slice (Träger der Lücke aus slice-413);
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — der Fall zu Nr. 2 trägt bis zur Entscheidung keinen
Tag.

Alle berührten Sub-Areas GF.
