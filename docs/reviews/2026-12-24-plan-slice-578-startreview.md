# Review-Report: Startreview Plan slice-578 — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Spezifikation, Entscheidungen und gebauten Stand, vor dem Start.

**Gegenstand:** `slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen` auf `main` am Stand `a11112e73`,
dazu der noch nicht committete Nachzug des Planners zu R-16, R-26 und P-7 im Arbeitsbaum. Code am selben Stand,
Spec-Text auf `plan-start` am Stand `4bd6bad5d`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- `SPEC-222` Nr. 2 bis Nr. 5, `SPEC-357` Nr. 2 a) und Nr. 3, `SPEC-366` Nr. 8, `SPEC-428` Nr. 1 und Nr. 3 bis Nr. 6,
  `SPEC-458`, `SPEC-482`, `SPEC-542` Anm. 10 Nr. 1, `SPEC-085` (`E2E-025`, `E2E-028`)
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) und die
  vorgeschlagene ADR zum Restore mit dem Audit-Ereignis; Spec-Review vom 2026-12-24 samt Nachschau
- Hauptcode: Paket `audit/chain` und `AdoptOperatorBindings` in `blf-security`, die Kettenspeicher in
  `blf-persistence-postgresql`, `Basiskomposition`, `IdentityArchiveStartup`, `AuditOperatorKeyFile`
- `.a-check.yml`, `tools/repo/process-proof/`, die Zweige von slice-604, 696 und 714

**Vorgehen:** Jede Zelle gegen Text und Code gelesen: Ist der Aufbau am genannten Träger herstellbar, und wird er unter
der Mutation rot? Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `applyRestore` der Betreiberbindung wirkt bei jedem Start mit der Angabe, nicht einmal je `restoreId`. Startet eine zweite Instanz oder startet der Betreiber zum Nachholen der Signatur neu, löscht das die Bindungen, die seit dem ersten Start übergeben wurden. Die Ziele der laufenden Instanz sind dann bis zur nächsten Übergabe gesperrt. R-26 (Nachzug) verlangt dieses Verhalten sogar: „auch beim dritten Start … die der übrigen Mandanten setzt es zurück“ | `SPEC-428` Nr. 6, „je `restoreId` einmal“ | §3 R-11, R-26; `AdoptOperatorBindings.applyRestore` | ja, Zelle | Zelle gegen den Spec-Text |
| F-2 | MEDIUM | Der Plan legt R-4, R-5, R-15, R-17, R-27 und R-28 in die Integrationseinheit des Persistenzadapters. Sie binden den Core (`blf-security`) und den Adapter an PostgreSQL und sind damit E2E. Der neue Text zu `PRV-CT-104` sagt für denselben Aufbau genau das | `SPEC-542` Anm. 10 Nr. 1 b) und c) | §2, §3 Dateitabelle und Spalte „Stufe“ | ja, Lesen | Falsche Teststufe |
| F-3 | MEDIUM | Der Lauf „ohne `INSTALLATION_ID`“ aus R-17 ist mit den heutigen Ports nicht herstellbar. Der Kettenspeicher wirft ohne Kennung bei jedem Zugriff auf die Installation `INSTALLATION_CONFIGURATION_INVALID`, auch wenn keine Kette besteht. Der Start könnte „keine Kette“ und „Kette ohne Kennung“ nicht unterscheiden. Die nötige Änderung am Adapter fehlt in §3 | `SPEC-222` Nr. 5 (a) | §3 R-17; `postgresAuditChain` | ja, Code | Zelle ohne Gegenstand |
| F-4 | MEDIUM | Woran die Betreiberbindung einen nach dem Restore angelegten Mandanten erkennt, sagt der Plan nicht. Naheliegend ist `since` des Mandantensatzes; das ist der Zeitpunkt des letzten Zustandswechsels. Ein wiederhergestellter Mandant, der nach `restoredAt` gesperrt oder freigegeben wurde, behielte so seine alten Bindungen aus der Sicherung, und R-26 bliebe grün | `SPEC-222` Nr. 5 (a), `SPEC-357` Nr. 3 | §3 Dateitabelle, R-26 | ja, Mutation | Regel ohne Träger |
| F-5 | MEDIUM | Kein Fall hat einen beschädigten Prüfpunkt oder ein beschädigtes Ereignis. Nach einem Restore ist das der wahrscheinliche Schaden. Liest der Bau mit `checkpoints` und `records`, werfen sie `UNAVAILABLE`, und das System startet mit der Angabe nie, statt zu starten und den Befund zu melden | `SPEC-222` Nr. 4 e) und Nr. 5 (b), `SPEC-482` Nr. 5 | §3 R-16 | ja, Mutation | Satz ohne Zelle |
| F-6 | LOW | Für R-8, R-9, R-20 und R-22 nennt §3 keinen Träger. Die `Basiskomposition` entsteht in Unit-Fällen allein an der JDBC-Probe aus `KompositionsStartTest`; Einträge der Ablage und einen Bestand führt sie dort nicht. Steht die Reihenfolge im `init` der `Basiskomposition`, bleiben die Mutationen zu R-8, R-9 und R-20 in `make test` grün | `SPEC-428` Nr. 3 c), d), f) | §3 R-8, R-9, R-20, R-22 | ja, Mutation | Orakel am falschen Träger |
| F-7 | LOW | R-12 kann „doppelt erfasst“ nicht finden: Bei angehaltener Ablage endet der erste Versuch in c), vor jedem `AUDIT_RESTORE` | `SPEC-428` Nr. 3 c) | §3 R-12 | ja, Mutation | Orakel am falschen Träger |
| F-8 | LOW | Dateien fehlen in §3: `tools/repo/process-proof/soll.tsv`, die Betreiberbindung an PostgreSQL und die Quellen zu F-3 | — | §3 Dateitabelle | ja, Lesen | Plan hinter dem Code |
| F-9 | LOW | Führt ein wiederhergestellter Mandant noch kein Ereignis, wird `AUDIT_RESTORE` sein erstes. Es schließt an die Wurzel an und liegt nach `restoredAt`. Beim nächsten Start gilt er als „nach dem Restore angelegt“, und sein Prüfpunkt wird nie nachgeholt. Die Ausnahme in R-26 deckt allein die Installation. Betroffen sind Mandanten, die ohne Audit angelegt wurden, wie in `BlfModelComposition` | `SPEC-222` Nr. 5 (a) und (g) | §3 R-26 | ja, Zelle | Kombination zweier Bedingungen offen |
| F-10 | LOW | R-6 nennt den Ausgang des Starts nicht. Ereignis und Prüfpunkt entstehen in einer Transaktion; die Ausnahme nimmt also auch `AUDIT_RESTORE` zurück | `SPEC-222` Nr. 2 c) und Nr. 5 (d) | §3 R-6 | ja, Zelle | Ausgang nicht genannt |

