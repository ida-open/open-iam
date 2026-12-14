# Slice slice-445: Bestandsfälle ohne Kennung von blf-rules, blf-catalog, blf-process und blf-security taggen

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

**Verantwortlich:** Claude (Zweig `slice-445`).

**Autor:** Claude (Planner, Closure von
[slice-418](../done/slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Bestandsfall von `blf-rules`, `blf-catalog`, `blf-process` und `blf-security`, dessen Kommentar in der
Basis von slice-418 keine Kennung nannte und den ein Satz der Spezifikation trägt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, mit der Nummer, die der
Wortlaut der Festlegung trägt; ein Fall, den kein Satz trägt, steht mit Grund in §7. Der Bestand nach slice-418: 90 von
257 Fällen ohne Tag, davon `blf-rules` 18 von 18 (`RuleCheckerTest`), `blf-catalog` 16, `blf-process` 18 und
`blf-security` 38 (Messung aus `build/spec-abdeckung/faelle.tsv` am Kopf von slice-418; die Zahlen misst der Lauf beim
Start neu). Davon gehören nicht in diesen Slice: zwei Fälle, die zu Recht keinen Tag tragen (`SchemaQueryTest`
„maxAttempts unter 1“, `SnapshotFormTest` „derive kopiert die enumValues“), der Fall „ein Inhalt ohne payload“ in
`EventTriggerTest` (Träger
[slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md))
und die zwei Fälle „POL CT 20 …“ in `SecurityTest` (Träger
[slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)); es
bleiben 85. Der Hauptcode nennt die Stellen selbst (`RuleChecker.kt`: `SPEC-460` Nr. 5, `SPEC-461` Nr. 2 a) und b) und
Nr. 4, `SPEC-462` Nr. 2 bis 4, `SPEC-005` Nr. 2, `SPEC-027`); die Fälle sind darum die Lücke der Matrix, nicht die
Festlegungen.

Kandidaten aus dem Review und der Verifikation von slice-418 (F-7, V-6), nach Nummer gelesen, **nicht** gegen die
Rümpfe; der Lauf liest jeden gegen den Rumpf, bevor er den Tag setzt:

- `RuleCheckerTest`: „über mehrere Pakete höchstens ein Schreiber je Attribut und kein Zyklus“ (`SPEC-461` Nr. 2 a));
  „direkte und transitive Zyklen weisen mit `RULE_CYCLE_DETECTED` ab“ (`SPEC-011`, `SPEC-461` Nr. 2 a)); „liefert den
  dependencyGraph aus den attr-Knoten“ und „Relationspfad führt den Endtyp …“ (`SPEC-461` Nr. 2 b), `SPEC-027`);
  „DECIDE steht nicht im Graph …“ (`SPEC-461` Nr. 4); die Typfälle `coalesce`, `if`, `and`, `isNull`, `exists`
  (`SPEC-460` Nr. 5); die Fälle zur Prozessdefinition (`SPEC-462` Nr. 2 bis 4, `SPEC-005` Nr. 2).
- `RulePackageCatalogTest`: „bei CONFLICT läuft die Transaktion erneut, höchstens TRANSACTION_MAX_ATTEMPTS mal“
  (`SPEC-441` Nr. 2 e)); „ein zweiter Digest derselben Version“, „ohne Berechtigung keine Wirkung“ und „Übergabe vergibt
  sequence“ (`SPEC-041` g) (3), (4), (1)).
- `ProcessKernelTest`: „vorübergehend unlesbare Policy verbraucht keinen Schrittversuch“ (`SPEC-454` Nr. 3 c), Satz
  „`POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` zählen nicht“).
