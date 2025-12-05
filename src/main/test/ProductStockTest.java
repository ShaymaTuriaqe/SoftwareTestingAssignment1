package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductStock main behaviors")
@Tag("regression")
public class ProductStockTest {

    private ProductStock stock;

    @BeforeAll
    static void beforeAll() {
        System.out.println("== Starting ProductStock test suite ==");
    }

    @BeforeEach
    void setUp() {
        stock = new ProductStock("P-001", "WH-1-A3", 10, 3, 50);
    }

    @AfterEach
    void tearDown() {
        // Clean up if needed
    }

    @AfterAll
    static void afterAll() {
        System.out.println("== Finished ProductStock test suite ==");
    }

    // ---------- Constructor ----------
    @Test
    @Tag("sanity")
    @DisplayName("Valid construction initializes fields correctly")
    void constructor_valid() {
        assertAll(
            () -> assertEquals("P-001", stock.getProductId()),
            () -> assertEquals("WH-1-A3", stock.getLocation()),
            () -> assertEquals(10, stock.getOnHand()),
            () -> assertEquals(0, stock.getReserved()),
            () -> assertEquals(3, stock.getReorderThreshold()),
            () -> assertEquals(50, stock.getMaxCapacity())
        );
    }

    @Test
    @DisplayName("Constructor rejects invalid parameters")
    void constructor_invalid_params() {
        assertThrows(IllegalArgumentException.class,
            () -> new ProductStock(null, "LOC", 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new ProductStock("P-001", "", 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new ProductStock("P-001", "LOC", -1, 0, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new ProductStock("P-001", "LOC", 11, 0, 10));
    }

    // ---------- changeLocation ----------
    @Test
    @DisplayName("changeLocation updates location")
    void changeLocation_valid() {
        stock.changeLocation("WH-2-B7");
        assertEquals("WH-2-B7", stock.getLocation());
    }

    @Test
    @DisplayName("changeLocation rejects blank or null")
    void changeLocation_invalid() {
        assertThrows(IllegalArgumentException.class, () -> stock.changeLocation(null));
        assertThrows(IllegalArgumentException.class, () -> stock.changeLocation(""));
        assertThrows(IllegalArgumentException.class, () -> stock.changeLocation(" "));
    }

    // ---------- addStock ----------
    @Test
    @DisplayName("addStock normal case")
    @Timeout(1)
    void addStock_normal() {
        stock.addStock(5);
        assertEquals(15, stock.getOnHand());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 40})
    @DisplayName("addStock parameterized")
    void addStock_parameterized(int amount) {
        int before = stock.getOnHand();
        if (before + amount <= stock.getMaxCapacity()) {
            stock.addStock(amount);
            assertEquals(before + amount, stock.getOnHand());
        } else {
            assertThrows(IllegalStateException.class, () -> stock.addStock(amount));
        }
    }

    @Test
    @DisplayName("addStock rejects non-positive values")
    void addStock_invalidAmounts() {
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(0));
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(-5));
    }

    // ---------- Reservation ----------
    @Nested
    @DisplayName("Reservation scenarios")
    class ReservationTests {
        @Test
        @DisplayName("reserve normal within available")
        void reserve_normal() {
            stock.reserve(3);
            assertEquals(3, stock.getReserved());
            assertEquals(7, stock.getAvailable());
        }

        @Test
        @DisplayName("releaseReservation normal")
        void release_normal() {
            stock.reserve(5);
            stock.releaseReservation(3);
            assertEquals(2, stock.getReserved());
        }

        @Test
        @DisplayName("releaseReservation rejects invalid amounts")
        void releaseReservation_invalid() {
            stock.reserve(2);
            assertThrows(IllegalArgumentException.class, () -> stock.releaseReservation(0));
            assertThrows(IllegalArgumentException.class, () -> stock.releaseReservation(-1));
            assertThrows(IllegalStateException.class, () -> stock.releaseReservation(5));
        }
    } // end ReservationTests

    // ---------- shipReserved ----------
    @Test
    @DisplayName("shipReserved removes from reserved and onHand")
    void shipReserved_normal() {
        stock.reserve(4);
        stock.shipReserved(3);
        assertEquals(1, stock.getReserved());
        assertEquals(7, stock.getOnHand());
    }

