package tw.portshift;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 直接執行 main 就能測試。每輪都讀取當下的題目，不假設洗牌順序。 */
public class QuizChecks {
    private static int passed;

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        passed++;
    }

    private static void reject(Runnable action, Class<?> error, String name) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            check(ex.getClass() == error && !ex.getMessage().isBlank(), name);
            return;
        }
        throw new AssertionError(name + "，應該拒絕這次操作");
    }

    private static void checkDeck() {
        List<Word> deck = Deck.all();
        check(deck.size() == 16, "題庫共 16 題");
        Set<String> words = new HashSet<>();
        for (Word w : deck) {
            check(w.english().matches("[a-z]{1,32}") && words.add(w.english())
                    && !w.meaning().isBlank() && w.sentence().contains("___")
                    && !w.translation().isBlank(), "題目缺資料或重複 " + w.english());
        }
        Quiz all = Quiz.start("16");
        for (int i = 0; i < all.size(); i++) {
            check(words.remove(all.word(i).english()), "不可重複抽題");
        }
        check(words.isEmpty(), "抽完整份題庫");
        check(Quiz.start(" 10 ").size() == 10, "最低題數與前後空白");
        for (String s : List.of("", "十", "10.5", "-1", "9", "17", "999999999999")) {
            reject(() -> Quiz.start(s), IllegalArgumentException.class, "非法題數 " + s);
        }
    }

    private static void checkRound() {
        Quiz q = Quiz.start("12");
        reject(q::retry, IllegalStateException.class, "尚未完成不可重練");
        for (String s : List.of("  ", "港口", "123", "word!", "two words", "a".repeat(33))) {
            reject(() -> q.submit(s, false), IllegalArgumentException.class, "非法答案 " + s);
            check(q.done() == 0 && q.correct() == 0, "格式錯誤不扣題");
        }

        // 答對八題、主動跳過一題、拼錯三題，8 / 12 應四捨五入成 67 分。
        for (int i = 0; i < 8; i++) {
            String word = q.word(i).english();
            String mixed = word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
            check(q.submit(" " + mixed + " ", false) && q.passed(i), "忽略大小寫和空白");
        }
        check(!q.submit(q.word(8).english(), true) && q.answer(8).isEmpty(), "跳題不計分");
        while (!q.finished()) q.submit("wrong", false);
        check(q.size() == 12 && q.correct() == 8 && q.score() == 67, "首輪計分");
        reject(() -> q.submit("more", false), IllegalStateException.class, "完成後不可再答");

        Set<String> missed = new HashSet<>();
        for (int i = 8; i < 12; i++) missed.add(q.word(i).english());
        Quiz retry = q.retry();
        check(retry.size() == 4 && retry.done() == 0, "重練只含錯題與跳題");
        for (int i = 0; i < retry.size(); i++) {
            String word = retry.word(i).english();
            check(missed.remove(word), "重練的題目來自首輪錯題，且不重複");
            retry.submit(word, i == 0);
        }
        Quiz last = retry.retry();
        check(last.size() == 1 && last.word(0).english().equals(retry.word(0).english()), "第二次重練只剩跳過的那題");
        last.submit(last.word(0).english(), false);
        check(last.finished() && last.score() == 100, "全對滿分");
        reject(last::retry, IllegalStateException.class, "全對時沒有錯題可重練");
        check(q.score() == 67 && retry.score() == 75, "重練不改動先前的成績");
    }

    public static void main(String[] args) {
        checkDeck();
        checkRound();
        System.out.println("PASS " + passed);
    }
}
