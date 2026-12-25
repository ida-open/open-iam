# Slice slice-625: Beiträge eines Vermerks speichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 e), Nr. 9 a) (Datensatz, (1) Stelle, (5)) · `SPEC-441` Nr. 6 (Vermerke,
`blockKeysBySites`, `eraseTenant`) und Nr. 10 · `PERS-CT-25`, `PERS-CT-26` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Vermerk und ein offener Eintrag tragen ihre Beiträge je geänderter Stelle, in beiden Speichern und nach
einem Upgrade des Bestands. Die Wirkung der Neuberechnung bleibt dabei, wie sie ist.

**Herkunft:** [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) ersetzt am Vermerk die Felder
für Eingaben, Aufträge und gemeinsame Urheber durch `contributions`. Alle folgenden Slices schreiben und lesen sie.
Zusammen mit der neuen Regel wäre der Umbau zu groß für einen Lauf, denn er berührt den Port, zwei Speicher, das
Schema und die Vertragsfälle.

**Übergang:** Bis [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) führt die Engine je
Vermerk genau einen Beitrag an der Stelle der Regel seines Attributs, mit `revision` 0, den Urhebern, die sie heute
sammelt, und `rejected` falsch. Das ist die Form des Bestands nach `SPEC-386` Nr. 9 a) (5). Ein Vermerk endet wie auf
`main` allein, wenn die Berechnung `baseline` ergibt. Niemand gewinnt dadurch etwas.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Beiträge der einzelnen Stellen durch die Engine —
  [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) und
  [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md).
- Kein Ablösen und kein neues Ende des Vermerks — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md).
- Keine neuen Felder am Aktivierungsauftrag —
  [slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md).
- Kein Feld `resumedBy` am Auftrag — es entsteht mit seinem Erzeuger und dem Wiederaufnehmen,
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) nach
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Port und Speicher:** Vermerk mit `blockId` und `contributions`, offener Eintrag mit `revision` und
      `contributions` sowie `blockKeysBySites` bestehen `PERS-CT-25` und `PERS-CT-26` im Speicher des Testkits und
      gegen PostgreSQL.
- [ ] **Engine:** Sie schreibt die Form aus §1 „Übergang“ und am offenen Eintrag den Rechtezähler der Änderung. Was
      unbestimmt wird, wann ein Vermerk endet und wer als Urheber zählt, ist unverändert.
- [ ] **Bestand:** Das Upgrade ergänzt Vermerke und offene Einträge nach `SPEC-386` Nr. 9 a) (5) in einer
      Transaktion, auch für eine eingespielte ältere Sicherung, bevor eine Berechnung läuft.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Diff ändert Schema oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt`, `PortableRecalculationBlocks.kt` | update | Datensätze, `ContributionSite`, `blockKeysBySites`; Signaturstand der Ports mit `make port-signaturen-schreiben` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/OriginalState.kt` <!-- d-check:ignore (geplante Datei) --> | update | [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) legt `ContributionSite` als öffentlichen Typ in `blf-process` an. Dieser Slice zieht ihn mit derselben Formprüfung nach `blf-api`; `blf-process` nutzt ihn von dort, eine zweite Fassung bleibt nicht. Gespeicherte Form von `ownWrites` unverändert, die Fälle aus slice-640 bleiben grün. Führt `tools/repo/process-proof/soll.tsv` den Typ, zieht der Slice die Sollform nach |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryRecalculationStoreBlocks.kt`, `MemoryRecalculationStoreInputs.kt`), `blf/testing/blf-testing/src/main/` (`RecalculationStore*.kt`) | update | Speicher des Testkits und Vertragsfälle |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresRecalculationBlocks.kt`, `PostgresRecalculationInputs.kt`, `PostgresRecalculationBlockUpgrade.kt`, `META-INF/open-iam/postgresql-base.yaml`) | update | Abbildung und Upgrade; das Schema kommt aus der neutralen Definition |
