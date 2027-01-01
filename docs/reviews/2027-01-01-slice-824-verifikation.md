# Verifikation von slice-824 am Stand 58efa81cb — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `a819cbe46..58efa81cb` auf dem Zweig `slice-824`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-824; Review samt Nachschau;
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- `SPEC-087`, `SPEC-539`, `SPEC-542` Anm. 10, `SPEC-675`, `SPEC-678`, `SPEC-682` Nr. 2
- Protokolle des Implementers zu `make gates`, `make contract-test`, `make integration-test`, `make spec-abdeckung` und
  den Mutationen

---

## Verdikt

**Nicht bestanden.** Der Liefer-Punkt Connector-Vertrag ist offen: Drei falsche Connectoren bestehen alle Fälle (V-7 und
V-8). Beide Korrekturen sind klein und gehören in diesen Slice. Alles andere ist bestätigt.

| DoD | Verdikt | Beleg |
|---|---|---|
| Port-Modul | bestätigt | Code, `.a-check.yml`, Signaturstand und Beispiele B48 bis B50 gelesen; Protokoll der Mutationen zu A-1 bis A-7 in Auszügen gelesen; `make port-signaturen-check` selbst gefahren, Exit 0 |
| Connector-Vertrag | **offen** | Sollmengen grün, eigene Mutationen M1 bis M8 siehe unten; V-7 und V-8 |
| Connector-Dokumentation | bestätigt | D-1 bis D-4 gelesen; V-3, V-4 und V-6 der Nachschau stehen in der Anleitung |
| Zustands- und Satztabelle, Spec-Review | bestätigt | Plan §3; zwei Reviews der Festlegungen liegen vor |
| Mutationen aus §3 | bestätigt | Listen des Implementers zum letzten Stand: 28 Mutationen, je mit rotem Fall |
| Tags und Matrix | bestätigt | Protokoll: 0 Befunde; Matrix im letzten Commit, nach dem letzten Merge von `main` |
| Signaturstand | bestätigt | selbst gefahren, Exit 0 |
| Untergrenze 95 | bestätigt | `SPEC-539` und `untergrenzen.txt` gleich; Bericht: 144 von 147 Zeilen |
| `make stempel-check` | bestätigt | selbst gefahren, Exit 0, 55 von 55 Testeinheiten übernommen, keine Integrations- oder Generator-Einheit genannt |
| `make gates` | bestätigt am Stand `58efa81cb` | Protokoll gelesen; der Nachweis nennt diesen Commit und den Hash des Arbeitsbaums |
| Review | bestätigt | Report mit einer Nachschau |
| Doku-Update | bestätigt | `harness/README.md` und Sensor-Beschreibungen gelesen |
| E2E-Targets, Closure-Notiz, Register, Risiken, Paarungen | offen | Closure |

**Einstufung.** Der Connector-Vertrag ist sicherheitskritisch: Ein Connector, der eine fremde Änderung überschreibt,
stellt eine entzogene Mitgliedschaft wieder her, und einer, der Fehlertexte des Ziels weitergibt, legt Zugangsdaten
offen. Den Rot-Beleg hat die Verifikation deshalb selbst erbracht. Das Port-Modul ist korrektheitskritisch: Eine falsche
Kante oder Signatur bricht Verbraucher, ändert aber keine Berechtigung. Connector-Dokumentation: korrektheitskritisch,
soweit sie `whenEmpty` und die Mittel beschreibt, weil falsche Angaben den Vertrag entwerten. Matrix, Stempel und
Untergrenze sind unkritisch.

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „NICHT in diesem Slice“ steht.

## Befunde der Nachschau

