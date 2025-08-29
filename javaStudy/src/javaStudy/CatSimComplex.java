package javaStudy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * CatSimComplex - 단일 파일 Swing 다마고치(고양이) 육성 게임 (복잡 버전)
 * - 스탯 5개(배고픔/청결/행복/피로/건강)
 * - 1초 틱 자연 변화 + 상태이상 + 특성 + 이벤트 + 성장 + 쿨타임/소요시간/취소 지원 액션
 * 제작/학습 용 예제: 구조를 한 파일에 몰아 넣었지만 내부 클래스로 나눔.
 */
public class CatSimComplex extends JFrame {

    // ====== 모델 구성 ======
    enum Stat { HUNGER, CLEAN, HAPPY, FATIGUE, HEALTH }
    enum Stage { KITTEN, ADULT, SENIOR }
    enum Trait {
        BIG_EATER,   // 먹이 효과 +20%, 배고픔 상승 +10%
        SENSITIVE,   // 청결/이벤트 영향 +20%
        NAPPER,      // 수면 회복 +25%, 깨어있을 때 피로 상승 +15%
        SOCIAL,      // 놀기 효율 +20%, 외로움(행복 자연감소) -10%
        STOUT        // 건강 회복 +20%, 건강 감소 -10%
    }
    enum Ailment { SICK, SLEEPY, HUNGRY, DIRTY, SAD } // 우선순위: 선언 순서 상위가 높음

    static class Cat {
        private final EnumMap<Stat, Integer> stat = new EnumMap<>(Stat.class);
        private final EnumSet<Ailment> ailments = EnumSet.noneOf(Ailment.class);
        private final EnumSet<Trait> traits = EnumSet.noneOf(Trait.class);
        private Stage stage = Stage.KITTEN;
        private int ageSeconds = 0; // 내부 시간(틱 카운트)
        private int healthZeroSeconds = 0; // 건강0 유지 카운트

        Cat() {
            stat.put(Stat.HUNGER, 30);
            stat.put(Stat.CLEAN,  70);
            stat.put(Stat.HAPPY,  70);
            stat.put(Stat.FATIGUE,20);
            stat.put(Stat.HEALTH, 85);
            // 특성 2개 랜덤
            List<Trait> all = new ArrayList<>(Arrays.asList(Trait.values()));
            Collections.shuffle(all);
            traits.add(all.get(0));
            traits.add(all.get(1));
        }

        int get(Stat s){ return stat.get(s); }
        void set(Stat s, int v){ stat.put(s, clamp(v)); }
        private int clamp(int v){ return Math.max(0, Math.min(100, v)); }

        Stage stage(){ return stage; }
        EnumSet<Trait> traits(){ return traits; }
        EnumSet<Ailment> ailments(){ return ailments; }
        int ageSeconds(){ return ageSeconds; }

        boolean isGameOver(){ return healthZeroSeconds >= 10; }

        // 성장 규칙: 0~2분 KITTEN, 2~5분 ADULT, 5분~ SENIOR (시연용 빠르게)
        void updateStage(){
            if (ageSeconds < 120) stage = Stage.KITTEN;
            else if (ageSeconds < 300) stage = Stage.ADULT;
            else stage = Stage.SENIOR;
        }

        // 1초 틱: 자연 변화 (특성/단계 반영)
        void tick() {
            ageSeconds++;
            updateStage();

            // 단계별 가중치 (예시)
            double stageMul = switch(stage){
                case KITTEN -> 0.9;
                case ADULT  -> 1.0;
                case SENIOR -> 1.1;
            };

            // 기본 변화
            double dhunger = +2;
            double dfatigue = +1;
            double dclean = -1;
            double dhappy = -1;

            // 특성 반영
            if (traits.contains(Trait.BIG_EATER)) dhunger *= 1.10;
            if (traits.contains(Trait.NAPPER)) dfatigue *= 1.15;
            if (traits.contains(Trait.SOCIAL)) dhappy *= 0.90; // 외로움 감소
            if (traits.contains(Trait.SENSITIVE)) dclean *= 1.2; // 더러워지기 민감

            dhunger *= stageMul; dfatigue *= stageMul; dclean *= stageMul; dhappy *= stageMul;

            set(Stat.HUNGER,  (int)Math.round(get(Stat.HUNGER)  + dhunger));
            set(Stat.FATIGUE, (int)Math.round(get(Stat.FATIGUE) + dfatigue));
            set(Stat.CLEAN,   (int)Math.round(get(Stat.CLEAN)   + dclean));
            set(Stat.HAPPY,   (int)Math.round(get(Stat.HAPPY)   + dhappy));

            // 건강 변화: 위험 조건이면 깎이고, 양호하면 소폭 회복
            boolean bad = get(Stat.HUNGER)>=80 || get(Stat.CLEAN)<=20 || get(Stat.HAPPY)<=20 || get(Stat.FATIGUE)>=80;
            double dhealth = bad ? -2.0 : +1.0;
            if (traits.contains(Trait.STOUT)) {
                if (dhealth > 0) dhealth *= 1.2; else dhealth *= 0.9;
            }
            set(Stat.HEALTH, (int)Math.round(get(Stat.HEALTH) + dhealth));

            // 상태이상 갱신
            refreshAilments();

            // 건강 0 지속 체크(엔딩용)
            if (get(Stat.HEALTH) <= 0) healthZeroSeconds++;
            else healthZeroSeconds = 0;
        }

