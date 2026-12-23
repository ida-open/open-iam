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
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) (Bibliothek und IAM-Integration),
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) (Entscheidung dieses Slice).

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

- [x] **ADR:** Eine neue ADR ergänzt die bestehenden Entscheidungen zur Provisionierungsbibliothek. Sie vergleicht
      konkrete Alternativen, führt die Schärfungen, Grenzen, Konsequenzen und regulären Fitness Functions.
      Der Index ist nachgezogen. Die Kennung entsteht beim Architect; der Operator gibt `Accepted` nach dem
      gemeinsamen unabhängigen Review von ADR und Spezifikation frei.
- [x] **Spezifikation und Sicht:** Die technische Ausführung von
      [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a)–i),
      die Festlegungen aus §3 und sämtliche Akzeptanzkriterien sind vollständig und widerspruchsfrei geregelt.
      Die Spezifikation enthält die technische Anforderungszuordnung, eine aktualisierte Anforderungsmatrix,
      eine Historie-Zeile und die regulären Fallkennungen. Die Sicht zeigt die verbindliche interne
      Klassifikation vor der Schreibentscheidung. Die geltenden Zusagen der IAM- und generischen Provisionierung
      sind gemeinsam abgeglichen; §7 verankert die Satztabelle und die Nachweise des Normabgleichs.
- [x] **Bau-/Abnahmeanschluss:** Die Bau-Zellen, Zustands- und Satztabelle nach §3 von
      [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) enthalten jede
      normative
      Anforderung und jedes Akzeptanzkriterium mit regulärem Testträger, beobachtbarem Orakel, dokumentierter
      Mindestaktion und Nachweisform nach den geltenden Regeln. Der Plan benennt die konkreten Datei- und
      Komponentenpfade sowie die unveränderten Vertrags-/Signaturbelege. Der vollständige Bau bleibt 541 zugeordnet.

### Abnahme- und Closure-Pflichten

- [x] Vor der Spec-Änderung enthält §3 eine Satztabelle der betroffenen vorhandenen Sätze des integrierten
      Normstands von 559 und der neuen Lastenheftzusage. Jede Zelle benennt ihren Ausgang und jede neue Zusage
      einen vollständigen regulären Abnahmeträger.
- [x] Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) im frischen Kontext mit
      ADR, Spec, Sicht und Bauanschluss gemeinsam; höchstens eine gezielte Nachschau über behobene Befunde
      (abweichend erfüllt: fünf Nachschauen, §7 V-4).
      Bericht unter `docs/reviews/` und menschliche Freigabe der gemeinsam geprüften Entscheidung.
- [x] Unabhängige Verifikation belegt die Liefer-Punkte am tatsächlichen integrierten Inhalt.
- [x] `make spec-abdeckung` liefert die aktuelle Matrix aus den vorhandenen Belegen; offene Bau-Fälle bleiben
      als fehlende Nachweise sichtbar. Die Closure enthält keine Aussage über bereits implementierte Klassifikation.
- [x] Die Dateiliste in §7 belegt die E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7; bei einem Auslöser fährt die
      Closure jedes vorgeschriebene E2E-Target seriell auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; eine genannte
      Einheit wird mit `make integration-test` gefahren und ihre Stempel committet
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

**Bau-Zellen:** Der Zustandsraum und die vollständige Zuordnung aller Akzeptanzkriterien stehen in §3
von [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Im gemeinsamen Entwurf
führt der Architect für jede Zelle die tatsächliche normierte Aussage, den konkreten Fall und dessen Beobachtungen
nach. Der Bau nutzt die regulären Bibliotheks-Unit- und Vertragsläufe mit einer Beispiel-Fachdomäne und kontrollierten
Doubles sowie die bereits bestehenden IAM-Verträge und deren Abnahmeläufe. Die Klassifikation selbst benötigt
keine zusätzliche Testumgebung. Die konkrete Zuordnung auf dem integrierten Stand aus 559 trägt
`PRV-CT-40` bis `PRV-CT-68` und die
vorhandenen `PRV-CT-01` bis `PRV-CT-39` und `PTC-CT-01` bis `PTC-CT-07`. Die Nachweise der Connector-Version
und sicheren Bindung bleiben vollständig erhalten. Der gemeinsam zu prüfende Vorschlag steht in
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md), einschließlich der
konkreten vorgeschlagenen generischen Übernahmefreigabe und Rückgabeform (normierte Semantik, Signatur unverändert).
Die 29 Fallzellen und die konkreten geplanten Datei-/Komponentenpfade sind in §3 von 541 verankert.

**Satztabelle des Architect vor der Normänderung, Basis `0ab251826`:** Geltender Vorgängerstand der Fachnorm
ist `074240028` (559 ist auf `main` abgeschlossen). Die folgenden Zeilen ordnen die betroffenen Sätze und ihre
Ausgänge dem Norm- und Abnahmeentwurf zu. Die konkreten Angaben werden anschließend gemeinsam reviewed.
Die neuen Fallkennungen folgen der vorhandenen PRV-CT-Liste. K01 bis K29 in der Tabelle bezeichnet die 29
Akzeptanzkriterien in Lastenheftreihenfolge und liegt auf `PRV-CT-40` bis `PRV-CT-68` (je K plus 39).
Auch verkürzte Bereichsangaben bezeichnen diese Kriterien. Der vollständige Bauanschluss steht in 541.

