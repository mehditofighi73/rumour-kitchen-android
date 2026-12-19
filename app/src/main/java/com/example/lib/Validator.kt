package com.example.lib

import com.example.data.ConstraintsData
import com.example.model.Constraint
import com.example.model.ConstraintType
import com.example.model.ValidationResult

object Validator {

    private val punctuationRegex = Regex("""[،؛؟!\.\-—:«»"'\(\)\[\]…]+""")
    private val whitespaceRegex = Regex("""\s+""")
    private val digitRegex = Regex("""[0-9۰-۹]+""")

    fun countWords(raw: String): Int {
        val cleaned = raw.replace(punctuationRegex, " ").trim()
        if (cleaned.isEmpty()) return 0
        return cleaned.split(whitespaceRegex).count { it.isNotBlank() }
    }

    fun extractWords(raw: String): List<String> {
        val cleaned = raw.replace(punctuationRegex, " ").trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(whitespaceRegex).filter { it.isNotBlank() }
    }

    fun validate(text: String, constraint: Constraint): ValidationResult {
        val trimmed = text.trim()
        val words = countWords(trimmed)
        val chars = trimmed.length

        if (trimmed.isEmpty()) {
            return ValidationResult(
                isValid = false,
                message = "هنوز جمله‌ای ننوشته‌ای.",
                wordCount = 0,
                charCount = 0,
            )
        }

        if (chars > 140) {
            return ValidationResult(
                isValid = false,
                message = "جمله بیش از حد بلند است: ${FaUtils.toFaNumber(chars)} نویسه؛ حداکثر ۱۴۰ نویسه مجاز است.",
                wordCount = words,
                charCount = chars,
            )
        }

        return when (constraint.type) {
            ConstraintType.MAX_SIX_WORDS -> {
                if (words <= 6) {
                    ValidationResult(
                        isValid = true,
                        message = "درسته: ${FaUtils.toFaNumber(words)} از حداکثر ۶ کلمه.",
                        wordCount = words,
                        charCount = chars,
                    )
                } else {
                    ValidationResult(
                        isValid = false,
                        message = "جمله حداکثر ۶ کلمه می‌تواند داشته باشد؛ جملهٔ تو ${FaUtils.toFaNumber(words)} کلمه دارد.",
                        wordCount = words,
                        charCount = chars,
                    )
                }
            }

            ConstraintType.MAX_FOUR_WORDS -> {
                if (words <= 4) {
                    ValidationResult(
                        isValid = true,
                        message = "درسته: ${FaUtils.toFaNumber(words)} از حداکثر ۴ کلمه.",
                        wordCount = words,
                        charCount = chars,
                    )
                } else {
                    ValidationResult(
                        isValid = false,
                        message = "جمله حداکثر ۴ کلمه می‌تواند داشته باشد؛ جملهٔ تو ${FaUtils.toFaNumber(words)} کلمه دارد.",
                        wordCount = words,
                        charCount = chars,
                    )
                }
            }

            ConstraintType.HAS_COLOR -> {
                if (containsColor(trimmed)) {
                    ValidationResult(true, "درسته؛ نام رنگ در جمله پیدا شد.", words, chars)
                } else {
                    ValidationResult(false, "باید نام یک رنگ (مثلاً سیاه، آبی، قرمز یا زرد) بیاید.", words, chars)
                }
            }

            ConstraintType.HAS_NUMBER -> {
                if (containsNumber(trimmed)) {
                    ValidationResult(true, "درسته؛ عدد در جمله پیدا شد.", words, chars)
                } else {
                    ValidationResult(false, "باید یک عدد (با رقم مثل ۳ یا حروف مثل سه) داشته باشد.", words, chars)
                }
            }

            ConstraintType.HAS_ANIMAL -> {
                if (containsAnimal(trimmed)) {
                    ValidationResult(true, "درسته؛ نام حیوان در جمله پیدا شد.", words, chars)
                } else {
                    ValidationResult(false, "باید به یک حیوان (مثل گربه، کلاغ، سگ یا موش) اشاره کند.", words, chars)
                }
            }

            ConstraintType.STARTS_WITH_VABAAD -> {
                if (startsWithVaBaad(trimmed)) {
                    ValidationResult(true, "درسته؛ جمله با «و بعد» شروع شده.", words, chars)
                } else {
                    ValidationResult(false, "جمله باید با «و بعد» شروع شود.", words, chars)
                }
            }

            ConstraintType.NO_VERB -> {
                val foundVerb = findVerb(trimmed)
                if (foundVerb == null) {
                    ValidationResult(true, "بی‌نقص! هیچ فعلی پیدا نشد.", words, chars)
                } else {
                    ValidationResult(false, "فعلِ «$foundVerb» را بردار؛ این جمله نباید فعل داشته باشد.", words, chars)
                }
            }

            ConstraintType.SCIENTIFIC_TONE -> {
                if (containsScientificTone(trimmed)) {
                    ValidationResult(true, "درسته؛ جمله نشانه‌ای از استدلال علمی دارد.", words, chars)
                } else {
                    ValidationResult(
                        false,
                        "واژه‌ای مثل دلیل، فشار، دما، رطوبت، علت یا درصد اضافه کن.",
                        words,
                        chars,
                    )
                }
            }

            ConstraintType.COLOR_OR_SOUND -> {
                if (containsColor(trimmed) || containsSound(trimmed)) {
                    ValidationResult(true, "درسته؛ نشانهٔ رنگ یا صدا در جمله پیدا شد.", words, chars)
                } else {
                    ValidationResult(
                        false,
                        "باید یک رنگ (مثل سیاه، قرمز) یا یک صدا (مثل زنگ، تقه، پچ‌پچ) داشته باشد.",
                        words,
                        chars,
                    )
                }
            }
        }
    }

