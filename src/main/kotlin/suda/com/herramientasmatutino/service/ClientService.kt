package suda.com.herramientasmatutino.service

import org.springframework.dao.DuplicateKeyException
import org.springframework.stereotype.Service
import suda.com.herramientasmatutino.model.Client
import suda.com.herramientasmatutino.repository.ClientRepository

@Service
class ClientService(
    private val clientRepository: ClientRepository
) {

    fun crear(name: String): Client {
        val normalizedName = name.trim()
        require(normalizedName.isNotBlank()) { "El nombre del cliente es obligatorio" }

        if (clientRepository.existsByName(normalizedName)) {
            throw BusinessRuleException("El cliente '$normalizedName' ya existe")
        }

        return try {
            clientRepository.save(Client(name = normalizedName))
        } catch (_: DuplicateKeyException) {
            throw BusinessRuleException("El cliente '$normalizedName' ya existe")
        }
    }

    fun existe(name: String): Boolean = clientRepository.existsByName(name.trim())
}
