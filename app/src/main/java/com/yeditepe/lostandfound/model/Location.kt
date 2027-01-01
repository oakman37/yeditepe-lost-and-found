package com.yeditepe.lostandfound.model

data class Location(
    val id: String,
    val name: String,
    val facultyOrBuilding: String = name
)
