package org.phonedive.android;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/**
 * Expressive animated AI companion orb inspired by flagship voice-first AI phones.
 * Original luminous glass avatar with distinct idle / listening / thinking / operating / speaking states.
 * Audio waveforms always reflect real input/output PCM envelopes.
 */
final class AssistantOrb extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF arcRect = new RectF();
    private final long origin = SystemClock.uptimeMillis();
    private final boolean heroMode;
    private float smoothLevel;

    AssistantOrb(Context context) {
        this(context, false);
    }

    AssistantOrb(Context context, boolean heroMode) {
        super(context);
        this.heroMode = heroMode;
        setSoundEffectsEnabled(false);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f, cy = h / 2f;
        float base = Math.min(w, h);
        float coreR = heroMode ? base * 0.28f : base * 0.31f;

        long now = SystemClock.elapsedRealtime();
        boolean speaking = Runner.speaking;
        boolean listening = Runner.listening && !Runner.wakeStandby;
        boolean standby = Runner.listening && Runner.wakeStandby;
        boolean running = Runner.running;
        boolean handoff = "question".equals(Runner.answerKind) && !running;

        float rawLevel = speaking && now - Runner.outputAt < 220 ? Runner.outputLevel :
            listening && Runner.voiceReady && now - Runner.audioAt < 180 ? Runner.audioLevel : 0f;
        smoothLevel += (rawLevel - smoothLevel) * 0.42f;

        float t = (SystemClock.uptimeMillis() - origin) / 1000f;
        float breath = (float) (0.5 + 0.5 * Math.sin(t * (running ? 3.8 : speaking ? 5.2 : 1.7)));

        // Palette per state
        int c1, c2, c3, glowColor;
        if (speaking) {
            c1 = 0xffa78bfa; c2 = 0xff5b8eff; c3 = 0xff3b2f8f; glowColor = 0xff818cf8;
        } else if (listening) {
            c1 = 0xff34e5c8; c2 = 0xff38bdf8; c3 = 0xff0d4f6e; glowColor = 0xff22d3ee;
        } else if (handoff) {
            c1 = 0xfffbbf24; c2 = 0xfff59e0b; c3 = 0xff7c2d12; glowColor = 0xfff59e0b;
        } else if (running) {
            c1 = 0xff60a5fa; c2 = 0xff818cf8; c3 = 0xff1e3a8a; glowColor = 0xff38bdf8;
        } else if (standby) {
            c1 = 0xff5eead4; c2 = 0xff60a5fa; c3 = 0xff1e3a5f; glowColor = 0xff38bdf8;
        } else {
            c1 = 0xff7dd3fc; c2 = 0xff818cf8; c3 = 0xff253b6e; glowColor = 0xff60a5fa;
        }

        float scale = 1f + breath * (running ? 0.06f : 0.03f) + smoothLevel * 0.14f;
        float r = coreR * scale;

        // 1. Ambient outer glow halo
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(cx, cy, r * 1.75f,
            new int[]{(glowColor & 0x00ffffff) | 0x66000000, (glowColor & 0x00ffffff) | 0x1a000000, 0x00000000},
            new float[]{0.35f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r * 1.75f, paint);
        paint.setShader(null);

        // 2. Acoustic pulse rings when listening/speaking/operating
        if (speaking || listening || running) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(glowColor);
            paint.setStrokeWidth(Math.max(1.2f, base * 0.022f));
            float waveR = r * (1.18f + (t * 0.9f) % 0.55f);
            float waveA = 1f - ((t * 0.9f) % 0.55f) / 0.55f;
            paint.setAlpha(Math.round((speaking || listening ? 150 : 90) * waveA * (0.65f + smoothLevel * 0.7f)));
            c.drawCircle(cx, cy, waveR, paint);
            paint.setAlpha(255);
        }

        // 3. Rotating iridescent energy ring when operating or thinking
        if (running || speaking || listening) {
            arcRect.set(cx - r * 1.18f, cy - r * 1.18f, cx + r * 1.18f, cy + r * 1.18f);
            SweepGradient ringShader = new SweepGradient(cx, cy, new int[]{0x00ffffff, c1, c2, 0x00ffffff}, null);
            matrix.setRotate(t * (running ? 210f : 110f), cx, cy);
            ringShader.setLocalMatrix(matrix);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(2f, base * 0.042f));
            paint.setShader(ringShader);
            c.drawArc(arcRect, 0, 360, false, paint);
            paint.setShader(null);
        }

        // 4. Luminous 3D glass sphere body
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(cx - r * 0.28f, cy - r * 0.30f, r * 1.38f,
            new int[]{c1, c2, c3}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, paint);
        paint.setShader(null);

        // Specular highlight arc
        paint.setShader(new LinearGradient(cx, cy - r, cx, cy,
            new int[]{0x99ffffff, 0x00ffffff}, null, Shader.TileMode.CLAMP));
        c.drawOval(cx - r * 0.62f, cy - r * 0.86f, cx + r * 0.62f, cy - r * 0.14f, paint);
        paint.setShader(null);

        // 5. Friendly expressive face OR real PCM waveform bars inside sphere
        if (speaking || (listening && smoothLevel > 0.05f)) {
            paint.setColor(0xf2ffffff);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(2f, r * 0.14f));
            for (int i = -2; i <= 2; i++) {
                float shape = 1f - Math.abs(i) * 0.20f;
                float amp = (0.18f + Math.min(1f, smoothLevel) * 0.92f) * shape;
                float barH = r * amp;
                float bx = cx + i * r * 0.28f;
                c.drawLine(bx, cy - barH / 2f, bx, cy + barH / 2f, paint);
            }
        } else {
            // Subtle expressive glowing eyes that gently drift while operating
            float lookX = running ? (float) Math.sin(t * 2.2) * r * 0.10f : 0f;
            float lookY = running ? (float) Math.cos(t * 1.7) * r * 0.06f : -r * 0.02f;
            boolean blink = !running && (t % 4.6f) > 4.46f;
            paint.setColor(0xf5ffffff);
            paint.setStyle(Paint.Style.FILL);
            float eyeOffsetX = r * 0.29f;
            float eyeW = r * 0.14f;
            float eyeH = blink ? r * 0.04f : r * (listening ? 0.28f : 0.22f);
            RectF leftEye = new RectF(cx - eyeOffsetX + lookX - eyeW, cy + lookY - eyeH, cx - eyeOffsetX + lookX + eyeW, cy + lookY + eyeH);
            RectF rightEye = new RectF(cx + eyeOffsetX + lookX - eyeW, cy + lookY - eyeH, cx + eyeOffsetX + lookX + eyeW, cy + lookY + eyeH);
            c.drawRoundRect(leftEye, eyeW, eyeW, paint);
            c.drawRoundRect(rightEye, eyeW, eyeW, paint);
        }

        // Keep smooth 30fps animation while active or in hero view
        if (heroMode || running || speaking || listening || standby || handoff) {
            postInvalidateDelayed(heroMode ? 33 : 36);
        }
    }
}
