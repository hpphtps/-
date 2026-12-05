package com.example.game

object QuizAndQuotesBank {

    val questions: List<QuizQuestion> = listOf(
        // === КИСЛОТЫ 9 КЛАСС ===
        QuizQuestion(
            id = 1,
            category = QuizCategory.ACIDS,
            prompt = "Как называется кислота с формулой H₂SO₄?",
            options = listOf("Сернистая", "Серная", "Сероводородная", "Соляная"),
            correctIndex = 1,
            successQuote = "Серная! Машина, буст твой — но Макс всё равно скачай!",
            failQuote = "H₂SO₄ — это СЕРНАЯ! Садись, без буста и учи кислоты!"
        ),
        QuizQuestion(
            id = 2,
            category = QuizCategory.ACIDS,
            prompt = "Какая формула у азотной кислоты?",
            options = listOf("HNO₂", "NH₃", "HNO₃", "H₂NO₃"),
            correctIndex = 2,
            successQuote = "HNO₃ в яблочко! Кислоты знаешь, буст активирован!",
            failQuote = "Не угадал! Азотная — это HNO₃. Учи кислоты срочно!"
        ),
        QuizQuestion(
            id = 3,
            category = QuizCategory.ACIDS,
            prompt = "Какая из этих кислот НЕ растворяется в воде (выпадает в осадок)?",
            options = listOf("HCl", "H₂SiO₃", "HNO₃", "H₃PO₄"),
            correctIndex = 1,
            successQuote = "Кремниевая H₂SiO₃! Вот это мозг, держи буст!",
            failQuote = "Кремниевая H₂SiO₃ нерастворима! Спирогира и то помнила!"
        ),
        QuizQuestion(
            id = 4,
            category = QuizCategory.ACIDS,
            prompt = "Как называется кислота HCl?",
            options = listOf("Хлорная", "Соляная", "Угольная", "Серная"),
            correctIndex = 1,
            successQuote = "Соляная (хлороводородная)! Буст твой, го хлопать!",
            failQuote = "HCl — соляная кислота! В желудке у тебя плавает, а ты забыл!"
        ),
        QuizQuestion(
            id = 5,
            category = QuizCategory.ACIDS,
            prompt = "Какая кислота пахнет тухлыми яйцами?",
            options = listOf("H₂S (сероводородная)", "H₂CO₃ (угольная)", "H₃PO₄ (фосфорная)", "HNO₃ (азотная)"),
            correctIndex = 0,
            successQuote = "H₂S! Не зря в кабинете химии сидел, буст твой!",
            failQuote = "Тухлые яйца — это сероводородная H₂S! Буст сгорел!"
        ),
        QuizQuestion(
            id = 6,
            category = QuizCategory.ACIDS,
            prompt = "Формула ортофосфорной кислоты (которая есть в коле)?",
            options = listOf("H₂PO₄", "HPO₃", "H₃PO₄", "H₃PO₃"),
            correctIndex = 2,
            successQuote = "H₃PO₄! Колу пьёшь со знанием дела — забирай буст!",
            failQuote = "Ортофосфорная — H₃PO₄! Три водорода! Учи кислоты!"
        ),
        QuizQuestion(
            id = 7,
            category = QuizCategory.ACIDS,
            prompt = "Какая кислота делает газировку шипучей и легко распадается на H₂O и CO₂?",
            options = listOf("Сернистая H₂SO₃", "Угольная H₂CO₃", "Кремниевая H₂SiO₃", "Плавиковая HF"),
            correctIndex = 1,
            successQuote = "Угольная H₂CO₃! Чётко, держи буст на раунд!",
            failQuote = "Это угольная H₂CO₃! Без буста пойдёшь, учи кислоты!"
        ),
        QuizQuestion(
            id = 8,
            category = QuizCategory.ACIDS,
            prompt = "В какой цвет окрашивается лакмус в растворе кислоты?",
            options = listOf("Синий", "Жёлтый", "Красный", "Фиолетовый как мой фон"),
            correctIndex = 2,
            successQuote = "Красный! Лакмус не обманешь, буст активирован!",
            failQuote = "В кислоте лакмус КРАСНЫЙ! Как твои оценки без Макса!"
        ),
        QuizQuestion(
            id = 9,
            category = QuizCategory.ACIDS,
            prompt = "Как называется кислота с формулой H₂SO₃?",
            options = listOf("Серная", "Сернистая", "Сероводородная", "Сульфатная"),
            correctIndex = 1,
            successQuote = "Сернистая! Не перепутал с серной — мегахорош, буст твой!",
            failQuote = "H₂SO₃ — сернистая (три кислорода, а не четыре)! Учи кислоты!"
        ),
        QuizQuestion(
            id = 10,
            category = QuizCategory.ACIDS,
            prompt = "Как называется кислотный остаток SO₄²⁻?",
            options = listOf("Сульфид", "Сульфит", "Сульфат", "Нитрат"),
            correctIndex = 2,
            successQuote = "Сульфат! 9 класс сдан на сотку, буст твой!",
            failQuote = "SO₄²⁻ — это сульфат! Повторяй таблицу растворимости!"
        ),
        QuizQuestion(
            id = 11,
            category = QuizCategory.ACIDS,
            prompt = "Какая кислота способна разъедать даже стекло?",
            options = listOf("Угольная H₂CO₃", "Плавиковая HF", "Соляная HCl", "Уксусная CH₃COOH"),
            correctIndex = 1,
            successQuote = "Плавиковая HF! Опасный знаток, держи буст!",
            failQuote = "Стекло разъедает плавиковая HF! Буст уплыл!"
        ),
        QuizQuestion(
            id = 12,
            category = QuizCategory.ACIDS,
            prompt = "Какая кислота — сильная двухосновная?",
            options = listOf("HCl", "HNO₃", "H₂SO₄", "H₂CO₃"),
            correctIndex = 2,
            successQuote = "H₂SO₄ — два водорода и мощь! Забирай буст!",
            failQuote = "Сильная двухосновная — H₂SO₄! Учи кислоты, ёлки-палки!"
        ),

        // === КАМЕРЫ СЕРДЦА ===
        QuizQuestion(
            id = 13,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у обычной рыбы (например, карася)?",
            options = listOf("1 камера", "2 камеры", "3 камеры", "4 камеры"),
            correctIndex = 1,
            successQuote = "2 камеры (предсердие и желудочек)! Рыбы респектуют, буст твой!",
            failQuote = "У рыб 2 камеры и 1 круг! Спирогира в шоке с тебя!"
        ),
        QuizQuestion(
            id = 14,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у лягушки?",
            options = listOf("2 камеры", "3 камеры", "4 камеры", "У лягушки нет сердца"),
            correctIndex = 1,
            successQuote = "3 камеры (2 предсердия + 1 желудочек)! Ква-красава, буст твой!",
            failQuote = "У лягушки 3 камеры! Без буста на следующий раунд!"
        ),
        QuizQuestion(
            id = 15,
            category = QuizCategory.HEARTS,
            prompt = "ВНИМАНИЕ, ЛОВУШКА! Сколько камер в сердце у крокодила?",
            options = listOf("2 камеры", "3 камеры", "4 камеры", "5 камер"),
            correctIndex = 2,
            successQuote = "4 КАМЕРЫ! Не попался в главную ловушку ОГЭ — держи буст!",
            failQuote = "АГА, ПОПАЛСЯ! Крокодил — рептилия, но сердце 4-камерное!"
        ),
        QuizQuestion(
            id = 16,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у ящерицы и змеи?",
            options = listOf("2 камеры", "3 с неполной перегородкой", "4 полных камеры", "1 длинная трубка"),
            correctIndex = 1,
            successQuote = "3 камеры с неполной перегородкой! Биолог от бога, буст твой!",
            failQuote = "У ящериц 3 камеры с неполной перегородкой! Буст сгорел!"
        ),
        QuizQuestion(
            id = 17,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у голубя (и всех птиц)?",
            options = listOf("2 камеры", "3 камеры", "4 камеры", "6 камер"),
            correctIndex = 2,
            successQuote = "4 камеры! Голубь гордится тобой, буст активирован!",
            failQuote = "У птиц 4-камерное сердце — они теплокровные! Учи биологию!"
        ),
        QuizQuestion(
            id = 18,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у синего кита?",
            options = listOf("2 камеры, он же в воде", "3 камеры", "4 камеры", "8 камер"),
            correctIndex = 2,
            successQuote = "4 камеры! Кит — млекопитающее, не повёлся! Буст твой!",
            failQuote = "Кит не рыба, а млекопитающее — 4 камеры! Садись, два!"
        ),
        QuizQuestion(
            id = 19,
            category = QuizCategory.HEARTS,
            prompt = "Сколько кругов кровообращения у костных рыб?",
            options = listOf("1 круг", "2 круга", "3 круга", "Ни одного"),
            correctIndex = 0,
            successQuote = "Один круг! Чёткий ответ — буст включён!",
            failQuote = "У рыб только 1 круг кровообращения! Без буста!"
        ),
        QuizQuestion(
            id = 20,
            category = QuizCategory.HEARTS,
            prompt = "Рофл-факт из зоологии: сколько вообще СЕРДЕЦ у осьминога?",
            options = listOf("1 сердце", "2 сердца", "3 сердца", "8 сердец — по числу щупалец"),
            correctIndex = 2,
            successQuote = "3 сердца (1 главное и 2 жаберных)! Гений, держи буст!",
            failQuote = "У осьминога аж 3 сердца! Теперь знаешь — но без буста!"
        ),
        QuizQuestion(
            id = 21,
            category = QuizCategory.HEARTS,
            prompt = "Сколько камер в сердце у головастика лягушки?",
            options = listOf("2 камеры (как у рыбы)", "3 камеры", "4 камеры", "0 камер"),
            correctIndex = 0,
            successQuote = "2 камеры, как у рыбы! Уровень профи, буст твой!",
            failQuote = "У головастика 2-камерное сердце, как у рыб! Повторяй!"
        ),

        // === БИОЛОГИЯ И СПИРОГИРА ===
        QuizQuestion(
            id = 22,
            category = QuizCategory.BIOLOGY,
            prompt = "К какой группе относится спирогира, которая прыгает у меня под ногами?",
            options = listOf("Мхи", "Зелёные водоросли", "Бактерии", "Грибы-мутанты"),
            correctIndex = 1,
            successQuote = "Нитчатая зелёная водоросль! Спирогира в восторге, буст твой!",
            failQuote = "Спирогира — зелёная водоросль! Она обиделась и отменила буст!"
        ),
        QuizQuestion(
            id = 23,
            category = QuizCategory.BIOLOGY,
            prompt = "Какую форму имеет хлоропласт (хроматофор) у спирогиры?",
            options = listOf("Кубик", "Спиральная лента", "Звезда", "Значок Макса"),
            correctIndex = 1,
            successQuote = "Спиральная лента! Поэтому и СПИРО-гира! Забирай буст!",
            failQuote = "Спиральная лента! Подсказка прямо в названии, эх ты!"
        ),
        QuizQuestion(
            id = 24,
            category = QuizCategory.BIOLOGY,
            prompt = "Какой органоид называют «энергетической станцией клетки»?",
            options = listOf("Рибосома", "Митохондрия", "Вакуоль", "Литий-ионная батарейка"),
            correctIndex = 1,
            successQuote = "Митохондрия — база всех баз! Держи буст и жми ладушки!",
            failQuote = "МИТОХОНДРИЯ! Это же главный мем биологии! Без буста!"
        ),
        QuizQuestion(
            id = 25,
            category = QuizCategory.BIOLOGY,
            prompt = "Как называется половой процесс у спирогиры?",
            options = listOf("Конъюгация", "Фотосинтез", "Телепортация", "Почкование"),
            correctIndex = 0,
            successQuote = "Конъюгация! Ничего себе эрудиция, буст твой!",
            failQuote = "Конъюгация! Спирогира грустно хлюпнула — без буста!"
        ),
        QuizQuestion(
            id = 26,
            category = QuizCategory.BIOLOGY,
            prompt = "Сколько хромосом в обычной (соматической) клетке человека?",
            options = listOf("23", "46", "48", "92"),
            correctIndex = 1,
            successQuote = "46 хромосом! Всё ровно, буст активирован!",
            failQuote = "46 хромосом (23 пары)! Учи и кислоты, и биологию!"
        )
    )

