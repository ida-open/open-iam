# Slice slice-820: Attributrechte bei jeder Policy fragen und Leserecht vor dem Ändern verlangen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) ·
[ADR-0244](../../adr/0244-leserecht-vor-dem-aendern.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md)

**Berührte Spec-Stellen:** `SPEC-126` · `SPEC-238` Nr. 3 c) · `SPEC-382` Nr. 5, Nr. 8 und Nr. 9 · `SPEC-383` Nr. 3 und
Nr. 4 · `SPEC-385` Nr. 7 · `SPEC-387` Nr. 3 · `SPEC-440` Nr. 4 und Nr. 5 · `SPEC-443` Nr. 3 und Nr. 4 · `SPEC-456` Nr. 1
und Nr. 6 a) · `SPEC-382` Nr. 10 · `SPEC-386` Nr. 6 · `SPEC-441` Nr. 2 b) · `SPEC-300` Nr. 3 e) · `SPEC-203` Nr. 1 ·
`SPEC-057` (`SEC-29`, `SEC-79`, `SEC-103`, `SEC-130`, `SEC-131`, `SEC-132`) — die Texte liegen auf dem Zweig; der Slice
baut sie und ändert sie nicht. Lastenheft, beide ADRs und die Spezifikationstexte hat der Nutzer am 2026-12-31
angenommen (§4).

**Verantwortlich:** Claude (attributrechte-entwurf)

**Autor:** Claude (Planner). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Attributverbot wirkt an Objektport, Gleichheitsauswahl und Laufzeit bei jeder Umsetzung der Policy, und
über die Objekt- und Relationsports ändert, löscht oder verknüpft allein, wer das Betroffene lesen darf.

**Schnitt.** Beide Entscheidungen gehen in einen Slice:

- Sie bestimmen dieselbe Fragefolge (`SPEC-383` Nr. 4 a), `SPEC-385` Nr. 7 d)) an denselben Stellen:
  `ObjectComponent`, `ObjectRelationWriter`, `ObjectCommandLedger`. `SEC-130` prüft an einem `update` beides.
- Ein Teil allein auf `main` ließe Spezifikation und Code auseinanderlaufen oder nennt eine Lücke, bevor sie
  geschlossen ist. Zwei Slices müssten deshalb ohnehin gemeinsam übernommen werden.

Innerhalb des Slice bleiben die Teile getrennte Commits (§3, Reihenfolge).

**Bestand** am Stand `6ede1d4dd`; am übernommenen Hauptstand `2e93d0a59` (mit slice-567 und slice-821) und an
slice-798 (`8659cfc31`) nachgelesen, unverändert:

- `ObjectComponent` fragt `attribute.read` und `attribute.write` nur mit `modelAttributeChecks`; die Voreinstellung ist
  falsch. `Basiskomposition` setzt den Schalter auf `modelPolicyBound`. Mit einer eigenen Policy oder der festen
  Zuteilung fragt der Objektport also kein Attribut. Gleichheitsauswahl und Laufzeit fragen mit eigener Policy, mit der
  festen Zuteilung nicht.
- Derselbe Schalter steuert mehr als die Fragen. An allen drei Eingängen nimmt der Kern nur mit ihm vor dem Lesen den
  Rechtezähler geteilt; `ObjectComponent.get` liest nur mit ihm das Objekt mit `forUpdate`. Unabhängig davon wählt
  `Basiskomposition` die Lesetransaktion (`rightsReads`): mit dem Mandantenmodell `PostgresUnitOfWork.rightsSnapshot`
  (`REPEATABLE READ` nach der geteilten Rechtesperre, weist Schreiben ab), sonst die schreibfähige `UnitOfWork` mit
  `READ COMMITTED`. Mit eigener Policy können Entscheidung und gelieferter Wert deshalb heute aus verschiedenen Ständen
  stammen, auch bei Gleichheitsauswahl und Laufzeit, deren Fragen schon laufen.
- `get` mit `forUpdate` hat keine Stelle in der Spezifikation (`SPEC-440` Nr. 5 d) nennt allein `update` und `delete`).
  Unter `rightsSnapshot` trägt die Zeilensperre nichts bei und lässt Schreiber auf Leser warten.
- `update`, `delete`, `createRelation` und `deleteRelation` fragen kein `object.read` am Objekt bzw. an der Quelle.
- Ein nicht lesbares Ziel ist beim Entfernen einer Relation `RELATION_INVALID`. Bei unbekannter `relationId` fragen
  `getRelation` und das Entfernen allein den Typ der Quelle.
- Die Wiederholung prüft allein die aufgezeichneten Fragen; ein abgewiesenes `object.read` wird dabei
  `RELATION_INVALID`.
- Das Double der Policy antwortet ohne Festlegung und ohne `explicit` mit `DENY` statt `HIDE`.
- Ohne Befund gelesen: Die Modellauswertung (`ModelEvaluation`) erfüllt `SPEC-385` Nr. 7 bei Verbot und fehlender
  Festlegung. `ProcessInstanceQueries` liefert keine Attributwerte. Die Rückführung (`GrantRights`) fragt schon jedes
  Attribut.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ports mit eigener Aktion (Organisation, Zuweisungen, Lebenszyklus): Ob sie ein Leserecht verlangen, lässt
  [ADR-0244](../../adr/0244-leserecht-vor-dem-aendern.md) Nr. 6 offen. Das ist eine Entscheidung, kein Bau.
- Kein Bestellkatalog: [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) Nr. 6 nimmt ihn aus; seine Felder
  bleiben ohne Attributfrage. Allein der Hinweis in der Betreiberanleitung gehört hierher.
- Keine Berichte (`GOV-E2E-051`): Sie sind nicht gebaut. Den Bau trägt
  [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md), den Fall
  [slice-757](../open/slice-757-funktionstrennung-rezertifizierung-und-berichte-im-e2e-belegen.md).
- Keine führenden Quellen und keine Bestandsaufnahme (`QUE-E2E-009`, `QUE-E2E-022`, `BES-E2E-011`, `BES-E2E-013`,
  `SEC-43`, `SEC-44`): Die Verfahren fehlen noch; die Träger stehen in der Falltabelle. Die Rangfolge aus
  `QUE-E2E-009` prüft hier L13 am Kern.
- Kein `UndeterminedValuePort` und keine Vorlage von Ständen mit unbekannten Urhebern: Die Ports bauen
  [slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) und
  [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md), gleich nach dem neuen Text.
- Keine weitere Komposition: `SEC-29`, `SEC-130`, `SEC-131` und `SEC-132` laufen dort mit
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Kein Entfernen der festen Zuteilung: Das trägt
  [slice-769](../open/slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md). Bis dahin
  beantwortet sie die neuen Fragen (P11).
- Keine Frage für Wege ohne Frage an den Port (Prozessbefehle, Neuberechnung, Systemläufe): `SPEC-382` Nr. 5 und
  `SPEC-383` Nr. 4 e) nehmen sie aus. L6 belegt das.
- Keine Angleichung der Antwortzeit und keine Änderung an `UNIQUENESS_VIOLATED`: `THR-048` benennt beides als Rest.
- Keine Änderung an den Signaturen in `blf-api`: Der Vertrag ändert Antworten, keine Typen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Attributfragen:** Objektport, Gleichheitsauswahl und Laufzeit fragen bei jeder Umsetzung der Policy je
      Attribut. Kein Schalter der Komposition nimmt die Fragen weg (P1 bis P11). Entscheidungen und Antwort jedes
      lesenden Aufrufs stammen aus einem Lesestand (Z1 bis Z10).
- [x] **Leserecht vor dem Ändern:** `update`, `delete`, `createRelation` und `deleteRelation` stellen alle Leserechte in
      der festgelegten Folge zuerst, auch bei einer Wiederholung und bei nicht vorhandenen Kennungen (L1 bis L21).
- [x] **Vertrag für eigene Umsetzungen:** `POL-CT-26`, `OCP-SC-05`, `OCP-SC-09`, `OCP-SC-11`, `OCP-SC-12`,
      `OCP-SC-14`, `OQP-SC-05` und `OQP-SC-01` mit `get` prüfen das neue Verhalten an Double und Kern, und die
      Anleitungen nennen, was eine eigene Policy und ein Dienst ohne Leserecht ändern müssen (V1 bis V12).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter jeder ihrer Mutationen rot; die
      Satztabelle in §3 stimmt mit dem gebauten Stand überein. Die Mutationen laufen in Wegwerfkopien des committeten
      Stands. Der Beleg nennt je Mutation den Fall und die Meldung.
