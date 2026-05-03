package mod.hey.studios.lib.code_editor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.Layout;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatEditText;

/**
 * A lightweight Code Editor with syntax highlighting, auto indentation, word wrap and lines.
 *
 * @author Hey! Studios DEV - 28.07.2020
 */

public class CodeEditorEditText extends AppCompatEditText {

    private static final int HIGHLIGHTER_COLOR = 0xffefefef;
    private static final boolean LINES = true;
    private final boolean lineHighlightEnabled = true;
    private final Context context;
    private Rect lineBounds;
    private Paint highlightPaint;
    private Rect rect;
    private Paint paint;
    private int lastLineNumberPadding = -1;

    public CodeEditorEditText(Context context) {
        super(context);
        this.context = context;
        initialize();
    }

    public CodeEditorEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        initialize();
    }

    public CodeEditorEditText(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.context = context;
        initialize();
    }

    private void initialize() {
        //  setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/droid_sans_mono.ttf"), 0);

        lineBounds = new Rect();
        highlightPaint = new Paint();
        highlightPaint.setColor(HIGHLIGHTER_COLOR);


        rect = new Rect();
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.GRAY);

        float scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        paint.setTextSize(getRealTextSize() - scaledDensity * 1.2f);

        paint.setTypeface(Typeface.MONOSPACE);
    }

    @Override
    public float getTextSize() {
        if (context == null) {
            return super.getTextSize();
        }

        float scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        return super.getTextSize() / scaledDensity;
    }

    @Override
    public void setTextSize(float size) {
        super.setTextSize(size);

        if (context == null || paint == null) {
            return;
        }

        float scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        paint.setTextSize(getRealTextSize() - scaledDensity * 2);
    }

    public float getRealTextSize() {
        return super.getTextSize();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Layout layout = getLayout();
        if (layout == null) {
            super.onDraw(canvas);
            return;
        }

        if (lineHighlightEnabled) {
            int lineNumber = layout.getLineForOffset(getSelectionStart());
            getLineBounds(lineNumber, lineBounds);

            canvas.drawRect(lineBounds, highlightPaint);
        }

        if (LINES) {
            int firstVisibleLine = Math.max(0, layout.getLineForVertical(getScrollY()));
            int lastVisibleLine = Math.min(getLineCount() - 1,
                    layout.getLineForVertical(getScrollY() + getHeight()));
            int lineNumber = countLogicalLineNumber(layout.getLineStart(firstVisibleLine));
            int baseline;

            for (int i = firstVisibleLine; i <= lastVisibleLine; ++i) {
                int lineStart = layout.getLineStart(i);
                baseline = getLineBounds(i, null);
                if (i == 0 || lineStart == 0 || getText().charAt(lineStart - 1) == '\n') {
                    canvas.drawText("" + lineNumber, rect.left + 10, baseline, paint);
                    ++lineNumber;
                }
            }

            int lineCount = getLineCount();
            int targetPadding;
            if (lineCount < 100) {
                targetPadding = 80;
            } else if (lineCount < 1000) {
                targetPadding = 90;
            } else if (lineCount < 10000) {
                targetPadding = 100;
            } else if (lineCount < 100000) {
                targetPadding = 110;
            } else {
                targetPadding = 120;
            }

            if (targetPadding != lastLineNumberPadding) {
                setPadding(targetPadding, getPaddingTop(), getPaddingRight(), getPaddingBottom());
                lastLineNumberPadding = targetPadding;
            }
        }

        super.onDraw(canvas);
    }

    private int countLogicalLineNumber(int offset) {
        int lineNumber = 1;
        CharSequence text = getText();
        int max = Math.min(offset, text.length());
        for (int i = 0; i < max; i++) {
            if (text.charAt(i) == '\n') {
                lineNumber++;
            }
        }
        return lineNumber;
    }

    public void setLineHighlightColor(int color) {
        highlightPaint.setColor(color);
        if (lineHighlightEnabled) {
            invalidate();
        }
    }

    public void setLineNumbersColor(int color) {
        paint.setColor(color);
        if (LINES) {
            invalidate();
        }
    }
}
