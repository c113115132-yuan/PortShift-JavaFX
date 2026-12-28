# 港邊實習生｜功能與程式對照

## 七個基本要求在哪裡看

從 [專案首頁](../README.md) 開始，下面的連結都指向同一份專案的程式或檔案。

| 要求 | 程式位置 | 在畫面上怎麼確認 |
| --- | --- | --- |
| 1. Java 手寫畫面 | [App.start](../src/main/java/tw/portshift/App.java#L32)、[page](../src/main/java/tw/portshift/App.java#L272) | 直接用 Java 建立 Scene、文字與按鈕。沒有 FXML 或 Scene Builder。 |
| 2. 至少兩種容器 | [harbor](../src/main/java/tw/portshift/App.java#L44)、[progress](../src/main/java/tw/portshift/App.java#L69) | BorderPane 左邊留著港景，右邊換頁。VBox 上下排、HBox 左右排、GridPane 排貨櫃。成績頁用 ScrollPane 捲動。 |
| 3. 至少三個事件元件 | [setup](../src/main/java/tw/portshift/App.java#L118)、[question](../src/main/java/tw/portshift/App.java#L160) | 點開始按鈕、勾提示 CheckBox、答案欄 TextField 按 Enter，三者分別控制開局、提示與判答。 |
| 4. 自訂類別與運算 | [Word](../src/main/java/tw/portshift/Word.java)、[Deck](../src/main/java/tw/portshift/Deck.java)、[Quiz](../src/main/java/tw/portshift/Quiz.java) | Word 存一張卡、提供提示並核對拼字。Deck 建立 16 張卡。Quiz 管抽題、答案與分數。 |
| 5. CSS 和圖片 | [style.css](../src/main/resources/tw/portshift/style.css)、[harbor.png](../src/main/resources/tw/portshift/harbor.png) | 左側港景從專案資源載入，按鈕、輸入框、提示、貨櫃顏色由 CSS 設定。 |
| 6. 錯誤處理 | [Quiz.start](../src/main/java/tw/portshift/Quiz.java#L20)、[submit](../src/main/java/tw/portshift/Quiz.java#L47)、[App.checkAnswer](../src/main/java/tw/portshift/App.java#L198) | 題數輸入 abc，或在單字欄輸入 123。程式攔下例外並顯示提示，可原地改正。 |
| 7. 完整專案 | [pom.xml](../pom.xml)、[nbactions.xml](../nbactions.xml)、[src](../src)、[.gitignore](../.gitignore) | NetBeans 開啟有 pom.xml 的資料夾。初次執行 Maven 會抓取 JavaFX，編譯產生的 target 已排除。 |

## 從第一題一路看到成績

1. **題目怎麼來？**　`Deck.all()` 建立 16 個 Word。拿旗津渡輪那題來說，四個欄位依序是 `ferry`、渡輪、留有空格的英文例句、整句中譯。暖身卡用完整句，正式題目先留空。
2. **為什麼不重複？**　想像先把 16 張紙卡洗牌，再拿最上面的 10 張。程式先複製題庫，呼叫 `Collections.shuffle`，接著用 `subList(0, count)` 取前幾張。不同輪可以遇到相同單字。
3. **怎麼記得作答到哪裡？**　答案清單原本是空的，大小是 0，對應第 1 題。答完第一題，大小變成 1，下一題就讀索引 1。左側只把編號加 1 給人看。
4. **按鈕為何能換功能？**　`checking` 一開始是 false，按鈕負責檢查答案。合法答案記下後變成 true，輸入框鎖住，再按一次只會換題或查看成績。這樣同一題不會重複得分。
5. **格式錯與拼錯差在哪？**　輸入 `123` 不符合英文單字格式，在資料寫入前就拒絕，題數不變。`trucz` 是合法英文字符組合，若正解是 `truck`，就記錄錯題並顯示完整正解。按「想不起來」會記成略過。
6. **分數怎麼算？**　`Math.round(100.0 * correct / size())` 先保留小數再四捨五入。12 題答對 8 題會得到 67 分。若先做整數除法 `8 / 12` 就只剩 0。
7. **為什麼只重練兩題？**　`retry()` 逐一比對答案和題目，把拼錯或略過的卡取出來，重新洗牌。原本的測驗保留在 `firstRound`。首輪 8/10 是 80 分，重練 2/2 是 100 分，兩個分數分開顯示。
8. **為什麼關掉視窗紀錄會消失？**　所有資料都在這次執行的 Java 物件裡。程式不寫入檔案，也沒有帳號、雲端成績或連線需求。按「重新出題」會清除這次的首輪與重練資料。

## 自己驗證

在專案根目錄開啟終端機。測試是一支獨立的 Java 主程式，第一行只做編譯。

macOS 或 Linux

```sh
mvn clean test-compile
java -cp target/classes:target/test-classes tw.portshift.QuizChecks
```

Windows PowerShell

```powershell
mvn clean test-compile
java -cp "target/classes;target/test-classes" tw.portshift.QuizChecks
```

[QuizChecks](../src/test/java/tw/portshift/QuizChecks.java) 成功會顯示 `PASS 75`，涵蓋資料格式、重複題目、數字範圍、作答驗證、計分及多輪重練。操作畫面請另看 [示範流程](DEMO.md)。
