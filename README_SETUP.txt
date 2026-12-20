FitTrack v2 (naya design) - kaise use karein
=============================================

Is zip mein sirf source files hain (Java + res + manifest). Gradle files nahi hain,
isliye apne PURANE FitTrack project mein copy karni hain.
Package wahi hai: pk.edu.uni.fittrack

STEPS
1. Apne FitTrack project ka backup le lo (folder copy kar lo).
2. Android Studio band karo.
3. Is zip ka app/src/main folder apne project ke app/src/main mein copy karo
   (Replace / Overwrite karna):
     - java/pk/edu/uni/fittrack/   (5 Java files)
     - res/values/                 (colors, strings, themes)
     - res/drawable/
     - res/layout/
     - res/layout-land/
     - res/menu/
     - AndroidManifest.xml
   mipmap folders (launcher icon) ko mat chhedna, wo tumhare project ke hi rehne hain.
4. Agar res/values-night/themes.xml hai to usay delete kar do.
5. Android Studio kholo -> File > Sync Project with Gradle Files
6. Build > Clean Project, phir Build > Rebuild Project
7. Run karo.

Test: Name Ali, Age 20, Male, Height 170, Weight 65 -> BMI 22.5 (Normal)
