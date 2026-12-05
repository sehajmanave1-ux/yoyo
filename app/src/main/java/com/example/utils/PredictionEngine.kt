package com.example.utils

val COMMON_WORDS = listOf(
    "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
    "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
    "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
    "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
    "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
    "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
    "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
    "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
    "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
    "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
    "hello", "hey", "hi", "thanks", "thank", "please", "sorry", "great", "awesome",
    "amazing", "cool", "nice", "love", "blur", "keyboard", "glass", "frosted",
    "window", "screen", "theme", "dark", "light", "color", "tint", "opacity",
    "border", "settings", "typing", "swipe", "cursor", "clipboard", "emoji",
    "message", "chat", "photo", "scroll", "scrolling", "behind", "through",
    "android", "mobile", "phone", "layout", "design", "contrast", "smooth",
    "fast", "clean", "sharp", "bright", "sunset", "alpine", "kyoto", "lantern",
    "morning", "evening", "night", "tonight", "today", "tomorrow", "yesterday",
    "meeting", "studio", "coffee", "sketch", "prototype", "testing", "check",
    "looks", "feels", "really", "very", "much", "more", "better", "best",
    "working", "works", "ready", "done", "almost", "around", "before", "later",
    "soon", "sure", "okay", "yeah", "yes", "maybe", "probably", "definitely",
    "actually", "seriously", "literally", "exactly", "basically", "honestly",
    "send", "sent", "receive", "received", "believe", "separate", "calendar",
    "friend", "friends", "until", "always", "never", "often", "sometimes",
    "though", "thought", "enough", "where", "while",
    "start", "started", "starting", "update", "updated", "version", "sample",
    "feature", "features", "option", "options", "change", "changed", "switch",
    "toggle", "slider", "radius", "number", "numbers", "symbol", "symbols",
    "letter", "letters", "word", "words", "space", "spacebar", "delete",
    "backspace", "enter", "return", "shift", "caps", "sound", "volume",
    "haptic", "vibration", "delay", "height", "short", "tall", "normal",
    "dictionary", "personal", "suggest", "suggestion", "suggestions", "correct",
    "autocorrect", "feedback", "preview", "wallpaper", "background", "surface",
    "transparent", "translucent", "opaque", "fallback", "adaptive", "dynamic",
    "weather", "rain", "music", "camera", "picture", "image", "link", "share",
    "project", "github", "code", "build", "app", "application", "interface",
    "touch", "tap", "hold", "drag", "press", "quick", "easy", "simple",
    "going", "coming", "getting", "making", "taking", "looking", "feeling",
    "trying", "using", "adding", "saving", "pinned", "copied", "pasted",
    "here", "there", "right", "left", "down", "next", "last", "same", "such",
    "each", "every", "both", "few", "many", "several", "someone", "something",
    "everything", "anything", "nothing", "everyone", "anyone", "home", "office",
    "place", "world", "life", "week", "month", "hour", "minute", "second",
    "wait", "keep", "help", "talk", "call", "text", "read", "write", "typed",
    "type", "open", "close", "show", "hide", "turn", "move", "play", "stop"
)

val COMMON_TYPOS = mapOf(
    "teh" to "the",
    "hte" to "the",
    "adn" to "and",
    "taht" to "that",
    "tath" to "that",
    "wiht" to "with",
    "wtih" to "with",
    "woudl" to "would",
    "coudl" to "could",
    "shoudl" to "should",
    "recieve" to "receive",
    "seperate" to "separate",
    "occured" to "occurred",
    "definately" to "definitely",
    "untill" to "until",
    "becuase" to "because",
    "beacuse" to "because",
    "freind" to "friend",
    "beleive" to "believe",
    "calender" to "calendar",
    "tommorow" to "tomorrow",
    "tomorow" to "tomorrow",
    "mesage" to "message",
    "keybord" to "keyboard",
    "keybaord" to "keyboard",
    "blure" to "blur",
    "scrol" to "scroll",
    "thnaks" to "thanks",
    "thx" to "thanks",
    "helo" to "hello",
    "helllo" to "hello",
    "im" to "I'm",
    "ive" to "I've",
    "dont" to "don't",
    "cant" to "can't",
    "wont" to "won't",
    "didnt" to "didn't",
    "isnt" to "isn't",
    "youre" to "you're",
    "theyre" to "they're",
    "thats" to "that's",
    "whats" to "what's"
)

val BIGRAMS = mapOf(
    "how" to listOf("are", "is", "was"),
    "what" to listOf("is", "are", "do"),
    "thank" to listOf("you", "goodness", "everyone"),
    "thanks" to listOf("for", "so", "again"),
    "good" to listOf("morning", "night", "idea"),
    "on" to listOf("my", "the", "your"),
    "my" to listOf("way", "phone", "keyboard"),
    "let" to listOf("me", "us", "know"),
    "i" to listOf("am", "think", "love"),
    "i'm" to listOf("on", "testing", "going"),
    "looks" to listOf("great", "awesome", "clean"),
    "feels" to listOf("smooth", "great", "super"),
    "just" to listOf("tested", "sent", "checked"),
    "try" to listOf("scrolling", "typing", "switching"),
    "behind" to listOf("the", "this", "everything"),
    "the" to listOf("keyboard", "blur", "chat"),
    "blur" to listOf("radius", "strength", "effect")
)

