# Slice slice-418: Testkommentare von blf-catalog, blf-process, blf-rules und blf-security in Tag-Form bringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1 und Nr.
5) · [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Zweig `slice-418`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen (`src/test`) von
`blf-catalog`, `blf-process`, `blf-rules` und `blf-security` heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 22 Testdateien mit 257 Fällen, davon ohne Kennung im Kommentar eine Datei mit 13 Fällen im Katalog,
eine in `blf-process` mit 2, eine in `blf-rules` mit 18 und drei in `blf-security` mit 11 (Messung vom 2026-12-13; die
Zahlen misst der Lauf beim Start neu).

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Zuordnung für Fälle, deren Kommentar keine Kennung nennt — das ist kein Umformen, sondern ein neues Urteil
  gegen den Wortlaut der Spezifikation; die Fälle der Test-Slices tragen ihre Tags selbst, der Rest bleibt unter *Ohne
  Nachweis* sichtbar, und §7 nennt je Datei die Zahl der Fälle ohne Kennung.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung darüber ist der erste
  Re-Evaluierungs-Trigger der ADR und folgt der Closure des letzten Nachtag-Slice, nicht ihr voraus.
- Kein Umbenennen von Fällen — die Kennung gehört in das KDoc, nicht in den Namen; ein umbenannter Fall wäre für `make
  umzugsbilanz` ein Wegfall.
- Keine Testquellen anderer Module und keine Quellsätze `integration` und `durchstich` — jede Gruppe hat einen eigenen
  Slice (Tabelle in §3), damit sich die Läufe nicht überschneiden.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Umformen: Die Testquellen von `blf-catalog`, `blf-process`, `blf-rules` und `blf-security` nennen keine Kennung
      aus Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne
      Prüfung, Fall ohne Kennung) steht mit Datei in §7.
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

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Testquellen (`src/test`) von `blf-catalog`, `blf-process`, `blf-rules` und `blf-security` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Je Datei mit Fällen (gemessen auf der Basis `f879e1d0d`; Pfade unter `blf/core/<Modul>/src/test/…`; Hilfsdateien ohne
Fall tragen keine Zeile, ihre Kennungen entfallen nach Plan §7):

- `blf-catalog`:
  - `catalog/FreigabenachweisTest.kt`, 31 Fälle;
    Kennungen im Kommentar: `SEC-06`, `SEC-41`, `SEC-52`, `SPEC-041` a);
    erwartete Festlegungen: `SPEC-041` b) bis i), `SEC-06`, `SEC-41`, `SEC-52`, `SPEC-463` Nr. 6 c)
  - `catalog/RulePackageCatalogTest.kt`, 13 Fälle;
    Kennungen im Kommentar: keine;
    erwartete Festlegungen: keine (kein Fall hat eine Kennung im Kommentar)
  - `catalog/TenantAllowlistTest.kt`, 31 Fälle;
    Kennungen im Kommentar: `SPEC-302`, `SPEC-336` Nr. 1 bis 3 und 5, `SPEC-441` Nr. 2 e),
    `SPEC-463` Nr. 6 c), `SPEC-123` a), zwei Lastenheft-Kennungen;
    erwartete Festlegungen: `SPEC-336`, `SPEC-302`, `SPEC-441` Nr. 2 e), `SPEC-463` Nr. 6 c)
  - `catalog/UebernommeneAllowlistTest.kt`, 7 Fälle;
    Kennungen im Kommentar: `SPEC-041` d) und e), `SPEC-185`, `SPEC-336` Nr. 4 und 5,
    eine Lastenheft-Kennung;
    erwartete Festlegungen: `SPEC-041` d) und e), `SPEC-185`, `SPEC-336` Nr. 4 und 5
  - `catalog/snapshot/SchemaQueryTest.kt`, 12 Fälle;
    Kennungen im Kommentar: `SPEC-255` Nr. 5;
    erwartete Festlegungen: `SPEC-255` Nr. 5, `SPEC-383`, `SPEC-300`, `SPEC-120`,
    `SPEC-042` h), `SPEC-441` Nr. 2 e), `SPEC-445`
  - `catalog/snapshot/SnapshotComparatorTest.kt`, 17 Fälle;
    Kennungen im Kommentar: `SPEC-255` Nr. 3;
    erwartete Festlegungen: `SPEC-255` Nr. 3
  - `catalog/snapshot/SnapshotFormTest.kt`, 11 Fälle;
    Kennungen im Kommentar: `SPEC-253` Nr. 4 d), `SPEC-255` Nr. 1;
    erwartete Festlegungen: `SPEC-253` Nr. 4 d), `SPEC-255` Nr. 1 und 2
  - `catalog/types/TypeExtensionTest.kt`, 5 Fälle;
    Kennungen im Kommentar: `SPEC-253` Nr. 8;
    erwartete Festlegungen: `SPEC-253` Nr. 8 c) und d), Nr. 9
  - `catalog/types/TypeMarkingsTest.kt`, 7 Fälle;
    Kennungen im Kommentar: `SPEC-253` Nr. 12 d);
    erwartete Festlegungen: `SPEC-253` Nr. 12 d), `SPEC-440` Nr. 6 i)
  - `catalog/types/TypeRegistryBoundariesTest.kt`, 8 Fälle;
    Kennungen im Kommentar: `SPEC-253` Nr. 2, `SPEC-262`;
    erwartete Festlegungen: `SPEC-253` Nr. 2, 4 f) und g), `SPEC-262`
  - `catalog/types/TypeRegistryInvalidTest.kt`, 10 Fälle;
    Kennungen im Kommentar: `SPEC-253` Nr. 4 f);
    erwartete Festlegungen: `SPEC-253` Nr. 4 f)
  - `catalog/types/TypeRegistryTest.kt`, 11 Fälle;
    Kennungen im Kommentar: `SPEC-253`, `SPEC-254`, `SPEC-255` Nr. 1;
    erwartete Festlegungen: `SPEC-253`, `SPEC-254`, `SPEC-255` Nr. 1 und 2, `SPEC-002`
