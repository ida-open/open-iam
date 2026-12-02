package dev.example.domain

class Hinweis {
    val roh = """Bitte nicht java.sql.Connection verwenden"""
    val vorlage = "${java.sql.Connection::class.simpleName}"
    val name = Class.forName("java.sql.Driver")
}
