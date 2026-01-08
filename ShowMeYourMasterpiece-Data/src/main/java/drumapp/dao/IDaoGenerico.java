package drumapp.dao;

import java.util.List;

public interface IDaoGenerico <T, ID>{
	
	List<T> listar() throws Exception;
    T obtener(ID id) throws Exception;
    void crear(T entidad) throws Exception;
    void borrar(ID id) throws Exception;
}
