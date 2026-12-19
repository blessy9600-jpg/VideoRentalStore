package ui;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** Runs database work off the Swing thread, shows a loading indicator, and reports errors as notifications. */
public final class Task {

    public interface Work<T> {
        T run() throws Exception;
    }

    private Task() {
    }

    public static <T> void run(String message, Work<T> work, Consumer<T> ok) {
        run(message, work, ok, null, null);
    }

    /**
     * @param busyBtn optional button that shows a spinner instead of the full-window overlay
     * @param onError optional error handler (default: red notification)
     */
    public static <T> void run(String message, Work<T> work, Consumer<T> ok, Consumer<String> onError, Ui.Btn busyBtn) {
        if (busyBtn != null) {
            busyBtn.setBusy(true, "Please wait");
        } else {
            Busy.begin(message);
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.run();
            }

            @Override
            protected void done() {
                if (busyBtn != null) {
                    busyBtn.setBusy(false, null);
                } else {
                    Busy.end();
                }
                try {
                    T r = get();
                    if (ok != null) {
                        ok.accept(r);
                    }
                } catch (ExecutionException e) {
                    String m = friendly(e.getCause());
                    if (onError != null) {
                        onError.accept(m);
                    } else {
                        Toasts.error(m);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public static String friendly(Throwable t) {
        if (t instanceof IllegalStateException || t instanceof IllegalArgumentException) {
            return t.getMessage();
        }
        if (t instanceof SQLException) {
            String m = String.valueOf(t.getMessage());
            if (m.toLowerCase().contains("foreign key") || "23000".equals(((SQLException) t).getSQLState())) {
                return "This record is used by other records (for example rentals), so it cannot be deleted.";
            }
            return "Database error: " + m;
        }
        return t.getClass().getSimpleName() + ": " + t.getMessage();
    }
}
