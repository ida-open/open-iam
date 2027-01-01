# Slice slice-575: Gemeinsames Zielsubjekt zweier Paare bei Kubernetes und Azure RBAC festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) q) (kein Auftrag nimmt die
Änderung eines anderen zurück), a), n) ·
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele)
(Kubernetes RBAC, Azure RBAC) ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
(ein Konto, das zwei Identitäten trifft) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md).

**Berührte Spec-Stellen:** `SPEC-676` Nr. 1 f) · `SPEC-450` Nr. 2 c), Nr. 5, Nr. 6 a) und Nr. 8 · `SPEC-365` Nr. 2 und
Nr. 4 f) · `SPEC-137` Nr. 12 · `SPEC-452` Nr. 2 b) und e), Nr. 3 · `SPEC-363` Nr. 7, `SPEC-357` Nr. 7, `SPEC-225` Nr. 7
b), `SPEC-674` Nr. 4 a), `SPEC-675` Nr. 3 a) (gelesen; geändert allein, wenn die Festlegung es verlangt) · `ARC-053`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für Ziele ohne eigene Konten (Kubernetes RBAC, Azure RBAC) sagt die Spezifikation, was gilt, wenn zwei Paare
dasselbe Zielsubjekt betreffen, und jeder unterscheidbare Fall hat einen Pflichtfall mit Bau-Träger. Welche Lösung gilt,
entscheidet der Architect; dieser Plan legt keine fest.

**Herkunft:** P-3 der
[Nachschau R3](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md) zu
[slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md), dort §7 „P-3, offen“;
[Beobachtung](../observations/BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle/observation.md).

**Befund am Text** (Stand `3ed157878`; aus dem Text abgeleitet, nicht getestet, kein Connector für diese Ziele gebaut):

- `SPEC-676` Nr. 1 f) setzt voraus, dass eine Ressource der Fachdomäne `iam` genau einen Bedarf hat, den ihres Paars.
- In Zielen ohne eigene Konten benennt `matchValue` das Subjekt, und anlegen heißt, seine Zuordnungen setzen
  (`SPEC-450` Nr. 6 a)). Der Wert kommt aus einem Quellattribut; `SPEC-452` Nr. 2 b) verlangt dafür keine
  Eindeutigkeit, `SPEC-363` Nr. 7 stuft ein Konto, das mehr als eine Identität trifft, in der Bestandsaufnahme als
  `AMBIGUOUS` ein. Eine Regel für den Auftrag folgt daraus nicht.
- `assignments` ist die vollständige Menge der verlangten Zuordnungen; der Connector entzieht jede andere aus der
  Positivliste (`SPEC-450` Nr. 2 c)). Die Menge bildet `SPEC-452` Nr. 2 e) je Subjekt aus dessen Berechtigungen.
- `SPEC-365` Nr. 2 d) schließt ein für ein anderes Paar verwaltetes Objekt von der Erstübernahme aus, e) weist sonst mit
  `SCOPE_VIOLATION` ab. Nach dem letzten Absatz von Nr. 2 ist ein Subjekt in diesen Zielen aber allein dann vorhanden,
  wenn es eine nicht nachweislich vom System angelegte Zuordnung trägt und kein `account` führt. Ob d) und e) das
  zweite Paar erfassen, wenn das erste seine Zuordnungen selbst angelegt hat, sagt der Text nicht.
- `SPEC-365` Nr. 4 f) nimmt hin, dass ein vor der Freigabe gesetzter Wert jedes gleiche Konto trifft; zwei Paare mit
  demselben Subjekt behandelt sie nicht.
- `SPEC-137` Nr. 12 ordnet Änderungen verschiedener Paare an einem gemeinsamen Zielobjekt nacheinander. Welche Menge
  danach gilt, sagt Nr. 12 nicht.

Mögliche Folge: Jedes Paar entzieht, was allein das andere verlangt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau der Connectoren für Kubernetes und Azure RBAC und ihrer Fälle —
  [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) führt beide
  Module und nimmt die Pflichtfälle dieses Slice auf (§4 dort).
- Bau der gemeinsamen Provisionierungsbibliothek und des IAM-Anschlusses —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), slice-839, slice-840 und
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); berührt die Festlegung dessen Zellen, zieht
  dieser Slice sie dort nach, gebaut werden sie dort.
- Ziele mit eigenen Konten — dort trägt `SPEC-365` Nr. 2 d) und e) die Voraussetzung nach dem Ergebnis der Nachschau R3;
  der Befund betrifft sie nicht.
- Rechtebegrenzung der technischen Identität und das gleichnamig neu angelegte Dienstkonto bei Kubernetes —
  [slice-006](slice-006-rechtebegrenzung-in-den-zielen.md) führt sie; dort geht es um die Rechte im
  Ziel, nicht um zwei Paare.
