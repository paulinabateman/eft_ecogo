package ecogo.repository;

import ecogo.dao.ClienteDAO;
import ecogo.dao.MaterialDAO;
import ecogo.dao.PersistenciaException;
import ecogo.model.Cliente;
import ecogo.model.Material;

import java.util.*;

public class MaterialRepository {

    private final MaterialDAO materialDAO;
    private final ClienteDAO clienteDAO;
    private final List<Material> materiales = new ArrayList<>();

    public MaterialRepository(MaterialDAO materialDAO, ClienteDAO clienteDAO) {
        this.materialDAO = materialDAO;
        this.clienteDAO = clienteDAO;
    }

    public void cargar() throws PersistenciaException {
        List<Material> leidos = materialDAO.obtenerTodos();
        materiales.clear();
        materiales.addAll(leidos);
    }

    public List<Material> listar() {
        return Collections.unmodifiableList(materiales);
    }

    public Optional<Cliente> buscarCliente(String rut) throws PersistenciaException {
        return  clienteDAO.buscarPorRut(rut);
    }

    public void registrar(Material material) throws  PersistenciaException {
        asegurarCliente(material.getCliente());
        materialDAO.insertar(material);
        materiales.add(material);
    }

    public void actualizar(Material material) throws PersistenciaException {
        Material guardado = obtenerModificable(material.getCodigo(), "editarse");
        if (!guardado.permiteCambioA(material.getEstado())) {
            throw new IllegalStateException("El estado solo puede avanzar de " + guardado.getEstado()
                    + " a " + guardado.siguienteEstado() + ".");
        }
        asegurarCliente(material.getCliente());
        materialDAO.actualizar(material);
        materiales.replaceAll(m -> m.getCodigo().equals(material.getCodigo()) ? material : m);
    }

    public void avanzarEstado(Material material) throws PersistenciaException {
        Material guardado = obtenerModificable(material.getCodigo(), "cambiar de estado");
        String siguiente = guardado.siguienteEstado();
        materialDAO.actualizarEstado(guardado.getCodigo(), siguiente);
        guardado.cambiarEstado(siguiente);
    }

    public void eliminar(Material material) throws PersistenciaException {
        Material guardado = obtenerModificable(material.getCodigo(), "eliminarse");
        materialDAO.eliminar(guardado.getCodigo());
        materiales.remove(guardado);
    }

    public List<Material> buscar(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        List<Material> resultado = new ArrayList<>();
        for (Material material : materiales) {
            if (coincide(material, criterio)) {
                resultado.add(material);
            }
        }
        return resultado;
    }
    //===========================================================666

    private Material obtenerModificable(String codigo, String accion) {
        for(Material material : materiales) {
            if (material.getCodigo().equals(codigo)) {
                if (!material.esModificable()) {
                    throw new IllegalStateException("El material " + codigo + " está " + material.getEstado()
                            + ": no puede " + accion + ".");
                }
                return material;
            }
        }
        throw new IllegalStateException("No existe un material con el código " + codigo + ".");
    }

    private void asegurarCliente(Cliente cliente) throws PersistenciaException {
        if(clienteDAO.buscarPorRut(cliente.getRut()).isEmpty()) {
            clienteDAO.insertar(cliente);
        }
    }

    private boolean coincide(Material material, String criterio) {
        if (criterio.isEmpty()){
            return true;
        }
        Cliente cliente = material.getCliente();
        return material.getCodigo().toLowerCase(Locale.ROOT).contains(criterio)
                || cliente.getRut().contains(criterio)
                || cliente.getNombre().toLowerCase(Locale.ROOT).contains(criterio);
    }
}
