package app.shilex.android.local

/** A request the phone handles by itself, without Gemini. */
sealed interface LocalCommand {
    data class SetVolume(val percent: Int) : LocalCommand
    data class StepVolume(val up: Boolean) : LocalCommand
    data class Mute(val on: Boolean) : LocalCommand
    data class Media(val key: MediaKey) : LocalCommand
    data class Torch(val on: Boolean) : LocalCommand
    data object Battery : LocalCommand
    data object Time : LocalCommand
    data object Date : LocalCommand
    data class Timer(val seconds: Int) : LocalCommand
    /** [hour] as said (1-12 with a [period], or 0-23); null period means "the next one". */
    data class Alarm(val hour: Int, val minute: Int, val period: Period?) : LocalCommand
    data class OpenApp(val name: String) : LocalCommand
    data object Stop : LocalCommand

    // Hands-free navigation (NavRouter), carried out through phone control.
    data object Back : LocalCommand
    data object Home : LocalCommand
    data class Scroll(val down: Boolean) : LocalCommand
    /** [query] empty: play whatever YouTube shows first. */
    data class PlayVideo(val query: String) : LocalCommand
    data object HandsFreeOff : LocalCommand
    /** Presses YouTube's "Skip ad"; with no ad on screen it acts as Next. */
    data object SkipAd : LocalCommand
    /** "Tap Subscribe": the visible control with that label (asks for a number if several). */
    data class TapLabel(val label: String) : LocalCommand
    /** What can be said, briefly. */
    data object Help : LocalCommand
    /** "Search for something": opens browser/search for the query. */
    data class WebSearch(val query: String) : LocalCommand
    /** Developer / identity questions answered deterministically. */
    data class AskIdentity(val reply: String) : LocalCommand
    /** Opens MAHMUD's official TikTok profile (`https://www.tiktok.com/@ffrabbit801`). */
    data object OpenDeveloperProfile : LocalCommand
    /** Ends this turn; a mic tap starts the next one. */
    data object StopListening : LocalCommand
    /** "Turn off RABBIT": the control session ends (display timeout back to normal); standby stays if on. */
    data object TurnOff : LocalCommand
}

enum class MediaKey { Play, Pause, Next, Previous }

enum class Period { Am, Pm }

/**
 * Matches short Bengali, English, and Hinglish requests ("YouTube kholo", "RIN, open Chrome",
 * "RIN, search for weather") to [LocalCommand]s. Pure and deterministic.
 */
object LocalRouter {
    /** The first recogniser alternative that matches wins. */
    fun match(alternatives: List<String>): LocalCommand? = alternatives.withIndex().firstNotNullOfOrNull { (i, text) ->
        match(text)?.also { if (i > 0) app.shilex.android.Diag.i("local: matched guess ${i + 1} of ${alternatives.size}") }
    }

    fun match(text: String): LocalCommand? {
        if (app.shilex.android.Branding.isDeveloperProfileOpenRequest(text)) {
            return LocalCommand.OpenDeveloperProfile
        }
        app.shilex.android.Branding.matchIdentityOrDeveloperReply(text, preferBengali = text.any { it in '\u0980'..'\u09FF' })?.let {
            return LocalCommand.AskIdentity(it)
        }
        bengaliLocalMatch(text)?.let { return it }
        NavRouter.match(text)?.let { return it }
        val s = normalize(app.shilex.android.Branding.callName(HindiWords.latin(text)))
        if (s.isEmpty()) return null
        if (MORE.containsMatchIn(s)) return null // several requests or a message: AI's job
        return stop(s) ?: timer(s) ?: alarm(s) ?: torch(s) ?: volume(s) ?: mute(s) ?: media(s) ?: battery(s) ?: time(s)
            ?: openApp(s) ?: webSearch(s)
    }

