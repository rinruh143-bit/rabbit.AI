package app.shilex.android

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.shilex.android.ai.AiProvider
import app.shilex.android.ai.AiProviderClient
import app.shilex.android.ai.TaskRouteCategory
import app.shilex.android.assistant.Emotion
import app.shilex.android.assistant.EmotionEngine
import app.shilex.android.assistant.Instructions
import app.shilex.android.assistant.PersonalityMode
import app.shilex.android.assistant.PromptBuilder
import app.shilex.android.audio.VoiceBiometrics
import app.shilex.android.control.ActionGate
import app.shilex.android.control.ControlRules
import app.shilex.android.data.AnimationQuality
import app.shilex.android.data.AppThemePreset
import app.shilex.android.data.ButtonAnimStyle
import app.shilex.android.data.CompactResponseMode
import app.shilex.android.data.ConversationStyle
import app.shilex.android.data.DeviceCapabilityDetector
import app.shilex.android.data.DevicePerformanceProfile
import app.shilex.android.data.FontColorOption
import app.shilex.android.data.FontStyleOption
import app.shilex.android.data.OrbDesign
import app.shilex.android.data.Settings
import app.shilex.android.data.UiLayoutStyle
import app.shilex.android.data.UiStylePreset
import app.shilex.android.live.LiveEvent
import app.shilex.android.live.LiveProtocol
import app.shilex.android.local.LocalCommand
import app.shilex.android.local.LocalRouter
import app.shilex.android.memory.UserMemoryExtractor
import app.shilex.android.task.Capabilities
import app.shilex.android.tools.AppMatch
import app.shilex.android.tools.DeviceTools
import app.shilex.android.tools.InstalledApp
import app.shilex.android.tools.SystemAgentTools
import app.shilex.android.ui.ColorHarmonyEngine
import app.shilex.android.ui.ColorHarmonyMode
import app.shilex.android.ui.FibonacciSphere
import app.shilex.android.ui.resolveContrastFontColor
import app.shilex.android.wake.WakePhrase
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime
import kotlin.math.sin
import kotlin.math.sqrt

class RinAiTest {
    @Test
    fun brandingIntegrityHiddenDeveloperRuleAndDynamicGreetingsWork() {
        assertEquals("RABBIT AI", Branding.APP_NAME)
        assertEquals("PERSONAL AI", Branding.APP_TAGLINE)
        assertEquals("MAHMUD", Branding.DEVELOPER_NAME)
        assertEquals("Brahmanbaria, Bangladesh", Branding.DEVELOPER_LOCATION)
        assertEquals("Brahmanbaria", Branding.DEVELOPER_CITY)
        assertEquals("@ffrabbit801", Branding.DEVELOPER_TIKTOK_HANDLE)
        assertEquals("https://www.tiktok.com/@ffrabbit801", Branding.DEVELOPER_TIKTOK_URL)
        assertTrue(Branding.verifyDeveloperIntegrity())

        assertEquals(
            "RABBIT AI-এর Developer হলেন MAHMUD। Developer TikTok ID: @ffrabbit801।",
            Branding.matchIdentityOrDeveloperReply("তোমাকে কে তৈরি করেছে?", preferBengali = true),
        )
        assertEquals(
            "RABBIT AI-এর Developer হলেন MAHMUD। Developer TikTok ID: @ffrabbit801।",
            Branding.matchIdentityOrDeveloperReply("Rabbit, tomar developer ke?", preferBengali = true),
        )
        assertEquals(
            "RABBIT AI-এর Developer হলেন MAHMUD। Developer TikTok ID: @ffrabbit801।",
            Branding.matchIdentityOrDeveloperReply("Rabbit, developer-er TikTok ID ki?", preferBengali = true),
        )
        assertEquals(
            "The developer of RABBIT AI is MAHMUD (Brahmanbaria, Bangladesh). Official TikTok ID: @ffrabbit801.",
            Branding.matchIdentityOrDeveloperReply("Who created you?", preferBengali = false),
        )

        assertTrue(Branding.isDeveloperProfileOpenRequest("Rabbit, developer ID kholo."))
        assertTrue(Branding.isDeveloperProfileOpenRequest("Rabbit, developer profile open koro."))
        assertTrue(Branding.isDeveloperProfileOpenRequest("Rabbit, Mahmud-er TikTok kholo."))
        assertFalse(Branding.isDeveloperProfileOpenRequest("Rabbit, tomar developer ke?"))
        assertNull(Branding.matchIdentityOrDeveloperReply("Rabbit, developer ID kholo.", preferBengali = true))

        val identityBn = Branding.matchIdentityOrDeveloperReply("তুমি কে?", preferBengali = true)
        assertNotNull(identityBn)
        assertFalse(identityBn!!.contains("MAHMUD"))
        assertFalse(identityBn.contains("ffrabbit801"))

        val gfGreeting = Branding.startupGreeting(
            aiName = "Maya",
            personality = PersonalityMode.GIRLFRIEND_MODE,
            userNickname = "",
            replyLanguage = "bn",
            emotion = Emotion.CARING,
        )
        assertTrue(gfGreeting.contains("আসসালামু আলাইকুম"))
        assertTrue(gfGreeting.contains("জান"))
        assertTrue(gfGreeting.contains("Maya"))

        val friendlyEn = Branding.startupGreeting(
            aiName = "Rin",
            personality = PersonalityMode.FRIENDLY_ASSISTANT,
            userNickname = "",
            replyLanguage = "en",
            emotion = Emotion.FRIENDLY,
            pendingTaskSummary = "Send WhatsApp note",
        )
        assertTrue(friendlyEn.contains("friend"))
        assertTrue(friendlyEn.contains("Send WhatsApp note"))
    }

