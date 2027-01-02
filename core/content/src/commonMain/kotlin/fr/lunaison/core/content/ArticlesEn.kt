package fr.lunaison.core.content

/** Guides in English. Short sentences, plain language first, no em-dash. */
internal object ArticlesEn {

    val cycle = Article(
        id = "cycle",
        title = "Understanding your cycle",
        summary = "What happens during a cycle, and why yours may not look like the one in textbooks.",
        sections = listOf(
            Section(
                "What is a cycle?",
                listOf(
                    "A cycle runs from the first day of one period to the first day of the next. Day one is the first day of real bleeding: light spotting does not count.",
                    "During a cycle, two hormones made by the ovaries, estrogen and progesterone, rise and fall. They prepare the lining of the uterus (endometrium) for a possible pregnancy. Without pregnancy, this lining is shed: that is your period.",
                ),
            ),
            Section(
                "The four phases",
                listOf(
                    "During your period: the lining of the uterus is shed. Hormone levels are at their lowest.",
                    "After your period (follicular phase): an egg gets ready inside an ovary and estrogen rises.",
                    "Ovulation: the ovary releases an egg. It does not happen on a fixed day.",
                    "Before your period (luteal phase): progesterone takes the lead until the next period. Premenstrual discomfort often appears near the end of this time.",
                ),
            ),
            Section(
                "The 28-day cycle is an average, not a rule",
                listOf(
                    "A study of more than 600,000 cycles found an average length of 29.3 days, and only 13% lasted exactly 28 days. Ovulation does not happen on day 14 for everyone: it is mostly the time before ovulation that varies from person to person.",
                    "In adults, a cycle of 24 to 38 days and periods lasting 8 days or less are within the usual range. A shift of a few days from one cycle to the next is normal.",
                    "In adolescence, in the first years after periods begin, the body is still finding its rhythm. Cycles without ovulation are common, and lengths between 21 and 45 days are normal at that age.",
                ),
            ),
            Section(
                "Exercise and cycle phases",
                listOf(
                    "Studies pooling many results show that sports performance varies very little across cycle phases. Adjusting your effort to how much energy you actually have today is more useful than a rigid phase-by-phase plan.",
                ),
            ),
            Section(
                "How Lunaison makes its estimates",
                listOf(
                    "Lunaison watches your periods and calculates the usual length of your recent cycles. The more cycles you log, the more reliable the estimate becomes. Ovulation is estimated around 13 days before the next period, because this last part of the cycle varies little.",
                    "These estimates help you plan ahead. They cannot be used to prevent pregnancy.",
                ),
            ),
        ),
        sources = ArticlesFr.cycle.sources,
    )

