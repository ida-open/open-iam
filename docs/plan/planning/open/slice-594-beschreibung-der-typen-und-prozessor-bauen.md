# Slice slice-594: Beschreibung der Typen und Prozessor bauen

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) ·
[ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 1 a) bis c),
e) und f)

**Berührte Spec-Stellen:** `SPEC-253` Nr. 12 und Nr. 13 a) bis c), e) und f) · `SPEC-107` · `SPEC-076` d) · `SPEC-995`
Nr. 2 d) — gelesen, nicht geändert.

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

**Ziel:** Ein Typmodul bekommt beim Übersetzen eine Beschreibung jeder Typklasse, in Kotlin über KSP und in reinen
Java-Modulen über `javac`. Beide Wege liefern aus derselben Java-Quelle dieselbe Beschreibung, und Werte lassen sich
ohne Reflection lesen und setzen.

**Herkunft:** [ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
§Folge-Slices; einen Träger gab es bis 2026-12-22 nicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Prozessor und Form sind allein prüfbar. Der Bestand stellt erst
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) um, weil dafür jedes Typmodul und die Registratur
zugleich wechseln.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an `TypeModuleProvider`, Typregistratur und Typmodulen des Bestands —
  [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md).
- Kein Urteil im Prozessor — er schreibt ab; geprüft wird nach `SPEC-253` Nr. 13 b) bei der Registrierung.
- Kein Imagebau — [slice-599](slice-599-nativen-lauf-der-basiskomposition-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Beschreibung:** `TypeDescription` steht in `blf-api` mit dem Inhalt aus `SPEC-253` Nr. 13 b), Formversion und
      SHA-256 der kanonischen Form. Was der Prozessor nicht lesen kann, steht als Befund darin.
- [ ] **Zwei Eingänge:** `blf-type-processor` erzeugt sie über KSP und über `javac`; dieselben Java-Quellen ergeben
      byte-gleiche Beschreibungen. Er legt die Angabe zum Konstruktor des Providers bei.
- [ ] **Zugriff:** Der Bauschritt ergänzt Zugriffsmethoden im Bytecode der Typklasse. Zwei private Felder gleichen Typs
      ohne Getter kommen mit verschiedenen Werten richtig zurück; ein fehlender oder unpassender Zugriff beendet den
      Bau.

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
| `blf/ports/blf-api/src/main/` (`Types.kt`) | update | `TypeDescription`; Signaturstand |
| Modul `blf-type-processor` (Verzeichnis legt der Bau fest) | neu | Gemeinsames Modell, Eingänge KSP und `javac`, Bytecode-Schritt |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts`, `.a-check.yml` | update | Modul, Sollform und Kanten |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | update | Neue Komponenten trägt der Bau mit Version, Repository und geprüfter Signatur hier nach (`AGENTS.md` §3.1); eine Vorabversion oder ungeprüfte Herkunft geht vor der Prüfsumme an den Menschen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Abschreiben (Unit, je Eingang) | Kotlin-Klasse, Java-Klasse, Record; jede Annotation an Komponente, Parameter und Feld; Nullbarkeit; `enum`; unlesbare Stelle | die Annotation am Feld fehlt; Parameter nach Typ geordnet; Nullbarkeit immer wahr; unlesbare Stelle entfällt ohne Befund |
| Zwei Eingänge | dieselben Java-Quellen durch beide | ein Eingang ordnet Konstanten oder Parameter anders |
| Form | kanonische Form, Formversion, Prüfsumme | die Prüfsumme lässt eine Annotation aus; die Formversion fehlt |
| Zugriff | private Felder ohne Getter, privater Konstruktor, Klasse passt nicht zur Beschreibung | Felder vertauscht; unpassender Zugriff läuft durch |
| Kotlin-Versionen | aktuelle und vorherige nach `SPEC-199` | Annahme W2 der ADR trifft für eine Version nicht zu |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Für die aktuelle und die vorherige Kotlin-Version nach `SPEC-199` gibt es je eine
veröffentlichte KSP-Version; §3 nennt beide mit Fundstelle. Einen anderen Slice braucht er nicht vorher.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bytecode-Schritt geht nicht mit beiden Eingängen in einem
  Review durch; dann bekommt er einen eigenen Slice vor `slice-595`.
- `in-progress` → `open` (blockiert): Eine Kotlin-Version hat keine KSP-Version (W2); den Weg entscheidet der Architect
  in einer Folge-ADR.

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

- KSP ist eine neue Werkzeug-Abhängigkeit, deren Version an der Kotlin-Version hängt. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api` und das neue
Modul `blf-type-processor`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Menge der
Annotationen und Fundorte).

Alle berührten Sub-Areas GF.
