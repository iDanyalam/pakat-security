package com.pakat.messenger.engine

/**
 * قواعد خالص (بدون اندروید) برای کارهای ناوبری که از لمس کاربر می‌آیند.
 *
 * ریشه‌ی «صفحه‌ی خالی با Back از گفتگو و لمس فوری منو» (۲.۷.۴): هنگام برگشت از صفحه‌ی گفتگو، NavHost
 * گفتگو را با انیمیشن محو می‌کند و در تمام این مدت صفحه‌ی گفتگو هنوز روی صفحه‌ی اصلی کشیده می‌شود و لمس
 * می‌گیرد. دکمه‌ی بازگشت گفتگو (←) و دکمه‌ی منو (☰) هر دو در همان گوشه‌ی بالای صفحه‌اند، پس لمس فوری
 * «منو» در واقع دوباره به دکمه‌ی بازگشتِ گفتگوی در حال خروج می‌خورد و popBackStack() دوم صفحه‌ی اصلی
 * (گفتگوها) را هم از پشته بیرون می‌انداخت؛ پشته خالی می‌شد و NavHost هیچ صفحه‌ای نمی‌کشید.
 *
 * قاعده: فقط صفحه‌ای که «مستقر» است (entry فعلی پشته و در وضعیت RESUMED، یعنی انیمیشن ورودش تمام شده)
 * حق ناوبری دارد، و بازگشت هرگز آخرین صفحه‌ی پشته را بیرون نمی‌اندازد.
 */
object NavGuard {

    /** لمسی که صفحه‌ای را عوض می‌کند (رفتن به صفحه‌ی دیگر) فقط از صفحه‌ی مستقر پذیرفته می‌شود. */
    fun canNavigate(isResumed: Boolean, isCurrentEntry: Boolean): Boolean = isResumed && isCurrentEntry

    /** بازگشت: فقط از صفحه‌ی مستقر و فقط اگر صفحه‌ای زیر آن در پشته باشد (صفحه‌ی اصلی هرگز بیرون نمی‌رود). */
    fun canPop(isResumed: Boolean, isCurrentEntry: Boolean, hasPreviousEntry: Boolean): Boolean =
        canNavigate(isResumed, isCurrentEntry) && hasPreviousEntry

    enum class DrawerTap { OPEN, DEFER, IGNORE }

    /**
     * لمس دکمه‌ی منو: صفحه‌ی مستقر → باز شود؛ صفحه‌ی فعلی که هنوز در حال ورود است → بعد از پایان انیمیشن
     * باز شود؛ صفحه‌ای که دیگر فعلی نیست (در حال خروج) → نادیده گرفته شود.
     */
    fun drawerTap(isResumed: Boolean, isCurrentEntry: Boolean): DrawerTap = when {
        !isCurrentEntry -> DrawerTap.IGNORE
        isResumed -> DrawerTap.OPEN
        else -> DrawerTap.DEFER
    }

    /** پشته‌ی بدون هیچ صفحه‌ی قابل نمایش (فقط خود گراف یا هیچ) باید به صفحه‌ی اصلی برگردد. */
    fun needsHomeRecovery(graphReady: Boolean, visibleEntryCount: Int): Boolean = graphReady && visibleEntryCount == 0
}
