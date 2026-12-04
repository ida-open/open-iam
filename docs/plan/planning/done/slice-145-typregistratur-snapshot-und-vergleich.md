# Slice slice-145: Typregistratur, Snapshot-Ableitung und Vergleich in `blf-catalog`, `SchemaQueryPort`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code);
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) (Scope);
[ADR-0002](../../adr/0002-code-first-objektmodell.md), [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md).

**Berührte Spec-Stellen:** `SPEC-253` · `SPEC-254` · `SPEC-255` · `SPEC-002` · `SPEC-428` · `SPEC-279`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-145`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-catalog` lädt Typmodule aus dem Classpath, prüft sie (`TYPE_REGISTRATION_INVALID` mit Feldpfad), leitet
je Typ den Snapshot deterministisch ab, bildet seine Versionskennung und stellt die Snapshots als unveränderlichen Satz
bereit; der Vergleich zweier Snapshots ist eine eigene Funktion (`SnapshotComparator`), und `SchemaQueryPort` steht in
`blf-api` und ist umgesetzt (`SPEC-255`). Zur Deklaration, die die Registratur prüft, gehören die Erweiterung eines
Framework-Typs und ihre Zusammenführung (`SPEC-253` Nr. 8 und 9: `@ExtendsType` steht in `blf-api`, die Prüfungen von
Nr. 8 c) und d) laufen in der Registratur, der erweiterte Typ ergibt einen Snapshot) und die Kennzeichnungen nach Nr. 10
d) und Nr. 12 d) (die Registratur weist sie an jedem anderen als dem genannten Typ ab und hält sie als eigene Sicht
neben den Snapshots). Die Typregistratur ist gegen die Typartefakte von `slice-144` und ein Testtypmodul geprüft. Die
Tests der drei Typartefakte stützen sich dann auf die Registratur statt auf die drei Kopien des `DeclarationReader` aus
`slice-144`; er entfällt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ableitung der Schemadatei und ihr Format (`SPEC-256`, `SPEC-470`) — `wave-003-persistenz`.
- Der Aufruf in der Initialisierung (`FrameworkLifecycle`, `SPEC-428` Nr. 3 b)) — Umsetzung in `wave-004-kern`; hier die
  Funktionen, die sie ruft.
- Die Paket- und Allowlist-Verträge des Katalogs — vorhanden bzw. `wave-004-kern`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Typregistratur: Laden über `ServiceLoader`, Prüfung der Deklarationen, Referenzen und geschlossenen Mengen, Fehler
      mit Feldpfad; Fall je Fehlerart (Negative) und je Datentyp nach `SPEC-254`.
- [x] Snapshot-Ableitung und Versionskennung deterministisch (zwei Läufe, gleiche Bytes) und `SnapshotComparator` nach
      `SPEC-255` Nr. 3; `SchemaQueryPort` steht in `blf-api` und ist von `blf-catalog` umgesetzt, Fall je Operation.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: `Schema.kt` | neu | `SchemaSnapshot` mit `version`, `propertyDefinitions`, `relationDefinitions` (`SPEC-002`, `SPEC-255` Nr. 1), `DataType`, `Pseudonymization` und `SchemaQueryPort` (`SPEC-255` Nr. 5); die Sicht `attributes` ist unveränderlich |
| `blf-api`: `Catalog.kt`, `Types.kt`, `Errors.kt` | update | `SchemaSnapshot` zieht nach `Schema.kt`; `@ExtendsType` (`SPEC-253` Nr. 8 b)); `TYPE_REGISTRATION_INVALID` |
| `blf-catalog`: Paket `types` | neu | Registratur: Laden über `ServiceLoader`, Lesen der Klassen, Prüfung je Klasse und über alle Klassen, Erweiterung und Zusammenführung (`SPEC-253` Nr. 2 bis 4, 8, 9, 12 d)), Kennzeichnungen als eigene Sicht |
| `blf-catalog`: Paket `snapshot` | neu | kanonische Form und Version (`SPEC-255` Nr. 2), `SnapshotComparator` (Nr. 3), `SchemaQuery` als Umsetzung von `SchemaQueryPort` (Nr. 5) |
| `blf-catalog` (Tests, auch ein Java-Record und Java-Klassen) | neu | Happy, Boundary (jede Grenze auf der Gleichheit), Negative nach `SPEC-255` und den Kriterien von [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code); Testtypmodule; Unveränderlichkeit auf jeder Ebene des Snapshots |
| `referenzanwendung`: `TypartefakteTest` und Build-Datei | neu, update | die drei Typartefakte gegen die Registratur, einschließlich der Freigabe zur Erweiterung (`@Extensible`) je Typ; der Test liegt hier, weil die Build-Datei eines Typartefakts allein `blf-api` kennt (`SPEC-076` d)) |
| die drei Typartefakte: `DeclarationReader` und Tests | entfällt, update | die Kopien entfallen; je Test bleibt der `ServiceLoader`-Fall |

