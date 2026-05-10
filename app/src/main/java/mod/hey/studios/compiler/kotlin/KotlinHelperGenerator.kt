package mod.hey.studios.compiler.kotlin

object KotlinHelperGenerator {

    @JvmStatic
    fun generateSketchwareUtil(packageName: String, material3Enabled: Boolean): String {
        val materialImport = if (material3Enabled) {
            "import com.google.android.material.color.MaterialColors"
        } else {
            ""
        }
        val materialMethod = if (material3Enabled) {
            """

                @JvmStatic
                fun getMaterialColor(context: Context, resourceId: Int): Int {
                    return MaterialColors.getColor(context, resourceId, "getMaterialColor")
                }
            """.trimIndent()
        } else {
            ""
        }

        return """
            package $packageName

            import android.app.Activity
            import android.app.ActivityNotFoundException
            import android.content.Context
            import android.content.Intent
            import android.graphics.drawable.GradientDrawable
            import android.net.ConnectivityManager
            import android.net.Uri
            import android.util.SparseBooleanArray
            import android.util.TypedValue
            import android.view.Gravity
            import android.view.View
            import android.view.inputmethod.InputMethodManager
            import android.widget.ListView
            import android.widget.TextView
            import android.widget.Toast
            import java.io.ByteArrayOutputStream
            import java.io.File
            import java.io.IOException
            import java.io.InputStream
            import java.util.ArrayList
            import java.util.HashMap
            import java.util.Random
            $materialImport

            object SketchwareUtil {

                @JvmField
                var TOP = 1

                @JvmField
                var CENTER = 2

                @JvmField
                var BOTTOM = 3

                @JvmStatic
                fun CustomToast(
                    context: Context,
                    message: String,
                    textColor: Int,
                    textSize: Int,
                    bgColor: Int,
                    radius: Int,
                    gravity: Int
                ) {
                    val toast = Toast.makeText(context, message, Toast.LENGTH_SHORT)
                    val view = toast.view ?: return
                    val textView = view.findViewById<TextView>(android.R.id.message)
                    textView.textSize = textSize.toFloat()
                    textView.setTextColor(textColor)
                    textView.gravity = Gravity.CENTER

                    val gradientDrawable = GradientDrawable()
                    gradientDrawable.setColor(bgColor)
                    gradientDrawable.cornerRadius = radius.toFloat()
                    view.background = gradientDrawable
                    view.setPadding(15, 10, 15, 10)
                    view.elevation = 10f

                    when (gravity) {
                        TOP -> toast.setGravity(Gravity.TOP, 0, 150)
                        CENTER -> toast.setGravity(Gravity.CENTER, 0, 0)
                        BOTTOM -> toast.setGravity(Gravity.BOTTOM, 0, 150)
                    }
                    toast.show()
                }

                @JvmStatic
                fun CustomToastWithIcon(
                    context: Context,
                    message: String,
                    textColor: Int,
                    textSize: Int,
                    bgColor: Int,
                    radius: Int,
                    gravity: Int,
                    icon: Int
                ) {
                    val toast = Toast.makeText(context, message, Toast.LENGTH_SHORT)
                    val view = toast.view ?: return
                    val textView = view.findViewById<TextView>(android.R.id.message)
                    textView.textSize = textSize.toFloat()
                    textView.setTextColor(textColor)
                    textView.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0)
                    textView.gravity = Gravity.CENTER
                    textView.compoundDrawablePadding = 10

                    val gradientDrawable = GradientDrawable()
                    gradientDrawable.setColor(bgColor)
                    gradientDrawable.cornerRadius = radius.toFloat()
                    view.background = gradientDrawable
                    view.setPadding(10, 10, 10, 10)
                    view.elevation = 10f

                    when (gravity) {
                        TOP -> toast.setGravity(Gravity.TOP, 0, 150)
                        CENTER -> toast.setGravity(Gravity.CENTER, 0, 0)
                        BOTTOM -> toast.setGravity(Gravity.BOTTOM, 0, 150)
                    }
                    toast.show()
                }

                @JvmStatic
                fun sortListMap(
                    listMap: ArrayList<HashMap<String, Any>>,
                    key: String,
                    isNumber: Boolean,
                    ascending: Boolean
                ) {
                    listMap.sortWith { first, second ->
                        if (isNumber) {
                            val firstValue = first[key].toString().toInt()
                            val secondValue = second[key].toString().toInt()
                            if (ascending) {
                                firstValue.compareTo(secondValue)
                            } else {
                                secondValue.compareTo(firstValue)
                            }
                        } else {
                            val firstValue = first[key].toString()
                            val secondValue = second[key].toString()
                            if (ascending) {
                                firstValue.compareTo(secondValue)
                            } else {
                                secondValue.compareTo(firstValue)
                            }
                        }
                    }
                }

                @JvmStatic
                fun CropImage(activity: Activity, path: String, requestCode: Int) {
                    try {
                        val intent = Intent("com.android.camera.action.CROP")
                        val file = File(path)
                        val contentUri = Uri.fromFile(file)
                        intent.setDataAndType(contentUri, "image/*")
                        intent.putExtra("crop", "true")
                        intent.putExtra("aspectX", 1)
                        intent.putExtra("aspectY", 1)
                        intent.putExtra("outputX", 280)
                        intent.putExtra("outputY", 280)
                        intent.putExtra("return-data", false)
                        activity.startActivityForResult(intent, requestCode)
                    } catch (exception: ActivityNotFoundException) {
                        Toast.makeText(activity, "Your device doesn't support the crop action!", Toast.LENGTH_SHORT).show()
                    }
                }

                @JvmStatic
                fun isConnected(context: Context): Boolean {
                    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                    val activeNetworkInfo = connectivityManager.activeNetworkInfo
                    return activeNetworkInfo != null && activeNetworkInfo.isConnected
                }

                @JvmStatic
                fun copyFromInputStream(inputStream: InputStream): String {
                    val outputStream = ByteArrayOutputStream()
                    val buffer = ByteArray(1024)
                    try {
                        while (true) {
                            val read = inputStream.read(buffer)
                            if (read == -1) {
                                break
                            }
                            outputStream.write(buffer, 0, read)
                        }
                        outputStream.close()
                        inputStream.close()
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                    return outputStream.toString()
                }

                @JvmStatic
                fun hideKeyboard(context: Context) {
                    val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    inputMethodManager.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
                }

                @JvmStatic
                fun showKeyboard(context: Context) {
                    val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
                }

                @JvmStatic
                fun showMessage(context: Context, message: String) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }

                $materialMethod

                @JvmStatic
                fun getLocationX(view: View): Int {
                    val location = IntArray(2)
                    view.getLocationInWindow(location)
                    return location[0]
                }

                @JvmStatic
                fun getLocationY(view: View): Int {
                    val location = IntArray(2)
                    view.getLocationInWindow(location)
                    return location[1]
                }

                @JvmStatic
                fun getRandom(min: Int, max: Int): Int {
                    return Random().nextInt(max - min + 1) + min
                }

                @JvmStatic
                fun getCheckedItemPositionsToArray(list: ListView): ArrayList<Double> {
                    val result = ArrayList<Double>()
                    val checkedPositions: SparseBooleanArray = list.checkedItemPositions
                    for (index in 0 until checkedPositions.size()) {
                        if (checkedPositions.valueAt(index)) {
                            result.add(checkedPositions.keyAt(index).toDouble())
                        }
                    }
                    return result
                }

                @JvmStatic
                fun getDip(context: Context, input: Int): Float {
                    return TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        input.toFloat(),
                        context.resources.displayMetrics
                    )
                }

                @JvmStatic
                fun getDisplayWidthPixels(context: Context): Int {
                    return context.resources.displayMetrics.widthPixels
                }

                @JvmStatic
                fun getDisplayHeightPixels(context: Context): Int {
                    return context.resources.displayMetrics.heightPixels
                }

                @JvmStatic
                fun getAllKeysFromMap(map: Map<String, Any>?, output: ArrayList<String>?) {
                    if (output == null) {
                        return
                    }
                    output.clear()
                    if (map.isNullOrEmpty()) {
                        return
                    }
                    for (entry in map.entries) {
                        output.add(entry.key)
                    }
                }
            }

            """.trimIndent()
    }

