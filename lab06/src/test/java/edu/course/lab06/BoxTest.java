package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void stringBoxStoresValue() {
        Box<String> box = new Box<>("cat");

        box.set("dog");

        assertEquals("dog", box.get());
    }

    @Test
    void integerBoxStoresValue() {
        Box<Integer> box = new Box<>(10);

        box.set(box.get() + 5);

        assertEquals(15, box.get());
    }

    // Box<String> wrong = new Box<>("cat"); wrong.set(42);
}
