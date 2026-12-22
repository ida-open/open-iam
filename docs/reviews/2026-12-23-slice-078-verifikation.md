# Review-Report: slice-078 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-078` @ `952d7db1d` (nicht auf `main`), verglichen mit `8e8e14c2b` auf `main`. Regeln,
Beispiele und Texte stehen auf `2886d4125`; der letzte Commit ergänzt allein den Bericht der Nachschau.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-078 (§1, §2, §3 mit Matrix, Satztabelle und „Nachzug der Texte“, §6, §7), Code-Review mit Nachschau
- Lauf- und Mutationsprotokolle des Implementers
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) ·
  [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f) ·
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
- SPEC-082, SPEC-279 Nr. 2 d) und Nr. 4, SPEC-454 Nr. 9, SPEC-513 Anm. 6, SPEC-542 Anm. 10 Nr. 6 und 7

---

## DoD-Punkte

*Ausstehend* heißt: Der Punkt gehört an die Closure. Regeln und Beispiele sind sicherheitskritisch: Sie halten den
Zugriff auf Pseudonym-Schlüssel und Tresor und die Fortsetzung einer Instanz ohne Sicherheitskontext an ihren Orten.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Regeln: je eine Zeile in `.a-check.yml`, Bestand ohne Befund | bestätigt | Zeilen gegen SPEC-082 und SPEC-454 Nr. 9 gelesen; eigener Lauf am Bestand ohne Befund, eigene Verstöße in echten Modulen rot |
| Beispiele: je Regel eines, jede Zelle der Matrix unter ihrer Mutation rot | bestätigt | Protokolle des Implementers zu jeder Zelle, eigener Lauf des Satzes grün; V-1 betrifft Formen, die keine Zelle nennt |
| Texte: SPEC-082, SPEC-279 Nr. 4, Sensor-Beschreibung und Reviewer-Skill nennen Regeln und Rest; §7 je Regel die Prüfung | bestätigt bis auf F-6 | Sensor-Beschreibung und Skill nennen den Rest vollständig, SPEC-082 nicht; siehe „F-6“ |
| `make stempel-check` ohne Integrations- oder Generator-Einheit | bestätigt | „Selbstprobe und Stempel gueltig“ am Ende von `make gates` auf `2886d4125` |
| E2E nur bei Auslöser | bestätigt, kein Lauf nötig | siehe „Auslöser“ |
| `make gates` | bestätigt für `2886d4125` | Protokoll mit Exit 0, Gate-Nachweis nennt den Commit; danach kam allein der Bericht der Nachschau |
| Review | bestätigt | Bericht mit Nachschau, mergebereit |
| Doku-Update | bestätigt | `harness/README.md`, Sensor-Beschreibung; kein öffentlicher Vertrag geändert |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | §6 und §7 |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt.

## Matrix

| Zellen | Stand | Prüfung |
|---|---|---|
| K1 bis K4 | bestätigt | Mutationen des Implementers rot; eigene Zonen für Connector und `blf-policy` rot; Beschränkung auf Importzeilen rot |
| K5, K6 | bestätigt | jede Zone einmal entfernt, Kommentar zu Code gemacht: rot |
| K7, K8 | bestätigt | `strings: ignore`, je Name, Java ausgenommen: rot; eigene Zone für die Java-Quellen rot |
| S1 bis S3, S5 | bestätigt | Mutationen des Implementers rot, die Zone des Durchstichs nach dem Review neu; eigene Zonen `referenzanwendung/` und `blf-engine` rot |
| S4 | bestätigt | Name aus der Verbotsliste entfernt: rot; eigener Verstoß in `ProcessWorker.kt` ergibt `forbidden-construct` |
| B1 | bestätigt | eigene Verstöße unten |

**Satztabelle:** Jeder Satz hat seinen Träger. Die Ausnahmen (Lesepfad in `blf-engine` und `blf-security`, Zugriff ohne
Namen, Orte nach SPEC-283 Nr. 7) nennen SPEC-082 oder der Plan.

## Eigene Verstöße in echten Modulen