- `blf-process`:
  - `process/EventTriggerTest.kt`, 4 Fälle;
    Kennungen im Kommentar: `SPEC-440` Nr. 6 h), `SPEC-465` Nr. 4;
    erwartete Festlegungen: `SPEC-465` Nr. 4, `SPEC-440` Nr. 6 h)
  - `process/ProcessKernelTest.kt`, 16 Fälle;
    Kennungen im Kommentar: `SPEC-454` Nr. 3 c);
    erwartete Festlegungen: `SPEC-454` Nr. 3 c) und Nr. 11
  - `process/adapter/driving/ProcessWorkerTest.kt`, 2 Fälle;
    Kennungen im Kommentar: keine;
    erwartete Festlegungen: keine
- `blf-rules`:
  - `rules/RuleCheckerTest.kt`, 18 Fälle; Kennungen im Kommentar: keine; erwartete Festlegungen: keine
- `blf-security`:
  - `security/AuditCheckpointSignaturesTest.kt`, 2 Fälle; Kennungen im Kommentar: keine; erwartete Festlegungen: keine
  - `security/CommandLedgerTest.kt`, 2 Fälle; Kennungen im Kommentar: keine; erwartete Festlegungen: keine
  - `security/OperatorBindingCodecTest.kt`, 3 Fälle;
    Kennungen im Kommentar: `SPEC-357` Nr. 1;
    erwartete Festlegungen: `SPEC-357` Nr. 1
  - `security/OperatorBindingValidationTest.kt`, 12 Fälle;
    Kennungen im Kommentar: `SPEC-095` f), `SPEC-357` Nr. 2 und 7 a), `SPEC-506` Nr. 1;
    erwartete Festlegungen: dieselben
  - `security/SecurityTest.kt`, 28 Fälle; Kennungen im Kommentar: keine; erwartete Festlegungen: `SPEC-268` (ein Fall)
  - `security/pseudonym/PseudonymEqualityFormsTest.kt`, 7 Fälle;
    Kennungen im Kommentar: keine;
    erwartete Festlegungen: keine

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-catalog` | [slice-407](../done/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) (Katalog der Rollen- und Vormerkungsquelle, Testkit), Slices aus wave-004-kern, die den Katalog ändern | Fälle, die heute keinen Tag tragen | jetzt |
| `blf-process` | [slice-337](../open/slice-337-prozesskern-belegen.md) | Fälle, die heute keinen Tag tragen | jetzt; Konflikt nur, wenn slice-337 vorher in `in-progress/` geht |
| `blf-rules` | Slices aus wave-004-kern zur Regelsprache (slice-307, slice-308, slice-309) | Fälle, die heute keinen Tag tragen | jetzt |
| `blf-security` | — (Test-Slices geschlossen) | Fälle, die heute keinen Tag tragen | jetzt |

Kosten der Läufe: Eingang einer Test-Einheit sind die Verzeichnisse der Projekte, die Gradle in ihrem Klassenpfad
nennt ([`docs/developer/bauen-und-testen.md`](../../../developer/bauen-und-testen.md) §Stempel der Test-Tasks). Ein
Kommentar in `src/test` ändert damit den Hash der Einheit des Moduls und jeder Einheit, die das Projekt im Klassenpfad
nennt; `make test` fährt sie, statt zu übernehmen, und `make gates` schreibt neue Stempel. Das ist der erwartete
Stand, nicht belegt; der Lauf nennt je Einheit `gelaufen` oder `uebernommen`. Eine Integrationseinheit, deren Hülle
das Modul einschließt, ist danach ohne gültigen Stempel; `make stempel-check` nennt sie, und die Closure fährt `make
integration-test` mit Docker. Jedes Bestandsmodul ohne Docker-Bedarf bleibt bei `make test`.

- Vorgehen nach Nr. 5 der ADR, je Datei: Kennung im KDoc der Klasse oder des Falls wird `@spec`, der Unterpunkt bleibt
  Freitext; eine Kennung im Zeilenkommentar im Rumpf wandert als `@spec` an das KDoc des Falls; ein Fall, der die
  Festlegung nicht prüft, bekommt den Tag nicht. Ein Tag an der Klasse gilt für jeden Fall (Nr. 1 e)); prüfen
  verschiedene Fälle verschiedene Festlegungen, sitzt der Tag am Fall.
- Das Review liest jeden Tag, der aus einem Zeilenkommentar an das KDoc wandert, vollständig gegen den Wortlaut der
  Festlegung, den Rest stichprobenweise je Datei (`AGENTS.md` §3.7, letzter Absatz). Satztabelle und Zustandsraum der
  DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt Kommentare um; das Review hält die
  Zuordnung Tag → Festlegung gegen den Wortlaut.
- Erkennung: Fall und Klasse liefert `tools/repo/umzugsbilanz.sh`; `make spec-abdeckung` nennt einen Tag an einer
  Klasse ohne Fall als Hinweis und einen Tag vor keinem Ziel als Befund `ohne-ziel`.
- Messung am Start: Zahl der Dateien, Fälle und Kennungen je Modul, mit `grep` über die Quellen; trägt der Lauf sie
  nicht, teilt der Planner nach Modulen (§4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`; kein Slice dieser Gruppe wartet; sie kann
