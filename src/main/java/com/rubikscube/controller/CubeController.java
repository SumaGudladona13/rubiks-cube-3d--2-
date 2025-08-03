package com.rubikscube.controller;

import com.rubikscube.model.CubeState;
import com.rubikscube.model.Move;
import com.rubikscube.model.SolveResponse;
import com.rubikscube.service.CubeEngine;
import com.rubikscube.service.CubeSolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/api/cube")
@CrossOrigin(origins = "*")
public class CubeController {

    @Autowired
    private CubeEngine cubeEngine;

    @Autowired
    private CubeSolver cubeSolver;

    @PostMapping("/move")
    public ResponseEntity<CubeState> performMove(@RequestBody CubeState cubeState, @RequestParam String face, @RequestParam boolean clockwise) {
        try {
            Move move = new Move(face, clockwise);
            CubeState newState = cubeEngine.performMove(cubeState, move);
            return ResponseEntity.ok(newState);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/solve")
    public ResponseEntity<SolveResponse> getSolveHelp(@RequestBody CubeState cubeState) {
        try {
            if (cubeState.isSolved()) {
                return ResponseEntity.ok(new SolveResponse(
                    null, 
                    List.of(), 
                    "Solved!", 
                    true, 
                    "Congratulations! The cube is already solved!"
                ));
            }

            Move nextMove = cubeSolver.getNextMove(cubeState);
            List<Move> allMoves = cubeSolver.solveCube(cubeState);
            String currentStep = cubeSolver.getCurrentStep(cubeState);

            String message = nextMove != null ? 
                "Next move: " + nextMove.getNotation() + " (" + currentStep + ")" :
                "Unable to determine next move";

            return ResponseEntity.ok(new SolveResponse(
                nextMove, 
                allMoves, 
                currentStep, 
                false, 
                message
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/scramble")
    public ResponseEntity<CubeState> scrambleCube(@RequestParam(defaultValue = "3") int size, @RequestParam(defaultValue = "20") int moves) {
        try {
            CubeState cubeState = new CubeState(size);
            Random random = new Random();
            String[] faces = {"front", "back", "right", "left", "top", "bottom"};

            for (int i = 0; i < moves; i++) {
                String face = faces[random.nextInt(faces.length)];
                boolean clockwise = random.nextBoolean();
                Move move = new Move(face, clockwise);
                cubeState = cubeEngine.performMove(cubeState, move);
            }

            return ResponseEntity.ok(cubeState);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/new")
    public ResponseEntity<CubeState> getNewCube(@RequestParam(defaultValue = "3") int size) {
        try {
            CubeState cubeState = new CubeState(size);
            return ResponseEntity.ok(cubeState);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateCube(@RequestBody CubeState cubeState) {
        try {
            // Basic validation - check if cube has correct number of each color
            return ResponseEntity.ok(isValidCube(cubeState));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private boolean isValidCube(CubeState cubeState) {
        String[] colors = {"white", "yellow", "red", "orange", "blue", "green"};
        int expectedCount = cubeState.getSize() * cubeState.getSize();
        
        for (String color : colors) {
            int count = 0;
            for (String[][] face : cubeState.getAllFaces().values()) {
                for (String[] row : face) {
                    for (String cell : row) {
                        if (color.equals(cell)) {
                            count++;
                        }
                    }
                }
            }
            if (count != expectedCount) {
                return false;
            }
        }
        return true;
    }
}
