package com.example.ebookapp;

import java.util.ArrayList;

// Dummy book data for Lab 2 and Lab 3.
// In Lab 4 the same books are seeded into the SQLite database.
public class BookData {

    public static ArrayList<Book> books = createBooks();

    public static Book getBookById(int id) {
        for (Book book : books) {
            if (book.getId() == id) return book;
        }
        return null;
    }

    public static int nextId() {
        int max = 0;
        for (Book book : books) {
            if (book.getId() > max) max = book.getId();
        }
        return max + 1;
    }

    public static ArrayList<Book> createBooks() {
        ArrayList<Book> list = new ArrayList<>();

        list.add(new Book(1, "The Alchemist", "Paulo Coelho", "Fiction", 208, 4.7,
                "A shepherd named Santiago travels from Spain to the pyramids of Egypt to find a treasure. "
                        + "On the way he meets people who teach him to listen to his heart and follow his dream.",
                "Chapter 1\n\n"
                        + "Santiago was a shepherd, and he liked his simple life. He walked with his sheep through the fields of Spain, slept under the stars, and read the same books again and again. One night he had a strange dream. A child told him that a treasure was waiting for him near the pyramids of Egypt.\n\n"
                        + "He did not understand the dream, but he could not forget it either. An old woman told him the treasure was real, and an old king told him that when you want something with all your heart, the whole universe helps you to get it. Santiago sold his sheep and started his journey.\n\n"
                        + "The journey was not easy. He lost his money in a strange city and had to work in a crystal shop to earn it back. But every problem taught him something new, and slowly he learned that the treasure was not only gold. It was also everything he learned on the way.\n\n"
                        + "In the desert he met a man who was searching for the secret of alchemy, and he fell in love with a girl named Fatima. Still, he kept walking towards the pyramids, because a dream is only a dream until you follow it to the end.",
                "orange"));

        list.add(new Book(2, "Clean Code", "Robert C. Martin", "Technology", 464, 4.8,
                "A practical guide to writing readable, maintainable code. It explains how to name things well, "
                        + "keep functions small, handle errors cleanly and refactor safely.",
                "Chapter 1: Clean Code\n\n"
                        + "Every programmer has seen bad code. It is messy, hard to read, and nobody wants to touch it because one small change can break three other things. Clean code is the opposite. It reads like a well-written story, and the next person who opens the file understands it quickly.\n\n"
                        + "The first rule is simple: names should say what they mean. A variable called d tells you nothing. A variable called daysSinceLogin tells you everything. Good names save comments, because the code explains itself.\n\n"
                        + "Functions should be small and do one thing only. If a function needs a long comment to explain what it does, it is probably doing too much. Split it into smaller functions with clear names.\n\n"
                        + "Finally, leave the code cleaner than you found it. Fix a bad name here, remove a repeated block there. Small improvements every day keep a project healthy for years.",
                "blue"));

        list.add(new Book(3, "Atomic Habits", "James Clear", "Self-Help", 320, 4.9,
                "Small habits, repeated every day, compound into remarkable results. This book shows how to build "
                        + "good habits and break bad ones with a simple four-step framework.",
                "Chapter 1: The Surprising Power of Tiny Habits\n\n"
                        + "We often think that big success needs big actions. In truth, improving by just one percent every day adds up to a huge change over a year. Habits are the compound interest of self-improvement.\n\n"
                        + "Every habit works in four steps: a cue, a craving, a response, and a reward. If you understand these four steps, you can design your habits instead of depending on motivation, which comes and goes.\n\n"
                        + "Make it obvious, make it attractive, make it easy, and make it satisfying. Want to read more? Keep the book on your pillow. Want to exercise? Lay your clothes out the night before. Small changes in your environment make good choices the easy choices.\n\n"
                        + "You do not rise to the level of your goals. You fall to the level of your systems. Build a good system of tiny habits, and the results will take care of themselves.",
                "green"));

        list.add(new Book(4, "Rich Dad Poor Dad", "Robert Kiyosaki", "Finance", 336, 4.6,
                "Two fathers, two ways of thinking about money. One teaches you to work for money, the other teaches "
                        + "you to make money work for you through assets and financial education.",
                "Chapter 1: Two Fathers\n\n"
                        + "I had two fathers. One was rich and one was poor. Both worked hard, both earned good money, but one struggled with bills his whole life while the other became one of the richest men in Hawaii.\n\n"
                        + "My poor dad said, study hard so you can find a good company to work for. My rich dad said, study hard so you can find a good company to buy. The difference was not intelligence. It was how they thought about money.\n\n"
                        + "The most important lesson is the difference between an asset and a liability. An asset puts money in your pocket. A liability takes money out of your pocket. Rich people buy assets. Poor people buy liabilities and think they are assets.\n\n"
                        + "School teaches you how to work for money. Financial education teaches you how money works. That education is the real foundation of wealth.",
                "red"));

        list.add(new Book(5, "The Pragmatic Programmer", "Andrew Hunt", "Technology", 352, 4.7,
                "Classic advice for programmers who want to work smarter: care about your craft, think before you "
                        + "code, automate boring work, and keep learning new tools every year.",
                "Chapter 1: A Pragmatic Philosophy\n\n"
                        + "A pragmatic programmer takes responsibility for their work. When something goes wrong, they do not blame the tool, the manager, or the weather. They fix the problem and learn from it.\n\n"
                        + "One of the best ideas in this book is the broken window theory. A building with one broken window soon gets more broken windows. Code is the same. One messy file invites more messy files. Fix small problems early before they spread.\n\n"
                        + "Do not repeat yourself. Every piece of knowledge in a system should have one clear place. When the same logic is copied in five places, a change has to be made five times, and one of them will be forgotten.\n\n"
                        + "Invest in your knowledge portfolio. Learn a new language every year, read technical books, and try new tools. Your knowledge is your most important asset.",
                "purple"));

        list.add(new Book(6, "Deep Work", "Cal Newport", "Self-Help", 304, 4.5,
                "The ability to focus deeply on hard work is becoming rare and valuable at the same time. This book "
                        + "shows how to train your attention and cut out shallow distractions.",
                "Chapter 1: Deep Work Is Valuable\n\n"
                        + "Deep work is the ability to focus without distraction on a difficult task. It is how writers write books, programmers build software, and students actually learn hard subjects.\n\n"
                        + "The problem is that modern life is full of shallow work: emails, messages, notifications, and meetings that fill the day but produce little. Shallow work feels busy, but it is not the work that moves your life forward.\n\n"
                        + "To do deep work, you need rules. Decide where and when you will work deeply. Put your phone in another room. Work in clear blocks of time, and protect those blocks like appointments with an important person.\n\n"
                        + "Attention is a skill. The more you practise focusing on one thing, the stronger it gets, and the easier hard work becomes.",
                "blue"));

        list.add(new Book(7, "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 180, 4.4,
                "Jay Gatsby throws the biggest parties in New York, but all his wealth is aimed at one thing: winning "
                        + "back Daisy, the love he lost years ago. A classic story of dreams and illusion.",
                "Chapter 1\n\n"
                        + "In my younger and more vulnerable years, my father gave me some advice that I have been turning over in my mind ever since. Whenever you feel like criticising anyone, he told me, just remember that all the people in this world have not had the advantages that you have had.\n\n"
                        + "That summer I moved to West Egg, a small town on Long Island, and rented a house next to a huge mansion. Every weekend the mansion filled with music, lights, and hundreds of guests. The owner was a man named Gatsby, but almost nobody at his parties had ever seen him.\n\n"
                        + "Across the bay lived my cousin Daisy and her husband Tom. Between their house and Gatsby's mansion there was a single green light at the end of a dock. Every night Gatsby stood in the dark and stretched out his arms towards that light.\n\n"
                        + "I did not know it then, but that green light was the whole story. Gatsby had built his entire life around one dream, and he believed the past could be repeated.",
                "purple"));

        list.add(new Book(8, "Think and Grow Rich", "Napoleon Hill", "Finance", 238, 4.5,
                "After studying hundreds of successful people, Napoleon Hill found that wealth starts with a clear "
                        + "desire, faith, and a definite plan, not with luck or a rich family.",
                "Chapter 1: Thoughts Are Things\n\n"
                        + "Truly, thoughts are things, and powerful things at that, when they are mixed with a clear purpose and a burning desire. Every fortune begins as an idea in someone's mind.\n\n"
                        + "The starting point of all achievement is desire. Not a wish, not a hope, but a definite desire backed by a plan. A wish says, I want to be rich someday. A desire says, I will earn this much, by this date, in this way.\n\n"
                        + "Faith is the second step. You must believe the plan will work before you see the results, because results come after action, and action comes after belief.\n\n"
                        + "Surround yourself with people who support your goal. No one builds anything great completely alone. A mastermind group of positive people will carry you through the days when your own motivation is low.",
                "green"));

        list.add(new Book(9, "Riyad as-Salihin", "Imam an-Nawawi", "Islamic", 512, 4.9,
                "Gardens of the Righteous: a beloved collection of hadith about sincerity, patience, good character, "
                        + "and daily conduct, arranged in chapters that are easy to read a little at a time.",
                "Chapter: Sincerity\n\n"
                        + "The Messenger of Allah, peace be upon him, said: Actions are but by intentions, and every man shall have only that which he intended. This hadith is the foundation of the whole religion, because the value of every action begins in the heart.\n\n"
                        + "Sincerity means doing a good deed for Allah alone, not for praise or show. A small deed done with a pure intention can be heavier on the scale than a big deed done to impress people.\n\n"
                        + "The book then moves to patience. Patience is needed in worship, in staying away from sin, and in facing hardship. The patient person does not complain about Allah's decree, but trusts that ease comes after difficulty.\n\n"
                        + "Read a few hadith every day and act on one of them. Knowledge that changes your character is the knowledge that benefits you.",
                "green"));

        list.add(new Book(10, "The Sealed Nectar", "Safiur Rahman Mubarakpuri", "Islamic", 604, 4.9,
                "Ar-Raheeq Al-Makhtum: an award-winning biography of the Prophet Muhammad, peace be upon him, "
                        + "covering his life from birth to his passing, with maps and clear detail.",
                "Chapter 1: The Land and Its People\n\n"
                        + "Arabia is a wide peninsula of desert, mountains, and small green valleys. In the valley of Makkah, where no crops grew, Allah placed His sacred House, and people travelled from far away to visit it.\n\n"
                        + "The Arabs of that time were known for their poetry, their generosity to guests, and their loyalty to their tribe. But they also worshipped idols and buried their daughters alive. The world was waiting for a light.\n\n"
                        + "In the Year of the Elephant, an army marched to destroy the Kaaba, and Allah protected His House with birds that pelted the army with stones. In that same year, a child was born to Amina bint Wahb. His father Abdullah had already passed away, so the child was born an orphan.\n\n"
                        + "His name was Muhammad, peace be upon him. Nobody in Makkah knew that this orphan child would change the whole world.",
                "orange"));

        // Online cover images (Lab 4: Glide). Open Library covers by ISBN.
        String[] covers = {
                "https://covers.openlibrary.org/b/isbn/9780062315007-M.jpg", // The Alchemist
                "https://covers.openlibrary.org/b/isbn/9780132350884-M.jpg", // Clean Code
                "https://covers.openlibrary.org/b/isbn/9780735211292-M.jpg", // Atomic Habits
                "https://covers.openlibrary.org/b/isbn/9781612680194-M.jpg", // Rich Dad Poor Dad
                "https://covers.openlibrary.org/b/isbn/9780135957059-M.jpg", // Pragmatic Programmer
                "https://covers.openlibrary.org/b/isbn/9781455586691-M.jpg", // Deep Work
                "https://covers.openlibrary.org/b/isbn/9780743273565-M.jpg", // Great Gatsby
                "https://covers.openlibrary.org/b/isbn/9781585424337-M.jpg", // Think and Grow Rich
                "https://picsum.photos/seed/riyad/300/420",
                "https://picsum.photos/seed/nectar/300/420"
        };
        for (int i = 0; i < list.size() && i < covers.length; i++) {
            list.get(i).setCoverUrl(covers[i]);
        }

        return list;
    }
}
