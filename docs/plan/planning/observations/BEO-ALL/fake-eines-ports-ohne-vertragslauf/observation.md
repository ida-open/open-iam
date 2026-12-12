# Ein selbst geschriebener Fake eines Ports mit Vertragsfällen fährt die Vertragsfälle nicht

**Sub-Area:** `*`

Ein Fall läuft gegen einen eigenen Fake eines Ports, für den das Testkit Vertragsfälle und ein Double führt, das sie
besteht; der Fake fährt sie nicht und weicht im Verhalten vom Adapter ab (hier: Seitenordnung von UUIDs mit Vorzeichen
statt bytweise ohne Vorzeichen wie PostgreSQL). Kein Lauf wird rot; gefunden hat es das Review.

## Benannt, nicht gezählt

- slice-394 erkannte dieselbe Lage vor dem ersten Code und ging blockiert nach `open/`; Träger des Doubles ist
  slice-404.
