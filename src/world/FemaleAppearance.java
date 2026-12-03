package world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;

public enum FemaleAppearance {
    LONG_WAVE(
            "긴 웨이브 헤어",
            new Color(42, 30, 26),
            new Color(248, 218, 194),
            new Color(220, 120, 135),
            true,
            true
    ),
    BOB_CUT(
            "단정 단발 + 안경",
            new Color(28, 30, 36),
            new Color(245, 214, 188),
            new Color(210, 105, 115),
            false,
            true
    ),
    PONYTAIL(
            "활기찬 포니테일",
            new Color(88, 52, 34),
            new Color(250, 222, 198),
            new Color(230, 115, 125),
            true,
            false
    ),
    LOW_BUN(
            "차분한 로우번",
            new Color(52, 46, 58),
            new Color(244, 210, 185),
            new Color(205, 98, 118),
            false,
            false
    );

    public final String label;
    public final Color hairColor;
    public final Color skinColor;
    public final Color lipColor;
    public final boolean hasLongHair;
    public final boolean wearsGlasses;

    FemaleAppearance(
            String label,
            Color hairColor,
            Color skinColor,
            Color lipColor,
            boolean hasLongHair,
            boolean wearsGlasses
    ) {
        this.label = label;
        this.hairColor = hairColor;
        this.skinColor = skinColor;
        this.lipColor = lipColor;
        this.hasLongHair = hasLongHair;
        this.wearsGlasses = wearsGlasses;
    }

    public void drawHead(Graphics2D g2, int cx, int cy, double scale) {
        int headW = (int) Math.round(50 * scale);
        int headH = (int) Math.round(54 * scale);
        int left = cx - headW / 2;
        int top = cy - headH / 2;

        if (hasLongHair) {
            g2.setColor(hairColor);
            int longW = (int) Math.round(headW * 1.24);
            int longH = (int) Math.round(headH * 1.38);
            g2.fillRoundRect(cx - longW / 2, top + (int) Math.round(6 * scale), longW, longH,
                    (int) Math.round(22 * scale), (int) Math.round(22 * scale));
        } else if (this == PONYTAIL) {
            g2.setColor(hairColor);
            int tailX = cx + (int) Math.round(20 * scale);
            int tailY = top + (int) Math.round(6 * scale);
            g2.fillOval(tailX, tailY, (int) Math.round(18 * scale), (int) Math.round(28 * scale));
        } else if (this == LOW_BUN) {
            g2.setColor(hairColor);
            g2.fillOval(cx - (int) Math.round(11 * scale), top - (int) Math.round(10 * scale),
                    (int) Math.round(22 * scale), (int) Math.round(16 * scale));
        }

        g2.setColor(skinColor);
        g2.fillOval(left, top, headW, headH);
        g2.setColor(new Color(65, 45, 40));
        g2.setStroke(new BasicStroke((float) Math.max(1.4, 1.3 * scale)));
        g2.drawOval(left, top, headW, headH);

        g2.setColor(hairColor);
        if (hasLongHair) {
            g2.fillArc(left - (int) Math.round(scale), top - (int) Math.round(4 * scale),
                    headW + (int) Math.round(2 * scale), (int) Math.round(28 * scale), 0, 180);
            g2.fillRoundRect(left - (int) Math.round(2 * scale), top + (int) Math.round(6 * scale),
                    (int) Math.round(10 * scale), (int) Math.round(34 * scale), 6, 6);
            g2.fillRoundRect(left + headW - (int) Math.round(8 * scale), top + (int) Math.round(6 * scale),
                    (int) Math.round(10 * scale), (int) Math.round(34 * scale), 6, 6);
        } else {
            g2.fillArc(left - (int) Math.round(2 * scale), top - (int) Math.round(4 * scale),
                    headW + (int) Math.round(4 * scale), (int) Math.round(34 * scale), 0, 180);
            g2.fillRoundRect(left - (int) Math.round(2 * scale), top + (int) Math.round(8 * scale),
                    (int) Math.round(10 * scale), (int) Math.round(24 * scale), 5, 5);
            g2.fillRoundRect(left + headW - (int) Math.round(8 * scale), top + (int) Math.round(8 * scale),
                    (int) Math.round(10 * scale), (int) Math.round(24 * scale), 5, 5);
        }

        int eyeY = top + (int) Math.round(24 * scale);
        int leftEyeX = cx - (int) Math.round(12 * scale);
        int rightEyeX = cx + (int) Math.round(7 * scale);
        int eyeSize = (int) Math.max(3, Math.round(4.5 * scale));

        g2.setColor(new Color(35, 25, 25));
        g2.fillOval(leftEyeX, eyeY, eyeSize, eyeSize);
        g2.fillOval(rightEyeX, eyeY, eyeSize, eyeSize);

        g2.setStroke(new BasicStroke((float) Math.max(1.2, 1.4 * scale)));
        g2.drawArc(leftEyeX - (int) Math.round(2 * scale), eyeY - (int) Math.round(5 * scale),
                (int) Math.round(8 * scale), (int) Math.round(5 * scale), 20, 140);
        g2.drawArc(rightEyeX - (int) Math.round(2 * scale), eyeY - (int) Math.round(5 * scale),
                (int) Math.round(8 * scale), (int) Math.round(5 * scale), 20, 140);

        if (wearsGlasses) {
            g2.setColor(new Color(140, 65, 75));
            g2.setStroke(new BasicStroke((float) Math.max(1.5, 1.6 * scale)));
            int gw = (int) Math.round(13 * scale);
            int gh = (int) Math.round(9 * scale);
            int gy = top + (int) Math.round(20 * scale);
            g2.drawRoundRect(cx - (int) Math.round(17 * scale), gy, gw, gh, 4, 4);
            g2.drawRoundRect(cx + (int) Math.round(4 * scale), gy, gw, gh, 4, 4);
            g2.drawLine(cx - (int) Math.round(4 * scale), gy + gh / 2, cx + (int) Math.round(4 * scale), gy + gh / 2);
        }

        g2.setColor(new Color(245, 145, 155, 110));
        g2.fillOval(cx - (int) Math.round(18 * scale), top + (int) Math.round(30 * scale),
                (int) Math.round(8 * scale), (int) Math.round(5 * scale));
        g2.fillOval(cx + (int) Math.round(10 * scale), top + (int) Math.round(30 * scale),
                (int) Math.round(8 * scale), (int) Math.round(5 * scale));

        g2.setColor(lipColor);
        g2.setStroke(new BasicStroke((float) Math.max(1.5, 1.8 * scale)));
        g2.drawArc(cx - (int) Math.round(7 * scale), top + (int) Math.round(35 * scale),
                (int) Math.round(14 * scale), (int) Math.round(7 * scale), 195, 150);
    }

