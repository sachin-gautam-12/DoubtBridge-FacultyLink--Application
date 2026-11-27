package com.doubtbridge.app.data.ai

/**
 * Offline "AI" used by two features:
 *  1. the student/teacher chat "AI Assist" (drafts a reply to a doubt), and
 *  2. the dashboard AI Chatbot FAB (answers academic questions).
 *
 * It is intentionally deterministic and fully offline: the ViewModels add the realistic
 * "thinking" delay with `delay()` while this object produces the text.
 */
object AiAnswerSimulator {

    /** Keyword -> answer. The first rule whose keyword appears in the question wins. */
    private val knowledgeBase: List<Pair<List<String>, String>> = listOf(
        listOf("data structure", "array", "linked list", "stack", "queue", "tree", "graph") to
            "Data structures decide how fast your operations run. Quick revision:\n" +
            "• Array → O(1) random access, O(n) insert/delete.\n" +
            "• Linked list → O(1) insert/delete at a known node, O(n) search.\n" +
            "• Stack (LIFO) / Queue (FIFO) → add & remove in O(1).\n" +
            "• Balanced tree / Hash map → O(log n) / O(1) average lookup.\n" +
            "Pick the structure from the operation you need most often, then justify it with the complexity.",

        listOf("dbms", "normalization", "normal form", "primary key", "foreign key", "sql", "acid") to
            "DBMS answer skeleton:\n" +
            "1. Define the entity and its key (primary key uniquely identifies each row).\n" +
            "2. Foreign key = attribute referencing another table's primary key; it enforces referential integrity.\n" +
            "3. Normalization: 1NF (atomic values), 2NF (no partial dependency on a composite key), " +
            "3NF (no transitive dependency), BCNF (every determinant is a candidate key).\n" +
            "4. ACID: Atomicity, Consistency, Isolation, Durability — guarantee safe transactions.",

        listOf("operating system", "operating systems", "os", "process", "thread", "deadlock", "scheduling", "paging") to
            "Operating Systems essentials:\n" +
            "• Process = program + resources; Thread = smallest schedulable unit inside a process.\n" +
            "• Deadlock needs 4 conditions: mutual exclusion, hold & wait, no preemption, circular wait.\n" +
            "• Scheduling: FCFS, SJF, Round Robin (good response time), Priority.\n" +
            "• Paging removes external fragmentation; TLB speeds up address translation.",

        listOf("complexity", "time complexity", "big o", "asymptotic") to
            "Big-O tells you how work grows with input size n. Order from best to worst:\n" +
            "O(1) < O(log n) < O(n) < O(n log n) < O(n²) < O(2ⁿ) < O(n!).\n" +
            "Always state the best, average and worst case, and mention the space complexity too.",

        listOf("ai", "machine learning", "neural", "supervised", "regression") to
            "Machine Learning in one paragraph: supervised learning maps inputs to labelled outputs " +
            "(regression for numbers, classification for categories), unsupervised learning finds " +
            "structure without labels (clustering), and reinforcement learning learns from rewards. " +
            "Always split data into train/validation/test and report a metric such as accuracy, " +
            "precision/recall or RMSE.",

        listOf("network", "osi", "tcp", "ip", "protocol", "subnet") to
            "Networking quick answer:\n" +
            "• OSI layers: Physical, Data-link, Network, Transport, Session, Presentation, Application.\n" +
            "• TCP = connection-oriented, reliable, ordered. UDP = connectionless, fast, no guarantee.\n" +
            "• IP handles logical addressing & routing; MAC handles physical addressing inside a LAN.",

        listOf("attendance", "exam", "deadline", "assignment", "marks", "grade", "result") to
            "For evaluation/academic-administration queries I can only guide you, not override rules:\n" +
            "1. Check the academic calendar for the official deadline.\n" +
            "2. Raise a written request to the course coordinator with your registration number.\n" +
            "3. If it is a medical/emergency case, attach documents — HOD approval is usually required.",

        listOf("fee", "hostel", "library", "transport", "canteen", "helpdesk") to
            "For campus services (fees, hostel, library, transport) the fastest route is the " +
            "Helpdesk card on your dashboard — it lists the responsible block, contact and timings. " +
            "Mention your registration number in the first message; it usually halves the resolution time."
    )

    private val fallback = "Here is how to attack this doubt:\n" +
        "1. Write down exactly what is given and what is asked.\n" +
        "2. Name the concept/chapter it belongs to and its formula or definition.\n" +
        "3. Solve it step by step, keeping units and assumptions explicit.\n" +
        "4. Sanity-check the final answer against the expected order of magnitude.\n" +
        "If you share the exact question (subject + question number), I can be much more specific."

    private fun lookup(question: String): String? {
        val text = question.lowercase()
        val words = text.split(Regex("[^a-z0-9+#]+")).filter { it.isNotBlank() }
        return knowledgeBase.firstOrNull { (keywords, _) ->
            keywords.any { keyword ->
                if (keyword.length <= 3) keyword in words else text.contains(keyword)
            }
        }?.second
    }

    /** True for short greetings such as "Hi", "Hello!" or "hey there". */
    private fun isGreeting(text: String): Boolean {
        val words = text.lowercase().trim()
            .trimEnd('.', '!', '?', ' ')
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        return words.isNotEmpty() && words.size <= 3 &&
            words[0] in setOf("hi", "hello", "hey")
    }

    /**
     * Drafts a chat reply to [question]. Used by the "AI Assist" / "AI Simulation" button.
     */
    fun draftAnswer(question: String, partnerName: String): String {
        val trimmed = question.trim()
        if (trimmed.isBlank()) {
            return "Hi! Post your question (subject + question number) and I will draft an answer " +
                "you can review and send.\n\n— DoubtBridge AI for $partnerName"
        }
        val body = lookup(trimmed) ?: fallback
        return "$body\n\n— DoubtBridge AI draft for $partnerName (review before sending)"
    }

    /**
     * Conversational reply used by the dashboard AI Chatbot.
     */
    fun chatbotReply(prompt: String): String {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return "Ask me anything about your courses, syllabus or exams."

        if (isGreeting(trimmed)) {
            return "Hello! I am your AI assistant. How may I help you today?"
        }

        val lower = trimmed.lowercase().trimEnd('.', '!', '?', ' ')
        if (lower in setOf("thanks", "thank you", "ty")) {
            return "You're welcome! Ask me anything else about DBMS, OS, networks or exams."
        }

        val body = lookup(trimmed) ?: fallback
        return "$body\n\nTip: you can also forward this doubt to your professor from the Query tab — " +
            "mark it High priority if the exam is near."
    }

    /** Suggestions shown as chips above the chatbot input. */
    fun suggestedPrompts(): List<String> = listOf(
        "Explain DBMS",
        "What is OS?",
        "What is 3NF?",
        "Exam preparation plan"
    )
}
