package org.eris.event.impl;

/**
 * An abstract class for cancellable events.
 * This class implements the {@link Event} and {@link Cancellable} interfaces.
 */
public abstract class CancellableEvent implements Event, Cancellable {
	private boolean cancelled;

	@Override
	public void cancelEvent() {
		this.cancelled = true;
	}

	@Override
	public void set(boolean bool) {
		this.cancelled = bool;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}
}
