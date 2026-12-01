package com.lspnova.manager;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/**
 * LSP Nova - a beginner-friendly companion UI for the Vector / LSPosed manager.
 *
 * Design basis: JingMatrix/Vector @ 7afa2b83a37c, module manager-ui
 * (StatusHeader, ModuleRow, PanelHeader, TopLevelDestination, InstallStep).
 * This app is intentionally dependency-free: plain android.widget + code-built
 * Material-3-like cards, so it builds with aapt2/d8/apksigner alone.
 *
 * It never requests root, never executes su and never modifies the system.
 */
public class MainActivity extends Activity {

    static final String REPO = "https://github.com/lyu323/LSP-Nova-Manager";
    static final String APK_URL = REPO + "/releases/latest/download/LSP-Nova-Manager.apk";
    static final String VECTOR = "https://github.com/JingMatrix/Vector/releases/latest";
    static final String MODULES = "https://modules.lsposed.org/";
    static final String UPSTREAM = "https://github.com/JingMatrix/Vector";

    static final int M = LinearLayout.LayoutParams.MATCH_PARENT;
    static final int W = LinearLayout.LayoutParams.WRAP_CONTENT;

    LinearLayout root, content, nav;
    TextView[] tabLabels = new TextView[4];
    View[] indicators = new View[4];
    int current = 0;
    boolean dark = true;
    boolean[] done = {false, false, false, false};

