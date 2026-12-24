# Review-Report: Lastenheft-Entwurf zu SSH — 2026-12-24

**Review-Art:** Spec-Review eines Lastenheft-Entwurfs vor der Entscheidung des Operators.

**Gegenstand:** `haupt/ssh-nur-bei-ja.md` (Entwurf) gegen `spec/lastenheft.md` auf `main` 3a72c4c0f. Aus Text
hergeleitet, kein Gerät und kein Test ausgeführt.

**Skill:** `.harness/skills/reviewer.md`, Fassung im Bericht nicht genannt · **Modell:** im Bericht nicht genannt ·
**Datum:** 2026-12-24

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

**Eingangs-Kontext,** soweit der Bericht ihn nennt:

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben), Glossar
- BSI TR-02102-4 und BSI TR-02102-1, je Version 2026-01
- `SPEC-251` Nr. 5

---

## Findings

| ID | Kategorie | Befund | Quelle | In der Endfassung |
|---|---|---|---|---|
| S-1 | HIGH, blockiert | „die Verfahren entsprechen den Technischen Richtlinien“ lässt keine Abweichung zu. [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a) und b) erlauben sie bei TLS, ausgewiesen und begründet. Mit Teil 4 wären damit alle Geräte ausgeschlossen, die nur RSA oder nur Ed25519 anbieten. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b) | a) und b) gelten entsprechend, nur je Zielsystem |
| S-2 | HIGH, blockiert | „ein Zertifikat einer dafür hinterlegten Stelle“ verlangt nicht, dass es auf dieses Ziel ausgestellt und gültig ist. Ein übernommenes Gerät könnte sich als jedes andere ausgeben. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i), Glossar „Identität der Gegenstelle“ | Bedingung und Negativfall |
| S-3 | MEDIUM, blockiert | [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ist nur als offene Frage beschrieben. b) und Nachweis nennen allein TLS; e) verwiese auf eine Richtlinie ohne Fassung. | [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) b), Nachweis | Teil 4, Version 2026-01, drei Stellen |
| S-4 | MEDIUM | Zur Anmeldung des Clients sagt der Entwurf nichts. | TR-02102-4 Abschnitt 3.7 | Schlüssel; Passwort nur als Abweichung |
| S-5 | LOW | Die Ergänzung im Glossar gilt für jede Gegenstelle, e) nur für Zielsysteme. | Glossar | auf Zielsysteme begrenzt |
| S-6 | LOW | „weist einen Schlüssel nach“ sagt nicht, dass der Besitz des privaten Schlüssels gemeint ist. | — | ausgeschrieben |

## Negativbefunde und übrige Prüffragen

- **Widersprüche:** Keine zu
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c) und d),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) (der Connector erzwingt die
  Transportabsicherung), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c) und d) (dauerhafter
  Fehlerstatus) und [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- **Anforderung oder Technik:** Anforderung. Algorithmen, Schlüssellängen und Felder stehen nicht darin.
- **Reichweite:** jede SSH-Verbindung zu einem Zielsystem, nicht nur NETCONF. Eine SSH-Verbindung zu etwas anderem, etwa
  einer führenden Quelle, bleibt ohne Transportabsicherung; dafür bräuchte es eine eigene Anforderung.
- **Zugangsdaten des Clients:** Schlüssel und Passwort sind Zugangsdaten nach
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i): Sie kommen aus der Secret-Verwaltung, sind an
  Mandant und Gegenstelle gebunden und stehen in keinem Protokoll. Dazu braucht es keinen Satz.

## BSI TR-02102-4

Amtliche deutsche Fassung am 2026-12-24 von bsi.bund.de geladen und ganz gelesen (12 Seiten, SHA-256
`d1ae824d84b8028b3e780c046b29aaaa48a2421be352cf4d3c36c7682eac9750`). Das Deckblatt nennt weder Version noch Datum.
Beides steht in der Änderungshistorie auf Seite 2: **Version 2026-01, 27.01.2026**. Teil 1 zum Vergleich: Version
2026-01, 23.01.2026.

**Aufnehmen: ja.** Teil 4 konkretisiert Teil 1 für SSH (Kapitel 1), wie Teil 2 für TLS.

| Gegenstand | Empfehlung | Stelle |
|---|---|---|
| Protokoll | allein SSH-2 | 3.2 |
| Schlüsseleinigung | `diffie-hellman-group-exchange-sha256` (p ab 3000 Bit), `diffie-hellman-group15-sha512`, `group16-sha512`, `ecdh-sha2-nistp256`, `nistp384`, `nistp521`; alle bis 2031 | 3.3, Tabelle 2 |
| Verschlüsselung | AES-GCM 128 und 256, AES-CTR 128, 192, 256; 2032+ | 3.4, Tabelle 3 |
| MAC | `hmac-sha2-256`, `hmac-sha2-512`; 2032+ | 3.5, Tabelle 4 |
| Host-Schlüssel | `ecdsa-sha2-*` und `x509v3-ecdsa-sha2-*` mit nistp256, 384, 521 (2032+); `pgp-sign-dss` bis 2029 | 3.6, Tabelle 5 |
| Anmeldung des Clients | Public Key mit einem Verfahren aus Tabelle 5; Passwort wird genannt, nicht empfohlen | 3.7 |
| Erneuern der Sitzungsschlüssel | nach einer Stunde oder einem Gigabyte | 3.3.1 |

