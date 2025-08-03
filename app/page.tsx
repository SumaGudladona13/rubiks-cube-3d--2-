"use client"

import type React from "react"

import { useState, useCallback, useEffect, useRef } from "react"
import { Button } from "@/components/ui/button"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Card } from "@/components/ui/card"
import { RotateCcw, Shuffle, Undo2, RotateCw, Lightbulb, RotateCwIcon as RotateCounterClockwise } from "lucide-react"
import axios from "axios"

// Cube colors matching real Rubik's cube
const COLORS = {
  white: "#FFFFFF",
  yellow: "#FFD700",
  red: "#FF0000",
  orange: "#FF8C00",
  blue: "#0000FF",
  green: "#00FF00",
}

// Face mapping for 3D cube
const FACES = ["front", "back", "right", "left", "top", "bottom"]
const FACE_COLORS = ["red", "orange", "blue", "green", "white", "yellow"]

// API configuration
const API_BASE_URL = "http://localhost:8080/api/cube"

const api = {
  performMove: async (cubeState: CubeState, face: string, clockwise: boolean) => {
    const response = await axios.post(`${API_BASE_URL}/move?face=${face}&clockwise=${clockwise}`, cubeState)
    return response.data
  },

  getSolveHelp: async (cubeState: CubeState) => {
    const response = await axios.post(`${API_BASE_URL}/solve`, cubeState)
    return response.data
  },

  scrambleCube: async (size: number, moves = 20) => {
    const response = await axios.post(`${API_BASE_URL}/scramble?size=${size}&moves=${moves}`)
    return response.data
  },

  getNewCube: async (size: number) => {
    const response = await axios.get(`${API_BASE_URL}/new?size=${size}`)
    return response.data
  },
}

interface CubeState {
  [key: string]: string[][]
}

interface Move {
  face: string
  clockwise: boolean
}

