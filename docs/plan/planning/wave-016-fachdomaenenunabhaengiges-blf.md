# Welle wave-016-fachdomaenenunabhaengiges-blf: Fachdomänenunabhängiges BLF

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** M6 Fachdomänenunabhängiges BLF.

**Verantwortlich:** Codex (Planner). **Datum:** 2026-12-22.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Eine Anwendung kann die fachdomänenunabhängigen Identitätsnachweise, die externe Zugriffsentscheidung mit Auflagen
und Neubewertung sowie die Provisionierungszustandsmaschine des BLF nutzen. Die bestehenden IAM-Anwendungen
behalten ihre öffentlichen Verträge. Die optionalen Bibliotheken sind über die festgelegten Ports und Modulgrenzen
unabhängig nutzbar. Die Welle liefert drei zusammenhängende Fähigkeiten:

- Providerneutrale Nachweismerkmale und Principal-Bindung, kryptografische Profile und verwaltete
  Vertrauensstände einschließlich Notfallentzug, Wiederanlauf und Restore nach
  [LH-FA-56](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) und
  [LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf).
- Generische Zugriffsentscheidungen, Sicherheitsinformationen, verbindliche Auflagen, Entscheidungsevidenz, Neubewertung
  und kontrollierte Durchsetzung nach
  [LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
  [LH-FA-59](../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen),
  [LH-FA-60](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) und
  [LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung).
- Eine gemeinsame fachdomänenunabhängige Provisionierungsbibliothek nach
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit
  Situationsklassifikation nach
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) für eine
  Beispielanwendung ohne IAM-Fachtypen und die bestehende IAM-Provisionierung. Vor Festlegung des ersten
  Port-Signaturstands liegen die Entscheidungen zur Connector-Identität, Version, Bindungszuordnung und
  Klassifikation samt den vollständigen zugehörigen Bau- und Abnahmezellen vor.

Die abnahmebindenden Anforderungen stehen in [spec/lastenheft.md](../../../spec/lastenheft.md),
die technischen Zusagen in [spec/specification.md](../../../spec/specification.md). Die angenommenen
Grundentscheidungen sind
[ADR-0118](../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md),
[ADR-0119](../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) und
[ADR-0120](../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), ergänzt um
[ADR-0154](../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md).

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

Der Operator gibt die unabhängig geprüfte Umplanung zur formalen Eröffnung von W16 vor der W4-Closure frei.
Diese Entscheidung liegt mit dem freigegebenen Normstand der
[ADR-0154](../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) sowie dem unabhängig geprüften
und freigegebenen Plan zur technischen Ausführung von
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) auf `main`.
Die bereits freigegebene Vorabfestlegung des
[slice-559](done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md)
ist bei der Eröffnung tatsächlich abgeschlossen. Die Welle bündelt diese bereits erbrachte Vorarbeit.

**Produktstart:** [wave-004-kern](wave-004-kern.md) muss mit vollständigen Closure-Belegen in `done/` liegen, bevor
einer der Produkt-Slices 536 bis 538, 656 bis 660, 663, 666, 667, 669 bis 672, 676, 677, 679, 682 bis 695, 697, 698,
720, 721, 723 bis 725, 729, 778, 800 bis 803, 810 und 838 in `in-progress/` wechselt. 681, 673, 675, 674, 678, 733, 741,
734 und 716 sowie 539 und 540 warten nicht auf diese Closure, weil andere Repositorys sie brauchen und sie nichts aus
den offenen Lieferungen von W4 voraussetzen. Keiner von ihnen läuft neben einem Slice, der dieselbe Hauptcode-Datei
ändert; ihre übrigen Startbedingungen gelten weiter. Für 681, 673, 675, 674, 678, 733, 741, 734 und 716 hat der Nutzer
den Bau am 2027-01-01 freigegeben. Auch 717, 718 und 719 warten nicht auf diese Closure: Sie setzen nichts aus ihr
voraus, und 717 schließt eine Lücke im heutigen Keycloak-Connector. Ihre Baufreigabe gibt allein der Nutzer; sie steht
aus. Auch [slice-824](in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) wartet nicht auf diese
Closure: Der Nutzer hat Schnitt und Bau am 2027-01-01 freigegeben. Dasselbe gilt für
[slice-661](in-progress/slice-661-eigene-datensaetze-externer-module.md) und
[slice-541](open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-839](open/slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) und
[slice-840](open/slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md), für
[slice-827](done/slice-827-module-als-lokale-vorabversion-bereitstellen.md) und für
[slice-828](open/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md), die andere
Repositorys zuerst brauchen; alle sechs setzen nichts aus den offenen Lieferungen von W4 voraus. Zusätzlich gelten die
individuellen Starttrigger und Dateireservierungen in §4 der Slice-Pläne. Für 538 und 540 gilt außerdem die angenommene
[ADR-0121](../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) als bestehende Entscheidung
zum Restore, und für 538, 540, 541, 839 und 840 liegt
[slice-578](done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (`wave-004-kern`) in `done/`; er
nimmt die Restore-Angabe entgegen, die ihre Fälle voraussetzen. Die frühe Eröffnung ermöglicht den weiteren bereits
freigegebenen Spec-Slice 573.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle zugeordneten Slices liegen in `done/` auf dem gemeinsamen Hauptzweig; die dort geschuldeten
  unabhängigen Reviews, Verifikationen, Vertrags-, Integrations-, Architektur- und E2E-Belege sind verankert.
- Auf dem vollständigen integrierten Wellenstand sind `make gates`, `make contract-test` und
  `make integration-test` grün; die Closure fährt die nach `SPEC-542` Anm. 10 Nr. 6 c) und Nr. 1
  geschuldeten E2E-Targets je einmal nacheinander auf einem frischen Klon dieses Stands. Die Signatur-,
  Modulgrenzen- und Anforderungsmatrix-Prüfungen halten den gesamten gemeinsamen Bestand der optionalen
  Bibliotheken und der erhaltenen IAM-Verträge.
- Die gemeinsame Abnahme hält die Schnittstellen der drei Lieferstränge gegeneinander: Die verifizierten
  Nachweismerkmale sind über den tatsächlich gebundenen Sicherheitskontext und Policy-Port verwendbar; die
  gelieferten Vertrauens- und Entscheidungsstände besitzen ihre Wiederanlauf- und Restore-Bindung. Die
  fachdomänenunabhängige Entscheidung und Provisionierung sind je in den von ihren Plänen geschuldeten regulären
  Kompositionen ohne IAM-Abhängigkeit verwendbar, und der IAM-Pfad verwendet die gemeinsame
  Provisionierungszustandsmaschine. Die sechs Klassifikationssituationen, ihr tatsächlicher Abgleich und
  ihre regulären Mindestaktionen sind am gemeinsamen Bibliotheks- und IAM-Stand belegt, ohne die automatische
  Erstübernahme von `iam` (`PRV-CT-59`, slice-507 in W005). Die Wellen-Closure
  referenziert die tatsächlichen integrierten Belege statt Teilbelegen einzelner Zweige.
