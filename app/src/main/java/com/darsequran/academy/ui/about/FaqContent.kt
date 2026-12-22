package com.darsequran.academy.ui.about

internal data class Faq(val question: String, val answer: String)

internal data class FaqGroup(val heading: String, val items: List<Faq>)

/** The website's general questions (content/faq/questions.ts); keep the two in step. */
internal val FAQ_GROUPS: List<FaqGroup> = listOf(
    FaqGroup(
        "About the academy",
        listOf(
            Faq(
                "What is Darse Quran Academy?",
                "Darse Quran Academy is an online Quran and Islamic studies academy founded in 2022 and " +
                    "based in Tangmarg, Kashmir. It teaches Quran reading, Tajweed, Hifz, Arabic and Islamic " +
                    "studies in live online classes.",
            ),
            Faq(
                "Where is the academy located?",
                "Treran, Tangmarg, Baramulla, Jammu and Kashmir 193402, India. All classes are held online.",
            ),
            Faq(
                "Who are the teachers?",
                "Qualified teachers of Quran, Tajweed, Hifz and Islamic studies. Each teacher has a profile " +
                    "on the Teachers page listing their subjects and courses.",
            ),
            Faq(
                "Do you have female teachers?",
                "Yes. Sisters and girls can study with a female teacher.",
            ),
        ),
    ),
    FaqGroup(
        "Classes",
        listOf(
            Faq(
                "How are classes held?",
                "Live on Google Meet. The teacher sees and hears each student and corrects recitation in " +
                    "real time.",
            ),
            Faq(
                "Are classes one-to-one or in groups?",
                "Both. Groups are kept small, and one-to-one classes are available.",
            ),
            Faq(
                "Which languages are classes taught in?",
                "English, Urdu and Kashmiri.",
            ),
            Faq(
                "Are classes for kids or adults?",
                "Both. There are courses for children from about four years old, for teenagers and for " +
                    "adults, including complete beginners.",
            ),
            Faq(
                "What do I need to join a class?",
                "A phone, tablet or computer with a stable internet connection and the Google Meet app or a " +
                    "browser.",
            ),
            Faq(
                "What if I miss a class?",
                "Tell your teacher in advance where possible; the teacher will tell you what to revise " +
                    "before the next class.",
            ),
        ),
    ),
    FaqGroup(
        "Courses",
        listOf(
            Faq(
                "Which courses do you offer?",
                "Noorani Qaida and Quran reading, Tajweed, Hifz (memorization), Quranic Arabic and Islamic " +
                    "studies (Elm e Deen). The Courses page lists every course open now with its fees and start " +
                    "date.",
            ),
            Faq(
                "I cannot read Arabic at all. Where do I start?",
                "Start with the Noorani Qaida, which teaches the Arabic letters and reading step by step.",
            ),
            Faq(
                "How long does a course take?",
                "Each course page shows its duration; most run for six months to a year.",
            ),
            Faq(
                "Do I get a certificate?",
                "Yes. Students receive a certificate when they complete a course.",
            ),
        ),
    ),
    FaqGroup(
        "Fees and enrollment",
        listOf(
            Faq(
                "How much do classes cost?",
                "Each course has an enrollment fee and a monthly fee in Indian rupees (INR), shown on its " +
                    "course page.",
            ),
            Faq(
                "How do I pay?",
                "All common payment methods are accepted. After enrolling you pay from your profile.",
            ),
            Faq(
                "Are fees refundable?",
                "No. Fees are non-refundable.",
            ),
            Faq(
                "How do I enroll?",
                "Create an account, complete your profile, open the course and press the enrollment button. " +
                    "Pay the enrollment fee and the academy confirms your place.",
            ),
            Faq(
                "Can I try a class before paying?",
                "Message us on WhatsApp and we will tell you what is possible for the course you are " +
                    "interested in.",
            ),
            Faq(
                "How do I contact the academy?",
                "On WhatsApp, by phone or by email. Press Contact us below for the details.",
            ),
        ),
    ),
)
