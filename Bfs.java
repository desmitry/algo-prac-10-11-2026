import java.util.Arrays;

// Поиск в ширину по графу клеток: кратчайший путь в шагах, модель не нужна, только соседи.
public class Bfs {
    record Result(int[] path, int processed) {}

    static Result run(Maze m) {
        int n = m.count();
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        boolean[] seen = new boolean[n];
        int[] queue = new int[n];
        int head = 0, tail = 0, processed = 0;
        queue[tail++] = m.start;
        seen[m.start] = true;
        while (head < tail) {
            int v = queue[head++];
            processed++;
            if (v == m.goal) return new Result(Maze.pathFrom(parent, v), processed);
            for (int a = 0; a < 4; a++) {
                int u = m.move(v, a);   // в стену move вернёт v, а он уже seen
                if (!seen[u]) {
                    seen[u] = true;
                    parent[u] = v;
                    queue[tail++] = u;
                }
            }
        }
        return new Result(new int[0], processed);
    }
}
