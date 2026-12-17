# Slice slice-533: Person und Principals im Berechtigungsbericht nennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) b), e), „Happy Path (Person)“,
„Boundary (Rolle)“, „Boundary (Verantwortung)“, „Boundary (Austritt der Verantwortlichen)“, „Boundary (Leserecht je
Identität)“, „Boundary (ohne Leserecht auf Zuordnungen)“, „Boundary (Pseudonym bei Person)“, „Negative (Mandant)“,
„Negative (Deny-by-default)“, „Negative (gelöschte Identität)“ ·
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) ·
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
(Berichte mit den Personen im Export, Abfrage der Zuordnungen über die Mandantengrenze) ·
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) (Export mit Person und
Principals, ohne Leserecht auf die Zuordnungen, über die Mandantengrenze; Payload-Scanner mit der Zuordnung einer
gelöschten Identität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md)

**Berührte Spec-Stellen:** `SPEC-313` · `SPEC-314` · `SPEC-332` · `SPEC-338` · `SPEC-317` · `SPEC-304`
(`TEN-E2E-008`) · `SPEC-057` (`SEC-34`) — gelesen, nicht geändert; die Festlegungen zu Person und Principals setzt
Liefer-Punkt 1 von [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md). Eine weitere Änderung
ist ein eigener Schritt des Architects.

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

**Ziel:** Abruf und Export der Berechtigungsberichte nennen je Identität ihre Person und die ihr zugeordneten
Principals nach [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e). Aussteller und Kennung
erscheinen nur bei Leserecht auf die Zuordnungen, eine weitere Identität der Person nur bei Leserecht auf ihren
Bericht. Die Pflichtfälle der Governance-E2E und der Mandantentrennungs-E2E zu Person, Principals und Abfrage laufen in
der Basiskomposition.

**Herkunft:** Lastenheft 0.101.0, angenommener Antrag
[CR — Personen im Berechtigungsexport](../../cr/CR-personen-im-berechtigungsexport.md); zweiter Teil des Schnitts,
den [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md) §1 begründet. Die Festlegungen
(`SPEC-313` und die Szenarien) setzt dessen Liefer-Punkt 1; die Abfrage der Zuordnungen, die dieser Slice liest,
baut er ebenfalls.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Bericht selbst, seine Einträge nach `SPEC-313` Nr. 1 bis Nr. 7 und die Governance-E2E in der
  Basiskomposition — [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md); dieser Slice
  ergänzt einen gebauten Bericht und startet erst danach (§4).
- Die Abfrage der Zuordnungen und ihre Festlegungen —
  [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md).
- Die Pflichtfälle in jeder weiteren Komposition
  ([LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) „in jeder weiteren
  Komposition“) — [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) trägt die
  weitere Komposition und die Parität; die Szenarien dieses Slice laufen dort mit, sobald es sie gibt.
- Die Bestätigung des Datenschutzbeauftragten, die nach
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) die Kennungen der Principals
  im Export einschließt — ein Nachweis des Auftraggebers vor der Abnahme, kein Repo-Artefakt.
- Funktionstrennung über Fachdomänen, kombinierte Zugriffswirkung, Stichtagsberichte, Personen über Mandantengrenzen,
  die Verbindung mehrerer Identitäten der Art `PERSON`, ein Abgleich, ob eine Kennung ein Personendatum ist,
  Principals ohne Zuordnung, eine Benutzeroberfläche — Out-of-Scope des Lastenhefts
  ([LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte)) und des Antrags.
- Die Transportabbildung über HTTP (`SPEC-332`) — die Referenzanwendung bindet die Ports in
  `wave-007-kompositionen`; ändert Liefer-Punkt 1 von slice-532 das Schema des Exports, folgt die Abbildung dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Person und Principals im Bericht** (`open-iam-governance`, nach den Festlegungen aus slice-532): je Identität
      die Person (bei `PERSON` sie selbst, bei einer Dienstidentität die benannte Verantwortliche, auch unter
      `SECURITY_HOLD`; ohne Verantwortliche ohne Person und so ausgewiesen); im Bericht nach Identität die Identitäten
      der Person unter der Person zusammengefasst, im Bericht nach Rolle je Zuweisung die Person; eine weitere
      Identität nur mit Leserecht auf ihren Bericht, sonst ohne Spur; Principals mit Aussteller und Kennung nur mit dem
      Leserecht auf die Zuordnungen, sonst ausgewiesen ohne; keine Attribute außer der Kennung für eine Identität, die
      allein als Person oder weitere Identität erscheint; eine Zuordnung zu einer gelöschten Identität erscheint nicht.
      Abruf und Export tragen dasselbe (`SPEC-313` Nr. 5). Das KDoc von `AccessReportPort` in `AccessReports.kt`
      („ohne Zuweisung und ohne Zugriff ist das Ergebnis leer“) folgt der Lesart in `SPEC-313` Nr. 1:
      leer nur, wenn keine weitere Identität ihrer Person erscheint; nach Rolle oder Angebot ohne Einträge.