- [x] `SEC-130`, `SEC-131`, `SEC-132` und `SEC-79` laufen vollständig in `make e2e-embedded`, die geänderten Teile
      von `SEC-29`
      (b) und (e) ebenso. Jeder Teilfall des Wortlauts hat einen Fall.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review, weil sich die Verdrahtung der
      Komposition ändert.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make process-proof-check` ist grün. Die Differenz der Sollstände unter `tools/repo/process-proof/` ist im Review
      gelesen und allein durch die geänderte Verdrahtung erklärt.
- [x] `make port-signaturen-check` ist ohne neuen Stand grün.
- [x] Die Messung nach §3 ist gefahren; §7 nennt Aufbau, Werte und Grenze.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Die Closure fährt jedes E2E-Target nach `SPEC-542` Anm. 10 Nr. 7 einmal, nacheinander, auf dem Stand, der nach
      `main` geht. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit ab erster
      Anfrage und Laufzeit ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
      [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
      [ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md)).
- [x] Lastenheft, Spezifikation, beide ADRs, Reviews, dieser Plan und der Code liegen auf einem Zweig und gehen mit
      dessen Übernahme gemeinsam auf `main`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation
      belegt die DoD.
- [x] Doku-Update nach §3 (V7 bis V9); die Anleitung für Betreiber nennt die Folge langer lesender Aufrufe (V8).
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

`engine/` steht für `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`, `testing/` für
`blf/testing/blf-testing/src/`, `ref/` für `referenzanwendung/src/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `engine/ObjectComponent.kt` | ändern | Attributfragen ohne Schalter; Leserechtsfolge in `update` und `delete`; `HIDE` beim Setzen wird `ACCESS_DENIED`; Lesewege stets mit geteiltem Rechtezähler, `get` ohne `forUpdate` |
| `engine/ObjectReadRights.kt` | neu | einzeln gestellte Leserechtsfolge; `HIDE` und `DENY` enden mit derselben Ausnahme ohne Modellstand |
| `engine/ObjectRelationWriter.kt` | ändern | Quelle zuerst; entferntes Ziel `ACCESS_DENIED`; unbekannte `relationId` fragt beide Typen, nicht deklarierte Relationsart einmal die genannte Kennung; `relation.delete` entfällt je |
| `engine/ObjectCommandContent.kt` | ändern | nennt die zu entfernenden Relationen in der Folge des Befehls, für die Leserechte an ihren Zielen |
| `engine/ObjectCommandLedger.kt` | ändern | Wiederholung verlangt die Leserechte auch, wenn die Aufzeichnung sie nicht führt; Ziel einer Anlage bleibt `RELATION_INVALID` |
| `engine/ObjectListings.kt` | ändern | `getRelation` fragt bei unbekannter `relationId` auch den Zieltyp |
| `engine/AttributeSelection.kt`, `RuntimeAccess.kt`, `RuleRuntime.kt` | ändern | Schalter entfällt; Fragen und geteilter Rechtezähler bleiben bei jeder Umsetzung |
| `engine/ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt` | prüfen | teilen Bausteine mit dem Port und dürfen keine Frage erben (L6) |
| `blf/core/blf-policy/…/GrantPolicy.kt` | ändern | beantwortet `attribute.read` aus `object.read`, `attribute.write` aus `object.update`, bei `NEW` aus `object.create`; mit `explicit` keine Erlaubnis |
| `ref/main/…/komposition/Basiskomposition.kt`, `BlfModelComposition.kt` | ändern | Verdrahtung ohne Schalter; `rightsReads` ist bei jeder Umsetzung `rightsSnapshot`; Kommentare nach dem Stand |
| `blf/adapters/driven/blf-persistence-postgresql/…/PostgresUnitOfWork.kt`, dazu beide Kompositionen oben | ändern | Alle Instanzen einer Komposition (schreibend, `rightsSnapshot`, `readOnlySnapshot`) teilen einen Fadenvermerk über die offene Transaktion; geprüft wird vor Verbindung und Rechtesperre (Z10) |
| `tools/repo/process-proof/soll*.tsv` | nachführen | Sollstand der geänderten Komposition |
| `testing/main/…/ObjectWriteScenarios.kt`, `ObjectRelationWriteScenarios.kt`, `ObjectCommandRuleScenarios.kt`, `RelationQueryScenarios.kt` | ändern | V2 bis V5, V10, V12; übrige Szenarien auf Principals ohne Leserecht prüfen |
| `testing/main/…/ObjectPortFixture.kt` | ergänzen | `ObjectRights` braucht je Attribut die Antworten `HIDE` und `DENY` beim Lesen und `DENY` beim Schreiben, mit Voreinstellung |
| `testing/main/…/ObjectQueryScenarios.kt` | ergänzen | V11 als Teil von `OQP-SC-01`, ohne eigene Kennung; der Ausnahmetext (`SEEN`) nennt den Attributschutz nicht mehr als ungeprüft |
| `testing/test/…/ObjectPortKernelFixture.kt` | ändern | beantwortet `attribute.*`; `relation.create` für eine nicht deklarierte Relationsart verweigert sie (V10) |
| `testing/main/…/PolicyContract.kt`, `Policy*Cases.kt` | ergänzen | `POL-CT-26` (V1) |
| `testing/testFixtures/…/memory/` (`MemoryDatabase` für Z10, `MemoryPolicy`, `MemoryObjectCommands`, `MemoryObjectQueries`, `MemoryObjectVault`, `PeerUnitOfWork`, `ObjectWorld`, `ObjectPortDefect`, `PolicyDefect`) | ändern | Double nach dem neuen Text; je Mutation der Fitness Function eine Verletzung |
| `testing/test/…/ObjectPortViolationTest.kt`, Policy-Verletzungen, Kern-Verträge | ergänzen | genaue Zuordnung der Verletzungen (V6) |
| `blf/testing/blf-testing/verbraucher/…/BeispielPolicy.kt` | ändern | `HIDE` statt `DENY` beim Lesen; Muster für eigene Umsetzungen |
| `blf/core/blf-engine/src/test/` (`ObjectAttributeChecksTest`, neue Klasse zur Leserechtsfolge) | ändern, neu | P1 bis P9, L1 bis L21, Z6 als Unit (Z10 als Unit bei `PostgresUnitOfWorkTest` und am Double); die beiden Fälle „ohne aktives Modell fragt es keines“ widersprechen dem Text und kehren sich um |
| `iam/application/open-iam-provisioning/src/test/…/KontoEigentumTest.kt` | geprüft, unverändert | trägt `SEC-103`, setzt seine Zustände am Speicher und führt keinen Principal; ein Leserecht hat dort keinen Gegenstand. Fall (a) mit den Principals `P1` und `P2` ist nicht gebaut |
| `ref/durchstich/…` (je eine Klasse zu `SEC-130`, `SEC-131` und `SEC-132`, Fixture mit aufzeichnender und anhaltender Policy) | neu | P1 bis P8, L1 bis L10, L19, Z1 bis Z10 ohne Z6 im E2E |
| `ref/durchstich/…/ObjectReadRightsPostgresTest.kt`, `TenantIsolationModel.kt` | ändern | `SEC-29` nach dem neuen Text (L14, L15); die Dateien stammen aus [slice-798](../done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) |
| `ref/test/`, `ref/durchstich/`, `blf/**/src/test/`, `iam/**/src/test/` mit eigener Policy oder eigenen Zuteilungen | ändern | Principals erhalten das Leserecht, das ihr Fall braucht; keine Erwartung ändert sich. Modelle, deren Leseregel selbst Gegenstand des Falls ist, geben es über eine Angabe in `call.permissions`; keine Änderung am Bestand gibt oder nimmt es |
| `ref/durchstich/…/UnknownCausesRestorePostgresTest.kt`, `ProtectedValuesFixture.kt` | ändern | In `UnknownCausesRestorePostgresTest` ruft die begünstigte Person ohne Angabe in `call.permissions` auf und liest das Prüfobjekt deshalb weiter nicht; in `ProtectedValuesFixture` ersetzt `object.read` die Zuteilung von `attribute.read`, die nicht wirkt |
| `ref/durchstich/…/ModuleWritePostgresTest.kt` | ändern | Der Mitschnitt nach dem Commit des Lesestands enthält auch bei fester Zuteilung die Freigabe des geteilten Rechtezählers |
| `ref/main/resources/regelpakete/zugang.json` | ändern | Das ausgelieferte Beispielmodell erlaubt `iam-admin` das Ändern von Identitäten; ohne `object.read` und `attribute.read` in derselben Regel endete jedes `update` mit `ACCESS_DENIED` |
| `docs/user/autorisierung-einrichten.md`, `docs/user/eigenen-adapter-schreiben.md`, `docs/user/komposition.md` | ändern | V7, V8 |
| `docs/developer/bauen-und-testen.md` | ergänzen | Antwort der Policy nach `POL-CT-26` |
| `docs/user/pseudonymisierung.md` | ändern | Leserecht bei der Rückführung mit fester Zuteilung; was ein Attribut sperrt |
| `harness/sensors/skalierungsmessung.md` | ergänzen | V9 |
| `harness/README.md` §Sensors, `harness/sensors/{test,contract-test,durchstich,process-proof-check}.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | nachführen | neue Fälle; Stempel schreibt allein der Lauf |

**Umfang.** `git ls-files '*.kt' | xargs grep -lE 'PolicyPort|GrantPolicy|Grant\(|modelAttributeChecks|MemoryPolicy'`
nennt am Stand `6ede1d4dd` die Dateien, an denen eine Policy oder eine Zuteilung hängt (159). Nicht jede ändert sich:
Allein ein Principal, der ohne Leserecht ändert, oder eine Policy, die `attribute.*` mit `DENY` beantwortet, fällt auf.
Der Implementer hält je geänderter Testklasse fest, welches Recht fehlte.

**Reihenfolge:**

1. `main` mit slice-567 und slice-798 in den Zweig übernehmen; Bestand oben und Überschneidungen neu prüfen.
2. Vertragsfälle, Double und Verletzungen; das Kern-Modul ist danach an den neuen Fällen rot.
3. `GrantPolicy` und `BeispielPolicy`, vor dem Entfernen des Schalters.
4. Attributfragen ohne Schalter; ein Leseweg für jede Umsetzung; Komposition; Prozessnachweis.
5. Leserechtsfolge, Relationen, Wiederholung.
6. Unit-Fälle zu `SEC-79`, `SEC-130`, `SEC-131`; Anpassen der Bestandsfälle.
7. E2E-Fälle, `SEC-29`; Messung; Anleitungen und Sensoren.
8. `make gates`, zusätzlicher Lauf von `make e2e-embedded`, Review, Verifikation, Closure, gemeinsamer Push.

**Fachliche Bindungen für den Bau:**

- An der ersten Antwort ohne `ALLOW` endet die Folge ohne weitere Frage. Die Leserechte vor dem Ändern gehen deshalb
  einzeln an den Autorisierungsschritt, nicht als Stapel. `HIDE` kommt von dort ohne Ausnahme zurück und wird an dieser
  Stelle `ACCESS_DENIED`.
- Die Wiederholung bestimmt Objekt, Quelle, Attribute und Ziele aus Befehlsinhalt und Aufzeichnung. Eine ältere
  Aufzeichnung ohne die neuen Fragen gilt nie als Erlaubnis. Fehlt ihr eine Angabe, meldet der Implementer das.
- Lesestand: Die tragende Stelle ist `SPEC-382` Nr. 10. `rightsSnapshot` leistet a) und b) (1) bis (4) schon und ist
  in beiden Kompositionen vorhanden; neu ist allein der gemeinsame Fadenvermerk für (5). Der Schutz der
  Modulbindung gilt schreibfähigen Transaktionen (`SPEC-428` Nr. 8 a)); dieser Leseweg weist Schreiben ab. Das
  Audit-Ereignis `PSEUDONYM_QUERY` bleibt in seiner eigenen Transaktion nach dem Lesen.
- Verklemmung zwischen getrennten Aufrufen: Ein lesender Aufruf nimmt allein die ersten beiden Sperren der Folge nach
  `SPEC-386` Nr. 6, in deren Reihenfolge, und danach keine mehr. Wer eine davon ausschließlich hält, nimmt sie in
  derselben Reihenfolge oder allein den Mandantensatz (Änderung der Erlaubnisliste). So entsteht kein Kreis; gewartet
  wird nach `SPEC-382` Nr. 10 b) (1) und (2).
- Verklemmung im selben Faden: Ruft Code in einer offenen Transaktion einen lesenden Port, wartet dieser auf die eigene
  Transaktion, wenn sie eine der Sperren ausschließlich hält; die Datenbank sieht darin keinen Kreis. `SPEC-441` Nr. 2
  b) verlangt dort einen sofortigen Programmfehler. Heute erkennt ihn jede Instanz von `PostgresUnitOfWork` nur für
  sich; der Bau teilt die Erkennung (Z10).
- Aufrufe ohne Leserecht enden, bevor der Port Existenz, Version, Schema, Eindeutigkeit oder einen `MutationGuard`
  auswertet. Sperren dürfen davor liegen (`SPEC-440` Nr. 5 d)).

**Messung.** `make skalierungsmessung` misst die Neuberechnung; im Messfenster stellt sie keine Attributfrage
(`SPEC-382` Nr. 5 f)) und zeigt die Folge dieses Slice nicht. Die Leistungsmessung nach `SPEC-203` Nr. 1 stellt sie, ist
aber noch nicht gebaut; sie trägt [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md).
Deshalb misst der Implementer einmal gegen PostgreSQL, auf dem Stand von `main` vor der Übernahme und auf dem Zweig, auf
demselben Rechner ohne Fremdlast:

- Aufrufe: `get`, `update` mit einem und mit allen Attributen, Entfernen von zehn Relationen; Objekte mit 10
  Attributen wie im Lastprofil (`SPEC-189`) und mit 50.
- Umsetzungen: Modell der Installation und eine eigene Policy, die alles erlaubt.
- Werte: Fragen an `PolicyPort`, Lesesichten und SQL-Anweisungen je Aufruf, davon gesondert die innerhalb der
  Entscheidungen; Zeit je Aufruf als Median und 95. Perzentil nach einer Aufwärmphase.

Für `get` und für `update` mit einem Attribut nennt
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) Zielwerte: 95. Perzentil unter 200 ms und unter
500 ms im Lastprofil auf dem CI-Runner. Diese Messung läuft ohne das Lastprofil und belegt die Zielwerte nicht. Für
die übrigen Aufrufe gibt es keinen Zielwert.

Mehr Attribute heißen mehr Fragen und damit mehr Anweisungen; das gilt für `get` schon auf `main` und ist kein Befund.
Der Implementer hält an und legt den Befund vor dem Review dem Architect vor, wenn eines davon zutrifft:

- **Fragen je Aufruf:** Ihre Zahl liegt über der Folge der Spezifikation: `get` 1 + n, `update` mit m Attributen
  2 + 2m, Entfernen von r Relationen 2 + 2r, je mit einem Leserecht am Objekt und dem Recht zum Ändern.
- **Anweisungen je Frage:** Gezählt werden allein SQL-Anweisungen zwischen Beginn und Ende einer Entscheidung des
  `PolicyPort`. Ihre Steigung über die Zahl der Fragen, gemessen zwischen 10 und 50 Attributen, ist beim Modell auf dem
  Zweig größer als auf `main`, je Aufruf verglichen; oder die eigene Policy, die nichts liest, löst auf dem Zweig eine
  solche Anweisung aus. `set_config('statement_timeout', …)` zählt nicht: `PostgresPolicyBudget` setzt die Zeitgrenze
  vor einer Lesung nur, wenn sich die Restzeit in ganzen Millisekunden geändert hat. Ihre Zahl folgt damit der Laufzeit
  und nicht der Zahl der Fragen, und sie schwankt zwischen gleichen Aufrufen. Die Koordination hat diese Auslegung am
  2027-01-01 bestätigt; die Werte mit dieser Anweisung stehen in §7.
- **Zielwert:** `get` oder `update` mit einem Attribut hält bei 10 Attributen auf `main` den Zielwert ein und verfehlt
  ihn auf dem Zweig.

Keines trifft auf `main` selbst zu: Die ersten beiden vergleichen mit der Folge bzw. mit `main`, das dritte setzt
voraus, dass `main` den Wert hält. Das Messprogramm bleibt außerhalb des Repos; §7 nennt Aufruf und Werte.

### Matrix: Attributfragen

`SEC-130` hat fünf Läufe für das Attribut A: (a) Lesen `HIDE`, Schreiben `DENY`; (b) beides `DENY`; (c) beides `ALLOW`;
(d) Lesen `ALLOW`, Schreiben `DENY`; (e) Lesen `HIDE`, Schreiben `ALLOW`. T ist immer erlaubt.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `get`, (a) bis (e); als Unit auch `DENY` als Entscheidung eines eigenen Autorisierungsschritts und eine Abweisung mit Modellstand | (a), (e) T ohne A; (b) `ACCESS_DENIED`, ohne Modellstand; (c), (d) beide | Unit, E2E | Frage entfällt für ein ungeschütztes Attribut; `DENY` lässt das Attribut nur weg; der Modellstand erreicht den Aufrufer |
| P2 | `update` mit gespeichertem und mit neuem Wert für A, (a) bis (e) | nur (c) gelingt, sonst `ACCESS_DENIED` | Unit, E2E | `attribute.read` entfällt vor dem Setzen; `HIDE` lässt das Setzen zu; gleicher Wert überspringt die Frage |
| P3 | `update`, das A entfernt, (a) bis (e) | wie P2 | Unit, E2E | Entfernen fragt nur nach gesetzten Attributen |
| P4 | Anlage mit A, (a) bis (e) | (c), (e) gelingt, sonst `ACCESS_DENIED` ohne neues Objekt | Unit, E2E | das Anlegen fragt `attribute.read`; `attribute.write` entfällt |
| P5 | `evaluate` mit Regel über A, (a) bis (e) | (c), (d) gelingt, sonst `ACCESS_DENIED` | Unit, E2E | Schalter der Laufzeit bleibt für eine Umsetzung aus |
| P6 | Gleichheitsauswahl über A, (a) bis (e) | (c), (d) gelingt, sonst `ACCESS_DENIED` | Unit, E2E | Schalter der Auswahl bleibt für eine Umsetzung aus |
| P7 | Aufzeichnung der Policy in jedem Lauf | `get` und jedes `update`: `attribute.read` für A; danach `attribute.write` nur in (c), (d); Anlage: allein `attribute.write`; nie `explicit` | Unit, E2E | `attribute.write` vor `attribute.read`; Frage trägt `explicit` |
| P8 | Bestand, Antwort, Log und Trace nach jeder Abweisung | O unverändert, (a), (b), (d) kein neues Objekt; in (a), (b), (e) kein Canary | E2E | Fehlermeldung nennt den Wert |
| P9 | `SEC-79`: `validate` und `evaluate` mit und ohne `simulate`, Verbot an einem ungeschützten Attribut, zwei gespeicherte Werte | `ACCESS_DENIED` ohne Regelkennung und Trace, bei beiden Werten gleich | Unit, E2E | die Auswertung fragt nur geschützte Attribute |
| P10 | Ausgelieferte Policy (`SPEC-385` Nr. 7): ungeschützt ohne Regel, Verbot, geschützt ohne Regel, je Lesen und Schreiben | `ALLOW`; `HIDE` bzw. `DENY`; Eintrag des Modells bzw. `DENY` | Unit | Verbot an einem ungeschützten Attribut antwortet beim Lesen `DENY` |
| P11 | Feste Zuteilung: Attributfrage mit und ohne Recht am Objekt, mit `explicit`, mit `NEW` | aus dem Recht am Objekt abgeleitet; mit `explicit` `HIDE` bzw. `DENY` | Unit; Bestand im E2E | leitet `attribute.write` aus `object.read` ab; erlaubt mit `explicit` |

### Matrix: Ein Lesestand

Aufbau nach `SEC-132`: Status S und Attribut A an O. Die Policy hält den Aufruf an der letzten Frage an; dann läuft die
zweite Transaktion. „Eigene“ ist die eigene Umsetzung, „Modell“ die ausgelieferte. Jeder Wartepunkt hat eine Frist;
ihr Ablauf ist ein Fehlschlag, kein Beleg. Dass eine Sitzung wartet, belegt `pg_blocking_pids` für ihre Kennung: Es
nennt die Sitzung des anderen Aufrufs. Woran sie wartet, zeigt `wait_event` (`advisory` ist der Rechtezähler).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | `get`, eigene; S und A ändern sich, `geheim` nach `offen` und umgekehrt | T ohne A bzw. der frühere Wert; nie neuer Status mit früherem Wert; der nächste Aufruf folgt dem neuen Stand | E2E | Lesetransaktion der eigenen Policy ist `READ COMMITTED` |
| Z2 | Gleichheitsauswahl über A, eigene; Änderung nach der Attributfrage zum letzten Objekt, vor der Suche | `ACCESS_DENIED` bzw. Treffer nach dem früheren Wert | E2E | wie Z1; Suche in eigener Transaktion |
| Z3 | `evaluate` und `validate`, eigene; Änderung an O und an einem über einen Pfad gelesenen Objekt | `ACCESS_DENIED` bzw. Ergebnis aus den früheren Werten | E2E | wie Z1 |
| Z4 | `getRelation` und `listRelations`, eigene; Lesbarkeit des Ziels ändert sich | Relation fehlt bzw. `ACCESS_DENIED`, oder sie steht nach dem früheren Stand | E2E | wie Z1 |
| Z5 | Aufrufe aus Z1 bis Z4 mit Modell; S ist rechterelevant | Antwort nach dem früheren Stand; die zweite Transaktion wartet am Rechtezähler auf den Aufruf und wird erst nach ihm bestätigt; danach folgt jeder Aufruf dem neuen Stand | E2E | die Rechtesperre in `rightsSnapshot` (`withSharedRights`) entfällt |
| Z6 | Sperren je Leseweg bei Modell, eigener Policy und fester Zuteilung | zuerst Rechtezähler geteilt, dann Mandantensatz; keine Objektzeile; Transaktion aus dem Leseweg | Unit | Zählersperre hängt an der Umsetzung; Mandantensatz vor dem Zähler |
| Z7 | Z1 mit eigener Policy; mit Modell eine Änderung eines nicht rechterelevanten Attributs | die zweite Transaktion wird bestätigt, während der Aufruf angehalten ist | E2E | `get` liest mit `forUpdate` |
| Z8 | `update` von A, je Umsetzung; zweite Transaktion ändert S an O | sie wartet bis zum Commit des `update`: bei der eigenen an der Objektzeile, beim Modell am Rechtezähler | E2E | eigene: `update` liest O ohne `forUpdate`; Modell: `update` sperrt den Rechtezähler nicht, die zweite wartet dann an der Objektzeile statt am Zähler |
| Z9 | Wiederholung eines `update` von A; S wird auf `geheim` bestätigt: je Umsetzung, bevor die Wiederholung den Rechtezähler sperrt; bei der eigenen dazu nach dieser Sperre, vor der ersten Frage | `ACCESS_DENIED` ohne gespeichertes Ergebnis | E2E | die Wiederholung entscheidet aus dem Stand der Aufzeichnung |
| Z10 | verschachtelt: `get` und die Gleichheitsauswahl im Faden einer offenen Transaktion, die den Rechtezähler erhöht hat, je bei eigener Policy und Modell; `execute` über jede andere Instanz derselben Komposition | sofortiger Programmfehler ohne Fehlercode, keine zweite Verbindung geliehen, keine Sperre angefordert; danach läuft derselbe Aufruf außerhalb der Transaktion normal | Unit, E2E | Fadenvermerk gilt je Instanz: Im E2E wartet der Aufruf, bis die Frist den Fall abbricht und die Sitzung beendet; im Unit-Fall wird eine Verbindung geliehen |

### Matrix: Leserecht vor dem Ändern

Principals P, Q, R, S, T und U nach `SEC-131`. „Ohne Wirkung“ heißt: keine Mutation, kein Ereignis, kein Auftrag.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | (a) P: `update` und `delete`, je mit passender Version, veralteter Version, eingehender Referenz, nicht vorhandener Kennung; dazu ein verwalteter Typ | stets `ACCESS_DENIED`, gleich bis auf `correlationId`, einzige Frage `object.read`, ohne Wirkung | Unit, E2E | Frage entfällt je Operation; `object.read` steht nach `object.update` bzw. `object.delete` |
| L2 | (a) P: `createRelation` und `deleteRelation` an O, mit nicht vorhandener Quelle bzw. `relationId` | wie L1 | Unit, E2E | Frage an der Quelle entfällt je Operation; Existenz der Quelle vor dem Recht |
| L3 | (b) R: `update` und `delete` an einem anderen vorhandenen Objekt und an einer nicht vorhandenen Kennung | wie L1 | Unit, E2E | nicht vorhandene Kennung fragt `ANY_OF_TYPE` |
| L4 | (c) Q verliert `object.read`: Wiederholung mit gleichem Inhalt, mit Aufzeichnung ohne diese Frage, mit anderem Inhalt; Leserecht allein am einzelnen, inzwischen gelöschten Objekt bzw. Ziel | `ACCESS_DENIED` ohne gespeichertes Ergebnis, ebenso; `COMMAND_ID_CONFLICT` ohne Stand; `ACCESS_DENIED` nach Fragen auf Typebene (`SPEC-443` Nr. 4) | Unit, E2E; gelöschtes Objekt Unit | ein gelöschtes Objekt gilt als vorhanden; Frage fehlt bei der Wiederholung; Aufzeichnung ohne Frage gilt als Erlaubnis; Recht vor dem Inhaltsvergleich |
| L5 | (d) Q: die Aufrufe aus L1 und L2 | Erfolg, `OBJECT_VERSION_CONFLICT`, `OBJECT_REFERENCED`, `OBJECT_NOT_FOUND` | Unit, E2E | jeder Aufruf mit Leserecht wird abgewiesen |
| L6 | (d) P legt ein Objekt an; ein Prozess aus einer Handlung von Q ändert ein für Q nicht lesbares Objekt | beides gelingt; der Prozess stellt keine Leserechtsfrage | Anlegen: Unit, E2E; Prozess: E2E (`SEC-131` (d)) | das Anlegen fragt `object.read`. Für den Prozess gibt es keine Mutation: `ObjectProcessCommands` erhält keinen Autorisierungsschritt; der E2E-Fall belegt, dass keine Leserechtsfrage entsteht |
| L7 | (e) S: `getRelation`, `deleteRelation`, `removeRelations` für eine bestehende und eine unbekannte Relation; Entfernen zusammen mit Anlage zu nicht vorhandenem Ziel; Q an der unbekannten | S stets `ACCESS_DENIED`, je Operation gleich, ohne Wirkung; Q `OBJECT_NOT_FOUND` | Unit, E2E | Existenz hängt allein am Typ der Quelle; `RELATION_INVALID` steht vor dem Leserecht; `relation.delete` wird bei unbekannter Relation gefragt |
| L8 | (f) T, je mit `HIDE` und `DENY`: A gleich, A anders, A entfernen, A mit fremdem eindeutigem Wert, A mit veralteter Version, A mit Relation zu nicht vorhandenem Ziel | stets `ACCESS_DENIED`, bei `HIDE` und `DENY` gleich, ohne `attribute.write` für A, ohne Wirkung | Unit, E2E | gleicher Wert gelingt ohne `attribute.read`; Eindeutigkeit, Version oder `RELATION_INVALID` vor dem Leserecht |
| L9 | (f) Q setzt A, verliert `attribute.read` für A, wiederholt; auch mit Aufzeichnung ohne diese Frage | `ACCESS_DENIED` | Unit, E2E | Wiederholung prüft allein `object.read` |
| L10 | (f) T ändert allein ein anderes Attribut; T legt ein Objekt mit A an | beides gelingt | Unit, E2E | jedes Attribut des Objekts wird gefragt statt der genannten |
| L11 | `update` mit drei Attributen und zwei entfernten Relationen, Kennungen gegen die Eingabereihenfolge; je Platz einmal keine Erlaubnis | Folge: Objekt, Attribute nach `attributeId`, Ziele nach `relationId` in der Bytefolge der Textform; Ende an der ersten Antwort ohne `ALLOW` | Unit | Eingabereihenfolge; vorzeichenbehafteter Vergleich der UUID; Fragen als Stapel gestellt |
| L12 | `FAILED` je Platz der Folge | `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED` | Unit | `FAILED` wird `ACCESS_DENIED` |
| L13 | Test-`MutationGuard`, der ein geführtes Attribut abweist; ohne und mit Leserecht, gleicher und anderer Wert | ohne: beide Male `ACCESS_DENIED`, Guard nicht gerufen; mit: der Guard entscheidet | Unit | Prüfung geführter Attribute vor dem Leserecht |
| L14 | `SEC-29` (b), Zelle S2: A allein, A mit erlaubtem Attribut, nur das erlaubte | (3) dreimal `ACCESS_DENIED` am Objekt; (4) endet für A an `attribute.read`; das erlaubte ändern alle außer (3) | E2E | Leserecht wird beim Ändern nicht gefragt |
| L15 | `SEC-29` (e), Zelle S5: Relation auf fehlendes, verborgenes, lesbares Ziel; Löschen eines referenzierten Objekts | (3) `ACCESS_DENIED` in jedem Fall; die übrigen wie bisher | E2E | Leserecht wird beim Ändern nicht gefragt |
| L16 | Wiederholung mit pseudonymisiertem Wert, Schlüssel für den Vergleich nicht nutzbar, ohne Leserecht | `PSEUDONYMIZATION_UNAVAILABLE` | Unit | Leserecht vor dem Vergleich |
| L17 | Pseudonymisiertes Attribut mit Leserecht ohne `pseudonym.query`; Eingabe eines berechneten Attributs, das der Principal nicht lesen darf | beides gelingt | Unit | `pseudonym.query` wird verlangt; abhängige Attribute werden gefragt |
| L18 | `HIDE` auf `object.read` am Objekt, an der Quelle und am entfernten Ziel, aus einem eigenen Autorisierungsschritt; der ausgelieferte endet bei `HIDE` außerhalb von `attribute.read` mit `POLICY_UNAVAILABLE` (`SPEC-382` Nr. 1 b)) | `ACCESS_DENIED` | Unit | `HIDE` gilt als Erlaubnis |
| L19 | (e) `relationTypeId`, die kein Typ deklariert: `getRelation`, `deleteRelation`, `removeRelations` mit passender und veralteter Version, durch P, Q, S und U (eigene Policy) | P, Q, S `ACCESS_DENIED`, bei P und S wie für die unbekannte `relationId`; U `SCHEMA_VALIDATION_FAILED` vor der Version; eine Typfrage mit der genannten Kennung, keine Frage `relation.delete`, ohne Wirkung | Unit, E2E | `SCHEMA_VALIDATION_FAILED` ohne Typfrage; Frage entfällt neben lesbarem O; Version vor der Relationsart; `relation.delete` wird gefragt |
| L20 | Lesung, Sperre und erneute Lesung sehen Verschiedenes: (1) Bei `update` mit `removeRelations` und `deleteRelation` entsteht die Relation dazwischen, ohne `object.read` am Objekt oder am Ziel; (2) dort zeigt sie auf ein anderes Ziel; (3) dort ist sie verschwunden; (4) bei `delete` entsteht eine ausgehende oder eingehende Relation; (5) bei `DELETE_RELATION` und `REPLACE_RELATION` des Prozesses entsteht oder verschwindet die bisherige Relation; (6) in der Wiederanwendung aus dem Archiv weicht der Typ ab oder das Löschen entfernt keine Zeile | (1) zwei Versuche, Quelle und Ziel vor der ersten Frage gesperrt, `ACCESS_DENIED` wie bei dauerhaft fehlender Relation, ohne Wirkung; (2) zwei Versuche, dann Wirkung; (3) ein Versuch, `OBJECT_NOT_FOUND` nach den Typfragen; (4) zwei Versuche, beide Enden vor der ersten Frage gesperrt; (5) `CONFLICT` ohne Wirkung; (6) der Eintrag beginnt von vorn und wirkt einmal (`SPEC-441` Nr. 2 e), `SPEC-125` g) (7)) | Unit | der Konflikt wird nicht wiederholt (`maxAttempts` 1); die erneute Lesung meldet keinen Konflikt, entfällt oder übergeht die entfernte Relation; das Löschen prüft die Sperre der neuen Enden nicht; der Prozessbefehl vergleicht die Relation nicht; die Wiederanwendung endet ohne Wirkung |
| L21 | Wiederholung jedes Befehls mit allen Leserechten, aber ohne je eines seiner Rechte zum Ändern: `create` (`object.create`, `attribute.write`, `relation.create`), `update` (`object.update`, `attribute.write`, `relation.create`, `relation.delete`), `delete`, `createRelation`, `deleteRelation`; Anlage eines verwalteten Typs ohne das Recht des Moduls; `create`, `update` und `createRelation` ohne `object.read` am Ziel der angelegten Relation, auch nach dessen Löschen mit Leserecht allein am Ziel | `ACCESS_DENIED` ohne gespeichertes Ergebnis; am Ziel der Anlage `RELATION_INVALID` | Unit, `make contract-test` (`OCP-SC-14`) | je Recht: Die Wiederholung stellt die Frage nicht; die Wiederholung prüft das Ziel der Anlage nicht |

Zu L14: Ist das zweite Attribut aus S2 das Attribut B, liegt O für Principal (5) in Abteilung X. Der Fall belegt je
Principal vorab die Lesbarkeit über `get`.

**Aufbau im E2E.** Die Basiskomposition ohne Rolle reicht einer eigenen Policy eine Lesesicht ohne Objekte
(`NoPolicyData`). Die Umsetzung (1) in `SEC-132` liest S daher über eine eigene `PolicyDataSource` in der Transaktion
der gereichten Sicht, also im Lesestand des Aufrufs. Die Fragenfolge am Mandantenmodell zeichnet im E2E nichts auf; sie
prüfen die Unit-Fälle am Kern.

### Matrix: Vertrag und Anleitung

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | `POL-CT-26` gegen Double, ausgelieferte Policy, feste Zuteilung und `BeispielPolicy` | ohne `explicit` `ALLOW` oder `HIDE`, mit `explicit` `HIDE` | Unit, `make contract-test` | antwortet ohne Festlegung `DENY`; erlaubt mit `explicit` |
| V2 | `OCP-SC-05`: `removeRelations` mit verborgenem Ziel, auch neben ungültiger Anlage | `ACCESS_DENIED` | Unit, `make contract-test` | Entfernen antwortet `RELATION_INVALID` |
| V3 | `OCP-SC-09`: `deleteRelation` mit verborgenem Ziel, unbekannte Relation mit einem und mit beiden Typrechten; nicht deklarierte Relationsart ohne und mit Recht an der genannten Kennung | `ACCESS_DENIED`; `ACCESS_DENIED`; `OBJECT_NOT_FOUND`; `ACCESS_DENIED`; `SCHEMA_VALIDATION_FAILED` | Unit, `make contract-test` | Entfernen antwortet `RELATION_INVALID`; allein der Quelltyp zählt |
| V4 | `OCP-SC-11`: alle Rechte außer `object.read`, alle außer `attribute.read` | vier Operationen bzw. das Setzen `ACCESS_DENIED`; `create` gelingt | Unit, `make contract-test` | je Operation: die Frage fehlt |
| V5 | `OQP-SC-05` und `OCP-SC-14`: `getRelation` mit einem Typrecht; Wiederholung nach Entzug des Leserechts | `ACCESS_DENIED` | Unit, `make contract-test` | allein der Quelltyp zählt; Wiederholung ohne Frage |
| V6 | Verletzungen am Double zu V1 bis V5 und V10 bis V12 | jede bricht genau die zugeordneten Fälle | Unit | Zuordnung nennt einen Fall zu viel oder zu wenig |
| V7 | Anleitung für eigene Policy und Adapter | nennt: Fragen je Attribut, Antwort ohne Festlegung, Folge von `DENY`, Muster der `BeispielPolicy` | Review; `make docs-check-host` | Textlesung, keine Mutation |
| V8 | Anleitung für Betreiber | nennt: Dienste brauchen das Leserecht am Objekt, an geänderten Attributen und am entfernten Ziel; Katalogfelder tragen keine vertraulichen Angaben; eine Änderung an Rechten und ein Übergang des Mandanten warten auf laufende lesende Aufrufe, und solange sie warten, warten auch alle später beginnenden Aufrufe des Mandanten; deshalb Seiten begrenzen und eigene Policies schnell antworten lassen | Review; `make docs-check-host` | Textlesung, keine Mutation |
| V9 | Sensor-Beschreibung [`skalierungsmessung.md`](../../../../harness/sensors/skalierungsmessung.md), neuer Abschnitt „Leistungsziele und Attributfragen“ | nennt: keine Attributfrage im Messfenster der Neuberechnung; die Leistungsmessung nach `SPEC-203` Nr. 1 gehört zu dieser Beschreibung, ihr Bau steht aus; ihr Bericht nennt Zahl der Attributfragen und Dauer der Entscheidungen; ein ihretwegen verfehlter Zielwert löst die Neubewertung von [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) aus | Review; `make docs-check-host` | Textlesung, keine Mutation |

| V10 | `OCP-SC-12`: `create` und `createRelation` mit nicht deklarierter Relationsart, auch mit jedem deklarierten Recht | `ACCESS_DENIED` statt `SCHEMA_VALIDATION_FAILED` (`SPEC-382` Nr. 1 h)), ohne Wirkung; die übrigen Teilfälle unverändert | Unit, `make contract-test` | Double bzw. Fixture erlaubt `relation.create` ohne Deklaration |
| V11 | `OQP-SC-01`: `get` mit `HIDE` und mit `DENY` für ein Attribut | Attribut fehlt, die übrigen stehen; `ACCESS_DENIED` | Unit, `make contract-test` | `get` fragt `attribute.read` nicht; `HIDE` weist den Abruf ab |
| V12 | `OCP-SC-11`: alle Rechte außer `attribute.write` für ein Attribut; `update` und `create`, je mit und ohne dieses Attribut | mit ihm `ACCESS_DENIED` ohne Wirkung, ohne es Erfolg | Unit, `make contract-test` | `attribute.write` entfällt je Operation |

**Verträglichkeit des Testkits.** Eine fremde Umsetzung des Policy-Ports oder der Objektports, die das Testkit bisher
bestand, kann an V1 bis V5 und V10 bis V12 scheitern. Das ist die Absicht. Die neuen Felder in `ObjectRights` haben eine
Voreinstellung; Quelltext bleibt gültig, übersetzte Verbraucher müssen neu übersetzt werden. `verbraucher/`
belegt den Weg.

### Falltabelle

| Fall | Träger |
|---|---|
| `SEC-130`, `SEC-131`, `SEC-132`, `POL-CT-26`, `OCP-SC-05`, `OCP-SC-09`, `OCP-SC-11`, `OCP-SC-12`, `OQP-SC-05`, `OQP-SC-01` mit V11 | dieser Slice, Basiskomposition; weitere Komposition [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SEC-29` (b), (e); `SEC-79` | dieser Slice (L14, L15; P9) |
| `SEC-103` | ohne Änderung in diesem Slice: `KontoEigentumTest` führt keinen Principal; Fall (a) in den Kompositionen führt die [Roadmap](../in-progress/roadmap.md) bei `wave-007-kompositionen` |
| `SEC-43` | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), Teilfälle zu Sperren [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) |
| `SEC-44`, `BES-E2E-011`, `BES-E2E-013` | [slice-761](../open/slice-761-bestandsaufnahme-im-e2e-belegen.md) |
| `E2E-055` | [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md), Zelle B2 |
| `GOV-E2E-022` | [slice-758](../open/slice-758-personenregeln-ueber-alle-handlungen-im-e2e-belegen.md), S5 |
| `GOV-E2E-051` | [slice-757](../open/slice-757-funktionstrennung-rezertifizierung-und-berichte-im-e2e-belegen.md), S9 |
| `QUE-E2E-009`, `QUE-E2E-022` | [slice-760](../open/slice-760-freigabe-und-schutz-der-quellen-im-e2e-belegen.md), S9 und S10; Rangfolge am Kern L13 |
| `POL-E2E-010` | [slice-710](../open/slice-710-policy-und-provisionierung-im-e2e-belegen.md), E7 |
| `POL-E2E-031` | [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) |
| `SPEC-403` Nr. 2; `SPEC-994` Nr. 4 | [slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md); [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) |

