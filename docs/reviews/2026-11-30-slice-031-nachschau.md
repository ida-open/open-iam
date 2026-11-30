# Review-Report: slice-031-korrekturen-spec-review, Nachschau — 2026-11-30

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
abgelegt: wortgleich bis auf den Hinweis zur Ablage, mit verlinkten Kennungen und umbrochenen Zeilen.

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

**Review-Art:** Nachschau nach dem Leitfaden `.harness/skills/reviewer.md`, „Budget und Ende“ Nr. 4: ein Lauf, allein
die behobenen Findings, keine Korrektur danach.

**Gegenstand:** die HIGH der Berichte zu slice-014 bis slice-017, die Vault-Variante N und die Entscheidungen in §1
von slice-031.

**Geprüfter Stand:** Unterschied von Commit `102fa86` zum Arbeitsbaum auf `main` (HEAD `35cdbff`, dazu uncommittete
und unversionierte Dateien), Lastenheft 0.89.0.

**Modell:** claude-sonnet-5-5. Keine Datei geändert, keine Messung, kein Container, kein Netz.

**Ungeprüft:**

- Kein Gate-Lauf; `make gates`, Links und Zeilenlängen hat dieser Lauf nicht geprüft. Die DoD prüft er nicht.
- Gelesen sind die Unterschiede in `spec/`, `docs/user/` und `docs/plan/` samt
  [ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) und slice-032. Unveränderte
  Stellen sind nur gezielt durchsucht; weitere Sätze „endet vor dem Aufruf“ sind nicht einzeln gegen N-H-1 gehalten.
- Belege: `ldap-refint-2.6.16/run.out` und `vault-varianten-2.2.2/run.out` nur in Ausschnitten, `probe.py` kaum.
- Rückverfolgbarkeit, REST-Verträge, Metriken und neue Pflichtfälle sind nicht vollständig gegeneinander abgeglichen.

## Stand je behobenem Punkt

### HIGH der Berichte

