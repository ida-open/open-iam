WITH roles(who) AS (VALUES ('archive_writer'::name), ('archive_purger'::name)),
reachable AS (
    SELECT who, member.rolname AS role_name, member.*
    FROM roles JOIN pg_roles AS member ON pg_has_role(who, member.oid, 'SET')
),
tables AS (SELECT unnest(ARRAY['abl.blf_archive_deletion', 'abl.blf_archive_mark']) AS object_name),
rights(privilege) AS (VALUES ('SELECT'), ('INSERT'), ('UPDATE'), ('DELETE'), ('TRUNCATE'), ('REFERENCES'),
    ('TRIGGER'), ('MAINTAIN')),
violations AS (
    SELECT 1 FROM reachable AS r
    WHERE rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls OR
        (r.role_name = r.who AND NOT has_schema_privilege(r.who, 'abl', 'USAGE')) OR
        has_schema_privilege(r.role_name, 'abl', 'CREATE') OR
        EXISTS (SELECT 1 FROM pg_namespace n WHERE n.nspname = 'abl' AND n.nspowner = r.oid) OR
        EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
            WHERE n.nspname = 'abl' AND c.relowner = r.oid)
    UNION ALL
    SELECT 1 FROM reachable AS r CROSS JOIN tables CROSS JOIN rights
    WHERE (r.role_name = r.who OR has_table_privilege(r.role_name, object_name, privilege)) AND
        has_table_privilege(r.role_name, object_name, privilege) IS DISTINCT FROM
        (r.who = 'archive_writer' AND privilege IN ('SELECT', 'INSERT') OR
        r.who = 'archive_purger' AND object_name = 'abl.blf_archive_mark' AND privilege IN ('SELECT', 'DELETE'))
        OR has_table_privilege(r.role_name, object_name, privilege || ' WITH GRANT OPTION')
)
SELECT NOT EXISTS (SELECT 1 FROM violations);
