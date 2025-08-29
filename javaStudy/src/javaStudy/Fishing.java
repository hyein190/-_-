package javaStudy;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/** 아주 단순한 가로 바 낚시 미니게임.
 *  - 스페이스바: 이동 중인 짧은 바를 '정지'
 *  - 짧은 바의 중심이 통과 영역 안이면 성공 → 코인 지급
 *  - ESC나 닫기: 취소(0코인)
 *
 *  사용법) int reward = Fishing.play(parentComponent);
 */
public class Fishing {

    /** 모달로 실행하고 보상 코인을 반환. 성공 5~12, 실패/취소 0 */
    public static int play(Component parent) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "낚시: 스페이스로 멈추세요", Dialog.ModalityType.APPLICATION_MODAL);

        BarPanel panel = new BarPanel(dialog);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);

        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { panel.start(); }
            @Override public void windowClosing(WindowEvent e) { panel.stop(); }
        });

        dialog.setVisible(true); // 여기서 블록됐다가 닫히면 진행됨
        return panel.getResultCoins();
    }

    // ---------------- 내부 패널 ----------------
    private static class BarPanel extends JPanel implements ActionListener, KeyListener {
        // 레이아웃/크기
        private static final int PREF_W = 560, PREF_H = 180;

        // 바 기하
        private static final int BAR_LEFT = 60;
        private static final int BAR_TOP = 70;
        private static final int BAR_WIDTH = 440;
        private static final int BAR_HEIGHT = 24;

        // 통과 구역 (가운데)
        private static final int PASS_WIDTH =60; // 난이도: 늘리면 쉬움
        private final int passLeft = BAR_LEFT + (BAR_WIDTH - PASS_WIDTH) / 2;
        private final int passRight = passLeft + PASS_WIDTH;

        // 이동하는 짧은 바
        private static final int CURSOR_W = 24; // 난이도: 늘리면 쉬움
        private int cursorX = BAR_LEFT;         // 왼쪽 끝에서 시작
        private int dir = +1;                   // +1 오른쪽, -1 왼쪽
        private int speed = 20;                 // px/틱 (늘리면 빨라짐)

        private final Timer timer = new Timer(16, this); // 약 60fps
        private final Random rng = new Random();
        private final JDialog host;

        private boolean stopped = false;
        private int resultCoins = 0;

        BarPanel(JDialog host) {
            this.host = host;
            setPreferredSize(new Dimension(PREF_W, PREF_H));
            setFocusable(true);
            setBackground(new Color(240, 247, 255));

            // 키 바인딩 (KeyListener + 포커스 보정)
            addKeyListener(this);

            // 안내 라벨 툴팁
            setToolTipText("스페이스: 멈추기 / ESC: 취소");
        }

        void start() {
            requestFocusInWindow();
            timer.start();
        }
        void stop() {
            timer.stop();
            removeKeyListener(this);
        }

        int getResultCoins() { return resultCoins; }

        @Override public void actionPerformed(ActionEvent e) {
            if (stopped) return;

            // 이동
            cursorX += dir * speed;

            // 양쪽 끝에서 튕김 (막대가 바 밖으로 나가지 않게)
            int minX = BAR_LEFT;
            int maxX = BAR_LEFT + BAR_WIDTH - CURSOR_W;
            if (cursorX <= minX) {
                cursorX = minX;
                dir = +1;
            } else if (cursorX >= maxX) {
                cursorX = maxX;
                dir = -1;
            }

            // 약간의 랜덤 가감속(선택) — 너무 튀면 주석 처리
            // if (rng.nextDouble() < 0.03) speed = Math.max(7, Math.min(14, speed + (rng.nextBoolean()? +1 : -1)));

            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 타이틀/안내
            g2.setColor(new Color(60, 60, 60));
            g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
            g2.drawString("스페이스를 눌러 멈추세요!", 20, 30);
            g2.setFont(getFont());
            g2.drawString("성공 조건: 짧은 바의 중심이 중앙 통과 영역 안에 위치", 20, 48);

            // 바 배경
            g2.setColor(new Color(220, 230, 245));
            g2.fillRoundRect(BAR_LEFT - 8, BAR_TOP - 8, BAR_WIDTH + 16, BAR_HEIGHT + 16, 16, 16);

            // 통과 영역
            g2.setColor(new Color(210, 255, 210));
            g2.fillRoundRect(passLeft, BAR_TOP, PASS_WIDTH, BAR_HEIGHT, 10, 10);

            // 전체 바
            g2.setColor(new Color(180, 195, 220));
            g2.fillRoundRect(BAR_LEFT, BAR_TOP, BAR_WIDTH, BAR_HEIGHT, 10, 10);

            // 이동 바(짧은 커서)
            g2.setColor(new Color(90, 200, 120));
            g2.fillRoundRect(cursorX, BAR_TOP, CURSOR_W, BAR_HEIGHT, 10, 10);

            // 경계선
            g2.setColor(new Color(100, 120, 150));
            g2.drawRoundRect(BAR_LEFT, BAR_TOP, BAR_WIDTH, BAR_HEIGHT, 10, 10);
            g2.setColor(new Color(120, 200, 140));
            g2.drawRoundRect(passLeft, BAR_TOP, PASS_WIDTH, BAR_HEIGHT, 10, 10);

            // 상태 텍스트
            if (stopped) {
                boolean success = isSuccess();
                g2.setFont(getFont().deriveFont(Font.BOLD, 18f));
                g2.setColor(success ? new Color(40, 160, 80) : new Color(180, 70, 70));
                g2.drawString(success ? "성공!" : "실패…", 20, 110);
            }
        }

        private boolean isSuccess() {
            int cursorCenter = cursorX + CURSOR_W / 2;
            return cursorCenter >= passLeft && cursorCenter <= passRight;
        }

        // -------- 키 입력 --------
        @Override public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE && !stopped) {
                stopped = true;
                timer.stop();

                boolean success = isSuccess();
                if (success) {
                    resultCoins = 5 + rng.nextInt(8); // 5~12
                } else {
                    resultCoins = 0;
                }
                // 300ms 연출 후 닫기
                Timer closeDelay = new Timer(300, ev -> {
                    stop();
                    host.dispose();
                });
                closeDelay.setRepeats(false);
                closeDelay.start();
                repaint();
            } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                resultCoins = 0;
                stop();
                host.dispose();
            }
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }


}
