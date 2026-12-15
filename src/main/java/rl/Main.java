package rl;

import rl.core.Maze;
import rl.core.MazeGenerator;
import rl.graph.BfsResult;
import rl.graph.BreadthFirstSearch;
import rl.graph.MazeGraphAdapter;
import rl.planning.QLearningAgent;
import rl.planning.QLearningResult;
import rl.planning.ValueIteration;
import rl.planning.ValueIterationResult;
import rl.presentation.MazePrinter;

import java.util.Locale;

/** Сравнивает BFS, Value Iteration и Q-learning на лабиринтах с разными seed. */
public class Main {

    private static final long[] SEEDS = {1, 7, 42, 100, 2026};
    private static final double GAMMA = 0.95;
    private static final int MAX_STEPS_PER_EPISODE = 300;

    public static void main(String[] args) {
        Maze demo = MazeGenerator.generate(6, 8, 42);
        MazeGraphAdapter graph = new MazeGraphAdapter(demo);
        System.out.println("Лабиринт 6x8, seed 42, кратчайший путь BFS:");
        MazePrinter.printWithPath(demo, graph.positionsForPath(bfs(demo).path()));
        System.out.println();

        printTable(6, 8, 0, 200);
        printTable(6, 8, 0, 1000);
        printTable(10, 12, 0, 200);
        printTable(10, 12, 0, 1000);
        printTable(10, 12, 0.15, 1000);
    }

    private static void printTable(int rows, int columns, double extraPassages, int episodes) {
        System.out.printf(Locale.ROOT, "### %dx%d, доп. проходы %.0f%%, Q-learning %d эпизодов%n%n",
                rows, columns, 100 * extraPassages, episodes);
        System.out.println("| seed | клеток | BFS путь | BFS вершин | VI путь | VI проходов | VI обновлений "
                + "| Q путь | Q шагов | Q успешных | Q оптимум с эпизода |");
        System.out.println("|---|---|---|---|---|---|---|---|---|---|---|");
        for (long seed : SEEDS) {
            Maze maze = MazeGenerator.generate(rows, columns, extraPassages, seed);
            BfsResult bfs = bfs(maze);
            ValueIterationResult planning = new ValueIteration(maze, GAMMA, 1e-6, 10_000).solve();
            Learning learning = learn(maze, seed, episodes, bfs.pathLength());

            System.out.printf(Locale.ROOT, "| %d | %d | %s | %d | %s | %d | %d | %s | %d | %.1f%% | %s |%n",
                    seed, maze.stateCount(),
                    orDash(bfs.pathLength()), bfs.visitedVertices(),
                    orDash(planning.pathLength()), planning.sweeps(), planning.updates(),
                    orDash(learning.pathLength()), learning.steps(),
                    100.0 * learning.successes() / episodes, orDash(learning.firstOptimalEpisode()));
        }
        System.out.println();
    }

    private static BfsResult bfs(Maze maze) {
        MazeGraphAdapter adapter = new MazeGraphAdapter(maze);
        return BreadthFirstSearch.findPath(
                adapter.graph(), adapter.idOf(maze.start()), adapter.idOf(maze.goal()));
    }

    /** Итог обучения; pathLength и firstOptimalEpisode равны -1, если маршрут не найден. */
    private record Learning(int pathLength, long steps, int successes, int firstOptimalEpisode) { }

    /** Обучает по одному эпизоду, чтобы заметить, когда жадный маршрут впервые стал кратчайшим. */
    private static Learning learn(Maze maze, long seed, int episodes, int shortestPath) {
        QLearningAgent agent = new QLearningAgent(
                maze, maze.states(), maze.start(),
                0.5, GAMMA, 1.0, 0.995, 0.05, seed);
        long steps = 0;
        int successes = 0;
        int firstOptimal = -1;
        int pathLength = -1;
        for (int episode = 1; episode <= episodes; episode++) {
            QLearningResult result = agent.train(1, MAX_STEPS_PER_EPISODE);
            steps += result.totalSteps();
            successes += result.successfulEpisodes();
            pathLength = result.pathLength();
            if (firstOptimal < 0 && pathLength == shortestPath) firstOptimal = episode;
        }
        return new Learning(pathLength, steps, successes, firstOptimal);
    }

    private static String orDash(int value) {
        return value < 0 ? "—" : String.valueOf(value);
    }
}
