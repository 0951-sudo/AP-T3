package patrol;

import audio.SoundEngine;
import java.awt.*;

/**
 * 교수님 순찰 시스템 (2단계)
 *  - 순찰 스레드: 판서 → sleep → 경고 → sleep → 뒤돌아봄 → sleep → 다시 판서 ... 반복
 *  - 게임 루프(팀원 코드)는 매 프레임 update()를 불러서 "들켰는지"만 확인
 *  - 두 스레드가 state를 같이 쓰니까 synchronized로 보호
 *
 * ※ 팀원 코드가 부르는 메서드 이름(update, reset, getState ...)은 절대 바꾸지 마세요.
 *
 * 표시 규칙
 *   ____ / TODO        : 직접 작성 (수업에서 배운 부분)
 *   // [LLM 작성]       : 배운 문법이지만 분량 때문에 미리 채운 부분
 *   // 배우지 않은 부분  : 수업에서 배우지 않은 부분
 */

// TODO 1: 이 클래스가 스레드로 실행될 수 있게 인터페이스를 구현하세요.
//   (힌트: 13주차. 스레드가 할 일을 run()에 적는 인터페이스. JPanel처럼 이미 상속받는 게 없어도 이 방식을 써요.)
public class TeacherPatrolSystem implements Runnable {

    // ── 필드 ── [LLM 작성] ──────────────────────────────────
    private ProfessorType selectedProf = ProfessorType.KIM_YONGMAN;   // 화면용 정보 (팀원 코드가 사용)
    private PatrolState state = PatrolState.WRITING_BOARD;           // 지금 상태
    private Thread patrolThread;                                      // 순찰 스레드

    private long stateStartTime = 0;     // 지금 상태가 시작된 시각 (ms)
    private long stateDuration = 1;      // 지금 상태가 이어질 시간 (ms)

    private PatrolState lastSeenState = PatrolState.WRITING_BOARD;   // update()가 마지막으로 본 상태
    private double warningTickAccum = 0.0;                           // 경고음 간격 재기

    private boolean caughtThisCycle = false;
    private boolean dodgedThisCycle = false;
    private int dodgeCount = 0;

    private String statusBanner = "";
    private double bannerTimer = 0.0;

    // ── 교수님 선택 ── [LLM 작성] ───────────────────────────
    public void setSelectedProf(ProfessorType prof) {
        this.selectedProf = prof;
    }

    public ProfessorType getSelectedProf() {
        return selectedProf;
    }

    // 지금 교수님의 Professor 객체 꺼내기 (순찰 시간 + 이름)
    // stageNumber는 1, 2, 3인데 배열 번호는 0, 1, 2부터라서 1을 빼요.
    private Professor getProfessor() {
        return Professor.ALL[selectedProf.stageNumber - 1];
    }

    // ── 순찰 스레드 시작 · 종료 ─────────────────────────────
    private void startPatrol() {
        stopPatrol();                                         // 예전 순찰은 먼저 멈추기

        // TODO 2: 순찰 스레드를 만들고 시작하세요. (2줄)
        //   ① patrolThread에 새 Thread를 만들어 넣기. 실행할 대상은 이 객체(this), 스레드 이름은 "Patrol-Thread"
        //      (힌트: new Thread(실행할 대상, "이름"))
        //   ② 스레드 시작 (힌트: run()을 직접 부르면 안 되고, 시작 메서드를 불러야 새 스레드에서 돌아요)
        patrolThread = new Thread(this, "Patrol-Thread");
        patrolThread.start();
    }

    private void stopPatrol() {
        if (patrolThread != null) {
            // TODO 3: 순찰 스레드에 "멈춰" 신호를 보내세요. (1줄)
            //   (힌트: 13주차 스레드 안전 종료. sleep 중인 스레드에서 InterruptedException이 발생해요)
            patrolThread.interrupt();
        }
    }

