package com.mavasbel.template.domain.datastructures;

public final class Node<T> {

    private final T value;
    private Node<T> next;

    public Node(T value) {
        this.value = value;
    }

    public T value() {
        return value;
    }

    public Node<T> next() {
        return next;
    }

    public void setNext(Node<T> next) {
        this.next = next;
    }
}
