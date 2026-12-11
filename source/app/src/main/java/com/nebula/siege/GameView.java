package com.nebula.siege;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** 烽火攻城 · 横屏版：左营右城，三条路线，四类兵种 + 火计 / 擂鼓。 */
public class GameView extends View {

    static final int PLAYER = 0, ENEMY = 1;
    static final int SWORD = 0, ARCHER = 1, RAM = 2, CATAPULT = 3;
    static final int MENU = 0, PLAY = 1, PAUSED = 2, WIN = 3, LOSE = 4, ARMORY = 5;
    static final int MAX_LEVEL = 16, MAX_CITY = 5, MAX_HOUSE = 12, MAX_WEAPON = 5;
    static final int MAX_WALL = 5, MAX_TOWER = 5, MAX_GENERAL = 3;
    static final String[] G_NAME = {"铁壁将军", "神机军师", "疾风校尉"};
    static final String[] G_DESC = {"大营与士兵更耐打", "远程与破门伤害更高", "行军更快、军令恢复更快"};
    static final int[] G_COST = {1200, 1500, 1600};
    static final int[] G_ACCENT = {0xFF5CE1A0, 0xFF8FD3FF, 0xFFE8B45A};

    static final String[] T_NAME = {"刀盾兵", "弓箭手", "冲车", "投石车"};
    static final String[][] ERA_UNIT = {
            {"刀盾兵", "弓箭手", "冲车", "投石车"},
            {"火枪兵", "火铳手", "火药车", "火炮"},
            {"步枪兵", "机枪手", "装甲车", "榴弹炮"},
            {"特种兵", "狙击手", "坦克", "火箭炮"},
            {"机甲兵", "电磁狙", "重装战车", "轨道炮"},
            {"星甲兵", "等离子狙", "反重力战车", "湮灭炮"}
    };
    static final String[] T_ROLE = {"前排", "远程", "破门", "范围"};
    static final int[] T_COST = {18, 24, 40, 50};
    static final float[] T_HP = {120, 70, 340, 120};
    static final float[] T_SPEED = {46, 34, 18, 13};
    static final float[] T_ATK = {10, 13, 34, 28};
    static final float[] T_RANGE = {30, 150, 32, 230};
    static final float[] T_INTERVAL = {0.8f, 1.35f, 1.15f, 2.6f};
    static final String[] LEVEL_NAME = {"破门", "夺隘", "陷城", "火药", "铁流", "钢甲", "雷霆", "终局", "铁壁", "雷海", "天穹", "星门", "陨星", "熔核", "虚空", "终焉"};
    static final String[] LEVEL_ERA = {"冷兵器", "冷兵器", "冷兵器", "火器", "火器", "机械化", "现代", "未来", "现代", "未来", "星海", "星海", "星海", "星海", "星海", "星海"};
    static final int[] SKY_TOP = {0xFF0B1422, 0xFF141A22, 0xFF10161F, 0xFF0D1420, 0xFF0C101E, 0xFF0A0E1C};
    static final int[] SKY_MID = {0xFF2C3142, 0xFF33302C, 0xFF2A3038, 0xFF23303C, 0xFF22283C, 0xFF1B2340};
    static final int[] SKY_LOW = {0xFF7A4A3A, 0xFF7A5436, 0xFF6A5040, 0xFF4E5460, 0xFF4A4066, 0xFF3A2E62};
    static final int[] SKY_SUN = {0xFFD08A59, 0xFFD9A15C, 0xFFC9B07A, 0xFFB9C4D0, 0xFFAE9AE0, 0xFFB9A6FF};
    static final int[] FAR_HILL = {0x99353B4A, 0x993C3A34, 0x99363C42, 0x9938444E, 0x99413A56, 0x993B3460};
    static final int[] NEAR_HILL = {0xCC242A36, 0xCC2B2822, 0xCC262C33, 0xCC27313C, 0xCC2E2840, 0xCC2A2348};

    static final float[] ERA_HP = {1f, 1.08f, 1.18f, 1.30f, 1.44f, 1.60f};
    static final float[] ERA_ATK = {1f, 1.06f, 1.14f, 1.24f, 1.36f, 1.50f};

    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path = new Path();
    final RectF rect = new RectF();
    final Random rnd = new Random();

    float density;
    int W, H;
    float fieldTop, fieldBottom, panelY, cardTop, cardH;
    float menuLeftW, menuRightX, menuRightW;
    float gateX, campX, gateMax, gateHp, campMax, campHp;
    float placeMinX, placeMaxX;
    float food, foodMax = 100, foodRegen = 7.2f;
    float spawnTimer, towerTimer, abilityCd, buffCd, buffTimer, skillCd, skillTimer, shieldTimer, chargeTimer, shake, flash;
    int battleSpeed = 1;
    float morale, introT, speedBonusGold, bossWarn;
    String waveBanner = "";
    float waveBannerT;
    float bestMorale;
    float time, cloudT, gateHitT, campHitT, laneFlash;
    int level = 1, wave, maxWaves, unlocked = 1;
    int coins = 800, cityLevel = 1, houses = 0, selectedLevel = 1;
    int wallLevel = 0, towerLevel = 0, general = -1, bossBonus = 0;
    final boolean[] generalUnlocked = new boolean[MAX_GENERAL];
    final int[] stars = new int[MAX_LEVEL];
    boolean popupOpen = false;
    int popupTab = 0;
    final int[] weapon = new int[4];
    long lastTax = 0;
    int state = MENU;
    int spawnLane = 1;
    int lastCard = -1;
    boolean dragging = false;
    int dragType = -1;
    float dragX, dragY;
    String toastText = "";
    float toastTime = 0;
    float cardFlash;
    long lastFrame;

    final float[] laneY = new float[3];
    final List<Unit> units = new ArrayList<>();
    final List<Effect> effects = new ArrayList<>();
    final List<Particle> particles = new ArrayList<>();
    final List<FloatText> floats = new ArrayList<>();
    final RectF[] cards = new RectF[4];
    final RectF abilityRect = new RectF();
    final RectF buffRect = new RectF();
    final RectF pauseRect = new RectF();
    final RectF[] levelRects = new RectF[MAX_LEVEL];
    final RectF[] cityButtons = new RectF[4];
    final RectF[] weaponRects = new RectF[4];
    final RectF startRect = new RectF();
    final RectF armoryBackRect = new RectF();
    final RectF popupRect = new RectF();
    final RectF castleHot = new RectF();
    final RectF houseHot = new RectF();
    final RectF popupCloseRect = new RectF();
    RectF generalTabRect = new RectF();
    final RectF[] popupTabRects = new RectF[3];
    final RectF[] generalRects = new RectF[MAX_GENERAL];
    RectF wallRect = new RectF();
    RectF towerRect = new RectF();
    RectF skillRect = new RectF();
    RectF speedRect = new RectF();
    RectF defInfoRect = new RectF();

    SharedPreferences prefs;

    static final class Unit {
        int side, type;
        float x, y, hp, maxHp, speed, atk, range, interval, cd, anim, hitFlash, swing;
        boolean dead, boss;
        Unit(int s, int t) { side = s; type = t; }
    }

    static final class Effect {
        int type;
        float x1, y1, x2, y2, life, maxLife, radius;
        Effect(int t, float a, float b, float c, float d, float l, float r) {
            type = t; x1 = a; y1 = b; x2 = c; y2 = d; life = maxLife = l; radius = r;
        }
    }

    static final class Particle {
        float x, y, vx, vy, life, maxLife, size;
        int color;
        Particle(float a, float b, float c, float d, float l, float sz, int col) {
            x = a; y = b; vx = c; vy = d; life = maxLife = l; size = sz; color = col;
        }
    }

    static final class FloatText {
        float x, y, life, maxLife;
        String text;
        int color;
        FloatText(float a, float b, String s, int col) {
            x = a; y = b; text = s; color = col; life = maxLife = 0.8f;
        }
    }

    public GameView(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        prefs = c.getSharedPreferences("flame_siege", Context.MODE_PRIVATE);
        unlocked = clamp(prefs.getInt("unlocked", 1), 1, MAX_LEVEL);
        coins = Math.max(0, prefs.getInt("coins", 800));
        cityLevel = clamp(prefs.getInt("cityLevel", 1), 1, MAX_CITY);
        houses = clamp(prefs.getInt("houses", 0), 0, MAX_HOUSE);
        for (int i = 0; i < 4; i++) weapon[i] = clamp(prefs.getInt("weapon" + i, 0), 0, MAX_WEAPON);
        wallLevel = clamp(prefs.getInt("wallLevel", 0), 0, MAX_WALL);
        towerLevel = clamp(prefs.getInt("towerLevel", 0), 0, MAX_TOWER);
        general = clamp(prefs.getInt("general", -1), -1, MAX_GENERAL - 1);
        for (int i = 0; i < MAX_GENERAL; i++) generalUnlocked[i] = prefs.getBoolean("generalUnlocked" + i, false);
        if (general >= 0) generalUnlocked[general] = true;
        for (int i = 0; i < MAX_LEVEL; i++) stars[i] = clamp(prefs.getInt("stars" + i, 0), 0, 3);
        lastTax = prefs.getLong("lastTax", 0);
        selectedLevel = clamp(prefs.getInt("selectedLevel", 1), 1, unlocked);
        stroke.setStyle(Paint.Style.STROKE);
        resetLevel(1, false);
        setFocusable(true);
        setFocusableInTouchMode(true);
    }

    float dp(float v) { return v * density; }

    int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    boolean hit(RectF r, float x, float y) {
        float pad = dp(4);
        return x >= r.left - pad && x <= r.right + pad && y >= r.top - pad && y <= r.bottom + pad;
    }

    int eraOf(int lv) {
        if (lv <= 3) return 0;
        if (lv <= 5) return 1;
        if (lv == 6) return 2;
        if (lv == 7) return 3;
        if (lv <= 10) return 4;
        return 5;
    }

    String unitName(int type, int era) { return ERA_UNIT[clamp(era, 0, 5)][type]; }

    int houseCost() { return 420 + houses * 260; }
    int cityCost() { return 900 * cityLevel; }
    int weaponCost(int type) { return 320 + weapon[type] * 280; }
    int wallCost() { return 700 + wallLevel * 500; }
    int towerCost() { return 850 + towerLevel * 450; }
    int taxAmount() { return houses * 55 + cityLevel * 45; }
    int winReward() { return 300 + level * 90 + houses * 25 + cityLevel * 30; }
    float wallBonus() { return wallLevel * 0.18f; }
    float towerDamage() { return 12 + towerLevel * 10; }
    float campBonus() { return (1f + wallBonus()) * (general == 0 ? 1.15f : 1f); }

    void saveProgress() {
        SharedPreferences.Editor e = prefs.edit();
        e.putInt("unlocked", unlocked).putInt("coins", coins)
                .putInt("cityLevel", cityLevel).putInt("houses", houses)
                .putInt("selectedLevel", selectedLevel).putLong("lastTax", lastTax);
        for (int i = 0; i < 4; i++) e.putInt("weapon" + i, weapon[i]);
        e.putInt("wallLevel", wallLevel).putInt("towerLevel", towerLevel).putInt("general", general);
        for (int i = 0; i < MAX_GENERAL; i++) e.putBoolean("generalUnlocked" + i, generalUnlocked[i]);
        for (int i = 0; i < MAX_LEVEL; i++) e.putInt("stars" + i, stars[i]);
        e.apply();
    }

    void resetLevel(int lv, boolean start) {
        level = clamp(lv, 1, MAX_LEVEL);
        gateMax = 820 + level * 360;
        gateHp = gateMax;
        campMax = (460 + level * 40 + cityLevel * 30) * campBonus();
        campHp = campMax;
        food = 56;
        spawnTimer = 2.3f;
        towerTimer = 1.1f;
        abilityCd = 0;
        buffCd = 0;
        buffTimer = 0;
        skillCd = 0;
        skillTimer = 0;
        shieldTimer = 0;
        chargeTimer = 0;
        battleSpeed = 1;
        morale = 0;
        bestMorale = 0;
        introT = 2.6f;
        speedBonusGold = 0;
        bossWarn = 0;
        waveBanner = "";
        waveBannerT = 0;
        shake = 0;
        flash = 0;
        gateHitT = 0;
        campHitT = 0;
        laneFlash = 0;
        time = 0;
        wave = 0;
        spawnLane = 1;
        maxWaves = 3 + Math.min(level, 5);
        dragging = false;
        dragType = -1;
        toastTime = 0;
        bossBonus = 0;
        popupOpen = false;
        popupTab = 0;
        foodRegen = 7.2f + cityLevel * 0.8f + (general == 2 ? 1.2f : 0f);
        units.clear();
        effects.clear();
        particles.clear();
        floats.clear();
        lastCard = -1;
        state = start ? PLAY : MENU;
        lastFrame = System.currentTimeMillis();
        invalidate();
    }

