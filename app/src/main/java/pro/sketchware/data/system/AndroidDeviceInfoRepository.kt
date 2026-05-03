package pro.sketchware.data.system

import android.content.Context
import android.os.Build
import android.os.Build.VERSION
import a.a.a.GB
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import pro.sketchware.domain.system.DeviceInfo
import pro.sketchware.domain.system.DeviceInfoRepository

class AndroidDeviceInfoRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : DeviceInfoRepository {

    override fun getDeviceInfo(): DeviceInfo {
        val widthHeight = GB.c(context)
        val dpiXY = GB.b(context)

        return DeviceInfo(
            apiLevel = "API - ${VERSION.SDK_INT}",
            androidVersion = "${GB.b()} (${VERSION.RELEASE})",
            screenResolution = "${widthHeight[0]} x ${widthHeight[1]}",
            screenDpi = dpiXY.firstOrNull()?.toString().orEmpty(),
            modelName = Build.MODEL.orEmpty()
        )
    }
}
