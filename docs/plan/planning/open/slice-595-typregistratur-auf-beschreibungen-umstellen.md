# Slice slice-595: Typregistratur auf Beschreibungen umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-44](../../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a) und b) ·
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) ·
[ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 1 a) bis f)
und Nr. 2

**Berührte Spec-Stellen:** `SPEC-253` Nr. 1 a) bis c), Nr. 4, Nr. 5, Nr. 7 und Nr. 13 d) bis g) ·
[LH-FA-01.a](../../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung) Nr. 1 ·
`SPEC-995` Nr. 3 · `SPEC-076` i) (Unterpaket `provider`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Typregistratur liest Typmodule ohne Reflection. Schema und Versionen der vorhandenen Typen bleiben gleich,
und eine unvollständige Beschreibung endet mit einem Fehler statt mit einem Attribut im Klartext.

**Herkunft:** [ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
§Folge-Slices; einen Träger gab es bis 2026-12-22 nicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Schnittstelle, Registratur und alle Typmodule müssen in einem Schritt wechseln, sonst
übersetzt das Repo nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Prozessor — [slice-594](slice-594-beschreibung-der-typen-und-prozessor-bauen.md).
- Keine Regel gegen Reflection — [slice-598](slice-598-reflection-nur-in-der-zone-pruefen.md).
- Kein Laden über `ServiceLoader` in der Basiskomposition —
  [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md). Ihr fehlen bis dahin Typen,
  die der Classpath nach `SPEC-283` Nr. 6 d) führt; auf sie zu warten, hielte das native Image auf.
- Kein Weg, der alte Provider weiter annimmt — vor dem ersten Release gibt es keine Installation, die ihn braucht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Gleichheit:** Eine Referenzdatei, geschrieben mit dem heutigen Weg, hält je Typ kanonische Form und Version und
      je ungültiger Deklaration Code und Feldpfad. Der neue Weg trifft sie; abweichen dürfen allein die benannten Fälle
      aus der ADR Nr. 1 b) und c), mit bisherigem und neuem Ausgang.
- [ ] **Umstellung:** `TypeModuleProvider` nennt Beschreibungen; Registratur und Mapper nutzen sie, und `blf-catalog`
      enthält keine Reflection mehr. Geladen wird allein im Unterpaket `provider` über `ServiceLoader`; die
      Mess-Komposition lädt so. Die Basiskomposition übergibt bis
      [slice-610](slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md) ihre Provider mit
      Beschreibungen ausdrücklich ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-48).
- [ ] **Vollständigkeit:** Fehlt ein Eintrag, stimmt die Prüfsumme nicht oder ist die Formversion unbekannt, ist es
      `TYPE_REGISTRATION_INVALID` dieser Typklasse. `docs/user/komposition.md` beschreibt, wie die Anwendung den
      Prozessor einbindet.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `blf/ports/blf-api/src/main/` (`Types.kt`) | update | `TypeModuleProvider.types`; Signaturstand |
| `blf/core/blf-catalog/src/main/` (`types/`) | update | `TypeRegistry.kt`; `AttributeReader.kt`, `ClassReader.kt`, `ClassShape.kt`, `TypeMapping.kt` ohne Reflection; Unterpaket `provider` |
| `iam/types/`, `referenzanwendung-typen/`, Typmodul von `blf-decision`, sobald es besteht | update | Prozessor in der Build-Datei, Provider mit Beschreibungen |
| `blf/core/blf-catalog/src/test/`, `blf/testing/blf-testing/src/test/`, `referenzanwendung/` (Haupt-, Test- und Durchstichquellen mit eigenen Typen) | update | Alle eigenen Typklassen und Provider |
| Referenzdatei unter `blf/core/blf-catalog/src/test/resources/` | neu | Mit dem alten Weg erzeugt, eigener Commit vor der Umstellung |
| `docs/user/komposition.md` | update | Prozessor im Einstieg |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Referenzdatei | jeder Typ der Typmodule, jede gültige und ungültige Deklaration der Tests | die Annotation am Feld (`@field:Pseudonymized`) entfällt; Pflicht aus der Nullbarkeit umgekehrt; Reihenfolge der Attribute geändert; ein Fall fehlt in der Datei |
| Benannte Abweichungen | `Ambiguous` und `Mismatch` der Java-Klassen; Pflicht aus der Quelle | der neue Ausgang wird nicht verglichen, allein die Abweichung |
| Vollständigkeit | Eintrag zur Pseudonymisierung entfernt, Prüfsumme alt; unbekannte Formversion | die Registratur rechnet die Prüfsumme nicht nach |
| Mapper | Kotlin-Klasse, Java-Klasse, Record; `UndeterminedValue` | zwei gleich typisierte Felder vertauscht; der unbestimmte Wert wird `null` |
| Laden | Mess-Komposition: Provider über den Klassenpfad; Basiskomposition: übergebene Provider mit Beschreibungen; je Typen des Snapshots gegen die erwartete Menge (Fälle aus slice-606) | die Mess-Komposition nennt den Provider direkt; ein fehlender Diensteintrag bleibt unbemerkt |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-594](slice-594-beschreibung-der-typen-und-prozessor-bauen.md),
[slice-605](slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md) (Typmodule der Referenzanwendung),
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) (getrennter Classpath)
und [slice-075](../in-progress/slice-075-test-fuer-logik-im-typmodul.md) (Test für Logik im Typmodul) liegen in `done/`,
und kein Slice in `in-progress/` ändert `TypeRegistry.kt` oder fügt ein Typmodul hinzu.

**Bindung nach außen:** Der Slice ändert sehr viele Testdateien. Parallele Slices mit eigenen Typklassen ziehen nach
seinem Merge nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Umstellung und Referenzdatei gehen nicht in einem Review
  durch; dann geht die Referenzdatei als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Typ des Bestands weicht außerhalb der benannten Fälle ab; der Architect
  entscheidet.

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

- Eine Abweichung, die die Referenzdatei nicht erfasst, ändert still ein Schema. Sie entsteht deshalb aus der Liste
  aller Provider, nicht von Hand. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-catalog`,
die Typmodule und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig`.

Alle berührten Sub-Areas GF.
