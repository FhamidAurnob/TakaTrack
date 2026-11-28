package com.fhamid.takatrack.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.fhamid.takatrack.domain.Category
import com.fhamid.takatrack.domain.Method
import com.fhamid.takatrack.domain.Money
import com.fhamid.takatrack.domain.Paisa
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Every word on screen in English and Bangla. Kept in code (not resources) so the user can switch
 * language inside the app instantly, without changing the phone's language.
 */
class Strings(val bangla: Boolean) {
    private fun t(en: String, bn: String) = if (bangla) bn else en

    val appName = t("Taka Track", "টাকা ট্র্যাক")
    val home = t("Home", "হোম")
    val history = t("History", "লেনদেন")
    val budgets = t("Budgets", "বাজেট")
    val settings = t("Settings", "সেটিংস")

    val balance = t("Balance this month", "এই মাসের ব্যালেন্স")
    val income = t("Income", "আয়")
    val expense = t("Expense", "খরচ")
    val saved = t("saved", "সঞ্চয়")
    val whereMoneyWent = t("Where your money went", "টাকা কোথায় গেল")
    val dailySpending = t("Daily spending", "দৈনিক খরচ")
    val recent = t("Recent", "সাম্প্রতিক")
    val seeAll = t("See all", "সব দেখুন")
    val nothingYet = t("No transactions yet. Tap + to add your first one, or paste a bKash or Nagad SMS.", "এখনো কোনো লেনদেন নেই। + চাপুন, অথবা বিকাশ/নগদের SMS পেস্ট করুন।")
    val noSpending = t("No spending this month", "এই মাসে কোনো খরচ নেই")

    val add = t("Add transaction", "লেনদেন যোগ করুন")
    val edit = t("Edit transaction", "লেনদেন সম্পাদনা")
    val amount = t("Amount (৳)", "পরিমাণ (৳)")
    val category = t("Category", "ক্যাটাগরি")
    val paidWith = t("Paid with", "মাধ্যম")
    val date = t("Date", "তারিখ")
    val note = t("Note (optional)", "নোট (ঐচ্ছিক)")
    val save = t("Save", "সংরক্ষণ")
    val delete = t("Delete", "মুছুন")
    val cancel = t("Cancel", "বাতিল")
    val ok = t("OK", "ঠিক আছে")
    val invalidAmount = t("Enter an amount above 0", "০-এর বেশি পরিমাণ লিখুন")

    val pasteSms = t("Paste SMS", "SMS পেস্ট")
    val pasteSmsTitle = t("Add from bKash / Nagad SMS", "বিকাশ / নগদ SMS থেকে যোগ করুন")
    val pasteSmsHint = t("Paste the full transaction message here", "পুরো লেনদেনের মেসেজটি এখানে পেস্ট করুন")
    val pasteFromClipboard = t("Paste from clipboard", "ক্লিপবোর্ড থেকে পেস্ট")
    val couldNotRead = t("Couldn't read this message. You can still add it by hand.", "মেসেজটি পড়া যায়নি। আপনি নিজে যোগ করতে পারেন।")
    val useThis = t("Review and save", "দেখে সংরক্ষণ করুন")
    val fee = t("Fee", "চার্জ")
    val duplicate = t("Already added (same TrxID)", "আগেই যোগ করা হয়েছে (একই TrxID)")
    val privacyNote = t("Taka Track never reads your inbox. Only what you paste is used, and it stays on your phone.", "টাকা ট্র্যাক আপনার ইনবক্স পড়ে না। শুধু যা পেস্ট করেন তাই ব্যবহার হয়, এবং ফোনেই থাকে।")

    val all = t("All", "সব")
    val searchHint = t("Search notes", "নোট খুঁজুন")

