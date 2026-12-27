package com.abidarteam.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.abidarteam.JalaliCalendar
import com.abidarteam.R
import com.abidarteam.reminder.ReminderFrequency
import org.joda.time.Days
import org.joda.time.LocalDate
import org.joda.time.Period
import org.joda.time.PeriodType

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

fun toPersianNumbers(input: String): String {
    return input
        .replace('0', '۰')
        .replace('1', '۱')
        .replace('2', '۲')
        .replace('3', '۳')
        .replace('4', '۴')
        .replace('5', '۵')
        .replace('6', '۶')
        .replace('7', '۷')
        .replace('8', '۸')
        .replace('9', '۹')
}

fun getShamsiMonthName(month: Int, isFarsi: Boolean): String {
    val farsiMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )
    val englishMonths = listOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
        "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
    )
    val idx = (month - 1).coerceIn(0, 11)
    return if (isFarsi) farsiMonths[idx] else englishMonths[idx]
}

fun getGregorianMonthName(month: Int, isFarsi: Boolean): String {
    val farsiMonths = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )
    val englishMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val idx = (month - 1).coerceIn(0, 11)
    return if (isFarsi) farsiMonths[idx] else englishMonths[idx]
}

fun formatLocalizedDate(
    gYear: Int,
    gMonth: Int,
    gDay: Int,
    isJalali: Boolean,
    isFarsi: Boolean
): String {
    val raw = if (isJalali) {
        val j = JalaliCalendar.gregorianToJalali(gYear, gMonth, gDay)
        "${j.day} ${getShamsiMonthName(j.month, isFarsi)} ${j.year}"
    } else {
        "$gDay ${getGregorianMonthName(gMonth, isFarsi)} $gYear"
    }
    return if (isFarsi) toPersianNumbers(raw) else raw
}

fun formatNumberLocalized(value: Int, isFarsi: Boolean): String {
    return if (isFarsi) toPersianNumbers(value.toString()) else value.toString()
}

