package tw.portshift;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 一輪測驗。題目洗牌後依序作答，已完成的答案數就是下一題的索引。 */
public class Quiz {
    private final List<Word> questions;
    private final List<String> answers = new ArrayList<>();
    private int correct = 0;

    private Quiz(List<Word> pool, int count) {
        // 先複製，避免變動共用題庫或上一輪的錯題順序。
        List<Word> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);
        questions = new ArrayList<>(shuffled.subList(0, count));
    }

    public static Quiz start(String input) {
        int count;
        try {
            count = Integer.parseInt(input.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("請填整數，例如 10。");
        }
        List<Word> deck = Deck.all();
        if (count < 10 || count > deck.size()) {
            throw new IllegalArgumentException("正式測驗可選 10 到 " + deck.size() + " 題。");
        }
        return new Quiz(deck, count);
    }

    public int size() { return questions.size(); }
    public int done() { return answers.size(); }
    public int correct() { return correct; }
    public boolean finished() { return done() == size(); }
    public Word word(int index) { return questions.get(index); }
    public String answer(int index) { return answers.get(index); }
    public boolean passed(int index) { return word(index).matches(answer(index)); }

    public int score() {
        return (int) Math.round(100.0 * correct / size());
    }

    // 空白或貼錯格式可以重填。「想不起來」才會主動放棄這一題。
    public boolean submit(String input, boolean skip) {
        if (finished()) throw new IllegalStateException("這輪已經完成。");
        String text = skip ? "" : input.strip();
        if (!skip && !text.matches("[a-zA-Z]{1,32}")) {
            throw new IllegalArgumentException("請輸入一個英文單字，最多 32 個字母。");
        }
        boolean right = word(done()).matches(text);
        answers.add(text);
        if (right) correct++;
        return right;
    }

    public Quiz retry() {
        if (!finished()) throw new IllegalStateException("請先完成這輪測驗。");
        List<Word> missed = new ArrayList<>();
        for (int i = 0; i < size(); i++) {
            if (!passed(i)) missed.add(word(i));
        }
        if (missed.isEmpty()) throw new IllegalStateException("這一輪沒有錯題。");
        return new Quiz(missed, missed.size());
    }
}
