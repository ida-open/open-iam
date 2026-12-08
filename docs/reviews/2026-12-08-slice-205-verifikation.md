# Verifikation von slice-205 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `136b529a4b26084d7847b6ecd3a0aaed24e3ab1b` auf der Basis von `6b692d50`.
V-1 wurde in `d9826858` korrigiert. `0bc564d4` präzisiert die öffentliche Fixture-KDoc.

## Eingangs-Kontext

- `slice-205` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. Die Spezifikationsentscheidungen `81563eb3`
  und `f1ad3bd4` sind Vorfahren des Prüfstands.
- Maßstab sind `SPEC-408`, `SPEC-483`, `SPEC-288`, `SPEC-126`, `SPEC-119` Nr. 3 und `SPEC-348`
  Nr. 2, 4–6 und 13. Der [Erstreview](2026-12-08-slice-205-code-review.md) und die
  [letzte Nachschau](2026-12-08-slice-205-code-review-r5.md) liegen vor.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `GATES_EXIT=0` auf dem vollständigen Prüfcommit, bestätigt durch den Gate-Marker. Architektur, SOLID und Dokumentationsprüfung meldeten null Befunde. Die Stempel-Selbstprobe hatte 254 Fälle ohne Abweichung. Protokoll `open-iam-slice-205-136b529a-gates.log`. |
| Vertragsberichte | 541 PASS, davon 396 BLF aus übernommenem Beleg und 145 IAM aus dem gefahrenen Testkit. JSON und Vertrags-JUnit-XML stimmen in Fallkennung, Adapter, Port und Teil-Markierung überein, beide Modulberichte in ihren Bytes mit dem gültigen Beleg. Darunter 9 MAP-, 11 ADP- und 16 POR-Fälle. |
| JDK 21 und 25 | Je 1.557 IAM-Testkit-Tests ohne Fehler, Fehlschläge und Auslassungen. `TYPE_PERMISSION_NEEDS_ORDER` verlangt genau `POR-SC-02/-08`, `LIST_REQUIRES_SHARED_OBJECT` genau `POR-SC-02`. Die Gegenproben an externer Kontokennung, Zielbindung und Paarversion färben je `POR-SC-13`. `OWN_PERSON_LABEL_MATCH` färbt allein `POR-SC-05`. `DECISION_KEEPS_VERSION` färbt `POR-SC-04/-05`. Die zugehörigen JUnit-Katalogprüfungen sind auf beiden JDKs grün. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im separaten Arbeitsbaum auf dem Vorfahren `567519d0` jeweils mit Exit 0. Die XML-Berichte weisen 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen aus. Der Quellabstand ist unten dokumentiert. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). |
| Verifier-Diff | `git diff --check 6b692d50 136b529a` endete mit Exit 0. Der Gate-Lauf änderte im festen Prüfbaum nur die Beleggruppe der betroffenen IAM-Testkit-Einheiten. |

