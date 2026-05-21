/**
 * Простой пример использования Фибоначчиевой кучи
 * Демонстрирует основные операции
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация работы Фибоначчиевой кучи ===\n");

        // Создаем кучу
        FibonacciHeap heap = new FibonacciHeap();

        // Вставляем элементы
        System.out.println("1. Вставка элементов: 5, 3, 8, 1, 6");
        heap.insert(5);
        heap.insert(3);
        heap.insert(8);
        heap.insert(1);
        heap.insert(6);

        // Выводим структуру
        heap.printStructure();

        // Поиск минимума
        System.out.println("\n2. Минимальный элемент: " + heap.findMin());

        // Поиск элемента
        System.out.println("3. Поиск элемента 6: " + (heap.search(6) ? "найден" : "не найден"));
        System.out.println("   Поиск элемента 10: " + (heap.search(10) ? "найден" : "не найден"));

        // Извлечение минимума
        System.out.println("\n4. Извлечение минимума: " + heap.extractMin());
        System.out.println("   Новый минимум: " + heap.findMin());

        // Удаление элемента (нужна ссылка на узел)
        System.out.println("\n5. Удаление элемента 6 (сначала вставляем с сохранением ссылки)");
        FibonacciHeap.Node nodeToDelete = heap.insertAndReturnNode(6);
        System.out.println("   Удаляем узел со значением: " + nodeToDelete.key);
        heap.delete(nodeToDelete);
        System.out.println("   Поиск 6 после удаления: " + (heap.search(6) ? "найден" : "не найден"));

        // Итоговое состояние
        System.out.println("\n6. Итоговое состояние кучи:");
        heap.printStructure();

        System.out.println("\n=== Демонстрация завершена ===");
    }
}