# Slice slice-510: Mandantenverwaltung, führende Quellen und Bestandsaufnahme bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Boundary ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Happy, Boundary ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) Happy, Boundary, Negative ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) Happy, Boundary,
Negative ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) Happy,
Boundary, Negative ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-QA-38](../../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten)
·
[LH-QA-39](../../../../spec/lastenheft.md#lh-qa-39--dauer-von-quellenlauf-und-bestandsaufnahme) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md),
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil C)

**Berührte Spec-Stellen:** `SPEC-093` — gelesen, nicht geändert; Träger dieser Stellen nach slice-491 (Klasse Produkt
nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine Änderung ist ein
eigener Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4):
`SPEC-305` · `SPEC-306` · `SPEC-361` · `SPEC-363` ·
`SPEC-364` · `SPEC-369` · `SPEC-370` · `SPEC-371` · `SPEC-372` · `SPEC-373` · `SPEC-374` · `SPEC-375` · `SPEC-376` ·
`SPEC-377` · `SPEC-378` · `SPEC-379` · `SPEC-381` — gelesen, nicht geändert.
`SPEC-220` Nr. 1 a) und Nr. 6 a) für `listAccounts` (Realm `master`; Standard-Rolle unter jedem ihrer Namen nicht
geliefert — Kleinschreibung des Realms ohne Sprache, unter Türkisch und unter Litauisch —, eine Realm-Rolle in anderer
Schreibweise geliefert) — gelesen, nicht geändert; Träger nach slice-440 und slice-548.
`SPEC-220` Nr. 9 a) für `listAccounts`: Selbsttest vor dem Lesen; scheitert er, ist die Bestandsaufnahme `FAILED`
mit `INVENTORY_FAILED`, und kein Konto gilt als verschwunden — gelesen, nicht geändert; den Selbsttest für `readState`
und `apply` baut [slice-551](../done/slice-551-selbsttest-des-keycloak-connectors-bauen.md), `listAccounts` ruft
ihn.
`SPEC-362` Nr. 6 f) (Zurückhaltung derselben Angabe mit anderer Kennung) und `SPEC-364` Nr. 5 (Frist der Ausnehmung) —
gelesen, nicht geändert; Träger nach
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md).

`SPEC-340` Nr. 1 und `SPEC-402` Nr. 7 g), allein für den Austritt aus einem Quellenlauf (RU-7) — gelesen, nicht
geändert; die übrigen Wege trägt slice-623.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Mandantenverwaltung mit Löschfrist (`TenantAdministrationPort`, `ARC-073`), Quellenlauf mit
`open-iam-source-csv` und Bestandsaufnahme der Ziele laufen produktiv in der Referenzanwendung. Den Löschlauf der
Mandanten führt die Zeitsteuerung `ARC-060` aus.
Der E2E-Fall zum Quellenlauf prüft mit dem produktiven Schreiber von `SourceRunHeld.v1` den Prozessbeginn
ohne Objekt im selben Commit (`SPEC-465` Nr. 4, slice-738).

**Schnitt vom 2026-12-23:** Lebenszyklus, Datierung, Austritt und Ruheeinträge der Identität trägt
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md), samt dem Grundlauf der
Zeitsteuerung. Der Dateiname dieses Plans nennt sie noch, damit Verweise gültig bleiben.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien `QUE-E2E` und `BES-E2E`, die dieser Plan nicht nennt — sie laufen in
  [slice-759](slice-759-quellenlauf-im-e2e-belegen.md),
  [slice-760](slice-760-freigabe-und-schutz-der-quellen-im-e2e-belegen.md) und
  [slice-761](slice-761-bestandsaufnahme-im-e2e-belegen.md), jedes nach seinem Teil dieses Slice.
- Übergänge des Lebenszyklus, datierte Übergänge und Ruheeinträge — sie trägt
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md). Der Quellenlauf ruft dessen
  Austritt auf und schreibt selbst keinen Ruheeintrag.
- Der Quell-Adapter für SAP SuccessFactors — ihn trägt slice-506.
- Löschung mit Sperrvermerken — die vollständigen Quellen- und IAM-Entstehungswege trägt slice-460. Die
  W4-Archivwiederanwendung, die gemeinsamen Schreiber und die aus 315 vorhandene Vermerkgrundlage
  (einschließlich der Provisionierungs-Ausnehmung) werden hier für die reguläre Bestandsaufnahme und
  übrigen Lifecycle-/Quellenwege verwendet; alle eigenen Fach- und Messbelege bleiben fällig. Diese
  Entstehungswege benutzen den tatsächlich in 315 gebundenen Archivtransport für ihre ausstehenden
  Einträge. 510 belegt die tatsächlichen Aufrufe und fachlichen Wirkungen; Transport, Rückstand und
  Wiederholung sind gemeinsamer Produktbestand aus 315.
- Einträge ins Einschränkungsprotokoll, das Aufheben einer nach dem Restore angewendeten Sicherheitssperre, das
  gemeinsame Aufheben (`CONSENT_HOLD_RELEASE`) und die wiederholbare Abweisung bei nicht erreichbarer
  Schlüsselverwaltung ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a)
  bis e)) — sie trägt
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), das nach
  diesem Slice startet und dessen Befehle erweitert; ohne angewendete Sperre gibt es den Fall hier nicht.
- Das Tilgen berechneter Werte gelöschter Personen im Bericht zu anderen Identitäten —
  [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md), der nach dem Teil
  mit der Bestandsaufnahme startet und `BES-E2E-010` vollständig fährt. Hier entfallen allein die Einträge der
  gelöschten Identität. Damit das spätere Tilgen möglich ist, führt der Bericht `mappingVersion`, und die Abbildung
  dieser Version bleibt gespeichert (`SPEC-363` Nr. 9, `SPEC-451` Nr. 8 c)).
- Der E2E-Beleg des Mandantenlöschlaufs — ihn trägt slice-458; er setzt die hier gebaute Mandantenverwaltung voraus.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Die Löschfristen der Mandanten laufen über die Zeitsteuerung `ARC-060` aus slice-623 mit steuerbarer Uhr;
      `TenantAdministrationPort` hat eine Umsetzung mit Anlegen, Sperren, Aufheben,
      Sperren des eigenen Mandanten und Löschen mit Frist, gebunden in der Referenzanwendung. Der produktive Worker
      fragt vor seinem ersten Schreiben den Modulentscheid aus
      [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
      ab. Fehlen Module oder ist das Verzeichnis unlesbar, bleibt ein nach `deletionDueAt` fälliger Mandant ohne
      Schreiben `DELETION_PENDING`. Jeder auslassende Prozess schreibt je fälligem Mandanten ein `WARN` mit
      `tenant_id` und Ursache (fehlende Artefaktnamen oder unlesbares Verzeichnis). Auch wenn kein Prozess den Lauf
      ausführt, meldet `iam.tenant.erasure.pending` für jeden fälligen, noch nicht gelöschten Mandanten `tenant_id`
      und die Sekunden seit `erasureStartedAt`, vor dessen Setzen seit `deletionDueAt` (SPEC-301 Nr. 5 b) und f)).
      Ein Fall mit steuerbarer Uhr liest die Metrik bei ruhendem Worker vor und nach gesetztem `erasureStartedAt`.
      Mit allen Modulen endet der Lauf mit `DELETED`.
      Nach dem Austragen eines leeren Moduls erreicht auch eine Komposition ohne dieses Modul `DELETED`.
      `make test` belegt diese Worker-Fälle. Die Gegenproben „Löschlauf ohne Prüfung des Verzeichnisses“ und
      „Auslassen ohne Signal“ schlagen jeweils fehl. Die Zellen M-1 bis M-12 aus §3 sind belegt.