F-1 bis F-5 gehören vor dem Start in den Plan, F-6 bis F-10 gehen im selben Nachzug mit. Alle ändern allein den Plan.
F-9 bekommt außerdem einen Halbsatz in der Spezifikation; das hält den Start nicht auf.

## Korrekturen

**F-1, R-11 und R-26.** R-11, zusätzlicher Lauf:

> Teilnehmer hat gewirkt, danach übergibt der Betreiber seine Bindungen; Start einer zweiten Instanz mit derselben
> Angabe: Stand, Belegungen und Zugang der ersten Instanz bleiben. Eine andere `restoreId` setzt erneut zurück.
> Mutation: Teilnehmer setzt bei jedem Start zurück (Stand auf `main`).

R-26, statt „auch beim dritten Start lässt … die der übrigen Mandanten setzt es zurück“:

> der erste Start setzt Stand und Belegungen jedes wiederhergestellten Mandanten zurück; kein Start ändert die von C

§3, Zeile zu `AdoptOperatorBindings`, Zusatz:

> Je Mandant hält eine Zeile fest, dass die `restoreId` gewirkt hat, geschrieben in der Transaktion des Zurücksetzens.
> `AUDIT_RESTORE` allein belegt das nicht, weil der Start zwischen Ereignis und Teilnehmer abbrechen kann (R-11).

Dafür genügt nach dem Code eine weitere Zeile in `blf_operator_binding_state` mit eigenem `state_key`; das Schema
bleibt.

**F-2.** Spalte „Stufe“ von R-4, R-5, R-15, R-17, R-27 und R-28: „E2E“ statt „Integration“. Dateitabelle: Die Fälle
liegen unter `referenzanwendung/src/durchstich/` und laufen in `make e2e-embedded`. §2, erster Liefer-Punkt: „… in
`make e2e-embedded`“ statt „in `make integration-test`“. Sie brauchen dort keine `Basiskomposition`: ein Testaufbau aus
Erfassung und Kettenspeicher genügt, wie in `AuditVerifierPostgresFixture`. In der Integrationseinheit bleibt allein
der Adapterfall aus F-3.

**F-3.** Neue Zeile in §3:

> `blf/adapters/driven/blf-persistence-postgresql/src/main/` · update · `readHead` für die Installation liest ohne
> Kennung, ob ein Kettenkopf besteht; jeder andere Zugriff bleibt ohne Kennung `INSTALLATION_CONFIGURATION_INVALID`.
> Der Speicher im Testkit zieht mit.

