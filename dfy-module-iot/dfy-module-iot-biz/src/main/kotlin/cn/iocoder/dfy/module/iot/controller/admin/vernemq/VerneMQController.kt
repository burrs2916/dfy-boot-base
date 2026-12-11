package cn.iocoder.dfy.module.iot.controller.admin.vernemq

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RestController
import javax.annotation.security.PermitAll


@Tag(name = "管理后台 - 用户VerneMQ鉴权")
@RestController
@RequestMapping("/iot/mqtt")
class VerneMQController {

    @RequestMapping(
        value = ["/auth"],
        method = [RequestMethod.POST, RequestMethod.GET],
        consumes = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @PermitAll
    fun authOnRegister(@RequestBody(required = false) body: String?): ResponseEntity<Map<String, String>> {

        println("【Auth】接收到原始请求: $body")

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(mapOf(
                "result" to "ok"
            ))

    }

    @RequestMapping(
        value = ["/acl"],
        method = [RequestMethod.POST, RequestMethod.GET],
        consumes = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @PermitAll
    fun authOnAcl(@RequestBody(required = false) body: String?): ResponseEntity<Map<String, String>> {

        println("【ACL】接收到原始请求: $body")

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(mapOf("result" to "ok"))
    }
}