- `SecurityTest`: „Stand der Regel im Ereignis nur mit Kennung und Version zugleich“ (`SPEC-123` a)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Kein Tag für einen Fall, dessen Rumpf eine Festlegung nicht prüft, und keiner für einen Fall, der das Ist
  festschreibt, wo die Spezifikation schweigt — der Fall bleibt ohne Tag und steht mit Grund in §7; die Entscheidung
  darüber trägt der Architect
  ([slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  für Katalog und Prozess).
- Keine neuen Sätze in der Spezifikation — eine Lücke der Spezifikation ist Sache des Architects; der Slice nennt sie
  in §7 mit Träger.
- Keine neuen Fälle für `RuleChecker`, die slice-307 bis slice-309 für die Regelsprache bringen — jene Slices taggen
  ihre neuen Fälle selbst.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung folgt der Closure des letzten
  Nachtag-Slice.
- Kein Umbenennen von Fällen — ein umbenannter Fall wäre für `make umzugsbilanz` ein Wegfall.
- Kein Umzug von Fällen außer dem einen in §3 (Fall → Ziel): zehn Audit-Ketten-Fälle von `SecurityTest` nach
  `ChainedAuditWriterTest`, weil die Tags die Klasse über die Schwelle heben (Planänderung unten).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zuordnen: Jeder Fall der Gegenstandsliste in §3 trägt einen `@spec`-Tag mit der Nummer, die der Wortlaut der
      Festlegung trägt, oder steht in §7 mit Grund (kein Satz trägt ihn · der Rumpf prüft ihn nicht); die Liste der
      Kandidaten aus §1 ist abgearbeitet.
- [x] Umzug: Die zehn Audit-Ketten-Fälle von `SecurityTest` stehen unverändert in `ChainedAuditWriterTest`, `make
      umzugsbilanz` endet mit Exit 0, und `make solid-check` endet mit Exit 0 ohne neue Ausnahme; je Umzug liegt eine
      Mutationsprobe vor, die den umgezogenen Fall rot macht (§3).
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
| `blf/core/blf-rules/src/test/` (`RuleCheckerTest`) | update | 18 Bestandsfälle: KDoc mit `@spec` |
| `blf/core/blf-catalog/src/test/` (`RulePackageCatalogTest`, `FreigabenachweisTest`) | update | 13 und 1 Fälle ohne Tag, soweit ein Satz sie trägt |
| `blf/core/blf-process/src/test/` (`ProcessKernelTest`, `ProcessWorkerTest`) | update | 15 und 2 Fälle, wie oben |
| `blf/core/blf-security/src/test/` (`SecurityTest`, `AuditCheckpointSignaturesTest`, `CommandLedgerTest`, `PseudonymEqualityFormsTest`) | update | 25, 2, 2 und 7 Fälle, wie oben |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

- Vorgehen nach Nr. 5 der ADR, je Datei, ohne neue Fälle. Vor dem ersten Tag misst der Lauf Dateien, Fälle und Fälle
  ohne Tag je Modul aus `build/spec-abdeckung/faelle.tsv` gegen die Quellen und trägt die Zahlen und je Datei die
  Zeile „Datei, Fälle ohne Tag, erwartete Festlegungen“ in diese Liste nach.
- Messung vor dem ersten Tag, am Stand von `main` mit slice-418 (Zählung über `git show HEAD:<Datei>`: Fälle mit
  `@Test`, `@ParameterizedTest` oder `@TestFactory`; ohne Tag, wenn kein `@spec` im KDoc davor steht): 87 Fälle ohne
  Tag in neun Dateien; die 3 übrigen der 90 liegen in den ausgeschlossenen Dateien des §1. Je Datei „Fälle ohne Tag,
  erwartete Festlegungen“:
  - `RuleCheckerTest`: 18; `SPEC-460` Nr. 3 bis 6 und Nr. 11, `SPEC-461` Nr. 2 und Nr. 4, `SPEC-462` Nr. 2 bis 4,
    `SPEC-463`, `SPEC-465`, `SPEC-401`, `SPEC-011`, `SPEC-027`, `SPEC-186`.
  - `RulePackageCatalogTest`: 13; `SPEC-041` d) bis h), `SPEC-440` Nr. 6, `SPEC-441` Nr. 2 e), `SPEC-457` Nr. 3,
    `SPEC-461`, `SPEC-462` Nr. 1 a), `SPEC-463`, `SPEC-465`.
  - `FreigabenachweisTest`: 1 („INSTALLATION_ID ausserhalb der Form“); `SPEC-354`.
  - `ProcessKernelTest`: 15; `SPEC-124`, `SPEC-386`, `SPEC-401` Nr. 3, `SPEC-402`, `SPEC-441` Nr. 2 e), `SPEC-443`,
    `SPEC-454` Nr. 3, `SPEC-462` Nr. 2 und Nr. 6, `SPEC-465`, `SPEC-486`.
  - `ProcessWorkerTest`: 2; `SPEC-454` Nr. 4 und Nr. 7, `SPEC-462` Nr. 6 e).
  - `SecurityTest`: 27 ohne Tag, davon 2 („POL CT 20 …“) ausgeschlossen, 25 im Slice; `SPEC-382`, `SPEC-300`,
    `SPEC-383`, `SPEC-128`, `SPEC-123`, `SPEC-352`, `SPEC-441`, `SPEC-314`.
  - `AuditCheckpointSignaturesTest`: 2; `SPEC-222` Nr. 2 c).
  - `CommandLedgerTest`: 2; `SPEC-443`, `SPEC-444`.
  - `PseudonymEqualityFormsTest`: 7; `SPEC-235` Nr. 7, `SPEC-236`, `SPEC-237`, `SPEC-441` Nr. 2 g).
