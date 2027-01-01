# Verifikation von slice-820 am Stand e67bafa26 — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `059356f1e...e67bafa26` auf dem Zweig `attributrechte-entwurf`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-820; [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o),
  [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md),
  [ADR-0244](../plan/adr/0244-leserecht-vor-dem-aendern.md)
- `SPEC-382` Nr. 9 und 10, `SPEC-383` Nr. 4, `SPEC-440` Nr. 4 und 5, `SPEC-441` Nr. 2 b), `SPEC-443` Nr. 4,
  `SPEC-456`, `SEC-29`, `SEC-79`, `SEC-130` bis `SEC-132`
- Belege des Implementers: Protokolle von `make gates`, `make integration-test` und `make e2e-embedded`, Mutationen,
  Rohdaten der Messung

Selbst gefahren: 20 eigene Mutationen und ein Lauf ohne Änderung in einer Wegwerfkopie, zwei Vergleichsläufe auf
`059356f1e`, `stempel-check` und der Vergleich der Portsignaturen. `make gates`, Integration und E2E fuhr die
Verifikation nicht; dafür liest sie die Protokolle.

---

## Verdikt

Der Code entspricht in den drei Liefer-Punkten der Spezifikation und beiden ADRs. Vor der Closure sind V-1 (fehlender
Testfall) und V-2 bis V-4 (Plan) zu erledigen.

| DoD | Verdikt | Beleg |
|---|---|---|
| Attributfragen und Lesestand (P1 bis P11, Z1 bis Z10) | bestätigt | Code gelesen; eigene Mutationen M1, M2, M11 bis M13, M16, M17 rot |
| Leserecht vor dem Ändern (L1 bis L19) | bestätigt, V-1 und V-2 | Code gelesen; M3 bis M5, M7 bis M10, M14, M15 rot |
| Vertrag für eigene Umsetzungen (V1 bis V12) | bestätigt, V-3 | M1 bis M5, M8, M9, M13 bis M15 brechen auch den zugehörigen Vertragsfall |
| Jede Zelle rot, Satztabelle stimmt | **nicht bestätigt** | V-1 bis V-3 |
| `SEC-79`, `SEC-130` bis `SEC-132`, `SEC-29` (b), (e) in `make e2e-embedded` | bestätigt | Teilfälle gegen den Wortlaut gelesen; Lauf Exit 0; 16 E2E-Mutationen des Implementers rot |
| Zusätzlicher Lauf von `make e2e-embedded` | bestätigt | Runner, zwei Gruppen im reservierten Scope, Exit 0, 1024 s, nach `e67bafa26` |
| `@spec` und Matrix | bestätigt | Tags je Teilfall vorhanden, Matrix im Diff um die neuen Fälle erweitert |
| `make process-proof-check` | bestätigt | Protokoll ohne Befund; Differenz ist allein die Prüfsumme des Konstruktors der Basiskomposition |
| `make port-signaturen-check` | bestätigt | Vergleich selbst gefahren, Exit 0 |
| Messung | bestätigt mit V-4 | Rohdaten nachgerechnet |
| `make stempel-check` | bestätigt | Selbst ohne Docker gefahren: „Selbstprobe und Stempel gueltig“, keine Integrations- oder Generator-Einheit genannt |
| `make gates` | bestätigt am Stand `e67bafa26` | Protokoll Exit 0; nach Korrekturen neu |
| Doku-Update V7 bis V9 | bestätigt | Texte gegen Code gelesen |
| E2E-Targets auf dem Stand für `main`, gemeinsamer Push, Review, Closure-Notiz, Register, Risiken, Paarungen | offen | Closure |

**Einstufung.** Die drei Liefer-Punkte sind sicherheitskritisch: Sie schützen gespeicherte Werte und die Existenz von
Objekten vor Aufrufern ohne Leserecht. Die Verifikation hat den Rot-Beleg deshalb selbst erbracht. Messung,
Sensor-Texte und Matrix sind unkritisch; sie ändern keine Entscheidung.

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ steht.

## Eigene Mutationen