### Satztabelle

| Satz | Ausgang |
|---|---|
| Liefer-Punkt Attributfragen: je Umsetzung an drei Eingängen; kein Schalter | P1 bis P11; Unit und E2E |
| `SPEC-382` Nr. 10 a); b); c); d) | Z1 bis Z5; (1) Z5, (3) Z7, (5) Z10, Sperren Z6; Grenze, keine Zusage; Z8, Z9 |
| `SPEC-382` Nr. 10 b) (2) Vorrang; (4) `CONFLICT` und Übergang des Mandanten | Ausnahme: trägt der Speicher, vorhandene Fälle `PERS-CT-02` (`CounterStoreContract`), `PERS-CT-11` (`TenantRegistryContract`) und `ISO-07` (`TenantRegistryContract`, `UnitOfWorkContract`) |
| `SPEC-441` Nr. 2 b), Satz zum verschachtelten Aufruf | Z10 |
| `SPEC-385` Nr. 10, `SPEC-386` Nr. 6, `SPEC-300` Nr. 3 e), je Satz zum lesenden Aufruf | Z1 bis Z6 |
| `SPEC-440` Nr. 4 a), `SPEC-238` Nr. 3 c), `SPEC-456` Nr. 1, je Satz zum Lesestand | Z1, Z4; Z2; Z3 |
| Liefer-Punkt Leserecht: Folge, Wiederholung, nicht vorhandene Kennungen | L1 bis L21; Unit und E2E |
| Liefer-Punkt Vertrag: Fälle an Double und Kern; Anleitungen | V1 bis V8, V10 bis V12 |
| Re-Evaluierungs-Trigger von [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) zur Leistung; `SPEC-203` Nr. 1 | V9; Ausnahme für die Messung: [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) |
| [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o), Happy Path und „Negative (Ändern ohne Leserecht)“ | L1 bis L10 |
| `SPEC-382` Nr. 9 a) Lesen je Eingang | P1, P5, P6, P9; Vorschau nach `SPEC-994` und Berichte: Ausnahme, Träger in der Falltabelle |
| Nr. 9 b) Schreiben; c) gleich ob geschützt; d) Antwort der Umsetzung | P2 bis P4, P7; P1, P10; V1, P11 |
| Nr. 9 e) Berichte; f) ohne Fragen | Ausnahme: slice-757; L6, Bestellkatalog nicht gebaut |
| `SPEC-383` Nr. 3 Ziel beim Anlegen und Entfernen | L2, L7, V2, V3 |
| Nr. 4 a) Folge, erste Antwort, Rang vor jeder Aussage, `FAILED` | L1, L2, L8, L11, L12, L18 |
| Nr. 4 b) nicht vorhanden; (1) bis (3) nicht deklarierte Relationsart | L1 bis L3, L7, V3; L19, V3. `createRelation` mit nicht vorhandener Quelle und nicht vorhandenem Ziel: `ObjectReadRightsBeforeChangeTest` „ohne Leserecht am Objekt …“, `OCP-SC-08`; `listRelations`: dort „eine Liste nach einem nicht vorhandenen Ende …“ |
| Nr. 4 c) Wiederholung | L4, L9, L16, V5 |
| Nr. 4 d) Attribute mit (1), (2), (3) | P2, P3, L8, L13; L17; `UNIQUENESS_VIOLATED` mit Leserecht: `ObjectReadRightsBeforeChangeTest` „ohne Leserecht am Attribut …“ |
| Nr. 4 d), `attribute.write` mit `explicit` an den Merkmalen nach `SPEC-365` Nr. 4 | Ausnahme: Der Kern kennt diese Merkmale erst mit den Quellen; [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), F-4 |
| Nr. 4 e) nicht betroffen | L6, L10, P4 |
| `SPEC-385` Nr. 7 b), d) | P10; P7, L11 |
| `SPEC-440` Nr. 4 a), e); Nr. 5 e), f) | P1; L7, L19, V5; L1, L11; L19 |
| `SPEC-441` Nr. 2 e), Wiederholung bei `CONFLICT` nach erneuter Lesung | L20 |
| `SPEC-443` Nr. 4 | Leserechte L4, L9; Rechte zum Ändern und Ziel einer angelegten Relation L21 |
| `SPEC-456` Nr. 6 a) | P5, P9 |
| `SPEC-387` Nr. 3 | Ausnahme: beschreibt die Antwort der Berechtigungsabfrage; geprüft: `PQP-SC` führt die Bedingungen nach Nr. 3 als nicht sichtbar, kein Fall widerspricht dem Satz |
| Fitness Function [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md): `POL-CT-26` | V1, V6; `make contract-test` |
| ebenda `SEC-130` | P1 bis P8; `make test`, `make e2e-embedded` |
| ebenda `GOV-E2E-051` | Ausnahme: Berichte nicht gebaut; slice-757, S9, `make e2e-embedded` |
| ebenda `SEC-79` | P9; `make test`, `make e2e-embedded` |
| Fitness Function [ADR-0244](../../adr/0244-leserecht-vor-dem-aendern.md): `SEC-131` | L1 bis L10, L19, je genannte Mutation eine Zelle; `make test`, `make e2e-embedded` |
| ebenda `SEC-130` | P2, P4, P7; `make test`, `make e2e-embedded` |
| ebenda `SEC-29` (b), (e) | L14, L15; `make e2e-embedded` |
| ebenda `QUE-E2E-009` | Ausnahme: Quellen nicht gebaut; slice-760, S9, `make e2e-embedded`; Rangfolge vorab L13 |
| ebenda `OCP-SC-05`, `OCP-SC-09`; `OCP-SC-11` | V2, V3; V4; `make contract-test` |
| Konsequenzen beider ADRs: Bruch für eigene Umsetzungen und Dienste, Katalogfelder | V7, V8 |

