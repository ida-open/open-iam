# Review-Report: slice-809 — 2026-12-26

**Review-Art:** Design/Spezifikation — Entwurf gegen Lastenheft, ADR, benachbarte Festlegungen und Code.

**Gegenstand:** `audit-ohne-mandantensatz-2.md` und `.patch` (ändert allein `spec/specification.md`), erstellt gegen
`af2233627`, gelesen gegen `main` `335223a9e`. Dort stehen die Texte zu 807, zu 808 und zum Abschalten.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-26

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) c), f) und
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) b), f),
  dazu das Glossar
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)
- SPEC-121, 123, 181, 222, 300, 301, 352, 428, 441, 442, 482, 556, 557, 982, 984, Anm. 1 zu `THR-003`, Anm. 3 und 4 zu
  `SEC-13`
- Code: `StoredAuditVerifier`, `PostgresTenantRegistry`, `AuditChainStore`, `AuditChainStoreContract`,
  `AuditChainVerification`, `AuditVerificationComposition`, `Basiskomposition`, `RestoreInitialization`, `TenantId` und
  die Schreiber, die unter einem Mandanten Ereignisse anhängen
- Pläne slice-606, 807, 808

**Gefahren.** Patch in einem eigenen Klon von `335223a9e` angewendet, danach d-check über den ganzen Stand: 0 Befunde.

**Nicht gefahren.** `make gates`, Tests, PostgreSQL. Die Messwerte des Entwurfs sind übernommen, nicht wiederholt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Keine Zelle führt ein Ereignis ohne Kettenkopf. Szenario: Ein Angreifer fügt per SQL allein eine Zeile in `blf_audit` ein. Ein Adapter, der nur Kettenköpfe und Prüfpunkte liest, übersieht sie und besteht trotzdem jede Zelle der Tabelle: `append` schreibt immer einen Kopf, auch in `AVR-SC-04`. `SEC-13` (l) lässt offen, ob ein Kopf entsteht | SPEC-441 Nr. 7 im Entwurf: Ereignis, Prüfpunkt oder Kopf | `audit-ohne-mandantensatz-2.md` · Zellen; `.patch` · Anm. 3 zu `SEC-13` | ja — Mutation „Suche nur in Kopf und Prüfpunkten“ | Zusage ohne trennenden Fall |
| F-2 | LOW | `PERS-CT-16` trennt die drei Quellen nicht. A hat beim ersten Aufruf Ereignisse, Prüfpunkte und Kopf, beim zweiten nur den Kopf. Ein Adapter, der nur Köpfe liest, besteht. Auch die Reihenfolge ist nicht belegt: Die Kennungen des Vertrags sortieren in jeder Sortierung gleich | SPEC-441 Nr. 7 „UTF-8-Bytefolge“ | `.patch` · `PERS-CT-16` | ja — `ContractTenants`: `contract-a`, `contract-b`, `contract-c` | Zusage ohne trennenden Fall |
| F-3 | LOW | Nr. 4 i) (3) begründet mit „Satz und Kette entstehen in einer Transaktion“. Das gilt nur mit Mandantenverwaltung. Ohne sie legt die Initialisierung den Satz ohne Ereignis an, die Kette folgt später. Die Folgerung stimmt, weil kein Weg ohne Satz anhängt | SPEC-300 Nr. 3 b), d); SPEC-301 Nr. 2 | `.patch` · SPEC-222 Nr. 4 i) (3) | ja — `BlfModelComposition.initialize` | Begründung enger als der Bestand |
| F-4 | LOW | Die Grenze in Nr. 4 i) (4) ist unvollständig. Es fehlt der Angreifer, der zur Kette auch einen Mandantensatz einfügt, und der Aufruf der Aufbewahrung allein je Mandant. „ist nichts zu melden“ klingt nach einem heilen Bestand; gemeint ist, dass die Prüfung den Eingriff nicht erkennt. Anm. 1 zu `THR-003` führt diese Fälle nicht | Anm. 1 zu `THR-003` „Nicht erkannt wird“ | `.patch` · SPEC-222 Nr. 4 i) (4) | ja — Lesen | Grenze nicht vollständig genannt |
| F-5 | LOW | Hat eine Zeile in `blf_tenant` eine Kennung in unzulässiger Form, wirft `TenantRegistry.list` `IllegalArgumentException`. `StoredAuditVerifier` fängt sie nicht. Heute scheitern daran Restore und Prüfkommando, künftig auch `verifyInstallationChain`, die bisher davon unberührt ist. Der Text sagt das Ergebnis nicht | SPEC-222 Nr. 4, `NOT_EXECUTED` | `StoredAuditVerifier.kt`, `PostgresStores.kt` | ja — Lesen; nicht gefahren | Fehlerweg nicht festgelegt |
| F-6 | INFO | Zeilenfilter (RLS) des Betreibers können Zeilen in `blf_tenant` verbergen, nicht aber in den Audit-Tabellen. Dann entstehen falsche Befunde. Das ist eine Fehleinrichtung, gehört aber in die Doku | SPEC-300 Nr. 5 c) | `docs/referenzanwendung/audit-pruefung.md` | nein — nicht gefahren | Voraussetzung nicht genannt |
| F-7 | INFO | Ein Befund ohne `tenantId` nennt dem Betreiber keine Stelle, und der Logeintrag beim Restore nennt auch eine zulässige Kennung nicht. Beides ist gewollt; die Anwenderdoku braucht den Weg zum Finden | SPEC-222 Nr. 4 i) (2) | `docs/user/betrieb-audit.md` | ja — Lesen | Anwenderdoku nachzuziehen |