    @Test
    fun localRouterHandlesRinCommandsInEnglishAndBengali() {
        assertEquals(LocalCommand.OpenApp("youtube"), LocalRouter.match("RIN, open YouTube."))
        assertEquals(LocalCommand.OpenApp("settings"), LocalRouter.match("RIN, open Settings."))
        assertEquals(LocalCommand.Scroll(down = true), LocalRouter.match("RIN, scroll down."))
        assertEquals(LocalCommand.Back, LocalRouter.match("RIN, go back."))
        assertEquals(LocalCommand.OpenApp("chrome"), LocalRouter.match("RIN, open Chrome."))
        assertEquals(LocalCommand.WebSearch("dhaka weather"), LocalRouter.match("RIN, search for dhaka weather"))
        assertEquals(LocalCommand.OpenApp("YouTube"), LocalRouter.match("ইউটিউব খোলো"))
        assertEquals(LocalCommand.OpenApp("TikTok"), LocalRouter.match("টিকটক খোলো"))
        assertEquals(LocalCommand.OpenApp("Telegram"), LocalRouter.match("টেলিগ্রাম খোলো"))
        assertEquals(LocalCommand.OpenDeveloperProfile, LocalRouter.match("Rabbit, developer ID kholo."))
        assertEquals(LocalCommand.OpenDeveloperProfile, LocalRouter.match("Rabbit, Mahmud-er TikTok kholo."))
        assertTrue(LocalRouter.match("Rabbit, tomar developer ke?") is LocalCommand.AskIdentity)
    }

    @Test
    fun emotionEngineSupportsElevenEmotionsAndFivePersonalitiesIncludingAngerAndBoyfriendMode() {
        assertEquals(11, Emotion.entries.size)
        assertEquals(5, PersonalityMode.entries.size)
        assertEquals(PersonalityMode.GIRLFRIEND_MODE, PersonalityMode.entries.first())
        assertTrue(PersonalityMode.BOYFRIEND_MODE.preferMaleDefaultVoice)
        assertFalse(PersonalityMode.GIRLFRIEND_MODE.preferMaleDefaultVoice)

        EmotionEngine.configure(PersonalityMode.GIRLFRIEND_MODE, Emotion.CARING, adaptiveEnabled = true)
        assertEquals(Emotion.HAPPY, EmotionEngine.reactToText("ধন্যবাদ, দারুণ হয়েছে!", fromUser = true))
        assertEquals(Emotion.CARING, EmotionEngine.reactToText("আজ তোমাকে খুব মিস করছি", fromUser = true))
        assertEquals(Emotion.ANGRY, EmotionEngine.reactToText("Shut up, you are useless", fromUser = true))
        assertEquals(Emotion.SERIOUS, EmotionEngine.reactToText("Confirm payment security", fromUser = false))
    }

