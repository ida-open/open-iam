# Slice slice-100: Lücken am LDAP-Verweisteil nach der Nachverifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-501` Nr. 7 a) · `SEC-24` (e) · `SEC-83` · `LDAP-E2E-013` ·
`PSEUDO-E2E-007` · `docs/user/betrieb-rechte-im-ziel.md` · `docs/user/ziele-und-quellen.md`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-100`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Stellen, an denen Zusage und Spezifikation des LDAP-Verweisteils einander nicht decken, haben je Punkt
eine Antwort: eine Fassung, die einander deckt, oder die ausdrückliche Grenze im Wortlaut der Zusage.

Befunde: Verifikation `slice-034` V-4 (N-L-1 bis N-L-4, N-I-2) und V-5; Verifikation `slice-038` L-4 (S1, I3). Ausgang
je Befund: Nachtrag in der Closure-Notiz von `wave-010-durchstich`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung, ob eine gemeinsame Gruppe zweier Mandanten zulässig bleibt (`SPEC-501` Nr. 9) — sie liegt beim
  Operator mit der Annahme von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md); hier gilt der
  Wortlaut der akzeptierten Grenze.
- Code des LDAP-Ziels — es gibt keinen; die Fälle bleiben Szenarien der Spezifikation (Bau: `wave-006-adapter`).
- Eine Prüfung der Schemata gegen die Felder der Sperrliste — eigener Gegenstand, kein Befund dieser Gruppe.

## 2. Definition of Done

- [x] Wortlaut von `SEC-24` (e) deckt sich mit der Zusage. `SPEC-501` Nr. 7 d) (über 1000 Verweise, Feld `references`
      fehlt) und die Boundary-Zeile zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      („Entzug ohne Erlaubnis“) brauchen eine Änderung des Lastenhefts mit Freigabe des Operators; sie liegen bei
      `slice-126`, nicht in diesem Slice (eine Änderung des Lastenhefts ist eine eigene, reviewte Änderung,
      `harness/README.md` §Safety).
- [x] Anwenderdoku `betrieb-rechte-im-ziel.md` Schritt 3 prüft das Hinzufügen eines Werts in der eigenen Basis;
      Pflichtfälle für `referenceSearchBaseDns` (öffnet in der Zielkonfiguration nichts, `SEC-83`, einzelner fehlender
      Schlüssel nach `SPEC-501`) und `accountRef` beim Entfernen allein nach Namen (`LDAP-E2E-013` gegen `SPEC-501`
      Nr. 7 a)).
- [x] N-I-2 (Auflösung ohne eigenes Kriterium) beantwortet: Kriterium oder Begründung, dass keines nötig ist.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-501`, `SEC-24`, `SEC-83`, `LDAP-E2E-013`, `PSEUDO-E2E-007`) | update | Wortlaut und Pflichtfälle nach den drei Liefer-Punkten |
| `spec/lastenheft.md` ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) | update, nur wenn Punkt 1 es verlangt | eigene reviewte Änderung, nicht Nebenprodukt |
| `docs/user/betrieb-rechte-im-ziel.md` | update | Schritt 3 |
| `docs/user/ziele-und-quellen.md` | update | `accountRef` im Audit nur mit früherem DN, nach `SPEC-501` Nr. 7 a) (Review L-2) |

**Stand der Umsetzung (2026-12-03):**

- Geschrieben und auf `main`: `SEC-24` (e) (`4b5a2acb`), `SEC-83` (`1e4a1c8c`), `SPEC-501` Nr. 7 a) mit
  `LDAP-E2E-013` (`8e1afb97`), Anwenderdoku Schritt 3 (`328ca7e1`); `PSEUDO-E2E-007` mit der gleichen Aussage
  wie `SEC-24` (e) (`a967fb4a`). Aus dem Review: Wortlaut von `SEC-24` (e) und `PSEUDO-E2E-007` angeglichen, ein Fall
  mit Entzug neben einem der drei Verstöße ergänzt, `valueRef` ohne früheren DN nach dem Attribut gefasst,
  Anwenderdoku `ziele-und-quellen.md` zu `accountRef` nachgezogen.
- Offen, Lastenheft-Änderung nötig: N-L-2 (Boundary „Entzug ohne Erlaubnis“ in
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) und N-L-3 (Audit über der Höchstzahl in
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h)). Träger ist
  [slice-126](../in-progress/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md); `SPEC-501` Nr. 7 d)
  bleibt bis dahin unverändert.
- N-I-2: entschieden, kein eigenes Kriterium. Beleg und Begründung: Closure-Notiz (§7), sie nennt auch die Anfrage der
  Freigabe und die Antwort des Architects.

## 4. Trigger

**Start** (`next` → `in-progress`): kein Hindernis; ein Lauf an `spec/specification.md` zur Zeit.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Punkt 1 verlangt eine Änderung des Lastenhefts, die der Operator vorab freigeben
  muss — der Punkt geht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Die Antwort auf N-I-2 hängt an der Entscheidung des Operators zu
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Korrektur der Pflichtfälle öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei
  Closure.
- Lastenheft-Freigabe: N-L-2 und N-L-3 brauchen eine Änderung des Lastenhefts — **Ausgang:** weiter offen, Träger:
  [slice-126](../in-progress/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md)
  (Entscheidung des Operators zu N-L-2/N-L-3, danach Lastenheft-Änderung als eigene reviewte Änderung).

## 7. Closure-Notiz

