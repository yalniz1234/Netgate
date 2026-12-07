# NetGate - بناء APK

تم استكمال ملفات إعداد Gradle الأساسية للمشروع.

## المتطلبات
- Android Studio حديث
- JDK 17 أو أحدث
- Android SDK Platform 34

## البناء
1. افتح مجلد `NetGate` في Android Studio.
2. انتظر انتهاء Gradle Sync.
3. من القائمة Build اختر Build Bundle(s) / APK(s) ثم Build APK(s).
4. ستجد الملف عادةً في `app/build/outputs/apk/debug/app-debug.apk`.

أو من الطرفية داخل مجلد المشروع:
`gradle assembleDebug`

ملاحظة: هذا الأرشيف يحتوي على ملفات المشروع المصدرية وإعدادات البناء، وليس ملف APK مبنياً.
