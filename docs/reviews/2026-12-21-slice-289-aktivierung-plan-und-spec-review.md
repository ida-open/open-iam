# Review-Report: slice-289 — Aktivator, Wirkbeginn und Altbestandsübergang — 2026-12-21

**Review-Art:** Design- und Plan-Review gegen Lastenheft, Spezifikation, Architektur, ADR und Träger.

**Gegenstand:** R1 `spec-sicht.patch`, `plan.patch` und `befund-und-abnahme.md` im Entwurf
`slice-289-activator-entwurf`, Basis `main` `edae4598f`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- slice-289 §§1–5, abgeschlossene Plan-Nachschau vom 21.12., vorliegender R1-Entwurf.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- SPEC-005, SPEC-041, SPEC-123/124, SPEC-386, SPEC-402, SPEC-440/441, SPEC-446, SPEC-457/462/463,
  SPEC-486, E2E-024 und CAU-E2E-17; Architektur-Sicht Regelpaket-Aktivierung und Prozesskomponente.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- Review zu slice-286 vom 09.12. (Nachschau R2, F-1 Wiederholung des externen Schema-Installers),
  Review zu slice-558 und der Planabgleich der Welle vom 21.12.
- AGENTS.md §§3–6, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Finding-Kategorien.

---

## Findings

**F-1 · HIGH · SPEC-005 Nr. 4 a), c),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
Mehrdeutige Audit-Herkunft bei Folgefestlegung.**

Fundstelle im R1-Spec-Patch: „`belowSequence` steigt nur“ und „in `ProcessAbort.actor` festgehaltene“.
Bei einer erneuten Abbruchfestlegung vor Abarbeitung des Gruppenworkers umfasst diese auch ältere, bereits
von einer ersten Festlegung erfasste Instanzen. Ersetzt ein jüngerer Aktivierungsdatensatz den älteren, verliert
das nachgelagerte Audit dessen Actor, Urheber und Zeit trotz schon verbindlich wirksam gewordenem Abbruch.
Verifizierbar: ja, reguläre Folgeaktivierung mit verschiedenen Activators und verzögertem Worker sowie Instanz aus
dem Zwischenstand.

**F-2 · MEDIUM · SPEC-440 Nr. 6 g) im Entwurf · Zeitpunkt der Katalogprüfung ohne unterscheidbare Beobachtung.**

Fundstelle R1-Plan, §3: „Übergabe, Aktivierung und spätere Verarbeitung haben verschiedene Zeitpunkte“.
Eine konstante Uhr während einer Aktivierung kann auch dann dieselbe Zeit liefern, wenn Teilnehmer und Katalog
separat lesen. Die neue Zusage der Weitergabe genau des bei der Freigabeprüfung verwendeten Zeitpunkts ist damit
noch nicht beobachtbar. Verifizierbar: ja, kontrollierte unterschiedliche Uhrablesungen innerhalb einer regulären
Aktivierung mit Beobachtung des tatsächlich für die Prüfung verwendeten Werts und des persistierten Wirkbeginns.

**F-3 · MEDIUM · Modul 5 §Ziel-Form: Slice · Einrichtungsweg fehlt im Lieferpunkt.**

Fundstelle R1-Plan, §2: „Stand bleibt der kontinuierliche Beginn erhalten oder beginnt mit erneuter Einführung“.
Der Lieferpunkt enthält die entwickelte externe Altbestandseinrichtung samt Abbruchpfaden aus §3 nicht. Eine
Definition of Done ohne diese Zuordnung kann nach reinen Neuinstanz- und Aktivierungstests fertiggemeldet werden.
Verifizierbar: ja, Plan/DoD-Abgleich und PostgreSQL-Einrichtungstests.

**F-4 · LOW · AGENTS.md §3.7 · Datei-Tabelle bereits ergänzt.**

Fundstelle R1-Plan, §3: „Der Planner ergänzt die Datei-Tabelle“.
Die Datei-Tabelle trägt bereits eine neue Zeile für den Installer und den Integrationsfall. Der Satz bezeichnet
im selben Entwurf eine ausgeführte Bearbeitung als ausstehend. Verifizierbar: ja, Planabgleich.

**F-5 · MEDIUM · Vorgänger-Review slice-286 R2 F-1 · Schemaübergang bei vorhandener Zieltabelle offen.**

Fundstelle R1-Entwurfsbegründung: „Ein bereits installiertes Zielschema ... liegen außerhalb dieses einmaligen
Einrichtungswegs.“ Das Einrichtungsverfahren hat zwei Zieltabelle(n); ein Aufruf bei bereits vorhandenen oder
teilweise vorhandenen Zieltabellen ist nicht mit beobachtbarer Folge spezifiziert. Bereits ein früherer Installer
hatte diesen Wiederholungsbefund beim vorzeitigen Erfolg. Verifizierbar: ja, PostgreSQL-Erst- und Wiederholungsfälle
mit unverändertem Fach- und Schemazustand bei Abweisung.

## Negativbefunde