fun formatTimeLocalized(hour: Int, minute: Int, isFarsi: Boolean): String {
    val raw = String.format(java.util.Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    return if (isFarsi) toPersianNumbers(raw) else raw
}

data class BabyAge(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Int,
    val progressFraction: Float,
    val currentYearNumber: Int
)

fun calculateBabyAge(
    birthGy: Int,
    birthGm: Int,
    birthGd: Int,
    currentGy: Int,
    currentGm: Int,
    currentGd: Int
): BabyAge {
    return try {
        val birthDate = LocalDate(birthGy, birthGm, birthGd)
        val currentDate = LocalDate(currentGy, currentGm, currentGd)
        val totalDays = Days.daysBetween(birthDate, currentDate).days
        if (totalDays < 0) {
            return BabyAge(0, 0, 0, 0, 0f, 1)
        }
        val period = Period(birthDate, currentDate, PeriodType.yearMonthDay())
        val years = period.years.coerceAtLeast(0)
        val months = period.months.coerceAtLeast(0)
        val days = period.days.coerceAtLeast(0)

        val currentYearStart = birthDate.plusYears(years)
        val nextYearStart = birthDate.plusYears(years + 1)
        val daysInYear = Days.daysBetween(currentYearStart, nextYearStart).days.coerceAtLeast(1)
        val daysIntoYear = Days.daysBetween(currentYearStart, currentDate).days.coerceAtLeast(0)
        val progress = (daysIntoYear.toFloat() / daysInYear.toFloat()).coerceIn(0f, 1f)

        BabyAge(
            years = years,
            months = months,
            days = days,
            totalDays = totalDays,
            progressFraction = progress,
            currentYearNumber = years + 1
        )
    } catch (_: Exception) {
        BabyAge(0, 0, 0, 0, 0f, 1)
    }
}

data class AppStrings(
    val title: String,
    val babyTitle: String,
    val startDateTitle: String,
    val babyBirthDateTitle: String,
    val currentDateTitle: String,
    val pregnancyAgeFormat: (weeks: Int, days: Int) -> String,
    val babyAgeFormat: (BabyAge) -> String,
    val babyAgeShortFormat: (BabyAge) -> String,
    val babyYearProgressFormat: (yearNum: Int, percent: Int) -> String,
    val babyBirthDateChangedSuccess: String,
    val dateChangedSuccess: String,
    val currentDateChangedSuccess: String,
    val telegramError: String,
    val settingsTitle: String,
    val modeLabel: String,
    val pregnantModeLabel: String,
    val babyModeLabel: String,
    val onboardingTitle: String,
    val onboardingSubtitle: String,
    val onboardingPregnantTitle: String,
    val onboardingPregnantDesc: String,
    val onboardingBabyTitle: String,
    val onboardingBabyDesc: String,
    val onboardingHint: String,
    val languageLabel: String,
    val calendarTypeLabel: String,
    val persianLanguage: String,
    val englishLanguage: String,
    val shamsiCalendar: String,
    val gregorianCalendar: String,
    val confirm: String,
    val cancel: String,
    val today: String,
    val rateDialogTitle: String,
    val rateDialogMessage: String,
    val rateSubmitButton: String,
    val rateBazaarButton: String,
    val rateMyketButton: String,
    val rateLaterExitButton: String,
    val marketNotFoundError: String,
    // Home action row (Baby Mode)
    val playTimeLapseButton: String,
    val photoAlbumButton: String,
    val noFramesYetToast: String,
    // Album screen
    val albumTitle: String,
    val framesCountFormat: (Int) -> String,
    val frameBadgeFormat: (index: Int, ageShort: String) -> String,
    val emptyAlbumTitle: String,
    val emptyAlbumSubtitle: String,
    val takePhotoShort: String,
    val galleryShort: String,
    val timeLapseShort: String,
    val frameDetailTitle: String,
    val noteLabel: String,
    val noteHint: String,
    val saveNote: String,
    val noteUpdatedToast: String,
    val saveToGallery: String,
    val savedToGalleryToast: String,
    val exportGalleryErrorToast: String,
    val deleteFrame: String,
    val frameDeletedToast: String,
    val photoImportedToast: String,
    val photoImportErrorToast: String,
    // Ghost Camera screen
    val cameraTitle: String,
    val ghostOverlayLabel: String,
    val ghostOpacityFormat: (Int) -> String,
    val cameraPermissionTitle: String,
    val cameraPermissionMessage: String,
    val grantPermission: String,
    val previewTitle: String,
    val retakePhoto: String,
    val savePhoto: String,
    val photoSavedToast: String,
    val captureErrorToast: String,
    // Reminder settings
    val reminderTitle: String,
    val reminderSubtitle: String,
    val reminderDaily: String,
    val reminderWeekly: String,
    val reminderMonthly: String,
    val reminderTimeLabel: String,
    val reminderTimeTitle: String,
    val reminderNotificationTitle: String,
    val reminderNotificationBody: String,
    val notificationPermissionDeniedToast: String,
    // Time-Lapse Player & Export
    val playerTitle: String,
    val frameCounterFormat: (current: Int, total: Int) -> String,
    val watermarkToggleLabel: String,
    val saveVideoShort: String,
    val shareShort: String,
    val doneShort: String,
    val retryShort: String,
    val exportingVideoFormat: (Int, Int) -> String,
    val videoSavedToast: String,
    val videoExportErrorToast: String,
    val videoNoFramesError: String,
    // Bottom Navigation & Hiddify-style Home / Settings
    val navHome: String,
    val navSettings: String,
    val quickActionsLabel: String,
    val resetToToday: String,
    val resetToTodaySuccess: String,
    val telegramChannelTitle: String,
    val telegramChannelSubtitle: String,
    val aboutTitle: String,
    val aboutDescription: String,
    val versionLabel: String,
    val reminderEnabledShort: String,
    val reminderDisabledShort: String,
    val changeDateHint: String,
    val pregnancyAgeLabel: String,
    val babyAgeLabel: String,
    val rateSubtitle: String,
    val fontSizeLabel: String,
    val fontSizeDialogTitle: String,
    val fontSizeSmall: String,
    val fontSizeNormal: String,
    val fontSizeMediumLarge: String,
    val fontSizeLarge: String,
    val fontSizePreviewTitle: String,
    val fontSizePreviewBody: String,
    val fontSizeLimitHint: String,
    // In-app update (Cafe Bazaar & Myket)
    val updateTitle: String,
    val updateRowSubtitle: String,
    val updateChecking: String,
    val updateUpToDateTitle: String,
    val updateUpToDateMessage: String,
    val updateAvailableTitle: String,
    val updateAvailableMessage: String,
    val updateDownloadedTitle: String,
    val updateDownloadedMessage: String,
    val updateNowButton: String,
    val installUpdateButton: String,
    val updateChooseMarketTitle: String,
    val updateChooseMarketMessage: String,
    val updateFromBazaarButton: String,
    val updateFromMyketButton: String,
    val updateOpenBazaarPageButton: String,
    val updateErrorTitle: String,
    val updateErrorMessage: String,
    val updateMyketLaunchedToast: String
) {
    fun cadenceLabel(frequency: ReminderFrequency): String = when (frequency) {
        ReminderFrequency.DAILY -> reminderDaily
        ReminderFrequency.WEEKLY -> reminderWeekly
        ReminderFrequency.MONTHLY -> reminderMonthly
    }
}

val PersianStrings = AppStrings(
    title = "هفته شمار بارداری",
    babyTitle = "رشد کودک من",
    startDateTitle = "تاریخ شروع بارداری",
    babyBirthDateTitle = "تاریخ تولد نوزاد",
    currentDateTitle = "تاریخ روز جاری",
    pregnancyAgeFormat = { weeks, days -> "سن بارداری $weeks هفته و $days روز" },
    babyAgeFormat = { age ->
        val raw = when {
            age.years == 0 && age.months == 0 -> "سن کودک ${age.days} روز"
            age.years == 0 && age.days == 0 -> "سن کودک ${age.months} ماه"
            age.years == 0 -> "سن کودک ${age.months} ماه و ${age.days} روز"
            age.months == 0 && age.days == 0 -> "سن کودک ${age.years} سال"
            age.days == 0 -> "سن کودک ${age.years} سال و ${age.months} ماه"
            age.months == 0 -> "سن کودک ${age.years} سال و ${age.days} روز"
            else -> "سن کودک ${age.years} سال و ${age.months} ماه و ${age.days} روز"
        }
        toPersianNumbers(raw)
    },
    babyAgeShortFormat = { age ->
        val raw = when {
            age.years == 0 && age.months == 0 -> "${age.days} روزه"
            age.years == 0 -> "${age.months} ماه و ${age.days} روز"
            age.months == 0 -> "${age.years} سال و ${age.days} روز"
            else -> "${age.years} سال و ${age.months} ماه"
        }
        toPersianNumbers(raw)
    },
    babyYearProgressFormat = { yearNum, percent ->
        toPersianNumbers("$percent٪ از سال $yearNum زندگی کودک")
    },
    babyBirthDateChangedSuccess = "تاریخ تولد نوزاد تغییر یافت",
    dateChangedSuccess = "تاریخ شروع بارداری تغییر یافت",
    currentDateChangedSuccess = "تاریخ روز جاری تغییر یافت",
    telegramError = "خطا در باز کردن کانال تلگرام",
    settingsTitle = "تنظیمات",
    modeLabel = "وضعیت شما",
    pregnantModeLabel = "باردار هستم",
    babyModeLabel = "نوزاد دارم",
    onboardingTitle = "به «مادر یار» خوش آمدید",
    onboardingSubtitle = "لطفاً وضعیت فعلی خود را انتخاب کنید تا برنامه متناسب با نیاز شما تنظیم شود:",
    onboardingPregnantTitle = "باردار هستم",
    onboardingPregnantDesc = "محاسبه دقیق هفته و روز بارداری با نوار پیشرفت ۴۰ هفته‌ای",
    onboardingBabyTitle = "نوزاد دارم (پس از تولد)",
    onboardingBabyDesc = "محاسبه سن کودک، آلبوم رشد، دوربین شبح و ساخت فیلم رشد",
    onboardingHint = "هر زمان می‌توانید از منوی تنظیمات، وضعیت خود را تغییر دهید.",
    languageLabel = "زبان برنامه",
    calendarTypeLabel = "نوع تقویم",
    persianLanguage = "فارسی",
    englishLanguage = "English",
    shamsiCalendar = "هجری شمسی",
    gregorianCalendar = "میلادی",
    confirm = "تایید",
    cancel = "لغو",
    today = "امروز",
    rateDialogTitle = "ثبت نظر و حمایت از ما",
    rateDialogMessage = "مامان عزیز، امیدواریم برنامه «مادر یار» برایتان مفید بوده باشد. لطفاً با ثبت ۵ ستاره و نظر خود، از ما حمایت کنید ❤️",
    rateSubmitButton = "ثبت امتیاز و نظر ⭐",
    rateBazaarButton = "ثبت نظر در کافه‌بازار ⭐",
    rateMyketButton = "ثبت نظر در مایکت ⭐",
    rateLaterExitButton = "فعلاً نه، خروج از برنامه",
    marketNotFoundError = "برنامه بازار یا مایکت روی گوشی شما نصب نیست",
    playTimeLapseButton = "پخش فیلم رشد",
    photoAlbumButton = "آلبوم عکس",
    noFramesYetToast = "هنوز عکسی ثبت نشده است! اولین عکس رشد کودک را بگیرید",
    albumTitle = "آلبوم رشد کودک",
    framesCountFormat = { count -> toPersianNumbers("$count عکس") },
    frameBadgeFormat = { idx, ageShort -> toPersianNumbers("#$idx • ") + ageShort },
    emptyAlbumTitle = "آلبوم رشد کوچولویتان خالی است",
    emptyAlbumSubtitle = "از بدو تولد با دوربین شبح عکس‌های هم‌تراز بگیرید یا از گالری اضافه کنید تا فیلم رشد کودک را بسازید.",
    takePhotoShort = "ثبت عکس",
    galleryShort = "گالری",
    timeLapseShort = "پخش فیلم رشد",
    frameDetailTitle = "جزئیات عکس",
    noteLabel = "یادداشت",
    noteHint = "یک خاطره کوتاه از این روز کودک بنویسید...",
    saveNote = "ذخیره یادداشت",
    noteUpdatedToast = "یادداشت ذخیره شد",
    saveToGallery = "ذخیره در گالری",
    savedToGalleryToast = "عکس در گالری ذخیره شد",
    exportGalleryErrorToast = "خطا در ذخیره عکس در گالری",
    deleteFrame = "حذف عکس",
    frameDeletedToast = "عکس از آلبوم حذف شد",
    photoImportedToast = "عکس با موفقیت به آلبوم اضافه شد",
    photoImportErrorToast = "خطا در خواندن عکس انتخاب‌شده",
    cameraTitle = "دوربین رشد کودک",
    ghostOverlayLabel = "شبح راهنما",
    ghostOpacityFormat = { pct -> toPersianNumbers("شفافیت شبح: $pct٪") },
    cameraPermissionTitle = "دسترسی به دوربین",
    cameraPermissionMessage = "برای گرفتن عکس‌های دوره‌ای هم‌تراز از کودک و استفاده از راهنمای شبح، مجوز دوربین را تایید کنید.",
    grantPermission = "تایید دسترسی",
    previewTitle = "پیش‌نمایش و ثبت",
    retakePhoto = "عکاسی مجدد",
    savePhoto = "ذخیره در آلبوم",
    photoSavedToast = "عکس با موفقیت در آلبوم ذخیره شد",
    captureErrorToast = "خطا در ثبت عکس",
    reminderTitle = "یادآور عکس رشد کودک",
    reminderSubtitle = "بازه یادآوری ثبت عکس جدید",
    reminderDaily = "روزانه",
    reminderWeekly = "هفتگی",
    reminderMonthly = "ماهانه",
    reminderTimeLabel = "ساعت یادآور",
    reminderTimeTitle = "انتخاب ساعت یادآور",
    reminderNotificationTitle = "وقت ثبت عکس رشد کوچولو! 👶",
    reminderNotificationBody = "لحظه‌های شیرین بزرگ شدن فرزندت رو ثبت کن تا فیلم رشدش کامل‌تر بشه.",
    notificationPermissionDeniedToast = "برای دریافت یادآور، دسترسی اعلان را فعال کنید",
    playerTitle = "فیلم رشد کودک",
    frameCounterFormat = { cur, total -> toPersianNumbers("فریم $cur / $total") },
    watermarkToggleLabel = "واترمارک تاریخ",
    saveVideoShort = "ذخیره ویدئو",
    shareShort = "اشتراک‌گذاری",
    doneShort = "بستن",
    retryShort = "تلاش مجدد",
    exportingVideoFormat = { cur, total -> toPersianNumbers("در حال ساخت ویدئو ($cur از $total)...") },
    videoSavedToast = "ویدئو با موفقیت ذخیره شد",
    videoExportErrorToast = "خطا در ساخت ویدئو",
    videoNoFramesError = "حداقل یک عکس برای ساخت ویدئو نیاز است",
    navHome = "خانه",
    navSettings = "تنظیمات",
    quickActionsLabel = "دسترسی سریع",
    resetToToday = "بازگشت به امروز",
    resetToTodaySuccess = "تاریخ روز جاری به امروز تغییر یافت",
    telegramChannelTitle = "کانال تلگرام",
    telegramChannelSubtitle = "مطالب مفید و اطلاع از آپدیت‌ها",
    aboutTitle = "درباره برنامه",
    aboutDescription = "همراه ساده و دقیق برای محاسبه هفته و روز بارداری، سن کودک، آلبوم رشد و ساخت فیلم رشد کودک با پشتیبانی از تقویم شمسی و میلادی.",
    versionLabel = "نسخه",
    reminderEnabledShort = "فعال",
    reminderDisabledShort = "غیرفعال",
    changeDateHint = "برای تغییر تاریخ لمس کنید",
    pregnancyAgeLabel = "سن بارداری",
    babyAgeLabel = "سن کودک",
    rateSubtitle = "حمایت در کافه‌بازار و مایکت",
    fontSizeLabel = "اندازه فونت",
    fontSizeDialogTitle = "تنظیم اندازه فونت",
    fontSizeSmall = "کوچک",
    fontSizeNormal = "معمولی",
    fontSizeMediumLarge = "متوسط-بزرگ",
    fontSizeLarge = "بزرگ",
    fontSizePreviewTitle = "مادریار: بارداری و رشد کودک",
    fontSizePreviewBody = "سن بارداری ۱۲ هفته و ۳ روز • همراه روزانه شما",
    fontSizeLimitHint = "حداکثر اندازه طوری تنظیم شده که نوشته‌ها از کادرها بیرون نزنند.",
    updateTitle = "بروزرسانی برنامه",
    updateRowSubtitle = "بررسی نسخه جدید از کافه‌بازار یا مایکت",
    updateChecking = "در حال بررسی نسخه جدید...",
    updateUpToDateTitle = "برنامه به‌روز است",
    updateUpToDateMessage = "شما از آخرین نسخه برنامه «مادر یار» استفاده می‌کنید.",
    updateAvailableTitle = "نسخه جدید در دسترس است",
    updateAvailableMessage = "نسخه جدیدی از برنامه در کافه‌بازار منتشر شده است. برای دریافت بهبودها و امکانات جدید، برنامه را بروزرسانی کنید.",
    updateDownloadedTitle = "بروزرسانی آماده نصب است",
    updateDownloadedMessage = "نسخه جدید توسط کافه‌بازار دانلود شده است. برای تکمیل بروزرسانی، روی «نصب نسخه جدید» بزنید.",
    updateNowButton = "بروزرسانی",
    installUpdateButton = "نصب نسخه جدید",
    updateChooseMarketTitle = "انتخاب مارکت برای بروزرسانی",
    updateChooseMarketMessage = "از کدام مارکت می‌خواهید نسخه جدید برنامه را بررسی و دریافت کنید؟",
    updateFromBazaarButton = "بررسی از کافه‌بازار",
    updateFromMyketButton = "بررسی از مایکت",
    updateOpenBazaarPageButton = "مشاهده در کافه‌بازار",
    updateErrorTitle = "خطا در بررسی بروزرسانی",
    updateErrorMessage = "امکان بررسی خودکار نسخه جدید وجود نداشت. لطفاً اتصال اینترنت و به‌روز بودن مارکت را بررسی کنید.",
    updateMyketLaunchedToast = "در حال بررسی بروزرسانی در مایکت..."
)

val EnglishStrings = AppStrings(
    title = "Pregnancy Tracker",
    babyTitle = "My Baby's Growth",
    startDateTitle = "Pregnancy Start Date",
    babyBirthDateTitle = "Baby's Birth Date",
    currentDateTitle = "Current Date",
    pregnancyAgeFormat = { weeks, days -> "Pregnancy age: $weeks weeks and $days days" },
    babyAgeFormat = { age ->
        when {
            age.years == 0 && age.months == 0 -> "Baby's age: ${age.days} days"
            age.years == 0 && age.days == 0 -> "Baby's age: ${age.months} months"
            age.years == 0 -> "Baby's age: ${age.months} mo, ${age.days} days"
            age.months == 0 && age.days == 0 -> "Baby's age: ${age.years} years"
            age.days == 0 -> "Baby's age: ${age.years} yr, ${age.months} mo"
            age.months == 0 -> "Baby's age: ${age.years} yr, ${age.days} days"
            else -> "Baby's age: ${age.years} yr, ${age.months} mo, ${age.days} d"
        }
    },
    babyAgeShortFormat = { age ->
        when {
            age.years == 0 && age.months == 0 -> "${age.days}d"
            age.years == 0 -> "${age.months}m ${age.days}d"
            age.months == 0 -> "${age.years}y ${age.days}d"
            else -> "${age.years}y ${age.months}m"
        }
    },
    babyYearProgressFormat = { yearNum, percent -> "$percent% of Year $yearNum" },
    babyBirthDateChangedSuccess = "Baby's birth date updated",
    dateChangedSuccess = "Pregnancy start date updated",
    currentDateChangedSuccess = "Current date updated",
    telegramError = "Error opening Telegram channel",
    settingsTitle = "Settings",
    modeLabel = "Your Stage",
    pregnantModeLabel = "Pregnant",
    babyModeLabel = "Have a Baby",
    onboardingTitle = "Welcome to Madyar",
    onboardingSubtitle = "Choose your current stage so the app adapts to you:",
    onboardingPregnantTitle = "I'm Pregnant",
    onboardingPregnantDesc = "Track pregnancy weeks & days with a 40-week progress bar",
    onboardingBabyTitle = "I Have a Baby",
    onboardingBabyDesc = "Track baby's age, growth photo album, ghost camera & time-lapse",
    onboardingHint = "You can switch stages anytime from the Settings menu.",
    languageLabel = "App Language",
    calendarTypeLabel = "Calendar System",
    persianLanguage = "فارسی (Persian)",
    englishLanguage = "English",
    shamsiCalendar = "Solar Hijri",
    gregorianCalendar = "Gregorian",
    confirm = "Confirm",
    cancel = "Cancel",
    today = "Today",
    rateDialogTitle = "Rate & Support Us",
    rateDialogMessage = "Dear Mom, we hope Madyar has been helpful to you. Please support us by leaving a 5-star review ❤️",
    rateSubmitButton = "Submit Rating & Review ⭐",
    rateBazaarButton = "Rate on Cafe Bazaar ⭐",
    rateMyketButton = "Rate on Myket ⭐",
    rateLaterExitButton = "Not now, Exit",
    marketNotFoundError = "Cafe Bazaar or Myket is not installed on your device",
    playTimeLapseButton = "Time-Lapse",
    photoAlbumButton = "Photo Album",
    noFramesYetToast = "No photos yet! Capture your baby's first growth photo.",
    albumTitle = "Growth Album",
    framesCountFormat = { count -> "$count photos" },
    frameBadgeFormat = { idx, ageShort -> "#$idx • $ageShort" },
    emptyAlbumTitle = "Your baby's growth album is empty",
    emptyAlbumSubtitle = "Capture aligned photos after birth with the Ghost Camera or import from your gallery to build a growth time-lapse.",
    takePhotoShort = "Take Photo",
    galleryShort = "Gallery",
    timeLapseShort = "Time-Lapse",
    frameDetailTitle = "Frame Details",
    noteLabel = "Note",
    noteHint = "Write a short memory for this milestone...",
    saveNote = "Save Note",
    noteUpdatedToast = "Note updated",
    saveToGallery = "Save to Gallery",
    savedToGalleryToast = "Saved to device gallery",
    exportGalleryErrorToast = "Could not save photo to gallery",
    deleteFrame = "Delete",
    frameDeletedToast = "Photo deleted",
    photoImportedToast = "Photo added to album",
    photoImportErrorToast = "Failed to import selected photo",
    cameraTitle = "Baby Growth Camera",
    ghostOverlayLabel = "Ghost Guide",
    ghostOpacityFormat = { pct -> "Ghost opacity: $pct%" },
    cameraPermissionTitle = "Camera Access",
    cameraPermissionMessage = "Please grant camera permission to take aligned periodic photos of your baby.",
    grantPermission = "Grant Access",
    previewTitle = "Preview & Save",
    retakePhoto = "Retake",
    savePhoto = "Save Frame",
    photoSavedToast = "Photo saved to album",
    captureErrorToast = "Failed to capture photo",
    reminderTitle = "Baby Photo Reminder",
    reminderSubtitle = "Reminder cadence",
    reminderDaily = "Daily",
    reminderWeekly = "Weekly",
    reminderMonthly = "Monthly",
    reminderTimeLabel = "Reminder time",
    reminderTimeTitle = "Select Reminder Time",
    reminderNotificationTitle = "Time for a Baby Growth Photo! 👶",
    reminderNotificationBody = "Capture today's milestone to keep your baby's growth time-lapse complete.",
    notificationPermissionDeniedToast = "Enable notification permission to receive reminders",
    playerTitle = "Growth Time-Lapse",
    frameCounterFormat = { cur, total -> "Frame $cur / $total" },
    watermarkToggleLabel = "Date Watermark",
    saveVideoShort = "Save Video",
    shareShort = "Share",
    doneShort = "Done",
    retryShort = "Retry",
    exportingVideoFormat = { cur, total -> "Rendering video ($cur / $total)..." },
    videoSavedToast = "Video saved successfully",
    videoExportErrorToast = "Failed to render video",
    videoNoFramesError = "At least one frame is needed to export video",
    navHome = "Home",
    navSettings = "Settings",
    quickActionsLabel = "Quick actions",
    resetToToday = "Reset to today",
    resetToTodaySuccess = "Current date reset to today",
    telegramChannelTitle = "Telegram Channel",
    telegramChannelSubtitle = "Follow updates and parenting tips",
    aboutTitle = "About",
    aboutDescription = "A calm and accurate companion for tracking pregnancy weeks, baby's age, growth photo album, and growth movies with Solar Hijri & Gregorian calendars.",
    versionLabel = "Version",
    reminderEnabledShort = "On",
    reminderDisabledShort = "Off",
    changeDateHint = "Tap to change date",
    pregnancyAgeLabel = "Pregnancy age",
    babyAgeLabel = "Baby's age",
    rateSubtitle = "Support us on Cafe Bazaar & Myket",
    fontSizeLabel = "Font size",
    fontSizeDialogTitle = "Adjust Font Size",
    fontSizeSmall = "Small",
    fontSizeNormal = "Normal",
    fontSizeMediumLarge = "Medium-Large",
    fontSizeLarge = "Large",
    fontSizePreviewTitle = "Madyar: Pregnancy & Baby Growth",
    fontSizePreviewBody = "Pregnancy age: 12 weeks and 3 days",
    fontSizeLimitHint = "Maximum size is capped so text stays neatly inside cards and buttons.",
    updateTitle = "Check for Updates",
    updateRowSubtitle = "Via Cafe Bazaar or Myket",
    updateChecking = "Checking for updates...",
    updateUpToDateTitle = "App is Up to Date",
    updateUpToDateMessage = "You are already using the latest version of Madyar.",
    updateAvailableTitle = "Update Available",
    updateAvailableMessage = "A newer version is available on Cafe Bazaar. Update now to get the latest improvements.",
    updateDownloadedTitle = "Update Ready to Install",
    updateDownloadedMessage = "A newer version has been downloaded by Cafe Bazaar. Tap Install to finish updating.",
    updateNowButton = "Update Now",
    installUpdateButton = "Install Update",
    updateChooseMarketTitle = "Choose Store to Update",
    updateChooseMarketMessage = "Select which store you would like to check for updates:",
    updateFromBazaarButton = "Check on Cafe Bazaar",
    updateFromMyketButton = "Check on Myket",
    updateOpenBazaarPageButton = "Open in Cafe Bazaar",
    updateErrorTitle = "Update Check Failed",
    updateErrorMessage = "Could not automatically check for updates. Please verify your internet connection and store app.",
    updateMyketLaunchedToast = "Checking for updates in Myket..."
)
