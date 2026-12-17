# Slice slice-532: Zuordnungen der Principals berechtigt abfragen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j), „Happy Path
(Abfrage)“, „Negative (Abfrage)“, „Boundary (Abfrage, gelöschte Identität)“ ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c) letzter Satz ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) (nur die Festlegungen, Liefer-Punkt 1) ·
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md)

**Berührte Spec-Stellen:** `SPEC-349` Nr. 1 und Nr. 2 (Port, Lesesicht, `principal.link.read`) · `SPEC-346`
(Zuordnung, Schlüssel, Zuordnung einer gelöschten Identität) · `SPEC-313` (Liefer-Punkt 1, für
[slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md)) · `SPEC-314` (Fehlercodes,
Berechtigungen der Governance) · `SPEC-126` · `SPEC-351` (`GET /v1/principal-links`) · `SPEC-317`
(Governance-E2E) · `SPEC-304` (`TEN-E2E-008`) · `SPEC-057` (`SEC-34`) · `SPEC-383` (Ressource von
`access.report.read`) · `SPEC-338` (Verantwortliche, Wegfall, `lost`) · `SPEC-348` (Person nach Nr. 5,
`PrincipalIdentity`) · Rückverfolgbarkeitstabelle der Spezifikation (Zeilen der Authentisierung, der
Berechtigungsberichte, der Dienstidentitäten, der Mandantentrennungs-E2E, der Governance-E2E und des Datenschutzes) ·
`spec/architecture.md` (`ARC-080`, Schichtzeile der Governance, Zusage zu den Berichten) — geändert allein in
Liefer-Punkt 1 durch den Architect. Schon in der Spezifikation, Historie-Zeile „Lastenheft 0.101.0, Personen im
Berechtigungsexport“: Ressource von `access.report.read` am Objekt des Filters und je weitere Identität der Person
(`SPEC-383`), leerer Bericht als Lesart zu „Boundary (leer)“ und e) mit offener Frage an den Operator (`SPEC-313`
Nr. 1), `identityAttributes` einer weiteren Identität der Person leer (Nr. 3), Lesart zum Export des ganzen Mandanten
samt Nachweis mit Leserecht auf die Zuordnungen (Nr. 5), Person in `SPEC-338` Nr. 8.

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

**Ziel:** Ein Principal mit der eigenen Berechtigung zum Lesen der Zuordnungen liest die Zuordnungen seines Mandanten
je Identität und je Principal, mit Aussteller und Kennung, eine Zuordnung zu einer gelöschten Identität ohne beides
und lösbar
([LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j)); vorher legt der Architect
die technischen Festlegungen für diese Abfrage und für Person und Principals im Bericht
([LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)) fest.

**Herkunft:** Lastenheft 0.101.0, angenommener Antrag
[CR — Personen im Berechtigungsexport](../../cr/CR-personen-im-berechtigungsexport.md). Der Gegenstand des Antrags ist
in zwei Slices geschnitten: dieser trägt die Festlegungen für beide und die Abfrage,
[slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md) Person und Principals in Abruf und
Export samt den Pflichtfällen der Governance-E2E. Grund des Schnitts: verschiedene Start-Bedingungen und Module. Die
Abfrage liegt in `open-iam-identity` und hängt an keinem Bericht. Der Bericht liegt in `open-iam-governance`, und
`AccessReportPort` hat dort noch keine Umsetzung, die trägt
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md). Zusammen wären es sechs Liefer-Punkte.

Bestand am Basis-Commit: `SPEC-349` Nr. 1 nennt `PrincipalLinkPort.get(linkId)` und `list(identityId?, cursor,
limit)` mit `issuer?`, `principalId?`, `identityId` und ob die Identität vorhanden ist, Nr. 2 die Berechtigung
`principal.link.read`. Die Richtung „je Principal seine Identität“ hat keine Operation, und
`PrincipalLinkPort` hat in `src/main` keine Umsetzung (gemessen mit `grep -rln 'PrincipalLinkPort' --include=*.kt iam
blf referenzanwendung`: allein `PrincipalLinks.kt` in `open-iam-api`). Gespeichert sind die Zuordnungen in
`open-iam-identity` (`PrincipalRecords.kt`, Schlüssel nach `SPEC-346` Nr. 2).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Person und Principals in Abruf und Export des Berichts — Folge-Slice
  [slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md); er liest die Abfrage dieses Slice.
