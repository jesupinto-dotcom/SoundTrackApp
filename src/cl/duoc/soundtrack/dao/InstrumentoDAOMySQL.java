package cl.duoc.soundtrack.dao;

import cl.duoc.soundtrack.conexion.ConexionBD;
import cl.duoc.soundtrack.modelo.Cliente;
import cl.duoc.soundtrack.modelo.Instrumento;
import cl.duoc.soundtrack.modelo.InstrumentoCuerda;
import cl.duoc.soundtrack.modelo.InstrumentoPercusion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InstrumentoDAOMySQL implements InstrumentoDAO {

    @Override
    public List<Instrumento> obtenerTodos() throws PersistenciaException {
        List<Instrumento> lista = new ArrayList<>();
        String sql = "SELECT * FROM instrumento ORDER BY id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                LocalDate fechaFabricacion = rs.getDate("fecha_fabricacion").toLocalDate();
                String estado = rs.getString("estado");
                String rutCliente = rs.getString("rut_cliente");

                if (idTipo == 1) {
                    int cantidadCuerdas = rs.getInt("cantidad_cuerdas");
                    String tipoCuerda = rs.getString("tipo_cuerda");
                    boolean incluyeExtra = rs.getBoolean("incluye_cuerdas_extra");
                    InstrumentoCuerda ic = new InstrumentoCuerda(
                            codigo, marca, modelo, fechaFabricacion, estado, rutCliente,
                            cantidadCuerdas, tipoCuerda, incluyeExtra);
                    ic.setId(id);
                    lista.add(ic);
                } else if (idTipo == 2) {
                    String materialCasco = rs.getString("material_casco");
                    int cantidadPiezas = rs.getInt("cantidad_piezas");
                    boolean esElectronico = rs.getBoolean("es_electronico");
                    InstrumentoPercusion ip = new InstrumentoPercusion(
                            codigo, marca, modelo, fechaFabricacion, estado, rutCliente,
                            materialCasco, cantidadPiezas, esElectronico);
                    ip.setId(id);
                    lista.add(ip);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los instrumentos desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nombre_completo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"));
                lista.add(c);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los clientes desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Instrumento instrumento) throws PersistenciaException {
        String sql = "INSERT INTO instrumento "
                + "(id_tipo, codigo, marca, modelo, fecha_fabricacion, estado, rut_cliente, "
                + "cantidad_cuerdas, tipo_cuerda, incluye_cuerdas_extra, "
                + "material_casco, cantidad_piezas, es_electronico) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (instrumento instanceof InstrumentoCuerda ic) {
                ps.setInt(1, 1);
                ps.setString(2, ic.getCodigo());
                ps.setString(3, ic.getMarca());
                ps.setString(4, ic.getModelo());
                ps.setDate(5, Date.valueOf(ic.getFechaFabricacion()));
                ps.setString(6, ic.getEstado());
                ps.setString(7, ic.getRutCliente());
                ps.setInt(8, ic.getCantidadCuerdas());
                ps.setString(9, ic.getTipoCuerda());
                ps.setBoolean(10, ic.isIncluyeCuerdasExtra());
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.BOOLEAN);
            } else if (instrumento instanceof InstrumentoPercusion ip) {
                ps.setInt(1, 2);
                ps.setString(2, ip.getCodigo());
                ps.setString(3, ip.getMarca());
                ps.setString(4, ip.getModelo());
                ps.setDate(5, Date.valueOf(ip.getFechaFabricacion()));
                ps.setString(6, ip.getEstado());
                ps.setString(7, ip.getRutCliente());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.BOOLEAN);
                ps.setString(11, ip.getMaterialCasco());
                ps.setInt(12, ip.getCantidadPiezas());
                ps.setBoolean(13, ip.isEsElectronico());
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar el instrumento.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el instrumento: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Instrumento instrumento) throws PersistenciaException {
        String sql = "UPDATE instrumento SET marca = ?, modelo = ?, fecha_fabricacion = ?, estado = ?, rut_cliente = ?, "
                + "cantidad_cuerdas = ?, tipo_cuerda = ?, incluye_cuerdas_extra = ?, "
                + "material_casco = ?, cantidad_piezas = ?, es_electronico = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (instrumento instanceof InstrumentoCuerda ic) {
                ps.setString(1, ic.getMarca());
                ps.setString(2, ic.getModelo());
                ps.setDate(3, Date.valueOf(ic.getFechaFabricacion()));
                ps.setString(4, ic.getEstado());
                ps.setString(5, ic.getRutCliente());
                ps.setInt(6, ic.getCantidadCuerdas());
                ps.setString(7, ic.getTipoCuerda());
                ps.setBoolean(8, ic.isIncluyeCuerdasExtra());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
                ps.setInt(12, ic.getId());
            } else if (instrumento instanceof InstrumentoPercusion ip) {
                ps.setString(1, ip.getMarca());
                ps.setString(2, ip.getModelo());
                ps.setDate(3, Date.valueOf(ip.getFechaFabricacion()));
                ps.setString(4, ip.getEstado());
                ps.setString(5, ip.getRutCliente());
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, ip.getMaterialCasco());
                ps.setInt(10, ip.getCantidadPiezas());
                ps.setBoolean(11, ip.isEsElectronico());
                ps.setInt(12, ip.getId());
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el instrumento para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el instrumento: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM instrumento WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el instrumento para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el instrumento: " + e.getMessage(), e);
        }
    }
}