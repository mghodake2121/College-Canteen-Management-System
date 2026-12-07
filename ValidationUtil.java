

public final class ValidationUtil {

    private ValidationUtil() {
    }

    // Validate food name
    public static void validateFoodName(String name)
            throws InvalidInputException {

        if (name == null || name.trim().isEmpty()) {

            throw new InvalidInputException(
                    "Food name cannot be empty.");
        }

        if (name.length() > 100) {

            throw new InvalidInputException(
                    "Food name cannot exceed 100 characters.");
        }
    }

    // Validate food price
    public static void validatePrice(double price)
            throws InvalidInputException {

        if (!Double.isFinite(price) || price <= 0) {

            throw new InvalidInputException(
                    "Price must be greater than zero.");
        }
    }

    // Validate available stock
    public static void validateStock(int stock)
            throws InvalidInputException {

        if (stock < 0) {

            throw new InvalidInputException(
                    "Stock cannot be negative.");
        }
    }

    // Validate order or restock quantity
    public static void validateQuantity(int quantity)
            throws InvalidInputException {

        if (quantity <= 0) {

            throw new InvalidInputException(
                    "Quantity must be greater than zero.");
        }
    }

    // Validate complete food details
    public static void validateFood(
            String name, double price, int stock)
            throws InvalidInputException {

        validateFoodName(name);
        validatePrice(price);
        validateStock(stock);
    }
}

class InvalidInputException extends Exception {

    public InvalidInputException(String message) {

        super(message);
    }
}
