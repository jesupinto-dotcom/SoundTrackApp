package cl.duoc.soundtrack.dao;

import cl.duoc.soundtrack.modelo.Cliente;
import cl.duoc.soundtrack.modelo.Instrumento;
import java.util.List;

public interface InstrumentoDAO {
    List<Instrumento> obtenerTodos() throws PersistenciaException;
    List<Cliente> obtenerClientes() throws PersistenciaException;
    void insertar(Instrumento instrumento) throws PersistenciaException;
    void actualizar(Instrumento instrumento) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}