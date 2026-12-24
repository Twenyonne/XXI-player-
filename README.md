<div align="center">

# 🎧 XXI Player

**Your music. Offline. Beautiful.**
A native Android music player built with Kotlin & Jetpack Compose — glassy dark UI, word-by-word synced lyrics, a live visualizer and full Persian (RTL) support.

[![Release](https://img.shields.io/github/v/release/Twenyonne/XXI-player-?label=download&style=for-the-badge&color=8a2be2)](https://github.com/Twenyonne/XXI-player-/releases/latest)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)

[English](#-english) · [فارسی](#-فارسی)

<br/>

<img src="docs/screenshots/now-playing.jpg" width="230" alt="Now playing"/>&nbsp;
<img src="docs/screenshots/lyrics.jpg" width="230" alt="Synced lyrics"/>&nbsp;
<img src="docs/screenshots/visualizer.jpg" width="230" alt="Live visualizer"/>

</div>

---

## 🇬🇧 English

XXI Player is for people who keep their own music library and want it to *feel* premium. No accounts, no ads, no streaming — just your files, played beautifully, with lyrics that light up word by word as the song moves.

### ✨ Highlights

- **🎤 Synced lyrics, word by word** — Standard and enhanced (word-level) LRC, rendered at 60 fps and kept in step with playback speed. Lyrics are found automatically online (lrclib.net, with a fallback), or you can paste and edit them yourself. A fine-tune offset (±5 s) fixes any timing drift.
- **🌊 Live visualizer** — A real-time spectrum that reacts to whatever is playing, with colors pulled from the album art.
- **🎚️ 5-band equalizer** — Hardware-backed EQ with presets (Flat, Bass Boost, Pop, Rock…) and playback speed from 0.75× to 1.5×.
- **🔔 Ringtone maker** — Pick a range on the waveform, add fade-in/out, and save it straight to your ringtones or share it.
- **📚 Your library, your way** — Import single files or whole `.zip` archives; tags and cover art are read automatically. Favorites, albums, fast search, pull-to-refresh, hidden folders and a built-in tag editor.
- **🔒 Lock screen, notification & widget** — Media3 background playback with custom notification controls, plus a resizable home-screen widget.
- **⏱️ Sleep timer, shuffle, repeat & queue** — Everything you expect from a daily player.
- **📂 Open with XXI Player** — Play audio straight from your file manager or the share menu.
- **🌐 Persian & English, Dark & Light** — Full RTL layout with the Vazirmatn font, theme follows your system or your choice, plus haptics and a reduce-motion option.

### 📸 Screenshots

<p align="center">
<img src="docs/screenshots/library.jpg" width="230" alt="Library"/>&nbsp;
<img src="docs/screenshots/lockscreen.jpg" width="360" alt="Lock screen controls"/>
<br/><br/>
<img src="docs/screenshots/widget.jpg" width="300" alt="Home-screen widget"/>
</p>

### ⬇️ Download

Grab the latest APK from **[Releases](https://github.com/Twenyonne/XXI-player-/releases/latest)** and install it on any device running **Android 8.0 or newer**.

### 🛠️ Built with

Kotlin · Jetpack Compose · Material 3 · Media3 (ExoPlayer + MediaSessionService) · Room · Storage Access Framework · Kotlin Coroutines & Flow

### 🧑‍💻 Build from source

```bash
git clone https://github.com/Twenyonne/XXI-player-.git
cd XXI-player-
./gradlew :app:assembleRelease
```

Every push is built automatically by GitHub Actions and the APK is published to Releases.

---

<div dir="rtl">

## 🇮🇷 فارسی

**XXI Player** یک موزیک‌پلیر بومی اندروید است، برای کسانی که آهنگ‌هایشان را خودشان نگه می‌دارند و می‌خواهند گوش دادن به آن‌ها حس یک اپ حرفه‌ای را داشته باشد. بدون حساب کاربری، بدون تبلیغ، بدون اینترنت؛ فقط فایل‌های خودت، با ظاهری شیشه‌ای و تیره و متن آهنگی که کلمه‌به‌کلمه همراه صدا روشن می‌شود.

### ✨ ویژگی‌های اصلی

- **🎤 متن هماهنگ، کلمه‌به‌کلمه** — پشتیبانی از LRC معمولی و پیشرفته (سطح کلمه) با رندر ۶۰ فریم و هماهنگ با سرعت پخش. متن آهنگ به‌صورت خودکار از اینترنت پیدا می‌شود، یا خودت واردش کن و ویرایشش کن. با تنظیم دقیق زمان (±۵ ثانیه) هر عقب‌وجلویی را درست کن.
- **🌊 ویژوالایزر زنده** — طیف صوتی لحظه‌ای که با آهنگ می‌رقصد و رنگش را از کاور آهنگ می‌گیرد.
- **🎚️ اکولایزر ۵ باند** — اکولایزر سخت‌افزاری با پریست‌های آماده (Flat، Bass Boost، Pop، Rock و…) و سرعت پخش از ۰٫۷۵ تا ۱٫۵ برابر.
- **🔔 ساخت رینگتون** — بازه‌ی دلخواه را روی موج صدا انتخاب کن، فِید ورود و خروج بده و مستقیم به‌عنوان زنگ گوشی ذخیره یا به اشتراک بگذار.
- **📚 کتابخانه‌ی شخصی** — وارد کردن تک‌فایل یا آرشیو کامل `zip.`؛ اطلاعات و کاور آهنگ‌ها خودکار خوانده می‌شود. علاقه‌مندی‌ها، آلبوم‌ها، جستجوی سریع، کشیدن برای تازه‌سازی، پنهان کردن پوشه‌ها و ویرایشگر مشخصات آهنگ.
- **🔒 صفحه‌ی قفل، نوتیفیکیشن و ویجت** — پخش در پس‌زمینه با Media3، کنترل‌های اختصاصی در نوتیفیکیشن و ویجت قابل تغییر اندازه برای صفحه‌ی اصلی.
- **⏱️ تایمر خواب، پخش تصادفی، تکرار و صف پخش** — همه‌ی چیزهایی که از یک پلیر روزمره انتظار داری.
- **📂 باز کردن با XXI Player** — پخش مستقیم آهنگ از فایل‌منیجر یا منوی اشتراک‌گذاری.
- **🌐 فارسی و انگلیسی، تم تیره و روشن** — چیدمان کامل راست‌به‌چپ با فونت وزیرمتن، تم هماهنگ با سیستم یا انتخاب خودت، لرزش لمسی و گزینه‌ی کاهش انیمیشن.

### ⬇️ دانلود

آخرین نسخه‌ی APK را از بخش **[Releases](https://github.com/Twenyonne/XXI-player-/releases/latest)** دانلود کن و روی هر گوشی با **اندروید ۸ یا بالاتر** نصب کن.

### 🛠️ ساخته‌شده با

Kotlin · Jetpack Compose · Material 3 · Media3 · Room · Coroutines & Flow

</div>

---

<div align="center">

Made with ❤️ by **Twenyonne** · If you like XXI Player, give it a ⭐

</div>
