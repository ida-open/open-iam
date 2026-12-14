# Slice slice-447: Bestandsfälle ohne Kennung von blf-testing taggen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und Nr. 5) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Zweig `slice-447`).

**Autor:** Claude (Planner, Closure von
[slice-420](../done/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Bestandsfall von `blf-testing`, den ein Satz der Spezifikation trägt und der nach slice-420 keinen Tag
trägt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, mit der Nummer, die der
Wortlaut der Festlegung trägt; ein Fall, den kein Satz trägt, steht mit Grund in §7. Der Bestand nach slice-420: 71 von
262 Fällen ohne Tag (Messung am Start gegen die Quellen: 262 Fälle nach dem Fallmuster von
`tools/repo/umzugsbilanz.sh`, darunter ein Fall in `AuditDrivingViolationTest` mit voll qualifizierter Annotation, den
die 261 des Vorgängers nicht zählten; der Lauf misst beim Start neu). Davon gehören nicht in diesen Slice: vier Fälle,
die ein Ist ohne Festlegung festschreiben (Träger
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md):
„ein Altbestand mit Objekt-Subject …“, „unbekannte Quellprofile …“ und die zwei Fälle der Zahl der Lesungen in
`TenantAllowlistCatalogTest`); es bleiben 67: 48 in zwölf Dateien, deren Kommentar der Basis von slice-420 keine
Kennung nannte, und 19 in Dateien mit Kennung. Das Verbraucher-Projekt unter `blf/testing/blf-testing/verbraucher`
(1 Fall) bleibt außen: Die Herkunft der Verbraucher-Projekte entscheidet
[slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).

Kandidaten, nach Dateiname und Fallname gelesen (Stand slice-420), **nicht** gegen die Rümpfe; der Lauf liest jeden
Rumpf, bevor er den Tag setzt, und sucht die Stelle nach Stichwort, Fehlercode und Operation:

- `ManualContractClockTest` (5): Uhr der Fälle und Abwesenheitsbeweis ohne Wandzeit (`SPEC-087`, `SPEC-299` Nr. 2 d)).
- `EngineContractsTest` (8), `ObjectPortKernelContractTest` (1), `TypedOnlyStoreContractTest` (1): Vertragsfälle der
  Engine-Ports und der Fixture-Kennungen (`SPEC-299` Nr. 2 und die Festlegung des jeweiligen Ports).
- `MemoryDoublesTest` (5): mandantengebundene Doubles (`SPEC-300` Nr. 3, `SPEC-301` Nr. 6, `SPEC-441` Nr. 2).
- `ObjectPortMutationBoundaryTest` (16), `ObjectCommandBoundaryTest` (2), `LocalRelationSchedulingTest` (1),
  `RelationPathRecalculationTest` (2), `NumericRecalculationTest` (3): Objektpfade (`SPEC-440` Nr. 5, `SPEC-441` Nr. 4
  und Nr. 6, `SPEC-386`, `SPEC-388`).
- `AuditDrivingViolationTest` (3), `ModuleScopeViolationTest` (1): Selbstprüfung der Verletzungstests (`SPEC-299`
  Nr. 2).
- Die 19 Fälle in Dateien mit Kennung: 13 Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist in
  einem Port verbaut“, „der Port einer Verletzung folgt dem Präfix“), drei in `ContractGateTest` (Portkataloge,
  doppelte Modulvertragskennung, Adapter mit Prüfung des Geltungsraums), je einer in `ObjectPortDeletionReplayTest`
  (Rollback der Löschung, `SPEC-440` Nr. 5), `BrokerMessageIntakeTest` (gleichzeitige Brokerprüfungen, `SPEC-402`
  Nr. 3) und `KennungOrderTest` (Kontrollfall zur Ordnung, `SPEC-441` Nr. 4 e)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Kein Tag für einen Fall, dessen Rumpf eine Festlegung nicht prüft, und keiner für einen Fall, der das Ist
  festschreibt, wo die Spezifikation schweigt — der Fall bleibt ohne Tag und steht mit Grund in §7; die Entscheidung
  darüber trägt der Architect (slice-446 für die vier Fälle oben).
- Keine neuen Sätze in der Spezifikation — eine Lücke der Spezifikation ist Sache des Architects; der Slice nennt sie
  in §7 mit Träger.
