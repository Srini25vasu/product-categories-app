package com.example.catalog

import com.jayway.jsonpath.JsonPath
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

/** POSTs [json] to [url], asserts 201 Created and returns the id of the created resource. */
fun MockMvc.createAndGetId(
    url: String,
    json: String,
): Long {
    val body =
        post(url) {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect { status { isCreated() } }
            .andReturn()
            .response.contentAsString
    return JsonPath.read<Number>(body, "$.id").toLong()
}

fun MockMvc.createCategory(
    name: String,
    parentId: Long? = null,
): Long = createAndGetId("/api/v1/categories", """{"name":"$name","parentId":$parentId}""")
