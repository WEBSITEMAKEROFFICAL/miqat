package com.example.data.local

object SeedQuizQuestions {
    val all: List<QuizQuestionEntity> = listOf(
        // Fajr-specific
        QuizQuestionEntity(
            category = "fajr",
            questionText = "كم عدد ركعات فريضة صلاة الفجر؟",
            optionA = "ركعة واحدة",
            optionB = "ركعتان",
            optionC = "ثلاث ركعات",
            optionD = "أربع ركعات",
            correctIndex = 1,
            explanation = "فريضة الفجر ركعتان جهريتان، وقبلها سُنة مؤكدة من ركعتين."
        ),
        QuizQuestionEntity(
            category = "fajr",
            questionText = "ماذا قال النبي ﷺ عن ركعتي سُنة الفجر؟",
            optionA = "خير من الدنيا وما فيها",
            optionB = "تعدل حجة وعمرة",
            optionC = "نور للمؤمن يوم القيامة",
            optionD = "باب من أبواب الصدقة",
            correctIndex = 0,
            explanation = "قال ﷺ: ركعتا الفجر خير من الدنيا وما فيها (رواه مسلم)."
        ),
        QuizQuestionEntity(
            category = "fajr",
            questionText = "هل يُجهر بالقراءة في صلاة الفجر؟",
            optionA = "لا، تُقرأ سرّاً",
            optionB = "نعم، في الركعة الأولى فقط",
            optionC = "نعم، في الركعتين كلتيهما",
            optionD = "للإمام فقط يوم الجمعة",
            correctIndex = 2,
            explanation = "يُجهر بالقراءة في ركعتي صلاة الفجر كلتيهما."
        ),
        QuizQuestionEntity(
            category = "fajr",
            questionText = "ما الذي يُضاف في أذان الفجر؟",
            optionA = "حيّ على الفلاح مرتين",
            optionB = "الصلاة خير من النوم مرتين",
            optionC = "لا حول ولا قوة إلا بالله",
            optionD = "قد قامت الصلاة",
            correctIndex = 1,
            explanation = "في أذان الفجر يُقال: الصلاة خير من النوم مرتين بعد حيّ على الفلاح."
        ),

        // Dhuhr-specific
        QuizQuestionEntity(
            category = "dhuhr",
            questionText = "كم عدد ركعات فريضة صلاة الظهر؟",
            optionA = "ركعتان",
            optionB = "ثلاث ركعات",
            optionC = "أربع ركعات",
            optionD = "خمس ركعات",
            correctIndex = 2,
            explanation = "فريضة الظهر أربع ركعات سرّية في الحضر."
        ),
        QuizQuestionEntity(
            category = "dhuhr",
            questionText = "كيف تكون القراءة في صلاة الظهر؟",
            optionA = "جهرية في جميع الركعات",
            optionB = "سرّية في جميع الركعات",
            optionC = "جهرية في الأوليين وسرية في الأخريين",
            optionD = "سرّية في الأولى فقط",
            correctIndex = 1,
            explanation = "صلاة الظهر صلاة نهارية، لذا تكون القراءة فيها سرّية في كل ركعاتها."
        ),
        QuizQuestionEntity(
            category = "dhuhr",
            questionText = "كم عدد ركعات السنن الرواتب القبلية لصلاة الظهر؟",
            optionA = "ركعتان فقط",
            optionB = "أربع ركعات",
            optionC = "ثلاث ركعات",
            optionD = "لا توجد سنة قبلية",
            correctIndex = 1,
            explanation = "السنن الرواتب لصلاة الظهر أربع ركعات قبلها وركعتان بعدها."
        ),
        QuizQuestionEntity(
            category = "dhuhr",
            questionText = "متى يدخل وقت صلاة الظهر؟",
            optionA = "عند طلوع الشمس",
            optionB = "عند زوال الشمس عن كبد السماء",
            optionC = "عند منتصف الليل",
            optionD = "قبل الغروب بساعة",
            correctIndex = 1,
            explanation = "يدخل وقت الظهر بزوال الشمس أي ميلها عن وسط السماء نحو الغرب."
        ),

        // Asr-specific
        QuizQuestionEntity(
            category = "asr",
            questionText = "ما هي الصلاة التي أجمع كثير من العلماء أنها «الصلاة الوسطى»؟",
            optionA = "الفجر",
            optionB = "الظهر",
            optionC = "العصر",
            optionD = "المغرب",
            correctIndex = 2,
            explanation = "دلت الأحاديث الصحيحة على أن الصلاة الوسطى هي صلاة العصر."
        ),
        QuizQuestionEntity(
            category = "asr",
            questionText = "كم عدد ركعات صلاة العصر وكيف تُقرأ؟",
            optionA = "ثلاث ركعات جهرية",
            optionB = "أربع ركعات سرّية",
            optionC = "ركعتان جهرية",
            optionD = "أربع ركعات جهرية",
            correctIndex = 1,
            explanation = "صلاة العصر أربع ركعات سرّية."
        ),
        QuizQuestionEntity(
            category = "asr",
            questionText = "قال ﷺ: «من صلى البردين دخل الجنة». ما هما البردان؟",
            optionA = "الظهر والعصر",
            optionB = "المغرب والعشاء",
            optionC = "الفجر والعصر",
            optionD = "الفجر والعشاء",
            correctIndex = 2,
            explanation = "البردان هما الفجر والعصر، لوقوعهما في أبرد وقتَي النهار."
        ),

        // Maghrib-specific
        QuizQuestionEntity(
            category = "maghrib",
            questionText = "كم عدد ركعات فريضة صلاة المغرب؟",
            optionA = "ركعتان",
            optionB = "ثلاث ركعات",
            optionC = "أربع ركعات",
            optionD = "خمس ركعات",
            correctIndex = 1,
            explanation = "فريضة المغرب ثلاث ركعات، يجهر في الأوليين ويسرّ في الثالثة."
        ),
        QuizQuestionEntity(
            category = "maghrib",
            questionText = "في أي ركعات صلاة المغرب يُسرّ بالقراءة؟",
            optionA = "في الركعة الأولى",
            optionB = "في الركعتين الأوليين",
            optionC = "في الركعة الثالثة",
            optionD = "في جميع الركعات",
            correctIndex = 2,
            explanation = "في صلاة المغرب يُجهر بالركعة الأولى والثانية، ويُسرّ في الثالثة."
        ),
        QuizQuestionEntity(
            category = "maghrib",
            questionText = "متى يدخل وقت صلاة المغرب؟",
            optionA = "عند غروب قرص الشمس بالكامل",
            optionB = "بعد الغروب بنصف ساعة",
            optionC = "عند اصفرار الشمس",
            optionD = "عند ظهور القمر",
            correctIndex = 0,
            explanation = "يدخل وقت المغرب بمجرد غروب قرص الشمس كاملاً."
        ),

        // Isha-specific
        QuizQuestionEntity(
            category = "isha",
            questionText = "كم عدد ركعات فريضة صلاة العشاء؟",
            optionA = "ثلاث ركعات",
            optionB = "أربع ركعات",
            optionC = "ركعتان",
            optionD = "خمس ركعات",
            correctIndex = 1,
            explanation = "فريضة العشاء أربع ركعات، يُجهر في الأوليين ويُسرّ في الأخريين."
        ),
        QuizQuestionEntity(
            category = "isha",
            questionText = "ما فضل صلاة العشاء والفجر في جماعة؟",
            optionA = "كقيام نصف الليل والليل كله",
            optionB = "تعديل صيام يوم",
            optionC = "أجر صدقة",
            optionD = "ثلاث حسنات",
            correctIndex = 0,
            explanation = "قال ﷺ: من صلى العشاء في جماعة فكأنما قام نصف الليل، ومن صلى الصبح في جماعة فكأنما صلى الليل كله."
        ),
        QuizQuestionEntity(
            category = "isha",
            questionText = "ما هي السنة المؤكدة التي يُستحب ختم صلاة الليل بها بعد العشاء؟",
            optionA = "صلاة الضحى",
            optionB = "صلاة الوتر",
            optionC = "صلاة الاستسقاء",
            optionD = "تحية المسجد",
            correctIndex = 1,
            explanation = "الوتر سنة مؤكدة وأقله ركعة واحدة، يُصلى بعد صلاة العشاء وحتى طلوع الفجر."
        ),

        // General Prayer Pillars & Obligations
        QuizQuestionEntity(
            category = "general",
            questionText = "ما هو أول ما يُحاسب عليه العبد يوم القيامة من عمله؟",
            optionA = "الصيام",
            optionB = "الزكاة",
            optionC = "الصلاة",
            optionD = "الحج",
            correctIndex = 2,
            explanation = "أول ما يُحاسب عليه العبد يوم القيامة هو الصلاة، فإن صلحت صلح سائر عمله."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ما هي السورة التي لا تصح الركعة إلا بقراءتها؟",
            optionA = "سورة الإخلاص",
            optionB = "سورة الفاتحة",
            optionC = "سورة الكوثر",
            optionD = "سورة العصر",
            correctIndex = 1,
            explanation = "قال ﷺ: لا صلاة لمن لم يقرأ بفاتحة الكتاب."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ما الركن الذي تُفتتح به الصلاة وتُحرّم به؟",
            optionA = "التشهد الأول",
            optionB = "تكبيرة الإحرام",
            optionC = "الاستفتاح",
            optionD = "رفع اليدين",
            correctIndex = 1,
            explanation = "تكبيرة الإحرام (الله أكبر) ركن لا تنعقد الصلاة إلا به."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ماذا نقول في الركوع؟",
            optionA = "سبحان ربي الأعلى",
            optionB = "سبحان ربي العظيم",
            optionC = "رب اغفر لي",
            optionD = "سمع الله لمن حمده",
            correctIndex = 1,
            explanation = "في الركوع يُقال: سبحان ربي العظيم، وفي السجود: سبحان ربي الأعلى."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ماذا نقول في السجود؟",
            optionA = "سبحان ربي العظيم",
            optionB = "ربنا ولك الحمد",
            optionC = "سبحان ربي الأعلى",
            optionD = "أعوذ بالله من الشيطان الرجيم",
            correctIndex = 2,
            explanation = "في السجود يُقال: سبحان ربي الأعلى، وهو أقرب ما يكون العبد من ربه."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "كم عدد ركعات الصلوات الخمس المفروضة في اليوم والليلة؟",
            optionA = "15 ركعة",
            optionB = "17 ركعة",
            optionC = "19 ركعة",
            optionD = "12 ركعة",
            correctIndex = 1,
            explanation = "مجموع الفرائض اليومية 17 ركعة: الفجر 2 + الظهر 4 + العصر 4 + المغرب 3 + العشاء 4."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "كم عدد ركعات السنن الرواتب اليومية التي من حافظ عليها بُني له بيت في الجنة؟",
            optionA = "8 ركعات",
            optionB = "10 ركعات",
            optionC = "12 ركعة",
            optionD = "6 ركعات",
            correctIndex = 2,
            explanation = "هي 12 ركعة: 4 قبل الظهر و2 بعدها، و2 بعد المغرب، و2 بعد العشاء، و2 قبل الفجر."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ما هو الدعاء بين السجدتين؟",
            optionA = "اللهم بارك على محمد",
            optionB = "رب اغفر لي وارحمني",
            optionC = "سبحان الله وبحمده",
            optionD = "أشهد أن لا إله إلا الله",
            correctIndex = 1,
            explanation = "يُستحب بين السجدتين قول: رب اغفر لي، رب اغفر لي."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "متى يكون العبد أقرب ما يكون من ربه كما أخبر النبي ﷺ؟",
            optionA = "في القيام",
            optionB = "في الركوع",
            optionC = "وهو ساجد",
            optionD = "عند التسليم",
            correctIndex = 2,
            explanation = "قال ﷺ: أقرب ما يكون العبد من ربه وهو ساجد، فأكثروا الدعاء."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ما هو ركن «الاطمئنان» في الصلاة؟",
            optionA = "رفع الصوت بالتكبير",
            optionB = "السكون في كل ركن حتى يعود كل عضو لموضعه",
            optionC = "إطالة السورة بعد الفاتحة",
            optionD = "الدعاء قبل التسليم",
            correctIndex = 1,
            explanation = "الطمأنينة ركن من أركان الصلاة وتعني عدم الاستعجال واستقرار الأعضاء."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "أي جهة يتجه إليها المسلم في صلاته؟",
            optionA = "الشمال دائماً",
            optionB = "الشرق دائماً",
            optionC = "القبلة (الكعبة المشرفة)",
            optionD = "حيثما شاء",
            correctIndex = 2,
            explanation = "استقبال القبلة شرط من شروط صحة الصلاة مع القدرة."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "ما هي الصلاة التي يُختتم بها كل ركن للخروج من الصلاة؟",
            optionA = "التكبير",
            optionB = "التسليم",
            optionC = "الاستغفار",
            optionD = "التأمين",
            correctIndex = 1,
            explanation = "قال ﷺ: تحريمها التكبير وتحليلها التسليم."
        ),
        QuizQuestionEntity(
            category = "general",
            questionText = "في أي ليلة فُرضت الصلوات الخمس؟",
            optionA = "ليلة القدر",
            optionB = "ليلة الإسراء والمعراج",
            optionC = "يوم بدر",
            optionD = "يوم فتح مكة",
            correctIndex = 1,
            explanation = "فُرضت الصلوات الخمس في السماء ليلة الإسراء والمعراج لبيان عظيم مكانتها."
        ),

        // Wudu & Purification
        QuizQuestionEntity(
            category = "wudu",
            questionText = "كم مرة يُغسل الوجه في الوضوء الكامل المسنون؟",
            optionA = "مرة واحدة فرضاً، وثلاث مرات سُنة",
            optionB = "خمس مرات",
            optionC = "أربع مرات",
            optionD = "لا يُغسل الوجه",
            correctIndex = 0,
            explanation = "الواجب مرة واحدة تعمّ العضو، والسنة ثلاث مرات من غير إسراف في الماء."
        ),
        QuizQuestionEntity(
            category = "wudu",
            questionText = "أي من التالي من فروض الوضوء؟",
            optionA = "السواك",
            optionB = "مسح الرأس",
            optionC = "الدعاء بعد الوضوء",
            optionD = "البدء باليمين",
            correctIndex = 1,
            explanation = "فروض الوضوء أربعة في الآية: غسل الوجه، واليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين (ومع الترتيب والموالاة)."
        ),
        QuizQuestionEntity(
            category = "wudu",
            questionText = "ما الذي يُقال بعد الفراغ من الوضوء؟",
            optionA = "أشهد أن لا إله إلا الله وحده لا شريك له وأشهد أن محمداً عبده ورسوله",
            optionB = "سبحان الله ثلاثاً وثلاثين",
            optionC = "دعاء السفر",
            optionD = "اللهم إني نويت الصيام",
            correctIndex = 0,
            explanation = "من قالها بعد وضوئه فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء."
        ),
        QuizQuestionEntity(
            category = "wudu",
            questionText = "هل تصح الصلاة بدون طهارة (وضوء) مع القدرة عليها؟",
            optionA = "نعم إذا كان الوقت ضيقاً",
            optionB = "لا، الطهارة شرط لصحة الصلاة",
            optionC = "تصح في صلاة السنة فقط",
            optionD = "تصح إذا كانت في البيت",
            correctIndex = 1,
            explanation = "قال ﷺ: لا يقبل الله صلاة بغير طهور."
        ),
        QuizQuestionEntity(
            category = "wudu",
            questionText = "ماذا يفعل المسلم للصلاة إذا لم يجد الماء أو عجز عن استعماله لمرض؟",
            optionA = "يترك الصلاة",
            optionB = "يتيمم بالصعيد الطاهر",
            optionC = "يؤجل الصلاة ليوم آخر",
            optionD = "يصلي بلا طهارة دون تيمم",
            correctIndex = 1,
            explanation = "التيمم بديل شرعي عن الوضوء عند فقد الماء أو العجز عن استعماله."
        ),

        // Adhkar & Quran
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "ما أول ما يُستحب قوله بعد السلام من الصلاة المفروضة؟",
            optionA = "أستغفر الله (ثلاث مرات)",
            optionB = "الحمد لله مئة مرة",
            optionC = "قراءة سورة الكهف",
            optionD = "صلاة ركعتين فوراً",
            correctIndex = 0,
            explanation = "كان النبي ﷺ إذا انصرف من صلاته استغفر ثلاثاً ثم قال: اللهم أنت السلام ومنك السلام."
        ),
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "ما الآية التي من قرأها دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت؟",
            optionA = "آية الدين",
            optionB = "آية الكرسي",
            optionC = "أول آية من سورة البقرة",
            optionD = "آخر آية من سورة النور",
            correctIndex = 1,
            explanation = "قراءة آية الكرسي بعد كل صلاة مكتوبة من أعظم الأذكار المأثورة."
        ),
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "ما هي «التسبيحة» و«التحميدة» و«التكبيرة» بعد الصلاة بالترتيب؟",
            optionA = "سبحان الله 33، الحمد لله 33، الله أكبر 34",
            optionB = "سبحان الله 10، الحمد لله 10، الله أكبر 10",
            optionC = "الله أكبر 33، الحمد لله 33، سبحان الله 33",
            optionD = "سبحان الله 50، الحمد لله 50",
            correctIndex = 0,
            explanation = "مجموعها مئة، أو 33 لكل منها وتُختم بـ لا إله إلا الله وحده لا شريك له."
        ),
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "كم عدد أركان الإسلام التي ذُكرت في حديث جبريل عليه السلام؟",
            optionA = "أربعة",
            optionB = "خمسة",
            optionC = "ستة",
            optionD = "سبعة",
            correctIndex = 1,
            explanation = "أركان الإسلام خمسة: الشهادتان، وإقام الصلاة، وإيتاء الزكاة، وصوم رمضان، وحج البيت."
        ),
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "ما هي السورة التي تعدل ثلث القرآن الكريم؟",
            optionA = "سورة الفلق",
            optionB = "سورة الناس",
            optionC = "سورة الإخلاص",
            optionD = "سورة الكافرون",
            correctIndex = 2,
            explanation = "قال النبي ﷺ إن «قل هو الله أحد» تعدل ثلث القرآن."
        ),
        QuizQuestionEntity(
            category = "adhkar",
            questionText = "ماذا يقول المسلم إذا سمع المؤذن يقول «حيّ على الصلاة»؟",
            optionA = "يعيدها كما هي",
            optionB = "لا حول ولا قوة إلا بالله",
            optionC = "الله أكبر",
            optionD = "الحمد لله",
            correctIndex = 1,
            explanation = "يُسنّ لسامع الأذان أن يردد مثل المؤذن إلا في الحيعَلتين فيقول: لا حول ولا قوة إلا بالله."
        )
    )
}
