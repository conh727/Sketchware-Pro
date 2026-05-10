# فهرس عمل دعم Kotlin في التطبيقات الناتجة

آخر تحديث: 2026-05-03

## الهدف

الهدف هو أن يستطيع مستخدم Sketchware Pro إنشاء تطبيقات أندرويد بلغة Kotlin، وأن يستطيع إنشاء ملفات `.kt` واستخدامها في البناء والتصدير، ثم تحويل مولّد الشاشات الأساسي تدريجياً من Java إلى Kotlin.

## الحالة الحالية

- يوجد مدير Java/Kotlin لإنشاء ملفات `.java` و`.kt`.
- يوجد محرر كود يدعم تظليل Kotlin.
- يوجد Kotlin Compiler داخل محرك البناء.
- يتم تجميع ملفات Kotlin إذا كانت موجودة داخل المشروع.
- مولّد الشاشات الأساسي ما زال ينتج ملفات Java.

## ما تم تنفيذه في هذه المرحلة

- جعل Kotlin هو الخيار الافتراضي عند إنشاء ملف جديد من مدير Kotlin/Java.
- دعم إنشاء Kotlin Class وKotlin Activity من داخل التطبيق.
- منع توليد `Activity.java` إذا كان المستخدم أنشأ `Activity.kt` بنفس الاسم.
- منع توليد بعض ملفات المساعدة Java إذا كان المستخدم وفر نسخة Kotlin بنفس الاسم.
- السماح بكتابة ملفات `.kt` الناتجة في مسار source الصحيح.
- إضافة Kotlin Android plugin إلى Gradle الخاص بالمشاريع المصدرة.
- إضافة Kotlin stdlib إلى Gradle الخاص بالمشاريع المصدرة.
- تحسين قائمة Manifest لتعرض Kotlin Activity وJava Activity بوضوح.
- تحسين قراءة package في ملفات Kotlin وJava.
- تنظيف أسماء Activities قبل كتابتها في Manifest حتى لا تدخل `.kt` أو `.java`.
- إنشاء نواة مستقلة باسم `KotlinActivityGenerator`.
- إضافة إعداد `source_language` للمشروع لاختيار Kotlin أو Java.
- جعل المشاريع الجديدة تبدأ بإعداد Kotlin كمصدر افتراضي.
- ربط `KotlinActivityGenerator` بمسار توليد الشاشات البسيطة والآمنة، مع الرجوع التلقائي إلى Java للشاشات التي تحتوي بلوكات أو مكونات لم يتحول مولدها بعد.
- إضافة نواة `KotlinLifecycleEventGenerator` لتحويل Lifecycle snippets الخاصة بـ MapView وAdView وDrawerLayout إلى Kotlin.
- تشديد شروط التحويل الآمن حتى لا تتحول الشاشات التي تحتاج مولد Java خاص مثل Drawer/FAB/MapView/AdView إلى Kotlin مبكرًا.
- إضافة نواة `KotlinEventGenerator` لتحويل أحداث View/Component الشائعة إلى Kotlin.
- منع تحويل الشاشة إلى Kotlin تلقائياً إذا كانت تحتوي Events إلى أن يتم ربط `KotlinEventGenerator` مع مولد البلوكات.
- إضافة نواة `KotlinBlockGenerator` لتحويل أول مجموعة آمنة من البلوكات إلى Kotlin.
- ربط `KotlinBlockGenerator` مع `Jx` للشاشات التي لا تحتوي مكونات أو أحداث غير مدعومة، مع fallback تلقائي إلى Java عند وجود أي بلوك غير محوّل.
- دعم توليد متغيرات Kotlin الأساسية: Boolean وNumber وString وMap، وقوائم Number/String/Map.
- دعم بلوكات Kotlin الأساسية للمنطق والحلقات والرياضيات والنصوص والخرائط والقوائم وToast وIntent وCalendar وFileUtil.
- دعم توليد حقول الواجهات البسيطة في Kotlin باستخدام `lateinit var` و`findViewById`.
- دعم أول مجموعة من بلوكات الواجهة البسيطة في Kotlin مثل النصوص، الألوان، الإظهار، التفعيل، التحريك، checkbox/switch، seekbar، وprogressbar.
- ربط أحداث الواجهة البسيطة بمسار Kotlin، مثل `onClick` و`TextWatcher` و`CompoundButton` و`SeekBar` و`CalendarView`.
- دعم مكونات Kotlin الخفيفة: `Intent` و`SharedPreferences` و`Calendar`.
- دعم أولي لمكوّن `RequestNetwork` داخل Kotlin Activity، مع توليد الحقول والمهيئات والأحداث والبلوكات المرتبطة به في Kotlin.
- توليد `SketchwareUtil.kt` و`FileUtil.kt` تلقائياً للمشاريع Kotlin-only الآمنة بدلاً من نسخ Java عند عدم وجود أي شاشة أو ملف يحتاج Java fallback.
- إضافة إعداد `enable_kotlin_coroutines` وربطه بالبناء الداخلي والتصدير إلى Gradle.
- تفعيل Coroutines افتراضياً للمشاريع الجديدة التي تبدأ بمسار Kotlin.
- تحسين رسالة فشل Kotlin Compiler بإظهار عدد ملفات Kotlin التي فشل تجميعها ورسالة بديلة عند غياب diagnostics.
- إضافة دليل عربي لإنشاء Kotlin Activity من داخل التطبيق.

