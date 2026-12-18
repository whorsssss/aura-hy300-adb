# Building Aura Home

The complete app consists of [Home.java](Home.java) and [AndroidManifest.xml](AndroidManifest.xml). Artwork is drawn on Android Canvas. No libraries or external assets are required.

The published APK was built with ECJ (Java 8), D8, Apktool 3.0.3 and Uber APK Signer 1.3.0. Recompiling the Java source with the original ECJ and D8 tools reproduced the packaged classes.dex byte for byte. The following Android SDK workflow is an alternative for local builds. It uses your own key and will produce a different checksum.

## Windows PowerShell

Install JDK 17 and the Android SDK with Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. Run from the launcher folder. Use a fresh output directory. Stop on any error.

```powershell
$bt = "$env:ANDROID_HOME\build-tools\35.0.0"
$android = "$env:ANDROID_HOME\platforms\android-35\android.jar"
New-Item -ItemType Directory build,build/classes,build/dex
javac -encoding UTF-8 -source 8 -target 8 -classpath $android -d build/classes Home.java
$classes = (Get-ChildItem build/classes -Recurse -Filter *.class).FullName
& "$bt\d8.bat" --min-api 23 --lib $android --output build/dex $classes
& "$bt\aapt2.exe" link -I $android --manifest AndroidManifest.xml -o build/unsigned.apk
jar uf build/unsigned.apk -C build/dex classes.dex
& "$bt\zipalign.exe" -f 4 build/unsigned.apk build/aligned.apk
```

Generate a key once. Keep it private, backed up and outside the repository. Reuse it for your updates.

```powershell
$key = "$HOME\aura-home.jks"
keytool -genkeypair -keystore $key -alias aura -keyalg RSA -keysize 3072 -validity 10000
& "$bt\apksigner.bat" sign --ks $key --ks-key-alias aura --out build/AuraHome.apk build/aligned.apk
& "$bt\apksigner.bat" verify --verbose --print-certs build/AuraHome.apk
```

Use build/AuraHome.apk for your local install. A self-signed build cannot update the included debug APK in place. [Restore the stock launcher](../README.md#restore) before removing a differently signed copy.