F-1 blockiert nicht: Die Zusage hat eine Prüfform, sie trennt nur nicht scharf genug. Der Text für die Zelle liegt
unten.

## Antworten auf die sieben Punkte

1. **Fehlalarme:** Kein regulärer Weg gefunden. Die gelesenen Schreiber verlangen den Mandantensatz vor dem Anhängen;
   ein unbekannter Mandant ergibt kein Ereignis unter seiner Kennung. Kein gelesener Weg entfernt einen Satz: Er
   besteht im ganzen Löschlauf und danach als `DELETED`. Läuft die Aufbewahrung ab, bleiben Kopf und Satz. Ein
   Restore der Datenhaltung setzt beide auf denselben Stand, und Einträge der Ablage zu einem Mandanten, den der
   Bestand nicht führt, bleiben ohne Wirkung. Die gelesene Umstellung für den Entwicklungsaltbestand
   (`stand-cause-upgrade`) geht die Liste der Mandantensätze durch. Es bleiben F-6 und Entwicklungsbestände, die
   älter sind als die Prüfung des Satzes; diese sind nicht geprüft.
2. **Offenlegung:** Zulässig.
   [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
   f) verlangt die Nennung, und der Port ist ein Eingang des Betreibers. Der Rohwert tritt in den gelesenen Wegen nicht
   aus: Die Meldung von `TenantId` nennt nur die Regel, das Prüfkommando gibt eine neutrale Zeile aus, das Log beim
   Restore nur Code und `scope`. Der Bau darf den Text auch nicht in eine `cause` oder eine SQL-Meldung geben; die
   Zelle „Unzulässige Form“ prüft Ausgabe und Log.
3. **Lastenheft:** Trägt ohne Änderung.
   [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
   b) meint jede nachträgliche Veränderung, Entfernung oder Einfügung, f) wendet das auf das Audit der Installation an.
   Prüfpunkte und Köpfe sind Spuren derselben Kette.
4. **Fälle ohne Befund:** Verständlich und im Text, aber nicht vollständig (F-4).
5. **Port:** Der Geltungsraum entspricht `TenantRegistry.list`. Elf Operationen erfüllen SPEC-181, der Port ist damit
   voll. Beide Kompositionen geben dem Prüfer `readOnlySnapshot`; das gemeinsame Lesebild besteht also. Die Rechte
   der Betriebsrolle genügen: Die Anleitung verlangt schon Lesen auf Mandantenbestand, Ereignissen, Köpfen und
   Prüfpunkten. Eigene Adapter müssen die Operation ergänzen; das ist gewollt und gehört in die Versionshinweise.
6. **Widersprüche:** Keine gefunden, auch nicht zu 807 und 808. slice-808 weist diese Meldung ausdrücklich einem
   eigenen Slice zu. Bei den Zellen fehlen F-1 und F-2.
7. **Patch:** Auf `335223a9e` passt alles außer der Historie-Zeile am Dateiende. Mit ihr neu ans Ende gesetzt ist
   d-check grün.

## Wortlaut der Korrekturen

**F-1**, Anm. 3 zu `SEC-13`, Fall (l):