### Bestand zu P10

`ModelDecisionTest` in `blf-policy` belegt P10: „explicit schuetzt ein Attribut beim Lesen“, „beim Lesen gilt onDenied
des Eintrags und ohne Eintrag HIDE“, „Verbot neben benannter Erlaubnis ergibt onDenied des Eintrags“, „geschuetztes
Attribut verlangt beim Schreiben eine benannte Erlaubnis“, „nicht geschuetztes Attribut folgt dem Objekt bis auf ein
Verbot“.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ObjectAttributeChecksTest` „get ohne Attributpruefung fragt kein Attribut und laesst nichts weg“ | Gegenstand entfällt: [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) | — |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`), alle fünf:

- [slice-798](../done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) und
  [slice-567](../done/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) liegen auf `main` in
  `done/`. slice-798 schließt nach dem Text ab, der auf `main` gilt.
- Der Zweig `attributrechte-entwurf` enthält `main` am Stand `2e93d0a59` mit slice-567 und slice-821 sowie slice-798 am
  Stand `8659cfc31` (Merge `108b6ae4d`). Abgleich vom 2026-12-31: slice-568 ändert Code allein in
  `RecalculationUnknownRejectionTest`, slice-642 in `ActiveCalculationInputs`, slice-776 in `TenantAllowlist` und
  `ActivityExecutionContext`, slice-791 in `DefaultCommandLedger` und `AuditIssuerKeyRecord`. Keiner ändert eine Datei
  aus §3. slice-567 hat beide Kompositionen, das Double der Objektbefehle, seine Verletzungen und den Sollstand des
  Prozessnachweises geändert; der Bau setzt darauf auf. Die Kennungen 820, 0243 und 0244 sind dort nicht vergeben.
