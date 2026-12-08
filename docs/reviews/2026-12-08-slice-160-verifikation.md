# Verifikation slice-160 — Autorisierungsschritt — 2026-12-08

**Rolle:** Verifier nach `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Stand:** `65e4ec1a` auf `main`, geprüft im unveränderten getrennten Klon.
**Modell:** Codex · **Datum:** 2026-12-08.

**Grundlage:** Slice-Plan §1–§6 und die drei unabhängigen Code-Review-Berichte zu `slice-160`.
Die Implementierung in `blf/core/blf-security/src` hat in der Implementer- und der Verifier-Kopie dieselbe
Git-Baumkennung `4ab5ed60`. Beim Einspielen wurden der Schemaabsatz der Entwicklerdoku und die Sensorzeile von
`make test` mit der Autorisierungsdoku zusammengeführt.
Die fachliche Prüfung folgt SPEC-382 Nr. 1–8, SPEC-383, SPEC-393, SPEC-123 e), SPEC-128,
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md).

## Befunde

| ID | Stufe | Befund | Beleg |
|---|---|---|---|
| V-1 | MEDIUM | Die erste Lieferzeile verlangt, die Abweisung einer inaktiven Identität wie eine fehlende Berechtigung der Operation zu erfassen. Für die gewöhnlichen Objektoperationen ohne Auditpflicht fehlt das zugehörige strukturierte Log. | `DefaultAuthorizationStep.authorize` wirft direkt `ACCESS_DENIED`; `AuthorizationLog` protokolliert Provider-Ausfall und Laufzeitabbruch. `ObjectComponent.create/update/get` reichen den Fehler nach Rückabwicklung weiter. SPEC-123 e) und SPEC-128 verlangen die Protokollierung. |
| V-2 | LOW | Die Dateitabelle im Plan führt die im Review ergänzte Hilfsklasse `AuthorizationLog` nicht. | Plan §3 nennt die Diagnose im Eintrag für `SystemRolesAtDecision`, der Diff enthält eine zusätzliche Datei. |
| V-3 | INFO | Der geprüfte Schritt verwendet die zugeordnete Identität und bestimmt Systemrollen. Er ergänzt keine Katalogrollen. Das Audit entscheidender Handlungen liegt beim jeweiligen Anwendungsfall. | `resolve` liefert die Mandanten- und Principal-Angaben, der Test ergänzt die Identität im `Caller`. Der Plan schließt die Zuordnung und `POL-CT-06` aus. |
| V-4 | MEDIUM | Die Mutationsprobe der Provider-Frist deckt die Vorgabe von 1.000 ms aus SPEC-393 noch nicht ab. | Eine verdoppelte Frist bleibt mit allen 25 Tests grün. Erst die Verlängerung auf zehn Sekunden verletzt die äußere Grenze von fünf Sekunden im vorhandenen Test. |

## DoD und Entscheidungen

| Nr. | Zusage | Nachweis | Ergebnis |
|---|---|---|---|
| 1 | Nicht aktive Identität vor Rollenabruf und Policy abweisen, auch bei leerer Fragenliste; Abweisung erfassen. | `authorize` prüft `Caller.identity.active` vor der Prüfung auf leere Fragen. Der Test setzt eine inaktive Identität und weist jeden Aufruf von Provider, Lesesicht oder Policy zurück. Die Protokollierung fehlt gemäß V-1. | Teilweise |
| 2 | Systemrollen je Entscheidung bestimmen. Vorbehaltene Aktionen ohne Rolle und im Systemkontext abweisen. Provider-Ausfall führt zu `POLICY_UNAVAILABLE`. | Die vier Namen stimmen mit der S-Markierung in SPEC-383 überein. `request` bestimmt die Rolle für jede Frage. `SecurityTest` prüft die ganze Namensmenge, Vorhandensein und Entzug der Rolle, leere Menge, fehlende Bindung und den Systemaufrufer. `POL-CT-20` prüft Wurf, Null, Zeitüberschreitung und Wiederkehr für die gewöhnliche und die vorbehaltene Aktion. Bei Ausfall bleiben die Zähler von Lesesicht und Policy null. Der Schritt greift auf keinen Writer zu. | Bestätigt für den Schritt |
| 3 | Je Weg ein Test und eine gezielte Gegenprobe. | Siehe Mutationen. | Teilweise, V-4 offen |
| 4 | `make gates` ist grün. | Gate-Marke auf `65e4ec1a`. 556 Vertragsfälle, 25 Fälle in `SecurityTest` je JDK, 38 von 44 gestempelten Einheiten übernommen. Architektur- und SOLID-Prüfung ohne Befund. | Bestätigt |
| 5 | Unabhängiges Review. | Drei getrennte Review-Berichte, F-1 bis F-5 laut Nachschau behoben. Die Artefakte gehen bei Übergabe ins Repo. | Fachlich bestätigt |
| 6 | Doku des berührten Vertrags. | Entwicklerdoku beschreibt den optionalen Provider und grenzt die Implementierungsfrist von der Testgrenze ab. Der Sensorabschnitt führt Autorisierungs- und Logfehler. | Bestätigt |
| 7–9 | Closure-Notiz, Lerneintrag, Sichtung des Registers und Risikoausgänge. | Plan §6/§7 offen. | Bei Closure |
| 10 | Paarungen aus Anker, Folge-Slice und Register. | Prüfung nach Plan an der Wellen-Closure. | Bei Wellen-Closure |

Die Prüfung der Lieferzeilen gegen §1 und die benannten Grenzen der Vorgänger ergibt keine Zusage, die automatisch eine
implementierte Identitätszuordnung, eine mitgelieferte Provider-Implementierung, `POL-CT-06` oder die ausgelieferte
Policy voraussetzt. Der Logpfad in V-1 betrifft die unmittelbar zugesagte Erfassung.

**Closure-Sensoren:** Auf `65e4ec1a` waren `make durchstich`, `make durchstich-keycloak` und
`make durchstich-ganzer-weg` grün. Die Gradle-Läufe meldeten der Reihe nach 25, 23 und 17 Sekunden.
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

## Mutationen auf 65e4ec1a

Die autorisierungsspezifischen `make test`-Proben liefen in einer Wegwerfkopie auf dem gepinnten JDK 21. Der Aufruf des
Gradle-Wrappers war dort auf den Test `SecurityTest` begrenzt. Jeder Lauf stellte den geprüften Produktionscode vor der
nächsten Mutation wieder her. Die Proben schrieben keine Stempel. Beide temporären Klone sind entfernt.

| Gegenprobe | Änderung | Beobachtung |
|---|---|---|
| M1 | Prüfung der inaktiven Identität auslassen | Inaktive Identität. 1 von 25 Tests rot. |
| M2 | Rollenprüfung für vorbehaltene Aktionen umkehren | Vorbehaltene Aktion, Systemkontext und Wiederkehr. 3 von 25 Tests rot. |
| M3 | Systemaufrufer durch den Providerpfad leiten | Systemkontext. 1 von 25 Tests rot. |
| M4 | Provider-Ausnahme wie leere Rollenmenge behandeln | Provider-Ausfall und Diagnosefehler. 2 von 25 Tests rot. |
| M5 | Fehlende Rollenmenge wie regulär leere Menge behandeln | Provider-Ausfall in POL-CT-20. 1 von 25 Tests rot. |
| M6 | Produktionsfrist auf zehn Sekunden anheben | POL-CT-20 überschreitet die fünf Sekunden der Testfrist. 1 von 25 Tests rot. |
| M7 | Produktionsfrist auf zwei Sekunden anheben | Alle 25 Tests grün. V-4 bleibt offen. |
| M8 | Vorbehaltene Aktion auch mit Systemrolle abweisen | Freigabe mit Systemrolle und Wiederkehr. 2 von 25 Tests rot. |
| M9 | Erfolgreiche Rollenabrufe für denselben Aufrufer halten | Bestimmung der Rolle bei jeder Entscheidung. 1 von 25 Tests rot. |

Die Rotläufe des Implementers zu Fehlergrenze und Log-Handler wurden anhand ihrer Ausgaben nachgeprüft.
Die Rücknahme der Zuordnung geprüfter Ausnahmen, des Abbruch-Logs und der Weitergabe von Transaktionsfehlern
färbte drei Tests rot. Die isolierte Rücknahme der Scope-Weitergabe färbte einen Test rot.
Die Rücknahme der Abschirmung des werfenden JUL-Handlers färbte genau den neuen Provider-Logtest rot.

**Ergebnis:** Die Erfassung nach DoD 1 und der exakte Fristnachweis nach DoD 3 bleiben offen. Der geprüfte Klon blieb
bis zur Entfernung unverändert. Der Slice ist noch nicht
zur Closure bestätigt.