        private void refreshAilments(){
            ailments.clear();
            if (get(Stat.HEALTH) <= 20) ailments.add(Ailment.SICK);
            if (get(Stat.FATIGUE) >= 80) ailments.add(Ailment.SLEEPY);
            if (get(Stat.HUNGER)  >= 80) ailments.add(Ailment.HUNGRY);
            if (get(Stat.CLEAN)   <= 20) ailments.add(Ailment.DIRTY);
            if (get(Stat.HAPPY)   <= 20) ailments.add(Ailment.SAD);
        }

        // ===== 행동 효과 =====
        void feed(){
            double v = 25;
            if (traits.contains(Trait.BIG_EATER)) v *= 1.2;
            set(Stat.HUNGER, get(Stat.HUNGER) - (int)Math.round(v));
        }
        void snack(){ // 간식: 행복 보너스, 과식 리스크는 생략
            set(Stat.HUNGER, get(Stat.HUNGER) - 15);
            set(Stat.HAPPY,  get(Stat.HAPPY)  + 10);
        }
        void play(){
            double happy = 25;
            if (traits.contains(Trait.SOCIAL)) happy *= 1.2;
            if (ailments.contains(Ailment.SICK) || ailments.contains(Ailment.SLEEPY)) happy *= 0.5;
            set(Stat.HAPPY,   get(Stat.HAPPY)   + (int)Math.round(happy));
            set(Stat.FATIGUE, get(Stat.FATIGUE) + 10);
            set(Stat.CLEAN,   get(Stat.CLEAN)   - 5);
        }
        void groom(){
            double clean = 35;
            if (traits.contains(Trait.SENSITIVE)) clean *= 1.2;
            set(Stat.CLEAN, get(Stat.CLEAN) + (int)Math.round(clean));
        }
        void sleep(){
            double rest = 50;
            if (traits.contains(Trait.NAPPER)) rest *= 1.25;
            set(Stat.FATIGUE, get(Stat.FATIGUE) - (int)Math.round(rest));
            set(Stat.HEALTH,  get(Stat.HEALTH)  + 5);
        }
        void hospital(){
            int heal = 40;
            if (traits.contains(Trait.STOUT)) heal = (int)Math.round(heal * 1.2);
            set(Stat.HEALTH, get(Stat.HEALTH) + heal);
            // 주요 상태이상 완화
            refreshAilments();
        }
        void cleanRoom(){ // 화장실/청소
            set(Stat.CLEAN, get(Stat.CLEAN) + 20);
        }
    }

    // ===== 액션/쿨타임/진행 =====
    static class ActionType {
        final String name;
        final int durationMs;
        final int cooldownMs;
        final Runnable apply;

        ActionType(String name, int durationMs, int cooldownMs, Runnable apply) {
            this.name = name; this.durationMs = durationMs; this.cooldownMs = cooldownMs; this.apply = apply;
        }
    }
    static class CooldownManager {
        private final Map<String, Long> nextReady = new HashMap<>();
        boolean ready(String key){
            return System.currentTimeMillis() >= nextReady.getOrDefault(key, 0L);
        }
        void start(String key, int cooldownMs){
            nextReady.put(key, System.currentTimeMillis() + cooldownMs);
        }
        int remainMs(String key){
            long r = nextReady.getOrDefault(key, 0L) - System.currentTimeMillis();
            return (int)Math.max(0, r);
        }
    }
    static class RunningAction {
        final ActionType type;
        int remainMs;
        RunningAction(ActionType type){ this.type = type; this.remainMs = type.durationMs; }
    }

