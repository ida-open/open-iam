# Slice slice-861: Weg des Tests am Ganzen vervollständigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-020-basiskomposition-in-bausteinen](../wave-020-basiskomposition-in-bausteinen.md).

**Bezug:**
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-125` g) · `SPEC-222` Nr. 5 · `SPEC-236` · `SPEC-428` · `SPEC-446` Nr. 3
i). Der Slice ändert keinen dieser Texte.

**Verantwortlich:** pt9912, Zweig `slice-861`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** `GanzerWegTest` geht über jeden Teil, den die Basiskomposition heute bindet, und prüft Start,
Wiederanlauf und Beenden.

**Anlass.** Der Test führt heute von der Anlage über Regel, Prozess, Zuweisung und Auftrag bis Keycloak
und zurück und rechnet die Audit-Kette nach. Pseudonyme, Ablage mit Wiederanwendung, Austritt,
Wiederanlauf und geprüftes Beenden fehlen. Steht er vorher, sichert er jeden weiteren Umbau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Rollenfreigabe: Den Katalog mit Vorlage und Freigabe baut
  [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md). Er stellt den
  Schritt um, der die Rolle heute als Datensatz anlegt.
- Produktiver Mandantenlöschlauf: Er ist noch nicht gebaut.
  [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md) stellt den Schritt zum Austritt darauf
  um.
- Vergleich der Bausteine mit den Schritten: [slice-859](../open/slice-859-test-am-ganzen-abschliessen.md),
  sobald es die Bausteine gibt.
- Kein Produktcode.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Weg.** Pseudonyme, Löschung mit Eintrag in der Ablage und Austritt über alle Modulspeicher
      sind Schritte des Wegs (W4, W6, W7).
- [ ] **B. Wiederanlauf.** Ein zweiter Start auf demselben Bestand mit Restore-Angabe wendet die Ablage
      an und arbeitet weiter (W9).
- [ ] **C. Start und Beenden.** Vor dem Start und nach Beginn des Beendens wird abgewiesen; nach dem
      Ende bleibt keine Verbindung (W1, W2, W8).

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `GanzerWegTest` ist vor dem Review in einem Lauf von `make keycloak-e2e-embedded` grün.
- [ ] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (`BOUND`, `MARKS` im
      [Runner](../../adr/belege/0241/embedded.py)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt
      es eine, läuft `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6
      a)).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm.
      10 Nr. 6 b) und Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach
      `main`. `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt
      Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und
      deren Grund.
- [ ] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste
      Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

`K` steht für `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, `T` und `D`
für dasselbe Paket ohne `komposition/` unter `src/test/` und `src/durchstich/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `D/GanzerWegTest.kt` | update | A, B, C |
| `harness/README.md`, `harness/sensors/durchstich.md` | update | Zeile und Beschreibung zu `make keycloak-e2e-embedded` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Zwei Fälle des Wegs.** Beide stehen in `GanzerWegTest` und laufen an der vollen Anwendung; es bleibt
eine Testklasse. Der vorhandene Fall behält seinen Aufbau ohne Registry und deckt W3 und W5. Der zweite
läuft auf einer eigenen, leeren Datenbank (`installDerivedSchema`) mit einer Registry, die zusätzlich
einen eigenen Typ mit pseudonymisiertem Attribut führt, ohne Rolle und ohne Keycloak. Er deckt W1, W2,
W4 und W6 bis W9.

**Warum ein Fall nicht genügt.** Der geschützte Wert braucht eine übergebene Registry. Führt sie
`role_assignment` nicht, schreibt der Sollzustand keine Zuweisung, und W3 und W5 scheitern. Führt sie
die registrierte Rolle, scheitert der Sollzustand ebenso, bis `slice-246` ihn ändert. Danach gehen beide
Fälle zusammen; der Slice wartet darauf nicht. Der Fall zum Start am Altschema aus slice-848 bleibt
daneben.

| Schritt | Inhalt | Geprüft |
|---|---|---|
| W1 Start | erster Start auf leerer Datenbank | Modulverzeichnis führt jedes Artefakt; `recordStores` erreicht jede Modultabelle |
| W2 Bereitschaft | Aufruf an der vorab übergebenen `RuntimeBinding` vor dem Start und nach dem Start | vorher `NOT_INITIALIZED`, danach arbeiten Befehl, Abfrage und jeder Worker |
| W3 Hinweg (vorhanden) | Anlage, berechneter Name, Prozess, Zuweisung, Auftrag | Realm-Rolle in Keycloak |
| W4 Geschützter Wert | Attribut mit Pseudonym, Schlüsselabgleich, Rückführung | Form statt Klartext; Rückführung liefert den Wert |
| W5 Rückweg (vorhanden) | Änderung der Abteilung | Zuweisung beendet, Realm-Rolle entzogen |
| W6 Löschung | Löschen eines Objekts | Eintrag in der Ablage, Rückstand null |
| W7 Austritt | `eraseTenant` für einen zweiten Mandanten über `recordStores` | in keiner Modultabelle eine Zeile von ihm, der erste Mandant unverändert |
| W8 Beenden | Die übrigen Worker beendet der Test vorher, die Prozess-Worker laufen beim Abschalten noch | `close` meldet null laufende Aufrufe; ein neuer Aufruf endet mit `NOT_INITIALIZED`; keine Verbindung der Anwendung an PostgreSQL |
| W9 Wiederanlauf | Der Fall übernimmt vor dem Restore eine Betreiberbindung; zweiter Start mit Restore-Angabe; in der Ablage liegt ein Löscheintrag, dessen Objekt noch besteht | Objekt gelöscht; Restore einmal erfasst; die Betreiberbindung ist zurückgesetzt; eine neue Anlage läuft bis zum Anzeigenamen; Audit-Kette nachgerechnet |

Die Abweisung während des Starts belegen die Zellen S2 und K2 aus slice-848.

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| W1 Start | Schritt W1 | alles geführt | ein Artefakt nicht eintragen; einen Speicher nicht führen | E2E |
| W2 Bereitschaft | Aufruf an der vorab übergebenen `RuntimeBinding` vor dem Start und nach dem Start | vorher `NOT_INITIALIZED`, danach arbeiten Befehl, Abfrage und jeder Worker | Laufzeit nach dem Start nicht veröffentlichen | E2E |
| W4 Pseudonyme | Schritt W4 | Form, Rückführung | Formen nicht an die Objekte übergeben; Abgleich nicht starten | E2E |
| W6 Ablage | Schritt W6 | Rückstand null | Transport nicht starten | E2E |
| W7 Austritt | Schritt W7 | Modultabellen leer, der andere unverändert | einen Speicher auslassen; ohne Mandantenbedingung löschen | E2E |
| W8 Beenden | Schritt W8 | abgewiesen, keine Verbindung | Beenden ohne Sperre; Vorrat nicht schließen | E2E |
| W9 Wiederanlauf | Schritt W9 | angewendet, einmal erfasst, Betreiberbindung zurückgesetzt | Löscheinträge nicht anwenden; Betreiberbindung nicht an den Restore-Schritt geben | E2E |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-236`, `SPEC-446` Nr. 3 i) | W4, W6, W7 |
| DoD B; `SPEC-125` g), `SPEC-222` Nr. 5 | W9 |
| DoD C; `SPEC-428` | W1, W2, W8 |
| Fitness Function der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-848](../done/slice-848-datenhaltung-und-regelkatalog-der-basiskomposition-herausloesen.md)
  liegt in `done/` (erfüllt); er ergänzt dieselbe Datei um den Start am Altschema.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er ändert nur Testcode und läuft neben
[slice-849](../open/slice-849-test-am-ganzen-als-regel-halten.md),
[slice-850](../in-progress/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) und jedem Baustein. Er
braucht ADR 0253 nicht.

**Rückführungen:**

- `in-progress` → `next`: Ein Schritt zeigt einen Produktfehler; er bekommt einen eigenen Slice, die
  übrigen Schritte bleiben.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Klasse läuft danach länger. §7 nennt ihre Laufzeit vorher und nachher. **Ausgang:** offen bis zur
  Closure.
- Zustände über nebenläufige Worker lassen sich nur abwarten. Jeder Schritt wartet auf einen Zustand in
  der Datenbank, nie auf Zeit. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Name und Beschreibung eines geänderten Falls nennen, was er danach belegt.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