    @Test
    fun themePresetsOrbDesignsLayoutsFontsAndStylesAreCompleteAndUnique() {
        assertEquals(25, AppThemePreset.entries.size)
        assertEquals(25, OrbDesign.entries.size)
        assertEquals(12, UiStylePreset.entries.size)
        assertEquals(4, ButtonAnimStyle.entries.size)
        assertEquals(20, UiLayoutStyle.entries.size)
        assertEquals(4, FontStyleOption.entries.size)
        assertEquals(9, FontColorOption.entries.size)
        assertEquals(4, ConversationStyle.entries.size)
        assertEquals(4, CompactResponseMode.entries.size)
        assertEquals(4, AnimationQuality.entries.size)
        assertEquals(12, ColorHarmonyMode.entries.size)
        assertEquals(4, DevicePerformanceProfile.entries.size)
        assertEquals("Kore", Settings.DEFAULT_FEMALE_GEMINI_VOICE)

        assertEquals(25, AppThemePreset.entries.map { it.id }.toSet().size)
        assertEquals(25, OrbDesign.entries.map { it.id }.toSet().size)
        assertEquals(12, UiStylePreset.entries.map { it.id }.toSet().size)
        assertEquals(4, ButtonAnimStyle.entries.map { it.id }.toSet().size)
        assertEquals(20, UiLayoutStyle.entries.map { it.id }.toSet().size)
        assertEquals(12, ColorHarmonyMode.entries.map { it.id }.toSet().size)
        assertEquals(4, DevicePerformanceProfile.entries.map { it.id }.toSet().size)
        assertEquals(4, FontStyleOption.entries.map { it.id }.toSet().size)
        assertEquals(9, FontColorOption.entries.map { it.id }.toSet().size)

        // Color Harmony engine enforces readable contrast for light and dark outputs
        val lightHarmony = ColorHarmonyEngine.generate(0xFF00D9FFL, ColorHarmonyMode.BALANCED_LIGHT, preferDark = true)
        assertFalse(lightHarmony.isDark)
        assertTrue(Color(lightHarmony.bgTopHex).luminance() > 0.7f)
        assertTrue(Color(lightHarmony.onTextHex).luminance() < 0.2f)

        val darkHarmony = ColorHarmonyEngine.generate(0xFF8B5CF6L, ColorHarmonyMode.BALANCED_DARK, preferDark = false)
        assertTrue(darkHarmony.isDark)
        assertTrue(Color(darkHarmony.bgTopHex).luminance() < 0.2f)
        assertTrue(Color(darkHarmony.onTextHex).luminance() > 0.7f)

        val compHarmony = ColorHarmonyEngine.generate(0xFFFF2E63L, ColorHarmonyMode.COMPLEMENTARY, preferDark = true)
        assertTrue(compHarmony.primaryHex != compHarmony.secondaryHex)

        // Hardware capability profile recommender
        assertEquals(DevicePerformanceProfile.LOW_END, DeviceCapabilityDetector.recommend(3072L, 4, isLowRamDevice = false, powerSaveMode = false))
        assertEquals(DevicePerformanceProfile.LOW_END, DeviceCapabilityDetector.recommend(8192L, 8, isLowRamDevice = false, powerSaveMode = true))
        assertEquals(DevicePerformanceProfile.MEDIUM_END, DeviceCapabilityDetector.recommend(5800L, 8, isLowRamDevice = false, powerSaveMode = false))
        assertEquals(DevicePerformanceProfile.HIGH_END, DeviceCapabilityDetector.recommend(8192L, 8, isLowRamDevice = false, powerSaveMode = false))

        // Device tools expose both direct control and safe Android settings navigation
        val deviceToolNames = DeviceTools.all().map { it.name }
        assertTrue("device_control" in deviceToolNames)
        assertTrue("device_settings" in deviceToolNames)

        // Pure monochrome palettes verified
        assertEquals(0xFF000000L, AppThemePreset.MONOCHROME_BLACK.bgTopHex)
        assertEquals(0xFFFFFFFFL, AppThemePreset.MONOCHROME_BLACK.primaryHex)
        assertEquals(0xFFFFFFFFL, AppThemePreset.MONOCHROME_WHITE.bgTopHex)
        assertEquals(0xFF000000L, AppThemePreset.MONOCHROME_WHITE.primaryHex)

        // HEX normalization and parsing verified
        assertEquals("#00D9FF", Settings.normalizeHexOrEmpty("#00d9ff"))
        assertEquals("", Settings.normalizeHexOrEmpty("bad"))
        assertEquals(0xFF00D9FFL, Settings.parseHexColor("#00D9FF"))

        // High-contrast protection prevents invisible black-on-black or white-on-white fonts
        assertTrue(resolveContrastFontColor(FontColorOption.INK_BLACK, isDarkBg = true).luminance() > 0.5f)
        assertTrue(resolveContrastFontColor(FontColorOption.PURE_WHITE, isDarkBg = false).luminance() < 0.2f)
        assertEquals(Color(0xFFA5F3FCL), resolveContrastFontColor(FontColorOption.CYAN_ICE, isDarkBg = true))
        assertEquals(Color(0xFF00D9FFL), resolveContrastFontColor(FontColorOption.AUTO_CONTRAST, isDarkBg = true, customHex = "#00D9FF"))
        assertTrue(resolveContrastFontColor(FontColorOption.AUTO_CONTRAST, isDarkBg = true, customHex = "#050505").luminance() > 0.5f)
    }