starten, sobald ein Platz frei ist. Kein Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in
großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf;
  dann teilt der Planner die Gruppe nach Modulen.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in
  großem Umfang; das Umformen dieses Moduls wartet auf dessen Closure.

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

- Ein Tag an der Klasse gilt für jeden ihrer Fälle
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e)); eine Klasse, deren
  Fälle verschiedene Festlegungen prüfen, meldet Nachweise, die einzelne Fälle nicht tragen. Das Umformen setzt den
  Tag dann an die Fälle statt an die Klasse.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein
  Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird neu erzeugt.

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

- **Gegenstand und Ergebnis:** Die Testquellen von `blf-catalog`, `blf-process`, `blf-security` und `blf-rules` nennen
  ihre Kennungen in Tag-Form, wo der Fall sie prüft; `blf-rules` hat keine Kennung im Kommentar der Basis und keinen
  Tag. Der Diff von der Basis (`f879e1d0d`, Anspruchs-Commit) bis zum Kopf vor der Closure (`ab7bd62e4`) ändert allein
  Kommentare und KDoc (Vergleich der Quellen ohne Kommentare und Leerraum: 23 von 23 Quelldateien gleich, `make
  umzugsbilanz` 2309 gegen 2309 Fälle, 0 Befunde; die Verifikation fuhr beides selbst). Kein Fall ist umbenannt, keine
  Assertion geändert.
