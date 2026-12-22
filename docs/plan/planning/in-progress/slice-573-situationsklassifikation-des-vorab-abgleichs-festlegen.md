# Slice slice-573: Situationsklassifikation des Vorab-Abgleichs festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).
Spec-Slice nach [slice-559](../done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md)
und vor [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).

**Bezug:** [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a)–i),
alle Akzeptanzkriterien ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i), l) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) (Abgrenzung) ·
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) (Bibliothek und IAM-Integration).

**Berührte Spec-Stellen:** `SPEC-674` bis `SPEC-682` einschließlich technischer Anforderungszuordnung und
`ARC-222`, `ARC-223`; gegenlesen `SPEC-137`, `SPEC-138`, `SPEC-363` bis `SPEC-365`, `SPEC-532`, `ARC-005`, `ARC-043`.

**Verantwortlich:** Codex (Architect), Zweig slice-573.

**Autor:** Codex (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die fachdomänenunabhängige Bibliothek erhält eine technisch vollständige, gemeinsam geprüfte Festlegung
für jede Situation des Vorab-Abgleichs, ihre Rangfolge, die tatsächlichen Eingangsbelege, Mindestaktionen und
Schutzgrenzen. Die Festlegung enthält die zugehörigen Bau- und Nachweiszellen in
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).

**Rolle:** Architect. Der Slice ist eine Spec-Festlegung für Lastenheft-Draft 0.113.0. Grundlage ist die am
2026-12-22 freigegebene Übernahme des Antrags
[Situationsklassifikation](../../cr/CR-situationsklassifikation-des-vorab-abgleichs-antrag-entwurf.md)
und der fachliche Normabgleich vom selben Tag. Der Operator hat die Fortschreibung der Spezifikation beauftragt.
Die technische Entscheidung wird gemeinsam mit dem Spezifikationsentwurf unabhängig geprüft und zur Freigabe
vorgelegt.

**Abgrenzung:**

- Den Bau, die Bibliotheksdokumentation und die regulären Unit-, Vertrags- und IAM-Nachweise trägt
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Er besitzt die
  bestehenden
  Modul- und Migrationspfade und den ersten Signaturstand der generischen Bibliothek.
- Die Connector-Identität und -Version bleiben die Festlegung aus
  [slice-559](../done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md). Beide
  Festlegungen werden seriell integriert, da sie dieselben Normabschnitte und die Bau-Zellen von 541 berühren.
- Bestehende öffentliche Port- und Connector-Verträge, zugehörige Signatur-Baselines und IAM-Zusagen begrenzen
  die neue Klassifikation nach dem Lastenheft. Zusätzliche Connectoren, eigene Korrelations-/Hook-Schnittstellen,
  ausführbarer Kundencode und fachliche Konfliktentscheidungen der Engine liegen außerhalb des Gegenstands.
- Die formale W16-Eröffnung und die übrigen Produktstarts folgen den veröffentlichten Wellen-Triggern. Der
  Spec-Slice setzt weder neue Fachdomänen-Implementierungen noch Open NET oder Open PAM zur Abnahme voraus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **ADR:** Eine neue ADR ergänzt die bestehenden Entscheidungen zur Provisionierungsbibliothek. Sie vergleicht
      konkrete Alternativen, führt die Schärfungen, Grenzen, Konsequenzen und regulären Fitness Functions.
      Der Index ist nachgezogen. Die Kennung entsteht beim Architect; der Operator gibt `Accepted` nach dem
      gemeinsamen unabhängigen Review von ADR und Spezifikation frei.
- [ ] **Spezifikation und Sicht:** Die technische Ausführung von
      [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a)–i),
      die Festlegungen aus §3 und sämtliche Akzeptanzkriterien sind vollständig und widerspruchsfrei geregelt.
      Die Spezifikation enthält die technische Anforderungszuordnung, eine aktualisierte Anforderungsmatrix,
      eine Historie-Zeile und die regulären Fallkennungen. Die Sicht zeigt die verbindliche interne
      Klassifikation vor der Schreibentscheidung. Die geltenden Zusagen der IAM- und generischen Provisionierung
      sind gemeinsam abgeglichen; §7 verankert die Satztabelle und die Nachweise des Normabgleichs.
