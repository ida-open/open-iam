# Verifikations-Report: slice-771 — Herkunft der Modultabellen nachweisen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** [slice-771][s771], Zweig `slice-771`, Stand `8f63ad1dd`, darin `main` bis `7bdf09ac2`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Kennungen sind verlinkt, Targets
> stehen als `make <target>`.

**Eingangs-Kontext:**

- Plan §1 bis §8, [Review vom 2026-12-25](2026-12-25-slice-771-review.md)
- [SPEC-256][sp256] Nr. 1, Nr. 4 und Nr. 5, [SPEC-428][sp428] Nr. 8 b)
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4 und Nr. 6,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Selbst gefahren**, in einer Wegwerfkopie an PostgreSQL: die Integrationsfälle zu Nachweis, Skripten,
Bestandskatalog und Modulbestand, ohne Mutation und mit sieben Mutationen; dazu 20 Skripte gegen den Sicherungspunkt.
**Nicht gefahren:** `make gates`, `make test`, die übrige Integration, E2E.

---

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | LOW | Beendet ein Skript die Transaktion, beginnt eine neue und setzt darin selbst den Sicherungspunkt `open_iam_bereitstellung`, bemerkt der Lauf es nicht. Beobachtet: Die Tabelle ist festgeschrieben, die Meldung nennt nur „Modultabellen ohne Zuordnung“ und nicht den Weg über die Sicherung. Das verlangt den genauen Namen im Skript, ist also kein übliches Versehen | `ProvisioningScript.kt` · `MARK` |
| V-2 | LOW | Kein Fall hält, dass die Meldung den eigentlichen Fehler des Skripts nennt. Ohne ihn bleiben alle Fälle grün (M3). Der Code nennt den Text; SQLSTATE und Ursache gehen verloren, weil die neue Ausnahme die alte nicht als Ursache trägt | `ProvisioningScript.kt` · `requireOpen`; `BereitstellungsskriptIntegrationTest.kt` · `assertTransaktionBeendet` |
| V-3 | LOW | Die Dateitabelle in §3 nennt `PostgresInstallationManifestStore.kt` und `PostgresProcessActivationUpgrade.kt`; beide sind unverändert. Geändert ist stattdessen `ProcessActivationInstallation.java`, das nur im Text der Bauform steht | Plan §3 |

**Vorschläge.** V-1: Den Namen je Lauf zufällig bilden, etwa `open_iam_` mit einer UUID ohne Bindestriche. V-2: Die
Ausnahme mit `failure` als Ursache werfen und im Fall mit `SELECT 1 / 0` den Text „division by zero“ verlangen.
V-3: Die zwei Zeilen berichtigen.

## Sicherungspunkt im Einzelnen

Geprüft über `migrateModules` mit einem Skript, das eine nicht zugeordnete Tabelle anlegt. „Erkannt“ heißt: Abbruch mit
der Anweisung an den Betreiber.

| Skript endet mit bzw. enthält | Ergebnis |
|---|---|
| `END`, `ABORT`, `COMMIT AND CHAIN`, `ROLLBACK AND CHAIN` am Ende oder am Anfang | erkannt |
| `ROLLBACK; COMMIT` mit einem Fehler danach | erkannt, der Fehler steht in der Meldung |
| `PREPARE TRANSACTION` | erkannt; der Server der Testumgebung weist es zudem ab |
| `COMMIT` in einem `DO`-Block | Fehler der Datenbank, nichts festgeschrieben |
| `BEGIN` ohne Ende | unschädlich, die Transaktion bleibt dieselbe |
| eigener Sicherungspunkt mit `RELEASE` oder `ROLLBACK TO` | kein Fehlalarm; ein Fehler danach bleibt der Fehler der Datenbank |
| gleichnamiger Sicherungspunkt ohne `COMMIT` | unschädlich |
| `ROLLBACK TO` auf den Sicherungspunkt des Laufs | unschädlich, die Schemaänderung ist zurückgenommen |
| `RELEASE` des Sicherungspunkts des Laufs | Abbruch ohne Schaden; die Meldung nennt dann ein Ende, das es nicht gab |
| `COMMIT` oder `COMMIT AND CHAIN`, danach gleichnamiger Sicherungspunkt | **nicht erkannt — V-1** |
| Verbindung vom Server beendet | ursprünglicher Fehler sichtbar, nichts festgeschrieben |

Alle fünf Aufrufer führen ihr Skript darüber: `adopt`, `adoptModules`, `migrate`, `migrateModules` und die Formtabellen
der Werte. Das DDL der Prozessaktivierung läuft daran vorbei, dort lässt `CreateOnlyProcessSchema` nur die Anlage der
zwei Tabellen zu. Die übrigen Upgrade-Wege ändern den Nachweis nicht.

Meldung und Anleitung sagen dasselbe: Anwendung angehalten lassen, kein Modul austragen, Sicherung von vor dem Lauf
zurückspielen, Anweisungen entfernen, wiederholen. Der Weg passt, weil dieselbe Anleitung die Sicherung vor jedem Lauf
verlangt.

## Kritikalität

- **Austragen: korrektheitskritisch, mit Folge für den Datenschutz.** Ein zu früh ausgetragenes Modul entzieht seine
  Tabellen dem Löschen eines Mandanten; personenbezogene Daten blieben stehen.
