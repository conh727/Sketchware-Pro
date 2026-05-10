# خطة تحويل Sketchware Pro إلى Kotlin

آخر تحديث: 2026-05-03

## الهدف

الهدف هو تحويل Sketchware Pro تدريجياً من Java إلى Kotlin مع الحفاظ على أن المشروع يبنى بنجاح في كل مرحلة. التحويل يجب أن يكون آمناً، قابلاً للاختبار، ولا يوقف تطوير التطبيق أثناء الانتقال.

## الحالة الحالية

- نظام البناء يدعم Kotlin فعلياً عبر Gradle Kotlin DSL.
- التطبيق يستخدم Kotlin Android Plugin.
- التطبيق يدعم KAPT.
- التطبيق يدعم Jetpack Compose.
- التطبيق يحتوي كود Kotlin موجود مسبقاً.
- جزء كبير من الكود لا يزال Java.

## ماذا يعني دعم Kotlin 100%؟

دعم Kotlin 100% يعني:

- إمكانية كتابة أي ميزة جديدة بـ Kotlin.
- إمكانية استخدام Coroutines وStateFlow في طبقات التطبيق.
- إمكانية استخدام ViewModel وRepository وRoom بـ Kotlin.
- إمكانية استخدام Compose لشاشات جديدة.
- إمكانية استدعاء كود Kotlin من كود Java أثناء مرحلة الانتقال.
- تحويل الملفات القديمة تدريجياً حتى تصبح القاعدة البرمجية Kotlin بالكامل.

## لماذا لا يتم تحويل كل الملفات دفعة واحدة؟

المشروع كبير ويحتوي مئات ملفات Java. التحويل التلقائي الكامل قد يسبب:

- أخطاء Null Safety كثيرة.
- اختلافات في طريقة عمل الكود القديم.
- كسر استدعاءات Java المتشابكة.
- مشاكل في الكلاسات القديمة داخل حزم obfuscated مثل `a.a.a`.
- صعوبة معرفة سبب الخطأ إذا تم تحويل كل شيء مرة واحدة.

لذلك يجب أن يكون التحويل على مراحل صغيرة.

## قاعدة التحويل الآمن

كل مرحلة تحويل يجب أن تنتهي بهذه الخطوات:

1. تحويل ملفات قليلة وواضحة.
2. الحفاظ على أسماء الدوال العامة عند الحاجة.
3. استخدام `@JvmStatic` و`@Throws` عندما تستدعي Java كود Kotlin.
4. تشغيل build بعد كل مجموعة تحويل.
5. تشغيل lint أو الاختبارات عند لمس منطق حساس.
6. عدم تحويل أكثر من وحدة كبيرة في نفس المرحلة.

## المرحلة 1: الأدوات المساعدة Utility

هذه أفضل منطقة للبدء لأنها غالباً تحتوي دوال مستقلة.

تم البدء بتحويل:

- `SafeImageUtils`
- `ImageImportFileResolver`

الخطوة التالية المقترحة:

- `ThemeUtils`
- `GsonUtils`
- `ResourceUtil`
- `DataResetter`
- `InvokeUtil`
- `PropertiesUtil`

## المرحلة 2: طبقة البيانات Data Layer

بعد Utilities، يتم تحويل طبقة البيانات لأنها مناسبة لـ Kotlin وRoom.

الملفات المقترحة:

- Project index database.
- Project DAO.
- Project entities.
- System repositories.
- Project repositories.

الهدف:

- جعل Room يعمل بأسلوب Kotlin كامل.
- استخدام Flow أو StateFlow عند قراءة البيانات.

## المرحلة 3: Domain Layer

هذه الطبقة يجب أن تكون Kotlin بالكامل لأنها تحتوي منطق الاستخدام.

الهدف:

- UseCases واضحة.
- كود بدون Android dependencies قدر الإمكان.
- قابلية اختبار أعلى.

## المرحلة 4: Presentation Layer

هذه الطبقة تشمل ViewModels وCompose Screens.

الهدف:

- كل ViewModel يكتب بـ Kotlin.
- حالة الشاشة تكون StateFlow.
- الأحداث تكون SharedFlow أو Channel حسب الحاجة.
- الشاشات الجديدة تكون Compose.

## المرحلة 5: شاشات الإدارة

يتم تحويل الشاشات واحدة واحدة.

الترتيب المقترح:

1. Project Settings.
2. Main Dashboard.
3. Image Manager.
4. Sound Manager.
5. Font Manager.
6. Library Manager.
7. Permission Manager.

## المرحلة 6: محرك البناء

هذه المرحلة حساسة جداً ولا يجب البدء بها قبل تثبيت الطبقات السابقة.

الأجزاء المقترحة:

- BinaryExecutor.
- Build status models.
- Build progress.
- Build cache.
- AAPT2 runner.
- D8 runner.
- R8 runner.
- Manifest generation.

الهدف:

- استبدال AsyncTask.
- استخدام Coroutines.
- ربط البناء بـ ForegroundService.
- تقليل استهلاك الذاكرة.

## المرحلة 7: Legacy Packages

هذه أصعب مرحلة لأنها تحتوي كود قديم ومتشابك.

الحزم الحساسة:

- `a.a.a`
- `mod.agus.jcoderz`
- `mod.hey.studios`
- `com.besome.sketch`

يجب التعامل معها بحذر شديد وتحويلها حسب الموديول وليس حسب الحزمة كلها مرة واحدة.

## قواعد كتابة Kotlin داخل المشروع

- استخدم أسماء واضحة.
- تجنب `!!` إلا في حالات نادرة جداً.
- استخدم `data class` للنماذج الجديدة.
- استخدم `sealed interface` للحالات.
- استخدم `object` للأدوات العامة التي كانت static في Java.
- استخدم `companion object` فقط عندما يكون مرتبطاً بكلاس.
- استخدم Coroutines بدلاً من AsyncTask.
- استخدم Flow أو StateFlow بدلاً من callbacks الثقيلة.
- حافظ على Java interoperability أثناء مرحلة الانتقال.

## قواعد التوافق مع Java أثناء الانتقال

إذا كان كود Java يستدعي Kotlin:

- ضع `@JvmStatic` للدوال داخل `object`.
- ضع `@JvmField` عند الحاجة للثوابت.
- ضع `@Throws(IOException::class)` للدوال التي ترمي checked exceptions.
- لا تغير أسماء الحزم.
- لا تغير أسماء الدوال العامة إلا مع تحديث كل الاستدعاءات.

## تعريف الاكتمال

نعتبر أن التحويل اكتمل عندما:

- لا توجد ملفات Java داخل `app/src/main/java`.
- كل الشاشات الجديدة تستخدم Kotlin أو Compose.
- كل العمليات الخلفية تستخدم Coroutines أو WorkManager.
- كل ViewModels مكتوبة بـ Kotlin.
- كل مستودعات البيانات مكتوبة بـ Kotlin.
- محرك البناء مستقر ويعمل بدون AsyncTask.
- `assembleDebug` و`lintDebug` ينجحان.

## ملاحظة مهمة

التحويل إلى Kotlin ليس هدفاً شكلياً فقط. الهدف الحقيقي هو جعل المشروع أسهل في الصيانة، أقل عرضة للأخطاء، وأفضل في التعامل مع Android الحديث.
