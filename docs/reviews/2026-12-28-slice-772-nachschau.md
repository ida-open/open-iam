# Review-Report: slice-772 — 2026-12-28

**Review-Art:** Nachschau

**Gegenstand:** slice-772, `2e122693c..b6bb4df00`

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-28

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

- slice-772 §1 bis §6, Planreview zu slice-772, `AGENTS.md` §3, `ARC-008`, `ARC-009`, `ARC-034`, `ARC-103`.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c).
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 2 bis 4,
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) Nr. 1 und 2,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 1 und 2 und
  [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) Nr. 1 b).
- Vorbefunde aus slice-771, slice-775, slice-290, slice-807, slice-808 und slice-809 zu Herkunft, Vertragsdeckung,
  Prüfgegenstand und Zeitpunkten.

Nach dem Korrekturcommit enthält `e06331f2a` ausschließlich die Stempel der Integration.

Die [Erstprüfung](2026-12-28-slice-772.md) legt Kontext und Suchbegriffe fest.
Die Nachschau umfasst ihre fünf Befunde am Korrekturdiff. Der Plan grenzt U9 jetzt auch in der Tabelle auf das
Fristargument des Treibers ein.

## Findings

| ID | Ergebnis | Beleg |
|---|---|---|
| F-1 | behoben | `ModuleUseContract.kt` · `immediate` und `ModuleUseIntegrationTest.kt` · `Duration.ofMillis(500)` |
| F-2 | behoben | `ModuleUseIntegrationTest.kt` · `assertFalse(released.await(300, TimeUnit.MILLISECONDS))` |
| F-3 | behoben | `ModuleUseContract.kt` · `!excluded(OTHER)` und `ModuleUseIntegrationTest.kt` · `assertFalse(excluded(SECOND))` |
| F-4 | behoben | slice-772 §3 U9 · „Sitzungsdouble liefert sofort“ und `ModuleUseIntegrationTest.kt` · `assertEquals(listOf(5), checks)` |
| F-5 | behoben | `PostgresModuleUseStore.kt` · `val names = tables.mapTo` und `ModuleUseContract.kt` · `oracle(partialReleased)` |

## Negativbefunde

**F-1.** Während die Ausschlusstransaktion offen ist, meldet der Hintergrundfaden unmittelbar vor `bind` seine
Ankunft. Das Testkit beobachtet das Ende des Versuchs über die Uhr des Aufbaus. Das Double und der Vertrag nutzen
dieselbe steuerbare Uhr. Der echte Adapter verwendet die Wanduhr. Ein Bindungsversuch, der nach dem Wartefenster
noch läuft, verletzt den Vertrag. Das gilt sowohl mit einem Namen als auch mit einer vorab erwerbbaren Teilsperre.
Der PostgreSQL-Fall U8 begrenzt zusätzlich den Aufruf an der beobachteten Sitzung. Die Grenze dieser Probe ist
das jeweilige Beobachtungsfenster einschließlich der Zeit zum Öffnen der Bindung.

**F-2.** U10 holt die positive Antwort der physischen Sitzung vor dem Start des Schließens ein. Im noch offenen
Aufruf der Bestätigung prüft der Fall sowohl die ausbleibende Rückkehr von `close` als auch die offene Sitzung.
Nach der Bestätigung muss die Freigabe zurückkehren. Die Arbeit verhindert den Ausschluss bis zum Commit.
Das Startsignal belegt den Eintritt des anderen Fadens vor dem Aufruf. Der Gegenbeleg einer vorzeitigen Rückkehr
nutzt ein Beobachtungsfenster von 300 ms.

**F-3.** U1 b prüft in beiden Räumen je Commit und Rollback. Nach `protect` ist die Bindung geschlossen.
Allein die Arbeit hält beide Namen. Das Werkzeug ruft den Ausschluss getrennt für jeden Namen auf. Vor dem
Transaktionsende muss er jeweils scheitern, danach jeweils gelingen. U2 verwendet einen zweiten Namen, der nach
dem ersten sortiert. Im Vertrag sortiert der zusätzliche Name vor dem Namen des Aufbaus am PostgreSQL-Adapter.
Damit trifft der Verlust eines der beiden Schlüssel eine eigene Assertion.

**F-4 und F-5.** Der U9-Aufbau liefert zuerst `false` und bei einem weiteren Aufruf `true`. Die beobachtete
Liste enthält genau einmal die Fünf. Die geänderten Hauptquellen enthalten im Vergleich mit dem Hauptzweig
keine hinzugekommene Kotlin-Zeile über 120 Zeichen. `git diff --check` meldet keine Abweichung.

### Gegenproben

Gelesen wurden die vom Implementer übergebenen XML-Berichte der Wegwerfkopie aus dem vierten Gegenlauf und das
Protokoll des unveränderten Kontrolllaufs. Dieser meldet 602 erfolgreiche Vertragsfälle und beide Integrationseinheiten
des Persistenzadapters grün. Die Nachschau hat die Gegenläufe anhand der Fehlerstellen geprüft.

| Änderung im Gegenlauf | Roter Fall |
|---|---|
| Die Bindung wartet auf die Freigabe durch das Werkzeug. | `PERS-CT-30` meldet Warten auf den Ausschluss des ersten Namens. U8 überschreitet 500 ms. |
| Freigabe und Bestätigung können gleichzeitig laufen. | U10 meldet die vorzeitige Rückkehr von `close` innerhalb der Bestätigung. |
| Nur der erste Name erhält die Transaktionssperre. | U2, Variante 0 · Der Ausschluss gelingt vor Ende der Arbeit. |
| Nur der erste Name erhält beim jeweiligen Aufruf von `protect` eine Sperre. | `PERS-CT-30` · Ub1 bis Ub4 verfehlen den Schutz in Installation und Mandant je bei Commit und Rollback. |
| Die Treiberbestätigung hat das Argument null Sekunden. | U9 beobachtet `[0]` statt `[5]`. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind geschlossen.

**Übergabe:** Verifier zur gesonderten Prüfung der Lieferpunkte und Belege. Die Klassen des Erstberichts gehen
in die Closure.