- [ ] **Bau-/Abnahmeanschluss:** Die Bau-Zellen, Zustands- und Satztabelle nach §3 von
      [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) enthalten jede
      normative
      Anforderung und jedes Akzeptanzkriterium mit regulärem Testträger, beobachtbarem Orakel, dokumentierter
      Mindestaktion und Nachweisform nach den geltenden Regeln. Der Plan benennt die konkreten Datei- und
      Komponentenpfade sowie die unveränderten Vertrags-/Signaturbelege. Der vollständige Bau bleibt 541 zugeordnet.

### Abnahme- und Closure-Pflichten

- [ ] Vor der Spec-Änderung enthält §3 eine Satztabelle der betroffenen vorhandenen Sätze des integrierten
      Normstands von 559 und der neuen Lastenheftzusage. Jede Zelle benennt ihren Ausgang und jede neue Zusage
      einen vollständigen regulären Abnahmeträger.
- [ ] Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) im frischen Kontext mit
      ADR, Spec, Sicht und Bauanschluss gemeinsam; höchstens eine gezielte Nachschau über behobene Befunde.
      Bericht unter `docs/reviews/` und menschliche Freigabe der gemeinsam geprüften Entscheidung.
- [ ] Unabhängige Verifikation belegt die Liefer-Punkte am tatsächlichen integrierten Inhalt.
- [ ] `make spec-abdeckung` liefert die aktuelle Matrix aus den vorhandenen Belegen; offene Bau-Fälle bleiben
      als fehlende Nachweise sichtbar. Die Closure enthält keine Aussage über bereits implementierte Klassifikation.
- [ ] Die Dateiliste in §7 belegt die E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7; bei einem Auslöser fährt die
      Closure jedes vorgeschriebene E2E-Target seriell auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; eine genannte
      Einheit wird mit `make integration-test` gefahren und ihre Stempel committet
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Technische Ausführung der Anforderungen, Festlegungen, Fallliste und Matrix; Historie. Alle betroffenen Sätze sind in der Satztabelle erfasst. |
| `spec/architecture.md` | update | `ARC-222`/`ARC-223` auf Klassifikation, Verantwortlichkeiten und Ablauf abgleichen; `ARC-005`/`ARC-043` bei sachlicher Auswirkung nachziehen. |
| `docs/plan/adr/` | neu / update | Neue ADR aus Vorlage einschließlich Index; bereits akzeptierte Entscheidungen bleiben gültig bzw. werden nach Regelwerk ausdrücklich abgelöst, wenn fachlich geboten. |
| [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) | update | Konkrete Bau-, Nachweis- und Dokumentationszellen nach integrierter Festlegung, vollständige reguläre Abnahme. |
| `docs/developer/spec-abdeckung.md` | update | Tatsächlich erzeugte Anforderungsabdeckung. |
| Dieser Plan, `docs/reviews/`, `docs/plan/planning/observations/` | update / neu | Geprüfte Entscheidung, Nachweise, Closure, ggf. Beobachtung. |

**Festlegungen:** Die fachlichen Zusagen stehen im Lastenheft. Der Architect entscheidet ihre technische
Verkörperung nach der verbindlichen Vorfestlegung aus 559. Die folgenden Aufgaben bilden den Abgleichumfang:

| Gegenstand | Technische Stellen | Zu klären und verbindlich festzulegen |
|---|---|---|
| Sechs Situationen und Rangfolge, a), b), g), h), i) | `SPEC-674` Nr. 1–3, `SPEC-675` Nr. 2–5, `SPEC-676` | Geschlossene fachlich eindeutige Entscheidungstabelle über vorhandene Bestands-, Verwaltungs-, Eigentums- und Bedarfsfakten; Klassifikation ohne Zusatzabfragen; fachliche Behandlung deklarativ; Mindestaktionen mit Sperre, Meldung, Freigabe und Verifikation am gemeinsamen Pfad. |
| Eigentumsnachweis und Erstübernahme, c), d) | `SPEC-675` Nr. 4–5, `SPEC-677` Nr. 2, `SPEC-678` | Tatsächlich belegbare stabile Identität und lokale Bindung, getrennte Verwaltungsprüfung, bekannte/fehlende/mehrdeutige Markerfakten, Merkmalsnachzug, individuelle Freigabe und bereits freigegebene IAM-Automatik im geltenden Zielvertrag. |
| Bedarf und verwaiste Ressourcen, e) | `SPEC-675` Nr. 2, `SPEC-676`, `SPEC-679` | Vollständigkeit von Bestand und Bedarf, Erhalt verbleibender Bedarfe, aktuelle Schutzfakten mit Vorrang, Einstufung unabhängig der späteren autorisierten Behandlung, ausdrückliche Löschfreigabe. |
| Wiederaufnahme und Verifikation, f), h) | `SPEC-677` Nr. 2–5, `SPEC-678` Nr. 2, `SPEC-682` | Beleg der Wirkung des konkreten Auftrags aus vorhandenen Connector-Fakten; garantierte Wiederaufnahmewege, erneute Freigabe-/Schutzprüfungen, sichere Fortsetzung und vollständige Sollverifikation. |
| Meldung / Speicherung / Audit, a), c)–h) | `SPEC-679`, `SPEC-681` | Verbindliche Ausgänge, Bestand und nachvollziehbare Sperr-/Meldungsfolgen mit Redaction; bestehende Fehlerfolgen erhalten. |
| Abnahme und Portgrenze | `SPEC-682`, `SPEC-532` | Jede Zusage und die 29 Lastenheft-Akzeptanzkriterien mit regulärem Fall, Testträger und Orakel; bestehende Port- und Connector-Vertragsfälle erhalten. |

Die Satztabelle prüft insbesondere die bisherige Fremdbestandsregel in `SPEC-675` Nr. 4, die `ORPHANED`-Meldung
in Nr. 2 b) und die Schreib- und Wiederaufnahmeprüfung in `SPEC-677` gegen die vollständige neue Klassifikation.
`ReadResult` und `ConnectorDescriptor` in `SPEC-678` bilden mit der Festlegung von 559 den geltenden Eingang.
Ein nicht nachweisbarer Sachverhalt wird nach dem Lastenheft konservativ behandelt. Bestehende Schutzmaßnahmen,
Sperren, Verifikationspflichten, Connector-Zulassung und Restore-Regeln nach `SPEC-676` bis `SPEC-680` bleiben
im Abgleich ebenso enthalten wie die besonderen IAM-Regeln nach `SPEC-137`, `SPEC-138`, `SPEC-363` bis `SPEC-365`.
Die Entscheidung benennt, welche bestehenden Verträge und konkreten Beobachtungen die jeweilige Zelle tragen.

**Bau-Zellen:** Der Zustandsraum und die vollständige Zuordnung aller Akzeptanzkriterien stehen als Planbasis in §3
von [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Im gemeinsamen Entwurf
führt der Architect für jede Zelle die tatsächliche normierte Aussage, den konkreten Fall und dessen Beobachtungen
nach. Der Bau nutzt die regulären Bibliotheks-Unit- und Vertragsläufe mit einer Beispiel-Fachdomäne und kontrollierten
Doubles sowie die bereits bestehenden IAM-Verträge und deren Abnahmeläufe. Die Klassifikation selbst benötigt
keine zusätzliche Testumgebung. Die konkrete Zuordnung zu den `PRV-CT`-/`PTC-CT`-Kennungen entsteht auf dem
integrierten Stand aus 559. Seine Fälle, auch die Nachweise der Connector-Version und sicheren Bindung, bleiben
vollständig erhalten.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):

- Der unabhängig geprüfte Umplanungsbeschluss zur Spec-Fortschreibung einschließlich Vorabfestlegung ist auf
  `main`; Lastenheft-Draft 0.113.0 trägt die freigegebene Anforderung.
