# Nachverifikation von slice-699 am 2026-12-30

**Ergebnis.** V-1 ist geschlossen. Der Vertragsfall für R14 erkennt die geänderte bisherige
Prüfsumme und besteht auf dem Lieferstand im Speicher und auf PostgreSQL. Damit sind alle drei
Lieferpunkte im Umfang der Verifikation bestätigt. Es bleibt kein Verifikationsbefund offen.

**Prüfstand.** Separates Archiv von `0e26db9ef42b2261211810f8dd66bea7fcdfea85`. Die Nachschau
zu V-1 liegt vor und gibt die Korrektur frei. Basis der Erstverifikation war der Lieferstand
`a1d66ca364eb26d1a82193aa581e91efb1cef1a8`. Die Korrektur betrifft sieben Inhaltsdateien und
21 Stempel- und Messdateien. Die Pfadliste und der Diff ohne Stempel stimmen mit Git überein.
Der Gesamtdiff ab `c8ce827acc454c443c651e0718aaf5cb318e6c62` auf `main` umfasst 123 Pfade.
Sein SHA-256-Wert ohne Stempel ist `c880eff51865b4f8a090c8de50817e1301ef0e36222b72dab3c2152e51f8c468`.
`git diff --check` blieb ohne Befund. Seit dem geprüften Inhaltsstand `d87bc172d` kamen allein
die erzeugten Stempel und Messdateien hinzu.

## V-1 · Abgleich mit Plan und Entscheidung

Die Verknüpfung aus slice-699 §§2 und 3,
[ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) §Fitness Function R14 und SPEC-123
ist belegt.
`AuditLogContract` führt im Fall `audit-log/PERS-CT-07` nach der Prüfung gleichzeitiger
Schreibvorgänge und des Abbruchs auch `selectionChain` aus. Die Kette von Mandant B erhält in
zwei Transaktionen zuerst die bisherige Auswahl auf N und dann die ausgelassene auf O. Die Rücklesung
vergleicht beide Entwürfe samt Reihenfolge. Die Wurzel entspricht dem Hash von `contract-b`.
Der unabhängig nachgerechnete Prüfwert der ersten Auswahl entspricht `OLD_HASH` und dem Vorgänger
der zweiten Auswahl. Die zusammengesetzte Konstante `OMITTED_CONTENT` stimmt bytegenau mit dem
zweiten Sollinhalt überein. Dieser enthält `REJECTED_FALLBACK`, `rejectedCode` und `omitted`.
Jeder weitere Attributname oder Attributwert würde den Vergleich der vollständigen Bytes verletzen.

| Geprüfter Sollinhalt | SHA-256 |
|---|---|
| Bisherige Auswahl | `69f91700c4b73a4d8f0ee76e342717a7d1cf79a1b539c46a89c773e0ca21a0ab` |
| Ausgelassene Auswahl | `0d2fa0a713cde8274c162a24d284142ad4641839a8a6e7fdf2470ef7531ff615` |

Die Mutation schreibt `omitted` auch bei `false`. Der Primärbericht des Testkits enthält genau
einen fehlgeschlagenen Fall, `audit-log/PERS-CT-07`. Auf JDK 21 und 25 meldet `ContractGateTest`
für `memory` und `memory-checking` die abweichende bisherige Prüfsumme. Der rote Testlauf sperrt die
Zusammenfassung. `AuditLogContract.kt` ist in Probe und Lieferung bytegleich. Die grünen Berichte
von `make contract-test` nach [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
und der PostgreSQL-Integration enthalten genau diesen
Portfall mit PASS. Der Plan, der Sensorindex und alle drei Sensorbeschreibungen führen den Nachweis.

Die erste Prüfung des Vertragsfalls zeigte bei `CHAIN_SHARED` zusätzlich zu ISO-06 die fremden
Einträge in der Kette von B. `ContractViolationTest` verlangt jetzt beide Meldungen und vergleicht
weiterhin die vollständige Menge. Auf beiden JDKs bestanden jeweils 784 Fälle dieser Klasse und
13 Fälle in `ContractGateTest` ohne Auslassungen.

## Sensoren und Übergabe

- Die Protokolle für Tests und Vertrag, Integration und abschließende Gates belegen jeweils Exit 0.
  Der Vertragsbericht umfasst 637 PASS. Die Integrationsberichte enthalten acht Archiv-, 269
  Persistenz- und zehn Keycloak-Fälle ohne Fehler oder Auslassungen.
- `make stempel-check` bestätigt Selbstprobe und Stempel. Alle 58 Kennungen, Hashes und PASS stimmen
  mit den Protokollen überein. Kein Integrations- oder Generatorstempel fehlt. Die zwölf frisch
  bestandenen Testeinheiten und drei Integrationen entsprechen den 15 geänderten Stempeln.
- Die erzeugte Matrix ist bytegleich mit der Lieferung. Die Umzugsbilanz hat keine Befunde.
  Die Prozessprüfung meldet auf beiden JDKs je 4056 Formen ohne Befund.

Die übrigen Aussagen der Erstverifikation gelten fort. Der Abgleich erfolgte an den vorliegenden
Protokollen, Vertragsberichten, XML-Dateien, Mutationsbelegen und dem separaten Archiv.
Die Validierung kann folgen. Der E2E-Abschluss nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
und [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) sowie die übrigen
Closure-Pflichten bleiben den vorgesehenen Rollen zugeordnet.
