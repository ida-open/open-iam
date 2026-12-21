# Review-Report: slice-289 — Ergänzung — 2026-12-21

**Review-Art:** Code-Review der zusätzlich gelieferten regulären Testträger und Plan-/Sensorbindung.

**Gegenstand:** `3a38f85a1..b6375091156830850ca802e63780263fb41bb7e7`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- [Produktreview auf `3a38f85a1`](2026-12-21-slice-289-code-review.md) und `slice-289` §3, Einrichtungsweg R5.
- SPEC-005 Nr. 4 und 6, SPEC-440 Nr. 6 g), SPEC-441 Nr. 3, SPEC-462 Nr. 6, SPEC-486 Nr. 1.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, Reviewer-Skill, Sensorbeschreibung für den Durchstich und für `make test`.
- Die laufende Nachbesserung der Produktbefunde F-1 bis F-4 ist Gegenstand der noch ausstehenden gezielten Nachschau.
  Beide Reviews lesen committete Stände. Diese Ergänzung prüft die bis zum genannten Commit erstmals gelieferten
  Testträger auf ihre Aussagen und deren Bindung an den regulären Produktionspfad.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-5 | MEDIUM | Die Audit-Rücklaufprobe verwendet im alten und im aktivierten Stand dieselben Definitionskennungen. Ein erfolgreicher kontinuierlicher Übergang ändert deren Wirkbeginnzeilen ohnehin nicht; der beobachtete Tabellenvergleich trägt deshalb die zugesagte Rücknahme einer Wirkbeginnänderung nicht. | `slice-289` §3, SPEC-005 Nr. 6, Reviewer-Skill „Tragende Stelle ohne Fall“ | `ProzessAktivierungDurchstichTest.kt` · `scene.submit("2", listOf("a", "b"), listOf("a"))`, `assertEquals(previous, scene.snapshot())` | ja, reguläre Aktivierung mit tatsächlicher Wirkbeginnänderung und beobachtetem Tabellenbild | Tragende Stelle ohne trennende Gegenprobe |
