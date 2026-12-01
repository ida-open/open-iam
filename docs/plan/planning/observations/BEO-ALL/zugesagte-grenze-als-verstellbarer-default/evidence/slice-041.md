**Vorgang:** slice-041
**Fund:** Im Code, nicht in der Spezifikation: Der Keycloak-Connector nimmt einen beliebigen `SSLContext` an, und die
Prüfung der Kette, die `SPEC-141` Nr. 3 b) nicht abschaltbar nennt, ist damit über einen Parameter mit Default
abschaltbar (N-2). Der Mindestrest der Lease vor einem Schreiben ist fest, die Zeitgrenze je Aufruf, an die
`SPEC-119` Nr. 3 ihn koppelt, nimmt der Connector frei an (F-10).
