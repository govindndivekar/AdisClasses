# Quick Start Guide

## Your WebView App is Ready!

The debug APK has been successfully built and is located at:
```
F:\Claude\AdiClasses\app\build\outputs\apk\debug\app-debug.apk
```

## Next Steps

### 1. Configure Your Website (REQUIRED)

Edit the configuration file: `app/src/main/res/values/config.xml`

```xml
<string name="website_url">https://www.yourwebsite.com</string>
<string name="app_name">Your Education App</string>
```

Replace `https://www.yourwebsite.com` with your actual website URL.

### 2. Test the App

**Option A: Install on Physical Device**
1. Enable USB Debugging on your Android phone
2. Connect phone to computer via USB
3. Run: `adb install app/build/outputs/apk/debug/app-debug.apk`
4. Or simply copy the APK to your phone and install it

**Option B: Use Android Emulator**
1. Open Android Studio
2. Click the "Run" button (green play icon)
3. Select an emulator or create a new one
4. The app will install and launch automatically

### 3. Customize the App (Optional)

#### Change Package Name
Edit `app/build.gradle.kts`:
```kotlin
namespace = "com.yourcompany.yourappname"
applicationId = "com.yourcompany.yourappname"
```
Then update the package name in all `.kt` files.

#### Change App Icon
- Replace launcher icons in `app/src/main/res/mipmap-*` folders
- Or use Android Studio: Right-click `res` → New → Image Asset

#### Change App Colors
Edit `app/src/main/java/com/yourcompany/webviewapp/ui/theme/Color.kt`

### 4. Build Release APK (For Production)

When ready to publish to Play Store:

```bash
# Generate signing key (one time only)
keytool -genkey -v -keystore my-release-key.keystore -alias my-key-alias -keyalg RSA -keysize 2048 -validity 10000

# Build release APK
./gradlew assembleRelease
```

The release APK will be at: `app/build/outputs/apk/release/app-release.apk`

## Features Included

- ✅ WebView with WordPress optimization
- ✅ JavaScript enabled
- ✅ Cookie/session management (login persistence)
- ✅ File downloads
- ✅ Responsive design for all screen sizes
- ✅ Back button navigation
- ✅ Material 3 design
- ✅ Android 5.0+ support (99% device coverage)

## Configuration Options

In `app/src/main/res/values/config.xml`:

- `website_url`: Your website URL
- `app_name`: App name shown to users
- `allow_external_links`: Allow links to other domains (true/false)
- `enable_downloads`: Allow file downloads (true/false)

## Troubleshooting

### App shows "Web page not available"
- Check internet connection
- Verify the URL in config.xml is correct
- Make sure the URL starts with `https://` or `http://`

### Login not working
- Cookies are already enabled, check if your website supports mobile browsers

### Build errors
- See the detailed README.md for troubleshooting steps
- Check the "Gradle Distribution Download Error" section if you see permission errors

## Support

For detailed documentation, see `README.md` in the project root.

## What's Next?

1. Test the app with your website
2. Customize branding (name, icon, colors)
3. Build release APK
4. Publish to Google Play Store

Happy coding!
