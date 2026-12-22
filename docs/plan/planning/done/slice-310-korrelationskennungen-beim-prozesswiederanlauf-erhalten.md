# Slice slice-310: Korrelationskennungen über einen Prozesswiederanlauf erhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** SPEC-042 · SPEC-085 · SPEC-429 · SPEC-454 · SPEC-462 · SPEC-494.

**Verantwortlich:** Codex (Zweig `slice-310`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess kann mit derselben gespeicherten Korrelationskennung nach Neuinitialisierung
weiter auf sein Ereignis warten, auch wenn die neue Einstellung diese Kennung für neue Aufrufe abweist.

**Abgrenzung**

- [Slice 062](../done/slice-062-pruefungen-von-kern-und-regelpaket.md) trägt die Installationsform
  an den neuen Aufrufen. Dieser Slice verbindet die Formgrenze mit dem produktiven Prozesswiederanlauf.
- Paketstand, Ereignisauslöser und reguläres Warten folgen dem produktiven Prozessport aus
  [Slice 278](../done/slice-278-produktive-prozessports-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] E2E-046 belegt die zulässigen und unzulässigen Installationswerte und Aufrufformen am Produktaufbau.
      Bei erfolgreichem Aufruf tragen Ereignis, Audit und wartende Instanz die Kennung buchstabengenau.
      Formfehler eines neuen Aufrufs erreichen weder Fachschreiben noch Audit, Outbox oder Log mit Eingabewert.
- [x] Mit konfigurierter Token-Grenze startet ein Prozess mit passender Token-Kennung. Derselbe Datenbestand
      wird ohne die Einstellung neu initialisiert. Das erwartete Ereignis schließt die wartende Instanz ab,
      während ein neuer Aufruf mit diesem Token an der Formprüfung endet.
- [x] Die erwartete Nachricht für eine UUID in Großschreibung erfüllt die Instanz erst in derselben
      Schreibweise. Der Fall beobachtet davor die unveränderte wartende Instanz. Empfangene und gespeicherte
      Kennungen und `ProcessExecutionRef` folgen der installationsunabhängigen Form nach SPEC-042 h).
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
| PostgreSQL-Durchstich | Update | E2E-046 am Objektport, Brokereingang und Prozessport. |
| Harness-Sensor | Update | Bindung des Neustartfalls an den PostgreSQL-Durchstich. |

Die Referenzkomposition bindet die Produktpfade mit einem neutralen registrierten Fachtyp.
Die lokale Komposition speichert den
erwarteten Treffer beim regulären Objekt-Update. Die neue Komposition weckt dieselbe Instanz über
die gespeicherte Vormerkung und verbraucht den Treffer am Prozessport. Im Brokerprofil bleibt das
Änderungsereignis mit seinem Outbox-Prüfwert in PostgreSQL. Die neue Komposition verarbeitet die
unveränderte Nachricht am regulären Broker-Port. Der simulierte Prozess-Adapter beobachtet in beiden
Fällen die Referenz der gespeicherten WAKE-Vormerkung.
Formfehler eines neuen Aufrufs müssen vor der ersten ausgeliehenen Verbindung auftreten.
Die lokalen und die brokergebundenen Fälle prüfen die zulässigen UUID-Schreibweisen und die
Zeichengrenzen des Tokens. Die Installationsfehler werden vor der ersten ausgeliehenen Verbindung
abgewiesen. Das Produktprofil verwendet in diesen Fällen einen Command, dessen Kennung der
Sicherheitskontext trägt. Die Laufzeitpfade weiterer Driving Ports haben ihre eigenen Fallträger.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 278 liefert im Produktaufbau den Prozess mit Warteereignis.
Die installierbare Korrelationsform aus Slice 062 ist für neue Aufrufe bindbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine allgemeine Aufrufformprüfung könnte nach der Neuinitialisierung auch gespeicherte Kennungen zurückweisen.
  **Ausgang:** entfallen. Beide Referenzpfade konsumieren die gespeicherte Kennung nach Neuinitialisierung.
- Die Umwandlung einer UUID könnte ein Ereignis mit abweichender Schreibung annehmen.
  **Ausgang:** entfallen. Die Instanz wartet bei abweichender Schreibung und schließt erst bei gleicher Zeichenfolge
  ab.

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

- **Was hat funktioniert:** Die Referenzkomposition verarbeitet die gespeicherte Korrelationskennung nach
  Neuinitialisierung unter der UUID-Standardeinstellung. Die fünf PostgreSQL-Fälle beobachten Eingabegrenze,
  lokale Wiederaufnahme, Brokereingang und die exakte Schreibweise beim Ereignisvergleich.
- **Was ging anders als geplant:** Der gemeinsame Lauf zeigte, dass der Test eine fremde Identity-Pflichtbindung
  voraussetzte. Der Fall arbeitet mit einem registrierten Fachtyp und verwendet allein dessen Namensattribut.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-09-slice-310-code.md) ·
  [Lokale Wiederaufnahme](../../../reviews/2026-12-09-slice-310-code-r2.md) ·
  [Registrierter Testtyp](../../../reviews/2026-12-09-slice-310-code-r3.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-310-verifikation.md).
- **Steering-Loop-Eintrag:** Dieselbe PostgreSQL-Instanz über den Komponentenwechsel öffnen und gespeicherte
  Kennung, Ausführungsreferenz und konsumierte Ereigniskennung vor und nach dem Wechsel beobachten.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-310.md).
- **Folge-Nachweis:** Die formalen Laufzeitprofile gehören zu M4 der [Kernwelle](../wave-004-kern.md).
  Die vollständige Pseudonym-Writer-Bindung trägt
  [Slice 317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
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
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