- Gelesen: `SPEC-253` Nr. 8, 9 und 12 (Form der Annotationen, öffentliche API von `blf-api`, `max` einer Relation ohne
  Obergrenze fehlt im Snapshot, Grenzen von `@Range` als Dezimaltext). Die Annotationen der Kennzeichnungen und
  ihrer Elemente stehen seit `slice-144` in `blf-api`; `@ExtendsType` fehlte dort und kommt mit diesem Slice, der damit
  [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) trägt. Dazu `SPEC-254`,
  `SPEC-255`, `SPEC-002`, `SPEC-079` (öffentliche API), `SPEC-078` (Port-Contract-Fixtures: `SchemaQueryPort` ist ein
  Driving Port, die Fixtures gelten den Driven Ports) und `SPEC-279` Nr. 1.
- Bestand: `blf-catalog` führte allein die Regelpaket-Katalog-Klassen (`RulePackageCatalog`, `StaticCatalog`,
  `PackageApprovals`); `SchemaSnapshot` stand in `Catalog.kt` als Form mit `attributes` für den Weg der Engine und der
  Regelprüfung. Sie bleibt als zweite Form des Konstruktors und als Sicht `attributes` (Datentypen `TEXT`, `BOOLEAN`,
  `INTEGER`, `UUID`) erhalten, damit Engine, Regelprüfung und Referenzanwendung nicht mit umgebaut werden.

**Benannt statt gebaut:**

- Der Mapper zwischen Typ und `properties` (`SPEC-253` Nr. 5 und Nr. 9, „mehrere Sichten je Typ“) steht in keinem
  Liefer-Punkt der DoD und ist nicht gebaut.
- Die verlangten Typen je IAM-Modul (`SPEC-253` Nr. 11, `TYPE_REGISTRATION_INVALID` mit `typeId` in `parameter`) gehören
  zur Initialisierung (`SPEC-428` Nr. 3 b), `wave-004-kern`); die Registratur nennt die Typen, die sie hat.
- Die Prüfung der Engine gegen alle Datentypen des Snapshots (`SPEC-002`; Happy Path und Boundary zu Instanzen in
  [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)): Die Engine liest `attributes`
  und kennt `DECIMAL`, `DATE`, `DATETIME`, `ENUM` und `LIST` nicht; die Anwendungsfälle der Objekte sind nicht Teil
  dieses Slice.
- Contract-Szenarien von `SchemaQueryPort` im Testkit: `SPEC-255` Nr. 5 nennt keine; die Fälle je Operation stehen in
  den Tests von `blf-catalog`. Die Nachweise `E2E-030`, `E2E-035` und `E2E-037` (`SPEC-085`) sind nicht gebaut; Träger
  ist die Zeile `wave-007-kompositionen` der [Roadmap](../in-progress/roadmap.md), Trigger: Start dieser Welle.
- `schemaVersion` von `ObjectChanged.v2` (`SPEC-465` Nr. 1): `SchemaSnapshot` führt die Version, der
  `OutboxEventWriter` setzt sie nicht; Träger ist die Zeile `wave-004-kern` der
  [Roadmap](../in-progress/roadmap.md), Trigger: Start des Slice, der den `EventWriter` an die Typregistratur bindet.
- Das Verbot, eine Registrierung gegen einen früheren Stand abzuweisen
  ([LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), Negative),
  hält die Form der API: Die Registratur nimmt keinen früheren Stand und ruft den Vergleich nicht.

**Lesarten und Lücken, die der Lauf benennt:**

