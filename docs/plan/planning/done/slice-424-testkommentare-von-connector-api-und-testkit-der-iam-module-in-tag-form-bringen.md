# Slice slice-424: Testkommentare von open-iam-connector-keycloak, open-iam-api und open-iam-testing in Tag-Form bringen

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

**Verantwortlich:** Claude (Zweig `slice-424`).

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
`open-iam-connector-keycloak`, `open-iam-api` und `open-iam-testing` (mit dem Verbraucher-Projekt unter
`iam/testing/open-iam-testing/verbraucher`) heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 14 Testdateien mit 229 Fällen, alle mit Kennung im Kommentar, dazu das Verbraucher-Projekt mit einem
Fall; keine Datei trägt ein `@spec`. Der Quellsatz `src/integration` des Connectors gehört
[slice-428](../done/slice-428-integrationsfaelle-von-outbox-neuberechnung-archiv-und-connector-taggen.md).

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

- [x] Umformen: Die Testquellen von `open-iam-connector-keycloak`, `open-iam-api` und `open-iam-testing` (mit dem
      Verbraucher-Projekt unter `iam/testing/open-iam-testing/verbraucher`) nennen keine Kennung aus Lastenheft oder
      Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne Prüfung, Fall ohne
      Kennung) steht mit Datei in §7.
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
| Testquellen (`src/test`) von `open-iam-connector-keycloak`, `open-iam-api` und `open-iam-testing` (mit dem Verbraucher-Projekt unter `iam/testing/open-iam-testing/verbraucher`) | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `open-iam-connector-keycloak` (Unit) | — (kein Test-Slice offen) | Fälle, die heute keinen Tag tragen | jetzt |
| `open-iam-api` | — (kein Test-Slice offen) | Fälle, die heute keinen Tag tragen | jetzt |
| `open-iam-testing` | [slice-407](../done/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) (Katalog, Testkit) | Fälle der Dateien, die slice-407 nicht anfasst | jetzt für Dateien ohne offenen Test-Slice |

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
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`; kein Slice dieser Gruppe wartet. Kein
Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in großem Umfang.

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

**Ausgänge (an der Closure):**

- Klassen-Tag über gemischte Fälle: nicht eingetreten in den gelesenen Klassen; die Tags sitzen an den Fällen, wo sie
  Verschiedenes prüfen (`KeycloakTargetKindsTest`, `SourcePortTypesTest`). Eine verwandte Form trat ein: ein Tag nennt
  mehr, als der Fall prüft (F-1, F-3, F-15); Träger
  [slice-441](../done/slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md)
  und [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md).
- Eingang vieler Einheiten: eingetreten für 14 von 48 Test-Einheiten (sieben Projekte je in `jdk21` und `jdk25`) und
  für `integration-open-iam-connector-keycloak-jdk21`; Messung in §7.
- Matrix nach dem Merge veraltet: eingetreten; der Merge von `main` (slice-334) führte zu einem Konflikt in
  `docs/developer/spec-abdeckung.md`, nicht von Hand gelöst: die Matrix wurde mit `make spec-abdeckung` neu erzeugt.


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

- **Gegenstand und Ergebnis:** Die Testquellen von `open-iam-connector-keycloak`, `open-iam-api` und
  `open-iam-testing` nennen ihre Kennungen in Tag-Form, wo der Fall sie prüft. Der Diff vom Anspruchs-Commit
  (`0cd436d17`) bis zum Kopf vor der Rückführung (`3fe238a8f`) ändert allein Kommentare und KDoc (Vergleich der
  Quellen ohne Kommentare und Leerraum: 13 von 13 Quelldateien gleich, `make umzugsbilanz` 2229 gegen 2229 Fälle, 0
  Befunde; die Verifikation fuhr beides selbst). Kein Fall ist umbenannt, keine Assertion geändert.
- **Zahlen (`git diff --stat` Basis gegen Kopf, ohne `stempel/`):** 17 Dateien, 928 Einfügungen, 81 Löschungen; davon
  14 Testquellen mit 424 Einfügungen und 50 Löschungen (`git diff --shortstat -- iam`), die Matrix und zwei
  Review-Reports. Fälle mit Tag je Modul, vorher (Basis) → nachher (Kopf), gezählt als Methoden mit `@Test`,
  `@TestFactory` oder `@ParameterizedTest` und Zeilen der Fallliste:

  | Modul | Fälle in den berührten Dateien | mit Tag vorher | mit Tag nachher |
  |---|---|---|---|
  | `open-iam-connector-keycloak` (7 Dateien) | 115 | 0 | 111 |
  | `open-iam-api`, `FieldKeyTest`, `SourcePortTypesTest` | 25 | 0 | 24 |
  | `open-iam-api`, `JavaCallersTest.java` | 31 | 0 | 31 |
  | `open-iam-testing` (3 Dateien) | 13 | 0 | 13 |
  | Verbraucher-Projekt (`Vertragsprobe.kt`) | 1 | 0 | 0 (der Tag zählt nicht) |

  Dazu `ViolationTests.kt` mit 45 Fällen im Bestand von §1, unverändert. Matrix auf dem Kopf vor dem Merge: 549 Fälle
  mit Kennung über alle Module (518 vor dem Tag von `JavaCallersTest`, laut Implementer).
- **Kosten der Stempel:** 22 Stempeldateien im Diff: sieben Projekte (`open-iam-access`, `-api`,
  `-connector-keycloak`, `-identity`, `-provisioning`, `-testing`, `referenzanwendung`) je in `jdk21`, `jdk21.abdeckung`
  und `jdk25`, dazu `integration-open-iam-connector-keycloak-jdk21`. Das sind 14 von 48 Test-Einheiten; `make gates`
  etwa 7 Minuten, `make test` etwa 2 Minuten 14 Sekunden, die Integrationseinheit des Connectors 2 Minuten 37 Sekunden
  (Angaben des Implementers).
- **Rückführung von `main` (nach dem Review, vor der Closure):** `git merge main` (slice-334 und slice-423 auf `main`),
  Merge-Commit `4ac5881b3`. Konflikt allein in `docs/developer/spec-abdeckung.md`; die Matrix wurde nicht von Hand
  gelöst, sondern mit `make spec-abdeckung` neu erzeugt. Die Stempel von `test-referenzanwendung-jdk21`,
  `…abdeckung` und `…-jdk25` mischte der Merge-Treiber; `make test` (Exit 0, 44 von 48 Einheiten übernommen,
  `test-referenzanwendung-jdk21` und `-jdk25` gelaufen) schrieb sie neu. `make stempel-check` Exit 0: keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` war nicht nötig und
  wurde nicht gefahren. `make spec-abdeckung` Exit 0: 631 Fälle mit Kennung, 608 Festlegungen ohne Nachweis, 0
  Befunde, ein Hinweis (Verbraucher-Projekt, F-7). Stempel und Matrix: Commit `a2b897e34`.
