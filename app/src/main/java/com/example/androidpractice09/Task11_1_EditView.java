package com.example.androidpractice09;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import java.util.LinkedList;

public class Task11_1_EditView extends View {
    private Bitmap currentBitmap;
    private final Paint paint = new Paint();
    private final PointF last = new PointF();
    private float scale = 1.0f;
    private float dx = 0f;
    private float dy = 0f;
    private ScaleGestureDetector scaleDetector;
    private float scaleFactor = 1.0f;
    private final LinkedList<Bitmap> history = new LinkedList<>();
    private final LinkedList<Bitmap> redoStack = new LinkedList<>();

    public Task11_1_EditView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
        setFocusable(true);
    }

    public void setImageBitmap(Bitmap bitmap) {
        if (bitmap == null) return;
        currentBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        scale = 1.0f;
        scaleFactor = 1.0f;
        dx = 0f;
        dy = 0f;
        saveHistory();
        invalidate();
    }

    public void saveHistory() {
        if (currentBitmap != null) {
            history.add(currentBitmap.copy(Bitmap.Config.ARGB_8888, true));
            redoStack.clear();
        }
    }

    public void undo() {
        if (history.size() > 1) {
            redoStack.add(history.removeLast());
            currentBitmap = history.getLast();
            invalidate();
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Bitmap b = redoStack.removeLast();
            history.add(b);
            currentBitmap = b;
            invalidate();
        }
    }

    public Bitmap getCurrentBitmap() {
        return currentBitmap;
    }

    public void rotate(int degrees) {
        if (currentBitmap == null) return;
        Matrix m = new Matrix();
        m.postRotate(degrees);
        currentBitmap = Bitmap.createBitmap(currentBitmap, 0, 0, currentBitmap.getWidth(), currentBitmap.getHeight(), m, true);
        saveHistory();
        invalidate();
    }

    public void crop(int w, int h) {
        if (currentBitmap == null) return;
        int nw = Math.min(currentBitmap.getWidth(), w);
        int nh = Math.min(currentBitmap.getHeight(), h);
        currentBitmap = Bitmap.createBitmap(currentBitmap, 0, 0, nw, nh);
        saveHistory();
        invalidate();
    }

    public void toGray() {
        if (currentBitmap == null) return;
        Bitmap grayBitmap = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(grayBitmap);
        Paint paint = new Paint();
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0);
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(colorMatrix);
        paint.setColorFilter(filter);
        canvas.drawBitmap(currentBitmap, 0, 0, paint);
        currentBitmap = grayBitmap;
        saveHistory();
        invalidate();
    }

    public void toSepia() {
        if (currentBitmap == null) return;
        Bitmap sepiaBitmap = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(sepiaBitmap);
        Paint paint = new Paint();
        ColorMatrix colorMatrix = new ColorMatrix(new float[]{
                0.393f, 0.769f, 0.189f, 0, 0,
                0.349f, 0.686f, 0.168f, 0, 0,
                0.272f, 0.534f, 0.131f, 0, 0,
                0, 0, 0, 1, 0
        });
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(colorMatrix);
        paint.setColorFilter(filter);
        canvas.drawBitmap(currentBitmap, 0, 0, paint);
        currentBitmap = sepiaBitmap;
        saveHistory();
        invalidate();
    }

    public void blur() {
        if (currentBitmap == null) return;
        Bitmap b = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint();
        p.setMaskFilter(new android.graphics.BlurMaskFilter(15, android.graphics.BlurMaskFilter.Blur.NORMAL));
        c.drawBitmap(currentBitmap, 0, 0, p);
        currentBitmap = b;
        saveHistory();
        invalidate();
    }

    public void sharpen() {
        if (currentBitmap == null) return;
        Bitmap sharpenBitmap = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(sharpenBitmap);
        Paint paint = new Paint();
        ColorMatrix colorMatrix = new ColorMatrix(new float[]{
                2f, 0, 0, 0, -1,
                0, 2f, 0, 0, -1,
                0, 0, 2f, 0, -1,
                0, 0, 0, 1, 0
        });
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(colorMatrix);
        paint.setColorFilter(filter);
        canvas.drawBitmap(currentBitmap, 0, 0, paint);
        currentBitmap = sharpenBitmap;
        saveHistory();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (currentBitmap == null) {
            Paint textPaint = new Paint();
            textPaint.setColor(Color.GRAY);
            textPaint.setTextSize(40);
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("请点击\"选图\"按钮选择图片", getWidth() / 2, getHeight() / 2, textPaint);
            return;
        }
        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
        canvas.drawBitmap(currentBitmap, 0, 0, null);
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (currentBitmap == null) return false;
        scaleDetector.onTouchEvent(event);
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                last.set(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                dx += x - last.x;
                dy += y - last.y;
                last.set(x, y);
                invalidate();
                break;
        }
        return true;
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();
            scaleFactor = Math.max(0.5f, Math.min(scaleFactor, 3.0f));
            scale = scaleFactor;
            invalidate();
            return true;
        }
    }
}