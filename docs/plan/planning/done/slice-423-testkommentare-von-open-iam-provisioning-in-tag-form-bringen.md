# Slice slice-423: Testkommentare von open-iam-provisioning in Tag-Form bringen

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

**Verantwortlich:** Claude (Zweig `slice-423`).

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
`open-iam-provisioning` und `open-iam-provisioning-types` heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 19 Testdateien mit 265 Fällen, davon 18 Dateien mit Kennung im Kommentar (263 Fälle) und eine ohne
(2 Fälle); keine Datei trägt ein `@spec`.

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

- [x] Umformen: Die Testquellen von `open-iam-provisioning` und `open-iam-provisioning-types` nennen keine Kennung aus
      Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne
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
| Testquellen (`src/test`) von `open-iam-provisioning` und `open-iam-provisioning-types` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `open-iam-provisioning`, `-types` | — (kein Test-Slice offen; Fall-Slices zur Provisionierung entstehen aus der Matrix) | Fälle, die heute keinen Tag tragen | jetzt |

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
als Erste starten und erprobt den Ablauf der Gruppen (Kosten der Läufe, Grenze des Reviews). Kein Slice in
`in-progress/` ändert Testdateien eines Moduls dieser Gruppe in großem Umfang.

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

- Klassen-Tag über gemischte Fälle: eingetreten (F-3, `ProvisioningTest`, zwei Fälle); der Tag sitzt an den 40 Fällen.
- Eingang vieler Einheiten: eingetreten für sechs von 48 Einheiten; Messung in §7.
- Matrix nach dem Merge veraltet: eingetreten (V-3); die Matrix wurde nach dem Merge neu erzeugt, kein Konflikt dort.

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

- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare und Leerraum (Basis gegen Kopf, 18 von 18
  Dateien gleich) und `make umzugsbilanz` (2193 gegen 2193 Fälle) belegten „nur Kommentare“ ohne Lektüre jeder
  Zeile. Die Stichproben von Review (72 Fälle, 65 trugen, die sieben anderen sind F-1 und F-3) und Verifikation
  (38 Fälle, keiner nicht tragend) lasen die Tags gegen den Wortlaut; die drei Folgen des Umformens (F-1, F-2, F-3)
  kamen aus dieser Lektüre, nicht aus einem Sensor.
