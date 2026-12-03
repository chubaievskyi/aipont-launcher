package ua.aipont.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 9, 15);
    private final int panel = Color.rgb(24, 28, 40);
    private final int accent = Color.rgb(105, 155, 255);
    private LinearLayout root;
    private final List<ResolveInfo> apps = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildHome();
    }

    private void buildHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(42), dp(24), dp(42), dp(24));
        root.setBackgroundColor(bg);
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brand = text("AIPONT", 25, Color.WHITE, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        TextView date = text(new SimpleDateFormat("EEE, d MMM  •  HH:mm", Locale.getDefault()).format(new Date()), 17, 0xffb9c1d2, false);
        header.addView(date);
        root.addView(header);
        addSpace(root, 26);

        TextView welcome = text("Усе твоє — на одному екрані", 29, Color.WHITE, true);
        root.addView(welcome);
        addSpace(root, 20);

        TextView dockTitle = text("ШВИДКИЙ ДОСТУП", 12, 0xff8993a8, true);
        root.addView(dockTitle);
        addSpace(root, 10);

        List<ResolveInfo> launchables = loadApps();
        List<ResolveInfo> dock = chooseDock(launchables);
        HorizontalScrollView dockScroll = new HorizontalScrollView(this);
        dockScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout dockRow = new LinearLayout(this);
        dockRow.setOrientation(LinearLayout.HORIZONTAL);
        for (ResolveInfo info : dock) dockRow.addView(appButton(info, true));
        dockScroll.addView(dockRow);
        root.addView(dockScroll, new LinearLayout.LayoutParams(-1, dp(94)));

        addSpace(root, 24);
        TextView allTitle = text("ЗАСТОСУНКИ", 12, 0xff8993a8, true);
        root.addView(allTitle);
        addSpace(root, 10);

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        for (ResolveInfo info : launchables) grid.addView(appButton(info, false));
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = text("OK — відкрити     •     HOME — головний екран", 12, 0xff68748b, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    private List<ResolveInfo> loadApps() {
        Intent leanback = new Intent(Intent.ACTION_MAIN);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> result = getPackageManager().queryIntentActivities(leanback, 0);
        Intent launcher = new Intent(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo item : getPackageManager().queryIntentActivities(launcher, 0)) {
            boolean found = false;
            for (ResolveInfo old : result) if (old.activityInfo.packageName.equals(item.activityInfo.packageName)) found = true;
            if (!found) result.add(item);
        }
        result.removeIf(item -> item.activityInfo.packageName.equals(getPackageName()));
        Collections.sort(result, Comparator.comparing(a -> String.valueOf(a.loadLabel(getPackageManager())).toLowerCase(Locale.ROOT)));
        return result;
    }

    private List<ResolveInfo> chooseDock(List<ResolveInfo> all) {
        String[] preferred = {
            "com.google.android.youtube.tv",
            "com.kyivstar.tv.androidtv",
            "com.mxtech.videoplayer.ad",
            "com.netflix.ninja",
            "com.alphainventor.filemanager",
            "com.tcl.browser"
        };
        List<ResolveInfo> out = new ArrayList<>();
        for (String pkg : preferred) for (ResolveInfo app : all) {
            if (app.activityInfo.packageName.equals(pkg) && out.size() < 6) out.add(app);
        }
        for (ResolveInfo app : all) if (out.size() < 6 && !out.contains(app)) out.add(app);
        return out;
    }

    private View appButton(ResolveInfo info, boolean compact) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setFocusable(true);
        item.setFocusableInTouchMode(true);
        item.setPadding(dp(10), dp(8), dp(10), dp(8));
        GradientDrawable normal = rounded(panel, 18);
        item.setBackground(normal);

        TextView icon = new TextView(this);
        icon.setGravity(Gravity.CENTER);
        icon.setText("●");
        icon.setTextSize(compact ? 24 : 30);
        icon.setTextColor(accent);
        try {
            icon.setCompoundDrawables(null, info.loadIcon(getPackageManager()), null, null);
            icon.setText("");
        } catch (Exception ignored) {}
        item.addView(icon, new LinearLayout.LayoutParams(dp(compact ? 48 : 58), dp(compact ? 42 : 52)));

        TextView label = text(String.valueOf(info.loadLabel(getPackageManager())), compact ? 12 : 13, Color.WHITE, true);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        item.addView(label);

        item.setOnFocusChangeListener((v, focused) -> {
            v.setBackground(rounded(focused ? 0xff34496d : panel, 18));
            v.setScaleX(focused ? 1.07f : 1f);
            v.setScaleY(focused ? 1.07f : 1f);
        });
        item.setOnClickListener(v -> launch(info));
        item.setOnKeyListener((v, keyCode, event) -> false);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(compact ? dp(112) : dp(160), compact ? dp(86) : dp(112));
        lp.setMargins(0, 0, dp(12), dp(12));
        item.setLayoutParams(lp);
        return item;
    }

    private void launch(ResolveInfo info) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setClassName(info.activityInfo.packageName, info.activityInfo.name);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(intent); }
        catch (Exception e) {
            new AlertDialog.Builder(this).setMessage("Не вдалося відкрити застосунок.").setPositiveButton("OK", null).show();
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(float value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
