# ADR-0013: Software Bill of Materials und Software Supply Chain Security

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-QA-16`](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität),
[`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit),
[`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[`LH-RB-13`](../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
[`LH-RB-15`](../../../spec/lastenheft.md#lh-rb-15--lizenz-mit),
[ADR-0012](0012-maven-modularisierung-bom-versionierung.md)

**Schärft:** [`ARC-030`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-031`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-18.a`](../../../spec/specification.md#lh-fa-18a--sbom-release-vertrag),
[`LH-FA-19.a`](../../../spec/specification.md#lh-fa-19a--schwachstellen--lizenz--und-provenance-vertrag),
[`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain),
[`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung),
[`SPEC-068`](../../../spec/specification.md#spec-068--cyclonedx-sbom-vertrag),
[`SPEC-069`](../../../spec/specification.md#spec-069--aggregierte-release-sbom),
[`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy),
[`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag),
[`SPEC-072`](../../../spec/specification.md#spec-072--provenance-und-signatur),
[`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates),
[`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen),
[`SPEC-499`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht),
[`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister),
[`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel),
[`SPEC-167`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-169`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag),
[`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Das Maven BOM verwaltet Versionen, ist aber keine SBOM
([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten)): Es weist weder die aufgelösten
transitiven Abhängigkeiten noch deren Herkunft aus.
[`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) und
[`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) verlangen je
veröffentlichtem JAR eine schema-valide SBOM nach
[`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) und eine
aggregierte Release-SBOM,
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft)
und [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) Schwachstellen-,
Lizenz-, Provenance- und Signaturprüfung mit befristeten Ausnahmen; ein unbewerteter Verstoß, eine ungültige Signatur
oder fehlende Provenance lassen das Release-Gate fehlschlagen, und es wird nichts publiziert. Die Verträge (Manifest,
Format, Aggregat, Policy, Ausnahmen, Provenance, Gates, Bericht) legt die Spezifikation fest
([`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung) bis
[`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)), die Bedrohungen
[`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister) (`THR-013` bis
`THR-018`) und die Negativfixtures
[`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel). Die Spezifikation führt
Generator, Scanner und Signing als Teil des Build- und Release-Prozesses und ordnet Generator und Scanner kein Produkt
zu ([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten)); das Signaturverfahren führt
[`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten).

Schwellenwerte, Lizenz- und Schwachstellen-Policy, Vertrauensanker und Nachbewertung führt die Spezifikation als
Defaults ([`SPEC-195`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-197`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten)); SBOM-Schema-Version, Signaturverfahren und
Höchstalter der Datenbasis führt die Spezifikation als Defaults
([`SPEC-169`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-167`](../../../spec/specification.md#3-defaults-und-konstanten)). Entscheidungsdruck: Die Werkzeuge sind selbst
Eingaben der Supply Chain und müssen ohne Netz laufen
([`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates)); die Komponenten
[`ARC-030`](../../../spec/architecture.md#1-komponenten-übersicht) bis
[`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht) dürfen den Kern nicht mit Scanner- oder
Signaturabhängigkeiten koppeln
([Software Supply Chain und
Release-Vertrauensgrenze](../../../spec/architecture.md#software-supply-chain-und-release-vertrauensgrenze)).

**Belege.** Die Aussagen über Cloudsmith und Sigstore, auf die sich die Veröffentlichung stützt, sind für die
Dokumentation von Cloudsmith am 2026-11-24 abgefragt; das Skript und die Ausgabe liegen unter
[`belege/0013/`](belege/0013/README.md) (P1). Die Angabe zu cosign und dem Trust Root von Sigstore stammt von einer
Lesung am 2026-11-22 und ist nicht erneut geprüft.

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| Cloudsmith nimmt Maven-Artefakte über `https://maven.cloudsmith.io/<workspace>/<repository>/` an, Verbraucher lesen über `https://dl.cloudsmith.io/public/<workspace>/<repository>/maven/` ([`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten)) | Dokumentation von Cloudsmith, „Maven Repository“, Abschnitte „Upload via Maven“ und „Public repositories“ | 2026-11-24 | P1 |
| Zum Hochladen braucht Cloudsmith mindestens die Paketdatei und die POM-Datei ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates), `make publication-check`) | „Maven Repository“, Abschnitt „Required Files“ | 2026-11-24 (2026-11-22) | P1 |
| Eine vorhandene Release-Version ersetzt Cloudsmith nur mit der Repository-Einstellung „Replace packages by default“; sie bleibt aus ([`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten)). Dass Cloudsmith bei ausgeschalteter Einstellung nicht ersetzt, ist aus dem Satz der Dokumentation gefolgert | „Maven Repository“, Frage zum Ersetzen einer Version | 2026-11-24 (2026-11-22) | P1 |
| Cloudsmith benennt Snapshots mit Zeitstempel und Build-Nummer um (`<version>-<Zeitstempel>-<Nummer>`) und lässt das nicht abschalten | „Maven Repository“, Frage zur Umbenennung von `X.X.X-SNAPSHOT` | 2026-11-24 (2026-11-22) | P1 |
| Cloudsmith signiert für Maven das Index-Paket mit GPG, mit dem Schlüssel des Repositorys (Merkmal des Anbieters, kein Nachweis dieses Projekts) | Dokumentation von Cloudsmith, „Package signing“ (`supply-chain-security/signing-keys`), Zeile Maven: GPG, Index, Paket | 2026-11-24 (2026-11-22) | P1 |
| Die Verfahren von Sigstore ([`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten)) sind an cosign 3.1.4 (Quelltext des Tags) und am Trust Root der Public-Good-Instanz (Repository `sigstore/root-signing`) festgestellt | Quelltext von cosign am Tag 3.1.4; Repository `sigstore/root-signing` | 2026-11-22, nicht erneut geprüft | — |

