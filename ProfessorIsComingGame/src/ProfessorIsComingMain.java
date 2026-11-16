
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class ProfessorIsComingMain extends JFrame {

    public ProfessorIsComingMain() {
        setTitle("교수님이 오셨다! | CLASSROOM PANIC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProfessorIsComingMain::new);
    }

    static class GamePanel extends JPanel {

        private final Random random = new Random();
        private final Set<Integer> keys = new HashSet<>();

        private final Color ink = new Color(46, 52, 75);
        private final Color cream = new Color(255, 248, 239);
        private final Color pink = new Color(255, 191, 192);
        private final Color green = new Color(91, 145, 119);

        private int playerX, playerY;
        private int snackX, snackY;
        private int score, lives;
        private int phase;
        private int timeLeft;
        private boolean studying, caught, finished, won;
        private long startedAt, nextPhaseAt, hitAt;

        private final int goal = 8;
        private final int limit = 75;

        GamePanel() {
            setPreferredSize(new Dimension(900, 650));
            setBackground(cream);
            setFocusable(true);

            setupKeys();
            resetGame();

            new Timer(20, e -> {
                updateGame();
                repaint();
            }).start();
        }

        private void setupKeys() {
            int[] controls = {
                    KeyEvent.VK_W, KeyEvent.VK_A,
                    KeyEvent.VK_S, KeyEvent.VK_D,
                    KeyEvent.VK_UP, KeyEvent.VK_DOWN,
                    KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT,
                    KeyEvent.VK_SPACE
            };

            for (int key : controls) {
                String name = KeyEvent.getKeyText(key);

                // Space는 KeyStroke에서 SPACE라는 이름 사용
                if (key == KeyEvent.VK_SPACE) {
                    name = "SPACE";
                }

                bind("pressed " + name, "down" + key,
                        () -> keys.add(key));

                bind("released " + name, "up" + key,
                        () -> keys.remove(key));
            }

            bind("pressed R", "restart", this::resetGame);
        }

        private void bind(String stroke, String name, Runnable task) {
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                    KeyStroke.getKeyStroke(stroke), name
            );

            getActionMap().put(name, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    task.run();
                }
            });
        }

        private void resetGame() {
            playerX = 450;
            playerY = 555;
            score = 0;
            lives = 3;
            phase = 0;
            timeLeft = limit;
            studying = false;
            caught = false;
            finished = false;
            won = false;
            hitAt = 0;

            keys.clear();

            startedAt = System.currentTimeMillis();
            nextPhaseAt = startedAt + 3500;

            spawnSnack();
        }

        private void spawnSnack() {
            do {
                snackX = 75 + random.nextInt(750);
                snackY = 260 + random.nextInt(300);
            } while (Math.hypot(
                    snackX - playerX,
                    snackY - playerY) < 75);
        }

        private void updateGame() {
            if (finished) return;

            long now = System.currentTimeMillis();

            timeLeft = Math.max(
                    0, limit - (int) ((now - startedAt) / 1000)
            );

            if (timeLeft == 0) {
                finished = true;
                return;
            }

            // 교수님의 행동 변화
            if (now >= nextPhaseAt) {
                if (phase == 0) {
                    phase = 1; // 돌아보기 직전
                    nextPhaseAt = now + 1000;

                } else if (phase == 1) {
                    phase = 2; // 학생들을 바라봄
                    caught = false;
                    nextPhaseAt = now + 1800;

                } else {
                    phase = 0; // 다시 칠판 보기
                    nextPhaseAt = now + 3000
                            + random.nextInt(2200);
                }
            }

            studying = keys.contains(KeyEvent.VK_SPACE);

            // 책을 펴고 있을 때는 이동 불가
            if (!studying) {
                int speed = 4;

                if (keys.contains(KeyEvent.VK_A)
                        || keys.contains(KeyEvent.VK_LEFT)) {
                    playerX -= speed;
                }

                if (keys.contains(KeyEvent.VK_D)
                        || keys.contains(KeyEvent.VK_RIGHT)) {
                    playerX += speed;
                }

                if (keys.contains(KeyEvent.VK_W)
                        || keys.contains(KeyEvent.VK_UP)) {
                    playerY -= speed;
                }

                if (keys.contains(KeyEvent.VK_S)
                        || keys.contains(KeyEvent.VK_DOWN)) {
                    playerY += speed;
                }
            }

            playerX = Math.max(35, Math.min(865, playerX));
            playerY = Math.max(250, Math.min(565, playerY));

            // 교수님이 보는 동안 공부하지 않으면 적발
            if (phase == 2 && !studying && !caught) {
                caught = true;
                lives--;
                hitAt = now;

                playerX = 450;
                playerY = 555;

                if (lives <= 0) {
                    finished = true;
                }
            }

            // 간식 획득
            if (!finished && !studying
                    && Math.hypot(playerX - snackX,
                    playerY - snackY) < 27) {

                score++;

                if (score >= goal) {
                    won = true;
                    finished = true;
                } else {
                    spawnSnack();
                }
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            drawClassroom(g);
            drawDesks(g);
            drawSnack(g);
            drawTeacher(g);
            drawPlayer(g);
            drawHUD(g);

            if (System.currentTimeMillis() - hitAt < 700
                    && !finished && hitAt != 0) {
                g.setFont(new Font("Malgun Gothic", Font.BOLD, 30));
                g.setColor(new Color(210, 70, 83));
                centerText(g, "들켰다!!", 245);
            }

            if (finished) {
                drawResult(g);
            }

            g.dispose();
        }

        private void drawClassroom(Graphics2D g) {
            g.setColor(cream);
            g.fillRect(0, 0, 900, 650);

            // 상단 정보 영역
            g.setColor(ink);
            g.fillRoundRect(20, 15, 860, 75, 20, 20);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Malgun Gothic", Font.BOLD, 23));
            g.drawString("교수님이 오셨다!", 43, 48);

            g.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            g.drawString("CLASSROOM PANIC", 45, 70);

            g.setFont(new Font("Malgun Gothic", Font.BOLD, 17));
            g.drawString("간식  " + score + " / " + goal, 405, 57);
            g.drawString("적발  " + (3 - lives) + " / 3", 570, 57);
            g.drawString("시간  " + timeLeft + "초", 735, 57);

            // 칠판
            g.setColor(new Color(228, 210, 184));
            g.fillRoundRect(206, 108, 488, 93, 15, 15);

            g.setColor(green);
            g.fillRoundRect(215, 117, 470, 74, 12, 12);

            g.setFont(new Font("Malgun Gothic", Font.BOLD, 23));
            g.setColor(Color.WHITE);

            String message;

            if (phase == 0) {
                message = "교수님은 칠판을 보는 중";
            } else if (phase == 1) {
                message = "경고! 곧 뒤돌아보십니다!";
            } else {
                message = "교수님이 보고 계신다!";
            }

            centerText(g, message, 163);

            // 교실 바닥
            g.setColor(new Color(247, 229, 213));
            g.fillRoundRect(22, 225, 856, 363, 20, 20);

            g.setColor(new Color(235, 210, 191));

            for (int y = 265; y < 580; y += 58) {
                g.drawLine(30, y, 870, y);
            }
        }

        private void drawDesks(Graphics2D g) {
            int[] xs = {100, 295, 490, 685};
            int[] ys = {280, 390, 500};

            for (int y : ys) {
                for (int x : xs) {
                    // 책상 그림자
                    g.setColor(new Color(208, 180, 164));
                    g.fillRoundRect(x + 4, y + 7,
                            115, 47, 12, 12);

                    // 책상 상판
                    g.setColor(new Color(255, 255, 252));
                    g.fillRoundRect(x, y, 115, 45, 12, 12);

                    // 작은 책
                    g.setColor(new Color(145, 171, 195));
                    g.fillRoundRect(x + 13, y + 9,
                            29, 25, 5, 5);

                    g.setColor(new Color(245, 194, 151));
                    g.fillRoundRect(x + 77, y + 12,
                            19, 19, 5, 5);
                }
            }
        }

        private void drawTeacher(Graphics2D g) {
            int x = 450;
            int y = 218;

            // 교수님 옷
            g.setColor(new Color(83, 101, 151));
            g.fillRoundRect(x - 23, y - 8,
                    46, 35, 14, 14);

            // 머리
            g.setColor(new Color(255, 213, 181));
            g.fillOval(x - 19, y - 42, 38, 38);

            g.setColor(ink);
            g.fillArc(x - 19, y - 43,
                    38, 28, 0, 180);

            if (phase == 2) {
                // 학생들을 보는 눈
                g.fillOval(x - 10, y - 22, 5, 6);
                g.fillOval(x + 5, y - 22, 5, 6);

                g.setFont(new Font("Malgun Gothic", Font.BOLD, 25));
                g.setColor(new Color(220, 68, 83));
                g.drawString("!", x + 29, y - 23);

            } else if (phase == 1) {
                g.setColor(new Color(245, 159, 62));
                g.fillOval(x + 21, y - 44, 16, 16);
            }
        }

        private void drawSnack(Graphics2D g) {
            // 간식 위치 강조
            g.setColor(new Color(255, 224, 139));
            g.fillOval(snackX - 19, snackY - 19, 38, 38);

            g.setColor(new Color(229, 132, 96));
            g.fillRoundRect(snackX - 11, snackY - 13,
                    22, 26, 7, 7);

            g.setColor(Color.WHITE);
            g.fillRoundRect(snackX - 7, snackY - 3,
                    14, 7, 3, 3);
        }

        private void drawPlayer(Graphics2D g) {
            // 그림자
            g.setColor(new Color(194, 172, 169, 100));
            g.fillOval(playerX - 21, playerY + 13, 42, 13);

            // 학생 몸
            g.setColor(new Color(139, 126, 199));
            g.fillRoundRect(playerX - 17, playerY - 3,
                    34, 28, 12, 12);

            // 학생 얼굴
            g.setColor(new Color(255, 215, 187));
            g.fillOval(playerX - 16, playerY - 25, 32, 32);

            // 머리카락
            g.setColor(ink);
            g.fillArc(playerX - 16, playerY - 27,
                    32, 22, 0, 180);

            // 눈
            g.fillOval(playerX - 8, playerY - 12, 4, 4);
            g.fillOval(playerX + 5, playerY - 12, 4, 4);

            if (studying) {
                // 공부하는 척: 책 펼치기
                g.setColor(Color.WHITE);
                g.fillRoundRect(playerX - 21, playerY + 1,
                        42, 19, 5, 5);

                g.setColor(new Color(83, 126, 186));
                g.drawLine(playerX, playerY + 2,
                        playerX, playerY + 18);

                g.setFont(new Font("Malgun Gothic", Font.BOLD, 12));
                g.setColor(green);
                g.drawString("공부 중!", playerX - 25, playerY - 38);
            }
        }

        private void drawHUD(Graphics2D g) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(22, 597, 856, 40, 15, 15);

            g.setColor(ink);
            g.setFont(new Font("Malgun Gothic", Font.BOLD, 14));

            g.drawString("WASD / 방향키 : 이동", 42, 623);
            g.drawString("SPACE : 공부하는 척", 320, 623);
            g.drawString("R : 다시 시작", 685, 623);

            if (phase == 1) {
                g.setColor(new Color(255, 170, 70));
                g.fillRoundRect(25, 232, 195, 32, 10, 10);

                g.setColor(ink);
                g.drawString("지금 책을 펼치세요!", 39, 254);
            }

            if (phase == 2) {
                g.setColor(new Color(220, 80, 91));
                g.fillRoundRect(25, 232, 195, 32, 10, 10);

                g.setColor(Color.WHITE);
                g.drawString("교수님 감시 중!", 48, 254);
            }
        }

        private void drawResult(Graphics2D g) {
            g.setColor(new Color(29, 34, 53, 215));
            g.fillRect(0, 0, 900, 650);

            g.setColor(Color.WHITE);
            g.fillRoundRect(215, 185, 470, 260, 28, 28);

            g.setColor(ink);
            g.setFont(new Font("Malgun Gothic", Font.BOLD, 32));

            centerText(g, won ? "미션 성공!" : "게임 오버!", 260);

            g.setFont(new Font("Malgun Gothic", Font.PLAIN, 17));

            centerText(g, won
                            ? "교수님 몰래 간식을 전부 모았습니다!"
                            : "교수님께 들키거나 시간이 끝났습니다!",
                    315);

            g.setFont(new Font("Malgun Gothic", Font.BOLD, 18));
            centerText(g, "획득한 간식: " + score + "개", 357);

            g.setColor(new Color(139, 126, 199));
            g.fillRoundRect(335, 383, 230, 40, 12, 12);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
            centerText(g, "R 키를 눌러 재도전", 409);
        }

        private void centerText(Graphics2D g, String text, int y) {
            FontMetrics fm = g.getFontMetrics();
            int x = (900 - fm.stringWidth(text)) / 2;
            g.drawString(text, x, y);
        }
    }
}