    int C_BG, C_SURFACE, C_SURFACE2, C_PRIMARY, C_ACCENT, C_OK, C_WARN, C_TEXT, C_SUB, C_LINE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyPalette();
        buildChrome();
        show(0);
    }

    void applyPalette() {
        if (dark) {
            C_BG = 0xFF0E1018; C_SURFACE = 0xFF181C28; C_SURFACE2 = 0xFF20263A;
            C_PRIMARY = 0xFF7C6CFF; C_ACCENT = 0xFF38BDF8; C_OK = 0xFF34D399;
            C_WARN = 0xFFFBBF24; C_TEXT = 0xFFF3F5FF; C_SUB = 0xFF9AA3BF; C_LINE = 0xFF2A3045;
        } else {
            C_BG = 0xFFF5F6FC; C_SURFACE = 0xFFFFFFFF; C_SURFACE2 = 0xFFEDF0FA;
            C_PRIMARY = 0xFF5B4BE0; C_ACCENT = 0xFF0284C7; C_OK = 0xFF059669;
            C_WARN = 0xFFB45309; C_TEXT = 0xFF14172B; C_SUB = 0xFF5A6484; C_LINE = 0xFFDDE2F0;
        }
    }

    // ------------------------------------------------------------------ chrome
    void buildChrome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF7C6CFF, 0xFF5B4BE0, 0xFF22D3EE});
        header.setBackground(hg);
        header.setPadding(dp(22), dp(34), dp(22), dp(22));
        header.addView(txt("LSP Nova", 27, 0xFFFFFFFF, true));
        TextView sl = txt(getString(R.string.hero_slogan), 13, 0xDDFFFFFF, false);
        sl.setPadding(0, dp(4), 0, 0);
        header.addView(sl);
        root.addView(header, new LinearLayout.LayoutParams(M, W));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(content, new ScrollView.LayoutParams(M, W));
        root.addView(sv, new LinearLayout.LayoutParams(M, 0, 1f));

        View divider = new View(this);
        divider.setBackgroundColor(C_LINE);
        root.addView(divider, new LinearLayout.LayoutParams(M, dp(1)));

        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(C_SURFACE);
        nav.setPadding(dp(8), dp(10), dp(8), dp(12));
        String[] labels = {getString(R.string.tab_home), getString(R.string.tab_guide),
                getString(R.string.tab_modules), getString(R.string.tab_settings)};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER_HORIZONTAL);
            tab.setPadding(dp(6), dp(6), dp(6), dp(2));
            tab.setLayoutParams(new LinearLayout.LayoutParams(0, W, 1f));
            View ind = new View(this);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(26), dp(3));
            ilp.setMargins(0, 0, 0, dp(9));
            ind.setLayoutParams(ilp);
            indicators[i] = ind;
            tab.addView(ind);
            TextView label = txt(labels[i], 12, C_SUB, false);
            label.setGravity(Gravity.CENTER);
            tabLabels[i] = label;
            tab.addView(label);
            tab.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { show(idx); }
            });
            tab.setClickable(true);
            tab.setFocusable(true);
            nav.addView(tab);
        }
        root.addView(nav, new LinearLayout.LayoutParams(M, W));
        setContentView(root);
    }

    void show(int i) {
        current = i;
        content.removeAllViews();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(18), dp(16), dp(30));
        if (i == 0) fillHome(page);
        else if (i == 1) fillGuide(page);
        else if (i == 2) fillModules(page);
        else fillSettings(page);
        content.addView(page, new LinearLayout.LayoutParams(M, W));
        updateTabs();
    }

    void updateTabs() {
        for (int i = 0; i < 4; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(2));
            g.setColor(i == current ? C_PRIMARY : C_LINE);
            indicators[i].setBackground(g);
            tabLabels[i].setTextColor(i == current ? C_PRIMARY : C_SUB);
            tabLabels[i].setTypeface(i == current ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
    }

    void rebuild() {
        applyPalette();
        buildChrome();
        show(current);
    }

    // ------------------------------------------------------------------ home
    void fillHome(LinearLayout p) {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF7C6CFF, 0xFF5B4BE0, 0xFF22D3EE});
        hg.setCornerRadius(dp(24));
        hero.setBackground(hg);
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        hero.addView(txt("环境自检", 12, 0xCCFFFFFF, false));
        TextView status = txt(detectRoot(), 17, 0xFFFFFFFF, true);
        status.setPadding(0, dp(8), 0, dp(4));
        hero.addView(status);
        TextView meta = txt("Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "  ·  只读检测，不申请 Root 权限", 12, 0xDDFFFFFF, false);
        hero.addView(meta);
        TextView go = heroButton("开始 4 步设置  →");
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { show(1); }
        });
        hero.addView(go);
        p.addView(hero, cardLp(dp(16)));

        String[] glyph = {"导", "块", "下", "诊"};
        String[] title = {"新手引导", "模块是什么", "下载框架包", "复制诊断"};
        String[] sub = {"4 步走完", "一句话讲清", "官方 Release", "发给朋友看"};
        for (int row = 0; row < 2; row++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setLayoutParams(new LinearLayout.LayoutParams(M, W));
            for (int col = 0; col < 2; col++) {
                final int k = row * 2 + col;
                line.addView(quickCard(glyph[k], title[k], sub[k], new View.OnClickListener() {
                    public void onClick(View v) { quick(k); }
                }));
            }
            p.addView(line);
        }

        LinearLayout explain = card("LSP 到底是什么？", null);
        explain.addView(body("可以把它想成「给手机里的 App 临时加小功能」的开关："
                + "框架负责把小插件挂到 App 上，模块就是那些小插件，"
                + "而管理器是你用来勾选哪个插件对哪个 App 生效的控制台。"
                + "改动只发生在内存里，不改动 APK 文件，重启即可还原。", 0, 0));
        p.addView(explain);

        LinearLayout note = card("使用前先看这一句", null);
        note.addView(body("本 App 是「新手友好的管理器界面」，负责把流程讲明白、把入口放整齐。"
                + "真正的框架本体（Zygisk 模块）需要你在 Root 管理器里单独刷入官方 Release 包，"
                + "两者配合才能启用模块。", 0, 0));
        p.addView(note);

        TextView foot = txt("基于 JingMatrix/Vector 最新源码设计 · GPL-3.0", 11, C_SUB, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(8), 0, 0);
        p.addView(foot);
    }

    void quick(int k) {
        if (k == 0) show(1);
        else if (k == 1) show(2);
        else if (k == 2) open(VECTOR);
        else { copy(diagnostic()); toast("诊断信息已复制"); }
    }

    // ------------------------------------------------------------------ guide
    void fillGuide(LinearLayout p) {
        int n = 0;
        for (int i = 0; i < 4; i++) if (done[i]) n++;

        LinearLayout prog = card("上手进度", null);
        TextView big = txt(n + " / 4", 30, C_PRIMARY, true);
        prog.addView(big);
        prog.addView(body(n == 4 ? "全部完成，去框架管理器里启用模块吧 🎉"
                : ("还差 " + (4 - n) + " 步。按顺序做，不跳步最省事。"), dp(2), 0));
        View barBg = new View(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(6)); bg.setColor(C_SURFACE2);
        barBg.setBackground(bg);
        barBg.setLayoutParams(new LinearLayout.LayoutParams(M, dp(8)));
        prog.addView(barBg);
        TextView reset = smallLink("重置进度");
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                for (int i = 0; i < 4; i++) done[i] = false;
                show(1);
                toast("进度已重置");
            }
        });
        prog.addView(reset);
        p.addView(prog);

        p.addView(stepCard(0, "准备 Root 环境",
                "手机需要已解锁 Bootloader，并装好 Magisk / KernelSU / APatch 其中一种；"
                        + "如果用 Magisk，记得在设置里打开 Zygisk。\n"
                        + "白话：这是给框架一个「能进系统」的入口，没它后面都做不了。",
                "去看官方安装说明", VECTOR));
        p.addView(stepCard(1, "刷入框架本体",
                "下载 Vector 的 -Release.zip（不要选 Debug），"
                        + "打开 Root 管理器 → 模块 → 从本地安装 → 选中这个 zip。\n"
                        + "白话：像装一个系统插件，装完先别急着开。",
                "下载官方 Release 包", VECTOR));
        p.addView(stepCard(2, "重启一次设备",
                "刷完必须重启。重启后通知栏会出现框架已加载的提示，点它就能打开框架自带的管理器。\n"
                        + "白话：让刚才装的插件真正跑起来。",
                "我重启好了，标记完成", null));
        p.addView(stepCard(3, "启用模块并选作用域",
                "在管理器里打开「模块」→ 勾选你要用的模块 → 进入模块选「作用域」，"
                        + "也就是让它只对哪些 App 生效。\n"
                        + "白话：插件装好了，现在告诉它该管谁。",
                "逛逛模块仓库", MODULES));

        LinearLayout tip = card("卡住了怎么办", null);
        tip.addView(body("· 找不到图标：下拉通知栏点框架提示，或在拨号盘输入 *#*#5776733#*#*\n"
                + "· 显示未激活：确认 Zygisk 已开、刷的是 Release 包、并且已经重启\n"
                + "· 模块不生效：检查模块是否勾选、作用域是否选中了目标 App", 0, 0));
        p.addView(tip);
    }

    LinearLayout stepCard(final int i, String title, String plain, final String btnLabel, final String url) {
        LinearLayout c = card(null, null);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        TextView num = txt(done[i] ? "✓" : String.valueOf(i + 1), 16,
                done[i] ? 0xFFFFFFFF : 0xFFFFFFFF, true);
        num.setGravity(Gravity.CENTER);
        GradientDrawable ng = new GradientDrawable();
        ng.setShape(GradientDrawable.OVAL);
        ng.setColor(done[i] ? C_OK : C_PRIMARY);
        num.setBackground(ng);
        num.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        head.addView(num);

        TextView t = txt(title, 16, C_TEXT, true);
        t.setPadding(dp(12), 0, 0, 0);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, W, 1f));
        head.addView(t);
        c.addView(head);

        c.addView(body(plain, dp(12), 0));

        if (btnLabel != null) {
            TextView b = button(btnLabel, C_PRIMARY, new View.OnClickListener() {
                public void onClick(View v) {
                    if (url != null) open(url);
                    else { done[i] = true; show(1); toast("第 " + (i + 1) + " 步已完成"); }
                }
            });
            c.addView(b);
        }
        TextView mark = smallLink(done[i] ? "✓ 已完成 · 点击取消" : "标记这一步为完成");
        mark.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { done[i] = !done[i]; show(1); }
        });
        c.addView(mark);
        return c;
    }

    // ------------------------------------------------------------------ modules
    void fillModules(LinearLayout p) {
        LinearLayout intro = card("模块 = 给 App 加功能的小插件", null);
        intro.addView(body("模块本身是一个普通 App，安装后要在框架管理器里勾选启用，"
                + "再指定「作用域」——也就是它允许影响哪些 App。"
                + "一个模块只对你勾过的 App 生效，不会全盘接管手机。", 0, 0));
        p.addView(intro);

        String[][] demo = {
                {"界面美化", "改状态栏、图标、圆角这些外观", "示例"},
                {"功能增强", "给某个 App 补上它原本没有的小开关", "示例"},
                {"去广告", "在特定 App 里屏蔽广告位", "示例"}
        };
        for (int i = 0; i < demo.length; i++) {
            LinearLayout c = card(null, null);
            LinearLayout h = new LinearLayout(this);
            h.setOrientation(LinearLayout.HORIZONTAL);
            h.setGravity(Gravity.CENTER_VERTICAL);
            TextView dot = txt(String.valueOf(i + 1), 14, 0xFFFFFFFF, true);
            dot.setGravity(Gravity.CENTER);
            GradientDrawable dg = new GradientDrawable();
            dg.setShape(GradientDrawable.OVAL);
            dg.setColor(i == 0 ? C_PRIMARY : (i == 1 ? C_ACCENT : C_OK));
            dot.setBackground(dg);
            dot.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
            h.addView(dot);
            LinearLayout txts = new LinearLayout(this);
            txts.setOrientation(LinearLayout.VERTICAL);
            txts.setPadding(dp(12), 0, 0, 0);
            txts.addView(txt(demo[i][0], 15, C_TEXT, true));
            txts.addView(txt(demo[i][1], 12, C_SUB, false));
            txts.setLayoutParams(new LinearLayout.LayoutParams(0, W, 1f));
            h.addView(txts);
            h.addView(pill(demo[i][2], C_SUB));
            c.addView(h);
            p.addView(c);
        }

        LinearLayout act = card("想装真的模块？", null);
        act.addView(body("下面是官方模块仓库，挑一个下载安装，然后回到框架自带的管理器里勾选启用、"
                + "设置作用域即可。本页的卡片只是帮你先看懂概念。", 0, 0));
        act.addView(button("浏览官方模块仓库  ↗", C_ACCENT, new View.OnClickListener() {
            public void onClick(View v) { open(MODULES); }
        }));
        p.addView(act);
    }

    // ------------------------------------------------------------------ settings
    void fillSettings(LinearLayout p) {
        LinearLayout theme = card("外观", null);
        theme.addView(body("当前：" + (dark ? "深色（推荐）" : "浅色") + "。点一下即可切换。", 0, 0));
        theme.addView(button(dark ? "切换到浅色界面" : "切换到深色界面", C_PRIMARY,
                new View.OnClickListener() {
                    public void onClick(View v) { dark = !dark; rebuild(); }
                }));
        p.addView(theme);

        LinearLayout links = card("链接与更新", null);
        links.addView(button("检查更新 / 打开本仓库 Releases", C_PRIMARY, new View.OnClickListener() {
            public void onClick(View v) { open(REPO + "/releases"); }
        }));
        links.addView(button("复制 APK 下载链接", C_ACCENT, new View.OnClickListener() {
            public void onClick(View v) { copy(APK_URL); toast("下载链接已复制"); }
        }));
        links.addView(button("打开上游 Vector 源码", C_SURFACE2, new View.OnClickListener() {
            public void onClick(View v) { open(UPSTREAM); }
        }));
        p.addView(links);

        LinearLayout about = card("关于", null);
        about.addView(body("LSP Nova Manager 1.0.0\n"
                + "设计基准：JingMatrix/Vector @ 7afa2b83a37c（2026-11-30）\n"
                + "上游模块：manager-ui（StatusHeader / ModuleRow / PanelHeader / TopLevelDestination / InstallStep）\n"
                + "协议：GPL-3.0（与上游一致）\n"
                + "包名：com.lspnova.manager · minSdk 26 · targetSdk 35", 0, 0));
        p.addView(about);

        LinearLayout legal = card("安全说明", null);
        legal.addView(body("· 本 App 只读检查环境，不申请 Root、不执行 su、不修改系统文件\n"
                + "· 框架与模块请只从官方 Release 下载，别用来历不明的包\n"
                + "· 解锁 Bootloader 与 Root 有风险，操作前请备份数据\n"
                + "· 本项目是独立的界面层，不是框架本体，也不隶属于上游项目", 0, 0));
        p.addView(legal);
    }

    // ------------------------------------------------------------------ helpers
    String detectRoot() {
        String[] pkgs = {"com.topjohnwu.magisk", "me.weishu.kernelsu", "me.bmax.apatch"};
        String[] names = {"Magisk", "KernelSU", "APatch"};
        for (int i = 0; i < pkgs.length; i++) {
            try {
                getPackageManager().getPackageInfo(pkgs[i], 0);
                return "已检测到 " + names[i];
            } catch (Exception ignored) { }
        }
        if (new File("/system/bin/su").exists() || new File("/system/xbin/su").exists()) {
            return "已检测到 su（Root 环境）";
        }
        return "未检测到 Root 管理器";
    }

    String diagnostic() {
        return "LSP Nova 诊断\n"
                + "Android " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT + "\n"
                + "设备 " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Root 检测：" + detectRoot() + "\n"
                + "引导进度：" + countDone() + "/4\n"
                + "管理器版本：1.0.0\n"
                + "上游：JingMatrix/Vector @ 7afa2b83a37c\n"
                + "本仓库：" + REPO;
    }

    int countDone() {
        int n = 0;
        for (int i = 0; i < 4; i++) if (done[i]) n++;
        return n;
    }

    void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            copy(url);
            toast("打不开浏览器，链接已复制");
        }
    }

    void copy(String s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("LSP Nova", s));
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    TextView txt(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return t;
    }

    TextView body(String s, int topPad, int unused) {
        TextView t = txt(s, 13, C_SUB, false);
        t.setPadding(0, topPad, 0, 0);
        t.setLineSpacing(dp(4), 1f);
        return t;
    }

    LinearLayout.LayoutParams cardLp(int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, 0, 0, bottom);
        return lp;
    }

    LinearLayout card(String title, String bodyText) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(C_SURFACE);
        g.setCornerRadius(dp(20));
        g.setStroke(dp(1), C_LINE);
        c.setBackground(g);
        c.setPadding(dp(18), dp(18), dp(18), dp(18));
        c.setLayoutParams(cardLp(dp(14)));
        if (title != null) c.addView(txt(title, 16, C_TEXT, true));
        if (bodyText != null) c.addView(body(bodyText, dp(8), 0));
        return c;
    }

    TextView button(String label, int color, View.OnClickListener l) {
        TextView t = txt(label, 14, 0xFFFFFFFF, true);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{color, shade(color)});
        g.setCornerRadius(dp(14));
        t.setBackground(g);
        t.setPadding(dp(16), dp(13), dp(16), dp(13));
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(l);
        t.setClickable(true);
        t.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, dp(12), 0, 0);
        t.setLayoutParams(lp);
        return t;
    }

    TextView heroButton(String label) {
        TextView t = txt(label, 14, 0xFF4F46E5, true);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFFFFFFFF);
        g.setCornerRadius(dp(14));
        t.setBackground(g);
        t.setPadding(dp(16), dp(13), dp(16), dp(13));
        t.setGravity(Gravity.CENTER);
        t.setClickable(true);
        t.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, dp(16), 0, 0);
        t.setLayoutParams(lp);
        return t;
    }

    LinearLayout quickCard(String glyph, String title, String sub, View.OnClickListener l) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(C_SURFACE);
        g.setCornerRadius(dp(20));
        g.setStroke(dp(1), C_LINE);
        c.setBackground(g);
        c.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(124), 1f);
        lp.setMargins(0, 0, dp(10), dp(12));
        c.setLayoutParams(lp);

        TextView badge = txt(glyph, 16, 0xFFFFFFFF, true);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{C_PRIMARY, C_ACCENT});
        bg.setCornerRadius(dp(12));
        badge.setBackground(bg);
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        c.addView(badge);

        TextView t = txt(title, 14, C_TEXT, true);
        t.setPadding(0, dp(10), 0, 0);
        c.addView(t);
        c.addView(txt(sub, 11, C_SUB, false));
        c.setOnClickListener(l);
        c.setClickable(true);
        c.setFocusable(true);
        return c;
    }

    TextView pill(String s, int color) {
        TextView t = txt(s, 11, color, true);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(38, Color.red(color), Color.green(color), Color.blue(color)));
        g.setCornerRadius(dp(10));
        t.setBackground(g);
        t.setPadding(dp(10), dp(4), dp(10), dp(4));
        return t;
    }

    TextView smallLink(String s) {
        TextView t = txt(s, 12, C_ACCENT, true);
        t.setPadding(0, dp(12), 0, 0);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    int shade(int c) {
        return Color.argb(Color.alpha(c),
                (int) (Color.red(c) * 0.78f),
                (int) (Color.green(c) * 0.78f),
                (int) (Color.blue(c) * 0.78f));
    }
}
