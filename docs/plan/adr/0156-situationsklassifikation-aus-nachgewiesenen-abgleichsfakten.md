# ADR-0156: Situationsklassifikation aus nachgewiesenen Abgleichsfakten

**Status:** Accepted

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
Nr. 1, 2 und 4, [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1,
2, 4–6, [SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1–3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1–4,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1/2,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek),
[SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 2,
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
2. Die stabile lokale Identitäts- und Eigentumsbindung und belegte
   Bedarfsvollständigkeit werden intern am tatsächlichen Ressourcen-/Mandanten-/Zielbezug geführt. Die öffentliche
   Typform erhält keine zusätzlichen Felder. Bei unterstützten Markern sind vorhandene eigene, tatsächlich
   fehlende, widersprechende und unbestimmbare Merkmale zu unterscheiden. Ein boolesches negatives Markerresultat
   allein belegt nicht das Fehlen fremder Merkmale. Nur nachweislich fehlende eigene und nicht widersprechende
   fremde Marker im konkreten Kontext tragen den Merkmalsnachzug eines lokal nachgewiesenen eigenen Objekts.
   Ohne Markerunterstützung trägt bei eindeutiger Identität der tatsächlich belegte lokale Nachweis. Wo nötige
   Fakten fehlen, gilt der konservative Ausgang. Verwaist wird bei vollständigem letzten Bedarfsentfall gemeldet,
   unabhängig von Retain/Disable/Remove; unvollständige Bedarfs-/Bestandsermittlung rechtfertigt keine daraus
   abgeleitete Entfernung. Bleibende berechtigte Bedarfe bleiben wirksam. Eigentum und Scope sind eigene Prüfungen.
   Der Vollständigkeitsbeleg wird je Ressource geführt (SPEC-676 Nr. 1). Es gilt:
   - Für andere Fachdomänen als `iam` bindet die Komposition die unveränderte `DesiredStateRecorder`-Form privat an
     die tatsächlichen Erfassungsvorgänge. Der Beleg entsteht allein aus dem Aufbau der Fachdomäne oder der
     Nachermittlung einzelner Ressourcen aus dem autoritativen Bestand, wenn die geführte Menge übereinstimmt. Eine
     reguläre Änderung erhält ihn. Eine unvollständige Ermittlung entzieht ihn allein den betroffenen Ressourcen, der
     ganzen Fachdomäne nur, wenn der Kreis nicht bestimmbar ist oder ihr Bestand im Ganzen neu aufgebaut wird.
   - Für `iam` trägt die Ableitung des Paars den Beleg: Sie liest alle Eingaben des einen Bedarfs und schreibt die
     ganze Zielvorgabe mit dem Auftrag in einer Transaktion. Das gilt auch für Aufträge von vor dem Upgrade; ein
     Aufbau über den Mandanten entsteht nicht. Ein Paar mit `DISABLED` oder `DELETED` ist ein lebender Bedarf.
   - Ein Restore entzieht keinen Beleg. Bestand, Bedarfe, Belege und Aufträge gehen gemeinsam auf den Stand der
     Sicherung zurück; ein erneuter Aufbau läse denselben Stand. Der sofortige Entzug nach
     [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) bleibt so erhalten.
   - Ein bei seiner Ableitung belegter Entzug von Inhalten und ein belegtes Deaktivieren laufen auf einer bestätigten
     Ressource auch, wenn der Beleg später entfällt. Eine Entfernung, die allein aus fehlendem Bedarf gefolgert ist,
     wird ohne Beleg zurückgehalten; das Löschen der Ressource verlangt den Beleg auch beim Schreibaufruf.
   - Ist eine Schutzmaßnahme mangels Vollständigkeitsbeleg zurückgehalten oder verlangt ein anderer lebender Bedarf,
     was eine vorrangige Schutzmaßnahme einschränkt, erhält die ganze Ressource bis zur Auflösung durch die Fachdomäne
     keine erweiternden und keine neutralen Änderungen, auch nicht für unbeteiligte Inhalte und ohne Frist; belegte
     Entzüge laufen weiter, und `iam` ist nicht betroffen (SPEC-676 Nr. 3).

   Kein öffentlich wählbarer Vollständigkeitsparameter und keine neue Connector-Fähigkeit. Eine Situationssperre
   ersetzt nicht den Vorab-Abgleich eines weiteren Auftrags: Sein Ausgang folgt aus seinem eigenen aktuellen Befund,
   für `iam` bei fortbestehender Mehrdeutigkeit `MATCH_AMBIGUOUS` (SPEC-677 Nr. 2 d) und e)).