- Die Wellen-Ergebnisnotiz verankert die Zuordnung der E2E- und Messpflichten nach
  [LH-QA-42](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) und
  [LH-QA-43](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) an
  [slice-542](open/slice-542-release-nachweise-der-identitaetsnachweise-und-der-dynamischen-policy.md)
  in Welle 008, den erreichten Stand M6, die drei Traceability-Paarungen, die Beobachtungen und die Auflösung
  der Trigger. Die Release-Abnahme in W008 folgt auf die W16-Closure.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung ist ein **Link auf die Slice-Datei**; `<lifecycle>` ist das
Verzeichnis, in dem sie gerade liegt (`open`, `next`, `in-progress` oder `done`).
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-559](done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md) | Connector-Identität und Version in der Zielbindung festlegen (Spec-Slice) | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases); SPEC-674/675/677/678/681/682; ARC-222/223 |
| [slice-573](done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) | Situationsklassifikation des Vorab-Abgleichs festlegen (Spec-Slice) | [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-674–682; ARC-222/223 |
| [slice-536](open/slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) | Verifizierte Nachweismerkmale in Sicherheitskontext und Policy führen | [LH-FA-56](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) d), SPEC-547/548; POL-CT-21–23 |
| [slice-537](open/slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) | Nachweisprofile X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID bauen | [LH-FA-56](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung), [LH-RB-18](../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile); SPEC-549–553/559–573; PRV-SC; [ADR-0118](../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) |
| [slice-538](open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) | Vertrauensanker, Widerruf, Notfallentzug und Restore | [LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf); SPEC-554–557; TCF-SC, EMR-SC, DMA-CT-04, E2E-061/062; [ADR-0121](../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) |
| [slice-828](open/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md) | Entscheidungs-Schnittstellen und Vertragstests für Enforcement Points | [LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung), [LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung); SPEC-646/647/650/652/659; PEP-CT-01–07, DEC-CT-03, 05 und Teile von 08 und 09; [ADR-0119](../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) |
| [slice-539](open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) | Fachdomänenunabhängige Zugriffsentscheidung mit Sicherheitsinformationen und Auflagen | [LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung), [LH-FA-59](../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen); SPEC-646–651/656–659/661–665/673; [ADR-0119](../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) |
| [slice-540](open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) | Trust-Infrastruktur, Neubewertung und Schutzoperation | [LH-FA-60](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur), [LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung); SPEC-649/652–655/657/659/660; SIG-CT, PEP-CT; [ADR-0119](../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md), [ADR-0121](../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) |
| [slice-661](in-progress/slice-661-eigene-datensaetze-externer-module.md) | Eigene Datensätze externer Module über den Arbeitsbereich | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-256/428/446; PERS-CT-36, E2E-067 ohne das Anwenden der Ablage, PRV-CT-104; [ADR-0179](../adr/0179-arbeitsbereich-eines-externen-moduls.md) |
| [slice-824](in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) | Connector-Vertrag der Provisionierungsbibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-QA-20](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität); SPEC-674/675/678/682; PTC-CT-01 ohne den Teil von 678, 02, 04–07, 12, 19, 22, 38; die Typen, die ein Connector liest oder nennt; allgemeine Regel zu `notApplicable` ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-827](done/slice-827-module-als-lokale-vorabversion-bereitstellen.md) | Module als lokale Vorabversion bereitstellen | [LH-FA-16](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases); SPEC-1015 |
| [slice-541](open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) | Provisionierung als optionale BLF-Bibliothek herauslösen: Bindung, Bedarf und Auftrag | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674–676/678/681/682; PRV-CT-12, 16, 20, 28, 30, 31, 33, 34, 103, 211 und 141 (Liste) ohne die Teilfälle der folgenden Teile, PTC-CT-* des Grundumfangs in 824; [ADR-0186](../adr/0186-schutz-der-teile-beim-schreiben.md), [ADR-0173](../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md), [ADR-0120](../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), [ADR-0154](../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md); Typen, soweit nicht in 824, aus [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md) und [ADR-0194](../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md); Typen aus [ADR-0195](../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md), [ADR-0197](../adr/0197-abwesenheit-einer-ressource-bestaetigen.md), [ADR-0198](../adr/0198-zielbindung-ohne-ressourcenklassen.md); Typen aus [ADR-0199](../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) und [ADR-0201](../adr/0201-warten-auf-ein-belegtes-ziel.md); Typen aus [ADR-0205](../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md); Typen aus [ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md); Prüfung des Deskriptors aus PRV-CT-227 ([ADR-0238](../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)) |
| [slice-839](open/slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) | Aufträge der Provisionierungsbibliothek ausführen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-119/301/486/674–679/681/682/1016; PRV-CT-01–03, 05, 11, 13, 14, 18, 21, 22, 24, 26, 29, 37–39, 98–100, 114, 141 (Art `target`), 225 und 229 ohne die Teilfälle der folgenden Teile; [ADR-0173](../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md), [ADR-0154](../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md), [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md) |
| [slice-840](open/slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md) | Reihenfolge, Abweichung und manuelle Entscheidung der Provisionierungsbibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-119/674/677/679/682; PRV-CT-23; Teilfälle aus PRV-CT-05, 21, 38, 39, 98–100, 209 und 229; [ADR-0173](../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) |
| [slice-838](open/slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) | Nicht lesbare Zeile in Provisionierung, Zuweisung und Rollenneuberechnung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); SPEC-119/308/315/424/451/486/531/674 |
| [slice-681](open/slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) | Stabile Kennung und Änderung ohne fremde Wirkung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-675/677/678; PTC-CT-23/24; [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md); PTC-CT-31 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)); PTC-CT-36, SEC-540 am Connector ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-673](open/slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) | Klassifikation und Vollständigkeitsbeleg der Bibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675–677; PRV-CT-04, 40–46, 48, 49, 58 und 60–68 ohne die Teilfälle der folgenden Teile, Teilfälle aus 13/102/103/141; [ADR-0156](../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md); PRV-CT-162 aus [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md); PRV-CT-170 aus [ADR-0196](../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) Teil B |
| [slice-675](open/slice-675-schutzmassnahme-und-deaktivierender-bedarf.md) | Schutzmaßnahme und deaktivierender Bedarf | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675–678; PRV-CT-19, 155 ohne die Ablösung, Teilfälle aus 05/29/42/44/48/60/62/102/156; [ADR-0190](../adr/0190-form-eines-entziehenden-bedarfs.md) |
| [slice-674](open/slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) | Restore-Sperre und unbekannter Ausgang der Bibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-674/676–678/680; PRV-CT-06, 08–10, 17, 25, 35, 36, 52–57, 101, 130–132, Teilfälle aus 05/19/26/42/48/58/99/114, PTC-CT-03/15; [ADR-0183](../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md); PRV-CT-161 ohne das Löschen aus [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md); Teilfall aus PRV-CT-209 |
| [slice-678](open/slice-678-ausgang-und-grund-eines-zielaufrufs.md) | Ausgang und Grund eines Zielaufrufs | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674/675/677–679; PRV-CT-144, 145 und 157 ohne die Teilfälle der folgenden Teile, PTC-CT-01 je Feld, PTC-CT-17 ohne (a) bis (k) und ohne `unguardedClasses`, PTC-CT-18; [ADR-0188](../adr/0188-ergebnisse-des-connectors-mit-grund.md); PRV-CT-163 aus [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md) |
| [slice-733](open/slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md) | Entwurf im Ziel gegen fremde Übernahme schützen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-678; PTC-CT-17 (a) bis (j) mit den weiteren Läufen nach Entzug des Rechts; [ADR-0188](../adr/0188-ergebnisse-des-connectors-mit-grund.md), [ADR-0228](../adr/0228-sperre-schuetzt-teile-und-entwurf.md) |
| [slice-741](open/slice-741-sperre-am-ziel-endet-von-selbst.md) | Sperre am Ziel endet von selbst | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-678; PTC-CT-17 (k); [ADR-0228](../adr/0228-sperre-schuetzt-teile-und-entwurf.md) |
| [slice-734](open/slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md) | Offenen Aufruf nach verlorener Lease führen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-119/677/678; Teilfall „Entwurf ohne PROCEED“ aus PRV-CT-05 ohne die Teilfälle der folgenden Teile; [ADR-0183](../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), [ADR-0173](../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md), [ADR-0188](../adr/0188-ergebnisse-des-connectors-mit-grund.md) |
| [slice-716](open/slice-716-zeitgrenze-und-lease-je-zielaufruf.md) | Zeitgrenze und Lease je Zielaufruf | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz); SPEC-119/128/164/428/678/1008; PTC-CT-28, PRV-CT-204 ohne Session, Teilfälle ZL-5, ZL-7, ZL-9, ZL-10 und ZL-12 aus PRV-CT-05; SEC-539 |
| [slice-671](open/slice-671-bestandslauf-und-vorlage-von-abweichungen.md) | Bestandslauf und Vorlage von Abweichungen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-486/677/679; PRV-CT-07/15/47, Teilfälle aus 98–100, 102, 114, 145, 151 und 156; [ADR-0173](../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md); Teilfälle aus PRV-CT-210 ([ADR-0220](../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md)) und 211 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)); Bestandslauf aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-731](open/slice-731-loeschen-eines-objekts-mit-fremden-objekten-darin-festlegen.md) | Löschen eines Objekts mit fremden Objekten darin festlegen (Spec-Slice) | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h), i); SPEC-675/678/682 |
| [slice-666](open/slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) | Löschfreigabe und Löschumfang der Bibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-341/675–677/679; PRV-CT-50/51, 115–117 und 120–122 ohne die Teilfälle der folgenden Teile, Teilfälle aus 02/04/09/13/19/22/46/48/156; [ADR-0180](../adr/0180-wirkung-und-ende-der-loeschfreigabe.md), [ADR-0182](../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md); Teilfall aus PRV-CT-161 |
| [slice-676](open/slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md) | Freigabe neben einer Schutzmaßnahme und Aufgeben eines Entzugs | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-675/677/679/681; PRV-CT-158 ohne die Teilfälle der folgenden Teile, Teilfälle aus 102/156; [ADR-0190](../adr/0190-form-eines-entziehenden-bedarfs.md), [ADR-0191](../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md); Teilfall aus PRV-CT-161; Teilfall aus PRV-CT-209 |
| [slice-677](open/slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md) | Nicht geführte Objekte nennen und entfernen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-486/675/678–680; PRV-CT-150–153 ohne die Teilfälle der folgenden Teile, PTC-CT-20 ohne den anderen Teil; [ADR-0189](../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md); Teilfall aus PRV-CT-161 |
| [slice-682](open/slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) | Eigentumsbeleg eines ersetzten Objekts aufgeben | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-675/677/679; PRV-CT-164–166 ohne die Teilfälle der folgenden Teile; [ADR-0194](../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md); `releaseOwnership` aus PRV-CT-191 ([ADR-0205](../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md)) |
| [slice-691](open/slice-691-uebernahme-beendet-die-loeschfreigabe.md) | Übernahme beendet die Löschfreigabe | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675/679; PRV-CT-174/175 ohne Lesesicht; [ADR-0200](../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) |
| [slice-695](open/slice-695-auftraege-und-ende-einer-uebernahme.md) | Aufträge und Ende einer Übernahme | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675–677/679; PRV-CT-177–179 ohne die Teilfälle der folgenden Teile; [ADR-0206](../adr/0206-auftraege-einer-uebernahme.md), [ADR-0209](../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md); Teilfall aus PRV-CT-211 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)); Übernahme aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-667](open/slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) | Überschneidung von Zielbindungen über Mandanten | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-428/440/675/679; Teilfälle aus PRV-CT-20/135/137/138; [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md); PRV-CT-210 an PostgreSQL ([ADR-0220](../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md)) |
| [slice-663](open/slice-663-umfang-und-konfiguration-einer-zielbindung.md) | Umfang und Konfiguration einer Zielbindung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674/675/677–679; PRV-CT-105–109 und 111 ohne `iam` und die Teilfälle der folgenden Teile, Teilfälle aus 34, 37, 135, 137, 153 und 157, 141 ohne die Teilfälle der folgenden Teile, PTC-CT-08 für zwei Stände, PTC-CT-13/14/16, Teilfälle aus 17 und 20; [ADR-0186](../adr/0186-schutz-der-teile-beim-schreiben.md), [ADR-0228](../adr/0228-sperre-schuetzt-teile-und-entwurf.md) (Sperre in PTC-CT-16), [ADR-0185](../adr/0185-pruefwert-nach-dem-restore.md), [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md), [ADR-0175](../adr/0175-zielbindung-mit-mehreren-teilen.md), [ADR-0177](../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md); Teilfall aus PRV-CT-209; Teile und Leserecht aus PTC-CT-14 und PRV-CT-141 ([ADR-0226](../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md)) |
| [slice-683](open/slice-683-anfangsgeheimnis-bei-der-anlage.md) | Anfangsgeheimnis bei der Anlage | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-675/678; PRV-CT-160 ohne `iam`, PTC-CT-21; [ADR-0193](../adr/0193-anfangsgeheimnis-bei-der-anlage.md) |
| [slice-684](open/slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) | Nicht nachgewiesene Operationen in der Zielbindung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-675/677/678; Folge eines fehlenden PTC-CT-28; PRV-CT-167 ohne Lesesicht, Bericht und `iam`; [ADR-0195](../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md); Teilfall aus PRV-CT-177 ([ADR-0206](../adr/0206-auftraege-einer-uebernahme.md)); Teilfall aus PRV-CT-211 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)); Folge eines fehlenden PTC-CT-36 aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-685](open/slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) | Fehlen nach einem Versionswechsel des Connectors | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675/677/679; PRV-CT-168/169 ohne `iam`; [ADR-0196](../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) Teil A |
| [slice-688](open/slice-688-warten-auf-ein-belegtes-ziel.md) | Warten auf ein belegtes Ziel | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-676–679, 1004; PRV-CT-200 ohne `iam`, PRV-CT-201, PTC-CT-27; [ADR-0201](../adr/0201-warten-auf-ein-belegtes-ziel.md); „Boundary (Sperre am Ziel)“, [ADR-0228](../adr/0228-sperre-schuetzt-teile-und-entwurf.md) |
| [slice-721](open/slice-721-warten-auf-ein-nicht-gesichertes-ziel.md) | Warten auf ein nicht gesichertes Ziel | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-676–679, 1004; PRV-CT-206 ohne Stilllegung und `iam` |
| [slice-778](open/slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md) | Auf dauerhafte Speicherung im Ziel warten | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674/675/677–679, 681, 1004; PRV-CT-221 ohne Stilllegung, Bestandsaufnahme und `iam`, PTC-CT-37; SEC-541; [ADR-0230](../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) |
| [slice-669](open/slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md) | Werte eines Auftrags je Versuch in der Bibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674/677/681; PRV-CT-142, 143 ohne den Wechsel des Zugangs und die Sperre der Bindung; [ADR-0187](../adr/0187-werte-eines-auftrags-je-versuch.md) |
| [slice-670](open/slice-670-geschuetzte-typen-einer-externen-fachdomaene.md) | Geschützte Typen einer externen Fachdomäne | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code); SPEC-253/341/423/446; E2E-065 (a) bis (d), (r), (t), (u) am Typ, (v); [ADR-0174](../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) |
| [slice-660](open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) | IAM-Provisionierung auf die Bibliothek umziehen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), e), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung); SPEC-451/674–677/680; PRV-CT-27/32, 79 und 136 ohne frühere Bereiche und `contested`, 112 ohne das Stilllegen, 113 und der Teil von `iam` aus 42–68 ohne 59, aus 102, 114 und 115, Teile von `iam` aus 105/106/130/132, 139 ohne `DOMAIN_TARGET`, 140, 146, Teile von `iam` aus 151 und 156, PTC-CT-01/12/13/15/17/18/28, TGT-CT-13/14; [ADR-0188](../adr/0188-ergebnisse-des-connectors-mit-grund.md), [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md), [ADR-0183](../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), [ADR-0120](../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), [ADR-0154](../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md); Teile von `iam` aus PRV-CT-160 und 165; Teile von `iam` aus PRV-CT-167–169 und 172; Teile von `iam` aus PRV-CT-182 und 200; Teile von `iam` aus PRV-CT-177 und 179 ([ADR-0206](../adr/0206-auftraege-einer-uebernahme.md), [ADR-0209](../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md)); `iam` ohne PTC-CT-36 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)); Teil von `iam` aus PRV-CT-227 ([ADR-0238](../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)) |
| [slice-679](open/slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md) | Frühere Bereiche und Sperre über Mandanten für `iam` | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung); SPEC-674/675/677; Rest aus PRV-CT-79, PRV-CT-136 ohne Lesesicht und Bericht, Teile von `iam` aus 137 und 138; [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md), [ADR-0183](../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) |
| [slice-656](open/slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) | Lesesichten, Bericht und fehlender Connector der Zielbindungen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-428/675/677/679; PRV-CT-69–73, Teilfälle aus 98/100/102/105/109/113/115/116/121/132/136/139/141/156/158, 159 ohne Ablösung und Stilllegung; [ADR-0192](../adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md), [ADR-0180](../adr/0180-wirkung-und-ende-der-loeschfreigabe.md), [ADR-0182](../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md), [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md), [ADR-0168](../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md); Lesesicht aus PRV-CT-164–166 ([ADR-0194](../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)); Lesesicht und Bericht aus PRV-CT-167 ([ADR-0195](../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md)); Lesesicht aus PRV-CT-174/175 ([ADR-0200](../adr/0200-uebernahme-beendet-die-loeschfreigabe.md)); Lesesicht aus PRV-CT-211 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)) |
| [slice-810](open/slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) | Zeiten eines Auftrags in der Lesesicht | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); SPEC-674/675/679; PRV-CT-228 ohne „Fremdes Ende“ |
| [slice-657](open/slice-657-zugangsdaten-je-zielbindung-zuordnen.md) | Zugangsdaten je Zielbindung zuordnen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-357/440/674/677/678; PRV-CT-83–87, Teilfälle aus 102/105/109/139/143/144/153/158, PTC-CT-09/10; [ADR-0170](../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md); Lesesicht aus PRV-CT-87; verschwiegenes Objekt und Mitglied aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-720](open/slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) | TLS je Zielbindung für andere Fachdomänen | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-267/428/675/678; PRV-CT-205 ohne Session (d), PTC-CT-29; [ADR-0216](../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md); PRV-CT-212 ohne PTC-CT-30, `tls` aus PRV-CT-87 |
| [slice-725](open/slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) | SSH je Zielbindung einstellen und durchsetzen | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-357/428/675/678/1005–1007; PRV-CT-207 ohne Stilllegung, PRV-CT-208 ohne Nachfolgerin, PTC-CT-30; [ADR-0217](../adr/0217-ssh-zu-zielsystemen.md); fehlender Fall PTC-CT-30 aus PRV-CT-212, `ssh` aus PRV-CT-87 |
| [slice-729](open/slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md) | Absicherung für eine eigene Lesung der Fachdomäne | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-267/674/675/1005; PRV-CT-213 ohne Stilllegung und Nachfolgerin; [ADR-0222](../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) |
| [slice-686](open/slice-686-abwesenheit-einer-ressource-bestaetigen.md) | Abwesenheit einer Ressource bestätigen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-675/677/679; PRV-CT-171–173 ohne Ablösung und `iam`, SEC-534; [ADR-0197](../adr/0197-abwesenheit-einer-ressource-bestaetigen.md); `confirmAbsence` aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-658](open/slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) | Erweiterndes Entfernen und Zurückhalten je Zielbindung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-675–677; PRV-CT-89/90/92–97, 118 und 119 ohne eine stillgelegte Bindung, Teilfälle aus 10/99/100/102/109/117/143/152/156, PTC-CT-11; [ADR-0181](../adr/0181-zurueckhalten-bei-der-initialisierung.md), [ADR-0171](../adr/0171-entfernen-das-einen-zugang-erweitert.md), [ADR-0172](../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md), [ADR-0218](../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md); Teilfälle aus PRV-CT-177 und 179 ([ADR-0206](../adr/0206-auftraege-einer-uebernahme.md), [ADR-0209](../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md)); PRV-CT-227 ohne Deskriptor, Ablösung und `iam` ([ADR-0238](../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)) |
| [slice-800](open/slice-800-eintraege-einer-fachdomaene-in-der-ablage.md) | Einträge einer Fachdomäne in der Ablage | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-QA-20](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität); SPEC-299/304/411/500, 1013; DRA-CT-01–03, Fehler je Tabelle aus E2E-026; [ADR-0231](../adr/0231-einschraenkungen-externer-fachdomaenen.md) |
| [slice-801](open/slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md) | Einschränkungen einer Fachdomäne im Arbeitsbereich führen | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); SPEC-301/411/446/674/677, 1013; E2E-069, SEC-542; [ADR-0231](../adr/0231-einschraenkungen-externer-fachdomaenen.md) |
| [slice-802](open/slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) | Warten, wenn die Fachdomäne nicht antwortet | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-119/165/674/675/677–679, 681, 1004; PRV-CT-222/223; [ADR-0233](../adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) |
| [slice-689](open/slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md) | Zulassung eines Connectors durch die Fachdomäne | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); SPEC-202/674/677–679; PRV-CT-181/183, PRV-CT-182 zur Bindung des Vertrags, PTC-CT-06 zur beigelegten Beschreibung, SEC-535; [ADR-0199](../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) |
| [slice-803](open/slice-803-verlangte-vertraege-je-fachdomaene-pruefen.md) | Verlangte Verträge je Fachdomäne prüfen | [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-120/428/674/677, 681; PRV-CT-224; [ADR-0234](../adr/0234-verlangte-vertraege-je-fachdomaene-pruefen.md) |
| [slice-690](open/slice-690-ausfall-der-quelle-fuer-zulassungen.md) | Ausfall der Quelle für Zulassungen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-428/674/677, 1003; PRV-CT-182 ohne Bindung des Vertrags und `iam`, SEC-535; [ADR-0199](../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) |
| [slice-692](open/slice-692-verlorene-kennung-anzeigen.md) | Verlorene Kennung anzeigen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-674/675/679; PRV-CT-190, PRV-CT-191 ohne `releaseOwnership`, SEC-536; [ADR-0205](../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) |
| [slice-693](open/slice-693-entzug-bei-verlorener-kennung-bestaetigen.md) | Entzug bei verlorener Kennung bestätigen | [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-674/675/677–679; PRV-CT-192–194, PTC-CT-26, SEC-537; [ADR-0205](../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) |
| [slice-672](open/slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md) | Öffnendes Entfernen nach dem Löschprotokoll zurückhalten | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-253/676/679; E2E-065 (f) bis (q), (s), (w); [ADR-0174](../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) |
| [slice-659](open/slice-659-zielbindungen-abloesen-und-stilllegen.md) | Zielbindungen ablösen und stilllegen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-451/675–677; PRV-CT-74–82 ohne den Übergang von `iam` aus 79, 110, Teilfälle aus 102, 105, 109, 111, 112, 115, 117, 119, 137, 153, 155, 156, 158 und 159, PTC-CT-08 für eine Ablösung; [ADR-0192](../adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md), [ADR-0180](../adr/0180-wirkung-und-ende-der-loeschfreigabe.md), [ADR-0185](../adr/0185-pruefwert-nach-dem-restore.md), [ADR-0184](../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md), [ADR-0169](../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md); Ablösung und Stilllegung aus PRV-CT-164–166 ([ADR-0194](../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)); Ablösung aus PRV-CT-171 ([ADR-0197](../adr/0197-abwesenheit-einer-ressource-bestaetigen.md)); Teilfälle aus PRV-CT-178 und 179 ([ADR-0206](../adr/0206-auftraege-einer-uebernahme.md), [ADR-0209](../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md)); Ablösung aus PRV-CT-211 ([ADR-0219](../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)); Stilllegung und Nachfolgerin aus PRV-CT-213 ([ADR-0222](../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md)); Ablösung aus PRV-CT-227 ([ADR-0238](../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)) |
| [slice-697](open/slice-697-zielbindung-mit-rest-stilllegen.md) | Zielbindung mit Rest stilllegen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs); SPEC-119/674/675/679/681; PRV-CT-202 ohne die Teilfälle mit ungeklärtem Aufruf, SEC-538; [ADR-0207](../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md), [ADR-0218](../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md); Stilllegung aus PRV-CT-220 ([ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md)) |
| [slice-698](open/slice-698-belegter-bereich-nach-einer-stilllegung.md) | Belegter Bereich nach einer Stilllegung | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-428/675/679; PRV-CT-203, Teilfälle aus PRV-CT-202, SEC-538; [ADR-0207](../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) |
| [slice-694](open/slice-694-personenvergleich-der-provisionierungsbibliothek.md) | Personenvergleich der Provisionierungsbibliothek | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit); SPEC-341/346/348/675/679; PRV-CT-176; [ADR-0200](../adr/0200-uebernahme-beendet-die-loeschfreigabe.md), [ADR-0205](../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) |
| [slice-687](open/slice-687-zielbindung-ohne-ressourcenklassen.md) | Zielbindung ohne Ressourcenklassen | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); SPEC-675/677/679/680; PRV-CT-180; [ADR-0198](../adr/0198-zielbindung-ohne-ressourcenklassen.md) |
| [slice-717](open/slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) | TLS-Profil bauen und am Keycloak-Connector durchsetzen | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz); SPEC-267 Nr. 1 a), 2–7; SEC-17; [ADR-0216](../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) |
| [slice-718](open/slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md) | TLS-Abweichungen einstellen, berichten und auditieren | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz); SPEC-267 Nr. 11, 276, 277, 293, 428; SEC-17 |
| [slice-719](open/slice-719-ablage-mit-dem-gemeinsamen-tls-profil.md) | Ablage verwendet das gemeinsame TLS-Profil | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz); SPEC-267 Nr. 1 (c), 3–7; SEC-17 an der Ablage |
| [slice-723](open/slice-723-datenhaltung-mit-dem-gemeinsamen-tls-profil.md) | Datenhaltung verwendet das gemeinsame TLS-Profil | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz); SPEC-267 Nr. 1 (c), 2–7, 11; SEC-17 an der Datenhaltung |
| [slice-724](open/slice-724-ssh-gegenstelle-pruefen-und-schluesselart-ssh-key.md) | SSH-Gegenstelle prüfen und Zugangsdaten mit SSH-Schlüssel | [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); SPEC-1005 Nr. 1–6, 1006, 1007, 095, 187; PRV-CT-207 Prüfung, SPV-CT-01; [ADR-0217](../adr/0217-ssh-zu-zielsystemen.md) |

