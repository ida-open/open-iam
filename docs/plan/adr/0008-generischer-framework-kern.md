# ADR-0008: Generischer Framework Kern

**Status:** Accepted

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0001](0001-hexagonale-kotlin-module.md)

**Schärft:** [`ARC-018`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-023`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-025`](../../../spec/specification.md#spec-025--framework-api-und-runtime),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
[`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix)

## Kontext

[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
verlangt einen eigenständigen Kotlin/JVM-Kern für Objektmodell, Metadaten, deklarative Regeln, Abhängigkeitsanalyse und
Entscheidungen; IAM-spezifische Regeln und Integrationen liegen in getrennten Modulen. Belegt wird das durch einen
Testaufbau ohne IAM-spezifische Abhängigkeiten und durch einen fehlschlagenden Build, sobald ein Kernmodul IAM-Klassen
oder einen HTTP-, Kubernetes-, Datenbank- oder Messaging-Adapter importiert; den Kern nennt das Lastenheft framework-
und domänenunabhängig ([Zweck und Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)).
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) fordert dokumentierte API- und
Abhängigkeitsgrenzen ohne Modulzyklen. Das Produkt selbst ist ein IAM-/IGA-Framework auf Basis dieses Kerns ([Zweck und
Geltungsbereich](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich)), und IAM-Domänenmodule dürfen generische
BLF-Ports nutzen, nicht umgekehrt ([`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen)). Den
Modulzuschnitt legt die Matrix fest ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)); die Grenze
zwischen Kern und IAM gilt für jede ihrer Zeilen.

## Entscheidung

Wir wählen **einen BLF-Kern, der von keinem IAM-Modul abhängt, und IAM/IGA als separates Modul-Set oberhalb des
Kerns**.

Der Kern, die generischen Module nach [`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
stellt Objektmodell, Metadaten, Regeln, Prozesse, Entscheidungen und Abhängigkeitsanalyse als generische Konzepte über
die Ports in `blf-api` ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) bereit. Der Kern hängt
von keinem IAM-Modul ab und importiert keine Klasse aus einem IAM-Modul. Neutrale Begriffe in Kern-Verträgen, etwa wer
handelt (Principal des Aufrufers samt zugeordneter Identität) oder welches angebundene Fremdsystem gemeint ist (Quelle,
Ziel, Bindung), sind zulässig; welche Felder ein Kern-Vertrag führt, legt die Spezifikation fest. IAM-/IGA-Regeln und
-Integrationen liegen in eigenen Modulen, die vom Kern abhängen. Dass der Kern eigenständig benutzbar ist, belegen der
Modulgraph des Builds
([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) und ein Testaufbau
in einer zweiten, nicht-IAM-Beispieldomäne
([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).
Die Freiheit des Kerns von Frameworks, Adaptern und technischen Clients folgt aus der Schichtung nach
[ADR-0001](./0001-hexagonale-kotlin-module.md); den Zuschnitt des IAM-Produkts oberhalb des Kerns führt
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Das IAM-Fachmodell (Identitätsbestand, Rollen- und Berechtigungskatalog) als feste Typen im Kern | Die Fachbegriffe sind Kotlin-Typen, die der Compiler prüft; kein Abbildungsaufwand von IAM-Konzepten auf generische Objekt- und Regelkonzepte | Der Kern führte auch in einer Anwendung anderer Domäne IAM-Typen mit, und der Testaufbau ohne IAM-spezifische Abhängigkeiten ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), Happy Path) wäre nicht möglich; zudem leitet das Framework die Snapshots aus den Typen der Anwendung ab ([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)), feste IAM-Typen im Kern kämen in jeder Anwendung ungenutzt hinzu |
| B — IAM als Plugin, das der Kern über einen allgemeinen Erweiterungsmechanismus zur Laufzeit lädt | Kern und IAM berühren sich nur an einer Plugin-Schnittstelle; weitere Domänen ließen sich auf demselben Weg ergänzen | Ein Mechanismus, der Code zur Laufzeit lädt, stünde neben dem ausgeschlossenen kundenseitigen Plugin-System ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), Out-of-Scope; [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)) und müsste davon getrennt abgesichert werden; Abhängigkeiten, die erst zur Laufzeit entstehen, erfasst der Modulgraph-Check nicht, der Gradle-Projektkanten und Bytecode-/Import-Abhängigkeiten prüft ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) |
| C — Ein Kernartefakt mit IAM-Paketen | Ein Artefakt und ein Versionsstand für Kern und IAM; die Paketgrenze lässt sich ohne Modulumbau verschieben | Die Kante Kern → IAM wäre eine Paketreferenz innerhalb eines Moduls und im Abhängigkeitsgraph des Builds nicht als verbotene Modulkante sichtbar ([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), Messmethode); der Testaufbau der zweiten Domäne trüge die IAM-Klassen im Classpath |
| **D — Kern ohne Abhängigkeit auf IAM-Module, IAM/IGA als eigene Module oberhalb** | Eine Rückkante Kern → IAM ist eine verbotene Modulkante, die der Abhängigkeitsgraph des Builds zeigt; eine zweite Domäne bindet nur Kernmodule ein; IAM-Module nutzen die Kern-API wie jede Anwendung | IAM-Anforderungen sind auf generische Objekt-, Regel- und Prozesskonzepte abzubilden, das Kernmodell ist dadurch abstrakter und aufwendiger zu entwerfen als ein IAM-spezifisches; die Kern-API wird zum Vertrag gegenüber IAM-Modulen und fremden Anwendungen, und inkompatible Änderungen verlangen eine neue Hauptversion ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), Boundary) |

## Konsequenzen

- Positiv: Der Kern ist in einer Anwendung einer anderen Domäne ohne IAM-Klassen einbindbar; eine Rückkante Kern → IAM
  bricht den Build ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates)).
- Positiv: IAM-Module sind Verbraucher der veröffentlichten Kern-Ports und ändern den Kern nicht, solange sie mit diesen
  auskommen.
- Negativ: Jede IAM-Anforderung, die einen neuen Port braucht, wird zur Änderung der Kern-API mit Kompatibilitätsfolgen
  für alle Anwendungen; die Versionierungs- und Kompatibilitätspolitik
  ([`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)) bindet sie: ab 1.0 ist jeder Bruch in einer
  Minor- oder Patch-Version ein Gate-Fehler.
