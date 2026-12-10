package ru.galacticube.forge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * Lightweight event holder replacing Fabric's {@code Event<T>} / {@code EventFactory}
 * for the Galacticube public API callbacks.
 */
public final class ForgeEvent<T> {
	private final List<T> listeners = new CopyOnWriteArrayList<>();
	private final Function<T[], T> invokerFactory;
	private final T[] emptyArray;
	private volatile T invoker;

	public ForgeEvent(T[] emptyArray, Function<T[], T> invokerFactory) {
		this.emptyArray = emptyArray;
		this.invokerFactory = invokerFactory;
		this.invoker = invokerFactory.apply(emptyArray);
	}

	public void register(T listener) {
		listeners.add(listener);
		rebuildInvoker();
	}

	public T invoker() {
		return invoker;
	}

	private void rebuildInvoker() {
		this.invoker = invokerFactory.apply(listeners.toArray(emptyArray));
	}
}