- **Zahlen (`git diff --shortstat main HEAD` auf `ab7bd62e4`, der Diff dieses Zweigs gegen `main`):** 42 Dateien, 988
  Einfügungen, 121 Löschungen; davon 23 Testquellen (459 Einfügungen, 80 Löschungen; `git diff --shortstat main HEAD --
  blf/core`), die Matrix, der Plan, zwei Reports und 15 Stempeldateien. Die 23 Testquellen: 16 Dateien mit Fällen
  (`blf-catalog` 11, `blf-process` 2, `blf-security` 3) und sieben Hilfsdateien ohne Fall (`blf-catalog` sechs,
  `blf-process` eine); sechs der 22 Dateien mit Fällen blieben unverändert (keine Kennung im Kommentar der Basis).
  Fälle mit Tag, gemessen aus `build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung` auf `ab7bd62e4` (Fälle je
  Datei und Modul als verschiedene Paare Datei/Fall der Zeilen unter `blf/core/blf-<Modul>/src/test`; die Zeilen mit
  `awk -F'\t' 'NR>1 && $1 ~ /blf\/core\/blf-(catalog|process|rules|security)\/src\/test/ {k=$1"\t"$3; if (!(k in s))
  {s[k]=1; split($1,a,"/"); n[a[3]]++}} END {for (m in n) print m, n[m]}'`); vorher: `git grep -c '@spec' f879e1d0d --
  blf/core/blf-catalog/src/test blf/core/blf-process/src/test blf/core/blf-rules/src/test
  blf/core/blf-security/src/test` ist leer:

  | Modul | Dateien mit Fällen | Fälle | mit Tag vorher | mit Tag nachher | ohne Tag |
  |---|---|---|---|---|---|
  | `blf-catalog` | 12 | 163 | 0 | 147 | 16 |
  | `blf-process` | 3 | 22 | 0 | 4 | 18 |
  | `blf-rules` | 1 | 18 | 0 | 0 | 18 |
  | `blf-security` | 6 | 54 | 0 | 16 | 38 |
  | gesamt | 22 | 257 | 0 | 167 | 90 |

  Von den 167 stehen 27 unter zwei Klassen-Tags (`TypeRegistryInvalidTest` 10 Fälle, `SnapshotComparatorTest` 17), 140
  am Fall. Der Review zählte 157, die Verifikation 159, der Kopf nach der Nacharbeit zu V-1 167 (acht Fälle in
  `FreigabenachweisTest` kamen hinzu, zwei Fälle schon vor der Verifikation). Matrix auf dem Kopf: 798 Fälle mit
  Kennung über alle Module, 0 Befunde (laut Implementer).
- **Kosten der Stempel:** 15 Stempeldateien im Diff: fünf Projekte (`blf-catalog`, `blf-process`, `blf-security`,
  `blf-testing`, `referenzanwendung`) je in `jdk21`, `jdk21.abdeckung` und `jdk25`, also zehn von 48 Test-Einheiten.
  `blf-rules` und alle Integrations- und Generator-Stempel blieben unverändert. `make stempel-check` Exit 0, keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` war nicht nötig und
  wurde nicht gefahren.
- **E2E:** kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --name-only main HEAD` nennt unter `blf/core/` allein
  `src/test`, sonst `stempel/` und `docs/`; nichts unter `referenzanwendung/` außer dem Stempel unter `stempel/`, kein
  E2E-Skript, nicht den Rahmen. Kein E2E-Target gefahren.
- **Rückführung von `main`:** Merge-Commit `91c0e011a` (Eltern `f1df0b908` und `main` auf `e48b8c729`, dem Stand mit
  der Nachmessung der Tag-Slices und slice-443). Die Matrix (`bde8f85f8`) und die Stempel (`ab7bd62e4`) entstanden
  danach. Beim Merge von slice-420 nach `main` wird die Matrix neu erzeugt, nie von Hand gelöst, und die Stempel von
  `blf-testing` und `referenzanwendung` schreibt `make test` neu (Verifikation V-7;
  `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`).
