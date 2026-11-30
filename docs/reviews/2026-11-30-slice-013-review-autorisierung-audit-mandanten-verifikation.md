# Verifikationsbericht: slice-013-review-autorisierung-audit-mandanten — 2026-11-30

**Rolle:** Verifier (DoD- und Entscheidungs-Konformität, Plan gegen Diff). Kein Review.

**Gegenstand:** nicht festgeschriebener Arbeitsbaum über `ab8cdcd` auf `main`: `git diff` (28 Dateien) und die
unversionierten Dateien (fünf Berichte, `slice-024` bis `slice-029`, `docs/plan/adr/belege/0029/`).

**Eingang:** Slice-Plan, die fünf Berichte vom 2026-11-30, `AGENTS.md`, `harness/README.md`, `harness/conventions.md`
samt MR-001, MR-004 und MR-005, Leitfaden Version 4, Baseline `v7.0.0`. Sensor-Belege des Implementers liegen nicht
als Artefakt vor; die Sensoren sind selbst gefahren.

**Freigaben laut Auftraggeber dieses Laufs** (im Gespräch, nicht von mir prüfbar): nicht teilen trotz ungelesener ADRs
und Belege; die Entscheidungen zu H-2, H-3, H-4, H-7, F2-H-1 bis F2-H-3; Token-Schlüssel in der Voreinstellung 3000 Bit,
je Aussteller bis 2048; Audit-Ausnahmen der Gleichheitsabfrage; verlängerbare Aufbewahrung; Voraussetzung neuer
Schlüssel (NS-H-1); Audit der Installation bei Abweisung am Aussteller (NS-M-5). Die Festlegungen des Bearbeiters sind
nicht bestätigt.

## Definition of Done

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| 1 je Anforderung Befund oder Negativbefund | bestätigt | erster Bericht §„Je Kennung“: alle acht Anforderungen aus §Bezug; Folgelauf §„Je Stelle“ ergänzt |
| 2 HIGH behoben; MEDIUM behoben oder begründet verschoben | **HIGH bestätigt, MEDIUM noch nicht** | HIGH: Tabelle unten und Nachschauen. NS2-M-1 bis M-3 und NS3-M-1, M-2 liegen in `slice-028` und `slice-029` (`open/`, ohne Welle); die verlangte Begründung in der Closure-Notiz fehlt |
| 3 Bericht der Nachschau | bestätigt | `…-nachschau.md`, `-nachschau-2.md`, `-nachschau-3.md`; letzte ohne offenes HIGH |
| 4 `make gates` grün | bestätigt | selbst gefahren, Exit 0 (§Sensoren) |
| 5 Review, Report liegt vor | bestätigt | erster Bericht und Folgelauf; die Trennung der Kontexte ist aus den Artefakten nicht nachweisbar |
| 6 Doku-Update `docs/user/` | **bestätigt mit einem Mangel** | zehn Dateien und `docs/referenzanwendung/` nachgezogen; eine Stelle sagt weniger als die Spezifikation (V-2) |
| 7 Closure-Notiz mit Lerneintrag | nicht erfüllt | §7: alle Zeilen „offen bis zur Closure“ |
| 8 Beobachtungs-Register | nicht erfüllt | kein `evidence/slice-013.md` unter `observations/BEO-ALL/` |
| 9 Risiken mit Ausgang | nicht erfüllt | beide Zeilen in §6 „bei Closure“ |
| 10 Drei Paarungen | nicht fällig | Repo mit Wellen: Träger ist die Welle-Closure |

## Stichprobe der als behoben gemeldeten HIGH

| Finding | Im Text |
|---|---|
| H-1 | `SPEC-191`, `SPEC-192`; `SEC-13` (h) |
| H-2 | `SPEC-123` e), Aktion `AUDIT_CHAIN_REMOVED`; `SEC-13` (j) |
| H-3 | `destroyKeys` und `keys` (`SPEC-236` Nr. 1), `SPEC-301` Nr. 5 e); `PKP-CT-04`, `TEN-E2E-004` |
| H-4 | `SPEC-301` Nr. 7 und 7 a); `TEN-E2E-006` |
| H-5 | `keys`, Abgleich (`SPEC-236` Nr. 1 und Nr. 4) |
| H-6 | `lookups[]` (`SPEC-236` Nr. 2); `PSEUDO-E2E-014` |
| H-7 | `SPEC-496` (`POST /v1/objects/search`), `SPEC-287`; `PSEUDO-E2E-004` |
| H-8 | `proposedProtected` (`SPEC-382`); `POL-CT-19`, `PSEUDO-E2E-005` |
| F2-H-1 | `SPEC-452` Nr. 2 j) und k), `identifyingFields`; `PSEUDO-E2E-007` |
| F2-H-2 | `SPEC-425` Nr. 3, Lastenheft Zugriffsangebote d) mit Negativ-Kriterium |
| F2-H-3 | `SPEC-425` Nr. 3 d); Sicht |
| NS-H-1 | `SPEC-236` Nr. 3 d) und Nr. 5, Lastenheft Pseudonymisierung c) |
| NS2-H-1 | `SPEC-236` Nr. 7, `SPEC-241` Nr. 3; `PSEUDO-E2E-017` (Zuordnung siehe V-6) |

