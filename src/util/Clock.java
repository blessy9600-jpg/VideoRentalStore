package util;

import java.time.LocalDate;

/**
 * The store's "today". Normally the real date, plus a demo offset (in days) that the
 * website's "+1 day / +3 days" buttons change so overdue rentals and fines can be shown
 * without waiting. The offset is kept in the app_setting table so it survives a restart.
 */
public class Clock {

    private static int offsetDays = 0;

    private Clock() {
    }

    public static LocalDate today() {
        return LocalDate.now().plusDays(offsetDays);
    }

    public static int getOffset() {
        return offsetDays;
    }

    public static void setOffset(int days) {
        offsetDays = days;
    }
}
