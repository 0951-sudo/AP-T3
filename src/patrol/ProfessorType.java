package patrol;

import java.awt.Color;

public enum ProfessorType {
    KIM_YONGMAN(
            1,
            "쉬움",
            3000.0,
            "김용만 교수님",
            "[1단계 · 쉬움] 컴퓨터그래픽디자인",
            "컴퓨터그래픽디자인",
            "Affine Transform / Canvas 2D / Color",
            "g2.drawRoundRect(x, y, w, h, arcW, arcH);",
            new Color(85, 68, 110),
            new Color(30, 28, 32),
            new Color(55, 145, 185),
            1.45,
            1.40,
            -0.55,
            false,
            true,
            new Color(18, 18, 20),
            4.2f,
            "\"컴퓨터그래픽디자인 수업 화면이 왜 그래?\""
    ),
    KIM_YEONJUN(
            2,
            "중간",
            6700.0,
            "김연준 교수님",
            "[2단계 · 중간] 자료구조및알고리즘",
            "자료구조및알고리즘",
            "O(log N) binarySearch / Tree / Heap",
            "Queue<Node> bfs = new LinkedList<>();",
            new Color(65, 88, 120),
            new Color(34, 36, 42),
            new Color(175, 55, 65),
            1.15,
            1.15,
            -0.20,
            true,
            true,
            new Color(155, 162, 172),
            2.4f,
            "\"자료구조및알고리즘 시간에 지금 뭐 하는 거야?!\""
    ),
    MOON_JIYOUNG(
            3,
            "어려움",
            9000.0,
            "문지영 교수님",
            "[3단계 · 어려움] 고급프로그래밍",
            "고급프로그래밍",
            "interface Collidable { void onLand(); }",
            "Thread t = new Thread(this); t.start();",
            new Color(74, 112, 92),
            new Color(45, 36, 42),
            new Color(210, 145, 55),
            0.95,
            0.95,
            0.25,
            false,
            false,
            new Color(60, 65, 72),
            2.0f,
            "\"고급프로그래밍 시간에 딴 화면 띄우면 안 되죠!\""
    );

    public final int stageNumber;
    public final String difficultyLabel;
    public final double targetAltitude;
    public final String name;
    public final String trait;
    public final String boardTitle;
    public final String boardLine1;
    public final String boardLine2;
    public final Color coatColor;
    public final Color hairColor;
    public final Color tieColor;
    public final double delayFactor;
    public final double warningFactor;
    public final double extraLookSec;
    public final boolean slickBackHair;
    public final boolean wearsGlasses;
    public final Color glassesColor;
    public final float glassesThickness;
    public final String caughtQuote;

    ProfessorType(
            int stageNumber,
            String difficultyLabel,
            double targetAltitude,
            String name,
            String trait,
            String boardTitle,
            String boardLine1,
            String boardLine2,
            Color coatColor,
            Color hairColor,
            Color tieColor,
            double delayFactor,
            double warningFactor,
            double extraLookSec,
            boolean slickBackHair,
            boolean wearsGlasses,
            Color glassesColor,
            float glassesThickness,
            String caughtQuote
    ) {
        this.stageNumber = stageNumber;
        this.difficultyLabel = difficultyLabel;
        this.targetAltitude = targetAltitude;
        this.name = name;
        this.trait = trait;
        this.boardTitle = boardTitle;
        this.boardLine1 = boardLine1;
        this.boardLine2 = boardLine2;
        this.coatColor = coatColor;
        this.hairColor = hairColor;
        this.tieColor = tieColor;
        this.delayFactor = delayFactor;
        this.warningFactor = warningFactor;
        this.extraLookSec = extraLookSec;
        this.slickBackHair = slickBackHair;
        this.wearsGlasses = wearsGlasses;
        this.glassesColor = glassesColor;
        this.glassesThickness = glassesThickness;
        this.caughtQuote = caughtQuote;
    }
}