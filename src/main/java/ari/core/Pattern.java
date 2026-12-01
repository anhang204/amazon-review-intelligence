package ari.core;

import java.util.Arrays;

/** Một sequential pattern: dãy token (số nguyên) và support tuyệt đối (số user). */
public final class Pattern {

    public final int[] items;
    public final int support;

    public Pattern(int[] items, int support) {
        this.items = items.clone();
        this.support = support;
    }

    public int length() {
        return items.length;
    }

    @Override
    public String toString() {
        return Arrays.toString(items) + " support=" + support;
    }
}