    private fun bengaliLocalMatch(raw: String): LocalCommand? {
        val cleaned = raw.trim()
            .replace(Regex("^(হ্যালো র‍্যাবিট|হ্যালো র‌্যাবিট|হেই র‍্যাবিট|হেই র‌্যাবিট|র‍্যাবিট এআই|র‍্যাবিট|র‌্যাবিট|রিন|রিন এআই|হেই রিন|হ্যালো রিন)[,\\s]*"), "")
            .trim()
        if (cleaned.isEmpty()) return null
        val bnOpenTail = Regex("^(.+?)\\s*(?:খোলো|খুলো|চালু করো|ওপেন করো)$").matchEntire(cleaned)?.groupValues?.get(1)?.trim()
        val bnOpenHead = Regex("^(?:খোলো|খুলো|ওপেন করো)\\s+(.+)$").matchEntire(cleaned)?.groupValues?.get(1)?.trim()
        val appTarget = bnOpenTail ?: bnOpenHead
        if (!appTarget.isNullOrBlank()) {
            val mapped = BENGALI_APP_NAMES[appTarget] ?: appTarget
            return LocalCommand.OpenApp(mapped)
        }
        val bnSearch = Regex("^(.+?)\\s*(?:সার্চ করো|খুঁজো|খোঁজো)$").matchEntire(cleaned)?.groupValues?.get(1)?.trim()
            ?: Regex("^(?:সার্চ করো|খুঁজো|খোঁজো)\\s+(.+)$").matchEntire(cleaned)?.groupValues?.get(1)?.trim()
        if (!bnSearch.isNullOrBlank()) return LocalCommand.WebSearch(bnSearch)
        return null
    }

