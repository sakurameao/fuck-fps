package com.yuchao.blockcull;

import java.lang.reflect.Method;

/** Lazily resolves the Iris/Oculus "shader pack in use" flag without a hard dependency. */
public final class ShaderState {

    private static volatile boolean resolved;
    private static volatile Object irisApi;
    private static volatile Method isShaderPackInUse;

    private ShaderState() {
    }

    public static boolean shaderPackActive() {
        try {
            if (!resolved) {
                resolve();
            }
            Method method = isShaderPackInUse;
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
            Object instance = api.getMethod("getInstance").invoke(null);
            Method method = api.getMethod("isShaderPackInUse");
            irisApi = instance;
            isShaderPackInUse = method;
        } catch (Throwable ignored) {
            irisApi = null;
            isShaderPackInUse = null;
        } finally {
            resolved = true;
        }
    }
}