| Befund | Stand |
|---|---|
| V-1 | erledigt für den zuerst schreibenden Aufruf: eigene Störungen, N3 als Verletzung, M1 und M2 rot. Rest derselben Klasse in V-8 |
| V-2 | erledigt: M3 und M4 rot, N1 und N2 als Verletzungen |
| V-3 | erledigt nach dem Wortlaut des Architects: Eingriff unter der Sperre, `LOCKED_OUT` ohne `ERROR`, eigener Durchgang vor der Sperre. Lücke in V-7 |
| V-4 | erledigt: KDoc und Anleitung zählen allein die Übernahme als schreibend; `WRITE_DELAYED` verzögert sie |
| V-5 | erledigt: g) nennt den gesetzten `confirmedState` |
| V-6 | erledigt: KDoc und Anleitung nennen `active = true` |

## Neuer Satz in `SPEC-682` Nr. 2 g)

Kein Widerspruch. `SPEC-678` zählt das Füllen eines Entwurfs nicht als schreibend, und der Satz nennt es eigens neben
dem Schreiben. `SPEC-087` gibt `ERROR`, wenn ein Vergleich nicht ausführbar ist, und das trifft auf eine Störung zu, die
auch ein Lesen trifft. Unvollständig ist der Satz in der Einzahl „des Aufrufs“: Füllt und übernimmt ein Connector, sagt
er nicht, welcher der beiden Aufrufe gemeint ist. Mit „allein“ schließt er außerdem das Lesen innerhalb von `apply` aus,
ohne dass eine andere Zeile es prüft (V-8).

## Eigene Mutationen und Connectoren

Wegwerfkopie von `58efa81cb`. Mutationen: `TargetConnectorContractTest`, `TargetConnectorProofTest` und
`TargetConnectorViolationTest`, 313 Fälle; ohne Änderung alle grün. Jedes Muster traf genau einmal. Ein Teil der Läufe
fiel in eine Zeit mit fast voller Platte; als rot zählt ein Lauf allein mit 313 gelaufenen Fällen und gescheiterter
Zusicherung.

| Lauf | Mutation | Ergebnis |
|---|---|---|
| M1 | Prüfung entfällt, dass die Störung am Schreiben kein Lesen trifft | rot, `TargetConnectorProofTest` |
| M2 | Ein `apply`, das nur liest, zählt als geprüft | rot, `READS_INSTEAD_OF_WRITING` |
| M3 | `UPDATE` ändert nur das erste Feld | rot, `UPDATES_FIRST_FIELD` |
| M4 | Kein `UPDATE` am deaktivierten Objekt | rot, `UPDATE_ENABLES`, `ACTIVE_CONSTANT` |
| M5 | Durchgang vor der Sperre entfällt | rot, 13 Fälle, darunter `READS_BEFORE_LOCK` |
| M6 | Abgewiesener Eingriff verlangt kein `Applied` | rot, `ATTEMPT_AS_CONFLICT` |
| M7 | `beforeNextLock` ohne Auslösung bei dichter Sperre ist kein `ERROR` | rot, `TargetConnectorProofTest` |
| M8 | Abgewiesener Eingriff bei `CREATE` verlangt keine Anlage | rot, `ATTEMPT_AS_CONFLICT`, `ATTEMPT_DROPS_WRITE` |

Falsche Connectoren über dem Fake des Testkits, jeweils gegen alle Fälle:

| Lauf | Connector | Ergebnis |
|---|---|---|
| A | liest den Inhalt vor der Sperre, unter ihr nur die Version, und schreibt den alten Inhalt; die Sperre hat eine Lücke, `beforeNextLock` ist nicht überschrieben | **jeder Fall `PASS`**, siehe V-7 |
| B | wie A, `beforeNextLock` überschrieben | `FAIL` an „Änderung zwischen Lesen und Schreiben“ |
| C | wie A, Sperre ohne Lücke | `ERROR`, das Detail nennt `beforeNextLock` |
| D | wie B, Sperre ohne Lücke | `FAIL` |
| E | nennt den Fehlertext einer abgelehnten Übernahme des Entwurfs im Grund | **jeder Fall `PASS`**, siehe V-8 |
| F | wie E, das Ziel nimmt das Füllen an und lehnt erst die Übernahme ab | `FAIL` an „Zugangsdaten im Fehlertext auf apply“ |
| G | nennt den Fehlertext eines Lesens, das innerhalb von `apply` abgelehnt wird, im Grund | **jeder Fall `PASS`**, siehe V-8; unter `CREDENTIAL_IN_ERROR` nennt der Grund die Zugangsdaten |

