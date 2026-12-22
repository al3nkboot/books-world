package com.midroid5g.booksworld.data

/**
 * Hand-picked free-books catalogue: 25 famous Arabic titles from Hindawi and
 * 25 famous English titles from Standard Ebooks, grouped by category.
 * Every entry was licence-checked book by book on 2026-12-22 (Arabic texts
 * are public domain and/or their Hindawi design/translation is CC BY 4.0
 * with attribution; Standard Ebooks contributions are CC0 1.0 over public
 * domain texts). No book text or cover is bundled; a book file is
 * downloaded only when the user asks, from the two sources only
 * (see FreeBookFiles), and read inside the app.
 * English page counts are approximate (reflowable ebooks) and Arabic counts
 * are Hindawi's where published (0 = not published); both are editable after
 * adding a book to the library.
 */
enum class FreeBookLanguage { ARABIC, ENGLISH }

enum class FreeBookCategory {
    NOVEL, HISTORY, LITERATURE, PHILOSOPHY, SCIENCE,
    BIOGRAPHY, RELIGION, CHILDREN, MYSTERY, SCIFI,
}

data class FreeBook(
    val title: String,
    val author: String,
    val category: FreeBookCategory,
    val language: FreeBookLanguage,
    val source: String,
    val license: String,
    val url: String,
    val pages: Int = 0,
)