| Stelle am festen Normstand | Ausgang und konkrete Festlegung für den Entwurf | Lastenheft / Nachweisbezug |
|---|---|---|
| Einleitung zu fachdomänenunabhängiger Provisionierung und [LH-FA-62.a](../../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung) Nr. 1–3, Matrix (SPEC-280) | Erhalten. Eigene technische Ausführung der neuen Anforderung mit Verweisen auf die einschlägigen SPEC-Stellen. Matrix: neue Zeile mit allen neuen regulären Fällen und SPEC-674 bis SPEC-682; die Zeile zu [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) führt zusätzlich `PRV-CT-48`, ihr übriger Inhalt samt SEC-227 bleibt. Historie-Zeile mit der Annahme. | a–i, alle 29 Kriterien |
| SPEC-674 Nr. 1, Modultabelle und a–c | In `blf-provisioning` interne Klassifikation und Vollzug ihrer Mindestaktionen ergänzen. Ports, Abhängigkeitsrichtung und ARCH-NEG-38/39 bleiben. Gemeinsame Fachdomänen-Bibliothek, optionaler BLF-Kern. | b, g–i, K28/29 |
| SPEC-674 Nr. 2 | Zustandsmaschine, Worker und IAM-Aufruf `PROVISIONING_ORDER` erhalten. Ergänzen: der Worker bindet das ermittelte Situationsergebnis und seine Mindestaktionen an reale Abgleich-/Schreib-/Verifikationsentscheidungen. | a, g, h, K01–05/23/28 |
| SPEC-674 Nr. 3, Form von `OrderStore`, `ProvisioningOrder`, `OrderState`, `OperationResult`, `ReleaseCheck`, `RestrictionLedger`, `RestoreHold`, `ProvisioningAuthority`, `AuthorityOperation` | Alle öffentlichen Signaturen und Semantiken erhalten. Autorisierungsentscheidung ADOPT und bereits vorhandene Freigabe des konkreten Sollzustands tragen die individuelle Übernahme; keine neue AuthorityOperation. `RELEASE_REMOVAL` bleibt erforderlich. `BINDING_REOPEN` behält gesonderten Nachweis. | d–f, K19/20/21/29 |
| SPEC-674 Nr. 3 a–d | Persistenz von Auftrag und bestehende IAM-Adapter, fachliche Freigabe, Einschränkungsledger und Restore-Split bleiben. Der interne Nachweis von Klassifikation und Beschränkungen darf nie einen Auftrag freigeben. | e–h, alle Schutzfälle |
| SPEC-674 Nr. 4 und a–e | Migrierte öffentliche IAM-API und IAM-Schema-Zusagen, Betreiberbindung/Version, Authority-Aktionsabbildung, Restore und Referenzerhalt unverändert. Individuelle IAM-Vorschau SPEC-364 und genehmigte Automatik SPEC-365 ausdrücklich abgrenzen. Gemeinsame Schutzentscheidung nimmt die tatsächlich vom IAM-Vertrag belegten Fakten auf; sie ersetzt keine IAM-Einstufung. | c, d, g, K19–21/26/29; bestehende PRV-CT-27/32/35–39 |
| SPEC-674 Nr. 5 | Veröffentlichung und Coverage-Erstlauf unverändert. | g, K29 |
| SPEC-675 Nr. 1 | Deklarative `ResourceClass`, `keyFields`, Felder, Merge, `onLastDemand`, Operationsfreigabe, Grants erhalten. Schlüsselwerte nur dort als stabile Identität werten, wo vorhandener Zielvertrag/Config dies nachweist; veränderliche Namen und bloße Sollgleichheit genügen nicht. Keine Korrelationssprache ergänzen. | a–c, i, K01/22/23/29 |
| SPEC-675 Nr. 2, `ResourceRef`, `Demand`, `DesiredState`, `RemovalRelease`, Nr. 2 a | Unverändert eindeutige Ressourcenbindung und Menge lebender Bedarfe, explizite Entfernung von `demandId`. Ergänzen: belegte lebende Bedarfe, Vollständigkeit des autoritativen Bestands und Zielabwesenheit sind getrennte Tatsachen. Unvollständige Ermittlung kein Beleg eines letzten Entfalls. | e, K06/08/09/10 |
| SPEC-675 Nr. 2 b | Ändern: letzter vollständiger Entfall bei vorhandener eigener Ressource wird vor Behandlung stets verwaist/gemeldet, auch wenn `DISABLE` oder `REMOVE` fachlich autorisiert ist. `RETAIN` unverändert, `DISABLE` nur erlaubt/autorisiert/auditiert, `REMOVE` setzt ausdrücklich autorisierte Löschvorgabe, freigegebenen `DELETE`, Eigentum und alle bestehenden Prüfungen voraus. Nachgewiesene Zielabwesenheit hat Vorrang. | e/f/h, K06–12 |
| SPEC-675 Nr. 3 a–c und Nr. 5 a–b | Ganze Regel der unabhängig belegten Bereichsabgrenzung/Koordination, freigegebenen Connector-Identität/-Version, Bindungsrevision und Sperrgrundpräzedenz erhalten. Klassifikation je aktuell betrachteter Ressource ist zusätzliche Ressourcenaussage, keine Bindungsfreigabe. | a/c/h, K05/10/29; PRV-CT-28–39 |
| SPEC-675 Nr. 4 erster Satz (ohne Ownership-Eintrag stets Fremdbestand) | Ersetzen durch vollständige situationsbezogene Entscheidung über nachgewiesenen aktuellen Treffer, Schutzgrenze, stabile Kennung und eigene Ziel-/lokale Eigentumsbelege. Ohne Eintrag und ohne eigene Merkmale bei eindeutigem Befund fremd. Ohne Eintrag mit einem tatsächlich nachgewiesenen eigenen, gebundenen Beleg ist eine sichere Zuordnung möglich; eigene Merkmale oder Gleichheit als bloße Behauptung genügen nicht. | a–c, K01/03/04/22–27 |
| SPEC-675 Nr. 4 `CREATED`, `ADOPTED`, `managedFields`, `managedMembers`, Typ `Ownership` | Typ unverändert. Private, am Ressourcenbestand persistierte belastbare Identitäts-/Eigentumsbelege an Mandant, Fachdomäne, Bindung, Ziel/Scope, Ressource und stabile Kennung koppeln. Eigentum an einer Ressource und Umfang bleiben getrennt. Merkmalsnachzug nur bei nachweislich fehlendem eigenem Merkmal und nachgewiesen keinem fremden, unterstützt/freigegeben; im gleichen Auftrag. Bei Marker-Unsupported lokaler Beleg trägt ohne Nachzug. ADOPTED wird nur wahrheitsgemäß anhand der fachlich freigegebenen, vollständig verifizierten Übernahme geführt, offenstehende Übernahme ist keine allgemeine Schreibberechtigung. | c,d, h, K19/21/24–27 |
| SPEC-675 Nr. 5 `adopt`, `releaseRemoval`, `resource`, `ResourceView.orphaned` | Signaturen erhalten. Explizite individuelle, vorab ausgewiesene Übernahme als einziger fremder Schreibfall unter vorhandener ADOPT-Autorisierung und Sollfreigabe. `orphaned` bildet aktuellen beweisbaren Zustand ab, nicht den gewählten Retain/Disable/Delete-Weg. Keine neuen public Situation-Enum-Werte. | d/e, K04/19–21/07/09/29 |
| SPEC-676 Nr. 1 einschließlich `DesiredStateRecorder`, `RecordResult`, expliziter `removed` | Form und atomare Aufnahme der Absicht unverändert. Tatsächlicher vollständiger autoritativer Bedarf darf allein aus belegter vollständiger Ermittlung hervorgehen. Nicht mitgelieferte Bedarfe sind keine expliziten Entfälle. Deklarative Ableitung, keine ausführbare Klassifikations-/Hook-Logik. | b/e/i, K06/08/09/29 |
| SPEC-676 Nr. 2 | Merge, Erhalt verbleibender Bedarfe und echte Konfliktsperre bleiben. Vollständigkeit der Bedarfsmenge vor Removals; ausgewiesene Situation allein hebt Konflikt nicht auf. Endstand: Die Konfliktsperre gilt ohne vorrangige Schutzmaßnahme. | e/g, K06/07/09 |
| SPEC-676 Nr. 3 | Autorisierte, eindeutig priorisierte Schutzmaßnahmen erhalten. Technisch nicht zulässig trotz Klassifikation: `PROTECTIVE_MEASURE_BLOCKED` mit bestehender Sicherheitsmeldung. Kein Wegfall von Schutz-/Schreibsperren. Endstand: Erweiterungssperre der ganzen Ressource mit Beginn, Wirkung, Ende und Restore (a) bis d)); nicht vorrangige Maßnahme mit Widerspruch unter der Konfliktsperre. | a/e/h, PRV-CT-19/35 |
| SPEC-677 Nr. 1 a–e | Endstand: e) neu, ein jüngerer Auftrag wartet auf den laufenden Schreibaufruf des älteren; unter der Erweiterungssperre kein erweiternder und kein neutraler Auftrag. Im Übrigen Wirkungstrennung, einschränkender Vorrang, IAM gemischte Restore-Aufträge unverändert. Klassifikation ergänzt Entscheidung über jeden tatsächlich ausführbaren Teil. | d–h, K06/07/19 |
| SPEC-677 Nr. 2 a | Geltende 559-Reihenfolge/Fehlerpriorität, aktuelle Revision und Connector-Zulassung unverändert; vor jeglichem Connector- oder Secret-Zugriff erforderliche Bindungsprüfung. Ein aktueller Abgleich erfolgt nur in erlaubtem Lesekontext und auf freigegebener Umsetzung, auch nach Versionsneufreigabe. | a/b, PRV-CT-29/38/39 |
| SPEC-677 Nr. 2 b–d | Aktualität, `ReleaseCheck`, Ressourcen-/Konfliktsperre halten. Die Lesung zur Aufklärung eines UNKNOWN darf unter bestehender Sperre erfolgen, der Versand erst nach belegter sicherer Fortsetzung. Neue Klassifikationssperre ersetzt keine alte Sperrursache. | c/f/h, K13–18 |
| SPEC-677 Nr. 2 e | Präzisieren: aktuelle Ziel-/Verwaltungs-/Eigentums-/Bedarfsfakten des regulären Vorab-Abgleichs gehen vor Versand in die Klassifikation. Verbindliche Situation/Mindestaktion; Abwesenheit und freigegebenes Abwesenheitssoll erledigen ohne Schreibzugriff bei vollständiger Verifikation unter bestehender UNKNOWN-Regel. Nur `CREATE` bei belegter Abwesenheit und freigegebener Anwesenheit sowie fachlich freigegebene, bindungsgeprüfte Erstübernahme als spezielle Fälle ohne vorheriges eigenes Zielobjekt. Für letztere ausschließlich nach SPEC-675 Nr. 4/5. Keine Erweiterung irgendeiner IAM-Zieloperation. | a–h, K01–27 |
| SPEC-677 Nr. 2 f–g | Restore-Split und Fencing unverändert. Die neue Mindestaktion muss auch für Entzug, gemischten Auftrag und reguläre Folgeoperationen gelten; keine Abkürzung durch Wiederaufnahme. | f/g/h, PRV-CT-08/09/25/35/38 |
| SPEC-677 Nr. 3, erster Absatz, Aufhebung der Schreibsperre | Präzisieren: ursprünglichen Aufruf und seine tatsächliche Wirkung getrennt vom generellen Eigentum behandeln. Nachweis der konkreten Auftragswirkung verlangt vollständige Sollverifikation und kein erneutes Schreiben; ohne Nachweis behalten UNKNOWN und Sperre die drei belegten Fortsetzungswege. Jeder neue Versuch nutzt aktuelle Fach-/Technikgrenzen; Zeitablauf allein nie Freigabe. | f, K13–18 |
| SPEC-677 Nr. 3, zweiter Absatz, Versionswechsel | In Gänze erhalten, auch bei nachträglichem Wirknachweis: tatsächlich früherer und aktueller Kontext, offene Gründe, verzögerte Sichtbarkeit, gültige Garantien; manual decision oder neue Bindung allein hebt Sperre nicht auf. | f, K14/15/17/18; PRV-CT-36/37 |
| SPEC-677 Nr. 4 | Vollständige Sollverifikation und Teilergebnisse behalten. Nach Lesen neue Klassifikation; `APPLIED` allein weder bestätigtes Soll noch vollständige Übernahme. Keine Kompensation als Automatik. | f/h, K01/13/16–20 |
| SPEC-677 Nr. 5 | `RESUME` liest und klassifiziert auf aktuellen Fakten, keine von der Autorisierung implizierte technische Eignung oder Sperraufhebung; `DISCARD` löscht offene unbekannte Wirkungsrisiken nicht. | f, K14/15 |
| SPEC-678 Nr. 1 `ReadResult`, `InventoryPage`, `TargetSession`, `WriteOperation`, `WriteOutcome` | Signaturen bestehen. Aussagen differenzieren: vorhandene Fakten, belegbare stabile Identität, eigener/fehlender/widersprechender/unbestimmbarer Marker, sichere Abwesenheit, nicht lesbar. Keine zusätzliche Treffermenge; ein `FOUND`-Resultat allein keine unbewiesene Identitäts- oder Eigentumsgarantie. Tatsächlich verfügbare, vertraglich nachgewiesene Feldfakten sind zulässig. Keine Klassifikations-Netzabfrage. | a–d, K03/22–27/29 |
| SPEC-678 Nr. 2 | Deskriptor und exakte Identitäts-/Versions-/Produkt-/Konfigurationsbindung, vertragserwiesene Operationen und Garantien erhalten; `CONVERGENT_SET` etc. konkret nach LH63 f) an tatsächliche Garantie gebunden. `ownershipMarker = true` besagt Unterstützung, kein individueller positiver Markerbeleg. Kein neuer Deskriptorparameter. | b–f, K13–18/24–27/29 |
| SPEC-678 Nr. 3 | Redaction unverändert, auch bei Klassifikationsbelegen. Zielwerte kommen nicht in Audit, Log, Trace oder Metrik; sicherer Vorschaupfad unter einschlägigem Fachvertrag. | c–h, K19/20/28/29 |
| SPEC-679 Nr. 1 und Typen `InventoryRun`, `DriftHandler`, `Drift` | Unvollständige Bestandsaufnahme liefert keine Abwesenheits-/Verwaist-Aussage aus fehlenden Seiten; vorhandene aktuelle tatsächliche Schutzbefunde gelten unabhängig davon. Driftbehandlung bleibt deklarativ innerhalb der Mindestaktionen; `RESTORE` keine Erlaubnis zur Übernahme oder zum Schreiben fremder/mehrdeutiger/außerhalb liegender Objekte. Unter der Erweiterungssperre (SPEC-676 Nr. 3) erzeugt `RESTORE` allein einen einschränkenden Auftrag. Öffentliche Typen und eigene IAM-Einstufungen erhalten. | a/e/g/h, K05/08/10/28; PRV-CT-19 |
| SPEC-679 Nr. 2/3 | Meldung, auditierte Behandlung, nachweisbare Sperren und aktuelle Situation intern im Bestand, Auftrag und vorhandenen Audit-/Diagnoseformen mit Namen, interner Referenz und Ursache. Keine öffentlichen Felder ergänzen. Bei nicht aufklärbarem Fall keine unbeschränkte Aussage über Zielbestand. Persistente lokale Belege dürfen keine fremden Mandanten/Bindungen bedienen. | c–h, K03–05/07/13–15/25–28 |
| SPEC-680 Nr. 1, 3 und 4 | Schutzregeln und IAM-Sonderbindung vollständig erhalten; Erfolg eines lesenden Abgleichs hebt niemals Restore-Sperre auf. | e/f/g, PRV-CT-08–10/25/35/36 |
| SPEC-680 Nr. 2 | Ergänzt: Der Restore entzieht keinen Vollständigkeitsbeleg, der Entzug wartet auf keinen Aufbau; gehemmt ist er allein durch einen vom Restore unabhängigen Grund. Übrige Wirkung erhalten. | e/f, K09 (PRV-CT-48); PRV-CT-08/09/25 |
| SPEC-681 | Bestehende Fehlercodefolge nach SPEC-675/677 präzisieren; situationsbezogene Meldung und Sperrgrund außerhalb der Codes unterscheidbar. Keine neue ErrorCode-Konstante im öffentlichen Bestand postulieren. `OWNERSHIP_MISSING`, `FIELD_NOT_MANAGED`, `REMOVAL_NOT_AUTHORIZED`, `INVENTORY_INCOMPLETE`, `WRITE_LOCKED` sowie geltende IAM-Ursachen-/Auftragsfolgen gegeneinander lesen. | c–h, K03–05/07–10/14/15/26/27 |
| SPEC-682 Nr. 1/2 | PRV-CT-01–39 und PTC-CT-01–07 erhalten; ergänzt sind allein PRV-CT-05 (Warten auf den laufenden Aufruf des älteren Auftrags) und PRV-CT-19 (ausstehender erweiternder Auftrag neben der Schutzmaßnahme). Neuer eigener Bibliotheks-Fallblock zu [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) (`PRV-CT-40` bis `PRV-CT-68`). Keine neuen Connector-Vertragsfälle, die zusätzliche Fähigkeiten zusagen. Bestehende PTC-Fälle tragen bereits zugesagte konkrete Wirksamkeit und Nachweisgrenze. | sämtliche Kriterien, K29 |
| SPEC-532 | Bestehenden öffentlichen Portsignaturstand und seine Prüfung nicht ändern; 541s bereits vorgesehener erster generischer Signaturstand umfasst ausschließlich die freigegebene Form vor 573. | b/i, K29 |
| ARC-222 Komponententabelle, Ablauf §4 und Schutzregeltabelle | Klassifikation vor Schreibentscheidung, Gebrauch autoritativer lokaler Belege und tatsächlich gelesener Fakten, anschließende Mindestaktion und vollständige Verifikation. Sicht zeigt Wiederaufnahme und No-Write-Fälle, keine neue Komponente mit eigener Autorisierung. | a–h |
| ARC-223 Porttabelle und Grenzen | Vorhandene Portgrenze und Kompositionszuordnung, keine neuen Fähigkeiten oder Hook-Kante. | b/i |
| ARC-005/043 sowie IAM-SPEC-137/138/363–365 | Übernahme, Abgleich, IAM-Ausgänge und bestehende State Machine unverändert. Querverweis auf gemeinsamen internen Ablauf, nur wo tatsächlich nötig; keine Umdeutung der IAM-Bestandsaufnahme. | c/d/g/h, K19–21 |

