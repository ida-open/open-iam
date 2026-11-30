-- Einzelobjekt lesen, ohne Authentisierung und Policy.
\set oid random(1, 100000)
SELECT version, attribute FROM objekt WHERE tenant_id = '00000000-0000-0000-0000-000000000001' AND id = :oid;
