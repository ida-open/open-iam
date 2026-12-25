# Slice slice-568: Rechte und Prüfreaktionen der Objektpfade der Engine bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) · `SPEC-386` Nr. 4 f), Nr. 5 und Nr. 9 a) (2) · `SPEC-361` Nr. 2 ·
`SPEC-440` Nr. 5 l) und Nr. 6 b) · `SPEC-366` Nr. 1 a) · `SPEC-356` Nr. 7.

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)). **Datum:**
2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Stellen **Nr. 6, 8, 9, 11 und 18** der Tabelle in §1 von
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), geschnitten bei
der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 434b). Frage, Ist bei Aufnahme
und Erwartung für den Bau stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Eine unbekannte Antwort der Rechteprüfung wirkt wie eine nicht erreichbare Policy, und `ObjectWriter` nimmt
mehrere Handelnde an, wie es sein Vertrag sagt. Für die übrigen Stellen steht der Code; ein Fall belegt
sie, wo noch keiner es tut.

**Ist, gelesen am 2026-12-25** — die Nummern sind die der Tabelle in
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md):

- Nr. 6, **offen:** `ObjectMutationRights.check` weist den Befehl mit dem Code der Prüfung ab, gleich welchem.
  `RecalculationRightCheck` wirft ihn weiter, und `RecalculationRunner` zählt ihn als Versuch; `AssignmentGate` in
  `open-iam-access` reicht ihn bei `END_ASSIGNMENT` ebenso weiter; nur `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED`
  zählen dort nicht.
- Nr. 8, gebaut: `RecalculationRightCheck.checkBlocked` lässt die `causes` eines Vermerks allein bei der Prüfung weg,
  die ihn beendet; `checkFree` nimmt die aller Vermerke. Seit
  [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) gehen auch
  unbekannte Urheber ein. VU-1 belegt, dass die Urheber
  eines anderen Vermerks mitzählen. Welche Urheber der endende Vermerk selbst beiträgt, regelt
  [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) neu (P1 dort).
- Nr. 9, gebaut: Ohne gebundene Prüfung weist `ObjectComponent.checkActiveModel` bei aktivem Modell ab;
  `EngineObjectWriter` weist eine rechterelevante Eingabe ohne Prüfung mit `POLICY_UNAVAILABLE` und Audit ab.
  `ObjectWriteBack` geht einen eigenen Weg ohne diese Prüfung.
- Nr. 11, **offen:** `EngineObjectWriter` verlangt genau eine Änderung (`prepareMutation`, `open`) und genau einen
  Handelnden (`open`, `apply`, Audit). Eine leere Änderungsmenge endet in `open` mit `NoSuchElementException`.
- Nr. 18, gebaut: `EngineObjectWriter.comparePseudonyms` nennt die verglichenen Attribute, `IdentityMutationGuard`
  unterscheidet die drei Zustände. Belegt in `EngineObjectWriterTest`, `MutationGuardTest` (`open-iam-identity`) und
  `ObjectMutationCommandRightsTest`; dem letzten fehlt der Tag.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Stellen der Tabelle —
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) (Nr. 3, 4, 5,
  7, 17)
  und
  [slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) (Nr. 1, 2, 10, 12 bis 16).
- Fälle zu Wegen, die der Hauptquelltext noch nicht führt (etwa der Lauf einer führenden Quelle in Nr. 9 oder der
  fällige Austritt mit `lifecycle-scheduler` in Nr. 11) — der Slice, der den Weg baut, trägt den Fall, für den
  Quellenlauf [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), für den
  Austritt [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md). §3 nennt vor dem
  Code, welche Wege der Bestand führt.
- `jobs` mit den Urhebern je Auftrag und die Prüfung unbekannter Urheber gegen jede Identität (`SPEC-386` Nr. 3 und
  Nr. 9 a), Fassung nach Lastenheft 0.115.0) —
  [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md). Stelle
  Nr. 8 wird
  vor dem Start gegen den geltenden Wortlaut gelesen.
- `validations = NONE` und Beziehungen als Änderung des `ObjectWriter` (Nr. 11) —
  [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) lässt beides zu. Hier bleibt `NONE` abgewiesen;
  der Fall belegt die Reaktion.
