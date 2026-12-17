# 🏗️ البنية المعمارية — GitHubUploader (Android)

> آخر تحديث: الإصدار 5.0.0 · Kotlin · وحدة واحدة · minSdk 26 / targetSdk 34

## نظرة عامة

تطبيق أندرويد أحادي الموديول (`io.github.mahdi.uploader`) بواجهة عربية RTL كاملة، يوفّر:
رفع أي ملف بأي حجم إلى GitHub Repositories أو 15 منصة مشاركة مباشرة، مع تجربة ألعابية
محلية بالكامل (XP/إنجازات) وقفل بيومتري وتحسينات حجم وذاكرة.

## الطبقات

```
┌─────────────────────────────────────────────────────────────┐
│ UI Layer (Activities + XML Layouts)                          │
│   MainActivity (~2.9k سطر) — الشاشة الرئيسية، الرفع، الإدارة │
│   ShareCenterActivity — مركز الرفع المباشر (15 منصة)         │
├─────────────────────────────────────────────────────────────┤
│ Domain Services (Kotlin Objects — لاعتمادية كاملة)           │
│   UploadEngine  — رفع GitHub (blobs/trees/commits متعدد)     │
│   ShareHosts    — محرك المنصات + محرك Top4toP المدموج        │
│   GitHubClient  — OkHttp: repos/commits/stars/forks/branches │
│   SecurityUtils — فحص الأسرار قبل الرفع                      │
│   Gamification  — XP/مستويات/إنجازات/سلسلة أيام              │
│   AppLock       — بوابة القفل البيومتري (5.0.0)              │
│   Store         — EncryptedSharedPreferences (توكنات)        │
│   ActivityLog   — سجل الرفع المحلي                           │
├─────────────────────────────────────────────────────────────┤
│ Views & Effects                                              │
│   AnimatedGradientView · ConfettiView · FpsMeter (5.0.0)     │
├─────────────────────────────────────────────────────────────┤
│ Data                                                         │
│   prefs مشفّرة (Store) · prefs UI عادية · سجل JSON محلي      │
│   cache-first للمستودعات (repos_cache_<login>)               │
└─────────────────────────────────────────────────────────────┘
```

## تدفقات رئيسية

### رفع إلى GitHub
`MainActivity.openUploadSheet → UploadEngine.upload(Item…) → GitHubClient`
(إنشاء blobs → tree → commit → ref بالتوازي، مع فحص أسرار قبله وإعادة محاولة عند فشل الشبكة).

### رفع مباشر (بدون حساب)
`ShareCenterActivity → ShareHosts.pickAuto(file) → upload(host) → SharedResult(url, thumb, deleteUrl)`
مع fallbackChain تلقائي بين المنصات وسحب ملفات من رابط خارجي.

### الجودة
- اختبارات وحدة: `android/app/src/test` — منطق Gamification وSecurityUtils وShareHosts وUploadEngine.
- CI: `.github/workflows/android.yml` (بناء + اختبارات لكل دفعة).
- بناء Release موقّع: `uploader.keystore` (CN=GitHub Uploader).

## قرارات معمارية موثّقة

| القرار | السبب |
|---|---|
| وحدة واحدة بدل multi-module | حجم APK < 2MB وسرعة بناء؛ الفصل منطقي بالـ objects |
| Objects بدل DI framework | صفر تبعيات إضافية، اختبار عبر دوال نقية داخلية |
| cache-first للمستودعات | فتح فوري بلا انتظار شبكة + تحديث خلفي |
| تحويل محرك Top4toP إلى Kotlin أصلي | إزالة طبقة Node، جلسات sid ذاتية، تحكم كامل بالحدود |
| Kotlin بدل Java بالكامل | nullable safety وتوافق coroutines |

## خارطة توسّع مستقبلية

- فصل `MainActivity` إلى Fragments/VM عند تجاوز 4k سطر.
- إضافة `domain/` و`data/` كحزم داخل نفس الموديول أولاً، ثم موديولات Gradle عند الحاجة.
- تعدد لغات: البنية جاهزة عبر `strings.xml` الوحيد (الموارد محصورة ar في الإصدارات الحالية).