    val pain = Article(
        id = "douleurs",
        title = "Relieving period pain",
        summary = "What has evidence behind it, what may help, and when pain deserves a medical visit.",
        sections = listOf(
            Section(
                "Where the pain comes from",
                listOf(
                    "During a period, the uterus squeezes to shed its lining (endometrium), triggered by natural chemicals called prostaglandins. These contractions briefly press on blood vessels, so the muscle is short of oxygen, like a strong cramp. That is why anti-inflammatories (which slow down prostaglandins) and heat (which relaxes the muscle) work well.",
                ),
            ),
            Section(
                "Anti-inflammatories",
                listOf(
                    "Anti-inflammatories, such as ibuprofen, often work better than paracetamol (acetaminophen). In trials, they gave clear relief to about half of people, compared with fewer than one in five taking a placebo.",
                    "They work best taken as soon as the pain starts, or even as your period begins. Follow the leaflet. Ask a pharmacist or doctor for advice if you have stomach, kidney or asthma issues, might be pregnant, or take other medicines.",
                ),
            ),
            Section(
                "Heat",
                listOf(
                    "A hot water bottle or heat patch on the lower belly eases period pain. In studies, the effect was close to anti-inflammatories, even though there are still few trials. Watch out for burns: never put very strong heat directly on your skin.",
                ),
            ),
            Section(
                "Moving your body",
                listOf(
                    "Regular physical activity, around three sessions of 45 minutes to an hour a week, may clearly reduce period pain. Evidence is modest, but the risk is low and there are many other benefits. Walking, swimming, yoga: choose what suits you.",
                ),
            ),
            Section(
                "Ginger",
                listOf(
                    "A few small trials suggest that ginger powder, taken during the first days of bleeding, reduces pain. The evidence is weak. It can be worth trying, without replacing an effective treatment.",
                ),
            ),
            Section(
                "The pill and period pain",
                listOf(
                    "The combined pill moderately reduces period pain on average, though it does not stop it for everyone. It can also cause side effects (irregular bleeding, headaches, nausea).",
                    "Bleeding during the break between packs is not a real period: it comes from pausing hormones for a few days. If pain continues while on the pill, ask a doctor so a cause such as endometriosis is not missed.",
                ),
            ),
            Section(
                "When to see a doctor",
                listOf(
                    "Painful periods are common, but pain that keeps you from school or work, does not respond to anti-inflammatories, or gets worse over the years is not normal. It may point to endometriosis or another treatable cause.",
                    "Talk to your doctor, a midwife or a gynecologist. Log your pain in Lunaison: a clear history helps a lot during a visit.",
                ),
            ),
        ),
        sources = ArticlesFr.pain.sources,
    )

    val food = Article(
        id = "alimentation",
        title = "Food and periods",
        summary = "Iron first. For everything else, modest leads and no miracle diet.",
        sections = listOf(
            Section(
                "Iron",
                listOf(
                    "Periods make you lose iron. Needs are higher for people who menstruate: 16 mg per day is the European reference intake. Heavy periods can empty your iron stores (ferritin), sometimes even without anemia, leaving you tired and short of breath.",
                    "The best-absorbed iron comes from meat, fish and seafood. Legumes (lentils, chickpeas), tofu, whole grains and green vegetables also contain it. Pair them with vitamin C (citrus fruit, bell pepper, kiwi) to absorb more, and avoid tea or coffee during those meals.",
                    "Do not take an iron supplement without medical advice: a simple blood test shows whether you need one.",
                ),
            ),
            Section(
                "Omega-3s",
                listOf(
                    "Omega-3s, found in oily fish (sardines, mackerel, salmon), walnuts and canola oil, slightly reduced period pain in several trials. Including them in a varied diet is simple and safe.",
                ),
            ),
            Section(
                "Calcium",
                listOf(
                    "One trial showed that a good calcium intake reduced discomfort before periods. Dairy products, calcium-rich water, almonds, green vegetables and tofu are good sources.",
                ),
            ),
            Section(
                "What we do not know",
                listOf(
                    "No food makes period pain disappear, and diets that change your entire menu for each phase of the cycle are not backed by solid studies. A varied diet, enough water and regular meals remain the best base.",
                ),
            ),
        ),
        sources = ArticlesFr.food.sources,
    )

    val pms = Article(
        id = "spm",
        title = "Premenstrual syndrome",
        summary = "Symptoms in the days before your period, what may help, and when to ask for support.",
        sections = listOf(
            Section(
                "What it is",
                listOf(
                    "In the days before a period, many people notice tender breasts, bloating, tiredness, irritability or a lower mood. These feelings usually fade during the first days of bleeding.",
                    "Logging them in Lunaison helps you see whether they return every cycle. The home screen shows what often comes back during the current phase.",
                ),
            ),
            Section(
                "What may help",
                listOf(
                    "Regular physical activity, enough sleep and regular meals often help. A good calcium intake also eased these feelings in one trial. If you feel very tired or low, low iron can add to it: a blood test can check.",
                    "Knowing this time is coming helps too: planning a lighter schedule or letting people around you know avoids unnecessary tension.",
                ),
            ),
            Section(
                "When to ask for help",
                listOf(
                    "If your mood collapses on those days, or if anxiety and anger hurt your relationships or work, talk to a doctor. A very severe form (premenstrual dysphoric disorder) causes deep sadness or anger before periods, and it can be treated. If dark thoughts appear, do not wait: call your local crisis line or 112 in Europe (988 in the US and Canada).",
                ),
            ),
            Section(
                "Tracking day by day for two cycles",
                listOf(
                    "Memory mostly keeps the hardest days, so it is easy to blame hormones for everything. Logging how you feel each day for at least two full cycles helps compare the end of a cycle with the start.",
                    "This gives your doctor a clear picture when symptoms are strong. A day with no entry never means there were no symptoms.",
                ),
            ),
        ),
        sources = ArticlesFr.pms.sources,
    )

