# 港邊實習生｜高雄港物流英語單字測驗

「開往旗津的渡輪十分鐘後出發。」看到 `The ___ to Cijin leaves in ten minutes.`，你會填什麼？

這個 JavaFX 小程式給想熟悉港口用語的同學練拼字。每題是一個貨櫃，答對就放行，拼錯或想不起來的單字留到最後再練。

## 操作影片

**[觀看操作示範（Google Drive，1 分 40 秒）](https://drive.google.com/file/d/1v2169R2iBbQijTRsl-VnJXu5DiXWepMt/view)**　·　[下載 MP4](https://raw.githubusercontent.com/c113115132-yuan/PortShift-JavaFX/main/docs/demo.mp4)　·　[分段操作與單字表](docs/DEMO.md)

影片有中文字幕，沒有旁白。想看輸入防呆可從 00:08 開始，01:15 起能看到錯題清單和重練結果。

## 執行畫面

![暖身卡顯示旗津渡輪的例句，左側貨櫃顯示預計作答的題數](screenshots/main.png)

| 正常測驗結束，列出拼錯與略過的單字 | 題數輸入 abc，留在原頁提醒修改 |
| --- | --- |
| ![首輪答對八題，列出卡車與貨物兩題](screenshots/results.png) | ![題數輸入錯誤，提醒改成整數](screenshots/error.png) |
| 補上正確拼字和整句中譯 | 重練的兩題都答對，保留首輪 80 分 |
| ![將 trucz 訂正成 truck](screenshots/wrong.png) | ![重練兩題全對，另列首輪分數](screenshots/retry.png) |

## 功能

- **暖身與出題**　按「換一張」複習例句。從 16 個單字隨機抽出 10～16 題，同一輪不重複。
- **看例句拼字**　輸入英文後按 Enter 或「確認答案」。勾選[需要提示](screenshots/hint.png)能看首字母和長度，不扣分。答案不分大小寫，頭尾空白會自動去掉。
- **輸入防呆**　題數需為 10～16 的整數。答案限 1～32 個英文字母。[誤填數字](screenshots/invalid.png)能重填，不會消耗題目。有效拼字送出後會立即顯示正解和翻譯。
- **查看成績**　答對題數除以總題數，再乘以 100，四捨五入到整數。按「想不起來」會顯示答案，該題仍算在總題數內，列入錯題。
- **只練錯題**　每次只抽上一輪沒答對的字。首輪、重練分數分開顯示。全部答對後，重練按鈕會停用。按「重新出題」或關閉視窗就會清除這次紀錄。

## 如何執行

1. 準備 JDK 17 以上和支援 Maven 的 Apache NetBeans。本專案使用 JavaFX 21.0.9。
2. 在 GitHub 按 **Code → Download ZIP**，先解壓縮。在 NetBeans 選 **File → Open Project**，選到能看到 `pom.xml` 的資料夾。
3. 在專案名稱上按右鍵選 **Run**。第一次執行需連網讓 Maven 下載套件，看到旗津渡輪暖身卡就能開始。

已安裝 Maven 時，也可在含有 `pom.xml` 的資料夾執行下列指令。

```sh
mvn clean javafx:run
```

## 程式架構

| 檔案 | 負責的工作 |
| --- | --- |
| [App.java](src/main/java/tw/portshift/App.java) | 用 Java 建立視窗、顯示進度，處理按鈕、核取方塊和 Enter 事件。 |
| [Word.java](src/main/java/tw/portshift/Word.java) | 存一張卡的中英文內容，產生提示並比對答案。 |
| [Deck.java](src/main/java/tw/portshift/Deck.java) | 收錄 16 張單字卡與例句。 |
| [Quiz.java](src/main/java/tw/portshift/Quiz.java) | 洗牌抽題、驗證輸入、記錄答案、計分與整理錯題。 |
| [style.css](src/main/resources/tw/portshift/style.css) 和 [harbor.png](src/main/resources/tw/portshift/harbor.png) | 設定字體、顏色、按鈕狀態和港景插圖。 |

[七項基本要求與程式位置、測試方法](docs/GUIDE.md)　·　[開發紀錄與 AI 協作說明](docs/AI.md)

## 作者

資管系三年級・謝宇安
