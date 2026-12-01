package ari.io;

import ari.AppException;
import ari.ExitCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import weka.core.Instances;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArffDataTest {

    @TempDir
    Path tmp;

    @Test
    void fixtureMatchesContract() {
        Instances train = ArffData.load(Paths.get("fixtures/train.arff"));
        Instances test = ArffData.load(Paths.get("fixtures/test.arff"));
        assertEquals(236, train.numInstances());
        assertEquals(59, test.numInstances());
        assertEquals("label", train.classAttribute().name());
        assertEquals(train.numAttributes() - 1, train.classIndex());
        assertEquals(null, train.equalHeadersMsg(test));
    }

    @Test
    void labelNotLastIsBadInput() throws Exception {
        Path f = arff("@attribute review_text string\n@attribute label {Positive,NonPositive}\n"
                + "@attribute verified_purchase {true,false}\n@attribute text_length numeric\n",
                "'ok',Positive,true,1");
        AppException e = assertThrows(AppException.class, () -> ArffData.load(f));
        assertEquals(ExitCode.BAD_INPUT, e.exitCode());
        assertTrue(e.getMessage().contains("label"));
    }

    @Test
    void textAsNominalIsBadInput() throws Exception {
        Path f = arff("@attribute review_text {ok}\n@attribute verified_purchase {true,false}\n"
                + "@attribute text_length numeric\n@attribute label {Positive,NonPositive}\n",
                "ok,true,1,Positive");
        AppException e = assertThrows(AppException.class, () -> ArffData.load(f));
        assertTrue(e.getMessage().contains("review_text"));
    }

    @Test
    void wrongClassValuesIsBadInput() throws Exception {
        Path f = arff("@attribute review_text string\n@attribute verified_purchase {true,false}\n"
                + "@attribute text_length numeric\n@attribute label {pos,neg}\n",
                "'ok',true,1,pos");
        assertThrows(AppException.class, () -> ArffData.load(f));
    }

    private Path arff(String attributes, String row) throws Exception {
        Path f = tmp.resolve("bad.arff");
        String s = "@relation t\n" + attributes + "@data\n" + row + "\n";
        Files.write(f, s.getBytes(StandardCharsets.UTF_8));
        return f;
    }
}
