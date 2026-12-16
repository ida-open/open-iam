# Review-Report: slice-351-basiskomposition-der-referenzanwendung-abdecken — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3 und Repo-Konventionen mit gezielten Nachschauen.

**Gegenstand:** `slice-351`, Lieferdiff `9ddacb7e6..01c793943` (18 Dateien). Zwischenstände `4471c4490` (Basisstart),
`2a9651544` (Identität), `31426bf67` (Archiv), `e3229986a` (Audit) und `c164ff78f` (Objektport und Untergrenze).

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-351` §1 bis §3 und `wave-011-testabdeckung` §5. `SPEC-301`, `SPEC-341`, `SPEC-346`, `SPEC-348`,
  `SPEC-349`, `SPEC-411`, `SPEC-418` bis `SPEC-420`, `SPEC-428`, `SPEC-441`, `SPEC-482` und `SPEC-538`
  bis `SPEC-539`. [Spezifikation](../../spec/specification.md)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 bis §3.9 und §4. `slice-315` und `slice-316` tragen die Archivfolgepflichten.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Mehrfachabsenz trägt Einzelabsenz. | §3 | Basisstart | ja | Trägerzuordnung |
| F-2 | MEDIUM | Testzustände verletzen Produktzusagen. | SPEC-301/348 | drei Gruppen | ja | Ausgangszustand |
| F-3 | LOW | Tags reichen über das Unit-Orakel hinaus. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Identität, Archiv | ja | Tag-Reichweite |
| F-4 | LOW | Lesereihenfolge und Referenzgleichheit sind festgeschrieben. | SPEC-441/348 | Unit-Tests | ja | Ist-Form |

**F-1.** `BasiskompositionTest.kt` auf `4471c4490` prüft `LookupKeyProvider` zugleich ohne beide Archivrollen und
`DeletionLogArchive` zugleich ohne Vermerkarchiv. §3 fordert „Die Fälle isolieren jeden fehlenden Port“.
Nur der PostgreSQL-Träger isoliert bereits beide Archivrollen.

**F-2.** Die wiederkehrende Klasse betrifft erreichbare Zustände im echten Pfad. `IdentityReadAuthorizationTest.kt`
auf `2a9651544` gibt für `PERSON` eine fremde `personId` und für `SERVICE` keine zugehörige Person zurück.
`SPEC-348` Nr. 5 gibt beide Projektionen vor. `IdentityArchiveStartupTest.kt` auf `31426bf67` führt gesperrte,
vorgemerkte und gelöschte Mandanten mit `version = 1`, ohne Sperrverlauf und ohne Frist oder Löschbeginn. Der
strukturierte Konfigurationsfehler mit `port = DeletionLogArchive` bildet einen Ausgang außerhalb der realen
Archivbindung ab. `AuditVerificationCompositionTest.kt` auf `e3229986a` behandelt angelegte Mandanten als leere
Ketten. `SPEC-301` Nr. 2 bindet beim `CREATE` bereits `TENANT_CHANGE` an dieselbe Transaktion. Der Nachzug auf
`c164ff78f` erzeugt diese Kette. `SPEC-301` Nr. 4 verlangt ihre Version im `objectRef`. Ein doppeltes `CREATE`
bei geführtem Mandanten gehört nach `TEN-E2E-002` zur vorhandenen Kette.

**F-3.** Der Wert-Fake auf `2a9651544` zählt Lookup-Priorität und fachliche Abweisung unter `SPEC-346`
Nr. 3 a) bis d). Sein Körper reicht Werte weiter und verarbeitet vorgesehene Rückgaben. Der Archivschritt
auf `31426bf67` nennt `SPEC-428` Nr. 3 f), während der vorläufige Bestand bei einem Treffer
`PORT_NOT_CONFIGURED/ArchiveRestore` liefert. Diese Meldungsform trägt die lokale Freigabegrenze.

**F-4.** Die Urheberprobe auf `2a9651544` verlangt `assertSame(actorRecord, resolved.actor)`. Auf `e3229986a`
verlangt die Audit-Leseprobe die interne Folge „Prüfpunkte“, „Ereignisse“, „Kopf“. Der Auditvertrag bindet die
Lesearten an ein gemeinsames Lesebild. Beim Urheber bestimmt die Spezifikation die fachlichen Werte.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in §3 und `31426bf67`. | Einzelner Suchschlüssel fehlt. Reale Probe isoliert beide Archive. |
| F-2 | Behoben bis `2cd13617a`. | Urheber, Mandant, Archivfehler und Audit-Einträge an Normzuständen geprüft. |
| F-3 | Behoben in `31426bf67` und `e3229986a`. | Tags beobachten Übergabe, Ergebnis und lokale Freigabegrenze. |
| F-4 | Behoben in `31426bf67` und `2cd13617a`. | Wertgleichheit und normbezogene Reihenfolge. |

`ce87580f0` verwendet in der Installationskette die Abweisung einer Anfrage an einen nie angelegten Mandanten.
`2cd13617a` führt im Ereignis der regulären Mandantenanlage die Version 1 und prüft am Objektport die zugesagte
Reihenfolge vom Kontext über die Zuordnung zur Berechtigung. Der Objektabruf bleibt an dieselbe Transaktion gebunden.

Der Test weist `ArchiveRestore` als technische Haltegrenze des vorhandenen Adapters aus.
`SPEC-411` Nr. 8 bindet die vollständige Wiederanwendung. Ihr Träger ist `slice-315`.

## Geltung der Belege

- **Basisstart.** Die öffentliche Basiswurzel prüft Pflichtbindungen vor Zielbindung und JDBC. Fehlender
  Suchschlüssel, Löschablage und Rollenbindung werden als getrennte Pflichtangaben beobachtet. Der
  positive Supplier-Abbruch belegt das Ende der lokalen Vorprüfung. Die bestehende Strukturabweichung
  beim Cleanup-Intervall und bei der Gruppengröße ist in §3 verankert. Den vollständigen Bootstrappfad
  mit `InitializationFailed.parameter` und Rückkehr nach `CREATED` trägt die Kernwelle über `FrameworkLifecycle`.
- **Identität.** Die Methode `RecordPrincipalIdentity.resolveActor` bleibt an dieselbe Instanz gebunden.
  Der Fake erfasst Transaktion, Mandant, Principal, behauptete Kennung und Uhrzeit. Der echte Resolver und
  `PrincipalIdentityDurchstichTest` beobachten Lookup, Priorität, fachlichen Ausfall und PostgreSQL-Audit.
  Das gewöhnliche `ObjectComponent.get` bindet Identitätsauflösung, Objektabruf und Berechtigungsschritt
  an dieselbe Transaktion. Das Orakel liest die aufgelöste Identität und die betroffene Ressource am Schritt.
- **Archiv.** Dieselben PostgreSQL-Rollen prüfen Erreichbarkeit, Mandantenliste, Löschprotokoll und
  Vermerkkategorien. Eine gemeinsame Instanz benötigt eine Verbindungsprüfung, getrennte Instanzen zwei.
  Die Vorprüfung stoppt bei Ausfall oder gefundenem Eintrag. Der Produktträger `PrincipalIdentityDurchstichTest`
  belegt reale Verbindungs- und Lesewirkung. `slice-315` führt die Wiederanwendung, `slice-316` die Abschaltung.
- **Audit.** Der öffentliche Konstruktor bindet `PostgresUnitOfWork.readOnlySnapshot`, die echten Registry- und
  Kettenadapter sowie dieselben übergebenen Schlüssel. Das Unit-Orakel beobachtet den zugehörigen Mandanten-
  beziehungsweise Installationsraum, einen separaten Registeraufruf und Kopf, Prüfpunkte und Ereignisse
  je gültigem Prüfstand. `AuditVerifierDurchstichTest` hält den Produktpfad einschließlich `AVR-SC-01/02/03`.
  `AuditPruefLesebildIntegrationTest` hält die PostgreSQL-Isolation und Schreibabweisung.

## Laufbelege

- `make test` meldet auf `2cd13617a` je 43 reguläre Unit-Fälle auf JDK 21 und 25. Die Vorbereitung mit
  Abdeckung, Matrix und Doku endete um 08:38:11 MEZ mit Exit 0. Die Matrix enthält 2288 Fallkennungen,
  507 Festlegungen ohne Nachweis und 0 Formbefunde. Alle drei Integrationseinheiten zeigen `Einheit PASS`.
- `make coverage-check` misst 25,3 % Zeilen (301/1186) und 20,0 % Zweige (150/749) im vollständigen Nenner.
  Der Ausgang auf `1b4266602` war 19,2 % (225/1166). Die Sperrklinke erhöht die Untergrenze von 15 auf 25 %.
- Der Doku-Lauf auf `ec8663a` meldete eine überlange Planzeile. Das Vollgate auf diesem Stand wurde danach
  mit Exit 143 beendet. `01c793943` bricht ausschließlich diese Zeile um. Der Doku-Nachlauf meldet 2755/0.
- `make gates` endete auf `01c793943b673b883ba9579c80daa68f6a64975e` am 2026-12-16 um 08:47:05 MEZ
  mit beobachtetem Exit 0. Der Arbeitsbaum war danach sauber. Der Gate-HEAD und der erneut gelesene Inhalts-Hash
  `4da5f9d020e393dbad6d6018b1225543d97326c8f47b958c7125e0d5612a347f` stimmen. Doku 2755/0,
  Architektur 0 Befunde, 558 Vertragsfälle PASS und gültige Stempel.

`SPEC-539`, seine Historie und `tools/repo/coverage/untergrenzen.txt` führen die nach der Sperrklinke erreichten
25 % für `referenzanwendung`. Der Diff ändert weder E2E-Auslöserliste noch Coverage-Ausnahmen. Die
geänderten Dateien unter `referenzanwendung/` lösen die beiden seriellen Closure-E2E aus (`SPEC-542` Anm. 10 Nr. 7).
§7 verankert `make e2e-embedded` und `make keycloak-e2e-embedded` je mit Exit und geprüftem Liefercommit.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Produktionspfade · Basisstart, Identität, Archiv und Audit | Geprüft, ohne offenen Produktbefund. |
| Öffentliche Signaturen, Transaktion und Scope | Geprüft, ohne offenen Produktbefund. |
| Sensoren, Stempel und Coverage-Konfiguration | Geprüft, Laufbelege siehe oben. |

## Summary

| Kategorie | Gefunden | Offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 3 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Trägerzuordnung · Unzulässiger Ausgangszustand · Tag-Reichweite ·
Fall schreibt Ist fest.

## Verdikt

**Merge-blockierend:** nein. Der technische Stand `01c793943` ist konform.

**Übergabe:** Die Planner-Closure verankert die beiden E2E-Läufe und die bekannten Folgepflichten zur
Initialisierung und Archivwiederanwendung. Der Verifier bestätigt unabhängig die DoD und die Reichweite der
Nachweise. Vor dem Push gilt das Vollgate auf dem endgültigen sauberen Liefercommit.
