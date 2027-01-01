# Slice slice-662: Eigene Typen für Erweiterungen freigeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[ADR-0176](../../adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) ·
[ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md)

**Berührte Spec-Stellen:** `SPEC-253` Nr. 8, Nr. 9 und Nr. 12 e) · `SPEC-255` Nr. 1 · `SPEC-024` · `SPEC-085`
(`E2E-068`, `E2E-065` (e) und (u) in einer Erweiterung) · die Verfeinerung zur Typregistrierung von
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein Typmodul gibt einen eigenen Typ mit `@Extensible` frei, und die Anwendung oder eine andere Fachdomäne
ergänzt ihn um eigene Attribute, ohne seinen Code zu ändern.

**Herkunft:** [ADR-0176](../../adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md), vom Operator am 2026-12-23
angenommen. Heute sind allein vier Typen des Frameworks erweiterbar.

**Welle:** Der Slice ändert dieselbe Typregistratur wie
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) und folgt ihm, damit die Prüfung nicht zweimal
entsteht. `wave-017-natives-image` liegt vor dem ersten Release.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schutz eines Typs, Wächter und Genehmigung — [slice-670](slice-670-geschuetzte-typen-einer-externen-fachdomaene.md);
  hier kommt hinzu, dass der Wächter auch Attribute einer Erweiterung sieht.
- Eigene Datensätze eines Moduls — [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md); sie
  sind keine Typen
  und nicht erweiterbar.
- Relationen in einer Erweiterung — die Spezifikation lässt allein Attribute zu.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Freigabe und Regeln:** `@Extensible` an einem Typ außerhalb des Frameworks mit den Regeln nach `SPEC-253` Nr. 8;
      die Zellen T-4 bis T-10 sind grün, ihre Mutationen rot.
