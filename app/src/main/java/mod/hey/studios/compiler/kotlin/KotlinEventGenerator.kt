package mod.hey.studios.compiler.kotlin

/**
 * Kotlin event code generator for user projects.
 *
 * The legacy [a.a.a.Hx] generator still emits Java because block code is Java today. This class is
 * intentionally isolated so Kotlin event support can be expanded listener by listener while keeping
 * existing Java builds stable.
 */
object KotlinEventGenerator {

    @JvmStatic
    fun isSupportedEvent(eventName: String): Boolean {
        return eventName in supportedEvents
    }

    @JvmStatic
    fun isSupportedListener(listenerName: String): Boolean {
        return listenerName in supportedListeners
    }

    @JvmStatic
    fun generateEventCode(targetId: String, eventName: String, eventLogic: String): String {
        val logic = body(eventLogic)
        return when (eventName) {
            "onClick" -> """
                override fun onClick(_view: View) {
                    $logic
                }
            """.trimIndent()

            "onBackPressed",
            "onStart",
            "onStop",
            "onDestroy",
            "onResume",
            "onPause" -> KotlinLifecycleEventGenerator.generateActivityLifecycleMethod(eventName, eventLogic)

            "onPostCreate" -> """
                override fun onPostCreate(_savedInstanceState: Bundle?) {
                    super.onPostCreate(_savedInstanceState)
                    $logic
                }
            """.trimIndent()

            "onCheckedChange" -> """
                override fun onCheckedChanged(_param1: CompoundButton, _param2: Boolean) {
                    val _isChecked = _param2
                    $logic
                }
            """.trimIndent()

            "onItemSelected" -> """
                override fun onItemSelected(_param1: AdapterView<*>?, _param2: View?, _param3: Int, _param4: Long) {
                    val _position = _param3
                    $logic
                }
            """.trimIndent()

            "onNothingSelected" -> """
                override fun onNothingSelected(_param1: AdapterView<*>?) {
                    $logic
                }
            """.trimIndent()

            "onItemClicked" -> """
                override fun onItemClick(_param1: AdapterView<*>?, _param2: View?, _param3: Int, _param4: Long) {
                    val _position = _param3
                    $logic
                }
            """.trimIndent()

            "onItemLongClicked" -> """
                override fun onItemLongClick(_param1: AdapterView<*>?, _param2: View?, _param3: Int, _param4: Long): Boolean {
                    val _position = _param3
                    $logic
                    return true
                }
            """.trimIndent()

            "beforeTextChanged" -> """
                override fun beforeTextChanged(_param1: CharSequence?, _param2: Int, _param3: Int, _param4: Int) {
                    $logic
                }
            """.trimIndent()

            "onTextChanged" -> """
                override fun onTextChanged(_param1: CharSequence?, _param2: Int, _param3: Int, _param4: Int) {
                    val _charSeq = _param1.toString()
                    $logic
                }
            """.trimIndent()

            "afterTextChanged" -> """
                override fun afterTextChanged(_param1: Editable?) {
                    $logic
                }
            """.trimIndent()

            "onProgressChanged" -> """
                override fun onProgressChanged(_param1: SeekBar?, _param2: Int, _param3: Boolean) {
                    val _progressValue = _param2
                    $logic
                }
            """.trimIndent()

            "onStartTrackingTouch" -> """
                override fun onStartTrackingTouch(_param1: SeekBar?) {
                    $logic
                }
            """.trimIndent()

            "onStopTrackingTouch" -> """
                override fun onStopTrackingTouch(_param1: SeekBar?) {
                    $logic
                }
            """.trimIndent()

            "onDateChange" -> """
                override fun onSelectedDayChange(_param1: CalendarView?, _param2: Int, _param3: Int, _param4: Int) {
                    val _year = _param2
                    val _month = _param3
                    val _day = _param4
                    $logic
                }
            """.trimIndent()

            "onResponse" -> """
                override fun onResponse(_param1: String, _param2: String, _param3: HashMap<String, Any>) {
                    val _tag = _param1
                    val _response = _param2
                    val _responseHeaders = _param3
                    $logic
                }
            """.trimIndent()

            "onErrorResponse" -> """
                override fun onErrorResponse(_param1: String, _param2: String) {
                    val _tag = _param1
                    val _message = _param2
                    $logic
                }
            """.trimIndent()

            "onChildAdded",
            "onChildChanged",
            "onChildRemoved" -> """
                override fun $eventName(_param1: DataSnapshot, _param2: String?) {
                    val _childKey = _param1.key
                    val _childValue = _param1.value as? HashMap<String, Any>
                    $logic
                }
            """.trimIndent()

            "onChildMoved" -> """
                override fun onChildMoved(_param1: DataSnapshot, _param2: String?) {
                    $logic
                }
            """.trimIndent()

            "onCancelled" -> """
                override fun onCancelled(_param1: DatabaseError) {
                    val _errorCode = _param1.code
                    val _errorMessage = _param1.message
                    $logic
                }
            """.trimIndent()

            "onUploadProgress",
            "onDownloadProgress" -> """
                override fun onProgress(_param1: UploadTask.TaskSnapshot) {
                    val _progressValue = 100.0 * _param1.bytesTransferred / _param1.totalByteCount
                    $logic
                }
            """.trimIndent()

            "onFailure" -> """
                override fun onFailure(_param1: Exception) {
                    val _message = _param1.message
                    $logic
                }
            """.trimIndent()

            "onLocationChanged" -> """
                override fun onLocationChanged(_param1: Location) {
                    val _lat = _param1.latitude
                    val _lng = _param1.longitude
                    val _acc = _param1.accuracy.toDouble()
                    $logic
                }
            """.trimIndent()

            else -> ""
        }
    }

