import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Lab8_FernLeaf extends JPanel {

    private int maxDepth;
    private Random random = new Random();

    public Lab8_FernLeaf(int depth) {
        this.maxDepth = depth;
        this.setBackground(new Color(200, 255, 200)); // Темный фон
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int startX = getWidth() / 2;
        int startY = getHeight() - 50;
        double startAngle = -Math.PI / 2;
        double initialLength = getHeight() * 0.75;

        drawTree(g2d, startX, startY, startAngle, initialLength, 0);
    }

    private void drawTree(Graphics2D g, double x, double y, double angle, double length, int depth) {
        if (depth >= maxDepth || length < 10) {
            return;
        }

        // Вычисляем конец текущего ствола
        double endX = x + length * Math.cos(angle);
        double endY = y + length * Math.sin(angle);

        // Рисуем центральный ствол
        g.setColor(new Color(101, 67, 33)); // Коричневый
        if (depth > 0) {
            g.setColor(new Color(40, 130, 40)); // Темно-зеленый
        }
        g.setStroke(new BasicStroke((float) (maxDepth - depth) * 1.5f + 1f));
        g.drawLine((int) x, (int) y, (int) endX, (int) endY);

        // Количество веток на этом стволе (увеличим, так как они теперь по одной)
        int branchesCount = 16; 

        for (int i = 1; i <= branchesCount; i++) {
            // Позиция вдоль ствола (от 0.0 до 1.0)
            double t = (double) i / (branchesCount + 1);
            
            // Точка на стволе
            double lx = x + length * t * Math.cos(angle);
            double ly = y + length * t * Math.sin(angle);

            // Формула для треугольного силуэта
            double branchLength = length * 0.65 * Math.pow(1.0 - t, 1.1); 

            double randomLenOffset = 0.9 + random.nextDouble() * 0.2;
            branchLength *= randomLenOffset;

            if (branchLength < 3) continue;

            // Наклон вниз
            double downwardTilt = Math.PI / 36; 
            
            // ЧЕРЕДОВАНИЕ СТОРОН: 
            // Если i нечетное (1, 3, 5...) - ветка влево
            // Если i четное (2, 4, 6...) - ветка вправо
            double branchAngle;
            if (i % 2 != 0) {
                branchAngle = angle - Math.PI / 2 + downwardTilt; // Влево
            } else {
                branchAngle = angle + Math.PI / 2 - downwardTilt; // Вправо
            }

            drawBranch(g, lx, ly, branchAngle, branchLength, depth + 1);
        }
    }

    // Метод для рисования ветки
    private void drawBranch(Graphics2D g, double x, double y, double angle, double length, int depth) {
        if (depth >= maxDepth || length < 3) {
            return;
        }

        double endX = x + length * Math.cos(angle);
        double endY = y + length * Math.sin(angle);

        g.setColor(new Color(60, 180, 60)); // Светло-зеленый
        g.setStroke(new BasicStroke((float) (maxDepth - depth) * 0.8f + 0.5f));
        g.drawLine((int) x, (int) y, (int) endX, (int) endY);

        // Если это не последняя глубина, то на ветке тоже растут веточки (тоже поочередно)
        if (depth < maxDepth - 1) {
            int subBranchesCount = 6; 
            for (int i = 1; i <= subBranchesCount; i++) {
                double t = (double) i / (subBranchesCount + 1);
                double subX = x + length * t * Math.cos(angle);
                double subY = y + length * t * Math.sin(angle);
                
                double subLength = length * 0.45 * Math.pow(1.0 - t, 1.1);

                if (subLength < 2) continue;

                double downwardTilt = Math.PI / 36;

                // Чередование сторон для маленьких веточек
                double subAngle;
                if (i % 2 != 0) {
                    subAngle = angle - Math.PI / 2 + downwardTilt;
                } else {
                    subAngle = angle + Math.PI / 2 - downwardTilt;
                }

                drawBranch(g, subX, subY, subAngle, subLength, depth + 1);
            }
        }
    }

    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        System.out.print("Введите глубину рекурсии для ёлки (рекомендуется 3-5): ");
        int depth = scanner.nextInt();

        JFrame frame = new JFrame("Фрактальная Ёлка (Глубина: " + depth + ")");
        Lab8_FernLeaf treePanel = new Lab8_FernLeaf(depth);
        
        frame.add(treePanel);
        frame.setSize(800, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}