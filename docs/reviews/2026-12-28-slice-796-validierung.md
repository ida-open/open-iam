# Validierung von slice-796

**Rolle** Validator · **Stand** `0ae51c7e0` · **Empfänger** Planner

**Bedarf.** Vor dem Umbau einer Beziehung muss eine Modellverantwortliche wissen, welche Regeln über genau
diese Beziehung lesen und welche Attribute sie berechnen. Bei einer Rückfrage zu einer früheren Freigabe
braucht sie den damaligen Stand. Für beide Aufgaben genügt die Regelstruktur ihres Mandanten.
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[SPEC-456 Nr. 7](../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)

**Entscheidungshilfe.** Im PostgreSQL-Bericht von `DependencyAnalysisPostgresTest` habe ich drei bestandene
Fälle ohne Auslassungen geprüft. In der Basiskomposition zeigt die Gesamtabfrage die aktiven Pakete a und z.
Für z allein erhält die Berechtigte Version 2 und auf ausdrückliche Nachfrage die frühere Version 1.
Die eingereichte Version 3 bleibt als nie aktivierter Stand ausgeschlossen. Zwei Wege zum selben Attribut
bleiben unterscheidbar. So lässt sich eingrenzen, welche Regeln beim Umbau eines der Wege zu prüfen sind.
Die Abfrage braucht dazu keine Einzelfalldaten und hinterlässt die fachlichen Bestände unverändert.

**Vertrauen.** Ein gleichnamiges Paket eines anderen Mandanten bleibt getrennt. Ohne `schema.read` erfährt
die anfragende Person auch bei einer gezielten Versionsfrage nichts über den Bestand. Erkennt der Dienst nach
einer erfolgreichen Abfrage eine Beschädigung, lehnt er die nächste Abfrage insgesamt ab. Der Auditbeleg
erlaubt dem Betrieb, den Vorfall der Anfrage zuzuordnen. Die
[Verifikation](2026-12-28-slice-796-verifikation.md) belegt die Gegenproben zu diesen Grenzen.

**Übergabe.** Bedarf für die Abfrage in der Basiskomposition erfüllt. Die Bindung am öffentlichen Port folgt
in slice-304. Für `REQUEST_ACTION` belegt der Vertragsaufbau nur die leere Projektion. Die Freigabe der Aktion
liegt bei slice-303. Die persönliche Abnahme durch die Modellverantwortliche steht aus.
