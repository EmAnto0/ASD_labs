import java.util.Scanner;

public class Lab7_Hitori {

    static int N;           // Размер поля
    static int[][] board;   // Исходное поле с числами
    static int[][] state;   // Состояние: 0 - пусто, 1 - белая (оставляем), 2 - черная (зачеркиваем)

    public static void main(String[] args) {
        // Тестовый пример поля 5x5
        int[][] testBoard = {
            {1, 2, 1, 3, 4},
            {2, 3, 4, 1, 2},
            {3, 4, 2, 4, 1},
            {4, 1, 3, 2, 3},
            {1, 3, 1, 4, 2}
        };
        
        N = testBoard.length;
        board = testBoard;
        state = new int[N][N];

        System.out.println("Исходное поле:");
        printBoard(board);

        // Запускаем рекурсивный поиск решения
        if (solve(0, 0)) {
            System.out.println("\nРешение найдено (X - закрашенные клетки):");
            printSolution();
        } else {
            System.out.println("\nРешения не существует.");
        }
    }

    // Рекурсивная функция поиска (Backtracking)
    static boolean solve(int row, int col) {
        // Если дошли до конца строки, переходим на следующую
        if (col == N) {
            row++;
            col = 0;
        }

        // Если дошли до конца поля, проверяем связность белых клеток
        if (row == N) {
            return isConnected();
        }

        // Пробуем сделать клетку белой (1)
        state[row][col] = 1;
        if (isValid(row, col) && solve(row, col + 1)) {
            return true;
        }

        // Пробуем сделать клетку черной (2)
        state[row][col] = 2;
        if (isValid(row, col) && solve(row, col + 1)) {
            return true;
        }

        // Откат, если ни один вариант не подошел
        state[row][col] = 0;
        return false;
    }

    // Проверка правил Хитори для текущей клетки
    static boolean isValid(int row, int col) {
        // Правило: черные клетки не могут касаться сторонами
        if (state[row][col] == 2) {
            if (row > 0 && state[row - 1][col] == 2) return false;
            if (row < N - 1 && state[row + 1][col] == 2) return false;
            if (col > 0 && state[row][col - 1] == 2) return false;
            if (col < N - 1 && state[row][col + 1] == 2) return false;
        }

        // Правило: в строке и столбце не должно быть одинаковых белых чисел
        if (state[row][col] == 1) {
            // Проверка по строке
            for (int j = 0; j < N; j++) {
                if (j != col && state[row][j] == 1 && board[row][j] == board[row][col]) {
                    return false;
                }
            }
            // Проверка по столбцу
            for (int i = 0; i < N; i++) {
                if (i != row && state[i][col] == 1 && board[i][col] == board[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }

    // Проверка связности белых клеток (все белые клетки должны быть в одной компоненте связности)
    static boolean isConnected() {
        boolean[][] visited = new boolean[N][N];
        int startRow = -1, startCol = -1;

        // Ищем первую белую клетку, чтобы начать обход
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (state[i][j] != 2) { // Если это не черная клетка
                    startRow = i;
                    startCol = j;
                    break;
                }
            }
            if (startRow != -1) break;
        }

        if (startRow == -1) return false; // Нет белых клеток (не должно происходить в Хитори)

        // Запускаем обход в глубину (DFS) от первой белой клетки
        dfs(startRow, startCol, visited);

        // Проверяем, что все белые клетки были посещены
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (state[i][j] != 2 && !visited[i][j]) {
                    return false; // Найдена изолированная белая клетка
                }
            }
        }
        return true;
    }

    // Вспомогательный метод DFS для проверки связности
    static void dfs(int r, int c, boolean[][] visited) {
        if (r < 0 || r >= N || c < 0 || c >= N) return; // Выход за границы
        if (state[r][c] == 2) return; // Черная клетка — препятствие
        if (visited[r][c]) return; // Уже посещена

        visited[r][c] = true;

        // Идем в 4 стороны
        dfs(r - 1, c, visited);
        dfs(r + 1, c, visited);
        dfs(r, c - 1, visited);
        dfs(r, c + 1, visited);
    }

    // Печать исходного поля
    static void printBoard(int[][] b) {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                System.out.print(b[i][j] + " ");
            }
            System.out.println();
        }
    }

    // Печать решения
    static void printSolution() {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (state[i][j] == 2) {
                    System.out.print("X ");
                } else {
                    System.out.print(board[i][j] + " ");
                }
            }
            System.out.println();
        }
    }
}