R-17, dritter Aufbau: Träger ist die Erfassung mit fehlender Kennung, nicht die `Basiskomposition`; deren Kennung hat
eine Voreinstellung. Dazu ein Integrationsfall am Adapter: `readHead` ohne Kennung mit und ohne Kopf.

**F-4.** §3, Zeile zu `AdoptOperatorBindings`, Zusatz:

> Ob ein Mandant nach dem Restore angelegt ist, entscheidet allein die Regel aus `SPEC-222` Nr. 5 (a) an der Kette, an
> einer Stelle im Paket `audit/chain`; die Bindung erhält sie als Funktion. `since` des Mandantensatzes genügt nicht.

`.a-check.yml` lässt `AuditChainStore` außerhalb dieses Pakets ohnehin nicht zu. `resetClaims` liest bis zur leeren
Seite; mit Belegungen, die bleiben, endet diese Schleife nie und braucht einen Cursor. R-26, zusätzlicher Lauf:

> Wiederhergestellter Mandant, nach `restoredAt` gesperrt und wieder freigegeben: Er wird erfasst und zurückgesetzt.
> Mutation: Entscheidung nach `since`.

**F-5, neue Zelle R-29** (Unit):

> Je ein Lauf: jüngster Prüfpunkt beschädigt; Ereignis zum Kettenkopf beschädigt; ein früheres Ereignis beschädigt.
> Erwartung: Der Start gelingt, `AUDIT_RESTORE` und Prüfpunkt entstehen. r ist die `sequence` des beschädigten
> Prüfpunkts, `anchorHash` der des jüngsten lesbaren, sonst die Kettenwurzel; `from` ist bei beschädigtem Kopf
> `1970-01-01T00:00:00Z`. Die Prüfung meldet den Schaden. Mutation: Lesen mit `checkpoints` bzw. `records`.

Der Anker bei beschädigtem Prüfpunkt steht so nicht in der Spezifikation; der Verfasser ergänzt den Satz in `SPEC-222`
Nr. 5 (d). Jeder Anker ergibt dort höchstens einen weiteren Befund, deshalb hält das den Start nicht auf.

**F-6.** §3, Zeile zu `IdentityArchiveStartup`:

> Führt die vier Schritte und die Prüfung in einer Methode aus; die `Basiskomposition` übergibt allein die Bausteine und
> ruft sie einmal. R-8, R-9 und R-20 laufen an dieser Methode, R-22 in `KompositionsStartTest`: kein
> Verbindungsaufbau, kein Eintrag im Modulverzeichnis.

Dass die `Basiskomposition` sie ruft und die Angabe weiterreicht, belegt R-12. `ManifestWiringTest` hält schon heute,
dass allein `IdentityArchiveStartup` und `BlfModelComposition` Module zum Start eintragen; das bleibt so.

**F-7.** R-12: ein dritter Start mit derselben Angabe nach dem gelungenen zweiten; je Kette bleibt es bei einem
`AUDIT_RESTORE`. Die Mutation „doppelt erfasst“ wird erst dort rot.

**F-8.** Neue Zeilen in §3:

- `tools/repo/process-proof/soll.tsv` · update · Der Konstruktor der `Basiskomposition` steht dort mit Signatur und
  Prüfwert; Angabe und `AuditKeyProvider` ändern beides.
- `referenzanwendung/src/durchstich/` · `OperatorBindingPostgresTest` ruft `applyRestore` und den Konstruktor von
  `AdoptOperatorBindings`; er zieht mit F-1 und F-4 nach.
- Bei umbenannten oder umziehenden Testfällen eine Tabelle „Fall → Ziel“ (`SPEC-544`).

**F-9.** R-26, zusätzlicher Lauf: wiederhergestellter Mandant ohne Ereignis, erster Start ohne Schlüssel, zweiter Start
mit Schlüssel: Der Prüfpunkt wird nachgeholt. `SPEC-222` Nr. 5 (a), Zusatz nach „nach `restoredAt`“: „und es ist kein
`AUDIT_RESTORE`“.

**F-10.** R-6, Erwartung, Zusatz: „auch kein `AUDIT_RESTORE`; der Start scheitert“.

## Antworten

1. **§3 gegen den Code:** Der Weg stimmt. `IdentityArchiveStartup.initialize` wendet heute die Ablage an und trägt erst
   danach die Module ein. Der Prüfer nimmt bei n = r + 1 jedes `toSequence` unter n hin. `AuditRecovery` hat keine
   Umsetzung, und `restoredAt` fehlt am Vertrag. Offen sind F-3, F-4 und F-8.
