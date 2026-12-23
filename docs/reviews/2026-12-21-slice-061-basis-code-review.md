# Review-Report: slice-061, Basisträger — 2026-12-21

**Review-Art:** Code, Teilstufenreview gegen Plan, Entscheidungen und Konventionen.

**Gegenstand:** slice-061, Basisträger-Diff `730265957..0e8efbbd9`, eingefrorene Lesekopie des Commitstands.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** Codex · **Datum:** 2026-12-21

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

- slice-061, §1–3 mit Planpräzisierung R2 vom 2026-12-21; offene Slices 315, 566, 561, 563, 562 und 530.
- Accepted [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 1–6,
  ergänzend [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und die Isolationspflichten
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- SPEC-402 Nr. 1, 5 und 7; SPEC-441 Nr. 2, Nr. 4 d), g), Nr. 9; SPEC-304 Nr. 1; SPEC-299 Nr. 6;
  SPEC-446 Nr. 1; ARC-004, ARC-086 und ARC-087.
- Frühere normative Nachschau `2026-12-19-slice-558-nachreview-adr-0125-spec.md`, insbesondere N-1 bis N-4;
  unabhängiger Review der Umplanung `2026-12-21-wave-004-061-315-561-umplanung-review.md`.
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`.
- Suchabgleich in der Spezifikation über `StandCauseStore`, `StandKey`, `StandCauses`, `PERS-CT-29`, `ISO-01`,
  `ISO-03`, `PERS-CT-18`, `SPEC-402`, `SPEC-441`, `recordSetup`, `eraseTenant`, `$id`, `onlyBy` und `CauseSet`.

**Umfang des laufenden Baus:** Die öffentliche Pflichtsignatur der Objekt- und Relationsschreiber, ihre regulären
Aufrufer und Erasure-Bindung, Anlage ohne Ersatzmenge und Objektträgerentfernung, Zuweisungsschranke,
Einrichtungsupgrade samt Audit und Metrik sowie die dazugehörigen Vertrags- und Integrationsfälle folgen im selben
Slice. Der Entwurf zur Positionsbindung (vorgesehene ADR-Nummer 0150) war beim geprüften Commit noch nicht
angenommen. Dieser Bericht beurteilt die
vorliegende direkte Standport-Implementierung und ihre bereits als vollständig berichteten Einzelverträge.

---

## Findings

Die folgenden Befunde verwenden das Output-Schema des Reviewer-Skills, `v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | PERS-CT-18 meldet einen vollständigen Vertragsfall, obwohl `recordSetup` im zulässigen Installationsgeltungsraum nicht ausgeführt wird. Ein Adapter, der diese reguläre Einrichtungsoperation nur im Mandantengeltungsraum unterstützt, könnte den Fall bestehen. | SPEC-441 Nr. 2 g), Nr. 9 PERS-CT-18; [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/StandCauseStoreContract.kt` · `unitOfWork.execute(TransactionScope.Installation)` in `scopeIsChecked` | ja, erweiterter gemeinsamer Vertragsfall | Vollständig berichteter Vertragsfall mit unvollständigem Orakel |
| F-2 | MEDIUM | ISO-03 beobachtet die begrenzte Erasure bei beidseitig gleicher Kennung. Der reguläre schreibende Standport-Aufruf mit einer erstmalig im lokalen Mandanten benötigten Menge und der Unabhängigkeit von einem bereits im anderen Mandanten gespeicherten Stand ist im vollständigen ISO-03-Label nicht durch ein Orakel gedeckt. | SPEC-304 Nr. 1, ISO-03; SPEC-441 Nr. 2 g); [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/StandCauseStoreContract.kt` · `private fun writesStayInTenant` | ja, erweiterter gemeinsamer Vertragsfall | Vollständig berichteter Vertragsfall mit unvollständigem Orakel |
| F-3 | LOW | Die Aufrufzeile für die Bestandsseite hat 123 Zeichen. | Reviewer-Skill, Kotlin-Zeile über 120 Zeichen | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStandCauseStore.kt` · `access.recordSetup(typeId, members) { after -> objects.page` | nein, statisch belegt | Kotlin-Zeile über 120 Zeichen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api`, gelieferter Teil des Standports | geprüft, ohne Befund: typisierte Position mit optionaler Attributkennung, Kantenmenge und Zuweisungslage; `CauseSet` als verpflichtendes Argument der Vereinigung. Die direkte API ist im Katalog unter `stand-cause-store` registriert. |
| `blf/adapters/driven/blf-persistence-postgresql`, direkte Vereinigung und Ersatzmenge | geprüft, ohne Befund: je Träger und Mandant exklusiver, transaktionsgebundener Schlüssel; danach gespeicherte Menge bzw. Ersatzmenge. Set-Vereinigung der vollständigen ActorRecords und Origins und logisches Oder für `unknown`; wiederholte Mengen ergeben dieselbe Menge. Die Serialisierung verwendet den vorhandenen `CauseSetCodec`. |
| `blf/adapters/driven/blf-persistence-postgresql`, Setup | geprüft, ohne Befund: Installation des Typ-Einrichtungsstands und Markierung fehlender `$id`-Träger im selben `tx`. Die Sperre gilt für den Typ im Mandanten; ein bereits vorhandener Einrichtungsstand beendet den wiederholten Aufruf. Der Bestandsport wird seitenweise in derselben Transaktion gelesen. |
| Ersatzmengen beider Adapter | geprüft, ohne Befund: Position und Kantenmenge erben vom `$id`-Träger, Zuweisungslage vom `$id`-Träger des Typs `identity`. `OPERATION` erfordert einen markierten Setup-Träger und einen Einrichtungsstand, der das Mitglied nicht enthält. Fehlt der Anker, bleibt `unknown`. |
| `blf/testing/blf-testing/src/testFixtures`, Memory-Doppel | geprüft, ohne Befund: gemeinsame Memory-Transaktionsüberlagerung und Schlüsselraum mit Mandant und typisiertem Stand. Vereinigung liest unter exklusiver Sperre und speichert kopierte Mengen. Der Bestand wird bei normalem Commit gemeinsam sichtbar. |
| Transaktionsbindung, Speicherabbruch und Scope | geprüft, ohne Befund: die Methoden nutzen die vorhandene JDBC- bzw. Memory-Transaktion. Abbruch und Schließen werden durch deren bestehende Zugriffsfunktionen gehalten. Die jeweilige Mandantenzuordnung wird vor der Datenlesung geprüft. |
| Erasure des gelieferten Standports | geprüft, ohne Befund: positive Grenze, mandantenbezogene Entfernung von Trägern und Einrichtungsdatensätzen in insgesamt höchstens `limit`, Zählung beider Arten. Die Einbindung in fachliche Objekt- und Mandantenentfernung gehört zum noch laufenden Bau. |
| Neutrales Schema, Postgres-DDL, Portkatalog und Sensor-Bindung | geprüft, ohne Befund: die beiden Tabellen und der Objektindex stammen aus der Adapter-Ressource; der Typ-Einrichtungsstand und der kanonisch als Liste kodierte Standschlüssel sind jeweils mandantengebunden. Die Generatorpaare, registrierten Schema-Sichten und die Gate-Kataloge sind im Diff nachgezogen. |
| Gemeinsamer Basisvertragslauf | geprüft, Befunde F-1 und F-2, im übrigen ohne Befund: tatsächlicher gleicher Fixture-Einstieg für Memory und PostgreSQL, ordinäre positive Mengen-, Rollback-, Wiederholungs- und Zählorakel. Das Orakel für zwei aufeinander wartende Schreibtransaktionen nutzt die bestehende fristgebundene Hintergrund-Fallhilfe. Der Bericht aus dem geprüften Commit kennzeichnet PERS-CT-29 als Teil. |
| Offene weitergehende PERS-CT-29-Anteile | geprüft auf Zuordnung: Die erste Stufe enthält noch keinen produktiven Objekt-/Relationsschreibvertrag, keinen vollständigen Test der Zuweisungslage und der gekennzeichneten Bestandsobjekte ohne Einrichtungsstand. Die regulären Integrationswege und restlichen Basisfälle nach dem Plan sind laufende Arbeit. Die späteren Link-, Offers-, Protection- und Bestätigungsanteile bleiben ihren zugeordneten Slices vorbehalten. |

Der Reviewer hat den Diff gelesen und keine Tests neu gestartet. Die bereits vorliegenden Test- und
Integrationsprotokolle belegen die vom Implementer ausgeführten Läufe. Der gestempelte Vertragsbericht im geprüften
Commit führt `stand-cause-store` mit PERS-CT-29 (Teil), PERS-CT-18, ISO-01 und ISO-03. Dies ist ein Zwischenreview.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Vollständig berichteter Vertragsfall mit unvollständigem Orakel · Kotlin-Zeile über
120 Zeichen.

## Verdikt

**Merge-blockierend:** ja, bis die Vertragsorakel F-1 und F-2 ergänzt sind. Der direkte Basisträger zeigt im
statischen Abgleich keinen fachlichen Implementierungsfehler. Der laufende Aufbau der übrigen 061-Lieferpunkte kann
parallel weitergeführt werden. F-3 ist eine kleine Konventionskorrektur. Die vollständig aufgebaute Änderung wird
anschließend im vorgesehenen unabhängigen Review und durch den Verifier geprüft.

**Übergabe:** F-1 und F-2 wurden dem Implementer für den laufenden gemeinsamen Vertragsausbau gemeldet; F-3 ist im
selben Slice nachzuführen. Der Bericht ist ein Teilstufenbeleg am festen Entwicklungsstand und die endgültige
Nachweiszuordnung erfolgt bei der Closure anhand der vollständigen integrierten Änderung.