Die ausführlichen, abnahmebindenden Lieferwerte, Satztabellen, Fall- und Gegenprobenzuordnungen sowie
Closure-Pflichten stehen in den jeweiligen Slice-Plänen §2 und §3.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- **Vorgezogene Eröffnung:** Die W4-Closure ist Voraussetzung der in §2 genannten W16-Produktstarts, nicht für 541, 661,
  824, 827, 828, 839 und 840, für 681, 673, 675, 674, 678, 733, 741, 734 und 716 sowie für 539 und 540. Die
  dokumentarische Vorabfestlegung 559 und die anschließende technische Festlegung 573 sind
  erbracht, 573 in einem eigenen Zweig
  und eigenem Worktree. Die vorherigen Operatorfreigaben und vollständigen Spec-Closure-Pflichten gelten.
- **536 → 537 → 538:** 536 benötigt die Freigabe der tatsächlich gemeinsam beanspruchten `Context.kt`- und
  `ModelEvaluation.kt`-Pfade; 537 benötigt 536 und die angenommene
  [ADR-0118](../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md); 538 benötigt 537
  und die angenommene [ADR-0121](../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md).
- **824 → 828 → 539 → 540:** 828 legt die Ports und Typen für Enforcement Points in `blf-api` und ihre
  Vertragsfälle in `blf-testing` an. Er startet nach 824, 539 und 540 folgen ihm; keiner der drei wartet auf die
  W4-Closure, und 828 wartet nicht auf 661. Er läuft nicht gleichzeitig mit
  824, 541, 839, 781 und 823, weil alle `.a-check.yml` ändern; für 539 gilt dasselbe.