Nicht belegt ist, dass die gepinnte Version von cosign und der Trust Root heute noch dieselben Verfahren führen.

## Entscheidung

Wir wählen **je veröffentlichtem JAR eine CycloneDX-SBOM aus den aufgelösten Gradle-Abhängigkeiten, ein Aggregat aus
Release-Manifest und Artefakt-SBOMs sowie Supply-Chain-Gates mit gepinnten, ohne Netz lauffähigen Werkzeugen**. Wo diese
ADR ein Produkt nennt, ist es ein **Kandidat** für die genannte Werkzeugklasse, und die Klasse ist die Entscheidung; das
Produkt wählt die gepinnte Toolkonfiguration nach den genannten Kriterien, ohne dass die Klasse sich ändert. Ausgenommen
ist das Verfahren der Signatur und der Attestation: Sigstore mit gepinntem cosign legt
[`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten) fest, ein anderes ist eine reviewte Änderung
dort. Eigenschaften genannter Produkte, die der Abschnitt „Belege“ nicht führt, sind Annahmen ohne abgelegte Fundstelle.

1. **Format und Erzeugung.** Das primäre Format ist CycloneDX JSON; die Schema-Version ist gepinnt
   ([`SPEC-068`](../../../spec/specification.md#spec-068--cyclonedx-sbom-vertrag),
   [`SPEC-169`](../../../spec/specification.md#3-defaults-und-konstanten)), SPDX ist optional und ohne Gate-Wirkung. Die
   SBOM je JAR erzeugt ein im Gradle-Build laufender Generator aus den aufgelösten Abhängigkeiten, die das
   veröffentlichte POM und die Gradle Module Metadata für dieses Artefakt ausweisen; fehlende Herkunftsdaten werden als
   `unknown` geführt. Kandidat: das CycloneDX-Gradle-Plugin. Der Generator ist eine Build-Abhängigkeit und keine
   Runtime-Library des Frameworks ([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten)).
2. **Manifest und Metadaten-Nachweis.** Ein projekteigener Release-Prüfer, ein Gradle-Task im Build, erzeugt das
   Release-Manifest nach [`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung) und
   legt es mit der Build-ID im Release-Archiv ab; danach wird es nur gelesen. Ein generisches Werkzeug kennt das
   projekteigene Manifest nicht. Für `blf-bom` (`packaging=pom`) führt das Manifest einen Metadaten-Nachweis
   (`metadataEvidencePath`) mit Koordinaten, POM-Digest und den `dependencyManagement`-Einträgen; es entsteht weder ein
   JAR noch eine als ausführbar dargestellte Komponente
   ([`SPEC-069`](../../../spec/specification.md#spec-069--aggregierte-release-sbom)). Das BOM selbst und den
   Release-Train regelt [ADR-0012](./0012-maven-modularisierung-bom-versionierung.md).
3. **Aggregat.** Die aggregierte Release-SBOM wird aus dem Manifest und den Artefakt-SBOMs gebildet, nicht aus der
   Projektstruktur des Builds; dadurch kann ein nicht publizierter Adapter nicht in das Aggregat gelangen. Komponenten
   werden über ihre purl dedupliziert, Abhängigkeitskanten bleiben erhalten. Kandidat ist die Merge-Funktion eines
   CycloneDX-Kommandozeilenwerkzeugs; gegenüber einem projekteigenen Aggregator wird der Kandidat gewählt, mit dem die
   Negativfixtures „nicht publizierter Adapter im Aggregat“ und „fehlende transitive Dependency“
   ([`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)) bestehen.
4. **Integrität der Eingaben.** Gradle Dependency-Verification mit versionierten Prüfsummen und eine Positivliste
   zugelassener Repositories gelten für Abhängigkeiten, Build-Plugins und die Werkzeuge dieser Entscheidung
   ([`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister), `DF-12`); eine
   abweichende Prüfsumme bricht den Build.
5. **Schema- und Manifest-Prüfung (`make sbom-check`).** Jede SBOM wird offline gegen das im Repository gepinnte
   CycloneDX-JSON-Schema validiert (Kandidaten: die Validierung eines CycloneDX-Kommandozeilenwerkzeugs oder ein
   generischer JSON-Schema-Validator). Der Release-Prüfer vergleicht die Artefaktliste mit dem Publikationsmanifest,
   ordnet jede SBOM über Digest und Manifest genau einem Artefakt zu, löst alle Referenzen in `components` und
   `dependencies` auf und gleicht die SBOM-Komponenten mit der Abhängigkeitsauflösung ab, die er selbst über Gradle
   ausliest und nicht vom Generator übernimmt.
6. **Schwachstellen- und Lizenzprüfung (`make supply-chain-check`).** Der Scanner liest die SBOM und ordnet über purl
   zu; seine Datenbasis ist ein gepinnter Snapshot, dessen Stand und Digest im Bericht stehen
   ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)). Das Gate liest den Snapshot,
   den ein vorgelagerter Schritt des Release-Prozesses bereitstellt; Laufbedingungen, Höchstalter (`ADVISORY_MAX_AGE`,
   [`SPEC-167`](../../../spec/specification.md#3-defaults-und-konstanten)) und das Ergebnis bei fehlendem oder zu altem
   Snapshot legt [`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates) fest, die Negativfixture
   ist `SC-06` ([`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)). Kandidaten für
   den Scanner: Grype, Trivy, OSV-Scanner; Kriterien der Auswahl sind der SBOM-Eingang, die purl-Zuordnung, der Betrieb
   ohne Netz und eine strukturierte Ausgabe mit Advisory-ID und Komponente. Der vorgelagerte Schritt attestiert den
   Snapshot mit der Identität des Build-Workflows, und das Gate prüft Herkunft und Unversehrtheit vor der Auswertung
   ([`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates)). Ein projekteigener Policy-Evaluator
   führt jeden Befund als `SupplyChainFinding`; ein blockierender Befund wird allein durch eine befristete Ausnahme des
   Security Owners freigegeben, ein Score allein entscheidet nicht. Die Lizenzprüfung wertet die Lizenzfelder der SBOM
   als SPDX-Kennungen gegen eine versionierte Allowlist aus; eine nicht zuordenbare Lizenz oder Zuordnung wird zur
   manuellen Klärung markiert. Ihren Geltungsbereich legt
   [`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten)
   fest: die Bestandteile jedes veröffentlichten Artefakts und jedes Images des Builds sowie die Anwendung des
   Nachweises samt den Werkzeugen ihres Schema-Schritts, mit den Ausnahmen für Testinstanzen
   ([ADR-0041](0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md)) und für Betriebssystempakete eines
   Basis-Images ([ADR-0042](0042-lizenzpruefung-der-images-und-keine-image-veroeffentlichung.md)); für ein Werkzeug, das
   der Build nur aufruft und das in keinem ausgelieferten Artefakt liegt, zählt dessen eigene Lizenz, nicht die seiner
   Bestandteile ([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)). Die eigenen Artefakte tragen
   die Lizenz MIT in POM und SBOM und ihren Text in jedem veröffentlichten Artefakt
   ([`LH-RB-15`](../../../spec/lastenheft.md#lh-rb-15--lizenz-mit),
   [`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain)).
7. **Ausnahmen.** Ausnahmen sind versionierte Records nach
   [`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag) im Repository. Der Prüfer
   lehnt eine abgelaufene, scope-fremde oder nicht freigegebene Ausnahme mit `DENY` ab und wendet Ausnahmen nur auf
   Scan- und Lizenzbefunde an, nie auf ungültige Signaturen, fehlende SBOMs oder ungesicherte Herkunft. Die Freigabe
   ist durch eine losgelöste Signatur gegen einen eigenen Vertrauensanker der Genehmigungen nachgewiesen, getrennt vom
   Anker der Provenance ([`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen)); dasselbe
   gilt für Risikoakzeptanzen und die Freigabe eines inkompatiblen Release. Wer sich selbst genehmigen darf, entscheidet
   [ADR-0064](0064-betriebsart-der-genehmigungen.md).
8. **Signatur und Provenance.** Artefakte, ihre SBOMs und die `ReleaseProvenance`
   ([`SPEC-072`](../../../spec/specification.md#spec-072--provenance-und-signatur)) werden mit detached Signaturen
   beglaubigt, die das Gate offline gegen einen im Repository versionierten Vertrauensanker-Satz prüft; der
   Signierschlüssel bzw. die Signaturidentität steht nur dem Publikationsschritt zur Verfügung. Die Attestation und die
   Signatur der Release-Artefakte tragen Sigstore mit in-toto-Attestation
   ([`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten)), der Vertrauensanker ist die OIDC-Identität
   des Build-Workflows ([`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten)). Veröffentlicht wird
   über Cloudsmith ([`LH-RB-13`](../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
   [`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten)); eine eigene GPG-Signatur der Dateien
   verlangt die Veröffentlichung nicht. Die Veröffentlichungsprüfung im isolierten Test-Repository prüft je Datei die
   Signatur nach SPEC-168 gegen den Vertrauensanker und ihren SHA-256 im Release-Manifest
   ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates),
   [`LH-QA-16`](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität)). Die GPG-Signatur,
   mit der Cloudsmith das Index-Paket eines Repositorys signiert, ist ein Merkmal des Anbieters, kein Nachweis dieses
   Projekts. Als Provenance-Format ist die in-toto-Attestation mit SLSA-Provenance-Prädikat Kandidat. Kriterien: ohne
   Netz verifizierbar, Schlüssel- bzw. Identitätsverantwortliche benannt, Widerruf bei Kompromittierung möglich.
   Reproduzierbarkeit wird nicht aus einer Signatur abgeleitet
   ([`SPEC-072`](../../../spec/specification.md#spec-072--provenance-und-signatur)).
9. **Berichtsüberführung.** Die Gates schreiben `SupplyChainGateResult`
   ([`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)) als JSON mit
   `policyVersion` und `toolVersions` einschließlich Stand der Datenbasis; die Exit-Codes folgen
   [`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates) und
   [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; das JSON ist
   autoritativ, die JUnit-XML-Ansicht wird daraus abgeleitet
   ([`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)). Weil Scanner und
   Validatoren ihre Ergebnisse als Text oder in eigenen Strukturen und mit eigenen Exit-Codes liefern, liest der Prüfer
   deren strukturierte Ausgabe und bildet sie ab; ein Werkzeug-Exit wird nicht als Gate-Ergebnis übernommen, und eine
   fehlende oder nicht lesbare Werkzeugausgabe ist `ERROR`.
10. **Publikation (`make publication-check`).** Die Veröffentlichung setzt voraus, dass `make sbom-check` und
    `make supply-chain-check` für denselben Commit und Release-Kandidaten ausgeführt wurden und `PASS` melden
    ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)); die Zugangsdaten zum
    Ziel-Repository liegen nur im Publikationsschritt, der dieses Ergebnis liest
    ([`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht)).
11. **Abgrenzung.** SBOMs für Anwendungen und Container der Kunden erzeugt das Framework nicht
    ([`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release),
    Out-of-Scope). Generator, Scanner und Signaturwerkzeuge bleiben außerhalb des Framework-Kerns. Architektur- und
    ABI-Gates führen [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)
    und [`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag).

## Verglichene Alternativen

### Nachweis der Genehmigungen

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Signatur der genehmigenden Rolle gegen einen eigenen Vertrauensanker (gewählt)** | Ohne Netz und ohne Funktion der Repository-Plattform prüfbar; der Build-Workflow kann sich nichts selbst genehmigen | Die Genehmigenden verwahren private Schlüssel; Schutz des Ankers und Verwahrung prüft das Gate nicht |
| B — Geschützter Review im Repository | Kein Schlüsselbestand | Hängt an Einstellungen und Auskünften der Plattform, die das Gate offline nicht prüft; ein archivierter Record trägt keinen eigenen Nachweis |
| C — Derselbe Anker wie die Provenance (Identität des Build-Workflows) | Kein zweiter Anker | Belegt den Workflow, nicht die genehmigende Person |

### Herkunft des Advisory-Snapshots

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Bezug über TLS durch den Release-Workflow, Manifest mit Prüfsummen und Attestation (gewählt)** | Setzt von den Quellen nichts voraus; Veränderung nach dem Bezug und fehlende Quellen fallen auf | Was die Quelle selbst falsch oder verkürzt liefert, bleibt unerkannt |
| B — Signaturen der Quellen verlangen | Nachweis bis zur Quelle | Nicht belegt, dass die genannten Quellen signieren; die Pflicht könnte jedes Release verhindern |
| C — Allein Vorhandensein und Alter prüfen | Kein Aufwand | Ein leerer oder ausgetauschter Snapshot besteht |

### Zuschnitt der SBOM

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Nur Maven BOM | Kein zusätzlicher Prozess; die Versionen sind koordiniert | Ein BOM ist keine SBOM ([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten)): es weist weder aufgelöste transitive Komponenten noch Herkunft oder Digests aus, [`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) ist nicht erfüllbar |
| B — Nur eine aggregierte SBOM am Release-Ende, aus den fertigen Artefaktdateien abgeleitet | Eine Datei, kein Eingriff in den Build | Einzelne Artefakte sind nicht isoliert prüfbar, obwohl [`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release) eine SBOM je JAR verlangt; ohne den Auflösungsgraphen des Builds fehlen Beziehungen und Herkunft, die [`SPEC-068`](../../../spec/specification.md#spec-068--cyclonedx-sbom-vertrag) in `dependencies` prüft |
| C — SBOM aus den Build-Deklarationen statt aus den aufgelösten Abhängigkeiten | Braucht keine Auflösung | Zeigt nur direkt deklarierte Versionen; Konfliktauflösung, Overrides und Versionsbereiche bleiben unsichtbar, [`LH-FA-18.a`](../../../spec/specification.md#lh-fa-18a--sbom-release-vertrag) verlangt die tatsächlich aufgelösten Abhängigkeiten |
| D — SBOM als Laufzeitmodul des Frameworks | Zur Laufzeit abrufbar | Koppelt den Kern an Generator- und Scannerabhängigkeiten, was [`ARC-030`](../../../spec/architecture.md#1-komponenten-übersicht) bis [`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht) ausschließen; belastet den Kundenbetrieb, obwohl die SBOM den Build beschreibt |
| **E — Artefakt-SBOM je JAR, Aggregat aus Manifest, Gates mit gepinnten Werkzeugen** | Jede Library ist isoliert prüfbar, das Manifest bindet SBOM, Artefakt und Digest, das Aggregat kann nur Veröffentlichtes enthalten | Mehr Build- und Release-Schritte; mehrere Werkzeuge und ein projekteigener Prüfer sind zu pflegen |

### Werkzeugklasse für die SBOM-Erzeugung

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Generator im Gradle-Build auf den aufgelösten Konfigurationen (Kandidat: CycloneDX-Gradle-Plugin)** | Liest den Auflösungsgraphen des Builds, liefert Komponenten und Kanten je Projekt, läuft im Container ohne Netz nach der Auflösung | Das Plugin ist selbst eine Eingabe der Supply Chain; die Abdeckung endet an der Gradle-Auflösung, in ein JAR eingebettete Fremdklassen sind nicht sichtbar ([`LH-FA-18.a`](../../../spec/specification.md#lh-fa-18a--sbom-release-vertrag): „soweit vom Build-Tool auflösbar“) |
| B — Binäranalyse der fertigen Artefakte (Kandidat: ein Werkzeug der Syft-Klasse) | Unabhängig vom Build, erfasst auch eingebettete Komponenten | Ohne Auflösungsgraphen sind Kanten und Herkunft heuristisch; die erkannten purls können mehrdeutig sein, was [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy) zur manuellen Klärung zwingt |
| C — Maven-Plugin über die veröffentlichten POMs (Kandidat: CycloneDX-Maven-Plugin) | Löst wie ein Maven-Verbraucher gegen das veröffentlichte POM auf | Verlangt eine zweite Toolchain für die SBOM und berücksichtigt die Gradle Module Metadata nicht |
| D — Projekteigener Generator | Volle Kontrolle über Inhalt | Eigener Pflegeaufwand für Schema-Konformität und ein eigener Fehlerraum in einem Nachweis, den [`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit) gegen Schema und Digest prüft |

### Werkzeugklasse für Schwachstellen- und Lizenzprüfung

| Option | Vorteil | Nachteil |
|---|---|---|
| **A — Scanner mit SBOM-Eingang und gepinntem lokalem Datenbank-Snapshot im Container (Kandidaten: Grype, Trivy, OSV-Scanner)** | Der Datenbankstand ist festgeschrieben und im Bericht versioniert ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)); das Gate braucht kein Netz; archivierte SBOMs lassen sich ohne Neubau mit neuer Datenbasis erneut bewerten; Zuordnung über purl | Bereitstellung und Pflege des Snapshots sind ein eigener Schritt mit Verantwortlichen; die Treffsicherheit hängt an der purl-Abdeckung der Datenbank |
| B — Scanner mit Live-Abruf der Advisory-Quelle im Gate (Kandidat: OWASP Dependency-Check) | Immer aktuelle Daten ohne Snapshot-Pflege | Die Datenbasis zum Scanzeitpunkt ist nicht festgeschrieben; das Gate hängt an der Erreichbarkeit der Quelle (`THR-018`, `ERROR`); die CPE-basierte Zuordnung liefert mehr nicht eindeutig zuordenbare Befunde |
| C — Dauerhafter SBOM-Analysedienst (Kandidat: Dependency-Track) | Laufende Neubewertung bei neuen Advisories, Policy-Verwaltung im Dienst | Zusätzlicher Server mit eigenem Betrieb und eigener Vertrauensgrenze; das Gate-Ergebnis hinge am Dienst, während [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy) die Datenbasis je Scan versioniert verlangt |
| D — Manuelle Prüfung ohne Werkzeug | Kein Werkzeugaufwand | Nicht reproduzierbar; die Negativfixtures `SC-03` und `SC-06` ([`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)) sind nicht automatisierbar |

### Werkzeugklasse für Signatur und Provenance

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Nur Prüfsummen (durch [`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) ausgeschlossen, zum Vergleich) | Einfach | [`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) verlangt Signatur- und Provenance-Prüfung; ein Digest im selben Kanal wie das Artefakt schützt nicht gegen dessen Austausch (`DF-16`), `SC-04` ist nicht erfüllbar |
| B — Detached PGP-Signatur über das Gradle-Signing (nicht gewählt) | In Gradle eingebaut, etabliert bei Maven-Repositories, mit dem öffentlichen Schlüssel ohne Netz prüfbar | Das Projekt verwaltet und schützt den Schlüssel; Rotation und Widerruf sind manuell; Builder und Workflow der Provenance belegt eine Signatur allein nicht; die Veröffentlichung über Cloudsmith verlangt sie nicht (SPEC-065), sie brächte nur die Schlüsselverwaltung dazu |
| **C — Sigstore-Signatur (cosign) an die CI-Identität gebunden** | Kein langlebiger Schlüssel, Bindung an die Build-Identität | Die Verifikation braucht Vertrauenswurzel und Nachweise aus einem Transparenzlog; das Signieren hängt an einem externen Dienst (`TB-08`); Verbraucher prüfen mit cosign, nicht mit dem Signaturprüfer eines Maven-Werkzeugs |
| **D — Attestation als in-toto-Statement mit SLSA-Provenance-Prädikat (Provenance-Format)** | Standardisierte Struktur für `ReleaseProvenance` ([`SPEC-072`](../../../spec/specification.md#spec-072--provenance-und-signatur)) | Das Format beweist nichts ohne Signatur nach B oder C und einen Vertrauensanker; die Felder der Spezifikation sind auf das Prädikat abzubilden |

Gewählt ist die Klasse „detached, offline prüfbar gegen versionierten Vertrauensanker-Satz“: C ist das Verfahren der
Signatur und der Attestation, D das Format der Provenance; B ist nicht gewählt, weil die Veröffentlichung keine
GPG-Signatur verlangt.

## Konsequenzen

- Positiv: Jede Library ist isoliert prüfbar; das Manifest bindet SBOM, Artefakt-Digest und Build-ID, und eine geänderte
  JAR-Datei oder eine falsch zugeordnete SBOM fällt im Digest-Abgleich auf
  ([`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit)).
- Positiv: Das Gate ist ohne Netz wiederholbar und nennt die verwendete Datenbasis; weil der Scanner die SBOM statt des
  Builds liest, lässt sich ein bereits veröffentlichter Release mit den archivierten SBOMs und einer neuen Datenbasis
  erneut bewerten ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)).
- Positiv: Die Verträge liegen in offenen Formaten (CycloneDX JSON, JSON-Bericht); ein Produktwechsel von Generator,
  Scanner oder Signaturverfahren ändert den Überführungsschritt, nicht die Verträge der Spezifikation.
- Negativ: Generator, Scanner und Signaturwerkzeug sind selbst Eingaben der Supply Chain und unterliegen der
  Dependency-Verification; deren Prüfsummen sind bei jeder Änderung von Abhängigkeiten, Plugins und Werkzeugen
  nachzuziehen.
- Negativ: Eine Schwachstelle ab mittlerer Schwere, eine unbewertete und eine markierte Lizenz brauchen je eine
  Ausnahme; sie endet spätestens nach einer Verlängerung, und danach blockiert der Befund jedes Release, bis die
  Komponente ersetzt, der Befund in den Quellen berichtigt oder die Lizenzpolitik geändert ist
  ([`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin)).
- Negativ: Der Dateivergleich nach der Veröffentlichung meldet einen Austausch erst, wenn die Version öffentlich ist.
  Dass Cloudsmith die Dateien byte-gleich ausliefert, ist nicht belegt; liefert es abweichend, ist jeder dieser Läufe
  rot.
- Negativ: Die Prüfung der Attestation des Snapshots ohne Netz setzt voraus, dass cosign sie mit einem festgehaltenen
  Trust Root prüft; ein Lauf dazu liegt nicht vor.
- Negativ: Der Snapshot der Datenbasis und der Vertrauensanker-Satz brauchen Verantwortliche und einen
  Aktualisierungsschritt; solange die Rollen nicht besetzt sind
  ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben)), ist das Gate nicht betreibbar.
- Negativ: Die SBOM ist so vollständig wie die Gradle-Auflösung; in ein JAR eingebettete oder umgepackte Komponenten
  erscheinen nicht, und der Abgleich des Prüfers mit der Auflösung weist die Konformität des Generators nach, nicht die
  Vollständigkeit der Auflösung selbst. Scan-Ergebnisse sind zeitpunktbezogen und benötigen bei neuen Advisories eine
  erneute Bewertung.
- Negativ: Die Zuordnung über purl findet nur, was die Datenbank unter einer purl führt; nicht zuordenbare Befunde gehen
  in die manuelle Klärung, und Ausnahmen binden Freigeber und Ablaufdaten.
- Negativ: Die SBOM ist kein Sicherheitsbeweis und ersetzt weder Penetrationstests noch Laufzeit-Sicherheitsmaßnahmen;
  sie ist auch kein signierter Build-Nachweis
  ([`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung)).
- Folgepflicht: Vertrauensanker, Schwellenwerte, Lizenz-Allowlist und Fristen führen
  [`SPEC-194`](../../../spec/specification.md#3-defaults-und-konstanten) bis
  [`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten) als Defaults; die Rollen für Ausnahmen führt
  [`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) und sind vor der ersten öffentlichen
  Veröffentlichung zu besetzen; ohne Besetzung ist kein produktiver Release freigabefähig
  ([`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain),
  [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy),
  [`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Gradle Dependency-Verification, Repository-Positivliste | Eine abweichende Prüfsumme oder ein nicht zugelassenes Repository lässt den Build scheitern (`SC-01`, `THR-013`; [`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)) | `make supply-chain-check` |
| JSON-Schema-Validierung gegen das gepinnte CycloneDX-Schema (Kandidaten: CycloneDX-Kommandozeilenwerkzeug, generischer Validator) | Jede Artefakt-SBOM und die Aggregat-SBOM sind schema-valide ([`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release)); eine ungültige SBOM lässt das Gate fehlschlagen ([`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)) | `make sbom-check` |
| Projekteigener Release-Prüfer | Artefaktliste gleich Publikationsmanifest; SBOM über Digest genau einem Artefakt zugeordnet; Referenzen auflösbar; SBOM-Komponenten gleich Gradle-Auflösung; Aggregat nur mit Manifest-Artefakten (`SC-02`; [`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung), [`SPEC-069`](../../../spec/specification.md#spec-069--aggregierte-release-sbom)) | `make sbom-check` |
| SBOM-Scanner mit gepinntem Snapshot (Kandidaten: Grype, Trivy, OSV-Scanner), Policy-Evaluator | Ein Befund ohne Bewertung ergibt `FAIL` (`SC-03`); fehlende oder zu alte Datenbasis ergibt `ERROR` (`SC-06`, `THR-018`, [`SPEC-167`](../../../spec/specification.md#3-defaults-und-konstanten)) | `make supply-chain-check` |
| Lizenz-Evaluator | Eine Lizenz außerhalb der Allowlist oder ohne Klärung ergibt `FAIL` (`SC-03`, `THR-015`) | `make supply-chain-check` |
| Ausnahme-Prüfer | Eine abgelaufene, scope-fremde oder nicht freigegebene Ausnahme ergibt `DENY` und legitimiert nie eine ungültige Signatur oder fehlende SBOM (`SC-05`; [`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag)) | `make supply-chain-check` |
| Genehmigungs-Prüfer | Eine Genehmigung ohne gültige Unterschrift gegen den Anker der Genehmigungen ergibt `DENY` (`SC-13`; [`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen)) | `make supply-chain-check` |
| Snapshot-Prüfer | Veränderte, unvollständige oder fremde Datenbasis ergibt `ERROR` (`SC-12`; [`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates)) | `make supply-chain-check` |
| Dateivergleich nach der Veröffentlichung | Eine getauschte oder fehlende Datei ergibt `FAIL` (`P-09`; [`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests)) | `make consumer-smoke` |
| Signatur- und Attestation-Verifizierer (Sigstore, cosign) | Eine ungültige oder fehlende Signatur bzw. Attestation ergibt `FAIL` (`SC-04`, `THR-016`; [`SPEC-072`](../../../spec/specification.md#spec-072--provenance-und-signatur)) | `make supply-chain-check` |
| Überführung der Werkzeugausgaben | `SupplyChainGateResult` als JSON mit Status `PASS`, `FAIL` oder `ERROR` und Exit-Code nach [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; eine fehlende oder nicht lesbare Werkzeugausgabe ergibt `ERROR` ([`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates), [`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht)) | `make sbom-check`, `make supply-chain-check` |
| Pflichtcheck-Nachweis im Publikationsgate | `sbom-check` und `supply-chain-check` wurden für denselben Commit und Release-Kandidaten ausgeführt; fehlende oder übersprungene Pflichtchecks blockieren ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)); `SC-05` prüft, dass das umgangene Gate nicht publiziert | `make publication-check` |
| Negativfixtures | Alle Negativfixtures ([`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)) und die Negativtests aus [`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht) lösen den vorgesehenen Status aus, und es findet keine Publikation statt | `make sbom-check`, `make supply-chain-check` |

Exit-Codes legen [`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates) (`make sbom-check`,
`make supply-chain-check`) und [`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)
(`make publication-check`) fest. Schema-Version
([`SPEC-169`](../../../spec/specification.md#3-defaults-und-konstanten)), Höchstalter der Datenbasis
([`SPEC-167`](../../../spec/specification.md#3-defaults-und-konstanten)) und Signaturverfahren
([`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten)) führt die Spezifikation als konfigurierbare
Defaults; Schwellenwerte und Lizenz-Allowlist stehen versioniert in der Release-Policy.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn eine Negativfixture
([`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)) oder einer der Negativtests aus
[`SPEC-074`](../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht) nicht mit dem
vorgesehenen Status im Bericht erscheint oder eine Publikation nicht verhindert, oder wenn der Prüfer bei einem
veröffentlichten Artefakt eine Abweichung zwischen SBOM und Gradle-Auflösung meldet, die der Generator nicht erklärt.
Ebenso, wenn die Festlegungen zu Vertrauensankern, Lizenz- und Schwachstellenpolicy, Verantwortlichen und
Ziel-Repository ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy),
[`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister),
[`SPEC-198`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten)) ein Werkzeug betreffen und eines der gewählten
Werkzeuge sie nicht trägt, oder wenn der Generator die Schema-Version nach
[`SPEC-169`](../../../spec/specification.md#3-defaults-und-konstanten) nicht erzeugt oder das Ziel-Repository das
Signaturverfahren nach [`SPEC-168`](../../../spec/specification.md#3-defaults-und-konstanten) nicht akzeptiert, etwa
weil Cloudsmith einen Upload ohne GPG-Signatur der Dateien abweist. Ergänzend bei einer neuen Artefaktklasse wie
Container oder Native und bei einem Wechsel des SBOM-Standards.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
