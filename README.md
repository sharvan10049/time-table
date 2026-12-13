# समय सारणी – Android project (APK banane ke liye)

Is folder me aapki Time Table app (`app/src/main/assets/index.html`) ek Android app me wrap ki hui hai.
App offline chalti hai, saara data sirf phone me save hota hai. Backup / report files "Save as" window se
aapke chune hue folder (jaise Downloads) me save hoti hain, aur Backup import ke liye phone ka file picker khulta hai.

> Dhyan: ye project us workspace me build karke test nahi ho paya (waha Android SDK download allowed nahi tha).
> Page ka code (index.html) test ho chuka hai; Android wala hissa standard WebView code hai. Agar build me
> koi error aaye to error ka text bhejiye, main theek kar dunga.

## Tareeka 1 – GitHub se (sirf browser, koi software install nahi)
1. https://github.com par free account banaiye aur **New repository** banaiye (naam: `samay-sarni`).
2. Is zip ko **computer par extract** kijiye. Repository me **Add file → Upload files** se extract hua poora
   folder content upload kijiye (`.github` folder bhi, ye zaroori hai) → **Commit changes**.
   - Agar `.github` upload na ho: **Add file → Create new file**, naam me
     `.github/workflows/build-apk.yml` likhiye aur is zip wali usi naam ki file ka text paste kijiye.
3. **Actions** tab → left me **Build APK** → **Run workflow**. (Branch `main` par push par ye apne aap bhi chalta hai.)
4. 4-6 minute baad run hara ✓ hoga. Run kholiye → neeche **Artifacts** me **Samay-Sarni-APK** download kijiye
   (zip hoga, andar `Samay-Sarni.apk`).
5. APK ko phone me bhejiye, kholiye, "Install unknown apps" allow kijiye, Install. Play Protect "unrecognised"
   dikhaye to **Install anyway** (ye aapki apni banayi hui, debug-signed app hai).

## Tareeka 2 – Android Studio se
1. Android Studio install kijiye → **Open** → is folder ko chuniye (pehli baar Gradle sab kuch khud download karega).
2. **Build → Build Bundle(s)/APK(s) → Build APK(s)**.
3. APK yaha milegi: `app/build/outputs/apk/debug/app-debug.apk`.

Command line se (JDK 17 + Android SDK ho to): `./gradlew assembleDebug`.

## App update karna
Nayi `index.html` ko `app/src/main/assets/index.html` par replace kijiye, `app/build.gradle` me `versionCode` 1 se
2 (phir 3...) kijiye, dobara build kijiye aur purani app ke upar install kijiye – data bana rahega.

## Zaroori baatein
- Data phone ki app storage me rehta hai: app **uninstall** karne ya "Clear data" par data jata hai.
  Isliye **Data → Backup (JSON)** se time-time par backup lete rahiye.
- Fonts (Mukta) internet hone par load hote hain; offline me phone ka default Devanagari font dikhega.
- Package id: `com.samay.sarni`, minimum Android 5.0 (API 21).
