import java.util.ArrayList;
import java.util.List;

public class lab6 {

    // Основной метод решения задачи
    public static void solve(int[] stones) {
        if (stones == null || stones.length == 0) {
            System.out.println("Нет камней для разбиения.");
            return;
        }

        // Считаем общий вес всех камней
        int totalWeight = 0;
        for (int stone : stones) {
            totalWeight += stone;
        }
        System.out.println("Общий вес камней: " + totalWeight);

        // Создаем массив dp, где dp[i] = true, если можно набрать вес i
        // Максимальный интересующий нас вес - это половина общего
        int halfWeight = totalWeight / 2;
        boolean[] dp = new boolean[halfWeight + 1];
        dp[0] = true; // Вес 0 можно набрать всегда (ничего не берем)

        // Массив для восстановления ответа (какие камни вошли в первую кучу)
        List<List<Integer>> path = new ArrayList<>();
        for (int i = 0; i <= halfWeight; i++) {
            path.add(new ArrayList<>());
        }

        // Перебираем каждый камень
        for (int stone : stones) {
            // Идем с конца (от halfWeight до stone), чтобы не взять один камень дважды
            for (int j = halfWeight; j >= stone; j--) {
                // Если вес (j - stone) был достижим, значит теперь достижим и вес j
                if (!dp[j] && dp[j - stone]) {
                    dp[j] = true;
                    // Копируем путь для веса (j - stone) и добавляем текущий камень
                    path.get(j).addAll(path.get(j - stone));
                    path.get(j).add(stone);
                }
            }
        }

        // Ищем максимальный вес, который не превышает половину общего
        int bestWeight1 = 0;
        for (int i = halfWeight; i >= 0; i--) {
            if (dp[i]) {
                bestWeight1 = i;
                break;
            }
        }
        
        // Вторая куча - это всё остальное
        int bestWeight2 = totalWeight - bestWeight1;

        // Формируем списки камней для первой кучи
        List<Integer> heap1 = new ArrayList<>(path.get(bestWeight1));
        
        // Формируем списки камней для второй кучи (берем все камни, кроме тех, что в heap1)
        List<Integer> heap2 = new ArrayList<>();
        List<Integer> tempStones = new ArrayList<>();
        for (int stone : stones) {
            tempStones.add(stone);
        }
        
        // Удаляем из временного списка камни, которые ушли в первую кучу
        for (Integer stone : heap1) {
            tempStones.remove(stone);
        }
        heap2.addAll(tempStones);

        // Вычисляем отношение весов
        double ratio;
        if (bestWeight1 == 0) {
            ratio = Double.MAX_VALUE; // Защита от деления на ноль
        } else {
            ratio = (double) Math.max(bestWeight1, bestWeight2) / Math.min(bestWeight1, bestWeight2);
        }

        // Вывод результатов
        System.out.println("Куча 1 (вес " + bestWeight1 + "): " + heap1);
        System.out.println("Куча 2 (вес " + bestWeight2 + "): " + heap2);
        System.out.printf("Отношение весов: %.2f\n", ratio);

        // Проверка условия: отличаются ли веса не более чем в 1.5 раза
        if (ratio <= 1.5) {
            System.out.println("Результат: Разбиение возможно.");
        } else {
            System.out.println("Результат: Разбиение невозможно (отношение больше 1.5).");
        }
    }

    public static void main(String[] args) {
        System.out.println("Тест 1");
        int[] stones1 = {10, 20, 30, 40, 50}; 
        solve(stones1);

        System.out.println("\nТест 2");
        int[] stones2 = {100, 1, 1, 1, 1, 1}; 
        solve(stones2);

        System.out.println("\nТест 3");
        int[] stones3 = {15, 10}; 
        solve(stones3);
    }
}