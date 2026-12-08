# Welle wave-002-ports — Ports und Typen — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — in diesem Repo v7.0.0).

**Welle:** wave-002-ports

**Abschluss:** 2026-12-08

**Verantwortlich:** Codex als Planner, ADR-Entscheidungen beim Operator

## Was wurde geliefert?

- Die öffentlichen Port- und Typdeklarationen für BLF und IAM liegen in `blf-api` und `open-iam-api`. Der
  BLF-Typkatalog registriert die Schema- und Laufzeittypen. Die getrennten Testkits `blf-testing` und
  `open-iam-testing` liefern die Vertragsfälle mit Aufbaumitteln des Aufrufers und einem gemeinsamen Bericht.
- Die Vertragsfälle belegen Start-, Lese-, Schreib- und Abweisungswege der Ports gegen Testdoubles. Sie führen
  Voraussetzungen und Teil-Vermerke je beobachtetem Fall. Die produktiven Nachweise für Persistenz, IAM und
  Connectoren tragen die konkret benannten späteren Wellen.
- Der Architektur-Beispielsatz prüft seine gesamte erwartete Befundmenge in einem Lauf. Neu verbietende Zeilen
  erhalten ihr Beispiel im selben Slice. Review und Sensor beschreiben die nicht maschinell abgedeckten Formen.
- M2 ist mit `slice-147` belegt. Der Signaturstand enthält die 84 Kotlin-Hauptquellen der Port-Module.
  Das Gate prüft den vollständigen Driven-Katalog mit 29 Einträgen und das Soll-Verzeichnis mit sechs Modulverträgen.
  Beide getrennten Maven-Verbraucher prüfen ihre Adapter auf JDK 21 und 25. Die Gegenproben benennen die betroffenen
  Fälle und lassen die übrigen Fälle grün.

## Was hat funktioniert?

- Testdoubles stellen Fehler und Zustandsübergänge gezielt her. Die Gegenproben zeigen jeweils die tatsächlich
  fehlschlagenden Kennungen. Zeitliche Ränder, Fehlerreihenfolge und getrennte Rechte erhalten eine positive
  Kontrolle mit derselben Ausgangslage.
- Die modulgetrennten Testkit-Berichte entstehen im ohnehin ausgeführten Test-Task und bleiben mit dem Stempel
  verbunden. Auf dem geprüften Stand von `slice-203` meldete `make gates` bei 42 übernommenen Einheiten von 44
  Laufzeiten von 76 bis 83 Sekunden. Der damalige Vergleich vor dem Nachzug umfasste 330 bis 408 Sekunden.
  Die spätere frische Messung übernahm dieselbe Menge in 119,187 Sekunden. Arbeitsbaum und Last sind im
  Trigger-Audit angegeben.
- Unabhängige Reviews und Nachschauen hielten die fachlichen Orakel und den Gegenstand der Tests am Port fest.
  Die Schlussprüfung bindet jede Laufzahl an einen nachprüfbaren Commit auf dem Hauptzweig.

## Was ging anders als geplant?

- Der Eröffnungsplan schnitt vier Slices. Die Port-, Testkit- und Signaturarbeit wurde mit der Spezifikation in
  weitere lieferbare Zuschnitte überführt. Die Versions- und Rechtefragen der späteren Ports erhielten eigene
  Gegenproben und der Signaturstand folgt nach dem letzten Port-Slice.
- Die bei Eröffnung noch offenen Entscheidungen wurden angenommen. Die beiden aufgeschobenen Lieferpunkte von
  `slice-146` sind nach Betreiberentscheidung und erneutem vollständigen Architektur-Lauf bestätigt.
- Beobachtungen zu erlaubten Ausnahmefällen, tatsächlichen Wirkungen und erreichbaren Trägern wurden an den
  Testorakeln, in den Teil-Vermerken und in den konkreten Roadmap-Auslösern nachgezogen. Die Auswertung für
  wiederkehrende Klassen steht im Steering-Loop-Abschnitt.

