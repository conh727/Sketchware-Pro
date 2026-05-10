# دليل إنشاء Kotlin Activity داخل Sketchware Pro

آخر تحديث: 2026-05-03

## الهدف

هذا الدليل يشرح للمبرمج المبتدئ كيف ينشئ Activity بلغة Kotlin داخل التطبيق الذي يبنيه باستخدام Sketchware Pro.

## قبل البدء

تأكد من أن مشروعك يملك اسم حزمة صحيحاً مثل:

```text
com.example.myapp
```

وتأكد من فتح المشروع من لوحة المشاريع.

## الخطوة 1: فتح مدير Kotlin/Java

افتح مدير الملفات البرمجية من داخل المشروع. سيظهر باسم:

```text
Kotlin/Java Manager
```

هذا المدير يدعم إنشاء ملفات Java وKotlin، لكن Kotlin أصبح الخيار الموصى به.

## الخطوة 2: إنشاء Kotlin Activity

اضغط زر إنشاء ملف جديد، ثم اختر:

```text
Kotlin Activity
```

اكتب اسم الكلاس بدون الامتداد. مثال:

```text
SecondActivity
```

سيتم إنشاء الملف:

```text
SecondActivity.kt
```

## الخطوة 3: شكل Kotlin Activity الأساسي

الملف الجديد سيكون قريباً من هذا الشكل:

```kotlin
package com.example.myapp

import android.app.Activity
import android.os.Bundle

class SecondActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
```

## الخطوة 4: إضافة Activity إلى Manifest

اضغط مطولاً على ملف `SecondActivity.kt`، ثم اختر:

```text
Add Kotlin Activity to manifest
```

بعد ذلك سيضيف Sketchware Pro اسم الـ Activity إلى ملف AndroidManifest أثناء البناء.

## الخطوة 5: استبدال Activity مولدة تلقائياً بملف Kotlin

إذا كانت لديك شاشة اسمها:

```text
MainActivity.java
```

وتريد استبدالها بـ Kotlin، أنشئ ملفاً باسم:

```text
MainActivity.kt
```

بنفس اسم الشاشة. عند البناء، لن يقوم Sketchware Pro بتوليد `MainActivity.java` فوقها، وسيستخدم ملف Kotlin الذي كتبته.

## الخطوة 6: فتح Activity من Activity أخرى

يمكنك فتح Activity من كود Kotlin بهذا الشكل:

```kotlin
startActivity(android.content.Intent(this, SecondActivity::class.java))
```

## الخطوة 7: بناء المشروع

بعد إنشاء ملف Kotlin وإضافته إلى Manifest، نفذ Build أو Export APK. سيقوم Sketchware Pro بتجميع ملفات Kotlin قبل Java، ثم يكمل باقي مراحل البناء.

## أخطاء شائعة

## نسيان إضافة Activity إلى Manifest

إذا أنشأت Activity جديدة ولم تضفها إلى Manifest، قد لا يستطيع التطبيق فتحها.

## كتابة اسم كلاس مختلف عن اسم الملف

إذا كان الملف اسمه:

```text
SecondActivity.kt
```

فالأفضل أن يكون الكلاس:

```kotlin
class SecondActivity : Activity()
```

## نسيان package

يجب أن يحتوي الملف على سطر package صحيح:

```kotlin
package com.example.myapp
```

## استخدام Java syntax داخل Kotlin

Kotlin لا يستخدم `;` غالباً، ولا يستخدم `extends`. الصيغة الصحيحة:

```kotlin
class MainActivity : Activity()
```

وليست:

```java
class MainActivity extends Activity
```

## ملاحظة مهمة

حالياً يستطيع المستخدم كتابة Kotlin Activities يدوياً وتجميعها. أما تحويل مولّد البلوكات بالكامل حتى ينتج Kotlin تلقائياً فهو مرحلة لاحقة أكبر، ويتم تنفيذها تدريجياً.
