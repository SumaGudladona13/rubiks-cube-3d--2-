package com.rubikscube.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;

public class CubeState {
    @JsonProperty("front")
    private String[][] front;
    
    @JsonProperty("back")
    private String[][] back;
    
    @JsonProperty("right")
    private String[][] right;
    
    @JsonProperty("left")
    private String[][] left;
    
    @JsonProperty("top")
    private String[][] top;
    
    @JsonProperty("bottom")
    private String[][] bottom;
    
    @JsonProperty("size")
    private int size;

    public CubeState() {
        this.size = 3;
        initializeSolvedCube();
    }

    public CubeState(int size) {
        this.size = size;
        initializeSolvedCube();
    }

    public CubeState(Map<String, String[][]> faces, int size) {
        this.size = size;
        this.front = faces.get("front");
        this.back = faces.get("back");
        this.right = faces.get("right");
        this.left = faces.get("left");
        this.top = faces.get("top");
        this.bottom = faces.get("bottom");
    }

    private void initializeSolvedCube() {
        front = createFace("red");
        back = createFace("orange");
        right = createFace("blue");
        left = createFace("green");
        top = createFace("white");
        bottom = createFace("yellow");
    }

    private String[][] createFace(String color) {
        String[][] face = new String[size][size];
        for (int i = 0; i < size; i++) {
            Arrays.fill(face[i], color);
        }
        return face;
    }

    public CubeState copy() {
        Map<String, String[][]> faces = new HashMap<>();
        faces.put("front", copyFace(front));
        faces.put("back", copyFace(back));
        faces.put("right", copyFace(right));
        faces.put("left", copyFace(left));
        faces.put("top", copyFace(top));
        faces.put("bottom", copyFace(bottom));
        return new CubeState(faces, size);
    }

    private String[][] copyFace(String[][] face) {
        String[][] copy = new String[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(face[i], 0, copy[i], 0, size);
        }
        return copy;
    }

    public boolean isSolved() {
        return isFaceSolved(front) && isFaceSolved(back) && 
               isFaceSolved(right) && isFaceSolved(left) && 
               isFaceSolved(top) && isFaceSolved(bottom);
    }

    private boolean isFaceSolved(String[][] face) {
        String color = face[0][0];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (!face[i][j].equals(color)) {
                    return false;
                }
            }
        }
        return true;
    }

    // Getters and Setters
    public String[][] getFront() { return front; }
    public void setFront(String[][] front) { this.front = front; }
    
    public String[][] getBack() { return back; }
    public void setBack(String[][] back) { this.back = back; }
    
    public String[][] getRight() { return right; }
    public void setRight(String[][] right) { this.right = right; }
    
    public String[][] getLeft() { return left; }
    public void setLeft(String[][] left) { this.left = left; }
    
    public String[][] getTop() { return top; }
    public void setTop(String[][] top) { this.top = top; }
    
    public String[][] getBottom() { return bottom; }
    public void setBottom(String[][] bottom) { this.bottom = bottom; }
    
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public Map<String, String[][]> getAllFaces() {
        Map<String, String[][]> faces = new HashMap<>();
        faces.put("front", front);
        faces.put("back", back);
        faces.put("right", right);
        faces.put("left", left);
        faces.put("top", top);
        faces.put("bottom", bottom);
        return faces;
    }
}
