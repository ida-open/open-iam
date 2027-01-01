# Slice slice-731: Löschen eines Objekts mit fremden Objekten darin festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) (Fremdbestand
bleibt unverändert) und i) (nicht sicher Ausführbares wird abgewiesen) ·
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md) (Löschfreigabe),
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Beleg des Leserechts),
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) (Teile und Leserecht)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 1 (Klasse) · `SPEC-678` Nr. 1 („Unbeteiligtes bleibt unverändert“) und
Nr. 2 · `SPEC-682` Nr. 2 · je nach Ergebnis `SPEC-681`. Gelesen und nicht geändert: `SPEC-677` Nr. 2 e).

**Verantwortlich:** —

**Autor:** Claude (Planner, nach Vorlage des Architects). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Löscht ein Connector ein Objekt, in dem andere eigenständige Objekte liegen, gehen fremde mit verloren, auch
solche, die er nicht sieht oder die nach dem Lesen hinzukommen. Zu entscheiden ist, wann ein solches `DELETE` als
nachgewiesen gilt, etwa allein, wenn das Ziel es ablehnt, solange andere Objekte darin liegen, und welcher Vertragsfall
das prüft. Der Slice ist abgeschlossen, bevor ein Connector `DELETE` für eine solche Klasse beschreibt.

**Art:** Festlegung in der Spezifikation, dazu eine ADR bei Architekturwirkung. Kein Code.

**Herkunft:** Review
[Entwurf im Ziel, den andere übernehmen können](../../../reviews/2026-12-24-spec-entwurf-im-ziel-review.md), E-4. Anlass
ist eine Messung von Open NET: Das Löschen eines Filters nahm einen verborgenen Eintrag mit.

**Befund am Text:** `PTC-CT-23` nimmt `DELETE` aus. „Unbeteiligtes bleibt unverändert“ nimmt `DELETE` ebenfalls aus und
spricht sonst allein über die Ressource selbst. `SPEC-677` Nr. 2 e) regelt eine Ressource, die selbst fremd ist. Kein
Satz und kein Fall nennt Objekte darin.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen, die im Ziel als Entwurf liegen, den andere übernehmen können — geregelt in `SPEC-678`
  Nr. 1; den Vertragsfall baut [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md).
- Nicht deklarierter Inhalt der Ressource selbst (`undeclared`) — geregelt: Er geht mit der Ressource verloren.
- Bau eines Connectors, des Vertragsfalls und der Folge in der Bibliothek — dieser Slice trägt sie nur in die Pläne ein;
  gebaut wird dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Festlegung:** `SPEC-678` sagt, wann ein `DELETE` für eine Klasse nachgewiesen ist, deren Objekte andere
      enthalten können, und welches Ergebnis sonst gilt. Jede Frage aus §3 hat genau einen Ausgang.
- [ ] **Vertragsfall:** Ein Fall in `SPEC-682` Nr. 2 prüft fremde Objekte darin, sichtbar, verborgen und nach dem Lesen
      hinzugekommen: Sie bestehen weiter, und das Ergebnis ist nie `APPLIED`. Er nennt die roten Mutationen: löscht ohne
      Prüfung; prüft allein vor dem Lesen; hält Verborgenes für abwesend.
- [ ] **Träger:** §3 von [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) führt die Folge ohne
      Nachweis (kein Aufruf, Ergebnis nach der Festlegung) mit roter Mutation. Den Vertragsfall am Testkit der
      Connectoren führt [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) neben `PTC-CT-23`;
      liegt der schon in `in-progress/` oder `done/`, führt ihn ein eigener Slice, der vor slice-666 fertig ist.

### Abnahme- und Closure-Pflichten

- [ ] Spec-Review von Entwurf und ADR (`Proposed`) gemeinsam vor der Annahme, Report unter `docs/reviews/`
      (`.harness/skills/reviewer.md`), kein Self-Review; danach unabhängige Verifikation der DoD.
- [ ] `make docs-check-host` grün; ändert der Diff mehr als Dokumente, `make gates`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `SPEC-675` Nr. 1, `SPEC-678` Nr. 1 und 2 | update | Klasse mit anderen Objekten darin, Nachweis und Ergebnis ohne ihn |
| `spec/specification.md`, `SPEC-682` Nr. 2 | update | Vertragsfall, nächste freie Kennung `PTC-CT-*` |
| `spec/specification.md`, `SPEC-681` | update, falls betroffen | Bedeutung des Ergebniscodes |
| `spec/specification.md`, Historie | update | Zeile zur Änderung |
| `docs/plan/adr/` samt Index | neu, bei Architekturwirkung | Entscheidung mit Alternativen, Fitness Function und Trigger |
| §3 von slice-666 und slice-681 oder ein neuer Slice in `open/` | update oder neu | Träger der Folge und des Vertragsfalls |
| `docs/reviews/` | neu | Spec-Review und Verifikation |