    void startLevel(int lv) {
        selectedLevel = clamp(lv, 1, MAX_LEVEL);
        saveProgress();
        resetLevel(selectedLevel, true);
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    void pauseGame() {
        dragging = false;
        if (state == PLAY) state = PAUSED;
    }

    void resumeGame() { lastFrame = System.currentTimeMillis(); }

    boolean handleBack() {
        if (state == PLAY) { dragging = false; state = PAUSED; invalidate(); return true; }
        if (state == MENU && popupOpen) { popupOpen = false; invalidate(); return true; }
        if (state == ARMORY) { state = MENU; popupOpen = false; saveProgress(); invalidate(); return true; }
        if (state == PAUSED || state == WIN || state == LOSE) { state = MENU; invalidate(); return true; }
        return false;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        W = w; H = h;
        panelY = H - dp(94);
        fieldTop = dp(64);
        fieldBottom = panelY - dp(2);
        gateX = W - dp(108);
        campX = dp(106);
        placeMinX = campX + dp(22);
        placeMaxX = Math.min(W * 0.46f, gateX - dp(190));
        float fh = fieldBottom - fieldTop;
        laneY[0] = fieldTop + fh * 0.25f;
        laneY[1] = fieldTop + fh * 0.50f;
        laneY[2] = fieldTop + fh * 0.75f;
        cardTop = panelY + dp(8);
        cardH = dp(80);

        float m = dp(10), gap = dp(7);
        float cw = (W - m * 2 - gap * 3) / 4f;
        for (int i = 0; i < 4; i++) {
            cards[i] = new RectF(m + i * (cw + gap), cardTop, m + i * (cw + gap) + cw, cardTop + cardH);
        }
        abilityRect.set(W - dp(206), panelY - dp(37), W - dp(106), panelY - dp(7));
        buffRect.set(W - dp(308), panelY - dp(37), W - dp(210), panelY - dp(7));
        pauseRect.set(W - dp(50), dp(12), W - dp(14), dp(48));
        speedRect.set(W - dp(104), dp(12), W - dp(60), dp(48));
        skillRect.set(W - dp(402), panelY - dp(37), W - dp(312), panelY - dp(7));

        menuLeftW = Math.min(dp(220), W * 0.33f);
        float leftX = dp(10);
        menuRightX = leftX + menuLeftW + dp(12);
        menuRightW = W - menuRightX - dp(10);
        float gapL = dp(6);
        float lw = (menuRightW - gapL * 3) / 4f;
        float lh = MAX_LEVEL > 8 ? dp(40) : dp(52);
        for (int i = 0; i < MAX_LEVEL; i++) {
            int row = i / 4, col = i % 4;
            float x = menuRightX + col * (lw + gapL);
            float y = (MAX_LEVEL > 8 ? dp(88) : dp(96)) + row * (lh + dp(5));
            levelRects[i] = new RectF(x, y, x + lw, y + lh);
        }
        startRect.set(menuRightX, H - dp(52), menuRightX + menuRightW, H - dp(8));
        popupRect.set(leftX + dp(10), dp(58), leftX + menuLeftW - dp(10), H - dp(8));
        castleHot.set(popupRect.left + dp(12), popupRect.top + dp(16), popupRect.right - dp(12), popupRect.top + dp(82));
        houseHot.set(popupRect.left + dp(12), popupRect.top + dp(104), popupRect.right - dp(12), popupRect.top + dp(170));
        popupCloseRect.set(popupRect.right - dp(40), popupRect.top + dp(8), popupRect.right - dp(10), popupRect.top + dp(36));

        float tabY = popupRect.top + dp(10);
        float tabH = dp(26);
        float tabGap = dp(5);
        float tabsRight = popupRect.right - dp(44);
        float tabW = (tabsRight - (popupRect.left + dp(12)) - tabGap * 2) / 3f;
        for (int i = 0; i < 3; i++) {
            float l = popupRect.left + dp(12) + i * (tabW + tabGap);
            popupTabRects[i] = new RectF(l, tabY, l + tabW, tabY + tabH);
        }

        float contentTop = popupRect.top + dp(48);
        float contentBottom = popupRect.bottom - dp(14);
        float rowGap = dp(8);
        float rowH = (contentBottom - contentTop - rowGap * 4) / 5f;
        for (int r = 0; r < 5; r++) {
            float y = contentTop + r * (rowH + rowGap);
            RectF rr = new RectF(popupRect.left + dp(12), y, popupRect.right - dp(12), y + rowH);
            if (r == 0) cityButtons[1] = rr;
            if (r == 1) wallRect = rr;
            if (r == 2) towerRect = rr;
            if (r == 3) cityButtons[2] = rr;
            if (r == 4) generalTabRect = rr;
        }
        cityButtons[0] = new RectF(popupRect.left + dp(12), contentTop, popupRect.right - dp(12), contentTop + rowH);
        cityButtons[3] = new RectF(popupRect.left + dp(12), contentTop + rowH + rowGap, popupRect.right - dp(12), contentTop + rowH * 2 + rowGap);
        defInfoRect.set(popupRect.left + dp(12), contentTop + (rowH + rowGap) * 2, popupRect.right - dp(12), contentTop + rowH * 3 + rowGap * 2);

        float gh = (contentBottom - contentTop - rowGap * 2) / 3f;
        for (int i = 0; i < MAX_GENERAL; i++) {
            float y = contentTop + i * (gh + rowGap);
            generalRects[i] = new RectF(popupRect.left + dp(12), y, popupRect.right - dp(12), y + gh);
        }

        for (int i = 0; i < 4; i++) {
            float y = armoryRowTop(i);
            weaponRects[i] = new RectF(W - dp(118), y + dp(5), W - dp(30), y + dp(34));
        }
        armoryBackRect.set(W / 2f - dp(100), H - dp(54), W / 2f + dp(100), H - dp(10));
        lastFrame = System.currentTimeMillis();
    }

    @Override
    public void onDraw(Canvas c) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, Math.max(0f, (now - lastFrame) / 1000f));
        lastFrame = now;
        cloudT += dt;
        if (state == PLAY) update(dt * battleSpeed);
        updateVisuals(dt);
        if (state == MENU || state == ARMORY) {
            drawCityBackdrop(c);
            if (state == MENU) drawMenu(c);
            else drawArmory(c);
        } else {
            drawScene(c);
            drawHud(c);
            drawWaveBanner(c);
            drawIntro(c);
            if (state == PAUSED) drawPause(c);
            else if (state == WIN) drawResult(c, true);
            else if (state == LOSE) drawResult(c, false);
        }
        postInvalidateOnAnimation();
    }

    // ------------------------------------------------------------------ update

    void update(float dt) {
        time += dt;
        food = Math.min(foodMax, food + foodRegen * dt);
        abilityCd = Math.max(0, abilityCd - dt);
        buffCd = Math.max(0, buffCd - dt);
        buffTimer = Math.max(0, buffTimer - dt);
        skillCd = Math.max(0, skillCd - dt);
        skillTimer = Math.max(0, skillTimer - dt);
        shieldTimer = Math.max(0, shieldTimer - dt);
        chargeTimer = Math.max(0, chargeTimer - dt);
        cardFlash = Math.max(0, cardFlash - dt);
        gateHitT = Math.max(0, gateHitT - dt);
        campHitT = Math.max(0, campHitT - dt);
        laneFlash = Math.max(0, laneFlash - dt);
        introT = Math.max(0, introT - dt);
        bossWarn = Math.max(0, bossWarn - dt);
        waveBannerT = Math.max(0, waveBannerT - dt);
        morale = Math.max(0, morale - 2.2f * dt);
        bestMorale = Math.max(bestMorale, morale);

        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            spawnWave();
            wave++;
            spawnTimer = wave < maxWaves ? Math.max(8.0f, 10.2f - level * 0.3f) : 13.2f;
        }

        towerTimer -= dt;
        if (towerTimer <= 0) {
            towerTimer = 1.75f;
            towerFire();
            if (towerLevel > 0) defenseTowerFire();
        }

        for (Unit u : units) if (!u.dead) updateUnit(u, dt);
        Iterator<Unit> it = units.iterator();
        while (it.hasNext()) if (it.next().dead) it.remove();

        if (gateHp <= 0) {
            gateHp = 0;
            state = WIN;
            unlocked = Math.max(unlocked, Math.min(MAX_LEVEL, level + 1));
            int earnedStars = campHp >= campMax * 0.8f ? 3 : (campHp >= campMax * 0.5f ? 2 : 1);
            stars[level - 1] = Math.max(stars[level - 1], earnedStars);
            float par = 95f + level * 7f;
            speedBonusGold = time <= par ? 120 + level * 20 : 0;
            coins += winReward() + earnedStars * 60 + bossBonus + (int) speedBonusGold;
            selectedLevel = Math.min(unlocked, level + 1);
            saveProgress();
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        } else if (campHp <= 0) {
            campHp = 0;
            state = LOSE;
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
        if (shake > 0) shake = Math.max(0, shake - dt * 42);
        if (flash > 0) flash = Math.max(0, flash - dt * 2.8f);
    }

    void updateVisuals(float dt) {
        toastTime = Math.max(0, toastTime - dt);
        for (Effect e : effects) e.life -= dt;
        Iterator<Effect> ei = effects.iterator();
        while (ei.hasNext()) if (ei.next().life <= 0) ei.remove();

        for (Particle pt : particles) {
            pt.life -= dt;
            pt.x += pt.vx * dt;
            pt.y += pt.vy * dt;
            pt.vy += dp(34) * dt;
        }
        Iterator<Particle> pi = particles.iterator();
        while (pi.hasNext()) if (pi.next().life <= 0) pi.remove();

        for (FloatText ft : floats) {
            ft.life -= dt;
            ft.y -= dp(18) * dt;
        }
        Iterator<FloatText> fi = floats.iterator();
        while (fi.hasNext()) if (fi.next().life <= 0) fi.remove();
    }

    void spawnWave() {
        waveBanner = wave + 1 >= maxWaves ? "最终波 · 敌将出击" : "第 " + (wave + 1) + " 波";
        waveBannerT = 1.6f;
        int era = eraOf(level);
        boolean finalWave = wave >= maxWaves - 1;
        int n = 2 + Math.min(level, 3) + (wave % 2);
        for (int i = 0; i < n; i++) {
            int lane = (i + wave) % 3;
            int type = (wave % 3 == 0 && i == 0) ? ARCHER : SWORD;
            if (level >= 4 && i == n - 1) type = CATAPULT;
            if (level >= 6 && i == 1) type = RAM;
            Unit u = new Unit(ENEMY, type);
            u.x = gateX + dp(12) + rnd.nextFloat() * dp(8);
            u.y = laneY[lane] + rnd.nextFloat() * dp(6) - dp(3);
            u.maxHp = T_HP[u.type] * ERA_HP[era] * (1f + level * 0.07f);
            u.hp = u.maxHp;
            u.speed = T_SPEED[u.type] * 0.92f;
            u.atk = T_ATK[u.type] * ERA_ATK[era] * (1f + level * 0.05f);
            u.range = T_RANGE[u.type];
            u.interval = T_INTERVAL[u.type];
            u.cd = 0.5f;
            if (finalWave && i == n - 1) {
                u.boss = true;
                bossWarn = 2.4f;
                u.maxHp *= 2.4f;
                u.hp = u.maxHp;
                u.atk *= 1.25f;
                u.speed *= 0.9f;
                u.range += dp(8);
            }
            units.add(u);
        }
    }

    void defenseTowerFire() {
        float tx = dp(14), ty = fieldTop + dp(12);
        Unit best = null;
        float bd = 1e9f;
        for (Unit u : units) {
            if (u.side != ENEMY || u.dead) continue;
            float d = dist(tx, ty, u.x, u.y);
            if (d < bd) { bd = d; best = u; }
        }
        if (best != null && bd < W * 0.62f) {
            effects.add(new Effect(1, tx, ty - dp(18), best.x, best.y - dp(4), 0.2f, 0));
            damageUnit(best, towerDamage());
            sparks(best.x, best.y - dp(4), 4, 0xFFD7D9D2);
        }
    }

    void towerFire() {
        for (int i = 0; i < 2; i++) {
            float tx = gateX + dp(24);
            float ty = i == 0 ? fieldTop + dp(28) : fieldBottom - dp(26);
            Unit best = null;
            float bd = 1e9f;
            for (Unit u : units) {
                if (u.side != PLAYER || u.dead) continue;
                float d = dist(tx, ty, u.x, u.y);
                if (d < bd) { bd = d; best = u; }
            }
            if (best != null && bd < W * 0.74f) {
                effects.add(new Effect(1, tx, ty, best.x, best.y - dp(4), 0.2f, 0));
                damageUnit(best, (8 + level * 2) * ERA_ATK[eraOf(level)]);
            }
        }
    }

    void updateUnit(Unit u, float dt) {
        u.anim += dt;
        u.cd -= dt;
        u.hitFlash = Math.max(0, u.hitFlash - dt);
        u.swing = Math.max(0, u.swing - dt);
        Unit target = nearestEnemy(u);
        if (target != null) {
            float d = dist(u.x, u.y, target.x, target.y);
            if (d <= u.range) {
                if (u.cd <= 0) {
                    u.cd = u.interval;
                    attackUnit(u, target);
                }
            } else {
                moveToward(u, target.x, target.y, dt);
            }
            return;
        }
        if (u.side == PLAYER) {
            float stop = gateX - u.range;
            if (u.x < stop) u.x += u.speed * dt;
            else if (u.cd <= 0) { u.cd = u.interval; hitGate(u); }
        } else {
            float stop = campX + u.range;
            if (u.x > stop) u.x -= u.speed * dt;
            else if (u.cd <= 0) { u.cd = u.interval; hitCamp(u); }
        }
    }

    Unit nearestEnemy(Unit u) {
        Unit best = null;
        float bd = 1e9f;
        for (Unit v : units) {
            if (v.dead || v.side == u.side) continue;
            float d = dist(u.x, u.y, v.x, v.y);
            if (d < bd) { bd = d; best = v; }
        }
        return best;
    }

    void moveToward(Unit u, float tx, float ty, float dt) {
        float dx = tx - u.x;
        float dy = ty - u.y;
        float d = (float) Math.hypot(dx, dy);
        if (d < 0.001f) return;
        float step = u.speed * dt * (u.side == PLAYER && chargeTimer > 0 ? 1.6f : 1f);
        u.x += dx / d * step;
        u.y += dy / d * step;
        u.x = Math.max(campX + dp(10), Math.min(gateX - dp(4), u.x));
        u.y = Math.max(fieldTop + dp(10), Math.min(fieldBottom - dp(10), u.y));
    }

    void attackUnit(Unit u, Unit target) {
        float dmg = u.atk * (u.side == PLAYER && buffTimer > 0 ? 1.5f : 1f) * (u.side == PLAYER && chargeTimer > 0 ? 1.25f : 1f)
                * (u.side == PLAYER ? 1f + morale / 100f * 0.25f : 1f);
        u.swing = 0.22f;
        if (u.type == ARCHER) {
            effects.add(new Effect(1, u.x + (u.side == PLAYER ? dp(8) : -dp(8)), u.y - dp(9), target.x, target.y - dp(5), 0.2f, 0));
            damageUnit(target, dmg);
        } else if (u.type == CATAPULT) {
            effects.add(new Effect(2, target.x, target.y - dp(5), target.x, target.y - dp(5), 0.3f, dp(52)));
            damageArea(target.x, target.y - dp(5), dp(52), dmg, u.side);
        } else {
            effects.add(new Effect(0, u.x + (u.side == PLAYER ? dp(10) : -dp(10)), u.y - dp(9), target.x, target.y - dp(5), 0.16f, 0));
            damageUnit(target, dmg);
        }
    }

    void hitGate(Unit u) {
        float mul = u.type == RAM ? 3.1f : (u.type == CATAPULT ? 1.45f : 1f);
        float dmg = u.atk * mul * (buffTimer > 0 ? 1.5f : 1f);
        gateHp -= dmg;
        gateHitT = 0.16f;
        shake = Math.min(dp(7), shake + (u.type == RAM ? dp(4) : dp(1.5f)));
        effects.add(new Effect(u.type == CATAPULT ? 2 : 0, u.x + dp(10), u.y - dp(9),
                gateX + dp(16), u.y - dp(10), u.type == CATAPULT ? 0.34f : 0.18f,
                u.type == CATAPULT ? dp(54) : 0));
        floats.add(new FloatText(gateX - dp(8), u.y - dp(27), "-" + (int) dmg, 0xFFFFC857));
        if (u.type == CATAPULT) damageArea(gateX, u.y, dp(54), dmg * 0.55f, PLAYER);
        sparks(gateX, u.y - dp(8), 7, 0xFFE8B45A);
        if (u.type == RAM) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    void hitCamp(Unit u) {
        float dmg = u.atk * (u.type == RAM ? 2.2f : 1f);
        campHp -= dmg;
        campHitT = 0.16f;
        shake = Math.min(dp(7), shake + dp(2));
        effects.add(new Effect(0, u.x - dp(10), u.y - dp(6), campX, u.y - dp(10), 0.18f, 0));
        floats.add(new FloatText(campX + dp(8), u.y - dp(27), "-" + (int) dmg, 0xFFE36B4A));
        sparks(campX, u.y - dp(8), 6, 0xFFD65A3A);
    }

    void damageUnit(Unit u, float dmg) {
        if (u.dead) return;
        if (u.side == PLAYER && shieldTimer > 0) dmg *= 0.7f;
        u.hp -= dmg;
        u.hitFlash = 0.16f;
        floats.add(new FloatText(u.x, u.y - dp(25), "-" + (int) dmg,
                u.side == PLAYER ? 0xFFD65A3A : 0xFFFFC857));
        if (u.hp <= 0) {
            u.dead = true;
            if (u.side == ENEMY) {
                morale = Math.min(100, morale + (u.boss ? 34 : 7));
                bestMorale = Math.max(bestMorale, morale);
            } else {
                morale = Math.max(0, morale - 6);
            }
            sparks(u.x, u.y - dp(6), u.boss ? 18 : 8, u.side == PLAYER ? 0xFF6FD6FF : 0xFFE36B4A);
            if (u.boss) {
                bossBonus += 220;
                floats.add(new FloatText(u.x, u.y - dp(44), "敌将溃败 +220", 0xFFFFC857));
            }
        }
    }

    void damageArea(float x, float y, float radius, float dmg, int side) {
        for (Unit v : units) {
            if (v.dead || v.side == side) continue;
            if (dist(x, y, v.x, v.y) <= radius) damageUnit(v, dmg);
        }
        sparks(x, y, 12, 0xFFE8B45A);
    }

    void castDrum() {
        if (state != PLAY || buffCd > 0 || food < 30) return;
        food -= 30;
        buffCd = 22;
        buffTimer = 10;
        effects.add(new Effect(2, campX, laneY[1], campX, laneY[1], 0.45f, dp(74)));
        sparks(campX, laneY[1], 16, 0xFF5CE1A0);
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    void castFire() {
        if (state != PLAY || abilityCd > 0 || food < 35) return;
        food -= 35;
        abilityCd = general == 1 ? 13.5f : 18f;
        gateHp -= 72;
        damageArea(gateX, laneY[1], dp(102), 54, PLAYER);
        effects.add(new Effect(2, gateX, laneY[1], gateX, laneY[1], 0.6f, dp(102)));
        flash = 1;
        shake = dp(7);
        sparks(gateX, laneY[1], 24, 0xFFE85A2A);
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    String skillName() {
        if (general == 0) return "铁壁";
        if (general == 1) return "火箭";
        if (general == 2) return "冲锋";
        return "主将";
    }

    String skillDesc() {
        if (general == 0) return "全军减伤30% 8s + 大营回血";
        if (general == 1) return "火箭雨 全场敌军重创";
        if (general == 2) return "全军移速+60% 攻击+25% 8s";
        return "先到点将台任命主将";
    }

    void castSkill() {
        if (state != PLAY) return;
        if (general < 0) { showToast("先到点将台任命主将"); return; }
        if (skillCd > 0) { showToast("主将技能冷却中"); return; }
        if (general == 0) {
            shieldTimer = 8;
            skillTimer = 8;
            for (Unit u : units) if (u.side == PLAYER && !u.dead) u.hp = Math.min(u.maxHp, u.hp + u.maxHp * 0.25f);
            campHp = Math.min(campMax, campHp + campMax * 0.08f);
            effects.add(new Effect(2, campX, laneY[1], campX, laneY[1], 0.6f, dp(96)));
            sparks(campX, laneY[1], 22, 0xFF5CE1A0);
        } else if (general == 1) {
            for (Unit u : units) if (u.side != PLAYER && !u.dead) damageUnit(u, 62);
            for (int i = 0; i < 3; i++) {
                effects.add(new Effect(2, gateX - dp(70), laneY[i], gateX - dp(70), laneY[i], 0.55f, dp(110)));
                sparks(gateX - dp(70), laneY[i], 18, 0xFFFF8A32);
            }
            flash = 1;
            shake = dp(6);
        } else {
            chargeTimer = 8;
            skillTimer = 8;
            effects.add(new Effect(2, campX, laneY[1], campX, laneY[1], 0.5f, dp(86)));
            sparks(campX, laneY[1], 26, 0xFF8FD3FF);
        }
        skillCd = 30;
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    void beginDrag(int type, float x, float y) {
        if (state != PLAY || type < 0 || type > 3) return;
        if (food < T_COST[type]) {
            showToast("军令不足");
            return;
        }
        dragging = true;
        dragType = type;
        dragX = x;
        dragY = y;
        lastCard = type;
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        invalidate();
    }

    void dropDrag(float x, float y) {
        if (!dragging) return;
        if (x < placeMinX || x > placeMaxX || y < fieldTop + dp(8) || y > fieldBottom - dp(8)) {
            dragging = false;
            dragType = -1;
            showToast("只能放在左侧绿色部署区");
            invalidate();
            return;
        }
        if (dragType < 0 || food < T_COST[dragType]) {
            dragging = false;
            dragType = -1;
            showToast("军令不足");
            invalidate();
            return;
        }
        int type = dragType;
        food -= T_COST[type];
        spawnUnit(type, x, y);
        lastCard = type;
        cardFlash = 0.22f;
        dragging = false;
        dragType = -1;
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        invalidate();
    }

    void spawnUnit(int type, float x, float y) {
        int era = eraOf(level);
        Unit u = new Unit(PLAYER, type);
        u.x = Math.max(placeMinX, Math.min(placeMaxX, x));
        u.y = Math.max(fieldTop + dp(12), Math.min(fieldBottom - dp(12), y));
        u.maxHp = T_HP[type] * ERA_HP[era] * (1f + cityLevel * 0.03f + (general == 0 ? 0.12f : 0f));
        u.hp = u.maxHp;
        u.speed = T_SPEED[type] * (general == 2 ? 1.15f : 1f);
        float generalAtk = general == 1 && type != SWORD ? 0.18f : 0f;
        u.atk = T_ATK[type] * ERA_ATK[era] * (1f + weapon[type] * 0.12f + generalAtk);
        u.range = T_RANGE[type];
        u.interval = T_INTERVAL[type];
        u.cd = 0.45f;
        units.add(u);
        sparks(u.x, u.y - dp(6), 6, 0xFF5CE1A0);
    }

    void showToast(String text) {
        toastText = text;
        toastTime = 1.6f;
        invalidate();
    }

    float dist(float x1, float y1, float x2, float y2) { return (float) Math.hypot(x2 - x1, y2 - y1); }

    void sparks(float x, float y, int n, int color) {
        for (int i = 0; i < n; i++) {
            float a = rnd.nextFloat() * 6.28f;
            float sp = dp(16 + rnd.nextFloat() * 42);
            particles.add(new Particle(x, y, (float) Math.cos(a) * sp, (float) Math.sin(a) * sp,
                    0.35f + rnd.nextFloat() * 0.4f, dp(1.4f + rnd.nextFloat() * 2.4f), color));
        }
    }

    // ------------------------------------------------------------------ draw

    void drawScene(Canvas c) {
        c.save();
        float ox = shake > 0 ? (rnd.nextFloat() * 2 - 1) * shake : 0;
        float oy = shake > 0 ? (rnd.nextFloat() * 2 - 1) * shake * 0.5f : 0;
        c.translate(ox, oy);
        drawBattlefield(c);
        for (Unit u : units) drawUnit(c, u);
        drawEffects(c);
        drawParticles(c);
        drawFloats(c);
        if (dragging) drawDragLayer(c);
        c.restore();
        if (flash > 0) {
            p.setColor(((int) (flash * 70) << 24) | 0xE85A2A);
            c.drawRect(0, 0, W, H, p);
        }
        drawVignette(c);
        drawToast(c);
    }

    void drawDragLayer(Canvas c) {
        rect.set(placeMinX, fieldTop + dp(8), placeMaxX, fieldBottom - dp(8));
        p.setColor(0x225CE1A0);
        c.drawRoundRect(rect, dp(8), dp(8), p);
        stroke.setColor(0xAA5CE1A0);
        stroke.setStrokeWidth(dp(1.5f));
        stroke.setPathEffect(new DashPathEffect(new float[]{dp(9), dp(6)}, cloudT * dp(18)));
        c.drawRoundRect(rect, dp(8), dp(8), stroke);
        stroke.setPathEffect(null);

        txt.setColor(0xCC5CE1A0);
        txt.setTextSize(dp(8));
        txt.setTextAlign(Paint.Align.LEFT);
        c.drawText("部署区 · 不能越过此处", placeMinX + dp(8), fieldTop + dp(22), txt);

        boolean ok = dragX >= placeMinX && dragX <= placeMaxX
                && dragY >= fieldTop + dp(8) && dragY <= fieldBottom - dp(8);
        int ring = ok ? 0xAA5CE1A0 : 0xAAE36B4A;
        p.setColor(ring);
        c.drawCircle(dragX, dragY, dp(18), p);
        p.setColor(0x22FFFFFF);
        c.drawCircle(dragX, dragY, T_RANGE[dragType] * 0.5f, p);

        Unit ghost = new Unit(PLAYER, dragType);
        ghost.x = dragX;
        ghost.y = dragY;
        ghost.maxHp = T_HP[dragType];
        ghost.hp = ghost.maxHp;
        ghost.anim = time;
        drawUnit(c, ghost);

        txt.setColor(ok ? 0xFFDFFFF1 : 0xFFFFC2B2);
        txt.setTextSize(dp(8));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText(ok ? "松手部署" : "拖到左侧绿色区域", dragX, dragY - dp(30), txt);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawToast(Canvas c) { drawToastAt(c, fieldTop + dp(8)); }

    void drawToastAt(Canvas c, float top) {
        if (toastTime <= 0) return;
        float a = Math.min(1f, toastTime / 0.35f);
        txt.setTextSize(dp(9));
        float tw = txt.measureText(toastText) + dp(24);
        rect.set(W / 2f - tw / 2f, top, W / 2f + tw / 2f, top + dp(22));
        p.setColor(((int) (a * 230) << 24) | 0x0B1118);
        c.drawRoundRect(rect, dp(10), dp(10), p);
        txt.setColor(((int) (a * 255) << 24) | 0xF2E3C6);
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText(toastText, W / 2f, top + dp(16), txt);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawBattlefield(Canvas c) {
        int era = eraOf(level);
        int cTop = SKY_TOP[era], cMid = SKY_MID[era], cLow = SKY_LOW[era], cSun = SKY_SUN[era];
        p.setShader(new LinearGradient(0, 0, 0, fieldTop + dp(80),
                new int[]{cTop, cMid, cLow, cSun},
                new float[]{0f, 0.45f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, fieldTop + dp(80), p);
        p.setShader(null);

        p.setColor((cSun & 0x00FFFFFF) | 0x22000000);
        c.drawCircle(W * 0.62f, fieldTop + dp(18), dp(70), p);
        p.setColor(cSun);
        c.drawCircle(W * 0.62f, fieldTop + dp(18), dp(32), p);

        path.reset();
        path.moveTo(0, fieldTop + dp(34));
        path.lineTo(W * 0.18f, fieldTop + dp(4));
        path.lineTo(W * 0.35f, fieldTop + dp(30));
        path.lineTo(W * 0.55f, fieldTop);
        path.lineTo(W * 0.76f, fieldTop + dp(28));
        path.lineTo(W, fieldTop + dp(8));
        path.lineTo(W, fieldBottom);
        path.lineTo(0, fieldBottom);
        path.close();
        p.setColor(FAR_HILL[era]);
        c.drawPath(path, p);

        path.reset();
        path.moveTo(0, fieldTop + dp(48));
        path.lineTo(W * 0.22f, fieldTop + dp(20));
        path.lineTo(W * 0.46f, fieldTop + dp(42));
        path.lineTo(W * 0.70f, fieldTop + dp(16));
        path.lineTo(W, fieldTop + dp(44));
        path.lineTo(W, fieldBottom);
        path.lineTo(0, fieldBottom);
        path.close();
        p.setColor(NEAR_HILL[era]);
        c.drawPath(path, p);

        rect.set(0, fieldTop + dp(38), W, H);
        p.setShader(new LinearGradient(0, fieldTop, 0, H,
                new int[]{0xFF3B352B, 0xFF5A4C38, 0xFF352C22},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(rect, p);
        p.setShader(null);

        p.setColor(0x665E4530);
        c.drawRect(0, laneY[1] - dp(18), W, laneY[1] + dp(18), p);
        p.setColor(0x335A412C);
        for (int i = 0; i < 22; i++) {
            float x = (i * dp(42) + cloudT * dp(2)) % W;
            c.drawCircle(x, laneY[1] + dp(12) - (i % 3) * dp(7), dp(4 + i % 4), p);
        }

        drawFieldDecor(c);

        for (int i = 0; i < 38; i++) {
            float x = (i * 29 + 7) % W;
            float y = fieldTop + dp(54) + ((i * 17) % Math.max(1, (int) (fieldBottom - fieldTop - dp(58))));
            p.setColor(i % 3 == 0 ? 0x225CA06A : 0x1FFFFFFF);
            c.drawLine(x, y, x + dp(3), y - dp(7 + i % 5), p);
            c.drawLine(x + dp(3), y, x + dp(6), y - dp(5 + i % 4), p);
        }

        p.setColor(0x22F4E6D2);
        for (int i = 0; i < 4; i++) {
            float x = ((cloudT * (8 + i * 2) + i * W * 0.33f) % (W + dp(120))) - dp(60);
            float y = dp(18 + i * 12);
            c.drawCircle(x, y, dp(16), p);
            c.drawCircle(x + dp(18), y - dp(4), dp(12), p);
            c.drawCircle(x - dp(18), y + dp(3), dp(10), p);
        }

        drawCastle(c);
        drawCamp(c);
        // 轻微暗角，突出战场中心
        p.setShader(new RadialGradient(W * 0.5f, (fieldTop + fieldBottom) / 2f, W * 0.62f,
                new int[]{0x00000000, 0x00000000, 0x44000000}, new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, fieldTop, W, fieldBottom, p);
        p.setShader(null);
    }

    void drawFieldDecor(Canvas c) {
        int seed = level * 37;
        float fy = fieldBottom - fieldTop;
        // 土地深浅斑块
        for (int i = 0; i < 7; i++) {
            float cx = W * ((i * 0.17f + 0.05f + (seed % 7) * 0.01f) % 1f);
            float cy = fieldTop + fy * (0.18f + ((i * 37 + seed) % 70) / 100f);
            float rw = dp(46 + (i * 13) % 40), rh = dp(12 + (i * 9) % 12);
            p.setColor(i % 2 == 0 ? 0x225E4630 : 0x1A2A2118);
            c.drawOval(new RectF(cx - rw, cy - rh, cx + rw, cy + rh), p);
        }
        // 碎石
        p.setColor(0x33C9B894);
        for (int i = 0; i < 12; i++) {
            float x = W * ((i * 0.083f + 0.03f) % 1f);
            float y = fieldTop + fy * (0.2f + ((i * 29 + seed) % 65) / 100f);
            c.drawOval(new RectF(x - dp(5 + i % 3), y - dp(2.5f), x + dp(4 + i % 4), y + dp(2.5f)), p);
        }
        p.setColor(0x225A4A34);
        for (int i = 0; i < 5; i++) {
            float x = W * ((i * 0.2f + 0.12f) % 1f);
            float y = fieldTop + fy * (0.52f + ((i * 11) % 30) / 100f);
            c.drawCircle(x, y, dp(10 + i % 4), p);
        }
        // 草丛
        for (int i = 0; i < 26; i++) {
            float x = W * ((i * 0.038f + 0.02f) % 1f);
            float y = fieldTop + fy * (0.12f + ((i * 41 + seed) % 78) / 100f);
            p.setColor(i % 4 == 0 ? 0x3379A05C : 0x224E7A46);
            c.drawLine(x, y, x - dp(3), y - dp(7 + i % 4), p);
            c.drawLine(x, y, x + dp(2), y - dp(9 + i % 3), p);
            c.drawLine(x, y, x + dp(6), y - dp(5 + i % 3), p);
        }
        // 阳光光束
        p.setShader(new LinearGradient(0, 0, W * 0.45f, fieldBottom,
                new int[]{0x18FFE1A8, 0x00000000}, null, Shader.TileMode.CLAMP));
        path.reset();
        path.moveTo(W * 0.30f, 0);
        path.lineTo(W * 0.52f, 0);
        path.lineTo(W * 0.10f, fieldBottom);
        path.lineTo(-W * 0.05f, fieldBottom);
        path.close();
        c.drawPath(path, p);
        p.setShader(null);
    }

    void drawCastle(Canvas c) {
        float wallL = gateX, wallR = W;
        float wallT = fieldTop + dp(6), wallB = fieldBottom;

        p.setColor(0x66000000);
        c.drawRect(wallL - dp(12), wallT + dp(10), wallR, wallB + dp(8), p);

        rect.set(wallL, wallT, wallR, wallB);
        p.setShader(new LinearGradient(wallL, wallT, wallR, wallB,
                new int[]{0xFF8A7A61, 0xFF685B48, 0xFF44392D},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(rect, p);
        p.setShader(null);
        p.setColor(0xFF9A886C);
        c.drawRect(wallL, wallT, wallR, wallT + dp(8), p);

        p.setColor(0x33503E2C);
        for (int i = 1; i < 6; i++) c.drawRect(wallL, wallT + i * dp(19), wallR, wallT + i * dp(19) + dp(1), p);
        for (int i = 0; i < 8; i++) {
            float y = wallT + dp(10) + i * dp(19);
            float x = wallL + (i % 2 == 0 ? dp(10) : dp(28));
            c.drawRect(x, y, x + dp(1), y + dp(19), p);
        }

        p.setColor(0xFF9A886C);
        for (int i = 0; i < 7; i++) {
            if (i % 2 == 0) {
                float bx = wallL + i * (wallR - wallL) / 7f;
                c.drawRect(bx, wallT - dp(14), bx + (wallR - wallL) / 9f, wallT, p);
            }
        }

        float doorL = wallL + dp(4), doorR = wallL + dp(48);
        float doorB = fieldBottom, doorH = dp(92);
        float mid = (fieldTop + fieldBottom) / 2f;
        rect.set(doorL, doorB - doorH, doorR, doorB);
        p.setColor(0xFF1C1610);
        c.drawRect(rect, p);
        c.drawCircle((doorL + doorR) / 2f, doorB - doorH, (doorR - doorL) / 2f, p);

        p.setColor(gateHitT > 0 ? 0xFFB45A32 : (gateHp > gateMax * 0.35f ? 0xFF6A452A : 0xFF4A2D1D));
        rect.set(doorL + dp(3), doorB - doorH + dp(3), doorR - dp(3), doorB);
        c.drawRect(rect, p);
        p.setColor(0xFF382217);
        for (int i = 0; i < 3; i++) {
            float x = doorL + dp(9) + i * dp(13);
            c.drawRect(x, doorB - doorH + dp(4), x + dp(2), doorB, p);
        }
        p.setColor(0xFFB28A54);
        for (int i = 0; i < 3; i++) c.drawCircle(doorL + dp(14) + i * dp(13), doorB - dp(28), dp(1.7f), p);
        p.setColor(0xFF24160D);
        c.drawRect((doorL + doorR) / 2f - dp(1), doorB - doorH + dp(3), (doorL + doorR) / 2f + dp(1), doorB, p);
        float dmgRatio = 1f - Math.max(0, gateHp) / gateMax;
        int cracks = dmgRatio > 0.75f ? 3 : (dmgRatio > 0.5f ? 2 : (dmgRatio > 0.28f ? 1 : 0));
        for (int k = 0; k < cracks; k++) {
            float ox = k * dp(11);
            path.reset();
            path.moveTo(doorR - dp(7) - ox, doorB - doorH + dp(18 + k * 12));
            path.lineTo(doorR - dp(14) - ox, doorB - dp(44 - k * 6));
            path.lineTo(doorR - dp(5) - ox, doorB - dp(32 - k * 5));
            path.lineTo(doorR - dp(15) - ox, doorB - dp(7 + k * 3));
            path.close();
            p.setColor(0xFF1B120C);
            c.drawPath(path, p);
        }
        if (dmgRatio > 0.62f) {
            // 城墙崩口与碎石
            p.setColor(0xCC2A2119);
            path.reset();
            path.moveTo(wallL + dp(4), wallT + dp(24));
            path.lineTo(wallL + dp(26), wallT + dp(18));
            path.lineTo(wallL + dp(22), wallT + dp(46));
            path.lineTo(wallL + dp(6), wallT + dp(40));
            path.close();
            c.drawPath(path, p);
            p.setColor(0xFF8A7A61);
            for (int k = 0; k < 6; k++) {
                float rx = wallL + dp(6 + (k * 17) % 44);
                float ry = fieldBottom - dp(4 + (k * 7) % 16);
                c.drawCircle(rx, ry, dp(1.6f + (k % 3) * 0.9f), p);
            }
        }

        for (int i = 0; i < 2; i++) {
            float ty = i == 0 ? wallT + dp(18) : wallB - dp(82);
            float tw = dp(46), th = dp(64);
            p.setColor(0xFF51483B);
            c.drawRect(wallL + dp(3), ty, wallL + tw, ty + th, p);
            p.setColor(0xFF746650);
            c.drawRect(wallL + dp(3), ty, wallL + tw, ty + dp(7), p);
            for (int b = 0; b < 3; b++) {
                p.setColor(0xFF948364);
                c.drawRect(wallL + dp(7) + b * dp(13), ty - dp(8), wallL + dp(11) + b * dp(13), ty, p);
            }
            p.setColor(0xFF241D16);
            c.drawRect(wallL + dp(18), ty + dp(18), wallL + dp(30), ty + dp(34), p);
            p.setColor(0xFF8A3B32);
            c.drawRect(wallL + dp(38), ty - dp(34), wallL + dp(40), ty - dp(4), p);
            path.reset();
            float wave = (float) Math.sin(cloudT * 2.2f + i) * dp(3);
            path.moveTo(wallL + dp(40), ty - dp(34));
            path.lineTo(wallL + dp(66), ty - dp(28) + wave);
            path.lineTo(wallL + dp(40), ty - dp(20));
            path.close();
            p.setColor(0xFFB84E3C);
            c.drawPath(path, p);
        }

        for (int i = 0; i < 2; i++) {
            float ty = mid - dp(62) + i * dp(124);
            p.setColor(0xFF5A3B23);
            c.drawRect(wallL - dp(6), ty, wallL - dp(2), ty + dp(18), p);
            float flick = (float) Math.sin(cloudT * 8 + i * 2) * dp(2);
            p.setColor(0x44FF8A32);
            c.drawCircle(wallL - dp(4), ty - dp(2), dp(12), p);
            p.setColor(0xFFFF8A32);
            c.drawCircle(wallL - dp(4), ty - dp(3) + flick, dp(5), p);
            p.setColor(0xFFFFD166);
            c.drawCircle(wallL - dp(4), ty - dp(5) + flick, dp(2.4f), p);
        }

        int era = eraOf(level);
        if (era >= 1) {
            // 火炮射孔
            for (int i = 0; i < 2; i++) {
                float py = laneY[i == 0 ? 0 : 2] - dp(8);
                p.setColor(0xFF1A1510);
                c.drawCircle(wallL + dp(76), py, dp(7), p);
                p.setColor(0xFF3A3F45);
                c.drawRect(wallL + dp(76), py - dp(2.5f), wallR - dp(6), py + dp(2.5f), p);
                p.setColor(0xFFFF8A32);
                c.drawCircle(wallL + dp(76), py, dp(2), p);
            }
        }
        if (era >= 2) {
            // 钢板与铆钉
            p.setColor(0x335A6A78);
            for (int i = 0; i < 4; i++) c.drawRect(wallL + dp(52), fieldTop + dp(26) + i * dp(36), wallR, fieldTop + dp(27) + i * dp(36), p);
            p.setColor(0x668FD3FF);
            for (int i = 0; i < 5; i++) c.drawCircle(wallR - dp(10), fieldTop + dp(28) + i * dp(30), dp(1.5f), p);
            // 雷达
            p.setColor(0xFF4A5158);
            c.drawRect(wallR - dp(28), fieldTop + dp(54), wallR - dp(25), fieldTop + dp(84), p);
            p.setColor(0xFF8FD3FF);
            c.drawArc(new RectF(wallR - dp(42), fieldTop + dp(64), wallR - dp(12), fieldTop + dp(90)), -60, 120, false, p);
            p.setColor(0xFF2B3036);
            c.drawCircle(wallR - dp(27), fieldTop + dp(79), dp(2), p);
        }
        if (era >= 3) {
            // 探照灯与无人机
            float lx = wallL + dp(88), ly = laneY[1] - dp(34);
            p.setColor(0xFF3A3F45);
            c.drawRect(lx - dp(2), ly, lx + dp(2), ly + dp(16), p);
            p.setColor(0x33DCE9FF);
            c.drawCircle(lx, ly, dp(14), p);
            p.setColor(0xFFDCE9FF);
            c.drawCircle(lx, ly, dp(4), p);
            p.setColor(0x66DCE9FF);
            path.reset();
            path.moveTo(lx, ly);
            path.lineTo(wallL - dp(40), ly - dp(18));
            path.lineTo(wallL - dp(40), ly + dp(18));
            path.close();
            c.drawPath(path, p);

            float dx = wallR - dp(44), dy = fieldTop + dp(34);
            p.setColor(0xFF1E242A);
            c.drawRoundRect(new RectF(dx - dp(10), dy - dp(5), dx + dp(10), dy + dp(5)), dp(4), dp(4), p);
            p.setColor(0xFF6B737A);
            c.drawLine(dx - dp(14), dy - dp(8), dx + dp(14), dy - dp(8), p);
            c.drawCircle(dx - dp(14), dy - dp(8), dp(3), p);
            c.drawCircle(dx + dp(14), dy - dp(8), dp(3), p);
            p.setColor(0xFFFF7A5A);
            c.drawCircle(dx, dy + dp(2), dp(1.6f), p);
        }
        if (era >= 4) {
            p.setColor(0x667CFFB2);
            c.drawRect(wallL + dp(54), laneY[0] - dp(24), wallR - dp(4), laneY[0] - dp(22), p);
            c.drawRect(wallL + dp(54), laneY[2] + dp(22), wallR - dp(4), laneY[2] + dp(24), p);
        }

        p.setColor(0xFF2E2418);
        rect.set(wallL + dp(4), fieldTop + dp(2), wallL + dp(44), fieldTop + dp(18));
        c.drawRoundRect(rect, dp(2), dp(2), p);
        txt.setColor(0xFFE8B45A);
        txt.setTextSize(dp(8));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText("镇北关", wallL + dp(24), fieldTop + dp(13), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawCamp(Canvas c) {
        p.setColor(0xFF6B5135);
        for (int i = 0; i < 6; i++) {
            float x = dp(18 + i * 14);
            c.drawRect(x, fieldTop + dp(18), x + dp(3), fieldBottom - dp(16), p);
        }
        c.drawRect(dp(16), fieldTop + dp(34), dp(100), fieldTop + dp(39), p);

        for (int i = 0; i < 3; i++) {
            float tx = dp(26 + i * 26);
            float ty = laneY[i] + dp(4);
            path.reset();
            path.moveTo(tx, ty - dp(34));
            path.lineTo(tx - dp(20), ty);
            path.lineTo(tx + dp(20), ty);
            path.close();
            p.setColor(i % 2 == 0 ? 0xFF5C4634 : 0xFF6A513A);
            c.drawPath(path, p);
            p.setColor(0xFF927253);
            c.drawRect(tx - dp(2), ty - dp(2), tx + dp(2), ty + dp(5), p);
            p.setColor(0x33000000);
            c.drawLine(tx + dp(8), ty - dp(8), tx + dp(18), ty - dp(2), p);
        }

        // 营寨木栅尖头
        p.setColor(0xFF7B5E3E);
        for (int i = 0; i < 6; i++) {
            float x = dp(18 + i * 14);
            path.reset();
            path.moveTo(x, fieldTop + dp(18));
            path.lineTo(x + dp(3), fieldTop + dp(10));
            path.lineTo(x + dp(3), fieldTop + dp(18));
            path.close();
            c.drawPath(path, p);
        }
        // 营门
        p.setColor(0xFF4C3A28);
        c.drawRect(dp(12), fieldTop + dp(52), dp(20), fieldBottom - dp(20), p);
        c.drawRect(dp(46), fieldTop + dp(52), dp(54), fieldBottom - dp(20), p);
        p.setColor(0xFF6B5135);
        c.drawRect(dp(12), fieldTop + dp(50), dp(54), fieldTop + dp(56), p);

        if (towerLevel > 0) drawDefenseTower(c, dp(14), fieldTop + dp(47));

        float fx = campX - dp(6), fy = laneY[1] + dp(16);
        p.setColor(0x33FF9E42);
        c.drawCircle(fx, fy, dp(26), p);
        p.setColor(0xFFFF8A32);
        c.drawCircle(fx, fy - dp(3), dp(10), p);
        p.setColor(0xFFFFD166);
        c.drawCircle(fx, fy - dp(7), dp(5), p);
        p.setColor(0xFF6B5135);
        c.drawRect(fx - dp(12), fy + dp(2), fx + dp(12), fy + dp(5), p);

        p.setColor(0xFF8FA2BC);
        c.drawRect(campX + dp(4), fieldTop + dp(12), campX + dp(7), fieldTop + dp(46), p);
        float wave = (float) Math.sin(cloudT * 2.6f) * dp(3);
        path.reset();
        path.moveTo(campX + dp(7), fieldTop + dp(12));
        path.lineTo(campX + dp(38), fieldTop + dp(18) + wave);
        path.lineTo(campX + dp(7), fieldTop + dp(26));
        path.close();
        p.setShader(new LinearGradient(campX + dp(7), fieldTop + dp(12), campX + dp(38), fieldTop + dp(26),
                new int[]{0xFF5CE1A0, 0xFF2E8C6A}, null, Shader.TileMode.CLAMP));
        c.drawPath(path, p);
        p.setShader(null);

        float bw = dp(120);
        rect.set(dp(14), dp(44), dp(14) + bw, dp(51));
        p.setColor(0x99000000);
        c.drawRoundRect(rect, dp(4), dp(4), p);
        float ratio = Math.max(0, campHp / campMax);
        rect.set(dp(15), dp(45), dp(15) + (bw - dp(2)) * ratio, dp(50));
        p.setColor(ratio > 0.5f ? 0xFF5CE1A0 : 0xFFE8B45A);
        c.drawRoundRect(rect, dp(3), dp(3), p);
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(7.5f));
        c.drawText("大营 " + (int) Math.max(0, campHp), dp(14), dp(41), txt);
    }

    void drawDefenseTower(Canvas c, float x, float y) {
        p.setColor(0xFF3A2F24);
        c.drawRect(x - dp(9), y - dp(24), x + dp(9), y + dp(8), p);
        p.setColor(0xFF7A5B3A);
        c.drawRect(x - dp(7), y - dp(22), x + dp(7), y + dp(6), p);
        p.setColor(0xFFE8B45A);
        path.reset();
        path.moveTo(x - dp(12), y - dp(22));
        path.lineTo(x, y - dp(38));
        path.lineTo(x + dp(12), y - dp(22));
        path.close();
        c.drawPath(path, p);
        p.setColor(0xFF0B1118);
        c.drawRect(x - dp(2), y - dp(17), x + dp(2), y - dp(11), p);
        p.setColor(0xFF5CE1A0);
        for (int i = 0; i < towerLevel; i++) {
            c.drawCircle(x - dp(10) + i * dp(5), y + dp(11), dp(1.6f), p);
        }
    }

    void drawUnit(Canvas c, Unit u) {
        float s = dp(u.type == RAM || u.type == CATAPULT ? 34 : 23);
        if (u.boss) s *= 1.35f;
        float x = u.x + (u.side == PLAYER ? 1 : -1) * dp(2.4f) * (u.swing / 0.22f), y = u.y;
        int dir = u.side == PLAYER ? 1 : -1;
        int era = eraOf(level);
        p.setShader(new RadialGradient(x, y + dp(1), s * 0.55f, new int[]{0x55000000, 0x22000000, 0x00000000},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(x - s * 0.58f, y - dp(4), x + s * 0.58f, y + dp(6)), p);
        p.setShader(null);
        if (era == 5) {
            p.setColor(0x337CFFB2);
            c.drawCircle(x, y - s * 0.42f, s * 0.82f, p);
            p.setColor(0x667CFFB2);
            c.drawLine(x - s * 0.5f, y + dp(1), x + s * 0.5f, y + dp(1), p);
        }
        if (u.boss) {
            p.setColor(0x33E8B45A);
            c.drawCircle(x, y - s * 0.42f, s * 0.95f, p);
        }

        if (u.type == RAM) drawRam(c, x, y, s, u.side, dir, era);
        else if (u.type == CATAPULT) drawCatapult(c, x, y, s, u.side, dir, era);
        else drawSoldier(c, x, y, s, u.side, u.type, u.anim, dir, era);

        if (u.boss) {
            p.setColor(0xFFFFC857);
            path.reset();
            path.moveTo(x - s * 0.28f, y - s * 0.98f);
            path.lineTo(x - s * 0.18f, y - s * 1.18f);
            path.lineTo(x - s * 0.06f, y - s * 1.02f);
            path.lineTo(x, y - s * 1.22f);
            path.lineTo(x + s * 0.06f, y - s * 1.02f);
            path.lineTo(x + s * 0.18f, y - s * 1.18f);
            path.lineTo(x + s * 0.28f, y - s * 0.98f);
            path.close();
            c.drawPath(path, p);
        }
        if (u.hitFlash > 0) {
            p.setColor(0x66FFFFFF);
            c.drawCircle(x, y - s * 0.45f, s * 0.55f, p);
        }
        if (u.hp < u.maxHp) {
            float bw = s * 0.95f;
            rect.set(x - bw / 2, y - s - dp(13), x + bw / 2, y - s - dp(9));
            p.setColor(0x99000000);
            c.drawRect(rect, p);
            rect.set(x - bw / 2 + dp(1), y - s - dp(12), x - bw / 2 + dp(1) + (bw - dp(2)) * Math.max(0, u.hp / u.maxHp), y - s - dp(10));
            p.setColor(u.side == PLAYER ? 0xFF5CE1A0 : 0xFFE36B4A);
            c.drawRect(rect, p);
        }
    }

    void drawSoldier(Canvas c, float x, float y, float s, int side, int type, float anim, int dir, int era) {
        if (era >= 1) { drawGunner(c, x, y, s, side, type, anim, dir, era); return; }
        int light = side == PLAYER ? 0xFF4E88A8 : 0xFF8A4A40;
        int dark = side == PLAYER ? 0xFF27475B : 0xFF5D302B;
        float bob = (float) Math.sin(anim * 8) * dp(1.2f);

        rect.set(x - s * 0.22f, y - s * 0.58f + bob, x + s * 0.22f, y + dp(2) + bob);
        p.setShader(new LinearGradient(x - s * 0.22f, y - s * 0.58f, x + s * 0.22f, y + dp(2), light, dark, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, dp(4), dp(4), p);
        p.setShader(null);
        p.setColor(0x33FFFFFF);
        c.drawRect(x - s * 0.18f, y - s * 0.5f + bob, x - s * 0.12f, y - s * 0.2f + bob, p);

        p.setColor(0xFF2A2E34);
        c.drawCircle(x, y - s * 0.7f + bob, s * 0.22f, p);
        p.setColor(0xFFB9A17A);
        c.drawCircle(x, y - s * 0.67f + bob, s * 0.14f, p);
        p.setColor(side == PLAYER ? 0xFF8FD3FF : 0xFFE8B45A);
        c.drawRect(x - s * 0.22f, y - s * 0.84f + bob, x + s * 0.22f, y - s * 0.78f + bob, p);
        p.setColor(side == PLAYER ? 0xFF5CE1A0 : 0xFFD65A3A);
        c.drawCircle(x - dir * s * 0.1f, y - s * 0.92f + bob, s * 0.08f, p);

        if (type == SWORD) {
            p.setColor(0xFFD7D9D2);
            c.drawRect(x + dir * s * 0.24f, y - s * 0.42f + bob, x + dir * s * 0.29f, y + s * 0.05f + bob, p);
            p.setColor(side == PLAYER ? 0xFF8FD3FF : 0xFFE8B45A);
            c.drawRoundRect(new RectF(x + dir * s * 0.06f, y - s * 0.36f + bob,
                    x + dir * s * 0.34f, y + s * 0.02f), dp(5), dp(5), p);
            p.setColor(0xAAFFFFFF);
            c.drawCircle(x + dir * s * 0.2f, y - s * 0.18f + bob, dp(2), p);
        } else {
            p.setColor(0xFF7C5B36);
            c.drawArc(new RectF(x + dir * s * 0.08f, y - s * 0.88f + bob,
                    x + dir * s * 0.46f, y + s * 0.12f), dir > 0 ? -70 : 110, 140, false, p);
            p.setColor(0xFFD7D9D2);
            c.drawLine(x + dir * s * 0.43f, y - s * 0.82f + bob, x + dir * s * 0.43f, y + s * 0.12f + bob, p);
        }
    }

    void drawGunner(Canvas c, float x, float y, float s, int side, int type, float anim, int dir, int era) {
        int light, dark, accent;
        if (side == PLAYER) {
            light = era >= 2 ? 0xFF3F6650 : 0xFF4E88A8;
            dark = era >= 2 ? 0xFF1E3A2C : 0xFF27475B;
            accent = era >= 3 ? 0xFF7CFFB2 : 0xFF8FD3FF;
        } else {
            light = era >= 2 ? 0xFF6A4A3A : 0xFF8A4A40;
            dark = era >= 2 ? 0xFF38221B : 0xFF5D302B;
            accent = era >= 3 ? 0xFFFF7A5A : 0xFFE8B45A;
        }
        float bob = (float) Math.sin(anim * 7) * dp(1f);
        rect.set(x - s * 0.24f, y - s * 0.58f + bob, x + s * 0.24f, y + dp(2) + bob);
        p.setShader(new LinearGradient(x - s * 0.24f, y - s * 0.58f, x + s * 0.24f, y + dp(2), light, dark, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, dp(5), dp(5), p);
        p.setShader(null);
        p.setColor(0x33FFFFFF);
        c.drawRect(x - s * 0.2f, y - s * 0.5f + bob, x - s * 0.14f, y - s * 0.15f + bob, p);

        p.setColor(0xFF2B3036);
        c.drawCircle(x, y - s * 0.7f + bob, s * 0.21f, p);
        p.setColor(era >= 2 ? 0xFF566B5C : 0xFFB9A17A);
        c.drawCircle(x, y - s * 0.67f + bob, s * 0.13f, p);
        p.setColor(accent);
        c.drawRect(x - s * 0.2f, y - s * 0.76f + bob, x + s * 0.2f, y - s * 0.71f + bob, p);
        if (era >= 2) {
            p.setColor(accent);
            c.drawRect(x + dir * s * 0.02f, y - s * 0.69f + bob, x + dir * s * 0.12f, y - s * 0.66f + bob, p);
            p.setColor(0x55000000);
            c.drawRect(x - s * 0.24f, y - s * 0.42f + bob, x + s * 0.24f, y - s * 0.38f + bob, p);
        }
        if (era >= 3) {
            p.setColor(side == PLAYER ? 0xFF7CFFB2 : 0xFFFF7A5A);
            c.drawRect(x - s * 0.32f, y - s * 0.46f + bob, x - s * 0.22f, y - s * 0.32f + bob, p);
            c.drawRect(x + s * 0.22f, y - s * 0.46f + bob, x + s * 0.32f, y - s * 0.32f + bob, p);
        }

        // 枪械：刀盾兵用短步枪，弓箭手用长管精确步枪
        float gunLen = type == ARCHER ? s * 0.62f : s * 0.5f;
        p.setColor(0xFF1A1D20);
        c.drawRect(x + dir * s * 0.06f, y - s * 0.34f + bob, x + dir * (s * 0.06f + gunLen), y - s * 0.29f + bob, p);
        p.setColor(0xFF6B737A);
        c.drawRect(x + dir * s * 0.06f, y - s * 0.36f + bob, x + dir * s * 0.2f, y - s * 0.33f + bob, p);
        p.setColor(0xFF2C2118);
        c.drawRect(x + dir * s * 0.02f, y - s * 0.31f + bob, x + dir * s * 0.1f, y - s * 0.25f + bob, p);
        if (type == ARCHER && era >= 2) {
            p.setColor(0xFF0E1113);
            c.drawRect(x + dir * s * 0.28f, y - s * 0.41f + bob, x + dir * s * 0.4f, y - s * 0.36f + bob, p);
        }
        p.setColor(accent);
        c.drawCircle(x + dir * (s * 0.06f + gunLen), y - s * 0.315f + bob, dp(1.6f), p);
    }

    void drawRam(Canvas c, float x, float y, float s, int side, int dir, int era) {
        if (era >= 2) { drawTank(c, x, y, s, side, dir, era); return; }
        if (era >= 1) { drawPowderCart(c, x, y, s, side, dir); return; }
        p.setColor(0xFF5C3D26);
        c.drawRoundRect(new RectF(x - s * 0.48f, y - s * 0.34f, x + s * 0.48f, y + s * 0.06f), dp(5), dp(5), p);
        p.setColor(0xFF2C2118);
        c.drawCircle(x - s * 0.28f, y + dp(4), s * 0.18f, p);
        c.drawCircle(x + s * 0.28f, y + dp(4), s * 0.18f, p);
        p.setColor(0xFF8A6B48);
        c.drawRect(x - s * 0.58f, y - s * 0.15f, x + s * 0.58f, y - s * 0.09f, p);

        path.reset();
        path.moveTo(x - s * 0.42f, y - s * 0.34f);
        path.lineTo(x, y - s * 0.66f);
        path.lineTo(x + s * 0.42f, y - s * 0.34f);
        path.close();
        p.setColor(side == PLAYER ? 0xFF3E6B8A : 0xFF7A3F36);
        c.drawPath(path, p);
        p.setColor(0x55FFFFFF);
        c.drawLine(x - s * 0.3f, y - s * 0.4f, x, y - s * 0.58f, p);

        p.setColor(0xFFB28A54);
        c.drawRect(x + dir * s * 0.5f, y - s * 0.27f, x + dir * s * 0.78f, y - s * 0.21f, p);
        p.setColor(0xFF3A2A1B);
        c.drawCircle(x + dir * s * 0.76f, y - s * 0.24f, dp(2.2f), p);
    }

    void drawPowderCart(Canvas c, float x, float y, float s, int side, int dir) {
        p.setColor(0xFF4B3422);
        c.drawRoundRect(new RectF(x - s * 0.46f, y - s * 0.34f, x + s * 0.46f, y + s * 0.04f), dp(4), dp(4), p);
        p.setColor(0xFF2C2118);
        c.drawCircle(x - s * 0.28f, y + dp(4), s * 0.16f, p);
        c.drawCircle(x + s * 0.28f, y + dp(4), s * 0.16f, p);
        p.setColor(side == PLAYER ? 0xFF3E6B8A : 0xFF7A3F36);
        c.drawRoundRect(new RectF(x - s * 0.36f, y - s * 0.5f, x + s * 0.3f, y - s * 0.26f), dp(3), dp(3), p);
        p.setColor(0xFFB23B2E);
        c.drawRect(x - s * 0.26f, y - s * 0.46f, x - s * 0.12f, y - s * 0.31f, p);
        c.drawRect(x - s * 0.04f, y - s * 0.46f, x + s * 0.1f, y - s * 0.31f, p);
        p.setColor(0xFFD7D9D2);
        c.drawRect(x + dir * s * 0.4f, y - s * 0.24f, x + dir * s * 0.72f, y - s * 0.18f, p);
        p.setColor(0xFFFFC857);
        c.drawCircle(x + dir * s * 0.48f, y - s * 0.27f, dp(2), p);
    }

    void drawTank(Canvas c, float x, float y, float s, int side, int dir, int era) {
        int hull = side == PLAYER ? (era >= 3 ? 0xFF355A44 : 0xFF3E5666) : 0xFF5A3B30;
        p.setColor(0xFF1E242A);
        c.drawRoundRect(new RectF(x - s * 0.54f, y - s * 0.04f, x + s * 0.54f, y + s * 0.12f), dp(5), dp(5), p);
        p.setColor(0xFF3B444C);
        for (int i = 0; i < 4; i++) {
            c.drawCircle(x - s * 0.38f + i * s * 0.25f, y + s * 0.05f, s * 0.055f, p);
        }
        p.setColor(hull);
        c.drawRoundRect(new RectF(x - s * 0.46f, y - s * 0.4f, x + s * 0.46f, y - s * 0.02f), dp(5), dp(5), p);
        p.setColor(0x55FFFFFF);
        c.drawRect(x - s * 0.34f, y - s * 0.36f, x + s * 0.26f, y - s * 0.33f, p);
        p.setColor(side == PLAYER ? 0xFF274A38 : 0xFF412A22);
        c.drawRoundRect(new RectF(x - s * 0.18f, y - s * 0.55f, x + s * 0.2f, y - s * 0.34f), dp(4), dp(4), p);
        p.setColor(0xFF1A1D20);
        c.drawRect(x + dir * s * 0.18f, y - s * 0.48f, x + dir * s * 0.78f, y - s * 0.42f, p);
        p.setColor(side == PLAYER ? 0xFF7CFFB2 : 0xFFFF7A5A);
        c.drawCircle(x + dir * s * 0.76f, y - s * 0.45f, dp(2.2f), p);
        if (era >= 3) {
            p.setColor(0x557CFFB2);
            c.drawRect(x - s * 0.4f, y - s * 0.32f, x + s * 0.3f, y - s * 0.3f, p);
        }
    }

    void drawCatapult(Canvas c, float x, float y, float s, int side, int dir, int era) {
        if (era >= 2) { drawRocketTruck(c, x, y, s, side, dir, era); return; }
        if (era >= 1) { drawCannon(c, x, y, s, side, dir); return; }
        p.setColor(0xFF5C3D26);
        c.drawRoundRect(new RectF(x - s * 0.5f, y - s * 0.12f, x + s * 0.5f, y + s * 0.06f), dp(4), dp(4), p);
        p.setColor(0xFF2C2118);
        c.drawCircle(x - s * 0.32f, y + dp(4), s * 0.14f, p);
        c.drawCircle(x + s * 0.32f, y + dp(4), s * 0.14f, p);
        p.setColor(0xFF8A6B48);
        c.drawLine(x - dir * s * 0.3f, y - s * 0.1f, x + dir * s * 0.08f, y - s * 0.62f, p);
        p.setColor(side == PLAYER ? 0xFF8FD3FF : 0xFFE8B45A);
        c.drawRect(x + dir * s * 0.02f, y - s * 0.68f, x + dir * s * 0.2f, y - s * 0.62f, p);
        p.setColor(0x55FFFFFF);
        c.drawLine(x - s * 0.28f, y - s * 0.05f, x + s * 0.2f, y - s * 0.05f, p);
    }

    void drawCannon(Canvas c, float x, float y, float s, int side, int dir) {
        p.setColor(0xFF4B3422);
        c.drawRoundRect(new RectF(x - s * 0.48f, y - s * 0.16f, x + s * 0.42f, y + s * 0.04f), dp(4), dp(4), p);
        p.setColor(0xFF2C2118);
        c.drawCircle(x - s * 0.3f, y + dp(4), s * 0.16f, p);
        c.drawCircle(x + s * 0.24f, y + dp(4), s * 0.12f, p);
        p.setColor(0xFF3A3F45);
        c.drawRect(x - dir * s * 0.2f, y - s * 0.3f, x + dir * s * 0.55f, y - s * 0.2f, p);
        p.setColor(side == PLAYER ? 0xFF8FD3FF : 0xFFE8B45A);
        c.drawCircle(x - dir * s * 0.2f, y - s * 0.25f, s * 0.08f, p);
        p.setColor(0x55FFFFFF);
        c.drawLine(x - s * 0.3f, y - s * 0.08f, x + s * 0.2f, y - s * 0.08f, p);
    }

    void drawRocketTruck(Canvas c, float x, float y, float s, int side, int dir, int era) {
        int body = side == PLAYER ? (era >= 3 ? 0xFF355A44 : 0xFF3E5666) : 0xFF5A3B30;
        p.setColor(0xFF1E242A);
        c.drawCircle(x - s * 0.3f, y + dp(4), s * 0.13f, p);
        c.drawCircle(x + s * 0.26f, y + dp(4), s * 0.13f, p);
        p.setColor(body);
        c.drawRoundRect(new RectF(x - s * 0.46f, y - s * 0.28f, x + s * 0.4f, y + s * 0.02f), dp(4), dp(4), p);
        p.setColor(0x55FFFFFF);
        c.drawRect(x - s * 0.36f, y - s * 0.34f, x + s * 0.18f, y - s * 0.31f, p);
        p.setColor(side == PLAYER ? 0xFF274A38 : 0xFF412A22);
        c.drawRect(x + dir * s * 0.04f, y - s * 0.4f, x + dir * s * 0.34f, y - s * 0.24f, p);
        p.setColor(0xFF2B3036);
        for (int i = 0; i < 3; i++) {
            float ox = x - s * 0.18f + i * s * 0.17f;
            c.drawRect(ox, y - s * 0.56f, ox + s * 0.08f, y - s * 0.36f, p);
            p.setColor(side == PLAYER ? 0xFF7CFFB2 : 0xFFFF7A5A);
            c.drawCircle(ox + s * 0.04f, y - s * 0.58f, dp(1.4f), p);
            p.setColor(0xFF2B3036);
        }
        if (era >= 3) {
            p.setColor(0x557CFFB2);
            c.drawRect(x - s * 0.42f, y - s * 0.18f, x + s * 0.3f, y - s * 0.15f, p);
        }
    }

    void drawEffects(Canvas c) {
        for (Effect e : effects) {
            float a = Math.max(0, e.life / e.maxLife);
            if (e.type == 0) {
                p.setColor(((int) (a * 210) << 24) | 0xFFF1C56B);
                p.setStrokeWidth(dp(2.2f));
                c.drawLine(e.x1, e.y1, e.x1 + (e.x2 - e.x1) * 0.55f, e.y1 + (e.y2 - e.y1) * 0.55f, p);
            } else if (e.type == 1) {
                p.setColor(((int) (a * 220) << 24) | 0xFFDCE9FF);
                p.setStrokeWidth(dp(1.4f));
                c.drawLine(e.x1, e.y1, e.x2, e.y2, p);
                c.drawCircle(e.x2, e.y2, dp(2.2f), p);
            } else {
                float r = e.radius * (1 - a * 0.45f);
                p.setColor(((int) (a * 120) << 24) | 0xFFFF8A32);
                c.drawCircle(e.x2, e.y2, r, p);
                p.setColor(((int) (a * 220) << 24) | 0xFFFFD166);
                c.drawCircle(e.x2, e.y2, r * 0.4f, p);
            }
        }
    }

    void drawParticles(Canvas c) {
        for (Particle pt : particles) {
            int alpha = (int) (255 * Math.max(0, pt.life / pt.maxLife));
            p.setColor((alpha << 24) | (pt.color & 0x00FFFFFF));
            c.drawCircle(pt.x, pt.y, pt.size, p);
        }
    }

    void drawFloats(Canvas c) {
        for (FloatText ft : floats) {
            int alpha = (int) (255 * Math.max(0, ft.life / ft.maxLife));
            txt.setColor((alpha << 24) | (ft.color & 0x00FFFFFF));
            txt.setTextSize(dp(10));
            txt.setTextAlign(Paint.Align.CENTER);
            txt.setShadowLayer(dp(2), 0, dp(1), 0xCC000000);
            c.drawText(ft.text, ft.x, ft.y, txt);
            txt.clearShadowLayer();
        }
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawVignette(Canvas c) {
        p.setShader(new RadialGradient(W / 2f, H / 2f, Math.max(W, H) * 0.72f,
                new int[]{0x00000000, 0x00000000, 0x66000000},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);
        p.setShader(null);
    }

    // ------------------------------------------------------------------ hud

    void drawWaveBanner(Canvas c) {
        if (waveBannerT <= 0 || introT > 0) return;
        float a = Math.min(1f, waveBannerT / 0.45f);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(dp(12));
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        txt.setColor((((int) (a * 255)) << 24) | (bossWarn > 0 ? 0xE36B4A : 0xE8B45A));
        c.drawText(waveBanner, W * 0.5f, fieldTop + dp(26), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawIntro(Canvas c) {
        if (introT <= 0) return;
        float a = Math.min(1f, introT / 0.6f) * Math.min(1f, (2.6f - introT) / 0.35f);
        int alpha = (int) (a * 255);
        rect.set(W * 0.5f - dp(190), fieldTop + dp(30), W * 0.5f + dp(190), fieldTop + dp(96));
        p.setColor((((int) (a * 200)) << 24) | 0x0B1118);
        c.drawRoundRect(rect, dp(12), dp(12), p);
        stroke.setColor((((int) (a * 180)) << 24) | 0xE8B45A);
        stroke.setStrokeWidth(dp(1));
        c.drawRoundRect(rect, dp(12), dp(12), stroke);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        txt.setColor((alpha << 24) | 0xE8B45A);
        txt.setTextSize(dp(17));
        c.drawText("第" + level + "关 · " + LEVEL_NAME[level - 1], W * 0.5f, fieldTop + dp(58), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setColor((alpha << 24) | 0xB9C7D6);
        txt.setTextSize(dp(8.5f));
        c.drawText(LEVEL_ERA[level - 1] + "  ·  " + maxWaves + " 波敌军  ·  末波敌将", W * 0.5f, fieldTop + dp(78), txt);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawHud(Canvas c) {
        p.setColor(0xE60B1118);
        c.drawRect(0, 0, W, dp(58), p);
        p.setColor(0x33E8B45A);
        c.drawRect(0, dp(56), W, dp(58), p);

        txt.setColor(0xFFE8B45A);
        txt.setTextSize(dp(13));
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText("第" + level + "关 · " + LEVEL_NAME[level - 1] + " · " + LEVEL_ERA[level - 1], dp(14), dp(23), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(8.5f));
        c.drawText("剩余波次 " + Math.max(0, maxWaves - wave), dp(14), dp(38), txt);
        rect.set(dp(14), dp(44), dp(112), dp(49));
        p.setColor(0x66000000);
        c.drawRoundRect(rect, dp(2.5f), dp(2.5f), p);
        rect.set(dp(14), dp(44), dp(14) + dp(98) * (morale / 100f), dp(49));
        p.setColor(morale >= 70 ? 0xFFFFC857 : 0xFF5CE1A0);
        c.drawRoundRect(rect, dp(2.5f), dp(2.5f), p);
        txt.setColor(0xFF9FB0C4);
        txt.setTextSize(dp(7));
        c.drawText("士气 " + (int) morale + "%", dp(116), dp(49), txt);

        float barW = W * 0.34f, bx = W * 0.30f;
        txt.setColor(0xFFE7DED0);
        txt.setTextSize(dp(8.2f));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText("敌城城门  " + (int) Math.max(0, gateHp), bx + barW / 2f, dp(20), txt);
        rect.set(bx, dp(26), bx + barW, dp(35));
        p.setColor(0x99000000);
        c.drawRoundRect(rect, dp(4), dp(4), p);
        float ratio = Math.max(0, gateHp / gateMax);
        rect.set(bx + dp(1), dp(27), bx + dp(1) + (barW - dp(2)) * ratio, dp(34));
        p.setColor(ratio > 0.45f ? 0xFFD65A3A : 0xFFE8B45A);
        c.drawRoundRect(rect, dp(3), dp(3), p);
        txt.setTextAlign(Paint.Align.LEFT);

        p.setColor(0xFFFFC857);
        c.drawCircle(W - dp(166), dp(34), dp(6), p);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(9.5f));
        c.drawText((int) food + " / " + (int) foodMax, W - dp(150), dp(38), txt);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(7.5f));
        c.drawText("军令", W - dp(166), dp(18), txt);

        p.setColor(0x22000000);
        c.drawCircle(pauseRect.centerX(), pauseRect.centerY(), dp(16), p);
        p.setColor(0xFFE8B45A);
        c.drawRect(pauseRect.centerX() - dp(6), pauseRect.centerY() - dp(7), pauseRect.centerX() - dp(3), pauseRect.centerY() + dp(7), p);
        c.drawRect(pauseRect.centerX() + dp(3), pauseRect.centerY() - dp(7), pauseRect.centerX() + dp(6), pauseRect.centerY() + dp(7), p);

        p.setColor(0xE60B1118);
        c.drawRect(0, panelY, W, H, p);
        p.setColor(0x33E8B45A);
        c.drawRect(0, panelY, W, panelY + dp(1), p);
        for (int i = 0; i < 4; i++) {
            RectF r = cards[i];
            boolean ready = food >= T_COST[i];
            rect.set(r);
            p.setColor(i == lastCard && cardFlash > 0 ? 0xFF2A3F4E : 0xFF18232E);
            c.drawRoundRect(rect, dp(10), dp(10), p);
            p.setColor(ready ? 0x554AA9D6 : 0x224A5868);
            c.drawRoundRect(rect, dp(10), dp(10), p);
            if (i == lastCard && cardFlash > 0) {
                stroke.setColor(0xFF6FD6FF);
                stroke.setStrokeWidth(dp(1.5f));
                c.drawRoundRect(rect, dp(10), dp(10), stroke);
            }
            String un = unitName(i, eraOf(level));
            txt.setColor(ready ? 0xFFF2F6FC : 0xFF7B818A);
            txt.setTextSize(dp(un.length() >= 4 ? 8.2f : 9.4f));
            txt.setTextAlign(Paint.Align.CENTER);
            c.drawText(un, r.centerX(), r.top + dp(51), txt);
            txt.setTextSize(dp(7.4f));
            txt.setColor(ready ? 0xFF8FD3FF : 0xFF6E7580);
            c.drawText(T_ROLE[i], r.centerX(), r.top + dp(63), txt);
            txt.setTextSize(dp(8.2f));
            txt.setColor(ready ? 0xFFFFC857 : 0xFF7B818A);
            c.drawText("令 " + T_COST[i], r.centerX(), r.top + dp(76), txt);
            txt.setTextAlign(Paint.Align.LEFT);
            drawCardIcon(c, i, r.centerX(), r.top + dp(24), dp(26), eraOf(level));
            if (!ready) {
                p.setColor(0x99000000);
                c.drawRoundRect(rect, dp(10), dp(10), p);
            }
        }

        boolean fireReady = abilityCd <= 0 && food >= 35;
        p.setColor(fireReady ? 0xEE7A2F24 : 0x883A2C28);
        c.drawRoundRect(abilityRect, dp(14), dp(14), p);
        p.setColor(fireReady ? 0xFFFF8A32 : 0x66FF8A32);
        c.drawCircle(abilityRect.left + dp(17), abilityRect.centerY(), dp(6), p);
        txt.setColor(fireReady ? 0xFFF2E3C6 : 0xFF8B8F98);
        txt.setTextSize(dp(9));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText(abilityCd > 0 ? "火计 " + (int) Math.ceil(abilityCd) + "s" : "火计 35", abilityRect.centerX() + dp(7), abilityRect.centerY() + dp(3), txt);

        boolean drumReady = buffCd <= 0 && food >= 30;
        p.setColor(drumReady ? 0xEE1D3A44 : 0x883A2C28);
        c.drawRoundRect(buffRect, dp(14), dp(14), p);
        p.setColor(drumReady ? 0xFF5CE1A0 : 0x665CE1A0);
        c.drawCircle(buffRect.left + dp(17), buffRect.centerY(), dp(6), p);
        txt.setColor(drumReady ? 0xFFF2E3C6 : 0xFF8B8F98);
        c.drawText(buffCd > 0 ? "擂鼓 " + (int) Math.ceil(buffCd) + "s" : "擂鼓 30", buffRect.centerX() + dp(7), buffRect.centerY() + dp(3), txt);
        boolean skillReady = general >= 0 && skillCd <= 0;
        p.setColor(skillReady ? 0xEE20343E : 0x88303640);
        c.drawRoundRect(skillRect, dp(14), dp(14), p);
        p.setColor(skillReady ? 0xFFE8B45A : 0x66E8B45A);
        c.drawCircle(skillRect.left + dp(17), skillRect.centerY(), dp(6), p);
        txt.setColor(skillReady ? 0xFFF2E3C6 : 0xFF8B8F98);
        txt.setTextSize(dp(9));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText(general < 0 ? "未任命" : (skillCd > 0 ? skillName() + " " + (int) Math.ceil(skillCd) + "s" : skillName() + "技"),
                skillRect.centerX() + dp(7), skillRect.centerY() + dp(3), txt);

        p.setColor(0x22303848);
        c.drawRoundRect(speedRect, dp(10), dp(10), p);
        txt.setColor(battleSpeed == 2 ? 0xFFFFC857 : 0xFF8FA2BC);
        txt.setTextSize(dp(9));
        c.drawText(battleSpeed + "×", speedRect.centerX(), speedRect.centerY() + dp(3), txt);
        txt.setTextAlign(Paint.Align.LEFT);

        if (skillTimer > 0) {
            String st = general == 0 ? "铁壁 · 减伤30%" : (general == 2 ? "冲锋 · 移速+60%" : "火箭 · 灼烧中");
            txt.setColor(0xFF8FD3FF);
            txt.setTextSize(dp(8.5f));
            txt.setTextAlign(Paint.Align.CENTER);
            c.drawText(st + "  " + (int) Math.ceil(skillTimer) + "s", W / 2f, dp(40), txt);
            txt.setTextAlign(Paint.Align.LEFT);
        }

        if (buffTimer > 0) {
            txt.setColor(0xFFFFD166);
            txt.setTextSize(dp(8.5f));
            txt.setTextAlign(Paint.Align.CENTER);
            c.drawText("擂鼓 · 攻击 +50%  " + (int) Math.ceil(buffTimer) + "s", W / 2f, dp(52), txt);
            txt.setTextAlign(Paint.Align.LEFT);
        }
    }

    void drawCardIcon(Canvas c, int type, float x, float y, float s, int era) {
        if (type == RAM) drawRam(c, x, y + s * 0.25f, s, PLAYER, 1, era);
        else if (type == CATAPULT) drawCatapult(c, x, y + s * 0.25f, s, PLAYER, 1, era);
        else drawSoldier(c, x, y + s * 0.5f, s, PLAYER, type, 0, 1, era);
    }

    float armoryRowTop(int i) { return dp(74) + i * dp(44); }

    void drawCityBackdrop(Canvas c) {
        p.setShader(new LinearGradient(0, 0, 0, H,
                new int[]{0xFF08101A, 0xFF243247, 0xFF7A4B3C, 0xFFC98250},
                new float[]{0f, 0.42f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);
        p.setShader(null);

        p.setColor(0x33FFD58A);
        c.drawCircle(W * 0.78f, H * 0.18f, dp(46), p);
        p.setColor(0xFFFFD58A);
        c.drawCircle(W * 0.78f, H * 0.18f, dp(22), p);

        path.reset();
        path.moveTo(0, H * 0.5f);
        path.lineTo(W * 0.15f, H * 0.34f);
        path.lineTo(W * 0.3f, H * 0.46f);
        path.lineTo(W * 0.48f, H * 0.30f);
        path.lineTo(W * 0.66f, H * 0.44f);
        path.lineTo(W * 0.85f, H * 0.32f);
        path.lineTo(W, H * 0.42f);
        path.lineTo(W, H);
        path.lineTo(0, H);
        path.close();
        p.setColor(0x77242A36);
        c.drawPath(path, p);

        // 城墙剪影
        p.setColor(0xFF3B2E26);
        c.drawRect(0f, H * 0.62f, (float) W, (float) H, p);
        p.setColor(0xFF554033);
        for (int i = 0; i < 18; i++) {
            if (i % 2 == 0) c.drawRect(i * W / 18f, H * 0.585f, (i + 1) * W / 18f, H * 0.62f, p);
        }
        p.setColor(0x33503E2C);
        for (int i = 0; i < 5; i++) c.drawRect(0, H * 0.66f + i * dp(15), W, H * 0.66f + i * dp(15) + dp(1), p);

        // 城门
        p.setColor(0xFF1A130E);
        rect.set(W * 0.46f, H * 0.70f, W * 0.54f, H);
        c.drawRect(rect, p);
        p.setColor(0xFF6B4529);
        rect.set(W * 0.47f, H * 0.72f, W * 0.53f, H);
        c.drawRect(rect, p);
        p.setColor(0xFFB28A54);
        c.drawCircle(W * 0.5f, H * 0.82f, dp(3), p);

        // 民居：数量随建造增加
        for (int i = 0; i < houses; i++) {
            float hx = dp(8) + (i % 6) * (W * 0.155f);
            float hy = H - dp(18) - (i / 6) * dp(30);
            float hw = dp(24), hh = dp(18 + (i % 3) * 4);
            p.setColor(i % 2 == 0 ? 0xFF6B4B35 : 0xFF5A4030);
            c.drawRect(hx, hy - hh, hx + hw, hy, p);
            path.reset();
            path.moveTo(hx - dp(3), hy - hh);
            path.lineTo(hx + hw / 2f, hy - hh - dp(10));
            path.lineTo(hx + hw + dp(3), hy - hh);
            path.close();
            p.setColor(0xFF823F32);
            c.drawPath(path, p);
            p.setColor(0xFFFFC857);
            c.drawRect(hx + dp(5), hy - hh + dp(7), hx + dp(9), hy - hh + dp(11), p);
            c.drawRect(hx + dp(15), hy - hh + dp(7), hx + dp(19), hy - hh + dp(11), p);
            if (cityLevel >= 3) {
                p.setColor(0xFF8FD3FF);
                c.drawRect(hx + hw - dp(5), hy - hh - dp(6), hx + hw - dp(4), hy - hh - dp(18), p);
                p.setColor(0x667CFFB2);
                c.drawCircle(hx + hw - dp(4), hy - hh - dp(18), dp(3), p);
            }
        }

        // 城楼与旗
        p.setColor(0xFF5C4432);
        c.drawRect(0, H * 0.55f, W * 0.18f, H * 0.64f, p);
        p.setColor(0xFF8A3B32);
        c.drawRect(dp(12), H * 0.51f, dp(15), H * 0.58f, p);
        path.reset();
        path.moveTo(dp(15), H * 0.51f);
        path.lineTo(dp(42), H * 0.525f);
        path.lineTo(dp(15), H * 0.54f);
        path.close();
        c.drawPath(path, p);

        // 烟
        p.setColor(0x22E8D8C0);
        for (int i = 0; i < 5; i++) {
            float cx = ((cloudT * (4 + i) + i * W * 0.23f) % (W + dp(80))) - dp(40);
            c.drawCircle(cx, H * 0.58f - i * dp(6), dp(8 + i * 2), p);
        }
        drawVignette(c);
    }

    void drawPopupHome(Canvas c) {
        p.setColor(0x18232E);
        c.drawRoundRect(castleHot, dp(10), dp(10), p);
        p.setColor(0x22E8B45A);
        c.drawRoundRect(castleHot, dp(10), dp(10), p);
        drawMiniCastle(c, castleHot.left + dp(24), castleHot.centerY() + dp(2), dp(28));
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(10));
        c.drawText("城池", castleHot.left + dp(48), castleHot.top + dp(26), txt);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(7));
        c.drawText("升级城池 / 城墙 / 箭塔 / 点将", castleHot.left + dp(48), castleHot.top + dp(43), txt);

        p.setColor(0x18232E);
        c.drawRoundRect(houseHot, dp(10), dp(10), p);
        p.setColor(0x225CE1A0);
        c.drawRoundRect(houseHot, dp(10), dp(10), p);
        drawMiniHouse(c, houseHot.left + dp(24), houseHot.centerY() + dp(2), dp(28));
        txt.setColor(0xFFF2E3C6);
        c.drawText("房屋", houseHot.left + dp(48), houseHot.top + dp(26), txt);
        txt.setColor(0xFF8FA2BC);
        c.drawText("建造民居 / 征收税赋", houseHot.left + dp(48), houseHot.top + dp(43), txt);

        float by = houseHot.bottom + dp(18);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(9.5f));
        c.drawText("金币 " + coins, popupRect.left + dp(16), by, txt);
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(8));
        c.drawText("城池 Lv." + cityLevel + "  民居 " + houses + "/" + MAX_HOUSE + "  税赋 +" + taxAmount(), popupRect.left + dp(16), by + dp(17), txt);
        c.drawText("主将 " + (general >= 0 ? G_NAME[general] : "未任命"), popupRect.left + dp(16), by + dp(33), txt);
        txt.setColor(0xFF6C7A90);
        c.drawText("点击城池或房屋，在左侧面板升级", popupRect.left + dp(16), by + dp(49), txt);
    }

    void drawMiniCastle(Canvas c, float x, float y, float s) {
        p.setColor(0xFF6B5135);
        c.drawRect(x - s * 0.42f, y - s * 0.28f, x + s * 0.42f, y + s * 0.32f, p);
        p.setColor(0xFFE8B45A);
        c.drawRect(x - s * 0.5f, y - s * 0.48f, x - s * 0.22f, y - s * 0.28f, p);
        c.drawRect(x + s * 0.22f, y - s * 0.48f, x + s * 0.5f, y - s * 0.28f, p);
        c.drawRect(x - s * 0.14f, y - s * 0.58f, x + s * 0.14f, y - s * 0.28f, p);
        p.setColor(0xFF0B1118);
        c.drawRect(x - s * 0.12f, y, x + s * 0.12f, y + s * 0.32f, p);
    }

    void drawMiniHouse(Canvas c, float x, float y, float s) {
        p.setColor(0xFF6B4B35);
        c.drawRect(x - s * 0.36f, y - s * 0.05f, x + s * 0.36f, y + s * 0.34f, p);
        p.setColor(0xFF823F32);
        path.reset();
        path.moveTo(x - s * 0.46f, y - s * 0.05f);
        path.lineTo(x, y - s * 0.38f);
        path.lineTo(x + s * 0.46f, y - s * 0.05f);
        path.close();
        c.drawPath(path, p);
        p.setColor(0xFFFFC857);
        c.drawRect(x - s * 0.18f, y + s * 0.08f, x - s * 0.02f, y + s * 0.22f, p);
        c.drawRect(x + s * 0.06f, y + s * 0.08f, x + s * 0.22f, y + s * 0.22f, p);
    }

    void drawPopup(Canvas c) {
        String[] tabs = {"城池", "房屋", "点将"};
        for (int i = 0; i < 3; i++) drawCityTab(c, popupTabRects[i], tabs[i], popupTab == i);

        p.setColor(0x18232E);
        c.drawCircle(popupCloseRect.centerX(), popupCloseRect.centerY(), dp(12), p);
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(12));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText("×", popupCloseRect.centerX(), popupCloseRect.centerY() + dp(4), txt);
        txt.setTextAlign(Paint.Align.LEFT);

        if (popupTab == 0) {
            boolean cityMax = cityLevel >= MAX_CITY;
            boolean cityOk = !cityMax && coins >= cityCost();
            drawCityButton(c, cityButtons[1], "升级城池",
                    cityMax ? "城池已满级" : cityCost() + " 金 · 大营/军令/武器上限", cityOk, 0xFFE8B45A);

            boolean wallMax = wallLevel >= MAX_WALL;
            boolean wallOk = !wallMax && coins >= wallCost();
            drawCityButton(c, wallRect, "加固城墙",
                    wallMax ? "城墙已满级" : wallCost() + " 金 · 大营生命 +18%", wallOk, 0xFF5CE1A0);

            boolean towerMax = towerLevel >= MAX_TOWER;
            boolean towerOk = !towerMax && coins >= towerCost();
            drawCityButton(c, towerRect, "修建箭塔",
                    towerMax ? "箭塔已满级" : towerCost() + " 金 · 自动射击敌军", towerOk, 0xFF8FD3FF);

            drawCityButton(c, cityButtons[2], "兵器坊", "升级四类兵种武器", true, 0xFF8FD3FF);
            drawCityButton(c, generalTabRect, "点将台",
                    general >= 0 ? "当前主将：" + G_NAME[general] : "解锁并任命主将", true, 0xFFE8B45A);
        } else if (popupTab == 1) {
            boolean houseMax = houses >= MAX_HOUSE;
            boolean houseOk = !houseMax && coins >= houseCost();
            drawCityButton(c, cityButtons[0], "建造房屋",
                    houseMax ? "民居已满 " + houses + "/" + MAX_HOUSE : houseCost() + " 金 · 增加税赋与奖励", houseOk, 0xFF5CE1A0);

            long now = System.currentTimeMillis();
            long remain = 20 - (now - lastTax) / 1000;
            boolean taxOk = remain <= 0;
            drawCityButton(c, cityButtons[3], "征收税赋",
                    taxOk ? "+" + taxAmount() + " 金 · 20 秒冷却" : "冷却 " + remain + " 秒", taxOk, 0xFFFFC857);

            drawHouseInfo(c);
        } else {
            for (int i = 0; i < MAX_GENERAL; i++) drawGeneralCard(c, i, generalRects[i]);
        }
        drawToastAt(c, popupRect.top + dp(48));
    }

    void drawHouseInfo(Canvas c) {
        p.setColor(0xCC0B1118);
        c.drawRoundRect(defInfoRect, dp(10), dp(10), p);
        stroke.setColor(0x44FFFFFF);
        stroke.setStrokeWidth(dp(0.8f));
        c.drawRoundRect(defInfoRect, dp(10), dp(10), stroke);
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(7));
        c.drawText("民居概览", defInfoRect.left + dp(9), defInfoRect.top + dp(13), txt);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(8));
        c.drawText("民居 " + houses + "/" + MAX_HOUSE + "    每次税赋 +" + taxAmount(), defInfoRect.left + dp(9), defInfoRect.top + dp(28), txt);
        c.drawText("通关奖励 +" + houses * 25 + " 金 · 民居越多税越高", defInfoRect.left + dp(9), defInfoRect.top + dp(42), txt);
    }

    void drawMenu(Canvas c) {
        p.setColor(0x8A08101A);
        c.drawRect(0, 0, W, H, p);

        // 标题
        p.setColor(0xFF8A3B32);
        c.drawCircle(dp(30), dp(28), dp(18), p);
        p.setColor(0xFFE8B45A);
        txt.setTextSize(dp(12));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText("城", dp(30), dp(33), txt);
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(23));
        c.drawText("烽火攻城", dp(54), dp(35), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(9));
        c.drawText("选择关卡出征 · 主城建设有独立入口", dp(54), dp(50), txt);

        // 左侧预留升级面板：点城池或房屋后在这里弹出
        rect.set(popupRect);
        p.setColor(0xDD0B1118);
        c.drawRoundRect(rect, dp(14), dp(14), p);
        stroke.setColor(0x66E8B45A);
        stroke.setStrokeWidth(dp(1));
        c.drawRoundRect(rect, dp(14), dp(14), stroke);
        if (!popupOpen) drawPopupHome(c); else drawPopup(c);

        // 右侧关卡
        txt.setColor(0xFFE8B45A);
        txt.setTextSize(dp(10));
        c.drawText("出征关卡", menuRightX, dp(86), txt);
        for (int i = 0; i < MAX_LEVEL; i++) {
            RectF r = levelRects[i];
            boolean open = i + 1 <= unlocked;
            boolean sel = i + 1 == selectedLevel;
            p.setColor(sel ? 0xEE24384A : (open ? 0xEE1D2A36 : 0x88404A55));
            c.drawRoundRect(r, dp(9), dp(9), p);
            if (sel) {
                stroke.setColor(0xFFE8B45A);
                stroke.setStrokeWidth(dp(1.6f));
                c.drawRoundRect(r, dp(9), dp(9), stroke);
            }
            p.setColor(open ? 0x33E8B45A : 0x22FFFFFF);
            c.drawRoundRect(r, dp(9), dp(9), p);
            txt.setTextAlign(Paint.Align.LEFT);
            txt.setColor(open ? 0xFFE8B45A : 0xFF6A7078);
            if (MAX_LEVEL > 8) {
                txt.setTextSize(dp(7));
                c.drawText(String.format(Locale.US, "%02d", i + 1), r.left + dp(6), r.top + dp(10), txt);
                txt.setTextSize(dp(9));
                txt.setColor(open ? 0xFFF2E3C6 : 0xFF767D86);
                c.drawText(open ? LEVEL_NAME[i] : "未解锁", r.left + dp(6), r.top + dp(23), txt);
                txt.setTextSize(dp(6.2f));
                txt.setColor(open ? 0xFF8FD3FF : 0xFF68707A);
                c.drawText(open ? LEVEL_ERA[i] : "—", r.left + dp(6), r.top + dp(34), txt);
            } else {
                txt.setTextSize(dp(8));
                c.drawText(String.format(Locale.US, "%02d", i + 1), r.left + dp(7), r.top + dp(13), txt);
                txt.setTextSize(dp(10));
                txt.setColor(open ? 0xFFF2E3C6 : 0xFF767D86);
                c.drawText(open ? LEVEL_NAME[i] : "未解锁", r.left + dp(7), r.top + dp(30), txt);
                txt.setTextSize(dp(7));
                txt.setColor(open ? 0xFF8FD3FF : 0xFF68707A);
                c.drawText(open ? LEVEL_ERA[i] : "—", r.left + dp(7), r.top + dp(43), txt);
            }
            if (open) {
                txt.setTextSize(dp(6.5f));
                txt.setColor(0xFFFFC857);
                txt.setTextAlign(Paint.Align.RIGHT);
                c.drawText(starText(stars[i]), r.right - dp(6), r.bottom - dp(5), txt);
                txt.setTextAlign(Paint.Align.LEFT);
            }
            if (!open) {
                p.setColor(0x33000000);
                c.drawRoundRect(r, dp(9), dp(9), p);
            }
        }

        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFFB9C7D6);
        txt.setTextSize(dp(8.5f));
        c.drawText("已选 第" + selectedLevel + "关 · " + LEVEL_NAME[selectedLevel - 1] + " · " + LEVEL_ERA[selectedLevel - 1],
                menuRightX, dp(228), txt);
        c.drawText("城门 " + (820 + selectedLevel * 360) + "    波次 " + (3 + Math.min(selectedLevel, 5)), menuRightX, dp(242), txt);

        boolean canStart = selectedLevel <= unlocked;
        p.setColor(canStart ? 0xFFE8B45A : 0x55404A55);
        c.drawRoundRect(startRect, dp(14), dp(14), p);
        p.setColor(0x33FFFFFF);
        c.drawRoundRect(startRect, dp(14), dp(14), p);
        txt.setColor(canStart ? 0xFF17212B : 0xFF89919C);
        txt.setTextSize(dp(14));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        c.drawText(canStart ? "出征 · 第" + selectedLevel + "关" : "关卡未解锁", startRect.centerX(), startRect.centerY() + dp(5), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextAlign(Paint.Align.LEFT);

        txt.setColor(0xFF6C7A90);
        txt.setTextSize(dp(7.5f));
        c.drawText("v1.7.1 · 触控修复", dp(12), H - dp(6), txt);
    }

    void drawCityTab(Canvas c, RectF r, String text, boolean active) {
        p.setColor(active ? 0xEE24384A : 0xCC18232E);
        c.drawRoundRect(r, dp(8), dp(8), p);
        if (active) {
            stroke.setColor(0xFFE8B45A);
            stroke.setStrokeWidth(dp(1.2f));
            c.drawRoundRect(r, dp(8), dp(8), stroke);
        }
        txt.setColor(active ? 0xFFFFE2AE : 0xFF8FA2BC);
        txt.setTextSize(dp(9.5f));
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText(text, r.centerX(), r.centerY() + dp(3.2f), txt);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawGeneralCard(Canvas c, int i, RectF r) {
        boolean unlockedG = generalUnlocked[i];
        boolean selected = general == i;
        boolean afford = coins >= G_COST[i];
        p.setColor(selected ? 0xEE2A3F4E : (unlockedG ? 0xEE1D2A36 : 0xCC18232E));
        c.drawRoundRect(r, dp(10), dp(10), p);
        p.setColor((G_ACCENT[i] & 0x22FFFFFF));
        c.drawRoundRect(r, dp(10), dp(10), p);
        stroke.setColor(selected ? G_ACCENT[i] : (unlockedG ? 0x888FD3FF : 0x44FFFFFF));
        stroke.setStrokeWidth(dp(selected ? 1.6f : 1));
        c.drawRoundRect(r, dp(10), dp(10), stroke);

        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(selected ? 0xFFFFFFFF : (unlockedG ? 0xFFF2E3C6 : 0xFF8FA2BC));
        txt.setTextSize(dp(10.5f));
        c.drawText(G_NAME[i], r.left + dp(9), r.top + dp(17), txt);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(6.8f));
        c.drawText(G_DESC[i], r.left + dp(9), r.top + dp(32), txt);

        if (selected) {
            txt.setColor(0xFF5CE1A0);
            c.drawText("出战中 · 已生效", r.left + dp(9), r.top + dp(49), txt);
        } else if (unlockedG) {
            txt.setColor(0xFF8FD3FF);
            c.drawText("已解锁 · 点选出战", r.left + dp(9), r.top + dp(49), txt);
        } else {
            txt.setColor(afford ? 0xFFFFC857 : 0xFF6E7580);
            c.drawText(G_COST[i] + " 金 · 点击解锁", r.left + dp(9), r.top + dp(49), txt);
        }
        if (selected) {
            p.setColor(0x33E8B45A);
            c.drawCircle(r.right - dp(15), r.top + dp(15), dp(5), p);
        }
    }

    void drawDefInfo(Canvas c) {
        p.setColor(0xCC0B1118);
        c.drawRoundRect(defInfoRect, dp(10), dp(10), p);
        stroke.setColor(0x44FFFFFF);
        stroke.setStrokeWidth(dp(0.8f));
        c.drawRoundRect(defInfoRect, dp(10), dp(10), stroke);
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(7));
        c.drawText("城防概览", defInfoRect.left + dp(9), defInfoRect.top + dp(13), txt);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(8));
        c.drawText("城墙 Lv." + wallLevel + "  大营 +" + (int) (wallBonus() * 100) + "%",
                defInfoRect.left + dp(9), defInfoRect.top + dp(28), txt);
        c.drawText("箭塔 Lv." + towerLevel + "  伤害 " + (int) towerDamage(),
                defInfoRect.left + dp(9), defInfoRect.top + dp(42), txt);
    }

    void drawStatChip(Canvas c, float x, float y, float w, String label, String value, int accent) {
        rect.set(x, y, x + w, y + dp(40));
        p.setColor(0xDD0B1118);
        c.drawRoundRect(rect, dp(9), dp(9), p);
        p.setColor((accent & 0x22FFFFFF));
        c.drawRoundRect(rect, dp(9), dp(9), p);
        stroke.setColor(0x44FFFFFF);
        stroke.setStrokeWidth(dp(0.8f));
        c.drawRoundRect(rect, dp(9), dp(9), stroke);
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(0xFF8FA2BC);
        txt.setTextSize(dp(7.2f));
        c.drawText(label, x + dp(9), y + dp(12), txt);
        txt.setColor(accent);
        txt.setTextSize(dp(10.5f));
        c.drawText(value, x + dp(9), y + dp(30), txt);
    }

    String starText(int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 3; i++) b.append(i < n ? "★" : "☆");
        return b.toString();
    }

    void drawCityButton(Canvas c, RectF r, String title, String sub, boolean enabled, int accent) {
        p.setColor(enabled ? 0xEE18232E : 0x88404A55);
        c.drawRoundRect(r, dp(10), dp(10), p);
        p.setColor(enabled ? (accent & 0x33FFFFFF) : 0x22FFFFFF);
        c.drawRoundRect(r, dp(10), dp(10), p);
        if (enabled) {
            stroke.setColor(accent);
            stroke.setStrokeWidth(dp(1));
            c.drawRoundRect(r, dp(10), dp(10), stroke);
        }
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setColor(enabled ? 0xFFF2E3C6 : 0xFF7B818A);
        txt.setTextSize(dp(9.5f));
        c.drawText(title, r.left + dp(11), r.top + dp(14), txt);
        txt.setColor(enabled ? accent : 0xFF6E7580);
        txt.setTextSize(dp(7.3f));
        c.drawText(sub, r.left + dp(11), r.top + dp(27), txt);
    }

    void drawArmory(Canvas c) {
        p.setColor(0xDD08101A);
        c.drawRect(0, 0, W, H, p);
        rect.set(dp(14), dp(10), W - dp(14), H - dp(10));
        p.setColor(0xEE101A24);
        c.drawRoundRect(rect, dp(16), dp(16), p);
        stroke.setColor(0x66E8B45A);
        stroke.setStrokeWidth(dp(1));
        c.drawRoundRect(rect, dp(16), dp(16), stroke);

        txt.setColor(0xFFE8B45A);
        txt.setTextSize(dp(19));
        txt.setTextAlign(Paint.Align.LEFT);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText("兵器坊", dp(30), dp(38), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextSize(dp(8.5f));
        txt.setColor(0xFFB9C7D6);
        c.drawText("升级兵种武器提升攻击；武器等级不能超过城池等级", dp(30), dp(52), txt);
        txt.setTextAlign(Paint.Align.RIGHT);
        txt.setColor(0xFFFFC857);
        txt.setTextSize(dp(11));
        c.drawText("金币 " + coins, W - dp(30), dp(38), txt);
        txt.setTextAlign(Paint.Align.LEFT);

        int era = eraOf(selectedLevel);
        for (int i = 0; i < 4; i++) {
            float top = armoryRowTop(i);
            rect.set(dp(24), top, W - dp(24), top + dp(38));
            p.setColor(0xEE18232E);
            c.drawRoundRect(rect, dp(9), dp(9), p);
            drawCardIcon(c, i, dp(50), top + dp(19), dp(22), era);

            txt.setColor(0xFFF2E3C6);
            txt.setTextSize(dp(10.5f));
            c.drawText(unitName(i, era), dp(72), top + dp(15), txt);
            txt.setTextSize(dp(7.8f));
            txt.setColor(0xFF8FD3FF);
            c.drawText("Lv." + weapon[i] + " / " + MAX_WEAPON + "    攻击 +" + (weapon[i] * 12) + "%", dp(72), top + dp(28), txt);

            boolean maxed = weapon[i] >= MAX_WEAPON;
            boolean cityLimit = weapon[i] >= cityLevel;
            boolean can = !maxed && !cityLimit && coins >= weaponCost(i);
            RectF b = weaponRects[i];
            p.setColor(can ? 0xFFE8B45A : 0x55404A55);
            c.drawRoundRect(b, dp(10), dp(10), p);
            txt.setTextAlign(Paint.Align.CENTER);
            txt.setColor(can ? 0xFF17212B : 0xFF8A929C);
            txt.setTextSize(dp(8.2f));
            String label = maxed ? "已满级" : (cityLimit ? "需城池 Lv." + (weapon[i] + 1) : "升级 " + weaponCost(i) + " 金");
            c.drawText(label, b.centerX(), b.centerY() + dp(3), txt);
            txt.setTextAlign(Paint.Align.LEFT);
        }

        txt.setColor(0xFF6C7A90);
        txt.setTextSize(dp(7.5f));
        c.drawText("提示：升级城池后，才能继续提升武器等级。", dp(24), H - dp(64), txt);

        p.setColor(0xFFE8B45A);
        c.drawRoundRect(armoryBackRect, dp(13), dp(13), p);
        txt.setColor(0xFF17212B);
        txt.setTextSize(dp(11));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        c.drawText("返回主城", armoryBackRect.centerX(), armoryBackRect.centerY() + dp(4), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawPause(Canvas c) {
        p.setColor(0xB3000000);
        c.drawRect(0, 0, W, H, p);
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(24));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText("暂 停", W / 2f, H * 0.30f, txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setTextSize(dp(9.5f));
        txt.setColor(0xFFB9C7D6);
        c.drawText("战场已冻结，军令与波次停止恢复", W / 2f, H * 0.30f + dp(24), txt);
        float by = H * 0.48f;
        drawWideButton(c, "继续攻城", by, true);
        drawWideButton(c, "回城（主城）", by + dp(56), false);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawResult(Canvas c, boolean win) {
        p.setColor(0xC0000000);
        c.drawRect(0, 0, W, H, p);
        p.setColor(0xEE131C25);
        rect.set(W / 2f - dp(210), H * 0.16f, W / 2f + dp(210), H * 0.84f);
        c.drawRoundRect(rect, dp(18), dp(18), p);
        p.setColor(win ? 0xFFE8B45A : 0xFFD65A3A);
        c.drawCircle(W / 2f, H * 0.28f, dp(25), p);
        txt.setColor(0xFF17212B);
        txt.setTextSize(dp(16));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("serif", Typeface.BOLD));
        c.drawText(win ? "破" : "败", W / 2f, H * 0.28f + dp(6), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        txt.setColor(0xFFF2E3C6);
        txt.setTextSize(dp(20));
        c.drawText(win ? "城门已破" : "大营失守", W / 2f, H * 0.36f, txt);
        txt.setTextSize(dp(9.5f));
        txt.setColor(0xFFB9C7D6);
        c.drawText(win ? "第" + level + "关 · " + LEVEL_NAME[level - 1] + " 完成"
                : "敌军突破防线，再整旗鼓", W / 2f, H * 0.36f + dp(22), txt);
        if (win) {
            txt.setTextSize(dp(15));
            txt.setColor(0xFFFFC857);
            c.drawText(starText(stars[level - 1]), W / 2f, H * 0.36f + dp(42), txt);
            txt.setTextSize(dp(8.5f));
            txt.setColor(0xFFB9C7D6);
            c.drawText("用时 " + (int) time + "s · 士气峰值 " + (int) bestMorale + "%"
                            + (speedBonusGold > 0 ? " · 速攻 +" + (int) speedBonusGold + " 金" : ""),
                    W / 2f, H * 0.36f + dp(60), txt);
        }

        float by = H * 0.84f - dp(106);
        if (win && level < MAX_LEVEL) drawWideButton(c, "进入下一关", by, true);
        else if (win) drawWideButton(c, "回城（主城）", by, true);
        else drawWideButton(c, "重新攻城", by, true);
        if (win && level < MAX_LEVEL) drawWideButton(c, "回城（主城）", by + dp(58), false);
        else drawWideButton(c, (win ? "重打本关" : "回城（主城）"), by + dp(58), false);
        txt.setTextAlign(Paint.Align.LEFT);
    }

    void drawWideButton(Canvas c, String s, float y, boolean primary) {
        rect.set(W / 2f - dp(116), y, W / 2f + dp(116), y + dp(46));
        p.setColor(primary ? 0xFFE8B45A : 0x334A5868);
        c.drawRoundRect(rect, dp(14), dp(14), p);
        txt.setColor(primary ? 0xFF17212B : 0xFFDCE6F0);
        txt.setTextSize(dp(13));
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create("sans-serif", primary ? Typeface.BOLD : Typeface.NORMAL));
        c.drawText(s, W / 2f, y + dp(28), txt);
        txt.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    // ------------------------------------------------------------------ touch

    void buildHouse() {
        if (houses >= MAX_HOUSE) return;
        int cost = houseCost();
        if (coins < cost) return;
        coins -= cost;
        houses++;
        saveProgress();
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        invalidate();
    }

    void upgradeCity() {
        if (cityLevel >= MAX_CITY) return;
        int cost = cityCost();
        if (coins < cost) return;
        coins -= cost;
        cityLevel++;
        saveProgress();
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        invalidate();
    }

    void selectGeneral(int i) {
        if (generalUnlocked[i]) {
            if (general == i) return;
            general = i;
            saveProgress();
            showToast("已任命 " + G_NAME[i]);
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            return;
        }
        if (coins < G_COST[i]) {
            showToast("金币不足，需 " + G_COST[i]);
            return;
        }
        coins -= G_COST[i];
        generalUnlocked[i] = true;
        general = i;
        saveProgress();
        showToast("解锁并任命 " + G_NAME[i]);
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    void upgradeWall() {
        if (wallLevel >= MAX_WALL) { showToast("城墙已满级"); return; }
        int cost = wallCost();
        if (coins < cost) { showToast("金币不足，需 " + cost); return; }
        coins -= cost;
        wallLevel++;
        saveProgress();
        showToast("城墙升至 Lv." + wallLevel);
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    void upgradeTower() {
        if (towerLevel >= MAX_TOWER) { showToast("箭塔已满级"); return; }
        int cost = towerCost();
        if (coins < cost) { showToast("金币不足，需 " + cost); return; }
        coins -= cost;
        towerLevel++;
        saveProgress();
        showToast("箭塔升至 Lv." + towerLevel);
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    void collectTax() {
        if (System.currentTimeMillis() - lastTax < 20_000L) return;
        coins += taxAmount();
        lastTax = System.currentTimeMillis();
        saveProgress();
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        invalidate();
    }

    void upgradeWeapon(int type) {
        if (weapon[type] >= MAX_WEAPON) return;
        if (weapon[type] >= cityLevel) return;
        int cost = weaponCost(type);
        if (coins < cost) return;
        coins -= cost;
        weapon[type]++;
        saveProgress();
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getAction();
        float x = e.getX(), y = e.getY();

        if (state == PLAY) {
            if (dragging) {
                dragX = x;
                dragY = y;
                if (action == MotionEvent.ACTION_MOVE) { invalidate(); return true; }
                if (action == MotionEvent.ACTION_UP) { dropDrag(x, y); return true; }
                if (action == MotionEvent.ACTION_CANCEL) {
                    dragging = false;
                    dragType = -1;
                    invalidate();
                    return true;
                }
                return true;
            }
            if (action != MotionEvent.ACTION_DOWN) return true;
            if (pauseRect.contains(x, y)) { state = PAUSED; invalidate(); return true; }
            if (abilityRect.contains(x, y)) { castFire(); invalidate(); return true; }
            if (buffRect.contains(x, y)) { castDrum(); invalidate(); return true; }
            if (skillRect.contains(x, y)) { castSkill(); invalidate(); return true; }
            if (speedRect.contains(x, y)) { battleSpeed = battleSpeed == 1 ? 2 : 1; invalidate(); return true; }
            for (int i = 0; i < 4; i++) {
                if (cards[i].contains(x, y)) { beginDrag(i, x, y); return true; }
            }
            return true;
        }

        if (action != MotionEvent.ACTION_DOWN) return true;

        if (state == MENU) {
            // 右侧关卡与出征始终优先响应，弹窗打开时也能直接选关
            for (int i = 0; i < MAX_LEVEL; i++) {
                if (i + 1 <= unlocked && hit(levelRects[i], x, y)) {
                    selectedLevel = i + 1;
                    popupOpen = false;
                    saveProgress();
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    invalidate();
                    return true;
                }
            }
            if (hit(startRect, x, y) && selectedLevel <= unlocked) {
                popupOpen = false;
                startLevel(selectedLevel);
                return true;
            }
            if (hit(castleHot, x, y)) { popupOpen = true; popupTab = 0; invalidate(); return true; }
            if (hit(houseHot, x, y)) { popupOpen = true; popupTab = 1; invalidate(); return true; }

            if (popupOpen) {
                if (hit(popupCloseRect, x, y)) { popupOpen = false; invalidate(); return true; }
                for (int i = 0; i < 3; i++) {
                    if (hit(popupTabRects[i], x, y)) { popupTab = i; invalidate(); return true; }
                }
                if (popupTab == 0) {
                    if (hit(cityButtons[1], x, y)) { upgradeCity(); return true; }
                    if (hit(wallRect, x, y)) { upgradeWall(); return true; }
                    if (hit(towerRect, x, y)) { upgradeTower(); return true; }
                    if (hit(cityButtons[2], x, y)) { state = ARMORY; invalidate(); return true; }
                    if (hit(generalTabRect, x, y)) { popupTab = 2; invalidate(); return true; }
                } else if (popupTab == 1) {
                    if (hit(cityButtons[0], x, y)) { buildHouse(); return true; }
                    if (hit(cityButtons[3], x, y)) { collectTax(); return true; }
                } else {
                    for (int i = 0; i < MAX_GENERAL; i++) {
                        if (hit(generalRects[i], x, y)) { selectGeneral(i); return true; }
                    }
                }
                if (!hit(popupRect, x, y)) { popupOpen = false; invalidate(); }
                return true;
            }
            return true;
        }

        if (state == ARMORY) {
            for (int i = 0; i < 4; i++) {
                if (weaponRects[i].contains(x, y)) { upgradeWeapon(i); return true; }
            }
            if (armoryBackRect.contains(x, y)) { state = MENU; saveProgress(); invalidate(); return true; }
            return true;
        }

        if (state == PAUSED) {
            rect.set(W / 2f - dp(116), H * 0.48f, W / 2f + dp(116), H * 0.48f + dp(46));
            if (rect.contains(x, y)) { state = PLAY; lastFrame = System.currentTimeMillis(); invalidate(); return true; }
            rect.set(W / 2f - dp(116), H * 0.48f + dp(56), W / 2f + dp(116), H * 0.48f + dp(56) + dp(46));
            if (rect.contains(x, y)) { state = MENU; saveProgress(); invalidate(); return true; }
            return true;
        }

        if (state == WIN || state == LOSE) {
            float by = H * 0.84f - dp(106);
            rect.set(W / 2f - dp(116), by, W / 2f + dp(116), by + dp(46));
            if (rect.contains(x, y)) {
                if (state == WIN && level < MAX_LEVEL) startLevel(level + 1);
                else if (state == WIN) { state = MENU; saveProgress(); }
                else startLevel(level);
                invalidate();
                return true;
            }
            rect.set(W / 2f - dp(116), by + dp(58), W / 2f + dp(116), by + dp(58) + dp(46));
            if (rect.contains(x, y)) {
                if (state == WIN && level < MAX_LEVEL) { state = MENU; saveProgress(); }
                else if (state == WIN) startLevel(level);
                else { state = MENU; saveProgress(); }
                invalidate();
                return true;
            }
        }
        return true;
    }

}