- Kein Tag für die Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist verbaut“), wo `SPEC-299`
  Nr. 2 sie nicht nennt — sie prüfen das Gerüst der Probe, nicht eine Festlegung; steht der Satz doch dort, trägt der
  Fall den Tag.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung folgt der Closure des letzten
  Nachtag-Slice.
- Kein Umbenennen von Fällen — ein umbenannter Fall wäre für `make umzugsbilanz` ein Wegfall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zuordnen: Jeder Fall der Gegenstandsliste in §3 (67 Fälle) trägt einen `@spec`-Tag mit der Nummer, die der
      Wortlaut der Festlegung trägt, oder steht in §7 mit Grund (kein Satz trägt ihn · der Rumpf prüft ihn nicht); die
      Liste der Kandidaten aus §1 ist abgearbeitet.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [x] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt
Kommentare um; das Review hält die Zuordnung Tag → Festlegung gegen den Wortlaut.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` (die 12 Dateien ohne Kennung und die 19 Fälle in Dateien mit Kennung, siehe §1) | update | 67 Bestandsfälle: KDoc mit `@spec`, soweit ein Satz sie trägt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

- Vorgehen nach Nr. 5 der ADR, je Datei, ohne neue Fälle. Vor dem ersten Tag misst der Lauf Dateien, Fälle und Fälle
  ohne Tag aus `build/spec-abdeckung/faelle.tsv` gegen die Quellen und trägt je Datei die Zeile „Datei, Fälle ohne Tag,
  erwartete Festlegungen“ in diese Liste nach.
- Messung am Start (Quellen, `@Test`/`@TestFactory`; Festlegungen = die Kennungen, die der Lauf setzt; in Klammern die
  Fälle, die nach Lesen von Rumpf und Satz ohne Tag bleiben):
  - `ManualContractClockTest` 5 Fälle ohne Tag: `SPEC-087`.
  - `EngineContractsTest` 8: `SPEC-299`, `SPEC-454`, `SPEC-429`, `SPEC-455` (1: Fadenhygiene).
  - `ObjectPortKernelContractTest` 1: `SPEC-299`. `TypedOnlyStoreContractTest` 1: `SPEC-441`.
  - `MemoryDoublesTest` 5: `SPEC-441`, `SPEC-446`.
  - `ObjectPortMutationBoundaryTest` 16: `SPEC-440`, `SPEC-441`, `SPEC-386`, `SPEC-388`, `SPEC-125`, `SPEC-443`
    (2 ohne Tag: Tresor bei historischer Tokenreferenz, Modulteilnehmer-Folge).
  - `ObjectCommandBoundaryTest` 2: `SPEC-460`, `SPEC-254`, `SPEC-443`, `SPEC-440`.
  - `LocalRelationSchedulingTest` 1: die Verfeinerung `.a` von
    [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
  - `NumericRecalculationTest` 3: `SPEC-460`, `SPEC-004`.
  - `RelationPathRecalculationTest` 2: `SPEC-460` (1: Neulesen der Eingaben).
  - `AuditDrivingViolationTest` 3: `SPEC-299` (1: Katalog-Selbstprüfung). `ModuleScopeViolationTest` 1: `SPEC-299`,
    `SPEC-304`.
  - In Dateien mit Kennung 19: `ObjectPortDeletionReplayTest` 1 (`SPEC-441`, `SPEC-443`), `ContractGateTest` 2 von 3
    (`SPEC-299`); ohne Tag 16: 13 Selbstprüfungen der Verletzungstests, die doppelte Modulvertragskennung in
    `ContractGateTest`, `BrokerMessageIntakeTest` (gleichzeitige Prüfung) und `KennungOrderTest` (Kontrollfall).
  - Stand nach Review und Verifikation (Messbefehl aus `build/spec-abdeckung/faelle.tsv`, Fälle mit Tag): 237 im
    Bestand, davon 46 in diesem Slice neu; ohne Tag 21 aus diesem Umfang und 4 für slice-446.
- Das Review liest jeden neuen Tag gegen den Wortlaut der Festlegung und den Rumpf (`AGENTS.md` §3.7, letzter Absatz).
- Kosten der Läufe: Ein Kommentar in `src/test` ändert den Hash der Einheit des Moduls und jeder Einheit, die das
  Projekt im Klassenpfad nennt (`docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks); `make gates` schreibt
  die Stempel, `make stempel-check` nennt eine Integrationseinheit ohne gültigen Stempel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-420](../done/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) liegt in `done/` und ist