- Negativ: Der Kern bietet keine IAM-Fachfunktionen; sie entstehen in den IAM-Modulen auf den generischen Ports. Die
  Autorisierung des Frameworks im Kern (`blf-policy`) ist in diesem Sinn keine IAM-Fachfunktion.
- Negativ: Ob ein Begriff in einem Kern-Vertrag neutral ist, entscheidet kein Gate; die Gates sehen Abhängigkeiten und
  Importe, den Wortlaut der Verträge beurteilt das Review.
- Folgepflicht: Das Happy-Path-Szenario von
  [`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  ist der Testaufbau in einer zweiten Beispieldomäne; er ist zugleich der Nachweis der Anforderung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Abhängigkeitsprüfung der aufgelösten Bäume | Kein BLF-Artefakt hängt direkt oder transitiv von einem IAM-Artefakt ab ([`SPEC-106`](../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates) c)) | `make dependency-check` |
| Architekturtest | Keine Projektkante und kein Import vom Kern zu einem IAM-Modul, keine Modulzyklen ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-118`](../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e), [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures): `ARCH-NEG-09` und `ARCH-NEG-02`) | `make architecture-check` |
| E2E | Der generische Szenariokatalog läuft ohne IAM-Domänenobjekte, `E2E-001` legt ein generisches Objekt an ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `make architecture-check` eine Rückkante BLF → IAM meldet, die sich weder durch Verschieben des Typs
in ein IAM-Modul noch durch eine generische Abstraktion im Kern beheben lässt, oder wenn eine Änderung des
Modulzuschnitts ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)) erfordert, dass ein Kernmodul
nur zusammen mit einem IAM-Modul veröffentlicht oder versioniert werden kann (Messgröße: ein Kernartefakt, das im
Abhängigkeitsgraph nach
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) ein IAM-Artefakt
erreicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-01 | Accepted | — |