- Die Pflichtfälle der Governance-E2E und der Mandantentrennungs-E2E
  ([LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
  [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)),
  auch der Fall der Abfrage über die Mandantengrenze — sie laufen in der Governance-E2E der Basiskomposition, die
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) aufbaut;
  [slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md) trägt sie für beide Teile des
  Antrags. Dieser Slice hält die Kriterien an Port und Vertrag in `make test`.
- Die schreibenden Operationen von `PrincipalLinkPort` (Zuordnen, Ändern, Lösen, Zustimmung, `SPEC-346` Nr. 4 und
  Nr. 5) — anderer Gegenstand
  ([LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis h)). Das Lösen einer
  Zuordnung zu einer gelöschten Identität ist hier allein als „kann gelöst werden“ zu belegen: Die Abfrage liefert,
  was der lösende Aufruf braucht (Kennung und `version`); den Aufruf selbst baut dieser Slice nur, wenn die
  Entscheidung in Liefer-Punkt 1 ihn hierher legt.
- Die Transportabbildung über HTTP (`SPEC-351`) — die Referenzanwendung bindet die Ports in
  `wave-007-kompositionen`; Liefer-Punkt 1 legt die Operation fest, dieser Slice baut sie nicht.
- Die Bestätigung des Datenschutzbeauftragten nach
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) — ein Nachweis vor der
  Abnahme durch den Auftraggeber, kein Repo-Artefakt.
