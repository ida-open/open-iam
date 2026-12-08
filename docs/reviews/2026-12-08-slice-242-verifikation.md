# Verifikation von slice-242 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `cc290c57f4b84371a9b6e33123173f23566b130d`. Der Diff gegen die Planbasis `6f972287` umfasst
sieben Dateien. Der Verifier las die Quellen und Rohbelege in den getrennten Arbeitsbäumen auf diesem Commit.

## Eingangs-Kontext

- `slice-242` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. Die Spezifikationsentscheidung `318755f4` ist Teil
  der geprüften Basis, und `slice-187` liegt dort in `done/`.
- Maßstab sind `SPEC-441` Nr. 2 g), Nr. 7 a) und Nr. 9 sowie die abgegrenzte Driving-Abbildung aus
  `SPEC-481` Nr. 3. [Code-Review](2026-12-08-slice-242-code-review.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `GATES_EXIT=0`. Der Gate-Marker nennt den vollständigen geprüften Commit. Das Dokumentations-Gate meldete 1.857 geprüfte Dateien und 0 Befunde, Architektur und SOLID je 0 Befunde, `make stempel-probe` 254 Fälle ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-slice-242-cc290c57-gates.log`. |
| Vertragsberichte | 541 `PASS`, davon 396 BLF und 145 IAM. Die Fallmenge entspricht der Basis. JSON und Vertrags-JUnit-XML stimmen in Fallkennung, Adapter, Port und Teil-Markierung überein. `PERS-CT-16` ist im BLF-Bericht als `audit-chain-store` mit `PASS` ohne Teil-Vermerk enthalten. Beide Modulberichte stammen laut Herkunft aus den gefahrenen Einheiten und stimmen bytegleich mit ihren Beleggruppen überein. |
| JDK 21 und 25 | Je 3.974 BLF-Testkit-, 1.519 IAM-Testkit-, 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. In beiden JUnit-Berichten bestand die dynamische Gegenprobe `audit-chain-store RECORDS_UNKNOWN_CURSOR_STARTS_OVER`. Das Orakel vergleicht die vollständige Menge abweichender Fälle samt Urteil exakt mit `PERS-CT-16: FAIL`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `cc290c57` je mit Exit 0. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Logs `open-iam-slice-242-cc290c57-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 6f972287 cc290c57` endete mit Exit 0. Der Lauf änderte im festen Gate-Baum ausschließlich Stempeldateien. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Vertragsfall und Gegenprobe | `PERS-CT-16` beobachtet e2 im Archiv als Vorgänger von e3 und e4 sowie die leere Seite hinter e5. Nach dem belegten Entfernen von e3 fragt er e3, 99 und e9 in A ab. e9 liegt dabei weiterhin in der fremden Kette B. Alle drei Fälle verlangen `AuditCursorNotFound` und dieselbe neutrale Meldung. Die Gegenprobe liefert beim unbekannten Cursor stattdessen den Kettenanfang und erreicht damit das neue Orakel. |
| Port und Doku | `AuditChainStore.records` dokumentiert die Cursor-Semantik und verweist auf die öffentliche Speicher-Ausnahme. Deren feste Meldung trägt keinen Fehlercode. Der Testadapter prüft vor der Suche den Geltungsraum. Die Dokumentation nennt den Fall und seine Bindung. [Entwickleranleitung](../developer/bauen-und-testen.md#audit-vertragsfälle) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Review und Pflichtläufe | Separater Code-Review ohne Findings, Repo-Gate mit beiden JDKs und drei Durchstiche auf dem verifizierten Stand belegt. |

Der belegte Umfang ist der Port-Vertrag samt Speicher-Double. Der produktive Speicheradapter gehört zu
`wave-003-persistenz`. Beim Audit-Driving-Port gehört die Übersetzung auf `SCHEMA_VALIDATION_FAILED` nach
Initialisierungs-, Mandanten-, Identitäts- und Zugangsprüfung zu `wave-004-kern`. Beide Wege erhalten ihre Belege
am jeweiligen produktiven Aufbau.

## Verdikt

Die fachlichen Lieferpunkte, Dokumentation, der unabhängige Review und die Pflichtläufe sind belegt.
Der Planner hält in der Closure die Risikoausgänge, den Lerneintrag und die Behandlung des
Beobachtungs-Registers fest. Die Wellen-Closure prüft die drei Paarungen.
