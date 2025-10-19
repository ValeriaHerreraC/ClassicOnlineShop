package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;
import common.test.tool.entity.Shop;

import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.*;

public class Exercise8Test extends ClassicOnlineStore {

    @Difficult
    @Test
    public void itemsNotOnSale() {
        Stream<Customer> customerStream = this.mall.getCustomerList().stream();
        Stream<Shop> shopStream = this.mall.getShopList().stream();

        /**
         * Create a set of item names that are in {@link Customer.wantToBuy} but not on sale in any shop.
         */
        // 1️⃣ Get all items on sale across all shops
        Set<String> itemsOnSale = shopStream
                .flatMap(shop -> shop.getItemList().stream())
                .map(Item::getName)
                .collect(Collectors.toSet());

        // 2️⃣ Get all items customers want
        Set<String> itemsWanted = customerStream
                .flatMap(c -> c.getWantToBuy().stream())
                .map(Item::getName)
                .collect(Collectors.toSet());

        // 3️⃣ Items wanted but not on sale
        Set<String> itemSetNotOnSale = itemsWanted.stream()
                .filter(name -> !itemsOnSale.contains(name))
                .collect(Collectors.toSet());

        assertThat(itemSetNotOnSale, hasSize(3));
        assertThat(itemSetNotOnSale, hasItems("bag", "pants", "coat"));
    }

    @Difficult
    @Test
    public void havingEnoughMoney() {
        Stream<Customer> customerStream = this.mall.getCustomerList().stream();
        Stream<Shop> shopStream = this.mall.getShopList().stream();

        // Build a map of item name → cheapest price
        Map<String, Long> cheapestItemPrice = shopStream
                .flatMap(shop -> shop.getItemList().stream())
                .collect(Collectors.groupingBy(
                        Item::getName,
                        Collectors.mapping(Item::getPrice, Collectors.minBy(Long::compare))
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().orElse(0L) // fallback price 0 if not present
                ));

        // Filter customers who have enough money to buy all their wanted items
        List<String> customerNameList = this.mall.getCustomerList().stream()
                .filter(c -> {
                    long totalCost = c.getWantToBuy().stream()
                            .mapToLong(item -> cheapestItemPrice.getOrDefault(item.getName(), 0L))
                            .sum();
                    return c.getBudget() >= totalCost;
                })
                .map(Customer::getName)
                .collect(Collectors.toList());

        assertThat(customerNameList, hasSize(7));
        assertThat(customerNameList, hasItems("Joe", "Patrick", "Chris", "Kathy", "Alice", "Andrew", "Amy"));
    }
}