- **Ausnahmen (DoD 1), Kennungen ohne Tag, gerechnet gegen die Quellen der Basis `f879e1d0d` je Datei** (Vergleich der
  Kennungen und Stellen der Kommentare Basis gegen Kopf; was als Tag an einem Fall steht, ist nicht entfallen):
  - `FreigabenachweisTest` (Klassen-KDoc): `SPEC-041` a) — kein Fall prüft die Deckung der Unterschrift
    (Unterschrifteninhalt nur für ihre Rolle, Installation und Mandant); der Fall mit `SCOPE_MISMATCH` prüft die Felder
    des Nachweises und trägt d) und e). `SPEC-041` b) bis e) stehen als Tags (F-6, V-8). Die Matrix führt `SPEC-041`
    mit 32 Unit-Fällen; ihre Zeile gilt je Kennung, nicht je Stelle: Es entsteht keine Festlegung ohne Nachweis, der
    Wegfall von a) braucht keinen Träger.
  - `TenantAllowlistTest`: `SPEC-123` a) und c) — standen am Hilfsstück `rejected`, nicht an einem Fall; was sie nennen,
    tragen `SPEC-336` Nr. 1 und Nr. 3.
  - Hilfsdateien ohne Fall: `CatalogFixture` `SPEC-446` Nr. 3 f) (Schlüssel der Allowlist-Tabelle, kein Fall prüft ihn),
    `ValidDeclarations` `SPEC-253` Nr. 12 a) (kein Fall), `Events` `SPEC-465` Nr. 1 und Nr. 2 (Hüllform der
    Outbox-Zeile, kein Fall). Ihre übrigen Kennungen stehen als Tags an Fällen: `Immutability` `SPEC-002`,
    `ValidDeclarations` `SPEC-254` und `SPEC-253` Nr. 3, `BoundaryDeclarations` `SPEC-253` Nr. 2 und `SPEC-262`,
    `ExtensionDeclarations` `SPEC-253` Nr. 12 d), `InvalidDeclarations` `SPEC-253` Nr. 4 f).
  - Kennungen im Fallnamen, die §1 nicht umbenennen lässt: `SEC-06`, `SEC-52`, `SPEC-254`, `SPEC-253 Nr 10`,
    `SPEC-268`; sie stehen zusätzlich als Tag am Fall.
  - Katalog-Kennungen `SEC-06`, `SEC-41`, `SEC-52` (Zeilen am Anfang einer nicht eingerückten Tabelle, von der
    Verifikation gelesen): `SEC-06` am Fall „der Ersteller gibt selbst frei …“, `SEC-52` am Fall „der Nachweis nennt
    einen anderen Stand als die Datei“, `SEC-41` an vier Fällen; die Matrix führt alle drei mit `PASS`. Gegenfall:
    `POL-CT-20` steht in einer eingerückten Tabelle (Spezifikation, `POL-CT-20` mit drei Leerzeichen vor dem `|`), das
    Werkzeug erkennt es nicht; die zwei Fälle „POL CT 20 …“ in `SecurityTest` tragen keinen Tag. Das ist eine dritte
    Klasse der Ausnahme, die DoD 1 nicht kennt (V-5); Träger
    [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).
  - Zwei Klassen-Tags: `TypeRegistryInvalidTest` (`SPEC-253` Nr. 4 f), 10 Fälle) und `SnapshotComparatorTest`
    (`SPEC-255` Nr. 3, 17 Fälle). Der Review las alle Rümpfe und die Verifikation 24 von 36 Fällen; beide Klassen tragen
    bis auf je einen Fall („mehrere Fehler melden den kleinsten Feldpfad“, „ohne version zählt der Inhalt“, V-2, V-3).
    Die Matrix zählt diese zwei Fälle für die Festlegung mit; das KDoc nennt das Ist ohne Nummer des Trägers, Träger
    ist [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
    (Nr. 3 und 5), der Tag an den Fall setzt oder die Nummer ergänzt.
- **Ausnahmen (DoD 1), Fälle ohne Tag, je Datei (Summe 90 = 257 − 167):** Grund bei allen außer den letzten drei: Der
  Kommentar der Basis nennt keine Kennung; die Zuordnung wäre ein neues Urteil gegen den Wortlaut (§1, dritter
  Ausschluss).
  - `RuleCheckerTest` 18 von 18 (`blf-rules`), `RulePackageCatalogTest` 13 von 13, `ProcessKernelTest` 15 von 16,
    `ProcessWorkerTest` 2 von 2, `AuditCheckpointSignaturesTest` 2 von 2, `CommandLedgerTest` 2 von 2, `SecurityTest`
    25 von 28, `PseudonymEqualityFormsTest` 7 von 7, `FreigabenachweisTest` 1 von 31 („eine INSTALLATION_ID
    ausserhalb der Form …“): zusammen 85, Träger
    [slice-445](../done/slice-445-bestandsfaelle-ohne-kennung-von-rules-catalog-process-und-security-taggen.md)
    (die
    Kandidaten nennen dort §1; `RuleChecker.kt` nennt `SPEC-460` Nr. 5, `SPEC-461` Nr. 2 und Nr. 4, `SPEC-462` Nr. 2 bis
    4, `SPEC-005` Nr. 2 und `SPEC-027` selbst, F-7, V-6).
  - `SecurityTest` 2 von 28 („POL CT 20 …“): Träger slice-442 (siehe oben).
  - `SchemaQueryTest` 1 von 12 („maxAttempts unter 1 ist ein Programmfehler“) und `SnapshotFormTest` 1 von 11 („derive
    kopiert die enumValues …“): zu Recht ohne Tag, der Fall prüft einen Programmfehler bzw. eine Kopie, keine
    Festlegung (Verifikation, Tabelle der Klassen).
  - `EventTriggerTest` 1 von 4 („ein Inhalt ohne payload des Typs ist ein Fehler des Schreibers“): Ist ohne Festlegung,
    Träger slice-444 (Nr. 6).
- **Planänderungen während des Laufs (Wortlaut davor, Grund):**
  1. §3, V-4: davor stand allein die Sammelzeile „Testquellen (`src/test`) von `blf-catalog`, `blf-process`, `blf-rules`
     und `blf-security` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare“. Danach trägt §3 je Datei
     „Datei, Fälle, Kennungen im Kommentar, erwartete Festlegungen“, gemessen auf der Basis. Grund: Die Regel, dass ein
     Tag-Slice Zahlen und Dateiliste vor dem ersten Tag misst und je Datei anlegt, kam mit `3715130c8` auf `main`,
     nach dem Start dieses Slice. Die Verifikation nannte die fehlenden Zeilen; der Implementer zog sie nach.
  2. §1, dritter Ausschluss, V-1: davor stand „Keine Zuordnung für Fälle, deren Kommentar keine Kennung nennt“; gelesen
     wurde das als „kein Kennung am Fall“. Danach zählt der Kommentar der Basis einschließlich des Klassen-KDocs:
     acht Fälle in `FreigabenachweisTest` (kanonisch kodierte Unterschriften und Schlüssel bei Entgegennahme,
     Aktivierung und Laden; dieselbe Unterschrift in anderer Kodierung) verloren mit der Kennung im Klassen-KDoc („nach
     SPEC-041 a) bis e)“) jeden Nachweis und tragen jetzt `SPEC-041` d) und e) sowie `SPEC-463` Nr. 6 c), soweit ihr
     Rumpf sie prüft. Der Wortlaut des Ausschlusses blieb stehen; er gilt für Fälle, deren Kommentar der Basis, auch am
     Klassen-KDoc, keine Kennung nannte (Lerneintrag, Regel 8).
  3. §2 Punkt 1, V-5: Die DoD kennt zwei Klassen der Ausnahme (Kennung ohne Prüfung, Fall ohne Kennung); eine dritte,
     eine Kennung, die das Werkzeug nicht annimmt, steht seit dieser Closure mit Träger in der Liste oben. Der
     Wortlaut der DoD blieb stehen.
