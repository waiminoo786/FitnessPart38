package com.brightcove.player.data;

import java.util.NoSuchElementException;

/* loaded from: classes2.dex */
public class Optional<T> {
    private static final Optional<?> EMPTY = new Optional<>();
    private final T value;

    public static <T> Optional<T> from(T t) {
        return new Optional<>(t);
    }

    private Optional() {
        this(null);
    }

    public Optional(T t) {
        this.value = t;
    }

    public boolean isPresent() {
        return this.value != null;
    }

    public T get() {
        T t = this.value;
        if (t != null) {
            return t;
        }
        throw new NoSuchElementException("No value present");
    }

    public int hashCode() {
        T t = this.value;
        if (t == null) {
            return 0;
        }
        return t.hashCode();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Optional)) {
            return false;
        }
        Optional optional = (Optional) obj;
        T t = this.value;
        return t == null ? optional.value == null : t.equals(optional.value);
    }

    public static <T> Optional<T> empty() {
        return (Optional<T>) EMPTY;
    }
}
