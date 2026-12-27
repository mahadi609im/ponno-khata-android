# 📒 Ponno Khata (Android app)

This app opens the live website (https://ponno-khata.maha609im.workers.dev/) inside a WebView.
A new version of the website appears in the app without a new APK.

## 🚀 Build the APK
1. Create an empty GitHub repo named `ponno-khata-android`.
2. Push this folder to it:
   ```bash
   git init -b main
   git add .
   git commit -m "Add Android app"
   git remote add origin https://github.com/mahadi609im/ponno-khata-android.git
   git push -u origin main
   ```
3. Open the **Actions** tab → **Build APK** → download `ponno-khata-apk`.
4. Unzip it and install `app-release.apk` on your phone.

## 🔑 Use your own signing key (recommended)
Without it, each build has a new key, so you must uninstall the old app before installing.

1. Create the key once (needs Java):
   ```bash
   keytool -genkeypair -keystore ponno.jks -alias ponno -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convert it to text: `base64 -w0 ponno.jks` (macOS: `base64 -i ponno.jks`).
3. Repo → **Settings → Secrets and variables → Actions**, add:
   - `KEYSTORE_BASE64`: the text from step 2
   - `KEYSTORE_PASSWORD`: the password from step 1
4. Keep `ponno.jks` safe and **never commit it**.