- **Review:** [Review](../../../reviews/2026-12-13-slice-418-review.md)
  (Hauptreview F-1 bis F-10, 0 HIGH, 1 MEDIUM, 4 LOW, 5 INFO), eine Runde Nacharbeit zu F-1, F-3, F-4, F-5, F-9; es
  folgte keine weitere Runde. Ausgang je Befund:
  - F-1 (MEDIUM, vier KDocs in `SchemaQueryTest`, die eine Festlegung verneinten, die besteht): im Slice geschlossen,
    Sätze nach dem Wortlaut und Tags `SPEC-383`, `SPEC-300`, `SPEC-120`, `SPEC-042` h), `SPEC-441` Nr. 2 e), `SPEC-445`.
  - F-2 (LOW, Fälle schreiben das Ist fest, wo die Spezifikation schweigt): die KDocs nennen das Ist, die Entscheidung
    trägt slice-444 (Nr. 1 bis 6); die Nummer des Trägers im KDoc ergänzt oder löst dieser Slice dort auf.
  - F-3 (Tag `SPEC-440` Nr. 6 i)), F-4 (Klassen-KDoc `ProcessKernelTest`), F-5 (zweites Provider-KDoc), F-9 (zwei KDocs
    „Mit AGENTS.md §3.9“): im Slice geschlossen.
  - F-6 (`SPEC-041` a) entfällt): §7, siehe oben, kein Träger nötig. F-10 (Kosten): gelesen und bestätigt, siehe
    „Kosten der Stempel“.
  - F-7 (Fälle ohne Tag, die ein Satz trägt, `blf-rules` 0 von 18): Träger slice-445. F-8 (`POL-CT-20` in eingerückter
    Tabelle): Träger slice-442.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-418-verifikation.md), konform mit Auflagen; 36
  Fälle und zwei Klassen-Tags gelesen, 31 ohne Vorbehalt tragend, 5 mit Vorbehalt, 0 nicht tragend, keine falsche
  Stellennummer. Ausgang der Auflagen:
  - V-1 (MEDIUM, acht Fälle ohne Tag), V-4 (LOW, §3 je Datei): im Slice geschlossen, siehe Planänderungen. V-2 und V-3
    (LOW, Ist ohne Festlegung unter Tag): die KDocs nennen das Ist (die zwei Fälle ohne KDoc haben jetzt eines), die
    Entscheidung trägt slice-444.
  - V-5 (INFO, `POL-CT-20`): slice-442. V-6 (INFO, `blf-rules` ohne Träger der Bestandsfälle): slice-445. V-7 (INFO,
    Rückführung): siehe oben, die Hinweise gehören dem Lauf, der slice-420 nach `main` mergt. V-8 (INFO, §7): hier
    erfüllt. V-9 (INFO, `make gates`): siehe Belege.