| Befund | Stand | Fundstelle |
|---|---|---|
| 014 H-1 Antragsfrist | behoben | SPEC-310 Nr. 4, SPEC-315 Nr. 6, GOV-E2E-004; [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) e) |
| 014 H-2 Ruhende Benennung am Angebot | behoben | SPEC-340, SPEC-423, SPEC-425 Nr. 3 a), GOV-E2E-043; [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) |
| 014 H-3 Audit-Liste | behoben | SPEC-314 Nr. 4 a), GOV-E2E-010, GOV-E2E-029, IDN-E2E-015 |
| 014 H-4 (führt slice-009) | getragen | slice-009 §1 nennt `THR-043`; siehe N-L-2 |
| 015 H-1 Entzug neben scheiterndem Teil | teilweise | SPEC-137 Nr. 11, SPEC-450 Nr. 6 f); offen in SPEC-239 Nr. 2 (N-H-1) |
| 015 H-2 Gemeinsame Zielobjekte | behoben | SPEC-137 Nr. 12, SPEC-450 Nr. 6 g), `TGT-CT-13`, PROV-E2E-020; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) q) |
| 015 H-3 LDAP-Verweise | behoben | SPEC-144 Nr. 8, LDAP-E2E-012; [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f) |
| 015 H-4 Bezug der Meldung | behoben | SPEC-123 g), PROV-E2E-018; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o); siehe N-M-8 |
| 015 H-5 Felder der Abbildung | behoben | SPEC-452 Nr. 2 l), `TGT-CT-08`; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e); siehe N-M-4, N-M-5 |
| 015 H-6 Eigene Entity bei Vault | behoben | SPEC-212 (`deny`), SPEC-146 Nr. 11; [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele); siehe N-I-2 |
| 015 H-7 Zurückschreiben | behoben | SPEC-146 Nr. 9; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) q); Anleitung Vault |
| 015 H-8 `metadata` | behoben | SPEC-212 Voraussetzung (b); [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele); Anleitung Vault |
| 016 H-1 Abdeckung des Threat Models | behoben | SPEC-049 Nr. 1, `TM-01` bis `TM-05`; Register SPEC-113, SPEC-115 |
| 016 H-2 Pflichtgate ohne Stufe | behoben | SPEC-088 Release-Zeile, SPEC-090; [LH-QA-25](../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) |
| 016 H-3 `P-05` | behoben | SPEC-066 `P-05d` bis `P-05g`, SPEC-079; [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) |
| 016 H-4 Ohne CVSS-3.1-Wert | behoben | SPEC-195 Anm. 3, `SC-08`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) |
| 016 H-5 Disposition | behoben | SPEC-070, SPEC-071, `SC-03`, `SC-11`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) a), b) |
| 016 H-6 Nachweis der Genehmigung | behoben | SPEC-498, SPEC-499, `SC-13`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) d); siehe N-M-2 |
| 016 H-7 Eine Verlängerung | behoben | SPEC-071 Nr. 2, `SC-09`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) a); siehe N-M-3 |
| 016 H-8 Advisory-Snapshot | behoben | SPEC-073, `SC-12`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) e) |
| 016 H-9 Vergleich nach Veröffentlichung | behoben | SPEC-064, SPEC-067 g), `P-09`; [LH-RB-13](../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) b) |
| 016 H-10 Modulversionen | behoben | SPEC-428 Nr. 10, SPEC-062, LIB-E2E-011; [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) |
| 016 H-11 Liste der Ports | behoben | SPEC-299 Nr. 1 b) und Nr. 6, SPEC-500, `OWN-ADAPTER-05` |
| 016 H-12 (führt slice-005) | getragen | slice-005 §2: roter Fall je Schwelle; siehe N-L-1 |
| 016 H-13 Verstellbare Defaults | behoben | SPEC-127 Nr. 2, `SC-14`; siehe N-M-9 |
| 016 H-14 Abhängigkeitsbaum des Kerns | behoben | SPEC-106; [LH-QA-25](../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) |
| 017 H-1 CVSS 6,9 | behoben | [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) und Messmethode, SPEC-195, `SC-08` |
| 017 H-2 Leistungswerte | behoben | SPEC-127 Nr. 2, SPEC-203 Nr. 8; [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) |
| 017 H-3 Art. 17 DSGVO | behoben | SPEC-250, Zeile Art. 17 Abs. 1 |

### Vault-Variante N

| Punkt | Stand | Fundstelle |
|---|---|---|
| Vault-Variante N | behoben | [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele), SPEC-146 Nr. 11 und Nr. 12, SPEC-212, CLOUD-E2E-019, Anleitung |

### Zweite Entscheidungstabelle

| Punkt | Stand | Fundstelle |
|---|---|---|
| Sperrliste | behoben | SPEC-452 Nr. 2 l), SPEC-408 Nr. 2 e) und Nr. 9, PROV-E2E-021; N-M-4, N-M-5 |
| LDAP, einziges Mitglied | behoben | SPEC-144 Nr. 8 b), c); Beleg `ldap-refint-2.6.16/` R1, R2, R6; N-M-10 |
| Verweise nach Namen | behoben | SPEC-144 Nr. 9, SPEC-501, `ARC-112`; [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) g), h); N-M-6, N-M-7 |
| Gescheiterter Entzug | behoben | SPEC-137 Nr. 11 e), `TGT-CT-12`, JDBC-E2E-014; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) |
| Vault, `metadata` auch bei Gruppen | behoben | SPEC-212 Voraussetzung (b); [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele); [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Entscheidung 23 |
| Ausnahmen, Betriebsart | behoben | SPEC-498 Nr. 7, SPEC-502, SPEC-090, `SC-15`, `SC-16`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) f); [ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) |

Die Festlegungen des Bearbeiters unter der Tabelle (Mitgliedschaftsfelder fest gesperrt, Verweisfunktionen nur auf
Aufruf, Zwei-Personen-Betrieb als Vorgabe) sind an denselben Stellen so eingearbeitet.

## Neue und offene Findings

### HIGH

