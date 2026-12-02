**Vorgang:** slice-054
**Fund:** Ein Fall in `KeycloakTargetTest` stockte 30 s, wenn die Kerne überlastet waren (Nachschau N-1: 4 von 14
Suite-Läufen unter Last, ohne Last keiner). Ursache war der Test-Handler, nicht der Connector: Er antwortete vor dem
Lesen des Rumpfs, die nächste Anfrage lag im Puffer von `SSLStreams`, den der Dispatcher nicht sieht (§3 Nr. 16). Nach
dem Lesen jeder Anfrage: 13 Läufe ohne Stocken, davon 3 unter Last (Verifikation V-2).