**Offene Fragen.** Der Architect klärt sie zuerst; die Empfehlung ist keine Entscheidung.

| Frage | Optionen |
|---|---|
| Wann ist `DELETE` für eine Klasse nachgewiesen, deren Objekte andere enthalten können? | (1) allein, wenn das Ziel es ablehnt, solange andere Objekte darin liegen; (2) auch, wenn eine Sperre jedes Hinzukommen ausschließt und belegt ist, dass der Connector jedes enthaltene Objekt sieht; (3) nie |
| Was ist ein eigenständiges Objekt darin, was bloßer Inhalt? | Zu trennen von `undeclared`: Nicht deklarierter Inhalt der Ressource geht mit ihr verloren, das bleibt so |
| Was gilt für eigene Objekte darin, die noch einen Bedarf haben? | Abweisen wie bei fremden oder eigene Regel |
| Welches Ergebnis hat die Abweisung? | Vorhandenen Code verwenden; ein neuer ist gegen `SPEC-681` und `SPEC-678` Nr. 2 zu halten |
| Fachdomäne `iam` | Prüfen, ob ein geplantes Ziel beim Löschen eines Kontos andere Objekte mitnimmt; Ausgang nennen, auch wenn er „nicht betroffen“ lautet |

**Empfehlung:** Option (1) und (2) der ersten Frage. (1) hält ohne eigene Prüfung des Connectors auch das Hinzukommen
ab. (2) lässt Ziele zu, die nur mit Sperre schreiben, und stützt sich auf den schon geregelten Beleg des Leserechts.

**Zustandsraum** (Fragen an die Festlegung, keine Antworten):

| Dimension | Stände |
|---|---|
| Objekt darin | keines · fremd · eigen mit Bedarf · eigen ohne Bedarf |
| Sichtbarkeit für das Konto | gezeigt · verschwiegen · Lesen abgewiesen |
| Zeitpunkt | vor dem Lesen vorhanden · zwischen Lesen und Löschen hinzugekommen |
| Verhalten des Ziels | lehnt ab, solange etwas darin liegt · löscht alles mit · Sperre schließt Hinzukommen aus · keine solche Sperre |

Zu bilden sind mindestens Objekt × Sichtbarkeit und Zeitpunkt × Verhalten. Der Architect schreibt die Zellen mit
Ausgang und roter Mutation vor der Normänderung hierher und streicht eine allein mit Grund.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat die Arbeit an diesem Slice freigegeben (am 2026-12-24 ist er nur
angelegt), der Architect hat zu jeder offenen Frage aus §3 einen Vorschlag mit Begründung eingetragen, und kein Slice in
`in-progress/` führt eine der berührten Spec-Stellen in seiner Datei-Tabelle als Änderung. Auf einen Bau-Slice wartet er
nicht.

**Bindung nach außen:** in `done/`, bevor
[slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) beginnt. Bis dahin sendet die Bibliothek kein
`DELETE` ([slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) §3, Zeile „Kein Löschen im Ziel
bis slice-666“). Für Connectoren anderer Repositories gilt die Bedingung aus dem Ziel.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung ändert eine Signatur in
  `blf-provisioning-api`; dann trennt der Planner Festlegung und Bau.
- `in-progress` → `open` (blockiert): Die Festlegung verlangt eine Änderung am Lastenheft, und der Nutzer hat darüber
  noch nicht entschieden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Festlegung steht auf `main`, eine nötige ADR ist `Accepted`, die Träger führen Folge und Vertragsfall, Spec-Review
und Verifikation liegen vor, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zur Festlegung hält kein Fall eine andere Fachdomäne davon ab, `DELETE` für eine solche Klasse freizugeben; die
  Spezifikation sagt dazu nichts. — **Ausgang:** offen bis zur Closure.
- Ziele, die weder ablehnen noch sperren, können solche Objekte dann nicht löschen; ein Entzug, der das Löschen braucht,
  bleibt dort offen. — **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Bei der Closure ausfüllen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` ist
verwandt: Auch hier hängt eine Zusage an ungenanntem Verhalten des Ziels. Ob dieser Fall als Beleg zählt, entscheidet
die Closure.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
