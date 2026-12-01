# 🚇 شیرازمترو — نسخه موبایل (Android & iOS)

اپلیکیشن چندپلتفرمه (Kotlin Multiplatform + Compose Multiplatform) برای مشاهده زمان‌بندی مترو شیراز، هماهنگ با ظاهر و تجربه کاربری [metro.sudoshz.ir](https://metro.sudoshz.ir/).

## امکانات
- پشتیبانی از **خط ۱** و **خط ۲** با تغییر رنگ تم و چیدمان کاملاً **RTL** و فونت رسمی **Arad**
- انتخاب ایستگاه مبدا و مقصد با جستجوی آنی و نرمال‌سازی حروف فارسی/عربی (`ي`/`ك`/نیم‌فاصله)
- شمارش معکوس زنده تا مترو بعدی، بروزرسانی خودکار هر ۲۰ ثانیه و فیلتر «فقط مترو‌های بعدی»
- **کش آفلاین** ایستگاه‌ها و تا ۳۰ مسیر اخیر با DataStore (قابل استفاده در تونل مترو و اینترنت ضعیف)
- چیدمان تطبیقی برای همه ابعاد صفحه (از گوشی‌های کوچک تا تبلت و حالت دو ستونه)

## معماری
ساختار لایه‌محور Clean Architecture + MVI داخل ماژول `shared`:
- `core/domain`، `core/data`، `core/presentation`، `core/designsystem`
- `feature/schedule/{domain, data, presentation}`
- `feature/about/{domain, data, presentation}`
- `di/` (Koin)

## بیلد و اجرا
```bash
cd mobile

./kotlin build

./kotlin run -m androidApp

./kotlin run -m iosApp

./kotlin test -m shared -p android
```
