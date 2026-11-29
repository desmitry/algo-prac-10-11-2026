// Табличный Q-learning: агент не знает модели, учится только на своих переходах.
// Q(s,a) += alpha * (r + gamma * max Q(s',.) - Q(s,a)), действия epsilon-жадно.
public class QLearning {
    static final double ALPHA = 0.5, GAMMA = 0.95, EPS_DECAY = 0.99, EPS_MIN = 0.05;
    static final int MAX_STEPS = 300;   // лимит шагов эпизода, иначе эпизод неуспешный

    record Result(int[] path, long steps, int successes, int episodes, int firstOptimal) {}

    static Result run(Maze m, int episodes, long seed, int optimalLength) {
        Maze.Lcg rnd = new Maze.Lcg(seed + 101);   // как resetAlgorithm() в визуализации
        int n = m.count();
        double[][] q = new double[n][4];
        int[] visits = new int[n];
        double eps = 1;
        long steps = 0;
        int successes = 0, firstOptimal = -1;
        for (int e = 1; e <= episodes; e++) {
            int s = m.start;
            for (int k = 0; k < MAX_STEPS; k++) {
                int a = choose(q[s], eps, rnd);
                int to = m.move(s, a);
                double r = m.reward(to);
                double target = r + (to == m.goal ? 0 : GAMMA * max(q[to]));
                q[s][a] += ALPHA * (target - q[s][a]);
                visits[s]++;
                steps++;
                s = to;
                if (s == m.goal) {
                    successes++;
                    break;
                }
            }
            eps = Math.max(EPS_MIN, eps * EPS_DECAY);
            if (firstOptimal < 0 && greedy(m, q, visits).length - 1 == optimalLength) firstOptimal = e;
        }
        return new Result(greedy(m, q, visits), steps, successes, episodes, firstOptimal);
    }

    private static int choose(double[] row, double eps, Maze.Lcg rnd) {
        if (rnd.next() < eps) return (int) (rnd.next() * 4);
        double best = max(row);
        int[] ties = new int[4];
        int t = 0;
        for (int a = 0; a < 4; a++) if (Math.abs(row[a] - best) < 1e-9) ties[t++] = a;
        return ties[(int) (rnd.next() * t)];
    }

    // жадный маршрут после обучения; в непосещённой клетке хода нет
    private static int[] greedy(Maze m, double[][] q, int[] visits) {
        return m.follow(s -> {
            double best = max(q[s]);
            if (best == 0 && visits[s] == 0) return -1;
            for (int a = 0; a < 4; a++) if (Math.abs(q[s][a] - best) < 1e-9) return a;
            return -1;
        });
    }

    private static double max(double[] row) {
        return Math.max(Math.max(row[0], row[1]), Math.max(row[2], row[3]));
    }
}
