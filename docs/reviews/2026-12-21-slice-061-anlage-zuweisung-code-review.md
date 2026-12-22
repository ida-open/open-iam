# Review-Report: slice-061, Anlage und Zuweisung — 2026-12-21

**Review-Art:** Code, Teilstand gegen Plan, geltende Festlegungen und Konventionen.

**Gegenstand:** `345700159..99dae004c`, auf festem Commit `99dae004c`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-21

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

- slice-061 §1 und §3, bestehender Plan und tatsächliche Zwischenfestlegungen. Der neue Update-Entwurf wartet auf
  seine Annahme.
- SPEC-402 Nr. 7 und 9, SPEC-441 Nr. 4 g) und Nr. 9, SPEC-309 Nr. 3 k), SPEC-341 Nr. 1 a), SPEC-253 Nr. 10 c).
  Suchbegriffe `StandCauseStore`, `ObjectStore.insert`, `causes`, `Zuweisungslage`, `PERS-CT-29`, `IdentityDirectory`,
  `NO_EFFECT` und `VERIFIED`. Gegenstand sind die schon normierten neuen Anlagen und normalen Zuweisungswirkungen.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md), insbesondere der fortgeltende
  Speicher-, Entscheidungs- und Auditbeleg von slice-545.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), ARC-004, AGENTS.md §3.
- Vorherige Teilreviews Einrichtung, Erasure und Relation; letzter tatsächlicher Lauf
  `/tmp/061-insert-assignment-r6.log`. Review ausschließlich anhand des festen Git-Stands und vorhandener Laufbelege.

## Findings

| ID | kategorie | quelle | pfad | befund | verifizierbar | klasse |
|---|---|---|---|---|---|---|
| A-1 | MEDIUM | SPEC-402 Nr. 7 g), SPEC-441 Nr. 4 g), Plan §3 | `Accounts.kt` `causes = (properties.keys + "\$id").associateWith { order.causes }`, `KontoTest.kt` „mit VERIFIED entsteht das Konto mit der Relation account_of, vorher nicht“ | Der echte Kontoanlage-Aufrufer übergibt die Auftragsursachen. Der zugehörige reguläre VERIFIED-Test beobachtet Version, Fachwerte, Relation und Paar, aber keinen einzigen Standträger. Eine fehlerhafte Weitergabe der gültigen Auftragsursachen wäre an diesen Beobachtungen allein unerkennbar. | nein, vorhandener Lauf sieht allein den Fachzustand | Tragende Stelle ohne Fall |
| A-2 | MEDIUM | SPEC-309 Nr. 3 k), SPEC-402 Nr. 7 b), Plan §3 | `AssignmentGateTest.kt` „regulaere Zuweisung und gleichwertige Wiederholung halten die Urheber gelesener Staende“, `ProzessHerkunftSpeicherTest.kt` „regulaere Speicherkomposition belegt die Position bis zur festgeschriebenen Rollenwirkung“ | Der neue Gleichwertfall beobachtet seine Standmenge im lokalen Fake mit einer vorgegebenen Transaktion. Der reguläre tatsächliche Speicherbeleg nach Commit zeigt die Standmenge bei APPLIED. Ein normaler NO_EFFECT-Fachaufruf mit gespeicherter kumulierter Standmenge und unverändertem Fachzustand ist noch nicht im gebundenen Speicher beobachtet. | nein, der gemeinsame Teilvertrag nennt den Zuweisungsschreiber noch offen | Tragende Stelle ohne Fall |
| A-3 | MEDIUM | SPEC-441 Nr. 4 g), SPEC-402 Nr. 7 b), PERS-CT-29 | `StandCauseStoreContract.kt` `private fun creation(subject: StandCauseStoreSubject)` | Der gemeinsame Vertragsfall beobachtet die gültige Anlage und die Erstträger im Commit. Die dort schon bestehenden Rücklauffälle für `unite` und die Relation beobachten keine Objektanlage, und die UnitOfWork-Objektfälle beobachten nur den Objektbestand. Ein nicht gemeinsam zurückgegangener Erstträger bei normalem abgebrochenem Anlagevorgang bliebe an diesen Orakeln unerkannt. | nein, der bestehende Fall liest die Erstträger im Erfolgsfall | Tragende Stelle ohne Fall |
| A-4 | MEDIUM | AGENTS.md §3.7 | `AssignmentGateTest.kt` `das apply ohne Schreiben liefert` in den KDocs zur wirkungslosen Zuweisung bzw. zum wirkungslosen Beenden | Die Kommentare sagen beim gültigen NO_EFFECT eine Anwendung ohne Schreiben zu. Die neue Anwendung vereinigt auch in diesem Fall die Standurheber. Der fachliche Zustand ohne neue Version oder Wirkung und die tatsächliche Standträgerfortschreibung sind unterschiedliche Aussagen. | nein, Kommentar gegen Code | Kommentar sagt mehr als der Code |