**Nicht genannt:** RSA in jeder Länge, Ed25519, `curve25519-sha256`, ChaCha20-Poly1305, DH-Gruppe 14, Zertifikate im
OpenSSH-Format.

- **RSA:** SSH benutzt bei RSA das Format PKCS#1 v1.5 (RFC 8332). Teil 1 empfiehlt es für neue Systeme nicht (Abschnitt
  1.5) und nennt für RSA-Signaturen mindestens 3000 Bit (Abschnitt 5.3.1, Tabelle 5.4). Auch RSA mit 4096 Bit ist also
  eine Abweichung.
- **Ed25519:** „nicht geregelt“, nicht verboten; nicht aufgeführte Verfahren gelten nicht zwangsläufig als unsicher
  (Teil 1, Abschnitt 1). Die Spezifikation behandelt Ed25519 an anderen Stellen schon so (SPEC-251 Nr. 5).

**Schließt das gängige Geräte aus?** Ohne Abweichung ja, mit ihr kaum. Belegt ist allein Nokia SR Linux, YANG-Modell
`srl_nokia-ssh`, Stand v24.10.1: Host-Schlüssel ECDSA nistp256 und nistp521, Ed25519, RSA 2048, 3076 und 4096. SR Linux
kann die Richtlinie beim Host-Schlüssel also einhalten. Host-Zertifikate nutzt es im OpenSSH-Format, das Teil 4 nicht
nennt. Schlüsseleinigung, Verschlüsselung und MAC zeigt das Modell nicht. Andere Hersteller sind nicht geprüft; Annahme:
Ältere Geräte bieten oft nur RSA.

## Folgen für die Spezifikation (nicht Teil der Vorlage)

- „Kein Bericht und kein Audit-Ereignis“ im Entwurf gilt nur noch für die Prüfung der Gegenstelle. Abweichungen bei
  Verfahren und Passwort brauchen Bericht und Audit wie bei TLS.
- Vorschlag: ECDSA in der Voreinstellung; Ed25519 ebenso, als „nicht geregelt“ ausgewiesen (Entscheidung des Security
  Owners); RSA mit SHA-2 als Abweichung je Ziel, nie unter 2048 Bit; SHA-1 und SSH-1 nie.
- `algorithm` muss das Signaturverfahren nennen, nicht nur die Schlüsselart: Derselbe RSA-Schlüssel kann mit SHA-1
  unterschreiben.
- Namen im Abgleich einzeln führen: OpenSSH nennt AES-GCM und die MAC-Verfahren teils anders als Teil 4.
- `PTC-CT-30` um Zertifikat (abgelaufen, anderes Ziel), entfernten Schlüssel und Abweichung je Ziel ergänzen.

## Folgen für Open NET

- NETCONF über SSH wird möglich. Der Host-Schlüssel jedes Geräts muss vor der ersten Verbindung hinterlegt sein, über
  einen vertrauenswürdigen Weg gelesen. „Beim ersten Mal annehmen“ gibt es nicht.
- Vor einem Schlüsselwechsel oder Gerätetausch zuerst den neuen Schlüssel zusätzlich hinterlegen, danach den alten
  entfernen. Sonst enden Aufträge an das Gerät im Fehlerstatus, auch Entzüge, und müssen von Hand wieder aufgenommen
  werden.
- Auf SR Linux am besten einen ECDSA-Host-Schlüssel einrichten und `preserve` auf `true` lassen, sonst entstehen die
  Schlüssel bei jedem Neustart neu.
- Geräte, die nur RSA können, brauchen je Gerät eine begründete Abweichung, die im Bericht und im Audit steht.
- Der Connector meldet sich mit einem SSH-Schlüssel an, am besten ECDSA. Ein Passwort geht nur als Abweichung je Gerät.
- Bitte am Gerät prüfen, welche Verfahren zur Schlüsseleinigung es anbietet. Nur `curve25519` genügt der Richtlinie
  nicht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

## Verdikt

**Merge-blockierend:** der Entwurf ja, S-1, S-2 und S-3; er ist nicht vorlegbar. Die Endfassung in
`ssh-lastenheft-endfassung.md` ist es, also nein. Sie steht als Version 0.130.0 im Lastenheft
([LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) e),
[LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

**Übergabe:** Die Findings gehen an den Verfasser. Dieser Report ist ein Lauf-Beleg und ersetzt keine Verifikation.
