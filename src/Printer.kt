fun printField(player: Player, hideShips: Boolean) {
    print("  ")
    for (c in 0..9) print("$c ")
    println()
    for (r in 0..9) {
        print("$r ")
        for (c in 0..9) {
            val state = player.field()[r][c]
            val shown = if (hideShips && state == CellState.SHIP) CellState.EMPTY else state
            print("${shown.toChar()} ")
        }
        println()
    }
}

fun printBothFields(player: Player, enemy: Player) {
    println("=== Поле игрока ${player.name} ===       === Поле игрока ${enemy.name} ===")
    print("  ")
    for (c in 0..9) print("$c ")
    print("       ")
    print("  ")
    for (c in 0..9) print("$c ")
    println()

    for (r in 0..9) {
        print("$r ")
        for (c in 0..9) print("${player.field()[r][c].toChar()} ")
        print("       ")
        print("$r ")
        for (c in 0..9) {
            val state = enemy.field()[r][c]
            val shown = if (state == CellState.SHIP) CellState.EMPTY else state
            print("${shown.toChar()} ")
        }
        println()
    }
}

fun printRules() {
    println("==========================================")
    println("          МОРСКОЙ БОЙ — ПРАВИЛА")
    println("==========================================")
    println("Поле 10x10. Координаты: сначала строка (0-9), потом столбец (0-9).")
    println()
    println("Корабли, которые нужно расставить:")
    println("  1 корабль  x 4 палубы")
    println("  2 корабля  x 3 палубы")
    println("  3 корабля  x 2 палубы")
    println("  4 корабля  x 1 палуба")
    println("Итого: 10 кораблей, 20 палуб.")
    println()
    println("Правила расстановки:")
    println("  * Корабли не могут выходить за границы поля.")
    println("  * Корабли не могут пересекаться.")
    println("  * Корабли не могут касаться друг друга даже углами.")
    println()
    println("Формат ввода корабля:")
    println("  1. Начальная координата: строка и столбец через пробел (например: 2 3)")
    println("  2. Тип корабля: 1, 2, 3 или 4")
    println("  3. Направление: h — горизонтально вправо, v — вертикально вниз")
    println("==========================================")
    println()
}