## المرحلة 1: دعم Kotlin كمسار رسمي للمطور اليدوي

الحالة: مكتملة.

## المرحلة 2: جعل Kotlin هو الخيار الافتراضي عند إنشاء ملفات جديدة

الحالة: مكتملة.

## المرحلة 3: السماح لملفات `.kt` باستبدال Activities المولدة تلقائياً

الحالة: مكتملة.

## المرحلة 4: كتابة ملفات `.kt` في مسار Source الصحيح داخل المشروع الناتج

الحالة: مكتملة.

## المرحلة 5: تحسين Manifest ليتعامل بوضوح مع Activities المكتوبة بـ Kotlin

الحالة: مكتملة.

## المرحلة 6: توثيق طريقة إنشاء Activity بلغة Kotlin داخل التطبيق

الحالة: مكتملة.

## المرحلة 7: إنشاء Kotlin Activity Generator مستقل

الحالة: مكتملة جزئياً بشكل آمن. تم إنشاء النواة وربطها بمسار توليد Activities البسيطة عبر إعداد `source_language`. الشاشات التي تحتوي بلوكات أو مكونات تستخدم Java fallback إلى أن تكتمل مراحل Lifecycle/View/Component/Blocks.

## المرحلة 8: تحويل مولّد Lifecycle Events إلى Kotlin

الحالة: بدأت. تم إنشاء `KotlinLifecycleEventGenerator` كمسار مستقل لـ Lifecycle snippets. الربط الكامل مع Kotlin Activity Generator سيأتي بعد تحويل View Events حتى لا نولد Lifecycle Kotlin فوق Blocks ما زالت Java.

## المرحلة 9: تحويل مولّد View Events إلى Kotlin

الحالة: مكتملة كبداية آمنة. تم إنشاء `KotlinEventGenerator` وربطه مع `Jx` لأحداث الواجهة البسيطة فقط. الأحداث المدعومة حالياً:

- `onClick` للعناصر القابلة للنقر.
- أحداث `EditText`: `onTextChanged` و`beforeTextChanged` و`afterTextChanged`.
- أحداث `Switch/CheckBox/RadioButton`: `onCheckedChange`.
- أحداث `SeekBar`: `onProgressChanged` و`onStartTrackingTouch` و`onStopTrackingTouch`.
- حدث `CalendarView`: `onDateChange`.

إذا احتوت الشاشة على حدث غير مدعوم مثل `onLongClick` أو أحداث عناصر ثقيلة مثل `ListView/Spinner/WebView/MapView` فإن المولد يرجع تلقائياً إلى Java.

## المرحلة 10: تحويل مولّد Component Events إلى Kotlin

الحالة: بدأت وربطت جزئياً. يدعم `Jx` حالياً:

- حقول ومهيئات `Intent` و`SharedPreferences` و`Calendar` داخل Kotlin Activity.
- حقول ومهيئات `RequestNetwork`.
- أحداث `RequestNetwork`: `onResponse` و`onErrorResponse`.
- بلوكات `RequestNetwork`: set params، set headers، start request.

ملاحظة: مساعدا `RequestNetwork.java` و`RequestNetworkController.java` ما زالا يولدان بصيغة Java مؤقتاً لأنهما يحتويان منطق OkHttp/Gson جاهزاً ومستقراً. المرحلة القادمة هي تحويلهما إلى `RequestNetwork.kt` و`RequestNetworkController.kt`.

## المرحلة 11: تحويل مولّد Blocks إلى Kotlin

الحالة: بدأت بشكل فعلي وآمن. تم إنشاء `KotlinBlockGenerator` ودعم مجموعة أولى من البلوكات:

- المتغيرات الأساسية: `getVar` و`setVarBoolean` و`setVarInt` و`setVarString`.
- التحكم المنطقي: `if` و`ifElse` و`repeat` و`forever` و`break`.
- العمليات الحسابية والمنطقية: `+` و`-` و`*` و`/` و`%` و`>` و`<` و`=` و`&&` و`||` و`not`.
- النصوص: length وjoin وindex وsubstring وequals وcontains وreplace وtrim وuppercase وlowercase.
- الرياضيات: random وpow/min/max/sqrt/abs/round/ceil/floor/trigonometry.
- الخرائط والقوائم: create/put/get/contains/remove/size/clear/basic add/delete/get.
- النظام: Toast وTitle وIntent وSharedPreferences وCalendar وFileUtil.
- الواجهة البسيطة: enable/visibility/clickable/text/hint/background/textColor/image/colorFilter/focus/alpha/rotation/translation/scale/location/checked/seekbar/progressbar.

