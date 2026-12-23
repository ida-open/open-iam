# Slice slice-317: Pseudonymisierte Objektwerte produktiv schreiben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).
· Träger der Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy und
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** SPEC-235 · SPEC-236 · SPEC-237 · SPEC-240 · SPEC-241 · SPEC-386 · SPEC-388 · SPEC-440 ·
SPEC-500.

**Verantwortlich:** Codex (Implementer), Zweig slice-317.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der gemeinsame Objekt-Writer setzt, ersetzt und entfernt registrierte pseudonymisierte Werte.
Objektversion, gespeicherte Formen und Tresorbestand bleiben bei Wiederholung und Rollback konsistent.

**Abgrenzung**

- [Slice 314](../done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md) trägt den
  lesenden Vergleich am geführten Wert. Dieser Slice trägt die reguläre Mutation eines schreibbaren Werts.
- Schlüsselabgleich und Laufsteuerung bleiben in
  [Slice 280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md).
  Die Wiederverwendung des bestehenden Lösch-Cleanup führt den versionsbezogenen Freigabepfad fort.
- Der Weg der Objektbefehle eines Prozesses (`CREATE_OBJECT`, `UPDATE_OBJECT`) gehört dazu, übernommen aus
  [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) §1; Fall und Nutzerdoku nennt der
  erste Liefer-Punkt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der produktive Writer pseudonymisiert die registrierten Formen in der UnitOfWork der Mutation und
      verwendet für `DETERMINISTIC` die passenden Gleichheitsformen. `TOKENIZED` bindet die vorgesehene
      Siegelzeile, Tresoroperationen und Objektversion. Zugriffs- und Fehlerpfade nutzen die vorhandene Prüfreihenfolge.
      Endet die Erstbindung der Siegelzeile mit `CONFLICT` (`SPEC-236` Nr. 7 b)), wiederholt der Writer die Mutation
      genau einmal und endet bei erneutem Scheitern mit `PSEUDONYMIZATION_UNAVAILABLE` (`SPEC-237` Nr. 4), mit Fall
      (aus
      [slice-409](../done/wave-011-testabdeckung/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md)).
      Der Writer pseudonymisiert vor der Prüfung auf eigene Vorteile und legt die Gleichheitsformen jedes gesetzten
      `DETERMINISTIC`-Werts in `afterEqualityForms` der vorgesehenen Änderung (`SPEC-235` Nr. 4, `SPEC-388` Nr. 1 b)).
      Pflichtfall über den Objektport: Eine Änderung eines Werts auf den Klartext, mit dem eine Bedingung `eq` die
      eigene Identität begünstigt, die neue Form unter einem anderen Schlüssel als die gespeicherten, ergibt
      `OWN_ADVANTAGE_REJECTED`; dieselbe Änderung zu Gunsten einer anderen Person gelingt (`SEC-530` (b), aus
      [slice-556](../done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md)).
      Übernommen aus [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) (Weg eines
      Prozessbefehls): `CREATE_OBJECT` und `UPDATE_OBJECT` mit einem neuen Wert eines pseudonymisierten Attributs
      schreiben über denselben Writer und wirken (`SPEC-401` Nr. 1 e) (2)). Der Fall „ein pseudonymisiertes Attribut
      ist nie NO_EFFECT“ in `ObjectProcessObjectCommandsTest`, der für einen neuen Wert heute
      `PSEUDONYMIZATION_UNAVAILABLE` ohne Ereignis erwartet, prüft danach die Wirkung, je mit `CREATE_OBJECT` und
      `UPDATE_OBJECT`; der Satz in
      [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) „Einen neuen
      Wert eines pseudonymisierten Attributs, auch beim Anlegen, schreibt ein Befehl noch nicht“ fällt im selben
      Commit. Heute scheitert ein solcher Wert erst in `apply`, nachdem die Standwahl N gewählt hat (Review F-7 von
      slice-528). Ein Fall der Standwahl mit `UPDATE_OBJECT`, dessen N einen neuen pseudonymisierten Wert setzt,
      prüft gegen `SPEC-401` Nr. 3 b) (die Vorbereitung prüft die eigenen Vorteile und schreibt nichts) und Nr. 4 d),
      dass `prepare` keinen Tresorzustand hinterlässt, und hält fest, in welchem Schritt
      `PSEUDONYMIZATION_UNAVAILABLE` entsteht; legt die Stelle das nicht fest, nennt §3 die Lesart mit Frage an den
      Architect.
