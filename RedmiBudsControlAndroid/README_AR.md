# Redmi Buds Control — AndroidIDE

مشروع Android أصلي بواجهة عربية مستوحاة من Google Material 3، مخصص للتجربة على Redmi Buds 6 Play.

## فتح المشروع في AndroidIDE
1. فك ضغط `RedmiBudsControlAndroid_Material3.zip` في مجلد يسهل الوصول إليه.
2. افتح AndroidIDE واختر **Open Project** ثم اختر مجلد `RedmiBudsControlAndroid` الذي يحتوي `settings.gradle`.
3. انتظر مزامنة Gradle. يلزم اتصال بالإنترنت أول مرة لتنزيل إضافات البناء.
4. استخدم **Run** أو من قائمة Gradle شغّل `:app:assembleDebug`.
5. ملف APK الناتج يكون عادة في `app/build/outputs/apk/debug/app-debug.apk`.

## المتطلبات
- AndroidIDE حديث يدعم Android Gradle Plugin 8.7.3 وKotlin 2.0.21.
- JDK 17.
- Android SDK Platform 35 وBuild Tools المناسبة.
- هاتف Android 8 أو أحدث؛ الاختبار المستهدف Android 12.

## الحالة الوظيفية
- واجهة Android أصلية، لا تعتمد على WebView أو HTML.
- اتصال Bluetooth Classic يحاول قناة RFCOMM رقم 6 ثم UUID SPP كخيار احتياطي.
- طلب البطارية وإرسال أمر وضع الكمون المنخفض تجريبيان، ولم يتم تأكيد توافقهما مع كل إصدارات السماعة/البرنامج الثابت.
- EQ وتخصيص اللمس والعثور على السماعات ظاهرة كوظائف غير متاحة حالياً؛ لا ترسل أوامر غير موثقة.

## ملاحظات
هذا تطبيق غير رسمي وغير تابع لشركة Xiaomi. يجب إقران السماعة أولاً من إعدادات Bluetooth في الهاتف ومنح إذن «الأجهزة القريبة». نجاح بناء APK لا يعني أن بروتوكول التحكم قد اختُبر على السماعة الفعلية.
