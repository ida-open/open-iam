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

**Verantwortlich:** Codex (Zweig `slice-293`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** Beim Löschen eines gewöhnlichen Objekts räumt der gebundene Kern im Lösch-Commit seine
Versionsdaten, Gleichheitsformen, Tresorreferenzen und Neuberechnungsdaten auf. Die Operation,
Rechteprüfung und der atomare Entzug werttragender Befehlsdigests kommen aus
[Slice 181](../done/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md).

- Fachliche Folgezustände von Identitäten, Zielkonten und Provisionierungsaufträgen gehören zu
  [wave-005-iam](../in-progress/roadmap.md#nächste-wellen), weil deren zuständige Module die Aufträge und
  Beziehungen besitzen.
- Die Wiederanwendung nach Restore folgt SPEC-125 g) und den Initialisierungsfällen. Der Löschpfad dieses Slice
  verwendet die bestehende Ablagebindung und stellt die lokale Bereinigung als transaktionalen Schritt bereit.

## 2. Definition of Done

- [x] Der produktive Löschpfad gibt vor dem Entfernen der Historie jedes darin gehaltene Token einmal je
      Referenz frei. Er entfernt die Gleichheitsformen, offenen Urheber und Vermerke samt Basiswerten des Objekts.
- [x] Die erweiterte Bereinigung bleibt atomar mit Audit, Löschprotokoll, neuem Ereignis und dem vorhandenen
      Digest-Entzug. Der bestehende Löschbefehl bleibt soweit berechtigt wiederholbar. Ein Altbefehl mit Werten
      des gelöschten Objekts ergibt weiter `COMMAND_ID_CONFLICT`.
- [x] PostgreSQL belegt den Kernanteil von E2E-011 mit synthetischen Personendaten, einem noch geteilten Token
      und einer bereits bestehenden Outbox-Zeile. Die Gegenprobe erzwingt nach der Bereinigung einen Fehler
      und prüft nach dem Rollback denselben Ausgangsstand sowie die erfolgreiche Wiederholung.
      Eine Sperrprobe beobachtet die gemeinsame Reihenfolge bei Löschung und Abschluss für verschiedene Objekte.
- [x] `make gates` und die drei Durchstichtests auf geprüftem Stand grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/` belegt.
- [x] Betroffene Verträge und Sensorbindung nachgezogen.
- [x] Closure-Notiz mit Steering-Loop-Eintrag, Registersichtung und Risikoausgängen liegt vor.
- [ ] Die Wellen-Closure prüft Anker-, Folge-Slice- und Register-Paarung.

## 3. Plan (vor Code)

| Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, Löschpfad | ergänzen | Historische Token je Version und Attributkontext vor Entfernen der Historie freigeben. |
| Neuberechnung und PostgreSQL | ergänzen | Eigene offene Urheber in der Sperrfolge des Abschlusspfads entfernen, Vermerke über Versionsvergleich entfernen. |
| Referenzkompositionen und Durchstich | ergänzen | Gebundenen Tresor, geteilte und letzte Referenz und Rollback am Audit-Append über PostgreSQL belegen. |

`RecalculationJob` speichert Stand, Lease, Kennungen und Urheber. Laufende und wartende wertfreie
Aufträge schließen nach Löschung ihres Zielobjekts im Worker ohne Rückschreiben ab.
`OpenInputCause` speichert Kennungen und Urheber, `RecalculationBlock` zusätzlich den letzten
bestimmten Wert in `baseline`. Die Löschung entfernt die eigenen offenen Urheber und Vermerke samt Baseline.
Werttragende IAM-Zielaufträge liegen im Zuständigkeitsbereich von Wave 005. Die Berechnungsstandmarker
aus [Slice 286](../in-progress/slice-286-vorrang-von-berechnungsstaenden-sichern.md) tragen eine eigene Speicherbindung
mit dem Löschpfad dieses Slice als Anschluss für ihre Entfernung.

Nach Objekt- und Relationsprüfung werden `T1`-Verweise nach Attributkennung und Token sortiert,
mit einer Freigabe je gespeicherter Referenz. `D1`-Formen und deren Gleichheitstabellen gehören
zum Objektspeicher. Eine fehlende Tresorbindung blockiert historische `T1`-Referenzen.
Der Audit-Fehlerfall prüft Historie, Formen, Tresorzähler, Neuberechnungsdaten, alte Outbox,
neues Ereignis, Löschprotokoll und Befehlsdigests in derselben PostgreSQL-Transaktion.
Für die Sperrprobe hängt derselbe Auftrag für Objekt B an zwei Urhebern von Objekt A. Eine dritte Transaktion
hält die spätere Zeile. Die Löschung von A hält dabei bereits die frühere, an der der Worker von B wartet.
PostgreSQL meldet beide Wartebeziehungen vor der Freigabe der späteren Zeile.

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
  **Ausgang: entfallen.**
  PostgreSQL belegt Freigaben pro Version, einen verbleibenden geteilten Verweis und den Zähler null.
- Die zusätzliche Bereinigung kann mit dem vorhandenen Digest-Entzug überlappen. Der Gegenfall verwendet
  den Wertbefehl erneut und prüft, dass der Löschbefehl selbst wiederholbar bleibt.
  **Ausgang: entfallen.**
  Der Nachweis unterscheidet den Konflikt des Wertbefehls von der wiederholbaren Löschung.
- Ausgelöste Nebenwirkungen müssen mit der Löschung zurückrollen. Ein Fehler im letzten Schreibschritt prüft
  die veränderten Speicher gemeinsam.
  **Ausgang: entfallen.**
  Zwei getrennte Fehlerfälle belegen den Rollback bis zur letzten Audit-Operation und die Wiederholung.

## 7. Closure-Notiz

- **Prüfstand:** `ba8ca8ee` bestand das Vollgate und die drei Durchstiche. Der PostgreSQL-Nachweis
  beobachtet Rollback nach Tresor- und Auditfehlern, den regulären Workerabschluss eines wertfreien
  Auftrags und die Konkurrenz zwischen Löschung und Workerabschlusstransaktion.
- **Was hat funktioniert:** Der Lösch-Commit gibt jede gezählte historische Tresorreferenz frei,
  entfernt Historie, Gleichheitsformen, offene Urheber und Baselines und erhält die atomare Bindung
  von Digest-Entzug, Löschprotokoll, Ereignis und Audit. Ein anderswo genutztes Token bleibt bestehen.
- **Was ging anders als geplant:** Für den gleichzeitigen Workerabschluss reichen sequenzielle Fälle
  mit getrennten Transaktionen nicht aus. Die Zusatzprobe beobachtet beide PostgreSQL-Wartekanten und
  kontrolliert die erste Urheberzeile mit `NOWAIT`.
- **Steering-Loop-Eintrag:** Eine Behauptung über Mehrzeilensperren braucht eine Probe, die die zuerst
  gehaltene und die wartende Zeile am realen Datenspeicher jeweils beobachtet.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-293-code.md),
  [Nachschau](../../../reviews/2026-12-09-slice-293-code-r2.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-293-verifikation.md).
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-293.md).
- **Fachliche Folgearbeit:** Laufende Ziel- und Identitätsfolgen bleiben bei Wave 005. Die Löschprobe für
  den Berechnungsstandmarker gehört zum Kandidaten von Slice 286.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Der Slice verbindet Objektkern, Pseudonymisierung und getriebene
Speicher über deren vorhandene Verträge. Die Default-Deklaration unter
[`harness/conventions.md`](../../../../harness/conventions.md#modus-deklaration-pro-sub-area) gilt für
alle berührten Sub-Areas (GF).

**Vorgelagert — offene Beobachtungen sichten:** Der Gegenfall ergänzt die vorhandene Beobachtung
[`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-287.md)
um die konkrete Transaktionsprobe, falls der Review eine unbelegte tragende Stelle findet.