- **Was ging anders als geplant:** Das Review fand fünf Fälle, deren Tag `SPEC-253` Nr. 10 c) einen Zustand
  zuschreibt, den Code und Fall nicht haben (F-1: `RECONCILING` gegen `RETRYABLE`); die Tags nennen jetzt nur den
  belegten Teil, die Abweichung trägt
  [slice-435](../open/slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden.md) (Architect). F-2:
  `PROV-E2E-019` und `PROV-E2E-022` stehen in der ersten Spalte der Pflichtfall-Tabelle und sind Tag-Kennungen, nicht
  „nicht definiert“. F-3: Der Klassen-Tag auf `ProvisioningTest` galt für 42 Fälle, zwei prüften ihn nicht.
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Review:** [Review](../../../reviews/2026-12-13-slice-423-review.md) mit einer Nachschau; nicht mehr blockierend.
  - F-1 (MEDIUM), F-2 (MEDIUM): behoben; F-3, F-4, F-6, F-7, F-8: geschlossen; F-5 (LOW): hier erfüllt, Liste unten.
  - F-1 und F-6 haben Träger: slice-435 und
    [slice-436](../open/slice-436-grenze-feld-ohne-felder-beim-ausstehenden-entzug-festlegen.md) (Grenze „Feld ohne
    Felder“ beim ausstehenden Entzug). Beide liegen in `open/` und stehen in
    [wave-004-kern](../wave-004-kern.md); geprüft.
  - Drei INFO (Fälle am Rand des Orakels von `PROV-E2E-022`, ein Fall, der `PROV-E2E-019` tragen könnte, zwei Sätze
    in slice-435): ohne Träger, weil keine Zusage fehlt; die Sätze in slice-435 schärft der Planner beim Start.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-423-verifikation.md), konform mit Auflagen.
  - V-1 (LOW): hier erfüllt (Liste der Ausnahmen unten). V-2 (LOW): `make gates` auf dem gemergten Stand, siehe
    Belege. V-3 (MEDIUM): `main` zusammengeführt, Stempel und Matrix neu geschrieben, siehe Belege.
  - V-4 bis V-6 (INFO): drei Tags tragen knapp oder mittelbar, kein Tag der beiden Module trägt ein Kriterium (eine
    Zahl in der Matrix, etwa bei [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), liest sich
    stärker, als sie belegt), falsche Tags bleiben unbemerkt (Grenze nach
    [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6). Ohne Träger: Grenze des
    Werkzeugs, kein Mangel des Slice.
- **Zahlen:** 19 Testdateien mit 265 Fällen, 241 Fälle tragen einen Tag (351 Tag-Zeilen), 24 nicht. `make
  spec-abdeckung` auf dem gemergten Stand: 370 Fälle mit Kennung über alle Module, 0 Befunde.
- **Ausnahmen (DoD 1):** Kennungen, die ohne Tag aus den Quellen entfielen, je Datei; gegen die Quellen der Basis
  gehalten (Klassen-KDoc der Basis gegen Tags und Kommentare des Kopfs).
  - `KontoEigentumTest`: [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) — die Fälle prüfen
    die „geltend“-Bedingungen des `account` (`SEC-103`), nicht den Eigentumsnachweis der Anlage.
  - `MandantenbindungTest`:
    [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-453` Nr. 1
    und Nr. 2 — kein Fall prüft eine Eindeutigkeit der `targetId`; die Fälle halten das Gegenteil der Vorgabe in Nr. 2
    (zwei Mandanten, dieselbe `targetId`). Dazu `SPEC-139`: als Klassifikation genannt, nicht als Gegenstand eines
    Falls.
  - `FehlerwegeKontoTest`: `SPEC-308` Nr. 1 a), `SPEC-137` Nr. 11 (Klassen-KDoc der Basis); dazu `SPEC-365` Nr. 3 a),
    das das Klassen-KDoc ebenfalls nannte, während die Fälle Nr. 3 c) und Nr. 3 mit Nr. 2 e) tragen.
  - `IamBackgroundWorkPortTest`: `SPEC-357` Nr. 5 (Klassen-KDoc der Basis); dazu `SPEC-486` Nr. 4, das das KDoc
    ebenfalls nannte, während die Fälle Nr. 1 und Nr. 3 sowie `SPEC-531` Nr. 4 tragen.
  - `RejectedRevocationsTest`: `SPEC-139` stand im KDoc eines Falls als Klassifikation `CONNECTOR_RETRYABLE`, nicht
    als Gegenstand.
  - `RevocationOutcomeTest` und `RejectedRevocationsTest`: 11 Fälle von `PROV-E2E-022` tragen die Kennung im
    Fallnamen, nicht im Tag (6 und 5), weil kein Satz des Orakels sie trägt; sie prüfen die Wertung dahinter (Review,
    Nachschau zu F-2).
  - `AuditTest`: „scheitert der Compare-and-Set, weil ein anderer Worker die Lease hat, entsteht kein Ereignis“ trägt
    keinen Tag; Kandidat für den Architect (Fencing, `SPEC-119` Nr. 3).
  - Fälle ohne Tag, 24 (Quelle `build/spec-abdeckung/faelle.tsv`, Zahl der `@Test` je Datei gegen die getaggten
    Fälle): `FehlerwegeKontoTest` 7, `SollzustandTest` 4, `KontoEigentumTest` 2, `ProvisioningTest` 2 (Zeitgrenzen und
    Gruppengröße), `TargetObjectJsonTest` 2 (nicht Teil des Plans, unberührt), je 1 in `AuditTest`,
    `IamBackgroundWorkPortTest`, `MandantenbindungTest`, `OrderStateMachineTest`, `ProviderAusfallTest`,
    `RevocationsTest`, `StandardRolleAusserhalbPositivlisteTest`; 0 in den übrigen. Kennungen an Hilfen
    (`Doubles.kt`, `ProvisioningFixture.kt`) bleiben als Kommentar stehen; sie sind kein Fall.
- **Kosten der Stempel (Messung für die weiteren Nachtag-Slices):** Der Eingang von `open-iam-provisioning` und
  `-types` liegt allein im Klassenpfad von `referenzanwendung`; gefahren wurden 6 von 48 Einheiten
  (`test-open-iam-provisioning-jdk21/25`, `test-referenzanwendung-jdk21/25`, die zwei `.abdeckung`-Dateien der
  jdk21-Läufe), 9 Stempeldateien im Diff; keine Integrations- oder Generator-Einheit, `make integration-test` war nicht
  nötig. `make gates` etwa 370 s, `make spec-abdeckung` etwa 100 s. Der Wert gilt für Module am Rand des Graphen; ein
  Modul, das viele Projekte im Klassenpfad nennen, fährt mehr. slice-410 §6 führt das Risiko als „weiter offen, dort“;
  der Wert steht hier, nicht dort (done/).
- **Belege mit Commit:** `git merge main` auf `00fb9c872` mit `main` bei `005fb25a5`: ein Inhaltskonflikt in
  `wave-004-kern.md` (die Zeilen zu slice-433 von `main`, slice-435 und slice-436 des Zweigs, beide behalten, jede
  einmal); sechs Stempel mischten konfliktfrei und waren ungültig. Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Der
  Diff gegen `main` berührt nichts unter `referenzanwendung/`, kein E2E-Skript und nicht den Rahmen nach `SPEC-513`
  Anm. 6; die E2E-Targets laufen nicht. Läufe nach dem Merge, nacheinander, je mit `systemd-run`-Deckel:
  - `make stempel-check` (8G): Exit 0, schrieb die sechs Stempel neu (`test-open-iam-provisioning-jdk21/25`,
    `test-referenzanwendung-jdk21/25`, beide `.abdeckung`), keine Integrations- oder Generator-Einheit ohne Stempel.
  - `make spec-abdeckung` (8G): Exit 0, 370 Fälle mit Kennung, 0 Befunde, Matrix neu erzeugt und committet.
  - `make gates` (12G) auf dem Stand nach dem Move: Nachweis `gates-passed.head` am Kopf des Zweigs.
- **Lerneintrag (benannte Grenze des Werkzeugs, geschärfte Lesart für Nachtag-Slices):** Beim Nachtaggen eines Moduls
  trägt allein die Lektüre die Zuordnung Tag → Festlegung; `make spec-abdeckung` erkennt einen falschen Tag nicht (drei
  von drei Mutationen der Verifikation blieben Exit 0). Drei Quellen falscher oder fehlender Tags kehrten in diesem
  Slice wieder: der Klassen-Tag über Fälle gemischten Gegenstands (F-3), der Tag, der einen Zustand behauptet, den der
  Fall nicht hat (F-1), und die Katalog-Kennung aus der ersten Spalte einer Tabelle, die als „nicht definiert“
  galt (F-2). Für die nächsten Nachtag-Slices (slice-418, 419, 420, 424 und die weiteren) heißt das: den Klassen-Tag
  nur setzen, wenn jeder Fall der Klasse den Gegenstand prüft, sonst an den Fall; eine Kennung, die in der ersten
  Spalte einer Tabelle der Spezifikation steht, ist eine Tag-Kennung; die Stichprobe des Reviews bleibt die einzige
  Sicherung. Die Regel ist benannt, noch nicht verkörpert; die Entscheidung über einen strengeren Modus ist der erste
  Re-Evaluierungs-Trigger der ADR und folgt der Closure des letzten Nachtag-Slice.
- **Beobachtungs-Register:**
  - neu `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`
    ([Eintrag](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/observation.md)), Beleg
    `evidence/slice-423.md` (F-3, V-6); ein Beleg, unter der Schwelle. `BEO-ALL/kriteriums-tag-an-einem-baustein-fall`
    passt nicht: Die Tags der beiden Module tragen kein Kriterium; `BEO-ALL/test-belegt-nicht-was-sein-name-sagt`
    passt nicht: Es geht um den Tag, nicht um den Namen.
  - neu `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung`
    ([Eintrag](../observations/BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung/observation.md)), Beleg
    `evidence/slice-423.md` (F-2); ein Beleg, unter der Schwelle.
  - F-1 (Tag nennt einen Zustand, den Code und Fall nicht haben) hat Träger slice-435; kein Beleg in
    `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` oder `BEO-ALL/tragende-stelle-ohne-fall`: Der Fall
    trägt, die Spezifikation widerspricht dem Code, und das Register führt den Widerspruch nicht.
  - Kosten der Stempel: keine Beobachtung, eine Messung (oben).
  Keine der Beobachtungen erreicht die Schwelle; kein Lese-Schritt fällt an.
- **Paarungen:** prüft nach der DoD die Closure der Welle; das Kästchen bleibt offen.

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