auf `main` gemergt (Tags und KDocs der Dateien stehen dort), und kein Slice in `in-progress/` ändert Testdateien von
`blf-testing` in großem Umfang (Ort: die Pläne in `in-progress/`, insbesondere
[slice-407](../done/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md),
[slice-415](../open/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) und
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als die Hälfte der Fälle verlangt ein Urteil, das der Wortlaut nicht trägt;
  dann geht jede Stelle mit Nummer an den Architect (Ort: §7).
- `in-progress` → `open` (blockiert): Einer der Slices slice-407, slice-415 oder slice-446 ändert Testdateien aus §3 in
  großem Umfang und hält `in-progress/`.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Tag, der einen Fall für eine Festlegung zählt, die sein Rumpf nicht prüft: Die Nummern des Plans sind nach dem
  Namen gelesen, nicht gegen die Rümpfe; der Lauf liest den Rumpf zuerst, das Review jeden neuen Tag.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird
  neu erzeugt.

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

- **Stand der Closure:** Kopf des Implementers `a74a8ff43` (Basis und `main` `f28487483`; `main` hat sich seit der Basis
  nicht bewegt, der Merge von `main` in den Zweig ist `d27beb53e`). Review F-1 bis F-7 und Verifikation V-1 bis V-3 sind
  im Slice geschlossen, F-8 und V-4 sind diese Notiz, V-5 ist V-1.
- **Gegenstand und Ergebnis:** Die Testquellen von `blf-testing` tragen für 46 Bestandsfälle, die kein Tag trugen, den
  `@spec`-Tag mit der Nummer, die der Wortlaut der Festlegung trägt; 21 Fälle stehen mit Grund ohne Tag (unten), dazu
  vier für slice-446. Der Diff von der Basis bis zum Kopf ändert in `blf/` allein Kommentare und KDoc: 15 Dateien unter
  `blf/testing/blf-testing/src/test`, 156 Einfügungen, 0 Löschungen (`git diff --numstat f28487483 HEAD -- blf`); der
  Vergleich der Quellen ohne Kommentare und Leerraum (Review: 14 Dateien vor der Nacharbeit; Verifikation: alle 15, mit
  Gegenprobe an Literal, `${}`-Vorlage und Code) fand sie gleich. Kein Fall ist umbenannt, keine Assertion geändert,
  keine Datei neu, gelöscht oder umbenannt, kein Hauptcode und keine Spezifikation berührt.
- **Zahlen** (Messung des Planners auf dem Kopf, nach `make spec-abdeckung` mit `make test`, Exit 0). Fälle nach dem
  Fallmuster des Plans: `git grep -hE '^\s*@(org\.junit\.jupiter\.api\.)?(Test|TestFactory)\b' f28487483 --
  blf/testing/blf-testing/src/test | wc -l`: 262 (mit dem Muster `@(Test|TestFactory)` ohne den qualifizierten Namen
  261).
  Fälle mit Tag: `awk -F'\t' '$1 ~ /blf\/testing\/blf-testing\/(src\/test|verbraucher)/ {k=$1"\t"$3; if ($6!="-" &&
  !(k in s)) {s[k]=1; n++}} END {print n}' build/spec-abdeckung/faelle.tsv`: 237. Die Matrix aus `make spec-abdeckung`:
  1111 Fälle mit Kennung, 563 Festlegungen ohne Nachweis, 0 Befunde, byte-gleich zum Commit (ein Hinweis zum
  Verbraucher-Projekt unter `iam/`, nicht aus diesem Slice).

  | Größe | Wert | Quelle |
  |---|---|---|
  | Bestandsfälle `src/test` | 262 | `git grep` (oben) |
  | Fälle mit Tag vorher | 191 | Messung von slice-420 auf der Basis (Messbefehl oben) |
  | Fälle mit Tag nachher | 237 | Messbefehl oben, Kopf |
  | im Umfang ohne Tag am Start | 67 = 48 in zwölf Dateien ohne Kennung + 19 in Dateien mit Kennung | Plan §1 |
  | davon neu mit Tag | 46 (43 + 3), 19 davon unter mehr als einem Tag | Verifikation |
  | davon ohne Tag mit Grund | 21 (fünf + 16) | unten |
  | ohne Tag, für slice-446 | 4 | unten |
  | ohne Tag nachher insgesamt | 25 = 21 + 4 (262 − 237) | Messbefehl |

  Das Review nannte 238 mit Tag und 24 ohne: F-1 und F-2 nahmen zwei Tags zurück, F-4 setzte einen, also 238 − 2 + 1 =
  237. Das Verbraucher-Projekt unter `blf/testing/blf-testing/verbraucher` (1 Fall) bleibt außen (slice-442) und taucht
  in `faelle.tsv` nicht auf. Stempel gegen die Basis (`git diff --name-status f28487483 HEAD -- stempel`): 18 Dateien,
  alle geändert, keine gelöscht, keine neue: fünf Projekte (`blf-testing`, `open-iam-access`, `open-iam-identity`,
  `open-iam-connector-keycloak`, `open-iam-testing`) je mit `jdk21`, `jdk21.abdeckung` und `jdk25` und die drei
  Integrationseinheiten (`blf-archive-postgresql`, `blf-persistence-postgresql`, `open-iam-connector-keycloak`).
- **Ausnahmen, Kennungen, die der Kommentar der Basis nannte und der Kopf nicht mehr nennt** (Diff Basis gegen Kopf je
  Datei): keine. Der Diff der Testquellen hat keine Löschung; keine Zeile, die eine Kennung nannte, ist entfallen oder
  geändert (Review: „Zweit-Tag ersetzt statt ergänzt“, Verifikation: 154 Einfügungen, keine Löschung; nach der
  Nacharbeit 156).
- **Ausnahmen, 21 Fälle ohne Tag, Grund je Fall** (nach Stichwort, Fehlercode, Operation und Typname in
  `spec/specification.md` gesucht; Review und Verifikation lasen jeden Fall gegen den Satz):
  - 13 Selbstprüfungen der Verletzungstests: „jede eingespielte Verletzung ist (in einem Port) verbaut“ in
    `AuditViolationTest`, `ContractViolationTest`, `DrivingViolationTest`, `EngineContractViolationTest`,
    `EntryViolationTest`, `ObjectPortViolationTest`, `PolicyQueryAnswerViolationTest`, `PolicyQueryViolationTest`,
    `PolicyViolationTest` und `PseudonymViolationTest` (10 Fälle) sowie „der Port einer Verletzung folgt dem Präfix
    ihres Namens“ in `DrivingViolationTest`, `EntryViolationTest` und `ObjectPortViolationTest` (3 Fälle). Sie prüfen
    das Gerüst der Probe; `SPEC-299` Nr. 2 sagt nur „der Fall schlägt bei Verletzung fehl“, kein Satz nennt „jede
    Verletzung verbaut“ oder das Präfix. Die getaggten Schwesterfälle („jeder Fall ist durch eine Verletzung gedeckt“)
    tragen `SPEC-299` Nr. 2 c).
  - `AuditDrivingViolationTest` „jede Abweichung ist genau einmal im Katalog“: Katalog-Selbstprüfung des Gerüsts.
  - `KennungOrderTest` „die vorzeichenbehaftete Ordnung der Standardbibliothek ist eine andere“: Kontrollfall zu den
    getaggten Fällen der Ordnung (`SPEC-441` Nr. 4 e)); er prüft die Standardbibliothek, keinen Satz.
  - `EngineContractsTest` „nach einem Lauf bleibt kein Faden eines Testdoubles zurueck“: Fadenhygiene; gesucht Faden,
    Fäden, Thread, Lauf, Testdouble: kein Satz. Das Gegenstück zu `SPEC-087` („keine eigene Schranke für gestartete
    Fäden“) trägt `ManualContractClockTest`, nicht diesen Fall.
  - `RelationPathRecalculationTest` „Änderung des Endobjekts nach der Vorbereitung wird vor dem Rückschreiben
    berücksichtigt“: `SPEC-004` j) nennt die Abschlusstransaktion, nicht das Lesen der Eingaben; `SPEC-386` Nr. 9 a) (2)
    betrifft den Vermerk.
  - `ObjectPortMutationBoundaryTest` „eine historische Tokenreferenz braucht beim Löschen einen gebundenen Tresor“:
    siehe Abweichung 1 (slice-446 Nr. 5).
  - `ObjectPortMutationBoundaryTest` „pflichtiger Modulteilnehmer lässt die Objektlöschung bis zur Löschanbindung
    offen“: siehe Abweichung 2 (slice-446 Nr. 6).
  - `ContractGateTest` „eine doppelte Modulvertragskennung scheitert beim Registrieren“: der Fall prüft
    `registerModules` der Testquelle (`IllegalStateException`); der Prüfaufbau-Fehler mit Exit 2 für eine doppelt
    registrierte Kennung (`SPEC-299` Nr. 2) liegt bei `make contract-test` (F-2).
  - `BrokerMessageIntakeTest` „gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg“: `SPEC-429` Nr. 9
    e) nennt nur, dass der Prozess nach `VERIFIED` nicht erneut prüft; die Gleichzeitigkeit vor `VERIFIED` nennt kein
    Satz (F-6).
  - Zusammen 13 + 8 = 21. Die vier Fälle für slice-446 sind benannt und unberührt: „ein Altbestand mit Objekt-Subject
    …“ (`ObjectPortDeletionReplayTest`), „unbekannte Quellprofile …“ (`OperatorBindingAdoptionTest`) und die zwei Fälle
    der Zahl der Lesungen in `TenantAllowlistCatalogTest`.
  - „Kein Tag“ als Befund, nicht als Lücke: Für die 21 Fälle gibt es keinen Träger außer den vier Abweichungen unten;
    die Selbstprüfungen und die Gerüstfälle sind kein Satz der Spezifikation, und die Matrix führt keine Festlegung als
    „ohne Nachweis“, die ein dieser Fälle trüge. Ein neuer Satz in der Spezifikation ist Sache des Architects und hier
    nicht beschlossen.
