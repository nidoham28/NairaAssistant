package common.http

import android.content.Context
import android.os.Build
import java.util.Locale

/**
 * Accept-Language header value তৈরির utility class।
 *
 * প্রধান সুবিধা:
 * 1) Android এবং JVM environment থেকে system language সংগ্রহ করে।
 * 2) "zh-CN"-কে ["zh-CN", "zh"] হিসেবে expand করতে পারে।
 * 3) Duplicate বাদ দিয়ে q parameter অনুযায়ী priority নির্ধারণ করে।
 * 4) আউটপুট উদাহরণ: "zh-CN, zh;q=0.9, en-US;q=0.8, en;q=0.7"
 */
class AcceptLanguageBuilder private constructor(
    private val localesInPreference: List<Locale>,
    private val options: Options
) {

    data class Options(
        /** সর্বোচ্চ language tag সংখ্যা, duplicate বাদ দেওয়ার পর limit প্রযোজ্য। */
        val maxLanguages: Int = 6,
        /** 1.0 থেকে প্রতিটি পরবর্তী entry-এর q value কত কমবে। */
        val qStep: Double = 0.1,
        /** q value-এর সর্বনিম্ন সীমা। */
        val minQ: Double = 0.1,
        /** Regional language-এর জন্য generic code যোগ করবে, যেমন "zh-CN" থেকে "zh"। */
        val includeGenericLanguage: Boolean = true,
        /** Tag duplicate করা যাবে না; প্রথম occurrence preserve হবে। */
        val deduplicate: Boolean = true
    )

    companion object {
        /** JVM desktop/server environment থেকে সরাসরি builder তৈরি করে। */
        fun fromJvmSystem(options: Options = Options()): AcceptLanguageBuilder {
            val primary = Locale.getDefault()
            // JVM সাধারণত একটি primary Locale দেয়; কাস্টম তালিকার জন্য withLocales() ব্যবহার করুন।
            return AcceptLanguageBuilder(listOf(primary), options)
        }

        /**
         * Android system environment থেকে builder তৈরি করে।
         * @param context Application বা বর্তমান context ব্যবহার করে user-এর ভাষার preference পাওয়া যায়।
         */
        fun fromAndroid(context: Context, options: Options = Options()): AcceptLanguageBuilder {
            val locales = systemLocalesAndroid(context)
            return AcceptLanguageBuilder(locales, options)
        }

        /** Caller প্রদত্ত Locale তালিকা priority অনুযায়ী ব্যবহার করে builder তৈরি করে। */
        fun withLocales(locales: List<Locale>, options: Options = Options()): AcceptLanguageBuilder {
            return AcceptLanguageBuilder(locales, options)
        }

        // Android system-এর Locale তালিকা সংগ্রহ করা
        private fun systemLocalesAndroid(context: Context): List<Locale> {
            val cfg = context.resources.configuration
            return if (Build.VERSION.SDK_INT >= 24) {
                val list = cfg.locales
                (0 until list.size()).map { idx -> list[idx] }
            } else {
                @Suppress("DEPRECATION")
                listOf(cfg.locale)
            }
        }
    }

    /** চূড়ান্ত Accept-Language value তৈরি করে, "Accept-Language:" prefix ছাড়া। */
    fun build(): String {
        // ১) Locale-কে language tag-এ convert করে প্রয়োজনমতো generic language যোগ করা
        val tags = mutableListOf<String>()
        for (loc in localesInPreference) {
            val full = toLanguageTagCompat(loc)
            if (full.isNotBlank()) tags += full

            if (options.includeGenericLanguage) {
                val generic = genericLanguageOf(full)
                if (generic != null) tags += generic
            }
        }

        // ২) Duplicate বাদ দিয়ে প্রথম occurrence সংরক্ষণ করা
        val distinct = if (options.deduplicate) tags.distinct() else tags

        // ৩) নির্ধারিত সীমায় তালিকা কেটে দেওয়া
        val limited = distinct.take(options.maxLanguages.coerceAtLeast(1))

        // ৪) q value দেওয়া; প্রথমটির 1.0, বাকি entry ধাপে ধাপে কমবে
        val parts = mutableListOf<String>()
        var q = 1.0
        for ((i, tag) in limited.withIndex()) {
            if (i == 0) {
                parts += tag
            } else {
                q = (1.0 - i * options.qStep).coerceAtLeast(options.minQ)
                parts += "$tag;q=${formatQ(q)}"
            }
        }

        return parts.joinToString(separator = ", ")
    }

    // --- সহায়ক method ---

    private fun toLanguageTagCompat(locale: Locale): String {
        // JVM 7+ Locale#toLanguageTag দেয়; fallback হিসেবে manual string তৈরি করা
        val tag = locale.toLanguageTag()
        if (tag.isNotBlank()) return tag

        val language = locale.language ?: return ""
        val country = locale.country
        val variant = locale.variant

        return buildString {
            append(language)
            if (!country.isNullOrBlank()) append("-").append(country)
            if (!variant.isNullOrBlank()) append("-").append(variant)
        }
    }

    /** "zh-CN" থেকে "zh" পাওয়া; "en"-এর জন্য আরও generic level নেই। */
    private fun genericLanguageOf(tag: String): String? {
        val idx = tag.indexOf('-')
        if (idx <= 0) return null
        val head = tag.substring(0, idx)
        // "zh-Hans-CN"-এর মতো জটিল case উপেক্ষা করে মাত্র একটি level কমানো
        return if (head.isNotBlank()) head else null
    }

    /** q value সর্বোচ্চ ৩ decimal place রাখে এবং অপ্রয়োজনীয় zero/decimal point বাদ দেয়। */
    private fun formatQ(value: Double): String {
        val s = String.format(Locale.ROOT, "%.3f", value)
        return s.trimEnd('0').trimEnd('.')
    }
}

fun main() {
    val builder = AcceptLanguageBuilder.fromJvmSystem()
    println(builder.build())
}