- **Planänderung vor dem Code:** Wortlaut davor: „Kein Umbenennen von Fällen“ und keine Umzüge; der Slice ändert
  nur Kommentare. Wortlaut danach: Zehn Fälle ziehen von `SecurityTest` nach `ChainedAuditWriterTest` im selben
  Paket, Namen und Rümpfe unverändert, samt den Hilfen `draft`, `identityChanges` und `sourceAndTargetChanges`.
  Grund: Detekt zählt KDoc-Zeilen gegen `MAX_LINES_PER_CLASS` (600). `SecurityTest` besteht auf `main` mit 806 Zeilen
  und scheitert mit den Tags bei 875; der Spielraum liegt bei 20 bis 34 Zeilen, die 25 Fälle brauchen etwa 45. Die
  Schwelle bleibt, eine Ausnahme entsteht nicht. Der Umzug steht in einem eigenen Commit nach den Tags; der Commit der
  Tags ist ein Zwischenstand mit rotem `make solid-check` und die Tags der zehn Fälle wandern mit dem Umzug.
  Planänderung zur Reihenfolge: Wortlaut davor: „Der Umzug steht im eigenen Commit vor den Tags.“ Grund: Die Schwelle
  zeigte sich erst am Lauf mit den Tags; die Historie führt die Reihenfolge, wie sie war.