Der Durchstichstand `567519d0` ist Vorfahr von `136b529a`.
Seit dem Durchstich änderten sich `ProvisioningOrderContract.kt`, `ProvisioningOrderCatalog.kt`
und `MemoryProvisioningOrders.kt` im IAM-Testkit für V-1. In `AccessFixture.kt` änderte sich nur
die Beschreibung des Personenmarkers. Hinzu kamen die erzeugten Dateien der Beleggruppe
`stempel/test-open-iam-testing-jdk21` samt JSON/XML und `stempel/test-open-iam-testing-jdk25`.
Die Laufzeitquellen, der Durchstichaufbau und seine Konfiguration sind identisch.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Fragen 1–3 · Reihenfolge und offene Änderung | `POR-SC-03` und `MAP-SC-09`/`ADP-SC-09` trennen Berechtigung vor `limit` von Filter und Ziel. Bei berechtigter Auftragsliste ergeben unbekannte Filterkennungen eine leere Seite. `POR-SC-04` und `MAP-SC-04`/`ADP-SC-04` verlangen `ACCESS_DENIED` bei unbekannter Kennung ohne Recht. `openChange` beobachtet Art und `PENDING` sowie `null` nach dem Übergang. |
| Fragen 4–8 · Zielentscheidungen und Version | `MAP-SC-03`/`ADP-SC-03` lassen den berechtigten Vorlegenden bei aktiver Identität selbst ablehnen und prüfen die Personenunterscheidung bei Freigabe. Die Startversion ist 1. `MAP-SC-05`/`ADP-SC-05` unterscheiden alte und um eins erhöhte Endversion anhand des Konflikts. `POR-SC-04` belegt Version und Wirkung bei `RESUME`, `DISCARD`, `RENEW` und die unveränderte alte Version beim Neustellen. `ADP-SC-10` beobachtet den Verfall auch bei bereits ausgeschalteter Erstübernahme. Fehlende Fehlercodes sind im Bericht vermerkt. |
| Frage 9 · Person am Auftrag | `POR-SC-05` weist die Entscheidung über die eigene Identität sowie über einen zweiten Principal derselben Identität ab. Ein Auftrag für eine zweite eigenständige PERSON-Identität mit gleichem Fixture-Marker erreicht nach autorisiertem RESUME den Zustand `RECONCILING` und die Version +1. Die Gegenprobe, die den Marker fälschlich als Personenzuordnung behandelt, färbt genau diesen Fall. |
| Fragen 11–15 · Sammel-Wiederaufnahme | `POR-SC-07` prüft die UUID-Byteordnung und den Versionsschritt jedes aufgenommenen Auftrags. `POR-SC-08` prüft `ANY_OF_TYPE` für Quelltypen der Abbildung auch ohne Aufträge und beobachtet eine Aufnahme ohne Leserecht. `POR-SC-09` belegt bei leerer Menge die Reihenfolge Typberechtigung, Identitätsbedingung und leeres Ergebnis. `POR-SC-02` prüft getrennte Rechte an zwei Quellobjekten desselben Typs bei leerer Liste. |
| Fragen 16–20 · Zulässige Kontofreigabe | `POR-SC-11` beobachtet UTF-8-Byteordnung und leere Listen für Identitäten vor `DELETED`. `POR-SC-12` und `POR-SC-15` prüfen objektbezogene Rechte und die Abweisung ohne Existenzaussage. `POR-SC-13` bestätigt eine permutierte Zielmenge und schließt bereits freigegebene Ziele aus. `POR-SC-14` weist doppelte Kennungen und unzulässige Zustände ab. `POR-SC-16` verlangt bei derselben `commandId` und vertauschter Liste `COMMAND_ID_CONFLICT`. |
| Fragen 21–22 · Beobachtung der Freigabe | `POR-SC-13` vergleicht den unveränderten Auftrag; `ProvisioningReleaseObservation` liest außerdem Zielbindung, Paarversion und Kontodaten vor und nach der Freigabe und beobachtet den vollständigen `ActorRecord`. Gegenproben verändern einzelne Felder bei bleibender Existenz. `ReleaseRecord.confirmedBy: String` bleibt lesbar; die Berichtgrenze führt Beobachtungen an, die der Aufbau auslässt. |
| Frage 10 · Produktiver Träger | `slice-248` steht seit `6b692d50` in `open/` und in der Roadmap von `wave-005-iam`. §1 und §2 tragen Fehleintrag, Quarantäne, die produktive Berechtigungsprüfung am Quellobjekt, Wiederholung nach Abweisung, Audit, Ereignisse und Systemkontexte. Der Start wartet auf die aufrufbaren produktiven Pfade und ihren Zustand. |
| Doku und Register | Teil-Vermerke und Sensorbeschreibung stimmen mit beobachtetem Aufbau und reportierten Fällen überein. Für die neu eingeführten typbezogenen Pflichtbelege verlangt das Testkit `ProvisioningOrderTypeFixture`. Die optionale Freigabesicht trägt den Umfang im dynamischen Teil-Vermerk. |

Die Berichte benennen außerdem Zustands- und Auditanteile, die der Testaufbau am Port nicht beobachtet.
Die fehlenden Fehlercodes erscheinen als Teil-Vermerk, insbesondere `ACCOUNT_RELEASE_INVALID` und
`PROVISIONING_RESUME_REJECTED`. Bei der Kontofreigabe bleiben die vollständige Wirkung im Produkt und
die ausdrücklich genannten unbeobachteten Felder bei ihren geplanten Trägern.

## Verdikt

V-1 ist behoben. Die fachlichen Lieferpunkte, Dokumentation, der unabhängige Review und die
Pflichtläufe sind belegt. Der Planner hält Risikoausgänge, Lerneintrag und die Behandlung des
Beobachtungs-Registers in der Closure fest. Die Wellen-Closure prüft die drei Paarungen.
