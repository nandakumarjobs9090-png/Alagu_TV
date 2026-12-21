package com.local.tamiltv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Environment;
import android.util.Rational;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    // Alagu TV (AL TV) Netflix Cinema Palette
    private static final int BG_TOP = Color.parseColor("#141414");
    private static final int SURFACE_CARD = Color.parseColor("#181818");
    private static final int SURFACE_CARD_FOCUS = Color.parseColor("#262626");
    private static final int SURFACE_RAIL = Color.parseColor("#000000");
    private static final int SURFACE_MUTED = Color.parseColor("#222222");
    private static final int BORDER_SUBTLE = Color.parseColor("#33FFFFFF");
    private static final int TEXT_PRIMARY = Color.parseColor("#FFFFFF");
    private static final int TEXT_MUTED = Color.parseColor("#B3B3B3");
    private static final int LOGO_STAGE = Color.parseColor("#181818");

    private enum Profile {
        GRANDPARENTS("grandparents", "Grandparents", "G", "#E50914", "#99060D", 18, 3, true),
        KIDS("kids", "Kids", "K", "#46D369", "#15803D", 17, 3, true),
        ADULTS("adults", "Adults", "A", "#E50914", "#99060D", 16, 4, false);

        final String id;
        final String label;
        final String initial;
        final String accentHex;
        final String accentDarkHex;
        final int defaultTextSp;
        final int defaultCols;
        final boolean defaultLock;

        Profile(String id, String label, String initial, String accentHex, String accentDarkHex,
                int defaultTextSp, int defaultCols, boolean defaultLock) {
            this.id = id;
            this.label = label;
            this.initial = initial;
            this.accentHex = accentHex;
            this.accentDarkHex = accentDarkHex;
            this.defaultTextSp = defaultTextSp;
            this.defaultCols = defaultCols;
            this.defaultLock = defaultLock;
        }
    }

    private static class Channel {
        final String name;
        final String logo;
        final String category;
        final String quality;
        final String url;
        final boolean geoOrPartial;

        Channel(String name, String logo, String category, String quality, String url, boolean geoOrPartial) {
            this.name = name;
            this.logo = logo;
            this.category = category;
            this.quality = quality;
            this.url = url;
            this.geoOrPartial = geoOrPartial;
        }
    }

    private static class SourceOption {
        final String label;
        final String shortLabel;
        final String key;
        final String url;
        SourceOption(String label, String shortLabel, String key, String url) {
            this.label = label;
            this.shortLabel = shortLabel;
            this.key = key;
            this.url = url;
        }
    }

    private static final SourceOption[] SOURCES = {
            new SourceOption("Language: Tamil", "Tamil", "lang_tam", "https://iptv-org.github.io/iptv/languages/tam.m3u"),
            new SourceOption("Country: India (All)", "India", "country_in", "https://iptv-org.github.io/iptv/countries/in.m3u"),
            new SourceOption("Language: Malayalam", "Malayalam", "lang_mal", "https://iptv-org.github.io/iptv/languages/mal.m3u"),
            new SourceOption("Language: Telugu", "Telugu", "lang_tel", "https://iptv-org.github.io/iptv/languages/tel.m3u"),
            new SourceOption("Language: Kannada", "Kannada", "lang_kan", "https://iptv-org.github.io/iptv/languages/kan.m3u"),
            new SourceOption("Language: Hindi", "Hindi", "lang_hin", "https://iptv-org.github.io/iptv/languages/hin.m3u"),
            new SourceOption("Language: English", "English", "lang_eng", "https://iptv-org.github.io/iptv/languages/eng.m3u"),
            new SourceOption("Country: Malaysia", "Malaysia", "country_my", "https://iptv-org.github.io/iptv/countries/my.m3u"),
            new SourceOption("Country: Singapore", "Singapore", "country_sg", "https://iptv-org.github.io/iptv/countries/sg.m3u"),
            new SourceOption("Country: Sri Lanka", "Sri Lanka", "country_lk", "https://iptv-org.github.io/iptv/countries/lk.m3u"),
            new SourceOption("Country: United Kingdom", "UK", "country_uk", "https://iptv-org.github.io/iptv/countries/uk.m3u"),
            new SourceOption("Country: United States", "USA", "country_us", "https://iptv-org.github.io/iptv/countries/us.m3u")
    };

    private static final String PREFS_NAME = "naiptv_prefs_v3";
    private static final String KEY_STARTUP_PROFILE = "startup_profile";
    private static final String KEY_HIDE_GEO = "hide_geo";
    private static final String KEY_AUTO_LOC_DONE = "auto_loc_done";
    private static final String KEY_SKIP_INTRO = "skip_intro";
    private static final String KEY_AUTO_HIDE_DEAD = "auto_hide_dead";
    private static final String KEY_DEAD_URLS = "dead_urls";
    private static final String KEY_CUSTOM_M3U = "custom_m3u_url";
    private static final String KEY_KIDS_BEDTIME = "kids_bedtime";
    private static final String LOCK_PIN = "0000";
    private static final String UPDATE_JSON_URL =
            "https://raw.githubusercontent.com/nandakumarjobs9090-png/Alagu_TV/main/version.json";

    private final LruCache<String, Bitmap> memCache = new LruCache<>(8 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat clockFmt = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private final Typeface fontMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private SharedPreferences prefs;
    private Profile activeProfile = Profile.GRANDPARENTS;
    private boolean isPhoneDevice = false;

    private final List<Channel> allChannels = new ArrayList<>();
    private final List<Channel> shownChannels = new ArrayList<>();
    private final List<String> recentUrls = new ArrayList<>();
    private final List<Button> tabButtons = new ArrayList<>();
    private String[] activeCategories = {};

    private Set<String> favorites = new HashSet<>();
    private Set<String> hiddenUrls = new HashSet<>();
    private Set<String> deadUrls = new HashSet<>();

    // Root & Screens
    private FrameLayout rootStack;
    private ImageView bgImage;
    private LinearLayout profileScreen;
    private LinearLayout mainContainer;
    private LinearLayout settingsScreen;
    private LinearLayout settingsList;
    private TextView settingsProfileBadge;
    private FrameLayout modalOverlay;

    // Navigation & Content
    private LinearLayout tvRail;
    private LinearLayout phoneTopBar;
    private LinearLayout phoneBottomBar;
    private LinearLayout focusStrip;
    private TextView focusNumView;
    private TextView focusNameView;
    private TextView focusMetaView;
    private TextView clockView;
    private LinearLayout tabRow;
    private LinearLayout heroCard;
    private TextView heroTitleView;
    private TextView heroSubView;
    private Button heroWatchBtn;
    private LinearLayout shimmerRow;
    private RecyclerView recyclerView;
    private RecyclerView homeRailsView;
    private ChannelAdapter channelAdapter;
    private HomeRailsAdapter homeRailsAdapter;
    private final List<String> railTitles = new ArrayList<>();
    private final List<List<Channel>> railLists = new ArrayList<>();

    // Buttons we update dynamically
    private Button phoneProfileBtn;
    private Button phoneSourceBtn;
    private Button phoneSearchBtn;
    private Button railProfileBtn;
    private Button railSourceBtn;
    private Button railRefreshBtn;

    // Player
    private FrameLayout playerOverlay;
    private PlayerView playerView;
    private ProgressBar playerSpinner;
    private TextView playerOsd;
    private LinearLayout touchControls;
    private Button aspectBtn;
    private Button pauseBtn;
    private Button muteBtn;
    private Button bgAudioBtn;
    private Button unlockPill;
    private ListView miniGuideList;
    private ArrayAdapter<Channel> miniGuideAdapter;
    private ExoPlayer exoPlayer;
    private boolean isPlayingScreen = false;
    private boolean isMiniTv = false;
    private boolean isTouchLocked = false;
    private boolean isMuted = false;
    private boolean bgAudioEnabled = false;
    private int aspectMode = 0; // 0=Fit, 1=Fill, 2=Stretch
    private float pinchScale = 1.0f;
    private ScaleGestureDetector scaleDetector;
    private String liveResolution = "";
    private boolean retriedStream = false;
    private int playingIdx = 0;

    // State
    private int sourceIdx = 0;
    private int cardTextSp = 18;
    private int gridCols = 3;
    private boolean hideGeo = true;
    private boolean autoHideDead = true;
    private int kidsBedtimeMode = 0;
    private String customM3uUrl = "";
    private boolean lockMode = true;
    private int sleepMinutes = 0;
    private String activeCategory = "All";
    private String searchQuery = "";
    private int selectedPos = 0;

    private final StringBuilder numBuffer = new StringBuilder();
    private final Runnable numJumpTask = this::commitNumberJump;
    private final Runnable hideOsdTask = () -> {
        if (playerOsd != null) playerOsd.setVisibility(View.GONE);
    };
    private final Runnable sleepExpiredTask = this::onSleepLimitReached;
    private final Runnable clockTask = new Runnable() {
        @Override
        public void run() {
            if (clockView != null) clockView.setText(clockFmt.format(new Date()));
            mainHandler.postDelayed(this, 30000);
        }
    };

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        isPhoneDevice = getPackageManager().hasSystemFeature("android.hardware.touchscreen")
                && !getPackageManager().hasSystemFeature("android.software.leanback")
                && getResources().getConfiguration().smallestScreenWidthDp < 600;

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        hideGeo = prefs.getBoolean(KEY_HIDE_GEO, true);
        autoHideDead = prefs.getBoolean(KEY_AUTO_HIDE_DEAD, true);
        deadUrls = new HashSet<>(prefs.getStringSet(KEY_DEAD_URLS, new HashSet<>()));
        customM3uUrl = prefs.getString(KEY_CUSTOM_M3U, "");
        kidsBedtimeMode = prefs.getInt(KEY_KIDS_BEDTIME, 0);

        rootStack = new FrameLayout(this);
        rootStack.setBackgroundColor(BG_TOP);

        bgImage = new ImageView(this);
        bgImage.setImageResource(isPhoneDevice ? R.drawable.bg_mobile : R.drawable.bg_tv);
        bgImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        rootStack.addView(bgImage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View scrim = new View(this);
        scrim.setBackgroundColor(Color.parseColor("#6608080C"));
        rootStack.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        buildMainShell();
        buildPlayerOverlay();
        buildProfilePickerScreen();
        buildSettingsScreen();

        modalOverlay = new FrameLayout(this);
        modalOverlay.setBackgroundColor(Color.parseColor("#CC05050A"));
        modalOverlay.setVisibility(View.GONE);
        modalOverlay.setClickable(true);

        rootStack.addView(mainContainer);
        rootStack.addView(playerOverlay);
        rootStack.addView(profileScreen);
        rootStack.addView(settingsScreen);
        rootStack.addView(modalOverlay);
        setContentView(rootStack);

        mainHandler.post(clockTask);

        String startup = prefs.getString(KEY_STARTUP_PROFILE, "ask");
        if ("ask".equals(startup)) {
            showProfilePicker();
        } else {
            enterProfile(parseProfile(startup));
        }
        if (!prefs.getBoolean(KEY_SKIP_INTRO, false)) {
            playIntroSplash();
        }
        checkForUpdates(false);
    }

    private void playIntroSplash() {
        FrameLayout splash = new FrameLayout(this);
        splash.setBackgroundColor(Color.parseColor("#08080C"));
        splash.setClickable(true);

        View glow = new View(this);
        GradientDrawable glowBg = new GradientDrawable();
        glowBg.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glowBg.setGradientRadius(dp(180));
        glowBg.setColors(new int[]{Color.parseColor("#88E9B949"), Color.parseColor("#00E9B949")});
        glow.setBackground(glowBg);
        glow.setAlpha(0f);
        FrameLayout.LayoutParams gLp = new FrameLayout.LayoutParams(dp(360), dp(360));
        gLp.gravity = Gravity.CENTER;
        splash.addView(glow, gLp);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.setPadding(dp(24), 0, dp(24), 0);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.app_icon);
        icon.setAlpha(0f);
        icon.setScaleX(0.55f);
        icon.setScaleY(0.55f);
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(110), dp(110));
        iLp.setMargins(0, 0, 0, dp(20));
        center.addView(icon, iLp);

        TextView word = new TextView(this);
        word.setText("Alagu TV");
        word.setTextColor(Color.parseColor("#E9B949"));
        word.setTextSize(34);
        word.setTypeface(Typeface.DEFAULT_BOLD);
        word.setSingleLine(true);
        word.setGravity(Gravity.CENTER);
        word.setAlpha(0f);
        word.setTranslationY(dp(18));
        center.addView(word, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tag = new TextView(this);
        tag.setText("STREAM  •  WITHOUT  LIMITS");
        tag.setTextColor(TEXT_MUTED);
        tag.setTextSize(isPhoneDevice ? 11 : 13);
        tag.setLetterSpacing(0.18f);
        tag.setSingleLine(true);
        tag.setGravity(Gravity.CENTER);
        tag.setAlpha(0f);
        tag.setTranslationY(dp(14));
        tag.setPadding(0, dp(8), 0, 0);
        center.addView(tag, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.CENTER;
        splash.addView(center, cLp);
        rootStack.addView(splash);

        DecelerateInterpolator ease = new DecelerateInterpolator(2f);
        AnimatorSet inSet = new AnimatorSet();
        inSet.playTogether(
                ObjectAnimator.ofFloat(glow, "alpha", 0f, 0.85f, 0.45f).setDuration(1200),
                ObjectAnimator.ofFloat(glow, "scaleX", 0.6f, 1.15f, 1f).setDuration(1200),
                ObjectAnimator.ofFloat(glow, "scaleY", 0.6f, 1.15f, 1f).setDuration(1200),
                ObjectAnimator.ofFloat(icon, "alpha", 0f, 1f).setDuration(700),
                ObjectAnimator.ofFloat(icon, "scaleX", 0.55f, 1.06f, 1f).setDuration(900),
                ObjectAnimator.ofFloat(icon, "scaleY", 0.55f, 1.06f, 1f).setDuration(900)
        );
        inSet.setInterpolator(ease);
        inSet.start();

        word.animate().alpha(1f).translationY(0f).setStartDelay(350).setDuration(650).setInterpolator(ease).start();
        tag.animate().alpha(1f).translationY(0f).setStartDelay(550).setDuration(650).setInterpolator(ease).start();

        mainHandler.postDelayed(() -> {
            splash.animate()
                    .alpha(0f)
                    .scaleX(1.08f)
                    .scaleY(1.08f)
                    .setDuration(420)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            rootStack.removeView(splash);
                        }
                    }).start();
        }, 1850);
    }

    private Profile parseProfile(String id) {
        for (Profile p : Profile.values()) if (p.id.equals(id)) return p;
        return Profile.GRANDPARENTS;
    }

    private void buildProfilePickerScreen() {
        profileScreen = new LinearLayout(this);
        profileScreen.setOrientation(LinearLayout.VERTICAL);
        profileScreen.setGravity(Gravity.CENTER);
        profileScreen.setClipChildren(false);
        profileScreen.setClipToPadding(false);
        int hPad = isPhoneDevice ? dp(24) : dp(56);
        profileScreen.setPadding(hPad, dp(42), hPad, dp(32));

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        brandRow.setGravity(Gravity.CENTER);
        brandRow.setPadding(0, 0, 0, dp(22));

        ImageView brandIcon = new ImageView(this);
        brandIcon.setImageResource(R.drawable.app_icon);
        LinearLayout.LayoutParams biLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        biLp.setMargins(0, 0, dp(10), 0);
        brandRow.addView(brandIcon, biLp);

        TextView brand = new TextView(this);
        brand.setText("Alagu TV");
        brand.setTextColor(Color.parseColor("#E9B949"));
        brand.setTextSize(22);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brandRow.addView(brand);
        profileScreen.addView(brandRow);

        TextView heading = new TextView(this);
        heading.setText("Who's watching?");
        heading.setTextColor(TEXT_PRIMARY);
        heading.setTextSize(isPhoneDevice ? 26 : 30);
        heading.setTypeface(fontMedium);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, 0, 0, dp(28));
        profileScreen.addView(heading);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(isPhoneDevice ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        row.setPadding(dp(16), dp(16), dp(16), dp(16));

        String[] subs = {"Tamil  •  Favorites", "Cartoons  •  Safe", "All Channels"};

        Profile[] profiles = Profile.values();
        for (int i = 0; i < profiles.length; i++) {
            Profile p = profiles[i];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(isPhoneDevice ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            card.setGravity(isPhoneDevice ? (Gravity.CENTER_VERTICAL | Gravity.START) : Gravity.CENTER);
            card.setPadding(dp(22), dp(isPhoneDevice ? 16 : 28), dp(22), dp(isPhoneDevice ? 16 : 28));
            card.setFocusable(true);
            card.setClickable(true);

            LinearLayout.LayoutParams lp = isPhoneDevice
                    ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new LinearLayout.LayoutParams(dp(220), dp(220));
            if (isPhoneDevice) lp.setMargins(0, dp(8), 0, dp(8));
            else lp.setMargins(dp(16), 0, dp(16), 0);
            card.setLayoutParams(lp);

            TextView avatar = new TextView(this);
            avatar.setText(p.initial);
            avatar.setTextColor(Color.parseColor("#08080C"));
            avatar.setTextSize(isPhoneDevice ? 22 : 28);
            avatar.setTypeface(Typeface.DEFAULT_BOLD);
            avatar.setGravity(Gravity.CENTER);
            GradientDrawable avBg = new GradientDrawable();
            avBg.setColor(Color.parseColor(p.accentHex));
            avBg.setCornerRadius(dp(4));
            avatar.setBackground(avBg);
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(
                    dp(isPhoneDevice ? 50 : 68), dp(isPhoneDevice ? 50 : 68));
            if (isPhoneDevice) avLp.setMargins(0, 0, dp(16), 0);
            else avLp.setMargins(0, 0, 0, dp(18));
            card.addView(avatar, avLp);

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setGravity(isPhoneDevice ? Gravity.START : Gravity.CENTER_HORIZONTAL);

            TextView nameTv = new TextView(this);
            nameTv.setText(p.label);
            nameTv.setTextColor(TEXT_PRIMARY);
            nameTv.setTextSize(isPhoneDevice ? 19 : 21);
            nameTv.setTypeface(Typeface.DEFAULT_BOLD);
            nameTv.setGravity(isPhoneDevice ? Gravity.START : Gravity.CENTER);
            nameTv.setPadding(0, 0, 0, dp(4));
            textCol.addView(nameTv);

            TextView descTv = new TextView(this);
            descTv.setText(subs[i]);
            descTv.setTextColor(TEXT_MUTED);
            descTv.setTextSize(13);
            descTv.setGravity(isPhoneDevice ? Gravity.START : Gravity.CENTER);
            textCol.addView(descTv);

            card.addView(textCol);
            styleProfileCard(card, p.accentHex, false);
            card.setOnFocusChangeListener((v, hasFocus) -> styleProfileCard(card, p.accentHex, hasFocus));
            card.setOnClickListener(v -> enterProfile(p));
            row.addView(card);
        }

        profileScreen.addView(row);
    }

    private void styleProfileCard(LinearLayout card, String accentHex, boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(18));
        bg.setColor(focused ? SURFACE_CARD_FOCUS : SURFACE_CARD);
        bg.setStroke(dp(focused ? 3 : 1), focused ? Color.parseColor(accentHex) : BORDER_SUBTLE);
        card.setBackground(bg);
        float s = focused ? 1.05f : 1.0f;
        card.animate().scaleX(s).scaleY(s).setDuration(150).start();
    }

    private void buildMainShell() {
        mainContainer = new LinearLayout(this);
        mainContainer.setOrientation(isPhoneDevice ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);

        // 1. TV Left Navigation Rail (for TV / Tablet)
        tvRail = new LinearLayout(this);
        tvRail.setOrientation(LinearLayout.VERTICAL);
        tvRail.setBackgroundColor(SURFACE_RAIL);
        tvRail.setPadding(dp(14), dp(22), dp(14), dp(22));
        tvRail.setLayoutParams(new LinearLayout.LayoutParams(dp(190), ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout railBrand = new LinearLayout(this);
        railBrand.setOrientation(LinearLayout.HORIZONTAL);
        railBrand.setGravity(Gravity.CENTER_VERTICAL);
        railBrand.setPadding(dp(6), 0, 0, dp(22));
        ImageView rLogo = new ImageView(this);
        rLogo.setImageResource(R.drawable.app_icon);
        railBrand.addView(rLogo, new LinearLayout.LayoutParams(dp(34), dp(34)));
        TextView rTitle = new TextView(this);
        rTitle.setText("  AL TV");
        rTitle.setTextColor(Color.parseColor("#E9B949"));
        rTitle.setTextSize(18);
        rTitle.setTypeface(Typeface.DEFAULT_BOLD);
        railBrand.addView(rTitle);
        tvRail.addView(railBrand);

        tvRail.addView(makeRailButton("Home", v -> {
            searchQuery = "";
            selectCategory("Home", null);
        }));
        tvRail.addView(makeRailButton("Favorites", v -> selectCategory("Favorites", null)));
        tvRail.addView(makeRailButton("Recent", v -> selectCategory("Recent", null)));
        tvRail.addView(makeRailButton("Search", v -> showSearchOverlay()));
        railSourceBtn = makeRailButton("Tamil");
        railSourceBtn.setOnClickListener(v -> runWithPinCheck(this::showSourceOverlay, lockMode));
        tvRail.addView(railSourceBtn);
        railRefreshBtn = makeRailButton("Refresh");
        railRefreshBtn.setOnClickListener(v -> runWithPinCheck(this::refreshCurrentSource, lockMode));
        tvRail.addView(railRefreshBtn);
        railProfileBtn = makeRailButton("Profile");
        railProfileBtn.setOnClickListener(v -> {
            if (activeProfile == Profile.KIDS) runWithPinCheck(this::showProfilePicker, true);
            else showProfilePicker();
        });
        tvRail.addView(railProfileBtn);
        tvRail.addView(makeRailButton("Settings", v -> runWithPinCheck(this::showSettingsOverlay, lockMode || activeProfile == Profile.KIDS)));

        View spacer = new View(this);
        tvRail.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1f));
        clockView = new TextView(this);
        clockView.setTextColor(TEXT_MUTED);
        clockView.setTextSize(15);
        clockView.setTypeface(fontMedium);
        clockView.setPadding(dp(8), 0, 0, 0);
        tvRail.addView(clockView);

        // 2. Phone Top App Bar (clean, zero overflow)
        phoneTopBar = new LinearLayout(this);
        phoneTopBar.setOrientation(LinearLayout.HORIZONTAL);
        phoneTopBar.setGravity(Gravity.CENTER_VERTICAL);
        phoneTopBar.setPadding(dp(14), dp(38), dp(14), dp(8));

        ImageView pLogo = new ImageView(this);
        pLogo.setImageResource(R.drawable.app_icon);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        plLp.setMargins(0, 0, dp(8), 0);
        phoneTopBar.addView(pLogo, plLp);

        phoneProfileBtn = makePillButton("Grandparents", 12);
        phoneProfileBtn.setOnClickListener(v -> {
            if (activeProfile == Profile.KIDS) runWithPinCheck(this::showProfilePicker, true);
            else showProfilePicker();
        });
        phoneTopBar.addView(phoneProfileBtn);

        View pSpacer = new View(this);
        phoneTopBar.addView(pSpacer, new LinearLayout.LayoutParams(0, 1, 1f));

        phoneSourceBtn = makePillButton("Tamil", 12);
        phoneSourceBtn.setOnClickListener(v -> runWithPinCheck(this::showSourceOverlay, lockMode));
        phoneTopBar.addView(phoneSourceBtn);

        phoneSearchBtn = makePillButton("Search", 12);
        phoneSearchBtn.setOnClickListener(v -> showSearchOverlay());
        phoneTopBar.addView(phoneSearchBtn);

        // 3. Content Column
        LinearLayout contentCol = new LinearLayout(this);
        contentCol.setOrientation(LinearLayout.VERTICAL);
        contentCol.setPadding(dp(isPhoneDevice ? 12 : 24), dp(isPhoneDevice ? 4 : 20), dp(isPhoneDevice ? 12 : 24), dp(8));

        // TV Hero Focus Strip (only on TV)
        focusStrip = new LinearLayout(this);
        focusStrip.setOrientation(LinearLayout.HORIZONTAL);
        focusStrip.setGravity(Gravity.CENTER_VERTICAL);
        focusStrip.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable stripBg = new GradientDrawable();
        stripBg.setColor(SURFACE_CARD);
        stripBg.setCornerRadius(dp(12));
        stripBg.setStroke(1, BORDER_SUBTLE);
        focusStrip.setBackground(stripBg);
        LinearLayout.LayoutParams fsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fsLp.setMargins(0, 0, 0, dp(12));
        focusStrip.setLayoutParams(fsLp);

        focusNumView = new TextView(this);
        focusNumView.setTextColor(Color.parseColor("#08080C"));
        focusNumView.setTextSize(14);
        focusNumView.setTypeface(Typeface.DEFAULT_BOLD);
        focusNumView.setPadding(dp(10), dp(3), dp(10), dp(3));
        focusStrip.addView(focusNumView);

        focusNameView = new TextView(this);
        focusNameView.setTextColor(TEXT_PRIMARY);
        focusNameView.setTextSize(19);
        focusNameView.setTypeface(Typeface.DEFAULT_BOLD);
        focusNameView.setSingleLine(true);
        focusNameView.setEllipsize(TextUtils.TruncateAt.END);
        focusNameView.setPadding(dp(12), 0, dp(12), 0);
        focusStrip.addView(focusNameView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        focusMetaView = new TextView(this);
        focusMetaView.setTextColor(TEXT_MUTED);
        focusMetaView.setTextSize(13);
        focusMetaView.setTypeface(fontMedium);
        focusStrip.addView(focusMetaView);
        if (!isPhoneDevice) contentCol.addView(focusStrip);

        // Category Pills
        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setFocusable(false);
        tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(0, 0, 0, dp(10));
        tabScroll.addView(tabRow);
        contentCol.addView(tabScroll);

        // Featured Live Hero Banner (Hotstar / JioTV style, shown on Home)
        heroCard = new LinearLayout(this);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        heroCard.setPadding(dp(isPhoneDevice ? 18 : 26), dp(isPhoneDevice ? 16 : 22), dp(isPhoneDevice ? 18 : 26), dp(isPhoneDevice ? 16 : 22));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#2A080A"), Color.parseColor("#181818"), Color.parseColor("#141414")});
        heroBg.setCornerRadius(dp(4));
        heroBg.setStroke(1, Color.parseColor("#26FFFFFF"));
        heroCard.setBackground(heroBg);
        LinearLayout.LayoutParams hcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hcLp.setMargins(0, 0, 0, dp(14));
        heroCard.setLayoutParams(hcLp);

        TextView heroEyebrow = new TextView(this);
        heroEyebrow.setText("●  LIVE NOW");
        heroEyebrow.setTypeface(Typeface.DEFAULT_BOLD);
        heroEyebrow.setTextColor(Color.parseColor("#E50914"));
        heroEyebrow.setTextSize(11);
        heroEyebrow.setLetterSpacing(0.14f);
        heroCard.addView(heroEyebrow);

        heroTitleView = new TextView(this);
        heroTitleView.setText("Alagu TV Live");
        heroTitleView.setTextColor(TEXT_PRIMARY);
        heroTitleView.setTextSize(isPhoneDevice ? 22 : 28);
        heroTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        heroTitleView.setSingleLine(true);
        heroTitleView.setEllipsize(TextUtils.TruncateAt.END);
        heroTitleView.setPadding(0, dp(4), 0, dp(2));
        heroCard.addView(heroTitleView);

        heroSubView = new TextView(this);
        heroSubView.setText("Select a channel below or tap Watch Live");
        heroSubView.setTextColor(TEXT_MUTED);
        heroSubView.setTextSize(isPhoneDevice ? 13 : 14);
        heroSubView.setPadding(0, 0, 0, dp(14));
        heroCard.addView(heroSubView);

        LinearLayout heroBtns = new LinearLayout(this);
        heroBtns.setOrientation(LinearLayout.HORIZONTAL);
        heroBtns.setGravity(Gravity.CENTER_VERTICAL);

        heroWatchBtn = new Button(this);
        heroWatchBtn.setText("▶  Watch Live");
        heroWatchBtn.setAllCaps(false);
        heroWatchBtn.setTextSize(13);
        heroWatchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        heroWatchBtn.setTextColor(Color.parseColor("#000000"));
        heroWatchBtn.setPadding(dp(20), dp(8), dp(20), dp(8));
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(Color.parseColor("#FFFFFF"));
        sbBg.setCornerRadius(dp(4));
        heroWatchBtn.setBackground(sbBg);
        heroWatchBtn.setOnClickListener(v -> {
            Channel feat = getFeaturedChannel();
            if (feat != null) {
                int idx = shownChannels.indexOf(feat);
                if (idx >= 0) playChannelAt(idx);
                else if (!shownChannels.isEmpty()) playChannelAt(0);
            }
        });
        LinearLayout.LayoutParams hwLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        hwLp.setMargins(0, 0, dp(10), 0);
        heroBtns.addView(heroWatchBtn, hwLp);

        Button shuffleBtn = makePillButton("Channel Guide", 13);
        shuffleBtn.setOnClickListener(v -> {
            Channel feat = getFeaturedChannel();
            if (feat != null) showChannelOverlay(feat);
        });
        heroBtns.addView(shuffleBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        heroCard.addView(heroBtns);
        contentCol.addView(heroCard);

        // Shimmer Skeleton Row (visible while fetching playlists)
        shimmerRow = new LinearLayout(this);
        shimmerRow.setOrientation(LinearLayout.HORIZONTAL);
        shimmerRow.setVisibility(View.GONE);
        shimmerRow.setPadding(0, dp(6), 0, dp(12));
        for (int i = 0; i < 4; i++) {
            View sk = new View(this);
            GradientDrawable skBg = new GradientDrawable();
            skBg.setColor(Color.parseColor("#181828"));
            skBg.setCornerRadius(dp(14));
            sk.setBackground(skBg);
            LinearLayout.LayoutParams skLp = new LinearLayout.LayoutParams(dp(130), dp(130));
            skLp.setMargins(0, 0, dp(12), 0);
            shimmerRow.addView(sk, skLp);
            ObjectAnimator anim = ObjectAnimator.ofFloat(sk, "alpha", 0.35f, 0.9f, 0.35f);
            anim.setDuration(1100);
            anim.setStartDelay(i * 150L);
            anim.setRepeatCount(ObjectAnimator.INFINITE);
            anim.start();
        }
        contentCol.addView(shimmerRow);

        // Horizontal Category Rails (Home View)
        homeRailsView = new RecyclerView(this);
        homeRailsView.setLayoutManager(new LinearLayoutManager(this));
        homeRailsAdapter = new HomeRailsAdapter();
        homeRailsView.setAdapter(homeRailsAdapter);
        contentCol.addView(homeRailsView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Uniform RecyclerView Grid (Category / Search View)
        recyclerView = new RecyclerView(this);
        recyclerView.setLayoutManager(new GridLayoutManager(this, isPhoneDevice ? 2 : 3));
        recyclerView.setClipToPadding(false);
        recyclerView.setPadding(0, dp(4), 0, dp(12));
        channelAdapter = new ChannelAdapter();
        recyclerView.setAdapter(channelAdapter);
        recyclerView.setVisibility(View.GONE);
        contentCol.addView(recyclerView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 4. Phone Frosted Bottom Navigation Bar
        phoneBottomBar = new LinearLayout(this);
        phoneBottomBar.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable pbBg = new GradientDrawable();
        pbBg.setColor(Color.parseColor("#E608080C"));
        pbBg.setStroke(1, Color.parseColor("#26FFFFFF"));
        phoneBottomBar.setBackground(pbBg);
        phoneBottomBar.setPadding(dp(8), dp(8), dp(8), dp(18));
        phoneBottomBar.addView(makeBottomTab("Home", v -> {
            searchQuery = "";
            selectCategory("Home", null);
        }));
        phoneBottomBar.addView(makeBottomTab("Favorites", v -> selectCategory("Favorites", null)));
        phoneBottomBar.addView(makeBottomTab("Recent", v -> selectCategory("Recent", null)));
        phoneBottomBar.addView(makeBottomTab("Refresh", v -> runWithPinCheck(this::refreshCurrentSource, lockMode)));
        phoneBottomBar.addView(makeBottomTab("Settings", v -> runWithPinCheck(this::showSettingsOverlay, lockMode || activeProfile == Profile.KIDS)));

        if (isPhoneDevice) {
            mainContainer.addView(phoneTopBar);
            mainContainer.addView(contentCol, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            mainContainer.addView(phoneBottomBar);
        } else {
            mainContainer.addView(tvRail);
            mainContainer.addView(contentCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    private Button makeRailButton(String text, View.OnClickListener click) {
        Button b = makeRailButton(text);
        b.setOnClickListener(click);
        return b;
    }

    private Button makeRailButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(fontMedium);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4));
        b.setLayoutParams(lp);
        b.setOnFocusChangeListener((v, f) -> styleButton(b, f, false));
        styleButton(b, false, false);
        return b;
    }

    private Button makePillButton(String text, int textSp) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(textSp);
        b.setTypeface(fontMedium);
        b.setPadding(dp(12), dp(6), dp(12), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        lp.setMargins(dp(4), 0, dp(4), 0);
        b.setLayoutParams(lp);
        b.setOnFocusChangeListener((v, f) -> styleButton(b, f, false));
        styleButton(b, false, false);
        return b;
    }

    private Button makeBottomTab(String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12);
        b.setTypeface(fontMedium);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setTextColor(TEXT_MUTED);
        b.setPadding(0, dp(6), 0, dp(6));
        b.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        b.setOnClickListener(click);
        return b;
    }

    private void styleButton(Button b, boolean focused, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        if (focused) {
            bg.setColor(Color.parseColor(activeProfile.accentHex));
            bg.setStroke(dp(2), Color.WHITE);
            b.setTextColor(Color.parseColor("#08080C"));
        } else if (active) {
            bg.setColor(Color.parseColor(activeProfile.accentHex));
            b.setTextColor(Color.parseColor("#08080C"));
        } else {
            bg.setColor(SURFACE_MUTED);
            bg.setStroke(1, BORDER_SUBTLE);
            b.setTextColor(TEXT_PRIMARY);
        }
        b.setBackground(bg);
    }

    private class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.VH> {
        class VH extends RecyclerView.ViewHolder {
            final LinearLayout card;
            final FrameLayout logoBox;
            final TextView fallbackView;
            final ImageView logoView;
            final TextView badgeView;
            final TextView favView;
            final TextView qualityView;
            final TextView nameView;

            VH(LinearLayout card) {
                super(card);
                this.card = card;
                this.logoBox = (FrameLayout) card.getChildAt(0);
                this.logoView = (ImageView) logoBox.getChildAt(0);
                this.fallbackView = (TextView) logoBox.getChildAt(1);
                LinearLayout badgePill = (LinearLayout) logoBox.getChildAt(2);
                this.badgeView = (TextView) badgePill.getChildAt(1);
                this.favView = (TextView) logoBox.getChildAt(3);
                this.qualityView = (TextView) logoBox.getChildAt(4);
                this.nameView = (TextView) card.getChildAt(1);
            }
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(10), dp(10), dp(10), dp(10));
            card.setFocusable(true);
            card.setClickable(true);
            RecyclerView.LayoutParams clp = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(dp(6), dp(6), dp(6), dp(6));
            card.setLayoutParams(clp);

            FrameLayout logoBox = new FrameLayout(MainActivity.this);
            GradientDrawable lbg = new GradientDrawable();
            lbg.setColor(LOGO_STAGE);
            lbg.setCornerRadius(dp(10));
            logoBox.setBackground(lbg);

            ImageView logoView = new ImageView(MainActivity.this);
            logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logoView.setPadding(dp(10), dp(8), dp(10), dp(8));
            GradientDrawable logoStageBg = new GradientDrawable();
            logoStageBg.setColor(Color.parseColor("#EBFFFFFF"));
            logoStageBg.setCornerRadius(dp(10));
            logoView.setBackground(logoStageBg);
            logoView.setVisibility(View.GONE);
            FrameLayout.LayoutParams lvLp = new FrameLayout.LayoutParams(
                    dp(isPhoneDevice ? 104 : 122), dp(isPhoneDevice ? 54 : 62));
            lvLp.gravity = Gravity.CENTER;
            logoBox.addView(logoView, lvLp);

            TextView fallbackView = new TextView(MainActivity.this);
            fallbackView.setTextColor(Color.parseColor("#F1F5F9"));
            fallbackView.setTextSize(26);
            fallbackView.setTypeface(Typeface.DEFAULT_BOLD);
            fallbackView.setGravity(Gravity.CENTER);
            logoBox.addView(fallbackView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Pulsing LIVE dot + number pill
            LinearLayout badgePill = new LinearLayout(MainActivity.this);
            badgePill.setOrientation(LinearLayout.HORIZONTAL);
            badgePill.setGravity(Gravity.CENTER_VERTICAL);
            badgePill.setPadding(dp(7), dp(3), dp(7), dp(3));
            GradientDrawable bb = new GradientDrawable();
            bb.setColor(Color.parseColor("#B3000000"));
            bb.setCornerRadius(dp(10));
            badgePill.setBackground(bb);

            View liveDot = new View(MainActivity.this);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(Color.parseColor("#FF4D4D"));
            liveDot.setBackground(dotBg);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(6), dp(6));
            dlp.setMargins(0, 0, dp(5), 0);
            badgePill.addView(liveDot, dlp);

            TextView badgeView = new TextView(MainActivity.this);
            badgeView.setTextColor(TEXT_PRIMARY);
            badgeView.setTextSize(10);
            badgeView.setTypeface(Typeface.DEFAULT_BOLD);
            badgePill.addView(badgeView);

            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.gravity = Gravity.TOP | Gravity.START;
            bp.setMargins(dp(7), dp(7), 0, 0);
            logoBox.addView(badgePill, bp);

            TextView favView = new TextView(MainActivity.this);
            favView.setText("FAV");
            favView.setTextColor(Color.parseColor("#08080C"));
            favView.setTextSize(10);
            favView.setTypeface(Typeface.DEFAULT_BOLD);
            favView.setPadding(dp(6), dp(2), dp(6), dp(2));
            FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fp.gravity = Gravity.TOP | Gravity.END;
            fp.setMargins(0, dp(6), dp(6), 0);
            logoBox.addView(favView, fp);

            TextView qView = new TextView(MainActivity.this);
            qView.setTextColor(Color.WHITE);
            qView.setTextSize(10);
            qView.setTypeface(Typeface.DEFAULT_BOLD);
            qView.setPadding(dp(6), dp(2), dp(6), dp(2));
            GradientDrawable qb = new GradientDrawable();
            qb.setColor(Color.parseColor("#990F172A"));
            qb.setCornerRadius(dp(6));
            qView.setBackground(qb);
            FrameLayout.LayoutParams qp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            qp.gravity = Gravity.BOTTOM | Gravity.END;
            qp.setMargins(0, 0, dp(6), dp(6));
            logoBox.addView(qView, qp);

            // Fixed 16:9-ish logo stage height for uniform grid alignment
            card.addView(logoBox, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(isPhoneDevice ? 112 : 122)));

            // Fixed 2-line TextView so all cards have identical height!
            TextView nameView = new TextView(MainActivity.this);
            nameView.setTypeface(fontMedium);
            nameView.setGravity(Gravity.CENTER);
            nameView.setLines(2);
            nameView.setMaxLines(2);
            nameView.setEllipsize(TextUtils.TruncateAt.END);
            nameView.setPadding(dp(2), dp(8), dp(2), 0);
            card.addView(nameView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            return new VH(card);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            Channel ch = shownChannels.get(pos);
            h.badgeView.setText(String.format(Locale.US, "%02d  LIVE", pos + 1));
            h.nameView.setTextSize(cardTextSp);
            h.nameView.setText(ch.name);
            h.fallbackView.setText(makeInitials(ch.name));
            if (ch.quality.isEmpty()) {
                h.qualityView.setVisibility(View.GONE);
            } else {
                h.qualityView.setVisibility(View.VISIBLE);
                h.qualityView.setText(ch.quality);
            }

            float hue = Math.abs(ch.name.hashCode() % 360);
            int topHue = Color.HSVToColor(new float[]{hue, 0.55f, 0.32f});
            int botHue = Color.parseColor("#0B0B14");
            GradientDrawable artBg = new GradientDrawable(
                    GradientDrawable.Orientation.TR_BL, new int[]{topHue, botHue});
            artBg.setCornerRadius(dp(4));
            artBg.setStroke(1, Color.parseColor("#1AFFFFFF"));
            h.logoBox.setBackground(artBg);

            boolean isFav = favorites.contains(ch.url);
            h.favView.setVisibility(isFav ? View.VISIBLE : View.GONE);
            if (isFav) {
                GradientDrawable fb = new GradientDrawable();
                fb.setColor(Color.parseColor(activeProfile.accentHex));
                fb.setCornerRadius(dp(6));
                h.favView.setBackground(fb);
            }

            loadLogo(ch.logo, h.logoView, h.fallbackView);
            styleCard(h.card, h.nameView, h.card.isFocused());

            h.card.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    selectedPos = h.getBindingAdapterPosition();
                    updateFocusStrip(selectedPos);
                }
                styleCard(h.card, h.nameView, hasFocus);
            });
            h.card.setOnClickListener(v -> {
                int p = h.getBindingAdapterPosition();
                if (p >= 0 && p < shownChannels.size()) showChannelOverlay(shownChannels.get(p));
            });
            h.card.setOnLongClickListener(v -> {
                int p = h.getBindingAdapterPosition();
                if (p >= 0 && p < shownChannels.size()) showChannelOverlay(shownChannels.get(p));
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return shownChannels.size();
        }
    }

    private class HomeRailsAdapter extends RecyclerView.Adapter<HomeRailsAdapter.RailVH> {
        class RailVH extends RecyclerView.ViewHolder {
            final TextView title;
            final RecyclerView rowRv;
            RailVH(LinearLayout container, TextView title, RecyclerView rowRv) {
                super(container);
                this.title = title;
                this.rowRv = rowRv;
            }
        }

        @Override
        public RailVH onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout box = new LinearLayout(MainActivity.this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(0, dp(4), 0, dp(14));
            box.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView tv = new TextView(MainActivity.this);
            tv.setTextColor(TEXT_PRIMARY);
            tv.setTextSize(18);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setPadding(dp(4), 0, 0, dp(8));
            box.addView(tv);

            RecyclerView rv = new RecyclerView(MainActivity.this);
            rv.setLayoutManager(new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));
            rv.setNestedScrollingEnabled(false);
            box.addView(rv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new RailVH(box, tv, rv);
        }

        @Override
        public void onBindViewHolder(RailVH h, int pos) {
            h.title.setText(railTitles.get(pos));
            List<Channel> items = railLists.get(pos);
            h.rowRv.setAdapter(new RecyclerView.Adapter<ChannelAdapter.VH>() {
                @Override
                public ChannelAdapter.VH onCreateViewHolder(ViewGroup p, int vt) {
                    ChannelAdapter.VH vh = channelAdapter.onCreateViewHolder(p, vt);
                    RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(dp(isPhoneDevice ? 148 : 184), ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(0, dp(4), dp(12), dp(4));
                    vh.card.setLayoutParams(lp);
                    return vh;
                }

                @Override
                public void onBindViewHolder(ChannelAdapter.VH chVh, int i) {
                    Channel ch = items.get(i);
                    boolean isTop10 = railTitles.get(pos).startsWith("Top 10");
                    chVh.badgeView.setText(isTop10
                            ? String.format(Locale.US, "#%d  LIVE", i + 1)
                            : String.format(Locale.US, "%02d  LIVE", i + 1));
                    chVh.nameView.setTextSize(cardTextSp);
                    chVh.nameView.setText(ch.name);
                    chVh.fallbackView.setText(makeInitials(ch.name));
                    if (ch.quality.isEmpty()) {
                        chVh.qualityView.setVisibility(View.GONE);
                    } else {
                        chVh.qualityView.setVisibility(View.VISIBLE);
                        chVh.qualityView.setText(ch.quality);
                    }
                    float hue = Math.abs(ch.name.hashCode() % 360);
                    GradientDrawable artBg = new GradientDrawable(
                            GradientDrawable.Orientation.TR_BL,
                            new int[]{Color.HSVToColor(new float[]{hue, 0.55f, 0.32f}), Color.parseColor("#0B0B14")});
                    artBg.setCornerRadius(dp(4));
                    artBg.setStroke(1, Color.parseColor("#1AFFFFFF"));
                    chVh.logoBox.setBackground(artBg);
                    boolean isFav = favorites.contains(ch.url);
                    chVh.favView.setVisibility(isFav ? View.VISIBLE : View.GONE);
                    loadLogo(ch.logo, chVh.logoView, chVh.fallbackView);
                    styleCard(chVh.card, chVh.nameView, chVh.card.isFocused());
                    chVh.card.setOnFocusChangeListener((v, f) -> styleCard(chVh.card, chVh.nameView, f));
                    chVh.card.setOnClickListener(v -> showChannelOverlay(ch));
                    chVh.card.setOnLongClickListener(v -> {
                        showChannelOverlay(ch);
                        return true;
                    });
                }

                @Override
                public int getItemCount() {
                    return items.size();
                }
            });
        }

        @Override
        public int getItemCount() {
            return railTitles.size();
        }
    }

    private void buildHomeRails() {
        railTitles.clear();
        railLists.clear();
        List<Channel> top10 = new ArrayList<>();
        for (String u : recentUrls) {
            for (Channel ch : allChannels) {
                if (u.equals(ch.url)) {
                    top10.add(ch);
                    break;
                }
            }
            if (top10.size() >= 10) break;
        }
        boolean hasRecent = !top10.isEmpty();
        if (!hasRecent) {
            for (int i = 0; i < Math.min(10, allChannels.size()); i++) {
                top10.add(allChannels.get(i));
            }
        }
        if (!top10.isEmpty()) {
            railTitles.add(hasRecent ? "Top 10 Recently Watched" : "Top 10 Live Channels");
            railLists.add(top10);
        }

        for (String cat : activeCategories) {
            if ("Home".equals(cat) || "Recent".equals(cat)) continue;
            List<Channel> list = new ArrayList<>();
            for (Channel ch : allChannels) {
                if (("Favorites".equals(cat) && favorites.contains(ch.url)) || cat.equals(ch.category)) {
                    list.add(ch);
                }
            }
            if (!list.isEmpty()) {
                railTitles.add(cat + " (" + list.size() + ")");
                railLists.add(list);
            }
        }
        homeRailsAdapter.notifyDataSetChanged();
    }

    private void styleCard(LinearLayout card, TextView nameView, boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(4));
        bg.setColor(focused ? SURFACE_CARD_FOCUS : SURFACE_CARD);
        bg.setStroke(dp(focused ? 3 : 1), focused ? Color.WHITE : BORDER_SUBTLE);
        card.setBackground(bg);
        nameView.setTextColor(focused ? Color.parseColor(activeProfile.accentHex) : TEXT_PRIMARY);
        float s = focused ? 1.04f : 1.0f;
        card.animate().scaleX(s).scaleY(s).setDuration(130).start();
    }

    private void showProfilePicker() {
        stopPlayback(false);
        profileScreen.setVisibility(View.VISIBLE);
        mainContainer.setVisibility(View.GONE);
        playerOverlay.setVisibility(View.GONE);
        modalOverlay.setVisibility(View.GONE);
        LinearLayout row = (LinearLayout) profileScreen.getChildAt(2);
        row.getChildAt(activeProfile.ordinal()).requestFocus();
    }

    private void enterProfile(Profile p) {
        activeProfile = p;
        profileScreen.setVisibility(View.GONE);
        mainContainer.setVisibility(View.VISIBLE);
        playerOverlay.setVisibility(View.GONE);

        favorites = new HashSet<>(prefs.getStringSet("favs_" + p.id, new HashSet<>()));
        hiddenUrls = new HashSet<>(prefs.getStringSet("hidden_" + p.id, new HashSet<>()));
        recentUrls.clear();
        String recStr = prefs.getString("recent_" + p.id, "");
        if (!recStr.isEmpty()) recentUrls.addAll(Arrays.asList(recStr.split("\\|")));

        cardTextSp = prefs.getInt("text_" + p.id, p.defaultTextSp);
        gridCols = isPhoneDevice ? 2 : prefs.getInt("cols_" + p.id, p.defaultCols);
        lockMode = prefs.getBoolean("lock_" + p.id, p.defaultLock);
        sleepMinutes = prefs.getInt("sleep_" + p.id, p == Profile.KIDS ? 60 : 0);
        sourceIdx = Math.max(0, Math.min(SOURCES.length - 1, prefs.getInt("src_" + p.id, 0)));

        phoneProfileBtn.setText(p.label);
        railProfileBtn.setText(p.label);
        phoneSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
        railSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
        phoneSourceBtn.setVisibility(p == Profile.KIDS ? View.GONE : View.VISIBLE);
        railSourceBtn.setVisibility(p == Profile.KIDS ? View.GONE : View.VISIBLE);

        recyclerView.setLayoutManager(new GridLayoutManager(this, gridCols));
        searchQuery = "";

        if (p == Profile.GRANDPARENTS) {
            activeCategories = new String[]{"Home", "Favorites", "Entertainment", "News", "Religious", "Music", "Movies", "Family & Science", "Other", "Recent"};
        } else if (p == Profile.KIDS) {
            activeCategories = new String[]{"Home", "Favorites", "Kids", "Family & Science", "Music", "Recent"};
        } else {
            activeCategories = new String[]{"Home", "Favorites", "Entertainment", "Movies", "Sports", "News", "Music", "Kids", "Family & Science", "Religious", "Other", "Recent"};
        }
        rebuildCategoryTabs();

        if (p == Profile.GRANDPARENTS && !prefs.getBoolean(KEY_AUTO_LOC_DONE, false)) {
            prefs.edit().putBoolean(KEY_AUTO_LOC_DONE, true).apply();
            detectLocationAndLoad(false);
        } else {
            loadProfileChannels();
        }
    }

    private void rebuildCategoryTabs() {
        tabRow.removeAllViews();
        tabButtons.clear();
        for (String cat : activeCategories) {
            Button btn = new Button(this);
            btn.setAllCaps(false);
            btn.setTextSize(isPhoneDevice ? 13 : 15);
            btn.setTypeface(fontMedium);
            btn.setPadding(dp(16), dp(6), dp(16), dp(6));
            btn.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            lp.setMargins(0, 0, dp(8), 0);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                searchQuery = "";
                selectCategory(cat, null);
            });
            btn.setOnFocusChangeListener((v, f) -> styleTabs(v, f));
            tabButtons.add(btn);
            tabRow.addView(btn);
        }
    }

    private void updateFocusStrip(int pos) {
        if (pos >= 0 && pos < shownChannels.size()) {
            Channel ch = shownChannels.get(pos);
            focusNumView.setVisibility(View.VISIBLE);
            focusNumView.setText(String.format(Locale.US, "%02d", pos + 1));
            GradientDrawable nb = new GradientDrawable();
            nb.setColor(Color.parseColor(activeProfile.accentHex));
            nb.setCornerRadius(dp(6));
            focusNumView.setBackground(nb);
            focusNameView.setText(ch.name);
            focusMetaView.setText((ch.quality.isEmpty() ? "LIVE" : ch.quality) + "  •  " + ch.category.toUpperCase(Locale.ROOT));
        } else {
            focusNumView.setVisibility(View.GONE);
            focusNameView.setText("Favorites".equals(activeCategory)
                    ? "Hold OK on a channel to add to Favorites" : "No channels found");
            focusMetaView.setText("");
        }
    }

    private void buildPlayerOverlay() {
        playerOverlay = new FrameLayout(this);
        playerOverlay.setBackgroundColor(Color.BLACK);
        playerOverlay.setVisibility(View.GONE);

        playerView = new PlayerView(this);
        playerView.setUseController(false);
        playerView.setKeepScreenOn(true);
        setupPlayerTouchGestures();
        playerOverlay.addView(playerView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        playerSpinner = new ProgressBar(this);
        playerSpinner.setVisibility(View.GONE);
        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(dp(48), dp(48));
        spLp.gravity = Gravity.CENTER;
        playerOverlay.addView(playerSpinner, spLp);

        playerOsd = new TextView(this);
        playerOsd.setTextColor(TEXT_PRIMARY);
        playerOsd.setTextSize(isPhoneDevice ? 16 : 20);
        playerOsd.setTypeface(Typeface.DEFAULT_BOLD);
        playerOsd.setPadding(dp(18), dp(10), dp(18), dp(10));
        GradientDrawable osdBg = new GradientDrawable();
        osdBg.setColor(Color.parseColor("#D908080C"));
        osdBg.setCornerRadius(dp(12));
        osdBg.setStroke(1, Color.WHITE);
        playerOsd.setBackground(osdBg);
        FrameLayout.LayoutParams osdLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        osdLp.gravity = Gravity.TOP | Gravity.START;
        osdLp.setMargins(dp(24), dp(24), dp(24), 0);
        playerOverlay.addView(playerOsd, osdLp);

        touchControls = new LinearLayout(this);
        touchControls.setOrientation(LinearLayout.VERTICAL);
        touchControls.setGravity(Gravity.CENTER);
        touchControls.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable tcBg = new GradientDrawable();
        tcBg.setColor(Color.parseColor("#E608080C"));
        tcBg.setCornerRadius(dp(20));
        tcBg.setStroke(1, Color.parseColor("#26FFFFFF"));
        touchControls.setBackground(tcBg);

        LinearLayout tcRow1 = new LinearLayout(this);
        tcRow1.setOrientation(LinearLayout.HORIZONTAL);
        tcRow1.setGravity(Gravity.CENTER);
        Button tcPrev = makePillButton("Prev", 12);
        tcPrev.setOnClickListener(v -> {
            if (!shownChannels.isEmpty()) playChannelAt((playingIdx - 1 + shownChannels.size()) % shownChannels.size());
        });
        pauseBtn = makePillButton("Pause", 12);
        pauseBtn.setOnClickListener(v -> togglePlayPause());
        muteBtn = makePillButton("Mute", 12);
        muteBtn.setOnClickListener(v -> toggleMute());
        Button tcNext = makePillButton("Next", 12);
        tcNext.setOnClickListener(v -> {
            if (!shownChannels.isEmpty()) playChannelAt((playingIdx + 1) % shownChannels.size());
        });
        Button tcBack = makePillButton("Exit", 12);
        tcBack.setOnClickListener(v -> stopPlayback(true));
        tcRow1.addView(tcPrev);
        tcRow1.addView(pauseBtn);
        tcRow1.addView(muteBtn);
        tcRow1.addView(tcNext);
        tcRow1.addView(tcBack);

        LinearLayout tcRow2 = new LinearLayout(this);
        tcRow2.setOrientation(LinearLayout.HORIZONTAL);
        tcRow2.setGravity(Gravity.CENTER);
        tcRow2.setPadding(0, dp(6), 0, 0);
        Button tcGuide = makePillButton("Channels", 12);
        tcGuide.setOnClickListener(v -> {
            miniGuideAdapter.notifyDataSetChanged();
            miniGuideList.setVisibility(miniGuideList.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        });
        aspectBtn = makePillButton("Fit", 12);
        aspectBtn.setOnClickListener(v -> toggleAspectRatio());
        Button tcTracks = makePillButton("Audio", 12);
        tcTracks.setOnClickListener(v -> showTracksOverlay());
        Button tcPip = makePillButton("PiP", 12);
        tcPip.setOnClickListener(v -> enterPipNow());
        bgAudioBtn = makePillButton("Bg: OFF", 12);
        bgAudioBtn.setOnClickListener(v -> {
            bgAudioEnabled = !bgAudioEnabled;
            bgAudioBtn.setText(bgAudioEnabled ? "Bg: ON" : "Bg: OFF");
            Toast.makeText(this, "Background Audio " + (bgAudioEnabled ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
        });
        Button tcLock = makePillButton("Lock", 12);
        tcLock.setOnClickListener(v -> setTouchLock(true));
        tcRow2.addView(tcGuide);
        tcRow2.addView(aspectBtn);
        tcRow2.addView(tcTracks);
        tcRow2.addView(tcPip);
        tcRow2.addView(bgAudioBtn);
        tcRow2.addView(tcLock);

        touchControls.addView(tcRow1);
        touchControls.addView(tcRow2);

        FrameLayout.LayoutParams tcLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        tcLp.setMargins(dp(12), 0, dp(12), dp(18));
        touchControls.setVisibility(isPhoneDevice ? View.VISIBLE : View.GONE);
        playerOverlay.addView(touchControls, tcLp);

        unlockPill = makePillButton("Unlock Screen", 13);
        unlockPill.setVisibility(View.GONE);
        unlockPill.setOnClickListener(v -> setTouchLock(false));
        FrameLayout.LayoutParams ulp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        ulp.gravity = Gravity.TOP | Gravity.END;
        ulp.setMargins(0, dp(24), dp(24), 0);
        playerOverlay.addView(unlockPill, ulp);

        miniGuideList = new ListView(this);
        miniGuideList.setBackgroundColor(Color.parseColor("#EB08080C"));
        miniGuideList.setDividerHeight(1);
        miniGuideList.setPadding(dp(12), dp(18), dp(12), dp(18));
        miniGuideList.setVisibility(View.GONE);
        miniGuideAdapter = new ArrayAdapter<Channel>(this, android.R.layout.simple_list_item_1, shownChannels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                Channel ch = getItem(position);
                tv.setText(String.format(Locale.US, "%02d  %s", position + 1, (ch != null ? ch.name : "")));
                tv.setTextColor(position == playingIdx ? Color.parseColor(activeProfile.accentHex) : TEXT_PRIMARY);
                tv.setTextSize(17);
                tv.setTypeface(fontMedium);
                tv.setPadding(dp(14), dp(12), dp(14), dp(12));
                return tv;
            }
        };
        miniGuideList.setAdapter(miniGuideAdapter);
        miniGuideList.setOnItemClickListener((parent, view, pos, id) -> {
            miniGuideList.setVisibility(View.GONE);
            playChannelAt(pos);
        });
        FrameLayout.LayoutParams mgLp = new FrameLayout.LayoutParams(
                dp(320), ViewGroup.LayoutParams.MATCH_PARENT);
        mgLp.gravity = Gravity.START;
        playerOverlay.addView(miniGuideList, mgLp);
    }

    private void toggleAspectRatio() {
        aspectMode = (aspectMode + 1) % 3;
        pinchScale = 1.0f;
        playerView.setScaleX(1f);
        playerView.setScaleY(1f);
        if (aspectMode == 0) {
            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
            aspectBtn.setText("Fit");
        } else if (aspectMode == 1) {
            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);
            aspectBtn.setText("Fill");
        } else {
            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
            aspectBtn.setText("Stretch");
        }
        showPlayerOsd("Aspect: " + aspectBtn.getText());
    }

    private void togglePlayPause() {
        if (exoPlayer == null) return;
        if (exoPlayer.isPlaying()) {
            exoPlayer.pause();
            if (pauseBtn != null) pauseBtn.setText("Play");
            showPlayerOsd("Paused");
        } else {
            exoPlayer.play();
            if (pauseBtn != null) pauseBtn.setText("Pause");
            showPlayerOsd("Playing");
        }
    }

    private void toggleMute() {
        if (exoPlayer == null) return;
        isMuted = !isMuted;
        exoPlayer.setVolume(isMuted ? 0f : 1f);
        if (muteBtn != null) muteBtn.setText(isMuted ? "Unmute" : "Mute");
        showPlayerOsd(isMuted ? "Muted" : "Audio On");
    }

    private void setTouchLock(boolean lock) {
        isTouchLocked = lock;
        if (touchControls != null) touchControls.setVisibility(lock ? View.GONE : View.VISIBLE);
        if (unlockPill != null) unlockPill.setVisibility(lock ? View.VISIBLE : View.GONE);
        showPlayerOsd(lock ? "Screen Locked" : "Screen Unlocked");
    }

    private void ensurePlayer() {
        if (exoPlayer == null) {
            exoPlayer = new ExoPlayer.Builder(this).build();
            playerView.setPlayer(exoPlayer);
            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int state) {
                    playerSpinner.setVisibility(state == Player.STATE_BUFFERING ? View.VISIBLE : View.GONE);
                    if (state == Player.STATE_READY) retriedStream = false;
                }

                @Override
                public void onVideoSizeChanged(VideoSize videoSize) {
                    if (videoSize.height > 0 && isPlayingScreen && playingIdx < shownChannels.size()) {
                        liveResolution = videoSize.height + "p";
                        showPlayerOsd(String.format(Locale.US, "%02d  %s  •  %s",
                                playingIdx + 1, shownChannels.get(playingIdx).name, liveResolution));
                    }
                }

                @Override
                public void onMediaMetadataChanged(MediaMetadata mediaMetadata) {
                    if (mediaMetadata.title != null && isPlayingScreen && playingIdx < shownChannels.size()) {
                        showPlayerOsd(shownChannels.get(playingIdx).name + "  •  " + mediaMetadata.title);
                    }
                }

                @Override
                public void onPlayerError(PlaybackException error) {
                    playerSpinner.setVisibility(View.GONE);
                    if (!retriedStream && isPlayingScreen && playingIdx < shownChannels.size()) {
                        retriedStream = true;
                        exoPlayer.prepare();
                        exoPlayer.play();
                    } else {
                        if (autoHideDead && playingIdx < shownChannels.size()) {
                            String badUrl = shownChannels.get(playingIdx).url;
                            deadUrls.add(badUrl);
                            prefs.edit().putStringSet(KEY_DEAD_URLS, new HashSet<>(deadUrls)).apply();
                            Toast.makeText(MainActivity.this,
                                    "Stream offline (auto-hidden)", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Stream offline or unavailable", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }
    }

    private void playChannelAt(int index) {
        if (index < 0 || index >= shownChannels.size()) return;
        if (isKidsBedtimeNow()) {
            runWithPinCheck(() -> playChannelAtInternal(index), true);
            return;
        }
        playChannelAtInternal(index);
    }

    private void playChannelAtInternal(int index) {
        playingIdx = index;
        selectedPos = index;
        retriedStream = false;
        isMiniTv = false;
        Channel ch = shownChannels.get(index);

        recentUrls.remove(ch.url);
        recentUrls.add(0, ch.url);
        while (recentUrls.size() > 10) recentUrls.remove(recentUrls.size() - 1);

        prefs.edit()
                .putString("cat_" + activeProfile.id, activeCategory)
                .putString("url_" + activeProfile.id, ch.url)
                .putString("recent_" + activeProfile.id, TextUtils.join("|", recentUrls))
                .apply();

        if (isPhoneDevice) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        ensurePlayer();
        isPlayingScreen = true;
        isTouchLocked = false;
        pinchScale = 1.0f;
        liveResolution = "";
        playerView.setScaleX(1f);
        playerView.setScaleY(1f);
        if (pauseBtn != null) pauseBtn.setText("Pause");
        if (unlockPill != null) unlockPill.setVisibility(View.GONE);
        if (touchControls != null) touchControls.setVisibility(isPhoneDevice ? View.VISIBLE : View.GONE);
        mainContainer.setVisibility(View.GONE);
        playerOverlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        playerOverlay.setVisibility(View.VISIBLE);
        miniGuideList.setVisibility(View.GONE);
        playerSpinner.setVisibility(View.VISIBLE);

        exoPlayer.setMediaItem(MediaItem.fromUri(ch.url));
        exoPlayer.prepare();
        exoPlayer.play();

        String osd = isPhoneDevice
                ? String.format(Locale.US, "%02d  %s", index + 1, ch.name)
                : String.format(Locale.US, "%02d  %s   |   CH+/CH- Zap  •  OK Guide  •  Back Mini/Exit", index + 1, ch.name);
        showPlayerOsd(osd);
        scheduleSleepTimer();
    }

    private void showPlayerOsd(String text) {
        playerOsd.setText(text);
        playerOsd.setVisibility(View.VISIBLE);
        mainHandler.removeCallbacks(hideOsdTask);
        mainHandler.postDelayed(hideOsdTask, 3000);
    }

    private void stopPlayback(boolean returnToGrid) {
        mainHandler.removeCallbacks(sleepExpiredTask);
        if (exoPlayer != null) exoPlayer.stop();
        isPlayingScreen = false;
        playerSpinner.setVisibility(View.GONE);
        miniGuideList.setVisibility(View.GONE);
        playerOverlay.setVisibility(View.GONE);
        if (isPhoneDevice) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        if (returnToGrid) {
            mainContainer.setVisibility(View.VISIBLE);
            recyclerView.scrollToPosition(playingIdx);
        }
    }

    private void scheduleSleepTimer() {
        mainHandler.removeCallbacks(sleepExpiredTask);
        if (sleepMinutes > 0) mainHandler.postDelayed(sleepExpiredTask, sleepMinutes * 60L * 1000L);
    }

    private void onSleepLimitReached() {
        if (!isPlayingScreen) return;
        if (exoPlayer != null) exoPlayer.pause();
        List<ModalItem> items = new ArrayList<>();
        if (activeProfile == Profile.KIDS) {
            items.add(new ModalItem("Unlock (+30 mins)", () -> runWithPinCheck(() -> {
                if (exoPlayer != null) exoPlayer.play();
                mainHandler.postDelayed(sleepExpiredTask, 30L * 60L * 1000L);
            }, true)));
        } else {
            items.add(new ModalItem("Continue Watching", () -> {
                if (exoPlayer != null) exoPlayer.play();
                scheduleSleepTimer();
            }));
        }
        items.add(new ModalItem("Stop TV", () -> stopPlayback(true)));
        showBrandedMenu("Time's Up (" + sleepMinutes + " min)", items);
    }

    // Custom Branded Dark-Glass Overlays (Replacing system AlertDialogs)
    private static class ModalItem {
        final String label;
        final Runnable action;
        ModalItem(String label, Runnable action) {
            this.label = label;
            this.action = action;
        }
    }

    private void showBrandedMenu(String title, List<ModalItem> items) {
        modalOverlay.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F5141426"));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), BORDER_SUBTLE);
        box.setBackground(bg);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(Color.parseColor(activeProfile.accentHex));
        t.setTextSize(20);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(14));
        box.addView(t);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < items.size(); i++) {
            ModalItem mi = items.get(i);
            Button b = makeRailButton(mi.label);
            b.setOnClickListener(v -> {
                modalOverlay.setVisibility(View.GONE);
                mi.action.run();
            });
            list.addView(b);
            if (i == 0) b.requestFocus();
        }
        sv.addView(list);
        box.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button close = makePillButton("Close", 14);
        close.setOnClickListener(v -> modalOverlay.setVisibility(View.GONE));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        clp.gravity = Gravity.END;
        clp.setMargins(0, dp(12), 0, 0);
        box.addView(close, clp);

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                dp(isPhoneDevice ? 320 : 440), ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(box, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
    }

    private void runWithPinCheck(Runnable action, boolean requirePin) {
        if (!requirePin) {
            action.run();
            return;
        }
        modalOverlay.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F5141426"));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), BORDER_SUBTLE);
        box.setBackground(bg);

        TextView t = new TextView(this);
        t.setText("Enter PIN (Default: 0000)");
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(12));
        box.addView(t);

        final StringBuilder entered = new StringBuilder();
        TextView dots = new TextView(this);
        dots.setText("----");
        dots.setTextColor(Color.parseColor(activeProfile.accentHex));
        dots.setTextSize(28);
        dots.setLetterSpacing(0.35f);
        dots.setTypeface(Typeface.DEFAULT_BOLD);
        dots.setPadding(0, 0, 0, dp(14));
        box.addView(dots);

        String[][] rows = {{"1", "2", "3"}, {"4", "5", "6"}, {"7", "8", "9"}, {"Clear", "0", "Cancel"}};
        for (String[] r : rows) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (String key : r) {
                Button b = makePillButton(key, 15);
                b.setLayoutParams(new LinearLayout.LayoutParams(dp(74), dp(44)));
                ((LinearLayout.LayoutParams) b.getLayoutParams()).setMargins(dp(4), dp(4), dp(4), dp(4));
                b.setOnClickListener(v -> {
                    if ("Cancel".equals(key)) {
                        modalOverlay.setVisibility(View.GONE);
                    } else if ("Clear".equals(key)) {
                        entered.setLength(0);
                        dots.setText("----");
                    } else {
                        entered.append(key);
                        dots.setText(new String(new char[entered.length()]).replace("\0", "*"));
                        if (entered.length() == 4) {
                            if (LOCK_PIN.equals(entered.toString())) {
                                modalOverlay.setVisibility(View.GONE);
                                action.run();
                            } else {
                                entered.setLength(0);
                                dots.setText("----");
                                Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
                row.addView(b);
            }
            box.addView(row);
        }

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(box, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
    }

    private void showSearchOverlay() {
        modalOverlay.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F5141426"));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), BORDER_SUBTLE);
        box.setBackground(bg);

        TextView t = new TextView(this);
        t.setText("Search Channels");
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(19);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(12));
        box.addView(t);

        EditText input = new EditText(this);
        input.setText(searchQuery);
        input.setTextColor(TEXT_PRIMARY);
        input.setHint("Type channel name...");
        input.setHintTextColor(TEXT_MUTED);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        box.addView(input);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.END);
        btns.setPadding(0, dp(14), 0, 0);

        Button clear = makePillButton("Clear", 14);
        clear.setOnClickListener(v -> {
            searchQuery = "";
            modalOverlay.setVisibility(View.GONE);
            selectCategory(activeCategory, null);
        });
        Button go = makePillButton("Search", 14);
        go.setOnClickListener(v -> {
            searchQuery = input.getText().toString().trim();
            modalOverlay.setVisibility(View.GONE);
            selectCategory(activeCategory, null);
        });
        btns.addView(clear);
        btns.addView(go);
        box.addView(btns);

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                dp(isPhoneDevice ? 310 : 420), ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(box, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
        input.requestFocus();
    }

    private void showChannelOverlay(Channel ch) {
        modalOverlay.removeAllViews();
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#181818"));
        bg.setCornerRadius(dp(4));
        bg.setStroke(dp(1), Color.parseColor("#33FFFFFF"));
        box.setBackground(bg);

        TextView badge = new TextView(this);
        String qText = ch.quality.isEmpty() ? "LIVE" : ch.quality;
        badge.setText("● LIVE   •   " + ch.category.toUpperCase(Locale.ROOT) + "   •   " + qText);
        badge.setTextColor(Color.parseColor("#E50914"));
        badge.setTextSize(11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setPadding(0, 0, 0, dp(6));
        box.addView(badge);

        TextView title = new TextView(this);
        title.setText(ch.name);
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(isPhoneDevice ? 22 : 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, dp(4));
        box.addView(title);

        TextView meta = new TextView(this);
        meta.setText(SOURCES[sourceIdx].label + "   •   " + ch.category);
        meta.setTextColor(TEXT_MUTED);
        meta.setTextSize(13);
        meta.setPadding(0, 0, 0, dp(16));
        box.addView(meta);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button watchBtn = new Button(this);
        watchBtn.setText("▶  Watch Live");
        watchBtn.setAllCaps(false);
        watchBtn.setTextSize(13);
        watchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        watchBtn.setTextColor(Color.BLACK);
        watchBtn.setPadding(dp(18), dp(8), dp(18), dp(8));
        GradientDrawable wb = new GradientDrawable();
        wb.setColor(Color.WHITE);
        wb.setCornerRadius(dp(4));
        watchBtn.setBackground(wb);
        watchBtn.setOnClickListener(v -> {
            modalOverlay.setVisibility(View.GONE);
            int idx = shownChannels.indexOf(ch);
            if (idx < 0) idx = allChannels.indexOf(ch);
            if (idx >= 0) {
                if (!shownChannels.contains(ch)) {
                    shownChannels.clear();
                    shownChannels.addAll(allChannels);
                    idx = shownChannels.indexOf(ch);
                }
                playChannelAt(idx);
            }
        });
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        wLp.setMargins(0, 0, dp(10), 0);
        actions.addView(watchBtn, wLp);

        boolean isFav = favorites.contains(ch.url);
        Button favBtn = makePillButton(isFav ? "✓ Favorited" : "+ Favorite", 13);
        favBtn.setOnClickListener(v -> {
            toggleFavorite(ch);
            showChannelOverlay(ch);
        });
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        fLp.setMargins(0, 0, dp(10), 0);
        actions.addView(favBtn, fLp);

        Button hideBtn = makePillButton("Hide", 13);
        hideBtn.setOnClickListener(v -> {
            modalOverlay.setVisibility(View.GONE);
            hiddenUrls.add(ch.url);
            prefs.edit().putStringSet("hidden_" + activeProfile.id, new HashSet<>(hiddenUrls)).apply();
            loadProfileChannels();
        });
        actions.addView(hideBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        box.addView(actions);

        List<Channel> similar = new ArrayList<>();
        for (Channel c : allChannels) {
            if (!c.url.equals(ch.url) && ch.category.equals(c.category)) {
                similar.add(c);
                if (similar.size() >= 4) break;
            }
        }
        if (!similar.isEmpty()) {
            TextView simHead = new TextView(this);
            simHead.setText("Similar " + ch.category + " Channels");
            simHead.setTextColor(TEXT_PRIMARY);
            simHead.setTextSize(15);
            simHead.setTypeface(Typeface.DEFAULT_BOLD);
            simHead.setPadding(0, dp(18), 0, dp(8));
            box.addView(simHead);

            for (Channel sim : similar) {
                Button simBtn = makePillButton(sim.name + (sim.quality.isEmpty() ? "" : "  (" + sim.quality + ")"), 13);
                simBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                simBtn.setOnClickListener(v -> showChannelOverlay(sim));
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sLp.setMargins(0, 0, 0, dp(6));
                box.addView(simBtn, sLp);
            }
        }

        Button closeBtn = makePillButton("Close", 13);
        closeBtn.setOnClickListener(v -> modalOverlay.setVisibility(View.GONE));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.setMargins(0, dp(10), 0, 0);
        box.addView(closeBtn, cLp);

        sv.addView(box);
        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                dp(isPhoneDevice ? 335 : 580), ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(sv, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
        watchBtn.requestFocus();
    }

    private void showSourceOverlay() {
        List<ModalItem> items = new ArrayList<>();
        items.add(new ModalItem("Auto-Detect by Location / Timezone", () -> detectLocationAndLoad(true)));
        for (int i = 0; i < SOURCES.length; i++) {
            final int idx = i;
            String lbl = SOURCES[i].label + (i == sourceIdx ? "  [Active]" : "");
            items.add(new ModalItem(lbl, () -> {
                sourceIdx = idx;
                prefs.edit().putInt("src_" + activeProfile.id, sourceIdx).putString("src_key_" + activeProfile.id, "").apply();
                phoneSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
                railSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
                searchQuery = "";
                loadProfileChannels();
            }));
        }
        if (!customM3uUrl.isEmpty()) {
            items.add(new ModalItem("Custom M3U Playlist", () -> {
                prefs.edit().putString("src_key_" + activeProfile.id, "custom").apply();
                phoneSourceBtn.setText("Custom");
                railSourceBtn.setText("Custom");
                loadProfileChannels();
            }));
        }
        showBrandedMenu("Region & Language", items);
    }

    private void buildSettingsScreen() {
        settingsScreen = new LinearLayout(this);
        settingsScreen.setOrientation(LinearLayout.VERTICAL);
        settingsScreen.setBackgroundColor(Color.parseColor("#E608080E"));
        settingsScreen.setVisibility(View.GONE);
        settingsScreen.setClickable(true);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(isPhoneDevice ? 16 : 36), dp(isPhoneDevice ? 38 : 22), dp(isPhoneDevice ? 16 : 36), dp(14));

        Button backBtn = makePillButton("←  Back", 13);
        backBtn.setOnClickListener(v -> closeSettingsScreen());
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        bbLp.setMargins(0, 0, dp(14), 0);
        header.addView(backBtn, bbLp);

        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(isPhoneDevice ? 22 : 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        settingsProfileBadge = new TextView(this);
        settingsProfileBadge.setTextColor(Color.parseColor("#08080C"));
        settingsProfileBadge.setTextSize(12);
        settingsProfileBadge.setTypeface(Typeface.DEFAULT_BOLD);
        settingsProfileBadge.setPadding(dp(12), dp(5), dp(12), dp(5));
        header.addView(settingsProfileBadge);
        settingsScreen.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout centerWrap = new LinearLayout(this);
        centerWrap.setOrientation(LinearLayout.VERTICAL);
        centerWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        centerWrap.setPadding(dp(isPhoneDevice ? 16 : 36), dp(4), dp(isPhoneDevice ? 16 : 36), dp(36));

        settingsList = new LinearLayout(this);
        settingsList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(
                isPhoneDevice ? ViewGroup.LayoutParams.MATCH_PARENT : dp(720),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        centerWrap.addView(settingsList, slLp);
        scroll.addView(centerWrap);
        settingsScreen.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void closeSettingsScreen() {
        settingsScreen.setVisibility(View.GONE);
        mainContainer.setVisibility(View.VISIBLE);
    }

    private void addSettingHeader(String label) {
        TextView h = new TextView(this);
        h.setText(label.toUpperCase(Locale.ROOT));
        h.setTextColor(Color.parseColor(activeProfile.accentHex));
        h.setTextSize(11);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        h.setLetterSpacing(0.14f);
        h.setPadding(dp(4), dp(16), dp(4), dp(8));
        settingsList.addView(h);
    }

    private void addSettingRow(String title, String subtitle, String value, Runnable onTap) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setFocusable(true);
        row.setClickable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#141625"));
        bg.setCornerRadius(dp(12));
        bg.setStroke(1, Color.parseColor("#1FFFFFFF"));
        row.setBackground(bg);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(TEXT_PRIMARY);
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(fontMedium);
        textCol.addView(tvTitle);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView tvSub = new TextView(this);
            tvSub.setText(subtitle);
            tvSub.setTextColor(TEXT_MUTED);
            tvSub.setTextSize(12);
            tvSub.setPadding(0, dp(2), 0, 0);
            textCol.addView(tvSub);
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (value != null && !value.isEmpty()) {
            TextView pill = new TextView(this);
            pill.setText(value);
            pill.setTextColor(TEXT_PRIMARY);
            pill.setTextSize(12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(12), dp(5), dp(12), dp(5));
            GradientDrawable pb = new GradientDrawable();
            pb.setColor(Color.parseColor("#242842"));
            pb.setCornerRadius(dp(14));
            pb.setStroke(1, Color.parseColor("#33FFFFFF"));
            pill.setBackground(pb);
            row.addView(pill);
        }

        row.setOnFocusChangeListener((v, hasFocus) -> {
            GradientDrawable d = new GradientDrawable();
            d.setColor(Color.parseColor(hasFocus ? "#1E223A" : "#141625"));
            d.setCornerRadius(dp(12));
            d.setStroke(dp(hasFocus ? 2 : 1), Color.parseColor(hasFocus ? activeProfile.accentHex : "#1FFFFFFF"));
            v.setBackground(d);
        });
        row.setOnClickListener(v -> onTap.run());

        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.setMargins(0, 0, 0, dp(8));
        settingsList.addView(row, rLp);
    }

    private void showSettingsOverlay() {
        settingsList.removeAllViews();
        GradientDrawable pb = new GradientDrawable();
        pb.setColor(Color.parseColor(activeProfile.accentHex));
        pb.setCornerRadius(dp(14));
        settingsProfileBadge.setBackground(pb);
        settingsProfileBadge.setText(activeProfile.label);

        String sizeLabel = cardTextSp >= 21 ? "Extra Large" : (cardTextSp >= 18 ? "Large" : "Normal");
        String startup = prefs.getString(KEY_STARTUP_PROFILE, "ask");
        String sleepLabel = sleepMinutes == 0 ? "Off" : (sleepMinutes + " mins");
        boolean skipIntro = prefs.getBoolean(KEY_SKIP_INTRO, false);

        addSettingHeader("Display & Layout");
        addSettingRow("Channel Text Size", "Adjust card title size for TV or mobile", sizeLabel, () -> {
            cardTextSp = (cardTextSp <= 16) ? 18 : (cardTextSp <= 20 ? 21 : 16);
            prefs.edit().putInt("text_" + activeProfile.id, cardTextSp).apply();
            channelAdapter.notifyDataSetChanged();
            homeRailsAdapter.notifyDataSetChanged();
            showSettingsOverlay();
        });
        if (!isPhoneDevice) {
            addSettingRow("TV Grid Columns", "Number of channels per row in category view", gridCols + " Columns", () -> {
                gridCols = (gridCols == 3) ? 4 : 3;
                prefs.edit().putInt("cols_" + activeProfile.id, gridCols).apply();
                recyclerView.setLayoutManager(new GridLayoutManager(this, gridCols));
                showSettingsOverlay();
            });
        }
        addSettingRow("Opening Animation", "Show splash intro when launching app", skipIntro ? "OFF" : "ON", () -> {
            prefs.edit().putBoolean(KEY_SKIP_INTRO, !skipIntro).apply();
            showSettingsOverlay();
        });

        addSettingHeader("Playlists & Streams");
        addSettingRow("Hide Geo-blocked", "Filter out region-locked or partial streams", hideGeo ? "ON" : "OFF", () -> {
            hideGeo = !hideGeo;
            prefs.edit().putBoolean(KEY_HIDE_GEO, hideGeo).apply();
            loadProfileChannels();
            showSettingsOverlay();
        });
        addSettingRow("Auto-Hide Dead Streams", "Skip streams that repeatedly fail to load", autoHideDead ? "ON" : "OFF", () -> {
            autoHideDead = !autoHideDead;
            prefs.edit().putBoolean(KEY_AUTO_HIDE_DEAD, autoHideDead).apply();
            showSettingsOverlay();
        });
        addSettingRow("Reset Dead Streams", "Restore streams marked offline", String.valueOf(deadUrls.size()), () -> {
            deadUrls.clear();
            prefs.edit().putStringSet(KEY_DEAD_URLS, new HashSet<>()).apply();
            loadProfileChannels();
            Toast.makeText(this, "Dead streams restored", Toast.LENGTH_SHORT).show();
            showSettingsOverlay();
        });
        addSettingRow("Add Custom M3U URL", customM3uUrl.isEmpty() ? "Load your own .m3u or .m3u8 playlist" : customM3uUrl, "Edit", this::showCustomM3uOverlay);
        addSettingRow("Unhide Channels", "Restore manually hidden channels", String.valueOf(hiddenUrls.size()), () -> {
            hiddenUrls.clear();
            prefs.edit().putStringSet("hidden_" + activeProfile.id, new HashSet<>()).apply();
            loadProfileChannels();
            showSettingsOverlay();
        });
        addSettingRow("Clear Cached Logos", "Free disk and memory logo cache", "Clear", () -> {
            memCache.evictAll();
            File[] files = getCacheDir().listFiles();
            if (files != null) for (File f : files) f.delete();
            channelAdapter.notifyDataSetChanged();
            homeRailsAdapter.notifyDataSetChanged();
            Toast.makeText(this, "Cache cleared", Toast.LENGTH_SHORT).show();
        });

        addSettingHeader("Family & Safety");
        addSettingRow("Startup Screen", "Choose default profile on app launch", startup.toUpperCase(Locale.ROOT), () -> {
            String next = "ask".equals(startup) ? "grandparents" : ("grandparents".equals(startup) ? "kids" : ("kids".equals(startup) ? "adults" : "ask"));
            prefs.edit().putString(KEY_STARTUP_PROFILE, next).apply();
            showSettingsOverlay();
        });
        addSettingRow("Lock Mode (PIN 0000)", "Require PIN for settings and refresh", lockMode ? "ON" : "OFF", () -> {
            lockMode = !lockMode;
            prefs.edit().putBoolean("lock_" + activeProfile.id, lockMode).apply();
            showSettingsOverlay();
        });
        addSettingRow("Sleep / Watch Limit", "Auto-pause playback after timer", sleepLabel, () -> {
            sleepMinutes = (sleepMinutes == 0) ? 30 : (sleepMinutes == 30 ? 60 : (sleepMinutes == 60 ? 90 : 0));
            prefs.edit().putInt("sleep_" + activeProfile.id, sleepMinutes).apply();
            showSettingsOverlay();
        });
        if (activeProfile == Profile.KIDS) {
            String bt = kidsBedtimeMode == 1 ? "9 PM - 7 AM" : (kidsBedtimeMode == 2 ? "10 PM - 6 AM" : "OFF");
            addSettingRow("Kids Bedtime Lock", "Block Kids profile during bedtime hours", bt, () -> {
                kidsBedtimeMode = (kidsBedtimeMode + 1) % 3;
                prefs.edit().putInt(KEY_KIDS_BEDTIME, kidsBedtimeMode).apply();
                showSettingsOverlay();
            });
        }

        addSettingHeader("Backup & App");
        addSettingRow("Export Backup", "Save favorites and settings to Downloads", "JSON", this::exportBackup);
        addSettingRow("Import Backup", "Restore favorites and settings from backup", "JSON", this::importBackup);
        addSettingRow("Check for Updates", "Current version: v5.0", "Check", () -> checkForUpdates(true));
        addSettingRow("About, Sources & Disclaimer", "M3U player notice and iptv-org attribution", "View", this::showDisclaimerOverlay);

        mainContainer.setVisibility(View.GONE);
        settingsScreen.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (modalOverlay.getVisibility() == View.VISIBLE) {
            modalOverlay.setVisibility(View.GONE);
            return;
        }
        if (settingsScreen.getVisibility() == View.VISIBLE) {
            closeSettingsScreen();
            return;
        }
        if (isPlayingScreen) {
            if (miniGuideList.getVisibility() == View.VISIBLE) {
                miniGuideList.setVisibility(View.GONE);
            } else if (!isPhoneDevice && !isMiniTv) {
                toggleMiniTv(true);
            } else {
                stopPlayback(true);
            }
            return;
        }
        if (profileScreen.getVisibility() == View.GONE) {
            if (activeProfile == Profile.KIDS) runWithPinCheck(this::showProfilePicker, true);
            else showProfilePicker();
            return;
        }
        super.onBackPressed();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9 && modalOverlay.getVisibility() == View.GONE) {
            numBuffer.append(keyCode - KeyEvent.KEYCODE_0);
            if (isPlayingScreen) showPlayerOsd("Jump to #" + numBuffer);
            else focusNameView.setText("Jump to #" + numBuffer);
            mainHandler.removeCallbacks(numJumpTask);
            mainHandler.postDelayed(numJumpTask, 1200);
            return true;
        }
        if (isPlayingScreen && miniGuideList.getVisibility() == View.GONE) {
            if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || keyCode == KeyEvent.KEYCODE_SPACE) {
                togglePlayPause();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_VOLUME_MUTE || keyCode == KeyEvent.KEYCODE_M) {
                toggleMute();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                if (!shownChannels.isEmpty()) playChannelAt((playingIdx + 1) % shownChannels.size());
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                if (!shownChannels.isEmpty()) playChannelAt((playingIdx - 1 + shownChannels.size()) % shownChannels.size());
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                miniGuideAdapter.notifyDataSetChanged();
                miniGuideList.setVisibility(View.VISIBLE);
                miniGuideList.setSelection(playingIdx);
                miniGuideList.requestFocus();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    private void commitNumberJump() {
        try {
            int num = Integer.parseInt(numBuffer.toString());
            numBuffer.setLength(0);
            if (num >= 1 && num <= shownChannels.size()) playChannelAt(num - 1);
            else Toast.makeText(this, "Channel #" + num + " not in list", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            numBuffer.setLength(0);
        }
    }

    private void addChannelsFiltered(List<Channel> parsed, boolean kidsOnly, boolean clearFirst, Set<String> seen) {
        if (clearFirst) allChannels.clear();
        Set<String> allowedCats = new HashSet<>(Arrays.asList(activeCategories));
        for (Channel ch : parsed) {
            if (hiddenUrls.contains(ch.url)) continue;
            if (autoHideDead && deadUrls.contains(ch.url)) continue;
            if (!seen.add(ch.url)) continue;
            if (kidsOnly) {
                if ("Kids".equals(ch.category) || "Family & Science".equals(ch.category) || "Music".equals(ch.category)) {
                    allChannels.add(ch);
                }
            } else {
                String cat = (!"Home".equals(ch.category) && !"Favorites".equals(ch.category)
                        && !"Recent".equals(ch.category) && allowedCats.contains(ch.category))
                        ? ch.category : "Other";
                if (cat.equals(ch.category)) {
                    allChannels.add(ch);
                } else {
                    allChannels.add(new Channel(ch.name, ch.logo, cat, ch.quality, ch.url, ch.geoOrPartial));
                }
            }
        }
    }

    private void loadProfileChannels() {
        if (activeProfile == Profile.KIDS) {
            SourceOption[] kidsSources = {SOURCES[0], SOURCES[1], SOURCES[6]};
            List<SourceOption> missing = new ArrayList<>();
            for (SourceOption s : kidsSources) {
                File f = new File(getFilesDir(), s.key + ".m3u");
                if (!f.exists() && !"lang_tam".equals(s.key)) missing.add(s);
            }
            if (!missing.isEmpty()) {
                fetchMultipleAndLoad(missing, kidsSources);
                return;
            }
            allChannels.clear();
            Set<String> seen = new HashSet<>();
            for (SourceOption s : kidsSources) {
                addChannelsFiltered(parseM3u(s), true, false, seen);
            }
            refreshTabsAndSelection();
            return;
        }
        SourceOption src = ("custom".equals(prefs.getString("src_key_" + activeProfile.id, "")))
                ? new SourceOption("Custom M3U", "Custom", "custom_m3u", customM3uUrl)
                : SOURCES[sourceIdx];
        File localFile = new File(getFilesDir(), src.key + ".m3u");
        if (localFile.exists() || "lang_tam".equals(src.key)) {
            addChannelsFiltered(parseM3u(src), false, true, new HashSet<>());
            refreshTabsAndSelection();
            // 24-hour background auto-sync if cached playlist is older than 24h
            if (localFile.exists() && System.currentTimeMillis() - localFile.lastModified() > 24L * 60 * 60 * 1000L) {
                executor.execute(() -> {
                    if (downloadToFile(src)) {
                        mainHandler.post(() -> {
                            addChannelsFiltered(parseM3u(src), false, true, new HashSet<>());
                            refreshTabsAndSelection();
                        });
                    }
                });
            }
        } else {
            downloadSingleSource(src);
        }
    }

    private void fetchMultipleAndLoad(List<SourceOption> toFetch, SourceOption[] allKidsSources) {
        shimmerRow.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            for (SourceOption s : toFetch) downloadToFile(s);
            mainHandler.post(() -> {
                shimmerRow.setVisibility(View.GONE);
                allChannels.clear();
                Set<String> seen = new HashSet<>();
                for (SourceOption s : allKidsSources) {
                    addChannelsFiltered(parseM3u(s), true, false, seen);
                }
                refreshTabsAndSelection();
            });
        });
    }

    private void refreshCurrentSource() {
        if (activeProfile == Profile.KIDS) {
            fetchMultipleAndLoad(Arrays.asList(SOURCES[0], SOURCES[1], SOURCES[6]),
                    new SourceOption[]{SOURCES[0], SOURCES[1], SOURCES[6]});
        } else {
            downloadSingleSource(SOURCES[sourceIdx]);
        }
    }

    private boolean downloadToFile(SourceOption src) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(src.url).openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(12000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() == 200) {
                File out = new File(getFilesDir(), src.key + ".m3u");
                try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[4096];
                    int r;
                    while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                }
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private void downloadSingleSource(SourceOption src) {
        shimmerRow.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Updating " + src.shortLabel + "...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            boolean ok = downloadToFile(src);
            mainHandler.post(() -> {
                shimmerRow.setVisibility(View.GONE);
                if (ok) {
                    addChannelsFiltered(parseM3u(src), activeProfile == Profile.KIDS, true, new HashSet<>());
                    refreshTabsAndSelection();
                    Toast.makeText(this, src.shortLabel + ": " + allChannels.size() + " channels", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Update failed (check Wi-Fi)", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private Channel getFeaturedChannel() {
        for (String u : recentUrls) {
            for (Channel ch : allChannels) {
                if (u.equals(ch.url)) return ch;
            }
        }
        return allChannels.isEmpty() ? null : allChannels.get(0);
    }

    private void updateHeroBanner() {
        Channel feat = getFeaturedChannel();
        if (feat != null) {
            heroTitleView.setText(feat.name);
            String qPart = feat.quality.isEmpty() ? "Live Stream" : feat.quality + " Live";
            heroSubView.setText(feat.category + "  •  " + qPart);
        } else {
            heroTitleView.setText("Alagu TV Live");
            heroSubView.setText("Select a playlist or tap Refresh");
        }
    }

    private void refreshTabsAndSelection() {
        updateTabLabels();
        updateHeroBanner();
        String startCat = prefs.getString("cat_" + activeProfile.id, "Home");
        if ("Favorites".equals(startCat) && favorites.isEmpty()) startCat = "Home";
        boolean valid = false;
        for (String c : activeCategories) if (c.equals(startCat)) valid = true;
        if (!valid) startCat = "Home";
        selectCategory(startCat, prefs.getString("url_" + activeProfile.id, null));
    }

    private void detectLocationAndLoad(boolean notify) {
        executor.execute(() -> {
            int detectedIdx = detectByTimeZone();
            String detectedNote = "Timezone";
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL("https://ipapi.co/json/").openConnection();
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(4500);
                conn.setRequestProperty("User-Agent", "AlaguTV-Android");
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String l;
                    while ((l = br.readLine()) != null) sb.append(l);
                    JSONObject obj = new JSONObject(sb.toString());
                    String cc = obj.optString("country_code", "");
                    String region = obj.optString("region", "").toLowerCase(Locale.ROOT);
                    String city = obj.optString("city", "");
                    if ("IN".equalsIgnoreCase(cc)) {
                        if (region.contains("tamil") || region.contains("puducherry")) detectedIdx = 0;
                        else if (region.contains("kerala")) detectedIdx = 2;
                        else if (region.contains("andhra") || region.contains("telangana")) detectedIdx = 3;
                        else if (region.contains("karnataka")) detectedIdx = 4;
                        else detectedIdx = 1;
                    } else if ("MY".equalsIgnoreCase(cc)) detectedIdx = 7;
                    else if ("SG".equalsIgnoreCase(cc)) detectedIdx = 8;
                    else if ("LK".equalsIgnoreCase(cc)) detectedIdx = 9;
                    else if ("GB".equalsIgnoreCase(cc)) detectedIdx = 10;
                    else if ("US".equalsIgnoreCase(cc)) detectedIdx = 11;
                    detectedNote = city.isEmpty() ? cc : (city + ", " + cc);
                }
            } catch (Exception ignored) {
            }
            final int finalIdx = detectedIdx;
            final String finalNote = detectedNote;
            mainHandler.post(() -> {
                sourceIdx = finalIdx;
                prefs.edit().putInt("src_" + activeProfile.id, sourceIdx).apply();
                phoneSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
                railSourceBtn.setText(SOURCES[sourceIdx].shortLabel);
                if (notify) Toast.makeText(this, "Detected (" + finalNote + "): " + SOURCES[sourceIdx].shortLabel, Toast.LENGTH_SHORT).show();
                loadProfileChannels();
            });
        });
    }

    private int detectByTimeZone() {
        String tz = TimeZone.getDefault().getID().toLowerCase(Locale.ROOT);
        if (tz.contains("kuala_lumpur")) return 7;
        if (tz.contains("singapore")) return 8;
        if (tz.contains("colombo")) return 9;
        if (tz.contains("london")) return 10;
        if (tz.contains("america")) return 11;
        return 0;
    }

    private void toggleFavorite(Channel ch) {
        boolean added;
        if (favorites.contains(ch.url)) {
            favorites.remove(ch.url);
            added = false;
        } else {
            favorites.add(ch.url);
            added = true;
        }
        prefs.edit().putStringSet("favs_" + activeProfile.id, new HashSet<>(favorites)).apply();
        updateTabLabels();
        if ("Favorites".equals(activeCategory) && !added) selectCategory("Favorites", null);
        else channelAdapter.notifyDataSetChanged();
        Toast.makeText(this, (added ? "Added to Favorites: " : "Removed: ") + ch.name, Toast.LENGTH_SHORT).show();
    }

    private int countCategory(String cat) {
        if ("Home".equals(cat)) return allChannels.size();
        if ("Recent".equals(cat)) {
            int r = 0;
            for (Channel ch : allChannels) if (recentUrls.contains(ch.url)) r++;
            return r;
        }
        int c = 0;
        for (Channel ch : allChannels) {
            if ("Favorites".equals(cat)) {
                if (favorites.contains(ch.url)) c++;
            } else if (cat.equals(ch.category)) c++;
        }
        return c;
    }

    private void updateTabLabels() {
        for (int i = 0; i < tabButtons.size(); i++) {
            String cat = activeCategories[i];
            int count = countCategory(cat);
            tabButtons.get(i).setText(cat + " (" + count + ")");
            tabButtons.get(i).setVisibility(
                    ("Home".equals(cat) || "Favorites".equals(cat) || count > 0) ? View.VISIBLE : View.GONE);
        }
    }

    private void selectCategory(String cat, String targetUrl) {
        activeCategory = cat;
        shownChannels.clear();
        String q = searchQuery.toLowerCase(Locale.ROOT);
        if ("Recent".equals(cat)) {
            for (String u : recentUrls) {
                for (Channel ch : allChannels) {
                    if (u.equals(ch.url) && (q.isEmpty() || ch.name.toLowerCase(Locale.ROOT).contains(q))) {
                        shownChannels.add(ch);
                        break;
                    }
                }
            }
        } else {
            for (Channel ch : allChannels) {
                boolean inCat = "Home".equals(cat)
                        || ("Favorites".equals(cat) && favorites.contains(ch.url))
                        || cat.equals(ch.category);
                if (inCat && (q.isEmpty() || ch.name.toLowerCase(Locale.ROOT).contains(q))) {
                    shownChannels.add(ch);
                }
            }
        }
        int targetPos = 0;
        if (targetUrl != null) {
            for (int i = 0; i < shownChannels.size(); i++) {
                if (targetUrl.equals(shownChannels.get(i).url)) {
                    targetPos = i;
                    break;
                }
            }
        }
        selectedPos = targetPos;
        channelAdapter.notifyDataSetChanged();
        boolean showHomeRails = "Home".equals(cat) && q.isEmpty();
        if (showHomeRails) {
            buildHomeRails();
            heroCard.setVisibility(View.VISIBLE);
            homeRailsView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            heroCard.setVisibility(View.GONE);
            homeRailsView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            recyclerView.scrollToPosition(targetPos);
        }
        updateFocusStrip(targetPos);
        styleTabs(null, false);
    }

    private void styleTabs(View focusedView, boolean hasFocus) {
        for (int i = 0; i < tabButtons.size(); i++) {
            Button btn = tabButtons.get(i);
            String cat = activeCategories[i];
            boolean isActive = cat.equals(activeCategory);
            boolean isFocused = (btn == focusedView && hasFocus) || btn.isFocused();
            styleButton(btn, isFocused, isActive);
        }
    }

    private String makeInitials(String name) {
        if (name == null || name.isEmpty()) return "TV";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        return name.substring(0, Math.min(2, name.length())).toUpperCase(Locale.ROOT);
    }

    private void loadLogo(String url, ImageView iv, TextView fallbackView) {
        iv.setTag(url);
        iv.setImageBitmap(null);
        iv.setVisibility(View.GONE);
        fallbackView.setVisibility(View.VISIBLE);
        if (url == null || url.isEmpty()) return;
        Bitmap cached = memCache.get(url);
        if (cached != null) {
            iv.setImageBitmap(cached);
            iv.setVisibility(View.VISIBLE);
            fallbackView.setVisibility(View.GONE);
            return;
        }
        executor.execute(() -> {
            Bitmap bmp = fetchOrReadDisk(url);
            if (bmp != null) {
                memCache.put(url, bmp);
                mainHandler.post(() -> {
                    if (url.equals(iv.getTag())) {
                        iv.setImageBitmap(bmp);
                        iv.setVisibility(View.VISIBLE);
                        fallbackView.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    private Bitmap fetchOrReadDisk(String urlStr) {
        try {
            File f = new File(getCacheDir(), urlStr.hashCode() + ".img");
            if (f.exists() && f.length() > 0) {
                Bitmap b = decodeSampled(f);
                if (b != null) return b;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() == 200) {
                try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(f)) {
                    byte[] buf = new byte[4096];
                    int r;
                    while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                }
                return decodeSampled(f);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Bitmap decodeSampled(File f) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
        int sample = 1;
        while (opts.outWidth / sample > 240 || opts.outHeight / sample > 140) sample *= 2;
        opts.inJustDecodeBounds = false;
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
    }

    private String mapCategory(String rawGroup) {
        String g = rawGroup.toLowerCase(Locale.ROOT);
        if (g.contains("news")) return "News";
        if (g.contains("music")) return "Music";
        if (g.contains("movie")) return "Movies";
        if (g.contains("sport")) return "Sports";
        if (g.contains("kid")) return "Kids";
        if (g.contains("documentary") || g.contains("education") || g.contains("science") || g.contains("family")) {
            return activeProfile == Profile.KIDS ? "Family & Science" : "Entertainment";
        }
        if (g.contains("religious")) return "Religious";
        if (g.contains("entertainment") || g.contains("general") || g.contains("comedy")) return "Entertainment";
        return "Other";
    }

    private List<Channel> parseM3u(SourceOption src) {
        List<Channel> result = new ArrayList<>();
        Pattern logoPat = Pattern.compile("tvg-logo=\"([^\"]*)\"");
        Pattern groupPat = Pattern.compile("group-title=\"([^\"]*)\"");
        Pattern resPat = Pattern.compile("\\((\\d+p|\\d+i)\\)");
        File localM3u = new File(getFilesDir(), src.key + ".m3u");
        try (InputStream is = localM3u.exists()
                ? new FileInputStream(localM3u)
                : ("lang_tam".equals(src.key) ? getAssets().open("tamil_iptv.m3u") : null)) {
            if (is == null) return result;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            String pendingName = null, pendingLogo = "", pendingCat = "Other", pendingQual = "LIVE";
            boolean pendingGeo = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#EXTINF:")) {
                    Matcher lm = logoPat.matcher(line);
                    pendingLogo = lm.find() ? lm.group(1) : "";
                    Matcher gm = groupPat.matcher(line);
                    pendingCat = mapCategory(gm.find() ? gm.group(1) : "");
                    int idx = line.lastIndexOf(',');
                    String raw = (idx >= 0 && idx + 1 < line.length()) ? line.substring(idx + 1).trim() : "Channel";
                    Matcher rm = resPat.matcher(raw);
                    pendingQual = rm.find() ? rm.group(1) : "";
                    pendingGeo = raw.contains("[Geo-blocked]") || raw.contains("[Not 24/7]");
                    pendingName = raw.replaceAll("\\s*\\([^)]*\\)", "").replaceAll("\\s*\\[[^]]*\\]", "").trim();
                } else if (!line.isEmpty() && !line.startsWith("#") && pendingName != null) {
                    if (!hideGeo || !pendingGeo) {
                        result.add(new Channel(pendingName, pendingLogo, pendingCat, pendingQual, line, pendingGeo));
                    }
                    pendingName = null;
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private void checkForUpdates(boolean manual) {
        if (manual) Toast.makeText(this, "Checking for updates...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                int currentCode = pi.versionCode;
                HttpURLConnection conn = (HttpURLConnection) new URL(UPDATE_JSON_URL).openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("User-Agent", "AlaguTV-Updater");
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String l;
                    while ((l = br.readLine()) != null) sb.append(l);
                    JSONObject obj = new JSONObject(sb.toString());
                    int remoteCode = obj.optInt("versionCode", 0);
                    String remoteName = obj.optString("versionName", "");
                    String apkUrl = obj.optString("apkUrl", "");
                    String notes = obj.optString("notes", "");
                    mainHandler.post(() -> {
                        if (remoteCode > currentCode && !apkUrl.isEmpty()) {
                            List<ModalItem> opts = new ArrayList<>();
                            opts.add(new ModalItem("Download & Install v" + remoteName, () -> downloadAndInstallApk(apkUrl)));
                            if (!notes.isEmpty()) {
                                Toast.makeText(this, notes, Toast.LENGTH_LONG).show();
                            }
                            showBrandedMenu("Update Available: v" + remoteName, opts);
                        } else if (manual) {
                            Toast.makeText(this, "You are on the latest version (v" + pi.versionName + ")", Toast.LENGTH_SHORT).show();
                        }
                    });
                    return;
                }
            } catch (Exception ignored) {
            }
            if (manual) {
                mainHandler.post(() -> Toast.makeText(this, "Update check failed (check Wi-Fi)", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void downloadAndInstallApk(String apkUrl) {
        Toast.makeText(this, "Downloading update...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                File dir = new File(getCacheDir(), "updates");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "update.apk");
                HttpURLConnection conn = (HttpURLConnection) new URL(apkUrl).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(30000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "AlaguTV-Updater");
                if (conn.getResponseCode() == 200) {
                    try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(out)) {
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                    }
                    mainHandler.post(() -> {
                        try {
                            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", out);
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setDataAndType(uri, "application/vnd.android.package-archive");
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(this, "Unable to launch installer", Toast.LENGTH_SHORT).show();
                        }
                    });
                    return;
                }
            } catch (Exception ignored) {
            }
            mainHandler.post(() -> Toast.makeText(this, "Download failed", Toast.LENGTH_SHORT).show());
        });
    }

    private boolean isKidsBedtimeNow() {
        if (activeProfile != Profile.KIDS || kidsBedtimeMode == 0) return false;
        int hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (kidsBedtimeMode == 1) return hr >= 21 || hr < 7;
        return hr >= 22 || hr < 6;
    }

    private void toggleMiniTv(boolean mini) {
        isMiniTv = mini;
        if (mini) {
            mainContainer.setVisibility(View.VISIBLE);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(300), dp(169));
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.setMargins(0, 0, dp(24), dp(24));
            playerOverlay.setLayoutParams(lp);
            playerOsd.setVisibility(View.GONE);
            playerOverlay.setOnClickListener(v -> toggleMiniTv(false));
        } else {
            mainContainer.setVisibility(View.GONE);
            playerOverlay.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            playerOverlay.setOnClickListener(null);
        }
    }

    private void enterPipNow() {
        if (isPlayingScreen && android.os.Build.VERSION.SDK_INT >= 26) {
            enterPictureInPictureMode(new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9)).build());
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (isPhoneDevice && isPlayingScreen) enterPipNow();
    }

    @Override
    public void onPictureInPictureModeChanged(boolean inPip, Configuration newConfig) {
        super.onPictureInPictureModeChanged(inPip, newConfig);
        if (touchControls != null) touchControls.setVisibility(inPip ? View.GONE : (isPhoneDevice ? View.VISIBLE : View.GONE));
        if (inPip) {
            playerOsd.setVisibility(View.GONE);
            miniGuideList.setVisibility(View.GONE);
        }
    }

    private void setupPlayerTouchGestures() {
        scaleDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (isTouchLocked) return false;
                pinchScale = Math.max(1.0f, Math.min(2.5f, pinchScale * detector.getScaleFactor()));
                playerView.setScaleX(pinchScale);
                playerView.setScaleY(pinchScale);
                showPlayerOsd("Zoom: " + Math.round(pinchScale * 100) + "%");
                return true;
            }
        });
        final float[] startY = {0f};
        final float[] startX = {0f};
        final boolean[] moved = {false};
        playerView.setOnTouchListener((v, e) -> {
            if (!isPhoneDevice) return false;
            scaleDetector.onTouchEvent(e);
            if (isTouchLocked) {
                if (e.getAction() == MotionEvent.ACTION_UP && unlockPill != null) {
                    unlockPill.setVisibility(unlockPill.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                }
                return true;
            }
            if (e.getPointerCount() > 1) {
                moved[0] = true;
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                startX[0] = e.getX();
                startY[0] = e.getY();
                moved[0] = false;
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                float dy = startY[0] - e.getY();
                if (Math.abs(dy) > dp(16)) {
                    moved[0] = true;
                    startY[0] = e.getY();
                    if (startX[0] < v.getWidth() / 2f) {
                        WindowManager.LayoutParams lp = getWindow().getAttributes();
                        float cur = lp.screenBrightness < 0 ? 0.5f : lp.screenBrightness;
                        float next = Math.max(0.05f, Math.min(1f, cur + (dy / 400f)));
                        lp.screenBrightness = next;
                        getWindow().setAttributes(lp);
                        showPlayerOsd("Brightness: " + Math.round(next * 100) + "%");
                    } else {
                        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                        if (am != null) {
                            am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                                    dy > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
                            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                            showPlayerOsd("Volume: " + Math.round(cur * 100f / Math.max(1, max)) + "%");
                        }
                    }
                }
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_UP && !moved[0]) {
                if (touchControls != null) {
                    touchControls.setVisibility(touchControls.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                }
                return true;
            }
            return false;
        });
    }

    private void showTracksOverlay() {
        if (exoPlayer == null) return;
        Tracks tracks = exoPlayer.getCurrentTracks();
        List<ModalItem> items = new ArrayList<>();
        int aIdx = 1;
        for (Tracks.Group g : tracks.getGroups()) {
            if (g.getType() == C.TRACK_TYPE_AUDIO) {
                for (int i = 0; i < g.length; i++) {
                    String lang = g.getTrackFormat(i).language;
                    String lbl = "Audio Track " + (aIdx++) + (lang != null ? " (" + lang + ")" : "");
                    items.add(new ModalItem(lbl, () -> {
                        exoPlayer.setTrackSelectionParameters(exoPlayer.getTrackSelectionParameters()
                                .buildUpon().setPreferredAudioLanguage(lang).build());
                    }));
                }
            }
        }
        items.add(new ModalItem("Subtitles: Toggle Off", () -> exoPlayer.setTrackSelectionParameters(
                exoPlayer.getTrackSelectionParameters().buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build())));
        items.add(new ModalItem("Subtitles: Auto", () -> exoPlayer.setTrackSelectionParameters(
                exoPlayer.getTrackSelectionParameters().buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false).build())));
        showBrandedMenu("Audio & Subtitles", items);
    }

    private void showCustomM3uOverlay() {
        modalOverlay.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F5141426"));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), BORDER_SUBTLE);
        box.setBackground(bg);

        TextView t = new TextView(this);
        t.setText("Custom M3U Playlist URL");
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(10));
        box.addView(t);

        EditText input = new EditText(this);
        input.setText(customM3uUrl);
        input.setTextColor(TEXT_PRIMARY);
        input.setHint("https://.../playlist.m3u");
        input.setHintTextColor(TEXT_MUTED);
        box.addView(input);

        Button save = makePillButton("Load Playlist", 14);
        save.setOnClickListener(v -> {
            customM3uUrl = input.getText().toString().trim();
            modalOverlay.setVisibility(View.GONE);
            if (!customM3uUrl.isEmpty()) {
                prefs.edit().putString(KEY_CUSTOM_M3U, customM3uUrl)
                        .putString("src_key_" + activeProfile.id, "custom").apply();
                phoneSourceBtn.setText("Custom");
                railSourceBtn.setText("Custom");
                downloadSingleSource(new SourceOption("Custom M3U", "Custom", "custom_m3u", customM3uUrl));
            }
        });
        box.addView(save);
        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                dp(isPhoneDevice ? 310 : 440), ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(box, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
    }

    private File getBackupFile() {
        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (dir != null && (dir.exists() || dir.mkdirs()) && dir.canWrite()) {
            return new File(dir, "Alagu-TV-backup.json");
        }
        return new File(getExternalFilesDir(null), "Alagu-TV-backup.json");
    }

    private void exportBackup() {
        try {
            JSONObject root = new JSONObject();
            root.put("customM3uUrl", customM3uUrl);
            JSONObject favObj = new JSONObject();
            for (Profile p : Profile.values()) {
                favObj.put(p.id, new JSONArray(prefs.getStringSet("favs_" + p.id, new HashSet<>())));
            }
            root.put("favorites", favObj);
            File out = getBackupFile();
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(root.toString(2).getBytes());
            }
            Toast.makeText(this, "Saved: " + out.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void importBackup() {
        try {
            File f = getBackupFile();
            if (!f.exists()) {
                Toast.makeText(this, "No backup file found", Toast.LENGTH_SHORT).show();
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f)));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            JSONObject root = new JSONObject(sb.toString());
            customM3uUrl = root.optString("customM3uUrl", "");
            SharedPreferences.Editor ed = prefs.edit().putString(KEY_CUSTOM_M3U, customM3uUrl);
            JSONObject favObj = root.optJSONObject("favorites");
            if (favObj != null) {
                for (Profile p : Profile.values()) {
                    JSONArray arr = favObj.optJSONArray(p.id);
                    if (arr != null) {
                        Set<String> s = new HashSet<>();
                        for (int i = 0; i < arr.length(); i++) s.add(arr.getString(i));
                        ed.putStringSet("favs_" + p.id, s);
                    }
                }
            }
            ed.apply();
            enterProfile(activeProfile);
            Toast.makeText(this, "Backup restored!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Import failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDisclaimerOverlay() {
        modalOverlay.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F5141426"));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), Color.parseColor("#E9B949"));
        box.setBackground(bg);

        TextView t = new TextView(this);
        t.setText("Important — Disclaimer & Sources");
        t.setTextColor(Color.parseColor("#E9B949"));
        t.setTextSize(19);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(10));
        box.addView(t);

        TextView body = new TextView(this);
        body.setText(
                "• This app is a simple M3U streaming player.\n" +
                "• It does not host or provide any media content.\n" +
                "• All streams come from third-party sources.\n" +
                "• The developer is not responsible for the legality or availability of external content.\n\n" +
                "Sources:\n" +
                "Default playlists are loaded from the public open-source iptv-org/iptv and iptv-org/awesome-iptv repositories, plus any custom M3U URLs added by the user.\n\n" +
                "All channel names and logos belong to their respective owners.");
        body.setTextColor(TEXT_PRIMARY);
        body.setTextSize(14);
        body.setPadding(0, 0, 0, dp(14));
        box.addView(body);

        Button close = makePillButton("Close", 14);
        close.setOnClickListener(v -> modalOverlay.setVisibility(View.GONE));
        box.addView(close);

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                dp(isPhoneDevice ? 330 : 520), ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        modalOverlay.addView(box, boxLp);
        modalOverlay.setVisibility(View.VISIBLE);
        close.requestFocus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        boolean inPip = android.os.Build.VERSION.SDK_INT >= 26 && isInPictureInPictureMode();
        if (exoPlayer != null && isPlayingScreen && !inPip && !bgAudioEnabled) {
            exoPlayer.pause();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (exoPlayer != null && isPlayingScreen && !bgAudioEnabled) exoPlayer.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        executor.shutdownNow();
    }
}
