# Slice slice-673: Klassifikation und Vollständigkeitsbeleg der Bibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), g) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), alle
Kriterien außer dem Teil von `iam` (slice-660), der automatischen Erstübernahme (slice-507), der Wiederaufnahme nach
unbekanntem Ausgang (slice-674), dem Bestandslauf (slice-671) und dem Löschen (slice-666) ·
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) ·
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (Übernahme mit stabiler Kennung),
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) (Teil B),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) (Wortlaut von `PRV-CT-58`,
Übergangsfall)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 2, Nr. 5 c) und Nr. 6 · `SPEC-676` Nr. 1 · `SPEC-677` Nr. 1, Nr. 2
d) und e) · `SPEC-682` (`PRV-CT-04`, `PRV-CT-40` bis `PRV-CT-68` ohne die Fälle der Slices 666, 671, 674 und
675, `PRV-CT-162`, `PRV-CT-170`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Bibliothek ordnet jede Ressource vor dem Schreiben genau einer von sechs Situationen zu, erzwingt deren
Mindestaktion und entfernt nur, was nach vollständig ermitteltem Bedarf niemand mehr verlangt.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil er
für einen Lauf und ein Review zu groß war ([Review](../../../reviews/2026-12-23-plaene-slice-541-666-667-review.md),
F-6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bindung, Auftrag und Konfliktsperre —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); Ausführung und Verifikation —
  [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md).
- Schutzmaßnahme, Erweiterungssperre und Bedarf mit `DISABLED` (`PRV-CT-19`, `PRV-CT-155`, `PRV-CT-156`, Z-01 bis Z-09,
  Z-26, Z-28, Z-29) — [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md). Bis dahin gilt dessen
  Übergangsfall aus slice-541.
- Jeder Teilfall mit einem Restore oder einem unbekannten Ausgang, auch `PRV-CT-52` bis `PRV-CT-57` und Z-22 —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md). Bis dahin gelten „Restore“ aus
  slice-541 und „Unbekannter Ausgang“ aus slice-839.
- `RESTORE` einer Abweichung und Bestandslauf (`PRV-CT-47`) —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md). Bis dahin gilt die Zelle „Ohne Vorlage“ aus
  slice-839.
- Löschen mit Freigabe (`PRV-CT-50`, `PRV-CT-51`, Z-19, Z-24, L-22, L-23) —
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md). Bis dahin gelten die Übergangsfälle
  „Löschfreigabe“ aus slice-541 und „Kein Löschen im Ziel“ und „Gelöschtes Quellobjekt“ aus slice-839.
- Beleg eines ersetzten Objekts aufgeben (`PRV-CT-164` bis `PRV-CT-166`) —
  [slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md). Bis dahin bleibt ein ersetztes Objekt
  mehrdeutig und gesperrt.
- Reihenfolge, gemeinsamer Abschluss und Ende der Aufträge einer Übernahme (`PRV-CT-177`, `PRV-CT-178`) —
  [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md). Bis dahin lässt sich kein Auftrag
  einer offenen Übernahme verwerfen (Übergangsfall in §3).