**Ergebnis.** `SEC-24` (e), `PSEUDO-E2E-007`, `SEC-83`, `SPEC-501` Nr. 7 a) mit `LDAP-E2E-013` und die Anwenderdoku
(`betrieb-rechte-im-ziel.md` Schritt 3, `ziele-und-quellen.md`) decken sich mit der Zusage; N-I-2 ist beantwortet. Das
Lastenheft ist nicht geändert; N-L-2 und N-L-3 liegen bei `slice-126`. Geliefert in `4b5a2acb`, `1e4a1c8c`, `8e1afb97`,
`328ca7e1`, `a967fb4a` und den Einarbeitungen des Reviews `1367a146`, `d1c638f0`, `491d008d`, `d35ce814`.

**Belege:** [Review](../../../reviews/2026-12-03-slice-100.md) (w3; 0 HIGH, 2 MEDIUM, 5 LOW, 3 INFO),
[Verifikation](../../../reviews/2026-12-03-slice-100-verifikation.md) (w1, Stand `283af842`; 0 HIGH, 0 MEDIUM, 2 LOW,
3 INFO; sie liest die drei Spec-Commits nach dem Review als zweiter Leser ohne Befund). Alle LOW des Reviews und der
Verifikation sind eingearbeitet. `make docs-check` und `make gates` fuhr der Closure-Lauf, beide grün.

**Die zwei MEDIUM des Reviews.**

- M-1 (DoD-Zeile 1 sagte Deckung für Stellen zu, die `slice-126` trägt): DoD-Zeile 1 angeglichen, Träger `slice-126`.
- M-2 (Zweig „mit Entzug“ im Orakel ohne Fall im Aufbau): Fall mit Entzug neben einem der drei Verstöße ergänzt, nach
  Entscheidung des Architects (w1); die Verifikation las ihn gegen (`491d008d`).

**N-I-2 (Verifikation L-1).** Architect-Entscheidung vom 2026-12-03 (w1): kein eigenes Kriterium. Begründung: die Zusage
steht in [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (der Entzug braucht die Auflösung allein
zum Adressieren, zum Bestimmen zurückzunehmender Werte und für Pflichtfelder) und in der Boundary-Zeile von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) („kein neuer Wert wird geschrieben, und jede
Rückführung ist auditiert“); ein weiteres Kriterium wäre eine zweite Quelle für dieselbe Aussage. Beleg: Wortlaut der
Nachricht des Architects auf dem Kanal der Maschinen, hier zusammengefasst.

**Akzeptiertes Negativ.** N-1 der Verifikation: bei `SEC-83` ist der Zeitpunkt, zu dem der Connector die Schlüssel in
`settings` abweist, nicht festgelegt. I-2 des Reviews: der Pflichtfall zur Zielkonfiguration folgt aus „unbekannter
Schlüssel“; `SPEC-453` Nr. 3 nennt die beiden Schlüssel nicht. Beides ist INFO, ohne Folge in diesem Slice.

**Lerneintrag (gezählt, nicht verkörpert; benannte Spec-Lücke N-L-2/N-L-3 mit Träger `slice-126`).**
(a) Nennt ein Orakel einen Zweig, führt der Aufbau im selben Commit den Fall dazu (Review M-2). (b) „Derselbe
Wortlaut“ an zwei Stellen steht im Plan erst nach dem Abgleich (Review L-1). (c) Eine Korrektur der Pflichtfälle zieht
die Anwenderdoku und die Randform mit (Review L-2, L-3). Verkörpert ist nichts, deshalb steht kein Feld `liegt in`.

**Beobachtungs-Register.** Beleg `evidence/slice-100.md` in `BEO-ALL/dod-sagt-ungebautes-zu` (M-1),
`BEO-ALL/zusage-ohne-prueffall` (M-2), `BEO-ALL/korrektur-erzeugt-neue-luecke` (M-2, L-2, L-3),
`BEO-ALL/uebergebener-befund-ohne-traeger` (L-5), `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Verifikation L-2) und
`BEO-ALL/spec-commit-nach-dem-review` (die Regel trug: zweiter Leser w1). Keine neue Klasse; ein Zähler ist nicht
gesetzt. Erreichte Schwelle: alle sechs Klassen liegen über 3× und stehen auf `verkörpert`; ob das Wiederauftreten
eine Regel schärft, entscheidet nicht diese Notiz.

**Folge-Slices.** Keiner neu. N-L-2 und N-L-3 trägt
[slice-126](../in-progress/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md). **Carveouts:** keine.

**Validation:** n/a, der Slice ändert Spezifikation und Anwenderdoku eines Ziels, das es als Code nicht gibt; ein
End-Nutzer-Wert, gegen den sich die Fälle prüfen ließen, entsteht erst mit dem Bau (`wave-006-adapter`).

**Risiken aus §6.**

- Eine Korrektur der Pflichtfälle öffnet eine neue Lücke: *eingetreten*. Review M-2, L-2 und L-3 waren Folgen der
  Korrekturen zu V-4/V-5; alle drei sind im Slice behoben, der Beleg liegt im Register
  (`BEO-ALL/korrektur-erzeugt-neue-luecke`), ein Folge-Slice ist nicht nötig.
- Lastenheft-Freigabe (N-L-2: [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); N-L-3:
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h)): *weiter offen*; Träger
  [slice-126](../in-progress/slice-126-lastenheft-aenderung-vorbehalt-lh-fa-50-audit-lh-fa-29-h.md), Entscheidung des
  Operators, danach die Änderung des Lastenhefts als eigene, reviewte Änderung.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
