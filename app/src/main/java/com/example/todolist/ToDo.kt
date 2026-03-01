package com.example.todolist

data class ToDo(
    var title: String,
    var detail: String
) {
    override fun toString(): String {
        return "$title\n$detail"
    }
}