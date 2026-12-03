package ui;

import audio.SoundEngine;
import game.Player;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;
import patrol.PatrolState;
import patrol.ProfessorType;
import patrol.TeacherPatrolSystem;
import world.FemaleAppearance;
import world.NormalPlatform;
import world.Platform;
import world.PlatformGenerator;

public class GamePanel extends JPanel implements Runnable {
    enum PostClearPhase {
        NONE,
        PROFESSOR_REGISTRATION,
        TEACHING_COMPLETE
    }

    private final int width;
    private final int height;

    private final int phoneScreenX;
    private final int phoneScreenY;
    private final int phoneScreenW = 390;
    private final int phoneScreenH = 680;

    private final Rectangle menuRoadmapBtn;
    private final Rectangle menuStartBtn;
    private final Rectangle menuHelpBtn;

    private StartMenuTab activeMenuTab = StartMenuTab.CURRICULUM_ROADMAP;
    private int hoveredButtonId = -1;

    private final Player player;
    private final PlatformGenerator generator;
    private final TeacherPatrolSystem patrolSystem;
    private final List<Platform> platforms = new ArrayList<>();
    private final List<BreakShard> breakShards = new ArrayList<>();

    private int cameraY = 0;
    private double startY;
    private double maxAltitude = 0;
    private int clearedStages = 0;

    private PostClearPhase postClearPhase = PostClearPhase.NONE;

    private final JTextField nameField = new JTextField("서연", 12);
    private final JTextField courseField = new JTextField("현대소프트웨어공학", 14);
    private FemaleAppearance selectedAppearance = FemaleAppearance.LONG_WAVE;
    private final Rectangle[] appearanceRects = new Rectangle[FemaleAppearance.values().length];
    private final Rectangle registerSubmitBtn;
    private String registeredProfName = "서연";
    private String registeredCourseName = "현대소프트웨어공학";
    private String registrationError = "";

    private boolean stageTransitionActive = false;
    private double stageTransitionTimer = 0.0;
    private final double stageTransitionDuration = 2.0;
    private String stagePassHeadline = "";
    private String stagePassSubtext = "";
    private ProfessorType pendingNextProf = null;
    private boolean pendingRegistration = false;

    private boolean gameStarted = false;
    private boolean gameOver = false;
    private boolean caughtByProfessor = false;
    private boolean disguiseMode = false;

    private boolean leftPressed = false;
    private boolean rightPressed = false;

    private volatile boolean running = false;
    private Thread gameThread;
    private double animClock = 0.0;

    private final Font hudFont = new Font("Monospaced", Font.PLAIN, 11);
    private final Font boldHudFont = new Font("Monospaced", Font.BOLD, 11);

    public GamePanel(int width, int height) {
        this.width = width;
        this.height = height;

        this.phoneScreenX = 110;
        this.phoneScreenY = (height - phoneScreenH) / 2;

        int menuY = phoneScreenY + 108;
        int gap = 8;
        int btnW = (phoneScreenW - 28 - gap * 2) / 3;
        int btnH = 36;
        this.menuRoadmapBtn = new Rectangle(phoneScreenX + 14, menuY, btnW, btnH);
        this.menuStartBtn = new Rectangle(phoneScreenX + 14 + btnW + gap, menuY, btnW, btnH);
        this.menuHelpBtn = new Rectangle(phoneScreenX + 14 + (btnW + gap) * 2, menuY, btnW, btnH);

        int cardX = phoneScreenX + 14;
        int cardW = phoneScreenW - 28;
        int appGridTop = phoneScreenY + 266;
        int appGapX = 8;
        int appGapY = 8;
        int appW = (cardW - appGapX) / 2;
        int appH = 74;
        FemaleAppearance[] apps = FemaleAppearance.values();
        for (int i = 0; i < apps.length; i++) {
            int col = i % 2;
            int row = i / 2;
            appearanceRects[i] = new Rectangle(
                    cardX + col * (appW + appGapX),
                    appGridTop + row * (appH + appGapY),
                    appW,
                    appH
            );
        }
        this.registerSubmitBtn = new Rectangle(cardX, phoneScreenY + 562, cardW, 42);

        setLayout(null);
        setPreferredSize(new Dimension(width, height));
        setBackground(new Color(28, 32, 38));
        setFocusable(true);

        setupRegistrationInputs();

        this.player = new Player(phoneScreenW * 0.5, phoneScreenH - 110);
        this.generator = new PlatformGenerator(phoneScreenW);
        this.patrolSystem = new TeacherPatrolSystem();

        prepareWorld(true);
        setupListeners();
    }

