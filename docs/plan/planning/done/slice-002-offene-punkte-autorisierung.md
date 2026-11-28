# Slice slice-002: Offene Punkte der Autorisierungs-Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Berührte Spec-Stellen:** `SPEC-005`, `SPEC-222`, `SPEC-386`, `SPEC-401`, `SPEC-402`, `SPEC-404`.

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-11-27.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder unten genannte Punkt ist entschieden und in Lastenheft und Spezifikation nachgezogen oder mit
Begründung verworfen.

Punkte, die eine Entscheidung des Auftraggebers brauchen:

1. Wer für sich beantragt und von anderen genehmigt wird, gilt für alle Folgen als auslösende Person
   ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)).
2. Die direkte Zuweisung einer Rolle an die eigene Identität ist zulässig, auch wenn sie Zuordnungen in Zielen bringt
   ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)). **Vor dem ersten Code zu
   entscheiden:** Die Spezifikation ist hier offener als möglicherweise gewollt.
3. Nach dem Aktivieren eines Regelpakets bleiben berechnete Werte der Unterzeichnenden unbestimmt, soweit sie ihnen
   nützen.
4. Zum Anlegen einer Rolle braucht es drei Personen; das Lastenheft nennt das nicht als Voraussetzung.

Punkte ohne Entscheidungsbedarf:

- Lastenheft: „weder ein Recht noch eine Rolle“ gegenüber der zulässigen Anfrage für sich selbst klarstellen; Anfragen
  aus Verarbeitung für andere mit einem Satz decken; Restrisiko benennen, dass nach einem Restore ein abgebrochener
  Prozess wieder laufen kann.
- Änderung einer Abbildung und direkte Zuordnung im Startzustand führen den handelnden Principal als Urheber; die
  Änderung einer Abbildung braucht einen benannten Use Case.
- Folgen benennen: Eine Definition, die in ein anderes Paket wandert, beendet alte Zuweisungen nicht; Beenden und
  Zuweisen sind zwei Transaktionen.
- Ein Wechsel kennt den alten Wert nicht als Ausdruck; ein Prozess muss die Fälle aufzählen.
- Unbekannte Urheber dürfen einen Wert nicht dauerhaft festhalten; Neuschreiben und Ausgangswert heben sie auf.
- Eine Instanz mit unbekannten Urhebern führt auch entziehende Befehle nicht aus.
- Das Feld der Urheber an der Ausnehmung eines Kontos ist optional, gefordert ist ein Pflichtfeld.
- `EVALUATE_RULE` wertet nur Regeln desselben Stands aus; ob das gewollt ist, ist nicht belegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Sicht und ADRs zur Autorisierung — sie folgen der Spezifikation als eigene Änderungen.
- Leistung der Prüfungen — übernimmt slice-001.

## 2. Definition of Done

- [ ] Die Punkte mit Entscheidungsbedarf sind entschieden und nachgezogen.
- [ ] Die Punkte ohne Entscheidungsbedarf sind nachgezogen oder mit Begründung verworfen.
- [ ] `make gates` und `make doc-trace` ohne Befund.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update | entschiedene Punkte; eigene Commits |
| `spec/spezifikation.md` | update | Nachzug; Fälle zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) als E2E |

## 4. Trigger

**Start** (`next` → `in-progress`): Die Entscheidungen zu den Punkten 1 bis 4 liegen vor.

**Rückführungen:**

- `in-progress` → `next`: Eine Entscheidung ändert die Urheberregeln so weit, dass sie ein eigener Slice ist.
- `in-progress` → `open`: Eine Entscheidung fehlt.

## 5. Closure-Trigger

Jeder Punkt aus §1 trägt eine Entscheidung oder eine Begründung, der Nachzug ist reviewt, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

- Jede Änderung der Urheberregeln öffnet eine Kette, die schon geschlossen war; dieser Fehlertyp trat dreimal auf.
  **Ausgang:** weiter offen, im Register als `BEO-ALL/urheberregeln-oeffnen-ketten`.

## 7. Closure-Notiz

**Gegenstand:** entfallen: Alle Punkte aus §1 sind außerhalb dieses Slice entschieden und in Lastenheft und
Spezifikation nachgezogen; der Slice hat nichts geliefert.

**Beobachtung:** `BEO-ALL/urheberregeln-oeffnen-ketten`.

**Lerneintrag (benannte Spec-Lücke):** Für die Regeln zu auslösenden Personen gibt es keinen Nachweis, der ihre
Wirkungsketten vollständig prüft; neue Ketten findet bisher nur die Gegenlese. Offene Entscheidungen gehören dem
Auftraggeber vorgelegt; ein Slice wird dafür nicht ohne Rückfrage angelegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`.

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

Alle berührten Sub-Areas GF.