- **Abweichungen zwischen Fall und Festlegung** (Wortlaut der Stellen; die Fälle tragen keinen Tag oder allein den Teil,
  den die Stelle trägt; die KDocs nennen das Ist ohne Nummer des Trägers, die Nummer setzt die Entscheidung, siehe
  slice-446 §1 und DoD „Angleichung“):
  1. Tresor beim Löschen: `SPEC-236` Nr. 5: „ist ein Aufruf des Providers oder des Tresors fehlgeschlagen … endet die
     Operation mit `PSEUDONYMIZATION_UNAVAILABLE`“; `SPEC-240` Nr. 1: Löschen ruft `release` je Token; näher am Fall
     `SPEC-120` („Schlüssel oder Tresor nicht verfügbar“) und `SPEC-235` Nr. 4 („Ist die Pseudonymisierung nicht
     möglich, scheitert die Mutation …“). Der Fall (`ObjectPortMutationBoundaryTest`) löscht ohne gebundenen Tresor und
     erwartet `PSEUDONYMIZATION_UNAVAILABLE`; keine Stelle nennt den ungebundenen Tresor. Träger: slice-446 Nr. 5, mit
     slice-434 Nr. 2 und Nr. 13 an derselben Stelle.
  2. `participantRequired`: `SPEC-440` Nr. 6 i) nennt `participantRequired` als Markierung des Zieltyps, `SPEC-253` Nr.
     12 d) `@ParticipantRequired` für `identity`, Nr. 10 d) und `SPEC-341` Nr. 1 die Kennzeichnung und die
     Initialisierung ohne Teilnehmer. Der Fall erwartet `POLICY_UNAVAILABLE` beim Löschen, bis die Markierung fehlt;
     eine Folge für die Löschung nennt kein Satz. Träger: slice-446 Nr. 6; die Roadmap führt den Bau der Löschanbindung
     unter `wave-005-iam`.
  3. `held == 0`: `SPEC-455` Nr. 7, `OBS-CT-03`: „keine Ausnahme, keine Blockade“. Der Fall (`EngineContractsTest`)
     prüft danach, dass das Double keinen Aufrufer mehr hält; der Tag `SPEC-455` Nr. 7 (mit `SPEC-299` Nr. 2 c)) trägt
     allein die erste Zusicherung. Träger: slice-446 Nr. 7.
  4. `MSG-CT-15` ohne Teil-Vermerk: `SPEC-429` Nr. 11 i): „nicht ausführbar … gilt im Bericht nicht als bestanden“. Der
     Fall trägt diesen Teil; „kein `teil` beim Double“ steht in keinem Satz, `SPEC-299` Nr. 2 c) erklärt nur, wann ein
     `teil` steht. Träger: slice-446 Nr. 8.
