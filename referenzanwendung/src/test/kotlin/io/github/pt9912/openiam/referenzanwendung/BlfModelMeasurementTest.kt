package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.JsonValue
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import java.security.MessageDigest
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BlfModelMeasurementTest {
    @Test
    fun `Das Kontrollmodell erlaubt seinen eingebetteten Anlagefall`() {
        val bytes = BlfModelMeasurement.models(control = true)

        val cases = assertCandidate(bytes, "messung-kontrollmodell", listOf(
            ModelTestResult("anlage", TestExpectation.ALLOW, TestOutcome.ALLOW, passed = true),
        ))
        val fixture = cases.getValue("anlage")
        val request = fixture.fields.getValue("request") as JsonValue.Obj
        val resource = request.fields.getValue("resource") as JsonValue.Obj
        val state = fixture.fields.getValue("state") as JsonValue.Obj
        assertEquals(JsonValue.Str("object.create"), request.fields["action"])
        assertEquals(JsonValue.Str("NEW"), resource.fields["kind"])
        assertEquals(JsonValue.Str("blf_messperson"), resource.fields["typeId"])
        assertEquals(JsonValue.Arr(emptyList()), state.fields["objects"])
    }

    @Test
    fun `Das Folgemodell unterscheidet seine beiden eingebetteten Lesefälle`() {
        val bytes = BlfModelMeasurement.models(control = false)

        val cases = assertCandidate(bytes, "messung-folgemodell", listOf(
            ModelTestResult("richtiger_name", TestExpectation.ALLOW, TestOutcome.ALLOW, passed = true),
            ModelTestResult("anderer_name", TestExpectation.DENY, TestOutcome.DENY, passed = true),
        ))
        assertReadFixture(cases.getValue("richtiger_name"), "Vorname1 Familie1")
        assertReadFixture(cases.getValue("anderer_name"), "Anderer Name")
    }

    private fun assertReadFixture(fixture: JsonValue.Obj, display: String) {
        val request = fixture.fields.getValue("request") as JsonValue.Obj
        val resource = request.fields.getValue("resource") as JsonValue.Obj
        val state = fixture.fields.getValue("state") as JsonValue.Obj
        val objects = state.fields.getValue("objects") as JsonValue.Arr
        val entry = objects.items.single() as JsonValue.Obj
        val attributes = entry.fields.getValue("attributes") as JsonValue.Obj
        val objectId = JsonValue.Str("00000000-0000-0000-0000-000000000001")
        val typeId = JsonValue.Str("blf_messperson")
        val expectedResource = mapOf("kind" to JsonValue.Str("OBJECT"), "typeId" to typeId, "objectId" to objectId)
        assertEquals(JsonValue.Str("object.read"), request.fields["action"])
        assertEquals(expectedResource, resource.fields)
        assertEquals(typeId, entry.fields["typeId"])
        assertEquals(objectId, entry.fields["objectId"])
        assertEquals(JsonValue.Str(display), attributes.fields["x_display_name"])
    }

    private fun assertCandidate(
        bytes: ByteArray,
        packageId: String,
        expected: List<ModelTestResult>,
    ): Map<String, JsonValue.Obj> {
        val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))
        val ref = PackageRef(packageId, "1.0.0", "sha256:" + digest)
        val envelope = PackageEnvelope.read(bytes)
        assertEquals(ref, PackageRef(envelope.packageId, envelope.version, envelope.digest))

        val tenantScope = TransactionScope.Tenant(TenantId("modellmessung"))
        val tx = object : Transaction {
            override val scope: TransactionScope = tenantScope
        }
        val modelSnapshot = BlfModelComposition.snapshot
        val policy = TenantModelPolicy(
            catalog = { throw AssertionError("Die Kandidatenprüfung liest keinen aktiven Katalog") },
            snapshot = { typeId -> modelSnapshot.takeIf { it.typeId == typeId } },
            candidate = { _, _, _ -> throw AssertionError("Die Kandidatenprüfung hat die Modellbytes bereits") },
            snapshots = listOf(modelSnapshot),
        )

        val report = policy.checkCandidate(tx, tenantScope, ref, bytes.decodeToString())

        assertTrue(report.contentErrors.isEmpty(), report.contentErrors.toString())
        assertEquals(expected, report.testResults)
        val model = envelope.root.fields.getValue("policyModel") as JsonValue.Obj
        val fixtures = model.fields.getValue("testCases") as JsonValue.Arr
        return fixtures.items.associate { value ->
            val fixture = value as JsonValue.Obj
            val request = fixture.fields.getValue("request") as JsonValue.Obj
            val call = fixture.fields.getValue("call") as JsonValue.Obj
            val principal = JsonValue.Obj(mapOf(
                "issuer" to JsonValue.Str("https://messung.example"),
                "principalId" to JsonValue.Str("steuerung"),
            ))
            assertEquals(principal, request.fields["principal"])
            assertEquals(JsonValue.Arr(listOf(JsonValue.Str("messung"))), call.fields["permissions"])
            (fixture.fields.getValue("caseId") as JsonValue.Str).value to fixture
        }
    }
}
