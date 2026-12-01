package ari.core;

import ari.config.AppConfig;
import weka.classifiers.Classifier;

/**
 * Pipeline text → feature dùng chung cho J48 và Random Forest — chủ sở hữu: Người C.
 *
 * Trả về FilteredClassifier bọc classifier nền, với MultiFilter gồm StringToWordVector
 * (lowercase, stopword, TF-IDF, wordsToKeep, minTermFreq) → AttributeSelection
 * (InfoGain + Ranker, attributesToKeep) → ClassBalancer nếu config bật.
 */
public interface PipelineFactory {

    Classifier build(Classifier base, AppConfig config) throws Exception;
}
