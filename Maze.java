import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntUnaryOperator;

// Лабиринт из комнат rows x cols: '#' стена, S в (1,1), G в правом нижнем углу.
// Генератор и ГПСЧ те же, что в визуализации курса, поэтому без доп. проходов
// лабиринт с тем же seed совпадает с ней клетка в клетку.
public class Maze {
    // действия: вверх, вниз, влево, вправо
    static final int[] DY = {-1, 1, 0, 0};
    static final int[] DX = {0, 0, -1, 1};

    final char[][] grid;
    final int[][] id;   // номер состояния клетки, -1 для стены
    final int[] x, y;   // координаты состояния по номеру
    final int start, goal;

    // линейный конгруэнтный генератор, как random() в визуализации
    static class Lcg {
        long state;

        Lcg(long seed) {
            state = seed == 0 ? 1 : seed & 0xFFFFFFFFL;
        }

        double next() {
            state = (state * 1664525 + 1013904223) & 0xFFFFFFFFL;
            return state / 4294967296.0;
        }
    }

    Maze(int rows, int cols, int braidPercent, long seed) {
        Lcg rnd = new Lcg(seed);
        int h = 2 * rows + 1, w = 2 * cols + 1;
        grid = new char[h][w];
        for (char[] row : grid) Arrays.fill(row, '#');

        // DFS с возвратом: остовное дерево комнат, путь между любыми двумя единственный
        boolean[][] visited = new boolean[rows][cols];
        int[] stack = new int[rows * cols];
        int top = 0;
        stack[top++] = 0;
        visited[0][0] = true;
        grid[1][1] = '.';
        int[] choices = new int[4];
        while (top > 0) {
            int r = stack[top - 1] / cols, c = stack[top - 1] % cols, n = 0;
            for (int a = 0; a < 4; a++) {
                int nr = r + DY[a], nc = c + DX[a];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc]) choices[n++] = nr * cols + nc;
            }
            if (n == 0) {
                top--;
                continue;
            }
            int next = choices[(int) (rnd.next() * n)], nr = next / cols, nc = next % cols;
            visited[nr][nc] = true;
            grid[r + nr + 1][c + nc + 1] = '.';   // стена между комнатами
            grid[2 * nr + 1][2 * nc + 1] = '.';
            stack[top++] = next;
        }

        // доп. проходы: сносим стену между соседними комнатами, появляются циклы и обходные пути
        double p = braidPercent / 100.0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int gy = 2 * r + 1, gx = 2 * c + 1;
                if (c + 1 < cols && grid[gy][gx + 1] == '#' && rnd.next() < p) grid[gy][gx + 1] = '.';
                if (r + 1 < rows && grid[gy + 1][gx] == '#' && rnd.next() < p) grid[gy + 1][gx] = '.';
            }
        }
        grid[1][1] = 'S';
        grid[h - 2][w - 2] = 'G';

        id = new int[h][w];
        int n = 0;
        for (int i = 0; i < h; i++)
            for (int j = 0; j < w; j++) id[i][j] = grid[i][j] == '#' ? -1 : n++;
        x = new int[n];
        y = new int[n];
        for (int i = 0; i < h; i++)
            for (int j = 0; j < w; j++)
                if (id[i][j] >= 0) {
                    x[id[i][j]] = j;
                    y[id[i][j]] = i;
                }
        start = id[1][1];
        goal = id[h - 2][w - 2];
    }

    int count() {
        return x.length;
    }

    // модель среды: удар в стену оставляет агента на месте
    int move(int s, int a) {
        int to = id[y[s] + DY[a]][x[s] + DX[a]];
        return to >= 0 ? to : s;
    }

    // шаг стоит -1, вход в цель +100 и конец эпизода
    double reward(int next) {
        return next == goal ? 100 : -1;
    }

    static int[] pathFrom(int[] parent, int v) {
        int len = 0;
        for (int u = v; u != -1; u = parent[u]) len++;
        int[] path = new int[len];
        for (int u = v; u != -1; u = parent[u]) path[--len] = u;
        return path;
    }

    // проходит по детерминированной политике от S; пустой массив, если политика зациклилась или не знает хода
    int[] follow(IntUnaryOperator policy) {
        int[] parent = new int[count()];
        Set<Integer> seen = new HashSet<>();
        int s = start, prev = -1;
        while (seen.add(s)) {
            parent[s] = prev;
            if (s == goal) return pathFrom(parent, s);
            int a = policy.applyAsInt(s);
            if (a < 0) return new int[0];
            prev = s;
            s = move(s, a);
        }
        return new int[0];
    }

    String render(int[] path) {
        char[][] g = new char[grid.length][];
        for (int i = 0; i < grid.length; i++) g[i] = grid[i].clone();
        for (int s : path) if (g[y[s]][x[s]] == '.') g[y[s]][x[s]] = '*';
        StringBuilder sb = new StringBuilder();
        for (char[] row : g) sb.append(row).append('\n');
        return sb.toString();
    }
}
