# SKY RAIDER — Android

نسخه اندروید پروژه شی‌گرای Sky Raider (River Raid).

منطق بازی (کلاس‌های Entity / Ship / Enemy / Weapon / State / World / Factory / Observer) همان کد جاوا است.
فقط این‌ها برای موبایل عوض شده:

- به‌جای Swing یک `SurfaceView` (`GameView.kt`) حلقه ۶۰ فریم را اجرا می‌کند.
- به‌جای `java.awt.Graphics2D` یک آداپتور هم‌نام در پکیج `skyraid.awt` روی `Canvas` اندروید نقاشی می‌کند.
- صدا با همان فرمول‌های ریاضی ساخته می‌شود و با `AudioTrack` پخش می‌شود.
- کنترل لمسی: جهت‌ها، FIRE (نگه‌دار)، BOMB، PAUSE، MUTE، MENU.

## ساخت APK با گیت‌هاب

1. این پوشه را در یک ریپازیتوری خالی پوش کن (شاخه `main` یا `master`).
2. فایل ورک‌فلو از قبل اینجاست: `.github/workflows/build-apk.yml`
3. برو به تب **Actions**. اگر بار اول است، دکمه فعال‌کردن Actions را بزن.
4. روی workflow با نام **Build APK** گزینه **Run workflow** را بزن (یا با هر push خودش اجرا می‌شود).
5. وقتی سبز شد، پایین همان run بخش **Artifacts** فایل `SkyRaider-debug-apk` را دانلود کن.
6. APK داخل زیپ را روی گوشی نصب کن. اگر لازم بود «نصب از منابع ناشناس» را برای مرورگر/فایل‌منیجر روشن کن.

امضای دیباگ است؛ برای انتشار در پلی‌استور باید release و keystore بسازی. برای تحویل پروژه کافی است.
