# Review-Report: slice-446 — 2026-12-29

**Review-Art:** Code, unabhängige Nachschau

**Gegenstand:** slice-446 ab `ba0d7988e` auf `main`. Geprüft sind die Korrekturen zum
[Erstbericht](2026-12-29-slice-446.md) vom Plan-Nachtrag „Gegenfälle zu Aufbau, Nachprobe und Teilvermerk planen“
bis „Abdeckung und Stempel der korrigierten Vertragsfälle nachführen“.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 · **Datum:** 2026-12-29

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

- slice-446 §3 Nr. 4 und 8 mit der Tabelle zur Nacharbeit, Erstbericht F-1 bis F-3 und `AGENTS.md` §3 und §4.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), `ARC-034`,
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Suche in der Spezifikation nach `ContractEnvironment`, `withCurrentContext`, `OBS-CT-03`, `MSG-CT-10`,
  `MSG-CT-13`, `TGT-CT-01` und `teil`. Gelesen sind `SPEC-087`, `SPEC-299` Nr. 2 c) und d) (1),
  `SPEC-429` Nr. 11 und 14 b), `SPEC-450` Nr. 10 und `SPEC-455` Nr. 7.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | MEDIUM | Hält die Steuerung den zweiten Knoten an und wirft danach, läuft nur der erste wieder an. Auch bei einer erst nach der Zustandsänderung werfenden Speichersperre in `MSG-CT-02` fehlt der Versuch, die Störung vor der Nachprobe aufzuheben. | `SPEC-299` Nr. 2 d) (1), `SPEC-087`, slice-446 Nr. 4 | `ContractCases.kt` · `fixtureCall { setReachable(false) }`, `MessagingContract.kt` · `duringOutage({ setNodeRunning(node, it) })` und `impair()` | ja, `make test` mit nach dem Anhalten werfender Steuerung und Beobachtung der Knoten bei der Nachprobe | Selbst ausgelöster Ausfall bleibt bis zur Nachprobe bestehen |

## Ausgang je Erstbefund

- **F-1 geschlossen.** `fixtureCall` erfasst den Export auch im Hintergrund. `getOrThrow()` erhält dessen
  `ContractError`. Das Kontextmittel und der Adapterblock liefern eigene Ergebnisse. Die Ausnahme des Mittels
  ergibt `ERROR`, die unerwartete `IllegalStateException` des Adapters im Block ergibt `FAIL`.
- **F-2 teilweise geschlossen.** `TGT-CT-01` setzt das Ziel auch nach verletztem Orakel zurück. Nach erfolgreich
  ausgelöster Störung räumt `MSG-CT-13` beide Knoten auch beim Vertragsbruch auf. Die verbleibende Lücke betrifft
  den Aufruf, der die Störung auslöst. Bei seiner Ausnahme erreicht der Ablauf den zugehörigen `use`-Block
  nicht mehr. Die Einstufung als `ERROR` stimmt, der Zustand der Testinstanz bleibt gestört.
  Die Nacharbeit braucht die vollständige Abdeckung dieser Klasse für `duringOutage` und `refusesPublish`.
  Der gemeinsame Helfer steuert neben Brokerknoten, Verbrauchern, Leserecht und Erreichbarkeit auch Archiv,
  Verwahrung, Schlüssel, Rollen, Engine und Empfänger. `MSG-CT-14` entfernt den führenden Knoten planmäßig dauerhaft.
- **F-3 geschlossen.** `observe` wertet `partialWhen` bei `PASS` und `FAIL` aus. Der Fall zur fälschlichen
  Bestätigung von `REQUIRED` prüft den Vermerk und `MSG-CT-10 (Teil)` in der JUnit-Ausgabe. `ERROR` bleibt ohne Vermerk.

## Prüfpfade und Belege

Die drei Aufrufe von `make test` im separaten Mutationsbaum endeten jeweils mit Exit 2. Die alten Blob-Kennungen
der drei Dateien `rotation.patch` stimmen mit dem geprüften Quellstand überein. Das Skript
`446-review-mutation.sh`, das Protokoll `reviewmut446.log` und die JUnit-Dateien zu JDK 21 und 25 belegen
gebündelte Änderungen. Die einzelnen Fehler lassen sich an folgenden Stellen zuordnen.

| Lauf | Beobachtung im XML |
|---|---|
| A | Exportprüfung rot bei `OBS-CT-01`, Adapterfehler im Kontext fehlt in `failures`, der dynamische Vermerk fehlt bei `MSG-CT-10`. Beide `ContractGateTest` melden unerreichbare Testinstanzen für `TGT-CT-01` bzw. `MSG-CT-13`. |
| B | Die Prüfung des Kontextmittels scheitert. `MSG-CT-10` ohne Leserecht und `MSG-CT-12` mit verändertem Ziel ergeben jeweils `ERROR` bei der Nachprobe. |
| C | Der als Orakelbruch gewertete Export fällt bei `OBS-CT-03` auf. Die angehaltenen Verbraucher verhindern die Zustellung bei `MSG-CT-06`, `-07` und `-14` und die Nachprobe meldet die Störung. |

A scheitert schon an der Erwartung für den vertragskonformen Adapter, bevor die neuen Tests den Orakelbruch
erreichen. Beide Orakelbruchzweige sind im Quelltext geprüft. B unterdrückt die Zielwiederherstellung allein in
`MSG-CT-12`. Keiner der Läufe lässt das Störmittel nach seiner Wirkung werfen.

`fix446g.log` belegt Exit 0, den Lauf beider Testkit-Tasks, 602 bestandene Vertragsfälle und die Matrix ohne
Formbefund. Die Nachschau führte `git diff --check` aus und las die Laufbelege. Sie startete keinen Build.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` | geprüft, ohne weiteren Befund an Kontext, Export, Teilvermerk oder Wiederherstellung nach erfolgreichem Eingriff |
| `blf/testing/blf-testing/src/test`, `src/testFixtures` | geprüft, ohne weiteren Befund an den Orakeln und der Probe der verbleibenden Knoten |
| `iam/testing/open-iam-testing/src/main`, `src/test` | geprüft, ohne Befund an Lesefehler, Zurücksetzen und Nachprobe |
| `docs/plan/planning`, `docs/developer` | geprüft, ohne weiteren Befund an Nacharbeit und Matrix |
| `harness`, `harness/sensors`, `stempel` | geprüft, ohne weiteren Befund an Sensorbeschreibung und Zuordnung der Belege |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Selbst ausgelöster Ausfall bleibt bis zur Nachprobe bestehen

## Verdikt

**Merge-blockierend:** ja. F-2 bleibt bei einer Ausnahme nach wirksamer Störung offen.

**Übergabe:** F-2 an den Implementer zur Abdeckung der gesamten Klasse und erneuten unabhängigen Nachschau.
Die Klasse geht an die Closure von slice-446. Die Verifikation bleibt getrennt.