- Eine Java-Klasse, die kein Record ist, ordnet die Registratur Parameter und Feld nach Stelle und Typ zu
  (`SPEC-253` Nr. 4 g)); haben zwei ihrer Felder denselben Typ, bleibt die Zuordnung offen, und die Klasse ist
  `TYPE_REGISTRATION_INVALID` (`Zuordnung der Konstruktorparameter zu den Feldern nicht eindeutig`). Die Spezifikation
  nennt die Java-Klasse in Nr. 4 g) nicht; die Lesart bleibt, bis der Architect sie bestätigt oder die Namen der
  Parameter (`-parameters`) vorschreibt. Eine Kotlin-Klasse ist davon nicht betroffen (Kennzeichen `kotlin.Metadata`).
- Ein `range` mit anderem Dezimaltext und gleichem Zahlenwert (`1` und `1.0`) ergibt zwei Versionen und im Vergleich
  die kompatible Änderung `range` (`SPEC-255` Nr. 2 und Nr. 3); die Registratur normalisiert nicht.
- Die Fälle `@Size(3, 3)`, `@Range("1", "1")`, `@Decimal(2, 2)`, `typeId`, `relationId` und `attributeId` mit 40 Zeichen
  und Kardinalität `min` gleich `max` halten die Gleichheit der Grenzen; `1.` und `.5` als Grenze von `@Range` sind
  abgewiesen.

**Belege des Implementers** ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)):
`make gates` (Exit 0) und danach nacheinander mit `docker ps` davor `make durchstich`, `make durchstich-keycloak` und
`make durchstich-ganzer-weg`, je Exit 0, gefahren auf `14672e13` (liegt auf `main`; der Stand nach der Einarbeitung des
Code-Reviews und dem Rebase auf `ea55b3cd`). Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf
`main` bis zur Übernahme nicht ändern.

**Mutationen der Einarbeitung des Code-Reviews** (je in einer Wegwerfkopie des Stands vor dem Rebase gefahren, danach
zurückgesetzt, jede mit dem Fall rot, der sie trägt; `57f07b09` und `ed4a6ea3` auf `main` tragen dieselben Dateien in
`blf-catalog`, `iam/types`, `Schema.kt` und `referenzanwendung`, zwischen Vorgänger und Rebase ändert sich keine
davon): `enumValues` ohne Kopie, `attributes` als veränderliche Abbildung (`SnapshotFormTest`, `TypeRegistryTest`);
Wegfall der Mehrdeutigkeitsprüfung der Java-Klasse und des Typvergleichs von Feld und Parameter, `firstOrNull` am
Konstruktor, `LinkageError` nicht gefangen, Wildcard der Liste (`TypeRegistryBoundariesTest`); `decimal` und `max` der
Relation aus der Form (`SnapshotFormTest`, `SnapshotComparatorTest`); `@Extensible` an `role`, `access_offer` und
`account` entfernt (`TypartefakteTest`, je Typ ein Eintrag der Abweichung); `>` zu `>=` bei `@Size`, `@Range` und
`@Decimal`, `<` zu `<=` bei `max` unter `min` einer Relation, `{0,39}` zu `{0,38}` bei `typeId` und `attributeId`, `*`
statt `+` am Nachkommateil; Eindeutigkeit der `attributeId` mit Unterschied der Schreibweise, erster statt zweiter
Name im Pfad, Folgefehler einer Erweiterung und einer Relation; `LockMode.SHARED` zu `NONE` (`SchemaQueryTest`); ein
neues Feld in `PropertyDefinition` ohne Fall in der Merkmalsliste (`SnapshotComparatorTest`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-144`
ebenso (Annotationen und Typartefakte), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert,
liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vergleich (`SPEC-255` Nr. 3) wächst über die Ableitung
  hinaus; er geht in einen Slice danach.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-253` oder `SPEC-255` wird geändert, oder
  [ADR-0002](../../adr/0002-code-first-objektmodell.md) wird abgelöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `SchemaSnapshot(typeId, attributes)` und die Sicht `attributes` bleiben als zweite Form in `blf-api`, die
  Referenzanwendung baut `identity` weiter in ihr — **Ausgang:** weiter offen; Träger ist der Halbsatz zu `slice-145` in
  der Zeile `wave-004-kern` der [Roadmap](../in-progress/roadmap.md), Trigger: Start des ersten Slice mit Code in
  `blf-engine` oder `blf-rules`, der einen Wert der Datentypen `DECIMAL`, `DATE`, `DATETIME`, `ENUM` oder `LIST` prüft;
  mit ihm entfallen Konstruktor und Sicht.
- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** entfallen; weder Review noch Verifikation nennen die Größe
  als Befund, der Slice blieb in einem Lauf, die Klasse bekommt keine Datei und bleibt bei 2×.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten; Attributform, Dezimaltext und zusätzliche Abweisungen (Review F-6, F-11, F-12)
  schloss der Spezifikations-Nachzug `591484ee`; die Java-Lesart (Verifikation V-2) ist weiter offen, Träger:
  Spezifikations-Nachzug zu `SPEC-253` Nr. 4 g) (Architect), Trigger: seine Entscheidung zu Namen über `-parameters`,
  Stelle wie bei Kotlin oder allein Records; Register: `BEO-ALL/spec-luecke-ohne-traeger`.
