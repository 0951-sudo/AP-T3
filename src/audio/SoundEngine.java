package audio;

import javax.sound.sampled.*;

// =========================================================
// 0. 효과음 합성기 (외부 wav 파일 없이 Java 기본 사운드 API 사용)
// =========================================================
public class SoundEngine {
    private static boolean muted = false;

    public static boolean isMuted() {
        return muted;
    }

    public static void toggleMute() {
        muted = !muted;
    }

    public static void playJump() {
        playToneAsync(440, 680, 75, 0.25);
    }

    public static void playBreak() {
        playToneAsync(260, 120, 95, 0.28);
    }

    public static void playStageClear() {
        if (muted) return;
        Thread t = new Thread(() -> {
            double[] notes = {523.25, 659.25, 783.99, 1046.5};
            for (double freq : notes) {
                playToneSync(freq, freq * 1.04, 110, 0.30);
            }
        }, "StageClearFanfareThread");
        t.setDaemon(true);
        t.start();
    }

    public static void playDisguiseToggle(boolean toWork) {
        if (toWork) {
            playToneAsync(620, 380, 70, 0.25);
        } else {
            playToneAsync(380, 640, 70, 0.25);
        }
    }

    public static void playWarningTick() {
        playToneAsync(880, 880, 65, 0.28);
    }

    public static void playTurnAroundAlert() {
        playToneAsync(980, 520, 180, 0.35);
    }

    public static void playCaught() {
        if (muted) return;
        Thread t = new Thread(() -> {
            try {
                float sampleRate = 22050f;
                int durationMs = 920;
                int samples = (int) ((durationMs / 1000.0) * sampleRate);
                byte[] buffer = new byte[samples];

                double voicePhase = 0.0;
                double formantPhase1 = 0.0;
                double formantPhase2 = 0.0;
                double subPhase = 0.0;
                double noiseState = 0.0;

                for (int i = 0; i < samples; i++) {
                    double tSec = i / sampleRate;

                    double pitch;
                    double voiceEnv;
                    if (tSec < 0.22) {
                        double p = tSec / 0.22;
                        pitch = 380.0 + (490.0 - 380.0) * p;
                        voiceEnv = Math.sin(Math.PI * Math.min(1.0, p * 0.9)) * 0.65;
                    } else if (tSec < 0.48) {
                        double p = (tSec - 0.22) / 0.26;
                        double vibrato = Math.sin(tSec * 42.0) * 18.0;
                        pitch = 490.0 + (540.0 - 490.0) * p + vibrato;
                        voiceEnv = (0.75 + 0.25 * Math.sin(p * Math.PI));
                    } else if (tSec < 0.78) {
                        double p = (tSec - 0.48) / 0.30;
                        pitch = 540.0 * Math.pow(115.0 / 540.0, Math.pow(p, 1.25));
                        voiceEnv = Math.pow(1.0 - p * 0.65, 1.2);
                    } else {
                        pitch = 115.0;
                        voiceEnv = 0.0;
                    }

                    voicePhase += (2.0 * Math.PI * pitch) / sampleRate;
                    formantPhase1 += (2.0 * Math.PI * (pitch * 2.15)) / sampleRate;
                    formantPhase2 += (2.0 * Math.PI * (pitch * 3.40)) / sampleRate;

                    double saw = 2.0 * ((voicePhase / (2.0 * Math.PI)) - Math.floor(0.5 + voicePhase / (2.0 * Math.PI)));
                    double throat = saw * 0.55
                            + Math.sin(formantPhase1) * 0.28
                            + Math.sin(formantPhase2) * 0.17;

                    double rawNoise = (Math.random() * 2.0) - 1.0;
                    noiseState = 0.72 * noiseState + 0.28 * rawNoise;
                    double breathEnv = (tSec >= 0.42 && tSec < 0.76) ? 0.22 : 0.06;
                    double scream = (throat * 0.85 + noiseState * breathEnv) * voiceEnv;

                    double subEnv = 0.0;
                    if (tSec >= 0.35) {
                        double p = (tSec - 0.35) / 0.57;
                        subEnv = Math.pow(1.0 - Math.min(1.0, p), 1.6);
                        double subFreq = 110.0 * Math.pow(58.0 / 110.0, p);
                        subPhase += (2.0 * Math.PI * subFreq) / sampleRate;
                    }
                    double lowThud = Math.tanh(Math.sin(subPhase) * 1.7) * 0.42 * subEnv;

                    double mixed = scream * 0.78 + lowThud;
                    mixed = Math.max(-1.0, Math.min(1.0, mixed));
                    buffer[i] = (byte) (mixed * 127.0 * 0.72);
                }

                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(buffer, 0, buffer.length);
                    line.drain();
                }
            } catch (Exception ignored) {
            }
        }, "CaughtScreamSoundThread");
        t.setDaemon(true);
        t.start();
    }

    private static void playToneAsync(double startFreq, double endFreq, int durationMs, double volume) {
        if (muted) return;
        Thread t = new Thread(() -> playToneSync(startFreq, endFreq, durationMs, volume), "SoundEffectThread");
        t.setDaemon(true);
        t.start();
    }

    private static void playToneSync(double startFreq, double endFreq, int durationMs, double volume) {
        if (muted) return;
        try {
            float sampleRate = 22050f;
            int samples = (int) ((durationMs / 1000.0) * sampleRate);
            byte[] buffer = new byte[samples];

            for (int i = 0; i < samples; i++) {
                double progress = (double) i / samples;
                double freq = startFreq + (endFreq - startFreq) * progress;
                double env = Math.sin(Math.PI * Math.min(1.0, progress * 1.15));
                double angle = 2.0 * Math.PI * freq * (i / sampleRate);
                buffer[i] = (byte) (Math.sin(angle) * 127.0 * volume * env);
            }

            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (Exception ignored) {
        }
    }
}