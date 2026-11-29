# Building LunaOS Launcher from your phone — no PC, no AndroidIDE

The actual compile happens on GitHub's servers, not on your phone. Your
phone's job is: get this code into a GitHub repo, tell GitHub to build it,
then download the finished APK. Three apps do that: a browser, **Termux**,
and your phone's file manager. All free, none of them an IDE.

## 1. Create the GitHub repo (browser)

1. Go to github.com, sign in, tap **+ → New repository**.
2. Name it `LunaOSLauncher`, set it **Public** or **Private** (either works),
   do **not** initialize with a README — this project already has one.
3. Create it. Leave the tab open; you'll need the repo's HTTPS URL
   (`https://github.com/<you>/LunaOSLauncher.git`).

## 2. Make a Personal Access Token (browser)

Regular passwords don't work for `git push` anymore.

1. github.com → profile photo → **Settings → Developer settings →
   Personal access tokens → Tokens (classic) → Generate new token**.
2. Scope: tick **repo**. Expiration: whatever you're comfortable with.
3. Generate, then **copy the token now** — GitHub only shows it once. Paste
   it into your phone's notes app temporarily; delete that note once you've
   used it below.

## 3. Install Termux (not the Play Store version — it's unmaintained there)

Install Termux from **F-Droid** (f-droid.org → search Termux → install).
Open it once it's installed.

## 4. Get this project onto your phone and push it

The chat you got this project from has a **download** button on the zipped
project file — tap it, it lands in your phone's `Downloads` folder. Then in
Termux:

```sh
pkg update -y
pkg install -y git unzip

cd storage/downloads   # Termux's view into your phone's Downloads folder
# first run only: termux-setup-storage, then allow the permission prompt,
# then re-run the cd above

unzip LunaOSLauncher.zip -d ~/lunaos-build
cd ~/lunaos-build/LunaOSLauncher

git init
git add .
git commit -m "LunaOS Launcher 1.0"
git branch -M main
git remote add origin https://github.com/<you>/LunaOSLauncher.git
git push -u origin main
```

When `git push` asks for a password, paste the **token** from step 2, not
your GitHub password.

## 5. Watch it build (browser)

Go to your repo on github.com → **Actions** tab. The push you just did
triggers "Build LunaOS Launcher APK" automatically. Tap into the run and
watch the steps; a full build takes a few minutes. Green check = success.

To rebuild later **without pushing a new commit**: Actions tab → "Build
LunaOS Launcher APK" (left sidebar) → **Run workflow** button → Run workflow.
That's the `workflow_dispatch` trigger in the workflow file, there for
exactly this.

## 6. Download the APK (browser)

1. Open the finished run (green check) in the Actions tab.
2. Scroll to **Artifacts** at the bottom — `LunaOSLauncher-debug`.
3. Tap it. If you don't see a download start, request **desktop site** in
   your browser's menu first — GitHub's mobile layout sometimes hides this
   button, desktop mode does not.
4. It downloads as a `.zip` containing one file: `app-debug.apk`.

## 7. Install it

1. Open your file manager, go to Downloads, extract the zip (most Android
   file managers can unzip directly — look for "Extract" on long-press).
2. Tap `app-debug.apk`.
3. If this is the first APK you've sideloaded, Android will ask to allow
   "install unknown apps" for whichever app opened it (your file manager or
   browser) — allow it, then tap install again.
4. Open the app once, then press the device Home button — Android will ask
   which launcher to use going forward, or use **LunaOS Launcher → Settings
   → Set as default launcher** to trigger that picker directly.

## Notes

- This is a **debug** build (debug-signed, not for the Play Store) — exactly
  right for sideloading onto your own device, which is what this guide does.
- Reinstalling over a previous debug build works fine as long as it's signed
  with the same debug key, which it will be since the same workflow always
  uses the auto-generated debug keystore.
- If step 7 fails with a signature mismatch, you likely have an older build
  installed under the same `applicationId` from a different signing source —
  uninstall the old one first, then install the new APK.
