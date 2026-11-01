package com.example.bugsgame.data.network

import org.simpleframework.xml.Attribute
import org.simpleframework.xml.Element
import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

@Root(name = "ValCurs", strict = false)
data class CbrResponse(
    @field:ElementList(name = "Record", inline = true, required = false)
    var records: List<Record> = emptyList()
)

@Root(name = "Record", strict = false)
data class Record(
    @field:Element(name = "Value", required = false)
    var value: String = ""
)