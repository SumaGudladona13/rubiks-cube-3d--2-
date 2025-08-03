package com.rubikscube.service;

import com.rubikscube.model.CubeState;
import com.rubikscube.model.Move;
import org.springframework.stereotype.Service;

@Service
public class CubeEngine {

    public CubeState performMove(CubeState cubeState, Move move) {
        CubeState newState = cubeState.copy();
        
        switch (move.getFace().toLowerCase()) {
            case "front":
                return rotateFront(newState, move.isClockwise());
            case "back":
                return rotateBack(newState, move.isClockwise());
            case "right":
                return rotateRight(newState, move.isClockwise());
            case "left":
                return rotateLeft(newState, move.isClockwise());
            case "top":
                return rotateTop(newState, move.isClockwise());
            case "bottom":
                return rotateBottom(newState, move.isClockwise());
            default:
                return newState;
        }
    }

    private String[][] rotateFace(String[][] face, boolean clockwise) {
        int size = face.length;
        String[][] rotated = new String[size][size];
        
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (clockwise) {
                    rotated[j][size - 1 - i] = face[i][j];
                } else {
                    rotated[size - 1 - j][i] = face[i][j];
                }
            }
        }
        return rotated;
    }

    private CubeState rotateFront(CubeState state, boolean clockwise) {
        // Rotate the front face
        state.setFront(rotateFace(state.getFront(), clockwise));
        
        // Rotate adjacent edges
        String[] temp = getTopRow(state.getTop(), state.getSize() - 1);
        
        if (clockwise) {
            setTopRow(state.getTop(), state.getSize() - 1, getLeftColumn(state.getLeft(), state.getSize() - 1));
            setLeftColumn(state.getLeft(), state.getSize() - 1, reverseArray(getTopRow(state.getBottom(), 0)));
            setTopRow(state.getBottom(), 0, getRightColumn(state.getRight(), 0));
            setRightColumn(state.getRight(), 0, reverseArray(temp));
        } else {
            setTopRow(state.getTop(), state.getSize() - 1, reverseArray(getRightColumn(state.getRight(), 0)));
            setRightColumn(state.getRight(), 0, getTopRow(state.getBottom(), 0));
            setTopRow(state.getBottom(), 0, reverseArray(getLeftColumn(state.getLeft(), state.getSize() - 1)));
            setLeftColumn(state.getLeft(), state.getSize() - 1, temp);
        }
        
        return state;
    }

    private CubeState rotateBack(CubeState state, boolean clockwise) {
        state.setBack(rotateFace(state.getBack(), clockwise));
        
        String[] temp = getTopRow(state.getTop(), 0);
        
        if (clockwise) {
            setTopRow(state.getTop(), 0, reverseArray(getRightColumn(state.getRight(), state.getSize() - 1)));
            setRightColumn(state.getRight(), state.getSize() - 1, getTopRow(state.getBottom(), state.getSize() - 1));
            setTopRow(state.getBottom(), state.getSize() - 1, reverseArray(getLeftColumn(state.getLeft(), 0)));
            setLeftColumn(state.getLeft(), 0, temp);
        } else {
            setTopRow(state.getTop(), 0, getLeftColumn(state.getLeft(), 0));
            setLeftColumn(state.getLeft(), 0, reverseArray(getTopRow(state.getBottom(), state.getSize() - 1)));
            setTopRow(state.getBottom(), state.getSize() - 1, getRightColumn(state.getRight(), state.getSize() - 1));
            setRightColumn(state.getRight(), state.getSize() - 1, reverseArray(temp));
        }
        
        return state;
    }

    private CubeState rotateRight(CubeState state, boolean clockwise) {
        state.setRight(rotateFace(state.getRight(), clockwise));
        
        String[] temp = getRightColumn(state.getTop(), state.getSize() - 1);
        
        if (clockwise) {
            setRightColumn(state.getTop(), state.getSize() - 1, getRightColumn(state.getFront(), state.getSize() - 1));
            setRightColumn(state.getFront(), state.getSize() - 1, getRightColumn(state.getBottom(), state.getSize() - 1));
            setRightColumn(state.getBottom(), state.getSize() - 1, getLeftColumn(state.getBack(), 0));
            setLeftColumn(state.getBack(), 0, temp);
        } else {
            setRightColumn(state.getTop(), state.getSize() - 1, getLeftColumn(state.getBack(), 0));
            setLeftColumn(state.getBack(), 0, getRightColumn(state.getBottom(), state.getSize() - 1));
            setRightColumn(state.getBottom(), state.getSize() - 1, getRightColumn(state.getFront(), state.getSize() - 1));
            setRightColumn(state.getFront(), state.getSize() - 1, temp);
        }
        
        return state;
    }

    private CubeState rotateLeft(CubeState state, boolean clockwise) {
        state.setLeft(rotateFace(state.getLeft(), clockwise));
        
        String[] temp = getLeftColumn(state.getTop(), 0);
        
        if (clockwise) {
            setLeftColumn(state.getTop(), 0, getRightColumn(state.getBack(), state.getSize() - 1));
            setRightColumn(state.getBack(), state.getSize() - 1, getLeftColumn(state.getBottom(), 0));
            setLeftColumn(state.getBottom(), 0, getLeftColumn(state.getFront(), 0));
            setLeftColumn(state.getFront(), 0, temp);
        } else {
            setLeftColumn(state.getTop(), 0, getLeftColumn(state.getFront(), 0));
            setLeftColumn(state.getFront(), 0, getLeftColumn(state.getBottom(), 0));
            setLeftColumn(state.getBottom(), 0, getRightColumn(state.getBack(), state.getSize() - 1));
            setRightColumn(state.getBack(), state.getSize() - 1, temp);
        }
        
        return state;
    }

    private CubeState rotateTop(CubeState state, boolean clockwise) {
        state.setTop(rotateFace(state.getTop(), clockwise));
        
        String[] temp = getTopRow(state.getFront(), 0);
        
        if (clockwise) {
            setTopRow(state.getFront(), 0, getTopRow(state.getRight(), 0));
            setTopRow(state.getRight(), 0, getTopRow(state.getBack(), 0));
            setTopRow(state.getBack(), 0, getTopRow(state.getLeft(), 0));
            setTopRow(state.getLeft(), 0, temp);
        } else {
            setTopRow(state.getFront(), 0, getTopRow(state.getLeft(), 0));
            setTopRow(state.getLeft(), 0, getTopRow(state.getBack(), 0));
            setTopRow(state.getBack(), 0, getTopRow(state.getRight(), 0));
            setTopRow(state.getRight(), 0, temp);
        }
        
        return state;
    }

    private CubeState rotateBottom(CubeState state, boolean clockwise) {
        state.setBottom(rotateFace(state.getBottom(), clockwise));
        
        String[] temp = getTopRow(state.getFront(), state.getSize() - 1);
        
        if (clockwise) {
            setTopRow(state.getFront(), state.getSize() - 1, getTopRow(state.getLeft(), state.getSize() - 1));
            setTopRow(state.getLeft(), state.getSize() - 1, getTopRow(state.getBack(), state.getSize() - 1));
            setTopRow(state.getBack(), state.getSize() - 1, getTopRow(state.getRight(), state.getSize() - 1));
            setTopRow(state.getRight(), state.getSize() - 1, temp);
        } else {
            setTopRow(state.getFront(), state.getSize() - 1, getTopRow(state.getRight(), state.getSize() - 1));
            setTopRow(state.getRight(), state.getSize() - 1, getTopRow(state.getBack(), state.getSize() - 1));
            setTopRow(state.getBack(), state.getSize() - 1, getTopRow(state.getLeft(), state.getSize() - 1));
            setTopRow(state.getLeft(), state.getSize() - 1, temp);
        }
        
        return state;
    }

    // Helper methods for edge manipulation
    private String[] getTopRow(String[][] face, int row) {
        return face[row].clone();
    }

    private void setTopRow(String[][] face, int row, String[] values) {
        System.arraycopy(values, 0, face[row], 0, values.length);
    }

    private String[] getLeftColumn(String[][] face, int col) {
        String[] column = new String[face.length];
        for (int i = 0; i < face.length; i++) {
            column[i] = face[i][col];
        }
        return column;
    }

    private String[] getRightColumn(String[][] face, int col) {
        return getLeftColumn(face, col);
    }

    private void setLeftColumn(String[][] face, int col, String[] values) {
        for (int i = 0; i < face.length && i < values.length; i++) {
            face[i][col] = values[i];
        }
    }

    private void setRightColumn(String[][] face, int col, String[] values) {
        setLeftColumn(face, col, values);
    }

    private String[] reverseArray(String[] array) {
        String[] reversed = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            reversed[i] = array[array.length - 1 - i];
        }
        return reversed;
    }
}
