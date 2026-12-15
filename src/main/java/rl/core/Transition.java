package rl.core;

public record Transition(Position nextState, double reward, boolean terminal) {
}
