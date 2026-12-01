# Saffron Kitchen — Android Restaurant Ordering App (Demo)

> **DEMO VERSION – Sample Data.**
> This application is a demonstration created by G-TECH. All restaurant information, menu items, prices,
> customers, reviews, orders and payments are fictional. No real transactions or orders are processed.

A native Android food-ordering app for the fictional restaurant **Saffron Kitchen**
(*Delicious Food. Easy Ordering.*), built by G-TECH to show restaurant owners what their own
branded ordering app can look like. The branding is fully configurable — see *Re-branding* below. Everything runs on the device:
there is no backend, no payment gateway and no SMS / WhatsApp / push messaging. The app does not
even request the `INTERNET` permission — all data and food photography are bundled.

## Requirements

| Tool | Version |
|---|---|
| Android Studio | A recent release with the bundled JBR 21 |
| Android SDK | Platform 37 (compileSdk / targetSdk 37), minSdk 26 (Android 8.0) |
| Gradle | 9.6.0 via wrapper (AGP 9.4.1, Kotlin 2.4.10, KSP 2.3.12) |

## Build & run

```bash
# From the project root
./gradlew :app:assembleDebug          # debug APK  → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease        # minified release APK (~5 MB), signed with the debug key for side-loading
./gradlew :app:testDebugUnitTest      # 16 unit tests: pricing, coupons, search/filter, validation, order flow
adb install -r app/build/outputs/apk/release/app-release.apk
```

If `java` is not on your PATH, use Android Studio's JDK: `JAVA_HOME=/opt/android-studio/jbr ./gradlew …`.
Or simply open the folder in Android Studio and press **Run**.

## Suggested demo walkthrough (≈5 minutes)

1. **Splash → onboarding** (three screens, Skip / Next / Get Started).
2. **Home** — active-order card, offer carousel, categories, Today's Special, Popular, Best Sellers,
   Recommended, Customer Favourites and restaurant info (Call / WhatsApp show demo previews).
3. **Search** (tap the search bar) → type *paneer*; try the **Veg / Non-veg** chips and **Sort**.
4. Open **Paneer Tikka** → choose *8 pieces*, add *Extra cheese*, change spice and quantity — the price updates live.
5. **Cart** → apply **WELCOME20** (20% off up to ₹150 above ₹299). Try *FESTIVE50* to show an expired-coupon error.
6. **Checkout** → Delivery vs Pickup, saved addresses (add / edit), delivery instructions, payment method.
7. Pay with **UPI – Demo** → *Simulate Failed Payment* → *Try Again* → *Simulate Successful Payment*.
8. **Order confirmation** → **Track Order**: the status advances automatically every ~20 s, or use
   *Demo controls → Simulate next status*.
9. **My Orders** → Current / Completed / Cancelled tabs, **Reorder** restores the exact customisation.
10. **Profile → Demo controls** → switch the restaurant **closed** to show ordering being blocked;
    **Reset demo data** restores the original sample data before the next presentation.

## Demo data at a glance

* 34 dishes across 9 categories (Starters, Main Course, Biryani, North Indian, South Indian, Breads,
  Chinese, Beverages, Desserts); one dish (Chocolate Brownie) is intentionally *sold out*.
* Coupons: `WELCOME20`, `WEEKEND10`, `FIRSTORDER` (active) and `FESTIVE50` (expired).
* Pricing: 5% GST on the discounted subtotal; delivery fee ₹40, free above ₹499; minimum ₹149 for delivery.
* Six preloaded orders `SK-2026-1001…1006` (delivered, picked up, cancelled, one being prepared);
  new orders continue from `SK-2026-1007`.
* Demo customer *Aarav Sharma*, `+91 98765 43210`, `aarav.sharma@example.com` — all placeholders.

All of it lives in one place: [`MockData.kt`](app/src/main/java/com/gtech/samplefood/data/mock/MockData.kt).

## What is simulated

| Feature | Behaviour in the demo |
|---|---|
| UPI / card payment | Clearly labelled demo screen with *success* and *failure* buttons. No card number, UPI PIN or bank credential is ever requested. |
| Order tracking | Status changes are generated on-device; no GPS tracking is claimed. |
| WhatsApp ordering / chat | Shows a message preview dialog; WhatsApp is never opened. |
| Call restaurant | Shows the (placeholder) number; no call is placed. |
| Notifications | In-app list only; no push / SMS. |

## Re-branding for another client

All restaurant identity is in **one file**:
[`config/BrandConfig.kt`](app/src/main/java/com/gtech/samplefood/config/BrandConfig.kt)

| What | Where |
|---|---|
| Name, wordmark, tagline, cuisine, about text | `BrandConfig` identity block |
| Logo | Draw-in-code mark by default; set `BrandConfig.LOGO_RES = R.drawable.client_logo` to use the client's logo |
| Address, phone, WhatsApp, email, opening hours | `BrandConfig` contact block |
| Order ID prefix (`SK-2026-1007`), demo UPI ID | `BrandConfig` ordering block |
| Colours | `BrandConfig.Palette` — five values; darker shades and tints are derived automatically |
| Menu, categories, prices, coupons, banners, sample customer & orders | `data/mock/MockData.kt` |
| Food photos | `res/drawable-nodpi/` (credit new images in `docs/IMAGE_CREDITS.md` + `assets/image_credits.json`) |
| Launcher label | `res/values/strings.xml` → `app_name` |
| Launcher / system-splash icon & colour | `res/drawable/ic_launcher_*.xml`, `ic_splash_mark.xml`, `res/values/colors.xml` |
| Package ID (to install several client demos side by side) | `applicationId` in `app/build.gradle.kts` |

After editing, run **Profile → Reset demo data** (or reinstall) so seeded orders and notifications pick up the new name.

## Scope note

The restaurant **web admin dashboard** described in the original brief was deliberately left out of
this delivery at the client's request — this repository contains the customer Android app only.
The central mock data and repository interfaces are structured so that a dashboard or real backend
can be added later (see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)).

## Credits

Food photography: Wikimedia Commons contributors, used under Creative Commons licences —
see [docs/IMAGE_CREDITS.md](docs/IMAGE_CREDITS.md) (also shown in-app under *About → Photo credits*).
Fonts: DM Serif Display and Plus Jakarta Sans (SIL Open Font License).
