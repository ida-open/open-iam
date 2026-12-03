# Verifikation slice-021: Grenzen der Korrelationskennung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) mit
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
Gegenstand sind die Commits `520da8a8` (Spezifikation), `e8c5d184` (Anwenderdoku), `ebff049b`, `dbfb342e`, `3bded48b`,
`3a8f8d41` (Plan), `a864f0ac` (Spezifikation) und `f40a56b1` (Plan slice-128, Träger von `T-2`); das Review
`2026-12-03-slice-021.md` (w3, F-1 bis F-9) ist Eingang, nicht Beleg.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage der Commit-Nachrichten oder des Plans ist ohne
eigenes Lesen oder eigenen Lauf übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist
`make docs-check-host`.

**Stand:** `f40a56b1`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Beide Liefer-Punkte sind im Stand erfüllt: `T-3` in Spezifikation, Pflichtfällen und Anwenderdoku, `T-2`
in der eingeschränkten Form der DoD (Ausgang „offen, Träger“, Träger trägt den Wortlaut). Die Spezifikation widerspricht
sich nirgends, und nirgends wird eine Kennung umgewandelt. Befunde: zwei LOW (Wortlaut von Ziel und DoD-Zeile), sonst
INFO. Offen bleiben die Punkte, die erst die Closure liefert.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 2 | 4 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | `T-2`: Ausgang „offen, Träger slice-128 Punkt E“ | `slice-128` (`open/`) führt Punkt E in §1 (E-a, E-b mit Rückfall), in der DoD (`[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)` e), `[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)`, `[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)`), in Bezug ([ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)) und in §6; Wortlaut nennt Telemetrie (Span-Attribut), Fehlermeldungen, Bestätigung des Datenschutzbeauftragten (Review F-3 eingearbeitet); `slice-021` §6 führt „weiter offen“ mit demselben Träger, die DoD-Zeile ist auf den Ausgang eingeschränkt (Review F-1 eingearbeitet) | ja |
| (1) | „Dieser Slice liefert den Wortlaut-Vorschlag“ | Der Vorschlag steht in `slice-128` §1, nicht in `slice-021` (§6 sagt „stehen dort, nicht hier“); er ist geliefert, aber die DoD-Zeile verortet ihn falsch | ja, siehe L-2 |
| (1) | `T-2` führt zwei Lesarten (Review F-4) | `slice-021` §6 nennt beide: unbedingte Sätze gegen „nicht zugesagt“ in `[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)`; Abnahme hängt an der Lesart; `[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)` Absatz im Lastenheft gelesen, wie zitiert | ja |
| (2) | `T-3`: Lastenheft und Spezifikation sagen dasselbe zur Schreibweise | Lastenheft (`[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)`): „eine UUID“, keine Schreibweise genannt; `SPEC-042` h): 8-4-4-4-12 Hexziffern in Klein-, Groß- oder gemischter Schreibweise, mit Abgrenzung zum Typ `UUID` (`SPEC-460` Nr. 4, dort Kleinschreibung, Zeile 4954 gelesen); die Spezifikation präzisiert, erweitert nicht | ja |
| (2) | Ein Pflichtfall prüft eine UUID in Großschreibung | `E2E-046`: Command mit UUID in Klein-, Groß- und gemischter Schreibweise (gelingt), Prozess mit Großschreibung wartet, Ereignis in Kleinschreibung erfüllt ihn nicht, Ereignis in Großschreibung beendet ihn (Gegenprobe, Review F-6); `E2E-039`: 32 Hexziffern, Klammern, Ziffer `g` | ja |
| (2) | Speicher vergleicht buchstabengenau (Review F-2) | `SPEC-446` Nr. 3 j) legt es für `TEXT` fest, Ausnahme allein Typ `uuid`; `PERS-CT-14` prüft (zwei Datensätze, `get`, `equals`, Sperre, `insertIfAbsent`, Spalte `uuid`); in `SPEC-446` Nr. 6, `SPEC-042` h) Nachweis und der Rückverfolgbarkeit (`[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`-Zeile: `PERS-CT-01` bis `PERS-CT-14`) nachgezogen | ja |
| — | `make gates` grün | nicht gefahren: Alle neun Commits ändern allein Markdown (`spec/`, `docs/`); `[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)` Nr. 3 a) verlangt für diesen Stand keine Durchstich-Belege (`make durchstich`, `-keycloak`, `-ganzer-weg` nicht gefahren, nicht nötig). Gefahren: `make docs-check-host` Exit 0, 855 Dateien, 0 Befunde | teils (Gate-Lauf offen) |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-021.md` (w3, Skill Version 9); Findings F-1 bis F-9 eingearbeitet in `a864f0ac`, `3a8f8d41`, `f40a56b1`; das Review selbst gilt dem Stand `ebff049b`, ein Nach-Review der Einarbeitung liegt nicht vor | ja (Hinweis N-4) |
| — | Doku-Update in `docs/user/` | `komposition.md`: Zeile „Wann“, „Erfolg“ (keine Umwandlung, zwei Schreibweisen = zwei Kennungen, wartende Instanz) und Schritt 8 des Adapter-Rezepts; gleichlautend mit `SPEC-042` h); keine weitere Stelle in `docs/user/`, `docs/developer/`, `README.md` nennt die Kleinschreibung einer Korrelationskennung (`regelpakete.md` Zeile 249 gilt dem Typ `UUID` und stimmt mit `SPEC-460` Nr. 4 überein) | ja |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 „keine Treffer“ nur für die Sichtung | nein (offen) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6 trägt Ausgang je Punkt: `T-3` entfallen, zwei Schreibweisen „Grenze mit Trigger“, `T-2` weiter offen mit Träger; die Bestätigung gehört in die Closure-Notiz | teils |
| — | Drei Paarungen getragen | Von der nächsten Welle-Closure | offen |

## Prüfungen im Einzelnen

- **Keine Normalisierung in der Spezifikation:** `grep` nach `lower`, Kleinschreibung, Normalisierung, Faltung: Treffer
  gelten dem Typ `UUID` (`SPEC-460` Nr. 4), den Ausdrucksfunktionen `lower`/`upper` (Nr. 8, ohne Bezug zur
  Kennung), Hashes, Namen in Zielsystemen (Keycloak, Vault, SCIM, `FieldKey`) und Suchtext (`search`). Keine
  Stelle faltet `correlationId`, `correlation_id`, Ereignis- oder Zeilenkennungen des `RecordStore`; Log- und
  Span-Feld tragen sie unverändert. Die Aussage „wandelt nichts um“ trägt.
- **Zählung:** `PERS-CT-01` bis `PERS-CT-14` lückenlos, kein Duplikat, `PERS-CT-14` einmal als Zeile. `E2E-001` bis
  `E2E-050` (50 Zeilen, kein Duplikat; keine neue Nummer).
- **Rückverfolgbarkeit:** `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`-Zeile
  nennt `PERS-CT-01` bis `PERS-CT-14` (zuvor bis `-10`); die
  `[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)`-Zeile
  nennt `E2E-039` und `E2E-046`. `SPEC-494` und `SEC-90` unverändert, stimmig (36 bis 128; 35 und 129 ungültig).
- **Historie:** Zwei neue Zeilen vom 2026-12-03, je zwei Zellen wie der Kopf.
- **Decken-Regel:** In den hinzugefügten Spec-Zeilen seit `96c7ad61` kein `slice-`, `wave-`, ADR-Kennung, Hash;
  `spec/lastenheft.md` und `spec/architecture.md` unberührt.
- **Zeilenlänge:** vier hinzugefügte Zeilen über 120 Zeichen, alle Tabellenzeilen (`PERS-CT-14`,
  `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`,
  `E2E-046`, Historie); `linelength` ohne Befund.
- **Plan-Kopf gegen Diff:** „Berührte Spec-Stellen“ (`SPEC-042` h), `SPEC-446` Nr. 3 j) und Nr. 6, `SPEC-441` Nr. 9,
  `E2E-039`, `E2E-046`, `PERS-CT-14`) deckt sich mit dem Diff; `SPEC-494` steht jetzt unter „gelesen“ (Review F-9),
  im Diff unverändert. Die Zeile der Rückverfolgbarkeit (siehe N-2) steht nicht in §3.
- **Review-Eintrag im Plan (F-8):** `reviewer`/`reviewedAt` tragen Report und Datum; sie nennen den Stand `e43470e7`.
- **Ausdrücklich NICHT (§1) und Vorgänger-Grenzen:** Keine DoD-Zeile sagt Code, `T-4` bis `T-7` oder eine andere Form
  zu. Die Änderung des Lastenhefts führt §1 nicht unter „Ausdrücklich NICHT“ (siehe L-1).

## Zweiter Leser der Spec-Commits

- `520da8a8`: Die Korrelationskennung ohne Festlegung ist eine UUID in jeder Schreibweise, ohne Umwandlung, und
  `E2E-039` (Negativfälle der Form) und `E2E-046` (drei Schreibweisen) belegen es; die Aussage liegt innerhalb von
  `[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)` („eine UUID“)
  und verlangt keine neue Zusage.
- `a864f0ac`: Der `RecordStore` vergleicht Text buchstabengenau und hält allein in `uuid` den Wert statt der
  Schreibweise (`SPEC-446` Nr. 3 j)), `PERS-CT-14` prüft das, `E2E-046` bekommt die Gegenprobe gleicher Schreibweise;
  die Aussage trägt, ist aber weiter gefasst als die Korrelationskennung (N-1).

## Befunde

**HIGH, MEDIUM:** keine.

**LOW**

- **L-1 Ziel sagt zu, was `T-2` offen führt.** Zusage: §1 Ziel, erster Satz: „Das Lastenheft sagt zur
  Korrelationskennung an jeder berührten Zusage dasselbe wie an
  `[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)`“. Gegenstand:
  Das Lastenheft bleibt
  unberührt (§3, Draft 0.93.0), und `T-2` ist offen; „Ausdrücklich NICHT“ nennt die Änderung des Lastenhefts nicht.
  Das ist ein Befund an Plan und Ziel-Zeile, nicht am Code; die DoD ist (nach F-1) sauber eingeschränkt. Ein Leser
  der Closure nimmt das Ziel als erreicht. Vorschlag: Ziel auf `T-3` und „Bedarf von `T-2` benannt“ kürzen oder die
  Änderung unter „Ausdrücklich NICHT“ mit Träger `slice-128` aufnehmen.
- **L-2 DoD-Zeile `T-2` verortet den Wortlaut-Vorschlag falsch.** „Dieser Slice liefert den Wortlaut-Vorschlag“;
  §6 desselben Plans sagt, er stehe in `slice-128`, „nicht hier“. Beides zugleich ist nicht wahr; der Vorschlag ist
  geliefert (nach `slice-128` Punkt E verlagert), der Satz der DoD nennt es nicht.

**INFO**

- **N-1 Reichweite von `SPEC-446` Nr. 3 j).** Der Satz gilt für alle Zeichenketten-Kennungen des `RecordStore`
  („Korrelationskennung, Ereignis- und Zeilenkennungen als Text“), nicht allein für die Korrelationskennung; ein
  Widerspruch zu einer anderen Stelle der Spezifikation ist nicht gefunden (Vergleiche ohne Groß-/Kleinschreibung
  stehen bei Zielsystemen und `FieldKey`, nicht im `RecordStore`). Die Ordnung von `TEXT` (Nr. 3 f)) legt der Satz
  nicht fest, er schließt nur eine Sortierfolge aus, die Groß- und Kleinschreibung vereint.
- **N-2 Zeile der Rückverfolgbarkeit nicht in §3.** Die
  `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`-Zeile ist von `PERS-CT-01`
  bis `-10` auf `-14`
  gehoben; sie trägt damit auch die zuvor fehlenden `-11` bis `-13`. Plan §3 nennt diese Zeile nicht. Der Inhalt ist
  richtig.
- **N-3 `PERS-CT-14`, Teil `uuid`.** „dieselbe UUID in zwei Schreibweisen“ in einer Spalte vom Typ `uuid`: Der Port
  nimmt
  nach `SPEC-446` Nr. 3 c) einen Wert des Typs `UUID`, dessen Textform allein Kleinschreibung nennt; die zweite
  Schreibweise entsteht erst beim Einlesen im Fall selbst. Der Fall belegt dann, was der Datentyp ohnehin hält, nicht
  eine Eigenschaft des Adapters. Kein Widerspruch zur Zusage; ob der Teil trägt, entscheidet die Umsetzung des Falls.
- **N-4 Offene Nebenpunkte und Plan-Lücken.** Closure-Notiz, Register, Ausgänge der Risiken und die Paarungen stehen
  aus. Der Trigger der Grenze „zwei Schreibweisen“ (Betreiber meldet zwei Vorgänge) ist beobachtbar, hat aber keinen
  Träger außer „ein Folge-Slice“; es besteht keiner. Review F-7 (kein Pflichtfall führt den Konflikt von `T-2` vor)
  ist im Plan nicht als bewusste Lücke vermerkt (sie hängt an E-a/E-b); das Review wurde auf `ebff049b` geführt, die
  Einarbeitung hat kein Nach-Review.

## Grenzen dieser Verifikation

- `make gates` nicht gefahren (nur Markdown geändert, Doku-Weg); die Durchstich-Targets nicht gefahren, nach
  `[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)` Nr. 3 a) für diesen Stand nicht
  verlangt.
- Das Lastenheft ist nicht neu bewertet; ob `T-2` einen Widerspruch des Lastenhefts ist, ist Sache des Operators
  (`slice-128` Punkt E). Die Lesart der Abnahme ist nicht entschieden.
- Die Zählung stützt sich auf Zeilenmuster der Tabellen, nicht auf eine Auslese aller Verweise in `docs/`.