## Closure-Kriterien der Welle (§3)

| Kriterium | Beleg |
|---|---|
| Alle Slices in `done/` | 78 Katalogeinträge, abgeglichen mit den Lifecycle-Dateien und Verifikationsberichten |
| M2 | `slice-147`, `11b9f643`, Signaturprüfung und `make contract-test` mit 556 bestandenen Fällen |
| Repo-Gates und Durchstiche | Frischer Klon des Closure-Stands, siehe Verifikation |
| ADR-Status und vier Trigger-Klassen | Trigger-Audit unten |
| Carveout-Audit | `slice-245`, Audit-Block unten und eigener Verifikationsbericht |

## Trigger-Audit

### Carveout-Audit

**Audit:** `slice-CO-AUDIT-wave-002-ports` (`slice-245`)  
**Prüfstand:** `11b9f643af0bf61c79455c6d3b4945129d63f38f` auf `main`.
Sichtung gegen das aktive Register und alle drei Einzelnachweise.  
**Audit-Ausgangspunkt:** `7a88094f628156e7c8992e7e5fc2f1c8893afec8`.  
**Prüfdatum:** 2026-12-08

| Carveout | Ausgang nach Sichtung | Weiterer Trigger und Träger |
|---|---|---|
| CO-002 | Aktiv. Mandantenbindung des Keycloak-Ziels, Schutz vor Weiterleitung und Testrollen sind durch `slice-048` und `slice-058` belegt. | `slice-249` weist die eindeutige Belegung von Zugangsdaten und Orten nach. `slice-250` bindet auch den Tokenabruf an die vorgesehene Gegenstelle. |
| CO-004 | Aktiv. `RecordViolation`, `CommandStore` und die Audit-Deklarationen liegen vor. Der PostgreSQL-Adapter ordnet die benannten Nicht-Primärschlüssel-Verletzungen bereits zu. Audit-Teil 4 ist mit `slice-055` belegt. | `slice-053` trägt den Ledger, den Fehler bei bereits belegtem Schlüssel samt Abgrenzung zur konkurrierenden Neuanlage und die Schemaressourcen. Der produktive kanonische Audit-Rest samt Lesen folgt in `wave-003-persistenz`, der Prüfpfad mit `AuditVerifier` in `wave-004-kern`. |
| CO-008 | Aktiv. Die Nachweise für das Ursachenformat, den Abweisungstyp, die Befehlsfelder, den Korrelationsparameter und die optionale Abgleichsform sind im Register eingegrenzt. | `slice-057` trägt R-23 nach dem Spezifikationsnachzug zu [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md). `slice-244`, `slice-246`, `slice-247` und die Roadmap-Auslöser zu R-37, R-39, R-40 und R-44 tragen die benannten Restpfade. |

Die drei Carveouts bleiben im dritten Audit einschließlich Anlegewelle ausdrücklich weiter aktiv.
`wave-010-durchstich` führt sie als Neuanlagen. `wave-001-geruest-und-gates` bestätigt ihre Weitergeltung.
Bei CO-002 sind beide weiteren Träger konkret geplant. Die produktiven
Ledger- und Audit-Pfade von CO-004 haben erreichbare Startbedingungen. CO-008 führt je verbleibender Abweichung
den zugehörigen Auslöser und den Nachweis, mit dem sie endet. Die Einzeldokumente und der Index tragen den aktuellen
Prüftermin. Kein Eintrag hat alle Teile seines Auflösungs-Triggers erreicht.

**Belege:** `slice-048`, `slice-052`, `slice-055`, `slice-058`, `slice-108`,
`slice-118`, `slice-135`, `slice-145`, `slice-147` und die nachgezogenen Roadmap-Auslöser.

### Gates mit Reifestufen

