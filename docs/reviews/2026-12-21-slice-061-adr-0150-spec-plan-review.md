# Review-Report: slice-061 — ADR-0150, Spezifikation und Planergänzung — 2026-12-21

**Review-Art:** Design und Plan, gemeinsames Normreview vor dem Bau der neuen Portsignatur.

**Gegenstand:** Norm-Prüffassung `gesamt.patch` (SHA-256
`be7ea2d6be498f7bcd904ecf172d2e0f816e2cffb446b552c9c4386a8fee61fe`), Planergänzung
`plan-r2-061.addendum.patch` (SHA-256
`61335dff2eaa1445c727f7f5ef9043e2c7b2dcf3b69ada3bf3810eea02ae2e40`), Plan R2 und Hauptzweig
`730265957`. Die eingehende technische Präzisierung ist Proposed.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Rolle:** Codex (Reviewer) · **Datum:** 2026-12-21.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-061`, §1–3 und §4, geprüfte Umplanung R2 mit 315, 566, 561, 563 und 562.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 2–6 und Fitness
  Function, [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md);
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- Normabgleich SPEC-001, SPEC-004 j)/l), SPEC-026, SPEC-079, SPEC-081, SPEC-299, SPEC-386 Nr. 9 a),
  SPEC-402 Nr. 2/7, SPEC-440 Nr. 2/6 k), SPEC-441 Nr. 2/4/9, SPEC-446 Nr. 3 h), SEC-103 h), THR-046, ARC-004,
  ARC-087, ARC-088; vorheriger Review `2026-12-19-slice-558-nachreview-adr-0125-spec.md`.
- Reale Pfade: `ObjectStoreWrites`, `EngineObjectWriter`, `ObjectWriteBack`, `RecalculationPreparation`,
  `RecalculationRunner`, `RecalculationRightCheck`, `Accounts`, `MemoryObjectAndRelationStores`, beide
  PostgreSQL-Objektspeicher. Folgepläne 522, 417, 512 und 174 für noch nicht gebaute Recalculation-Portteile.
- `AGENTS.md` §3, `.harness/skills/reviewer.md`, Baseline v7.0.0 `regelwerk/modul-04-adrs.md`
  §Ziel-Form: ADR und `regelwerk/modul-10-review-harness.md` §Drei Review-Arten / Finding-Kategorien.

## Findings

### F-1 — HIGH

- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 3 b),
  SPEC-386 Nr. 9 a) (3)/(4), SPEC-004 l), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- **Pfad:** `spec/specification.md`, SPEC-004 j), Entwurf „Der Compare-and-Set des Auftrags bindet diese Wirkung an
  seinen
  Abschluss“; [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 3 „Der für den Abschluss
  geschuldete Compare-and-Set gilt samt Wirkung“.
- **Befund:** Der normierte Neuberechnungspfad setzt bei `POLICY_LIMIT_EXCEEDED` gegebenenfalls dauerhaft
  `UndeterminedValue` mit Vermerk und setzt den Auftrag zur Wiederholung; `RecalculationRunner.writeCompared`
  bildet diese Folge bereits ab. Die neue Form bindet die Urheberwirkung an den Abschluss, während dieselbe
  Herkunftsfortschreibung mit der normierten Wiederholungswirkung, dem Setzen und Beenden des Vermerks und dem
  Verwerfen erforderlich ist. Noch nicht gebaute Operationen behalten ihre zugeordneten Träger 522, 417 und 512;
  174 behandelt die Überholungsentscheidung.
- **Verifizierbar:** ja, regulärer Worker-Fall mit beobachtetem Wert, Vermerk, Urhebermenge und geschuldetem
  Auftragsrücklauf; die künftigen Port-Träger behalten ihre jeweiligen Nachweise.
- **Klasse:** zwei Stellen derselben Festlegung ohne Abgleich.

### F-2 — MEDIUM

- **Quelle:** AGENTS.md §3.9, SPEC-001 und SPEC-441 Nr. 4 g) (2),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- **Pfad:** Entwurf SPEC-441 Nr. 4 g) (2) „Ihre Eigenschaften stimmen an jeder genannten Position mit
  `writtenProperties` überein“, „nach der Wertsemantik der Persistenz“, PERS-CT-29 „einer genannten Position gleichen
  Werts“.
- **Befund:** Für den neuen frühen Positions- und den späteren vollständigen Zustandsvergleich fehlt eine gemeinsam
  festgelegte Wertsemantik samt konkretem Beleg für zwei gültige Kodierungen desselben Werts. SPEC-001 definiert etwa
  numerische Gleichheit einer geordneten Dezimalliste sowie verschiedene Bedeutungen von Abwesenheit, leerer Liste und
  unbestimmtem Wert. Der allgemeine Gleichwertfall des Entwurfs hält diese Randformen nicht ausdrücklich. Die
  geschlossene Schlüsselrelation und der bestehende `false`-Versionsrücklauf benötigen ihre konkreten Fehl- bzw.
  Gleichheitsbeobachtungen mit unverändertem Stand.
- **Verifizierbar:** ja, gemeinsam ausgeführte normale PERS-CT-29-Wert- und Gültigkeitsfälle an beiden Adaptern.
- **Klasse:** Tragende Stelle ohne Fall.

### F-3 — MEDIUM

- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 3 b),
  SPEC-402 Nr. 7 c) (2),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- **Pfad:** Planergänzung §3, „Zurückschreiben und die Bestätigung berechneter Resultate mit ihrem tatsächlichen
  Ergebnisumfang und den Urhebermengen nach SPEC-402 Nr. 7 c) (2)“.
- **Befund:** Die Urhebermenge jedes Ergebnisattributs hat dessen genannte Eingangspositionen, alle benannten Zweige
  und Kantenmengen zu berücksichtigen. Der reale `RecalculationPreparation.Prepared` hält gemeinsame Leseangaben;
  der Pfad eines gleichen Ergebnisses übergibt davon `pathObjects`, ohne `pathRelations` und `readAttributes`.
  Der Entwurf konkretisiert den positionsweisen Träger und einen regulären Fall mit unterschiedlichen Ausgaben und
  Eingangsständen, einschließlich Gleichwert-Bestätigung und vollständiger Zweig-/Kantenlesung, noch nicht ausreichend.
- **Verifizierbar:** ja, regulärer Recalculation-Fachfall mit getrennten Ergebnisständen, beobachteten
  Urhebermengen und Abschlusswirkung.
- **Klasse:** Tragende Stelle ohne Fall.

### F-4 — MEDIUM

- **Quelle:** SPEC-402 Nr. 2 PROVISIONING und Nr. 7 b)/c)/g), SEC-103 h),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung).
- **Pfad:** [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Konsequenzen „sämtliche
  tatsächlichen Schreiber“, Plan §3 `Accounts.kt`, `KontoTest.kt`;
  `Accounts.verified` / `write`.
- **Befund:** Die Verifikation der Provisionierung besitzt einen direkten Store-Schreibweg, der aus der tatsächlich
  geführten Menge der Kontofelder auch ihre vorgesehenen Entfernungen bildet. Der Plan benennt den Weg anhand der
  Dateien, aber noch keinen konkreten Beleg für die vollständige Bindung des Auftrags-CauseSet, geschriebenen
  Feldumfangs und unveränderter Nachbarpositionen, einschließlich tatsächlich verlangter Gleichwertfortschreibung
  ohne Versionsanhebung. Die bisherige Gleichwertsemantik von SEC-103 h) und die Führerschaft des Paars gelten.
- **Verifizierbar:** ja, reguläre Kontofachfälle mit gespeicherter Herkunft, Verifikations- und Versionswirkung.
- **Klasse:** Tragende Stelle ohne Fall.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, `spec/architecture.md` | Die notwendige zusätzliche obligatorische Portangabe konkretisiert die bereits geforderte vollständige Herkunft und Mandantengrenze. Keine zusätzliche fachliche Anforderung oder Architekturverschiebung. Geprüft, ohne Befund. |
| `spec/specification.md` SPEC-441 Nr. 4 a)/b)/f)/g), SPEC-440 Nr. 2, SPEC-402 Nr. 7 h) | Getrennte vollständige Schreibmenge und bestehende Versionspositionsmenge sind fachlich angemessen. Anlage, Ersatzmengen, Mandantenbindung, Version, Historie, Relation, Pseudonym-/Feldbeleg bleiben verbindlich. Geprüft, ohne weiteren Befund. |
| `docs/plan/adr/` | [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Proposed stellt drei Alternativen, Konsequenzen und tatsächliche Fitness-Träger dar. Accepted-Norm, Index und bestehende [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md)/0143/0146-Festlegungen bleiben erhalten. Geprüft, ohne weiteren Befund. |
| Öffentlicher Vertrag und Release | SPEC-079/081/299 und alle bisher zugeordneten Vertrags-/ISO-/Erasure-/E2E-Pflichten bleiben verbindlich. PERS-CT-29 bleibt in einem gemeinsamen Bestand mit tatsächlich berichteten Teilfällen. Geprüft, ohne weiteren Befund. |
| `docs/plan/planning/` | Die akzeptierte Trägerfolge für 061 → 315 → 566 → 561 → 563 → 562 und die vorgesehenen W5-Aufrufstellen sind unverändert. Kein neuer Lieferpunkt, keine Gateabsenkung. Geprüft, ohne weiteren Befund. |

Die Suche über die gesamte Spezifikation umfasste `ObjectStore.update`, `ObjectStore.insert`, `StandCauses`,
`StandCauseStore`, `changedAttributeIds`, `PERS-CT-29`, `NO_EFFECT`, `Vorrang`, `UndeterminedValue`, `PROVISIONING`,
`account`, `SPEC-004`, `SPEC-386`, `SPEC-402`, `SPEC-440`, `SPEC-441`, `Wertgleichheit`, `Wertsemantik` und
`ScopeViolation`. Insgesamt sind die genannten vier Befunde entstanden. Die Reviewprüfung war statisch.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** zwei Stellen derselben Festlegung ohne Abgleich · Tragende Stelle ohne Fall.

## Verdikt

**Freigabeblockierend:** ja. F-1 ist ein Widerspruch zu einer geltenden Festlegung. F-2 bis F-4 betreffen konkrete
Prüfformen an den geschuldeten Schutz- und Korrektheitspfaden. Die unabhängige Prüfung der korrigierten gemeinsamen
Norm- und Planfassung folgt als gezielte Nachschau. Alle Befunde sind dem Architect und dem Hauptlauf übergeben.
Keine Änderung an Produktquellen, kein Test- oder Gate-Ergebnis in diesem statischen Review behauptet.