- Die Koordination hat die Pfade in `blf-engine` an diesen Slice übergeben (Reihenfolge unten).
- Ein Planreview hat §2 und §3 geprüft.
- Erfüllt: Der Nutzer hat am 2026-12-31 `SPEC-382` Nr. 10, die darauf verweisenden Sätze, `SPEC-441` Nr. 2 b),
  `SPEC-383` Nr. 4 b), `SPEC-203` Nr. 1 und `SEC-132` angenommen. Die
  Nachschau dazu liegt vor (Report `2026-12-31-slice-820-plan-review-r2`), ihre Befunde sind eingearbeitet.

**Reihenfolge, vom Nutzer am 2026-12-31 entschieden:** slice-567, slice-798, dieser Slice, dann slice-791, slice-776,
slice-568 und slice-642. Betroffen sind slice-791, slice-776, slice-568 und slice-642;
slice-642 wartet nach seinem Plan auf die drei übrigen. Dieser Slice geht vor Teil B von
[slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md). Teil A dort ändert
allein eine Testklasse zur Neuberechnung und Sensorangaben. Teil B wartet ohnehin auf
[slice-791](../done/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) und
[slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md). Die Fragefolge und ihre Codes
ändert allein dieser Slice; slice-568 prüft `RightsChangeGuard`, `ObjectWriter` und die Folge von Ereignis und
Teilnehmer danach. Gemeinsam sind `ObjectComponent.kt` (`createRelation`, `deleteRelation`), Tests des Kerns und
Sensorangaben; `ObjectProcessRelationCommands.kt` prüft dieser Slice nur. Bei der Übergabe übernimmt slice-568:

