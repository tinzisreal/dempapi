package fu.se.democriteriaapi;

import fu.se.democriteriaapi.model.Product;
import fu.se.democriteriaapi.repository.ProductRepository;
import fu.se.democriteriaapi.service.ProductCriteriaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class CriteriaApiDemoRunner implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final ProductCriteriaService criteriaService;

    public CriteriaApiDemoRunner(ProductRepository productRepository, ProductCriteriaService criteriaService) {
        this.productRepository = productRepository;
        this.criteriaService = criteriaService;
    }

    @Override
    public void run(String... args) throws Exception {

        System.out.println("\n--- DEMO 1: Find Electronics below $1000 ---");
        List<Product> electronics = criteriaService.findProductsExplicitly(null, "Electronics", null, 1000.0);
        electronics.forEach(p -> System.out.println("Found: " + p.getName() + " - $" + p.getPrice()));

        System.out.println("\n--- DEMO 4: Only Product Names in 'Electronics' ---");
        List<String> names = criteriaService.findOnlyProductNames("Electronics");
        System.out.println("Names: " + String.join(", ", names));

        System.out.println("\n--- DEMO 5: Count Products in 'Electronics' ---");
        Long count = criteriaService.countProductsByCategory("Electronics");
        System.out.println("Electronic items count: " + count);

        System.out.println("\n--- DEMO 6: Condensed Info (Name & Price) ---");
        List<Object[]> info = criteriaService.getCondensedInfo();
        info.forEach(row -> System.out.println("Item: " + row[0] + " costs " + row[1]));
        
        System.out.println("\n=== DEMO FINISHED ===");
    }
}
