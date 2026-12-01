# ADR-0063: Gepinnte Werkzeuge für Build und Gates, Testumgebungen mit Docker Compose

**Status:** Accepted

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)

**Schärft:** [`SPEC-487`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)

## Kontext

Build, Tests und Gates müssen auf jedem Rechner mit denselben Werkzeugversionen laufen, auch auf einem frisch
eingerichteten. Integrations- und E2E-Tests brauchen Datenbanken, Identity Provider, Broker und Verzeichnisdienste in
reproduzierbarem Zustand ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) g)). Entwicklerinnen und
Entwickler arbeiten mit IDE und Shell direkt auf ihrem Rechner.

Annahmen: ein Rechner mit Linux x86_64, der diesem Projekt allein dient; Docker mit Compose ist vorhanden.

## Entscheidung

Wir wählen **gepinnte Werkzeuge mit Versionsprüfung für Build und Gates und Docker Compose für die Testumgebungen**.

1. **Pins im Repository.** Tag und Digest des Doku-Werkzeugs führt `d-check.mk`. Werkzeuge für Build und Tests, die
   der Rechner bereitstellt (Programme, die vor dem Build vorhanden sein müssen, etwa die JDKs), führt
   `tools/repo/tool-pins.txt` mit Version, Adresse und SHA-256. Was der Build selbst bezieht (etwa Build-Werkzeug über
   einen Wrapper, Compiler, Plugins und Prüfbibliotheken), pinnt die Build-Konfiguration im Repository mit fester
   Version und Prüfsumme; mit welchem Mechanismus, legt diese ADR nicht fest, erprobt ist keiner.
2. **Einrichtung.** Das Skript `.viper.sh` im Wurzelverzeichnis legt die gepinnten Werkzeuge ab, verknüpft sie in
   `~/.local/bin` und vergleicht die gemeldete Version.
3. **Prüfung.** Die Umgebungsprüfung steht in der Gate-Kette
   ([`SPEC-487`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)).
4. **Testumgebungen.** Dienste, die als Container laufen (Datenbanken, Identity Provider, Broker, Verzeichnisdienste und
   andere), starten mit Docker Compose aus per Digest gepinnten Images. Der Testcode erhält Endpunkte und
   Testzugangsdaten aus der Umgebung. Nicht unter Compose fallen die Cluster-Umgebung des Kubernetes-Deployments (Kind,
   k3d oder gleichwertig, [`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix)),
   deren Werkzeug nach Nr. 1 und deren Images per Digest gepinnt sind, und Testdoubles ohne eigenes Image, die der
   Testlauf selbst startet.
5. **Werkzeuge als Image.** Ein Werkzeug, das allein als Image vorliegt, läuft per Digest gepinnt in einem Container.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Build, Tests und Gates vollständig in Containern | Die Umgebung ist vollständig festgelegt und isoliert; der Rechner braucht nur Docker | IDE und lokale Läufe brauchen eine zweite Einrichtung; Tests, die Umgebungen starten, brauchen aus dem Container Zugriff auf die Container-Laufzeit |
| B — Werkzeuge aus der Paketverwaltung ohne Versionsprüfung | Kaum Aufwand | Versionen laufen auseinander, ein Ergebnis ist nicht nachstellbar |
| **C — Gepinnte Werkzeuge, Testumgebungen mit Docker Compose (gewählt)** | Dieselben Versionen in Shell, IDE und Gates; Testumgebungen bleiben reproduzierbar | Keine Isolation; Adressen und Prüfsummen sind von Hand zu pflegen; Pins nur für eine Plattform |
| D — Auch Testumgebungen ohne Container installieren | Kein Docker | Für mehrere Zielsysteme keine pflegbare lokale Installation; Zustand läuft zwischen Läufen auseinander |

## Konsequenzen

- Positiv: Ein neuer Rechner ist mit einem Skript eingerichtet.
- Negativ: Die Verknüpfungen in `~/.local/bin` gelten rechnerweit; trägt der Rechner entgegen der Annahme weitere
  Projekte, treffen sie auch diese.
- Negativ: Programme außerhalb der Pins und Inventare bleiben unbemerkt.
- Negativ: Der Build muss den Ort der zweiten JDK kennen; im `PATH` steht allein die ältere.
- Folgepflicht: ein Gate, das die Versionen der Build-Werkzeuge vergleicht, sobald Build und Tests laufen.
- Folgepflicht: ein Gate für die Digest-Pins der Images der Testumgebungen, sobald die erste Testumgebung entsteht.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Umgebungsprüfung | Jedes Werkzeug der Inventare ist vorhanden, d-check hat die gepinnte Version | `make environment-check`, `make environment-check-repo`, `make d-check-verify` |
| Review (kein Gate, Folgepflicht) | Jedes Image einer Testumgebung ist per Digest gepinnt (Nr. 4 und 5); was der Build selbst bezieht, trägt Version und Prüfsumme (Nr. 1) | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein benötigtes Werkzeug keinen versionierten Abruf mit Prüfsumme bietet oder etwas, das der Build selbst bezieht,
  sich nicht mit Version und Prüfsumme pinnen lässt;
- der Rechner weitere Projekte trägt, deren Werkzeugversionen abweichen;
- eine zweite Plattform oder ein CI-Runner hinzukommt;
- dieselben Pins auf zwei Rechnern zu verschiedenen Gate-Ergebnissen führen (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-29 | Proposed | — |
| 2026-12-01 | Accepted | — |
