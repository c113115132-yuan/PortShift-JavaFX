package tw.portshift;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/** 左邊的港景與貨櫃保留在原位，右邊依序顯示設定、題目或成績。 */
public class App extends Application {
    private final BorderPane root = new BorderPane();
    private final VBox dock = new VBox(12);
    private Quiz quiz;
    private Quiz firstRound;
    private final java.util.List<Word> cards = Deck.all();
    private int lastCount = 10;
    private boolean checking;
    private TextField input;
    private Label message;
    private Label example;
    private int cardIndex = 2;  // 第一張從旗津渡輪開始。
    private Button submit;
    private Button skip;
    private CheckBox hint;

    @Override
    public void start(Stage stage) {
        root.setLeft(harbor());
        setup();
        Scene scene = new Scene(root, 1180, 760);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setTitle("港邊實習生  /  PORT SHIFT");
        stage.setScene(scene);
        stage.setMinWidth(1020);
        stage.setMinHeight(700);
        stage.show();
    }

    private VBox harbor() {
        SVGPath ship = new SVGPath();
        ship.setContent("M0 17 L40 17 L33 27 H7 Z M6 7 H15 V15 H6 Z M17 7 H26 V15 H17 Z "
                + "M28 7 H35 V15 H28 Z M17 0 H26 V5 H17 Z M5 30 H35 V33 H5 Z");
        ship.getStyleClass().add("ship");
        HBox brand = row(13, ship, label("港邊實習生", "brand"), spacer(), label("PORT  SHIFT", "mark"));
        brand.setPadding(new Insets(22, 30, 22, 30));
        ImageView art = new ImageView(new Image(getClass().getResource("harbor.png").toExternalForm()));
        art.setPreserveRatio(true);
        art.setSmooth(true);
        art.setAccessibleText("高雄港的貨櫃船、橋式起重機和拖船");
        VBox left = new VBox(brand, art, dock);
        left.getStyleClass().add("harbor");
        left.prefWidthProperty().bind(root.widthProperty().multiply(0.475));
        left.setMinWidth(0);
        art.fitWidthProperty().bind(left.widthProperty());
        art.fitHeightProperty().bind(root.heightProperty().subtract(291));
        left.setAlignment(Pos.CENTER);
        dock.setPadding(new Insets(16, 30, 19, 30));
        dock.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(dock, Priority.ALWAYS);
        return left;
    }

    // 每格代表一道題。上面有編號，下面另列數字，避免只靠顏色判讀。
    private void progress(int count) {
        dock.getChildren().clear();
        int done = quiz == null ? 0 : quiz.done();
        int right = quiz == null ? 0 : quiz.correct();
        String title = quiz == null ? "本班貨櫃" : (quiz == firstRound ? "放行進度" : "錯題重練");
        dock.getChildren().add(row(8, label(title, "dockTitle"), spacer(),
                label(done + "  /  " + count, "mark")));
        GridPane boxes = new GridPane();
        boxes.setHgap(6);
        boxes.setVgap(6);
        int columns = Math.max(4, (count + 1) / 2);
        for (int j = 0; j < columns; j++) {
            ColumnConstraints size = new ColumnConstraints();
            size.setPercentWidth(100.0 / columns);
            boxes.getColumnConstraints().add(size);
        }
        for (int i = 0; i < count; i++) {
            String state = "waiting";
            if (i < done) state = quiz.passed(i) ? "passed" : "missed";
            else if (i == done && quiz != null && !checking) state = "current";
            Label cargo = label(String.format("%02d", i + 1), "container");
            cargo.getStyleClass().add(state);
            cargo.setMaxWidth(Double.MAX_VALUE);
            boxes.add(cargo, i % columns, i / columns);
        }
        dock.getChildren().addAll(boxes, row(14, label("放行  " + right, "teal"),
                label("待複習  " + (done - right), "orange"), spacer(),
                label("未作答  " + (count - done), "light")));
    }

