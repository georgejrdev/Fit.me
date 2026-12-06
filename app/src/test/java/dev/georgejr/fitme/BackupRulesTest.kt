package dev.georgejr.fitme

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.w3c.dom.Element
import org.xmlpull.v1.XmlPullParser
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * AC-25: the Auto Backup rules include the Room database and the preferences and exclude the cache.
 *
 * The tests lock the rule resources and the manifest wiring, so a future edit cannot silently drop
 * the database or detach the rules from the application.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupRulesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `full backup content includes the database and preferences and never the cache`() {
        val rules = parse(R.xml.backup_rules)

        assertThat(rules).containsExactly(
            Rule(parent = null, tag = "include", domain = "database", path = "."),
            Rule(parent = null, tag = "include", domain = "sharedpref", path = "."),
        )
        // `cache` is not a valid backup domain; the explicit include list excludes it.
        assertThat(rules.map { it.domain }).doesNotContain("cache")
    }

    @Test
    fun `data extraction rules cover cloud backup and device transfer`() {
        val parsed = parseAll(R.xml.data_extraction_rules)
        val rules = parsed.rules

        for (parent in listOf("cloud-backup", "device-transfer")) {
            assertThat(rules).containsAtLeast(
                Rule(parent, "include", "database", "."),
                Rule(parent, "include", "sharedpref", "."),
            )
        }
        assertThat(rules).hasSize(4)
        assertThat(rules.map { it.domain }).doesNotContain("cache")
        assertThat(parsed.cloudBackupRequiresEncryption).isTrue()
    }

    @Test
    fun `the manifest points at both backup rule resources`() {
        val manifest = File("src/main/AndroidManifest.xml")
        assertThat(manifest.isFile).isTrue()
        val document = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(manifest)
        val application = document.getElementsByTagName("application").item(0) as Element
        val android = "http://schemas.android.com/apk/res/android"

        assertThat(application.getAttributeNS(android, "dataExtractionRules"))
            .isEqualTo("@xml/data_extraction_rules")
        assertThat(application.getAttributeNS(android, "fullBackupContent"))
            .isEqualTo("@xml/backup_rules")
    }

    private data class Rule(
        val parent: String?,
        val tag: String,
        val domain: String?,
        val path: String?,
    )

    private data class ParsedRules(
        val rules: List<Rule>,
        val cloudBackupRequiresEncryption: Boolean,
    )

    private fun parse(resourceId: Int): List<Rule> = parseAll(resourceId).rules

    private fun parseAll(resourceId: Int): ParsedRules {
        val parser = context.resources.getXml(resourceId)
        val rules = mutableListOf<Rule>()
        var parent: String? = null
        var requiresEncryption = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG ->
                    when (parser.name) {
                        "cloud-backup", "device-transfer" -> {
                            parent = parser.name
                            if (parser.name == "cloud-backup" &&
                                parser.getAttributeValue(null, "disableIfNoEncryptionCapabilities") == "true"
                            ) {
                                requiresEncryption = true
                            }
                        }

                        "include", "exclude" ->
                            rules += Rule(
                                parent = parent,
                                tag = parser.name,
                                domain = parser.getAttributeValue(null, "domain"),
                                path = parser.getAttributeValue(null, "path"),
                            )
                    }

                XmlPullParser.END_TAG ->
                    if (parser.name == "cloud-backup" || parser.name == "device-transfer") {
                        parent = null
                    }
            }
            event = parser.next()
        }
        return ParsedRules(rules, requiresEncryption)
    }
}
