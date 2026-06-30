package com.fasterxml.uuid;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.StringContains.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JugNamedTest {

    private PrintStream oldStrOut;
    private PrintStream oldStrErr;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private Jug jug_underTest;

    @BeforeEach
    void setup() {
        jug_underTest = new Jug();oldStrOut = System.out;
        oldStrErr = System.err;
        PrintStream stubbedStream = new PrintStream(outContent);
        System.setOut(stubbedStream);
        PrintStream stubbedErrStream = new PrintStream(errContent);
        System.setErr(stubbedErrStream);
    }

    @AfterEach
    void cleanup() {
        System.setOut(oldStrOut);
        System.setErr(oldStrErr);
    }

    static Stream<UseCase> useCases() {
        return Stream.of(
                new UseCase("n", "-n", "world", "-s", "url"),
                new UseCase("n", "-n", "world", "-s", "dns")
            );
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_shouldProduceUUID(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String actualUuid = outContent.toString();
        assertEquals('\n', actualUuid.charAt(actualUuid.length() - 1));

        assertEquals(UUID.class,
                UUID.fromString(actualUuid.substring(0, actualUuid.length() - 1)).getClass());
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_givenCount3_shouldProduceUUID(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        arguments.add(0, "-c");
        arguments.add(1, "3");
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String[] actualUuids = outContent.toString().split("\n");
        for(String actualUuid: actualUuids) {
            assertEquals(UUID.class,
                    UUID.fromString(actualUuid).getClass());
        }
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_givenPerformance_shouldProducePerformanceInfo(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        arguments.add(0, "-p");
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String actualOutput = outContent.toString();

        assertThat(actualOutput, containsString("Performance: took"));
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_givenHelp_shouldProduceHelpInfo(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        arguments.add(0, "-h");
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String actualOutput = errContent.toString();

        assertThat(actualOutput, containsString("Usage: java"));
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_givenVerbose_shouldProduceExtraInfo(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        arguments.add(0, "-v");
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String actualOutput = outContent.toString();

        assertThat(actualOutput, containsString("Done."));
    }

    @ParameterizedTest(name = "{index} -> {0}")
    @MethodSource("useCases")
    void run_givenVerboseAndPerformance_shouldProduceExtraInfo(UseCase useCase) {
        List<String> arguments = useCase.getArgs();
        arguments.add(0, "-v");
        arguments.add(1, "-p");
        jug_underTest.run(arguments.toArray((String[]) Array.newInstance(String.class, 0)));

        String actualOutput = outContent.toString();

        assertThat(actualOutput, containsString("Done."));
        assertThat(actualOutput, containsString("Performance: took"));
    }

    private static class UseCase {
        private final String type;
        private String[] options = new String[]{};

        public UseCase(String type, String...options) {
            this.type = type;
            if (options != null) {
                this.options = options;
            }
        }

        public List<String> getArgs() {
            List<String> arguments = new ArrayList<>(Arrays.asList(options));
            arguments.add(type);
            return arguments;
        }

        @Override
        public String toString() {
            if (options.length == 0) {
                return String.format("type: %s, options: no options", type);
            } else {
                return String.format("type: %s, options: %s", type, String.join(", ", options));
            }
        }
    }
}