    fun normalize(text: String): String {
        val words = text.lowercase()
            .replace("%", " percent ")
            .replace(Regex("\\ba\\.?\\s?m\\b\\.?"), "am")
            .replace(Regex("\\bp\\.?\\s?m\\b\\.?"), "pm")
            .replace(Regex("[^a-z0-9: ]"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
        var s = " ${numbers(words)} "
        // The offline recogniser only knows English words; Hinglish comes out as sound-alikes.
        for ((heard, meant) in SOUNDS) s = s.replace(" $heard ", " $meant ")
        for (lead in LEADS) if (s.startsWith(" $lead ")) s = s.removePrefix(" $lead")
        for (filler in FILLERS) s = s.replace(" $filler ", " ")
        for (tail in TAILS) if (s.endsWith(" $tail ")) s = s.removeSuffix("$tail ")
        return s.replace(Regex("\\s+"), " ").trim()
    }

    /** "thirty five" → "35", "one hundred" → "100"; recognisers spell numbers out. */
    fun numbers(text: String): String {
        val out = mutableListOf<String>()
        for (word in text.split(" ")) {
            val n = ONES.indexOf(word).takeIf { it >= 0 } ?: TENS.indexOf(word).takeIf { it >= 2 }?.times(10)
            val last = out.lastOrNull()?.toIntOrNull()
            when {
                word == "hundred" && last != null && last < 10 -> out[out.size - 1] = (last * 100).toString()
                word == "hundred" -> out += "100"
                n == null -> out += word
                n in 1..9 && last != null && last >= 20 && last % 10 == 0 && last < 100 -> out[out.size - 1] = (last + n).toString()
                else -> out += n.toString()
            }
        }
        return out.joinToString(" ")
    }

    private fun has(s: String, vararg words: String) = words.any { Regex("\\b$it\\b").containsMatchIn(s) }

    private fun stop(s: String) = if (s in STOPS) LocalCommand.Stop else null

    private fun timer(s: String): LocalCommand? {
        if (!has(s, "timer")) return null
        var seconds = 0
        Regex("(\\d+)\\s*(seconds?|secs?|minutes?|mins?|minat|hours?|hrs?|ghanta|ghante)\\b").findAll(s).forEach {
            val n = it.groupValues[1].toInt()
            val unit = it.groupValues[2]
            seconds += when {
                unit.startsWith("s") -> n
                unit.startsWith("m") -> n * 60
                else -> n * 3600
            }
        }
        return if (seconds in 1..86_400) LocalCommand.Timer(seconds) else null
    }

    private fun alarm(s: String): LocalCommand? {
        if (!has(s, "alarm") || has(s, "cancel", "delete", "hatao", "off", "band")) return null
        val time = Regex("\\b(\\d{1,2})(?:[: ](\\d{2}))?\\b").find(s) ?: return null
        val hour = time.groupValues[1].toInt()
        val minute = time.groupValues[2].ifEmpty { "0" }.toInt()
        if (hour > 23 || minute > 59) return null
        val night = has(s, "raat", "night")
        val period = when {
            hour > 12 || hour == 0 -> null
            has(s, "am", "subah", "morning", "savere") -> Period.Am
            night && hour in 1..4 -> Period.Am
            night || has(s, "pm", "shaam", "sham", "evening", "dopahar", "afternoon") -> Period.Pm
            else -> null
        }
        return LocalCommand.Alarm(hour, minute, period)
    }

    private fun torch(s: String): LocalCommand? {
        if (!has(s, "torch", "flashlight", "flash light", "flash")) return null
        return when {
            has(s, "off", "of", "band", "bujha", "bujhao", "bujha do") -> LocalCommand.Torch(false)
            has(s, "on", "jala", "jalao", "chalu", "start") -> LocalCommand.Torch(true)
            else -> null
        }
    }

    private fun volume(s: String): LocalCommand? {
        if (!has(s, "volume", "awaaz", "aawaz", "awaz", "sound")) return null
        Regex("\\b(\\d{1,3})\\b").find(s)?.let { return LocalCommand.SetVolume(it.groupValues[1].toInt().coerceIn(0, 100)) }
        return when {
            has(s, "max", "maximum", "full", "poori", "pura", "poora") -> LocalCommand.SetVolume(100)
            has(s, "unmute", "wapas") -> LocalCommand.Mute(false)
            has(s, "mute", "band", "zero") -> LocalCommand.Mute(true)
            has(s, "up", "badha", "badhao", "increase", "louder", "tez", "zyada", "high", "raise") -> LocalCommand.StepVolume(true)
            has(s, "down", "kam", "ghata", "ghatao", "decrease", "lower", "dheere", "dheema", "low", "reduce") -> LocalCommand.StepVolume(false)
            else -> null
        }
    }

    private fun mute(s: String): LocalCommand? = when {
        Regex("^(phone |mobile )?unmute( phone| mobile)?$").matches(s) -> LocalCommand.Mute(false)
        Regex("^(phone |mobile )?(mute|silent)( phone| mobile| mode)?( pe| par| on)?$").matches(s) -> LocalCommand.Mute(true)
        else -> null
    }

    private fun media(s: String): LocalCommand? {
        val music = has(s, "music", "gaana", "gana", "song", "gaane", "track")
        return when {
            has(s, "pause") || (music && has(s, "band", "stop", "roko", "rok")) -> LocalCommand.Media(MediaKey.Pause)
            s in PLAYS -> LocalCommand.Media(MediaKey.Play)
            s in setOf("next", "skip") || (music && has(s, "next", "agla", "skip")) -> LocalCommand.Media(MediaKey.Next)
            s == "previous" || (music && has(s, "previous", "pichla", "pichhla")) ->
                LocalCommand.Media(MediaKey.Previous)
            else -> null
        }
    }

    private fun battery(s: String): LocalCommand? =
        if (has(s, "battery", "charge", "charging") && !has(s, "saver", "save", "mode")) LocalCommand.Battery else null

    private fun time(s: String): LocalCommand? = when {
        Regex("\\btime in \\w+").containsMatchIn(s) -> null // another city: Gemini knows
        has(s, "time", "samay", "kitne baje", "baj rahe", "kitna baja", "baje hai") -> LocalCommand.Time
        has(s, "date", "tarikh", "tareekh", "what day", "which day", "kaun sa din", "kya din") -> LocalCommand.Date
        else -> null
    }

    private fun webSearch(s: String): LocalCommand? {
        if (OPEN_LAST.matches(s)) return null
        val q = Regex("^(?:search(?: for)?|google|find)\\s+(.+)$").matchEntire(s)?.groupValues?.get(1)?.trim()
        return if (!q.isNullOrBlank()) LocalCommand.WebSearch(q) else null
    }

    private fun openApp(s: String): LocalCommand? {
        val name = OPEN_FIRST.matchEntire(s)?.groupValues?.get(2) ?: OPEN_LAST.matchEntire(s)?.groupValues?.get(1) ?: return null
        val clean = name.split(" ").filterNot { it in setOf("app", "the", "my", "mera", "meri", "application") }.joinToString(" ")
        if (clean.isEmpty() || clean.split(" ").size > 3 || clean in NOT_APPS) return null
        if (clean.contains("chatgpt") && has(s, "voice")) return null
        return LocalCommand.OpenApp(clean)
    }

    private val ONES = listOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve",
        "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen",
    )
    private val TENS = listOf("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
    private val SOUNDS = listOf(
        "car do" to "kar do", "car the" to "kar do", "car or" to "karo", "car oh" to "karo", "caro" to "karo", "cairo" to "karo", "kairo" to "karo",
        "carro" to "karo", "kero" to "karo",
        "call or" to "kholo", "call oh" to "kholo", "colo" to "kholo", "kolo" to "kholo", "cool oh" to "kholo", "collar" to "kholo",
        "color" to "kholo", "caller" to "kholo", "kollo" to "kholo",
        "what s up" to "whatsapp", "whats up" to "whatsapp", "whats app" to "whatsapp", "what s app" to "whatsapp",
        "you tube" to "youtube", "kidney" to "kitni", "ghana" to "gaana", "garner" to "gaana", "flash light" to "flashlight",
        "bund" to "band", "bond" to "band", "jello" to "jalao", "chalo" to "chalao",
    )
    private val LEADS = listOf(
        "hey rabbit ai", "hi rabbit ai", "ok rabbit ai", "okay rabbit ai", "rabbit ai",
        "hey rabbit", "hi rabbit", "ok rabbit", "okay rabbit", "yeah rabbit", "rabbit",
        "hey rin ai", "hi rin ai", "ok rin ai", "okay rin ai", "rin ai",
        "hey rin", "hi rin", "ok rin", "okay rin", "yeah rin", "run rin", "rin",
        "hey shilex", "hi shilex", "ok shilex", "okay shilex", "yeah shilex", "a shilex", "shilex",
        "hey jarvis", "hi jarvis", "ok jarvis", "okay jarvis", "jarvis",
    )
    private val FILLERS = listOf("please", "plz", "zara", "jara", "ji", "na", "can you", "could you", "mera", "meri", "the")
    private val TAILS = listOf("kar do", "kardo", "kar dijiye", "kar dena", "karo", "kijiye", "kariye", "do", "de", "please")
    private val STOPS = setOf(
        "stop", "cancel", "bas", "ruko", "ruk jao", "chup", "never mind", "nevermind", "kuch nahi", "rehne",
        "go to sleep", "so jao", "standby", "that s all", "thats all", "bye",
    )
    private val PLAYS = setOf(
        "play", "resume", "play music", "resume music", "music play", "music resume", "music on", "music chalu",
        "music chalao", "gaana chalao", "gana chalao", "gaane chalao", "continue music", "play song",
    )
    private val MORE = Regex("\\b(and|aur|then|phir|message|msg|call|bhejo|send|whatsapp pe|on whatsapp)\\b.*\\b\\w+")
    private val NOT_APPS = setOf("timer", "alarm", "music", "torch", "flashlight", "song", "gaana")
    private val OPEN_FIRST = Regex("^(open|launch|start|kholo|khol)\\s+(.+)$")
    private val OPEN_LAST = Regex("^(.+?)\\s+(kholo|khol|kholiye|open|chalu|chalao|start|launch)$")
    private val BENGALI_APP_NAMES = mapOf(
        "ইউটিউব" to "YouTube",
        "ক্রোম" to "Chrome",
        "গুগল ক্রোম" to "Chrome",
        "সেটিংস" to "Settings",
        "হোয়াটসঅ্যাপ" to "WhatsApp",
        "ক্যামেরা" to "Camera",
        "ফোন" to "Phone",
        "মেসেজ" to "Messages",
        "জিমেইল" to "Gmail",
        "ম্যাপ" to "Maps",
        "গুগল ম্যাপস" to "Maps",
        "টিকটক" to "TikTok",
        "টেলিগ্রাম" to "Telegram",
        "মেসেঞ্জার" to "Messenger",
        "এসএমএস" to "Messages",
    )
}
