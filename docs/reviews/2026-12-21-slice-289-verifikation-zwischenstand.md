# Review-Report: slice-289 — Verifikations-Zwischenbeurteilung 2026-12-21

**Review-Art:** Verifikation, unabhängiger Preflight gegen DoD, Spec und Plan (Modul 11).

**Gegenstand:** `slice-289`, committeter Normstand `31f969938`, bisherige Testgrundlage `b63750911`.
Ergänzende Laufberichte aus der seitherigen uncommitteten Implementierung sind eigens gekennzeichnet.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md` ·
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

- `slice-289` §§1–7, DoD/Abnahmeweg einschließlich beider freigegebener Spec-Präzisierungen und
  des Einrichtungswegs für alte Entwicklungsdaten. Abgrenzung externer Activities bei slice-297.
- SPEC-005, SPEC-041 i), SPEC-440 Nr. 6, SPEC-441 Nr. 3, SPEC-457 Nr. 3, SPEC-462, SPEC-463, SPEC-486 Nr. 1.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- AGENTS.md §§3–6, Harness-Konventionen §Kritikalität von DoD-Punkten,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- Unabhängige Plan-/Specreviews der Aktivierungs- und Sequenzpräzisierungen, Produktreview F-1 bis F-4
  (`3a38f85a1`) und Testträger-Ergänzungsreview F-5 bis F-9 (`b63750911`).
- Preflight vom 21.12. mit ausführbarer Kausalmatrix und Architect-Bewertung vom selben Tag. Beide liegen
  als Arbeitsberichte für diesen Lauf vor (`2026-12-21-slice-289-verifier-preflight.md`,
  `2026-12-21-slice-289-architect-abnahmeweg.md`). Der Architect bestätigt die nachstehenden Abgrenzungen.

---

## Findings

Die folgenden Punkte betreffen den belegten Zwischenstand und den noch fehlenden vollständigen Nachweisweg.
Die Kategorien folgen den vor dem Start freigegebenen Kriterien der Harness-Konventionen. Ein offener
Nachweisweg ist kein Nachweis eines Produktfehlers. Ein regulärer positiver oder abgewiesener Test bestätigt
sein Orakel. Der kausale Rotbeleg aus Modul 11 muss den behaupteten Fehlergrund zeigen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | §V-1 | SPEC-005, SPEC-440 | Lieferpunkte 1–3 | offen | Fehlender Kausalbeleg |
| V-2 | HIGH | §V-2 | SPEC-005, SPEC-441 | Lieferpunkt 3 | offen | Fehlender Kausalbeleg |
| V-3 | HIGH | §V-3 | SPEC-005, SPEC-463 | Lieferpunkte 2–3 | offen | Fehlender Kausalbeleg |
| V-4 | MEDIUM | §V-4 | SPEC-440, SPEC-005 | Lieferpunkt 3 | ja | Fehlender Kausalbeleg |

### V-1 — Geschützte Gültigkeits- und Entscheidungsbedingungen

Die Freigabe und eindeutige Paket-/Mandantenbindung, die nicht zulässige frühere Prozesswirkung und das
Verbot weiterer fachlicher Wirkungen nach wirksamer Abbruchentscheidung benötigen jeweils einen trennenden
Kausalnachweis. Ihre Verletzung kann zu fachlich unzulässigen Zuständen oder zur Überschreitung eines
vertrauensgebundenen Geltungsraums führen. Die zugehörigen regulären Fehler- und Schutzreaktionsfälle
sind auszuführen. Ein zu restriktiv verweigerter legitimer Start bzw. positiver Metadatenabruf belegt
seine eigene positive Grenzbehauptung. Die vollständige Kausalprüfung der geschützten Ablehnungs- und
Wirkungsbedingungen ist bislang nicht unabhängig bestätigt. Eine Änderung der Schutzprüfungen war
kein Bestandteil dieses Preflights.

### V-2 — Besondere Sperrwirkung und Commitordnung

Die vorhandenen Träger beobachten Sperrports und den zeitlich überlappenden gewöhnlichen PG-Vorgang. Der
Reviewbefund F-6 verlangt einen konkreten beobachteten Eintritt in die Paketsperre. Der bisherige
Timeout vor dem Aktivierungscommit kann auch durch eine vorgelagerte zulässige Sperre erklärt werden. Die
spezifische kausale Wirkung der gemeinsamen Katalogeintragssperre gegen SPEC-005 Nr. 4 b) ist damit
noch unbestätigt. F-1 und F-6 bleiben bis zur tatsächlichen unabhängigen Nachschau fällig. Die Zusage ist
korrektheitskritisch, weil die festgeschriebene Prozesswirkung an der atomaren Aktivierung hängt.

### V-3 — Rücklauf, Bestandswahrung und Restore

Die tatsächliche Abweisung des normalen Auditvorgangs und der PostgreSQL-Zustandsvergleich sind reguläre
Fehler- und Persistenzbelege. Der frühe Test `b63750911` unterschied bezüglich des kontinuierlichen
Wirkbeginns keine tatsächlich veränderte Definition. Die neu gemeldete uncommittete Korrektur F-5
beobachtet eine zulässige Änderung mit neuen Wirkbeginndaten und prüft das vollständige Tabellenbild beim
Rücklauf. Ein ausgeführter kausaler Rotbeleg für die atomare Rücknahme ist weiterhin nicht verfügbar.

Beim Upgrade prüfen die vier vorhandenen Integrationsfälle reale Bestands- und Schemazustände einschließlich
Stopp bei fehlendem belegbaren Wirkbeginn und vorhandenen Zieltabellen. Ein sicherer kausaler Beleg für die
positive Einrichtung kann die tatsächlich erwartete neue abgeleitete Tabellenform an einem älteren Stand
beobachten. Er bestätigt für sich die Existenz der Einrichtungsfunktion. Für das tatsächliche Bewahren der
Altbestandszeilen und das Unterlassen jeder Änderung beim Stopp ist noch keine vollständig qualifizierte
Kausalform bekannt. Der Restorefall in einer getrennten Datenhaltung ist als regulärer Fortsetzungsbeleg
vorhanden und muss ausgeführt werden. Der kausale Nachweis der Bestands-/Restoreinvarianz bleibt offen.
Diese Zusagen sind wegen möglicher Datenverfälschung und Verlust früherer fachlicher Zustände
korrektheitskritisch.

### V-4 — Herkunft und Auditdarstellung bei mehreren Abbruchfestlegungen

F-7 verlangt die vollständige beobachtete Speicherung von Actor, Issuer, tatsächlicher Aktivierungszeit
und Urhebermenge, zusammen mit der späteren maßgeblichen Herkunft im Audit. Die ursprüngliche Fassung
beobachtet nur einen unvollständigen Ausschnitt. Die inzwischen gemeldeten erweiterten uncommitteten
Orakel sind unabhängig am finalen Stand zu prüfen. Actor und Zeit sind Herkunftsangaben; die genaue
Abbruchzuordnung hängt an den Sequenzmetadaten. Eine nachweislich fehlerhafte technische Darstellung
rein neutraler Herkunftsdaten in einem gewöhnlichen fiktiven Testvorgang wäre nur bei eigenständig
bestätigter vollständiger Unverändertheit der Auswahl, Freigabe, Wirkung, des Wirkbeginns und der
bestehenden Auditbindung als enger Beleg der Darstellung qualifizierbar. Der Architect hält eine
solche enge Prüfform für prinzipiell zulässig. Keine konkrete Ausführung und kein beobachteter roter
Lauf sind vorhanden. Diese offene Teilzusage betrifft insbesondere die Nachweisbarkeit fachlicher
Entscheidungen. Ihre vollständige Bestätigung am realen persistenten Audit bleibt fällig.

## Negativbefunde

### Einzeln verfügbare und ausführbare legitime Kausalwege

Die folgenden positiven, diagnostischen und Liveness-Zusagen verfügen über konkrete reguläre
Träger. Es besteht ein prüfbarer Unterschied zwischen ihrer erfolgreichen Ausführung und dem
Ausbleiben oder zu restriktiven Ablauf der regulären Funktion. Geschützte Entscheidungen bleiben
intakt. Die stärksten konkreten Vorzustandsbelege betreffen Reader, WorkResult und die normale
Sperrportbeobachtung. Kein eigener Rotlauf ist in diesem Preflight erfolgt.

- **Reader (L1/L2):** `edae4598f` besitzt dieselbe öffentliche Reader- und Formatfehler-API.
  Die reine Readeroperation weist eine später gültige Abbruchliste im Altstand regulär ab. Ein
  kompatibler read-only Annahme-/Diagnosevergleich mit `RulePackageReaderTest` beobachtet diesen
  Funktionsunterschied. Das neue Ergebnisfeld bestand im Altstand noch nicht; ein Compilefehler
  erbringt den geforderten Beleg nicht. Der tatsächliche Lauf ist offen.
- **Teilnehmer (L1):** `RulePackageCatalogTest` beobachtet die normale gültige Teilnehmerbindung,
  erlaubte historische Abbruch-ID, Zeitpunkt und Aufruf. Ein falsch unterbliebener legitimer Aufruf
  oder eine zu restriktiv behandelte zulässige Aktivierung ist ein beobachtbarer Funktionsfehler.
  Die öffentliche Modellkomposition ohne Prozesskern muss die Submit-/Activate-Unterscheidung tragen.
  Ein zusätzlicher derartiger Träger ist vom Implementer inzwischen gemeldet; er ist uncommittet.
- **Zeitgrenze und Kontinuität (L2):** `ProcessActivationTest` beobachtet den genau erlaubten Beginn,
  fortbestehenden Beginn, Unterbrechung und Wiedereinführung. Ein zu später legaler Beginn verhindert
  im neutralen Timer-/Evaluierungsfall erwartete legitime Starts und ist damit trennend prüfbar.
  Die direkte Beobachtung der Zeitangabe bei der regulären Katalogaktivierung trägt die Gleichheit
  von Clock-Wert und Teilnehmerwert. Die vier Kombinationen der beiden Adapterbindungen sind gegen
  §3 zu prüfen; der zusätzliche Träger ohne Messaging ist als uncommittete Korrektur gemeldet.
- **Einrichtung (L2):** Die neuen Tabellen, abgeleitete Form und anschließende zulässige Neuaktivierung
  des früheren Bestands sind konkret prüfbar. Die alte Tabellenform liefert einen read-only
  Vorzustand der positiven Schemaanforderung. Die reguläre erfolgreiche Einrichtung und fälschlich
  unterbleibende legitime Einrichtung sind unterscheidbar. Bestandswahrung ist gesondert V-3.
- **Sequenz und Ladefehler (L3):** Der gültige exakte reguläre Metadatenabruf und gewöhnliche
  Nichtverfügbarkeit mit der zugehörigen Fehler-/Retry-/Abschlussbuchung sind konkrete R2-Träger.
  Fehlende legitime Zuordnung oder normale fehlerhafte Diagnose bei weiterhin intaktem Schutz und
  ohne fachliche Wirkung lässt sich in diesen Fällen erkennen. Die zum Preflight noch laufende R2-
  Implementierung meldet positive Testergebnisse; die finale Quellen-/Orakelzuordnung ist fällig.
- **Gruppenarbeit (L3):** `3a38f85a1` und `b63750911` haben dieselben API-Portdateien. In der
  Vorgängerimplementierung ist die von F-3 beschriebene fehlerhafte `more`-Meldung nach der letzten
  normalen fälligen Gruppe vorhanden. Der committete `ProcessActivationTest` auf `b63750911`
  beobachtet das tatsächliche `WorkResult` mitsamt Zustand in einem neutralen Testprozess. Ein
  legitimer Kausalvergleich am echten Vorzustand ist verfügbar, sein Lauf bleibt ausstehend.
  Gewöhnliches Ausbleiben vorgesehener Nachbarfortsetzung, regulärer Wiederanlauf-/Gruppenarbeit
  oder erwarteter Zustellung prüft die jeweilige Liveness bei unveränderter Abbruch- und
  Schrittschutzprüfung. Die Vorgängergrenze zum persistenten Dispatcher aus 278 bleibt erhalten.
- **Sperrportbindung (L3):** Vergleich `6526f256c` zu `1dfa74e71` zeigt zusätzliche reguläre
  Beobachtung im vorhandenen `ProcessKernelTest` bei einem gewöhnlichen Lease-/Evaluierungsvorgang.
  Dieselbe Port-API erlaubt die enge Aufrufbeobachtung am realen Vorzustand, ohne eine konkurrierende
  Fehlersituation zu reproduzieren. Dieser Beleg der Aufrufbindung ist ausführbar. Das neue
  Ereignisreihenfolge-Orakel F-1 verwendet eine erweiterte Fixture; seine Anwendbarkeit am früheren
  Stand bedarf noch eigener Bestätigung. V-2 bleibt bezüglich der besonderen Sperrwirkung bestehen.
- **Normaler Rücklauf/Wiederanlauf (L3):** Die echten zulässigen Audit-/Ladefehler, der Beleg der
  regulären Fortsetzung sowie der Restorefall tragen Fehlerbuchung und legitime Wiederaufnahme.
  Eine falsche Diagnose trotz Rücklauf oder ausbleibende zulässige Fortsetzung ist in den bestehenden
  Trägern unterscheidbar. V-3 hält die gesondert noch nicht bestätigten Persistenzinvarianzen fest.

### Zuordnung des festen Stands und der Laufbelege

| Bereich | Ergebnis |
|---|---|
| Lieferpunkt 1 | Katalog-/Readerfälle belegt, zusätzliche Kompositionsprobe gemeldet. |
| Lieferpunkt 2 | Speicherwirkung und Einrichtung belegt, PG-/Broker-Ausführung fällig. |
| Lieferpunkt 3 | Speicher-Abbruch und Dispatcher belegt, Nachschau und PG-Ausführung fällig. |
| Norm | Beide unabhängigen Spec-Nachschauen liegen vor. Produktkorrekturen folgen der neuen Norm. |
| Abgrenzung | Externer laufender Activity-Fall bleibt bei slice-297. |

Beobachtete bisherige Berichte aus der Implementer-Umgebung:

- `iam-289-integriert-test.log`: BUILD SUCCESSFUL 2m42s; danach `3a38f85a1`.
- `iam-289-persistenz-integration.log`: 589 Vertragsfälle PASS, 0 FAIL, PostgreSQL-DDL und
  Integration 2 Einheiten PASS; Integrations-XML `ProzessaktivierungsUpgradeIntegrationTest` meldete
  4/4 ohne Fehler, Skip oder Error. Sachlicher Zwischenstandsbeleg zu `3a38f85a1`.
- `iam-289-review-pg-retry.log`: BUILD SUCCESSFUL 2m33s, anschließend `b63750911` mit tatsächlichen
  Stempeln. PG-/Broker-Testträger kompiliert. JUnit-Berichte auf diesem Arbeitsstand zeigten Reader
  17/17, Katalog 18/18, ProcessActivation 3/3, bisherige LoadRejection 7/7 jeweils auf JDK 21/25 ohne
  Fehler, Skip oder Error. Später erneuerte XML-Dateien können diesen Zwischenstand überschreiben.
- `iam-289-sequence-docs.log`: 3223 Dateien, null Befunde; Stand der freigegebenen Sequenz-Norm.
- **Uncommittete Arbeitskorrekturen auf Basis `31f969938`:** `iam-289-sequence-test.log` meldete
  BUILD FAILED (2m45s, Katalog-Testkompilation). `iam-289-sequence-test2.log` meldet BUILD SUCCESSFUL
  (2m48s). `iam-289-sequence-solid2.log`: ein PASS-Befund, null FAIL.
  `iam-289-review-final-docs.log`: 3224 Dateien, null Befunde. Der laufende `iam-289-review-final-gates.log`
  zeigte beim Lesen noch laufende Testaufgaben. Diese Belege haben keine abschließende Bindung an einen
  committeten Lieferstand. Es besteht keine Aussage über erfolgreiche Gesamtgates auf dem finalen Commit.

Diese Zwischenergebnisse wurden read-only anhand der vorhandenen Berichte und committeten Quellen gelesen.
Die Verifier-Rolle hat selbst keine Sensoren, Mutationen, E2Es oder anderen Tests gestartet.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlender Kausalbeleg.

## Verdikt

**Merge-blockierend:** ja, als Verifikations-Zwischenbeurteilung. Die konkret benannten V-1 bis V-4
bleiben Nachweisbedarf. Die bereits realisierten gewöhnlichen positiven Träger und verfügbaren engen
legitimen Kausalwege sind prüfbar. Einen vollständigen gleichwertigen Kausalbeleg für sämtliche
kritischen Teilzusagen bestätigen Architect und Verifier gegenwärtig nicht. Die regulären Erfolg-,
Fehler- und Zustandsbelege bleiben gültig für den jeweils benannten Prüfstand und die jeweilige Zusage.

Der gemeinsame Prüfumfang ist auf dem finalen committeten Stand zu bestätigen. Fällig sind dabei
abschließende DoD-/Spec-/ADR- und Tagprüfung samt `make spec-abdeckung`, tatsächliches `make gates`
und `make stempel-check`, finale Review-Nachschau nach Korrektur aller Befunde und ein eigenständiger
Verifier-Bericht. Die Matrix entsteht nach dem letzten Merge von main entsprechend
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Der E2E-Auslöser liegt
wegen der Änderungen an der Referenzanwendung vor. Beide existierenden Targets `make e2e-embedded`
und `make keycloak-e2e-embedded` gehören nach SPEC-542 Anm. 10 Nr. 7 und den akzeptierten Teststufen-
und Closure-Entscheidungen an die tatsächliche Closure, nacheinander auf dem Lieferstand. PG- und
Broker-Durchstich-Kompilation und laufende Gates eines Arbeitsstands sind keine Closure. Da die
DoD und der vollständige Abnahmeweg gegenwärtig nicht bestätigt sind, ist der E2E-Closure-Lauf
noch nicht fällig. Der spätere Closure-Bericht hält Exit und Commit je Target fest und dokumentiert
§6-Risikoausgang, Lerneintrag sowie Beobachtung gemäß Plan.

**Übergabe:** Implementer und Architect haben die konkreten Zwischenbefunde und die Trägerzuordnung.
Die offenen Nachweise bleiben bei slice-289. Der Planner kann anhand dieser Beurteilung die weitere
reguläre Prüf- und Umsetzungsarbeit steuern. Die unabhängige finale Verifikation folgt auf einem festen
kommitteten integrierbaren Stand. Keine DoD-Häkchen oder Lifecycle-Entscheidung durch diesen Lauf.
