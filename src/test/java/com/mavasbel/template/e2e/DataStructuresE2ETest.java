package com.mavasbel.template.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mavasbel.template.domain.datastructures.Node;
import com.mavasbel.template.domain.datastructures.Queue;
import com.mavasbel.template.domain.datastructures.Stack;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("e2e")
@Tag("UC-DS")
class DataStructuresE2ETest {

    @Test
    void nodeLinksToNext() {
        Node<String> first = new Node<>("first");
        Node<String> second = new Node<>("second");
        first.setNext(second);
        assertEquals("first", first.value());
        assertEquals(second, first.next());
        assertNull(second.next());
    }

    @Test
    void queueIsFifoAndReusable() {
        Queue<Integer> queue = new Queue<>();
        queue.enqueue(1);
        queue.enqueue(2);
        assertEquals(1, queue.dequeue());
        queue.enqueue(3);
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertNull(queue.dequeue());
        queue.enqueue(4);
        assertEquals(4, queue.dequeue());
    }

    @Test
    void stackIsLifoAndReusable() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        assertEquals("b", stack.pop());
        assertEquals("a", stack.pop());
        assertNull(stack.pop());
        stack.push("c");
        assertEquals("c", stack.pop());
    }

    @Test
    void negativeCaseEmptyQueueAndStackReturnNull() {
        assertNull(new Queue<String>().dequeue());
        assertNull(new Stack<String>().pop());
    }
}