- **539 → 540:** 539 benötigt den freien gemeinsamen `blf-policy`-Pfad; 540 benötigt die tatsächliche 539-Lieferung
  und [ADR-0119](../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) sowie
  [ADR-0121](../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md). Die gemeinsam
  beanspruchten Policy-, API-, Signatur-, Kompositions- und Persistenzdateien werden vor der jeweiligen Änderung
  konkret übergeben, insbesondere zwischen den Nachweis- und Entscheidungssträngen.
- **824 → 541:** 824 legt `blf-provisioning-api` mit dem Port `TargetConnector` und den Typen eines Connectors an und
  baut den Connector-Vertrag mit dem Fake-Connector in `blf-testing`. Er braucht weder `blf-engine` noch 661 oder 574
  und läuft neben `wave-004-kern`. 541 startet mit 824 in `done/`. 824 läuft nicht gleichzeitig mit
  [slice-781](open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md) und
  [slice-823](open/slice-823-regel-kennungen-im-befund-von-architecture-check.md), weil alle drei `.a-check.yml` ändern.
- **559 → 573 → 541:** Die erste Festlegung und der anschließende eigenständig geprüfte Spec-Slice liefern die
  vollständigen Norm- und Prüfzellen. 541, 839 und 840 übernehmen mit 559 und 573 in `done/` den Produktbau. Die
  minimale
  `RestoreHold`-Bindung für `iam` in 660 wird in 535 zur vollständigen IAM-Bindung ausgebaut.
