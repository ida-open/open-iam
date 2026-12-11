# Slice slice-321: Löschen und Relationsbefehle unter aktivem Modell prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 2, 4 e), 5 und 6 · SPEC-440 Nr. 5 · SPEC-441

**Verantwortlich:** Claude (Zweig `slice-321`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `delete`, `createRelation` und `deleteRelation` von `ObjectCommandPort` laufen bei aktivem Mandantenmodell
über Sperrwahl, Standabgleich und `RightsChangeGuard`, wie der Objektbefehl aus
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).

Heute enden die drei Operationen bei aktivem Modell immer mit `POLICY_UNAVAILABLE`, auch mit gebundenem Guard. Das ist
fail-closed, aber SPEC-386 Nr. 2 nennt die Objekt- und Relationsports als geprüfte Wege, und [Slice
073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) setzt einen Relationswechsel und das Löschen
einer gelesenen Relation unter aktivem Modell voraus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anlegen und Ändern mit eingebetteten Relationen — Slice 291 hat sie gebunden.
- Eigene Vorteile über Gruppenmitgliedschaft, Vorgesetztenverhältnis, Abteilungsattribut, einen zweiten Principal und
  eine verantwortete Dienstidentität an den drei Operationen —
  [Slice 322](../in-progress/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md) belegt sie an
  Objektbefehl, `createRelation`, `deleteRelation` und `delete`, gestartet nach diesem Slice. Dieser Slice liefert die
  gebundene Prüfung und belegt sie für die Relation eines Wegs.
- Gemeinsamer Rollenweg mit Keycloak und Umstellung der Referenzkomposition — Slice 073.
- Organisationsbefehle, `IdentityPort.create` und die übrigen Wege aus SPEC-386 Nr. 2 — die IAM-Module, die sie
  anbieten, entstehen in `wave-005-iam`. Träger ist die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md),
  Trigger: Start des Slice, der den ersten Organisationsbefehl bzw. den jeweiligen Weg baut, spätestens Start dieser
  Welle.
- Löschen teilnehmerpflichtiger Typen (Identität) unter aktivem Modell — `delete` weist sie weiter mit
  `POLICY_UNAVAILABLE` ab (§3 Schritt 4), weil ihr IAM-Modul den Löschweg führt. Träger ist dieselbe Roadmap-Zeile,
  Trigger: Start des Slice, der das Löschen einer Identität über ihr IAM-Modul baut, spätestens Start dieser Welle.
