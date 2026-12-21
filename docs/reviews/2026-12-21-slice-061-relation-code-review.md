# Review-Report: slice-061 — Relations- und typgebundene Träger

**Review-Art:** Code, Teilstand.

**Gegenstand:** `8e3acadc7..cfeec6557`, ausschließlich die committeten Quellen und die vorliegenden Laufbelege.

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

- Plan slice-061 §2–3, Abgrenzung zu slice-566; SPEC-402 Nr. 7, SPEC-441 Nr. 4 und 9,
  SPEC-340 Nr. 1, SPEC-401 Nr. 1–3, SPEC-440 Nr. 2 und 5, SPEC-341 Nr. 1 c).
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- AGENTS.md §3, Harness-Konventionen, Baseline v7.0.0 Modul 8/10. Frühere 061-Teilreviews und der zugeschnittene
  Auftrag.
- R6-Log `/tmp/061-relation-typed-build-r6.log`. Formprüfungsdelta ist eigener unabhängiger Reviewgegenstand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | MEDIUM | Die normalen Herkunftsorakel unterscheiden mehrere neue Schreibtransaktionen anhand ihrer Standmengen noch nicht. Der Ruheeintragsfall verwendet für RENEW und REMOVE eine schon in der Ersatzmenge enthaltene Ursache, der zweite CREATE_RELATION-Aufruf verwendet dieselbe Menge, DELETE_RELATION mit NO_EFFECT beobachtet nur den Fachausgang, der direkte Objektport-Fall derselben Relationsanlage beobachtet allein den sonstigen Fachstand. Auch der neue Legacy-PG-Fall erwartet bei der Entfernung die schon gespeicherte Menge und prüft am typverschiedenen Nachbarobjekt eine Position statt einer Kantenmenge. | SPEC-402 Nr. 7 b)(2), c) und g), SPEC-441 Nr. 4 g)(3), SPEC-340 Nr. 1; Reviewer-Skill „Tragende Stelle ohne Fall“ | `DormancyTest.kt` · `val second = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())` (188–208); `ObjectProcessRelationCommandsTest.kt` · `assertEquals(expected, state.standCauses[tenant to stand])` (323–333), `CommandResult(CommandResult.Outcome.NO_EFFECT)` (433); `ObjectMutationCommandRightsTest.kt` · `eine bestehende Relation anzulegen prüft nicht` (856); `ObjektUndRelationsspeicherIntegrationTest.kt` · `Kantenursache folgt der typisierten Quelle aus dem installierten Layout` (217–236) | ja — reguläre Testfälle mit unterscheidbaren normalen Transaktionsursachen und beobachteter kumulierter Standmenge | Tragende Stelle ohne Fall |
| R-2 | MEDIUM | Das Test-KDoc zur Vorbereitung behauptet für das Anwenden von NO_EFFECT „ohne Schreiben“. Das tatsächliche Anwenden vereinigt den Stand; die unveränderte Relation sowie das ausbleibende Ereignis und Fach-Audit bleiben die beobachteten Zusagen. | AGENTS.md §3.7, SPEC-402 Nr. 7 b) | `ObjectProcessRelationCommandsTest.kt` · `apply` ohne Schreiben zurück (478–479); `ObjectProcessRelationCommands.kt` · `relationWriter.unchanged` (115–116) | nein — KDoc gegen tatsächlichen Code | Kommentar sagt mehr als der Code |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| PG-RelationStore | Geprüft, ohne Produktbefund. Der Registry-Katalog bindet die Quellart; die historische Form verwendet den deklarierten Quellen-Fremdschlüssel am gebundenen Layoutinventar. Anlage und erfolgreiche Entfernung vereinigen in derselben Transaktion, fehlgeschlagene Versionsprüfung schreibt keinen Träger. |
| Memory-RelationStore und gemeinsamer PERS-CT29-Vertrag | Geprüft, ohne Produktbefund. Reguläre Anlage und Entfernung, unterschiedliche Ursachen, echte gespeicherte Relation und Version, verworfene Löschung und Transaktionsrücklauf werden an beiden Adaptern beobachtet. |
| Typgebundene Entfernung von Objektträgern | Geprüft, ohne Produktbefund. PG und Memory binden Positionen und Kanten an Typ und Objektkennung; Zuweisungsschlüssel an Identitäts- bzw. Rollenbezug. Gemeinsame Fälle unterscheiden gleichlautende Kennungen verschiedener Typen und getrennte Mandanten, prüfen veraltete Löschung und vollständige Tilgung. |
| Engine, MutationParticipant, Ruhestand-Schreiber | Produktbindung gesehen: Pflichtursachen gehen über die wirklichen Relationsschreibungen und die ruhende Beziehung. Die gewählte normale NO_EFFECT-Anwendung vereinigt, Vorbereitung bleibt lesend. Prozessursachen bleiben vollständig; weitere Auswertung des Prozessschritts ist slice-566. R-1/R-2 betreffen die genannten Orakel und KDoc. |
| Provisioning- und Kompositionsbindung | Geprüft, ohne Befund im Diff. Die Anlagen und Entfernungen der Kontobeziehung erhalten Auftragsursachen. Bestehende Kontobeziehung führt über den produktiv gebundenen Standport. Beide Kompositionen binden den eigenen Speicher. |
| Normabgleich | Suchausdrücke `SPEC-402`, `SPEC-441`, `DormantRelationWriter`, `MutationParticipant`, `NO_EFFECT`, `StandCauseStore`. Gelesen wurden insbesondere SPEC-402 Nr. 7 a)–d), g)–j), SPEC-441 Nr. 4 b)–g), SPEC-340 Nr. 1 und SPEC-341 Nr. 1 c). Keine neue widersprechende technische Festlegung im geprüften Teilstand. |
| Hard Rules, Diff und Laufbelege | Keine Inline-Suppression, bewusst gelockerte Regel oder manuell behauptete Testergebnisse im geprüften Relationsdiff. R6 berichtet reguläre Unit- und Vertragsprüfung sowie PostgreSQL-Integration PASS. Die Formsollabweichungen stehen offen zur gesonderten Nachschau. Der Review hat keinen Lauf selbst ausgeführt. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Kommentar sagt mehr als der Code

## Verdikt

**Merge-blockierend:** ja, bis die beiden Befunde im normalen fachlichen Prüfweg geklärt sind. Der Produktdiff zeigt
bei den
geprüften Relations- und typgebundenen Löschpfaden keine konkrete fehlerhafte Fachwirkung. Die Korrekturen der regulären
Herkunftsorakel und der Beschreibung sind im selben Slice vorgesehen. Die endgültige DoD-Verifikation und die regulären
E2E-Läufe bleiben Aufgabe der anschließenden Rollen. Der laufende Bau der Objektanlage und Zuweisung kann fortgesetzt
werden.
