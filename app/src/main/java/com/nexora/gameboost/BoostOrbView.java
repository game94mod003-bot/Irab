package com.nexora.gameboost;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** A compact, lifecycle-aware animated readiness orb for the Game Booster dashboard. */
public final class BoostOrbView extends View {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private ValueAnimator rotationAnimator;
    private ValueAnimator ambientPulseAnimator;
    private ValueAnimator boostPulseAnimator;
    private ValueAnimator scoreAnimator;
    private float rotation;
    private float pulse = 1f;
    private float animatedScore = 0f;
    private int score;
    private int accent = 0xff55e6c1;

    public BoostOrbView(Context context) {
        super(context);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(0x263c5269);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        ringPaint.setColor(0x557b8aa5);
        corePaint.setStyle(Paint.Style.FILL);
        corePaint.setColor(0xff101a2a);
        scorePaint.setColor(0xffffffff);
        scorePaint.setTextAlign(Paint.Align.CENTER);
        scorePaint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        labelPaint.setColor(0xff9eacc2);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        setReadinessScore(0, false);
    }

    public void setAccentColor(int color) {
        accent = color;
        progressPaint.setColor(color);
        invalidate();
    }

    public void setReadinessScore(int value, boolean animate) {
        score = Math.max(0, Math.min(100, value));
        if (scoreAnimator != null) scoreAnimator.cancel();
        if (animate && isAttachedToWindow()) {
            scoreAnimator = ValueAnimator.ofFloat(animatedScore, score);
            scoreAnimator.setDuration(650L);
            scoreAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator());
            scoreAnimator.addUpdateListener(animation -> {
                animatedScore = (float) animation.getAnimatedValue();
                invalidate();
            });
            scoreAnimator.start();
        } else {
            animatedScore = score;
            invalidate();
        }
    }

    public void playBoostPulse() {
        if (boostPulseAnimator != null) boostPulseAnimator.cancel();
        boostPulseAnimator = ValueAnimator.ofFloat(1f, 1.12f, 1f);
        boostPulseAnimator.setDuration(620L);
        boostPulseAnimator.setRepeatCount(1);
        boostPulseAnimator.addUpdateListener(animation -> {
            pulse = (float) animation.getAnimatedValue();
            invalidate();
        });
        boostPulseAnimator.start();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAmbientAnimations();
    }

    @Override protected void onDetachedFromWindow() {
        stopAnimations();
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == View.VISIBLE && isAttachedToWindow()) startAmbientAnimations();
        else stopAnimations();
    }

    private void startAmbientAnimations() {
        if (rotationAnimator == null) {
            rotationAnimator = ValueAnimator.ofFloat(0f, 360f);
            rotationAnimator.setDuration(12000L);
            rotationAnimator.setRepeatCount(ValueAnimator.INFINITE);
            rotationAnimator.setInterpolator(new LinearInterpolator());
            rotationAnimator.addUpdateListener(animation -> {
                rotation = (float) animation.getAnimatedValue();
                invalidate();
            });
        }
        if (!rotationAnimator.isStarted()) rotationAnimator.start();

        if (ambientPulseAnimator == null) {
            ambientPulseAnimator = ValueAnimator.ofFloat(0.985f, 1.025f);
            ambientPulseAnimator.setDuration(1800L);
            ambientPulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
            ambientPulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
            ambientPulseAnimator.addUpdateListener(animation -> {
                if (boostPulseAnimator == null || !boostPulseAnimator.isRunning()) {
                    pulse = (float) animation.getAnimatedValue();
                }
                invalidate();
            });
        }
        if (!ambientPulseAnimator.isStarted()) ambientPulseAnimator.start();
    }

    private void stopAnimations() {
        if (rotationAnimator != null) rotationAnimator.cancel();
        if (ambientPulseAnimator != null) ambientPulseAnimator.cancel();
        if (boostPulseAnimator != null) boostPulseAnimator.cancel();
        if (scoreAnimator != null) scoreAnimator.cancel();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float density = getResources().getDisplayMetrics().density;
        float outer = Math.min(getWidth(), getHeight()) * 0.43f;
        float stroke = Math.max(3f, 7f * density);
        trackPaint.setStrokeWidth(stroke);
        progressPaint.setStrokeWidth(stroke);
        ringPaint.setStrokeWidth(Math.max(1f, density));

        canvas.save();
        canvas.scale(pulse, pulse, cx, cy);
        canvas.drawCircle(cx, cy, outer, trackPaint);
        arcBounds.set(cx - outer, cy - outer, cx + outer, cy + outer);
        canvas.drawArc(arcBounds, -90f, animatedScore * 3.6f, false, progressPaint);

        canvas.save();
        canvas.rotate(rotation, cx, cy);
        float orbit = outer - 11f * density;
        canvas.drawCircle(cx, cy, orbit, ringPaint);
        canvas.drawCircle(cx, cy - orbit, 3.2f * density, progressPaint);
        canvas.drawCircle(cx + orbit, cy, 2.1f * density, ringPaint);
        canvas.restore();

        canvas.drawCircle(cx, cy, outer - 19f * density, corePaint);
        scorePaint.setTextSize(33f * density);
        canvas.drawText(String.valueOf(Math.round(animatedScore)), cx, cy + 5f * density, scorePaint);
        labelPaint.setTextSize(10.5f * density);
        canvas.drawText("آمادگی دستگاه", cx, cy + 25f * density, labelPaint);
        canvas.restore();
    }
}