- Die Erweiterung (`SPEC-253` Nr. 8, 9) und die Kennzeichnungen verlängern den Slice; sprengt das die Aufwandsgrenze,
  geht die Erweiterung in einen eigenen Slice, nie ohne Träger — **Ausgang:** entfallen; Erweiterung und
  Kennzeichnungen sind in diesem Slice gebaut (`TypeExtensionTest`, `TypeMarkingsTest`, `TypartefakteTest`), die
  Aufwandsgrenze hielt.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten; Review F-3 und F-10 sowie Verifikation M01 bis M28 (alle rot) hält jede Sicherung, bis auf
  den Zweig `? extends` der Listen (F-15, INFO): weiter offen, Träger: das Register,
`BEO-ALL/tragende-stelle-ohne-fall`.
- Die drei Kopien des `DeclarationReader` aus `slice-144` bleiben stehen, wenn die Tests der Typartefakte nicht auf die
  Registratur umgestellt werden (Trigger der Zusammenführung, `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt`) —
  **Ausgang:** entfallen; die drei Kopien sind entfernt, die Tests der Typartefakte stützen sich auf die Registratur
  (Verifikation, `git grep`). Die Klasse trat in anderer Form wieder auf (V-1, `schemaVersion`), siehe §7.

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review, Verifikation, Einarbeitung und Planner sind „gleiche Maschine, anderer Kontext“
(`modul-08-agentenrollen.md`): Subagenten desselben Kontexts der Maschine `open-iam-w1`, kein zweiter Mensch und keine
zweite Maschine.

- **Ergebnis:** `blf-catalog` lädt Typmodule über `ServiceLoader`, prüft sie (`TYPE_REGISTRATION_INVALID` mit
  Feldpfad, ganz oder gar nicht), nimmt die Erweiterung eines Framework-Typs (`@ExtendsType`) und die Kennzeichnungen
  nach `SPEC-253` Nr. 8, 9 und 12 d) auf und leitet je Typ den Snapshot mit Versionskennung ab (`SPEC-255` Nr. 2,
  `SPEC-259`); `SnapshotComparator` vergleicht nach `SPEC-255` Nr. 3, `SchemaQueryPort` steht in `blf-api` und ist als
  `SchemaQuery` umgesetzt. Die drei Kopien des `DeclarationReader` entfallen, `TypartefakteTest` prüft die drei
  Typartefakte gegen die Registratur. Bau `f1cb4596`, `9cd532b9`, `2f044750`, `0576bb36`; Einarbeitung des Reviews
  `57f07b09`, `ed4a6ea3`, Stempel `14672e13`; Spezifikations-Nachzug `591484ee`. Review
  [`docs/reviews/2026-12-04-slice-145.md`](../../../reviews/2026-12-04-slice-145.md) (`8328224e`): 0 HIGH, 7 MEDIUM,
  6 LOW, 4 INFO. Verifikation
  [`docs/reviews/2026-12-04-slice-145-verifikation.md`](../../../reviews/2026-12-04-slice-145-verifikation.md)
  (`ac2ec0df`): 0 HIGH, 1 MEDIUM, 3 LOW, 2 INFO; 28 Mutationen, alle rot; Zeilen 1 und 2 der DoD bestätigt.
