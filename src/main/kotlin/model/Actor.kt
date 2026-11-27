package model

data class Actor(var id: Int, var name: String, var birthYear: Int, var nationality: String) {

    override fun toString(): String {
        return """Actor:
        |ID = $id
        |Name = $name
        |Birth year = $birthYear
        |Nationality = $nationality""".trimMargin()
    }
}