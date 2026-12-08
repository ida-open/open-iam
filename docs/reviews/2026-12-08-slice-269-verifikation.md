# Verifikation · slice-269 · 2026-12-08

**Rolle** Verifier · **Hauptstand** `cf02d2dad63ad08389d27a4a9c93bcad6abc499d` · **Durchstich-Prüfling**
`fe79c38efa6b04a82bd1f99cd3f107823ad8b683` · **Herkunft** `a20cc9c720e11f49b3445c1b6ebe76a40a88ff53`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die dokumentarischen Closure-Schritte stehen
unten.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ,
[ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) , SPEC-041, SPEC-185, SPEC-336,
SPEC-441/442 und SPEC-463, Slice-DoD und die unabhängigen Reviews R1 und R2. Gegen den Herkunftsdiff seit `908669fd`
sind 15 von 22 berührten Pfaden bytegleich, einschließlich der Löschung der lokalen Schlüsselliste der Messung. Die
übrigen sieben Pfade sind die Dokumente `harness/README.md` und `docs/developer/bauen-und-testen.md` ,
`RulePackageCatalog.kt` , `Basiskomposition.kt` , `Referenzschema.kt` sowie `GanzerWegTest.kt` und `ProzessTest.kt`
. Die Kurzbeschreibung des PostgreSQL-Sensors in `harness/sensors/durchstich.md` ist in der Integration zusätzlich
fortgeschrieben. `git diff --check` auf dem integrierten Diff ist grün.

Die Zusammenführung erhält Betreiberbindungen mit der expliziten Annahme und den installationsweiten Claims, den
registrierten Snapshot und die typisierten Auditkomponenten. `Basiskomposition` übergibt denselben produktiven
RecordStore, Mandantenport und Auditwriter an `TenantAllowlist` , die zugleich den aktuellen Stand für den Katalog
liefert. Die Initialisierung bindet beide Schemaressourcen `blf-catalog` und `blf-security` . Der spezielle
Konstruktorparameter des RecordStore betrifft nur Installationstabellen, während `blf_allowlist` den Mandanten immer
als Transaktionsscope und Teil seines Primärschlüssels führt. Die Referenzdurchstiche übergeben die
Mandanten-Freigabeliste nach der Anlage. Durchstich und Messung rekonstruieren die gespeicherten typisierten
Audit-Payloads beim Nachrechnen der Kette.

Die Verifikation fand in der Zusammenführung zwei veraltete KDoc-Aussagen zur aktuellen Schlüsselquelle und zur
Freigebertrennung. Der unabhängig geprüfte Diff `fe79c38e..cf02d2da` ändert ausschließlich die KDoc-Zeilen von
`Basiskomposition.kt` und `RulePackageCatalog.kt` . Die aktuelle Liste kommt aus dem Port, die Altschlüsselquelle
wird nur für unversionierte Belege genutzt. Die Freigeberprüfung vergleicht Schlüssel und Principals. Der
Personenvergleich über zugeordnete Identitäten bleibt Folgearbeit. Das ausführbare Verhalten aller drei Durchstiche
ist damit identisch.

## Plan, Code und beobachtete Nachweise

| Zusage | Verifikation |
|---|---|
| Vollständige Mandantenliste, geprüfte Schlüssel, atomare Version und Audit | `TenantAllowlist` prüft aktiven Mandanten, liest den alten Vollstand und schreibt nächste Version und `ALLOWLIST_CHANGE` in derselben PostgreSQL-Transaktion. Versionskonflikte werden begrenzt wiederholt. Version 0 bezeichnet den ungespeicherten Anfangszustand. Gleichheit ignoriert Eingabereihenfolge und bewahrt Version und Audit. Die Version und die typisierten hinzugefügten, entfernten und geänderten Schlüsselkennungen sind im Audit wieder auslesbar. Der Validierungsweg prüft kanonisches Base64/SPKI und die Form einschließlich tatsächlicher öffentlicher Kurvenpunkte für Ed25519 und P-256. |
| Aktueller und historischer Schlüsselbestand | Katalogempfang hält je Unterschrift die tatsächliche Allowlist-Version. Aktivierung liest den derzeit übernommenen Stand und prüft Signatur und Gültigkeit. Historisches Laden bindet jede Unterschrift an den historisch referenzierten Schlüssel und Principal. Der gemischte Altbeleg nutzt je Unterschrift seine versionierte beziehungsweise explizite historische Quelle. Entfernung, Ersetzung, Ablauf und Widerruf betreffen neue Aktivierungen. Zwei Mandanten und zwei Replikate belegen Scope-Trennung und lückenlose Übernahme. |
| Persistenzfehler, fachliche Abweisung und Wiederfreigabe | Beim Übernahme-/Auditfehler bleibt die alte Version samt Schlüssel erhalten. `TransactionFailed` mit Persistenzfehler sperrt Aktivierungen nur auf der meldenden Instanz, bis ihre Übergabe gelingt. Eine gültige unveränderte Übergabe hebt die Sperre auf. Historisches Laden bleibt möglich. Ungültige Listen mit erfolgreichem REJECTED-Audit behalten den übernommenen Stand und erlauben Aktivierungen gegen ihn. Die Tests erzwingen einen Commit-/Auditfehler und eine tatsächliche Abweisung im produktiven Auditwriter. |
| Betreiberpfad und Messung | `docs/user/autorisierung-einrichten.md` dokumentiert die Mandantenübernahme und den Übergang von der Altschlüsselquelle. Die Messsteuerung übergibt über den öffentlichen Allowlist-Port. Replikate lesen aus PostgreSQL. Die Messung rekonstruiert den vollständigen typisierten Ketteninhalt. |