**Gezielter Normabgleich R2 zu den Befunden der gemeinsamen unabhängigen R1-Prüfung:**

| Befund | Konkreter normativer Ausgang und Bauanschluss |
|---|---|
| F-1 – tatsächliche individuelle Freigabebindung | SPEC-675 Nr. 5 c/d: fachdomäneneigener autoritativer Freigabedatensatz und tatsächlicher Vergleich der übergebenen `adopt`-Argumente in der gebundenen bestehenden Driving-Port-Form. Vorhandener `OrderStore`-Adapter prüft tatsächliche Auftragsaufnahme und -änderung gegen die genaue freigegebene Wirkung, die bestehenden `ADOPT`-/`ReleaseCheck`-Aufrufstellen gelten für denselben tatsächlichen Bezug. `PRV-CT-58` beobachtet die tatsächliche Freigabe, Aufnahme, Vergleiche und jede einzeln fehlende konkrete Deckung. |
| F-2 – vollständiger autoritativer Bedarf | SPEC-676 Nr. 1: reale fachdomäneneigene Ermittlung und private quellgebundene Aufrufstellen derselben `DesiredStateRecorder`-Form; tatsächlich vollständig ermittelte Menge und ausdrücklich belegte Entfälle mit gleichem festgeschriebenem internem Bestand tragen den Nachweis. Tatsächlich unvollständige oder begonnene Erfassung lässt den Nachweis entfallen, reguläre Änderungen allein stellen ihn nicht her. `PRV-CT-48` prüft tatsächliche fachliche Quelle, Kompositionsbindung, vollständigen und unvollständigen Aufbau sowie Restore, Bestandsgleichheit und Rollback. |
| F-3 – bestehende IAM-Fehlerfolgen | SPEC-677 Nr. 2 e) (1–3): tatsächlicher IAM-spezifischer Befund und dessen Ursache/Fehlerpriorität nach SPEC-137/138/139/365 behalten ihre bestehende Folge. Die Nicht-IAM-Ausgangscodes sind kein Ersatz, die gemeinsame Situation und Mindestaktion bleiben; `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-60` und `PRV-CT-62` tragen den konkreten IAM-Anschluss. |
| F-4 – gesperrte Schutzmaßnahme | SPEC-676 Nr. 3 und SPEC-677 Nr. 2 d/e: nicht ausführbare fachlich autorisierte Schutzmaßnahme aufgrund der aktuellen Situations-/Bedarfsprüfung erhält die bereits vorgesehene Sicherheitsmeldung zusätzlich zum maßgeblichen Auftragsbefund. `PRV-CT-42`, `PRV-CT-48` und `PRV-CT-62` beobachten den tatsächlich gesperrten Auftrag und Audit, Outbox, Metrik. |