    val consult = Article(
        id = "consulter",
        title = "When to see a doctor",
        summary = "Signs that warrant medical advice, and how to feel heard at your appointment.",
        sections = listOf(
            Section(
                "Make an appointment",
                listOf(
                    "With your doctor, a midwife or a gynecologist, if you notice:",
                    "pain that stops you from doing your activities or does not ease with anti-inflammatories;",
                    "periods lasting longer than 8 days, or so heavy you change protection every 1 to 2 hours, or with clots larger than about 2.5 cm (1 inch);",
                    "cycles regularly shorter than 24 days or longer than 38 days in adults (21 and 45 days in teenagers);",
                    "more than three months without a period, when not pregnant;",
                    "bleeding between periods or after sex, or unusual discharge (strong smell, itching, burning, yellow or green color);",
                    "unusual tiredness or shortness of breath with heavy periods, a possible sign of low iron (even without anemia).",
                ),
            ),
            Section(
                "Preparing for your visit",
                listOf(
                    "If you worry your pain will not be taken seriously, prepare one short line from your notes: \"Here are my last three cycles. This pain keeps me home from work two days a month.\"",
                    "You can also simply ask: \"What causes are we checking, and should we test my iron stores (ferritin)?\" If you do not feel heard, asking for a second opinion is your right.",
                ),
            ),
            Section(
                "Endometriosis",
                listOf(
                    "Endometriosis affects about one in ten people who menstruate. It still takes an average of 7 to 12 years to diagnose, often because pain is dismissed. Very painful periods, pain during sex or when going to the toilet during periods deserve to be heard.",
                ),
            ),
            Section(
                "Call emergency services (112 / 911 / 999)",
                listOf(
                    "Sudden, very severe pain in the lower belly, especially if pregnancy is possible.",
                    "Very heavy bleeding with faintness, dizziness or paleness.",
                    "Fever with lower belly pain.",
                    "Sudden fever, vomiting, a skin rash or faintness while wearing a tampon or cup: remove it and call emergency services, as it could be toxic shock syndrome.",
                ),
            ),
        ),
        sources = ArticlesFr.consult.sources,
    )

    val heavyBleedingCauses = Article(
        id = "fibromes",
        title = "Very heavy periods: fibroids and other causes",
        summary = "What can explain very heavy or long periods, and why treatments exist.",
        sections = listOf(
            Section(
                "When is bleeding considered too heavy?",
                listOf(
                    "Periods lasting more than 8 days, needing a change of pad or tampon every 1 to 2 hours, waking up at night to change protection, or passing clots larger than about 2.5 cm (1 inch) warrant a medical visit. You do not have to put up with it.",
                ),
            ),
            Section(
                "Common causes",
                listOf(
                    "Fibroids: non-cancerous growths in the muscle of the uterus. They are very common and can make periods heavier or cause a heavy feeling in the lower belly.",
                    "Polyps: small non-cancerous growths on the lining of the uterus, which can cause bleeding between periods or heavier flow.",
                    "Bleeding disorders (such as von Willebrand disease): blood clots a little less easily. If your periods have been very heavy since they first started, or if you bruise easily or get frequent nosebleeds, mention it to your doctor.",
                ),
            ),
            Section(
                "Iron and tests",
                listOf(
                    "Heavy bleeding slowly drains iron stores (ferritin), causing tiredness, irritability and shortness of breath, sometimes even before true anemia.",
                    "At a visit, a simple blood test and, if needed, an ultrasound often find the cause. Treatments exist to reduce bleeding and rebuild iron.",
                ),
            ),
        ),
        sources = ArticlesFr.heavyBleedingCauses.sources,
    )

