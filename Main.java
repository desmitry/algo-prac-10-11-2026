import java.util.Locale;

// Сравнение BFS, Value Iteration и Q-learning на лабиринтах с разными seed.
// Без аргументов печатает все таблицы из README; с аргументами: rows cols braid% episodes seed...
public class Main {
    static final long[] SEEDS = {1, 7, 42, 100, 2026};

    public static void main(String[] args) {
        if (args.length >= 5) {
            long[] seeds = new long[args.length - 4];
            for (int i = 4; i < args.length; i++) seeds[i - 4] = Long.parseLong(args[i]);
            table(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]), seeds);
            return;
        }
        Maze demo = new Maze(6, 8, 0, 42);
        System.out.println("Лабиринт 6x8, seed 42, кратчайший путь BFS:\n");
        System.out.println(demo.render(Bfs.run(demo).path()));
        table(6, 8, 0, 200, SEEDS);
        table(10, 12, 0, 200, SEEDS);
        table(10, 12, 0, 1000, SEEDS);
        table(10, 12, 15, 200, SEEDS);
        table(10, 12, 15, 1000, SEEDS);
    }

    static void table(int rows, int cols, int braid, int episodes, long[] seeds) {
        System.out.printf("### %dx%d комнат, доп. проходы %d%%, Q-learning %d эпизодов%n%n", rows, cols, braid, episodes);
        System.out.println("| seed | клеток | BFS путь | BFS вершин | VI путь | VI проходов | VI обновлений V | Q путь | Q шагов среды | Q успешных эпизодов | Q оптимум с эпизода |");
        System.out.println("|---|---|---|---|---|---|---|---|---|---|---|");
        for (long seed : seeds) {
            Maze m = new Maze(rows, cols, braid, seed);
            Bfs.Result bfs = Bfs.run(m);
            ValueIteration.Result vi = ValueIteration.run(m, 0.95, 1e-5, 500);
            QLearning.Result ql = QLearning.run(m, episodes, seed, bfs.path().length - 1);
            System.out.printf(Locale.ROOT, "| %d | %d | %s | %d | %s | %d%s | %d | %s | %d | %d/%d (%.1f%%) | %s |%n",
                    seed, m.count(), len(bfs.path()), bfs.processed(),
                    len(vi.path()), vi.sweeps(), vi.converged() ? "" : " (не сошлось)", vi.updates(),
                    len(ql.path()), ql.steps(), ql.successes(), ql.episodes(), 100.0 * ql.successes() / ql.episodes(),
                    ql.firstOptimal() < 0 ? "—" : String.valueOf(ql.firstOptimal()));
        }
        System.out.println();
    }

    static String len(int[] path) {
        return path.length == 0 ? "—" : String.valueOf(path.length - 1);
    }
}
