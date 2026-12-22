# ADR-0156: Situationsklassifikation aus nachgewiesenen Abgleichsfakten

**Status:** Proposed

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) und
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md) (ergänzt).

**Schärft:** [LH-FA-63.a](../../../spec/specification.md#lh-fa-63a--situationsklassifikation-des-vorab-abgleichs),
[SPEC-280](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 1/2, [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1, 2, 4–6,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2–4,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1/2,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek),
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222), [ARC-223](../../../spec/architecture.md#arc-223).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige generische Provisionierung unterscheidet Ressourcen und Bedarfe, führt Eigentumsnachweise sowie
Sperren und behandelt unbekannte Ausgänge. Ihre öffentliche Bestandsform enthält einen optionalen booleschen
Zielmarker; eine Treffermenge und ein allgemeines Auftragsmerkmal stellt der Connector-Vertrag nicht bereit. Eine
fehlende Eigentumsaufzeichnung wurde bisher als Fremdbestand behandelt; ein lokaler Eintrag allein kann hingegen
keine Übereinstimmung mit einem aktuell gefundenen, stabil identifizierten Zielobjekt gewährleisten. Der letzte
Bedarf wurde an seine gewählte Behandlung gekoppelt, obwohl die Einstufung dieser Behandlung vorausgeht.
Die neue Lastenheftanforderung definiert sechs Situationen, ihre Vorrangfolge und unverzichtbare Mindestaktionen.
Sie verlangt eine individuelle Übernahmefreigabe nach ausgewiesenen Änderungen, erhält die bereits freigegebene
IAM-Automatik und konkretisiert den Nachweis der sicheren Wiederaufnahme. Die öffentliche Connector-/Portform
bleibt erhalten. Die Bibliothek führt deshalb nur tatsächliche nachgewiesene Fakten als Klassifikationsgrundlage.

## Entscheidung

Wir wählen **eine interne, geordnete Situationsklassifikation der gemeinsamen Provisionierungsbibliothek mit
konkret gebundenen Eigentums-, Bedarfs-, Übernahme- und Aufrufbelegen und verbindlichen Mindestaktionen**.

1. Die Klassifikation aus den bereits vorhandenen Abgleichsfakten entscheidet genau einmal nach der Rangfolge
   in [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 6.
   Aktuelle Unbestimmbarkeit, Verwaltungsgrenze, nachgewiesene Abwesenheit und eindeutig fremder Bestand gehen
   der Bedarfsaussage vor. Bei vorhandener eigener Ressource folgt verwaist ohne lebenden, vollständig ermittelten
   Bedarf, bestätigt mit mindestens einem belegten lebenden Bedarf und mehrdeutig bei unvollständiger Bedarfslage
   ohne solchen Beleg. Früherer Bestand und unvollständige Inventur ersetzen keinen aktuellen Nachweis. Die
   Bibliothek erzwingt die Mindestaktionen im regulären Abgleich und Auftragsweg; die Fachdomäne legt die
   fachliche Behandlung deklarativ fest. Mehrdeutig bleibt gesperrt und gemeldet. Die Lage außerhalb der
   Verwaltung und Fremdbestand bleiben unverändert, vorbehaltlich der einzig zulässigen Erstübernahme von
   eindeutigem Fremdbestand. Die Klassifikation benötigt keinen eigenen Connector-Aufruf.
2. Die stabile lokale Identitäts- und Eigentumsbindung, der bekannte Umfang des Bestands und die belegte
   Bedarfsvollständigkeit werden intern am tatsächlichen Ressourcen-/Mandanten-/Zielbezug geführt. Die öffentliche
   Typform erhält keine zusätzlichen Felder. Bei unterstützten Markern sind vorhandene eigene, tatsächlich
   fehlende, widersprechende und unbestimmbare Merkmale zu unterscheiden. Ein boolesches negatives Markerresultat
   allein belegt nicht das Fehlen fremder Merkmale. Nur nachweislich fehlende eigene und nicht widersprechende
   fremde Marker im konkreten Kontext tragen den Merkmalsnachzug eines lokal nachgewiesenen eigenen Objekts.
   Ohne Markerunterstützung trägt bei eindeutiger Identität der tatsächlich belegte lokale Nachweis. Wo nötige
   Fakten fehlen, gilt der konservative Ausgang. Verwaist wird bei vollständigem letzten Bedarfsentfall gemeldet,
   unabhängig von Retain/Disable/Remove; unvollständige Bedarfs-/Bestandsermittlung rechtfertigt keine daraus
   abgeleitete Entfernung. Bleibende berechtigte Bedarfe bleiben wirksam. Eigentum und Scope sind eigene Prüfungen.
3. Die individuelle generische Erstübernahme verwendet die vorhandenen Verträge `adopt`, `ProvisioningAuthority`
   (`ADOPT`) und `ReleaseCheck` des konkreten Sollstands. Die Fachdomäne zeigt die konkreten freizugebenden
   Feldänderungen und Zuordnungen anhand ihrer bereits autorisierten, tatsächlichen Beobachtung und des
   Sollzustands aus. Die fachliche Freigabe bezieht sich auf die konkrete stabile Zielidentität, Ressource,
   Ziel-/Verwaltungsbindung, Sollversion, die ausdrücklich freigegebenen Feldnamen und Werte und, bei verwalteten
   Mitgliedern, die freigegebene vollständige Zuordnungszielmenge. Dadurch sind die zulässigen Zielwirkungen
   bestimmt, ohne eine neue Preview- oder Digest-Portform zu benötigen. Eine erforderliche Änderung außerhalb
   der ausgewiesenen freigegebenen Wirkung verlangt eine neue fachliche Vorschau/Freigabe. Die Bibliothek
   bindet den regulären Auftrag an den tatsächlich belegten aktuellen Treffer und diese freigegebene Wirkung.
   Sie führt exakt eine offene Übernahmeabsicht, setzt unterstützte freigegebene Marker und die notwendigen
   zulässigen Feld-/Zuordnungsänderungen innerhalb derselben Übernahmeoperation um und verifiziert sie vollständig.
   `ADOPTED` und erfolgreiche Ownership-Rückgabe setzen verifizierte Übernahme voraus. Eine noch offene
   Übernahmeabsicht ist kein eigener Eigentumsbeleg; `WRITE_LOCKED` zeigt die fehlende erfolgreiche Antwort an.
   Ein wiederholter berechtigter Aufruf verwendet die gebundene Absicht und schafft keine zweite Übernahme.
   Der laufende Worker und sein Wiederaufnahmevertrag gelten, insbesondere bei Teilwirkungen und unbekanntem
   Ausgang. Die Aufnahme der Absicht und die tatsächliche Erfolgsaufzeichnung nach `commandId` bleiben getrennte
   Vorgänge, externe Aufrufe erfolgen außerhalb der fachlichen Transaktion. Der Operator erhält mit dieser
   Entscheidung auch die konkrete Auslegung des bisher nur in seiner Form beschriebenen `adopt`-Rückgabewegs.
   Die IAM-Vorschau nach SPEC-364 und die bereits vorab freigegebene IAM-Automatik nach SPEC-365 behalten ihre
   tatsächlichen Sperren, Eigentumsbedingungen, Zielausschlüsse und Verifikationspflichten. Kein generischer
   Freigabeweg eröffnet eine zusätzliche IAM-Operation.
4. Wirkung des konkreten ursprünglichen Aufrufs und allgemeine Eigentumsaussage werden getrennt belegt. Bei
   nachgewiesener Wirkung erfolgt vollständige Sollverifikation ohne erneute Änderung. Andernfalls bleiben
   unbekannter Ausgang und Sperre bis zum konkreten Nachweis sicherer Fortsetzung. Idempotenzschlüssel,
   bedingtes Schreiben und `CONVERGENT_SET` tragen allein mit der tatsächlich belegten Garantie im gebundenen
   früheren und aktuellen Aufrufkontext; beim letzteren ist die neue Lesung nach der belegten Wirkungsfrist
   zwingend. Alle aktuellen fachlichen und technischen Prüfungen, Versions-/Bindungsregeln, Restore-Sperren
   und Quarantäne-/Auditfolgen bleiben auch bei dieser Wiederaufnahme verbindlich. Eine fachliche Entscheidung
   oder Versionsfreigabe allein ist kein Nachweis. Eine nicht ausführbare Schutzmaßnahme erhält die bereits
   vorgesehene zusätzliche Sicherheitsmeldung.
5. Die Bibliothek führt die Klassifikationsbefunde, Mindestaktionen, Sperren und autorisierten Behandlungen in
   den bestehenden Meldungs-/Audit- und privaten Bestandsformen. Klassifikation und Dokumentation sind frei von
   zusätzlichen ausführbaren Korrelations- oder Hook-Schnittstellen. Zielwerte und Zugangsdaten bleiben aus
   Audit, Fehlern, Log und Telemetrie ausgeschlossen. Die Bau- und Nachweiszellen verpflichten die gemeinsame
   Bibliothek, die vorhandene technische Schnittstelle und den tatsächlichen IAM-Anschluss auf die vollständigen
   regulären Fälle.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bestehende Eigentums-/Driftlogik belassen | Kein zusätzlicher Bestands- und Klassifikationsaufwand | Unvollständige Situationen, aktuelle widersprüchliche Fakten und lokale Eigentumsbelege nicht verbindlich unterschieden, Lastenheft unvollständig |
| B — Neue öffentliche Transferformen für Marker, Treffer, Auftragsbelege, Vollständigkeit und Vorschau | Einheitlicher zusätzlicher Eingabevertrag | Bestehende Connector-Fähigkeiten würden vorausgesetzt, öffentliche Ports und Signaturstand müssten geändert werden; außerhalb der freigegebenen Anforderung |
| **C — Interne Klassifikation mit gebundenen vorhandenen Tatsachen und Freigaben (gewählt)** | Vollständige Mindestaktionen, bestehende Ports und konkrete Garantien bleiben nutzbar, sichere konservative Ausgänge | Bibliothek und Fachdomäne müssen die tatsächliche Autorität ihrer Bestands-/Eigentums-/Freigabebelege nachweisen und unbestimmbare Situationen melden; zusätzlicher interner Bestands- und Prüfaufwand |

## Konsequenzen

- Die fachdomänenunabhängige Bibliothek besitzt eine gemeinsame, testbare Klassifikation und setzt deren
  Mindestaktionen im tatsächlichen Worker und in der Bestandsaufnahme um.
- Das Fehlen einer im geltenden Zielvertrag belegten Tatsache ist ein fachlich vorgesehener Schutzbefund.
  Ein positives Ergebnis ist nur aus belegbaren Tatsachen möglich. Die regulären Tests verwenden folglich
  auch tatsächlich vorhandene unbestimmbare Resultatfakten.
- Der private Bestand und die regulären Tests werden ergänzt. Die fachliche Autorisierung bleibt in der
  Fachdomäne; ihr vorhandener Freigabeablauf muss die konkrete Vorschau und freigegebene Wirkung tatsächlich
  tragen. Eine individuell freigegebene Übernahme ist eine eigene durable Auftragsabsicht bis zur verifizierten
  Wirkung. Der gemeinsame Produktbau und die vollständige Abnahme sind in
  den zugehörigen Bau- und Nachweiszellen verankert.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-40` bis `PRV-CT-68` prüfen alle 29 Kriterien einschließlich realer Mindestaktionen, der tatsächlichen Auftrags- und Bedarfsermittlung und des IAM-Anschlusses. `PRV-CT-01` bis `PRV-CT-39` und `PTC-CT-01` bis `PTC-CT-07` sowie bestehende IAM-Verträge bleiben erhalten. | `make test` |
| Signaturstand, Architektur | Bestehende öffentliche Port-/Connector-Formen und deren Baseline bleiben hinsichtlich der Klassifikation unverändert. Bibliothek und Kern behalten ihre Modulgrenzen. | `make port-signaturen-check`, `make architecture-check` |

## Re-Evaluierungs-Trigger

Ein regulärer Vertrags- oder IAM-Abnahmefall weist nach, dass eine tatsächlich zugesagte, sichere und fachlich
freigegebene Behandlung mit den vorhandenen Port- und Connector-Fakten nicht ausgedrückt werden kann. Der Fall
wird im regulären Vertragsbericht bzw. dem IAM-Abnahmebericht verankert und die konkrete Normkollision neu
bewertet. Ein tatsächlich unbestimmbarer Sachverhalt allein ist die geschuldete konservative Klassifikation.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | [slice-573](../planning/in-progress/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
