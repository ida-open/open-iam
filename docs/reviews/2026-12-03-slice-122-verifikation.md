# Verifikations-Report: slice-122 — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Keine Code-Review, keine Validierung.

**Vorbehalt:** gleiche Maschine (open-iam-w1), anderer Kontext. Kein Beleg des Implementers ist ungeprüft übernommen.

**Stand:** Commit `5c58ddc1` auf `origin/main` (Arbeitsbaum `../open-iam-ver122`, nach dem Lauf entfernt).
**Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan
`docs/plan/planning/in-progress/slice-122-erkennung-ueberschneidender-ldap-basen-mehrerer-mandanten.md`, Review
`docs/reviews/2026-12-03-slice-122.md` (F-1 bis F-13), Diff `63fdccaf..5c58ddc1` (Spezifikation, Anwenderdoku, Plan,
slice-132; fünf Commits `c03d1560`, `691c682a`, `6234d151`, `8c6bc2c3`, `5c58ddc1`).

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` | Exit 0, 0 Befunde |
| `make gates` | Exit 0 (Architektur, SOLID, Stempel grün) |
| `grep -rn REFERENCE_SCOPE_OVERLAP\|ScopeOverlapConfirmed` über das Repo ohne `.harness/baseline`, `docs/reviews` | ein Treffer: Historie-Zeile (siehe V-4) |
| `uniq -d` über `LDAP-E2E-*`, Reihenfolge der Nummern | keine Doppelten, keine Lücke |
| Zeilen > 120 in den hinzugefügten Zeilen (ohne Tabellen) | 0 |
| Suche nach `ADR-`, `slice-`, `wave-` in den hinzugefügten Zeilen unter `spec/` | 0 |
| Händische Gegenprobe der Pflichtfälle `LDAP-E2E-021` bis `-023` gegen `SPEC-501` Nr. 10 b), c) | siehe V-1 |

**Durchstiche entfallen.** Der Diff ändert allein Markdown-Dateien unter `docs/` und `spec/`; die Bedingung aus
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) (Datei außerhalb der
Ausnahmen, keine Markdown-Datei) trifft nicht zu. `make durchstich`, `make durchstich-keycloak` und `make
durchstich-ganzer-weg` sind nicht gefahren, und ihr Fehlen ist hier kein Befund.

**Nicht geprüft / nicht geleistet:** Ein Zweitleser der Spezifikations-Commits fehlt. Das Review `8f50842a` las den
Stand vor den Einarbeitungen; `c03d1560`, `691c682a`, `6234d151` hat niemand außer dieser Verifikation gelesen, und
die Verifikation ist kein Review. Die Lesart zu
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c)
hat der Operator nicht bestätigt (Plan §6).

## Findings

| # | Severity | Stelle | Befund |
|---|---|---|---|
| V-1 | HIGH | `spec/specification.md` · `LDAP-E2E-023` (und Aufbau) | Das Orakel folgt nicht aus `SPEC-501` Nr. 10 b). Alle Mandanten B1 bis B6 führen dieselbe Konto-Basis `ou=b,dc=test`, B1 bis B5 die Such-Basis `ou=gruppen,dc=test` bzw. eine darin liegende oder darüberliegende, und der Name der Gegenstelle von B1 (`ldap.test`) gleicht `LDAP.TEST` von B2. Damit überschneiden sich auch die Bindungen der B untereinander: Bei (2) entstehen `WARN` auch für B1, und die Konto-Basen von B1 und B2 geben `kind` `ACCOUNT` (gleiche Basis, gleiche Gegenstelle). Das Orakel nennt allein A und `kind` `SEARCH`. Die Endpunkte von B3 bis B6 nennt der Aufbau nicht; (7) lässt offen, ob die Konto-Basis `ou=gruppen,dc=test` die von `ou=b,dc=test` ersetzt oder ergänzt, im zweiten Fall überlappt B6 mit B1 bis B5 (`ACCOUNT`) und das Orakel „keiner“ ist falsch. Ein Code, der Nr. 10 erfüllt, ließe den Fall rot. `LDAP-E2E-021` und `-022` habe ich nachgerechnet: stimmig. |
| V-2 | LOW | Plan §3 „Benannt statt gebaut“ | Nennt „Code der Erkennung und der Abweisung“; die Abweisung ist laut §1 „Ausdrücklich NICHT“ ausgeschlossen, nicht benannt-statt-gebaut. Rest der alten Fassung, der Sache nach ohne Wirkung. |
| V-3 | LOW | Zweitleser | Die Einarbeitung von F-1 bis F-13 (drei Commits mit Spezifikation und Doku) hat keinen zweiten Leser (siehe oben). Die Stichprobe dieser Verifikation fand V-1 in einem Text, den das Review nicht sah (`LDAP-E2E-023` stand dort anders). |
| V-4 | INFO | `spec/specification.md` Historie, Zeile 1 von zwei zu Nr. 10 | Nennt `REFERENCE_SCOPE_OVERLAP` und „Bestätigung des Betreibers“. Das ist ein Protokoll der ersten Fassung, das nicht rückwirkend geändert wird; die Folgezeile stellt das Gegenteil fest. Das Kriterium „kein Treffer im Repo“ gilt für alle lebenden Stellen. |
| V-5 | INFO | `THR-060` / Modul 4 | Die Zeile nennt den Hinweis als Minderung mit `SEC-83, LDAP-E2E-021`; Code und Fall laufen erst mit `slice-132`. Der Ausgang ist bis dahin `akzeptiert` ([ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md), `Proposed`), der Plan benennt „offen → gemindert durch slice-132“. Stimmig, aber der Zustand heute ist „festgelegt, nicht gebaut“. |
| V-6 | INFO | Lesart | Dass `SEC-83` den Hinweis nicht mehr prüft und `Nr. 10 e)` (kein Principal sieht ihn) allein im Orakel von `LDAP-E2E-021` steht, ist im Plan §3 begründet („keine Fehlerkennung“). Ein Sicherheitsfall zu e) kam nicht hinzu. |

**Negativbefund (geprüft, nichts gefunden):**

- HIGH außer V-1: keine. [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) unberührt (`git diff
--stat` unter `docs/plan/adr` leer), `spec/lastenheft.md`   und `spec/architecture.md` unberührt, keine `Accepted`-ADR
geändert.
- Decken-Regel: kein ADR-, Slice- oder Wellen-Verweis in den hinzugefügten Spec-Zeilen.
- Reste der Abweisung in `slice-132`, Roadmap (Zeilen für `wave-006-adapter`, Drift-Log) und Anwenderdoku: keine.
  `SPEC-129` und `SPEC-368` ohne `REFERENCE_SCOPE_OVERLAP`, `SPEC-453` Nr. 3 ohne `referenceScopeOverlapConfirmed`.
- Historie zweizellig (Datum, Text), Zeilenlänge ≤ 120 (Gate grün).

## DoD, Zeile für Zeile

| # | Zeile | Urteil | Beleg |
|---|---|---|---|
| 1 | Festlegung der Erkennung (was überschneidet, welche Meldung) in der Spezifikation | **erfüllt** | `SPEC-501` Nr. 10 a) bis f) (Nr. 9 und Nr. 11 nachgezogen, Vertragsfälle jetzt Nr. 11), `SPEC-357` Nr. 2, Nr. 5; Lesart zu [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) als Lesart benannt (Nr. 10 a)); `THR-060`-Zeile nennt den Hinweis; `SEC-83`, `SPEC-129`, `SPEC-368` tragen nichts (kein Code, keine Fehlerkennung). Widerspruchsfrei gegen [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) (Lastenheft: „Nicht zugesagt ist, dass das System Überschneidungen erkennt“; ein berechtigter Principal entfernt auch diese). |
| 2 | Übernahme meldet `WARN` je Bindung; `remove`/`find` unberührt, keine Fehlerkennung; Code nicht gebaut, Träger slice-132 | **erfüllt, als Festlegung** | `SPEC-501` Nr. 10 c), d); keine Fehlerkennung im Katalog; `slice-132` trägt den Code und die ADR zum Vertrag des Vergleichs. Keine Zusage von Gebautem: die Zeile ist ausdrücklich auf die Spezifikation eingeschränkt, deckungsgleich mit „Benannt statt gebaut“. |
| 3 | Pflichtfälle `LDAP-E2E-021` bis `-023`, herstellbarer Aufbau ohne zweite Testinstanz, Orakel im Indikativ | **nicht erfüllt** | Reihe lückenlos, kein `uniq -d`-Treffer, Orakel im Indikativ, Aufbau von `-021` und `-022` herstellbar und stimmig. `-023` widerspricht Nr. 10 b) (V-1). Laufen mit dem Code: slice-132. |
| 4 | `make gates` grün | **erfüllt** | Exit 0 auf `5c58ddc1`, eigener Lauf. |
| 5 | Review durchgeführt, Report unter `docs/reviews/` | **erfüllt** | `docs/reviews/2026-12-03-slice-122.md` (anderer Kontext). Einarbeitung von F-1 bis F-13 in den fünf Commits stichprobenhaft geprüft (F-1 bis F-3 Lesarten, F-5/F-6 Aufbau und Randformen, F-7 Satzteil, F-8 Orakel dreistufig, F-9 Plan-Kopf, F-4 ADR „unberührt“); V-1 ist eine neue Lücke, nicht Rest eines Findings. |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen | Plan §7 „offen bis zur Closure“; Aufgabe der Closure. |
| 7 | Beobachtungs-Register fortgeschrieben oder „keine angefallen“ | offen | wie 6. |
| 8 | Jedes Risiko aus §6 mit Ausgang | offen | Drei Risiken tragen „Ausgang: bei Closure“ bzw. „weiter offen bis zur Antwort des Operators“; die Lesart zu [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c) ist das offene Risiko. |
| 9 | Drei Paarungen (Anker, Folge-Slice, Register) | offen | Nächste Welle-Closure. |

Plan-Kopf gegen Diff: Die berührten Stellen des Kopfes (`SPEC-501`, `SPEC-357`, `SPEC-113`, `SPEC-129`, `SPEC-368`,
`SPEC-152`, `SPEC-057`, Anwenderdoku) decken den Diff; Historie und Roadmap stehen in §3. Der Diff ändert nichts, was
der Plan nicht nennt.

## Verdikt

**DoD-Urteil: nicht bestätigt, solange V-1 offen ist.** Zeilen 1, 2, 4, 5 sind belegt; Zeile 3 nicht, wegen
`LDAP-E2E-023`; die Zeilen 6 bis 9 sind Closure-Arbeit. Die Entscheidung des Architects (Hinweis, keine Abweisung) ist
in Spezifikation, Anwenderdoku, Plan, `slice-132` und Roadmap durchgehalten.

**Rückgabe an den Planner:** V-1 durch den Architect beheben (Orakel von `-023` aus Nr. 10 b) ableiten: die Bindungen
der B untereinander gehen ein, oder der Aufbau trennt sie durch Gegenstellen bzw. Basen; Endpunkte von B3 bis B6 und die
Bedeutung von (7) nennen), danach Zweitleser für die Einarbeitungs-Commits, V-2 mitnehmen. Der Rest der Closure folgt.
