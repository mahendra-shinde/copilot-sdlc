public abstract class ProductFactory {
    public abstract Product createBasicProduct(String name);

    public abstract Product createPremiumProduct(String name);

    public static ProductFactory createFactory(String factoryType) {
        if (factoryType == null || factoryType.trim().isEmpty()) {
            throw new IllegalArgumentException("Factory type must not be null or empty.");
        }

        switch (factoryType.trim().toUpperCase()) {
            case "RETAIL":
                return new RetailProductFactory();
            case "WHOLESALE":
                return new WholesaleProductFactory();
            default:
                throw new IllegalArgumentException("Unsupported factory type: " + factoryType);
        }
    }
}