- [ ] Quellenlauf aus CSV und Bestandsaufnahme laufen; die Dauer nach
      [LH-QA-39](../../../../spec/lastenheft.md#lh-qa-39--dauer-von-quellenlauf-und-bestandsaufnahme) ist gemessen und
      ausgewiesen. Die regulären Bestandsaufnahme-Fälle nutzen die Ausnehmung aus 315 mit der optionalen
      ursprünglichen Handelnden-Angabe (SPEC-364 Nr. 7, SPEC-366 Nr. 11 d)). Die reguläre autorisierte Anlage
      setzt den tatsächlichen ursprünglichen Handelnden. Autorisierte Liste und Aufheben einer wiederangewandten
      Ausnehmung mit unbekanntem Ursprung beobachten die fehlende Angabe und den geschuldeten Zustand, den
      Audit-Akteur und die Schutzwirkung; das Ende ersetzt den ursprünglichen Handelnden nicht.
      Der reguläre Entstehungs- und Bestandsabgleichspfad nutzt dieselbe zielgebundene Vergleichsform `matchKey`
      aus 315 (SPEC-138 Nr. 7, SPEC-363 Nr. 6, SPEC-364 Nr. 5). Die Bestandserfassung ordnet tatsächlich
      gleichwertige Abgleichswerte nach NFC und dem Zielvergleich zu; die reguläre Anlage bildet die Suchwerte
      des gültig freigegebenen Ziels in derselben Form wie deren späterer Schutzentscheid. Bei nicht bestimmbarer
      Vergleichs- oder Schlüsselgrundlage bleibt die Ausnehmungsprüfung ohne negative Aussage; ein für die
      Zuordnung zu Identitäten nicht bestimmbarer Vergleich lässt die Bestandserfassung ohne neuen vollständigen Bericht
      scheitern. Bei jeder regulären Erzeugung eines MATCH-Suchwerts stammen die gespeicherte `matchComparisonId` und
      der kanonische Wert aus demselben `matchKey`-Ergebnis, Suchwert und Kennung erscheinen atomar im Fachdatensatz und
      SET. Der reguläre Fall belegt die Erzeugung, die Wiederanwendung und den Vergleich bei unveränderter Form; eine
      andere oder unbekannte historische Kennung erlaubt keine negative Ausnehmungsfeststellung. ID-only bleibt
      unverändert. Ursache und Ausweg nach SPEC-364 Nr. 8 sind gebaut und belegt (`BES-E2E-007`, zweiter und dritter
      Fall): `exemptions` führt `matchCovered`, `matchVerifiable` und `matchFailure` (SPEC-366 Nr. 11 d)); `exempt`
      gelingt nach SPEC-364 Nr. 5 d) bis f) auch bei `matchKey` `UNAVAILABLE` (je `OPERATION_UNSUPPORTED`,
      `MAPPING_VIOLATION`, `RETRYABLE`) und bei nicht bestimmbarem Abgleichswert, am Ziel ohne frühere Ausnehmung:
      `matchCovered` falsch, Datensatz und `SET` ohne `MATCH`-Suchwert, und ein Auftrag bei eingeschalteter
      Erstübernahme schreibt nicht auf das Konto; danach gelingt das Vervollständigen, und das Konto ist in jedem
      Schritt ausgenommen, auch nach Restore zwischen beiden; eine zweite Ausnehmung ohne Abgleichswert ist
      `EXEMPTION_INVALID`; das Konto der eigenen Person ist auch ohne Vergleichsform `FOUR_EYES_VIOLATION`; bei
      fehlendem Schlüssel entsteht nichts (`PRINCIPAL_KEY_UNAVAILABLE`); der Bericht führt `exemptionUnresolved` und
      `exemptionId`, auch an einem `MANAGED` (SPEC-363 Nr. 7); die Bestandsaufnahme läuft bei ungeklärter Ausnehmung
      durch, verwaiste Konten bleiben `ORPHANED`; `exempt` gelingt neben der nicht vergleichbaren bisherigen Ausnehmung,
      und nach deren Aufheben wirken die wieder aufgenommenen Aufträge. Ein nicht bestimmbarer Abgleichswert lässt den
      Lauf mit `failureReason` `MATCH_VALUE_UNDETERMINED` scheitern. Rot werden die Fälle, wenn `matchFailure` fehlt,
      `exempt` ohne Vergleichsform oder ohne bestimmbaren Abgleichswert abweist, `matchCovered` dann wahr ist, der
      Selbstausschluss ohne Vergleichsform entfällt, das Vervollständigen als „schon ausgenommen“ abgewiesen wird,
      `matchVerifiable` immer wahr ist, `exemptionUnresolved` immer falsch ist, jedes Konto bei ungeklärter Prüfung
      `AMBIGUOUS` wird, `exemptionId` am `MANAGED` fehlt, der Lauf an der ungeklärten Prüfung scheitert, der
      `failureReason` fehlt oder `exempt` die bisherige Ausnehmung als `EXEMPTION_INVALID` abweist. Die
      Anwenderdokumentation (`docs/user/ziele-und-quellen.md`) nennt Anzeichen, Ursache und Ausweg nach dieser Tabelle.
      Der Port `InventoryPort` in `Inventory.kt` erhält `ExemptionResult` und die Felder der Lesesicht; Signaturstand,
      `JavaCallersTest.java`, Double und Vertragsszenarien in `open-iam-testing` folgen. `TGT-CT-17` belegt am
      tatsächlichen `listAccounts` den gelesenen Abgleichswert, die nachgewiesene optionale Abwesenheit bzw. den Fehler
      bei fehlendem zwingendem Wert und die Fehlerfolge nicht sicher bestimmbarer Fakten. Die Vertragsfälle beobachten
      die tatsächlichen Autorisierungs-, End- und Auditfolgen. Der Quellenanteil implementiert das Entfernen der Quelle
      über `SourcePort.remove` nach SPEC-356 Nr. 6. Für jede beendete Verknüpfung ruft er den einzigen Schreiber von
      `iam_source_link` mit dem `CauseSet` auf. Dieser vereinigt in derselben Transaktion in `Link` aus 315; dieser
      Slice erweitert ihn um den Weg. Die Lesung von `Link` im Prozessbefehl steht aus
      [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md). Der Einheitsfall an
      `SourcePort.remove` prüft die Urheber in `Link` je betroffener Identität. Unter „Weg vereinigt nicht“ wird dieser
      Fall rot ([ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md), Fitnessfunktion
      zu SEC-53 (k)). Die Quellenverwaltung bindet `Protection` aus
      [slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md)
      an die Freigabe der
      Quellenkonfiguration, das Entfernen der Quelle und jedes Laufende nach
      [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a). Je
      Weg prüft ein Einheitsfall den Beitrag vorher und nachher: Beim Ausscheiden vereinigt der Schreiber die `causes`,
      bei fortbestehendem Beitrag bleibt der Stand gleich. Dasselbe gilt für den Konfigurationsteil, die wirksamen
      Konfigurationen der nicht entfernten Quellen: Verlässt ihn ein Mitglied durch Freigabe oder `source.remove`,
      während ein Lauf es noch schützt, enthält der Träger die `causes` sofort, und das Laufende vereinigt seine dazu;
      rot unter „Vergleich allein des ganzen Beitrags“
      ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 3).
      Bei ausgelassener Vereinigung wird der Fall rot. Der
      Durchstich SEC-53 (m) an `source.remove` meldet in H-4 `OWN_ADVANTAGE_REJECTED`, die Gegenprobe mit X statt U
      gelingt. Beide Gegenproben zu Schreiben und Lesung von `Protection` aus der Fitnessfunktion der ADR werden rot.
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.
      Für E2E-Szenarien genügt ein Fall je Position nicht: Jedes hat einen eigenen Nachweis, und jeder Teilfall seines
      Wortlauts hat einen Fall mit roter Mutation, dessen `@spec`-Tag die Kennung nennt. Das gilt für `E2E-026`,
      `POL-E2E-018`, `PROV-E2E-012`, `TEN-E2E-001`, `TEN-E2E-002`, `TEN-E2E-003`, `TEN-E2E-006`, `TEN-E2E-007`,
      `TEN-E2E-009`, `TEN-E2E-010`. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht. Den Lauf
      zu `E2E-026` und `TEN-E2E-006` kann [slice-458](slice-458-mandantenloeschlauf-im-e2e-belegen.md) tragen; dann
      nennt §3 ihn. Die fehlende oder nicht lesbare Tabelle aus `E2E-026` belegt
      [slice-800](slice-800-eintraege-einer-fachdomaene-in-der-ablage.md). Schließt dieser Slice nach
      [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), trägt er dessen
      Zellen D-2 und D-3 zum Löschlauf.
      Die Zellen „Zuordnungen beim Löschen“, „Ausnehmungsschutz bei bestätigter Zuordnung“, „Zurückhaltung mit
      anderer Kennung und Frist der Ausnehmung“ und „Austritt aus einem Quellenlauf“ aus §3 sind belegt, jede
      unter ihrer Mutation rot.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Security-Fall:** `SEC-31` (`SPEC-057`) läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts
      hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/` (Mandantenverwaltung) | update | Use Cases nach `ARC-073` hinter `TenantAdministrationPort`; der Löschlauf hängt am Worker `ARC-060` desselben Moduls und bindet den Modulentscheid aus 564 samt Signal und Zustandsnachweis |
| `iam/application/open-iam-identity/src/` (Quellenverwaltung) | update | Produktiver `SourcePort.remove`, Bindung der Quellenwege an die Schreiber von `Link` und `Protection`, Einheitsfälle mit roter Gegenprobe je Quellenweg und SEC-53 (m) am produktiven Port. |
| `blf/ports/blf-api/src/main/`, `tools/repo/ports/signaturstand.txt` | update | Vertrag `TenantRejectionRecorder` mit `record(event: AuditEventDraft)`; Signaturstand mit `make port-signaturen-schreiben` |
| `blf/core/blf-security/src/main/` (Erfassung aus slice-745) | update | Umsetzung von `TenantRejectionRecorder` über dieselbe Erfassung |
| `referenzanwendung/src/main/` (Mandantenverwaltung) | update | Bindung von `TenantRejectionRecorder` |
| `iam/adapters/driven/sources/open-iam-source-csv/src/` | neu | Quell-Adapter CSV |
| `iam/application/open-iam-provisioning/src/` | update | Bestandsaufnahme der Ziele mit der gemeinsamen Ausnehmung aus 315; die reguläre Anlage setzt den ursprünglichen Handelnden, Liste und Ende halten vorhandene bzw. unbekannte Angabe nach SPEC-364 Nr. 7 und SPEC-366 Nr. 11 d). |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/` | update | `listAccounts` für die Bestandsaufnahme; eine Abbildung mit Realm `master` in jeder Schreibweise endet dauerhaft mit `MAPPING_VIOLATION`, ohne Verbindung und ohne Token (`SPEC-220` Nr. 1 a)); die Standard-Rolle des Realms liefert er unter keinem ihrer Namen (ohne Sprache, Türkisch, Litauisch), eine Realm-Rolle in anderer Schreibweise schon (`SPEC-220` Nr. 6 a)), je mit Fall |
| `blf/ports/blf-api/src/main/` (`AuditSourceAndTargetChanges.kt`) | update | `checkInventory`: bei `REJECTED` ohne `identityId` bzw. `exemptionId` verlangt es `-` als `id`, bei `INVENTORY_RUN` UUID oder `-` |
| `iam/testing/open-iam-testing/src/` (`InventoryContract.kt`, `MemoryInventoryWorld.kt`) | update | `deniedWithoutTarget` prüft Art und `-` genau; das Double verwendet die Art nach `SPEC-366` Nr. 3 statt `UNRESOLVED` |
| `referenzanwendung/src/` | update | Bindung und E2E |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/AustrittUeberAlleModuleTest.kt` | update | Löschlauf in diesem Test angehalten (M-1) |
| `iam/application/open-iam-identity/src/test/` (Fall zu `MarkArchiveDelivery`) | neu | Versand der Vermerke ab Beginn des Löschlaufs (M-2, M-4) |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/AdoptOperatorBindings.kt` | update | Umsetzung von `TenantErasureParticipant` für `blf_installation_binding_claim` (`SPEC-440` Nr. 6 m)); den Vertrag in `blf-api` und die Umsetzung in `blf-provisioning` legt slice-667 an. `releaseClaims` hat bisher keinen Aufrufer außerhalb der Tests |
| `iam/ports/open-iam-api/src/main/` (`IdentityParticipants.kt`), `tools/repo/ports/signaturstand.txt` | update | `IdentityRemovalParticipant.removeIdentity` nimmt den `WriteContext` und liefert `RemovalEffect` (`SPEC-341` Nr. 10 d)); den Aufruf über `removing` baut slice-460 (LO-1 bis LO-12) |
| `iam/application/open-iam-identity/src/main/` (Löschlauf) | update | Aufruf jedes Teilnehmers bis 0, `DELETED` erst danach; Prüfung bei der Initialisierung (`SPEC-301` Nr. 5 b) und c)) |
| `referenzanwendung/src/main/`, `referenzanwendung/src/test/` | update | Bindung beider Teilnehmer; M-5 und M-6 laufen hier, weil `open-iam-identity` keine Kante auf `blf-security` haben darf |
| `blf/core/blf-engine/src/test/` (Fall zu `DeletionArchiveDelivery`) | neu | Versand des Löschprotokolls ab Beginn des Löschlaufs (M-3) |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

