package com.mavasbel.template.domain.datastructures;

public final class Stack<T> {

    private Node<T> top;

    public void push(T value) {
        Node<T> node = new Node<>(value);
        node.setNext(top);
        top = node;
    }

    public T pop() {
        if (top == null) {
            return null;
        }
        Node<T> node = top;
        top = top.next();
        return node.value();
    }
}
