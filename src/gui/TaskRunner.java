// TaskRunner: runs slow work (e.g. Gemini calls) off the UI thread, then reports back on the UI thread
//
// TaskRunner(interface)
// + <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError)
package gui;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Runs a piece of work in the background, then calls back with the result.
 *
 * Controllers use this instead of SwingWorker directly, so they never depend on Swing:
 * - in the real game, SwingTaskRunner runs the work on a background thread
 *   and calls onSuccess / onError on the Swing UI thread;
 * - in tests, ImmediateTaskRunner runs everything right away on the same thread,
 *   so tests don't have to wait.
 */
public interface TaskRunner {

    /**
     * Runs work in the background. When it finishes, exactly one of the callbacks is called,
     * on the UI thread.
     *
     * @param work      the slow work to do, e.g. () -> { game.choose(1); return null; }
     * @param onSuccess called with work's result if it finished normally
     * @param onError   called with the exception if work threw one
     * @param <T>       the type of work's result (use Void when there is no result)
     */
    <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError);
}
