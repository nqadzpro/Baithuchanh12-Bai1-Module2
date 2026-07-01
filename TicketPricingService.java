public class TicketPricingService {
    public double calculatePrice(int age, String dayOfWeek, boolean isMember) {
        if (age <= 0 || dayOfWeek == null || dayOfWeek.isBlank()) {
            return -1;
        }
        double basePrice = 100000;
        double multiplier;
        if (age <= 12) {
            multiplier = 0.7;
        } else if (age >= 60) {
            multiplier = 0.6;
        } else {
            multiplier = 1.0;
        }
        switch (dayOfWeek.trim().toLowerCase()) {
            case "tuesday" -> multiplier = 0.5;
            case "saturday", "sunday" -> {
                if (age > 12 && age < 60) {
                    multiplier = 1.2;
                }
            }
            default -> {
            }
        }
        double finalPrice = basePrice * multiplier;
        if (isMember) {
            if (age <= 12) {
                finalPrice -= 10000;
            } else if (!dayOfWeek.equalsIgnoreCase("Tuesday")) {
                finalPrice *= 0.9;
            }
        }
        return finalPrice;
    }
}
//Hàm Legacy
/**
 * HỆ THỐNG BÁN VÉ MEGACINE (LEGACY CODE)
 * Vấn đề: Arrow Anti-Pattern, Nested if-else quá sâu, khó bảo trì.
 */
public class TicketPricingServiceLegacy {

    public double calculatePrice(int age, String dayOfWeek, boolean isMember) {
        double basePrice = 100000;
        double finalPrice = 0;

        // Vấn đề 1: Validate đầu vào ôm trọn toàn bộ logic bên trong
        if (age > 0) {
            if (dayOfWeek != null && !dayOfWeek.isEmpty()) {
                // Vấn đề 2: Logic ngày thứ 3 bị tách rời thiếu nhất quán
                if (dayOfWeek.equalsIgnoreCase("Tuesday")) {
                    finalPrice = basePrice * 0.5; // Happy Day 50%
                } else {
                    // Vấn đề 3: Lồng ghép sâu cho độ tuổi và thành viên
                    if (age <= 12) {
                        if (isMember) {
                            finalPrice = (basePrice * 0.7) - 10000; // Trẻ em + VIP
                        } else {
                            finalPrice = basePrice * 0.7; // Trẻ em
                        }
                    } else if (age >= 60) {
                        finalPrice = basePrice * 0.6; // Người cao tuổi
                    } else {
                        // Người lớn bình thường
                        if (dayOfWeek.equalsIgnoreCase("Saturday") || dayOfWeek.equalsIgnoreCase("Sunday")) {
                            if (isMember) {
                                finalPrice = (basePrice * 1.2) * 0.9; // Cuối tuần + VIP được giảm 10%
                            } else {
                                finalPrice = basePrice * 1.2; // Cuối tuần tăng giá
                            }
                        } else {
                            if (isMember) {
                                finalPrice = basePrice * 0.9; // Ngày thường + VIP
                            } else {
                                finalPrice = basePrice;
                            }
                        }
                    }
                }
            } else {
                return -1; // Lỗi ngày
            }
        } else {
            return -1; // Lỗi tuổi
        }

        return finalPrice;
    }
}
//Hàm Main
public class Main {
    public static void main(String[] args) {
        TicketPricingServiceLegacy legacy = new TicketPricingServiceLegacy();
        TicketPricingService refactored = new TicketPricingService();
        Object[][] testCases = {
                {-5, "Monday", true},
                {10, "Tuesday", false},
                {25, "Sunday", true},
                {65, "Friday", false}
        };
        for (Object[] test : testCases) {
            int age = (int) test[0];
            String day = (String) test[1];
            boolean isMember = (boolean) test[2];
            double legacyPrice = legacy.calculatePrice(age, day, isMember);
            double refactoredPrice = refactored.calculatePrice(age, day, isMember);
            System.out.println("----------------------");
            System.out.println("Age: " + age);
            System.out.println("Day: " + day);
            System.out.println("Member: " + isMember);
            System.out.println("Legacy: " + legacyPrice);
            System.out.println("Refactored: " + refactoredPrice);
            System.out.println("Same? " + (legacyPrice == refactoredPrice));
        }
    }
}