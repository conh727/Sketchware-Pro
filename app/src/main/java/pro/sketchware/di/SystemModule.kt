package pro.sketchware.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pro.sketchware.data.system.AndroidDeviceInfoRepository
import pro.sketchware.domain.system.DeviceInfoRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class SystemModule {

    @Binds
    abstract fun bindDeviceInfoRepository(
        repository: AndroidDeviceInfoRepository
    ): DeviceInfoRepository
}
