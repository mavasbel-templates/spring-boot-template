package com.mavasbel.template.domain.datastructures;

public final class Queue<T> {

    private Node<T> front;
    private Node<T> back;

    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (back == null) {
            front = node;
            back = node;
        } else {
            back.setNext(node);
            back = node;
        }
    }

    public T dequeue() {
        if (front == null) {
            return null;
        }
        Node<T> node = front;
        front = front.next();
        if (front == null) {
            back = null;
        }
        return node.value();
    }
}