- [ ] **Betrieb:** Erweiterungen eines freigegebenen Typs laufen in der Basiskomposition; die Zellen T-1 bis T-3, T-11
      und T-12 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Freigabe, Präfix `x_`, Folgen einer Rücknahme und die Genehmigung fremder Felder stehen in der
      Anwenderdokumentation.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: `E2E-060` und die Fälle zu `@Extensible` an einer Erweiterungsklasse bleiben grün. Der Fall, der
      `@Extensible` an einem Typ der Anwendung abweist, entfällt; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Ändert sich `Types.kt` in der Signatur, ist der Signaturstand nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Vor `next/` wird die Tabelle gegen den Bestand nach
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/types/TypeRules.kt`, `TypeAssembly.kt`, `DeclaredType.kt`, `TypeRegistry.kt` | update | Freigabe außerhalb der vier Typen, Verbot von `x_` am freigegebenen Typ, Erweiterung im selben Typmodul abweisen |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Types.kt` | update | Beschreibung von `@Extensible` |
| `blf/core/blf-catalog/src/test/`: `TypeExtensionTest.kt`, `TypeRegistryInvalidTest.kt`, `InvalidDeclarations.kt`, `ExtensionDeclarations.kt` | update | Unit-Fälle; ungültige Erweiterung und Typ in zwei Provider, damit der Feldpfad `typeId` den geprüften Fehler nicht verdeckt |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/TypErweiterungTest.kt` <!-- d-check:ignore (geplante Datei) --> mit zwei Test-Typmodulen | neu | `E2E-068` |
| Anwenderdokumentation zu eigenen Typen unter `docs/user/` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | neuer Fall in `make e2e-embedded` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Bau-Zellen** (E = `make e2e-embedded`, U = Unit-Test der Registrierung in `make test`):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| T-1 Zwei Erweiterungen | E, `E2E-068` (a) | `READY`; Snapshot, Objektport und Regel kennen beide Felder; auch `identity` erweitert | Allein die erste Erweiterung geht in den Snapshot |
| T-2 Sicht der Fachdomäne | E, `E2E-068` (a) | Änderung über die eigene Typklasse lässt beide Werte stehen | Sicht leert unbekannte Attribute |
| T-3 Eindeutigkeit | E, `E2E-068` (a) | Zweites Objekt mit gleichem Wert: `UNIQUENESS_VIOLATED` | `@Unique` an der Erweiterung ohne Wirkung |
| T-4 Ohne Freigabe | E, `E2E-068` (b) | Typ ohne `@Extensible` und `org_unit`: `TYPE_REGISTRATION_INVALID` mit Feldpfad, kein Snapshot | Erweiterung gelingt ohne `@Extensible` |
| T-5 Präfix am freigegebenen Typ | E, `E2E-068` (b) | Attribut `x_a`: abgewiesen | `x_a` angenommen |
| T-6 Doppelter Name | E, `E2E-068` (b) | Zwei Typmodule mit demselben Feldnamen: abgewiesen | Prüfung allein innerhalb einer Erweiterung |
| T-7 Pflichtfeld | E, `E2E-068` (b) | Abgewiesen | Prüfung fehlt |
| T-8 Selbes Typmodul | E, `E2E-068` (b) | Erweiterung im Typmodul der Fachdomäne selbst: abgewiesen | Prüfung entfällt |
| T-9 Typen des Frameworks | U | `@Extensible` an einem Typ mit `@Managed` außerhalb der vier: abgewiesen. `@Extensible` an einer Erweiterungsklasse gibt den Zieltyp nicht frei | gilt an jedem Typ mit `@Managed`; Erweiterungsklasse gibt frei |
| T-10 Präfix ohne Freigabe | U | Typ ohne `@Extensible` mit `x_a`: registriert | Verbot gilt auch ohne Freigabe |
| T-11 Freigabe zurückgenommen | E, `E2E-068` (c) | `TYPE_REGISTRATION_INVALID`, Datenhaltung unverändert; mit Freigabe sind die Werte wieder lesbar; ohne die Erweiterung meldet der Vergleich das entfernte Feld als inkompatibel | Erweiterung gelingt ohne `@Extensible` |
| T-12 Reihenfolge | U | Zwei Erweiterungen in beiden Reihenfolgen der Typmodule: gleiche Version | Digest folgt der Reihenfolge |
| T-13 Erweitertes Attribut am Wächter | E, `E2E-065` (e) | Attribut einer Erweiterung am geschützten Objekt: ohne Genehmigung und ohne Nennung darin abgewiesen; mit Name und Wert in der Genehmigung gelingt es | Wächter vergleicht allein die eigene Typklasse |
| T-14 Unzulässiges Attribut der Erweiterung | E und U, `E2E-065` (u) | `@Calculated` bzw. `@Pseudonymized` in einer Erweiterung eines geschützten Typs: `TYPE_REGISTRATION_INVALID`, kein Snapshot | Prüfung allein an der Typklasse der Fachdomäne |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Zieltyp | einer der vier des Frameworks · anderer Typ mit `@Managed` · eigener mit · ohne `@Extensible` |
| Ort der Erweiterung | selbes Typmodul · Anwendung · dritte Fachdomäne · zwei zugleich |
| Attribut | gültig · ohne `x_` · Pflicht · doppelt in einer · über zwei Erweiterungen · Name des Typs |
| Freigabe über die Zeit | besteht · zurückgenommen · wieder erteilt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) und
[slice-670](slice-670-geschuetzte-typen-einer-externen-fachdomaene.md) (`wave-016`) liegen in
`done/`, kein Slice in `in-progress/` ändert `TypeRegistry.kt` oder `TypeRules.kt`, und der Operator hat den Bau
freigegeben.

**Bindung nach außen:** in `done/`, bevor `wave-017-natives-image` schließt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `E2E-068` (c) braucht einen Umbau des Vergleichs der
  Snapshots; dann geht (c) in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Teil e) der ADR hatte keinen Träger. — **Ausgang:** entfallen:
  [ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) ist angenommen, T-13 und T-14
  führen ihn.
- Bewegt der Bau von slice-595 die Prüfung in andere Dateien, stimmt die Tabelle in §3 nicht mehr; sie wird vor `next/`
  neu gelesen. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). Die Sichtung steht aus.

Alle berührten Sub-Areas GF.
