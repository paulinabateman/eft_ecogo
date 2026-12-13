package ecogo.dao;

import ecogo.model.Material;

import java.util.List;

public interface MaterialDAO {

    List<Material> obtenerTodos() throws PersistenciaException;

    void insertar(Material material) throws PersistenciaException;
    void actualizar(Material material) throws PersistenciaException;
    void actualizarEstado(String codigo, String estado) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