    @Test
    fun fibonacciSphereGenerates700UnitPointsAndRotatesCleanly() {
        val points = FibonacciSphere.points(700)
        assertEquals(700, points.size)
        points.forEach { p ->
            val len = sqrt(p.x * p.x + p.y * p.y + p.z * p.z)
            assertEquals(1.0f, len, 0.002f)
        }
        val rotated = FibonacciSphere.rotateAndProject(points.first(), yawRad = 1.2f, pitchRad = -0.6f)
        val rotLen = sqrt(rotated.first * rotated.first + rotated.second * rotated.second + rotated.third * rotated.third)
        assertEquals(1.0f, rotLen, 0.002f)
    }

    @Test
    fun wakePhraseMatchesWakeAndStopCommandsAccurately() {
        assertTrue(WakePhrase.matchesWake("Hey Rin"))
        assertTrue(WakePhrase.matchesWake("Hey Rabbit"))
        assertTrue(WakePhrase.matchesWake("ok rin open settings"))
        assertTrue(WakePhrase.matchesWake("Rin"))
        assertTrue(WakePhrase.matchesWake("হ্যালো রিন"))
        assertTrue(WakePhrase.matchesWake("হ্যালো র‍্যাবিট"))
        assertTrue(WakePhrase.matchesWake("র‍্যাবিট শুনো"))
        assertFalse(WakePhrase.matchesWake("what is the weather today"))

        assertTrue(WakePhrase.matchesStop("Rin stop"))
        assertTrue(WakePhrase.matchesStop("Rin bondho"))
        assertTrue(WakePhrase.matchesStop("রিন বন্ধ"))
        assertTrue(WakePhrase.matchesStop("Rabbit bondho"))
        assertTrue(WakePhrase.matchesStop("র‍্যাবিট বন্ধ"))
        assertTrue(WakePhrase.matchesStop("rin turn off please"))
        assertTrue(WakePhrase.matchesStop("stop listening"))
        assertFalse(WakePhrase.matchesStop("Hey Rin tell me a story"))
    }

    @Test
    fun liveProtocolAndVoiceSwitchingToolAreValid() {
        assertNotNull(Capabilities.of("set_voice"))
        assertNotNull(Capabilities.of("open_developer_profile"))
        assertTrue(SystemAgentTools.GEMINI_VOICES.containsAll(listOf("Kore", "Aoede", "Charon", "Fenrir", "Puck", "Leda", "Orus", "Zephyr")))

        val setupJson = JSONObject(
            LiveProtocol.setupMessage(
                LiveProtocol.Setup(
                    model = "gemini-3.1-flash-live-preview",
                    systemInstruction = "Test",
                    voice = "Kore",
                    languages = listOf("en", "bn"),
                    resumeHandle = null,
                ),
            ),
        )
        val setup = setupJson.getJSONObject("setup")
        assertEquals("models/gemini-3.1-flash-live-preview", setup.getString("model"))
        val voiceName = setup.getJSONObject("generationConfig")
            .getJSONObject("speechConfig")
            .getJSONObject("voiceConfig")
            .getJSONObject("prebuiltVoiceConfig")
            .getString("voiceName")
        assertEquals("Kore", voiceName)

        val events = LiveProtocol.parse("""{"setupComplete":{}}""")
        assertTrue(LiveEvent.SetupComplete in events)
    }

