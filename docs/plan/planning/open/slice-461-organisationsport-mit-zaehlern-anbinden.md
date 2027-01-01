# Slice slice-461: Organisationsport mit wirksamen Zähleränderungen anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)
· Träger der Positionen [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)
Happy,
Boundary, Negative nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-337` Nr. 2 bis Nr. 7 · `SPEC-341` Nr. 1 c), Nr. 9, Nr. 10 b) und Nr. 11 b) ·
`SPEC-344` (`IDN-E2E-053`) · `SPEC-383` (`organisation.read`) · `SPEC-386` Nr. 2 und Nr. 6.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die IAM-Komposition bindet die Organisationsbefehle mit ihren wirksamen Objekt- und Relationsänderungen
und den dazugehörigen frühen Zählern in derselben Transaktion. Die Lesungen `units` und `identitiesWithoutManager`
fragen `organisation.read` je Einheit bzw. mandantenweit (`SPEC-341` Nr. 10 b), `SPEC-383`).

**Übernimmt:** Aus
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
den
produktiven Organisationsanteil von G3 und aus
[slice-321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) F-3/F-7 die
Sperrwahl, den Standabgleich und die Rechteprüfung dieser nach `SPEC-386` Nr. 2 geschützten Schreibwege.
Die Roadmap verankert den ersten produktiven Schreiber am `OrganisationPort`.

**Abgrenzung**

- `IDN-E2E-002` — [slice-754](slice-754-datierung-und-dienstidentitaeten-im-e2e-belegen.md), weil ein Teilfall das
  produktive Löschen einer Vorgesetzten braucht.
- Die Identitätsanlage mit Organisationsbezug und die Benennung einer Verantwortlichen trägt
  [slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md), weil diese
  Befehle am `IdentityPort` beginnen. Produktive Löschung einer Identität samt Restore liegt bei
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
- Der Nachweis der gebundenen Wurzelanlage und die separate Sortierprobe von `advance` liegen bei slice-416.
  Dabei sind die produktive Anlage mit Eltern und die übrigen Befehle Gegenstand dieses Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die gebundene Implementierung führt `createUnit`, `renameUnit`, `moveUnit`, `deleteUnit`, `setUnit`
      und `setManager` aus. Die Fälle beobachten Anlage und Löschung, wirksames Anlegen und Entfernen von
      Eltern-, Einheits- und Vorgesetztenkanten mit den fachlichen Versionen. Eine reine Umbenennung erhöht
      ausschließlich die Einheitsversion. Wiederholt angefordertes unverändertes Ziel und Replay schreiben keine
      neuen Deltas oder Zähler. `units` fragt `organisation.read` je Einheit und nennt und zählt allein erlaubte
      Einheiten, `identitiesWithoutManager` fragt mandantenweit; `IDN-E2E-053` mit dem eingeschränkten und dem
      mandantenweiten Principal und einem ohne `organisation.read` (`units` leer, `identitiesWithoutManager`
      `ACCESS_DENIED`), rot unter „fragt je Identität“ und „`units` fragt mandantenweit“.
- [ ] Wirksame Anlage, Löschung und Organisationskanten erhöhen den Organisationszähler nach Zugang und Ledger
      einmal vor dem ersten Fachlesen. Die tatsächlich betroffenen Identitätsenden erhalten vor den Prüfungen
      je eine `assignmentRevision` in vorzeichenloser UUID-Reihenfolge. Der Fall für `setManager` prüft auch
      die betroffenen verantworteten Dienstidentitäten und ein unbeteiligtes Ende. Abweisung, Rollback und
      Retry hinterlassen keine Zähler aus dem verworfenen Versuch.
- [ ] Die gebundenen Befehle prüfen Sperrwahl, Modellstand und `RightsChangeGuard`. Fall und Gegenprobe
      belegen fehlende Rechte, falsche Version, ungültige oder fremde Referenzen, eingehende Einheits- oder
      Elternreferenzen beim Löschen, die Vier-Augen-Regel und Eltern-/Managerzyklen. Konkurrierende Aufträge,
      deren gemeinsame Wirkung einen Zyklus erzeugte, können nur einen wirksamen Commit ergeben.
- [ ] Neue Fälle tragen `@spec` zu ihren Festlegungen nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Die Closure
      belegt eine neu erzeugte Matrix, gültige Stempel und die erforderlichen Integrations- und E2E-Läufe
      nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [ ] Die Positionen [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) Happy,
      Boundary, Negative tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium
      nennt und der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] **E2E-Szenarien:** `POL-E2E-031` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht. Die Verwalterin darf alle beteiligten Objekte lesen; sonst endet der Fall am Leserecht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Dokumentation der betroffenen Schnittstelle aktualisiert, falls sich ihre Bedienung ändert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/` | update | Produktiver `OrganisationPort`, Versions- und Zählerfolge, Fachfälle und Gegenproben |
