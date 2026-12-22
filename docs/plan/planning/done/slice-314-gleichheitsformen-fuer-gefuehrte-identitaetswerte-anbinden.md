# Slice slice-314: Gleichheitsformen für geführte Identitätswerte anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-235 · SPEC-236 · SPEC-237 · SPEC-238 · SPEC-356 · SPEC-366 · SPEC-440.

**Verantwortlich:** Codex (Zweig `slice-314`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Geführte pseudonymisierte Attribute schützen ihren tatsächlichen Wert mit den Gleichheitsformen
des Mandanten. Der Guard entscheidet über die registrierten Werte und die im selben Stand gelesene Quelle.

**Abgrenzung**

- [Slice 301](../done/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md) trägt
  Mutationsphase, übrigen Quellschutz und Audit. Die Bindung der Gleichheitsformen steht diesem Slice
  und der Gleichheitsauswahl aus [Slice 305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md) zur Verfügung.
- Vollständige Quellenläufe und ihre legitimen Schreibanlässe gehören nach SPEC-359 Nr. 7 zum IAM-Umfang der Welle 005.
- Der [erfasste Schlüsselbestand](../done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md) ist
  Bestandteil der produktiven Gleichheitsbindung. Reguläre Schreibvorgänge pseudonymisierter Werte trägt
  [Slice 317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die produktive Mandantenbindung verwendet die spezifizierten Gleichheitsformen für die lesbaren
      Schlüssel aus dem erfassten Bestand. Die Fälle tragen eine gespeicherte aktuelle und eine noch lesbare
      frühere Form desselben Werts.
- [x] Der fachliche Guard akzeptiert denselben geführten Wert. Eine Änderung oder Entfernung weist er mit
      `ATTRIBUTE_SOURCE_MANAGED` ab. PostgreSQL belegt Abweisungs-Audit und erhaltenen Fachbestand.
- [x] Fehlende oder nicht lesbare Schlüsselbindung liefert den vorgesehenen Fehler ohne geänderten
      Objektzustand. Antwort, Audit und Diagnose halten Werte und Gleichheitsformen aus der Ausgabe.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security`, Writer, Identity-Guard und Referenzkomposition | Update | Transaktionsgebundene Leseformen und Vergleich. |
| PostgreSQL-Durchstich | Update | Alte/aktuelle Form, Abweisung und unveränderter Bestand. |

Die Komposition bindet die Gleichheitsberechnung an den Schlüsselprovider und den Tresor desselben Mandanten.
Der registrierte Attributmodus bestimmt die Form. Der Vergleich nutzt auch ruhende oder widerrufene lesbare
MAC-Schlüssel. TOKENIZED liest vorhandene Suchschlüssel und Token. Eine Abweichung im Schlüssel- oder Tresorbild
liefert den wertfreien Betriebsfehler. Ein erkannter gleicher Wert gelangt als gespeicherte Form in die
Writer-Vorschau. Der Befehlsdigest bezieht sich weiterhin auf die übergebenen Werte.

Der Vergleich prüft den am gespeicherten Wert oder an seinen Tresorsuchschlüsseln erkennbaren Bestand sowie
den mandantenweit als gebraucht erfassten MAC-Schlüsselbestand nach SPEC-236 Nr. 4 und 5.
[Slice 318](../done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md) liefert dessen persistente Lesebindung.
Die Bindung setzt Schlüsselprovider und Persistenz voraus.
[Slice 280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
führt den Bestand im produktiven Pseudonymisierungslauf nach.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Persistenzadapter liefert die Gleichheitsspeicherung und den Tresor.
Der `Pseudonymizer`-Vertrag steht in SPEC-236. Dieser Slice bindet seine Gleichheitsfunktion für den
Quellschutz vor dem Abschluss von Slice 301.

**Rückführungen**

- `in-progress` → `next`: Die notwendige Schlüssel- oder Vault-Bindung braucht einen eigenen Lieferwert.
- `in-progress` → `open`: Eine gespeicherte zulässige Gleichheitsform ist im registrierten Schema nicht lesbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Drehung des Suchschlüssels könnte einen gleichen geführten Wert wie eine Änderung aussehen lassen.
  **Ausgang:** entfallen. PostgreSQL hält eine gespeicherte frühere Form mit noch lesbarem Schlüssel weiterhin gleich.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Der Guard akzeptiert denselben geführten Wert aus dem gespeicherten
  Schlüsselbestand. Änderung und Entfernung lösen das fachliche Abweisungsereignis aus. Beide
  Wege zu einer neuen Objektversion zählen ein beibehaltenes Tresortoken in ihrer Transaktion.
- **Was ging anders als geplant:** Die Nachschauen ergänzten Fälle für die Übernahme eines
  von der Eingabe ausgelassenen Tokens, für das Rückschreiben und für den Ausfall der Referenzerhöhung.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-09-slice-301-slice-314-code.md) ·
  [Nachschau](../../../reviews/2026-12-09-slice-301-slice-314-code-r2.md) ·
  [Tresorfehler](../../../reviews/2026-12-09-slice-301-slice-314-code-r3.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-314-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Prüfung für das Fortführen eines gespeicherten Tokens beobachtet
  Objektversion und Referenzzahl gemeinsam. Ohne Versionswechsel bleibt auch die Referenzzahl bestehen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-314.md).
- **Folge-Slice:** [Slice 317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
  trägt Pseudonymbildung, Austausch und Entfernung regulär geschriebener Werte.
- **Risiken aus §6:** Die Zustands- und Fehlerproben sind im Verifikationsbericht erfasst.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen die übernommene Schlüsselform und den tatsächlich ausgeführten Quellschutz.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
