package com.agrofish.app.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.agrofish.app.AgroFishApp;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pembantu eksekusi di thread latar (untuk akses database) dengan hasil dikembalikan ke UI thread.
 * Memakai satu thread berurutan sehingga operasi database tidak saling bertabrakan.
 */
public final class Async {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Async() {}

    public interface Work<T> {
        T run() throws Exception;
    }

    public interface Done<T> {
        void done(T result);
    }

    public static <T> void run(Work<T> work, Done<T> done) {
        EXECUTOR.execute(() -> {
            try {
                final T result = work.run();
                if (done != null) {
                    MAIN.post(() -> done.done(result));
                }
            } catch (Exception e) {
                Log.e("AgroFish", "Operasi database gagal", e);
                MAIN.post(() -> Toast.makeText(AgroFishApp.ctx(),
                        "Terjadi kesalahan: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