**Normabgleich R3 zu den Befunden der
[Nachschau](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r2-nachschau.md)** (geht in den genannten Punkten der
Zeile F-2 vor):

| Befund | Konkreter normativer Ausgang und Bauanschluss |
|---|---|
| N-1 – Restore und sofortiger Entzug | SPEC-676 Nr. 1 d) und e), SPEC-680 Nr. 2: Der Restore entzieht keinen Beleg; belegter Entzug und gefolgerte Entfernung sind getrennt. `PRV-CT-48` Zeilen 9 und 10, daneben `PRV-CT-09`, `PRV-CT-25`, `PRV-CT-35`. |
| N-2 – Beleg für `iam` | SPEC-676 Nr. 1 f), SPEC-674 Nr. 4 d): Die Ableitung des Paars trägt den Beleg, auch für Aufträge von vor dem Upgrade. `PRV-CT-48` mit Träger I, daneben `PRV-CT-27`. |
| N-3 – Umfang des Belegentzugs | SPEC-676 Nr. 1 c): allein die betroffenen Ressourcen, die ganze Fachdomäne nur bei nicht bestimmbarem Kreis oder Aufbau im Ganzen; Nachermittlung einzelner Ressourcen nach a) (2). `PRV-CT-48` Zeilen 3, 6 und 7. |
| N-4 – weiterer IAM-Auftrag bei Mehrdeutigkeit | SPEC-677 Nr. 2 d) und e) (1): eigener Vorab-Abgleich, bei fortbestehender Mehrdeutigkeit `MATCH_AMBIGUOUS`. `PRV-CT-42`. |

