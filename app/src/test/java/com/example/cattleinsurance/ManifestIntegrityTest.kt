package com.example.cattleinsurance

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestIntegrityTest {

    @Test
    fun `test all declared activities exist as Kotlin or Java classes`() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()
        val doc = dBuilder.parse(manifestFile)
        doc.documentElement.normalize()

        val activityNodes = doc.getElementsByTagName("activity")
        val declaredClasses = mutableListOf<String>()

        for (i in 0 until activityNodes.length) {
            val node = activityNodes.item(i)
            val nameAttr = node.attributes.getNamedItem("android:name")?.nodeValue
            if (!nameAttr.isNullOrBlank()) {
                val fullClassName = if (nameAttr.startsWith(".")) {
                    "com.example.cattleinsurance$nameAttr"
                } else {
                    nameAttr
                }
                declaredClasses.add(fullClassName)
            }
        }

        assertTrue("Manifest should contain declared activities", declaredClasses.isNotEmpty())

        val javaSourceDir = File("src/main/java")
        val allKtFiles = javaSourceDir.walkTopDown().filter { it.extension == "kt" || it.extension == "java" }.toList()

        for (className in declaredClasses) {
            val simpleName = className.substringAfterLast(".")
            val found = allKtFiles.any { file ->
                val content = file.readText()
                content.contains("class $simpleName") || content.contains("object $simpleName")
            }
            assertTrue(
                "Declared Activity class $simpleName should exist in source files",
                found
            )
        }
    }
}