    val discharge = Article(
        id = "pertes",
        title = "Normal discharge or infection: how to tell",
        summary = "Recognizing normal discharge that shifts through your cycle and signs that need a checkup.",
        sections = listOf(
            Section(
                "Normal discharge",
                listOf(
                    "White or clear discharge (cervical mucus) is completely normal: it cleans and protects the vagina. Its texture changes across the cycle, from drier to clearer and stretchier around ovulation.",
                    "It does not smell unpleasant and does not cause itching or burning.",
                ),
            ),
            Section(
                "Signs of a possible infection",
                listOf(
                    "See a doctor, midwife or sexual health clinic if you notice an unusual change: a strong odor, yellow, green or grey color, or a thick cottage-cheese texture.",
                    "Itching, burning when peeing, lower belly pain or bleeding between periods are also reasons to get checked. Some sexually transmitted infections (STIs) can cause these signs, and they are easy to test for and treat.",
                ),
            ),
            Section(
                "Everyday care",
                listOf(
                    "Wash only the outside with warm water and mild, unscented soap. Avoid scented gels, perfumed wipes and washing inside the vagina: they disturb natural balance.",
                    "If you are pregnant and your discharge changes in look or smell, tell your midwife or doctor right away.",
                ),
            ),
        ),
        sources = ArticlesFr.discharge.sources,
    )

    val protection = Article(
        id = "protections",
        title = "Period products and toxic shock",
        summary = "Using tampons and cups safely to limit a rare but serious risk.",
        sections = listOf(
            Section(
                "Menstrual toxic shock syndrome",
                listOf(
                    "It is a rare infection caused by a toxin made by a bacterium (Staphylococcus aureus). It is linked to keeping an internal product, such as a tampon or cup, in for too long.",
                ),
            ),
            Section(
                "Good habits",
                listOf(
                    "Wash your hands before and after changing protection.",
                    "Follow the maximum wearing time given in the leaflet, and do not exceed it overnight: use a pad or period underwear to sleep if needed.",
                    "Choose the lowest absorbency suited to your flow, and only use tampons during your period.",
                ),
            ),
            Section(
                "Warning signs",
                listOf(
                    "Sudden fever, vomiting or diarrhea, a rash that looks like sunburn, faintness or dizziness while wearing an internal product: remove it and call emergency services.",
                ),
            ),
        ),
        sources = ArticlesFr.protection.sources,
    )

    val predictions = Article(
        id = "previsions",
        title = "What predictions can tell you",
        summary = "Helpful estimates for planning ahead, not a method of contraception.",
        sections = listOf(
            Section(
                "A range, not a fixed date",
                listOf(
                    "Even for someone very regular, cycle length shifts by a few days. Lunaison therefore shows a likely date range, which narrows as you log more cycles.",
                ),
            ),
            Section(
                "Not contraception",
                listOf(
                    "Ovulation cannot be seen: Lunaison estimates it from your periods, with a margin of error. Calendar-based methods often fail in real life: up to about one in four people become pregnant in a year. After childbirth, ovulation can also happen before periods return. To prevent pregnancy, talk to a health professional or a sexual health clinic.",
                ),
            ),
            Section(
                "A late period",
                listOf(
                    "A late period has many possible causes: stress, travel, illness, weight change, intense exercise, breastfeeding or pregnancy. If pregnancy is possible, a urine test is usually reliable from the day your period was expected, and even more so a few days later.",
                ),
            ),
            Section(
                "Cycles naturally shift",
                listOf(
                    "Studies of thousands of people show that cycles vary a little from month to month. A day without an entry in the app never means there were no symptoms or bleeding.",
                ),
            ),
        ),
        sources = ArticlesFr.predictions.sources,
    )

