package tw.portshift;

/** 一張單字卡。保留完整例句中譯，讓答錯的人能看懂整句。 */
public class Word {
    private final String english;
    private final String meaning;
    private final String sentence;
    private final String translation;

    public Word(String english, String meaning, String sentence, String translation) {
        this.english = english;
        this.meaning = meaning;
        this.sentence = sentence;
        this.translation = translation;
    }

    public String english() { return english; }
    public String meaning() { return meaning; }
    public String sentence() { return sentence; }
    public String translation() { return translation; }

    public String hint() {
        return "開頭是 " + english.charAt(0) + "，共 " + english.length() + " 個字母";
    }

    public boolean matches(String answer) {
        return english.equalsIgnoreCase(answer.strip());
    }
}
