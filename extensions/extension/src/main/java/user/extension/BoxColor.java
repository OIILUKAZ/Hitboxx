package user.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.HashMap;

public final class BoxColor {
    private static volatile int color = Color.BLACK;

    private BoxColor() {}

    /** Amostra a cor predominante do bitmap recortado, com limite de 40 x 40 pixels. */
    public static void sample(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;

        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width <= 0 || height <= 0) return;

            int stepX = Math.max(1, (width + 39) / 40);
            int stepY = Math.max(1, (height + 39) / 40);
            HashMap<Integer, int[]> bins = new HashMap<>();
            int[] best = null;

            for (int y = 0; y < height; y += stepY) {
                for (int x = 0; x < width; x += stepX) {
                    int pixel = bitmap.getPixel(x, y);
                    int key = pixel & 0x00F0F0F0;
                    int[] bucket = bins.get(key);
                    if (bucket == null) bins.put(key, bucket = new int[4]);
                    bucket[0]++;
                    bucket[1] += Color.red(pixel);
                    bucket[2] += Color.green(pixel);
                    bucket[3] += Color.blue(pixel);
                    if (best == null || bucket[0] > best[0]) best = bucket;
                }
            }

            if (best != null) {
                color = Color.rgb(
                    best[1] / best[0],
                    best[2] / best[0],
                    best[3] / best[0]
                );
            }
        } catch (RuntimeException ignored) {
            // A sampling failure must not abort the screen-capture coroutine.
        }
    }

    /** Aplica a cor à caixa. O toque longo cicla a opacidade e persiste a escolha. */
    public static void apply(View root) {
        if (root == null) return;

        try {
            Context context = root.getContext();
            View content = find(root, "content");
            if (!(content instanceof TextView)) return;

            View box = find(root, "container");
            if (box == null) {
                ViewParent parent = content.getParent();
                ViewParent grandparent = parent == null ? null : parent.getParent();
                if (grandparent instanceof View) {
                    box = (View) grandparent;
                } else if (parent instanceof View) {
                    box = (View) parent;
                } else {
                    box = root;
                }
            }

            SharedPreferences prefs =
                context.getSharedPreferences("box_color", Context.MODE_PRIVATE);
            TextView text = (TextView) content;
            paint(box, text, prefs.getInt("opacity", 100));

            final View targetBox = box;
            text.setOnLongClickListener(view -> {
                int current = prefs.getInt("opacity", 100);
                int next = current == 100 ? 80 :
                           current == 80 ? 60 :
                           current == 60 ? 40 : 100;
                prefs.edit().putInt("opacity", next).apply();
                paint(targetBox, (TextView) view, next);
                return true;
            });
        } catch (RuntimeException ignored) {
            // The optional appearance patch must not close the floating translation UI.
        }
    }

    private static View find(View root, String name) {
        Context context = root.getContext();
        int id = context.getResources().getIdentifier(
            name, "id", context.getPackageName()
        );
        return id == 0 ? null : root.findViewById(id);
    }

    private static void paint(View box, TextView text, int opacity) {
        int background = color;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.argb(
            opacity * 255 / 100,
            Color.red(background),
            Color.green(background),
            Color.blue(background)
        ));
        drawable.setCornerRadius(
            8 * box.getResources().getDisplayMetrics().density
        );
        box.setBackground(drawable);
        text.setBackground(null);

        double luminance =
            0.299 * Color.red(background) +
            0.587 * Color.green(background) +
            0.114 * Color.blue(background);
        text.setTextColor(luminance > 140 ? Color.BLACK : Color.WHITE);
    }
}
