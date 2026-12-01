# Review-Report: slice-004 — Nachtrag — 2026-12-01

**Review-Art:** Code, kurzer Blick auf die Korrekturen nach der Nachschau
(`docs/reviews/2026-12-01-slice-004-nachschau.md`); keine volle Runde, kein HIGH offen.
**Gegenstand:** slice-004, Commits `bfc5348`, `743b503`, `a545992`, `fb9b4d2`, `ef773df` (Stand `ef773df`).
**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01
**Eingangs-Kontext:** Nachschau N1 bis N5; [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7 und
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (beide Proposed);
Diff `7d8c36a..ef773df` (Spezifikation, `tools/repo/architecture/technik.txt`, die neuen Fixtures mit ihren Dateien
`erwartet`).
**Grenze dieses Blicks:** Gelesen wurden der Spec-Diff, die Technik-Liste und die Erwartungen der neuen Fixtures;
Mutationen und Proben liefen nicht. Belegt ist der Stand durch `make gates` auf `ef773df` (Exit 0, 41 von 41 Fixtures
wie erwartet), gelaufen auf w1.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| L-a | LOW | Die Import-Liste der Registries der Anbieter unter `io.micrometer.*` ist aufgezählt (`datadog`, `newrelic`, `prometheus`, `statsd`, `dynatrace`, `signalfx`, `elastic`, `influx`, `otlp`); eine andere Registry (etwa `io.micrometer.azuremonitor`, `stackdriver`, `cloudwatch`, `wavefront`) fällt in der Integration für Spring Boot unter die neue Klasse `micrometer` und bleibt per Import grün; die Maven-Koordinate `micrometer-registry-` fängt sie nur bei deklarierter Abhängigkeit. `io.micrometer.prometheus` steht ohne abschließenden Punkt. | `SPEC-076` c), `HEX-02` | `tools/repo/architecture/technik.txt` · Zeilen `telemetrie-anbieter`, `micrometer` | ja — Import `io.micrometer.azuremonitor` im Starter | Zusage eines Wächters gilt am Rand nicht |
| L-b | LOW | `io.micrometer.otlp.` steht als Exporter eines Anbieters in der verbotenen Liste; OTLP ist produktneutral, und `ARCH-NEG-08` unterscheidet den OTLP-Exporter von denen der Anbieter. Ob `micrometer-registry-otlp` in der Integration verboten sein soll, entscheidet die Closure. | `SPEC-076` c), `ARCH-NEG-08` (`SPEC-082`) | `tools/repo/architecture/technik.txt` · Zeile `telemetrie-anbieter` | ja | Festlegung zuerst im Code |

## Bestätigt ohne Befund

| Bereich | Ergebnis |
|---|---|
| `SPEC-279` Nr. 5 | entspricht [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7: Port am Namen oder an der Nutzung an der Grenze, im Domain-Modell allein an der Implementierung; Typverweis kein Aufruf; Vertrag zwischen Fachmodulen kein Port |
| N2 | `TYPMODUL-JDK` erwartet `FAIL SPEC-076.d` für `java.sql.Timestamp` in `open-iam-identity-types` |
| N4 | `HEX-05-ADAPTER-SCHNITTSTELLE-KERN` erwartet `FAIL HEX-05` in `blf-engine`; die dafür nötige Kante zum Adapter ist per Ausnahme `AUS-905` als `PASS` geführt |
| Nutzung an der Grenze | `HEX05-GRENZE-DOMAIN` und `HEX05-GRENZE-KOMPOSITION` erwarten `FAIL HEX-05`; `ARCH-NEG-17-domain` erwartet `FAIL HEX-05` |
| Gegenproben | `GEGENPROBE-TYPVERWEIS`, `-VERTRAG-FACHMODULE`, `-DOMAIN-AUFRUF`, `-MICROMETER-STARTER`, `-SNAPPY`, `-TYPMODUL` erwarten Exit 0 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Verdikt:** nicht merge-blockierend. L-a und L-b hat die Verifikation als V-4 und V-5 bestätigt
(`docs/reviews/2026-12-01-slice-004-verifikation.md`); ihr Ausgang gehört in die Closure.

## Zweiter kurzer Blick: Stand `6a73595`

**Gegenstand:** Korrekturen nach der Verifikation (`docs/reviews/2026-12-01-slice-004-verifikation.md`), Commits
`fcd4ec7` und `6a73595`. **Grenze:** gelesen wurden Diff, `technik.txt` und die Dateien `erwartet`; keine eigenen
Mutationen. Gates laut Implementer grün mit 46 von 46 Fixtures.

| Befund der Verifikation | Stand | Beleg |
|---|---|---|
| V-1 | behoben | `ARCH-NEG-08` erwartet `FAIL HEX-02` für `io.micrometer:micrometer-registry-datadog`; `GEGENPROBE-OTLP-ADAPTER` Exit 0 |
| V-3 | behoben | `AUSNAHME-HEX02-KERN` Exit 2 (Ausnahme im Kern ungültig); `GEGENPROBE-AUSNAHME-HEX02-ANWENDUNG` Exit 0 mit `exceptionId` |
| V-4 (L-a) | behoben | Gruppe `io.micrometer` ist als Ganzes Export eines Anbieters, ausgenommen die produktneutralen Teile und die OTLP-Registry; `MICROMETER-REGISTRY-STACKDRIVER` erwartet `FAIL HEX-03` |
| V-5 (L-b) | behoben | OTLP-Registry allein in `blf-observability-otel` erlaubt |
| V-8 | behoben | `TYPMODUL-JAVA-LANG` erwartet `FAIL SPEC-076.d` für `java.lang.ProcessBuilder` und `java.lang.Thread` |

Kein neuer Befund.

## Dritter kurzer Blick: Stand `7dcfd80`

**Gegenstand:** Folgepflichten aus der nachgezogenen
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (Nr. 2 und 3), Commits
`d7214d1`, `1602a15`, `7dcfd80`. **Grenze:** gelesen wurden Diff von Spezifikation, `.a-check.yml` und `Regeln.kt` sowie
die Dateien `erwartet`; keine eigenen Mutationen. Gates laut Implementer grün mit 48 von 48 Fixtures.

| Folgepflicht | Stand | Beleg |
|---|---|---|
| (1) Kanten nach `iam-types` | umgesetzt | 17 Kanten aus allen Schichten außer `kern-port`, `kern-domain`, `kern`; Pakete der zweiten Rolle eines Kern-Moduls mit eigener Schicht |
| (2) Regel-ID | umgesetzt | `Regeln.kt`: Quelle Kern, Ziel Anwendung oder Deklaration ergibt `HEX-05`, in beiden Funktionen |
| (3) Fixtures | umgesetzt | `ARCH-NEG-09-typmodul` erwartet zweimal `FAIL HEX-05 blf-engine` (Build-Datei und Import); `TYPMODUL-ALS-ZIEL` erwartet `FAIL HEX-04 open-iam-connector-scim` |
| (4) Spezifikation | umgesetzt | `SPEC-279` Nr. 5 mit dem angekündigten Satz, Zeile in der Historie |
| (5), (6) Sensor und Plan | umgesetzt | laut Diff; nicht inhaltlich geprüft |

Kein neuer Befund.
