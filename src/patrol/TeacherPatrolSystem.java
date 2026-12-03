package patrol;

import audio.SoundEngine;
import java.awt.*;

public class TeacherPatrolSystem {
    private ProfessorType selectedProf = ProfessorType.KIM_YONGMAN;
    private PatrolState state = PatrolState.WRITING_BOARD;
    private double timer = 0.0;
    private double nextTurnDelay = 5.5;
    private double warningDuration = 2.4;
    private double lookDuration = 2.0;
    private double turnGauge = 0.0;
    private double warningTickAccum = 0.0;

    private boolean caughtThisCycle = false;
    private boolean dodgedThisCycle = false;
    private int dodgeCount = 0;

    private String statusBanner = "";
    private double bannerTimer = 0.0;

    public void setSelectedProf(ProfessorType prof) {
        this.selectedProf = prof;
    }

    public ProfessorType getSelectedProf() {
        return selectedProf;
    }

    private double rollNextTurnDelay(double difficulty) {
        double base = (7.2 - difficulty * 1.4) + Math.random() * 2.2;
        return Math.max(2.6, base * selectedProf.delayFactor);
    }

    public void reset() {
        state = PatrolState.WRITING_BOARD;
        timer = 0.0;
        warningDuration = 2.4;
        lookDuration = 2.0;
        nextTurnDelay = rollNextTurnDelay(0.0);
        turnGauge = 0.0;
        warningTickAccum = 0.0;
        caughtThisCycle = false;
        dodgedThisCycle = false;
        dodgeCount = 0;
        statusBanner = "";
        bannerTimer = 0.0;
    }

    public void resetCycleKeepingScore() {
        state = PatrolState.WRITING_BOARD;
        timer = 0.0;
        warningDuration = 2.4;
        lookDuration = 2.0;
        nextTurnDelay = rollNextTurnDelay(0.0);
        turnGauge = 0.0;
        warningTickAccum = 0.0;
        caughtThisCycle = false;
        dodgedThisCycle = false;
        statusBanner = "";
        bannerTimer = 0.0;
    }

    public boolean update(double dt, boolean isDisguised, double difficulty) {
        boolean caughtGameOver = false;

        if (bannerTimer > 0) {
            bannerTimer -= dt;
            if (bannerTimer <= 0) {
                statusBanner = "";
            }
        }

        if (warningDuration <= 0.1) warningDuration = 1.5;
        if (lookDuration <= 0.1) lookDuration = 1.5;

        timer += dt;

        switch (state) {
            case WRITING_BOARD:
                turnGauge = 0.0;
                if (timer >= nextTurnDelay) {
                    state = PatrolState.ABOUT_TO_TURN;
                    timer = 0.0;
                    warningTickAccum = 0.0;
                    caughtThisCycle = false;
                    dodgedThisCycle = false;
                    warningDuration = Math.max(1.35, (3.1 - difficulty * 0.7) * selectedProf.warningFactor);
                    SoundEngine.playWarningTick();
                }
                break;

            case ABOUT_TO_TURN:
                turnGauge = Math.min(1.0, timer / warningDuration);
                warningTickAccum += dt;
                if (warningTickAccum >= 0.65) {
                    warningTickAccum = 0.0;
                    SoundEngine.playWarningTick();
                }

                if (timer >= warningDuration) {
                    state = PatrolState.LOOKING_BACK;
                    timer = 0.0;
                    turnGauge = 1.0;
                    lookDuration = Math.max(1.4, 1.9 + selectedProf.extraLookSec + Math.random() * 0.5);
                    SoundEngine.playTurnAroundAlert();
                }
                break;

            case LOOKING_BACK:
                turnGauge = 1.0;
                if (!isDisguised && !caughtThisCycle) {
                    caughtThisCycle = true;
                    caughtGameOver = true;
                    statusBanner = "[CAUGHT!] " + selectedProf.name + " spotted you!";
                    bannerTimer = 4.0;
                    SoundEngine.playCaught();
                } else if (isDisguised && !caughtThisCycle && !dodgedThisCycle) {
                    dodgedThisCycle = true;
                    dodgeCount++;
                    statusBanner = "[SAFE] " + selectedProf.name + " turned back to board! [B]";
                    bannerTimer = 2.8;
                }

                if (timer >= lookDuration) {
                    state = PatrolState.WRITING_BOARD;
                    timer = 0.0;
                    turnGauge = 0.0;
                    caughtThisCycle = false;
                    dodgedThisCycle = false;
                    nextTurnDelay = rollNextTurnDelay(difficulty);
                }
                break;
        }

        return caughtGameOver;
    }