export default function RubiksCube3D() {
  const [cubeSize, setCubeSize] = useState(3)
  const [cubeState, setCubeState] = useState<CubeState>({})
  const [moveHistory, setMoveHistory] = useState<Move[]>([])
  const [isAnimating, setIsAnimating] = useState(false)
  const [rotation, setRotation] = useState({ x: -15, y: 45 })
  const [isDragging, setIsDragging] = useState(false)
  const [lastMousePos, setLastMousePos] = useState({ x: 0, y: 0 })
  const cubeRef = useRef<HTMLDivElement>(null)

  // Backend integration state
  const [solveHelp, setSolveHelp] = useState<any>(null)
  const [isConnectedToBackend, setIsConnectedToBackend] = useState(false)

  // Initialize cube state
  const initializeCube = useCallback((size: number) => {
    const newState: CubeState = {}
    FACES.forEach((face, index) => {
      newState[face] = Array(size)
        .fill(null)
        .map(() => Array(size).fill(FACE_COLORS[index]))
    })
    return newState
  }, [])

  useEffect(() => {
    setCubeState(initializeCube(cubeSize))
    setMoveHistory([])
  }, [cubeSize, initializeCube])

  // Test backend connection
  const testBackendConnection = useCallback(async () => {
    try {
      await api.getNewCube(3)
      setIsConnectedToBackend(true)
    } catch (error) {
      console.error("Backend not available, using frontend-only mode")
      setIsConnectedToBackend(false)
    }
  }, [])

  useEffect(() => {
    testBackendConnection()
  }, [testBackendConnection])

  // Frontend cube logic (fallback)
  const rotateFace = (face: string[][], clockwise = true) => {
    const size = face.length
    const rotated = Array(size)
      .fill(null)
      .map(() => Array(size).fill(""))

    for (let i = 0; i < size; i++) {
      for (let j = 0; j < size; j++) {
        if (clockwise) {
          rotated[j][size - 1 - i] = face[i][j]
        } else {
          rotated[size - 1 - j][i] = face[i][j]
        }
      }
    }
    return rotated
  }

  const getAdjacentEdges = (face: string) => {
    const adjacents: { [key: string]: Array<{ face: string; edge: string }> } = {
      front: [
        { face: "top", edge: "bottom" },
        { face: "right", edge: "left" },
        { face: "bottom", edge: "top" },
        { face: "left", edge: "right" },
      ],
      back: [
        { face: "top", edge: "top" },
        { face: "left", edge: "left" },
        { face: "bottom", edge: "bottom" },
        { face: "right", edge: "right" },
      ],
      right: [
        { face: "top", edge: "right" },
        { face: "back", edge: "left" },
        { face: "bottom", edge: "right" },
        { face: "front", edge: "right" },
      ],
      left: [
        { face: "top", edge: "left" },
        { face: "front", edge: "left" },
        { face: "bottom", edge: "left" },
        { face: "back", edge: "right" },
      ],
      top: [
        { face: "back", edge: "top" },
        { face: "right", edge: "top" },
        { face: "front", edge: "top" },
        { face: "left", edge: "top" },
      ],
      bottom: [
        { face: "front", edge: "bottom" },
        { face: "right", edge: "bottom" },
        { face: "back", edge: "bottom" },
        { face: "left", edge: "bottom" },
      ],
    }
    return adjacents[face] || []
  }

  const getEdge = (face: string[][], edge: string) => {
    const size = face.length
    switch (edge) {
      case "top":
        return face[0]
      case "bottom":
        return face[size - 1]
      case "left":
        return face.map((row) => row[0])
      case "right":
        return face.map((row) => row[size - 1])
      default:
        return []
    }
  }

  const setEdge = (face: string[][], edge: string, values: string[]) => {
    const size = face.length
    const newFace = face.map((row) => [...row])

    switch (edge) {
      case "top":
        newFace[0] = [...values]
        break
      case "bottom":
        newFace[size - 1] = [...values]
        break
      case "left":
        values.forEach((val, i) => {
          if (i < size) newFace[i][0] = val
        })
        break
      case "right":
        values.forEach((val, i) => {
          if (i < size) newFace[i][size - 1] = val
        })
        break
    }
    return newFace
  }

  // Perform move with backend integration
  const performMove = useCallback(
    async (face: string, clockwise = true) => {
      if (isAnimating) return

      setIsAnimating(true)

      try {
        if (isConnectedToBackend) {
          // Use backend for move calculation
          const newState = await api.performMove(cubeState, face, clockwise)
          setCubeState(newState)
        } else {
          // Use frontend logic as fallback
          setCubeState((prevState) => {
            const newState = { ...prevState }

            // Rotate the face itself
            newState[face] = rotateFace(prevState[face], clockwise)

            // Handle edge rotations
            const adjacentEdges = getAdjacentEdges(face)
            if (adjacentEdges.length === 4) {
              const edgeValues = adjacentEdges.map((adj) => getEdge(prevState[adj.face], adj.edge))

              if (clockwise) {
                for (let i = 0; i < 4; i++) {
                  const nextIndex = (i + 1) % 4
                  const adj = adjacentEdges[i]
                  newState[adj.face] = setEdge(
                    newState[adj.face],
                    adj.edge,
                    edgeValues[nextIndex === 0 ? 3 : nextIndex - 1],
                  )
                }
              } else {
                for (let i = 0; i < 4; i++) {
                  const prevIndex = (i + 3) % 4
                  const adj = adjacentEdges[i]
                  newState[adj.face] = setEdge(newState[adj.face], adj.edge, edgeValues[prevIndex])
                }
              }
            }

            return newState
          })
        }

        setMoveHistory((prev) => [...prev, { face, clockwise }])
      } catch (error) {
        console.error("Error performing move:", error)
        // Fallback to frontend logic
        setCubeState((prevState) => {
          const newState = { ...prevState }
          newState[face] = rotateFace(prevState[face], clockwise)

          const adjacentEdges = getAdjacentEdges(face)
          if (adjacentEdges.length === 4) {
            const edgeValues = adjacentEdges.map((adj) => getEdge(prevState[adj.face], adj.edge))

            if (clockwise) {
              for (let i = 0; i < 4; i++) {
                const nextIndex = (i + 1) % 4
                const adj = adjacentEdges[i]
                newState[adj.face] = setEdge(
                  newState[adj.face],
                  adj.edge,
                  edgeValues[nextIndex === 0 ? 3 : nextIndex - 1],
                )
              }
            } else {
              for (let i = 0; i < 4; i++) {
                const prevIndex = (i + 3) % 4
                const adj = adjacentEdges[i]
                newState[adj.face] = setEdge(newState[adj.face], adj.edge, edgeValues[prevIndex])
              }
            }
          }

          return newState
        })
        setMoveHistory((prev) => [...prev, { face, clockwise }])
      }

      setTimeout(() => setIsAnimating(false), 300)
    },
    [isAnimating, cubeState, isConnectedToBackend],
  )

  // Scramble cube
  const scrambleCube = useCallback(async () => {
    if (isAnimating) return

    try {
      if (isConnectedToBackend) {
        const scrambledState = await api.scrambleCube(cubeSize, 20)
        setCubeState(scrambledState)
        setMoveHistory([])
      } else {
        const moves = ["front", "back", "right", "left", "top", "bottom"]
        const scrambleSequence = Array(20)
          .fill(null)
          .map(() => ({
            face: moves[Math.floor(Math.random() * moves.length)],
            clockwise: Math.random() > 0.5,
          }))

        let delay = 0
        scrambleSequence.forEach((move) => {
          setTimeout(() => {
            performMove(move.face, move.clockwise)
          }, delay)
          delay += 100
        })
      }
    } catch (error) {
      console.error("Error scrambling cube:", error)
    }
  }, [performMove, isAnimating, cubeSize, isConnectedToBackend])

  // Get solving help
  const getSolvingHelp = useCallback(async () => {
    if (!isConnectedToBackend) return

    try {
      const help = await api.getSolveHelp(cubeState)
      setSolveHelp(help)
    } catch (error) {
      console.error("Error getting solve help:", error)
    }
  }, [cubeState, isConnectedToBackend])

  // Undo last move
  const undoMove = useCallback(() => {
    if (moveHistory.length === 0 || isAnimating) return

    const lastMove = moveHistory[moveHistory.length - 1]
    performMove(lastMove.face, !lastMove.clockwise)
    setMoveHistory((prev) => prev.slice(0, -1))
  }, [moveHistory, performMove, isAnimating])

  // Mouse drag handlers for 3D rotation
  const handleMouseDown = (e: React.MouseEvent) => {
    setIsDragging(true)
    setLastMousePos({ x: e.clientX, y: e.clientY })
  }

  const handleMouseMove = useCallback(
    (e: MouseEvent) => {
      if (!isDragging) return

      const deltaX = e.clientX - lastMousePos.x
      const deltaY = e.clientY - lastMousePos.y

      setRotation((prev) => ({
        x: Math.max(-90, Math.min(90, prev.x - deltaY * 0.5)),
        y: prev.y + deltaX * 0.5,
      }))

      setLastMousePos({ x: e.clientX, y: e.clientY })
    },
    [isDragging, lastMousePos],
  )

  const handleMouseUp = useCallback(() => {
    setIsDragging(false)
  }, [])

  useEffect(() => {
    if (isDragging) {
      document.addEventListener("mousemove", handleMouseMove)
      document.addEventListener("mouseup", handleMouseUp)
    }

    return () => {
      document.removeEventListener("mousemove", handleMouseMove)
      document.removeEventListener("mouseup", handleMouseUp)
    }
  }, [isDragging, handleMouseMove, handleMouseUp])

  // Keyboard controls
  useEffect(() => {
    const handleKeyPress = (e: KeyboardEvent) => {
      if (isAnimating) return

      const keyMoves: { [key: string]: { face: string; clockwise: boolean } } = {
        r: { face: "right", clockwise: true },
        R: { face: "right", clockwise: false },
        l: { face: "left", clockwise: true },
        L: { face: "left", clockwise: false },
        u: { face: "top", clockwise: true },
        U: { face: "top", clockwise: false },
        d: { face: "bottom", clockwise: true },
        D: { face: "bottom", clockwise: false },
        f: { face: "front", clockwise: true },
        F: { face: "front", clockwise: false },
        b: { face: "back", clockwise: true },
        B: { face: "back", clockwise: false },
      }

      const move = keyMoves[e.key]
      if (move) {
        performMove(move.face, move.clockwise)
      }
    }

    window.addEventListener("keydown", handleKeyPress)
    return () => window.removeEventListener("keydown", handleKeyPress)
  }, [performMove, isAnimating])

  // Render a single face of the cube
  const renderFace = (face: string, faceState: string[][], transform: string) => {
    if (!faceState) return null

    const cellSize = 300 / cubeSize
    const offset = (300 - cellSize * cubeSize) / 2

    return (
      <div
        className="absolute border-4 border-black"
        style={{
          width: 300,
          height: 300,
          transform,
          transformOrigin: "center center",
        }}
      >
        {faceState.map((row, i) =>
          row.map((color, j) => (
            <div
              key={`${face}-${i}-${j}`}
              className="absolute border border-gray-800 transition-all duration-300"
              style={{
                width: cellSize,
                height: cellSize,
                left: offset + j * cellSize,
                top: offset + i * cellSize,
                backgroundColor: COLORS[color as keyof typeof COLORS],
                boxShadow: "inset 0 0 10px rgba(0,0,0,0.3)",
              }}
            />
          )),
        )}
      </div>
    )
  }

  // Render the 3D cube
  const render3DCube = () => {
    const cubeTransform = `rotateX(${rotation.x}deg) rotateY(${rotation.y}deg)`

    return (
      <div
        ref={cubeRef}
        className="relative mx-auto cursor-grab active:cursor-grabbing"
        style={{
          width: 400,
          height: 400,
          perspective: "1000px",
          transformStyle: "preserve-3d",
        }}
        onMouseDown={handleMouseDown}
      >
        <div
          className="relative"
          style={{
            width: 300,
            height: 300,
            margin: "50px auto",
            transformStyle: "preserve-3d",
            transform: cubeTransform,
            transition: isDragging ? "none" : "transform 0.3s ease",
          }}
        >
          {/* Front face */}
          {renderFace("front", cubeState.front, "translateZ(150px)")}

          {/* Back face */}
          {renderFace("back", cubeState.back, "translateZ(-150px) rotateY(180deg)")}

          {/* Right face */}
          {renderFace("right", cubeState.right, "rotateY(90deg) translateZ(150px)")}

          {/* Left face */}
          {renderFace("left", cubeState.left, "rotateY(-90deg) translateZ(150px)")}

          {/* Top face */}
          {renderFace("top", cubeState.top, "rotateX(90deg) translateZ(150px)")}

          {/* Bottom face */}
          {renderFace("bottom", cubeState.bottom, "rotateX(-90deg) translateZ(150px)")}
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-900 via-blue-900 to-indigo-900 p-4">
      <div className="max-w-6xl mx-auto">
        <h1 className="text-4xl font-bold text-white text-center mb-8">3D Rubik's Cube Solver</h1>

        {/* Controls */}
        <Card className="p-6 mb-8 bg-white/10 backdrop-blur-sm border-white/20">
          <div className="flex flex-wrap gap-4 items-center justify-center">
            <Select value={cubeSize.toString()} onValueChange={(value) => setCubeSize(Number.parseInt(value))}>
              <SelectTrigger className="w-32 bg-white/20 border-white/30 text-white">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="2">2x2x2</SelectItem>
                <SelectItem value="3">3x3x3</SelectItem>
                <SelectItem value="4">4x4x4</SelectItem>
                <SelectItem value="5">5x5x5</SelectItem>
              </SelectContent>
            </Select>

            <Button onClick={scrambleCube} disabled={isAnimating} className="bg-red-600 hover:bg-red-700 text-white">
              <Shuffle className="w-4 h-4 mr-2" />
              Scramble
            </Button>

            <Button
              onClick={undoMove}
              disabled={moveHistory.length === 0 || isAnimating}
              className="bg-blue-600 hover:bg-blue-700 text-white"
            >
              <Undo2 className="w-4 h-4 mr-2" />
              Undo
            </Button>

            <Button
              onClick={getSolvingHelp}
              disabled={!isConnectedToBackend || isAnimating}
              className="bg-purple-600 hover:bg-purple-700 text-white"
            >
              <Lightbulb className="w-4 h-4 mr-2" />
              Get Hint
            </Button>

            <Button onClick={() => setRotation({ x: -15, y: 45 })} className="bg-gray-600 hover:bg-gray-700 text-white">
              <RotateCounterClockwise className="w-4 h-4 mr-2" />
              Reset View
            </Button>

            {/* Backend status indicator */}
            <div className="flex items-center gap-2">
              <div className={`w-3 h-3 rounded-full ${isConnectedToBackend ? "bg-green-500" : "bg-red-500"}`} />
              <span className="text-white text-sm">{isConnectedToBackend ? "Backend Connected" : "Frontend Only"}</span>
            </div>
          </div>
        </Card>

        {/* 3D Cube Display */}
        <div className="flex justify-center mb-8">
          <div className="bg-white/5 backdrop-blur-sm rounded-lg p-8 border border-white/20">
            {render3DCube()}
            <p className="text-white text-center mt-4 text-sm">
              Drag to rotate • Use keyboard shortcuts (R, L, U, D, F, B)
            </p>
          </div>
        </div>

        {/* Move Controls */}
        <Card className="p-6 bg-white/10 backdrop-blur-sm border-white/20">
          <h3 className="text-xl font-semibold text-white mb-4 text-center">Move Controls</h3>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
            {[
              { label: "Right (R)", face: "right", clockwise: true },
              { label: "Right' (R')", face: "right", clockwise: false },
              { label: "Left (L)", face: "left", clockwise: true },
              { label: "Left' (L')", face: "left", clockwise: false },
              { label: "Up (U)", face: "top", clockwise: true },
              { label: "Up' (U')", face: "top", clockwise: false },
              { label: "Down (D)", face: "bottom", clockwise: true },
              { label: "Down' (D')", face: "bottom", clockwise: false },
              { label: "Front (F)", face: "front", clockwise: true },
              { label: "Front' (F')", face: "front", clockwise: false },
              { label: "Back (B)", face: "back", clockwise: true },
              { label: "Back' (B')", face: "back", clockwise: false },
            ].map((move, index) => (
              <Button
                key={index}
                onClick={() => performMove(move.face, move.clockwise)}
                disabled={isAnimating}
                className="bg-green-600 hover:bg-green-700 text-white text-sm"
              >
                {move.clockwise ? <RotateCw className="w-3 h-3 mr-1" /> : <RotateCcw className="w-3 h-3 mr-1" />}
                {move.label}
              </Button>
            ))}
          </div>

          <div className="mt-4 text-center text-white/80 text-sm">
            <p>Use keyboard shortcuts: R, L, U, D, F, B (lowercase for clockwise, uppercase for counter-clockwise)</p>
            <p>Drag the cube to rotate the view • Click "Reset View" to return to default angle</p>
          </div>
        </Card>

        {/* Solve Help Display */}
        {solveHelp && (
          <Card className="mt-6 p-4 bg-white/10 backdrop-blur-sm border-white/20">
            <h3 className="text-lg font-semibold text-white mb-2">Solving Help</h3>
            <div className="text-white">
              <p>
                <strong>Current Step:</strong> {solveHelp.currentStep}
              </p>
              {solveHelp.nextMove && (
                <div className="mt-2">
                  <p>
                    <strong>Next Move:</strong> {solveHelp.nextMove.notation}
                  </p>
                  <Button
                    onClick={() => performMove(solveHelp.nextMove.face, solveHelp.nextMove.clockwise)}
                    disabled={isAnimating}
                    className="mt-2 bg-yellow-600 hover:bg-yellow-700 text-white text-sm"
                  >
                    Execute Move: {solveHelp.nextMove.notation}
                  </Button>
                </div>
              )}
              <p className="mt-2">
                <strong>Message:</strong> {solveHelp.message}
              </p>
              {solveHelp.isSolved && (
                <p className="text-green-400 font-bold mt-2">🎉 Congratulations! Cube is solved!</p>
              )}
            </div>
          </Card>
        )}

        {/* Move History */}
        {moveHistory.length > 0 && (
          <Card className="mt-6 p-4 bg-white/10 backdrop-blur-sm border-white/20">
            <h3 className="text-lg font-semibold text-white mb-2">Move History ({moveHistory.length})</h3>
            <div className="flex flex-wrap gap-2">
              {moveHistory.slice(-20).map((move, index) => (
                <span key={index} className="px-2 py-1 bg-white/20 rounded text-white text-sm">
                  {move.face[0].toUpperCase()}
                  {!move.clockwise ? "'" : ""}
                </span>
              ))}
            </div>
          </Card>
        )}
      </div>
    </div>
  )
}
