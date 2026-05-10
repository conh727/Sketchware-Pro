package mod.hey.studios.compiler.kotlin

import com.besome.sketch.beans.BlockBean
import java.nio.CharBuffer

data class KotlinBlockGenerationResult(
    val code: String,
    val unsupportedOpCodes: Set<String>
) {
    val isSupported: Boolean
        get() = unsupportedOpCodes.isEmpty()
}

/**
 * Converts Sketchware block graphs into Kotlin snippets.
 *
 * This generator deliberately supports a conservative subset first. Unsupported blocks are reported
 * to the caller so the legacy Java generator can remain the fallback for complex projects.
 */
object KotlinBlockGenerator {

    private val operatorBlocks = setOf("repeat", "+", "-", "*", "/", "%", ">", "=", "<", "&&", "||", "not")
    private val arithmeticBlocks = setOf("+", "-", "*", "/", "%", ">", "=", "<", "&&", "||")

    @JvmStatic
    fun generate(blocks: List<BlockBean>?): KotlinBlockGenerationResult {
        if (blocks.isNullOrEmpty()) {
            return KotlinBlockGenerationResult("", emptySet())
        }

        val context = GenerationContext(blocks.associateBy { it.id.orEmpty() })
        val code = context.generateBlock(blocks.first(), "")
        return if (context.unsupportedOpCodes.isEmpty()) {
            KotlinBlockGenerationResult(code, emptySet())
        } else {
            KotlinBlockGenerationResult("", context.unsupportedOpCodes)
        }
    }

    @JvmStatic
    fun areAllBlocksSupported(blocks: List<BlockBean>?): Boolean {
        return generate(blocks).isSupported
    }

