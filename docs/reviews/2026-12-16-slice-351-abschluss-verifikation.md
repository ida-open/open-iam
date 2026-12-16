# Verifikation zu Slice 351 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-351`, veröffentlichte Anspruchsbasis `9ddacb7e6`, technischer
Prüfstand `01c793943b673b883ba9579c80daa68f6a64975e`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 351 §1–3 und §5–7, Welle 011 §5. `SPEC-101`, `SPEC-298`, `SPEC-346`, `SPEC-348`,
  `SPEC-349`, `SPEC-411`, `SPEC-418` bis `SPEC-420`, `SPEC-428`, `SPEC-441`, `SPEC-482`,
  `SPEC-538`, `SPEC-539` und `SPEC-542` Anm. 10.
- Objektport, Audit, Identität und Mandanten.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Aufbau der Referenzanwendung, Unit-Messung, Tags, Integration und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- Unabhängiger Code-Review auf `01c793943`, `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee. Die Verifikation liest feste
  Git-Objekte, Test-XML und beobachtete Laufquittungen im Slice-Worktree.

## Abgleich mit der Definition of Done

- **Basiswurzel.** Die regulären Tests beobachten Fehlercode und betroffene Bindung vor der ersten
  Hauptverbindung. Sie tragen die Basis ohne registrierte Identität, die einzeln fehlende
  Suchschlüsselbindung, das vollständige Profil mit Rollenbestand, den fehlenden Guard und den
  bedingten Brokeranschluss. Ein Supplier-Abbruch am positiven Grenzwert belegt das Ende der lokalen
  Vorprüfung. Der Produktlauf `PrincipalIdentityDurchstichTest` isoliert beide fehlenden Archivrollen.
- **Identitätssicht.** Die Tests beobachten Principal, Kontext, Aufrufzeit und Urheber in der gebundenen
  Transaktion. Fehlende Zuordnung bleibt leer. Abweichung und fehlendes Ziel ergeben einen fachlichen
  Audit-Entwurf mit genau den beobachteten Feldern, der technische Suchschlüsselausfall bleibt ohne
  diesen Entwurf. Die reguläre Objektportprobe beobachtet Kontext, Identität, Objektzugriff und
  Berechtigungsschritt in genau dieser Folge sowie dieselbe Transaktion und die aufgelöste
  Identität am Schritt. `PrincipalResolutionTest` trägt die Auswahl und Vorrangregeln des echten
  Resolvers. `PrincipalIdentityDurchstichTest` trägt die Produktverdrahtung und das gespeicherte Audit.
- **Archivvorprüfung.** Die Fälle unterscheiden gemeinsam und getrennt gebundene Archivrollen,
  Verbindungs- und Konfigurationsfehler, leeren Archivstand, Löschung und alle Vermerkkategorien.
  Die Verbindungsabweisung stoppt vor dem Mandantenlesestand. Die Unit-Probe hält die
  Freigabegrenze bei gefundenen Einträgen. Der Produktlauf belegt Ausfall und Archivabfrage
  in PostgreSQL. `slice-315` trägt die Wiederanwendung vor `READY`; `slice-316` trägt Abschaltung
  und Wiederanbindung, `slice-460` die IAM-Quellenvermerke beim Restore.
- **Audit-Lesesicht.** Die Unit-Probe beobachtet das Register in der Installationssicht und
  dieselbe Transaktion für Kopf, Prüfpunkte und Ereignisse je Kette. Gültige Mandanten- und
  Installationsereignisse tragen die geprüften Audit-Grenzen. Neben zugelassenen Mandantenzuständen
  werden `TENANT_UNKNOWN`, `NOT_INITIALIZED` und `NOT_EXECUTED` beobachtet. Der öffentliche
  Konstruktor bindet weiter `PostgresUnitOfWork.readOnlySnapshot`. `AuditPruefLesebildIntegrationTest`
  trägt schreibfreie PostgreSQL-Sicht und Adapterisolation. `AuditVerifierDurchstichTest` hält die
  Produktkomposition und die Betreiberfälle. Betreiber-Ausgabe und Upgrade gehören zu `slice-353`.
- **Fehlerform der Initialisierung.** Die Tests zu Intervall und Gruppe belegen gültige und
  ungültige Grenzen sowie `EVENT_CONFIGURATION_INVALID` vor der Hauptverbindung. Im Bestand
  fehlt dort der strukturierte `InitializationFailed.parameter`. `SPEC-428` Nr. 1, 3 a) und 4
  legt Prüfung, Parameter und Rückkehr nach `CREATED` in den ausdrücklichen Aufruf. §3 benennt
  dafür die FrameworkLifecycle-Triggerstelle in Welle 004. §7 übernimmt diesen offenen Träger.
- **Umfang.** Der technische Nettodiff umfasst 18 Dateien (+1.147/−74). `git diff --check` meldet
  keine Befunde. Die Quellenänderungen bleiben in den geplanten internen Kompositionsnähten.
  Die drei unveränderten Integrations- und beiden DDL-Einheiten behalten die bisherigen Eingänge.
  Die Sensorbeschreibungen nennen die neuen Unit-Bindungen. Der Slice führt keine Klassenausnahme ein.

## Messung und Laufbelege

- Der fachliche Prüfstand `2cd13617a` endete am 16. Dezember um 08:38:11 MEZ im Lauf
  `final-vorbereitung/ausgang.log` mit Exit 0. Die XML-Suiten belegen je JDK 21 und 25
  43 bestandene Fälle (27 Basis, sechs Identität, fünf Archiv, fünf Audit). Fehler, Fehlschläge und
  Auslassungen zählen jeweils null. `ec8663aed` übernimmt nur Plan und Stempel aus dem Lauf.
  `01c793943` bricht ausschließlich zwei Zeilen im Plan neu um.
- `make coverage-check` misst 301 von 1.186 Zeilen (25,3 %) und 150 von 749 Zweigen (20,0 %).
  Die Sperrklinke ergibt 25 %, zuvor 15 %. Die Zeile in `tools/repo/coverage/untergrenzen.txt`,
  `SPEC-539` und der Historieneintrag stimmen überein. Das Modulziel bleibt 80 %. Die technische
  Matrix meldet 2.288 Fälle mit Kennung, 507 Festlegungen ohne Nachweis und 0 Formbefunde; alle drei
  Integrationseinheiten zeigen `Einheit PASS`.
- Das Vollgate auf `ec8663aed` meldete einen zu langen Doku-Absatz und wurde nach den Unit-Läufen
  um 08:40:56 mit Exit 143 beendet. Der Umbruch auf `01c793943` wurde separat mit 2.755 Dateien ohne
  Doku-Befund geprüft.
- Das Vollgate auf `01c793943` endete von 08:41:54 bis 08:47:05 MEZ mit Exit 0. Das Protokoll
  `implementer-gates-final/ausgang.log` belegt 2.755 Doku-Dateien ohne Befund, 558 bestandene
  Vertragsfälle, 22 bestandene Modulprüfungen, gültige Stempel und bestandene Sensor-Selbsttests.
  Die Umzugsbilanz meldet 2.664 Methoden am Ausgang, 2.688 am Ziel, null Umzüge und null Befunde.
  Der unabhängig nachgerechnete Inhalts-Hash `4da5f9d020e393dbad6d6018b1225543d97326c8f47b958c7125e0d5612a347f`
  stimmt mit dem Gate-Stempel des sauberen Arbeitsbaums überein.

## Verdikt

Die fachlichen Zusagen, die Nachweisregel und die technischen Laufbelege sind verifiziert.
Die Planner-Closure übernimmt den FrameworkLifecycle-Träger, alle Risikoausgänge und den Register-/Lerneintrag.

Der Diff unter `referenzanwendung/` löst die beiden bestehenden E2E-Targets aus. Nach dem letzten
Main-Abgleich führt der Planner `make e2e-embedded` und anschließend `make keycloak-e2e-embedded` auf dem
festen Lieferstand aus. §7 verankert je Target den echten Commit und Exit 0. Vor Veröffentlichung
ist zusätzlich das Vollgate auf dem tatsächlichen sauberen Lifecycle-Liefercommit nachzuweisen.