    public void drawFullProfessorAtBoard(
            Graphics2D g2,
            int tx,
            int ty,
            double animTime,
            String profName,
            String courseName
    ) {
        g2.setColor(new Color(0, 0, 0, 105));
        g2.fillOval(tx - 38, ty + 186, 76, 16);

        g2.setColor(new Color(34, 48, 86));
        g2.fillRoundRect(tx - 30, ty + 48, 60, 86, 14, 14);
        g2.setColor(Color.WHITE);
        Polygon blouse = new Polygon(
                new int[]{tx - 10, tx + 10, tx},
                new int[]{ty + 48, ty + 48, ty + 78},
                3
        );
        g2.fill(blouse);
        g2.setColor(new Color(235, 115, 130));
        g2.fillOval(tx - 5, ty + 54, 10, 12);

        g2.setColor(new Color(32, 36, 46));
        g2.fillRoundRect(tx - 20, ty + 130, 16, 54, 6, 6);
        g2.fillRoundRect(tx + 4, ty + 130, 16, 54, 6, 6);

        int bob = (int) Math.round(Math.sin(animTime * 4.0) * 3);
        drawHead(g2, tx, ty + 22 + bob, 1.0);

        g2.setColor(new Color(245, 200, 105));
        g2.setStroke(new BasicStroke(3.0f));
        g2.drawLine(tx + 26, ty + 78 + bob, tx + 76, ty + 24 + bob);

        String displayCourse = (courseName == null || courseName.isBlank()) ? "신임 교수 강의" : courseName;
        String displayName = (profName == null || profName.isBlank()) ? "신임" : profName;
        drawSpeechBubble(g2, tx - 92, ty - 54 + bob, displayName + " 교수 · " + displayCourse + " 강의 중! 🎓");
    }

    private void drawSpeechBubble(Graphics2D g2, int bx, int by, String text) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        int bw = Math.max(115, g2.getFontMetrics().stringWidth(text) + 22);
        int clampedX = Math.max(545, Math.min(940 - bw, bx));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(clampedX, by, bw, 28, 10, 10);
        g2.setColor(new Color(30, 30, 35));
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawRoundRect(clampedX, by, bw, 28, 10, 10);
        g2.drawString(text, clampedX + 11, by + 18);
    }
}