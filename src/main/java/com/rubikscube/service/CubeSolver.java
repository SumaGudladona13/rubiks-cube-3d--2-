package com.rubikscube.service;

import com.rubikscube.model.CubeState;
import com.rubikscube.model.Move;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CubeSolver {

    @Autowired
    private CubeEngine cubeEngine;

    public List<Move> solveCube(CubeState cubeState) {
        List<Move> solution = new ArrayList<>();
        CubeState currentState = cubeState.copy();

        // Layer-by-layer solving approach
        // Step 1: Solve white cross
        solution.addAll(solveWhiteCross(currentState));
        
        // Step 2: Solve white corners
        solution.addAll(solveWhiteCorners(currentState));
        
        // Step 3: Solve middle layer
        solution.addAll(solveMiddleLayer(currentState));
        
        // Step 4: Solve yellow cross
        solution.addAll(solveYellowCross(currentState));
        
        // Step 5: Orient yellow corners
        solution.addAll(orientYellowCorners(currentState));
        
        // Step 6: Permute yellow corners
        solution.addAll(permuteYellowCorners(currentState));
        
        // Step 7: Permute yellow edges
        solution.addAll(permuteYellowEdges(currentState));

        return solution;
    }

    public Move getNextMove(CubeState cubeState) {
        if (cubeState.isSolved()) {
            return null;
        }

        List<Move> solution = solveCube(cubeState);
        return solution.isEmpty() ? null : solution.get(0);
    }

    public String getCurrentStep(CubeState cubeState) {
        if (cubeState.isSolved()) {
            return "Solved!";
        }

        if (isWhiteCrossSolved(cubeState)) {
            if (isWhiteCornersSolved(cubeState)) {
                if (isMiddleLayerSolved(cubeState)) {
                    if (isYellowCrossSolved(cubeState)) {
                        if (areYellowCornersOriented(cubeState)) {
                            if (areYellowCornersPermuted(cubeState)) {
                                return "Step 7: Permute Yellow Edges";
                            }
                            return "Step 6: Permute Yellow Corners";
                        }
                        return "Step 5: Orient Yellow Corners";
                    }
                    return "Step 4: Solve Yellow Cross";
                }
                return "Step 3: Solve Middle Layer";
            }
            return "Step 2: Solve White Corners";
        }
        return "Step 1: Solve White Cross";
    }

    private List<Move> solveWhiteCross(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        // Simplified white cross solving
        // In a real implementation, this would be much more complex
        // For now, we'll use basic moves to demonstrate
        
        if (!isWhiteCrossSolved(state)) {
            // Add some basic moves to work towards white cross
            moves.add(new Move("front", true));
            moves.add(new Move("right", true));
            moves.add(new Move("top", true));
            moves.add(new Move("right", false));
            moves.add(new Move("top", false));
            moves.add(new Move("front", false));
        }
        
        return moves;
    }

    private List<Move> solveWhiteCorners(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        if (!isWhiteCornersSolved(state)) {
            // Basic corner solving algorithm
            moves.add(new Move("right", true));
            moves.add(new Move("top", true));
            moves.add(new Move("right", false));
            moves.add(new Move("top", false));
        }
        
        return moves;
    }

    private List<Move> solveMiddleLayer(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        if (!isMiddleLayerSolved(state)) {
            // Middle layer algorithm
            moves.add(new Move("top", true));
            moves.add(new Move("right", true));
            moves.add(new Move("top", false));
            moves.add(new Move("right", false));
            moves.add(new Move("top", false));
            moves.add(new Move("front", false));
            moves.add(new Move("top", true));
            moves.add(new Move("front", true));
        }
        
        return moves;
    }

    private List<Move> solveYellowCross(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        if (!isYellowCrossSolved(state)) {
            // Yellow cross algorithm (F R U R' U' F')
            moves.add(new Move("front", true));
            moves.add(new Move("right", true));
            moves.add(new Move("top", true));
            moves.add(new Move("right", false));
            moves.add(new Move("top", false));
            moves.add(new Move("front", false));
        }
        
        return moves;
    }

    private List<Move> orientYellowCorners(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        if (!areYellowCornersOriented(state)) {
            // Yellow corner orientation algorithm
            moves.add(new Move("right", true));
            moves.add(new Move("top", true));
            moves.add(new Move("right", false));
            moves.add(new Move("top", true));
            moves.add(new Move("right", true));
            moves.add(new Move("top", true));
            moves.add(new Move("top", true));
            moves.add(new Move("right", false));
        }
        
        return moves;
    }

    private List<Move> permuteYellowCorners(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        if (!areYellowCornersPermuted(state)) {
            // Corner permutation algorithm
            moves.add(new Move("right", false));
            moves.add(new Move("front", true));
            moves.add(new Move("right", false));
            moves.add(new Move("back", true));
            moves.add(new Move("back", true));
            moves.add(new Move("right", true));
            moves.add(new Move("front", false));
            moves.add(new Move("right", false));
            moves.add(new Move("back", true));
            moves.add(new Move("back", true));
            moves.add(new Move("right", true));
            moves.add(new Move("right", true));
        }
        
        return moves;
    }

    private List<Move> permuteYellowEdges(CubeState state) {
        List<Move> moves = new ArrayList<>();
        
        // Edge permutation algorithm
        moves.add(new Move("right", true));
        moves.add(new Move("top", true));
        moves.add(new Move("right", false));
        moves.add(new Move("front", true));
        moves.add(new Move("right", true));
        moves.add(new Move("top", true));
        moves.add(new Move("top", true));
        moves.add(new Move("right", false));
        moves.add(new Move("top", true));
        moves.add(new Move("right", true));
        moves.add(new Move("top", true));
        moves.add(new Move("right", false));
        moves.add(new Move("front", false));
        
        return moves;
    }

    // Helper methods to check solving progress
    private boolean isWhiteCrossSolved(CubeState state) {
        String[][] bottom = state.getBottom();
        return bottom[0][1].equals("white") && 
               bottom[1][0].equals("white") && 
               bottom[1][2].equals("white") && 
               bottom[2][1].equals("white");
    }

    private boolean isWhiteCornersSolved(CubeState state) {
        String[][] bottom = state.getBottom();
        return bottom[0][0].equals("white") && 
               bottom[0][2].equals("white") && 
               bottom[2][0].equals("white") && 
               bottom[2][2].equals("white");
    }

    private boolean isMiddleLayerSolved(CubeState state) {
        // Check if middle layer edges are in correct position
        String[][] front = state.getFront();
        String[][] right = state.getRight();
        String[][] back = state.getBack();
        String[][] left = state.getLeft();
        
        return front[1][0].equals(front[1][1]) && 
               front[1][2].equals(front[1][1]) &&
               right[1][0].equals(right[1][1]) && 
               right[1][2].equals(right[1][1]) &&
               back[1][0].equals(back[1][1]) && 
               back[1][2].equals(back[1][1]) &&
               left[1][0].equals(left[1][1]) && 
               left[1][2].equals(left[1][1]);
    }

    private boolean isYellowCrossSolved(CubeState state) {
        String[][] top = state.getTop();
        return top[0][1].equals("yellow") && 
               top[1][0].equals("yellow") && 
               top[1][2].equals("yellow") && 
               top[2][1].equals("yellow");
    }

    private boolean areYellowCornersOriented(CubeState state) {
        String[][] top = state.getTop();
        return top[0][0].equals("yellow") && 
               top[0][2].equals("yellow") && 
               top[2][0].equals("yellow") && 
               top[2][2].equals("yellow");
    }

    private boolean areYellowCornersPermuted(CubeState state) {
        // Simplified check - in real implementation would check actual permutation
        return areYellowCornersOriented(state);
    }
}