    private VBox warmUp() {
        Label word = label("", "key");
        Label line = label("", "sample");
        line.setWrapText(true);
        Runnable showCard = () -> {
            Word current = cards.get(cardIndex);
            word.setText(current.english() + "   " + current.meaning());
            line.setText(current.sentence().replace("___", current.english()));
        };
        Button next = button("換一張  →", "small", "card", () -> {
            cardIndex = (cardIndex + 1) % cards.size();
            showCard.run();
        });
        showCard.run();
        VBox card = new VBox(7, row(10, label("暖身單字", "note"), spacer(), next), word, line);
        card.getStyleClass().add("card");
        return card;
    }

    private void setup() {
        quiz = null;
        firstRound = null;
        progress(lastCount);
        VBox page = page("01    /    SHIFT BRIEF", "高雄港物流英語", "單字測驗");
        Label intro = label("看中文和港區工作例句，填入英文單字。答對放行一個貨櫃，下班前再把錯題練一遍。", "intro");
        intro.setWrapText(true);
        TextField count = field("count", "10");
        count.setText(String.valueOf(lastCount));
        count.setPrefWidth(90);
        count.setAlignment(Pos.CENTER);
        Label warning = label("", "error");
        warning.setMinHeight(26);
        Runnable begin = () -> {
            try {
                quiz = Quiz.start(count.getText());
                firstRound = quiz;
                lastCount = quiz.size();
                question();
            } catch (IllegalArgumentException ex) {
                warning.setText(ex.getMessage());
                count.requestFocus();
                count.selectAll();
            }
        };
        count.setOnAction(e -> begin.run());
        count.textProperty().addListener((obs, before, after) -> {
            warning.setText("");
            if (after.matches("1[0-6]")) progress(Integer.parseInt(after));
        });
        HBox choice = row(12, count, label("題", "body"), spacer(),
                button("10 題", "soft", "ten", () -> count.setText("10")),
                button("全部 16 題", "soft", "all", () -> count.setText("16")));
        VBox settings = new VBox(9, label("這一輪想練幾題？", "subheading"), choice, warning);
        Button start = button("開始測驗    →", "primary", "start", begin);
        start.setMaxWidth(Double.MAX_VALUE);
        page.getChildren().addAll(intro, gap(), warmUp(), gap(), settings, start,
                label("16 個單字隨機抽題   /   每輪不重複   /   不限時間", "note"));
        root.setCenter(page);
        start.requestFocus();
    }

    private void question() {
        checking = false;
        progress(quiz.size());
        Word word = quiz.word(quiz.done());
        String kind = firstRound == quiz ? "02    /    ON DUTY" : "04    /    RETRY";
        VBox page = page(kind, word.meaning(), "第 " + (quiz.done() + 1) + " 題，共 " + quiz.size() + " 題");
        example = label(word.sentence().replace("___", "______"), "example");
        example.setWrapText(true);
        Label clue = label("", "note");
        hint = new CheckBox("需要提示");
        hint.setId("hint");
        hint.setOnAction(e -> clue.setText(hint.isSelected() ? word.hint() : ""));
        input = field("answer", "輸入英文單字");
        input.setOnAction(e -> proceed());
        submit = button("確認答案    ↵", "primary", "submit", this::proceed);
        submit.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(submit, Priority.ALWAYS);
        skip = button("想不起來", "soft", "skip", () -> checkAnswer(true));
        message = label("大小寫都可以。按 Enter 送出答案。", "notice");
        message.setId("message");
        message.setWrapText(true);
        message.setMinHeight(95);
        message.setMaxWidth(Double.MAX_VALUE);
        VBox ticket = new VBox(12, label("港區工作例句", "note"), example);
        ticket.getStyleClass().add("card");
        page.getChildren().addAll(gap(), ticket, gap(), row(10, hint, spacer(), clue), input, message,
                row(12, skip, submit));
        root.setCenter(page);
        input.requestFocus();
    }

    // 同一個按鈕有兩個階段。顯示正解時再按一次，只換題，不重複計分。
    private void proceed() {
        if (!checking) checkAnswer(false);
        else if (quiz.finished()) results();
        else question();
    }

