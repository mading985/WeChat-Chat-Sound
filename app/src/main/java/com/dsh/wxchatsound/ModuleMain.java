package com.dsh.wxchatsound;

import android.app.ActivityManager;
import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.os.PowerManager;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;

public class ModuleMain extends XposedModule {
    private static final String TAG = "Hos4WxChat";
    private static final String PKG = "com.tencent.mm";

    private static volatile String processName = "";
    private static volatile boolean attachHooked = false;
    private static volatile String currentChat = "";
    private static volatile WeakReference<Object> footerRef = null;
    private static volatile Context appCtx = null;
    private static volatile Context footerCtx = null;
    private static volatile long lastPlayAt = 0;
    private static volatile String lastKey = "";
    private static final Set<Integer> OK_TYPES = new HashSet<Integer>();
    private static final Set<ClassLoader> HOOKED_LOADERS =
            Collections.newSetFromMap(new IdentityHashMap<ClassLoader, Boolean>());

    static {
        OK_TYPES.add(1);   // text
        OK_TYPES.add(3);   // image
        OK_TYPES.add(34);  // voice
        OK_TYPES.add(42);  // card
        OK_TYPES.add(43);  // video
        OK_TYPES.add(47);  // emoji
        OK_TYPES.add(48);  // location
        OK_TYPES.add(49);  // app message
        OK_TYPES.add(62);  // short video
    }

    @Override
    public void onModuleLoaded(XposedModuleInterface.ModuleLoadedParam param) {
        processName = param.getProcessName();
        log(4, TAG, "module loaded in " + processName);
    }