    @JvmStatic
    fun generateFileUtil(packageName: String): String {
        return """
            package $packageName

            import android.content.ContentUris
            import android.content.Context
            import android.database.Cursor
            import android.graphics.Bitmap
            import android.graphics.BitmapFactory
            import android.graphics.Canvas
            import android.graphics.ColorMatrix
            import android.graphics.ColorMatrixColorFilter
            import android.graphics.LightingColorFilter
            import android.graphics.Matrix
            import android.graphics.Paint
            import android.graphics.PorterDuff
            import android.graphics.PorterDuffXfermode
            import android.graphics.Rect
            import android.graphics.RectF
            import android.media.ExifInterface
            import android.net.Uri
            import android.os.Build
            import android.os.Environment
            import android.provider.DocumentsContract
            import android.provider.MediaStore
            import java.io.File
            import java.io.FileInputStream
            import java.io.FileOutputStream
            import java.io.FileReader
            import java.io.FileWriter
            import java.io.IOException
            import java.net.URLDecoder
            import java.text.SimpleDateFormat
            import java.util.ArrayList
            import java.util.Date
            import kotlin.math.max
            import kotlin.math.roundToInt

            object FileUtil {

                private fun createNewFile(path: String) {
                    val lastSeparator = path.lastIndexOf(File.separator)
                    if (lastSeparator > 0) {
                        makeDir(path.substring(0, lastSeparator))
                    }
                    val file = File(path)
                    try {
                        if (!file.exists()) {
                            file.createNewFile()
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                }

                @JvmStatic
                fun readFile(path: String): String {
                    createNewFile(path)
                    val builder = StringBuilder()
                    try {
                        FileReader(File(path)).use { reader ->
                            val buffer = CharArray(1024)
                            while (true) {
                                val length = reader.read(buffer)
                                if (length <= 0) {
                                    break
                                }
                                builder.append(buffer, 0, length)
                            }
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                    return builder.toString()
                }

                @JvmStatic
                fun writeFile(path: String, content: String) {
                    createNewFile(path)
                    try {
                        FileWriter(File(path), false).use { writer ->
                            writer.write(content)
                            writer.flush()
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                }

                @JvmStatic
                fun copyFile(sourcePath: String, destPath: String) {
                    if (!isExistFile(sourcePath)) {
                        return
                    }
                    createNewFile(destPath)
                    try {
                        FileInputStream(sourcePath).use { input ->
                            FileOutputStream(destPath, false).use { output ->
                                input.copyTo(output)
                            }
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                }

                @JvmStatic
                fun copyDir(oldPath: String, newPath: String) {
                    val oldFile = File(oldPath)
                    val newFile = File(newPath)
                    if (!newFile.exists()) {
                        newFile.mkdirs()
                    }
                    oldFile.listFiles()?.forEach { file ->
                        if (file.isFile) {
                            copyFile(file.path, newPath + "/" + file.name)
                        } else if (file.isDirectory) {
                            copyDir(file.path, newPath + "/" + file.name)
                        }
                    }
                }

                @JvmStatic
                fun moveFile(sourcePath: String, destPath: String) {
                    copyFile(sourcePath, destPath)
                    deleteFile(sourcePath)
                }

                @JvmStatic
                fun deleteFile(path: String) {
                    val file = File(path)
                    if (!file.exists()) {
                        return
                    }
                    if (file.isFile) {
                        file.delete()
                        return
                    }
                    file.listFiles()?.forEach { child ->
                        if (child.isDirectory) {
                            deleteFile(child.absolutePath)
                        } else if (child.isFile) {
                            child.delete()
                        }
                    }
                    file.delete()
                }

                @JvmStatic
                fun isExistFile(path: String): Boolean {
                    return File(path).exists()
                }

                @JvmStatic
                fun makeDir(path: String) {
                    if (path.isEmpty()) {
                        return
                    }
                    val file = File(path)
                    if (!file.exists()) {
                        file.mkdirs()
                    }
                }

                @JvmStatic
                fun listDir(path: String, list: ArrayList<String>) {
                    list.clear()
                    val dir = File(path)
                    if (!dir.exists() || !dir.isDirectory) {
                        return
                    }
                    dir.listFiles()?.forEach { file ->
                        list.add(file.absolutePath)
                    }
                }

                @JvmStatic
                fun isDirectory(path: String): Boolean {
                    return File(path).isDirectory
                }

                @JvmStatic
                fun isFile(path: String): Boolean {
                    return File(path).isFile
                }

                @JvmStatic
                fun getFileLength(path: String): Long {
                    return File(path).length()
                }

                @JvmStatic
                fun getExternalStorageDir(): String {
                    return Environment.getExternalStorageDirectory().absolutePath
                }

                @JvmStatic
                fun getPackageDataDir(context: Context): String {
                    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        context.dataDir.absolutePath
                    } else {
                        context.filesDir.parentFile?.absolutePath.orEmpty()
                    }
                }

                @JvmStatic
                fun getPublicDir(type: String): String {
                    return Environment.getExternalStoragePublicDirectory(type).absolutePath
                }

                @JvmStatic
                fun convertUriToFilePath(context: Context, uri: Uri): String {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && DocumentsContract.isDocumentUri(context, uri)) {
                            if (isExternalStorageDocument(uri)) {
                                val split = DocumentsContract.getDocumentId(uri).split(":")
                                if (split.firstOrNull().equals("primary", ignoreCase = true) && split.size > 1) {
                                    return getExternalStorageDir() + "/" + split[1]
                                }
                            } else if (isDownloadsDocument(uri)) {
                                val id = DocumentsContract.getDocumentId(uri)
                                if (id.startsWith("raw:")) {
                                    return id.removePrefix("raw:")
                                }
                                val contentUri = ContentUris.withAppendedId(
                                    Uri.parse("content://downloads/public_downloads"),
                                    id.toLongOrNull() ?: return uri.path.orEmpty()
                                )
                                return getDataColumn(context, contentUri, null, null)
                            } else if (isMediaDocument(uri)) {
                                val split = DocumentsContract.getDocumentId(uri).split(":")
                                val type = split.firstOrNull().orEmpty()
                                val contentUri = when (type) {
                                    "image" -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                                    "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                                    "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                                    else -> null
                                }
                                if (contentUri != null && split.size > 1) {
                                    return getDataColumn(context, contentUri, "_id=?", arrayOf(split[1]))
                                }
                            }
                        } else if (uri.scheme.equals("content", ignoreCase = true)) {
                            return if (uri.authority == "com.google.android.apps.photos.content") {
                                uri.lastPathSegment.orEmpty()
                            } else {
                                getDataColumn(context, uri, null, null)
                            }
                        } else if (uri.scheme.equals("file", ignoreCase = true)) {
                            return uri.path.orEmpty()
                        }
                    } catch (exception: Exception) {
                        exception.printStackTrace()
                    }
                    return uri.path.orEmpty()
                }

                private fun getDataColumn(
                    context: Context,
                    uri: Uri,
                    selection: String?,
                    selectionArgs: Array<String>?
                ): String {
                    val projection = arrayOf(MediaStore.Images.Media.DATA)
                    var cursor: Cursor? = null
                    return try {
                        cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, null)
                        if (cursor != null && cursor.moveToFirst()) {
                            val index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                            cursor.getString(index)
                        } else {
                            ""
                        }
                    } catch (exception: Exception) {
                        exception.printStackTrace()
                        ""
                    } finally {
                        cursor?.close()
                    }
                }

                private fun isExternalStorageDocument(uri: Uri): Boolean {
                    return uri.authority == "com.android.externalstorage.documents"
                }

                private fun isDownloadsDocument(uri: Uri): Boolean {
                    return uri.authority == "com.android.providers.downloads.documents"
                }

                private fun isMediaDocument(uri: Uri): Boolean {
                    return uri.authority == "com.android.providers.media.documents"
                }

                private fun saveBitmap(bitmap: Bitmap, destPath: String) {
                    createNewFile(destPath)
                    try {
                        FileOutputStream(destPath).use { output ->
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                    }
                }

                @JvmStatic
                fun getScaledBitmap(path: String, max: Int): Bitmap {
                    val source = BitmapFactory.decodeFile(path)
                    val width = source.width
                    val height = source.height
                    val rate = max.toFloat() / max(width, height).toFloat()
                    return Bitmap.createScaledBitmap(source, (width * rate).roundToInt(), (height * rate).roundToInt(), true)
                }

                @JvmStatic
                fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
                    val height = options.outHeight
                    val width = options.outWidth
                    var inSampleSize = 1
                    if (height > reqHeight || width > reqWidth) {
                        val halfHeight = height / 2
                        val halfWidth = width / 2
                        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                            inSampleSize *= 2
                        }
                    }
                    return inSampleSize
                }

                @JvmStatic
                fun decodeSampleBitmapFromPath(path: String, reqWidth: Int, reqHeight: Int): Bitmap {
                    val options = BitmapFactory.Options()
                    options.inJustDecodeBounds = true
                    BitmapFactory.decodeFile(path, options)
                    options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
                    options.inJustDecodeBounds = false
                    return BitmapFactory.decodeFile(path, options)
                }

                @JvmStatic
                fun resizeBitmapFileRetainRatio(fromPath: String, destPath: String, max: Int) {
                    saveBitmap(getScaledBitmap(fromPath, max), destPath)
                }

                @JvmStatic
                fun resizeBitmapFileToSquare(fromPath: String, destPath: String, max: Int) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val output = Bitmap.createScaledBitmap(source, max, max, true)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun resizeBitmapFileToCircle(fromPath: String, destPath: String) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val size = kotlin.math.min(source.width, source.height)
                    val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(output)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                    val rect = Rect(0, 0, size, size)
                    canvas.drawOval(RectF(rect), paint)
                    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                    canvas.drawBitmap(source, rect, rect, paint)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun resizeBitmapFileWithRoundedBorder(fromPath: String, destPath: String, pixels: Int) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(output)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                    val rect = Rect(0, 0, source.width, source.height)
                    val rectF = RectF(rect)
                    canvas.drawRoundRect(rectF, pixels.toFloat(), pixels.toFloat(), paint)
                    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                    canvas.drawBitmap(source, rect, rect, paint)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun cropBitmapFileFromCenter(fromPath: String, destPath: String, width: Int, height: Int) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val x = ((source.width - width) / 2).coerceAtLeast(0)
                    val y = ((source.height - height) / 2).coerceAtLeast(0)
                    val cropWidth = width.coerceAtMost(source.width - x)
                    val cropHeight = height.coerceAtMost(source.height - y)
                    saveBitmap(Bitmap.createBitmap(source, x, y, cropWidth, cropHeight), destPath)
                }

                @JvmStatic
                fun rotateBitmapFile(fromPath: String, destPath: String, angle: Float) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val matrix = Matrix()
                    matrix.postRotate(angle)
                    saveBitmap(Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true), destPath)
                }

                @JvmStatic
                fun scaleBitmapFile(fromPath: String, destPath: String, x: Float, y: Float) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val matrix = Matrix()
                    matrix.postScale(x, y)
                    saveBitmap(Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true), destPath)
                }

                @JvmStatic
                fun skewBitmapFile(fromPath: String, destPath: String, x: Float, y: Float) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val matrix = Matrix()
                    matrix.postSkew(x, y)
                    saveBitmap(Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true), destPath)
                }

                @JvmStatic
                fun setBitmapFileColorFilter(fromPath: String, destPath: String, color: Int) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(output)
                    val paint = Paint()
                    paint.colorFilter = LightingColorFilter(color, 1)
                    canvas.drawBitmap(source, 0f, 0f, paint)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun setBitmapFileBrightness(fromPath: String, destPath: String, brightness: Float) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(output)
                    val paint = Paint()
                    val matrix = ColorMatrix(floatArrayOf(
                        1f, 0f, 0f, 0f, brightness,
                        0f, 1f, 0f, 0f, brightness,
                        0f, 0f, 1f, 0f, brightness,
                        0f, 0f, 0f, 1f, 0f
                    ))
                    paint.colorFilter = ColorMatrixColorFilter(matrix)
                    canvas.drawBitmap(source, 0f, 0f, paint)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun setBitmapFileContrast(fromPath: String, destPath: String, contrast: Float) {
                    val source = BitmapFactory.decodeFile(fromPath)
                    val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(output)
                    val paint = Paint()
                    val scale = contrast + 1f
                    val translate = (-0.5f * scale + 0.5f) * 255f
                    val matrix = ColorMatrix(floatArrayOf(
                        scale, 0f, 0f, 0f, translate,
                        0f, scale, 0f, 0f, translate,
                        0f, 0f, scale, 0f, translate,
                        0f, 0f, 0f, 1f, 0f
                    ))
                    paint.colorFilter = ColorMatrixColorFilter(matrix)
                    canvas.drawBitmap(source, 0f, 0f, paint)
                    saveBitmap(output, destPath)
                }

                @JvmStatic
                fun getJpegRotate(filePath: String): Int {
                    return try {
                        when (ExifInterface(filePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270
                            else -> 0
                        }
                    } catch (exception: IOException) {
                        exception.printStackTrace()
                        0
                    }
                }

                @JvmStatic
                fun createNewPictureFile(context: Context): File {
                    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
                    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                    return File.createTempFile("IMG_" + timeStamp + "_", ".jpg", storageDir)
                }
            }

            """.trimIndent()
    }
}