- Personen über Mandantengrenzen, Principals ohne Zuordnung — Out-of-Scope des Lastenhefts
  ([LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte)).

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festlegungen des Architects vor dem Code**, als eigener Commit in `spec/specification.md` mit Historie-Zeile,
      mit ADR und `Schärft:`, wo eine Entscheidung Architektur-Wirkung hat (etwa ein neuer Port). Sie decken
      [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j),
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c) und
      [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e), und jede Frage hat eine Antwort:
      - a) **Abfrage:** Operation je Richtung (je Identität, je Principal, ganzer Mandant) — an `PrincipalLinkPort`
        oder an einem eigenen lesenden Port —, Ergebnisform mit Aussteller und Kennung, die Form einer Zuordnung zu
        einer gelöschten Identität (ohne Aussteller und Kennung, als Verweis auf eine nicht vorhandene Identität, mit
        dem, was das Lösen braucht), Seiten nach `SPEC-288`, Transport in `SPEC-351`.
      - b) **Rechte und Reihenfolge:** `principal.link.read` als die eigene Berechtigung nach
        [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c), getrennt von
        `access.report.read`, oder eine neue; Berechtigung vor jeder Eingabeprüfung und vor jeder Aussage über Existenz
        (`SPEC-126`); Fehlercodes je Ausgang (`ACCESS_DENIED`, `SCHEMA_VALIDATION_FAILED`); der Principal eines anderen
        Mandanten verhält sich wie ein Principal ohne Zuordnung, die Identität eines anderen Mandanten wie eine nicht
        vorhandene.
      - c) **Lesen ohne Klartext-Schlüssel:** Wie die Abfrage „je Principal“ über den Schlüssel nach `SPEC-346` Nr. 2
        findet und woher Aussteller und Kennung im Klartext kommen; dass Lesen nichts ändert und kein Audit-Ereignis
        schreibt (oder welches).
      - d) **Bericht** (`SPEC-313`): Felder für die Person je Identität (Kennung der Identität der Art `PERSON`), die
        Zusammenfassung unter der Person im Bericht nach Identität, die Person je Zuweisung im Bericht nach Rolle, die
        Principals je Identität mit Aussteller und Kennung, die Auszeichnung „ohne Verantwortliche“ und „Principals
        nicht ausgewiesen“ (ohne Leserecht auf die Zuordnungen), keine Auszeichnung für ausgelassene Identitäten,
        weitere Identitäten der Person allein mit Kennung; Reihenfolge im Export (`SPEC-313` Nr. 5); die Prüfung des
        Leserechts je Identität der Person; Schema des Exports. Dazu der Person-Begriff des Berichts gegen `SPEC-348`
        Nr. 5: Dort ist die Person einer Dienstidentität das Ziel von `identity_responsible` auch bei `lost` wahr
        (nach Austritt, `SPEC-338` Nr. 5) und ohne Relation sie selbst (nach Löschen); der Bericht verlangt in beiden
        Fällen „ohne Person“, unter `SECURITY_HOLD` und `TEMPORARY_ABSENCE` aber die Verantwortliche. Festzulegen sind
        die Herkunft der Person im Bericht (Erweiterung von `PrincipalIdentity` oder die Daten nach `SPEC-338`; der
        Vergleich bleibt allein bei `PrincipalIdentity`) und ein Feld für den Wegfall, weil
        `responsible { identityId?, effective }` Sperre und Wegfall nicht unterscheidet. Welcher Wegfall: der nach
        [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) (Austritt, `DELETED`,
        Löschen), also `lost` nach `SPEC-338` Nr. 5, nicht der Wegfalleintrag, den `SPEC-338` Nr. 5 auch bei
        Sicherheitssperre und fälligem, noch nicht vollzogenem Austritt schreibt; bei beiden bleibt die Person
        („Boundary (Verantwortung)“, e) „auch während diese Verantwortung nicht wirksam ist“), und die Matrix führt
        den fälligen Austritt als eigenen Stand. Ferner: ob der Bericht nach Angebot (`byOffer`) und der Export mit
        `offerId` Person und Principals nennen —
        [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) bindet sie an Abruf und Export
        nach b) (nach Identität und nach Rolle), d) nennt die Zugriffe aus Angeboten; Kennungen von Principals in einer
        Sicht, die das Lastenheft dafür nicht nennt, berühren
        [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Und die Form einer
        Identität ohne Eintrag: `AccessReportEntry` steht je Zuweisung bzw. Zugriff, eine weitere Identität erscheint
        mit ihren Principals aber „auch ohne Zuweisung“; die Form muss sie samt Principals tragen und mit der Lesart
        zu „Boundary (leer)“ in `SPEC-313` Nr. 1 übereinstimmen, auch nach der Antwort des Operators.
      - e) **Fälle:** neue Szenarien in `SPEC-317`, `TEN-E2E-008` in `SPEC-304` und `SEC-34` in `SPEC-057` für die
        Kriterien der drei Anforderungen und die Pflichtfälle von
        [LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e), dazu die Zeilen der
        Rückverfolgbarkeitstabelle (`SPEC-280`), auch die zu
        [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
    [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
        [LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) und
        [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
      - f) **Bedrohung:** die Offenlegung von Aussteller und Kennung über Abfrage, Export, Fehlerantwort, Log und
        Mandantengrenze im Bedrohungsregister nach
        [MR-004](../../../../harness/conventions/MR-004-bedrohungsregister.md) — `THR-035` erweitert oder eine neue
        Kennung, mit Ausgang; dazu in
        [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)
        (Proposed) die Zeile zu `THR-035` mit „Warum tragbar“ und Trigger, weil ein weitergegebener Export jetzt
        Kennungen von Principals tragen kann, auch eine E-Mail-Adresse.
      - g) **Sicht:** `ARC-080`, die Schichtzeile von `ARC-077` bis `ARC-080` (über welchen Vertrag
        `open-iam-governance` die Zuordnungen liest) und die Zusage zu den Berechtigungsberichten in der Tabelle der
        Sicherheitszusagen von `spec/architecture.md` nennen Person und Principals.
      - h) **Komposition ohne Identitäten:** was der Bericht zu Person und Principals nennt, wenn die Identitäten
        nicht eingebunden sind (`SPEC-348` Nr. 3, `LIB-E2E-002`).
      Jede verworfene Alternative steht mit Grund in der ADR oder neben der Festlegung.
