package com.example.bugsgame.data.network

import org.simpleframework.xml.Attribute
import org.simpleframework.xml.Element
import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

@Root(name = "ValCurs", strict = false)
data class CbrResponse(
    @field:Attribute(name = "Date", required = false)
    val date: String = "",

    @field:ElementList(name = "Record", inline = true, required = false)
    val records: List<Record> = emptyList()
)

@Root(name = "Record", strict = false)
data class Record(
    @field:Attribute(name = "Date", required = false)
    val date: String = "",

    @field:Attribute(name = "Id", required = false)
    val id: String = "",

    @field:Element(name = "Nominal", required = false)
    val nominal: String = "",

    @field:Element(name = "Value", required = false)
    val value: String = "",

    @field:Element(name = "Name", required = false)
    val name: String = ""
)