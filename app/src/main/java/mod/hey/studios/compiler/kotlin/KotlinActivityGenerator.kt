package mod.hey.studios.compiler.kotlin

/**
 * Generates Kotlin source files for user projects.
 *
 * This is intentionally independent from the legacy Java Activity generator. The first use case is
 * creating clean Kotlin Activity templates from the Kotlin/Java Manager, then it can be wired into
 * Sketchware's screen generator phase by phase.
 */
object KotlinActivityGenerator {

    @JvmStatic
    fun generateEmptyActivity(packageName: String, className: String): String {
        return """
            package $packageName

            import android.app.Activity
            import android.os.Bundle

            class $className : Activity() {

                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    initialize(savedInstanceState)
                    initializeLogic()
                }

                private fun initialize(savedInstanceState: Bundle?) {
                }

                private fun initializeLogic() = Unit
            }

            """.trimIndent()
    }

    @JvmStatic
    fun generateLayoutActivity(packageName: String, className: String, layoutName: String): String {
        return generateLayoutActivity(packageName, className, layoutName, useAppCompat = false)
    }

    @JvmStatic
    fun generateLayoutActivity(
        packageName: String,
        className: String,
        layoutName: String,
        useAppCompat: Boolean
    ): String {
        val activityImport = if (useAppCompat) {
            "androidx.appcompat.app.AppCompatActivity"
        } else {
            "android.app.Activity"
        }
        val baseClass = if (useAppCompat) {
            "AppCompatActivity"
        } else {
            "Activity"
        }
        return """
            package $packageName

            import android.os.Bundle
            import $activityImport

            class $className : $baseClass() {

                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    setContentView(R.layout.$layoutName)
                    initialize(savedInstanceState)
                    initializeLogic()
                }

                private fun initialize(savedInstanceState: Bundle?) {
                }

                private fun initializeLogic() = Unit
            }

            """.trimIndent()
    }

    @JvmStatic
    fun generateLayoutActivity(
        packageName: String,
        className: String,
        layoutName: String,
        useAppCompat: Boolean,
        imports: Collection<String>,
        fieldDeclarations: Collection<String>,
        initializeCode: String,
        initializeLogicCode: String
    ): String {
        val activityImport = if (useAppCompat) {
            "androidx.appcompat.app.AppCompatActivity"
        } else {
            "android.app.Activity"
        }
        val baseClass = if (useAppCompat) {
            "AppCompatActivity"
        } else {
            "Activity"
        }
        val allImports = linkedSetOf("android.os.Bundle", activityImport).apply {
            imports.filter { it.isNotBlank() }.forEach(::add)
        }
        val importsCode = allImports
            .sorted()
            .joinToString(separator = "\n") { "import $it" }
        val fieldsCode = fieldDeclarations
            .filter { it.isNotBlank() }
            .joinToString(separator = "\n") { it.prependIndent("    ") }
        val initializeBody = initializeCode.toMethodBody()
        val initializeLogicBody = initializeLogicCode.toMethodBody()
        val fieldsBlock = if (fieldsCode.isBlank()) "" else "\n$fieldsCode\n"

        return """
            package $packageName

            $importsCode

            class $className : $baseClass() {
            $fieldsBlock
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    setContentView(R.layout.$layoutName)
                    initialize(savedInstanceState)
                    initializeLogic()
                }

                private fun initialize(savedInstanceState: Bundle?) {
            $initializeBody
                }

                private fun initializeLogic() {
            $initializeLogicBody
                }
            }

            """.trimIndent()
    }

    @JvmStatic
    fun kotlinFileName(javaFileName: String): String {
        return if (javaFileName.endsWith(".java")) {
            javaFileName.removeSuffix(".java") + ".kt"
        } else {
            "$javaFileName.kt"
        }
    }

    private fun String.toMethodBody(): String {
        val body = trim()
        return if (body.isEmpty()) "" else body.prependIndent("        ")
    }
}
