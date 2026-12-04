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

- [ ] Typregistratur: Laden über `ServiceLoader`, Prüfung der Deklarationen, Referenzen und geschlossenen Mengen, Fehler
      mit Feldpfad; Fall je Fehlerart (Negative) und je Datentyp nach `SPEC-254`.
- [ ] Snapshot-Ableitung und Versionskennung deterministisch (zwei Läufe, gleiche Bytes) und `SnapshotComparator` nach
      `SPEC-255` Nr. 3; `SchemaQueryPort` steht in `blf-api` und ist von `blf-catalog` umgesetzt, Fall je Operation.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
- Contract-Szenarien von `SchemaQueryPort` im Testkit: `SPEC-255` Nr. 5 nennt keine; der Nachweis ist `E2E-037`
  (`SPEC-085`), die Fälle je Operation stehen in den Tests von `blf-catalog`.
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
  der Zeile `wave-004-kern` der [Roadmap](roadmap.md), Trigger: Start des ersten Slice mit Code in
  `blf-engine` oder `blf-rules`, der einen Wert der Datentypen `DECIMAL`, `DATE`, `DATETIME`, `ENUM` oder `LIST` prüft;
  mit ihm entfallen Konstruktor und Sicht.
- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Die Erweiterung (`SPEC-253` Nr. 8, 9) und die Kennzeichnungen verlängern den Slice; sprengt das die Aufwandsgrenze,
  geht die Erweiterung in einen eigenen Slice, nie ohne Träger — **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Die drei Kopien des `DeclarationReader` aus `slice-144` bleiben stehen, wenn die Tests der Typartefakte nicht auf die
  Registratur umgestellt werden (Trigger der Zusammenführung, `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt`) —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
