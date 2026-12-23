# Slice slice-462: Identitätsanlage und Verantwortung am IdentityPort anbinden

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
· Träger der Positionen [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) Happy,
Boundary, Negative nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-337` Nr. 4 und Nr. 7 · `SPEC-338` Nr. 2 und Nr. 4 ·
`SPEC-341` Nr. 1 c), Nr. 9 und Nr. 11 b) ·
`SPEC-346` Nr. 10 · `SPEC-386` Nr. 2 und Nr. 6 · `SPEC-340` Nr. 1 d) und Nr. 5 b) · `SPEC-402` Nr. 7 b), g) und l).
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-343`
— gelesen, nicht geändert.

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

**Ziel:** Die IAM-Komposition bindet `IdentityPort.create` und `assignResponsible` mit korrekt versionierter
Identität, ihren zulässigen Organisationsbezügen und der wirksam benannten Verantwortlichen.

**Übernimmt:** Aus
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
den
produktiven Teil von G3 für Identitätsanlage und Benennung einer Verantwortlichen,
aus [slice-321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) F-3 den ersten
produktiven `IdentityPort.create` mit Sperrwahl, Modellstand und `RightsChangeGuard`.
Die Roadmap verankert beide Befehle am `IdentityPort`.

**Abgrenzung**

- `setUnit`, `setManager` und die Verwaltung von Einheiten laufen über
  [slice-461](slice-461-organisationsport-mit-zaehlern-anbinden.md). Identitätslöschung und
  Wiederanwendung liegen bei [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Die übrigen
  Wege aus `SPEC-386` Nr. 2 bleiben bei ihren jeweiligen Schreibern in der IAM-Welle.
- Die gebundene Wurzelanlage, die Teilnehmerprobe und die separate UUID-Ordnungsprobe liefert slice-416.
  Der Produktnachweis hier beginnt am gebundenen Identitätsport.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `IdentityPort.create` legt `PERSON` und `SERVICE` mit den nach `SPEC-338` Nr. 2 zulässigen Bezügen
      atomar an. Der Organisationszähler steigt ausschließlich bei tatsächlich angelegtem Einheits- oder
      Managerbezug vor dem ersten Fachlesen des einschlägigen Pfades. Die Fälle beobachten den gespeicherten
      Typ, die zulässigen Kanten, die Version und die wirksame Ausgabe aus derselben Transaktion.
- [ ] Bei `assignResponsible` und einer Anlage mit Verantwortlicher steigt `PrincipalState.revision` früh, dann
      die `assignmentRevision` der Dienstidentität und tatsächlich betroffener Verantwortlicher je einmal in
      vorzeichenloser UUID-Reihenfolge vor den Prüfungen. `identity_responsible` allein löst weder
      Organisations- noch Quellenzähler aus. Erneut benannte aktive Verantwortung ohne Delta und Replay
      schreiben keinen weiteren Zähler. Die Bestätigung einer ruhenden Verantwortung gilt als wirksame Benennung;
      sie vereinigt ihre Urheber in die Kantenmenge der Dienstidentität (Zellen RV-1 bis RV-4 in §3, jede unter ihrer
      Mutation rot).
- [ ] Zugriff, Sperrwahl, Modellstand, `RightsChangeGuard`, gültige Referenzen, Version und gebundene SoD-Prüfung
      werden im Produktpfad belegt. Fremde und fehlende Referenzen sind fachlich ununterscheidbar. Falsche
      Zielart, Selbstbezug, fehlende Rechte oder SoD-Konflikt werden abgewiesen. Ein erzwungener Rollback nimmt
      Objekt, Relationen und sämtliche Zähler des Versuchs gemeinsam zurück.
- [ ] Neue Fälle tragen `@spec` zu ihren Festlegungen nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Die Closure
      belegt eine neu erzeugte Matrix, gültige Stempel und die erforderlichen Integrations- und E2E-Läufe
      nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [ ] Die Positionen [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) Happy, Boundary,
      Negative tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und
      der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] Die Stelle `SPEC-343` trägt mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [ ] **E2E-Szenarien:** `POL-E2E-030` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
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
| `iam/application/open-iam-identity/src/` | update | `IdentityPort.create` und `assignResponsible` binden, Bezüge und frühe Zähler am wirksamen Anlass prüfen |
| `iam/application/open-iam-access/src/`, gebundene IAM-Komposition | update bei Bedarf | Autoritativer Objektpfad mit IAM-Teilnehmern und SoD-Prüfung |
| `docs/developer/spec-abdeckung.md` | update | Matrix für die getaggten Fälle, erzeugt aus dem geprüften Stand |