    private void setupRegistrationInputs() {
        Font inputFont = new Font("SansSerif", Font.BOLD, 12);
        Color inputBg = new Color(24, 34, 30);
        Color inputFg = Color.WHITE;

        nameField.setFont(inputFont);
        nameField.setBackground(inputBg);
        nameField.setForeground(inputFg);
        nameField.setCaretColor(new Color(120, 255, 175));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 185, 135), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        nameField.setBounds(phoneScreenX + 96, phoneScreenY + 136, phoneScreenW - 110, 28);
        nameField.setVisible(false);
        add(nameField);

        courseField.setFont(inputFont);
        courseField.setBackground(inputBg);
        courseField.setForeground(inputFg);
        courseField.setCaretColor(new Color(120, 255, 175));
        courseField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 185, 135), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        courseField.setBounds(phoneScreenX + 96, phoneScreenY + 174, phoneScreenW - 110, 28);
        courseField.setVisible(false);
        add(courseField);

        nameField.addActionListener(e -> submitProfessorRegistration());
        courseField.addActionListener(e -> submitProfessorRegistration());
    }

    private void syncRegistrationInputVisibility() {
        boolean showInputs = (postClearPhase == PostClearPhase.PROFESSOR_REGISTRATION) && !disguiseMode;
        nameField.setVisible(showInputs);
        courseField.setVisible(showInputs);
        revalidate();
        repaint();
    }

    private void submitProfessorRegistration() {
        String rawName = nameField.getText().trim();
        String rawCourse = courseField.getText().trim();
        if (rawName.isEmpty()) {
            registrationError = "교수님 이름을 입력해주세요!";
            SoundEngine.playWarningTick();
            repaint();
            return;
        }
        if (rawCourse.isEmpty()) {
            registrationError = "담당 수업 이름을 입력해주세요!";
            SoundEngine.playWarningTick();
            repaint();
            return;
        }

        registeredProfName = rawName;
        registeredCourseName = rawCourse;
        registrationError = "";
        postClearPhase = PostClearPhase.TEACHING_COMPLETE;
        leftPressed = false;
        rightPressed = false;
        syncRegistrationInputVisibility();
        SoundEngine.playStageClear();
        requestFocusInWindow();
        repaint();
    }

    private void setupListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point pt = e.getPoint();

                if (postClearPhase == PostClearPhase.PROFESSOR_REGISTRATION && !disguiseMode) {
                    FemaleAppearance[] apps = FemaleAppearance.values();
                    for (int i = 0; i < apps.length; i++) {
                        if (appearanceRects[i].contains(pt)) {
                            selectedAppearance = apps[i];
                            registrationError = "";
                            SoundEngine.playJump();
                            repaint();
                            return;
                        }
                    }
                    if (registerSubmitBtn.contains(pt)) {
                        submitProfessorRegistration();
                        return;
                    }
                    return;
                }

                if (gameStarted || disguiseMode || postClearPhase != PostClearPhase.NONE) return;

                if (menuRoadmapBtn.contains(pt)) {
                    activeMenuTab = StartMenuTab.CURRICULUM_ROADMAP;
                    SoundEngine.playJump();
                    repaint();
                } else if (menuStartBtn.contains(pt)) {
                    SoundEngine.playJump();
                    startNewGame();
                } else if (menuHelpBtn.contains(pt)) {
                    activeMenuTab = StartMenuTab.HOW_TO_PLAY;
                    SoundEngine.playJump();
                    repaint();
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point pt = e.getPoint();

                if (postClearPhase == PostClearPhase.PROFESSOR_REGISTRATION && !disguiseMode) {
                    boolean overClickable = registerSubmitBtn.contains(pt);
                    if (!overClickable) {
                        for (Rectangle r : appearanceRects) {
                            if (r.contains(pt)) {
                                overClickable = true;
                                break;
                            }
                        }
                    }
                    setCursor(Cursor.getPredefinedCursor(overClickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    return;
                }

                if (!gameStarted && !disguiseMode && postClearPhase == PostClearPhase.NONE) {
                    int nextHover = -1;
                    if (menuRoadmapBtn.contains(pt)) nextHover = 0;
                    else if (menuStartBtn.contains(pt)) nextHover = 1;
                    else if (menuHelpBtn.contains(pt)) nextHover = 2;

                    if (nextHover != hoveredButtonId) {
                        hoveredButtonId = nextHover;
                        setCursor(Cursor.getPredefinedCursor(nextHover != -1 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                    return;
                }

                if (hoveredButtonId != -1) {
                    hoveredButtonId = -1;
                    setCursor(Cursor.getDefaultCursor());
                }

                if (gameStarted && !disguiseMode && !gameOver
                        && postClearPhase == PostClearPhase.NONE && !stageTransitionActive) {
                    double localX = e.getX() - phoneScreenX;
                    player.setMouseX(localX);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (gameStarted && !disguiseMode && !gameOver
                        && postClearPhase == PostClearPhase.NONE && !stageTransitionActive) {
                    double localX = e.getX() - phoneScreenX;
                    player.setMouseX(localX);
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_M) {
                    SoundEngine.toggleMute();
                    repaint();
                    return;
                }

                if ((code == KeyEvent.VK_B || code == KeyEvent.VK_ESCAPE)
                        && !gameOver && postClearPhase != PostClearPhase.TEACHING_COMPLETE) {
                    disguiseMode = !disguiseMode;
                    leftPressed = false;
                    rightPressed = false;
                    hoveredButtonId = -1;
                    setCursor(Cursor.getDefaultCursor());
                    syncRegistrationInputVisibility();
                    SoundEngine.playDisguiseToggle(disguiseMode);
                    repaint();
                    return;
                }

                if (postClearPhase == PostClearPhase.PROFESSOR_REGISTRATION) {
                    return;
                }

                if (!gameStarted || disguiseMode || stageTransitionActive) return;

                if (gameOver || postClearPhase == PostClearPhase.TEACHING_COMPLETE) {
                    if (code == KeyEvent.VK_R) {
                        returnToStartRoadmap();
                    }
                    return;
                }

                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    leftPressed = true;
                    player.setKeyboardMode();
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    rightPressed = true;
                    player.setKeyboardMode();
                } else if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                    if (player.getVy() > 150) {
                        player.jump();
                        SoundEngine.playJump();
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    leftPressed = false;
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    rightPressed = false;
                }
            }
        });
    }

    private void prepareWorld(boolean resetStageToFirst) {
        platforms.clear();
        breakShards.clear();
        startY = phoneScreenH - 85;
        cameraY = 0;
        maxAltitude = 0;

        stageTransitionActive = false;
        stageTransitionTimer = 0.0;
        stagePassHeadline = "";
        stagePassSubtext = "";
        pendingNextProf = null;
        pendingRegistration = false;
        postClearPhase = PostClearPhase.NONE;
        registrationError = "";

        gameOver = false;
        caughtByProfessor = false;
        disguiseMode = false;

        if (resetStageToFirst) {
            clearedStages = 0;
            patrolSystem.setSelectedProf(ProfessorType.KIM_YONGMAN);
        }
        patrolSystem.reset();

        double startX = phoneScreenW * 0.5;
        player.setMouseX(startX);
        platforms.add(new NormalPlatform(startX - 42, startY + 18, 84, 16));
        generator.reset(startY);
        platforms.addAll(generator.generateAbove(startY - phoneScreenH * 1.6, 0, player.getMaxJumpHeight()));
        syncRegistrationInputVisibility();
    }

    private void startNewGame() {
        gameStarted = true;
        prepareWorld(true);
        requestFocusInWindow();
        repaint();
    }

    private void returnToStartRoadmap() {
        gameStarted = false;
        activeMenuTab = StartMenuTab.CURRICULUM_ROADMAP;
        prepareWorld(true);
        requestFocusInWindow();
        repaint();
    }

    public void startGameLoop() {
        if (running) return;
        running = true;
        gameThread = new Thread(this, "GameLoopThread");
        gameThread.start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            double dt = Math.min(0.05, (now - lastTime) / 1_000_000_000.0);
            lastTime = now;

            update(dt);
            repaint();

            try {
                Thread.sleep(16);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void update(double dt) {
        animClock += dt;

        Iterator<BreakShard> shardIt = breakShards.iterator();
        while (shardIt.hasNext()) {
            BreakShard s = shardIt.next();
            s.update(dt);
            if (s.isExpired()) {
                shardIt.remove();
            }
        }

        if (!gameStarted || disguiseMode || postClearPhase != PostClearPhase.NONE) {
            return;
        }

        if (stageTransitionActive) {
            stageTransitionTimer += dt;
            if (stageTransitionTimer >= stageTransitionDuration) {
                stageTransitionActive = false;
                if (pendingRegistration) {
                    pendingRegistration = false;
                    postClearPhase = PostClearPhase.PROFESSOR_REGISTRATION;
                    leftPressed = false;
                    rightPressed = false;
                    syncRegistrationInputVisibility();
                } else if (pendingNextProf != null) {
                    ProfessorType next = pendingNextProf;
                    pendingNextProf = null;
                    patrolSystem.setSelectedProf(next);
                    patrolSystem.reset();
                }
            }
            return;
        }

        if (gameOver) {
            return;
        }

        double difficulty = generator.calculateDifficulty(maxAltitude);
        boolean caught = patrolSystem.update(dt, disguiseMode, difficulty);
        if (caught) {
            gameOver = true;
            caughtByProfessor = true;
            leftPressed = false;
            rightPressed = false;
            return;
        }

        player.update(dt, leftPressed, rightPressed, phoneScreenW);

        if (player.getVy() > 0) {
            Rectangle pBounds = new Rectangle(
                    (int) Math.round(player.getX() - player.getRadius()),
                    (int) Math.round(player.getY() - player.getRadius()),
                    player.getRadius() * 2,
                    player.getRadius() * 2
            );
            for (Platform p : platforms) {
                if (p.isDestroyed()) continue;
                Rectangle b = p.getBounds();
                if (pBounds.intersects(b) && (player.getY() + player.getRadius() - player.getVy() * dt) <= b.y + 10) {
                    p.onLand(player, breakShards);
                    break;
                }
            }
        }

        for (Platform p : platforms) {
            p.update(dt, breakShards);
        }

        double currentAlt = Math.max(0.0, startY - player.getY());
        if (currentAlt > maxAltitude) {
            maxAltitude = currentAlt;
        }

        int desiredCamY = (int) Math.round(player.getY() - phoneScreenH * 0.45);
        if (desiredCamY < cameraY) {
            cameraY = desiredCamY;
        }

        if (generator.getHighestGeneratedY() > cameraY - phoneScreenH) {
            platforms.addAll(generator.generateAbove(cameraY - phoneScreenH * 1.8, maxAltitude, player.getMaxJumpHeight()));
        }

        platforms.removeIf(p -> p.isDestroyed() || p.getY() > cameraY + phoneScreenH + 120);

        ProfessorType currentProf = patrolSystem.getSelectedProf();
        if (maxAltitude >= currentProf.targetAltitude) {
            clearedStages = Math.max(clearedStages, currentProf.stageNumber);
            SoundEngine.playStageClear();
            stageTransitionActive = true;
            stageTransitionTimer = 0.0;
            leftPressed = false;
            rightPressed = false;

            if (currentProf == ProfessorType.KIM_YONGMAN) {
                stagePassHeadline = "1단계 · 쉬움 통과!";
                stagePassSubtext = "김용만 교수님 수업을 마쳤습니다. 다음은 김연준 교수님입니다.";
                pendingNextProf = ProfessorType.KIM_YEONJUN;
                pendingRegistration = false;
            } else if (currentProf == ProfessorType.KIM_YEONJUN) {
                stagePassHeadline = "2단계 · 중간 통과!";
                stagePassSubtext = "김연준 교수님 수업을 마쳤습니다. 다음은 문지영 교수님입니다.";
                pendingNextProf = ProfessorType.MOON_JIYOUNG;
                pendingRegistration = false;
            } else {
                stagePassHeadline = "3단계 · 어려움 통과!";
                stagePassSubtext = "모든 교수님 수업을 통과했습니다! 신임 교수를 등록하세요.";
                pendingNextProf = null;
                pendingRegistration = true;
            }
            return;
        }

        if (player.getY() - player.getRadius() > cameraY + phoneScreenH + 20) {
            gameOver = true;
            caughtByProfessor = false;
            leftPressed = false;
            rightPressed = false;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawClassroomBackground(g2);

        if (postClearPhase == PostClearPhase.TEACHING_COMPLETE) {
            selectedAppearance.drawFullProfessorAtBoard(
                    g2,
                    740,
                    340,
                    animClock,
                    registeredProfName,
                    registeredCourseName
            );
        } else {
            patrolSystem.drawTeacherAtBoard(g2, 740, 340, disguiseMode, animClock);
        }

        drawPhoneFrameAndScreen(g2);

        if (gameOver && caughtByProfessor) {
            patrolSystem.drawProfessorFaceCloseUp(g2, width, height, animClock);
        }

        g2.dispose();
    }

    private void drawClassroomBackground(Graphics2D g2) {
        g2.setColor(new Color(44, 48, 56));
        g2.fillRect(0, 0, width, height);

        g2.setColor(new Color(32, 68, 52));
        g2.fillRoundRect(540, 150, 400, 165, 12, 12);
        g2.setColor(new Color(120, 82, 48));
        g2.setStroke(new BasicStroke(6f));
        g2.drawRoundRect(540, 150, 400, 165, 12, 12);

        ProfessorType prof = patrolSystem.getSelectedProf();
        g2.setColor(new Color(235, 240, 235));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        if (postClearPhase == PostClearPhase.TEACHING_COMPLETE) {
            g2.drawString(registeredCourseName + " (" + registeredProfName + " 교수)", 562, 184);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
            g2.drawString("모든 교수님 수업 통과 완료!", 562, 214);
            g2.drawString("신임 교수 강의 시작", 562, 240);
        } else {
            g2.drawString(prof.boardTitle + " - " + prof.name, 562, 184);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
            g2.drawString(prof.boardLine1, 562, 214);
            g2.drawString(prof.boardLine2, 562, 240);
        }

        g2.setColor(new Color(138, 92, 52));
        g2.fillRect(0, height - 110, width, 110);
    }

    private void drawPhoneFrameAndScreen(Graphics2D g2) {
        int bezelPad = 14;
        g2.setColor(new Color(18, 20, 24));
        g2.fillRoundRect(
                phoneScreenX - bezelPad,
                phoneScreenY - bezelPad,
                phoneScreenW + bezelPad * 2,
                phoneScreenH + bezelPad * 2,
                34,
                34
        );

        g2.setColor(new Color(16, 22, 28));
        g2.fillRect(phoneScreenX, phoneScreenY, phoneScreenW, phoneScreenH);

        if (disguiseMode) {
            drawDisguiseScreen(g2);
            return;
        }

        if (postClearPhase == PostClearPhase.PROFESSOR_REGISTRATION) {
            drawProfessorRegistrationScreen(g2);
            return;
        }

        if (postClearPhase == PostClearPhase.TEACHING_COMPLETE) {
            drawTeachingCompleteScreen(g2);
            return;
        }

        if (!gameStarted) {
            drawStartMenuScreen(g2);
            return;
        }

        Graphics2D clipG2 = (Graphics2D) g2.create();
        clipG2.clipRect(phoneScreenX, phoneScreenY, phoneScreenW, phoneScreenH);

        for (Platform p : platforms) {
            p.draw(clipG2, phoneScreenX, phoneScreenY, cameraY);
        }

        for (BreakShard s : breakShards) {
            s.draw(clipG2, phoneScreenX, phoneScreenY, cameraY);
        }

        int px = phoneScreenX + (int) Math.round(player.getX());
        int py = phoneScreenY + (int) Math.round(player.getY() - cameraY);
        int pr = player.getRadius();
        clipG2.setColor(new Color(110, 220, 255));
        clipG2.fillOval(px - pr, py - pr, pr * 2, pr * 2);
        clipG2.setColor(Color.WHITE);
        clipG2.drawOval(px - pr, py - pr, pr * 2, pr * 2);

        drawGameHud(clipG2);

        if (stageTransitionActive) {
            drawStageTransitionOverlay(clipG2);
        } else if (gameOver && !caughtByProfessor) {
            drawFallGameOverOverlay(clipG2);
        }

        clipG2.dispose();
    }

    private void drawGameHud(Graphics2D g2) {
        ProfessorType prof = patrolSystem.getSelectedProf();
        g2.setColor(new Color(10, 14, 18, 185));
        g2.fillRect(phoneScreenX + 8, phoneScreenY + 8, phoneScreenW - 16, 56);

        g2.setFont(boldHudFont);
        g2.setColor(new Color(130, 245, 180));
        g2.drawString(prof.trait, phoneScreenX + 16, phoneScreenY + 25);

        g2.setFont(hudFont);
        g2.setColor(Color.WHITE);
        g2.drawString(
                String.format("ALT: %.0f / %.0f", maxAltitude, prof.targetAltitude),
                phoneScreenX + 16,
                phoneScreenY + 42
        );

        String patrolText = patrolSystem.getState() == PatrolState.LOOKING_BACK
                ? "LOOKING BACK!"
                : patrolSystem.getState() == PatrolState.ABOUT_TO_TURN
                ? String.format("TURN %.0f%%", patrolSystem.getTurnGauge() * 100)
                : "BOARDING";
        g2.setColor(patrolSystem.getState() == PatrolState.LOOKING_BACK ? new Color(255, 110, 110) : Color.YELLOW);
        g2.drawString(patrolText, phoneScreenX + 220, phoneScreenY + 25);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("M:MUTE  B:HIDE", phoneScreenX + 220, phoneScreenY + 42);

        String banner = patrolSystem.getStatusBanner();
        if (banner != null && !banner.isEmpty()) {
            g2.setColor(new Color(20, 24, 30, 215));
            g2.fillRoundRect(phoneScreenX + 16, phoneScreenY + 72, phoneScreenW - 32, 26, 8, 8);
            g2.setColor(new Color(255, 215, 110));
            g2.setFont(boldHudFont);
            g2.drawString(banner, phoneScreenX + 26, phoneScreenY + 89);
        }
    }

    private void drawStageTransitionOverlay(Graphics2D g2) {
        g2.setColor(new Color(10, 16, 24, 215));
        g2.fillRect(phoneScreenX, phoneScreenY, phoneScreenW, phoneScreenH);

        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        g2.setColor(new Color(125, 255, 185));
        int hw = g2.getFontMetrics().stringWidth(stagePassHeadline);
        g2.drawString(stagePassHeadline, phoneScreenX + (phoneScreenW - hw) / 2, phoneScreenY + 290);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(Color.WHITE);
        int sw = g2.getFontMetrics().stringWidth(stagePassSubtext);
        g2.drawString(stagePassSubtext, phoneScreenX + (phoneScreenW - sw) / 2, phoneScreenY + 325);
    }

    private void drawFallGameOverOverlay(Graphics2D g2) {
        g2.setColor(new Color(18, 12, 14, 225));
        g2.fillRect(phoneScreenX, phoneScreenY, phoneScreenW, phoneScreenH);

        g2.setFont(new Font("Monospaced", Font.BOLD, 24));
        g2.setColor(new Color(255, 115, 115));
        String title = "FELL DOWN!";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, phoneScreenX + (phoneScreenW - tw) / 2, phoneScreenY + 270);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.setColor(Color.WHITE);
        String msg = "Press [R] to return to roadmap";
        int mw = g2.getFontMetrics().stringWidth(msg);
        g2.drawString(msg, phoneScreenX + (phoneScreenW - mw) / 2, phoneScreenY + 310);
    }

    private void drawDisguiseScreen(Graphics2D g2) {
        g2.setColor(new Color(242, 245, 248));
        g2.fillRect(phoneScreenX, phoneScreenY, phoneScreenW, phoneScreenH);

        g2.setColor(new Color(35, 42, 54));
        g2.fillRect(phoneScreenX, phoneScreenY, phoneScreenW, 44);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("수업 필기 노트 · 학습 자료 ([B] 복귀)", phoneScreenX + 16, phoneScreenY + 27);

        g2.setColor(new Color(45, 50, 60));
        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        String[] lines = {
                "1. 객체지향 설계 원칙 (SRP, OCP, DIP)",
                "2. 충돌 감지: AABB 교차 판정",
                "3. 스레드 안전성 및 Swing EDT 준수",
                "4. 상태 머신: WRITING -> TURN -> LOOK"
        };
        int y = phoneScreenY + 80;
        for (String line : lines) {
            g2.drawString(line, phoneScreenX + 20, y);
            y += 32;
        }
    }

    private void drawStartMenuScreen(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2.setColor(Color.WHITE);
        String title = "교수 등극 점프 챌린지";
        g2.drawString(title, phoneScreenX + 16, phoneScreenY + 46);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(180, 195, 210));
        g2.drawString("쉬움 -> 중간 -> 어려움 3단계 통과", phoneScreenX + 16, phoneScreenY + 70);

        drawMenuButton(g2, menuRoadmapBtn, "커리큘럼", activeMenuTab == StartMenuTab.CURRICULUM_ROADMAP, hoveredButtonId == 0);
        drawMenuButton(g2, menuStartBtn, "게임 시작", false, hoveredButtonId == 1);
        drawMenuButton(g2, menuHelpBtn, "조작법", activeMenuTab == StartMenuTab.HOW_TO_PLAY, hoveredButtonId == 2);

        int boxY = phoneScreenY + 162;
        g2.setColor(new Color(24, 32, 40));
        g2.fillRoundRect(phoneScreenX + 14, boxY, phoneScreenW - 28, 480, 14, 14);
        g2.setColor(new Color(65, 85, 105));
        g2.drawRoundRect(phoneScreenX + 14, boxY, phoneScreenW - 28, 480, 14, 14);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        if (activeMenuTab == StartMenuTab.CURRICULUM_ROADMAP) {
            g2.drawString("커리큘럼 로드맵", phoneScreenX + 28, boxY + 30);
            int rowY = boxY + 62;
            for (ProfessorType p : ProfessorType.values()) {
                g2.setColor(new Color(135, 235, 185));
                g2.drawString(p.trait, phoneScreenX + 28, rowY);
                g2.setColor(new Color(205, 215, 225));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.drawString(p.name + " · 목표 고도 " + (int) p.targetAltitude, phoneScreenX + 28, rowY + 20);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                rowY += 74;
            }
        } else {
            g2.drawString("조작 및 생존 규칙", phoneScreenX + 28, boxY + 30);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(new Color(215, 225, 235));
            String[] helpLines = {
                    "• 마우스 이동 또는 A/D, 좌/우 방향키로 좌우 이동",
                    "• 발판 착지 시 자동 점프, 낙하 중 Space/W/위키 보조 점프",
                    "• 교수님이 뒤돌아보기 전에 [B] 또는 [ESC]로 필기 위장",
                    "• [M] 키로 효과음 음소거 토글"
            };
            int hy = boxY + 62;
            for (String hLine : helpLines) {
                g2.drawString(hLine, phoneScreenX + 28, hy);
                hy += 36;
            }
        }
    }

    private void drawMenuButton(Graphics2D g2, Rectangle rect, String label, boolean selected, boolean hovered) {
        Color bg = selected ? new Color(36, 125, 92) : hovered ? new Color(52, 68, 86) : new Color(34, 44, 56);
        g2.setColor(bg);
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
        g2.setColor(selected ? new Color(125, 255, 185) : new Color(90, 110, 130));
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(Color.WHITE);
        int lw = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, rect.x + (rect.width - lw) / 2, rect.y + 23);
    }

    private void drawProfessorRegistrationScreen(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(new Color(125, 255, 185));
        g2.drawString("신임 교수 등록", phoneScreenX + 16, phoneScreenY + 42);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(Color.WHITE);
        g2.drawString("교수 성함:", phoneScreenX + 16, phoneScreenY + 155);
        g2.drawString("담당 과목:", phoneScreenX + 16, phoneScreenY + 193);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("아바타 스타일 선택 (" + selectedAppearance.label + ")", phoneScreenX + 16, phoneScreenY + 252);

        FemaleAppearance[] apps = FemaleAppearance.values();
        for (int i = 0; i < apps.length; i++) {
            Rectangle r = appearanceRects[i];
            boolean isSel = apps[i] == selectedAppearance;
            g2.setColor(isSel ? new Color(36, 115, 86) : new Color(32, 42, 52));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
            g2.setColor(isSel ? new Color(125, 255, 185) : new Color(85, 105, 125));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            apps[i].drawHead(g2, r.x + 28, r.y + r.height / 2, 0.65);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(Color.WHITE);
            g2.drawString(apps[i].label, r.x + 56, r.y + r.height / 2 + 4);
        }

        if (!registrationError.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(new Color(255, 120, 120));
            g2.drawString(registrationError, phoneScreenX + 16, registerSubmitBtn.y - 12);
        }

        g2.setColor(new Color(42, 148, 104));
        g2.fillRoundRect(registerSubmitBtn.x, registerSubmitBtn.y, registerSubmitBtn.width, registerSubmitBtn.height, 10, 10);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        String btnLabel = "교수 임용 및 강의 시작";
        int bw = g2.getFontMetrics().stringWidth(btnLabel);
        g2.drawString(btnLabel, registerSubmitBtn.x + (registerSubmitBtn.width - bw) / 2, registerSubmitBtn.y + 26);
    }

    private void drawTeachingCompleteScreen(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(new Color(125, 255, 185));
        g2.drawString("임용 완료 · 강의 진행 중", phoneScreenX + 16, phoneScreenY + 52);

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString(registeredProfName + " 교수님", phoneScreenX + 16, phoneScreenY + 95);
        g2.drawString("강의 과목: " + registeredCourseName, phoneScreenX + 16, phoneScreenY + 122);

        selectedAppearance.drawHead(g2, phoneScreenX + phoneScreenW / 2, phoneScreenY + 250, 2.2);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(200, 215, 230));
        g2.drawString("[R] 키를 누르면 커리큘럼 화면으로 돌아갑니다.", phoneScreenX + 16, phoneScreenY + 420);
    }
}