- **Actor und Zeit als interne Portwerte.** SPEC-402 Nr. 1 definiert Urheber als Mengen. `activationCauses` in
  `RulePackageCatalog.kt` führt Aktivator und Unterzeichnende als Menge. `Actor` ist vorhandener Typ aus `Audit.kt`.
  SPEC-041 e) verwendet den Aktivierungszeitpunkt zur Gültigkeitsprüfung; SPEC-005 Nr. 6 führt denselben Zeitpunkt.
  `checkActivation` liest dafür `clock.now()`. Die Art der Übermittlung schärft den bestehenden internen Port und
  wahrt [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 3 sowie
  [ADR-0021](../plan/adr/0021-workflow-engine.md). Die Architektur-Sicht folgt dem geänderten Katalog-Teilnehmer-Aufruf.
- **PACKAGE-Sperre.** SPEC-441 Nr. 3 b) weist der Katalogeintragssperre aus SPEC-005 Nr. 4 b) `PACKAGE` zu;
  Nr. 3 a), c) und SPEC-386 Nr. 6 normieren beide Modi, Transaktionsdauer und Reihenfolge. Der bestehende
  `CounterStore` trägt die Operation. Der Entwurf erfindet keinen Katalogport.
- **Konkrete reguläre Träger.** `RuleActivationPostgresTest` führt mit `Freigabe` bereits Ersteller, Freigebenden
  und `operator` getrennt und prüft die Menge in Aktivierungsaufträgen. Der Prozessdurchstich führt reguläre
  Aktivierung und Prozessverarbeitung zusammen. Der Plan erhält die atomare Aktivierung, den gebundenen Stand,
  genau ein Audit und die Wiederanlauf-/Restorefälle. Die noch fehlenden Beobachtungen stehen in F-1 und F-2.
- **Altbestand.** `RulePackage.kt` weist im Altstand `processAborts` ab. `blf-catalog.yaml` enthält `received_at`
  und den aktiven Lifecycle, jedoch keinen Aktivierungszeitpunkt. `RulePackageCatalog.successEvent` unterscheidet
  regulären Empfang und Aktivierung nicht verlässlich.
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) und
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) begrenzen Schema- und
  Migrationspflichten.
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) vergleicht
  veröffentlichte APIs mit letzter freigegebener Version; M5 ist offen.
  Die vorgeschlagene externe Vorprüfung begrenzt sich auf den Entwicklungsaltbestand vor neuem Lauf. Historische
  Stände und gebundene Instanzen bleiben erhalten. Ein unbekannter Wirkbeginn führt zur Abweisung ohne DDL oder
  Fachänderung. Eine fachliche Folgeaktivierung oder separate Datenhaltung erfordert die eigene Betreiberentscheidung.
  Der öffentlich zugesagte Wiederanlauf und die Restore-Semantik für neue persistierte Zustände gelten weiter.
- **Werkzeug und Träger.** `PostgresRecalculationStandUpgrade`, `Referenzschema.kt`, `recalculation-stand-upgrade.sh`,
  `durchstich-schema.sh` und der bestehende Integrationsfall zeigen den externen, transaktionalen Pfad aus
  gepinnten neutralen Schemaartefakten. Der Adapter bindet `blf-model`; der äußere Installer ist vom laufenden
  Adapter getrennt. F-5 betrifft die Abnahme des Wiederholungspfads. Keine neue Toolchain erforderlich.
- **Quellenabgleich.** Suchausdrücke `ActivationParticipant`, `activatedAt`, `ProcessAbort`, `PROCESS_INSTANCE_ABORT`,
  `PROCESS_ABORT`, `CounterKey.Package`, `PACKAGE(packageId)`, `received_at`, `activationCauses` und
  `PostgresRecalculationStandUpgrade`: die jeweiligen Aufruf-, Daten-, Arbeitseinheiten- und Auditstellen sind geprüft.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Mehrdeutige Audit-Herkunft bei Folgefestlegung · Zeitpunkt der Katalogprüfung
unbelegt · Einrichtungsweg fehlt im Lieferpunkt · Zustandsaussage über ausstehende Änderung ·
Schemaübergang bei vorhandener Zieltabelle offen.

## Verdikt

**Merge-blockierend:** ja. Der Actor-/Zeit-Port ist als solcher fachlich tragfähig. Die Auswahl der wirksamen
Abbruchfestlegung und die zugehörigen Beobachtungen sind präzisierungsbedürftig. Die externe
Altbestandsvorprüfung ist bei der begrenzten vorliegenden Entwicklungslage fachlich vertretbar; ihr Lieferpunkt
und Wiederholungspfad bedürfen der Ergänzung. Der Operator entscheidet über die Betriebsgrenze dieses Altbestands.

**Übergabe:** Architect und Planner beheben die Befunde, eine gezielte Nachschau bewertet die R2-Korrekturen.
Reines Dokumentenreview. Keine Produktänderung und kein Testlauf. Die unabhängige Verifikation des gebauten
Stands bleibt erforderlich.
