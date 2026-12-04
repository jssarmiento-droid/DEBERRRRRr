package suda.com.herramientasmatutino.model

data class Client(
    var id: Long? = null,
    val name: String
)

data class CreateClientRequest(
    val name: String
)
