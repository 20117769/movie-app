package model

data class Actor(var id: Int = 0, var name: String = "", var birthYear: Int = 0, var nationality: String = "")
{
    override fun toString(): String {
        return """Actor:
        |ID = $id
        |Name = $name
        |Birth year = $birthYear
        |Nationality = $nationality""".trimMargin()
    }
}