| Vertrag und Kriterium | Zustände, Beleg und Gegenprobe |
|---|---|
| `SPEC-338` Nr. 2, `SPEC-337` Nr. 4 · [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)/[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Happy, Boundary) | `PERSON` ohne Bezug, mit Einheit, mit Manager und mit beiden; `SERVICE` mit zulässiger verantwortlicher Person und optionaler Einheit. Der Organisationszähler steigt genau einmal bei mindestens einer tatsächlich angelegten Einheits- oder Managerkante. Die Gegenprobe zählt fehlende Kanten oder eine alleinige Verantwortung mit. Eine verantwortliche Person für `PERSON`, ein Manager für `SERVICE` oder eine fehlende Verantwortliche für `SERVICE` werden abgewiesen. |
| `SPEC-338` Nr. 2 und Nr. 4, `SPEC-341` Nr. 9 und Nr. 11 b), `SPEC-346` Nr. 10 · [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Happy, Boundary) | Bei Anlage mit Verantwortung und bei wirksamer neu benannter Verantwortung werden Zuordnungszähler und betroffene Identitätszähler in zeitlicher Folge vor den Prüfungen beobachtet. Die Probe deckt Dienstidentität, betroffene Verantwortliche, ein unbeteiligtes Ende, unveränderte Zielangabe ohne Ruheeintrag, dessen wirksame Bestätigung und Replay ab. `assignResponsible` hält Ersatz, Rücknahme von `lost`, Herkunft, Audit, Entfall betroffener Zustimmungen und Outbox in derselben Transaktion. Fehlende, doppelte, zu späte oder vorzeichenbehaftet sortierte Erhöhung und eine unberechtigte Organisations- oder Quellenzählererhöhung brechen den Fall. |
| `SPEC-338` Nr. 2 und Nr. 4, `SPEC-386` Nr. 2 und Nr. 6 · [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)/[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Negative) | Fehlende Objekt-, Datums-, Organisations-, Verantwortungs- oder Relationsrechte, falsche Zielart, Selbstbezug, falsche Version, nicht auflösbare oder fremde Grenze sowie `SOD_CONFLICT` am gebundenen Wächter. Eine bei spätem Fehler zurückgenommene Transaktion lässt Objekt, Bezüge, Zähler und fachliche Wirkungen aus dem Vorzustand intakt. |

Die Produktfälle halten die Organisationsbezüge aus
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) und Anlage, zulässige
Verantwortung und Verantwortungskonflikt aus
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten).

**Ruhende Verantwortung und Urheber.** Besteht für das benannte Paar ein Ruheeintrag, ist die Benennung dessen
Bestätigung (`SPEC-338` Nr. 4). Sie entfernt ihn über `DormantRelationWriter`, der die Urheber im selben Commit in die
Kantenmenge aus Dienstidentität und `identity_responsible` vereinigt
([ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), W-4).
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
belegt den Schreiber allein. Austritt und `DormancyPort.confirm` trägt
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).
Den Ruheeintrag legt der Testaufbau über den Schreiber an. Alle Zellen laufen in `make test`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| RV-1 | Relation des Paars besteht und ruht; dieselbe Verantwortliche wird erneut benannt | Eintrag fehlt; Kantenmenge enthält zusätzlich den Benennenden, die bisherigen Urheber bleiben | Benennung ohne Änderung der Relation vereinigt nicht |
| RV-2 | wie RV-1, dazwischen war eine andere benannt | Eintrag fehlt, Relation zeigt auf die Benannte; Kantenmenge enthält beide Benennenden | Eintrag allein bei bestehender Relation gesucht |
| RV-3 | eine andere Verantwortliche wird benannt | Eintrag des bisherigen Paars bleibt; Kantenmenge enthält den Benennenden | jeder Eintrag der Dienstidentität wird entfernt |
| RV-4 | Benennung des ruhenden Paars durch die Person der Verantwortlichen | `FOUR_EYES_VIOLATION`; Eintrag und Kantenmenge unverändert | Bedingungen des Bestätigens bei der Benennung nicht geprüft |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-416](../done/wave-011-testabdeckung/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md)
ist abgeschlossen,
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) liegt in `done/` (Validierungen beim Schreiben über
den `ObjectWriter`), und die autoritative Objektanlage, das IAM-Relationsmodell und die für Verantwortung geltende
SoD-Prüfung stehen für eine Bindung in der IAM-Komposition bereit. Dieser Slice trägt die erste Bindung von
`IdentityPort.create` und `assignResponsible`.

**Rückführungen**

- `in-progress` → `next`: Einer der beiden Identitätsbefehle benötigt einen zusätzlichen Fachpfad außerhalb
  der drei Lieferpunkte. §3 verankert die Trennung am betroffenen Aufruf.
- `in-progress` → `open`: Der autoritative Schreiber, das Relationsmodell oder die SoD-Bindung ist nicht
  verfügbar. Der Plan benennt seinen konkreten Träger vor dem Neustart.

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

- Eine gemeinsame Schreibphase könnte Verantwortung als Organisationsanlass mitzählen. Die Fälle
  unterscheiden alleinige Verantwortung, Anlage mit Bezügen und reine Attributänderung.
- Geänderte Verantwortung beeinflusst die SoD-Prüfung. Die Gegenprobe erzwingt die Abweisung nach Beginn der
  Transaktion und prüft die ausbleibende persistente Wirkung.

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

**Vorgelagert — offene Beobachtungen sichten:** Beim Start für Identitätsanlage, Verantwortungsänderung, SoD-Bindung und
frühe Zähler prüfen.

Alle berührten Sub-Areas GF.
