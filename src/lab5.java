public class lab5 {

    // Класс для хранения элемента таблицы
    static class HashEntry {
        String key;       // Ключ (номер телефона)
        String value;     // Значение (ФИО)
        boolean isDeleted; // Флаг удаления (для корректной работы открытой адресации)

        public HashEntry(String key, String value) {
            this.key = key;
            this.value = value;
            this.isDeleted = false;
        }
    }

    private HashEntry[] table;
    private int capacity;     // Текущий размер таблицы
    private int size;         // Количество реальных элементов
    private int deletedCount; // Количество удаленных элементов
    private static final double LOAD_FACTOR = 0.75; // Порог для рехеширования

    public lab5(int initialCapacity) {
        this.capacity = getNextPrime(initialCapacity); // Размер таблицы всегда простое число
        this.table = new HashEntry[capacity];
        this.size = 0;
        this.deletedCount = 0;
    }

    // Хэш-функция умножения (метод Кнута)
    private int hash(String key) {
        // Получаем числовой хэш строки и делаем его положительным
        int hashCode = key.hashCode() & 0x7FFFFFFF;

        // Умножаем на константу золотого сечения и берем младшие 32 бита
        long A = 2654435761L; 
        long product = (A * hashCode) & 0xFFFFFFFFL;

        // Умножаем на размер таблицы и сдвигаем биты (аналог умножения на m)
        return (int) ((product * capacity) >>> 32);
    }

    // Вставка элемента
    public void insert(String key, String value) {
        // Проверяем, не пора ли расширять таблицу
        if ((double)(size + deletedCount) / capacity >= LOAD_FACTOR) {
            rehash();
        }

        int hashIndex = hash(key);
        int step = 1;

        // Квадратичное опробование: ищем свободную ячейку шагами 1, 4, 9, 16...
        while (table[hashIndex] != null && !table[hashIndex].isDeleted && !table[hashIndex].key.equals(key)) {
            hashIndex = (hashIndex + step * step) % capacity;
            step++;
        }

        // Если нашли существующий ключ, обновляем его значение
        if (table[hashIndex] != null && !table[hashIndex].isDeleted && table[hashIndex].key.equals(key)) {
            table[hashIndex].value = value;
        } else {
            // Иначе вставляем новый элемент
            if (table[hashIndex] == null) {
                size++;
            } else if (table[hashIndex].isDeleted) {
                size++;
                deletedCount--;
            }
            table[hashIndex] = new HashEntry(key, value);
        }
    }

    // Поиск элемента по ключу
    public String search(String key) {
        int hashIndex = hash(key);
        int step = 1;
        int startIndex = hashIndex;

        // Ищем до тех пор, пока не наткнемся на пустую ячейку
        while (table[hashIndex] != null) {
            if (!table[hashIndex].isDeleted && table[hashIndex].key.equals(key)) {
                return table[hashIndex].value; // Элемент найден
            }
            hashIndex = (hashIndex + step * step) % capacity;
            step++;

            // Защита от бесконечного цикла, если таблица заполнена
            if (hashIndex == startIndex) break;
        }
        return null; // Элемент не найден
    }

    // Удаление элемента (ленивое удаление)
    public boolean remove(String key) {
        int hashIndex = hash(key);
        int step = 1;
        int startIndex = hashIndex;

        while (table[hashIndex] != null) {
            if (!table[hashIndex].isDeleted && table[hashIndex].key.equals(key)) {
                table[hashIndex].isDeleted = true; // Помечаем как удаленный
                size--;
                deletedCount++;
                return true;
            }
            hashIndex = (hashIndex + step * step) % capacity;
            step++;

            if (hashIndex == startIndex) break;
        }
        return false;
    }

    // Рехеширование: создание новой таблицы и перекладывание элементов
    private void rehash() {
        System.out.println("Запуск рехеширования (таблица заполнена)...");
        HashEntry[] oldTable = table;

        // Увеличиваем размер в 2 раза и ищем следующее простое число
        capacity = getNextPrime(capacity * 2);
        table = new HashEntry[capacity];
        size = 0;
        deletedCount = 0;

        // Переносим все актуальные элементы в новую таблицу
        for (HashEntry entry : oldTable) {
            if (entry != null && !entry.isDeleted) {
                insert(entry.key, entry.value);
            }
        }
        System.out.println("Рехеширование завершено. Новый размер таблицы: " + capacity);
    }

    // Вывод текущего состояния таблицы на экран
    public void printTable() {
        System.out.println("Состояние таблицы (размер: " + capacity + ", элементов: " + size + "):");
        for (int i = 0; i < capacity; i++) {
            if (table[i] == null) {
                System.out.println(i + ": [Пусто]");
            } else if (table[i].isDeleted) {
                System.out.println(i + ": [Удалено] (Ключ: " + table[i].key + ")");
            } else {
                System.out.println(i + ": " + table[i].key + " -> " + table[i].value);
            }
        }
        System.out.println();
    }

    // Проверка, является ли число простым
    private static boolean isPrime(int n) {
        if (n <= 1) return false;
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    // Поиск следующего простого числа
    private static int getNextPrime(int n) {
        if (n % 2 == 0) n++;
        while (!isPrime(n)) {
            n += 2;
        }
        return n;
    }

    public static void main(String[] args) {
        // Создаем таблицу с начальным размером 7
        lab5 hashTable = new lab5(7);

        System.out.println("Добавление элементов:");
        hashTable.insert("89111234567", "Иванов И.И.");
        hashTable.insert("89219876543", "Петров П.П.");
        hashTable.insert("89035553322", "Сидоров С.С.");
        hashTable.insert("89990001122", "Кузнецов К.К.");
        hashTable.insert("89663334455", "Смирнов С.С.");
        hashTable.printTable();

        System.out.println("Поиск абонента 89219876543: " + hashTable.search("89219876543"));
        System.out.println("Поиск абонента 80000000000: " + hashTable.search("80000000000"));
        System.out.println();

        System.out.println("Удаление абонента 89111234567:");
        hashTable.remove("89111234567");
        hashTable.printTable();

        System.out.println("Добавление новых элементов (ожидаем рехеширование):");
        hashTable.insert("89110000001", "Васечкин В.В.");
        hashTable.insert("89110000002", "Пупкин В.В.");
        hashTable.insert("89110000003", "Захаров З.З.");
        
        hashTable.printTable();
    }
}