Die Planungs-, Modul- und Review-Bindungen von `d-check` sind aktiv. Der Closure-Lauf prüfte den aktuellen
Sensorbestand. Die Prüfung nach SPEC-504 ist bereits seit der früheren Hochstufung gebunden. Es steht keine
fällige weitere Hochschaltung aus. Die Liste der SOLID-Ausnahmen ist leer.

### ADRs

- Die bei Eröffnung offenen 18 Entscheidungen stehen seit `e7c7485b` auf Accepted. Die Nachprüfung hat keinen
  abweichend angenommenen Entscheidungssatz ergeben. Geprüft sind
  [ADR-0002](../../adr/0002-code-first-objektmodell.md),
  [ADR-0005](../../adr/0005-opentelemetry-collector.md),
  [ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
  [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md),
  [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0021](../../adr/0021-workflow-engine.md),
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
  [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
  [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
  [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
  [ADR-0059](../../adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md).
- Der Operator bestätigte die weiteren Entscheidungen in den Fassungen im Index. Geprüft sind
  [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
  [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).
  Die Annahme der Testkit-Entscheidung 0092 liegt vor 0094 und 0095.
  Der [Nachschaubericht](../../../reviews/2026-12-08-wave-002-adr-annahme-nachschau.md)
  prüft Umfang und Reihenfolge. Die zwei aufgeschobenen Lieferpunkte von `slice-146` sind nach der Prüfung aller
  Architekturbeispiele bestätigt. Die Reconciliation zu 0072 ist Startvoraussetzung von `slice-057`.

- [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und dessen Teilablösung durch 0094 wurden nach
  protokollierten gültig gestempelten Läufen über 60 Sekunden erneut betrachtet. Die vergleichbaren Stichproben
  belegen die Übernahme. Ein Mittel für alle Wellenläufe lässt sich daraus nicht berechnen. Der Bericht aus 0094
  bleibt an den Test-Task und dessen Eingang gebunden. W003 übernimmt die nächste Auswertung vergleichbar
  protokollierter Warmläufe im Wellen-Trigger-Audit. Die produktbezogenen
  Release-Contract- und E2E-Läufe bleiben in W008.
- Der vollständige Aufruf von `make architecture-fixtures` dauerte in der Stichprobe 16,345 Sekunden.
  Das nach seinen Voraussetzungen gemessene Rezept dauerte 2,581 Sekunden. Die Closure bestätigt die
  vollständige Erwartungsmenge nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
  Die nächste wirksame Erweiterung des Verbotsbestands trägt einen vergleichbaren Lauf.
- [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ist durch den frischen Closure-Klon
  belegt. Die drei Durchstiche gehören zum Nachweis der Closure.
- Die Signatur-Selbstprobe aus `slice-147` dauerte im isolierten Messfenster 0,432 Sekunden. Die Grenze von
  1 Sekunde aus [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) wurde dort
  eingehalten. Der Release-Vergleich liegt in W008. Belegte Fehler der Signaturableitung bleiben der erneuten
  Bewertung zugeordnet.

### Hard Rules

- Werkzeug- und Versionsbindung, Suppression-Regel, Lifecycle-Moves, die zeitfreie Architektursicht, unveränderte
  angenommene Entscheidungssätze und die Bindung der Gates an ausdrückliche Entscheidungen gelten weiter.
- Der Bootstrappfad für Abhängigkeits-Prüfsummen dokumentiert die Erstherkunft. Die Prüfung von Signaturen beim
  Schreiben der Prüfsummen bleibt der Auflösungs-Trigger der Erstbeschaffungsregel aus AGENTS.md §3.1.
- Der Stempel-Lauf auf dem Quellstand von `slice-147` hat die 44 betroffenen Dateien aus den echten Prüfeinheiten
  erneuert. Der warme Nachlauf auf `63075d0d` dauerte 60 Sekunden und übernahm 42 von 44 Einheiten einschließlich
  der Vertragsberichte. Für die Herkunft eines Stempels gilt AGENTS.md §3.8.

## Steering-Loop-Einträge

- Geschlossene Soll-Mengen stammen aus der führenden Festlegung. Das Review prüft Einträge und Verweise in beiden
Differenzrichtungen. Ein Fall leitet das Orakel aus der Festlegung oder einem durchgerechneten Zustand ab, bevor er
den Laufbericht liest.
  — liegt in `.harness/skills/reviewer.md §Prüfungen im Plan- und Code-Review`.
  Auslöser `BEO-ALL/abschliessende-liste-unvollstaendig` (slice-016, slice-129, slice-131, slice-146, slice-147,
  slice-179 — 6×).
  Auslöser `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (slice-167, slice-177, slice-217 — 3×).

- Das Plan-Review ordnet jedem beobachtbaren Teilsatz aus §1 einen Lieferpunkt in §2 zu. Quantoren, Grenzen,
Ausnahmen und übernommene Befunde gelten in beiden Abschnitten im selben Umfang.
  — liegt in `.harness/skills/reviewer.md §Prüfungen im Plan- und Code-Review`.
  Auslöser `BEO-ALL/dod-wortlaut-hinter-dem-ziel` (slice-146, slice-167, slice-218 — 3×).

- Ein nebenläufiger Fall wartet mit begrenzter Frist auf eine beobachtbare Zustandsänderung oder ein Ereignis. Die
Nachschau zu einem Lastbefund nennt den Aufbau und belegt das Ergebnis unter der beobachteten Last.
  — liegt in `.harness/skills/reviewer.md §Prüfungen im Plan- und Code-Review`.
  Auslöser `BEO-ALL/flackernder-fall-unter-last` (slice-054, slice-083, slice-140 — 3×).

- Eine gezielte unabhängige Nachschau prüft die fachliche Korrektur eines MEDIUM- oder HIGH-Befunds am korrigierten
Diff vor der Verifier-Übergabe. Ihr Bericht nennt den Ausgang je Finding.
  — liegt in `.harness/skills/reviewer.md §Prüfungen im Plan- und Code-Review`.
  Auslöser `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (slice-136, slice-163, slice-166, slice-167, slice-170,
  slice-175, slice-177, slice-182, slice-192, slice-217, slice-218 — 11×).

- Jeder Pflichtfall benennt die erreichbare Vorbedingung, die tatsächlich ausgeführte Stelle und die beobachtete
Folge. Das gilt auch für Pfade, die vorher abweisen. Testname, KDoc und Assertion tragen dieselbe Zusage.
  — liegt in `.claude/commands/implement-slice.md §Schritt 18`.
  Auslöser `BEO-ALL/pflichtfall-widerspricht-der-zusage` (slice-016, slice-020, slice-136, slice-139, slice-167,
  slice-169, slice-173, slice-177, slice-180, slice-183, slice-187, slice-193, slice-197, slice-200, slice-205,
  slice-216, slice-218, slice-226, slice-239, slice-240 — 20×).
  Auslöser `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (slice-016, slice-198, slice-199, slice-201, slice-202,
  slice-219, slice-220, slice-225, slice-243 — 9×).
  Auslöser `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (slice-145, slice-162, slice-183 — 3×).

- Bei einer Änderung veröffentlichten Verhaltens geht die zugehörige Dokumentation gegen den genauen Spec-Satz mit
Bedingungen, Fehlerausgängen und Modalität.
  — liegt in `.claude/commands/implement-slice.md §Schritt 18`.
  Auslöser `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (slice-139, slice-175, slice-183 — 3×).

- Der Abgleich nach einer Änderung der Spezifikation erfasst die betroffenen Prosasätze der Architektur-Sicht über
Zustände, Schranken und Rechtewirkung ebenso wie das Diagramm.
  — liegt in `.claude/commands/implement-slice.md §Schritt 18`.
  Auslöser `BEO-ALL/sicht-satz-widerspricht-spec-nach-festlegung` (slice-019, slice-020, slice-175 — 3×).

- Solange die Betreiberentscheidung aussteht, nennt der betroffene Spec-Satz die Lesart als solche und verweist auf
den maßgeblichen Buchstaben oder Absatz des Lastenhefts.
  — liegt in `.claude/commands/implement-slice.md §Schritt 18`.
  Auslöser `BEO-ALL/lesart-ohne-kennzeichnung-im-text` (slice-175, slice-182, slice-183 — 3×).

- Ein genannter Träger führt den konkreten übernommenen Satz oder Pflichtfall im Ziel, in der DoD oder in seiner
Roadmap-Zeile. Die Closure liest den Auslöser zusammen mit dem Zieltext des Trägers. Eine Roadmap-Zeile nennt den
beobachtbaren Start der Arbeit und den Gegenstand für die Eröffnung.
  — liegt in `.claude/commands/implement-slice.md §Schritt 24`.
  Auslöser `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (slice-145, slice-162, slice-175, slice-204 — 4×).
  Auslöser `BEO-ALL/spec-luecke-ohne-traeger` (slice-145, slice-162, slice-170, slice-192, slice-197, slice-199,
  slice-217, slice-235 — 8×).
  Auslöser `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (slice-144, slice-145, slice-183, slice-245 — 4×).

- Messungen für einen Schwellenentscheid dokumentieren die konkurrierende Arbeit im Messfenster. Eine Störung führt
zu einer Wiederholung unter den dokumentierten Bedingungen oder zu einer engeren Aussage über den gemessenen Aufbau.
  — liegt in `docs/plan/adr/belege/README.md §Regeln der Ablage`.
  Auslöser `BEO-ALL/messung-unter-fremdlast` (slice-001, slice-007, slice-036 — 3×).

## Beobachtungs-Register

Der aktuelle Zähler steht im [Beobachtungs-Register](../observations/). Der vorherige Abschnitt nennt je
übernommene Regel die Belegklasse und ihren Herkunftsanker.

## Folgeträger

- `slice-249` und `slice-250` übernehmen die eindeutige Belegung und die Bindung an die Gegenstelle aus CO-002.
- `slice-053`, `slice-057`, `slice-244`, `slice-246` und `slice-247` tragen die im Audit benannten produktiven Reste.
- `slice-059`, `slice-061`, `slice-062` und `slice-063` sind weiterhin nötig. Ihre Träger sind die
  Persistenz- und Kernwelle, `slice-057` als Startbedingung sowie der jetzt verfügbare `ObservabilityPort`.
- `slice-161` führt mit dem echten Autorisierungsschritt `POL-CT-06` aus und zieht den Policy-Verbraucher nach.

## Verifikation

Frischer Klon auf `e578e4b081d6fc7101ac8afbe334b5ffac8c9f34`. Die Laufzahlen beziehen sich auf diesen Stand.

| Aufruf | Exit | Wandzeit |
|---|---:|---:|
| `make gates` | 0 | 122 s |
| `make durchstich` | 0 | 24 s |
| `make durchstich-keycloak` | 0 | 54 s |
| `make durchstich-ganzer-weg` | 0 | 43 s |

- `make gates` übernahm 41 von 44 Prüfeinheiten. Der Vertragsbericht meldete 556 Fälle
  (404 BLF und 152 IAM). Der Signaturstand und die Herkunft der Stempel sind im Gate geprüft.
- Die drei Durchstiche führten ihre jeweiligen Testprozesse mit PostgreSQL beziehungsweise Keycloak aus.
  Die XML-Berichte weisen 73, 13 und einen bestandenen Test aus.
- Das [Archiv](wave-002-ports/archive.zip) enthält die 78 Wellen-Slices, 74 seit dem vorigen Abschluss
  erledigte wellenlose Slices und 417 Review- und Verifikationsberichte. Die ZIP-Integritätsprüfung war grün.