- **541 → 839 → 840 →
  681 → 673 → 675 → 674 → 678 → 733 → 741 → 734 → 716 → 671 → 666 → 676 → 677 → 682 → 691 → 695 → 667 → 663 →
  683 → 684 → 685 → 688 → 721 → 778 → 660 → 679 → 656 → 810 → 657 → 720 → 725 → 729 → 686 → 658 → 801 → 802 → 689 → 803
  → 690 → 692 → 693 → 659 → 697 → 698 → 694 → 687:** Die neunundvierzig Slices laufen nacheinander; 720, 721, 725,
  729, 778, 801, 802, 803 und 810 kommen mit eigener Festlegung hinzu, die übrigen sind die Teile des bisherigen 541.
  541 baut Bindung, Bedarf und Auftrag ohne Zielaufruf, 839 den Ablauf eines Auftrags mit der Anlage nur mit Nachweis,
  840 Reihenfolge mehrerer Aufträge, Abweichung und manuelle Entscheidung,
  681 die stabile Kennung und Änderungen
  ohne fremde Wirkung, 673 Klassifikation und Vollständigkeitsbeleg, 675 Schutzmaßnahme und Form eines entziehenden
  Bedarfs, 674 Restore-Sperre und unbekannten Ausgang, 678 Ausgang und Grund je Zielaufruf, 733 den Schutz eines
  Entwurfs im Ziel gegen fremde Übernahme, 741 das Ende einer Sperre am Ziel, 734 den offenen Aufruf nach verlorener
  Lease, 716 Zeitgrenze und Lease je Zielaufruf, 671 Bestandslauf und Vorlage, 666 Löschfreigabe und Löschumfang, 676
  Freigabe neben einer Schutzmaßnahme und Aufgeben eines Entzugs, 677 nicht geführte Objekte, 682 das Aufgeben des
  Belegs eines ersetzten Objekts, 691 das Ende der Löschfreigabe mit einer Übernahme, 695 Aufträge und Ende einer
  Übernahme, 667 die Prüfung auf Überschneidung über Mandanten, 663 Zielbindungen aus Teilen mit geprüfter
  Konfiguration, 683 das Anfangsgeheimnis bei der Anlage, 684 die Liste nicht nachgewiesener Operationen, 685 das Fehlen
  nach einem Versionswechsel des Connectors, 688 das Warten auf ein belegtes Ziel, 721 das Warten auf ein nicht
  gesichertes, 778 das Warten auf dauerhafte Speicherung; `iam` läuft daneben unverändert, 660 zieht es um, 679 ergänzt
  für `iam` das Ende früherer Bereiche und die Sperre über Mandanten. 810 ergänzt nach den Lesesichten aus 656 die
  Zeiten eines Auftrags. 660 liegt vor 657, weil die Prüfung auf Überschneidung die Ziele von `iam` erst nach dem Umzug
  sieht. Bis 657 in `done/` liegt, schreibt außer `iam` keine Fachdomäne in Zielsysteme. 720 baut TLS je Zielbindung und
  die Folge eines fehlenden Nachweises der Transportabsicherung, 725 SSH je Zielbindung, 729 die Absicherung für eine
  eigene Lesung der Fachdomäne, 686 die Bestätigung einer Abwesenheit, 801 die Einschränkungen einer Fachdomäne im
  Arbeitsbereich, 802 das Warten auf eine Fachdomäne, die nicht antwortet, 689 die Zulassung eines Connectors durch die
  Fachdomäne, 803 die Prüfung verlangter Verträge je Fachdomäne, 690 den Ausfall ihrer Quelle, 692 die Anzeige einer
  verlorenen Kennung, 693 den bestätigten Entzug, 697 die Stilllegung einer Zielbindung mit Rest, 698 den belegten
  Bereich danach, 694 den Vergleich von Personen, 687 als letzter die Zielbindung ohne Klassen. Der Vertrag von
  `blf-provisioning-api` ist mit 687 vollständig; davor gibt es kein Release, auch nicht des Umzugs. Jeder Teil braucht
  für den Bau eine eigene Freigabe des Nutzers; für 541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734 und 716
  liegt sie vor.
