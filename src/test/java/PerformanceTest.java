import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.io.*;

public class PerformanceTest {

    static class Measurement {
        long timeNanos;
        int operations;
        int elementIndex;
        int elementValue;

        Measurement(long timeNanos, int operations, int elementIndex, int elementValue) {
            this.timeNanos = timeNanos;
            this.operations = operations;
            this.elementIndex = elementIndex;
            this.elementValue = elementValue;
        }
    }

    static class Statistics {
        double avgTimeNanos;
        double avgOperations;
        long minTimeNanos;
        long maxTimeNanos;
        int minOperations;
        int maxOperations;

        Statistics(List<Measurement> measurements) {
            if (measurements.isEmpty()) {
                avgTimeNanos = 0;
                avgOperations = 0;
                minTimeNanos = 0;
                maxTimeNanos = 0;
                minOperations = 0;
                maxOperations = 0;
                return;
            }

            double timeSum = 0;
            double opsSum = 0;
            minTimeNanos = Long.MAX_VALUE;
            maxTimeNanos = Long.MIN_VALUE;
            minOperations = Integer.MAX_VALUE;
            maxOperations = Integer.MIN_VALUE;

            for (Measurement m : measurements) {
                timeSum += m.timeNanos;
                opsSum += m.operations;
                minTimeNanos = Math.min(minTimeNanos, m.timeNanos);
                maxTimeNanos = Math.max(maxTimeNanos, m.timeNanos);
                minOperations = Math.min(minOperations, m.operations);
                maxOperations = Math.max(maxOperations, m.operations);
            }

            avgTimeNanos = timeSum / measurements.size();
            avgOperations = opsSum / measurements.size();
        }

        void print(String operationName) {
            System.out.println("\nстатистика для \"" + operationName + "\":");
            System.out.println("   среднее время: " + String.format("%.2f", avgTimeNanos) + " нс");
            System.out.println("   среднее число операций: " + String.format("%.2f", avgOperations));
            System.out.println("   минимум времени: " + minTimeNanos + " нс");
            System.out.println("   максимум времени: " + maxTimeNanos + " нс");
            System.out.println("   минимум операций: " + minOperations);
            System.out.println("   максимум операций: " + maxOperations);
        }
    }

    public static void main(String[] args) {

        System.out.println("генерация тестовых данных...");
        int[] data = generateRandomArray(10000, 0, 100000);
        System.out.println("сгенерировано " + data.length + " случайных чисел\n");

        System.out.println("вставка " + data.length + " элементов...");
        List<Measurement> insertMeasurements = new ArrayList<>();
        FibonacciHeap heap = new FibonacciHeap();

        long totalInsertStart = System.nanoTime();

        for (int i = 0; i < data.length; i++) {
            heap.resetOperationCount();
            long start = System.nanoTime();
            heap.insert(data[i]);
            long end = System.nanoTime();
            insertMeasurements.add(new Measurement(end - start, heap.getOperationCount(), i, data[i]));
        }

        long totalInsertEnd = System.nanoTime();
        Statistics insertStats = new Statistics(insertMeasurements);

        saveToCSV("insert_results.csv", insertMeasurements, "вставка");
        System.out.println("результаты вставки сохранены в insert_results.csv");

        insertStats.print("вставка");
        System.out.printf("общее время вставки: %.2f мс\n",
                (totalInsertEnd - totalInsertStart) / 1_000_000.0);
        System.out.printf("среднее время на элемент: %.2f нс\n\n", insertStats.avgTimeNanos);

        System.out.println("поиск 100 случайных элементов...");

        Random rand = new Random();
        Set<Integer> uniqueIndices = new HashSet<>();
        while (uniqueIndices.size() < 100) {
            uniqueIndices.add(rand.nextInt(data.length));
        }
        List<Integer> searchIndices = new ArrayList<>(uniqueIndices);

        List<Measurement> searchMeasurements = new ArrayList<>();

        for (int idx : searchIndices) {
            heap.resetOperationCount();
            int targetValue = data[idx];
            long start = System.nanoTime();
            boolean found = heap.search(targetValue);
            long end = System.nanoTime();
            searchMeasurements.add(new Measurement(end - start, heap.getOperationCount(), idx, targetValue));

            if (!found) {
                System.out.println("значение " + targetValue + " не найдено");
            }
        }

        Statistics searchStats = new Statistics(searchMeasurements);

        saveToCSV("search_results.csv", searchMeasurements, "поиск");
        System.out.println("результаты поиска сохранены в search_results.csv");

        searchStats.print("поиск");
        System.out.println();

        System.out.println(" удаление 1000 случайных элементов...");

        FibonacciHeap deleteHeap = new FibonacciHeap();
        List<FibonacciHeap.Node> nodeList = new ArrayList<>();
        List<Integer> nodeValues = new ArrayList<>();

        for (int i = 0; i < 1500; i++) {
            int val = data[rand.nextInt(data.length)];
            FibonacciHeap.Node node = deleteHeap.insertAndReturnNode(val);
            nodeList.add(node);
            nodeValues.add(val);
        }

        List<Measurement> deleteMeasurements = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            deleteHeap.resetOperationCount();
            long start = System.nanoTime();
            deleteHeap.delete(nodeList.get(i));
            long end = System.nanoTime();
            deleteMeasurements.add(new Measurement(end - start, deleteHeap.getOperationCount(), i, nodeValues.get(i)));
        }