    private class GenerationContext(
        private val blockMap: Map<String, BlockBean>
    ) {
        val unsupportedOpCodes = linkedSetOf<String>()
        private var moreBlock = ""

        fun generateBlock(bean: BlockBean, parentOpcode: String): String {
            val params = getBlockParams(bean)
            val blockCode = getBlockCode(bean, params)
            var code = if (shouldWrap(bean.opCode.orEmpty(), parentOpcode)) {
                "($blockCode)"
            } else {
                blockCode
            }

            if (bean.nextBlock >= 0) {
                val nextCode = generateBlockById(bean.nextBlock.toString(), moreBlock)
                code += (if (code.isEmpty()) "" else "\n") + nextCode
            }
            return code
        }

        private fun generateBlockById(blockId: String, parentOpcode: String): String {
            val block = blockMap[blockId] ?: return ""
            return generateBlock(block, parentOpcode)
        }

        private fun getBlockParams(bean: BlockBean): List<String> {
            val paramTypes = extractParamsTypes(bean.spec.orEmpty())
            return bean.parameters.mapIndexed { index, rawParam ->
                val paramType = paramTypes.getOrElse(index) { "" }
                val type = getBlockType(bean, index)
                formatParam(rawParam.orEmpty(), paramType, type, bean.opCode.orEmpty())
            }
        }

        private fun formatParam(rawParam: String, paramType: String, type: Int, opcode: String): String {
            val param = getParamValue(rawParam, paramType)
            if (param.startsWith("@")) {
                val nestedCode = generateBlockById(param.substring(1), opcode)
                return if (type == TYPE_STRING && nestedCode.isEmpty()) "\"\"" else nestedCode
            }

            return when (type) {
                TYPE_BOOLEAN -> if (param.isEmpty()) "true" else param
                TYPE_NUMBER -> normalizeNumber(param)
                TYPE_STRING -> "\"${escapeString(param)}\""
                else -> param
            }
        }

        private fun getParamValue(param: String, paramType: String): String {
            return when {
                paramType in widgetParamTypes -> param

                paramType == "%m.color" && param.startsWith("R.color.") -> {
                    "resources.getColor($param)"
                }

                else -> param
            }
        }

        private fun getBlockCode(bean: BlockBean, params: List<String>): String {
            return when (val opcode = bean.opCode.orEmpty()) {
                "getArg" -> "_${bean.spec}"
                "getVar" -> bean.spec.orEmpty()
                "getResStr" -> "getString(R.string.${bean.spec})"
                "setVarBoolean", "setVarInt", "setVarString" -> "${params[0]} = ${params[1]}"
                "increaseInt" -> "${params[0]}++"
                "decreaseInt" -> "${params[0]}--"

                "mapCreateNew" -> "${params[0]} = HashMap<String, Any>()"
                "mapPut" -> "${params[0]}[${params[1]}] = ${params[2]}"
                "mapGet" -> "${params[0]}[${params[1]}].toString()"
                "mapContainKey" -> "${params[0]}.containsKey(${params[1]})"
                "mapRemoveKey" -> "${params[0]}.remove(${params[1]})"
                "mapSize", "lengthList" -> "${params[0]}.size"
                "mapClear", "clearList" -> "${params[0]}.clear()"
                "mapIsEmpty" -> "${params[0]}.isEmpty()"
                "mapGetAllKeys" -> "SketchwareUtil.getAllKeysFromMap(${params[0]}, ${params[1]})"

                "addListInt" -> "${params[1]}.add((${params[0]}).toDouble())"
                "insertListInt" -> "${params[2]}.add((${params[1]}).toInt(), (${params[0]}).toDouble())"
                "getAtListInt" -> "${params[1]}[(${params[0]}).toInt()].toDouble()"
                "indexListInt", "indexListStr" -> "${params[1]}.indexOf(${params[0]})"
                "containListInt", "containListStr" -> "${params[0]}.contains(${params[1]})"
                "addListStr", "addMapToList" -> "${params[1]}.add(${params[0]})"
                "insertListStr" -> "${params[2]}.add((${params[1]}).toInt(), ${params[0]})"
                "getAtListStr" -> "${params[1]}[(${params[0]}).toInt()]"
                "deleteList" -> "${params[1]}.removeAt((${params[0]}).toInt())"

                "forever" -> {
                    val body = stackCode(bean.subStack1)
                    "while (true) {\n${body.indent()}\n}"
                }

                "repeat" -> {
                    val body = stackCode(bean.subStack1)
                    "for (_repeat${bean.id} in 0 until (${params[0]}).toInt()) {\n${body.indent()}\n}"
                }

                "if" -> {
                    val body = stackCode(bean.subStack1)
                    "if (${params[0]}) {\n${body.indent()}\n}"
                }

                "ifElse" -> {
                    val ifBody = stackCode(bean.subStack1)
                    val elseBody = stackCode(bean.subStack2)
                    "if (${params[0]}) {\n${ifBody.indent()}\n} else {\n${elseBody.indent()}\n}"
                }

                "break" -> "break"
                "true", "false" -> opcode
                "not" -> "!${params[0]}"
                "+", "-", "*", "/", "%", ">", "<" -> "${params[0]} $opcode ${params[1]}"
                "=" -> "${params[0]} == ${params[1]}"
                "&&", "||" -> "${params[0]} $opcode ${params[1]}"

                "random" -> "SketchwareUtil.getRandom((${params[0]}).toInt(), (${params[1]}).toInt())"
                "stringLength" -> "${params[0]}.length"
                "stringJoin" -> "${params[0]} + ${params[1]}"
                "stringIndex" -> "${params[1]}.indexOf(${params[0]})"
                "stringLastIndex" -> "${params[1]}.lastIndexOf(${params[0]})"
                "stringSub" -> "${params[0]}.substring((${params[1]}).toInt(), (${params[2]}).toInt())"
                "stringEquals" -> "${params[0]} == ${params[1]}"
                "stringContains" -> "${params[0]}.contains(${params[1]})"
                "stringReplace" -> "${params[0]}.replace(${params[1]}, ${params[2]})"
                "stringReplaceFirst" -> "${params[0]}.replaceFirst(${params[1].regexLiteral()}, ${params[2]})"
                "stringReplaceAll" -> "${params[0]}.replace(${params[1].regexLiteral()}, ${params[2]})"
                "toNumber" -> "(${if (params[0] == "\"\"") "\"0\"" else params[0]}).toDouble()"
                "currentTime" -> "System.currentTimeMillis()"
                "trim" -> "${params[0]}.trim()"
                "toUpperCase" -> "${params[0]}.uppercase()"
                "toLowerCase" -> "${params[0]}.lowercase()"
                "toString" -> "(${params[0]}).toLong().toString()"
                "toStringWithDecimal" -> "(${params[0]}).toString()"
                "toStringFormat" -> "DecimalFormat(${params[1]}).format(${params[0]})"

