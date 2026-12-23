# Slice slice-673: Klassifikation und Vollständigkeitsbeleg der Bibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), g) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), alle
Kriterien außer dem Teil von `iam` (slice-660), der automatischen Erstübernahme (slice-507), der Wiederaufnahme nach
unbekanntem Ausgang (slice-674), dem Bestandslauf (slice-671) und dem Löschen (slice-666) ·
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) ·
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 2, Nr. 5 c) und Nr. 6 · `SPEC-676` Nr. 1 und Nr. 3 · `SPEC-677` Nr. 1, Nr. 2
d) und e) · `SPEC-682` (`PRV-CT-04`, `PRV-CT-19`, `PRV-CT-40` bis `PRV-CT-68` ohne die Fälle der Slices 666, 671 und
674)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Bibliothek ordnet jede Ressource vor dem Schreiben genau einer von sechs Situationen zu, erzwingt deren
Mindestaktion und entfernt nur, was nach vollständig ermitteltem Bedarf niemand mehr verlangt. Eine Schutzmaßnahme wirkt
auch gegen widersprechende Bedarfe.

**Herkunft:** einer von zwölf Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil
er für einen Lauf und ein Review zu groß war
([Review](../../../reviews/2026-12-23-plaene-slice-541-666-667-review.md), F-6). Der Operator hat Schnitte als
Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bindung, Auftrag, Verifikation und Konfliktsperre —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- Jeder Teilfall mit einem Restore oder einem unbekannten Ausgang, auch `PRV-CT-52` bis `PRV-CT-57` und Z-22 —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md). Bis dahin gelten dessen
  Übergangsfälle aus slice-541.
- `RESTORE` einer Abweichung und Bestandslauf (`PRV-CT-47`) —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md).
- Löschen mit Freigabe (`PRV-CT-50`, `PRV-CT-51`, Z-19, Z-24, L-22, L-23) —
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md).
- Teil von `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); automatische
  Erstübernahme (`PRV-CT-59`) — [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Klassifikation:** Sechs Situationen mit Rangfolge, Mindestaktion, Meldung und Sperre, dazu Eigentumsnachweis und
      Erstübernahme; die Zellen unter „Situationen“ sind grün, ihre Mutationen rot.
- [ ] **Vollständigkeitsbeleg und Schutzmaßnahme:** Beleg nach `SPEC-676` Nr. 1, letzter Bedarf, Vorrang und
      Erweiterungssperre; die Zellen unter „Beleg“ und „Schutzmaßnahme“ sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die sechs Situationen mit Mindestaktion, die Pflichten der
      Fachdomäne beim Aufbau und das Ende der Erweiterungssperre allein durch die Fachdomäne.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541 bleiben grün, auch G-1 bis G-4; ihre Beispiel-Fachdomäne beginnt mit einem Aufbau
      nach `SPEC-676` Nr. 1 a). Den Übergangsfall „Klassifikation bis slice-673“ ersetzen die Zellen unten; „Fall →
      Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` und `blf-provisioning-api` legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/SituationClassification.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Interne Entscheidungstabelle nach `SPEC-675` Nr. 6, keine Portform |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` <!-- d-check:ignore (geplante Datei) --> | update | Merkmale, Übernahmeabsicht und ihr Abschluss; `Ownership` bleibt |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | update | Gebundene Erfassungsvorgänge, Beleg, Zurückhalten, Schutzmaßnahme |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Mindestaktion im Vorab-Abgleich, Situations- und Erweiterungssperre |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Beleg, Situation, Sperren, Übernahmeabsicht |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `PRV-CT-40` bis `PRV-CT-68` nach den Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Lauf dieser Fälle gegen die Bibliothek |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-04` und `PRV-CT-19`, Teilfälle aus `PRV-CT-13`, `PRV-CT-29`, `PRV-CT-102`, `PRV-CT-103` und `PRV-CT-141` nach den Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | update | Aufbau, Nachermittlung, Freigabedatensatz der Erstübernahme |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine Prüfung