Die geschlossene Menge der Vorgänge am Vollständigkeitsbeleg steht mit ihrem Ausgang je Fachdomäne in SPEC-676
Nr. 1 g). Die Bau-Zellen mit roter Mutation stehen in §3 von 541.

Codeabgleich nach der [Nachschau R3](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md) (P-1, P-2):
Löschen ohne Vollständigkeitsbeleg ist `REMOVAL_NOT_AUTHORIZED`, ein mehrdeutiger Befund geht mit `WRITE_LOCKED` vor
(SPEC-675 Nr. 2 b), SPEC-676 Nr. 1 e) (3) und (4), SPEC-677 Nr. 2 e), SPEC-681, `PRV-CT-46`, `PRV-CT-48`). Die Zeilen 3
und 4 der Tabelle unterscheiden Aufbau und Nachermittlung wie SPEC-676 Nr. 1 a).

Schutzfolge nach der
[Nachschau des Nachtrags](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag-nachschau.md)
(Q-1, Q-2): Neben einer zurückgehaltenen oder widersprochenen Schutzmaßnahme gilt die Erweiterungssperre mit Beginn,
Wirkung, Ende und Restore nach SPEC-676 Nr. 3; Nr. 1 e) (1) und (4), Nr. 2 und SPEC-677 Nr. 1 sind darauf abgestimmt.
`PRV-CT-19` und `PRV-CT-48` beobachten den ausstehenden erweiternden Auftrag, `PRV-CT-46` nennt den Code allein bei
REMOVE. Nach der
[zweiten Nachschau](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag2-nachschau.md) (S-2, S-3) wartet ein
jüngerer Auftrag außerhalb von `iam` auf den laufenden Schreibaufruf des älteren (SPEC-677 Nr. 1 e), `PRV-CT-05`), und
`PRV-CT-48` nennt den Vorrang der Schutzmaßnahme.

**Zuordnung Satz zu Zelle** für SPEC-676 Nr. 3 und SPEC-677 Nr. 1 e) und Nr. 2 e), nach der
[Verifikation](../../../reviews/2026-12-22-slice-573-verifikation-abschluss.md) (V-1). „Zelle“ mit Fallkennung oder
Stelle meint die Bau-Zellen zum Vollständigkeitsbeleg, Z-01 bis Z-30 die ergänzenden Bau-Zellen, eine Fallkennung ohne
Zusatz die Fallzeile; alle stehen in §3 von 541 bzw. in SPEC-682.

