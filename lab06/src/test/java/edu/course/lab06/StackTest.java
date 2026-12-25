package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushAddsElement() {
        Stack<String> stack = new Stack<>();

        stack.push("a");
        stack.push("b");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
    }

    @Test
    void peekReturnsTopWithoutRemoving() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");

        assertEquals("b", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popReturnsElementsInReverseOrder() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.push(2);
        stack.push(3);

        assertEquals(3, stack.pop());
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popOnEmptyStackThrows() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, () -> stack.pop());
    }

    @Test
    void peekOnEmptyStackThrows() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    @Test
    void nullIsRejected() {
        Stack<String> stack = new Stack<>();

        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }

    @Test
    void worksWithDataSample() {
        Stack<DataSample> stack = new Stack<>();
        DataSample sample = new DataSample("S-1", "cat", "camera-1", 8, SampleStatus.READY);

        stack.push(sample);

        assertSame(sample, stack.pop());
    }
}
