package ari.classify.j48;

import ari.AppException;
import ari.io.ArffData;
import org.junit.jupiter.api.Test;
import weka.classifiers.Evaluation;
import weka.core.Instances;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZeroRBaselineTest {

    @Test
    void tenFoldBaselinePredictsTheMajorityOnTheFixture() throws Exception {
        Instances train = ArffData.load(Paths.get("fixtures/train.arff"));
        int positive = train.classAttribute().indexOfValue(ArffData.POSITIVE);
        int nonPositive = train.classAttribute().indexOfValue(ArffData.NON_POSITIVE);
        int[] labelCounts = train.attributeStats(train.classIndex()).nominalCounts;

        Evaluation result = ZeroRBaseline.crossValidate(train, 10, 42);

        assertEquals(train.numInstances(), result.numInstances());
        assertEquals(labelCounts[positive], result.numTruePositives(positive));
        assertEquals(labelCounts[nonPositive], result.numFalsePositives(positive));
        assertEquals(0, result.numTruePositives(nonPositive));
    }

    @Test
    void rejectsMoreFoldsThanLabeledRows() {
        Instances train = ArffData.load(Paths.get("fixtures/train.arff"));
        train.instance(0).setClassMissing();

        assertThrows(AppException.class, () -> ZeroRBaseline.crossValidate(train, train.numInstances(), 42));
    }
}
