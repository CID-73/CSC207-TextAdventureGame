// SwingTaskRunner: the real TaskRunner; runs work with SwingWorker and calls back on the Swing UI thread
//
// SwingTaskRunner implements TaskRunner
// + <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError)
package gui;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Runs slow work (e.g. waiting for Gemini) on a background thread, so the window doesn't freeze,
 * then calls onSuccess or onError on the Swing UI thread (the event dispatch thread).
 *
 * This is the only class in the gui package that uses Swing.
 */
public class SwingTaskRunner implements TaskRunner {

    @Override
    public <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {

            // Runs on a background thread
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            // Runs on the Swing UI thread after doInBackground() finishes
            @Override
            protected void done() {
                T result;
                try {
                    result = get();
                } catch (ExecutionException e) {
                    // get() wraps whatever work threw; pass on the real exception,
                    // so the controller sees e.g. SceneGenerationException and its message
                    Throwable cause = e.getCause();
                    if (cause instanceof Exception) {
                        onError.accept((Exception) cause);
                    } else if (cause instanceof Error) {
                        // Serious JVM problems (e.g. out of memory) are not game errors
                        throw (Error) cause;
                    } else {
                        onError.accept(e);
                    }
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    onError.accept(e);
                    return;
                } catch (CancellationException e) {
                    onError.accept(e);
                    return;
                }
                // Outside the try, so only one callback is ever called
                onSuccess.accept(result);
            }
        };
        worker.execute();
    }
}