- **Risiken aus §6, Ausgang:** (1) Klassen-Tag über Fälle mit verschiedenen Festlegungen: eingetreten in kleinem Umfang
  (V-2, V-3, zwei Fälle unter zwei Klassen-Tags); Träger slice-444, dessen §6 den Tag an den Fall setzt. (2) Eingang
  vieler Einheiten: eingetreten, zehn von 48 Test-Einheiten, siehe „Kosten der Stempel“. (3) Matrix nach dem Merge
  veraltet: für den Merge von `main` entfallen (Matrix nach dem letzten Merge erzeugt); beim Merge von slice-420 weiter
  offen, vorhandene Beobachtung `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`.
- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare und Leerraum (23 von 23 gleich) und `make
  umzugsbilanz` belegten „nur Kommentare“ ohne Lektüre jeder Zeile. Die Stichproben lasen die Tags gegen den Wortlaut;
  die Befunde kamen aus dieser Lektüre, nicht aus dem Werkzeug
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6). Die Liste der entfallenen
  Kennungen gegen die Basis, je Datei, fand die zwei Stellen, die der Eindruck nicht trug.
- **Was ging anders als geplant:** (a) Der Review fand vier KDocs, die eine bestehende Festlegung verneinten („gilt so
  im Code“), und neun Fälle, die das Ist festschreiben, aufgezählt waren sieben; die Verifikation fand einen weiteren
  (V-3) unter einem Klassen-Tag, den der Review nach Lektüre aller Rümpfe nicht fand. (b) V-1: Die Kürzung des
  Klassen-KDocs nahm acht Fällen den Nachweis, und der Review führte sie als ausgeschlossen. (c) Die Zahl der Fälle mit
  Tag wuchs von 157 (Review) über 159 (Verifikation) auf 167; der Plan nannte keine Zahl, nur die 257. (d) F-8:
  `POL-CT-20` ist die zweite Kennung, die das Werkzeug wegen der Einrückung nicht annimmt.
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Folge-Slices dieser Closure** (alle in `open/`, in den Wellen geführt; wenige Träger, keiner je Befund):
  [slice-444](../open/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)
  (wave-004-kern, Architect: sechs Fälle, die das Ist festschreiben, F-2, V-2, V-3, Abweichung 1),
  [slice-445](../done/slice-445-bestandsfaelle-ohne-kennung-von-rules-catalog-process-und-security-taggen.md)
  (wave-011-testabdeckung, Test-Slice: 85 Bestandsfälle ohne Kennung, F-7, V-6) und die Erweiterung von
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)
  (wave-011-testabdeckung, Architect: `POL-CT-20` als zweiter Fall des Rands, F-8, V-5).