Von den MEDIUM der ersten Nachschau (NS-M-1 bis NS-M-6) ist jede Korrektur an ihrer Stelle auffindbar (`SPEC-236` Nr. 4,
`SPEC-495` mit Obergrenze 300 s, `SPEC-480` Nr. 6, `AttributeQuery.addressUse`, `IssuerRejectionPort`, `SPEC-452`
Nr. 2 k)). Das ist eine Textstichprobe, kein Review (V-3).

## Entscheidungs-Konformität

Die genannten Freigaben stehen im Text wie beschrieben: Audit der Installation beim Entfernen der Kette (H-2),
Vernichtung über den Port oder durch den Betreiber mit Bestätigung (H-3), allein der wiedergekehrte Mandant gesperrt
(H-4), Suchwert nur im Rumpf (H-7), kennungsbildende Felder abgewiesen (F2-H-1), jede Anfrage braucht Zustimmende
(F2-H-2), die antragstellende Person zählt beim Entzug (F2-H-3), 3000 Bit mit Absenkung bis 2048 (Lastenheft
Authentisierung i), `SPEC-497`), Audit-Ausnahmen, verlängerbare Online-Aufbewahrung, Einführen vor Aktivieren,
`ISSUER_TENANT_REJECTED`. §3 vermerkt die Freigaben und den Verzicht auf die Teilung.

- `AGENTS.md` §3.4: die hinzugefügten Zeilen in `spec/` nennen keine ADR, keinen Slice, keine Welle, keinen Commit.
- §3.5: alle zehn geänderten ADRs sind `Proposed`. §5 Nr. 3: keine neue ADR, der Index bleibt.
- §3.2, §3.3, §3.6, §3.7: kein Code, kein Move, keine Gate-Schwelle.
- MR-001: `belege/0029/` hat `README.md`, Image mit Digest, Skript und Ausgabe mit Abrufdatum und Adresse; die Ausgabe
  trägt die Aussage in [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) (alle Schlüssel 2048 Bit).
- MR-004: keine Zeile des Bedrohungsregisters ist geändert; für die Abweisung am Aussteller führt `slice-028` den
  fehlenden Ausgang.
- MR-005 deckt das Spec-Review; die Ende-Regeln 1 bis 7 des Leitfadens sind der Reihenfolge nach eingehalten. Nach
  `-nachschau-3.md` ist `spec/` nicht mehr geändert (Änderungszeiten).

## Plan §3 gegen den Diff

| Datei | In §3 | Stand |
|---|---|---|
| `spec/` (drei Dateien) | ja | Lastenheft 0.87.0, Historie nachgezogen |
| `docs/plan/adr/` 0016, 0018, 0022, 0023, 0027, 0029, 0030, 0044, 0052, 0054 | ja | 0027 erhält zudem zwei Entscheidungspunkte und eine Optionstabelle, 0029 wechselt die gewählte Alternative (V-5) |
| `docs/plan/adr/belege/0029/` | nur als Nennung „Beleg P1 … unverändert“ | neu entstanden, neue Messung (V-1) |
| `docs/user/` (zehn Dateien), `docs/referenzanwendung/` | ja | siehe V-2 |
| `slice-014`, `slice-017` | ja | F2-X-1 und F2-X-2 in §6 |
| `slice-028` | ja | angelegt |
| `slice-029` | nur über die Zeile „verschobene Befunde“ | angelegt, im Absatz zur dritten Korrektur nicht genannt |
| fünf Berichte | erster Bericht | die übrigen folgen aus dem Leitfaden |
| `slice-015` (geändert), `slice-024` bis `slice-027` (neu) | gehören nicht zum Slice | getrennt festschreiben; `slice-015` bekommt einen Liefergegenstand ohne DoD-Zeile |