- [ ] **Abfrage der Zuordnungen** in `open-iam-identity` nach der Festlegung a) bis c), mit Fällen in `make test`
      entlang der Matrix in §3: „Happy Path (Abfrage)“ (Zuordnungen von I1 sind P1 und P2, die von P3 ist I2);
      „Negative (Abfrage)“ (ohne Berechtigung die eindeutige Zugriffsverweigerung, auch mit ungültiger Eingabe, ohne
      Daten; ein Principal von B aus A wie ohne Zuordnung, ohne Daten von B); „Boundary (Abfrage, gelöschte
      Identität)“ (P4 ohne Aussteller und Kennung, als Verweis auf eine nicht vorhandene Identität, lösbar mit den
      gelesenen Angaben). Dazu: Lesen ändert nichts (Bestand und Audit vor und nach dem Lesen gleich), und
      `access.report.read` allein öffnet die Abfrage nicht.
- [ ] **Vertrag der Abfrage im Testkit** (`open-iam-testing`): Vertragsfälle der Kriterien gegen das Testdouble und
      gegen die Umsetzung in `make contract-test`, damit
      [slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md) den Bericht gegen das Double
      bauen kann.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Festlegungen und vor dem ersten Code-Commit die Matrix
      und jeden Satz von [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j),
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c) letzter Satz und der
      neuen Stellen der Spezifikation zur Abfrage mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Berechtigungsprüfung entfernt, Mandantenfilter
      entfernt, Aussteller und Kennung bei gelöschter Identität geliefert, `access.report.read` statt
      `principal.link.read` geprüft; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `open-iam-api` sich ändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt eine
      neue Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen aus Liefer-Punkt 1
      bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor dem Code;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (`open-iam-api`).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Reihenfolge: erst die Festlegungen (Liefer-Punkt 1) als eigener Commit mit Spec-Review, dann Matrix und Satztabelle
hier, dann Code. Die Tabelle nennt die Dateien nach dem Stand vor der Festlegung; streicht oder ergänzt sie Zeilen,
ist das eine Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Liefer-Punkt 1: `SPEC-349`, `SPEC-346`, `SPEC-313`, `SPEC-314`, `SPEC-351`, `SPEC-317`, `SPEC-304`, `SPEC-057`, Rückverfolgbarkeitstabelle, Historie-Zeile |
| `docs/plan/adr/` und ADR-Index | neu, falls nötig | ADR mit `Schärft:`, wenn die Abfrage einen eigenen Port bekommt oder der Schlüssel nach `SPEC-346` Nr. 2 anders gelesen wird |
| `iam/ports/open-iam-api/…/PrincipalLinks.kt` | update | Operation je Principal und Form der Zuordnung einer gelöschten Identität, nach Festlegung a) (oder neue Datei des lesenden Ports) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `iam/application/open-iam-identity/…/identity/PrincipalRecords.kt` | update | Lesen je Identität, je Principal und für den Mandanten aus den gespeicherten Zuordnungen |
| `iam/application/open-iam-identity/…/identity/` (lesende Umsetzung, Name nach Festlegung) | neu | Berechtigung `principal.link.read` vor Eingabe und Existenz, Mandantenfilter, Form der gelöschten Identität |
| `iam/testing/open-iam-testing/src/main/…/` (Vertrag der Abfrage) | neu | Vertragsfälle nach „Happy Path (Abfrage)“, „Negative (Abfrage)“, „Boundary (Abfrage, gelöschte Identität)“ von [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) |
| `iam/testing/open-iam-testing/src/test/…/memory/` (Double der Abfrage), `MemoryContracts.kt` | neu / update | Testdouble und sein Vertragslauf |
| `iam/application/open-iam-identity/src/test/…/` (Fälle der Abfrage) | neu | Matrix unten; Vertragslauf gegen die Umsetzung |
| `iam/ports/open-iam-api/src/test/java/…/JavaCallersTest.java` (`JAV-01`) | update, falls eine Operation hinzukommt | Java-Aufruf der neuen Operation |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |

**Zustandsraum (vorläufig; die Matrix mit Fällen steht nach Liefer-Punkt 1 hier):**