Wegwerfkopie von `e67bafa26`, `:blf-engine:test :blf-testing:test`, M16 dazu mit `:blf-policy:test`, M17 mit
`:blf-persistence-postgresql:test`. Unverändert: 7254 Fälle, keiner rot. Die Unit-Mutationen des Implementers liefen
vor der Aufteilung der Klassen und der Übernahme von slice-791; diese Läufe decken den Endstand.

| Lauf | Mutation | Rote Fälle, darunter |
|---|---|---|
| M1 | `get` liefert ausgeblendete Attribute | 2, `OQP-SC-01`: „nennt nicht genau die übrigen“ |
| M2 | `HIDE` gilt als Erlaubnis | 19, `OCP-SC-11`, `OCP-SC-14` |
| M3 | `update`: Leserechte nach den Rechten zum Ändern | 5, Folge der Fragen weicht ab |
| M4 | `deleteRelation` ohne Leserechte | 6, `OCP-SC-09`, `OCP-SC-11` |
| M5 | Wiederholung ohne Leserechte | 4, `OCP-SC-14` |
| M6 | Wiederholung ohne `attribute.write` | **keiner** (V-1) |
| M7 | Aufzeichnung ohne Leserechtsfrage gilt als Erlaubnis | 1, „eine Wiederholung fragt die Leserechte neu …“ |
| M8 | unbekannte Relation fragt beim Entfernen allein den Quelltyp | 4, `OCP-SC-09` |
| M9 | `getRelation` ebenso | 2, `OQP-SC-05` |
| M10 | entfernte Ziele in Eingabereihenfolge | 1, „update fragt Objekt, Attribute und entfernte Ziele …“ |
| M11 | Laufzeit fragt kein Attribut | 9, `SEC-79` am Kern |
| M12 | Mandantensatz vor dem Rechtezähler | 1, „ein lesender Aufruf sperrt Rechtezaehler und Mandant …“ |
| M13 | Anlage fragt `attribute.read` | 6, `OCP-SC-11` |
| M14 | Version vor den Leserechten | 11, `OCP-SC-05`, `OCP-SC-11` |
| M15 | nicht deklarierte Relationsart ohne Typfrage | 4, `OCP-SC-05`, `OCP-SC-09` |
| M16 | feste Zuteilung: Anlage aus `object.update` | 1, `GrantPolicyTest` |
| M17 | Fadenvermerk je Instanz | 1, `PostgresUnitOfWorkTest` |
| N1 | Wiederholung ohne `object.create` und `object.update` | **keiner** (V-1) |
| N2 | Wiederholung ohne `relation.create`, `relation.delete`, `object.delete` | **keiner** (V-1) |
| N3 | Wiederholung ohne das Ziel der angelegten Relation | 1, `ObjectPortMutationBoundaryTest` |

## Befunde

### V-1 — Die Rechte zum Ändern bei der Wiederholung hält kein Fall (MEDIUM, vor der Closure)

- `pfad`: `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectCommandLedger.kt`, `others`
- **Quelle:** `SPEC-443` Nr. 4: Die Wiederholung stellt die erlaubten Fragen des ersten Aufrufs erneut.
- **Befund:** Der Code tut das. Der Slice hat die Stelle neu gebaut und stellt die Fragen jetzt einzeln zusammen.
  Fällt dabei eine Gruppe weg, bleibt jeder Unit- und Vertragsfall grün (M6, N1, N2). Auf `059356f1e` wird
  `ObjectComponentTest` „Replay setzt die ungeschuetzten Werte …“ ohne die Fragen zum Schreiben noch rot; er liest nur
  die letzte Frage und merkt auf dem Zweig weder das Fehlen von `object.create` noch das von `attribute.write`. Die
  Satztabelle nennt für `SPEC-443` Nr. 4 allein L4 und L9, beide zu den Leserechten.
- **Verlangt:** die Klasse als Ganzes: je Befehl (`create`, `update`, `delete`, `createRelation`, `deleteRelation`)
  wiederholt der Principal mit allen Leserechten, aber ohne je eines der Rechte zum Ändern, auch ohne
  `attribute.write`, und erhält `ACCESS_DENIED`. M6, N1 und N2 müssen danach rot sein; die Satztabelle nennt den Fall.

### V-2 — Mutation zu L6 ist so nicht ausführbar (LOW, Plan)