- **Quellmengen und Tilgungen:** Liegt [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md) in `done/`,
  ruft der Löschlauf des Mandanten auch `DerivationStore.eraseTenant` (`SPEC-301` Nr. 5); liegt er es noch nicht,
  bindet ihn der Slice, der zuletzt schließt.
- **Mandantenwiederanwendung nach SPEC-301 Nr. 7:** Die Mandantenverwaltung bindet am vorhandenen
  Archiv-Startpfad aus 315 den eigenen Mandantenfall des Löschprotokolls (Eintrag ohne `objectId`).
  Sie stellt den vorgesehenen `DELETION_PENDING`-Stand einschließlich Zeitangaben und `keyDestructionPending`
  vor Freigabe verbindlich her, erhält einen bereits begonnenen Löschlauf und bindet anschließend den
  ohnehin geschuldeten Löschlauf. Der reguläre Produkt-/PostgreSQL-Startfall hält den bestätigten Stand des
  betroffenen Mandanten, seine Sperre, den zulässigen `READY`-Zustand der Installation für die übrigen
  Mandanten und seine weitere Löschlaufwirkung nach SPEC-301 Nr. 5–7. Die Wiederholung erhält einen bereits
  begonnenen Stand. Der Initialisierungs-`WARN`, die Metrik und die Behandlung ausstehender Verarbeitung
  folgen dem vorhandenen Vertrag. Die vollständige `pendingTenantDeletions`-Berichtbindung übernimmt 522.

