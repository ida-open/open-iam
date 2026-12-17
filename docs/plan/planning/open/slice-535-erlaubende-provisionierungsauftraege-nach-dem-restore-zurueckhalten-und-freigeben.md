# Slice slice-535: Erlaubende Provisionierungsaufträge nach dem Restore zurückhalten und freigeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bis i),
„Boundary (offener Auftrag)“, „Boundary (Wiederanlaufsperre und Freigabe)“, „Boundary (gemischter Auftrag und Felder)“,
„Boundary (Neustart ohne Restore)“, „Boundary (Restore ohne Angabe)“, „Negative (Freigabe)“ · Folgeänderungen:
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (zurückgehaltener Auftrag als eigener Zustand),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Restore-Angabe),
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
(Abfrage der zurückgehaltenen Aufträge),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) (Freigabe für die eigene Person) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) (mit der Folge-ADR aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md)),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 (Zustand *zurückgehalten*: Kennung, Übergänge, Port) · `SPEC-428` Nr. 3 d)
und h), Nr. 6 · `SPEC-383` (Aktion der Freigabe, „noch nicht festgelegt“) · `SPEC-348` Nr. 1 (entscheidende Handlung) ·
`SPEC-382` Nr. 5 · `SPEC-532` (Signaturstand) · `ARC-043` (Diagramm und Absatz) · Ablauf R4b und R9 — geändert allein in
Liefer-Punkt 1 durch den Architect.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach einem Restore mit Restore-Angabe hält das Framework in jedem Mandanten jeden erlaubenden
Provisionierungsauftrag zurück, führt einschränkende Operationen sofort aus, meldet die zurückgehaltenen Aufträge, macht
sie berechtigt abfragbar und gibt sie auf die Freigabe des Security Officers frei; vorher legt der Architect den Zustand
und die Freigabe fest.

**Herkunft:** Lastenheft 0.102.0, angenommener Antrag [CR — Einschränkungen überdauern den
Restore](../../cr/CR-einschraenkungen-ueberdauern-den-restore.md); zweiter Teil nach
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md). Die
Spezifikation hat die geschlossene Zustandsmenge geöffnet (Historie-Zeile vom 2026-12-17: „zurückgehaltener Auftrag als
eigener Zustand ohne Worker, Versuch und Quarantäne, gelöst allein durch die Freigabe“); Kennung, Übergänge und Port
legt sie noch nicht fest. Die Nachschau des Spec-Reviews vom 2026-12-17 übergibt diesem Slice N-1 und N-2.

Bestand am Basis-Commit `6fbf9d408`: `ProvisioningOrderState` in `ProvisioningOrders.kt` (`open-iam-api`) und
`OrderState` in `ProvisioningOrder.kt` (`open-iam-provisioning`) kennen den Zustand nicht; ein neuer Wert ändert den
Signaturstand nach `SPEC-532`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Einschränkungsprotokoll und sein Anwenden —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); die Stelle der
  Sperre in der Initialisierung legt dessen Folge-ADR zu
  [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) fest.
- Die Sperre der fachdomänenunabhängigen Provisionierung je Fachdomäne
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und l)) —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); die IAM-Provisionierung behält
  nach [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) die Sperre dieses
  Slice.
- Die Sperre externer Freigaben
  ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f)) und die
  Bestätigung der Vertrauensstände
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c)) — andere
  Gegenstände in [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) und
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md).
- Die Transportabbildung von Abfrage und Freigabe über HTTP — die Referenzanwendung bindet die Ports in
  `wave-007-kompositionen`.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festlegungen des Architects vor dem Code**, als eigener Commit mit Historie-Zeile, mit ADR und `Schärft:`, wo
      eine Entscheidung Architektur-Wirkung hat. Jede Frage hat eine Antwort:
      - a) **Zustand:** Kennung in `SPEC-119` Nr. 3, Übergänge hinein (bei Restore-Angabe, bei Entstehen bis zur
           Freigabe) und hinaus (Freigabe, Verwerfen), Port und Lease; der gemischte Auftrag: einschränkende Operationen
           laufen, die erlaubenden warten, Erfolg erst nach ihnen (Nachschau N-1, auch der Satz der Sicht „Einen
           zurückgehaltenen Auftrag übernimmt kein Worker“).
      - b) **Verwerfen:** ob und wie ein zurückgehaltener Auftrag beim Löschen seiner Identität
           ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary
           (Löschumfang)“), seines Mandanten ([LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)
           c)) oder seines Ziels verworfen wird, statt „allein die Freigabe löst ihn“ (Nachschau N-2).
      - c) **Erlaubend:** Merkmal je Operation nach
           [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), auch für
           Felder nach [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e), und wo der
           Connector-Vertrag ([ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md)) es trägt.
      - d) **Freigabe und Abfrage:** Aktion in `SPEC-383`, entscheidende Handlung in `SPEC-348` Nr. 1, Ausnahme für
           Aufträge zur Person des Freigebenden
           ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)), Audit der
           Freigabe und der abgewiesenen Freigabe, Meldung je Mandant, Abfrage mit Ziel, Identität, Operationen und
           Zeitpunkt, nur Daten des Mandanten.
      - e) **Fälle:** Szenarien zu den Kriterien in Bezug und zu
           [LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e), Zeilen der
           Rückverfolgbarkeitstabelle; Sicht `ARC-043` und R9.