Kein Code, keine Testdatei, kein Wächter geändert. Die in §3 genannte „eigene Durchsicht auf Widersprüche,
Sperrreihenfolge und Aussperrungen“ hat keinen Beleg.

## Befunde der Verifikation

### MEDIUM

- **V-1 — Neue Messung entgegen §1 und Welle §6.** §1 schließt „Neue Messungen an Zielsystemen oder Werkzeugen“ aus, die
  Welle ebenso. `docs/plan/adr/belege/0029/` ist in diesem Slice entstanden (`abfrage.out`: Abruf 2026-11-30,
  öffentliche JWKS zweier Aussteller). Die genannten Freigaben decken die Token-Länge, nicht die Messung. §3 oder §1
  nachziehen und die Abweichung vom Nutzer bestätigen lassen.
- **V-2 — Die Anleitung erlaubt die Vernichtung früher als die Spezifikation.** `docs/user/pseudonymisierung.md`
  („nach Ihrer Aktivierung entstanden“) gegen `SPEC-241` Nr. 3 (ab dem Wechsel der erfassten Zeile). Das ist NS3-M-1,
  nach dem Leitfaden an `slice-029` gegeben. Bis dahin kann das Befolgen Klartext unwiederbringlich kosten; `slice-029`
  startet erst nach der Welle, sofern der Nutzer ihn nicht vorzieht. Der Nutzer sollte das ausdrücklich annehmen.
- **V-3 — Korrekturen ohne Review.** Die Korrekturen zu NS-M-1 bis NS-M-4 und NS-M-6 hat kein Lauf geprüft;
  `-nachschau-2.md` sagt das unter „Grenzen“, `-nachschau-3.md` prüft allein NS2-H-1. Der Leitfaden verlangt keinen
  weiteren Lauf; es gehört als Restrisiko in §7.
- **V-4 — Festlegungen des Bearbeiters unbestätigt, auch im Lastenheft.** Ohne eigene Entscheidung geändert (soweit aus
  §3, `-nachschau.md` und den Freigaben erkennbar): Liste der Mandanten je Aussteller; Policy erhält weder Klartext noch
  Form; Kriterium zur gleichzeitigen Anlage; Angebotsänderung wie Rollenänderung; globale TLS-Abweichungen auch je
  Mandant; eigener Connector nach seinen Angaben und „nachträglich“ bei der Bestandsaufnahme; Ablegen von Klartext
  allein unter dem erfassten Siegelschlüssel (NS2-H-1, schränkt die Verfügbarkeit beim Wechsel ein). In der
  Spezifikation unter anderem feste Uhrzeittoleranz und JWKS-Werte und das Abgleichintervall von 1 s bis 300 s.

### LOW

- **V-5 — Plan beschreibt den Stand ungenau.** §1 schließt „Neue Zusagen und Funktionen“ weiter aus; die Abweichung
  steht nur in §3. Die dritte Korrektur nennt von `docs/user/` allein die Pseudonymisierung, geändert ist auch
  `eigenen-adapter-schreiben.md`. §3 sagt zu ADRs „allein Sätze, die den geänderten Stand beschreiben“; 0027 und 0029
  tragen neue Entscheidungsinhalte.
- **V-6 — Der Pflichtfall zu NS2-H-1 ist nicht zugeordnet.** Beide Zuordnungszeilen enden bei `PSEUDO-E2E-016`; derselbe
  Katalog lässt einen nicht zugeordneten Pflichtfall blockieren. Als NS3-L-2 LOW; eine Zeile je Stelle behebt es.
- **V-7 — Doppelter Wortlaut zur Untergrenze.** `SPEC-495` und die Zeile `PSEUDONYMIZATION_CONFIGURATION_INVALID` nennen
  neben „außerhalb von 1 s bis 300 s“ noch einmal den Wert unter 1 s. Ohne Wirkung; in keinem Bericht.
- **V-8 — Sichtung in §8 unvollständig.** §8 nennt allein `urheberregeln-oeffnen-ketten`; das Register führt seit
  `slice-012` weitere das Gebiet berührende Einträge, die die Berichte erneut treffen.
- **V-9 — Lastenheft-Änderung im Slice.** `harness/README.md` verlangt „eine eigene, reviewte Änderung“. Reviewt ist sie
  in den Nachschauen; ob ein eigener Commit genügt, gehört entschieden und in §7 (dieselbe Lage wie bei `slice-012`).

## Was zur Closure fehlt