- **Planänderungen während des Laufs (Wortlaut davor, Grund):**
  1. §1, Ziel, und DoD Punkt 1: davor stand „70 von 261 Fällen ohne Tag … es bleiben 66: 47 in zwölf Dateien …“,
     `AuditDrivingViolationTest` „(2)“ und „(66 Fälle)“; danach „71 von 262 Fällen ohne Tag … es bleiben 67: 48 in
     zwölf Dateien …“, „(3)“ und „(67 Fälle)“. Grund: Die 261 stammten aus der Closure von slice-420, gezählt mit dem
     Muster `@(Test|TestFactory)`; ein Fall mit `@org.junit.jupiter.api.Test` in `AuditDrivingViolationTest` fiel
     heraus. Die Messung am Start gegen die Quellen fand ihn (Regel 10: die Zahl entsteht aus dem Messbefehl am Stand).
     Kein Register-Eintrag: Die Klasse „Zählung mit einem Muster verfehlt eine Form“ trägt Regel 10, ein Eintrag
     führte ein zweites Mal, was sie schon sagt.
  2. §3: davor trug §3 die Sammelzeile „… 66 Bestandsfälle“ und die Anweisung, Dateien, Fälle ohne Tag und erwartete
     Festlegungen vor dem ersten Tag zu messen und nachzutragen; danach steht die Messung je Datei (Festlegungen, Fälle
     ohne Tag nach Lesen von Rumpf und Satz) und der Stand nach Review und Verifikation (237, 46, 21 + 4). Grund: Die
     Zeilen kamen mit `5053cd4b5` nach dem Commit der Tags (`0e7791a00`) in den Plan, der Stand nach dem Review mit
     `0b2ae0f72`; die Zahlen am Start stimmen mit dem Messbefehl überein, die Reihenfolge der Commits nicht mit dem
     Wortlaut „vor dem ersten Tag“ des Plans (ohne Folge für die Zahlen).