| Satz | Zelle |
|---|---|
| **676 Nr. 3** Vorgabe mit `protective`; Vorrang bei einziger höchster `priority`; allein der einschränkende Teil läuft | Zelle `PRV-CT-19`; Z-01, Z-02; `ABSENT` Z-28, `DISABLE` Z-29 |
| Schreibsperre: nicht ausführbar, `PROTECTIVE_MEASURE_BLOCKED` | Z-03, Z-14 |
| Abweisung durch Situations- oder Bedarfsprüfung: dieselbe Meldung | Z-26 |
| Nicht vorrangig mit widersprechendem Bedarf: Konfliktsperre, kein Entzug, Meldung | Z-02, Z-28, Z-29 |
| Leitsatz: Kein Auftrag stellt her, was die Maßnahme einschränkt | Zellen `PRV-CT-19`, `PRV-CT-48`; Z-04 bis Z-06; `CREATE` Z-28, `ENABLE` Z-29 |
| a) (1) Beginn bei Widerspruch, `PROVISIONING_CONFLICT` | Zelle `PRV-CT-19` |
| a) (2) Beginn ohne Beleg, auch ohne bekannten Widerspruch | Zelle `PRV-CT-48`; Z-05 |
| a) späterer Beginn | Z-04 |
| b) `desiredVersion` steigt, ausstehende Aufträge überholt | Zellen `PRV-CT-19`, `PRV-CT-48`; Z-06 |
| b) Warten auf den laufenden Aufruf; unbekannter Ausgang | Zelle `PRV-CT-05`; Z-03, Z-14 |
| b) ganze Ressource, kein erweiternder und kein neutraler Auftrag, auch nicht aus Abweichung | Zellen `PRV-CT-19`, `PRV-CT-48`; Z-06 |
| b) einschränkende Aufträge laufen, auch der noch offene belegte Entzug | Zelle `PRV-CT-48`; Z-07 |
| b) daneben Konflikt nach Nr. 2 | Z-01 |
| c) Ende durch Beleg und gelösten Widerspruch; neue `desiredVersion`, Entzug zuerst | Zellen `PRV-CT-19`, `PRV-CT-48` (Nr. 3 c), d)) |
| c) Ende durch ausdrücklichen Entfall; verbleibender Konflikt | Z-08 |
| c) kein Ende durch Zeitablauf, Neustart, manuelle Entscheidung | Z-09 |
| d) gemeinsamer Sicherungsstand, Freigabe hebt nicht auf | Zelle `PRV-CT-48` (Nr. 3 c), d)) |
| d) erneut angewandte Maßnahme; `iam` ohne Sperre | Z-10; Z-11 |
| **677 Nr. 1 e)** kein Versuch neben älterem in `IN_PROGRESS` oder `RECONCILING`; Lesen und Verifizieren erst danach | Zelle `PRV-CT-05`; Z-12 |
| jede Art, auch der Entzug einer Schutzmaßnahme | Zelle `PRV-CT-05`; Z-12 |
| der ältere beginnt keinen weiteren Aufruf und verlässt den Zustand | Z-13 |
| unbekannter Ausgang, abgelaufene Lease | Zelle `PRV-CT-05`; Z-14 |
| anderer Zustand hält nicht auf | Z-15 |
| Warten ist kein Fehler, kein Versuch, keine Meldung | Z-16 |
| `iam` nach `SPEC-225` Nr. 3 | Z-17 |
| **677 Nr. 2 e)** Operation, Fähigkeit, Eigentum, Umfang mit Code und `QUARANTINED` | `PRV-CT-13`, `PRV-CT-22`; Z-18 |
| Vorab-Abgleich liefert die Fakten; Mindestaktion verbindlich; Codes und Meldung außerhalb von `iam` | Z-18 |
| `iam`: gemeinsame Situation, IAM-Folgen gehen den allgemeinen Codes vor | Z-20, Z-21 |
| (1) mehrdeutiger Treffer, auch auf schon gesperrter Ressource; Wiederaufnahme prüft erneut | `PRV-CT-42`; Zelle `SPEC-677` Nr. 2 d), e) (1) |
| (2) fremd und außerhalb, `SCOPE_VIOLATION`; lesender Fremdbestand, Sonderfall, Erstübernahme | Z-21 |
| (3) spezifische IAM-Ursachen, Lesefehler ohne `RECONCILING` | Z-21 |
| (3) unbestimmbarer Befund: `WRITE_LOCKED` in `RETRYABLE`, dann `RETRIES_EXHAUSTED`; kein neuer Ursachencode | Z-20 |
| (3) Sperre wegen unbekannten Ausgangs bleibt; Aufklärung hebt allein die Mehrdeutigkeit auf | Z-22 |
| keine Wirkung ohne Klassifikation; Schreiben ohne eigenes Zielobjekt allein bei Anlage und Erstübernahme; fremd unverändert | Z-23 |
| gewünschte Abwesenheit ohne Schreibzugriff, vollständige Verifikation | Z-24 |
| ohne Beleg gilt 676 Nr. 1 e); `DELETE` ohne Beleg oder Löschfreigabe; übrige Codes bei `DELETE` | Zelle `SPEC-676` Nr. 1 e); Z-19, Z-28 (3) |
| Befund an den Stand gebunden; übrige Prüfungen je Schreibaufruf | Z-25 |
| Sicherheitsmeldung, auch bei bestehender Sperre, ohne den Code zu ersetzen | Z-26 |
| zulässige Schutzwirkung läuft weiter | Zelle `PRV-CT-19`; `PRV-CT-35` |
| Befund allein an der erlaubenden Operation hält den Entzug nicht auf | Z-27 (unter Sperre), Z-30 (bei `NONE`) |

Die regulären 29 Fälle aus der neuen Anforderung und sämtliche bisherigen Bibliotheks-/Connector- und IAM-Fälle
bleiben verpflichtend. Die öffentlichen Deklarationsblöcke sind unverändert. Die Fachdomänenkomposition bindet
vorhandene Portformen; der Entwurf führt keine öffentlich wählbare zusätzliche Eigenschaft für Vollständigkeit,
Vorschau, Freigabe oder Connector-Belege ein.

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
  löst die Rückführung nach §4 aus. — **Ausgang:** entfallen. Die Verifikation ordnet a) bis i) der Anforderung je einer
  Ausführung zu; was die Fakten nicht belegen, hat einen konservativen Ausgang (`SPEC-675` Nr. 6, `SPEC-676` Nr. 1,
  `SPEC-677` Nr. 2 e)). Ein Normkonflikt blieb nicht, die Rückführung trat nicht ein.