- Prozessbefehle `ASSIGN_ROLE` und `END_ASSIGNMENT` —
  [Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Sperrwahl bestimmt für die drei Operationen die Sperrart aus Modell, Regelständen und Lesewegen: eine
      Relation eines Wegs oder eines Lesewegs und das Löschen eines Objekts mit rechterelevanten Attributen oder
      Relationen ergeben `ADVANCE`, eine übrige Relation `SHARED`. Fälle in `blf-engine`, rot unter konstantem
      Sperrmodus und unter Wegfall einer Quelle.
- [x] Die drei Operationen halten die Reihenfolge nach SPEC-440 Nr. 5 mit `RightsChangeGuard`. Eine Abweisung nach
      SPEC-386 Nr. 5 hinterlässt keine Teilmutation und schreibt ihr Audit getrennt; die Prüfung der Rechte erreicht
      keine Abweisung der Versions- oder Wächterprüfung.
- [x] `make durchstich` belegt je Operation einen zulässigen Fall mit Objekt bzw. Relation, Outbox und Audit, bei
      den Relationsbefehlen mit Aufträgen (das Löschen erzeugt keinen, §3), und einen abgewiesenen zu eigenen Gunsten
      mit unverändertem Bestand und Audit `REJECTED`, darunter das Löschen einer Relation, das ein Verbot des
      Handelnden entfallen lässt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ObjectComponent` (`delete`, `createRelation`, `deleteRelation`), `ObjectMutationRights` | update | Vorbereitung, Sperre und Abgleich wie beim Objektbefehl statt `checkActiveModel` |
| `EngineObjectWriter` (`prepareDeletion`, `prepareRelation`) | update | Relationsarten des Löschens aus den Deklarationen des Typs; Mandantenbereich der Lesetransaktion |
| `ObjectMutationCommandRightsTest` (`blf-engine`) | neu | Liefer-Punkte 1 und 2 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ |
| `MutationRightsPostgresTest`, `MutationRightsFixture`, `MutationRightsModel` (Durchstich) | update | Liefer-Punkt 3; das Modell bekommt `object.delete`, `relation.delete` und zwei Verbote |
| `MutationModelComparison` (`blf-policy`) | update (KDoc) | Das KDoc an `outside` nennt gelöschte Objekte nach `SPEC-386` Nr. 4 e) (Entscheidung F-1 unten); der Code bleibt |
| `MutationModelComparisonTest` (`blf-policy`) | update | zwei Fälle: gelöschtes Objekt mit Verbot gegen den Handelnden zählt nicht als `x`, als Quelle und als Ziel einer Regel (R3, X3) |
| `spec/specification.md` | update | `SPEC-386` Nr. 4 e) und Zeile der Historie (Entscheidung F-1) |
| `harness/sensors/durchstich.md` | update | die sechs neuen Fälle von `make durchstich` (Code-Review F-5) |

`ModelRightsChangeGuard` bleibt unverändert: Kein Fall verlangte eine Änderung dort (Schritt 17 des Abgleichs).

**Abgleich vor dem Code** (Stand `9a47d8c42`). `delete`, `createRelation` und `deleteRelation` rufen `commandAccess`
ohne Vorbereitung: Der Rechtezähler ist immer `SHARED`, der Guard öffnet nicht, und bei aktivem Modell weist
`checkActiveModel` mit `POLICY_UNAVAILABLE` ab. `ObjectMutationRights.prepare` nimmt allein `ObjectWriteChange`
(Anlegen, Ändern); `check` leitet die Relationen aus dem Objekt nach der Änderung ab und setzt ein Objekt nach der
Änderung voraus. `ModelRightsChangeGuard`, `MutationReadView` und `MutationModelComparison` führen ein Objekt ohne
Nachherbild und eine Relation ohne Nachherstand schon: Das Nachherbild lässt beide weg, und ein gelöschtes Objekt
zählt wie ein angelegtes nicht als `x`. Ein Bedarf an Änderung dort zeigt erst ein Fall; ohne ihn fällt die Zeile aus
der Tabelle (Schritt 17).

**Vorgehen.**

1. `ObjectMutationRights` bekommt `prepareDeletion(tx, tenantId, typeId, relationTypes)` und
   `prepareRelation(tx, tenantId, relationTypeId)` über dieselbe Bestimmung wie `prepare`. `ADVANCE` ergibt eine
   Relationsart eines Wegs des Modells oder eines Lesewegs der aktiven Regelstände, beim Löschen außerdem jedes
   rechterelevante Attribut des Typs. Die Relationsarten des Löschens sind die deklarierten des Typs, ausgehend
   (`relationDefinitions`) und eingehend (`deletionDeclarations`). Die Wahl folgt den Deklarationen, nicht dem
   gespeicherten Bestand: Vor der Sperre gelesene Daten können sich bis zu ihr ändern, die Deklarationen nicht.
   SPEC-386 Nr. 6 verlangt die Erhöhung für jede Transaktion, die einen solchen Wert ändert; eine Erhöhung darüber
   hinaus serialisiert nur.
2. `ObjectComponent` führt die drei Operationen über `plannedMutation` wie Anlegen und Ändern: Sperre im vorbereiteten
   Modus, Abgleich der Stände, `RightsChangeGuard.open` in `commandAccess` vor dem ersten Lesen. An der Stelle von
   `checkActiveModel` steht bei gebundener Prüfung `RightsChangeGuard.check` mit dem geplanten Delta (SPEC-440 Nr. 5
   k)): beim Löschen das Objekt mit Vorherbild und ohne Nachherbild und jede entfernte Relation (ein- und ausgehend),
   bei `createRelation` die neue Relation, bei `deleteRelation` die entfernte. Ohne Änderung (bestehende Relation,
   SPEC-440 Nr. 2 e)) prüft `createRelation` nicht. Entfernte Relationen tragen ihren Ruhenszustand aus
   `RestrictedRelationSource` wie beim Ändern. Ohne gebundene Prüfung bleibt `checkActiveModel`.
3. Nach der Prüfung schreiben die Operationen mit dem geprüften Schreibkontext (Handelnde mit `checked`, Urheber) und
   tragen `rightsChange` in die Audit-Ereignisse der Wirkung und der Abweisung (SPEC-386 Nr. 2).
4. Teilnehmerpflichtige Typen weist `delete` weiter mit `POLICY_UNAVAILABLE` ab (Identität; Träger: Zeile
   `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) mit Trigger, §1).

