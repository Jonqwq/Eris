package org.eris.event.impl;

/**
 * An interface for objects that can be cancelled.
 * Implementing classes can indicate whether they are cancelled or not using the provided methods.
 */
public interface Cancellable {
    boolean isCancelled();
    void cancelEvent();
    void set(boolean bool);
}
