package com.tian.assignment2

import android.app.AlertDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.floor

class MainActivity : ComponentActivity() {
    private final val initialState = "AAAAAAAABCDEFDCB________________________________bcdefdcbaaaaaaaa"
    private var history = mutableStateListOf<String> (
        "AAAAAAAABCDEFDCB________________________________bcdefdcbaaaaaaaa"
    )
    private var historySet = mutableSetOf<String>(
        "AAAAAAAABCDEFDCB________________________________bcdefdcbaaaaaaaa"
    )
    private var actionHistory = mutableStateListOf<String>()
    private var gameOver = mutableStateOf(false)
    private var showDialog = mutableStateOf(false)
    private var userAction = mutableStateOf("move")
    private var array = mutableStateListOf<MutableList<Char>>(
        mutableStateListOf('A', 'A', 'A', 'A', 'A', 'A', 'A', 'A'),
        mutableStateListOf('B', 'C', 'D', 'E', 'F', 'D', 'C', 'B'),
        mutableStateListOf('_', '_', '_', '_', '_', '_', '_', '_'),
        mutableStateListOf('_', '_', '_', '_', '_', '_', '_', '_'),
        mutableStateListOf('_', '_', '_', '_', '_', '_', '_', '_'),
        mutableStateListOf('_', '_', '_', '_', '_', '_', '_', '_'),
        mutableStateListOf('b', 'c', 'd', 'e', 'f', 'd', 'c', 'b'),
        mutableStateListOf('a', 'a', 'a', 'a', 'a', 'a', 'a', 'a'),
    )
    private var player = mutableStateOf(1)
    private var remaining_steps = mutableIntStateOf(4)
    private var chosenItem = mutableStateListOf<Int>(-1, -1)
    private var draggedItem =  mutableStateListOf<Int>(-1, -1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Column(
                modifier = Modifier.padding(top = 40.dp).fillMaxWidth()
            ) {
                Arimaa(game_state = array) { x,y ->
                    placePiece(x, y)
                }
                Text(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    text = "Current player is ${if(player.value == 1) "Gold" else "Silver"}"
                )
                Text(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    text = "${remaining_steps.intValue} step(s) left"
                )
                Button(
                    onClick = { endTurn() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RectangleShape,
                    enabled = !gameOver.value && remaining_steps.intValue < 4
                ) {
                    Text(
                        fontSize = 20.sp,
                        text = "End Your Turn"
                    )
                }
                Button(
                    onClick = { undoTurn() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RectangleShape,
                    enabled = !gameOver.value && remaining_steps.intValue < 4
                ) {
                    Text(
                        fontSize = 20.sp,
                        text = "Undo Last Step"
                    )
                }
                Button(
                    onClick = { resetGame() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RectangleShape
                ) {
                    Text(
                        fontSize = 20.sp,
                        text = "Reset Game"
                    )
                }
                if(showDialog.value && (remaining_steps.intValue > 1)) {
                    Dialog(
                        onDismissRequest = {}
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Color.White)
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = ("Select 1 action to perform"),
                                fontSize = 24.sp,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            Text(
                                text = ("The chess pieces that can be pushed or pulled will be marked in yellow. Click on the yellow chess piece to push or pull."),
                                fontSize = 20.sp,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            Text(
                                text = ("If your remaining steps are less than 2 steps, you may not pull/push opponent's piece"),
                                fontSize = 16.sp,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(top = 8.dp)
                            ) {
                                Button(
                                    onClick = { chooseAction("pull") },
                                    modifier = Modifier.padding(end = 10.dp),
                                    enabled = remaining_steps.intValue > 1
                                ) {
                                    Text(text = "Pull")
                                }
                                Button(
                                    onClick = { chooseAction("push") },
                                    modifier = Modifier.padding(end = 10.dp),
                                    enabled = remaining_steps.intValue > 1
                                ) {
                                    Text(text = "Push")
                                }
                                Button(
                                    onClick = { chooseAction("forceMove") },
                                    modifier = Modifier.padding(end = 10.dp),
                                ) {
                                    Text(text = "Move")
                                }
                            }

                        }
                    }
                }
            }
        }
    }

    private fun chooseAction(actionName: String) {
        userAction.value = actionName
        showDialog.value = false
    }

    private fun areDifferentSides(a: Char, b: Char): Boolean {
        return (a - 'a' >= 0 && b - 'a' < 0) || (a- 'a' < 0 && b - 'a' >= 0)
    }

    private fun placePiece(x: Int, y: Int) {
        if(gameOver.value) return
        // uncheck
        if(x == chosenItem[0] && y == chosenItem[1]) {
            chosenItem[0] = -1
            chosenItem[1] = -1
            draggedItem[0] = -1
            draggedItem[1] = -1
            userAction.value = "move"
            return
        }
        // used up moves
        if(remaining_steps.intValue <= 0) {
            return notification("You have used up your moves")
        }
        if(array[x][y] != '_') {
            // choose which piece to pull/push
            if((userAction.value == "pull" || userAction.value == "push") && draggedItem[0] < 0 && chosenItem[0] >= 0) {
                if(Math.abs(x - chosenItem[0]) + Math.abs(y - chosenItem[1]) > 1) return
                draggedItem[0] = x
                draggedItem[1] = y
                return
            }
            if(chosenItem[0] < 0) {
                // player 1 uses gold pieces, player 2 uses silver pieces
                if((player.value == 1 && array[x][y] - 'a' >= 0) || (player.value != 1 && array[x][y] - 'a' < 0)) {
                    return notification("This is not your chess piece")
                }
                var curPiece = array[x][y]
                var pieceA = if(x - 1 >= 0) array[x - 1][y] else '_'
                var pieceB = if(x + 1 < 8) array[x + 1][y] else '_'
                var pieceC = if(y - 1 >= 0) array[x][y - 1] else '_'
                var pieceD = if(y + 1 < 8) array[x][y + 1] else '_'

                // freeze
                if(
                    (pieceA != '_' && areDifferentSides(curPiece, pieceA) && pieceA.lowercaseChar() - curPiece.lowercaseChar() > 0) ||
                    (pieceB != '_' && areDifferentSides(curPiece, pieceB) && pieceB.lowercaseChar() - curPiece.lowercaseChar() > 0) ||
                    (pieceC != '_' && areDifferentSides(curPiece, pieceC) && pieceC.lowercaseChar() - curPiece.lowercaseChar() > 0) ||
                    (pieceD != '_' && areDifferentSides(curPiece, pieceD) && pieceD.lowercaseChar() - curPiece.lowercaseChar() > 0)
                ) {
                    return notification("This piece has been frozen")
                }
                chosenItem[0] = x
                chosenItem[1] = y

                // pop up the pull/push dialog when eligible
                if(
                    (remaining_steps.intValue > 1) && userAction.value == "move" &&
                    ((pieceA != '_' && areDifferentSides(curPiece, pieceA) && curPiece.lowercaseChar() - pieceA.lowercaseChar() > 0) ||
                    (pieceB != '_' && areDifferentSides(curPiece, pieceB) && curPiece.lowercaseChar() - pieceB.lowercaseChar() > 0) ||
                    (pieceC != '_' && areDifferentSides(curPiece, pieceC) && curPiece.lowercaseChar() - pieceC.lowercaseChar() > 0) ||
                    (pieceD != '_' && areDifferentSides(curPiece, pieceD) && curPiece.lowercaseChar() - pieceD.lowercaseChar() > 0))
                ) {
                    showDialog.value = true
                    return
                }
            }
        } else if(chosenItem[0] >= 0) {
            if((userAction.value == "pull" || userAction.value == "push") && draggedItem[0] < 0 ) {
                return notification("Please select a piece to pull/push")
            }
            if(userAction.value == "push") {
                if(userAction.value == "push" && draggedItem[0] >= 0 && Math.abs(x - draggedItem[0]) + Math.abs(y - draggedItem[1]) > 1)
                    return notification("Can only push one step at a time")
            } else if(Math.abs(x - chosenItem[0]) + Math.abs(y - chosenItem[1]) > 1) {
                return notification("Only 1 step allowed for each move")
            }
            if(array[chosenItem[0]][chosenItem[1]] == 'A' && x < chosenItem[0]) {
                return notification("Rabbit can't move backward!")
            }
            if(array[chosenItem[0]][chosenItem[1]] == 'a' && x > chosenItem[0]) {
                return notification("Rabbit can't move backward!")
            }

            // when pulling a piece, drag opponent's piece to the place your piece were
            if(userAction.value == "pull" && draggedItem[0] >= 0) {
                array[x][y] = array[chosenItem[0]][chosenItem[1]]
                array[chosenItem[0]][chosenItem[1]] = array[draggedItem[0]][draggedItem[1]]
                array[draggedItem[0]][draggedItem[1]] = '_'
            } else if (userAction.value == "push" && draggedItem[0] >= 0) {
                array[x][y] = array[draggedItem[0]][draggedItem[1]]
                array[draggedItem[0]][draggedItem[1]] = array[chosenItem[0]][chosenItem[1]]
                array[chosenItem[0]][chosenItem[1]] = '_'
            } else {
                array[x][y] = array[chosenItem[0]][chosenItem[1]]
                array[chosenItem[0]][chosenItem[1]] = '_'
            }

            var newState: StringBuilder = StringBuilder()
            for(i in 0 until 8) {
                for(j in 0 until 8) {
                    // Trap grid, when a chess piece is in it and there are no chess pieces around it, remove the chess piece
                    if((i == 2 || i == 5) && (j == 2 || j == 5)) {
                        if(
                            array[i][j] != '_' && (array[i][j] - 'a' < 0) &&
                            !((array[i - 1][j] != '_' && array[i - 1][j] - 'a' < 0 ) ||
                                    (array[i + 1][j] != '_' && array[i + 1][j] - 'a' < 0 ) ||
                                    (array[i][j - 1] != '_' && array[i][j - 1] - 'a' < 0 ) ||
                                    (array[i][j + 1] != '_' && array[i][j + 1] - 'a' < 0 ))
                        ) {
                            array[i][j] = '_'
                        }
                        if(
                            array[i][j] != '_' && (array[i][j] - 'a' >= 0) &&
                            !((array[i - 1][j] != '_' && array[i - 1][j] - 'a' >= 0 ) ||
                                    (array[i + 1][j] != '_' && array[i + 1][j] - 'a' >= 0 ) ||
                                    (array[i][j - 1] != '_' && array[i][j - 1] - 'a' >= 0 ) ||
                                    (array[i][j + 1] != '_' && array[i][j + 1] - 'a' >= 0 ))
                        ) {
                            array[i][j] = '_'
                        }
                    }
                    newState.append(array[i][j])

                    if(i == 0 && array[i][j] == 'a'){
                        gameOver.value = true
                        chosenItem[0] = -1
                        draggedItem[0] = -1
                        return notification("Silver wins")
                    }
                    if(i == 7 && array[i][j] == 'A') {
                        gameOver.value = true
                        chosenItem[0] = -1
                        draggedItem[0] = -1
                        return notification("Gold wins")
                    }
                }
            }
            var currentState = newState.toString()
            if(!historySet.add(currentState)) {
                // rollback
                var temp = array[x][y]
                if(userAction.value == "pull" && draggedItem[0] >= 0) {
                    array[draggedItem[0]][draggedItem[1]] = array[chosenItem[0]][chosenItem[1]]
                    array[chosenItem[0]][chosenItem[1]] = array[x][y]
                    array[x][y] = '_'
                } else if (userAction.value == "push" && draggedItem[0] >= 0) {
                    array[chosenItem[0]][chosenItem[1]] = array[draggedItem[0]][draggedItem[1]]
                    array[draggedItem[0]][draggedItem[1]] = array[x][y]
                    array[x][y] = '_'
                } else {
                    array[x][y] = array[chosenItem[0]][chosenItem[1]]
                    array[chosenItem[0]][chosenItem[1]] = temp
                }
                return notification("This board state already exists. You can't move the piece here.")
            }
            history.add(currentState)
            actionHistory.add(userAction.value)

            chosenItem[0] = -1
            chosenItem[1] = -1
            draggedItem[0] = -1
            draggedItem[1] = -1
            if(userAction.value == "pull" || userAction.value == "push") {
                remaining_steps.intValue -= 2
            } else {
                remaining_steps.intValue--
            }
            userAction.value = "move"
        }
    }

    private fun endTurn() {
        if(remaining_steps.intValue >= 4) return
        chosenItem[0] = -1
        chosenItem[1] = -1
        draggedItem[0] = -1
        draggedItem[1] = -1
        remaining_steps.intValue = 4
        this.player.value = if(this.player.value == 1) 2 else 1
    }

    private fun undoTurn() {
        if(remaining_steps.intValue >= 4) return
        var lastStep = history.last()
        var lastAction = actionHistory[actionHistory.size - 1]
        history.removeAt(history.size - 1)
        historySet.remove(lastStep)
        actionHistory.removeAt(actionHistory.size - 1)
        if(lastAction == "pull" || lastAction == "push") {
            remaining_steps.intValue += 2
        } else {
            remaining_steps.intValue++
        }
        var prev = history.last()
        var idx = 0
        for(i in 0 until 8) {
            for(j in 0 until  8) {
                array[i][j] = prev.get(idx)
                idx++
            }
        }
        chosenItem[0] = -1
        chosenItem[1] = -1
        draggedItem[0] = -1
        draggedItem[1] = -1
        userAction.value = "move"
    }

    private fun resetGame() {
        var idx = 0
        for(i in 0 until 8) {
            for(j in 0 until 8) {
                array[i][j] = initialState.get(idx)
                idx++
            }
        }
        history.clear()
        gameOver.value = false
        history.add(initialState)
        userAction.value = "move"
        actionHistory.clear()
        historySet.clear()
        historySet.add(initialState)
        player.value = 1
        remaining_steps.intValue = 4
        chosenItem[0] = -1
        chosenItem[1] = -1
        draggedItem[0] = -1
        draggedItem[1] = -1
    }

    @Composable
    fun Arimaa(game_state: MutableList<MutableList<Char>>, onAttemptMove: (x: Int, y: Int) -> Unit) {

        var width by remember{ mutableStateOf(0.0f) }
        var height by remember{ mutableStateOf(0.0f) }
        var cell_width by remember{ mutableStateOf(0.0f) }
        var cell_height by remember{ mutableStateOf(0.0f) }

        val context = LocalContext.current
        val imageMap = mapOf(
            'F' to ImageBitmap.imageResource(context.resources, R.drawable.g6),
            'E' to ImageBitmap.imageResource(context.resources, R.drawable.g5),
            'D' to ImageBitmap.imageResource(context.resources, R.drawable.g4),
            'C' to ImageBitmap.imageResource(context.resources, R.drawable.g3),
            'B' to ImageBitmap.imageResource(context.resources, R.drawable.g2),
            'A' to ImageBitmap.imageResource(context.resources, R.drawable.g1),
            'f' to ImageBitmap.imageResource(context.resources, R.drawable.s6),
            'e' to ImageBitmap.imageResource(context.resources, R.drawable.s5),
            'd' to ImageBitmap.imageResource(context.resources, R.drawable.s4),
            'c' to ImageBitmap.imageResource(context.resources, R.drawable.s3),
            'b' to ImageBitmap.imageResource(context.resources, R.drawable.s2),
            'a' to ImageBitmap.imageResource(context.resources, R.drawable.s1),
        )

        Canvas(modifier = Modifier
            .aspectRatio(1.0f)
            .pointerInput(key1 = Unit) {
                detectTapGestures(
                    onTap = {
                        var cell_x = floor(it.x / cell_width).toInt()
                        var cell_y = floor(it.y / cell_height).toInt()
                        onAttemptMove(cell_x, cell_y)
                    }
                )
            }) {
                width = size.width
                height = size.height
                cell_width = width / 8.0f
                cell_height = height / 8.0f


                drawRect(color = Color.Black, size = Size(width, height))

                drawRect(color = Color.Gray, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * 2, cell_height * 2))
                drawRect(color = Color.Gray, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * 2, cell_height * 5))
                drawRect(color = Color.Gray, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * 5, cell_height * 2))
                drawRect(color = Color.Gray, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * 5, cell_height * 5))
                if(chosenItem[0] >= 0) {
                    drawRect(color = Color.White, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * chosenItem[0], cell_height * chosenItem[1]))

                    // highlight the pieces you can pull or push
                    if(draggedItem[0] < 0) {
                        if(remaining_steps.intValue > 1) {
                            var curPiece = array[chosenItem[0]][chosenItem[1]]
                            var pieceA = if(chosenItem[0] - 1 >= 0) array[chosenItem[0] - 1][chosenItem[1]] else '_'
                            var pieceB = if(chosenItem[0] + 1 < 8) array[chosenItem[0] + 1][chosenItem[1]] else '_'
                            var pieceC = if(chosenItem[1] - 1 >= 0) array[chosenItem[0]][chosenItem[1] - 1] else '_'
                            var pieceD = if(chosenItem[1] + 1 < 8) array[chosenItem[0]][chosenItem[1] + 1] else '_'

                            if(userAction.value != "forceMove") {
                                if(pieceA != '_' && areDifferentSides(curPiece, pieceA) && curPiece.lowercaseChar() - pieceA.lowercaseChar() > 0) {
                                    drawRect(color = Color.Yellow, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0] - 1), cell_height * chosenItem[1]))
                                }
                                if(pieceB != '_' && areDifferentSides(curPiece, pieceB) && curPiece.lowercaseChar() - pieceB.lowercaseChar() > 0) {
                                    drawRect(color = Color.Yellow, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0] + 1), cell_height * chosenItem[1]))
                                }
                                if(pieceC != '_' && areDifferentSides(curPiece, pieceC) && curPiece.lowercaseChar() - pieceC.lowercaseChar() > 0) {
                                    drawRect(color = Color.Yellow, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0]), cell_height * (chosenItem[1] - 1)))
                                }
                                if(pieceD != '_' && areDifferentSides(curPiece, pieceD) && curPiece.lowercaseChar() - pieceD.lowercaseChar() > 0) {
                                    drawRect(color = Color.Yellow, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0]), cell_height * (chosenItem[1] + 1)))
                                }
                            }
                        }
                    } else {
                        drawRect(color = Color.Red, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (draggedItem[0]), cell_height * draggedItem[1]))
                    }

                    // when moving or pulling, move user's piece
                    if(userAction.value == "move" || userAction.value == "forceMove" || (userAction.value == "pull" && draggedItem[0] >= 0)) {
                        if(chosenItem[0] + 1 < 8 && game_state[chosenItem[0] + 1][chosenItem[1]] == '_' && game_state[chosenItem[0]][chosenItem[1]] != 'a') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0] + 1), cell_height * chosenItem[1]))
                        }
                        if(chosenItem[0] - 1 >= 0 && game_state[chosenItem[0] - 1][chosenItem[1]] == '_' && game_state[chosenItem[0]][chosenItem[1]] != 'A') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0] - 1), cell_height * chosenItem[1]))
                        }
                        if(chosenItem[1] - 1 >= 0 && game_state[chosenItem[0]][chosenItem[1] - 1] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0]), cell_height * (chosenItem[1] - 1)))
                        }
                        if(chosenItem[1] + 1 < 8 && game_state[chosenItem[0]][chosenItem[1] + 1] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (chosenItem[0]), cell_height * (chosenItem[1] + 1)))
                        }
                    }

                    // when pushing, move opponent's piece
                    if(userAction.value == "push" && draggedItem[0] >= 0) {
                        if(draggedItem[0] + 1 < 8 && game_state[draggedItem[0] + 1][draggedItem[1]] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (draggedItem[0] + 1), cell_height * draggedItem[1]))
                        }
                        if(draggedItem[0] - 1 >= 0 && game_state[draggedItem[0] - 1][draggedItem[1]] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (draggedItem[0] - 1), cell_height * draggedItem[1]))
                        }
                        if(draggedItem[1] - 1 >= 0 && game_state[draggedItem[0]][draggedItem[1] - 1] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (draggedItem[0]), cell_height * (draggedItem[1] - 1)))
                        }
                        if(draggedItem[1] + 1 < 8 && game_state[draggedItem[0]][draggedItem[1] + 1] == '_') {
                            drawRect(color = Color.Green, size = Size(cell_width, cell_height), topLeft = Offset(cell_width * (draggedItem[0]), cell_height * (draggedItem[1] + 1)))
                        }
                    }
                }

                // Draw the lines on the board
                for(i in 1 until  8) {
                    withTransform({
                        translate(i * cell_width, 0.0f)
                    }) {
                        drawLine(Color.White, start = Offset(0.0f, 0.0f), end = Offset(0.0f, height))
                    }
                }
                for(i in 1 until 8) {
                    withTransform({
                        translate(0.0f, i * cell_height)
                    }) {
                        drawLine(Color.White, start = Offset(0.0f, 0.0f), end = Offset(width, 0.0f))
                    }
                }

                // draw chess pieces
                for(i in 0 until 8) {
                    for(j in 0 until 8) {
                        if(game_state[i][j] != '_') {
                            withTransform({
                                translate(i * cell_width, j * cell_height)
                            }) {
                                val key = game_state[i][j]
                                imageMap[key]?.let {
                                    drawImage(
                                        image = it,
                                        dstSize = IntSize(cell_width.toInt(), cell_height.toInt())
                                    )
                                }
                            }
                        }
                    }
                }
            }
    }

    private fun notification(content: String) {
        val builder = AlertDialog.Builder(this).setTitle("Notification")
        return builder.setMessage(content).create().show()
    }
}