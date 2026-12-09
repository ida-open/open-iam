# Slice slice-293: Daten gewöhnlicher Objekte beim Löschen bereinigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).

**Berührte Spec-Stellen:** SPEC-125 d) und f) · SPEC-240 Nr. 1 · SPEC-386 Nr. 9 a) ·
SPEC-440 Nr. 2 · SPEC-443 Nr. 7 und 8.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Beim Löschen eines gewöhnlichen Objekts räumt der gebundene Kern im Lösch-Commit seine
Versionsdaten, Gleichheitsformen, Tresorreferenzen, Neuberechnungsdaten und betroffenen Befehlsdigests auf.
Die Operation und die Rechteprüfung kommen aus
[Slice 181](../in-progress/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md).

- Fachliche Folgezustände von Identitäten, Zielkonten und Provisionierungsaufträgen gehören zu
  [wave-005-iam](../in-progress/roadmap.md#nächste-wellen), weil deren zuständige Module die Aufträge und
  Beziehungen besitzen.
- Die Wiederanwendung nach Restore folgt SPEC-125 g) und den Initialisierungsfällen. Der Löschpfad dieses Slice
  verwendet die bestehende Ablagebindung und stellt die lokale Bereinigung als transaktionalen Schritt bereit.

## 2. Definition of Done

- [ ] Der produktive Löschpfad gibt vor dem Entfernen der Historie jedes darin gehaltene Token einmal je
      Referenz frei, entfernt die Gleichheitsformen und bereinigt die Vermerke und wartenden Kerndaten des Objekts.
- [ ] Die Transaktion entfernt die Digests der Befehle mit Werten dieses Objekts. Der Löschbefehl selbst bleibt,
      soweit berechtigt, wiederholbar. Dieselbe Kennung einer bereinigten Aufzeichnung ergibt
      `COMMAND_ID_CONFLICT`. Löschung, Audit, Löschprotokoll und neues Ereignis sind atomar.
- [ ] PostgreSQL belegt den Kernanteil von E2E-011 mit synthetischen Personendaten, einem noch geteilten Token
      und einer bereits bestehenden Outbox-Zeile. Die Gegenprobe erzwingt nach der Bereinigung einen Fehler
      und prüft nach dem Rollback denselben Ausgangsstand sowie die erfolgreiche Wiederholung.
- [ ] `make gates` und die drei Durchstichtests auf geprüftem Stand grün.
- [ ] Unabhängiger Review und Verifikation unter `docs/reviews/` belegt.
- [ ] Betroffene Verträge und Sensorbindung nachgezogen.
- [ ] Closure-Notiz mit Steering-Loop-Eintrag, Registersichtung und Risikoausgängen liegt vor.
- [ ] Die Wellen-Closure prüft Anker-, Folge-Slice- und Register-Paarung.

## 3. Plan (vor Code)

| Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, Löschpfad und `ObjectWriter` | ergänzen | Historische Referenzen in derselben Transaktion als letzte Vorbedingung der Löschung lesen. |
| Bestehende Ports und Adapter | anbinden | `CommandStore.dropDigests`, `RecalculationInputStore.removeOpenCauses`, `PseudonymVault.release` und vorhandene Löschprotokoll-Bindung wiederverwenden. |
| Referenzanwendung, Sensorbeschreibung und Prüfaufbau | ergänzen | Vorgänge mit realem PostgreSQL, unverändertem alten Ereignis und einem konkurrierend gehaltenen Token belegen. |

Vor der Implementierung klären, welche wartenden Kerndatensätze eigene Werte oder Tokenreferenzen tragen.
Adapter-spezifische Datenzugriffe bleiben hinter den vorhandenen Ports oder einem fachlichen Speichervertrag.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice 181 ist integriert. Die vorhandenen Verträge für Historien,
Tresor und Neuberechnungsdaten erlauben, sämtliche Bereinigungen vor dem Lösch-Commit auszuführen.

- `in-progress` → `next`: Die Tresor- oder Auftragsbindung braucht einen vorgelagerten, einzeln lieferbaren Schritt.
- `in-progress` → `open`: Das Schreiben oder Lesen der gespeicherten Referenzen ist ungeklärt.

## 5. Closure-Trigger

Der in PostgreSQL gebundene Kern erfüllt die drei Lieferpunkte. Gate, Durchstiche und Verifikationsbericht
führen den geprüften Stand. Die Closure-Notiz verankert Beobachtungen und die Träger fachlicher Restpflichten.

## 6. Risiken und offene Punkte

- Die Historie kann dasselbe Token in mehreren Versionen und mehreren Objekten referenzieren. Der Fall
  unterscheidet die Freigabe je Referenz vom endgültigen Entfernen bei Zähler null.
- Der Command-Digest darf nur entfallen, wenn tatsächlich Werte des gelöschten Objekts eingingen. Ein Wertbefehl
  und der Löschbefehl selbst werden getrennt wiederholt.
- Ausgelöste Nebenwirkungen müssen mit der Löschung zurückrollen. Ein Fehler im letzten Schreibschritt prüft
  die veränderten Speicher gemeinsam.

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Der Slice verbindet Objektkern, Pseudonymisierung und getriebene
Speicher über deren vorhandene Verträge. Die Default-Deklaration unter
[`harness/conventions.md`](../../../../harness/conventions.md#modus-deklaration-pro-sub-area) gilt für
alle berührten Sub-Areas (GF).

**Vorgelagert — offene Beobachtungen sichten:** Der Gegenfall ergänzt die vorhandene Beobachtung
[`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-287.md)
um die konkrete Transaktionsprobe, falls der Review eine unbelegte tragende Stelle findet.
