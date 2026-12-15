package rl.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeGeneratorTest {
    @Test
    void sameSeedProducesSameMazeAndRequestedDimensions() {
        Maze first = MazeGenerator.generate(4, 6, 12345L);
        Maze second = MazeGenerator.generate(4, 6, 12345L);

        assertArrayEquals(first.toRows(), second.toRows());
        assertEquals(9, first.rowCount());
        assertEquals(13, first.columnCount());
        assertEquals(2 * 4 * 6 - 1, first.stateCount());
        assertTrue(first.isTerminal(first.goal()));
    }

    @Test
    void supportsOneDimensionalMazeWithAtLeastTwoLogicalCells() {
        Maze horizontal = MazeGenerator.generate(1, 2, 7L);
        Maze vertical = MazeGenerator.generate(2, 1, 7L);

        assertEquals(3, horizontal.stateCount());
        assertEquals(3, vertical.stateCount());
    }

    @Test
    void extraPassagesOpenInnerWallsOnly() {
        Maze maze = MazeGenerator.generate(4, 6, 1.0, 7L);
        // 24 комнаты, 4 * 5 горизонтальных и 3 * 6 вертикальных проходов
        assertEquals(24 + 20 + 18, maze.stateCount());
        assertFalse(maze.isOpen(maze.columnCount() - 1, 1));
        assertFalse(maze.isOpen(1, maze.rowCount() - 1));
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(0, 2, 1L));
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(2, 0, 1L));
        assertThrows(IllegalArgumentException.class, () -> MazeGenerator.generate(1, 1, 1L));
    }
}
