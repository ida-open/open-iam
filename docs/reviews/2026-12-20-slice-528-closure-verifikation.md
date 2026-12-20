# Verifikation der Closure-Korrektur von slice-528 am 2026-12-20

**Rolle** Verifier (GPT-6). **Prüfstand** `65001f2bf..1e39a9aa5`. Die Prüfung erfolgte am isolierten Checkout. Sie
ergänzt die Verifikation vom 19. Dezember um den Abgleich der geänderten Durchstich-Fälle mit SPEC-401 Nr. 4 d) und
h), SPEC-462 Nr. 1 a), SPEC-441 Nr. 2 a) und dem Slice-Plan.

| Gegenstand | Bestätigung |
|---|---|
| `MutationRightsBackgroundPostgresTest` | Jede Instanz legt vor dem Branch ein Objekt an. Der Vergleich vor und nach dem Lauf prüft die beiden Anlagen, die Update-Audits und die beiden Instanzzustände. Beim Eigenvorteil bleibt der Name des Zielobjekts unverändert, das Update wird mit `OWN_ADVANTAGE_REJECTED` auditiert. |
| `ProzessStandwahlPostgresTest` | Gegenüber der separaten Ausführung von O prüft der Fall beide Objektversionen und Tokenreferenzen, den Zuwachs an Wirkungs-Audits, Outbox und Rechtezähler. Nur nach der Fremdänderung erscheint der Auswahl-Audit mit `OWN_ADVANTAGE_FALLBACK`. |
| `RecalculationPriorityPostgresTest` | Die Transaktion mit dem veralteten Abschlussmarker endet mit `CONFLICT`. Die nächste Transaktion prüft den unveränderten Markerbestand. |

**Laufbeleg.** `build/e2e/embedded/durchstichTest/lauf.tsv` nennt `1e39a9aa51cceb5b8a2462c0862d105da39605ef`,
`sauber ja`, `exit 0`. Die JUnit-Berichte enthalten 44 Suiten und 184 Testfälle, mit null Fehlern, Fehlschlägen oder
übersprungenen Fällen. Die zwei Objektbefehlsfälle dauerten 1,564 s und 1,686 s, die Fallback-Probe 4,157 s
(zusammen 7,407 s). Gesamtlauf laut Zeitmessung 387,01 s.

**Textbefunde.** Im KDoc von `ProzessStandwahlPostgresTest` heißt es, O lese den Klartext. Das Paket führt dort das
Literal `CLEAR`, das am Ziel von O dem quellgeführten Wert entspricht. In §3 führt der Plan das Entfernen von
`forced` als Mutation an, die in der Fallback-Probe Version 1 ergäbe. Hier ändert A zugleich `x_department`, daher
schreibt O auch ohne `forced` eine neue Version. Der passende Träger für die Versionspflicht bei sonst unverändertem
Objekt ist H7 in `ObjectProcessObjectCommandsTest`.

**Ergebnis.** Die vier zuvor roten Fälle sind grün. Die Assertions zu Fremd- und Eigenvorteil, Commit-Gleichheit und
zurückgerolltem Markerkonflikt tragen die fachlichen Zusagen weiterhin. Die zwei Textstellen sind vor der Closure zu
berichtigen. Die DoD verlangt die gemessenen Einzeldauern mit Stand in §3.
