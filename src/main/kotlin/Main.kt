import io.github.oshai.kotlinlogging.KotlinLogging
import utils.readNextInt

private val logger = KotlinLogging.logger {}

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |        MOVIE APP               |
         > ----------------------------------
         > | MOVIE MENU                     |
         > |   1) Movies                    |
         > |   2) Actors                    |
         > |   3) Roles                     |
         > |   4) Search                    |
         > |   5) Reports                   |
         > |   6) Save / Load               |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> println("Movies are not available yet")
            2 -> println("Actors are not available yet")
            3 -> println("Roles are not available yet")
            4 -> println("Search is not available yet")
            5 -> println("Reports are not available yet")
            6 -> println("Save / Load is not available yet")
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun main() {
    logger.info { "Movie App Started" }
    runMenu()
    logger.info { "Movie App Exiting" }
}