### TLS-Abweichungen beim Anlegen eines Mandanten

Die Operation liefert [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md); hier ruft sie
der produktive Weg. Beide Zellen laufen in `make test`, T-1 zusätzlich in `make e2e-embedded`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| T-1 | `SEC-17` (w), Mandant D (`SPEC-267` Nr. 11 f)): Installation mit globaler TLS-Abweichung, danach Anlage von D über `TenantAdministrationPort` | In der Kette von D steht je geltender Abweichung genau ein `SECURITY_POLICY_RELAXED` mit Begründung; die Ketten der übrigen Mandanten bleiben unverändert | Anlage ruft die Operation nicht; Ereignis steht in der Kette der Installation |
| T-2 | wie T-1, das Schreiben des Ereignisses scheitert | Weder D noch ein Ereignis besteht; ein neuer Versuch legt beides an | Ereignis in eigener Transaktion nach der Anlage |

### Abgewiesene Aktionen ohne vorhandenen Mandanten

Weg nach `SPEC-440` Nr. 6 n), mit dem Zähler aus
[slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md).
Alle Zellen laufen in `make test`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| Z-1 | Zahl 3; zwei Abweisungen über `IssuerRejectionPort`, dann zwei Aktionen desselben Ausstellers gegen einen nicht vorhandenen Mandanten | Die dritte steht als `TENANT_CHANGE` `REJECTED` ohne `tenantChange`, die vierte nicht; `total` 4; Metrik 2 mit `ISSUER`, 2 mit `TENANT_ADMINISTRATION` | eigener Zähler je Weg; `path` immer `ISSUER`; Aufruf von `AuditWriter` am Zähler vorbei |
| Z-2 | abgewiesene Aktion gegen einen vorhandenen Mandanten | Ereignis in dessen Kette; Zähler und Metrik unverändert | jede Abweisung über den Recorder |
| Z-3 | ungültige `tenantId` | `objectRef.id` ist `invalid`, der Wert steht nirgends; zählt | Rohwert im Ereignis |
| Z-4 | ungültiger Principal gegen einen nicht vorhandenen Mandanten | `actor` `{ system, invalid-principal }`; zählt unter Aussteller `system` | zählt unter dem übergebenen Aussteller |
| Z-5 | `record` scheitert, unter und über der Zahl | `PERSISTENCE_UNAVAILABLE`; Kette, Zeile und Metrik unverändert | Code der Abweisung trotz Fehler |
| Z-6 | `record` mit anderer Aktion, mit `EXECUTED`, mit `tenantId`, mit `tenantChange` | je `IllegalArgumentException`, kein Datenzugriff | Prüfung entfällt |
| Z-7 | Transaktionen der abgewiesenen Aktion gezählt | `record` beginnt erst nach dem Ende der ersten Transaktion | Aufruf in der offenen Transaktion |
| Z-8 | Initialisierung mit `open-iam-identity` ohne Recorder; ohne `open-iam-identity` | `PORT_NOT_CONFIGURED`; startet | fehlende Umsetzung bleibt unbemerkt |
| Z-9 | Initialisierung mit eingebundener Mandantenverwaltung, `INSTALLATION_ID` fehlt | `INSTALLATION_CONFIGURATION_INVALID`, Zustand nicht `READY` | Pflicht der Kennung bei eingebundener Mandantenverwaltung entfällt |

### Löschlauf neben Test und Archivversand