    @Test
    @DisplayName("shipReserved fails if amount > onHand")
    void shipReserved_exceedsOnHand() {
        stock.reserve(5);
        stock.removeDamaged(6); // onHand = 4, reserved capped to 4
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(5));
    }

    @Test
    @DisplayName("shipReserved fails if amount > reserved")
    void shipReserved_exceedsReserved() {
        stock.reserve(2);
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(3));
    }

    // ---------- removeDamaged ----------
    @Test
    @DisplayName("removeDamaged normal reduces onHand")
    void removeDamaged_normal() {
        stock.removeDamaged(5);
        assertEquals(5, stock.getOnHand());
    }

    @Test
    @DisplayName("removeDamaged caps reserved if needed")
    void removeDamaged_capsReserved() {
        stock.reserve(8); // reserved=8, onHand=10
        stock.removeDamaged(6); // onHand=4 → reserved should become 4
        assertEquals(4, stock.getReserved());
    }

    @Test
    @DisplayName("removeDamaged fails if amount > onHand")
    void removeDamaged_exceedsOnHand() {
        assertThrows(IllegalStateException.class, () -> stock.removeDamaged(20));
    }

    // ---------- isReorderNeeded ----------
    @Test
    @DisplayName("isReorderNeeded true/false based on threshold")
    void isReorderNeeded_logic() {
        assertFalse(stock.isReorderNeeded());
        stock.reserve(8);
        assertTrue(stock.isReorderNeeded());
    }

    @Test
    @DisplayName("isReorderNeeded false when available equals threshold")
    void isReorderNeeded_equalThreshold() {
        stock.reserve(7); // available = 3, threshold = 3
        assertFalse(stock.isReorderNeeded());
    }

    // ---------- updateReorderThreshold ----------
    @Test
    @DisplayName("updateReorderThreshold valid")
    void updateReorderThreshold_valid() {
        stock.updateReorderThreshold(0);
        assertEquals(0, stock.getReorderThreshold());
    }

    @Test
    @DisplayName("updateReorderThreshold rejects > maxCapacity")
    void updateReorderThreshold_exceedsCapacity() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(51));
    }

    @Test
    @DisplayName("updateReorderThreshold rejects negative values")
    void updateReorderThreshold_negative() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-1));
    }

    // ---------- updateMaxCapacity ----------
    @Test
    @DisplayName("updateMaxCapacity valid")
    void updateMaxCapacity_valid() {
        stock.updateMaxCapacity(60);
        assertEquals(60, stock.getMaxCapacity());
    }

    @Test
    @DisplayName("updateMaxCapacity rejects < onHand")
    void updateMaxCapacity_lessThanOnHand() {
        assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(5));
    }

    @Test
    @DisplayName("updateMaxCapacity rejects non-positive values")
    void updateMaxCapacity_nonPositive() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0));
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(-10));
    }

    @Test
    @DisplayName("updateMaxCapacity adjusts threshold if greater than new capacity")
    void updateMaxCapacity_adjustsThreshold() {
        stock.updateReorderThreshold(40);
        stock.updateMaxCapacity(30); // threshold > capacity → auto-adjust
        assertEquals(30, stock.getReorderThreshold());
    }

    // ---------- toString ----------
    @Test
    @DisplayName("toString includes key fields")
    void toString_includesFields() {
        String output = stock.toString();
        assertTrue(output.contains("productId='P-001'"));
        assertTrue(output.contains("location='WH-1-A3'"));
    }

    // ---------- getters and available ----------
    @Test
    @DisplayName("getAvailable returns onHand - reserved")
    void getAvailable_logic() {
        stock.reserve(4);
        assertEquals(6, stock.getAvailable());
    }

    @Test
    @DisplayName("getters return correct values")
    void getters_work() {
        assertEquals("P-001", stock.getProductId());
        assertEquals("WH-1-A3", stock.getLocation());
        assertEquals(50, stock.getMaxCapacity());
    }

    // ---------- equals & hashCode (only if implemented in ProductStock) ----------
    @Test
    @DisplayName("equals returns true for identical objects")
    void equals_true() {
        ProductStock other = new ProductStock("P-001", "WH-1-A3", 10, 3, 50);
        assertEquals(stock, other);
        assertEquals(stock.hashCode(), other.hashCode());
    }

    @Test
    @DisplayName("equals returns false for different objects")
    void equals_false() {
        ProductStock other = new ProductStock("P-002", "WH-1-A3", 10, 3, 50);
        assertNotEquals(stock, other);
    }

    // ---------- Future feature ----------
    @Disabled("Future feature")
    @Test
    void future_auto_reorder_integration() {
        fail("Not implemented");
    }

    // ---------- Timeout example ----------
    @Test
    void quick_methods_timeout() {
        assertTimeout(Duration.ofMillis(100), () -> {
            stock.addStock(1);
            stock.reserve(1);
            stock.releaseReservation(1);
        });
    }
}