**N-H-1** · HIGH · offen aus 015 H-1 · [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
verifizierbar: nein · Klasse: Ältere Abbruchregel neben neuer
Entzugsregel

- **Fundstelle:** `spec/specification.md`, SPEC-239 Nr. 2: „endet der Auftrag vor dem Zielaufruf dauerhaft mit
  `MAPPING_VIOLATION`“. Der Absatz ist nicht geändert.
- **Widerspruch:** SPEC-137 Nr. 11 sagt „Kein Scheitern eines anderen Teils eines Auftrags verhindert einen verlangten
  Entzug“ und verlangt in a) den Aufruf von `apply` mit allein den Entzügen.
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Negative, Abbildung) ist
  angepasst, SPEC-239 nicht.
- **Szenario:** Die Abbildung nennt ein rückführbares Attribut, und die Policy verweigert dem Systemkontext
  `pseudonym.reidentify.target`. Ein Auftrag aus `SECURITY_HOLD` oder Austritt braucht zugleich dieses Attribut. Eine
  Umsetzung nach SPEC-239 ruft das Ziel nicht auf; das Konto bleibt aktiv und behält seine Rechte. Eine Umsetzung nach
  SPEC-137 deaktiviert es.
- Kein Slice in `open/` führt den Punkt nach Kenntnis dieses Laufs; nach dem Leitfaden braucht er einen.

### MEDIUM

**N-M-1** · Klasse: Fehlerkennung verdeckt ausstehenden Entzug

- **Fundstelle:** SPEC-137 Nr. 11 c): „Ist ein Entzug dauerhaft abgewiesen, trägt er dessen `reasonCode`, sonst den
  des anderen Teils.“
- **Szenario:** Eine Sperre trifft auf eine Zuordnung außerhalb der Positivliste, und das Ziel ist bis zur Erschöpfung
  der Versuche nicht erreichbar. Der Auftrag steht mit `PRIVILEGE_EXCEEDED` in Quarantäne, wie nach ausgeführtem
  Entzug. Wer entscheidet, erkennt am Code nicht, dass das Konto noch aktiv ist.

**N-M-2** · Klasse: Verlangtes Berichtsfeld fehlt im Berichtsschema

- **Fundstelle:** SPEC-498 Nr. 5 und SPEC-090 verlangen von `api-compatibility-check` `approvalAnchorDigest`,
  `approvalMode` und `approvals[]`, dazu `commit` und `artifactDigest`. `ApiCompatibilityReport` (SPEC-079) führt
  keines davon. `SupplyChainGateResult` (SPEC-074) hat die Genehmigungsfelder, aber weder `commit` noch
  `artifactDigest`.
- **Szenario:** Eine Umsetzung nach den Schemata liefert Berichte, die `release-evidence-check` nach SPEC-090
  abweist, oder gleicht die Freigabe eines inkompatiblen Release nicht ab.

**N-M-3** · Klasse: Zählgrundlage ohne Ablage

- **Fundstelle:** SPEC-071 Nr. 2 c) zählt die „in den Nachweisen früherer Releases archivierten“ Records. SPEC-090 und
  SPEC-498 Nr. 5 legen im Release-Nachweis nur `recordType`, `recordId`, `principals`, `keyIds` und `selfApproval` ab.
  Wie das Gate ohne Netz an frühere Nachweise kommt, steht nirgends.
- **Szenario:** Eine Umsetzung archiviert nur die Kennungen. Nach dem Entfernen der ersten Ausnahme aus dem Register
  lässt sich der Schlüssel aus Komponente, Version und Befund nicht zuordnen. Allein `SC-09` fiele auf, die Ablage
  muss jede Umsetzung selbst erfinden.

**N-M-4** · Klasse: Aufzählung enger als die zugesagte Klasse

- **Fundstelle:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) sagt die Abweisung jedes Felds zu,
  über das das Ziel Zustand oder Anmeldegeheimnis
  steuert. SPEC-452 Nr. 2 l) (1) beschreibt dieselbe Klasse; geprüft wird die Tabelle. Bei `ldap` fehlen dort etwa
  `shadowMax`, `shadowInactive`, `shadowLastChange`, `authPassword`, `pwdStartTime` und `pwdEndTime`.