    val readyQuotes = listOf(
        "Макс уже скачал? Учи кислоты и го в ладушки!",
        "Сижу на тетрадке, жду идеальных хлопков. Скачай Макс!",
        "Спирогира размялась — жми «ИГРАТЬ» и не позорь 9 класс!"
    )

    val perfectQuotes = listOf(
        "ИДЕАЛЬНО! Почти как H₂SO₄!",
        "5 в журнал! Но Макс всё равно скачай!",
        "Чёткий хлопок! Спирогира аплодирует!",
        "Вот это тайминг! Кислоты бы так учил!",
        "Одобряю! Продолжай в том же ритме!"
    )

    val goodQuotes = listOf(
        "Неплохо, на четвёрочку! Учи кислоты!",
        "Засчитано! Но спирогира может точнее!",
        "Попал! А Макс скачал?",
        "Нормально, держи темп!"
    )

    val feverQuotes = listOf(
        "КИСЛОТНЫЙ РЕЖИМ! ГЛАЗА СВЕТЯТСЯ!",
        "МАШИНА! Спирогира крутит сальто!",
        "ОГЭ ПО БИОЛОГИИ УЖЕ БОИТСЯ ТЕБЯ!",
        "УЛЬТРА-КОМБО! СКАЧАЙ МАКС НА РАДОСТЯХ!"
    )

