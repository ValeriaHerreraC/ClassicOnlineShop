package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.annotation.Easy;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;

import org.junit.Test;

import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;

public class Exercise9Test extends ClassicOnlineStore {

    @Easy
    @Test
    public void simplestStringJoin() {
        List<Customer> customerList = this.mall.getCustomerList();

        /**
         * Implement a {@link Collector} which can create a String with comma separated names shown in the assertion.
         * The collector will be used by serial stream.
         */
        Collector<String, StringJoiner, String> toCsv =
                Collector.of(
                        StringJoiner::new,
                        (sj, s) -> sj.add(s),
                        StringJoiner::merge,
                        StringJoiner::toString
                );

        String nameAsCsv = customerList.stream()
                .map(Customer::getName)
                .collect(toCsv);

        assertThat(nameAsCsv, is("Joe,Steven,Patrick,Diana,Chris,Kathy,Alice,Andrew,Martin,Amy"));
    }

    @Difficult
    @Test
    public void mapKeyedByItems() {
        List<Customer> customerList = this.mall.getCustomerList();

        /**
         * Implement a {@link Collector} which can create a {@link Map} with keys as item and
         * values as {@link Set} of customers who are wanting to buy that item.
         * The collector will be used by parallel stream.
         */
        Collector<Customer, ?, Map<String, Set<String>>> toItemAsKey =
                Collector.of(
                        HashMap::new,
                        (map, customer) -> customer.getWantToBuy().forEach(item ->
                                map.computeIfAbsent(item.getName(), k -> Collections.synchronizedSet(new HashSet<>()))
                                        .add(customer.getName())
                        ),
                        (map1, map2) -> {
                            map2.forEach((k, v) ->
                                    map1.computeIfAbsent(k, key -> Collections.synchronizedSet(new HashSet<>()))
                                            .addAll(v)
                            );
                            return map1;
                        }
                );

        Map<String, Set<String>> itemMap =
                customerList.stream().parallel().collect(toItemAsKey);

        // ✅ Assertions
        assertThat(itemMap.get("plane"), containsInAnyOrder("Chris"));
        assertThat(itemMap.get("onion"), containsInAnyOrder("Patrick", "Amy"));
        assertThat(itemMap.get("ice cream"), containsInAnyOrder("Patrick", "Steven"));
        assertThat(itemMap.get("earphone"), containsInAnyOrder("Steven"));
        assertThat(itemMap.get("plate"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("fork"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("cable"), containsInAnyOrder("Diana", "Steven"));
        assertThat(itemMap.get("desk"), containsInAnyOrder("Alice"));
    }

}
