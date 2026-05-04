package com.example;

import lombok.Getter;

import java.util.Arrays;

public class HashTable {
    private static final int DEFAULT_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.7f;

    public enum SlotState {
        EMPTY,
        OCCUPIED,
        DELETED
    }

    @Getter
    private Integer[] table;
    @Getter
    private SlotState[] states;
    private int size;
    @Getter
    private int usedSlots;
    private final float loadFactor;

    public HashTable() {
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    public HashTable(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public HashTable(int initialCapacity, float loadFactor) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("initialCapacity должно быть положительным");
        }
        if (loadFactor <= 0 || loadFactor >= 1) {
            throw new IllegalArgumentException("loadFactor должен быть (0, 1)");
        }

        int capacity = nextPowerOfTwo(initialCapacity);
        this.table = new Integer[capacity];
        this.states = new SlotState[capacity];
        Arrays.fill(this.states, SlotState.EMPTY);
        this.loadFactor = loadFactor;
    }

    public boolean add(Integer value) {
        if (value == null) {
            throw new IllegalArgumentException("value не должно быть null");
        }

        if (needsResize()) {
            resize(table.length * 2);
        }

        int index = findInsertIndex(value);
        if (index < 0) {
            return false;
        }

        if (states[index] == SlotState.EMPTY) {
            usedSlots++;
        }
        table[index] = value;
        states[index] = SlotState.OCCUPIED;
        size++;
        return true;
    }

    public boolean contains(Integer value) {
        if (value == null) {
            return false;
        }
        return findExistingIndex(value) >= 0;
    }

    public boolean remove(Integer value) {
        if (value == null) {
            return false;
        }

        int index = findExistingIndex(value);
        if (index < 0) {
            return false;
        }

        table[index] = null;
        states[index] = SlotState.DELETED;
        size--;
        return true;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return table.length;
    }

    public boolean needsResize() {
        return usedSlots >= (int) (table.length * loadFactor);
    }

    private int findInsertIndex(Integer value) {
        int capacity = table.length;
        int hash = spreadHash(value.hashCode());
        int firstDeleted = -1;

        for (int i = 0; i < capacity; i++) {
            int index = (hash + i) & (capacity - 1);
            SlotState state = states[index];

            if (state == SlotState.EMPTY) {
                return firstDeleted >= 0 ? firstDeleted : index;
            }
            if (state == SlotState.DELETED) {
                if (firstDeleted < 0) {
                    firstDeleted = index;
                }
                continue;
            }
            if (table[index].equals(value)) {
                return -1;
            }
        }

        return firstDeleted;
    }

    private int findExistingIndex(Integer value) {
        int capacity = table.length;
        int hash = spreadHash(value.hashCode());

        for (int i = 0; i < capacity; i++) {
            int index = (hash + i) & (capacity - 1);
            SlotState state = states[index];

            if (state == SlotState.EMPTY) {
                return -1;
            }
            if (state == SlotState.OCCUPIED && table[index].equals(value)) {
                return index;
            }
        }

        return -1;
    }

    private void resize(int newCapacity) {
        Integer[] oldTable = table;
        SlotState[] oldStates = states;

        table = new Integer[newCapacity];
        states = new SlotState[newCapacity];
        Arrays.fill(states, SlotState.EMPTY);
        size = 0;
        usedSlots = 0;

        for (int i = 0; i < oldTable.length; i++) {
            if (oldStates[i] == SlotState.OCCUPIED) {
                add(oldTable[i]);
            }
        }
    }

    private static int spreadHash(int h) {
        return h ^ (h >>> 16);
    }

    private static int nextPowerOfTwo(int value) {
        int n = 1;
        while (n < value) {
            n <<= 1;
        }
        return n;
    }
}
