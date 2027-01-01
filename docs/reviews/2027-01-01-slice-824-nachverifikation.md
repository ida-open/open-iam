# Nachverifikation von slice-824 zu V-7, V-8, S-1 bis S-12 und N-1 bis N-5 — 2027-01-01

**Review-Art:** Nachverifikation vor der Closure, mit einer letzten Nachschau.

**Gegenstand:** Änderungen seit `55a7b9a86` bis `32dcfacca`; die letzte Nachschau liest `a9c8811fe`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`

Vorausgegangen ist die [Verifikation am Stand 58efa81cb](2027-01-01-slice-824-verifikation.md).

---

## Ergebnis der Nachverifikation

V-7 und V-8 sind behoben, S-1 bis S-12 haben je eine Verletzung mit genauer Sollmenge. Nicht bestanden, allein wegen
N-1 (MEDIUM). N-2 bis N-4 sind LOW und blockieren nicht.

## Mängel

### N-1 (MEDIUM): list-Zeile weist einen vertragstreuen Connector ab, wenn der Bestand der Klasse wächst
`ConnectorCredentialCases.kt` Z. 62-71, `ExposedList.prepare`. Jede Nummer fährt zwei Durchgänge, jeder setzt
`inventoryObjects` (Voreinstellung 5) neue Objekte. Behält das Ziel sie (gemeinsame Testinstanz), wächst der Bestand je
Nummer um 10. Braucht `list` im Mittel mindestens einen Aufruf je 10 Objekte, etwa je Objekt einen für Einträge oder
Mitglieder, hat kein Durchgang je weniger Aufrufe als die Nummer. Ausgang: `CREDENTIAL_ERROR_LIST` ist `FAIL`.
Probe: richtiger Fake-Connector, ein gemeinsames Ziel für alle Aufbauten, Seiten zu 2 und zu 100 Objekten: beide
Klassen `FAIL`, sonst keine Zeile rot; Aufrufe bei Nummer 15/30/45/60 genau 15/30/45/60. Obergrenze für die Probe von
1000 auf 60 gesenkt; der Lauf mit 1000 war nach etwa 8 Minuten nicht fertig und wurde abgebrochen.
SPEC-682 Nr. 2 g), KDoc (`TargetConnectorContract.kt` Z. 9-10: „jede Prüfung an eigenen Objekten“) und Anleitung
(Z. 835-836) nennen einen gleichbleibenden Bestand nicht als Voraussetzung.
Abhilfe, eine genügt: Voraussetzung in KDoc und Anleitung nennen (Schließen des Aufbaus entfernt seine Objekte) und
einen wachsenden Bestand als `ERROR` melden; oder das Ende der Folge vom Bestand unabhängig machen.

### N-2 (LOW): list nach Abweisung vergleicht ohne `complete` nur Felder
`ExposedList.verify` Z. 191-194. Nach einer Abweisung ohne Mitglieder oder mit umgekehrtem `active`, je
`complete = false`: keine Zeile rot. Dieselben Fehler mit `complete = true` und fehlende Felder sind `FAIL`.
Klasse: unvollständiger Vergleich des Objekts nach einer Abweisung (wie S-7, S-10). Abdecken: `members` und ein
genanntes `active` ebenso vergleichen; `active = null` bleibt zulässig.

### N-3 (LOW): Vergleiche nach einer Abweisung ohne Gegenprobe
Je einzeln entfernt, alle 367 Fälle grün: `members` in `sameItem`; `active` in `sameItem`; `members` im Vergleich von
`read`; `active` im Vergleich von `read`; Suche nach `sample.second` in `ExposedApply` (neuer Geheimwert bei `UPDATE`).
Der Code ist an diesen Stellen richtig, es fehlen Verletzungen. Mit N-2 zusammen erledigen.

### N-4 (LOW): Mittel, das nicht abweist, und die „gleichwertige“ Mutation
„apply ohne angenommenen Zielaufruf liefert Applied“ ist nicht gleichwertig. Mit einem Mittel, das die Zugangsdaten
liefert, aber nichts abweist, sind mit der Zeile 9 `apply`-Zeilen `FAIL`, ohne sie sind alle 9 `PASS`. Bei
einem richtigen Mittel trifft die Begründung des Plans zu. Die Zeile bleibt also nötig; es fehlt der Fall dazu, und der
Eintrag unter „Gleichwertige Mutationen“ ist falsch.
Zum Ausgang: SPEC-682 Nr. 2 g) verlangt `ERROR`, wenn eine Störung erkennbar ohne Wirkung bleibt. Bei `apply` ist das
erkennbar (Ziel geändert, obwohl alles abgewiesen sein sollte), bei `read` und `list` nicht.

## Auslegungen

| Auslegung | Urteil |
|---|---|
| Kürzere Menge in `list` auch ohne `complete` ein Fehler | trägt (SPEC-678 Nr. 1); gilt auch für Mitglieder, siehe N-2 |
| `withCredential` je Abweisung | trägt; strenger als der Satz, trifft nur Mittel, nicht Connectoren |
| Mittel weist nicht ab: `FAIL` | trifft keinen vertragstreuen Connector bei richtigem Mittel; bei `apply` wäre `ERROR` richtig, N-4 |
| Seiten nach `DELETE` lesbar | trägt; das Ziel ist dort ungestört |

Gegenprobe: Ein richtiger Connector, der `read` und `list` nach einer Abweisung einmal wiederholt, besteht ganz.

## Läufe

- Kontrolle `*TargetConnector*Test`: 367 Fälle, 0 rot. Sieben eigene Mutationen: eine rot (gesperrter Eingriff ohne
  `expectApplied`, `ATTEMPT_AS_CONFLICT`), sechs grün: die fünf aus N-3 und die aus N-4.
- Nachweis: `gates-passed.head` = 32dcfacca, `.tree` = Baum von HEAD, `.diffsha` = neu gerechneter Hash des
  Arbeitsbaums (bbfd00b2…). Arbeitsbaum sauber. Protokolle von test, contract-test (649 PASS), integration-test
  (5 Einheiten), spec-abdeckung (0 Befunde), stempel-check und gates enden grün; 29d022283..32dcfacca ändert nur
  Stempel und Abdeckungsmatrix. Kein eigener Gate-Lauf. E2E und Merge von main stehen aus, wie vereinbart.

Zu N-3, Geheimwert: Im Fake ist `first` (`$SECRET`) Teil von `second` (`$SECRET-neu`); die Suche nach `first` findet
deshalb auch `second`. Zwei Werte ohne gemeinsamen Teil genügen, dann trägt `SECRET_IN_LOG_AFTER_REFUSAL` den Fall.

## Letzte Nachschau, Stand a9c8811fe

Ergebnis: bestanden. N-1 bis N-4 sind behoben. Offen ist ein redaktioneller Punkt (N-5, LOW).

- **N-1:** Richtiger Connector an einem gemeinsamen Ziel, das seine Objekte behält: Seiten zu 2 und zu 100 ohne rote
  Zeile, 199 ms und 95 ms. Verdeckung: Alle 138 eingespielten Verletzungen, je mit und ohne Sperre, färben am
  gemeinsamen Ziel dieselben Zeilen mit demselben Ausgang rot wie an je eigenem Ziel. Im Diff der Sollmengen ist keine
  bisherige Zeile entfallen, fünf kamen hinzu.
- **N-2 bis N-4:** Fünf Stellen zugleich entfernt (Mitglieder und Aktivsein in `list`, in `read`, Aktivsein bei
  `complete`, zweiter Geheimwert, Mittel ohne Abweisung): genau sieben Fälle rot, je Lücke ihr eigener.
- **Merge:** Gegenüber 460deaa7b sind Port-Modul, Connector-Testkit, SPEC-678 und die Zeilen `PTC-CT-*` unverändert.
  SPEC-674, 677 und 682 ändern sich allein zu nicht lesbaren Aufträgen; die Typen dazu führt das Port-Modul nicht.
- **N-5 (LOW), Plan Z. 370:** Der erste Eintrag unter „Gleichwertige Mutationen“ stimmt nicht. Die Funktion heißt
  `withIntervention`, und ohne „apply führt keinen schreibenden Zielaufruf aus“ werden fünf Fälle rot
  (`CREATE_WITHOUT_EFFECT`, `SENDS_NOTHING`, `APPLIES_NOTHING`, `UNKNOWN_WITHOUT_SENDING`,
  `READS_INSTEAD_OF_WRITING`). Eintrag streichen, „Vier“ wird „Drei“. Die drei übrigen zugleich entfernt: alles grün.
- **Kontrolle:** 381 Connector-Fälle, 0 rot. Die vollen Läufe auf a9c8811fe fährt der Implementer; sie sind hier nicht
  geprüft.