- Die Klassifikation berührt bereits normierte Zulassungs-, Schutz- und IAM-Regeln sowie die Connector-Version
  aus 559. Die Satztabelle und der gemeinsam geprüfte integrierte Entwurf müssen deren Erhalt belegen.
  — **Ausgang:** entfallen. Die Verifikation fand die neun Deklarationsblöcke in `SPEC-674` bis `SPEC-682` unverändert
  und von den 46 bestehenden Fällen allein `PRV-CT-05` und `PRV-CT-19` ergänzt. Die im Entwurf verletzten Regeln
  (IAM-Fehlerfolgen F-3, Entzug nach Restore N-1) sind vor der Annahme geschlossen.
- Der geplante Bau in 541 umfasst weiterhin genau seine drei Liefer-Punkte. Zeigt die vollständige Fall- und
  Dateitabelle bei der Festlegung, dass eine weitere eigenständig abnehmbare Lieferung erforderlich ist, entscheidet
  der Planner vor dem Bau über einen tragfähigen Schnitt mit vollständiger Zuordnung aller Abnahmepflichten.
  — **Ausgang:** entfallen. Die Verifikation fand keinen vierten eigenständig abnehmbaren Gegenstand: Z-01 bis Z-27
  liegen in den Liefer-Punkten Bibliothek und IAM-Anschluss, ebenso die danach ergänzten Z-28 bis Z-30. Ob ein Lauf den
  gewachsenen Umfang trägt, ist eine andere Frage; 541 §4 verlangt dafür vor `next/` eine ausdrückliche Bewertung.

- Bei der Eröffnung abgeglichene, bereits verkörperte Beobachtungen
  `BEO-ALL/praezisierung-laesst-lesart-offen`, `BEO-ALL/folgestelle-der-zusage-nicht-benannt` und
  `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein`: Der eigenständige Spec-Slice nutzt die
  im Register konkret verankerten bestehenden Regeln. Der gemeinsame Entwurf und sein Review belegen jede
  tatsächliche Festlegung, vollständigen Normabgleich und die fachlich entschiedene Lesart gemäß §2/§3.
  — **Ausgang:** entfallen. Die Prüfrunden fanden Stellen dieser Art, jede ist vor der Annahme oder vor dieser Closure
  geschlossen; die wiederholte Klasse steht mit Beleg im Register (§7).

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

- **Ergebnis:** [ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) ist
  angenommen. Die Spezifikation legt die sechs Situationen des Vorab-Abgleichs mit Rangfolge, Eingangsbelegen und
  Mindestaktionen fest, dazu den Vollständigkeitsbeleg je Ressource, die Erweiterungssperre neben einer Schutzmaßnahme
  und das Warten auf den laufenden Schreibaufruf des älteren Auftrags. Die Sicht zeigt die Klassifikation vor der
  Schreibentscheidung. `PRV-CT-40` bis `PRV-CT-68` decken die 29 Kriterien. Gebaut ist davon nichts; Bau und Abnahme
  trägt
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- **Entscheidungen des Operators vom 2026-12-22:** (1) Freigabe von
  [ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md). (2) Die Erweiterungssperre
  gilt für die ganze Ressource, auch für unbeteiligte Inhalte. Beide stehen in der Geschichte der ADR, die zweite
  außerdem in ihrer Entscheidung Nr. 2.
- **Verankerung der Satztabelle:** §3 trägt sie in vier Teilen: Satztabelle vor der Normänderung (Commit `f1da45651`,
  vor der ersten Normänderung `8430b1c44`), Normabgleich R2, Normabgleich R3 mit Nachträgen und „Zuordnung Satz zu
  Zelle“. Die Fallzellen, die Bau-Zellen zum Vollständigkeitsbeleg und Z-01 bis Z-30 stehen in §3 von 541.
- **Berichte** unter `docs/reviews/`, alle vom 2026-12-22:
  - Plan: [Review R1](../../../reviews/2026-12-22-slice-573-plan-review-r1.md),
    [Nachschau R2](../../../reviews/2026-12-22-slice-573-plan-nachschau-r2.md).
  - ADR, Spezifikation und Bauanschluss: [R1](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r1-review.md),
    [R2](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r2-nachschau.md),
    [R3](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md),
    [Nachtrag](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag-nachschau.md),
    [zweiter Nachtrag](../../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag2-nachschau.md),
    [Annahme](../../../reviews/2026-12-22-slice-573-adr-0156-annahme-nachschau.md).
  - Verifikation: [Abschluss](../../../reviews/2026-12-22-slice-573-verifikation-abschluss.md),
    [Nachschau](../../../reviews/2026-12-22-slice-573-verifikation-nachschau.md) mit dem Verdikt „closure-reif“.
- **Was ging anders als geplant (V-4):** §2 sagt höchstens eine gezielte Nachschau zu; es wurden fünf. Ursache war
  wiederholt dieselbe: Eine Korrektur änderte eine Festlegung an einer Stelle, und die zweite Stelle, die denselben
  Gegenstand regelt, wurde nicht dagegen gelesen. So stand der Belegentzug beim Restore gegen den sofortigen Entzug
  (N-1), `SPEC-677` Nr. 2 d) gegen e) (N-4), ein Löschen ohne Beleg trug zwei Codes (P-1), und `SPEC-676` Nr. 2 und
  Nr. 3 beantworteten die Konfliktsperre verschieden (Q-1). Die Regel dagegen besteht seit slice-365
  (`.claude/agents/architect.md`, Suche nach jeder Stelle derselben Festlegung); sie wurde bei den Korrekturen nicht
  vollständig angewandt. Der Häkchen-Punkt zum Spec-Review gilt mit dieser Abweichung.