> (l) am Speicher ein Ereignis ohne Kettenkopf unter einer Kennung ohne Mandantensatz, eines unter einem Text ohne die
> Form einer `tenantId` und der entfernte Mandantensatz eines Mandanten mit Ereignissen, daneben ein gelöschter Mandant

Neue Zelle im Entwurf:

> Ereignis direkt am Speicher, ohne Kettenkopf und ohne Satz (Integration) · ein Befund mit seiner `tenantId` ·
> rote Mutation: Suche nur in Kettenköpfen und Prüfpunkten

**F-2**, `PERS-CT-16`, linke Spalte statt „dabei ein Mandant C, für den allein `lockHead` lief“:

> dabei ein Mandant C, für den allein `lockHead` lief, und zwei Mandanten `contract-d` und `contract-E`, für die allein
> `saveCheckpoint` lief

Rechte Spalte statt „führt beide Male A genau einmal und C nicht, in aufsteigender Reihenfolge“:

> führt beide Male A, `contract-d` und `contract-E` je genau einmal und C nicht, `contract-E` vor `contract-d`

Die Reihenfolge trennt nur an einer Datenbank, deren Sortierung nicht der Bytefolge entspricht; das hält der Bau fest.

**F-3**, SPEC-222 Nr. 4 i) (3), zweiter Satz:

> Anlegen, Löschen, Aufbewahrung und Restore ergeben deshalb keinen: Kein Weg hängt an die Kette eines Mandanten ohne
> Mandantensatz an (SPEC-300 Nr. 3 b) und d)), beim Anlegen entstehen Satz und erstes Ereignis in einer Transaktion
> (SPEC-301 Nr. 2), der Satz bleibt nach der Löschung (SPEC-301 Nr. 5 d)), und beide werden gemeinsam
> wiederhergestellt (Nr. 1).

**F-4**, SPEC-222 Nr. 4 i) (4):

> **Grenze:** Der Befund bleibt aus, wo die Prüfung der Installation nicht läuft oder `NOT_EXECUTED` ergibt: wenn der
> Betreiber allein `verifyChain` ruft, die Aufbewahrung allein je Mandant läuft oder ein Restore ohne `INSTALLATION_ID`
> sie auslässt (Nr. 5 (a)). Nicht erkannt wird der Eingriff, wenn mit dem Satz auch Ereignisse, Prüfpunkte und
> Kettenkopf entfernt sind oder wenn zur Kette auch ein Mandantensatz eingefügt ist; für diesen Mandanten gilt dann die
> Prüfung seiner Kette.

In Anm. 1 zu `THR-003` vor „; und ein Eingriff dessen, der“:

> ; ein Mandant, dessen Satz samt Ereignissen, Prüfpunkten und Kettenkopf entfernt ist, und eine Kette, zu der auch ein
> Mandantensatz eingefügt ist, soweit die Prüfung dieser Kette nichts meldet (SPEC-222 Nr. 4 i) (4))

**F-5**, SPEC-222 Nr. 4 i) (1), am Ende:

> Sind die Mandantensätze nicht lesbar oder trägt einer eine Kennung ohne zulässige Form, ist das Ergebnis der Prüfung
> der Installation `NOT_EXECUTED`; die Meldung nennt den gespeicherten Text nicht.

Die Zelle „Mandantensätze nicht lesbar“ erhält diesen zweiten Fall.

**F-6 und F-7**, beim Bau:

> Die Datenbankrolle der Prüfung liest alle Zeilen des Mandantenbestands und der Audit-Tabellen. Verbirgt ein
> Zeilenfilter Mandantensätze, meldet die Prüfung `TENANT_RECORD_MISSING`, obwohl nichts verändert ist.

> Nennt der Befund keine Kennung, steht im Speicher ein Text ohne zulässige Form. Suche ihn mit Leserecht direkt in den
> Audit-Tabellen.

## Entscheidungen des Nutzers

1. Den Text mit den Korrekturen F-1 bis F-5 auf `main` übernehmen? Empfehlung: ja. Gebaut wird damit noch nichts.
2. Mit der Freigabe zu 1 gilt auch: Eine Kennung ohne Mandantensatz ist `MANIPULATION`, und das Prüfkommando endet mit
   Exit 1. Empfehlung: so lassen; ein regulärer Weg dorthin ist nicht gefunden.

## Negativbefunde