| F-6 | MEDIUM | Das Signal `entering` wird vor dem Aufruf der Aktivierung gesetzt. Der anschließende Timeout beobachtet den Eintritt in die gemeinsame Datenbanksperre deshalb nicht; die vorhandene vorgelagerte Rechtesperre kann ebenfalls die getestete Commitordnung bewirken. Die Zuordnung zur konkreten Katalogeintragssperre benötigt einen eigenständigen Beleg des regulären Lock-Aufrufs. | SPEC-005 Nr. 4 b), SPEC-441 Nr. 3, Reviewer-Skill „Tragende Stelle ohne Fall“ | `ProzessAktivierungDurchstichTest.kt` · `entering.countDown()`, `activation.get(250, TimeUnit.MILLISECONDS)`; KDoc des Falls | ja, Beobachtung der real angeforderten Sperre im unveränderten regulären Geschäftsvorgang | Tragende Stelle ohne trennende Gegenprobe |
| F-7 | MEDIUM | Der PostgreSQL-Actorvergleich liest nur die Principal-ID; die getrennt gespeicherten Actor-Angaben, der Zeitpunkt und die Urhebermenge der Abbruchmarke werden gegen den tatsächlichen Aktivierungsvorgang nicht vollständig beobachtet. Der Katalogfall belegt diese Übergabewerte am Teilnehmerport. | `slice-289` §3, SPEC-005 Nr. 4 a) und c), SPEC-440 Nr. 6 g) | `ProzessAktivierungDurchstichTest.kt` · `fun abortAudits()`, `scene.abortAudits().toSet()` | ja, reguläre Mehrfachfestlegung mit Beobachtung des persistierten Markers und des vollständigen späteren Audit-Actors | Tragende Stelle ohne trennende Gegenprobe |
| F-8 | MEDIUM | Die PostgreSQL-Fälle beenden die markierten Altinstanzen über Gruppenarbeit, Adapter-Advance, bereits übernommenen Schritt oder Ereignis. Ein fälliger Timer einer markierten Altinstanz vor Gruppenarbeit fehlt als Beobachtung des besonderen Claim-/Timer-Pfads. | `slice-289` §3, SPEC-005 Nr. 4 c), Reviewer-Skill „Tragende Stelle ohne Fall“ | `ProzessAktivierungDurchstichTest.kt` · `scene.drain(BackgroundWork.PROCESS_ABORT)` im Mehrfachfestlegungsfall, anschließende Timerverarbeitung allein der fortgesetzten Nachbarn | ja, regulärer Timerablauf einer bereits markierten wartenden Instanz | Tragende Stelle ohne Fall |
| F-9 | MEDIUM | Der Mehrfachfestlegungsfall aktiviert nach der ersten Festlegung einen Stand mit einer weiteren Festlegung. Bevor die markierten Instanzen abgearbeitet werden, folgt kein regulär aktivierter Stand ohne Abbruchangabe; die Zusage der fortbestehenden älteren Festlegung wird in diesem Fall daher nicht durch einen solchen Übergang beobachtet. | `slice-289` §3, SPEC-005 Nr. 4 a), Reviewer-Skill „Tragende Stelle ohne Fall“ | `ProzessAktivierungDurchstichTest.kt` · `scene.activate("3", listOf("b"), listOf("a"), actor = "admin-zweite")`, anschließendes `scene.drain(BackgroundWork.PROCESS_ABORT)` | ja, reguläre Folgeaktivierung ohne neue Abbruchangabe und beobachteter älterer Abbruch | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Regulärer PostgreSQL-Weg | `Scene.submit` und `activate` verwenden den produktiv gebundenen Regelport mit Freigaben; `Scene.start` verwendet reguläre Objektanlage und Starter. Der Commit-Wrapper beobachtet eine schreibende Prozessinstanztransaktion, ohne ihre Wirkung zu ändern. Status und Regelergebnisse vor und nach Aktivierung werden getrennt gelesen. Zur Zuordnung des Sperrbelegs siehe F-6. |
| Audit und Rücklauf | Die Audit-Rücklaufprobe nutzt einen kontrollierten Schreibfehler im eigens aufgebauten Testbestand und vergleicht zuvor beobachtete Katalog-, Abbruch-, Instanz- und Auditzustände nach dem gescheiterten Geschäftsvorgang. Danach wird der normale Aktivierungsvorgang abgeschlossen. F-5 betrifft die gesondert zugesagte Wirkbeginnänderung. |
| Restore und einmalige Altbestandseinrichtung | Die Datenbankkopie des ruhenden regulären Zustands wird vor der Aktivierung erstellt. Nach der Kopie wird die gebundene Instanz im alten Datenbild fortgesetzt und erst bei erneuter Aktivierung abgebrochen. Der Altbestandseinrichtungsfall verwendet regulär aktivierte Altstände und eine wartende Instanz, den externen Installer mit tatsächlicher Schemaableitung sowie die neue reguläre Paketfreigabe. |
| Adapter und Wiederanlauf | Die reguläre Komposition verwendet einen beobachtenden Prozess-Adapter. Der Fall beobachtet ruhende Instanzen im gesperrten Mandanten, dauerhaftes CANCEL vor dem Neuaufbau der Komposition sowie dessen einmalige Auslieferung danach. |
| Ereignis und Broker | Der PostgreSQL-Ereignisfall verwendet normale Objektanlage unter gemeinsamer Korrelation; nach regulärer Abbruchfestlegung beobachtet er den unmittelbaren Status- und Auditwechsel beim nächsten Ereignis. Die Brokerprobe nutzt regulär erzeugte Outbox-Zeilen, reguläre Freigabe und den gebundenen Intake mit beiden Prozessadapterbindungen. Sie unterscheidet den erwarteten Start am Wirkbeginn und den ausbleibenden Start bei früherer Ereigniszeit. |
| Plan und Sensoren | Der Plan nennt den neuen Durchstichträger. Die geänderten Testfälle und der zugehörige Sensor sind gemeinsam eingebracht. Die Ergänzung ist gegen die konkrete Bindung gelesen; der Testlauf und die DoD-Verifikation stehen separat an. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne trennende Gegenprobe · Tragende Stelle ohne Fall.

## Verdikt

**Merge-blockierend:** ja, die zusätzlichen Testträger benötigen die benannten Orakelerweiterungen. Die Produktbefunde
F-1 bis F-4 sind der gesonderten gezielten Nachschau vorbehalten. Dieser Lauf hat keine Tests ausgeführt
und keine Produktionsdateien geändert. Die unabhängige Verifikation des vollständig gebauten Stands steht aus.