Herkunft: Review zu slice-486, F-7 und F-8 (`2026-12-23-slice-486-review.md`). `AustrittUeberAlleModuleTest` legt seine
beiden Mandanten seit slice-486 mit `erasureStartedAt` und `deletionDueAt` = `EPOCH` an, damit der Archivversand sie
auslässt. Mit dem Löschlauf dieses Slice sind sie fällig: Er könnte ihre Zeilen neben dem Test entfernen und eine
fehlende Tabelle im Aufruf des Tests verdecken.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| M-1 | `AustrittUeberAlleModuleTest` in `make e2e-embedded`, der Löschlauf der Komposition ist in diesem Test angehalten | Allein der Test ruft `eraseTenant`: Vor seinem Aufruf für A und nach dem letzten Vergleich stehen beide Mandanten unverändert in `DELETION_PENDING` mit derselben `version`, und die Zeilen von B sind vollständig | Löschlauf in diesem Test nicht angehalten; der Test wartet dafür vor dem ersten Vergleich einen Lauf der Zeitsteuerung ab |
| M-2 | `make test`, `MarkArchiveDelivery` gegen die Doubles: Mandanten A und B in `DELETION_PENDING` mit je einem ausstehenden Vermerk, allein A mit `erasureStartedAt`; `deliver` für beide (`SPEC-411` Nr. 6 b), `SPEC-301` Nr. 5 b)) | A: Ergebnis falsch, kein `append` an die Ablage, der Vermerk bleibt ausstehend. B: genau ein `append`, der Vermerk ist ausgebucht | Prüfung auf `erasureStartedAt` in `MarkArchiveDelivery` entfernt |
| M-3 | `make test`, `DeletionArchiveDelivery` gegen die Doubles: Mandant A mit `erasureStartedAt` und je einem ausstehenden Eintrag des Löschprotokolls zu einem Objekt und zum Mandanten selbst (`SPEC-411` Nr. 6 b)) | Beide Einträge stehen in der Ablage und sind ausgebucht | Prüfung auf `erasureStartedAt` auch im Versand des Löschprotokolls |
| M-4 | `make test`, `MarkArchiveDelivery`: Der Löschlauf will beginnen, während `append` noch läuft (`SPEC-411` Nr. 6 b)) | `erasureStartedAt` wird erst gesetzt, wenn der Vermerk bestätigt und ausgebucht ist | Versand liest den Mandantensatz ohne geteilte Sperre |
| M-5 | `make test`, Löschlauf der Mandantenverwaltung mit dem Teilnehmer aus `blf-security`: Mandanten A und B mit Bindungen des Betreibers, A mit mehr Belegungen, als eine Gruppe fasst; Abbruch nach der ersten Gruppe, danach neuer Lauf (`SPEC-301` Nr. 5 b), `SPEC-357` Nr. 2 a)) | `blf_installation_binding_claim` nennt A nicht mehr, bevor A `DELETED` ist; die Belegungen von B sind unverändert. Danach übernimmt B eine Bindung mit einer `SecretRef`, die A gehörte | Löschlauf ruft keinen Teilnehmer: Die Übergabe von B endet mit `OPERATOR_BINDING_INVALID`; allein die erste Gruppe freigegeben |
| M-6 | wie M-5, der Löschlauf hält nach der ersten Gruppe an (`SPEC-301` Nr. 5 b) und c)) | A ist nicht `DELETED`, solange der Teilnehmer in diesem Lauf nicht 0 geliefert hat | `DELETED` vor 0 |
| M-7 | `make test`, zweiter Teilnehmer als Double, der erst nach mehreren Aufrufen 0 liefert (`SPEC-301` Nr. 5 b)) | Je Transaktion ein Teilnehmer; `DELETED` erst, wenn auch der zweite 0 geliefert hat, gleich in welcher Reihenfolge sie gebunden sind | Löschlauf ruft allein den ersten Teilnehmer; `DELETED` nach der 0 des ersten |
| M-8 | `make test`, Teilnehmer aus `blf-security`, `limit` 0 (`SPEC-440` Nr. 6 m)) | Ausnahme ohne Fehlercode, nichts entfernt | `limit` 0 liefert 0: Der Löschlauf hielte den Bestand für leer |
| M-9 | `make test`, Initialisierung: Der Teilnehmer aus `blf-security` fehlt, ein anderer ist gebunden; eigener Lauf mit einem doppelten (`SPEC-440` Nr. 6 m)) | `PORT_NOT_CONFIGURED`, je Lauf | Fehlender Teilnehmer bleibt unbemerkt, weil ein anderer gebunden ist; doppelter angenommen |
| M-10 | `make test`, Komposition der Referenzanwendung mit `blf-provisioning`: A und B mit Zielen in getrennten Bereichen, Löschlauf für A (`SPEC-440` Nr. 6 m), `PRV-CT-137`) | `blf_installation_prov_area` nennt A nicht mehr, auch keinen früheren Eintrag; die Einträge von B sind unverändert; ohne den Teilnehmer der Bibliothek scheitert die Initialisierung mit `PORT_NOT_CONFIGURED` | Teilnehmer von `blf-provisioning` fehlt im Löschlauf |
| M-11 | `make architecture-check` | Keine Kante von `blf-security` auf die Bibliothek oder ein IAM-Modul, keine von `open-iam-identity` auf `blf-security` | je Kante: in die Build-Datei eingesetzt |
| M-12 | `make test`, Löschlauf für A: Nach der 0 von `eraseTenant`, vor dem letzten Schritt (`SPEC-301` Nr. 5 c)), startet eine Instanz mit neuer `restoreId` und schreibt die Marke in `blf_operator_binding_state` (`SPEC-446` Nr. 5) | Nach `DELETED` führt die Tabelle keine Zeile von A; die Zeilen von B sind unverändert | Letzter Schritt entfernt die Marken nicht erneut |

M-12 kommt aus der Closure von
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md): `applyRestore`
schreibt die Marke, solange der Mandant nicht `DELETED` ist, auch während sein Löschlauf läuft.

Für ausstehende Einträge des Einschränkungsprotokolls gilt dieselbe Regel wie für Vermerke. Ihren Versand baut
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) nach diesem Slice
und prüft sie dort.

### Zuordnungen beim Löschen einer Identität

Nach [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) und
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Negative (Löschumfang gehaltener
Bestände)“ nennt nach dem Löschen einer Identität keine Aufzeichnung über eine Zuordnung sie oder ihr Konto, ob offen
oder vollzogen. Die Technik dazu, samt Fall `BES-E2E-055`, schreibt der Architect vor `next/` in die Spezifikation
(§4); heute nennt `SPEC-363` Nr. 9 allein die offenen.