- **Nachweis und Bestand: korrektheitskritisch.** Ein unvollständiger Nachweis ist die Grundlage genau dieses Fehlers.

## DoD

| Punkt | Erfüllt | Beleg |
|---|---|---|
| Nachweis | ja | Alle Wege schreiben ihn in der Transaktion ihres DDL, M2 und M5 bis M7 rot; H11 zum Start. Am Rand V-1 |
| Bestand | ja | H7 bis H10, H12, H13; M4 rot |
| Austragen | ja | H1 bis H6 und Vertragsfall, M1 rot; `deregister` selbst im E2E-Fall |
| Jede Zelle rot, Satztabelle stimmt | ja | Jede Zelle hat ihren Fall; die Satztabelle deckt [SPEC-256][sp256] Nr. 1 mit begründeten Ausnahmen |
| `@spec` und Matrix | ja | in der Kopie neu erzeugt: 0 Befunde, Matrix unverändert |
| `make stempel-check` | ja | Skript selbst gefahren, keine ungültige Einheit |
| Alle E2E-Targets auf dem Stand für `main` | **nein, ausstehend** | siehe „Läufe an der Closure“ |
| `make gates` | ja, auf `8f63ad1dd` | Nachweis stimmt mit Commit und Baum überein |
| Review | ja | frei; F-1 bis F-3 sind eingebaut, der Code zu F-1 ist hier gegengelesen |
| Closure-Notiz, Register, Ausgang des Risikos | nein, ausstehend | §6 und §7 |
| Drei Paarungen | nein, ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt. Der Ausschluss laufender Schreiber und Werkzeugläufe steht als
Ausnahme bei [slice-572][s572]; bis dahin verlangt die Anleitung, alle Schreiber zu beenden.

## Eigene Mutationen

Umschaltbar in einer Wegwerfkopie von `8f63ad1dd`, JDK 21, an PostgreSQL; ohne Mutation 42 Fälle und die Skriptprobe
grün.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M1 | Austragen wertet eine nachgewiesene, physisch fehlende Tabelle als leer | rot im Vertragsfall des Manifests; die Fälle H1 bis H6 bleiben grün |
| M2 | Nachweis festgeschrieben, bevor die Eigentümer der Tabellen geprüft sind | rot, H12 und H13 |
| M3 | Meldung ohne den Fehler des Skripts | **grün — V-2** |
| M4 | Upgrade-Target übergeht einen widersprüchlichen Nachweis, statt anzuhalten | rot, H10 |
| M5 | Schema festgeschrieben, bevor `publish` den Nachweis schreibt | rot, H7, H9, H12, H13 |
| M6, M7 | dasselbe in `extend`, vor bzw. nach dem Lesen des Nachweises | rot, H9 |

M1 trifft im Vertragsfall eine Tabelle der geltenden Fassung. Für eine Tabelle, die allein der Nachweis nennt, gibt es
keinen eigenen Fall; der Code liest beide auf demselben Weg.

## Plan gegen Diff

Bis auf V-3 steht jede geänderte Komponente in §3 oder in der Bauform. `make umzugsbilanz` auf dem Stand: 0 Befunde,
kein Testfall entfallen. `Basiskomposition.kt`, Port und `ModuleRegistry` sind wie zugesagt unverändert.

## Anleitung `docs/user/betrieb-restore.md`

Die geänderten Aussagen stimmen mit dem Code überein: Ergebnisse des Austragens, Aufruf je Vorgang, Bedingungen der
Bereitstellung, Form und Reihenfolge der Zeilen im `manifest`, Verhalten ohne Nachweis und nach einer beendeten
Transaktion. Der Text nennt keine Spezifikationskennung, keinen Slice und keinen Baustand.

## Läufe an der Closure

1. `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal, nacheinander, auf dem Stand für `main`, geplant
   gemeinsam mit [slice-784][s784]. Beide sind **ausstehend**.
2. Der volle Lauf von `e2e-embedded` auf `31693e55d` endete mit Exit 1, 315 von 316 Fällen grün. Rot war „Das Austragen
   verlangt den Nachweis der Ersteinrichtung und leere Tabellen“ mit „Startbindung umfasst nicht alle
   Modulteilnehmer“. `ca7cb5d9f` ändert allein diesen Fall. Der gezielte Lauf danach ist grün und unter der Mutation
   im Plan rot; belegt ist das durch die Logs des Implementers.
3. Seit `31693e55d` kamen der Sicherungspunkt und mit `main` Änderungen in `blf-engine` dazu. Der alte Lauf ersetzt den
   neuen also nicht.
4. Nach dem Einmischen von [slice-784][s784]: `make gates`; nennt `make stempel-check` eine Integrationseinheit, davor
   `make integration-test`. §7 nennt je E2E-Target Exit und Commit.

## Verdikt

**Frei:** ja. Die drei Liefer-Punkte sind erfüllt. V-1 bis V-3 blockieren nicht; sie passen in einen Commit vor den
ausstehenden Läufen. Dieser Report ist ein Lauf-Beleg.

[s771]: ../plan/planning/in-progress/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md
[s572]: ../plan/planning/open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md
[s784]: ../plan/planning/in-progress/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md
[sp256]: ../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei
[sp428]: ../../spec/specification.md#spec-428--initialisierung-und-abschalten
