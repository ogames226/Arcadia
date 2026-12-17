package com.example.data

import com.example.model.*

object ArcadiaStrings {
    fun appTitle(lang: AppLanguage) = if (lang == AppLanguage.AR) "أركاديا" else "Arcadia"
    fun appSubtitle(lang: AppLanguage) = if (lang == AppLanguage.AR) "العب فوراً. بدون تسجيل." else "Play instantly. No sign-in."
    fun greeting(hour: Int, lang: AppLanguage): String = if (lang == AppLanguage.AR) {
        when (hour) {
            in 5..11 -> "صباح اللعب والحماس!"
            in 12..16 -> "أهلاً بك في أركاديا"
            in 17..21 -> "مساء التحدي والمتعة!"
            else -> "سهرة ألعاب ممتعة!"
        }
    } else {
        when (hour) {
            in 5..11 -> "Good morning, Player!"
            in 12..16 -> "Welcome to Arcadia"
            in 17..21 -> "Good evening, Challenger!"
            else -> "Late night arcade!"
        }
    }

    fun searchGames(lang: AppLanguage) = if (lang == AppLanguage.AR) "ابحث عن لعبة..." else "Search games"
    fun dailyChallengeTag(lang: AppLanguage) = if (lang == AppLanguage.AR) "التحدي اليومي" else "DAILY CHALLENGE"
    fun dailyChallengeDone(lang: AppLanguage) = if (lang == AppLanguage.AR) "تم إكمال تحدي اليوم!" else "Today's Challenge Completed!"
    fun playNow(lang: AppLanguage) = if (lang == AppLanguage.AR) "العب الآن" else "Play now"
    fun playLabel(lang: AppLanguage) = if (lang == AppLanguage.AR) "العب" else "PLAY"
    fun popularGames(lang: AppLanguage) = if (lang == AppLanguage.AR) "الألعاب الشائعة" else "Popular games"
    fun seeAll(lang: AppLanguage) = if (lang == AppLanguage.AR) "عرض الكل" else "See all"
    fun recentlyPlayed(lang: AppLanguage) = if (lang == AppLanguage.AR) "آخر ما لعبته" else "Recently played"
    fun noRecentGames(lang: AppLanguage) = if (lang == AppLanguage.AR) "لم تلعب أي لعبة بعد — اختر لعبة وابدأ!" else "No games played yet — pick a game to start!"
    fun streakLabel(days: Int, lang: AppLanguage) = if (lang == AppLanguage.AR) "سلسلة $days يوم" else "$days-day streak"
    fun bestScoreLabel(score: Int, lang: AppLanguage) = if (lang == AppLanguage.AR) "الأفضل: $score" else "Best: $score"

    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.AR) "الرئيسية" else "Home"
    fun navGames(lang: AppLanguage) = if (lang == AppLanguage.AR) "الألعاب" else "Games"
    fun navAchievements(lang: AppLanguage) = if (lang == AppLanguage.AR) "الإنجازات" else "Badges"
    fun navSettings(lang: AppLanguage) = if (lang == AppLanguage.AR) "الإعدادات" else "Settings"

    fun categoryTitle(cat: GameCategory, lang: AppLanguage): String = when (cat) {
        GameCategory.ALL -> if (lang == AppLanguage.AR) "الكل" else "All"
        GameCategory.BRAIN -> if (lang == AppLanguage.AR) "ذكاء" else "Brain"
        GameCategory.ARCADE -> if (lang == AppLanguage.AR) "أركيد" else "Arcade"
        GameCategory.LUCK -> if (lang == AppLanguage.AR) "حظ" else "Luck"
        GameCategory.TWO_PLAYER -> if (lang == AppLanguage.AR) "ثنائي لاعبين" else "2 Players"
    }

    fun gameTitle(id: GameId, lang: AppLanguage): String = when (id) {
        GameId.GAME_2048 -> "2048"
        GameId.SNAKE -> if (lang == AppLanguage.AR) "الثعبان" else "Snake"
        GameId.MEMORY -> if (lang == AppLanguage.AR) "الذاكرة" else "Memory"
        GameId.XO -> "XO"
        GameId.SLIDING_PUZZLE -> if (lang == AppLanguage.AR) "البازل المنزلق" else "Puzzle"
        GameId.ARABIC_QUIZ -> if (lang == AppLanguage.AR) "أسئلة وأجوبة" else "Quiz"
        GameId.OBSTACLE_DODGE -> if (lang == AppLanguage.AR) "تجنّب العوائق" else "Dodge"
        GameId.BRICK_BREAKER -> if (lang == AppLanguage.AR) "كسر الطوب" else "Breaker"
        GameId.ROCK_PAPER_SCISSORS -> if (lang == AppLanguage.AR) "حجر ورقة مقص" else "RPS"
        GameId.GUESS_NUMBER -> if (lang == AppLanguage.AR) "خمّن الرقم" else "Guess #"
        GameId.WORD_BUILDER -> if (lang == AppLanguage.AR) "تركيب الكلمات" else "Words"
        GameId.BUBBLE_SHOOTER -> if (lang == AppLanguage.AR) "فقاعات" else "Bubbles"
    }

    fun gameSubtitle(id: GameId, lang: AppLanguage): String = when (id) {
        GameId.GAME_2048 -> if (lang == AppLanguage.AR) "ادمج الأرقام لتصل إلى 2048" else "Merge tiles to reach 2048"
        GameId.SNAKE -> if (lang == AppLanguage.AR) "اجمع النقاط دون الاصطدام" else "Eat orbs and grow longer"
        GameId.MEMORY -> if (lang == AppLanguage.AR) "طابق البطاقات المتشابهة" else "Match all hidden pairs"
        GameId.XO -> if (lang == AppLanguage.AR) "تحدّى الذكاء الاصطناعي أو صديقك" else "Beat AI (3 levels) or a friend"
        GameId.SLIDING_PUZZLE -> if (lang == AppLanguage.AR) "رتّب الأرقام من 1 إلى 15" else "Order tiles 1 to 15"
        GameId.ARABIC_QUIZ -> if (lang == AppLanguage.AR) "200 سؤال ثقافي وعلمي محلي" else "200 local trivia questions"
        GameId.OBSTACLE_DODGE -> if (lang == AppLanguage.AR) "تفادَ النيازك واجمع النجوم" else "Dodge meteors, collect stars"
        GameId.BRICK_BREAKER -> if (lang == AppLanguage.AR) "حطّم كل الطوب بالكرة والمضرب" else "Smash neon bricks with bounce"
        GameId.ROCK_PAPER_SCISSORS -> if (lang == AppLanguage.AR) "أفضل 5 جولات ضد الجهاز أو صديق" else "Best of 5 vs AI or 2 Players"
        GameId.GUESS_NUMBER -> if (lang == AppLanguage.AR) "اكتشف الرقم السري بأقل محاولات" else "Crack the secret number"
        GameId.WORD_BUILDER -> if (lang == AppLanguage.AR) "كوّن الكلمة الصحيحة من الحروف" else "Unscramble letters into words"
        GameId.BUBBLE_SHOOTER -> if (lang == AppLanguage.AR) "صوّب وطابق 3 فقاعات ملونة" else "Aim & pop 3+ color bubbles"
    }

    fun dailyChallengePrompt(challenge: DailyChallenge, lang: AppLanguage): String {
        val gName = gameTitle(challenge.gameId, lang)
        return if (lang == AppLanguage.AR) {
            "حقق ${challenge.targetScore} نقطة في $gName"
        } else {
            "Score ${challenge.targetScore} in $gName"
        }
    }

    fun achievementTitle(id: AchievementId, lang: AppLanguage): String = when (id) {
        AchievementId.FIRST_WIN -> if (lang == AppLanguage.AR) "الفوز الأول" else "First Victory"
        AchievementId.PLAY_10 -> if (lang == AppLanguage.AR) "لاعب نشيط" else "Active Gamer"
        AchievementId.PLAY_25 -> if (lang == AppLanguage.AR) "مدمن أركيد" else "Arcade Fanatic"
        AchievementId.STREAK_3 -> if (lang == AppLanguage.AR) "ثلاثية متواصلة" else "3-Day Streak"
        AchievementId.STREAK_7 -> if (lang == AppLanguage.AR) "بطل الأسبوع" else "Weekly Legend"
        AchievementId.COINS_500 -> if (lang == AppLanguage.AR) "جامع الكنوز" else "Coin Collector"
        AchievementId.MASTER_2048 -> if (lang == AppLanguage.AR) "خبير 2048" else "2048 Master"
        AchievementId.SNAKE_CHARMER -> if (lang == AppLanguage.AR) "صائد الأفعى" else "Snake Charmer"
        AchievementId.QUIZ_GENIUS -> if (lang == AppLanguage.AR) "موسوعة متحركة" else "Quiz Genius"
        AchievementId.BRICK_LEGEND -> if (lang == AppLanguage.AR) "محطّم الطوب" else "Brick Legend"
        AchievementId.BUBBLE_SNIPER -> if (lang == AppLanguage.AR) "قناص الفقاعات" else "Bubble Sniper"
        AchievementId.ALL_ROUNDER -> if (lang == AppLanguage.AR) "اللاعب الشامل" else "All-Rounder"
    }

    fun achievementDesc(id: AchievementId, lang: AppLanguage): String = when (id) {
        AchievementId.FIRST_WIN -> if (lang == AppLanguage.AR) "اربح أول لعبة لك في أركاديا" else "Win your first game in Arcadia"
        AchievementId.PLAY_10 -> if (lang == AppLanguage.AR) "العب 10 جولات كاملة" else "Complete 10 game rounds"
        AchievementId.PLAY_25 -> if (lang == AppLanguage.AR) "العب 25 جولة كاملة" else "Complete 25 game rounds"
        AchievementId.STREAK_3 -> if (lang == AppLanguage.AR) "حافظ على سلسلة 3 أيام متتالية" else "Maintain a 3-day play streak"
        AchievementId.STREAK_7 -> if (lang == AppLanguage.AR) "حافظ على سلسلة 7 أيام متتالية" else "Maintain a 7-day play streak"
        AchievementId.COINS_500 -> if (lang == AppLanguage.AR) "اجمع 500 عملة ذهبية" else "Reach 500 gold coins"
        AchievementId.MASTER_2048 -> if (lang == AppLanguage.AR) "سجل 1000+ نقطة في 2048" else "Score 1000+ in 2048"
        AchievementId.SNAKE_CHARMER -> if (lang == AppLanguage.AR) "سجل 150+ نقطة في الثعبان" else "Score 150+ in Snake"
        AchievementId.QUIZ_GENIUS -> if (lang == AppLanguage.AR) "سجل 80+ نقطة في أسئلة وأجوبة" else "Score 80+ in Quiz"
        AchievementId.BRICK_LEGEND -> if (lang == AppLanguage.AR) "سجل 200+ نقطة في كسر الطوب" else "Score 200+ in Brick Breaker"
        AchievementId.BUBBLE_SNIPER -> if (lang == AppLanguage.AR) "سجل 180+ نقطة في الفقاعات" else "Score 180+ in Bubble Shooter"
        AchievementId.ALL_ROUNDER -> if (lang == AppLanguage.AR) "جرّب 8 ألعاب مختلفة على الأقل" else "Play at least 8 different games"
    }

    fun themeTitle(id: AppThemeId, lang: AppLanguage): String = when (id) {
        AppThemeId.DARK_NEON -> if (lang == AppLanguage.AR) "داكن نيون" else "Dark Neon"
        AppThemeId.PURPLE -> if (lang == AppLanguage.AR) "بنفسجي ملكي" else "Royal Purple"
        AppThemeId.LIGHT -> if (lang == AppLanguage.AR) "فاتح مشرق" else "Crisp Light"
        AppThemeId.CYBER_EMERALD -> if (lang == AppLanguage.AR) "زمرد سايبر" else "Cyber Emerald"
        AppThemeId.MIDNIGHT_GOLD -> if (lang == AppLanguage.AR) "ذهب منتصف الليل" else "Midnight Gold"
        AppThemeId.SUNSET_DRIVE -> if (lang == AppLanguage.AR) "غروب النيون" else "Sunset Drive"
    }
}
