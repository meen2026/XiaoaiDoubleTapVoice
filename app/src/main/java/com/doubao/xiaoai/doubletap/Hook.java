package com.doubao.xiaoai.doubletap;

import android.content.Intent;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Hook implements IXposedHookLoadPackage {

    private static final String TAG = "XiaoaiDoubleTapVoice";
    private static final String PKG = "com.miui.voiceassist";
    private static final String SERVICE = "com.xiaomi.voiceassistant.VoiceService";
    private static final String KEY_FROM = "voice_assist_start_from_key";
    private static final String KEY_FUNCTION = "voice_assist_function_key";
    private static final String POWER_FROM = "long_press_power_launch_xiaoai";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!PKG.equals(lpparam.packageName)) {
            return;
        }

        XC_MethodHook rewriteHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                Intent intent = (Intent) param.args[0];
                if (intent == null) {
                    return;
                }

                String from = intent.getStringExtra(KEY_FROM);
                if (from == null || !from.contains("double_click")) {
                    return;
                }

                intent.putExtra(KEY_FROM, POWER_FROM);
                intent.removeExtra(KEY_FUNCTION);
                intent.removeExtra("is_keyboard_input_open");
                XposedBridge.log(TAG + ": " + from + " -> " + POWER_FROM);
            }
        };

        try {
            XposedHelpers.findAndHookMethod(
                    SERVICE,
                    lpparam.classLoader,
                    "onStartCommand",
                    Intent.class,
                    int.class,
                    int.class,
                    rewriteHook);
            XposedBridge.log(TAG + ": onStartCommand hook installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": onStartCommand hook failed: " + t);
        }

        try {
            XposedHelpers.findAndHookMethod(
                    SERVICE,
                    lpparam.classLoader,
                    "processIntent",
                    Intent.class,
                    rewriteHook);
            XposedBridge.log(TAG + ": processIntent hook installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": processIntent hook failed: " + t);
        }
    }
}
