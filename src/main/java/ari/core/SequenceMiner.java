package ari.core;

import java.util.List;

/**
 * PrefixSpan tự cài — chủ sở hữu: Người E.
 *
 * Support của một pattern là số user sequence chứa pattern như dãy con giữ thứ tự,
 * không cần liền nhau; mỗi user đếm tối đa một lần. Mỗi event là một item.
 */
public interface SequenceMiner {

    /**
     * @param sequences  mỗi phần tử là sequence của một user, token đã mã hóa thành số nguyên
     * @param minSupport số user tuyệt đối
     * @param maxLength  độ dài pattern tối đa
     */
    List<Pattern> mine(List<int[]> sequences, int minSupport, int maxLength);
}