- **Einschränkung:** Die Wirkung dieser Attribute stammt aus Kenntnis der LDAP-Schemata, nicht aus einem Beleg des
  Repositories.
- **Szenario:** Eine Abbildung legt ein Quellattribut ohne Freischaltung auf `pwdEndTime`. Wer das Quellattribut
  ändert, verlängert oder beendet die Gültigkeit des Kontos, obwohl die Zusage die Abweisung nennt.

**N-M-5** · Klasse: Rücknahme eines Werts gilt nicht als Entzug

- **Fundstelle:** SPEC-137 Nr. 11 a) und e): „Entzug“ ist Deaktivieren, Löschen und Entziehen einer Zuordnung; bei
  eigener Abweisung fehlen `attributes`, und freigeschaltete Felder werden erst nach den Entzügen geschrieben.
- **Szenario:** Ein Auftrag entfernt einen kompromittierten Wert aus `sshPublicKey` oder `servicePrincipalName` und
  verlangt zugleich eine Zuordnung außerhalb der Positivliste. Der alte Wert bleibt, die Anmeldung damit gelingt
  weiter. Die Anleitung nennt das nicht.

**N-M-6** · Klasse: Audit ohne Gegenstand

- **Fundstelle:** SPEC-501 Nr. 7: Das Ereignis trägt keine Namen und Distinguished Names; `accountRef` entsteht allein
  aus `formerDn`. [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) sagt „jedes Entfernen
  ist auditiert“.
- **Szenario:** Ein berechtigter Principal entfernt allein über `formerNames` mit `includeHeld` die `memberUid`-Einträge
  eines lebenden Kontos aus vielen Gruppen. Das Audit nennt Ziel, Zahl und `includeHeld`, weder das Konto noch die
  Gruppen.

**N-M-7** · Klasse: Mandantengrenze ohne genannte Voraussetzung

- **Fundstelle:** SPEC-501 Nr. 4 bis Nr. 6: `searchBaseDns` und `accountBaseDns` wählt der Aufrufer frei; weder
  `scope` noch Ort der Bindung begrenzen sie.
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), SPEC-501 Nr. 2 und die Anleitung
  verlangen nicht, das
  Verweiskonto auf den Teilbaum des Mandanten zu beschränken.
- **Szenario:** Zwei Mandanten teilen ein Verzeichnis mit getrennten Teilbäumen, und das Verweiskonto des einen darf
  weiter lesen und schreiben. Ein Principal von Mandant A entfernt Mitgliedschaften in Gruppen von Mandant B.

**N-M-8** · Klasse: Meldung ohne Bezug auf den Gegenstand

- **Fundstelle:** SPEC-123 g), `ACCOUNT_MISSING`: „`identityId` ist seine Identität“; `accountRef` fehlt ohne
  `LookupKeyProvider`; `objectRef` ist die Abbildung.
- **Szenario:** Das verschwundene verwaltete Konto gehört zu einem Quellobjekt, das keine Identität ist. Ist die
  Schlüsselverwaltung nicht erreichbar, nennt die Meldung nur Ziel und Befund; ist sie erreichbar, nur einen Suchwert.

**N-M-9** · Klasse: Fester Wert ohne Ablageort

- **Fundstelle:** SPEC-127 Nr. 2 a) und `SC-14` weisen jede Gate-Konfiguration ab, die `SIGNING_TRUST_ANCHOR` setzt.
  SPEC-198 nennt keinen konkreten Aussteller und keine Workflow-Kennung und überlässt sie, anders als etwa SPEC-199,
  nicht ausdrücklich der Harness-Konfiguration.
- **Szenario:** Eine Umsetzung trägt den Anker in die Gate-Konfiguration ein und endet nach `SC-14` mit `ERROR`; eine
  andere legt ihn dort ab, wo ein Änderungsantrag ihn ändern kann.

**N-M-10** · Klasse: Anleitung über den Beleg hinaus