- **Review:** [Review](../../../reviews/2026-12-14-slice-447-review.md) (F-1 bis F-8, 0 HIGH, 2 MEDIUM, 3 LOW, 3 INFO),
  eine Runde Nacharbeit (`061d5f8b7`). Ausgang je Befund:
  - F-1 (MEDIUM, `SPEC-240`/`SPEC-236` am Tresor-Fall): im Slice geschlossen, Tag entfernt, KDoc nennt Satz, Ist und
    die nähere Stelle (`SPEC-120`, `SPEC-235` Nr. 4, V-3); die Abweichung trägt slice-446 Nr. 5.
  - F-2 (MEDIUM, `SPEC-299` Nr. 2 an der doppelten Modulvertragskennung): im Slice geschlossen, Tag entfernt, KDoc
    nennt, was der Fall prüft; der Fall steht ohne Tag in der Liste oben.
  - F-3 (LOW, vier Abweichungen ohne Ort): KDocs im Slice geschlossen; Träger und §7 mit dieser Closure
    (slice-446 Nr. 5 bis 8). Die Nummer des Trägers im KDoc setzt die Entscheidung dort (offen, bei slice-446).
  - F-4 (LOW, Portkatalog-Fall ohne Tag): im Slice geschlossen, Tag `SPEC-299` Nr. 2 b) und Nr. 2 d) mit KDoc (nach V-2
    begrenzt).
  - F-5 (LOW, `MSG-CT-15`, `SPEC-429` Nr. 11 i)): im Slice geschlossen, KDoc benennt den Teil; Abweichung 4.
  - F-6 (INFO, gleichzeitige Brokerprüfungen): im Slice geschlossen, `SPEC-429` Nr. 9 e) gelesen, Fall bleibt ohne Tag
    mit Grund (oben). F-7 (INFO, zwei Tags nur zum Teil): im Slice geschlossen, KDoc benennt den Teil.
  - F-8 (INFO, §7 leer): mit dieser Notiz erledigt.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-447-verifikation.md), konform mit Auflagen (V-1
  bis V-5, 0 HIGH, 1 MEDIUM, 1 LOW, 3 INFO); 35 Fälle gegen den Wortlaut gelesen (20 zufällig, 15 gezielt), alle 46
  neuen Tags gegen den Rumpf. Ausgang:
  - V-1 (MEDIUM, zwei Stempel fehlen im Kopf `a377ab8f3`): im Slice geschlossen durch `a74a8ff43` (Lauf des
    Implementers und Commit der Stempel); Messung des Planners auf diesem Stand: `make spec-abdeckung` mit `make test`
    übernahm 46 von 48 Einheiten, beide jdk25-Stempel liegen im Baum, `git status` ohne Änderung. V-5 (INFO, dieselben
    Dateien als untracked im Arbeitsbaum des Verifiers): mit V-1 erledigt.
  - V-2 (LOW, `SPEC-299` Nr. 1 b) und Nr. 2 d) am Portkatalog-Fall): im Slice geschlossen (`245d7336b`), der Tag nennt
    Nr. 2 b) und Nr. 2 d) und das KDoc nennt, was der Fall nicht prüft (ein Port ohne Katalog).
  - V-3 (INFO, nähere Stellen zum Tresor): im KDoc des Falls (`245d7336b`) und in slice-446 Nr. 5. V-4 (INFO, §7,
    Träger): mit dieser Closure erledigt.
