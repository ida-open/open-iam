# Verifikation zu slice-299 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-299`, Quellstand `e82808811504f350aacdd579f98c60e302cea46b`.
Gemeinsamer Prüfstand `cac2e929a0341abc594132442302443643683f64` auf Hauptstand
`0da00c29ad3a897308d2c91094ea19ad97f3100a`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-299`.
- [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) und
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- SPEC-308 Nr. 1, SPEC-314 Nr. 1, SPEC-315 Nr. 1 und 6, SPEC-316, SPEC-340 Nr. 2–3,
  SPEC-382 Nr. 1 c), SPEC-386 Nr. 4 c), SPEC-388 Nr. 1 e)–f), SPEC-424 Nr. 4 und SPEC-446 Nr. 1–2.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- `AGENTS.md` §3.9 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`.
  Code-Erstprüfung und Nachschau `2026-12-09-slice-299-code-r2.md` bei geschlossenem F-1 bis F-3.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Wirksame und offene Rollen | Die Referenzkomposition liest die registrierte Rolle und die Zuweisungssätze im gleichen Mandantenlesestand. Die PostgreSQL-Orakel belegen den Beginn einschließlich und das Ende ausschließlich, eine Nanosekunde vor beiden Grenzen und die spätere Zuweisung. `unended` umfasst beginnende und unbefristete Zuweisungen. Beendete, unbekannte und fremde Zeilen tragen im Lesestand keine Rolle. |
| Geplante Relationen | PostgreSQL liefert die tatsächlichen vorgemerkten Tripel. Aktive und beendete Zeilen fallen heraus. Der Test prüft die gebundene Clock vor, an und nach dem Gültigkeitsende sowie ein fehlendes Ende, doppeltes Tripel und Ausschluss der bezeichneten Anfrage im Fixture-Profil. Der Zugriff auf einen leeren Bestand liefert eine leere Menge. Eine fehlende Antragsquelle im Governance-Profil liefert bereits beim Kompositionsbau `PORT_NOT_CONFIGURED`. Die vorübergehend unzugängliche Grant-Tabelle liefert einen tatsächlichen Persistenzfehler. |
| Rollenverantwortung | Die PostgreSQL-Lesesicht zählt beide Richtungen mit demselben Identität-Rolle-Paar einmal. Mehrere Owner-Principals bilden ein Paar. Die erneute Zuordnung führt lebende und ruhende Verantwortung getrennt. Gleich benannte Rollen und Identitäten in A und B, ein fehlender Suchschlüssel und ein nichtkanonisch kodierter Owner-Satz belegen die Grenzen. Der Owner-Satz wird vor der Principal-Suche als `POLICY_UNAVAILABLE` abgewiesen. |

Die drei bestehenden ISO-01-Kataloge laufen mit den Access-Lesern der Referenzkomposition in separaten
PostgreSQL-Datenbanken. Sie halten gleiche Kennungen in A/B auseinander, prüfen `ScopeViolation` und beobachten
die unveränderte Zahl der vorbereiteten und direkten JDBC-Statements bei einem Operationseinstieg mit fremdem
Scope. Der Fehlertext enthält keine geprüfte Kennung. Der Zähler sitzt am tatsächlichen JDBC-Anschluss
des Mandantenlesestands.

Die PostgreSQL-Daten umfassen Access- und Identity-Sätze. Offene Anträge in den ISO-01-Katalogen und in den
Vorschautests stammen aus der Fixture am Antragsvertrag. Im Referenzprofil ohne Governance bleibt dieser
Beitrag leer. Welle 005 trägt den produktiven Antragsleser, die vier Datensatzpfade `reviewer`, `beneficiary`,
`requestedRole` und `requestedTarget` sowie den ersten produktiven Schreiber des Gültigkeitsendes mit
atomarem Ereignisnachweis. Slice 073 bindet die ausgelieferte Policy im gesamten Referenzweg.

## Upgrade-Beleg

Die historische neutrale Testressource stimmt bytegleich mit der Access-Modulressource des Hauptstands
`df8e846fd` überein. Das gepinnte d-migrate erzeugt die Access-Differenz aus der historischen und aktuellen
Ressource. Der PostgreSQL-Test legt die Zuweisung vor der Installation an und vergleicht danach sämtliche
bisherigen gespeicherten Werte, darunter Version und Beginn. Das neue `valid_to` ist SQL-NULL und die
produktive Lesesicht erhält die unbefristete Zuweisung. Der neue Vormerkungsbestand ist leer.

## Laufbelege

- `make gates` liefert auf `cac2e929` Exit 0. Das Archiv enthält 12.414 ausgeführte Fälle in 104 Suiten
  ohne Fehler oder Auslassungen. Der Vertragsbericht zählt 556 bestandene Fälle, der SOLID-Bericht null
  Befunde und die Stempelprüfung besteht.
- Auf demselben Stand liefern `make durchstich` 312 bestandene Fälle in 59 Suiten, `make durchstich-keycloak`
  13 bestandene Fälle und `make durchstich-ganzer-weg` einen bestandenen Fall. Alle drei Läufe liefern Exit 0
  und ihre XML enthalten null Fehlschläge, Fehler und Auslassungen.
- Die acht Access-Fälle bestehen im regulären PostgreSQL-Lauf. Die drei Suiten des fokussierten Laufs
  auf `e82808811` enthalten dieselben acht bestandenen Fälle. Dessen zehn Manifest-Einträge stimmen.
  Der Filtercommit `c7b882575` wählt allein die drei Access-Suiten.
- Vollgate und alle drei Durchstiche halten den OOM-Kill-Zähler bei 268. Der Inhalts-Hash deckt den
  Arbeitsbaum mit den 14 vom Vollgate geschriebenen Stempeln. Außerhalb dieser Stempel bleibt der
  Prüfbaum über alle vier Läufe unverändert.

## Verdikt

Alle drei technischen Lieferpunkte im vorgesehenen Referenzprofil sind bestätigt.
Die beobachteten Gegenfälle liegen in den genannten Testläufen. Die Verifikation wertet die Rohberichte
und deren Assertions aus. Die formale Closure hält Produktintegration, Review, Risikoausgänge
und den Lerneintrag fest. Die Wellen-Closure prüft Anker, Folge-Slices und Register.
