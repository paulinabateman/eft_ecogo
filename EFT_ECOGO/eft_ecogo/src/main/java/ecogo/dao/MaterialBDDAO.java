package ecogo.dao;

import ecogo.conexion.ConexionBD;
import ecogo.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterialBDDAO implements MaterialDAO {

    private static final int TIPO_PLASTICO = 1;
    private static final int TIPO_ALUMINIO = 2;
    private static final int TIPO_VIDRIO = 3;

    private static final String SQL_OBTENER_TODOS =
            "SELECT m.codigo, m.id_tipo, m.id_sucursal, m.peso_gramos, m.id_estado, "
            + "m.resina, m.lavado, m.envase, m.compactado, m.color, m.retornable, "
            + "c.rut, c.nombre, c.telefono "
            + "FROM material m JOIN cliente c ON c.rut = m.rut_cliente "
            + "ORDER BY m.codigo";

    private static final String SQL_SIGUIENTE_NUMERO = "SELECT seq_material.NEXTVAL FROM dual";

    private static final String SQL_INSERTAR =
            "INSERT INTO material (codigo, id_tipo, rut_cliente, id_sucursal, peso_gramos, id_estado, "
            + "resina, lavado, envase, compactado, color, retornable) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE material SET rut_cliente = ?, id_sucursal = ?, peso_gramos = ?, id_estado = ?, "
            + "resina = ?, lavado = ?, envase = ?, compactado = ?, color = ?, retornable = ? "
            + "WHERE  codigo = ?";

    private static final String SQL_ACTUALIZAR_ESTADO = "UPDATE material SET id_estado = ? WHERE codigo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM material WHERE codigo = ?";

    @Override
    public List<Material> obtenerTodos() throws PersistenciaException {
        List<Material> materiales = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                materiales.add(crearMaterial(rs));
            }
            return materiales;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los materiales. " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("La base de datos contiene un material con datos inválidos. "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Material material) throws PersistenciaException {
        int idTipo = obtenerIdTipo(material);
        try (Connection con= ConexionBD.getConnection()) {
            String codigo = generarCodigo(con);
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
                ps.setString(1, codigo);
                ps.setInt(2, idTipo);
                ps.setString(3,material.getCliente().getRut());
                ps.setInt(4, Material.SUCURSALES.indexOf(material.getSucursal()) + 1 );
                ps.setInt(5, material.getPesoGramos());
                ps.setInt(6, Material.ESTADOS.indexOf(material.getEstado()) + 1 );
                asignarDatosPropios(ps, material, 7);
                if(ps.executeUpdate() != 1) {
                    throw new SQLException("No se inserto el material.");
                }
            }
            material.setCodigo(codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el material. " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Material material) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, material.getCliente().getRut());
            ps.setInt(2, Material.SUCURSALES.indexOf(material.getSucursal()) + 1);
            ps.setInt(3,material.getPesoGramos());
            ps.setInt(4, Material.ESTADOS.indexOf(material.getEstado()) + 1);
            asignarDatosPropios(ps, material, 5);
            ps.setString(11, material.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un material con el código " + material.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el material. " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, String estado) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setInt(1, Material.ESTADOS.indexOf(estado) + 1 );
            ps.setString(2, codigo);

            if(ps.executeUpdate() == 0) {
                throw new SQLException("No existe un material con el codigo " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cambiar el estado del material. " + e.getMessage(), e);
        }

    }

    @Override
    public void eliminar (String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un material con el codigo " + codigo + ".");
            }
        }catch (SQLException e) {
            throw  new PersistenciaException("No fue posible eliminar el material." + e.getMessage(), e);
        }
    }

    private String generarCodigo(Connection con) throws SQLException {
        try(PreparedStatement ps = con.prepareStatement(SQL_SIGUIENTE_NUMERO);
            ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("la secuencia no entrego un numero.");
            }
            int numero = rs.getInt(1);
            if(numero > 9999) {
                throw new SQLException("Se alacanzo el maximo de codigos REC-9999.");
            }
            return String.format("REC-%04d", numero);
        }
    }

    private void asignarDatosPropios(PreparedStatement ps, Material material, int pos) throws SQLException {
        for (int i = 0; i < 6; i++) {
            ps.setNull(pos + i, i % 2 == 0 ? Types.VARCHAR : Types.NUMERIC);
        }
        if (material instanceof Plastico plastico){
            ps.setString(pos, plastico.getResina());
            ps.setInt(pos + 1, plastico.isLavado() ? 1 : 0);
        } else if(material instanceof Aluminio aluminio) {
            ps.setString(pos + 2, aluminio.getEnvase());
            ps.setInt(pos + 3, aluminio.isCompactado() ? 1 : 0);
        } else if (material instanceof Vidrio vidrio) {
            ps.setString(pos + 4, vidrio.getColor());
            ps.setInt(pos + 5, vidrio.isRetornable() ? 1 : 0);
        }
    }

    private int obtenerIdTipo(Material material) throws PersistenciaException {
        if (material instanceof Plastico) {
            return TIPO_PLASTICO;
        }
        if (material instanceof Aluminio) {
            return TIPO_ALUMINIO;
        }
        if (material instanceof Vidrio) {
            return TIPO_VIDRIO;
        }
        throw new PersistenciaException("No fue posible guardar el material: tipo no soportado.");
    }

    private String opcionPorId(List<String> opciones, int id) {
        if (id < 1 || id > opciones.size()) {
                    throw new IllegalArgumentException("id de opcion desconocido" + id);
        }
        return opciones.get(id - 1);
    }

    private Material crearMaterial(ResultSet rs) throws  SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        String sucursal = opcionPorId(Material.SUCURSALES, rs.getInt("id_sucursal"));
        int peso = rs.getInt("peso_gramos");
        String estado = opcionPorId(Material.ESTADOS, rs.getInt("id_estado"));

        int idTipo = rs.getInt("id_tipo");
        Material material;
        if (idTipo == TIPO_PLASTICO) {
            material = new Plastico(cliente, sucursal, peso,
                    rs.getString("resina"), rs.getInt("lavado") == 1 );
        }else if (idTipo == TIPO_ALUMINIO) {
            material = new Aluminio(cliente, sucursal, peso,
                    rs.getString("envase"), rs.getInt("compactado") == 1);
        }else if(idTipo == TIPO_VIDRIO) {
            material = new Vidrio(cliente, sucursal, peso,
                    rs.getString("color"), rs.getInt("retornable") == 1);
        } else {
            throw new SQLException("Tipo de material desconocido: " + idTipo);
        }
        material.setCodigo(codigo);
        material.setEstado(estado);
        return material;
    }




}
