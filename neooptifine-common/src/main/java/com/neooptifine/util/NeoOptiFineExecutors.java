package com.neooptifine.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class NeoOptiFineExecutors {
    private static final ExecutorService IO_EXECUTOR = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "neooptifine-io");
        thread.setDaemon(true);
        return thread;
    });

    private NeoOptiFineExecutors() {
    }

    public static ExecutorService ioExecutor() {
        return IO_EXECUTOR;
    }
}