    public void drawTeacherAtBoard(Graphics2D g2, int tx, int ty, boolean isDisguised, double animTime) {
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fillOval(tx - 34, ty + 186, 68, 15);

        g2.setColor(new Color(38, 44, 56));
        g2.fillRoundRect(tx - 22, ty + 130, 18, 54, 6, 6);
        g2.fillRoundRect(tx + 4, ty + 130, 18, 54, 6, 6);
        g2.setColor(new Color(25, 25, 28));
        g2.fillRoundRect(tx - 24, ty + 178, 22, 10, 4, 4);
        g2.fillRoundRect(tx + 2, ty + 178, 22, 10, 4, 4);

        g2.setColor(selectedProf.coatColor);
        g2.fillRoundRect(tx - 30, ty + 48, 60, 88, 14, 14);

        if (state == PatrolState.WRITING_BOARD) {
            int writeWave = (int) Math.round(Math.sin(animTime * 8.0) * 8);
            g2.setColor(selectedProf.coatColor);
            g2.fillRoundRect(tx + 24, ty + 32 + writeWave, 14, 54, 7, 7);
            g2.setColor(new Color(242, 208, 178));
            g2.fillOval(tx + 25, ty + 24 + writeWave, 12, 12);
            g2.setColor(Color.WHITE);
            g2.fillRect(tx + 30, ty + 18 + writeWave, 4, 10);

            g2.setColor(selectedProf.hairColor);
            g2.fillOval(tx - 26, ty - 6, 52, 56);
            if (selectedProf.slickBackHair) {
                g2.fillRoundRect(tx - 24, ty + 2, 48, 24, 10, 10);
            }
            g2.setColor(new Color(235, 198, 168));
            g2.fillRect(tx - 10, ty + 44, 20, 8);

            drawSpeechBubble(g2, tx - 56, ty - 48, "판서 중... (안전)");
        } else if (state == PatrolState.ABOUT_TO_TURN) {
            int twitch = (int) Math.round(Math.sin(animTime * 22.0) * 3);
            g2.setColor(selectedProf.coatColor);
            g2.fillRoundRect(tx + 22, ty + 46, 14, 56, 7, 7);

            g2.setColor(selectedProf.hairColor);
            g2.fillOval(tx - 26 + twitch, ty - 6, 52, 56);
            g2.setColor(new Color(242, 208, 178));
            g2.fillArc(tx - 24 + twitch, ty - 4, 48, 52, 160, 180);

            if (selectedProf.wearsGlasses) {
                g2.setColor(selectedProf.glassesColor);
                g2.setStroke(new BasicStroke(Math.max(2.0f, selectedProf.glassesThickness)));
                g2.drawRect(tx - 20 + twitch, ty + 15, 13, 10);
            }
            g2.setColor(Color.BLACK);
            g2.fillOval(tx - 16 + twitch, ty + 18, 4, 4);

            drawSpeechBubble(g2, tx - 65, ty - 50, "음? 뒷자리 소리?!");
        } else {
            g2.setColor(selectedProf.tieColor);
            Polygon tie = new Polygon(
                    new int[]{tx - 4, tx + 4, tx + 6, tx, tx - 6},
                    new int[]{ty + 50, ty + 50, ty + 88, ty + 102, ty + 88},
                    5
            );
            g2.fill(tie);

            g2.setColor(selectedProf.coatColor);
            g2.fillRoundRect(tx - 42, ty + 54, 14, 60, 7, 7);
            g2.fillRoundRect(tx + 28, ty + 54, 14, 60, 7, 7);

            drawProfessorHead(g2, tx, ty + 22, 1.0, !isDisguised);

            if (isDisguised) {
                drawSpeechBubble(g2, tx - 65, ty - 50, "공부 잘 하고 있군 👍");
            } else {
                drawSpeechBubble(g2, tx - 65, ty - 50, "거기 핸드폰 뭐야?!");
            }
        }
    }