- Die Situationsklassifikation und der Vollständigkeitsbeleg anderer Fachdomänen — mit
  [ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) entschieden; offen
  ist allein die Voraussetzung für `iam` in `SPEC-676` Nr. 1 f).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Festlegung:** Die Spezifikation beantwortet jede Zelle des Zustandsraums in §3 mit genau einem Ausgang, und
      `SPEC-676` Nr. 1 f) sagt für Kubernetes und Azure RBAC, worauf seine Voraussetzung ruht oder was ohne sie gilt.
      Jede Stelle aus **Berührte Spec-Stellen** ist dagegen gelesen, keine sagt etwas anderes; die Satztabelle in §3
      belegt es. Eine Entscheidung mit Architektur-Wirkung trägt eine ADR, die der Operator angenommen hat; bleibt eine
      Grenze, nennt die Spezifikation sie und eine ADR nimmt sie hin.
- [ ] **Pflichtfälle:** Zu jeder Zelle nennt die Spezifikation einen Fall mit Ablauf und Orakel. §3 von
      [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) führt die Fälle je Modul, §3 von
      [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
      [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md),
      [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md) und
      [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) die der Bibliothek und §3 von
      [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) die des IAM-Anschlusses; ist einer der
      sechs in `done/`, trägt sie ein benannter Bau-Slice in `open/`. Kein Fall gilt durch diesen Slice als erbracht.
- [ ] Spec-Review unter `docs/reviews/` vor der Annahme: Entwurf der Spezifikation und ADR gemeinsam, unabhängig
      (`.harness/skills/reviewer.md`), kein Self-Review; danach unabhängige Verifikation der DoD.
- [ ] `make gates` grün.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); §7 nennt je Target Exit und
      Commit, sonst die Dateiliste.
- [ ] Doku-Update: Entsteht eine Pflicht oder Grenze für den Betreiber, nennt sie `docs/user/ziele-und-quellen.md`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, darin der Ausgang der Lücke in
      `BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle`; §7 nennt den Beleg.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der nächsten Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen aus **Berührte Spec-Stellen**, Fälle zu den Zielen, Historie) | update | Festlegung und Pflichtfälle; ohne ADR und Slice im Text |
| `spec/architecture.md` (`ARC-053`) | update, falls betroffen | Allein, wenn sich Ablauf oder Zuständigkeit ändert |
| `docs/plan/adr/` samt Index | neu, falls nötig | Entscheidung mit Architektur-Wirkung oder hingenommene Grenze |
| `docs/plan/planning/open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md` §3 | update | Pflichtfälle je Modul `kubernetes` und `azure` nach [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) |
| `docs/plan/planning/open/slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md` §3, `docs/plan/planning/open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md` §3 | update, falls betroffen | Zellen zu `SPEC-676` Nr. 1 f) an Bibliothek und IAM-Anschluss nach [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) |
| `docs/user/ziele-und-quellen.md` | update, falls betroffen | Pflicht oder Grenze für den Betreiber |
| `docs/plan/planning/observations/BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle/` | update | Stand und Beleg der Closure |
| `docs/reviews/` | neu | Spec-Review und Verifikation |

**Zustandsraum** (Fragen an die Festlegung, keine Antworten):

| Dimension | Stände |
|---|---|
| Ziel und Klasse | Kubernetes `User`, `Group`, `ServiceAccount` · Azure `User`, `Group`, `ServicePrincipal` |
| Herkunft des zweiten Paars | zweite Identität in derselben Bindung · Quellobjekt eines anderen Typs ohne Zuordnungen (`SPEC-225` Nr. 7 b)) · Paar einer anderen Bindung mit gleicher `coordinationRef`, auch eines anderen Mandanten (`SPEC-675` Nr. 3 a)) |
| Gleichheit des Subjekts | zeichengleich · allein nach den Vergleichsregeln des Ziels gleich · bei `ServiceAccount` gleicher Name in anderem `container` (Gegenprobe) |
| Stand des ersten Paars | noch kein Schreibaufruf · Auftrag läuft oder Ausgang unbekannt · `VERIFIED` mit `account` |
| Verlangte Zuordnungen | gleich · teilweise gleich · verschieden · eines verlangt keine (Austritt, Sperre) |
| Zeitpunkt des Zusammentreffens | beim Entstehen des zweiten Paars · durch Änderung des Quellwerts an einem bestehenden Paar · im Bestand vor der Festlegung |
| Leser | Auftrag · Drift-Prüfung mit `RECONCILE_MANAGED` und `REPORT_ONLY` · Bestandsaufnahme und Zuordnen |
| Erklärung nach `SPEC-357` Nr. 7 | ohne · mit (allein Kubernetes `User`) |