- den Stand von `ObjectComponent.kt` und `ObjectRelationWriter.kt`; `RE-1` ordnet dort allein Ereignisse und Teilnehmer,
- `object.read` und `attribute.read` für die Principals seiner Fälle über den Objektport (`RC-1`, `BE-1`, `SV-3`,
  `SV-4`, `RE-1`), sonst enden sie vor der gemeinten Prüfung mit `ACCESS_DENIED`,
- den Rang des Leserechts vor `ATTRIBUTE_SOURCE_MANAGED`, falls `MG-1` über den Port läuft; am Wächter selbst ändert
  sich nichts,
- keine Leserechtsfrage auf den Wegen eines Prozesses (L6).

Die Teile B von slice-791 (`AttributeSelection.kt`, `ObjectComponent.kt`, `RuleRuntime.kt`) und slice-776
(`ObjectComponent.kt`) ändern ebenfalls Dateien dieses Slice und laufen nicht gleichzeitig mit ihm. Dieser
Slice geht voran, weil er eine Lücke im veröffentlichten Stand schließt.

**Ort des Anspruchs.** Üblich steht der Übergang nach `in-progress/` vor der Arbeit auf `main`. Für diesen Slice steht
er allein auf dem Zweig: Texte und Code sollen zusammen veröffentlicht werden, und das Repo ist öffentlich. Bis dahin
bleibt der Zweig lokal; auch Roadmap und Wellenplan auf `main` nennen den Slice nicht. Den Anspruch macht die
Koordination den laufenden Slices bekannt. Mit dem gemeinsamen Push endet die Abweichung. Das hat die Koordination am
2026-12-31 entschieden und dem Nutzer genannt; es folgt aus dessen Festlegung, die Texte erst mit der Korrektur zu
pushen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Reviewer hält im Report fest, dass der
  Diff nicht mehr in einem Review lesbar ist. Geteilt wird dann auf demselben lokalen Zweig, mit gemeinsamem Push.
- `in-progress` → `open` (blockiert): Die Spezifikation trägt eine Zelle aus §3 nicht, oder die Messung zeigt den
  Befund aus §3. Der Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, Review und Verifikation liegen vor, und `make gates` sowie alle E2E-Targets sind auf dem
Stand grün, der nach `main` geht. Texte und Code liegen mit einem Push auf `main`, und die Closure-Notiz nennt den
Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bis slice-513 die Leistungsmessung baut, kann der Re-Evaluierungs-Trigger von
  [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) zur Leistung nicht eintreten; seine übrigen Auslöser
  können es. Die einmalige Messung aus §3 überbrückt das, ohne die Zielwerte zu belegen — **Ausgang:** weiter offen,
  Träger [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md): Seine DoD verlangt Zahl und
  Dauer der Attributfragen im Bericht, und `PERF-GATE-03` ist ohne sie rot.
