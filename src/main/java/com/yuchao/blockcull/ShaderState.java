package com.yuchao.blockcull;

import java.lang.reflect.Method;

/** Lazily resolves the Iris/Oculus shader state without a hard dependency. */
public final class ShaderState {

    private static volatile boolean resolved;
    private static volatile Object irisApi;
    private static volatile Method isShaderPackInUse;
    private static volatile Method isRenderingShadowPass;

    private ShaderState() {
    }

    public static boolean shaderPackActive() {
        if (!resolved) {
            resolve();
        }
        return invoke(isShaderPackInUse);
    }

    /** True when Iris/Oculus is drawing the shadow map (rendering from the light's camera). */
    public static boolean shadowPass() {
        if (!resolved) {
            resolve();
        }
        return invoke(isRenderingShadowPass);
    }

    private static boolean invoke(Method method) {
        try {
            Object instance = irisApi;
            if (method == null || instance == null) {
                return false;
            }
            Object result = method.invoke(instance);
            return result instanceof Boolean && (Boolean) result;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized void resolve() {
        if (resolved) {
            return;
        }
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            irisApi = api.getMethod("getInstance").invoke(null);
            isShaderPackInUse = api.getMethod("isShaderPackInUse");
            try {
                isRenderingShadowPass = api.getMethod("isRenderingShadowPass");
            } catch (Throwable ignored) {
                isRenderingShadowPass = null;
            }
        } catch (Throwable ignored) {
            irisApi = null;
            isShaderPackInUse = null;
            isRenderingShadowPass = null;
        } finally {
            resolved = true;
        }
    }
}