3. Die individuelle generische Erstübernahme verwendet die vorhandenen Verträge `adopt`, `ProvisioningAuthority`
   (`ADOPT`), `OrderStore` und `ReleaseCheck` des konkreten Sollstands. Die Fachdomäne zeigt die konkreten
   freizugebenden Feldänderungen und Zuordnungen anhand ihrer bereits autorisierten, tatsächlichen Beobachtung und
   des Sollzustands aus. Sie hält die ausgewiesenen konkreten Wirkungen gemeinsam mit der stabilen Zielidentität,
   der Ressourcen-/Mandanten-/Zielbindung, dem änderbaren Feld- und Mitgliederumfang und den freigegebenen Soll-
   und Bindungsrevisionen in einem eigenen autoritativen, unveränderlichen Freigabedatensatz. Der vorhandene
   `ResourceRef`-Bezug muss die tatsächlich benötigte stabile Zielidentität im konkreten bestehenden Zielvertrag
   sicher tragen. Wenn er dies nicht trägt, ist die individuelle generische Übernahme nicht zulässig.
   Die Komposition bietet dafür die vorhandene Driving-Port-Form `DomainProvisioningPort` allein über die an
   diesen Freigabebestand gebundene Fachdomänenumsetzung an. Sie vergleicht die tatsächlichen `adopt`-Argumente
   mit dem konkreten Freigabedatensatz, bevor sie an die private gebundene Bibliotheksumsetzung delegiert.
   Der bereits vorgesehene fachdomäneneigene `OrderStore`-Adapter vergleicht in der Fachdomänenanwendung vor
   dem eigentlichen Speicher beim bestehenden `create` und `compareAndSet` den tatsächlich übergebenen
   `ProvisioningOrder`, insbesondere die stabile Ressourcen-/Ziel-
   und Sollbindung sowie jede konkrete Operation, Feldwert- und Mitgliederwirkung, mit derselben Freigabe und
   führt den tatsächlich aufgenommenen Auftragsbezug im privaten autoritativen Bestand. `ADOPT` und `ReleaseCheck`
   lesen diesen Freigabebestand, vor Versand ist der konkrete tatsächlich aufgenommene Auftragsbezug erforderlich.
   Eine noch offene Übernahme bewahrt den gebundenen Freigabestand bis zum tatsächlichen Abschluss, auch wenn ein
   Aufruf endet oder neu vorgenommen wird. Eine ausdrücklich entzogene Freigabe autorisiert keine neue Wirkung.
   Keine weitere Wirkung außerhalb des tatsächlich ausgewiesenen und autorisierten Deltas wird aufgenommen oder
   versandt. Der tatsächliche Worker prüft die technische stabile Identität, die Verwaltung und die jeweils
   geltende Freigabe unabhängig. Fehlt der konkrete Freigabe-/Aufnahmebezug, ist die Übernahme abgewiesen. Die
   übrigen Situationen bleiben im gemeinsamen Bibliotheksvertrag nutzbar. Es gibt keine neue öffentliche Vorschau-,
   Digest-, Freigabe- oder Connector-Signatur und keinen Zugriff auf fremde Modultabellen.
   Die Bibliothek führt exakt eine offene Übernahmeabsicht, setzt unterstützte freigegebene Marker und die
   notwendigen zulässigen Feld-/Zuordnungsänderungen innerhalb derselben Übernahmeoperation um und verifiziert sie
   vollständig. `ADOPTED` und erfolgreiche Ownership-Rückgabe setzen verifizierte Übernahme voraus. Eine noch
   offene Übernahmeabsicht ist kein eigener Eigentumsbeleg; `WRITE_LOCKED` zeigt die fehlende erfolgreiche Antwort
   an. Ein wiederholter berechtigter Aufruf verwendet die gebundene Absicht und schafft keine zweite Übernahme.
   Der laufende Worker und sein Wiederaufnahmevertrag gelten, insbesondere bei Teilwirkungen und unbekanntem
   Ausgang. Die Aufnahme der Absicht und die tatsächliche Erfolgsaufzeichnung nach `commandId` bleiben getrennte
   Vorgänge, externe Aufrufe erfolgen außerhalb der fachlichen Transaktion. Der Operator erhält mit dieser
   Entscheidung auch die konkrete Auslegung des bisher nur in seiner Form beschriebenen `adopt`-Rückgabewegs.
   Die IAM-Vorschau nach SPEC-364 und die bereits vorab freigegebene IAM-Automatik nach SPEC-365 behalten ihre
   tatsächlichen Sperren, Eigentumsbedingungen, Zielausschlüsse und Verifikationspflichten. Kein generischer
   Freigabeweg eröffnet eine zusätzliche IAM-Operation. Der gemeinsame Worker behält die Ursachen und Folgen
   des tatsächlichen IAM-Befunds nach SPEC-137/138/139 und den referenzierten Zielregeln. Mehrdeutiger Treffer
   ist `MATCH_AMBIGUOUS` mit nicht dauerhafter Quarantäne, die tatsächlich unzulässige Fremdbestandsänderung
   oder Geltungsbereichsschreitung ist `SCOPE_VIOLATION` mit dauerhaftem Fehlerstatus und Wiederaufnahmeausschluss.
   Bestehende technische Lesefehler behalten ihre jeweilige Ursache und Zustandsfolge; kein generischer
   Situationscode ersetzt die bereits geltenden spezifischen IAM-Abweisungen.