## Negativbefunde

| Bereich | Geprüft, ohne produktiven Befund |
|---|---|
| `blf-api`, reguläre Objektanlage | Die Pflichtsignatur trägt `StandCauses`. Beide PostgreSQL-Pfade prüfen die Schlüsselmengen vor Speicherzugriff, halten dieselbe Verbindung für Objekt, Historie, Erstträger und Versionsbindung. Der gemeinsame Anlagetest beobachtet zwei unterschiedliche reguläre Ursprünge während und nach Commit. Der Legacy-Adapter hat die gemeinsame tatsächliche JDBC-Bindung und einen Aufrufbeleg, der neue reine DML-Test hält die bisherige Katalog- und Eigentümergrenze einschließlich der neuen Tabelle. |
| `blf-engine` | Die Anlage nimmt den abschließenden tatsächlichen Schreibkontext, der auch an Ereignis und historische Versionsherkunft geht. Die bisherige Positions-, Wert-, Versions- und Nachweisbindung von slice-545 bleibt. Der neue Update-Vertrag befindet sich außerhalb des geprüften Bauabschnitts. |
| `blf-testing` Memory | Standträger der neuen Anlage und Fachobjekt gehören zur selben Memory-Überlagerung. Der historische Einrichtungsbestand benutzt weiterhin den gesonderten Testaufbau. Der gemeinsame Vertrag bleibt der tatsächlichen Adapterbindung zugeordnet und weist seinen Teilumfang aus. |
| `open-iam-identity` / `open-iam-access` | `IdentityDirectory.members` exponiert die vorhandene mandantengebundene Personenmitgliedschaft nach SPEC-341 Nr. 1 a). Die neue reguläre Zuweisung liest die tatsächlichen Kennungs- und Zuweisungsstände nach den Fachwerten unter vorhandener Serialisierung, vereinigt im selben Schreibkontext und hält die Standmenge auch bei gültigem NO_EFFECT. Die Vorbereitung bleibt lesend. Die bisherige Schutz- und Revisionsbindung sowie Fach-, Ereignis- und Auditwirkung sind im betrachteten Bauabschnitt statisch erhalten. Die späteren Fachschranken behalten ihre benannten Träger. |
| `open-iam-provisioning` | Die Anlage verwendet die wirklichen Auftragsursachen, der vorhandene Konto-, Paar- und VERIFIED-Zusammenhang ist erhalten. |
| `referenzanwendung` | Der konkrete reguläre Speicherbeleg liest zusätzlich die tatsächlich gespeicherte Zuweisungsmenge. Die ursprünglichen Positions-, Versions-, Entscheidungs- und Audit-Orakel bleiben. Das erwartete neutrale OPERATION der vorhandenen Rolle wird in der vollständigen Wirkung und Meldung berücksichtigt. Die konkrete Basiskomposition-Körperform wird gesondert nachgeprüft. |
| `harness`, Test- und Laufbelege | Die Sensorbeschreibungen spiegeln die neuen Tests, die tatsächlichen Stempel tragen den beobachteten Eingang. `make test` PASS beider JDKs, `make contract-test` 596 PASS / 0 FAIL, PostgreSQL-Integration zwei Einheiten PASS. Die Formprüfung meldet eine erwartete Abweichung zur gesonderten Nachschau. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Kommentar sagt mehr als der Code

## Verdikt

**Merge-blockierend:** ja, bis die konkreten regulären Beleg- und Kommentar-Befunde geschlossen sind. Keine konkrete
fehlerhafte Produktwirkung im betrachteten bereits normierten Anlage-/Zuweisungspfad festgestellt. Update und die
zugehörige noch ausstehende Festlegung bleiben Gegenstand der späteren Gesamtlieferung. Kein eigener Testlauf,
keine Produktänderung. Der Implementer erhält die vier Befunde. Die anschließende gezielte Nachschau prüft die
Korrekturen am tatsächlich gebauten festen Stand.
