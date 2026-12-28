# Verifikation von slice-073

Prüfstand `0c26d5509` gegen `fc6ddeaa8` auf main. Der [Erstbericht](2026-12-28-slice-073.md),
die [Nachschau](2026-12-28-slice-073-nachschau.md) und die
[letzte Nachprüfung](2026-12-28-slice-073-nachschau-2.md) schließen F-1.

## Abgleich von Plan und Lieferung

§1 und der Abschnitt zur Abgrenzung in §3 entsprechen den drei Lieferpunkten. Die Basiskomposition
folgt [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md). Die Vertragsfälle des Ports bleiben in Welle 002.

1. **Bindung.** `Basiskomposition` leitet `modelPolicyBound` aus dem registrierten Typ `role` ab. Dasselbe Merkmal
   steuert Quellenprüfung, Rechtevergleich, Policy, Lesesicht, Attributprüfung und Berechnung. Die Kombination mit
   einer eigenen Policy scheitert vor dem Verbindungsaufbau. Ohne Rolle bleibt die feste Zuteilung bei slice-769.
   Die Startproben nach SPEC-388 Nr. 1 verlangen die Rollenquelle und die Policy-Daten vor dem Verbindungsaufbau.
   Der Schlüssel für die Berechtigungsabfragen bleibt bei slice-514.
2. **Modell.** `zugang.json` enthält den positiven und den negativen Prüffall für `rulepackage.submit`.
   Die Regeln lesen `call.permissions` und die wirksame Berechtigung `reports.read`.
   Der Aufrufer `bootstrap` hat keine Identitätsbindung und keine Erlaubnis. Erst die Testinstallation liefert die
   Schlüssel und die Freigabe. Beide Anleitungen erläutern die Bindung.
   Die zusätzliche Aktivitätsprüfung in `RulePackageCatalog` setzt SPEC-384 Nr. 6 c) um.
   Eine Ablehnung trägt beim Einreichen und Aktivieren den Modellbezug im Audit, wie F-1 verlangt.
3. **Weg.** Z-7 hält Quellbezug, Rolle und Zielkennung gleich und ändert den Namen des Ziels. Z-8 prüft für dieselbe
   Person die Antwort vor der Zuweisung, mit der Zuweisung und nach deren Ende. Z-9 prüft am passenden Rechenwert
   das Scheitern bei eigener Veranlassung. Dazu passen SPEC-384 Nr. 2, SPEC-385 Nr. 2 und SPEC-386 Nr. 8.
   Der verspätete Ereignisweg liegt bei slice-768, die externe Anbindung unter dem Modell bei slice-769.

Neben den geplanten Fixtures versorgt der Diff die Schemaabfrage von slice-796, die geschützte Berechnung und
die Prozessfälle. Die Setups schreiben ihre Ausgangsobjekte über die Speicherports. Die Komposition mit Modell
prüft die nachfolgenden Befehle. Die Matrix liegt nach der Übernahme von main vor.

## Sensoren und Gegenproben

- Das Protokoll `073-g3` belegt auf `571c69c02` die Gates mit 602 erfolgreichen Vertragsfällen, null Befunden im
  Formnachweis beider JDKs und null Fällen unter der Abdeckungsgrenze. Der lokale Gate-Nachweis trägt diesen Commit.
  Der anschließende Diff bis zum Prüfstand enthält allein den zweiten Nachschaubericht.
- `make spec-abdeckung` in `073-spec3` zählt 4430 Fälle mit Kennung und null Befunde. Die neuen Fälle tragen ihre
  Kennungen im KDoc. Die Umzugsbilanz hat keinen Befund.
- Mein `make stempel-check` auf dem Prüfstand endet mit Exit 0. Die Integrations- und Generatorstempel sind gültig.

| Zelle | Roter Fall im isolierten Aufbau |
|---|---|
| Z-1 | Bei ausgeschalteter Modellbindung erlaubt die feste Zuteilung die Anlage vor der Freigabe. |
| Z-2 | Die erzwungene Modellbindung ohne Rolle bricht die Anlage im Identitätsprofil. |
| Z-3 | Fehlende Archivprüfung, erlaubte eigene Policy neben dem Modell und falsche Rollenerkennung fallen auf. |
| Z-4 | Eine Policy-Frage bei der Modellaktivierung verweigert dem Principal ohne Rechte die erste Aktivierung. |
| Z-5 | Eine Freigabe genügt oder die Sperre entfällt je einzeln beim Einreichen und Aktivieren. Die Abweisung fehlt. |
| Z-6 | Die Aktivierung beim Aufbau der Fixture verletzt die leere Anfangslage vor dem ersten Befehl. |
| Z-7 | Ohne Zielbedingung der Erlaubnis im aktiven Modell bleibt das abweichende Ziel erlaubt (Zeile 51). |
| Z-8 | Das ausgelassene Ende lässt eine Zuweisung stehen. Lesen beendeter Rollen lässt den Lesezugriff bestehen. |
| Z-9 | Fehlender Urheber im Vergleich führt zur verbotenen Zuweisung in `assertRejected`. |

Die Unit-Protokolle `073-m2`, `073-m23` und `073-m3b` benennen die betroffenen Startfälle. Im Durchstich
habe ich die getrennten Ergebnisse zu `false073`, `ask073`, `sign073`, `sub073`, `active073`,
`startup073`, `graph073`, `end073`, `ended073` und `ownred073` gelesen.

Der reine Austausch des Ports in `fallback073` scheitert erst nach der Aktivierung. Ohne feste Erlaubnis für den
Attributschreibzugriff bleibt die negative Probe dabei grün. Die ausgeschaltete Modellbindung in `false073` erfasst
auch die Attributprüfung und macht die Abweisung vor der Freigabe rot.
Für Z-7 trägt allein der Lauf am aktiven Modell mit unveränderter Verbotsregel die Unterscheidung nach dem Umbenennen.
Vom grünen Ausgangsstand `8f3a6cb47` bis zum Prüfstand änderten sich allein Markdown-Dateien.

## Übergabe

Alle drei Lieferpunkte bestätigt. Weiter an die Validierung. Die Referenzanwendung löst gemäß SPEC-542 Anm. 10
Nr. 7 beide E2E-Läufe aus. Die Closure hält je Lauf Stand und Exit fest und übernimmt Lerneintrag,
Risikoausgang und Beobachtungen. Die drei Paarungen prüft die Wellen-Closure.
