package tw.portshift;

import java.util.List;

/** 每題依序放英文單字、中文意思、挖空例句和完整中譯。 */
public final class Deck {
    private Deck() {}

    public static List<Word> all() {
        return List.of(
            new Word("container", "貨櫃",
                "Please load the ___ onto the ship.",
                "請將貨櫃裝上船。"),
            new Word("berth", "泊位",
                "The ship is waiting for a free ___.",
                "這艘船正在等空的泊位。"),
            new Word("ferry", "渡輪",
                "The ___ to Cijin leaves in ten minutes.",
                "開往旗津的渡輪十分鐘後出發。"),
            new Word("customs", "海關",
                "The shipment just cleared ___.",
                "這批貨剛通過海關。"),
            new Word("seal", "封條",
                "Write down the number on the ___.",
                "記下封條上的編號。"),
            new Word("pallet", "棧板",
                "Stack the boxes on a wooden ___.",
                "把紙箱疊在木棧板上。"),
            new Word("crane", "起重機",
                "The ___ lifted the steel beams onto the ship.",
                "起重機把鋼梁吊上船。"),
            new Word("forklift", "堆高機",
                "Use the ___ to move these crates indoors.",
                "用堆高機把這些木箱搬進室內。"),
            new Word("warehouse", "倉庫",
                "Our ___ in Qianzhen is nearly full.",
                "我們在前鎮的倉庫快滿了。"),
            new Word("manifest", "艙單",
                "Two items are missing from the ___.",
                "艙單上漏列了兩項貨品。"),
            new Word("invoice", "發票",
                "The unit price on this ___ is wrong.",
                "這張發票上的單價有誤。"),
            new Word("tugboat", "拖船",
                "A ___ helped the ship turn around.",
                "一艘拖船協助大船掉頭。"),
            new Word("anchor", "錨",
                "The ship dropped ___ outside the port.",
                "這艘船在港外下錨。"),
            new Word("cargo", "貨物",
                "Keep the ___ dry during unloading.",
                "卸貨時要讓貨物保持乾燥。"),
            new Word("tide", "潮汐",
                "Check the ___ table before departure.",
                "出港前先查潮汐表。"),
            new Word("truck", "卡車",
                "The ___ driver is waiting at Gate 3.",
                "卡車司機正在三號門等候。")
        );
    }
}