| `tools/repo/recalculation-block-upgrade.sh`, `docs/referenzanwendung/registry-text-upgrade.md` | update | Ablauf des Upgrades und seine Beschreibung |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt`, `RecalculationBlockAccess.kt`, `RecalculationRightCheck.kt`, `RecalculationInputs.kt`, `RecalculationScheduler.kt` | update | neue Form schreiben und lesen, Wirkung gleich |
| `CheckedRecalculationStore.kt` in `blf-engine`, dazu `CheckedRecalculationStoreTest.kt` | update | `blockKeysBySites` in der Hülle gegen fremde Zeilen aus [slice-783](../in-progress/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md); ohne eigene Umsetzung reicht sie die Antwort ungeprüft durch (H1) |
| `blf/testing/blf-testing/src/test/`, `blf/core/blf-engine/src/test/`, `blf/adapters/driven/blf-persistence-postgresql/src/test/`, `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `referenzanwendung/src/durchstich/` | update | Zellen; vorhandene Fälle auf die neue Form |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| V1 | Vermerk mit zwei Beiträgen derselben Stelle und verschiedener `revision`, einem davon `rejected`, und einem an einer Regel | beide unverändert nebeneinander zurück, `blockId` und `version` ebenso | Beiträge derselben Stelle zusammengefasst; `rejected` nicht gespeichert | U, I |
| V2 | `blockKeysBySites`: alle Aufrufe aus `PERS-CT-25` | je Vermerk ein Schlüssel, aufsteigend; leere Listen liefern nichts | je eine: `packageId` übergangen; `objectIds` übergangen; `targetId` übergangen; doppelte Schlüssel; Mandant übergangen | U, I |
| V3 | offener Eintrag mit `revision` und `contributions`, und ohne `contributions` | unverändert zurück | `contributions` geht verloren; fehlend wird zu leer | U, I |
| V6 | Beitrag und offener Eintrag mit `sameValue` wahr; mit falsch; Bestand ohne das Feld | unverändert zurück; unverändert; falsch | das Feld geht verloren; fehlend wird zu wahr | U, I |
| V4 | `eraseTenant` nach `PERS-CT-26` | 4, dann 2, dann 0; keine Zeile halb; anderer Mandant unberührt | Beiträge zählen als eigene Zeilen; Beiträge bleiben zurück | U, I |
| V5 | Vermerk mit jeder Form des Ausgangswerts nach `PERS-CT-25` | portabler Zugang liefert jede; `blockKeysBySites` liefert ihre Schlüssel, ohne den Wert zu lesen | Suche endet mit `IllegalStateException` bei einem Listenwert | U, I |
| H1 | `blockKeysBySites` liefert der Engine einen Schlüssel eines anderen Mandanten, allein und neben eigenen | der fremde fehlt, die eigenen bleiben; ein Logeintrag ohne Wert und Kennung | Antwort ungeprüft durchgereicht | U |
| W1 | Berechnung zu Gunsten; Grenze überschritten; danach weiterer Auftrag mit neuen und mit schon bekannten Urhebern | ein Beitrag an der Regel, `revision` 0, `rejected` falsch, Urheber vereinigt; bei bekannten Urhebern kein Schreiben | Urheber ersetzt statt vereinigt; Schreiben ohne Änderung | U |
| W2 | wie W1, danach ergibt die Berechnung `baseline`; danach einen anderen Wert, der niemandem nützt | beendet; bleibt unbestimmt | Ende, weil kein Beitrag `rejected` ist | U |
| W3 | `blockId` beim Anlegen, bei einer Ergänzung, nach Ende und erneutem Anlegen | neu; gleich; neu | Kennung je Schreiben neu; Kennung aus Objekt und Attribut gebildet | U |
| W4 | offener Eintrag aus Änderung mit und ohne Erhöhung des Rechtezählers | `revision` ist der Zähler am Ende der Änderung | Zähler vor der Erhöhung | U |
| B1 | Bestand: Vermerk mit `causes`; Vermerk ohne; Eintrag ohne `revision`; Eintrag eines berechneten Attributs ohne `contributions`; unbestimmtes Attribut ohne Vermerk | Beitrag an der Regel mit `causes`; mit `unknown`; 0; `causes` an der Regel; unverändert | je eine Auslassung; `rejected` wahr gesetzt | I |
| B2 | Upgrade scheitert in der Mitte; läuft zweimal; Katalog danach gegen Neuinstallation | keine Teilwirkung; zweiter Lauf ohne Änderung; gleiche Kataloge | je Tabelle eigene Transaktion | I |
| B3 | ältere Sicherung eingespielt, Upgrade, dann erste Berechnung | Vermerk mit seinen Urhebern geprüft | Berechnung vor dem Upgrade verliert die Urheber | I |
| D1 | Berechnung zu Gunsten in der Basiskomposition; Neustart; Berechnung mit `baseline` | Vermerk mit einem Beitrag, danach beendet | wie V1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-386` Nr. 9 a), Datensatz: `blockId`, `contributions` mit Stelle, `revision`, `causes`, `rejected`; `blockId` vergibt das Anlegen | V1, W3 |
| Nr. 9 a) (1): vier Arten einer Stelle | V1, V2 |
| Nr. 9 a) (1): welche Beiträge, Führen, Ablösen, Auftrag; (2) bis (4) | Ausnahme: [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md), [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md), [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md), [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md), [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) |
| Nr. 9 a) (5): Vermerk ohne `contributions`, ohne `causes`; Eintrag ohne `revision`, ohne `contributions`; unbestimmtes Attribut ohne Vermerk | B1 |
| (5): Die Werte setzt das Upgrade oder das Einspielen, bevor eine Berechnung läuft | B1 bis B3 |
| (5): Die nächste Berechnung, die besteht, beendet ihn | Ausnahme: [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) (`POL-E2E-061` (i), (j)) |
| Nr. 8 e): `revision` am offenen Eintrag | W4, V3 |
| `SPEC-300` Nr. 5: fremde Zeile verworfen, bevor etwas entsteht | H1 |
| Nr. 8 e), Nr. 9 a): `sameValue` an Eintrag und Beitrag | V6 für die Form; setzen: [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md); Wirkung: [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) |
| Nr. 8 e): `contributions` allein an berechneten Attributen, nach Nr. 8 d) | V3 für die Form; Inhalt: [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) |
| `SPEC-441` Nr. 6 e): Regeln von `blockKeysBySites`, Gleichheit zweier Stellen | V2, V5 |
| Nr. 6: `eraseTenant` zählt Beiträge nicht und entfernt keinen Datensatz halb | V4 |
| Nr. 10: jede Operation in genau einem Teil des Ports | Prüfung des Signaturstands (`make port-signaturen-check`); die 32 Operationen in fünf Teilen erreichen [slice-637](slice-637-portablen-zugang-zu-vermerken-verlangen.md) und [slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function | Ausnahme: prüft die Regeln, nicht die Form — [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md), [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md), [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md), [slice-622](slice-622-vermerk-bei-nicht-mehr-rechterelevantem-attribut-halten.md), [slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md) |
| DoD Port / Engine / Bestand | V1 bis V6 / W1 bis W4, D1 / B1 bis B3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt
in `done/`, die angenommene [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) liegt mit ihrem
Wortlaut auf `main`, und kein Slice in `in-progress/` ändert den Port `RecalculationStore` oder das Grundschema der
Persistenz. Außerdem liegt
[slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) in `done/`; er legt
`ContributionSite` an.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Port und Speicher gehen nicht mit dem Upgrade in ein Review; dann geht das
  Upgrade (B1 bis B3) in einen eigenen Slice, der vor
  [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) liegt.
- `in-progress` → `open` (blockiert): Der Bestand führt eine Form, aus der `SPEC-386` Nr. 9 a) (5) keinen Beitrag
  bestimmt.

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

- Rund 35 Kotlin-Dateien, davon die Hälfte Tests und Vertragsfälle; das ist der größte Slice der Reihe — **Ausgang:**
  bei der Closure.
- Zwischen diesem Slice und [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) bleibt ein Wert nach
  einem Vorteil unbestimmt, bis `baseline` wieder herauskommt, wie schon auf `main` — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, das Testkit,
`blf-persistence-postgresql`, `blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle V2).

Alle berührten Sub-Areas GF.
