package ari.testsupport;

import ari.core.Pattern;
import ari.core.SequenceMiner;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Miner liệt kê vét cạn, chỉ dùng trong test: làm đáp án so khớp cho PrefixSpan của
 * Người E và để test lệnh mine trước khi có PrefixSpan thật.
 */
public final class BruteForceMiner implements SequenceMiner {

    @Override
    public List<Pattern> mine(List<int[]> sequences, int minSupport, int maxLength) {
        TreeSet<Integer> alphabet = new TreeSet<>();
        for (int[] s : sequences) {
            for (int x : s) {
                alphabet.add(x);
            }
        }
        List<Pattern> result = new ArrayList<>();
        List<int[]> frontier = new ArrayList<>();
        frontier.add(new int[0]);
        for (int len = 1; len <= maxLength; len++) {
            List<int[]> next = new ArrayList<>();
            for (int[] prefix : frontier) {
                for (int item : alphabet) {
                    int[] candidate = java.util.Arrays.copyOf(prefix, prefix.length + 1);
                    candidate[prefix.length] = item;
                    int support = 0;
                    for (int[] s : sequences) {
                        if (contains(s, candidate)) {
                            support++;
                        }
                    }
                    if (support >= minSupport) {
                        result.add(new Pattern(candidate, support));
                        next.add(candidate);
                    }
                }
            }
            frontier = next;
        }
        return result;
    }

    static boolean contains(int[] sequence, int[] pattern) {
        int j = 0;
        for (int i = 0; i < sequence.length && j < pattern.length; i++) {
            if (sequence[i] == pattern[j]) {
                j++;
            }
        }
        return j == pattern.length;
    }
}
