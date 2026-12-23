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

    /** Guarda a cor mais frequente do recorte capturado. */
    public static void sample(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;
        HashMap<Integer, int[]> bins = new HashMap<>();
        int[] best = null;
        int stepX = Math.max(1, bitmap.getWidth() / 60);
        int stepY = Math.max(1, bitmap.getHeight() / 60);

        for (int y = 0; y < bitmap.getHeight(); y += stepY) {
            for (int x = 0; x < bitmap.getWidth(); x += stepX) {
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
            color = Color.rgb(best[1] / best[0], best[2] / best[0], best[3] / best[0]);
        }
    }

    /** Aplica a cor e alterna a opacidade por toque longo, salvando a escolha. */
    public static void apply(View root) {
        if (root == null) return;
        View content = find(root, "content");
        if (!(content instanceof TextView)) return;

        View foundBox = find(root, "container");
        ViewParent parent = content.getParent();
        final View box = foundBox != null
            ? foundBox
            : (parent instanceof View ? (View) parent : root);

        Context context = root.getContext();
        SharedPreferences prefs = context.getSharedPreferences("box_color", Context.MODE_PRIVATE);
        TextView text = (TextView) content;
        paint(box, text, prefs.getInt("opacity", 100));

        text.setOnLongClickListener(view -> {
            int next = prefs.getInt("opacity", 100) - 20;
            if (next < 40) next = 100;
            prefs.edit().putInt("opacity", next).apply();
            paint(box, (TextView) view, next);
            return true;
        });
    }

    private static View find(View root, String name) {
        Context context = root.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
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
        drawable.setCornerRadius(8 * box.getResources().getDisplayMetrics().density);
        box.setBackground(drawable);
        text.setBackground(null);

        double luminance = 0.299 * Color.red(background)
            + 0.587 * Color.green(background)
            + 0.114 * Color.blue(background);
        text.setTextColor(luminance > 140 ? Color.BLACK : Color.WHITE);
    }
}