- [slice-559](../done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md) liegt in
  `done/`. Seine akzeptierte Entscheidung, Normfortschreibung und 541-Bau-Zellen sind vollständig auf `main`.
  541 liegt in `open/` oder `next/`. Der Architect hält die konkrete Reservierung der Normabschnitte und
  Bau-Zellen gegenüber den aktiven Slices fest; gemeinsame Index-, Historien- und Matrixfortschreibungen folgen
  der seriellen Übergabe des integrierten Normstands.
- Die Welle ist eröffnet oder die Umplanung erlaubt die Vorabfestlegung vor Eröffnung. Die W4-Closure und die
  formale W16-Eröffnung samt geltenden Triggern bleiben Voraussetzung der W16-Produktstarts. 541 setzt
  W16-Eröffnung sowie 559 und 573 in `done/` voraus.

**Rückführungen:**

- `in-progress` → `next`: Der geprüfte technische Entwurf verlangt einen zweiten eigenständigen fachlichen
  Festlegungsgegenstand mit eigener Abnahme. Der Planner aktualisiert Träger und Reservierungen vor Weiterarbeit.
- `in-progress` → `open`: Eine geschuldete Klassifikationsentscheidung lässt sich mit den geltenden Port- und
  Connector-Verträgen sowie den fachlichen Zusagen auch bei konservativer Zuordnung widerspruchsfrei nicht
  ausdrücken. Der Architect benennt die ungelöste Normkollision und legt sie dem Operator vor.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte liegen mit geprüftem und menschlich freigegebenem Inhalt auf `main`, die Bau- und
Abnahmezellen sind in 541 verankert und `make gates` ist grün. §7 enthält die Lerneinträge, den Review und die
unabhängige Verifikation. Die tatsächliche Produktabnahme liegt in 541.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die vorhandenen Zielbestandsfakten könnten erforderliche Marker- oder Auftragsbelege offenlassen. Maßgeblich
  sind die tatsächlich nachgewiesenen Fakten und die konservativen Ausgänge; ein verbleibender Normkonflikt
  löst die Rückführung nach §4 aus.
- Die Klassifikation berührt bereits normierte Zulassungs-, Schutz- und IAM-Regeln sowie die Connector-Version
  aus 559. Die Satztabelle und der gemeinsam geprüfte integrierte Entwurf müssen deren Erhalt belegen.
- Der geplante Bau in 541 umfasst weiterhin genau seine drei Liefer-Punkte. Zeigt die vollständige Fall- und
  Dateitabelle bei der Festlegung, dass eine weitere eigenständig abnehmbare Lieferung erforderlich ist, entscheidet
  der Planner vor dem Bau über einen tragfähigen Schnitt mit vollständiger Zuordnung aller Abnahmepflichten.

- Bei der Eröffnung abgeglichene, bereits verkörperte Beobachtungen
  `BEO-ALL/praezisierung-laesst-lesart-offen`, `BEO-ALL/folgestelle-der-zusage-nicht-benannt` und
  `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein`: Der eigenständige Spec-Slice nutzt die
  im Register konkret verankerten bestehenden Regeln. Der gemeinsame Entwurf und sein Review belegen jede
  tatsächliche Festlegung, vollständigen Normabgleich und die fachlich entschiedene Lesart gemäß §2/§3.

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
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)). Der Slice betrifft
Spezifikation, Architektur, Entscheidung und die Abnahmeplanung der geplanten Provisionierungsbibliothek.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am Planungsstand
`2f0691ed5` gesichtet. Die einschlägigen verkörperten Einträge `BEO-ALL/abgleich-ohne-vollstaendigkeit` und
`BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich` verlangen vollständigen Normabgleich, die Einträge
`BEO-ALL/umsetzung-vor-der-abloesenden-adr` und `BEO-ALL/zusage-ohne-prueffall` die Entscheidung vor dem Bau
und konkrete Bau-Zellen. `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` betrifft 541s Migration. Der offene
Eintrag `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (3 Belege) betrifft spezifische vorausgesetzte
Keycloak-Zieleigenschaften; in 573 werden ausschließlich die vorhandenen, nachgewiesenen Connector-Fakten
als Klassifikationseingang festgelegt. Die Wellen-Eröffnung und der Slice-Start sichten das Register erneut.

Alle berührten Sub-Areas GF.
