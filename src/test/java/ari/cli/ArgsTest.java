package ari.cli;

import ari.AppException;
import ari.ExitCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArgsTest {

    @Test
    void parsesOptionsAndOverrides() {
        Args a = Args.parse(new String[]{"run", "--train", "a b.arff", "--test=t.arff",
                "--set", "j48.minNumObj=10", "--set=seed=3"});
        assertEquals("run", a.command);
        assertEquals("a b.arff", a.get("train"));
        assertEquals("t.arff", a.get("test"));
        assertEquals("10", a.overrides().get("j48.minNumObj"));
        assertEquals("3", a.overrides().get("seed"));
    }

    @Test
    void noArgumentsMeansHelp() {
        Args a = Args.parse(new String[0]);
        assertNull(a.command);
        assertTrue(a.isHelp());
    }

    @Test
    void missingValueIsBadArguments() {
        AppException e = assertThrows(AppException.class, () -> Args.parse(new String[]{"run", "--train"}));
        assertEquals(ExitCode.BAD_ARGUMENTS, e.exitCode());
    }

    @Test
    void duplicateOptionIsBadArguments() {
        assertThrows(AppException.class, () -> Args.parse(new String[]{"run", "--train", "a", "--train", "b"}));
    }

    @Test
    void positionalArgumentIsRejected() {
        assertThrows(AppException.class, () -> Args.parse(new String[]{"run", "train.arff"}));
    }

    @Test
    void malformedSetIsRejected() {
        assertThrows(AppException.class, () -> Args.parse(new String[]{"run", "--set", "seed"}));
    }
}