| `blf/core/blf-engine/src/`, gebundene IAM-Komposition | update bei Bedarf | Autoritativer Objekt-/Relationspfad, Transaktion und geschützte Schreibreihenfolge gemäß F-3/F-7 |
| `docs/developer/spec-abdeckung.md` | update | Matrix für die getaggten Fälle, erzeugt aus dem geprüften Stand |

| Vertrag und Kriterium | Zustände, Beleg und Gegenprobe |
|---|---|
| `SPEC-337` Nr. 2 bis Nr. 4 · [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) (Happy, Boundary) | Einheit als Wurzel oder unter Eltern anlegen, umbenennen, verschieben und referenzfrei löschen. Wiederholung desselben Namens oder Elternbezugs und Replay eines wirksamen Befehls lassen Versionen und Zähler unverändert. Kontrollpunkt zwischen Ledger und erstem Fachlesen für +1 am Organisationszähler. Erst in `applied` erhöhen, zweites +1 oder Organisationszähler bei Umbenennung brechen die Probe. |
| `SPEC-337` Nr. 4 bis Nr. 7, `SPEC-341` Nr. 9 und Nr. 11 b) · [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)/[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Happy, Boundary) | `setUnit` und `setManager` legen tatsächliche Bezüge an, ersetzen oder entfernen sie. Der aktive Managerbezug, seine Provenienz und die Beendigung betroffener Vertretungen folgen Nr. 6. Die betroffenen Identitätsenden einschließlich der bei `setManager` betroffenen verantworteten Dienstidentitäten werden aus dem wirksamen Auftrag bestimmt. Bewusste Gegenproben lassen ein Ende aus, zählen ein unbeteiligtes Ende mit, erhöhen doppelt bei der gleichen UUID oder nehmen nur eine Sperre vor den Prüfungen. |
| `SPEC-337` Nr. 2 und Nr. 5 bis Nr. 7, `SPEC-386` Nr. 2 und Nr. 6 · [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) (Boundary, Negative) | `organisation.manage` und die Rechte des jeweiligen Schreib- und Relationswegs, Versionskonflikt, eingehende Referenzen (`OBJECT_REFERENCED`), ungültige und fremde Ziele mit gleicher Abweisung, Vier-Augen-Regel, Elternzyklen und Managerzyklen. Zwei gleichzeitig zulässige Einzelaufträge, deren gemeinsame Wirkung einen Zyklus ergäbe, serialisieren. Der abgewiesene Versuch und ein erzwungener Abbruch nach begonnener Änderung lassen Objekte, Kanten und Zähler im Vorzustand. |

Die Kriterien zu Löschen, Zyklen und fremdem Mandanten aus
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) gelten am tatsächlich
gebundenen Organisationsport. Die mitbetroffenen Dienstidentitäten werden nach
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) im Managerfall mitgeprüft.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
ist abgeschlossen und
der autoritative Objekt-/Relationsschreiber samt Modellstand und
`RightsChangeGuard` ist in der Kernkomposition verfügbar. Dieser Slice trägt die erste Bindung des
`OrganisationPort` für die genannten Befehle.

**Rückführungen**

- `in-progress` → `next`: Ein für eine Organisationsoperation benötigter Fachpfad wächst über die drei Lieferpunkte
  hinaus. §3 benennt den betroffenen Auftrag und sein ausstehendes Orakel.
- `in-progress` → `open`: Eine benötigte autoritative Schreiboperation oder Kompositionsbindung fehlt. Der Plan
  verankert vor dem Neustart ihren konkreten Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün und §7 verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Vorab bekannte Endpunkte können von den durch ein Delta betroffenen Enden abweichen. Die No-op-Fälle und
  die Gegenprobe mit unbeteiligtem Identitätsende halten diese Grenze.
- Der Modellstand oder ein Zyklus kann sich während konkurrierender Aufträge ändern. Die Probe hält
  Serialisierung, Wiederlesen im gültigen Stand und den unveränderten Zählerstand des abgewiesenen Versuchs.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` umfasst IAM, Kernschreiber und gebundene Ports.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start für Organisationsport, Rechteänderungsprüfung,
Relationsdeltas und Transaktionsphase prüfen.

Alle berührten Sub-Areas GF.