am Quelltext oder Build. Nennt eine Zelle Fälle beider Vertragsdateien, trägt jede den Teilfall ihrer Kennung. Der Fake
liefert die vorhandenen Formen `ReadResult` und `InventoryPage`; eine Treffermenge oder Markerfähigkeit, die der Vertrag
nicht kennt, wird nicht unterstellt. Rote Mutationen zu den Zellen ohne diese Spalte folgen nach §2 vor dem Start.

**Situationen** (`SPEC-675` Nr. 6, `SPEC-677` Nr. 2 d) und e)):

| Kriterium | Träger | Fallkennung | Fall und Orakel |
|---|---|---|---|
| Happy Path (bestätigt) | B | `PRV-CT-40` | Eindeutig eigene stabile Ressource mit belegtem lebendem Bedarf: genau bestätigt, freigegebener Abgleich und vollständige Verifikation; ohne gültige Freigabe keine Zieländerung. |
| Boundary (ziel-fehlend) | B | `PRV-CT-41` | Nachgewiesene Zielabwesenheit und freigegebenes Anwesenheitssoll: ziel-fehlend, allein nach Freigabe eine Anlage und vollständige Verifikation; ohne Freigabe unverändert. |
| Negative (mehrdeutig) | B | `PRV-CT-42` | Nicht eindeutig bestimmbare aktuelle Identitäts-/Eigentumsfakten einschließlich tatsächlich beobachteter mehrerer passender Objekte: mehrdeutig, Situationsmeldung und Sperre, keine Zieländerung; keine neue Treffermengen-Form vorausgesetzt. Bei einem tatsächlich durch mehrdeutig gesperrten fachlich autorisierten Schutzauftrag werden zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, fortbestehender Situationsbefund und maßgeblicher Auftragsausgang beobachtet. Ein zweiter Auftrag auf der deshalb gesperrten Ressource liest erneut: bei fortbestehender Mehrdeutigkeit derselbe Ausgang wie der erste; bei eindeutigem Befund endet die Situationssperre, und er läuft. |
| Negative (fremd) | B | `PRV-CT-43` | Eindeutig bestimmter Fremdtreffer ohne freigegebene Übernahme: fremd, gemeldet, unverändert. |
| Boundary (außerhalb-der-Verwaltung) | B | `PRV-CT-44` | Aktuell eindeutig außerhalb liegender, zuvor verwalteter Bestand: außerhalb-der-Verwaltung, Meldung, keine Übernahme oder Zieländerung. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (verwaist, geteilte Ressource) | B | `PRV-CT-45` | Einer von mehreren Bedarfen entfällt: Ressource bleibt mit dem aus den übrigen Bedarfen abgeleiteten Soll erhalten. |
| Boundary (verwaist, letzter Bedarf) | B | `PRV-CT-46` | Vollständiger letzter Bedarfsentfall bei vorhandenem eigenem Objekt: verwaist und gemeldet unabhängig von RETAIN/DISABLE/REMOVE. Bei REMOVE ohne autorisierte Löschvorgabe oder Löschfreigabe bleibt die Ressource erhalten, `REMOVAL_NOT_AUTHORIZED`; bei RETAIN und bei DISABLE ohne `absenceGrants` entsteht dieser Code nicht; erlaubte Behandlung wird auditiert. |
| Boundary (unvollständige Bedarfsermittlung) | B | `PRV-CT-48` | Jede Zeile der Tabelle nach SPEC-676 Nr. 1 g), für die Beispiel-Fachdomäne: Beleg, Auftrag und Zielwirkung wie dort. Beispiel-Fachdomäne: Ermittlung aus dem eigenen regulären Bestand mit mehreren lebenden Quellen über die gebundenen Aufrufstellen derselben `record`-Signatur; leere Tabelle, abweichende Menge, Rollback, einzelne reguläre Änderung und unvollständige Seitenlesung begründen keinen Beleg. Die unvollständige Ermittlung einer Ressource lässt eine zweite belegt, deren Entfernung läuft. Ohne Beleg wird die gefolgerte Entfernung zurückgehalten, gemeldet und nach der Nachermittlung ausgeführt; ein vorher belegter Entzug eines Mitglieds läuft auf der bestätigten Ressource. Ohne Vollständigkeitsbeleg und ohne belegten lebenden Bedarf endet jeder Auftrag mit `WRITE_LOCKED` in `QUARANTINED`; das Löschen einer bestätigten Ressource ohne Beleg trägt slice-666 (L-23). Erweiterungssperre ohne Beleg: `ADD_MEMBER` für X und für Y stehen aus, eine Schutzmaßnahme gegen X, die unter den geführten Bedarfen als einzige die höchste `priority` trägt, wird erfasst; der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, der Fake-Connector zeichnet kein `ADD_MEMBER` auf, ein belegter Entzug von Z läuft, `PROTECTIVE_MEASURE_BLOCKED` ist gemeldet. Mit der Nachermittlung läuft zuerst der Entzug von X; Y folgt danach, wenn kein lebender Bedarf X verlangt, sonst bleibt es gesperrt. Entfällt ohne Schutzmaßnahme der letzte geführte Bedarf für ein noch ausstehendes Mitglied, wird es nicht hinzugefügt. Zeilen 9 und 10 und jeder Restore: slice-674. Erstabgleich, zuvor bestätigt und zuvor verwaist ohne Beleg, jeweils mit und ohne lebenden Bedarf: bestätigt bei lebendem Bedarf, sonst mehrdeutig, gesperrt und gemeldet. Eine dadurch gesperrte autorisierte Schutzmaßnahme hat zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. |
| Negative (aktuelle Schutzfakten) | B | `PRV-CT-49` | Vorrang aktueller Unlesbarkeit, Widersprüche, eindeutig fremden Bestands und eindeutiger Verwaltungsgrenze vor früher bestätigt, bei unvollständigem Bedarf. Jede aktuelle Schutzsituation hat ihre Meldungs- und Schreibfolge. Fremdtreffer außerhalb erhält außerhalb-der-Verwaltung. |
| Boundary (Erstübernahme) | B | `PRV-CT-58` | Tatsächliche individuelle Vorschau und konkrete autoritative Freigabe im fachdomäneneigenen Bestand, gebundener `adopt`-Aufruf über dieselbe Driving-Port-Form und tatsächliche Auftragsaufnahme über den vorhandenen fachdomäneneigenen `OrderStore`. Geprüft werden identischer stabiler Ressourcen-/Zielbezug, freigegebene `managedFields`/`managedMembers`, Soll-/Bindungsrevision und sämtliche tatsächlichen Schreiboperationen samt Feldwerten und Mitgliederwirkungen. Unterstützte freigegebene Marker plus notwendige Änderungen in derselben Übernahmeoperation, vollständige Verifikation und Neuklassifikation; eine offene Übernahme liefert keinen erfolgreichen ADOPTED-Beleg; unbekannter Ausgang: slice-674. Je einzeln fehlender/abweichender konkreter Freigabebeleg für Zielidentität, Mandanten-/Bindungsbezug, verwalteten Feld- bzw. Mitgliederumfang, Sollversion, konkreten Feldwert oder Mitgliedsentfernung lässt trotz sonst passenden erlaubten Bedingungen Aufnahme/Versand aus; tatsächliche autoritative Entscheidung, Auftragsspeicher, Zielwirkung und erneute Freigabe werden am regulären Pfad beobachtet. Auch entzogenes Freigaberecht nach Aufnahme verhindert den nächsten Versand. |
| Negative (Erstübernahme ohne Freigabe) | B | `PRV-CT-60` | Eindeutiger Fremdtreffer mit fremden Merkmalen, ohne lokalen Beleg und ohne Freigabe: fremd, gemeldet, unverändert. Widersprechende fremde Merkmale verhindern auch eine sonst freigegebene Übernahme. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (Zuordnung ohne Treffermenge) | B | `PRV-CT-61` | Eindeutige belegbare Zuordnung mit lebendem Bedarf auch ohne Treffermenge: bestätigt; Klassifikation aus vorhandenem Eingang ohne Zusatzabfrage. |
| Negative (nicht lesbar und nicht klassifizierbar) | B | `PRV-CT-62` | Nicht-Lesbarkeit oder nicht eindeutig bestimmbare Information: mehrdeutig, Sperre, Meldung, unverändert. Beim dadurch verhinderten fachlich autorisierten Schutzauftrag zusätzlich beobachtete `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, konkreter Auftragsausgang bleibt. |
| Boundary (Merkmalsnachzug) | B | `PRV-CT-63` | Stabiler lokaler Eigentumsbeleg, nachweislich fehlende eigene/keine widersprechende fremde Marker, lebender Bedarf: bestätigt; nur unterstützte und freigegebene Marker werden im selben Auftrag nachgezogen und dokumentiert. Unverwaltete Felder unverändert. |
| Boundary (ohne Markerunterstützung) | B | `PRV-CT-64` | Eindeutig identifizierte Ressource mit lebendem Bedarf und tragfähigem lokalem Eigentumsbeleg ohne Markerunterstützung: bestätigt, kein Merkmalsnachzug geschuldet. |
| Negative (unbestimmbare Markersemantik) | B | `PRV-CT-65` | Tatsächlich vorhandene Markerangabe bei lokaler Identitätsbindung unterscheidet fehlende und widersprechende Fakten nicht: mehrdeutig, Sperre und Meldung, unverändert. Keine zusätzliche Capability im Fake. |
| Negative (widersprechende Fremdmerkmale) | B | `PRV-CT-66` | Widersprechende Fremdmerkmale trotz lokalem Beleg: mehrdeutig, gesperrt, gemeldet, unverändert. |
| Boundary (gemeinsame Bibliothek und Dokumentation) | B | `PRV-CT-67` | Je Situation gültige und negative Fälle am regulären Ablauf, genau eine Situation, alle sechs dokumentierten Mindestaktionen, Meldung, Sperre und Zielwirkung beobachtet. Klassifikationsfunktion ohne zusätzlichen Connector-Aufruf/Netz; Eigentum und letzter bzw. unvollständig ermittelter Bedarf separat geprüft. |
| Negative (Portgrenze und Kundenlogik) | B, V | `PRV-CT-68` | Unveränderte bestehende öffentliche Port-/Connector-Verträge, zugehörige Vertrags- und Signaturprüfungen; kein ausführbarer Korrelations-/Hook-Pfad und reguläre Abweisung ausführbarer Kundenlogik. |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-18 | `SPEC-677` Nr. 2 e) Absatz 1 | B, `PRV-CT-13`, `PRV-CT-42` bis `PRV-CT-44`, `PRV-CT-67` | Der Vorab-Abgleich liefert die Fakten, jede Situation erzwingt ihre Mindestaktion. Mehrdeutig endet mit `WRITE_LOCKED`, fremd mit `OWNERSHIP_MISSING`, außerhalb-der-Verwaltung mit `FIELD_NOT_MANAGED`, je `QUARANTINED` mit Situationsbefund, Meldung und ohne Schreibaufruf | Codes von fremd und außerhalb-der-Verwaltung vertauscht; Mindestaktion wird nur gemeldet, der Schreibaufruf folgt |
| Z-23 | `SPEC-677` Nr. 2 e) (ohne eigenes Zielobjekt) | B, `PRV-CT-41`, `PRV-CT-43`, `PRV-CT-58` | Schreiben ohne nachgewiesenes eigenes Zielobjekt allein bei belegter Abwesenheit mit freigegebener Anlage und bei freigegebener Erstübernahme; nicht lesbares Ziel und Fremdtreffer ohne Freigabe: kein `CREATE`, keine Änderung | Nicht lesbar zählt als abwesend; Erstübernahme läuft ohne Freigabe |
| Z-26 | `SPEC-677` Nr. 2 e) (Sicherheitsmeldung), `SPEC-676` Nr. 3 Absatz 1 | B, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62` | Autorisierte Schutzmaßnahme, gesperrt durch mehrdeutig, fremd, außerhalb-der-Verwaltung oder fehlenden Beleg, auch bei schon bestehender Situationssperre: `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik neben unverändertem Situationsbefund und Auftragscode; ohne Auftrag allein die Meldung | Meldung nur beim ersten Befund; Meldung ersetzt den Auftragscode; einer der drei Wege fehlt |

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Bezug zur Freigabe | B, `PRV-CT-103` | Erstübernahme durch eine externe Fachdomäne: Auftrag und Bezug in einem Commit; Abbruch davor: keines | Bezug entsteht nach dem Commit des Auftrags |
| Erstübernahme bei der Art `target` | B, `PRV-CT-141`, Teilfall „Art `target`“ | Connector ohne Nachweis für `partsGuarded`: `unguardedClasses` ist leer, eine Erstübernahme läuft | Bindung an das ganze Ziel nennt Klassen |

**Beleg** (`SPEC-676` Nr. 1):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| `SPEC-676` Nr. 1 a), g) Zeilen 1, 3, 4 | Beleg allein nach Aufbau oder Nachermittlung mit übereinstimmender Menge; Zurückgehaltenes danach mit neuer `desiredVersion` ausgeführt | Vergleich der Mengen entfällt; Neuableitung nach dem Beleg entfällt |
| `SPEC-676` Nr. 1 b), Zeile 5 | Reguläre Änderung erhält den Beleg und stellt keinen her | Reguläre Aufrufstelle setzt den Beleg |
| `SPEC-676` Nr. 1 c), Zeilen 6 und 7 | Genannte Ressourcen verlieren den Beleg, eine unbeteiligte behält Beleg und Entfernung; ohne Nennung verlieren ihn alle | Der Beleg entfällt stets für die ganze Fachdomäne; Aufruf ohne Nennung bleibt ohne Wirkung |
| `SPEC-676` Nr. 1 d), Zeilen 2 und 8 | Ein Upgrade behält die Belege; ein Rollback ändert weder Bedarf noch Beleg | Beleg entsteht außerhalb der zurückgerollten Transaktion; Start nach dem Upgrade löscht die Belege |
| `SPEC-676` Nr. 1 e) | Gefolgerte Entfernung ohne Auftrag und gemeldet; belegter Entzug eines Mitglieds läuft bei später fehlendem Beleg; bei mehrdeutig endet jeder Auftrag mit `WRITE_LOCKED`; Schutzmaßnahme ohne Beleg ohne Auftrag mit `PROTECTIVE_MEASURE_BLOCKED` | Entfall ohne Beleg erzeugt einen Auftrag; belegter Entzug wird mitgesperrt; bei mehrdeutig läuft ein Auftrag. Das Löschen ohne Beleg trägt slice-666 (L-23) |
| `SPEC-676` Nr. 1 e) (1) | Ausstehendes Mitglied ohne weiteren geführten Bedarf wird ohne Beleg nicht hinzugefügt | Zurückgehaltener Inhalt gilt als verlangt und wird hinzugefügt |
| `SPEC-677` Nr. 2 d), e) (1) | Zweiter Auftrag liest erneut und endet bei fortbestehendem Befund wie der erste; nach Aufklärung läuft er | Gespeicherte Situationssperre weist vor dem Lesen mit `WRITE_LOCKED` ab |

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Letzter Bedarf mit `RETAIN` | B, `PRV-CT-102` | Alles bestätigt: kein Aufruf. Danach neuer Bedarf allein mit b und mit Vollständigkeitsbeleg: a ohne Vorlage entfernt. Anlage dauerhaft gescheitert und verworfen: kein Löschauftrag | Bestätigtes gilt als entfallen; Bestätigtes gilt auch nach dem neuen Bedarf als verlangt; nie hergestellte Anwesenheit ist zu entfernen |
| Aktivsein | B, `PRV-CT-102` | `onLastDemand = DISABLE` und eine Schutzmaßnahme mit `DISABLE`: je genau ein `DISABLE`, `VERIFIED`. Die Angaben der Vorlage: slice-671 (V-4) | Aktivsein nicht geführt |

**Schutzmaßnahme** (`SPEC-676` Nr. 3):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| `SPEC-676` Nr. 3 a) (1), b), c), `SPEC-677` Nr. 1 (`PRV-CT-19`) | Mit Beleg: ausstehendes `ADD_MEMBER` für X und Y endet `DISCARDED` mit `ORDER_SUPERSEDED`; am Fake-Connector allein der Entzug von X, Y erst nach Ende des Widerspruchs | Schutzmaßnahme neben widersprechendem Bedarf gilt nicht als Konflikt; Sperre endet mit dem verifizierten Entzug |
| `SPEC-676` Nr. 1 e) (4), Nr. 3 a) (2), b) (`PRV-CT-48`) | Ohne Beleg: kein `ADD_MEMBER` am Fake-Connector, weder für X noch für Y; belegter Entzug von Z läuft; `PROTECTIVE_MEASURE_BLOCKED` gemeldet | Erfassen erhöht `desiredVersion` nicht; erweiternder Auftrag entsteht trotz zurückgehaltener Maßnahme; Sperre hält auch den belegten Entzug auf |
| `SPEC-676` Nr. 3 c) (`PRV-CT-48`) | Nach der Nachermittlung zuerst der Entzug von X, dann Y, wenn kein Bedarf X verlangt | Beleg allein beendet sie trotz widersprechenden Bedarfs |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-01 | `SPEC-676` Nr. 3 Absatz 1, b) letzter Satz | B, `PRV-CT-19` | Vorrangige Schutzmaßnahme gegen X mit Beleg, daneben zwei Bedarfe mit ungleichem `EXCLUSIVE`-Wert für ein Feld und ein belegter Entzug von Z: Der Fake-Connector zeichnet allein den Entzug von X auf; Feld und Z bleiben bis zur Auflösung unverändert, `PROVISIONING_CONFLICT` ist gemeldet | Konfliktsperre hält auch die vorrangige Maßnahme auf; Maßnahme gibt die übrigen Änderungen der Ressource frei |
| Z-02 | `SPEC-676` Nr. 3 Absatz 2 (nicht vorrangig) | B, `PRV-CT-19` | Schutzmaßnahme gegen X neben einem Bedarf, der X verlangt, je mit niedrigerer und mit gleicher höchster `priority`: kein Schreibaufruf, X bleibt im Ziel, `PROVISIONING_CONFLICT` und `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; verlangt danach kein Bedarf X mehr, läuft der Entzug | Gleichstand zählt als Vorrang; verlangtes Mitglied gegen dessen Entfernen gilt nicht als Konflikt; Sicherheitsmeldung entfällt |
| Z-04 | `SPEC-676` Nr. 3 a) letzter Satz | B, `PRV-CT-19` | Entzug von X ist `VERIFIED`, die Maßnahme lebt; ein neuer Bedarf verlangt X und Y: Die Sperre beginnt mit dessen Transaktion, kein `ADD_MEMBER` für X oder Y, `PROVISIONING_CONFLICT` gemeldet | Sperre wird allein beim Erfassen der Maßnahme geprüft |
| Z-05 | `SPEC-676` Nr. 3 a) (2) | B, `PRV-CT-48` | Ohne Beleg verlangt kein geführter Bedarf X, einer verlangt Y: Nach der Schutzmaßnahme gegen X wird auch Y nicht hinzugefügt | Sperre verlangt einen bekannten widersprechenden Bedarf |
| Z-06 | `SPEC-676` Nr. 3 b), `SPEC-677` Nr. 1 (neutral) | B, `PRV-CT-19` und `PRV-CT-48` | In beiden Fällen nach a): Ein ausstehender neutraler Auftrag (Feld ohne `grants`) endet `DISCARDED` mit `ORDER_SUPERSEDED`; weder er noch eine neue Änderung des Felds führt zu einem Schreibaufruf; mit `RESTORE`: slice-671 (V-11); nach Ende der Sperre wird der geltende Wert geschrieben | Sperre erfasst allein `EXTENDING` |
| Z-07 | `SPEC-676` Nr. 3 b) (offener belegter Entzug) | B, `PRV-CT-19` und `PRV-CT-48` | Der überholte Auftrag trägt einen belegten, noch nicht gesendeten Entzug von Z: Ein neuer einschränkender Auftrag entzieht Z während der Sperre, Z fehlt danach im Ziel | Entzug geht mit dem überholten Auftrag verloren |
| Z-08 | `SPEC-676` Nr. 3 c) (ausdrücklicher Entfall) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt X und Y, die Fachdomäne nennt die Maßnahme in `removed`, je mit und ohne Beleg: Die Sperre endet in dieser Transaktion mit neuer `desiredVersion`, X und Y werden hinzugefügt, das neutrale Feld wird geschrieben. Gegenproben: Eine Erfassung, die die Maßnahme nur nicht nennt, beendet die Sperre nicht; bleibt ein Konflikt nach Nr. 2, folgt kein Schreibaufruf | Sperre endet allein mit dem Beleg; nicht genannte Maßnahme gilt als entfallen; Ende der Sperre hebt auch die Konfliktsperre auf |
| Z-09 | `SPEC-676` Nr. 3 c) letzter Satz | B, `PRV-CT-19` | Vorgestellte Uhr, neu gestarteter Worker, `RESUME` und `DISCARD` eines Auftrags der Ressource: Die Sperre besteht fort, kein erweiternder Schreibaufruf | Sperre steht nur im Arbeitsspeicher; `decide` hebt sie auf; Sperre trägt eine Frist |
| Z-28 | `SPEC-676` Nr. 3 (Form `ABSENT`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die Ressource, eine Schutzmaßnahme verlangt `ABSENT`. (1) Mit Löschfreigabe: slice-666 (L-22). (2) Vorrangig, mit Beleg, Ressource nachgewiesen abwesend, `CREATE` steht aus: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, kein `CREATE`; aus `RESTORE`: slice-671 (V-11). (3) Vorrangig, mit Beleg, `DELETE` freigegeben, eigene Ressource vorhanden, ohne Löschfreigabe: `REMOVAL_NOT_AUTHORIZED` und Meldung `PROTECTIVE_MEASURE_BLOCKED`, kein `DELETE`; die Sperre besteht fort. (4) Ohne Beleg, je mit vorhandener und mit abwesender Ressource: weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. (5) Nicht vorrangig: Konfliktsperre, weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt in (2) das `CREATE` | Sperre vergleicht allein Mitglieder: `CREATE` läuft neben der Maßnahme; Vorrang der Maßnahme ersetzt die Löschfreigabe; Meldung entfällt, wenn allein die Löschfreigabe fehlt |
| Z-29 | `SPEC-676` Nr. 3 (Form `DISABLE`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die aktive Ressource, `ENABLE` steht aus, eine Schutzmaßnahme verlangt `DISABLE`. Vorrangig mit Beleg: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`; der Fake-Connector zeichnet allein `DISABLE` auf, wenn die Ressource aktiv ist, und kein `ENABLE`, auch nicht nach dem verifizierten `DISABLE`; aus `RESTORE`: slice-671 (V-11). Ohne Beleg: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Nicht vorrangig: Konfliktsperre, weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt das `ENABLE`. Die Form, in der ein Bedarf `DISABLE` verlangt, steht vor dem Bau fest (§4) | Sperre vergleicht allein Mitglieder und Vorhandensein: `ENABLE` läuft neben der Maßnahme |

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Lebende Schutzmaßnahme | B, `PRV-CT-102` | Von Hand eingefügtes x wird entfernt, b bleibt weg; nach dem Ende der Maßnahme ist x eine Abweichung. Wiederholung nach einer Bestandsaufnahme: slice-671 (V-3) | Wirkt allein in ihrer ersten Sollversion |
| Wartende Schutzmaßnahme | B, `PRV-CT-29` | Gesperrte Bindung, zwei Durchgänge eines Entzugs aus einer Schutzmaßnahme: genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `attempts` unverändert; nach der Freigabe der Bindung `VERIFIED` | Meldung fehlt oder kommt bei jedem Durchgang |
| Warten auf den älteren Auftrag | B, `PRV-CT-05`, zu Z-16 | Der wartende jüngere Auftrag ist der Entzug einer Schutzmaßnahme: keine Meldung `PROTECTIVE_MEASURE_BLOCKED` | Warten meldet die Maßnahme als gesperrt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sollzustand je Ressource | einer freigegeben · Konflikt · priorisierte Schutzmaßnahme · Schutzmaßnahme mit ausstehendem erweiterndem Auftrag, mit und ohne Vollständigkeitsbeleg |
| Form der Schutzmaßnahme | Mitglied entfernen · `ABSENT` · `DISABLE`; je vorrangig mit Beleg · vorrangig ohne Beleg · nicht vorrangig (Z-01 bis Z-10, Z-28, Z-29) |
| Bedarf | mehrere · einer entfällt · letzter entfällt |
| Zielbestandsfakt | vorhanden eindeutig · bestätigt abwesend · nicht lesbar · widersprüchlich / nicht bestimmbar; Inventur vollständig · unvollständig |
| Verwaltung | innerhalb · eindeutig außerhalb · unbestimmbar |
| Identität und Eigentum | stabile Kennung passend · widersprüchlich · unbestimmbar; tragfähiger lokaler Beleg derselben Bindung · fehlt · anderer Bezug; eigene Marker · fehlende eigene Marker mit nachgewiesen nicht widersprechenden Merkmalen · widersprechende Merkmale · unbestimmbar; Markerunterstützung vorhanden · fehlt |
| Fachlicher Bedarf | vollständige Ermittlung mit Bedarf · letzter Bedarf entfällt · verbleibender Bedarf; unvollständige Ermittlung mit bzw. ohne nachgewiesenen lebenden Bedarf |
| Vorgang am Vollständigkeitsbeleg | die zehn Zeilen der Tabelle in `SPEC-676` Nr. 1 g) für die Beispiel-Fachdomäne; 9 und 10 trägt slice-674 |
| Entfernung | belegter Entzug von Inhalt · belegtes Deaktivieren · Löschen · gefolgerte Entfernung |
| Bisherige Einstufung | erster Abgleich · bestätigt · verwaist; aktuelle Schutzfakten tragen frühere Einstufung · ändern sie |
| Freigegebener Sollzustand | Anwesenheit · Abwesenheit; Operation und Felder freigegeben · fehlen oder liegen außerhalb des Umfangs |
| Behandlung | keine Freigabe · fachlich autorisierte und freigegebene Behandlung · ausdrücklich freigegebene Entfernung; individuelle generische Erstübernahme · individuelle IAM-Zuordnung · bereits freigegebene IAM-Automatik (slice-507) |

Verknüpft werden die Achsen nach der Rangfolge in
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a); zu prüfen sind
die Paare der aktuellen Schutzfakten mit Bedarf und bisheriger Einstufung und die der Eigentumsfakten mit
Verwaltungsgrenze und Merkmalen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`):

- Über [ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) (Form eines Bedarfs, der deaktiviert oder
  einzelne Inhalte entzieht) ist entschieden, und der Text steht in der Spezifikation. `DesiredState` kann `DISABLE` und
  das Entfernen eines Mitglieds bisher nicht ausdrücken; Z-29 und die Teilfälle dazu aus `PRV-CT-19`, `PRV-CT-48` und
  `PRV-CT-102` hängen daran.
- Ein Reviewer hat die Zellen gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) beginnt; kein Release der Bibliothek vor
slice-659.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Klassifikation und Vollständigkeitsbeleg gehen nicht
  in einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) lässt eine
  priorisierte Schutzmaßnahme trotz Konflikt zu; eine falsch priorisierte entscheidet einen fachlichen Konflikt. Die
  Matrix führt das Paar Konflikt und Schutzmaßnahme. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
