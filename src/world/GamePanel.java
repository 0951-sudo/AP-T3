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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;
import patrol.FemaleAppearance;
import patrol.ProfessorType;
import patrol.TeacherPatrolSystem;
import world.BreakShard;
import world.NormalPlatform;
import world.Platform;
import world.PlatformGenerator;

public class GamePanel extends JPanel implements Runnable {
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
        syncRegistrationInputVisibility();

        patrolSystem.reset();
        player.resetState(phoneScreenW * 0.5, phoneScreenH - 115);

        NormalPlatform base = new NormalPlatform(phoneScreenW * 0.5 - 39, startY, 78, 16);
        platforms.add(base);

        generator.reset(startY);
        platforms.addAll(generator.generateAbove(-phoneScreenH * 2, 0, player.getMaxJumpHeight()));
    }

    // 아래에는 기존 코드에 있던 startNewGame, returnToStartRoadmap, startGameLoop,
    // run, updateGame, paintComponent 및 각종 draw 메서드들을 이어 붙여 주세요.

    public void startGameLoop() {
        if (running) return;
        running = true;
        gameThread = new Thread(this, "TerminalJumpLoopThread");
        gameThread.start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        final double targetFrameTime = 1.0 / 60.0;

        while (running) {
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;

            if (dt > 0.05) {
                dt = 0.05;
            }
            animClock += dt;

            try {
                repaint();
            } catch (Exception ex) {
                System.err.println("[WARN] Frame update caught exception: " + ex.getMessage());
            }

            long elapsedNanos = System.nanoTime() - now;
            long sleepMillis = Math.max(1L, (long) ((targetFrameTime * 1_000_000_000.0 - elapsedNanos) / 1_000_000.0));
            try {
                Thread.sleep(sleepMillis);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }
}