- [ ] PostgreSQL prüft Anlage, Ersatz und Entfernen, reguläre Wiederfassung desselben ungeführten Werts
      und `commandId`-Replay. Version, Historie, Tresorreferenz und Audit/Outbox folgen der gespeicherten
      Wirkung. Das Abbrechen einer Mutation hinterlässt weder eine Form noch eine Tresorreferenz.
- [ ] Die Freigabe und das Entfernen alter Formen erfolgen im vorgesehenen Objekt- und Historienzyklus.
      Jede gespeicherte T1-Version zählt ihre Referenz. Eine neue Version mit unverändertem Token fügt
      ihre Referenz ohne Schlüsselzugriff hinzu. Der Pflichtfall PSEUDO-E2E-011 verwendet den produktiven Writer.
      Ausgabe, Audit, Ereignisse und Diagnose führen keine Klartextwerte.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy und
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative tragen
      je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security`: `PseudonymEqualityForms.kt`, `PseudonymSealBinding.kt`, `RecordPseudonymKeyStore.kt`; `PseudonymVault` und vorhandene PG-/Unit-Vertragsträger | update / ergänzen | Gemeinsame gespeicherte Pseudonym-/Gleichheitsformbildung, Schlüssel-/Siegelbindung und versionsbezogene Tresorwirkung. |
| `blf-engine`: `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectProcessObjectCommands.kt`, `ObjectMutationRights.kt`, `MutationReadView.kt`, `ObjectDeletionCleanup.kt` | update / Abgleich | Reguläre geplante Schreibform, Gleichheitsformen und vorgelagerte fachliche Eindeutigkeit einschließlich der tatsächlichen Prozessobjektbefehle; bestehender 061-Schreibmengen-/Herkunfts-, 545-Positions- und 315-/566-Wirkvertrag. |
| `referenzanwendung`: `Basiskomposition.kt`, reguläre Produkt-/PostgreSQL-Fälle; `EngineObjectWriterTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ObjectDeletionCleanupTest.kt`, `PseudonymEqualityFormsTest.kt`, `ObjectPseudonymScenarios.kt`, `ObjectPseudonymFailureScenarios.kt` | update / ergänzen | Gebundene schreibbare Pseudonyme, das tatsächlich gespeicherte Form-/Versions-/Tresorergebnis bei regulärer Anlage, Ersatz, Entfernung, Wiederholung und Rollback; 545-/566-Positions-/Herkunftsbelege erhalten. |
| `EngineObjectWriterTest.kt`, `RegistryObjectPortDurchstichTest.kt`, `PostgresRegisteredObjectStoreTest.kt` und der reguläre Produkt-Durchstich für geschützte Werte | update / ergänzen | Fachliche Eindeutigkeitsprüfung am gemeinsamen geplanten Speicherstand nach Bildung der geltenden Formen und Datenbankgrenze nach SPEC-253 Nr. 6; regulärer Objekt- und Prozessschreibpfad. |
| `PseudonymKeyStoreDurchstichTest.kt`, `PostgresPseudonymVaultDurchstichTest.kt`, `SourcePseudonymEqualityDurchstichTest.kt`, regulärer Produkt-Durchstich | update / ergänzen | Echter Schlüssel-/Tresorbestand, regulär geschriebene Objektversion, Wiederholung, Transaktion, Wertschutz und Erhalt des bisherigen geführten Bestandsvergleichs. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

- **Planpräzisierung 2026-12-22 (freigegeben):** SPEC-235 Nr. 4 setzt die tatsächlich gebildeten geschützten
  Speicher-/Gleichheitsformen vor Eindeutigkeit und synchroner Validierung voraus. Slice 314 liefert den lesenden
  Bestandsvergleich, 318 den Schlüssel-/Siegelbestand. Die tatsächliche 317-Produktbindung liefert die geplante
  Speicherform und Gleichheitsformzuordnung des regulären Objekt-/Prozessschreibvorgangs. Die gemeinsame
  Writerbindung von 317 enthält bereits die fachliche Eindeutigkeitsprüfung am vorgesehenen Zustand nach
  SPEC-253 Nr. 6 und die geschuldete Datenbankgrenze. Der tatsächliche Fach- und PostgreSQL-Beleg prüft am
  regulären Objektport und am Prozessschreibweg die geschützte erlaubte Anlage und Änderung samt gültiger
  Eindeutigkeit, die geschuldete Abweisung nicht eindeutiger Werte mit Attributpfad und den gültigen erhaltenen Bestand.
  Die fachliche Prüfstufe folgt der Pseudonym-/Gleichheitsformbildung und hält die Bindung je Mandant,
  Typ und Attribut, den Vergleich aller geschuldeten Formen und die vorgesehene Behandlung fehlender Werte
  nach SPEC-253 Nr. 6. Sie erhält den geltenden Sperr- und Transaktionsvertrag. Der Datenbankindex hält die
  Eindeutigkeit auch bei konkurrierender Speicherung und Schlüsselwechsel (SPEC-256 Nr. 4 und 9).
  Die regulären Anwendungs- und Datenhaltungsbelege gehören zur 317-Closure.
  Der Writer-Vertragsnachweis beobachtet die vorgelagerte fachliche Prüfung am geplanten Stand; der
  PostgreSQL-Nachweis hält die reguläre fachliche Wirkung, die zugehörigen Gleichheitsformen und die
  Datenbankeindeutigkeit am festgeschriebenen Stand.
  Der spätere vollständige 302-Anschluss übernimmt die tatsächliche fachliche Prüfstufe und die gebundene
  Wert-/Formvorschau und belegt die Reihenfolge vor seiner synchronen Validierung. Die ursprünglichen
  317-Lieferwerte und Abnahmepflichten bleiben vollständig.
  Der disjunkte Startabschnitt nach §4 baut die produktive Formbildung in den reservierten Pseudonym-Bausteinen
  mit vorhandener Schlüssel-, Siegel- und Tresorbindung sowie eigenen regulären Unit-Fällen. Die vollständige
  Closure entsteht am gebundenen regulären Produktpfad.

- **Startabgleich 2026-12-22:** Die nachgeprüften Fassungen R2 und R3 sind vom Operator ausdrücklich freigegeben.
  Die abgeschlossenen Slices 314 und 318 tragen den gebundenen Schlüssel-, Siegel- und Formenbestand.
  Die Worktrees von 061 (`ab254a46c`) und 302 (`36b6c5250`) weisen in den beiden nach §4 reservierten
  Pseudonym-Haupt-/Testquellpfaden weder eigene Dateiänderungen noch neue Dateien auf. Der erste reguläre Baustein
  bildet die zusammengehörigen Speicher-/Gleichheitsformen mit vorhandener Schlüssel-, Siegel- und Tresorbindung,
  verwendet die vorhandenen Fixtures lesend und trägt eigene reguläre `blf-security`-Unit-Fälle.
  Writer, Komposition, gemeinsame Prozess-/Persistenzpfade und gemeinsame Sensoren werden erst nach Übergabe
  bearbeitet. Der komplette produktive Abnahmeweg bleibt nach §5 geschuldet; der Teilbau bleibt auf slice-317.

- **Disjunkter Bauabschnitt:** `PseudonymEqualityForms.kt` bildet aus einer gemeinsamen Lesung des aktiven
  und der lesbaren MAC-Schlüssel die Speicherform und Gleichheitsformen eines gesetzten stabilen Attributwerts
  (SPEC-235 Nr. 7, SPEC-236 Nr. 1, SPEC-237 Nr. 1 bis 3). Die bestehende Lesung der Gleichheitsformen nutzt
  dieselbe Formbildung. Ein eigener Unit-Fall beobachtet die aktive Speicherform, alle lesbaren Formen und
  die gemeinsame Schlüsselstandslesung am vorhandenen synthetischen Schlüssel-/Tresor-Aufrufträger.
  Die T1-Formbildung bindet die vorhandene Siegelzeile und bestimmt die Referenz einer neu geschriebenen Version.
  Die gemeinsame AAD-Bytefolge aus Kontext und Token steht im Pseudonympaket zur Verfügung und trägt auch die
  spätere Rückführung und Erneuerung einer Siegelung. Die regulären Aufrufprüfungen liegen im reservierten Testpaket.
  Sie beobachten Neuanlage, erneutes Schreiben, unveränderte Versionsfortführung und eine reguläre Siegelrotation.
  Gelesen wurden auch SPEC-241 Nr. 2 b) und SPEC-246. Der Tresorvertrag am gemeinsamen Writeranschluss hält den
  aktuellen Eintragsbestand von der Lesung bis zur vollständigen Ersetzung der Siegelung und Suchschlüssel am Commit
  konsistent (SPEC-236 Nr. 7 c), SPEC-241 Nr. 2 b)). Der bisherige Portvertrag gewährleistet diese Bindung über die
  getrennten Aufrufe hinweg nicht. Die konkrete Tresor-/Writerbindung und ihr regulärer Nachweis des vollständigen
  Suchschlüsselbestands und der Versionsreferenzen bei gleichzeitiger Wiedererfassung folgen der Dateiübergabe.
  Die transaktionale Wirkung und vollständigen Vertragsfälle an den vorhandenen gebundenen Memory- und
  PostgreSQL-Trägern gehören zum Writeranschluss.
- **Übernahme des gebundenen Tresorstands (freigegeben 2026-12-22):** Der nach SPEC-236 Nr. 8 j) vorgeschlagene
  Vertrag `getForUpdate` wird im gemeinsamen Port-/Writerabschnitt umgesetzt. `PseudonymVault.kt`,
  `PostgresPseudonymVault.kt` mit der vorhandenen Tresor-Schemaressource `postgresql-vault.sql`,
  `MemoryPseudonymVault.kt`, ihre tatsächlichen Aufrufer und regulären Testbindungen erhalten dieselbe
  transaktionsgebundene Eintragslesung. `find` und `get` behalten ihre Lesendenverträge. Der gebundene
  aktuelle Eintrag geht in `PseudonymWriteForms` bei der Wiederverwendung ein. Der gebundene Stand trägt die
  Wiederverwendungs-/Suchschlüsselentscheidung nach SPEC-236 Nr. 7 c) und
  SPEC-241 Nr. 2 b). Die Prozess- und Objektwriter halten die vorgesehene Sperrfolge, den Rechts-/Regelvertrag,
  vollständige Herkunft und die bereits festgelegte Standwahlvorbereitung sowie den gemeinsamen Commit von
  Objektversion, Gleichheitsformen, Referenzen, Tresor, Audit und Outbox. Der disjunkte Bauabschnitt behält
  seine Dateireservierung. Der öffentliche Port, die Adapter, der Writer und die gemeinsamen Prüffälle werden
  erst nach der bestätigten Dateiübergabe aus den laufenden Slices geändert.
- `PseudonymVaultContract` führt VLT-CT-07 in der regulären Memory-Vertragsbindung von `PseudonymContracts` und
  in `PersistenzVertragsfaelleTest` mit der eingeschränkten PostgreSQL-Anwendungsrolle aus. Die Fälle tragen
  tatsächlich nebenläufige, reguläre Transaktionen mit beobachteter Eintragsbindung bis Commit bzw. Abbruch
  und vollständiger anschließender gebundener Lesung. Sie beobachten die bereits begonnene zweite Lesung bis
  zum Transaktionsende der ersten Transaktion und ihren vollständigen Ausgang innerhalb endlicher Frist.
  Der Vertrag nutzt die vorhandene Prüfform `ContractTiming` mit `ContractClock` und ihren begrenzten Warte- und
  Abschlussfristen. Die Memory-Vertragsbindung übergibt die gemeinsame gesteuerte Zeitform an `MemoryDatabase`
  und den `PseudonymVaultSubject`, die PostgreSQL-Vertragsbindung die entsprechende Wandzeitform. Beide führen
  das neue Orakel über ihre reguläre UnitOfWork und ihre tatsächliche Tresorimplementierung aus. VLT-CT-01–06
  bleiben vollständig erhalten. Der Produkt-Durchstich prüft die festgeschriebenen geschützten Formen, Suchschlüssel,
  versionsbezogenen Referenzen, regulären Wiedererfassung und die vorhandenen Wiederholungs-/Rollback-Ausgänge.
  Für Portsignaturen, Abdeckungs- und Sensorbindung gelten `make port-signaturen-schreiben`, die betroffenen
  Beschreibungen unter `harness/sensors/`, `make contract-test`, `make integration-test-blf-persistence-postgresql`,
  `make gates` und die regulären Closure-E2Es. 280 übernimmt dieselbe gebundene Eintragslesung beim REKEY_VAULT;
  279 verwendet weiterhin den regulären Rückführungspfad und die gemeinsame intern festgelegte AAD-Bildung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Gleichheitsbindung aus Slice 314 sowie gespeicherter Schlüsselbestand
und Siegelzeile aus Slice 318 sind produktiv verwendbar. Der Architect-Startabgleich bestätigt den tatsächlich
lieferbaren disjunkten Bauabschnitt und seine Dateireservierung gegenüber den laufenden Slices. Im eigenen Zweig
und Worktree baut 317 zuerst die produktive Formbildung auf vorhandenen Schlüssel-, Siegel- und Tresorbausteinen.
Für diesen Abschnitt sind in `blf/core/blf-security/` die Paketdateien
`src/main/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/` und eigene Unit-Fälle samt lokalen synthetischen
Memory-Fixtures in `src/test/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/` reserviert. Der Startabgleich
hält den tatsächlichen Besitz, die reguläre `blf-security`-Testprüfeinheit und den verbleibenden Anschluss im Anspruch
fest. Vorhandene gemeinsame Fixtures sind lesend verwendbar.

**Anschluss des gemeinsamen Produktpfads:** Die tatsächlichen integrierten Objekt-/Relationsspeicher,
Replay-/READY- und Prozesswriter-Verträge aus slice-061, slice-315 und slice-566 liegen auf `main` vor.
Die freigegebene Urheberfolge 061 → 315 → 566 → 561 → 563 → 562 hat Vorrang an ihren tatsächlich gemeinsam
beanspruchten Writer-, Leser-, Kompositions- und Prüfdateien. Die konkrete Schreibübergabe aus den laufenden
Lieferungen und ihre regulären Erhaltbelege sind vor der Bearbeitung desselben Pfads festzuhalten. Die gemeinsamen
Writer-, Kompositions-, PostgreSQL-, Prozess- und gemeinsamen Testpfade sowie Signaturen, Strukturprüfungen,
Sensoren und Matrix folgen dieser Übergabe. Der disjunkte Bauabschnitt verbleibt bis zur vollständigen
Produktintegration und Slice-Closure im eigenen Zweig; §2 und §5 gelten vollständig.
Nach der vollständigen Closure von 317 erhält 302 dessen integrierte neue geschützte Writer- und
Gleichheitsformbindung einschließlich der bereits vollständig gebauten und regulär belegten fachlichen
Eindeutigkeitsstufe und Datenbankgrenze. 302 belegt auf diesem integrierten Stand die tatsächliche Reihenfolge
der vorgelagerten Stufe zur synchronen Validierung in seinem eigenen Writeranschluss.

**Rückführungen**

- `in-progress` → `next`: Ein erforderlicher Port für Lebenszyklus oder Transaktion braucht einen eigenen Träger.
- `in-progress` → `open`: Eine registrierte Form oder die Tresorbindung fehlt am produktiven Writer.

## 5. Closure-Trigger

Der produktive Pfad mit geschützten Schreibformen, der vorgelagerten fachlichen Eindeutigkeitsprüfung und
der Datenbankgrenze sowie sein regulärer Fach- und PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein zurückgerollter Schreibvorgang könnte eine Form oder Tresorreferenz hinterlassen. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