Dieser Slice baut den Teilnehmer der Provisionierung für beide Wege: `IdentityRemovalParticipant.removeIdentity`
regulär und `MutationParticipant.replayDeletion` bei der Wiederanwendung des Löschprotokolls. Den Aufruf aus der
produktiven Identitätslöschung bindet [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md); bis
dahin rufen die Fälle den Teilnehmer in der Transaktion, wie es der Vertrag verlangt. `BES-E2E-055` gilt erst als
erbracht, wenn slice-460 seinen ersten Lauf über die produktive Löschung gefahren hat. Der zweite Lauf (Restore) läuft
hier.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| L-1 | Identität I mit vollzogener Zuordnung an Ziel 1 und offener an Ziel 2, regulär gelöscht | keine `AccountAdoption` zu I in beiden Zielen | nur offene entfernt |
| L-2 | I mit Zuordnung und Einträgen im Bericht, regulär gelöscht | Zuordnung und Einträge fehlen nach dem Commit; eine Rücknahme lässt beides stehen | Entfernen in `removeIdentity` ausgelassen |
| L-3 | Sicherung mit vollzogener und offener Zuordnung, I danach gelöscht, Restore, Initialisierung ohne und mit `RestoreNotice` | in beiden Läufen vor der ersten bedienten Anfrage keine `AccountAdoption` zu I | Entfernen in `replayDeletion` ausgelassen; rot wird der Lauf ohne `RestoreNotice`, weil der andere offene Zuordnungen ohnehin verwirft |
| L-4 | erfasste Ereignisse `INVENTORY_ACTION` zu I vor dem Löschen | unverändert und ohne externe Kennung; das Löschen erzeugt kein weiteres | Audit-Ereignisse mit entfernt bzw. beim Entfernen eines erfasst |
| L-5 | Identität J mit vollzogener Zuordnung am selben Ziel; I wird gelöscht | die Zuordnung von J ist unverändert | nach Ziel statt nach Identität entfernt |
| L-6 | Konto K von I besteht im Ziel weiter; nach dem Löschen trägt Identität L das Abgleichsmerkmal, neue Bestandsaufnahme | K lässt sich L zuordnen | vollzogene Zuordnung bleibt und belegt den Schlüssel aus Ziel und externer Kennung |
| L-7 | Löschen von I und gleichzeitiges Zuordnen eines Kontos zu I, in beiden Reihenfolgen, am Persistenzadapter | keine `AccountAdoption` zu I bleibt | Zuordnen und Löschen ohne gemeinsame Sperre |

Ein Payload-Scanner über Zuordnungen, Bericht und gehaltene Werte findet nach L-1 bis L-3 weder die synthetischen
Werte noch die externen Kennungen der Konten von I.

### Kontosuchwert im Audit

Lastenheft 0.115.0, [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e):
`INVENTORY_ACTION` trägt im Feld `accountRef` allein den mit dem Schlüssel des Mandanten gebildeten Suchwert der
externen Kennung, nie den des Abgleichswerts und nie einen Hash ohne Schlüssel (`SPEC-123` f), `SPEC-366` Nr. 3 b)).
Der Scanner nach `SPEC-367` a) (1) entsteht hier mit den Gegenproben (2);
[slice-517](slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) und
[slice-502](slice-502-ldap-connector-als-provisionierungsziel-bauen.md) verwenden ihn für ihre Felder.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| S-1 | je Handlung der Bestandsaufnahme ein Ereignis, auch nach dem Löschen der Identität | `accountRef` gleich dem vom Test berechneten Suchwert der Form `ID`; weder Klartext noch Hash ohne Schlüssel noch Suchwert der Form `MATCH` | `accountRef` als SHA-256 der Kennung; als Suchwert der Form `MATCH` |
| S-2 | Logs, Metriken und Traces derselben Läufe | der Suchwert steht in keiner dieser Ausgaben | Suchwert in einer Logzeile |

### Bezugsobjekt abgewiesener Handlungen

Regel nach `SPEC-366` Nr. 3 c): Steht das Bezugsobjekt nicht fest, trägt `objectRef` die Art der versuchten Handlung,
als `id` einen Strich und keine `version`. Alle Zellen laufen in `make test`. B-6 gehört zum Teil mit dem Quellenlauf
und der Quellenverwaltung, die übrigen zum Teil mit der Bestandsaufnahme.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| B-1 | Ungültiger Principal nimmt aus bzw. hebt auf, Kennung vorhanden und unbekannt | `ACCESS_DENIED`; ein Ereignis `REJECTED`, `{ system, invalid-principal }`, `{ ACCOUNT_EXEMPTION, "-" }` ohne `version`, ohne `inventory` | übergebene Kennung steht in `id`; Art `TENANT`; Ereignis entfällt |
| B-2 | Gültiger Principal, Ziel verifiziert: eigenes Konto ausnehmen; Konto ausnehmen, für das schon eine Ausnehmung gilt | `FOUR_EYES_VIOLATION`; `EXEMPTION_INVALID`; je `{ ACCOUNT_EXEMPTION, "-" }`, `inventory` mit `EXEMPTED` und `targetId`, ohne `exemptionId` | erfundene UUID als `id`; Kennung der geltenden Ausnehmung in `id`; Entwurf wird abgewiesen |
| B-3 | Aufheben einer gelesenen, beendeten Ausnehmung | `EXEMPTION_STATE_INVALID`; `id` = `exemptionId` | `-` trotz gelesener Ausnehmung |
| B-4 | Zuordnen zweier Einträge, die ganze Anfrage abgewiesen | `{ OBJECT, identity, "-" }` | erste Identität steht in `id` |
| B-5 | Lauf der Bestandsaufnahme ohne Berechtigung anfordern | `{ INVENTORY_RUN, "-" }` | übergebene `targetId` steht in `id` |
| B-6 | `SEC-43`: Quellenlauf ohne Berechtigung anfordern; Quelle mit unbekannter Kennung ändern, freigeben, entfernen | Art nach der Tabelle in `SPEC-366` Nr. 3, `id` `-`, ohne `version` | übergebene Kennung steht in `id` |

### Angriffe auf Quellenkonfiguration und Läufe

`SEC-43` ohne die beiden Teilfälle zu Sperre und Sperrvermerk, die
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) trägt. Die Zellen gehören zum Teil mit dem
Quellenlauf und der Quellenverwaltung und laufen in `make e2e-embedded`; ihr `@spec`-Tag nennt `SEC-43`. Den Lauf des
ganzen Katalogs in beiden Kompositionen trägt
[slice-518](slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md). Jede Abweisung ändert nichts und
ist auditiert; den Objektbezug belegt B-6.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| F-1 | Freigabe einer geänderten Quellenkonfiguration durch den Vorschlagenden und seinen zweiten Principal; Freigabe eines angehaltenen Laufs durch den Anfordernden und seinen zweiten Principal | je `FOUR_EYES_VIOLATION`; bisherige Konfiguration wirkt weiter, der Lauf bleibt `HELD` | Vergleich allein des Principals; Prüfung allein bei der Konfiguration |
| F-2 | P ändert die Quelle, Q gibt sie frei; der erste und ein späterer Lauf liefern beiden je eine Vorgesetzte, ein Attribut mit zusätzlichen Rechten und ein Abgleichsmerkmal | in beiden Läufen bleiben die Werte von P und Q unverändert und sind `HELD_BACK`, übrige wirken | Beteiligte allein im ersten Lauf geprüft; allein der Vorschlagende geprüft |
| F-3 | Freigabe eines angehaltenen Laufs nach Ablauf der Haltefrist | `SOURCE_RUN_STATE_INVALID`, nichts angewandt | Frist allein von der Zeitsteuerung geprüft |
| F-4 | Principal mit Leserecht an Objekt und Attribut setzt über den Objektport das Korrelationsmerkmal einer fremden Identität ohne Erlaubnis und das der eigenen mit Erlaubnis; die Policy zeichnet die Fragen auf | `ACCESS_DENIED`; `FOUR_EYES_VIOLATION`; `attribute.write` für das Merkmal trägt `explicit` (`SPEC-383` Nr. 4 d), `SPEC-365` Nr. 4), `attribute.read` nicht | Schutz des Merkmals entfällt; Personenvergleich entfällt; `explicit` fehlt an der Frage |
| F-5 | Geführtes Attribut einer verknüpften Identität ändern über Objektport (mit Leserecht an Objekt und Attribut), `APPLY_COMMAND` und Regel; dazu derselbe Wert | je `ATTRIBUTE_SOURCE_MANAGED`; der gleiche Wert ist zulässig | je Weg: Wächter nicht gerufen |
| F-6 | Vorschlagen, freigeben, Lauf anfordern, Lauf freigeben, Quelle entfernen: ohne Erlaubnis; Freigaben ohne aktive Personenidentität | je `ACCESS_DENIED`; `IDENTITY_CONTEXT_MISSING` | je Handlung eine ausgelassene Prüfung |

