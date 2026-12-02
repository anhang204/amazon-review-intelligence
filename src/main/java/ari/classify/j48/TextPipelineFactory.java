package ari.classify.j48;

import ari.config.AppConfig;
import ari.core.PipelineFactory;
import weka.attributeSelection.InfoGainAttributeEval;
import weka.attributeSelection.Ranker;
import weka.classifiers.Classifier;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.stopwords.Rainbow;
import weka.filters.Filter;
import weka.filters.MultiFilter;
import weka.filters.supervised.attribute.AttributeSelection;
import weka.filters.supervised.instance.ClassBalancer;
import weka.filters.unsupervised.attribute.StringToWordVector;

/** Tạo pipeline mới để mỗi lần train chỉ học từ dữ liệu đầu vào của lần đó. */
public final class TextPipelineFactory implements PipelineFactory {

    @Override
    public FilteredClassifier build(Classifier base, AppConfig config) {
        StringToWordVector vectorizer = new StringToWordVector();
        vectorizer.setLowerCaseTokens(true);
        vectorizer.setStopwordsHandler(new Rainbow());
        vectorizer.setOutputWordCounts(true);
        vectorizer.setTFTransform(true);
        vectorizer.setIDFTransform(true);
        vectorizer.setWordsToKeep(config.filter.wordsToKeep);
        vectorizer.setMinTermFreq(config.filter.minTermFreq);
        vectorizer.setDoNotOperateOnPerClassBasis(true);
        vectorizer.setAttributeNamePrefix("word_");

        Ranker ranker = new Ranker();
        ranker.setNumToSelect(config.filter.attributesToKeep);
        AttributeSelection selection = new AttributeSelection();
        selection.setEvaluator(new InfoGainAttributeEval());
        selection.setSearch(ranker);

        MultiFilter filters = new MultiFilter();
        filters.setFilters(config.filter.classBalancer
                ? new Filter[]{vectorizer, selection, new ClassBalancer()}
                : new Filter[]{vectorizer, selection});

        FilteredClassifier model = new FilteredClassifier();
        model.setSeed((int) config.seed);
        model.setClassifier(base);
        model.setFilter(filters);
        return model;
    }
}