object FreeBookCatalog {
    val books: List<FreeBook> = listOf(
        FreeBook("زينب", "محمد حسين هيكل", FreeBookCategory.NOVEL, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/28493759/", 0),
        FreeBook("ماجدولين", "مصطفى لطفي المنفلوطي", FreeBookCategory.NOVEL, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/74280904/", 145),
        FreeBook("الأجنحة المتكسرة", "جبران خليل جبران", FreeBookCategory.NOVEL, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/46094724/", 0),
        FreeBook("أرمانوسة المصرية", "جُرجي زيدان", FreeBookCategory.NOVEL, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/71858151/", 0),
        FreeBook("إبراهيم الكاتب", "إبراهيم عبد القادر المازني", FreeBookCategory.NOVEL, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/63502629/", 0),
        FreeBook("دمعة وابتسامة", "جبران خليل جبران", FreeBookCategory.LITERATURE, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/68407095/", 92),
        FreeBook("النظرات", "مصطفى لطفي المنفلوطي", FreeBookCategory.LITERATURE, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/94061468/", 0),
        FreeBook("العبرات", "مصطفى لطفي المنفلوطي", FreeBookCategory.LITERATURE, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/29373683/", 136),
        FreeBook("وحي القلم", "مصطفى صادق الرافعي", FreeBookCategory.LITERATURE, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/61379142/", 0),
        FreeBook("الشوقيات", "أحمد شوقي", FreeBookCategory.LITERATURE, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/70706142/", 862),
        FreeBook("عبقرية محمد ﷺ", "عباس محمود العقاد", FreeBookCategory.HISTORY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/15814636/", 148),
        FreeBook("حياة محمد ﷺ", "محمد حسين هيكل", FreeBookCategory.HISTORY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/20604026/", 542),
        FreeBook("فجر الإسلام", "أحمد أمين", FreeBookCategory.HISTORY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/92024806/", 332),
        FreeBook("تاريخ ابن خلدون", "شكيب أرسلان", FreeBookCategory.HISTORY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/74797079/", 0),
        FreeBook("مصارع الخلفاء", "كامل كيلاني", FreeBookCategory.HISTORY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/74640940/", 88),
        FreeBook("حي بن يقظان", "ابن طفيل", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/90463596/", 90),
        FreeBook("فلسفة الغزالي", "عباس محمود العقاد", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام", "https://www.hindawi.org/books/47470505/", 0),
        FreeBook("ابن رشد", "عباس محمود العقاد", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/73941747/", 144),
        FreeBook("ابن سينا", "عباس محمود العقاد", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/72573693/", 0),
        FreeBook("مبادئ التحليل النفسي", "محمد فؤاد جلال", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/72426903/", 0),
        FreeBook("علي بابا", "كامل كيلاني", FreeBookCategory.CHILDREN, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/85949170/", 22),
        FreeBook("لَوْلَبَة أميرة الغزلان", "كامل كيلاني", FreeBookCategory.CHILDREN, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/86040835/", 0),
        FreeBook("الأطفال الخمسة وعفريت الرمال", "إديث نسبيت", FreeBookCategory.CHILDREN, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/30728384/", 160),
        FreeBook("الرياح وأشجار الصفصاف", "كينيث جرام", FreeBookCategory.CHILDREN, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/72597415/", 0),
        FreeBook("ديفيد كوبرفيلد للأطفال", "تشارلز ديكنز", FreeBookCategory.CHILDREN, FreeBookLanguage.ARABIC, "مؤسسة هنداوي", "ملك عام · CC BY 4.0", "https://www.hindawi.org/books/62705804/", 0),
        FreeBook("Pride and Prejudice", "Jane Austen", FreeBookCategory.NOVEL, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/jane-austen/pride-and-prejudice", 432),
        FreeBook("Jane Eyre", "Charlotte Brontë", FreeBookCategory.NOVEL, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/charlotte-bronte/jane-eyre", 500),
        FreeBook("Wuthering Heights", "Emily Brontë", FreeBookCategory.NOVEL, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/emily-bronte/wuthering-heights", 350),
        FreeBook("Great Expectations", "Charles Dickens", FreeBookCategory.NOVEL, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/charles-dickens/great-expectations", 505),
        FreeBook("The Great Gatsby", "F. Scott Fitzgerald", FreeBookCategory.NOVEL, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/f-scott-fitzgerald/the-great-gatsby", 180),
        FreeBook("Frankenstein", "Mary Shelley", FreeBookCategory.SCIFI, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/mary-shelley/frankenstein", 280),
        FreeBook("Alice’s Adventures in Wonderland", "Lewis Carroll", FreeBookCategory.SCIFI, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/lewis-carroll/alices-adventures-in-wonderland/john-tenniel", 200),
        FreeBook("The Time Machine", "H. G. Wells", FreeBookCategory.SCIFI, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/h-g-wells/the-time-machine", 118),
        FreeBook("The War of the Worlds", "H. G. Wells", FreeBookCategory.SCIFI, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/h-g-wells/the-war-of-the-worlds", 287),
        FreeBook("The Wonderful Wizard of Oz", "L. Frank Baum", FreeBookCategory.SCIFI, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/l-frank-baum/the-wonderful-wizard-of-oz", 236),
        FreeBook("The Adventures of Sherlock Holmes", "Arthur Conan Doyle", FreeBookCategory.MYSTERY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/arthur-conan-doyle/the-adventures-of-sherlock-holmes", 307),
        FreeBook("The Hound of the Baskervilles", "Arthur Conan Doyle", FreeBookCategory.MYSTERY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/arthur-conan-doyle/the-hound-of-the-baskervilles", 256),
        FreeBook("Treasure Island", "Robert Louis Stevenson", FreeBookCategory.MYSTERY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/robert-louis-stevenson/treasure-island", 311),
        FreeBook("The Count of Monte Cristo", "Alexandre Dumas", FreeBookCategory.MYSTERY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/alexandre-dumas/the-count-of-monte-cristo/chapman-and-hall", 1276),
        FreeBook("The Moonstone", "Wilkie Collins", FreeBookCategory.MYSTERY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/wilkie-collins/the-moonstone", 528),
        FreeBook("Meditations", "Marcus Aurelius", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/marcus-aurelius/meditations/george-long", 254),
        FreeBook("The Prince", "Niccolò Machiavelli", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/niccolo-machiavelli/the-prince/w-k-marriott", 140),
        FreeBook("Walden", "Henry David Thoreau", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/henry-david-thoreau/walden", 352),
        FreeBook("Tao Te Ching", "Laozi", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/laozi/tao-te-ching/james-legge", 160),
        FreeBook("Beyond Good and Evil", "Friedrich Nietzsche", FreeBookCategory.PHILOSOPHY, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/friedrich-nietzsche/beyond-good-and-evil/helen-zimmern", 240),
        FreeBook("Hamlet", "William Shakespeare", FreeBookCategory.LITERATURE, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/william-shakespeare/hamlet", 342),
        FreeBook("Paradise Lost", "John Milton", FreeBookCategory.LITERATURE, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/john-milton/paradise-lost", 453),
        FreeBook("Don Juan", "Lord Byron", FreeBookCategory.LITERATURE, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/lord-byron/don-juan", 624),
        FreeBook("Leaves of Grass", "Walt Whitman", FreeBookCategory.LITERATURE, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/walt-whitman/leaves-of-grass", 624),
        FreeBook("The Canterbury Tales", "Geoffrey Chaucer", FreeBookCategory.LITERATURE, FreeBookLanguage.ENGLISH, "Standard Ebooks", "CC0 1.0", "https://standardebooks.org/ebooks/geoffrey-chaucer/the-canterbury-tales", 504),
    )
}
