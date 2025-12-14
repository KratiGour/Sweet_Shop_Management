package com.sweetshopmanagement.sweet_shop_management;

import com.sweetshopmanagement.sweet_shop_management.model.sweet;
import com.sweetshopmanagement.sweet_shop_management.repository.SweetRepository;
import com.sweetshopmanagement.sweet_shop_management.service.SweetService;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

public class SweetServiceTest {
    @Test
    void createSweet_shouldThrow_whenPriceOrQuantityNegative() {
        SweetRepository repo = Mockito.mock(SweetRepository.class);
        SweetService service = new SweetService(repo);

        sweet invalidSweet = new sweet("Ladoo", "Indian", -10.0, 5);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.createSweet(invalidSweet));
    }

    @Test
    void getAllSweets_shouldReturnListFromRepository() {
        SweetRepository repo = Mockito.mock(SweetRepository.class);
        SweetService service = new SweetService(repo);

        sweet s1 = new sweet("Ladoo", "Indian", 10.0, 5);
        sweet s2 = new sweet("Barfi", "Indian", 15.0, 3);

        List<sweet> mockList = List.of(s1, s2);
        Mockito.when(repo.findAll()).thenReturn(mockList);

        List<sweet> result = service.getAllSweets();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Ladoo", result.get(0).getName());
    }
    @Test
void searchByName_shouldReturnMatchingSweets() {
    SweetRepository repo = Mockito.mock(SweetRepository.class);
    SweetService service = new SweetService(repo);

    sweet s1 = new sweet("Ladoo", "Indian", 10.0, 5);
    sweet s2 = new sweet("Laddu Mix", "Indian", 15.0, 3);
    sweet s3 = new sweet("Barfi", "Indian", 20.0, 2);

    List<sweet> mockList = List.of(s1, s2);
    Mockito.when(repo.findByNameContainingIgnoreCase("lad")).thenReturn(mockList);

    List<sweet> result = service.searchByName("lad");

    Assertions.assertEquals(2, result.size());
    Assertions.assertEquals("Ladoo", result.get(0).getName());
}

}
