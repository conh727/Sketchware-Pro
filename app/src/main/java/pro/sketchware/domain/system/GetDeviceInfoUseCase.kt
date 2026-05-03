package pro.sketchware.domain.system

import javax.inject.Inject

class GetDeviceInfoUseCase @Inject constructor(
    private val repository: DeviceInfoRepository
) {
    operator fun invoke(): DeviceInfo = repository.getDeviceInfo()
}