    // ===== 랜덤 이벤트 =====
    static class EventManager {
        private final Random rnd = new Random();
        private int secSinceLast = 0;

        // 30초마다 이벤트 체크, 30% 확률로 발동
        void onTick(Cat cat, java.util.function.Consumer<String> log){
            secSinceLast++;
            if (secSinceLast >= 30){
                secSinceLast = 0;
                if (rnd.nextDouble() < 0.3){
                    int k = rnd.nextInt(3);
                    switch (k){
                        case 0 -> { // 구토 → 청결 -10, 건강 -5
                            cat.set(Stat.CLEAN, cat.get(Stat.CLEAN) - 10);
                            cat.set(Stat.HEALTH, cat.get(Stat.HEALTH) - 5);
                            log.accept("고양이가 구토했어요… (청결-10, 건강-5)");
                        }
                        case 1 -> { // 꾹꾹이 행복 +8, 피로 -3
                            cat.set(Stat.HAPPY, cat.get(Stat.HAPPY) + 8);
                            cat.set(Stat.FATIGUE, cat.get(Stat.FATIGUE) - 3);
                            log.accept("고양이가 꾹꾹이를 했어요! (행복+8, 피로-3)");
                        }
                        case 2 -> { // 장난감 파손 → 행복 -6, 청결 -6
                            cat.set(Stat.HAPPY, cat.get(Stat.HAPPY) - 6);
                            cat.set(Stat.CLEAN, cat.get(Stat.CLEAN) - 6);
                            log.accept("장난감이 부서졌어요… (행복-6, 청결-6)");
                        }
                    }
                }
            }
        }
    }

    // ====== 뷰 구성 ======
    private final JLabel lblTime = new JLabel("⏰ 00:00");
    private final JLabel lblTitle = new JLabel("고양이 키우기 (복잡 버전)", SwingConstants.CENTER);
    private final JLabel lblStage = new JLabel("아깽이", SwingConstants.RIGHT);
    private final JLabel lblStatus = new JLabel("어서와! 나와 놀자!", SwingConstants.LEFT);

    private final JLabel lblFace = new JLabel("😺", SwingConstants.CENTER);

    private final JProgressBar pbHunger  = makeBar("배고픔");
    private final JProgressBar pbClean   = makeBar("청결도");
    private final JProgressBar pbHappy   = makeBar("행복도");
    private final JProgressBar pbFatigue = makeBar("피로도");
    private final JProgressBar pbHealth  = makeBar("건강");

    private final DefaultListModel<String> ailModel = new DefaultListModel<>();
    private final JList<String> ailList = new JList<>(ailModel);

    private final JTextArea logArea = new JTextArea(7, 24);

    private final JProgressBar actionProgress = new JProgressBar(0, 100);
    private final JButton btnCancelAction = new JButton("취소");

    // 액션 버튼들
    private final JButton bFeed = new JButton("먹이");
    private final JButton bSnack= new JButton("간식");
    private final JButton bPlay = new JButton("놀기");
    private final JButton bGroom= new JButton("목욕");
    private final JButton bSleep= new JButton("재우기");
    private final JButton bHosp = new JButton("병원");
    private final JButton bClean= new JButton("청소");

    // ====== 컨트롤러/상태 ======
    private final Cat cat = new Cat();
    private final CooldownManager cooldown = new CooldownManager();
    private final EventManager events = new EventManager();
    private final javax.swing.Timer tickTimer;
    private final javax.swing.Timer actionTimer;

    private RunningAction running = null;
    private int seconds = 0;

    // 액션 타입 정의(소요/쿨타임/효과)
    private ActionType A_FEED, A_SNACK, A_PLAY, A_GROOM, A_SLEEP, A_HOSP, A_CLEAN;

