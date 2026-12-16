# Verifikation zu Slice 340 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-340`, veröffentlichte Anspruchsbasis `ce27940fc3c19da58d11af2a89c8693ec94d4cac`,
technischer Prüfstand `a868fa845693a91bc6b019adb7dafabd35f85e6f`.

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

- Slice 340 §1–3, §5–7 und Welle 011 §5 zur gezielten Nachweiswahl. `SPEC-411`, `SPEC-441`, `SPEC-539`
  und `SPEC-542` Anm. 10.
- Audit, Privilegientrennung, Pseudonymisierung und Mandantengrenze.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Stempel, Sperrklinke, Testgrenzen, Markierungen und Integrationsanzeige.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- Unabhängiger Code-Review auf `a868fa845`, `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee. Die Verifikation liest feste Git-Objekte,
  Test-XML und beobachtete Laufquittungen im Slice-Worktree.

## Abgleich mit der Definition of Done

- **Audit-Schreiben.** Der Unit-Mitschnitt verfolgt Kopfwahl, `seal`, Ereignisauftrag und Kopffortschreibung
  im gebundenen Bereich. Die sieben Bestandsproben sind in §3 fallgenau erhalten oder neu zugeordnet.
  `AuditSchreibpfadIntegrationTest` trägt die physische Sperre, den gemeinsamen Rücklauf von Kopf und
  Ereignis beim Rollback und die gespeicherten Werte. `PERS-CT-18` beobachtet die tatsächliche Bereichsgrenze.
- **Audit-Lesen.** Die Proben unterscheiden Cursorstatus und Seite, Prüfpunkt samt Folge sowie anwendbares
  und unpassendes Präfix. Eine tatsächlich beschädigt gelesene Zeile liefert `Damaged` mit Kennung oder Folge.
  Der reguläre Feldzugriffsfehler nach gelesener Identität reicht dieselbe `SQLException` weiter.
  `AuditPruefLesebildIntegrationTest` beobachtet konsistentes Lesebild und Datenhaltungsfehler in PostgreSQL.
  `PERS-CT-16` und `AuditLesepfadIntegrationTest` belegen Präfixwirkung, Wiederholung und Kopfbindung.
- **Versionsherkunft.** Die Fälle unterscheiden die Lücke, eine Version ohne Nachweis und eine mit Nachweis.
  Sie belegen inklusive Lesebegrenzung, die vollständige Zuordnung der gespeicherten Daten und die
  einmalige Ergänzung in der eigenen Transaktion. `ObjectVersionProvenanceIntegrationTest` beobachtet
  gespeicherte Zuordnung, den Rollback und die unveränderten geschützten Werte.
- **Tresor.** Die Unit-Fälle beobachten gebundenen Kontext, Bytewerte, Suchschlüssel und Zahlengrenzen
  sowie Fund, Fehlen, Freigabe und Neusiegelung. Eine doppelte Zuordnung liefert `UNIQUENESS_VIOLATED`.
  `PostgresPseudonymVaultIntegrationTest` beobachtet Rollen, den getrennten Mandantenbestand und Kollisionen.
  `VLT-CT-01` bis `VLT-CT-06` tragen die tatsächliche Referenzwirkung, Zähler und Schlüsselwechsel,
  beschränkte Tilgung und Rückrollen.
- **Nachweisgrenzen.** §3 ordnet jeder geprüften Fehlerklasse einen konkreten regulären Fall, Ausgang und
  Prüfstand zu. Die KDoc-Kennungen decken den beobachteten Vertragsanteil. Die Codec-Sonderformen und
  der abweichende Entwurf aus `seal` haben eine beschriebene technische Grenze. Die beiden Doku-Auflagen
  stehen unten. Die Produktivänderungen bleiben in den internen Testnähten. Der Diff enthält keinen
  Auslöser nach `SPEC-542` Anm. 10 Nr. 7 und keine DDL-Änderung.

## Messung und Scope

`make coverage-check` misst 65,9 % Zeilen (2.130/3.230) und 65,4 % Zweige (1.302/1.990)
im vollständigen Persistenznenner. Die Sperrklinke hebt Persistenz von 60 auf 65 %. `SPEC-539`,
die Historienzeile und `tools/repo/coverage/untergrenzen.txt` stimmen überein. Das Archiv misst
80,8 % (300/371) bei 80 % Untergrenze. Der Slice führt keine Klassenausnahme ein. Die zugehörige
Folgepflicht aus Welle 011 bleibt an den ersten tatsächlichen Persistenz-Ausschluss gebunden.

Der Nettodiff umfasst 25 Dateien (+1.579/−435). `git diff --check` meldet keine Befunde.
`make umzugsbilanz` meldet 2.638 Methoden im Ausgang, 2.664 am Ziel, drei Umzüge und null Befunde.
Die Sensorbeschreibungen zu `make test` und `make integration-test` nennen die neuen Prüfbindungen.

## Laufbelege

- Die XML-Dateien vom Prüfstand `9fb4ed104` belegen je 33 bestandene Unit-Fälle auf JDK 21 und 25.
  Fünf Suiten verteilen sich auf Audit-Schreiben (9), Audit-Lesen (9), Herkunftsadapter (4),
  Herkunfts-Codec (3) und Tresor (8). Fehler, Fehlschläge und Auslassungen zählen jeweils null.
  `make contract-test` meldete 558 PASS. Seit diesem Prüfstand änderten sich Plan, Matrix und Stempel.
- `make integration-test` endete am 16. Dezember um 07:49:42 MEZ auf `9fb4ed104` mit Exit 0.
  Die frische Persistenz-Einheit belegt 143 bestandene PostgreSQL-Fälle in 30 Suiten ohne Auslassungen.
  Ihr Eingang ist `10e270be271493fce0d8de96d10b25594246c8abdc24fda7a8faa9b61d09f292`.
  Archiv, Keycloak und beide DDL-Einheiten meldeten gültige übernommene PASS. Alle fünf dokumentierten
  Eingänge stimmen mit den Stempeln in `a868fa845` überein.
- Die erzeugte Matrix enthält 2.264 Fälle mit Kennung und 508 Festlegungen ohne Nachweis bei 0 Formbefunden.
  Alle drei Integrationseinheiten zeigen `Einheit PASS`. Die Fachläufe stehen unter `architektur-nachzug/`
  im Laufverzeichnis `.harness/state/runs/slice-340/`.
- Das Implementer-Vollgate startete auf `a868fa845` am 16. Dezember um 07:55:49 MEZ und endete um
  08:01:24 mit Exit 0. Das Protokoll `implementer-gates-final/ausgang.log` belegt 2.751 geprüfte
  Doku-Dateien ohne Befund, 22 bestandene Modulprüfungen, gültige Stempel und bestandene Sensor-Selbsttests.
  Das Gate versiegelte den Arbeitsbaum mit `bc7bec7e279eb4573ca5aaac2c8ed13dd1c05e2a950e0b96840061594f2bfb1c`.
- Die einzige Arbeitsbaumabweichung beim Gate war die erneuerte Messung
  `stempel/test-blf-testing-jdk21.abdeckung`. Der zugehörige PASS-Stempel ist bytegleich geblieben.
  Nach der §18-Rücknahme des Messunterschieds um 08:02:07 war der Arbeitsbaum zu `a868fa845` sauber.
  Sein Inhalts-Hash lautet `a511122a5c93a2ecf6209a7564b1631f63f67b04af5abe7b89d4acfff408828a`.
  Beide Zustände und den Stempel hält `implementer-gate-nachweis.txt` fest.

## Befunde und Verdikt

Die fachlichen Zusagen, die Nachweisregel und die technischen Laufbelege sind verifiziert. Der Code-Review
und die Verifikation sehen zwei dokumentarische Auflagen für den Abschluss:

1. §3 benennt für das unpassende Präfix den Aufruferfehler ohne Code oder Teilwirkung (`SPEC-441` Nr. 7 d)).
   `IllegalArgumentException` ist die zusätzliche technische Adapterform des beobachteten Orakels.
2. §7 verweist für die offene Lesart zu `SPEC-441` Nr. 2 g) auf `slice-448` §1 Nr. 1 „Mandant des Entwurfs
   aus `seal`“. Die native Geltungsraumbindung bleibt durch `PERS-CT-18` belegt.

Nach diesen Präzisierungen bleiben die Closure-Notiz, der Register-/Risikoausgang und das Vollgate auf dem
tatsächlichen sauberen Lifecycle-Liefercommit als Freigabebedingungen. Der Gate-Hash des technischen
Arbeitsbaums belegt ausschließlich den beobachteten Lauf.
