# समय सारणी – Android project (2 apps: प्रधानाचार्य + शिक्षक)

Is ek project se **do APK** banti hain:

| APK | Kiske liye | Kya karta hai |
|---|---|---|
| `Samay-Sarni.apk` | Principal / time table in-charge | Poori app: sarni banana-badalna, **automatic time table**, reports (PDF-print, Word, Excel), history, **PIN lock**, har shikshak ke liye uski apni file/code banana |
| `Samay-Sarni-Shikshak.apk` | Har shikshak | Sirf dekhne wali app. Isme sirf us shikshak ki **apni** sarni hoti hai; kuch badal nahi sakte, baaki shikshakon ki sarni dikhti hi nahi. Apni sarni PDF/Word/Excel me nikal sakte hain |

Dono offline chalti hain, data sirf phone me rehta hai.

> Dhyan: Ye project is workspace me build karke phone par test nahi ho paya (Android SDK download allowed nahi tha).
> App ka page (HTML/JS) browser me poora test hua hai; Android wala hissa (print, file save, share) standard code hai
> par asli phone par pehli baar chalega. Agar build ya kisi button me dikkat aaye to error/screenshot bhej dijiye.

## APK banane ka tareeka (GitHub Desktop, jaisa pehle kiya tha)
1. GitHub Desktop me apni repo `time-table` kholiye → **Show in Explorer**.
2. Us folder ke andar ki **purani saari files/folders delete kijiye** (sirf chhupa hua `.git` folder mat chhediye).
3. Is zip ko extract karke uske andar ki saari cheezein us folder me daaliye (`app`, `gradle`, `.github`, `build.gradle`, `gradlew`, `settings.gradle`, `README.md` seedhe repo folder me dikhni chahiye).
4. GitHub Desktop me **Commit to main** (summary: `v2 admin + teacher apps`) → **Push origin**.
5. GitHub par **Actions** tab → naya **Build APK** run hara ✓ hone tak (4-6 minute) ruko.
6. Run kholiye → neeche **Artifacts → Samay-Sarni-APKs** download kijiye → zip extract: andar dono APK milengi.
7. APK phone me bhejiye, kholiye, "Install unknown apps" allow kijiye, Install. (Play Protect warning par **Install anyway**.)

Android Studio se bhi ban sakti hain: **Build → Select Build Variant** (adminDebug / teacherDebug) → **Build APK(s)**.

## Shikshak ko sirf apni sarni kaise den
1. Principal ki app: **Aur → सुरक्षा व शिक्षक पहुँच**.
2. (Chahein to pehle **PIN सेट करें**: tab se badlav ke liye PIN lagega. Recovery code kahin likh lijiye.)
3. Shikshak ke naam ke saamne **कोड भेजें** dabaiye → WhatsApp me us shikshak ko bhej dijiye. (Ya **फ़ाइल** se `.json` file, ya **सभी शिक्षकों की फ़ाइलें (ZIP)**.)
4. Shikshak apne phone me `Samay-Sarni-Shikshak.apk` install karke kholta hai → **कोड चिपकाएँ** me message paste karke **सारणी लोड करें** (ya file chunta hai).
5. Sarni badalne par naya code bhej dijiye; shikshak **Aur → नई सारणी फ़ाइल / कोड लोड करें** se update kar leta hai.

Asli rok isliye hai ki shikshak ki app me sirf uski apni sarni ka data hota hai. PIN sirf principal ke phone ko surakshit rakhta hai.

## Automatic time table
**Aur → स्वचालित सारणी बनाएँ**: har class ke liye subject, shikshak aur hafte ke kaalaansh bharein (ya "मौजूदा सारणी से भरें"), seting chunein
(ek subject roz bar-bar na aaye, har din ek hi kaalaansh, shikshak ke max/lagatar kaalaansh, shikshak kis din uplabdh nahi, koi kaalaansh tay), phir **सारणी बनाएँ**.
App bina clash ki sarni banati hai; jo kaalaansh nahi lag paate unki list batati hai. **सारणी में लगाएँ** ke baad har kaalaansh hath se badal sakte hain; **वापस** se pehle jaisa ho jata hai.

## Reports
**Aur → रिपोर्ट** (aur History me): class-wise, teacher-wise, master, teacher-load → **PDF / प्रिंट** (Android print window: printer ya "Save as PDF"), **Word (.docx)**, **Excel (.xlsx)**, HTML.

## App update karna
`app/src/admin/assets/index.html` aur `app/src/teacher/assets/index.html` badal kar `app/build.gradle` me `versionCode` badhaiye, dobara build kijiye aur purani app ke upar install kijiye (data bana rahega).

## Zaroori baatein
- Data phone ki app storage me rehta hai: app **uninstall** karne par chala jata hai. **Aur → डेटा → Backup** se time-time par backup lijiye.
- Fonts internet hone par load hote hain; offline me phone ka default Devanagari font dikhega.
- Package id: `com.samay.sarni` (admin), `com.samay.sarni.teacher` (shikshak). Minimum Android 5.0.
