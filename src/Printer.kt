private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[44;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private fun painted(state: CellState): String {
    val style = when (state) {
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
        else -> ""
    }
    return if (style.isEmpty()) " ${state.symbol} " else "$style ${state.symbol} $RESET"
}
