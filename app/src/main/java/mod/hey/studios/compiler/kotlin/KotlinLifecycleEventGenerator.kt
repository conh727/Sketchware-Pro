package mod.hey.studios.compiler.kotlin

/**
 * Kotlin counterpart for the default lifecycle snippets currently emitted by the legacy Java generator.
 *
 * This keeps lifecycle conversion isolated from block conversion: Java screens still use the old path,
 * while Kotlin screens can opt in screen by screen once their block/event generators are ready.
 */
object KotlinLifecycleEventGenerator {

    @JvmStatic
    fun generateDefaultActivityLifecycleCode(
        eventName: String,
        viewType: String,
        viewId: String
    ): String {
        val isMapView = viewType == "MapView"
        val isAdView = viewType == "AdView"
        return when (eventName) {
            "onBackPressed" -> if (viewType == "DrawerLayout") {
                """
                    if ($viewId.isDrawerOpen(GravityCompat.START)) {
                        $viewId.closeDrawer(GravityCompat.START)
                    } else {
                        super.onBackPressed()
                    }
                """.trimIndent()
            } else {
                ""
            }

            "onDestroy" -> when {
                isMapView -> "$viewId.onDestroy()"
                isAdView -> guardedCall(viewId, "destroy")
                else -> ""
            }

            "onPause" -> when {
                isMapView -> "$viewId.onPause()"
                isAdView -> guardedCall(viewId, "pause")
                else -> ""
            }

            "onStart" -> if (isMapView) "$viewId.onStart()" else ""
            "onResume" -> when {
                isMapView -> "$viewId.onResume()"
                isAdView -> guardedCall(viewId, "resume")
                else -> ""
            }

            "onStop" -> if (isMapView) "$viewId.onStop()" else ""
            else -> ""
        }
    }

    @JvmStatic
    fun generateActivityLifecycleMethod(eventName: String, eventLogic: String): String {
        val logic = eventLogic.trim()
        if (logic.isEmpty()) {
            return ""
        }
        return when (eventName) {
            "onDestroy",
            "onPause",
            "onResume",
            "onStart",
            "onStop" -> """
                override fun $eventName() {
                    super.$eventName()
                    ${logic.prependIndent("    ").trimStart()}
                }
            """.trimIndent()

            "onBackPressed" -> """
                override fun onBackPressed() {
                    ${logic.prependIndent("    ").trimStart()}
                }
            """.trimIndent()

            else -> ""
        }
    }

    private fun guardedCall(viewId: String, methodName: String): String {
        return """
            if ($viewId != null) {
                $viewId.$methodName()
            }
        """.trimIndent()
    }
}