    fun containsColor(text: String): Boolean {
        val norm = FaUtils.normalizePersian(text)
        val tokens = extractWords(norm)
        return ConstraintsData.colorKeywords.any { kw ->
            val nkw = FaUtils.normalizePersian(kw)
            tokens.any { it == nkw || it.startsWith(nkw) }
        }
    }

    fun containsNumber(text: String): Boolean {
        if (digitRegex.containsMatchIn(text)) return true
        val norm = FaUtils.normalizePersian(text)
        val tokens = extractWords(norm)
        return ConstraintsData.numberWords.any { kw ->
            val nkw = FaUtils.normalizePersian(kw)
            tokens.any { it == nkw }
        }
    }

    fun containsAnimal(text: String): Boolean {
        val norm = FaUtils.normalizePersian(text)
        val tokens = extractWords(norm)
        return ConstraintsData.animalKeywords.any { kw ->
            val nkw = FaUtils.normalizePersian(kw)
            tokens.any { it == nkw || (it.length >= nkw.length && it.startsWith(nkw)) }
        }
    }

    fun containsSound(text: String): Boolean {
        val norm = FaUtils.normalizePersian(text)
        return ConstraintsData.soundKeywords.any { kw ->
            norm.contains(FaUtils.normalizePersian(kw))
        }
    }

    fun containsScientificTone(text: String): Boolean {
        val norm = FaUtils.normalizePersian(text)
        return ConstraintsData.scientificKeywords.any { kw ->
            norm.contains(FaUtils.normalizePersian(kw))
        }
    }

    fun startsWithVaBaad(text: String): Boolean {
        val norm = FaUtils.normalizePersian(text)
        return norm.startsWith("و بعد")
    }

    fun findVerb(text: String): String? {
        val norm = FaUtils.normalizePersian(text)
        val tokens = extractWords(norm)
        for (verb in ConstraintsData.commonVerbs) {
            val nVerb = FaUtils.normalizePersian(verb)
            if (nVerb.contains(' ')) {
                if (norm.contains(nVerb)) return verb
            } else {
                if (tokens.any { it == nVerb }) return verb
            }
        }
        return null
    }
}