    val budgetsIntro = t("Set a monthly limit per category. You'll see a warning at 80%.", "প্রতি ক্যাটাগরির মাসিক সীমা ঠিক করুন। ৮০% হলে সতর্ক করা হবে।")
    val addBudget = t("Add budget", "বাজেট যোগ করুন")
    val monthlyLimit = t("Monthly limit (৳)", "মাসিক সীমা (৳)")
    val noBudgets = t("No budgets yet", "এখনো কোনো বাজেট নেই")
    fun spentOf(spent: Paisa, limit: Paisa) = t("${money(spent)} of ${money(limit)}", "${money(limit)}-এর মধ্যে ${money(spent)}")
    fun left(amount: Paisa) = t("${money(amount)} left", "${money(amount)} বাকি")
    fun over(amount: Paisa) = t("${money(amount)} over", "${money(amount)} বেশি")
    val nearLimit = t("Near limit", "সীমার কাছাকাছি")
    val overBudget = t("Over budget", "বাজেট ছাড়িয়েছে")

    val language = t("Language", "ভাষা")
    val theme = t("Theme", "থিম")
    val themeSystem = t("System", "সিস্টেম")
    val themeLight = t("Light", "লাইট")
    val themeDark = t("Dark", "ডার্ক")
    val exportCsv = t("Export to CSV", "CSV-তে এক্সপোর্ট")
    val exportCsvSub = t("Share your transactions as a spreadsheet", "লেনদেন স্প্রেডশিট হিসেবে শেয়ার করুন")
    val loadSample = t("Load sample data", "নমুনা ডেটা লোড করুন")
    val loadSampleSub = t("Fill the app with a demo month to try it out", "অ্যাপটি দেখতে একটি ডেমো মাস যোগ করুন")
    val clearAll = t("Delete all data", "সব ডেটা মুছুন")
    val clearConfirm = t("This deletes every transaction and budget on this phone. It can't be undone.", "এই ফোনের সব লেনদেন ও বাজেট মুছে যাবে। এটি ফেরানো যাবে না।")
    val about = t("Made in Dhaka by Fhamid Mottaki Aurnob. Your data never leaves your phone.", "ঢাকায় তৈরি — ফাহমিদ মোত্তাকী অরণব। আপনার ডেটা ফোনের বাইরে যায় না।")

    fun money(p: Paisa) = Money.format(p, bangla)
    fun num(s: String) = if (bangla) Money.toBanglaDigits(s) else s

    private val locale: Locale = if (bangla) Locale.forLanguageTag("bn-BD") else Locale.ENGLISH
    fun month(m: YearMonth) = num(m.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)))
    fun day(d: LocalDate): String {
        val today = LocalDate.now()
        return when (d) {
            today -> t("Today", "আজ")
            today.minusDays(1) -> t("Yesterday", "গতকাল")
            else -> num(d.format(DateTimeFormatter.ofPattern("EEE, d MMM", locale)))
        }
    }
    fun shortDate(d: LocalDate) = num(d.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)))

    fun category(c: Category): String = when (c) {
        Category.FOOD -> t("Food", "খাবার")
        Category.TRANSPORT -> t("Transport", "যাতায়াত")
        Category.SHOPPING -> t("Shopping", "কেনাকাটা")
        Category.BILLS -> t("Bills", "বিল")
        Category.MOBILE_RECHARGE -> t("Recharge", "রিচার্জ")
        Category.RENT -> t("Rent", "ভাড়া")
        Category.HEALTH -> t("Health", "স্বাস্থ্য")
        Category.EDUCATION -> t("Education", "শিক্ষা")
        Category.FAMILY -> t("Family", "পরিবার")
        Category.ENTERTAINMENT -> t("Fun", "বিনোদন")
        Category.SEND_MONEY -> t("Sent", "পাঠানো")
        Category.OTHER_EXPENSE -> t("Other", "অন্যান্য")
        Category.SALARY -> t("Salary", "বেতন")
        Category.FREELANCE -> t("Freelance", "ফ্রিল্যান্স")
        Category.RECEIVED -> t("Received", "প্রাপ্ত")
        Category.OTHER_INCOME -> t("Other", "অন্যান্য")
    }

    fun method(m: Method): String = when (m) {
        Method.CASH -> t("Cash", "নগদ টাকা")
        Method.BKASH -> t("bKash", "বিকাশ")
        Method.NAGAD -> t("Nagad", "নগদ")
        Method.ROCKET -> t("Rocket", "রকেট")
        Method.BANK -> t("Bank", "ব্যাংক")
        Method.CARD -> t("Card", "কার্ড")
    }
}

val LocalStrings = staticCompositionLocalOf { Strings(bangla = false) }
