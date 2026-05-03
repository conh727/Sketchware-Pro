package pro.sketchware.domain.system

data class DeviceInfo(
    val apiLevel: String,
    val androidVersion: String,
    val screenResolution: String,
    val screenDpi: String,
    val modelName: String
)