أي بلوك غير موجود في القائمة أعلاه لا يتم تحويله؛ يرجع المشروع تلقائياً إلى مولّد Java للحفاظ على قابلية البناء.

## المرحلة 12: تحويل Helper Classes إلى Kotlin

الحالة: بدأت بشكل آمن. تم إنشاء `KotlinHelperGenerator` كمولد مستقل لكلاسات المساعدة، ولا يتم استخدامه إلا عندما تكون كل الشاشات القابلة للتوليد آمنة لمسار Kotlin ولا توجد ملفات Java مخصصة داخل المشروع الناتج.

## المرحلة 13: توليد `SketchwareUtil.kt`

الحالة: مكتملة كبداية آمنة. يتم توليد `SketchwareUtil.kt` للمشاريع Kotlin-only الآمنة، ويحتوي على الدوال الأكثر استخداماً في المشاريع الناتجة مثل Toast، فحص الاتصال، الحسابات العامة، أبعاد الشاشة، قراءة مواقع Views، وأدوات Map/List.

## المرحلة 14: توليد `FileUtil.kt`

الحالة: مكتملة كبداية آمنة. يتم توليد `FileUtil.kt` للمشاريع Kotlin-only الآمنة، ويغطي القراءة والكتابة والنسخ والنقل والحذف، إنشاء المجلدات، قراءة Uri، ومعالجة الصور بحجم آمن لتقليل استهلاك الذاكرة.

## المرحلة 15: توليد `RequestNetwork.kt`

## المرحلة 16: توليد `BluetoothConnect.kt`

## المرحلة 17: توليد `GoogleMapController.kt`

## المرحلة 18: دعم ViewBinding من Kotlin

الحالة: لم تبدأ بالكامل. مسار Kotlin الحالي يستخدم `findViewById` للشاشات البسيطة لأنه أقل خطراً وأسهل توافقاً مع المشاريع الحالية. دعم ViewBinding في Kotlin سيأتي بعد اكتمال أحداث الواجهة والمكونات.

## المرحلة 19: دعم Firebase callbacks بصيغة Kotlin

## المرحلة 20: دعم Coroutines في المشاريع الناتجة

## المرحلة 21: إضافة Kotlin stdlib تلقائياً عند وجود Kotlin

الحالة: مكتملة. البناء الداخلي يضيف `kotlin-stdlib` عند وجود ملفات `.kt`، والتصدير إلى Android Studio يضيف Kotlin plugin وstdlib.

## المرحلة 22: إضافة Kotlin coroutines اختيارياً

الحالة: مكتملة كبداية. تمت إضافة خيار `enable_kotlin_coroutines` في إعدادات المشروع، ويضيف `kotlinx-coroutines-core-jvm` و`kotlinx-coroutines-android` في البناء الداخلي، و`kotlinx-coroutines-android` في Gradle عند التصدير.

## المرحلة 23: تحسين رسائل أخطاء Kotlin Compiler

الحالة: مكتملة كبداية. عند فشل Kotlin Compiler تظهر رسالة أوضح بعدد ملفات Kotlin ورسائل diagnostics المتاحة.

## المرحلة 24: دعم Kotlin compiler plugins

## المرحلة 25: بناء Debug APK لتطبيق يحتوي Kotlin فقط

الحالة: بدأت على مستوى تطبيق Sketchware Pro نفسه. تم بناء APK Debug للمشروع بعد ربط `KotlinBlockGenerator` بنجاح. اختبار مشروع مستخدم Kotlin-only داخل التطبيق ما زال مطلوباً كخطوة QA منفصلة.

## المرحلة 26: بناء Signed APK لتطبيق يحتوي Kotlin فقط

## المرحلة 27: اختبار مشروع مختلط Java/Kotlin

## المرحلة 28: اختبار مشروع Kotlin Activity مخصصة

## المرحلة 29: اختبار مشروع Kotlin مع Firebase

## المرحلة 30: اختبار مشروع Kotlin مع Material Components

## تعريف الاكتمال

نعتبر أن دعم Kotlin في التطبيقات الناتجة اكتمل عندما:

- يستطيع المستخدم إنشاء Kotlin Class وKotlin Activity من داخل التطبيق.
- يستطيع المستخدم إضافة Kotlin Activity إلى Manifest.
- يستطيع المشروع الناتج البناء والتصدير بوجود ملفات `.kt`.
- يستطيع ملف `.kt` استبدال Activity مولدة تلقائياً.
- يستطيع مولّد Sketchware إنشاء Activities بلغة Kotlin مباشرة.
- لا يحتاج المستخدم إلى Java لبناء تطبيق كامل إذا اختار Kotlin.

## ملاحظة مهمة

التحويل الكامل لمولّد البلوكات من Java إلى Kotlin كبير، لأن كل بلوك حالياً ينتج Java code. لذلك يبدأ الدعم من Kotlin اليدوي، ثم Kotlin Activities، ثم تحويل المولدات الداخلية واحدة واحدة.
