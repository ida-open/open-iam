# slice-545 — Abnahmebeurteilung des zusätzlichen E2E-Berichts

Stand der tatsächlichen regulären Läufe `d2e778ef2`, ausschließlich lesende Prüfung am 21.12.
Die bestehende technische Stärkebeurteilung des tatsächlichen Produkts und ihre normativen Grenzen gelten fort.

## Tatsächlich beobachtetes Ergebnis

`make e2e-embedded`, `make keycloak-e2e-embedded` und alle drei zugehörigen E2E-Laufeinheiten
haben auf demselben sauberen Commit Exit 0; die 202 tatsächlichen Tests melden 0 Fail, Error oder Skip.
`iam-545-r2-e2e-report-final.log` meldet 61 Anforderungen, 49 ohne bestandenes kataloggebundenes
Szenario und 200 Testzeilen ohne Szenariozuordnung, zusammen 249 Befunde. Intern liefert das Skript
Error 1, während GNU Make Exit 2 meldet. Der Bericht ist erzeugt. Die Befunde sind ausschließlich
`fehlend` und `ohne-szenario`. Es gibt keinen Befund `fehler`, `nicht-bestanden`, `nicht-ausgefuehrt`,
`doppelt`, `zeile-fehlt` oder einer unzulässigen Ausnahmeklasse. Die tatsächlichen Laufresultate sind grün.

## Normativer Umfang des Reports

- SPEC-054, SPEC-088 (Slice-Closure-Zeile), SPEC-542 Anm. 10 Nr. 6 a) und b) fordern je Slice
  die gültigen Integrations-/Generatorstempel und bei geänderter Referenzanwendung Exit 0 aller
  vorhandenen E2E-Targets auf dem Lieferstand. Der Closure-Beleg nennt je Target Exit und Commit.
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) konkretisieren dies.
- `repo.mk` und `harness/README.md` weisen `make e2e-report` ausdrücklich als Berichts-Target und
  **kein Gate** aus. Ausschließlich `make e2e-report-selbsttest` gehört zum Gate-Lauf. Der Sensor
  beschreibt die Berichtserzeugung an einer Closure. Offene Zuordnungsbefunde führen laut Sensor
  zu Falllisten-/Trägerdokumentation der jeweiligen Closure.
- SPEC-283 Nr. 3 und 4 definiert die vollständige Funktionsmatrix je Komposition als Release-Nachweis
  aus [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). SPEC-088
  führt die Reportprüfung verbindlich in der Release-Stufe. Der vollständige Release-Report bleibt
  tatsächlich rot; keinerlei Ausgabe wird hier in PASS umgedeutet.
- Die DoD von `slice-545` §2 verlangt die Tags neuer/geänderter Fälle, die Matrix von `make spec-abdeckung`
  ohne Formbefund, `make gates`, gültige Stempel und Exit 0 je E2E-Target. Sie verlangt kein zusätzliches
  globales `make e2e-report` Exit 0. Die globalen Berichtsbefunde sind daher keine weitere fehlerhafte
  E2E-Ausführung und kein zusätzliches Repo-Gate zum aktuellen 545-Produktstand.

## Konkrete Tagpflicht des geänderten 545-Falls

Der gewöhnliche C-Fall in `ProzessStandwahlPostgresTest` ist in der aktuellen Fallliste mit SPEC-401
Nr. 4 i), a), b) und h) geführt. Sein KDoc und das neue tatsächliche Feldorakel beanspruchen zudem
explizit SPEC-441 Nr. 4 f) (wirklich geänderte Positionen und die gebundenen gespeicherten Feldbelege).
Diese Kennung fehlt als Tag. Ferner besitzt der geänderte E2E-Fall weder am Fall noch an der Klasse
eine als Tag geführte tatsächlich geprüfte LH-FA-Anforderung.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f) und 5
sowie `slice-545` §2 binden die Tags an den wirklich geprüften Fall und KDoc-Änderungen. Damit ist eine
konkrete verbleibende Form-/Zuordnungsarbeit im geänderten KDoc sachlich erkennbar: die tatsächlich
geprüfte SPEC-441-Festlegung und die zugehörigen tatsächlich geprüften LH-Teilzusagen, insbesondere
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) sowie nach der
inhaltlichen Abgrenzung des regulären fachlichen Vorgangs
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Der Prüfer muss den konkreten
Assertionsumfang und gegebenenfalls das passende Kriterium gegen den Wortlaut lesen. Der Tag
behauptet allein diese geprüfte Zusage.

Der reguläre C-Fall ist eine in R2 ausdrücklich freigegebene zusätzliche technische Produktbeobachtung.
Für ihn ist allein kein vollständiges konkretes Security- oder sonstiges Katalog-Szenario unabhängig
belegt. Die fehlende Szenario-Kennung war bereits im Bestand vorhanden. Insbesondere wäre ein Tag
`SEC-53` allein an diesem regulären positiven Fall keine zulässige Ersatzbehauptung für die ursprüngliche
besondere Abnahme. Eine Katalog-Kennung muss fachlich durch das tatsächlich definierte Szenario getragen
sein. Diese Prüfung verlangt keine frei erfundene Katalogzuordnung und keine Änderung einer Nachweisregel.

## Träger und Entscheidung

Die Ergebnisse von `wave-011-testabdeckung` §7 und `wave-015-restabdeckung` belegen bereits globale
E2E-Berichtsrotstände bei grünen tatsächlichen E2E-Einheiten. Beide abgeschlossenen Wellen dokumentieren
sie ausdrücklich als Stand der Release-Abnahme nach SPEC-283 Nr. 4. Die erste Welle ordnet die fehlenden
Szenarien den E2E-Slices der `wave-007-kompositionen` (z. B. slice-456, slice-458) und Kernträgern zu.
Der mittlerweile geschlossene slice-153 vermittelt seine verbleibenden Trägerpflichten im Plan.
Die offene Welle 007 und nachfolgende Release-Welle 008 tragen die vollständige Kompositions-/Release-
Abnahme; die konkrete Zuordnung und Vervollständigung der Szenarien bleibt dort zu erledigen. Diese
Zuordnung schließt nicht pauschal jeden individuellen der 249 Befunde bereits heute. Die offene
Berichts-Fallliste ist für die tatsächlichen Nachweisträger aufzubewahren und abzugleichen.

**Beurteilung:** Der zusätzliche globale `make e2e-report`-Zuordnungsbefund blockiert die aktuelle
545-Slice-Closure als solcher nicht. Die 202 grünen tatsächlichen E2E-Ergebnisse bleiben gültig.
Der klar belegbare Tagpunkt des im Slice geänderten C-KDoc fällt unter dessen bestehende Tagpflicht
und ist sachgerecht im Slice zu korrigieren; das ist eine unabhängige konkrete Doku-Nachweisarbeit.
Die globale vollständige Release-Matrix bleibt nach geltender Norm offen und blockiert die Release-
Abnahme, solange ihre Anforderungen nicht erfüllt sind. Die alte F-1-Fitness bleibt bis zur gesondert
angenommenen normativen Fitness-Präzisierung verbindlich. Keine neue Szenariozuordnung, kein Testlauf,
keine Repoänderung und keine Closure-Entscheidung durch den Verifier.