- Das Review liest jeden neuen Tag gegen den Wortlaut der Festlegung und den Rumpf (`AGENTS.md` §3.7, letzter Absatz).
- Kosten der Läufe: Ein Kommentar in `src/test` ändert den Hash der Einheit des Moduls und jeder Einheit, die das
  Projekt im Klassenpfad nennt (`docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks); `make gates` schreibt
  die Stempel, `make stempel-check` nennt eine Integrationseinheit ohne gültigen Stempel.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `SecurityTest` „die Kette beginnt mit dem Hash der Mandantenkennung und verknuepft jedes Glied mit dem vorigen“ | `ChainedAuditWriterTest` „die Kette beginnt mit dem Hash der Mandantenkennung und verknuepft jedes Glied mit dem vorigen“ | Ziel hält alles |
| `SecurityTest` „Stand der Regel im Ereignis nur mit Kennung und Version zugleich, beide im Hash“ | `ChainedAuditWriterTest` „Stand der Regel im Ereignis nur mit Kennung und Version zugleich, beide im Hash“ | Ziel hält alles |
| `SecurityTest` „ergänzte Audit-Inhalte werden versiegelt und unverändert übergeben“ | `ChainedAuditWriterTest` „ergänzte Audit-Inhalte werden versiegelt und unverändert übergeben“ | Ziel hält alles |
| `SecurityTest` „Richtlinienänderung trägt je Kette ihren Geltungsraum und numerische Bitlängen“ | `ChainedAuditWriterTest` „Richtlinienänderung trägt je Kette ihren Geltungsraum und numerische Bitlängen“ | Ziel hält alles |
| `SecurityTest` „Audit prüft alle I-JSON-Werte vor dem ersten Append eines Pakets“ | `ChainedAuditWriterTest` „Audit prüft alle I-JSON-Werte vor dem ersten Append eines Pakets“ | Ziel hält alles |
| `SecurityTest` „der übergebene Kettengeltungsraum gilt auch aus einer Installationstransaktion“ | `ChainedAuditWriterTest` „der übergebene Kettengeltungsraum gilt auch aus einer Installationstransaktion“ | Ziel hält alles |
| `SecurityTest` „kanonischer Inhalt ohne optionale Felder gleicht dem festen Vektor, kein Schluessel ohne Wert“ | `ChainedAuditWriterTest` „kanonischer Inhalt ohne optionale Felder gleicht dem festen Vektor, kein Schluessel ohne Wert“ | Ziel hält alles |
| `SecurityTest` „kanonischer Inhalt mit allen Feldern gleicht dem festen Vektor, Zeit nach SPEC-268, Zahl und Kennzeichen typisiert“ | `ChainedAuditWriterTest` „kanonischer Inhalt mit allen Feldern gleicht dem festen Vektor, Zeit nach SPEC-268, Zahl und Kennzeichen typisiert“ | Ziel hält alles |
| `SecurityTest` „drift und governance gehen in den Hash ein, jedes Feld aendert ihn“ | `ChainedAuditWriterTest` „drift und governance gehen in den Hash ein, jedes Feld aendert ihn“ | Ziel hält alles |
| `SecurityTest` „before und after tragen nur JSON-Werte“ | `ChainedAuditWriterTest` „before und after tragen nur JSON-Werte“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-418](../done/slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md)
liegt in `done/` und ist auf `main` gemergt (Tags und KDocs der Dateien aus §3 stehen dort), und kein Slice in
`in-progress/` ändert Testdateien eines dieser vier Module in großem Umfang (Ort: die Pläne in `in-progress/`,
insbesondere
[slice-307](../open/slice-307-text-regelausdruecke-anbinden.md),
[slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) und
[slice-309](../open/slice-309-datums-regelausdruecke-anbinden.md) für `RuleCheckerTest`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als die Hälfte der Fälle verlangt ein Urteil, das der Wortlaut nicht trägt;
  dann teilt der Planner nach Modulen, und die Fälle ohne tragenden Satz gehen mit Nummer an den Architect (Ort: §7).
- `in-progress` → `open` (blockiert): Einer der Slices aus slice-307 bis slice-309 ändert `RuleCheckerTest` in großem
  Umfang und hält `in-progress/`.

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

- Ein Tag, der einen Fall für eine Festlegung zählt, die sein Rumpf nicht prüft: Die Nummern des Plans sind nach der
  Nummer gelesen, nicht gegen die Rümpfe; der Lauf liest den Rumpf zuerst, das Review jeden neuen Tag.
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

- **Stand der Closure:** Kopf des Implementers `8382fadf9` (Basis und `main` `485ee278b`; `main` liegt im Zweig, letzter
  Merge `e432702fb`). Review F-1 bis F-6 und Verifikation V-1 bis V-5 sind im Slice geschlossen oder tragen unten
  einen Träger; die Closure ändert keine Testquelle.
- **Gegenstand und Ergebnis:** Die Testquellen von `blf-rules`, `blf-catalog`, `blf-process` und `blf-security` tragen
  für 85 Bestandsfälle, die kein Tag trugen, den `@spec`-Tag mit der Nummer, die der Wortlaut der Festlegung trägt:
  18 in `blf-rules`, 14 in `blf-catalog`, 17 in `blf-process`, 36 in `blf-security`. Fünf Fälle tragen zu Recht keinen
  Tag (unten). Zehn Fälle von `SecurityTest` stehen unverändert in `ChainedAuditWriterTest` (derselbe Paketpfad, Namen
  und Rümpfe gleich, samt `draft`, `identityChanges`, `sourceAndTargetChanges`); `make umzugsbilanz` endet mit Exit 0
  (Fälle 2309 gegen 2309, zehn Hinweise „Ziel haelt alles“, keine Befunde). Der Diff ändert in `blf/` allein Kommentare
  und KDoc und den Umzug: Review und Verifikation verglichen die Quellen ohne Kommentare und Leerraum (acht Dateien
  gleich, Gegenprobe an einem geänderten Literal); kein Hauptcode, keine Änderung an `spec/`, kein Fall umbenannt,
  keine Assertion geändert, kein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff.
- **Zahlen** (Messung der Verifikation aus `build/spec-abdeckung/faelle.tsv`, `awk -F'\t'
  'index($1,"blf/core/<modul>/")==1 && $5!="Contract"'`, Spalte 4 ≠ `-`, eindeutige Paare aus Datei und Fall):

  | Modul | Fälle | mit Tag vorher | mit Tag nachher | neu |
  |---|---|---|---|---|
  | `blf-rules` | 18 | 0 | 18 | 18 |
  | `blf-catalog` | 163 | 147 | 161 | 14 |
  | `blf-process` | 22 | 4 | 21 | 17 |
  | `blf-security` | 54 | 16 | 52 | 36 |

  „Vorher“ ist nachher minus neu. Lücken vor dem Slice 90 (18 + 16 + 18 + 38), davon fünf ausgeschlossen, 85 im Umfang,
  Fälle 257 (18 + 163 + 22 + 54), wie Plan §1. Stempel gegen `main`: 24 Dateien geändert, keine gelöscht, keine neu;
  `make stempel-check` meldet keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)), `make integration-test` ist nicht nötig.
- **Mutationsprobe zum Umzug** (DoD Punkt 2, V-2): Der Review fuhr in einem Wegwerf-Arbeitsbaum zwei Mutationen in
  `ChainedAuditWriter.kt` (Prüfung `ScopeViolation` entfernt; Kettenwurzel verändert) gegen `:blf-security:test --tests
  '*ChainedAuditWriterTest'`: drei von zehn umgezogenen Fällen wurden rot (Kettenwurzel, Geltungsraum, Versiegelung).
  „Je Umzug“ gilt hier als ein Umzug (zehn Fälle in eine Klasse), nicht als je Fall: Eine Mutationsprobe je Fall belegte
  den Umzug nicht besser, weil sich der Rumpf nicht ändert und `make umzugsbilanz` jeden Namen einzeln hält.
- **Ausnahmen, fünf Fälle ohne Tag, Grund je Fall:** `SchemaQueryTest` „maxAttempts unter 1“ und `SnapshotFormTest`
  „derive kopiert die enumValues“: kein Satz trägt sie, zu Recht ohne Tag (Plan §1); `EventTriggerTest` „ein Inhalt
  ohne payload“: Träger [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  Nr. 6; zwei Fälle „POL CT 20 …“ in `SecurityTest`: Träger
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)
  (die Katalog-Kennung steht in einer eingerückten Tabelle; der Verweis steht in dessen §1 Nr. 1). Kennungen, die der
  Kommentar der Basis nannte und der Kopf nicht mehr nennt: keine (Review: kein zweiter Tag ersetzt den ersten).
- **Abweichungen zwischen Fall und Festlegung** (die KDocs nennen das Ist, die Entscheidung setzt die Nummer des
  Trägers; bündeln statt je Abweichung ein Slice, kein neuer Slice):
  - an [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
    (Architect; neu Nr. 7 bis 13, §1, DoD, §3 bis §6 und die Tabelle von `wave-004-kern` nachgezogen):
    Nr. 7 `RulePackageCatalogTest` „ohne Berechtigung keine Wirkung und kein Ereignis“ (`REJECTED`-Ereignis der
    Abweisung, `SPEC-041` e) und h); F-1, V-4), Nr. 8 `FreigabenachweisTest` „eine INSTALLATION_ID ausserhalb der Form
    …“ (`SPEC-354`), Nr. 9 `ProcessKernelTest` „der Lauf ueber alle Mandanten fragt allein die aktiven“ (`SPEC-486`
    Nr. 1 a)), Nr. 10 `ProcessWorkerTest` zwei Fälle „Bereinigungsfehler hält …“ (`SPEC-454` Nr. 4 und Nr. 7,
    `SPEC-462` Nr. 6 e)), Nr. 11 `ProcessKernelTest` „END_ASSIGNMENT wiederholt …“, „ASSIGN_ROLE wiederholt …“ und
    „Konflikte vor und nach Replay-Umschalten …“ (Sperren je Versuch, Umschalten, `SPEC-386` Nr. 6), Nr. 12
    `RuleCheckerTest` „den Typ eines Feldes nennt die Deklaration des Befehls“ (`identityId` `TEXT` gegen `UUID`,
    `SPEC-462` Nr. 4; F-2), Nr. 13 `RulePackageCatalogTest` „der Graph einer alten Definition bleibt lesbar“
    (`SPEC-462` Nr. 1 a)).
  - an [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
    (Architect; neu Nr. 9 bis 12, weil `SPEC-441` Nr. 2 g) und `SPEC-128` dort in Nr. 1 und Nr. 4 entschieden
    werden): Nr. 9 `AuditCheckpointSignaturesTest` „Unterschiede in exakter Long-Darstellung …“ (`SPEC-222` Nr. 2 c)),
    Nr. 10 `ChainedAuditWriterTest` „Audit prüft alle I-JSON-Werte …“, „der übergebene Kettengeltungsraum …“ und
    „before und after tragen nur JSON-Werte“ (`SPEC-441` Nr. 2 g), `SPEC-314` Nr. 4 b)), Nr. 11 `SecurityTest`
    „Laufzeitabbrueche …“ (Feldwerte `ABORTED`, `SPEC-128`, `SPEC-382` Nr. 1 b); F-6), Nr. 12 `SecurityTest`
    „Abweisung inaktiver Identitaet …“ und „Provider-Ausfall bleibt POLICY_UNAVAILABLE wenn der Log-Handler wirft“
    (werfender Handler, `SPEC-382` Nr. 2 c); F-3).
  - Die gelesenen offenen Pläne trugen keinen anderen Ort: slice-446 (`blf-testing`, Nr. 1 bis 8) und slice-440
    (Keycloak, Testkit) nennen keinen dieser Fälle.
  - Die Fälle `PseudonymEqualityFormsTest` und „POL CT 20“ in `SecurityTest`: Der Verweis auf „POL CT 20“ steht in
    slice-442 (§1 Nr. 1, §3); `PseudonymEqualityFormsTest` trägt ihre sieben Tags nach dem Wortlaut (Review: ohne
    Befund) und braucht keinen Träger.
- **Wand `ProcessKernelTest`** (V-1): ab der Zeile `class` 567 Zeilen, 33 unter `MAX_LINES_PER_CLASS` (600,
  `SPEC-180`). Kein neuer Slice dafür: Der Hinweis steht in §6 von slice-444 (Nr. 9 und Nr. 11 ändern KDoc dieser
  Klasse) und in §6 von [slice-337](../open/slice-337-prozesskern-belegen.md) (Fälle zum Prozesskern), mit dem Weg:
  Spielraum vorher messen, sonst Fälle mit Eintrag in `### Fall → Ziel` in eine Klasse desselben Pakets ziehen, die
  Schwelle bleibt. Spielraum der übrigen Klassen (Review): `SecurityTest` 157, `ChainedAuditWriterTest` 259,
  `RuleCheckerTest` 177, `RulePackageCatalogTest` 325, `PseudonymEqualityFormsTest` 385.
- **Review:** [Review](../../../reviews/2026-12-14-slice-445-review.md) (F-1 bis F-6, 0 HIGH, 1 MEDIUM, 3 LOW, 2 INFO),
  Freigabe mit Nacharbeit, eine Runde (`5c34c25b8`). Ausgang je Befund:
  - F-1 (MEDIUM, KDoc „kein Ereignis, gilt so im Code“ gegen `SPEC-041` e) und h)): im Slice geschlossen, das KDoc nennt
    den Aufbau des Falls (Stand-In wirft ohne Ereignis) und das `REJECTED`-Ereignis, das der Fall nicht prüft; die
    Frage, ob der Fall es prüfen soll, trägt slice-444 Nr. 7. Der Name bleibt (Umbenennen wäre für `make umzugsbilanz`
    ein Wegfall).
  - F-2 (LOW, `identityId` `TEXT`/`UUID`): im Slice geschlossen, KDoc nennt die Abweichung, Tag `SPEC-457` Nr. 3 neu;
    Träger slice-444 Nr. 12. F-3 (LOW, werfender Log-Handler ohne Hinweis): im Slice geschlossen, beide Fälle tragen
    den Hinweis; Träger slice-448 Nr. 12.
  - F-4 (LOW, Plan sagt Umzug vor den Tags): im Slice geschlossen, Plan §3 nennt die Reihenfolge, wie die Historie
    sie führt (`879c170b3` Tags, `4b85ee3a9` Umzug; `879c170b3` ist ein Zwischenstand mit rotem `make solid-check`).
  - F-5 (INFO, Tag `SPEC-352` Nr. 1 breiter als der Fall): im Slice geschlossen, der Tag nennt „installationId statt
    tenantId“. F-6 (INFO, drei Fälle halten Ist ohne Satz): im Slice geschlossen, KDoc nennt es; Träger slice-444
    Nr. 11 und Nr. 13, slice-448 Nr. 11.
  - Die Klasse „Ist-Hinweis falsch oder fehlt“ (F-1 bis F-3) schloss die Nacharbeit über alle neun Dateien; die
    Verifikation fand in der Stichprobe keinen weiteren Fall.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-445-verifikation.md), Verdikt erfüllt, keine
  Auflage (0 HIGH, 0 MEDIUM, 0 LOW, 5 INFO); zehn Tags gegen den Wortlaut gelesen, Nur-Kommentare-Vergleich mit
  Gegenprobe, Umzug als Teilfolge der Basis. Ausgang:
  - V-1 (Wand `ProcessKernelTest`, 33 Zeilen): Träger slice-444 §6 und slice-337 §6 (oben). V-2 („je Umzug“): gelesen
    als ein Umzug (Mutationsprobe oben). V-3 (wortgleicher Ist-Hinweis an `END_ASSIGNMENT` und `ASSIGN_ROLE`):
    hingenommen, er driftet nur mit einer Änderung der Stelle und wird mit slice-444 Nr. 11 zusammen entschieden.
    V-4 (Fallname „… und kein Ereignis“): slice-444 Nr. 7. V-5 (Zahl der übernommenen Einheiten wechselt mit der
    Stichprobe): kein Befund, belegt ist `Selbstprobe und Stempel gueltig`.