    val partners = Article(
        id = "entourage",
        title = "For partners and loved ones",
        summary = "Understanding what someone goes through during their cycle, and how to help without being intrusive.",
        sections = listOf(
            Section(
                "What to know",
                listOf(
                    "Periods and the days before them can bring very real pain, tiredness and mood changes. They are neither exaggerated nor \"all in the head\".",
                    "Every cycle is different, and every person too. The only way to know what helps is to ask. You can also read the guides on period pain and premenstrual syndrome to understand more.",
                ),
            ),
            Section(
                "What often helps",
                listOf(
                    "Take over daily chores without waiting to be asked.",
                    "Offer a hot water bottle, a meal, quiet time, or simply your presence.",
                    "Do not comment on mood: \"you must be on your period\" hurts more than it helps.",
                ),
            ),
            Section(
                "What can hurt without meaning to",
                listOf(
                    "Many partners feel helpless, worried or unsure what to do. Simply saying \"I believe you\" and \"what would help?\" builds trust. Minimizing pain or saying \"you are exaggerating\" makes someone feel more alone.",
                    "Asking about concrete needs, accepting a change of plans without blame, avoiding unsolicited medical advice and not asking to monitor the app all help keep things calm.",
                ),
            ),
            Section(
                "What you receive",
                listOf(
                    "If someone sends you a message from Lunaison, it is because they chose to do so right then. Nothing is shared automatically. Respect the day they stop sharing too: that is their right.",
                ),
            ),
        ),
        sources = ArticlesFr.partners.sources,
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Tracking discharge (mucus) and temperature",
        summary = "How to follow ovulation signs in Lunaison, what can skew readings, and their limits.",
        sections = listOf(
            Section(
                "Discharge (cervical mucus)",
                listOf(
                    "Driven by estrogen, secretions from the cervix change across the cycle. After a period, things often feel dry or slightly damp, then creamy or sticky.",
                    "Near ovulation, discharge becomes more abundant, clear and stretchy, like raw egg white. After ovulation, progesterone quickly makes it dry or thick again. If discharge smells strong or itches, check the guide \"Normal discharge or infection\".",
                ),
            ),
            Section(
                "Waking temperature (basal body temperature)",
                listOf(
                    "Temperature is taken in the morning upon waking, before getting up, ideally at the same time with the same thermometer. After ovulation, progesterone raises resting temperature by about 0.2 to 0.5 °C until the next period.",
                    "Several things can skew a single reading: fever or infection, a very short or restless night, alcohol the night before, travel or a very different waking time. Note that context in a comment if needed.",
                ),
            ),
            Section(
                "What Lunaison does with your temperature",
                listOf(
                    "Lunaison looks for a lasting rise: three readings in a row above the previous six, with the third at least 0.2 °C higher. At least six readings are needed before the rise; skipped days do not get in the way.",
                    "A rise suggests afterwards that ovulation likely happened, without pinning down the exact day; it does not predict it in advance. Periods usually follow 10 to 16 days later. Lunaison uses 13 days until it has measured at least two of your cycles, then switches to your own value.",
                    "A skewed reading (fever, short night, alcohol, late wake-up) can create a false rise: it is better not to log it, or to delete it. Readings outside 35.0–37.8 °C are ignored.",
                    "This calculation does not replace a method learned with a trained teacher, and it is not contraception.",
                ),
            ),
            Section(
                "What this tracking is for",
                listOf(
                    "These two signs suggest afterwards that ovulation likely happened, and help spot the fertile window when trying to conceive. Observation alone without training is not reliable contraception.",
                ),
            ),
            Section(
                "Thermometer or wearable watch",
                listOf(
                    "Watches and rings measure skin temperature at night. It often reflects the two-level pattern (lower then higher), but varies more with room temperature or sleep. It does not replace waking temperature.",
                ),
            ),
        ),
        sources = ArticlesFr.symptothermie.sources,
    )