Zu bilden sind mindestens die Paare Stand des ersten Paars × verlangte Zuordnungen, Herkunft × Gleichheit und
Zeitpunkt × Leser. Der Architect schreibt die Zellen mit Ausgang vor der Normänderung hierher und streicht eine allein
mit Grund. Die Satztabelle (jeder Satz der berührten Stellen: Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund)
entsteht hier vor dem Spec-Review.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
slice-839, slice-840, [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegen nicht in `in-progress/`, und kein
anderer Slice dort führt `SPEC-137`, `SPEC-365`, `SPEC-450`, `SPEC-452` oder `SPEC-676` in seiner Datei-Tabelle als
Änderung.

**Reihenfolge zu anderen Slices:**

- [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) baut `SPEC-676` Nr. 1 f) für
  `iam`. Dieser Slice liefert am besten vor dessen Übergang nach `in-progress/`; eine Bedingung für 660 ist er nicht,
  weil kein Connector für Kubernetes oder Azure RBAC gebaut wird, bevor er in `done/` liegt. Baut 660 gerade, wartet
  dieser Slice, damit sich die Norm nicht unter dem laufenden Bau ändert.
- [slice-503](slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md): Die Module `kubernetes` und `azure`
  starten erst, wenn dieser Slice in `done/` liegt; die Bedingung steht in §4 dort und gilt nach der Zerlegung für deren
  Teile. Die übrigen vier Module hängen nicht an ihm.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung ändert eine Signatur von
  `ProvisioningTarget` oder das Schema der Ablage; dann trennt der Planner Festlegung und Bau, und der Bau bekommt einen
  eigenen Slice.
- `in-progress` → `open` (blockiert): Die Antwort verlangt eine Zusage, die das Lastenheft nicht trägt oder
  der es widerspricht; der reviewte Entwurf der Lastenheft-Änderung liegt vor, und der Operator hat ihn nicht
  freigegeben.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Festlegung steht auf `main`, eine nötige ADR ist `Accepted`, die Pflichtfälle stehen mit Bau-Träger in §3 des
genannten Slice, Spec-Review und Verifikation liegen vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Folge ist aus dem Text abgeleitet. Findet der Architect eine Stelle, die den Fall ausschließt, entfällt die
  Normänderung; der Slice belegt dann die Stelle und behält allein die Pflichtfälle. — **Ausgang:** bei der Closure.
- [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) q) sagt zu, dass kein Auftrag die Änderung eines
  anderen zurücknimmt. Ob der Satz auch die Zielvorgabe zweier Paare für ein Subjekt meint oder allein das gleichzeitige
  Schreiben, ist vor der Lösung zu klären; eine Lösung gegen den Wortlaut braucht eine Lastenheft-Änderung (§4). —
  **Ausgang:** bei der Closure.
- Eine Festlegung, die Paare anders als bisher abweist oder zusammenführt, trifft auch Entzüge: Austritt und Sperre des
  einen Paars dürfen am anderen nicht scheitern, ohne dass die Spezifikation es sagt
  ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)). Der Zustandsraum führt den Fall. —
  **Ausgang:** bei der Closure.
- Für Azure RBAC gibt es allein einen Stub als Testumgebung (`SPEC-205`); ein Pflichtfall belegt dort das Verhalten des
  Systems, nicht das des Diensts. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt
Spezifikation, gegebenenfalls Sicht und ADR, und zwei Slice-Pläne.

**Vorgelagert — offene Beobachtungen sichten:** Das
[Register](../observations/README.md) ist beim Anlegen am 2026-12-22 (Stand `3ed157878`) gesichtet. Treffer:

- `BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle` (offen, 1 Beleg): Anlass dieses Slice.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (offen, 2 Belege): Das Subjekt ist ein Name, unter dem zwei Paare
  dasselbe Ziel wählen. Fällt die Klasse hier ein drittes Mal an, ist sie an der Closure fällig.
- `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (offen, 3 Belege; der Ausgang ist Sache der
  Wellen-Closure): Vergleichsregeln der Namen bei Kubernetes und Azure nennt die Festlegung mit Beleg.
- `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich` (verkörpert, 6 Belege): Der Abgleich aller berührten Stellen
  steht in der DoD.

**Modus-Begründungsblock — Umfang.** Pflicht, sobald mindestens eine berührte
Sub-Area BF oder Hybrid ist — einer pro Sub-Area. Bei reinem GF genügt der
Hinweis *"alle berührten Sub-Areas GF"*; bei reinem Refactor ohne neue
Sub-Area-Berührung entfällt **er** — nicht der Abschnitt.

Alle berührten Sub-Areas GF.