    public void drawProfessorFaceCloseUp(Graphics2D g2, int canvasWidth, int canvasHeight, double animTime) {
        g2.setColor(new Color(12, 6, 8, 232));
        g2.fillRect(0, 0, canvasWidth, canvasHeight);

        int pulse = (int) Math.round(Math.sin(animTime * 10.0) * 14);
        g2.setColor(new Color(220, 45, 55, 65));
        g2.fillOval(canvasWidth / 2 - 210 - pulse, canvasHeight / 2 - 235 - pulse, 420 + pulse * 2, 420 + pulse * 2);

        double shakeX = Math.sin(animTime * 38.0) * 5.0;
        double shakeY = Math.cos(animTime * 31.0) * 4.0;
        int cx = (int) Math.round(canvasWidth / 2.0 + shakeX);
        int cy = (int) Math.round(canvasHeight / 2.0 - 55 + shakeY);

        drawProfessorHead(g2, cx, cy, 4.4, true);

        g2.setFont(new Font("Monospaced", Font.BOLD, 28));
        g2.setColor(new Color(255, 95, 95));
        String title = "CAUGHT BY " + selectedProf.name.toUpperCase() + "!";
        int titleW = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (canvasWidth - titleW) / 2, 92);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        String quote = selectedProf.caughtQuote;
        int quoteW = g2.getFontMetrics().stringWidth(quote);
        g2.drawString(quote, (canvasWidth - quoteW) / 2, cy + 155);
    }

    public void drawProfessorHead(Graphics2D g2, int cx, int cy, double scale, boolean angry) {
        int headW = (int) Math.round(52 * scale);
        int headH = (int) Math.round(56 * scale);
        int left = cx - headW / 2;
        int top = cy - headH / 2;

        g2.setColor(new Color(242, 208, 178));
        g2.fillOval(left, top, headW, headH);
        g2.setColor(new Color(50, 40, 35));
        g2.setStroke(new BasicStroke((float) Math.max(1.5, 1.4 * scale)));
        g2.drawOval(left, top, headW, headH);

        g2.setColor(selectedProf.hairColor);
        if (selectedProf.slickBackHair) {
            g2.fillArc(left - (int) Math.round(scale), top - (int) Math.round(5 * scale),
                    headW + (int) Math.round(2 * scale), (int) Math.round(24 * scale), 0, 180);
            g2.fillRoundRect(left - (int) Math.round(scale), top + (int) Math.round(4 * scale),
                    (int) Math.round(11 * scale), (int) Math.round(18 * scale), 6, 6);
            g2.fillRoundRect(left + headW - (int) Math.round(10 * scale), top + (int) Math.round(4 * scale),
                    (int) Math.round(11 * scale), (int) Math.round(18 * scale), 6, 6);
            g2.setStroke(new BasicStroke((float) Math.max(1.2, 1.2 * scale)));
            g2.drawArc(cx - (int) Math.round(10 * scale), top - (int) Math.round(2 * scale),
                    (int) Math.round(20 * scale), (int) Math.round(16 * scale), 20, 140);
        } else {
            g2.fillArc(left - (int) Math.round(scale), top - (int) Math.round(4 * scale),
                    headW + (int) Math.round(2 * scale), (int) Math.round(32 * scale), 0, 180);
        }

        int glassW = (int) Math.round(15 * scale);
        int glassH = (int) Math.round(11 * scale);
        int leftGlassX = cx - (int) Math.round(19 * scale);
        int rightGlassX = cx + (int) Math.round(4 * scale);
        int glassY = top + (int) Math.round(20 * scale);

        if (selectedProf.wearsGlasses) {
            g2.setColor(selectedProf.glassesColor);
            g2.setStroke(new BasicStroke((float) Math.max(2.0, selectedProf.glassesThickness * scale * 0.65)));
            g2.drawRect(leftGlassX, glassY, glassW, glassH);
            g2.drawRect(rightGlassX, glassY, glassW, glassH);
            g2.drawLine(leftGlassX + glassW, glassY + glassH / 2, rightGlassX, glassY + glassH / 2);
        }

        int pupilSize = (int) Math.max(4, Math.round(4.5 * scale));
        g2.setColor(angry ? new Color(210, 30, 35) : new Color(25, 25, 25));
        g2.fillOval(leftGlassX + glassW / 2 - pupilSize / 2, glassY + glassH / 2 - pupilSize / 2, pupilSize, pupilSize);
        g2.fillOval(rightGlassX + glassW / 2 - pupilSize / 2, glassY + glassH / 2 - pupilSize / 2, pupilSize, pupilSize);

        g2.setStroke(new BasicStroke((float) Math.max(2.0, 2.2 * scale)));
        g2.setColor(new Color(35, 30, 30));
        if (angry) {
            g2.drawLine(leftGlassX, glassY - (int) Math.round(5 * scale),
                    leftGlassX + glassW, glassY - (int) Math.round(2 * scale));
            g2.drawLine(rightGlassX + glassW, glassY - (int) Math.round(5 * scale),
                    rightGlassX, glassY - (int) Math.round(2 * scale));
        } else {
            g2.drawLine(leftGlassX, glassY - (int) Math.round(4 * scale),
                    leftGlassX + glassW, glassY - (int) Math.round(4 * scale));
            g2.drawLine(rightGlassX, glassY - (int) Math.round(4 * scale),
                    rightGlassX + glassW, glassY - (int) Math.round(4 * scale));
        }

        int mouthY = top + (int) Math.round(41 * scale);
        int mouthW = (int) Math.round(16 * scale);
        if (angry) {
            g2.setColor(new Color(145, 30, 35));
            g2.fillArc(cx - mouthW / 2, mouthY, mouthW, (int) Math.round(11 * scale), 0, 180);
        } else {
            g2.drawArc(cx - mouthW / 2, mouthY - (int) Math.round(3 * scale), mouthW, (int) Math.round(8 * scale), 190, 160);
        }
    }

    private void drawSpeechBubble(Graphics2D g2, int bx, int by, String text) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        int bw = Math.max(108, g2.getFontMetrics().stringWidth(text) + 22);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(bx, by, bw, 28, 10, 10);
        g2.setColor(new Color(30, 30, 35));
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawRoundRect(bx, by, bw, 28, 10, 10);
        g2.drawString(text, bx + 11, by + 18);
    }

    public PatrolState getState() { return state; }
    public double getTurnGauge() { return turnGauge; }
    public int getDodgeCount() { return dodgeCount; }
    public String getStatusBanner() { return statusBanner; }
}