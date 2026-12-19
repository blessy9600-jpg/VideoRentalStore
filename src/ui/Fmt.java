package ui;

import model.Rental;
import util.Clock;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatting helpers shared by the pages. */
public final class Fmt {

    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    private Fmt() {
    }

    public static String date(LocalDate d) {
        return d == null ? "-" : D.format(d);
    }

    public static String shortDate(LocalDate d) {
        return d == null ? "-" : DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH).format(d);
    }

    public static String longDate(LocalDate d) {
        return LONG.format(d);
    }

    public static boolean isOverdue(Rental r) {
        return r.isIssued() && r.getDueDate().isBefore(Clock.today());
    }

    /** Active = blue, Returned = green, Overdue = red. */
    public static DataTable.Badge status(Rental r) {
        if (!r.isIssued()) {
            return new DataTable.Badge("Returned", Theme.GREEN);
        }
        return isOverdue(r) ? new DataTable.Badge("Overdue", Theme.RED) : new DataTable.Badge("Active", Theme.BLUE);
    }
}
