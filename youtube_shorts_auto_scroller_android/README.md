# YouTube Shorts Auto Scroller (Android - AccessibilityService)

এই প্রজেক্টটি আপনার ফোনের **আসল YouTube অ্যাপে** Shorts অটো-সোয়াইপ করার জন্য তৈরি করা হয়েছে।

## ১. GitHub Actions দিয়ে APK বানানোর নিয়ম (পিসিতে Android Studio লাগবে না)
1. [GitHub](https://github.com/new)-এ একটি নতুন Repository তৈরি করুন (Public বা Private)।
2. এই ZIP-এর ভেতরের সব ফাইল (`.github` ফোল্ডারসহ) ওই Repository-তে আপলোড/push করুন।
3. GitHub-এর **Actions** ট্যাবে যান → `Build Android APK` workflow চালু হবে।
4. ২–৩ মিনিট পর বিল্ড শেষ হলে `youtube-shorts-auto-scroller-apk` নামের artifact থেকে **`app-debug.apk`** ডাউনলোড করুন।

## ২. ফোনে ইনস্টল ও ব্যবহার
1. `app-debug.apk` ফোনে ইনস্টল করুন (Unknown sources allow করুন)।
2. অ্যাপ ওপেন করে **Enable Accessibility Service** বাটনে ট্যাপ করুন → **YT Shorts Auto Scroller** চালু (ON) করুন।
   - *(Android 13/14+ হলে প্রথমে App Info → ⋮ → Allow restricted settings অন করতে হতে পারে।)*
3. অ্যাপে ফিরে এসে **Start Automation** ট্যাপ করুন।
4. এটি YouTube অ্যাপের Shorts খুলবে এবং প্রতিটি Short শেষ হওয়ার কাছাকাছি হলে (Progress/SeekBar পেলে) অটোমেটিক পরের Short-এ সোয়াইপ করবে। YouTube অ্যাপ কোনো ডিভাইসে Progress Bar লুকিয়ে রাখলে আপনার দেওয়া **Fallback Swipe Interval** অনুযায়ী সোয়াইপ করবে।