Wegwerfkopie von `952d7db1d`, Prüfung mit `tools/repo/architecture-check.sh` und dem gepinnten a-check, je Verstoß eine
Zeile mit dem ausgeschriebenen Namen am Ende einer bestehenden Datei.

| Regel | Ort | Ergebnis |
|---|---|---|
| `ARCH-NEG-11` | Keycloak-Connector, Archiv, `blf-catalog`, `blf-policy`, `blf-process`, `blf-rules`, `blf-model`, `open-iam-governance`, `open-iam-identity`, `open-iam-provisioning`, `open-iam-domain`, `open-iam-api`, `open-iam-testing`, `open-iam-access-types`, Referenzanwendung außerhalb von `komposition` | an allen 15 Orten `construct-leak` mit Pfad und Zeile, Exit 1 |
| `ARCH-NEG-20` | Worker von `blf-engine` und `open-iam-provisioning`, Persistenz, `blf-security`, `open-iam-access`, Keycloak-Connector; neue Klassen in beiden Integrationen und im REST-Paket der Referenzanwendung (Sternimport) | überall `construct-leak`, Exit 1 |
| `ARCH-NEG-20` | Worker von `blf-process` | `forbidden-construct` |
| beide | `blf-engine`, `blf-security`, `blf-process`, Testkit, Durchstich | kein Befund |

**Mit `make architecture-check`:** am Bestand Exit 0 ohne Befund. Ein Import von `PseudonymVault` in
`AccessInitializationPorts.kt` und einer von `ProcessStepPort` in `RecalculationWorker.kt` machen das Target je für sich
rot, mit genau einem `construct-leak` in Zeile 3 der Datei.

## Eigene Mutationen am Beispielsatz

| Mutation | Ergebnis |
|---|---|
| 11: Zone `iam/adapters/` | rot |
| 11: Zone Java-Quellen der Referenzanwendung | rot |
| 11: Zone `blf-policy` | rot |
| 11: Muster trifft nur Importzeilen | rot |
| 20: Muster trifft nur Importzeilen | rot |
| 20: Zone `referenzanwendung/` | rot |
| 20: Zone `blf-engine` | rot |
| 20: Zone `blf/adapters/driving/` (beide Integrationen) | **grün**, V-1 |
| 20: `strings: ignore` | **grün**, V-1 |

## F-6

**Vor der Closure nachziehen.** SPEC-082 sagt, `architecture-check` prüfe zu `-11` und `-20` „den Namen, auch in einer
Zeichenkette“, und nennt als Lücke allein das `/*`. Eigene Probe in `open-iam-access`: Nach einem `//` in einer
mehrzeiligen Zeichenkette bleibt `PseudonymVault` hinter dem schließenden `"""` derselben Zeile ohne Befund, ebenso
nach `"${"/*"}"`; auf der Folgezeile des `//`-Falls meldet a-check wieder. Die Spezifikation sagt damit mehr zu, als
die Prüfung hält, und der dritte Liefer-Punkt verlangt, dass sie den Rest nennt. Es ist ein Satz, keine neue
Festlegung. Vorschlag:

> Steht in einer mehrzeiligen Zeichenkette oder in einer Zeichenkette innerhalb einer Kotlin-Vorlage ein `/*`, sieht es
> ihn bis zum nächsten `*/` nicht, nach einem `//` darin nicht bis zum Zeilenende; dort hält ihn das Review.

Das Risiko in §6 des Plans bekommt denselben Umfang; es genügt der Verweis auf Nr. 13 der Sensor-Beschreibung.

## Auslöser

