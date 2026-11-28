package com.nexora.gameboost;

/**
 * A conservative device-readiness indicator based only on public Android telemetry.
 * It is not an FPS estimate and never claims to measure another app's rendered frames.
 */
public final class BoosterReadiness {
    private BoosterReadiness() { }

    public static int score(GameBoosterManager.Snapshot snapshot) {
        if (snapshot == null) return 0;
        int score = 100;

        // Thermal status is an OS-wide signal. Severe heat matters more than other factors.
        if (snapshot.thermalStatus >= 5) score -= 55;
        else if (snapshot.thermalStatus == 4) score -= 44;
        else if (snapshot.thermalStatus == 3) score -= 30;
        else if (snapshot.thermalStatus == 2) score -= 16;
        else if (snapshot.thermalStatus == 1) score -= 6;

        if (snapshot.availableRamBytes > 0L) {
            long available = snapshot.availableRamBytes;
            if (available < 512L * 1024L * 1024L) score -= 18;
            else if (available < 1024L * 1024L * 1024L) score -= 12;
            else if (available < 1536L * 1024L * 1024L) score -= 6;
        }
        if (snapshot.lowMemory) score -= 8;

        // BatteryManager reports temperature in tenths of a degree Celsius.
        if (snapshot.batteryTemperatureTenthsC >= 460) score -= 15;
        else if (snapshot.batteryTemperatureTenthsC >= 430) score -= 10;
        else if (snapshot.batteryTemperatureTenthsC >= 400) score -= 5;

        if (snapshot.powerSaveMode) score -= 7;
        if (snapshot.batteryPercent >= 0 && snapshot.batteryPercent <= 10) score -= 6;
        else if (snapshot.batteryPercent >= 0 && snapshot.batteryPercent <= 15) score -= 3;

        return Math.max(0, Math.min(100, score));
    }

    public static String title(int score) {
        if (score >= 85) return "آماده‌ی بازی";
        if (score >= 70) return "وضعیت خوب";
        if (score >= 50) return "نیازمند بهینه‌سازی";
        return "اول گوشی را خنک/آزاد کن";
    }

    public static String detail(int score) {
        if (score >= 85) return "شاخص‌های در دسترس وضعیت مناسبی دارند؛ این عدد FPS بازی نیست.";
        if (score >= 70) return "یک یا چند شاخص نیاز به توجه دارد؛ پیشنهادها را بررسی کن.";
        if (score >= 50) return "پیش از اجرای بازی، دما، حافظه و حالت ذخیره‌ی نیرو را بررسی کن.";
        return "به گوشی فرصت خنک‌شدن بده و از فشار بیشتر یا شارژ هنگام داغی خودداری کن.";
    }
}
