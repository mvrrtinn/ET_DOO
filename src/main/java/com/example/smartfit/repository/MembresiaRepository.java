package com.example.smartfit.repository;

import java.sql.SQLException;
import java.util.List;

import com.example.smartfit.DAO.MembresiaDAO;
import com.example.smartfit.model.Membresia;
import com.example.smartfit.model.Socio;


public class MembresiaRepository {
    private final MembresiaDAO dao;

    public MembresiaRepository(MembresiaDAO dao) {
        this.dao = dao;
    }

    public List<Membresia> obtenerTodas() throws SQLException {
        return dao.ListarTodas();
    }

    public List<Socio> obtenerSocios() throws SQLException {
        return dao.ListarSocios();
    }

    public boolean registrar(Membresia m, boolean esSocioNuevo) throws SQLException {
        if (esSocioNuevo) {
            dao.guardarSocioSiNoExiste(m.getSocio());
        }
        return dao.insertar(m);
    }

    public boolean modificar(Membresia m) throws SQLException {
        return dao.actualizar(m);
    }

    public boolean borrar(String codigo) throws SQLException {
        return dao.eliminar(codigo);
    }
}