**Fälle je Liefer-Punkt** (die Erwartung folgt der genannten Spec-Stelle, nicht der Ausgabe):

| Liefer-Punkt | Fall | Stelle | Rot unter |
|---|---|---|---|
| 1 | Relation eines Wegs, eines Lesewegs, übrige Relation; Löschen mit rechterelevantem Attribut, mit ausgehender bzw. eingehender rechterelevanter Relationsart, ohne beides | `ObjectMutationCommandRightsTest` (`blf-engine`), Sperrmodus am Rechtezähler | konstanter Modus; Wegfall von Modell-Relationen, Lesewegen, Attributen, ausgehenden oder eingehenden Deklarationen |
| 2 | Reihenfolge je Operation: Sperre, Mandant, Teilnehmer, Principal, Guard öffnen vor dem ersten Lesen, Version und `MutationGuard` vor der Rechteprüfung, Schreiben danach | `ObjectMutationCommandRightsTest` | Prüfung vor Version bzw. `MutationGuard`; Öffnen nach dem Lesen |
| 2 | Abweisung zu eigenen Gunsten je Operation: kein Objekt-, Relations-, Outbox-, Ledger- oder Teilnehmereintrag, Audit `REJECTED` mit `rightsChange` | `ObjectMutationCommandRightsTest` | Prüfung entfällt; Wirkung vor der Prüfung; Audit ohne `rightsChange` |
| 2 | Geplantes Delta an den Guard: Objekt ohne Nachherbild und alle entfernten Relationen, neue Relation, entfernte Relation mit Ruhenszustand; bestehende Relation ohne Prüfung | `ObjectMutationCommandRightsTest` | Delta ohne Relationen; Ruhenszustand fest; Prüfung ohne Änderung |
| 2 | Wirkung mit geprüftem Schreibkontext und `rightsChange` | `ObjectMutationCommandRightsTest` | Schreibkontext vor der Prüfung |
| 3 | Je Operation zulässig (Relation an eine andere Identität bzw. Objekt ohne Weg zum Handelnden) mit Bestand, Auftrag, Outbox, Audit `EXECUTED`, und abgewiesen zu eigenen Gunsten mit unverändertem Bestand und Audit `REJECTED`; `deleteRelation` lässt ein Verbot des Handelnden entfallen | `MutationRightsPostgresTest` (`make durchstich`) | — (Durchstich; die Mutationen laufen in `blf-engine`) |
| 1 | Sperrwahl im Bereich des Mandanten | `ObjectMutationCommandRightsTest` | Wegfall der Bereichsprüfung |
| 2 | Ohne gebundene Prüfung weist ein aktives Modell die drei Operationen mit `POLICY_UNAVAILABLE` ab | `ObjectMutationCommandRightsTest` | Wegfall von `checkActiveModel` |

Das zulässige Löschen im Durchstich belegt keinen Auftrag: Ein anderes Objekt liest das gelöschte allein über eine
eingehende Relation, und eine solche weist das Löschen mit `OBJECT_REFERENCED` ab (SPEC-125); das gelöschte Objekt
selbst bekommt keinen. Aufträge belegen die beiden zulässigen Relationsbefehle.

**Mutationen** (Wegwerfkopie auf `7c4ff35d5`; Sensor: `ObjectMutationCommandRightsTest`, `ObjectMutationRightsTest`,
`ObjectMutationRightsOrderTest`; „rot durch“ nennt einen der roten Fälle):

