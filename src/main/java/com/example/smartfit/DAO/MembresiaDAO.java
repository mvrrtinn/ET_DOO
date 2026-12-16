package com.example.smartfit.DAO;

import java.sql.SQLException;
import java.util.List;
import com.example.smartfit.model.Socio;
import com.example.smartfit.model.Membresia;


public interface MembresiaDAO {
    List<Membresia> ListarTodas () throws SQLException;
    List<Socio> ListarSocios () throws SQLException;
    boolean insertar(Membresia m) throws SQLException;
    boolean actualizar(Membresia m) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;


    void guardarSocioSiNoExiste(Socio s) throws  SQLException;
}
