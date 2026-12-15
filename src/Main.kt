import kotlin.random.Random

// ДЗ №4: общий метод чтения координат (возвращает null, если введено quit)
fun readCoordinate(prompt: String, allowQuit: Boolean = false): Pair<Int, Int>? {
    while (true) {
        println(prompt)
        val rawInput = readln().trim()

        if (allowQuit && rawInput.equals("quit", ignoreCase = true)) {
            return null
        }

        val input = rawInput.split(Regex("\\s+"))
        if (input.size != 2) {
            println("Ошибка: нужно два числа через пробел.")
            continue
        }
        val r = input[0].toIntOrNull()
        val c = input[1].toIntOrNull()
        if (r == null || c == null) {
            println("Ошибка: координаты должны быть числами.")
            continue
        }
        if (r !in 0..9 || c !in 0..9) {
            println("Ошибка: координаты за границей поля (нужно от 0 до 9). Попробуйте снова.")
            continue
        }
        return Pair(r, c)
    }
}

fun chooseDifficulty(): Difficulty {
    while (true) {
        println("Выберите уровень сложности (1 - EASY, 2 - MEDIUM, 3 - HARD):")
        when (readln().trim().lowercase()) {
            "1", "easy" -> return Difficulty.EASY
            "2", "medium" -> return Difficulty.MEDIUM
            "3", "hard" -> return Difficulty.HARD
            else -> println("Ошибка: введите 1, 2 или 3.")
        }
    }
}

fun placePlayerShips(player: Player) {
    val plan = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)
    var index = 0

    while (index < plan.size) {
        val expectedSize = plan[index]
        println()
        println("Ставим корабль #${index + 1} из ${plan.size} ($expectedSize палуб).")
        printField(player, false)

        val coord = readCoordinate("Введите начальную координату (row col):") ?: continue
        val (startRow, startCol) = coord

        println("Введите тип корабля (1, 2, 3 или 4):")
        val size = readln().trim().toIntOrNull()
        if (size == null || size !in 1..4) {
            println("Ошибка: тип корабля должен быть 1, 2, 3 или 4.")
            continue
        }
        if (size != expectedSize) {
            println("Сейчас нужно ставить корабль из $expectedSize палуб, а не $size.")
            continue
        }

        println("Введите направление (h — вправо, v — вниз):")
        val dir = readln().trim().lowercase()
        if (dir != "h" && dir != "v") {
            println("Ошибка: направление должно быть h или v.")
            continue
        }
        val horizontal = (dir == "h")

        val ok = player.placeShip(startRow, startCol, size, horizontal)
        if (ok) {
            println("Корабль поставлен!")
            index++
        } else {
            println("Нельзя поставить корабль здесь. Попробуйте снова.")
        }
    }
    println()
    println("Все корабли расставлены!")
    printField(player, false)
}

fun placeEnemyShips(enemy: Player) {
    val plan = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)
    val maxAttempts = 1000

    var attempt = 0
    var index = 0
    while (index < plan.size) {
        val size = plan[index]
        val startRow = Random.nextInt(0, 10)
        val startCol = Random.nextInt(0, 10)
        val horizontal = Random.nextBoolean()

        val ok = enemy.placeShip(startRow, startCol, size, horizontal)
        if (ok) {
            index++
            attempt = 0
        } else {
            attempt++
            if (attempt > maxAttempts) {
                println("Компьютер не смог расставить корабли. Сбрасываем поле...")
                enemy.reset()
                index = 0
                attempt = 0
            }
        }
    }
    println("Компьютер расставил корабли.")
}

fun isGameOver(player: Player, enemy: Player): Boolean {
    return !player.hasShips() || !enemy.hasShips()
}

fun main() {
    val player = Player("Вы")
    val enemy = Player("Компьютер")

    printRules()

    while (true) {
        player.reset()
        enemy.reset()

        val difficulty = chooseDifficulty()
        val ai = EnemyAI(player, difficulty)
        ai.reset()

        println("\n=== РАССТАНОВКА ВАШИХ КОРАБЛЕЙ ===")
        placePlayerShips(player)

        println("\n=== КОМПЬЮТЕР РАССТАВЛЯЕТ КОРАБЛИ ===")
        placeEnemyShips(enemy)

        println("\n=== ИГРА НАЧАЛАСЬ ===")
        println("(Для выхода из игры введите quit)")

        var playerTurn = true
        var moves = 0
        var exited = false

        while (!isGameOver(player, enemy)) {
            printBothFields(player, enemy)
            println("Кораблей осталось — у вас: ${player.countShips()}, у врага: ${enemy.countShips()} (потоплено врагом: ${player.sunkShips()}, вами: ${enemy.sunkShips()})")
            println()

            if (playerTurn) {
                val coord = readCoordinate("Ваш ход. Введите координаты выстрела (row col) или quit:", allowQuit = true)
                if (coord == null) {
                    println("Вы вышли из игры.")
                    exited = true
                    break
                }

                val (r, c) = coord
                if (!enemy.canShootAt(r, c)) {
                    println("Ошибка: вы уже стреляли в эту клетку! Выберите другую.")
                    continue
                }

                moves++
                val hit = enemy.shoot(r, c)
                if (hit) {
                    println("Попадание!")
                } else {
                    println("Промах.")
                    playerTurn = false
                }
            } else {
                println("Ход компьютера...")
                val (r, c) = ai.chooseShot()

                moves++
                val hit = player.shoot(r, c)
                ai.onShotResult(r, c, hit)

                if (hit) {
                    println("Компьютер попал в ($r, $c)!")
                } else {
                    println("Компьютер промахнулся в ($r, $c).")
                    playerTurn = true
                }
            }
            println()
        }

        if (!exited) {
            printBothFields(player, enemy)
            if (enemy.hasShips()) {
                println("Победил компьютер!")
            } else {
                println("Вы победили!")
            }
            println("Игра длилась $moves ходов.")
            println("Компьютер потопил ${ai.countSunkShips()} кораблей.")
            println(player.status())
            println(enemy.status())
        }

        println("\nСыграть ещё раз? (y/n):")
        if (readln().trim().lowercase() != "y") break
    }
}
