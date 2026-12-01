package ari.cli;

import ari.AppException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tham số dòng lệnh đã tách: tên lệnh, các cờ "--tên giá trị" và các cặp "--set khóa=giá trị".
 * Không dùng thư viện ngoài để giữ stack đúng như thiết kế (Weka, Jackson, JUnit).
 */
public final class Args {

    public final String command;
    private final Map<String, String> options = new LinkedHashMap<>();
    private final Map<String, String> overrides = new LinkedHashMap<>();
    private final boolean help;

    private Args(String command, boolean help) {
        this.command = command;
        this.help = help;
    }

    /** Cờ không nhận giá trị. */
    private static final Set<String> SWITCHES = new HashSet<>(Arrays.asList("help"));

    public static Args parse(String[] argv) {
        if (argv.length == 0 || argv[0].equals("-h") || argv[0].equals("--help") || argv[0].equals("help")) {
            return new Args(null, true);
        }
        if (argv[0].startsWith("-")) {
            throw AppException.badArgs("Missing command before " + argv[0] + ". Run with --help to list commands.");
        }
        Args args = new Args(argv[0], false);
        for (int i = 1; i < argv.length; i++) {
            String token = argv[i];
            if (token.equals("-h") || token.equals("--help")) {
                args.options.put("help", "true");
                continue;
            }
            if (!token.startsWith("--") || token.length() == 2) {
                throw AppException.badArgs("Invalid argument: " + token);
            }
            String name = token.substring(2);
            String value = null;
            int eq = name.indexOf('=');
            if (eq >= 0) {
                value = name.substring(eq + 1);
                name = name.substring(0, eq);
            }
            if (SWITCHES.contains(name)) {
                args.options.put(name, "true");
                continue;
            }
            if (value == null) {
                if (i + 1 >= argv.length) {
                    throw AppException.badArgs("Missing value for --" + name);
                }
                value = argv[++i];
            }
            if (name.equals("set")) {
                int kv = value.indexOf('=');
                if (kv <= 0) {
                    throw AppException.badArgs("--set expects key=value, got: " + value);
                }
                args.overrides.put(value.substring(0, kv), value.substring(kv + 1));
            } else {
                if (args.options.containsKey(name)) {
                    throw AppException.badArgs("--" + name + " given twice");
                }
                args.options.put(name, value);
            }
        }
        return args;
    }

    public boolean isHelp() {
        return help || options.containsKey("help");
    }

    public String get(String name) {
        return options.get(name);
    }

    public String get(String name, String fallback) {
        return options.getOrDefault(name, fallback);
    }

    public String require(String name) {
        String v = options.get(name);
        if (v == null) {
            throw AppException.badArgs("Command '" + command + "' requires --" + name);
        }
        return v;
    }

    public int intOption(String name, int fallback) {
        String v = options.get(name);
        if (v == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw AppException.badArgs("--" + name + " must be an integer, got: " + v);
        }
    }

    public Map<String, String> overrides() {
        return overrides;
    }

    /** Báo lỗi nếu có cờ không thuộc danh sách cho phép của lệnh. */
    public void allowOnly(Set<String> allowed) {
        for (String name : options.keySet()) {
            if (!allowed.contains(name) && !name.equals("help")) {
                throw AppException.badArgs("Command '" + command + "' does not accept --" + name);
            }
        }
    }
}
