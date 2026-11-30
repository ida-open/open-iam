# Review-Report: slice-034-mandantengrenze-verweise-und-ruecknahme, Nachschau — 2026-11-30

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich abgelegt.

**Review-Art:** Nachschau nach `.harness/skills/reviewer.md`: ein Lauf, allein die behobenen Findings des Berichts zu
slice-034 und N-H-1 aus der Nachschau zu slice-031. Danach wird nichts mehr korrigiert.

**Gegenstand:** Unterschied `eb8eb7c` zu `6f9a931` in `spec/` und `docs/`; Lastenheft 0.90.0.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30. Keine Datei geändert, keine Messung, kein Container, kein Netz.

**Ungeprüft:**

- Kein Gate-Lauf; `make gates`, Links, Anker und Zeilenlängen sind nicht geprüft. Die DoD prüft dieser Lauf nicht.
- Die neuen Feldnamen für `ldap`, `active-directory` und `google` und ihre Einordnung sind nicht gegen die Schemata
  gehalten. Ob die Listen jetzt vollständig sind, ist nicht geprüft. Die Listen der Spezifikation und der
  Anwenderdoku stimmen für diese drei Ziele überein.
- Das Verhalten eines Verzeichnisses bei Distinguished Names ohne `=` stammt aus Fachkenntnis (RFC 4514).
- Gelesen sind die Unterschiede und gezielt gesuchte Stellen, nicht die ganze Spezifikation.
- [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) allein im Unterschied.

## Stand je Finding

| Finding | Stand | Fundstelle der Behebung bzw. Rest |
|---|---|---|
| H-1 Entzugsdefinition | behoben | `SPEC-137` Nr. 11, `SPEC-239` Nr. 2, `SPEC-119`, `SPEC-340`, `SPEC-382`, `POL-E2E-034`; N-L-1, N-L-2 |
| H-2 DN als Name | behoben | `SPEC-501` Nr. 4 d), `SEC-83`, `LDAP-E2E-015`, Lastenheft |
| M-1 Sperrliste `ldap` | behoben | Genannte Felder ergänzt, `TGT-CT-08` je Feld; zugleich Zusage verengt (N-M-1) |
| M-2 Schreibweise im Audit | behoben | Zusage auf die Schreibweise des Aufrufs verengt, im Lastenheft benannt |
| M-3 Freier Text im Audit | behoben | `SPEC-501` Nr. 4 e), Nr. 7 a), d), e), `SPEC-503`, `LDAP-E2E-014`; N-L-3 |
| M-4 Ursachencode | behoben | `SPEC-137` Nr. 11 h), `PROV-E2E-019`, `TGT-CT-12` achter Fall, Anleitung Adapter |
| M-5 Pflichtfälle | behoben | `TGT-CT-12` Fälle 6 bis 8, `PROV-E2E-019`, Anleitung Adapter |
| M-6 Prüfschritt | behoben | Prüfung unmittelbar am Verzeichnis; kleiner Rest N-L-4 |
| L-1 Anleitung über die Festlegung | behoben | `docs/user/ziele-und-quellen.md`, „Einen Wert zurücknehmen“ |
| L-2 Plan | behoben | slice-034 §1, §3, „Berührte Spec-Stellen“; N-I-1 |
| N-H-1 (slice-031) Abbruch neben Entzug | behoben | `SPEC-239` Nr. 2 Einleitung und a), b); `POL-E2E-034`; N-M-2, N-L-1 |

## Abgeschwächte oder geänderte Zusagen

| Änderung | Wirkung | Im Lastenheft |
|---|---|---|
| Gesperrte Felder: allein die je Ziel festgelegten | schwächer | benannt, aber ohne Mindestumfang (N-M-1) |
| Audit: Zuordnung allein in der Schreibweise des Aufrufs | schwächer | richtig, mit „Nicht zugesagt“ |
| Audit: Attribut allein bei gefundenem Verweis | schwächer | richtig |
| Keine Namen mit `=`; Höchstzahl je Aufruf | Funktion enger | richtig, als Verhalten zugesagt |
| Entzüge ausgenommen vom „wirkt nicht“ bei fehlender Abbildung | enger, folgt aus p) | richtig |
| Entzug ohne Erlaubnis umfasst jetzt die Wertrücknahme | Zusage weiter; mehr Rückführung ohne Erlaubnis | richtig (N-I-2) |

## Neue Findings

### MEDIUM

#### N-M-1 — Zusage zu gesperrten Feldern ohne Mindestumfang

- **Quelle:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e).
- **Pfad:** `spec/lastenheft.md` · „zugesagt ist, dass die je Ziel festgelegten“.
- **Befund:** Zugesagt war die Abweisung jedes Felds, über das das Ziel Zustand, Anmeldegeheimnis, Mitgliedschaften
  oder Rollen steuert. Jetzt gilt sie allein für die je Ziel festgelegten Felder, und die Liste steht nur in der
  Spezifikation. „etwa Felder weiterer Schemata“ begrenzt die Ausnahme nicht: Auch Kernfelder des Ziels sind im
  Lastenheft nicht mehr zugesagt. M-1 betraf allein weitere Schemata.