- Teil von `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); automatische
  Erstübernahme (`PRV-CT-59`) — [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Klassifikation:** Sechs Situationen mit Rangfolge, Mindestaktion, Meldung und Sperre, dazu Eigentumsnachweis und
      Erstübernahme; die Zellen unter „Situationen“ sind grün, ihre Mutationen rot.
- [ ] **Vollständigkeitsbeleg:** Beleg nach `SPEC-676` Nr. 1 und letzter Bedarf; die Zellen unter „Beleg“ sind grün,
      ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die sechs Situationen mit Mindestaktion und die Pflichten
      der Fachdomäne beim Aufbau.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839 und 681 bleiben grün, auch G-1 bis G-4; ihre Beispiel-Fachdomäne beginnt mit
      einem Aufbau nach `SPEC-676` Nr. 1 a). Die Übergangsfälle „Übernahme bis slice-673“ aus slice-541, „Klassifikation
      bis slice-673“ und „Aktivsein bis slice-673“ aus slice-839 ersetzen die Zellen unten; „Fall → Ziel“ nennt sie
      (`make umzugsbilanz`).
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

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/SituationClassification.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Interne Entscheidungstabelle nach `SPEC-675` Nr. 6, keine Portform |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` <!-- d-check:ignore (geplante Datei) --> | update | Merkmale, Übernahmeabsicht und ihr Abschluss; `Ownership` bleibt |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | update | Gebundene Erfassungsvorgänge, Beleg, Zurückhalten |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Mindestaktion im Vorab-Abgleich, Situationssperre |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Beleg, Situation, Sperren, Übernahmeabsicht |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `PRV-CT-40` bis `PRV-CT-68` nach den Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Lauf dieser Fälle gegen die Bibliothek |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-04`, Teilfälle aus `PRV-CT-13`, `PRV-CT-102`, `PRV-CT-103` und `PRV-CT-141` nach den Zellen unten, `PRV-CT-162`, `PRV-CT-170` |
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
| Negative (mehrdeutig) | B | `PRV-CT-42` | Nicht eindeutig bestimmbare aktuelle Identitäts-/Eigentumsfakten einschließlich tatsächlich beobachteter mehrerer passender Objekte: mehrdeutig, Situationsmeldung und Sperre, keine Zieländerung; keine neue Treffermengen-Form vorausgesetzt. Mit Schutzmaßnahme: slice-675 (Z-26). Ein zweiter Auftrag auf der deshalb gesperrten Ressource liest erneut: bei fortbestehender Mehrdeutigkeit derselbe Ausgang wie der erste; bei eindeutigem Befund endet die Situationssperre, und er läuft. |
| Negative (fremd) | B | `PRV-CT-43` | Eindeutig bestimmter Fremdtreffer ohne freigegebene Übernahme: fremd, gemeldet, unverändert. |
| Boundary (außerhalb-der-Verwaltung) | B | `PRV-CT-44` | Aktuell eindeutig außerhalb liegender, zuvor verwalteter Bestand: außerhalb-der-Verwaltung, Meldung, keine Übernahme oder Zieländerung. Mit Schutzmaßnahme: slice-675 (Z-26). |
| Boundary (verwaist, geteilte Ressource) | B | `PRV-CT-45` | Einer von mehreren Bedarfen entfällt: Ressource bleibt mit dem aus den übrigen Bedarfen abgeleiteten Soll erhalten. |
| Boundary (verwaist, letzter Bedarf) | B | `PRV-CT-46` | Vollständiger letzter Bedarfsentfall bei vorhandenem eigenem Objekt: verwaist und gemeldet unabhängig von RETAIN/DISABLE/REMOVE. Bei REMOVE ohne autorisierte Löschvorgabe oder Löschfreigabe bleibt die Ressource erhalten, `REMOVAL_NOT_AUTHORIZED`; bei RETAIN und bei DISABLE ohne `absenceGrants` entsteht dieser Code nicht; erlaubte Behandlung wird auditiert. |
| Boundary (unvollständige Bedarfsermittlung) | B | `PRV-CT-48` | Jede Zeile der Tabelle nach SPEC-676 Nr. 1 g), für die Beispiel-Fachdomäne: Beleg, Auftrag und Zielwirkung wie dort. Beispiel-Fachdomäne: Ermittlung aus dem eigenen regulären Bestand mit mehreren lebenden Quellen über die gebundenen Aufrufstellen derselben `record`-Signatur; leere Tabelle, abweichende Menge, Rollback, einzelne reguläre Änderung und unvollständige Seitenlesung begründen keinen Beleg. Die unvollständige Ermittlung einer Ressource lässt eine zweite belegt, deren Entfernung läuft. Ohne Beleg wird die gefolgerte Entfernung zurückgehalten, gemeldet und nach der Nachermittlung ausgeführt; ein vorher belegter Entzug eines Mitglieds läuft auf der bestätigten Ressource. Ohne Vollständigkeitsbeleg und ohne belegten lebenden Bedarf endet jeder Auftrag mit `WRITE_LOCKED` in `QUARANTINED`; das Löschen einer bestätigten Ressource ohne Beleg trägt slice-666 (L-23). Erweiterungssperre ohne Beleg: slice-675. Entfällt ohne Schutzmaßnahme der letzte geführte Bedarf für ein noch ausstehendes Mitglied, wird es nicht hinzugefügt. Zeilen 9 und 10 und jeder Restore: slice-674. Erstabgleich, zuvor bestätigt und zuvor verwaist ohne Beleg, jeweils mit und ohne lebenden Bedarf: bestätigt bei lebendem Bedarf, sonst mehrdeutig, gesperrt und gemeldet. Mit Schutzmaßnahme: slice-675 (Z-26). |
| Negative (aktuelle Schutzfakten) | B | `PRV-CT-49` | Vorrang aktueller Unlesbarkeit, Widersprüche, eindeutig fremden Bestands und eindeutiger Verwaltungsgrenze vor früher bestätigt, bei unvollständigem Bedarf. Jede aktuelle Schutzsituation hat ihre Meldungs- und Schreibfolge. Fremdtreffer außerhalb erhält außerhalb-der-Verwaltung. |
| Boundary (Erstübernahme) | B | `PRV-CT-58` | Tatsächliche individuelle Vorschau und konkrete autoritative Freigabe im fachdomäneneigenen Bestand, gebundener `adopt`-Aufruf über dieselbe Driving-Port-Form und tatsächliche Auftragsaufnahme über den vorhandenen fachdomäneneigenen `OrderStore`. Geprüft werden identischer stabiler Ressourcen-/Zielbezug, freigegebene `managedFields`/`managedMembers`, Soll-/Bindungsrevision und sämtliche tatsächlichen Schreiboperationen samt Feldwerten und Mitgliederwirkungen. Unterstützte freigegebene Marker plus notwendige Änderungen in den Aufträgen derselben Übernahme, vollständige Verifikation und Neuklassifikation; eine offene Übernahme liefert keinen erfolgreichen ADOPTED-Beleg; unbekannter Ausgang: slice-674. Je einzeln fehlender/abweichender konkreter Freigabebeleg für Zielidentität, Mandanten-/Bindungsbezug, verwalteten Feld- bzw. Mitgliederumfang, Sollversion, konkreten Feldwert oder Mitgliedsentfernung lässt trotz sonst passenden erlaubten Bedingungen Aufnahme/Versand aus; tatsächliche autoritative Entscheidung, Auftragsspeicher, Zielwirkung und erneute Freigabe werden am regulären Pfad beobachtet. Auch entzogenes Freigaberecht nach Aufnahme verhindert den nächsten Versand. |
| Negative (Erstübernahme ohne Freigabe) | B | `PRV-CT-60` | Eindeutiger Fremdtreffer mit fremden Merkmalen, ohne lokalen Beleg und ohne Freigabe: fremd, gemeldet, unverändert. Widersprechende fremde Merkmale verhindern auch eine sonst freigegebene Übernahme. Mit Schutzmaßnahme: slice-675 (Z-26). |
| Boundary (Zuordnung ohne Treffermenge) | B | `PRV-CT-61` | Eindeutige belegbare Zuordnung mit lebendem Bedarf auch ohne Treffermenge: bestätigt; Klassifikation aus vorhandenem Eingang ohne Zusatzabfrage. |
| Negative (nicht lesbar und nicht klassifizierbar) | B | `PRV-CT-62` | Nicht-Lesbarkeit oder nicht eindeutig bestimmbare Information: mehrdeutig, Sperre, Meldung, unverändert. Mit Schutzmaßnahme: slice-675 (Z-26). |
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

**Übernahme mit stabiler Kennung** (`SPEC-675` Nr. 4 a) und Nr. 5 c), d), `SPEC-678` Nr. 1;
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Z-31 Anlage ohne Nachweis | B, `PRV-CT-162` | Klasse ohne Nachweis für `CREATE`, mit dem für `UPDATE`; Bedarf `PRESENT`, Konto fehlt: `QUARANTINED` mit `CAPABILITY_MISSING`, kein Aufruf. Der Test legt es an; `RESUME`: `OWNERSHIP_MISSING`, unverändert | `RESUME` übernimmt das fremde Konto |
| Z-32 Übernahme danach | B, `PRV-CT-162` | `DISCARD`, Vorschau, Freigabe, `adopt`: allein die freigegebenen Unterschiede gesendet, `ADOPTED` | Fehlender Nachweis für `CREATE` sperrt auch `adopt` |
| Z-33 Ersetztes Konto | B, `PRV-CT-162` | Das übernommene Konto wird durch eines gleichen Namens mit anderer Kennung ersetzt: mehrdeutig, `WRITE_LOCKED`, kein Aufruf | Neues Konto gleichen Namens gilt als übernommen |
| Z-34 Ersatz während der Übernahme | B, `PRV-CT-162` | Je eigener Lauf: Ersatz nach der Freigabe und vor `adopt`; zwischen `adopt` und Vorab-Abgleich: kein Aufruf, `QUARANTINED` mit `OWNERSHIP_MISSING`. Zwischen letztem Aufruf und Verifikation: kein `ADOPTED` | `targetIdentity` nicht verglichen; allein vor dem ersten Aufruf verglichen; bei der Verifikation nicht verglichen; Übernahme allein am Namen |
| Z-35 Ohne tragfähige Kennung | B, `PRV-CT-162` | Klasse ohne bestandenen `PTC-CT-24` und, eigener Lauf, mit einem Wert der Anlage als Kennung: `adopt` `CAPABILITY_MISSING`, ohne Auftrag und Übernahmeabsicht | `adopt` läuft ohne `PTC-CT-24`; es läuft mit einem Wert der Anlage |

**Weitere Zellen zur Erstübernahme:**

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Bezug zur Freigabe | B, `PRV-CT-103` | Erstübernahme durch eine externe Fachdomäne: Auftrag und Bezug in einem Commit; Abbruch davor: keines | Bezug entsteht nach dem Commit des Auftrags |
| Erstübernahme bei der Art `target` | B, `PRV-CT-141`, Teilfall „Art `target`“ | Connector ohne Nachweis für `partsGuarded`: `unguardedClasses` ist leer, eine Erstübernahme läuft | Bindung an das ganze Ziel nennt Klassen |
| Abbruch einer Übernahme bis slice-695 | B, Übergangsfall ohne Kennung | `DISCARD` eines Auftrags einer offenen Übernahme: `OPERATION_NOT_RELEASED`, auditiert; Aufträge und Übernahmeabsicht unverändert. Eigener Lauf, neue Sollversion: Kein Auftrag der Übernahme sendet mehr, die Absicht bleibt offen. Eigener Lauf, die Freigabe wird nach der Aufnahme entzogen: Der Auftrag, der an der Reihe ist, endet `DISCARDED` mit `RELEASE_WITHDRAWN`, kein anderer der Übernahme sendet, die Absicht bleibt offen. In slice-695 ersetzen EA-17, EA-19 und EA-20 den Fall | Der Auftrag wird verworfen, und der andere sendet weiter; nach der neuen Sollversion sendet ein Auftrag der Übernahme; nach der entzogenen Freigabe sendet ein anderer Auftrag der Übernahme |

**Beleg** (`SPEC-676` Nr. 1):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| `SPEC-676` Nr. 1 a), g) Zeilen 1, 3, 4 | Beleg allein nach Aufbau oder Nachermittlung mit übereinstimmender Menge; Zurückgehaltenes danach mit neuer `desiredVersion` ausgeführt | Vergleich der Mengen entfällt; Neuableitung nach dem Beleg entfällt |
| `SPEC-676` Nr. 1 b), Zeile 5 | Reguläre Änderung erhält den Beleg und stellt keinen her, außer für eine neue Ressource nach übereinstimmendem Aufbau (Z-36 bis Z-39) | Reguläre Aufrufstelle setzt den Beleg |
| `SPEC-676` Nr. 1 c), Zeilen 6 und 7 | Genannte Ressourcen verlieren den Beleg, eine unbeteiligte behält Beleg und Entfernung; ohne Nennung verlieren ihn alle | Der Beleg entfällt stets für die ganze Fachdomäne; Aufruf ohne Nennung bleibt ohne Wirkung |
| `SPEC-676` Nr. 1 d), Zeilen 2 und 8 | Ein Upgrade behält die Belege; ein Rollback ändert weder Bedarf noch Beleg | Beleg entsteht außerhalb der zurückgerollten Transaktion; Start nach dem Upgrade löscht die Belege |
| `SPEC-676` Nr. 1 e) | Gefolgerte Entfernung ohne Auftrag und gemeldet; belegter Entzug eines Mitglieds läuft bei später fehlendem Beleg; bei mehrdeutig endet jeder Auftrag mit `WRITE_LOCKED` | Entfall ohne Beleg erzeugt einen Auftrag; belegter Entzug wird mitgesperrt; bei mehrdeutig läuft ein Auftrag. Das Löschen ohne Beleg trägt slice-666 (L-23) |
| `SPEC-676` Nr. 1 e) (1) | Ausstehendes Mitglied ohne weiteren geführten Bedarf wird ohne Beleg nicht hinzugefügt | Zurückgehaltener Inhalt gilt als verlangt und wird hinzugefügt |
| `SPEC-677` Nr. 2 d), e) (1) | Zweiter Auftrag liest erneut und endet bei fortbestehendem Befund wie der erste; nach Aufklärung läuft er | Gespeicherte Situationssperre weist vor dem Lesen mit `WRITE_LOCKED` ab |

**Neue Ressource nach einem Aufbau** (`SPEC-676` Nr. 1 a) (3) und b);
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Z-36 Abweichender Aufbau | B, `PRV-CT-170` | Je eigener Lauf wegen eines nicht genannten geführten Bedarfs und wegen eines genannten ohne Quellobjekt; eine Ressource entsteht im Aufbau, eine danach regulär. Entfällt je ein Bedarf für ein Mitglied: zurückgehalten, gemeldet, kein Aufruf | Abweichender Aufbau belegt eine danach entstandene Ressource; er belegt die in ihm entstandene |
| Z-37 Wiederholt mit übereinstimmender Menge | B, `PRV-CT-170` | Beide Entzüge laufen; eine danach entstandene Ressource ist belegt | Früherer abweichender Aufbau verhindert den Beleg weiter |
| Z-38 Danach abweichend | B, `PRV-CT-170` | Eine danach regulär entstandene ist belegt, eine in ihm entstandene nicht | Abweichender Aufbau hebt den früheren übereinstimmenden auf; auch die in ihm entstandene gilt als belegt |
| Z-39 Ganze Fachdomäne ohne Beleg | B, `PRV-CT-170` | Nach einem Aufruf nach `SPEC-676` Nr. 1 c) (2) ist eine neue Ressource nicht belegt | Aufruf wirkt allein auf vorhandene Ressourcen |

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Letzter Bedarf mit `RETAIN` | B, `PRV-CT-102` | Alles bestätigt: kein Aufruf. Danach neuer Bedarf allein mit b und mit Vollständigkeitsbeleg: a ohne Vorlage entfernt. Anlage dauerhaft gescheitert und verworfen: kein Löschauftrag | Bestätigtes gilt als entfallen; Bestätigtes gilt auch nach dem neuen Bedarf als verlangt; nie hergestellte Anwesenheit ist zu entfernen |
| Aktivsein | B, `PRV-CT-102` | `onLastDemand = DISABLE`: genau ein `DISABLE`, `VERIFIED`. Liefert `read` danach kein `active`: nicht `VERIFIED`. Den Ausgang im Einzelnen trägt slice-675 (M-12). Eine Schutzmaßnahme mit `DISABLED`: slice-675 (Z-29). Die Angaben der Vorlage: slice-671 (V-4) | Aktivsein nicht geführt; fehlendes `active` gilt als inaktiv |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sollzustand je Ressource | einer freigegeben · Konflikt |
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

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`. Der Nutzer hat den Bau am 2027-01-01 freigegeben
(erfüllt).

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor
[slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Klassifikation und Vollständigkeitsbeleg gehen nicht
  in einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Eine fehlerhafte Rangfolge ordnet eine fremde oder mehrdeutige Ressource als eigene ein, und die Bibliothek ändert
  sie. Die Matrix führt die Paare aus Schutzfakten und bisheriger Einstufung. — **Ausgang:** bei der Closure.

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