    // ── 순찰 스레드가 하는 일 ───────────────────────────────
    @Override
    public void run() {
        // TODO 4-1: 지금 교수님의 시간 정보를 Professor.ALL 배열에서 꺼내세요.
        //   (힌트: selectedProf.stageNumber는 1, 2, 3인데 배열 번호는 0, 1, 2부터 시작해요)
        Professor p = getProfessor();

        try {
            while (true) {
                // TODO 4-2: 최소 간격 ~ 최대 간격 사이의 랜덤 대기 시간(ms)을 만드세요.
                //   (힌트: Math.random()은 0.0 이상 1.0 미만.
                //          최소 + (long) (Math.random() * (최대 - 최소))
                //          getter: p.getMinInterval(), p.getMaxInterval())
                long wait = p.getMinInterval() + (long) (Math.random() * (p.getMaxInterval() - p.getMinInterval()));

                // 판서 중 → wait만큼 기다리기
                changeState(PatrolState.WRITING_BOARD, wait);
                // TODO 4-3: wait 밀리초 동안 멈추세요. (힌트: Thread.???(밀리초))
                Thread.sleep(wait);

                // 뒤돌기 직전(경고) → 경고 시간만큼 기다리기
                changeState(PatrolState.ABOUT_TO_TURN, p.getWarningTime());
                // TODO 4-4: 경고 시간 동안 멈추세요. (힌트: p.getWarningTime())
                Thread.sleep(p.getWarningTime());

                // 뒤돌아봄 → 쳐다보는 시간만큼 기다리기
                changeState(PatrolState.LOOKING_BACK, p.getLookingTime());
                // TODO 4-5: 쳐다보는 시간 동안 멈추세요. (힌트: p.getLookingTime())
                Thread.sleep(p.getLookingTime());
            }
        } catch (InterruptedException e) {
            // TODO 4-6: 위 catch 괄호에 sleep 중 interrupt되면 발생하는 예외 이름을 쓰세요.
            //   (힌트: 11주차 일반 예외. Thread.sleep()이 던지는 예외)
            // reset 등으로 interrupt되면 반복문을 빠져나와 순찰 종료
        }
    }

    // 상태 바꾸기: 순찰 스레드가 쓰고, 게임 루프가 읽으니까 동시에 접근하지 못하게 막아야 해요.
    // TODO 5: 메서드 앞에 동기화 키워드를 쓰세요. (힌트: 13주차 공유 객체 문제)
    private synchronized void changeState(PatrolState newState, long duration) {
        // 배우지 않은 부분 ─────────────────────────────────────
        // [개념] Thread.currentThread(): 지금 이 코드를 실행 중인 스레드를 알려줘요.
        // [활용] reset으로 새 순찰을 시작했는데, 멈추기 직전의 예전 순찰 스레드가
        //        상태를 덮어쓰지 못하게 "지금 순찰 스레드가 맞을 때만" 바꾸도록 막아요.
        if (Thread.currentThread() != patrolThread) {
            return;
        }
        // ─────────────────────────────────────────────────────
        state = newState;
        stateStartTime = System.currentTimeMillis();
        stateDuration = duration;
    }

    // ── 초기화 (팀원 코드가 부름) ───────────────────────────
    public synchronized void reset() {
        // TODO 6: 새 게임이니까 피한 횟수를 0으로 만들고, 나머지 초기화는 아래 메서드를 불러서 하세요. (2줄)
        //   (힌트: 같은 클래스 안의 메서드는 이름만으로 부를 수 있어요 → resetCycleKeepingScore();)
        dodgeCount = 0;
        resetCycleKeepingScore();
    }

    // [LLM 작성] 다음 교수님으로 넘어갈 때: 피한 횟수만 남기고 초기화 후 순찰 다시 시작
    public synchronized void resetCycleKeepingScore() {
        state = PatrolState.WRITING_BOARD;
        lastSeenState = PatrolState.WRITING_BOARD;
        stateStartTime = System.currentTimeMillis();
        stateDuration = 1;
        warningTickAccum = 0.0;
        caughtThisCycle = false;
        dodgedThisCycle = false;
        statusBanner = "";
        bannerTimer = 0.0;
        startPatrol();
    }

