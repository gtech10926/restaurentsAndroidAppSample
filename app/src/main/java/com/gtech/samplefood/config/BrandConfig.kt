package com.gtech.samplefood.config

import androidx.annotation.DrawableRes

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  WHITE-LABEL BRANDING — edit this file to re-brand the app for another client.
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Everything the customer sees as "the restaurant" (name, logo, tagline, colours,
 * contact details, hours, order-ID prefix) is read from here. The menu, coupons
 * and sample orders live in `data/mock/MockData.kt`.
 *
 * Also update for a new client (Android resources can't read Kotlin values):
 *  • res/values/strings.xml      → app_name (launcher label)
 *  • res/values/colors.xml       → brand_* colours (system splash background)
 *  • res/drawable/ic_launcher_*.xml / ic_splash_mark.xml → launcher & splash icon
 *
 * All values below are FICTIONAL demo data.
 */
object BrandConfig {

    // ── Identity ───────────────────────────────────────────────────────────
    const val APP_NAME = "Saffron Kitchen"
    /** Large line of the wordmark logo. */
    const val WORDMARK_TITLE = "Saffron"
    /** Small, letter-spaced line under the wordmark. */
    const val WORDMARK_SUBTITLE = "KITCHEN"
    const val TAGLINE = "Delicious Food. Easy Ordering."
    const val CUISINE = "Indian, North Indian, South Indian and Chinese"
    const val ABOUT =
        "$APP_NAME serves freshly cooked North Indian, South Indian, biryani and Indo-Chinese favourites, " +
            "with breads baked to order in the tandoor. Customers can browse the menu, customise dishes, " +
            "order for delivery or pickup and track every order."

    /**
     * Optional client logo (put a PNG/WebP/vector in res/drawable and reference it here).
     * When null, the built-in drawn food mark is used.
     */
    @DrawableRes
    val LOGO_RES: Int? = null

    // ── Contact & hours (fictional) ────────────────────────────────────────
    const val ADDRESS = "No. 21, Lotus Lane, 4th Cross, Bengaluru – 560001 (fictional demo address)"
    const val CITY = "Bengaluru"
    const val PHONE = "+91 90000 00000"
    const val WHATSAPP = "+91 90000 00000"
    const val EMAIL = "hello@saffronkitchen.demo"
    const val OPENING_TIME = "10:00 AM"
    const val CLOSING_TIME = "11:00 PM"

    // ── Ordering ───────────────────────────────────────────────────────────
    /** Order IDs look like SK-2026-1007. */
    const val ORDER_ID_PREFIX = "SK"
    const val DEMO_UPI_ID = "saffronkitchen@demo-upi"

    // ── Demo labelling ─────────────────────────────────────────────────────
    const val DEVELOPER = "G-TECH"
    const val DEMO_LABEL = "DEMO VERSION – Demo Data"
    const val DEMO_DISCLAIMER =
        "This application is a demonstration created by $DEVELOPER. All restaurant information, menu items, prices, " +
            "customers, reviews, orders and payments are fictional. No real transactions or orders are processed."

    // ── Palette (ARGB) — shades and tints are derived automatically ────────
    object Palette {
        const val PRIMARY = 0xFF173F35      // deep forest green
        const val SECONDARY = 0xFFFFF8ED    // warm cream
        const val ACCENT = 0xFFF39A38       // saffron orange
        const val BACKGROUND = 0xFFF7F6F1
        const val TEXT = 0xFF20231F
    }
}