- Nach der Reihenfolge in §4 ruhen währenddessen die Teile B von slice-791, slice-776 und slice-568. Deren Pläne auf
  `main` nennen ihn nicht, weil der Zweig lokal bleibt; die Koordination hält die Reihenfolge — **Ausgang:** entfallen.
  slice-791 ist abgeschlossen und übernommen. Die Pläne von slice-776, slice-568 und slice-642 nennen jetzt diesen Slice
  und was ihr Teil B daraus übernimmt.
- Einzeln gestellte Leserechte erhöhen Lesesichten und Anweisungen je Aufruf. Die Messung aus §3 zeigt den Aufschlag —
  **Ausgang:** eingetreten und gemessen (§7). Die Zahl der Fragen folgt der Spezifikation, jede weitere kostet beim
  Modell fünf Anweisungen wie auf `main`. Den Aufwand unter Last misst slice-513.
- `update` mit 50 Attributen stellt beim Modell 102 einzelne Fragen mit 53 statt 2 Lesesichten; der Median steigt von
  203 auf 473 ms, das 95. Perzentil von 294 auf 703 ms (§7). So lange bleiben der Rechtezähler geteilt und die
  Objektzeile gesperrt. Einen Zielwert dafür gibt es nicht; der Aufruf mit vielen Attributen und seine Sperrdauer sind
  ein Punkt für die Leistungsmessung, die slice-513 baut — **Ausgang:** weiter offen, Träger slice-513. Seine DoD
  verlangt jetzt auch `update` mit 50 Attributen samt Sperrdauer.
- Mit eigener Policy halten künftig auch `get`, `list`, `getRelation` und `listRelations` den Rechtezähler geteilt;
  Gleichheitsauswahl und Laufzeit tun es schon heute, beim Mandantenmodell alle. Eine Transaktion, die ihn erhöht oder
  ausschließlich sperrt, wartet auf laufende Leser. Solange sie wartet, warten auch alle später beginnenden lesenden und
  ändernden Aufrufe des Mandanten; wie lange, bestimmt der längste laufende Leser. Dafür entfällt in `get` die Sperre
  der Objektzeile. Den Betreiber weist V8 darauf hin — **Ausgang:** eingetreten, wie `SPEC-382` Nr. 10 es festlegt. Die
  Anleitung nennt die Folge und was sie begrenzt (`docs/user/komposition.md`, „Lange lesende Aufrufe begrenzen“); die
  Sperrdauer misst slice-513.
- Bestandsfälle ändern Objekte ohne Leserecht. Wer dort pauschal Rechte vergibt, kann einen Negativfall entwerten, etwa
  in der Rückführung (`ProtectedValuesFixture`). Der Reviewer liest je geändertem Negativfall, ob er weiter an der
  gemeinten Prüfung endet — **Ausgang:** entfallen. Das Review hat die geänderten Bestandsfälle im Diff gelesen und
  weder einen entwerteten Negativfall noch eine pauschale Vergabe gefunden.
- Mehrere Prüfungen antworten mit `ACCESS_DENIED`. Ohne die Aufzeichnung der Fragen bliebe ein Fall grün, wenn die
  gemeinte fehlt; L1 bis L10 prüfen deshalb auch die gestellten Fragen — **Ausgang:** entfallen. Die Fälle vergleichen
  die Fragen, am Mandantenmodell die Unit-Fälle am Kern. Die Mutationen, die eine Frage weglassen oder verschieben, sind
  rot.
- Der Zweig bleibt lange lokal. `main` kann dieselben Dateien ändern, und Slice-, ADR- oder Lastenheft-Stände können
  doppelt vergeben werden. Vor jeder Übernahme von `main` prüft der Implementer die Kennungen 820, 0243 und 0244 und den
  Stand des Lastenhefts — **Ausgang:** entfallen. `main` ist bis `aaadba6f9` übernommen und steht bei der Closure noch
  dort; 820, 0243, 0244 und Lastenheft 0.138.0 sind auf `main` nicht vergeben.
- Die Hinweise zur Version, die [ADR-0243](../../adr/0243-attributfragen-an-jede-policy.md) verlangt: Solange es weder
  Release noch Changelog gibt, stehen sie in den Anleitungen (V7, V8). Das hat die Koordination am 2026-12-31
  entschieden und dem Nutzer genannt — **Ausgang:** entfallen; der Ort steht fest.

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

### Messung

Gemessen am 2026-12-31 mit einem Wegwerfprogramm gegen PostgreSQL aus `referenzanwendung/compose.yaml`: `main` auf
`7dfc922c7`, der Zweig auf `4136434cd` vor der Übernahme von slice-791, nacheinander auf demselben Rechner ohne eigene
Läufe daneben. Je Aufruf laufen 100 Durchgänge zum Aufwärmen, danach 300 Messungen (Entfernen: 60). Jede Zelle nennt
`main` → Zweig, die Zeit als Median / 95. Perzentil in ms.

Modell der Installation; ein Zähler im Port liegt hier nicht. „In Entscheidungen“ zählt ohne
`set_config('statement_timeout', …)`: Diese Anweisung läuft nur, wenn sich die verbleibende Zeit um eine Millisekunde
geändert hat, und schwankt zwischen gleichen Aufrufen. Den Wert liefert ein eigener Zähllauf auf denselben Ständen.

| Aufruf | Attribute | Lesesichten | SQL gesamt | SQL in Entscheidungen | Zeit |
|---|---|---|---|---|---|
| `get` | 10 | 2 → 2 | 116 → 123 | 55 → 55 | 40,63 / 54,62 → 53,23 / 69,32 |
| `update`, ein Attribut | 10 | 2 → 4 | 92 → 117 | 28 → 38 | 24,83 / 35,91 → 43,96 / 52,49 |
| `update`, alle Attribute | 10 | 2 → 13 | 202 → 313 | 73 → 128 | 44,77 / 62,69 → 131,72 / 156,05 |
| zehn Relationen entfernen | 10 | 22 → 23 | 480 → 484 | 143 → 148 | 108,06 / 141,54 → 128,76 / 162,17 |
| `get` | 50 | 2 → 2 | 499 → 496 | 255 → 255 | 154,80 / 230,30 → 144,65 / 171,99 |
| `update`, ein Attribut | 50 | 2 → 4 | 92 → 112 | 28 → 38 | 29,25 / 39,60 → 24,75 / 34,49 |
| `update`, alle Attribute | 50 | 2 → 53 | 675 → 1130 | 273 → 528 | 202,65 / 294,33 → 472,73 / 703,27 |
| zehn Relationen entfernen | 50 | 22 → 23 | 479 → 475 | 143 → 148 | 118,24 / 161,29 → 98,22 / 126,90 |

Eigene Policy, die alles erlaubt:

| Aufruf | Attribute | Fragen | SQL gesamt | SQL in Entscheidungen | Zeit |
|---|---|---|---|---|---|
| `get` | 10 | 1 → 11 | 12 → 7 | 0 → 0 | 4,77 / 6,72 → 4,29 / 5,00 |
| `update`, ein Attribut | 10 | 1 → 4 | 37 → 37 | 0 → 0 | 7,78 / 11,12 → 7,81 / 10,45 |
| `update`, alle Attribute | 10 | 1 → 22 | 64 → 64 | 0 → 0 | 8,53 / 13,51 → 10,22 / 14,78 |
| zehn Relationen entfernen | 10 | 21 → 22 | 224 → 214 | 0 → 0 | 21,01 / 32,76 → 21,57 / 32,35 |
| `get` | 50 | 1 → 51 | 12 → 7 | 0 → 0 | 4,06 / 4,90 → 4,30 / 5,66 |
| `update`, ein Attribut | 50 | 1 → 4 | 37 → 37 | 0 → 0 | 6,38 / 8,60 → 8,10 / 10,94 |
| `update`, alle Attribute | 50 | 1 → 102 | 184 → 184 | 0 → 0 | 13,45 / 22,85 → 15,47 / 25,33 |
| zehn Relationen entfernen | 50 | 21 → 22 | 256 → 214 | 0 → 0 | 22,72 / 38,66 → 18,18 / 33,40 |

- **Fragen je Aufruf:** gleich der Folge aus §3 (`get` 1 + n, `update` 2 + 2m, Entfernen 2 + 2r).
- **Anweisungen je Frage:** Beim Modell kommen je weiterer Frage auf beiden Ständen fünf Anweisungen dazu. Mit den
  schwankenden `set_config` gezählt waren es bei `get` 8,7 auf `main` und 9,3 auf dem Zweig, in der Wiederholung 8,7
  und 8,9. Bei der eigenen Policy läuft keine Anweisung in einer Entscheidung.
- **Zielwert:** `get` und `update` mit einem Attribut bleiben bei 10 Attributen auf beiden Ständen unter 200 ms und
  500 ms.
- **Grenze:** Die Messung läuft ohne das Lastprofil und nicht auf dem CI-Runner; sie belegt die Zielwerte nicht.
  `update` mit allen 50 Attributen braucht beim Modell gut doppelt so lange wie auf `main`; einen Zielwert gibt es
  dafür nicht. Rechtezähler (geteilt) und Objektzeile bleiben entsprechend länger gesperrt; die Sperrdauer selbst ist
  nicht gemessen. Beides ist ein Punkt für die Leistungsmessung (§6).

### Geliefert

Objektport, Gleichheitsauswahl und Laufzeit fragen jede Umsetzung der Policy je Attribut; den Schalter gibt es nicht
mehr. Wer über die Objekt- und Relationsports ändert, löscht oder verknüpft, braucht zuerst das Leserecht, auch bei
einer Wiederholung und bei nicht vorhandenen Kennungen. Jeder lesende Aufruf entscheidet und liest auf einem Stand. Das
Testkit prüft das auch an fremden Umsetzungen, und die Anleitungen nennen, was Policies und Dienste ändern müssen.

### Abschlussläufe am 2027-01-01

Beide Targets liefen nacheinander auf `e884d06882fd84f2d211fa8be456c0e70e90984b`. Der Commit enthält die Spitze von
`main` (`aaadba6f9`). Alle drei Laufnachweise nennen ihn mit sauberem Baum und `artifactDigest`
`sha256:baa1301d1446be6bddae48e0c726d75590c5f57386aa4afc68a5d48d35a57e15`. Rechner `legion7i16` mit 20 logischen CPUs
und 32.580.616 KiB RAM. Zeiten in MEZ.

