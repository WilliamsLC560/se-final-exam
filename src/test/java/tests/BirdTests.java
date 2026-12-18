package tests;

import animals.AnimalType;
import animals.petstore.pet.attributes.Breed;
import animals.petstore.pet.attributes.Gender;
import animals.petstore.pet.attributes.Skin;
import animals.petstore.pet.types.Bird;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BirdTests {

    private static Bird actualBird;

    @BeforeAll
    public static void createAnimals()
    {
        actualBird = new Bird(AnimalType.DOMESTIC, Skin.FEATHERS, Gender.UNKNOWN, Breed.UNKNOWN);
    }

    @Test
    @Order(1)
    @DisplayName("Animal Test Type Tests Domestic")
    public void animalTypeTests()
    {
        assertEquals(AnimalType.DOMESTIC, actualBird.getAnimalType(), "Animal Type Expected[" + AnimalType.DOMESTIC
                + "] Actual[" + actualBird.getAnimalType() + "]");
    }

    @Test
    @Order(1)
    @DisplayName("Bird Speak Tweet Tests")
    public void birdGoesTweetTest()
    {
        assertEquals("The bird goes tweet! tweet!", actualBird.speak(), "I was expecting tweet");
    }

    @Test
    @Order(1)
    @DisplayName("Bird Feathers is it Hyperallergetic")
    public void birdHyperAllergeticTests()
    {
        assertEquals("The bird is not hyperallergetic!", actualBird.birdHypoallergenic(),
                "The bird is not hyperallergetic!");
    }

    @Test
    @Order(1)
    @DisplayName("Bird has TWO legs Test")
    public void legTests()
    {
        assertEquals(2, actualBird.getNumberOfLegs(), "Birds should have 2 legs");
    }

    @Test
    @Order(2)
    @DisplayName("Bird Gender Test Female")
    public void genderTestFeMale()
    {
        actualBird = new Bird(AnimalType.WILD, Skin.FEATHERS, Gender.FEMALE, Breed.UNKNOWN);
        assertEquals(Gender.FEMALE, actualBird.getGender(), "Expecting Female Gender!");
    }

    @Test
    @Order(2)
    @DisplayName("Bird Breed Test BLUE JAY")
    public void birdBreedTest()
    {
        actualBird = new Bird(AnimalType.WILD, Skin.FEATHERS, Gender.FEMALE, Breed.BLUE_JAY);
        assertEquals(Breed.BLUE_JAY, actualBird.getBreed(), "Expecting Blue Jay!");
    }

    @Test
    @Order(2)
    @DisplayName("Bird Speak Caw Tests")
    public void birdGoesCawTest()
    {
        actualBird = new Bird(AnimalType.WILD, Skin.FEATHERS, Gender.UNKNOWN, Breed.UNKNOWN);
        assertEquals("The bird goes caw! caw!", actualBird.speak(), "I was expecting caw");
    }

    @Test
    @Order(2)
    @DisplayName("Bird Speak Chirp Tests")
    public void birdGoesChirpTest()
    {
        actualBird = new Bird(AnimalType.UNKNOWN, Skin.FEATHERS, Gender.UNKNOWN, Breed.UNKNOWN);
        assertEquals("The bird goes Chirp! Chirp!", actualBird.speak(), "I was expecting Chirp");
    }
}