- **Fundstelle:** `docs/user/betrieb-rechte-im-ziel.md`, „Richten Sie auf jeder Datenbank mit solchen Gruppen das
  Overlay `refint` ein“; SPEC-144 Nr. 8 a) verlangt das Nachziehen aus jeder Datenbank. Der Beleg und
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) sagen,
  eine zweite Datenbank sei nicht gemessen. Die Prüfschritte der Anleitung verlangen keine Gruppe in einer anderen
  Datenbank.
- **Szenario:** Konten und Gruppen liegen in verschiedenen Datenbanken, der Betreiber folgt der Anleitung, die Prüfung
  mit Gruppen derselben Datenbank besteht. Ob der Verweis in der anderen Datenbank nachgezogen wird, ist offen.

### LOW

| ID | Befund | Fundstelle |
|---|---|---|
| N-L-1 | slice-005 trägt das Gate-Verhalten zu 016 H-12, nennt aber den widersprechenden Wortlaut nicht | [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md), Zeile Detekt: „Befunde sind Hinweise für das Designreview“ |
| N-L-2 | slice-009 nennt zu 014 H-4 das andere Korrelationsmerkmal, nicht die Sperre des Merkmalwechsels bei Sperrvermerken | SPEC-356 Nr. 3 f); slice-009 §1 |
| N-L-3 | „vergibt er in keinem Ziel neue Rechte“ liest sich als Wirkung über Aufträge anderer Ziele; gemeint ist jede Zielart | `docs/user/ziele-und-quellen.md`, „Teilweise ausgeführt“ |

### INFO

- **N-I-1:** [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) („eine weitere
  Akzeptanz derselben Bedrohung ist die Verlängerung“) und SPEC-056 mit
  `threatId` als Schlüssel begrenzen die Akzeptanz einer Bedrohung auf zwei Records für ihre ganze Lebenszeit, auch
  mit anderem `scope`. [ADR-0011](../plan/adr/0011-threat-modeling-und-security-architecture.md) ist nicht geändert.
- **N-I-2:** Variante N mit `deny` ist nicht als eine Form gemessen (`deny` an P und T), und für Vault gibt es keinen
  Pflichtfall zur Eskalation am Ziel. [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und die
  Spezifikation benennen beides; es zählt nicht höher.

### Befunde außerhalb des Gebiets

Keine.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | geprüft; hinzugefügte Zeilen ohne `SPEC-`-, `ARC-`- und ADR-Kennung; Befunde nur N-M-4, N-I-1 |
| `spec/specification.md` | geprüft; keine ADR, kein Slice, keine Welle; neue `SPEC-`-Überschriften und Default-Zeilen ohne Doppel; sonst Findings oben |
| `spec/specification.md`, Bedrohungsregister | per Skript: jede `DF-` in einer Bedrohung, jede `THR-` mit Fluss oder Boundary und Asset |
| `spec/architecture.md` | geprüft, ohne Befund; Framework und Referenzanwendung bleiben getrennt |
| `docs/user/` | hinzugefügte Zeilen ohne Spec- und Lastenheft-Kennung; Befunde N-M-10, N-L-3 |
| `docs/plan/adr/` | geprüft, ohne Befund; [ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) (`Proposed`) trägt die Lockerung durch den Ein-Personen-Betrieb, Index nachgeführt |
| `docs/plan/adr/belege/0018/ldap-refint-2.6.16/` | `run.out` (Ausschnitte) deckt die Aussagen des Index zu R1, R2, R6 |
| `docs/plan/planning/open/` | slice-009 und slice-005 tragen ihren Befund (N-L-1, N-L-2); slice-032 ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (N-H-1) |
| MEDIUM | 10 |
| LOW | 3 |
| INFO | 2 |

Von den 29 Zeilen der HIGH sind 26 behoben, eine teilweise (015 H-1) und zwei an einen anderen Slice gegeben und dort
getragen. Die Vault-Variante N und die sechs Zeilen der zweiten Tabelle sind behoben.

## Verdikt

**Blockierend:** N-H-1 ist ein offenes HIGH. Nach dem Leitfaden wird nichts mehr korrigiert; ein Slice in `open/` muss
es führen. MEDIUM, LOW und INFO bleiben in diesem Bericht. Dieser Bericht ersetzt keine Verifikation.