### Ausnehmungsschutz bei bestätigter Zuordnung

Aus slice-315 übernommen (Code-Review Teil B, F-4). Voraussetzung ist, dass
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) in `done/` liegt; er bringt den
Ausnehmungsschutz und die zugehörige Spezifikation nach `main`. Die Kennungen A-n sind die seiner Tabelle in §3.
„Nicht vergleichbar“, „Wert-Treffer“ und „fremde Ausnehmung“ haben die dortige Bedeutung. Jede Zelle hat einen nicht
verwalteten Fund mit bestätigter Zuordnung; steht der Zuordnung die Ausnehmung schon beim Bestätigen im Weg, entsteht
die Ausnehmung bzw. ihr Vermerk danach im Testaufbau. Geprüft werden der Code am Auftrag und der `reasonCode` im
Audit.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| A-3, bestätigt | fremde Ausnehmung nicht vergleichbar, je ohne und mit abweichender Vergleichskennung | kein schreibender Aufruf, `QUARANTINED` mit `OPERATION_UNSUPPORTED` | `ungeklärt` als `trifft nicht` gewertet |
| A-10, bestätigt | Wert-Treffer | kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION` | Wert-Treffer an nicht verwaltetem Konto als `trifft nicht` gewertet |
| A-17, bestätigt | Abgleichswert des Funds nicht bestimmbar, fremde Ausnehmung mit gleicher Vergleichskennung | kein schreibender Aufruf, keine Übernahme, `QUARANTINED` mit `MATCH_VALUE_UNDETERMINED`, im Audit derselbe Code | nicht bestimmbarer Wert als nachweislich fehlend gewertet |
| A-19, bestätigt | Ausnehmung des Funds allein mit Suchwert der Kennung, je aus dem Fachbestand und aus einem wiederangewandten `SET`; `matchKey` liefert `UNAVAILABLE`; dazu Änderung und Anlage an anderen Konten | am ausgenommenen Konto kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION`; die anderen regulär `VERIFIED` | bestätigte Zuordnung vor der Ausnehmung ausgewertet bzw. Ausnehmung ohne `MATCH`-Suchwert übergangen |

Die Anteile derselben Zellen mit automatischer Erstübernahme und A-13 trägt
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md).

### Zurückhaltung mit anderer Kennung und Frist der Ausnehmung

Aus slice-315 übernommen (Code-Review R8). Kein Hauptcode legt heute eine Zurückhaltung an. Nach einem Restore kann die
Ablage zur selben Angabe (Objekt und Name) eine Zurückhaltung H1 nennen, während der Stand H0 führt. Der eindeutige
Index lässt nur eine zu; ohne Zusammenführen scheitert der Start. Das Zusammenführen nach `SPEC-362` Nr. 6 f) entsteht
deshalb zusammen mit dem ersten Schreiber von Zurückhaltungen, nie danach. Beim Anwenden wirken je Angabe zuerst alle
`CLEAR`, dann die `SET`. Bei der Art `create` bestimmen Quelle, `keyId` und Suchwert dieselbe Angabe, nicht Objekt und
Name (`SPEC-362` Nr. 6 f)).

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| Q-7 | H0 im Stand; die Ablage nennt `CLEAR` H0 und `SET` H1 zur selben Angabe, `markId` von H1 je kleiner und größer als die von H0 | allein H1 besteht, nichts steht zur Ablage aus | ein Durchgang in Ablagereihenfolge statt zweier | Unit, Integration |
| Q-8 | wie Q-7 ohne `CLEAR`; H0 und H1 nennen verschiedene Personen | allein H0 mit allen Personen; `SET` H0 und `CLEAR` H1 stehen aus; ein zweiter Start ändert nichts | Personen von H1 nicht übernommen bzw. H1 nicht beendet | Unit, Integration |
| Q-9 | nach Q-8 endet H0 regulär; neuer Start | keine Zurückhaltung zu der Angabe | `ClosedMark` bzw. `CLEAR` von H1 weggelassen | Unit, Integration |
| Q-10 | wie Q-7 und Q-8 für die Art `create`: H0 und H1 mit gleicher Quelle, `keyId` und gleichem Suchwert; dazu je ein H1 mit anderer Quelle und mit anderem Suchwert | bei Gleichheit wie Q-7 bzw. Q-8; sonst bestehen beide | Vergleich für `create` ausgelassen bzw. ohne Quelle | Unit, Integration |
| P-2 | `exempt` mit einem `until`, das nach dem Kürzen auf Mikrosekunden gleich oder vor `now` liegt, ungekürzt danach; dazu eines eine Mikrosekunde nach `now` | das erste ist `EXEMPTION_INVALID` ohne Datensatz und `SET`; das zweite gelingt, und Datensatz und Ablage führen den gekürzten Wert | Prüfung gegen `now` vor dem Kürzen | Unit |

### Austritt aus einem Quellenlauf

Der Austritt aus einem Lauf ist ein eigener Weg zu einem Ruheeintrag (`SPEC-340` Nr. 1, `SPEC-402` Nr. 7 g)). Den
Schreiber und die übrigen Wege belegt
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) mit RU-1 bis RU-6.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| RU-7 | ein Lauf meldet den Austritt einer Identität mit `identity_manager` als Quelle und als Ziel | je Relation ein Ruheeintrag; die Kantenmenge ihrer Quelle enthält die `causes` des Laufs | der Lauf setzt den Zustand am Austritt aus slice-623 vorbei; er übergibt andere `causes` als am Übergang | Unit |

### Sperre des Mandanten während der Bestandsaufnahme