        Statistics deleteStats = new Statistics(deleteMeasurements);

        saveToCSV("delete_results.csv", deleteMeasurements, "удаление");
        System.out.println("результаты удаления сохранены в delete_results.csv");

        deleteStats.print("удаление");
        System.out.println();

        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("итоговые результаты");
        System.out.println("════════════════════════════════════════════════════════════════\n");

        System.out.println("┌─────────────┬──────────────────────┬───────────────────────────┐");
        System.out.println("│  операция   │  среднее время (нс)   │  среднее число операций    │");
        System.out.println("├─────────────┼──────────────────────┼───────────────────────────┤");
        System.out.printf("│  вставка    │ %20.2f │ %25.2f │\n",
                insertStats.avgTimeNanos, insertStats.avgOperations);
        System.out.printf("│  поиск      │ %20.2f │ %25.2f │\n",
                searchStats.avgTimeNanos, searchStats.avgOperations);
        System.out.printf("│  удаление   │ %20.2f │ %25.2f │\n",
                deleteStats.avgTimeNanos, deleteStats.avgOperations);
        System.out.println("└─────────────┴──────────────────────┴───────────────────────────┘\n");

        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("сравнение с теорией");
        System.out.println("════════════════════════════════════════════════════════════════\n");

        double theoreticalLog = Math.log(10000) / Math.log(2);

        System.out.println("┌─────────────┬───────────────────┬───────────────────────────────┐");
        System.out.println("│  операция   │  теория           │  эксперимент                   │");
        System.out.println("├─────────────┼───────────────────┼───────────────────────────────┤");
        System.out.printf("│  вставка    │  o(1)             │  ~%d нс / %.1f опер.    │\n",
                (int)insertStats.avgTimeNanos, insertStats.avgOperations);
        System.out.printf("│  поиск      │  o(n)             │  ~%d нс / %.1f опер.    │\n",
                (int)searchStats.avgTimeNanos, searchStats.avgOperations);
        System.out.printf("│  удаление   │  o(log n) ≈ %.1f  │  ~%d нс / %.1f опер.    │\n",
                theoreticalLog, (int)deleteStats.avgTimeNanos, deleteStats.avgOperations);
        System.out.println("└─────────────┴───────────────────┴───────────────────────────────┘\n");

        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("выводы");
        System.out.println("════════════════════════════════════════════════════════════════\n");

        System.out.println("вставка работает за константное время (~" +
                String.format("%.0f", insertStats.avgTimeNanos) + " нс)");
        System.out.println("поиск работает за линейное время o(n) (~" +
                String.format("%.0f", searchStats.avgTimeNanos) + " нс)");
        System.out.println("удаление работает за логарифмическое время (~" +
                String.format("%.0f", deleteStats.avgOperations) + " операций, теория ≈13)");

        System.out.println("\nразмер кучи после всех операций: " + heap.getSize());
        System.out.println("минимальный элемент: " + heap.findMin());

        System.out.println("\nвсе результаты сохранены в csv файлы:");
        System.out.println("  - insert_results.csv  (10000 записей)");
        System.out.println("  - search_results.csv  (100 записей)");
        System.out.println("  - delete_results.csv  (1000 записей)");
    }

    private static void saveToCSV(String filename, List<Measurement> measurements, String operationType) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            StringBuilder sb = new StringBuilder();
            sb.append("номер_операции,индекс_элемента,значение_элемента,время_нс,количество_операций,тип_операции\n");

            for (int i = 0; i < measurements.size(); i++) {
                Measurement m = measurements.get(i);
                sb.append(i + 1).append(",");
                sb.append(m.elementIndex).append(",");
                sb.append(m.elementValue).append(",");
                sb.append(m.timeNanos).append(",");
                sb.append(m.operations).append(",");
                sb.append(operationType).append("\n");
            }

            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("ошибка при сохранении файла " + filename + ": " + e.getMessage());
        }
    }

    private static int[] generateRandomArray(int size, int min, int max) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = ThreadLocalRandom.current().nextInt(min, max);
        }
        return array;
    }
}