| # | Mutation | Ergebnis | rot durch |
|---|---|---|---|
| M01 | Sperrart konstant `SHARED` | rot | Sperrwahl Relationsbefehl, Löschen |
| M02 | Sperrart konstant `ADVANCE` | rot | Sperrwahl Relationsbefehl, Löschen |
| M03 | Wege des Modells fallen aus der Relationsmenge | rot | Sperrwahl Relationsbefehl, Löschen |
| M04 | Lesewege der Regelstände zählen nicht | rot | Sperrwahl Relationsbefehl |
| M05 | Löschen ohne rechterelevante Attribute | rot | Sperrwahl Löschen |
| M06 | Löschen ohne ausgehende Relationsarten | rot | Sperrwahl Löschen |
| M07 | Löschen ohne eingehende Relationsarten | rot | Sperrwahl Löschen |
| M08 | Relationsbefehl ohne seine Relationsart | rot | Sperrwahl Relationsbefehl |
| M09, M10 | Bereichsprüfung der Sperrwahl fehlt (Löschen, Relationsbefehl) | rot | Sperrwahl im Bereich des Mandanten |
| M11–M13 | Komponente übergeht die Vorbereitung (`delete`, `createRelation`, `deleteRelation`) | rot | Reihenfolge der zulässigen Operationen |
| M14, M16, M18 | Rechteprüfung vor `MutationGuard` (je Operation) | rot | Abweisung des `MutationGuard` endet vor der Rechteprüfung |
| M15, M17 | Rechteprüfung vor der Versionsprüfung (`delete`, `deleteRelation`) | rot | veraltete Version endet vor der Rechteprüfung |
| M19–M21 | Rechteprüfung entfällt (je Operation) | rot | Abweisung hinterlässt allein ihr Audit |
| M22 | `createRelation` prüft auch ohne Änderung | rot | bestehende Relation prüft nicht |
| M23–M25 | Schreiben mit ungeprüftem Kontext (je Operation) | rot | Delta-Fall der Operation |
| M26, M27 | Wirkungsaudit ohne `rightsChange` (Löschen; Relationsbefehle) | rot | Delta-Fall der Operation |
| M28 | Delta ohne Relationen | rot | Delta-Fälle aller drei Operationen |
| M29 | Ruhenszustand der entfernten Relation fest `false` | rot | Löschen, Entfernen einer Relation |
| M30 | neue Relation mit vertauschten Enden | rot | Anlegen einer Relation |
| M31 | gelöschtes Objekt fehlt im Delta | rot | Löschen; Abweisung nennt die Attribute |
| M32 | Abweisungsaudit ohne Attribute des gelöschten Objekts | rot | Abweisung des Löschens nennt die Attribute |
| M33 | Abweisung ohne `rightsChange` | rot | Abweisung hinterlässt allein ihr Audit |
| M34 | ohne gebundene Prüfung kein `checkActiveModel` | rot | ohne gebundene Prüfung weist ein aktives Modell ab |
| M35 | Mandantenprüfung der Objekte im Delta entfällt | grün, äquivalent | — |
| M36 | geprüfte Handelnde werden nicht markiert | rot | Delta-Fälle aller drei Operationen |
| M37–M39 | Schreiben vor der Rechteprüfung (je Operation) | rot | Reihenfolge; Abweisung hinterlässt allein ihr Audit |

Nach dem Code-Review (Wegwerfkopie auf `da9f44b27`; R3 mit `MutationModelComparisonTest`, die übrigen mit den Fällen
oben):

| # | Mutation | Ergebnis | rot durch |
|---|---|---|---|
| R3 | gelöschte Objekte zählen als `x` | rot | gelöschtes Objekt mit Verbot gegen den Handelnden zählt nicht als `x` |
| X3 | die Ziel-Prüfung vergleicht gelöschte Objekte (Wegwerfkopie auf `50b4786f6`) | rot | gelöschtes Objekt zählt auch als Ziel nicht als `x` |
| R1 | der `catch` in `plannedMutation` wirft `Replayed` weiter | rot | Wiederholung liefert das aufgezeichnete Ergebnis |
| R9 | `plannedMutation` liest keine Wiederholung | rot | Wiederholung liefert das aufgezeichnete Ergebnis |
| R6, R7, R8 | `createRelation`, `deleteRelation`, `delete` lesen die Wiederholung nicht | rot | Wiederholung, je an der eigenen Operation |
| R6a, R7a, R8a | dieselben lesen ein anderes Ergebnis (Version 0) | rot | Wiederholung, je an der eigenen Operation |

Der Fall zu R3 nutzt `exists`: Ein Vergleich auf einem Attribut des gelöschten Objekts ist nachher unbestimmt, und
ein unbestimmter Wert lässt ein Verbot greifen (`MutationCondition.certain`); mit einem Vergleich bleibt R3 grün.

M35 ist auf jedem Pfad der Komponente äquivalent: Jedes Objekt im Delta liest `delete` in der Transaktion des
Mandanten (`prepareObjectRemoval`), und die Relationsbefehle geben kein Objekt. Die Prüfung sichert den Aufruf von
`check` außerhalb der Komponente ab. Das Öffnen des Guards vor dem ersten Lesen liegt in `commandAccess`, das der Slice
unverändert lässt; der Reihenfolgefall hält es je Operation, und M11 bis M13 zeigen ihn rot, sobald es entfällt.