`SPEC-301` Nr. 6 a) (1), letzte zwei Sätze. Hebt
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) die Bestandsaufnahme vorher auf die
Bibliothek, trägt sie [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-36).

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| MS-1 | Sperre je (a) zwischen zwei Seiten, (b) nach der letzten Seite, vor Bericht, Ereignissen und Aufträgen; je `SUSPENDED` und `DELETION_PENDING`; danach Aufheben | kein weiteres Lesen; kein Bericht, kein Ereignis, kein Auftrag; nach dem Aufheben beginnt der Lauf von vorn und endet mit genau einem Bericht | Prüfung allein vor dem Lesen; Lauf setzt an der alten Seite fort | Unit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), für den Teil mit der Bestandsaufnahme:

- Der Nachtrag des Architects gilt auf `main`: Das Löschen einer Identität entfernt offene und vollzogene Zuordnungen,
  regulär und bei der Wiederanwendung, mit `BES-E2E-055`.
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/`.
- [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) liegt in `done/`:
  L-3 und der zweite Lauf von `BES-E2E-055` initialisieren auch mit `RestoreNotice`.
- Der Architect hat die zweite Zuordnung derselben Identität im selben Ziel festgelegt. `iam_account_adoption` hat den
  Schlüssel aus `target_id` und `identity_id`, und die vollzogene Zuordnung bleibt bestehen. Eine zweite entsteht beim
  Ablösen eines verschwundenen Kontos (`SPEC-364` Nr. 2 a)) und nach verifiziertem Löschen mit anschließendem
  `REACTIVATE` (`SPEC-225` Nr. 6). Zu klären: Ersetzt sie die alte, und wann; was geschieht mit den `causes` der
  alten; was gilt, wenn der neue Auftrag vor der Bestätigung endet. Der Planner trägt danach die Zellen in §3 ein.

**Einplanung** (`open` → `next`), für den Teil mit dem Löschworker:
[slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) liegt in `done/`; er legt den
Vertrag `TenantErasureParticipant` an, den die Spezifikation festlegt
([ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil C).

**Einplanung** (`open` → `next`), für den Teil mit der Mandantenverwaltung:
[slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md) liegt in `done/`; ohne Berechtigungsmodell der
Installation ist jede Aktion der Mandantenverwaltung verweigert (`SPEC-384` Nr. 8). Dieser Teil belegt auch
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Negative (Mandantenverwaltung).
Er zählt abgewiesene Aktionen ohne vorhandenen Mandanten im Zähler aus
[slice-745](../done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) (`SPEC-301` Nr. 4, `SPEC-352`
Nr. 7, `path` `TENANT_ADMINISTRATION`). slice-745 liegt dafür in `done/`; der Weg ist
`TenantRejectionRecorder` (`SPEC-440` Nr. 6 n)), Zellen Z-1 bis Z-9 aus §3.
Der Teil mit der Bestandsaufnahme belegt am Port, was
[slice-748](slice-748-ungueltige-principals-am-driving-port-abweisen.md) am Audit-Entwurf belegt: Nimmt ein ungültiger
Principal (`SPEC-382` Nr. 4) ein Konto aus, folgt `ACCESS_DENIED` mit genau einem Ereignis `REJECTED` und `actor`
`{ system, invalid-principal }`, ohne `inventory` (Unit; rote Mutation: `inventory` mit `EXEMPTED` gesetzt; Ereignis
entfällt); den Objektbezug nennen B-1 bis B-5 aus §3.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) liegt in `done/`, und §3 nennt
höchstens zwei der drei Gegenstände aus dem Ziel; sonst zerlegt der Planner vorher, die Teile übernehmen die
Positionen aus **Bezug**, und die Zuordnungstabelle in slice-490 §3 zieht ihren Träger nach. Der Teil mit der
Mandantenverwaltung ruft beim Anlegen in derselben Transaktion die Operation aus
[slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md), die geltende TLS-Abweichungen in die
Kette des neuen Mandanten schreibt (`SPEC-267` Nr. 11 f); Zellen T-1 und T-2 aus §3). Bei einem Schnitt übernimmt der
Teil mit dem Löschworker die Bindung an 564, die vollständigen Zustands- und Signalnachweise aus §2 und M-1 bis M-12.
Der Teil mit der Quellenverwaltung übernimmt auch `SourcePort.remove`, die Einheitsfälle zu `Link` und `Protection`
mit ihren roten Gegenproben, SEC-53 (m) mit seinem Gegenfall sowie B-6 und F-1 bis F-6 (`SEC-43`). Der Teil mit der
Bestandsaufnahme übernimmt die Zellen L-1 bis L-7, S-1 und S-2, B-1 bis B-5, die Zellen des Ausnehmungsschutzes und P-2
aus §3, der Teil mit dem Quellenlauf RU-7; er startet erst, wenn
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) in `done/` liegt. Der Teil mit der Bestandsaufnahme
übernimmt auch den vierten und fünften Fall von `BES-E2E-009` und, was
[slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) aus den ersten drei nicht ausführen kann, je
mit `changedBy` beim Entfernen und Wiederholen. Q-7 bis Q-10 übernimmt der Teil, der als erster eine Zurückhaltung
schreibt; das ist der Quellenlauf. `QUE-E2E-055` braucht das produktive Löschen und Entknüpfen und läuft deshalb in
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Der Teil mit den Positionen des
Keycloak-Connectors startet erst, wenn slice-462 (`IdentityPort`) und slice-508 (Zugriffsanfragen) in `done/` liegen;
der Teil mit den beiden Audit-Positionen erst, wenn der Slice in `done/` liegt, der das Aufbewahrungsverfahren baut
(heute slice-514).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 wächst im Lauf um ein Modul außerhalb
  der genannten.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Spezifikation nennt keinen Fehlercode, wenn das Ziel beim Lesen des Kontos in Vorschau, Zuordnen und Ausnehmen
  nicht antwortet, und keinen, wenn der Selbstausschluss beim Ausnehmen nicht prüfbar ist (SPEC-364 Nr. 5 f)); vor dem
  Bau legt ihn der Architect fest. — **Ausgang:** bei der Closure.
- Der Löschlauf entfernt die Belegungen der Betreiberbindungen (`SPEC-301` Nr. 5 b), `SPEC-357` Nr. 2 a));
  `eraseTenant` erreicht sie nicht. Die Spezifikation nannte keinen Vertrag in `blf-api` dafür. — **Ausgang:**
  entfallen: `TenantErasureParticipant` steht in der Spezifikation
  ([ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil C), M-5 bis M-11
  prüfen ihn.
- Drei Gegenstände sind mehr, als ein Lauf trägt; der Start verlangt die Zerlegung (§4). — **Ausgang:** bei der Closure.
- Die Positionen des Keycloak-Connectors und die Audit-Positionen hängen an fremden Slices (slice-462, slice-508,
  slice-514); der Start nennt sie. — **Ausgang:** bei der Closure.
- Die zweite Zuordnung derselben Identität im selben Ziel stößt auf den Schlüssel der alten (§4). — **Ausgang:** bei
  der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert IAM-Module, einen
Quell-Adapter und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
