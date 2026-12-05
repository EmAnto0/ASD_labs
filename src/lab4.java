import java.util.ArrayList;
import java.util.List;

// Класс, описывающий узел N-дерева
class TreeNode {
    int value;              // Номер вершины
    List<TreeNode> children; // Список потомков

    public TreeNode(int value) {
        this.value = value;
        this.children = new ArrayList<>();
    }

    // Метод для добавления потомка
    public void addChild(TreeNode child) {
        this.children.add(child);
    }
}

public class lab4 {

    // Рекурсивный поиск минимальной глубины листа (расстояния от корня)
    public static int findMinLeafDepth(TreeNode node) {
        if (node == null) return Integer.MAX_VALUE;

        // Если узел не имеет потомков, значит это лист (глубина 0)
        if (node.children.isEmpty()) {
            return 0;
        }

        // Ищем минимум среди глубин всех детей и прибавляем 1 (ребро до ребенка)
        int minDepth = Integer.MAX_VALUE;
        for (TreeNode child : node.children) {
            minDepth = Math.min(minDepth, findMinLeafDepth(child));
        }

        return 1 + minDepth;
    }

    // Рекурсивное удаление листьев на заданной глубине
    public static void removeLeavesAtDepth(TreeNode node, int currentDepth, int targetDepth) {
        if (node == null) return;

        // Идем по детям в обратном порядке
        for (int i = node.children.size() - 1; i >= 0; i--) {
            TreeNode child = node.children.get(i);

            // Если это лист и мы достигли нужной глубины, удаляем его
            if (child.children.isEmpty() && (currentDepth + 1) == targetDepth) {
                node.children.remove(i);
            } else {
                // Иначе спускаемся глубже
                removeLeavesAtDepth(child, currentDepth + 1, targetDepth);
            }
        }
    }

    // Вывод дерева
    public static void printTree(TreeNode node, String prefix, boolean isTail) {
        if (node == null) return;
        System.out.println(prefix + (isTail ? "└── " : "├── ") + node.value);

        for (int i = 0; i < node.children.size() - 1; i++) {
            printTree(node.children.get(i), prefix + (isTail ? "    " : "│   "), false);
        }
        if (node.children.size() > 0) {
            printTree(node.children.get(node.children.size() - 1), prefix + (isTail ? "    " : "│   "), true);
        }
    }

    public static void main(String[] args) {
        // Создаем тестовое дерево
        //          1
        //       /  |  \
        //      2   3   4
        //     / \      |
        //    5   6     7
        //   /
        //  8
        TreeNode root = new TreeNode(1);
        TreeNode n2 = new TreeNode(2);
        TreeNode n3 = new TreeNode(3);
        TreeNode n4 = new TreeNode(4);

        root.addChild(n2);
        root.addChild(n3);
        root.addChild(n4);

        n2.addChild(new TreeNode(5));
        n2.addChild(new TreeNode(6));
        n4.addChild(new TreeNode(7));

        TreeNode n5 = n2.children.get(0); // Узел 5
        n5.addChild(new TreeNode(8));

        System.out.println("Исходное дерево:");
        printTree(root, "", true);

        // Ищем минимальную глубину листа
        // В данном дереве листья: 3 (глубина 1), 8 (глубина 3), 6 (глубина 2), 7 (глубина 2)
        int minDepth = findMinLeafDepth(root);
        System.out.println("\nМинимальная глубина листа от корня: " + minDepth);

        // Удаляем листья на этой глубине
        removeLeavesAtDepth(root, 0, minDepth);

        System.out.println("\nДерево после удаления самых близких к корню листьев:");
        printTree(root, "", true);
    }
}