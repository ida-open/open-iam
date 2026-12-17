# Slice slice-490: Positionen des Lastenhefts ohne Nachweis Trägern zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 · die Kriterien der
`LH-FA` und die `LH-QA` des [Lastenhefts](../../../../spec/lastenheft.md) unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis); die Liste ergibt der Messbefehl in §3.

**Berührte Spec-Stellen:** — (gelesen, nicht geändert).

**Verantwortlich:** Claude · Zweig `slice-490`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Position des Lastenhefts unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) bekommt genau einen Träger. Positionen sind die
Kriterien Happy, Boundary und Negative einer `LH-FA` und jede `LH-QA`; am Planstand `0fef4057d` sind es 185 (147 und
38). Die Klassen und ihre Trägerform legt
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)
Nr. 4 fest: Test, Produkt und Spec-Lücke mit einem Slice als Träger, Gate mit seinem Target, Verfahren mit der
Stelle, die die Handlung vorschreibt, und Zurückgezogen ohne Träger, mit Status. Ein Slice ist Träger erst, wenn seine
Datei die Position annimmt; fehlt einer, entsteht er per `cp` aus der Vorlage als Datei in `open/`. Target und Stelle
nennt die Tabelle mit Kennung; sie müssen bestehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Produktcode — die Träger bauen; dieser Slice ordnet nur zu (§6 der Welle).
- Keine Änderung an Lastenheft oder Spezifikation — eine Spec-Lücke bekommt einen Träger, der Wortlaut ändert sich
  erst dort, beim Lastenheft nur per Change Request.
- Keine Positionen der Spezifikation — sie tragen
  [slice-491](../done/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md) und
  [slice-492](../in-progress/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md).
- Keine Änderung der Matrix von Hand — `make spec-abdeckung` erzeugt sie; eine Position verlässt „Ohne Nachweis“
  erst mit einem getaggten Fall.
- Keine neue Welle — ein neuer Produkt-Slice bekommt eine offene Welle oder eine Zeile unter „Nächste Wellen“ der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Die Zuordnungstabelle in §3 führt je Position der Startmessung genau eine Zeile: Position, Klasse nach Nr. 4 der
      ADR, Träger als Link oder Kennung und Grund. Der Mengenvergleich der Positionsliste aus dem
      Messbefehl mit der ersten Spalte der Tabelle ist in beide Richtungen leer; §7 nennt Befehl und Ergebnis.
- [x] Jeder Slice als Träger nimmt seine Positionen an: Ein bestehender Slice nennt sie in **Bezug** oder **Berührte
      Spec-Stellen** und in seiner DoD; ein neuer Slice liegt per `cp` aus der Vorlage in `open/`, mit `Welle:` auf
      eine offene Welle oder eine Zeile unter „Nächste Wellen“.
      Ein Target (Gate) und eine vorschreibende Stelle (Verfahren) stehen mit Kennung in der Tabelle und bestehen;
      eine zurückgezogene Position nennt den Status statt eines Trägers.
- [x] Eine Position der Klasse Spec-Lücke nennt den fehlenden Satz; trägt ein Satz des Lastenhefts oder der
      Spezifikation sie schon, steht sie in einer anderen Klasse.

### Abnahme- und Closure-Pflichten

- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 (Zuordnungstabelle) | update | Position, Klasse, Träger und Grund je Position |
| `docs/plan/planning/open/slice-*.md` (bestehende Träger) | update | Position in Bezug oder Berührten Spec-Stellen und in der DoD annehmen: zehn Dateien, slice-075, slice-279, slice-280, slice-290, slice-303, slice-315, slice-317, slice-325, slice-461, slice-462 |
| `docs/plan/planning/open/` (neue Träger) | neu | Per `cp` aus der Vorlage, je fehlendem Träger eine Datei: 15 Dateien, slice-500 bis slice-514 (Grenze aus §4: mehr als 15); slice-514 ist nach der Nachschau umbenannt (eigener Move-Commit) und trägt nun Produkt |
| [Roadmap](../in-progress/roadmap.md) „Nächste Wellen“ | update, bedingt; entfällt | Die neuen Produkt-Slices tragen Positionen bis zur Zerlegung ihrer Welle; keiner ersetzt einen der wichtigsten Slices einer Zeile |
| `docs/reviews/2026-12-17-slice-490-review.md`, `docs/reviews/2026-12-17-slice-490-verifikation.md` | neu | Berichte von Review und Verifikation, abgelegt von ihren Rollen; die Befunde sind in Tabelle und Trägern umgesetzt |

**Startmessung.** Auf dem Stand von `main` nach dem letzten Merge:

```bash
make test && make spec-abdeckung
awk '/^## Ohne Nachweis/{f=1;next} /^## /{f=0} f && /^\| \[/' docs/developer/spec-abdeckung.md \
  | grep 'LH-' > build/positionen-lastenheft.txt
wc -l < build/positionen-lastenheft.txt
```

