public class WholesaleProductFactory extends ProductFactory {
    @Override
    public Product createBasicProduct(String name) {
        return new Product(name, 39.99, 50);
    }

    @Override
    public Product createPremiumProduct(String name) {
        return new Product(name, 119.99, 50);
    }
}
