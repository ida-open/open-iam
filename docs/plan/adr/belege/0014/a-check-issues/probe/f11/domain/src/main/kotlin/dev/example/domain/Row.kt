package dev.example.domain

class Row {
    fun read(rs: java.sql.ResultSet) = rs.getString(1)
}