- Mehrere Änderungen je Aufruf (Nr. 11) — [slice-770](slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) in
  `wave-005-iam`, unmittelbar vor [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md): Kein Aufrufer in
  dieser Welle nutzt sie, und sie brauchen eine gemeinsame Rechteprüfung. Bis dahin weist `ObjectWriter` sie mit
  `IllegalArgumentException` ab; der KDoc am Vertrag nennt diese Grenze.
- Keine Änderung der Spezifikation — eine Lücke geht als Frage an die Spezifikation (Rückführung in §4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Unbekannte Antwort (Nr. 6): Ein `Reject` mit einem anderen Code wirkt am Befehl und in der Neuberechnung wie
      `POLICY_UNAVAILABLE` (RC-1, RC-2).
- [ ] Vertrag von `ObjectWriter` (Nr. 11): Mehrere Handelnde sind zulässig, der erste Handelnde steht im
      Audit, und eine verletzte Vorbedingung ist `IllegalArgumentException` vor jedem Datenzugriff (SV-1, SV-3, SV-4).
- [ ] Belege (Nr. 8, 9, 18): Jede übrige Zelle aus §3 hat ihren Fall mit seiner Spezifikationsstelle im KDoc und einer
      roten Mutation, die in einem eigenen Arbeitsbaum läuft (`AGENTS.md` §6). Ein vorhandener Fall, der eine Zelle ganz
      trägt, bekommt allein den Tag. Der Hauptcode bleibt dort; ein roter Fall ist eine
      Planänderung. Ausgenommen ist RE-1, aufgenommen am 2026-12-25 aus
      [slice-785](slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md): Dort ändert sich
      der Hauptcode der drei Relationswege.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; der Slice ändert sie nicht |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectMutationRights.kt`, `RecalculationRightCheck.kt` | update | Anderer Code als die drei der Spezifikation wird `POLICY_UNAVAILABLE` (Nr. 6) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt`, Aufrufer in `ObjectComponent.kt` und `ObjectProcessObjectCommands.kt`, soweit ihr Handle sich ändert | update | Mehrere Handelnde, Vorbedingungen, `actor` (Nr. 11) |
| `blf/core/blf-engine/src/test/` (`ObjectMutationCommandRightsTest`, `ObjectMutationRightsOrderTest`, `ObjectProcessObjectCommandsTest`, `ObjectProcessRelationCommandsTest`, `RecalculationRightCheckTest`, `RecalculationTest`, `EngineObjectWriterTest`) | update | Fälle zur Matrix |
| `ObjectComponent.kt` (Anlegen und Löschen einer Relation), `ObjectProcessRelationCommands.kt` · `write`, beide in `blf-engine` | update | die Ereignisse anhängen, bevor `applied` die Paare sperrt (`SPEC-440` Nr. 5 l); RE-1) |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt`, `AssignmentGateTest` | update | derselbe Umgang mit einem anderen Code bei `END_ASSIGNMENT` (Nr. 6) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ObjectWriter.kt` | update | KDoc nennt die Grenze: eine Änderung je Aufruf |
| `iam/application/open-iam-identity/src/test/` (`MutationGuardTest`) | update | Tag und fehlender Teil zu MG-1 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RC-1 | Nr. 6: Die Prüfung antwortet am Befehl mit `ACCESS_DENIED`; je am Objektport, bei einem Relationsbefehl, am Objektbefehl eines Prozesses und bei `END_ASSIGNMENT` | `POLICY_UNAVAILABLE`, auditiert ohne Angabe eines ausgewerteten Modells, nichts geschrieben; beim Prozess Wiederholung ohne Versuch | Unit | je Stelle: fremder Code weitergereicht; Modell als ausgewertet genannt |
| RC-2 | Nr. 6: dieselbe Antwort in der Neuberechnung, mit und ohne Vermerk | nichts geschrieben, kein Vermerk angelegt oder entfernt; der Auftrag wird wiederholt, `attempts` bleibt | Unit | Code zählt als Versuch; Attribut wird unbestimmt |
| VU-1 | Nr. 8: zwei Vermerke mit verschiedenen Urhebern; je eine Prüfung, die den einen beendet, und eine, die keinen beendet | die Urheber des anderen Vermerks werden mitgeprüft | Unit | allein die Urheber des geprüften Vermerks zählen |
| BE-1 | Nr. 9: rechterelevante Eingabe eines berechneten Attributs ohne gelaufene Prüfung, je im Befehl eines Principals und eines Prozesses | `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben | Unit | Schreiben ohne Prüfung |
| BE-2 | Nr. 9: dieselbe Eingabe durch das Zurückschreiben einer Berechnung; bei nicht auswertbarer Policy | geschrieben bzw. nach `SPEC-386` Nr. 9 a) (3) wiederholt; keine Abweisung aus Nr. 5 | Unit | Zurückschreiben abgewiesen |
| SV-1 | Nr. 11: leere Änderungsmenge; mehr als eine Änderung (Grenze, §1); leeres `actors`; `NONE` außerhalb seiner Wege; fremdes und schon verwendetes Handle | je `IllegalArgumentException` vor jedem Datenzugriff, ohne Kennung, Code und Audit | Unit | je Prüfung entfällt; andere Ausnahme |
| SV-3 | Nr. 11: zwei Handelnde | `actor` jedes Audit-Ereignisses ist der erste; beide gehen in Wächter und Prüfung ein | Unit | letzter im Audit; allein der erste geprüft |
| SV-4 | Nr. 11: `actor` je Weg, den der Hauptquelltext führt: Principal, Prozess, Neuberechnung, Anwenden des Löschprotokolls | der Eintrag, den `SPEC-440` Nr. 6 b) je Weg nennt; die Urheber allein in `causes` | Unit | Urheber als `actor` |
| MG-1 | Nr. 18: genanntes pseudonymisiertes Attribut: Vergleich gleich, verschieden, fehlt; geführtes Attribut ohne Pseudonymisierung | gespeicherte Form und genannt; genannt mit neuer Form, `ATTRIBUTE_SOURCE_MANAGED`; nicht genannt, `PSEUDONYMIZATION_UNAVAILABLE`; `ATTRIBUTE_SOURCE_MANAGED` | Unit | nicht verglichenes Attribut genannt |
| RE-1 | Anlegen und Löschen einer Relation über den Objektport, Relationsbefehl eines Prozesses, je mit einem Teilnehmer, der sperrt | die Ereignisse sind angehängt, bevor der Teilnehmer läuft (`SPEC-440` Nr. 5 l)) | Unit | Teilnehmer zuerst, je Weg |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 1 a): unbekannte Antwort | RC-1, RC-2 |
| `SPEC-386` Nr. 9 a) (2): Urheber eines anderen Vermerks | VU-1; Beiträge und Urheber des endenden: Ausnahme, [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) und [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) |
| `SPEC-386` Nr. 4 f) und Nr. 5: Eingabe ohne Prüfung | BE-1, BE-2; Lauf einer führenden Quelle und `SPEC-361` Nr. 2: Ausnahme, [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| `SPEC-440` Nr. 6 b): Vorbedingungen, Mengen, `actor` | SV-1, SV-3, SV-4; mehrere Änderungen: Ausnahme, [slice-770](slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md); Rollenänderung, Angebot, Anfrage und Kampagne: Ausnahme, die Slices in `wave-005-iam`; fälliger Austritt: [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md); Einschränkungsprotokoll: [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); erlaubtes `NONE`: [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) |
| `SPEC-366` Nr. 1 a), `SPEC-356` Nr. 7: Vergleichsinformation | MG-1 |
| `SPEC-440` Nr. 5 l): Ereignisse vor dem Teilnehmer | RE-1 an den Relationswegen |
| DoD Unbekannte Antwort / Vertrag von `ObjectWriter` / Belege | RC-1, RC-2 / SV-1, SV-3, SV-4 / VU-1, BE-1, BE-2, MG-1, RE-1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-561](slice-561-angebotslage-und-staende-der-waechter-bauen.md) liegen in `done/`; alle drei ändern die
Schreibwege von `blf-engine`. Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-engine` (Ort: die Pläne in
`in-progress/`). Das [Planreview](../../../reviews/2026-12-25-slice-568-569-plan-review.md) ist bestanden und
eingearbeitet. Der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-434 und slice-561.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `END_ASSIGNMENT` in `open-iam-access` (Nr. 6) geht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Fälle anderer Module, die an der Abweisung den rohen Code der Prüfung erwarten, ändern sich mit. — **Ausgang:** bei
  Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