- **DoD, Stand der Closure:** Zeile 1 und 2 (Liefer-Punkte): bestätigt durch die Verifikation. Zeile 3 (`make gates`),
  4 (Review), 5 (Doku-Update: `docs/referenzanwendung/schema-werkzeuge.md` §9 steht im Ist-Zustand), 6 bis 9: gesetzt,
  belegt durch Review, Verifikation, den Beleg unten und diese Notiz. Keine Zeile hängt an einer `Proposed`-ADR.
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (Verifikation V-5):**
  - Gefahren in dieser Closure in einem Arbeitsbaum außerhalb des Repos (`git worktree`) auf `ac2ec0df` (Vorfahr von
    `origin/main`, sauber vor und nach den Läufen), nacheinander: `make gates`, `make durchstich`,
    `make durchstich-keycloak`, `make durchstich-ganzer-weg`, je Exit 0; `docker ps` vor jedem Lauf und danach ohne
    Container; 05:30 bis 05:37.
  - Der Satz in §3 („Exit 0 auf `14672e13`“) ist damit durch einen Lauf auf einem Stand belegt, der `blf/`, `iam/` und
    `referenzanwendung/` mit den Änderungen von `slice-142` und `slice-150` trägt; der Slice berührt diese nicht.
  - Danach ändert die Closure im Code allein den Namen eines Falls in `SchemaQueryTest` (V-4); `make gates` lief
    darauf erneut, Exit 0 (Stempel im Commit des Falls).
  - Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf dem Hauptzweig bis zur Übernahme nicht
    weiter ändern.
- **Was hat funktioniert:** Die Mutationen von Review (jede Aussage „Fall wird rot“ als Mutation auf dem Stand) und
  Verifikation (28 von 28 rot) fanden, was die Zusage „Fälle je Fehlerart“ nicht trägt: Unveränderlichkeit nur der
  obersten Ebene (F-1), Zuordnung nach Stelle (F-2), Grenzen ohne Gleichheitsfall (F-5). Die Spezifikation schloss die
  Lücken, die der Plan als Lesart benannt hatte (`591484ee`), statt dass der Code sie festlegte.
- **Was ging anders als geplant:**
  - **Review F-1 bis F-5, F-8 bis F-10, F-13, F-16:** behoben vor der Closure (`57f07b09`, `ed4a6ea3`), je mit Fall und
    Mutation.
  - **Review F-6, F-11, F-12:** durch die Spezifikation `591484ee` geschlossen (`SPEC-253` Nr. 2 und Nr. 8 c),
    `SPEC-254` Nr. 1, `SPEC-255` Nr. 2); die Verifikation las sie.
  - **Review F-7:** Träger der zweiten Form von `SchemaSnapshot` ist der Halbsatz „aus `slice-145` weiter offen“ in
    `wave-004-kern`. **F-14, F-15 (INFO):** weiter offen, Träger: das Register
(`BEO-ALL/annahme-ueber-den-compiler-ohne-pruefung`,
    `BEO-ALL/tragende-stelle-ohne-fall`). **F-17:** siehe V-1.
  - **V-1 (MEDIUM):** Der Plan nannte `schemaVersion` nirgends; Roadmap-Zeile `wave-003-persistenz` und Zeile R-44 von
    `CO-008` nannten `slice-145` als Träger. Nachgezogen: Halbsatz in `wave-004-kern` (Schreiber setzt die Version aus
    `SchemaSnapshot.version`, Trigger: Start des Slice, der den `EventWriter` an die Typregistratur bindet), in
    `wave-003-persistenz` gestrichen (`validTo?` bleibt dort mit eigenem Trigger), Geschichtszeile in `CO-008`, Zeile im
    Drift-Log der Roadmap, Bullet in §3.
  - **V-2:** Die Java-Lesart (Klasse ohne Record mit zwei Feldern gleichen Typs ist `TYPE_REGISTRATION_INVALID`) ist
    strenger als `SPEC-253` Nr. 4 g) (nennt allein die Kotlin-Klasse). Weiter offen, §6.
  - **V-3:** `E2E-030`, `E2E-035`, `E2E-037` haben jetzt einen Träger (Zeile `wave-007-kompositionen`, §3), und
    `docs/referenzanwendung/schema-werkzeuge.md` §9 sagt „noch nicht gebaut“ statt „zeigt im Nachweis“.
  - **V-4:** Der Fall heißt jetzt `listTypes und getType liefern denselben Satz, auch nach einer abgewiesenen Anfrage`;
    er belegt, was sein Name sagt. **V-5:** durch den Beleg oben. **V-6:** am Stand der Closure steht keine Zeile über
    120 Zeichen in `src/main` unter `blf/`, `iam/` und `referenzanwendung/` (Zählung in Zeichen über die versionierten
    Dateien); entfallen, `IdentityLifecyclePort.kt` gehört `slice-142`.