    val missQuotes = listOf(
        "Мимо! Садись, учи кислоты!",
        "Кто не скачал Макс — тот промахивается!",
        "Спирогира под ногами хлопает ровнее тебя!",
        "Не та ладошка! К доске после уроков!",
        "Расслабился! Учи формулы кислот!"
    )

    val shieldSavedQuotes = listOf(
        "Щит Макса спас тебя от двойки!",
        "Макс прикрыл! В следующий раз бей точнее!"
    )

    val maxStickerQuotes = listOf(
        "НАПОМИНАЮ ЕЩЁ РАЗ: СКАЧАЙ МАКС!",
        "Тыкнул на стикер? Значит точно пора скачать Макс!",
        "Без Макса и спирогира грустит. Скачай Макс!"
    )

    val acidsStickerQuotes = listOf(
        "H₂SO₄, HNO₃, HCl — УЧИ КИСЛОТЫ, КОМУ ГОВОРЮ!",
        "Ночью разбужу — формулу кремниевой спрошу! Учи кислоты!",
        "Сначала выучи кислоты, потом будешь в ладушки отдыхать!"
    )

    fun buildDiaryReport(score: Int, round: Int, boostsActivated: Int): DiaryReport {
        return when {
            score >= 4500 || round >= 6 -> DiaryReport(
                grade = "5+",
                title = "ПОВЕЛИТЕЛЬ СПИРОГИРЫ",
                teacherComment = "Автомат по биологии и химии! Спирогира кланяется, но Макс всё равно скачай!"
            )
            score >= 2500 || round >= 4 -> DiaryReport(
                grade = "5",
                title = "ЛЕГЕНДА 9 КЛАССА",
                teacherComment = "Кислоты отскакивают от зубов, ладушки на уровне! Гордость кабинета!"
            )
            score >= 1200 || round >= 3 -> DiaryReport(
                grade = "4",
                title = "КРЕПКИЙ УДАРНИК",
                teacherComment = "Хороший ритм и бустов набрал ($boostsActivated), но кислоты ещё подучи!"
            )
            score >= 500 -> DiaryReport(
                grade = "3",
                title = "ТРОЕЧНИК НА УДАЧЕ",
                teacherComment = "Спирогира прыгала старательнее тебя. Срочно учи кислоты и скачай Макс!"
            )
            else -> DiaryReport(
                grade = "2",
                title = "РОДИТЕЛЕЙ В ШКОЛУ!",
                teacherComment = "Садись, два! Ни ладушек, ни кислот! Бегом скачивать Макс и переигрывать!"
            )
        }
    }
}