L6 verlangt die Mutation „die Frage steht auch vor einem Prozessbefehl“. Prozessbefehle haben keinen
Autorisierungsschritt, in den man sie einsetzen könnte; einen Beleg nennt der Implementer nicht, auch keine Abweichung
im Plan. Der Fall selbst ist da: `SEC-131` (d) ändert im E2E über einen Prozess ein für den Auslösenden verborgenes
Objekt. Der Plan soll das nennen. Die Unit-Stufe für den Prozessteil hat keinen eigenen Fall. Die zweite Mutation (das
Anlegen fragt `object.read`) ist rot.

### V-3 — Plan nennt an zwei Stellen einen anderen Stand als gebaut (LOW, Plan)

- V11, die Falltabelle und der dritte Liefer-Punkt nennen einen „neuen Fall“ zu `get`. Gebaut ist er als Teil von
  `OQP-SC-01`. Der Inhalt stimmt (M1).
- Die Falltabelle nennt für `SEC-103` diesen Slice mit `KontoEigentumTest`. Die Datei ist unverändert; ihre Fälle
  arbeiten ohne die Principals `P1` und `P2`. Der Ausgang der Prüfung fehlt, und die Zeile soll den tatsächlichen Träger
  nennen.

### V-4 — Haltekriterium der Messung dem Wortlaut nach berührt (LOW, Plan)

§3 verlangt die Vorlage beim Architect, wenn die Anweisungen je Frage beim Modell auf dem Zweig steiler wachsen als auf
`main`. Mit den Rohwerten sind es bei `get` 8,7 gegen 9,3. §7 zählt ohne `set_config('statement_timeout', …)` und kommt
auf beiden Ständen auf fünf. Die Nachrechnung aus dem Zähllauf bestätigt fünf für `get` und `update`; die Schwankung
kommt aus dieser Anweisung. Fachlich liegt kein Anstieg vor. Offen ist, dass Planner oder Architect die geänderte
Zählweise bestätigt; §7 legt sie offen.

## Plan gegen Diff

| Gemeldete Abweichung | Im Plan | Bewertung |
|---|---|---|
| Beispielmodell `zugang.json` mit Leserecht | ja, §3 | nötig, sonst endet jedes `update` von `iam-admin` abgewiesen |
| V11 in `OQP-SC-01` | nein | V-3 |
| L6-Mutation nicht möglich | nein | V-2 |
| L18 am Kern | ja, Stufe Unit | keine Abweichung |
| `KontoEigentumTest` unverändert | nur „prüfen“ | V-3 |
| `call.permissions` in drei Testmodellen | ja, allgemein | der Plan nennt die Modelle nicht einzeln; ohne Auflage |
| `ModuleWritePostgresTest` | ja, §3 | erklärt durch den geteilten Rechtezähler |
| Eigene Datenquelle in `SEC-132` | ja, „Aufbau im E2E“ | liest in der Transaktion des Aufrufs |

Geringfügig und ohne Auflage: Den verwalteten Typ aus L1 prüft allein der Unit-Fall, den Code `OBJECT_REFERENCED` aus L5
am Kern der vorhandene `ObjectReferencedDeleteTest`.

## Messung

Lesesichten, Anweisungen gesamt, Fragen und Zeiten in §7 stimmen mit den Rohdaten überein, ebenso die Spalte „in
Entscheidungen“ nach Abzug von `set_config` im Zähllauf (Beispiel `update` mit allen Attributen: 73 → 128 bei 10,
273 → 528 bei 50). Die Fragen je Aufruf folgen 1 + n, 2 + 2m und 2 + 2r. Die genannte Grenze gilt: Die Zielwerte aus
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) belegt die Messung nicht.

## Offen für die Closure

- V-1 bis V-4, danach `make gates` und Stempel auf dem neuen Stand
- jedes E2E-Target einmal auf dem Stand, der nach `main` geht, mit den Angaben in §7
- Code-Review-Report, Ausgang je Risiko aus §6, Closure-Notiz mit Lerneintrag, Register, Paarungen der Welle
- Lastenheft, Spezifikation, ADRs, Reports, Plan und Code in einem Push

Ein Befund außerhalb des Umfangs ist gesondert übergeben.
