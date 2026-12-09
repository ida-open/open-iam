# Aufträge und Warteschlangen: Kennungen je Eintrag

**Art dieses Dokuments:** Verzeichnis. Es enthält keine Anforderungen und keine Festlegungen; verbindlich sind das
[Lastenheft](../../spec/lastenheft.md) und die [Spezifikation](../../spec/specification.md). Weicht dieses Verzeichnis
von ihnen ab, gelten sie.

**Für wen:** für Entwicklerinnen und Entwickler, die zu einer Hintergrundarbeit des Frameworks die Stelle in der
Spezifikation und die Anforderung im Lastenheft suchen. Die Zustände und die Handlung bei Gescheitertem je Auftragsart
stehen in der [Anwenderseite](../user/auftraege-und-warteschlangen.md).

Hintergrundarbeit läuft über zwei Driving Ports mit je einer Operation `runDue(work, scope)`; die Spezifikation führt
je `work` den Abschnitt, der die fällige Arbeit festlegt, den Umfang einer Gruppe und den Bereich (`scope`). Beide
führen [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) technisch aus.

## Hintergrundarbeit des Kerns

`BackgroundWorkPort` in `blf-api`:
[SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns). Die Klammer nennt je
Eintrag das Modul der Umsetzung.

- `RECALCULATION` (`blf-engine`): Spezifikation [SPEC-004](../../spec/specification.md#spec-004--recalculation-job),
  [SPEC-489](../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge); Lastenheft
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
- `RECALCULATION_CATCHUP` (`blf-engine`): Spezifikation
  [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 5; Lastenheft
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
- `RULE_ACTIVATION` (`blf-engine`): Spezifikation [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation)
  Nr. 4; Lastenheft [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
- `CLEANUP` (`blf-engine`): Spezifikation
  [SPEC-402](../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 3 d),
  [SPEC-443](../../spec/specification.md#spec-443--idempotenz-über-commandid) Nr. 7; Lastenheft
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `EVENT_PROCESSING` (`blf-engine`): Spezifikation
  [SPEC-492](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3 a); Lastenheft
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung).
- `EVENT_DELIVERY` (`blf-engine`): Spezifikation
  [SPEC-492](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 3 b); Lastenheft
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung).
- `PROCESS_STEP` (`blf-process`): Spezifikation [SPEC-454](../../spec/specification.md#spec-454--prozess-port) Nr. 7;
  Lastenheft [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `PROCESS_WAKE` (`blf-process`): Spezifikation [SPEC-454](../../spec/specification.md#spec-454--prozess-port) Nr. 4;
  Lastenheft [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `PROCESS_ABORT` (`blf-process`): Spezifikation [SPEC-005](../../spec/specification.md#spec-005--prozessdefinition)
  Nr. 4 c); Lastenheft [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).
- `PROCESS_CLEANUP` (`blf-process`): Spezifikation
  [SPEC-462](../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 6
  e); Lastenheft [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- `AUDIT_CHECKPOINT` (`blf-security`): Spezifikation
  [SPEC-222](../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel) Nr. 3;
  Lastenheft
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- `PSEUDONYMIZATION_RUN` (`blf-security`): Spezifikation
  [SPEC-236](../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 4,
  [SPEC-241](../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung); Lastenheft
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung).
- `ISSUER_REJECTION_SUMMARY` (`blf-security`): Spezifikation
  [SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns),
  [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation) Nr. 7; Lastenheft
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a).

### Objektlöschung und Neuberechnung

Der gewöhnliche Objektbefehl entfernt in der Löschtransaktion die offenen Urheber des Objekts und seine
Berechnungsvermerke samt gespeicherten Basiswerten. Ein wartender Neuberechnungsauftrag hält Kennungen, Regelstand,
Urheber und Lease. Der Worker schließt ihn nach der Löschung ohne Rückschreibung ab. Die offenen Urheber anderer
Objekte bleiben ihrem jeweiligen Auftrag zugeordnet. Fachliche Zielaufträge gehören zu den IAM-Modulen.
Siehe [SPEC-125](../../spec/specification.md#spec-125--relationen-und-löschen) d) und
[SPEC-240](../../spec/specification.md#spec-240--löschen-vernichten-und-restore) Nr. 1.

### Paketaktivierung in der Referenzkomposition

Beide Referenzkompositionen binden den Aktivierungsauftrag an denselben Speicher wie die Neuberechnungsaufträge.
Ihr `worker()` bearbeitet `RULE_ACTIVATION` und `RECALCULATION` für die Mandanten. Der Aufrufer startet den Worker
nach der Initialisierung. Einzelne Aufrufe sind über `ruleActivation.runDue` möglich. Die Einstellung
`eventCausesCleanupBatchSize` setzt `EVENT_CAUSES_CLEANUP_BATCH_SIZE` beim Aufbau der Komposition um. Sie
begrenzt die Zahl der Objektaufträge einer Aktivierungsgruppe und in der Basiskomposition auch die Zahl der
Prozessschritte je Übernahme. Der Default für beide ist 500. Der gespeicherte Cursor
setzt eine unterbrochene Gruppe am zuletzt festgeschriebenen Objekt fort. Die Materialisierung übernimmt die
bestätigten Principals der Aktivierung aus dem gespeicherten `CauseSet`. Ein `onlyBy` setzt eine belegte aktuelle
und historische Personenbindung voraus.

## Hintergrundarbeit der IAM-Module

`IamBackgroundWorkPort` in `open-iam-api`:
[SPEC-531](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module). Form und Regeln
sind die von [SPEC-486](../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns); jedes
IAM-Modul setzt den Port für seine Arbeiten um, die Klammer nennt das Modul.

- `LIFECYCLE_DUE` (`open-iam-identity`): Spezifikation
  [SPEC-226](../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist) Nr. 1 und Nr. 2;
  Lastenheft [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt).
- `TENANT_ERASURE` (`open-iam-identity`): Spezifikation
  [SPEC-301](../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 5 a) bis c); Lastenheft
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung).
- `PRINCIPAL_LINK_EXPIRY` (`open-iam-identity`): Spezifikation
  [SPEC-346](../../spec/specification.md#spec-346--zuordnung-der-principals) Nr. 5 f); Lastenheft
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).
- `SOURCE_RUN` (`open-iam-identity`): Spezifikation
  [SPEC-359](../../spec/specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 2 bis Nr. 4 und Nr. 8; Lastenheft
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).
- `SOURCE_HOLD_EXPIRY` (`open-iam-identity`): Spezifikation
  [SPEC-360](../../spec/specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall) Nr. 8;
  Lastenheft [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).
- `SOURCE_REPORT_CLEANUP` (`open-iam-identity`): Spezifikation
  [SPEC-359](../../spec/specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 10,
  [SPEC-378](../../spec/specification.md#3-defaults-und-konstanten); Lastenheft
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).
- `ASSIGNMENT_DUE` (`open-iam-access`): Spezifikation
  [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 4 und Nr. 5,
  [SPEC-424](../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
  Nr. 4; Lastenheft [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- `ROLE_RECALCULATION` (`open-iam-access`): Spezifikation
  [SPEC-308](../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung) Nr. 5 b); Lastenheft
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- `GOVERNANCE_DUE` (`open-iam-governance`): Spezifikation
  [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 4 und Nr. 5;
  Lastenheft [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung).
- `REQUEST_EXECUTION` (`open-iam-governance`): Spezifikation
  [SPEC-310](../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6,
  [SPEC-315](../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 5; Lastenheft
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung).
- `PROVISIONING_ORDER` (`open-iam-provisioning`): Spezifikation
  [SPEC-119](../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3,
  [SPEC-451](../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 5; Lastenheft
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung).
- `TARGET_DERIVATION` (`open-iam-provisioning`): Spezifikation
  [SPEC-408](../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 7 d);
  Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- `INVENTORY_RUN` (`open-iam-provisioning`): Spezifikation
  [SPEC-363](../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 2; Lastenheft
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
- `DRIFT_CHECK` (`open-iam-provisioning`): Spezifikation
  [SPEC-183](../../spec/specification.md#3-defaults-und-konstanten),
  [SPEC-140](../../spec/specification.md#spec-140--paginierung-des-zielbestands); Lastenheft
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung).
- `EXEMPTION_EXPIRY` (`open-iam-provisioning`): Spezifikation
  [SPEC-364](../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) Nr. 6; Lastenheft
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
