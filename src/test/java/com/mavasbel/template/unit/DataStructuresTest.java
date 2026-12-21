package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mavasbel.template.domain.datastructures.Node;
import com.mavasbel.template.domain.datastructures.Queue;
import com.mavasbel.template.domain.datastructures.Stack;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-DS")
class DataStructuresTest {

    @Test
    void nodeStoresValueAndNext() {
        Node<String> a = new Node<>("a");
        Node<String> b = new Node<>("b");
        a.setNext(b);
        assertEquals("a", a.value());
        assertEquals(b, a.next());
        assertNull(b.next());
    }

    @Test
    void queueFifoAndReuseAfterEmpty() {
        Queue<Integer> queue = new Queue<>();
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        assertEquals(1, queue.dequeue());
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertNull(queue.dequeue());
        queue.enqueue(4);
        assertEquals(4, queue.dequeue());
        assertNull(queue.dequeue());
    }

    @Test
    void stackLifoAndReuseAfterEmpty() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        assertEquals("b", stack.pop());
        assertEquals("a", stack.pop());
        assertNull(stack.pop());
        stack.push("c");
        assertEquals("c", stack.pop());
        assertNull(stack.pop());
    }

    @Test
    void queueKeepsBackLinkAfterPartialDequeue() {
        Queue<Integer> queue = new Queue<>();
        queue.enqueue(1);
        queue.enqueue(2);
        assertEquals(1, queue.dequeue());
        queue.enqueue(3);
        queue.enqueue(4);
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertEquals(4, queue.dequeue());
        assertNull(queue.dequeue());
    }

    @Test
    void negativeCaseEmptyQueueAndStackReturnNull() {
        assertNull(new Queue<String>().dequeue());
        assertNull(new Stack<String>().pop());
    }
}
