// Value Iteration: синхронные проходы Беллмана по известной модели среды,
// V(s) = max_a [r(s,a) + gamma * V(s')], затем жадная политика по V.
public class ValueIteration {
    record Result(double[] v, int[] policy, int[] path, int sweeps, long updates, boolean converged) {}

    static Result run(Maze m, double gamma, double tolerance, int maxSweeps) {
        int n = m.count();
        double[] v = new double[n], next = new double[n];
        int sweeps = 0;
        long updates = 0;
        boolean converged = false;
        while (sweeps < maxSweeps && !converged) {
            double delta = 0;
            for (int s = 0; s < n; s++) {
                if (s == m.goal) continue;   // терминальное состояние, V = 0
                double best = Double.NEGATIVE_INFINITY;
                for (int a = 0; a < 4; a++) best = Math.max(best, target(m, v, s, a, gamma));
                delta = Math.max(delta, Math.abs(best - v[s]));
                next[s] = best;
                updates++;
            }
            double[] t = v;
            v = next;
            next = t;
            sweeps++;
            converged = delta < tolerance;
        }

        int[] policy = new int[n];
        for (int s = 0; s < n; s++) {
            policy[s] = -1;
            if (s == m.goal) continue;
            double best = Double.NEGATIVE_INFINITY;
            for (int a = 0; a < 4; a++) {
                double q = target(m, v, s, a, gamma);
                if (q > best) {   // при равенстве остаётся первое действие
                    best = q;
                    policy[s] = a;
                }
            }
        }
        return new Result(v, policy, m.follow(s -> policy[s]), sweeps, updates, converged);
    }

    private static double target(Maze m, double[] v, int s, int a, double gamma) {
        int to = m.move(s, a);
        return m.reward(to) + (to == m.goal ? 0 : gamma * v[to]);
    }
}