- **Steering-Loop-Eintrag:** **Benannte Spec-Lücke:** `SPEC-253` Nr. 4 g) regelt das Lesen allein für die Kotlin-Klasse;
  Java-Klassen ohne Record ohne Lesart (V-2), Träger: Spezifikations-Nachzug (Architect). **Gelernt:** Ein Trigger, der
  `slice-145` als Träger nennt, hängt am Gegenstand, den dessen DoD zusagt; wer einen Slice plant, sucht seine Kennung
  in Roadmap und Carveouts (`git grep slice-<Kennung>`) und nimmt jede Zusage, die ihn nennt, in §1 bis §3 auf oder
  streicht sie dort — sonst trifft der Trigger ein, ohne dass jemand es merkt (V-1, F-17). Das Register zählt die Klasse
  `trigger-nennt-slice-der-ihn-nicht-traegt` mit dieser Closure zum zweiten Mal, `offen`. **Neuer Sensor:** keiner;
  **geschärfte Regel:** keine neu, unter 3×.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-145.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-3, F-10, F-15)
  - `BEO-ALL/randwert-ohne-fall` (F-5)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-13)
  - `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (F-17, V-1; **2×, `offen`**)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-7)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-5)
  - neu `BEO-ALL/unveraenderlichkeit-nur-auf-der-obersten-ebene` (F-1)
  - neu `BEO-ALL/zuordnung-nach-stelle-statt-nach-name` (F-2)
  - neu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (F-4)
  - neu `BEO-ALL/spec-luecke-ohne-traeger` (F-6, F-11, F-12, V-2)
  - neu `BEO-ALL/folgefehler-vor-ursache` (F-8)
  - neu `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (F-9, V-4)
  - neu `BEO-ALL/annahme-ueber-den-compiler-ohne-pruefung` (F-14)
  - neu `BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (F-16)
  - neu `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (V-3)
  - Keine Klasse trifft: `grosse-aenderung-an-der-aufwandsgrenze` (keine Größen-Befunde, §6),
    `kotlin-zeile-ueber-120-zeichen` (V-6 trifft am Stand nicht mehr zu).
  - Schwelle 3: Keine Klasse erreicht mit dieser Closure 3× neu; `wave-002-ports` läuft, der Lese-Schritt gehört in
    ihre Closure (`/close-welle`).
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: `wave-004-kern` (`schemaVersion` aus dem Snapshot, zweite
  Form des Snapshots, Mapper, Typen je IAM-Modul), `wave-007-kompositionen` (`E2E-030`, `E2E-035`, `E2E-037`),
  `wave-003-persistenz` (`validTo?`), der Spezifikations-Nachzug zu `SPEC-253` Nr. 4 g) (Architect) und das Register.
- **Risiken aus §6:** alle mit Ausgang: entfallen die Aufwandsgrenze, die Erweiterung und die drei Kopien des
  `DeclarationReader`; eingetreten die Spec-Lücken (F-6, F-11, F-12 geschlossen durch `591484ee`, V-2 weiter offen mit
  Träger) und die Sicherungen ohne Fall (behoben bis auf F-15); weiter offen die zweite Form von `SchemaSnapshot`
  (Träger `wave-004-kern`).
- **Drei Paarungen:** Anker: keine neue Regel mit Herkunfts-Anker, keine Zeile in `AGENTS.md` oder Reviewer-Skill.
  Folge-Slice: keiner angelegt; Träger sind Wellen, Spezifikations-Nachzug und Register (oben). Register: die 15
  Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
