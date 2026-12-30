package io.github.pt9912.openiam.blf.persistence.postgresql;

import io.github.pt9912.openiam.blf.api.RejectedStand;
import io.github.pt9912.openiam.blf.model.PackageLoad;
import io.github.pt9912.openiam.blf.model.ReadPackage;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/** Ein JDBC-Vorgang für die externe Einrichtung der geprüften Prozessaktivierungs-Ergänzung. */
final class ProcessActivationInstallation {
    private ProcessActivationInstallation() { }

    /** Der Nachweis der Modultabellen wächst nach dem DDL in derselben Transaktion um die eingerichteten Tabellen. */
    static void install(Connection connection, CreateOnlyProcessSchema schema) throws SQLException {
        if (!connection.getAutoCommit()) {
            throw new IllegalArgumentException("Einrichtung verlangt eine Verbindung ohne offene Transaktion");
        }
        connection.setAutoCommit(false);
        try {
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET LOCAL search_path TO public");
                ModuleSchemaExclusion.INSTANCE.before(connection, Set.of("blf-process"));
                statement.execute(LOCK);
                CheckedInstallation checked = preflight(statement, schema);
                checked.execute();
                ModuleOriginProof.INSTANCE.extendResources(connection, "blf-process", TARGETS);
            }
            connection.commit();
        } catch (SQLException | RuntimeException failure) {
            try {
                connection.rollback();
            } catch (SQLException | RuntimeException rollback) {
                failure.addSuppressed(rollback);
            }
            throw failure;
        }
    }

    private record ActiveKey(String tenant, String packageId, String version, String digest, long sequence) { }

    /** Die freigegebene Erweiterung und deren gesperrter Ausgangsbestand gehören zu demselben Statement. */
    private record CheckedInstallation(Statement statement, CreateOnlyProcessSchema schema, Set<ActiveKey> active) {
        private CheckedInstallation {
            active = Set.copyOf(active);
        }

        private void execute() throws SQLException {
            statement.execute(schema.ddl());
        }
    }

    private static CheckedInstallation preflight(Statement statement, CreateOnlyProcessSchema schema)
            throws SQLException {
        try (ResultSet rows = statement.executeQuery(TARGETS_ABSENT)) {
            if (!rows.next() || !rows.getBoolean(1) || !rows.getBoolean(2)) {
                throw new IllegalStateException("Prozessaktivierungs-Upgrade angehalten: Zieltabelle bereits vorhanden. "
                        + "Die Anleitung beschreibt die Wiederherstellung vor einem erneuten Upgrade.");
            }
        }
        try (ResultSet rows = statement.executeQuery(ORPHANED_LIFECYCLE)) {
            if (rows.next()) {
                throw unclear(rows.getString("tenant_id"), rows.getString("package_id"), rows.getString("version"));
            }
        }
        long count = activeCount(statement);
        Set<ActiveKey> active = new HashSet<>();
        try (ResultSet rows = statement.executeQuery(ACTIVE_REGULAR)) {
            while (rows.next()) {
                ActiveKey key = checkedActive(rows);
                if (!active.add(key)) {
                    throw unclear(key.tenant(), key.packageId(), key.version());
                }
            }
        }
        if (count != active.size()) {
            throw new IllegalStateException("Prozessaktivierungs-Upgrade angehalten: unvollständiger Katalogbestand");
        }
        return new CheckedInstallation(statement, schema, active);
    }

    private static long activeCount(Statement statement) throws SQLException {
        try (ResultSet rows = statement.executeQuery(ACTIVE_COUNT)) {
            if (!rows.next()) {
                throw new IllegalStateException("Prozessaktivierungs-Upgrade angehalten: Katalogzählung fehlt");
            }
            return rows.getLong(1);
        }
    }

    /** Kanonisch und strukturell geprüfte, eindeutig aktivierte Quittung ohne aktive Prozessdefinition. */
    private static ActiveKey checkedActive(ResultSet rows) throws SQLException {
        String tenant = rows.getString("tenant_id");
        String packageId = rows.getString("package_id");
        String version = rows.getString("active_version");
        String digest = rows.getString("active_digest");
        Long sequence = rows.getObject("active_sequence", Long.class);
        if (version == null || digest == null || sequence == null || sequence <= 0) {
            throw unclear(tenant, packageId, version);
        }
        if (!("package:" + packageId).equals(rows.getString("state_key"))
                || !"PUBLISHED".equals(rows.getString("status"))
                || rows.getLong("published_count") != 1L
                || !sequence.equals(rows.getObject("receipt_sequence", Long.class))) {
            throw unclear(tenant, packageId, version);
        }
        String canonical = rows.getString("content");
        if (canonical == null) {
            throw unclear(tenant, packageId, version);
        }
        ReadPackage contents;
        try {
            contents = PackageLoad.INSTANCE.read(canonical, new RejectedStand(packageId, version, digest), null);
        } catch (RuntimeException failure) {
            throw unclear(tenant, packageId, version);
        }
        if (!contents.getContent().getProcessAborts().isEmpty()) {
            throw unclear(tenant, packageId, version);
        }
        if (!contents.getContent().getProcesses().isEmpty()) {
            throw new IllegalStateException("Prozessaktivierungs-Upgrade angehalten: aktive Prozessdefinition in Mandant "
                    + tenant + ", Paket " + packageId + "/" + version + ".");
        }
        return new ActiveKey(tenant, packageId, version, digest, sequence);
    }

    private static IllegalStateException unclear(String tenant, String packageId, String version) {
        return new IllegalStateException("Prozessaktivierungs-Upgrade angehalten: unklarer Stand in Mandant "
                + tenant + ", Paket " + packageId + "/" + version + ".");
    }

    private static final Set<String> TARGETS = Set.of("blf_process_abort", "blf_process_effective");

    private static final String LOCK =
            "LOCK TABLE blf_rule_package_state, blf_rule_package_lifecycle, blf_rule_package_receipt, "
                    + "blf_process_instance IN SHARE ROW EXCLUSIVE MODE";

    private static final String TARGETS_ABSENT =
            "SELECT to_regclass('public.blf_process_effective') IS NULL, "
                    + "to_regclass('public.blf_process_abort') IS NULL";

    private static final String ACTIVE_COUNT =
            "SELECT count(*) FROM blf_rule_package_state WHERE state_key LIKE 'package:%'";

    private static final String ACTIVE_REGULAR = """
            SELECT s.tenant_id, s.package_id, s.state_key, s.active_version, s.active_digest, s.active_sequence,
                r.content, r.sequence AS receipt_sequence, l.status,
                (SELECT count(*) FROM blf_rule_package_lifecycle AS p
                    WHERE p.tenant_id = s.tenant_id AND p.package_id = s.package_id
                        AND p.status = 'PUBLISHED') AS published_count
            FROM blf_rule_package_state AS s
            LEFT JOIN blf_rule_package_lifecycle AS l ON l.tenant_id = s.tenant_id AND l.package_id = s.package_id
                AND l.version = s.active_version AND l.digest = s.active_digest
            LEFT JOIN blf_rule_package_receipt AS r ON r.tenant_id = s.tenant_id AND r.package_id = s.package_id
                AND r.version = s.active_version AND r.digest = s.active_digest
            WHERE s.state_key LIKE 'package:%'
            """.strip();

    private static final String ORPHANED_LIFECYCLE = """
            SELECT l.tenant_id, l.package_id, l.version
            FROM blf_rule_package_lifecycle AS l
            WHERE l.status = 'PUBLISHED' AND NOT EXISTS (
                SELECT 1 FROM blf_rule_package_state AS s
                WHERE s.tenant_id = l.tenant_id AND s.package_id = l.package_id
                    AND s.active_version = l.version AND s.active_digest = l.digest
            )
            LIMIT 1
            """.strip();
}