- **Rest der Verifikation:** W-1 und W-2 sind in 541 §3 behoben. Z-28 und Z-29 beobachten `ABSENT` und `DISABLE`, Z-30
  den gemischten Auftrag bei `NONE`, soweit die Spezifikation ihn festlegt; außerhalb von `iam` lässt sie die
  Sendereihenfolge der beiden Teile offen. Die Dateiträger folgen der Spalte „Träger, Fall“. U-1 ist mit Z-13 erledigt.
- **Steering-Loop-Eintrag (benannte Spec-Lücken):**
  - Der Bestand sagt nicht, in welcher Form ein Bedarf `DISABLE` verlangt: `SPEC-676` Nr. 3 nennt es als Vorgabe einer
    Schutzmaßnahme, `DesiredState` in `SPEC-675` Nr. 2 hat dafür kein Feld. Gelesen sind `SPEC-674` bis `SPEC-682`,
    gesucht mit `DISABLE`, `ENABLE`, `deaktiv`, `aktivier`, `presence` und `DesiredState`. Aufgefallen ist es erst beim
    Schreiben von Z-29, weil ein Fall die Eingabe herstellen muss. Träger: 541 §4, Entscheidung des Architects vor
    `next/`.
  - P-3, siehe nächster Punkt.
  - Gelernt für Spec-Slices: Die Zuordnung Satz zu Zelle entstand erst nach der Verifikation und fand dort vier Sätze
    ohne Orakel (V-1). Vor dem ersten Spec-Review geschrieben, zeigt sie fehlende Fälle und widersprechende Stellen
    früher.
- **P-3, offen:** `SPEC-676` Nr. 1 f) setzt für `iam` voraus, dass eine Ressource genau einen Bedarf hat, den ihres
  Paars. Für Ziele mit eigenen Konten trägt das `SPEC-365` Nr. 2 d) und e). Für Kubernetes und Azure RBAC, wo das
  Subjekt nur ein Name ist, fand das Review keine Stelle, die zwei Paare mit demselben Subjekt ausschließt. Mögliche
  Folge: Jedes Paar entzieht, was allein das andere verlangt. Das ist aus dem Text abgeleitet, nicht getestet, und
  Bestand der IAM-Provisionierung außerhalb von
  [ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md). Festgehalten ist es als
  `BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle`. Einen Träger mit Kennung hat es nicht:
  `.claude/commands/implement-slice.md` Schritt 24 verlangt dafür einen Slice, der Operator hat neue Slices untersagt.
  Die Entscheidung darüber liegt bei ihm.
- **Beobachtungs-Register:** Beleg `evidence/slice-573.md` in
  `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich`, `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`,
  `BEO-ALL/korrektur-erzeugt-neue-luecke`, `BEO-ALL/zusage-ohne-prueffall` (alle verkörpert) und
  `BEO-ALL/zusage-ohne-mechanik` (offen). Neu ist `BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle` (offen).
  Kein offener Eintrag erreicht mit diesem Slice die Schwelle.
- **E2E-Auslöser:** nicht ausgelöst. `SPEC-542` Anm. 10 Nr. 7 nennt abschließend `referenzanwendung/`, den Rahmen nach
  `SPEC-513` Anm. 6 Satz 3 und die Skripte der E2E-Targets. Der Diff gegen `main` (`b1b3d53e0`) enthält davon nichts:
  ```text
  docs/plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md
  docs/plan/adr/README.md
  docs/plan/planning/done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md
  docs/plan/planning/observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle/observation.md
  docs/plan/planning/observations/BEO-ALL/vorausgesetzte-eindeutigkeit-ohne-tragende-stelle/state.md
  docs/plan/planning/observations/BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/zusage-ohne-mechanik/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/zusage-ohne-prueffall/evidence/slice-573.md
  docs/plan/planning/observations/BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich/evidence/slice-573.md
  docs/plan/planning/in-progress/roadmap.md
  docs/plan/planning/open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md
  docs/plan/planning/wave-016-fachdomaenenunabhaengiges-blf.md
  docs/reviews/2026-12-22-slice-573-adr-0156-annahme-nachschau.md
  docs/reviews/2026-12-22-slice-573-adr-0156-spec-r1-review.md
  docs/reviews/2026-12-22-slice-573-adr-0156-spec-r2-nachschau.md
  docs/reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md
  docs/reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag-nachschau.md
  docs/reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag2-nachschau.md
  docs/reviews/2026-12-22-slice-573-verifikation-abschluss.md
  docs/reviews/2026-12-22-slice-573-verifikation-nachschau.md
  spec/architecture.md
  spec/specification.md
  stempel/test-blf-engine-jdk21.abdeckung
  stempel/test-blf-testing-jdk21.abdeckung
  stempel/test-referenzanwendung-jdk21.abdeckung
  ```
- **Laufbeleg:** `make gates` lief zuerst auf `1a5b2fb8d` und endete mit Exit 2: `make coverage-check` meldete
  `fremde-kennung`, weil die Messdateien aus `8ff8e118e` zu einer Klasse gehören, die eine saubere Übersetzung nicht
  ergibt. Die drei betroffenen Einheiten liefen neu (`PASS`, Stempel unverändert). Danach endete `make gates` mit Exit 0
  auf dem Inhalt von `392988d82`, darin `make stempel-check` mit „Selbstprobe und Stempel gueltig“. Die Regel, eine
  Messdatei bei gleichem Stempel wiederherzustellen, greift hier nicht, weil die committete Fassung das Gate rot hält.
  Die Entscheidung dazu trägt
  [slice-486](../in-progress/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md),
  der Beleg
  steht in `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`. `make spec-abdeckung` auf `392988d82`: 3043 Fälle, 589
  Festlegungen ohne Nachweis, 0 Befunde, Matrix unverändert; `SPEC-675` bis `SPEC-682` stehen dort unter
  „Ohne Nachweis“. Die Matrix zählt Festlegungen, nicht die einzelnen neuen Fälle.
- **Stand zu `main`:** Der Zweig enthält `main` bis `b1b3d53e0`. Merge und Push folgen nach dieser Closure; erst damit
  ist der Closure-Trigger nach §5 („auf `main`“) erfüllt.
- **Folge-Slices:** [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) mit Bau,
  Fallbelegen und den beiden Bedingungen vor `next/`. Diese Closure legt keinen neuen Slice an.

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