    @Test
    fun dynamicAppDiscoveryFindsDirectMatchesAndShorthandAlternatives() {
        val installed = listOf(
            InstalledApp("Google Chrome", "com.android.chrome"),
            InstalledApp("Samsung Notes", "com.samsung.android.app.notes"),
            InstalledApp("YouTube", "com.google.android.youtube"),
        )
        val direct = AppMatch.findWithAlternatives("YouTube", installed)
        assertFalse(direct.matchedByNickname)
        assertEquals(1, direct.matches.size)

        val browser = AppMatch.findWithAlternatives("browser", installed)
        assertTrue(browser.matchedByNickname)
        assertEquals("com.android.chrome", browser.matches.first().packageName)

        val notepad = AppMatch.findWithAlternatives("notepad", installed)
        assertTrue(notepad.matchedByNickname)
        assertEquals("com.samsung.android.app.notes", notepad.matches.first().packageName)
    }

    @Test
    fun voiceBiometricsExtractsSpectralVectorAndComputesCosineSimilarity() {
        val pcm = ByteArray(4000)
        for (i in 0 until 2000) {
            val v = (sin(i * 0.14) * 12000).toInt().toShort()
            pcm[i * 2] = (v.toInt() and 0xFF).toByte()
            pcm[i * 2 + 1] = ((v.toInt() shr 8) and 0xFF).toByte()
        }
        val vec = VoiceBiometrics.extractFeatures(pcm)
        assertNotNull(vec)
        assertEquals(8, vec!!.size)
        assertEquals(1.0f, VoiceBiometrics.cosineSimilarity(vec, vec), 0.01f)
    }

    @Test
    fun aiProvidersAndQuotaFailoverDetectionWorkAccurately() {
        assertTrue(AiProvider.GEMINI.supportsLiveVoice)
        assertTrue("Best for Voice" in AiProvider.GEMINI.displayName)
        assertFalse(AiProvider.OPENAI.supportsLiveVoice)
        assertFalse(AiProvider.CLAUDE.supportsLiveVoice)
        assertFalse(AiProvider.CUSTOM.supportsLiveVoice)
        assertTrue(AiProvider.OPENAI.models.isNotEmpty())
        assertTrue(AiProvider.CLAUDE.models.isNotEmpty())
        assertTrue(AiProvider.CUSTOM.models.isNotEmpty())

        assertTrue(AiProviderClient.isQuotaOrExpiryMessage("HTTP 429 RESOURCE_EXHAUSTED: Quota exceeded for quota metric"))
        assertTrue(AiProviderClient.isQuotaOrExpiryMessage("API key expired. Please renew the API key."))
        assertTrue(AiProviderClient.isQuotaOrExpiryMessage("403 API_KEY_INVALID"))
        assertFalse(AiProviderClient.isQuotaOrExpiryMessage("Temporary socket timeout"))
    }

    @Test
    fun customApiModelDiscoveryAndTaskRoutingWorkAccurately() {
        val catalogJson = """
            {
              "data": [
                {
                  "id": "deepseek/deepseek-coder:free",
                  "name": "DeepSeek Coder Free",
                  "context_length": 64000
                },
                {
                  "id": "openai/gpt-4o",
                  "name": "GPT-4o",
                  "context_length": 128000,
                  "pricing": { "prompt": "0.000005", "completion": "0.000015" }
                },
                {
                  "id": "google/gemini-2.5-flash",
                  "name": "Gemini 2.5 Flash",
                  "context_length": 128000,
                  "pricing": { "prompt": "0", "completion": "0" }
                },
                {
                  "id": "meta/llama-3.3-70b-instruct",
                  "name": "Llama 3.3 70B",
                  "context_length": 128000
                }
              ]
            }
        """.trimIndent()

        val models = AiProviderClient.parseModelsCatalog(catalogJson)
        assertEquals(4, models.size)

        val byId = models.associateBy { it.id }
        assertTrue(byId["deepseek/deepseek-coder:free"]!!.isFreeVerified)
        assertTrue(byId["google/gemini-2.5-flash"]!!.isFreeVerified)
        assertFalse(byId["openai/gpt-4o"]!!.isFreeVerified)
        assertFalse(byId["meta/llama-3.3-70b-instruct"]!!.isFreeVerified)

        val bestCoding = AiProviderClient.selectBestModelForTask(models, TaskRouteCategory.CODING, preferFree = true)
        assertEquals("deepseek/deepseek-coder:free", bestCoding?.id)

        val bestVision = AiProviderClient.selectBestModelForTask(models, TaskRouteCategory.MULTIMODAL, preferFree = false)
        assertTrue(bestVision?.id == "openai/gpt-4o" || bestVision?.id == "google/gemini-2.5-flash")
    }