Die Aussage des Implementers stimmt. Der Diff enthält keine Datei unter `referenzanwendung/` oder
`referenzanwendung-typen/`, keine Datei des Rahmens nach SPEC-513 Anm. 6 Satz 3 und keines der Skripte aus SPEC-542
Anm. 10 Nr. 7. Die Beispiele zur Referenzanwendung liegen unter `tools/repo/architecture/beispiele/baum/`. Damit laufen
keine E2E. Auch `make integration-test` ist nicht nötig: Kein Projektverzeichnis und keine Eingabe einer
Integrationseinheit ändert sich, ihre Stempel bleiben gültig. Geändert hat sich allein `fixtures-architecture-check`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Zwei Eigenschaften der Zeile zu `ARCH-NEG-20` stimmen am Code, aber kein Beispiel hält sie: `ProcessStepPort` in einer Zeichenkette ist ein Befund (SPEC-082 sagt das für `-11` und `-20` zu, nur `-11` hat das Beispiel), und die beiden Integrationen liegen außerhalb der Zone (SPEC-454 Nr. 9, §3 „Zonen“). Beide Mutationen bleiben grün. | SPEC-082, SPEC-454 Nr. 9 | `tools/repo/architecture/beispiele/erwartet.txt`, Beispiel 43 | ja — die zwei grünen Mutationen oben | Randform des Wächters weder Fall noch Grenze |

**Klasse:** wie F-1. Vollständig ist sie mit zwei Dateien zu Beispiel 43: der Name als Zeichenkette in
`open-iam-access` und ein Import in `blf-spring-boot-starter` oder `blf-micronaut`. Die übrigen Formen (Alias,
ausgeschrieben, Java, Kommentar, jede Zone) hält der Satz.

## Plan gegen Diff

Jede geänderte Datei außer Plan und Code-Review steht in der Tabelle in §3, und jede Zeile dort hat ihre Änderung. Keine
Zone und keine Verbotsliste des Bestands ist gelockert.

## Zusammenspiel mit slice-566 und slice-582

Probe-Merges von `952d7db1d` mit `slice-566` (`a5d540b3e`) und `slice-582` (`0d167b5fd`) sind ohne Konflikt, und
`architecture-check` meldet auf beiden Ergebnissen nichts. slice-566 nennt einen der Namen in einer neuen Datei, sie
liegt im Durchstich und damit in der Zone. Keiner der beiden ändert `.a-check.yml`, den Beispielsatz oder die
Spezifikation.

| Reihenfolge | Was neu läuft |
|---|---|
| slice-078 zuerst auf `main` | Für slice-078 nichts. slice-566 und slice-582 fahren nach dem Einarbeiten `make gates` auf dem Merge-Commit; ihre Stempel und die Matrix macht slice-078 nicht ungültig. Ihre E2E gehören auf diesen Stand: Beide ändern Dateien unter `referenzanwendung/`, slice-582 auch `tools/repo/gradle.sh`, und eine spätere Änderung außerhalb der Ausnahme verlangt sie erneut |
| slice-566 oder slice-582 zuerst | slice-078 arbeitet `main` ein und fährt `make gates` auf dem Merge-Commit. `make integration-test` nur, wenn `make stempel-check` eine Einheit nennt; der Diff von slice-078 löst weiter keine E2E aus |

Nicht neu nötig sind in beiden Fällen die Mutationen, solange `.a-check.yml` und der Beispielsatz unverändert bleiben.
Werden F-6 und V-1 vorher behoben, laufen für V-1 `make architecture-fixtures` und die zwei Mutationen, danach
`make gates`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.a-check.yml` gegen SPEC-082 „Orte in der Referenzanwendung“, SPEC-279 Nr. 4, SPEC-432 Nr. 2 | geprüft, ohne Befund |
| Tabelle in §7 je Regel aus SPEC-279 Nr. 3 | gegen Konfiguration und Beispielsatz gelesen, ohne Befund |
| Reviewer-Skill und Sensor-Beschreibung Nr. 8, 12, 13 | geprüft, ohne Befund |
| `make gates` | nicht selbst gefahren, Protokoll gelesen |
| E2E, Integration | nicht gefahren, nicht verlangt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

Dazu bleibt F-6 (LOW) aus dem Review offen.

**Finding-Klassen dieses Laufs:** Randform des Wächters weder Fall noch Grenze

## Verdikt

**Merge-blockierend:** nein. Regeln und Beispiele sind bestätigt, der Liefer-Punkt zu den Texten bis auf F-6. F-6 ist
vor dem Häkchen an diesem Punkt nachzuziehen; V-1 passt in dieselbe Änderung.

**Übergabe:** F-6 und V-1 an den Implementer, danach an den Planner für die Closure.