- **Risiken aus §6, Ausgang:** (1) Tag zählt eine Festlegung, die der Rumpf nicht prüft: eingetreten (F-1, F-2, V-2),
  im Slice geschlossen, Rest keiner. (2) Der Slice ändert den Eingang vieler Einheiten: eingetreten, 18 Stempeldateien
  (fünf Test-Projekte je jdk21, `.abdeckung`, jdk25 mit den Ausnahmen oben und drei Integrationseinheiten), `make gates`
  fuhr sie; mit V-1 ein Stempelverlust im Commit des Implementers, geschlossen. (3) Matrix nach einem Merge von `main`
  veraltet: für diesen Stand entfallen (`main` unverändert, Matrix byte-gleich); weiter offen für den Merge nach
  `main`, wenn slice-445 zuerst geht (Konflikt in der Matrix, neu erzeugen; vorhandene Beobachtung
  `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`).
- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare, String- und Vorlagen-bewusst und mit Gegenprobe,
  belegte „nur Kommentare“ in Review und Verifikation getrennt voneinander; zusammen mit `make umzugsbilanz` (2309
  gegen 2309). Die Messung je Datei vor dem ersten Tag (Regel aus slice-418 und slice-420) fand die Zahl 262 und damit
  die Abweichung des Plans, bevor ein Tag stand. Der Review las alle 47 Tags und alle 24 ungetaggten Fälle gegen den
  Wortlaut und fand die zwei Tags, die der Basistext nicht trug; die Verifikation las die 46 Tags der Nacharbeit
  noch einmal und fand den einen, den die Nacharbeit selbst gesetzt hatte.
