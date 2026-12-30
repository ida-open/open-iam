# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Code, gezielte unabhängige Nachschau zur Korrektur von V-1.

**Gegenstand:** slice-699, Basis auf main `c8ce827acc454c443c651e0718aaf5cb318e6c62`.
Geprüft ist nur das Delta auf dem Lieferzweig seit `a1d66ca364eb26d1a82193aa581e91efb1cef1a8`.

| Rolle | Geprüfter Commit |
|---|---|
| Erste Ergänzung des Vertragsfalls | `593d9cddd` |
| Ergänzte Erwartung der Verletzungsprobe | `d87bc172d77a39a1998350c7ea23031697cb75c1` |
| Lieferkopf mit Stempeln | `0e26db9ef42b2261211810f8dd66bea7fcdfea85` |

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Verifikation zu V-1, Übergabe der Korrektur, slice-699 §§2 und 3, Zelle R14,
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) §Fitness Function R14,
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- SPEC-123 zur Auswahl, SPEC-401 Nr. 4 k) und die Vertragszeile zu PERS-CT-07. Suchbegriffe in der
  Spezifikation waren `PERS-CT-07`, `processSelection` und `REJECTED_FALLBACK`.
- `AGENTS.md` §§3 und 4, `harness/README.md`, Sensorbeschreibungen, archivierte XML- und Vertragsberichte,
  Gegenprobe, Sollinhalte und Laufprotokolle.

## Findings

Keine neuen Befunde.

### V-1 · Vertragsnachweis für R14

**Behoben.** In `AuditLogContract.kt` führt der Port `audit-log` über `PERS-CT-07` und `chainHasNoFork`
nach der Nebenläufigkeits- und Abbruchprüfung den Fall `selectionChain` aus. Zwei getrennte Transaktionen
schreiben in Mandant B zuerst `FOREIGN_CHANGE` auf N und dann `REJECTED_FALLBACK` auf O.
Die Rücklesung prüft die vollständige Folge der Entwürfe. Der erste Eintrag muss mit der Wurzel für
`contract-b` und der festgelegten alten Prüfsumme übereinstimmen. Der zweite muss an diese Prüfsumme
anschließen. Der Fall prüft den Hash und sämtliche kanonischen Bytes einschließlich `rejectedCode`
und `omitted`. Ein hinzugefügter Attributname oder Wert verletzt diesen Vergleich.

Der SHA-256-Wert des alten Sollinhalts stimmt mit `OLD_HASH` überein. Die zusammengesetzte Konstante
`OMITTED_CONTENT` entspricht bytegenau dem zweiten Sollinhalt.

| Sollinhalt | SHA-256 |
|---|---|
| Bisherige Auswahl | `69f91700c4b73a4d8f0ee76e342717a7d1cf79a1b539c46a89c773e0ca21a0ab` |
| Ausgelassene Auswahl | `0d2fa0a713cde8274c162a24d284142ad4641839a8a6e7fdf2470ef7531ff615` |

Die Mutation schreibt `omitted` auch bei `false`. Auf JDK 21 und 25 meldet `ContractGateTest` bei
`memory` und `memory-checking` die abweichende alte Prüfsumme. Der Primärbericht des Testkits enthält
genau einen Fehler bei `audit-log/PERS-CT-07`. Der rote Testlauf sperrt die Zusammenfassung.
Die Gegenprobe beruht auf der ersten Ergänzung. Der Vertragsfall ist dort und im Lieferstand bytegleich.
Die grünen Primärberichte für Speicher und PostgreSQL weisen genau diesen Portfall mit PASS aus.

### Erwartung für CHAIN_SHARED

`MemoryRegistryAndAudit.kt` verwendet bei dieser Verletzung denselben Kettenschlüssel für beide
Mandanten. Die Rücklesung in B trifft damit auch die Ereignisse aus A. Beide XML-Berichte der ersten
Prüfung zeigen für `audit-log CHAIN_SHARED` genau die Fehler `PERS-CT-07` und `ISO-06`.
`ContractViolationTest.kt` Z. 434 fordert beide. Der vollständige Mengenvergleich in Z. 506 bleibt
erhalten. Auf beiden JDKs bestehen jeweils alle 784 Fälle dieser Klasse und alle 13 von `ContractGateTest`.

### Lieferstand

Das Inhaltsdelta umfasst sieben Dateien. Sein SHA-256-Wert ohne Stempel lautet
`04501501892148f87355ece46043498ea2822deaf2e681a6073335af89eafa79`.
Plan, Sensorindex und Beschreibungen für `make test`, `make contract-test` und `make integration-test`
führen den neuen Nachweis. Die Matrix blieb unverändert. `git diff --check` meldet keinen Befund.

Der letzte Commit enthält allein die 15 Stempel und sechs Messdateien. Namen, Eingänge und PASS stimmen
mit den zwölf frisch gelaufenen Testeinheiten und drei Integrationen überein, alle sechs Messdateien mit
ihren Prüfsummen. Die Protokolle der grünen Läufe belegen Exit 0, 637 bestandene Vertragsfälle,
je 4056 geprüfte Formen auf beiden JDKs ohne Befund sowie erfolgreiche `make gates` und `make stempel-check`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Testkit und Verletzungsprobe | geprüft, ohne Befund |
| Zuordnung in Plan, Sensoren und Primärberichten | geprüft, ohne Befund |
| Nachweiscommit und Laufbelege | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. V-1 ist aus Sicht des Reviews behoben.

**Übergabe:** Freigabe zur erneuten unabhängigen Verifikation von V-1. Die Nachschau lief lesend am
eigenen Archiv und den übergebenen Belegen, ohne eigene Testläufe oder Mutationen. Der E2E-Abschluss
liegt außerhalb dieses Deltas.
