# Aura Home for Aura HY300

A lightweight Android home screen for the **Aura HY300 projector**. Eight remote-friendly shortcuts, no ads, no background services and no requested Android permissions. Tested on one RK3326 unit running Android 11 with 1 GB RAM.

**[Download AuraHome.apk](https://github.com/whorsssss/aura-hy300-adb/raw/refs/heads/main/launcher/AuraHome.apk)** · [Java source](launcher/Home.java) · [Manifest](launcher/AndroidManifest.xml) · [Build from source](launcher/BUILD.md) · [Русская инструкция по ADB](README.ru.md)

![Aura Home on the HY300 projector](AuraHome.png)

> **Before installing** — Keep the original launcher installed and enabled. Aura Home opens it for HDMI and projector settings. The APK is the original **debug-signed** v1.0 build with Russian labels. Verify the checksum below before installing. A debug certificate is not proof of publisher identity.

[Connect](#connect) · [Install and test](#install) · [Set as Home](#default) · [Restore stock Home](#restore) · [Troubleshooting](#help)

## What changes

| | Stock Home | Aura Home |
|---|---|---|
| Idle process memory on our unit | ~64 MB | ~37–43 MB |
| Home button | Original projector menu | Eight shortcuts when selected as default |
| HDMI access | Built in | Open the bottom-right tile or press Menu |

The measured difference was **21–27 MB per launcher process**. Opening HDMI can leave both launchers in memory. We tested Home and all eight shortcuts. Persistence after a cold boot was not verified.

Use the D-pad to move, OK to open and Back to return the selection to Lampa. Shortcuts target YouTube TV, Lampa, Chrome, AirPin(PRO), the Rockchip file browser, Google Play, TV settings and the stock menu. These apps are **not bundled**. Package names are specific to the tested firmware. Installing the APK does not disable apps or change system animation settings.

<a id="connect"></a>
## 1. Connect without USB

Download [Android Platform-Tools](https://developer.android.com/tools/releases/platform-tools) and extract them. Save the APK as `AuraHome.apk` next to `adb.exe`. Open PowerShell in that directory. Keep the same window open until you finish.

1. Connect both devices to a trusted local network. On the projector, open **Developer options → Wireless debugging**. If Developer options is hidden, press Build number seven times in About.
2. On our unit, ping worked but TCP port 5555 refused connections with error 10061. After selecting **Change mode → Wireless debugging → Apply** in [App Manager](https://github.com/MuntashirAkon/AppManager/releases) on the projector, we saw the connection service. Skip App Manager if the service is already visible.
3. Run the following commands.

```powershell
.\adb.exe start-server
.\adb.exe mdns services
```

If pairing is required, select **Pair device with pairing code** on the projector. Use the address from that dialog and enter the one-time code when prompted. Skip this command if already paired.

```powershell
.\adb.exe pair 192.0.2.10:41235
```

Replace both example addresses with your own. For **connect**, use the current address from the main Wireless debugging screen or the `_adb-tls-connect._tcp` line. The pairing port is different. Our connection port was 37383 and can change after a restart.

```powershell
$device = '192.0.2.10:37383'
.\adb.exe connect $device
.\adb.exe devices -l
.\adb.exe -s $device shell getprop ro.product.model
```

Check for status `device` and confirm the model. If ADB connected automatically, set `$device` to the matching identifier in the first column of `devices -l`. See [Android wireless debugging](https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi) for pairing details.

<a id="install"></a>
## 2. Save the original Home and test the APK

**Do this before changing Home.** Save the component printed below somewhere outside PowerShell. If it points to a chooser, another launcher or Aura Home, select the original launcher in Android settings and check again. Do not overwrite a previously saved stock component.

```powershell
.\adb.exe -s $device shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

Verify the original download. Stop if the result is `False`.

```powershell
$expected = '4889bc9ac755bfd192a8a4051654ea42c29b52ee791836fb3d000ba62ff481fa'
(Get-FileHash .\AuraHome.apk -Algorithm SHA256).Hash -eq $expected
```

Install the app and wait for `Success`. Then launch it once without setting a default.

```powershell
.\adb.exe -s $device install --no-incremental .\AuraHome.apk
.\adb.exe -s $device shell am start -n local.aura.home/.Home
```

Test the D-pad, OK, Settings and **Меню и HDMI** (bottom right). If the original menu fails to open, keep the stock launcher as default. If Android asks for a Home app during testing, choose the stock launcher or **Just once**.

<a id="default"></a>
## 3. Make Aura Home the default

Only continue after the shortcuts work and you have saved the original component.

```powershell
.\adb.exe -s $device shell cmd package set-home-activity --user 0 local.aura.home/.Home
.\adb.exe -s $device shell input keyevent 3
.\adb.exe -s $device shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

The eight tiles should appear. Confirm that the resolved package is `local.aura.home`. Press Home on the remote as a second check.

<a id="restore"></a>
## 4. Restore stock Home

**With the remote**, open **Настройки** (Settings) → Apps → Default apps → Home app, if available. Choose the original launcher and press Home. Opening the HDMI tile alone does not change the default.

**With ADB**, reconnect if necessary. Replace the example below with the exact component you saved in step 2. This example is specific to our firmware.

```powershell
$stock = 'com.chiptrip.tvlauncher.rk.zx/com.chiptrip.tvlauncher.activity.HomeActivity'
.\adb.exe -s $device shell cmd package set-home-activity --user 0 $stock
.\adb.exe -s $device shell input keyevent 3
.\adb.exe -s $device shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

Confirm that the original component is selected and that Home and HDMI work. If either check fails, keep Aura Home installed. Once verified, you can leave Aura Home installed or remove it for user 0.

```powershell
.\adb.exe -s $device shell pm uninstall --user 0 local.aura.home
```

When finished, run `.\adb.exe disconnect $device` and turn off Wireless debugging on the projector.

<a id="help"></a>
## Troubleshooting

| Symptom | Next step |
|---|---|
| Port 5555 refuses connections | Check the current TLS connection port with `adb mdns services`. USB was not needed. The original USB issue remains undiagnosed. |
| No mDNS entries | Check Wi-Fi client isolation. Try the IP and port on the main Wireless debugging screen directly. |
| A tile shows “Не удалось открыть” | The target app or activity is missing. Check the `pkgs` array and explicit activity names in [Home.java](launcher/Home.java). |
| Installation reports an existing package | Check the installed version first. For a trusted same-key update, use `install --no-incremental -r`. For a signature mismatch, restore stock Home before removing the old build. |
| Home reverts after reboot | Check the resolved Home component again. Some firmware versions may override the default. |