1. V-1 in §1/§3 nachziehen und bestätigen lassen; V-2 und V-4 dem Nutzer vorlegen; V-5 und V-8 im Plan berichtigen.
2. §7 vollständig: was funktionierte; was anders ging (Folgelauf, drei Nachschauen, zweimal neues HIGH aus der
   Korrektur, Beleg P1); Steering-Loop-Eintrag; Register; Folge-Slices `slice-028`, `slice-029`; Begründung je
   verschobenem MEDIUM (NS2-M-1 bis M-3, NS3-M-1, M-2); Freigaben des Nutzers; V-3 als Restrisiko. Außerhalb des
   Gebiets: F2-X-1 an `slice-014`, F2-X-2 an `slice-017` (eingetragen).
3. Beobachtungs-Register, `evidence/slice-013.md` je Beobachtung:
   - vorhanden, erneut getroffen: `zugesagte-handlung-ohne-port` (H-3, H-5, NS-M-3, NS-M-4), `zusage-ohne-prueffall`
     (M-10 bis M-15, F2-M-3 bis F2-M-9), `korrektur-erzeugt-neue-luecke` (NS-H-1, NS-M-1 bis M-6, NS2-H-1, NS3-M-1,
     M-2), je dann 2×
   - `regel-verweist-auf-fehlende-zuordnung` (I-2 des ersten Berichts): dann 3×, damit fällig für den Lese-Schritt der
     Welle-Closure
   - Kandidat, vom Planner zu entscheiden: `urheberregeln-oeffnen-ketten` (F2-H-2, F2-H-3, F2-M-1; Funde im Bestand,
     nicht aus einer Änderung)
   - neue Klassen mit mehr als einem Fund: Zugesagte Grenze als verstellbarer Default (H-1, M-3); Abschließende Liste
     unvollständig oder nicht nachgezogen (L-1, L-2, NS2-M-2, NS-L-1, NS-L-2, NS3-L-2, NS3-L-4); Zwei Gegenstände in
     einer Arbeitskopie (I-3, NS-I-1)
   - übrige Klassen (Einzelfunde): Audit-Entfernung ohne Ereignis; Löschung nach Restore erst nach der Annahme;
     Eindeutigkeit über Schlüsselwechsel nur für eine Art; Schutzwürdiger Wert in der Adresse; Eingabe eines Ports ohne
     Festlegung für geschützte Werte; Klartext in technischer Kennung; Ausnahme ohne Zustimmende offen;
     Selbstausschluss auf einem Weg ausgenommen; Handelnde je Weg verschieden; Audit einer Abweisung je Abschnitt
     verschieden; Fail-closed widerspricht dem Fall; Abgleich ohne Festlegung für abweichende Sichten; Schutzwirkung
     ohne Obergrenze; Zusage weiter als der Weg; Entzug neben Änderung offen; Lauf schließt ab, während der alte
     Schlüssel schreibt; Bedrohung ohne Ausgang; Erwarteter Zwischenzustand als Fehlversuch; Vernichtungsbedingung nicht
     beobachtbar; Neue Sperre ohne Vorrang und Reihenfolge; Anleitung weiter als die Festlegung
4. Risiken aus §6, Vorschlag:
   - Gebiet zu groß: weiter offen. Ungeprüft bleiben nach dem Folgelauf mehrere ADRs, die Belege zur Provisionierung und
     nicht zeilenweise gelesene Fallreihen. Der Verzicht auf die Teilung ist freigegeben; ein Träger fehlt noch.
   - Korrekturen erzeugen Fehler: eingetreten (NS-H-1, NS2-H-1, die MEDIUM der Nachschauen), Träger `slice-028`,
     `slice-029`; ungeprüfter Rest nach V-3.
5. DoD-Häkchen; Commits mit Kennung, fremde Planänderungen getrennt; Inhalt vor dem reinen Move nach `done/`
   (`make slice-mv`), danach Welle-Link und Ruhe-Marker der Roadmap prüfen.

## Sensoren

- `make gates` vor Anlage dieses Berichts: Exit 0 (environment-check 5/5 und 11/11, `baseline-verify` OK, `pinsync` und
  `linelength` ohne Befund, d-check 188 Dateien, 0 Befunde).
- `make doc-trace`: Exit 0, 106 Anforderungen, 0 Waisen (advisory).
- Kein Gate prüft die fachlichen Aussagen; die Pflichtfälle der Spezifikation sind ohne Code nicht ausführbar. Die
  Probe zu [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) ist nicht wiederholt (Netz).
