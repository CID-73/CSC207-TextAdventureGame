// ImmediateTaskRunner: a TaskRunner for tests; runs the work right away on the same thread
package gui;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Runs the work immediately on the calling thread, then calls exactly one callback.
 * Tests use this so they don't have to wait for a background thread.
 */
public class ImmediateTaskRunner implements TaskRunner {

    @Override
    public <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        T result;
        try {
            result = work.call();
        } catch (Exception e) {
            onError.accept(e);
            return;
        }
        // Called outside the try, so an exception thrown by onSuccess
        // is not mistaken for a failure of the work (only one callback is ever called)
        onSuccess.accept(result);
    }
}