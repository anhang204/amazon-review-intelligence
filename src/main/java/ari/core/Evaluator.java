package ari.core;

import ari.config.AppConfig;
import weka.core.Instances;

/**
 * Protocol đánh giá — chủ sở hữu: Người D.
 *
 * Cross-validation stratified chuẩn của Weka cùng seed cho mọi model, holdout đúng một lần.
 * Metric chính là macro-F1; tên metric lấy từ hằng số trong {@link EvalResult}.
 */
public interface Evaluator {

    void configure(AppConfig config);

    /** k-fold CV trên train; mỗi fold dùng một bản sao mới của classifier. */
    EvalResult crossValidate(ReviewClassifier classifier, Instances train, int folds, long seed) throws Exception;

    /**
     * Đánh giá trên test với classifier đã train xong; điền cả predictions và
     * thời gian predict. Thời gian train do người gọi đo và ghi vào metrics.
     */
    EvalResult holdout(ReviewClassifier trainedClassifier, Instances test) throws Exception;
}