- **800 → 801, 661 und 658 → 801:** 800 baut Port und Tabelle der Ablage für die Einträge einer Fachdomäne, 801 den
  Zugang über den Arbeitsbereich. 800 braucht die Bibliothek nicht und kann nach der W4-Closure neben ihr laufen, aber
  nicht neben 719 und
  [slice-534](open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md).
  In W005 baut [slice-510](open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) den
  Löschlauf; wer von 510 und 801 später schließt, belegt ihn mit solchen Einträgen
  ([ADR-0231](../adr/0231-einschraenkungen-externer-fachdomaenen.md)).
- **714 → 717 → 718 → 660, 717 → 719, 718 → 723:** 717 baut das TLS-Profil und setzt es am heutigen
  Keycloak-Connector durch, 718 die einstellbaren Abweichungen; es startet auch nach 578. 660 braucht beide für ZG-11,
  720 braucht 718 und 657. 719 stellt die Ablage um und ist im Übrigen unabhängig; 723 stellt die Datenhaltung um und
  liegt vor 512. Alle liegen vor dem ersten Release
  ([ADR-0216](../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md)).
- **717 → 724 → 725:** 724 baut die Prüfung einer SSH-Gegenstelle und die Zugangsdaten mit SSH-Schlüssel, 725 die
  Einstellung je Zielbindung und den Vertragsfall für Connectoren; 725 braucht auch 541, 657 und 720. Beide liegen vor
  dem ersten Release ([ADR-0217](../adr/0217-ssh-zu-zielsystemen.md)).
