public class RetailProductFactory extends ProductFactory {
    @Override
    public Product createBasicProduct(String name) {
        return new Product(name, 49.99, 1);
    }

    @Override
    public Product createPremiumProduct(String name) {
        return new Product(name, 149.99, 1);
    }
}
