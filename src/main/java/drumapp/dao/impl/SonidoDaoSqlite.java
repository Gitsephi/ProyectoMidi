package drumapp.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import drumapp.dao.IDaoGenerico;
import drumapp.modelo.Sonido;
import drumapp.util.GestorConexionSGDB;

public class SonidoDaoSqlite implements IDaoGenerico<Sonido, Integer> {

	@Override
	public List<Sonido> listar() throws Exception {
		String sql = "SELECT * FROM T_Sonido";
		List<Sonido> lista = new ArrayList<>();

		try (Connection conn = GestorConexionSGDB.getConexion();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				Sonido s = new Sonido();
				s.setIdSonido(rs.getInt("id_sonido"));
				s.setNombre(rs.getString("nombre"));
				s.setTipo(Sonido.TipoSonido.valueOf(rs.getString("tipo")));
				s.setNotaMidi(rs.getInt("nota_midi"));
				s.setRutaArchivo(rs.getString("ruta_archivo"));
				s.setEsPredeterminado(rs.getBoolean("es_predeterminado"));

				lista.add(s);
			}
		}

		return lista;
	}

	@Override
	public Sonido obtener(Integer id) throws Exception {
		String sql = "SELECT * FROM T_Sonido WHERE id_sonido = ?";

		try (Connection conn = GestorConexionSGDB.getConexion();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				Sonido s = new Sonido();
				s.setIdSonido(rs.getInt("id_sonido"));
				s.setNombre(rs.getString("nombre"));
				s.setTipo(Sonido.TipoSonido.valueOf(rs.getString("tipo")));
				s.setNotaMidi(rs.getInt("nota_midi"));
				s.setRutaArchivo(rs.getString("ruta_archivo"));
				s.setEsPredeterminado(rs.getBoolean("es_predeterminado"));
				return s;
			}
		}

		return null;
	}

	@Override
	public void crear(Sonido entidad) throws Exception {
		String sql = """
				INSERT INTO T_Sonido (nombre, tipo, nota_midi, ruta_archivo, es_predeterminado)
				VALUES (?, ?, ?, ?, ?)
				""";

		try (Connection conn = GestorConexionSGDB.getConexion();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, entidad.getNombre());
			stmt.setString(2, entidad.getTipo().toString());
			stmt.setObject(3, entidad.getNotaMidi());
			stmt.setString(4, entidad.getRutaArchivo());
			stmt.setBoolean(5, entidad.isEsPredeterminado());

			stmt.executeUpdate();
		}
	}

	@Override
	public void borrar(Integer id) throws Exception {
		String sql = "DELETE FROM T_Sonido WHERE id_sonido = ?";
		try (Connection conn = GestorConexionSGDB.getConexion();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);
			stmt.executeUpdate();
		}
	}
}