- **E2E:** kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --name-only main...HEAD` (Slice-Diff) und der Diff des
  Merges nennen nichts unter `referenzanwendung/` außer dem Stempel (`stempel/test-referenzanwendung-*`), kein
  E2E-Skript, nicht den Rahmen. Kein E2E-Target gefahren.
- **Ausnahmen (DoD 1), Kennungen ohne Tag, gegen die Quellen der Basis `0cd436d17` gehalten** (Kennung der Basis, die im
  Kopf nirgends in der Datei steht; zwei Kennungen des Reviews stehen im Kopf weiter und gehören nicht in die Liste,
  V-2):
  - `SourcePortTypesTest`:
    [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
    (Klassen-KDoc der Basis) — der Fall prüft die Typen und Felder des Ports, nicht die Übernahme aus führenden
    Quellen. `SPEC-356` Nr. 3 e) (Kommentar des Falls `SourceConfigurationContent`, Basis) — der Fall prüft `null` für
    nicht genannte Felder, keine Voreinstellung (F-8). `SPEC-359` Nr. 10 c) (Kommentar zu `names()`, Basis) — der Satz
    sagt, die Spezifikation nenne für die Mengen keine Ordnung; das ist Schweigen, keine Zusage.
  - `ContractGateTest`: `SPEC-304`, `SPEC-450`, `SPEC-500`, `SPEC-501` (Kommentar zu `expectedFixtures`, Basis) — das
    Literal der Fixture-Kennungen trägt keine dieser Stellen; die Fälle tragen `SPEC-299` Nr. 2 und Nr. 2 c) und
    `SPEC-081`. Dass `SPEC-450` Nr. 10 mehr Fälle nennt, als das Literal führt: slice-440 Nr. 6.
  - Aus Klassen-KDoc entfallen, am Fall als Tag erhalten (kein Verlust): `KeycloakTargetVerbotTest` mit `SPEC-220`
    Nr. 8 c) und Nr. 6 a), `SPEC-141` Nr. 5 und
    [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f).
  - `REF-CT-01` und `SRC-CT-03` stehen unverändert als Code-Literale in `ContractGateTest` und `Vertragsprobe.kt`;
    sie sind nicht entfallen und gehören nicht in die Liste.
- **Ausnahmen (DoD 1), Fälle ohne Tag, je Datei:**
  - `KeycloakTargetRevocationTest`: 4 von 21 — „ein Zertifikat, das selbst Vertrauensanker ist, wird ohne Verteilpunkt
    angenommen“, „ein Statusdienst, der nach der Zeitgrenze des Verbindungsaufbaus antwortet, endet vorübergehend“,
    „… nach der Zeitgrenze des Aufrufs …“ und „ein Anker-Speicher ohne Zertifikat lässt den Konstruktor bei REQUIRE …“
    (c16 bis c18 und c20 der Zählung des Implementers). Grund: Kommentar und KDoc der Basis nennen keine Kennung; die
    Zuordnung wäre ein neues Urteil gegen den Wortlaut (§1, dritter Ausschluss).
  - `FieldKeyTest`: 1 von 16 — „`equals` bleibt der genaue Vergleich der Werte“; derselbe Grund.
  - `ViolationTests.kt`: 45 Fälle, Datei unverändert; kein Kommentar nennt eine Kennung einer Festlegung (die Namen
    nennen Ports und Verletzungen, im Rumpf stehen Fixture-Kennungen als Literale); derselbe Grund.
  - `Vertragsprobe.kt` (Verbraucher-Projekt): 1 Fall, der Tag steht, zählt aber nicht, weil das Projekt `verbraucher`
    keine Zeile in der Herkunft hat; Träger [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).
  - Hilfs-, Katalog- und Double-Dateien ohne Fälle (`AccessCatalog`, `ApprovalCatalog`, `GateCatalog`,
    `MemoryContracts`, `ViolationSupport`, `memory/*`): keine Fälle, kein Tag.
- **Review:** [Review](../../../reviews/2026-12-13-slice-424-review.md) mit zwei Runden; Hauptreview F-1 bis F-11
  (F-1, F-3, F-8, F-9 nachgearbeitet), Nachschau 2 F-12 bis F-17 (0 HIGH, 0 MEDIUM, nicht blockierend). Es folgt keine
  weitere Runde; alles Offene hat einen Träger:
  - F-2 (sieben Abweichungen zwischen Fall und Festlegung, ohne Entscheidung), F-10 (`expectedFixtures` gegen neun von
    fünfzehn Fällen) und F-14 (`SPEC-441` Nr. 10 b) gegen `SPEC-366` Nr. 10): Träger
    [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
    (Nr. 1 bis 7), dort auch die Frage zu „Vertrag“ in `SPEC-104` (Nr. 8).
  - F-12, F-13, F-15, F-16 (Ränder von `JavaCallersTest`): Träger
    [slice-441](../done/slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md).
  - F-6 (`OWN-ADAPTER-06` in eingerückter Tabelle) und F-7 (Verbraucher-Projekt ohne Herkunftszeile): Träger
    [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).
  - F-4 (entfallene Kennungen): hier erfüllt, Liste oben. F-5: hier erfüllt, `JavaCallersTest.java` ist in Tag-Form
    (Commit `1200c0285`). F-11 (Kosten): hier erfüllt. F-17 (die Matrix zählt Tag-Zeilen, nicht Festlegungen): ohne
    Träger, Grenze des Werkzeugs nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
    Nr. 6, kein Mangel des Slice.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-424-verifikation.md), konform mit Auflagen; 37
  Fälle gelesen, 33 ohne Vorbehalt tragend, 4 knapp oder teilweise, 0 nicht tragend. Ausgang der Auflagen:
  - V-1 (MEDIUM, `JavaCallersTest.java` fehlt in der Tag-Form): erfüllt, Commit `1200c0285` (31 von 31 Fällen mit Tag);
    der Plan führt die Datei als Gegenstand, keine Ausnahme nötig. V-2 (LOW, §7 leer): erfüllt, Listen oben. V-3
    (LOW, `make gates` und Integrationslauf): `make gates` und `make stempel-check` auf dem Stand, der nach `main`
    geht, siehe Belege; die Integrationseinheit blieb gültig und lief nicht neu. V-8 (INFO, Rückführung): erfüllt,
    Merge-Commit `4ac5881b3`. V-9 (INFO, andere Zahl der übernommenen Einheiten): kein Widerspruch, die Stichprobe
    rotiert nach dem Hash des Arbeitsbaums; ohne Träger.
  - V-4 (LOW, Tag der Rollennamen zeigt die Abweichung nicht), V-5 (INFO, drei Tags tragen knapp) und V-6 (INFO,
    zwei Stellennummern für dieselbe Gleichheit): Träger slice-441 (Stellen 5 bis 7). V-7 (INFO, Verbraucher-Projekt):
    Träger slice-442.
- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare und Leerraum (13 von 13 gleich) und `make
  umzugsbilanz` belegten „nur Kommentare“ ohne Lektüre jeder Zeile. Die Stichproben von Review und Verifikation lasen
  die Tags gegen den Wortlaut; die Befunde kamen aus dieser Lektüre, nicht aus dem Werkzeug
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6).
- **Was ging anders als geplant:** (a) Das Review fand sieben Fälle, deren Rumpf das Ist festschreibt, wo die Festlegung
  anders sagt oder schweigt; die Tags nennen sie als Freitext, die Entscheidung trägt slice-440. (b) F-5/V-1: Der Review
  hielt `JavaCallersTest.java` für eine Ausnahme, die der Plan nicht führt; der Verifier fand sie im Gegenstand von §1
  (14 Testdateien, 229 Fälle) und im `src/test` des Moduls — eine Ausnahme, die der Plan nicht kennt, war keine. (c)
  F-6: `OWN-ADAPTER-06` steht in der ersten Spalte einer eingerückten Tabelle und lässt sich nicht als Tag führen; die
  Umlenkung auf `SPEC-299` Nr. 5 schreibt dem falschen Gegenstand zu. (d) Das Werkzeug zählt den Tag des
  Verbraucher-Projekts nie und meldet es als Hinweis in jedem Lauf (F-7).
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Folge-Slices dieser Closure** (alle in `open/`, in den Wellen geführt; geprüft):
  [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
  (wave-004-kern, Architect: sieben Abweichungen und die Frage zu „Vertrag“),
  [slice-441](../done/slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md)
  (wave-011-testabdeckung, Test-Slice: Ränder der Tags),
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md)
  (wave-011-testabdeckung, Architect: Werkzeugrand und Herkunft).
- **Steering-Loop-Eintrag (Lerneintrag):** Fünfte, sechste und siebte Regel für einen Test-Slice, der Kommentare in
  Tag-Form bringt, `liegt in` `docs/plan/planning/wave-011-testabdeckung.md` §5 (Regeln 5 bis 7 des Eintrags „seit
  slice-424“) · seit slice-424: (5) Ein Review, der einen Gegenstand dem Folge-Slice zuweist, nennt die Stelle im Plan
  (§1 oder §3), die ihn ausschließt; fehlt sie, gehört er in den Slice (V-1: ein Review, der den Plan nicht liest,
  schiebt Gegenstand ab). (6) Die Liste der entfallenen Kennungen entsteht gegen die Quellen der Basis, je Datei und
  mit Grund, nicht aus dem Eindruck des Reviews (V-2: zwei von sieben standen weiter im Code); ein Tag, den das
  Werkzeug nicht annimmt (eingerückte Tabelle, Projekt ohne Herkunft), geht nicht als Umlenkung auf eine Nachbarkennung
  in den Tag, sondern als Träger (F-6, F-7). (7) Ein Fall, dessen Rumpf das Ist festschreibt, wo die Festlegung
  schweigt oder anders sagt, trägt den Tag der Festlegung nur für den Teil, den er prüft, und nennt die Abweichung im
  KDoc mit Nummer des Trägers; eine Kennung genau einmal je Tag-Zeile (F-3). Durchsetzung: Review und Verifikation;
  Auflösungs-Trigger: Closure der Welle `wave-011-testabdeckung`.
- **Beobachtungs-Register:** Evidence `slice-424.md` in
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (jetzt 5 Dateien),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (jetzt 3 Dateien: erreicht die Schwelle, die Wellen-Closure von
  `wave-011-testabdeckung` liest sie),
  `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung` (jetzt 2 Dateien,
  Gegenfall: Kennung in eingerückter Tabelle),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (jetzt 10 Dateien)
  und die neue Beobachtung
  `BEO-ALL/review-weist-gegenstand-dem-folge-slice-zu-den-der-plan-nennt` (1 Datei). Der Hinweis
  des Werkzeugs, der das Verbraucher-Projekt als „zählt nicht“ nennt, ohne dass der Tag etwas belegt (F-7), hat keine
  eigene Beobachtung; sein Träger ist slice-442.
- **Belege (Läufe auf dem Stand nach dem Merge von `main`, Commit `a2b897e34`):** `make test` Exit 0 (44 von 48
  stempelbaren Einheiten übernommen); `make stempel-check` Exit 0, „Selbstprobe und Stempel gueltig“; `make
  spec-abdeckung` Exit 0 (631 Fälle mit Kennung, 608 Festlegungen ohne Nachweis, 0 Befunde). Vor dem Merge fuhr die
  Verifikation `make umzugsbilanz` (0 Befunde), `make solid-check` (Exit 0) und `make stempel-check` (Exit 0) selbst.
  `make gates` Exit 0 auf Commit `8fc5788e7` (nach dem Move und dem Ruhe-Marker, alle Gates grün,
  `stempel-check` gültig; der Lauf schrieb keine Stempel und keine Matrix neu). Danach änderte nur dieser Nachtrag
  die Plan-Datei.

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