- Kein Widerspruch zu [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md):
  Der Port bleibt der des Aufbewahrungsverfahrens und der Prüfung, der Befund blockiert die Initialisierung nicht.
- Decken-Regel eingehalten: Der Patch nennt in der Spezifikation weder ADR noch Slice.
- Der neue Code steht in der abschließenden Liste in SPEC-222 Nr. 4 e). SPEC-121 führt keine Befundcodes.
- Ein Befund je Kennung ist ohne Obergrenze; das gilt für die übrigen Befunde ebenso.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen:** „Zusage ohne trennenden Fall“ zweimal (F-1, F-2). Die Klasse verlangt vollständige Abdeckung: je
Quelle (Ereignis, Prüfpunkt, Kopf) ein Fall, in dem allein sie besteht. Ereignis allein deckt F-1, Prüfpunkt allein F-2,
Kopf allein der zweite Aufruf in `PERS-CT-16`.

## Verdikt

**Übernahmefähig mit Korrekturen.** Nichts blockiert: kein Widerspruch zu Lastenheft oder ADR, kein Verstoß gegen die
Decken-Regel, keine Zusage ohne Prüfform.

**Übergabe:** an den Verfasser des Entwurfs mit dem Wortlaut oben; danach Vorlage beim Nutzer.

## Nachschau

**Gegenstand:** Fassung 3, `audit-ohne-mandantensatz-3.md` und `.patch`, auf `main` `335223a9e`. Der Patch passt
unverändert, d-check meldet danach 0 Befunde. Code gelesen, keine Tests gefahren.

1. **F-1 bis F-5:** Alle fünf sind richtig eingebaut, auch die neuen Zellen und Anm. 1 zu `THR-003`. Der Hinweis zur
   ICU-Sortierung schließt die Lücke, die F-2 offen ließ.
2. **Neuer Satz in SPEC-222 Nr. 4 g):** Er stimmt. „Allein bei der Prüfung der Installation“ ist richtig, denn
   `verifyChain` liest nur den Satz des genannten Mandanten. Er passt zu Nr. 4 i) (1) und zu SPEC-482 Nr. 5. Leere
   `findings` heißt auch: Befunde der Installationskette stehen dann nicht im Ergebnis. Der Betreiber sieht statt ihrer
   `NOT_EXECUTED`, nie `OK`.
3. **Was der Betreiber sieht:** Der Text gilt für den Aufruf des Ports, liest sich aber wie eine Zusage für jeden Weg
   (N-1).

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Prüfkommando und Restore lesen die Liste der Mandantensätze vor der Prüfung und scheitern dort. Das Prüfkommando gibt nur `{"result":"NOT_EXECUTED","scope":"run"}` aus und endet mit 2, ohne Ergebnis je Kette. Beim Restore scheitert die Initialisierung, statt `NOT_EXECUTED` zu berichten. Der Text nennt beides nicht | SPEC-222 Nr. 4 i) (1), SPEC-482 Nr. 5 | `AuditChainVerification.kt`, `RestoreInitialization.kt` | ja — Lesen | Zusage breiter als der Weg |
| N-2 | LOW | Die Zelle „Mandantensätze nicht lesbar“ trennt über das Prüfkommando nicht: Exit 2 entsteht schon beim Lesen der Liste, beide Mutationen blieben grün | Zellen der Fassung 3 | `audit-ohne-mandantensatz-3.md` · Zellen | ja — Lesen | Zusage ohne trennenden Fall |

**Wortlaut N-1**, SPEC-222 Nr. 4 i) (1), am Ende anfügen:

> Das gilt für den Aufruf von `verifyInstallationChain`. Das Gate und die Initialisierung mit `RestoreNotice` lesen die
> Mandantensätze schon vor der ersten Prüfung: An einem solchen Satz endet das Gate mit Exit 2 ohne Ergebnis je Kette,
> und die Initialisierung scheitert.

**Wortlaut N-2**, Zelle „Mandantensätze nicht lesbar; ein Satz mit einer Kennung ohne zulässige Form“, Erwartung:

> Direkter Aufruf von `verifyInstallationChain`: `NOT_EXECUTED`, leere `findings`. Daneben Prüfkommando: Exit 2. Der
> gespeicherte Text steht in keiner Meldung.

**Verdikt der Nachschau:** übernahmefähig mit N-1 und N-2, nichts blockiert. Eine weitere Nachschau ist nicht nötig.