**Gegen die Kriterien im Bezug.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
„Negative (eigene Vorteile)“: Der Slice hält es für die Relation eines Wegs an den drei Operationen samt „dieselbe
Änderung für eine andere Person gelingt“; Gruppenmitgliedschaft, Vorgesetztenverhältnis, Abteilungsattribut, zweiter
Principal und Dienstidentität belegt
[Slice 322](../in-progress/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md) an denselben
Operationen (§1).
„Negative (Beziehung)“ (Änderung ohne Erlaubnis) hält die Autorisierung in Schritt e), die der Slice nicht ändert und
deren Abweisung der Rechteprüfung vorausgeht.
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary“ (Versionskonflikt)
belegt der Reihenfolgefall mit veralteter Version an `delete` und `deleteRelation`; „Boundary (Relation löschen)“ und
„Boundary (Löschen)“ belegt der Durchstich unter aktivem Modell; „Negative (Löschen)“ (`OBJECT_REFERENCED`) steht in
Schritt h) vor der Rechteprüfung und bleibt bei den bestehenden Fällen der Objektports. Die übrigen Kriterien beider
Anforderungen (Löschumfang, Restore, Konten, Ablage, Aktivierung, Mandant) hängen an Schritten, die der Slice nicht
ändert.

**Entscheidung (gelöschtes `x`, Review F-1).** Der Architect hat SPEC-386 Nr. 4 e) präzisiert: Ein in der Änderung
gelöschtes Objekt zählt nicht als `x`, auch nicht mit einem Verbot gegen den Handelnden; die über seine entfernten
Beziehungen oder über berechnete Werte aus ihm betroffenen übrigen `x` vergleicht das Framework nach Nr. 4 d) und f).
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bleibt unverändert: Sie entscheidet den Vergleich
vorher und nachher, die Menge der `x` legt die Spezifikation fest. Das entspricht dem gebauten
`MutationModelComparison`.

Verlangter Fall (`MutationModelComparisonTest`, `blf-policy`, `make test`): Ein Verbot gegen den Handelnden trifft
vorher sicher am Objekt `y` zu, über eine Bedingung auf `resource.*` und ohne Weg über eine Beziehung von `y`. Der
Handelnde löscht `y`, und `y` hat keine Beziehung auf einem Weg zu ihm. Erwartet: kein Vorteil. Rot unter R3 des
Reports (gelöschte Objekte zählen als `x`); die Gegenrichtung (ein über eine entfernte Beziehung erreichtes `x`
verliert ein Verbot, abgewiesen) hält der abgewiesene Löschfall in `MutationRightsPostgresTest`.

**Träger der Sperrwahl außerhalb des Ports (Review F-7).** Dass Löschen und Relationsbefehle den Modus nicht über
`ObjectWriter.prepare` bestimmen (SPEC-440 Nr. 5 a) und Nr. 6 a)), bestand vor dem Slice und bleibt hier unentschieden.
Träger ist die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md), Trigger: Start des Slice, der Löschen oder
Relationen über `ObjectWriter` aus einem führenden Modul schreibt, spätestens Start dieser Welle.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 291 liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Löschen eines Objekts verlangt eine eigene Bestimmung der
  betroffenen Relationen, die die Vorschau nicht liefert; dann trägt ein eigener vorgelagerter Slice sie.
- `in-progress` → `open` (blockiert): Die Spezifikation legt das Vorherbild einer gelöschten Relation für den Vergleich
  nicht fest; dann entscheidet der Architect zuerst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` und `make durchstich` sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Löschen eines Objekts mit vielen Relationen überschreitet die Aufwandsgrenze nach SPEC-386 Nr. 5 und wird
  abgewiesen, obwohl kein Vorteil entsteht. — **Ausgang:** weiter offen: Jede entfernte Relation geht in das Delta,
  abgewiesen wird erst ein Objekt mit Relationen in der Größenordnung von `POLICY_CHANGE_CHECK_EFFORT` (100000),
  fail-closed mit `POLICY_LIMIT_EXCEEDED`; einzelnes `deleteRelation` vor dem Löschen bleibt als Weg (Code-Review
  F-8). Gemessen hat es niemand. Register `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (3×), Träger
  [slice-359](../open/slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md) mit Trigger „ein Lauf
  oder ein Betreiber meldet `POLICY_LIMIT_EXCEEDED` für eine Änderung ohne Vorteil, spätestens Start von
  `wave-005-iam`“.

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

