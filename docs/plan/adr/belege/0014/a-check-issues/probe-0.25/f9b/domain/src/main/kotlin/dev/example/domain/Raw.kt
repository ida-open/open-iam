package dev.example.domain

import java.sql.Connection
import java.util.UUID

class Raw(val id: UUID, val c: Connection?)