| Target | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---:|---:|---:|
| `make e2e-embedded` | 01:53:24 bis 02:10:12 | 0 | 516 | 0,149 s | 1.007,75 s |
| `make keycloak-e2e-embedded` | 02:10:12 bis 02:12:49 | 0 | 14 und 1 | 0 s | 157 s |

- **Fälle dieses Slice:** `AttributeQuestionsPostgresTest` mit 5, `ReadBeforeChangePostgresTest` mit 9,
  `ReadStandPostgresTest` mit 8 und `ObjectReadRightsPostgresTest` mit 9 Fällen. Kein Fall beider Targets ist
  fehlgeschlagen oder übersprungen.
- **Betriebsart:** Embedded startete über den Runner mit `auto --closure` und lief mit zwei Gruppen. Die Zeile `Profil`
  nennt als Grund `Freigabe`. Verfügbar waren 18.093.707.264 Bytes RAM, kein Platz war belegt.
- **`runId`:** `openiam-durchstich-3630943-6339`, `openiam-keycloak-4002409-5218`, `openiam-keycloak-4022240-574`.
- **Limits Embedded:** Gradle samt Testprozessen 3 GiB und 600 % CPU, je Gruppe PostgreSQL mit 1 GiB und 200 % und bis
  zu vier Archive mit je 256 MiB und 100 %, je Schemagenerator 384 MiB und 100 %, Steuerung 256 MiB und 100 %.
- **Limits Keycloak:** PostgreSQL 1 GiB und 200 %, Keycloak 1,5 GiB und 200 %, je Archiv 256 MiB und 100 %,
  Schemagenerator 384 MiB und 100 %. Der Scope hatte 6 GiB, abgelesen am gleichen Aufruf der ersten Folge. Das Target
  startete direkt nach Embedded, ohne Runner und ohne Warten.
- **Verbrauch:** Der Gradle-Scope von Embedded brauchte 718 s CPU-Zeit bei 3,3 s Drosselung und höchstens 1.467 MiB.
- **Zeitgleich:** Der Runner fand beim Start keinen anderen Lauf im gemeinsamen Budget. Übrige Last auf dem Rechner ist
  nicht aufgezeichnet.
- **Keine Anrechnung** nach [ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md): Der
  Vorabtest lief auf `e67bafa26`, und danach änderten sich Testquellen.

Nach diesem Commit ändern sich nur Dateien unter `docs/`. Sie fallen unter die Ausnahme nach `SPEC-542` Anm. 10 Nr. 6,
die Läufe gelten weiter.

### Weitere Belege

- **Zusätzlicher Lauf vor dem Review:** `make e2e-embedded` auf `e67bafa26`, zwei Gruppen, Exit 0 nach 1.024 s. Er
  ersetzt keinen Abschlusslauf; danach änderten sich Tests, Testkit und Stempel.
- **Erste Folge der Abschlussläufe auf `f627ce5ae`:** `make e2e-embedded` mit zwei Gruppen, Exit 0 nach 1.123,11 s, 516
  Fälle; danach `make keycloak-e2e-embedded`, Exit 0 nach rund 186 s, 14 und 1 Fall. Sie zählt nicht als Abschluss: Mit
  der Behebung von R2-1 und R2-2 änderten sich Testquellen unter `blf/`, und nach `SPEC-542` Anm. 10 Nr. 6 b) laufen
  dann alle E2E-Targets erneut.
- **Gates und Integration am 2027-01-01:** `make gates` auf `2b8c4fa73` und `make integration-test` auf `d2d7159aa`,
  fünf Einheiten, danach `make spec-abdeckung` und `make stempel-check`, je Exit 0. Matrix und Stempel stehen in
  `e884d0688`; keine Integrations- oder Generator-Einheit hat einen ungültigen Stempel. `make process-proof-check` und
  `make port-signaturen-check` laufen in `make gates`; der Sollstand unterscheidet sich allein am Konstruktor der
  Basiskomposition, der Signaturstand bleibt gleich.
- **Mutationen:** Die Mutationen aus §3 sind in Wegwerfkopien rot. Die zu P1 traf in den Nachläufen des Implementers
  keine Stelle mehr; den roten Fall belegen Review (2 Fälle) und Verifikation (M1). Nach der Verifikation liefen 14
  weitere, darunter je Recht zum Ändern eine (L21), alle rot. Die Nachschau fuhr acht; ihr Report nennt neun. Nach ihr
  liefen 19 zur erneuten Lesung und zum Ziel einer Anlage: Neun blieben vor den neuen Fällen grün, jetzt sind alle rot.
- **Prüfung:** [Planreview](../../../reviews/2026-12-31-slice-820-plan-review.md) mit
  [Nachschau](../../../reviews/2026-12-31-slice-820-plan-review-r2.md),
  [Review](../../../reviews/2027-01-01-slice-820-review.md) mit
  [Nachschau](../../../reviews/2027-01-01-slice-820-review-r2.md) und
  [Verifikation](../../../reviews/2027-01-01-slice-820-verifikation.md). F-2 bis F-5, F-7, F-8 und V-1 bis V-4 sind
  behoben, F-6 trägt slice-513. F-1 und ein nicht geprüfter Punkt liegen außerhalb des Umfangs und sind der Koordination
  gesondert übergeben. R2-1 und R2-2 der Nachschau sind mit `5366035c5` und `2b8c4fa73` behoben, als ganze Klasse; eine
  zweite Nachschau gab es nicht.
- **Grenze:** Die Fälle zur erneuten Lesung (L20) stellen die Lage im Unit-Fall her. Echte Nebenläufigkeit an PostgreSQL
  ist dafür nicht neu belegt. Die Prüfung nach der Sperre steht im Hauptcode wie vor dem Slice.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Das Planreview klärte Lesestand und Sperren vor dem Bau. Review und Verifikation fanden am
  Hauptcode nichts zu ändern, allein Fälle, Double, Anleitung und Plan.
- **Was ging anders als geplant:**
  - Der Lesestand je Aufruf kam erst mit dem Planreview hinzu, samt dem Fadenvermerk für verschachtelte Aufrufe.
  - Das ausgelieferte Beispielmodell brauchte das Leserecht für `iam-admin`; der Plan nannte es erst nach dem Start.
  - „Zusage ohne roten Fall“ trat zweimal auf, im Review und in der Nachschau. Beim ersten Mal kamen Fälle allein zu den
    genannten Zeilen hinzu, erst danach zur ganzen Klasse der erneuten Lesung.
  - Die Zählweise der Messung stand zuerst nur im Ergebnis. Die Koordination hat sie bestätigt, §3 nennt sie.
- **Neuer Sensor:** `POL-CT-26`, L21 in `OCP-SC-14` und die übrigen Szenarien prüfen Attributfragen und Leserecht an
  jeder Umsetzung, liegt in `harness/sensors/contract-test.md`. `SEC-130` bis `SEC-132` laufen in `make e2e-embedded`,
  liegt in `harness/sensors/durchstich.md`.
- **Gelernt:**
  - Ob der Kern ein Recht fragt, darf kein Schalter der Komposition entscheiden. Die Voreinstellung ließ die Frage weg,
    und zwei Fälle hielten genau das fest. Ein Fall mit einer eigenen Policy, die ihre Fragen aufzeichnet, zeigt es.
  - Ein Mutationslauf, dessen Muster nichts trifft, ist kein Beleg. Er zählt erst, wenn die Mutation den Code geändert
    hat und der gemeinte Fall rot ist.
  - Wer eine Folge von Rechtefragen neu zusammenstellt, braucht je Recht einen Fall, auch bei der Wiederholung. Die
    Aufmerksamkeit galt dem neuen Leserecht; die bestehenden Rechte zum Ändern hielt danach kein Fall.
  - Ein Befund „Zusage ohne roten Fall“ gilt der Klasse, nicht der Zeile. Zu beheben ist er mit einer Liste aller
    Stellen gleicher Art und je einer Mutation; sonst kehrt er in der Nachschau wieder.

### Register und Folgen

- **Neu:** `BEO-ALL/schalter-der-komposition-entscheidet-ueber-die-rechtefrage` und
  `BEO-ALL/mutationslauf-ohne-treffer-zaehlt-nicht-als-beleg`.
- **Wieder aufgetreten:** `BEO-ALL/tragende-stelle-ohne-fall` (V-1, F-2, F-3, R2-2),
  `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (R2-1), `BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle`
  (V-1), `BEO-ALL/plan-tabelle-neben-dem-code` (V-2, V-3, F-8), `BEO-ALL/dod-messung-auf-anderem-weg-erhoben` (F-4,
  V-4), `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-5) und
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.
- **Ohne neuen Beleg:** F-7 war eine ungenaue Planzeile. Die in §8 gesichteten Beobachtungen traten nicht auf.
- **Folge-Slices:** keine neuen. [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) misst
  Attributfragen und Sperrdauer,
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) fährt die Security-Fälle in
  der weiteren Komposition.
- **Wartende Pläne:** slice-776, slice-568 und slice-642 nennen in §4, was ihr Teil B übernimmt.
- **Risiken aus §6:** zwei eingetreten und beschrieben, zwei weiter offen mit Träger slice-513, fünf entfallen.
- **Paarungen:** Die Zielorte tragen `seit slice-820`, die Träger liegen in `open/`, die Kennungen haben ihren Beleg im
  Register. Das Kästchen in §2 setzt die Closure der Welle.
- **Übernahme:** gemeinsam mit Lastenheft, Spezifikation, ADRs und Reports, ohne Rebase und ohne Squash, damit die
  genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Kern, Testkit,
Referenzanwendung und Anleitungen darin.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2026-12-31 durchgegangen.
Treffer in `*`, Zähler aus den Belegen: `BEO-ALL/verborgener-wert-bestimmt-die-antwort` (1×; L1, L8, P9),
`BEO-ALL/eingabepruefung-vor-berechtigung` (2×; L1, L7, L8),
`BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (1×; §6),
`BEO-ALL/neuer-e2e-fall-vor-dem-vollen-lauf-nur-uebersetzt` (1×; zusätzlicher Lauf in §2). Die schon verkörperten
Regeln zu `BEO-ALL/messung-unter-fremdlast` (8×) und `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (9×) gelten für die
Messung und V1 bis V6.

Alle berührten Sub-Areas GF.