2. **Zellen:** Mit R-29 und den Zusätzen vollständig. Der Nachzug zu R-16 und zu P-7 in slice-514 stimmt mit dem Text
   überein; der zu R-26 ist nach F-1 zu ändern.
3. **Umfang: ein Slice, die Naht jetzt nicht ziehen.** Erfassen und Nachholen teilen Transaktion, Sperre, Rechnung der
   Lücke und Testaufbau. Getrennt läge auf `main` ein Start, dessen fehlender Prüfpunkt auf keinem Weg entsteht, und
   E2E-Läufe, Review und Verifikation fielen doppelt an. Die Zellen zum Nachholen sind vier von 29. Empfohlene
   Baufolge: Prüfer (R-23), Erfassung, Startweg mit Teilnehmer, zuletzt das Nachholen. So bleibt die Naht aus §4 bis zum
   Schluss ohne Umbau möglich. Reißt der Umfang doch, ist sie die richtige.
4. **slice-714:** verträglich, liegt nach §4 vorher in `done/`. Gemeinsam sind Matrix und `stempel/`.
5. **slice-696:** verträglich. Beide ändern `blf-engine` und `blf-testing`, aber keine gemeinsame Datei nach den Plänen;
   gemeinsam sind Matrix und `stempel/`. Beide lösen die E2E-Läufe aus: Wer als Zweiter nach `main` geht, fährt sie nach
   dem letzten Merge erneut. Günstig ist slice-696 zuerst.
6. **slice-604:** verträglich, keine gemeinsame Datei außer `harness/README.md` und `stempel/`. Nach seinem Merge gilt
   ein ausgeschriebener Name in Kotlin wie ein Import; slice-578 importiert deshalb und merged `main` vor seinem
   Gate-Lauf.
7. **`AuditKeyProvider`:** Heute legt ihn niemand an. Im Hauptcode gibt es allein `AuditOperatorKeyFile`; es führt nur
   öffentliche Schlüssel, und `sign` wirft. Der Plan nennt die Annahme, aber nicht den Anleger. Vorschlag für §3, Zeile
   zur `Basiskomposition`:

   > Nimmt `auditKeys: AuditKeyProvider?` ohne Voreinstellung eines Schlüssels an und reicht ihn an Erfassung und
   > Prüfung. Anlegen tut ihn der Aufrufer, also der Betreiber der Anwendung; in den Tests `MemoryAuditKeys` mit im Lauf
   > erzeugten Schlüsseln. `AuditOperatorKeyFile` ist dafür ungeeignet: Es signiert nicht, und jeder Start gälte als
   > Signaturausfall. Das nennt auch `docs/referenzanwendung/`.

8. **Startbedingungen (§4):** noch nicht erfüllt. Der Spec-Text und die ADR zum Restore liegen auf
   `plan-start`, die Annahme steht aus, und slice-714 liegt in `in-progress/`. Die Freigabe des Baus ist hier nicht
   geprüft.

## Negativbefunde

- Rechnung der Lücke (R-1, R-2, R-16, R-25): geprüft gegen `AuditCheckpointChecks`; mit R-23 ergibt jeder dieser
  Prüfpunkte `RESTORE_GAP`.
- Nachholen (R-5, R-15): Der Vergleich von `fromSequence` trägt auch „schon nachgeholt“, denn mit dem neuen Prüfpunkt
  wechselt r.
- Gleichzeitige Starts (R-4, R-28): Die Sperre des Kettenkopfs genügt, wenn nach ihr gelesen wird; `UnitOfWork` arbeitet
  mit `READ COMMITTED`.
- Schema von Audit und Prüfpunkt: trägt `gap`, `restoreId` und `headAuditId` schon; keine Änderung nötig.
- `R-3`, `R-7`, `R-10`, `R-13`, `R-14`, `R-18`, `R-19`, `R-21` und `R-24`: herstellbar, Mutation wird rot.
- Bedrohungen, Suppressionen, Gate-Schwellen: durch den Plan nicht berührt.

## Verdikt

**Startreif: nein, solange F-1 bis F-5 nicht im Plan stehen und die Startbedingungen aus §4 offen sind; danach ja.**
Kein HIGH, keine Frage an den Architect, kein anderer Schnitt. Eine weitere Nachschau ist nicht nötig, wenn der Wortlaut
übernommen wird.

**Läufe:** keine Tests und keine Mutationen; allein `make docs-check-host` für diesen Bericht.

**Übergabe:** an den Planner, Nachzug im Plan slice-578; zwei Sätze in `SPEC-222` Nr. 5 (a) und (d) an den Verfasser.
