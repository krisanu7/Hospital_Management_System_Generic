package hospital.interfaces;
import java.util.List;
import java.util.Optional;
public interface IRepository<T,ID>{ //T is the entity type, ID is the primary key type
      void save(T entity); //save method to save the entity
      List<T> findAll();
      Optional<T> findById(ID id); //find by id method to find the entity by id and return an optional "what is optinal" is a container object which may or may not contain a non-null value on repository
      void update(ID id, T entity);
      void delete(ID id);
}