- **Was hat funktioniert:** Die drei Operationen laufen über dieselbe Vorbereitung, Sperre und Prüfung wie der
  Objektbefehl aus slice-291; der Abgleich vor dem Code zeigte, dass `ModelRightsChangeGuard` und `MutationReadView`
  ein Objekt ohne Nachherbild und eine Relation ohne Nachherstand schon führen, und der Guard blieb unverändert. Die
  Mutationsproben des Implementers (M01 bis M39, R1 bis R9, X3) und die eigenen Proben der Verifikation (V1 bis V5, D1
  im Durchstich) sind rot bis auf M35, äquivalent mit Begründung in §3.
- **Was ging anders als geplant:** Der Plan entschied die Lesart zum gelöschten `x` selbst, obwohl §4 für die
  verwandte Lücke den Architect vorsah (F-1); der Architect präzisierte `SPEC-386` Nr. 4 e), danach brauchte es zwei
  Fälle in `blf-policy`, die der Plan als unverändert führte (V-2). Drei Korrekturen nach dem ersten Review erzeugten je
  den nächsten Befund (F-6 → N-3 und N-4, F-1 → N-1, F-4 → N-2). Der Teil von F-5 zur Bindung der Zeile in
  `harness/README.md` war ein Fehlbefund des Reviewers.
- **Doku-Update:** `SPEC-386` Nr. 4 e) mit Zeile in der Historie; `harness/sensors/durchstich.md` beschreibt die sechs
  neuen Fälle. Kein öffentlicher Port ändert seine Signatur.
- **Review:** [Code](../../../reviews/2026-12-11-slice-321-code.md) (HIGH 0, MEDIUM 6, INFO 3) ·
  [Nachschau](../../../reviews/2026-12-11-slice-321-code-r2.md) (HIGH 1, MEDIUM 2, LOW 1, INFO 1). Finding-Klassen Code:
  Lesart einer Spec-Lücke im Plan statt beim Architect, ohne Fall · Neu erreichbarer Pfad ohne Fall · Benannter Rest
  ohne Träger · Zirkelverweis zwischen Slices · Sensor-Beschreibung nicht mit den Fällen nachgezogen · Kommentar sagt
  mehr als der Code · Spezifizierter Port deckt den Weg nicht · Risiko ohne Messung · DoD-Wortlaut und Fall weichen ab.
  Finding-Klassen Nachschau: Konjunktiv über die verworfene Alternative im Kommentar · Umfang in Ziel und DoD
  verschieden nach Umplanung · Kommentar sagt mehr als der Code · Kotlin-Zeile über 120 Zeichen · Spec-Ausnahme ohne
  Fall in der zweiten Schleife.
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-321-verifikation.md) (LOW 2); DoD erfüllt,
  Merge-blockierend: nein; Auflagen A-1 bis A-4. Finding-Klassen: Kopf des Plans nach Spec-Präzisierung nicht
  nachgezogen · Datei-Tabelle nach Review-Befund nicht nachgezogen.
- **Belege mit Commit:** Auf `82e29d797` (Merge `440765859` von `main` und Stempel-Commit) liefen `make gates` (Exit 0,
  73 s) und nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
  `make durchstich` (Exit 0, 378 Fälle, 516 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 66 s) und
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 51 s), je ohne Fehlschlag (Verifikation, Eigene Läufe). Die
  Closure-Commits ändern allein Dokumente unter `docs/` und `AGENTS.md` sowie, was `make gates` schreibt, `stempel/`.
- **Notizen mit Ausgang:**
  - F-1: behoben; `SPEC-386` Nr. 4 e) präzisiert, Fall in `MutationModelComparisonTest` unter R3 rot.
  - F-2, F-6: behoben laut Nachschau (Wiederholungsfall, KDoc der Sperrwahl).
  - F-3: Träger ist die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md), je mit Trigger (§1).
  - F-4, N-2: behoben;
    [slice-322](../in-progress/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md) trägt die
    Relationsbefehle und das Löschen, Liefer-Punkt 3 auch den Wegfall eines Verbots über zweiten Principal und
    Dienstidentität.
  - F-5: Sensor-Beschreibung behoben; der Teil zur Zeile in `harness/README.md` entfällt als Fehlbefund (Nachschau).
  - F-7: Träger ist die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) mit Trigger (§3).
  - F-8: weiter offen, Träger
    [slice-359](../open/slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md) (§6, Auflage A-2).
  - F-9: geschlossen ohne Befund; die Ausnahme des Löschens bei den Aufträgen folgt aus der Spezifikation
    (Verifikation).
  - N-1, N-3, N-4, N-5: behoben in `50b4786f6`, N-5 mit Fall unter X3 rot.
  - V-1, V-2: behoben in dieser Closure (Kopf, Datei-Tabelle in §3; Auflage A-1).