    @Override
    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam param) {
        maybeInstall(param.getPackageName(), param.getDefaultClassLoader(), "loaded");
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        maybeInstall(param.getPackageName(), param.getClassLoader(), "ready");
    }

    private void maybeInstall(String pkg, ClassLoader cl, String phase) {
        try {
            if (!PKG.equals(pkg)) return;
            String proc = processName;
            // Main process is com.tencent.mm; also allow :tools etc. in case the UI runs there.
            if (proc != null && !proc.isEmpty() && !PKG.equals(proc) && !proc.startsWith(PKG + ":")) return;
            if (cl == null) {
                log(5, TAG, "null classloader in " + phase);
                return;
            }
            synchronized (HOOKED_LOADERS) {
                if (HOOKED_LOADERS.contains(cl)) return;
                HOOKED_LOADERS.add(cl);
            }
            installHooks(cl);
            log(4, TAG, "hooks installed (" + phase + ") proc=" + proc
                    + " loader=" + cl.getClass().getName());
        } catch (Throwable t) {
            log(6, TAG, "maybeInstall failed in " + phase, t);
        }
    }

    private void installHooks(ClassLoader cl) {
        if (!attachHooked) {
            attachHooked = true;
            hookApplicationAttach();
        }
        hookChatFooter(cl);
        hookDatabase(cl, "com.tencent.wcdb.database.SQLiteDatabase");
        hookDatabase(cl, "com.tencent.wcdb.compat.SQLiteDatabase");
    }

    private void hookApplicationAttach() {
        try {
            Method m = Application.class.getDeclaredMethod("attach", Context.class);
            hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE).intercept(new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        Object c = chain.getArg(0);
                        if (c instanceof Context) {
                            appCtx = appContext((Context) c);
                            log(4, TAG, "captured application context");
                        }
                    } catch (Throwable ignored) {}
                    return chain.proceed();
                }
            });
            log(4, TAG, "hooked Application.attach");
        } catch (Throwable t) {
            log(5, TAG, "hook Application.attach failed", t);
        }
    }

    private void hookChatFooter(ClassLoader cl) {
        try {
            Class<?> cls = Class.forName("com.tencent.mm.pluginsdk.ui.chat.ChatFooter", false, cl);
            Method target = findMethod(cls, "setUserName", String.class);
            if (target == null) {
                log(5, TAG, "ChatFooter.setUserName not found");
                return;
            }
            hook(target).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE).intercept(new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object r = chain.proceed();
                    try {
                        Object arg = chain.getArg(0);
                        if (arg instanceof String) {
                            String s = (String) arg;
                            if (!s.isEmpty()) currentChat = s;
                        }
                        Object self = chain.getThisObject();
                        if (self instanceof View) {
                            Context c = ((View) self).getContext();
                            if (c != null) footerCtx = appContext(c);
                        }
                        footerRef = new WeakReference<Object>(self);
                        log(4, TAG, "ChatFooter.setUserName currentChat=" + currentChat);
                    } catch (Throwable ignored) {}
                    return r;
                }
            });
            log(4, TAG, "hooked ChatFooter.setUserName");
        } catch (Throwable t) {
            log(5, TAG, "hook ChatFooter failed", t);
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        try {
            for (Method m : cls.getMethods()) {
                if (name.equals(m.getName()) && sameParams(m, params)) return m;
            }
        } catch (Throwable ignored) {}
        try {
            for (Method m : cls.getDeclaredMethods()) {
                if (name.equals(m.getName()) && sameParams(m, params)) return m;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean sameParams(Method m, Class<?>[] params) {
        Class<?>[] actual = m.getParameterTypes();
        if (actual.length != params.length) return false;
        for (int i = 0; i < params.length; i++) {
            if (actual[i] != params[i]) return false;
        }
        return true;
    }

    private void hookDatabase(ClassLoader cl, String className) {
        try {
            Class<?> cls = Class.forName(className, false, cl);
            Method target = findMethod(cls, "insertWithOnConflict",
                    String.class, String.class, ContentValues.class, int.class);
            if (target == null) {
                log(5, TAG, "insertWithOnConflict not found in " + className);
                return;
            }
            hook(target).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE).intercept(new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object result = chain.proceed();
                    try {
                        if (result instanceof Long && ((Long) result).longValue() == -1L) return result;
                        handleInsert(chain);
                    } catch (Throwable ignored) {}
                    return result;
                }
            });
            log(4, TAG, "hooked " + className + ".insertWithOnConflict");
        } catch (Throwable t) {
            log(5, TAG, "hook db " + className + " failed", t);
        }
    }

    private void handleInsert(XposedInterface.Chain chain) {
        Object t = chain.getArg(0);
        if (!(t instanceof String) || !"message".equals(t)) return;
        Object v = chain.getArg(2);
        if (!(v instanceof ContentValues)) return;
        ContentValues cv = (ContentValues) v;

        int type = getInt(cv, "type", -1);
        if (!OK_TYPES.contains(Integer.valueOf(type))) return;
        int isSend = getInt(cv, "isSend", 0);

        String talker = cv.getAsString("talker");
        if (talker == null || talker.isEmpty()) return;
        String chat = currentChat;
        if (chat == null || !chat.equals(talker)) {
            log(5, TAG, "skip talker mismatch: talker=" + talker + " chat=" + chat
                    + " type=" + type + " isSend=" + isSend);
            return;
        }

        long ct = getLong(cv, "createTime", 0L);
        if (ct > 10000000000L) ct = ct / 1000L; // tolerate millisecond timestamps
        if (ct > 0) {
            long now = System.currentTimeMillis() / 1000L;
            if (Math.abs(now - ct) > 15L) {
                log(5, TAG, "skip old message: ct=" + ct + " now=" + now);
                return;
            }
        }

        String problem = visibilityProblem();
        if (problem != null) {
            log(5, TAG, "skip not visible: " + problem);
            return;
        }

        String content = cv.getAsString("content");
        String key = talker + "|" + type + "|" + isSend + "|" + ct + "|" + (content != null ? content.hashCode() : 0);
        long nowMs = System.currentTimeMillis();
        if (key.equals(lastKey) || nowMs - lastPlayAt < 500L) {
            lastKey = key;
            log(4, TAG, "skip duplicate/rate-limit: " + key);
            return;
        }
        lastKey = key;
        lastPlayAt = nowMs;

        final boolean sent = isSend != 0;
        final Context ctx = getAppCtx();
        if (ctx == null) {
            log(5, TAG, "cannot play: context=null (footer=" + (footerCtx != null)
                    + " app=" + (appCtx != null) + ")");
            return;
        }
        log(4, TAG, "play sound for " + talker + " type=" + type + " isSend=" + isSend
                + " ctx=" + contextSource());
        try {
            SoundPlayer.Result cb = new SoundPlayer.Result() {
                @Override public void done(boolean ok, String message) {
                    if (ok) log(4, TAG, "sound played sent=" + sent + " " + message);
                    else log(5, TAG, "sound FAILED sent=" + sent + " " + message);
                }
            };
            if (sent) SoundPlayer.playSent(ctx, cb);
            else SoundPlayer.playReceived(ctx, cb);
        } catch (Throwable ex) {
            log(6, TAG, "play sound threw", ex);
        }
    }

    private String visibilityProblem() {
        try {
            Object f = footerRef != null ? footerRef.get() : null;
            if (!(f instanceof View)) return "footer=null";
            View v = (View) f;
            if (!v.isAttachedToWindow()) return "footer detached";
            if (!v.isShown()) return "footer hidden";
            if (v.getWindowVisibility() != View.VISIBLE) return "window hidden";
        } catch (Throwable t) {
            return "footer check threw: " + t;
        }
        try {
            ActivityManager.RunningAppProcessInfo info = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(info);
            if (info.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE) {
                return "process importance=" + info.importance;
            }
        } catch (Throwable ignored) {}
        try {
            Context ctx = getAppCtx();
            if (ctx != null) {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                if (pm != null && !pm.isInteractive()) return "screen off";
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Context appContext(Context c) {
        try {
            Context a = c.getApplicationContext();
            return a != null ? a : c;
        } catch (Throwable ignored) {
            return c;
        }
    }

    private static Context getAppCtx() {
        Context c = footerCtx;
        if (c != null) return c;
        c = appCtx;
        if (c != null) return c;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getDeclaredMethod("currentApplication");
            Object app = m.invoke(null);
            if (app instanceof Context) {
                appCtx = (Context) app;
                return appCtx;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String contextSource() {
        if (footerCtx != null) return "footer";
        if (appCtx != null) return "application";
        return "none";
    }

    private static int getInt(ContentValues cv, String key, int def) {
        try {
            Integer i = cv.getAsInteger(key);
            if (i != null) return i.intValue();
        } catch (Throwable ignored) {}
        try {
            Long l = cv.getAsLong(key);
            if (l != null) return l.intValue();
        } catch (Throwable ignored) {}
        try {
            String s = cv.getAsString(key);
            if (s != null) return Integer.parseInt(s.trim());
        } catch (Throwable ignored) {}
        return def;
    }

    private static long getLong(ContentValues cv, String key, long def) {
        try {
            Long l = cv.getAsLong(key);
            if (l != null) return l.longValue();
        } catch (Throwable ignored) {}
        try {
            Integer i = cv.getAsInteger(key);
            if (i != null) return i.longValue();
        } catch (Throwable ignored) {}
        try {
            String s = cv.getAsString(key);
            if (s != null) return Long.parseLong(s.trim());
        } catch (Throwable ignored) {}
        return def;
    }
}
