# Verifikation von slice-564 am 2026-12-21

**Rolle:** Verifier, GPT-6, unabhängiger Kontext. **Prüfstand:** `b94db16da` auf Hauptzweig-Vorgänger
`951185099`, fachlicher Stand `424c112c7`. Der Übergabecommit enthält allein erzeugte Matrix und Teststempel.
Geprüft nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.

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

**Eingangs-Kontext:** slice-564 §§1–7, SPEC-125 g) (7)–(9), SPEC-301 Nr. 5, SPEC-341 Nr. 1 i),
SPEC-428 Nr. 8, SPEC-441, SPEC-446 und SPEC-542 Anm. 10. Das [Erstreview][review] prüfte den Stand
`57e10a5c0`. Vertragsgrundlagen sind
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, 6 und 7
und [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).

## Lieferpunkte

1. **Verzeichnis und Bindung.** Beide Speicher führen das Verzeichnis. Der Basiseinstieg ermittelt die
   Bindung anhand der registrierten Ressourcen, Typartefakte und Teilnehmer. Der Kernfall prüft auch
   ein fehlendes Modul ohne Datensatz im Mandanten. Der Durchstich mit `werkstatt-typen` erzeugt eine
   Meldung und einen Vermerk. Er prüft beim Neustart den fehlenden Teilnehmer und das fehlende Artefakt.
   Auf `ea931f5f1` legt `KeycloakDurchstichTest` außerdem einen PENDING-Auftrag für eine bestehende
   Identität ohne registrierten `account` an. Die kleinere Komposition startet mit leerem Archiv.
   Enthält es O, fordert sie das konkrete Modul. Der Fall vergleicht den vollständigen Auftrag, O und
   Archiveintrag vor und nach der Abweisung. Diesen physischen Fall trägt `make keycloak-e2e-embedded`.
   Seit `d7e41d2c3` verwendet `ProvisioningModuleStartTest` im normalen `make test` die gleichen
   produktiven Startoperationen mit Speicheradaptern. Er prüft das konkrete Provisionierungsmodul,
   den fehlerfreien Start mit leerem Archiv und den Folgeschritt ArchiveRestore bei vollständiger Bindung.
   Stand `424c112c7` prüft auch den Mandanten ohne Provisionierungsdaten, die unlesbare Quelle und
   das Austragen durch den vollständigen Aufbau. Dieselbe kleinere Komposition erreicht anschließend
   beim unveränderten Archiveintrag die Grenze ArchiveRestore. Die JUnit-Berichte weisen für diese
   Testklasse auf beiden JDKs je drei bestandene Fälle aus.
2. **Modulbestand und Austragen.** Die sechs Fälle in `ModuleRegistryTest` zeigen vollständige und
   unvollständige Bindung, die Leseursache, den Datensatz im zweiten Mandanten, die belegte Typtabelle
   und die Abweisung bei unvollständigem Leerheitsnachweis. Nach erfolgreichem Austragen gibt der Kern
   den Lauf frei. Die PostgreSQL-Integration bestätigt die Wirkung von Modul- und Typtabellenbestand.
   Die [Betriebsanleitung][betrieb] verlangt vor dem Werkzeugaufruf das Beenden anderer Modulprozesse.
3. **Pflichtports.** `ParticipantPortsTest` prüft die Bedingungen für Identity, Provisionierung, Access
   und Governance. Je erwarteter Bindung entfernt der Fall den Port aus den verfügbaren Bindungen und
   prüft Fehlercode und Namen. Die Providerfälle prüfen CLEAR und ClosedMark in der Anlass-Transaktion
   sowie den Filter nach DIRECT, RULE, Ende, Berechtigung und ausgewählten Identitäten.

**V-1 · Rotnachweise nach §§2 und 5.** Der historische Quellstand `b399546e1` zeigt den fehlenden Bestand.
Die sieben fehlgeschlagenen Startfixtures vor `4a427971a` und das auf beiden JDKs falsche erwartete
Fehlerfeld vor `77f5d8242` betreffen den Testaufbau. Beobachtete Fehlschläge der benannten Tests
für Typregel und unterlassenes Eintragen, falsche Modulfreigabe und Lesefehler, übergangene
Tabellenprüfung und fehlende Deklaration eines Pflichtports bleiben bisher offen. Der auf beiden JDKs
beobachtete Fehlschlag für `account` im kleineren Profil zeigt einen vorzeitigen Datenbankzugriff
bei fehlendem DesiredStateParticipant. Das korrigierte Verhalten wurde unter beiden JDKs grün.

