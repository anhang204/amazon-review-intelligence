package ari.io;

import ari.AppException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Đọc sequences.txt (mỗi dòng một user, token số nguyên cách nhau bằng dấu cách)
 * và token_map.csv (header "id,token").
 */
public final class SequenceFiles {

    private SequenceFiles() {
    }

    public static List<int[]> readSequences(Path file) {
        List<int[]> result = new ArrayList<>();
        List<String> lines = lines(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            int[] seq = new int[parts.length];
            for (int j = 0; j < parts.length; j++) {
                try {
                    seq[j] = Integer.parseInt(parts[j]);
                } catch (NumberFormatException e) {
                    throw AppException.badInput(file + " line " + (i + 1) + ": token '" + parts[j] + "' is not an integer");
                }
            }
            result.add(seq);
        }
        return result;
    }

    public static Map<Integer, String> readTokenMap(Path file) {
        Map<Integer, String> map = new HashMap<>();
        List<String> lines = lines(file);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            int comma = line.indexOf(',');
            if (comma < 0) {
                throw AppException.badInput(file + " line " + (i + 1) + ": expected id,token");
            }
            try {
                map.put(Integer.parseInt(line.substring(0, comma).trim()), line.substring(comma + 1).trim());
            } catch (NumberFormatException e) {
                throw AppException.badInput(file + " line " + (i + 1) + ": id must be an integer");
            }
        }
        return map;
    }

    private static List<String> lines(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw AppException.badInput("Cannot read " + file + ": " + e.getMessage());
        }
    }
}
