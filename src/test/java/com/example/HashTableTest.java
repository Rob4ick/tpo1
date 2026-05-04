package com.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class HashTableTest {

    @Test
    @DisplayName("Черный ящик: добавляем элементы, проверяем размер и наличие")
    void test1() {
        HashTable table = new HashTable(8);

        assertTrue(table.isEmpty());
        assertEquals(0, table.size());

        assertTrue(table.add(1));
        assertTrue(table.add(2));
        assertTrue(table.add(3));

        assertAll(
                () -> assertEquals(3, table.size()),
                () -> assertFalse(table.isEmpty()),
                () -> assertTrue(table.contains(1)),
                () -> assertTrue(table.contains(2)),
                () -> assertTrue(table.contains(3)),
                () -> assertFalse(table.contains(99))
        );
    }

    @Test
    @DisplayName("Пытаемся добавить дубликаты")
    void test2() {
        HashTable table = new HashTable(4);

        assertTrue(table.add(42));
        assertFalse(table.add(42));
        assertEquals(1, table.size());
    }

    @Test
    @DisplayName("Проверяем, что при попытке добавить дубликат состояние таблицы не изменяется")
    void test3() {
        HashTable ht = new HashTable(8);

        ht.add(42);

        Integer[] tableBefore = ht.getTable().clone();
        HashTable.SlotState[] statesBefore = ht.getStates().clone();
        int usedSlotsBefore = ht.getUsedSlots();
        int sizeBefore = ht.size();

        boolean result = ht.add(42);

        assertThat(result).isFalse();
        assertThat(ht.getUsedSlots()).isEqualTo(usedSlotsBefore);
        assertThat(ht.size()).isEqualTo(sizeBefore);
        assertThat(ht.getTable()).containsExactly(tableBefore);
        assertThat(ht.getStates()).containsExactly(statesBefore);
    }

    @Test
    @DisplayName("Линейно обрабатываем коллизии")
    void test4() {
        HashTable table = new HashTable(8);

        assertTrue(table.add(1));
        assertTrue(table.add(9));
        assertTrue(table.add(17));

        assertAll(
                () -> assertTrue(table.contains(1)),
                () -> assertTrue(table.contains(9)),
                () -> assertTrue(table.contains(17)),
                () -> assertEquals(3, table.size())
        );
    }

    @Test
    @DisplayName("Проверяем, что элементы с коллизией вставляются в правильные слоты")
    void test5() {
        HashTable ht = new HashTable(8);

        ht.add(2);
        assertThat(ht.getTable()[2]).isEqualTo(2);
        assertThat(ht.getStates()[2]).isEqualTo(HashTable.SlotState.OCCUPIED);

        ht.add(10);
        assertThat(ht.getTable()[3]).isEqualTo(10);
        assertThat(ht.getStates()[3]).isEqualTo(HashTable.SlotState.OCCUPIED);

        ht.add(18);
        assertThat(ht.getTable()[4]).isEqualTo(18);

        assertThat(ht.getUsedSlots()).isEqualTo(3);
    }

    @Test
    @DisplayName("Проверяем состояние слота после добавления элемента")
    void test6() {
        HashTable ht = new HashTable(8);

        ht.add(10);

        Integer[] table = ht.getTable();
        HashTable.SlotState[] states = ht.getStates();

        int insertedIndex = -1;
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null && table[i].equals(10)) {
                insertedIndex = i;
                break;
            }
        }

        assertThat(insertedIndex).isEqualTo(10 % 8);
        assertThat(states[insertedIndex]).isEqualTo(HashTable.SlotState.OCCUPIED);
    }

    @Test
    @DisplayName("Проверяем переиспользование DELETED-слота и сохранение корректности цепочки")
    void test7() {
        HashTable table = new HashTable(8);

        assertTrue(table.add(1));
        assertTrue(table.add(9));
        assertTrue(table.add(17));

        assertTrue(table.remove(9));
        assertFalse(table.contains(9));
        assertTrue(table.contains(17));

        assertTrue(table.add(25));
        assertTrue(table.contains(25));
        assertTrue(table.contains(17));
        assertEquals(3, table.size());
    }

    @Test
    @DisplayName("Удаляем элементы из разных позиций и проверяем состояние слотов")
    void test8() {
        HashTable ht = new HashTable(8);

        ht.add(0);
        ht.add(8);
        ht.add(16);
        ht.add(24);

        assertThat(ht.getStates()[0]).isEqualTo(HashTable.SlotState.OCCUPIED);
        assertThat(ht.getStates()[1]).isEqualTo(HashTable.SlotState.OCCUPIED);
        assertThat(ht.getStates()[2]).isEqualTo(HashTable.SlotState.OCCUPIED);
        assertThat(ht.getStates()[3]).isEqualTo(HashTable.SlotState.OCCUPIED);

        ht.remove(8);
        assertThat(ht.getStates()[1]).isEqualTo(HashTable.SlotState.DELETED);
        assertThat(ht.getTable()[1]).isNull();
        assertThat(ht.size()).isEqualTo(3);

        ht.remove(0);
        assertThat(ht.getStates()[0]).isEqualTo(HashTable.SlotState.DELETED);

        ht.add(32);
        assertThat(ht.getTable()[0]).isEqualTo(32);
    }

    @Test
    @DisplayName("Проверяем, что findInsertIndex возвращает индекс DELETED-слота для нового элемента")
    void test9() {
        HashTable ht = new HashTable(8);

        ht.add(2);
        ht.add(10);
        ht.add(18);

        ht.remove(10);
        assertThat(ht.getStates()[3]).isEqualTo(HashTable.SlotState.DELETED);
        assertThat(ht.getTable()[3]).isNull();

        ht.add(26);

        assertThat(ht.getTable()[3]).isEqualTo(26);
        assertThat(ht.getStates()[3]).isEqualTo(HashTable.SlotState.OCCUPIED);
        assertThat(ht.getUsedSlots()).isEqualTo(3);
    }

    @Test
    @DisplayName("Удаляем несуществующий элемент и null")
    void test10() {
        HashTable table = new HashTable();

        assertFalse(table.remove(10));
        assertFalse(table.remove(null));
        assertEquals(0, table.size());
    }

    @Test
    @DisplayName("Добавляем null и проверяем, что выбрасывается исключение")
    void test11() {
        HashTable table = new HashTable();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> table.add(null));
        assertEquals("value не должно быть null", ex.getMessage());
    }

    @Test
    @DisplayName("Проверяем, что при достижении порога загрузки происходит resize и элементы сохраняются")
    void test12() {
        HashTable table = new HashTable(4, 0.75f);
        int initialCapacity = table.capacity();

        assertTrue(table.add(1));
        assertTrue(table.add(5));
        assertTrue(table.add(9));
        assertTrue(table.add(13));

        assertTrue(table.capacity() > initialCapacity);

        assertAll(
                () -> assertTrue(table.contains(1)),
                () -> assertTrue(table.contains(5)),
                () -> assertTrue(table.contains(9)),
                () -> assertTrue(table.contains(13)),
                () -> assertEquals(4, table.size())
        );
    }

    @Test
    @DisplayName("Проверяем условие для resize и правильность увеличения ёмкости")
    void test13() {
        HashTable ht = new HashTable(4, 0.5f);

        assertThat(ht.needsResize()).isFalse();

        ht.add(1);
        assertThat(ht.needsResize()).isFalse();
        assertThat(ht.getUsedSlots()).isEqualTo(1);

        ht.add(2);
        assertThat(ht.needsResize()).isTrue();

        ht.add(3);
        assertThat(ht.capacity()).isEqualTo(8);
    }

    @Test
    @DisplayName("Проверяем, что конструктор выбрасывает исключение при недопустимых аргументах")
    void test14() {
        assertThrows(IllegalArgumentException.class, () -> new HashTable(0));
        assertThrows(IllegalArgumentException.class, () -> new HashTable(8, 0f));
        assertThrows(IllegalArgumentException.class, () -> new HashTable(8, 1f));
        assertThrows(IllegalArgumentException.class, () -> new HashTable(8, -0.1f));
    }

    @Test
    @DisplayName("contains(null) возвращает false")
    void test15() {
        HashTable table = new HashTable();
        assertFalse(table.contains(null)); // строка 120
    }
}