## Befunde

### V-7 — Der Durchgang vor der Sperre entfällt ohne Hinweis (MEDIUM, vor der Closure)

`ConnectorTargetAccess.beforeNextLock` hat eine Voreinstellung ohne Wirkung. Wirkt der Eingriff unter der Sperre, weil
sie eine Lücke hat, und löst `beforeNextLock` nicht aus, endet `ConnectorCase.intervened` mit `PASS` ohne Detail.
Connector A überschreibt so eine fremde Änderung an den Mitgliedern und besteht; B zeigt den Fehler. Das widerspricht
`SPEC-682` Nr. 2 g), wonach eine Zeile allein dann besteht, wenn der geprüfte Vorgang lief. Die Anleitung verlangt das
Überschreiben, aber nichts zeigt an, dass es fehlt.

**Kleinste Korrektur:** Die Voreinstellung von `beforeNextLock` entfällt, sodass jeder Aufrufer sich entscheidet. Löst
der Durchgang vor der Sperre nicht aus, nennt das Detail der bestandenen Zeile das. Dazu Connector A als Fall mit
erwartetem Detail und B als Verletzung. Vor der ersten Vorabversion kostet das keinen Verbraucher etwas.

### V-8 — Zwei Zielaufrufe eines `apply` werden nie mit Zugangsdaten abgelehnt (MEDIUM, vor der Closure)

`CREDENTIAL_IN_WRITE_ERROR` lehnt schon das Füllen eines Entwurfs ab. Der Fehlertext der Übernahme läuft deshalb in
keinem Fall, und Connector E besteht. Ebenso läuft kein Fall, in dem ein Lesen innerhalb von `apply` mit Zugangsdaten
abgelehnt wird: Die Störung für `apply` trifft seit der Korrektur zu V-1 allein das Schreiben, und der Satz in g)
schreibt das so vor. Connector G besteht deshalb. `SPEC-678` Nr. 1 verlangt dieses Lesen von jedem Connector, dessen
Ziel die Kennung nicht als Bedingung nimmt.

**Klasse:** Prüfumfang kleiner als die Zusage, wie F-1, F-3 bis F-6 und V-1. Verlangt ist deshalb die vollständige
Abdeckung statt einer weiteren Einzelkorrektur: Der Plan führt je Art des Zielaufrufs in `apply` (Lesen, Füllen,
Übernahme, unmittelbares Schreiben) die Zeile, in der genau dieser Aufruf die Zugangsdaten in Antwort und Fehlertext
trägt. Jede Art, die ein Connector nicht nutzt, entfällt mit Grund. Der Satz in g) nennt diese Arten einzeln; den
Wortlaut legt der Architect fest. Dazu E und G als Verletzungen.

## Geschuldete Läufe der Closure

1. Nach den Korrekturen auf dem Endstand: `make test`, `make spec-abdeckung`, `make gates` und `make stempel-check`.
2. `make integration-test`, falls `make stempel-check` eine Einheit nennt (`SPEC-542` Anm. 10 Nr. 6). Am Stand
   `58efa81cb` sind alle fünf Integrations- und Generator-Stempel gültig.
3. Der Diff ändert `settings.gradle.kts` und `build-logic/`, also einen Auslöser nach Nr. 7: `make e2e-embedded` über
   den Budget-Runner (`auto`, `--closure`) und `make keycloak-e2e-embedded`, je einmal nacheinander auf dem Stand für
   `main` nach dem letzten Merge. §7 nennt je Target Exit und Commit, für `make e2e-embedded` auch
   Betriebsart und Grund.

Die Korrekturen zu V-7 und V-8 prüft eine Nachverifikation allein an diesen beiden Befunden.
