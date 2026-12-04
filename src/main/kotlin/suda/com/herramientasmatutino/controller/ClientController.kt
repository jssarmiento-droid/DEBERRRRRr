package suda.com.herramientasmatutino.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import suda.com.herramientasmatutino.model.Client
import suda.com.herramientasmatutino.model.CreateClientRequest
import suda.com.herramientasmatutino.service.ClientService

@RestController
@RequestMapping("/clients")
class ClientController(
    private val clientService: ClientService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@RequestBody request: CreateClientRequest): Client =
        clientService.crear(request.name)
}