    @JvmStatic
    fun generateListenerCode(listenerName: String, componentName: String, eventLogic: String): String {
        return when (listenerName) {
            "onClickListener" -> """
                $componentName.setOnClickListener(object : View.OnClickListener {
                    $eventLogic
                })
            """.trimIndent()

            "onTextChangedListener" -> """
                $componentName.addTextChangedListener(object : TextWatcher {
                    $eventLogic
                })
            """.trimIndent()

            "onCheckChangedListener" -> """
                $componentName.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
                    $eventLogic
                })
            """.trimIndent()

            "onItemSelectedListener" -> """
                $componentName.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    $eventLogic
                }
            """.trimIndent()

            "onItemClickListener" -> """
                $componentName.onItemClickListener = object : AdapterView.OnItemClickListener {
                    $eventLogic
                }
            """.trimIndent()

            "onItemLongClickListener" -> """
                $componentName.onItemLongClickListener = object : AdapterView.OnItemLongClickListener {
                    $eventLogic
                }
            """.trimIndent()

            "onSeekBarChangeListener" -> """
                $componentName.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    $eventLogic
                })
            """.trimIndent()

            "onDateChangeListener" -> """
                $componentName.setOnDateChangeListener(object : CalendarView.OnDateChangeListener {
                    $eventLogic
                })
            """.trimIndent()

            "requestListener" -> {
                val fieldName = listenerFieldName(componentName, "_request_listener")
                """
                    $fieldName = object : RequestNetwork.RequestListener {
                        $eventLogic
                    }
                """.trimIndent()
            }

            "childEventListener" -> {
                val fieldName = listenerFieldName(componentName, "_child_listener")
                """
                    $fieldName = object : ChildEventListener {
                        $eventLogic
                    }
                    $componentName.addChildEventListener($fieldName)
                """.trimIndent()
            }

            "locationListener" -> {
                val fieldName = listenerFieldName(componentName, "_location_listener")
                """
                    $fieldName = object : LocationListener {
                        $eventLogic
                    }
                """.trimIndent()
            }

            else -> ""
        }
    }

    private val supportedEvents = setOf(
        "onClick",
        "onBackPressed",
        "onPostCreate",
        "onStart",
        "onStop",
        "onDestroy",
        "onResume",
        "onPause",
        "onCheckedChange",
        "onItemSelected",
        "onNothingSelected",
        "onItemClicked",
        "onItemLongClicked",
        "beforeTextChanged",
        "onTextChanged",
        "afterTextChanged",
        "onProgressChanged",
        "onStartTrackingTouch",
        "onStopTrackingTouch",
        "onDateChange",
        "onResponse",
        "onErrorResponse",
        "onChildAdded",
        "onChildChanged",
        "onChildRemoved",
        "onChildMoved",
        "onCancelled",
        "onUploadProgress",
        "onDownloadProgress",
        "onFailure",
        "onLocationChanged"
    )

    private val supportedListeners = setOf(
        "onClickListener",
        "onTextChangedListener",
        "onCheckChangedListener",
        "onItemSelectedListener",
        "onItemClickListener",
        "onItemLongClickListener",
        "onSeekBarChangeListener",
        "onDateChangeListener",
        "requestListener",
        "childEventListener",
        "locationListener"
    )

    private fun body(eventLogic: String): String {
        val logic = eventLogic.trim()
        return if (logic.isEmpty()) "" else logic.prependIndent("    ").trimStart()
    }

    private fun listenerFieldName(componentName: String, suffix: String): String {
        return "_" + componentName.removePrefix("binding.").replace(".", "_") + suffix
    }
}