                "mathGetDip" -> "SketchwareUtil.getDip(applicationContext, (${params[0]}).toInt())"
                "mathGetDisplayWidth" -> "SketchwareUtil.getDisplayWidthPixels(applicationContext)"
                "mathGetDisplayHeight" -> "SketchwareUtil.getDisplayHeightPixels(applicationContext)"
                "mathPi" -> "Math.PI"
                "mathE" -> "Math.E"
                "mathPow" -> "Math.pow(${params[0]}, ${params[1]})"
                "mathMin" -> "Math.min(${params[0]}, ${params[1]})"
                "mathMax" -> "Math.max(${params[0]}, ${params[1]})"
                "mathSqrt" -> "Math.sqrt(${params[0]})"
                "mathAbs" -> "Math.abs(${params[0]})"
                "mathRound" -> "Math.round(${params[0]})"
                "mathCeil" -> "Math.ceil(${params[0]})"
                "mathFloor" -> "Math.floor(${params[0]})"
                "mathSin" -> "Math.sin(${params[0]})"
                "mathCos" -> "Math.cos(${params[0]})"
                "mathTan" -> "Math.tan(${params[0]})"
                "mathAsin" -> "Math.asin(${params[0]})"
                "mathAcos" -> "Math.acos(${params[0]})"
                "mathAtan" -> "Math.atan(${params[0]})"
                "mathExp" -> "Math.exp(${params[0]})"
                "mathLog" -> "Math.log(${params[0]})"
                "mathLog10" -> "Math.log10(${params[0]})"
                "mathToRadian" -> "Math.toRadians(${params[0]})"
                "mathToDegree" -> "Math.toDegrees(${params[0]})"

                "doToast" -> "SketchwareUtil.showMessage(applicationContext, ${params[0]})"
                "setTitle" -> "title = ${params[0]}"
                "setEnable" -> "${params[0]}.isEnabled = ${params[1]}"
                "getEnable" -> "${params[0]}.isEnabled"
                "setText" -> "${params[0]}.text = ${params[1]}"
                "getText" -> "${params[0]}.text.toString()"
                "setHint" -> "${params[0]}.hint = ${params[1]}"
                "setHintTextColor" -> "${params[0]}.setHintTextColor(${params[1]})"
                "setBgColor" -> "${params[0]}.setBackgroundColor(${params[1]})"
                "setTextColor" -> "${params[0]}.setTextColor(${params[1]})"
                "setImage" -> "${params[0]}.setImageResource(R.drawable.${params[1].resourceName()})"
                "setColorFilter" -> "${params[0]}.setColorFilter(${params[1]}, PorterDuff.Mode.MULTIPLY)"
                "setImageFilePath" -> nonEmpty(params[1]) {
                    "if (${params[1]} != \"\") {\n${"${params[0]}.setImageBitmap(FileUtil.decodeSampleBitmapFromPath(${params[1]}, 1024, 1024))".indent()}\n}"
                }
                "requestFocus" -> "${params[0]}.requestFocus()"
                "setVisible" -> "${params[0]}.visibility = View.${params[1]}"
                "setClickable" -> "${params[0]}.isClickable = ${params[1]}"
                "setRotate" -> "${params[0]}.rotation = (${params[1]}).toFloat()"
                "getRotate" -> "${params[0]}.rotation"
                "setAlpha" -> "${params[0]}.alpha = (${params[1]}).toFloat()"
                "getAlpha" -> "${params[0]}.alpha"
                "setTranslationX" -> "${params[0]}.translationX = (${params[1]}).toFloat()"
                "getTranslationX" -> "${params[0]}.translationX"
                "setTranslationY" -> "${params[0]}.translationY = (${params[1]}).toFloat()"
                "getTranslationY" -> "${params[0]}.translationY"
                "setScaleX" -> "${params[0]}.scaleX = (${params[1]}).toFloat()"
                "getScaleX" -> "${params[0]}.scaleX"
                "setScaleY" -> "${params[0]}.scaleY = (${params[1]}).toFloat()"
                "getScaleY" -> "${params[0]}.scaleY"
                "getLocationX" -> "SketchwareUtil.getLocationX(${params[0]})"
                "getLocationY" -> "SketchwareUtil.getLocationY(${params[0]})"
                "setChecked" -> "${params[0]}.isChecked = ${params[1]}"
                "getChecked" -> "${params[0]}.isChecked"
                "seekBarSetProgress" -> "${params[0]}.progress = (${params[1]}).toInt()"
                "seekBarGetProgress" -> "${params[0]}.progress"
                "seekBarSetMax" -> "${params[0]}.max = (${params[1]}).toInt()"
                "seekBarGetMax" -> "${params[0]}.max"
                "progressBarSetIndeterminate" -> "${params[0]}.isIndeterminate = ${params[1]}"
                "intentSetAction" -> "${params[0]}.action = ${intentAction(params[1])}"
                "intentSetData" -> "${params[0]}.data = Uri.parse(${params[1]})"
                "intentSetScreen" -> "${params[0]}.setClass(applicationContext, ${params[1]}::class.java)"
                "intentPutExtra" -> "${params[0]}.putExtra(${params[1]}, ${params[2]})"
                "intentSetFlags" -> "${params[0]}.flags = Intent.FLAG_ACTIVITY_${params[1]}"
                "intentGetString" -> "intent.getStringExtra(${params[0]})"
                "startActivity" -> "startActivity(${params[0]})"
                "finishActivity" -> "finish()"

