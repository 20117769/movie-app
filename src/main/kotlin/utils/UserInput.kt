package utils

fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid number.")
    }
}

fun readNextFloat(prompt: String = ""): Float {
    while (true) {
        print(prompt)

        val value = readln().trim().toFloatOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid number.")
    }
}

fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

fun readNextChar(prompt: String = ""): Char {
    while (true) {
        print(prompt)
        val input = readln().trim()

        if (input.length == 1) {
            return input[0]
        }

        println("Please enter exactly one character.")
    }
}

fun readNextBoolean(prompt: String = ""): Boolean {
    while (true) {
        print(prompt)
        when (readlnOrNull()?.trim()?.lowercase()) {
            "yes", "y", "true" -> return true
            "no", "n", "false" -> return false
            else -> println("Please enter y or n.")
        }
    }
}

fun readNextNonBlankLine(prompt: String = ""): String {
    var value = readNextLine(prompt)
    while (value.isBlank()) {
        println("Please enter some text.")
        value = readNextLine(prompt)
    }
    return value
}

fun readNextIntInRange(
    prompt: String = "",
    min: Int,
    max: Int,
): Int {
    var value = readNextInt(prompt)
    while (value < min || value > max) {
        println("Please enter a number from $min to $max.")
        value = readNextInt(prompt)
    }
    return value
}
