package ecogo.dao;

import ecogo.conexion.ConexionBD;
import ecogo.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ClienteBDDAO implements ClienteDAO {

    private static final String SQL_BUSCAR = "SELECT rut, nombre, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?,?,?)";


    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(rs.getString("rut"), rs.getString("nombre"),
                            rs.getString("telefono")));
                }
                return Optional.empty();
            }
            catch (SQLException e) {
                throw new PersistenciaException("No fue posible buscar el cliente. " + e.getMessage(), e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1,cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se inserto el cliente.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible el cliente." + e.getMessage(), e);
        }
    }

}