- **680 → 660:** Der wellenlose
  [slice-680](done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md) behebt den
  verdeckten unbekannten Ausgang am heutigen Keycloak-Connector. Er braucht die Bibliothek nicht und kann vor 541
  laufen; 660 hält seine Fälle als Bestand.
- **663 → 669 → 657:** 669 baut die Werte je Versuch in der Bibliothek, 657 ergänzt den Fall nach einem Wechsel des
  Zugangs. In W005 geht 669 dem
  [slice-664](open/slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) voraus.
- **661 und 667 → 670 → 672, 658 → 672 → 659:** 670 baut geschützte Typen einer externen Fachdomäne, 672 das
  Zurückhalten nach dem Löschprotokoll. Bis 672 in `done/` liegt, bindet keine Hauptquelle eine andere Fachdomäne als
  `iam` an die Bibliothek (G-5). 670 geht in W017 dem
  [slice-662](open/slice-662-eigene-typen-fuer-erweiterungen-freigeben.md) voraus.
- **827:** Der Slice ist abgeschlossen: `make vorabversion` stellt die BLF-Module als lokale Vorabversion für andere
  Repositorys bereit. Spätere Module kommen ohne Änderung daran hinzu.
- **838:** [slice-838](open/slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) trägt
  die Regel für nicht lesbare Zeilen fälliger Einheiten außerhalb des Kerns und liefert die Vertragsfälle der
  IAM-Arbeiten; `BGW-SC-10` und das Signal für die Aufträge der Bibliothek baut 839, der vor 838 liegt. Die
  Festlegung steht in der Spezifikation; 541 wartet darauf nicht mehr. 838 liegt vor
  [slice-507](open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md),
  [slice-508](open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
  [slice-623](open/slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (`wave-005-iam`) und vor
  dem ersten Release in `done/`. Der Bau ist freigegeben und beginnt nach der W4-Closure. Die Regel bauen 541, 839, 840,
  674,
  666, 695, 697 und 660 sowie in W005 507, 508, 535, 587 und 623.
- **661 → 541, 824 → zweiter Teil von 661:** 661 baut den Arbeitsbereich für eigene Datensätze externer Module, 541 den
  gemeinsamen Commit mit Bedarf und Auftrag. 661 kann neben 824 beginnen; der Arbeitsbereich braucht `PrincipalRef` aus
  824. Der Teil von `E2E-067` zum Anwenden der Ablage liegt bei
  [slice-534](open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) in W005;
  die Closure dieser Welle wartet nicht auf ihn und nennt ihn als offen.
- **Automatische Erstübernahme von `iam` (`PRV-CT-59`):** Einstellung, Freigabe und Schreibpfad baut
  [slice-507](open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) in W005 nach 660. Der Beleg
  liegt dort; die Closure dieser Welle wartet nicht auf ihn und nennt ihn als offen.
- W005 und die Produktstränge von W016 können nach W4-Closure nebeneinander laufen; was nach §2 nicht auf sie wartet,
  beginnt früher. Die Slices von W005, die
  `open-iam-provisioning` ändern, beginnen mit 660 in `done/`; insbesondere gilt 541 → 839 → 840 →
  681 → 673 → 675 → 674 → 678 →
  733 → 741 → 734 → 716 → 671 → 666 → 676 → 677 → 682 → 691 → 695 → 667 → 663 → 683 → 684 → 685 → 688 → 721 → 778 → 660
  → 535.
- W006: 660 geht dem
  [slice-554](open/slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md) voraus.
  W014: 660 geht dem
  [slice-519](open/slice-519-fehlercodes-erschoepfter-und-voruebergehender-auftraege-setzen.md) voraus.
- W008 benötigt W016 in `done/` und W007 in `done/`; 542 wartet auf die integrierten 537 bis 540.
  M6 ist Voraussetzung für M4 und für das erste Release M5 nach der Meilensteintabelle der Roadmap.

**Sichtung der Beobachtungen bei Eröffnung:** Das [Register](observations/README.md) wurde am 2026-12-22 am
Hauptstand `2f0691ed5` gelesen. Die konkreten offenen Beobachtungen der Produktstränge haben folgende Träger.
Die §6-Risiken der Slice-Pläne werden bei ihrem Start erneut gegen den gemergten Registerstand geprüft:

| Beobachtung und Stand der Sichtung | Träger und verbindlicher Planbezug |
|---|---|
| `BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (offen, zwei Belege) und `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (offen, zwei Belege) | 536 §6: vollständiger Merkmalsvertrag und bestehende API-/Binärsignaturen; 539/660 §6: Erhalt der tatsächlich betroffenen bestehenden öffentlichen Formen. |
| `BEO-ALL/freigabeweg-an-der-ausnahme-vorbei` (offen, ein Beleg) | 538 und 540 §6: die normierte autorisierte Schutzoperation samt vollständigem Abgleich der geltenden Entscheidungsgrenzen. |
| `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (offen, zwei Belege) | 660 §6: gleichzeitige Migration und vollständige Pflichtfall-/Pflichtlaufzuordnung; bestehende IAM- und neue Bibliotheksverträge laufen. |
| `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (offen, zwei Belege) | 540, 541, 839 und 840 §6: vollständige Mandanten-, Quellen-/Bindungs- und Versionsdimensionen, Abgleich mit den geltenden Vertrags-/Persistenzfällen. |
| `BEO-ALL/lesart-einer-port-klausel-auf-andere-ports-uebertragen` (offen, ein Beleg) | 559/573: eigene normative Festlegungen und gemeinsame Prüfung von ADR und Spec, anschließende konkrete Vertragszellen in 541 und 839. |

Die Sichtung gleicht die vier einschlägigen offenen Schwellenbeobachtungen mit den tatsächlichen bestehenden
Regeln bzw. einem eigenständigen Schließungsträger ab:

| Beobachtung (Belegzahl) | Tatsächlicher Ausgang / Träger |
|---|---|
| `BEO-ALL/praezisierung-laesst-lesart-offen` (5) | [Verkörperter Ausgang](observations/BEO-ALL/praezisierung-laesst-lesart-offen/state.md): bereits geltende Architect-/Review-/Implementer-Regeln zum eindeutigen Sollbild und zur entscheidbaren Lesart vor verbindlicher Festlegung; konkrete Anwendung in 559 R1/R2 vor Annahme. 573 verwendet diese bestehenden Regeln. |
| `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (3) | [Verkörperter Ausgang](observations/BEO-ALL/folgestelle-der-zusage-nicht-benannt/state.md): bestehende vollständige Suche jeder Folgestelle nach Kennung und Gegenstand seit slice-365; konkreter Abgleich von Normstellen, Fallliste und 541-Plan in 559 R1/R2. |
| `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (3) | [Verkörperter Ausgang](observations/BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein/state.md): vorhandene bindende Regeln zu Lastenheftwortlaut und Operatorentscheidung seit slice-091 bzw. wave-002; konkreter Normabgleich 559 und Korrektur der 573-Planorakel nach unabhängigem Review. |
| `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (3) | [Verkörpert](observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/state.md) durch den eigenständigen [slice-574](done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) (`wave-019-pruefregeln-und-pruefwerkzeuge`) mit konkret belegbarer Verkörperung der bisher fehlenden übergreifenden Aufrufstellen-/Ausgangsregel im bestehenden Rollenablauf. Die betroffenen 539, 540, 541 und 660 übernehmen die Regel erst nach dessen tatsächlicher Closure. |

Die ersten drei Ausgänge verweisen auf tatsächlich vorhandene Regeln mit Herkunftsankern und deren belegte
Anwendung, keine neue Regel wird dabei behauptet. 574 ist eine geplante Harness-Lieferung mit eigenständiger
Closure und gesondertem Start. Er verändert die zugeordneten W16-Liefergegenstände, die bestehenden
fachlichen Fehler- und Schutzverträge und die tatsächlichen Gate-/Abnahmeschwellen nicht.

Die noch ausstehende W4-Closure hält ihren vorgeschriebenen Lese-Schritt, die Zuordnung der Ausgänge und etwa
weitere erforderliche Folge-Slices vor den W16-Produktstarts, die nach §2 auf sie warten. Sie erfasst insbesondere
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`,
`BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand`,
`BEO-ALL/dod-messung-auf-anderem-weg-erhoben` und `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt`.
Die W16-Produktpläne und die spätere Release-Abnahme in 542 haben ihre vollständigen regulären Quellsatz-, Mess-
und Fallzuordnungen. `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` betrifft nach seinen drei Belegen
spezifische Keycloak-Zieleigenschaften aus bereits geschlossenen Slices. Im allgemeinen Bibliotheksvertrag gelten
die vorhandenen IAM-Zielverträge und belegten Connector-Fakten. Der W4-Lese-Schritt bleibt auch dafür verbindlich;
kein neuer W16-Zieladapter ist dadurch vorausgesetzt. Die Eröffnung zählt keine neuen Beobachtungen. Ein neu
festgestelltes konkretes wiederkehrendes Defizit erhält nach dem Regelwerk seinen eigenen Folge-Slice.

Die bereits verkörperten Einträge zur vollständigen Herkunft von Abhängigkeiten, zu Randfällen, zu vertragsgeprüften
Doubles, Testumzügen und steuerbarer Zeit bleiben über die bestehenden Regeln in 537, 539, 540, 541, 839, 840,
656 bis 661,
663, 666, 667, 669 bis 679, 681 bis 695, 697, 698, 716, 720, 721, 723 bis 725, 729, 733, 734, 741, 778 und 800 bis 803
und 810 wirksam, die für Randfälle und Doubles ebenso in 717 bis 719. Die Sichtung fügt keinen neuen Produktgegenstand
hinzu.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Die laufenden W4-Lieferungen und ihre vollständige Abnahme haben ihren vorhandenen Träger in W4.
- W008 trägt Release-Publikation, vollständige Release-Runner und Mess-/E2E-Abnahmepflichten der Nachweisprofile
  und dynamischen Policy nach [LH-QA-42](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise)
  und [LH-QA-43](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) in 542; W16 liefert die
  dafür benötigten Fähigkeiten und ihre eigenen vollständigen Slice-Abnahmen.
- Der Ausbau der IAM-spezifischen Wiederanlaufsperre nach der minimalen Bibliotheksbindung liegt bei 535 in W005.
  Die weiteren IAM-Fach- und Zieladapterlieferungen bleiben in ihren W005-/W006-/W014-Slices.
- Der eigenständige Antwortvorgang an Open NET und externe Fachdomänenanwendungen stehen außerhalb des Wellenumfangs.
  Die technische Festlegung und ihre reguläre Abnahme im BLF und in der bestehenden IAM-Provisionierung werden
  vollständig in 559, 573, 541, 839, 840, 656 bis 661, 663, 666, 667, 669 bis 679, 681 bis 695, 697, 698, 716 bis 721,
  723 bis 725, 729, 733, 734, 741, 778, 800 bis 803, 810 und 824 getragen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-016-fachdomaenenunabhaengiges-blf-results.md` entsteht bei der Closure in `done/`.

Zähler: ../observations/README.md (Ruheort-Pfad, aktueller Link in §5).