- **Was ging anders als geplant:** (a) Der Tag der Nacharbeit zu F-4 trug mehr, als der Fall prüft (V-2): Dieselbe
  Klasse wie F-1 und F-2 kehrte in der Nachrunde wieder (`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`). (b) Der
  Commit mit den Stempeln nach der Nacharbeit löschte zwei Stempel und nannte „Ergebnis von make test, make gates und
  make integration-test“ (V-1; `BEO-ALL/commit-loescht-stempel-seiner-einheiten`); `make stempel-check` meldete Exit 0,
  weil es die Einheiten selbst fuhr. (c) Die Zahlen des Plans (261, 66) waren um einen Fall zu klein
  (Planänderung 1).
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Folge-Slices dieser Closure** (wenige Träger, keiner je Befund; Bündelung vor Neuanlage): kein neuer Slice. Die
  vier Abweichungen gehen an
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
  (Architect, `wave-004-kern`; erweitert um Nr. 5 bis 8, `SPEC-236`/`SPEC-120`/`SPEC-235`, `SPEC-440` Nr. 6 i),
  `SPEC-455` Nr. 7, `SPEC-429` Nr. 11 i) mit `SPEC-299` Nr. 2 c); §1, DoD, §3, §5 und §6 nachgezogen, die Zeile in der
  Tabelle von `wave-004-kern` führt die Stellen). Die gelesenen offenen Pläne trugen keinen anderen Ort: slice-444
  (Typregistrierung, Schemaabfrage, Snapshot-Vergleich), slice-440 (Keycloak-Anbindung und Testkit), slice-442
  (Verbraucher-Projekt), slice-435, slice-436, slice-448 und slice-449 nennen keinen der vier Fälle. slice-434 nennt den
  Tresor in den Objektpfaden der Engine (Nr. 2, Nr. 13) und slice-414 macht den Fall von Abweichung 3 unter Last
  stabil, ohne seine Aussage zu ändern; beide stehen in slice-446 (Nr. 5, Nr. 7, §4, §6) als Stellen, die dieselbe
  Entscheidung betreffen. Die 21 Fälle ohne Tag (Selbstprüfungen, Fadenhygiene, Kontrollfälle, Hilfen der Testquelle)
  haben keinen Träger: Kein Satz trägt sie, und die Matrix führt keine Festlegung, die sie bräuchte; ob ein Satz dafür
  nötig ist, entscheidet der Architect.
- **Steering-Loop-Eintrag (Lerneintrag):** Regel 11 des Eintrags „seit slice-420“ geschärft, `liegt in`
  `docs/plan/planning/wave-011-testabdeckung.md` §5 (Eintrag „seit slice-447“) · seit slice-447: (11, geschärft) Ein
  Tag, den die Nacharbeit neu setzt, auch zu einem Befund „vergessene Zuordnung“, ist ein neuer Tag: Der Lauf liest ihn
  vor dem Commit Satz für Satz gegen den Rumpf, einschließlich dessen, was der Rumpf überspringt (`continue`, `?:
  return`, nicht geprüfte Zweige), und der Tag nennt allein die Teile, die der Fall prüft (V-2). Durchsetzung: Review
  und Verifikation; Auflösungs-Trigger: Closure der Welle `wave-011-testabdeckung`. Keine weitere Regel: „Tag nennt
  mehr“ trägt Regel 3, 7 und 9 (F-1, F-2), das Ist ohne Festlegung Regel 7 und 9 (F-3, F-5, V-3; die Suche fand die
  nähere Stelle, `SPEC-120`, `SPEC-235`, im KDoc des Falls nach), die Zahl im Plan Regel 10 (261 gegen 262), die
  Zuordnung am Review Regel 5 (F-4, F-6). Der Stempelverlust (V-1) hat einen Beobachtungs-Eintrag und noch keine Regel
  (einmal beobachtet, Ursache an den Dateien nicht ablesbar).
- **Beobachtungs-Register:** Evidence `slice-447.md` in `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (jetzt 7 Dateien),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (jetzt 14), `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-
  schweigt` (jetzt 9) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` (jetzt 4; Ausgang für `blf-testing`
  im `state.md`); neu `BEO-ALL/commit-loescht-stempel-seiner-einheiten` (V-1, eine Evidence-Datei, offen). Keine
  Evidence zu `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (der Merge von `main` verlief ohne Konflikt in der
  Matrix) und zu `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (kein Tag, den der Name allein trug, über die Befunde
  oben hinaus).
- **Belege:** Läufe des Implementers auf `a74a8ff43`: `make test` 0, `make spec-abdeckung` 0 (1111 Fälle mit Kennung,
  0 Befunde), `make umzugsbilanz` 0 (2309 gegen 2309), `make gates` 0, `make integration-test` 0, `make stempel-check`
  gültig. Läufe des Planners auf demselben Stand vor dem Move: `make spec-abdeckung` Exit 0 (46 von 48 Einheiten
  übernommen, Matrix byte-gleich, `git status` ohne Änderung an Matrix und Stempeln), Messbefehl 237. Die Läufe nach dem
  Move stehen im Bericht dieser Closure (`make gates`, `make docs-check-host`).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` — die Klasse dieses Slice;
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von
`main` neu erzeugt.

Alle berührten Sub-Areas GF.
