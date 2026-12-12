
package com.example.task_management_api.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Consolidated enum tests for TaskStatus and TaskPriority.
 */
class TaskEnumsTest {

    static Stream<Arguments> enumTestData() {
        return Stream.of(
                Arguments.of(
                        TaskStatus.class,
                        new TaskStatus[]{TaskStatus.PENDING, TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED},
                        new String[]{"PENDING", "IN_PROGRESS", "COMPLETED"}
                ),
                Arguments.of(
                        TaskPriority.class,
                        new TaskPriority[]{TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH},
                        new String[]{"LOW", "MEDIUM", "HIGH"}
                )
        );
    }

    @ParameterizedTest
    @MethodSource("enumTestData")
    <T extends Enum<T>> void shouldContainAndConvertAllEnumValues(
            Class<T> enumClass, T[] expectedValues, String[] expectedNames) {
        
        // Verify all enum values
        assertArrayEquals(expectedValues, enumClass.getEnumConstants());
        
        // Verify valueOf conversions
        for (String name : expectedNames) {
            assertEquals(name, Enum.valueOf(enumClass, name).name());
        }
    }
}
