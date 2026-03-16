package fu.se.democriteriaapi.service;

import fu.se.democriteriaapi.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductCriteriaService {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Product> findProductsExplicitly(String name, String category, Double minPrice, Double maxPrice) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Product> cq = cb.createQuery(Product.class);

        Root<Product> product = cq.from(Product.class);

        List<Predicate> predicates = new ArrayList<>();
        if (name != null && !name.isEmpty()) {
            predicates.add(cb.like(product.get("name"), "%" + name + "%"));
        }
        if (category != null && !category.isEmpty()) {
            predicates.add(cb.equal(product.get("category"), category));
        }
        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(product.get("price"), minPrice));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(product.get("price"), maxPrice));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.desc(product.get("price")));

        TypedQuery<Product> typedQuery = entityManager.createQuery(cq);

        return typedQuery.getResultList();
    }

    public List<String> findOnlyProductNames(String category) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> cq = cb.createQuery(String.class);
        Root<Product> product = cq.from(Product.class);

        cq.select(product.get("name"));
        if (category != null) {
            cq.where(cb.equal(product.get("category"), category));
        }

        // Tách riêng TypedQuery
        TypedQuery<String> typedQuery = entityManager.createQuery(cq);
        return typedQuery.getResultList();
    }

    public Long countProductsByCategory(String category) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Product> product = cq.from(Product.class);

        cq.select(cb.count(product));
        cq.where(cb.equal(product.get("category"), category));

        // Tách riêng TypedQuery
        TypedQuery<Long> typedQuery = entityManager.createQuery(cq);
        return typedQuery.getSingleResult();
    }

    public List<Object[]> getCondensedInfo() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<Product> product = cq.from(Product.class);

        cq.select(cb.array(product.get("name"), product.get("price")));

        // Tách riêng TypedQuery
        TypedQuery<Object[]> typedQuery = entityManager.createQuery(cq);
        return typedQuery.getResultList();
    }



    public List<Product> searchWithSql(String name, Double minPrice, Double maxPrice) {
        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE 1=1 ");
        Map<String, Object> params = new HashMap<>();

        if (name != null) {
            sql.append(" AND name LIKE :name");
            params.put("name", "%" + name + "%");
        }
        if (minPrice != null) {
            sql.append(" AND price >= :minPrice");
            params.put("minPrice", minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND price <= :maxPrice");
            params.put("maxPrice", maxPrice);
        }

        Query query = entityManager.createNativeQuery(sql.toString(), Product.class);
        params.forEach(query::setParameter);

        return query.getResultList();
    }

    public List<Product> searchWithCriteria(String name, Double minPrice, Double maxPrice) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);

        List<Predicate> predicates = new ArrayList<>();

        if (name != null) {
            predicates.add(cb.like(root.get("name"), "%" + name + "%"));
        }
        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(cq).getResultList();
    }


}