    // ── 매 프레임 확인 (팀원 게임 루프가 부름) ───────────────
    public synchronized boolean update(double dt, boolean isDisguised, double difficulty) {
        // [LLM 작성] 상단 문구는 잠깐만 보여주기 ──────────────────
        if (bannerTimer > 0) {
            bannerTimer -= dt;
            if (bannerTimer <= 0) {
                statusBanner = "";
            }
        }

        // [LLM 작성] 상태가 막 바뀐 순간: 소리 내기 ────────────────
        if (state != lastSeenState) {
            if (state == PatrolState.ABOUT_TO_TURN) {
                SoundEngine.playWarningTick();
                warningTickAccum = 0.0;
            } else if (state == PatrolState.LOOKING_BACK) {
                SoundEngine.playTurnAroundAlert();
                caughtThisCycle = false;
                dodgedThisCycle = false;
            }
            lastSeenState = state;
        }

        // [LLM 작성] 경고 중에는 0.65초마다 띡 ─────────────────────
        if (state == PatrolState.ABOUT_TO_TURN) {
            warningTickAccum += dt;
            if (warningTickAccum >= 0.65) {
                warningTickAccum = 0.0;
                SoundEngine.playWarningTick();
            }
        }

        // ── 뒤돌아봤을 때 판단 (직접 작성) ─────────────────────
        if (state == PatrolState.LOOKING_BACK) {
            // TODO 7-1: "위장 안 했고, 이번에 아직 들킴 처리를 안 했으면" 조건을 쓰세요.
            //   (힌트: 3주차 논리 연산. 위장 안 함 = !isDisguised, 그리고 = &&)
            if (!isDisguised && !caughtThisCycle) {
                caughtThisCycle = true;
                statusBanner = "[CAUGHT!] " + getProfessor().getName() + " spotted you!";
                bannerTimer = 4.0;
                SoundEngine.playCaught();
                // TODO 7-2: 들켰다고 게임 루프에 알려주세요. (힌트: 이 메서드의 반환 타입은 boolean)
                return true;
            } else if (isDisguised && !caughtThisCycle && !dodgedThisCycle) {
                dodgedThisCycle = true;
                // TODO 7-3: 피한 횟수를 1 늘리세요. (힌트: 3주차 증가 연산자)
                dodgeCount++;
                statusBanner = "[SAFE] " + getProfessor().getName() + " turned back to board! [B]";
                bannerTimer = 2.8;
            }
        }
        // TODO 7-4: 그 외에는 안 들켰다고 알려주세요.
        return false;
    }

    // ── 교수님 그리기 ──────────────────────────────────────
    // 배우지 않은 부분 (Graphics2D 그리기) ─────────────────────
    // 원래 코드 그대로예요. 상태(state)에 따라 다른 모습을 그립니다.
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
        String title = "CAUGHT BY " + getProfessor().getName().toUpperCase() + "!";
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

    // ─────────────────────────────────────────────────────

    // ── getter (팀원 코드가 읽어감) ─────────────────────────
    // TODO 8: 지금 상태를 돌려주는 getter를 완성하세요.
    //   (힌트: 다른 스레드가 바꾸는 값이니까 synchronized를 붙여 두었어요. return 한 줄)
    public synchronized PatrolState getState() {
        return state;
    }

    // [LLM 작성] 경고 게이지 0.0 ~ 1.0 (경고 중일 때만 차오름)
    public synchronized double getTurnGauge() {
        if (state == PatrolState.ABOUT_TO_TURN) {
            double elapsed = System.currentTimeMillis() - stateStartTime;
            return Math.min(1.0, elapsed / stateDuration);
        } else if (state == PatrolState.LOOKING_BACK) {
            return 1.0;
        }
        return 0.0;
    }

    // TODO 9: 피한 횟수를 돌려주는 getter를 완성하세요. (return 한 줄)
    public synchronized int getDodgeCount() {
        return dodgeCount;
    }

    // [LLM 작성]
    public synchronized String getStatusBanner() {
        return statusBanner;
    }
}
