package user.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.Arrays;

public final class BoxColor {
    private static volatile int color = Color.BLACK;
    // Fixed-size histogram avoids thousands of short-lived HashMap entries per capture.
    private static final int[] HISTOGRAM = new int[4096];

    private BoxColor() {}

    /** Samples the cropped Bitmap.createBitmap result, with at most 32 x 32 pixel reads. */
    public static synchronized void sample(Bitmap bitmap) {
        if (bitmap == null) return;

        try {
            if (bitmap.isRecycled()) return;
            final int width = bitmap.getWidth();
            final int height = bitmap.getHeight();
            if (width <= 0 || height <= 0) return;

            Arrays.fill(HISTOGRAM, 0);
            final int sampleWidth = Math.min(32, width);
            final int sampleHeight = Math.min(32, height);

            for (int row = 0; row < sampleHeight; row++) {
                int y = (int) (((long) (row * 2 + 1) * height) / (sampleHeight * 2L));
                for (int col = 0; col < sampleWidth; col++) {
                    int x = (int) (((long) (col * 2 + 1) * width) / (sampleWidth * 2L));
                    int pixel = bitmap.getPixel(x, y);
                    int index = ((Color.red(pixel) >> 4) << 8)
                        | ((Color.green(pixel) >> 4) << 4)
                        | (Color.blue(pixel) >> 4);
                    HISTOGRAM[index]++;
                }
            }

            int bestIndex = 0;
            int bestCount = 0;
            for (int i = 0; i < HISTOGRAM.length; i++) {
                if (HISTOGRAM[i] > bestCount) {
                    bestCount = HISTOGRAM[i];
                    bestIndex = i;
                }
            }
            if (bestCount == 0) return;

            long red = 0;
            long green = 0;
            long blue = 0;
            int count = 0;
            for (int row = 0; row < sampleHeight; row++) {
                int y = (int) (((long) (row * 2 + 1) * height) / (sampleHeight * 2L));
                for (int col = 0; col < sampleWidth; col++) {
                    int x = (int) (((long) (col * 2 + 1) * width) / (sampleWidth * 2L));
                    int pixel = bitmap.getPixel(x, y);
                    int index = ((Color.red(pixel) >> 4) << 8)
                        | ((Color.green(pixel) >> 4) << 4)
                        | (Color.blue(pixel) >> 4);
                    if (index == bestIndex) {
                        red += Color.red(pixel);
                        green += Color.green(pixel);
                        blue += Color.blue(pixel);
                        count++;
                    }
                }
            }
            if (count > 0) {
                color = Color.rgb((int) (red / count), (int) (green / count), (int) (blue / count));
            }
        } catch (RuntimeException ignored) {
            // Sampling is optional and must never abort the screen-capture coroutine.
        }
    }

    /** Applies sampled color and installs the persisted long-press opacity cycle. */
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

            final View targetBox = box;
            final TextView text = (TextView) content;
            final SharedPreferences prefs =
                context.getSharedPreferences("box_color", Context.MODE_PRIVATE);
            paint(targetBox, text, prefs.getInt("opacity", 100));

            text.setOnLongClickListener(view -> {
                try {
                    int current = prefs.getInt("opacity", 100);
                    int next = current == 100 ? 80 : current == 80 ? 60 : current == 60 ? 40 : 100;
                    paint(targetBox, (TextView) view, next);
                    prefs.edit().putInt("opacity", next).apply();
                    return true;
                } catch (RuntimeException ignored) {
                    return false;
                }
            });
        } catch (RuntimeException ignored) {
            // Optional styling must not close the floating translation UI.
        }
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
