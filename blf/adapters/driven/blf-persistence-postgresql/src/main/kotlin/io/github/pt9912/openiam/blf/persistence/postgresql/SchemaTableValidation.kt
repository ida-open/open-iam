package io.github.pt9912.openiam.blf.persistence.postgresql

/** Prüft die zusammengesetzte Schemadatei nach SPEC-256 Nr. 11 und SPEC-470 Nr. 3, 5 und 6. */
internal object SchemaTableValidation {
    fun validate(tables: Map<String, SchemaTable>) {
        require(tables.isNotEmpty()) { "Eine Schemadatei braucht mindestens eine Tabelle" }
        val globalNames = tables.keys.toMutableSet()
        for ((name, table) in tables) {
            checkName(name)
            table.columns.keys.forEach(::checkName)
            val key = table.primaryKey
            require(table.hasColumns(key) && key.all { table.columns.getValue(it).required }) {
                "Ungültiger Primärschlüssel in $name"
            }
            checkTenantColumns(name, table)
            for (index in table.indices) {
                checkName(index.name)
                require(globalNames.add(index.name)) { "Doppelter Tabellen- oder Indexname: ${index.name}" }
                require(table.hasColumns(index.columns)) { "Unbekannte Spalte im Index $name.${index.name}" }
                if (index.equality) {
                    val types = index.columns.map { table.columns.getValue(it).type }
                    require(types == listOf(SchemaColumnType.TEXT, SchemaColumnType.JSON)) {
                        "Ungültige Spalten der Gleichheitsregel $name.${index.name}"
                    }
                }
            }
            checkConstraints(name, table, tables)
        }
    }

    private fun checkTenantColumns(name: String, table: SchemaTable) {
        when {
            name == "blf_tenant" -> {
                require(table.primaryKey == listOf(TENANT) && table.columns[TENANT] == tenantColumn) {
                    "blf_tenant braucht tenant_id als Primärschlüssel"
                }
            }
            name.startsWith(INSTALLATION_TABLE_PREFIX) -> {
                require(TENANT !in table.columns) { "$name gehört der Installation" }
            }
            else -> {
                require(prefixes.any(name::startsWith)) { "Unbekannter Tabellenpräfix in $name" }
                require(table.columns[TENANT] == tenantColumn && table.primaryKey.first() == TENANT) {
                    "$name braucht tenant_id an erster Stelle des Primärschlüssels"
                }
                require(table.indices.all { it.columns.firstOrNull() == TENANT }) {
                    "Ein Index von $name beginnt ohne tenant_id"
                }
            }
        }
    }

    private fun checkConstraints(name: String, table: SchemaTable, tables: Map<String, SchemaTable>) {
        val constraintNames = mutableSetOf<String>()
        for (constraint in table.constraints) {
            checkName(constraint.name)
            require(constraintNames.add(constraint.name)) { "Doppelter Constraintname in $name: ${constraint.name}" }
            when (constraint) {
                is SchemaConstraint.Check -> require(table.columns[constraint.column]?.type == constraint.columnType) {
                    "$name.${constraint.name}: Unpassende oder fehlende CHECK-Spalte ${constraint.column}"
                }
                is SchemaConstraint.ForeignKey -> checkForeignKey(name, table, constraint, tables)
            }
        }
    }

    private fun checkForeignKey(
        name: String,
        table: SchemaTable,
        key: SchemaConstraint.ForeignKey,
        tables: Map<String, SchemaTable>,
    ) {
        val target = tables[key.table]
        require(target != null && target.primaryKey == key.targetColumns) {
            "$name.${key.name} muss auf den Primärschlüssel von ${key.table} verweisen"
        }
        require(table.hasColumns(key.columns) && key.columns.size == key.targetColumns.size) {
            "Ungültige Spalten in $name.${key.name}"
        }
        if (name.isScoped() && key.table.isScoped()) {
            require(key.columns.first() == TENANT && key.targetColumns.first() == TENANT) {
                "Mandantengrenze fehlt in $name.${key.name}"
            }
        }
    }

    private fun SchemaTable.hasColumns(names: List<String>): Boolean =
        names.isNotEmpty() && names.distinct().size == names.size && columns.keys.containsAll(names)

    private fun String.isScoped(): Boolean = this != "blf_tenant" && !startsWith(INSTALLATION_TABLE_PREFIX)

    private fun checkName(name: String) {
        require(identifier.matches(name) && name !in reserved) { "Ungültiger Schemaname: $name" }
    }

    private const val TENANT = "tenant_id"
    private val tenantColumn = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64)
    private val identifier = Regex("[a-z][a-z0-9_]{0,62}")
    private val reserved = setOf("y", "n", "yes", "no", "true", "false", "on", "off", "null")
    private val prefixes = listOf("obj_", "rel_", "pfm_", "pfv_", "blf_", "iam_")
}