- [ ] **Fälle in `make test`** entlang der Matrix in §3, im Modul und als Vertragsfälle in `AccessReportContract`,
      gegen Double und Umsetzung: je ein Fall für „Happy Path (Person)“, „Boundary (Rolle)“, „Boundary
      (Verantwortung)“ mit allen drei Stufen, „Boundary (Austritt der Verantwortlichen)“, „Boundary (Leserecht je
      Identität)“ (erster Export ohne Hinweis auf Fehlendes, zweiter mit der Zugriffsverweigerung), „Boundary (ohne
      Leserecht auf Zuordnungen)“, „Boundary (Pseudonym bei Person)“ (weder Pseudonym noch Klartext), „Negative
      (Mandant)“ (P1 in A und B, nur I1), „Negative (Deny-by-default)“ und „Negative (gelöschte Identität)“; dazu die
      bestehenden Kriterien von [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) mit den
      neuen Feldern unverändert grün. `RPT-SC-05` in `AccessReportContract` (KDoc „ohne Zuweisung und ohne Zugriff
      leer“) folgt derselben Lesart, mit einem Gegenfall: Identität ohne Zuweisung, deren weitere Identität der Person
      erscheint, ist nicht leer.
- [ ] **Pflichtfälle der E2E in der Basiskomposition**: die Szenarien, die Liefer-Punkt 1 von slice-532 in `SPEC-317`
      festlegt (Export mit Person und Principals, ohne Leserecht auf die Zuordnungen, über die Mandantengrenze), die
      Erweiterung von `TEN-E2E-008` um die Personen im Export und die Abfrage der Zuordnungen nach
    [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
      und der Payload-Scanner (`SEC-34`) über den Export des ganzen Mandanten (Exporte nach jeder Identität, Rolle und
      jedem Angebot, `SPEC-313` Nr. 5) mit synthetischen Kennungen der Zuordnung einer gelöschten Identität ohne
      Treffer, ausgeführt von einem Aufrufer mit Leserecht auf die Zuordnungen; je mit Gegenprobe
      (entfernter Fall lässt das Target scheitern).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix mit Fällen und jeden Satz von
      [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) b) zweiter Halbsatz und e),
      [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) letzter Satz und der
      Stellen der Spezifikation aus Liefer-Punkt 1 von slice-532 zum Bericht mit Fall, Probe mit Träger oder Ausnahme
      mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Leserecht je Identität übergangen, Leserecht auf die
      Zuordnungen übergangen, Auszeichnung „ohne Verantwortliche“ entfernt, Attribute der weiteren Identität
      mitgegeben, Zuordnung der gelöschten Identität mitgegeben, Mandantenfilter der Principals entfernt; je mit dem
      Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig; `make e2e-report` nennt die neuen Szenarien je Lauf.
