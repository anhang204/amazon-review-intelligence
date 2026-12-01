package ari.io;

import ari.AppException;
import weka.core.Attribute;
import weka.core.Instances;
import weka.core.converters.ArffLoader;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Nạp file ARFF của subset CLS và kiểm tra đúng schema trong docs/CONTRACTS.md:
 * review_text (string), verified_purchase {true,false}, text_length (numeric),
 * label {Positive,NonPositive} đặt cuối. Sai schema là mã thoát 2, thông báo nêu
 * file và thuộc tính.
 */
public final class ArffData {

    public static final String TEXT = "review_text";
    public static final String VERIFIED = "verified_purchase";
    public static final String LENGTH = "text_length";
    public static final String LABEL = "label";
    public static final String POSITIVE = "Positive";
    public static final String NON_POSITIVE = "NonPositive";
    public static final List<String> CLASS_VALUES = Arrays.asList(POSITIVE, NON_POSITIVE);

    private ArffData() {
    }

    public static Instances load(Path file) {
        Instances data;
        try {
            ArffLoader loader = new ArffLoader();
            loader.setFile(file.toFile());
            data = loader.getDataSet();
        } catch (Exception e) {
            throw AppException.badInput("Cannot read ARFF " + file + ": " + e.getMessage());
        }
        validate(data, file);
        data.setClassIndex(data.numAttributes() - 1);
        return data;
    }

    static void validate(Instances data, Path file) {
        require(data, file, TEXT, Attribute.STRING, "string");
        require(data, file, VERIFIED, Attribute.NOMINAL, "nominal {true,false}");
        require(data, file, LENGTH, Attribute.NUMERIC, "numeric");
        Attribute label = require(data, file, LABEL, Attribute.NOMINAL, "nominal {Positive,NonPositive}");

        if (label.index() != data.numAttributes() - 1) {
            throw AppException.badInput(file + ": attribute '" + LABEL + "' must be the last attribute");
        }
        if (label.numValues() != 2 || label.indexOfValue(POSITIVE) < 0 || label.indexOfValue(NON_POSITIVE) < 0) {
            throw AppException.badInput(file + ": attribute '" + LABEL
                    + "' must have exactly the values {Positive,NonPositive}");
        }
    }

    private static Attribute require(Instances data, Path file, String name, int type, String expected) {
        Attribute a = data.attribute(name);
        if (a == null) {
            throw AppException.badInput(file + ": missing attribute '" + name + "' (" + expected + ")");
        }
        if (a.type() != type) {
            throw AppException.badInput(file + ": attribute '" + name + "' must be " + expected
                    + ", found " + Attribute.typeToString(a));
        }
        return a;
    }
}