Am Planstand `0fef4057d` zählt die eingecheckte Matrix 185 Zeilen. Die Liste ist die Eingangsmenge der Tabelle;
Positionen, die bis zum Start in „Festlegungen mit Fällen“ wechseln, fallen heraus.

**Zuordnungstabelle.** Eine Zeile je Position der Startmessung, sortiert wie die Matrix. Ein Slice als Träger nimmt
seine Positionen in **Bezug** und in der DoD an; Target und Stelle bestehen. Steht im Grund ein weiterer Slice, baut er
einen Teil der Position, ist aber nicht ihr Träger.

| Position | Klasse | Träger | Grund |
|---|---|---|---|
| [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Boundary | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Grenzkardinalität, Wertebereich, Eindeutigkeit und Typerweiterung prüfen Fälle in `blf-catalog` und `blf-engine` (etwa `TypeRegistryBoundariesTest`, `TypeExtensionTest`); der Tag fehlt. |
| [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy | Produkt | [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | Registrierung, Snapshot, Validierung, Metadaten-Lesen und Typerweiterung sind gebaut (`TypeRegistryTest`, `TypeExtensionTest`); die Variante „Typerweiterung“ verlangt die Pseudonymisierung des erweiterten Feldes beim Schreiben, die erst der produktive Writer aus slice-317 leistet. |
| [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative | Test | [slice-075](../open/slice-075-test-fuer-logik-im-typmodul.md) | Typdeklaration und Typerweiterung prüfen `TypeRegistryInvalidTest` und `TypeExtensionTest`; der Fall für Logik im Typmodul fehlt und ist Gegenstand von slice-075. |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Wiederaufnahme nach Absturz und Aufbewahrungsfrist sind gebaut; Broker erst später erreichbar und Ausfall eines Knotens brauchen den Messaging-Adapter. Neuer Stand: slice-289. |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Prozessinstanz aus einem Ereignis mit Version, Status und Korrelation baut `blf-process` (`EventTriggerTest`, `ProcessKernelTest`); der Tag fehlt. |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Dauerhaftigkeit im Broker braucht den Messaging-Adapter. Veränderte Nachricht: slice-153; Inhalt der Ereignisse: slice-296. |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Lieferung und Betreiberanleitung prüft erst das Release-Gate. Gruppe eines Cloud-Ziels: slice-503; Transport und Rechtegrenze am Keycloak-Ziel sind gebaut. |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) Happy | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | Auftrag und Bestätigung am Keycloak-Ziel sind gebaut; Freischaltung und Freigabe der Abbildung haben allein den Port `TargetConfiguration`, keine Umsetzung. |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Lieferung unvollständig prüft erst das Release-Gate. Identitäten als Gruppen: slice-501, slice-502, slice-505; Zugang zum Ziel: slice-250. |
| [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Ausblenden, Restore der Kette und Mandantentrennung der Prüfung sind gebaut (`blf-security`); Archiv, Aufbewahrung und Online-Dauer brauchen das Aufbewahrungsverfahren (`AuditRetention`, slice-514), die Varianten zum gelöschten und gesperrten Mandanten die Mandantenverwaltung, die slice-510 nach slice-514 baut. |
| [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Mutation mit Berechtigung und Audit-Ereignis ist gebaut (`ChainedAuditWriterTest`, `ObjectMutationRightsTest`); der Tag fehlt. |
| [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Negative | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | Vorlegende Person gesperrt verlangt vorgelegte Änderungen an Rolle und Abbildung (slice-507), Angebot (slice-508) und Quelle (slice-510). Entscheidende Handlung: slice-161. |
| [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Boundary | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Ein v1-Verbraucher eines Ereignisses und die Form der Korrelationskennung bei der Initialisierung entstehen mit Messaging-Adapter und Komposition. |
| [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Befehl mit Korrelationskennung, Identität und Version ist gebaut (`EngineObjectWriterTest`); der Tag fehlt. |
| [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Negative | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Unbekannte Vertragsversion und unzulässige Nutzlast weist `EngineObjectWriter` ab (`EngineObjectWriterTest`, `ObjectComponentSpecTest`); der Tag fehlt. |
| [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Unveränderte Vertrags- und Konformitätstests einer kompatiblen Version prüft erst die Release-Kette. |
| [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) Happy | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | Der Testaufbau ohne IAM bindet den Kern ein (`blf/testing/blf-testing/verbraucher`); die Auswertung einer Regel über den In-Process-Port `BusinessLogicRuntime` hat in `src/main` keine Umsetzung, der produktive `evaluate`-Einstieg entsteht in slice-303. |
| [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) Negative | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Gescheiterte Initialisierung prüft `KompositionsStartTest`; den Importteil hält `make architecture-check`. Der Tag fehlt. |
| [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Wiederaufnahme nach Neustart ist gebaut; Boundary (Dokumentation der Komposition) verlangt die Anwenderdokumentation des Release. |
| [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Atomare Validierung und dauerhafte Neuberechnung in der Basiskomposition sind gebaut (`RecalculationWorkerTest`, `make e2e-embedded`); der Tag fehlt. |
| [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Negative | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Fehlender Transaktionsadapter ist gebaut; gescheiterte Initialisierung mit Messaging-Adapter braucht den Messaging-Adapter. |
| [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) Boundary | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Es gibt keine weitere Komposition; die Konformitätssuite entsteht mit ihr. |
| [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) Happy | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Es gibt keine weitere Komposition; die Konformitätssuite entsteht mit ihr. |
| [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) Negative | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Es gibt keine weitere Komposition; die Konformitätssuite und ihr Release-Gate entstehen mit ihr. |
| [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) Boundary | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Entzug trotz Validierung verlangt Fristende, Widerruf und Rezertifizierung (slice-508, slice-509). Validierung am Objektpfad: slice-302. |
| [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) Happy | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | Die Vorschau der Neuberechnung ist gebaut (`RuleGraphCalculationPreviewTest`); die Simulation mit betroffenen Objekten, Regelversion, begründeter Entscheidung und Folgeaktionen über die API entsteht mit der echten Simulation in slice-303. |
| [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) Negative | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Ein Paket, dessen Validierungsregel ein berechnetes Attribut liest, weist der Katalog ab; den Adapterteil hält `make architecture-check`. Der Tag fehlt. |
| [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) Boundary | Verfahren | [SPEC-114](../../../../spec/specification.md#spec-114--security-review-prozess) | Der Security-Impact-Check ist ein Review nach dem Security-Review-Prozess mit Impact Record (`SPEC-040`). |
| [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) Happy | Verfahren | [SPEC-114](../../../../spec/specification.md#spec-114--security-review-prozess) | DFD, STRIDE-Bewertung und Freigabeentscheid entstehen im Security-Review-Prozess vor der Freigabe. |
| [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Security-Review-Gate (`SPEC-049`) hat kein Target; es entsteht mit der Release-Kette. |
| [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Boundary | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Snapshot-Bindung und Stand der Freigabeschlüssel sind gebaut (`TenantAllowlistTest`, `UebernommeneAllowlistTest`); der Tag fehlt. |
| [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Aktivierung eines unterschriebenen Pakets ist gebaut (`FreigabenachweisTest`, `FreigabeTest`); der Tag fehlt. |
| [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Negative | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Manipuliertes Paket, Unterschriften, früherer Stand und anderer Mandant weist der Katalog ab (`FreigabenachweisTest`, `RulePackageCatalogTest`); der Tag fehlt. |
| [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary | Produkt | [slice-290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) | Engine-Grenzen am Laufzeiteinstieg bindet slice-290; die TLS-Abweichung ist gebaut. |
| [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Autorisierung vor Mutation und Provisionierung ist gebaut (`ObjectMutationRightsOrderTest`); der Tag fehlt. |
| [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Negative | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Unberechtigter Principal, manipulierte Nachricht und Replay sind gebaut (`ObjectMutationRightsTest`, `OutboxMessageDigestTest`, `CommandLedgerTest`); die Variante „TLS-Abweichung“ verlangt die Prüfung von `tlsDeviations` bei der Initialisierung, die der Kern nicht ausführt. |
| [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Veröffentlichung und BOM gibt es nicht; die Consumer-Läufe entstehen mit der Release-Kette. |
| [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Veröffentlichung und BOM gibt es nicht; die Consumer-Läufe entstehen mit der Release-Kette. |
| [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Veröffentlichung und BOM gibt es nicht; die Prüfung des Release entsteht mit der Release-Kette. |
| [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Release-Gate mit Versionierungspolitik und Betriebsart gibt es nicht. |
| [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Release-Gate gibt es nicht. |
| [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Release-Gate gibt es nicht. |
| [LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die SBOM-Erzeugung gibt es nicht. |
| [LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die SBOM-Erzeugung gibt es nicht. |
| [LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die SBOM-Prüfung des Release gibt es nicht. |
| [LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Ausnahmen, Ein-Personen-Betrieb und Schwachstellenbewertung prüft ein Release-Gate, das es nicht gibt. |
| [LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Scan-, Lizenz- und Herkunftsnachweise des Release gibt es nicht. |
| [LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Provenance, Signatur, Lizenz, Genehmigung und Advisory-Daten prüft ein Release-Gate, das es nicht gibt. |
| [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) Boundary | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | Eine Überschreitung mit Ausnahme nach `SPEC-080` lässt `make solid-check` allein mit Regel-ID, Owner, Begründung und Ablaufdatum zu. |
| [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) Happy | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Vertragsfälle je Port hält `make contract-test`; die Invarianten „jeder weiteren Komposition“ verlangen die weitere Komposition, die es nicht gibt. |
| [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) Negative | Gate | `make architecture-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | Verbotene Importe im Kern (Spring, Micronaut, Kafka, NATS, JPA) meldet `make architecture-check` mit Regel und Stelle; die zweite Hälfte, ein Connector mit kundenspezifischer Berechtigungsentscheidung (`SPEC-035`), hält kein Gate, sondern das Review. |
| [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Breaking-Change-Entscheid und Versionsanhebung prüft das Release-Gate; Boundary (eigener Adapter) hält `make contract-test`. |
| [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Identische Vertragsfälle zweier Umsetzungen hält `make contract-test`; den API-Diff des Release-Kandidaten (`SPEC-081`, `make api-compatibility-check`) gibt es nicht, er entsteht mit dem Release-Gate. |
| [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Fehler- und Idempotenzsemantik prüft `make contract-test`; der ABI-Bruch eines Release braucht das Release-Gate. |
| [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Boundary | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Das Deadline-Budget des Wartens gilt je Komposition; es gibt keine weitere Komposition. Orakel: slice-463. |
| [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Happy | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Das Szenario läuft allein in der Basiskomposition; es gibt keine weitere Komposition. E2E-Szenarien: slice-456, slice-457. |
| [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Negative | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Fehlender Lauf gegen eine Komposition setzt die weitere Komposition voraus. |
| [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) Boundary | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Mandantentrennung im E2E verlangt jede Komposition. Löschlauf: slice-458. |
| [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) Happy | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Wiederanlauf des Auftrags läuft in `make keycloak-e2e-embedded` allein in der Basiskomposition. Orakel: slice-463. |
| [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) Negative | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Release-Freigabe ohne Suite einer Komposition setzt die weitere Komposition voraus. |
| [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Boundary | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Happy | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Negative | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Wiederholung, Erstübernahme, Leaver, Aktivieren und geschütztes Konto prüfen Fälle des Keycloak-Connectors; die Variante „Lebenszyklus eines Programms“ braucht Sperre, Austritt und Löschfrist einer Dienstidentität (`IdentityPort`, slice-462; Lebenszyklus in slice-510). |
| [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Joiner und Änderung prüfen Fälle des Keycloak-Connectors; die Variante „Programm“ braucht eine Dienstidentität (`IdentityPort`, slice-462), Rollen aus genehmigten Anfragen (slice-508) und die Zuordnung aus der Bestandsaufnahme, die slice-510 als Letztes baut. |
| [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Der Abhängigkeitsbaum einer Teil-Einbindung wird an veröffentlichten Artefakten geprüft; es gibt keine. |
| [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) Happy | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine externe Consumer-Anwendung der IAM-Module gibt es nicht; sie entsteht mit den Consumer-Läufen der Release-Kette. |
| [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Build- und Bootstrapfehler bei inkompatiblen Modulversionen prüft der Consumer-Lauf der Release-Kette. |
| [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) Boundary | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Den Java-Consumer der IAM-API gibt es nicht. |
| [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) Happy | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Den IAM-Anwendungsfall über eine weitere Komposition gibt es nicht. |
| [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) Negative | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Versions- und ABI-Prüfung der IAM-API gibt es nicht; die Adapterabhängigkeit hält `make architecture-check`. |
| [LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) Boundary | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-scim` hat keinen Hauptcode. |
| [LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) Happy | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-scim` hat keinen Hauptcode. |
| [LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) Negative | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-scim` hat keinen Hauptcode. |
| [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) Boundary | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-ldap` hat keinen Hauptcode. Überschneidende Basen: slice-132. |
| [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) Happy | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-ldap` hat keinen Hauptcode. |
| [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) Negative | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-ldap` hat keinen Hauptcode. Grenze des Mandanten: slice-132. |
| [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) Boundary | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele haben keinen Hauptcode. |
| [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) Happy | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele haben keinen Hauptcode. |
| [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) Negative | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele haben keinen Hauptcode. Rechtebegrenzung: slice-006. |
| [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) Boundary | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-jdbc` hat keinen Hauptcode. |
| [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) Happy | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-jdbc` hat keinen Hauptcode. |
| [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) Negative | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-jdbc` hat keinen Hauptcode. |
| [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Ruhen ist gebaut (`RecordDormancy`); Rückkehr, Löschfrist, Grundwechsel und zeitgesteuerter Übergang haben keinen Produktpfad. Zeitzone: slice-453. |
| [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Austritt mit Löschung, Beurlaubung und Sicherheitssperre haben keinen Produktpfad. |
| [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Negative | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Aufheben der Sperre, Rückkehrdatum, Bestätigung und Löschfrist haben keinen Produktpfad. |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary | Produkt | [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) | Schlüsselwechsel und Vernichtung laufen über `PseudonymizationRunPort`, den slice-280 produktiv anbindet. Gleichheitsauswahl: slice-305. |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Happy | Produkt | [slice-279](../open/slice-279-produktive-rueckfuehrung-anbinden.md) | Stabile Pseudonyme sind gebaut; die Rückführung auf Anforderung bindet slice-279 produktiv an. |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative | Produkt | [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | Zusatzwissen nicht verfügbar beim Anlegen und Ändern verlangt den produktiven Writer pseudonymisierter Werte. Rückführung ohne Berechtigung: slice-279. |
| [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Boundary | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Eindeutigkeit je Mandant, Spalte des Pseudonyms und Vertragsfälle einer eigenen Persistenz prüfen Fälle in `blf-persistence-postgresql` und `blf-testing`; der Tag fehlt. |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Boundary | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Eindeutigkeit je Mandant, gleiche Typen, Regelpakete und Ziele je Mandant und die Vertragsfälle mit zwei Mandanten sind gebaut (`TenantModelPolicyTest`, `ObjectListingsTenantTest`); der Tag fehlt. |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Anlegen, Ändern und Lesen im Kontext eines Mandanten ohne Sicht auf den anderen ist gebaut; der Tag fehlt. |
| [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | Objekt, Relation und Kontext über die Mandantengrenze sind gebaut; nicht ausgewiesener Mandant und Aussteller eines anderen Mandanten verlangen den Authentisierungsadapter. |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Löschfrist, Rücknahme, Restore und ausstehende Vernichtung setzen Mandantenverwaltung und zeitgesteuerten Übergang voraus, die nicht gebaut sind; slice-458 belegt den Löschlauf danach im E2E. |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `TenantAdministrationPort` hat keine Umsetzung; gebaut sind allein Mandantensätze (`TenantRegistry`) und die Abweisung im Zustand `SUSPENDED`; Anlegen, Sperren, Sperren des eigenen Mandanten und Löschen mit Frist entstehen mit der Mandantenverwaltung. |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) Negative | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Gebaut ist die Abweisung im Zustand des Mandanten; Berechtigung zur Mandantenverwaltung, Sperren des eigenen Mandanten und Vormerken zur Löschung brauchen die Umsetzung von `TenantAdministrationPort`. |
| [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) Boundary | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | Grenzwerte, offene Änderung und Audit ohne Texte der Rollenpflege haben keinen Produktpfad. Typisierte Rollenberechtigungen: slice-246. |
| [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) Happy | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | Rollenpflege mit Freigabe durch eine zweite Person hat allein den Port `RoleCatalog`, keine Umsetzung. |
| [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) Negative | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | Freigabe, eigene Rolle, Systemrolle und Mandant der Rollenpflege haben keinen Produktpfad. |
| [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) Boundary | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Vertragsfälle: slice-229, slice-231, slice-232. |
| [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) Happy | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Vertragsfälle: slice-229, slice-233. |
| [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) Negative | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Prüfreihenfolge: slice-234. |
| [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) Boundary | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Vertragsfälle: slice-233. |
| [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) Happy | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. |
| [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) Negative | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. |
| [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) Boundary | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Befristete Zuweisungen entstehen aus Anfragen; `open-iam-governance` hat keinen Hauptcode. |
| [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) Happy | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Befristete Zuweisungen entstehen aus Anfragen; `open-iam-governance` hat keinen Hauptcode. |
| [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) Negative | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Befristete Zuweisungen entstehen aus Anfragen; `open-iam-governance` hat keinen Hauptcode. |
| [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) Boundary | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Vertragsfälle: slice-230, slice-232. |
| [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) Happy | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Vertragsfälle: slice-231, slice-233. |
| [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) Negative | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode. Prüfreihenfolge: slice-234. |
| [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) Boundary | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Berechtigungsberichte haben keinen Produktpfad. |
| [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) Happy | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Berechtigungsberichte haben keinen Produktpfad. |
| [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) Negative | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Berechtigungsberichte haben keinen Produktpfad. |
| [LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) Boundary | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-active-directory` hat keinen Hauptcode. |
| [LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) Happy | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-active-directory` hat keinen Hauptcode. |
| [LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) Negative | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-active-directory` hat keinen Hauptcode. Rechtebegrenzung: slice-006. |
| [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode. Sperrvermerk und Löschung: slice-460. |
| [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode; der Quellenlauf hat keinen Produktpfad. |
| [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) Negative | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode. Betreiberbindung: slice-412; Sperrvermerk: slice-460. |
| [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Die Bestandsaufnahme hat keinen Produktpfad. |
| [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Die Bestandsaufnahme hat keinen Produktpfad. |
| [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) Negative | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Die Bestandsaufnahme hat keinen Produktpfad. |
| [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Boundary | Produkt | [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) | Wechsel, Wegfall, Löschen und mehrere Bäume verlangen die gebundenen Organisationsbefehle. |
| [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Happy | Produkt | [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) | Einheiten und Vorgesetzte verlangen die gebundenen Organisationsbefehle. Anlage mit Bezügen: slice-462. |
| [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Negative | Produkt | [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) | Zyklen, Mandant und Rechte der Organisationsbefehle verlangen die gebundenen Befehle. |
| [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) Boundary | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Vorab datierter Ein- und Austritt hat keinen Produktpfad. |
| [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) Happy | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Vorab datierter Ein- und Austritt hat keinen Produktpfad. |
| [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) Negative | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Vorab datierter Ein- und Austritt hat keinen Produktpfad. |
| [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) Boundary | Produkt | [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) | Wegfall der Verantwortlichen verlangt die gebundene Verantwortung. Ohne wirksame Verantwortung: slice-370. |
| [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) Happy | Produkt | [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) | Anlage einer Dienstidentität mit Verantwortlicher verlangt den gebundenen `IdentityPort`. |
| [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) Negative | Produkt | [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) | Art, Principal und nicht wirksame Verantwortliche verlangen den gebundenen `IdentityPort`. Eigene Anfrage: slice-508. |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary | Produkt | [slice-325](../open/slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md) | Verbot, Wirksamwerden, Grenze, Simulation und erstes Modell sind gebaut; Zusammenwirken braucht den Antragsweg. Aktivierung: slice-324; Hintergrund: slice-380. |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Happy | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Lesen über Rolle, Gruppe und Eigentum ist gebaut (`ModelDecisionTest`, `ModelPathDecisionTest`); der Tag fehlt. |
| [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Angebotsänderung zu eigenen Gunsten und Anfrage aus einem Prozess verlangen den Antragsweg. Prozessbefehle: slice-354, slice-355, slice-356, slice-381. |
| [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Boundary | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Seiten, Stand und aufrufabhängige Regeln setzen die Listen von `PolicyQueryPort` voraus, die in `src/main` keine Umsetzung haben. |
| [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Happy | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Die Einzelentscheidung über Rolle und Beziehung ist in `blf-policy` gebaut; `PolicyQueryPort` (Prüfen, Erklären, Listen) hat in `src/main` keine Umsetzung, nur das Testkit eine im Speicher. |
| [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) Negative | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Grenze, Berechtigung, Offenlegung, Mandant und Zahl der Treffer setzen die Abfragen von `PolicyQueryPort` voraus, die in `src/main` keine Umsetzung haben. |
| [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) Boundary | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Zugriffsangebote haben allein den Port `AccessOffers`, keine Umsetzung. |
| [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) Happy | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Zugriffsangebote haben allein den Port `AccessOffers`, keine Umsetzung. |
| [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) Negative | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | Zugriffsangebote haben allein den Port `AccessOffers`, keine Umsetzung. |
| [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) Boundary | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-source-successfactors` hat keinen Hauptcode. |
| [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) Happy | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-source-successfactors` hat keinen Hauptcode. |
| [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) Negative | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-source-successfactors` hat keinen Hauptcode. |
| [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) Boundary | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-connector-successfactors` hat keinen Hauptcode. |
| [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) Happy | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-connector-successfactors` hat keinen Hauptcode. |
| [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) Negative | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-connector-successfactors` hat keinen Hauptcode. |
| [LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Die Paketprüfung nimmt allein typgeprüfte Ausdrücke der Regelsprache an und weist anderes vor der Aktivierung ab (`RuleCheckerTest`); Fälle mit Shell-, SQL- und Reflection-Payloads und der Tag fehlen. Activities: slice-297. |
| [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | Test | [slice-500](../open/slice-500-kriterien-des-kerns-an-bestehenden-faellen-belegen.md) | Objekt, Outbox und Audit in einer Transaktion und Wiederzustellung nach Neustart sind gebaut (`OutboxEventWriterTest`, `RecalculationWorkerTest`); der Tag fehlt. |
| [LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `blf-observability-otel` hat keinen Hauptcode. Log der Ablehnungen: slice-063. |
| [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) | Gate | `make architecture-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | Schichtung und Abhängigkeitsrichtung prüft `make architecture-check` mit Befund je Regel; `make architecture-fixtures` belegt die Regeln an Beispielen. |
| [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Lastmessung nach `SPEC-203` läuft im Release; es gibt keine. Fehlerrate: slice-097. |
| [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Neuberechnung misst `make skalierungsmessung`; die Latenz der Provisionierung und der Nachweis im Release fehlen. Aufwandsgrenze: slice-359. |
| [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | Produkt | [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) | Restore mit Konsistenz von Objekten, Audit und Jobs verlangt die Archivwiederanwendung vor Freigabe. Abschaltung: slice-316. |
| [LH-QA-09](../../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Konformitätssuite mit Neustart läuft gegen jede Komposition; sie entsteht mit der weiteren Komposition. |
| [LH-QA-10](../../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Es gibt keine weitere Komposition und keinen Ergebnis-Diff. |
| [LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | Entscheidungen aus dem gebundenen Paketstand am Laufzeiteinstieg bindet slice-303. Abhängigkeiten: slice-304. |
| [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Security-Review-Gate (`SPEC-049`) hat kein Target. Neubewertung: slice-074. |
| [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Unterschriften, Unveränderlichkeit und Prüfung der Auditkette sind gebaut (`FreigabenachweisTest`, `ChainedAuditWriterTest`, `AuditCheckpointSignaturesTest`); das Aufbewahrungsverfahren (`AuditRetention`) hat keine Umsetzung (slice-514), und die Prüfung eines gelöschten Mandanten braucht die Mandantenverwaltung, die slice-510 nach slice-514 baut. |
| [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Produkt | [slice-290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) | Die Grenzen der Engine am Laufzeiteinstieg bindet slice-290. Sammlungen und Datum: slice-308, slice-309. |
| [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Modulzyklen und verbotene Abhängigkeiten des Kerns meldet `make architecture-check`; die Conformance-Tests je weiterer Komposition und die dokumentierten Grenzen der öffentlichen Artefakte entstehen mit der weiteren Komposition und der Veröffentlichung. |
| [LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Maven-BOM, Metadaten und Consumer-Läufe des Release gibt es nicht. |
| [LH-QA-17](../../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | SBOM und Publikationsmanifest gibt es nicht. |
| [LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Supply-Chain-Gates und Ausnahmen des Release gibt es nicht. |
| [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) | Gate | `make architecture-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | Verbotene Abhängigkeiten blockieren über `make architecture-check` in `make gates`; Ausnahmen mit Ablauf hält `make solid-check` nach `SPEC-080`. |
| [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Vertragsfälle hält `make contract-test`; ABI-Diff und Consumer-Läufe gegen die letzte Version entstehen mit der Release-Kette. |
| [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Dieselben Szenarien gegen jede weitere Komposition setzen sie voraus. E2E-Szenarien: slice-456, slice-457, slice-458. |
| [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Zustands- und Effektorakel je Komposition entstehen mit der weiteren Komposition. Zuschnitt: slice-463. |
| [LH-QA-23](../../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | Tokenvalidierung und Isolation externer Identitätsbereiche verlangen den Authentisierungsadapter. |
| [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `make keycloak-e2e-embedded` läuft allein in der Basiskomposition. Zuschnitt: slice-463. |
| [LH-QA-25](../../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Externe Kotlin- und Java-Consumer und die Prüfung des Abhängigkeitsbaums laufen im Release; es gibt sie nicht. |
| [LH-QA-26](../../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | IAM-BOM, Baselines und Laufnachweise je Release gibt es nicht. |
| [LH-QA-27](../../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | Der SCIM-Connector und seine Integrations-E2E fehlen. |
| [LH-QA-28](../../../../spec/lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e) | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | Der LDAP-Connector und seine Integrations-E2E fehlen. |
| [LH-QA-29](../../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele und ihre Integrations-E2E fehlen. |
| [LH-QA-30](../../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | Der JDBC-Connector und seine Integrations-E2E fehlen. |
| [LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Fehlercode-Register mit Gegenprobe verlangt `make usability-check` nach `SPEC-204` Nr. 2, das es nicht gibt; die Quickstart-Läufe nach Nr. 1 setzen die veröffentlichte Dokumentation voraus. Die Position ist eine Zeile und geht ganz an slice-513. |
| [LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Der Lebenszyklus der Identität hat keinen Produktpfad. |
| [LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Der Nachweis je Komposition setzt die weitere Komposition voraus. Szenarien am Kern: slice-168. |
| [LH-QA-36](../../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | Der Active-Directory-Connector und seine Integrations-E2E fehlen. |
| [LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Die Governance hat keinen Produktpfad; ihre E2E entsteht mit ihr. |
| [LH-QA-38](../../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Quellen, Bestandsaufnahme und Datierung haben keinen Produktpfad. |
| [LH-QA-39](../../../../spec/lastenheft.md#lh-qa-39--dauer-von-quellenlauf-und-bestandsaufnahme) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Die Messung setzt Quellenlauf und Bestandsaufnahme voraus. |
| [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Der Nachweis in jeder weiteren Komposition setzt sie voraus. |
| [LH-QA-41](../../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e) | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | Quell-Adapter, Connector und ihre Integrations-E2E fehlen. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-485](../done/slice-485-strengen-modus-der-abdeckung-der-festlegungen-entscheiden.md) liegt in `done/`, und
seine
Entscheidung ist `Accepted`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung braucht mehr als 15 neue Träger-Dateien —
  jeder trägt den vollen Prozess; der Planner teilt dann nach Kapiteln des Lastenhefts. Die Zahl steht in der
  Datei-Tabelle in §3.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung von slice-485 legt keine Klasse fest, in die eine
  Position fällt; dann braucht sie eine Folge-Entscheidung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Mengenvergleich aus §2 ist leer, jeder Slice als Träger nimmt seine Positionen an, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Kriterium einer `LH-FA` hängt an Produktpfaden mehrerer Wellen; ein einziger Träger deckt es nicht. Der Lauf
  wählt den Slice, dessen Bau das Kriterium zuletzt vollständig macht, und nennt die übrigen im Grund.
  — **Ausgang:** eingetreten, in §7.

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

**Mengenvergleich (Implementer-Lauf, Zweig `slice-490`).** Die Startmessung aus §3 lief auf dem Stand `deb62e3fa`
(`make test` und `make spec-abdeckung` mit Exit 0, Matrix unverändert) und ergab 185 Positionen. Befehl, aus dem
Wurzelverzeichnis:

```bash
norm() { sed -E 's/^\| \[(LH-[A-Z]{2}-[0-9]{2})\]\([^)]*\)( (Happy|Boundary|Negative))? \|.*/\1\2/'; }
norm < build/positionen-lastenheft.txt | sort > build/positionen.txt
awk '/^\*\*Zuordnungstabelle/{f=1} /^## 4/{f=0} f && /^\| \[LH-/' docs/plan/planning/*/slice-490-*.md \
  | norm | sort > build/tabelle.txt
comm -3 build/positionen.txt build/tabelle.txt | wc -l
uniq -d build/tabelle.txt | wc -l
```

Ergebnis: 185 Tabellenzeilen; `comm -3` gibt 0 Zeilen aus (in beide Richtungen leer), `uniq -d` 0 (keine Position
doppelt). Klassen: Test 19, Produkt 160, Gate 4, Verfahren 2, Spec-Lücke 0, Zurückgezogen 0. Der Vergleich lief erneut
nach der Umstufung aus Review (F-1 bis F-3, F-5) und Verifikation (F-1) und noch einmal nach der Nachschau, die jede
Test-Position je Kriteriums-Variante gegen die Umsetzungen in `src/main` hielt; das Ergebnis blieb gleich. Keine
Position steht als Spec-Lücke: Für jede trägt ein Satz des Lastenhefts das Kriterium so, dass ein Fall es prüfen kann
(`BEO-ALL/zusage-als-spec-luecke-gefuehrt`, kein drittes Auftreten).

**Ergebnis:** Jede der 185 Positionen des Lastenhefts unter „Ohne Nachweis“ hat genau eine Klasse nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 und einen Träger: Test 19
(slice-500, slice-075), Produkt 160, Gate 4, Verfahren 2. 15 neue Träger liegen in `open/` (slice-500 bis
slice-514), zehn bestehende nehmen ihre Positionen in Bezug und DoD an. slice-503, slice-510, slice-512, slice-513
und slice-514 werden vor dem Start zerlegt; ihre Teile übernehmen die Positionen, und die Tabelle hier zieht nach.

**Belege:** [Review](../../../reviews/2026-12-17-slice-490-review.md) mit Nachschau auf `eca040093` (F-1 an zwei
Positionen offen, danach behoben) · [Verifikation](../../../reviews/2026-12-17-slice-490-verifikation.md) auf
`77579e6d7` (F-1 behoben). Die Umstufung nach der Nachschau (`9d340b565`) prüfte die Closure selbst: das Prüfskript
des Verifiers über alle Träger ohne Befund, Mengenvergleich leer, `PolicyQueryPort` und `AuditRetention` ohne
Umsetzung in `src/main` außer im Testkit. `make gates` auf dem Stand für `main`, Commit in der Closure-Meldung. Der Diff
ändert nur Planungsdokumente, keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7; E2E-Läufe entfallen.

**Risiken:** Kriterium über mehrere Wellen — **eingetreten**, gehalten wie vorgesehen: Träger ist der Slice, der es
zuletzt vollständig macht, die übrigen stehen im Grund.

**Steering-Loop:** Die Klasse Test verlangt einen gelesenen Produktpfad je Kriteriums-Variante, nicht eine Probe über
Modul- und Testnamen. Mit diesem Slice erreicht `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` drei Belege und geht
in die Steering-Loop-Einträge der Closure von [wave-015-restabdeckung](../wave-015-restabdeckung.md); slice-491 und
slice-492 lesen die Regel schon vorher als Risiko.

**Register:** neue Belege in `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (3×, F-1) und
`BEO-ALL/pruefumfang-kleiner-als-die-zusage` (F-2, F-3, Verifikation F-1).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Planungsdokumente,
keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — Prüfpunkt der Klasse Spec-Lücke (§2); ein drittes
  Auftreten in diesem Slice macht den Eintrag zur Lücke mit eigenem Slice.
- `BEO-ALL/abgleich-ohne-vollstaendigkeit` (offen, 2×) — die Vollständigkeit hält der Mengenvergleich in §2, nicht
  die Durchsicht.
- `BEO-ALL/zuordnung-nach-position-statt-gegenstand` (offen, 1×) — der Träger folgt dem, was das Kriterium zusagt,
  nicht dem Kapitel, in dem es steht.
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (verkörpert) — deshalb nimmt jeder Träger seine Positionen in
  der eigenen Datei an.

Alle berührten Sub-Areas GF.
