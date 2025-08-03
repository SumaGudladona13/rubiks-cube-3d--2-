package com.rubikscube.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Move {
    @JsonProperty("face")
    private String face;
    
    @JsonProperty("clockwise")
    private boolean clockwise;
    
    @JsonProperty("notation")
    private String notation;

    public Move() {}

    public Move(String face, boolean clockwise) {
        this.face = face;
        this.clockwise = clockwise;
        this.notation = generateNotation();
    }

    private String generateNotation() {
        String faceChar = face.substring(0, 1).toUpperCase();
        return clockwise ? faceChar : faceChar + "'";
    }

    public String getFace() { return face; }
    public void setFace(String face) { this.face = face; }
    
    public boolean isClockwise() { return clockwise; }
    public void setClockwise(boolean clockwise) { this.clockwise = clockwise; }
    
    public String getNotation() { return notation; }
    public void setNotation(String notation) { this.notation = notation; }

    @Override
    public String toString() {
        return notation;
    }
}
