package ds;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * A generic singly linked list written from scratch (no java.util.LinkedList).
 * Used by every module (movie, member, rental, fine) as the in-memory store.
 */
public class SinglyLinkedList<T> implements Iterable<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;
    private int lastVisited;   // nodes walked by the most recent find()/filter()

    /** Insert at the end - O(1) because we keep a tail pointer. */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Insert at the beginning - O(1). */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size++;
    }

    /** Linear search: returns the first element matching the condition, or null. */
    public T find(Predicate<T> condition) {
        lastVisited = 0;
        for (Node<T> cur = head; cur != null; cur = cur.next) {
            lastVisited++;
            if (condition.test(cur.data)) {
                return cur.data;
            }
        }
        return null;
    }

    /** Returns a NEW list holding every element that matches the condition. */
    public SinglyLinkedList<T> filter(Predicate<T> condition) {
        SinglyLinkedList<T> result = new SinglyLinkedList<>();
        lastVisited = 0;
        for (Node<T> cur = head; cur != null; cur = cur.next) {
            lastVisited++;
            if (condition.test(cur.data)) {
                result.addLast(cur.data);
            }
        }
        return result;
    }

    /** Deletes the first node matching the condition. Returns true if something was removed. */
    public boolean removeFirst(Predicate<T> condition) {
        Node<T> prev = null;
        Node<T> cur = head;
        while (cur != null) {
            if (condition.test(cur.data)) {
                if (prev == null) {
                    head = cur.next;
                } else {
                    prev.next = cur.next;
                }
                if (cur == tail) {
                    tail = prev;
                }
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    /** Reverses the list in place (handy to show newest records first). */
    public void reverse() {
        Node<T> prev = null;
        Node<T> cur = head;
        tail = head;
        while (cur != null) {
            Node<T> next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
        }
        head = prev;
    }

    /** How many nodes the last find()/filter() on this list walked through. */
    public int lastVisited() {
        return lastVisited;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = tail = null;
        size = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.data;
                current = current.next;
                return value;
            }
        };
    }
}