- **Risiken aus §6, Ausgang:** (1) Tag zählt eine Festlegung, die der Rumpf nicht prüft: eingetreten (F-1, F-2, F-5),
  im Slice geschlossen, Reste in den Trägern oben. (2) Der Slice ändert den Eingang vieler Einheiten: eingetreten, 24
  Stempel geändert, `make gates` fuhr sie, keiner gelöscht, `make stempel-check` grün. (3) Matrix nach einem Merge von
  `main` veraltet: für diesen Stand entfallen (Matrix nach `e432702fb` neu erzeugt, `git merge-tree` ohne Konflikt);
  weiter offen für den Merge nach `main`, wenn ein anderer Slice zuerst geht
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`: Konflikt in der Matrix, neu erzeugen, nie von Hand lösen).
- **Was hat funktioniert:** Die Messung je Datei vor dem ersten Tag (87 gegen den Plan) stimmte; der Nur-Kommentare-
  Vergleich ohne Kommentare und Leerraum belegte „keine Assertion geändert“ in Review und Verifikation getrennt, und
  zusammen mit `make umzugsbilanz` (2309 gegen 2309) auch den Umzug. Der Review verlangte den Schluss der Klasse über
  alle neun Dateien statt der drei Einzelstellen, und die Verifikation fand danach keinen Fall mehr.
- **Was ging anders als geplant:** (a) Die Tags zuerst, der Umzug danach: Die KDocs hoben `SecurityTest` auf 875 Zeilen
  über die Schwelle 600 (Plan §3, Planänderung); die Messung des Plans nannte den Spielraum (20 bis 34 Zeilen), aber
  nicht, dass 25 Fälle etwa 45 brauchen. Plan §3 trägt die Planänderung nach, die Schwelle blieb, eine Ausnahme
  entstand nicht; der Zwischenstand `879c170b3` ist rot unter `make solid-check`. (b) F-1 bis F-3: Die Klasse
  „Ist-Hinweis falsch oder fehlt“ kehrt seit slice-418, slice-419 und slice-447 wieder
  (`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`); F-1 war MEDIUM, weil der Satz „gilt so im Code“ den Aufbau
  des Falls beschrieb, nicht den Code. (c) Die Messdatei
  `stempel/test-blf-testing-jdk21.abdeckung` änderte bei gleichem Eingang bei jedem Lauf eine Zeile in
  `MemoryProcessEngine` und `MemoryLocks` (zweimal vom Koordinator beobachtet); der Slice committet sie nicht
  (`BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`, Evidence slice-445).
- **Doku-Update:** keiner. Der Diff ändert Kommentare, einen Umzug in Testquellen, Stempel, die Matrix und Pläne, keinen
  öffentlichen Vertrag. Validator: n/a (interne Wartung der Testkommentare).
- **Folge-Slices dieser Closure** (wenige Träger, keiner je Befund; Bündelung vor Neuanlage): kein neuer Slice.
  Die Abweichungen gehen als Nr. 7 bis 13 an slice-444 und als Nr. 9 bis 12 an slice-448 (oben); beide stehen in
  `wave-004-kern`.
- **Steering-Loop-Eintrag (Lerneintrag):** Regel 9 des Eintrags „seit slice-419“ geschärft, `liegt in`
  `docs/plan/planning/wave-011-testabdeckung.md` §5 (Eintrag „seit slice-445“) · seit slice-445: (9, geschärft) Ein Satz
  „gilt so im Code“ liest den Hauptcode der Stelle, nicht den Aufbau des Falls; erzeugt ein Stand-In oder Double das
  Ist, nennt das KDoc den Aufbau und die Stelle der Spezifikation, die der Fall nicht prüft. Durchsetzung: Review und
  Verifikation; Auflösungs-Trigger: Closure der Welle `wave-011-testabdeckung`. Keine weitere Regel: Die Klasse am
  Tag (F-2, F-5) trägt Regel 3, 7 und 9, die Zahlen Regel 10, den Schluss der Klasse über die Datei Regel 11 (in der
  Verifikation ohne Wiederkehr); der Umzug wegen der Schwelle trägt `make solid-check`, und die Wand
  `ProcessKernelTest` hat Träger statt Regel.
- **Beobachtungs-Register:** Evidence `slice-445.md` in `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`
  (jetzt 10 Dateien), `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (15),
  `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` (5; Ausgang für die vier Module im `state.md`),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (8) und `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` (6). Keine
  Evidence zu `BEO-ALL/commit-loescht-stempel-seiner-einheiten` (V-1 aus slice-447 kehrte nicht wieder: kein Stempel
  gelöscht) und zu `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (der Fallname „… und kein Ereignis“ ist F-1 und dort
  gezählt).
- **Belege:** Läufe des Implementers auf `8382fadf9`: `make gates` Exit 0, `make spec-abdeckung` Exit 0,
  `make umzugsbilanz` Exit 0 (2309 gegen 2309). Läufe der Verifikation: `make umzugsbilanz`, `make solid-check` (Exit 0,
  keine neue Ausnahme), `make stempel-check`, `make spec-abdeckung-selbsttest` (24 Beispiele, 47 Mutationen). Lauf des
  Planners auf dem Kopf vor dem Move: `make spec-abdeckung` Exit 0 (46 von 48 Einheiten übernommen, 1196 Fälle mit
  Kennung, 552 Festlegungen ohne Nachweis, 0 Befunde), Matrix und Stempel byte-gleich zum Commit, `git status` ohne
  Änderung. Die Läufe nach dem Move stehen im Bericht dieser Closure (`make gates`, `make docs-check-host`).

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
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
