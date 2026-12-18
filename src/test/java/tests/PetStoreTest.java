package tests;

import animals.AnimalType;
import animals.petstore.pet.attributes.Breed;
import animals.petstore.pet.attributes.Gender;
import animals.petstore.pet.attributes.Skin;
import animals.petstore.pet.types.Cat;
import animals.petstore.pet.types.Dog;
import animals.petstore.pet.types.Bird;
import animals.petstore.store.DuplicatePetStoreRecordException;
import animals.petstore.store.PetNotFoundSaleException;
import animals.petstore.store.PetStore;
import number.Numbers;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

public class PetStoreTest
{
    private static PetStore petStore;

    @BeforeEach
    public void loadThePetStoreInventory()
    {
        petStore = new PetStore();
        petStore.init();
    }

    @Test
    @DisplayName("Inventory Count Test")
    public void validateInventory()
    {
        assertEquals(5, petStore.getPetsForSale().size(),"Inventory counts are off!");
    }

    @Test
    @DisplayName("Print Inventory Test")
    public void printInventoryTest()
    {
        petStore.printInventory();
    }

    @Test
    @DisplayName("Sale of Poodle Remove Item Test")
    public void poodleSoldTest() throws DuplicatePetStoreRecordException, PetNotFoundSaleException {
        int inventorySize = petStore.getPetsForSale().size() - 1;
        Dog poodle = new Dog(AnimalType.DOMESTIC, Skin.FUR, Gender.MALE, Breed.POODLE,
                new BigDecimal("650.00"), 1);

        // Validation
        petStore.soldPetItem(poodle);
        assertEquals(inventorySize, petStore.getPetsForSale().size(), "Expected inventory does not match actual");
    }

    @Test
    @DisplayName("Poodle Duplicate Record Exception Test")
    public void poodleDupRecordExceptionTest() {
        petStore.addPetInventoryItem(new Dog(AnimalType.DOMESTIC, Skin.FUR, Gender.MALE, Breed.POODLE,
                new BigDecimal("650.00"), 1));
        Dog poodle = new Dog(AnimalType.DOMESTIC, Skin.FUR, Gender.MALE, Breed.POODLE,
                new BigDecimal("650.00"), 1);

        // Validation
        String expectedMessage = "Duplicate Dog record store id [1]";
        Exception exception = assertThrows(DuplicatePetStoreRecordException.class, () ->{
            petStore.soldPetItem(poodle);});
        assertEquals(expectedMessage, exception.getMessage(), "DuplicateRecordExceptionTest was NOT encountered!");

    }

    @Test
    @DisplayName("Sale of Sphynx Remove Item Test")
    public void sphynxSoldTest() throws DuplicatePetStoreRecordException, PetNotFoundSaleException {
        int inventorySize = petStore.getPetsForSale().size() - 1;

        Cat sphynx = new Cat(AnimalType.DOMESTIC, Skin.UNKNOWN, Gender.FEMALE, Breed.SPHYNX,
                new BigDecimal("100.00"),2);
        Cat removedItem = (Cat) petStore.soldPetItem(sphynx);

        // Validation
        assertEquals(inventorySize, petStore.getPetsForSale().size(), "Expected inventory does not match actual");
        assertEquals(sphynx.getPetStoreId(), removedItem.getPetStoreId(), "The cat items are identical");
    }

    /**
     * Limitations to test factory as it does not instantiate before all
     * @return list of {@link DynamicNode} that contains the test results
     * @throws DuplicatePetStoreRecordException if duplicate pet record is found
     * @throws PetNotFoundSaleException if pet is not found
     */
    @TestFactory
    @DisplayName("Sale of Sphynx Remove Item Test2")
    public Stream<DynamicNode> sphynxSoldTest2() throws DuplicatePetStoreRecordException, PetNotFoundSaleException {
        int inventorySize = petStore.getPetsForSale().size() - 1;

        Cat sphynx = new Cat(AnimalType.DOMESTIC, Skin.UNKNOWN, Gender.FEMALE, Breed.SPHYNX,
                new BigDecimal("100.00"),2);
        Cat removedItem = (Cat) petStore.soldPetItem(sphynx);

        // Validation
        List<DynamicNode> nodes = new ArrayList<>();
        List<DynamicTest> dynamicTests = Arrays.asList(
                dynamicTest("Inventory Check Size Test ", () -> assertEquals(inventorySize,
                        petStore.getPetsForSale().size())),
                dynamicTest("The cat objects match ", () -> assertEquals(sphynx.toString(),
                        removedItem.toString()))
                );
        nodes.add(dynamicContainer("Cat Item 2 Test", dynamicTests));//dynamicNode("", dynamicContainers);

        return nodes.stream();
    }

