package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

import utils.AgentAction;
import utils.Position;

abstract class AStarStrategy implements AgentStrategy {

    protected AgentAction findNextAction(Snake agent, SnakeGame game, Position target) {
        if (agent == null || target == null || agent.getPositions().isEmpty()) {
            return null;
        }

        Position start = agent.getPositions().get(0);
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(node -> node.f));
        Set<String> closed = new HashSet<>();
        HashMap<String, Integer> bestCost = new HashMap<>();
        HashMap<String, String> parent = new HashMap<>();
        HashMap<String, AgentAction> firstAction = new HashMap<>();

        String startKey = key(start);
        bestCost.put(startKey, 0);
        open.add(new Node(start, 0, heuristic(start, target, game)));

        while (!open.isEmpty()) {
            Node current = open.poll();
            String currentKey = key(current.position);

            if (closed.contains(currentKey)) {
                continue;
            }
            closed.add(currentKey);

            if (current.position.getX() == target.getX()
                    && current.position.getY() == target.getY()) {
                return firstAction.get(currentKey);
            }

            for (Neighbor neighbor : getNeighbors(game, current.position)) {
                Position next = neighbor.position;
                String nextKey = key(next);
                if (currentKey.equals(startKey)
                        && !game.isLegalMove(agent, neighbor.action)) {
                    continue;
                }
                if (closed.contains(nextKey)
                        || !isTraversable(agent, game, next, target)) {
                    continue;
                }

                int cost = current.g + 1;
                if (cost >= bestCost.getOrDefault(nextKey, Integer.MAX_VALUE)) {
                    continue;
                }

                bestCost.put(nextKey, cost);
                parent.put(nextKey, currentKey);
                AgentAction action = firstAction.containsKey(currentKey)
                        ? firstAction.get(currentKey)
                        : neighbor.action;
                firstAction.put(nextKey, action);
                open.add(new Node(next, cost, cost + heuristic(next, target, game)));
            }
        }

        return null;
    }

    private boolean isTraversable(Snake agent, SnakeGame game, Position position, Position target) {
        if (game.isWall(position.getX(), position.getY())) {
            return false;
        }

        if (position.getX() == target.getX()
                && position.getY() == target.getY()) {
            return true;
        }

        for (Snake snake : game.getSnakes()) {
            if (snake == agent) {
                continue;
            }
            for (Position occupied : snake.getPositions()) {
                if (occupied.getX() == position.getX()
                        && occupied.getY() == position.getY()) {
                    return false;
                }
            }
        }

        for (int i = 1; i < agent.getPositions().size(); i++) {
            Position occupied = agent.getPositions().get(i);
            if (occupied.getX() == position.getX()
                    && occupied.getY() == position.getY()) {
                return false;
            }
        }
        return true;
    }

    private List<Neighbor> getNeighbors(SnakeGame game, Position position) {
        List<Neighbor> neighbors = new ArrayList<>();
        int sizeX = game.getSizeX();
        int sizeY = game.getSizeY();

        neighbors.add(new Neighbor(new Position(
                (position.getX() - 1 + sizeX) % sizeX,
                position.getY()), AgentAction.MOVE_LEFT));
        neighbors.add(new Neighbor(new Position(
                (position.getX() + 1) % sizeX,
                position.getY()), AgentAction.MOVE_RIGHT));
        neighbors.add(new Neighbor(new Position(position.getX(),
                (position.getY() - 1 + sizeY) % sizeY), AgentAction.MOVE_UP));
        neighbors.add(new Neighbor(new Position(position.getX(),
                (position.getY() + 1) % sizeY), AgentAction.MOVE_DOWN));
        return neighbors;
    }

    private int heuristic(Position from, Position to, SnakeGame game) {
        int dx = Math.abs(from.getX() - to.getX());
        int dy = Math.abs(from.getY() - to.getY());
        dx = Math.min(dx, game.getSizeX() - dx);
        dy = Math.min(dy, game.getSizeY() - dy);
        return dx + dy;
    }

    private String key(Position position) {
        return position.getX() + "," + position.getY();
    }

    private static class Node {
        private final Position position;
        private final int g;
        private final int f;

        private Node(Position position, int g, int f) {
            this.position = position;
            this.g = g;
            this.f = f;
        }
    }

    private static class Neighbor {
        private final Position position;
        private final AgentAction action;

        private Neighbor(Position position, AgentAction action) {
            this.position = position;
            this.action = action;
        }
    }
}
