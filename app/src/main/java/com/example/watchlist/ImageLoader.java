package com.example.watchlist;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight asynchronous image loader with in-memory LRU caching for movie/series posters.
 */
public final class ImageLoader {

    private static final int MAX_CACHE_KB = (int) (Runtime.getRuntime().maxMemory() / 1024 / 8);
    private static final LruCache<String, Bitmap> MEMORY_CACHE = new LruCache<String, Bitmap>(
            Math.max(4096, MAX_CACHE_KB)) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount() / 1024;
        }
    };

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private ImageLoader() {}

    public static void loadInto(ImageView imageView, String urlString, int placeholderResId) {
        imageView.setTag(urlString);
        if (urlString == null || urlString.trim().isEmpty()) {
            imageView.setImageResource(placeholderResId);
            return;
        }

        Bitmap cached = MEMORY_CACHE.get(urlString);
        if (cached != null && !cached.isRecycled()) {
            imageView.setImageBitmap(cached);
            return;
        }

        imageView.setImageResource(placeholderResId);

        EXECUTOR.execute(() -> {
            Bitmap downloaded = fetchBitmap(urlString);
            if (downloaded != null) {
                MEMORY_CACHE.put(urlString, downloaded);
            }
            MAIN_HANDLER.post(() -> {
                Object currentTag = imageView.getTag();
                if (urlString.equals(currentTag) && downloaded != null) {
                    imageView.setImageBitmap(downloaded);
                }
            });
        });
    }

    private static Bitmap fetchBitmap(String urlString) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(8000);
            conn.setInstanceFollowRedirects(true);
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                try (InputStream is = conn.getInputStream()) {
                    return BitmapFactory.decodeStream(is);
                }
            }
        } catch (Exception ignored) {
            // Fall back to placeholder drawable
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }
}
