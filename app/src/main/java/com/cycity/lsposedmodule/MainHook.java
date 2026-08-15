package com.cycity.lsposedmodule;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.util.Collections;

/** Version-scoped hooks for the supported Cycity client build. */
public final class MainHook implements IXposedHookLoadPackage {

    private static final String TARGET_PACKAGE = "com.ynwtandroid.fork.xl";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }

        ClassLoader classLoader = lpparam.classLoader;
        hook(classLoader, "cyc.data.domain.UserInfo", "g", new Class<?>[0], Boolean.TRUE);
        hook(classLoader, "cyc.feature.home.main.MainUiState$Success", "b",
                new Class<?>[0], Collections.emptyList());

        installVideoHooks(classLoader);
        installInterstitialHook(classLoader);
        installSplashHook(classLoader);
    }

    private void installVideoHooks(ClassLoader classLoader) {
        try {
            Class<?> payloadType = XposedHelpers.findClass("z6", classLoader);
            hook(classLoader, "cyc.feature.player.component.anime.AnimeTabPageStore", "q",
                    new Class<?>[] { payloadType }, null);
            hook(classLoader, "cyc.feature.player.PlayerScreenStore", "T",
                    new Class<?>[] { payloadType }, null);
        } catch (Throwable ignored) {
        }
    }

    private void installInterstitialHook(ClassLoader classLoader) {
        try {
            Class<?> activityType = XposedHelpers.findClass("android.app.Activity", classLoader);
            hook(classLoader, "top.cycdm.cycapp.ad.AdHelper", "o",
                    new Class<?>[] { activityType }, null);
        } catch (Throwable ignored) {
        }
    }

    private void installSplashHook(ClassLoader classLoader) {
        try {
            Class<?> activityType = XposedHelpers.findClass("android.app.Activity", classLoader);
            Class<?> viewGroupType = XposedHelpers.findClass("android.view.ViewGroup", classLoader);
            Class<?> callbackType = XposedHelpers.findClass(
                    "kotlin.jvm.functions.Function0", classLoader);
            Class<?> adHelperType = XposedHelpers.findClass(
                    "top.cycdm.cycapp.ad.AdHelper", classLoader);
            XposedHelpers.findAndHookMethod(adHelperType, "q",
                    activityType, viewGroupType, callbackType, new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            Object callback = param.args[2];
                            if (callback != null) {
                                try {
                                    callback.getClass().getMethod("invoke").invoke(callback);
                                } catch (Throwable ignored) {
                                }
                            }
                            return null;
                        }
                    });
        } catch (Throwable ignored) {
        }
    }

    private void hook(ClassLoader classLoader, String className, String methodName,
                      Class<?>[] parameterTypes, Object result) {
        try {
            Class<?> targetClass = XposedHelpers.findClass(className, classLoader);
            XposedHelpers.findAndHookMethod(targetClass, methodName,
                    merge(parameterTypes, XC_MethodReplacement.returnConstant(result)));
        } catch (Throwable ignored) {
        }
    }

    private static Object[] merge(Class<?>[] parameterTypes, Object callback) {
        Object[] parameters = new Object[parameterTypes.length + 1];
        System.arraycopy(parameterTypes, 0, parameters, 0, parameterTypes.length);
        parameters[parameterTypes.length] = callback;
        return parameters;
    }
}