                "fileSetFileName" -> "${params[0]} = getSharedPreferences(${params[1]}, Activity.MODE_PRIVATE)"
                "fileGetData" -> "${params[0]}.getString(${params[1]}, \"\")"
                "fileSetData" -> "${params[0]}.edit().putString(${params[1]}, ${params[2]}).apply()"
                "fileRemoveData" -> "${params[0]}.edit().remove(${params[1]}).apply()"

                "calendarGetNow" -> "${params[0]} = Calendar.getInstance()"
                "calendarAdd" -> "${params[0]}.add(Calendar.${params[1]}, (${params[2]}).toInt())"
                "calendarSet" -> "${params[0]}.set(Calendar.${params[1]}, (${params[2]}).toInt())"
                "calendarFormat" -> "SimpleDateFormat(${if (params[1] != "\"\"") params[1] else "\"yyyy/MM/dd hh:mm:ss\""}).format(${params[0]}.time)"
                "calendarDiff" -> "(${params[0]}.timeInMillis - ${params[1]}.timeInMillis)"
                "calendarGetTime" -> "${params[0]}.timeInMillis"
                "calendarSetTime" -> "${params[0]}.timeInMillis = (${params[1]}).toLong()"

                "fileutilread" -> nonEmpty(params[0]) { "FileUtil.readFile(${params[0]})" }
                "fileutilwrite" -> nonEmpty(params[0]) { "FileUtil.writeFile(${params[1]}, ${params[0]})" }
                "fileutilcopy" -> nonEmpty(params[0], params[1]) { "FileUtil.copyFile(${params[0]}, ${params[1]})" }
                "fileutilmove" -> nonEmpty(params[0], params[1]) { "FileUtil.moveFile(${params[0]}, ${params[1]})" }
                "fileutildelete" -> nonEmpty(params[0]) { "FileUtil.deleteFile(${params[0]})" }
                "fileutilisexist" -> nonEmpty(params[0]) { "FileUtil.isExistFile(${params[0]})" }
                "fileutilmakedir" -> nonEmpty(params[0]) { "FileUtil.makeDir(${params[0]})" }
                "fileutillistdir" -> nonEmpty(params[0]) { "FileUtil.listDir(${params[0]}, ${params[1]})" }
                "fileutilisdir" -> nonEmpty(params[0]) { "FileUtil.isDirectory(${params[0]})" }
                "fileutilisfile" -> nonEmpty(params[0]) { "FileUtil.isFile(${params[0]})" }
                "fileutillength" -> nonEmpty(params[0]) { "FileUtil.getFileLength(${params[0]})" }
                "fileutilStartsWith" -> nonEmpty(params[0]) { "${params[0]}.startsWith(${params[1]})" }
                "fileutilEndsWith" -> nonEmpty(params[0]) { "${params[0]}.endsWith(${params[1]})" }
                "fileutilGetLastSegmentPath" -> nonEmpty(params[0]) { "Uri.parse(${params[0]}).lastPathSegment" }

                "requestnetworkSetParams" -> "${params[0]}.setParams(${params[1]}, RequestNetworkController.${params[2]})"
                "requestnetworkSetHeaders" -> "${params[0]}.setHeaders(${params[1]})"
                "requestnetworkStartRequestNetwork" -> "${params[0]}.startRequestNetwork(RequestNetworkController.${params[1]}, ${params[2]}, ${params[3]}, _${params[0]}_request_listener)"

                else -> {
                    unsupportedOpCodes.add(opcode)
                    ""
                }
            }
        }

        private fun stackCode(blockId: Int): String {
            return if (blockId >= 0) generateBlockById(blockId.toString(), "") else ""
        }

        private fun shouldWrap(opcode: String, parentOpcode: String): Boolean {
            return parentOpcode in operatorBlocks && opcode in arithmeticBlocks
        }

        private fun extractParamsTypes(input: String): List<String> {
            return Regex("%\\w+(?:\\.\\w+)?|%\\w")
                .findAll(input)
                .map { it.value.lowercase() }
                .toList()
        }

        private fun getBlockType(blockBean: BlockBean, parameterIndex: Int): Int {
            val paramClassInfo = blockBean.getParamClassInfo()[parameterIndex]
            return when {
                paramClassInfo.b("boolean") -> TYPE_BOOLEAN
                paramClassInfo.b("double") -> TYPE_NUMBER
                paramClassInfo.b("String") -> TYPE_STRING
                else -> TYPE_OTHER
            }
        }
    }

    private fun normalizeNumber(param: String): String {
        if (param.isEmpty()) {
            return "0.0"
        }
        return param.toDoubleOrNull()?.let {
            if (param.contains(".")) param else "$param.0"
        } ?: param
    }

    private fun escapeString(input: String): String {
        val escapedString = StringBuilder(4096)
        val charBuffer = CharBuffer.wrap(input)
        var index = 0
        while (index < charBuffer.length) {
            var currentChar = charBuffer[index]
            when (currentChar) {
                '"' -> escapedString.append("\\\"")
                '\\' -> {
                    if (index < charBuffer.length - 1) {
                        val nextIndex = index + 1
                        currentChar = charBuffer[nextIndex]
                        if (currentChar != 'n' && currentChar != 't') {
                            escapedString.append("\\\\")
                        } else {
                            escapedString.append("\\").append(currentChar)
                            index = nextIndex
                        }
                    } else {
                        escapedString.append("\\\\")
                    }
                }

                '\n' -> escapedString.append("\\n")
                else -> escapedString.append(currentChar)
            }
            index++
        }
        return escapedString.toString()
    }

    private fun String.indent(): String {
        return if (isEmpty()) "" else lineSequence().joinToString("\n") { "    $it" }
    }

    private fun String.regexLiteral(): String {
        return "$this.toRegex()"
    }

    private fun String.resourceName(): String {
        return trim()
            .removeSurrounding("\"")
            .replace(".9", "")
            .lowercase()
    }

    private fun intentAction(action: String): String {
        return if (action == "\"\"") "\"\"" else "Intent.$action"
    }

    private inline fun nonEmpty(vararg params: String, block: () -> String): String {
        return if (params.all { it != "\"\"" }) block() else ""
    }

    private val widgetParamTypes = setOf(
        "%m.view",
        "%m.layout",
        "%m.textview",
        "%m.button",
        "%m.edittext",
        "%m.imageview",
        "%m.recyclerview",
        "%m.listview",
        "%m.gridview",
        "%m.cardview",
        "%m.viewpager",
        "%m.webview",
        "%m.videoview",
        "%m.progressbar",
        "%m.seekbar",
        "%m.switch",
        "%m.checkbox",
        "%m.spinner",
        "%m.tablayout",
        "%m.bottomnavigation",
        "%m.adview",
        "%m.swiperefreshlayout",
        "%m.textinputlayout",
        "%m.ratingbar",
        "%m.datepicker",
        "%m.otpview",
        "%m.lottie",
        "%m.badgeview",
        "%m.codeview",
        "%m.patternview",
        "%m.signinbutton",
        "%m.youtubeview"
    )

    private const val TYPE_BOOLEAN = 0
    private const val TYPE_NUMBER = 1
    private const val TYPE_STRING = 2
    private const val TYPE_OTHER = 3
}