| Achse | Stände |
|---|---|
| Recht des Aufrufers | `principal.link.read` · allein `access.report.read` · keines |
| Richtung | je Identität · je Principal · ganzer Mandant |
| Mandant des Gegenstands | eigener (A) · anderer (B) · in A und B zugeordneter Principal |
| Identität | vorhanden · gelöscht mit fortbestehender Zuordnung |
| Principal | zugeordnet · ohne Zuordnung |
| Eingabe | gültig · ungültig (Rangfolge: Berechtigung vor Eingabe, `SPEC-126`) |

Paare mit Rangfolge: Recht × Eingabe (ohne Recht immer `ACCESS_DENIED`, auch bei ungültiger Eingabe); Recht × Mandant
(ohne Recht keine Aussage über B); Mandant × Principal (Principal von B wie ohne Zuordnung).

Messbefehl für den Bestand vor dem Code: `grep -rln 'PrincipalLinkPort' --include=*.kt iam blf referenzanwendung` und
`git ls-files iam/application/open-iam-identity iam/testing/open-iam-testing | grep -c '\.kt$'`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-005-iam` ist eröffnet: Ihre Welle-Datei liegt flach unter
`docs/plan/planning/` auf `main` (`ls docs/plan/planning/wave-005-*.md` hat einen Treffer). Dazu nennt
kein Slice in `in-progress/` in seiner §3 `PrincipalLinks.kt` oder `PrincipalRecords.kt`, gemessen mit
`grep -l 'PrincipalLinks.kt\|PrincipalRecords.kt' docs/plan/planning/in-progress/*.md` (kein Treffer). Der
Commit der Festlegungen (Liefer-Punkt 1) ist der erste Commit nach dem Start.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Festlegung c) verlangt eine Änderung an der Ablage der
  Zuordnungen, etwa Aussteller und Kennung im Klartext neben dem Schlüssel nach `SPEC-346` Nr. 2, mit neuem
  neutralem Schema und DDL in `blf-persistence-postgresql`. Dann trägt ein eigener Slice die Ablage, und dieser behält
  die Abfrage.
- `in-progress` → `open` (blockiert): Festlegung a) legt die Abfrage an `PrincipalLinkPort`, dessen schreibende
  Operationen in `src/main` keine Umsetzung haben, und eine Umsetzung allein der lesenden ist nach der Festlegung nicht
  zulässig. Oder eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; dann wartet der Slice auf den
  Change Request nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ob die Ablage Aussteller und Kennung jeder Zuordnung einer vorhandenen Identität im Klartext lesbar hält, ist
  nicht festgelegt. Gemessen am Basis-Commit: Das Referenzschema
  `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/module/open-iam-identity.yaml`
  führt in `iam_principal_link` neben `principal_key` die Spalten `principal_pair` (JSON, ohne Pflicht),
  `principal_pair_lookup` und `person_id`. Festlegung c) sagt, welche davon die Abfrage liest; verlangt sie eine
  Änderung der Ablage, gilt die Rückführung nach §4.
- Liefer-Punkt 1 legt auch die Festlegungen für
  [slice-533](slice-533-person-und-principals-im-berechtigungsbericht-nennen.md) fest, bevor
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) den Bericht gebaut hat. Ändert
  slice-509 `SPEC-313` danach, kann die Festlegung zur Person veralten; das Spec-Review von slice-509 liest sie mit.
- Die Reihenfolge Berechtigung vor Eingabe ist im Bestand schon zweimal verfehlt
  (`BEO-ALL/eingabepruefung-vor-berechtigung`, offen); die Matrix führt das Paar Recht × Eingabe.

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
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `open-iam-api`, `open-iam-identity` und `open-iam-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am
2026-12-17 gesichtet. Treffer: `BEO-ALL/eingabepruefung-vor-berechtigung` (offen, zwei Belege) — als Risiko in §6
und als Paar Recht × Eingabe in §3; `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (verkörpert) —
deshalb Liefer-Punkt 1 vor dem Code; `BEO-ALL/spec-commit-nach-dem-review` (verkörpert) — das Spec-Review folgt dem
Commit der Festlegungen; `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (verkörpert) — Liefer-Punkt 3 fährt den Vertrag
gegen Double und Umsetzung. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
