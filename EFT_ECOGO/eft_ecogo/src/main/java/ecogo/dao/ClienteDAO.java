package ecogo.dao;

import ecogo.model.Cliente;

import java.util.Optional;

public interface ClienteDAO {

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;


}
