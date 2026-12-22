package com.nabracoach.app.data

import com.nabracoach.app.model.InterviewQuestion
import com.nabracoach.app.model.TranslationResult

object NabraData {

    data class PhrasePattern(
        val keywords: List<String>,
        val result: TranslationResult
    )

    val quickSuggestions = listOf(
        "عاوز أطور نفسي",
        "سبت شغلي القديم عشان مفيش نمو",
        "بعرف أشتغل تحت ضغط",
        "أنا سريع التعلم",
        "إيه توقعات المرتب؟",
        "مش فاكر بالظبط بس هقولك الفكرة",
        "بحب أشتغل مع تيم",
        "إيه نقطة ضعفك؟"
    )

    val phrasePatterns: List<PhrasePattern> = listOf(
        PhrasePattern(
            keywords = listOf("طور", "تطوير", "أطور", "اتعلم", "أتعلم", "نمو", "grow", "develop", "learn more"),
            result = TranslationResult(
                sourceText = "عاوز أطور نفسي وأتعلم حاجات جديدة",
                detectedIntent = "إنك عاوز تتعلم وتكبر",
                naturalEnglish = "I want to learn new things and get better at my job.",
                interviewPro = "I'm looking for a job where I can learn new skills and grow with the team.",
                shortDirect = "I want to keep learning and growing.",
                literalTrap = "I want to develop myself.",
                whyNotLiteral = "الأجانب مبيقولوش 'develop myself' في الكلام العادي. قول ببساطة 'learn new skills' أو 'get better' — سهلة وطبيعية جدًا.",
                powerWords = listOf("learn new skills", "get better", "grow with the team"),
                category = "الدوافع"
            )
        ),
        PhrasePattern(
            keywords = listOf("سبت", "تركت", "مشيت", "شغلي القديم", "الشركة القديمة", "leave my job", "left my job", "quit"),
            result = TranslationResult(
                sourceText = "سبت شغلي القديم عشان مفيش تطور",
                detectedIntent = "سبب ترك الشغل القديم",
                naturalEnglish = "I left my last job because I wanted a new chance to grow.",
                interviewPro = "I learned a lot in my last job, and now I'm ready for a new step where I can grow more.",
                shortDirect = "I'm ready for my next step.",
                literalTrap = "I left my old work because it was bad.",
                whyNotLiteral = "بلاش تقول 'old work' أو 'bad'. قول 'last job' وخلي كلامك إيجابي وسهل: 'I learned a lot, and now I'm ready for a new step.'",
                powerWords = listOf("last job", "new step", "grow more"),
                category = "الدوافع"
            )
        ),
        PhrasePattern(
            keywords = listOf("ضغط", "تحت ضغط", "زحمة", "مواعيد", "deadline", "pressure", "stress"),
            result = TranslationResult(
                sourceText = "بعرف أشتغل تحت ضغط",
                detectedIntent = "التعامل مع ضغط الشغل",
                naturalEnglish = "I stay calm when work gets busy.",
                interviewPro = "I handle busy days well. I focus on the most important tasks first and finish on time.",
                shortDirect = "I stay calm and get the work done.",
                literalTrap = "I know how to work under pressure.",
                whyNotLiteral = "'I know how to' طويلة ومش طبيعية. قول ببساطة 'I stay calm' و'finish on time' — كلمات سهلة وكل الناس بتفهمها.",
                powerWords = listOf("stay calm", "most important tasks", "finish on time"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("سريع التعلم", "بتعلم بسرعة", "بسرعة", "fast learner", "quick learner"),
            result = TranslationResult(
                sourceText = "أنا سريع التعلم",
                detectedIntent = "سرعة التعلم والتأقلم",
                naturalEnglish = "I pick up new things quickly.",
                interviewPro = "I learn new things fast, so I can start helping the team right away.",
                shortDirect = "I learn fast and adapt easily.",
                literalTrap = "I am a fast learner.",
                whyNotLiteral = "جملة 'fast learner' محفوظة ومكررة. لما تقول 'I pick up new things quickly' أو 'start helping right away' بتبان أسهل وأصدق بكتير.",
                powerWords = listOf("pick up quickly", "right away", "learn fast"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("مرتب", "راتب", "فلوس", "توقعات", "salary", "pay", "compensation", "expectation"),
            result = TranslationResult(
                sourceText = "إيه توقعات المرتب؟",
                detectedIntent = "الكلام عن المرتب",
                naturalEnglish = "I'm open to a fair salary for this job.",
                interviewPro = "I'm flexible and looking for a fair salary for my experience. What budget do you have for this role?",
                shortDirect = "I'm looking for a fair salary.",
                literalTrap = "How much money will you give me?",
                whyNotLiteral = "متستخدمش كلمة 'money'. قول 'fair salary' واسألهم ببساطة 'What budget do you have?'.",
                powerWords = listOf("fair salary", "I'm flexible", "budget"),
                category = "الراتب"
            )
        ),
        PhrasePattern(
            keywords = listOf("مش فاكر", "نسيت", "هقولك الفكرة", "don't remember", "forgot", "not sure"),
            result = TranslationResult(
                sourceText = "مش فاكر التفاصيل بالظبط بس هقولك الفكرة",
                detectedIntent = "إنك مش فاكر التفصيل الدقيق",
                naturalEnglish = "I don't remember every detail, but here is the main idea.",
                interviewPro = "I don't have the exact number right now, but I can share the main idea and send you the details later.",
                shortDirect = "Here is the main idea.",
                literalTrap = "Sorry I forgot, I will try to say it.",
                whyNotLiteral = "مفيش داعي تعتذر كتير. قول بهدوء 'here is the main idea' أو 'I can send you the details later'.",
                powerWords = listOf("main idea", "right now", "later"),
                category = "التواصل"
            )
        ),
        PhrasePattern(
            keywords = listOf("فريق", "تيم", "جماعي", "مع زمايلي", "team", "teamwork", "colleagues"),
            result = TranslationResult(
                sourceText = "بحب أشتغل في تيم وبساعد زمايلي",
                detectedIntent = "العمل الجماعي",
                naturalEnglish = "I like working with a team and helping others.",
                interviewPro = "I work well with others. I always share updates and help my team when they need it.",
                shortDirect = "I'm a helpful team player.",
                literalTrap = "I love work in group and help my friends.",
                whyNotLiteral = "في الشغل قول 'team' أو 'others' مش 'friends'. وكلمة 'share updates' سهلة وبتبين إنك منظم.",
                powerWords = listOf("work well with others", "share updates", "team player"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("نقطة ضعف", "عيبي", "بقلق", "مثالي", "weakness", "mistake", "problem"),
            result = TranslationResult(
                sourceText = "نقطة ضعفي إني بركز زيادة في التفاصيل",
                detectedIntent = "الرد على سؤال نقطة الضعف",
                naturalEnglish = "Sometimes I spend too much time on small details.",
                interviewPro = "Sometimes I focus too much on small details. Now I make a list and do the most important things first.",
                shortDirect = "I used to overthink small details, now I plan better.",
                literalTrap = "My weakness is I am a perfectionist.",
                whyNotLiteral = "كلمة 'perfectionist' مكررة جدًا والـ HR بيسمعها كل يوم. قول عادة بسيطة وقول بتصلحها إزاي.",
                powerWords = listOf("small details", "make a list", "plan better"),
                category = "نقاط الضعف"
            )
        ),
        PhrasePattern(
            keywords = listOf("مستقبل", "خمس سنين", "5 سنين", "بعدين", "five years", "5 years", "future"),
            result = TranslationResult(
                sourceText = "شايف نفسي فين بعد 5 سنين",
                detectedIntent = "خطتك للمستقبل",
                naturalEnglish = "I want to grow in my job and take on more responsibility.",
                interviewPro = "In five years, I'd like to be really good at what I do, take on bigger tasks, and help new people on the team.",
                shortDirect = "Growing with the company and doing bigger work.",
                literalTrap = "After five years I want to be manager in your place.",
                whyNotLiteral = "بلاش تقول 'in your place'. قول ببساطة إنك عاوز تبقى شاطر في شغلك وتساعد الفريق.",
                powerWords = listOf("take on more", "bigger tasks", "help new people"),
                category = "الرؤية"
            )
        ),
        PhrasePattern(
            keywords = listOf("عرفني", "عن نفسي", "خبرتي", "introduce", "tell me about", "background"),
            result = TranslationResult(
                sourceText = "أنا عندي خبرة وبحب شغلي وحابب أنضم ليكم",
                detectedIntent = "التعريف بنفسك",
                naturalEnglish = "I have good experience in my field, and I'm excited to join your team.",
                interviewPro = "I've been working in my field for a few years. I enjoy solving problems and doing clean work, and I'd love to bring that to your team.",
                shortDirect = "I'm experienced, reliable, and excited about this job.",
                literalTrap = "My name is... I graduated from... I love this work.",
                whyNotLiteral = "ابدأ بالخبرة اللي تفيد الشركة على طول مش بسرد حياتك من المدرسة.",
                powerWords = listOf("good experience", "clean work", "join your team"),
                category = "الافتتاحية"
            )
        ),
        PhrasePattern(
            keywords = listOf("مشكلة", "خلاف", "اتفقناش", "disagreement", "conflict", "argument"),
            result = TranslationResult(
                sourceText = "حصل خلاف في الشغل بس حليناه بالهدوء",
                detectedIntent = "حل خلاف مع زميل",
                naturalEnglish = "We had different ideas, so we talked calmly and agreed on a solution.",
                interviewPro = "We didn't agree at first, so I listened to their idea, we talked about what is best for the work, and we found a good solution.",
                shortDirect = "We listened, stayed calm, and solved it together.",
                literalTrap = "We made a fight in work but I solved it.",
                whyNotLiteral = "ابعد تمامًا عن كلمة 'fight'. قول 'we had different ideas' — سهلة ومهذبة جدًا.",
                powerWords = listOf("different ideas", "talked calmly", "good solution"),
                category = "المواقف"
            )
        ),
        PhrasePattern(
            keywords = listOf("سؤال", "استفسار", "اسألهم", "questions for us", "ask you"),
            result = TranslationResult(
                sourceText = "إيه اللي بيخلي الشخص ينجح في الوظيفة دي؟",
                detectedIntent = "سؤال تسأله في آخر الانترفيو",
                naturalEnglish = "What makes someone successful in this job?",
                interviewPro = "If I join your team, what should I focus on in the first few months to do a great job?",
                shortDirect = "What does a good start look like here?",
                literalTrap = "What I must do to be good employee?",
                whyNotLiteral = "جملة 'do a great job' و'first few months' أسهل وأشيك بكتير من كلام رسمي صعب.",
                powerWords = listOf("focus on", "first few months", "do a great job"),
                category = "الختام"
            )
        )
    )

    val interviewQuestions: List<InterviewQuestion> = listOf(
        InterviewQuestion(
            id = "q1",
            category = "Intro",
            categoryAr = "الافتتاحية",
            questionEn = "Tell me about yourself.",
            questionAr = "كلمني عن نفسك",
            hintAr = "احكي في 3 جمل سهلة: شغلك الحالي ← عملت إيه مهم ← ليه عاوز الوظيفة دي.",
            keyPoints = listOf("شغلك الحالي", "خبرتك", "ليه هنا"),
            naturalAnswer = "I've been working in my field for the last few years. I like staying organized and helping people get things done. Now I'm looking for a new job where I can keep learning.",
            proAnswer = "I have hands-on experience in my field, and I care about doing my work well and on time. In my last job, I helped my team stay on track every day. I'm really excited to bring that same energy to your team.",
            shortAnswer = "I'm a reliable worker who loves learning and getting things done.",
            trapAr = "مترجعش تحكي قصة حياتك من أيام المدرسة — ابدأ من شغلك وملخص خبرتك."
        ),
        InterviewQuestion(
            id = "q2",
            category = "Motivation",
            categoryAr = "الدوافع",
            questionEn = "Why do you want to work here?",
            questionAr = "ليه عاوز تشتغل معانا؟",
            hintAr = "قول حاجة عاجباك في الشركة + إنك تقدر تفيدهم.",
            keyPoints = listOf("حاجة حلوة في الشركة", "ليه مناسبة لك", "إزاي هتساعد"),
            naturalAnswer = "I like what your company does and how you treat customers. It seems like a great place to work and learn.",
            proAnswer = "I really like your company's reputation and the way your team works. I feel my skills fit well here, and I'd be happy to help the team grow.",
            shortAnswer = "It's a great place to do good work and grow.",
            trapAr = "بلاش تقول 'because I need a job' بس."
        ),
        InterviewQuestion(
            id = "q3",
            category = "Strength",
            categoryAr = "نقاط القوة",
            questionEn = "What is your biggest strength?",
            questionAr = "إيه أقوى ميزة عندك؟",
            hintAr = "اختار ميزة واحدة واضحة واحكي مثال قصير عليها.",
            keyPoints = listOf("ميزة واحدة", "مثال صغير", "نتيجة"),
            naturalAnswer = "I stay calm when things get busy. People know they can count on me to finish the work.",
            proAnswer = "My biggest strength is solving problems calmly. When plans change, I break the work into small steps and make sure we still finish on time.",
            shortAnswer = "I stay calm and finish my work on time.",
            trapAr = "قول مثال بسيط بدل كلام عام زي 'I am very good'."
        ),
        InterviewQuestion(
            id = "q4",
            category = "Weakness",
            categoryAr = "نقاط الضعف",
            questionEn = "What is your biggest weakness?",
            questionAr = "إيه أكبر نقطة ضعف عندك؟",
            hintAr = "احكي عادة بسيطة وقول إزاي بتحاول تحسّنها دلوقتي.",
            keyPoints = listOf("عادة بسيطة", "إزاي بتصلحها", "تحسن"),
            naturalAnswer = "Sometimes I say yes to too many tasks at once. I'm learning to check my list first.",
            proAnswer = "Sometimes I spend too much time on small details. Now I make a clear list every morning and do the most important things first.",
            shortAnswer = "I used to take on too much, so now I plan my day better.",
            trapAr = "بلاش جملة 'I am a perfectionist' لأنها بقت محفوظة."
        ),
        InterviewQuestion(
            id = "q5",
            category = "Behavioral",
            categoryAr = "المواقف (STAR)",
            questionEn = "Tell me about a time you faced a problem at work.",
            questionAr = "احكيلي عن موقف أو مشكلة واجهتك وحليتها إزاي؟",
            hintAr = "احكيها ببساطة: كان فيه مشكلة إيه ← إنت عملت إيه ← حصل إيه في الآخر.",
            keyPoints = listOf("S: الموقف", "T: المطلوب", "A: عملت إيه", "R: النتيجة"),
            naturalAnswer = "We had a lot of work and a short deadline. I made a simple plan with the team, we divided the tasks, and we finished on time.",
            proAnswer = "We had an urgent task with very little time left. I listed what had to be done first, talked clearly with everyone on the team, and helped finish the work on time without mistakes.",
            shortAnswer = "I made a clear plan, worked with the team, and finished on time.",
            trapAr = "قول إنت عملت إيه بنفسك (I did) مش بس (We did)."
        ),
        InterviewQuestion(
            id = "q6",
            category = "Behavioral",
            categoryAr = "المواقف (STAR)",
            questionEn = "How do you handle a disagreement with a coworker?",
            questionAr = "بتتصرف إزاي لو اختلفت مع زميل في الشغل؟",
            hintAr = "بيّن إنك هادي وبتسمع وبتدور على حل يمشي الشغل.",
            keyPoints = listOf("اسمع بهدوء", "ركز على الشغل", "حل مشترك"),
            naturalAnswer = "I listen to their side first, then we talk calmly and pick the best idea for the work.",
            proAnswer = "When we don't agree, I stay calm and listen to understand their point. Then we talk about what's best for the team and agree on a simple solution.",
            shortAnswer = "I listen first and focus on a calm solution.",
            trapAr = "متلومش زميلك ولا تبين إنك بتتعصب."
        ),
        InterviewQuestion(
            id = "q7",
            category = "Motivation",
            categoryAr = "الدوافع",
            questionEn = "Why are you leaving your current job?",
            questionAr = "ليه عاوز تسيب شغلك الحالي؟",
            hintAr = "خلي كلامك إيجابي — اشكر شغلك القديم وقول إنك جاهز لخطوة جديدة.",
            keyPoints = listOf("تقدير للقديم", "رغبة في التعلم", "خطوة جديدة"),
            naturalAnswer = "I learned a lot in my current job, and now I'm ready for a new challenge.",
            proAnswer = "I'm thankful for what I learned in my current job. Now I'm looking for a new place where I can learn more and take on bigger tasks.",
            shortAnswer = "I'm ready for my next step and more growth.",
            trapAr = "متشتكيش من المدير أو المرتب القديم."
        ),
        InterviewQuestion(
            id = "q8",
            category = "Salary",
            categoryAr = "الراتب والختام",
            questionEn = "What are your salary expectations?",
            questionAr = "إيه توقعاتك للمرتب؟",
            hintAr = "خلي ردك مرن واسألهم عن الميزانية بتاعتهم.",
            keyPoints = listOf("مرونة", "مرتب عادل", "اسأل عن الميزانية"),
            naturalAnswer = "I'm flexible and looking for a fair salary for this job. What range do you have in mind?",
            proAnswer = "I'm open to a fair salary that matches my experience and the job. Could you share the budget for this role?",
            shortAnswer = "I'm flexible for a fair salary.",
            trapAr = "متقولش رقم قليل جدًا لمجرد الخوف من الرفض."
        ),
        InterviewQuestion(
            id = "q9",
            category = "Closing",
            categoryAr = "الختام",
            questionEn = "Do you have any questions for us?",
            questionAr = "عندك أي أسئلة لينا؟",
            hintAr = "اسأل سؤال بسيط يبين إنك مهتم تنجح في الشغل.",
            keyPoints = listOf("بداية موفقة", "أسلوب الفريق", "الخطوة الجاية"),
            naturalAnswer = "Yes! What should I focus on in the first few months to do well here?",
            proAnswer = "Yes, I have one question: what makes someone really successful on your team during the first few months?",
            shortAnswer = "What does a good start look like in this role?",
            trapAr = "متقولش لأ شكرًا — اسأل سؤال واحد على الأقل."
        )
    )

    val powerVerbUpgrades: List<Pair<String, String>> = listOf(
        "i did" to "الأسهل والأشيك: I finished / I handled",
        "i made" to "الأسهل والأشيك: I built / I set up",
        "very good" to "بدلها قول: great / strong",
        "very bad" to "بدلها قول: hard / not easy",
        "a lot of" to "بدلها قول: many / plenty of",
        "fix" to "بدلها قول: solve",
        "sorry" to "خفف الاعتذار وقول: Let me explain",
        "maybe" to "الأقوى قول: I think / I believe"
    )
}