- **Steering-Loop-Eintrag (Lerneintrag):** Achte, neunte und zehnte Regel für einen Nachtag-Slice, `liegt in`
  `docs/plan/planning/wave-011-testabdeckung.md` §5 (Regeln 8 bis 10 des Eintrags „seit slice-418“) · seit slice-418:
  (8) Ein Klassen-KDoc, das eine Kennung nannte, bindet jeden Fall der Klasse; wer sie beim Umformen kürzt, entscheidet
  je Fall zwischen Tag und Ausnahme in §7 (V-1: acht Fälle ohne Nachweis). (9) Ein Kommentar, der die Spezifikation
  verneint, sagt es erst nach einer Suche nach Stichwort, Fehlercode und Operation (F-1: vier Sätze verneinten eine
  bestehende Festlegung); Regel 7 gilt auch unter einem Klassen-Tag, bei gemischten Fällen steht der Tag am Fall (V-2,
  V-3). (10) Eine Zahl im Befund, im Plan und in der Closure entsteht aus einem benannten Messbefehl am Stand, der nach
  `main` geht, nicht aus einer Aufzählung (Review „neun“ gegen sieben; 157, 159 und 167). Durchsetzung: Review und
  Verifikation; Auflösungs-Trigger: Closure der Welle `wave-011-testabdeckung`.
- **Beobachtungs-Register:** Evidence `slice-418.md` in
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (jetzt 6 Dateien),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (jetzt 4 Dateien, die Wellen-Closure liest ihn),
  `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung` (jetzt 3 Dateien: erreicht die Schwelle, die
  Wellen-Closure liest ihn), `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-1, F-4, F-5) und
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (V-1, V-3); neu
  `BEO-ALL/klassenkommentar-mit-kennung-bindet-seine-faelle` (V-1) und
  `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` (F-7, V-6), je 1 Datei. Keine Beobachtung zu „tragende
  Stelle ohne Fall“: Review und Verifikation belegen sie hier nicht.
- **Belege:** Lauf des Implementers auf `ab7bd62e4`: `make spec-abdeckung` Exit 0 (798 Fälle mit Kennung, 0 Befunde),
  `make gates` Exit 0, `make umzugsbilanz` PASS (2309 gegen 2309). Vor der Nacharbeit fuhr die Verifikation
  `make umzugsbilanz` (0 Befunde), `make solid-check` (Exit 0), `make stempel-check` (Exit 0, 46 von 48 Einheiten
  übernommen) und `make spec-abdeckung` (Exit 0, Matrix byte-gleich) selbst. `make gates` der Closure Exit 0 auf
  Commit `df0e92fc0` (Inhalt der Closure vollständig, Stand vor dem Move; `stempel-check: Selbstprobe und Stempel
  gueltig`; der Lauf schrieb keine Stempel und keine Matrix neu, `git status` danach leer).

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