- [ ] **Zurückhalten:** neuer Zustand in `ProvisioningOrderState` und `OrderState`, Signaturstand, `OrderProcessor` hält
      erlaubende Operationen nach Festlegung a) und c) zurück, führt einschränkende aus, verbraucht keine Wiederholung
      und quarantäniert nicht; Fälle in `make test` und im Vertrag des Testkits (`ProvisioningOrderContract`), dazu
      „Boundary (Neustart ohne Restore)“ und „Boundary (Restore ohne Angabe)“.
- [ ] **Freigabe und Abfrage:** Freigabe durch den Security Officer mit Policy und Bedingung nach
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), die Ausnahme für die
      eigene Person, Audit, Abfrage berechtigt und mandantengetrennt; Fälle zu „Boundary (Wiederanlaufsperre und
      Freigabe)“ und „Negative (Freigabe)“.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Festlegungen und vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Zurückhalten entfernt, gemischter Auftrag ganz
      zurückgehalten, Wiederholungszähler beim Zurückhalten erhöht, Freigabe ohne Prüfung der Systemrolle, Ausnahme für
      die eigene Person entfernt, Mandantenfilter der Abfrage entfernt; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen aus
      Liefer-Punkt 1 bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst die Festlegungen (Liefer-Punkt 1) als eigener Commit mit Spec-Review, dann Matrix und Satztabelle
hier, dann Code. Die Tabelle nennt die Dateien nach dem Stand vor der Festlegung; streicht oder ergänzt sie Zeilen, ist
das eine Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | Liefer-Punkt 1, Stellen nach **Berührte Spec-Stellen**, Historie-Zeile |
| `docs/plan/adr/` und ADR-Index | neu, falls nötig | ADR mit `Schärft:` für Zustand und Port der Freigabe |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt` | update | Wert von `ProvisioningOrderState`, Abfrage und Freigabe (Festlegung a) und d)) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt` | update | `OrderState` und Übergänge |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` | update | Zurückhalten und Teilausführung |
| `blf/adapters/driven/blf-persistence-postgresql/` (neutrales Schema, DDL) | update, falls der Zustand gespeichert wird | Spalte bzw. Wert des Zustands |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | update | Vertragsfälle des Zustands |
| Testdateien in `open-iam-provisioning` und `open-iam-testing` | neu / update | Kriterien in **Bezug** |
| `iam/ports/open-iam-api/src/test/java/…/JavaCallersTest.java` (`JAV-01`) | update | Java-Aufruf neuer Operationen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Initialisierung | mit Restore-Angabe · ohne (Neustart) · Restore ohne Angabe |
| Herkunft des Auftrags | offen im Sicherungsstand · entstanden bis zur Freigabe · nach der Freigabe |
| Operationen | allein einschränkend · allein erlaubend · gemischt · allein andere Attribute · Feld mit abgeleiteter Anmeldung |
| Freigebender | Security Officer · ohne Systemrolle · ohne Erlaubnis der Policy · Person des Auftrags |
| Gegenstand | Identität, Mandant, Ziel vorhanden · gelöscht bzw. entfernt |
| Ablage | erreichbar · nicht erreichbar (Sperre gilt auch ohne Ablage) |

Paare mit Rangfolge: gemischter Auftrag × Zurückhalten (Entzug zuerst); Freigebender × Person des Auftrags (bleibt
zurückgehalten); Initialisierung × Herkunft.

Messbefehl für den Bestand: `grep -n 'enum class'
iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt
iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-005-iam` ist eröffnet (`ls docs/plan/planning/wave-005-*.md` hat
einen Treffer auf `main`), und die Folge-ADR zu
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) steht auf
`Accepted` (ADR-Index). Kein Slice in `in-progress/` nennt in seiner §3 `OrderProcessor.kt` (`grep -l OrderProcessor.kt
docs/plan/planning/in-progress/*.md` ohne Treffer).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Festlegung c) verlangt eine Änderung am Connector-Vertrag nach
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), die jeder Connector umsetzen muss; dann trägt
  ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Festlegung b) braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) verschiebt nach der Folge-ADR zu
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) womöglich die Zustandsmaschine (`SPEC-119`,
  `ARC-005`, `ARC-043`) in eine BLF-Bibliothek. Der Zustand dieses Slice zieht dann mit um;
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) startet deshalb erst nach diesem
  Slice.
- Ob ein Connector ein Feld als erlaubend erkennt, hängt an der Abbildung je Ziel; ein falsch eingestuftes Feld öffnet
  eine Anmeldung vor der Freigabe. Festlegung c) nennt den Träger der Einstufung.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `open-iam-api`, `open-iam-provisioning`, die Persistenz und `open-iam-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/praezisierung-laesst-lesart-offen` (offen, zwei Belege) — N-1 und N-2 sind diese Klasse,
Festlegung a) und b) schließen sie; `BEO-ALL/eingabepruefung-vor-berechtigung` (offen, zwei Belege) — die Matrix der
Abfrage führt das Paar Recht × Eingabe; `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (verkörpert) —
Liefer-Punkt 1 vor dem Code. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