    private void checkAnswer(boolean giveUp) {
        if (checking) return;
        Word word = quiz.word(quiz.done());
        try {
            boolean ok = quiz.submit(input.getText(), giveUp);
            checking = true;
            input.setEditable(false);
            hint.setDisable(true);
            skip.setDisable(true);
            progress(quiz.size());
            example.setText(word.sentence().replace("___", word.english()));
            String verdict = ok ? "答對了，放行！  " : "這題留著複習。正解是 ";
            message.setText(verdict + word.english() + "\n" + word.translation());
            message.getStyleClass().setAll("label", "notice", ok ? "good" : "review");
            submit.setText(quiz.finished() ? "查看成績    →" : "下一題    →");
            submit.requestFocus();
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage() + "\n不確定的話，可以勾提示或按「想不起來」。");
            message.getStyleClass().setAll("label", "notice", "review");
            input.requestFocus();
            input.selectAll();
        }
    }

    private void results() {
        boolean perfect = quiz.correct() == quiz.size();
        String heading = quiz == firstRound ? "本次成績" : "重練成績";
        VBox page = page("03    /    SHIFT REPORT", quiz.score() + " 分", heading);
        String summary = "答對 " + quiz.correct() + " / " + quiz.size() + " 題";
        if (quiz != firstRound) summary += "     首輪 " + firstRound.score() + " 分";
        Label total = label(summary, "subheading");
        total.setId("score");
        VBox list = new VBox(10);
        if (perfect) {
            Label done = label("全部放行！\n這一輪沒有要補練的單字。", "notice");
            done.getStyleClass().add("good");
            done.setMaxWidth(Double.MAX_VALUE);
            list.getChildren().add(done);
        } else {
            for (int i = 0; i < quiz.size(); i++) {
                if (quiz.passed(i)) continue;
                Word word = quiz.word(i);
                String given = quiz.answer(i).isEmpty() ? "略過" : quiz.answer(i);
                Label typed = label("你的答案    " + given, "mistake");
                typed.setWrapText(true);
                HBox key = row(10, label(word.meaning(), "body"), spacer(), label(word.english(), "key"));
                VBox item = new VBox(4, key, typed, label(word.translation(), "note"));
                item.getStyleClass().add("item");
                list.getChildren().add(item);
            }
        }
        list.setPadding(new Insets(0, 9, 0, 0));
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinHeight(105);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        Button retry = button("只練錯題    →", "primary", "retry", () -> {
            quiz = quiz.retry();
            question();
        });
        retry.setDisable(perfect);
        Button again = button("重新出題", perfect ? "primary" : "soft", "again", this::setup);
        HBox.setHgrow(again, Priority.ALWAYS);
        HBox.setHgrow(retry, Priority.ALWAYS);
        retry.setMaxWidth(Double.MAX_VALUE);
        again.setMaxWidth(Double.MAX_VALUE);
        page.getChildren().addAll(total, new Separator(), label("錯題清單", "subheading"), scroll,
                row(12, again, retry));
        root.setCenter(page);
        if (perfect) again.requestFocus();
        else retry.requestFocus();
    }

    private VBox page(String section, String title, String subtitle) {
        HBox header = row(10, label(section, "rubric"), spacer(), label("TW   /   KHH", "location"));
        HBox heading = row(14, label(title, "title"), spacer(), label(subtitle, "badge"));
        VBox box = new VBox(17, header, new Separator(), heading);
        box.getStyleClass().add("page");
        box.setMinWidth(0);
        return box;
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private TextField field(String id, String placeholder) {
        TextField field = new TextField();
        field.setId(id);
        field.setPromptText(placeholder);
        return field;
    }

    private Button button(String text, String style, String id, Runnable action) {
        Button button = new Button(text);
        button.setId(id);
        button.getStyleClass().add(style);
        button.setOnAction(e -> action.run());
        return button;
    }

    private HBox row(int space, javafx.scene.Node... nodes) {
        HBox row = new HBox(space, nodes);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Region spacer() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    private Region gap() {
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        return space;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
