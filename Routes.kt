import java.io.File

fun main() {
    val hoops = (0..95).map { i ->
        listOf(i / 16 * 16 + (i + 1) % 16, i / 16 * 16 + (i + 15) % 16)
    }
    val bridges = (0..15).flatMap { a ->
        (3..5).flatMap { b ->
            (3..5).map { c ->
                listOf(a, (a + b) % 16, (a + b + c) % 16, (a + b + c + 3) % 16)
            }
        }
    }
    check(bridges.all { it.distinct().size == 4 })
    File("routes.js").writeText("const hoops=$hoops,patterns=$bridges;")
}