- **Fehlerszenario:** Eine spätere Fortschreibung der Spezifikation nimmt `userPassword` oder `userAccountControl` aus
  der Tabelle, ohne Änderung am Lastenheft. Die Abnahme gegen das Lastenheft bleibt erfüllt, weil das Kriterium allein
  „ein Feld ohne Freischaltmöglichkeit“ prüft.
- **Zur Stelle:** Die Verengung steht am richtigen Ort und in der Historie, die Begründung in
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md). Eine Entscheidung des Nutzers dazu nennt
  slice-034 nicht.
- **verifizierbar:** nein.
- **Klasse:** Zusage durch Verweis auf eine fortschreibbare Liste ersetzt.

#### N-M-2 — Entzüge bei nicht verfügbarem Tresor: Zustand, Zähler und Pflichtfall passen nicht

- **Quelle:** `SPEC-119` Nr. 3, `SPEC-239` Nr. 2, durch die Korrektur entstanden.
- **Pfad:** `spec/specification.md` · „der Versuch führt allein die Entzüge aus, die ohne die Auflösung“.
- **Befund:** Der Versuch schreibt jetzt am Ziel, soll aber `RETRYABLE` sein und gegen
  `PROVISIONING_MAX_READ_RETRIES` zählen. `SPEC-119` Nr. 3 lässt `IN_PROGRESS → RETRYABLE` allein ohne Zielwirkung zu
  und zählt jeden Übergang mit schreibendem Aufruf als Versuch. Kein Pflichtfall prüft den Entzug bei
  Tresorausfall; `PSEUDO-E2E-007` sagt weiter „Tresorausfall `RETRYABLE` ohne Zielwirkung“.
- **Fehlerszenario:** Eine Umsetzung zählt den Versuch, eine andere die lesende Wiederholung; sie gehen nach
  verschieden vielen Läufen in die Quarantäne. Eine Umsetzung, die bei Tresorausfall wie bisher nichts ausführt,
  besteht alle Pflichtfälle, und eine Deaktivierung ohne Auflösungsbedarf bleibt aus.
- **verifizierbar:** nein.
- **Klasse:** Neue Zielwirkung in einer Regel, die keine vorsieht.

### LOW

| ID | Befund | Fundstelle |
|---|---|---|
| N-L-1 | Die Orakel „vor dem Zielaufruf“ bzw. „ohne Zielaufruf“ gelten nach `SPEC-239` Nr. 2 nur noch für Aufträge ohne Entzug; die Fälle sagen das nicht | `SEC-24` (e), `PSEUDO-E2E-007` |
| N-L-2 | „wirkt jeder Entzug im Ziel“ bei ersetztem Wert ohne den Vorbehalt für Werte, die das Ziel nicht ohne Nachfolger entfernt; p) lässt sie dort bestehen | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), „Boundary (Entzug ohne Erlaubnis)“ |
| N-L-3 | Bei mehr als 1000 References fehlt `references`; das Lastenheft nimmt allein den Fall ohne Schlüsselverwaltung davon aus, zu nennen, in welchen Einträgen | `SPEC-501` Nr. 7 d); [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) |
| N-L-4 | Schritt 3 prüft in der eigenen Basis nicht, dass das Hinzufügen eines Werts eines Verweisattributs scheitert; ein Konto, das Mitglieder aufnehmen darf, besteht die Prüfung | `docs/user/betrieb-rechte-im-ziel.md`, „Zur Gegenprobe“ |

### INFO

- **N-I-1:** slice-034 übernimmt slice-033, dieser liegt aber noch in `open/` ohne Zeile `Gegenstand:`.
- **N-I-2:** Zur Bestimmung zurückgenommener Werte löst das Framework Pseudonyme jetzt auch dann ohne Frage an die
  Policy auf, wenn am Ende nichts zurückzunehmen ist. Jede Auflösung ist auditiert, und ein allein verglichener Wert
  wird nicht geschrieben; ein eigenes Kriterium dafür gibt es nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | Unterschied geprüft; keine `SPEC-`-, `ARC-` und ADR-Kennung hinzugefügt; Befunde N-M-1, N-L-2 |
| `spec/specification.md` | im Unterschied keine ADR, kein Slice; eine Entzugsdefinition; Befunde N-M-2, N-L-1, N-L-3 |
| `spec/architecture.md` | geprüft, ohne Befund |
| `docs/user/` | im Unterschied keine Spec- und Lastenheft-Kennung; Befund N-L-4 |
| `docs/plan/adr/` | geprüft, ohne Befund; `Proposed` |
| `docs/plan/planning/` | Plan nachgeführt; N-I-1 |
| Framework und Referenzanwendung | getrennt, keine neue Produktwahl |

## Summary

| Kategorie | Anzahl neu | offen aus dem Bericht |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 2 (N-M-1, N-M-2) | 0 |
| LOW | 4 | 0 |
| INFO | 2 | 0 |

## Verdikt

**Nicht blockierend.** H-1, H-2 und N-H-1 sind behoben, ebenso die MEDIUM und LOW des Berichts; ein neues HIGH ist
nicht aufgefallen, ein Slice in `open/` ist dafür nicht nötig. Offen bleiben N-M-1 und N-M-2. N-M-1 verengt eine
Sicherheitszusage weiter, als der Befund verlangte, und sollte dem Nutzer vor der Closure zur Entscheidung vorliegen.
Dieser Bericht ersetzt keine Verifikation gegen die DoD.