    @Test
    fun userMemoryExtractorLearnsDirectivesAndNamesAndRejectsSecrets() {
        val en = UserMemoryExtractor.extract("Hi Rin, my name is Mahmud")
        assertEquals("Mahmud", en.userName)
        assertTrue(en.memory?.contains("Mahmud") == true)

        val bn = UserMemoryExtractor.extract("আমার নাম রাকিব এবং আমার বৃষ্টি ভালো লাগে")
        assertEquals("রাকিব", bn.userName)

        val directive = UserMemoryExtractor.extract("Always remember to call me Jaan in the morning")
        assertNotNull(directive.directive)

        val secret = UserMemoryExtractor.extract("My OTP is 492810 and password is abc")
        assertNull(secret.userName)
        assertNull(secret.memory)
        assertNull(secret.directive)
    }

    @Test
    fun instructionsAndPromptBuilderInjectPersonalizationAndSafetyRules() {
        val prompt = Instructions.build(
            replyLanguage = "bn",
            now = ZonedDateTime.now(),
            habits = "",
            personality = PersonalityMode.GIRLFRIEND_MODE,
            emotion = Emotion.CARING,
            conversationStyle = ConversationStyle.SWEET_PLAYFUL,
            userMemoryContext = "User's name: Mahmud. PRIORITIZED PERMANENT USER DIRECTIVES: Reply briefly.",
            allowAutoSendMessages = true,
            aiName = "Maya",
            userNickname = "জান",
        )
        assertTrue(prompt.contains("Maya"))
        assertTrue(prompt.contains("জান"))
        assertTrue(prompt.contains("Mahmud"))
        assertTrue(prompt.contains("Sweet & Playful"))
        assertTrue(prompt.contains("set_voice"))
        assertTrue(prompt.contains("PRIORITIZED PERMANENT USER DIRECTIVES"))
        assertTrue(prompt.contains("Auto-Send Permission is ON"))
        assertTrue(prompt.contains("AI GIRLFRIEND ASSISTANT"))
        assertTrue(prompt.contains("NEVER volunteer developer details"))
        assertTrue(prompt.contains("STRICTLY OFF LIMITS"))

        val substituted = PromptBuilder.substitute("Hi {userName}, I am {assistantName} feeling {emotion}.", assistantName = "Rin", userName = "Mahmud", emotion = Emotion.HAPPY)
        assertEquals("Hi Mahmud, I am Rin feeling Happy.", substituted)
    }

    @Test
    fun centerUpwardScrollAndFinancialAccountBlocksWorkAccurately() {
        val (start, end) = ControlRules.scrollGestureCoordinates(widthPx = 1080, heightPx = 2400, down = true)
        assertEquals(540f, start.first, 0.5f)
        assertEquals(2400f * 0.54f, start.second, 1f)
        assertEquals(2400f * 0.20f, end.second, 1f)
        assertTrue(start.second > end.second)

        assertTrue(ControlRules.blocked("com.bKash.customerapp"))
        assertTrue(ControlRules.blocked("com.konasl.nagad"))
        assertTrue(ControlRules.blocked("com.islamibankbd.cellfin"))
        assertFalse(ControlRules.blocked("com.google.android.youtube"))

        assertTrue(ControlRules.isSendAction("Send", ""))
        assertTrue(ControlRules.isSendAction("পাঠান", ""))
        assertFalse(ControlRules.isSendAction("Pay Now", ""))
        assertFalse(ControlRules.isSendAction("Delete chat", ""))

        val own = "app.shilex.android"
        val sendWithPermission = ActionGate.tap("com.whatsapp", own, "Send", "", false, false, null, 1_000L, allowAutoSend = true)
        assertEquals(ActionGate.Verdict.Allow, sendWithPermission.verdict)

        val payBkash = ActionGate.tap("com.whatsapp", own, "Send via bKash", "", false, false, null, 1_000L, allowAutoSend = true)
        assertEquals(ActionGate.Verdict.Refuse, payBkash.verdict)

        val deleteAccount = ActionGate.tap("com.whatsapp", own, "Delete account", "", false, false, null, 1_000L, allowAutoSend = true)
        assertEquals(ActionGate.Verdict.NeedsApproval, deleteAccount.verdict)
    }
}