    public CatSimComplex(){
        super("CatSim Complex (Single File)");

        // 상단 바
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 18f));
        lblTime.setFont(lblTime.getFont().deriveFont(Font.BOLD, 14f));
        lblStage.setFont(lblStage.getFont().deriveFont(Font.BOLD, 14f));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(6,6,6,6));
        top.add(lblTime, BorderLayout.WEST);
        top.add(lblTitle, BorderLayout.CENTER);
        top.add(lblStage, BorderLayout.EAST);

        // 좌(로그)
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("로그"));
        logScroll.setPreferredSize(new Dimension(260, 160));

        // 우(스탯 + 상태)
        JPanel stats = new JPanel(new GridLayout(5,1,6,6));
        stats.setBorder(new EmptyBorder(6,6,6,6));
        stats.add(wrap(pbHunger));
        stats.add(wrap(pbClean));
        stats.add(wrap(pbHappy));
        stats.add(wrap(pbFatigue));
        stats.add(wrap(pbHealth));

        ailList.setVisibleRowCount(5);
        JScrollPane ailScroll = new JScrollPane(ailList);
        ailScroll.setBorder(BorderFactory.createTitledBorder("상태이상"));
        JPanel east = new JPanel(new BorderLayout());
        east.add(stats, BorderLayout.CENTER);
        east.add(ailScroll, BorderLayout.SOUTH);

        // 중앙(고양이 + 진행바)
        lblFace.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        JPanel center = new JPanel(new BorderLayout(6,6));
        center.setBorder(new EmptyBorder(6,6,6,6));
        JPanel actPanel = new JPanel(new BorderLayout(6,6));
        actionProgress.setStringPainted(true);
        actPanel.add(actionProgress, BorderLayout.CENTER);
        actPanel.add(btnCancelAction, BorderLayout.EAST);
        btnCancelAction.setEnabled(false);
        center.add(lblFace, BorderLayout.CENTER);
        center.add(actPanel, BorderLayout.SOUTH);

        // 하단(액션바)
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        bottom.add(bFeed); bottom.add(bSnack); bottom.add(bPlay); bottom.add(bGroom);
        bottom.add(bSleep); bottom.add(bHosp); bottom.add(bClean);

        // 상태 라벨(좌 하단에 붙여 사용)
        JPanel west = new JPanel(new BorderLayout());
        JPanel statusWrap = new JPanel(new BorderLayout());
        statusWrap.setBorder(BorderFactory.createTitledBorder("상태"));
        statusWrap.add(lblStatus, BorderLayout.CENTER);
        west.add(statusWrap, BorderLayout.NORTH);
        west.add(logScroll, BorderLayout.CENTER);

        setLayout(new BorderLayout(8,8));
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(east, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        add(west, BorderLayout.WEST);

        // 액션 정의
        A_FEED  = new ActionType("먹이",   1500, 10000, ()->{ cat.feed();  log("먹이를 줬어요. (배고픔↓)"); });
        A_SNACK = new ActionType("간식",   1200, 20000, ()->{ cat.snack(); log("간식을 줬어요. (배고픔↓, 행복↑)"); });
        A_PLAY  = new ActionType("놀기",   5000, 15000, ()->{ cat.play();  log("놀아줬어요! (행복↑, 피로↑, 청결↓)"); });
        A_GROOM = new ActionType("목욕",   6000, 30000, ()->{ cat.groom(); log("목욕/빗질 완료. (청결↑)"); });
        A_SLEEP = new ActionType("재우기", 8000, 25000, ()->{ cat.sleep(); log("낮잠을 잤어요. (피로↓↓, 건강↑)"); });
        A_HOSP  = new ActionType("병원",   5000, 60000, ()->{ cat.hospital(); log("병원에 다녀왔어요. (건강↑, 상태 완화)"); });
        A_CLEAN = new ActionType("청소",   3000, 15000, ()->{ cat.cleanRoom(); log("방을 치웠어요. (청결↑)"); });

        // 버튼 핸들러
        bFeed.addActionListener(e -> tryRun(A_FEED));
        bSnack.addActionListener(e -> tryRun(A_SNACK));
        bPlay.addActionListener(e -> tryRun(A_PLAY));
        bGroom.addActionListener(e -> tryRun(A_GROOM));
        bSleep.addActionListener(e -> tryRun(A_SLEEP));
        bHosp.addActionListener(e -> tryRun(A_HOSP));
        bClean.addActionListener(e -> tryRun(A_CLEAN));

        btnCancelAction.addActionListener(e -> cancelRunning());

        // 메인 틱 타이머(1초)
        tickTimer = new javax.swing.Timer(1000, e -> {
            if (cat.isGameOver()){
                say("게임오버… 건강이 너무 약해졌어요.");
                ((javax.swing.Timer)e.getSource()).stop();
                disableAll();
                return;
            }

            cat.tick();
            events.onTick(cat, this::log);
            seconds++;
            refreshFace();
            refreshBars();
            refreshAilList();
            refreshTop();
            hintIfDanger();
        });
        tickTimer.start();

        // 액션 진행 타이머(50ms)
        actionTimer = new javax.swing.Timer(50, e -> {
            if (running == null) return;
            running.remainMs -= 50;
            if (running.remainMs < 0) running.remainMs = 0;
            int total = running.type.durationMs;
            int done = total - running.remainMs;
            int pct = (int)Math.round(100.0 * done / Math.max(1, total));
            actionProgress.setValue(pct);
            if (running.remainMs == 0){
                finishAction();
            }
        });
        actionTimer.start();

        // 초기 UI
        refreshTop();
        refreshBars();
        refreshFace();
        refreshAilList();
        say("특성: " + cat.traits());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 520);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ===== 컨트롤러 로직 =====
    private void tryRun(ActionType at){
        if (running != null){
            say("이미 진행 중인 행동이 있어요: " + running.type.name);
            return;
        }
        if (!cooldown.ready(at.name)){
            int ms = cooldown.remainMs(at.name);
            say(at.name + " 준비 중… " + (ms/1000) + "초 후 가능");
            return;
        }
        // 상태이상에 따른 제한(예시): SICK는 놀기 효율 저하만, 강제 제한은 하지 않음
        running = new RunningAction(at);
        btnCancelAction.setEnabled(true);
        actionProgress.setValue(0);
        say(at.name + " 시작!");
    }

    private void finishAction(){
        if (running == null) return;
        running.type.apply.run();
        cooldown.start(running.type.name, running.type.cooldownMs);
        say(running.type.name + " 완료!");
        running = null;
        btnCancelAction.setEnabled(false);
        actionProgress.setValue(0);
        refreshBars();
        refreshAilList();
    }

    private void cancelRunning(){
        if (running == null) return;
        say(running.type.name + " 취소됨");
        running = null;
        btnCancelAction.setEnabled(false);
        actionProgress.setValue(0);
    }

    private void disableAll(){
        for (JButton b : List.of(bFeed,bSnack,bPlay,bGroom,bSleep,bHosp,bClean)){
            b.setEnabled(false);
        }
        btnCancelAction.setEnabled(false);
    }

    // ===== View 갱신 =====
    private void refreshTop(){
        int m = seconds/60, s = seconds%60;
        lblTime.setText(String.format("⏰ %02d:%02d", m, s));
        lblStage.setText(switch(cat.stage()){
            case KITTEN -> "아깽이";
            case ADULT  -> "성묘";
            case SENIOR -> "노묘";
        });
    }

    private void refreshBars(){
        setBar(pbHunger,  cat.get(Stat.HUNGER));
        setBar(pbClean,   cat.get(Stat.CLEAN));
        setBar(pbHappy,   cat.get(Stat.HAPPY));
        setBar(pbFatigue, cat.get(Stat.FATIGUE));
        setBar(pbHealth,  cat.get(Stat.HEALTH));
    }

    private void refreshAilList(){
        ailModel.clear();
        List<Ailment> sorted = new ArrayList<>(cat.ailments());
        // 우선순위는 enum 선언 순서
        sorted.sort(Comparator.comparingInt(Enum::ordinal));
        for (Ailment a : sorted) ailModel.addElement(a.name());
    }

    private void refreshFace(){
        int health = cat.get(Stat.HEALTH);
        int happy  = cat.get(Stat.HAPPY);
        String face = (health < 30) ? "😿" : (happy > 60 ? "😺" : "😸");
        lblFace.setText(face);
    }

    private void hintIfDanger(){
        if (cat.get(Stat.HEALTH) <= 0){
            say("건강이 0이에요! 서둘러 돌봐주세요… (10초 지속 시 종료)");
        } else if (cat.get(Stat.HUNGER)>=80 || cat.get(Stat.CLEAN)<=20 || cat.get(Stat.HAPPY)<=20 || cat.get(Stat.FATIGUE)>=80) {
            say("컨디션이 안 좋아 보여… 행동 하나 해줘!");
        }
    }

    private void say(String msg){ lblStatus.setText("  " + msg); }
    private void log(String msg){
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private static JProgressBar makeBar(String name){
        JProgressBar pb = new JProgressBar(0, 100);
        pb.setStringPainted(true);
        pb.putClientProperty("name", name);
        return pb;
    }
    private JPanel wrap(JProgressBar pb){
        String name = (String) pb.getClientProperty("name");
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(" " + name + " "), BorderLayout.WEST);
        p.add(pb, BorderLayout.CENTER);
        return p;
    }
    private void setBar(JProgressBar pb, int v){ pb.setValue(v); pb.setString(String.valueOf(v)); }

    // ====== main ======
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CatSimComplex::new);
    }
}