4. Wirkung des konkreten ursprünglichen Aufrufs und allgemeine Eigentumsaussage werden getrennt belegt. Bei
   nachgewiesener Wirkung erfolgt vollständige Sollverifikation ohne erneute Änderung. Andernfalls bleiben
   unbekannter Ausgang und Sperre bis zum konkreten Nachweis sicherer Fortsetzung. Idempotenzschlüssel,
   bedingtes Schreiben und `CONVERGENT_SET` tragen allein mit der tatsächlich belegten Garantie im gebundenen
   früheren und aktuellen Aufrufkontext; beim letzteren ist die neue Lesung nach der belegten Wirkungsfrist
   zwingend. Alle aktuellen fachlichen und technischen Prüfungen, Versions-/Bindungsregeln, Restore-Sperren
   und Quarantäne-/Auditfolgen bleiben auch bei dieser Wiederaufnahme verbindlich. Eine fachliche Entscheidung
   oder Versionsfreigabe allein ist kein Nachweis. Eine nicht ausführbare Schutzmaßnahme erhält auch bei der
   situationsbezogenen Sperre oder nicht belegten Bedarfslage die bereits vorgesehene zusätzliche
   Sicherheitsmeldung `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. Der tatsächliche Situationsbefund
   und Auftragsursachencode bleiben unterscheidbar und erhalten. Die regulären Klassifikationsfälle beobachten
   diese Meldung ausdrücklich an der tatsächlich gesperrten autorisierten Schutzmaßnahme.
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
| D — Wie C, Vollständigkeit je Mandant und Fachdomäne, Rücksetzen bei jedem Restore | Ein Beleg statt vieler, einfacher Bestand | Hält nach dem Restore Entzüge auf, die [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) sofort verlangt, ohne weiteren Nachweis zu gewinnen; eine unvollständig ermittelte Ressource sperrt alle übrigen; für `iam` fehlt ein Weg, auf dem der Beleg entsteht |

## Konsequenzen

- Die fachdomänenunabhängige Bibliothek besitzt eine gemeinsame, testbare Klassifikation und setzt deren
  Mindestaktionen im tatsächlichen Worker und in der Bestandsaufnahme um.
- Das Fehlen einer im geltenden Zielvertrag belegten Tatsache ist ein fachlich vorgesehener Schutzbefund.
  Ein positives Ergebnis ist nur aus belegbaren Tatsachen möglich. Die regulären Tests verwenden folglich
  auch tatsächlich vorhandene unbestimmbare Resultatfakten.
- Der private Bestand und die regulären Tests werden ergänzt. Die fachliche Autorisierung bleibt in der
  Fachdomäne; ihr vorhandener Freigabeablauf muss die konkrete Vorschau und freigegebene Wirkung tatsächlich
  tragen. Eine individuell freigegebene Übernahme ist eine eigene dauerhafte Auftragsabsicht bis zur verifizierten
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
| 2026-12-22 | Accepted durch den Menschen nach gemeinsamer Prüfung von ADR und Spezifikation R3 mit Nachträgen, mit der Entscheidung für die Erweiterungssperre der ganzen Ressource | [Nachschau](../../reviews/2026-12-22-slice-573-adr-0156-spec-r3-nachtrag2-nachschau.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