Die [Nachschau][nach] auf `77f5d8242` bestätigt F-1 bis F-4. Für N-1 gibt der Aufbau auf
`cf219114d` beiden Kompositionen den für den Testmandanten registrierten Lookup-Provider. Bei N-2
schreibt der Fall die Kennung des eben angelegten Objekts ins Archiv und erreicht damit die
Anwendungsvoraussetzung. Beide Änderungen liegen im Durchstichquellsatz.

## Entscheidungen, Messungen und Umfang

- [ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md) verlangt unabhängig
von der Registrierung lesbare tatsächliche Objekt- und Relationszeilen.
  PERS-CT-22 öffnet eingeschränkt konfigurierte Leser über festgeschriebenem Bestand. Die echte
  PostgreSQL-Integration prüft Sperre, Rollback und Altbestand. `ReplaySubjectBindingTest` prüft
  Verschwinden, Typwechsel, beteiligte Relationsart und die Grenze der Neuplanung.
- Das [Vollraster][mess] und das [Launcherprotokoll][voll] belegen auf `3b500650f` fünf Paare je
  Profil zu 10.000 Aufträgen. A erreichte 1,704 bei Ziel 1,6. B erreichte 60,75 bzw. 71,55
  Aufträge/s ohne Quotenziel. Alle 20 Zellen hatten korrekte Ergebnisse ohne Rest und Doppelübernahme.
  Die Gegenproben ergaben 30/30 und 19/19. Das Kleinraster ergab A-Quote 0,860 und Sensorstatus 1.
  Die Messung gilt für den dokumentierten Host und die dortige Kernzuteilung bei erfasster paralleler
  Last. Die Prüfung nach dem Merge von slice-377 ordnet die Profile statisch zu. A verwendet GrantPolicy.
  Im Modell von B sind keine Relationsschritte enthalten.
- Die [Rechtegegenprobe][rechte] meldete aus synthetischen Testdaten ein zusätzliches UPDATE für den
  Writer auf der Vermerktabelle. Die Sollprüfung endete vor dem Workerstart mit Status 1,
  die Ausgabeprüfung mit PASS. Die effektiven Rechte des regulären Aufbaus wurden separat geprüft.
- Auf dem Zwischenstand `57e10a5c0` liefen beide PostgreSQL-Integrationen. Die vollständige
  Integrationsstufe erneuerte danach den im ersten Gate als überholt gemeldeten Keycloak-Stempel.
- Die archivierte Prüffolge 25 auf `424c112c7` belegt beide JDKs, 589 erfolgreiche Vertragsfälle
  und alle fünf regulären Integrationseinheiten. Die Matrix nennt 2.873 gekennzeichnete Fälle,
  592 Festlegungen ohne Nachweis und null Formbefunde. Das Gate endete am 21. Dezember um 05:01 UTC
  erfolgreich. Die Ausgabe des Stempelchecks enthält für Integration und Generator keine ungültige Einheit.
- Der Diff führt neben Verzeichnis und Bindung die vereinbarte Katalogmigration, die öffentlichen
  Port- und Testkitänderungen, die fachlichen Provider sowie die Fixtures, Messumgebung und Sensoren.
  Die Betreiberanleitung enthält die Abstellpflicht. Die Quellmigration für Adapter, die Aufnahme von
  Governance in die Abdeckungsprüfung und die Zuständigkeit für den späteren Releasevergleich sind im Plan.

Die tatsächliche Wiederanwendung bis READY liegt in slice-315, der produktive Löschlauf mit Signalen
in slice-510, das Einschränkungsprotokoll in slice-565 und die technische Austragungssperre in slice-560.
Die Closure fährt `make e2e-embedded` und `make keycloak-e2e-embedded` auf dem Lieferstand
nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md). Der Diff berührt den
Durchstichquellsatz und seine Launcher.
§7, Register und Risikoausgänge gehören zur Slice-Closure, die drei Paarungen zur Wellen-Closure.

## Verdikt

**Closure blockiert.** Die drei Lieferpunkte sind mit regulären Fällen auf der vereinbarten Teststufe
funktional belegt. Für V-1 fehlen die verlangten beobachteten Fehlschläge der benannten fachlichen
Regeländerungen. Die Ablehnung ungültiger Konfigurationen, das Gate und die Gegenproben des Messprofils
belegen jeweils andere Aussagen. V-1 geht an Planner und Implementer. Die Closure-E2Es stehen aus.

[nach]: 2026-12-21-slice-564-code-nachschau.md
[review]: 2026-12-21-slice-564-code-review.md
[betrieb]: ../user/betrieb-restore.md#stillgelegtes-modul-austragen
[mess]: ../plan/adr/belege/0023/messbericht-slice-564.md
[voll]: ../plan/adr/belege/0023/skalierung-slice-564/voll.txt
[rechte]: ../plan/adr/belege/0023/skalierung-slice-564/rechte-gegenprobe.txt
