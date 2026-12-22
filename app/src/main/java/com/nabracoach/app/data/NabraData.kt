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
        "مش فاكر بالظبط بس هقولك الفكرة"
    )

    val phrasePatterns: List<PhrasePattern> = listOf(
        PhrasePattern(
            keywords = listOf("طور", "تطوير", "أطور", "اتعلم", "أتعلم", "نمو", "grow", "develop", "learn more"),
            result = TranslationResult(
                sourceText = "عاوز أطور نفسي وأتعلم حاجات جديدة",
                detectedIntent = "الطموح والتطور المهني",
                naturalEnglish = "I want to keep growing and learn new skills.",
                interviewPro = "I'm looking for a role where I can continuously expand my skill set and take on bigger challenges.",
                shortDirect = "I'm eager to grow and level up my skills.",
                literalTrap = "I want to develop myself.",
                whyNotLiteral = "الترجمة الحرفية 'develop myself' مفهومة لكنها بتبان مترجمة من العربي ومش مستخدمة طبيعيًا في الانترفيو. الأجانب بيقولوا expand my skills أو grow professionally.",
                powerWords = listOf("expand my skill set", "take on challenges", "grow professionally"),
                category = "الدوافع"
            )
        ),
        PhrasePattern(
            keywords = listOf("سبت", "تركت", "مشيت", "شغلي القديم", "الشركة القديمة", "leave my job", "left my job", "quit"),
            result = TranslationResult(
                sourceText = "سبت شغلي القديم عشان مفيش تطور",
                detectedIntent = "سبب ترك العمل السابق",
                naturalEnglish = "I left my last job because there wasn't much room to grow.",
                interviewPro = "I appreciated my previous role, and now I'm ready for a new environment with clearer growth opportunities and greater impact.",
                shortDirect = "I'm ready for my next step and more growth.",
                literalTrap = "I left my old work because it was bad / no development.",
                whyNotLiteral = "في الانترفيو أبدًا متقولش 'bad' أو 'old work'. استخدم previous role وركز على اللي رايح له مش اللي بتهرب منه.",
                powerWords = listOf("previous role", "growth opportunities", "greater impact"),
                category = "الدوافع"
            )
        ),
        PhrasePattern(
            keywords = listOf("ضغط", "تحت ضغط", "زحمة", "مواعيد", "deadline", "pressure", "stress"),
            result = TranslationResult(
                sourceText = "بعرف أشتغل تحت ضغط",
                detectedIntent = "إدارة الضغط والوقت",
                naturalEnglish = "I handle pressure well and stay calm when things get busy.",
                interviewPro = "I thrive under tight deadlines by prioritizing critical tasks and keeping communication clear.",
                shortDirect = "I stay focused and deliver under pressure.",
                literalTrap = "I know how to work under pressure.",
                whyNotLiteral = "'I know how to' بتدي إحساس إنك تعرف نظريًا بس. قول 'I handle' أو 'I thrive under' عشان تبين ثقة وخبرة فعلية.",
                powerWords = listOf("thrive under tight deadlines", "prioritizing", "stay focused"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("سريع التعلم", "بتعلم بسرعة", "بسرعة", "fast learner", "quick learner"),
            result = TranslationResult(
                sourceText = "أنا سريع التعلم",
                detectedIntent = "سرعة التأقلم والتعلم",
                naturalEnglish = "I pick up new things pretty quickly.",
                interviewPro = "I adapt quickly to new tools and workflows, which helps me start contributing early.",
                shortDirect = "I ramp up fast and adapt easily.",
                literalTrap = "I am a fast learner.",
                whyNotLiteral = "جملة 'fast learner' مستهلكة جدًا ومبتثبتش حاجة. لما تقول 'I adapt quickly and start contributing early' بتبين النتيجة للشركة.",
                powerWords = listOf("pick up quickly", "adapt to workflows", "ramp up fast"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("مرتب", "راتب", "فلوس", "توقعات", "salary", "pay", "compensation", "expectation"),
            result = TranslationResult(
                sourceText = "مرتبي المتوقع كام / نتفق على المرتب",
                detectedIntent = "مفاوضة الراتب",
                naturalEnglish = "I'm open to discussing a fair salary for this role.",
                interviewPro = "I'm flexible and looking for a competitive package that reflects the role's scope and my experience. Do you have a budget range in mind?",
                shortDirect = "I'm looking for a fair, market-aligned range.",
                literalTrap = "How much money you will give me?",
                whyNotLiteral = "في الانترفيو استخدم كلمة 'package' أو 'compensation range' بدل 'money'. والسؤال العكسي عن الـ budget range بيحفظ لك موقفك التفاوضي.",
                powerWords = listOf("competitive package", "reflects my experience", "budget range"),
                category = "الراتب"
            )
        ),
        PhrasePattern(
            keywords = listOf("مش فاكر", "نسيت", "هقولك الفكرة", "don't remember", "forgot", "not sure"),
            result = TranslationResult(
                sourceText = "مش فاكر التفاصيل بالظبط بس هقولك الفكرة",
                detectedIntent = "شراء وقت بثقة بدون توتر",
                naturalEnglish = "I don't recall every detail off the top of my head, but here's the main idea.",
                interviewPro = "To give you the big picture accurately, here's how we approached it—and I'd be happy to follow up with exact figures.",
                shortDirect = "Here's the high-level takeaway.",
                literalTrap = "I don't remember well, sorry, I will say the idea.",
                whyNotLiteral = "الاعتذار الكتير بيضعف الثقة. استخدام 'off the top of my head' أو 'the big picture' بيبين إنك متمكن ولغتك طبيعية جدًا.",
                powerWords = listOf("off the top of my head", "big picture", "follow up"),
                category = "التواصل"
            )
        ),
        PhrasePattern(
            keywords = listOf("فريق", "تيم", "جماعي", "مع زمايلي", "team", "teamwork", "colleagues"),
            result = TranslationResult(
                sourceText = "بحب أشتغل في تيم وبساعد زمايلي",
                detectedIntent = "العمل الجماعي والتعاون",
                naturalEnglish = "I enjoy working with a team and supporting others.",
                interviewPro = "I collaborate effectively across teams, share context openly, and step in to unblock teammates whenever needed.",
                shortDirect = "I'm a collaborative, dependable team player.",
                literalTrap = "I love work in group and help my friends.",
                whyNotLiteral = "في الشغل اسمهم teammates أو colleagues مش friends. وكلمة 'unblock' و'collaborate' بتدي وزن احترافي جدًا.",
                powerWords = listOf("collaborate effectively", "share context", "unblock teammates"),
                category = "نقاط القوة"
            )
        ),
        PhrasePattern(
            keywords = listOf("نقطة ضعف", "عيبي", "بقلق", "مثالي", "weakness", "mistake", "problem"),
            result = TranslationResult(
                sourceText = "نقطة ضعفي إني بركز زيادة في التفاصيل",
                detectedIntent = "الاعتراف بضعف مع خطة تحسين",
                naturalEnglish = "Sometimes I spend too much time perfecting small details.",
                interviewPro = "Early in my career, I tended to over-focus on small details. Now I time-box tasks and align on priorities first so quality never slows delivery.",
                shortDirect = "I used to over-perfect, so now I prioritize better.",
                literalTrap = "My weakness is I am a perfectionist.",
                whyNotLiteral = "جملة 'I am a perfectionist' بقت كليشيه معروف للـ HR. الأحسن تحكي عادة حقيقية و**الطريقة** اللي بتعالجها بيها دلوقتي.",
                powerWords = listOf("time-box tasks", "align on priorities", "balance quality"),
                category = "نقاط الضعف"
            )
        ),
        PhrasePattern(
            keywords = listOf("مستقبل", "خمس سنين", "5 سنين", "بعدين", "five years", "5 years", "future"),
            result = TranslationResult(
                sourceText = "شايف نفسي فين بعد 5 سنين",
                detectedIntent = "الرؤية المهنية والاستقرار",
                naturalEnglish = "I see myself taking on more responsibility and growing with the company.",
                interviewPro = "In five years, I'd like to be recognized as a trusted leader in this domain—delivering measurable results and mentoring newer team members.",
                shortDirect = "Growing into a senior, high-impact role here.",
                literalTrap = "After five years I want to be manager in your place.",
                whyNotLiteral = "الأفضل تتكلم عن الأثر والتعلم ومساعدة الفريق (mentoring) بدل التركيز على المنصب فقط أو جملة 'in your place'.",
                powerWords = listOf("measurable results", "trusted leader", "mentoring"),
                category = "الرؤية"
            )
        ),
        PhrasePattern(
            keywords = listOf("عرفني", "عن نفسي", "خبرتي", "introduce", "tell me about", "background"),
            result = TranslationResult(
                sourceText = "أنا عندي خبرة وبحب شغلي وحابب أنضم ليكم",
                detectedIntent = "التعريف بالنفس في بداية الانترفيو",
                naturalEnglish = "I have solid experience in my field, and I'm really excited about this opportunity.",
                interviewPro = "I bring hands-on experience delivering reliable results in fast-moving environments, and I'm excited to contribute that focus to your team.",
                shortDirect = "I'm a results-driven professional excited to contribute here.",
                literalTrap = "My name is ... I graduated ... I love this work.",
                whyNotLiteral = "ابدأ بقيمتك وخبرتك (I bring hands-on experience...) مش بسيرتك الذاتية من المدرسة. استخدم معادلة: الحاضر → إنجاز → ليه الشركة دي.",
                powerWords = listOf("hands-on experience", "delivering results", "excited to contribute"),
                category = "الافتتاحية"
            )
        ),
        PhrasePattern(
            keywords = listOf("مشكلة", "خلاف", "اتفقناش", "disagreement", "conflict", "argument"),
            result = TranslationResult(
                sourceText = "حصل خلاف في الشغل بس حليناه بالهدوء",
                detectedIntent = "حل الخلافات المهنية",
                naturalEnglish = "We saw things differently, so we talked it through and found a middle ground.",
                interviewPro = "When a disagreement came up, I listened first to understand their goal, then we aligned on shared priorities to reach a practical solution.",
                shortDirect = "We listened, aligned on goals, and solved it calmly.",
                literalTrap = "We made a fight in work but after I solved it.",
                whyNotLiteral = "تجنب تمامًا كلمات سلبية زي fight أو argument. الكلمة الذهبية هنا هي 'aligned on shared priorities' و'middle ground'.",
                powerWords = listOf("talked it through", "aligned on priorities", "middle ground"),
                category = "المواقف"
            )
        ),
        PhrasePattern(
            keywords = listOf("سؤال", "استفسار", "اسألهم", "questions for us", "ask you"),
            result = TranslationResult(
                sourceText = "إيه اللي بيخلي الشخص ينجح في الوظيفة دي؟",
                detectedIntent = "سؤال ذكي في نهاية الانترفيو",
                naturalEnglish = "What does success look like in this role?",
                interviewPro = "If I join the team, what would make the first 90 days a clear success from your perspective?",
                shortDirect = "What defines success in the first 90 days?",
                literalTrap = "What I must do to be good employee?",
                whyNotLiteral = "سؤال أول 90 يوم (first 90 days) من أقوى الأسئلة اللي بتبين للـ HR إنك بتفكر بعقلية إنجاز مش مجرد موظف بينتظر أوامر.",
                powerWords = listOf("first 90 days", "clear success", "from your perspective"),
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
            questionAr = "كلمني عن نفسك (أول وأهم سؤال في أي انترفيو)",
            hintAr = "استخدم معادلة: شغلك الحالي ← أهم إنجاز ← ليه مقدم على الوظيفة دي (دقيقة واحدة بس).",
            keyPoints = listOf("حاضر (Present)", "خبرة أو إنجاز (Past)", "الهدف القادم (Future)"),
            naturalAnswer = "I've spent the last few years working in my field, where I enjoy solving real problems and helping teams stay organized. Lately, I've been looking for a new challenge where I can bring that energy and keep growing.",
            proAnswer = "I bring hands-on experience delivering consistent results in collaborative environments. In my most recent role, I focused on improving daily workflows and meeting tight goals without sacrificing quality. I'm now excited to apply those strengths to a broader role with your team.",
            shortAnswer = "I'm a reliable, results-focused professional ready to add value here.",
            trapAr = "مترجعش تحكي قصة حياتك من أيام الكلية — ركز على القيمة اللي هتضيفها للشركة."
        ),
        InterviewQuestion(
            id = "q2",
            category = "Motivation",
            categoryAr = "الدوافع",
            questionEn = "Why do you want to work here?",
            questionAr = "ليه عاوز تشتغل معانا؟",
            hintAr = "اربط بين حاجة بتميز الشركة وبين شغفك أو خبرتك الشخصية.",
            keyPoints = listOf("ميزة في الشركة", "ليه مناسبة لك", "إيه اللي هتضيفه"),
            naturalAnswer = "I really admire the work your team is doing and how you treat customers. It feels like a place where I can contribute right away and learn a lot.",
            proAnswer = "What stands out to me is your focus on practical impact and strong team culture. My background aligns well with that mindset, and I'd love the opportunity to contribute meaningfully from day one.",
            shortAnswer = "Your mission aligns with my strengths and where I want to grow.",
            trapAr = "متقولش 'because I need a job' أو 'because it's close to home' فقط."
        ),
        InterviewQuestion(
            id = "q3",
            category = "Strength",
            categoryAr = "نقاط القوة",
            questionEn = "What is your biggest strength?",
            questionAr = "إيه أقوى نقطة قوة عندك؟",
            hintAr = "اذكر مهارة واحدة قوية + موقف حقيقي يثبتها مش صفات عامة.",
            keyPoints = listOf("مهارة محددة", "موقف حقيقي", "النتيجة الإيجابية"),
            naturalAnswer = "I'd say staying calm and figuring things out when plans change. People usually count on me to keep things moving.",
            proAnswer = "My strongest asset is structured problem-solving under pressure. When priorities shift unexpectedly, I break the issue down, communicate clearly, and keep delivery on track.",
            shortAnswer = "I stay calm, prioritize fast, and turn messy tasks into clear results.",
            trapAr = "تجنب 'I work very hard' من غير مثال عملي."
        ),
        InterviewQuestion(
            id = "q4",
            category = "Weakness",
            categoryAr = "نقاط الضعف",
            questionEn = "What is your biggest weakness?",
            questionAr = "إيه أكبر نقطة ضعف عندك؟",
            hintAr = "اختار عادة شغل حقيقية (مش قاتلة للوظيفة) وركز 70% من كلامك على إزاي بتصلحها.",
            keyPoints = listOf("الوعي بالنفس", "الخطوات اللي خدتها", "التحسن الفعلي"),
            naturalAnswer = "Sometimes I say yes to too many things at once because I want to be helpful. I'm getting much better at checking my priorities first.",
            proAnswer = "Earlier in my career, I sometimes took on extra tasks before confirming capacity. Now I use clear priority lists and communicate realistic timelines early, which improved both my focus and reliability.",
            shortAnswer = "I used to overcommit, so now I manage priorities more realistically.",
            trapAr = "ابعد عن كليشيه 'I'm a perfectionist' أو 'I have no weaknesses'."
        ),
        InterviewQuestion(
            id = "q5",
            category = "Behavioral",
            categoryAr = "المواقف (STAR)",
            questionEn = "Tell me about a time you faced a difficult challenge at work.",
            questionAr = "احكيلي عن موقف صعب أو تحدي واجهته وحليته إزاي؟",
            hintAr = "جاوب بطريقة STAR: الموقف (Situation) ← مهمتك (Task) ← عملت إيه (Action) ← النتيجة (Result).",
            keyPoints = listOf("Situation: السياق", "Task: المطلوب", "Action: فعلك", "Result: النتيجة"),
            naturalAnswer = "We had a sudden deadline change and everyone was stressed. I helped split the work into small steps, checked in daily, and we finished on time.",
            proAnswer = "On a high-priority project, the scope shifted just days before launch (S/T). I reorganized the remaining tasks by impact, aligned stakeholders on must-haves, and kept daily updates concise (A). As a result, we delivered on schedule with zero critical issues (R).",
            shortAnswer = "I broke down a tough deadline, aligned the team, and delivered on time.",
            trapAr = "متتكلمش بس بـ 'we' — وضح إنت شخصيًا عملت إيه (I did...)."
        ),
        InterviewQuestion(
            id = "q6",
            category = "Behavioral",
            categoryAr = "المواقف (STAR)",
            questionEn = "Tell me about a disagreement with a coworker and how you handled it.",
            questionAr = "لو اختلفت مع زميل في الشغل، اتصرفت إزاي؟",
            hintAr = "بيّن إنك بتسمع باحترام وبتركز على مصلحة الشغل مش مين اللي صح.",
            keyPoints = listOf("استماع باحترام", "أهداف مشتركة", "حل عملي"),
            naturalAnswer = "A teammate and I wanted to solve a task differently. Instead of arguing, we talked through the pros and cons and chose what worked best for the deadline.",
            proAnswer = "A colleague and I had different views on an approach. I initiated a quick one-on-one to understand their concerns first, mapped both options against the team's goals, and we agreed on a hybrid solution that saved time and kept collaboration strong.",
            shortAnswer = "I listened first, aligned on shared goals, and found a practical compromise.",
            trapAr = "أبدًا متلومش زميلك أو تبين إنك كسبت الخناقة."
        ),
        InterviewQuestion(
            id = "q7",
            category = "Motivation",
            categoryAr = "الدوافع",
            questionEn = "Why are you leaving your current job?",
            questionAr = "ليه عاوز تسيب شغلك الحالي؟",
            hintAr = "خلي كلامك إيجابي وموجه للمستقبل — ممنوع ذم الشركة القديمة.",
            keyPoints = listOf("تقدير للتجربة السابقة", "الرغبة في النمو", "ربط بالفرصة الجديدة"),
            naturalAnswer = "I learned a lot where I am, and now I feel ready to take on new challenges and grow in a new environment.",
            proAnswer = "I'm genuinely grateful for the skills and relationships I built in my current role. At this stage, I'm looking for a new challenge that offers stronger growth opportunities and lets me make a broader impact.",
            shortAnswer = "I'm grateful for my current role and ready for my next growth step.",
            trapAr = "متشتكيش من المدير أو المرتب أو ضغط الشغل."
        ),
        InterviewQuestion(
            id = "q8",
            category = "Salary",
            categoryAr = "الراتب والختام",
            questionEn = "What are your salary expectations?",
            questionAr = "إيه توقعاتك للمرتب؟",
            hintAr = "ادي مرونة أو مدى سعري مدروس، واسألهم عن الـ budget range بتاع الوظيفة.",
            keyPoints = listOf("مرونة واحترافية", "نطاق سعري عادل", "سؤال عن الميزانية"),
            naturalAnswer = "I'm flexible and looking for a fair salary that matches the role and my experience. What range do you have in mind?",
            proAnswer = "I'm open to discussing a competitive compensation package that reflects the scope of the role and the value I bring. Could you share the budgeted range for this position?",
            shortAnswer = "I'm flexible for a competitive, market-aligned package.",
            trapAr = "متقولش رقم قليل جدًا خوفًا من الرفض، ولا رقم ثابت من غير نقاش."
        ),
        InterviewQuestion(
            id = "q9",
            category = "Closing",
            categoryAr = "الختام",
            questionEn = "Do you have any questions for us?",
            questionAr = "عندك أي أسئلة لينا؟",
            hintAr = "أبدًا متقولش 'لأ شكرًا'. اسأل سؤال ذكي يبين إنك جاهز تنجح في المكان.",
            keyPoints = listOf("معيار النجاح", "أسلوب عمل الفريق", "الخطوة الجاية"),
            naturalAnswer = "Yes! What does a great first few months look like in this role, and what are the biggest priorities for the team right now?",
            proAnswer = "Definitely. From your perspective, what separates a good hire from a standout performer during the first 90 days in this role?",
            shortAnswer = "What defines success in the first 90 days on this team?",
            trapAr = "متبدأش أسئلتك بالإجازات أو المواعيد قبل ما تبين اهتمامك بالوظيفة."
        )
    )

    val powerVerbUpgrades: List<Pair<String, String>> = listOf(
        "i helped" to "استخدم: I contributed to / I partnered on",
        "i did" to "استخدم: I executed / I delivered / I completed",
        "i made" to "استخدم: I built / I created / I designed",
        "very good" to "استخدم: strong / impressive / highly effective",
        "very bad" to "استخدم: challenging / suboptimal / needed improvement",
        "a lot of" to "استخدم: substantial / extensive / multiple",
        "fix" to "استخدم: resolve / streamline / troubleshoot",
        "work with" to "استخدم: collaborate with / coordinate across",
        "sorry" to "خفف الاعتذار وقول: To clarify / Let me rephrase",
        "maybe" to "استخدم: likely / I expect / based on my experience"
    )
}