- **Steering-Loop-Eintrag (geschärfte Regel):** Ändert ein Lauf, was ein Target fährt, zieht er außer der Zeile in
  `harness/README.md` §Sensors auch die Sensor-Beschreibung unter `harness/sensors/` nach, auf die sie zeigt —
  liegt in `AGENTS.md §4 Quality Gates`.
  Auslöser: `BEO-ALL/target-zeile-hinter-dem-inhalt`, verkörpert in AGENTS.md §4 und doch wieder aufgetreten, nach
  dem Reviewer das dritte Mal (slice-291 F-5, slice-328 F-19, slice-321 F-5), zweimal an der Sensor-Beschreibung von
  `make durchstich`; die Regel nannte allein die Zeile.
  Ein Gate hält sie nicht: Ob eine Beschreibung die Fälle eines Targets nennt, liest das Review.
- **Beobachtungs-Register:** `BEO-ALL/target-zeile-hinter-dem-inhalt`
  ([F-5](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-321.md); verkörpert, geschärft) ·
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` ([F-6, N-1, N-3 und zwei KDocs aus dem
  Durchgang](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-321.md)) ·
  `BEO-ALL/korrektur-erzeugt-neue-luecke` ([F-6 → N-3, N-4; F-1 → N-1; F-4 →
  N-2](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-321.md)) ·
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`
  ([F-8](../observations/BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/evidence/slice-321.md); 3×, geplant: slice-359)
  · `BEO-ALL/tragende-stelle-ohne-fall` ([F-2,
  N-5](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-321.md)) · `BEO-ALL/spec-luecke-ohne-traeger`
  ([F-1](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-321.md)) ·
  `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` ([F-3,
  F-4](../observations/BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt/evidence/slice-321.md)) ·
  `BEO-ALL/dod-wortlaut-hinter-dem-ziel`
  ([N-2](../observations/BEO-ALL/dod-wortlaut-hinter-dem-ziel/evidence/slice-321.md)) ·
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen`
  ([N-4](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-321.md)) ·
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`
  ([V-1](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/evidence/slice-321.md)) ·
  `BEO-ALL/plan-tabelle-neben-dem-code`
  ([V-2](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-321.md)) ·
  `BEO-ALL/zugesagte-handlung-ohne-port`
  ([F-7](../observations/BEO-ALL/zugesagte-handlung-ohne-port/evidence/slice-321.md)) · neu
  `BEO-ALL/befund-behauptet-fehlen-ohne-blick-auf-den-ausgangsstand` ([F-5,
  Fehlbefund](../observations/BEO-ALL/befund-behauptet-fehlen-ohne-blick-auf-den-ausgangsstand/evidence/slice-321.md);
  1×) · neu `BEO-ALL/praefixloser-verweis-auf-ein-geschwister-bricht-beim-move`
  ([Move](../observations/BEO-ALL/praefixloser-verweis-auf-ein-geschwister-bricht-beim-move/evidence/slice-321.md); 1×).
  Ohne Register-Eintrag: F-9 (geschlossen ohne Befund). Lese-Schritt: Mit diesem Slice erreicht allein
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` 3× (slice-001, slice-036, slice-321). Eine Prozessregel verkörpert
  sie nicht, sie ist ein ungemessenes Produktrisiko; ihr Ausgang ist `geplant` mit slice-359, und sie wandert in die
  Steering-Loop-Einträge der Closure von [wave-004-kern](../wave-004-kern.md). Die übrigen Klassen lagen schon über der
  Schwelle oder bleiben darunter.
- **Folge-Slices:** [slice-359](../open/slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md) (ohne
  Welle). [slice-322](../in-progress/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md) kann
  starten, sein Trigger ist dieser Slice in `done/`.
- **Risiken aus §6:** eines, weiter offen mit Register und Träger slice-359, siehe §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Objektpfad von
`blf-engine` und im Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.