    /**
     * Example of parameterized test
     * @param number to be tested
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 4, 6, -10, 128, Integer.MIN_VALUE}) // six numbers
    void isNumberEven(int number)
    {
        assertTrue(Numbers.isEven(number));
    }


    /**
     * Test for {@link PetStore} specifically the soldPetItem(Pet) method.
     * Verifies that selling a pet with no id throws PetNotFoundSaleException.
     * Pets never added to the store don't have an id which means the sale must be rejected
     */
    @Test
    @DisplayName("Sale of Pet Not In Store Exception Test")
    public void petNotFoundSaleExceptionTest() {

        // build a pet that is NOT in the store (no id)
        Dog strayDog = new Dog(AnimalType.WILD, Skin.FUR, Gender.MALE, Breed.UNKNOWN);

        // should throw and not return a pet
        Exception exception = assertThrows(PetNotFoundSaleException.class, () -> petStore.soldPetItem(strayDog));

        // exception message should be this
        assertEquals("The Pet is not part of the pet store!!", exception.getMessage(),
                "PetNotFoundSaleException was NOT encountered!");
    }

    /**
     * Tests for {@link PetStore} for the method identifySoldCatFromInventory
     * for the part where it throws if there are two cats with the same pet store id
     */
    @Test
    @DisplayName("Duplicate Cat Record Exception Test")
    public void duplicateCatRecordExceptionTest() {

        // we add a cat with id 2, but init() already has a cat with that same id
        petStore.addPetInventoryItem(new Cat(AnimalType.DOMESTIC, Skin.HAIR, Gender.MALE,
                Breed.BURMESE, new BigDecimal("65.00"), 2));

        // we sell a cat which also has the id 2
        Cat sphynx = new Cat(AnimalType.DOMESTIC, Skin.UNKNOWN, Gender.FEMALE,
                Breed.SPHYNX, new BigDecimal("100.00"), 2);

        // two cats have the same id 2 which means the store can't tell them apart
        Exception exception = assertThrows(DuplicatePetStoreRecordException.class,
                () -> petStore.soldPetItem(sphynx));

        // should name the duplicate id
        assertEquals("Duplicate Cat record store id [2]", exception.getMessage(),
                "DuplicatePetStoreRecordException was NOT encountered!");
    }

    @Test
    @DisplayName("Sale of Cardinal Remove Item Test")
    public void birdSoldTest() throws DuplicatePetStoreRecordException, PetNotFoundSaleException {

        // add a bird to the store
        Bird cardinal = new Bird(AnimalType.DOMESTIC, Skin.FEATHERS, Gender.MALE,
                Breed.CARDINAL, new BigDecimal("120.00"), 4);
        petStore.addPetInventoryItem(cardinal);

        // hold the size of the inventory after the sale
        int inventorySize = petStore.getPetsForSale().size() - 1;

        // sell the bird (or remove it)
        Bird removedItem = (Bird) petStore.soldPetItem(cardinal);

        // in theory, the inventory should be reduced by one
        assertEquals(inventorySize, petStore.getPetsForSale().size(), "Expected inventory does not match actual");

        // the bird that was returned should match the one sold
        assertEquals(cardinal.getPetStoreId(), removedItem.getPetStoreId(), "The bird items are identical");
    }

    @Test
    @DisplayName("Duplicate Bird Record Exception Test")
    public void duplicateBirdRecordExceptionTest() {

        // Two birds with the same id
        petStore.addPetInventoryItem(new Bird(AnimalType.DOMESTIC, Skin.FEATHERS, Gender.MALE,
                Breed.CARDINAL, new BigDecimal("120.00"), 4));
        petStore.addPetInventoryItem(new Bird(AnimalType.DOMESTIC, Skin.FEATHERS, Gender.FEMALE,
                Breed.BLUE_JAY, new BigDecimal("150.00"), 4));

        Bird cardinal = new Bird(AnimalType.DOMESTIC, Skin.FEATHERS, Gender.MALE,
                Breed.CARDINAL, new BigDecimal("120.00"), 4);

        // should throw because of duplicate id
        Exception exception = assertThrows(DuplicatePetStoreRecordException.class,
                () -> petStore.soldPetItem(cardinal));

        // message should name the duplicate id
        assertEquals("Duplicate Bird record store id [4]", exception.getMessage(),
                "DuplicatePetStoreRecordException was NOT encountered!");
    }
}