## Sensoren und Gegenbelege

- Herkunft `a20cc9c7` PostgreSQL 161/161, jeweils ohne Fehler und Skips. Gegenprobe zur selben Herkunft 161 Fälle
  mit neun vorgesehenen Fehlschlägen. Sechs falsch zugelassene Kurvenpunkte, Verlust der historischen Prüfung,
  unpassender Fehlertyp des realen Auditwriters und ausgebliebene lokale Aktivierungssperre sind anhand der Roh-XML
  getrennt erkennbar. Belege `/tmp/open-iam-slice-269-a20cc9c7-xml` , `/tmp/open-iam-slice-269-rot-xml` und
  `/tmp/open-iam-slice-269-rot-r3.patch` .
- Mini-Messung mit 24 Aufträgen je Konfiguration. Ein Replikat verarbeitet 24, zwei verarbeiten 16/8. Restbestand 0,
  Mehrfachübernahmen 0, gleicher Digest `4bc631fd9a2bc68b` . Die Messorakel erkennen 14 von 14 Gegenproben. Die
  unabhängige CSV-Zählung enthält genau 24 bzw. 16/8 festgeschriebene Schreibvorgänge. Das Protokoll und die
  Rechte-CSV liegen unter `/tmp/open-iam-slice-269-mini-messung.txt` und
  `/tmp/open-iam-slice-269-mini-messung.txt.rechte.csv` .
- `make gates` endete auf Hauptstand `cf02d2da` mit Exit 0. Die Gate-Datei `.harness/state/gates-passed.head` nennt
  den gleichen SHA. SOLID meldet 0 Befunde, der Vertragssensor 556 PASS und 0 FAIL, die Stempel-Selbstprobe 254
  erwartete Ergebnisse. 38 von 44 Einheiten wurden übernommen. Vier Teststempel aus BLF-Katalog und
  Referenzanwendung wurden auf JDK 21 und 25 neu geschrieben. Log `/tmp/open-iam-wave003-269-gates.log` .
- `make durchstich` , `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `fe79c38e` jeweils mit
  Exit 0. Das Roh-XML enthält 173, 13 und einen Fall ohne Fehler und Skips. Die PostgreSQL-Gruppe enthält alle 13
  Allowlist-Fälle sowie die bestehenden 9 Betreiberbindungs- und 12 Neuberechnungsfälle. Die oben geprüfte
  KDoc-Differenz erhält die Aussage auf `cf02d2da` . XML-Archiv, SHA, drei Logs und Exitdateien liegen unter
  `/tmp/open-iam-wave003-269-db.0ScLA5` .

## Liefergrenzen und Ablage

Der gelieferte Port übernimmt Mandantenlisten. Die Installations-Allowlist folgt beim Installationsmodell. Slice 267
nutzt den integrierten Übernahmepfad. Das Risiko einer neuen Aktivierung mit historischen Schlüsseln ist durch die
getrennten Laufzeitorakel und Gegenprobe abgedeckt. Für Closure bleiben die Ablage von Review und Verifikation,
Lerneintrag, Register und Risikoausgang sowie die Paarungsprüfung bei der Wellen-Closure.
