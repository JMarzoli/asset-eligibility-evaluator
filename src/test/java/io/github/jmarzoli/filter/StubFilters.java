package io.github.jmarzoli.filter;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Filters with a fixed result, used to test the logical filters in isolation.
 */
final class StubFilters {

    private StubFilters() {
    }

    static Filter matching(String name) {
        return new Stub(name, true);
    }

    static Filter notMatching(String name) {
        return new Stub(name, false);
    }

    /**
     * A filter that fails the test if it gets evaluated, used to check short-circuiting.
     */
    static Filter mustNotBeEvaluated() {
        return new Filter() {

            @Override
            public boolean matches(Map<String, String> asset) {
                return fail("this filter should not have been evaluated");
            }

            @Override
            public String toString() {
                return "unreachable";
            }

        };
    }

    private record Stub(String name, boolean result) implements Filter {

        @Override
        public boolean matches(Map<String, String> asset) {
            return result;
        }

        @Override
        public String toString() {
            return name;
        }

    }

}
