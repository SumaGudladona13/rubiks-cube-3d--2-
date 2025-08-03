package com.rubikscube.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class SolveResponse {
    @JsonProperty("nextMove")
    private Move nextMove;
    
    @JsonProperty("allMoves")
    private List<Move> allMoves;
    
    @JsonProperty("currentStep")
    private String currentStep;
    
    @JsonProperty("isSolved")
    private boolean isSolved;
    
    @JsonProperty("message")
    private String message;

    public SolveResponse() {}

    public SolveResponse(Move nextMove, List<Move> allMoves, String currentStep, boolean isSolved, String message) {
        this.nextMove = nextMove;
        this.allMoves = allMoves;
        this.currentStep = currentStep;
        this.isSolved = isSolved;
        this.message = message;
    }

    // Getters and Setters
    public Move getNextMove() { return nextMove; }
    public void setNextMove(Move nextMove) { this.nextMove = nextMove; }
    
    public List<Move> getAllMoves() { return allMoves; }
    public void setAllMoves(List<Move> allMoves) { this.allMoves = allMoves; }
    
    public String getCurrentStep() { return currentStep; }
    public void setCurrentStep(String currentStep) { this.currentStep = currentStep; }
    
    public boolean isSolved() { return isSolved; }
    public void setSolved(boolean solved) { isSolved = solved; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
