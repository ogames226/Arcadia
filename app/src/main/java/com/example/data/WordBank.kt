package com.example.data

import com.example.model.AppLanguage

data class WordPuzzle(
    val word: String,
    val hintAr: String,
    val hintEn: String
)

object WordBank {
    val arabicWords = listOf(
        WordPuzzle("سماء", "فوقنا زرقاء وفيها الغيوم", "Blue sky above"),
        WordPuzzle("قمر", "ينير السماء ليلاً", "Shines at night"),
        WordPuzzle("شمس", "نجم يمدنا بالضوء والدفء", "Star of warmth"),
        WordPuzzle("بحر", "ماء مالح واسع", "Vast salty water"),
        WordPuzzle("جبل", "مرتفع شاهق من الصخور", "Tall rocky peak"),
        WordPuzzle("كتاب", "نقرأ فيه القصص والعلم", "Read stories in it"),
        WordPuzzle("نجم", "يلمع في الليل البعيد", "Twinkles at night"),
        WordPuzzle("وردة", "زهرة جميلة عطرة", "Fragrant flower"),
        WordPuzzle("صديق", "رفيق الدرب المخلص", "Loyal companion"),
        WordPuzzle("حاسوب", "جهاز ذكي للبرمجة والعمل", "Smart machine"),
        WordPuzzle("مكتبة", "مكان مليء بالكتب", "Place full of books"),
        WordPuzzle("جزيرة", "أرض يحيط بها الماء", "Land surrounded by water"),
        WordPuzzle("سحابة", "تحمل المطر في السماء", "Carries rain"),
        WordPuzzle("مفتاح", "يفتح الباب المغلق", "Opens a locked door"),
        WordPuzzle("ساعة", "تخبرنا بالوقت", "Tells the time"),
        WordPuzzle("حديقة", "مكان أخضر للأزهار والأشجار", "Green garden"),
        WordPuzzle("صاروخ", "ينطلق إلى الفضاء", "Launches to space"),
        WordPuzzle("قلعة", "حصن قديم من الحجر", "Ancient stone fortress"),
        WordPuzzle("فراشة", "حشرة بأجنحة ملونة", "Colorful winged insect"),
        WordPuzzle("بطل", "شجاع يتجاوز التحديات", "Brave hero"),
        WordPuzzle("كنز", "ثروة مخبأة ثمينة", "Hidden treasure"),
        WordPuzzle("محيط", "أكبر مسطح مائي", "Largest ocean"),
        WordPuzzle("صحراء", "أرض رملية واسعة", "Vast sandy land"),
        WordPuzzle("لوحة", "عمل فني مرسوم", "Painted artwork")
    )

    val englishWords = listOf(
        WordPuzzle("STAR", "Twinkles in the night sky", "Twinkles in the night sky"),
        WordPuzzle("GAME", "Play for fun and score", "Play for fun and score"),
        WordPuzzle("MOON", "Orbits around the Earth", "Orbits around the Earth"),
        WordPuzzle("NEON", "Bright glowing arcade light", "Bright glowing arcade light"),
        WordPuzzle("CODE", "Instructions for computers", "Instructions for computers"),
        WordPuzzle("QUIZ", "Test your knowledge", "Test your knowledge"),
        WordPuzzle("HERO", "Brave champion", "Brave champion"),
        WordPuzzle("GOLD", "Shiny precious metal", "Shiny precious metal"),
        WordPuzzle("PIXEL", "Tiny dot on a screen", "Tiny dot on a screen"),
        WordPuzzle("SPARK", "Tiny flash of light", "Tiny flash of light"),
        WordPuzzle("PUZZLE", "Brain teaser challenge", "Brain teaser challenge"),
        WordPuzzle("ROCKET", "Flies into outer space", "Flies into outer space"),
        WordPuzzle("PLANET", "World orbiting a star", "World orbiting a star"),
        WordPuzzle("GALAXY", "Billions of stars together", "Billions of stars together"),
        WordPuzzle("ARCADE", "Classic coin-op fun", "Classic coin-op fun"),
        WordPuzzle("TROPHY", "Prize for a winner", "Prize for a winner"),
        WordPuzzle("SHIELD", "Protects in battle", "Protects in battle"),
        WordPuzzle("CASTLE", "Medieval stone fortress", "Medieval stone fortress")
    )

    fun wordsFor(lang: AppLanguage): List<WordPuzzle> =
        if (lang == AppLanguage.AR) arabicWords else englishWords
}