- [ ] Signaturstand der Ports nachgezogen, wenn `open-iam-api` sich ändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (`open-iam-api`, Schema des Exports).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Tabelle nennt die Dateien nach dem Stand vor slice-509 und slice-532; ihre Dateinamen im Hauptcode setzt slice-509.
Der Implementer zieht die Zeilen beim Start auf die dann liegenden Namen nach, vor dem ersten Code-Commit; eine neue
Komponente ist eine Planänderung.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/ports/open-iam-api/…/AccessReports.kt` | update | Felder für Person, Principals und die Auszeichnungen nach den Festlegungen zu `SPEC-313` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `iam/application/open-iam-governance/src/main/…/` (Umsetzung von `AccessReportPort` aus slice-509) | update | Ermittlung der Person, Zusammenfassung, Leserecht je Identität, Lesen der Zuordnungen über die Abfrage aus slice-532 mit dem Recht des Aufrufers |
| `iam/testing/open-iam-testing/src/main/…/AccessReportContract.kt` | update | Vertragsfälle der Kriterien aus **Bezug** |
| `iam/testing/open-iam-testing/src/test/…/memory/MemoryAccessReports.kt`, `MemoryAccessReportFixture.kt` | update | Double und Fixture mit Person, Principals, Verantwortung und gelöschter Identität |
| `iam/application/open-iam-governance/src/test/…/` | neu / update | Matrix unten; Vertragslauf gegen die Umsetzung |
| Governance-E2E der Basiskomposition (Ort aus slice-509) | update | neue Szenarien aus `SPEC-317`, Erweiterung `TEN-E2E-008`, `SEC-34` über den Export |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |

**Zustandsraum (vorläufig; die Matrix mit Fällen steht vor dem Code hier). Vor dem Start liest der Planner §2 und
§3 ganz gegen `SPEC-313`, `SPEC-338`, `SPEC-383` und Liefer-Punkt 1 von slice-532:**

| Achse | Stände |
|---|---|
| Recht zum Abruf | `access.report.read` · keines |
| Leserecht je Identität der Person | auf I1 und I2 · nur auf I2 · nur auf I1 |
| Leserecht auf die Zuordnungen | ja · nein |
| Sicht | nach Identität I1 · nach Identität I2 · nach Rolle · Export je Filter · Export des ganzen Mandanten |
| Identitätsart | `PERSON` · Dienstidentität |
| Verantwortliche der Dienstidentität | wirksam · unter `SECURITY_HOLD` · gewechselt (I3) · gelöscht · ausgetreten · Austritt fällig, noch nicht ausgeführt |
| Principals der Identität | keiner · einer · mehrere · einer auch in Mandant B zugeordnet |
| Attribute | ohne Pseudonym · mit pseudonymisiertem Attribut |
| Zuordnung einer gelöschten Identität | keine · vorhanden |
| Mandant des Filters | A · B |

Paare mit Rangfolge, die der Wortlaut setzt: Recht zum Abruf vor allem anderen (ohne Recht nur die
Zugriffsverweigerung); Mandant B vor Leserecht (wie nicht vorhanden); Leserecht je Identität vor Principals und
Zuweisungen der weiteren Identität (ohne es keine Spur, auch ohne Zuweisung); Leserecht auf Zuordnungen × Principals
(ohne es die Person ohne Principals, ausgewiesen); Pseudonym × Sicht (Export nach I1: Pseudonym nach „Boundary
(Pseudonym)“; Export nach I2: weder Pseudonym noch Klartext).

Messbefehl für den Bestand beim Start: `grep -rln 'AccessReportPort' --include=*.kt iam/application referenzanwendung`
und `git ls-files iam/application/open-iam-governance iam/testing/open-iam-testing | grep -c '\.kt$'`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md)
und [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md) liegen in `done/`, gemessen mit
`find docs/plan/planning/done -name 'slice-509-*' -o -name 'slice-532-*'` (zwei Treffer). Dazu haben die Ports, mit
denen die Pflichtfälle Austritt, Sicherheitssperre, Wechsel der Verantwortlichen und Löschen einer Identität
aufbauen, eine Umsetzung in `src/main`: `grep -rlE 'IdentityPort|IdentityLifecyclePort' --include=*.kt
iam/application/*/src/main` nennt eine Klasse, die sie umsetzt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Pflichtfälle der E2E (Liefer-Punkt 3) brauchen einen
  Aufbau, den die Governance-E2E aus slice-509 nicht hat (etwa einen zweiten Mandanten mit demselben Principal oder
  einen Lauf des Payload-Scanners über Exporte). Dann trägt ein eigener Slice die E2E, und dieser behält Liefer-Punkte
  1 und 2.
- `in-progress` → `open` (blockiert): Die Prüfung des Leserechts je Identität verlangt mehr als die Entscheidung über
  `access.report.read` am Objekt des Filters und je weitere Identität der Person (`SPEC-383`), etwa eine Prüfung je
  Zuweisung im Bericht nach Rolle, und die Festlegung aus slice-532 deckt sie nicht. Dann wartet der Slice auf den
  Architect, oder, wenn die Zusage fehlt, auf den Change Request nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Leserecht je Identität kostet Entscheidungen der Policy: `SPEC-383` prüft `access.report.read` am Objekt des
  Filters und im Bericht nach Identität je weitere Identität der Person. „Boundary (Leserecht je Identität)“ verlangt
  diese Prüfung je Identität der Person. Je nach Festlegung kostet das eine Entscheidung der Policy je Identität
  und berührt die Antwortzeit ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)); Rückführung
  nach §4.
- Die Person einer Dienstidentität hängt am Stand der Verantwortung zum Abruf. Unter `SECURITY_HOLD` gilt die
  Verantwortung als nicht wirksam (`ResponsibleView.effective`), die Person bleibt aber. Ein Fall, der beides
  verwechselt, sähe grün aus. Die Matrix trennt die Stände.
- Slice-509 baut die Governance-E2E; liegt ihr Aufbau beim Start anders als hier angenommen, ändern sich Zeilen in
  §3 vor dem Code.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt
`open-iam-api`, `open-iam-governance`, `open-iam-testing` und die Governance-E2E der Basiskomposition.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am
2026-12-17 gesichtet. Treffer: `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert) — deshalb nennt der
Start-Trigger die Ports, die die Fälle aufbauen; `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (verkörpert) —
Liefer-Punkt 2 fährt den Vertrag gegen Double und Umsetzung; `BEO-ALL/pflichtfall-ausserhalb-des-einstiegs-seines-ports`
(offen, ein Beleg) — die E2E-Szenarien gehen über `AccessReportPort` und die Abfrage, nicht über den Speicher;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` und `BEO-ALL/tragende-stelle-ohne-fall` — die Satztabelle in §2. Beim
Start erneut zu sichten.

Alle berührten Sub-Areas GF.
