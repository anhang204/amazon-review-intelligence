package ari.classify.j48;

import ari.config.AppConfig;
import ari.core.Modules;
import ari.io.ArffData;
import org.junit.jupiter.api.Test;
import weka.classifiers.meta.FilteredClassifier;
import weka.classifiers.trees.J48;
import weka.core.Instances;
import weka.filters.MultiFilter;
import weka.filters.supervised.instance.ClassBalancer;
import weka.filters.unsupervised.attribute.StringToWordVector;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TextPipelineFactoryTest {

    @Test
    void learnsVocabularyOnlyFromTrainingAndWorksWithTheDefaultFeatureLimit() throws Exception {
        Instances train = ArffData.load(Paths.get("fixtures/train.arff"));
        Instances test = ArffData.load(Paths.get("fixtures/test.arff"));
        test.instance(0).setValue(0, "unseentestword unseentestword");
        FilteredClassifier model = assertInstanceOf(FilteredClassifier.class,
                Modules.pipelineFactory().build(new J48(), new AppConfig()));

        model.buildClassifier(train);
        Instances header = model.getFilter().getOutputFormat();
        assertNull(header.attribute(ArffData.TEXT));
        assertNotNull(header.attribute(ArffData.VERIFIED));
        assertNotNull(header.attribute(ArffData.LENGTH));
        assertEquals(ArffData.LABEL, header.classAttribute().name());
        assertNotNull(header.attribute("word_review"));
        assertNull(header.attribute("word_the"));
        assertNull(header.attribute("word_unseentestword"));

        assertEquals(2, model.distributionForInstance(test.instance(0)).length);
        assertNull(model.getFilter().getOutputFormat().attribute("word_unseentestword"));
    }

    @Test
    void appliesFeatureLimitAndOptionalClassBalancer() throws Exception {
        AppConfig config = new AppConfig();
        config.filter.wordsToKeep = 20;
        config.filter.minTermFreq = 3;
        config.filter.attributesToKeep = 2;
        config.filter.classBalancer = true;
        FilteredClassifier model = new TextPipelineFactory().build(new J48(), config);
        MultiFilter pipeline = (MultiFilter) model.getFilter();
        StringToWordVector vectorizer = (StringToWordVector) pipeline.getFilter(0);

        assertEquals(20, vectorizer.getWordsToKeep());
        assertEquals(3, vectorizer.getMinTermFreq());
        assertInstanceOf(ClassBalancer.class, pipeline.getFilter(2));

        model.buildClassifier(ArffData.load(Paths.get("fixtures/train.arff")));
        assertEquals(3, pipeline.getOutputFormat().numAttributes());
    }
}
