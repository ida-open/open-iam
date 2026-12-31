# Review-Report: slice-816, Nachschau zum Code — 2026-12-30

**Review-Art:** Gezielte Code-Nachschau zu F-1 bis F-6 des unabhängigen Code-Reviews

**Gegenstand:** slice-816 auf der Basis `631cce261` von main. Der Umfang des ersten Code-Reviews
ergibt sich aus `docs/plan/adr/belege/0241/versuchsstand.tsv` und den drei zusätzlich übergebenen
Berichtsdateien. In der eigenen Archivkopie betreffen die Korrekturen `EmbeddedResultCheckTest.kt`,
`embedded.py`, `startprobe.py`, `tools/repo/durchstich.sh`, den Sensorindex und die Sensoren zu
`make test` und `make e2e-embedded`. Dazu kommen die aktualisierte Abdeckungsmatrix und die
Stempel der Referenzanwendung. Prüfstand und Pfadliste sind in der Übergabe zur Nachschau festgehalten.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Erstbericht zum Code, slice-816 §§1–3 und §6,
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040,
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md), Entwurf
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 1 bis 4, SPEC-542 Anm. 10 Nr. 1
  und 6 b), AGENTS.md §§3–6.
- Die Korrekturen betreffen dieselben Festlegungen wie im Erstbericht. Der Suchumfang des
  Erstberichts zu `e2e-embedded`, `durchstichTest`, `Laufnachweis` und `Target-Paar` gilt fort.
- Vergleich der beiden Archive, der Einzelmutationen und der vorgelegten JUnit-Ergebnisse sowie
  der Skripte und Protokolle der Budget-, Ressourcen- und Gruppenproben. Kein eigener Gradle-,
  Docker-, Python- oder E2E-Lauf.

## Nachschau

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen | Bei geteilter Klasse nennt die einzige XML-Suite alle drei Fälle unter A. Ereignisse und XML stimmen überein. Nach Ausbau der Klassensperre bleibt die erwartete Ausnahme auf JDK 21 und 25 aus. |
| F-2 | geschlossen | Die zusätzliche Methode c steht im Soll, in der Auswahl und im Methodenprotokoll, ohne registrierte Instanz. Der Gegenfall ergänzt eine vollständige Kette für c/1 und die passende XML-Zeile ohne zugehörige Methode. Jede der beiden Mutationen trifft auf beiden JDKs genau den zugehörigen Fall. Der Test der leeren Gruppe prüft zusätzlich die Meldung vor dem Vergleich der Laufzeiten, auch diese Einzelmutation ist auf beiden JDKs rot. |
| F-3 | geschlossen | Vor der Einrichtung prüft die Shell den lebenden Prozess und die Buchung mit PID, Startzeit, Bootkennung, übernommenen Gesamtlimits und Art. Die ungültigen Buchungen einschließlich `{}`, anderer PID, wiederverwendeter PID, anderem Boot, kleinerem Profil und falscher Art führen nur zu lesenden Restprüfungen. Auch falscher Pfad, schon eingelöste und fehlende Buchung scheitern vor dem Aufbau. |
| F-4 | geschlossen | `test_profile_binding` ruft `book` mit einem passenden Profil und Abweichungen bei RAM, CPU, Bootkennung, Einzelgrenzen, Quellbaum und Sauberkeit auf. Der Test kontrolliert zusätzlich die tatsächlich gebuchten Limits. Entfernung des Profilvergleichs und Entfernung der Sauberkeitsprüfung führen getrennt zum Fehler. |
| F-5 | geschlossen | Zwei Prozesse konkurrieren unter der echten Startsperre um einen Platz. Ein weiterer Dateideskriptor kontrolliert bei der Kapazitätsabfrage die Sperre. Die Prozesse warten vor und nach der Buchung mit Frist an derselben Barriere. Die Probe verlangt genau eine Buchung und genau einen wartenden Aufruf. Ohne Sperre gelingt der zweite Sperrversuch entgegen der Erwartung. |
| F-6 | geschlossen | `test_shared_resources` prüft die aktiven Dienste über `inspect_services`. Nach dem getrennten Normalfall teilt jede Gegenprobe nur das schreibbare Volume, das Netz oder den Port. Jede Einzelmutation der Erfassung macht genau den betreffenden Teilfall rot. |

## Findings

Keine offenen Findings zu F-1 bis F-6 und keine neuen Befunde an den Korrekturen.

## Grenzen der Belege

Die Ausgangsdatei der vier Kotlin-Mutationen entspricht dem Archivstand. Die acht XML-Berichte
weisen jeweils einen Fehler im zugehörigen Test aus. Die Skripte der Gruppenprobe für Start und
Nachweis sowie Runner und Startprobe des Budgetversuchs stimmen mit dem Archiv überein.
Die Gruppenprobe simuliert Docker und Gradle. Die Shell prüft das vom Runner erzeugte
Buchungsformat und vertraut auf die vom Runner übergebenen Gesamtlimits. Die Probe trifft
keine Aussage über eine gemeinsame Manipulation von Umgebung und Buchungsdateien.

Bei entfallenem Profilvergleich weist bereits der erste Teilfall die falsche Gruppenwahl für
abweichenden RAM nach. Spätere Teilfälle dieses mutierten Laufs stoßen auf den danach belegten
Platz. Sie zählen hier nicht als weitere unabhängige rote Nachweise. Der unveränderte Test
durchläuft die Profilvarianten einzeln und gibt jede erfolgreiche Buchung zurück.

Der vorgelegte grüne Lauf von `make -k test spec-abdeckung gates stempel-check` gilt dem
korrigierten Inhaltsstand. Der Nachfolgestand ändert allein die Matrix und die drei Stempeldateien.
Der reale Vergleich mit der ergänzten Buchungsprüfung, die Agentmessung und die Pflichtläufe
an der Closure sind außerhalb dieser Nachschau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/test/` | F-1 und F-2 samt vier Einzelmutationen geprüft, ohne weiteren Befund |
| `tools/repo/` | F-3 und der Start vor Aufbau der Gruppen geprüft, ohne weiteren Befund |
| `docs/plan/adr/belege/0241/` | Übergabe der Limits und F-4 bis F-6 geprüft, ohne weiteren Befund |
| `harness/` und `harness/sensors/` | Geänderte Sensoren und Index geprüft, ohne Befund |
| `docs/developer/` | Zuordnung der zusätzlichen Fälle zur Matrix geprüft, ohne Befund |
| `stempel/` | Zuordnung der geänderten Dateien zum vorgelegten Lauf geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen. „Tragende Stelle ohne Fall“ und
„Wächter-Rand“ sind im nachgeprüften Umfang geschlossen.

## Verdikt

**Merge-blockierend:** nein für F-1 bis F-6. Die Übernahme steht weiterhin unter dem
Entscheidungsvorbehalt zu [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).

**Übergabe:** Die Befundklassen aus dem Erstbericht bleiben für die Closure erhalten.
Der Bericht trifft keine Entscheidung zur Annahme der ADR und ersetzt keine Verifikation der DoD.