    val transitions = Article(
        id = "transitions",
        title = "First periods, stopping the pill and postpartum",
        summary = "Why cycles are irregular during major transitions and how to adjust Lunaison.",
        sections = listOf(
            Section(
                "The first years (adolescence)",
                listOf(
                    "During the two to three years after periods start, the body gradually settles into its rhythm. Cycles of 21 to 45 days, sometimes without ovulation, are normal at that age.",
                ),
            ),
            Section(
                "After stopping hormonal contraception",
                listOf(
                    "Bleeding on the combined pill is not a real period, but bleeding triggered by the break between packs. After stopping, a natural cycle can take a few weeks to a few months to find its rhythm.",
                ),
            ),
            Section(
                "Postpartum and breastfeeding",
                listOf(
                    "After giving birth, the return of periods varies a lot from person to person. Exclusive, frequent breastfeeding often delays ovulation, but the first ovulation can happen before the first period returns.",
                    "During pregnancy, breastfeeding or continuous contraception, pick that option in Settings > My situation: forecasts are paused. When cycles return irregularly, choose \"Irregular cycles\" instead.",
                ),
            ),
            Section(
                "Perimenopause",
                listOf(
                    "In the years before menopause, cycle length often becomes more changeable: shifts of a week or more between cycles, then gaps of two months or more without a period, are common, sometimes with hot flashes, night sweats or disrupted sleep.",
                    "Lunaison does not diagnose perimenopause. If your cycles become very variable, turning on \"Irregular cycles\" avoids misleading dates while keeping a clear history for your doctor.",
                ),
            ),
        ),
        sources = ArticlesFr.transitions.sources,
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "The pill: easing the mental load",
        summary = "Why fear of forgetting is so common, what to keep in mind, and how to make daily life lighter.",
        sections = listOf(
            Section(
                "Why this worry is so common",
                listOf(
                    "Remembering a tablet every day at the same time all year takes real effort. Doubting whether you took today's or yesterday's is very common: forgetting happens to everyone, it is not a lack of care.",
                    "Anxiety mostly comes from uncertainty. When you do not know your pill's grace window, even being twenty minutes late can trigger unnecessary panic.",
                ),
            ),
            Section(
                "Key numbers to remember",
                listOf(
                    "Read your pill leaflet once when you are calm to remember one number: its grace window. In general, protection continues with a delay under 12 hours for a combined pill, and 3, 12 or 24 hours (drospirenone) for a progestin-only pill depending on the name on the box. Ask your pharmacist if unsure: your leaflet is the rule.",
                    "If the window has passed, there are clear steps to follow: see the \"Contraception & periods\" guide for details. After unprotected sex, emergency contraception remains an option for 3 to 5 days depending on the method.",
                ),
            ),
            Section(
                "Lightening the daily load",
                listOf(
                    "Rely on habits instead of memory alone. Tie the pill to something you already do every day (brushing teeth, morning coffee, plugging in your phone at night) and keep the pack right there.",
                    "The days printed on the pack clear up doubts at a glance. In Lunaison on Android, the persistent reminder stays visible until you tap \"Taken\" or \"Not taken\", so swiping by reflex does not make you forget.",
                    "If you have a partner, this load does not have to sit on one person. Sharing a reminder, keeping backup condoms or going to appointments together helps share the weight.",
                ),
            ),
            Section(
                "If the stress stays too heavy",
                listOf(
                    "Taking the pill should not mean constant worry. If fear of forgetting still weighs on you, talking to a midwife, doctor or gynecologist is completely valid.",
                    "Changing the time or exploring another method that asks less of you each day (patch, ring, implant, IUD, condoms or other) often brings real relief. The right contraception is the one that fits your life.",
                ),
            ),
        ),
        sources = ArticlesFr.pillCalm.sources,
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, heavyBleedingCauses, discharge, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