val OFFENSIVE_WORDS = setOf(
    "damn", "hell", "crap", "idiot", "stupid", "dumb", "sucks", "trash"
)

fun editDistance(a: String, b: String): Int {
    val la = a.length
    val lb = b.length
    if (Math.abs(la - lb) > 2) return 99
    val dp = Array(la + 1) { IntArray(lb + 1) }
    for (i in 0..la) dp[i][0] = i
    for (j in 0..lb) dp[0][j] = j
    for (i in 1..la) {
        for (j in 1..lb) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[i][j] = minOf(
                dp[i - 1][j] + 1,
                dp[i][j - 1] + 1,
                dp[i - 1][j - 1] + cost
            )
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                dp[i][j] = minOf(dp[i][j], dp[i - 2][j - 2] + 1)
            }
        }
    }
    return dp[la][lb]
}

data class PredictionResult(
    val suggestions: List<String>,
    val autoCorrectCandidate: String?,
    val activeWord: String,
    val wordStartIndex: Int
)

private val COMMON_WORD_SET = COMMON_WORDS.toSet()

fun getPredictions(
    textBeforeCursor: String,
    personalDictionary: List<String>,
    blockOffensiveWords: Boolean
): PredictionResult {
    val wordRegex = Regex("([A-Za-z']+)$")
    val match = wordRegex.find(textBeforeCursor)
    val activeWord = match?.value ?: ""
    val wordStartIndex = if (match != null) textBeforeCursor.length - activeWord.length else textBeforeCursor.length

    val extraPersonal = personalDictionary.filter { !COMMON_WORD_SET.contains(it.lowercase()) }
    val combinedVocab = (extraPersonal + COMMON_WORDS).filter { word ->
        !blockOffensiveWords || !OFFENSIVE_WORDS.contains(word.lowercase())
    }

    if (activeWord.isEmpty()) {
        val prevTokens = textBeforeCursor.trim().lowercase().split(Regex("\\s+"))
        val lastToken = prevTokens.lastOrNull()?.replace(Regex("[^a-z']"), "") ?: ""
        val nextChoices = BIGRAMS[lastToken] ?: listOf("Hey", "The", "Looks")
        return PredictionResult(
            suggestions = nextChoices.take(3),
            autoCorrectCandidate = null,
            activeWord = "",
            wordStartIndex = wordStartIndex
        )
    }

    val lower = activeWord.lowercase()
    val isCapitalized = activeWord.isNotEmpty() && activeWord[0].isUpperCase()
    val formatCase: (String) -> String = { word ->
        if (isCapitalized && word.isNotEmpty() && word[0].lowercaseChar() != 'i') {
            word.replaceFirstChar { it.uppercase() }
        } else {
            word
        }
    }

    val directTypo = COMMON_TYPOS[lower]
    val prefixMatches = combinedVocab.filter { it.lowercase().startsWith(lower) }
    val fuzzyMatches = if (lower.length >= 2) {
        combinedVocab
            .map { w -> Pair(w, editDistance(lower, w.lowercase())) }
            .filter { entry -> entry.second > 0 && entry.second <= (if (lower.length <= 4) 1 else 2) }
            .sortedBy { it.second }
            .map { it.first }
    } else {
        emptyList()
    }

    val exactMatch = combinedVocab.find { it.lowercase() == lower }

    var autoCorrectCandidate: String? = null
    if (directTypo != null && (!blockOffensiveWords || !OFFENSIVE_WORDS.contains(directTypo.lowercase()))) {
        autoCorrectCandidate = formatCase(directTypo)
    } else if (exactMatch == null && lower.length >= 3 && fuzzyMatches.isNotEmpty()) {
        autoCorrectCandidate = formatCase(fuzzyMatches[0])
    }

    val ordered = mutableListOf<String>()
    val pushUnique: (String) -> Unit = { candidate ->
        val formatted = formatCase(candidate)
        if (!ordered.any { it.lowercase() == formatted.lowercase() }) {
            ordered.add(formatted)
        }
    }

    if (exactMatch != null) {
        pushUnique(exactMatch)
    } else if (autoCorrectCandidate != null) {
        pushUnique(autoCorrectCandidate)
    } else {
        pushUnique(activeWord)
    }

    for (w in prefixMatches) {
        if (ordered.size >= 3) break
        pushUnique(w)
    }

    for (w in fuzzyMatches) {
        if (ordered.size >= 3) break
        pushUnique(w)
    }

    if (ordered.size < 3 && !ordered.contains(activeWord)) {
        ordered.add(activeWord)
    }

    return PredictionResult(
        suggestions = ordered.take(3),
        autoCorrectCandidate = autoCorrectCandidate,
        activeWord = activeWord,
        wordStartIndex = wordStartIndex
    )
}
